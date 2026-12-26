package diadlo.utils.player;

public final class FarmRules {
    private FarmRules() {}
    public static boolean harvest(boolean cane, boolean caneBelow) { return cane && caneBelow; }
    public static boolean retreat(double distance, boolean primed, boolean charged) {
        return distance < (primed ? (charged ? 11 : 8) : 3.6);
    }
    public static float[] movement(double dx, double dz, float yaw) {
        double length = Math.hypot(dx, dz);
        if (length < 0.00001) return new float[] {0, 0};
        double angle = Math.toRadians(yaw);
        return new float[] {(float) ((-Math.sin(angle) * dx + Math.cos(angle) * dz) / length),
                            (float) ((Math.cos(angle) * dx + Math.sin(angle) * dz) / length)};
    }
}
