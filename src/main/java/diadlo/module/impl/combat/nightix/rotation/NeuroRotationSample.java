package diadlo.module.impl.combat.nightix.rotation;

import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public record NeuroRotationSample(
        int tick,
        int targetId,
        float yaw,
        float pitch,
        float targetYaw,
        float targetPitch,
        float sizeYaw,
        float sizePitch,
        float distance,
        float cooldown,
        boolean ground,
        boolean attack) {
    public NeuroRotationSample mirrored() {
        return (NeuroRotationSample) mirroredBody(this);
    }

    public boolean finite() {
        return finiteBody(this);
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
    public final boolean equals(Object other) {
        return equalsBody(this, other);
    }

    public int tick() {
        return tickBody(this);
    }

    public int targetId() {
        return targetIdBody(this);
    }

    public float yaw() {
        return yawBody(this);
    }

    public float pitch() {
        return pitchBody(this);
    }

    public float targetYaw() {
        return targetYawBody(this);
    }

    public float targetPitch() {
        return targetPitchBody(this);
    }

    public float sizeYaw() {
        return sizeYawBody(this);
    }

    public float sizePitch() {
        return sizePitchBody(this);
    }

    public float distance() {
        return distanceBody(this);
    }

    public float cooldown() {
        return cooldownBody(this);
    }

    public boolean ground() {
        return groundBody(this);
    }

    public boolean attack() {
        return attackBody(this);
    }

    // $VF: synthetic method
    private static String recordToString(NeuroRotationSample sample) {
        return RecordMethods.toString(
                sample,
                NeuroRotationSample.class,
                "tick;targetId;yaw;pitch;targetYaw;targetPitch;sizeYaw;sizePitch;distance;cooldown;ground;attack",
                "1:tick\n1:targetId\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:sizeYaw\n1:sizePitch\n1:distance\n1:cooldown\n1:ground\n1:attack");
    }

    // $VF: synthetic method
    private static int recordHashCode(NeuroRotationSample sample) {
        return RecordMethods.hashCode(
                sample,
                NeuroRotationSample.class,
                "tick;targetId;yaw;pitch;targetYaw;targetPitch;sizeYaw;sizePitch;distance;cooldown;ground;attack",
                "1:tick\n1:targetId\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:sizeYaw\n1:sizePitch\n1:distance\n1:cooldown\n1:ground\n1:attack");
    }

    // $VF: synthetic method
    private static boolean recordEquals(NeuroRotationSample sample, Object other) {
        return RecordMethods.equals(
                sample,
                other,
                NeuroRotationSample.class,
                "tick;targetId;yaw;pitch;targetYaw;targetPitch;sizeYaw;sizePitch;distance;cooldown;ground;attack",
                "1:tick\n1:targetId\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:sizeYaw\n1:sizePitch\n1:distance\n1:cooldown\n1:ground\n1:attack");
    }

    public static boolean attackBody(Object instance) {
        return ((NeuroRotationSample) instance).attack;
    }

    public static float cooldownBody(Object instance) {
        return ((NeuroRotationSample) instance).cooldown;
    }

    public static float distanceBody(Object instance) {
        return ((NeuroRotationSample) instance).distance;
    }

    public static boolean equalsBody(Object instance, Object other) {
        return recordEquals((NeuroRotationSample) instance, other);
    }

    public static boolean finiteBody(Object instance) {
        if (!Float.isFinite(((NeuroRotationSample) instance).yaw)) return false;
        if (!Float.isFinite(((NeuroRotationSample) instance).pitch)) return false;
        if (!Float.isFinite(((NeuroRotationSample) instance).targetYaw)) return false;
        if (!Float.isFinite(((NeuroRotationSample) instance).targetPitch)) return false;
        if (!Float.isFinite(((NeuroRotationSample) instance).sizeYaw)) return false;
        if (!Float.isFinite(((NeuroRotationSample) instance).sizePitch)) return false;
        if (!Float.isFinite(((NeuroRotationSample) instance).distance)) return false;
        if (!Float.isFinite(((NeuroRotationSample) instance).cooldown)) return false;
        float pitch = ((NeuroRotationSample) instance).pitch;
        float var28 = -90.5F;
        int var29 =
                pitch != var28
                        ? (!Float.isNaN(pitch) && !Float.isNaN(var28)
                                ? Float.compare(pitch, var28)
                                : -1)
                        : 0;
        if (!(var29 >= 0)) return false;
        float pitch2 = ((NeuroRotationSample) instance).pitch;
        int var32 =
                pitch2 != 90.5F
                        ? (!Float.isNaN(pitch2) && !Float.isNaN(90.5F)
                                ? Float.compare(pitch2, 90.5F)
                                : 1)
                        : 0;
        if (!(var32 <= 0)) return false;
        float sizeYaw = ((NeuroRotationSample) instance).sizeYaw;
        int var35 =
                sizeYaw != 0.0F
                        ? (!Float.isNaN(sizeYaw) && !Float.isNaN(0.0F)
                                ? Float.compare(sizeYaw, 0.0F)
                                : -1)
                        : 0;
        if (!(var35 > 0)) return false;
        float sizePitch = ((NeuroRotationSample) instance).sizePitch;
        int var38 =
                sizePitch != 0.0F
                        ? (!Float.isNaN(sizePitch) && !Float.isNaN(0.0F)
                                ? Float.compare(sizePitch, 0.0F)
                                : -1)
                        : 0;
        if (!(var38 > 0)) return false;
        float sizeYaw2 = ((NeuroRotationSample) instance).sizeYaw;
        int var41 =
                sizeYaw2 != 90.0F
                        ? (!Float.isNaN(sizeYaw2) && !Float.isNaN(90.0F)
                                ? Float.compare(sizeYaw2, 90.0F)
                                : 1)
                        : 0;
        if (!(var41 < 0)) return false;
        float sizePitch2 = ((NeuroRotationSample) instance).sizePitch;
        int var44 =
                sizePitch2 != 90.0F
                        ? (!Float.isNaN(sizePitch2) && !Float.isNaN(90.0F)
                                ? Float.compare(sizePitch2, 90.0F)
                                : 1)
                        : 0;
        if (!(var44 < 0)) return false;
        float distance = ((NeuroRotationSample) instance).distance;
        int var47 =
                distance != 0.0F
                        ? (!Float.isNaN(distance) && !Float.isNaN(0.0F)
                                ? Float.compare(distance, 0.0F)
                                : -1)
                        : 0;
        if (!(var47 >= 0)) return false;
        float distance2 = ((NeuroRotationSample) instance).distance;
        int var50 =
                distance2 != 64.0F
                        ? (!Float.isNaN(distance2) && !Float.isNaN(64.0F)
                                ? Float.compare(distance2, 64.0F)
                                : 1)
                        : 0;
        return var50 < 0;
    }

    public static boolean groundBody(Object instance) {
        return ((NeuroRotationSample) instance).ground;
    }

    public static int hashCodeBody(Object instance) {
        return recordHashCode((NeuroRotationSample) instance);
    }

    public static Object mirroredBody(Object instance) {
        ClassInitialization.ensureInitialized(NeuroRotationSample.class);
        int tick = ((NeuroRotationSample) instance).tick;
        int targetId = ((NeuroRotationSample) instance).targetId;

        float var14 = -((NeuroRotationSample) instance).yaw;
        float pitch = ((NeuroRotationSample) instance).pitch;

        float var17 = -((NeuroRotationSample) instance).targetYaw;
        float targetPitch = ((NeuroRotationSample) instance).targetPitch;
        float sizeYaw = ((NeuroRotationSample) instance).sizeYaw;
        float sizePitch = ((NeuroRotationSample) instance).sizePitch;
        float distance = ((NeuroRotationSample) instance).distance;
        float cooldown = ((NeuroRotationSample) instance).cooldown;
        boolean ground = ((NeuroRotationSample) instance).ground;
        boolean attack = ((NeuroRotationSample) instance).attack;
        return new NeuroRotationSample(
                tick,
                targetId,
                var14,
                pitch,
                var17,
                targetPitch,
                sizeYaw,
                sizePitch,
                distance,
                cooldown,
                ground,
                attack);
    }

    public static float pitchBody(Object instance) {
        return ((NeuroRotationSample) instance).pitch;
    }

    public static float sizePitchBody(Object instance) {
        return ((NeuroRotationSample) instance).sizePitch;
    }

    public static float sizeYawBody(Object instance) {
        return ((NeuroRotationSample) instance).sizeYaw;
    }

    public static int targetIdBody(Object instance) {
        return ((NeuroRotationSample) instance).targetId;
    }

    public static float targetPitchBody(Object instance) {
        return ((NeuroRotationSample) instance).targetPitch;
    }

    public static float targetYawBody(Object instance) {
        return ((NeuroRotationSample) instance).targetYaw;
    }

    public static int tickBody(Object instance) {
        return ((NeuroRotationSample) instance).tick;
    }

    public static Object toStringBody(Object instance) {
        return recordToString((NeuroRotationSample) instance);
    }

    public static float yawBody(Object instance) {
        return ((NeuroRotationSample) instance).yaw;
    }
}
