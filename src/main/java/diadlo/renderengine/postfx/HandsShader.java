package diadlo.renderengine.postfx;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.ShaderHands;
import diadlo.renderengine.render.pipeline.GlassKawaseBlurPipeline;
import diadlo.renderengine.render.pipeline.HandsPrettyPipeline;
import diadlo.renderengine.render.pipeline.HandsTrailPipeline;
import diadlo.renderengine.render.pipeline.MaskDiffPipeline;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
public final class HandsShader {
    private static HandsShader instance;
    private final MinecraftClient client;
    private static final Map<String, float[]> ITEM_BASE_COLOR_CACHE = new ConcurrentHashMap<>();
    private MaskDiffPipeline maskDiff;
    private GlassKawaseBlurPipeline kawaseBlur;
    private HandsTrailPipeline trailPipeline;
    private HandsPrettyPipeline prettyPipeline;
    private GpuTexture sceneBeforeTexture;
    private GpuTextureView sceneBeforeTextureView;
    private GpuTexture sceneAfterTexture;
    private GpuTextureView sceneAfterTextureView;
    private GpuTexture depthBeforeTexture;
    private GpuTextureView depthBeforeTextureView;
    private GpuTexture depthAfterTexture;
    private GpuTextureView depthAfterTextureView;
    private GpuTexture maskTexture;
    private GpuTextureView maskTextureView;
    private GpuTexture trailTextureA;
    private GpuTextureView trailTextureViewA;
    private GpuTexture trailTextureB;
    private GpuTextureView trailTextureViewB;
    private boolean useTrailA = true;
    private int lastWidth = 0;
    private int lastHeight = 0;
    private long lastTrailTime = 0L;
    private long lastSwingTime = -10000L;
    private float smoothedDt = 0.0166F;
    private boolean wasSwinging = false;
    private ByteBuffer pixelBuffer = null;
    private int sampleFbo = -1;
    private final float[] liveAutoColor = new float[] {1.0F, 1.0F, 1.0F};
    private int frameCounter = 0;
    private boolean capturing = false;
    private boolean initialized = false;

    public HandsShader() {
        this.client = MinecraftClient.getInstance();
        instance = this;
    }

    public static HandsShader getInstance() {
        if (instance == null) {
            instance = new HandsShader();
        }

        return instance;
    }

    public static void clearColorCache() {
        ITEM_BASE_COLOR_CACHE.clear();
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            if (this.maskDiff != null) {
                this.maskDiff.close();
            }

            if (this.kawaseBlur != null) {
                this.kawaseBlur.close();
            }

            if (this.trailPipeline != null) {
                this.trailPipeline.close();
            }

            if (this.prettyPipeline != null) {
                this.prettyPipeline.close();
            }

            this.maskDiff = new MaskDiffPipeline();
            this.kawaseBlur = new GlassKawaseBlurPipeline();
            this.trailPipeline = new HandsTrailPipeline();
            this.prettyPipeline = new HandsPrettyPipeline();
            this.lastWidth = 0;
            this.lastHeight = 0;
            this.initialized = true;
        }
    }

    private void ensureTextures(int width, int height) {
        if (width != this.lastWidth
                || height != this.lastHeight
                || this.sceneBeforeTexture == null) {
            this.cleanupTextures();
            this.sceneBeforeTexture =
                    this.createTexture(
                            "shader_hands_scene_before", TextureFormat.RGBA8, width, height);
            this.sceneBeforeTextureView =
                    RenderSystem.getDevice().createTextureView(this.sceneBeforeTexture);
            this.sceneAfterTexture =
                    this.createTexture(
                            "shader_hands_scene_after", TextureFormat.RGBA8, width, height);
            this.sceneAfterTextureView =
                    RenderSystem.getDevice().createTextureView(this.sceneAfterTexture);
            this.depthBeforeTexture =
                    this.createTexture(
                            "shader_hands_depth_before", TextureFormat.DEPTH32, width, height);
            this.depthBeforeTextureView =
                    RenderSystem.getDevice().createTextureView(this.depthBeforeTexture);
            this.depthAfterTexture =
                    this.createTexture(
                            "shader_hands_depth_after", TextureFormat.DEPTH32, width, height);
            this.depthAfterTextureView =
                    RenderSystem.getDevice().createTextureView(this.depthAfterTexture);
            this.maskTexture =
                    this.createTexture("shader_hands_mask", TextureFormat.RGBA8, width, height);
            this.maskTextureView = RenderSystem.getDevice().createTextureView(this.maskTexture);
            this.trailTextureA =
                    this.createTexture("shader_hands_trail_a", TextureFormat.RGBA8, width, height);
            this.trailTextureViewA = RenderSystem.getDevice().createTextureView(this.trailTextureA);
            this.trailTextureB =
                    this.createTexture("shader_hands_trail_b", TextureFormat.RGBA8, width, height);
            this.trailTextureViewB = RenderSystem.getDevice().createTextureView(this.trailTextureB);
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.clearColorTexture(this.trailTextureA, 0);
            encoder.clearColorTexture(this.trailTextureB, 0);
            this.lastWidth = width;
            this.lastHeight = height;
            this.useTrailA = true;
        }
    }

    private GpuTexture createTexture(String label, TextureFormat format, int width, int height) {
        return RenderSystem.getDevice()
                .createTexture(() -> "diadlo:" + label, 13, format, width, height, 1, 1);
    }

    public void beforeRender() {
        ShaderHands module =
                Diadlo.get != null && Diadlo.get.getManager() != null
                        ? Diadlo.get.getManager().get(ShaderHands.class)
                        : null;
        if (module != null && module.enable && module.hasEffectActive()) {
            Framebuffer framebuffer = this.client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                try {
                    this.ensureInitialized();
                    int width = framebuffer.textureWidth;
                    int height = framebuffer.textureHeight;
                    this.ensureTextures(width, height);
                    CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                    encoder.copyTextureToTexture(
                            framebuffer.getColorAttachment(),
                            this.sceneBeforeTexture,
                            0,
                            0,
                            0,
                            0,
                            0,
                            width,
                            height);
                    if (framebuffer.getDepthAttachment() != null) {
                        encoder.copyTextureToTexture(
                                framebuffer.getDepthAttachment(),
                                this.depthBeforeTexture,
                                0,
                                0,
                                0,
                                0,
                                0,
                                width,
                                height);
                    }

                    this.capturing = true;
                } catch (Exception var6) {
                    this.capturing = false;
                    var6.printStackTrace();
                }
            }
        } else {
            this.capturing = false;
        }
    }

    public void afterRender() {
        if (this.capturing) {
            ShaderHands module =
                    Diadlo.get != null && Diadlo.get.getManager() != null
                            ? Diadlo.get.getManager().get(ShaderHands.class)
                            : null;
            if (module != null && module.enable && module.hasEffectActive()) {
                Framebuffer framebuffer = this.client.getFramebuffer();
                if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                    try {
                        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                        encoder.copyTextureToTexture(
                                framebuffer.getColorAttachment(),
                                this.sceneAfterTexture,
                                0,
                                0,
                                0,
                                0,
                                0,
                                this.lastWidth,
                                this.lastHeight);
                        if (framebuffer.getDepthAttachment() != null) {
                            encoder.copyTextureToTexture(
                                    framebuffer.getDepthAttachment(),
                                    this.depthAfterTexture,
                                    0,
                                    0,
                                    0,
                                    0,
                                    0,
                                    this.lastWidth,
                                    this.lastHeight);
                        }

                        this.renderShaderHandsEffect(module, framebuffer);
                    } catch (Exception var7) {
                        var7.printStackTrace();
                    } finally {
                        this.capturing = false;
                    }
                } else {
                    this.capturing = false;
                }
            } else {
                this.capturing = false;
            }
        }
    }

    private void renderShaderHandsEffect(ShaderHands module, Framebuffer framebuffer) {
        this.maskDiff.createMask(
                this.maskTextureView,
                this.sceneBeforeTextureView,
                this.sceneAfterTextureView,
                this.depthBeforeTextureView,
                this.depthAfterTextureView,
                this.lastWidth,
                this.lastHeight);
        int blurIterations = module.getGlowRadius();
        float blurRadius = module.getGlowSpread();
        GpuTextureView blurredView =
                this.kawaseBlur.blur(
                        this.maskTexture,
                        this.maskTextureView,
                        this.lastWidth,
                        this.lastHeight,
                        blurIterations,
                        blurRadius);
        if (blurredView == null) {
            blurredView = this.maskTextureView;
        }

        GpuTextureView trailView = this.maskTextureView;
        if (module.isTrail()) {
            long now = System.currentTimeMillis();
            float dt =
                    this.lastTrailTime > 0L
                            ? Math.min(0.05F, (float) (now - this.lastTrailTime) / 1000.0F)
                            : 0.0166F;
            this.lastTrailTime = now;
            this.smoothedDt = this.smoothedDt * 0.7F + dt * 0.3F;
            float t = (float) (now % 100000L) / 1000.0F;
            float turb = module.getTurbulence();
            float flick = module.getFlicker();
            float fade = module.getFadeSpeed() * 0.04F;
            boolean swinging = this.client.player != null && this.client.player.handSwinging;
            if (module.isSwingBoost() && swinging && !this.wasSwinging) {
                this.lastSwingTime = now;
            }

            this.wasSwinging = swinging;
            float swingAge = (float) (now - this.lastSwingTime) / 1000.0F;
            float swingFade = Math.max(0.0F, 1.0F - swingAge / 0.35F);
            float boost = swingFade * module.getBoostAmp() * 0.025F;
            float offsetX =
                    (float) (Math.sin(t * 5.026F) - Math.sin((t - this.smoothedDt) * 5.026F))
                            * module.getTrailWobble();
            float offsetY = module.getTrailRise() * this.smoothedDt;
            GpuTextureView currentTrailTarget =
                    this.useTrailA ? this.trailTextureViewA : this.trailTextureViewB;
            GpuTextureView prevTrailSource =
                    this.useTrailA ? this.trailTextureViewB : this.trailTextureViewA;
            this.trailPipeline.displaceAndAccumulate(
                    currentTrailTarget,
                    prevTrailSource,
                    this.maskTextureView,
                    offsetX,
                    offsetY,
                    this.lastWidth,
                    this.lastHeight,
                    fade + boost,
                    t,
                    this.smoothedDt,
                    turb,
                    flick);
            trailView = currentTrailTarget;
            this.useTrailA = !this.useTrailA;
        }

        int themeColor1 = ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL);
        int themeColor2 = ThemeEditor.getColor(ThemeSettings.LOGO);
        float[] c1;
        float[] c2;
        if (module.isAutoColor()) {
            if (this.frameCounter++ % 3 == 0) {
                this.sampleHeldItemColorLive(
                        this.lastWidth, this.lastHeight, module.getSaturation());
            }

            c1 = this.liveAutoColor;
            c2 = this.liveAutoColor;
        } else if (module.isEffectCustomColor()) {
            c1 = colorToVec3(module.getCustomColor());
            c2 = colorToVec3(module.getCustomColor2());
        } else {
            c1 = colorToVec3(themeColor1);
            c2 = colorToVec3(themeColor2);
        }

        float time = (float) (System.currentTimeMillis() % 100000L) / 1000.0F;
        float speed = module.getWaveSpeed();
        float scale = module.getWaveFrequency();
        float outline = 0.0F;
        float glow = module.getGlowPower();
        float fill = module.getFill();
        float alpha = module.getAlpha();
        boolean isPretty = module.isPrettyMode();
        float trailIntensity = module.isTrail() ? module.getExposure() : 0.0F;
        boolean outlineOnly = module.isOutlineOnly();
        boolean autoColor = module.isAutoColor();
        float saturation = module.getSaturation();
        this.prettyPipeline.render(
                framebuffer.getColorAttachmentView(),
                this.sceneAfterTextureView,
                this.maskTextureView,
                blurredView,
                trailView,
                this.lastWidth,
                this.lastHeight,
                time,
                speed,
                c1,
                alpha,
                c2,
                fill,
                scale,
                outline,
                glow,
                isPretty,
                trailIntensity,
                autoColor,
                saturation,
                outlineOnly);
    }

    private void sampleHeldItemColorLive(int width, int height, float saturation) {
        if (this.sceneAfterTexture != null && this.sceneAfterTexture instanceof GlTexture) {
            try {
                int sw = Math.min(64, width);
                int sh = Math.min(64, height);
                if (sw <= 0 || sh <= 0) {
                    return;
                }

                int sx = Math.max(0, width - sw - width / 12);
                int sy = Math.max(0, height / 10);
                int byteSize = sw * sh * 4;
                if (this.pixelBuffer == null || this.pixelBuffer.capacity() < byteSize) {
                    this.pixelBuffer = BufferUtils.createByteBuffer(byteSize);
                }

                this.pixelBuffer.clear();
                if (this.sampleFbo == -1) {
                    this.sampleFbo = GL30.glGenFramebuffers();
                }

                int prevFbo = GL11.glGetInteger(36006);
                int glTexId = ((GlTexture) this.sceneAfterTexture).getGlId();
                GL30.glBindFramebuffer(36160, this.sampleFbo);
                GL30.glFramebufferTexture2D(36160, 36064, 3553, glTexId, 0);
                GL11.glReadPixels(sx, sy, sw, sh, 6408, 5121, this.pixelBuffer);
                GL30.glBindFramebuffer(36160, prevFbo);
                double sumR = 0.0;
                double sumG = 0.0;
                double sumB = 0.0;
                double totalW = 0.0;
                int total = sw * sh;

                for (int i = 0; i < total; i++) {
                    int idx = i * 4;
                    int r = this.pixelBuffer.get(idx) & 255;
                    int g = this.pixelBuffer.get(idx + 1) & 255;
                    int b = this.pixelBuffer.get(idx + 2) & 255;
                    int a = this.pixelBuffer.get(idx + 3) & 255;
                    if (a >= 15 && r + g + b >= 25) {
                        float maxC = Math.max(r, Math.max(g, b));
                        float minC = Math.min(r, Math.min(g, b));
                        float sat = maxC > 0.0F ? (maxC - minC) / maxC : 0.0F;
                        double weight = a * (1.0 + sat * 3.5);
                        sumR += r * weight;
                        sumG += g * weight;
                        sumB += b * weight;
                        totalW += weight;
                    }
                }

                if (totalW > 0.001) {
                    float avgR = (float) (sumR / totalW) / 255.0F;
                    float avgG = (float) (sumG / totalW) / 255.0F;
                    float avgB = (float) (sumB / totalW) / 255.0F;
                    float max = Math.max(avgR, Math.max(avgG, avgB));
                    if (max > 0.001F) {
                        avgR /= max;
                        avgG /= max;
                        avgB /= max;
                    }

                    float lum = 0.299F * avgR + 0.587F * avgG + 0.114F * avgB;
                    float targetR = MathHelper.clamp(lum + (avgR - lum) * saturation, 0.0F, 1.0F);
                    float targetG = MathHelper.clamp(lum + (avgG - lum) * saturation, 0.0F, 1.0F);
                    float targetB = MathHelper.clamp(lum + (avgB - lum) * saturation, 0.0F, 1.0F);
                    this.liveAutoColor[0] = MathHelper.lerp(0.45F, this.liveAutoColor[0], targetR);
                    this.liveAutoColor[1] = MathHelper.lerp(0.45F, this.liveAutoColor[1], targetG);
                    this.liveAutoColor[2] = MathHelper.lerp(0.45F, this.liveAutoColor[2], targetB);
                } else if (this.client.player != null) {
                    ItemStack held = this.client.player.getMainHandStack();
                    if (held != null && !held.isEmpty()) {
                        float[] col = getItemDominantColor(held, saturation);
                        this.liveAutoColor[0] =
                                MathHelper.lerp(0.45F, this.liveAutoColor[0], col[0]);
                        this.liveAutoColor[1] =
                                MathHelper.lerp(0.45F, this.liveAutoColor[1], col[1]);
                        this.liveAutoColor[2] =
                                MathHelper.lerp(0.45F, this.liveAutoColor[2], col[2]);
                    }
                }
            } catch (Exception var31) {
            }
        }
    }

    private static float[] getItemDominantColor(ItemStack stack, float saturation) {
        if (stack != null && !stack.isEmpty()) {
            Item item = stack.getItem();
            Identifier itemId = Registries.ITEM.getId(item);
            String key = itemId.toString();
            if (stack.contains(DataComponentTypes.POTION_CONTENTS)) {
                PotionContentsComponent potion =
                        (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
                if (potion != null) {
                    return applySaturationToRgb(potion.getColor(), saturation);
                }
            }

            if (stack.contains(DataComponentTypes.DYED_COLOR)) {
                DyedColorComponent dyed =
                        (DyedColorComponent) stack.get(DataComponentTypes.DYED_COLOR);
                if (dyed != null) {
                    return applySaturationToRgb(dyed.rgb(), saturation);
                }
            }

            float[] baseRgb =
                    ITEM_BASE_COLOR_CACHE.computeIfAbsent(key, k -> loadItemTextureColor(itemId));
            if (baseRgb != null) {
                float r = baseRgb[0];
                float g = baseRgb[1];
                float b = baseRgb[2];
                float lum = 0.299F * r + 0.587F * g + 0.114F * b;
                return new float[] {
                    MathHelper.clamp(lum + (r - lum) * saturation, 0.0F, 1.0F),
                    MathHelper.clamp(lum + (g - lum) * saturation, 0.0F, 1.0F),
                    MathHelper.clamp(lum + (b - lum) * saturation, 0.0F, 1.0F)
                };
            } else {
                return new float[] {1.0F, 1.0F, 1.0F};
            }
        } else {
            return new float[] {1.0F, 1.0F, 1.0F};
        }
    }

    private static float[] loadItemTextureColor(Identifier itemId) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getResourceManager() != null) {
            Identifier[] candidateTextures =
                    new Identifier[] {
                        Identifier.of(
                                itemId.getNamespace(),
                                "textures/item/" + itemId.getPath() + ".png"),
                        Identifier.of(
                                itemId.getNamespace(),
                                "textures/block/" + itemId.getPath() + ".png")
                    };

            for (Identifier texId : candidateTextures) {
                Optional<Resource> res = mc.getResourceManager().getResource(texId);
                if (res.isPresent()) {
                    try (InputStream in = res.get().getInputStream()) {
                        NativeImage image;
                        label148:
                        {
                            image = NativeImage.read(in);

                            float[] var41;
                            try {
                                int w = image.getWidth();
                                int h = image.getHeight();
                                double sumR = 0.0;
                                double sumG = 0.0;
                                double sumB = 0.0;
                                double totalW = 0.0;

                                for (int y = 0; y < h; y++) {
                                    for (int x = 0; x < w; x++) {
                                        int pixel = image.getColorArgb(x, y);
                                        int a = pixel >>> 24 & 0xFF;
                                        if (a >= 35) {
                                            int r = pixel >>> 16 & 0xFF;
                                            int g = pixel >>> 8 & 0xFF;
                                            int b = pixel & 0xFF;
                                            if (r + g + b >= 30) {
                                                float maxC = Math.max(r, Math.max(g, b));
                                                float minC = Math.min(r, Math.min(g, b));
                                                float sat =
                                                        maxC > 0.0F ? (maxC - minC) / maxC : 0.0F;
                                                double weight = a * (1.0 + sat * 2.5);
                                                sumR += r * weight;
                                                sumG += g * weight;
                                                sumB += b * weight;
                                                totalW += weight;
                                            }
                                        }
                                    }
                                }

                                if (!(totalW > 0.0)) {
                                    break label148;
                                }

                                float avgR = (float) (sumR / totalW) / 255.0F;
                                float avgG = (float) (sumG / totalW) / 255.0F;
                                float avgB = (float) (sumB / totalW) / 255.0F;
                                float max = Math.max(avgR, Math.max(avgG, avgB));
                                if (max > 0.001F) {
                                    avgR /= max;
                                    avgG /= max;
                                    avgB /= max;
                                }

                                var41 = new float[] {avgR, avgG, avgB};
                            } catch (Throwable var35) {
                                if (image != null) {
                                    try {
                                        image.close();
                                    } catch (Throwable var341) {
                                        var35.addSuppressed(var341);
                                    }
                                }

                                throw var35;
                            }

                            if (image != null) {
                                image.close();
                            }

                            return var41;
                        }

                        if (image != null) {
                            image.close();
                        }
                    } catch (Exception var37) {
                    }
                }
            }

            return getDefaultItemFallbackColor(itemId.getPath());
        } else {
            return getDefaultItemFallbackColor(itemId.getPath());
        }
    }

    private static float[] getDefaultItemFallbackColor(String name) {
        int rgb;
        if (name.contains("diamond")) {
            rgb = 3073750;
        } else if (name.contains("netherite")) {
            rgb = 9063382;
        } else if (name.contains("golden_apple")) {
            rgb = 16763904;
        } else if (name.contains("gold")) {
            rgb = 16766720;
        } else if (name.contains("iron")) {
            rgb = 14478335;
        } else if (name.contains("mace")) {
            rgb = 9071590;
        } else if (name.contains("totem")) {
            rgb = 16758784;
        } else if (name.contains("ender_pearl") || name.contains("eye_of_ender")) {
            rgb = 65458;
        } else if (name.contains("end_crystal")) {
            rgb = 14306800;
        } else if (name.contains("wind_charge")) {
            rgb = 5628159;
        } else if (name.contains("chorus")) {
            rgb = 12409781;
        } else if (name.contains("redstone") || name.contains("tnt")) {
            rgb = 16720418;
        } else if (name.contains("emerald")) {
            rgb = 65382;
        } else if (name.contains("amethyst")) {
            rgb = 12805887;
        } else if (name.contains("lapis")) {
            rgb = 2250239;
        } else if (name.contains("copper")) {
            rgb = 14709571;
        } else if (name.contains("firework")) {
            rgb = 16733474;
        } else if (!name.contains("bow") && !name.contains("wood")) {
            rgb = 16777215;
        } else {
            rgb = 13141574;
        }

        float r = (rgb >> 16 & 0xFF) / 255.0F;
        float g = (rgb >> 8 & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        return new float[] {r, g, b};
    }

    private static float[] applySaturationToRgb(int rgb, float saturation) {
        float r = (rgb >> 16 & 0xFF) / 255.0F;
        float g = (rgb >> 8 & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        float max = Math.max(r, Math.max(g, b));
        if (max > 0.001F) {
            r /= max;
            g /= max;
            b /= max;
        }

        float lum = 0.299F * r + 0.587F * g + 0.114F * b;
        return new float[] {
            MathHelper.clamp(lum + (r - lum) * saturation, 0.0F, 1.0F),
            MathHelper.clamp(lum + (g - lum) * saturation, 0.0F, 1.0F),
            MathHelper.clamp(lum + (b - lum) * saturation, 0.0F, 1.0F)
        };
    }

    private static float[] colorToVec3(int color) {
        float r = (color >> 16 & 0xFF) / 255.0F;
        float g = (color >> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        return new float[] {r, g, b};
    }

    public void cleanup() {
        this.cleanupTextures();
        if (this.maskDiff != null) {
            this.maskDiff.close();
            this.maskDiff = null;
        }

        if (this.kawaseBlur != null) {
            this.kawaseBlur.close();
            this.kawaseBlur = null;
        }

        if (this.trailPipeline != null) {
            this.trailPipeline.close();
            this.trailPipeline = null;
        }

        if (this.prettyPipeline != null) {
            this.prettyPipeline.close();
            this.prettyPipeline = null;
        }

        if (this.sampleFbo != -1) {
            GL30.glDeleteFramebuffers(this.sampleFbo);
            this.sampleFbo = -1;
        }

        this.initialized = false;
        this.capturing = false;
    }

    private void cleanupTextures() {
        if (this.sceneBeforeTexture != null) {
            this.sceneBeforeTexture.close();
            this.sceneBeforeTexture = null;
        }

        if (this.sceneAfterTexture != null) {
            this.sceneAfterTexture.close();
            this.sceneAfterTexture = null;
        }

        if (this.depthBeforeTexture != null) {
            this.depthBeforeTexture.close();
            this.depthBeforeTexture = null;
        }

        if (this.depthAfterTexture != null) {
            this.depthAfterTexture.close();
            this.depthAfterTexture = null;
        }

        if (this.maskTexture != null) {
            this.maskTexture.close();
            this.maskTexture = null;
        }

        if (this.trailTextureA != null) {
            this.trailTextureA.close();
            this.trailTextureA = null;
        }

        if (this.trailTextureB != null) {
            this.trailTextureB.close();
            this.trailTextureB = null;
        }

        this.lastWidth = 0;
        this.lastHeight = 0;
    }
}
