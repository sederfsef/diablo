package diadlo.module.impl.misc.autowarden;

import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public record WardenHome(String name, Vec3d position, int anarchy, MillisTimer cooldown) {
    public WardenHome(String name, Vec3d position, int anarchy, MillisTimer cooldown) {
        this.name = name;
        this.position = position;
        this.anarchy = anarchy;
        this.cooldown = cooldown;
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

    public String name() {
        return (String) nameBody(this);
    }

    public Vec3d position() {
        return (Vec3d) positionBody(this);
    }

    public int anarchy() {
        return anarchyBody(this);
    }

    public MillisTimer cooldown() {
        return (MillisTimer) cooldownBody(this);
    }

    // $VF: synthetic method
    private static String 宨詛俯(WardenHome var0) {
        return RecordMethods.toString(
                var0,
                WardenHome.class,
                "name;position;anarchy;cooldown",
                "1:name\n1:position\n1:anarchy\n1:cooldown");
    }

    // $VF: synthetic method
    private static int 綜鬱餱(WardenHome var0) {
        return RecordMethods.hashCode(
                var0,
                WardenHome.class,
                "name;position;anarchy;cooldown",
                "1:name\n1:position\n1:anarchy\n1:cooldown");
    }

    // $VF: synthetic method
    private static boolean 郋姖汫(WardenHome var0, Object var1) {
        return RecordMethods.equals(
                var0,
                var1,
                WardenHome.class,
                "name;position;anarchy;cooldown",
                "1:name\n1:position\n1:anarchy\n1:cooldown");
    }

    public static int anarchyBody(Object instance) {
        return ((WardenHome) instance).anarchy;
    }

    public static Object cooldownBody(Object instance) {
        return ((WardenHome) instance).cooldown;
    }

    public static boolean equalsBody(Object instance, Object var1) {
        return 郋姖汫((WardenHome) instance, var1);
    }

    public static int hashCodeBody(Object instance) {
        return 綜鬱餱((WardenHome) instance);
    }

    public static Object nameBody(Object instance) {
        return ((WardenHome) instance).name;
    }

    public static Object positionBody(Object instance) {
        return ((WardenHome) instance).position;
    }

    public static Object toStringBody(Object instance) {
        return 宨詛俯((WardenHome) instance);
    }
}
