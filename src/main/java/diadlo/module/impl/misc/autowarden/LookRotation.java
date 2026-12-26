package diadlo.module.impl.misc.autowarden;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
record LookRotation(float pitch, float yaw) {
    static LookRotation between(Vec3d from, Vec3d to) {
        Vec3d delta = to.subtract(from);
        return new LookRotation((float) MathHelper.wrapDegrees(-Math.toDegrees(Math.atan2(delta.y, Math.hypot(delta.x, delta.z)))),
                (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90));
    }
    Vec3d direction(double offset) {
        double pitchRadians = Math.toRadians(pitch), yawRadians = Math.toRadians(-yaw);
        double horizontal = Math.cos(pitchRadians);
        return new Vec3d(Math.sin(yawRadians) * horizontal, -Math.sin(pitchRadians + offset), Math.cos(yawRadians) * horizontal);
    }
    LookRotation quantized(LookRotation previous, double sensitivity) {
        double step = Math.pow(sensitivity * .6 + .2, 3) * 1.2;
        return new LookRotation(MathHelper.clamp(quantize(pitch, previous.pitch, step), -90F, 90F), quantize(yaw, previous.yaw, step));
    }
    private static float quantize(float angle, float previous, double step) { return previous + (float) (Math.round((angle - previous) / step) * step); }
    static Object betweenBody(Object from, Object to) { return between((Vec3d) from, (Vec3d) to); }
    static Object directionBody(Object value, double offset) { return ((LookRotation) value).direction(offset); }
    static Object quantizedBody(Object value, Object previous, double sensitivity) { return ((LookRotation) value).quantized((LookRotation) previous, sensitivity); }
    static float pitchBody(Object value) { return ((LookRotation) value).pitch(); }
    static float yawBody(Object value) { return ((LookRotation) value).yaw(); }
    static float $vm$1abebc591ec7e845(float angle, float previous, double step) { return quantize(angle, previous, step); }
    @SuppressWarnings("unchecked")
    static void $vm$2348606e6e0f7da7(Object result, Object from, Object target, Object bounds, double distance,
            Object current, Object predicate, float yawLimit, float pitchLimit, int priority) {
        Vec3d eye = (Vec3d) from, point = (Vec3d) target;
        Box box = (Box) bounds;
        LookRotation rotation = between(eye, point);
        if (!box.contains(eye)) {
            var hit = box.raycast(eye, eye.add(rotation.direction(0).multiply(distance)));
            if (hit.isEmpty() || !((SegmentBoxPredicate) predicate).test(eye, hit.get(), box)) return;
        }
        LookRotation existing = (LookRotation) current;
        if (Math.abs(MathHelper.wrapDegrees(existing.yaw - rotation.yaw)) < yawLimit
                && Math.abs(MathHelper.wrapDegrees(existing.pitch - rotation.pitch)) < pitchLimit)
            ((List<InteractionRay>) result).add(new InteractionRay(eye, point, box, priority));
    }
}
