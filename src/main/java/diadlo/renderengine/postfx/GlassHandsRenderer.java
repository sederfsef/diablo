package diadlo.renderengine.postfx;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;

import diadlo.renderengine.render.pipeline.GlassCompositePipeline;
import diadlo.renderengine.render.pipeline.GlassKawaseBlurPipeline;
import diadlo.renderengine.render.pipeline.MaskDiffPipeline;

public class GlassHandsRenderer {
    private static GlassHandsRenderer instance;
    private final MinecraftClient client;
    private GlassKawaseBlurPipeline kawaseBlur;
    private GlassCompositePipeline glassComposite;
    private MaskDiffPipeline maskDiff;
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
    private int lastWidth = 0;
    private int lastHeight = 0;
    private boolean capturing = false;
    private boolean enabled = false;
    private boolean initialized = false;
    private float blurRadius = 2.5F;
    private int blurIterations = 3;
    private float saturation = 0.0F;
    private boolean reflect = true;
    private int tintColor = 0;
    private float tintIntensity = 0.0F;
    private float edgeGlowIntensity = 0.2F;

    public GlassHandsRenderer() {
        this.client = MinecraftClient.getInstance();
        instance = this;
    }

    public static GlassHandsRenderer getInstance() {
        if (instance == null) {
            instance = new GlassHandsRenderer();
        }

        return instance;
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            if (this.kawaseBlur != null) {
                this.kawaseBlur.close();
            }

            if (this.glassComposite != null) {
                this.glassComposite.close();
            }

            if (this.maskDiff != null) {
                this.maskDiff.close();
            }

            this.kawaseBlur = new GlassKawaseBlurPipeline();
            this.glassComposite = new GlassCompositePipeline();
            this.maskDiff = new MaskDiffPipeline();
            this.lastWidth = 0;
            this.lastHeight = 0;
            this.initialized = true;
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (enabled) {
            this.ensureInitialized();
        }
    }

    public void setBlurRadius(float blurRadius) {
        this.blurRadius = blurRadius;
    }

    public void setBlurIterations(int blurIterations) {
        this.blurIterations = Math.max(1, Math.min(8, blurIterations));
    }

    public void setSaturation(float saturation) {
        this.saturation = saturation;
    }

    public void setReflect(boolean reflect) {
        this.reflect = reflect;
    }

    public void setTintColor(int tintColor) {
        this.tintColor = tintColor;
    }

    public void setTintIntensity(float tintIntensity) {
        this.tintIntensity = tintIntensity;
    }

    public void setEdgeGlowIntensity(float edgeGlowIntensity) {
        this.edgeGlowIntensity = edgeGlowIntensity;
    }

    private void ensureTextures(int width, int height) {
        if (width != this.lastWidth
                || height != this.lastHeight
                || this.sceneBeforeTexture == null) {
            this.cleanupTextures();
            this.sceneBeforeTexture =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:glass_scene_before",
                                    13,
                                    TextureFormat.RGBA8,
                                    width,
                                    height,
                                    1,
                                    1);
            this.sceneBeforeTextureView =
                    RenderSystem.getDevice().createTextureView(this.sceneBeforeTexture);
            this.sceneAfterTexture =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:glass_scene_after",
                                    13,
                                    TextureFormat.RGBA8,
                                    width,
                                    height,
                                    1,
                                    1);
            this.sceneAfterTextureView =
                    RenderSystem.getDevice().createTextureView(this.sceneAfterTexture);
            this.depthBeforeTexture =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:glass_depth_before",
                                    13,
                                    TextureFormat.DEPTH32,
                                    width,
                                    height,
                                    1,
                                    1);
            this.depthBeforeTextureView =
                    RenderSystem.getDevice().createTextureView(this.depthBeforeTexture);
            this.depthAfterTexture =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:glass_depth_after",
                                    13,
                                    TextureFormat.DEPTH32,
                                    width,
                                    height,
                                    1,
                                    1);
            this.depthAfterTextureView =
                    RenderSystem.getDevice().createTextureView(this.depthAfterTexture);
            this.maskTexture =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:glass_mask",
                                    13,
                                    TextureFormat.RGBA8,
                                    width,
                                    height,
                                    1,
                                    1);
            this.maskTextureView = RenderSystem.getDevice().createTextureView(this.maskTexture);
            this.lastWidth = width;
            this.lastHeight = height;
        }
    }

    private void cleanupTextures() {
        if (this.sceneBeforeTextureView != null) {
            this.sceneBeforeTextureView.close();
            this.sceneBeforeTextureView = null;
        }

        if (this.sceneBeforeTexture != null) {
            this.sceneBeforeTexture.close();
            this.sceneBeforeTexture = null;
        }

        if (this.sceneAfterTextureView != null) {
            this.sceneAfterTextureView.close();
            this.sceneAfterTextureView = null;
        }

        if (this.sceneAfterTexture != null) {
            this.sceneAfterTexture.close();
            this.sceneAfterTexture = null;
        }

        if (this.depthBeforeTextureView != null) {
            this.depthBeforeTextureView.close();
            this.depthBeforeTextureView = null;
        }

        if (this.depthBeforeTexture != null) {
            this.depthBeforeTexture.close();
            this.depthBeforeTexture = null;
        }

        if (this.depthAfterTextureView != null) {
            this.depthAfterTextureView.close();
            this.depthAfterTextureView = null;
        }

        if (this.depthAfterTexture != null) {
            this.depthAfterTexture.close();
            this.depthAfterTexture = null;
        }

        if (this.maskTextureView != null) {
            this.maskTextureView.close();
            this.maskTextureView = null;
        }

        if (this.maskTexture != null) {
            this.maskTexture.close();
            this.maskTexture = null;
        }
    }

    public void captureSceneBeforeHands() {
        if (this.enabled) {
            this.ensureInitialized();
            Framebuffer framebuffer = this.client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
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
            }
        }
    }

    public void captureSceneAfterHands() {
        if (this.enabled && this.capturing) {
            Framebuffer framebuffer = this.client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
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
            }
        }
    }

    public void renderGlassEffect() {
        if (this.enabled && this.capturing) {
            Framebuffer framebuffer = this.client.getFramebuffer();
            if (framebuffer != null && framebuffer.getColorAttachment() != null) {
                this.maskDiff.createMask(
                        this.maskTextureView,
                        this.sceneBeforeTextureView,
                        this.sceneAfterTextureView,
                        this.depthBeforeTextureView,
                        this.depthAfterTextureView,
                        this.lastWidth,
                        this.lastHeight);
                GpuTextureView blurredView =
                        this.kawaseBlur.blur(
                                this.sceneBeforeTexture,
                                this.sceneBeforeTextureView,
                                this.lastWidth,
                                this.lastHeight,
                                this.blurIterations,
                                this.blurRadius);
                if (blurredView == null) {
                    this.capturing = false;
                } else {
                    this.glassComposite.composite(
                            framebuffer.getColorAttachmentView(),
                            this.sceneBeforeTextureView,
                            blurredView,
                            this.maskTextureView,
                            this.lastWidth,
                            this.lastHeight,
                            this.saturation,
                            this.reflect,
                            this.tintColor,
                            this.tintIntensity,
                            this.edgeGlowIntensity);
                    this.capturing = false;
                }
            } else {
                this.capturing = false;
            }
        }
    }

    public void invalidate() {
        this.cleanupTextures();
        if (this.kawaseBlur != null) {
            this.kawaseBlur.close();
        }

        if (this.glassComposite != null) {
            this.glassComposite.close();
        }

        if (this.maskDiff != null) {
            this.maskDiff.close();
        }

        this.kawaseBlur = null;
        this.glassComposite = null;
        this.maskDiff = null;
        this.lastWidth = 0;
        this.lastHeight = 0;
        this.initialized = false;
        this.capturing = false;
    }
}
