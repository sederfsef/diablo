package diadlo.renderengine.render;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.module.impl.visuals.Ambience;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

@Environment(EnvType.CLIENT)
public final class WetWorldRenderer {
    private static WetWorldRenderer instance;
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private ShaderProgram wetWorldProgram;
    private int quadVao = 0;
    private int quadVbo = 0;
    private int quadIbo = 0;
    private int drawFbo = 0;
    private boolean initialized = false;
    private GpuTexture sceneCopy;
    private int lastW = -1;
    private int lastH = -1;
    private final float[] quadVertices = new float[20];

    public static WetWorldRenderer getInstance() {
        if (instance == null) {
            instance = new WetWorldRenderer();
        }

        return instance;
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            try {
                this.wetWorldProgram =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/fullscreen_quad.vsh",
                                "assets/diadlo/shaders/core/wet_world.fsh");
                this.quadVao = GL30.glGenVertexArrays();
                this.quadVbo = GL15.glGenBuffers();
                this.quadIbo = GL15.glGenBuffers();
                GL30.glBindVertexArray(this.quadVao);
                GL15.glBindBuffer(34962, this.quadVbo);
                GL15.glBufferData(34962, 80L, 35048);
                int[] indices = new int[] {0, 1, 2, 0, 2, 3};
                GL15.glBindBuffer(34963, this.quadIbo);
                GL15.glBufferData(34963, indices, 35044);
                GL30.glBindVertexArray(0);
                GL15.glBindBuffer(34962, 0);
                GL15.glBindBuffer(34963, 0);
                this.drawFbo = GL30.glGenFramebuffers();
                this.initialized = true;
            } catch (Exception var2) {
                var2.printStackTrace();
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
                                    () -> "diadlo:wet_world_scene",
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

    private static int getColorGlId(Framebuffer fb) {
        if (fb == null) {
            return 0;
        } else {
            try {
                if (fb.getColorAttachment() instanceof GlTexture gl) {
                    return gl.getGlId();
                }
            } catch (Throwable var5) {
            }

            try {
                GpuTextureView view = fb.getColorAttachmentView();
                if (view != null && !view.isClosed() && view.texture() instanceof GlTexture gl) {
                    return gl.getGlId();
                }
            } catch (Throwable var4) {
            }

            return 0;
        }
    }

    private static int getDepthGlId(Framebuffer fb) {
        if (fb == null) {
            return 0;
        } else {
            try {
                if (fb.getDepthAttachment() instanceof GlTexture gl) {
                    return gl.getGlId();
                }
            } catch (Throwable var5) {
            }

            try {
                GpuTextureView view = fb.getDepthAttachmentView();
                if (view != null && !view.isClosed() && view.texture() instanceof GlTexture gl) {
                    return gl.getGlId();
                }
            } catch (Throwable var4) {
            }

            return 0;
        }
    }

    public void render(
            Camera camera, Matrix4f positionMatrix, Matrix4f projectionMatrix, float tickDelta) {
        if (Ambience.isEnabled()
                && Ambience.wetWorld.get()
                && this.mc.world != null
                && this.mc.player != null
                && this.mc.getFramebuffer() != null
                && camera != null
                && camera.isReady()
                && camera.getSubmersionType() == CameraSubmersionType.NONE) {
            Framebuffer fb = this.mc.getFramebuffer();
            if (fb.getColorAttachment() != null && fb.getDepthAttachment() != null) {
                int colorTex = getColorGlId(fb);
                int depthTex = getDepthGlId(fb);
                if (colorTex > 0 && depthTex > 0) {
                    int width = fb.textureWidth;
                    int height = fb.textureHeight;
                    if (width > 0 && height > 0) {
                        this.ensureInitialized();
                        if (this.initialized && this.wetWorldProgram != null) {
                            this.ensureSceneCopy(width, height);
                            CommandEncoder encoder =
                                    RenderSystem.getDevice().createCommandEncoder();
                            encoder.copyTextureToTexture(
                                    fb.getColorAttachment(),
                                    this.sceneCopy,
                                    0,
                                    0,
                                    0,
                                    0,
                                    0,
                                    width,
                                    height);
                            int sceneTex = glId(this.sceneCopy);
                            if (sceneTex > 0) {
                                GlState.Snapshot snapshot = GlState.push();

                                try {
                                    GL11.glDisable(2929);
                                    GL11.glDisable(2884);
                                    GL11.glDisable(3042);
                                    GL11.glDisable(3089);
                                    GL11.glBindTexture(3553, depthTex);
                                    GL11.glTexParameteri(3553, 34892, 0);
                                    GL11.glTexParameteri(3553, 10241, 9728);
                                    GL11.glTexParameteri(3553, 10240, 9728);
                                    GL11.glTexParameteri(3553, 10242, 33071);
                                    GL11.glTexParameteri(3553, 10243, 33071);
                                    GL11.glBindTexture(3553, 0);
                                    GL30.glBindFramebuffer(36160, this.drawFbo);
                                    GL30.glFramebufferTexture2D(36160, 36064, 3553, colorTex, 0);
                                    GL30.glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
                                    GL11.glViewport(0, 0, width, height);
                                    this.wetWorldProgram.use();
                                    GL13.glActiveTexture(33984);
                                    GL11.glBindTexture(3553, sceneTex);
                                    this.wetWorldProgram.setUniform("Sampler0", 0);
                                    GL13.glActiveTexture(33985);
                                    GL11.glBindTexture(3553, depthTex);
                                    this.wetWorldProgram.setUniform("Sampler1", 1);
                                    Matrix4f viewProj =
                                            new Matrix4f(projectionMatrix).mul(positionMatrix);
                                    Matrix4f invViewProj = new Matrix4f(viewProj).invert();
                                    Vec3d camPos = camera.getCameraPos();
                                    boolean hasSky = this.mc.world.getDimension().hasSkyLight();
                                    float timeOfDay =
                                            (float) (this.mc.world.getTimeOfDay() % 24000L);
                                    float skyAngle = timeOfDay / 24000.0F * (float) (Math.PI * 2);
                                    float sunX = -MathHelper.sin(skyAngle);
                                    float sunY = MathHelper.cos(skyAngle);
                                    float sunZ = 0.0F;
                                    float skyR = 0.45F;
                                    float skyG = 0.6F;
                                    float skyB = 0.9F;
                                    if (!hasSky) {
                                        skyR = 0.1F;
                                        skyG = 0.05F;
                                        skyB = 0.15F;
                                    } else if (sunY < 0.0F) {
                                        skyR = 0.05F;
                                        skyG = 0.06F;
                                        skyB = 0.12F;
                                    } else if (sunY < 0.2F) {
                                        skyR = 0.85F;
                                        skyG = 0.45F;
                                        skyB = 0.35F;
                                    }

                                    float reflectivity =
                                            Ambience.wetWorldReflection.get().floatValue() / 100.0F;
                                    float wetness =
                                            Ambience.wetWorldAmount.get().floatValue() / 100.0F;
                                    float ripple = 0.35F;
                                    float gloss = hasSky ? 0.45F : 0.0F;
                                    float steps =
                                            Ambience.wetWorldQuality.is("Низкое")
                                                    ? 14.0F
                                                    : (Ambience.wetWorldQuality.is("Высокое")
                                                            ? 40.0F
                                                            : 24.0F);
                                    float hitThickness = 0.98F;
                                    float maxDist = 24.0F;
                                    float upOnly = 1.0F;
                                    float time =
                                            (float)
                                                    (System.currentTimeMillis()
                                                            % 3600000L
                                                            / 1000.0);
                                    this.wetWorldProgram.setUniformMatrix4f("ViewProj", viewProj);
                                    this.wetWorldProgram.setUniformMatrix4f(
                                            "InvViewProj", invViewProj);
                                    this.wetWorldProgram.setUniform(
                                            "CamPos",
                                            (float) camPos.x,
                                            (float) camPos.y,
                                            (float) camPos.z);
                                    this.wetWorldProgram.setUniform("SkyTint", skyR, skyG, skyB);
                                    this.wetWorldProgram.setUniform("SunDir", sunX, sunY, sunZ);
                                    this.wetWorldProgram.setUniform("Reflectivity", reflectivity);
                                    this.wetWorldProgram.setUniform("Wetness", wetness);
                                    this.wetWorldProgram.setUniform("Ripple", ripple);
                                    this.wetWorldProgram.setUniform("Gloss", gloss);
                                    this.wetWorldProgram.setUniform("Steps", steps);
                                    this.wetWorldProgram.setUniform("HitThickness", hitThickness);
                                    this.wetWorldProgram.setUniform("MaxDistance", maxDist);
                                    this.wetWorldProgram.setUniform("UpOnly", upOnly);
                                    this.wetWorldProgram.setUniform("Time", time);
                                    this.wetWorldProgram.setUniformMatrix4f(
                                            "ProjMat",
                                            new Matrix4f()
                                                    .setOrtho(
                                                            0.0F, width, height, 0.0F, -1000.0F,
                                                            1000.0F));
                                    this.wetWorldProgram.setUniformMatrix4f(
                                            "ModelViewMat", new Matrix4f().identity());
                                    this.drawQuad(this.wetWorldProgram, width, height);
                                    GL13.glActiveTexture(33985);
                                    GL11.glBindTexture(3553, 0);
                                    GL13.glActiveTexture(33984);
                                    GL11.glBindTexture(3553, 0);
                                } finally {
                                    GlState.pop(snapshot);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void drawQuad(ShaderProgram program, float width, float height) {
        this.quadVertices[0] = 0.0F;
        this.quadVertices[1] = 0.0F;
        this.quadVertices[2] = 0.0F;
        this.quadVertices[3] = 0.0F;
        this.quadVertices[4] = 1.0F;
        this.quadVertices[5] = 0.0F;
        this.quadVertices[6] = height;
        this.quadVertices[7] = 0.0F;
        this.quadVertices[8] = 0.0F;
        this.quadVertices[9] = 0.0F;
        this.quadVertices[10] = width;
        this.quadVertices[11] = height;
        this.quadVertices[12] = 0.0F;
        this.quadVertices[13] = 1.0F;
        this.quadVertices[14] = 0.0F;
        this.quadVertices[15] = width;
        this.quadVertices[16] = 0.0F;
        this.quadVertices[17] = 0.0F;
        this.quadVertices[18] = 1.0F;
        this.quadVertices[19] = 1.0F;
        GL30.glBindVertexArray(this.quadVao);
        GL15.glBindBuffer(34962, this.quadVbo);
        GL15.glBufferSubData(34962, 0L, this.quadVertices);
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

        GL11.glDrawElements(4, 6, 5125, 0L);
        if (posLoc != -1) {
            GL20.glDisableVertexAttribArray(posLoc);
        }

        if (uvLoc != -1) {
            GL20.glDisableVertexAttribArray(uvLoc);
        }

        GL30.glBindVertexArray(0);
        GL15.glBindBuffer(34962, 0);
    }
}
