package diadlo.ui.gui.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

import diadlo.module.api.setting.impl.StringSetting;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

public class StringElement extends Element {
    private final StringSetting modSetting;
    private final diadlo.ui.gui.setting.StringSetting guiSetting;
    private String inputText;
    public boolean isFocused = false;
    private boolean isTextSelected = false;
    private long cursorAnimationStart = 0L;
    private final AnimationUtil caretFadeAnimation =
            new AnimationUtil(0.0F, 12.0F, Easings.SINE_OUT);

    public StringElement(StringSetting setting) {
        this.modSetting = setting;
        this.guiSetting = null;
        this.inputText = setting.get() != null ? setting.get() : "";
    }

    public StringElement(diadlo.ui.gui.setting.StringSetting setting) {
        this.guiSetting = setting;
        this.modSetting = null;
        this.inputText = setting.get() != null ? setting.get() : "";
    }

    public String getName() {
        return this.modSetting != null
                ? this.modSetting.getName()
                : (this.guiSetting != null ? this.guiSetting.getName() : "");
    }

    public void setInputText(String text) {
        this.inputText = text == null ? "" : text;
        if (this.modSetting != null) {
            this.modSetting.setValue(this.inputText);
        }

        if (this.guiSetting != null) {
            this.guiSetting.setValue(this.inputText);
        }
    }

    public String getInputText() {
        return this.inputText;
    }

    public boolean isFocused() {
        return this.isFocused;
    }

    @Override
    public void render(MatrixStack matrixStack, float mouseX, float mouseY, float alpha) {
        super.render(matrixStack, mouseX, mouseY, alpha);
        this.setHeight(18.0F);
        String name = this.getName();
        String displayText = this.inputText.isEmpty() ? name : this.inputText;
        boolean isEmpty = this.inputText.isEmpty();
        float inputWidth = this.getWidth() - 25.0F;
        RenderUtil.drawRoundedRectangle(
                this.getX() + 5.0F,
                this.getY() + 4.0F,
                inputWidth,
                13.0F,
                2.5F,
                ColorUtil.applyOpacity(
                        ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE),
                        ThemeEditor.getAlpha(ThemeSettings.BUTTON_INACTIVE) / 255.0F * alpha));
        if (this.isTextSelected && !isEmpty) {
            int textWidth = (int) Math.min(Fonts.sf_medium[13].getWidth(displayText), 71.0F);
            RenderUtil.drawMinecraftRectangle(
                    matrixStack,
                    this.getX() + 7.0F,
                    this.getY() + 6.0F,
                    textWidth + 1,
                    8.0F,
                    ColorUtil.applyOpacity(ColorUtil.getColor(26, 53, 255), 255.0F * alpha));
        }

        int cursorX;
        if (isEmpty) {
            cursorX = (int) (this.getX() + 7.0F);
        } else {
            int textWidth = (int) Math.min(Fonts.sf_medium[13].getWidth(displayText), 70.0F);
            cursorX = (int) (this.getX() + 8.0F + textWidth);
            int rightBound = (int) (this.getX() + 5.0F + inputWidth - 2.0F);
            if (cursorX > rightBound) {
                cursorX = rightBound;
            }
        }

        long now = System.currentTimeMillis();
        if (this.cursorAnimationStart == 0L) {
            this.cursorAnimationStart = now;
        }

        float blinkAlpha =
                (float)
                                        Math.sin(
                                                (float) ((now - this.cursorAnimationStart) % 1000L)
                                                        / 500.0F
                                                        * Math.PI)
                                * 0.5F
                        + 0.5F;
        this.caretFadeAnimation.update(this.isFocused ? 1.0F : 0.0F);
        if (!this.isFocused) {
            this.isTextSelected = false;
        }

        float caretFade = this.caretFadeAnimation.getValue();
        if (caretFade > 0.01F) {
            float finalAlpha = blinkAlpha * caretFade;
            RenderUtil.drawMinecraftRectangle(
                    matrixStack,
                    cursorX,
                    this.getY() + 6.0F,
                    0.5F,
                    8.0F,
                    ColorUtil.applyOpacity(-1, (int) (finalAlpha * 255.0F)));
        }

        while (Fonts.sf_medium[13].getWidth(displayText) > 71.0F && !displayText.isEmpty()) {
            displayText = displayText.substring(1);
        }

        Fonts.sf_medium[13].drawString(
                matrixStack,
                displayText,
                this.getX() + 8.0F,
                this.getY() + 9.0F,
                this.inputText.isEmpty()
                        ? ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE),
                                ThemeEditor.getAlpha(ThemeSettings.TEXT_INACTIVE) / 255.0F * alpha)
                        : ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.TEXT),
                                ThemeEditor.getAlpha(ThemeSettings.TEXT) / 255.0F * alpha));
        if (this.modSetting != null) {
            this.modSetting.set(this.inputText);
        }

        if (this.guiSetting != null) {
            this.guiSetting.set(this.inputText);
        }
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        boolean isHovered = this.isHovered(mouseX, mouseY);
        if (isHovered) {
            this.isFocused = true;
            this.isTextSelected = false;
            this.cursorAnimationStart = System.currentTimeMillis();
        } else if (this.isFocused) {
            this.isFocused = false;
            this.isTextSelected = false;
            if (this.modSetting != null) {
                this.modSetting.setValue(this.inputText);
            }

            if (this.guiSetting != null) {
                this.guiSetting.setValue(this.inputText);
            }
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(float mouseX, float mouseY, int button) {
        if (this.isFocused && !this.isHovered(mouseX, mouseY)) {
            this.isFocused = false;
            this.isTextSelected = false;
            if (this.modSetting != null) {
                this.modSetting.setValue(this.inputText);
            }

            if (this.guiSetting != null) {
                this.guiSetting.setValue(this.inputText);
            }
        }

        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean isHovered(float mouseX, float mouseY) {
        return mouseX >= this.getX() + 5.0F
                && mouseX <= this.getX() + this.getWidth() - 5.0F
                && mouseY >= this.getY() + 4.0F
                && mouseY <= this.getY() + 15.0F;
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.isFocused) {
            if (keyCode == 257 || keyCode == 256) {
                this.isFocused = false;
                this.isTextSelected = false;
                if (this.modSetting != null) {
                    this.modSetting.setValue(this.inputText);
                }

                if (this.guiSetting != null) {
                    this.guiSetting.setValue(this.inputText);
                }

                return;
            }

            if (keyCode == 65 && (modifiers & 2) != 0) {
                this.isTextSelected = true;
                return;
            }

            if (keyCode == 67 && (modifiers & 2) != 0) {
                if (this.isTextSelected && !this.inputText.isEmpty()) {
                    MinecraftClient.getInstance().keyboard.setClipboard(this.inputText);
                }

                return;
            }

            if (keyCode == 86 && (modifiers & 2) != 0) {
                String clipboardText = MinecraftClient.getInstance().keyboard.getClipboard();
                if (clipboardText != null && !clipboardText.isEmpty()) {
                    if (this.isTextSelected) {
                        this.inputText = "";
                        this.isTextSelected = false;
                    }

                    int maxLen = this.getName().equals("Название") ? 16 : 100;
                    int remainingChars = maxLen - this.inputText.length();
                    if (remainingChars > 0) {
                        this.inputText =
                                this.inputText
                                        + clipboardText.substring(
                                                0,
                                                Math.min(remainingChars, clipboardText.length()));
                    }
                }

                return;
            }

            if (keyCode == 259) {
                if (this.isTextSelected) {
                    this.inputText = "";
                    this.isTextSelected = false;
                } else if (!this.inputText.isEmpty()) {
                    this.inputText = this.inputText.substring(0, this.inputText.length() - 1);
                }

                return;
            }
        }

        super.keyPressed(keyCode, scanCode, modifiers);
    }

    public void clearText() {
        this.inputText = "";
        if (this.modSetting != null) {
            this.modSetting.setValue("");
        }

        if (this.guiSetting != null) {
            this.guiSetting.setValue("");
        }

        this.isFocused = false;
        this.isTextSelected = false;
    }

    @Override
    public void charTyped(char codePoint, int modifiers) {
        if (this.isFocused) {
            if (this.isTextSelected) {
                this.inputText = String.valueOf(codePoint);
                this.isTextSelected = false;
            } else {
                int maxLen = this.getName().equals("Название") ? 16 : 100;
                if (this.inputText.length() < maxLen) {
                    this.inputText = this.inputText + codePoint;
                }
            }
        }

        super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean isVisible() {
        if (this.modSetting != null) {
            return this.modSetting.isVisible();
        } else {
            return this.guiSetting != null ? this.guiSetting.isVisible() : true;
        }
    }
}
