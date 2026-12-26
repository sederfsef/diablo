package diadlo.module.impl.misc.autowarden;

import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public record WardenChestRoute(Vec3d chest, Vec3d approach, Vec3d safe) {
    public WardenChestRoute(Vec3d chest, Vec3d approach, Vec3d safe) {
        this.chest = chest;
        this.approach = approach;
        this.safe = safe;
    }

    @Override
    public final String toString() {
        return (String) toStringBody(this);
    }

    @Override
    public final int hashCode() {
        return hashCodeBody(this);
    }

    @Override
    public final boolean equals(Object var1) {
        return equalsBody(this, var1);
    }

    public Vec3d chest() {
        return (Vec3d) chestBody(this);
    }

    public Vec3d approach() {
        return (Vec3d) approachBody(this);
    }

    public Vec3d safe() {
        return (Vec3d) safeBody(this);
    }

    // $VF: synthetic method
    private static String 祜熺镻(WardenChestRoute var0) {
        return RecordMethods.toString(
                var0, WardenChestRoute.class, "chest;approach;safe", "1:chest\n1:approach\n1:safe");
    }

    // $VF: synthetic method
    private static int 藷誄粡(WardenChestRoute var0) {
        return RecordMethods.hashCode(
                var0, WardenChestRoute.class, "chest;approach;safe", "1:chest\n1:approach\n1:safe");
    }

    // $VF: synthetic method
    private static boolean 鍒貨砳(WardenChestRoute var0, Object var1) {
        return RecordMethods.equals(
                var0,
                var1,
                WardenChestRoute.class,
                "chest;approach;safe",
                "1:chest\n1:approach\n1:safe");
    }

    public static Object approachBody(Object instance) {
        return ((WardenChestRoute) instance).approach;
    }

    public static Object chestBody(Object instance) {
        return ((WardenChestRoute) instance).chest;
    }

    public static boolean equalsBody(Object instance, Object var1) {
        return 鍒貨砳((WardenChestRoute) instance, var1);
    }

    public static int hashCodeBody(Object instance) {
        return 藷誄粡((WardenChestRoute) instance);
    }

    public static Object safeBody(Object instance) {
        return ((WardenChestRoute) instance).safe;
    }

    public static Object toStringBody(Object instance) {
        return 祜熺镻((WardenChestRoute) instance);
    }
}
