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

public class SaturationPipeline {
    private static final Identifier PIPELINE_ID = Identifier.of("diadlo", "pipeline/saturation");
    private static final Identifier VERTEX_SHADER = Identifier.of("diadlo", "core/saturation");
    private static final Identifier FRAGMENT_SHADER = Identifier.of("diadlo", "core/saturation");
    private static final BlendFunction REPLACE_BLEND =
            new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    private static final RenderPipeline PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {
                                        RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET
                                    })
                            .withLocation(PIPELINE_ID)
                            .withVertexShader(VERTEX_SHADER)
                            .withFragmentShader(FRAGMENT_SHADER)
                            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                            .withUniform("SaturationData", UniformType.UNIFORM_BUFFER)
                            .withSampler("SceneSampler")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final int BUFFER_SIZE = 16;
    private GpuBuffer uniformBuffer;
    private GpuBuffer dummyVertexBuffer;
    private ByteBuffer dataBuffer;
    private GpuTexture sceneCopyTexture;
    private GpuTextureView sceneCopyTextureView;
    private int lastWidth = 0;
    private int lastHeight = 0;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.dataBuffer = MemoryUtil.memAlloc(16);
            ByteBuffer dummyData = MemoryUtil.memAlloc(4);
            dummyData.putInt(0);
            dummyData.flip();
            this.dummyVertexBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:saturation_dummy_vertex", 32, dummyData);
            MemoryUtil.memFree(dummyData);
            this.initialized = true;
        }
    }

    private void ensureTextures(int width, int height) {
        if (width != this.lastWidth || height != this.lastHeight || this.sceneCopyTexture == null) {
            this.cleanupTextures();
            this.sceneCopyTexture =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:saturation_scene_copy",
                                    13,
                                    TextureFormat.RGBA8,
                                    width,
                                    height,
                                    1,
                                    1);
            this.sceneCopyTextureView =
                    RenderSystem.getDevice().createTextureView(this.sceneCopyTexture);
            this.lastWidth = width;
            this.lastHeight = height;
        }
    }

    private void cleanupTextures() {
        if (this.sceneCopyTextureView != null) {
            this.sceneCopyTextureView.close();
            this.sceneCopyTextureView = null;
        }

        if (this.sceneCopyTexture != null) {
            this.sceneCopyTexture.close();
            this.sceneCopyTexture = null;
        }
    }

    public void applySaturation(MinecraftClient mc, float saturation) {
        if (saturation != 1.0F) {
            Framebuffer mainFb = mc.getFramebuffer();
            if (mainFb != null && mainFb.getColorAttachment() != null) {
                int width = mainFb.textureWidth;
                int height = mainFb.textureHeight;
                if (width > 0 && height > 0) {
                    this.ensureInitialized();
                    this.ensureTextures(width, height);
                    CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                    encoder.copyTextureToTexture(
                            mainFb.getColorAttachment(),
                            this.sceneCopyTexture,
                            0,
                            0,
                            0,
                            0,
                            0,
                            width,
                            height);
                    this.prepareUniformData(saturation);
                    int size = this.dataBuffer.remaining();
                    if (this.uniformBuffer == null || this.uniformBuffer.size() < size) {
                        if (this.uniformBuffer != null) {
                            this.uniformBuffer.close();
                        }

                        this.uniformBuffer =
                                RenderSystem.getDevice()
                                        .createBuffer(
                                                () -> "diadlo:saturation_uniform", 136, size);
                    }

                    encoder.writeToBuffer(this.uniformBuffer.slice(), this.dataBuffer);
                    GpuBufferSlice dynamicTransforms =
                            RenderSystem.getDynamicUniforms()
                                    .write(
                                            RenderSystem.getModelViewMatrix(),
                                            COLOR_MODULATOR,
                                            MODEL_OFFSET,
                                            TEXTURE_MATRIX);
                    GpuSampler linearSampler =
                            RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                    GpuTextureView targetView = mainFb.getColorAttachmentView();
                    RenderPass renderPass =
                            encoder.createRenderPass(
                                    () -> "diadlo:saturation_pass",
                                    targetView,
                                    OptionalInt.empty());

                    try {
                        renderPass.setPipeline(PIPELINE);
                        renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
                        renderPass.bindTexture(
                                "SceneSampler", this.sceneCopyTextureView, linearSampler);
                        RenderSystem.bindDefaultUniforms(renderPass);
                        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
                        renderPass.setUniform("SaturationData", this.uniformBuffer);
                        renderPass.draw(0, 6);
                    } catch (Throwable var15) {
                        if (renderPass != null) {
                            try {
                                renderPass.close();
                            } catch (Throwable var14) {
                                var15.addSuppressed(var14);
                            }
                        }

                        throw var15;
                    }

                    if (renderPass != null) {
                        renderPass.close();
                    }
                }
            }
        }
    }

    private void prepareUniformData(float saturation) {
        this.dataBuffer.clear();
        this.dataBuffer.putFloat(saturation);
        this.dataBuffer.putFloat(0.0F);
        this.dataBuffer.putFloat(0.0F);
        this.dataBuffer.putFloat(0.0F);
        this.dataBuffer.flip();
    }

    public void close() {
        this.cleanupTextures();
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
