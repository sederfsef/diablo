package diadlo.module.impl.misc.autowarden;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class WardenPathFallback {
    private static final int STATIONARY_TICKS = 10;
    private static final double DIRECT_CHECK_DISTANCE = 24.0;
    private final CollisionPathPlanner planner;
    private final MillisTimer progressTimer;
    private Object requestedTarget;
    private Object plannerTarget;
    private Object lastPosition;
    private double bestDistance;
    private int stationaryTicks;

    public WardenPathFallback() {
        ClassInitialization.ensureInitialized(CollisionPathPlanner.class);

        this.planner = new CollisionPathPlanner();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.progressTimer = new MillisTimer();
    }

    public void reset() {
        resetBody(this);
    }

    public void pause() {
        pauseBody(this);
    }

    public boolean hasTimedOut() {
        return hasTimedOutBody(this);
    }

    public void resetProgressTimer() {
        resetProgressTimerBody(this);
    }

    public double speed(double requestedSpeed) {
        return speedBody(this, requestedSpeed);
    }

    public Vec3d aim(
            ClientPlayerEntity player,
            Vec3d directTarget,
            Vec3d requestedTarget,
            boolean unusedFlag,
            boolean allowNearDirectTarget) {
        return (Vec3d)
                aimBody(
                        this,
                        player,
                        directTarget,
                        requestedTarget,
                        unusedFlag,
                        allowNearDirectTarget);
    }

    public static void pauseBody(Object instance) {
        ((WardenPathFallback) instance).lastPosition = (Object) null;

        ((WardenPathFallback) instance).stationaryTicks = 0;
    }

    public static void resetBody(Object instance) {
        CollisionPathPlanner.resetBody(((WardenPathFallback) instance).planner);

        ((WardenPathFallback) instance).requestedTarget = (Object) null;
        pauseBody(instance);
    }

    public static double speedBody(Object instance, double requestedSpeed) {
        return requestedSpeed;
    }

    public static boolean hasTimedOutBody(Object instance) {
        return (((WardenPathFallback) instance).requestedTarget != null)
                && MillisTimer.hasElapsedBody(((WardenPathFallback) instance).progressTimer, 8000L);
    }

    public static void resetProgressTimerBody(Object instance) {
        MillisTimer.resetBody(((WardenPathFallback) instance).progressTimer);
    }

    public static Object aimBody(
            Object instance,
            Object player,
            Object directTarget,
            Object var3,
            boolean unusedFlag,
            boolean allowNearDirectTarget) {
        boolean var15;
        Object plannerTarget;
        Vec3d lastPosition;
        plannerTarget = directTarget;
        var15 = allowNearDirectTarget;
        lastPosition = ((ClientPlayerEntity) player).getEntityPos();
        Object requestedTarget = ((WardenPathFallback) instance).requestedTarget;
        label166:
        if (requestedTarget != null) {
            double var23 =
                    ((Vec3d) ((WardenPathFallback) instance).requestedTarget)
                            .squaredDistanceTo((Vec3d) var3);

            int var27 =
                    var23 != 16.0
                            ? (!Double.isNaN(var23) && !Double.isNaN(16.0)
                                    ? Double.compare(var23, 16.0)
                                    : -1)
                            : 0;
            if (var27 <= 0) {
                Object plannerTarget2 = ((WardenPathFallback) instance).plannerTarget;
                double var29 = lastPosition.squaredDistanceTo((Vec3d) plannerTarget2);

                int var33 =
                        var29 != 0.01
                                ? (!Double.isNaN(var29) && !Double.isNaN(0.01)
                                        ? Double.compare(var29, 0.01)
                                        : 1)
                                : 0;
                if (var33 >= 0) {
                    break label166;
                }
            }

            CollisionPathPlanner.resetBody(((WardenPathFallback) instance).planner);

            ((WardenPathFallback) instance).requestedTarget = (Object) null;
            pauseBody(instance);
        }

        if (((WardenPathFallback) instance).requestedTarget == null) {
            if (var15) {
                double var37 = lastPosition.squaredDistanceTo((Vec3d) directTarget);

                int var41 =
                        var37 != 1.0
                                ? (!Double.isNaN(var37) && !Double.isNaN(1.0)
                                        ? Double.compare(var37, 1.0)
                                        : 1)
                                : 0;
                if (var41 < 0) {
                    pauseBody(instance);
                    return directTarget;
                }
            }

            double var42 = lastPosition.squaredDistanceTo((Vec3d) directTarget);

            int var46 =
                    var42 != 0.0025
                            ? (!Double.isNaN(var42) && !Double.isNaN(0.0025)
                                    ? Double.compare(var42, 0.0025)
                                    : -1)
                            : 0;
            boolean var47;
            var47 = var46 > 0;

            int stationaryTicks;
            label126:
            {
                if (var47) {
                    if (((WardenPathFallback) instance).lastPosition != null) {
                        Object lastPosition2 = ((WardenPathFallback) instance).lastPosition;
                        double var52 = lastPosition.squaredDistanceTo((Vec3d) lastPosition2);

                        int var56 =
                                var52 != 4.0E-4
                                        ? (!Double.isNaN(var52) && !Double.isNaN(4.0E-4)
                                                ? Double.compare(var52, 4.0E-4)
                                                : 1)
                                        : 0;
                        if (var56 < 0) {
                            stationaryTicks = ((WardenPathFallback) instance).stationaryTicks + 1;
                            break label126;
                        }
                    }
                }

                stationaryTicks = 0;
            }

            ((WardenPathFallback) instance).stationaryTicks = stationaryTicks;
            ((WardenPathFallback) instance).lastPosition = lastPosition;
            if (!var47) {
                return directTarget;
            }

            if (((WardenPathFallback) instance).stationaryTicks < 10) {
                Object directCheckTargetResult = directCheckTargetBody(lastPosition, directTarget);

                if (CollisionPathPlanner.clear(
                        (ClientPlayerEntity) player, lastPosition, (Vec3d) directCheckTargetResult)) {
                    return directTarget;
                }
            }

            label103:
            {
                CollisionPathPlanner.resetBody(((WardenPathFallback) instance).planner);
                ((WardenPathFallback) instance).requestedTarget = var3;
                double y = ((Vec3d) directTarget).y;
                double y2 = lastPosition.y;
                double var71 = y - y2;

                int var75 =
                        var71 != 2.0
                                ? (!Double.isNaN(var71) && !Double.isNaN(2.0)
                                        ? Double.compare(var71, 2.0)
                                        : -1)
                                : 0;
                if (var75 > 0) {
                    double x = ((Vec3d) directTarget).x;
                    double x2 = lastPosition.x;
                    double var80 = x - x2;
                    double z = ((Vec3d) directTarget).z;
                    double z2 = lastPosition.z;
                    double var86 = z - z2;
                    double var88 = Math.hypot(var80, var86);

                    int var92 =
                            var88 != 1.0E-6
                                    ? (!Double.isNaN(var88) && !Double.isNaN(1.0E-6)
                                            ? Double.compare(var88, 1.0E-6)
                                            : 1)
                                    : 0;
                    if (var92 < 0) {
                        break label103;
                    }
                }

                plannerTarget = var3;
            }

            ((WardenPathFallback) instance).plannerTarget = plannerTarget;
            double positiveInfinity = Double.POSITIVE_INFINITY;
            ((WardenPathFallback) instance).bestDistance = positiveInfinity;

            MillisTimer.resetBody(((WardenPathFallback) instance).progressTimer);

            ((WardenPathFallback) instance).stationaryTicks = 0;
        }

        Object plannerTarget3 = ((WardenPathFallback) instance).plannerTarget;
        double bestDistance = lastPosition.distanceTo((Vec3d) plannerTarget3);

        double var104 = ((WardenPathFallback) instance).bestDistance - 0.5;
        int var106 =
                bestDistance != var104
                        ? (!Double.isNaN(bestDistance) && !Double.isNaN(var104)
                                ? Double.compare(bestDistance, var104)
                                : 1)
                        : 0;
        if (var106 < 0) {
            ((WardenPathFallback) instance).bestDistance = bestDistance;

            MillisTimer.resetBody(((WardenPathFallback) instance).progressTimer);
        }

        CollisionPathPlanner planner = ((WardenPathFallback) instance).planner;
        Object plannerTarget4 = ((WardenPathFallback) instance).plannerTarget;
        return CollisionPathPlanner.aimBody(planner, player, plannerTarget4);
    }

    public static Object directCheckTargetBody(Object from, Object target) {
        Object var12 = target;
        Vec3d var13 = ((Vec3d) target).subtract((Vec3d) from);
        double var14 = var13.length();

        int var18 =
                var14 != 24.0
                        ? (!Double.isNaN(var14) && !Double.isNaN(24.0)
                                ? Double.compare(var14, 24.0)
                                : -1)
                        : 0;
        if (var18 > 0) {
            double var21 = 24.0 / var14;
            Vec3d var23 = var13.multiply(var21);
            var12 = ((Vec3d) from).add(var23);
        }

        return var12;
    }
}
