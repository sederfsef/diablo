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

public class HandsPrettyPipeline {
    private static final Identifier PIPELINE_ID = Identifier.of("diadlo", "pipeline/hands_pretty");
    private static final Identifier VERTEX_SHADER = Identifier.of("diadlo", "core/hands_pretty");
    private static final Identifier FRAGMENT_SHADER = Identifier.of("diadlo", "core/hands_pretty");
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
                            .withUniform("HandsData", UniformType.UNIFORM_BUFFER)
                            .withSampler("SceneSampler")
                            .withSampler("MaskSampler")
                            .withSampler("BlurSampler")
                            .withSampler("TrailSampler")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final int BUFFER_SIZE = 80;
    private GpuBuffer uniformBuffer;
    private GpuBuffer dummyVertexBuffer;
    private ByteBuffer dataBuffer;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.dataBuffer = MemoryUtil.memAlloc(80);
            ByteBuffer dummyData = MemoryUtil.memAlloc(4);
            dummyData.putInt(0);
            dummyData.flip();
            this.dummyVertexBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:hands_pretty_dummy_vertex", 32, dummyData);
            MemoryUtil.memFree(dummyData);
            this.initialized = true;
        }
    }

    public void render(
            GpuTextureView targetView,
            GpuTextureView sceneView,
            GpuTextureView maskView,
            GpuTextureView blurView,
            GpuTextureView trailView,
            int width,
            int height,
            float time,
            float speed,
            float[] color1,
            float alpha,
            float[] color2,
            float fill,
            float scale,
            float outline,
            float glow,
            boolean isPretty,
            float trailIntensity,
            boolean autoColor,
            float saturation,
            boolean outlineOnly) {
        this.ensureInitialized();
        this.prepareUniformData(
                width,
                height,
                time,
                speed,
                color1,
                alpha,
                color2,
                fill,
                scale,
                outline,
                glow,
                isPretty,
                trailIntensity,
                autoColor,
                saturation,
                outlineOnly);
        int size = this.dataBuffer.remaining();
        if (this.uniformBuffer == null || this.uniformBuffer.size() < size) {
            if (this.uniformBuffer != null) {
                this.uniformBuffer.close();
            }

            this.uniformBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:hands_pretty_uniform", 136, size);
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
                        () -> "diadlo:hands_pretty_pass", targetView, OptionalInt.empty());

        try {
            renderPass.setPipeline(PIPELINE);
            renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
            renderPass.bindTexture("SceneSampler", sceneView, linearSampler);
            renderPass.bindTexture("MaskSampler", maskView, linearSampler);
            renderPass.bindTexture("BlurSampler", blurView, linearSampler);
            renderPass.bindTexture("TrailSampler", trailView, linearSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", dynamicTransforms);
            renderPass.setUniform("HandsData", this.uniformBuffer);
            renderPass.draw(0, 6);
        } catch (Throwable var30) {
            if (renderPass != null) {
                try {
                    renderPass.close();
                } catch (Throwable var29) {
                    var30.addSuppressed(var29);
                }
            }

            throw var30;
        }

        if (renderPass != null) {
            renderPass.close();
        }
    }

    private void prepareUniformData(
            int width,
            int height,
            float time,
            float speed,
            float[] c1,
            float alpha,
            float[] c2,
            float fill,
            float scale,
            float outline,
            float glow,
            boolean isPretty,
            float trailIntensity,
            boolean autoColor,
            float saturation,
            boolean outlineOnly) {
        this.dataBuffer.clear();
        this.dataBuffer.putFloat(width);
        this.dataBuffer.putFloat(height);
        this.dataBuffer.putFloat(time);
        this.dataBuffer.putFloat(speed);
        this.dataBuffer.putFloat(c1[0]);
        this.dataBuffer.putFloat(c1[1]);
        this.dataBuffer.putFloat(c1[2]);
        this.dataBuffer.putFloat(alpha);
        this.dataBuffer.putFloat(c2[0]);
        this.dataBuffer.putFloat(c2[1]);
        this.dataBuffer.putFloat(c2[2]);
        this.dataBuffer.putFloat(fill);
        this.dataBuffer.putFloat(scale);
        this.dataBuffer.putFloat(outline);
        this.dataBuffer.putFloat(glow);
        this.dataBuffer.putFloat(isPretty ? 1.0F : 0.0F);
        this.dataBuffer.putFloat(trailIntensity);
        this.dataBuffer.putFloat(autoColor ? 1.0F : 0.0F);
        this.dataBuffer.putFloat(saturation);
        this.dataBuffer.putFloat(outlineOnly ? 1.0F : 0.0F);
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
