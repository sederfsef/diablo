package diadlo.engine.render;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.Text;

import org.joml.Matrix4f;

import diadlo.Diadlo;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.math.ScaleHelper;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;

import java.util.ArrayList;
import java.util.List;

public class Font {
    private final String name;
    private final FontObject fo;

    public Font(String name) {
        this.name = name;
        if ("icons".equalsIgnoreCase(name)) {
            this.fo = FontRegistry.DELTA_ICONS;
        } else if ("sf_regular".equalsIgnoreCase(name)) {
            this.fo = FontRegistry.DELTA_SF_REGULAR;
        } else if ("sf_medium".equalsIgnoreCase(name)) {
            this.fo = FontRegistry.DELTA_SF_MEDIUM;
        } else if ("onest_regular".equalsIgnoreCase(name)) {
            this.fo = FontRegistry.DELTA_ONEST_REGULAR;
        } else if ("gt_regular".equalsIgnoreCase(name)) {
            this.fo = FontRegistry.DELTA_GT_REGULAR;
        } else if ("mon".equalsIgnoreCase(name)) {
            this.fo = FontRegistry.MON;
        } else {
            this.fo = FontRegistry.DELTA_SF_REGULAR;
        }
    }

    public String b() {
        return this.name;
    }

    public static FontBuilder a() {
        return new FontBuilder();
    }

    public float a(float size) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        return r != null && this.fo != null
                ? r.measureTextHeight(this.fo, "H", size * scale * 2.0F) / scale
                : size;
    }

    public float a(String text, float size) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        return r != null && this.fo != null && text != null
                ? r.measureText(this.fo, text, size * scale * 2.0F).width / scale
                : 0.0F;
    }

    public float b(String text, float size) {
        return this.a(text, size);
    }

    public float a(String text, float size, float centerY) {
        return this.a(text, size);
    }

    public float b(String text, float size, float thickness) {
        return this.a(text, size);
    }

    public float a(Text text, float size) {
        return text == null ? 0.0F : this.a(text.getString(), size);
    }

    public float a(Text text, float size, float thickness) {
        return this.a(text, size);
    }

    public void a(Object matrixStack, String text, float x, float y, float size, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && this.fo != null && text != null) {
            float yy = y + 0.98F * size;
            r.text(this.fo, text, x * scale, yy * scale, size * scale * 2.0F, color);
        }
    }

    public void a(
            Object matrixStack,
            String text,
            float x,
            float y,
            float size,
            int color,
            float thickness) {
        this.a(matrixStack, text, x, y, size, color);
    }

    public void a(
            Object matrixStack,
            String text,
            float x,
            float y,
            float size,
            int color,
            float speed,
            float offset) {
        this.a(matrixStack, text, x, y, size, color);
    }

    public void b(Object matrixStack, String text, float x, float y, float size, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && this.fo != null && text != null) {
            int alpha = color >> 24 & 0xFF;
            int shadowColor = ColorUtil.a(0, 0, 0, (int) (alpha * 0.6F));
            float yy = y + 0.98F * size;
            r.text(
                    this.fo,
                    text,
                    (x + 0.5F) * scale,
                    (yy + 0.5F) * scale,
                    size * scale * 2.0F,
                    shadowColor);
            r.text(this.fo, text, x * scale, yy * scale, size * scale * 2.0F, color);
        }
    }

    public void b(
            Object matrixStack,
            String text,
            float x,
            float y,
            float size,
            int color,
            float thickness) {
        this.b(matrixStack, text, x, y, size, color);
    }

    public void b(
            Object matrixStack,
            String text,
            float x,
            float y,
            float size,
            int color,
            float speed,
            float offset) {
        this.b(matrixStack, text, x, y, size, color);
    }

    public void c(
            Object matrixStack,
            String text,
            float x,
            float y,
            float size,
            int color,
            float visibleWidth) {
        this.a(matrixStack, text, x, y, size, color);
    }

    public void c(
            Object matrixStack,
            String text,
            float x,
            float y,
            float size,
            int color,
            float thickness,
            float visibleWidth) {
        this.a(matrixStack, text, x, y, size, color);
    }

    public void a(Object matrixStack, Text text, float x, float y, float size) {
        if (text != null) {
            this.a(matrixStack, text.getString(), x, y, size, -1);
        }
    }

    public void a(Object matrixStack, Text text, float x, float y, float size, double alpha) {
        if (text != null) {
            int color = ColorUtil.a(255, 255, 255, (int) (alpha * 255.0));
            this.a(matrixStack, text.getString(), x, y, size, color);
        }
    }

    public void a(
            Object matrixStack,
            Text text,
            float x,
            float y,
            float size,
            float thickness,
            float alpha) {
        if (text != null) {
            int color = ColorUtil.a(255, 255, 255, (int) (alpha * 255.0F));
            this.a(matrixStack, text.getString(), x, y, size, color);
        }
    }

    public void a(
            Object matrixStack,
            Text text,
            float x,
            float y,
            float size,
            float alpha,
            float thickness,
            float smoothness,
            float spacing,
            int outlineColor,
            float outlineThickness) {
        if (text != null) {
            int color = ColorUtil.a(255, 255, 255, (int) (alpha * 255.0F));
            this.a(matrixStack, text.getString(), x, y, size, color);
        }
    }

    public void a(
            Object matrixStack,
            String text,
            float x,
            float y,
            float size,
            float thickness,
            int color,
            int colorSecond,
            float offset,
            float smoothness,
            float spacing,
            int outlineColor,
            float outlineThickness) {
        this.a(matrixStack, text, x, y, size, color);
    }

    public boolean a(
            Matrix4f matrix,
            VertexConsumer consumer,
            String text,
            float size,
            float thickness,
            float spacing,
            float x,
            float y,
            float z,
            int color,
            int colorSecond,
            float offset) {
        return false;
    }

    public boolean a(
            Matrix4f matrix,
            VertexConsumer consumer,
            List<?> coloredGlyphs,
            float size,
            float alpha,
            float thickness,
            float spacing,
            float x,
            float y,
            float z) {
        return false;
    }

    public List<?> a(Text text) {
        return new ArrayList();
    }

    public float a(
            Object matrixStack,
            String text,
            float x,
            float y,
            float size,
            int color,
            float maxWidth,
            boolean isHovered,
            float offset,
            float delta) {
        this.a(matrixStack, text, x, y, size, color);
        return this.a(text, size);
    }
}
