package diadlo.managers.impl.dragmanager.elements.impl;

import diadlo.managers.impl.dragmanager.DraggingManager;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.animation.Easings;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.font.Fonts;

public class DraggingBooleanElement {
    private final BooleanSetting setting;
    private final AnimationUtil animation;
    private float x;
    private float y;
    private float width;
    private float height = 12.0F;

    public DraggingBooleanElement(BooleanSetting setting) {
        this.setting = setting;
        this.animation = new AnimationUtil(setting.get() ? 1.0F : 0.0F, 10.0F, Easings.LINEAR);
    }

    public BooleanSetting getSetting() {
        return this.setting;
    }

    public float getX() {
        return this.x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public float getY() {
        return this.y;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float getWidth() {
        return this.width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return this.height > 0.0F ? this.height : 12.0F;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public void render(Object stack, float mouseX, float mouseY, float alpha) {
        this.animation.update(this.setting.get() ? 1.0F : 0.0F);
        Fonts.sf_medium[12].drawString(
                stack,
                this.setting.name,
                (double) (this.getX() + 3.0F),
                (double) (this.getY() + 4.5F),
                ThemeEditor.getColor(ThemeSettings.TEXT));
        float progress = this.animation.getValue();
        int boxColor =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE),
                        ThemeEditor.getColor(ThemeSettings.BUTTON),
                        progress);
        int textColor = ColorUtil.interpolate(ColorUtil.getColor(255, 255, 255, 140), -1, progress);
        RenderUtil.drawRoundedRectangle(
                this.getX() + this.getWidth() - 16.0F,
                this.getY() + 3.0F,
                13.0F,
                7.0F,
                3.5F,
                boxColor);
        float offsetX = progress * 6.0F;
        RenderUtil.drawRoundedRectangle(
                this.getX() + this.getWidth() - 15.0F + offsetX,
                this.getY() + 4.0F,
                5.0F,
                5.0F,
                2.5F,
                textColor);
        this.setHeight(Math.max(10.0F, Fonts.sf_medium[12].getHeight() + 4.0F));
    }

    public boolean isHovered(float mouseX, float mouseY) {
        return mouseX >= this.getX()
                && mouseX <= this.getX() + this.getWidth()
                && mouseY >= this.getY()
                && mouseY <= this.getY() + this.getHeight();
    }

    public void mouseClicked(float mouseX, float mouseY, int button) {
        boolean inBounds =
                mouseX >= this.getX() + this.getWidth() - 16.0F
                        && mouseX <= this.getX() + this.getWidth() - 3.0F
                        && mouseY >= this.getY() + 2.0F
                        && mouseY <= this.getY() + 11.0F;
        if (inBounds || this.isHovered(mouseX, mouseY)) {
            if (button == 0) {
                this.setting.set(!this.setting.get());
                this.animation.update(this.setting.get() ? 1.0F : 0.0F);
                DraggingManager.getInstance().save();
            } else if (button == 2) {
                this.setting.set(this.setting.getDefault());
                this.animation.update(this.setting.getDefault() ? 1.0F : 0.0F);
                DraggingManager.getInstance().save();
            }
        }
    }
}
