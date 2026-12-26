package diadlo.ui.gui.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.ui.gui.util.MathUtil;

public class SliderElement extends Element {
    private final SliderSetting setting;
    private boolean drag;
    private float anim;
    private float lastSoundValue = Float.MIN_VALUE;

    public SliderElement(SliderSetting setting) {
        this.setting = setting;
    }

    public SliderSetting getSetting() {
        return this.setting;
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float alpha) {
        super.render(stack, mouseX, mouseY, alpha);
        this.setHeight(19.0F);
        float currentVal = this.setting.get().floatValue();
        String valStr =
                this.setting.increment == 1.0
                        ? String.valueOf((int) currentVal)
                        : String.format("%.2f", currentVal).replace(',', '.');
        float valueWidth = Fonts.sf_regular[13].getWidth(valStr);
        float valueX = this.getX() + this.getWidth() - valueWidth - 6.0F;
        float textWidth = this.getWidth() - valueWidth - 15.5F;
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
        float targetWidth =
                (this.getWidth() - 15.0F)
                        * (currentVal - this.setting.min)
                        / (this.setting.max - this.setting.min);
        this.anim = MathUtil.fast(this.anim, targetWidth, 20.0F);
        float rectCenterX = valueX + valueWidth / 2.0F - 1.0F;
        float rectCenterY = this.getY() + 4.5F;
        float textX = rectCenterX - Fonts.sf_regular[13].getWidth(valStr) / 2.0F;
        Fonts.sf_regular[13].drawString(
                stack,
                valStr,
                textX,
                this.getY() + 2.5F,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F * alpha));
        float trackY = this.getY() + 11.5F;
        float trackH = 2.5F;
        RenderUtil.drawRoundedRectangle(
                this.getX() + 5.0F,
                trackY,
                this.getWidth() - 10.5F,
                trackH,
                1.0F,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.SLIDER_WINDOW),
                        ThemeEditor.getAlpha(ThemeSettings.SLIDER_WINDOW) / 255.0F * alpha));
        RenderUtil.drawRoundedRectangle(
                this.getX() + 5.0F,
                trackY,
                this.anim + 2.0F,
                trackH,
                0.6F,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.SLIDER),
                        ThemeEditor.getAlpha(ThemeSettings.SLIDER) / 255.0F * alpha));
        float thumbX = this.getX() + 6.0F + this.anim;
        float thumbY = trackY + trackH / 2.0F;
        RenderUtil.drawCircle(
                thumbX,
                thumbY,
                2.25F,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.SLIDER_CIRCLE),
                        ThemeEditor.getAlpha(ThemeSettings.SLIDER_CIRCLE) / 255.0F * alpha));
    }

    private void applyMouseX(float mouseX) {
        float width = this.getWidth() - 17.0F;
        float startCenter = this.getX() + 8.5F;
        float ratio = MathHelper.clamp((mouseX - startCenter) / width, 0.0F, 1.0F);
        float value = this.setting.min + ratio * (this.setting.max - this.setting.min);
        this.setting.set(
                MathHelper.clamp(
                        MathUtil.round(value, (float) this.setting.increment),
                        this.setting.min,
                        this.setting.max));
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        float trackY = this.getY() + 11.5F;
        float trackH = 2.5F;
        if (button == 0
                && MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getX() + 5.0F,
                        trackY - 4.0F,
                        this.getWidth() - 10.5F,
                        trackH + 8.0F)) {
            this.drag = true;
            this.applyMouseX(mouseX);
            ClientSounds.getInstance().playSliderSound();
        } else if (button == 2
                && MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getX(),
                        this.getY(),
                        this.getWidth(),
                        this.getHeight())) {
            this.setting.set(this.setting.defaultVal);
            ClientSounds.getInstance().playSliderSound();
        }
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.drag = false;
        }
    }

    @Override
    public void mouseReleased(float mouseX, float mouseY, int button) {
        if (button == 0) {
            this.drag = false;
        }
    }

    @Override
    public boolean mouseDragged(
            double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && this.drag) {
            float before = this.setting.get().floatValue();
            this.applyMouseX((float) mouseX);
            float after = this.setting.get().floatValue();
            if (after != before || this.lastSoundValue == Float.MIN_VALUE) {
                this.lastSoundValue = after;
                ClientSounds.getInstance().playSliderSound();
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isControlDown() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc != null && mc.getWindow() != null
                ? InputUtil.isKeyPressed(mc.getWindow(), 341)
                        || InputUtil.isKeyPressed(mc.getWindow(), 345)
                : false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.isControlDown() && this.isHovered((float) mouseX, (float) mouseY)) {
            float step = (float) this.setting.increment;
            float rawValue =
                    this.setting.get().floatValue() + ((float) delta > 0.0F ? step : -step);
            float roundedValue = MathUtil.round(rawValue, step);
            float clampedValue = MathHelper.clamp(roundedValue, this.setting.min, this.setting.max);
            this.setting.set(clampedValue);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }
}
