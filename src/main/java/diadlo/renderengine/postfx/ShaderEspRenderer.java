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
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.util.math.MathHelper;

import diadlo.module.impl.visuals.ShaderESP;
import diadlo.renderengine.EntityFramebufferCaptureManager;
import diadlo.renderengine.render.pipeline.GlassKawaseBlurPipeline;
import diadlo.renderengine.render.pipeline.ShaderEspCompositePipeline;
import diadlo.renderengine.render.pipeline.ShaderEspGlowHPipeline;
import diadlo.renderengine.render.pipeline.ShaderEspPrettyPipeline;
import diadlo.renderengine.render.pipeline.ShaderEspTrailPipeline;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

@Environment(EnvType.CLIENT)
public final class ShaderEspRenderer {
    private static ShaderEspRenderer instance;
    private final MinecraftClient client;
    private ShaderEspGlowHPipeline glowHPipeline;
    private ShaderEspCompositePipeline compositePipeline;
    private ShaderEspPrettyPipeline prettyPipeline;
    private GlassKawaseBlurPipeline kawaseBlur;
    private ShaderEspTrailPipeline trailPipeline;
    private GpuTexture bufInTexture;
    private GpuTextureView bufInTextureView;
    private GpuTexture bufMidTexture;
    private GpuTextureView bufMidTextureView;
    private GpuTexture trailTextureA;
    private GpuTextureView trailTextureViewA;
    private GpuTexture trailTextureB;
    private GpuTextureView trailTextureViewB;
    private boolean useTrailA = true;
    private long lastTrailTime = 0L;
    private long lastSwingTime = -10000L;
    private float smoothedDt = 0.0166F;
    private boolean wasSwinging = false;
    private float lastCamYaw = 0.0F;
    private float lastCamPitch = 0.0F;
    private boolean hasLastCam = false;
    private int lastWidth = 0;
    private int lastHeight = 0;
    private boolean initialized = false;

    public ShaderEspRenderer() {
        this.client = MinecraftClient.getInstance();
        instance = this;
    }

    public static ShaderEspRenderer getInstance() {
        if (instance == null) {
            instance = new ShaderEspRenderer();
        }

        return instance;
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            if (this.glowHPipeline != null) {
                this.glowHPipeline.close();
            }

            if (this.compositePipeline != null) {
                this.compositePipeline.close();
            }

            if (this.prettyPipeline != null) {
                this.prettyPipeline.close();
            }

            if (this.kawaseBlur != null) {
                this.kawaseBlur.close();
            }

            if (this.trailPipeline != null) {
                this.trailPipeline.close();
            }

            this.glowHPipeline = new ShaderEspGlowHPipeline();
            this.compositePipeline = new ShaderEspCompositePipeline();
            this.prettyPipeline = new ShaderEspPrettyPipeline();
            this.kawaseBlur = new GlassKawaseBlurPipeline();
            this.trailPipeline = new ShaderEspTrailPipeline();
            this.lastWidth = 0;
            this.lastHeight = 0;
            this.initialized = true;
        }
    }

    private void ensureTextures(int width, int height) {
        if (width != this.lastWidth || height != this.lastHeight || this.bufInTexture == null) {
            this.cleanupTextures();
            this.bufInTexture =
                    this.createTexture("shader_esp_buf_in", TextureFormat.RGBA8, width, height);
            this.bufInTextureView = RenderSystem.getDevice().createTextureView(this.bufInTexture);
            this.bufMidTexture =
                    this.createTexture("shader_esp_buf_mid", TextureFormat.RGBA8, width, height);
            this.bufMidTextureView = RenderSystem.getDevice().createTextureView(this.bufMidTexture);
            this.trailTextureA =
                    this.createTexture("shader_esp_trail_a", TextureFormat.RGBA8, width, height);
            this.trailTextureViewA = RenderSystem.getDevice().createTextureView(this.trailTextureA);
            this.trailTextureB =
                    this.createTexture("shader_esp_trail_b", TextureFormat.RGBA8, width, height);
            this.trailTextureViewB = RenderSystem.getDevice().createTextureView(this.trailTextureB);
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.clearColorTexture(this.bufInTexture, 0);
            encoder.clearColorTexture(this.bufMidTexture, 0);
            encoder.clearColorTexture(this.trailTextureA, 0);
            encoder.clearColorTexture(this.trailTextureB, 0);
            this.lastWidth = width;
            this.lastHeight = height;
        }
    }

    private GpuTexture createTexture(String label, TextureFormat format, int width, int height) {
        return RenderSystem.getDevice()
                .createTexture(() -> "diadlo:" + label, 13, format, width, height, 1, 1);
    }

    public void render(ShaderESP module) {
        if (module != null && module.enable) {
            Framebuffer mainFramebuffer = this.client.getFramebuffer();
            if (mainFramebuffer != null && mainFramebuffer.getColorAttachment() != null) {
                EntityFramebufferCaptureManager capture =
                        EntityFramebufferCaptureManager.getInstance();
                if (capture.hasCapturedFrame()) {
                    this.ensureInitialized();
                    int width = mainFramebuffer.textureWidth;
                    int height = mainFramebuffer.textureHeight;
                    this.ensureTextures(width, height);
                    SimpleFramebuffer captureFb = capture.getCaptureFramebuffer();
                    if (captureFb != null && captureFb.getColorAttachment() != null) {
                        GpuTextureView entitySilhouetteView = captureFb.getColorAttachmentView();
                        if (module.isClassicMode()) {
                            int noAlphaMode = module.getEffectMode();
                            int colorMode = module.getColorMode();
                            int glowQuality = module.getGlowQuality();
                            float glowRadius = module.getGlowRadius();
                            boolean glowThinOutline = module.isGlowThinOutline();
                            float fillAlphaMult = module.getFillAlpha();
                            float gameTime =
                                    (float) (System.currentTimeMillis() % 100000L) / 1000.0F;
                            float timeMult = 1.0F;
                            float colorRadius = 0.1F;
                            boolean centred = false;
                            float saturation = 1.0F;
                            float brightness = 1.0F;
                            float glowAlphaMult = 1.0F;
                            int themeColor1 =
                                    module.isClassicCustomColor()
                                            ? module.getClassicCustomColor()
                                            : ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL);
                            float[] c1 = colorToVec4(themeColor1);
                            float[] c2 = colorToVec4(themeColor1);
                            if (noAlphaMode == 4) {
                                this.glowHPipeline.render(
                                        this.bufMidTextureView,
                                        entitySilhouetteView,
                                        width,
                                        height,
                                        noAlphaMode,
                                        glowQuality,
                                        glowRadius);
                            }

                            this.compositePipeline.render(
                                    mainFramebuffer.getColorAttachmentView(),
                                    noAlphaMode == 4
                                            ? this.bufMidTextureView
                                            : entitySilhouetteView,
                                    entitySilhouetteView,
                                    width,
                                    height,
                                    gameTime,
                                    timeMult,
                                    c1,
                                    c2,
                                    noAlphaMode,
                                    colorMode,
                                    glowQuality,
                                    glowRadius,
                                    glowAlphaMult,
                                    glowThinOutline,
                                    fillAlphaMult,
                                    colorRadius,
                                    centred,
                                    saturation,
                                    brightness);
                        } else {
                            CommandEncoder encoder =
                                    RenderSystem.getDevice().createCommandEncoder();
                            encoder.copyTextureToTexture(
                                    mainFramebuffer.getColorAttachment(),
                                    this.bufInTexture,
                                    0,
                                    0,
                                    0,
                                    0,
                                    0,
                                    width,
                                    height);
                            int blurIterations = 1;
                            float blurRadius = Math.min(1.2F, module.getGlowSpread() * 0.35F);
                            GpuTextureView blurredView =
                                    this.kawaseBlur.blur(
                                            captureFb.getColorAttachment(),
                                            entitySilhouetteView,
                                            width,
                                            height,
                                            blurIterations,
                                            blurRadius);
                            if (blurredView == null) {
                                blurredView = entitySilhouetteView;
                            }

                            GpuTextureView trailView = entitySilhouetteView;
                            if (module.isTrailActive()) {
                                long now = System.currentTimeMillis();
                                float dt =
                                        this.lastTrailTime > 0L
                                                ? Math.min(
                                                        0.05F,
                                                        (float) (now - this.lastTrailTime)
                                                                / 1000.0F)
                                                : 0.0166F;
                                this.lastTrailTime = now;
                                this.smoothedDt = this.smoothedDt * 0.7F + dt * 0.3F;
                                float t = (float) (now % 100000L) / 1000.0F;
                                float turb = module.getTurbulence();
                                float flick = module.getFlicker();
                                float fade = module.getFadeSpeed() * 0.04F;
                                boolean swinging =
                                        this.client.player != null
                                                && this.client.player.handSwinging;
                                if (module.isBlowOnHit() && swinging && !this.wasSwinging) {
                                    this.lastSwingTime = now;
                                }

                                this.wasSwinging = swinging;
                                float swingAge = (float) (now - this.lastSwingTime) / 1000.0F;
                                float swingFade = Math.max(0.0F, 1.0F - swingAge / 0.35F);
                                float boost = swingFade * module.getBlowForce() * 0.025F;
                                float currentYaw =
                                        this.client.player != null
                                                ? this.client.player.getYaw()
                                                : 0.0F;
                                float currentPitch =
                                        this.client.player != null
                                                ? this.client.player.getPitch()
                                                : 0.0F;
                                float dYaw = 0.0F;
                                float dPitch = 0.0F;
                                if (this.hasLastCam) {
                                    dYaw = MathHelper.wrapDegrees(currentYaw - this.lastCamYaw);
                                    dPitch = currentPitch - this.lastCamPitch;
                                }

                                this.lastCamYaw = currentYaw;
                                this.lastCamPitch = currentPitch;
                                this.hasLastCam = true;
                                float camTurnSpeed =
                                        (float) Math.sqrt(dYaw * dYaw + dPitch * dPitch);
                                float fov =
                                        this.client.options != null
                                                ? ((Integer)
                                                                this.client
                                                                        .options
                                                                        .getFov()
                                                                        .getValue())
                                                        .floatValue()
                                                : 70.0F;
                                float fovRad = (float) Math.toRadians(Math.max(30.0F, fov));
                                float camShiftX = -((float) (Math.toRadians(dYaw) / fovRad));
                                float camShiftY = (float) (Math.toRadians(dPitch) / fovRad);
                                float turnFade = Math.min(0.85F, camTurnSpeed * 0.25F);
                                float offsetX =
                                        (float)
                                                                (Math.sin(t * 5.026F)
                                                                        - Math.sin(
                                                                                (t
                                                                                                - this
                                                                                                        .smoothedDt)
                                                                                        * 5.026F))
                                                        * module.getTrailWobble()
                                                        * 0.5F
                                                + camShiftX;
                                float offsetY =
                                        module.getTrailRise() * this.smoothedDt * 0.5F + camShiftY;
                                GpuTextureView currentTrailTarget =
                                        this.useTrailA
                                                ? this.trailTextureViewA
                                                : this.trailTextureViewB;
                                GpuTextureView prevTrailSource =
                                        this.useTrailA
                                                ? this.trailTextureViewB
                                                : this.trailTextureViewA;
                                this.trailPipeline.displaceAndAccumulate(
                                        currentTrailTarget,
                                        prevTrailSource,
                                        entitySilhouetteView,
                                        offsetX,
                                        offsetY,
                                        width,
                                        height,
                                        fade + boost + turnFade,
                                        t,
                                        this.smoothedDt,
                                        turb,
                                        flick);
                                trailView = currentTrailTarget;
                                this.useTrailA = !this.useTrailA;
                            } else {
                                this.hasLastCam = false;
                                CommandEncoder clearEncoder =
                                        RenderSystem.getDevice().createCommandEncoder();
                                clearEncoder.clearColorTexture(this.trailTextureA, 0);
                                clearEncoder.clearColorTexture(this.trailTextureB, 0);
                            }

                            int themeColor1 = ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL);
                            int themeColor2 = ThemeEditor.getColor(ThemeSettings.LOGO);
                            float[] c1;
                            float[] c2;
                            if (module.isEffectCustomColor()) {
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
                            float trailIntensity =
                                    module.isTrailActive() ? module.getGlowPower() : 0.0F;
                            boolean outlineOnly = module.isOutlineOnly();
                            float currentYaw =
                                    this.client.player != null ? this.client.player.getYaw() : 0.0F;
                            float currentPitch =
                                    this.client.player != null
                                            ? this.client.player.getPitch()
                                            : 0.0F;
                            float fov =
                                    this.client.options != null
                                            ? ((Integer) this.client.options.getFov().getValue())
                                                    .floatValue()
                                            : 70.0F;
                            float aspect = width / Math.max(1.0F, (float) height);
                            float fovYRad = (float) Math.toRadians(Math.max(30.0F, fov));
                            float fovXRad = fovYRad * aspect;
                            float camOffsetX = (float) Math.toRadians(currentYaw) / fovXRad;
                            float camOffsetY = (float) Math.toRadians(currentPitch) / fovYRad;
                            this.prettyPipeline.render(
                                    mainFramebuffer.getColorAttachmentView(),
                                    this.bufInTextureView,
                                    entitySilhouetteView,
                                    blurredView,
                                    trailView,
                                    width,
                                    height,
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
                                    camOffsetX,
                                    camOffsetY,
                                    outlineOnly);
                        }
                    }
                }
            }
        }
    }

    public GpuTextureView getBufInTextureView() {
        return this.bufInTextureView;
    }

    public GpuTexture getBufInTexture() {
        return this.bufInTexture;
    }

    private static float[] colorToVec3(int color) {
        float r = (color >> 16 & 0xFF) / 255.0F;
        float g = (color >> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        return new float[] {r, g, b};
    }

    private static float[] colorToVec4(int color) {
        float r = (color >> 16 & 0xFF) / 255.0F;
        float g = (color >> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float a = (color >> 24 & 0xFF) / 255.0F;
        return new float[] {r, g, b, a > 0.001F ? a : 1.0F};
    }

    public void cleanup() {
        this.cleanupTextures();
        if (this.glowHPipeline != null) {
            this.glowHPipeline.close();
            this.glowHPipeline = null;
        }

        if (this.compositePipeline != null) {
            this.compositePipeline.close();
            this.compositePipeline = null;
        }

        if (this.prettyPipeline != null) {
            this.prettyPipeline.close();
            this.prettyPipeline = null;
        }

        if (this.kawaseBlur != null) {
            this.kawaseBlur.close();
            this.kawaseBlur = null;
        }

        if (this.trailPipeline != null) {
            this.trailPipeline.close();
            this.trailPipeline = null;
        }

        this.initialized = false;
        this.hasLastCam = false;
    }

    private void cleanupTextures() {
        if (this.bufInTexture != null) {
            this.bufInTexture.close();
            this.bufInTexture = null;
        }

        if (this.bufMidTexture != null) {
            this.bufMidTexture.close();
            this.bufMidTexture = null;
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
