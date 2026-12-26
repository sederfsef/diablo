package diadlo.ui.gui.elements.impl;

import net.minecraft.client.util.math.MatrixStack;

import diadlo.module.api.setting.impl.ButtonSetting;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.MathUtil;

public class ButtonElement extends Element {
    private final ButtonSetting setting;
    private final String textOn;
    private final String textOff;
    private float width;
    private float height;
    private final AnimationUtil hoverAnimation = new AnimationUtil(0.0F, 10.0F, Easings.LINEAR);

    public ButtonElement(ButtonSetting setting, String textOff, String textOn) {
        this.setting = setting;
        this.textOn = textOn;
        this.textOff = textOff;
    }

    public ButtonSetting getSetting() {
        return this.setting;
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float alpha) {
        super.render(stack, mouseX, mouseY, alpha);
        this.width = 94.0F;
        this.height = 13.0F;
        float toggleX = this.getX() + 4.0F;
        float toggleY = this.getY() - 2.0F;
        boolean isHovered =
                MathUtil.isHovered(mouseX, mouseY, toggleX, toggleY, this.width, this.height);
        this.hoverAnimation.update(isHovered ? 1.0F : 0.0F);
        float hVal = this.hoverAnimation.getValue();
        int interpolatedBg =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE),
                        ThemeEditor.getColor(ThemeSettings.BUTTON),
                        hVal);
        float inactBgA = ThemeEditor.getAlpha(ThemeSettings.BUTTON_INACTIVE) / 255.0F;
        float actBgA = ThemeEditor.getAlpha(ThemeSettings.BUTTON) / 255.0F;
        float bgAlpha = (inactBgA + (actBgA - inactBgA) * hVal) * alpha;
        int finalBg = ColorUtil.applyOpacity(interpolatedBg, bgAlpha);
        RenderUtil.drawRoundedRectangle(toggleX, toggleY, this.width, this.height, 1.5F, finalBg);
        RenderUtil.drawOutlineRectangle(
                toggleX,
                toggleY,
                this.width,
                this.height,
                1.5F,
                ThemeEditor.getColor(ThemeSettings.OUTLINE),
                ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F * alpha);
        String displayText = this.setting.get() ? this.textOn : this.textOff;
        float textWidth = Fonts.sf_regular[12].getWidth(displayText);
        float rectCenterX = toggleX + this.width / 2.0F;
        int textX = (int) (rectCenterX - textWidth / 2.0F) + 1;
        float textY = this.getY() + (this.getHeight() - 15.5F);
        int interpolatedText =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE),
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        hVal);
        float inactTxtA = ThemeEditor.getAlpha(ThemeSettings.TEXT_INACTIVE) / 255.0F;
        float actTxtA = ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F;
        float txtAlpha = (inactTxtA + (actTxtA - inactTxtA) * hVal) * alpha;
        int finalText = ColorUtil.applyOpacity(interpolatedText, txtAlpha);
        Fonts.sf_regular[12].drawString(stack, displayText, textX, textY, finalText);
        this.setHeight(19.0F);
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        if (MathUtil.isHovered(
                mouseX,
                mouseY,
                this.getX() + 3.0F,
                this.getY() - 4.0F,
                this.width + 1.0F,
                this.height + 2.0F)) {
            if (button == 0) {
                this.setting.set(!this.setting.get());
            } else if (button == 2) {
                this.setting.set(this.setting.defaultVal);
            }
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }
}
