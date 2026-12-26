package diadlo.ui.gui.themes;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import diadlo.Diadlo;
import diadlo.managers.impl.ClientConfig;
import diadlo.module.impl.misc.ClickGui;
import diadlo.module.impl.visuals.Interface;
import diadlo.ui.gui.Panel;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.elements.impl.ColorElement;
import diadlo.ui.gui.elements.impl.StringElement;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.guihandlers.ColorPickerHandler;
import diadlo.ui.gui.render.BlurUtil;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.GradientUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.render.ScissorUtil;
import diadlo.ui.gui.setting.ColorSetting;
import diadlo.ui.gui.setting.StringSetting;
import diadlo.ui.gui.util.MathUtil;
import diadlo.utils.cfg.ConfigManager;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class ThemeEditor extends Panel {
    public static final EnumMap<ThemeSettings, ColorSetting> colorSettings =
            new EnumMap<>(ThemeSettings.class);
    public static List<StringSetting> stringSettings = new ArrayList<>();
    public static List<StringElement> stringElements = new ArrayList<>();
    private final List<ColorElement> colorPickers = new ArrayList<>();
    private final Map<String, int[]> defaultPresets = new LinkedHashMap<>();
    private final LinkedHashMap<String, int[]> customPresets = new LinkedHashMap<>();
    private final ThemeManager themeManager = new ThemeManager();
    private final float presetCircleRadius = 4.5F;
    private final float presetCircleSpacing = 1.0F;
    private ThemeEditor.ThemePresetContextMenu contextMenu = null;
    private ThemeEditor.ThemePreset currentPreset = null;
    private ThemeEditor.ThemePreset lastPreset = null;
    private final ColorPickerHandler colorPickerHandler;
    float scroll;
    float animatedScroll;
    private final AnimationUtil scrollAnimation = new AnimationUtil(0.0F, 4.5F, Easings.QUART_OUT);
    private final AnimationUtil createAnimation = new AnimationUtil(0.0F, 6.0F, Easings.LINEAR);
    private final Map<String, AnimationUtil> presetTooltipAnimations = new HashMap<>();
    float maxHeight = 0.0F;
    private static String currentActiveTheme = "Имя: Персиковая";

    public ThemeEditor() {
        this.colorPickerHandler = new ColorPickerHandler(Collections.singletonList(this));
        this.loadCustomThemes();
        this.initDefaultPresets();
        this.initThemeSettings();
        this.loadCurrentThemeFromConfig();
    }

    private void initThemeSettings() {
        stringSettings.clear();
        stringElements.clear();
        this.colorPickers.clear();
        StringSetting nameSetting = new StringSetting("Название");
        stringSettings.add(nameSetting);
        stringElements.add(new StringElement(nameSetting));

        for (ColorSetting colorSetting : colorSettings.values()) {
            colorSetting.setOnChange(this::updateAndSavePreset);
        }

        for (ThemeSettings setting : ThemeSettings.values()) {
            this.colorPickers.add(new ColorElement(colorSettings.get(setting)));
        }
    }

    private void updateAndSavePreset() {
        if (this.currentPreset != null && this.currentPreset.isCustom()) {
            int[] updatedColors = new int[colorSettings.size()];
            ThemeSettings[] settings = ThemeSettings.values();

            for (int i = 0; i < settings.length; i++) {
                updatedColors[i] = colorSettings.get(settings[i]).get();
            }

            String creator = "DiadloUser";
            this.currentPreset =
                    new ThemeEditor.ThemePreset(
                            this.currentPreset.getName(), updatedColors, creator, true);
            this.customPresets.put(this.currentPreset.getName(), updatedColors);
            this.themeManager.saveTheme(
                    this.currentPreset.getName().replace("Имя: ", ""), this.currentPreset, creator);
        }
    }

    public static int getColor(ThemeSettings setting) {
        if (ClickGui.detailedThemeColors.get()) {
            ColorSetting chosen = colorSettings.get(setting);
            if (chosen != null) return chosen.get();
        }
        if (Interface.themeColor != null) {
            int themeRgb = Interface.themeColor.getRGB() & 16777215;
            int fullThemeColor = 0xFF000000 | themeRgb;
            boolean inTheme =
                    Interface.interfaceInThemeColor != null
                            && Interface.interfaceInThemeColor.get();
            if (inTheme) {
                int r = themeRgb >> 16 & 0xFF;
                int g = themeRgb >> 8 & 0xFF;
                int b = themeRgb & 0xFF;
                int darkBgRgb;
                int sliderWindowRgb;
                int tooltipBgRgb;
                int buttonInactiveRgb;
                int fieldInactiveRgb;
                if (r == 168 && g == 249 && b == 156) {
                    darkBgRgb = 597254;
                    sliderWindowRgb = 4473936;
                    tooltipBgRgb = 66322;
                    buttonInactiveRgb = 2696999;
                    fieldInactiveRgb = 5395613;
                } else {
                    float[] hsb = Color.RGBtoHSB(r, g, b, null);
                    float hue = hsb[0];
                    darkBgRgb = Color.HSBtoRGB(hue, 0.75F, 0.11F) & 16777215;
                    sliderWindowRgb = Color.HSBtoRGB(hue, 0.15F, 0.31F) & 16777215;
                    tooltipBgRgb = Color.HSBtoRGB(hue, 0.85F, 0.07F) & 16777215;
                    buttonInactiveRgb = Color.HSBtoRGB(hue, 0.08F, 0.16F) & 16777215;
                    fieldInactiveRgb = Color.HSBtoRGB(hue, 0.2F, 0.25F) & 16777215;
                }

                switch (setting) {
                    case MAIN:
                    case WINDOW_BG:
                        return 2130706432 | darkBgRgb;
                    case MODULE_VISUAL:
                    case SLIDER:
                    case BUTTON:
                    case SCROLL_BAR:
                    case LOGO:
                    case HUD_ICONS:
                        return fullThemeColor;
                    case OUTLINE:
                        return 687865856 | themeRgb;
                    case FIELD:
                        return -905969664 | themeRgb;
                    case SLIDER_WINDOW:
                        return 469762048 | sliderWindowRgb;
                    case BUTTON_INACTIVE:
                        return 1627389952 | buttonInactiveRgb;
                    case FIELD_INACTIVE:
                        return 218103808 | fieldInactiveRgb;
                    case TOOLTIP_BG:
                        return -1358954496 | tooltipBgRgb;
                    case TEXT:
                    case TEXT_INACTIVE:
                        return -1392508929;
                    case HEADER:
                        return -2894893;
                    case WINDOW_TEXT:
                    case LOGO_TEXT:
                        return -1840657;
                    case TOOLTIP:
                        return -2628353;
                    case PREMIUM:
                        return -1965562625;
                    case INDICATOR:
                    case SLIDER_CIRCLE:
                        return -1;
                    case INDICATOR_INACTIVE:
                        return -6466990;
                    case SEPARATOR:
                        return 16777215;
                }
            } else {
                switch (setting) {
                    case MAIN:
                    case WINDOW_BG:
                        return -770173159;
                    case MODULE_VISUAL:
                    case SLIDER:
                    case BUTTON:
                    case SCROLL_BAR:
                    case LOGO:
                    case HUD_ICONS:
                        return fullThemeColor;
                    case OUTLINE:
                        return 687865856 | themeRgb;
                    case FIELD:
                        return -905969664 | themeRgb;
                    case SLIDER_WINDOW:
                        return 474235984;
                    case BUTTON_INACTIVE:
                    case FIELD_INACTIVE:
                    case TOOLTIP_BG:
                    case TEXT:
                    case TEXT_INACTIVE:
                    case HEADER:
                    case WINDOW_TEXT:
                    case LOGO_TEXT:
                    case TOOLTIP:
                    default:
                        break;
                    case PREMIUM:
                        return -1965562625;
                    case INDICATOR:
                        return -1;
                }
            }
        }

        boolean inTheme =
                Interface.interfaceInThemeColor != null && Interface.interfaceInThemeColor.get();
        if (inTheme || setting != ThemeSettings.WINDOW_BG && setting != ThemeSettings.MAIN) {
            ColorSetting cs = colorSettings.get(setting);
            return cs != null ? cs.get() : -1;
        } else {
            return -770173159;
        }
    }

    public static int getRawColor(ThemeSettings setting) {
        ColorSetting cs = colorSettings.get(setting);
        return cs != null ? cs.get() : -1;
    }

    public static float getAlpha(ThemeSettings setting) {
        int color = getColor(setting);
        return color >> 24 & 0xFF;
    }

    public static void setColor(ThemeSettings setting, int color) {
        ColorSetting cs = colorSettings.get(setting);
        if (cs != null) {
            cs.set(color);
        }

        if (setting == ThemeSettings.MODULE_VISUAL && Interface.themeColor != null) {
            Interface.themeColor.setColor(new Color(color, true));
        }
    }

    public static String getCurrentActiveTheme() {
        return currentActiveTheme;
    }

    private void initDefaultPresets() {
        this.defaultPresets.clear();
        this.defaultPresets.putAll(DefaultThemePresets.getDefaultPresets());
        String presetToUse = currentActiveTheme;
        int[] colors = findPresetColors(presetToUse);
        boolean isCustom = false;
        if (colors == null) {
            if (!this.defaultPresets.isEmpty()) {
                Entry<String, int[]> first = this.defaultPresets.entrySet().iterator().next();
                presetToUse = first.getKey();
                colors = first.getValue();
            }
        } else {
            isCustom = this.customPresets.containsKey(presetToUse);
        }

        this.currentPreset = new ThemeEditor.ThemePreset(presetToUse, colors, "Diadlo client", isCustom);
        currentActiveTheme = presetToUse;
    }

    private void renderpreset(MatrixStack stack, float mouseX, float mouseY) {
        float startY = this.y + this.height - 20.5F;
        float startX = this.x + 6.0F;
        int index = 0;
        index =
                this.renderPresetList(
                        stack, mouseX, mouseY, this.defaultPresets, index, startX, startY);
        this.renderPresetList(stack, mouseX, mouseY, this.customPresets, index, startX, startY);
    }

    private int renderPresetList(
            MatrixStack stack,
            float mouseX,
            float mouseY,
            Map<String, int[]> presets,
            int startIndex,
            float startX,
            float startY) {
        for (Entry<String, int[]> preset : presets.entrySet()) {
            if (startIndex >= 11) {
                break;
            }

            float circleX = startX + 10.0F * (startIndex % 11) + 4.0F;
            float circleY = this.getY() + 40.0F + (startIndex >= 11 ? 10.0F : 0.0F) - 8.0F;
            boolean hovered =
                    MathUtil.isHovered(mouseX, mouseY, circleX - 4.5F, circleY - 4.5F, 9.0F, 9.0F);
            float selectedCircleRadius = 2.5F;
            int color = preset.getValue()[ThemeSettings.LOGO.ordinal()];
            if (preset.getKey().equals(currentActiveTheme)) {
                color = ColorUtil.getColor(255, 255, 255);
            }

            RenderUtil.drawCircle(
                    circleX + 0.5F,
                    circleY + 0.5F,
                    selectedCircleRadius,
                    preset.getValue()[ThemeSettings.LOGO.ordinal()]);
            RenderUtil.drawCircleOutline(
                    circleX + 0.5F, circleY + 0.5F, selectedCircleRadius + 1.5F, color, 1.0F);
            AnimationUtil anim =
                    this.presetTooltipAnimations.computeIfAbsent(
                            preset.getKey(), key -> new AnimationUtil(0.0F, 15.0F, Easings.LINEAR));
            anim.update(hovered ? 1.0F : 0.0F);
            float tooltipAlpha = anim.getValue();
            if (tooltipAlpha > 0.0F) {
                String name = preset.getKey();
                String author = presets == this.defaultPresets ? "diadlo" : "User";
                float nameWidth = Fonts.sf_regular[12].getWidth(name);
                float authorWidth = Fonts.sf_regular[12].getWidth("Автор: " + author);
                float textWidth = Math.max(nameWidth, authorWidth);
                float tooltipX = circleX - 4.5F + 2.0F;
                float tooltipY = circleY - 4.5F - 12.0F - 4.0F;
                BlurUtil.drawBlurredRoundedRectangle(
                        tooltipX - 2.0F,
                        tooltipY - 4.0F,
                        textWidth + 4.0F,
                        16.0F,
                        2.0F,
                        getColor(ThemeSettings.TOOLTIP_BG),
                        tooltipAlpha);
                int textColorWithAlpha =
                        ColorUtil.applyOpacity(
                                getColor(ThemeSettings.TEXT), (int) (tooltipAlpha * 255.0F));
                Fonts.sf_regular[12].drawString(
                        stack, name, tooltipX, tooltipY - 0.5F, textColorWithAlpha);
                Fonts.sf_regular[12].drawString(
                        stack, "Автор: " + author, tooltipX, tooltipY + 6.5F, textColorWithAlpha);
            }

            startIndex++;
        }

        return startIndex;
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float alpha) {
        this.scrollAnimation.update(this.scroll);
        this.animatedScroll = this.scrollAnimation.getValue();
        if (this.createAnimation.getTarget() == 1.0F && this.createAnimation.isDone()) {
            this.createAnimation.update(0.0F);
        }

        if (!this.createAnimation.isDone()) {
            this.createAnimation.update(this.createAnimation.getTarget());
        }

        float contentHeight = this.getHeight() - 62.0F;
        if (this.maxHeight > contentHeight) {
            this.scroll = MathHelper.clamp(this.scroll, -this.maxHeight + contentHeight, 0.0F);
            this.animatedScroll =
                    MathHelper.clamp(this.animatedScroll, -this.maxHeight + contentHeight, 0.0F);
        } else {
            this.scroll = this.animatedScroll = 0.0F;
        }

        BlurUtil.drawBlurredRoundedRectangle(
                this.x,
                this.y + 4.0F,
                this.getWidth(),
                this.getHeight() - 4.0F,
                8.0F,
                getColor(ThemeSettings.MAIN),
                alpha);
        RenderUtil.drawOutlineRectangle(
                this.x,
                this.y + 4.0F,
                this.getWidth(),
                this.getHeight() - 4.0F,
                8.0F,
                getColor(ThemeSettings.OUTLINE),
                getAlpha(ThemeSettings.OUTLINE) / 255.0F * alpha);
        Text gradientText =
                GradientUtil.gradient(
                        "V",
                        ColorUtil.gradientInterface(90),
                        getColor(ThemeSettings.LOGO),
                        70,
                        45.0F);
        Fonts.sf_medium[19].drawString(
                stack,
                "Themes",
                this.getX() + 8.0F,
                this.getY() + 12.0F + 1.0F,
                getColor(ThemeSettings.HEADER));
        Fonts.stal_icons[24].drawText(
                stack,
                gradientText,
                this.getX() + this.getWidth() - 17.0F,
                this.getY() + 14.5F,
                -1);

        for (StringElement stringElement : stringElements) {
            stringElement.setX(this.x + 1.0F);
            stringElement.setY(this.y + 36.0F);
            stringElement.setWidth(this.getWidth() - 24.0F);
            stringElement.render(stack, mouseX, mouseY, alpha);
        }

        float buttonX = this.x + 80.0F;
        float buttonY = this.y + 36.0F + 4.0F;
        float buttonWidth = 35.0F;
        float buttonHeight = 13.0F;
        float createAnim = this.createAnimation.getValue();
        int createBg =
                ColorUtil.interpolate(
                        getColor(ThemeSettings.BUTTON),
                        getColor(ThemeSettings.BUTTON_INACTIVE),
                        createAnim);
        int createTextColor =
                ColorUtil.interpolate(
                        getColor(ThemeSettings.TEXT),
                        getColor(ThemeSettings.TEXT_INACTIVE),
                        createAnim);
        RenderUtil.drawRoundedRectangle(
                buttonX, buttonY, buttonWidth, buttonHeight, 2.0F, createBg);
        RenderUtil.drawOutlineRectangle(
                buttonX,
                buttonY,
                buttonWidth,
                buttonHeight,
                2.5F,
                getColor(ThemeSettings.OUTLINE),
                getAlpha(ThemeSettings.OUTLINE) / 255.0F * alpha);
        float textX = buttonX + (buttonWidth - Fonts.sf_regular[12].getWidth("Создать")) / 2.0F;
        float textY = buttonY + 5.5F;
        Fonts.sf_regular[12].drawString(stack, "Создать", textX, textY, createTextColor);
        float pickerY = this.y + 60.0F;
        ScissorUtil.start(this.x, this.y + 55.0F, this.getWidth(), this.getHeight() - 57.0F);

        for (ColorElement colorPicker : this.colorPickers) {
            colorPicker.setX(this.x + 2.5F);
            colorPicker.setY(pickerY + this.animatedScroll);
            colorPicker.setWidth(this.getWidth() - 5.0F);
            colorPicker.render(stack, mouseX, mouseY, alpha);
            pickerY += colorPicker.getHeight();
        }

        this.maxHeight = pickerY - (this.y + 60.0F);
        ScissorUtil.end();
        this.renderpreset(stack, mouseX, mouseY);
        this.colorPickerHandler.render(stack, (int) mouseX, (int) mouseY);
        if (this.contextMenu != null) {
            this.contextMenu.render(stack);
            if (this.contextMenu.isClosed()) {
                this.contextMenu = null;
            }
        }
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        if (!this.colorPickerHandler.handleMouseClicked(mouseX, mouseY, button)) {
            for (StringElement stringElement : stringElements) {
                stringElement.mouseClicked(mouseX, mouseY, button);
            }

            if (this.contextMenu != null) {
                if (button == 0) {
                    float menuX = this.contextMenu.getX();
                    float menuY = this.contextMenu.getY() + 4.0F;
                    float menuW = this.contextMenu.getWidth();
                    float menuH = this.contextMenu.getHeight();
                    float halfH = menuH / 2.0F;
                    if (MathUtil.isHovered(mouseX, mouseY, menuX, menuY, menuW, halfH)) {
                        String presetName =
                                this.getPresetNameByIndex(this.contextMenu.getPresetIndex());
                        if (presetName != null && this.customPresets.containsKey(presetName)) {
                            this.themeManager.deleteTheme(presetName.replace("Имя: ", ""));
                            this.customPresets.remove(presetName);
                            if (this.currentPreset != null
                                    && this.currentPreset.getName().equals(presetName)) {
                                List<Entry<String, int[]>> allPresets =
                                        new ArrayList<>(this.defaultPresets.entrySet());
                                allPresets.addAll(this.customPresets.entrySet());
                                int removedIndex = this.contextMenu.getPresetIndex();
                                int fallbackIndex = Math.max(0, removedIndex - 1);
                                Entry<String, int[]> fallback = allPresets.get(fallbackIndex);
                                this.applyPreset(
                                        fallback.getValue(),
                                        fallback.getKey(),
                                        this.customPresets.containsKey(fallback.getKey()));
                            }
                        }
                    }

                    this.contextMenu.close();
                    return;
                }

                if (button == 1) {
                    this.contextMenu.close();
                    return;
                }
            }

            if (MathUtil.isHovered(mouseX, mouseY, this.x + 80.0F, this.y + 40.0F, 35.0F, 13.0F)
                    && button == 0) {
                if (!this.createAnimation.isAlive()) {
                    String themeName = stringSettings.get(0).get();
                    if (themeName != null && !themeName.trim().isEmpty()) {
                        this.createAnimation.setValue(0.0F);
                        this.createAnimation.update(1.0F);
                        this.saveCustomTheme();
                    }
                }
            } else {
                int index = 0;
                List<Entry<String, int[]>> allPresets = new ArrayList<>();
                allPresets.addAll(this.defaultPresets.entrySet());
                allPresets.addAll(this.customPresets.entrySet());

                for (Entry<String, int[]> preset : allPresets) {
                    if (index >= 22) {
                        break;
                    }

                    float circleX = this.x + 6.0F + 10.0F * (index % 11) + 4.0F;
                    float circleY = this.getY() + 40.5F + (index >= 11 ? 10.0F : 0.0F) - 9.0F;
                    if (MathUtil.isHovered(
                            mouseX, mouseY, circleX - 4.5F, circleY - 4.5F, 9.0F, 9.0F)) {
                        boolean isCustom = this.customPresets.containsKey(preset.getKey());
                        if (button == 0) {
                            this.applyPreset(preset.getValue(), preset.getKey(), isCustom);
                            if (this.contextMenu != null) {
                                this.contextMenu.close();
                            }
                        } else if (button == 1 && isCustom) {
                            this.contextMenu =
                                    new ThemeEditor.ThemePresetContextMenu(
                                            circleX + 2.0F,
                                            circleY - 4.5F - 1.0F,
                                            52.0F,
                                            28.0F,
                                            index);
                        }

                        return;
                    }

                    index++;
                }
            }
        }
    }

    private String getPresetNameByIndex(int index) {
        List<Entry<String, int[]>> allPresets = new ArrayList<>();
        allPresets.addAll(this.defaultPresets.entrySet());
        allPresets.addAll(this.customPresets.entrySet());
        return index >= 0 && index < allPresets.size() ? allPresets.get(index).getKey() : null;
    }

    private void saveCustomTheme() {
        if (this.defaultPresets.size() + this.customPresets.size() < 22) {
            String themeName = stringSettings.get(0).get();
            if (themeName != null && !themeName.trim().isEmpty()) {
                String fullThemeName = "Имя: " + themeName;
                if (!this.defaultPresets.containsKey(fullThemeName)
                        && !this.customPresets.containsKey(fullThemeName)) {
                    String creator = "User";
                    int[] colors = new int[ThemeSettings.values().length];
                    ThemeSettings[] settings = ThemeSettings.values();

                    for (int i = 0; i < settings.length; i++) {
                        colors[i] = colorSettings.get(settings[i]).get();
                    }

                    this.lastPreset = this.currentPreset;
                    this.currentPreset =
                            new ThemeEditor.ThemePreset(fullThemeName, colors, creator, true);
                    this.customPresets.put(fullThemeName, colors);
                    this.themeManager.saveTheme(themeName, this.currentPreset, creator);
                    currentActiveTheme = fullThemeName;
                    ClientConfig.getInstance().onThemeApplied(fullThemeName);
                    stringSettings.get(0).setValue("");
                    stringElements.get(0).clearText();
                }
            }
        }
    }

    public static int[] findPresetColors(String name) {
        if (name != null && !name.trim().isEmpty()) {
            String trimmed = name.trim();
            String clean = trimmed;
            if (trimmed.startsWith("Имя: ")) {
                clean = trimmed.substring(5).trim();
            } else if (trimmed.contains(": ")) {
                clean = trimmed.substring(trimmed.indexOf(": ") + 2).trim();
            }

            String withPrefix = "Имя: " + clean;
            Map<String, int[]> def = DefaultThemePresets.getDefaultPresets();
            if (def.containsKey(trimmed)) {
                return def.get(trimmed);
            } else if (def.containsKey(withPrefix)) {
                return def.get(withPrefix);
            } else if (def.containsKey(clean)) {
                return def.get(clean);
            } else {
                for (Entry<String, int[]> entry : def.entrySet()) {
                    String k = entry.getKey();
                    if (k.equalsIgnoreCase(withPrefix)
                            || k.equalsIgnoreCase(clean)
                            || k.endsWith(" " + clean)
                            || k.endsWith(": " + clean)) {
                        return entry.getValue();
                    }
                }

                ThemeManager tm = new ThemeManager();
                ThemeManager.Theme customTheme = tm.loadTheme(clean);
                if (customTheme != null && customTheme.getPresetColors() != null) {
                    return customTheme.getPresetColors();
                } else {
                    if (!clean.equals(trimmed)) {
                        customTheme = tm.loadTheme(trimmed);
                        if (customTheme != null && customTheme.getPresetColors() != null) {
                            return customTheme.getPresetColors();
                        }
                    }

                    return null;
                }
            }
        } else {
            return null;
        }
    }

    public void applyPreset(int[] colors, String presetName, boolean isCustom) {
        if (colors != null) {
            this.lastPreset = this.currentPreset;
            ThemeSettings[] settings = ThemeSettings.values();

            for (int i = 0; i < Math.min(colors.length, settings.length); i++) {
                ColorSetting colorSetting = colorSettings.get(settings[i]);
                if (colorSetting != null) {
                    Runnable originalCallback = colorSetting.getOnChange();
                    colorSetting.setOnChange(null);
                    colorSetting.set(colors[i]);
                    colorSetting.setOnChange(originalCallback);
                }
            }

            if (colors.length > ThemeSettings.MODULE_VISUAL.ordinal()
                    && Interface.themeColor != null) {
                Interface.themeColor.setColor(
                        new Color(colors[ThemeSettings.MODULE_VISUAL.ordinal()], true));
            }

            String clean = presetName != null ? presetName.trim() : "";
            if (clean.contains(": ")) {
                clean = clean.substring(clean.indexOf(": ") + 2).trim();
            }

            String canonicalName = clean.isEmpty() ? "Имя: Персиковая" : "Имя: " + clean;
            this.currentPreset =
                    new ThemeEditor.ThemePreset(canonicalName, colors, "User", isCustom);
            currentActiveTheme = canonicalName;
            ClientConfig.getInstance().onThemeApplied(canonicalName);

            try {
                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                    String last = ConfigManager.getLastLoadedConfig();
                    if (last == null || last.isEmpty()) {
                        last = ClientConfig.getInstance().getSelectedConfig();
                    }

                    if (last != null && !last.isEmpty()) {
                        Diadlo.get.configManager.saveConfig(last);
                    }
                }
            } catch (Throwable var8) {
            }

            this.colorPickerHandler.closeAllPickers();
        }
    }

    public static void applyPreset(String presetName) {
        if (presetName != null && !presetName.trim().isEmpty()) {
            int[] colors = findPresetColors(presetName);
            if (colors != null) {
                String clean = presetName.trim();
                if (clean.contains(": ")) {
                    clean = clean.substring(clean.indexOf(": ") + 2).trim();
                }

                String canonicalName = "Имя: " + clean;
                currentActiveTheme = canonicalName;
                ClientConfig.getInstance().onThemeApplied(canonicalName);
                ThemeSettings[] settings = ThemeSettings.values();

                for (int i = 0; i < Math.min(colors.length, settings.length); i++) {
                    ColorSetting colorSetting = colorSettings.get(settings[i]);
                    if (colorSetting != null) {
                        Runnable originalCallback = colorSetting.getOnChange();
                        colorSetting.setOnChange(null);
                        colorSetting.set(colors[i]);
                        colorSetting.setOnChange(originalCallback);
                    }
                }

                if (colors.length > ThemeSettings.MODULE_VISUAL.ordinal()
                        && Interface.themeColor != null) {
                    Interface.themeColor.setColor(
                            new Color(colors[ThemeSettings.MODULE_VISUAL.ordinal()], true));
                }
            }
        }
    }

    public static void applyPresetDirect(int[] colors, String presetName, boolean isCustom) {
        if (colors != null) {
            String clean = presetName != null ? presetName.trim() : "";
            if (clean.contains(": ")) {
                clean = clean.substring(clean.indexOf(": ") + 2).trim();
            }

            String canonicalName = clean.isEmpty() ? "Имя: Персиковая" : "Имя: " + clean;
            currentActiveTheme = canonicalName;
            ThemeSettings[] settings = ThemeSettings.values();

            for (int i = 0; i < Math.min(colors.length, settings.length); i++) {
                ColorSetting colorSetting = colorSettings.get(settings[i]);
                if (colorSetting != null) {
                    Runnable originalCallback = colorSetting.getOnChange();
                    colorSetting.setOnChange(null);
                    colorSetting.set(colors[i]);
                    colorSetting.setOnChange(originalCallback);
                }
            }

            if (colors.length > ThemeSettings.MODULE_VISUAL.ordinal()
                    && Interface.themeColor != null) {
                Interface.themeColor.setColor(
                        new Color(colors[ThemeSettings.MODULE_VISUAL.ordinal()], true));
            }
        }
    }

    private void loadCustomThemes() {
        this.customPresets.clear();

        try {
            this.themeManager
                    .getThemeNames()
                    .forEach(
                            name -> {
                                ThemeManager.Theme theme = this.themeManager.loadTheme(name);
                                if (theme != null && theme.getPresetColors() != null) {
                                    String presetName = theme.getPresetName();
                                    if (presetName == null || presetName.trim().isEmpty()) {
                                        presetName = "Имя: " + name;
                                    } else if (presetName.contains(": ")) {
                                        presetName =
                                                "Имя: "
                                                        + presetName
                                                                .substring(
                                                                        presetName.indexOf(": ")
                                                                                + 2)
                                                                .trim();
                                    } else {
                                        presetName = "Имя: " + presetName.trim();
                                    }

                                    this.customPresets.put(presetName, theme.getPresetColors());
                                }
                            });
        } catch (Exception var2) {
            System.err.println("[ThemeEditor] Error loading custom themes: " + var2.getMessage());
        }
    }

    private void loadCurrentThemeFromConfig() {
        try {
            ClientConfig clientConfig = ClientConfig.getInstance();
            if (clientConfig != null) {
                String savedTheme = clientConfig.getSelectedTheme();
                if (savedTheme != null && !savedTheme.trim().isEmpty()) {
                    int[] colors = findPresetColors(savedTheme);
                    if (colors != null) {
                        boolean isCustom =
                                this.customPresets.containsKey(savedTheme)
                                        || !this.defaultPresets.containsKey(savedTheme);
                        this.applyPreset(colors, savedTheme, isCustom);
                    }
                }
            }
        } catch (Exception var5) {
            System.err.println("[ThemeEditor] Error loading current theme: " + var5.getMessage());
        }
    }

    public List<ColorElement> getColorPickers() {
        return this.colorPickers;
    }

    public ThemeEditor.ThemePreset getCurrentPreset() {
        return this.currentPreset;
    }

    @Override
    public void mouseReleased(float mouseX, float mouseY, int button) {
        for (ColorElement colorPicker : this.colorPickers) {
            if (colorPicker.getColorPicker().isColorPickMode()) {
                colorPicker.getColorPicker().mouseReleased();
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (MathUtil.isHovered(
                (float) mouseX,
                (float) mouseY,
                this.getX(),
                this.getY(),
                this.getWidth(),
                this.getHeight())) {
            float contentHeight = this.getHeight() - 62.0F;
            boolean canScroll = this.maxHeight > contentHeight;
            float previousScroll = this.scroll;
            this.scroll += (float) (delta * 28.0);
            this.scroll = MathHelper.clamp(this.scroll, -this.maxHeight + contentHeight, 0.0F);
            if (canScroll && this.scroll != previousScroll) {
                this.colorPickerHandler.closeAllPickers();
            }

            return this.scroll != previousScroll;
        } else {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
    }

    @Override
    public float getScroll() {
        return this.scroll;
    }

    @Override
    public void setScroll(float scroll) {
        this.scroll = scroll;
        super.setScroll(scroll);
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        for (StringElement stringElement : stringElements) {
            stringElement.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public void charTyped(char codePoint, int modifiers) {
        for (StringElement stringElement : stringElements) {
            stringElement.charTyped(codePoint, modifiers);
        }
    }

    public void clearContextMenu() {
        this.contextMenu = null;
    }

    static {
        for (ThemeSettings setting : ThemeSettings.values()) {
            colorSettings.put(setting, new ColorSetting(setting.getDisplayName(), true, -1));
        }

        Map<String, int[]> def = DefaultThemePresets.getDefaultPresets();
        if (!def.isEmpty()) {
            Entry<String, int[]> first = def.entrySet().iterator().next();
            currentActiveTheme = first.getKey();
            int[] colors = first.getValue();
            ThemeSettings[] settings = ThemeSettings.values();

            for (int i = 0; i < Math.min(colors.length, settings.length); i++) {
                colorSettings.get(settings[i]).set(colors[i]);
            }
        }
    }

    public static class ThemePreset {
        private final String name;
        private final int[] colors;
        private final String creator;
        private final boolean isCustom;

        public ThemePreset(String name, int[] colors, String creator, boolean isCustom) {
            this.name = name;
            this.colors = colors;
            this.creator = creator != null ? creator : "Unknown";
            this.isCustom = isCustom;
        }

        public String getName() {
            return this.name;
        }

        public int[] getColors() {
            return this.colors;
        }

        public String getCreator() {
            return this.creator;
        }

        public boolean isCustom() {
            return this.isCustom;
        }
    }

    private static class ThemePresetContextMenu {
        private final float x;
        private final float y;
        private final float width;
        private final float height;
        private final int presetIndex;
        private final AnimationUtil scaleAnimation;
        private boolean isClosing;
        private static final Identifier BIN_ICON = Identifier.of("diadlo", "icons/gui/bin.png");
        private static final Identifier COPY_ICON = Identifier.of("diadlo", "icons/gui/copy.png");

        public ThemePresetContextMenu(
                float x, float y, float width, float height, int presetIndex) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.presetIndex = presetIndex;
            this.scaleAnimation = new AnimationUtil(0.0F, 1.1F, Easings.LINEAR);
            this.isClosing = false;
        }

        public float getX() {
            return this.x;
        }

        public float getY() {
            return this.y;
        }

        public float getWidth() {
            return this.width;
        }

        public float getHeight() {
            return this.height;
        }

        public int getPresetIndex() {
            return this.presetIndex;
        }

        public void render(MatrixStack stack) {
            this.scaleAnimation.setSpeed(10.0F);
            this.scaleAnimation.update(this.isClosing ? 0.0F : 1.0F);
            RenderUtil.scaleStart(
                    this.x + this.width / 2.0F,
                    this.y + 4.0F + this.height / 2.0F,
                    this.scaleAnimation.getValue());
            BlurUtil.drawBlurredRoundedRectangle(
                    this.x,
                    this.y + 4.0F,
                    this.width,
                    this.height,
                    4.0F,
                    ThemeEditor.getColor(ThemeSettings.MAIN),
                    1.0F);
            float textX = this.x + 13.0F;
            RenderUtil.drawImage2D(
                    BIN_ICON,
                    this.x + 3.0F,
                    this.y + 7.5F,
                    8.0F,
                    8.0F,
                    ThemeEditor.getColor(ThemeSettings.TEXT));
            Fonts.sf_semibold[12].drawString(
                    stack,
                    "Удалить",
                    textX - 0.5F,
                    this.y + 10.5F,
                    ThemeEditor.getColor(ThemeSettings.TEXT));
            RenderUtil.drawRoundedRectangle(
                    this.x + 2.0F,
                    this.y + 17.5F,
                    48.0F,
                    1.0F,
                    1.5F,
                    ThemeEditor.getColor(ThemeSettings.SEPARATOR));
            RenderUtil.drawImage2D(
                    COPY_ICON,
                    this.x + 3.5F,
                    this.y + 20.5F,
                    8.0F,
                    8.0F,
                    ThemeEditor.getColor(ThemeSettings.TEXT));
            Fonts.sf_semibold[12].drawString(
                    stack,
                    "Копировать",
                    textX,
                    this.y + 23.5F,
                    ThemeEditor.getColor(ThemeSettings.TEXT));
            RenderUtil.scaleEnd();
        }

        public void close() {
            if (!this.isClosing) {
                this.isClosing = true;
                this.scaleAnimation.update(0.0F);
            }
        }

        public boolean isClosed() {
            return this.isClosing && this.scaleAnimation.isDone();
        }
    }
}
