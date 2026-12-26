package diadlo.module.impl.combat.auraComponent;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import diadlo.utils.other.IMinecraft;
import diadlo.utils.render.animation.util.Easings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Environment(EnvType.CLIENT)
public final class UBoxPoints implements IMinecraft {
    private static final Random random = new Random();
    private static int currentZone = 0;
    private static long zoneSwitchTime = 0L;
    private static long zoneDuration = 1200L;
    private static Vec3d currentPoint = null;
    private static Vec3d lastTargetPos = Vec3d.ZERO;
    private static Vec3d targetVel = Vec3d.ZERO;
    private static Vec3d targetVelSmooth = Vec3d.ZERO;
    private static Entity lastTarget = null;
    private static Vec3d attentionDrift = Vec3d.ZERO;
    private static Vec3d attentionMomentum = Vec3d.ZERO;
    private static float noisePhase = 0.0F;
    private static boolean inError = false;
    private static long errorStart = 0L;
    private static Vec3d errorOffset = Vec3d.ZERO;
    private static long nextError = 0L;
    private static float confidence = 1.0F;
    private static long lastHitTime = 0L;
    private static long lastUpdateTime = 0L;
    private static long lastSwitchTime = 0L;
    private static List<Vec3d> cachedOffsets = new ArrayList<>();
    private static int currentPointIndex = 0;
    private static Vec3d rotationPoint = Vec3d.ZERO;
    private static Vec3d rotationMotion = Vec3d.ZERO;
    private static Vec2f organicRotOffset = Vec2f.ZERO;
    private static Vec2f organicRotVelocity = Vec2f.ZERO;
    private static Vec2f organicRotTarget = Vec2f.ZERO;
    private static long organicLastPhysicsUpdate = 0L;
    private static long organicLastTargetPick = 0L;
    private static final Random organicRandom = new Random();
    private static UBoxPoints.AttentionZone organicZone = UBoxPoints.AttentionZone.CHEST;
    private static long organicZoneSwitchTime = 0L;
    private static long organicZoneDwell = 500L;
    private static Vec2f organicSmoothOffset = Vec2f.ZERO;
    private static Vec2f organicSmoothVel = Vec2f.ZERO;
    private static double organicLastEntityX = 0.0;
    private static double organicLastEntityY = 0.0;
    private static double organicLastEntityZ = 0.0;
    private static long organicLastTrackTime = 0L;
    private static long targetAcquiredTime = 0L;
    private static Vec3d organicPredictedLead = Vec3d.ZERO;
    private static boolean organicInSaccade = false;
    private static long organicSaccadeEnd = 0L;
    private static long organicSaccadeStart = 0L;
    private static Vec2f organicSaccadeFrom = Vec2f.ZERO;
    private static Vec2f organicSaccadeTo = Vec2f.ZERO;
    private static int gridAnimIndex = 0;
    private static int gridAnimTicks = 0;
    private static Vec3d localWander = Vec3d.ZERO;
    private static Vec3d localWanderVel = Vec3d.ZERO;
    private static long lastWanderTime = 0L;
    private static Vec3d lastWanderWorld = Vec3d.ZERO;
    private static Vec3d wanderWorldVel = Vec3d.ZERO;
    private static boolean inSaccade = false;
    private static long saccadeEnd = 0L;
    private static long saccadeStart = 0L;
    private static Vec3d saccadeFrom = Vec3d.ZERO;
    private static Vec3d saccadeTo = Vec3d.ZERO;
    private static long nextSaccadeChance = 0L;
    private static boolean inDwell = false;
    private static long dwellEnd = 0L;
    private static long nextDwellChance = 0L;
    private static Vec3d dwellCenter = Vec3d.ZERO;
    private static Vec3d trackedPoint = Vec3d.ZERO;
    private static Vec3d trackedVel = Vec3d.ZERO;
    private static final float TRACK_LAG = 0.18F;
    private static float circlePhase = 0.0F;
    private static boolean inCircle = false;
    private static long circleEnd = 0L;
    private static float circleRadius = 0.0F;
    private static float circleSpeed = 0.0F;
    private static float perlinPhase = 0.0F;
    private static float depthFocus = 0.5F;
    private static float depthFocusVel = 0.0F;
    private static long lastDepthUpdate = 0L;
    private static float tremorPhase = 0.0F;
    private static Vec3d handTremor = Vec3d.ZERO;
    private static Vec3d predictedTargetPos = Vec3d.ZERO;
    private static Vec3d predictionError = Vec3d.ZERO;
    private static final int[] p = new int[512];
    private static final int[] permutation =
            new int[] {
                151, 160, 137, 91, 90, 15, 131, 13, 201, 95, 96, 53, 194, 233, 7, 225, 140, 36, 103,
                30, 69, 142, 8, 99, 37, 240, 21, 10, 23, 190, 6, 148, 247, 120, 234, 75, 0, 26, 197,
                62, 94, 252, 219, 203, 117, 35, 11, 32, 57, 177, 33, 88, 237, 149, 56, 87, 174, 20,
                125, 136, 171, 168, 68, 175, 74, 165, 71, 134, 139, 48, 27, 166, 77, 146, 158, 231,
                83, 111, 229, 122, 60, 211, 133, 230, 220, 105, 92, 41, 55, 46, 245, 40, 244, 102,
                143, 54, 65, 25, 63, 161, 1, 216, 80, 73, 209, 76, 132, 187, 208, 89, 18, 169, 200,
                196, 135, 130, 116, 188, 159, 86, 164, 100, 109, 198, 173, 186, 3, 64, 52, 217, 226,
                250, 124, 123, 5, 202, 38, 147, 118, 126, 255, 82, 85, 212, 207, 206, 59, 227, 47,
                16, 58, 17, 182, 189, 28, 42, 223, 183, 170, 213, 119, 248, 152, 2, 44, 154, 163,
                70, 221, 153, 101, 155, 167, 43, 172, 9, 129, 22, 39, 253, 19, 98, 108, 110, 79,
                113, 224, 232, 178, 185, 112, 104, 218, 246, 97, 228, 251, 34, 242, 193, 238, 210,
                144, 12, 191, 179, 162, 241, 81, 51, 145, 235, 249, 14, 239, 107, 49, 192, 214, 31,
                181, 199, 106, 157, 184, 84, 204, 176, 115, 121, 50, 45, 127, 4, 150, 254, 138, 236,
                205, 93, 222, 114, 67, 29, 24, 72, 243, 141, 128, 195, 78, 66, 215, 61, 156, 180
            };

    public static Vec3d getHumanizedAimPoint(Entity target, float attackDistance) {
        long now = System.currentTimeMillis();
        if (target != null && target != lastTarget) {
            onNewTarget(target);
        }

        updateTargetVelocity(target, now);
        if (now - zoneSwitchTime > zoneDuration) {
            pickZone(target, attackDistance, now);
            zoneSwitchTime = now;
            zoneDuration = 300 + random.nextInt(2800);
        }

        handleErrorState(now, attackDistance);
        Vec3d base = getZonePoint(target, currentZone);
        Vec3d swim = calculateSwim(now, attackDistance);
        Vec3d lead = calculateLead(target, attackDistance);
        Vec3d drift = calculateDrift(now);
        Vec3d err = inError ? errorOffset : Vec3d.ZERO;
        Vec3d targetPoint = base.add(swim).add(lead).add(drift).add(err);
        targetPoint = applyAttentionInertia(targetPoint, now);
        targetPoint = clampPointSpeed(targetPoint, attackDistance);
        if (now - lastHitTime > 500L) {
            confidence = Math.min(1.0F, confidence + 0.002F);
        }

        currentPoint = targetPoint;
        return targetPoint;
    }

    private static void pickZone(Entity target, float distance, long now) {
        float confFactor = confidence;
        double headW;
        double neckW;
        double chestW;
        double bellyW;
        double pelvisW;
        double lShoulderW;
        double rShoulderW;
        double lKneeW;
        double rKneeW;
        double feetW;
        if (distance < 1.5F) {
            headW = 0.08;
            neckW = 0.12;
            chestW = 0.22;
            bellyW = 0.18;
            pelvisW = 0.12;
            lShoulderW = 0.08;
            rShoulderW = 0.08;
            lKneeW = 0.06;
            rKneeW = 0.06;
            feetW = 0.0;
        } else if (distance < 3.0F) {
            headW = 0.22;
            neckW = 0.14;
            chestW = 0.2;
            bellyW = 0.14;
            pelvisW = 0.08;
            lShoulderW = 0.05;
            rShoulderW = 0.05;
            lKneeW = 0.04;
            rKneeW = 0.04;
            feetW = 0.04;
        } else if (distance < 6.0F) {
            headW = 0.38;
            neckW = 0.12;
            chestW = 0.16;
            bellyW = 0.1;
            pelvisW = 0.06;
            lShoulderW = 0.03;
            rShoulderW = 0.03;
            lKneeW = 0.04;
            rKneeW = 0.04;
            feetW = 0.04;
        } else if (distance < 10.0F) {
            headW = 0.48;
            neckW = 0.1;
            chestW = 0.14;
            bellyW = 0.08;
            pelvisW = 0.04;
            lShoulderW = 0.02;
            rShoulderW = 0.02;
            lKneeW = 0.04;
            rKneeW = 0.04;
            feetW = 0.04;
        } else {
            headW = 0.58;
            neckW = 0.08;
            chestW = 0.12;
            bellyW = 0.06;
            pelvisW = 0.04;
            lShoulderW = 0.02;
            rShoulderW = 0.02;
            lKneeW = 0.03;
            rKneeW = 0.03;
            feetW = 0.02;
        }

        if (confFactor < 0.5F) {
            headW *= 0.6F;
            chestW *= 1.3F;
            bellyW *= 1.2F;
        }

        if (target instanceof LivingEntity living && living.isBlocking()) {
            lKneeW += 0.15;
            rKneeW += 0.15;
            feetW += 0.15;
            headW -= 0.2;
            chestW -= 0.1;
            neckW -= 0.05;
        }

        if (inError) {
            headW *= 0.4F;
            chestW *= 1.2F;
            bellyW *= 1.3F;
        }

        double total =
                headW
                        + neckW
                        + chestW
                        + bellyW
                        + pelvisW
                        + lShoulderW
                        + rShoulderW
                        + lKneeW
                        + rKneeW
                        + feetW;
        double r = random.nextDouble() * total;
        double acc = 0.0;
        acc += headW;
        if (r < acc) {
            currentZone = 0;
        } else {
            acc += neckW;
            if (r < acc) {
                currentZone = 1;
            } else {
                acc += chestW;
                if (r < acc) {
                    currentZone = 2;
                } else {
                    acc += bellyW;
                    if (r < acc) {
                        currentZone = 3;
                    } else {
                        acc += pelvisW;
                        if (r < acc) {
                            currentZone = 4;
                        } else {
                            acc += lShoulderW;
                            if (r < acc) {
                                currentZone = 5;
                            } else {
                                acc += rShoulderW;
                                if (r < acc) {
                                    currentZone = 6;
                                } else {
                                    acc += lKneeW;
                                    if (r < acc) {
                                        currentZone = 7;
                                    } else {
                                        acc += rKneeW;
                                        if (r < acc) {
                                            currentZone = 8;
                                        } else {
                                            currentZone = 9;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static Vec3d getZonePoint(Entity target, int zone) {
        Box box = target.getBoundingBox();
        double cx = (box.minX + box.maxX) / 2.0;
        double cz = (box.minZ + box.maxZ) / 2.0;
        double h = box.maxY - box.minY;
        double w = box.maxX - box.minX;
        double d = box.maxZ - box.minZ;
        double x;
        double y;
        double z;
        switch (zone) {
            case 0:
                y = box.minY + h * (0.88 + random.nextDouble() * 0.1);
                x = cx + gaussian() * w * 0.06;
                z = cz + gaussian() * d * 0.06;
                break;
            case 1:
                y = box.minY + h * (0.74 + random.nextDouble() * 0.1);
                x = cx + gaussian() * w * 0.05;
                z = cz + gaussian() * d * 0.05;
                break;
            case 2:
                y = box.minY + h * (0.58 + random.nextDouble() * 0.12);
                x = cx + gaussian() * w * 0.1;
                z = cz + gaussian() * d * 0.08;
                break;
            case 3:
                y = box.minY + h * (0.42 + random.nextDouble() * 0.12);
                x = cx + gaussian() * w * 0.1;
                z = cz + gaussian() * d * 0.1;
                break;
            case 4:
                y = box.minY + h * (0.28 + random.nextDouble() * 0.1);
                x = cx + gaussian() * w * 0.08;
                z = cz + gaussian() * d * 0.08;
                break;
            case 5:
                y = box.minY + h * (0.62 + random.nextDouble() * 0.1);
                x = cx - w * 0.22 + gaussian() * w * 0.06;
                z = cz + gaussian() * d * 0.06;
                break;
            case 6:
                y = box.minY + h * (0.62 + random.nextDouble() * 0.1);
                x = cx + w * 0.22 + gaussian() * w * 0.06;
                z = cz + gaussian() * d * 0.06;
                break;
            case 7:
                y = box.minY + h * (0.18 + random.nextDouble() * 0.1);
                x = cx - w * 0.12 + gaussian() * w * 0.05;
                z = cz + gaussian() * d * 0.05;
                break;
            case 8:
                y = box.minY + h * (0.18 + random.nextDouble() * 0.1);
                x = cx + w * 0.12 + gaussian() * w * 0.05;
                z = cz + gaussian() * d * 0.05;
                break;
            case 9:
                y = box.minY + h * (0.04 + random.nextDouble() * 0.1);
                x = cx + gaussian() * w * 0.08;
                z = cz + gaussian() * d * 0.08;
                break;
            default:
                y = box.minY + h * 0.64;
                x = cx;
                z = cz;
        }

        Vec3d vel = targetVelSmooth;
        x += vel.x * 0.03;
        z += vel.z * 0.03;
        return new Vec3d(x, y, z);
    }

    private static Vec3d calculateSwim(long now, float distance) {
        float t = (float) now / 1000.0F;
        double amp = 0.006 + Math.min(distance / 200.0, 0.025);
        double x =
                Math.sin(t * 0.45 + noisePhase) * amp
                        + Math.cos(t * 0.23 + noisePhase * 1.7) * amp * 0.5;
        double y =
                Math.sin(t * 0.32 + noisePhase * 1.3) * amp * 0.6
                        + Math.cos(t * 0.71 + noisePhase * 0.8) * amp * 0.3;
        double z =
                Math.cos(t * 0.38 + noisePhase * 0.9) * amp
                        + Math.sin(t * 0.19 + noisePhase * 2.1) * amp * 0.5;
        return new Vec3d(x, y, z);
    }

    private static Vec3d calculateLead(Entity target, float distance) {
        if (lastTargetPos.equals(Vec3d.ZERO)) {
            return Vec3d.ZERO;
        } else {
            double speed = targetVelSmooth.length();
            if (speed < 0.03) {
                return Vec3d.ZERO;
            } else {
                double leadAmt = Math.min(distance / 18.0, 0.9) * 0.06;
                leadAmt *= 1.0 + speed * 2.5;
                leadAmt *= 0.8 + random.nextDouble() * 0.35;
                return targetVelSmooth.multiply(leadAmt);
            }
        }
    }

    private static Vec3d calculateDrift(long now) {
        attentionMomentum =
                attentionMomentum.add(
                        (random.nextDouble() - 0.5) * 0.003,
                        (random.nextDouble() - 0.5) * 0.002,
                        (random.nextDouble() - 0.5) * 0.003);
        attentionMomentum = attentionMomentum.multiply(0.95);
        attentionDrift = attentionDrift.add(attentionMomentum);
        attentionDrift = attentionDrift.multiply(0.96);
        if (random.nextInt(100) < 3) {
            attentionDrift =
                    attentionDrift.add(
                            (random.nextDouble() - 0.5) * 0.012,
                            (random.nextDouble() - 0.5) * 0.008,
                            (random.nextDouble() - 0.5) * 0.012);
        }

        return attentionDrift;
    }

    private static void handleErrorState(long now, float distance) {
        if (!inError && now > nextError && random.nextInt(100) < 5) {
            inError = true;
            errorStart = now;
            confidence *= 0.65F;
            double baseAmp = 0.03 + distance / 100.0;
            double amp = baseAmp * (1.15 - confidence * 0.35);
            errorOffset = new Vec3d(gaussian() * amp, gaussian() * amp * 0.5, gaussian() * amp);
            nextError = now + 1000L + random.nextInt(3000);
        }

        if (inError && now - errorStart > 80 + random.nextInt(350)) {
            inError = false;
            errorOffset = errorOffset.multiply(0.6);
            if (errorOffset.length() < 0.001) {
                errorOffset = Vec3d.ZERO;
            }
        }
    }

    private static Vec3d applyAttentionInertia(Vec3d targetPoint, long now) {
        if (currentPoint == null) {
            return targetPoint;
        } else {
            long timeSinceSwitch = now - zoneSwitchTime;
            double lerpFactor;
            if (timeSinceSwitch < 100L) {
                lerpFactor = 0.4 + random.nextDouble() * 0.25;
            } else if (timeSinceSwitch < 350L) {
                lerpFactor = 0.18 + random.nextDouble() * 0.12;
            } else {
                lerpFactor = 0.05 + random.nextDouble() * 0.05;
            }

            lerpFactor *= 0.45 + confidence * 0.55;
            return new Vec3d(
                    lerp(currentPoint.x, targetPoint.x, lerpFactor),
                    lerp(currentPoint.y, targetPoint.y, lerpFactor),
                    lerp(currentPoint.z, targetPoint.z, lerpFactor));
        }
    }

    private static Vec3d clampPointSpeed(Vec3d targetPoint, float distance) {
        if (currentPoint == null) {
            return targetPoint;
        } else {
            Vec3d delta = targetPoint.subtract(currentPoint);
            double maxSpeed = 0.05 + distance / 100.0;
            if (System.currentTimeMillis() - zoneSwitchTime < 180L) {
                maxSpeed *= 2.2;
            }

            if (delta.length() > maxSpeed) {
                delta = delta.normalize().multiply(maxSpeed);
                return currentPoint.add(delta);
            } else {
                return targetPoint;
            }
        }
    }

    private static void updateTargetVelocity(Entity target, long now) {
        if (target != null) {
            Vec3d pos = target.getEntityPos();
            if (!lastTargetPos.equals(Vec3d.ZERO)) {
                Vec3d rawVel = pos.subtract(lastTargetPos);
                targetVel = rawVel;
                targetVelSmooth =
                        targetVelSmooth.add(targetVel.subtract(targetVelSmooth).multiply(0.2));
            }

            lastTargetPos = pos;
        }
    }

    private static void onNewTarget(Entity target) {
        lastTarget = target;
        lastTargetPos = target.getEntityPos();
        targetVel = Vec3d.ZERO;
        targetVelSmooth = Vec3d.ZERO;
        currentPoint = null;
        attentionDrift = Vec3d.ZERO;
        attentionMomentum = Vec3d.ZERO;
        noisePhase = random.nextFloat() * 6.28F;
        inError = false;
        confidence = 0.7F + random.nextFloat() * 0.3F;
        nextError = System.currentTimeMillis() + 500L + random.nextInt(1500);
        initWander(target);
        trackedPoint = target.getEntityPos();
        trackedVel = Vec3d.ZERO;
        inSaccade = false;
        inDwell = false;
        inCircle = false;
        targetAcquiredTime = System.currentTimeMillis();
        perlinPhase = random.nextFloat() * 100.0F;
        depthFocus = 0.5F;
        depthFocusVel = 0.0F;
        tremorPhase = random.nextFloat() * 6.28F;
        handTremor = Vec3d.ZERO;
        predictedTargetPos = target.getEntityPos();
        predictionError = Vec3d.ZERO;
    }

    private static double gaussian() {
        return random.nextGaussian() * 0.5;
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * MathHelper.clamp(t, 0.0, 1.0);
    }

    public static Vec3d getAimPoint(Entity target, float attackDistance) {
        return getHumanizedAimPoint(target, attackDistance);
    }

    private static void initWander(Entity entity) {
        Box box = entity.getBoundingBox();
        double h = box.maxY - box.minY;
        localWander = getZoneLocalCenter(h);
        localWanderVel = Vec3d.ZERO;
        lastWanderWorld = Vec3d.ZERO;
        wanderWorldVel = Vec3d.ZERO;
        lastWanderTime = 0L;
        circlePhase = random.nextFloat() * 6.28F;
    }

    private static Vec3d getZoneLocalCenter(double h) {
        return new Vec3d(
                0.0,
                switch (currentZone) {
                    case 0 -> h * 0.93;
                    case 1 -> h * 0.79;
                    case 2 -> h * 0.64;
                    case 3 -> h * 0.48;
                    case 4 -> h * 0.33;
                    case 5 -> h * 0.67;
                    case 6 -> h * 0.67;
                    case 7 -> h * 0.23;
                    case 8 -> h * 0.23;
                    case 9 -> h * 0.09;
                    default -> h * 0.64;
                },
                0.0);
    }

    private static void updateWander(Entity entity, long now) {
        if (lastWanderTime == 0L) {
            initWander(entity);
            lastWanderTime = now;
        } else {
            double dt = Math.min((now - lastWanderTime) / 1000.0, 0.05);
            if (!(dt <= 0.0)) {
                Box box = entity.getBoundingBox();
                double w = box.maxX - box.minX;
                double h = box.maxY - box.minY;
                double d = box.maxZ - box.minZ;
                double margin = 0.05;
                double minX = -w / 2.0 + margin;
                double maxX = w / 2.0 - margin;
                double maxY = h - margin;
                double minZ = -d / 2.0 + margin;
                double maxZ = d / 2.0 - margin;
                Vec3d zoneCenter = getZoneLocalCenter(h);
                if (!inSaccade && now > nextSaccadeChance && random.nextFloat() < 0.008F) {
                    inSaccade = true;
                    saccadeStart = now;
                    saccadeEnd = now + 45L + random.nextInt(110);
                    saccadeFrom = localWander;
                    float sacAngle = random.nextFloat() * (float) (Math.PI * 2);
                    float sacDist = 0.15F + random.nextFloat() * 0.35F;
                    saccadeTo =
                            new Vec3d(
                                    MathHelper.clamp(
                                            localWander.x + Math.cos(sacAngle) * sacDist * w,
                                            minX,
                                            maxX),
                                    MathHelper.clamp(
                                            localWander.y
                                                    + (random.nextFloat() - 0.5F)
                                                            * sacDist
                                                            * h
                                                            * 0.6,
                                            margin,
                                            maxY),
                                    MathHelper.clamp(
                                            localWander.z + Math.sin(sacAngle) * sacDist * d,
                                            minZ,
                                            maxZ));
                    nextSaccadeChance = now + 200L + random.nextInt(1800);
                }

                if (inSaccade) {
                    if (now <= saccadeEnd) {
                        float dur = (float) (saccadeEnd - saccadeStart);
                        float prog =
                                MathHelper.clamp((float) (now - saccadeStart) / dur, 0.0F, 1.0F);
                        float ease = 1.0F - (float) Math.pow(1.0 - prog, 3.0);
                        localWander =
                                new Vec3d(
                                        saccadeFrom.x + (saccadeTo.x - saccadeFrom.x) * ease,
                                        saccadeFrom.y + (saccadeTo.y - saccadeFrom.y) * ease,
                                        saccadeFrom.z + (saccadeTo.z - saccadeFrom.z) * ease);
                        lastWanderTime = now;
                        updateWanderWorldVel(entity);
                        return;
                    }

                    inSaccade = false;
                    localWander = saccadeTo;
                    localWanderVel = Vec3d.ZERO;
                    if (random.nextFloat() < 0.55F) {
                        inDwell = true;
                        dwellEnd = now + 120L + random.nextInt(380);
                        dwellCenter = localWander;
                    }
                }

                if (inDwell) {
                    if (now <= dwellEnd) {
                        float dwellT =
                                (float) (now - (dwellEnd - (120 + random.nextInt(380)))) / 1000.0F;
                        localWander =
                                new Vec3d(
                                        dwellCenter.x + Math.sin(dwellT * 2.1) * 0.02,
                                        dwellCenter.y + Math.cos(dwellT * 1.7) * 0.015,
                                        dwellCenter.z + Math.sin(dwellT * 2.9) * 0.02);
                        localWanderVel = Vec3d.ZERO;
                        lastWanderTime = now;
                        updateWanderWorldVel(entity);
                        return;
                    }

                    inDwell = false;
                }

                if (!inCircle && random.nextFloat() < 0.003F) {
                    inCircle = true;
                    circleEnd = now + 300L + random.nextInt(700);
                    circleRadius = 0.08F + random.nextFloat() * 0.18F;
                    circleSpeed = 1.5F + random.nextFloat() * 3.0F;
                }

                if (inCircle) {
                    if (now <= circleEnd) {
                        circlePhase = (float) (circlePhase + dt * circleSpeed);
                        float t = circlePhase;
                        localWander =
                                new Vec3d(
                                        zoneCenter.x + Math.cos(t) * circleRadius * w * 0.3,
                                        zoneCenter.y + Math.sin(t * 0.7) * circleRadius * h * 0.15,
                                        zoneCenter.z + Math.sin(t) * circleRadius * d * 0.3);
                        localWanderVel = Vec3d.ZERO;
                        lastWanderTime = now;
                        updateWanderWorldVel(entity);
                        return;
                    }

                    inCircle = false;
                }

                Vec3d accel =
                        new Vec3d(
                                (random.nextDouble() - 0.5) * 2.2,
                                (random.nextDouble() - 0.5) * 1.4,
                                (random.nextDouble() - 0.5) * 2.2);
                Vec3d toZone = zoneCenter.subtract(localWander);
                accel = accel.add(toZone.multiply(1.5));
                double centerDistXZ =
                        Math.sqrt(localWander.x * localWander.x + localWander.z * localWander.z);
                double centerDistY = Math.abs(localWander.y - zoneCenter.y);
                double zoneRadiusXZ = w * 0.12;
                double zoneRadiusY = h * 0.1;
                if (centerDistXZ < zoneRadiusXZ && centerDistY < zoneRadiusY) {
                    double angle = random.nextDouble() * Math.PI * 2.0;
                    accel =
                            accel.add(
                                    new Vec3d(
                                            Math.cos(angle) * 1.0,
                                            (random.nextDouble() - 0.5) * 0.6,
                                            Math.sin(angle) * 1.0));
                }

                localWanderVel = localWanderVel.add(accel.multiply(dt * 2.8));
                localWanderVel = localWanderVel.multiply(0.92);
                double maxSpeed = 0.7;
                if (localWanderVel.length() > maxSpeed) {
                    localWanderVel = localWanderVel.normalize().multiply(maxSpeed);
                }

                localWander = localWander.add(localWanderVel.multiply(dt));
                if (localWander.x < minX) {
                    localWander = new Vec3d(minX, localWander.y, localWander.z);
                    localWanderVel =
                            new Vec3d(
                                    Math.abs(localWanderVel.x) * 0.25,
                                    localWanderVel.y,
                                    localWanderVel.z);
                }

                if (localWander.x > maxX) {
                    localWander = new Vec3d(maxX, localWander.y, localWander.z);
                    localWanderVel =
                            new Vec3d(
                                    -Math.abs(localWanderVel.x) * 0.25,
                                    localWanderVel.y,
                                    localWanderVel.z);
                }

                if (localWander.y < margin) {
                    localWander = new Vec3d(localWander.x, margin, localWander.z);
                    localWanderVel =
                            new Vec3d(
                                    localWanderVel.x,
                                    Math.abs(localWanderVel.y) * 0.25,
                                    localWanderVel.z);
                }

                if (localWander.y > maxY) {
                    localWander = new Vec3d(localWander.x, maxY, localWander.z);
                    localWanderVel =
                            new Vec3d(
                                    localWanderVel.x,
                                    -Math.abs(localWanderVel.y) * 0.25,
                                    localWanderVel.z);
                }

                if (localWander.z < minZ) {
                    localWander = new Vec3d(localWander.x, localWander.y, minZ);
                    localWanderVel =
                            new Vec3d(
                                    localWanderVel.x,
                                    localWanderVel.y,
                                    Math.abs(localWanderVel.z) * 0.25);
                }

                if (localWander.z > maxZ) {
                    localWander = new Vec3d(localWander.x, localWander.y, maxZ);
                    localWanderVel =
                            new Vec3d(
                                    localWanderVel.x,
                                    localWanderVel.y,
                                    -Math.abs(localWanderVel.z) * 0.25);
                }

                if (random.nextFloat() < 0.002F && !inDwell) {
                    inDwell = true;
                    dwellEnd = now + 100L + random.nextInt(250);
                    dwellCenter = localWander;
                }

                lastWanderTime = now;
                updateWanderWorldVel(entity);
            }
        }
    }

    private static void updateWanderWorldVel(Entity entity) {
        Vec3d currentWorld = getWanderWorldPoint(entity);
        if (!lastWanderWorld.equals(Vec3d.ZERO)) {
            wanderWorldVel = currentWorld.subtract(lastWanderWorld).multiply(20.0);
        } else {
            wanderWorldVel = Vec3d.ZERO;
        }

        lastWanderWorld = currentWorld;
    }

    private static Vec3d getWanderWorldPoint(Entity entity) {
        Box box = entity.getBoundingBox();
        double cx = (box.minX + box.maxX) / 2.0;
        double cz = (box.minZ + box.maxZ) / 2.0;
        return new Vec3d(cx + localWander.x, box.minY + localWander.y, cz + localWander.z);
    }

    public static Vec3d getWanderWorldVel() {
        return wanderWorldVel;
    }

    public static Vec3d getOrganicPoint(Entity entity) {
        return getOrganicPoint(entity, 0.0F);
    }

    public static Vec3d getOrganicPoint(Entity entity, float tickDelta) {
        if (entity != null && mc.player != null) {
            long now = System.currentTimeMillis();
            Box box = entity.getBoundingBox();
            Vec3d eyes = mc.player.getEyePos();
            double dist = eyes.distanceTo(entity.getEntityPos());
            if (entity != lastTarget) {
                onNewTarget(entity);
            }

            if (targetAcquiredTime == 0L) {
                targetAcquiredTime = now;
            }

            updateTargetVelocity(entity, now);
            updateWander(entity, now);
            updateDepthFocus(now, dist);
            updateHandTremor(now);
            updatePrediction(entity, now);
            if (now - zoneSwitchTime > zoneDuration) {
                pickZone(entity, (float) dist, now);
                zoneSwitchTime = now;
                zoneDuration = 300 + random.nextInt(2800);
            }

            handleErrorState(now, (float) dist);
            Vec3d rawPoint = getWanderWorldPoint(entity);
            rawPoint = rawPoint.add(organicPredictedLead);
            Vec3d perlinOffset = calculatePerlinOffset(now, dist);
            rawPoint = rawPoint.add(perlinOffset);
            Vec3d depthOffset = calculateDepthOffset(box, dist);
            rawPoint = rawPoint.add(depthOffset);
            rawPoint = rawPoint.add(handTremor);
            Vec3d swim = calculateSwim(now, (float) dist);
            Vec3d drift = calculateDrift(now);
            Vec3d err = inError ? errorOffset : Vec3d.ZERO;
            Vec3d targetPoint = rawPoint.add(swim).add(drift).add(err);
            targetPoint = applyAttentionInertia(targetPoint, now);
            targetPoint = clampPointSpeed(targetPoint, (float) dist);
            Vec3d toTarget = targetPoint.subtract(trackedPoint);
            trackedVel = trackedVel.add(toTarget.multiply(0.18F));
            trackedVel = trackedVel.multiply(0.82);
            trackedPoint = trackedPoint.add(trackedVel);
            Vec3d organicOffsetPoint = calculateOrganicOffsetPoint(now, dist, tickDelta);
            Vec3d finalPoint = trackedPoint.add(organicOffsetPoint);
            Vec2f finalRot = getVanillaRotate(finalPoint);
            currentPoint = trackedPoint;
            return organicRotationToPoint(eyes, finalRot.x, finalRot.y, box, dist);
        } else {
            return mc.player != null ? mc.player.getEyePos() : Vec3d.ZERO;
        }
    }

    private static void updateDepthFocus(long now, double dist) {
        if (now - lastDepthUpdate > 300 + random.nextInt(700)) {
            lastDepthUpdate = now;
            float targetDepth = 0.3F + random.nextFloat() * 0.4F;
            depthFocusVel = (targetDepth - depthFocus) * 0.02F;
        }

        depthFocus = depthFocus + depthFocusVel;
        depthFocusVel *= 0.95F;
        depthFocus = MathHelper.clamp(depthFocus, 0.2F, 0.8F);
    }

    private static Vec3d calculateDepthOffset(Box box, double dist) {
        double depthAmt = (depthFocus - 0.5) * 0.08 * (dist / 10.0);
        Vec3d toPlayer =
                mc.player
                        .getEyePos()
                        .subtract(
                                new Vec3d(
                                        (box.minX + box.maxX) / 2.0,
                                        (box.minY + box.maxY) / 2.0,
                                        (box.minZ + box.maxZ) / 2.0))
                        .normalize();
        return toPlayer.multiply(depthAmt);
    }

    private static void updateHandTremor(long now) {
        tremorPhase += 0.15F;
        float tremorAmp = 0.003F;
        handTremor =
                new Vec3d(
                        Math.sin(tremorPhase * 3.7) * Math.cos(tremorPhase * 2.3) * tremorAmp,
                        Math.sin(tremorPhase * 4.1) * Math.sin(tremorPhase * 1.9) * tremorAmp * 0.8,
                        Math.cos(tremorPhase * 2.9) * tremorAmp * 0.5);
    }

    private static Vec3d calculatePerlinOffset(long now, double dist) {
        double scale = 0.3 + Math.min(dist / 20.0, 0.5);
        double t = now / 1000.0;
        double px = perlinNoise(t * scale, 50.0, 100.0) * 0.02;
        double py = perlinNoise(100.0, t * scale + 50.0, 200.0) * 0.015;
        double pz = perlinNoise(200.0, 300.0, t * scale + 100.0) * 0.02;
        return new Vec3d(px, py, pz);
    }

    private static void updatePrediction(Entity entity, long now) {
        if (organicLastTrackTime == 0L) {
            organicLastEntityX = entity.getX();
            organicLastEntityY = entity.getY();
            organicLastEntityZ = entity.getZ();
            organicLastTrackTime = now;
            predictedTargetPos = entity.getEntityPos();
        } else {
            long dt = now - organicLastTrackTime;
            if (dt > 40L && dt < 400L) {
                double dx = entity.getX() - organicLastEntityX;
                double dy = entity.getY() - organicLastEntityY;
                double dz = entity.getZ() - organicLastEntityZ;
                double factor = MathHelper.clamp(90.0 / dt, 0.8, 3.0);
                organicPredictedLead =
                        new Vec3d(dx * factor * 0.5, dy * factor * 0.3, dz * factor * 0.5);
                Vec3d predictedNow = predictedTargetPos.add(new Vec3d(dx, dy, dz).multiply(factor));
                predictionError = entity.getEntityPos().subtract(predictedNow).multiply(0.3);
                predictedTargetPos = entity.getEntityPos();
            } else {
                organicPredictedLead = organicPredictedLead.multiply(0.6);
                predictionError = predictionError.multiply(0.7);
            }

            organicLastEntityX = entity.getX();
            organicLastEntityY = entity.getY();
            organicLastEntityZ = entity.getZ();
            organicLastTrackTime = now;
        }
    }

    private static Vec3d calculateOrganicOffsetPoint(long now, double dist, float tickDelta) {
        float t = (float) now / 1000.0F;
        float amp = dist < 1.8 ? 0.015F : (dist < 3.5 ? 0.025F : 0.04F);
        double wanderSpeed = wanderWorldVel.length();
        float wanderDamp = MathHelper.clamp((float) (1.0 - wanderSpeed * 2.0), 0.3F, 1.0F);
        amp *= wanderDamp;
        long timeOnTarget = now - targetAcquiredTime;
        float fatigue = MathHelper.clamp((float) timeOnTarget / 8000.0F, 0.0F, 0.35F);
        amp *= 1.0F + fatigue;
        double ox = Math.sin(t * 0.618) * Math.cos(t * 0.414) * amp;
        double oy = Math.sin(t * 0.314) * amp * 0.6;
        double oz = Math.cos(t * 0.272) * Math.sin(t * 0.523) * amp;
        float microT = ((float) now + tickDelta * 50.0F) / 77.0F;
        ox += Math.sin(microT * 6.7) * Math.cos(microT * 5.3) * amp * 0.15;
        oy += Math.sin(microT * 7.1) * Math.sin(microT * 4.9) * amp * 0.12;
        if (!organicInSaccade && organicRandom.nextFloat() < 0.005F) {
            organicInSaccade = true;
            organicSaccadeStart = now;
            organicSaccadeEnd = now + 30L + organicRandom.nextInt(80);
            organicSaccadeFrom = organicSmoothOffset;
            float sacAmp = 0.02F + organicRandom.nextFloat() * 0.035F;
            float sacAngle = organicRandom.nextFloat() * (float) (Math.PI * 2);
            organicSaccadeTo =
                    new Vec2f(
                            organicSaccadeFrom.x + (float) Math.cos(sacAngle) * sacAmp,
                            organicSaccadeFrom.y + (float) Math.sin(sacAngle) * sacAmp * 0.72F);
        }

        Vec2f sacOffset = applyOrganicSaccade(now, Vec2f.ZERO);
        ox += sacOffset.x;
        oy += sacOffset.y;
        return new Vec3d(ox, oy, oz);
    }

    private static Vec2f applyOrganicSaccade(long now, Vec2f offset) {
        if (!organicInSaccade) {
            return offset;
        } else if (now > organicSaccadeEnd) {
            organicInSaccade = false;
            return offset;
        } else {
            float dur = (float) (organicSaccadeEnd - organicSaccadeStart);
            float prog = MathHelper.clamp((float) (now - organicSaccadeStart) / dur, 0.0F, 1.0F);
            float ease = 1.0F - (float) Math.pow(1.0 - prog, 3.0);
            return new Vec2f(
                    organicSaccadeFrom.x + (organicSaccadeTo.x - organicSaccadeFrom.x) * ease,
                    organicSaccadeFrom.y + (organicSaccadeTo.y - organicSaccadeFrom.y) * ease);
        }
    }

    private static Vec3d organicRotationToPoint(
            Vec3d eyes, float yaw, float pitch, Box box, double dist) {
        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);
        double dirX = -Math.sin(yawRad) * Math.cos(pitchRad);
        double dirY = -Math.sin(pitchRad);
        double dirZ = Math.cos(yawRad) * Math.cos(pitchRad);
        Vec3d dir = new Vec3d(dirX, dirY, dirZ);
        double reach = dist + box.getLengthX() + box.getLengthY() + box.getLengthZ() + 3.0;
        Optional<Vec3d> hit = box.raycast(eyes, eyes.add(dir.multiply(reach)));
        if (hit.isPresent()) {
            Vec3d p = hit.get();
            double m = 0.05;
            return new Vec3d(
                    MathHelper.clamp(p.x, box.minX + m, box.maxX - m),
                    MathHelper.clamp(p.y, box.minY + m, box.maxY - m),
                    MathHelper.clamp(p.z, box.minZ + m, box.maxZ - m));
        } else {
            return new Vec3d(
                    MathHelper.clamp(eyes.x, box.minX, box.maxX),
                    MathHelper.clamp(eyes.y, box.minY, box.maxY),
                    MathHelper.clamp(eyes.z, box.minZ, box.maxZ));
        }
    }

    private static double perlinNoise(double x, double y, double z) {
        int X = (int) Math.floor(x) & 0xFF;
        int Y = (int) Math.floor(y) & 0xFF;
        int Z = (int) Math.floor(z) & 0xFF;
        x -= Math.floor(x);
        y -= Math.floor(y);
        z -= Math.floor(z);
        double u = fade(x);
        double v = fade(y);
        double w = fade(z);
        int A = p[X] + Y;
        int AA = p[A] + Z;
        int AB = p[A + 1] + Z;
        int B = p[X + 1] + Y;
        int BA = p[B] + Z;
        int BB = p[B + 1] + Z;
        return lerp(
                w,
                lerp(
                        v,
                        lerp(u, grad(p[AA], x, y, z), grad(p[BA], x - 1.0, y, z)),
                        lerp(u, grad(p[AB], x, y - 1.0, z), grad(p[BB], x - 1.0, y - 1.0, z))),
                lerp(
                        v,
                        lerp(
                                u,
                                grad(p[AA + 1], x, y, z - 1.0),
                                grad(p[BA + 1], x - 1.0, y, z - 1.0)),
                        lerp(
                                u,
                                grad(p[AB + 1], x, y - 1.0, z - 1.0),
                                grad(p[BB + 1], x - 1.0, y - 1.0, z - 1.0))));
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double grad(int hash, double x, double y, double z) {
        int h = hash & 15;
        double u = h < 8 ? x : y;
        double v = h < 4 ? y : (h != 12 && h != 14 ? z : x);
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    public static Vec3d getBestVector3dOnEntityBox(Entity entity, boolean alwaysMultipoints) {
        if (entity == null) {
            return mc.player.getEyePos();
        } else {
            Box aabb = entity.getBoundingBox();
            double[] whh =
                    new double[] {
                        entity.getWidth(), entity.getHeight(), entity.getHeight() / 1.05F
                    };
            double[] xyz = new double[] {entity.getX(), entity.getY(), entity.getZ()};
            if (aabb != null) {
                whh =
                        new double[] {
                            aabb.maxX - aabb.minX,
                            aabb.maxY - aabb.minY,
                            (aabb.maxY - aabb.minY) / 1.1F
                        };
                xyz = new double[] {aabb.minX + whh[0] / 2.0, aabb.minY, aabb.minZ + whh[0] / 2.0};
            }

            double[] diffs =
                    new double[] {
                        mc.player.getY() - xyz[1], getDistanceXZ(mc.player, xyz[0], xyz[2])
                    };
            double ddtn =
                    clamp(
                            Easings.QUART_OUT.ease(
                                    (diffs[1] - whh[0] / 2.0) / (5.0 + whh[0] / 2.0)),
                            0.1,
                            0.95);
            double pca = clamp(ddtn * ddtn, 0.0, 1.0);
            double pitchPointHeight =
                    clamp(
                            whh[2] / 2.0 * pca + whh[2] / 2.0 * clamp(diffs[0] + pca, 0.0, 1.0),
                            0.0,
                            whh[2]);
            Vec3d defaultVec = new Vec3d(xyz[0], xyz[1] + pitchPointHeight, xyz[2]);
            if (!alwaysMultipoints && !seenOnceVector3d(mc.player, defaultVec)) {
                defaultVec = defaultVec.add(0.0, -pitchPointHeight / 2.0, 0.0);
            }

            if (!(whh[1] <= 1.0)
                    && (alwaysMultipoints || !seenOnceVector3d(mc.player, defaultVec))) {
                List<Vec3d> normalVecs = entityBoxVec3dsAlternate(entity, aabb);
                float factorDown =
                        1.0F - (float) Math.max(Math.min((diffs[1] - 2.0) / 3.0, 1.0), 0.0);
                Vec3d toSortVec =
                        new Vec3d(
                                mc.player.getX(),
                                mc.player.getY()
                                        + 0.6F
                                        + lerp(
                                                pitchPointHeight,
                                                pitchPointHeight / 2.5,
                                                (double) factorDown),
                                mc.player.getZ());
                if (normalVecs != null && normalVecs.size() > 1) {
                    normalVecs.sort(
                            Comparator.comparing(
                                    vec3 -> getDistanceAtVec3dToVec3d(toSortVec, vec3)));
                }

                return normalVecs != null && normalVecs.size() > 0 ? normalVecs.get(0) : defaultVec;
            } else {
                return defaultVec;
            }
        }
    }

    public static Vec3d getBestVector3dOnEntityBox(Entity entity) {
        return getBestVector3dOnEntityBox(
                entity,
                mc.player.getEntityPos().distanceTo(entity.getEntityPos())
                        > entity.getWidth() * 1.37F);
    }

    public static Vec3d getBestVector3dOnEntityBox(Box aabb) {
        return getBestVector3dOnEntityBox(aabb, true, false);
    }

    public static Vec3d getBestVector3dOnEntityBox(Box aabb, boolean alwaysMultipoints) {
        return getBestVector3dOnEntityBox(aabb, alwaysMultipoints, false);
    }

    public static Vec3d getBestVector3dOnEntityBox(
            Box aabb, boolean alwaysMultipoints, boolean animate) {
        if (aabb == null) {
            return mc.player.getEyePos();
        } else {
            double[] whh =
                    new double[] {
                        aabb.maxX - aabb.minX, aabb.maxY - aabb.minY, (aabb.maxY - aabb.minY) / 1.1F
                    };
            double[] xyz =
                    new double[] {aabb.minX + whh[0] / 2.0, aabb.minY, aabb.minZ + whh[0] / 2.0};
            double[] diffs =
                    new double[] {
                        mc.player.getY() - xyz[1], getDistanceXZ(mc.player, xyz[0], xyz[2])
                    };
            double ddtn =
                    clamp(
                            Easings.QUART_OUT.ease(
                                    (diffs[1] - whh[0] / 2.0) / (5.0 + whh[0] / 2.0)),
                            0.1,
                            0.95);
            double pca = clamp(ddtn * ddtn, 0.0, 1.0);
            double pitchPointHeight =
                    clamp(
                            whh[2] / 2.0 * pca + whh[2] / 2.0 * clamp(diffs[0] + pca, 0.0, 1.0),
                            0.0,
                            whh[2]);
            Vec3d defaultVec = new Vec3d(xyz[0], xyz[1] + pitchPointHeight, xyz[2]);
            if (!alwaysMultipoints && !seenOnceVector3d(mc.player, defaultVec)) {
                defaultVec = defaultVec.add(0.0, -pitchPointHeight / 2.0, 0.0);
            }

            if (!(whh[1] <= 1.0)
                    && (alwaysMultipoints || !seenOnceVector3d(mc.player, defaultVec))) {
                List<Vec3d> normalVecs = entityBoxVec3dsAlternate(aabb);
                float factorDown =
                        1.0F - (float) Math.max(Math.min((diffs[1] - 2.0) / 3.0, 1.0), 0.0);
                Vec3d toSortVec =
                        new Vec3d(
                                mc.player.getX(),
                                mc.player.getY()
                                        + 0.6F
                                        + lerp(
                                                pitchPointHeight,
                                                pitchPointHeight / 2.5,
                                                (double) factorDown),
                                mc.player.getZ());
                if (normalVecs != null && normalVecs.size() > 1) {
                    normalVecs.sort(
                            Comparator.comparing(
                                    vec3 -> getDistanceAtVec3dToVec3d(toSortVec, vec3)));
                }

                if (animate && normalVecs != null && !normalVecs.isEmpty()) {
                    gridAnimTicks++;
                    if (gridAnimTicks >= 3) {
                        gridAnimTicks = 0;
                        gridAnimIndex = (gridAnimIndex + 1) % normalVecs.size();
                    }

                    return normalVecs.get(gridAnimIndex);
                } else {
                    return normalVecs != null && normalVecs.size() > 0
                            ? normalVecs.get(0)
                            : defaultVec;
                }
            } else {
                return defaultVec;
            }
        }
    }

    public static Vec2f getBestRotateVector2fOnEntityBox(Entity entity, boolean alwaysMultipoints) {
        Vec3d vec = getBestVector3dOnEntityBox(entity, alwaysMultipoints);
        return getVanillaRotate(vec);
    }

    public static Vec2f getBestRotateVector2fOnEntityBox(Entity entity) {
        return getBestRotateVector2fOnEntityBox(entity, true);
    }

    public static Vec3d getClosestRotationPoint(Entity entity, boolean visibilityCheck) {
        if (entity != null && mc.player != null) {
            List<Vec3d> candidates = entityBoxVec3dsAlternate(entity, entity.getBoundingBox());
            if (candidates != null && !candidates.isEmpty()) {
                float currentYaw = mc.player.getYaw();
                float currentPitch = mc.player.getPitch();
                Vec3d bestPoint = null;
                double bestAngle = Double.MAX_VALUE;

                for (Vec3d point : candidates) {
                    if (!visibilityCheck || seenOnceVector3d(mc.player, point)) {
                        Vec2f rot = getVanillaRotate(point);
                        float yawDiff = Math.abs(MathHelper.wrapDegrees(rot.x - currentYaw));
                        float pitchDiff = Math.abs(MathHelper.wrapDegrees(rot.y - currentPitch));
                        double angleDist = Math.hypot(yawDiff, pitchDiff);
                        if (angleDist < bestAngle) {
                            bestAngle = angleDist;
                            bestPoint = point;
                        }
                    }
                }

                return bestPoint != null ? bestPoint : closestPoint(entity);
            } else {
                return closestPoint(entity);
            }
        } else {
            return mc.player != null ? mc.player.getEyePos() : Vec3d.ZERO;
        }
    }

    public static Vec3d getClosestRotationPoint(Entity entity) {
        return getClosestRotationPoint(entity, true);
    }

    public static Vec3d closestPoint(Entity entity) {
        if (entity == null) {
            return Vec3d.ZERO;
        } else {
            Vec3d playerEyes = mc.player.getEyePos();
            Box box = entity.getBoundingBox();
            double closestX = MathHelper.clamp(playerEyes.x, box.minX, box.maxX);
            double closestY = MathHelper.clamp(playerEyes.y, box.minY, box.maxY);
            double closestZ = MathHelper.clamp(playerEyes.z, box.minZ, box.maxZ);
            return new Vec3d(closestX, closestY, closestZ);
        }
    }

    public static Vec3d smartRandomPoint(
            Entity entity, boolean alwaysMultipoints, int pointCount, float switchDelayMs) {
        if (entity == null) {
            return mc.player.getEyePos();
        } else {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastUpdateTime > 1000L || cachedOffsets.isEmpty()) {
                generateSmartPointsV2(entity, pointCount, alwaysMultipoints);
                currentPointIndex = 0;
                lastUpdateTime = currentTime;
                lastSwitchTime = currentTime;
            }

            if ((float) (currentTime - lastSwitchTime) > switchDelayMs) {
                currentPointIndex = selectNextBestPoint(entity);
                lastSwitchTime = currentTime;
            }

            if (cachedOffsets.isEmpty()) {
                return getBestVector3dOnEntityBox(entity, alwaysMultipoints);
            } else {
                Vec3d entityPos = entity.getEntityPos();
                Vec3d selectedOffset = cachedOffsets.get(currentPointIndex);
                double tremor = 0.005;
                long tremorPhase = currentTime / 16L;
                double tremorX = Math.sin(tremorPhase * 0.8) * tremor;
                double tremorY = Math.cos(tremorPhase * 0.6) * tremor * 0.8;
                double tremorZ = Math.sin(tremorPhase * 0.9) * tremor;
                return entityPos.add(selectedOffset).add(tremorX, tremorY, tremorZ);
            }
        }
    }

    public static Vec3d smartRandomPoint(Entity entity) {
        return smartRandomPoint(
                entity,
                mc.player.getEntityPos().distanceTo(entity.getEntityPos())
                        > entity.getWidth() * 1.37F,
                75,
                300.0F);
    }

    public static Vec3d getMultipoint(Entity target, double distance) {
        float minMotionXZ = 0.005F;
        float maxMotionXZ = 0.015F;
        float minMotionY = 0.0015F;
        float maxMotionY = 0.015F;
        double lenghtX = target.getBoundingBox().getLengthX();
        double lenghtY = target.getBoundingBox().getLengthY();
        double lenghtZ = target.getBoundingBox().getLengthZ();
        if (rotationMotion.equals(Vec3d.ZERO)) {
            rotationMotion =
                    new Vec3d(
                            random.nextFloat() * 0.04F - 0.02F,
                            random.nextFloat() * 0.04F - 0.02F,
                            random.nextFloat() * 0.04F - 0.02F);
        }

        if (rotationPoint.equals(Vec3d.ZERO)) {
            rotationPoint = new Vec3d(0.0, lenghtY * 0.5, 0.0);
        }

        rotationPoint = rotationPoint.add(rotationMotion);
        double safeX = (lenghtX - 0.1) / 2.0;
        double safeZ = (lenghtZ - 0.1) / 2.0;
        if (rotationPoint.x >= safeX) {
            rotationMotion =
                    new Vec3d(
                            -(random.nextFloat() * (maxMotionXZ - minMotionXZ) + minMotionXZ),
                            rotationMotion.y,
                            rotationMotion.z);
        } else if (rotationPoint.x <= -safeX) {
            rotationMotion =
                    new Vec3d(
                            random.nextFloat() * (maxMotionXZ - minMotionXZ) + minMotionXZ,
                            rotationMotion.y,
                            rotationMotion.z);
        }

        if (rotationPoint.y >= lenghtY * 0.75) {
            rotationMotion =
                    new Vec3d(
                            rotationMotion.x,
                            -(random.nextFloat() * (maxMotionY - minMotionY) + minMotionY),
                            rotationMotion.z);
        } else if (rotationPoint.y <= lenghtY * 0.3) {
            rotationMotion =
                    new Vec3d(
                            rotationMotion.x,
                            random.nextFloat() * (maxMotionY - minMotionY) + minMotionY,
                            rotationMotion.z);
        }

        if (rotationPoint.z >= safeZ) {
            rotationMotion =
                    new Vec3d(
                            rotationMotion.x,
                            rotationMotion.y,
                            -(random.nextFloat() * (maxMotionXZ - minMotionXZ) + minMotionXZ));
        } else if (rotationPoint.z <= -safeZ) {
            rotationMotion =
                    new Vec3d(
                            rotationMotion.x,
                            rotationMotion.y,
                            random.nextFloat() * (maxMotionXZ - minMotionXZ) + minMotionXZ);
        }

        rotationPoint.add(
                random.nextFloat() * 0.1F - 0.05F, 0.0, random.nextFloat() * 0.1F - 0.05F);
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d lookVec = mc.player.getRotationVector();
        if (!rayTraceToBox(eyePos, lookVec, distance, target.getBoundingBox())) {
            float halfBox = (float) (lenghtX / 2.0) * 0.8F;

            for (float x1 = -halfBox; x1 <= halfBox; x1 += 0.1F) {
                for (float z1 = -halfBox; z1 <= halfBox; z1 += 0.1F) {
                    for (float y1 = (float) (lenghtY * 0.9); y1 >= lenghtY * 0.3; y1 -= 0.1F) {
                        Vec3d v1 =
                                new Vec3d(
                                        target.getX() + x1, target.getY() + y1, target.getZ() + z1);
                        Vec2f rot = getVanillaRotate(v1);
                        float yawRad = (float) Math.toRadians(rot.x);
                        float pitchRad = (float) Math.toRadians(rot.y);
                        double x = -Math.sin(yawRad) * Math.cos(pitchRad);
                        double y = -Math.sin(pitchRad);
                        double z = Math.cos(yawRad) * Math.cos(pitchRad);
                        Vec3d direction = new Vec3d(x, y, z);
                        if (rayTraceToBox(eyePos, direction, distance, target.getBoundingBox())) {
                            rotationPoint = new Vec3d(x1, y1, z1);
                            return target.getEntityPos().add(rotationPoint);
                        }
                    }
                }
            }
        }

        return target.getEntityPos().add(rotationPoint);
    }

    private static int selectNextBestPoint(Entity entity) {
        if (cachedOffsets.size() <= 1) {
            return 0;
        } else {
            return random.nextFloat() < 0.7F
                    ? (currentPointIndex + 1) % cachedOffsets.size()
                    : random.nextInt(Math.min(3, cachedOffsets.size()));
        }
    }

    private static void generateSmartPointsV2(
            Entity entity, int pointCount, boolean alwaysMultipoints) {
        cachedOffsets.clear();
        Box box = entity.getBoundingBox();
        double width = box.maxX - box.minX;
        double height = box.maxY - box.minY;
        double depth = box.maxZ - box.minZ;
        Vec3d playerEyes = mc.player.getEyePos();
        List<UBoxPoints.TargetZone> zones = new ArrayList<>();
        double headHeight = 0.85;
        zones.add(new UBoxPoints.TargetZone(0.3, headHeight, 0.3, 1.0F));
        zones.add(new UBoxPoints.TargetZone(0.5, headHeight, 0.5, 0.8F));
        zones.add(new UBoxPoints.TargetZone(0.3, 0.6, 0.4, 1.2F));
        zones.add(new UBoxPoints.TargetZone(0.5, 0.55, 0.5, 1.0F));
        zones.add(new UBoxPoints.TargetZone(0.3, 0.2, 0.3, 0.6F));
        List<UBoxPoints.WeightedPoint> candidates = new ArrayList<>();

        for (UBoxPoints.TargetZone zone : zones) {
            int pointsForZone = (int) (pointCount * zone.weight / 3.5F);
            pointsForZone = Math.max(2, pointsForZone);

            for (int i = 0; i < pointsForZone; i++) {
                double offsetX =
                        (random.nextGaussian() * 0.15 + zone.xOffset) * width - width / 2.0;
                double offsetY = (random.nextGaussian() * 0.1 + zone.yOffset) * height;
                double offsetZ =
                        (random.nextGaussian() * 0.15 + zone.zOffset) * depth - depth / 2.0;
                Vec3d absolutePoint =
                        new Vec3d(
                                box.minX + width / 2.0 + offsetX,
                                box.minY + offsetY,
                                box.minZ + depth / 2.0 + offsetZ);
                if (alwaysMultipoints || seenOnceVector3d(mc.player, absolutePoint)) {
                    float score =
                            calculatePointScore(absolutePoint, playerEyes, entity, zone.weight);
                    score += random.nextFloat() * 0.1F;
                    candidates.add(
                            new UBoxPoints.WeightedPoint(
                                    absolutePoint.subtract(entity.getEntityPos()), score));
                }
            }
        }

        if (candidates.size() < 3) {
            Vec3d bestVec = getBestVector3dOnEntityBox(entity, alwaysMultipoints);
            candidates.add(
                    new UBoxPoints.WeightedPoint(bestVec.subtract(entity.getEntityPos()), 0.5F));
        }

        candidates.sort((a, b) -> Float.compare(b.score, a.score));
        int takeCount = Math.min(pointCount, candidates.size());

        for (int ix = 0; ix < takeCount; ix++) {
            cachedOffsets.add(candidates.get(ix).offset);
        }

        if (cachedOffsets.size() > 3) {
            Collections.shuffle(cachedOffsets.subList(3, cachedOffsets.size()), random);
        }
    }

    private static float calculatePointScore(
            Vec3d point, Vec3d playerEyes, Entity entity, float baseWeight) {
        float score = baseWeight * 10.0F;
        Vec2f currentRot = new Vec2f(mc.player.getYaw(), mc.player.getPitch());
        Vec2f targetRot = getVanillaRotate(point);
        float yawDiff = Math.abs(MathHelper.wrapDegrees(targetRot.x - currentRot.x));
        float pitchDiff = Math.abs(targetRot.y - currentRot.y);
        float angleDiff = (yawDiff + pitchDiff) / 2.0F;
        float aimPenalty = angleDiff / 180.0F * (angleDiff / 180.0F) * 5.0F;
        score -= aimPenalty;
        double dist = playerEyes.distanceTo(point);
        score = (float) (score - dist / 10.0);
        Vec3d center = entity.getEntityPos().add(0.0, entity.getHeight() / 2.0F, 0.0);
        double distToCenter = point.distanceTo(center);
        score = (float) (score - distToCenter * 2.0);
        double relativeHeight = (point.y - entity.getY()) / entity.getHeight();
        if (relativeHeight > 0.7 && relativeHeight < 0.95) {
            score += 2.0F;
        }

        HitResult ray = traceBlock(playerEyes, point, ShapeType.COLLIDER, FluidHandling.NONE);
        if (ray.getType() == Type.BLOCK) {
            score -= 10.0F;
        }

        return Math.max(0.1F, score);
    }

    public static Vec2f getVanillaRotate(Vec3d vec) {
        Vec3d eyesPos = mc.player.getEyePos();
        Vec3d rot = vec.add(-eyesPos.x, -eyesPos.y, -eyesPos.z);
        double xzD = MathHelper.sqrt((float) (rot.x * rot.x + rot.z * rot.z));
        float yaw = (float) (Math.atan2(rot.z, rot.x) * 180.0 / Math.PI - 90.0);
        float pitch = (float) Math.toDegrees(-Math.atan2(rot.y, xzD));
        return new Vec2f(yaw, pitch);
    }

    public static HitResult traceBlock(
            Vec3d startVec, Vec3d endVec, ShapeType blockMode, FluidHandling fluidMode) {
        return mc.world.raycast(
                new RaycastContext(startVec, endVec, blockMode, fluidMode, mc.player));
    }

    private static double getDistanceXZ(ClientPlayerEntity self, double x, double z) {
        double d0 = self.getX() - x;
        double d1 = self.getZ() - z;
        return MathHelper.sqrt((float) (d0 * d0 + d1 * d1));
    }

    private static boolean seenOnce3(ClientPlayerEntity self, double x, double y, double z) {
        Vec3d vector3d1 = new Vec3d(x, y, z);
        return mc.world != null
                && traceBlock(self.getEyePos(), vector3d1, ShapeType.COLLIDER, FluidHandling.NONE)
                                .getType()
                        != Type.BLOCK;
    }

    public static boolean seenOnceVector3d(ClientPlayerEntity self, Vec3d vec) {
        Vec3d vector3d = new Vec3d(self.getX(), self.getEyeY(), self.getZ());
        return mc.world != null
                && traceBlock(vector3d, vec, ShapeType.COLLIDER, FluidHandling.NONE).getType()
                        != Type.BLOCK;
    }

    private static boolean localSeen(ClientPlayerEntity selfEntity, Vec3d xyz, float scale) {
        return scale == 0.0F
                ? seenOnce3(selfEntity, xyz.x, xyz.y, xyz.z)
                : seenOnce3(selfEntity, xyz.x, xyz.y, xyz.z)
                        && seenOnce3(selfEntity, xyz.x, xyz.y + scale, xyz.z)
                        && seenOnce3(selfEntity, xyz.x, xyz.y - scale, xyz.z)
                        && seenOnce3(selfEntity, xyz.x + scale, xyz.y, xyz.z)
                        && seenOnce3(selfEntity, xyz.x - scale, xyz.y, xyz.z)
                        && seenOnce3(selfEntity, xyz.x, xyz.y, xyz.z + scale)
                        && seenOnce3(selfEntity, xyz.x, xyz.y, xyz.z - scale);
    }

    public static List<Vec3d> entityBoxVec3dsAlternates(Entity entity) {
        return entityBoxVec3dsAlternate(entity, entity.getBoundingBox());
    }

    public static List<Vec3d> entityBoxVec3dsAlternate(Entity entity, Box aabb) {
        if (entity == null) {
            return null;
        } else {
            List<Vec3d> vecs = new ArrayList<>();
            double offsetXYZ = 0.02F;
            int maxPointsCountXZ = 14;
            int minPointsCountXZ = 5;
            int maxPointsCountY = 27;
            int minPointsCountY = 9;
            double[] whh =
                    new double[] {
                        entity.getWidth() - offsetXYZ * 2.0,
                        entity.getHeight() - offsetXYZ * 2.0,
                        (entity.getHeight() - offsetXYZ * 2.0) / 1.05
                    };
            double[] xyz = new double[] {entity.getX(), entity.getY(), entity.getZ()};
            double[] var10000 =
                    new double[] {xyz[0] + whh[0] / 2.0, xyz[1] + whh[1], xyz[2] + whh[0] / 2.0};
            var10000 = new double[] {xyz[0] - whh[0] / 2.0, xyz[1], xyz[2] - whh[0] / 2.0};
            double[] xyz1x;
            double[] xyz2;
            if (aabb != null) {
                aabb = aabb.contract(offsetXYZ);
                whh =
                        new double[] {
                            aabb.maxX - aabb.minX,
                            aabb.maxY - aabb.minY,
                            (aabb.maxY - aabb.minY) / 1.05
                        };
                xyz = new double[] {aabb.minX + whh[0] / 2.0, aabb.minY, aabb.minZ + whh[0] / 2.0};
                xyz1x = new double[] {aabb.minX, aabb.minY, aabb.minZ};
                xyz2 = new double[] {aabb.maxX, aabb.maxY, aabb.maxZ};
            } else {
                xyz2 = new double[] {xyz[0] + whh[0] / 2.0, xyz[1] + whh[1], xyz[2] + whh[0] / 2.0};
                xyz1x = new double[] {xyz[0] - whh[0] / 2.0, xyz[1], xyz[2] - whh[0] / 2.0};
            }

            float sqrtWHH0CubeD2 =
                    (float) Math.sqrt(whh[0] * whh[0] + whh[0] * whh[0] + whh[0] * whh[0]) / 2.0F;
            ClientPlayerEntity me = mc.player;
            if (me == null) {
                return null;
            } else {
                Vec3d mePos = new Vec3d(me.getX(), me.getY(), me.getZ());
                float factorCount =
                        (1.0F
                                        - Math.min(
                                                (float)
                                                                mePos.distanceTo(
                                                                        new Vec3d(
                                                                                xyz[0], xyz[1],
                                                                                xyz[2]))
                                                        / 5.0F,
                                                1.0F))
                                * Math.min(
                                        (float)
                                                        mePos.distanceTo(
                                                                new Vec3d(
                                                                        xyz[0], me.getY(), xyz[2]))
                                                / 0.6F,
                                        1.0F);
                int pointsCountXZ = lerp(minPointsCountXZ, maxPointsCountXZ, factorCount);
                int pointsCountY = lerp(minPointsCountY, maxPointsCountY, factorCount);
                float scaleSeenCheck = 0.0F;
                double mePosX = me.getX();
                double mePosY = me.getY();
                double mePosZ = me.getZ();
                double eyeOffset = -me.getEyeHeight(EntityPose.STANDING);

                for (int xsI = 0; xsI < pointsCountXZ; xsI++) {
                    boolean edgeX = xsI == 0 || xsI == pointsCountXZ - 1;
                    double xs =
                            lerp(xyz1x[0], xyz2[0], (double) ((float) xsI / (pointsCountXZ - 1)));

                    for (int zsI = 0; zsI < pointsCountXZ; zsI++) {
                        boolean edgeZ = zsI == 0 || zsI == pointsCountXZ - 1;
                        double zs =
                                lerp(
                                        xyz1x[2],
                                        xyz2[2],
                                        (double) ((float) zsI / (pointsCountXZ - 1)));

                        for (int ysI = 0; ysI < pointsCountY; ysI++) {
                            boolean edgeY = ysI == 0 || ysI == pointsCountY - 1;
                            double ys =
                                    lerp(
                                            xyz1x[1],
                                            xyz2[1],
                                            (double) ((float) ysI / (pointsCountY - 1)));
                            if (!edgeX && !edgeZ && !edgeY) {
                                double dx = xs - mePosX;
                                double dy = ys + eyeOffset - mePosY;
                                double dz = zs - mePosZ;
                                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                                if (dist >= sqrtWHH0CubeD2) {
                                    continue;
                                }
                            }

                            Vec3d vec = new Vec3d(xs, ys, zs);
                            if (localSeen(me, vec, scaleSeenCheck)) {
                                vecs.add(vec);
                            }
                        }
                    }
                }

                return vecs;
            }
        }
    }

    public static List<Vec3d> entityBoxVec3dsAlternate(Box aabb) {
        if (aabb == null) {
            return null;
        } else {
            List<Vec3d> vecs = new ArrayList<>();
            double offsetXYZ = 0.02F;
            int maxPointsCountXZ = 14;
            int minPointsCountXZ = 5;
            int maxPointsCountY = 27;
            int minPointsCountY = 9;
            aabb = aabb.contract(offsetXYZ);
            double[] whh =
                    new double[] {
                        aabb.maxX - aabb.minX, aabb.maxY - aabb.minY, (aabb.maxY - aabb.minY) / 1.05
                    };
            double[] xyz =
                    new double[] {aabb.minX + whh[0] / 2.0, aabb.minY, aabb.minZ + whh[0] / 2.0};
            double[] xyz1 = new double[] {aabb.minX, aabb.minY, aabb.minZ};
            double[] xyz2 = new double[] {aabb.maxX, aabb.maxY, aabb.maxZ};
            float sqrtWHH0CubeD2 =
                    (float) Math.sqrt(whh[0] * whh[0] + whh[0] * whh[0] + whh[0] * whh[0]) / 2.0F;
            ClientPlayerEntity me = mc.player;
            if (me == null) {
                return null;
            } else {
                Vec3d mePos = new Vec3d(me.getX(), me.getY(), me.getZ());
                float factorCount =
                        (1.0F
                                        - Math.min(
                                                (float)
                                                                mePos.distanceTo(
                                                                        new Vec3d(
                                                                                xyz[0], xyz[1],
                                                                                xyz[2]))
                                                        / 5.0F,
                                                1.0F))
                                * Math.min(
                                        (float)
                                                        mePos.distanceTo(
                                                                new Vec3d(
                                                                        xyz[0], me.getY(), xyz[2]))
                                                / 0.6F,
                                        1.0F);
                int pointsCountXZ = lerp(minPointsCountXZ, maxPointsCountXZ, factorCount);
                int pointsCountY = lerp(minPointsCountY, maxPointsCountY, factorCount);
                float scaleSeenCheck = 0.0F;
                double mePosX = me.getX();
                double mePosY = me.getY();
                double mePosZ = me.getZ();
                double eyeOffset = -me.getEyeHeight(EntityPose.STANDING);

                for (int xsI = 0; xsI < pointsCountXZ; xsI++) {
                    boolean edgeX = xsI == 0 || xsI == pointsCountXZ - 1;
                    double xs =
                            lerp(xyz1[0], xyz2[0], (double) ((float) xsI / (pointsCountXZ - 1)));

                    for (int zsI = 0; zsI < pointsCountXZ; zsI++) {
                        boolean edgeZ = zsI == 0 || zsI == pointsCountXZ - 1;
                        double zs =
                                lerp(
                                        xyz1[2],
                                        xyz2[2],
                                        (double) ((float) zsI / (pointsCountXZ - 1)));

                        for (int ysI = 0; ysI < pointsCountY; ysI++) {
                            boolean edgeY = ysI == 0 || ysI == pointsCountY - 1;
                            double ys =
                                    lerp(
                                            xyz1[1],
                                            xyz2[1],
                                            (double) ((float) ysI / (pointsCountY - 1)));
                            if (!edgeX && !edgeZ && !edgeY) {
                                double dx = xs - mePosX;
                                double dy = ys + eyeOffset - mePosY;
                                double dz = zs - mePosZ;
                                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                                if (dist >= sqrtWHH0CubeD2) {
                                    continue;
                                }
                            }

                            Vec3d vec = new Vec3d(xs, ys, zs);
                            if (localSeen(me, vec, scaleSeenCheck)) {
                                vecs.add(vec);
                            }
                        }
                    }
                }

                return vecs;
            }
        }
    }

    private static double getDistanceAtVec3dToVec3d(Vec3d first, Vec3d second) {
        double xDiff;
        double yDiff;
        double zDiff;
        return Math.sqrt(
                (xDiff = first.x - second.x) * xDiff
                        + (yDiff = first.y - second.y) * yDiff
                        + (zDiff = first.z - second.z) * zDiff);
    }

    private static boolean rayTraceToBox(Vec3d start, Vec3d direction, double distance, Box box) {
        Vec3d end = start.add(direction.multiply(distance));
        return box.raycast(start, end).isPresent();
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(max, Math.max(value, min));
    }

    public static float clamp(float value, float min, float max) {
        return Math.min(max, Math.max(value, min));
    }

    public static double clamp(double value, double min, double max) {
        return Math.min(max, Math.max(value, min));
    }

    public static int lerp(int a, int b, float f) {
        return a + (int) (f * (b - a));
    }

    public static float lerp(float a, float b, float f) {
        return a + f * (b - a);
    }

    private UBoxPoints() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    static {
        for (int i = 0; i < 256; i++) {
            p[256 + i] = p[i] = permutation[i];
        }
    }

    private static enum AttentionZone {
        HEAD,
        NECK,
        CHEST,
        BELLY,
        PELVIS,
        LSHOULDER,
        RSHOULDER,
        LKNEE,
        RKNEE,
        FEET;
    }

    private static class TargetZone {
        final double xOffset;
        final double yOffset;
        final double zOffset;
        final float weight;

        TargetZone(double x, double y, double z, float weight) {
            this.xOffset = MathHelper.clamp(x, 0.0, 1.0);
            this.yOffset = MathHelper.clamp(y, 0.0, 1.0);
            this.zOffset = MathHelper.clamp(z, 0.0, 1.0);
            this.weight = weight;
        }
    }

    private static class WeightedPoint {
        final Vec3d offset;
        final float score;

        WeightedPoint(Vec3d offset, float score) {
            this.offset = offset;
            this.score = score;
        }
    }
}
