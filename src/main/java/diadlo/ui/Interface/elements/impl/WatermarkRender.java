package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.Text;

import diadlo.event.render.EventScreen;
import diadlo.engine.util.TpsTracker;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.impl.visuals.Interface;
import diadlo.module.impl.visuals.Hud;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.GradientUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.font.Fonts;

import java.lang.reflect.Field;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

public class WatermarkRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static WatermarkRender pinned;
    public static BooleanSetting fps = new BooleanSetting("Фпс", true);
    public static BooleanSetting tps = new BooleanSetting("TPS", true);
    public static BooleanSetting username = new BooleanSetting("Ник пользователя", true);
    public static BooleanSetting ping = new BooleanSetting("Пинг", true);
    public static BooleanSetting time = new BooleanSetting("Время", true);
    public static BooleanSetting coords = new BooleanSetting("Координаты", true);
    public static BooleanSetting bps = new BooleanSetting("Скорость", true);
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", true);
    public static BooleanSetting clientname = new BooleanSetting("Имя клиента", true);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    public static ModeSetting position =
            new ModeSetting("Позиция", "Левая", "Левая", "Центр", "Правая");
    private final Dragging dragging;
    private final AnimationUtil bossbarOffsetAnim = new AnimationUtil(0.0F, 10.0F);
    private boolean layoutLoaded;
    private float savedLeftX = 4.0F;
    private float savedLeftY = 4.0F;

    public WatermarkRender(Dragging dragging) {
        this.dragging = dragging;
        pinned = this;
        this.savedLeftX = dragging.getX();
        this.savedLeftY = dragging.getY();
    }

    public static void renderPinned(EventScreen event) {
        if (pinned != null && Hud.visible() && Interface.elements.is("Watermark")
                && mc.isWindowFocused() && mc.getWindow() != null
                && mc.getWindow().getWidth() > 1 && mc.getWindow().getHeight() > 1) {
            RenderUtil.setCurrentDrawContext(event.drawContext());
            pinned.render(event);
        }
    }

    private int getBossBarCount() {
        if (mc.inGameHud != null && mc.inGameHud.getBossBarHud() != null) {
            try {
                for (Field field : mc.inGameHud.getBossBarHud().getClass().getDeclaredFields()) {
                    if (Map.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        Map<?, ?> map = (Map<?, ?>) field.get(mc.inGameHud.getBossBarHud());
                        if (map != null) {
                            return map.size();
                        }
                    }
                }
            } catch (Exception var6) {
            }

            return 0;
        } else {
            return 0;
        }
    }

    @Override
    public void render(EventScreen event) {
        Object ms = event.drawContext().getMatrices();
        if (!layoutLoaded) {
            savedLeftX = dragging.getX(); savedLeftY = dragging.getY(); layoutLoaded = true;
        }
        String nameText = mc.player != null ? mc.player.getName().getString() : mc.getSession().getUsername();
        String fpsText = mc.getCurrentFps() + "FPS";
        float currentTps = TpsTracker.getTps();
        String tpsText = Float.isNaN(currentTps)
                ? "TPS --"
                : String.format(Locale.US, "%.1fTPS", currentTps);
        LocalTime now = LocalTime.now();
        String amPm = now.getHour() < 12 ? "AM" : "PM";
        String timeText = now.format(DateTimeFormatter.ofPattern("h:mm", Locale.ENGLISH)) + amPm;
        String coordsText =
                mc.player != null
                        ? (int) mc.player.getX()
                                + ", "
                                + (int) mc.player.getY()
                                + ", "
                                + (int) mc.player.getZ()
                        : "0, 0, 0";
        int latency = 0;
        if (mc.getNetworkHandler() != null
                && mc.player != null
                && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null) {
            latency = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency();
        }

        String pingText = latency + "MS";
        double speed =
                mc.player != null
                        ? Math.hypot(
                                        mc.player.getX() - mc.player.lastRenderX,
                                        mc.player.getZ() - mc.player.lastRenderZ)
                                * 20.0
                        : 0.0;
        String bpsText = String.format(Locale.US, "%.1fBPS", speed);
        int fontSize = 12;
        int iconWaterSize = 18;
        int iconMincedSize = 16;
        float barHeight = 13.0F;
        float rounding = 4.2F;
        float elementPadding = 2.2F;
        float itemGap = 4.0F;
        float logoGap = 3.0F;
        float boxPadX = 3.5F;
        float logoIconW = Fonts.iconwater[iconWaterSize].getWidth("W");
        float logoTextW = Fonts.sf_bold[fontSize].getWidth("Diadlo client");
        float logoWidth = logoIconW + logoGap + logoTextW;
        float availableWidth = Math.max(1.0F, mc.getWindow().getScaledWidth() - 8.0F);
        float creditWidth = username.get()
                ? Fonts.iconsminced[iconMincedSize].getWidth("n")
                        + elementPadding
                        + Fonts.sf_bold[fontSize].getWidth(nameText)
                : 0.0F;
        boolean showLogo =
                clientname.get()
                        && creditWidth + logoWidth + itemGap + boxPadX * 2.0F <= availableWidth;
        boolean[] showStats =
                new boolean[] {ping.get(), fps.get(), time.get(), coords.get(), bps.get(), tps.get()};
        float[] statWidths =
                new float[] {
                    Fonts.nuc[iconMincedSize].getWidth("o")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(pingText),
                    Fonts.nuc[iconMincedSize].getWidth("A")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(fpsText),
                    Fonts.iconsminced[iconMincedSize].getWidth("t")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(timeText),
                    Fonts.nuc[iconMincedSize].getWidth("L")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(coordsText),
                    Fonts.iconsminced[iconMincedSize].getWidth("A")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(bpsText),
                    Fonts.sf_bold[fontSize].getWidth(tpsText)
                };
        float remainingWidth =
                availableWidth
                        - creditWidth
                        - boxPadX * 2.0F
                        - (showLogo ? logoWidth + itemGap : 0.0F);

        for (int i = 0; i < showStats.length; i++) {
            showStats[i] = showStats[i] && statWidths[i] + itemGap <= remainingWidth;
            if (showStats[i]) {
                remainingWidth -= statWidths[i] + itemGap;
            }
        }

        int totalItems = 0;
        float contentWidth = 0.0F;
        if (showLogo) {
            contentWidth += logoWidth;
            totalItems++;
        }

        if (username.get()) {
            contentWidth += creditWidth;
            totalItems++;
        }
        if (showStats[0]) {
            contentWidth +=
                    Fonts.nuc[iconMincedSize].getWidth("o")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(pingText);
            totalItems++;
        }

        if (showStats[1]) {
            contentWidth +=
                    Fonts.nuc[iconMincedSize].getWidth("A")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(fpsText);
            totalItems++;
        }

        if (showStats[2]) {
            contentWidth +=
                    Fonts.iconsminced[iconMincedSize].getWidth("t")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(timeText);
            totalItems++;
        }

        if (showStats[3]) {
            contentWidth +=
                    Fonts.nuc[iconMincedSize].getWidth("L")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(coordsText);
            totalItems++;
        }

        if (showStats[4]) {
            contentWidth +=
                    Fonts.iconsminced[iconMincedSize].getWidth("A")
                            + elementPadding
                            + Fonts.sf_bold[fontSize].getWidth(bpsText);
            totalItems++;
        }
        if (showStats[5]) {
            contentWidth += Fonts.sf_bold[fontSize].getWidth(tpsText);
            totalItems++;
        }

        float totalGaps = totalItems > 1 ? (totalItems - 1) * itemGap : 0.0F;
        float totalWidth = totalItems > 0 ? contentWidth + totalGaps + boxPadX * 2.0F : 0.0F;
        int bossBarCount = position.is("Центр") ? this.getBossBarCount() : 0;
        float targetBossbarOffset = bossBarCount > 0 ? 12.0F + bossBarCount * 19.0F : 0.0F;
        this.bossbarOffsetAnim.update(targetBossbarOffset);
        float posY;
        float adjustedPosX;
        if (position.is("Левая")) {
            if (mc.currentScreen instanceof ChatScreen && this.dragging.isDragging()) {
                this.savedLeftX = this.dragging.getX();
                this.savedLeftY = this.dragging.getY();
            }

            float posX = this.dragging.getX();
            posY = this.dragging.getY();
            adjustedPosX = posX;
        } else if (position.is("Центр")) {
            float posX = mc.getWindow().getScaledWidth() / 2.0F;
            posY = 4.0F + this.bossbarOffsetAnim.getValue();
            adjustedPosX = posX - totalWidth * dragging.getHudScale() / 2.0F;
        } else {
            float posX = mc.getWindow().getScaledWidth() - 5.0F;
            posY = 4.0F;
            adjustedPosX = posX - totalWidth * dragging.getHudScale();
        }

        adjustedPosX =
                Math.max(
                        4.0F,
                        Math.min(
                                adjustedPosX, mc.getWindow().getScaledWidth() - totalWidth * dragging.getHudScale() - 4.0F));
        posY = Math.max(4.0F, Math.min(posY, mc.getWindow().getScaledHeight() - barHeight * dragging.getHudScale() - 4.0F));
        int bgColor =
                alphabg.get()
                        ? ColorUtil.applyOpacity(ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                        : ThemeEditor.getColor(ThemeSettings.WINDOW_BG);
        float textCY = posY + 5.65F;
        float statTextCY = posY + 5.65F;
        float iconCY = posY + 6.05F;
        float logoIconCY = posY + 5.6F;
        if (totalWidth > 0.0F) {
            if (glow.get()) {
                int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

                for (int ix = 3; ix > 0; ix--) {
                    float offset = ix * 1.2F;
                    float glowAlpha = 0.1F / ix;
                    RenderUtil.drawRoundedRectangle(
                            adjustedPosX - offset,
                            posY - offset,
                            totalWidth + offset * 2.0F,
                            barHeight + offset * 2.0F,
                            rounding + offset * 0.5F,
                            ColorUtil.applyOpacity(glowColor, glowAlpha));
                }
            }

            BlurUtil.drawBlurredRoundedRectangle(
                    adjustedPosX, posY, totalWidth, barHeight, rounding, bgColor, 1.0F, blur.get());
            float currentX = adjustedPosX + boxPadX;
            boolean needGap = false;
            if (showLogo) {
                int themeColor = ThemeEditor.getColor(ThemeSettings.LOGO);
                int textColor = ThemeEditor.getColor(ThemeSettings.LOGO_TEXT);
                Text gradientIcon = GradientUtil.gradient("W", themeColor, textColor, 12, 40.0F);
                Text gradientTitle =
                        GradientUtil.gradient("Diadlo client", themeColor, textColor, 12, 40.0F);
                Fonts.iconwater[iconWaterSize].drawText(ms, gradientIcon, currentX, logoIconCY, -1);
                currentX += logoIconW + logoGap;
                Fonts.sf_bold[fontSize].drawText(ms, gradientTitle, currentX, textCY, -1);
                currentX += logoTextW;
                needGap = true;
            }

            if (username.get()) {
                if (needGap) {
                    currentX += itemGap;
                }
                Fonts.iconsminced[iconMincedSize].drawString(
                        ms, "n", (double) currentX, (double) iconCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO));
                currentX += Fonts.iconsminced[iconMincedSize].getWidth("n") + elementPadding;
                RenderUtil.drawRoundedRectangle(
                        currentX - 1.0F,
                        posY + 1.0F,
                        Fonts.sf_bold[fontSize].getWidth(nameText) + 2.0F,
                        barHeight - 2.0F,
                        2.0F,
                        1711130);
                Fonts.sf_bold[fontSize].drawString(
                        ms, nameText, (double) currentX, (double) statTextCY, -1);
                currentX += Fonts.sf_bold[fontSize].getWidth(nameText);
                needGap = true;
            }
            if (showStats[0]) {
                if (needGap) {
                    currentX += itemGap;
                }

                Fonts.nuc[iconMincedSize].drawString(
                        ms,
                        "o",
                        (double) currentX,
                        (double) iconCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO));
                currentX += Fonts.nuc[iconMincedSize].getWidth("o") + elementPadding;
                Fonts.sf_bold[fontSize].drawString(
                        ms,
                        pingText,
                        (double) currentX,
                        (double) statTextCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO_TEXT));
                currentX += Fonts.sf_bold[fontSize].getWidth(pingText);
                needGap = true;
            }

            if (showStats[1]) {
                if (needGap) {
                    currentX += itemGap;
                }

                Fonts.nuc[iconMincedSize].drawString(
                        ms,
                        "A",
                        (double) currentX,
                        (double) iconCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO));
                currentX += Fonts.nuc[iconMincedSize].getWidth("A") + elementPadding;
                Fonts.sf_bold[fontSize].drawString(
                        ms,
                        fpsText,
                        (double) currentX,
                        (double) statTextCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO_TEXT));
                currentX += Fonts.sf_bold[fontSize].getWidth(fpsText);
                needGap = true;
            }

            if (showStats[2]) {
                if (needGap) {
                    currentX += itemGap;
                }

                Fonts.iconsminced[iconMincedSize].drawString(
                        ms,
                        "t",
                        (double) currentX,
                        (double) iconCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO));
                currentX += Fonts.iconsminced[iconMincedSize].getWidth("t") + elementPadding;
                Fonts.sf_bold[fontSize].drawString(
                        ms,
                        timeText,
                        (double) currentX,
                        (double) statTextCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO_TEXT));
                currentX += Fonts.sf_bold[fontSize].getWidth(timeText);
                needGap = true;
            }

            if (showStats[3]) {
                if (needGap) {
                    currentX += itemGap;
                }

                Fonts.nuc[iconMincedSize].drawString(
                        ms,
                        "L",
                        (double) currentX,
                        (double) iconCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO));
                currentX += Fonts.nuc[iconMincedSize].getWidth("L") + elementPadding;
                Fonts.sf_bold[fontSize].drawString(
                        ms,
                        coordsText,
                        (double) currentX,
                        (double) statTextCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO_TEXT));
                currentX += Fonts.sf_bold[fontSize].getWidth(coordsText);
                needGap = true;
            }

            if (showStats[4]) {
                if (needGap) {
                    currentX += itemGap;
                }

                Fonts.iconsminced[iconMincedSize].drawString(
                        ms,
                        "A",
                        (double) currentX,
                        (double) iconCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO));
                currentX += Fonts.iconsminced[iconMincedSize].getWidth("A") + elementPadding;
                Fonts.sf_bold[fontSize].drawString(
                        ms,
                        bpsText,
                        (double) currentX,
                        (double) statTextCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO_TEXT));
                currentX += Fonts.sf_bold[fontSize].getWidth(bpsText);
                needGap = true;
            }
            if (showStats[5]) {
                if (needGap) {
                    currentX += itemGap;
                }
                Fonts.sf_bold[fontSize].drawString(
                        ms, tpsText, (double) currentX, (double) statTextCY,
                        ThemeEditor.getColor(ThemeSettings.LOGO_TEXT));
            }
        }

        this.dragging.setWidth(totalWidth);
        this.dragging.setHeight(barHeight);
    }
}
