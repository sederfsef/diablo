package diadlo.module.impl.misc.autowarden;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
final class WardenVisibility {
    static Vec3d closestPoint(Box b, Vec3d p) {
        return new Vec3d(MathHelper.clamp(p.x,b.minX,b.maxX), MathHelper.clamp(p.y,b.minY,b.maxY), MathHelper.clamp(p.z,b.minZ,b.maxZ));
    }
    static Vec3d visible(ClientWorld world, ClientPlayerEntity player, Vec3d eye, BlockPos block, double range) {
        Vec3d c = Vec3d.ofCenter(block);
        Vec3d[] points = {closestPoint(new Box(block).contract(.1), eye), c, c.add(0,-.4,0), c.add(0,.4,0), c.add(.4,0,0), c.add(-.4,0,0), c.add(0,0,.4), c.add(0,0,-.4)};
        for (Vec3d point : points) {
            if (eye.squaredDistanceTo(point) > range * range) continue;
            var hit = world.raycast(new RaycastContext(eye, point, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
            if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(block)) return point;
        }
        return null;
    }
}
