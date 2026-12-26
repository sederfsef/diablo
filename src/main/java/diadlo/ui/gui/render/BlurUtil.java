package diadlo.ui.gui.render;

public class BlurUtil {
    public static void drawBlurredRoundedRectangle(
            float x, float y, float width, float height, float radius, int color, float alpha) {
        float colorAlpha = (color >> 24 & 0xFF) / 255.0F;
        if (diadlo.module.impl.misc.ClickGui.blurGui.get()) RenderUtil.drawBlurredRoundedRectangle(x, y, width, height, radius, color, alpha);
        if (colorAlpha > 0.02F) {
            float overlayAlpha = Math.min(colorAlpha * alpha, 1.0F);
            int overlay = ColorUtil.applyOpacity(color, overlayAlpha);
            if (diadlo.module.impl.misc.ClickGui.squircleGui.get() && RenderUtil.get() != null) {
                RenderUtil.get().drawSquircle(x, y, width, height, 0.6F, diadlo.utils.render.BorderRadius.all(radius), overlay);
            } else RenderUtil.drawRoundedRectangle(x, y, width, height, radius, overlay);
        }
    }
}
