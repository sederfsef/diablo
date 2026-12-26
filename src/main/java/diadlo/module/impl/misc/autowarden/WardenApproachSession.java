package diadlo.module.impl.misc.autowarden;

import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class WardenApproachSession {
    private final WardenChestRoute route;
    private Vec3d waitPosition;
    private Vec3d approachPosition;
    private final int anarchy;
    private boolean atWaitPosition;
    private boolean approachReleased;
    private Object path;
    private int pathIndex;
    private boolean pathPrepared;

    public List path() {
        return (List) pathBody(this);
    }

    public boolean isPathPrepared() {
        return isPathPreparedBody(this);
    }

    public void setWaitPositionAndPath(Vec3d position, List path) {
        setWaitPositionAndPathBody(this, position, path);
    }

    public void clearPath() {
        clearPathBody(this);
    }

    public void setPath(List path) {
        setPathBody(this, path);
    }

    public Vec3d pathWaypoint(Vec3d position) {
        return (Vec3d) pathWaypointBody(this, position);
    }

    public WardenApproachSession(
            WardenChestRoute route, int anarchy, Vec3d waitPosition, Vec3d approachPosition) {
        this.route = route;
        this.anarchy = anarchy;
        this.waitPosition = waitPosition;
        this.approachPosition = approachPosition;
    }

    public WardenApproachSession(WardenChestRoute route, int anarchy, Vec3d approachPosition) {
        this(
                route,
                anarchy,
                new Vec3d(approachPosition.x, -25.0, approachPosition.z),
                approachPosition);
    }

    public boolean matches(Vec3d chest, int anarchy) {
        return matchesBody(this, chest, anarchy);
    }

    public boolean waiting() {
        return waitingBody(this);
    }

    public boolean isApproachReleased() {
        return isApproachReleasedBody(this);
    }

    public void releaseApproach() {
        releaseApproachBody(this);
    }

    public Vec3d waitPosition() {
        return (Vec3d) waitPositionBody(this);
    }

    public Vec3d approachPosition() {
        return (Vec3d) approachPositionBody(this);
    }

    public void updatePositions(Vec3d waitPosition, Vec3d approachPosition) {
        updatePositionsBody(this, waitPosition, approachPosition);
    }

    public Vec3d target(Vec3d position, double secondsUntilOpening, double releaseThresholdSeconds) {
        return (Vec3d) targetBody(this, position, secondsUntilOpening, releaseThresholdSeconds);
    }

    public static boolean waitingBody(Object instance) {
        return ((WardenApproachSession) instance).atWaitPosition
                && (!((WardenApproachSession) instance).approachReleased);
    }

    public static boolean isApproachReleasedBody(Object instance) {
        return ((WardenApproachSession) instance).approachReleased;
    }

    public static Object pathBody(Object instance) {
        return ((WardenApproachSession) instance).path;
    }

    public static Object targetBody(
            Object instance,
            Object position,
            double secondsUntilOpening,
            double releaseThresholdSeconds) {
        if (!((WardenApproachSession) instance).atWaitPosition) {
            Vec3d waitPosition = ((WardenApproachSession) instance).waitPosition;
            double var23 = ((Vec3d) position).squaredDistanceTo(waitPosition);

            int var27 =
                    var23 != 0.01
                            ? (!Double.isNaN(var23) && !Double.isNaN(0.01)
                                    ? Double.compare(var23, 0.01)
                                    : -1)
                            : 0;
            if (var27 > 0) {
                return ((WardenApproachSession) instance).waitPosition;
            }

            ((WardenApproachSession) instance).atWaitPosition = true;
        }

        if (!((WardenApproachSession) instance).approachReleased) {
            int var31 =
                    secondsUntilOpening != releaseThresholdSeconds
                            ? (!Double.isNaN(secondsUntilOpening)
                                            && !Double.isNaN(releaseThresholdSeconds)
                                    ? Double.compare(secondsUntilOpening, releaseThresholdSeconds)
                                    : -1)
                            : 0;
            if (var31 > 0) {
                return ((WardenApproachSession) instance).waitPosition;
            }
        }

        ((WardenApproachSession) instance).approachReleased = true;
        return ((WardenApproachSession) instance).approachPosition;
    }

    public static void releaseApproachBody(Object instance) {
        ((WardenApproachSession) instance).atWaitPosition = true;

        ((WardenApproachSession) instance).approachReleased = true;
    }

    public static Object approachPositionBody(Object instance) {
        return ((WardenApproachSession) instance).approachPosition;
    }

    public static boolean matchesBody(Object instance, Object chest, int var2) {
        int anarchy = ((WardenApproachSession) instance).anarchy;
        return (var2 == anarchy)
                && ((Vec3d) WardenChestRoute.chestBody(((WardenApproachSession) instance).route))
                        .equals(chest);
    }

    public static Object waitPositionBody(Object instance) {
        return ((WardenApproachSession) instance).waitPosition;
    }

    public static void setPathBody(Object instance, Object var1) {
        ((WardenApproachSession) instance).pathPrepared = true;
        ((WardenApproachSession) instance).path = var1;

        ((WardenApproachSession) instance).pathIndex = 0;
    }

    public static void setWaitPositionAndPathBody(Object instance, Object position, Object var2) {
        if (!((WardenApproachSession) instance).approachReleased) {
            ((WardenApproachSession) instance).waitPosition = (Vec3d) position;
        }

        setPathBody(instance, var2);
    }

    public static boolean isPathPreparedBody(Object instance) {
        return ((WardenApproachSession) instance).pathPrepared;
    }

    public static void clearPathBody(Object instance) {
        ((WardenApproachSession) instance).pathPrepared = false;

        ((WardenApproachSession) instance).path = (Object) null;

        ((WardenApproachSession) instance).pathIndex = 0;
    }

    public static void updatePositionsBody(Object instance, Object var1, Object var2) {
        Vec3d approachPosition = ((WardenApproachSession) instance).approachPosition;

        if (!((Vec3d) var2).equals(approachPosition)) {
            clearPathBody(instance);
        }

        ((WardenApproachSession) instance).approachPosition = (Vec3d) var2;

        if (!((WardenApproachSession) instance).approachReleased) {
            ((WardenApproachSession) instance).waitPosition = (Vec3d) var1;
        }
    }

    public static Object pathWaypointBody(Object instance, Object position) {
        Object var11 = instance;
        Object var12 = position;

        if (((WardenApproachSession) instance).path != null) {
            if (!((List) ((WardenApproachSession) instance).path).isEmpty()) {
                while (true) {
                    int pathIndex = ((WardenApproachSession) var11).pathIndex;

                    int var21 = ((List) ((WardenApproachSession) var11).path).size() - 1;
                    if (pathIndex >= var21) {
                        break;
                    }

                    Object path = ((WardenApproachSession) var11).path;
                    int pathIndex2 = ((WardenApproachSession) var11).pathIndex;
                    Object var24 = ((List) path).get(pathIndex2);
                    Vec3d var25 = (Vec3d) var24;
                    double var26 = ((Vec3d) var12).squaredDistanceTo(var25);

                    int var30 =
                            var26 != 0.36
                                    ? (!Double.isNaN(var26) && !Double.isNaN(0.36)
                                            ? Double.compare(var26, 0.36)
                                            : 1)
                                    : 0;
                    if (var30 >= 0) {
                        break;
                    }

                    int pathIndex3 = ((WardenApproachSession) var11).pathIndex + 1;
                    ((WardenApproachSession) var11).pathIndex = pathIndex3;
                }

                Object path2 = ((WardenApproachSession) var11).path;
                int pathIndex4 = ((WardenApproachSession) var11).pathIndex;
                Object var37 = ((List) path2).get(pathIndex4);
                return (Vec3d) var37;
            }
        }

        return ((WardenApproachSession) instance).approachPosition;
    }
}
