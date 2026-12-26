package diadlo.module.impl.misc.autowarden;
import diadlo.module.impl.combat.nightix.rotation.MouseRotationQuantizer;

import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.misc.autowarden.AimMotionEngine.Context;
import diadlo.module.impl.misc.autowarden.AimMotionEngine.Turn;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class BotAimController {
    private static final float TICK_NANOS = 5.0E7F;
    private final AimMotionEngine motion;
    private int lastTick;
    private final Object rotationOwner;
    private Object player;
    private Object targetPosition;
    private float currentYaw;
    private float currentPitch;
    private float frameStartYaw;
    private float frameStartPitch;
    private float frameEndYaw;
    private float frameEndPitch;
    private long frameStartNanos;

    public BotAimController(Object var1) {
        ClassInitialization.ensureInitialized(AimMotionEngine.class);
        ClassInitialization.ensureInitialized(Random.class);
        Random random = new Random();

        this.motion = new AimMotionEngine(random);

        this.lastTick = Integer.MIN_VALUE;
        this.rotationOwner = var1;
    }

    public void reset() {
        resetBody(this);
    }

    public void pause() {
        pauseBody(this);
    }

    public void target(MinecraftClient minecraft, Vec3d position) {
        targetBody(this, minecraft, position);
    }

    public void interpolateFrame(MinecraftClient minecraft) {
        interpolateFrameBody(this, minecraft);
    }

    public static void pauseBody(Object instance) {
        RotationController.方待(((BotAimController) instance).rotationOwner);

        ((BotAimController) instance).targetPosition = (Object) null;

        ((BotAimController) instance).frameStartNanos = 0L;
    }

    public static void resetBody(Object instance) {
        RotationController.release(((BotAimController) instance).rotationOwner);

        ((BotAimController) instance).player = (Object) null;

        ((BotAimController) instance).targetPosition = (Object) null;

        ((BotAimController) instance).frameStartNanos = 0L;
        int minValue = Integer.MIN_VALUE;
        ((BotAimController) instance).lastTick = minValue;

        AimMotionEngine.resetBody(((BotAimController) instance).motion);
    }

    public static void targetBody(Object instance, Object minecraft, Object position) {
        LookRotation var17;
        label32:
        {
            var17 =
                    LookRotation.between(
                            ((MinecraftClient) minecraft).player.getEyePos(), (Vec3d) position);
            Object player3 = ((BotAimController) instance).player;
            ClientPlayerEntity player = ((MinecraftClient) minecraft).player;
            if (player3 == player) {
                if (((BotAimController) instance).targetPosition != null) {
                    break label32;
                }
            }

            AimMotionEngine.resetBody(((BotAimController) instance).motion);
            int minValue = Integer.MIN_VALUE;
            ((BotAimController) instance).lastTick = minValue;
            ClientPlayerEntity player2 = ((MinecraftClient) minecraft).player;
            ((BotAimController) instance).player = player2;
            Object rotationOwner = ((BotAimController) instance).rotationOwner;
            Object player4 = ((BotAimController) instance).player;
            boolean var26 = RotationController.方往(rotationOwner, (ClientPlayerEntity) player4);
            float currentYaw;
            if (var26) {
                currentYaw = RotationController.yaw();
            } else {
                currentYaw = ((ClientPlayerEntity) ((BotAimController) instance).player).getYaw();
            }

            ((BotAimController) instance).currentYaw = currentYaw;
            float currentPitch;
            if (var26) {
                currentPitch = RotationController.pitch();
            } else {
                currentPitch = ((ClientPlayerEntity) ((BotAimController) instance).player).getPitch();
            }

            ((BotAimController) instance).currentPitch = currentPitch;
        }

        ((BotAimController) instance).targetPosition = position;
        int lastTick = ((BotAimController) instance).lastTick;

        int tickCount = ((ClientPlayerEntity) ((BotAimController) instance).player).age;
        if (lastTick != tickCount) {
            int tickCount2 = ((ClientPlayerEntity) ((BotAimController) instance).player).age;
            ((BotAimController) instance).lastTick = tickCount2;

            if (Long.compare(((BotAimController) instance).frameStartNanos, 0L) != 0) {
                float currentYaw2 = ((BotAimController) instance).frameEndYaw;
                ((BotAimController) instance).currentYaw = currentYaw2;
                float currentPitch2 = ((BotAimController) instance).frameEndPitch;
                ((BotAimController) instance).currentPitch = currentPitch2;
            }

            float frameStartYaw = ((BotAimController) instance).currentYaw;
            ((BotAimController) instance).frameStartYaw = frameStartYaw;
            float frameStartPitch = ((BotAimController) instance).currentPitch;
            ((BotAimController) instance).frameStartPitch = frameStartPitch;

            Vec3d deltaMovement =
                    ((ClientPlayerEntity) ((BotAimController) instance).player).getVelocity();

            Vec3d eyePosition =
                    ((ClientPlayerEntity) ((BotAimController) instance).player).getEyePos();
            Vec3d var56 = ((Vec3d) position).subtract(eyePosition);
            ClassInitialization.ensureInitialized(Context.class);
            double var57 = var56.length();
            double var59 = deltaMovement.horizontalLength();

            double fallDistance = ((ClientPlayerEntity) ((BotAimController) instance).player).fallDistance;

            double swingAnimation =
                    ((ClientPlayerEntity) ((BotAimController) instance).player).getHandSwingProgress(1.0F);

            double var73 = -deltaMovement.y;
            Vec3d var75 = var56.normalize();

            double var78 = -deltaMovement.dotProduct(var75);
            Context context =
                    new Context(var57, var59, fallDistance, swingAnimation, 0.0, var73, var78);
            AimMotionEngine motion = ((BotAimController) instance).motion;
            int lastTick2 = ((BotAimController) instance).lastTick;
            float currentYaw3 = ((BotAimController) instance).currentYaw;
            float currentPitch3 = ((BotAimController) instance).currentPitch;
            float yawResult = LookRotation.yawBody(var17);
            float pitchResult = LookRotation.pitchBody(var17);
            float var87 = MouseRotationQuantizer.gcd();
            Object stepResult =
                    AimMotionEngine.stepBody(
                            motion,
                            lastTick2,
                            currentYaw3,
                            currentPitch3,
                            yawResult,
                            pitchResult,
                            var87,
                            context);
            float currentYaw4 = ((BotAimController) instance).currentYaw;
            float yawResult2 = Turn.yawBody(stepResult);
            float currentYaw5 = ((BotAimController) instance).currentYaw;

            float var95 = MathHelper.wrapDegrees(yawResult2 - currentYaw5);
            float frameEndYaw = currentYaw4 + var95;
            ((BotAimController) instance).frameEndYaw = frameEndYaw;
            float pitchResult2 = Turn.pitchBody(stepResult);
            float var98 = -90.0F;

            float frameEndPitch = MathHelper.clamp(pitchResult2, var98, 90.0F);
            ((BotAimController) instance).frameEndPitch = frameEndPitch;
            long frameStartNanos = System.nanoTime();
            ((BotAimController) instance).frameStartNanos = frameStartNanos;
            publishRotationBody(instance, minecraft);
        }
    }

    public static void interpolateFrameBody(Object instance, Object minecraft) {
        if (((BotAimController) instance).targetPosition != null) {
            if (((BotAimController) instance).player != null) {
                Object player2 = ((BotAimController) instance).player;
                ClientPlayerEntity player = ((MinecraftClient) minecraft).player;
                if (player2 == player) {
                    if (Long.compare(((BotAimController) instance).frameStartNanos, 0L) != 0) {
                        long var22 = System.nanoTime();
                        long frameStartNanos = ((BotAimController) instance).frameStartNanos;

                        float var33 =
                                MathHelper.clamp(((float) (var22 - frameStartNanos)) / 5.0E7F, 0.0F, 1.0F);
                        float frameStartYaw = ((BotAimController) instance).frameStartYaw;
                        float frameEndYaw = ((BotAimController) instance).frameEndYaw;
                        float frameStartYaw2 = ((BotAimController) instance).frameStartYaw;

                        float var41 = (frameEndYaw - frameStartYaw2) * var33;
                        float currentYaw = frameStartYaw + var41;
                        ((BotAimController) instance).currentYaw = currentYaw;
                        float frameStartPitch = ((BotAimController) instance).frameStartPitch;
                        float frameEndPitch = ((BotAimController) instance).frameEndPitch;
                        float frameStartPitch2 = ((BotAimController) instance).frameStartPitch;

                        float var50 = (frameEndPitch - frameStartPitch2) * var33;
                        float currentPitch = frameStartPitch + var50;
                        ((BotAimController) instance).currentPitch = currentPitch;
                        publishRotationBody(instance, minecraft);
                        return;
                    }
                }
            }
        }
    }

    public static void publishRotationBody(Object instance, Object minecraft) {
        Object rotationOwner = ((BotAimController) instance).rotationOwner;
        Object player = ((BotAimController) instance).player;
        boolean var15 = RotationController.方往(rotationOwner, (ClientPlayerEntity) player);

        if (RotationController.方彷((ClientPlayerEntity) ((BotAimController) instance).player) && !var15) {
            float var20 = RotationController.yaw();
            ((BotAimController) instance).frameEndYaw = var20;
            ((BotAimController) instance).frameStartYaw = var20;
            ((BotAimController) instance).currentYaw = var20;
            float var25 = RotationController.pitch();
            ((BotAimController) instance).frameEndPitch = var25;
            ((BotAimController) instance).frameStartPitch = var25;
            ((BotAimController) instance).currentPitch = var25;
        } else {
            LookRotation var30;
            if (var15) {
                ClassInitialization.ensureInitialized(LookRotation.class);
                float var28 = RotationController.pitch();
                float var29 = RotationController.yaw();
                var30 = new LookRotation(var28, var29);
            } else {
                ClassInitialization.ensureInitialized(LookRotation.class);

                float xRot = ((ClientPlayerEntity) ((BotAimController) instance).player).getPitch();

                float yRot = ((ClientPlayerEntity) ((BotAimController) instance).player).getYaw();
                var30 = new LookRotation(xRot, yRot);
            }

            ClassInitialization.ensureInitialized(LookRotation.class);
            float currentPitch = ((BotAimController) instance).currentPitch;
            float currentYaw = ((BotAimController) instance).currentYaw;
            LookRotation lookRotation = new LookRotation(currentPitch, currentYaw);

            Object var40 = ((SimpleOption) ((MinecraftClient) minecraft).options.getMouseSensitivity()).getValue();

            double var42 = (Double) var40;
            Object quantizedResult = LookRotation.quantizedBody(lookRotation, var30, var42);
            Object rotationOwner2 = ((BotAimController) instance).rotationOwner;
            Object player2 = ((BotAimController) instance).player;
            float yawResult = LookRotation.yawBody(quantizedResult);
            float pitchResult = LookRotation.pitchBody(quantizedResult);

            RotationController.setFrameDrivenRotation(
                    rotationOwner2, (ClientPlayerEntity) player2, yawResult, pitchResult, (byte) 2);
        }
    }
}
