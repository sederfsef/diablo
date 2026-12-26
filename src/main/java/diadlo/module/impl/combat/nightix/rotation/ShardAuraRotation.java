package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.lang.reflect.Array;
import java.util.Random;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class ShardAuraRotation {
    private static final int NO_TARGET = Integer.MIN_VALUE;
    private final ShardRotationNetwork network;
    private final ShardRotationSampler sampler;
    private int targetId;

    ShardAuraRotation() {
        this.network = ShardRotationNetwork.bundled();
        ShardRotationNetwork var12 = this.network;
        ShardRotationSampler var13;
        if (var12 == null) {
            var13 = null;
        } else {
            ClassInitialization.ensureInitialized(ShardRotationSampler.class);
            ShardRotationNetwork var15 = this.network;
            ClassInitialization.ensureInitialized(Random.class);
            Random random = new Random();
            var13 = new ShardRotationSampler(var15, random);
        }

        this.sampler = var13;

        this.targetId = Integer.MIN_VALUE;
    }

    void reset(float yaw, float pitch) {
        resetBody(this, yaw, pitch);
    }

    void onAttack() {
        onAttackBody(this);
    }

    void apply(
            AuraRotationController var1,
            Vec3d var2,
            Box var3,
            int var4,
            boolean var5,
            int var6,
            double var7) {
        applyBody(this, var1, var2, var3, var4, var5, var6, var7);
    }

    public static void applyBody(
            Object instance,
            Object var1,
            Object var2,
            Object var3,
            int var4,
            boolean var5,
            int var6,
            double var7) {
        try {
            AuraRotationController.clearSmoothVisualStateBody(var1);

            if (((ShardAuraRotation) instance).sampler != null) {
                int var28 = ((ShardAuraRotation) instance).targetId;
                if (var4 != var28) {
                    int var29 = ((ShardAuraRotation) instance).targetId;
                    int minValue = Integer.MIN_VALUE;
                    if (var29 != minValue) {
                        ShardRotationSampler.retargetBody(((ShardAuraRotation) instance).sampler);
                    }

                    ((ShardAuraRotation) instance).targetId = var4;
                }

                double[] var33 = new double[6];

                double minX = ((Box) var3).minX;
                double x = ((Vec3d) var2).x;
                double var39 = minX - x;
                var33[0] = var39;

                double minY = ((Box) var3).minY;
                double y = ((Vec3d) var2).y;
                double var46 = minY - y;
                var33[1] = var46;

                double minZ = ((Box) var3).minZ;
                double z = ((Vec3d) var2).z;
                double var53 = minZ - z;
                var33[2] = var53;

                double maxX = ((Box) var3).maxX;
                double x2 = ((Vec3d) var2).x;
                double var60 = maxX - x2;
                var33[3] = var60;

                double maxY = ((Box) var3).maxY;
                double y2 = ((Vec3d) var2).y;
                double var67 = maxY - y2;
                var33[4] = var67;

                double maxZ = ((Box) var3).maxZ;
                double z2 = ((Vec3d) var2).z;
                double var74 = maxZ - z2;
                var33[5] = var74;
                double[] var76 = var33;
                int length = Array.getLength(var33);

                for (int var78 = 0; var78 < length; var78++) {
                    if (!Double.isFinite(var76[var78])) {
                        return;
                    }
                }

                ShardRotationSampler var82 = ((ShardAuraRotation) instance).sampler;
                float rotationYawResult = AuraRotationController.rotationYawBody(var1);
                float rotationPitchResult = AuraRotationController.rotationPitchBody(var1);
                float var85 = MouseRotationQuantizer.gcd();
                Object var86 =
                        ShardRotationSampler.$vm$17c49d6f5bc04d97(
                                var82,
                                rotationYawResult,
                                rotationPitchResult,
                                var33,
                                var85,
                                var5,
                                var6,
                                var7);

                float var88 = ((float[]) var86)[0];

                float var90 = ((float[]) var86)[1];
                AuraRotationController.setRotationAnglesBody(var1, var88, var90);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void onAttackBody(Object instance) {
        if (((ShardAuraRotation) instance).sampler != null) {
            ShardRotationSampler.onAttackBody(((ShardAuraRotation) instance).sampler);
        }
    }

    public static void resetBody(Object instance, float yaw, float pitch) {
        if (((ShardAuraRotation) instance).sampler != null) {
            ShardRotationSampler.resetBody(((ShardAuraRotation) instance).sampler, yaw, pitch);
        }

        int minValue = Integer.MIN_VALUE;
        ((ShardAuraRotation) instance).targetId = minValue;
    }
}
