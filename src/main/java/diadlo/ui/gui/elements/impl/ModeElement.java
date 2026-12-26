package diadlo.ui.gui.elements.impl;

import net.minecraft.client.util.math.MatrixStack;

import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.ui.gui.util.MathUtil;

import java.util.HashMap;
import java.util.Map;

public class ModeElement extends Element {
    private final ModeSetting setting;
    private final Map<String, AnimationUtil> colorAnimations;

    public ModeElement(ModeSetting setting) {
        this.setting = setting;
        this.colorAnimations = new HashMap<>();

        for (String mode : setting.modes) {
            this.colorAnimations.put(
                    mode,
                    new AnimationUtil(
                            mode.equals(setting.get()) ? 1.0F : 0.0F, 10.0F, Easings.LINEAR));
        }
    }

    public ModeSetting getSetting() {
        return this.setting;
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float alpha) {
        super.render(stack, mouseX, mouseY, alpha);
        float offsetX = 0.0F;
        float offsetY = 0.0F;
        float totalHeight = 0.0F;
        int headerColor =
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F * alpha);
        Fonts.sf_regular[14].drawString(
                stack, this.setting.getName(), this.getX() + 6.0F, this.getY() + 2.0F, headerColor);
        int activeBgColor = ThemeEditor.getColor(ThemeSettings.BUTTON);
        float activeBgAlpha = ThemeEditor.getAlpha(ThemeSettings.BUTTON) / 255.0F;
        int inactiveBgColor = ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE);
        float inactiveBgAlpha = ThemeEditor.getAlpha(ThemeSettings.BUTTON_INACTIVE) / 255.0F;
        int activeTextColor = ColorUtil.getColor(0, 0, 0);
        int inactiveTextColor = ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE);
        float activeTextAlpha = 1.0F;
        float inactiveTextAlpha = ThemeEditor.getAlpha(ThemeSettings.TEXT_INACTIVE) / 255.0F;

        for (String text : this.setting.modes) {
            float textWidth = Fonts.sf_regular[12].getWidth(text);
            float textHeight = Fonts.sf_regular[12].getHeight();
            float boxW = textWidth + 5.0F;
            float boxH = 8.5F;
            if (offsetX + boxW >= this.getWidth() - 8.0F) {
                offsetX = 0.0F;
                offsetY += boxH + 2.5F;
            }

            AnimationUtil animation =
                    this.colorAnimations.computeIfAbsent(
                            text,
                            t ->
                                    new AnimationUtil(
                                            t.equals(this.setting.get()) ? 1.0F : 0.0F,
                                            10.0F,
                                            Easings.LINEAR));
            animation.update(text.equals(this.setting.get()) ? 1.0F : 0.0F);
            float state = clamp01(animation.getValue());
            float boxX = this.getX() + 5.5F + offsetX;
            float boxY = this.getY() + 11.0F + offsetY;
            float radius = 2.0F;
            int bgColor = lerpColor(inactiveBgColor, activeBgColor, state);
            float bgAlpha = lerp(inactiveBgAlpha, activeBgAlpha, state) * alpha;
            RenderUtil.drawRoundedRectangle(
                    boxX, boxY, boxW, boxH, radius, ColorUtil.applyOpacity(bgColor, bgAlpha));
            float textX = boxX + (boxW - textWidth) / 2.0F;
            float textY = boxY + (boxH - textHeight) / 2.0F + 0.6F;
            int textColor = lerpColor(inactiveTextColor, activeTextColor, state);
            float txtAlpha = lerp(inactiveTextAlpha, activeTextAlpha, state) * alpha;
            Fonts.sf_regular[12].drawString(
                    stack, text, textX, textY, ColorUtil.applyOpacity(textColor, txtAlpha));
            offsetX += boxW + 2.5F;
            totalHeight = Math.max(totalHeight, offsetY + boxH);
        }

        this.setHeight(11.0F + totalHeight + Fonts.sf_regular[14].getHeight());
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        if (button == 0) {
            float offsetX = 0.0F;
            float offsetY = 0.0F;

            for (String text : this.setting.modes) {
                float textWidth = Fonts.sf_regular[12].getWidth(text);
                float boxW = textWidth + 5.0F;
                float boxH = 8.5F;
                if (offsetX + boxW >= this.getWidth() - 8.0F) {
                    offsetX = 0.0F;
                    offsetY += boxH + 2.5F;
                }

                float boxX = this.getX() + 5.5F + offsetX;
                float boxY = this.getY() + 11.0F + offsetY;
                if (MathUtil.isHovered(mouseX, mouseY, boxX, boxY, boxW, boxH)) {
                    boolean anyAlive = false;

                    for (AnimationUtil anim : this.colorAnimations.values()) {
                        if (anim.isAlive() && anim.getValue() != anim.getTarget()) {
                            anyAlive = true;
                            break;
                        }
                    }

                    if (!anyAlive) {
                        this.setting.set(text);

                        for (String mode : this.setting.modes) {
                            AnimationUtil a = this.colorAnimations.get(mode);
                            if (a != null) {
                                a.update(mode.equals(this.setting.get()) ? 1.0F : 0.0F);
                            }
                        }

                        ClientSounds.getInstance().playModePickSound();
                    }
                    break;
                }

                offsetX += boxW + 2.5F;
            }
        } else if (button == 2
                && MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getX(),
                        this.getY(),
                        this.getWidth(),
                        this.getHeight())) {
            boolean anyAlive = false;

            for (AnimationUtil animx : this.colorAnimations.values()) {
                if (animx.isAlive() && animx.getValue() != animx.getTarget()) {
                    anyAlive = true;
                    break;
                }
            }

            if (!anyAlive) {
                this.setting.set(this.setting.defaultVal);

                for (String modex : this.setting.modes) {
                    AnimationUtil a = this.colorAnimations.get(modex);
                    if (a != null) {
                        a.update(modex.equals(this.setting.get()) ? 1.0F : 0.0F);
                    }
                }
            }
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static float lerp(float from, float to, float progress) {
        return from + (to - from) * clamp01(progress);
    }

    private static int lerpColor(int from, int to, float progress) {
        progress = clamp01(progress);
        int fr = from >> 16 & 0xFF;
        int fg = from >> 8 & 0xFF;
        int fb = from & 0xFF;
        int tr = to >> 16 & 0xFF;
        int tg = to >> 8 & 0xFF;
        int tb = to & 0xFF;
        int r = (int) (fr + (tr - fr) * progress);
        int g = (int) (fg + (tg - fg) * progress);
        int b = (int) (fb + (tb - fb) * progress);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}
