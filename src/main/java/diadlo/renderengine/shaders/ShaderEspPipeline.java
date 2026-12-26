package diadlo.renderengine.shaders;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

import java.awt.Color;

@Environment(EnvType.CLIENT)
public final class ShaderEspPipeline {
    private static final float[] MODEL_VIEW_IDENTITY = new Matrix4f().identity().get(new float[16]);
    private static final float[] projectionBuffer = new float[16];
    private static final float[] quadVertices = new float[20];
    private static ShaderProgram gradientProgram;
    private static ShaderProgram outlineProgram;
    private static ShaderProgram kawaseDownProgram;
    private static ShaderProgram kawaseUpProgram;
    private static int vao;
    private static int vbo;
    private static int ibo;
    private static boolean initialized;
    private static final ShaderEspPipeline.RenderTarget[] bloomTargets =
            new ShaderEspPipeline.RenderTarget[8];
    private static int bloomIterations = -1;

    private ShaderEspPipeline() {}

    public static void reset() {
        deleteProgram(gradientProgram);
        deleteProgram(outlineProgram);
        deleteProgram(kawaseDownProgram);
        deleteProgram(kawaseUpProgram);
        gradientProgram = null;
        outlineProgram = null;
        kawaseDownProgram = null;
        kawaseUpProgram = null;

        for (int i = 0; i < bloomTargets.length; i++) {
            if (bloomTargets[i] != null) {
                bloomTargets[i].delete();
                bloomTargets[i] = null;
            }
        }

        bloomIterations = -1;
        if (vao != 0) {
            try {
                GL30.glDeleteVertexArrays(vao);
            } catch (Exception var3) {
            }

            vao = 0;
        }

        if (vbo != 0) {
            try {
                GL15.glDeleteBuffers(vbo);
            } catch (Exception var2) {
            }

            vbo = 0;
        }

        if (ibo != 0) {
            try {
                GL15.glDeleteBuffers(ibo);
            } catch (Exception var1) {
            }

            ibo = 0;
        }

        initialized = false;
    }

    private static void deleteProgram(ShaderProgram program) {
        if (program != null) {
            try {
                program.delete();
            } catch (Exception var2) {
            }
        }
    }

    private static void ensureInitialized() {
        if (!initialized) {
            gradientProgram =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/esp.vsh",
                            "assets/diadlo/shaders/core/esp_gradient.fsh");
            outlineProgram =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/esp.vsh",
                            "assets/diadlo/shaders/core/esp_outline.fsh");
            kawaseDownProgram =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/esp.vsh",
                            "assets/diadlo/shaders/core/esp_kawase_down.fsh");
            kawaseUpProgram =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/esp.vsh",
                            "assets/diadlo/shaders/core/esp_kawase_up.fsh");
            vao = GL30.glGenVertexArrays();
            vbo = GL15.glGenBuffers();
            ibo = GL15.glGenBuffers();
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(34962, vbo);
            GL15.glBufferData(34962, 80L, 35048);
            GL15.glBindBuffer(34963, ibo);
            GL15.glBufferData(34963, new int[] {0, 1, 2, 0, 2, 3}, 35044);
            GL30.glBindVertexArray(0);
            initialized = true;
        }
    }

    public static boolean isReady() {
        ensureInitialized();
        return gradientProgram != null
                && outlineProgram != null
                && kawaseDownProgram != null
                && kawaseUpProgram != null;
    }

    public static void drawTinted(
            int textureId,
            int colorTop,
            int colorBottom,
            float w,
            float h,
            boolean animate,
            float yOffset,
            float gradStrength) {
        ensureInitialized();
        if (textureId > 0) {
            Color top = new Color(colorTop, true);
            Color bottom = new Color(colorBottom, true);
            ShaderProgram program = gradientProgram;
            program.use();
            setMatrices(program, w, h);
            GL20.glUniform1i(program.getUniformLocation("Sampler0"), 0);
            GL20.glUniform2f(program.getUniformLocation("location"), 0.0F, 0.0F);
            GL20.glUniform2f(program.getUniformLocation("rectSize"), w, h);
            GL20.glUniform1f(program.getUniformLocation("yOffset"), yOffset);
            GL20.glUniform1f(program.getUniformLocation("gradStrength"), gradStrength);
            GL20.glUniform1i(program.getUniformLocation("animate"), animate ? 1 : 0);
            GL20.glUniform4f(
                    program.getUniformLocation("color1"),
                    top.getRed() / 255.0F,
                    top.getGreen() / 255.0F,
                    top.getBlue() / 255.0F,
                    top.getAlpha() / 255.0F);
            GL20.glUniform4f(
                    program.getUniformLocation("color2"),
                    bottom.getRed() / 255.0F,
                    bottom.getGreen() / 255.0F,
                    bottom.getBlue() / 255.0F,
                    bottom.getAlpha() / 255.0F);
            bindTexture(33984, textureId);
            drawQuad(program, 0.0F, 0.0F, w, h);
            GL11.glBindTexture(3553, 0);
        }
    }

    public static void drawSharpOutline(
            int textureId, int color, float thickness, float w, float h) {
        ensureInitialized();
        if (textureId > 0) {
            Color c = new Color(color, true);
            MinecraftClient mc = MinecraftClient.getInstance();
            float fbW = Math.max(1.0F, (float) mc.getWindow().getFramebufferWidth());
            float fbH = Math.max(1.0F, (float) mc.getWindow().getFramebufferHeight());
            ShaderProgram program = outlineProgram;
            program.use();
            setMatrices(program, w, h);
            GL20.glUniform1i(program.getUniformLocation("Sampler0"), 0);
            GL20.glUniform2f(program.getUniformLocation("texelSize"), 1.0F / fbW, 1.0F / fbH);
            GL20.glUniform1f(program.getUniformLocation("radius"), Math.max(1.0F, thickness));
            GL20.glUniform4f(
                    program.getUniformLocation("color"),
                    c.getRed() / 255.0F,
                    c.getGreen() / 255.0F,
                    c.getBlue() / 255.0F,
                    c.getAlpha() / 255.0F);
            bindTexture(33984, textureId);
            drawQuad(program, 0.0F, 0.0F, w, h);
            GL11.glBindTexture(3553, 0);
        }
    }

    public static int renderBloom(int srcTexture, int iterations, float offset, float divider) {
        ensureInitialized();
        if (srcTexture <= 0) {
            return 0;
        } else {
            MinecraftClient mc = MinecraftClient.getInstance();
            int fbW = Math.max(1, mc.getWindow().getFramebufferWidth());
            int fbH = Math.max(1, mc.getWindow().getFramebufferHeight());
            int iters = Math.max(1, Math.min(bloomTargets.length - 2, iterations));
            ensureBloomTargets(iters, fbW, fbH);
            renderPass(kawaseDownProgram, bloomTargets[1], srcTexture, offset, divider, 0, 0);

            for (int i = 1; i < iters; i++) {
                renderPass(
                        kawaseDownProgram,
                        bloomTargets[i + 1],
                        bloomTargets[i].texture,
                        offset,
                        divider,
                        0,
                        0);
            }

            for (int i = iters; i > 1; i--) {
                renderPass(
                        kawaseUpProgram,
                        bloomTargets[i - 1],
                        bloomTargets[i].texture,
                        offset,
                        divider,
                        0,
                        0);
            }

            renderPass(
                    kawaseUpProgram,
                    bloomTargets[0],
                    bloomTargets[1].texture,
                    offset,
                    divider,
                    1,
                    srcTexture);
            return bloomTargets[0].texture;
        }
    }

    private static void renderPass(
            ShaderProgram program,
            ShaderEspPipeline.RenderTarget target,
            int inputTexture,
            float offset,
            float divider,
            int check,
            int checkTexture) {
        if (target != null && target.fbo != 0) {
            GL30.glBindFramebuffer(36160, target.fbo);
            GL11.glViewport(0, 0, target.width, target.height);
            GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GL11.glClear(16384);
            GL11.glDisable(2929);
            GL11.glDisable(2884);
            GL11.glDisable(3042);
            program.use();
            setMatrices(program, target.width, target.height);
            GL20.glUniform1i(program.getUniformLocation("Sampler0"), 0);
            GL20.glUniform2f(program.getUniformLocation("offset"), offset, offset);
            GL20.glUniform2f(
                    program.getUniformLocation("halfpixel"),
                    1.0F / target.width,
                    1.0F / target.height);
            GL20.glUniform2f(program.getUniformLocation("resolution"), target.width, target.height);
            int dividerLoc = program.getUniformLocation("divider");
            if (dividerLoc != -1) {
                GL20.glUniform1f(dividerLoc, divider);
            }

            int checkLoc = program.getUniformLocation("check");
            if (checkLoc != -1) {
                GL20.glUniform1i(checkLoc, check);
            }

            int sampler1Loc = program.getUniformLocation("Sampler1");
            if (sampler1Loc != -1) {
                GL20.glUniform1i(sampler1Loc, 1);
                bindTexture(33985, check == 1 ? checkTexture : 0);
            }

            bindTexture(33984, inputTexture);
            drawQuad(program, 0.0F, 0.0F, target.width, target.height);
            if (sampler1Loc != -1) {
                bindTexture(33985, 0);
            }

            GL13.glActiveTexture(33984);
            GL11.glBindTexture(3553, 0);
        }
    }

    private static void ensureBloomTargets(int iterations, int fbW, int fbH) {
        if (bloomIterations != iterations) {
            for (int i = 0; i < bloomTargets.length; i++) {
                if (bloomTargets[i] != null) {
                    bloomTargets[i].delete();
                    bloomTargets[i] = null;
                }
            }

            bloomIterations = iterations;
        }

        bloomTargets[0] = ensureTarget(bloomTargets[0], fbW, fbH);

        for (int ix = 1; ix <= iterations + 1; ix++) {
            int w = Math.max(1, (int) (fbW / Math.pow(2.0, ix - 1)));
            int h = Math.max(1, (int) (fbH / Math.pow(2.0, ix - 1)));
            bloomTargets[ix] = ensureTarget(bloomTargets[ix], w, h);
        }
    }

    private static ShaderEspPipeline.RenderTarget ensureTarget(
            ShaderEspPipeline.RenderTarget target, int width, int height) {
        if (target == null) {
            target = new ShaderEspPipeline.RenderTarget();
        }

        if (target.width != width || target.height != height || target.fbo == 0) {
            target.ensure(width, height);
        }

        return target;
    }

    public static GlState.Snapshot beginRender() {
        ensureInitialized();
        GlState.Snapshot snapshot = GlState.push();
        GL11.glDisable(2929);
        GL11.glDisable(2884);
        GL11.glEnable(3042);
        GL14.glBlendFuncSeparate(770, 771, 1, 0);
        return snapshot;
    }

    public static void endRender(GlState.Snapshot snapshot) {
        GlState.pop(snapshot);
    }

    public static void bindMainTarget(GlState.Snapshot snapshot, int fbW, int fbH) {
        GL30.glBindFramebuffer(36160, snapshot.drawFramebuffer);
        GL11.glViewport(0, 0, fbW, fbH);
        GL11.glEnable(3042);
        GL14.glBlendFuncSeparate(770, 771, 1, 0);
    }

    private static void setMatrices(ShaderProgram program, float width, float height) {
        int projLoc = program.getUniformLocation("ProjMat");
        if (projLoc != -1) {
            new Matrix4f()
                    .ortho(0.0F, width, height, 0.0F, -1000.0F, 1000.0F)
                    .get(projectionBuffer);
            GL20.glUniformMatrix4fv(projLoc, false, projectionBuffer);
        }

        int mvLoc = program.getUniformLocation("ModelViewMat");
        if (mvLoc != -1) {
            GL20.glUniformMatrix4fv(mvLoc, false, MODEL_VIEW_IDENTITY);
        }
    }

    private static void drawQuad(
            ShaderProgram program, float x, float y, float width, float height) {
        uploadQuad(x, y, width, height);
        bindAttributes(program);
        GL11.glDrawElements(4, 6, 5125, 0L);
        unbindAttributes(program);
    }

    private static void uploadQuad(float x, float y, float width, float height) {
        float right = x + width;
        float bottom = y + height;
        quadVertices[0] = x;
        quadVertices[1] = y;
        quadVertices[2] = 0.0F;
        quadVertices[3] = 0.0F;
        quadVertices[4] = 1.0F;
        quadVertices[5] = x;
        quadVertices[6] = bottom;
        quadVertices[7] = 0.0F;
        quadVertices[8] = 0.0F;
        quadVertices[9] = 0.0F;
        quadVertices[10] = right;
        quadVertices[11] = bottom;
        quadVertices[12] = 0.0F;
        quadVertices[13] = 1.0F;
        quadVertices[14] = 0.0F;
        quadVertices[15] = right;
        quadVertices[16] = y;
        quadVertices[17] = 0.0F;
        quadVertices[18] = 1.0F;
        quadVertices[19] = 1.0F;
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(34962, vbo);
        GL15.glBufferSubData(34962, 0L, quadVertices);
    }

    private static void bindAttributes(ShaderProgram program) {
        int posLoc = GL20.glGetAttribLocation(program.id(), "Position");
        int uvLoc = GL20.glGetAttribLocation(program.id(), "UV0");
        if (posLoc != -1) {
            GL20.glEnableVertexAttribArray(posLoc);
            GL20.glVertexAttribPointer(posLoc, 3, 5126, false, 20, 0L);
        }

        if (uvLoc != -1) {
            GL20.glEnableVertexAttribArray(uvLoc);
            GL20.glVertexAttribPointer(uvLoc, 2, 5126, false, 20, 12L);
        }
    }

    private static void unbindAttributes(ShaderProgram program) {
        int posLoc = GL20.glGetAttribLocation(program.id(), "Position");
        int uvLoc = GL20.glGetAttribLocation(program.id(), "UV0");
        if (posLoc != -1) {
            GL20.glDisableVertexAttribArray(posLoc);
        }

        if (uvLoc != -1) {
            GL20.glDisableVertexAttribArray(uvLoc);
        }

        GL30.glBindVertexArray(0);
    }

    private static void bindTexture(int unit, int textureId) {
        GL13.glActiveTexture(unit);
        GL11.glBindTexture(3553, textureId);
    }

    @Environment(EnvType.CLIENT)
    private static final class RenderTarget {
        private int fbo;
        private int texture;
        private int width;
        private int height;

        private void ensure(int width, int height) {
            if (width > 0 && height > 0) {
                if (this.fbo == 0) {
                    this.fbo = GL30.glGenFramebuffers();
                }

                if (this.texture == 0) {
                    this.texture = GL11.glGenTextures();
                }

                this.width = width;
                this.height = height;
                GL11.glBindTexture(3553, this.texture);
                GL11.glTexParameteri(3553, 10241, 9729);
                GL11.glTexParameteri(3553, 10240, 9729);
                GL11.glTexParameteri(3553, 10242, 33648);
                GL11.glTexParameteri(3553, 10243, 33648);
                GL11.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, 0L);
                GL30.glBindFramebuffer(36160, this.fbo);
                GL30.glFramebufferTexture2D(36160, 36064, 3553, this.texture, 0);
                GL30.glBindFramebuffer(36160, 0);
                GL11.glBindTexture(3553, 0);
            }
        }

        private void delete() {
            if (this.fbo != 0) {
                try {
                    GL30.glDeleteFramebuffers(this.fbo);
                } catch (Exception var3) {
                }

                this.fbo = 0;
            }

            if (this.texture != 0) {
                try {
                    GL11.glDeleteTextures(this.texture);
                } catch (Exception var2) {
                }

                this.texture = 0;
            }

            this.width = 0;
            this.height = 0;
        }
    }
}
