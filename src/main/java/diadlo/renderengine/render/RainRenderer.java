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
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap.Type;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.module.impl.visuals.Ambience;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

import java.nio.ByteBuffer;
import java.util.Random;

@Environment(EnvType.CLIENT)
public final class RainRenderer {
    private static RainRenderer instance;
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private ShaderProgram ambientParticlesProgram;
    private ShaderProgram rainScreenProgram;
    private NativeImage heightmapImage;
    private NativeImageBackedTexture heightmapTextureObj;
    private float roofX;
    private float roofZ;
    private float roofY;
    private long lastHeightmapTime = 0L;
    private boolean heightmapValid = false;
    private int particlesVao = 0;
    private int particlesVbo = 0;
    private int particlesIbo = 0;
    private int lastParticleCount = 0;
    private int particleIndicesCount = 0;
    private int quadVao = 0;
    private int quadVbo = 0;
    private int quadIbo = 0;
    private int drawFbo = 0;
    private GpuTexture sceneCopy;
    private int lastW = -1;
    private int lastH = -1;
    private boolean initialized = false;
    private final Vector3f camRight = new Vector3f();
    private final Vector3f camUp = new Vector3f();
    private final float[] quadVertices = new float[20];

    public static RainRenderer getInstance() {
        if (instance == null) {
            instance = new RainRenderer();
        }

        return instance;
    }

    private void ensureInitialized() {
        if (!this.initialized) {
            try {
                this.ambientParticlesProgram =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/ambient_particles.vsh",
                                "assets/diadlo/shaders/core/ambient_particles.fsh");
                this.rainScreenProgram =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/fullscreen_quad.vsh",
                                "assets/diadlo/shaders/core/rain_screen.fsh");
                this.quadVao = GL30.glGenVertexArrays();
                this.quadVbo = GL15.glGenBuffers();
                this.quadIbo = GL15.glGenBuffers();
                GL30.glBindVertexArray(this.quadVao);
                GL15.glBindBuffer(34962, this.quadVbo);
                GL15.glBufferData(34962, 80L, 35048);
                int[] quadIndices = new int[] {0, 1, 2, 0, 2, 3};
                GL15.glBindBuffer(34963, this.quadIbo);
                GL15.glBufferData(34963, quadIndices, 35044);
                GL30.glBindVertexArray(0);
                GL15.glBindBuffer(34962, 0);
                GL15.glBindBuffer(34963, 0);
                this.drawFbo = GL30.glGenFramebuffers();
                this.heightmapImage = new NativeImage(96, 96, false);
                this.heightmapTextureObj =
                        new NativeImageBackedTexture(
                                () -> "diadlo:rain_heightmap", this.heightmapImage);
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
                                    () -> "diadlo:rain_scene", 5, TextureFormat.RGBA8, w, h, 1, 1);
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

    private void updateHeightmap(double camX, double camY, double camZ) {
        if (this.mc.world != null
                && this.heightmapImage != null
                && this.heightmapTextureObj != null) {
            long now = System.currentTimeMillis();
            float fX = (float) camX - 96.0F;
            float fZ = (float) camZ - 96.0F;
            boolean moved = Math.abs(fX - this.roofX) > 8.0F || Math.abs(fZ - this.roofZ) > 8.0F;
            if (!this.heightmapValid || moved || now - this.lastHeightmapTime >= 500L) {
                this.lastHeightmapTime = now;
                this.roofX = fX;
                this.roofZ = fZ;
                this.roofY = (float) camY;

                for (int i = 0; i < 96; i++) {
                    int blockZ = (int) Math.floor(this.roofZ + i * 2.0F);

                    for (int j = 0; j < 96; j++) {
                        int blockX = (int) Math.floor(this.roofX + j * 2.0F);
                        int topY = this.mc.world.getTopY(Type.MOTION_BLOCKING, blockX, blockZ);
                        int diff = MathHelper.clamp(Math.round(topY - this.roofY) + 128, 0, 255);
                        this.heightmapImage.setColorArgb(
                                j, i, 0xFF000000 | diff << 16 | diff << 8 | diff);
                    }
                }

                this.heightmapTextureObj.upload();
                this.heightmapValid = true;
            }
        }
    }

    private int getHeightmapGlId() {
        return this.heightmapTextureObj != null
                        && this.heightmapTextureObj.getGlTexture() instanceof GlTexture gl
                ? gl.getGlId()
                : 0;
    }

    private void ensureParticleMesh(int count) {
        if (this.particlesVao == 0 || this.lastParticleCount != count) {
            if (this.particlesVao == 0) {
                this.particlesVao = GL30.glGenVertexArrays();
            }

            if (this.particlesVbo == 0) {
                this.particlesVbo = GL15.glGenBuffers();
            }

            if (this.particlesIbo == 0) {
                this.particlesIbo = GL15.glGenBuffers();
            }

            this.lastParticleCount = count;
            this.particleIndicesCount = count * 6;
            ByteBuffer vertexData = BufferUtils.createByteBuffer(count * 4 * 36);
            ByteBuffer indexData = BufferUtils.createByteBuffer(count * 6 * 4);
            Random random = new Random(1592635409L);
            float cellX = 42.0F;
            float cellY = 30.0F;
            float cellZ = 42.0F;

            for (int i = 0; i < count; i++) {
                float px = random.nextFloat() * cellX;
                float py = random.nextFloat() * cellY;
                float pz = random.nextFloat() * cellZ;
                float phase = random.nextFloat();
                float speedVar = random.nextFloat();
                float sizeVar = random.nextFloat();
                float alphaVar = 0.58F + random.nextFloat() * 0.42F;
                this.putVertex(
                        vertexData, px, py, pz, 0.0F, 0.0F, phase, speedVar, sizeVar, alphaVar);
                this.putVertex(
                        vertexData, px, py, pz, 0.0F, 1.0F, phase, speedVar, sizeVar, alphaVar);
                this.putVertex(
                        vertexData, px, py, pz, 1.0F, 1.0F, phase, speedVar, sizeVar, alphaVar);
                this.putVertex(
                        vertexData, px, py, pz, 1.0F, 0.0F, phase, speedVar, sizeVar, alphaVar);
                int base = i * 4;
                indexData.putInt(base);
                indexData.putInt(base + 1);
                indexData.putInt(base + 2);
                indexData.putInt(base);
                indexData.putInt(base + 2);
                indexData.putInt(base + 3);
            }

            vertexData.flip();
            indexData.flip();
            GL30.glBindVertexArray(this.particlesVao);
            GL15.glBindBuffer(34962, this.particlesVbo);
            GL15.glBufferData(34962, vertexData, 35044);
            GL15.glBindBuffer(34963, this.particlesIbo);
            GL15.glBufferData(34963, indexData, 35044);
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 3, 5126, false, 36, 0L);
            GL20.glEnableVertexAttribArray(1);
            GL20.glVertexAttribPointer(1, 2, 5126, false, 36, 12L);
            GL20.glEnableVertexAttribArray(2);
            GL20.glVertexAttribPointer(2, 4, 5126, false, 36, 20L);
            GL30.glBindVertexArray(0);
            GL15.glBindBuffer(34962, 0);
            GL15.glBindBuffer(34963, 0);
        }
    }

    private void putVertex(
            ByteBuffer buf,
            float x,
            float y,
            float z,
            float u,
            float v,
            float r,
            float g,
            float b,
            float a) {
        buf.putFloat(x);
        buf.putFloat(y);
        buf.putFloat(z);
        buf.putFloat(u);
        buf.putFloat(v);
        buf.putFloat(r);
        buf.putFloat(g);
        buf.putFloat(b);
        buf.putFloat(a);
    }

    public void render(
            Camera camera, Matrix4f positionMatrix, Matrix4f projectionMatrix, float tickDelta) {
        if (Ambience.isEnabled()
                && Ambience.rain.get()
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
                if (colorTex > 0) {
                    int width = fb.textureWidth;
                    int height = fb.textureHeight;
                    if (width > 0 && height > 0) {
                        this.ensureInitialized();
                        if (this.initialized
                                && this.ambientParticlesProgram != null
                                && this.rainScreenProgram != null) {
                            Vec3d camPos = camera.getCameraPos();
                            this.updateHeightmap(camPos.x, camPos.y, camPos.z);
                            int heightmapGlId = this.getHeightmapGlId();
                            float density = Ambience.rainDensity.get().floatValue() / 100.0F;
                            float opacity = Ambience.rainOpacity.get().floatValue() / 100.0F;
                            float drops = Ambience.rainDrops.get().floatValue() / 100.0F;
                            float splashes = Ambience.rainSplashes.get().floatValue() / 100.0F;
                            boolean skyVisible =
                                    this.mc.world.isSkyVisible(
                                            BlockPos.ofFloored(this.mc.player.getEyePos()));
                            float dropsFactor = drops * (skyVisible ? 1.0F : 0.0F);
                            int particleCount = Math.max(100, Math.round(4000.0F * density));
                            this.ensureParticleMesh(particleCount);
                            float time = (float) (System.currentTimeMillis() % 3600000L / 1000.0);
                            Matrix4f viewProj = new Matrix4f(projectionMatrix).mul(positionMatrix);
                            Quaternionf rot = camera.getRotation();
                            rot.transform(this.camRight.set(1.0F, 0.0F, 0.0F));
                            rot.transform(this.camUp.set(0.0F, 1.0F, 0.0F));
                            GlState.Snapshot snapshot = GlState.push();

                            try {
                                if (depthTex > 0) {
                                    GL11.glBindTexture(3553, depthTex);
                                    GL11.glTexParameteri(3553, 34892, 0);
                                    GL11.glTexParameteri(3553, 10241, 9728);
                                    GL11.glTexParameteri(3553, 10240, 9728);
                                    GL11.glTexParameteri(3553, 10242, 33071);
                                    GL11.glTexParameteri(3553, 10243, 33071);
                                    GL11.glBindTexture(3553, 0);
                                }

                                if (opacity > 0.01F) {
                                    GL30.glBindFramebuffer(36160, this.drawFbo);
                                    GL30.glFramebufferTexture2D(36160, 36064, 3553, colorTex, 0);
                                    if (depthTex > 0) {
                                        GL30.glFramebufferTexture2D(
                                                36160, 36096, 3553, depthTex, 0);
                                        GL11.glEnable(2929);
                                        GL11.glDepthMask(false);
                                    } else {
                                        GL30.glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
                                        GL11.glDisable(2929);
                                    }

                                    GL11.glViewport(0, 0, width, height);
                                    GL11.glDisable(2884);
                                    GL11.glDisable(3089);
                                    GL11.glEnable(3042);
                                    GL14.glBlendFuncSeparate(770, 771, 1, 771);
                                    this.ambientParticlesProgram.use();
                                    if (heightmapGlId > 0) {
                                        GL13.glActiveTexture(33984);
                                        GL11.glBindTexture(3553, heightmapGlId);
                                        this.ambientParticlesProgram.setUniform("Sampler0", 0);
                                    }

                                    this.ambientParticlesProgram.setUniformMatrix4f(
                                            "ViewProj", viewProj);
                                    this.ambientParticlesProgram.setUniform(
                                            "CamPos",
                                            (float) camPos.x,
                                            (float) camPos.y,
                                            (float) camPos.z);
                                    this.ambientParticlesProgram.setUniform(
                                            "CamRight",
                                            this.camRight.x,
                                            this.camRight.y,
                                            this.camRight.z);
                                    this.ambientParticlesProgram.setUniform(
                                            "CamUp", this.camUp.x, this.camUp.y, this.camUp.z);
                                    this.ambientParticlesProgram.setUniform(
                                            "Motion", 0.0F, -24.0F, 0.0F);
                                    this.ambientParticlesProgram.setUniform(
                                            "Cell", 42.0F, 30.0F, 42.0F);
                                    this.ambientParticlesProgram.setUniform(
                                            "Tint", 0.698F, 0.768F, 0.839F, opacity);
                                    this.ambientParticlesProgram.setUniform("Time", time);
                                    this.ambientParticlesProgram.setUniform("Size", 0.034F);
                                    this.ambientParticlesProgram.setUniform("Drift", 0.0F);
                                    this.ambientParticlesProgram.setUniform("Flicker", 0.0F);
                                    this.ambientParticlesProgram.setUniform("Stretch", 17.0F);
                                    this.ambientParticlesProgram.setUniform(
                                            "Roof",
                                            this.roofX,
                                            this.roofZ,
                                            this.roofY,
                                            this.heightmapValid && heightmapGlId > 0 ? 1.0F : 0.0F);
                                    this.ambientParticlesProgram.setUniform("RoofSpan", 192.0F);
                                    GL30.glBindVertexArray(this.particlesVao);
                                    GL15.glBindBuffer(34962, this.particlesVbo);
                                    GL15.glBindBuffer(34963, this.particlesIbo);
                                    int posLoc =
                                            GL20.glGetAttribLocation(
                                                    this.ambientParticlesProgram.id(), "Position");
                                    int uvLoc =
                                            GL20.glGetAttribLocation(
                                                    this.ambientParticlesProgram.id(), "UV0");
                                    int colLoc =
                                            GL20.glGetAttribLocation(
                                                    this.ambientParticlesProgram.id(), "Color");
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

                                    GL11.glDrawElements(4, this.particleIndicesCount, 5125, 0L);
                                    if (posLoc != -1) {
                                        GL20.glDisableVertexAttribArray(posLoc);
                                    }

                                    if (uvLoc != -1) {
                                        GL20.glDisableVertexAttribArray(uvLoc);
                                    }

                                    if (colLoc != -1) {
                                        GL20.glDisableVertexAttribArray(colLoc);
                                    }

                                    GL30.glBindVertexArray(0);
                                    GL15.glBindBuffer(34962, 0);
                                    GL15.glBindBuffer(34963, 0);
                                    if (heightmapGlId > 0) {
                                        GL13.glActiveTexture(33984);
                                        GL11.glBindTexture(3553, 0);
                                    }
                                }

                                if (depthTex > 0 && (dropsFactor > 0.01F || splashes > 0.01F)) {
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
                                        GL30.glBindFramebuffer(36160, this.drawFbo);
                                        GL30.glFramebufferTexture2D(
                                                36160, 36064, 3553, colorTex, 0);
                                        GL30.glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
                                        GL11.glViewport(0, 0, width, height);
                                        GL11.glDisable(2929);
                                        GL11.glDisable(2884);
                                        GL11.glDisable(3042);
                                        GL11.glDisable(3089);
                                        this.rainScreenProgram.use();
                                        GL13.glActiveTexture(33984);
                                        GL11.glBindTexture(3553, sceneTex);
                                        this.rainScreenProgram.setUniform("Sampler0", 0);
                                        GL13.glActiveTexture(33985);
                                        GL11.glBindTexture(3553, depthTex);
                                        this.rainScreenProgram.setUniform("Sampler1", 1);
                                        if (heightmapGlId > 0) {
                                            GL13.glActiveTexture(33986);
                                            GL11.glBindTexture(3553, heightmapGlId);
                                            this.rainScreenProgram.setUniform("Sampler2", 2);
                                        }

                                        Matrix4f invViewProj = new Matrix4f(viewProj).invert();
                                        this.rainScreenProgram.setUniformMatrix4f(
                                                "InvViewProj", invViewProj);
                                        this.rainScreenProgram.setUniform(
                                                "CamPos",
                                                (float) camPos.x,
                                                (float) camPos.y,
                                                (float) camPos.z);
                                        this.rainScreenProgram.setUniform(
                                                "Tint", 0.698F, 0.768F, 0.839F);
                                        this.rainScreenProgram.setUniform("Time", time);
                                        this.rainScreenProgram.setUniform("Drops", dropsFactor);
                                        this.rainScreenProgram.setUniform("Splashes", splashes);
                                        this.rainScreenProgram.setUniform(
                                                "Aspect", (float) width / height);
                                        this.rainScreenProgram.setUniform(
                                                "Roof",
                                                this.roofX,
                                                this.roofZ,
                                                this.roofY,
                                                this.heightmapValid && heightmapGlId > 0
                                                        ? 1.0F
                                                        : 0.0F);
                                        this.rainScreenProgram.setUniform("RoofSpan", 192.0F);
                                        this.rainScreenProgram.setUniformMatrix4f(
                                                "ProjMat",
                                                new Matrix4f()
                                                        .setOrtho(
                                                                0.0F, width, height, 0.0F, -1000.0F,
                                                                1000.0F));
                                        this.rainScreenProgram.setUniformMatrix4f(
                                                "ModelViewMat", new Matrix4f().identity());
                                        this.drawQuad(this.rainScreenProgram, width, height);
                                        if (heightmapGlId > 0) {
                                            GL13.glActiveTexture(33986);
                                            GL11.glBindTexture(3553, 0);
                                        }

                                        GL13.glActiveTexture(33985);
                                        GL11.glBindTexture(3553, 0);
                                        GL13.glActiveTexture(33984);
                                        GL11.glBindTexture(3553, 0);
                                    }
                                }
                            } finally {
                                GlState.pop(snapshot);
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
