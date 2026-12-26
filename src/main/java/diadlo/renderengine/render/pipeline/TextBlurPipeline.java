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

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class TextBlurPipeline {
    private ShaderProgram shader;
    private int vao;
    private int vbo;
    private int ubo;
    private ByteBuffer dataBuffer;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (this.initialized && !this.isValid()) {
            this.cleanup();
            this.initialized = false;
        }

        if (!this.initialized) {
            try {
                this.shader =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/textblur.vsh",
                                "assets/diadlo/shaders/core/textblur.fsh");
                int blockIndex = GL31.glGetUniformBlockIndex(this.shader.id(), "TextBlurData");
                if (blockIndex != -1) {
                    GL31.glUniformBlockBinding(this.shader.id(), blockIndex, 0);
                }

                this.ubo = GL30.glGenBuffers();
                GL30.glBindBuffer(35345, this.ubo);
                GL15.glBufferData(35345, 80L, 35048);
                GL30.glBindBuffer(35345, 0);
                this.dataBuffer = MemoryUtil.memAlloc(80).order(ByteOrder.nativeOrder());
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
                this.initialized = true;
            } catch (Exception var3) {
                System.err.println("TextBlurPipeline initialization failed: " + var3.getMessage());
                var3.printStackTrace();
            }
        }
    }

    private boolean isValid() {
        try {
            if (this.shader == null || this.shader.id() == 0) {
                return false;
            } else if (!GL20.glIsProgram(this.shader.id())) {
                return false;
            } else if (GL20.glGetProgrami(this.shader.id(), 35714) == 0) {
                return false;
            } else if (this.vao == 0 || !GL30.glIsVertexArray(this.vao)) {
                return false;
            } else if (this.vbo != 0 && GL15.glIsBuffer(this.vbo)) {
                return this.ubo != 0 && GL15.glIsBuffer(this.ubo) ? this.dataBuffer != null : false;
            } else {
                return false;
            }
        } catch (Exception var2) {
            return false;
        }
    }

    private void cleanup() {
        try {
            if (this.vao != 0) {
                GL30.glDeleteVertexArrays(this.vao);
            }

            if (this.vbo != 0) {
                GL15.glDeleteBuffers(this.vbo);
            }

            if (this.ubo != 0) {
                GL15.glDeleteBuffers(this.ubo);
            }

            this.vao = 0;
            this.vbo = 0;
            this.ubo = 0;
        } catch (Exception var2) {
        }
    }

    public void drawGlyph(
            int atlasTexId,
            float pxRange,
            float atlasW,
            float atlasH,
            float x,
            float y,
            float w,
            float h,
            float u0,
            float v0,
            float u1,
            float v1,
            float blurRadius,
            int color,
            float[] matrix,
            float viewW,
            float viewH) {
        if (!(viewW <= 0.0F) && !(viewH <= 0.0F) && atlasTexId > 0) {
            try {
                this.ensureInitialized();
                if (this.shader != null) {
                    GlState.Snapshot state = GlState.push();

                    try {
                        GL30.glBindFramebuffer(36160, state.drawFramebuffer);
                        GL11.glViewport(0, 0, (int) viewW, (int) viewH);
                        Framebuffer mainFb = MinecraftClient.getInstance().getFramebuffer();
                        int srcTexId = extractGlTexId(mainFb);
                        if (srcTexId == 0) {
                            return;
                        }

                        GL11.glEnable(3042);
                        GL14.glBlendFuncSeparate(770, 771, 1, 771);
                        GL11.glDisable(2929);
                        GL11.glDisable(2884);
                        GL11.glDisable(3089);
                        this.shader.use();
                        this.dataBuffer.clear();
                        this.dataBuffer.putFloat(x);
                        this.dataBuffer.putFloat(y);
                        this.dataBuffer.putFloat(w);
                        this.dataBuffer.putFloat(h);
                        this.dataBuffer.putFloat(u0);
                        this.dataBuffer.putFloat(v0);
                        this.dataBuffer.putFloat(u1);
                        this.dataBuffer.putFloat(v1);
                        this.dataBuffer.putFloat(blurRadius);
                        this.dataBuffer.putFloat(pxRange);
                        this.dataBuffer.putFloat(atlasW);
                        this.dataBuffer.putFloat(atlasH);
                        float a = (color >> 24 & 0xFF) / 255.0F;
                        float r = (color >> 16 & 0xFF) / 255.0F;
                        float g = (color >> 8 & 0xFF) / 255.0F;
                        float b = (color & 0xFF) / 255.0F;
                        this.dataBuffer.putFloat(r);
                        this.dataBuffer.putFloat(g);
                        this.dataBuffer.putFloat(b);
                        this.dataBuffer.putFloat(a);
                        this.dataBuffer.putFloat(viewW);
                        this.dataBuffer.putFloat(viewH);
                        this.dataBuffer.putFloat(0.0F);
                        this.dataBuffer.putFloat(0.0F);
                        this.dataBuffer.flip();
                        GL30.glBindBuffer(35345, this.ubo);
                        GL15.glBufferSubData(35345, 0L, this.dataBuffer);
                        GL30.glBindBufferBase(35345, 0, this.ubo);
                        GL20.glUniform2f(this.shader.getUniformLocation("uViewport"), viewW, viewH);
                        float[] m =
                                matrix != null && matrix.length >= 9
                                        ? matrix
                                        : new float[] {
                                            1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F
                                        };
                        GL20.glUniformMatrix3fv(
                                this.shader.getUniformLocation("uMatrix"), false, m);
                        GL13.glActiveTexture(33984);
                        GL11.glBindTexture(3553, srcTexId);
                        GL11.glTexParameteri(3553, 10241, 9729);
                        GL11.glTexParameteri(3553, 10240, 9729);
                        int srcLoc = this.shader.getUniformLocation("uSource");
                        if (srcLoc != -1) {
                            GL20.glUniform1i(srcLoc, 0);
                        }

                        GL13.glActiveTexture(33985);
                        GL11.glBindTexture(3553, atlasTexId);
                        GL11.glTexParameteri(3553, 10241, 9729);
                        GL11.glTexParameteri(3553, 10240, 9729);
                        int atlasLoc = this.shader.getUniformLocation("uAtlas");
                        if (atlasLoc != -1) {
                            GL20.glUniform1i(atlasLoc, 1);
                        }

                        GL30.glBindVertexArray(this.vao);
                        GL11.glDrawArrays(4, 0, 6);
                        GL30.glBindVertexArray(0);
                        GL13.glActiveTexture(33985);
                        GL11.glBindTexture(3553, 0);
                        GL13.glActiveTexture(33984);
                        GL11.glBindTexture(3553, 0);
                    } finally {
                        GlState.pop(state);
                    }

                    return;
                }
            } catch (Exception var32) {
                System.err.println("TextBlurPipeline draw failed: " + var32.getMessage());
            }
        }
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
