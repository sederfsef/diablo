package diadlo.renderengine.render.pipeline;

import com.mojang.blaze3d.textures.GpuTextureView;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.GlTexture;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.system.MemoryUtil;

import diadlo.Diadlo;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class BlurPipeline {
    private ShaderProgram shader;
    private int vao;
    private int vbo;
    private int ubo;
    private ByteBuffer dataBuffer;
    private boolean initialized = false;
    private int locViewport = -1;
    private int locMatrix = -1;
    private int locSource = -1;
    private int locPreBlurred = -1;
    private long srcFrameStamp = -1L;
    private int srcTexCached = 0;

    private void ensureInitialized() {
        if (!this.initialized) {
            try {
                this.shader =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/blur.vsh",
                                "assets/diadlo/shaders/core/blur.fsh");
                int blockIndex = GL31.glGetUniformBlockIndex(this.shader.id(), "BlurData");
                if (blockIndex != -1) {
                    GL31.glUniformBlockBinding(this.shader.id(), blockIndex, 0);
                }

                this.ubo = GL30.glGenBuffers();
                GL30.glBindBuffer(35345, this.ubo);
                GL15.glBufferData(35345, 64L, 35048);
                GL30.glBindBuffer(35345, 0);
                this.dataBuffer = MemoryUtil.memAlloc(64).order(ByteOrder.nativeOrder());
                this.vao = GL30.glGenVertexArrays();
                this.vbo = GL15.glGenBuffers();
                GL30.glBindVertexArray(this.vao);
                GL15.glBindBuffer(34962, this.vbo);
                float[] vertices =
                        new float[] {
                            0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 1.0F
                        };
                GL15.glBufferData(34962, vertices, 35044);
                GL20.glEnableVertexAttribArray(0);
                GL20.glVertexAttribPointer(0, 2, 5126, false, 0, 0L);
                GL30.glBindVertexArray(0);
                this.locViewport = this.shader.getUniformLocation("uViewport");
                this.locMatrix = this.shader.getUniformLocation("uMatrix");
                this.locSource = this.shader.getUniformLocation("uSource");
                this.locPreBlurred = this.shader.getUniformLocation("uPreBlurred");
                this.initialized = true;
            } catch (Exception var3) {
                System.err.println("BlurPipeline initialization failed: " + var3.getMessage());
                var3.printStackTrace();
            }
        }
    }

    public void drawBlur(
            float x,
            float y,
            float width,
            float height,
            float radius,
            float[] radii,
            int color,
            float[] matrix,
            float viewW,
            float viewH) {
        if (!(viewW <= 0.0F) && !(viewH <= 0.0F)) {
            try {
                this.ensureInitialized();
                if (this.shader != null) {
                    int iw = (int) viewW;
                    int ih = (int) viewH;
                    int kawaseTex = FrameBlurCache.prepareForRadius(radius);
                    GlState.Snapshot state = GlState.push();

                    try {
                        GL30.glBindFramebuffer(36160, state.drawFramebuffer);
                        GL11.glViewport(0, 0, iw, ih);
                        Framebuffer mainFb = MinecraftClient.getInstance().getFramebuffer();
                        int srcTexId = kawaseTex;
                        int preBlurred = 1;
                        if (kawaseTex == 0) {
                            srcTexId = extractGlTexId(mainFb);
                            preBlurred = 0;
                        }

                        if (srcTexId == 0) {
                            return;
                        }

                        long frame = Diadlo.getRenderFrameId();
                        if (frame != this.srcFrameStamp || srcTexId != this.srcTexCached) {
                            GL13.glActiveTexture(33984);
                            GL11.glBindTexture(3553, srcTexId);
                            GL11.glTexParameteri(3553, 10241, 9729);
                            GL11.glTexParameteri(3553, 10240, 9729);
                            GL11.glTexParameteri(3553, 10242, 33071);
                            GL11.glTexParameteri(3553, 10243, 33071);
                            this.srcFrameStamp = frame;
                            this.srcTexCached = srcTexId;
                        }

                        GL11.glEnable(3042);
                        GL14.glBlendFuncSeparate(770, 771, 1, 771);
                        GL11.glDisable(2929);
                        GL11.glDisable(2884);
                        GL11.glDisable(3089);
                        GL11.glDisable(36281);
                        this.shader.use();
                        this.dataBuffer.clear();
                        this.dataBuffer.putFloat(x);
                        this.dataBuffer.putFloat(y);
                        this.dataBuffer.putFloat(width);
                        this.dataBuffer.putFloat(radius);
                        this.dataBuffer.putFloat(height);
                        this.dataBuffer.putFloat(0.0F);
                        this.dataBuffer.putFloat(0.0F);
                        this.dataBuffer.putFloat(0.0F);
                        this.dataBuffer.putFloat(radii[0]);
                        this.dataBuffer.putFloat(radii[1]);
                        this.dataBuffer.putFloat(radii[2]);
                        this.dataBuffer.putFloat(radii[3]);
                        float a = (color >> 24 & 0xFF) / 255.0F;
                        float r = (color >> 16 & 0xFF) / 255.0F;
                        float g = (color >> 8 & 0xFF) / 255.0F;
                        float b = (color & 0xFF) / 255.0F;
                        this.dataBuffer.putFloat(r);
                        this.dataBuffer.putFloat(g);
                        this.dataBuffer.putFloat(b);
                        this.dataBuffer.putFloat(a);
                        this.dataBuffer.flip();
                        GL30.glBindBuffer(35345, this.ubo);
                        GL15.glBufferSubData(35345, 0L, this.dataBuffer);
                        GL30.glBindBufferBase(35345, 0, this.ubo);
                        GL20.glUniform2f(this.locViewport, viewW, viewH);
                        GL20.glUniformMatrix3fv(this.locMatrix, false, matrix);
                        GL13.glActiveTexture(33984);
                        GL11.glBindTexture(3553, srcTexId);
                        if (this.locSource != -1) {
                            GL20.glUniform1i(this.locSource, 0);
                        }

                        if (this.locPreBlurred != -1) {
                            GL20.glUniform1i(this.locPreBlurred, preBlurred);
                        }

                        GL30.glBindVertexArray(this.vao);
                        GL11.glDrawArrays(4, 0, 6);
                        GL30.glBindVertexArray(0);
                        GL11.glBindTexture(3553, 0);
                    } finally {
                        GlState.pop(state);
                    }

                    return;
                }
            } catch (Exception var28) {
                System.err.println("BlurPipeline draw failed: " + var28.getMessage());
            }
        }
    }

    private static int iterationsFor(float blurRadius) {
        int it = Math.round(blurRadius / 6.0F);
        return Math.max(2, Math.min(it, 6));
    }

    private static int extractGlTexId(Framebuffer framebuffer) {
        if (framebuffer == null) {
            return 0;
        } else {
            try {
                GpuTextureView view = framebuffer.getColorAttachmentView();
                if (view != null && !view.isClosed() && view.texture() instanceof GlTexture glTex) {
                    return glTex.getGlId();
                }
            } catch (Exception var5) {
            }

            try {
                if (framebuffer.getColorAttachment() instanceof GlTexture glTex) {
                    return glTex.getGlId();
                }
            } catch (Exception var4) {
            }

            return 0;
        }
    }

    public void close() {
        if (this.shader != null) {
            this.shader.delete();
        }

        if (this.vao != 0) {
            GL30.glDeleteVertexArrays(this.vao);
        }

        if (this.vbo != 0) {
            GL15.glDeleteBuffers(this.vbo);
        }

        if (this.ubo != 0) {
            GL15.glDeleteBuffers(this.ubo);
        }

        if (this.dataBuffer != null) {
            MemoryUtil.memFree(this.dataBuffer);
        }

        this.initialized = false;
    }
}
