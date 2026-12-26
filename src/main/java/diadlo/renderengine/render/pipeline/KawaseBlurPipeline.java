package diadlo.renderengine.render.pipeline;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

import java.nio.ByteBuffer;

public class KawaseBlurPipeline {
    private static final int MAX_LEVELS = 8;
    private ShaderProgram downShader;
    private ShaderProgram upShader;
    private final int[] texs = new int[9];
    private final int[] fbos = new int[9];
    private final int[] widths = new int[9];
    private final int[] heights = new int[9];
    private int lastWidth;
    private int lastHeight;
    private int vbo;
    private int downVao;
    private int upVao;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.downShader =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/kawase_down.vsh",
                            "assets/diadlo/shaders/core/kawase_down.fsh");
            this.upShader =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/kawase_up.vsh",
                            "assets/diadlo/shaders/core/kawase_up.fsh");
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
            this.downVao = GL30.glGenVertexArrays();
            GL30.glBindVertexArray(this.downVao);
            GL15.glBindBuffer(34962, this.vbo);
            this.setupAttributes(this.downShader);
            this.upVao = GL30.glGenVertexArrays();
            GL30.glBindVertexArray(this.upVao);
            GL15.glBindBuffer(34962, this.vbo);
            this.setupAttributes(this.upShader);
            GL30.glBindVertexArray(0);
            this.initialized = true;
        }
    }

    private void setupAttributes(ShaderProgram s) {
        int posLoc = GL20.glGetAttribLocation(s.id(), "Position");
        int uvLoc = GL20.glGetAttribLocation(s.id(), "UV0");
        int colLoc = GL20.glGetAttribLocation(s.id(), "Color");
        if (posLoc != -1) {
            GL20.glEnableVertexAttribArray(posLoc);
            GL20.glVertexAttribPointer(posLoc, 3, 5126, false, 36, 0L);
        }

        if (uvLoc != -1) {
            GL20.glEnableVertexAttribArray(uvLoc);
            GL20.glVertexAttribPointer(uvLoc, 2, 5126, false, 36, 12L);
        }

        if (colLoc != -1) {
            GL20.glEnableVertexAttribArray(colLoc);
            GL20.glVertexAttribPointer(colLoc, 4, 5126, false, 36, 20L);
        }
    }

    private void ensureResources(int width, int height) {
        if (width != this.lastWidth || height != this.lastHeight || this.texs[0] == 0) {
            this.cleanupResources();
            this.widths[0] = width;
            this.heights[0] = height;
            this.texs[0] = this.createTexture(width, height);
            this.fbos[0] = this.createFbo(this.texs[0]);
            int w = width;
            int h = height;

            for (int i = 1; i <= 8; i++) {
                w = Math.max(1, w / 2);
                h = Math.max(1, h / 2);
                this.widths[i] = w;
                this.heights[i] = h;
                this.texs[i] = this.createTexture(w, h);
                this.fbos[i] = this.createFbo(this.texs[i]);
            }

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

    public int blur(int sourceTex, int width, int height, int iterations, float offset) {
        if (sourceTex != 0 && width > 0 && height > 0) {
            try {
                this.ensureInitialized();
            } catch (Exception var16) {
                System.err.println("Kawase initialization failed: " + var16.getMessage());
                return 0;
            }

            this.ensureResources(width, height);
            int levels = Math.max(1, Math.min(iterations, 8));
            float off = Math.max(0.0F, offset);
            GlState.Snapshot state = GlState.push();

            byte i;
            try {
                GL11.glDisable(3042);
                GL11.glDisable(2929);
                GL11.glDisable(2884);
                GL11.glDisable(3089);
                GL30.glBindVertexArray(this.downVao);
                this.downShader.use();
                int currentTex = sourceTex;

                for (int ix = 1; ix <= levels; ix++) {
                    this.drawPass(
                            this.downShader,
                            this.fbos[ix],
                            this.widths[ix],
                            this.heights[ix],
                            currentTex,
                            off);
                    currentTex = this.texs[ix];
                }

                GL30.glBindVertexArray(this.upVao);
                this.upShader.use();

                for (int ix = levels; ix >= 1; ix--) {
                    int destLevel = ix - 1;
                    this.drawPass(
                            this.upShader,
                            this.fbos[destLevel],
                            this.widths[destLevel],
                            this.heights[destLevel],
                            currentTex,
                            off);
                    currentTex = this.texs[destLevel];
                }

                return this.texs[0];
            } catch (Exception var17) {
                System.err.println("Kawase blur execution failed: " + var17.getMessage());
                i = 0;
            } finally {
                GL30.glBindVertexArray(0);
                GlState.pop(state);
            }

            return i;
        } else {
            return 0;
        }
    }

    private void drawPass(
            ShaderProgram s, int fbo, int destW, int destH, int srcTex, float offset) {
        GL30.glBindFramebuffer(36160, fbo);
        GL11.glViewport(0, 0, destW, destH);
        GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        GL11.glClear(16384);
        int hpLoc = s.getUniformLocation("HalfPixel");
        if (hpLoc != -1) {
            GL20.glUniform2f(hpLoc, 0.5F / destW, 0.5F / destH);
        }

        int offLoc = s.getUniformLocation("Offset");
        if (offLoc != -1) {
            GL20.glUniform1f(offLoc, offset);
        }

        GL13.glActiveTexture(33984);
        GL11.glBindTexture(3553, srcTex);
        int sampLoc = s.getUniformLocation("Sampler0");
        if (sampLoc != -1) {
            GL20.glUniform1i(sampLoc, 0);
        }

        GL11.glDrawArrays(4, 0, 6);
    }

    private void cleanupResources() {
        for (int i = 0; i <= 8; i++) {
            if (this.texs[i] != 0) {
                GL11.glDeleteTextures(this.texs[i]);
            }

            if (this.fbos[i] != 0) {
                GL30.glDeleteFramebuffers(this.fbos[i]);
            }

            this.texs[i] = 0;
            this.fbos[i] = 0;
        }

        this.lastWidth = 0;
        this.lastHeight = 0;
    }

    public void close() {
        this.cleanupResources();
        if (this.downShader != null) {
            this.downShader.delete();
        }

        if (this.upShader != null) {
            this.upShader.delete();
        }

        if (this.downVao != 0) {
            GL30.glDeleteVertexArrays(this.downVao);
        }

        if (this.upVao != 0) {
            GL30.glDeleteVertexArrays(this.upVao);
        }

        if (this.vbo != 0) {
            GL15.glDeleteBuffers(this.vbo);
        }

        this.initialized = false;
    }
}
