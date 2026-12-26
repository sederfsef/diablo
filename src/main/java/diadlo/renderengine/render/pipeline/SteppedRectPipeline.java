package diadlo.renderengine.render.pipeline;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.providers.ShaderProgram;

public class SteppedRectPipeline {
    private ShaderProgram shader;
    private int vao;
    private boolean initialized = false;
    private int locViewport;
    private int locBounds;
    private int locParams;
    private int locContent;
    private int locColor;
    private int locRows;

    private void ensureInitialized() {
        if (!this.initialized) {
            this.shader =
                    ShaderProgram.fromResources(
                            "assets/diadlo/shaders/core/stepped_rect.vsh",
                            "assets/diadlo/shaders/core/stepped_rect.fsh");
            this.locViewport = this.shader.getUniformLocation("uViewport");
            this.locBounds = this.shader.getUniformLocation("uBounds");
            this.locParams = this.shader.getUniformLocation("uParams");
            this.locContent = this.shader.getUniformLocation("uContent");
            this.locColor = this.shader.getUniformLocation("uColor");
            this.locRows = this.shader.getUniformLocation("uRows");
            this.vao = GL30.glGenVertexArrays();
            this.initialized = true;
        }
    }

    public void draw(
            float contentX,
            float contentY,
            float maxWidth,
            float[] widths,
            float[] heights,
            int rowCount,
            float rounding,
            int color,
            int viewW,
            int viewH) {
        if (rowCount > 0 && viewW > 0 && viewH > 0) {
            rowCount = Math.min(rowCount, 16);
            this.ensureInitialized();
            if (this.shader != null) {
                float totalH = 0.0F;

                for (int i = 0; i < rowCount; i++) {
                    totalH += heights[i];
                }

                float pad = rounding * 2.0F + 4.0F;
                float a = (color >> 24 & 0xFF) / 255.0F;
                float r = (color >> 16 & 0xFF) / 255.0F;
                float g = (color >> 8 & 0xFF) / 255.0F;
                float b = (color & 0xFF) / 255.0F;
                GlState.Snapshot state = GlState.push();

                try {
                    GL11.glEnable(3042);
                    GL14.glBlendFuncSeparate(1, 771, 1, 771);
                    GL11.glDisable(2929);
                    GL11.glDisable(2884);
                    this.shader.use();
                    GL20.glUniform2f(this.locViewport, viewW, viewH);
                    GL20.glUniform4f(
                            this.locBounds,
                            contentX - pad,
                            contentY - pad,
                            maxWidth + pad * 2.0F,
                            totalH + pad * 2.0F);
                    GL20.glUniform4f(this.locParams, rowCount, rounding, contentX, contentY);
                    GL20.glUniform4f(this.locContent, maxWidth, totalH, 0.0F, 0.0F);
                    GL20.glUniform4f(this.locColor, r * a, g * a, b * a, a);
                    float[] rowData = new float[64];

                    for (int i = 0; i < rowCount; i++) {
                        rowData[i * 4] = widths[i];
                        rowData[i * 4 + 1] = heights[i];
                    }

                    GL20.glUniform4fv(this.locRows, rowData);
                    GL30.glBindVertexArray(this.vao);
                    GL11.glDrawArrays(4, 0, 3);
                    GL30.glBindVertexArray(0);
                } finally {
                    GlState.pop(state);
                }
            }
        }
    }

    public void close() {
        if (this.shader != null) {
            this.shader.delete();
            this.shader = null;
        }

        if (this.vao != 0) {
            GL30.glDeleteVertexArrays(this.vao);
            this.vao = 0;
        }

        this.initialized = false;
    }
}
