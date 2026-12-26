package diadlo.module.impl.combat.auraComponent;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.utils.other.IMinecraft;

@Environment(EnvType.CLIENT)
public final class AuraUtil implements IMinecraft {
    public static Box getEffectiveBox(Entity entity) {
        return entity == null ? null : entity.getBoundingBox();
    }

    public static Vec3d getEffectivePos(Entity entity) {
        return entity == null ? Vec3d.ZERO : new Vec3d(entity.getX(), entity.getY(), entity.getZ());
    }

    public static double getStrictDistance(Entity entity) {
        return getClosestVec(entity).length();
    }

    public static Rotation cameraAngle() {
        return new Rotation(mc.player.getYaw(), mc.player.getPitch());
    }

    public static boolean validDistance(Entity entity, float distance, boolean smart) {
        return getStrictDistance(entity) < distance;
    }

    public static Vec3d getClosestVec(Entity entity) {
        Vec3d eyePosVec = mc.player.getEyePos();
        return getClosestVec(eyePosVec, entity).subtract(eyePosVec);
    }

    public static Vec3d getClosestVec(Vec3d vec, Box AABB) {
        return AABB == null
                ? vec
                : new Vec3d(
                        MathHelper.clamp(vec.x, AABB.minX, AABB.maxX),
                        MathHelper.clamp(vec.y, AABB.minY, AABB.maxY),
                        MathHelper.clamp(vec.z, AABB.minZ, AABB.maxZ));
    }

    public static Vec3d getClosestVec(Vec3d vec, Entity entity) {
        return getClosestVec(vec, getEffectiveBox(entity));
    }

    public static Vec2f getRotations(Vec3d point) {
        if (mc.player != null && point != null) {
            Vec3d eye = mc.player.getEyePos();
            double dx = point.x - eye.x;
            double dy = point.y - eye.y;
            double dz = point.z - eye.z;
            double dist = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(-dx, dz)));
            float pitch = (float) MathHelper.wrapDegrees(-Math.toDegrees(Math.atan2(dy, dist)));
            return new Vec2f(yaw, pitch);
        } else {
            return Vec2f.ZERO;
        }
    }

    public static Vec2f getRotations(Entity entity) {
        return entity == null ? Vec2f.ZERO : getRotations(getEffectiveBox(entity).getCenter());
    }

    public static Vec3d getVector4(LivingEntity target) {
        Box box = getEffectiveBox(target);
        double wHalf = box.getLengthX() / 2.0;
        double yExpand = MathHelper.clamp(target.getY() - 6.0, 0.0, box.getLengthY());
        double xExpand = MathHelper.clamp(mc.player.getX() - box.getCenter().x, -wHalf, wHalf);
        double zExpand = MathHelper.clamp(mc.player.getZ() - box.getCenter().z, -wHalf, wHalf);
        return new Vec3d(
                box.getCenter().x - mc.player.getX() + xExpand,
                box.minY - mc.player.getY() - 0.8F,
                box.getCenter().z - mc.player.getZ() + zExpand);
    }

    public static Vec3d getVector3(LivingEntity target) {
        Box box = getEffectiveBox(target);
        double xExpand = MathHelper.clamp(mc.player.getX() - box.getCenter().x, 0.0, 0.0);
        double zExpand = MathHelper.clamp(mc.player.getZ() - box.getCenter().z, 0.0, 0.0);
        return new Vec3d(
                box.getCenter().x - mc.player.getX() + xExpand,
                box.minY - mc.player.getY() - 0.8F,
                box.getCenter().z - mc.player.getZ() + zExpand);
    }

    public static Vec3d getVector2(LivingEntity target) {
        Box box = getEffectiveBox(target);
        double yExpand = MathHelper.clamp(target.getEyeY() - target.getY(), 0.0, box.getLengthY());
        double xExpand = MathHelper.clamp(mc.player.getX() - box.getCenter().x, 0.0, 0.0);
        double zExpand = MathHelper.clamp(mc.player.getZ() - box.getCenter().z, 0.0, 0.0);
        return new Vec3d(
                box.getCenter().x - mc.player.getX() + xExpand,
                box.minY + yExpand,
                box.getCenter().z - mc.player.getZ() + zExpand);
    }

    public static Vec3d getVector(LivingEntity target) {
        Box box = getEffectiveBox(target);
        double wHalf = box.getLengthX() / 2.0;
        double yExpand = MathHelper.clamp(target.getEyeY() - target.getY(), 0.0, box.getLengthY());
        double xExpand = MathHelper.clamp(mc.player.getX() - box.getCenter().x, -wHalf, wHalf);
        double zExpand = MathHelper.clamp(mc.player.getZ() - box.getCenter().z, -wHalf, wHalf);
        return new Vec3d(
                box.getCenter().x - mc.player.getX() + xExpand,
                box.minY + yExpand,
                box.getCenter().z - mc.player.getZ() + zExpand);
    }

    public static double direction(float rotationYaw, float moveForward, float moveStrafing) {
        if (moveForward < 0.0F) {
            rotationYaw += 180.0F;
        }

        float forward = 1.0F;
        if (moveForward < 0.0F) {
            forward = -0.5F;
        }

        if (moveForward > 0.0F) {
            forward = 0.5F;
        }

        if (moveStrafing > 0.0F) {
            rotationYaw -= 90.0F * forward;
        }

        if (moveStrafing < 0.0F) {
            rotationYaw += 90.0F * forward;
        }

        return Math.toRadians(rotationYaw);
    }
}
