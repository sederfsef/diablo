package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.engine.neuro.NeuroModelManager;
import diadlo.engine.neuro.NeuroNetwork;
import diadlo.module.impl.combat.auraComponent.GCDUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;

import java.util.concurrent.ThreadLocalRandom;

@Environment(EnvType.CLIENT)
public final class NeuroRotation implements IMinecraft {
    private static LivingEntity trackedTarget;
    private static float lastYaw = 0.0F;
    private static float lastPitch = 0.0F;
    private static boolean initialized = false;
    private static float smoothedYawStep = 0.0F;
    private static float smoothedPitchStep = 0.0F;
    private static float lastYawStep = 0.0F;
    private static float lastPitchStep = 0.0F;
    private static int turn180Direction = 0;
    private static int last180Sign = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;

    private NeuroRotation() {}

    public static void rotation(
            LivingEntity target,
            float attackDist,
            float rotateDist,
            Vec3d point,
            boolean isAttack) {
        rotation(target, attackDist, rotateDist, point, isAttack, 1.0F);
    }

    public static void rotation(
            LivingEntity target,
            float attackDist,
            float rotateDist,
            Vec3d point,
            boolean isAttack,
            float speedMult) {
        if (mc.player != null && target != null) {
            if (point == null) {
                point =
                        new Vec3d(
                                target.getX(),
                                target.getBoundingBox().minY + target.getHeight() * 0.5,
                                target.getZ());
            }

            if (initialized && trackedTarget == target) {
                float playerDeltaYaw =
                        Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - lastYaw));
                if (playerDeltaYaw > 35.0F) {
                    lastYaw = mc.player.getYaw();
                    lastPitch = mc.player.getPitch();
                    smoothedYawStep = 0.0F;
                    smoothedPitchStep = 0.0F;
                }
            } else {
                lastYaw = mc.player.getYaw();
                lastPitch = mc.player.getPitch();
                smoothedYawStep = 0.0F;
                smoothedPitchStep = 0.0F;
                lastYawStep = 0.0F;
                lastPitchStep = 0.0F;
                trackedTarget = target;
                turn180Direction = 0;
                initialized = true;
            }

            Vec3d eyePos = mc.player.getEyePos();
            Vec3d dir = point.subtract(eyePos);
            float distToTarget = (float) eyePos.distanceTo(point);
            float targetYaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
            float targetPitch =
                    (float)
                            MathHelper.clamp(
                                    -Math.toDegrees(Math.atan2(dir.y, Math.hypot(dir.x, dir.z))),
                                    -89.0,
                                    89.0);
            float yawError = MathHelper.wrapDegrees(targetYaw - lastYaw);
            float pitchError = targetPitch - lastPitch;
            if (Math.abs(yawError) >= 150.0F) {
                if (turn180Direction == 0) {
                    last180Sign = last180Sign == 1 ? -1 : 1;
                    turn180Direction = last180Sign;
                }
            } else if (Math.abs(yawError) < 45.0F) {
                turn180Direction = 0;
            }

            float effectiveYawError = yawError;
            if (turn180Direction == 1 && yawError < 0.0F) {
                effectiveYawError = yawError + 360.0F;
            } else if (turn180Direction == -1 && yawError > 0.0F) {
                effectiveYawError = yawError - 360.0F;
            }

            NeuroNetwork network = NeuroModelManager.getActiveNetwork();
            Vec3d targetVel = target.getVelocity();
            float[] features =
                    new float[] {
                        (float) Math.max(-1.0, Math.min(1.0, effectiveYawError / 180.0)),
                        (float) Math.max(-1.0, Math.min(1.0, pitchError / 90.0)),
                        (float) Math.max(0.0, Math.min(1.0, distToTarget / 6.0)),
                        isAttack ? 1.0F : 0.0F,
                        (float) Math.max(-1.0, Math.min(1.0, targetVel.x * 2.0)),
                        (float) Math.max(-1.0, Math.min(1.0, targetVel.z * 2.0)),
                        (float) Math.max(-1.0, Math.min(1.0, lastYawStep / 30.0)),
                        (float) Math.max(-1.0, Math.min(1.0, lastPitchStep / 30.0)),
                        (float)
                                Math.max(
                                        -1.0,
                                        Math.min(1.0, (lastYawStep - smoothedYawStep) / 20.0)),
                        (float)
                                Math.max(
                                        -1.0,
                                        Math.min(1.0, (lastPitchStep - smoothedPitchStep) / 20.0))
                    };
            float[] pred = network.predict(features);
            float absYawErr = Math.abs(effectiveYawError);
            float absPitchErr = Math.abs(pitchError);
            float netSpeedYaw = Math.abs(pred[0]) * speedMult;
            float netSpeedPitch = Math.abs(pred[1]) * speedMult;
            float dirYaw = Math.signum(effectiveYawError);
            float dirPitch = Math.signum(pitchError);
            float stepYaw;
            if (absYawErr < 0.15F) {
                stepYaw = 0.0F;
            } else if (absYawErr <= 6.0F) {
                float ease = Math.min(1.0F, Math.max(0.15F, absYawErr / 6.0F));
                stepYaw = Math.min(netSpeedYaw * ease, absYawErr * 0.7F);
            } else {
                stepYaw = Math.min(netSpeedYaw, absYawErr * 0.85F);
            }

            float stepPitch;
            if (absPitchErr < 0.12F) {
                stepPitch = 0.0F;
            } else if (absPitchErr <= 4.0F) {
                float easePitch = Math.min(1.0F, Math.max(0.15F, absPitchErr / 4.0F));
                stepPitch = Math.min(netSpeedPitch * easePitch, absPitchErr * 0.7F);
            } else {
                stepPitch = Math.min(netSpeedPitch, absPitchErr * 0.85F);
            }

            float rawYawStep = dirYaw * stepYaw;
            float rawPitchStep = dirPitch * stepPitch;
            float smoothRate = isAttack ? 0.7F : 0.55F;
            smoothedYawStep = smoothedYawStep + (rawYawStep - smoothedYawStep) * smoothRate;
            smoothedPitchStep = smoothedPitchStep + (rawPitchStep - smoothedPitchStep) * smoothRate;
            if (Math.abs(smoothedYawStep) > absYawErr) {
                smoothedYawStep = Math.copySign(absYawErr * 0.7F, effectiveYawError);
            }

            if (Math.abs(smoothedPitchStep) > absPitchErr) {
                smoothedPitchStep = Math.copySign(absPitchErr * 0.7F, pitchError);
            }

            float quantYaw = quantise(smoothedYawStep);
            float quantPitch = quantise(smoothedPitchStep);
            if (Math.abs(quantYaw) > absYawErr) {
                quantYaw = quantise(Math.copySign(absYawErr * 0.7F, effectiveYawError));
            }

            if (Math.abs(quantPitch) > absPitchErr) {
                quantPitch = quantise(Math.copySign(absPitchErr * 0.7F, pitchError));
            }

            lastYaw = MathHelper.wrapDegrees(lastYaw + quantYaw);
            lastPitch = MathHelper.clamp(lastPitch + quantPitch, -89.0F, 89.0F);
            lastYawStep = quantYaw;
            lastPitchStep = quantPitch;
            URotations.update(
                    new Rotation(lastYaw, lastPitch),
                    Math.abs(quantYaw) + 2.0F,
                    Math.abs(quantPitch) + 1.0F,
                    25.0F,
                    22.0F,
                    0,
                    15,
                    false);
        }
    }

    private static float quantise(float delta) {
        float gcd = GCDUtil.getGCDValue();
        return gcd > 0.0F && Float.isFinite(gcd) ? GCDUtil.getSensitivity(delta) : delta;
    }

    public static void reset() {
        trackedTarget = null;
        initialized = false;
        smoothedYawStep = 0.0F;
        smoothedPitchStep = 0.0F;
        lastYawStep = 0.0F;
        lastPitchStep = 0.0F;
        turn180Direction = 0;
    }
}
