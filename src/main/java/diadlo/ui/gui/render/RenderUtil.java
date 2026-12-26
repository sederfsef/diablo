package diadlo.ui.gui.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import diadlo.Diadlo;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.BorderRadius;

public class RenderUtil {
    private static Renderer2D currentRenderer;

    public static void setRenderer(Renderer2D renderer) {
        currentRenderer = renderer;
    }

    public static Renderer2D get() {
        return currentRenderer != null ? currentRenderer : Diadlo.getRenderer2D();
    }

    public static boolean isCircle(float width, float height, float radius) {
        if (Math.abs(width - height) > 0.5F) {
            return false;
        } else {
            float half = width * 0.5F;
            return half - radius <= 1.15F;
        }
    }

    public static void drawRoundedRectangle(
            float x, float y, float width, float height, float radius, int color) {
        Renderer2D r = get();
        if (r != null) {
            if (isCircle(width, height, radius)) {
                float rad = width / 2.0F;
                r.circle(x + rad, y + rad, rad, 0.0F, 1.0F, color);
            } else {
                r.rect(x, y, width, height, radius, color);
            }
        }
    }

    public static void drawOutlineRectangle(
            float x, float y, float width, float height, float radius, int color, float alpha) {
        float thickness = width >= 90.0F && height >= 50.0F ? 0.35F : 0.25F;
        drawOutlineRectangle(x, y, width, height, radius, thickness, color, alpha);
    }

    public static void drawOutlineRectangle(
            float x,
            float y,
            float width,
            float height,
            float radius,
            float thickness,
            int color,
            float alpha) {
        Renderer2D r = get();
        if (r != null) {
            float a = alpha > 1.0F ? alpha / 255.0F : alpha;
            if (a <= 0.001F) {
                return;
            }

            int c = ColorUtil.applyOpacity(color, a);
            if (isCircle(width, height, radius)) {
                r.drawOutlineRectangle(x, y, width, height, width / 2.0F, thickness, c);
                return;
            }

            r.drawOutlineRectangle(x, y, width, height, radius, thickness, c);
        }
    }

    public static void drawOutlineRectangleBold(
            float x, float y, float width, float height, float radius, int color, float alpha) {
        drawOutlineRectangle(x, y, width, height, radius, 0.45F, color, alpha);
    }

    public static void drawCircle(float cx, float cy, float radius, int color) {
        Renderer2D r = get();
        if (r != null) {
            r.circle(cx, cy, radius, 0.0F, 1.0F, color);
        }
    }

    public static void drawCircleOutline(
            float cx, float cy, float radius, int color, float thickness) {
        Renderer2D r = get();
        if (r != null) {
            float th = thickness <= 1.0F ? 0.28F : thickness;
            r.drawOutlineRectangle(
                    cx - radius, cy - radius, radius * 2.0F, radius * 2.0F, radius, th, color);
        }
    }

    public static void drawRoundedRectangleGradient(
            float x,
            float y,
            float width,
            float height,
            float radius,
            int color0,
            int color1,
            int color2,
            int color3,
            float alpha) {
        Renderer2D r = get();
        if (r != null) {
            float a = alpha > 1.0F ? alpha / 255.0F : alpha;
            int c0 = ColorUtil.multAlpha(color0, a);
            int c1 = ColorUtil.multAlpha(color1, a);
            int c2 = ColorUtil.multAlpha(color2, a);
            int c3 = ColorUtil.multAlpha(color3, a);
            r.gradient(x, y, width, height, radius, c0, c2, c3, c1);
        }
    }

    public static void drawBlurredRoundedRectangle(
            float x, float y, float width, float height, float radius, int color, float alpha) {
        Renderer2D r = get();
        if (r != null) {
            float a = alpha > 1.0F ? alpha / 255.0F : alpha;
            if (!diadlo.module.impl.misc.ClickGui.blurGui.get()) return;
            r.blurSquircle(x, y, width, height, diadlo.module.impl.misc.ClickGui.blurStrengthGui.get().floatValue(), diadlo.module.impl.misc.ClickGui.squircleGui.get() ? 0.6F : 0.0F, BorderRadius.all(radius), a);
        }
    }

    public static void scaleStart(float cx, float cy, float scale) {
        Renderer2D r = get();
        if (r != null) {
            r.pushScale(Math.max(0.001F, scale), cx, cy);
        }
    }

    public static void scaleEnd() {
        Renderer2D r = get();
        if (r != null) {
            r.popScale();
        }
    }

    public static void drawImage2D(
            Identifier identifier, float x, float y, float width, float height, int tint) {
        Renderer2D r = get();
        if (r != null) {
            r.drawImage(identifier, x, y, width, height, tint);
        }
    }

    public static void drawMinecraftRectangle(
            MatrixStack stack, float x, float y, float width, float height, int color) {
        Renderer2D r = get();
        if (r != null) {
            r.rect(x, y, width, height, 0.0F, color);
        }
    }

    public static void drawStack(ItemStack itemStack, float x, float y, float scale) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && itemStack != null && itemStack.isEmpty()) {}
    }
}
