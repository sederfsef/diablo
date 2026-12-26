package diadlo.utils.render;

import diadlo.Diadlo;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.math.ScaleHelper;

public class ScissorUtil {
    public static void start(float x, float y, float width, float height) {
        Renderer2D r = Diadlo.getRenderer2D();
        float scale = ScaleHelper.getScale();
        if (r != null) {
            r.pushClipRect(x * scale, y * scale, width * scale, height * scale);
        }
    }

    public static void end() {
        Renderer2D r = Diadlo.getRenderer2D();
        if (r != null) {
            r.popClipRect();
        }
    }
}
