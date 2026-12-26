package diadlo.utils.render;

import diadlo.module.impl.misc.ClickGui;
import diadlo.module.impl.visuals.Hud;
import diadlo.utils.render.math.ScaleHelper;

public class BlurUtil {
    public static void drawBlurredRoundedRectangle(
            float x, float y, float width, float height, float radius, int color, float alpha) {
        drawBlurredRoundedRectangle(x, y, width, height, radius, color, alpha, true);
    }

    public static void drawBlurredRoundedRectangle(
            float x,
            float y,
            float width,
            float height,
            float radius,
            int color,
            float alpha,
            boolean blur) {
        if (!(width <= 0.0F) && !(height <= 0.0F) && !(alpha <= 0.001F)) {
            RenderUtil.runWithRenderer(
                    r -> {
                        float scale = ScaleHelper.getScale();
                        float sx = x * scale;
                        float sy = y * scale;
                        float sw = width * scale;
                        float sh = height * scale;
                        float sRadius = radius * scale;
                        float squirt =
                                (Hud.isRendering() ? !Hud.squircle.get() : ClickGui.squircleHud != null && !ClickGui.squircleHud.get())
                                        ? 0.0F
                                        : 0.6F;
                        if (blur && (Hud.isRendering() ? Hud.blur.get() : ClickGui.blurHud != null && ClickGui.blurHud.get())) {
                            float blurStrength =
                                    Hud.isRendering() ? Hud.blurStrength.get().floatValue() : ClickGui.blurStrengthHud != null ? ClickGui.blurStrengthHud.get().floatValue() : 25.0F;
                            r.blurSquircle(
                                    sx,
                                    sy,
                                    sw,
                                    sh,
                                    blurStrength * scale,
                                    squirt,
                                    BorderRadius.all(sRadius),
                                    alpha);
                        }

                        int bgAlpha = color >> 24 & 0xFF;
                        if (Hud.isRendering()) bgAlpha = Math.round(bgAlpha * (1 - Hud.transparency.get().floatValue() / 100));
                        if (bgAlpha > 0) {
                            int shadowColor =
                                    ColorUtil.applyOpacity(
                                            -15789032, 0.4F * (bgAlpha / 255.0F) * alpha);
                            if (!Hud.isRendering() || Hud.shadow.get()) r.drawSquircleShadow(
                                    sx,
                                    sy,
                                    sw,
                                    sh,
                                    squirt,
                                    BorderRadius.all(sRadius),
                                    6.0F * scale,
                                    0.8F * scale,
                                    shadowColor);
                            int finalColor =
                                    ColorUtil.applyOpacity(color, bgAlpha / 255.0F * alpha);
                            r.drawSquircle(
                                    sx, sy, sw, sh, squirt, BorderRadius.all(sRadius), finalColor);
                        }
                    });
        }
    }
}
