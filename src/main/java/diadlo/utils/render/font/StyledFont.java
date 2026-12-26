package diadlo.utils.render.font;

import net.minecraft.text.Text;

import diadlo.Diadlo;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.math.ScaleHelper;
import diadlo.utils.render.text.FontObject;

import java.util.List;

public class StyledFont {
    private final FontObject fontObject;
    private final float size;

    public StyledFont(FontObject fontObject, float size) {
        this.fontObject = fontObject;
        this.size = size;
    }

    public float drawString(Object matrices, String text, double x, double y, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && text != null && !text.isEmpty() && this.fontObject != null) {
            float fontOffset = this.size * 0.24F * scale;
            r.text(
                    this.fontObject,
                    (float) x * scale,
                    (float) y * scale + fontOffset,
                    this.size * scale,
                    text,
                    color);
            return this.getWidth(text);
        } else {
            return 0.0F;
        }
    }

    public float drawString(Object matrices, Object textComponent, double x, double y, int color) {
        if (textComponent == null) {
            return 0.0F;
        } else {
            return textComponent instanceof Text t
                    ? this.drawText(matrices, t, x, y, color)
                    : this.drawString(matrices, textComponent.toString(), x, y, color);
        }
    }

    public float drawText(
            Object matrices, Object textComponent, double x, double y, int defaultColor) {
        if (textComponent == null) {
            return 0.0F;
        } else {
            if (textComponent instanceof Text text) {
                Renderer2D r = Diadlo.getRenderer2D();
                float scale = ScaleHelper.getScale();
                if (r != null && this.fontObject != null) {
                    float curX = (float) x;
                    float fontOffset = this.size * 0.24F * scale;
                    float yy = (float) y * scale + fontOffset;
                    int baseAlpha = defaultColor >> 24 & 0xFF;
                    if (baseAlpha == 0) {
                        baseAlpha = 255;
                    }

                    List<Text> siblings = text.getSiblings();
                    if (!siblings.isEmpty()) {
                        for (Text sibling : siblings) {
                            String part = sibling.getString();
                            if (!part.isEmpty()) {
                                int charColor = defaultColor;
                                if (sibling.getStyle() != null
                                        && sibling.getStyle().getColor() != null) {
                                    int rgb = sibling.getStyle().getColor().getRgb();
                                    charColor = baseAlpha << 24 | rgb & 16777215;
                                }

                                r.text(
                                        this.fontObject,
                                        curX * scale,
                                        yy,
                                        this.size * scale,
                                        part,
                                        charColor);
                                curX += this.getWidth(part);
                            }
                        }

                        return curX - (float) x;
                    }

                    String str = text.getString();
                    r.text(
                            this.fontObject,
                            (float) x * scale,
                            yy,
                            this.size * scale,
                            str,
                            defaultColor);
                    return this.getWidth(str);
                }
            }

            return this.drawString(matrices, textComponent.toString(), x, y, defaultColor);
        }
    }

    public void drawCenteredString(Object matrices, String text, double x, double y, int color) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && text != null && !text.isEmpty() && this.fontObject != null) {
            float fontOffset = this.size * 0.24F * scale;
            r.textCenter(
                    this.fontObject,
                    (float) x * scale,
                    (float) y * scale + fontOffset,
                    this.size * scale,
                    text,
                    color);
        }
    }

    public void drawStringWithFadeCutoff(
            Object matrices, String text, double x, double y, int color, int maxChars) {
        if (text != null) {
            String str = text.length() > maxChars ? text.substring(0, maxChars) : text;
            this.drawString(matrices, str, x, y, color);
        }
    }

    public float getWidth(String text) {
        if (text != null && !text.isEmpty()) {
            Renderer2D r = Diadlo.getRenderer2D();
            float scale = ScaleHelper.getScale();
            if (r != null && this.fontObject != null) {
                try {
                    return r.measureText(this.fontObject, text, this.size * scale).width / scale;
                } catch (Exception var5) {
                }
            }

            return text.length() * (this.size * 0.55F);
        } else {
            return 0.0F;
        }
    }

    public float getHeight() {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null && this.fontObject != null) {
            try {
                return r.measureText(this.fontObject, "A", this.size * scale).height / scale;
            } catch (Exception var4) {
            }
        }

        return this.size;
    }
}
