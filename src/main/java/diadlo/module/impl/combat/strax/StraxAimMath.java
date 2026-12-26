package diadlo.module.impl.combat.strax;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
final class StraxAimMath {
    private static final float STEP = (float) (Math.pow(0.2760563420024395, 3) * 8) * .15F;
    private StraxAimMath() {}
    static StraxRotation fromVector(Vec3d v) {
        return new StraxRotation((float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(v.z, v.x)) - 90),
                (float) MathHelper.wrapDegrees(Math.toDegrees(-Math.atan2(v.y, Math.hypot(v.x, v.z)))));
    }
    static float quantizeAngle(float angle) {
        var mc = MinecraftClient.getInstance();
        double sensitivity = mc != null && mc.options != null ? mc.options.getMouseSensitivity().getValue() : .5;
        double scaled = sensitivity * (double) .6F + (double) .2F;
        float step = (float) ((float) (scaled * scaled * scaled * 8) * .15);
        return step <= 0 ? angle * step : Math.round(angle / step) * step;
    }
    static float turnFactor(float cooldown, double attackSpeed) {
        if (attackSpeed > 1.6) cooldown *= (float) (1.6 / attackSpeed);
        float v;
        if (attackSpeed < 2) v = 2.70158F * cooldown * cooldown * cooldown - 1.70158F * cooldown * cooldown;
        else if (cooldown < .5F) v = 8 * cooldown * cooldown * cooldown * cooldown;
        else { float x = cooldown - 1; v = 1 - 8 * x * x * x * x; }
        return (float) Math.sin((1F + 29F * v) / 50F * Math.PI);
    }
    static StraxRotation snapRotation(StraxRotation current, StraxRotation target) {
        float yaw = MathHelper.wrapDegrees(target.yaw() - current.yaw());
        float pitch = target.pitch() - current.pitch();
        return new StraxRotation(current.yaw() + Math.round(yaw / STEP) * STEP,
                MathHelper.clamp(current.pitch() + Math.round(pitch / STEP) * STEP, -90F, 90F));
    }
}
