package diadlo.renderengine.render.pipeline;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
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

public class ShaderEspCompositePipeline {
    private static final Identifier PIPELINE_ID = Identifier.of("diadlo", "pipeline/esp_default");
    private static final Identifier VERTEX_SHADER = Identifier.of("diadlo", "core/esp_default");
    private static final Identifier FRAGMENT_SHADER = Identifier.of("diadlo", "core/esp_default");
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
                            .withUniform("EspCompositeData", UniformType.UNIFORM_BUFFER)
                            .withSampler("DiffuseSampler")
                            .withSampler("PrevSampler")
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final int BUFFER_SIZE = 96;
    private GpuBuffer uniformBuffer;
    private GpuBuffer dummyVertexBuffer;
    private ByteBuffer dataBuffer;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.dataBuffer = MemoryUtil.memAlloc(96);
            ByteBuffer dummyData = MemoryUtil.memAlloc(4);
            dummyData.putInt(0);
            dummyData.flip();
            this.dummyVertexBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:esp_default_dummy_vertex", 32, dummyData);
            MemoryUtil.memFree(dummyData);
            this.initialized = true;
        }
    }

    public void render(
            GpuTextureView targetView,
            GpuTextureView diffuseView,
            GpuTextureView prevView,
            int width,
            int height,
            float gameTime,
            float timeMult,
            float[] color1,
            float[] color2,
            int noAlphaMode,
            int colorMode,
            int glowQuality,
            float glowRadius,
            float glowAlphaMult,
            boolean glowThinOutline,
            float fillAlphaMult,
            float colorRadius,
            boolean centred,
            float saturation,
            float brightness) {
        this.ensureInitialized();
        this.prepareUniformData(
                width,
                height,
                gameTime,
                timeMult,
                color1,
                color2,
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
        int size = this.dataBuffer.remaining();
        if (this.uniformBuffer == null || this.uniformBuffer.size() < size) {
            if (this.uniformBuffer != null) {
                this.uniformBuffer.close();
            }

            this.uniformBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:esp_default_uniform", 136, size);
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
                        () -> "diadlo:esp_default_pass", targetView, OptionalInt.empty());

        try {
            renderPass.setPipeline(PIPELINE);
            renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
            renderPass.bindTexture("DiffuseSampler", diffuseView, linearSampler);
            renderPass.bindTexture("PrevSampler", prevView, linearSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", dynamicTransforms);
            renderPass.setUniform("EspCompositeData", this.uniformBuffer);
            renderPass.draw(0, 6);
        } catch (Throwable var29) {
            if (renderPass != null) {
                try {
                    renderPass.close();
                } catch (Throwable var28) {
                    var29.addSuppressed(var28);
                }
            }

            throw var29;
        }

        if (renderPass != null) {
            renderPass.close();
        }
    }

    private void prepareUniformData(
            int width,
            int height,
            float gameTime,
            float timeMult,
            float[] c1,
            float[] c2,
            int noAlphaMode,
            int colorMode,
            int glowQuality,
            float glowRadius,
            float glowAlphaMult,
            boolean glowThinOutline,
            float fillAlphaMult,
            float colorRadius,
            boolean centred,
            float saturation,
            float brightness) {
        this.dataBuffer.clear();
        this.dataBuffer.putFloat(gameTime);
        this.dataBuffer.putFloat(timeMult);
        this.dataBuffer.putFloat(width);
        this.dataBuffer.putFloat(height);
        this.dataBuffer.putFloat(c1[0]);
        this.dataBuffer.putFloat(c1[1]);
        this.dataBuffer.putFloat(c1[2]);
        this.dataBuffer.putFloat(c1.length > 3 ? c1[3] : 1.0F);
        this.dataBuffer.putFloat(c2[0]);
        this.dataBuffer.putFloat(c2[1]);
        this.dataBuffer.putFloat(c2[2]);
        this.dataBuffer.putFloat(c2.length > 3 ? c2[3] : 1.0F);
        this.dataBuffer.putFloat(noAlphaMode);
        this.dataBuffer.putFloat(colorMode);
        this.dataBuffer.putFloat(glowQuality);
        this.dataBuffer.putFloat(glowRadius);
        this.dataBuffer.putFloat(glowAlphaMult);
        this.dataBuffer.putFloat(glowThinOutline ? 1.0F : 0.0F);
        this.dataBuffer.putFloat(fillAlphaMult);
        this.dataBuffer.putFloat(colorRadius);
        this.dataBuffer.putFloat(centred ? 1.0F : 0.0F);
        this.dataBuffer.putFloat(saturation);
        this.dataBuffer.putFloat(brightness);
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
