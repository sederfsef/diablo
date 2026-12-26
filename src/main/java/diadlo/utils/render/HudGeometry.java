package diadlo.utils.render;

public final class HudGeometry {
    private HudGeometry() {}
    public static float scale(double global, double individual) {
        double value = global * individual;
        return Double.isFinite(value) ? (float) Math.clamp(value, 0.05, 25) : 1;
    }
    public static boolean contains(float mouseX, float mouseY, float x, float y,
                                   float width, float height, float scale) {
        return mouseX >= x && mouseX <= x + width * scale
                && mouseY >= y && mouseY <= y + height * scale;
    }
}
