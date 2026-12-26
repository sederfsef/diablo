package diadlo.renderengine.render.pipeline;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

import java.nio.ByteBuffer;

public class EspShaderPipeline {
    private ShaderProgram outlineShader;
    private ShaderProgram gradientShader;
    private int vbo;
    private int outlineVao;
    private int gradientVao;
    private int outlineTex;
    private int outlineFbo;
    private int fillTex;
    private int fillFbo;
    private int lastWidth;
    private int lastHeight;
    private boolean initialized;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.outlineShader =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/esp.vsh",
                            "assets/diadlo/shaders/core/esp_outline.fsh");
            this.gradientShader =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/esp.vsh",
                            "assets/diadlo/shaders/core/esp_gradient.fsh");
            this.vbo = GL15.glGenBuffers();
            GL15.glBindBuffer(34962, this.vbo);
            float[] vertices =
                    new float[] {
                        -1.0F, -1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, -1.0F, 0.0F,
                        1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F,
                        1.0F, 1.0F, 1.0F, -1.0F, -1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F,
                        1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, -1.0F, 1.0F, 0.0F,
                        0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F
                    };
            GL15.glBufferData(34962, vertices, 35044);
            this.outlineVao = GL30.glGenVertexArrays();
            GL30.glBindVertexArray(this.outlineVao);
            GL15.glBindBuffer(34962, this.vbo);
            this.setupAttributes(this.outlineShader);
            this.gradientVao = GL30.glGenVertexArrays();
            GL30.glBindVertexArray(this.gradientVao);
            GL15.glBindBuffer(34962, this.vbo);
            this.setupAttributes(this.gradientShader);
            GL30.glBindVertexArray(0);
            this.initialized = true;
        }
    }

    private void setupAttributes(ShaderProgram s) {
        int posLoc = GL20.glGetAttribLocation(s.id(), "Position");
        int uvLoc = GL20.glGetAttribLocation(s.id(), "UV0");
        if (posLoc != -1) {
            GL20.glEnableVertexAttribArray(posLoc);
            GL20.glVertexAttribPointer(posLoc, 3, 5126, false, 36, 0L);
        }

        if (uvLoc != -1) {
            GL20.glEnableVertexAttribArray(uvLoc);
            GL20.glVertexAttribPointer(uvLoc, 2, 5126, false, 36, 12L);
        }
    }

    private void ensureResources(int width, int height) {
        if (width != this.lastWidth || height != this.lastHeight || this.outlineTex == 0) {
            this.cleanupResources();
            this.outlineTex = this.createTexture(width, height);
            this.outlineFbo = this.createFbo(this.outlineTex);
            this.fillTex = this.createTexture(width, height);
            this.fillFbo = this.createFbo(this.fillTex);
            this.lastWidth = width;
            this.lastHeight = height;
        }
    }

    private int createTexture(int w, int h) {
        int tex = GL11.glGenTextures();
        GL11.glBindTexture(3553, tex);
        GL11.glTexImage2D(3553, 0, 32856, w, h, 0, 6408, 5121, (ByteBuffer) null);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10242, 33071);
        GL11.glTexParameteri(3553, 10243, 33071);
        return tex;
    }

    private int createFbo(int tex) {
        int fbo = GL30.glGenFramebuffers();
        GL30.glBindFramebuffer(36160, fbo);
        GL30.glFramebufferTexture2D(36160, 36064, 3553, tex, 0);
        GL30.glBindFramebuffer(36160, 0);
        return fbo;
    }

    public int outline(
            int sourceTex,
            int width,
            int height,
            float radius,
            float r,
            float g,
            float b,
            float a) {
        if (sourceTex != 0 && width > 0 && height > 0) {
            try {
                this.ensureInitialized();
            } catch (Exception var16) {
                System.err.println("EspShaderPipeline init failed: " + var16.getMessage());
                return 0;
            }

            this.ensureResources(width, height);
            GlState.Snapshot state = GlState.push();

            byte var11;
            try {
                GL11.glDisable(3042);
                GL11.glDisable(2929);
                GL11.glDisable(2884);
                GL11.glDisable(3089);
                GL30.glBindFramebuffer(36160, this.outlineFbo);
                GL11.glViewport(0, 0, width, height);
                GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                GL11.glClear(16384);
                GL30.glBindVertexArray(this.outlineVao);
                this.outlineShader.use();
                this.uniform2f(this.outlineShader, "texelSize", 1.0F / width, 1.0F / height);
                this.uniform4f(this.outlineShader, "color", r, g, b, a);
                this.uniform1f(this.outlineShader, "radius", Math.max(1.0F, radius));
                GL13.glActiveTexture(33984);
                GL11.glBindTexture(3553, sourceTex);
                this.uniform1i(this.outlineShader, "Sampler0", 0);
                GL11.glDrawArrays(4, 0, 6);
                return this.outlineTex;
            } catch (Exception var17) {
                System.err.println("EspShaderPipeline outline failed: " + var17.getMessage());
                var11 = 0;
            } finally {
                GL30.glBindVertexArray(0);
                GlState.pop(state);
            }

            return var11;
        } else {
            return 0;
        }
    }

    public int fill(
            int sourceTex,
            int width,
            int height,
            float r1,
            float g1,
            float b1,
            float a1,
            float r2,
            float g2,
            float b2,
            float a2,
            boolean animate,
            float yOffset,
            float gradStrength) {
        if (sourceTex != 0 && width > 0 && height > 0) {
            try {
                this.ensureInitialized();
            } catch (Exception var22) {
                System.err.println("EspShaderPipeline init failed: " + var22.getMessage());
                return 0;
            }

            this.ensureResources(width, height);
            GlState.Snapshot state = GlState.push();

            byte var17;
            try {
                GL11.glDisable(3042);
                GL11.glDisable(2929);
                GL11.glDisable(2884);
                GL11.glDisable(3089);
                GL30.glBindFramebuffer(36160, this.fillFbo);
                GL11.glViewport(0, 0, width, height);
                GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                GL11.glClear(16384);
                GL30.glBindVertexArray(this.gradientVao);
                this.gradientShader.use();
                this.uniform2f(this.gradientShader, "location", 0.0F, 0.0F);
                this.uniform2f(this.gradientShader, "rectSize", width, height);
                this.uniform4f(this.gradientShader, "color1", r1, g1, b1, a1);
                this.uniform4f(this.gradientShader, "color2", r2, g2, b2, a2);
                this.uniform1f(this.gradientShader, "yOffset", yOffset);
                this.uniform1f(this.gradientShader, "gradStrength", gradStrength);
                this.uniform1i(this.gradientShader, "animate", animate ? 1 : 0);
                GL13.glActiveTexture(33984);
                GL11.glBindTexture(3553, sourceTex);
                this.uniform1i(this.gradientShader, "Sampler0", 0);
                GL11.glDrawArrays(4, 0, 6);
                return this.fillTex;
            } catch (Exception var23) {
                System.err.println("EspShaderPipeline fill failed: " + var23.getMessage());
                var17 = 0;
            } finally {
                GL30.glBindVertexArray(0);
                GlState.pop(state);
            }

            return var17;
        } else {
            return 0;
        }
    }

    private void uniform1i(ShaderProgram s, String name, int v) {
        int loc = s.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform1i(loc, v);
        }
    }

    private void uniform1f(ShaderProgram s, String name, float v) {
        int loc = s.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform1f(loc, v);
        }
    }

    private void uniform2f(ShaderProgram s, String name, float x, float y) {
        int loc = s.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform2f(loc, x, y);
        }
    }

    private void uniform4f(ShaderProgram s, String name, float x, float y, float z, float w) {
        int loc = s.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniform4f(loc, x, y, z, w);
        }
    }

    private void cleanupResources() {
        if (this.outlineTex != 0) {
            GL11.glDeleteTextures(this.outlineTex);
        }

        if (this.outlineFbo != 0) {
            GL30.glDeleteFramebuffers(this.outlineFbo);
        }

        if (this.fillTex != 0) {
            GL11.glDeleteTextures(this.fillTex);
        }

        if (this.fillFbo != 0) {
            GL30.glDeleteFramebuffers(this.fillFbo);
        }

        this.outlineTex = 0;
        this.outlineFbo = 0;
        this.fillTex = 0;
        this.fillFbo = 0;
        this.lastWidth = 0;
        this.lastHeight = 0;
    }

    public void close() {
        this.cleanupResources();
        if (this.outlineShader != null) {
            this.outlineShader.delete();
        }

        if (this.gradientShader != null) {
            this.gradientShader.delete();
        }

        if (this.outlineVao != 0) {
            GL30.glDeleteVertexArrays(this.outlineVao);
        }

        if (this.gradientVao != 0) {
            GL30.glDeleteVertexArrays(this.gradientVao);
        }

        if (this.vbo != 0) {
            GL15.glDeleteBuffers(this.vbo);
        }

        this.initialized = false;
    }
}
