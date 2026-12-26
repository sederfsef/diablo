package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.module.impl.combat.auraComponent.RayTraceUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;
import diadlo.utils.other.Mathf;

import java.util.concurrent.ThreadLocalRandom;

@Environment(EnvType.CLIENT)
public class UFunTestRotation {
    private static final long SMOOTHBACK_DURATION_MS = 100L;
    private static long smoothbackShakeStartMs = -1L;
    private static float releaseFromYaw = 0.0F;
    private static float releaseFromPitch = 0.0F;
    private static boolean hasReleaseFrom = false;
    private static float releaseToYaw = 0.0F;
    private static float releaseToPitch = 0.0F;
    private static boolean hasReleaseTo = false;
    private static LivingEntity trackedTarget = null;
    private static float startYaw = 0.0F;
    private static float startPitch = 0.0F;
    private static float targetStartYaw = 0.0F;
    private static float targetStartPitch = 0.0F;
    private static float initialRotationDistance = 0.0F;
    private static boolean hasRotationStart = false;
    private static float basePitch = 0.0F;
    private static Vec3d aimOffset = Vec3d.ZERO;
    private static float speedNoiseYaw = 1.0F;
    private static float speedNoisePitch = 1.0F;
    private static int noiseTick = 0;
    private static final float AIM_OFFSET_RANGE = 0.08F;
    private static final float SPEED_NOISE_RANGE = 0.1F;
    private static final int NOISE_UPDATE_INTERVAL = 3;
    private static float tremorPhase = 0.0F;
    private static float tremorIntensity = 0.0F;
    private static final float TREMOR_BASE_AMP = 0.6F;
    private static final float TREMOR_HIT_AMP = 2.5F;
    private static final float TREMOR_PHASE_STEP = 1.9F;
    private static final float TREMOR_DECAY = 0.06F;
    private static int flickTicks = 0;
    private static float flickYawOffset = 0.0F;
    private static final float POST_HIT_FLICK_DEG = 20.0F;
    private static final float POST_HIT_FLICK_CHANCE = 0.6F;
    private static final int POST_HIT_FLICK_TICKS = 3;

    public static void rotation(LivingEntity target, float attackDist, float rotateDist) {
        rotation(target, attackDist, rotateDist, target != null ? target.getEyePos() : null);
    }

    public static void rotation(
            LivingEntity target, float attackDist, float rotateDist, Vec3d point) {
        if (IMinecraft.mc.player != null && target != null && point != null) {
            smoothbackShakeStartMs = -1L;
            hasReleaseFrom = false;
            hasReleaseTo = false;
            noiseTick++;
            if (noiseTick % 3 == 0) {
                speedNoiseYaw = 1.0F + Mathf.randomValue(-0.1F, 0.1F);
                speedNoisePitch = 1.0F + Mathf.randomValue(-0.1F, 0.1F);
            }

            Vec3d directionVec = point.subtract(IMinecraft.mc.player.getEyePos());
            float targetYaw = (float) Math.toDegrees(Math.atan2(-directionVec.x, directionVec.z));
            float targetPitch =
                    (float)
                            MathHelper.clamp(
                                    -Math.toDegrees(
                                            Math.atan2(
                                                    directionVec.y,
                                                    Math.hypot(directionVec.x, directionVec.z))),
                                    -90.0,
                                    90.0);
            float currentYaw = IMinecraft.mc.player.getYaw();
            float currentPitch = IMinecraft.mc.player.getPitch();
            boolean isNewRotation = false;
            if (trackedTarget != target) {
                isNewRotation = true;
            } else if (!hasRotationStart) {
                isNewRotation = true;
            } else {
                float yawShift = Math.abs(MathHelper.wrapDegrees(targetYaw - targetStartYaw));
                float pitchShift = Math.abs(targetPitch - targetStartPitch);
                if (yawShift > 8.0F || pitchShift > 5.0F) {
                    isNewRotation = true;
                }
            }

            if (isNewRotation) {
                trackedTarget = target;
                startYaw = currentYaw;
                startPitch = currentPitch;
                targetStartYaw = targetYaw;
                targetStartPitch = targetPitch;
                hasRotationStart = true;
                float startDeltaYaw = MathHelper.wrapDegrees(targetYaw - startYaw);
                float startDeltaPitch = targetPitch - startPitch;
                initialRotationDistance =
                        (float)
                                Math.max(
                                        Math.hypot(
                                                Math.abs(startDeltaYaw), Math.abs(startDeltaPitch)),
                                        1.0E-4);
                aimOffset =
                        new Vec3d(
                                Mathf.randomValue(-0.08F, 0.08F),
                                Mathf.randomValue(-0.04F, 0.04F),
                                Mathf.randomValue(-0.08F, 0.08F));
            }

            Vec3d adjustedPoint = point.add(aimOffset);
            Vec3d adjDirectionVec = adjustedPoint.subtract(IMinecraft.mc.player.getEyePos());
            float adjTargetYaw =
                    (float) Math.toDegrees(Math.atan2(-adjDirectionVec.x, adjDirectionVec.z));
            float adjTargetPitch =
                    (float)
                            MathHelper.clamp(
                                    -Math.toDegrees(
                                            Math.atan2(
                                                    adjDirectionVec.y,
                                                    Math.hypot(
                                                            adjDirectionVec.x, adjDirectionVec.z))),
                                    -90.0,
                                    90.0);
            if (flickTicks > 0) {
                adjTargetYaw = MathHelper.wrapDegrees(adjTargetYaw + flickYawOffset);
                flickTicks--;
            }

            float currentDeltaYaw = MathHelper.wrapDegrees(adjTargetYaw - currentYaw);
            float currentDeltaPitch = adjTargetPitch - currentPitch;
            float currentDistance =
                    (float)
                            Math.max(
                                    Math.hypot(
                                            Math.abs(currentDeltaYaw), Math.abs(currentDeltaPitch)),
                                    1.0E-4);
            float rotationProgress =
                    initialRotationDistance > 1.0E-4
                            ? MathHelper.clamp(
                                    1.0F - currentDistance / initialRotationDistance, 0.0F, 1.0F)
                            : 1.0F;
            float distanceToTarget = (float) IMinecraft.mc.player.getEyePos().distanceTo(point);
            float maxDist = attackDist + rotateDist + 2.0F;
            float distanceFactor = 1.0F - MathHelper.clamp(distanceToTarget / maxDist, 0.0F, 1.0F);
            float combinedProgress = rotationProgress * 0.65F + distanceFactor * 0.35F;
            combinedProgress = MathHelper.clamp(combinedProgress, 0.0F, 1.0F);
            float easedProgress =
                    combinedProgress * combinedProgress * (3.0F - 2.0F * combinedProgress);
            float deltaYaw = MathHelper.wrapDegrees(adjTargetYaw - currentYaw);
            float deltaPitch = adjTargetPitch - currentPitch;
            float hypot =
                    (float) Math.max(Math.hypot(Math.abs(deltaYaw), Math.abs(deltaPitch)), 1.0E-4);
            boolean onRay =
                    RayTraceUtil.rayTraceSingleEntity(
                            currentYaw, currentPitch, attackDist + rotateDist + 0.1F, target);
            boolean inAir = !IMinecraft.mc.player.isOnGround();
            float baseYawSpeed;
            float basePitchSpeed;
            if (inAir) {
                baseYawSpeed = Mathf.randomValue(18.0F, 40.0F);
                basePitchSpeed = Mathf.randomValue(18.0F, 30.0F);
            } else {
                baseYawSpeed = Mathf.randomValue(20.0F, 38.0F);
                basePitchSpeed = Mathf.randomValue(18.0F, 26.0F);
            }

            float speedMultiplier = 1.0F + 1.2F * easedProgress;
            float yawMaxSpeed = baseYawSpeed * speedMultiplier;
            float pitchMaxSpeed = basePitchSpeed * speedMultiplier;
            if (!onRay) {
                yawMaxSpeed = Math.max(yawMaxSpeed, 35.0F);
                pitchMaxSpeed = Math.max(pitchMaxSpeed, 30.0F);
            }

            yawMaxSpeed *= speedNoiseYaw;
            pitchMaxSpeed *= speedNoisePitch;
            if (rotationProgress > 0.88F) {
                float precisionFactor = 1.0F - (rotationProgress - 0.88F) / 0.12F * 0.35F;
                yawMaxSpeed *= Math.max(precisionFactor, 0.65F);
                pitchMaxSpeed *= Math.max(precisionFactor, 0.65F);
            }

            float maxYaw = Math.abs(deltaYaw / hypot) * yawMaxSpeed;
            float maxPitch = Math.abs(deltaPitch / hypot) * pitchMaxSpeed;
            tremorPhase++;
            if (tremorIntensity > 0.0F) {
                tremorIntensity = Math.max(0.0F, tremorIntensity - 0.06F);
            }

            float tremAmpYaw = 0.6F + 2.5F * tremorIntensity;
            float tremAmpPitch = 0.3F + 1.125F * tremorIntensity;
            float tremorYaw = (float) Math.sin(tremorPhase) * tremAmpYaw;
            float tremorPitch = (float) Math.cos(tremorPhase * 1.37F) * tremAmpPitch;
            float newYaw = currentYaw + MathHelper.clamp(deltaYaw, -maxYaw, maxYaw) + tremorYaw;
            basePitch =
                    MathHelper.clamp(
                            currentPitch
                                    + MathHelper.clamp(deltaPitch, -maxPitch, maxPitch)
                                    + tremorPitch,
                            -90.0F,
                            90.0F);
            Rotation rot = new Rotation(newYaw, basePitch);
            URotations.update(rot, yawMaxSpeed, pitchMaxSpeed, 20.0F, 18.0F, 0, 15, false);
        }
    }

    public static void onAttack() {
        tremorIntensity = 1.0F;
        if (ThreadLocalRandom.current().nextFloat() < 0.6F) {
            float sign = ThreadLocalRandom.current().nextBoolean() ? 1.0F : -1.0F;
            flickYawOffset = sign * (20.0F + Mathf.randomValue(-3.0F, 3.0F));
            flickTicks = 3;
        }
    }

    public static boolean smoothBack() {
        if (IMinecraft.mc.player == null) {
            return true;
        } else {
            float currentYaw = IMinecraft.mc.player.getYaw();
            float currentPitch = IMinecraft.mc.player.getPitch();
            if (smoothbackShakeStartMs < 0L) {
                smoothbackShakeStartMs = System.currentTimeMillis();
                releaseFromYaw = currentYaw;
                releaseFromPitch = currentPitch;
                hasReleaseFrom = true;
                releaseToYaw = FreeLookUtil.freeYaw;
                releaseToPitch = FreeLookUtil.freePitch;
                hasReleaseTo = true;
            } else if (hasReleaseTo) {
                releaseToYaw = FreeLookUtil.freeYaw;
                releaseToPitch = FreeLookUtil.freePitch;
            }

            float toYaw = hasReleaseTo ? releaseToYaw : FreeLookUtil.freeYaw;
            float toPitch = hasReleaseTo ? releaseToPitch : FreeLookUtil.freePitch;
            float t =
                    smoothbackShakeStartMs >= 0L
                            ? MathHelper.clamp(
                                    (float) (System.currentTimeMillis() - smoothbackShakeStartMs)
                                            / 100.0F,
                                    0.0F,
                                    1.0F)
                            : 1.0F;
            float tEased = 1.0F - (float) Math.pow(1.0F - t, 3.0);
            float deltaYaw = MathHelper.wrapDegrees(toYaw - currentYaw);
            float deltaPitch = toPitch - currentPitch;
            float hypot =
                    (float) Math.max(Math.hypot(Math.abs(deltaYaw), Math.abs(deltaPitch)), 1.0E-4);
            float yawSpeed = MathHelper.lerp(tEased, 18.0F, 35.0F);
            float pitchSpeed = MathHelper.lerp(tEased, 16.0F, 28.0F);
            float maxYaw = Math.abs(deltaYaw / hypot) * yawSpeed;
            float maxPitch = Math.abs(deltaPitch / hypot) * pitchSpeed;
            float lerpK = MathHelper.lerp(tEased, 0.28F, 0.35F);
            float newYaw =
                    MathHelper.lerp(
                            lerpK,
                            currentYaw,
                            currentYaw + MathHelper.clamp(deltaYaw, -maxYaw, maxYaw));
            float newPitch =
                    MathHelper.clamp(
                            MathHelper.lerp(
                                    lerpK,
                                    currentPitch,
                                    currentPitch
                                            + MathHelper.clamp(deltaPitch, -maxPitch, maxPitch)),
                            -90.0F,
                            90.0F);
            if (smoothbackShakeStartMs >= 0L && hasReleaseFrom) {
                newYaw = MathHelper.lerpAngleDegrees(tEased, releaseFromYaw, newYaw);
                newPitch = MathHelper.lerp(tEased, releaseFromPitch, newPitch);
                if (t >= 1.0F) {
                    hasReleaseFrom = false;
                    hasReleaseTo = false;
                }
            }

            boolean done = t >= 1.0F && Math.abs(deltaYaw) < 1.0F && Math.abs(deltaPitch) < 1.0F;
            if (!done) {
                FreeLookUtil.active = true;
                Rotation rot = new Rotation(newYaw, MathHelper.clamp(newPitch, -90.0F, 90.0F));
                URotations.update(rot, maxYaw, maxPitch, 25.0F, 28.0F, 2, 15, false);
            } else {
                hasRotationStart = false;
                trackedTarget = null;
                flickTicks = 0;
                tremorIntensity = 0.0F;
                smoothbackShakeStartMs = -1L;
                hasReleaseFrom = false;
                hasReleaseTo = false;
                FreeLookUtil.active = false;
                URotations.currentTask = URotations.RotationTask.IDLE;
            }

            return done;
        }
    }

    public static void state() {
        basePitch = IMinecraft.mc.player.getPitch();
        smoothbackShakeStartMs = -1L;
        hasReleaseFrom = false;
        hasReleaseTo = false;
        hasRotationStart = false;
        trackedTarget = null;
        aimOffset = Vec3d.ZERO;
        speedNoiseYaw = 1.0F;
        speedNoisePitch = 1.0F;
        noiseTick = 0;
        tremorPhase = 0.0F;
        tremorIntensity = 0.0F;
        flickTicks = 0;
        flickYawOffset = 0.0F;
    }
}
