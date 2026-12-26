package diadlo.engine.util;

import net.minecraft.util.math.MathHelper;

import diadlo.engine.core.Interface;
import diadlo.engine.event.InputEvent;

public class MoveUtil implements Interface {
    private static int b = Integer.MAX_VALUE;
    private static float c;

    private MoveUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public static boolean a() {
        return aM_.player != null && aM_.player.input != null
                ? aM_.player.input.playerInput.forward()
                        || aM_.player.input.playerInput.backward()
                        || aM_.player.input.playerInput.left()
                        || aM_.player.input.playerInput.right()
                : false;
    }

    public static void a(InputEvent event, float yaw, int priority) {
        if (priority < b) {
            b = priority;
            c = yaw;
        }
    }

    public static void a(InputEvent event) {
        if (b != Integer.MAX_VALUE && aM_.player != null) {
            float forward = event.b();
            float strafe = event.c();
            if (forward != 0.0F || strafe != 0.0F) {
                float yaw = c;
                double angle = MathHelper.wrapDegrees(Math.toDegrees(a(yaw, forward, strafe)));
                float bestF = 0.0F;
                float bestS = 0.0F;
                float bestDiff = Float.MAX_VALUE;

                for (float pf = -1.0F; pf <= 1.0F; pf++) {
                    for (float ps = -1.0F; ps <= 1.0F; ps++) {
                        if (pf != 0.0F || ps != 0.0F) {
                            double predicted =
                                    MathHelper.wrapDegrees(
                                            Math.toDegrees(a(aM_.player.getYaw(), pf, ps)));
                            float diff = (float) Math.abs(angle - predicted);
                            if (diff < bestDiff) {
                                bestDiff = diff;
                                bestF = pf;
                                bestS = ps;
                            }
                        }
                    }
                }

                b = Integer.MAX_VALUE;
                event.a(bestF);
                event.b(bestS);
            }
        }
    }

    private static double a(float rotationYaw, double moveForward, double moveStrafing) {
        float f4 = moveForward < 0.0 ? rotationYaw + 180.0F : rotationYaw;
        float f;
        if (moveStrafing > 0.0) {
            float f3;
            if (moveForward < 0.0) {
                f3 = -0.5F;
            } else {
                f3 = moveForward > 0.0 ? 0.5F : 1.0F;
            }

            f = -90.0F * f3;
        } else if (moveStrafing < 0.0) {
            float f2;
            if (moveForward < 0.0) {
                f2 = -0.5F;
            } else {
                f2 = moveForward > 0.0 ? 0.5F : 1.0F;
            }

            f = 90.0F * f2;
        } else {
            f = 0.0F;
        }

        return Math.toRadians(f4 + f);
    }

    public static void b(InputEvent event) {
        event.a(0.0F);
        event.b(0.0F);
    }

    public static boolean a(float under) {
        return aM_.player != null && aM_.world != null && !(aM_.player.getY() < 0.0)
                ? aM_.world
                        .getCollisions(
                                aM_.player, aM_.player.getBoundingBox().offset(0.0, -under, 0.0))
                        .iterator()
                        .hasNext()
                : false;
    }
}
