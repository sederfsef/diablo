package diadlo.ui.gui.elements.impl;

import net.minecraft.client.util.math.MatrixStack;

import diadlo.module.api.setting.impl.BindSettings;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.KeyMapper;
import diadlo.ui.gui.util.MathUtil;

public class BindElement extends Element {
    private final BindSettings setting;
    public boolean activated;

    public BindElement(BindSettings setting) {
        this.setting = setting;
    }

    public BindSettings getSetting() {
        return this.setting;
    }

    public boolean isActivated() {
        return this.activated;
    }

    public void setActivated(boolean activated) {
        this.activated = activated;
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float alpha) {
        super.render(stack, mouseX, mouseY, alpha);
        int currentKey = this.setting.get();
        String bind =
                this.activated
                        ? "..."
                        : (currentKey != -1 && currentKey != -100
                                ? KeyMapper.getKey(currentKey)
                                : "None");
        float boxWidth = Fonts.sf_regular[13].getWidth(bind) + 5.0F;
        float boxHeight = 9.0F;
        float textWidth = Math.max(20.0F, this.getWidth() - boxWidth - 11.0F);
        Fonts.sf_regular[13].drawScrolledString(
                stack,
                this.setting.getName(),
                this.getX() + 6.0F,
                this.getY() + 2.0F,
                textWidth,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F * alpha),
                MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getX() + 6.0F,
                        this.getY(),
                        textWidth,
                        Fonts.sf_regular[14].getHeight() + 2.0F),
                this.getScrollState());
        int currentBg =
                this.activated
                        ? ThemeEditor.getColor(ThemeSettings.BUTTON)
                        : ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE);
        float boxX = this.getX() + this.getWidth() - boxWidth - 5.5F;
        float boxY = this.getY() - 0.5F;
        float bgAlpha =
                (this.activated
                                ? ThemeEditor.getAlpha(ThemeSettings.BUTTON)
                                : ThemeEditor.getAlpha(ThemeSettings.BUTTON_INACTIVE))
                        / 255.0F
                        * alpha;
        int finalBg = ColorUtil.applyOpacity(currentBg, bgAlpha);
        RenderUtil.drawRoundedRectangle(boxX, boxY, boxWidth, boxHeight, 2.0F, finalBg);
        RenderUtil.drawOutlineRectangle(
                boxX,
                boxY,
                boxWidth,
                boxHeight,
                2.0F,
                ThemeEditor.getColor(ThemeSettings.OUTLINE),
                ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F * alpha);
        float textX = boxX + (boxWidth - Fonts.sf_medium[13].getWidth(bind)) / 2.0F;
        float textY = boxY + (boxHeight - Fonts.sf_medium[13].getHeight()) / 2.0F + 0.7F;
        Fonts.sf_medium[13].drawString(
                stack,
                bind,
                textX,
                textY,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F * alpha));
        this.setHeight(15.0F);
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.activated) {
            if (keyCode == 261 || keyCode == 256) {
                this.setting.set(-1);
                this.activated = false;
                return;
            }

            this.setting.set(keyCode);
            this.activated = false;
        }

        super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        int currentKey = this.setting.get();
        String bind =
                currentKey != -1 && currentKey != -100 ? KeyMapper.getKey(currentKey) : "None";
        float boxWidth = Fonts.sf_regular[13].getWidth(bind) + 5.0F;
        float boxHeight = 9.0F;
        float boxX = this.getX() + this.getWidth() - boxWidth - 5.5F;
        float boxY = this.getY() - 0.5F;
        if (this.activated) {
            if (button == 0 || button == 1) {
                return;
            }

            if (button >= 1) {
                this.setting.set(-100 - button);
                this.activated = false;
                return;
            }
        }

        if (MathUtil.isHovered(
                mouseX, mouseY, this.getX(), this.getY(), this.getWidth(), this.getHeight())) {
            if (button == 0) {
                if (mouseX >= boxX
                        && mouseX <= boxX + boxWidth
                        && mouseY >= boxY
                        && mouseY <= boxY + boxHeight) {
                    this.activated = true;
                }
            } else if (button == 2) {
                this.setting.set(-1);
                this.activated = false;
            }
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }
}
