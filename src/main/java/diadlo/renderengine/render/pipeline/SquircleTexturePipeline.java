package diadlo.renderengine.render.pipeline;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

public class SquircleTexturePipeline {
    private final ShaderProgram shader;
    private final int vao;
    private final int vbo;
    private final int ibo;
    private final int uMatrixLoc;
    private final int uViewportLoc;
    private final int uSizeLoc;
    private final int uRadiusLoc;
    private final int uSmoothnessLoc;
    private final int uCornerSmoothnessLoc;
    private final int uColorModLoc;
    private final int uSamplerLoc;
    private boolean initialized = false;

    public SquircleTexturePipeline() {
        this.shader =
                ShaderProgram.fromResources(
                        "assets/diadlo/shaders/core/squircle_texture/vertex.vsh",
                        "assets/diadlo/shaders/core/squircle_texture/fragment.fsh");
        this.uMatrixLoc = this.shader.getUniformLocation("uMatrix");
        this.uViewportLoc = this.shader.getUniformLocation("uViewport");
        this.uSizeLoc = this.shader.getUniformLocation("Size");
        this.uRadiusLoc = this.shader.getUniformLocation("Radius");
        this.uSmoothnessLoc = this.shader.getUniformLocation("Smoothness");
        this.uCornerSmoothnessLoc = this.shader.getUniformLocation("CornerSmoothness");
        this.uColorModLoc = this.shader.getUniformLocation("ColorModulator");
        this.uSamplerLoc = this.shader.getUniformLocation("Sampler0");
        this.vao = GL30.glGenVertexArrays();
        this.vbo = GL15.glGenBuffers();
        this.ibo = GL15.glGenBuffers();
        GL30.glBindVertexArray(this.vao);
        GL15.glBindBuffer(34962, this.vbo);
        GL15.glBufferData(34962, 176L, 35048);
        GL15.glBindBuffer(34963, this.ibo);
        int[] indices = new int[] {0, 1, 2, 0, 2, 3};
        GL15.glBufferData(34963, indices, 35044);
        this.setupAttributes();
        GL30.glBindVertexArray(0);
        this.initialized = true;
    }

    private void setupAttributes() {
        int stride = 44;
        int posLoc = GL20.glGetAttribLocation(this.shader.id(), "Position");
        if (posLoc != -1) {
            GL20.glEnableVertexAttribArray(posLoc);
            GL20.glVertexAttribPointer(posLoc, 3, 5126, false, stride, 0L);
        }

        int uvLoc = GL20.glGetAttribLocation(this.shader.id(), "UV0");
        if (uvLoc != -1) {
            GL20.glEnableVertexAttribArray(uvLoc);
            GL20.glVertexAttribPointer(uvLoc, 2, 5126, false, stride, 12L);
        }

        int colLoc = GL20.glGetAttribLocation(this.shader.id(), "Color");
        if (colLoc != -1) {
            GL20.glEnableVertexAttribArray(colLoc);
            GL20.glVertexAttribPointer(colLoc, 4, 5126, false, stride, 20L);
        }
    }

    public void draw(
            int texture,
            float x,
            float y,
            float w,
            float h,
            float u0,
            float v0,
            float u1,
            float v1,
            float[] radii,
            int color,
            float smoothness,
            float cornerSmoothness,
            float[] matrix,
            int viewportW,
            int viewportH,
            boolean nearest) {
        GlState.Snapshot state = GlState.push();

        try {
            this.shader.use();
            if (this.uMatrixLoc != -1) {
                GL20.glUniformMatrix3fv(this.uMatrixLoc, false, matrix);
            }

            if (this.uViewportLoc != -1) {
                GL20.glUniform2f(this.uViewportLoc, viewportW, viewportH);
            }

            if (this.uSizeLoc != -1) {
                GL20.glUniform2f(this.uSizeLoc, w, h);
            }

            if (this.uRadiusLoc != -1) {
                GL20.glUniform4f(this.uRadiusLoc, radii[0], radii[1], radii[2], radii[3]);
            }

            if (this.uSmoothnessLoc != -1) {
                GL20.glUniform1f(this.uSmoothnessLoc, smoothness);
            }

            if (this.uCornerSmoothnessLoc != -1) {
                GL20.glUniform1f(this.uCornerSmoothnessLoc, cornerSmoothness);
            }

            if (this.uColorModLoc != -1) {
                GL20.glUniform4f(this.uColorModLoc, 1.0F, 1.0F, 1.0F, 1.0F);
            }

            if (this.uSamplerLoc != -1) {
                GL20.glUniform1i(this.uSamplerLoc, 0);
            }

            float r = (color >> 16 & 0xFF) / 255.0F;
            float g = (color >> 8 & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            float a = (color >> 24 & 0xFF) / 255.0F;
            float padding = 2.0F;
            float[] vertices =
                    new float[] {
                        x - padding,
                        y - padding,
                        0.0F,
                        u0,
                        v0,
                        r,
                        g,
                        b,
                        a,
                        u0,
                        v0,
                        x - padding,
                        y + h + padding,
                        0.0F,
                        u0,
                        v1,
                        r,
                        g,
                        b,
                        a,
                        u0,
                        v1,
                        x + w + padding,
                        y + h + padding,
                        0.0F,
                        u1,
                        v1,
                        r,
                        g,
                        b,
                        a,
                        u1,
                        v1,
                        x + w + padding,
                        y - padding,
                        0.0F,
                        u1,
                        v0,
                        r,
                        g,
                        b,
                        a,
                        u1,
                        v0
                    };
            GL15.glBindBuffer(34962, this.vbo);
            GL15.glBufferSubData(34962, 0L, vertices);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL13.glActiveTexture(33984);
            GL11.glBindTexture(3553, texture);
            if (nearest) {
                GL11.glTexParameteri(3553, 10241, 9728);
                GL11.glTexParameteri(3553, 10240, 9728);
            } else {
                GL11.glTexParameteri(3553, 10241, 9729);
                GL11.glTexParameteri(3553, 10240, 9729);
            }

            GL30.glBindVertexArray(this.vao);
            GL11.glDrawElements(4, 6, 5125, 0L);
            GL30.glBindVertexArray(0);
        } finally {
            GlState.pop(state);
        }
    }

    public void delete() {
        this.shader.delete();
        GL30.glDeleteVertexArrays(this.vao);
        GL15.glDeleteBuffers(this.vbo);
        GL15.glDeleteBuffers(this.ibo);
    }
}
