package diadlo.module.impl.misc.autowarden;

import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class FixedDepthRouteGeometry {
    private FixedDepthRouteGeometry() {}

    public static Vec3d nextWaypoint(Vec3d origin, Vec3d target) {
        return (Vec3d) nextWaypointBody(origin, target);
    }

    public static Vec3d cappedDelta(Vec3d origin, Vec3d target, double maxDistance) {
        return (Vec3d) cappedDeltaBody(origin, target, maxDistance);
    }

    public static double distance(Vec3d origin, Vec3d target) {
        return distanceBody(origin, target);
    }

    public static double distanceBody(Object origin, Object target) {
        double x = ((Vec3d) target).x;
        double x2 = ((Vec3d) origin).x;
        double var17 = x - x2;
        double z = ((Vec3d) target).z;
        double z2 = ((Vec3d) origin).z;
        double var23 = z - z2;
        double var25 = Math.hypot(var17, var23);

        int var29 =
                var25 != 0.0
                        ? (!Double.isNaN(var25) && !Double.isNaN(0.0)
                                ? Double.compare(var25, 0.0)
                                : -1)
                        : 0;
        double var36;
        if (var29 == 0) {
            double y = ((Vec3d) target).y;
            double y2 = ((Vec3d) origin).y;

            var36 = Math.abs(y - y2);
        } else {
            double var46 = Math.abs(((Vec3d) origin).y + 25.0) + var25;

            double var54 = Math.abs(((Vec3d) target).y + 25.0);
            var36 = var46 + var54;
        }

        return var36;
    }

    public static Object nextWaypointBody(Object origin, Object target) {
        double x = ((Vec3d) target).x;
        double x2 = ((Vec3d) origin).x;
        double var17 = x - x2;
        double z = ((Vec3d) target).z;
        double z2 = ((Vec3d) origin).z;
        double var23 = z - z2;
        double var25 = Math.hypot(var17, var23);

        int var29 =
                var25 != 0.0
                        ? (!Double.isNaN(var25) && !Double.isNaN(0.0)
                                ? Double.compare(var25, 0.0)
                                : -1)
                        : 0;
        if (var29 == 0) {
            return target;
        } else {
            double y = ((Vec3d) origin).y;
            double var32 = -25.0;
            int var34 =
                    y != var32
                            ? (!Double.isNaN(y) && !Double.isNaN(var32)
                                    ? Double.compare(y, var32)
                                    : -1)
                            : 0;
            if (var34 == 0) {
                ClassInitialization.ensureInitialized(Vec3d.class);
                double x3 = ((Vec3d) target).x;
                double y2 = ((Vec3d) origin).y;
                double z3 = ((Vec3d) target).z;
                return new Vec3d(x3, y2, z3);
            } else {
                ClassInitialization.ensureInitialized(Vec3d.class);
                double x4 = ((Vec3d) origin).x;
                double var44 = -25.0;
                double z4 = ((Vec3d) origin).z;
                return new Vec3d(x4, var44, z4);
            }
        }
    }

    public static Object cappedDeltaBody(Object origin, Object target, double maxDistance) {
        Vec3d var17 = ((Vec3d) target).subtract((Vec3d) origin);
        double var18 = var17.length();
        int var20 =
                var18 != maxDistance
                        ? (!Double.isNaN(var18) && !Double.isNaN(maxDistance)
                                ? Double.compare(var18, maxDistance)
                                : 1)
                        : 0;
        double var21;
        if (var20 <= 0) {
            var21 = 1.0;
        } else {
            var21 = maxDistance / var18;
        }

        return Vec3d.ZERO.lerp(var17, var21);
    }
}
