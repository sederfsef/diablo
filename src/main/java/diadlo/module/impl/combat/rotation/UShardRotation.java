package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import diadlo.module.impl.combat.auraComponent.GCDUtil;
import diadlo.module.impl.combat.auraComponent.RayTraceUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public class UShardRotation {
    private static LivingEntity trackedTarget = null;
    private static float lastYaw = 0.0F;
    private static float lastPitch = 0.0F;
    private static boolean initialized = false;
    private static boolean onHitbox = false;

    public static void reset() {
        trackedTarget = null;
        initialized = false;
        onHitbox = false;
    }

    public static void state() {
        reset();
    }

    public static Vec3d getKneePoint(LivingEntity target, float heightPercent) {
        if (target == null) {
            return Vec3d.ZERO;
        } else {
            Box box = target.getBoundingBox();
            double centerX = (box.minX + box.maxX) * 0.5;
            double centerZ = (box.minZ + box.maxZ) * 0.5;
            double targetY =
                    box.minY + box.getLengthY() * MathHelper.clamp(heightPercent, 0.05F, 0.5F);
            return new Vec3d(centerX, targetY, centerZ);
        }
    }

    public static Vec3d getKneePoint(LivingEntity target) {
        return getKneePoint(target, 0.14F);
    }

    public static boolean isRaytraceOnTarget(
            float yaw, float pitch, LivingEntity target, double maxReach, boolean checkWalls) {
        if (IMinecraft.mc.player != null && target != null && IMinecraft.mc.world != null) {
            Vec3d eye = IMinecraft.mc.player.getEyePos();
            Vec3d look = RayTraceUtil.getVectorForRotation(pitch, yaw);
            Vec3d reachVec = eye.add(look.multiply(maxReach));
            Box box = target.getBoundingBox();
            double margin = target.getTargetingMargin() > 0.0F ? target.getTargetingMargin() : 0.03;
            Box checkBB = box.expand(margin);
            if (checkBB.contains(eye)) {
                return true;
            } else {
                Optional<Vec3d> hitOpt = checkBB.raycast(eye, reachVec);
                if (hitOpt.isEmpty()) {
                    return false;
                } else {
                    if (checkWalls) {
                        Vec3d hitPos = hitOpt.get();
                        HitResult blockHit =
                                IMinecraft.mc.world.raycast(
                                        new RaycastContext(
                                                eye,
                                                hitPos,
                                                ShapeType.COLLIDER,
                                                FluidHandling.NONE,
                                                IMinecraft.mc.player));
                        if (blockHit != null && blockHit.getType() == Type.BLOCK) {
                            return false;
                        }
                    }

                    return true;
                }
            }
        } else {
            return false;
        }
    }

    public static void rotation(
            LivingEntity target,
            float attackDist,
            float rotateDist,
            boolean ignoreWalls,
            float speedMultiplier) {
        rotation(target, attackDist, rotateDist, ignoreWalls, speedMultiplier, 0.14F);
    }

    public static void rotation(
            LivingEntity target,
            float attackDist,
            float rotateDist,
            boolean ignoreWalls,
            float speedMultiplier,
            float heightPercent) {
        if (IMinecraft.mc.player != null && target != null) {
            if (!initialized || trackedTarget != target) {
                trackedTarget = target;
                lastYaw = IMinecraft.mc.player.getYaw();
                lastPitch = IMinecraft.mc.player.getPitch();
                initialized = true;
                onHitbox = false;
            }

            double maxReach = attackDist + rotateDist + 0.5;
            boolean checkWalls = !ignoreWalls;
            Vec3d kneePoint = getKneePoint(target, heightPercent);
            Vec3d eyePos = IMinecraft.mc.player.getEyePos();
            Vec3d dir = kneePoint.subtract(eyePos);
            float targetYaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
            float targetPitch =
                    (float)
                            MathHelper.clamp(
                                    -Math.toDegrees(Math.atan2(dir.y, Math.hypot(dir.x, dir.z))),
                                    -89.0,
                                    89.0);
            boolean currentlyTraced =
                    isRaytraceOnTarget(lastYaw, lastPitch, target, maxReach, checkWalls);
            float pitchDiff = Math.abs(targetPitch - lastPitch);
            boolean pitchNearTarget = pitchDiff <= 4.5F;
            boolean shouldHold =
                    currentlyTraced
                            && (onHitbox ? lastPitch >= targetPitch - 6.0F : pitchNearTarget);
            if (shouldHold) {
                onHitbox = true;
                URotations.update(
                        new Rotation(lastYaw, lastPitch),
                        180.0F,
                        180.0F,
                        25.0F,
                        22.0F,
                        0,
                        15,
                        false);
            } else {
                onHitbox = false;
                float deltaYaw = MathHelper.wrapDegrees(targetYaw - lastYaw);
                float deltaPitch = targetPitch - lastPitch;
                float angleDistance = (float) Math.hypot(deltaYaw, deltaPitch);
                float speed = MathHelper.clamp(speedMultiplier, 0.2F, 3.0F);
                float progress = MathHelper.clamp(angleDistance / 45.0F, 0.0F, 1.0F);
                float smoothFactor = (0.16F + 0.12F * progress) * speed;
                float rawYawStep = deltaYaw * smoothFactor;
                float rawPitchStep = deltaPitch * smoothFactor;
                float maxYawSpeed = Math.max(10.0F, Math.min(22.0F, angleDistance * 0.45F)) * speed;
                float maxPitchSpeed = Math.max(5.0F, Math.min(12.0F, angleDistance * 0.3F)) * speed;
                float yawStep = MathHelper.clamp(rawYawStep, -maxYawSpeed, maxYawSpeed);
                float pitchStep = MathHelper.clamp(rawPitchStep, -maxPitchSpeed, maxPitchSpeed);
                float minYaw = Math.min(Math.abs(deltaYaw), 0.7F);
                float minPitch = Math.min(Math.abs(deltaPitch), 0.4F);
                if (Math.abs(yawStep) < minYaw && Math.abs(deltaYaw) > 0.001F) {
                    yawStep = Math.signum(deltaYaw) * minYaw;
                }

                if (Math.abs(pitchStep) < minPitch && Math.abs(deltaPitch) > 0.001F) {
                    pitchStep = Math.signum(deltaPitch) * minPitch;
                }

                yawStep = quantise(yawStep);
                pitchStep = quantise(pitchStep);
                lastYaw = MathHelper.wrapDegrees(lastYaw + yawStep);
                lastPitch = MathHelper.clamp(lastPitch + pitchStep, -89.0F, 89.0F);
                if (isRaytraceOnTarget(lastYaw, lastPitch, target, maxReach, checkWalls)
                        && Math.abs(targetPitch - lastPitch) <= 4.5F) {
                    onHitbox = true;
                }

                URotations.update(
                        new Rotation(lastYaw, lastPitch),
                        Math.abs(yawStep) + 2.0F,
                        Math.abs(pitchStep) + 1.0F,
                        25.0F,
                        22.0F,
                        0,
                        15,
                        false);
            }
        }
    }

    public static boolean smoothBack() {
        if (IMinecraft.mc.player == null) {
            return true;
        } else {
            float currentYaw = IMinecraft.mc.player.getYaw();
            float currentPitch = IMinecraft.mc.player.getPitch();
            float deltaYaw = MathHelper.wrapDegrees(FreeLookUtil.freeYaw - currentYaw);
            float deltaPitch = FreeLookUtil.freePitch - currentPitch;
            if (Math.abs(deltaYaw) < 1.0F && Math.abs(deltaPitch) < 1.0F) {
                reset();
                FreeLookUtil.active = false;
                URotations.currentTask = URotations.RotationTask.IDLE;
                return true;
            } else {
                FreeLookUtil.active = true;
                float stepYaw = MathHelper.clamp(deltaYaw * 0.25F, -15.0F, 15.0F);
                float stepPitch = MathHelper.clamp(deltaPitch * 0.25F, -6.5F, 6.5F);
                Rotation rot =
                        new Rotation(
                                currentYaw + stepYaw,
                                MathHelper.clamp(currentPitch + stepPitch, -89.0F, 89.0F));
                URotations.update(rot, 25.0F, 22.0F, 25.0F, 22.0F, 2, 15, false);
                return false;
            }
        }
    }

    private static float quantise(float delta) {
        float gcd = GCDUtil.getGCDValue();
        return gcd > 0.0F && Float.isFinite(gcd) ? GCDUtil.getSensitivity(delta) : delta;
    }
}
