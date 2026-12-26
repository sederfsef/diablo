package diadlo.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

import diadlo.event.player.EventInput;
import diadlo.module.impl.combat.AttackAura;
import diadlo.utils.other.IMinecraft;

@Environment(EnvType.CLIENT)
public final class MoveUtil implements IMinecraft {
    public static double direction(float rotationYaw, float moveForward, float moveStrafing) {
        if (moveForward < 0.0F) {
            rotationYaw += 180.0F;
        }

        float forward = 1.0F;
        if (moveForward < 0.0F) {
            forward = -0.5F;
        } else if (moveForward > 0.0F) {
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

    public static boolean isMoving() {
        if (mc.player != null && mc.player.input != null) {
            Vec2f move = mc.player.input.getMovementInput();
            return move.x != 0.0F || move.y != 0.0F;
        } else {
            return false;
        }
    }

    public static double[] calculateDirection(double distance) {
        float[] movement = getMovementFromKeys();
        return calculateDirection(movement[0], movement[1], distance);
    }

    public static double[] calculateDirection(float forward, float sideways, double distance) {
        float yaw = mc.player.getYaw();
        if (forward != 0.0F) {
            if (sideways > 0.0F) {
                yaw += forward > 0.0F ? -45.0F : 45.0F;
            } else if (sideways < 0.0F) {
                yaw += forward > 0.0F ? 45.0F : -45.0F;
            }

            sideways = 0.0F;
            forward = forward > 0.0F ? 1.0F : -1.0F;
        }

        double sinYaw = Math.sin(Math.toRadians(yaw + 90.0F));
        double cosYaw = Math.cos(Math.toRadians(yaw + 90.0F));
        double xMovement = forward * distance * cosYaw + sideways * distance * sinYaw;
        double zMovement = forward * distance * sinYaw - sideways * distance * cosYaw;
        return new double[] {xMovement, zMovement};
    }

    public static void fixMovement(EventInput event, float cameraYaw) {
        if (mc.player == null || !mc.player.isGliding() && !mc.player.getAbilities().flying) {
            float forward = event.getForward();
            float strafe = event.getStrafe();
            if (forward != 0.0F || strafe != 0.0F) {
                float effectiveYaw = mc.player.isGliding() ? mc.player.getYaw() : cameraYaw;
                double angle =
                        MathHelper.wrapDegrees(
                                Math.toDegrees(direction(effectiveYaw, forward, strafe)));
                float closestForward = 0.0F;
                float closestStrafe = 0.0F;
                float closestDifference = Float.MAX_VALUE;

                for (float predictedForward = -1.0F; predictedForward <= 1.0F; predictedForward++) {
                    for (float predictedStrafe = -1.0F;
                            predictedStrafe <= 1.0F;
                            predictedStrafe++) {
                        if (predictedStrafe != 0.0F || predictedForward != 0.0F) {
                            double predictedAngle =
                                    MathHelper.wrapDegrees(
                                            Math.toDegrees(
                                                    direction(
                                                            mc.player.getYaw(),
                                                            predictedForward,
                                                            predictedStrafe)));
                            double difference = Math.abs(angle - predictedAngle);
                            if (difference < closestDifference) {
                                closestDifference = (float) difference;
                                closestForward = predictedForward;
                                closestStrafe = predictedStrafe;
                            }
                        }
                    }
                }

                event.setForward(closestForward);
                event.setStrafe(closestStrafe);
            }
        }
    }

    public static void fixMovement(EventInput event, float intentYaw, float applyYaw) {
        if (mc.player == null || !mc.player.isGliding() && !mc.player.getAbilities().flying) {
            float forward = event.getForward();
            float strafe = event.getStrafe();
            if (forward != 0.0F || strafe != 0.0F) {
                double targetAngle =
                        MathHelper.wrapDegrees(
                                Math.toDegrees(direction(intentYaw, forward, strafe)));
                float bestForward = 0.0F;
                float bestStrafe = 0.0F;
                float smallestDifference = Float.MAX_VALUE;

                for (float testForward = -1.0F; testForward <= 1.0F; testForward++) {
                    for (float testStrafe = -1.0F; testStrafe <= 1.0F; testStrafe++) {
                        if (testForward != 0.0F || testStrafe != 0.0F) {
                            double testAngle =
                                    MathHelper.wrapDegrees(
                                            Math.toDegrees(
                                                    direction(applyYaw, testForward, testStrafe)));
                            float difference =
                                    Math.abs(
                                            MathHelper.wrapDegrees(
                                                    (float) (targetAngle - testAngle)));
                            if (difference < smallestDifference) {
                                smallestDifference = difference;
                                bestForward = testForward;
                                bestStrafe = testStrafe;
                            }
                        }
                    }
                }

                event.setForward(bestForward);
                event.setStrafe(bestStrafe);
            }
        }
    }

    public static void moveToPosition(EventInput event, Vec3d position, float currentYaw) {
        if (mc.player != null) {
            double deltaX = position.x - mc.player.getX();
            double deltaZ = position.z - mc.player.getZ();
            double angleToTarget = Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0;
            angleToTarget = MathHelper.wrapDegrees(angleToTarget);
            float bestForward = 0.0F;
            float bestStrafe = 0.0F;
            float minDifference = Float.MAX_VALUE;

            for (float forward = -1.0F; forward <= 1.0F; forward++) {
                for (float strafe = -1.0F; strafe <= 1.0F; strafe++) {
                    if (forward != 0.0F || strafe != 0.0F) {
                        double moveAngle = Math.toDegrees(direction(currentYaw, forward, strafe));
                        double difference =
                                Math.abs(angleToTarget - MathHelper.wrapDegrees(moveAngle));
                        if (difference < minDifference) {
                            minDifference = (float) difference;
                            bestForward = forward;
                            bestStrafe = strafe;
                        }
                    }
                }
            }

            event.setForward(bestForward);
            event.setStrafe(bestStrafe);
        }
    }

    public static void fixMovement(float cameraYaw) {
        if (mc.player == null || !mc.player.isGliding() && !mc.player.getAbilities().flying) {
            float[] movement = getMovementFromKeys();
            float forward = movement[0];
            float strafe = movement[1];
            if (forward != 0.0F || strafe != 0.0F) {
                float effectiveYaw = mc.player.isGliding() ? mc.player.getYaw() : cameraYaw;
                double angle =
                        MathHelper.wrapDegrees(
                                Math.toDegrees(direction(effectiveYaw, forward, strafe)));
                float closestForward = 0.0F;
                float closestStrafe = 0.0F;
                float closestDifference = Float.MAX_VALUE;

                for (float predictedForward = -1.0F; predictedForward <= 1.0F; predictedForward++) {
                    for (float predictedStrafe = -1.0F;
                            predictedStrafe <= 1.0F;
                            predictedStrafe++) {
                        if (predictedStrafe != 0.0F || predictedForward != 0.0F) {
                            double predictedAngle =
                                    MathHelper.wrapDegrees(
                                            Math.toDegrees(
                                                    direction(
                                                            mc.player.getYaw(),
                                                            predictedForward,
                                                            predictedStrafe)));
                            double difference = Math.abs(angle - predictedAngle);
                            if (difference < closestDifference) {
                                closestDifference = (float) difference;
                                closestForward = predictedForward;
                                closestStrafe = predictedStrafe;
                            }
                        }
                    }
                }

                mc.options.forwardKey.setPressed(closestForward > 0.0F);
                mc.options.backKey.setPressed(closestForward < 0.0F);
                mc.options.leftKey.setPressed(closestStrafe > 0.0F);
                mc.options.rightKey.setPressed(closestStrafe < 0.0F);
            }
        }
    }

    public static float[] getMovementFromKeys() {
        float forward = 0.0F;
        float strafe = 0.0F;
        if (mc.options.forwardKey.isPressed()) {
            forward++;
        }

        if (mc.options.backKey.isPressed()) {
            forward--;
        }

        if (mc.options.leftKey.isPressed()) {
            strafe++;
        }

        if (mc.options.rightKey.isPressed()) {
            strafe--;
        }

        return new float[] {forward, strafe};
    }

    public static void targetMovement(float cameraYaw, Vec3d position) {
        float[] movement = getMovementFromKeys();
        float forward = movement[0];
        float strafe = movement[1];
        if (forward != 0.0F || strafe != 0.0F) {
            Box box = AttackAura.target.getBoundingBox();
            double randX = MathHelper.lerp(Math.random(), box.minX, box.maxX);
            double randY = MathHelper.lerp(Math.random(), box.minY, box.maxY);
            double randZ = MathHelper.lerp(Math.random(), box.minZ, box.maxZ);
            randY =
                    MathHelper.clamp(
                            randY,
                            AttackAura.target.getY() + 0.2,
                            AttackAura.target.getY() + AttackAura.target.getHeight() - 0.2);
            Vec3d randomHitVec = new Vec3d(randX, randY, randZ);
            Vec3d direction = randomHitVec.subtract(mc.player.getEyePos()).normalize();
            float targetYaw =
                    (float)
                            MathHelper.wrapDegrees(
                                    Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0);
            double angle =
                    MathHelper.wrapDegrees(
                            Math.toDegrees(
                                    direction(
                                            mc.player.isGliding() ? mc.player.getYaw() : targetYaw,
                                            forward,
                                            strafe)));
            float closestForward = 0.0F;
            float closestStrafe = 0.0F;
            float closestDifference = Float.MAX_VALUE;

            for (float predictedForward = -1.0F; predictedForward <= 1.0F; predictedForward++) {
                for (float predictedStrafe = -1.0F; predictedStrafe <= 1.0F; predictedStrafe++) {
                    if (predictedStrafe != 0.0F || predictedForward != 0.0F) {
                        double predictedAngle =
                                MathHelper.wrapDegrees(
                                        Math.toDegrees(
                                                direction(
                                                        mc.player.getYaw(),
                                                        predictedForward,
                                                        predictedStrafe)));
                        double difference = Math.abs(angle - predictedAngle);
                        if (difference < closestDifference) {
                            closestDifference = (float) difference;
                            closestForward = predictedForward;
                            closestStrafe = predictedStrafe;
                        }
                    }
                }
            }

            mc.options.forwardKey.setPressed(closestForward > 0.0F);
            mc.options.backKey.setPressed(closestForward < 0.0F);
            mc.options.leftKey.setPressed(closestStrafe > 0.0F);
            mc.options.rightKey.setPressed(closestStrafe < 0.0F);
        }
    }

    public static float getdir() {
        float[] movement = getMovementFromKeys();
        float forward = movement[0];
        float strafe = movement[1];
        return forward == 0.0F && strafe == 0.0F
                ? -1.0F
                : (float) Math.toDegrees(direction(mc.player.getYaw(), forward, strafe));
    }

    public static void setSpeed(double speed) {
        if (mc.player != null) {
            float[] movement = getMovementFromKeys();
            if (movement[0] == 0.0F && movement[1] == 0.0F) {
                mc.player.setVelocity(0.0, mc.player.getVelocity().y, 0.0);
            } else {
                double[] motion = calculateDirection(movement[0], movement[1], speed);
                mc.player.setVelocity(motion[0], mc.player.getVelocity().y, motion[1]);
            }
        }
    }

    public static void setSpeed(float speed) {
        setSpeed((double) speed);
    }

    private MoveUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }
}
