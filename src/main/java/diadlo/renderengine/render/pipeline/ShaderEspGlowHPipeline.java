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
import com.mojang.blaze3d.textures.GpuTextureView;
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

public class ShaderEspGlowHPipeline {
    private static final Identifier PIPELINE_ID = Identifier.of("diadlo", "pipeline/esp_glow_h");
    private static final Identifier VERTEX_SHADER = Identifier.of("diadlo", "core/esp_glow_h");
    private static final Identifier FRAGMENT_SHADER = Identifier.of("diadlo", "core/esp_glow_h");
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
                            .withUniform("GlowHData", UniformType.UNIFORM_BUFFER)
                            .withSampler("DiffuseSampler")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final int BUFFER_SIZE = 32;
    private GpuBuffer uniformBuffer;
    private GpuBuffer dummyVertexBuffer;
    private ByteBuffer dataBuffer;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.dataBuffer = MemoryUtil.memAlloc(32);
            ByteBuffer dummyData = MemoryUtil.memAlloc(4);
            dummyData.putInt(0);
            dummyData.flip();
            this.dummyVertexBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:esp_glow_h_dummy_vertex", 32, dummyData);
            MemoryUtil.memFree(dummyData);
            this.initialized = true;
        }
    }

    public void render(
            GpuTextureView targetView,
            GpuTextureView diffuseView,
            int width,
            int height,
            int noAlphaMode,
            int glowQuality,
            float glowRadius) {
        this.ensureInitialized();
        this.prepareUniformData(width, height, noAlphaMode, glowQuality, glowRadius);
        int size = this.dataBuffer.remaining();
        if (this.uniformBuffer == null || this.uniformBuffer.size() < size) {
            if (this.uniformBuffer != null) {
                this.uniformBuffer.close();
            }

            this.uniformBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:esp_glow_h_uniform", 136, size);
        }

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.writeToBuffer(this.uniformBuffer.slice(), this.dataBuffer);
        GpuBufferSlice dynamicTransforms =
                RenderSystem.getDynamicUniforms()
                        .write(
                                RenderSystem.getModelViewMatrix(),
                                COLOR_MODULATOR,
                                MODEL_OFFSET,
                                TEXTURE_MATRIX);
        GpuSampler linearSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
        RenderPass renderPass =
                encoder.createRenderPass(
                        () -> "diadlo:esp_glow_h_pass", targetView, OptionalInt.of(0));

        try {
            renderPass.setPipeline(PIPELINE);
            renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
            renderPass.bindTexture("DiffuseSampler", diffuseView, linearSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", dynamicTransforms);
            renderPass.setUniform("GlowHData", this.uniformBuffer);
            renderPass.draw(0, 6);
        } catch (Throwable var16) {
            if (renderPass != null) {
                try {
                    renderPass.close();
                } catch (Throwable var15) {
                    var16.addSuppressed(var15);
                }
            }

            throw var16;
        }

        if (renderPass != null) {
            renderPass.close();
        }
    }

    private void prepareUniformData(
            int width, int height, int noAlphaMode, int glowQuality, float glowRadius) {
        this.dataBuffer.clear();
        this.dataBuffer.putFloat(noAlphaMode);
        this.dataBuffer.putFloat(glowQuality);
        this.dataBuffer.putFloat(glowRadius);
        this.dataBuffer.putFloat(0.0F);
        this.dataBuffer.putFloat(width);
        this.dataBuffer.putFloat(height);
        this.dataBuffer.putFloat(0.0F);
        this.dataBuffer.putFloat(0.0F);
        this.dataBuffer.flip();
    }

    public void close() {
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
