package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.util.math.MathHelper;

import java.util.Random;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class JitteredAuraRotation {
    private final Random random;
    private float blendFactor;
    private float maxStepDegrees;
    private float yawJitter;
    private float pitchJitter;
    private float targetYawJitter;
    private float targetPitchJitter;
    private int blendTicksRemaining;
    private int jitterTicksRemaining;
    private boolean attackReady;

    public JitteredAuraRotation() {
        ClassInitialization.ensureInitialized(Random.class);

        this.random = new Random();
    }

    public void setAttackReady(boolean ready) {
        setAttackReadyBody(this, ready);
    }

    public void reset() {
        resetBody(this);
    }

    public void apply(AuraRotationController controller, float targetYaw, float targetPitch) {
        applyBody(this, controller, targetYaw, targetPitch);
    }

    public static void applyBody(
            Object instance, Object controller, float targetYaw, float targetPitch) {
        AuraRotationController.clearSmoothVisualStateBody(controller);

        int var20 = ((JitteredAuraRotation) instance).blendTicksRemaining - 1;
        ((JitteredAuraRotation) instance).blendTicksRemaining = var20;
        if (var20 <= 0) {
            float var28 = ((JitteredAuraRotation) instance).random.nextFloat() * 0.27F;
            float var29 = 0.38F + var28;
            ((JitteredAuraRotation) instance).blendFactor = var29;

            float var35 = ((JitteredAuraRotation) instance).random.nextFloat() * 22.0F;
            float var36 = 26.0F + var35;
            ((JitteredAuraRotation) instance).maxStepDegrees = var36;

            int var41 = ((JitteredAuraRotation) instance).random.nextInt((byte) 6);
            int var42 = 3 + var41;
            ((JitteredAuraRotation) instance).blendTicksRemaining = var42;
        }

        int var46 = ((JitteredAuraRotation) instance).jitterTicksRemaining - 1;
        ((JitteredAuraRotation) instance).jitterTicksRemaining = var46;
        if (var46 <= 0) {
            float var50 = ((JitteredAuraRotation) instance).random.nextFloat();

            int var52 =
                    var50 != 0.15F
                            ? (!Float.isNaN(var50) && !Float.isNaN(0.15F)
                                    ? Float.compare(var50, 0.15F)
                                    : 1)
                            : 0;
            float var53;
            if (var52 < 0) {
                var53 = 2.0F;
            } else {
                var53 = 1.0F;
            }

            float var61 =
                    (((float) ((JitteredAuraRotation) instance).random.nextGaussian()) * 2.6F)
                            * var53;
            ((JitteredAuraRotation) instance).targetYawJitter = var61;

            float var69 =
                    (((float) ((JitteredAuraRotation) instance).random.nextGaussian()) * 1.6F)
                            * var53;
            ((JitteredAuraRotation) instance).targetPitchJitter = var69;

            int var74 = ((JitteredAuraRotation) instance).random.nextInt((byte) 3);
            int var75 = 1 + var74;
            ((JitteredAuraRotation) instance).jitterTicksRemaining = var75;
        }

        float var78 = ((JitteredAuraRotation) instance).yawJitter;
        float var80 = ((JitteredAuraRotation) instance).targetYawJitter;
        float var81 = MathHelper.lerp(0.55F, var78, var80);
        ((JitteredAuraRotation) instance).yawJitter = var81;

        float var84 = ((JitteredAuraRotation) instance).pitchJitter;
        float var86 = ((JitteredAuraRotation) instance).targetPitchJitter;
        float var87 = MathHelper.lerp(0.55F, var84, var86);
        ((JitteredAuraRotation) instance).pitchJitter = var87;
        float rotationYawResult = AuraRotationController.rotationYawBody(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchBody(controller);
        float var90 = ((JitteredAuraRotation) instance).blendFactor;

        float var95 = ((JitteredAuraRotation) instance).random.nextFloat() * 0.3F;
        float var96 = 0.85F + var95;
        float var97 = var90 * var96;
        float var98 = ((JitteredAuraRotation) instance).maxStepDegrees;
        float var99 = 1.0F;

        if (((JitteredAuraRotation) instance).attackReady) {
            float var105 = ((JitteredAuraRotation) instance).random.nextFloat() * 0.12F;
            var97 = 0.85F + var105;
            var98 = 120.0F;
            var99 = 0.25F;
        }

        float var107 = ((JitteredAuraRotation) instance).yawJitter * var99;

        float var111 = MathHelper.wrapDegrees((targetYaw + var107) - rotationYawResult) * var97;
        float var112 = -var98;
        float var113 = MathHelper.clamp(var111, var112, var98);

        float var115 = ((JitteredAuraRotation) instance).pitchJitter * var99;

        float var118 = ((targetPitch + var115) - rotationPitchResult) * var97;

        float var121 = (-var98) * 0.7F;

        float var123 = var98 * 0.7F;
        float var124 = MathHelper.clamp(var118, var121, var123);
        float var125 = MouseRotationQuantizer.quantizeDelta(var113);
        float var126 = rotationYawResult + var125;
        float var127 = MouseRotationQuantizer.quantizeDelta(var124);
        float var128 = rotationPitchResult + var127;
        float var129 = -90.0F;

        float var131 = MathHelper.clamp(var128, var129, 90.0F);
        AuraRotationController.setRotationAnglesBody(controller, var126, var131);
    }

    public static void resetBody(Object instance) {
        ((JitteredAuraRotation) instance).blendTicksRemaining = 0;

        ((JitteredAuraRotation) instance).jitterTicksRemaining = 0;

        ((JitteredAuraRotation) instance).targetPitchJitter = 0.0F;
        ((JitteredAuraRotation) instance).targetYawJitter = 0.0F;
        ((JitteredAuraRotation) instance).pitchJitter = 0.0F;
        ((JitteredAuraRotation) instance).yawJitter = 0.0F;
    }

    public static void setAttackReadyBody(Object instance, boolean ready) {
        ((JitteredAuraRotation) instance).attackReady = ready;
    }
}
