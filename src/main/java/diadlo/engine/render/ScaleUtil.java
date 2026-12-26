package diadlo.engine.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.Window;

import diadlo.engine.core.Interface;

public class ScaleUtil implements Interface {

    private ScaleUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public static void a(DrawContext context, int scale) {
        Window window = aM_.getWindow();
        int previous = window.getScaleFactor();
        int target = window.calculateScaleFactor(scale, aM_.forcesUnicodeFont());
        window.setScaleFactor(target);
        context.getMatrices().pushMatrix();
        if (previous != 0) {
            context.getMatrices().scale((float) target / previous, (float) target / previous);
        }
    }

    public static void a(DrawContext context) {
        context.getMatrices().popMatrix();
        aM_.getWindow()
                .setScaleFactor(
                        aM_.getWindow()
                                .calculateScaleFactor(
                                        (Integer) aM_.options.getGuiScale().getValue(),
                                        aM_.forcesUnicodeFont()));
    }

    public static void b(DrawContext context) {
        a(context, (Integer) aM_.options.getGuiScale().getValue());
    }

    public static void c(DrawContext context) {
        context.getMatrices().popMatrix();
        aM_.getWindow()
                .setScaleFactor(aM_.getWindow().calculateScaleFactor(2, aM_.forcesUnicodeFont()));
    }
}
