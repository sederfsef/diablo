package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

import diadlo.module.impl.combat.auraComponent.Attack;
import diadlo.module.impl.combat.auraComponent.RayTraceUtil;
import diadlo.module.impl.combat.auraComponent.UBoxPoints;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;
import diadlo.utils.other.Mathf;
import diadlo.utils.player.MoveUtil;

import java.security.SecureRandom;
import java.util.concurrent.ThreadLocalRandom;

@Environment(EnvType.CLIENT)
public class UHolyWorldRotation {
    private static final long SMOOTHBACK_DURATION_MS = 120L;
    private static long smoothbackStartMs = -1L;
    private static float releaseFromYaw = 0.0F;
    private static float releaseFromPitch = 0.0F;
    private static boolean hasReleaseFrom = false;
    private static final float MAX_YAW = 360.0F;
    private static final float MAX_PITCH = 90.0F;
    private static final float PHYSIOLOGICAL_TREMOR_FREQ = 10.0F;
    private static final ThreadLocalRandom fastRand = ThreadLocalRandom.current();
    private static final SecureRandom cryptoRand = new SecureRandom();
    private static UHolyWorldRotation.EmotionalState currentEmotion =
            UHolyWorldRotation.EmotionalState.CALM;
    private static long emotionShiftTime = 0L;
    private static long nextEmotionCheck = 0L;
    private static float emotionBlend = 0.0F;
    private static UHolyWorldRotation.MotorProfile currentProfile =
            new UHolyWorldRotation.MotorProfile();
    private static UHolyWorldRotation.MotorProfile targetProfile =
            new UHolyWorldRotation.MotorProfile();
    private static long profileShiftTime = 0L;
    private static long nextProfileShift = 0L;
    private static long reactionEnd = 0L;
    private static long accelStart = 0L;
    private static int lastTargetId = -1;
    private static Vec2f lastTargetRot = Vec2f.ZERO;
    private static long rayTraceLostTime = -1L;
    private static boolean inOvershoot = false;
    private static long overshootEnd = 0L;
    private static Vec2f overshootDelta = Vec2f.ZERO;
    private static Vec2f overshootVel = Vec2f.ZERO;
    private static long nextOvershootChance = 0L;
    private static boolean inPreHit = false;
    private static long preHitEnd = 0L;
    private static float preHitStr = 1.0F;
    private static boolean inFlickBurst = false;
    private static long flickBurstEnd = 0L;
    private static float flickBurstStr = 0.0F;
    private static boolean inMicro = false;
    private static long microEnd = 0L;
    private static Vec2f microDelta = Vec2f.ZERO;
    private static int microCount = 0;
    private static long nextMicro = 0L;
    private static boolean inHesitation = false;
    private static long hesEnd = 0L;
    private static Vec2f hesDelta = Vec2f.ZERO;
    private static boolean inWobble = false;
    private static long wobbleEnd = 0L;
    private static Vec2f wobbleDelta = Vec2f.ZERO;
    private static Vec2f wobbleVel = Vec2f.ZERO;
    private static boolean inMouseLift = false;
    private static long mouseLiftEnd = 0L;
    private static Vec2f mouseLiftDelta = Vec2f.ZERO;
    private static boolean inCorrection = false;
    private static long correctionEnd = 0L;
    private static Vec2f correctionDelta = Vec2f.ZERO;
    private static boolean inDoubleCheck = false;
    private static long doubleCheckEnd = 0L;
    private static Vec2f doubleCheckDelta = Vec2f.ZERO;
    private static Vec2f mouseVel = Vec2f.ZERO;
    private static Vec2f mouseAccel = Vec2f.ZERO;
    private static float mouseMass = 1.0F;
    private static float mouseSpring = 0.0F;
    private static float mouseDamping = 0.0F;
    private static float stictionThreshold = 0.0F;
    private static float tremorPhase = 0.0F;
    private static Vec2f tremorOffset = Vec2f.ZERO;
    private static Vec2f tremorVelocity = Vec2f.ZERO;
    private static Vec3d perceivedTargetPos = Vec3d.ZERO;
    private static Vec2f perceivedTargetRot = Vec2f.ZERO;
    private static long cognitiveLag = 0L;
    private static float fatigue = 0.0F;
    private static long lastFatigueTick = 0L;
    private static float stress = 0.0F;
    private static long lastStressUpdate = 0L;
    private static float arousal = 0.5F;
    private static Vec2f noisePos = Vec2f.ZERO;
    private static Vec2f noiseVel = Vec2f.ZERO;
    private static float noiseAccum = 0.0F;
    private static Vec2f brownianNoise = Vec2f.ZERO;
    private static final float[] yawHist = new float[8];
    private static final float[] pitchHist = new float[8];
    private static int histIdx = 0;
    private static float lastYawSpd = 0.0F;
    private static float lastPitchSpd = 0.0F;
    private static float deadZoneYaw = 0.0F;
    private static float deadZonePitch = 0.0F;
    private static float deadZonePhase = 0.0F;
    private static long nextAttentionBlink = 0L;
    private static boolean inAttentionBlink = false;
    private static final int[] PERM = new int[512];

    public static void rotation(LivingEntity target, float attackDist, float rotateDist) {
        if (target != null && IMinecraft.mc.player != null) {
            long now = System.currentTimeMillis();
            long tick = IMinecraft.mc.player.age;
            if (now > nextEmotionCheck) {
                nextEmotionCheck = now + 8000L + cryptoRand.nextInt(12000);
                regenEmotion();
            }

            blendProfile(now);
            updateEmotion(now);
            updateCognitivePerception(target, now);
            updateFatigue(tick);
            updateStress(now, target);
            updateArousal();
            updateAttentionBlink(now);
            updateOvershoot(now);
            updatePreHit(now);
            updateMicro(now);
            updateHesitation(now);
            updateWobble(now);
            updateMouseLift(now);
            updateFlickBurst(now);
            updateCorrections(now);
            updateDoubleCheck(now);
            updatePhysiologicalTremor(now);
            updateBrownianNoise(now);
            updateDeadZone(now);
            if (target.getId() != lastTargetId) {
                onTargetChange(target, now);
            }

            if (now < reactionEnd) {
                doReactionPhase(target, attackDist, rotateDist, now);
            } else {
                Vec3d point = UBoxPoints.getOrganicPoint(target);
                Vec2f base = UBoxPoints.getVanillaRotate(point);
                Vec3d vel = UBoxPoints.getWanderWorldVel();
                double eSpeed = vel.length();
                float predErr = (1.0F - currentProfile.predict) * 0.5F + stress * 0.1F;
                float predMult = 0.8F + (float) (gaussian(fastRand) * predErr * 0.15);
                predMult = MathHelper.clamp(predMult, 0.3F, 1.4F);
                base =
                        new Vec2f(
                                base.x
                                        + (float)
                                                (vel.x
                                                        * predMult
                                                        * (0.85 + gaussian(fastRand) * 0.1)),
                                base.y
                                        + (float)
                                                (vel.y
                                                        * predMult
                                                        * (0.65 + gaussian(fastRand) * 0.08)));
                Vec2f breath = getBreath(now, eSpeed);
                Vec2f strafe = getStrafe(target);
                Vec2f hurt = getHurt();
                Vec2f panic = getPanic(target);
                Vec2f tremor = getTremor();
                Vec2f brownian = getBrownian();
                Vec2f raw =
                        new Vec2f(
                                base.x
                                        + (inOvershoot ? overshootDelta.x : overshootVel.x)
                                        + tremor.x
                                        + brownian.x
                                        + noisePos.x
                                        + breath.x
                                        + strafe.x
                                        + hurt.x
                                        + panic.x
                                        + (inMicro ? microDelta.x : 0.0F)
                                        + (inHesitation ? hesDelta.x : 0.0F)
                                        + (inWobble ? wobbleDelta.x : 0.0F)
                                        + (inMouseLift ? mouseLiftDelta.x : 0.0F)
                                        + (inCorrection ? correctionDelta.x : 0.0F)
                                        + (inDoubleCheck ? doubleCheckDelta.x : 0.0F),
                                base.y
                                        + (inOvershoot ? overshootDelta.y : overshootVel.y)
                                        + tremor.y
                                        + brownian.y
                                        + noisePos.y
                                        + breath.y
                                        + strafe.y
                                        + hurt.y
                                        + panic.y
                                        + (inMicro ? microDelta.y : 0.0F)
                                        + (inHesitation ? hesDelta.y : 0.0F)
                                        + (inWobble ? wobbleDelta.y : 0.0F)
                                        + (inMouseLift ? mouseLiftDelta.y : 0.0F)
                                        + (inCorrection ? correctionDelta.y : 0.0F)
                                        + (inDoubleCheck ? doubleCheckDelta.y : 0.0F));
                raw = new Vec2f(raw.x, MathHelper.clamp(raw.y, -90.0F, 90.0F));
                float yawD = MathHelper.wrapDegrees(raw.x - IMinecraft.mc.player.getYaw());
                float pitchD = MathHelper.wrapDegrees(raw.y - IMinecraft.mc.player.getPitch());
                float angDist = (float) Math.sqrt(yawD * yawD + pitchD * pitchD);
                float fDist = attackDist + rotateDist + 0.1F;
                boolean ray =
                        RayTraceUtil.rayTraceSingleEntity(
                                IMinecraft.mc.player.getYaw(),
                                IMinecraft.mc.player.getPitch(),
                                attackDist + fDist,
                                target);
                if (ray) {
                    smoothbackStartMs = -1L;
                    hasReleaseFrom = false;
                    Rotation rot =
                            new Rotation(
                                    IMinecraft.mc.player.getYaw(), IMinecraft.mc.player.getPitch());
                    URotations.update(rot, 0.0F, 0.0F, 25.0F, 25.0F, 0, 15, false);
                    lastTargetRot = raw;
                } else {
                    float speed =
                            calcNeuroSpeed(
                                    yawD,
                                    pitchD,
                                    angDist,
                                    ray,
                                    now,
                                    eSpeed,
                                    target,
                                    attackDist,
                                    fDist);
                    float yawSpd = speed * (0.9F + currentProfile.aggro * 0.4F + stress * 0.15F);
                    float pitchSpd =
                            speed * (0.7F + currentProfile.smooth * 0.25F + fatigue * 0.1F);
                    yawSpd *= 1.0F - fatigue * 0.25F;
                    pitchSpd *= 1.0F - fatigue * 0.3F;
                    if (inPreHit) {
                        yawSpd *= preHitStr * (0.9F + fastRand.nextFloat() * 0.2F);
                        pitchSpd *= preHitStr * 0.85F * (0.9F + fastRand.nextFloat() * 0.2F);
                    }

                    if (inFlickBurst) {
                        yawSpd *= 1.4F + flickBurstStr * 0.9F;
                        pitchSpd *= 1.2F + flickBurstStr * 0.6F;
                    }

                    if (inWobble) {
                        yawSpd *= 0.7F + fastRand.nextFloat() * 0.1F;
                        pitchSpd *= 0.75F + fastRand.nextFloat() * 0.1F;
                    }

                    if (inMouseLift) {
                        yawSpd *= 0.15F + fastRand.nextFloat() * 0.1F;
                        pitchSpd *= 0.15F + fastRand.nextFloat() * 0.1F;
                    }

                    if (inCorrection) {
                        yawSpd *= 1.15F + fastRand.nextFloat() * 0.1F;
                        pitchSpd *= 1.1F + fastRand.nextFloat() * 0.1F;
                    }

                    if (inDoubleCheck) {
                        yawSpd *= 1.3F;
                        pitchSpd *= 1.2F;
                    }

                    if (inAttentionBlink) {
                        yawSpd *= 0.4F;
                        pitchSpd *= 0.4F;
                    }

                    if (Math.abs(yawD) < deadZoneYaw && Math.abs(pitchD) < deadZonePitch && ray) {
                        float dzFactor = 0.3F + fastRand.nextFloat() * 0.3F;
                        yawSpd *= dzFactor;
                        pitchSpd *= dzFactor;
                    }

                    yawSpd = MathHelper.clamp(yawSpd, 0.05F, 360.0F);
                    pitchSpd = MathHelper.clamp(pitchSpd, 0.05F, 90.0F);
                    yawSpd = neuroMotorCurve(yawSpd, yawD);
                    pitchSpd = neuroMotorCurve(pitchSpd, pitchD);
                    yawSpd =
                            adaptiveHistorySmooth(
                                    yawSpd, yawHist, 0.15F + currentProfile.smooth * 0.15F);
                    pitchSpd =
                            adaptiveHistorySmooth(
                                    pitchSpd, pitchHist, 0.18F + currentProfile.smooth * 0.12F);
                    Vec2f physics = applyMouseBiophysics(yawD, pitchD, yawSpd, pitchSpd);
                    yawSpd = physics.x;
                    pitchSpd = physics.y;
                    lastYawSpd = yawSpd;
                    lastPitchSpd = pitchSpd;
                    float yawMove = Math.min(Math.abs(yawD), yawSpd);
                    float pitchMove = Math.min(Math.abs(pitchD), pitchSpd);
                    float yDir = Math.signum(yawD);
                    float pDir = Math.signum(pitchD);
                    if (fastRand.nextFloat() < 0.08F + fatigue * 0.06F + stress * 0.04F) {
                        float err = 0.015F + fatigue * 0.04F + stress * 0.02F;
                        yDir *= 1.0F + (fastRand.nextFloat() - 0.5F) * err * 2.0F;
                        pDir *= 1.0F + (fastRand.nextFloat() - 0.5F) * err * 2.0F;
                    }

                    if (fastRand.nextFloat() < 0.003F && !inHesitation && angDist < 5.0F) {
                        yawMove *= 0.2F;
                        pitchMove *= 0.2F;
                    }

                    float fYaw = IMinecraft.mc.player.getYaw() + yawMove * yDir;
                    float fPitch =
                            MathHelper.clamp(
                                    IMinecraft.mc.player.getPitch() + pitchMove * pDir,
                                    -90.0F,
                                    90.0F);
                    Vec2f snap = humanGCDv2(fYaw, fPitch, yawSpd, pitchSpd, angDist);
                    fYaw = snap.x;
                    fPitch = MathHelper.clamp(snap.y, -90.0F, 90.0F);
                    Rotation rot = new Rotation(fYaw, fPitch);
                    float yRet = 18.0F + fastRand.nextFloat() * 14.0F;
                    float pRet = yRet * (0.7F + fastRand.nextFloat() * 0.3F);
                    if (IMinecraft.mc.player.isGliding()) {
                        URotations.update(rot, 360.0F, 360.0F, 0, 1);
                    } else {
                        URotations.update(rot, yawSpd, pitchSpd, yRet, pRet, 0, 15, true);
                    }

                    yawHist[histIdx] = yawSpd;
                    pitchHist[histIdx] = pitchSpd;
                    histIdx = (histIdx + 1) % yawHist.length;
                    lastTargetRot = raw;
                }
            }
        }
    }

    private static float calcNeuroSpeed(
            float yawD,
            float pitchD,
            float angDist,
            boolean ray,
            long now,
            double eSpeed,
            LivingEntity target,
            float aDist,
            float fDist) {
        float base;
        if (ray) {
            if (IMinecraft.mc.player.distanceTo(target) > 0.5F) {
                boolean small =
                        RayTraceUtil.rayTraceSmallHitBox(
                                IMinecraft.mc.player.getYaw(),
                                IMinecraft.mc.player.getPitch(),
                                fDist,
                                target);
                if (!small) {
                    float prox = MathHelper.clamp(1.0F - angDist / 35.0F, 0.0F, 1.0F);
                    float ease = prox * prox * (3.0F - 2.0F * prox);
                    ease = ease * 0.7F + (float) Math.sin(ease * Math.PI) * 0.3F;
                    base = Mathf.randomValue(18.0F, 30.0F) + ease * Mathf.randomValue(8.0F, 22.0F);
                    base *= 1.0F + currentProfile.aggro * 0.25F + stress * 0.1F;
                } else if (swingCd() < 0.25F && MoveUtil.isMoving()) {
                    base = Mathf.randomValue(0.4F, 3.2F);
                } else {
                    base = Mathf.randomValue(6.0F, 14.0F);
                }
            } else {
                base = Mathf.randomValue(12.0F, 20.0F);
            }
        } else {
            if (rayTraceLostTime < 0L) {
                rayTraceLostTime = now;
            }

            long since = now - rayTraceLostTime;
            float accel = 160.0F + currentProfile.smooth * 120.0F;
            if ((float) since < accel) {
                float t = (float) since / accel;
                t = t * t * (3.0F - 2.0F * t);
                t = t * 1.1F - 0.05F;
                t = MathHelper.clamp(t, 0.0F, 1.0F);
                base = Mathf.randomValue(35.0F, 50.0F) * t;
            } else {
                base = lastYawSpd + (float) gaussian(fastRand) * 4.0F;
                base = MathHelper.clamp(base, 24.0F, 55.0F);
            }
        }

        long onTarget = now - accelStart;
        float momT = MathHelper.clamp((float) onTarget / 450.0F, 0.0F, 1.0F);
        float momentum = 1.0F + (float) (Math.log1p(momT * 2.0) / Math.log(3.0)) * 0.6F;
        float distCurve;
        if (angDist > 25.0F) {
            distCurve = 1.0F + (1.0F - (float) Math.exp(-(angDist - 25.0F) / 30.0F)) * 0.5F;
        } else if (angDist > 8.0F) {
            float t = 1.0F - (angDist - 8.0F) / 17.0F;
            distCurve = 0.5F + 0.5F * (t * t * (3.0F - 2.0F * t));
        } else {
            float t = 1.0F - angDist / 8.0F;
            distCurve = 0.35F + 0.3F * t * t;
        }

        base *= momentum * distCurve;
        if (eSpeed > 0.008) {
            float boost = MathHelper.clamp((float) (eSpeed * 2.5), 0.0F, 0.25F);
            base *= 1.0F + boost * (1.0F + currentProfile.aggro * 0.5F);
        }

        if (eSpeed > 0.3) {
            base *= 0.88F + (1.0F - currentProfile.predict) * 0.1F;
        }

        switch (currentEmotion) {
            case ALERT:
                base *= 1.05F;
                break;
            case PANIC:
                base *= 1.15F + fastRand.nextFloat() * 0.2F;
                break;
            case FATIGUED:
                base *= 0.75F + fastRand.nextFloat() * 0.15F;
                break;
            case BORED:
                base *= 0.85F;
        }

        base *= 1.0F + stress * 0.15F + arousal * 0.1F;
        if (inAttentionBlink) {
            base *= 0.3F;
        }

        return MathHelper.clamp(base, 0.05F, 360.0F);
    }

    private static Vec2f applyMouseBiophysics(
            float yawD, float pitchD, float yawSpd, float pitchSpd) {
        float targetYawVel = Math.signum(yawD) * yawSpd;
        float targetPitchVel = Math.signum(pitchD) * pitchSpd;
        float yawStiction = Math.abs(targetYawVel) < stictionThreshold ? 0.3F : 1.0F;
        float pitchStiction = Math.abs(targetPitchVel) < stictionThreshold ? 0.3F : 1.0F;
        float inertia = 0.15F + currentProfile.inertia * 0.35F;
        mouseVel =
                new Vec2f(
                        mouseVel.x + (targetYawVel * yawStiction - mouseVel.x) * inertia,
                        mouseVel.y + (targetPitchVel * pitchStiction - mouseVel.y) * inertia);
        float damping = 0.88F + currentProfile.smooth * 0.08F;
        mouseVel = new Vec2f(mouseVel.x * damping, mouseVel.y * damping);
        mouseAccel =
                new Vec2f(
                        mouseAccel.x + (mouseVel.x - mouseAccel.x) * 0.1F,
                        mouseAccel.y + (mouseVel.y - mouseAccel.y) * 0.1F);
        float finalYaw = Math.abs(mouseVel.x + mouseAccel.x * 0.4F);
        float finalPitch = Math.abs(mouseVel.y + mouseAccel.y * 0.4F);
        return new Vec2f(finalYaw, finalPitch);
    }

    private static void updateMousePhysicsParams() {
        mouseMass = 0.8F + fastRand.nextFloat() * 0.4F;
        mouseSpring = 0.5F + fastRand.nextFloat() * 0.3F;
        mouseDamping = 0.82F + fastRand.nextFloat() * 0.1F;
        stictionThreshold = 0.5F + fastRand.nextFloat() * 1.5F;
    }

    private static void updatePhysiologicalTremor(long now) {
        float dt = 0.05F;
        tremorPhase = tremorPhase + dt * 10.0F * (0.8F + fastRand.nextFloat() * 0.4F);
        float baseAmp = 0.008F;
        float stressAmp = stress * 0.04F;
        float fatigueAmp = fatigue * 0.02F;
        float panicAmp = currentEmotion == UHolyWorldRotation.EmotionalState.PANIC ? 0.03F : 0.0F;
        float amp = baseAmp + stressAmp + fatigueAmp + panicAmp;
        float t = tremorPhase;
        float tx =
                (float)
                        (Math.sin(t * 1.0) * 0.5
                                + Math.sin(t * 2.3) * 0.3
                                + Math.sin(t * 4.7) * 0.2);
        float ty =
                (float)
                        (Math.cos(t * 1.1) * 0.5
                                + Math.cos(t * 2.7) * 0.3
                                + Math.cos(t * 5.1) * 0.2);
        tremorVelocity =
                new Vec2f(
                        (tremorVelocity.x + (tx * amp - tremorOffset.x) * 0.15F) * 0.7F,
                        (tremorVelocity.y + (ty * amp - tremorOffset.y) * 0.15F) * 0.7F);
        tremorOffset =
                new Vec2f(tremorOffset.x + tremorVelocity.x, tremorOffset.y + tremorVelocity.y);
    }

    private static Vec2f getTremor() {
        return tremorOffset;
    }

    private static void updateBrownianNoise(long now) {
        float brScale = 0.002F + fatigue * 0.003F;
        brownianNoise =
                new Vec2f(
                        brownianNoise.x + (float) gaussian(fastRand) * brScale,
                        brownianNoise.y + (float) gaussian(fastRand) * brScale * 0.7F);
        brownianNoise = new Vec2f(brownianNoise.x * 0.98F, brownianNoise.y * 0.98F);
    }

    private static Vec2f getBrownian() {
        return brownianNoise;
    }

    private static void updateCognitivePerception(LivingEntity target, long now) {
        long targetLag = (long) (150.0F + currentProfile.reaction * 100.0F + fastRand.nextInt(80));
        cognitiveLag = targetLag;
        Vec3d currentPos = target.getEntityPos();
        if (perceivedTargetPos.equals(Vec3d.ZERO)) {
            perceivedTargetPos = currentPos;
        } else {
            float lerp = 0.3F + currentProfile.predict * 0.4F;
            perceivedTargetPos =
                    new Vec3d(
                            lerp(perceivedTargetPos.x, currentPos.x, (double) lerp),
                            lerp(perceivedTargetPos.y, currentPos.y, (double) lerp),
                            lerp(perceivedTargetPos.z, currentPos.z, (double) lerp));
        }
    }

    private static void updateDeadZone(long now) {
        deadZonePhase += 0.03F;
        float baseYaw = 0.15F + currentProfile.confidence * 0.4F;
        float basePitch = 0.1F + currentProfile.confidence * 0.3F;
        deadZoneYaw =
                baseYaw
                        + (float) Math.sin(deadZonePhase) * 0.08F
                        + (float) Math.sin(deadZonePhase * 1.7) * 0.04F;
        deadZonePitch =
                basePitch
                        + (float) Math.cos(deadZonePhase * 1.3) * 0.06F
                        + (float) Math.cos(deadZonePhase * 2.1) * 0.03F;
    }

    private static void updateAttentionBlink(long now) {
        if (inAttentionBlink) {
            if (now > nextAttentionBlink) {
                inAttentionBlink = false;
                nextAttentionBlink = now + 2000L + fastRand.nextInt(6000);
            }
        } else if (now > nextAttentionBlink && fastRand.nextFloat() < 0.02F + fatigue * 0.03F) {
            inAttentionBlink = true;
            nextAttentionBlink = now + 40L + fastRand.nextInt(120);
        }
    }

    private static void regenEmotion() {
        float r = cryptoRand.nextFloat();
        UHolyWorldRotation.EmotionalState prev = currentEmotion;
        if (r < 0.4F) {
            currentEmotion = UHolyWorldRotation.EmotionalState.CALM;
        } else if (r < 0.65F) {
            currentEmotion = UHolyWorldRotation.EmotionalState.ALERT;
        } else if (r < 0.8F) {
            currentEmotion = UHolyWorldRotation.EmotionalState.BORED;
        } else if (r < 0.92F) {
            currentEmotion = UHolyWorldRotation.EmotionalState.FATIGUED;
        } else {
            currentEmotion = UHolyWorldRotation.EmotionalState.PANIC;
        }

        if (prev != currentEmotion) {
            emotionBlend = 0.0F;
            emotionShiftTime = System.currentTimeMillis();
        }
    }

    private static void updateEmotion(long now) {
        if (emotionBlend < 1.0F) {
            long dt = now - emotionShiftTime;
            emotionBlend = MathHelper.clamp((float) dt / 2000.0F, 0.0F, 1.0F);
            emotionBlend = emotionBlend * emotionBlend * (3.0F - 2.0F * emotionBlend);
        }
    }

    private static void regenProfile() {
        targetProfile.aggro = 0.3F + cryptoRand.nextFloat() * 0.5F;
        targetProfile.smooth = 0.2F + cryptoRand.nextFloat() * 0.5F;
        targetProfile.tremor = 0.1F + cryptoRand.nextFloat() * 0.4F;
        targetProfile.overshoot = 0.15F + cryptoRand.nextFloat() * 0.4F;
        targetProfile.predict = 0.35F + cryptoRand.nextFloat() * 0.45F;
        targetProfile.wobble = 0.1F + cryptoRand.nextFloat() * 0.4F;
        targetProfile.micro = 0.2F + cryptoRand.nextFloat() * 0.5F;
        targetProfile.inertia = 0.3F + cryptoRand.nextFloat() * 0.5F;
        targetProfile.reaction = 0.6F + cryptoRand.nextFloat() * 0.9F;
        targetProfile.confidence = 0.4F + cryptoRand.nextFloat() * 0.5F;
        targetProfile.curiosity = 0.2F + cryptoRand.nextFloat() * 0.6F;
        nextProfileShift = System.currentTimeMillis() + 15000L + cryptoRand.nextInt(45000);
        profileShiftTime = System.currentTimeMillis();
        emotionBlend = 0.0F;
    }

    private static void blendProfile(long now) {
        if (now > nextProfileShift) {
            currentProfile = targetProfile;
            regenProfile();
        }

        float t = MathHelper.clamp((float) (now - profileShiftTime) / 3000.0F, 0.0F, 1.0F);
        t = t * t * (3.0F - 2.0F * t);
        currentProfile.aggro = lerp(currentProfile.aggro, targetProfile.aggro, t);
        currentProfile.smooth = lerp(currentProfile.smooth, targetProfile.smooth, t);
        currentProfile.tremor = lerp(currentProfile.tremor, targetProfile.tremor, t);
        currentProfile.overshoot = lerp(currentProfile.overshoot, targetProfile.overshoot, t);
        currentProfile.predict = lerp(currentProfile.predict, targetProfile.predict, t);
        currentProfile.wobble = lerp(currentProfile.wobble, targetProfile.wobble, t);
        currentProfile.micro = lerp(currentProfile.micro, targetProfile.micro, t);
        currentProfile.inertia = lerp(currentProfile.inertia, targetProfile.inertia, t);
        currentProfile.reaction = lerp(currentProfile.reaction, targetProfile.reaction, t);
        currentProfile.confidence = lerp(currentProfile.confidence, targetProfile.confidence, t);
        currentProfile.curiosity = lerp(currentProfile.curiosity, targetProfile.curiosity, t);
    }

    private static void updateOvershoot(long now) {
        if (inOvershoot) {
            if (now > overshootEnd) {
                inOvershoot = false;
                nextOvershootChance = now + 500L + fastRand.nextInt(2000);
                overshootVel = new Vec2f(overshootDelta.x * 0.15F, overshootDelta.y * 0.15F);
            }
        } else {
            overshootVel = overshootVel.multiply(0.8F + currentProfile.smooth * 0.12F);
            if (overshootVel.length() < 0.01F) {
                overshootVel = Vec2f.ZERO;
            }

            if (now > nextOvershootChance
                    && fastRand.nextFloat() < 0.06F + currentProfile.overshoot * 0.1F) {
                inOvershoot = true;
                overshootEnd = now + 40L + fastRand.nextInt(120);
                float dx = fastRand.nextBoolean() ? 1.0F : -1.0F;
                float dy = fastRand.nextBoolean() ? 1.0F : -1.0F;
                float amp = 0.8F + currentProfile.overshoot * 2.5F;
                float distFactor = MathHelper.clamp(lastTargetRot.length() / 20.0F, 0.5F, 2.0F);
                overshootDelta =
                        new Vec2f(
                                dx * (0.5F + fastRand.nextFloat() * amp) * distFactor,
                                dy * (0.4F + fastRand.nextFloat() * amp * 0.7F) * distFactor);
            }
        }
    }

    private static void updatePreHit(long now) {
        if (inPreHit) {
            if (now > preHitEnd) {
                inPreHit = false;
            }
        } else {
            long total = Attack.getMsCooldown();
            long elapsed = (long) Attack.msCooldownReach();
            long rem = total - elapsed;
            if (rem > 15L
                    && rem < 130L
                    && Attack.msCooldownPC01() > 0.4F
                    && fastRand.nextFloat() < 0.2F + currentProfile.aggro * 0.25F + stress * 0.1F) {
                inPreHit = true;
                preHitEnd = now + 15L + fastRand.nextInt(50);
                preHitStr = 1.2F + fastRand.nextFloat() * 0.8F * currentProfile.aggro;
            }
        }
    }

    private static void updateMicro(long now) {
        if (inMicro) {
            if (now > microEnd) {
                inMicro = false;
                if (microCount < 2 && fastRand.nextFloat() < 0.25F) {
                    startMicro(now);
                }
            }
        } else if (now > nextMicro
                && fastRand.nextFloat() < 0.025F + currentProfile.micro * 0.012F
                && microCount < 3) {
            startMicro(now);
        }
    }

    private static void startMicro(long now) {
        inMicro = true;
        microEnd = now + 10L + fastRand.nextInt(30);
        float dx = fastRand.nextBoolean() ? 1.0F : -1.0F;
        float dy = fastRand.nextBoolean() ? 1.0F : -1.0F;
        float amp = 0.1F + currentProfile.tremor * 0.4F;
        microDelta =
                new Vec2f(
                        dx * (0.08F + fastRand.nextFloat() * amp * 1.2F),
                        dy * (0.06F + fastRand.nextFloat() * amp * 0.6F));
        nextMicro = now + 300L + fastRand.nextInt(900);
        microCount++;
    }

    private static void updateHesitation(long now) {
        if (inHesitation) {
            if (now > hesEnd) {
                inHesitation = false;
            } else {
                float t = (float) now / 50.0F;
                float i = 0.12F + currentProfile.tremor * 0.35F;
                hesDelta =
                        new Vec2f(
                                (float)
                                        (Math.sin(t * 2.7)
                                                * Math.cos(t * 1.9)
                                                * Math.sin(t * 0.7)
                                                * i),
                                (float)
                                        (Math.cos(t * 3.5)
                                                * Math.sin(t * 2.1)
                                                * Math.cos(t * 1.3)
                                                * i
                                                * 0.5));
            }
        } else {
            long total = Attack.getMsCooldown();
            long elapsed = (long) Attack.msCooldownReach();
            long rem = total - elapsed;
            if (rem > 20L
                    && rem < 90L
                    && Attack.msCooldownPC01() > 0.48F
                    && fastRand.nextFloat() < 0.08F + currentProfile.tremor * 0.1F) {
                inHesitation = true;
                hesEnd = now + 10L + fastRand.nextInt(25);
            }
        }
    }

    private static void updateWobble(long now) {
        if (inWobble) {
            if (now > wobbleEnd) {
                inWobble = false;
                wobbleDelta = Vec2f.ZERO;
                wobbleVel = Vec2f.ZERO;
                return;
            }

            float t = (float) now / 70.0F;
            float amp = 0.25F + currentProfile.wobble * 0.6F;
            float tx =
                    (float)
                            (Math.sin(t * 2.3) * Math.cos(t * 1.1) * amp
                                    + Math.sin(t * 5.7) * amp * 0.3);
            float ty =
                    (float)
                            (Math.cos(t * 2.9) * Math.sin(t * 1.5) * amp * 0.5
                                    + Math.cos(t * 6.1) * amp * 0.2);
            wobbleVel =
                    new Vec2f(
                            (wobbleVel.x + (tx - wobbleDelta.x) * 0.05F) * 0.7F,
                            (wobbleVel.y + (ty - wobbleDelta.y) * 0.05F) * 0.7F);
            wobbleDelta = new Vec2f(wobbleDelta.x + wobbleVel.x, wobbleDelta.y + wobbleVel.y);
        }
    }

    private static void updateMouseLift(long now) {
        if (inMouseLift) {
            if (now > mouseLiftEnd) {
                inMouseLift = false;
            }
        } else if (fastRand.nextFloat() < 5.0E-4F) {
            inMouseLift = true;
            mouseLiftEnd = now + 12L + fastRand.nextInt(40);
            mouseLiftDelta =
                    new Vec2f(
                            (fastRand.nextFloat() - 0.5F) * 2.5F,
                            (fastRand.nextFloat() - 0.5F) * 1.8F);
        }
    }

    private static void updateCorrections(long now) {
        if (inCorrection) {
            if (now > correctionEnd) {
                inCorrection = false;
                correctionDelta = Vec2f.ZERO;
            }
        } else if (fastRand.nextFloat() < 0.008F + currentProfile.micro * 0.012F) {
            inCorrection = true;
            correctionEnd = now + 25L + fastRand.nextInt(50);
            float dx = fastRand.nextBoolean() ? 1.0F : -1.0F;
            float dy = fastRand.nextBoolean() ? 1.0F : -1.0F;
            float amp = 0.3F + currentProfile.micro * 0.8F;
            correctionDelta =
                    new Vec2f(
                            dx * (0.2F + fastRand.nextFloat() * amp),
                            dy * (0.15F + fastRand.nextFloat() * amp * 0.7F));
        }
    }

    private static void updateDoubleCheck(long now) {
        if (inDoubleCheck) {
            if (now > doubleCheckEnd) {
                inDoubleCheck = false;
                doubleCheckDelta = Vec2f.ZERO;
            }
        } else if (fastRand.nextFloat() < 0.003F + currentProfile.curiosity * 0.005F) {
            inDoubleCheck = true;
            doubleCheckEnd = now + 60L + fastRand.nextInt(100);
            float angle = fastRand.nextFloat() * (float) (Math.PI * 2);
            float dist = 0.3F + fastRand.nextFloat() * 0.8F;
            doubleCheckDelta =
                    new Vec2f(
                            (float) Math.cos(angle) * dist, (float) Math.sin(angle) * dist * 0.6F);
        }
    }

    private static void updateFlickBurst(long now) {
        if (inFlickBurst && now > flickBurstEnd) {
            inFlickBurst = false;
        }
    }

    private static void startFlickBurst(long now) {
        inFlickBurst = true;
        flickBurstEnd = now + 40L + fastRand.nextInt(70);
        flickBurstStr = 0.6F + fastRand.nextFloat() * 0.9F;
    }

    private static void onTargetChange(LivingEntity target, long now) {
        lastTargetId = target.getId();
        float reactionBase = currentProfile.reaction;
        if (currentEmotion == UHolyWorldRotation.EmotionalState.PANIC) {
            reactionBase *= 0.7F;
        }

        if (currentEmotion == UHolyWorldRotation.EmotionalState.FATIGUED) {
            reactionBase *= 1.4F;
        }

        if (currentEmotion == UHolyWorldRotation.EmotionalState.BORED) {
            reactionBase *= 1.2F;
        }

        long reactionTime =
                (long) (80.0F * reactionBase + fastRand.nextInt((int) (60.0F * reactionBase)));
        reactionEnd = now + reactionTime;
        accelStart = now;
        fatigue = Math.max(fatigue - 0.03F, 0.0F);
        microCount = 0;
        inMicro = false;
        inHesitation = false;
        inOvershoot = false;
        inMouseLift = false;
        inWobble = false;
        inCorrection = false;
        inDoubleCheck = false;
        inAttentionBlink = false;
        rayTraceLostTime = -1L;
        mouseVel = Vec2f.ZERO;
        mouseAccel = Vec2f.ZERO;
        brownianNoise = Vec2f.ZERO;
        updateMousePhysicsParams();
        if (fastRand.nextFloat() < 0.3F + currentProfile.aggro * 0.4F) {
            startFlickBurst(now);
        }
    }

    private static void doReactionPhase(LivingEntity target, float aDist, float rDist, long now) {
        Vec3d p = UBoxPoints.getOrganicPoint(target);
        Vec2f b = UBoxPoints.getVanillaRotate(p);
        float yd = MathHelper.wrapDegrees(b.x - IMinecraft.mc.player.getYaw());
        float pd = MathHelper.wrapDegrees(b.y - IMinecraft.mc.player.getPitch());
        float progress =
                1.0F - (float) (reactionEnd - now) / (float) (reactionEnd - accelStart + 1L);
        progress = progress * progress * (3.0F - 2.0F * progress);
        float sp = Mathf.randomValue(0.8F, 3.5F);
        sp *= 0.3F + progress * 0.9F;
        float tremor = (1.0F - progress) * 0.3F;
        float ym = Math.min(Math.abs(yd), sp) * Math.signum(yd);
        float pm = Math.min(Math.abs(pd), sp * 0.6F) * Math.signum(pd);
        ym += (float) gaussian(fastRand) * tremor;
        pm += (float) gaussian(fastRand) * tremor * 0.6F;
        float fy = IMinecraft.mc.player.getYaw() + ym;
        float fp = MathHelper.clamp(IMinecraft.mc.player.getPitch() + pm, -90.0F, 90.0F);
        Vec2f s = humanGCDv2(fy, fp, sp, sp * 0.7F, (float) Math.sqrt(yd * yd + pd * pd));
        URotations.update(new Rotation(s.x, s.y), sp, sp * 0.75F, 14.0F, 12.0F, 0, 15, false);
    }

    private static Vec2f humanGCDv2(
            float yaw, float pitch, float yawSpd, float pitchSpd, float angDist) {
        float g = getGCD();
        if (g < 0.001F) {
            return new Vec2f(yaw, pitch);
        } else {
            float speedFactor = MathHelper.clamp((yawSpd + pitchSpd) / 60.0F, 0.5F, 1.5F);
            float distFactor = MathHelper.clamp(angDist / 45.0F, 0.8F, 1.2F);
            float fatigueFactor = 1.0F + fatigue * 0.3F;
            float gy =
                    g
                            * speedFactor
                            * distFactor
                            * fatigueFactor
                            * (0.9F + fastRand.nextFloat() * 0.2F);
            float gp =
                    g
                            * speedFactor
                            * distFactor
                            * fatigueFactor
                            * (0.85F + fastRand.nextFloat() * 0.15F);
            if (fastRand.nextFloat() < 0.08F + stress * 0.05F) {
                return new Vec2f(yaw, pitch);
            } else {
                float ry = yaw % gy;
                float rp = pitch % gp;
                float ey = (fastRand.nextFloat() - 0.5F) * gy * 0.25F;
                float ep = (fastRand.nextFloat() - 0.5F) * gp * 0.2F;
                return new Vec2f(yaw - ry + ey, pitch - rp + ep);
            }
        }
    }

    private static float getGCD() {
        Double s = (Double) IMinecraft.mc.options.getMouseSensitivity().getValue();
        float f = (float) (s * 0.6F + 0.2F);
        return f * f * f * 1.2F;
    }

    private static float neuroMotorCurve(float speed, float delta) {
        float norm = MathHelper.clamp(Math.abs(delta) / 25.0F, 0.0F, 1.0F);
        float easeIn = norm * norm;
        float easeOut = 1.0F - (1.0F - norm) * (1.0F - norm);
        float blend = 0.4F + currentProfile.smooth * 0.3F;
        float curve = easeIn * blend + easeOut * (1.0F - blend);
        return speed * (0.5F + curve * 0.65F);
    }

    private static float adaptiveHistorySmooth(float cur, float[] hist, float f) {
        float avg = 0.0F;

        for (float v : hist) {
            avg += v;
        }

        avg /= hist.length;
        float diff = Math.abs(cur - avg);
        float adapt = MathHelper.clamp(diff / 20.0F, 0.0F, 1.0F);
        float finalF = f * (1.0F - adapt * 0.5F) + fastRand.nextFloat() * 0.04F;
        return avg + (cur - avg) * finalF;
    }

    private static Vec2f getBreath(long now, double speed) {
        float phase = (float) now / (900.0F - currentProfile.smooth * 250.0F);
        float y = (float) (Math.sin(phase) * Math.cos(phase * 0.317) * 0.18);
        float p = (float) (Math.sin(phase * 0.618) * 0.1);
        if (MoveUtil.isMoving()) {
            y *= 1.25F;
            p *= 1.15F;
        }

        if (IMinecraft.mc.player.isSprinting()) {
            y *= 1.15F;
            p *= 1.08F;
        }

        y *= 1.0F + fatigue * 0.25F;
        p *= 1.0F + fatigue * 0.2F;
        return new Vec2f(y, p);
    }

    private static Vec2f getStrafe(LivingEntity target) {
        if (IMinecraft.mc.player.distanceTo(target) >= 3.5F) {
            return Vec2f.ZERO;
        } else {
            Vec3d v = IMinecraft.mc.player.getVelocity();
            float dist = IMinecraft.mc.player.distanceTo(target);
            float mult = MathHelper.clamp(1.0F - dist / 3.5F, 0.0F, 1.0F);
            return new Vec2f((float) (-v.x * 2.0 * mult), (float) (v.z * 0.25 * mult));
        }
    }

    private static Vec2f getHurt() {
        int h = IMinecraft.mc.player.hurtTime;
        if (h <= 0) {
            return Vec2f.ZERO;
        } else {
            float i = h / 10.0F;
            inPreHit = false;
            return new Vec2f(
                    (fastRand.nextFloat() - 0.5F) * 2.0F * i,
                    (fastRand.nextFloat() - 0.5F) * 1.4F * i);
        }
    }

    private static Vec2f getPanic(LivingEntity target) {
        if (stress < 0.15F) {
            return Vec2f.ZERO;
        } else {
            float t = (float) System.currentTimeMillis() / 220.0F;
            float amp = stress * 0.3F;
            return new Vec2f(
                    (float) (Math.sin(t * 4.5) * amp + Math.sin(t * 11.3) * amp * 0.3),
                    (float) (Math.cos(t * 3.9) * amp * 0.5 + Math.cos(t * 9.7) * amp * 0.2));
        }
    }

    private static void updateStress(long now, LivingEntity target) {
        if (now - lastStressUpdate >= 120L) {
            lastStressUpdate = now;
            float targetStress = 0.0F;
            if (IMinecraft.mc.player.getHealth() < 10.0F) {
                targetStress += 0.2F;
            }

            if (IMinecraft.mc.player.getHealth() < 5.0F) {
                targetStress += 0.25F;
            }

            if (target instanceof PlayerEntity && IMinecraft.mc.player.distanceTo(target) < 3.0F) {
                targetStress += 0.2F;
            }

            if (IMinecraft.mc.player.hurtTime > 0) {
                targetStress += 0.15F;
            }

            if (!RayTraceUtil.rayTraceSingleEntity(
                    IMinecraft.mc.player.getYaw(), IMinecraft.mc.player.getPitch(), 6.0, target)) {
                targetStress += 0.1F;
            }

            targetStress = MathHelper.clamp(targetStress, 0.0F, 0.8F);
            stress = stress + (targetStress - stress) * 0.05F;
        }
    }

    private static void updateArousal() {
        float targetArousal = stress * 0.7F + (1.0F - fatigue) * 0.3F;
        arousal = arousal + (targetArousal - arousal) * 0.02F;
    }

    private static void updateFatigue(long tick) {
        if (tick - lastFatigueTick > 40L) {
            lastFatigueTick = tick;
            if (lastTargetId != -1) {
                fatigue = MathHelper.clamp(fatigue + 0.005F, 0.0F, 0.5F);
            } else {
                fatigue = MathHelper.clamp(fatigue - 0.012F, 0.0F, 0.5F);
            }
        }
    }

    private static float swingCd() {
        return MathHelper.clamp(
                IMinecraft.mc.player.handSwingTicks / (8.0F + fastRand.nextFloat() * 5.0F),
                0.0F,
                1.0F);
    }

    private static float fade(float t) {
        return t * t * t * (t * (t * 6.0F - 15.0F) + 10.0F);
    }

    private static float grad(int hash, float x, float y, float z) {
        int h = hash & 15;
        float u = h < 8 ? x : y;
        float v = h < 4 ? y : (h != 12 && h != 14 ? z : x);
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    private static double gaussian(ThreadLocalRandom rand) {
        return rand.nextGaussian();
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * MathHelper.clamp(t, 0.0F, 1.0F);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * MathHelper.clamp(t, 0.0, 1.0);
    }

    public static void state() {
        rayTraceLostTime = -1L;
        lastYawSpd = 0.0F;
        lastPitchSpd = 0.0F;
        mouseVel = Vec2f.ZERO;
        mouseAccel = Vec2f.ZERO;
        inOvershoot = false;
        nextOvershootChance = 0L;
        overshootVel = Vec2f.ZERO;
        overshootDelta = Vec2f.ZERO;
        inPreHit = false;
        preHitEnd = 0L;
        preHitStr = 1.0F;
        tremorOffset = Vec2f.ZERO;
        tremorVelocity = Vec2f.ZERO;
        tremorPhase = 0.0F;
        lastTargetId = -1;
        inFlickBurst = false;
        flickBurstEnd = 0L;
        flickBurstStr = 0.0F;
        inMicro = false;
        microCount = 0;
        nextMicro = 0L;
        microDelta = Vec2f.ZERO;
        inHesitation = false;
        hesEnd = 0L;
        hesDelta = Vec2f.ZERO;
        inWobble = false;
        wobbleEnd = 0L;
        wobbleDelta = Vec2f.ZERO;
        wobbleVel = Vec2f.ZERO;
        fatigue = 0.0F;
        lastFatigueTick = 0L;
        stress = 0.0F;
        lastStressUpdate = 0L;
        arousal = 0.5F;
        noisePos = Vec2f.ZERO;
        noiseVel = Vec2f.ZERO;
        noiseAccum = 0.0F;
        mouseLiftEnd = 0L;
        mouseLiftDelta = Vec2f.ZERO;
        inCorrection = false;
        correctionEnd = 0L;
        correctionDelta = Vec2f.ZERO;
        inDoubleCheck = false;
        doubleCheckEnd = 0L;
        doubleCheckDelta = Vec2f.ZERO;
        inAttentionBlink = false;
        nextAttentionBlink = 0L;
        brownianNoise = Vec2f.ZERO;
        perceivedTargetPos = Vec3d.ZERO;
        histIdx = 0;

        for (int i = 0; i < yawHist.length; i++) {
            yawHist[i] = 0.0F;
            pitchHist[i] = 0.0F;
        }

        currentEmotion = UHolyWorldRotation.EmotionalState.CALM;
        emotionBlend = 1.0F;
        smoothbackStartMs = -1L;
        hasReleaseFrom = false;
        regenProfile();
        updateMousePhysicsParams();
    }

    public static boolean smoothBack() {
        if (IMinecraft.mc.player == null) {
            return true;
        } else {
            float currentYaw = IMinecraft.mc.player.getYaw();
            float currentPitch = IMinecraft.mc.player.getPitch();
            if (smoothbackStartMs < 0L) {
                smoothbackStartMs = System.currentTimeMillis();
                releaseFromYaw = currentYaw;
                releaseFromPitch = currentPitch;
                hasReleaseFrom = true;
            }

            float toYaw = FreeLookUtil.freeYaw;
            float toPitch = FreeLookUtil.freePitch;
            float t =
                    smoothbackStartMs >= 0L
                            ? MathHelper.clamp(
                                    (float) (System.currentTimeMillis() - smoothbackStartMs)
                                            / 120.0F,
                                    0.0F,
                                    1.0F)
                            : 1.0F;
            float tEased = 1.0F - (float) Math.pow(1.0F - t, 3.0);
            float deltaYaw = MathHelper.wrapDegrees(toYaw - currentYaw);
            float deltaPitch = toPitch - currentPitch;
            float hypot =
                    (float) Math.max(Math.hypot(Math.abs(deltaYaw), Math.abs(deltaPitch)), 1.0E-4);
            float yawSpeed = MathHelper.lerp(tEased, 22.0F, 40.0F);
            float pitchSpeed = MathHelper.lerp(tEased, 18.0F, 32.0F);
            float maxYaw = Math.abs(deltaYaw / hypot) * yawSpeed;
            float maxPitch = Math.abs(deltaPitch / hypot) * pitchSpeed;
            float newYaw = currentYaw + MathHelper.clamp(deltaYaw, -maxYaw, maxYaw);
            float newPitch =
                    MathHelper.clamp(
                            currentPitch + MathHelper.clamp(deltaPitch, -maxPitch, maxPitch),
                            -90.0F,
                            90.0F);
            if (smoothbackStartMs >= 0L && hasReleaseFrom) {
                newYaw = MathHelper.lerpAngleDegrees(tEased, releaseFromYaw, newYaw);
                newPitch = MathHelper.lerp(tEased, releaseFromPitch, newPitch);
                if (t >= 1.0F) {
                    hasReleaseFrom = false;
                }
            }

            boolean done = t >= 1.0F && Math.abs(deltaYaw) < 1.0F && Math.abs(deltaPitch) < 1.0F;
            if (!done) {
                FreeLookUtil.active = true;
                Rotation rot = new Rotation(newYaw, MathHelper.clamp(newPitch, -90.0F, 90.0F));
                URotations.update(rot, maxYaw, maxPitch, 25.0F, 28.0F, 2, 15, false);
            } else {
                smoothbackStartMs = -1L;
                hasReleaseFrom = false;
                FreeLookUtil.active = false;
                URotations.currentTask = URotations.RotationTask.IDLE;
            }

            return done;
        }
    }

    static {
        int[] p = new int[256];
        int i = 0;

        while (i < 256) {
            p[i] = i++;
        }

        for (int ix = 255; ix > 0; ix--) {
            int j = cryptoRand.nextInt(ix + 1);
            int tmp = p[ix];
            p[ix] = p[j];
            p[j] = tmp;
        }

        for (int ix = 0; ix < 512; ix++) {
            PERM[ix] = p[ix & 0xFF];
        }

        regenProfile();
        regenEmotion();
        updateMousePhysicsParams();
    }

    private static enum EmotionalState {
        CALM,
        ALERT,
        PANIC,
        FATIGUED,
        BORED;
    }

    private static class MotorProfile {
        float aggro;
        float smooth;
        float tremor;
        float overshoot;
        float predict;
        float wobble;
        float micro;
        float inertia;
        float reaction;
        float confidence;
        float curiosity;
    }
}
