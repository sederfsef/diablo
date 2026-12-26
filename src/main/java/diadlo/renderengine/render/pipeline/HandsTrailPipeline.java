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

public class HandsTrailPipeline {
    private static final Identifier PIPELINE_ID = Identifier.of("diadlo", "pipeline/hands_trail");
    private static final Identifier VERTEX_SHADER =
            Identifier.of("diadlo", "core/hands_trail_displace");
    private static final Identifier FRAGMENT_SHADER =
            Identifier.of("diadlo", "core/hands_trail_displace");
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
                            .withUniform("TrailData", UniformType.UNIFORM_BUFFER)
                            .withSampler("PrevTrailSampler")
                            .withSampler("MaskSampler")
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .build());
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final int BUFFER_SIZE = 48;
    private GpuBuffer uniformBuffer;
    private GpuBuffer dummyVertexBuffer;
    private ByteBuffer dataBuffer;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.dataBuffer = MemoryUtil.memAlloc(48);
            ByteBuffer dummyData = MemoryUtil.memAlloc(4);
            dummyData.putInt(0);
            dummyData.flip();
            this.dummyVertexBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:hands_trail_dummy_vertex", 32, dummyData);
            MemoryUtil.memFree(dummyData);
            this.initialized = true;
        }
    }

    public void displaceAndAccumulate(
            GpuTextureView targetView,
            GpuTextureView prevTrailView,
            GpuTextureView maskView,
            float offsetX,
            float offsetY,
            int texWidth,
            int texHeight,
            float fade,
            float t,
            float dt,
            float turb,
            float flickAmp) {
        this.ensureInitialized();
        this.prepareUniformData(offsetX, offsetY, texWidth, texHeight, fade, t, dt, turb, flickAmp);
        int size = this.dataBuffer.remaining();
        if (this.uniformBuffer == null || this.uniformBuffer.size() < size) {
            if (this.uniformBuffer != null) {
                this.uniformBuffer.close();
            }

            this.uniformBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:hands_trail_uniform", 136, size);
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
                        () -> "diadlo:hands_trail_pass", targetView, OptionalInt.empty());

        try {
            renderPass.setPipeline(PIPELINE);
            renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
            renderPass.bindTexture("PrevTrailSampler", prevTrailView, linearSampler);
            renderPass.bindTexture("MaskSampler", maskView, linearSampler);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", dynamicTransforms);
            renderPass.setUniform("TrailData", this.uniformBuffer);
            renderPass.draw(0, 6);
        } catch (Throwable var21) {
            if (renderPass != null) {
                try {
                    renderPass.close();
                } catch (Throwable var20) {
                    var21.addSuppressed(var20);
                }
            }

            throw var21;
        }

        if (renderPass != null) {
            renderPass.close();
        }
    }

    private void prepareUniformData(
            float offsetX,
            float offsetY,
            int texWidth,
            int texHeight,
            float fade,
            float t,
            float dt,
            float turb,
            float flickAmp) {
        this.dataBuffer.clear();
        this.dataBuffer.putFloat(offsetX);
        this.dataBuffer.putFloat(offsetY);
        this.dataBuffer.putFloat(texWidth);
        this.dataBuffer.putFloat(texHeight);
        this.dataBuffer.putFloat(fade);
        this.dataBuffer.putFloat(t);
        this.dataBuffer.putFloat(dt);
        this.dataBuffer.putFloat(turb);
        this.dataBuffer.putFloat(flickAmp);
        this.dataBuffer.putFloat(0.0F);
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
