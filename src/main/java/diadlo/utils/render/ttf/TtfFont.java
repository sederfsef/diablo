package diadlo.utils.render.ttf;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import diadlo.renderengine.render.Renderer2D;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public final class TtfFont {
    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private static final int GLYPH_PADDING = 2;
    private final Font font;
    private final FontMetrics metrics;
    private final Map<Character, TtfFont.Glyph> glyphs = new HashMap<>();
    private final int ascent;
    private final int height;
    private static final int GLOW_MAX_PAD = 30;

    public TtfFont(Font font) {
        this.font = font;
        BufferedImage probe = new BufferedImage(1, 1, 2);
        Graphics2D g = probe.createGraphics();
        g.setFont(font);
        this.metrics = g.getFontMetrics();
        this.ascent = this.metrics.getAscent();
        this.height = this.metrics.getHeight();
        g.dispose();
    }

    public Font getFont() {
        return this.font;
    }

    public int getHeight() {
        return this.height;
    }

    public int getStringWidth(String text) {
        if (text != null && !text.isEmpty()) {
            int w = 0;

            for (int i = 0; i < text.length(); i++) {
                TtfFont.Glyph g = this.glyph(text.charAt(i));
                w += g.advance;
            }

            return w;
        } else {
            return 0;
        }
    }

    private TtfFont.Glyph glyph(char c) {
        TtfFont.Glyph cached = this.glyphs.get(c);
        if (cached != null) {
            return cached;
        } else {
            TtfFont.Glyph g = this.renderGlyph(c);
            this.glyphs.put(c, g);
            return g;
        }
    }

    private TtfFont.Glyph renderGlyph(char c) {
        int advance = this.metrics.charWidth(c);
        int boxW = Math.max(1, advance + 4);
        int boxH = Math.max(1, this.height + 4);
        BufferedImage img = new BufferedImage(boxW, boxH, 2);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setFont(this.font);
        g.setColor(new Color(255, 255, 255, 0));
        g.fillRect(0, 0, boxW, boxH);
        g.setColor(Color.WHITE);
        g.drawString(String.valueOf(c), 2, 2 + this.ascent);
        g.dispose();
        NativeImage native_ = new NativeImage(boxW, boxH, false);

        for (int y = 0; y < boxH; y++) {
            for (int x = 0; x < boxW; x++) {
                native_.setColorArgb(x, y, img.getRGB(x, y));
            }
        }

        String name = "ttf_glyph_" + COUNTER.incrementAndGet();
        Supplier<String> nameSupplier = () -> name;
        NativeImageBackedTexture tex = new NativeImageBackedTexture(nameSupplier, native_);
        tex.upload();
        Identifier id = Identifier.of("diadlo", "ttf_glyph/" + name);
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
        int glId = 0;
        if (tex.getGlTexture() instanceof GlTexture glTex) {
            glId = glTex.getGlId();
        }

        TtfFont.Glyph glyph = new TtfFont.Glyph();
        glyph.glId = glId;
        glyph.identifier = id;
        glyph.width = boxW;
        glyph.height = boxH;
        glyph.advance = advance;
        glyph.offsetX = -2;
        glyph.offsetY = -2;
        this.buildGlowTexture(glyph, img, boxW, boxH);
        return glyph;
    }

    private void buildGlowTexture(TtfFont.Glyph glyph, BufferedImage img, int boxW, int boxH) {
        int pad = Math.max(5, Math.min(30, Math.round(this.height * 0.5F)));
        int gw = boxW + pad * 2;
        int gh = boxH + pad * 2;
        float[] src = new float[gw * gh];

        for (int yy = 0; yy < boxH; yy++) {
            for (int xx = 0; xx < boxW; xx++) {
                int alpha = img.getRGB(xx, yy) >>> 24 & 0xFF;
                if (alpha != 0) {
                    src[(yy + pad) * gw + xx + pad] = alpha / 255.0F;
                }
            }
        }

        float sigma = pad * 0.5F;
        float[] blur = gaussianBlur(src, gw, gh, sigma);
        NativeImage glowImg = new NativeImage(gw, gh, false);

        for (int yy = 0; yy < gh; yy++) {
            for (int xxx = 0; xxx < gw; xxx++) {
                float v = blur[yy * gw + xxx];
                if (v > 1.0F) {
                    v = 1.0F;
                }

                v = (float) Math.pow(v, 0.75);
                int av = (int) (v * 255.0F + 0.5F);
                if (av < 0) {
                    av = 0;
                } else if (av > 255) {
                    av = 255;
                }

                glowImg.setColorArgb(xxx, yy, av << 24 | 16777215);
            }
        }

        String name = "ttf_glow_" + COUNTER.incrementAndGet();
        Supplier<String> nameSupplier = () -> name;
        NativeImageBackedTexture tex = new NativeImageBackedTexture(nameSupplier, glowImg);
        tex.upload();
        Identifier id = Identifier.of("diadlo", "ttf_glow/" + name);
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
        int glowGlId = 0;
        if (tex.getGlTexture() instanceof GlTexture glTex) {
            glowGlId = glTex.getGlId();
        }

        glyph.glowGlId = glowGlId;
        glyph.glowIdentifier = id;
        glyph.glowWidth = gw;
        glyph.glowHeight = gh;
        glyph.glowPad = pad;
    }

    private static float[] gaussianBlur(float[] src, int w, int h, float sigma) {
        int radius = Math.max(1, (int) Math.ceil(sigma * 3.0F));
        float[] kernel = new float[radius * 2 + 1];
        float twoSigma2 = 2.0F * sigma * sigma;
        float sum = 0.0F;

        for (int i = -radius; i <= radius; i++) {
            float v = (float) Math.exp(-(i * i) / twoSigma2);
            kernel[i + radius] = v;
            sum += v;
        }

        for (int i = 0; i < kernel.length; i++) {
            kernel[i] /= sum;
        }

        float[] tmp = new float[w * h];

        for (int y = 0; y < h; y++) {
            int row = y * w;

            for (int x = 0; x < w; x++) {
                float acc = 0.0F;

                for (int k = -radius; k <= radius; k++) {
                    int sx = x + k;
                    if (sx < 0) {
                        sx = 0;
                    } else if (sx >= w) {
                        sx = w - 1;
                    }

                    acc += src[row + sx] * kernel[k + radius];
                }

                tmp[row + x] = acc;
            }
        }

        float[] out = new float[w * h];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float acc = 0.0F;

                for (int k = -radius; k <= radius; k++) {
                    int sy = y + k;
                    if (sy < 0) {
                        sy = 0;
                    } else if (sy >= h) {
                        sy = h - 1;
                    }

                    acc += tmp[sy * w + x] * kernel[k + radius];
                }

                out[y * w + x] = acc;
            }
        }

        return out;
    }

    public float drawString(Renderer2D renderer, String text, float x, float y, int color) {
        if (text != null && !text.isEmpty()) {
            float curX = x;

            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                TtfFont.Glyph g = this.glyph(c);
                if (g.glId != 0) {
                    renderer.drawImage(
                            g.glId,
                            curX + g.offsetX,
                            y + g.offsetY,
                            (float) g.width,
                            (float) g.height,
                            color);
                }

                curX += g.advance;
            }

            return curX - x;
        } else {
            return 0.0F;
        }
    }

    public float drawStringWithGlow(Renderer2D renderer, String text, float x, float y, int color) {
        return this.drawStringWithGlow(renderer, text, x, y, color, 1.0F);
    }

    public float drawStringWithGlow(
            Renderer2D renderer, String text, float x, float y, int color, float intensity) {
        this.drawGlow(renderer, text, x, y, color, intensity);
        return this.drawString(renderer, text, x, y, color);
    }

    public void drawGlow(Renderer2D renderer, String text, float x, float y, int color) {
        this.drawGlow(renderer, text, x, y, color, 1.0F);
    }

    public void drawGlow(
            Renderer2D renderer, String text, float x, float y, int color, float intensity) {
        if (text != null && !text.isEmpty()) {
            int rgb = color & 16777215;
            int baseAlpha = color >>> 24 & 0xFF;
            if (baseAlpha > 0 && !(intensity <= 0.0F)) {
                double time = System.currentTimeMillis() / 1000.0;
                float pulse =
                        0.82F + 0.18F * (float) (0.5 + 0.5 * Math.sin(time * 2.41660973353061));
                float base = baseAlpha * intensity * pulse;
                int aInner = clampByte(base * 0.24F);
                int aOuter = clampByte(base * 0.1F);
                if (aInner > 0 || aOuter > 0) {
                    int tintInner = aInner << 24 | rgb;
                    int tintOuter = aOuter << 24 | rgb;
                    float curX = x;

                    for (int i = 0; i < text.length(); i++) {
                        TtfFont.Glyph g = this.glyph(text.charAt(i));
                        if (g.glowGlId != 0) {
                            if (aOuter > 0) {
                                this.drawGlowQuad(renderer, g, curX, y, 1.85F, tintOuter);
                            }

                            if (aInner > 0) {
                                this.drawGlowQuad(renderer, g, curX, y, 1.0F, tintInner);
                            }
                        }

                        curX += g.advance;
                    }
                }
            }
        }
    }

    private void drawGlowQuad(
            Renderer2D renderer, TtfFont.Glyph g, float baseX, float baseY, float scale, int tint) {
        float gx = baseX + g.offsetX - g.glowPad;
        float gy = baseY + g.offsetY - g.glowPad;
        float cx = gx + g.glowWidth / 2.0F;
        float cy = gy + g.glowHeight / 2.0F;
        float w = g.glowWidth * scale;
        float h = g.glowHeight * scale;
        renderer.drawImage(g.glowGlId, cx - w / 2.0F, cy - h / 2.0F, w, h, tint);
    }

    private static int clampByte(float v) {
        int i = (int) (v + 0.5F);
        if (i < 0) {
            return 0;
        } else {
            return i > 255 ? 255 : i;
        }
    }

    public float drawCenteredString(
            Renderer2D renderer, String text, float cx, float y, int color) {
        float w = this.getStringWidth(text);
        return this.drawString(renderer, text, cx - w / 2.0F, y, color);
    }

    public float drawCenteredStringWithGlow(
            Renderer2D renderer, String text, float cx, float y, int color) {
        float w = this.getStringWidth(text);
        return this.drawStringWithGlow(renderer, text, cx - w / 2.0F, y, color);
    }

    public float drawRightString(Renderer2D renderer, String text, float cx, float y, int color) {
        float w = this.getStringWidth(text);
        return this.drawString(renderer, text, cx - w, y, color);
    }

    private static final class Glyph {
        int glId;
        Identifier identifier;
        int width;
        int height;
        int advance;
        int offsetX;
        int offsetY;
        int glowGlId;
        Identifier glowIdentifier;
        int glowWidth;
        int glowHeight;
        int glowPad;
    }
}
