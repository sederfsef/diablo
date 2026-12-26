package diadlo.ui.gui.elements.impl;

import net.minecraft.client.util.math.MatrixStack;

import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.setting.ColorSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.MathUtil;

public class ColorElement extends Element {
    private final ColorSetting setting;
    private final ColorPickerElement colorPicker;

    public ColorElement(ColorSetting setting) {
        this.setting = setting;
        this.colorPicker = new ColorPickerElement(setting);
    }

    public ColorSetting getSetting() {
        return this.setting;
    }

    public ColorPickerElement getColorPicker() {
        return this.colorPicker;
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float alpha) {
        super.render(stack, mouseX, mouseY, alpha);
        Fonts.sf_medium[13].drawScrolledString(
                stack,
                this.setting.getName(),
                this.getX() + 6.0F,
                this.getY() + 2.0F,
                80.0F,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F * alpha),
                MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getX() + 6.0F,
                        this.getY(),
                        80.0F,
                        Fonts.sf_regular[14].getHeight() + 2.0F),
                this.getScrollState());
        float selectedCircleRadius = 2.5F;
        float circleCenterX =
                this.getX()
                        + this.getWidth()
                        - 16.0F
                        + selectedCircleRadius
                        + 0.5F
                        + selectedCircleRadius;
        float circleCenterY = this.getY() + 1.5F + selectedCircleRadius;
        RenderUtil.drawCircle(
                circleCenterX,
                circleCenterY,
                selectedCircleRadius,
                ColorUtil.applyOpacity(
                        this.setting.get(), this.setting.getAlpha() * alpha / 255.0F));
        RenderUtil.drawCircleOutline(
                circleCenterX,
                circleCenterY,
                selectedCircleRadius + 1.5F,
                ColorUtil.applyOpacity(
                        this.setting.get(), this.setting.getAlpha() * alpha / 255.0F),
                1.0F);
        this.setHeight(15.0F);
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        if (button == 0
                && MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getX(),
                        this.getY() - 1.0F,
                        this.getWidth(),
                        this.getHeight() - 7.0F)) {
            this.colorPicker.setColorPickMode(!this.colorPicker.isColorPickMode());
        } else if (button == 2
                && MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getX(),
                        this.getY(),
                        this.getWidth(),
                        this.getHeight())) {
            this.setting.set(this.setting.defaultVal);
            this.colorPicker.updateHSBFromColor();
        } else if (this.colorPicker.isColorPickMode()) {
            this.colorPicker.mouseClicked(mouseX, mouseY);
        }
    }

    @Override
    public void mouseReleased(float mouseX, float mouseY, int button) {
        if (this.colorPicker.isColorPickMode()) {
            this.colorPicker.mouseReleased();
        }
    }
}
