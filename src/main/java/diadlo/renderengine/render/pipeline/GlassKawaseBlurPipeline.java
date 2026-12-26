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

public class GlassKawaseBlurPipeline {
    private static final Identifier DOWN_PIPELINE_ID =
            Identifier.of("diadlo", "pipeline/glass_kawase_down");
    private static final Identifier DOWN_VERTEX_SHADER =
            Identifier.of("diadlo", "core/glass_kawase_down");
    private static final Identifier DOWN_FRAGMENT_SHADER =
            Identifier.of("diadlo", "core/glass_kawase_down");
    private static final Identifier UP_PIPELINE_ID =
            Identifier.of("diadlo", "pipeline/glass_kawase_up");
    private static final Identifier UP_VERTEX_SHADER =
            Identifier.of("diadlo", "core/glass_kawase_up");
    private static final Identifier UP_FRAGMENT_SHADER =
            Identifier.of("diadlo", "core/glass_kawase_up");
    private static final BlendFunction REPLACE_BLEND =
            new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final RenderPipeline DOWN_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {
                                        RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET
                                    })
                            .withLocation(DOWN_PIPELINE_ID)
                            .withVertexShader(DOWN_VERTEX_SHADER)
                            .withFragmentShader(DOWN_FRAGMENT_SHADER)
                            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                            .withUniform("KawaseData", UniformType.UNIFORM_BUFFER)
                            .withSampler("Sampler0")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final RenderPipeline UP_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {
                                        RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET
                                    })
                            .withLocation(UP_PIPELINE_ID)
                            .withVertexShader(UP_VERTEX_SHADER)
                            .withFragmentShader(UP_FRAGMENT_SHADER)
                            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                            .withUniform("KawaseData", UniformType.UNIFORM_BUFFER)
                            .withSampler("Sampler0")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final int MAX_ITERATIONS = 8;
    private static final int BUFFER_SIZE = 32;
    private GpuBuffer uniformBuffer;
    private GpuBuffer dummyVertexBuffer;
    private ByteBuffer dataBuffer;
    private GpuTexture[] downTextures;
    private GpuTextureView[] downTextureViews;
    private GpuTexture[] upTextures;
    private GpuTextureView[] upTextureViews;
    private int[] downWidths;
    private int[] downHeights;
    private int[] upWidths;
    private int[] upHeights;
    private GpuTexture finalTexture;
    private GpuTextureView finalTextureView;
    private int lastWidth = 0;
    private int lastHeight = 0;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.dataBuffer = MemoryUtil.memAlloc(32);
            ByteBuffer dummyData = MemoryUtil.memAlloc(4);
            dummyData.putInt(0);
            dummyData.flip();
            this.dummyVertexBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:glass_kawase_dummy_vertex", 32, dummyData);
            MemoryUtil.memFree(dummyData);
            this.downTextures = new GpuTexture[8];
            this.downTextureViews = new GpuTextureView[8];
            this.upTextures = new GpuTexture[8];
            this.upTextureViews = new GpuTextureView[8];
            this.downWidths = new int[8];
            this.downHeights = new int[8];
            this.upWidths = new int[8];
            this.upHeights = new int[8];
            this.initialized = true;
        }
    }

    private void ensureFramebuffers(int width, int height) {
        if (width != this.lastWidth || height != this.lastHeight) {
            this.cleanupFramebuffers();
            this.finalTexture =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:glass_kawase_final",
                                    13,
                                    TextureFormat.RGBA8,
                                    width,
                                    height,
                                    1,
                                    1);
            this.finalTextureView = RenderSystem.getDevice().createTextureView(this.finalTexture);
            int currentWidth = width;
            int currentHeight = height;
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.clearColorTexture(this.finalTexture, 0);

            for (int i = 0; i < 8; i++) {
                int finalIndex = i;
                currentWidth = Math.max(1, currentWidth / 2);
                currentHeight = Math.max(1, currentHeight / 2);
                this.downWidths[i] = currentWidth;
                this.downHeights[i] = currentHeight;
                this.upWidths[i] = currentWidth;
                this.upHeights[i] = currentHeight;
                this.downTextures[i] =
                        RenderSystem.getDevice()
                                .createTexture(
                                        () -> "diadlo:glass_kawase_down_" + finalIndex,
                                        13,
                                        TextureFormat.RGBA8,
                                        currentWidth,
                                        currentHeight,
                                        1,
                                        1);
                this.downTextureViews[i] =
                        RenderSystem.getDevice().createTextureView(this.downTextures[i]);
                encoder.clearColorTexture(this.downTextures[i], 0);
                this.upTextures[i] =
                        RenderSystem.getDevice()
                                .createTexture(
                                        () -> "diadlo:glass_kawase_up_" + finalIndex,
                                        13,
                                        TextureFormat.RGBA8,
                                        currentWidth,
                                        currentHeight,
                                        1,
                                        1);
                this.upTextureViews[i] =
                        RenderSystem.getDevice().createTextureView(this.upTextures[i]);
                encoder.clearColorTexture(this.upTextures[i], 0);
            }

            this.lastWidth = width;
            this.lastHeight = height;
        }
    }

    private void cleanupFramebuffers() {
        if (this.finalTextureView != null) {
            this.finalTextureView.close();
            this.finalTextureView = null;
        }

        if (this.finalTexture != null) {
            this.finalTexture.close();
            this.finalTexture = null;
        }

        if (this.downTextureViews != null) {
            for (int i = 0; i < 8; i++) {
                if (this.downTextureViews[i] != null) {
                    this.downTextureViews[i].close();
                    this.downTextureViews[i] = null;
                }

                if (this.downTextures[i] != null) {
                    this.downTextures[i].close();
                    this.downTextures[i] = null;
                }

                if (this.upTextureViews[i] != null) {
                    this.upTextureViews[i].close();
                    this.upTextureViews[i] = null;
                }

                if (this.upTextures[i] != null) {
                    this.upTextures[i].close();
                    this.upTextures[i] = null;
                }
            }
        }
    }

    public GpuTextureView blur(
            GpuTexture sourceTexture,
            GpuTextureView sourceView,
            int width,
            int height,
            int iterations,
            float offset) {
        if (sourceTexture != null && sourceView != null) {
            this.ensureInitialized();
            this.ensureFramebuffers(width, height);
            iterations = Math.min(iterations, 8);
            if (iterations < 1) {
                iterations = 1;
            }

            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            GpuSampler sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
            GpuTextureView currentSource = sourceView;
            int currentWidth = width;
            int currentHeight = height;

            for (int i = 0; i < iterations; i++) {
                int targetWidth = this.downWidths[i];
                int targetHeight = this.downHeights[i];
                this.prepareUniformData(currentWidth, currentHeight, offset);
                int size = this.dataBuffer.remaining();
                if (this.uniformBuffer == null || this.uniformBuffer.size() < size) {
                    if (this.uniformBuffer != null) {
                        this.uniformBuffer.close();
                    }

                    this.uniformBuffer =
                            RenderSystem.getDevice()
                                    .createBuffer(() -> "diadlo:glass_kawase_uniform", 136, size);
                }

                encoder.writeToBuffer(this.uniformBuffer.slice(), this.dataBuffer);
                GpuBufferSlice dynamicTransforms =
                        RenderSystem.getDynamicUniforms()
                                .write(
                                        RenderSystem.getModelViewMatrix(),
                                        COLOR_MODULATOR,
                                        MODEL_OFFSET,
                                        TEXTURE_MATRIX);
                final int capturedFrameIndex = i;
                RenderPass renderPass =
                        encoder.createRenderPass(
                                () -> "diadlo:glass_kawase_down_pass_" + capturedFrameIndex,
                                this.downTextureViews[i],
                                OptionalInt.empty());

                try {
                    renderPass.setPipeline(DOWN_PIPELINE);
                    renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
                    renderPass.bindTexture("Sampler0", currentSource, sampler);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", dynamicTransforms);
                    renderPass.setUniform("KawaseData", this.uniformBuffer);
                    renderPass.draw(0, 6);
                } catch (Throwable var26) {
                    if (renderPass != null) {
                        try {
                            renderPass.close();
                        } catch (Throwable var23) {
                            var26.addSuppressed(var23);
                        }
                    }

                    throw var26;
                }

                if (renderPass != null) {
                    renderPass.close();
                }

                currentSource = this.downTextureViews[i];
                currentWidth = targetWidth;
                currentHeight = targetHeight;
            }

            for (int i = iterations - 1; i >= 0; i--) {
                int finalIndex = i;
                this.prepareUniformData(currentWidth, currentHeight, offset);
                encoder.writeToBuffer(this.uniformBuffer.slice(), this.dataBuffer);
                GpuBufferSlice dynamicTransforms =
                        RenderSystem.getDynamicUniforms()
                                .write(
                                        RenderSystem.getModelViewMatrix(),
                                        COLOR_MODULATOR,
                                        MODEL_OFFSET,
                                        TEXTURE_MATRIX);
                RenderPass renderPass =
                        encoder.createRenderPass(
                                () -> "diadlo:glass_kawase_up_pass_" + finalIndex,
                                this.upTextureViews[i],
                                OptionalInt.empty());

                try {
                    renderPass.setPipeline(UP_PIPELINE);
                    renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
                    renderPass.bindTexture("Sampler0", currentSource, sampler);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", dynamicTransforms);
                    renderPass.setUniform("KawaseData", this.uniformBuffer);
                    renderPass.draw(0, 6);
                } catch (Throwable var251) {
                    if (renderPass != null) {
                        try {
                            renderPass.close();
                        } catch (Throwable var221) {
                            var251.addSuppressed(var221);
                        }
                    }

                    throw var251;
                }

                if (renderPass != null) {
                    renderPass.close();
                }

                currentSource = this.upTextureViews[i];
                currentWidth = this.upWidths[i];
                currentHeight = this.upHeights[i];
            }

            this.prepareUniformData(currentWidth, currentHeight, offset);
            encoder.writeToBuffer(this.uniformBuffer.slice(), this.dataBuffer);
            GpuBufferSlice dynamicTransforms =
                    RenderSystem.getDynamicUniforms()
                            .write(
                                    RenderSystem.getModelViewMatrix(),
                                    COLOR_MODULATOR,
                                    MODEL_OFFSET,
                                    TEXTURE_MATRIX);
            RenderPass renderPass =
                    encoder.createRenderPass(
                            () -> "diadlo:glass_kawase_final_pass",
                            this.finalTextureView,
                            OptionalInt.empty());

            try {
                renderPass.setPipeline(UP_PIPELINE);
                renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
                renderPass.bindTexture("Sampler0", currentSource, sampler);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", dynamicTransforms);
                renderPass.setUniform("KawaseData", this.uniformBuffer);
                renderPass.draw(0, 6);
            } catch (Throwable var241) {
                if (renderPass != null) {
                    try {
                        renderPass.close();
                    } catch (Throwable var211) {
                        var241.addSuppressed(var211);
                    }
                }

                throw var241;
            }

            if (renderPass != null) {
                renderPass.close();
            }

            return this.finalTextureView;
        } else {
            return null;
        }
    }

    private void prepareUniformData(int width, int height, float offset) {
        this.dataBuffer.clear();
        this.dataBuffer.putFloat(width);
        this.dataBuffer.putFloat(height);
        this.dataBuffer.putFloat(offset);
        this.dataBuffer.putFloat(0.0F);
        this.dataBuffer.flip();
    }

    public void close() {
        this.cleanupFramebuffers();
        if (this.uniformBuffer != null) {
            this.uniformBuffer.close();
            this.uniformBuffer = null;
        }

        if (this.dummyVertexBuffer != null) {
            this.dummyVertexBuffer.close();
            this.dummyVertexBuffer = null;
        }

        if (this.dataBuffer != null) {
            MemoryUtil.memFree(this.dataBuffer);
            this.dataBuffer = null;
        }

        this.initialized = false;
    }
}
