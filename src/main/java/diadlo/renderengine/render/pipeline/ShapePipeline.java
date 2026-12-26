package diadlo.renderengine.render.pipeline;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.module.impl.misc.Optimization;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

public class ShapePipeline {
    // These draws touch only the program, VAO, array buffer and blending.
    // The element buffer belongs to the VAO. Scissor remains active as inherited.
    private record ShapeState(GlState.Snapshot full, int program, int vao, int buffer,
                              boolean blend, int src, int dst, int srcAlpha, int dstAlpha) {
        static ShapeState capture() {
            if (!Optimization.active()) {
                return new ShapeState(GlState.push(), 0, 0, 0, false, 0, 0, 0, 0);
            }
            return new ShapeState(null, GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM),
                    GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING),
                    GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING),
                    GL11.glIsEnabled(GL11.GL_BLEND),
                    GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),
                    GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),
                    GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),
                    GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA));
        }

        void restore() {
            if (full != null) {
                GlState.pop(full);
                return;
            }
            GL20.glUseProgram(program);
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, buffer);
            GL14.glBlendFuncSeparate(src, dst, srcAlpha, dstAlpha);
            if (!blend) GL11.glDisable(GL11.GL_BLEND);
        }
    }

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
    private final int uOutlineWidthLoc;
    private final int uShadowBlurLoc;
    private final int uShadowSpreadLoc;
    private boolean initialized = false;

    public ShapePipeline(String shaderName) {
        this.shader =
                ShaderProgram.fromResources(
                        "assets/diadlo/shaders/core/" + shaderName + "/vertex.vsh",
                        "assets/diadlo/shaders/core/" + shaderName + "/fragment.fsh");
        this.uMatrixLoc = this.shader.getUniformLocation("uMatrix");
        this.uViewportLoc = this.shader.getUniformLocation("uViewport");
        this.uSizeLoc = this.shader.getUniformLocation("Size");
        this.uRadiusLoc = this.shader.getUniformLocation("Radius");
        this.uSmoothnessLoc = this.shader.getUniformLocation("Smoothness");
        this.uCornerSmoothnessLoc = this.shader.getUniformLocation("CornerSmoothness");
        this.uColorModLoc = this.shader.getUniformLocation("ColorModulator");
        this.uOutlineWidthLoc = this.shader.getUniformLocation("OutlineWidth");
        this.uShadowBlurLoc = this.shader.getUniformLocation("ShadowBlur");
        this.uShadowSpreadLoc = this.shader.getUniformLocation("ShadowSpread");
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

    private void setupAttributes() {
        int stride = 36;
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
            float x,
            float y,
            float w,
            float h,
            float[] radii,
            int color,
            float smoothness,
            float cornerSmoothness,
            float[] matrix,
            int viewportW,
            int viewportH) {
        ShapeState state = ShapeState.capture();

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

            if (this.uOutlineWidthLoc != -1) {
                GL20.glUniform1f(this.uOutlineWidthLoc, 0.0F);
            }

            if (this.uShadowBlurLoc != -1) {
                GL20.glUniform1f(this.uShadowBlurLoc, 0.0F);
            }

            if (this.uShadowSpreadLoc != -1) {
                GL20.glUniform1f(this.uShadowSpreadLoc, 0.0F);
            }

            float r = (color >> 16 & 0xFF) / 255.0F;
            float g = (color >> 8 & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            float a = (color >> 24 & 0xFF) / 255.0F;
            float padding = 2.0F;
            float uMin = -padding / w;
            float vMin = -padding / h;
            float uMax = 1.0F + padding / w;
            float vMax = 1.0F + padding / h;
            float[] vertices =
                    new float[] {
                        x - padding,
                        y - padding,
                        0.0F,
                        uMin,
                        vMin,
                        r,
                        g,
                        b,
                        a,
                        x - padding,
                        y + h + padding,
                        0.0F,
                        uMin,
                        vMax,
                        r,
                        g,
                        b,
                        a,
                        x + w + padding,
                        y + h + padding,
                        0.0F,
                        uMax,
                        vMax,
                        r,
                        g,
                        b,
                        a,
                        x + w + padding,
                        y - padding,
                        0.0F,
                        uMax,
                        vMin,
                        r,
                        g,
                        b,
                        a
                    };
            GL15.glBindBuffer(34962, this.vbo);
            GL15.glBufferSubData(34962, 0L, vertices);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL30.glBindVertexArray(this.vao);
            GL11.glDrawElements(4, 6, 5125, 0L);
            GL30.glBindVertexArray(0);
        } finally {
            state.restore();
        }
    }

    public void drawOutline(
            float x,
            float y,
            float w,
            float h,
            float[] radii,
            int color,
            float smoothness,
            float cornerSmoothness,
            float outlineWidth,
            float[] matrix,
            int viewportW,
            int viewportH) {
        ShapeState state = ShapeState.capture();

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

            if (this.uOutlineWidthLoc != -1) {
                GL20.glUniform1f(this.uOutlineWidthLoc, outlineWidth);
            }

            if (this.uShadowBlurLoc != -1) {
                GL20.glUniform1f(this.uShadowBlurLoc, 0.0F);
            }

            if (this.uShadowSpreadLoc != -1) {
                GL20.glUniform1f(this.uShadowSpreadLoc, 0.0F);
            }

            float r = (color >> 16 & 0xFF) / 255.0F;
            float g = (color >> 8 & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            float a = (color >> 24 & 0xFF) / 255.0F;
            float padding = Math.max(2.0F, outlineWidth);
            float uMin = -padding / w;
            float vMin = -padding / h;
            float uMax = 1.0F + padding / w;
            float vMax = 1.0F + padding / h;
            float[] vertices =
                    new float[] {
                        x - padding,
                        y - padding,
                        0.0F,
                        uMin,
                        vMin,
                        r,
                        g,
                        b,
                        a,
                        x - padding,
                        y + h + padding,
                        0.0F,
                        uMin,
                        vMax,
                        r,
                        g,
                        b,
                        a,
                        x + w + padding,
                        y + h + padding,
                        0.0F,
                        uMax,
                        vMax,
                        r,
                        g,
                        b,
                        a,
                        x + w + padding,
                        y - padding,
                        0.0F,
                        uMax,
                        vMin,
                        r,
                        g,
                        b,
                        a
                    };
            GL15.glBindBuffer(34962, this.vbo);
            GL15.glBufferSubData(34962, 0L, vertices);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL30.glBindVertexArray(this.vao);
            GL11.glDrawElements(4, 6, 5125, 0L);
            GL30.glBindVertexArray(0);
        } finally {
            state.restore();
        }
    }

    public void drawShadow(
            float x,
            float y,
            float w,
            float h,
            float[] radii,
            int color,
            float smoothness,
            float cornerSmoothness,
            float shadowBlur,
            float shadowSpread,
            float[] matrix,
            int viewportW,
            int viewportH) {
        ShapeState state = ShapeState.capture();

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

            if (this.uOutlineWidthLoc != -1) {
                GL20.glUniform1f(this.uOutlineWidthLoc, 0.0F);
            }

            if (this.uShadowBlurLoc != -1) {
                GL20.glUniform1f(this.uShadowBlurLoc, shadowBlur);
            }

            if (this.uShadowSpreadLoc != -1) {
                GL20.glUniform1f(this.uShadowSpreadLoc, shadowSpread);
            }

            float r = (color >> 16 & 0xFF) / 255.0F;
            float g = (color >> 8 & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            float a = (color >> 24 & 0xFF) / 255.0F;
            float padding = Math.max(2.0F, shadowBlur + shadowSpread);
            float uMin = -padding / w;
            float vMin = -padding / h;
            float uMax = 1.0F + padding / w;
            float vMax = 1.0F + padding / h;
            float[] vertices =
                    new float[] {
                        x - padding,
                        y - padding,
                        0.0F,
                        uMin,
                        vMin,
                        r,
                        g,
                        b,
                        a,
                        x - padding,
                        y + h + padding,
                        0.0F,
                        uMin,
                        vMax,
                        r,
                        g,
                        b,
                        a,
                        x + w + padding,
                        y + h + padding,
                        0.0F,
                        uMax,
                        vMax,
                        r,
                        g,
                        b,
                        a,
                        x + w + padding,
                        y - padding,
                        0.0F,
                        uMax,
                        vMin,
                        r,
                        g,
                        b,
                        a
                    };
            GL15.glBindBuffer(34962, this.vbo);
            GL15.glBufferSubData(34962, 0L, vertices);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL30.glBindVertexArray(this.vao);
            GL11.glDrawElements(4, 6, 5125, 0L);
            GL30.glBindVertexArray(0);
        } finally {
            state.restore();
        }
    }

    public void drawGradient(
            float x,
            float y,
            float w,
            float h,
            float[] radii,
            int cTL,
            int cTR,
            int cBR,
            int cBL,
            float smoothness,
            float cornerSmoothness,
            float[] matrix,
            int viewportW,
            int viewportH) {
        float rTL = (cTL >> 16 & 0xFF) / 255.0F;
        float gTL = (cTL >> 8 & 0xFF) / 255.0F;
        float bTL = (cTL & 0xFF) / 255.0F;
        float aTL = (cTL >> 24 & 0xFF) / 255.0F;
        float rTR = (cTR >> 16 & 0xFF) / 255.0F;
        float gTR = (cTR >> 8 & 0xFF) / 255.0F;
        float bTR = (cTR & 0xFF) / 255.0F;
        float aTR = (cTR >> 24 & 0xFF) / 255.0F;
        float rBR = (cBR >> 16 & 0xFF) / 255.0F;
        float gBR = (cBR >> 8 & 0xFF) / 255.0F;
        float bBR = (cBR & 0xFF) / 255.0F;
        float aBR = (cBR >> 24 & 0xFF) / 255.0F;
        float rBL = (cBL >> 16 & 0xFF) / 255.0F;
        float gBL = (cBL >> 8 & 0xFF) / 255.0F;
        float bBL = (cBL & 0xFF) / 255.0F;
        float aBL = (cBL >> 24 & 0xFF) / 255.0F;
        ShapeState state = ShapeState.capture();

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

            if (this.uOutlineWidthLoc != -1) {
                GL20.glUniform1f(this.uOutlineWidthLoc, 0.0F);
            }

            if (this.uShadowBlurLoc != -1) {
                GL20.glUniform1f(this.uShadowBlurLoc, 0.0F);
            }

            if (this.uShadowSpreadLoc != -1) {
                GL20.glUniform1f(this.uShadowSpreadLoc, 0.0F);
            }

            float padding = 2.0F;
            float uMin = -padding / w;
            float vMin = -padding / h;
            float uMax = 1.0F + padding / w;
            float vMax = 1.0F + padding / h;
            float[] vertices =
                    new float[] {
                        x - padding,
                        y - padding,
                        0.0F,
                        uMin,
                        vMin,
                        rTL,
                        gTL,
                        bTL,
                        aTL,
                        x - padding,
                        y + h + padding,
                        0.0F,
                        uMin,
                        vMax,
                        rBL,
                        gBL,
                        bBL,
                        aBL,
                        x + w + padding,
                        y + h + padding,
                        0.0F,
                        uMax,
                        vMax,
                        rBR,
                        gBR,
                        bBR,
                        aBR,
                        x + w + padding,
                        y - padding,
                        0.0F,
                        uMax,
                        vMin,
                        rTR,
                        gTR,
                        bTR,
                        aTR
                    };
            GL15.glBindBuffer(34962, this.vbo);
            GL15.glBufferSubData(34962, 0L, vertices);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL30.glBindVertexArray(this.vao);
            GL11.glDrawElements(4, 6, 5125, 0L);
            GL30.glBindVertexArray(0);
        } finally {
            state.restore();
        }
    }

    public void drawGradientOutline(
            float x,
            float y,
            float w,
            float h,
            float[] radii,
            int cTL,
            int cTR,
            int cBR,
            int cBL,
            float smoothness,
            float cornerSmoothness,
            float outlineWidth,
            float[] matrix,
            int viewportW,
            int viewportH) {
        float rTL = (cTL >> 16 & 0xFF) / 255.0F;
        float gTL = (cTL >> 8 & 0xFF) / 255.0F;
        float bTL = (cTL & 0xFF) / 255.0F;
        float aTL = (cTL >> 24 & 0xFF) / 255.0F;
        float rTR = (cTR >> 16 & 0xFF) / 255.0F;
        float gTR = (cTR >> 8 & 0xFF) / 255.0F;
        float bTR = (cTR & 0xFF) / 255.0F;
        float aTR = (cTR >> 24 & 0xFF) / 255.0F;
        float rBR = (cBR >> 16 & 0xFF) / 255.0F;
        float gBR = (cBR >> 8 & 0xFF) / 255.0F;
        float bBR = (cBR & 0xFF) / 255.0F;
        float aBR = (cBR >> 24 & 0xFF) / 255.0F;
        float rBL = (cBL >> 16 & 0xFF) / 255.0F;
        float gBL = (cBL >> 8 & 0xFF) / 255.0F;
        float bBL = (cBL & 0xFF) / 255.0F;
        float aBL = (cBL >> 24 & 0xFF) / 255.0F;
        ShapeState state = ShapeState.capture();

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

            if (this.uOutlineWidthLoc != -1) {
                GL20.glUniform1f(this.uOutlineWidthLoc, outlineWidth);
            }

            if (this.uShadowBlurLoc != -1) {
                GL20.glUniform1f(this.uShadowBlurLoc, 0.0F);
            }

            if (this.uShadowSpreadLoc != -1) {
                GL20.glUniform1f(this.uShadowSpreadLoc, 0.0F);
            }

            float padding = Math.max(2.0F, outlineWidth);
            float uMin = -padding / w;
            float vMin = -padding / h;
            float uMax = 1.0F + padding / w;
            float vMax = 1.0F + padding / h;
            float[] vertices =
                    new float[] {
                        x - padding,
                        y - padding,
                        0.0F,
                        uMin,
                        vMin,
                        rTL,
                        gTL,
                        bTL,
                        aTL,
                        x - padding,
                        y + h + padding,
                        0.0F,
                        uMin,
                        vMax,
                        rBL,
                        gBL,
                        bBL,
                        aBL,
                        x + w + padding,
                        y + h + padding,
                        0.0F,
                        uMax,
                        vMax,
                        rBR,
                        gBR,
                        bBR,
                        aBR,
                        x + w + padding,
                        y - padding,
                        0.0F,
                        uMax,
                        vMin,
                        rTR,
                        gTR,
                        bTR,
                        aTR
                    };
            GL15.glBindBuffer(34962, this.vbo);
            GL15.glBufferSubData(34962, 0L, vertices);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL30.glBindVertexArray(this.vao);
            GL11.glDrawElements(4, 6, 5125, 0L);
            GL30.glBindVertexArray(0);
        } finally {
            state.restore();
        }
    }

    public void delete() {
        this.shader.delete();
        GL30.glDeleteVertexArrays(this.vao);
        GL15.glDeleteBuffers(this.vbo);
        GL15.glDeleteBuffers(this.ibo);
    }
}
