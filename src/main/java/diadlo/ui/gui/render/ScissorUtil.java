package diadlo.ui.gui.render;

import diadlo.renderengine.render.Renderer2D;

public class ScissorUtil {
    public static void start(float x, float y, float width, float height) {
        Renderer2D r = RenderUtil.get();
        if (r != null) {
            r.pushClipRect(x, y, Math.max(0.0F, width), Math.max(0.0F, height));
        }
    }

    public static void end() {
        Renderer2D r = RenderUtil.get();
        if (r != null) {
            r.popClipRect();
        }
    }
}
