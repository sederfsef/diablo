package diadlo.module.impl.misc.autowarden;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

import java.util.Map;

import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class WardenRouteSelector {
    private final Map visitedByAnarchy;
    private final Map completedCyclesByAnarchy;
    private final MillisTimer 字楎;
    private final MillisTimer 字楏;
    private int 字楐;
    private Object selectedRoute;
    private double bestAimDistance;
    private boolean 字楓;
    private Object aimPosition;

    public WardenRouteSelector() {
        ClassInitialization.ensureInitialized(HashMap.class);

        this.visitedByAnarchy = new HashMap();
        ClassInitialization.ensureInitialized(HashMap.class);

        this.completedCyclesByAnarchy = new HashMap();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字楎 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字楏 = new MillisTimer();

        this.字楐 = -1;

        this.bestAimDistance = Double.POSITIVE_INFINITY;
    }

    public Vec3d aimPosition() {
        return (Vec3d) aimPositionBody(this);
    }

    public boolean 方峎(Vec3d var1) {
        return $vm$7287ca6708ee56fa(this, var1);
    }

    public void aim(Vec3d var1) {
        aimBody(this, var1);
    }

    public int completedCycles(int anarchy) {
        return completedCyclesBody(this, anarchy);
    }

    public void reset() {
        resetBody(this);
    }

    public void clearSelection() {
        clearSelectionBody(this);
    }

    public int visitedCount(int anarchy) {
        return visitedCountBody(this, anarchy);
    }

    public WardenChestRoute next(WardenWorldState var1, int var2, Vec3d var3) {
        return (WardenChestRoute) nextBody(this, var1, var2, var3);
    }

    // $VF: synthetic method
    private static double lambda$next$2(Vec3d var0, WardenChestRoute var1) {
        return $vm$334c2b16506efc12(var0, var1);
    }

    // $VF: synthetic method
    private static boolean lambda$next$1(Set var0, WardenChestRoute var1) {
        return $vm$9cd1e458a713cbde(var0, var1);
    }

    // $VF: synthetic method
    private static Set lambda$next$0(Integer var0) {
        return (Set) $vm$1859cace98bb1c62(var0);
    }

    // $VF: synthetic method
    private static Function<Integer, Set> 曥薐幓() {
        return $vm$lambdaFactory$1702();
    }

    // $VF: synthetic method
    private static BiFunction<Integer, Integer, Integer> 都栶睶() {
        return $vm$lambdaFactory$1703();
    }

    // $VF: synthetic method
    private static Predicate<WardenChestRoute> 訪柊钞(Set var0) {
        return $vm$lambdaFactory$1704(var0);
    }

    // $VF: synthetic method
    private static ToDoubleFunction 彃漵吇(Vec3d var0) {
        return $vm$lambdaFactory$1705(var0);
    }

    public static void aimBody(Object instance, Object var1) {
        ((WardenRouteSelector) instance).aimPosition = var1;
        double bestAimDistance = Double.POSITIVE_INFINITY;
        ((WardenRouteSelector) instance).bestAimDistance = bestAimDistance;
    }

    public static Object $vm$1859cace98bb1c62(Object var0) {
        ClassInitialization.ensureInitialized(HashSet.class);
        return new HashSet();
    }

    public static boolean $vm$9cd1e458a713cbde(Object var0, Object var1) {
        Object chestResult = WardenChestRoute.chestBody(var1);
        boolean var14 = ((Set) var0).contains(chestResult);
        boolean var15;
        var15 = !var14;

        return var15;
    }

    public static double $vm$334c2b16506efc12(Object var0, Object var1) {
        Object safeResult = WardenChestRoute.safeBody(var1);
        return ((Vec3d) var0).squaredDistanceTo((Vec3d) safeResult);
    }

    public static Object nextBody(Object instance, Object var1, int var2, Object var3) {
        Map visitedByAnarchy = ((WardenRouteSelector) instance).visitedByAnarchy;
        Integer var18 = var2;
        Function var19 = 曥薐幓();
        Object var20 = visitedByAnarchy.computeIfAbsent(var18, var19);
        Set var21 = (Set) var20;

        Iterator var24 = ((Map) WardenWorldState.chestsBody(var1, var2)).entrySet().iterator();

        while (true) {
            if (!var24.hasNext()) {
                if (((WardenRouteSelector) instance).字楐 != var2) {
                    clearSelectionBody(instance);
                    ((WardenRouteSelector) instance).字楐 = var2;
                }

                Object selectedRoute = ((WardenRouteSelector) instance).selectedRoute;
                label95:
                if (selectedRoute != null) {
                    Object aimPosition = ((WardenRouteSelector) instance).aimPosition;
                    double bestAimDistance =
                            FixedDepthRouteGeometry.distance((Vec3d) var3, (Vec3d) aimPosition);

                    double var42 = ((WardenRouteSelector) instance).bestAimDistance - 0.05;
                    int var44 =
                            bestAimDistance != var42
                                    ? (!Double.isNaN(bestAimDistance) && !Double.isNaN(var42)
                                            ? Double.compare(bestAimDistance, var42)
                                            : 1)
                                    : 0;
                    if (var44 < 0) {
                        ((WardenRouteSelector) instance).bestAimDistance = bestAimDistance;

                        MillisTimer.resetBody(((WardenRouteSelector) instance).字楏);
                    }

                    if (!((WardenRouteSelector) instance).字楓) {
                        Object aimPosition2 = ((WardenRouteSelector) instance).aimPosition;
                        double var48 = ((Vec3d) var3).squaredDistanceTo((Vec3d) aimPosition2);

                        int var52 =
                                var48 != 4.0
                                        ? (!Double.isNaN(var48) && !Double.isNaN(4.0)
                                                ? Double.compare(var48, 4.0)
                                                : 1)
                                        : 0;
                        if (var52 < 0) {
                            ((WardenRouteSelector) instance).字楓 = true;

                            MillisTimer.resetBody(((WardenRouteSelector) instance).字楎);
                        }
                    }

                    Object chestResult =
                            WardenChestRoute.chestBody(
                                    ((WardenRouteSelector) instance).selectedRoute);
                    boolean var57 = var21.contains(chestResult);
                    label75:
                    if (!var57) {
                        if (((WardenRouteSelector) instance).字楓) {
                            if (MillisTimer.hasElapsedBody(
                                    ((WardenRouteSelector) instance).字楎, 750L)) {
                                break label75;
                            }
                        }

                        if (!MillisTimer.hasElapsedBody(
                                ((WardenRouteSelector) instance).字楏, 2500L)) {
                            break label95;
                        }
                    }

                    Object chestsResult = WardenWorldState.chestsBody(var1, var2);

                    Object chestResult2 =
                            WardenChestRoute.chestBody(
                                    ((WardenRouteSelector) instance).selectedRoute);
                    Object var70 = ((Map) chestsResult).get(chestResult2);
                    WardenChestState var71 = (WardenChestState) var70;
                    if (var71 != null) {
                        if (((WardenRouteSelector) instance).字楓) {
                            if (MillisTimer.hasElapsedBody(
                                    ((WardenRouteSelector) instance).字楎, 750L)) {
                                WardenChestState.$vm$bcbe4fe875976b5b(var71);
                            }
                        }
                    }

                    Object chestResult3 =
                            WardenChestRoute.chestBody(
                                    ((WardenRouteSelector) instance).selectedRoute);
                    var21.add(chestResult3);

                    ((WardenRouteSelector) instance).selectedRoute = (Object) null;
                }

                if (((WardenRouteSelector) instance).selectedRoute != null) {
                    return ((WardenRouteSelector) instance).selectedRoute;
                } else {
                    int var82 = var21.size();

                    int var84 = WardenChestRoutes.ROUTES.size();
                    if (var82 == var84) {
                        Map completedCyclesByAnarchy =
                                ((WardenRouteSelector) instance).completedCyclesByAnarchy;
                        Integer var86 = var2;

                        Integer var88 = Integer.valueOf((byte) 1);
                        BiFunction var89 = 都栶睶();
                        completedCyclesByAnarchy.merge(var86, var88, var89);
                        var21.clear();

                        Iterator var92 =
                                ((Map) WardenWorldState.chestsBody(var1, var2))
                                        .entrySet()
                                        .iterator();

                        while (true) {
                            if (!var92.hasNext()) {
                                break;
                            }

                            Object var94 = var92.next();
                            Entry var95 = (Entry) var94;
                            Object var96 = var95.getValue();

                            if ($vm$204bca93255cf39f((WardenChestState) var96)) {
                                Object key = var95.getKey();
                                Vec3d var100 = (Vec3d) key;
                                var21.add(var100);
                            }
                        }
                    }

                    Stream var102 = WardenChestRoutes.ROUTES.stream();
                    Predicate var103 = 訪柊钞(var21);
                    Stream var104 = var102.filter(var103);

                    Comparator var106 = Comparator.comparingDouble(彃漵吇((Vec3d) var3));

                    Object var109 = var104.min(var106).orElse((Object) null);
                    WardenChestRoute selectedRoute2 = (WardenChestRoute) var109;
                    ((WardenRouteSelector) instance).selectedRoute = selectedRoute2;

                    if (((WardenRouteSelector) instance).selectedRoute == null) {
                        return null;
                    } else {
                        Object aimPosition3 =
                                WardenChestRoute.safeBody(
                                        ((WardenRouteSelector) instance).selectedRoute);
                        ((WardenRouteSelector) instance).aimPosition = aimPosition3;
                        Object aimPosition4 = ((WardenRouteSelector) instance).aimPosition;
                        double bestAimDistance2 =
                                FixedDepthRouteGeometry.distance((Vec3d) var3, (Vec3d) aimPosition4);
                        ((WardenRouteSelector) instance).bestAimDistance = bestAimDistance2;

                        MillisTimer.resetBody(((WardenRouteSelector) instance).字楏);

                        ((WardenRouteSelector) instance).字楓 = false;
                        return ((WardenRouteSelector) instance).selectedRoute;
                    }
                }
            }

            Object var26 = var24.next();
            Entry var27 = (Entry) var26;
            Object var28 = var27.getValue();

            if ($vm$204bca93255cf39f((WardenChestState) var28)) {
                Object key2 = var27.getKey();
                Vec3d var32 = (Vec3d) key2;
                var21.add(var32);
            }
        }
    }

    public static void resetBody(Object instance) {
        ((WardenRouteSelector) instance).completedCyclesByAnarchy.clear();

        ((WardenRouteSelector) instance).visitedByAnarchy.clear();
        clearSelectionBody(instance);
    }

    public static int visitedCountBody(Object instance, int anarchy) {
        Map visitedByAnarchy = ((WardenRouteSelector) instance).visitedByAnarchy;
        Integer var14 = anarchy;
        Set var15 = Set.of();
        Object orDefault = visitedByAnarchy.getOrDefault(var14, var15);

        return ((Set) orDefault).size();
    }

    public static boolean $vm$7287ca6708ee56fa(Object var0, Object var1) {
        return ((WardenRouteSelector) var0).字楓
                && (((WardenRouteSelector) var0).selectedRoute != null)
                && ((Vec3d) WardenChestRoute.chestBody(((WardenRouteSelector) var0).selectedRoute))
                        .equals(var1);
    }

    public static void clearSelectionBody(Object instance) {
        ((WardenRouteSelector) instance).字楐 = -1;

        ((WardenRouteSelector) instance).selectedRoute = (Object) null;

        ((WardenRouteSelector) instance).字楓 = false;
    }

    public static Object aimPositionBody(Object instance) {
        return ((WardenRouteSelector) instance).aimPosition;
    }

    public static int completedCyclesBody(Object instance, int anarchy) {
        Map completedCyclesByAnarchy = ((WardenRouteSelector) instance).completedCyclesByAnarchy;
        Integer var14 = anarchy;

        Integer var16 = Integer.valueOf((byte) 0);
        Object orDefault = completedCyclesByAnarchy.getOrDefault(var14, var16);

        return (Integer) orDefault;
    }

    public static boolean $vm$204bca93255cf39f(Object var0) {
        return !((!((WardenChestState) var0).字梐)
                && (!WardenChestState.$vm$2c03f6bb6a343468(var0))
                && (!WardenChestState.$vm$3c04fee8f6ca81e4(var0))
                && (!WardenChestState.$vm$6225e2b41f341d0d(var0)));
    }

    public static Function<Integer, Set> $vm$lambdaFactory$1702() {
        return WardenRouteSelector.RecoveredLambda1702.INSTANCE;
    }

    public static BiFunction<Integer, Integer, Integer> $vm$lambdaFactory$1703() {
        return WardenRouteSelector.RecoveredLambda1703.INSTANCE;
    }

    public static Predicate<WardenChestRoute> $vm$lambdaFactory$1704(Set var0) {
        return new WardenRouteSelector.RecoveredLambda1704(var0);
    }

    public static ToDoubleFunction $vm$lambdaFactory$1705(Vec3d var0) {
        return new WardenRouteSelector.RecoveredLambda1705(var0);
    }

    public static Set $vm$access$1879(Integer var0) {
        return lambda$next$0(var0);
    }

    public static boolean $vm$access$1880(Set var0, WardenChestRoute var1) {
        return lambda$next$1(var0, var1);
    }

    public static double $vm$access$1881(Vec3d var0, WardenChestRoute var1) {
        return lambda$next$2(var0, var1);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1702 implements Function {
        public static final WardenRouteSelector.RecoveredLambda1702 INSTANCE =
                new WardenRouteSelector.RecoveredLambda1702();

        @Override
        public Object apply(Object var1) {
            return WardenRouteSelector.$vm$access$1879((Integer) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1703 implements BiFunction {
        public static final WardenRouteSelector.RecoveredLambda1703 INSTANCE =
                new WardenRouteSelector.RecoveredLambda1703();

        @Override
        public Object apply(Object var1, Object var2) {
            return (Integer)
                    ((Object)
                            new Integer(
                                    Integer.sum(
                                            ((Number) ((Object) ((Integer) var1))).intValue(),
                                            ((Number) ((Object) ((Integer) var2))).intValue())));
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1704 implements Predicate {
        private final Set capture0;

        public RecoveredLambda1704(Set var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenRouteSelector.$vm$access$1880(this.capture0, (WardenChestRoute) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1705 implements ToDoubleFunction {
        private final Vec3d capture0;

        public RecoveredLambda1705(Vec3d var1) {
            this.capture0 = var1;
        }

        @Override
        public double applyAsDouble(Object var1) {
            return WardenRouteSelector.$vm$access$1881(this.capture0, (WardenChestRoute) var1);
        }
    }
}
