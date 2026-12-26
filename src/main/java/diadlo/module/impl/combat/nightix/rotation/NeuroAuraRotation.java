package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

import java.util.Random;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class NeuroAuraRotation {
    private final NeuroRotationDriver driver;
    private final float[] rotationDelta;
    private int targetId;
    private boolean attackReady;

    NeuroAuraRotation() {
        ClassInitialization.ensureInitialized(NeuroRotationDriver.class);
        ClassInitialization.ensureInitialized(Random.class);
        Random random = new Random();

        this.driver = new NeuroRotationDriver(random);

        this.rotationDelta = (new float[2]);

        this.targetId = -1;
    }

    void reset() {
        resetBody(this);
    }

    void setAttackReady(boolean ready) {
        setAttackReadyBody(this, ready);
    }

    void onAttack() {
        onAttackBody(this);
    }

    void apply(
            AuraRotationController controller,
            ClientPlayerEntity player,
            Vec3d eyePosition,
            LivingEntity target,
            boolean var5,
            double attackRange) {
        applyBody(this, controller, player, eyePosition, target, var5, attackRange);
    }

    public static void applyBody(
            Object instance,
            Object controller,
            Object player,
            Object eyePosition,
            Object target,
            boolean var5,
            double attackRange) {
        boolean var17 = var5;
        AuraRotationController.clearSmoothVisualStateBody(controller);
        NeuroRotationService var25 = NeuroRotationService.get();

        if (NeuroRotationService.isRecordingBody(var25)) {
            float yRot = ((ClientPlayerEntity) player).getYaw();
            float xRot = ((ClientPlayerEntity) player).getPitch();
            AuraRotationController.setRotationAnglesBody(controller, yRot, xRot);
            resetBody(instance);
        } else {
            float var29;
            float var30;
            Box var31;
            float[] var50;
            float var51;
            float var53;
            boolean var66;
            boolean var67;
            label113:
            {
                var29 = AuraRotationController.rotationYawBody(controller);
                var30 = AuraRotationController.rotationPitchBody(controller);
                var31 = AuraRotationController.effectiveBox((LivingEntity) target);
                double x = ((Vec3d) eyePosition).x;
                double y = ((Vec3d) eyePosition).y;
                double z = ((Vec3d) eyePosition).z;
                double minX = var31.minX;
                double minY = var31.minY;
                double minZ = var31.minZ;
                double maxX = var31.maxX;
                double maxY = var31.maxY;
                double maxZ = var31.maxZ;
                var50 = AimMath.方夁(x, y, z, minX, minY, minZ, maxX, maxY, maxZ);
                var51 = MouseRotationQuantizer.gcd();

                var53 = ((ClientPlayerEntity) player).getAttackCooldownProgress(0.0F);
                boolean attackReady = ((NeuroAuraRotation) instance).attackReady;
                label82:
                if (!attackReady && !var17) {
                    double var57 = var50[4];

                    double var61 = attackRange + 0.5;
                    int var63 =
                            var57 != var61
                                    ? (!Double.isNaN(var57) && !Double.isNaN(var61)
                                            ? Double.compare(var57, var61)
                                            : 1)
                                    : 0;
                    if (var63 <= 0) {
                        int var65 =
                                var53 != 0.72F
                                        ? (!Float.isNaN(var53) && !Float.isNaN(0.72F)
                                                ? Float.compare(var53, 0.72F)
                                                : -1)
                                        : 0;
                        if (var65 >= 0) {
                            break label82;
                        }
                    }

                    var66 = false;
                    var67 = false;
                    break label113;
                }

                var66 = true;
                var67 = true;
            }

            Object currentResult = NeuroRotationService.currentBody(var25);
            if (currentResult == null) {
                boolean attackReady2 = ((NeuroAuraRotation) instance).attackReady;
                float var70;
                if (attackReady2) {
                    var70 = 0.85F;
                } else if (var67) {
                    var70 = 0.55F;
                } else {
                    var70 = 0.35F;
                }

                boolean attackReady3 = ((NeuroAuraRotation) instance).attackReady;
                float var72;
                if (attackReady3) {
                    var72 = 0.85F;
                } else if (var67) {
                    var72 = 0.5F;
                } else {
                    var72 = 0.3F;
                }

                float var77 = AimMath.wrapDegrees(var50[0] - var29) * var70;
                float var78 = -54.0F;

                float var80 = MathHelper.clamp(var77, var78, 54.0F);

                float var84 = (var50[1] - var30) * var72;
                float var85 = -38.0F;

                float var87 = MathHelper.clamp(var84, var85, 38.0F);

                int var89 =
                        var51 != 0.0F
                                ? (!Float.isNaN(var51) && !Float.isNaN(0.0F)
                                        ? Float.compare(var51, 0.0F)
                                        : -1)
                                : 0;
                if (var89 > 0) {
                    var80 = ((float) Math.round(var80 / var51)) * var51;

                    var87 = ((float) Math.round(var87 / var51)) * var51;
                }

                float var96 = var29 + var80;
                float var97 = var30 + var87;
                float var98 = -90.0F;

                float var100 = MathHelper.clamp(var97, var98, 90.0F);

                if (((NeuroAuraRotation) instance).attackReady) {
                    float pickRadius = ((LivingEntity) target).getTargetingMargin();
                    Object var103 =
                            AimMath.$vm$83a2b38900e7d00d(
                                    eyePosition,
                                    var31,
                                    pickRadius,
                                    attackRange,
                                    var29,
                                    var30,
                                    var96,
                                    var100,
                                    var51);
                    if (var103 != null) {
                        var96 = ((float[]) var103)[0];

                        var100 = ((float[]) var103)[1];
                    }
                }

                AuraRotationController.setRotationAnglesBody(controller, var96, var100);
            } else {
                int id = ((LivingEntity) target).getId();
                int targetId = ((NeuroAuraRotation) instance).targetId;
                if (id != targetId) {
                    resetBody(instance);
                    int id2 = ((LivingEntity) target).getId();
                    ((NeuroAuraRotation) instance).targetId = id2;
                }

                NeuroRotationDriver driver = ((NeuroAuraRotation) instance).driver;
                boolean var110 = ((ClientPlayerEntity) player).isOnGround();
                boolean attackReady4 = ((NeuroAuraRotation) instance).attackReady;
                float[] rotationDelta = ((NeuroAuraRotation) instance).rotationDelta;
                NeuroRotationDriver.stepWithAttackStateBody(
                        driver,
                        currentResult,
                        var29,
                        var30,
                        var50,
                        var53,
                        var110,
                        attackReady4,
                        var66,
                        var51,
                        rotationDelta);

                float var115 = ((NeuroAuraRotation) instance).rotationDelta[0];
                float var116 = var29 + var115;

                float var119 = ((NeuroAuraRotation) instance).rotationDelta[1];
                float var120 = var30 + var119;
                float var121 = -90.0F;

                float var123 = MathHelper.clamp(var120, var121, 90.0F);

                if (((NeuroAuraRotation) instance).attackReady) {
                    float pickRadius2 = ((LivingEntity) target).getTargetingMargin();
                    Object var126 =
                            AimMath.$vm$83a2b38900e7d00d(
                                    eyePosition,
                                    var31,
                                    pickRadius2,
                                    attackRange,
                                    var29,
                                    var30,
                                    var116,
                                    var123,
                                    var51);
                    if (var126 != null) {
                        var116 = ((float[]) var126)[0];

                        var123 = ((float[]) var126)[1];
                        NeuroRotationDriver driver2 = ((NeuroAuraRotation) instance).driver;
                        float var130 = var116 - var29;
                        float var131 = var123 - var30;
                        NeuroRotationDriver.recordCorrectionBody(driver2, var130, var131);
                    }
                }

                AuraRotationController.setRotationAnglesBody(controller, var116, var123);
            }
        }
    }

    public static void onAttackBody(Object instance) {
        NeuroRotationDriver.onAttackBody(((NeuroAuraRotation) instance).driver);
    }

    public static void resetBody(Object instance) {
        NeuroRotationDriver.resetBody(((NeuroAuraRotation) instance).driver);

        ((NeuroAuraRotation) instance).targetId = -1;
    }

    public static void setAttackReadyBody(Object instance, boolean ready) {
        ((NeuroAuraRotation) instance).attackReady = ready;
    }
}
