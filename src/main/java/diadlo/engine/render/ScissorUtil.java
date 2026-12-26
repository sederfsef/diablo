package diadlo.engine.render;

import net.minecraft.client.gui.DrawContext;

public class ScissorUtil {

    private ScissorUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public static void a(DrawContext context, float x, float y, float width, float height) {
        context.enableScissor((int) x, (int) y, (int) (x + width), (int) (y + height));
    }

    public static void a(DrawContext context) {
        context.disableScissor();
    }
}
