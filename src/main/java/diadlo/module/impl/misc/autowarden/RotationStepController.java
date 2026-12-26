package diadlo.module.impl.misc.autowarden;

import diadlo.module.impl.combat.nightix.rotation.MouseRotationQuantizer;

/** Rotation stepping for the Warden controller. */
final class RotationStepController {
    private final float[] speed = new float[2];
    static void resetModeBody(Object value, boolean fast) {
        var stepper = (RotationStepController) value;
        java.util.Arrays.fill(stepper.speed, 0F);
    }
    static Object stepBody(Object value, float yaw, float pitch, float targetYaw, float targetPitch) {
        return MouseRotationQuantizer.方庮(yaw, pitch, targetYaw, targetPitch, ((RotationStepController) value).speed, 38F);
    }
}
