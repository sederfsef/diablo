package diadlo.managers.impl.notificationmanager;

import diadlo.ui.Interface.elements.impl.NotificationRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.font.Fonts;
import diadlo.utils.render.font.StyledFont;

public class FontNotification extends AbstractNotification {
    private final String title;
    private final int color;
    private final StyledFont[] iconFont;

    public FontNotification(String title, String message, int color) {
        this(Fonts.notification, title, message, color);
    }

    public FontNotification(StyledFont[] iconFont, String title, String message, int color) {
        super(message);
        this.iconFont = iconFont != null ? iconFont : Fonts.notification;
        this.title = title;
        this.color = color;
    }

    public StyledFont[] getIconFont() {
        return this.iconFont;
    }

    public String getTitle() {
        return this.title;
    }

    public int getColor() {
        return this.color;
    }

    @Override
    public void render(float x, float y, Object matrixStack) {
        this.initYIfNeeded(y);
        boolean expired = this.isExpired();
        this.alphaAnimation.update(expired ? 0.0F : 1.0F);
        this.yAnimation.update(this.forceExpire && expired ? y - 2.0F : y);
        float animatedY = this.yAnimation.getValue();
        float animatedAlpha = this.alphaAnimation.getValue();
        int iconSize = this.iconFont == Fonts.stal_icons ? 18 : 17;
        float width;
        if (this.title != null && !this.title.isEmpty()) {
            width =
                    this.iconFont[iconSize].getWidth(this.title)
                            + Fonts.sf_semibold[12].getWidth(this.message)
                            + 8.0F;
        } else {
            width = Fonts.sf_semibold[12].getWidth(this.message) + 4.0F;
        }

        float totalW = width + 16.5F;
        BlurUtil.drawBlurredRoundedRectangle(
                x,
                animatedY,
                totalW,
                13.0F,
                4.5F,
                NotificationRender.alphabg.get()
                        ? ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                        : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                animatedAlpha);
        if (NotificationRender.glow.get()) {
            int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

            for (int i = 3; i > 0; i--) {
                float offset = i * 1.2F;
                float glowAlpha = animatedAlpha * 0.1F / i;
                RenderUtil.drawRoundedRectangle(
                        x - offset,
                        animatedY - offset,
                        totalW + offset * 2.0F,
                        13.0F + offset * 2.0F,
                        4.5F + offset * 0.5F,
                        ColorUtil.applyOpacity(glowColor, glowAlpha));
            }
        }

        if (this.title != null && !this.title.isEmpty()) {
            float iconY = animatedY + 5.8F;
            int iconColor =
                    ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.LOGO), animatedAlpha);
            this.iconFont[iconSize].drawString(
                    matrixStack, this.title, (double) (x + 3.5F), (double) iconY, iconColor);
            Fonts.sf_semibold[12].drawString(
                    matrixStack,
                    this.message,
                    (double) (x + this.iconFont[iconSize].getWidth(this.title) + 7.5F),
                    (double) (animatedY + 5.5F),
                    ColorUtil.applyOpacity(
                            this.color != 0 && this.color != -1 ? this.color : 16777215,
                            animatedAlpha));
        } else {
            Fonts.sf_semibold[12].drawString(
                    matrixStack,
                    this.message,
                    (double) (x + 3.5F),
                    (double) (animatedY + 5.5F),
                    ColorUtil.applyOpacity(
                            this.color != 0 && this.color != -1 ? this.color : 16777215,
                            animatedAlpha));
        }

        float circleCX = x + totalW - 7.1F;
        float circleCY = animatedY + 6.5F;
        float circleRadius = 3.6F;
        float ringThickness = 1.0F;
        float progress = this.getProgress();
        float sweepAngle = progress * 360.0F;
        int ringColor =
                ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.LOGO), animatedAlpha);
        if (sweepAngle > 1.0F) {
            RenderUtil.drawShaderArc(
                    circleCX,
                    circleCY,
                    circleRadius,
                    ringThickness,
                    -90.0F,
                    sweepAngle,
                    ringColor,
                    animatedAlpha);
        }
    }
}
