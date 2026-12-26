package diadlo.renderengine.postfx;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;

import diadlo.renderengine.render.pipeline.GlassKawaseBlurPipeline;
import diadlo.renderengine.render.pipeline.MaskDiffPipeline;
import diadlo.renderengine.render.pipeline.ShadowTrailCompositePipeline;
import diadlo.renderengine.render.pipeline.TrailAccumPipeline;

public class HandShadowTrailRenderer {
    private static HandShadowTrailRenderer instance;
    private final MinecraftClient client;
    private MaskDiffPipeline maskDiff;
    private GlassKawaseBlurPipeline blurPipeline;
    private GlassKawaseBlurPipeline itemBlurPipeline;
    private TrailAccumPipeline trailAccum;
    private ShadowTrailCompositePipeline composite;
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
    private boolean capturing = false;
    private boolean enabled = false;
    private boolean initialized = false;
    private int shadowColor = -39424;
    private float shadowOpacity = 0.6F;
    private float shadowSoftness = 2.0F;
    private float trailDecay = 0.85F;
    private float trailIntensity = 0.7F;
    private int blurIterations = 2;
    private float itemBlurAmount = 1.0F;

    public HandShadowTrailRenderer() {
        this.client = MinecraftClient.getInstance();
        instance = this;
    }

    public static HandShadowTrailRenderer getInstance() {
        if (instance == null) {
            instance = new HandShadowTrailRenderer();
        }

        return instance;
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            if (this.maskDiff != null) {
                this.maskDiff.close();
            }

            if (this.blurPipeline != null) {
                this.blurPipeline.close();
            }

            if (this.itemBlurPipeline != null) {
                this.itemBlurPipeline.close();
            }

            if (this.trailAccum != null) {
                this.trailAccum.close();
            }

            if (this.composite != null) {
                this.composite.close();
            }

            this.maskDiff = new MaskDiffPipeline();
            this.blurPipeline = new GlassKawaseBlurPipeline();
            this.itemBlurPipeline = new GlassKawaseBlurPipeline();
            this.trailAccum = new TrailAccumPipeline();
            this.composite = new ShadowTrailCompositePipeline();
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

    public void setShadowColor(int color) {
        this.shadowColor = color;
    }

    public void setShadowOpacity(float opacity) {
        this.shadowOpacity = opacity;
    }

    public void setShadowSoftness(float softness) {
        this.shadowSoftness = softness;
    }

    public void setTrailDecay(float decay) {
        this.trailDecay = decay;
    }

    public void setTrailIntensity(float intensity) {
        this.trailIntensity = intensity;
    }

    public void setBlurIterations(int iterations) {
        this.blurIterations = Math.max(1, Math.min(6, iterations));
    }

    public void setItemBlurAmount(float amount) {
        this.itemBlurAmount = amount;
    }

    private void ensureTextures(int width, int height) {
        if (width != this.lastWidth
                || height != this.lastHeight
                || this.sceneBeforeTexture == null) {
            this.cleanupTextures();
            this.sceneBeforeTexture =
                    this.createTexture(
                            "shadow_trail_scene_before", TextureFormat.RGBA8, width, height);
            this.sceneBeforeTextureView =
                    RenderSystem.getDevice().createTextureView(this.sceneBeforeTexture);
            this.sceneAfterTexture =
                    this.createTexture(
                            "shadow_trail_scene_after", TextureFormat.RGBA8, width, height);
            this.sceneAfterTextureView =
                    RenderSystem.getDevice().createTextureView(this.sceneAfterTexture);
            this.depthBeforeTexture =
                    this.createTexture(
                            "shadow_trail_depth_before", TextureFormat.DEPTH32, width, height);
            this.depthBeforeTextureView =
                    RenderSystem.getDevice().createTextureView(this.depthBeforeTexture);
            this.depthAfterTexture =
                    this.createTexture(
                            "shadow_trail_depth_after", TextureFormat.DEPTH32, width, height);
            this.depthAfterTextureView =
                    RenderSystem.getDevice().createTextureView(this.depthAfterTexture);
            this.maskTexture =
                    this.createTexture("shadow_trail_mask", TextureFormat.RGBA8, width, height);
            this.maskTextureView = RenderSystem.getDevice().createTextureView(this.maskTexture);
            this.trailTextureA =
                    this.createTexture("shadow_trail_accum_a", TextureFormat.RGBA8, width, height);
            this.trailTextureViewA = RenderSystem.getDevice().createTextureView(this.trailTextureA);
            this.trailTextureB =
                    this.createTexture("shadow_trail_accum_b", TextureFormat.RGBA8, width, height);
            this.trailTextureViewB = RenderSystem.getDevice().createTextureView(this.trailTextureB);
            this.lastWidth = width;
            this.lastHeight = height;
            this.useTrailA = true;
        }
    }

    private GpuTexture createTexture(String name, TextureFormat format, int width, int height) {
        return RenderSystem.getDevice()
                .createTexture(() -> "diadlo:" + name, 13, format, width, height, 1, 1);
    }

    private void cleanupTextures() {
        this.closeView(this.sceneBeforeTextureView);
        this.sceneBeforeTextureView = null;
        this.closeTex(this.sceneBeforeTexture);
        this.sceneBeforeTexture = null;
        this.closeView(this.sceneAfterTextureView);
        this.sceneAfterTextureView = null;
        this.closeTex(this.sceneAfterTexture);
        this.sceneAfterTexture = null;
        this.closeView(this.depthBeforeTextureView);
        this.depthBeforeTextureView = null;
        this.closeTex(this.depthBeforeTexture);
        this.depthBeforeTexture = null;
        this.closeView(this.depthAfterTextureView);
        this.depthAfterTextureView = null;
        this.closeTex(this.depthAfterTexture);
        this.depthAfterTexture = null;
        this.closeView(this.maskTextureView);
        this.maskTextureView = null;
        this.closeTex(this.maskTexture);
        this.maskTexture = null;
        this.closeView(this.trailTextureViewA);
        this.trailTextureViewA = null;
        this.closeTex(this.trailTextureA);
        this.trailTextureA = null;
        this.closeView(this.trailTextureViewB);
        this.trailTextureViewB = null;
        this.closeTex(this.trailTextureB);
        this.trailTextureB = null;
    }

    private void closeView(GpuTextureView v) {
        if (v != null) {
            v.close();
        }
    }

    private void closeTex(GpuTexture t) {
        if (t != null) {
            t.close();
        }
    }

    public void captureSceneBefore() {
        if (this.enabled) {
            this.ensureInitialized();
            Framebuffer fb = this.client.getFramebuffer();
            if (fb != null && fb.getColorAttachment() != null) {
                int width = fb.textureWidth;
                int height = fb.textureHeight;
                this.ensureTextures(width, height);
                CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                encoder.copyTextureToTexture(
                        fb.getColorAttachment(),
                        this.sceneBeforeTexture,
                        0,
                        0,
                        0,
                        0,
                        0,
                        width,
                        height);
                if (fb.getDepthAttachment() != null) {
                    encoder.copyTextureToTexture(
                            fb.getDepthAttachment(),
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

    public void captureSceneAfterAndRender() {
        if (this.enabled && this.capturing) {
            Framebuffer fb = this.client.getFramebuffer();
            if (fb != null && fb.getColorAttachment() != null) {
                CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                encoder.copyTextureToTexture(
                        fb.getColorAttachment(),
                        this.sceneAfterTexture,
                        0,
                        0,
                        0,
                        0,
                        0,
                        this.lastWidth,
                        this.lastHeight);
                if (fb.getDepthAttachment() != null) {
                    encoder.copyTextureToTexture(
                            fb.getDepthAttachment(),
                            this.depthAfterTexture,
                            0,
                            0,
                            0,
                            0,
                            0,
                            this.lastWidth,
                            this.lastHeight);
                }

                this.maskDiff.createMask(
                        this.maskTextureView,
                        this.sceneBeforeTextureView,
                        this.sceneAfterTextureView,
                        this.depthBeforeTextureView,
                        this.depthAfterTextureView,
                        this.lastWidth,
                        this.lastHeight);
                GpuTextureView prevTrailView =
                        this.useTrailA ? this.trailTextureViewA : this.trailTextureViewB;
                GpuTextureView nextTrailView =
                        this.useTrailA ? this.trailTextureViewB : this.trailTextureViewA;
                this.trailAccum.accumulate(
                        nextTrailView, prevTrailView, this.maskTextureView, this.trailDecay);
                this.useTrailA = !this.useTrailA;
                GpuTextureView currentTrailView =
                        this.useTrailA ? this.trailTextureViewA : this.trailTextureViewB;
                GpuTexture currentTrailTex =
                        this.useTrailA ? this.trailTextureA : this.trailTextureB;
                GpuTextureView blurredTrail =
                        this.blurPipeline.blur(
                                currentTrailTex,
                                currentTrailView,
                                this.lastWidth,
                                this.lastHeight,
                                this.blurIterations,
                                this.shadowSoftness);
                if (blurredTrail == null) {
                    this.capturing = false;
                } else {
                    GpuTextureView blurredScene =
                            this.itemBlurPipeline.blur(
                                    this.sceneAfterTexture,
                                    this.sceneAfterTextureView,
                                    this.lastWidth,
                                    this.lastHeight,
                                    this.blurIterations,
                                    this.shadowSoftness);
                    if (blurredScene == null) {
                        blurredScene = this.sceneAfterTextureView;
                    }

                    this.composite.composite(
                            fb.getColorAttachmentView(),
                            this.sceneAfterTextureView,
                            this.maskTextureView,
                            blurredTrail,
                            blurredScene,
                            this.lastWidth,
                            this.lastHeight,
                            this.shadowColor,
                            this.shadowOpacity,
                            this.shadowSoftness,
                            this.trailIntensity,
                            this.itemBlurAmount);
                    this.capturing = false;
                }
            } else {
                this.capturing = false;
            }
        }
    }

    public void invalidate() {
        this.cleanupTextures();
        if (this.maskDiff != null) {
            this.maskDiff.close();
            this.maskDiff = null;
        }

        if (this.blurPipeline != null) {
            this.blurPipeline.close();
            this.blurPipeline = null;
        }

        if (this.itemBlurPipeline != null) {
            this.itemBlurPipeline.close();
            this.itemBlurPipeline = null;
        }

        if (this.trailAccum != null) {
            this.trailAccum.close();
            this.trailAccum = null;
        }

        if (this.composite != null) {
            this.composite.close();
            this.composite = null;
        }

        this.lastWidth = 0;
        this.lastHeight = 0;
        this.initialized = false;
        this.capturing = false;
    }
}
