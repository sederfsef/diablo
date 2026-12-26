package diadlo.module.impl.combat.strax;
import java.util.Optional;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
/** Target-box portion of Strax's combat raycast. */
public final class StraxCombatGeometry {
    private StraxCombatGeometry() {}
    public static Optional<Vec3d> hit(Box target, Vec3d eye, float yaw, float pitch, double reach) {
        if (target == null || eye == null || !Double.isFinite(reach) || reach < 0) return Optional.empty();
        if (target.contains(eye)) return Optional.of(eye);
        return target.raycast(eye, eye.add(Vec3d.fromPolar(pitch, yaw).multiply(reach)));
    }

    /** Squared distance from the eye to the nearest point of the target box. */
    public static double distanceSquared(Vec3d eye, Box target) {
        if (eye == null || target == null) return Double.POSITIVE_INFINITY;
        double x = MathHelper.clamp(eye.x, target.minX, target.maxX) - eye.x;
        double y = MathHelper.clamp(eye.y, target.minY, target.maxY) - eye.y;
        double z = MathHelper.clamp(eye.z, target.minZ, target.maxZ) - eye.z;
        return x * x + y * y + z * z;
    }

    /** Strax sorts by center distance, distinct from its nearest-box range check. */
    public static double centerDistanceSquared(Vec3d eye, Box target) {
        return eye == null || target == null ? Double.POSITIVE_INFINITY : target.getCenter().squaredDistanceTo(eye);
    }

    public static double angularDistance(Vec3d eye, Box target, float yaw, float pitch) {
        if (eye == null || target == null) return Double.POSITIVE_INFINITY;
        StraxRotation direction = StraxAimMath.fromVector(target.getCenter().subtract(eye));
        return Math.abs(MathHelper.wrapDegrees(direction.yaw() - yaw))
                + Math.abs(MathHelper.wrapDegrees(direction.pitch() - pitch));
    }

    /** Strax's ray check: require an unobstructed path to the intersection unless walls are allowed. */
    public static boolean canHit(ClientWorld world, ClientPlayerEntity player, Box target,
                                 float yaw, float pitch, double reach, boolean throughWalls, double scale) {
        if (world == null || player == null || target == null) return false;
        if (scale != 1.0) {
            double expansion = (scale - 1.0) * 0.5;
            target = target.expand(target.getLengthX() * expansion, target.getLengthY() * expansion, target.getLengthZ() * expansion);
        }
        Vec3d eye = player.getEyePos();
        Optional<Vec3d> intersection = hit(target, eye, yaw, pitch, reach);
        if (intersection.isEmpty()) return false;
        return throughWalls || world.raycast(new RaycastContext(eye, intersection.get(), RaycastContext.ShapeType.OUTLINE,
                RaycastContext.FluidHandling.NONE, player)).getType() == HitResult.Type.MISS;
    }
}
