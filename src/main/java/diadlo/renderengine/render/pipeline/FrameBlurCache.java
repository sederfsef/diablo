package diadlo.renderengine.render.pipeline;

import com.mojang.blaze3d.textures.GpuTextureView;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.GlTexture;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.renderengine.providers.ShaderProgram;

import java.nio.ByteBuffer;

public final class FrameBlurCache {
    private static ShaderProgram shader;
    private static boolean initFailed = false;
    private static int vao;
    private static int vbo;
    private static final int[] tex = new int[2];
    private static final int[] fbo = new int[2];
    private static int bufW;
    private static int bufH;
    private static int locTex = -1;
    private static int locTexel = -1;
    private static int locDir = -1;
    private static int locSigma = -1;
    private static long lastFrameId = -1L;
    private static float lastSigma = -1.0F;
    private static int resultTex = 0;
    private static int cachedWidth;
    private static int cachedHeight;

    private FrameBlurCache() {}

    public static float sigmaForRadius(float blurRadius) {
        return Math.max(blurRadius * 0.85F, 2.0F);
    }

    private static boolean ensureInit() {
        if (shader != null && vao != 0) {
            return true;
        } else if (initFailed) {
            return false;
        } else {
            try {
                shader =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/blur_prepass.vsh",
                                "assets/diadlo/shaders/core/blur_prepass.fsh");
                locTex = shader.getUniformLocation("uTex");
                locTexel = shader.getUniformLocation("uTexel");
                locDir = shader.getUniformLocation("uDir");
                locSigma = shader.getUniformLocation("uSigma");
                int aPosLoc = GL20.glGetAttribLocation(shader.id(), "aPos");
                if (aPosLoc < 0) {
                    aPosLoc = 0;
                }

                vao = GL30.glGenVertexArrays();
                vbo = GL15.glGenBuffers();
                GL30.glBindVertexArray(vao);
                GL15.glBindBuffer(34962, vbo);
                float[] verts = new float[] {-1.0F, -1.0F, 3.0F, -1.0F, -1.0F, 3.0F};
                GL15.glBufferData(34962, verts, 35044);
                GL20.glEnableVertexAttribArray(aPosLoc);
                GL20.glVertexAttribPointer(aPosLoc, 2, 5126, false, 0, 0L);
                GL30.glBindVertexArray(0);
                GL15.glBindBuffer(34962, 0);
                return true;
            } catch (Exception var2) {
                System.err.println("FrameBlurCache init failed: " + var2.getMessage());
                var2.printStackTrace();
                initFailed = true;
                return false;
            }
        }
    }

    private static void ensureTargets(int w, int h) {
        if (w != bufW || h != bufH || tex[0] == 0) {
            releaseTargets();
            bufW = w;
            bufH = h;

            for (int i = 0; i < 2; i++) {
                tex[i] = GL11.glGenTextures();
                GL11.glBindTexture(3553, tex[i]);
                GL11.glTexImage2D(3553, 0, 32856, w, h, 0, 6408, 5121, (ByteBuffer) null);
                GL11.glTexParameteri(3553, 10241, 9729);
                GL11.glTexParameteri(3553, 10240, 9729);
                GL11.glTexParameteri(3553, 10242, 33071);
                GL11.glTexParameteri(3553, 10243, 33071);
                fbo[i] = GL30.glGenFramebuffers();
                GL30.glBindFramebuffer(36160, fbo[i]);
                GL30.glFramebufferTexture2D(36160, 36064, 3553, tex[i], 0);
                GL11.glDrawBuffer(36064);
            }

            GL30.glBindFramebuffer(36160, 0);
            GL11.glBindTexture(3553, 0);
        }
    }

    public static int prepareForRadius(float blurRadius) {
        return 0;
    }

    public static void captureLiquidBlurFrame() {}

    public static int getBlurredTexture() {
        return resultTex;
    }

    public static int getWidth() {
        return cachedWidth;
    }

    public static int getHeight() {
        return cachedHeight;
    }

    private static void releaseTargets() {
        for (int i = 0; i < 2; i++) {
            if (tex[i] != 0) {
                GL11.glDeleteTextures(tex[i]);
                tex[i] = 0;
            }

            if (fbo[i] != 0) {
                GL30.glDeleteFramebuffers(fbo[i]);
                fbo[i] = 0;
            }
        }

        bufW = 0;
        bufH = 0;
    }

    public static void invalidate() {
        lastFrameId = -1L;
        lastSigma = -1.0F;
        resultTex = 0;
    }

    public static void close() {
        releaseTargets();
        if (shader != null) {
            shader.delete();
            shader = null;
        }

        if (vao != 0) {
            GL30.glDeleteVertexArrays(vao);
            vao = 0;
        }

        if (vbo != 0) {
            GL15.glDeleteBuffers(vbo);
            vbo = 0;
        }

        initFailed = false;
        invalidate();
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
}
