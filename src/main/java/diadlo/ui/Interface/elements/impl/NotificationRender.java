package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;

import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.managers.impl.notificationmanager.NotificationManager;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.font.Fonts;

public class NotificationRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static BooleanSetting shield = new BooleanSetting("Ломание щита", false);
    public static BooleanSetting spec = new BooleanSetting("Просьба о наблюдении", false);
    public static BooleanSetting warps = new BooleanSetting("Пиар варпов", false);
    public static BooleanSetting module = new BooleanSetting("Состояние модулей/настроек", true);
    public static BooleanSetting lowstrength =
            new BooleanSetting("Низкая прочность предметов", false);
    public static BooleanSetting effects = new BooleanSetting("Закончились важные зелья", false);
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private static final String[] ICON_SEQUENCE =
            new String[] {"\ue002", "C", "\ue003", "\ue001", "\ue00f"};
    private long lastIconTime = System.currentTimeMillis();
    private int iconIndex = 0;
    private boolean wasChatOpen = false;

    public NotificationRender(Dragging dragging) {
        this.dragging = dragging;
    }

    @Override
    public void render(EventScreen event) {
        Object ms = event.drawContext().getMatrices();
        NotificationManager.render(ms);
        boolean isChatOpen = mc.currentScreen instanceof ChatScreen;
        boolean shouldShow = isChatOpen && !NotificationManager.hasActiveNotifications();
        float targetAlpha = shouldShow ? 1.0F : 0.0F;
        if (isChatOpen && !this.wasChatOpen) {
            this.iconIndex = 0;
            this.lastIconTime = System.currentTimeMillis();
        }

        this.wasChatOpen = isChatOpen;
        this.alphaAnimation.update(targetAlpha);
        float globalAlpha = this.alphaAnimation.getValue();
        if (globalAlpha <= 0.001F) {
            this.dragging.setHeight(0.0F);
            this.dragging.setWidth(0.0F);
        } else {
            if (isChatOpen && System.currentTimeMillis() - this.lastIconTime >= 1000L) {
                this.iconIndex = (this.iconIndex + 1) % ICON_SEQUENCE.length;
                this.lastIconTime = System.currentTimeMillis();
            }

            String icon = ICON_SEQUENCE[this.iconIndex];
            String preview = "Тыкни,чтобы настроить";
            int textColor =
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                            ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT) / 255.0F * globalAlpha);
            float width =
                    Fonts.stal_icons[18].getWidth(icon)
                            + Fonts.sf_bold[12].getWidth(preview)
                            + 8.0F;
            float totalWidth = width + 16.5F;
            float screenW = mc.getWindow() != null ? mc.getWindow().getScaledWidth() : 960.0F;
            float screenH = mc.getWindow() != null ? mc.getWindow().getScaledHeight() : 540.0F;
            float posX = this.dragging.getX();
            float posY = this.dragging.getY();
            if (glow.get()) {
                int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

                for (int i = 3; i > 0; i--) {
                    float offset = i * 1.2F;
                    float glowAlpha = globalAlpha * 0.1F / i;
                    RenderUtil.drawRoundedRectangle(
                            posX - offset,
                            posY - offset,
                            totalWidth + offset * 2.0F,
                            13.0F + offset * 2.0F,
                            4.5F + offset * 0.5F,
                            ColorUtil.applyOpacity(glowColor, glowAlpha));
                }
            }

            BlurUtil.drawBlurredRoundedRectangle(
                    posX,
                    posY,
                    totalWidth,
                    13.0F,
                    4.5F,
                    alphabg.get()
                            ? ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                            : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                    globalAlpha,
                    blur.get());
            int iconColor =
                    ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.LOGO), globalAlpha);
            Fonts.stal_icons[18].drawString(
                    ms, icon, (double) (posX + 3.5F), (double) (posY + 5.8F), iconColor);
            Fonts.sf_bold[12].drawString(
                    ms,
                    preview,
                    (double) (posX + Fonts.stal_icons[18].getWidth(icon) + 7.5F),
                    (double) (posY + 5.5F),
                    textColor);
            float circleCX = posX + totalWidth - 7.1F;
            float circleCY = posY + 6.5F;
            float circleRadius = 3.6F;
            float ringThickness = 1.0F;
            float sweepAngle = (float) (System.currentTimeMillis() % 2000L) / 2000.0F * 360.0F;
            int ringColor =
                    ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.LOGO), globalAlpha);
            RenderUtil.drawShaderArc(
                    circleCX,
                    circleCY,
                    circleRadius,
                    ringThickness,
                    -90.0F,
                    360.0F - sweepAngle,
                    ringColor,
                    globalAlpha);
            if (this.alphaAnimation.getValue() >= 0.999F) {
                this.dragging.setHeight(13.0F);
                this.dragging.setWidth(totalWidth);
            } else {
                this.dragging.setHeight(0.0F);
                this.dragging.setWidth(0.0F);
            }
        }
    }
}
