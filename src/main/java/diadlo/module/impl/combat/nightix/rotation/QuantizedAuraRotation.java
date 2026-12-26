package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.util.math.MathHelper;

import java.util.concurrent.ThreadLocalRandom;
public final class QuantizedAuraRotation {
    public static final long 字懴 = 80000000L;
    public static final long 字懵 = 170000000L;

    public void apply(
            AuraRotationController controller, String mode, float targetYaw, float targetPitch) {
        applyBody(this, controller, mode, targetYaw, targetPitch);
    }

    public static void applyBody(
            Object instance, Object controller, Object mode, float targetYaw, float targetPitch) {
        float rotationYawResult = AuraRotationController.rotationYawBody(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchBody(controller);

        float var21 = MathHelper.wrapDegrees(targetYaw - rotationYawResult);
        float var22 = targetPitch - rotationPitchResult;

        if ("Random".equals(mode)) {
            ThreadLocalRandom var25 = ThreadLocalRandom.current();

            float var30 = ((float) var25.nextGaussian()) * 0.45F;
            var21 += var30;

            float var35 = ((float) var25.nextGaussian()) * 0.3F;
            var22 += var35;
        }

        float var36 = MouseRotationQuantizer.quantizeDelta(var21);
        float var37 = rotationYawResult + var36;
        float var38 = MouseRotationQuantizer.quantizeDelta(var22);
        float var39 = rotationPitchResult + var38;
        float var40 = -90.0F;

        float var42 = MathHelper.clamp(var39, var40, 90.0F);
        AuraRotationController.setRotationAnglesBody(controller, var37, var42);
    }
}
