package diadlo.renderengine.render.pipeline;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.OptionalInt;

public class FogBlurPipeline {
    private static final Identifier GAUSS_ID =
            Identifier.of("diadlo", "pipeline/fogblur_gaussian");
    private static final Identifier GAUSS_ID2 =
            Identifier.of("diadlo", "pipeline/fogblur_gaussian2");
    private static final Identifier COMPOSITE_ID =
            Identifier.of("diadlo", "pipeline/fogblur_composite");
    private static final Identifier TINT_ID = Identifier.of("diadlo", "pipeline/fogblur_tint");
    private static final Identifier VSH = Identifier.of("diadlo", "core/fogblur");
    private static final Identifier GAUSS_FSH = Identifier.of("diadlo", "core/fogblur_gaussian");
    private static final Identifier COMPOSITE_FSH =
            Identifier.of("diadlo", "core/fogblur_composite");
    private static final Identifier TINT_FSH = Identifier.of("diadlo", "core/fogblur_tint");
    private static final BlendFunction REPLACE_BLEND =
            new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final RenderPipeline GAUSS_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {
                                        RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET
                                    })
                            .withLocation(GAUSS_ID)
                            .withVertexShader(VSH)
                            .withFragmentShader(GAUSS_FSH)
                            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                            .withUniform("BlurData", UniformType.UNIFORM_BUFFER)
                            .withSampler("SceneSampler")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final RenderPipeline GAUSS_PIPELINE2 =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {
                                        RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET
                                    })
                            .withLocation(GAUSS_ID2)
                            .withVertexShader(VSH)
                            .withFragmentShader(GAUSS_FSH)
                            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                            .withUniform("BlurData", UniformType.UNIFORM_BUFFER)
                            .withSampler("SceneSampler")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final RenderPipeline COMPOSITE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {
                                        RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET
                                    })
                            .withLocation(COMPOSITE_ID)
                            .withVertexShader(VSH)
                            .withFragmentShader(COMPOSITE_FSH)
                            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                            .withUniform("DepthData", UniformType.UNIFORM_BUFFER)
                            .withSampler("BlurSampler")
                            .withSampler("DepthSampler")
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final RenderPipeline TINT_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {
                                        RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET
                                    })
                            .withLocation(TINT_ID)
                            .withVertexShader(VSH)
                            .withFragmentShader(TINT_FSH)
                            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                            .withUniform("TintData", UniformType.UNIFORM_BUFFER)
                            .withSampler("SceneSampler")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private GpuBuffer dummyVertexBuffer;
    private GpuBuffer blurUboH;
    private GpuBuffer blurUboV;
    private GpuBuffer depthUbo;
    private GpuBuffer tintUbo;
    private ByteBuffer scratch;
    private GpuTexture sceneCopy;
    private GpuTexture depthCopy;
    private GpuTexture fbo1;
    private GpuTexture fbo2;
    private GpuTexture tintTex;
    private GpuTextureView sceneCopyView;
    private GpuTextureView depthCopyView;
    private GpuTextureView fbo1View;
    private GpuTextureView fbo2View;
    private GpuTextureView tintView;
    private int lastW = -1;
    private int lastH = -1;
    private boolean initialized = false;
    private final long startTime = System.currentTimeMillis();

    private void ensureInitialized() {
        if (!this.initialized) {
            this.scratch = MemoryUtil.memAlloc(48);
            ByteBuffer dummy = MemoryUtil.memAlloc(4);
            dummy.putInt(0);
            dummy.flip();
            this.dummyVertexBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:fogblur_dummy_vertex", 32, dummy);
            MemoryUtil.memFree(dummy);
            this.blurUboH =
                    RenderSystem.getDevice().createBuffer(() -> "diadlo:fogblur_ubo_h", 136, 48L);
            this.blurUboV =
                    RenderSystem.getDevice().createBuffer(() -> "diadlo:fogblur_ubo_v", 136, 48L);
            this.depthUbo =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:fogblur_ubo_depth", 136, 16L);
            this.tintUbo =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:fogblur_ubo_tint", 136, 32L);
            this.initialized = true;
        }
    }

    private void ensureTextures(int w, int h) {
        if (w != this.lastW || h != this.lastH || this.sceneCopy == null) {
            this.cleanupTextures();
            int rtUsage = 13;
            this.sceneCopy =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:fogblur_scene",
                                    5,
                                    TextureFormat.RGBA8,
                                    w,
                                    h,
                                    1,
                                    1);
            this.depthCopy =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:fogblur_depth",
                                    5,
                                    TextureFormat.DEPTH32,
                                    w,
                                    h,
                                    1,
                                    1);
            this.fbo1 =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:fogblur_fbo1",
                                    rtUsage,
                                    TextureFormat.RGBA8,
                                    w,
                                    h,
                                    1,
                                    1);
            this.fbo2 =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:fogblur_fbo2",
                                    rtUsage,
                                    TextureFormat.RGBA8,
                                    w,
                                    h,
                                    1,
                                    1);
            this.tintTex =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:fogblur_tint",
                                    rtUsage,
                                    TextureFormat.RGBA8,
                                    w,
                                    h,
                                    1,
                                    1);
            this.sceneCopyView = RenderSystem.getDevice().createTextureView(this.sceneCopy);
            this.depthCopyView = RenderSystem.getDevice().createTextureView(this.depthCopy);
            this.fbo1View = RenderSystem.getDevice().createTextureView(this.fbo1);
            this.fbo2View = RenderSystem.getDevice().createTextureView(this.fbo2);
            this.tintView = RenderSystem.getDevice().createTextureView(this.tintTex);
            this.lastW = w;
            this.lastH = h;
        }
    }

    private void cleanupTextures() {
        if (this.sceneCopyView != null) {
            this.sceneCopyView.close();
            this.sceneCopyView = null;
        }

        if (this.depthCopyView != null) {
            this.depthCopyView.close();
            this.depthCopyView = null;
        }

        if (this.fbo1View != null) {
            this.fbo1View.close();
            this.fbo1View = null;
        }

        if (this.fbo2View != null) {
            this.fbo2View.close();
            this.fbo2View = null;
        }

        if (this.tintView != null) {
            this.tintView.close();
            this.tintView = null;
        }

        if (this.sceneCopy != null) {
            this.sceneCopy.close();
            this.sceneCopy = null;
        }

        if (this.depthCopy != null) {
            this.depthCopy.close();
            this.depthCopy = null;
        }

        if (this.fbo1 != null) {
            this.fbo1.close();
            this.fbo1 = null;
        }

        if (this.fbo2 != null) {
            this.fbo2.close();
            this.fbo2 = null;
        }

        if (this.tintTex != null) {
            this.tintTex.close();
            this.tintTex = null;
        }

        this.lastW = -1;
        this.lastH = -1;
    }

    public void apply(
            MinecraftClient mc,
            float strength,
            float distance,
            boolean linear,
            boolean usePuke,
            float pukeOpacity,
            float pukeSaturation,
            float pukeBrightness) {
        Framebuffer mainFb = mc.getFramebuffer();
        if (mainFb != null
                && mainFb.getColorAttachment() != null
                && mainFb.getDepthAttachment() != null) {
            int w = mainFb.textureWidth;
            int h = mainFb.textureHeight;
            if (w > 0 && h > 0) {
                this.ensureInitialized();
                this.ensureTextures(w, h);
                CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                encoder.copyTextureToTexture(
                        mainFb.getColorAttachment(), this.sceneCopy, 0, 0, 0, 0, 0, w, h);
                encoder.copyTextureToTexture(
                        mainFb.getDepthAttachment(), this.depthCopy, 0, 0, 0, 0, 0, w, h);
                float sigma = Math.max(0.5F, strength);
                float sqrt2PI = 2.50662F;
                float gy = (float) Math.exp(-0.5F / (sigma * sigma));
                float g0 = 1.0F / (sqrt2PI * sigma);
                int support = (int) Math.ceil(sigma * 3.0F);
                this.writeBlurUbo(
                        encoder,
                        this.blurUboH,
                        1.0F,
                        0.0F,
                        1.0F / w,
                        1.0F / h,
                        g0,
                        gy,
                        gy * gy,
                        support,
                        linear);
                this.writeBlurUbo(
                        encoder,
                        this.blurUboV,
                        0.0F,
                        1.0F,
                        1.0F / w,
                        1.0F / h,
                        g0,
                        gy,
                        gy * gy,
                        support,
                        linear);
                GpuBufferSlice dyn =
                        RenderSystem.getDynamicUniforms()
                                .write(
                                        RenderSystem.getModelViewMatrix(),
                                        COLOR_MODULATOR,
                                        MODEL_OFFSET,
                                        TEXTURE_MATRIX);
                GpuSampler sampler =
                        RenderSystem.getSamplerCache()
                                .get(linear ? FilterMode.LINEAR : FilterMode.NEAREST);
                GpuSampler nearest = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
                GpuTextureView blurSource = this.sceneCopyView;
                if (usePuke) {
                    float time = (float) (System.nanoTime() - this.startTime * 1000000L) / 1.0E9F;
                    float yaw = mc.player != null ? mc.player.getYaw() : 0.0F;
                    float pitch = mc.player != null ? mc.player.getPitch() : 0.0F;
                    this.scratch.clear();
                    this.scratch
                            .putFloat(pukeSaturation)
                            .putFloat(pukeBrightness)
                            .putFloat(pukeOpacity)
                            .putFloat(time);
                    this.scratch.putFloat(yaw).putFloat(pitch).putFloat(0.0F).putFloat(0.0F);
                    this.scratch.flip();
                    encoder.writeToBuffer(this.tintUbo.slice(), this.scratch);
                    RenderPass pass =
                            encoder.createRenderPass(
                                    () -> "diadlo:fogblur_tint",
                                    this.tintView,
                                    OptionalInt.empty());

                    try {
                        pass.setPipeline(TINT_PIPELINE);
                        pass.setVertexBuffer(0, this.dummyVertexBuffer);
                        pass.bindTexture("SceneSampler", this.sceneCopyView, sampler);
                        RenderSystem.bindDefaultUniforms(pass);
                        pass.setUniform("DynamicTransforms", dyn);
                        pass.setUniform("TintData", this.tintUbo);
                        pass.draw(0, 6);
                    } catch (Throwable var38) {
                        if (pass != null) {
                            try {
                                pass.close();
                            } catch (Throwable var34) {
                                var38.addSuppressed(var34);
                            }
                        }

                        throw var38;
                    }

                    if (pass != null) {
                        pass.close();
                    }

                    blurSource = this.tintView;
                }

                RenderPass pass =
                        encoder.createRenderPass(
                                () -> "diadlo:fogblur_h", this.fbo1View, OptionalInt.empty());

                try {
                    pass.setPipeline(GAUSS_PIPELINE);
                    pass.setVertexBuffer(0, this.dummyVertexBuffer);
                    pass.bindTexture("SceneSampler", blurSource, sampler);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", dyn);
                    pass.setUniform("BlurData", this.blurUboH);
                    pass.draw(0, 6);
                } catch (Throwable var37) {
                    if (pass != null) {
                        try {
                            pass.close();
                        } catch (Throwable var33) {
                            var37.addSuppressed(var33);
                        }
                    }

                    throw var37;
                }

                if (pass != null) {
                    pass.close();
                }

                pass =
                        encoder.createRenderPass(
                                () -> "diadlo:fogblur_v", this.fbo2View, OptionalInt.empty());

                try {
                    pass.setPipeline(GAUSS_PIPELINE2);
                    pass.setVertexBuffer(0, this.dummyVertexBuffer);
                    pass.bindTexture("SceneSampler", this.fbo1View, sampler);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", dyn);
                    pass.setUniform("BlurData", this.blurUboV);
                    pass.draw(0, 6);
                } catch (Throwable var36) {
                    if (pass != null) {
                        try {
                            pass.close();
                        } catch (Throwable var32) {
                            var36.addSuppressed(var32);
                        }
                    }

                    throw var36;
                }

                if (pass != null) {
                    pass.close();
                }

                float near = 0.05F;
                float far = mc.gameRenderer.getFarPlaneDistance();
                float minThreshold = 0.1F * distance / 100.0F;
                float maxThreshold = 0.28F * distance / 100.0F;
                if (maxThreshold <= minThreshold) {
                    maxThreshold = minThreshold + 0.001F;
                }

                this.scratch.clear();
                this.scratch
                        .putFloat(near)
                        .putFloat(far)
                        .putFloat(minThreshold)
                        .putFloat(maxThreshold);
                this.scratch.flip();
                encoder.writeToBuffer(this.depthUbo.slice(), this.scratch);
                GpuTextureView targetView = mainFb.getColorAttachmentView();
                RenderPass passx =
                        encoder.createRenderPass(
                                () -> "diadlo:fogblur_composite", targetView, OptionalInt.empty());

                try {
                    passx.setPipeline(COMPOSITE_PIPELINE);
                    passx.setVertexBuffer(0, this.dummyVertexBuffer);
                    passx.bindTexture("BlurSampler", this.fbo2View, sampler);
                    passx.bindTexture("DepthSampler", this.depthCopyView, nearest);
                    RenderSystem.bindDefaultUniforms(passx);
                    passx.setUniform("DynamicTransforms", dyn);
                    passx.setUniform("DepthData", this.depthUbo);
                    passx.draw(0, 6);
                } catch (Throwable var35) {
                    if (passx != null) {
                        try {
                            passx.close();
                        } catch (Throwable var31) {
                            var35.addSuppressed(var31);
                        }
                    }

                    throw var35;
                }

                if (passx != null) {
                    passx.close();
                }
            }
        }
    }

    private void writeBlurUbo(
            CommandEncoder encoder,
            GpuBuffer ubo,
            float dirX,
            float dirY,
            float texelX,
            float texelY,
            float g0,
            float g1,
            float g2,
            int support,
            boolean linear) {
        this.scratch.clear();
        this.scratch.putFloat(dirX).putFloat(dirY).putFloat(texelX).putFloat(texelY);
        this.scratch.putFloat(g0).putFloat(g1).putFloat(g2).putFloat(support);
        this.scratch.putFloat(linear ? 1.0F : 0.0F).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
        this.scratch.flip();
        encoder.writeToBuffer(ubo.slice(), this.scratch);
    }

    public void close() {
        this.cleanupTextures();
        if (this.blurUboH != null) {
            this.blurUboH.close();
            this.blurUboH = null;
        }

        if (this.blurUboV != null) {
            this.blurUboV.close();
            this.blurUboV = null;
        }

        if (this.depthUbo != null) {
            this.depthUbo.close();
            this.depthUbo = null;
        }

        if (this.tintUbo != null) {
            this.tintUbo.close();
            this.tintUbo = null;
        }

        if (this.dummyVertexBuffer != null) {
            this.dummyVertexBuffer.close();
            this.dummyVertexBuffer = null;
        }

        if (this.scratch != null) {
            MemoryUtil.memFree(this.scratch);
            this.scratch = null;
        }

        this.initialized = false;
    }
}
