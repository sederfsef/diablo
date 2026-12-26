package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.module.impl.combat.auraComponent.GCDUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;


@Environment(EnvType.CLIENT)
public class USpookytime {
    private static LivingEntity trackedTarget;
    private static float lastYaw;
    private static float lastPitch;
    private static boolean initialized = false;
    private static float lastYawStep;
    private static float lastPitchStep;

    public static void rotation(LivingEntity target, float attackDist, float rotateDist) {
        rotation(
                target,
                attackDist,
                rotateDist,
                target != null
                        ? new Vec3d(
                                target.getX(),
                                target.getBoundingBox().minY + target.getHeight() * 0.5,
                                target.getZ())
                        : null);
    }

    public static void rotation(
            LivingEntity target, float attackDist, float rotateDist, Vec3d point) {
        if (IMinecraft.mc.player != null && target != null) {
            if (point == null) {
                point =
                        new Vec3d(
                                target.getX(),
                                target.getBoundingBox().minY + target.getHeight() * 0.5,
                                target.getZ());
            }

            Vec3d dir = point.subtract(IMinecraft.mc.player.getEyePos());
            float targetYaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
            float targetPitch =
                    (float)
                            MathHelper.clamp(
                                    -Math.toDegrees(Math.atan2(dir.y, Math.hypot(dir.x, dir.z))),
                                    -89.0,
                                    89.0);
            Rotation targetAngle = new Rotation(targetYaw, targetPitch);
            update(target, targetAngle, false);
        }
    }

    public static void update(LivingEntity target, Rotation targetAngle, boolean elytraVisual) {
        if (IMinecraft.mc.player == null || target == null || !target.isAlive()
                || targetAngle == null || !Float.isFinite(targetAngle.yaw)
                || !Float.isFinite(targetAngle.pitch)) {
            reset();
            return;
        }
        float actualYaw = IMinecraft.mc.player.getYaw();
        float actualPitch = IMinecraft.mc.player.getPitch();
        if (!Float.isFinite(actualYaw) || !Float.isFinite(actualPitch)) {
            reset();
            return;
        }
        if (!initialized || trackedTarget != target) {
            trackedTarget = target;
            lastYawStep = 0.0F;
            lastPitchStep = 0.0F;
            initialized = true;
        }
        // Always start at the angle actually applied by the rotation component.
        lastYaw = actualYaw;
        lastPitch = actualPitch;
        float yawError = MathHelper.wrapDegrees(targetAngle.yaw - lastYaw);
        float pitchError = MathHelper.clamp(targetAngle.pitch, -89.0F, 89.0F) - lastPitch;
        float yawStep = boundedStep(yawError, lastYawStep, 24.0F, 4.0F, 0.22F);
        float pitchStep = boundedStep(pitchError, lastPitchStep, 10.0F, 2.0F, 0.16F);
        yawStep = quantiseBounded(yawStep, yawError, 24.0F);
        pitchStep = quantiseBounded(pitchStep, pitchError, 10.0F);
        float nextPitch = lastPitch + pitchStep;
        if (nextPitch < -89.0F || nextPitch > 89.0F) {
            pitchStep = quantiseBounded(pitchStep,
                    MathHelper.clamp(nextPitch, -89.0F, 89.0F) - lastPitch, 10.0F);
        }
        URotations.update(new Rotation(lastYaw + yawStep, lastPitch + pitchStep),
                Math.abs(yawStep), Math.abs(pitchStep), 15.0F, 6.5F, 0, 15, false);
        // Another component may reject this request because of its priority.
        lastYawStep = MathHelper.wrapDegrees(IMinecraft.mc.player.getYaw() - actualYaw);
        lastPitchStep = IMinecraft.mc.player.getPitch() - actualPitch;
    }

    private static float boundedStep(float error, float previous, float speed,
            float acceleration, float gain) {
        float desired = MathHelper.clamp(error * gain, -speed, speed);
        float step = previous + MathHelper.clamp(desired - previous, -acceleration, acceleration);
        if (Math.signum(step) != Math.signum(error)) return 0.0F;
        return Math.copySign(Math.min(Math.abs(step), Math.abs(error)), error);
    }

    private static float quantiseBounded(float step, float error, float limit) {
        float gcd = GCDUtil.getGCDValue();
        float bound = Math.min(Math.abs(error), limit);
        if (!Float.isFinite(gcd) || gcd <= 0.0F) return 0.0F;
        float units = Math.min(Math.round(Math.abs(step) / gcd),
                (float) Math.floor(bound / gcd));
        return Math.copySign(units * gcd, error);
    }

    private static float quantise(float delta) {
        float gcd = GCDUtil.getGCDValue();
        return gcd > 0.0F && Float.isFinite(gcd) ? GCDUtil.getSensitivity(delta) : delta;
    }

    public static void state() {
        reset();
    }

    public static void reset() {
        trackedTarget = null;
        initialized = false;
        lastYawStep = 0.0F;
        lastPitchStep = 0.0F;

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

    public static int getPing() {
        if (IMinecraft.mc.getNetworkHandler() != null && IMinecraft.mc.player != null) {
            PlayerListEntry entry =
                    IMinecraft.mc
                            .getNetworkHandler()
                            .getPlayerListEntry(IMinecraft.mc.player.getUuid());
            if (entry != null) {
                return entry.getLatency();
            }
        }

        return 50;
    }
}
