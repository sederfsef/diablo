package diadlo.module.impl.combat.auraComponent;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

import diadlo.utils.other.IMinecraft;

@Environment(EnvType.CLIENT)
public class GCDUtil implements IMinecraft {
    public static float getSensitivity(float rot) {
        float gcd = getGCDValue();
        return !(gcd <= 1.0E-4F) && Float.isFinite(gcd) ? Math.round(rot / gcd) * gcd : rot;
    }

    public static float snapToCameraGCD(float currentYaw, float targetYaw) {
        float gcd = getGCDValue();
        if (!(gcd <= 1.0E-4F) && Float.isFinite(gcd)) {
            float delta = MathHelper.wrapDegrees(targetYaw - currentYaw);
            float quantized = Math.round(delta / gcd) * gcd;
            return currentYaw + quantized;
        } else {
            return targetYaw;
        }
    }

    public static float snapPitchToCameraGCD(float currentPitch, float targetPitch) {
        float gcd = getGCDValue();
        if (!(gcd <= 1.0E-4F) && Float.isFinite(gcd)) {
            float delta = targetPitch - currentPitch;
            float quantized = Math.round(delta / gcd) * gcd;
            return MathHelper.clamp(currentPitch + quantized, -90.0F, 90.0F);
        } else {
            return targetPitch;
        }
    }

    public static float getGCDValue() {
        float gcd = (float) (getGCD() * 0.15);
        return !(gcd <= 1.0E-4F) && Float.isFinite(gcd) ? gcd : 0.15F;
    }

    public static float getGCD() {
        double sens = 0.5;
        if (mc != null && mc.options != null && mc.options.getMouseSensitivity() != null) {
            sens = (Double) mc.options.getMouseSensitivity().getValue();
        }

        double f = sens * 0.6F + 0.2F;
        return (float) (f * f * f * 8.0);
    }

    public static float getDeltaMouse(float delta) {
        float gcd = getGCDValue();
        return !(gcd <= 1.0E-4F) && Float.isFinite(gcd) ? Math.round(delta / gcd) : 0.0F;
    }
}
