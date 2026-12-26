package diadlo.utils.math;

public class AngleUtil {
    public static float interpolateAngle(float current, float target, float factor) {
        float difference = net.minecraft.util.math.MathHelper.wrapDegrees(target - current);
        return current + difference * factor;
    }

    public static float normalizeYaw(float yaw) {
        yaw %= 360.0F;
        if (yaw >= 180.0F) {
            yaw -= 360.0F;
        }

        if (yaw < -180.0F) {
            yaw += 360.0F;
        }

        return yaw;
    }

    public static float normalizePitch(float pitch) {
        return net.minecraft.util.math.MathHelper.clamp(pitch, -90.0F, 90.0F);
    }
}
