package diadlo.ui.gui.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import org.lwjgl.opengl.GL11;

import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.BlurUtil;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.setting.ColorSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.MathUtil;

import java.awt.Color;
import java.nio.ByteBuffer;

public class ColorPickerElement {
    private static ColorPickerElement currentlyOpenPicker = null;
    private boolean colorPickMode = false;
    private boolean eyeDropperActive = false;
    private float x;
    private float y;
    private final ColorSetting setting;
    private float hue;
    private float saturation;
    private float brightness;
    private float alpha;
    private boolean isDraggingPicker = false;
    private boolean isDraggingHue = false;
    private boolean isDraggingAlpha = false;
    private final AnimationUtil openAnimation = new AnimationUtil(0.0F, 20.0F, Easings.LINEAR);
    private final AnimationUtil copyAnimation = new AnimationUtil(0.0F, 6.0F, Easings.LINEAR);
    private final AnimationUtil pasteAnimation = new AnimationUtil(0.0F, 6.0F, Easings.LINEAR);
    private final AnimationUtil pipetteAnimation = new AnimationUtil(0.0F, 10.0F, Easings.LINEAR);
    private static final Identifier COLOR_TEX =
            Identifier.of("diadlo", "icons/colorpicker/color.png");
    private static final Identifier OPACITY_TEX =
            Identifier.of("diadlo", "icons/colorpicker/opacity.png");

    public ColorPickerElement(ColorSetting setting) {
        this.setting = setting;
        this.updateHSBFromColor();
    }

    public boolean isColorPickMode() {
        return this.colorPickMode;
    }

    public boolean isEyeDropperActive() {
        return this.eyeDropperActive;
    }

    public AnimationUtil getOpenAnimation() {
        return this.openAnimation;
    }

    public ColorSetting getSetting() {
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

    public void setColorPickMode(boolean colorPickMode) {
        if (colorPickMode && currentlyOpenPicker != this) {
            if (currentlyOpenPicker != null) {
                currentlyOpenPicker.colorPickMode = false;
                currentlyOpenPicker.openAnimation.update(0.0F);
            }

            currentlyOpenPicker = this;
            this.updateHSBFromColor();
            this.openAnimation.setValue(0.0F);
        } else if (!colorPickMode && currentlyOpenPicker == this) {
            currentlyOpenPicker = null;
        }

        this.colorPickMode = colorPickMode;
        this.openAnimation.update(colorPickMode ? 1.0F : 0.0F);
        if (colorPickMode) {
            this.isDraggingPicker = false;
            this.isDraggingHue = false;
            this.isDraggingAlpha = false;
        }
    }

    public void render(MatrixStack stack, float mouseX, float mouseY) {
        this.openAnimation.update(this.colorPickMode ? 1.0F : 0.0F);
        if (this.copyAnimation.getTarget() == 1.0F && this.copyAnimation.isDone()) {
            this.copyAnimation.update(0.0F);
        } else if (!this.copyAnimation.isDone()) {
            this.copyAnimation.update(this.copyAnimation.getTarget());
        }

        if (this.pasteAnimation.getTarget() == 1.0F && this.pasteAnimation.isDone()) {
            this.pasteAnimation.update(0.0F);
        } else if (!this.pasteAnimation.isDone()) {
            this.pasteAnimation.update(this.pasteAnimation.getTarget());
        }

        boolean showAlpha = this.setting.alphaBar;
        float alphaOffset = showAlpha ? 0.0F : -7.0F;
        float PICKER_WIDTH = 93.0F + alphaOffset;
        float PICKER_HEIGHT = 90.0F;
        this.pipetteAnimation.update(this.pipetteAnimation.getTarget());
        RenderUtil.scaleStart(
                this.x + PICKER_WIDTH / 2.0F,
                this.y + PICKER_HEIGHT / 2.0F,
                this.openAnimation.getValue());
        BlurUtil.drawBlurredRoundedRectangle(
                Math.round(this.x + 7.0F),
                Math.round(this.y),
                PICKER_WIDTH,
                PICKER_HEIGHT,
                4.0F,
                ThemeEditor.getColor(ThemeSettings.MAIN),
                1.0F);
        RenderUtil.drawOutlineRectangle(
                this.x + 7.0F,
                this.y,
                PICKER_WIDTH,
                PICKER_HEIGHT,
                4.0F,
                ThemeEditor.getColor(ThemeSettings.OUTLINE),
                ThemeEditor.getAlpha(ThemeSettings.OUTLINE)
                        / 255.0F
                        * this.openAnimation.getValue());
        RenderUtil.drawRoundedRectangleGradient(
                this.x + 11.0F,
                this.y + 4.5F,
                70.0F,
                70.0F,
                3.0F,
                -1,
                -16777216,
                Color.HSBtoRGB(this.hue, 1.0F, 1.0F),
                -16777216,
                1.0F);
        float curX =
                Math.max(
                                this.x + 13.0F,
                                Math.min(this.x + 75.0F, this.x + 11.0F + this.saturation * 70.0F))
                        + 2.0F;
        float curY =
                Math.max(
                                this.y + 6.0F,
                                Math.min(
                                        this.y + 68.0F,
                                        this.y + 4.0F + (1.0F - this.brightness) * 70.0F))
                        + 2.0F;
        RenderUtil.drawCircleOutline(curX, curY, 2.25F, -1, 1.0F);
        float hueX = this.x + 84.0F;
        float hueY = this.y + 5.0F;
        RenderUtil.drawImage2D(COLOR_TEX, hueX, hueY, 4.0F, 68.0F, -1);
        RenderUtil.drawMinecraftRectangle(
                stack, hueX - 1.0F, hueY + this.hue * 68.0F, 6.0F, 1.0F, -1);
        float alphaX = this.x + 91.0F + alphaOffset;
        float alphaY = this.y + 5.0F;
        if (showAlpha) {
            RenderUtil.drawImage2D(OPACITY_TEX, alphaX, alphaY, 4.0F, 68.0F, -1);
            RenderUtil.drawMinecraftRectangle(
                    stack, alphaX - 1.0F, alphaY + (1.0F - this.alpha) * 68.0F, 6.0F, 1.0F, -1);
        }

        float copyAnim = this.copyAnimation.getValue();
        int copyBg =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.BUTTON),
                        ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE),
                        copyAnim);
        int copyText =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE),
                        copyAnim);
        RenderUtil.drawRoundedRectangle(this.x + 11.0F, this.y + 76.0F, 37.0F, 10.0F, 1.5F, copyBg);
        Fonts.sf_regular[12].drawString(
                stack,
                "Копировать",
                this.x + 11.0F + (37.0F - Fonts.sf_regular[12].getWidth("Копировать")) / 2.0F,
                this.y + 80.0F,
                copyText);
        float pasteAnim = this.pasteAnimation.getValue();
        int pasteBg =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.BUTTON),
                        ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE),
                        pasteAnim);
        int pasteText =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE),
                        pasteAnim);
        RenderUtil.drawRoundedRectangle(
                this.x + 49.0F, this.y + 76.0F, 37.0F + alphaOffset, 10.0F, 1.5F, pasteBg);
        Fonts.sf_regular[12].drawString(
                stack,
                "Вставить",
                this.x
                        + 49.0F
                        + alphaOffset / 2.0F
                        + (37.0F - Fonts.sf_regular[12].getWidth("Вставить")) / 2.0F,
                this.y + 80.0F,
                pasteText);
        float pipetteAnim = this.pipetteAnimation.getValue();
        int pipetteBg =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.BUTTON),
                        ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE),
                        pipetteAnim);
        int pipetteText =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE),
                        pipetteAnim);
        RenderUtil.drawRoundedRectangle(
                this.x + 87.0F + alphaOffset, this.y + 76.0F, 10.0F, 10.0F, 1.5F, pipetteBg);
        Fonts.icons[12].drawString(
                stack, "R", this.x + 89.0F + alphaOffset, this.y + 81.0F, pipetteText);
        RenderUtil.scaleEnd();
        this.updateDraggingStates(mouseX, mouseY);
    }

    private void updateDraggingStates(float mouseX, float mouseY) {
        if (this.isDraggingPicker) {
            this.updateColorFromMouse(mouseX, mouseY);
        }

        if (this.isDraggingHue) {
            this.updateHueFromMouse(mouseY);
        }

        if (this.isDraggingAlpha) {
            this.updateAlphaFromMouse(mouseY);
        }
    }

    public boolean mouseClicked(float mouseX, float mouseY) {
        boolean showAlpha = this.setting.alphaBar;
        float alphaOffset = showAlpha ? 0.0F : -7.0F;
        if (MathUtil.isHovered(
                mouseX, mouseY, this.x + 87.0F + alphaOffset, this.y + 76.0F, 10.0F, 10.0F)) {
            this.eyeDropperActive = !this.eyeDropperActive;
            this.pipetteAnimation.update(this.eyeDropperActive ? 1.0F : 0.0F);
            return true;
        } else if (this.eyeDropperActive) {
            this.getColorFromScreen(mouseX, mouseY);
            this.eyeDropperActive = false;
            this.pipetteAnimation.update(0.0F);
            return true;
        } else if (MathUtil.isHovered(
                mouseX, mouseY, this.x + 11.0F, this.y + 76.0F, 37.0F, 10.0F)) {
            if (this.copyAnimation.isDone()) {
                this.copyColorToClipboard();
                this.copyAnimation.update(1.0F);
            }

            return true;
        } else if (MathUtil.isHovered(
                mouseX, mouseY, this.x + 49.0F + alphaOffset, this.y + 76.0F, 37.0F, 10.0F)) {
            if (this.pasteAnimation.isDone()) {
                this.pasteColorFromClipboard();
                this.pasteAnimation.update(1.0F);
            }

            return true;
        } else if (MathUtil.isHovered(
                mouseX, mouseY, this.x + 11.0F, this.y + 4.0F, 70.0F, 70.0F)) {
            this.isDraggingPicker = true;
            this.updateColorFromMouse(mouseX, mouseY);
            return true;
        } else if (MathUtil.isHovered(
                mouseX, mouseY, this.x + 84.0F - 1.0F, this.y + 5.0F, 6.0F, 68.0F)) {
            this.isDraggingHue = true;
            this.updateHueFromMouse(mouseY);
            return true;
        } else if (showAlpha
                && MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.x + 91.0F + alphaOffset - 1.0F,
                        this.y + 5.0F,
                        6.0F,
                        68.0F)) {
            this.isDraggingAlpha = true;
            this.updateAlphaFromMouse(mouseY);
            return true;
        } else {
            return false;
        }
    }

    public void mouseReleased() {
        this.isDraggingPicker = false;
        this.isDraggingHue = false;
        this.isDraggingAlpha = false;
        this.updateSettingColor();
    }

    private void updateColorFromMouse(float mouseX, float mouseY) {
        float pickerX = this.x + 13.0F;
        float pickerY = this.y + 7.0F;
        float clampedX = Math.max(pickerX, Math.min(mouseX, pickerX + 70.0F));
        float clampedY = Math.max(pickerY, Math.min(mouseY, pickerY + 70.0F));
        this.saturation = (clampedX - pickerX) / 70.0F;
        this.brightness = 1.0F - (clampedY - pickerY) / 70.0F;
        this.saturation = Math.max(0.0F, Math.min(1.0F, this.saturation));
        this.brightness = Math.max(0.0F, Math.min(1.0F, this.brightness));
        this.updateSettingColor();
    }

    private void updateHueFromMouse(float mouseY) {
        float hueY = this.y + 5.0F;
        this.hue = (Math.max(hueY, Math.min(mouseY, hueY + 68.0F)) - hueY) / 68.0F;
        this.hue = Math.max(0.0F, Math.min(1.0F, this.hue));
        this.updateSettingColor();
    }

    private void updateAlphaFromMouse(float mouseY) {
        if (this.setting.alphaBar) {
            float alphaY = this.y + 5.0F;
            this.alpha =
                    1.0F - (Math.max(alphaY, Math.min(mouseY, alphaY + 68.0F)) - alphaY) / 68.0F;
            this.alpha = Math.max(0.0F, Math.min(1.0F, this.alpha));
            this.updateSettingColor();
        }
    }

    public void updateHSBFromColor() {
        Color color = new Color(this.setting.get(), true);
        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        if (this.setting.alphaBar) {
            this.alpha = color.getAlpha() / 255.0F;
        } else {
            this.alpha = 1.0F;
            int rgb = this.setting.get() & 16777215;
            this.setting.set(0xFF000000 | rgb);
        }
    }

    private void pasteColorFromClipboard() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.keyboard == null) {
                return;
            }

            String clipboardText = mc.keyboard.getClipboard().trim();
            if (!clipboardText.matches("^#([A-Fa-f0-9]{6,8})$")) {
                return;
            }

            this.parseAndSetColor(clipboardText.substring(1).toUpperCase());
            this.pasteAnimation.setValue(0.0F);
            this.pasteAnimation.update(1.0F);
        } catch (Exception var3) {
        }
    }

    private void parseAndSetColor(String hex) {
        int a = 255;
        int r;
        int g;
        int b;
        if (hex.length() == 6) {
            r = Integer.parseInt(hex.substring(0, 2), 16);
            g = Integer.parseInt(hex.substring(2, 4), 16);
            b = Integer.parseInt(hex.substring(4, 6), 16);
        } else {
            try {
                r = Integer.parseInt(hex.substring(0, 2), 16);
                g = Integer.parseInt(hex.substring(2, 4), 16);
                b = Integer.parseInt(hex.substring(4, 6), 16);
                a = Integer.parseInt(hex.substring(6, 8), 16);
            } catch (Exception var7) {
                a = Integer.parseInt(hex.substring(0, 2), 16);
                r = Integer.parseInt(hex.substring(2, 4), 16);
                g = Integer.parseInt(hex.substring(4, 6), 16);
                b = Integer.parseInt(hex.substring(6, 8), 16);
            }
        }

        float[] hsb = Color.RGBtoHSB(r, g, b, null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        if (this.setting.alphaBar) {
            this.alpha = a / 255.0F;
        } else {
            this.alpha = 1.0F;
            a = 255;
        }

        this.setting.set(a << 24 | new Color(r, g, b).getRGB() & 16777215);
    }

    private void copyColorToClipboard() {
        Color color = new Color(this.setting.get(), true);
        String hex =
                String.format(
                        "#%02X%02X%02X%02X",
                        color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.keyboard != null) {
            mc.keyboard.setClipboard(hex);
        }

        this.copyAnimation.setValue(0.0F);
        this.copyAnimation.update(1.0F);
    }

    private void getColorFromScreen(float mouseX, float mouseY) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.getWindow() == null) {
                return;
            }

            Framebuffer framebuffer = mc.getFramebuffer();
            if (framebuffer == null) {
                return;
            }

            double guiScale = mc.getWindow().getScaleFactor();
            int fbX = (int) (mouseX * guiScale);
            int fbY = framebuffer.textureHeight - (int) (mouseY * guiScale) - 1;
            if (fbX < 0
                    || fbX >= framebuffer.textureWidth
                    || fbY < 0
                    || fbY >= framebuffer.textureHeight) {
                return;
            }

            ByteBuffer buffer = ByteBuffer.allocateDirect(3);
            GL11.glReadPixels(fbX, fbY, 1, 1, 6407, 5121, buffer);
            int r = buffer.get(0) & 255;
            int g = buffer.get(1) & 255;
            int b = buffer.get(2) & 255;
            float[] hsb = Color.RGBtoHSB(r, g, b, null);
            this.hue = hsb[0];
            this.saturation = hsb[1];
            this.brightness = hsb[2];
            int currentAlpha = this.setting.get() >> 24 & 0xFF;
            if (!this.setting.alphaBar) {
                currentAlpha = 255;
            }

            this.setting.set(currentAlpha << 24 | r << 16 | g << 8 | b);
        } catch (Exception var15) {
        }
    }

    private void updateSettingColor() {
        int alphaValue = (int) (this.alpha * 255.0F);
        if (!this.setting.alphaBar) {
            alphaValue = 255;
        }

        int newColor = Color.HSBtoRGB(this.hue, this.saturation, this.brightness);
        this.setting.set(alphaValue << 24 | newColor & 16777215);
    }

    public void onClose() {
        this.updateSettingColor();
        this.mouseReleased();
        this.eyeDropperActive = false;
        this.setColorPickMode(false);
        this.copyAnimation.setValue(0.0F);
        this.pasteAnimation.setValue(0.0F);
        this.pipetteAnimation.setValue(0.0F);
    }
}
