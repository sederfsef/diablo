package diadlo.ui.clickgui.component.setting;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

import diadlo.module.Theme;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.NoneSetting;
import diadlo.module.api.setting.impl.RangeSliderSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.module.api.setting.impl.ThemeSetting;
import diadlo.module.api.setting.impl.TitleSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.animation.util.Animation;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.FontRegistry;

import java.awt.Color;
import java.util.HashMap;

@Environment(EnvType.CLIENT)
public class GuiRenderSetting {
    private static final Identifier HUE_TEXTURE = Identifier.of("diadlo", "textures/gui/hue.png");
    public static final float HUE_PREVIEW_H = 12.0F;
    public static final float HUE_PANEL_TOP = 4.0F;
    public static final float HUE_PANEL_BOTTOM = 4.0F;
    public static final float HUE_BAR_H = 9.0F;
    public static final float HUE_BAR_GAP = 7.0F;
    public static final int HUE_BAR_COUNT = 4;
    public static Animation multiAnim = new Animation();
    public static HashMap<String, Float> animation = new HashMap<>();
    public static HashMap<String, Float> animation2 = new HashMap<>();
    public static HashMap<String, Float> multiBooleanAnimation = new HashMap<>();
    public static HashMap<String, Animation2> modeAnimations = new HashMap<>();
    public static HashMap<String, Animation2> modeHoverAnimations = new HashMap<>();
    public static HashMap<String, Animation2> multiBoolAnimations = new HashMap<>();
    private static final HashMap<String, Float> scrollOffsets = new HashMap<>();
    private static final HashMap<String, Long> scrollUpdateTimes = new HashMap<>();
    private static final HashMap<String, Long> scrollVisibleTimes = new HashMap<>();
    private static final float SCROLL_SPEED = 22.0F;
    private static final float SCROLL_GAP = 12.0F;
    private static final long SCROLL_DELAY = 1200L;
    private static final float LABEL_FONT = 12.0F;
    private static final float CHIP_FONT = 12.0F;
    private static final float VALUE_FONT = 10.0F;

    public static float hueExpandedHeight() {
        return 65.0F;
    }

    public static float hueBarY(float renderY, int index) {
        float top = renderY + 12.0F + 4.0F;
        return top + index * 16.0F;
    }

    private static float getScrollOffset(String key, float textWidth, float areaWidth, long now) {
        float maxScroll = Math.max(0.0F, textWidth - areaWidth);
        if (maxScroll <= 0.0F) {
            return 0.0F;
        } else {
            if (!scrollVisibleTimes.containsKey(key)) {
                scrollVisibleTimes.put(key, now);
            }

            if (!scrollUpdateTimes.containsKey(key)) {
                scrollUpdateTimes.put(key, now);
            }

            if (!scrollOffsets.containsKey(key)) {
                scrollOffsets.put(key, 0.0F);
            }

            long visibleTime = scrollVisibleTimes.get(key);
            long lastUpdate = scrollUpdateTimes.get(key);
            float offset = scrollOffsets.get(key);
            float delta = (float) (now - lastUpdate) / 750.0F;
            scrollUpdateTimes.put(key, now);
            float cycleWidth = textWidth + 12.0F;
            if (now - visibleTime >= 1200L) {
                offset += delta * 22.0F;
                if (offset >= cycleWidth) {
                    offset -= cycleWidth;
                }
            }

            scrollOffsets.put(key, offset);
            return offset;
        }
    }

    private static void renderScrollingText(
            Renderer2D renderer2D,
            String key,
            String text,
            float textX,
            float textY,
            float fontSize,
            int color,
            float areaX,
            float areaWidth,
            float areaHeight) {
        float textWidth = renderer2D.measureText(FontRegistry.SF_MEDIUM, text, fontSize).width;
        float maxScroll = Math.max(0.0F, textWidth - areaWidth);
        long now = System.currentTimeMillis();
        renderer2D.pushClipRect(
                (int) areaX, (int) (textY - fontSize + 2.0F), (int) areaWidth, (int) areaHeight);
        if (maxScroll > 0.0F) {
            float offset = getScrollOffset(key, textWidth, areaWidth, now);
            float cycleWidth = textWidth + 12.0F;
            float firstX = textX - offset;
            float secondX = firstX + cycleWidth;
            renderer2D.text(FontRegistry.SF_MEDIUM, firstX, textY, fontSize, text, color);
            renderer2D.text(FontRegistry.SF_MEDIUM, secondX, textY, fontSize, text, color);
        } else {
            scrollOffsets.remove(key);
            scrollUpdateTimes.remove(key);
            scrollVisibleTimes.remove(key);
            renderer2D.text(FontRegistry.SF_MEDIUM, textX, textY, fontSize, text, color);
        }

        renderer2D.popClipRect();
    }

    private static String formatOneValue(double value, double increment, boolean percent) {
        if (percent) {
            return String.format("%.0f%%", value);
        } else if (increment >= 1.0) {
            return String.valueOf((int) Math.round(value));
        } else {
            int decimals = Math.max(1, (int) Math.ceil(-Math.log10(increment)));
            return String.format("%." + decimals + "f", value);
        }
    }

    private static String formatRangeValue(RangeSliderSetting s) {
        return formatOneValue(s.valueFrom, s.increment, s.percent)
                + " - "
                + formatOneValue(s.valueTo, s.increment, s.percent);
    }

    public static float getSettingHeight(Renderer2D renderer2D, Setting setting) {
        return getSettingHeight(renderer2D, setting, 97.0F);
    }

    public static float getSettingHeight(
            Renderer2D renderer2D, Setting setting, float layoutWidth) {
        float vis = setting.getVisibility();
        if (vis <= 0.001F) {
            return 0.0F;
        } else {
            float baseHeight;
            if (setting instanceof NoneSetting) {
                baseHeight = ((NoneSetting) setting).get();
            } else if (setting instanceof TitleSetting) {
                baseHeight = 14.0F;
            } else if (setting instanceof BooleanSetting) {
                baseHeight = 12.0F;
            } else if (setting instanceof SliderSetting) {
                baseHeight = 18.0F;
            } else if (setting instanceof RangeSliderSetting) {
                baseHeight = 18.0F;
            } else if (setting instanceof ThemeSetting themeSetting) {
                float boxSize = 10.0F;
                float spacing = 4.0F;
                float currentX = 0.0F;
                float currentY = 0.0F;
                float width = layoutWidth - 6.0F;

                for (Theme theme : themeSetting.themes) {
                    if (currentX > 0.0F && currentX + boxSize > width) {
                        currentX = 0.0F;
                        currentY += boxSize + spacing;
                    }

                    currentX += boxSize + spacing;
                }

                baseHeight = 10.0F + currentY + boxSize + 7.0F;
            } else if (setting instanceof ModeSetting modeSetting) {
                float currentX = 0.0F;
                float currentY = 0.0F;
                float spacing = 3.0F;
                float chipHeight = 11.0F;
                float padding = 3.0F;
                float width = layoutWidth - 6.0F;

                for (String mode : modeSetting.modes) {
                    float nameWidth =
                            renderer2D.measureText(FontRegistry.SF_MEDIUM, mode, 12.0F).width;
                    float chipWidth = nameWidth + padding * 2.0F;
                    if (currentX > 0.0F && currentX + chipWidth > width) {
                        currentX = 0.0F;
                        currentY += chipHeight + spacing;
                    }

                    currentX += chipWidth + spacing;
                }

                baseHeight = 10.0F + currentY + chipHeight + 7.0F;
            } else if (setting instanceof BindSettings) {
                baseHeight = 12.0F;
            } else if (setting instanceof StringSetting) {
                baseHeight = 28.0F;
            } else if (setting instanceof HueSetting hueSetting) {
                baseHeight = 12.0F;
                float openT = hueSetting.openAnimation.get();
                baseHeight += hueExpandedHeight() * openT;
            } else if (setting instanceof MultiBooleanSetting) {
                float currentX = 0.0F;
                float currentY = 0.0F;
                float spacing = 3.0F;
                float boolHeight = 11.0F;
                float padding = 3.0F;
                float width = layoutWidth - 6.0F;

                for (BooleanSetting boolSetting : ((MultiBooleanSetting) setting).settings) {
                    float nameWidth =
                            renderer2D.measureText(FontRegistry.SF_MEDIUM, boolSetting.name, 12.0F)
                                    .width;
                    float boolWidth = nameWidth + padding * 2.0F;
                    if (currentX > 0.0F && currentX + boolWidth > width) {
                        currentX = 0.0F;
                        currentY += boolHeight + spacing;
                    }

                    currentX += boolWidth + spacing;
                }

                baseHeight = 10.0F + currentY + boolHeight + 7.0F;
            } else {
                baseHeight = 0.0F;
            }

            return baseHeight * vis;
        }
    }

    public static float renderSetting(
            Renderer2D renderer2D,
            Setting setting,
            float x,
            float y,
            float width,
            int mouseX,
            int mouseY,
            int outlineColor,
            int mainColor,
            int mainColor6,
            int mainColor40,
            int textColor,
            float mainAlpha) {
        float vis = setting.getVisibility();
        if (vis <= 0.001F) {
            return 0.0F;
        } else {
            float visYOffset = (1.0F - vis) * 8.0F;
            renderer2D.pushAlpha(mainAlpha * vis);
            float height = 0.0F;
            float renderY = y + visYOffset;
            if (setting instanceof NoneSetting) {
                height = ((NoneSetting) setting).get();
            } else if (setting instanceof TitleSetting titleSetting) {
                float textX = x + width / 2.0F;
                float textY = renderY + 8.0F;
                renderer2D.textCenter(
                        FontRegistry.SF_MEDIUM,
                        textX,
                        textY,
                        17.0F,
                        titleSetting.name,
                        ColorUtil.replAlpha(-1, (int) (mainAlpha * 225.0F)),
                        -0.3F);
                height = 14.0F;
            } else if (setting instanceof BooleanSetting boolSetting) {
                boolean value = boolSetting.get();
                float toggleWidth = 9.0F;
                float toggleHeight = 9.0F;
                float toggleX = x + width - toggleWidth - 2.0F;
                float toggleY = renderY - 1.0F;
                float handleSize = 4.0F;
                float handleTravel = toggleWidth - handleSize - 4.0F;
                boolSetting.anim.update();
                boolSetting.anim.run(value ? 1.0 : 0.0, 0.4F, Easings.BACK_OUT, true);
                renderer2D.rect(
                        toggleX,
                        toggleY,
                        toggleWidth,
                        toggleHeight,
                        1.0F,
                        5.0F,
                        ColorUtil.replAlpha(-1, (int) (22.95F * mainAlpha)));
                float handleX = toggleX + 2.5F * handleTravel;
                float handleY = toggleY + (toggleHeight - handleSize) / 2.0F;
                renderer2D.rect(
                        handleX,
                        handleY,
                        handleSize,
                        handleSize,
                        2.0F,
                        1.0F,
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor(),
                                        (int) (0.0F * mainAlpha)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor(),
                                        (int) (255.0F * mainAlpha)),
                                boolSetting.anim.get()));
                float boolTextAreaWidth = toggleX - x - 5.0F;
                renderScrollingText(
                        renderer2D,
                        "bool_" + setting.name,
                        setting.name,
                        x + 3.0F,
                        renderY + 5.0F,
                        12.0F,
                        ColorUtil.replAlpha(-1, mainAlpha),
                        x + 3.0F,
                        boolTextAreaWidth,
                        16.0F);
                height = 12.0F;
            } else if (setting instanceof SliderSetting sliderSetting) {
                float sliderHeight = 3.0F;
                float sliderY = renderY + 8.0F;
                float sliderWidth = width - 4.0F;
                Animation2 sliderAnim = GuiScreen.getSliderAnimation(sliderSetting);
                float targetProgress =
                        (float)
                                ((sliderSetting.current - sliderSetting.minimum)
                                        / (sliderSetting.maximum - sliderSetting.minimum));
                sliderAnim.update();
                sliderAnim.run(targetProgress, 0.24F, Easings.BACK_OUT, true);
                float progress = (float) sliderAnim.getValue();
                float progressWidth = sliderWidth * progress;
                renderer2D.rect(
                        x + 3.0F,
                        sliderY + 1.5F,
                        sliderWidth,
                        sliderHeight,
                        0.5F,
                        3.0F,
                        ColorUtil.replAlpha(-1, (int) (15.0F * mainAlpha)));
                renderer2D.gradient(
                        x + 3.5F,
                        sliderY + 1.8F,
                        Math.max(0.0F, progressWidth - 1.0F),
                        sliderHeight - 0.6F,
                        0.5F,
                        ColorUtil.replAlpha(mainColor, mainAlpha),
                        ColorUtil.replAlpha(mainColor, (int) (85.0F * mainAlpha)),
                        ColorUtil.replAlpha(mainColor, (int) (85.0F * mainAlpha)),
                        ColorUtil.replAlpha(mainColor, mainAlpha));
                renderer2D.rect(
                        x + 2.0F + Math.max(0.0F, progressWidth - 1.0F),
                        sliderY,
                        6.0F,
                        6.0F,
                        3.0F,
                        ColorUtil.replAlpha(-1, (int) (255.0F * mainAlpha)));
                renderer2D.rect(
                        x + 3.5F + Math.max(0.0F, progressWidth - 1.0F),
                        renderY + 9.5F,
                        3.0F,
                        3.0F,
                        1.5F,
                        ColorUtil.replAlpha(0, (int) (147.9 * mainAlpha)));
                String valueText;
                if (sliderSetting.percent) {
                    valueText = String.format("%.0f%%", sliderSetting.current);
                } else if (sliderSetting.increment >= 1.0) {
                    valueText = String.valueOf((int) Math.round(sliderSetting.current));
                } else {
                    int decimals =
                            Math.max(1, (int) Math.ceil(-Math.log10(sliderSetting.increment)));
                    valueText = String.format("%." + decimals + "f", sliderSetting.current);
                }

                float valueTextW =
                        renderer2D.measureText(FontRegistry.SF_MEDIUM, valueText, 10.0F).width;
                float sliderTextAreaWidth = width - valueTextW - 10.0F;
                renderScrollingText(
                        renderer2D,
                        "slider_" + setting.name,
                        setting.name,
                        x + 3.0F,
                        renderY + 5.0F,
                        12.0F,
                        ColorUtil.replAlpha(-1, mainAlpha),
                        x + 3.0F,
                        sliderTextAreaWidth,
                        16.0F);
                renderer2D.text(
                        FontRegistry.SF_MEDIUM,
                        x + width - valueTextW - 4.5F,
                        renderY + 5.0F,
                        12.0F,
                        valueText,
                        ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), mainAlpha));
                height = 18.0F;
            } else if (setting instanceof RangeSliderSetting rangeSetting) {
                float sliderHeight = 3.0F;
                float sliderY = renderY + 8.0F;
                float sliderWidth = width - 4.0F;
                double span = rangeSetting.maximum - rangeSetting.minimum;
                float fromProgress =
                        (float) ((rangeSetting.valueFrom - rangeSetting.minimum) / span);
                float toProgress = (float) ((rangeSetting.valueTo - rangeSetting.minimum) / span);
                float fromX = x + 3.0F + sliderWidth * fromProgress;
                float toX = x + 3.0F + sliderWidth * toProgress;
                renderer2D.rect(
                        x + 3.0F,
                        sliderY + 1.5F,
                        sliderWidth,
                        sliderHeight,
                        1.5F,
                        ColorUtil.replAlpha(-1, (int) (15.0F * mainAlpha)));
                renderer2D.gradient(
                        fromX,
                        sliderY + 1.8F,
                        Math.max(0.0F, toX - fromX),
                        sliderHeight - 0.6F,
                        1.5F,
                        ColorUtil.replAlpha(mainColor, mainAlpha),
                        ColorUtil.replAlpha(mainColor, (int) (85.0F * mainAlpha)),
                        ColorUtil.replAlpha(mainColor, (int) (85.0F * mainAlpha)),
                        ColorUtil.replAlpha(mainColor, mainAlpha));
                renderer2D.rect(
                        fromX - 2.0F,
                        sliderY,
                        6.0F,
                        6.0F,
                        3.0F,
                        ColorUtil.replAlpha(-1, (int) (255.0F * mainAlpha)));
                renderer2D.rect(
                        fromX - 0.5F,
                        sliderY + 1.5F,
                        3.0F,
                        3.0F,
                        1.5F,
                        ColorUtil.replAlpha(0, (int) (147.9 * mainAlpha)));
                renderer2D.rect(
                        toX - 2.0F,
                        sliderY,
                        6.0F,
                        6.0F,
                        3.0F,
                        ColorUtil.replAlpha(-1, (int) (255.0F * mainAlpha)));
                renderer2D.rect(
                        fromX - 0.5F,
                        sliderY + 1.5F,
                        3.0F,
                        3.0F,
                        1.5F,
                        ColorUtil.replAlpha(0, (int) (147.9 * mainAlpha)));
                String valueText = formatRangeValue(rangeSetting);
                float valueTextW =
                        renderer2D.measureText(FontRegistry.SF_MEDIUM, valueText, 10.0F).width;
                float sliderTextAreaWidth = width - valueTextW - 10.0F;
                renderScrollingText(
                        renderer2D,
                        "range_" + setting.name,
                        setting.name,
                        x + 3.0F,
                        renderY + 5.0F,
                        12.0F,
                        ColorUtil.replAlpha(-1, mainAlpha),
                        x + 3.0F,
                        sliderTextAreaWidth,
                        16.0F);
                renderer2D.text(
                        FontRegistry.SF_MEDIUM,
                        x + width - valueTextW - 4.5F,
                        renderY + 5.0F,
                        12.0F,
                        valueText,
                        ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), mainAlpha));
                height = 18.0F;
            } else if (setting instanceof ModeSetting modeSetting) {
                renderer2D.text(
                        FontRegistry.SF_MEDIUM,
                        x + 3.0F,
                        renderY + 5.0F,
                        12.0F,
                        setting.name,
                        ColorUtil.replAlpha(-1, (int) (255.0F * mainAlpha)));
                float startY = renderY + 10.0F;
                float currentX = 0.0F;
                float currentY = 0.0F;
                float spacing = 3.0F;
                float chipHeight = 11.0F;
                float padding = 3.0F;
                float maxWidth = width - 6.0F;

                for (String mode : modeSetting.modes) {
                    float nameWidth =
                            renderer2D.measureText(FontRegistry.SF_MEDIUM, mode, 12.0F).width;
                    float chipWidth = nameWidth + padding * 2.0F;
                    if (currentX > 0.0F && currentX + chipWidth > maxWidth) {
                        currentX = 0.0F;
                        currentY += chipHeight + spacing;
                    }

                    float chipX = x + 3.0F + currentX;
                    float chipY = startY + currentY;
                    String animKey = "gui_mode_chip_" + setting.name + "_" + mode;
                    boolean isSelected = modeSetting.currentMode.equals(mode);
                    Animation2 chipAnim =
                            modeAnimations.computeIfAbsent(
                                    animKey,
                                    k -> {
                                        Animation2 a = new Animation2();
                                        a.setValue(isSelected ? 1.0 : 0.0);
                                        return a;
                                    });
                    chipAnim.update();
                    chipAnim.run(isSelected ? 1.0 : 0.0, 0.28, Easings.SINE_OUT, true);
                    float anim = (float) chipAnim.getValue();
                    renderer2D.rect(
                            chipX,
                            chipY,
                            chipWidth,
                            chipHeight,
                            3.0F,
                            ColorUtil.overCol(
                                    ColorUtil.getColor(255, 15),
                                    ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), 65),
                                    anim));
                    float bgAlpha = mainAlpha * (0.04F + (1.0F - anim) * 0.04F);
                    int modeColor =
                            ColorUtil.overCol(
                                    ColorUtil.getColor(245, 245, 245, 22.95F),
                                    ColorUtil.replAlpha(
                                            ColorUtil.multBright(
                                                    Renderer2D.ColorUtil.getClientColor(), 0.21F),
                                            175),
                                    anim);
                    renderer2D.text(
                            FontRegistry.SF_MEDIUM,
                            chipX + padding,
                            chipY + 1.0F + 7.0F,
                            12.0F,
                            mode,
                            modeColor);
                    currentX += chipWidth + spacing;
                }

                height = 10.0F + currentY + chipHeight + 7.0F;
            } else if (setting instanceof BindSettings bindSetting) {
                float bindHeight = 10.0F;
                String displayName =
                        setting.name != null && !setting.name.isEmpty() ? setting.name : "KEY";
                String keyText = bindSetting.active ? "..." : bindSetting.label();
                float keyTextWidth =
                        renderer2D.measureText(FontRegistry.SF_MEDIUM, keyText, 11.5F).width;
                float minButtonWidth = 14.0F;
                float maxButtonWidth = width * 0.6F;
                float buttonWidth = Math.min(keyTextWidth + 6.0F, maxButtonWidth);
                float bindButtonX = x + width - buttonWidth - 1.0F;
                if (bindButtonX
                        < x
                                + renderer2D.measureText(FontRegistry.SF_MEDIUM, displayName, 12.0F)
                                        .width
                                + 3.0F) {
                    bindButtonX = x + width - buttonWidth;
                }

                float bindTextAreaWidth = bindButtonX - x - 5.0F;
                renderScrollingText(
                        renderer2D,
                        "bind_" + setting.name,
                        displayName,
                        x + 3.0F,
                        renderY + 6.0F,
                        12.0F,
                        ColorUtil.replAlpha(-1, 255),
                        x + 3.0F,
                        bindTextAreaWidth,
                        16.0F);
                renderer2D.rect(
                        bindButtonX,
                        renderY - 2.0F,
                        buttonWidth,
                        bindHeight,
                        2.5F,
                        ColorUtil.replAlpha(-1, 25));
                renderer2D.rectOutline(
                        bindButtonX,
                        renderY - 2.0F,
                        buttonWidth,
                        bindHeight,
                        3.0F,
                        ColorUtil.replAlpha(-1, 15),
                        1.0F);
                renderer2D.pushClipRect(
                        (int) (bindButtonX + 2.0F),
                        (int) (renderY - 3.0F),
                        (int) (buttonWidth - 4.0F),
                        (int) (bindHeight + 2.0F));
                renderer2D.textRight(
                        FontRegistry.SF_MEDIUM,
                        bindButtonX + buttonWidth - 3.0F,
                        renderY + 1.0F + 4.6F,
                        11.5F,
                        keyText,
                        ColorUtil.replAlpha(-1, 255));
                renderer2D.popClipRect();
                height = 12.0F;
            } else if (setting instanceof StringSetting stringSetting) {
                float textFieldHeight = 13.0F;
                float textFieldWidth = width - 6.0F;
                float textFieldX = x + 3.0F;
                float textX = textFieldX + 3.0F;
                float textY = renderY + 20.0F;
                boolean isActive =
                        GuiScreen.activeStringSetting == stringSetting && stringSetting.active;
                stringSetting.activeAnim.update();
                stringSetting.activeAnim.run(isActive ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT, true);
                float activeT = stringSetting.activeAnim.get();
                int greyText = ColorUtil.getColor(135, 135, 135);
                int textColor2 =
                        ColorUtil.replAlpha(ColorUtil.overCol(greyText, -1, activeT), mainAlpha);
                String inputText = stringSetting.input;
                int len = inputText.length();
                if (len > stringSetting.lastRenderedLength) {
                    stringSetting.charAnim.run(0.0, 1.0E-9);
                    stringSetting.charAnim.run(1.0, 0.22, Easings.CUBIC_OUT);
                }

                stringSetting.lastRenderedLength = len;
                stringSetting.charAnim.update();
                float charT = stringSetting.charAnim.get();
                renderer2D.text(
                        FontRegistry.SF_MEDIUM,
                        x + 3.0F,
                        renderY + 5.0F,
                        12.0F,
                        setting.name,
                        ColorUtil.replAlpha(-1, mainAlpha));
                renderer2D.rect(
                        textFieldX,
                        renderY + 11.5F,
                        textFieldWidth,
                        textFieldHeight,
                        3.0F,
                        ColorUtil.replAlpha(
                                Renderer2D.ColorUtil.getClientColor(), (int) (25.0F * mainAlpha)));
                boolean isEmpty = inputText.isEmpty();
                float cursorX = textX;
                if (!isEmpty) {
                    float currentX = textX;
                    float maxX = textFieldX + textFieldWidth - 3.0F;

                    for (int i = 0; i < inputText.length(); i++) {
                        char c = inputText.charAt(i);
                        String charStr = String.valueOf(c);
                        float charWidth =
                                renderer2D.measureText(FontRegistry.SF_MEDIUM, charStr, 12.0F)
                                        .width;
                        if (currentX + charWidth > maxX) {
                            cursorX = currentX;
                            break;
                        }

                        boolean lastChar = i == inputText.length() - 1;
                        int charColor =
                                lastChar
                                        ? ColorUtil.replAlpha(
                                                textColor2,
                                                (int) (ColorUtil.getAlpha(textColor2) * charT))
                                        : textColor2;
                        renderer2D.text(
                                FontRegistry.SF_MEDIUM,
                                currentX + 1.0F,
                                textY,
                                12.0F,
                                charStr,
                                charColor);
                        currentX += lastChar ? charWidth * charT : charWidth;
                        cursorX = currentX;
                    }
                }

                if (isActive) {
                    long currentTime = System.currentTimeMillis();
                    boolean showCursor = currentTime / 500L % 2L == 0L;
                    if (showCursor) {
                        renderer2D.rect(
                                cursorX + 2.0F,
                                textY - 5.0F,
                                1.0F,
                                6.5F,
                                0.5F,
                                ColorUtil.replAlpha(-1, mainAlpha));
                    }
                }

                height = 27.0F;
            } else if (setting instanceof HueSetting hueSetting) {
                hueSetting.openAnimation.update();
                hueSetting.openAnimation.run(hueSetting.opened ? 1.0 : 0.0, 0.3, Easings.CUBIC_OUT);
                float openT = hueSetting.openAnimation.get();
                float previewH = 12.0F;
                float colorBoxSize = 9.0F;
                float colorBoxX = x + width - colorBoxSize - 3.0F;
                renderer2D.text(
                        FontRegistry.SF_MEDIUM,
                        x + 3.0F,
                        renderY + 5.0F,
                        12.0F,
                        setting.name,
                        ColorUtil.replAlpha(-1, mainAlpha));
                Color hueColor = hueSetting.getColor();
                renderer2D.rect(
                        colorBoxX,
                        renderY - 1.0F,
                        colorBoxSize,
                        colorBoxSize,
                        3.0F,
                        Renderer2D.ColorUtil.replAlpha(
                                hueColor.getRGB(), (int) (255.0F * mainAlpha)));
                height = previewH;
                if (openT > 0.01F) {
                    renderer2D.pushAlpha(openT);
                    float barX = x + 3.0F;
                    float barW = width - 6.0F;
                    float rounding = 4.5F;
                    float currentHue = hueSetting.getHue();
                    int whiteBg = ColorUtil.getColor(255, 255, 255, (int) (12.0F * mainAlpha));
                    int fullColor =
                            Color.getHSBColor(
                                            currentHue,
                                            hueSetting.saturation,
                                            hueSetting.brightness)
                                    .getRGB();
                    float bar0Y = hueBarY(renderY, 0);
                    renderer2D.rect(barX, bar0Y, barW, 9.0F, rounding, whiteBg);
                    renderer2D.drawImage(
                            HUE_TEXTURE,
                            barX,
                            bar0Y,
                            barW,
                            9.0F,
                            ColorUtil.replAlpha(-1, (int) (255.0F * mainAlpha)),
                            false,
                            rounding);
                    drawBarHandle(renderer2D, barX, bar0Y, barW, 9.0F, currentHue, mainAlpha);
                    float bar1Y = hueBarY(renderY, 1);
                    renderer2D.rect(barX, bar1Y, barW, 9.0F, rounding, whiteBg);
                    int satLeft =
                            Color.getHSBColor(currentHue, 0.0F, hueSetting.brightness).getRGB();
                    int satRight =
                            Color.getHSBColor(currentHue, 1.0F, hueSetting.brightness).getRGB();
                    renderer2D.gradient(
                            barX,
                            bar1Y,
                            barW,
                            9.0F,
                            rounding,
                            ColorUtil.replAlpha(satLeft, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(satRight, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(satRight, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(satLeft, (int) (255.0F * mainAlpha)));
                    drawBarHandle(
                            renderer2D, barX, bar1Y, barW, 9.0F, hueSetting.saturation, mainAlpha);
                    float bar2Y = hueBarY(renderY, 2);
                    renderer2D.rect(barX, bar2Y, barW, 9.0F, rounding, whiteBg);
                    int brightLeft =
                            Color.getHSBColor(currentHue, hueSetting.saturation, 0.0F).getRGB();
                    int brightRight =
                            Color.getHSBColor(currentHue, hueSetting.saturation, 1.0F).getRGB();
                    renderer2D.gradient(
                            barX,
                            bar2Y,
                            barW,
                            9.0F,
                            rounding,
                            ColorUtil.replAlpha(brightLeft, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(brightRight, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(brightRight, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(brightLeft, (int) (255.0F * mainAlpha)));
                    drawBarHandle(
                            renderer2D, barX, bar2Y, barW, 9.0F, hueSetting.brightness, mainAlpha);
                    float bar3Y = hueBarY(renderY, 3);
                    renderer2D.rect(barX, bar3Y, barW, 9.0F, rounding, whiteBg);
                    renderer2D.gradient(
                            barX,
                            bar3Y,
                            barW,
                            9.0F,
                            rounding,
                            ColorUtil.replAlpha(fullColor, 0),
                            ColorUtil.replAlpha(fullColor, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(fullColor, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(fullColor, 0));
                    drawBarHandle(renderer2D, barX, bar3Y, barW, 9.0F, hueSetting.alpha, mainAlpha);
                    renderer2D.popAlpha();
                    height = previewH + hueExpandedHeight() * openT;
                }
            } else if (setting instanceof MultiBooleanSetting multiBooleanSetting) {
                renderer2D.text(
                        FontRegistry.SF_MEDIUM,
                        x + 3.0F,
                        renderY + 5.0F,
                        12.0F,
                        setting.name,
                        ColorUtil.replAlpha(-1, 185));
                float startY = renderY + 10.0F;
                float currentX = 0.0F;
                float currentY = 0.0F;
                float spacing = 3.0F;
                float boolHeight = 11.0F;
                float padding = 3.0F;
                float maxWidth = width - 6.0F;

                for (BooleanSetting boolSetting : multiBooleanSetting.settings) {
                    float nameWidth =
                            renderer2D.measureText(FontRegistry.SF_MEDIUM, boolSetting.name, 12.0F)
                                    .width;
                    float boolWidth = nameWidth + padding * 2.0F;
                    if (currentX > 0.0F && currentX + boolWidth > maxWidth) {
                        currentX = 0.0F;
                        currentY += boolHeight + spacing;
                    }

                    float chipX = x + 3.0F + currentX;
                    float chipY = startY + currentY;
                    String animKey = setting.name + "_" + boolSetting.name;
                    boolean isOn = boolSetting.get();
                    Animation2 chipAnim =
                            multiBoolAnimations.computeIfAbsent(
                                    animKey,
                                    k -> {
                                        Animation2 a = new Animation2();
                                        a.setValue(isOn ? 1.0 : 0.0);
                                        return a;
                                    });
                    chipAnim.update();
                    chipAnim.run(isOn ? 1.0 : 0.0, 0.28, Easings.SINE_OUT, true);
                    float anim = (float) chipAnim.getValue();
                    float bgAlpha = mainAlpha * (0.04F + (1.0F - anim) * 0.04F);
                    renderer2D.gradient(
                            chipX,
                            chipY,
                            boolWidth,
                            boolHeight,
                            3.0F,
                            ColorUtil.overCol(
                                    ColorUtil.getColor(0, 15),
                                    ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), 35),
                                    anim),
                            ColorUtil.overCol(
                                    ColorUtil.replAlpha(-1, 0),
                                    ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), 0),
                                    anim),
                            ColorUtil.overCol(
                                    ColorUtil.replAlpha(-1, 0),
                                    ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), 0),
                                    anim),
                            ColorUtil.overCol(
                                    ColorUtil.getColor(0, 15),
                                    ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), 35),
                                    anim));
                    renderer2D.gradientOutline(
                            chipX,
                            chipY,
                            boolWidth,
                            boolHeight,
                            3.0F,
                            ColorUtil.replAlpha(-1, (int) (bgAlpha * 65.0F)),
                            ColorUtil.replAlpha(-1, (int) (bgAlpha * 0.0F)),
                            ColorUtil.replAlpha(-1, (int) (bgAlpha * 0.0F)),
                            ColorUtil.replAlpha(-1, (int) (bgAlpha * 65.0F)),
                            1.0F);
                    int modeColor =
                            ColorUtil.overCol(
                                    ColorUtil.replAlpha(-1, 65),
                                    ColorUtil.replAlpha(
                                            ColorUtil.multBright(
                                                    Renderer2D.ColorUtil.getClientColor(), 0.6F),
                                            175),
                                    anim);
                    renderer2D.text(
                            FontRegistry.SF_MEDIUM,
                            chipX + padding,
                            chipY + 1.0F + 7.0F,
                            12.0F,
                            boolSetting.name,
                            modeColor);
                    currentX += boolWidth + spacing;
                }

                height = 10.0F + currentY + boolHeight + 7.0F;
            } else if (setting instanceof ThemeSetting themeSetting) {
                renderer2D.text(
                        FontRegistry.SF_MEDIUM,
                        x + 3.0F,
                        renderY + 5.0F,
                        12.0F,
                        setting.name,
                        ColorUtil.replAlpha(-1, mainAlpha));
                float boxSize = 10.0F;
                float spacing = 4.0F;
                float currentX = 0.0F;
                float currentY = 0.0F;
                float maxWidth = width - 6.0F;
                Theme selectedTheme = themeSetting.get();

                for (Theme theme : themeSetting.themes) {
                    if (currentX > 0.0F && currentX + boxSize > maxWidth) {
                        currentX = 0.0F;
                        currentY += boxSize + spacing;
                    }

                    float boxX = x + 3.0F + currentX;
                    float boxY = renderY + 10.0F + currentY;
                    boolean isSelected = theme == selectedTheme;
                    Animation2 themeAnim = themeSetting.themeAnimations.get(theme);
                    if (themeAnim != null) {
                        themeAnim.update();
                        themeAnim.run(isSelected ? 1.0 : 0.0, 0.5, Easings.BACK_OUT, true);
                    }

                    if (themeAnim != null) {
                        themeAnim.get();
                    } else {
                        float var153 = isSelected ? 1.0F : 0.0F;
                    }

                    int themeColor = theme.getMain().getRGB();
                    renderer2D.gradient(
                            boxX,
                            boxY,
                            boxSize,
                            boxSize,
                            3.0F,
                            ColorUtil.replAlpha(themeColor, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(themeColor, (int) (255.0F * mainAlpha)),
                            ColorUtil.replAlpha(themeColor, (int) (205.0F * mainAlpha)),
                            ColorUtil.replAlpha(themeColor, (int) (205.0F * mainAlpha)));
                    currentX += boxSize + spacing;
                }

                height = 10.0F + currentY + boxSize + 7.0F;
            }

            renderer2D.popAlpha();
            return height * vis + 1.0F;
        }
    }

    private static void drawBarHandle(
            Renderer2D renderer2D,
            float barX,
            float barY,
            float barW,
            float barH,
            float t,
            float mainAlpha) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        float handleSize = barH + 2.0F;
        float hx = barX + t * barW - handleSize / 2.0F;
        hx = Math.max(barX - 1.0F, Math.min(barX + barW - handleSize + 1.0F, hx));
        float hy = barY + (barH - handleSize) / 2.0F;
        renderer2D.rect(
                hx,
                hy,
                handleSize,
                handleSize,
                handleSize / 2.0F,
                ColorUtil.replAlpha(-1, (int) (255.0F * mainAlpha)));
        renderer2D.rectOutline(
                hx,
                hy,
                handleSize,
                handleSize,
                handleSize / 2.0F,
                ColorUtil.getColor(0, (int) (60.0F * mainAlpha)),
                1.0F);
    }
}
