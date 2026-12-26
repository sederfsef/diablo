package diadlo.renderengine.render.pipeline;

import com.mojang.blaze3d.textures.GpuTextureView;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.GlTexture;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

public class LiquidGlassPipeline {
    private ShaderProgram shader;
    private int vao;
    private int vbo;
    private int ibo;
    private boolean initialized = false;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.shader =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/liquidglass.vsh",
                            "assets/diadlo/shaders/core/liquidglass.fsh");
            this.vao = GL30.glGenVertexArrays();
            this.vbo = GL15.glGenBuffers();
            this.ibo = GL15.glGenBuffers();
            GL30.glBindVertexArray(this.vao);
            GL15.glBindBuffer(34962, this.vbo);
            GL15.glBufferData(34962, 144L, 35048);
            GL15.glBindBuffer(34963, this.ibo);
            int[] indices = new int[] {0, 1, 2, 0, 2, 3};
            GL15.glBufferData(34963, indices, 35044);
            this.setupAttributes();
            GL30.glBindVertexArray(0);
            this.initialized = true;
        }
    }

    private void setupAttributes() {
        int posLoc = GL20.glGetAttribLocation(this.shader.id(), "Position");
        if (posLoc != -1) {
            GL20.glEnableVertexAttribArray(posLoc);
            GL20.glVertexAttribPointer(posLoc, 3, 5126, false, 36, 0L);
        }

        int uvLoc = GL20.glGetAttribLocation(this.shader.id(), "UV0");
        if (uvLoc != -1) {
            GL20.glEnableVertexAttribArray(uvLoc);
            GL20.glVertexAttribPointer(uvLoc, 2, 5126, false, 36, 12L);
        }

        int colLoc = GL20.glGetAttribLocation(this.shader.id(), "Color");
        if (colLoc != -1) {
            GL20.glEnableVertexAttribArray(colLoc);
            GL20.glVertexAttribPointer(colLoc, 4, 5126, false, 36, 20L);
        }
    }

    public void drawLiquidGlass(
            float x,
            float y,
            float w,
            float h,
            float[] radii,
            int color,
            float globalAlpha,
            float fresnelPower,
            int fresnelColor,
            float baseAlpha,
            boolean fresnelInvert,
            float fresnelMix,
            float distortStrength,
            float squirt,
            float[] matrix,
            int viewportW,
            int viewportH,
            int customTex) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null
                && client.getWindow() != null
                && client.getWindow().getWidth() > 0
                && client.getWindow().getHeight() > 0) {
            this.ensureInitialized();
            GlState.Snapshot state = GlState.push();

            try {
                this.shader.use();
                this.setMatrix("uMatrix", matrix);
                this.setUniform("uViewport", viewportW, viewportH);
                this.setUniform("Size", w, h);
                this.setUniform("Radius", radii[0], radii[1], radii[2], radii[3]);
                this.setUniform("Smoothness", 1.0F);
                this.setUniform("CornerSmoothness", 2.0F);
                this.setUniform("GlobalAlpha", globalAlpha);
                this.setUniform("FresnelPower", fresnelPower);
                float fr = (fresnelColor >> 16 & 0xFF) / 255.0F;
                float fg = (fresnelColor >> 8 & 0xFF) / 255.0F;
                float fb = (fresnelColor & 0xFF) / 255.0F;
                float fa = (fresnelColor >> 24 & 0xFF) / 255.0F;
                this.setUniform("FresnelColor", fr, fg, fb);
                this.setUniform("FresnelAlpha", fa);
                this.setUniform("BaseAlpha", baseAlpha);
                GL20.glUniform1i(
                        this.shader.getUniformLocation("FresnelInvert"), fresnelInvert ? 1 : 0);
                this.setUniform("FresnelMix", fresnelMix);
                this.setUniform("DistortStrength", distortStrength);
                GL13.glActiveTexture(33984);
                int texId =
                        customTex != 0
                                ? customTex
                                : extractGlTexId(MinecraftClient.getInstance().getFramebuffer());
                if (texId != 0 && GL11.glIsTexture(texId)) {
                    GL11.glBindTexture(3553, texId);
                    int samplerLoc = this.shader.getUniformLocation("Sampler0");
                    if (samplerLoc != -1) {
                        GL20.glUniform1i(samplerLoc, 0);
                    }

                    float r = (color >> 16 & 0xFF) / 255.0F;
                    float g = (color >> 8 & 0xFF) / 255.0F;
                    float b = (color & 0xFF) / 255.0F;
                    float a = (color >> 24 & 0xFF) / 255.0F;
                    float[] vertices =
                            new float[] {
                                x, y, 0.0F, 0.0F, 0.0F, r, g, b, a, x, y + h, 0.0F, 0.0F, 1.0F, r,
                                g, b, a, x + w, y + h, 0.0F, 1.0F, 1.0F, r, g, b, a, x + w, y, 0.0F,
                                1.0F, 0.0F, r, g, b, a
                            };
                    GL15.glBindBuffer(34962, this.vbo);
                    GL15.glBufferSubData(34962, 0L, vertices);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(770, 771);
                    GL11.glDisable(2884);
                    GL11.glDisable(2929);
                    GL30.glBindVertexArray(this.vao);
                    GL11.glDrawElements(4, 6, 5125, 0L);
                    GL30.glBindVertexArray(0);
                    GL11.glBindTexture(3553, 0);
                    return;
                }

                GlState.pop(state);
            } finally {
                GlState.pop(state);
            }
        }
    }

    private void setMatrix(String name, float[] mat) {
        int loc = this.shader.getUniformLocation(name);
        if (loc != -1) {
            GL20.glUniformMatrix3fv(loc, false, mat);
        }
    }

    private void setUniform(String name, float... values) {
        int loc = this.shader.getUniformLocation(name);
        if (loc != -1) {
            if (values.length == 1) {
                GL20.glUniform1f(loc, values[0]);
            } else if (values.length == 2) {
                GL20.glUniform2f(loc, values[0], values[1]);
            } else if (values.length == 3) {
                GL20.glUniform3f(loc, values[0], values[1], values[2]);
            } else if (values.length == 4) {
                GL20.glUniform4f(loc, values[0], values[1], values[2], values[3]);
            }
        }
    }

    public static int extractGlTexId(Framebuffer framebuffer) {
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

        if (this.ibo != 0) {
            GL15.glDeleteBuffers(this.ibo);
        }

        this.initialized = false;
    }
}
