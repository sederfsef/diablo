package diadlo.ui.gui.font;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.render.ScissorUtil;
import diadlo.utils.render.text.FontObject;

import java.util.List;

public class StyledFont {
    private final FontObject fontObject;
    private final float size;

    public StyledFont(FontObject fontObject, float size) {
        this.fontObject = fontObject;
        this.size = size;
    }

    public float getBaselineOffset() {
        return this.size / 2.0F * 0.53F;
    }

    public void drawString(MatrixStack matrixStack, String text, float x, float y, int color) {
        if (text != null && !text.isEmpty()) {
            Renderer2D r = RenderUtil.get();
            if (r != null && this.fontObject != null) {
                r.text(this.fontObject, text, x, y + this.getBaselineOffset(), this.size, color);
            }
        }
    }

    public void drawCenteredString(
            MatrixStack matrixStack, String text, float x, float y, int color) {
        if (text != null && !text.isEmpty()) {
            Renderer2D r = RenderUtil.get();
            if (r != null && this.fontObject != null) {
                r.textCenter(
                        this.fontObject, x, y + this.getBaselineOffset(), this.size, text, color);
            }
        }
    }

    public void drawText(MatrixStack matrixStack, Text text, float x, float y, int defaultColor) {
        if (text != null) {
            Renderer2D r = RenderUtil.get();
            if (r != null && this.fontObject != null) {
                float drawY = y + this.getBaselineOffset();
                List<Text> siblings = text.getSiblings();
                if (siblings != null && !siblings.isEmpty()) {
                    float currentX = x;

                    for (Text sibling : siblings) {
                        String str = sibling.getString();
                        if (!str.isEmpty()) {
                            int color = defaultColor;
                            if (sibling.getStyle() != null
                                    && sibling.getStyle().getColor() != null) {
                                int rgb = sibling.getStyle().getColor().getRgb();
                                int alpha = defaultColor >> 24 & 0xFF;
                                if (alpha == 0) {
                                    alpha = 255;
                                }

                                color = alpha << 24 | rgb & 16777215;
                            }

                            r.text(this.fontObject, str, currentX, drawY, this.size, color);
                            currentX += this.getWidth(str);
                        }
                    }
                } else {
                    int color = defaultColor;
                    if (text.getStyle() != null && text.getStyle().getColor() != null) {
                        int rgb = text.getStyle().getColor().getRgb();
                        int alpha = defaultColor >> 24 & 0xFF;
                        if (alpha == 0) {
                            alpha = 255;
                        }

                        color = alpha << 24 | rgb & 16777215;
                    }

                    r.text(this.fontObject, text.getString(), x, drawY, this.size, color);
                }
            }
        }
    }

    public void drawScrolledString(
            MatrixStack matrixStack,
            String text,
            float x,
            float y,
            float maxWidth,
            int color,
            boolean isHovered,
            StyledFont.TextScrollState scrollState) {
        if (text != null && !text.isEmpty()) {
            float textWidth = this.getWidth(text);
            float fontHeight = this.getHeight();
            if (textWidth <= maxWidth) {
                this.drawString(matrixStack, text, x, y, color);
            } else {
                ScissorUtil.start(x, y - 2.0F, maxWidth, fontHeight + 4.0F);
                long currentTime = System.currentTimeMillis();
                float speed = 40.0F;
                float loopWidth = textWidth + 14.0F;
                float scrollDuration = loopWidth / speed * 1000.0F;
                float pauseDuration = 600.0F;
                float totalCycle = scrollDuration + pauseDuration;
                float scrollOffset = 0.0F;
                if (scrollState != null) {
                    if (isHovered && !scrollState.isScrolling) {
                        scrollState.scrollStartTime = currentTime;
                        scrollState.isScrolling = true;
                    }

                    if (scrollState.isScrolling) {
                        long elapsed = currentTime - scrollState.scrollStartTime;
                        if ((float) elapsed < totalCycle) {
                            if ((float) elapsed < scrollDuration) {
                                scrollOffset = (float) elapsed / 1000.0F * speed;
                            } else {
                                scrollOffset = 0.0F;
                            }
                        } else {
                            scrollState.isScrolling = false;
                            scrollOffset = 0.0F;
                        }
                    }
                }

                this.drawString(matrixStack, text, x - scrollOffset, y, color);
                if (scrollOffset > 0.0F) {
                    this.drawString(matrixStack, text, x - scrollOffset + loopWidth, y, color);
                }

                ScissorUtil.end();
            }
        }
    }

    public float getWidth(String text) {
        if (text != null && !text.isEmpty()) {
            Renderer2D r = RenderUtil.get();
            if (r != null && this.fontObject != null) {
                try {
                    return r.measureText(this.fontObject, text, this.size).width;
                } catch (Exception var4) {
                }
            }

            return text.length() * (this.size * 0.55F);
        } else {
            return 0.0F;
        }
    }

    public float getHeight() {
        return this.size / 2.0F * 0.6F;
    }

    public static class TextScrollState {
        public boolean isScrolling = false;
        public long scrollStartTime = 0L;
    }
}
