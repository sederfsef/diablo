package diadlo.ui.gui.additionals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.BlurUtil;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

public class Searcher {
    private float x;
    private float y;
    private float width;
    private float height;
    private String text = "";
    private boolean focused = false;
    private boolean activated = false;
    private boolean isTextSelected = false;
    private long cursorAnimationStart = 0L;

    public Searcher(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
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
        return this.height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public String getText() {
        return this.text;
    }

    public void setText(String text) {
        this.text = text != null ? text : "";
    }

    public boolean isFocused() {
        return this.focused;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public void render(MatrixStack stack) {
        BlurUtil.drawBlurredRoundedRectangle(
                this.x,
                this.y,
                this.width,
                this.height,
                5.0F,
                ThemeEditor.getColor(ThemeSettings.MAIN),
                1.0F);
        RenderUtil.drawOutlineRectangle(
                this.x,
                this.y,
                this.width,
                this.height,
                5.0F,
                ThemeEditor.getColor(ThemeSettings.OUTLINE),
                ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F);
        String displayText = this.text.isEmpty() && !this.focused ? "Поиск..." : this.text;
        float textX = this.x + 5.0F;
        float maxWidth = this.width - 10.0F;
        if (!this.text.isEmpty() && Fonts.sf_medium[14].getWidth(displayText) > maxWidth) {
            while (Fonts.sf_medium[14].getWidth(displayText) > maxWidth
                    && displayText.length() > 1) {
                displayText = displayText.substring(1);
            }
        }

        float cursorX;
        if (this.text.isEmpty() && !this.focused) {
            cursorX = textX + Fonts.sf_medium[14].getWidth("Поиск...");
        } else {
            cursorX = textX + Fonts.sf_medium[14].getWidth(displayText);
        }

        float rightBound = this.x + this.width - 5.0F;
        if (cursorX > rightBound) {
            cursorX = rightBound;
        }

        if (this.activated) {
            long now = System.currentTimeMillis();
            if (this.cursorAnimationStart == 0L) {
                this.cursorAnimationStart = now;
            }

            float alpha =
                    (float)
                                            Math.sin(
                                                    (float)
                                                                    ((now
                                                                                    - this
                                                                                            .cursorAnimationStart)
                                                                            % 1000L)
                                                            / 500.0F
                                                            * Math.PI)
                                    * 0.5F
                            + 0.5F;
            float cursorWidth = 3.0F;
            RenderUtil.drawMinecraftRectangle(
                    stack,
                    cursorX,
                    this.y + this.height - 4.0F,
                    cursorWidth,
                    0.5F,
                    ColorUtil.applyOpacity(-1, (int) (alpha * 255.0F)));
        } else {
            this.cursorAnimationStart = 0L;
        }

        float fontH = Fonts.sf_medium[14].getHeight();
        float textY = this.y + (this.height - fontH) / 2.0F + 0.8F;
        Fonts.sf_medium[14].drawString(
                stack,
                displayText,
                textX + 1.0F,
                textY,
                this.text.isEmpty() && !this.focused
                        ? ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE)
                        : ThemeEditor.getColor(ThemeSettings.TEXT));
    }

    public boolean mouseClicked(float mouseX, float mouseY) {
        boolean wasFocused = this.focused;
        this.focused =
                mouseX >= this.x
                        && mouseX <= this.x + this.width - 1.0F
                        && mouseY >= this.y
                        && mouseY <= this.y + this.height - 1.0F;
        if (this.focused && !wasFocused) {
            this.activated = true;
            this.cursorAnimationStart = System.currentTimeMillis();
            this.isTextSelected = false;
        } else if (!this.focused) {
            this.activated = false;
            this.isTextSelected = false;
        }

        return this.focused;
    }

    public void charTyped(char codePoint) {
        if (this.focused && this.activated) {
            if (this.isTextSelected) {
                this.text = String.valueOf(codePoint);
                this.isTextSelected = false;
            } else if (!Character.isISOControl(codePoint) && this.text.length() < 30) {
                this.text = this.text + codePoint;
            }
        }
    }

    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.focused && this.activated) {
            if (keyCode == 65 && (modifiers & 2) != 0) {
                if (!this.text.isEmpty()) {
                    this.isTextSelected = true;
                }

                return;
            }

            if (keyCode == 67 && (modifiers & 2) != 0) {
                if (this.isTextSelected && !this.text.isEmpty()) {
                    MinecraftClient.getInstance().keyboard.setClipboard(this.text);
                }

                return;
            }

            if (keyCode == 86 && (modifiers & 2) != 0) {
                String clipboardText = MinecraftClient.getInstance().keyboard.getClipboard();
                if (clipboardText != null && !clipboardText.isEmpty()) {
                    if (this.isTextSelected) {
                        this.text = "";
                        this.isTextSelected = false;
                    }

                    int remainingChars = 30 - this.text.length();
                    if (remainingChars > 0) {
                        this.text =
                                this.text
                                        + clipboardText.substring(
                                                0,
                                                Math.min(remainingChars, clipboardText.length()));
                    }
                }

                return;
            }

            if (keyCode == 259 && !this.text.isEmpty()) {
                if (this.isTextSelected) {
                    this.text = "";
                    this.isTextSelected = false;
                } else {
                    this.text = this.text.substring(0, this.text.length() - 1);
                }

                return;
            }

            if (keyCode == 257 || keyCode == 256) {
                this.activated = false;
                this.focused = false;
                this.isTextSelected = false;
            }
        }
    }
}
