package diadlo.managers.impl.dragmanager.elements.impl;

import diadlo.managers.impl.dragmanager.DraggingManager;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.animation.Easings;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.font.Fonts;

import java.util.HashMap;
import java.util.Map;

public class DraggingModeElement {
    private final ModeSetting setting;
    private final Map<String, AnimationUtil> colorAnimations;
    private float x;
    private float y;
    private float width;
    private float height = 22.0F;

    public DraggingModeElement(ModeSetting setting) {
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
        return this.height > 0.0F ? this.height : 22.0F;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public void render(Object stack, float mouseX, float mouseY, float alpha) {
        float offsetX = 0.0F;
        float offsetY = 0.0F;
        float totalHeight = 0.0F;
        Fonts.sf_medium[12].drawString(
                stack,
                this.setting.name,
                (double) (this.getX() + 3.0F),
                (double) (this.getY() + 4.5F),
                ThemeEditor.getColor(ThemeSettings.TEXT));

        for (String text : this.setting.modes) {
            float boxWidth = Fonts.sf_regular[12].getWidth(text) + 5.0F;
            float boxHeight = Fonts.sf_regular[12].getHeight() + 1.2F;
            if (offsetX + boxWidth >= this.getWidth() + 20.0F) {
                offsetX = 0.0F;
                offsetY += boxHeight + 2.0F;
            }

            AnimationUtil animation =
                    this.colorAnimations.computeIfAbsent(
                            text,
                            k ->
                                    new AnimationUtil(
                                            text.equals(this.setting.get()) ? 1.0F : 0.0F,
                                            10.0F,
                                            Easings.LINEAR));
            animation.update(text.equals(this.setting.get()) ? 1.0F : 0.0F);
            float progress = animation.getValue();
            int currentBg =
                    ColorUtil.interpolate(
                            ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE),
                            ThemeEditor.getColor(ThemeSettings.BUTTON),
                            progress);
            int currentText =
                    ColorUtil.interpolate(
                            ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE),
                            ThemeEditor.getColor(ThemeSettings.TEXT),
                            progress);
            float bgAlpha =
                    text.equals(this.setting.get())
                            ? ThemeEditor.getAlpha(ThemeSettings.BUTTON) / 255.0F * alpha
                            : ThemeEditor.getAlpha(ThemeSettings.BUTTON_INACTIVE) / 255.0F * alpha;
            RenderUtil.drawRoundedRectangle(
                    this.getX() + offsetX + 2.0F,
                    this.getY() + 10.0F + offsetY,
                    boxWidth,
                    boxHeight,
                    2.0F,
                    ColorUtil.applyOpacity(currentBg, bgAlpha));
            float rectCenterX = this.getX() + offsetX + boxWidth / 2.0F;
            float rectCenterY = this.getY() + 10.0F + offsetY + boxHeight / 2.0F;
            float textX = rectCenterX - Fonts.sf_regular[12].getWidth(text) / 2.0F;
            float textY = rectCenterY - Fonts.sf_regular[12].getHeight() / 2.0F + 2.7F;
            float textAlpha =
                    text.equals(this.setting.get())
                            ? ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F * alpha
                            : ThemeEditor.getAlpha(ThemeSettings.TEXT_INACTIVE) / 255.0F * alpha;
            Fonts.sf_regular[12].drawString(
                    stack,
                    text,
                    (double) (textX + 1.5F),
                    (double) textY,
                    ColorUtil.applyOpacity(currentText, textAlpha));
            offsetX += boxWidth + 2.0F;
            totalHeight = Math.max(totalHeight, offsetY + boxHeight);
        }

        this.setHeight(totalHeight + Fonts.sf_medium[12].getHeight() + 4.0F);
    }

    public boolean isHovered(float mouseX, float mouseY) {
        return mouseX >= this.getX()
                && mouseX <= this.getX() + this.getWidth()
                && mouseY >= this.getY()
                && mouseY <= this.getY() + this.getHeight();
    }

    public void mouseClicked(float mouseX, float mouseY, int button) {
        boolean changed = false;
        if (button == 0) {
            float offsetX = 0.0F;
            float offsetY = 0.0F;

            for (String text : this.setting.modes) {
                float boxWidth = Fonts.sf_regular[12].getWidth(text) + 5.0F;
                float boxHeight = Fonts.sf_regular[12].getHeight() + 1.2F;
                if (offsetX + boxWidth >= this.getWidth() + 20.0F) {
                    offsetX = 0.0F;
                    offsetY += boxHeight + 2.0F;
                }

                if (mouseX >= this.getX() + offsetX + 1.0F
                        && mouseX <= this.getX() + offsetX + boxWidth + 2.0F
                        && mouseY >= this.getY() + 8.0F + offsetY
                        && mouseY <= this.getY() + 10.0F + offsetY + boxHeight) {
                    this.setting.set(text);
                    changed = true;
                    break;
                }

                offsetX += boxWidth + 2.0F;
            }
        } else if (button == 2 && this.isHovered(mouseX, mouseY)) {
            this.setting.set(this.setting.getDefault());
            changed = true;
        }

        if (changed) {
            this.colorAnimations.forEach(
                    (mode, anim) -> anim.update(mode.equals(this.setting.get()) ? 1.0F : 0.0F));
            DraggingManager.getInstance().save();
        }
    }
}
