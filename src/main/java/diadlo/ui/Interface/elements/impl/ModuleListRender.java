package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.Text;

import diadlo.Diadlo;
import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.api.Category;
import diadlo.module.api.Module;
import diadlo.module.api.setting.Setting;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class ModuleListRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    public static ModeSetting colorMode = new ModeSetting("Режим цвета", "Тема", "Тема", "Радуга");
    public static ModeSetting gradientMode =
            new ModeSetting("Тип градиента", "Прямое", "Прямое", "Сверху вниз", "Снизу вверх");
    public static BooleanSetting catCombat = new BooleanSetting("Бой", true);
    public static BooleanSetting catMovement = new BooleanSetting("Движение", true);
    public static BooleanSetting catVisuals = new BooleanSetting("Визуалы", true);
    public static BooleanSetting catPlayer = new BooleanSetting("Игрок", true);
    public static BooleanSetting catMisc = new BooleanSetting("Разное", true);
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private final Map<String, AnimationUtil> itemAlphaAnims = new HashMap<>();
    private final Map<String, AnimationUtil> yAnim = new HashMap<>();
    private final AnimationUtil widthAnimation = new AnimationUtil(0.0F, 15.0F);
    private final AnimationUtil heightAnimation = new AnimationUtil(0.0F, 15.0F);
    private static final float LINE_HEIGHT = 10.0F;
    private static final float FONT_SIZE_IDX = 13.0F;
    private static final float SUFFIX_IDX = 11.0F;
    private static final float PADDING_X = 4.0F;
    public static final int[] LIGHT_RAINBOW_PALETTE =
            new int[] {
                -37238, -24994, -1435, -5701792, -10616922, -10556673, -8608257, -5014785, -34072
            };

    public ModuleListRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(80.0F);
        dragging.setHeight(20.0F);
    }

    @Override
    public void render(EventScreen event) {
        Object ms = event.drawContext().getMatrices();
        float posX = this.dragging.getX();
        float posY = this.dragging.getY();
        List<Module> activeModules = this.getActiveModules();
        activeModules.sort((m1, m2) -> Float.compare(this.lineWidth(m2), this.lineWidth(m1)));
        this.alphaAnimation.update(
                !(mc.currentScreen instanceof ChatScreen) && activeModules.isEmpty() ? 0.0F : 1.0F);
        float globalAlpha = this.alphaAnimation.getValue();
        if (!(globalAlpha <= 0.01F)) {
            float screenWidth = mc.getWindow().getScaledWidth();
            boolean isRightSide = posX + 50.0F > screenWidth / 2.0F;
            List<String> toRemove = new ArrayList<>();

            for (Module mod : activeModules) {
                this.itemAlphaAnims
                        .computeIfAbsent(mod.name, k -> new AnimationUtil(0.0F, 10.0F))
                        .update(1.0F);
                this.yAnim.putIfAbsent(
                        mod.name, new AnimationUtil(activeModules.indexOf(mod) * 10.0F, 15.0F));
            }

            for (Entry<String, AnimationUtil> entry : this.itemAlphaAnims.entrySet()) {
                if (activeModules.stream().noneMatch(m -> m.name.equals(entry.getKey()))) {
                    entry.getValue().update(0.0F);
                    if (entry.getValue().isDone()) {
                        toRemove.add(entry.getKey());
                    }
                }
            }

            toRemove.forEach(this.itemAlphaAnims::remove);
            toRemove.forEach(this.yAnim::remove);
            float maxLineWidth = 0.0F;
            List<Module> renderList = new ArrayList<>();

            for (Entry<String, AnimationUtil> entryx : this.itemAlphaAnims.entrySet()) {
                if (entryx.getValue().getValue() > 0.01F) {
                    Module mod = this.findModule(entryx.getKey());
                    if (mod != null && !renderList.contains(mod)) {
                        renderList.add(mod);
                        float w = this.lineWidth(mod);
                        if (w > maxLineWidth) {
                            maxLineWidth = w;
                        }
                    }
                }
            }

            renderList.sort((m1, m2) -> Float.compare(this.lineWidth(m2), this.lineWidth(m1)));
            float targetWidth = maxLineWidth + 8.0F;
            float targetHeight = activeModules.size() * 10.0F;
            this.widthAnimation.update(targetWidth);
            this.heightAnimation.update(targetHeight);
            this.dragging.setWidth(this.widthAnimation.getValue());
            this.dragging.setHeight(this.heightAnimation.getValue());

            for (int i = 0; i < renderList.size(); i++) {
                Module mod = renderList.get(i);
                AnimationUtil yAn = this.yAnim.get(mod.name);
                if (yAn != null) {
                    int activeIndex = activeModules.indexOf(mod);
                    if (activeIndex != -1) {
                        yAn.update(activeIndex * 10.0F);
                    }
                }
            }

            int index = 0;

            for (Module mod : renderList) {
                AnimationUtil anim = this.itemAlphaAnims.get(mod.name);
                AnimationUtil yAn = this.yAnim.get(mod.name);
                if (anim != null && yAn != null) {
                    float itemAlpha = globalAlpha * anim.getValue();
                    if (!(itemAlpha <= 0.01F)) {
                        float currentY = posY + yAn.getValue();
                        String suffix = this.getModeSuffix(mod);
                        float nameWidth = Fonts.sf_bold[13].getWidth(mod.name);
                        float suffixWidth =
                                suffix.isEmpty() ? 0.0F : Fonts.sf_bold[11].getWidth(" " + suffix);
                        float itemContentWidth = nameWidth + suffixWidth;
                        float itemFullWidth = itemContentWidth + 8.0F;
                        float rectX;
                        float textX;
                        if (isRightSide) {
                            rectX = posX + this.widthAnimation.getValue() - itemFullWidth;
                            textX = rectX + 4.0F;
                        } else {
                            rectX = posX;
                            textX = posX + 4.0F;
                        }

                        String gradientDirection = gradientMode.get();
                        int offsetTop;
                        int offsetBottom;
                        boolean isVertical;
                        switch (gradientDirection) {
                            case "Сверху вниз":
                                offsetTop = index * 15;
                                offsetBottom = (index + 1) * 15;
                                isVertical = true;
                                break;
                            case "Снизу вверх":
                                offsetTop = -index * 15;
                                offsetBottom = -(index + 1) * 15;
                                isVertical = true;
                                break;
                            case "Прямое":
                            default:
                                offsetTop = 180;
                                offsetBottom = 180;
                                isVertical = false;
                        }

                        int colorTop;
                        int colorBottom;
                        if (colorMode.is("Радуга")) {
                            colorTop =
                                    ColorUtil.applyOpacity(getLightRainbow(offsetTop), itemAlpha);
                            colorBottom =
                                    ColorUtil.applyOpacity(
                                            getLightRainbow(offsetBottom), itemAlpha);
                        } else {
                            colorTop =
                                    ColorUtil.applyOpacity(
                                            ColorUtil.gradientInterface(offsetTop), itemAlpha);
                            colorBottom =
                                    ColorUtil.applyOpacity(
                                            ColorUtil.gradientInterface(offsetBottom), itemAlpha);
                        }

                        if (glow.get()) {
                            int glowColor = colorTop;

                            for (int g = 3; g > 0; g--) {
                                float offset = g * 1.2F;
                                float glowAlpha = itemAlpha * 0.12F / g;
                                RenderUtil.drawRoundedRectangle(
                                        rectX - offset,
                                        currentY - offset,
                                        itemFullWidth + offset * 2.0F,
                                        10.0F + offset * 2.0F,
                                        offset * 0.5F,
                                        ColorUtil.applyOpacity(glowColor, glowAlpha));
                            }
                        }

                        int bgBaseColor =
                                alphabg.get()
                                        ? ColorUtil.applyOpacity(
                                                ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                                        : ThemeEditor.getColor(ThemeSettings.WINDOW_BG);
                        if (blur.get()) {
                            BlurUtil.drawBlurredRoundedRectangle(
                                    rectX,
                                    currentY,
                                    itemFullWidth,
                                    10.0F,
                                    0.0F,
                                    bgBaseColor,
                                    itemAlpha,
                                    true);
                        } else if (!alphabg.get()) {
                            int bgColor =
                                    ColorUtil.applyOpacity(
                                            ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                                            ThemeEditor.getAlpha(ThemeSettings.WINDOW_BG)
                                                    / 255.0F
                                                    * itemAlpha);
                            RenderUtil.drawMinecraftRectangle(
                                    ms, rectX, currentY, itemFullWidth, 10.0F, bgColor);
                        }

                        float lineWidthVal = 0.8F;
                        if (isRightSide) {
                            RenderUtil.drawGradientRect(
                                    ms,
                                    posX + this.widthAnimation.getValue() - lineWidthVal,
                                    currentY,
                                    lineWidthVal,
                                    10.0F,
                                    colorTop,
                                    colorTop,
                                    colorBottom,
                                    colorBottom);
                        } else {
                            RenderUtil.drawGradientRect(
                                    ms,
                                    rectX,
                                    currentY,
                                    lineWidthVal,
                                    10.0F,
                                    colorTop,
                                    colorTop,
                                    colorBottom,
                                    colorBottom);
                            textX += lineWidthVal;
                        }

                        if (isVertical) {
                            Fonts.sf_bold[13].drawString(
                                    ms,
                                    mod.name,
                                    (double) textX,
                                    (double) (currentY + 4.2F),
                                    colorTop);
                        } else {
                            Text gradientName;
                            if (colorMode.is("Радуга")) {
                                gradientName =
                                        GradientUtil.gradient(
                                                mod.name, 14, 15.0F, LIGHT_RAINBOW_PALETTE);
                            } else {
                                gradientName =
                                        GradientUtil.gradient(
                                                mod.name,
                                                ColorUtil.gradientInterface(180),
                                                ThemeEditor.getColor(ThemeSettings.LOGO),
                                                4,
                                                45.0F);
                            }

                            Fonts.sf_bold[13].drawText(
                                    ms,
                                    gradientName,
                                    textX,
                                    currentY + 4.2F,
                                    ColorUtil.applyOpacity(-1, itemAlpha));
                        }

                        if (!suffix.isEmpty()) {
                            int dimColor =
                                    ColorUtil.applyOpacity(
                                            ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                            ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                                    / 255.0F
                                                    * itemAlpha
                                                    * 0.7F);
                            Fonts.sf_bold[11].drawString(
                                    ms,
                                    " " + suffix,
                                    (double) (textX + nameWidth),
                                    (double) (currentY + 4.7F),
                                    dimColor);
                        }

                        index++;
                    }
                }
            }
        }
    }

    public static int getLightRainbow(int offset) {
        return ColorUtil.gradient2(14, offset, LIGHT_RAINBOW_PALETTE);
    }

    private float lineWidth(Module mod) {
        float nameW = Fonts.sf_bold[13].getWidth(mod.name);
        String suffix = this.getModeSuffix(mod);
        float sufW = suffix.isEmpty() ? 0.0F : Fonts.sf_bold[11].getWidth(" " + suffix);
        return nameW + sufW;
    }

    private Module findModule(String name) {
        if (Diadlo.get.manager == null) {
            return null;
        } else {
            for (Module m : Diadlo.get.manager.module) {
                if (m.name.equals(name)) {
                    return m;
                }
            }

            return null;
        }
    }

    private List<Module> getActiveModules() {
        List<Module> result = new ArrayList<>();
        if (Diadlo.get.manager == null) {
            return result;
        } else {
            for (Module mod : Diadlo.get.manager.module) {
                if (mod.enable) {
                    Category cat = mod.category;
                    if ((cat != Category.COMBAT || catCombat.get())
                            && (cat != Category.MOVEMENT || catMovement.get())
                            && (cat != Category.VISUALS || catVisuals.get())
                            && (cat != Category.PLAYER || catPlayer.get())
                            && (cat != Category.MISC || catMisc.get())) {
                        result.add(mod);
                    }
                }
            }

            return result;
        }
    }

    private String getModeSuffix(Module mod) {
        for (Setting<?> s : mod.getSettings()) {
            if (s instanceof ModeSetting ms) {
                return ms.get();
            }
        }

        return "";
    }
}
