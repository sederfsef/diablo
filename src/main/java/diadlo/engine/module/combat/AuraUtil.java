package diadlo.engine.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.World;

import diadlo.engine.core.Interface;
import diadlo.engine.handler.RotationProcessor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class AuraUtil implements Interface {

    private AuraUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public static double a(Vec3d eye, Entity entity) {
        Box box = entity.getBoundingBox();
        double cx = MathHelper.clamp(eye.x, box.minX, box.maxX);
        double cy = MathHelper.clamp(eye.y, box.minY, box.maxY);
        double cz = MathHelper.clamp(eye.z, box.minZ, box.maxZ);
        double dx = cx - eye.x;
        double dy = cy - eye.y;
        double dz = cz - eye.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public static double a(Entity entity) {
        return aM_.player == null ? Double.POSITIVE_INFINITY : a(aM_.player.getEyePos(), entity);
    }

    public static boolean a(Entity entity, double maxReach) {
        return a(entity) <= maxReach * maxReach;
    }

    public static boolean a(LivingEntity entity, double distance) {
        Vec3d eye = aM_.player.getEyePos();
        Box box = entity.getBoundingBox();
        double cx = MathHelper.clamp(eye.x, box.minX, box.maxX);
        double cy = MathHelper.clamp(eye.y, box.minY, box.maxY);
        double cz = MathHelper.clamp(eye.z, box.minZ, box.maxZ);
        Vec3d d = new Vec3d(cx - eye.x, cy - eye.y, cz - eye.z);
        float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
        return a(yaw, pitch, distance, entity, true);
    }

    public static boolean a(
            float yaw, float pitch, double distance, Entity entity, boolean throwalls) {
        if (aM_.player != null && entity != null && aM_.world != null) {
            Vec3d start = aM_.player.getEyePos();
            return a(start, yaw, pitch, distance, entity, throwalls);
        } else {
            return false;
        }
    }

    public static boolean a(
            Vec3d rayOrigin,
            float yaw,
            float pitch,
            double distance,
            Entity entity,
            boolean throwalls) {
        if (entity != null && aM_.world != null) {
            float yawRadians = -yaw * (float) (Math.PI / 180.0) - (float) Math.PI;
            float pitchRadians = -pitch * (float) (Math.PI / 180.0);
            float cosYaw = (float) Math.cos(yawRadians);
            float sinYaw = (float) Math.sin(yawRadians);
            float cosPitch = -((float) Math.cos(pitchRadians));
            float sinPitch = (float) Math.sin(pitchRadians);
            Vec3d dir = new Vec3d(sinYaw * cosPitch, sinPitch, cosYaw * cosPitch);
            Vec3d end = rayOrigin.add(dir.multiply(distance));
            Box box = entity.getBoundingBox().expand(entity.getTargetingMargin());
            Optional<Vec3d> hit = box.raycast(rayOrigin, end);
            if (hit.isEmpty()) {
                return false;
            } else if (throwalls) {
                return true;
            } else {
                HitResult blockHit =
                        aM_.world.raycast(
                                new RaycastContext(
                                        rayOrigin,
                                        hit.get(),
                                        ShapeType.COLLIDER,
                                        FluidHandling.NONE,
                                        aM_.player));
                return blockHit == null
                        || blockHit.getType() == Type.MISS
                        || blockHit.getPos().squaredDistanceTo(rayOrigin)
                                >= hit.get().squaredDistanceTo(rayOrigin) - 0.01;
            }
        } else {
            return false;
        }
    }

    public static boolean a(Vec3d from, LivingEntity entity, double reach) {
        Box bb = entity.getBoundingBox();
        double[] t = new double[] {0.0, 0.125, 0.25, 0.375, 0.5, 0.625, 0.75, 0.875, 1.0};
        int last = t.length - 1;
        double reachSq = reach * reach;

        for (int a = 0; a <= last; a++) {
            for (int b = 0; b <= last; b++) {
                for (int c = 0; c <= last; c++) {
                    if (a <= 0 || a >= last || b <= 0 || b >= last || c <= 0 || c >= last) {
                        Vec3d point =
                                new Vec3d(
                                        MathHelper.lerp(t[a], bb.minX, bb.maxX),
                                        MathHelper.lerp(t[b], bb.minY, bb.maxY),
                                        MathHelper.lerp(t[c], bb.minZ, bb.maxZ));
                        double distSq = from.squaredDistanceTo(point);
                        if (!(distSq > reachSq)) {
                            Vec3d end =
                                    point.add(
                                            from.subtract(point)
                                                    .multiply(
                                                            0.05000000993895991
                                                                    / Math.sqrt(distSq)));
                            if (aM_.world
                                            .raycast(
                                                    new RaycastContext(
                                                            from,
                                                            end,
                                                            ShapeType.OUTLINE,
                                                            FluidHandling.NONE,
                                                            aM_.player))
                                            .getType()
                                    == Type.MISS) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public static boolean a(int ticks, LivingEntity target, boolean checks) {
        return !checks
                        && ticks >= 7
                        && a(target, 3.0)
                        && aM_.player.getAttackCooldownProgress(0.5F) > 0.7F
                ? a()
                : false;
    }

    public static boolean a() {
        if (aM_.player != null && aM_.world != null) {
            double dy = (aM_.player.getVelocity().y - 0.08000000049877275) * 0.9799995837206814;
            if (dy >= 0.0) {
                return false;
            } else {
                Box moved = aM_.player.getBoundingBox().offset(0.0, dy, 0.0);
                Box feet =
                        new Box(
                                moved.minX,
                                moved.minY - 0.010000001417203743,
                                moved.minZ,
                                moved.maxX,
                                moved.minY,
                                moved.maxZ);
                return aM_.world.isBlockSpaceEmpty(aM_.player, feet);
            }
        } else {
            return false;
        }
    }

    public static Vec3d a(Vec3d eye, LivingEntity target, double reach, boolean throughWalls) {
        Box bb = target.getBoundingBox();
        boolean mace = MaceUtil.a();
        Vec3d aimEye = mace && aM_.player != null ? eye.add(aM_.player.getVelocity()) : eye;
        double mx = (bb.minX + bb.maxX) * 0.5;
        double mz = (bb.minZ + bb.maxZ) * 0.5;
        Vec3d targetEye =
                new Vec3d(
                        target.getX(),
                        target.getY() + target.getStandingEyeHeight(),
                        target.getZ());
        double distToTargetEye = aimEye.distanceTo(targetEye);
        Vec3d aimOrigin = aimEye;
        if (mace && distToTargetEye > 3.0) {
            aimOrigin = new Vec3d(aimEye.x, targetEye.y, aimEye.z);
        }

        double blendDist = mace ? Math.min(distToTargetEye, 3.0) : distToTargetEye;
        double aimHeight = aimEye.y;
        if (mace && distToTargetEye > 3.0) {
            aimHeight = targetEye.y;
        }

        double ay =
                MathHelper.lerp(
                        MathHelper.clamp(blendDist / 3.0, 0.0, 1.0),
                        bb.minY,
                        MathHelper.clamp(aimHeight, bb.minY, bb.maxY));
        Vec3d ideal = new Vec3d(mx, ay, mz);
        List<Vec3d> pts = new ArrayList<>();
        pts.add(ideal);
        double[] t = new double[] {0.0, 0.125, 0.25, 0.375, 0.5, 0.625, 0.75, 0.875, 1.0};
        int last = t.length - 1;

        for (int a = 0; a < t.length; a++) {
            for (int b = 0; b < t.length; b++) {
                for (int c = 0; c < t.length; c++) {
                    if (a == 0 || a == last || b == 0 || b == last || c == 0 || c == last) {
                        pts.add(
                                new Vec3d(
                                        MathHelper.lerp(t[a], bb.minX, bb.maxX),
                                        MathHelper.lerp(t[b], bb.minY, bb.maxY),
                                        MathHelper.lerp(t[c], bb.minZ, bb.maxZ)));
                    }
                }
            }
        }

        for (double pad : new double[] {0.0, 0.20000001551382535}) {
            List<Vec3d> visible = new ArrayList<>();

            for (Vec3d p : pts) {
                Vec3d d = p.subtract(aimOrigin);
                double len = d.length();
                double limit = reach + pad;
                if (mace || len <= limit) {
                    float traceDist = (float) (mace ? len + pad + 0.010000001417203743 : limit);
                    if (a(
                            aimOrigin,
                            (float)
                                    MathHelper.wrapDegrees(
                                            Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0),
                            (float) (-Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))),
                            traceDist,
                            target,
                            false)) {
                        visible.add(p);
                    }
                }
            }

            if (!visible.isEmpty()) {
                Vec3d centroid =
                        visible.stream()
                                .reduce(Vec3d.ZERO, (v0, v1) -> v0.add(v1))
                                .multiply(1.0 / visible.size());
                return visible.stream()
                        .min(Comparator.comparingDouble(pt -> pt.squaredDistanceTo(centroid)))
                        .get()
                        .subtract(aimOrigin);
            }

            if (throughWalls) {
                List<Vec3d> through = new ArrayList<>();

                for (Vec3d p2 : pts) {
                    Vec3d d2 = p2.subtract(aimOrigin);
                    double len2 = d2.length();
                    double limit2 = reach + pad;
                    if (mace || len2 <= limit2) {
                        float traceDist2 =
                                (float) (mace ? len2 + pad + 0.010000001417203743 : limit2);
                        if (a(
                                aimOrigin,
                                (float)
                                        MathHelper.wrapDegrees(
                                                Math.toDegrees(Math.atan2(d2.z, d2.x)) - 90.0),
                                (float) (-Math.toDegrees(Math.atan2(d2.y, Math.hypot(d2.x, d2.z)))),
                                traceDist2,
                                target,
                                true)) {
                            through.add(p2);
                        }
                    }
                }

                if (!through.isEmpty()) {
                    Vec3d centroid2 =
                            through.stream()
                                    .reduce(Vec3d.ZERO, (v0, v1) -> v0.add(v1))
                                    .multiply(1.0 / through.size());
                    return through.stream()
                            .min(
                                    Comparator.comparingDouble(
                                            pt2 -> pt2.squaredDistanceTo(centroid2)))
                            .get()
                            .subtract(aimOrigin);
                }
            }
        }

        return Vec3d.ZERO;
    }

    public static boolean b() {
        if (aM_.player != null && aM_.world != null) {
            World world = aM_.world;
            BlockPos eye = BlockPos.ofFloored(aM_.player.getEyePos());
            FluidState fluid = world.getFluidState(eye);
            return !aM_.player.hasStatusEffect(StatusEffects.LEVITATION)
                    && !aM_.player.hasStatusEffect(StatusEffects.BLINDNESS)
                    && !fluid.isIn(FluidTags.WATER)
                    && !fluid.isIn(FluidTags.LAVA)
                    && !aM_.player.getAbilities().flying
                    && !aM_.player.isGliding()
                    && !aM_.player.isClimbing()
                    && !aM_.player.hasVehicle();
        } else {
            return false;
        }
    }

    public static boolean c() {
        return aM_.player != null
                && b()
                && aM_.player.fallDistance > 0.0
                && !aM_.player.isOnGround();
    }

    public static float a(float start, float end, float amount) {
        float a = MathHelper.clamp(amount, 0.0F, 1.0F);
        float d = MathHelper.wrapDegrees(end - start);
        if (Math.abs(d) < 0.5F) {
            return end;
        } else {
            float stepped = MathHelper.wrapDegrees(start + d * a);
            float patched = RotationProcessor.a(start, stepped);
            float remaining = MathHelper.wrapDegrees(end - patched);
            return Math.abs(remaining) < 0.5F ? end : patched;
        }
    }
}
