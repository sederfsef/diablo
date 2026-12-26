package diadlo.renderengine.render;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.GlTexture;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

import java.nio.FloatBuffer;

@Environment(EnvType.CLIENT)
public final class TorusReflectionRenderer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static TorusReflectionRenderer instance;
    private static final int SLICES = 10;
    private static final int LOOPS = 30;
    private static final int VERTS = 1800;
    private static final int FLOATS_PER_VERT = 6;
    private final float[] geometry = new float[10800];
    private ShaderProgram shader;
    private boolean failed;
    private int vao;
    private int vbo;
    private int drawFbo;
    private GpuTexture sceneCopy;
    private int lastW = -1;
    private int lastH = -1;
    private GlState.Snapshot snapshot;
    private boolean active;

    public static TorusReflectionRenderer getInstance() {
        if (instance == null) {
            instance = new TorusReflectionRenderer();
        }

        return instance;
    }

    private void ensureInit() {
        if (this.shader == null && !this.failed) {
            try {
                this.shader =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/torus/torus_reflection.vsh",
                                "assets/diadlo/shaders/core/torus/torus_reflection.fsh");
                this.vao = GL30.glGenVertexArrays();
                this.vbo = GL15.glGenBuffers();
                GL30.glBindVertexArray(this.vao);
                GL15.glBindBuffer(34962, this.vbo);
                GL15.glBufferData(34962, this.geometry.length * 4L, 35040);
                int stride = 24;
                int posLoc = GL20.glGetAttribLocation(this.shader.id(), "Position");
                if (posLoc >= 0) {
                    GL20.glVertexAttribPointer(posLoc, 3, 5126, false, stride, 0L);
                    GL20.glEnableVertexAttribArray(posLoc);
                }

                int normLoc = GL20.glGetAttribLocation(this.shader.id(), "Normal");
                if (normLoc >= 0) {
                    GL20.glVertexAttribPointer(normLoc, 3, 5126, false, stride, 12L);
                    GL20.glEnableVertexAttribArray(normLoc);
                }

                GL30.glBindVertexArray(0);
                GL15.glBindBuffer(34962, 0);
                this.drawFbo = GL30.glGenFramebuffers();
            } catch (Exception var4) {
                this.failed = true;
                System.err.println("[Diadlo client] Torus reflection init failed: " + var4.getMessage());
            }
        }
    }

    private void ensureSceneCopy(int w, int h) {
        if (this.sceneCopy == null || w != this.lastW || h != this.lastH) {
            if (this.sceneCopy != null) {
                this.sceneCopy.close();
                this.sceneCopy = null;
            }

            this.sceneCopy =
                    RenderSystem.getDevice()
                            .createTexture(
                                    () -> "diadlo:torus_scene",
                                    5,
                                    TextureFormat.RGBA8,
                                    w,
                                    h,
                                    1,
                                    1);
            this.lastW = w;
            this.lastH = h;
        }
    }

    private static int glId(GpuTexture tex) {
        return tex instanceof GlTexture gl ? gl.getGlId() : 0;
    }

    public boolean begin(
            boolean useDepth,
            Matrix4f proj,
            double camX,
            double camY,
            double camZ,
            float freq,
            float opacity) {
        if (this.failed) {
            return false;
        } else {
            Framebuffer fb = mc.getFramebuffer();
            if (fb != null && fb.getColorAttachment() != null) {
                int colorTex = glId(fb.getColorAttachment());
                if (colorTex <= 0) {
                    return false;
                } else {
                    int depthTex = 0;
                    if (useDepth && fb.getDepthAttachment() != null) {
                        depthTex = glId(fb.getDepthAttachment());
                    }

                    int w = fb.textureWidth;
                    int h = fb.textureHeight;
                    if (w > 0 && h > 0) {
                        this.ensureInit();
                        if (this.shader == null) {
                            return false;
                        } else {
                            this.ensureSceneCopy(w, h);
                            CommandEncoder encoder =
                                    RenderSystem.getDevice().createCommandEncoder();
                            encoder.copyTextureToTexture(
                                    fb.getColorAttachment(), this.sceneCopy, 0, 0, 0, 0, 0, w, h);
                            int sceneTex = glId(this.sceneCopy);
                            if (sceneTex <= 0) {
                                return false;
                            } else {
                                this.snapshot = GlState.push();
                                this.active = true;
                                GL30.glBindFramebuffer(36160, this.drawFbo);
                                GL30.glFramebufferTexture2D(36160, 36064, 3553, colorTex, 0);
                                boolean depthOk = false;
                                if (depthTex > 0) {
                                    GL30.glFramebufferTexture2D(36160, 36096, 3553, depthTex, 0);
                                    depthOk = GL30.glCheckFramebufferStatus(36160) == 36053;
                                    if (!depthOk) {
                                        GL30.glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
                                    }
                                } else {
                                    GL30.glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
                                }

                                GL11.glViewport(0, 0, w, h);
                                GL11.glEnable(3042);
                                GL14.glBlendFuncSeparate(770, 771, 1, 771);
                                GL11.glDisable(2884);
                                GL11.glDisable(3089);
                                if (depthOk) {
                                    GL11.glEnable(2929);
                                    GL11.glDepthFunc(515);
                                    GL11.glDepthMask(false);
                                } else {
                                    GL11.glDisable(2929);
                                }

                                this.shader.use();
                                MemoryStack stack = MemoryStack.stackPush();

                                try {
                                    FloatBuffer buf = stack.mallocFloat(16);
                                    proj.get(buf);
                                    GL20.glUniformMatrix4fv(
                                            this.shader.getUniformLocation("ProjMat"), false, buf);
                                } catch (Throwable var231) {
                                    if (stack != null) {
                                        try {
                                            stack.close();
                                        } catch (Throwable var22) {
                                            var231.addSuppressed(var22);
                                        }
                                    }

                                    throw var231;
                                }

                                if (stack != null) {
                                    stack.close();
                                }

                                GL20.glUniform1i(this.shader.getUniformLocation("Tex0"), 0);
                                GL20.glUniform1f(this.shader.getUniformLocation("Freq"), freq);
                                GL20.glUniform1f(
                                        this.shader.getUniformLocation("Opacity"), opacity);
                                GL20.glUniform3f(
                                        this.shader.getUniformLocation("CamPos"),
                                        (float) camX,
                                        (float) camY,
                                        (float) camZ);
                                GL13.glActiveTexture(33984);
                                GL11.glBindTexture(3553, sceneTex);
                                GL11.glTexParameteri(3553, 10241, 9729);
                                GL11.glTexParameteri(3553, 10240, 9729);
                                GL11.glTexParameteri(3553, 10242, 33071);
                                GL11.glTexParameteri(3553, 10243, 33071);
                                return true;
                            }
                        }
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        }
    }

    public void renderTorus(Matrix4f modelView, float outerRad, float innerRad) {
        if (this.active
                && this.shader != null
                && !(innerRad <= 1.0E-4F)
                && !(outerRad <= 1.0E-4F)) {
            MemoryStack stack = MemoryStack.stackPush();

            try {
                FloatBuffer buf = stack.mallocFloat(16);
                modelView.get(buf);
                GL20.glUniformMatrix4fv(this.shader.getUniformLocation("ModelViewMat"), false, buf);
            } catch (Throwable var81) {
                if (stack != null) {
                    try {
                        stack.close();
                    } catch (Throwable var7) {
                        var81.addSuppressed(var7);
                    }
                }

                throw var81;
            }

            if (stack != null) {
                stack.close();
            }

            this.buildGeometry(outerRad, innerRad);
            GL30.glBindVertexArray(this.vao);
            GL15.glBindBuffer(34962, this.vbo);
            GL15.glBufferSubData(34962, 0L, this.geometry);
            GL11.glDrawArrays(4, 0, 1800);
            GL30.glBindVertexArray(0);
        }
    }

    public void end() {
        if (this.active) {
            GL11.glBindTexture(3553, 0);
            GL30.glBindVertexArray(0);
            GL15.glBindBuffer(34962, 0);
            GL20.glUseProgram(0);
            if (this.snapshot != null) {
                GlState.pop(this.snapshot);
                this.snapshot = null;
            }

            this.active = false;
        }
    }

    private void buildGeometry(float outerRad, float innerRad) {
        int idx = 0;

        for (int i = 0; i < 10; i++) {
            double t0 = (Math.PI * 2) * i / 10.0;
            double t1 = (Math.PI * 2) * (i + 1) / 10.0;

            for (int j = 0; j < 30; j++) {
                double p0 = (Math.PI * 2) * j / 30.0;
                double p1 = (Math.PI * 2) * (j + 1) / 30.0;
                idx = this.putVert(idx, t0, p0, outerRad, innerRad);
                idx = this.putVert(idx, t1, p0, outerRad, innerRad);
                idx = this.putVert(idx, t1, p1, outerRad, innerRad);
                idx = this.putVert(idx, t0, p0, outerRad, innerRad);
                idx = this.putVert(idx, t1, p1, outerRad, innerRad);
                idx = this.putVert(idx, t0, p1, outerRad, innerRad);
            }
        }
    }

    private int putVert(int idx, double theta, double phi, float outerRad, float innerRad) {
        double cosT = Math.cos(theta);
        double sinT = Math.sin(theta);
        double cosP = Math.cos(phi);
        double sinP = Math.sin(phi);
        float px = (float) ((outerRad + innerRad * cosT) * cosP);
        float py = (float) ((outerRad + innerRad * cosT) * sinP);
        float pz = (float) (innerRad * sinT);
        float nx = (float) (cosT * cosP);
        float ny = (float) (cosT * sinP);
        float nz = (float) sinT;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-6F) {
            nx /= len;
            ny /= len;
            nz /= len;
        }

        this.geometry[idx++] = px;
        this.geometry[idx++] = py;
        this.geometry[idx++] = pz;
        this.geometry[idx++] = nx;
        this.geometry[idx++] = ny;
        this.geometry[idx++] = nz;
        return idx;
    }
}
