package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import diadlo.Diadlo;
import diadlo.event.player.EventInput;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.impl.combat.auraComponent.AuraUtil;
import diadlo.module.impl.combat.auraComponent.GCDUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Environment(EnvType.CLIENT)
public final class USpooky2Rotation {
    private static float adjYaw;
    private static float adjPitch;
    private static float smoothPrevYawShift;
    private static float smoothPrevPitchShift;
    private static int engageTicks;
    private static final int ENGAGE_DURATION_TICKS = 5;
    private static final float ENGAGE_START_FACTOR = 0.78F;
    private static Vec3d lockedHitOffset = null;
    private static int lockedTargetId = -1;
    private static int lockEvaluatedAge = -1;
    private static Vec3d lockEvaluatedAtPlayerPos = null;
    private static int confirmedTicks = 0;
    private static final int MIN_CONFIRM_TICKS = 2;
    private static final int LOCK_REEVAL_INTERVAL = 4;
    private static final double LOCK_REEVAL_MOVE_DIST = 0.4;
    private static final int ANCHOR_HEAD = 0;
    private static final int ANCHOR_CHEST = 1;
    private static int anchorMode = 1;
    private static int hitsOnCurrentAnchor = 0;
    private static int currentAnchorThreshold = 8;
    private static boolean requestAnchorRepick = false;
    private static final int ANCHOR_HITS_MIN = 7;
    private static final int ANCHOR_HITS_MAX = 9;
    private static float trackAdjJitter = 0.0F;
    private static int trackJitterRerollAtAge = -1;
    private static long wobbleEpochMs = 0L;
    private static double wobbleFreqX = 0.55;
    private static double wobbleFreqY = 0.73;
    private static double wobbleFreqZ = 0.41;
    private static double wobblePhaseX = 0.0;
    private static double wobblePhaseY = 0.0;
    private static double wobblePhaseZ = 0.0;
    private static double wobbleSignX = 1.0;
    private static double wobbleSignY = 1.0;
    private static double wobbleSignZ = 1.0;
    private static double prevWobbleFreqX = 0.0;
    private static double prevWobbleFreqY = 0.0;
    private static double prevWobbleFreqZ = 0.0;
    private static final double WOBBLE_AMP_X_FRACT = 0.18;
    private static final double WOBBLE_AMP_Y = 0.07;
    private static final double WOBBLE_AMP_Z_FRACT = 0.18;
    private static final double WOBBLE_BBOX_MARGIN = 0.04;
    private static final double CLOSE_TRACK_RANGE = 4.0;
    private static final double CLOSE_TRACK_CENTER_BIAS_RANGE = 1.8;
    private static final double CLOSE_RANGE_WOBBLE_FACTOR = 0.6;
    private static Vec3d prevTargetPos = null;
    private static int prevTargetPosId = -1;
    private static boolean retreatActive = false;
    private static int retreatTicks = 0;
    private static float retreatPrevYawStep = 0.0F;
    private static float retreatPrevPitchStep = 0.0F;
    private static boolean engagementClearedForRetreat = false;
    private static final int RETREAT_MAX_TICKS = 60;
    private static final float RETREAT_DONE_EPS = 0.6F;
    private static final float RETREAT_EASE = 0.18F;
    private static final float RETREAT_START_FACTOR = 0.35F;
    private static final int RETREAT_EASE_IN_TICKS = 6;
    private static final float RETREAT_MAX_STEP_YAW = 14.0F;
    private static final float RETREAT_MAX_STEP_PITCH = 10.0F;
    private static final float YAW_SPEED_BASE = 35.0F;
    private static final float YAW_SPEED_MAX = 50.0F;
    private static final float PITCH_SPEED_BASE = 30.0F;
    private static final float PITCH_SPEED_MAX = 42.0F;
    private static final float URGENT_SPEED_MULT = 1.25F;
    private static final float URGENT_CATCHUP_MULT = 1.4F;
    private static final float SAFE_MAX_DELTA_PER_TICK_YAW = 75.0F;
    private static final float SAFE_MAX_DELTA_PER_TICK_PITCH = 60.0F;
    private static final float YAW_RETURN_SPEED = 25.0F;
    private static final float PITCH_RETURN_SPEED = 22.0F;
    private static final float SMOOTH_ALPHA_FAR_BIG = 0.85F;
    private static final float SMOOTH_ALPHA_FAR_MID = 0.55F;
    private static final float SMOOTH_ALPHA_FAR_SMALL = 0.4F;
    private static final float SMOOTH_ALPHA_CLOSE_BIG = 0.92F;
    private static final float SMOOTH_ALPHA_CLOSE_MID = 0.8F;
    private static final float SMOOTH_ALPHA_CLOSE_SMALL = 0.7F;
    private static boolean urgentSearch = false;

    private USpooky2Rotation() {}

    public static void rotation(
            LivingEntity target, float attackDist, float rotateDist, Vec3d fallbackPoint) {
        if (IMinecraft.mc.player != null && IMinecraft.mc.world != null && target != null) {
            boolean throughWalls = readThroughWalls();
            retreatActive = false;
            engagementClearedForRetreat = false;
            updateEngage();
            updateHumanAttention();
            updateSpookyLock(target, attackDist, throughWalls);
            updateSpookyConfirmation(target, attackDist);
            applyRotation(target, fallbackPoint);
            prevTargetPos = posOf(target);
            prevTargetPosId = target.getId();
        }
    }

    public static void onAttack() {
        hitsOnCurrentAnchor++;
        if (hitsOnCurrentAnchor >= currentAnchorThreshold) {
            anchorMode = anchorMode == 0 ? 1 : 0;
            hitsOnCurrentAnchor = 0;
            currentAnchorThreshold = 7 + ThreadLocalRandom.current().nextInt(3);
            requestAnchorRepick = true;
            rerollWobblePattern();
        }
    }

    public static void reset() {
        clearEngagement();
        finishRetreat();
        engagementClearedForRetreat = false;
    }

    private static void clearEngagement() {
        adjYaw = 0.0F;
        adjPitch = 0.0F;
        smoothPrevYawShift = 0.0F;
        smoothPrevPitchShift = 0.0F;
        engageTicks = 0;
        resetSpookyLock();
        hitsOnCurrentAnchor = 0;
        currentAnchorThreshold = 7 + ThreadLocalRandom.current().nextInt(3);
        anchorMode = ThreadLocalRandom.current().nextBoolean() ? 0 : 1;
        rerollWobblePattern();
        requestAnchorRepick = true;
        trackAdjJitter = 0.0F;
        trackJitterRerollAtAge = -1;
        urgentSearch = false;
        prevTargetPos = null;
        prevTargetPosId = -1;
    }

    public static void state() {
        reset();
    }

    public static void onEnableSync() {
        reset();
        if (IMinecraft.mc.player != null) {
            FreeLookUtil.freeYaw = IMinecraft.mc.player.getYaw();
            FreeLookUtil.freePitch = IMinecraft.mc.player.getPitch();
        }
    }

    public static void onDisableLockView() {
        if (IMinecraft.mc.player != null) {
            FreeLookUtil.freeYaw = IMinecraft.mc.player.getYaw();
            FreeLookUtil.freePitch = IMinecraft.mc.player.getPitch();
            FreeLookUtil.active = false;
            URotations.currentTask = URotations.RotationTask.IDLE;
            URotations.currentPriority = 0;
        }

        reset();
    }

    public static boolean smoothBack() {
        if (IMinecraft.mc.player == null) {
            return true;
        } else {
            if (!engagementClearedForRetreat) {
                clearEngagement();
                engagementClearedForRetreat = true;
            }

            float intentYaw = FreeLookUtil.freeYaw;
            float intentPitch = FreeLookUtil.freePitch;
            float curYaw = IMinecraft.mc.player.getYaw();
            float curPitch = IMinecraft.mc.player.getPitch();
            float yawDiff = MathHelper.wrapDegrees(intentYaw - curYaw);
            float pitchDiff = intentPitch - curPitch;
            if (Math.abs(yawDiff) <= 0.6F && Math.abs(pitchDiff) <= 0.6F) {
                finishRetreat();
                FreeLookUtil.active = false;
                URotations.currentTask = URotations.RotationTask.IDLE;
                return true;
            } else {
                if (!retreatActive) {
                    retreatActive = true;
                    retreatTicks = 0;
                    retreatPrevYawStep = 0.0F;
                    retreatPrevPitchStep = 0.0F;
                }

                retreatTicks++;
                if (retreatTicks > 60) {
                    finishRetreat();
                    FreeLookUtil.active = false;
                    URotations.currentTask = URotations.RotationTask.IDLE;
                    return true;
                } else {
                    float easeIn;
                    if (retreatTicks >= 6) {
                        easeIn = 1.0F;
                    } else {
                        float t = retreatTicks / 6.0F;
                        float smooth = t * t * (3.0F - 2.0F * t);
                        easeIn = 0.35F + 0.65F * smooth;
                    }

                    float ease = 0.18F * easeIn;
                    float yawStep = yawDiff * ease;
                    float pitchStep = pitchDiff * ease;
                    yawStep = retreatPrevYawStep * 0.45F + yawStep * 0.55F;
                    pitchStep = retreatPrevPitchStep * 0.45F + pitchStep * 0.55F;
                    yawStep = MathHelper.clamp(yawStep, -14.0F, 14.0F);
                    pitchStep = MathHelper.clamp(pitchStep, -10.0F, 10.0F);
                    retreatPrevYawStep = yawStep;
                    retreatPrevPitchStep = pitchStep;
                    float newYaw = curYaw + yawStep;
                    float newPitch = MathHelper.clamp(curPitch + pitchStep, -89.5F, 89.5F);
                    FreeLookUtil.active = true;
                    URotations.update(
                            new Rotation(newYaw, newPitch),
                            Math.abs(yawStep) + 1.0F,
                            Math.abs(pitchStep) + 1.0F,
                            Math.abs(yawStep) + 1.0F,
                            Math.abs(pitchStep) + 1.0F,
                            2,
                            15,
                            false);
                    return false;
                }
            }
        }
    }

    private static void finishRetreat() {
        retreatActive = false;
        retreatTicks = 0;
        retreatPrevYawStep = 0.0F;
        retreatPrevPitchStep = 0.0F;
    }

    public static void applyStepOut(EventInput event) {
        LivingEntity target = AttackAura.target;
        if (target != null && IMinecraft.mc.player != null) {
            Box playerBox = IMinecraft.mc.player.getBoundingBox();
            Box targetBox = target.getBoundingBox();
            if (playerBox.intersects(targetBox)) {
                Vec3d playerCenter = playerBox.getCenter();
                Vec3d targetCenter = targetBox.getCenter();
                double awayX = playerCenter.x - targetCenter.x;
                double awayZ = playerCenter.z - targetCenter.z;
                double awayLen = Math.hypot(awayX, awayZ);
                if (awayLen < 0.001) {
                    double tdx = 0.0;
                    double tdz = 0.0;
                    if (prevTargetPos != null && prevTargetPosId == target.getId()) {
                        tdx = target.getX() - prevTargetPos.x;
                        tdz = target.getZ() - prevTargetPos.z;
                    }

                    double tdLen = Math.hypot(tdx, tdz);
                    if (!(tdLen > 0.001)) {
                        event.setForward(-1.0F);
                        return;
                    }

                    awayX = tdx;
                    awayZ = tdz;
                    awayLen = tdLen;
                }

                double nx = awayX / awayLen;
                double nz = awayZ / awayLen;
                double yawRad = Math.toRadians(IMinecraft.mc.player.getYaw());
                double sin = Math.sin(yawRad);
                double cos = Math.cos(yawRad);
                double localForward = -sin * nx + cos * nz;
                double localStrafe = -cos * nx - sin * nz;
                float fwd = (float) Math.signum(localForward);
                float str = (float) Math.signum(localStrafe);
                if (Math.abs(localForward) > Math.abs(localStrafe) * 1.8) {
                    str = 0.0F;
                } else if (Math.abs(localStrafe) > Math.abs(localForward) * 1.8) {
                    fwd = 0.0F;
                }

                event.setForward(fwd);
                event.setStrafe(str);
            }
        }
    }

    public static boolean isAimReady(LivingEntity target, float attackDist) {
        if (target != null && IMinecraft.mc.player != null) {
            Vec3d eyePos = IMinecraft.mc.player.getCameraPosVec(1.0F);
            Box bbox = target.getBoundingBox();
            Box predictedBbox = getPredictedTargetBoxForAim(target);
            if (!bbox.expand(0.1).contains(eyePos) && !predictedBbox.expand(0.1).contains(eyePos)) {
                Vec3d lookVec = IMinecraft.mc.player.getRotationVec(1.0F);
                double reach = attackDist + 0.5;
                Vec3d reachVec = eyePos.add(lookVec.multiply(reach));
                Optional<Vec3d> liveCurrent = bbox.raycast(eyePos, reachVec);
                Optional<Vec3d> livePredicted = predictedBbox.raycast(eyePos, reachVec);
                if (liveCurrent.isEmpty() && livePredicted.isEmpty()) {
                    confirmedTicks = 0;
                    urgentSearch = true;
                    return false;
                } else if (confirmedTicks >= 2) {
                    urgentSearch = false;
                    return true;
                } else {
                    urgentSearch = true;
                    return false;
                }
            } else {
                urgentSearch = false;
                return true;
            }
        } else {
            return false;
        }
    }

    private static void applyRotation(LivingEntity target, Vec3d fallbackPoint) {
        Vec3d eyePos = IMinecraft.mc.player.getCameraPosVec(1.0F);
        Vec3d aimPoint = resolveAimPoint(target, eyePos, fallbackPoint);
        Vec3d lookVec = IMinecraft.mc.player.getRotationVec(1.0F);
        Vec3d reachVec = eyePos.add(lookVec.multiply(999.0));
        Box solidBox = getPredictedTargetBoxForAim(target);
        double shrinkXZ = 0.1;
        double shrinkY = 0.1;
        solidBox =
                new Box(
                        solidBox.minX + solidBox.getLengthX() * shrinkXZ / 2.0,
                        solidBox.minY,
                        solidBox.minZ + solidBox.getLengthZ() * shrinkXZ / 2.0,
                        solidBox.maxX - solidBox.getLengthX() * shrinkXZ / 2.0,
                        solidBox.maxY - solidBox.getLengthY() * shrinkY,
                        solidBox.maxZ - solidBox.getLengthZ() * shrinkXZ / 2.0);
        Optional<Vec3d> hit = solidBox.raycast(eyePos, reachVec);
        boolean inside = solidBox.contains(eyePos);
        float adjYawStep;
        float adjPitchStep;
        if (hit.isPresent() || inside) {
            adjYawStep = -ThreadLocalRandom.current().nextFloat(0.005F, 0.02F);
            adjPitchStep = -ThreadLocalRandom.current().nextFloat(0.007F, 0.02F);
        } else if (target.isInSwimmingPose()) {
            adjYawStep = ThreadLocalRandom.current().nextFloat(9.1E-5F, 0.009F);
            adjPitchStep = ThreadLocalRandom.current().nextFloat(9.0E-5F, 9.0E-4F);
        } else {
            adjYawStep = ThreadLocalRandom.current().nextFloat(9.0E-5F, 0.009F);
            adjPitchStep = ThreadLocalRandom.current().nextFloat(9.0E-4F, 0.009F);
        }

        Vec2f targetRot = AuraUtil.getRotations(aimPoint);
        float currentYaw = IMinecraft.mc.player.getYaw();
        float currentPitch = IMinecraft.mc.player.getPitch();
        float diffYaw = MathHelper.wrapDegrees(targetRot.x - currentYaw);
        float diffPitch = MathHelper.wrapDegrees(targetRot.y - currentPitch);
        float yawDeltaAbs = Math.abs(diffYaw);
        float pitchDeltaAbs = Math.abs(diffPitch);
        float catchUpYaw = computeCatchUpFactor(yawDeltaAbs);
        float catchUpPitch = computeCatchUpFactor(pitchDeltaAbs * 0.6F);
        boolean urgent = urgentSearch;
        boolean closeTracking = isCloseRangeTracking(target);
        if (urgent && !closeTracking) {
            catchUpYaw *= 1.4F;
            catchUpPitch *= 1.4F;
        }

        float engage = getEngageFactor();
        catchUpYaw *= engage;
        catchUpPitch *= engage;
        if (adjYawStep > 0.0F) {
            adjYawStep *= catchUpYaw;
        }

        if (adjPitchStep > 0.0F) {
            adjPitchStep *= catchUpPitch;
        }

        adjYaw = MathHelper.clamp(adjYaw + adjYawStep, 0.0F, 1.0F);
        adjPitch = MathHelper.clamp(adjPitch + adjPitchStep, 0.0F, 1.0F);
        float yawShift = diffYaw * adjYaw;
        float pitchShift = diffPitch * adjPitch;
        yawShift = MathHelper.clamp(yawShift, -75.0F, 75.0F);
        pitchShift = MathHelper.clamp(pitchShift, -60.0F, 60.0F);
        boolean pointBlank = target.getBoundingBox().expand(-0.02).contains(eyePos);
        if (closeTracking) {
            float baseAdj = pointBlank ? 0.72F : 0.82F;
            float adjJitter = trackAdjJitter;
            float trackAdj = MathHelper.clamp(baseAdj + adjJitter, 0.65F, 0.92F);
            adjYaw = Math.max(adjYaw, trackAdj);
            adjPitch = Math.max(adjPitch, trackAdj);
            yawShift = diffYaw * adjYaw;
            pitchShift = diffPitch * adjPitch;
            float maxYawStep = pointBlank ? 30.0F : 44.0F;
            float maxPitchStep = pointBlank ? 19.0F : 27.0F;
            yawShift = MathHelper.clamp(yawShift, -maxYawStep, maxYawStep);
            pitchShift = MathHelper.clamp(pitchShift, -maxPitchStep, maxPitchStep);
        }

        float yawAlpha = pickSmoothAlpha(yawDeltaAbs, closeTracking);
        float pitchAlpha = pickSmoothAlpha(pitchDeltaAbs, closeTracking);
        if (!closeTracking) {
            float alphaJitter = ThreadLocalRandom.current().nextFloat(-0.06F, 0.06F);
            yawAlpha = MathHelper.clamp(yawAlpha + alphaJitter, 0.2F, 0.95F);
            pitchAlpha = MathHelper.clamp(pitchAlpha + alphaJitter, 0.2F, 0.95F);
        }

        float prevYawShift = smoothPrevYawShift;
        float prevPitchShift = smoothPrevPitchShift;
        if (Math.signum(yawShift) != 0.0F
                && Math.signum(prevYawShift) != 0.0F
                && Math.signum(yawShift) != Math.signum(prevYawShift)) {
            prevYawShift = 0.0F;
        }

        if (Math.signum(pitchShift) != 0.0F
                && Math.signum(prevPitchShift) != 0.0F
                && Math.signum(pitchShift) != Math.signum(prevPitchShift)) {
            prevPitchShift = 0.0F;
        }

        float smoothedYaw = yawAlpha * yawShift + (1.0F - yawAlpha) * prevYawShift;
        float smoothedPitch = pitchAlpha * pitchShift + (1.0F - pitchAlpha) * prevPitchShift;
        smoothPrevYawShift = smoothedYaw;
        smoothPrevPitchShift = smoothedPitch;
        float newYaw = currentYaw + smoothedYaw;
        float newPitch = currentPitch + smoothedPitch;
        newYaw = GCDUtil.snapToCameraGCD(currentYaw, newYaw);
        newPitch = GCDUtil.snapPitchToCameraGCD(currentPitch, newPitch);
        boolean hasFreeSpaceAround =
                IMinecraft.mc.world.isSpaceEmpty(
                        IMinecraft.mc.player,
                        IMinecraft.mc.player.getBoundingBox().expand(0.55, 0.35, 0.55));
        boolean lowCeiling = isLowCeiling();
        float jitterDamp = hasFreeSpaceAround && !lowCeiling && !pointBlank ? 1.0F : 0.05F;
        newYaw += ThreadLocalRandom.current().nextFloat(-0.35F, 0.35F) * jitterDamp;
        newPitch += ThreadLocalRandom.current().nextFloat(-0.18F, 0.18F) * jitterDamp;
        newPitch = MathHelper.clamp(newPitch, -89.5F, 89.5F);
        float yawSpeed = computeRotationSpeed(yawDeltaAbs, 35.0F, 50.0F);
        float pitchSpeed = computeRotationSpeed(pitchDeltaAbs, 30.0F, 42.0F);
        if (urgent && !closeTracking) {
            yawSpeed = Math.min(75.0F, yawSpeed * 1.25F);
            pitchSpeed = Math.min(60.0F, pitchSpeed * 1.25F);
        }

        yawSpeed *= engage;
        pitchSpeed *= engage;
        URotations.update(
                new Rotation(newYaw, newPitch), yawSpeed, pitchSpeed, 25.0F, 22.0F, 0, 15, false);
    }

    private static Vec3d resolveAimPoint(LivingEntity target, Vec3d eyePos, Vec3d fallbackPoint) {
        Vec3d locked = getWobbledLockedWorldPoint(target);
        if (locked != null) {
            return locked;
        } else {
            Box predictedBox = getPredictedTargetBoxForAim(target);
            if (predictedBox.expand(0.2).contains(eyePos)) {
                return stableBodyPoint(target);
            } else {
                Vec3d closest = closestPointOnBox(eyePos, predictedBox);
                if (eyePos.squaredDistanceTo(closest) < 0.09) {
                    return stableBodyPoint(target);
                } else if (closest != null) {
                    return closest;
                } else {
                    return fallbackPoint != null ? fallbackPoint : stableBodyPoint(target);
                }
            }
        }
    }

    private static Vec3d stableBodyPoint(LivingEntity target) {
        Box box = target.getBoundingBox();
        return new Vec3d(box.getCenter().x, box.minY + box.getLengthY() * 0.7, box.getCenter().z);
    }

    private static Vec3d closestPointOnBox(Vec3d point, Box box) {
        double x = MathHelper.clamp(point.x, box.minX, box.maxX);
        double y = MathHelper.clamp(point.y, box.minY, box.maxY);
        double z = MathHelper.clamp(point.z, box.minZ, box.maxZ);
        return new Vec3d(x, y, z);
    }

    private static float computeCatchUpFactor(float deltaAbs) {
        if (deltaAbs <= 30.0F) {
            return 1.0F;
        } else if (deltaAbs <= 90.0F) {
            float t = (deltaAbs - 30.0F) / 60.0F;
            return 1.0F + t * 1.0F;
        } else if (deltaAbs >= 180.0F) {
            return 3.0F;
        } else {
            float t = (deltaAbs - 90.0F) / 90.0F;
            return 2.0F + t * 1.0F;
        }
    }

    private static float computeRotationSpeed(float deltaAbs, float baseSpeed, float maxSpeed) {
        if (deltaAbs <= 30.0F) {
            return baseSpeed;
        } else if (deltaAbs >= 90.0F) {
            return maxSpeed;
        } else {
            float t = (deltaAbs - 30.0F) / 60.0F;
            return baseSpeed + (maxSpeed - baseSpeed) * t;
        }
    }

    private static float pickSmoothAlpha(float deltaAbs, boolean closeRange) {
        if (closeRange) {
            if (deltaAbs >= 60.0F) {
                return 0.92F;
            } else {
                return deltaAbs >= 20.0F ? 0.8F : 0.7F;
            }
        } else if (deltaAbs >= 60.0F) {
            return 0.85F;
        } else {
            return deltaAbs >= 20.0F ? 0.55F : 0.4F;
        }
    }

    private static void updateEngage() {
        if (engageTicks < 5) {
            engageTicks++;
        }
    }

    private static float getEngageFactor() {
        if (engageTicks <= 0) {
            return 0.78F;
        } else if (engageTicks >= 5) {
            return 1.0F;
        } else {
            float t = engageTicks / 5.0F;
            float smooth = t * t * (3.0F - 2.0F * t);
            return 0.78F + 0.22000003F * smooth;
        }
    }

    private static void updateHumanAttention() {
        if (IMinecraft.mc.player == null) {
            trackAdjJitter = 0.0F;
            trackJitterRerollAtAge = -1;
        } else {
            int age = IMinecraft.mc.player.age;
            if (trackJitterRerollAtAge < 0 || age >= trackJitterRerollAtAge) {
                trackAdjJitter = ThreadLocalRandom.current().nextFloat(-0.02F, 0.02F);
                trackJitterRerollAtAge = age + 4 + ThreadLocalRandom.current().nextInt(6);
            }
        }
    }

    private static void updateSpookyLock(
            LivingEntity target, float attackDist, boolean throughWalls) {
        if (target == null) {
            resetSpookyLock();
        } else {
            int targetId = target.getId();
            int currentAge = IMinecraft.mc.player == null ? 0 : IMinecraft.mc.player.age;
            boolean targetChanged = targetId != lockedTargetId;
            boolean lockExpired = currentAge - lockEvaluatedAge >= 4;
            boolean lockMissing = lockedHitOffset == null;
            boolean playerMoved = false;
            if (IMinecraft.mc.player != null && lockEvaluatedAtPlayerPos != null) {
                double sqMove =
                        posOf(IMinecraft.mc.player).squaredDistanceTo(lockEvaluatedAtPlayerPos);
                playerMoved = sqMove > 0.16000000000000003;
            }

            boolean lockInvalid = false;
            if (!targetChanged && !lockMissing) {
                Vec3d worldPoint = getCurrentLockedWorldPoint(target);
                if (worldPoint == null) {
                    lockInvalid = true;
                } else if (IMinecraft.mc.player != null) {
                    Vec3d eyePos = IMinecraft.mc.player.getCameraPosVec(1.0F);
                    double sqDist = eyePos.squaredDistanceTo(worldPoint);
                    if (sqDist > attackDist * attackDist) {
                        lockInvalid = true;
                    } else if (!throughWalls) {
                        BlockHitResult blockHit =
                                IMinecraft.mc.world.raycast(
                                        new RaycastContext(
                                                eyePos,
                                                worldPoint,
                                                ShapeType.COLLIDER,
                                                FluidHandling.NONE,
                                                IMinecraft.mc.player));
                        if (blockHit != null
                                && blockHit.getType() == Type.BLOCK
                                && eyePos.squaredDistanceTo(blockHit.getPos()) < sqDist - 0.001) {
                            lockInvalid = true;
                        }
                    }
                }
            }

            if (targetChanged
                    || lockExpired
                    || lockMissing
                    || lockInvalid
                    || playerMoved
                    || requestAnchorRepick) {
                boolean anchorSwap = requestAnchorRepick;
                requestAnchorRepick = false;
                Vec3d hitPoint = pickBestHitPoint(target, attackDist, throughWalls);
                if (hitPoint != null) {
                    Box bbox = target.getBoundingBox();
                    lockedHitOffset =
                            new Vec3d(
                                    hitPoint.x - bbox.minX,
                                    hitPoint.y - bbox.minY,
                                    hitPoint.z - bbox.minZ);
                    lockedTargetId = targetId;
                    lockEvaluatedAge = currentAge;
                    lockEvaluatedAtPlayerPos =
                            IMinecraft.mc.player == null ? null : posOf(IMinecraft.mc.player);
                    if (targetChanged || lockInvalid || anchorSwap) {
                        confirmedTicks = 0;
                    }
                } else {
                    resetSpookyLock();
                }
            }
        }
    }

    private static Vec3d getCurrentLockedWorldPoint(LivingEntity target) {
        if (target != null && lockedHitOffset != null && lockedTargetId == target.getId()) {
            Box bbox = target.getBoundingBox();
            return new Vec3d(
                    bbox.minX + lockedHitOffset.x,
                    bbox.minY + lockedHitOffset.y,
                    bbox.minZ + lockedHitOffset.z);
        } else {
            return null;
        }
    }

    private static void resetSpookyLock() {
        lockedHitOffset = null;
        lockedTargetId = -1;
        lockEvaluatedAge = -1;
        lockEvaluatedAtPlayerPos = null;
        confirmedTicks = 0;
    }

    private static void updateSpookyConfirmation(LivingEntity target, float attackDist) {
        if (target != null && IMinecraft.mc.player != null) {
            Vec3d eyePos = IMinecraft.mc.player.getCameraPosVec(1.0F);
            Box currentBbox = target.getBoundingBox();
            Box predictedBbox = getPredictedTargetBoxForAim(target);
            if (!currentBbox.expand(0.1).contains(eyePos)
                    && !predictedBbox.expand(0.1).contains(eyePos)) {
                Vec3d lookVec = IMinecraft.mc.player.getRotationVec(1.0F);
                double reach = attackDist + 0.5;
                Vec3d reachVec = eyePos.add(lookVec.multiply(reach));
                Optional<Vec3d> hitCurrent = currentBbox.raycast(eyePos, reachVec);
                Optional<Vec3d> hitPredicted = predictedBbox.raycast(eyePos, reachVec);
                if (hitCurrent.isEmpty() && hitPredicted.isEmpty()) {
                    confirmedTicks = 0;
                    urgentSearch = true;
                } else {
                    confirmedTicks = Math.min(confirmedTicks + 1, 2);
                    urgentSearch = confirmedTicks < 2;
                }
            } else {
                confirmedTicks = 2;
                urgentSearch = false;
            }
        } else {
            confirmedTicks = 0;
            urgentSearch = false;
        }
    }

    private static Vec3d pickBestHitPoint(
            LivingEntity target, float attackDist, boolean throughWalls) {
        if (target != null && IMinecraft.mc.player != null) {
            Box bbox = target.getBoundingBox();
            Vec3d eyePos = IMinecraft.mc.player.getCameraPosVec(1.0F);
            if (bbox.expand(0.1).contains(eyePos)) {
                return new Vec3d(
                        bbox.getCenter().x,
                        bbox.minY + bbox.getLengthY() * 0.7,
                        bbox.getCenter().z);
            } else {
                double minX = bbox.minX;
                double maxX = bbox.maxX;
                double minY = bbox.minY;
                double maxY = bbox.maxY;
                double minZ = bbox.minZ;
                double maxZ = bbox.maxZ;
                double sizeY = maxY - minY;
                double cx = bbox.getCenter().x;
                double cz = bbox.getCenter().z;
                double inset = 0.05;
                double iMinX = minX + inset;
                double iMaxX = maxX - inset;
                double iMinZ = minZ + inset;
                double iMaxZ = maxZ - inset;
                boolean lowCeiling = isLowCeiling();
                double[] yLevels;
                if (lowCeiling) {
                    yLevels =
                            new double[] {
                                minY + sizeY * 0.1,
                                minY + sizeY * 0.25,
                                minY + sizeY * 0.4,
                                minY + sizeY * 0.5
                            };
                } else if (anchorMode == 0) {
                    yLevels =
                            new double[] {
                                minY + sizeY * 0.75,
                                minY + sizeY * 0.85,
                                minY + sizeY * 0.92,
                                minY + sizeY * 0.97
                            };
                } else {
                    yLevels =
                            new double[] {
                                minY + sizeY * 0.55, minY + sizeY * 0.65, minY + sizeY * 0.75
                            };
                }

                double[][] xzPoints =
                        new double[][] {
                            {cx, cz}, {iMinX, iMinZ}, {iMaxX, iMinZ}, {iMinX, iMaxZ}, {iMaxX, iMaxZ}
                        };
                float maxReach = attackDist;
                Vec3d best = null;
                double bestSqDist = Double.MAX_VALUE;

                for (double y : yLevels) {
                    for (double[] xz : xzPoints) {
                        Vec3d candidate = new Vec3d(xz[0], y, xz[1]);
                        double sqDist = eyePos.squaredDistanceTo(candidate);
                        if (!(sqDist > maxReach * maxReach)) {
                            if (!throughWalls) {
                                BlockHitResult blockHit =
                                        IMinecraft.mc.world.raycast(
                                                new RaycastContext(
                                                        eyePos,
                                                        candidate,
                                                        ShapeType.COLLIDER,
                                                        FluidHandling.NONE,
                                                        IMinecraft.mc.player));
                                if (blockHit != null
                                        && blockHit.getType() == Type.BLOCK
                                        && eyePos.squaredDistanceTo(blockHit.getPos())
                                                < sqDist - 0.001) {
                                    continue;
                                }
                            }

                            if (sqDist < bestSqDist) {
                                bestSqDist = sqDist;
                                best = candidate;
                            }
                        }
                    }
                }

                return best;
            }
        } else {
            return null;
        }
    }

    private static Vec3d getWobbledLockedWorldPoint(LivingEntity target) {
        if (target != null && IMinecraft.mc.player != null) {
            Box currentBbox = target.getBoundingBox();
            Box bbox = getPredictedTargetBoxForAim(target);
            Vec3d eyePos = IMinecraft.mc.player.getCameraPosVec(1.0F);
            double yLevel;
            if (lockedHitOffset != null && lockedTargetId == target.getId()) {
                yLevel = bbox.minY + lockedHitOffset.y;
            } else {
                yLevel = bbox.minY + bbox.getLengthY() * 0.7;
            }

            double cx = MathHelper.clamp(eyePos.x, bbox.minX, bbox.maxX);
            double cz = MathHelper.clamp(eyePos.z, bbox.minZ, bbox.maxZ);
            double centerX = bbox.getCenter().x;
            double centerZ = bbox.getCenter().z;
            double horizDistToBox = Math.hypot(cx - eyePos.x, cz - eyePos.z);
            double bias = MathHelper.clamp(1.0 - horizDistToBox / 1.8, 0.0, 1.0);
            bias *= bias;
            cx += (centerX - cx) * bias;
            cz += (centerZ - cz) * bias;
            boolean pointBlank = currentBbox.expand(-0.02).contains(eyePos);
            if (!pointBlank) {
                Vec3d off = getWobbleOffset(target);
                if (isCloseRangeTracking(target)) {
                    off = off.multiply(0.6);
                }

                cx += off.x;
                yLevel += off.y;
                cz += off.z;
            }

            double m = 0.04;
            cx = MathHelper.clamp(cx, bbox.minX + m, bbox.maxX - m);
            cz = MathHelper.clamp(cz, bbox.minZ + m, bbox.maxZ - m);
            yLevel = MathHelper.clamp(yLevel, bbox.minY + m, bbox.maxY - m);
            return new Vec3d(cx, yLevel, cz);
        } else {
            return null;
        }
    }

    private static Vec3d getWobbleOffset(LivingEntity target) {
        if (target == null) {
            return Vec3d.ZERO;
        } else {
            double t = (System.currentTimeMillis() - wobbleEpochMs) * 0.001;
            Box bbox = target.getBoundingBox();
            double halfX = bbox.getLengthX() * 0.5;
            double halfZ = bbox.getLengthZ() * 0.5;
            double ampX = halfX * 0.18;
            double ampZ = halfZ * 0.18;
            double dx =
                    wobbleSignX * ampX * Math.sin((Math.PI * 2) * wobbleFreqX * t + wobblePhaseX);
            double dy =
                    wobbleSignY * 0.07 * Math.sin((Math.PI * 2) * wobbleFreqY * t + wobblePhaseY);
            double dz =
                    wobbleSignZ * ampZ * Math.sin((Math.PI * 2) * wobbleFreqZ * t + wobblePhaseZ);
            return new Vec3d(dx, dy, dz);
        }
    }

    private static void rerollWobblePattern() {
        wobbleEpochMs = System.currentTimeMillis();
        prevWobbleFreqX = wobbleFreqX;
        prevWobbleFreqY = wobbleFreqY;
        prevWobbleFreqZ = wobbleFreqZ;
        wobbleFreqX = pickFreq(prevWobbleFreqX, 0.35, 0.85);
        wobbleFreqY = pickFreq(prevWobbleFreqY, 0.45, 1.05);
        wobbleFreqZ = pickFreq(prevWobbleFreqZ, 0.3, 0.75);
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        wobblePhaseX = rnd.nextDouble(0.0, Math.PI * 2);
        wobblePhaseY = rnd.nextDouble(0.0, Math.PI * 2);
        wobblePhaseZ = rnd.nextDouble(0.0, Math.PI * 2);
        wobbleSignX = rnd.nextBoolean() ? 1.0 : -1.0;
        wobbleSignY = rnd.nextBoolean() ? 1.0 : -1.0;
        wobbleSignZ = rnd.nextBoolean() ? 1.0 : -1.0;
    }

    private static double pickFreq(double prev, double min, double max) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();

        for (int i = 0; i < 6; i++) {
            double v = rnd.nextDouble(min, max);
            if (Math.abs(v - prev) >= 0.07) {
                return v;
            }
        }

        return rnd.nextDouble(min, max);
    }

    private static boolean isCloseRangeTracking(LivingEntity target) {
        if (target != null && IMinecraft.mc.player != null) {
            Vec3d eyePos = IMinecraft.mc.player.getCameraPosVec(1.0F);
            Box bbox = getPredictedTargetBoxForAim(target);
            double cx = MathHelper.clamp(eyePos.x, bbox.minX, bbox.maxX);
            double cy = MathHelper.clamp(eyePos.y, bbox.minY, bbox.maxY);
            double cz = MathHelper.clamp(eyePos.z, bbox.minZ, bbox.maxZ);
            double sqDist = eyePos.squaredDistanceTo(new Vec3d(cx, cy, cz));
            return sqDist <= 16.0;
        } else {
            return false;
        }
    }

    private static Box getPredictedTargetBoxForAim(LivingEntity target) {
        Box current = target.getBoundingBox();
        if (IMinecraft.mc.player != null
                && prevTargetPos != null
                && prevTargetPosId == target.getId()) {
            double dx = target.getX() - prevTargetPos.x;
            double dy = target.getY() - prevTargetPos.y;
            double dz = target.getZ() - prevTargetPos.z;
            double horizSpeed = Math.hypot(dx, dz);
            if (horizSpeed < 0.1) {
                return current;
            } else {
                double leadTicks = horizSpeed > 0.3 ? 1.5 : 1.0;
                double scale = Math.min(leadTicks, 1.0 / horizSpeed);
                double useDy = Math.abs(dy) > 0.08 ? dy * scale : 0.0;
                return current.offset(dx * scale, useDy, dz * scale);
            }
        } else {
            return current;
        }
    }

    private static boolean isLowCeiling() {
        return Spooky2CritSystem.isLowCeiling();
    }

    private static boolean readThroughWalls() {
        try {
            AttackAura aura = Diadlo.get.manager.get(AttackAura.class);
            return aura != null && !aura.attackThroughWalls.get();
        } catch (Throwable var1) {
            return false;
        }
    }

    private static Vec3d posOf(Entity e) {
        return new Vec3d(e.getX(), e.getY(), e.getZ());
    }
}
