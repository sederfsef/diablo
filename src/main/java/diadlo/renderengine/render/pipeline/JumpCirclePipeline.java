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
import com.mojang.blaze3d.textures.AddressMode;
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

import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

public class JumpCirclePipeline {
    private static final Vector3f MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();
    private static final int BUFFER_SIZE = 768;
    private static final BlendFunction REPLACE_BLEND =
            new BlendFunction(SourceFactor.ONE, DestFactor.ZERO, SourceFactor.ONE, DestFactor.ZERO);
    public static final RenderPipeline JUMP_CIRCLE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {
                                        RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET
                                    })
                            .withLocation(Identifier.of("diadlo", "pipeline/jump_circle"))
                            .withUniform("JumpCircleData", UniformType.UNIFORM_BUFFER)
                            .withSampler("SceneSampler")
                            .withSampler("DepthSampler")
                            .withVertexShader(Identifier.of("diadlo", "core/jump_circle"))
                            .withFragmentShader(
                                    Identifier.of("diadlo", "core/world/jump/jump_circle"))
                            .withBlend(REPLACE_BLEND)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
                            .build());
    private GpuBuffer uniformBuffer;
    private GpuBuffer dummyVertexBuffer;
    private GpuSampler linearSampler;
    private ByteBuffer dataBuffer;
    private GpuTexture copyTexture;
    private GpuTextureView copyView;
    private int copyW = 0;
    private int copyH = 0;
    private boolean initialized;

    public void render(
            GpuTextureView target,
            GpuTextureView scene,
            GpuTextureView depth,
            int w,
            int h,
            float time,
            List<? extends JumpCirclePipeline.CircleRenderData> circles,
            float distortion,
            boolean showStars,
            int shaderStyle,
            float edgeBrightness,
            Matrix4f proj,
            Matrix4f view,
            Matrix4f invProj,
            Matrix4f invView,
            Vector3f camPos) {
        if (target != null
                && scene != null
                && depth != null
                && w > 0
                && h > 0
                && circles != null
                && !circles.isEmpty()) {
            this.ensureInitialized();
            this.ensureCopyAllocated(w, h);
            this.prepareUniformData(
                    w,
                    h,
                    time,
                    circles,
                    distortion,
                    showStars,
                    shaderStyle,
                    edgeBrightness,
                    proj,
                    view,
                    invProj,
                    invView,
                    camPos);
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToTexture(scene.texture(), this.copyTexture, 0, 0, 0, 0, 0, w, h);
            this.uploadUniform(encoder);
            GpuBufferSlice dynamicTransforms =
                    RenderSystem.getDynamicUniforms()
                            .write(
                                    RenderSystem.getModelViewMatrix(),
                                    new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                                    MODEL_OFFSET,
                                    TEXTURE_MATRIX);
            RenderPass renderPass =
                    encoder.createRenderPass(
                            () -> "diadlo:jump_circle_pass", target, OptionalInt.empty());

            try {
                renderPass.setPipeline(JUMP_CIRCLE_PIPELINE);
                renderPass.setVertexBuffer(0, this.dummyVertexBuffer);
                renderPass.bindTexture("SceneSampler", this.copyView, this.linearSampler);
                renderPass.bindTexture("DepthSampler", depth, this.linearSampler);
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setUniform("DynamicTransforms", dynamicTransforms);
                renderPass.setUniform("JumpCircleData", this.uniformBuffer);
                renderPass.draw(0, 6);
            } catch (Throwable var23) {
                if (renderPass != null) {
                    try {
                        renderPass.close();
                    } catch (Throwable var22) {
                        var23.addSuppressed(var22);
                    }
                }

                throw var23;
            }

            if (renderPass != null) {
                renderPass.close();
            }
        }
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            this.dataBuffer = MemoryUtil.memAlloc(768);
            this.dummyVertexBuffer = createDummyVertexBuffer("diadlo:jump_circle_dummy_vertex");
            this.linearSampler =
                    RenderSystem.getDevice()
                            .createSampler(
                                    AddressMode.CLAMP_TO_EDGE,
                                    AddressMode.CLAMP_TO_EDGE,
                                    FilterMode.LINEAR,
                                    FilterMode.LINEAR,
                                    1,
                                    OptionalDouble.empty());
            this.initialized = true;
        }
    }

    private void ensureCopyAllocated(int w, int h) {
        if (this.copyTexture == null || this.copyW != w || this.copyH != h) {
            if (this.copyView != null) {
                this.copyView.close();
            }

            if (this.copyTexture != null) {
                this.copyTexture.close();
            }

            this.copyTexture =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:jump_circle_scene_copy",
                                    5,
                                    TextureFormat.RGBA8,
                                    w,
                                    h,
                                    1,
                                    1);
            this.copyView = RenderSystem.getDevice().createTextureView(this.copyTexture);
            this.copyW = w;
            this.copyH = h;
        }
    }

    private void prepareUniformData(
            int w,
            int h,
            float time,
            List<? extends JumpCirclePipeline.CircleRenderData> circles,
            float distortion,
            boolean showStars,
            int shaderStyle,
            float edgeBrightness,
            Matrix4f proj,
            Matrix4f view,
            Matrix4f invProj,
            Matrix4f invView,
            Vector3f camPos) {
        this.dataBuffer.clear();
        int count = Math.min(circles.size(), 8);
        this.dataBuffer.putFloat(w);
        this.dataBuffer.putFloat(h);
        this.dataBuffer.putFloat(time);
        this.dataBuffer.putFloat(count);
        float[] arr = new float[16];
        proj.get(arr);

        for (float f : arr) {
            this.dataBuffer.putFloat(f);
        }

        view.get(arr);

        for (float f : arr) {
            this.dataBuffer.putFloat(f);
        }

        invProj.get(arr);

        for (float f : arr) {
            this.dataBuffer.putFloat(f);
        }

        invView.get(arr);

        for (float f : arr) {
            this.dataBuffer.putFloat(f);
        }

        this.dataBuffer.putFloat(camPos.x());
        this.dataBuffer.putFloat(camPos.y());
        this.dataBuffer.putFloat(camPos.z());
        this.dataBuffer.putFloat(distortion);
        this.dataBuffer.putFloat(showStars ? 1.0F : 0.0F);
        this.dataBuffer.putFloat(shaderStyle);
        this.dataBuffer.putFloat(edgeBrightness);
        this.dataBuffer.putFloat(0.0F);

        for (int i = 0; i < 8; i++) {
            if (i < count) {
                JumpCirclePipeline.CircleRenderData c = circles.get(i);
                Vector3f pos = c.getPos();
                Color c1 = c.getColor1();
                Color c2 = c.getColor2();
                this.dataBuffer.putFloat(pos.x());
                this.dataBuffer.putFloat(pos.y());
                this.dataBuffer.putFloat(pos.z());
                this.dataBuffer.putFloat(c.getRadius());
                this.dataBuffer.putFloat(c1.getRed() / 255.0F);
                this.dataBuffer.putFloat(c1.getGreen() / 255.0F);
                this.dataBuffer.putFloat(c1.getBlue() / 255.0F);
                this.dataBuffer.putFloat(c.getAlpha());
                this.dataBuffer.putFloat(c2.getRed() / 255.0F);
                this.dataBuffer.putFloat(c2.getGreen() / 255.0F);
                this.dataBuffer.putFloat(c2.getBlue() / 255.0F);
                this.dataBuffer.putFloat(c.getProgress());
            } else {
                for (int j = 0; j < 12; j++) {
                    this.dataBuffer.putFloat(0.0F);
                }
            }
        }

        this.dataBuffer.flip();
    }

    private void uploadUniform(CommandEncoder encoder) {
        int size = this.dataBuffer.remaining();
        if (this.uniformBuffer == null || this.uniformBuffer.size() < size) {
            if (this.uniformBuffer != null) {
                this.uniformBuffer.close();
            }

            this.uniformBuffer =
                    RenderSystem.getDevice()
                            .createBuffer(() -> "diadlo:jump_circle_uniform", 136, size);
        }

        encoder.writeToBuffer(this.uniformBuffer.slice(), this.dataBuffer);
    }

    private static GpuBuffer createDummyVertexBuffer(String name) {
        ByteBuffer dummyData = MemoryUtil.memAlloc(4);

        GpuBuffer var2;
        try {
            dummyData.putInt(0);
            dummyData.flip();
            var2 = RenderSystem.getDevice().createBuffer(() -> name, 32, dummyData);
        } finally {
            MemoryUtil.memFree(dummyData);
        }

        return var2;
    }

    public void close() {
        if (this.linearSampler != null) {
            this.linearSampler.close();
        }

        if (this.uniformBuffer != null) {
            this.uniformBuffer.close();
        }

        if (this.dummyVertexBuffer != null) {
            this.dummyVertexBuffer.close();
        }

        if (this.dataBuffer != null) {
            MemoryUtil.memFree(this.dataBuffer);
        }

        if (this.copyView != null) {
            this.copyView.close();
        }

        if (this.copyTexture != null) {
            this.copyTexture.close();
        }

        this.initialized = false;
    }

    public interface CircleRenderData {
        Vector3f getPos();

        float getRadius();

        Color getColor1();

        Color getColor2();

        float getAlpha();

        float getProgress();
    }
}
