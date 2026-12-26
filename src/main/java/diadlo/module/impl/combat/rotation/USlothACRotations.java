package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.module.impl.combat.auraComponent.RayTraceUtil;
import diadlo.module.impl.combat.auraComponent.UBoxPoints;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;
import diadlo.utils.other.Mathf;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@Environment(EnvType.CLIENT)
public class USlothACRotations {
    private static float basePitch = 0.0F;
    private static final AtomicLong время = new AtomicLong(0L);
    private static long startTime = System.currentTimeMillis();

    public static void rotation(LivingEntity target, boolean attack, float distance) {
        if (target == null) {
            if (время.get() == 0L) {
                время.set(System.currentTimeMillis());
            }

            if (System.currentTimeMillis() - время.get() < 3000L) {
                float idlePitch =
                        (float) (0.0 * Math.cos((float) System.currentTimeMillis() / 10.0F));
                float idleYaw =
                        (float) (0.0 * Math.sin((float) System.currentTimeMillis() / 10.0F));
                float yaw = IMinecraft.mc.player.getYaw() + idleYaw;
                float pitch =
                        MathHelper.clamp(
                                IMinecraft.mc.player.getPitch() + idlePitch, -90.0F, 90.0F);
                URotations.update(
                        new Rotation(yaw, pitch),
                        Mathf.randomValue(70.0F, 90.0F),
                        Mathf.randomValue(10.0F, 16.0F),
                        30.0F,
                        30.0F,
                        1,
                        15,
                        false);
            }
        } else {
            время.set(0L);
            Vec3d point =
                    UBoxPoints.getBestVector3dOnEntityBox(target)
                            .subtract(IMinecraft.mc.player.getEyePos());
            float yaw = (float) Math.toDegrees(Math.atan2(-point.x, point.z));
            basePitch =
                    (float)
                            MathHelper.clamp(
                                    -Math.toDegrees(
                                            Math.atan2(point.y, Math.hypot(point.x, point.z))),
                                    -90.0,
                                    90.0);
            float currentYaw = IMinecraft.mc.player.getYaw();
            float currentPitch = IMinecraft.mc.player.getPitch();
            float targetPitch = basePitch;
            float yawDelta = MathHelper.wrapDegrees(yaw - currentYaw);
            float pitchDelta = targetPitch - currentPitch;
            float rotationDifference = (float) Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
            boolean pa =
                    target != null
                            && RayTraceUtil.rayTraceEntity(
                                    currentYaw, currentPitch, distance, target);
            float pitchOsc = 0.0F;
            if (target != null && !attack) {
                pitchOsc = (float) (360.0 * Math.cos(System.currentTimeMillis() / 31.5));
            }

            float yawOsc = 0.0F;
            if (target != null && !attack) {
                yawOsc = (float) (360.0 * Math.sin(System.currentTimeMillis() / 28.7));
            }

            float скорост = attack ? 0.67F : (attack ? 1.0F : 0.67F);
            if (attack && !pa) {
                скорост = 0.67F;
            }

            float lineYaw =
                    rotationDifference != 0.0F
                            ? Math.abs(yawDelta / rotationDifference) * Mathf.randomInt(110, 140)
                            : 0.0F;
            float linePitch = Math.abs(pitchDelta) * Mathf.randomInt(110, 140);
            float moveYaw = MathHelper.clamp(yawDelta, -lineYaw, lineYaw);
            float movePitch = MathHelper.clamp(pitchDelta, -linePitch, linePitch);
            float targetYawResult = currentYaw + moveYaw;
            float lerpFactor = MathHelper.clamp(randomLerp(скорост, скорост + 0.2F), 0.0F, 1.0F);
            long now = System.currentTimeMillis();
            float elapsed = (float) (now - startTime) / 100.0F;
            ThreadLocalRandom rng = ThreadLocalRandom.current();
            float jitterYaw =
                    (float) Math.ceil(MathHelper.cos(elapsed) * rng.nextFloat(12.0F, 24.0F));
            float jitterPitch =
                    (float) Math.ceil(MathHelper.sin(elapsed) * rng.nextFloat(2.0F, 4.0F));
            float yawRandomOffset = 0.0F;
            if (target != null && !attack) {
                yawRandomOffset =
                        (float)
                                (Math.sin(now / 15.3)
                                        * Math.cos(now / 8.7)
                                        * rng.nextFloat(45.0F, 90.0F));
            }

            float finalYaw =
                    MathHelper.lerp(lerpFactor, currentYaw, targetYawResult)
                            + yawOsc
                            + jitterYaw
                            + yawRandomOffset;
            float calculatedPitch =
                    MathHelper.lerp(lerpFactor, currentPitch, currentPitch + movePitch) + pitchOsc;
            float finalPitch = MathHelper.clamp(calculatedPitch, -90.0F, 90.0F) + jitterPitch;
            URotations.update(
                    new Rotation(finalYaw, finalPitch),
                    lineYaw,
                    linePitch,
                    30.0F,
                    30.0F,
                    1,
                    15,
                    false);
        }
    }

    private static float randomLerp(float min, float max) {
        return MathHelper.lerp(Mathf.random(0.0F, 1.0F), min, max);
    }

    public static void state() {
        basePitch = IMinecraft.mc.player.getPitch();
    }
}
