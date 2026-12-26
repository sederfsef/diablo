package recovery;

import diadlo.utils.render.HudGeometry;

public final class HudSmoke {
    public static void run() {
        if (HudGeometry.scale(2, 1.5) != 3 || HudGeometry.scale(0.5, 0.5) != 0.25F)
            throw new AssertionError("Independent HUD scaling");
        if (HudGeometry.scale(Double.NaN, 1) != 1 || HudGeometry.scale(1, Double.POSITIVE_INFINITY) != 1)
            throw new AssertionError("Invalid HUD profile scale");
        if (!HudGeometry.contains(190, 60, 10, 20, 100, 30, 2)
                || HudGeometry.contains(211, 60, 10, 20, 100, 30, 2)
                || HudGeometry.contains(90, 30, 10, 20, 100, 30, 0.5F))
            throw new AssertionError("HUD hit regions follow rendered scale");
        System.out.println("PASS: independent HUD scales, invalid profile values and scaled hit regions");
    }
}
