package diadlo.ui.gui.elements.impl;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.ui.gui.DropDown;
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

public class BooleanElement extends Element {
    private final BooleanSetting setting;
    private final AnimationUtil stateAnimation = new AnimationUtil(0.0F, 8.0F, Easings.QUAD_IN_OUT);
    private boolean bind;
    private static final Identifier CHECK_ICON = Identifier.of("diadlo", "icons/gui/check.png");
    private static final Identifier XMARK_ICON = Identifier.of("diadlo", "icons/gui/xmark.png");

    public BooleanElement(BooleanSetting setting) {
        this.setting = setting;
        this.stateAnimation.setValue(setting.get() ? 1.0F : 0.0F);
    }

    public BooleanSetting getSetting() {
        return this.setting;
    }

    public boolean isBind() {
        return this.bind;
    }

    public void setBind(boolean bind) {
        this.bind = bind;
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
                        Fonts.sf_medium[14].getHeight() + 2.0F),
                this.getScrollState());
        this.setHeight(15.0F);
        float boxSize = 8.0F;
        float boxX = this.getX() + this.getWidth() - 15.0F;
        float boxY = this.getY() - 0.5F;
        this.stateAnimation.update(this.setting.get() ? 1.0F : 0.0F);
        int currentBg =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE),
                        ThemeEditor.getColor(ThemeSettings.BUTTON),
                        this.stateAnimation.getValue());
        float inactiveBgAlpha = ThemeEditor.getAlpha(ThemeSettings.BUTTON_INACTIVE) / 255.0F;
        float activeBgAlpha = ThemeEditor.getAlpha(ThemeSettings.BUTTON) / 255.0F;
        float bgAlpha =
                (inactiveBgAlpha
                                + (activeBgAlpha - inactiveBgAlpha)
                                        * this.stateAnimation.getValue())
                        * alpha;
        int finalBg = ColorUtil.applyOpacity(currentBg, bgAlpha);
        RenderUtil.drawRoundedRectangle(boxX, boxY, boxSize, boxSize, 2.0F, finalBg);
        RenderUtil.drawOutlineRectangle(
                boxX,
                boxY,
                boxSize,
                boxSize,
                2.0F,
                ThemeEditor.getColor(ThemeSettings.OUTLINE),
                ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F * alpha);
        float animVal = this.stateAnimation.getValue();
        float scale = animVal < 0.5F ? 1.0F - animVal * 2.0F : (animVal - 0.5F) * 2.0F;
        boolean isAnimating = this.stateAnimation.isAlive() && Math.abs(scale - 1.0F) > 0.01F;
        float activeAlpha = ThemeEditor.getAlpha(ThemeSettings.INDICATOR) / 255.0F * alpha;
        float inactiveAlpha =
                ThemeEditor.getAlpha(ThemeSettings.INDICATOR_INACTIVE) / 255.0F * alpha;
        float cx = boxX + 4.0F;
        float cy = boxY + 4.0F;
        if (isAnimating) {
            RenderUtil.scaleStart(cx, cy, scale);
        }

        if (animVal > 0.01F) {
            RenderUtil.drawImage2D(
                    CHECK_ICON,
                    boxX + 1.5F,
                    boxY + 1.5F,
                    5.0F,
                    5.0F,
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.INDICATOR), activeAlpha * animVal));
        }

        if (animVal < 0.99F) {
            RenderUtil.drawImage2D(
                    XMARK_ICON,
                    boxX + 2.0F,
                    boxY + 2.0F,
                    4.0F,
                    4.0F,
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.INDICATOR_INACTIVE),
                            inactiveAlpha * (1.0F - animVal)));
        }

        if (isAnimating) {
            RenderUtil.scaleEnd();
        }
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        float boxSize = 8.0F;
        float boxX = this.getX() + this.getWidth() - 15.0F;
        float boxY = this.getY() - 0.5F;
        if (MathUtil.isHovered(
                mouseX, mouseY, boxX - 2.0F, boxY - 2.0F, boxSize + 4.0F, boxSize + 4.0F)) {
            if (button == 0) {
                if (this.stateAnimation.isAlive()
                        && this.stateAnimation.getValue() != this.stateAnimation.getTarget()) {
                    return;
                }

                this.setting.set(!this.setting.get());
                ClientSounds.getInstance().playCheckboxSound(this.setting.get());
            } else if (button == 1) {
                DropDown dropDown = DropDown.getInstance();
                if (dropDown != null && dropDown.getBindingPanelManager() != null) {
                    dropDown.getBindingPanelManager().openForBoolean(this);
                }
            }
        } else if (button == 2
                && MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getX(),
                        this.getY(),
                        this.getWidth() + 10.0F,
                        this.getHeight())) {
            if (this.stateAnimation.isAlive()
                    && this.stateAnimation.getValue() != this.stateAnimation.getTarget()) {
                return;
            }

            this.setting.set(this.setting.defaultVal);
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }
}
