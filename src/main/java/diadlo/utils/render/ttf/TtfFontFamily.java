package diadlo.utils.render.ttf;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

import diadlo.renderengine.render.Renderer2D;

import java.awt.Font;
import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public final class TtfFontFamily {
    private static final String NAMESPACE = "diadlo";
    private final String fileName;
    private final Map<Float, TtfFont> sizeCache = new HashMap<>();

    public TtfFontFamily(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return this.fileName;
    }

    public TtfFont size(float size) {
        TtfFont cached = this.sizeCache.get(size);
        if (cached != null) {
            return cached;
        } else {
            Font awt =
                    TtfFontUtil.load(Identifier.of("diadlo", "fonts/ttf/" + this.fileName), size);
            if (awt == null) {
                awt = TtfFontUtil.load(Identifier.of("diadlo", "fonts/" + this.fileName), size);
            }

            if (awt == null) {
                awt = new Font("Arial", 0, Math.max(1, Math.round(size)));
            }

            TtfFont font = new TtfFont(awt);
            this.sizeCache.put(size, font);
            return font;
        }
    }

    public float drawString(Renderer2D r, String text, float x, float y, float size, int color) {
        return this.size(size).drawString(r, text, x, y, color);
    }

    public float drawStringWithGlow(
            Renderer2D r, String text, float x, float y, float size, int color) {
        return this.size(size).drawStringWithGlow(r, text, x, y, color);
    }

    public float drawStringWithGlow(
            Renderer2D r, String text, float x, float y, float size, int color, float intensity) {
        return this.size(size).drawStringWithGlow(r, text, x, y, color, intensity);
    }

    public void drawGlow(Renderer2D r, String text, float x, float y, float size, int color) {
        this.size(size).drawGlow(r, text, x, y, color);
    }

    public float drawCenteredString(
            Renderer2D r, String text, float cx, float y, float size, int color) {
        return this.size(size).drawCenteredString(r, text, cx, y, color);
    }

    public float drawCenteredStringWithGlow(
            Renderer2D r, String text, float cx, float y, float size, int color) {
        return this.size(size).drawCenteredStringWithGlow(r, text, cx, y, color);
    }

    public float drawRightString(
            Renderer2D r, String text, float cx, float y, float size, int color) {
        return this.size(size).drawRightString(r, text, cx, y, color);
    }

    public float getStringWidth(String text, float size) {
        return this.size(size).getStringWidth(text);
    }

    public float getHeight(float size) {
        return this.size(size).getHeight();
    }
}
