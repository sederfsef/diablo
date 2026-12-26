package diadlo.renderengine.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL43;

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;
import diadlo.renderengine.render.pipeline.LiquidGlassPipeline;
import diadlo.utils.other.Mathf;

import java.awt.Color;
import java.nio.ByteBuffer;

@Environment(EnvType.CLIENT)
public class BlockShaderRenderer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final String MASK_VSH =
            "#version 150\n"
                + "in vec3 Position;\n"
                + "uniform mat4 uMVP;\n"
                + "void main() {\n"
                + "    gl_Position = uMVP * vec4(Position, 1.0);\n"
                + "}\n";
    private static final String MASK_FSH =
            "#version 150\n"
                + "out vec4 outColor;\n"
                + "void main() {\n"
                + "    outColor = vec4(1.0, 1.0, 1.0, 1.0);\n"
                + "}\n";
    private ShaderProgram universeShader;
    private ShaderProgram auroraShader;
    private ShaderProgram cosmicShader;
    private ShaderProgram maskShader;
    private int sceneTex = 0;
    private int maskTex = 0;
    private int maskFbo = 0;
    private int quadVao = 0;
    private int quadVbo = 0;
    private int boxVao = 0;
    private int boxVbo = 0;
    private int lastWidth = 0;
    private int lastHeight = 0;
    private boolean initialized = false;
    private boolean failed = false;

    public void cleanup() {
        if (this.universeShader != null) {
            this.universeShader.delete();
            this.universeShader = null;
        }

        if (this.auroraShader != null) {
            this.auroraShader.delete();
            this.auroraShader = null;
        }

        if (this.cosmicShader != null) {
            this.cosmicShader.delete();
            this.cosmicShader = null;
        }

        if (this.maskShader != null) {
            this.maskShader.delete();
            this.maskShader = null;
        }

        this.deleteTextures();
        if (this.quadVao != 0) {
            GL30.glDeleteVertexArrays(this.quadVao);
            this.quadVao = 0;
        }

        if (this.quadVbo != 0) {
            GL15.glDeleteBuffers(this.quadVbo);
            this.quadVbo = 0;
        }

        if (this.boxVao != 0) {
            GL30.glDeleteVertexArrays(this.boxVao);
            this.boxVao = 0;
        }

        if (this.boxVbo != 0) {
            GL15.glDeleteBuffers(this.boxVbo);
            this.boxVbo = 0;
        }

        this.initialized = false;
    }

    private void deleteTextures() {
        if (this.maskFbo != 0) {
            GL30.glDeleteFramebuffers(this.maskFbo);
            this.maskFbo = 0;
        }

        if (this.sceneTex != 0) {
            GL11.glDeleteTextures(this.sceneTex);
            this.sceneTex = 0;
        }

        if (this.maskTex != 0) {
            GL11.glDeleteTextures(this.maskTex);
            this.maskTex = 0;
        }

        this.lastWidth = 0;
        this.lastHeight = 0;
    }

    private void ensureInitialized() {
        if (!this.initialized && !this.failed) {
            try {
                this.universeShader =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/burning_hands.vsh",
                                "assets/diadlo/shaders/core/block_shader.fsh");
                this.auroraShader =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/burning_hands.vsh",
                                "assets/diadlo/shaders/core/block_shader_aurora.fsh");
                this.cosmicShader =
                        ShaderProgram.fromResources(
                                "assets/diadlo/shaders/core/burning_hands.vsh",
                                "assets/diadlo/shaders/core/block_shader_cosmic.fsh");
                this.maskShader =
                        new ShaderProgram(
                                "#version 150\n"
                                    + "in vec3 Position;\n"
                                    + "uniform mat4 uMVP;\n"
                                    + "void main() {\n"
                                    + "    gl_Position = uMVP * vec4(Position, 1.0);\n"
                                    + "}\n",
                                "#version 150\n"
                                    + "out vec4 outColor;\n"
                                    + "void main() {\n"
                                    + "    outColor = vec4(1.0, 1.0, 1.0, 1.0);\n"
                                    + "}\n");
                float[] quadVertices =
                        new float[] {
                            -1.0F, -1.0F, 0.0F, 1.0F, -1.0F, 0.0F, -1.0F, 1.0F, 0.0F, 1.0F, 1.0F,
                            0.0F
                        };
                this.quadVao = GL30.glGenVertexArrays();
                this.quadVbo = GL15.glGenBuffers();
                GL30.glBindVertexArray(this.quadVao);
                GL15.glBindBuffer(34962, this.quadVbo);
                GL15.glBufferData(34962, quadVertices, 35044);
                GL20.glEnableVertexAttribArray(0);
                GL20.glVertexAttribPointer(0, 3, 5126, false, 0, 0L);
                GL30.glBindVertexArray(0);
                this.boxVao = GL30.glGenVertexArrays();
                this.boxVbo = GL15.glGenBuffers();
                GL30.glBindVertexArray(this.boxVao);
                GL15.glBindBuffer(34962, this.boxVbo);
                GL15.glBufferData(34962, 432L, 35048);
                int maskPosLoc = this.maskShader.getUniformLocation("Position");
                int attrLoc = maskPosLoc != -1 ? maskPosLoc : 0;
                GL20.glEnableVertexAttribArray(attrLoc);
                GL20.glVertexAttribPointer(attrLoc, 3, 5126, false, 0, 0L);
                GL30.glBindVertexArray(0);
                GL15.glBindBuffer(34962, 0);
                this.initialized = true;
            } catch (Throwable var4) {
                System.err.println(
                        "[BlockShaderRenderer] Failed to initialize shaders: " + var4.getMessage());
                var4.printStackTrace();
                this.failed = true;
            }
        }
    }

    private void ensureTextures(int width, int height) {
        if (width != this.lastWidth
                || height != this.lastHeight
                || this.sceneTex == 0
                || this.maskTex == 0
                || this.maskFbo == 0) {
            this.deleteTextures();
            this.sceneTex = this.createTexture(width, height);
            this.maskTex = this.createTexture(width, height);
            this.maskFbo = GL30.glGenFramebuffers();
            GL30.glBindFramebuffer(36160, this.maskFbo);
            GL30.glFramebufferTexture2D(36160, 36064, 3553, this.maskTex, 0);
            GL30.glBindFramebuffer(36160, 0);
            this.lastWidth = width;
            this.lastHeight = height;
        }
    }

    private int createTexture(int width, int height) {
        int tex = GL11.glGenTextures();
        GL11.glBindTexture(3553, tex);
        GL11.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, (ByteBuffer) null);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10242, 33071);
        GL11.glTexParameteri(3553, 10243, 33071);
        GL11.glBindTexture(3553, 0);
        return tex;
    }

    public void render(
            Box box,
            Color color,
            float time,
            float intensity,
            BlockShaderRenderer.ShaderType type) {
        if (box != null && mc.getWindow() != null && mc.getFramebuffer() != null) {
            this.ensureInitialized();
            if (this.initialized) {
                int width = mc.getWindow().getFramebufferWidth();
                int height = mc.getWindow().getFramebufferHeight();
                if (width > 0 && height > 0) {
                    this.ensureTextures(width, height);
                    int prevFbo = GL11.glGetInteger(36006);
                    GlState.Snapshot state = GlState.push();

                    try {
                        int mainTex = LiquidGlassPipeline.extractGlTexId(mc.getFramebuffer());
                        boolean copied = false;
                        if (mainTex != 0) {
                            try {
                                GL43.glCopyImageSubData(
                                        mainTex,
                                        3553,
                                        0,
                                        0,
                                        0,
                                        0,
                                        this.sceneTex,
                                        3553,
                                        0,
                                        0,
                                        0,
                                        0,
                                        width,
                                        height,
                                        1);
                                copied = true;
                            } catch (Throwable var28) {
                            }
                        }

                        if (!copied) {
                            GL11.glBindTexture(3553, this.sceneTex);
                            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, width, height);
                            GL11.glBindTexture(3553, 0);
                        }

                        GL30.glBindFramebuffer(36160, this.maskFbo);
                        GL11.glViewport(0, 0, width, height);
                        GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                        GL11.glClear(16384);
                        GL11.glDisable(2929);
                        GL11.glDepthMask(false);
                        GL11.glDisable(3042);
                        GL11.glDisable(2884);
                        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                        float x0 = (float) (box.minX - cameraPos.x);
                        float y0 = (float) (box.minY - cameraPos.y);
                        float z0 = (float) (box.minZ - cameraPos.z);
                        float x1 = (float) (box.maxX - cameraPos.x);
                        float y1 = (float) (box.maxY - cameraPos.y);
                        float z1 = (float) (box.maxZ - cameraPos.z);
                        float[] boxVerts =
                                new float[] {
                                    x0, y1, z0, x0, y1, z1, x1, y1, z1, x0, y1, z0, x1, y1, z1, x1,
                                    y1, z0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z0, x1, y0,
                                    z1, x0, y0, z1, x0, y0, z0, x0, y1, z0, x1, y1, z0, x0, y0, z0,
                                    x1, y1, z0, x1, y0, z0, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0,
                                    y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z0, x0, y0, z1, x0, y1,
                                    z1, x0, y0, z0, x0, y1, z1, x0, y1, z0, x1, y0, z0, x1, y1, z0,
                                    x1, y1, z1, x1, y0, z0, x1, y1, z1, x1, y0, z1
                                };
                        Matrix4f mvp =
                                new Matrix4f(Mathf.lastProjMat).mul(Mathf.lastWorldSpaceMatrix);
                        this.maskShader.use();
                        this.maskShader.setUniformMatrix4f("uMVP", mvp);
                        GL15.glBindBuffer(34962, this.boxVbo);
                        GL15.glBufferSubData(34962, 0L, boxVerts);
                        GL30.glBindVertexArray(this.boxVao);
                        GL11.glDrawArrays(4, 0, 36);
                        GL30.glBindVertexArray(0);
                        GL15.glBindBuffer(34962, 0);
                        GL20.glUseProgram(0);
                        GL30.glBindFramebuffer(36160, prevFbo);
                        GL11.glViewport(0, 0, width, height);
                        GL11.glDisable(2929);
                        GL11.glDepthMask(false);
                        GL11.glDisable(3042);
                        GL11.glColorMask(true, true, true, true);
                        ShaderProgram activeProgram = this.getProgram(type);
                        activeProgram.use();
                        GL13.glActiveTexture(33984);
                        GL11.glBindTexture(3553, this.sceneTex);
                        int sceneLoc = activeProgram.getUniformLocation("SceneTexture");
                        if (sceneLoc != -1) {
                            GL20.glUniform1i(sceneLoc, 0);
                        }

                        GL13.glActiveTexture(33985);
                        GL11.glBindTexture(3553, this.maskTex);
                        int maskLoc = activeProgram.getUniformLocation("MaskTexture");
                        if (maskLoc != -1) {
                            GL20.glUniform1i(maskLoc, 1);
                        }

                        activeProgram.setUniform("InSize", width, height);
                        activeProgram.setUniform("Time", time);
                        activeProgram.setUniform("Intensity", Math.max(0.0F, intensity));
                        activeProgram.setUniform(
                                "TintColor",
                                color.getRed() / 255.0F,
                                color.getGreen() / 255.0F,
                                color.getBlue() / 255.0F);
                        float[] center = getBlockCenter(box);
                        activeProgram.setUniform("BlockCenter", center[0], center[1]);
                        GL30.glBindVertexArray(this.quadVao);
                        GL11.glDrawArrays(5, 0, 4);
                        GL30.glBindVertexArray(0);
                        GL13.glActiveTexture(33985);
                        GL11.glBindTexture(3553, 0);
                        GL13.glActiveTexture(33984);
                        GL11.glBindTexture(3553, 0);
                        GL20.glUseProgram(0);
                    } finally {
                        GL30.glBindFramebuffer(36160, prevFbo);
                        GlState.pop(state);
                    }
                }
            }
        }
    }

    private ShaderProgram getProgram(BlockShaderRenderer.ShaderType type) {
        if (type == null) {
            return this.universeShader;
        } else {
            return switch (type) {
                case UNIVERSE -> this.universeShader;
                case AURORA -> this.auroraShader;
                case COSMIC -> this.cosmicShader;
            };
        }
    }

    private static float[] getBlockCenter(Box box) {
        Vec3d center = box.getCenter();
        Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
        Vector4f v =
                new Vector4f(
                        (float) (center.x - cameraPos.x),
                        (float) (center.y - cameraPos.y),
                        (float) (center.z - cameraPos.z),
                        1.0F);
        Matrix4f view = new Matrix4f(Mathf.lastWorldSpaceMatrix);
        Matrix4f proj = new Matrix4f(Mathf.lastProjMat);
        view.transform(v);
        proj.transform(v);
        if (Math.abs(v.w) < 1.0E-4F) {
            return new float[] {0.5F, 0.5F};
        } else {
            float ndcX = v.x / v.w;
            float ndcY = v.y / v.w;
            return new float[] {(ndcX + 1.0F) * 0.5F, (ndcY + 1.0F) * 0.5F};
        }
    }

    public static enum ShaderType {
        UNIVERSE("Universe"),
        AURORA("Aurora"),
        COSMIC("Cosmic");

        private final String name;

        private ShaderType(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public static BlockShaderRenderer.ShaderType fromString(String name) {
            for (BlockShaderRenderer.ShaderType type : values()) {
                if (type.name.equalsIgnoreCase(name)) {
                    return type;
                }
            }

            return UNIVERSE;
        }
    }
}
