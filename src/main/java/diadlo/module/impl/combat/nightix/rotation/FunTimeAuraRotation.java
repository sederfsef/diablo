package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.lang.reflect.Array;
import java.util.Random;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class FunTimeAuraRotation {
    private static final int NO_TARGET = Integer.MIN_VALUE;
    private final FunTimeRotationDriver driver;
    private int targetId;

    FunTimeAuraRotation() {
        ClassInitialization.ensureInitialized(FunTimeRotationDriver.class);
        ClassInitialization.ensureInitialized(Random.class);
        Random random = new Random();

        this.driver = new FunTimeRotationDriver(random);

        this.targetId = Integer.MIN_VALUE;
    }

    void reset(float yaw, float pitch) {
        resetBody(this, yaw, pitch);
    }

    void onAttack() {
        onAttackBody(this);
    }

    void onMiss() {
        onMissBody(this);
    }

    void allowMiss(boolean allowed) {
        allowMissBody(this, allowed);
    }

    boolean missCycle() {
        return missCycleBody(this);
    }

    void apply(AuraRotationController var1, Vec3d var2, Box var3, int var4, int var5, double var6) {
        applyBody(this, var1, var2, var3, var4, var5, var6);
    }

    public static void allowMissBody(Object instance, boolean allowed) {
        FunTimeRotationDriver.allowMissBody(((FunTimeAuraRotation) instance).driver, allowed);
    }

    public static void applyBody(
            Object instance,
            Object var1,
            Object var2,
            Object var3,
            int var4,
            int var5,
            double var6) {
        try {
            AuraRotationController.clearSmoothVisualStateBody(var1);
            int var25 = ((FunTimeAuraRotation) instance).targetId;
            if (var4 != var25) {
                int var26 = ((FunTimeAuraRotation) instance).targetId;
                int minValue = Integer.MIN_VALUE;
                if (var26 != minValue) {
                    FunTimeRotationDriver.retargetBody(((FunTimeAuraRotation) instance).driver);
                }

                ((FunTimeAuraRotation) instance).targetId = var4;
            }

            double[] var30 = new double[6];

            double minX = ((Box) var3).minX;
            double x = ((Vec3d) var2).x;
            double var36 = minX - x;
            var30[0] = var36;

            double minY = ((Box) var3).minY;
            double y = ((Vec3d) var2).y;
            double var43 = minY - y;
            var30[1] = var43;

            double minZ = ((Box) var3).minZ;
            double z = ((Vec3d) var2).z;
            double var50 = minZ - z;
            var30[2] = var50;

            double maxX = ((Box) var3).maxX;
            double x2 = ((Vec3d) var2).x;
            double var57 = maxX - x2;
            var30[3] = var57;

            double maxY = ((Box) var3).maxY;
            double y2 = ((Vec3d) var2).y;
            double var64 = maxY - y2;
            var30[4] = var64;

            double maxZ = ((Box) var3).maxZ;
            double z2 = ((Vec3d) var2).z;
            double var71 = maxZ - z2;
            var30[5] = var71;
            double[] var73 = var30;
            int length = Array.getLength(var30);

            for (int var75 = 0; var75 < length; var75++) {
                if (!Double.isFinite(var73[var75])) {
                    return;
                }
            }

            FunTimeRotationDriver var79 = ((FunTimeAuraRotation) instance).driver;
            float rotationYawResult = AuraRotationController.rotationYawBody(var1);
            float rotationPitchResult = AuraRotationController.rotationPitchBody(var1);
            float var82 = MouseRotationQuantizer.gcd();
            Object stepResult =
                    FunTimeRotationDriver.stepBody(
                            var79,
                            rotationYawResult,
                            rotationPitchResult,
                            var30,
                            var82,
                            var5,
                            var6);

            if (Float.isFinite(((float[]) stepResult)[0])) {
                if (Float.isFinite(((float[]) stepResult)[1])) {
                    float var91 = ((float[]) stepResult)[0];

                    float var93 = ((float[]) stepResult)[1];
                    AuraRotationController.setRotationAnglesBody(var1, var91, var93);
                    return;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static boolean missCycleBody(Object instance) {
        return FunTimeRotationDriver.missCycleBody(((FunTimeAuraRotation) instance).driver);
    }

    public static void onAttackBody(Object instance) {
        FunTimeRotationDriver.onAttackBody(((FunTimeAuraRotation) instance).driver);
    }

    public static void onMissBody(Object instance) {
        FunTimeRotationDriver.onMissBody(((FunTimeAuraRotation) instance).driver);
    }

    public static void resetBody(Object instance, float yaw, float pitch) {
        FunTimeRotationDriver.resetBody(((FunTimeAuraRotation) instance).driver, yaw, pitch);
        int minValue = Integer.MIN_VALUE;
        ((FunTimeAuraRotation) instance).targetId = minValue;
    }
}
