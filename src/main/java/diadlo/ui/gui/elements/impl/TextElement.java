package diadlo.ui.gui.elements.impl;

import net.minecraft.client.util.math.MatrixStack;

import diadlo.module.api.setting.impl.TitleSetting;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

public class TextElement extends Element {
    private final TitleSetting setting;

    public TextElement(TitleSetting setting) {
        this.setting = setting;
    }

    public TitleSetting getSetting() {
        return this.setting;
    }

    @Override
    public void render(MatrixStack matrixStack, float mouseX, float mouseY, float alpha) {
        super.render(matrixStack, mouseX, mouseY, alpha);
        float xPos =
                this.getX()
                        + (this.getWidth() - Fonts.sf_semibold[17].getWidth(this.setting.getName()))
                                / 2.0F;
        Fonts.sf_semibold[17].drawString(
                matrixStack,
                this.setting.getName(),
                xPos,
                this.getY() + 1.0F,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F * alpha));
        this.setHeight(11.0F + Fonts.sf_regular[14].getHeight());
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }
}
