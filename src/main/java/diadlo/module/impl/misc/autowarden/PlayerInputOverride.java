package diadlo.module.impl.misc.autowarden;

import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import diadlo.mixin.WardenInputAccessor;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class PlayerInputOverride {
    private Object rotationPlayer;
    private boolean 字抺;
    private float savedYaw;
    private float savedPitch;
    private float savedPreviousYaw;
    private float savedPreviousPitch;
    private float savedHeadYaw;
    private float savedPreviousHeadYaw;
    private float savedBodyYaw;
    private float savedPreviousBodyYaw;
    private float savedBobYaw;
    private float savedBobPitch;
    private Object movementPlayer;
    private Object savedClientInput;
    private Object savedKeyPresses;
    private Object savedMoveVector;
    private float savedStrafeImpulse;
    private float savedForwardImpulse;
    private boolean hasSavedMovementImpulses;
    private final Runnable resetCallback;

    public PlayerInputOverride() {
        try {
            this.resetCallback = 举敤呤(this);
            WeakResetCallbacks.register(this.resetCallback);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public boolean 方夹(ClientPlayerEntity var1) {
        return $vm$81b686011291c103(this, var1);
    }

    public boolean 方夺(ClientPlayerEntity var1) {
        return $vm$e932abc9c411b8a1(this, var1);
    }

    public float originalYaw(ClientPlayerEntity player) {
        return originalYawBody(this, player);
    }

    public float originalPitch(ClientPlayerEntity player) {
        return originalPitchBody(this, player);
    }

    public void 方头(ClientPlayerEntity var1, float var2, float var3, boolean var4) {
        $vm$23f29c79c254fc67(this, var1, var2, var3, var4);
    }

    public void restoreRotation() {
        restoreRotationBody(this);
    }

    public void 方夻(ClientPlayerEntity var1) {
        $vm$e7f70d21fb3334f4(this, var1);
    }

    public void 方夸(ClientPlayerEntity var1) {
        $vm$bdcf0a8e87416bfd(this, var1);
    }

    public void restoreMovement() {
        restoreMovementBody(this);
    }

    public void reset() {
        resetBody(this);
    }

    // $VF: synthetic method
    private static Runnable 举敤呤(PlayerInputOverride var0) {
        return $vm$lambdaFactory$1387(var0);
    }

    public static void resetBody(Object instance) {
        restoreRotationBody(instance);
        restoreMovementBody(instance);
    }

    public static void $vm$23f29c79c254fc67(
            Object var0, Object var1, float var2, float var3, boolean var4) {
        restoreRotationBody(var0);
        ((PlayerInputOverride) var0).rotationPlayer = var1;
        ((PlayerInputOverride) var0).字抺 = var4;
        float savedYaw = ((ClientPlayerEntity) var1).getYaw();
        ((PlayerInputOverride) var0).savedYaw = savedYaw;
        float savedPitch = ((ClientPlayerEntity) var1).getPitch();
        ((PlayerInputOverride) var0).savedPitch = savedPitch;
        float savedPreviousYaw = ((ClientPlayerEntity) var1).lastYaw;
        ((PlayerInputOverride) var0).savedPreviousYaw = savedPreviousYaw;
        float savedPreviousPitch = ((ClientPlayerEntity) var1).lastPitch;
        ((PlayerInputOverride) var0).savedPreviousPitch = savedPreviousPitch;
        float savedHeadYaw = ((ClientPlayerEntity) var1).headYaw;
        ((PlayerInputOverride) var0).savedHeadYaw = savedHeadYaw;
        float savedPreviousHeadYaw = ((ClientPlayerEntity) var1).lastHeadYaw;
        ((PlayerInputOverride) var0).savedPreviousHeadYaw = savedPreviousHeadYaw;
        float savedBodyYaw = ((ClientPlayerEntity) var1).bodyYaw;
        ((PlayerInputOverride) var0).savedBodyYaw = savedBodyYaw;
        float savedPreviousBodyYaw = ((ClientPlayerEntity) var1).lastBodyYaw;
        ((PlayerInputOverride) var0).savedPreviousBodyYaw = savedPreviousBodyYaw;
        float savedBobYaw = ((ClientPlayerEntity) var1).renderYaw;
        ((PlayerInputOverride) var0).savedBobYaw = savedBobYaw;
        float savedBobPitch = ((ClientPlayerEntity) var1).renderPitch;
        ((PlayerInputOverride) var0).savedBobPitch = savedBobPitch;
        ((ClientPlayerEntity) var1).setYaw(var2);
        ((ClientPlayerEntity) var1).setPitch(var3);
    }

    public static float originalPitchBody(Object instance, Object player) {
        Object rotationPlayer = ((PlayerInputOverride) instance).rotationPlayer;
        float var14;
        if (rotationPlayer == player) {
            var14 = ((PlayerInputOverride) instance).savedPitch;
        } else {
            var14 = ((ClientPlayerEntity) player).getPitch();
        }

        return var14;
    }

    public static float originalYawBody(Object instance, Object player) {
        Object rotationPlayer = ((PlayerInputOverride) instance).rotationPlayer;
        float var14;
        if (rotationPlayer == player) {
            var14 = ((PlayerInputOverride) instance).savedYaw;
        } else {
            var14 = ((ClientPlayerEntity) player).getYaw();
        }

        return var14;
    }

    public static void $vm$bdcf0a8e87416bfd(Object var0, Object var1) {
        if ($vm$e932abc9c411b8a1(var0, var1)) {
            if (((PlayerInputOverride) var0).movementPlayer == var1) {
                if (((PlayerInputOverride) var0).savedKeyPresses != null) {
                    return;
                }
            }

            float savedStrafeImpulse = ((ClientPlayerEntity) var1).sidewaysSpeed;
            float savedForwardImpulse = ((ClientPlayerEntity) var1).forwardSpeed;
            $vm$368861118cba2791(var0, var1, savedStrafeImpulse, savedForwardImpulse);

            if (((PlayerInputOverride) var0).movementPlayer == var1) {
                if (((PlayerInputOverride) var0).savedKeyPresses != null) {
                    ((PlayerInputOverride) var0).savedStrafeImpulse = savedStrafeImpulse;
                    ((PlayerInputOverride) var0).savedForwardImpulse = savedForwardImpulse;

                    ((PlayerInputOverride) var0).hasSavedMovementImpulses = true;
                    float var22 = savedStrafeImpulse * savedStrafeImpulse;
                    float var24 = savedForwardImpulse * savedForwardImpulse;

                    float var30 = (float) Math.sqrt((double) (var22 + var24));

                    Vec2f moveVector =
                            ((Input) ((PlayerInputOverride) var0).savedClientInput)
                                    .getMovementInput();

                    float xxa = moveVector.x * var30;
                    ((ClientPlayerEntity) var1).sidewaysSpeed = xxa;

                    float zza = moveVector.y * var30;
                    ((ClientPlayerEntity) var1).forwardSpeed = zza;
                    return;
                }
            }
        }
    }

    public static boolean $vm$81b686011291c103(Object var0, Object var1) {
        return (((PlayerInputOverride) var0).rotationPlayer == var1)
                && (!((PlayerInputOverride) var0).字抺);
    }

    public static boolean $vm$e932abc9c411b8a1(Object var0, Object var1) {
        return (((PlayerInputOverride) var0).rotationPlayer == var1)
                && ((PlayerInputOverride) var0).字抺;
    }

    public static void $vm$e7f70d21fb3334f4(Object var0, Object var1) {
        if ($vm$e932abc9c411b8a1(var0, var1)) {
            Vec2f moveVector = ((ClientPlayerEntity) var1).input.getMovementInput();
            float x = moveVector.x;
            float y = moveVector.y;
            $vm$368861118cba2791(var0, var1, x, y);
        }
    }

    public static void restoreRotationBody(Object instance) {
        if (((PlayerInputOverride) instance).rotationPlayer != null) {
            Object rotationPlayer = ((PlayerInputOverride) instance).rotationPlayer;

            ((PlayerInputOverride) instance).rotationPlayer = (Object) null;
            float savedYaw = ((PlayerInputOverride) instance).savedYaw;
            ((ClientPlayerEntity) rotationPlayer).setYaw(savedYaw);
            float savedPitch = ((PlayerInputOverride) instance).savedPitch;
            ((ClientPlayerEntity) rotationPlayer).setPitch(savedPitch);
            float yRotO = ((PlayerInputOverride) instance).savedPreviousYaw;
            ((ClientPlayerEntity) rotationPlayer).lastYaw = yRotO;
            float xRotO = ((PlayerInputOverride) instance).savedPreviousPitch;
            ((ClientPlayerEntity) rotationPlayer).lastPitch = xRotO;
            float yHeadRot = ((PlayerInputOverride) instance).savedHeadYaw;
            ((ClientPlayerEntity) rotationPlayer).headYaw = yHeadRot;
            float yHeadRotO = ((PlayerInputOverride) instance).savedPreviousHeadYaw;
            ((ClientPlayerEntity) rotationPlayer).lastHeadYaw = yHeadRotO;
            float yBodyRot = ((PlayerInputOverride) instance).savedBodyYaw;
            ((ClientPlayerEntity) rotationPlayer).bodyYaw = yBodyRot;
            float yBodyRotO = ((PlayerInputOverride) instance).savedPreviousBodyYaw;
            ((ClientPlayerEntity) rotationPlayer).lastBodyYaw = yBodyRotO;

            if (((PlayerInputOverride) instance).字抺) {
                float yBobO = ((PlayerInputOverride) instance).savedBobYaw;
                ((ClientPlayerEntity) rotationPlayer).lastRenderYaw = yBobO;
                float xBobO = ((PlayerInputOverride) instance).savedBobPitch;
                ((ClientPlayerEntity) rotationPlayer).lastRenderPitch = xBobO;
                float savedBobYaw = ((PlayerInputOverride) instance).savedBobYaw;
                float savedYaw2 = ((PlayerInputOverride) instance).savedYaw;
                float savedBobYaw2 = ((PlayerInputOverride) instance).savedBobYaw;

                float var30 = (savedYaw2 - savedBobYaw2) * 0.5F;
                float yBob = savedBobYaw + var30;
                ((ClientPlayerEntity) rotationPlayer).renderYaw = yBob;
                float savedBobPitch = ((PlayerInputOverride) instance).savedBobPitch;
                float savedPitch2 = ((PlayerInputOverride) instance).savedPitch;
                float savedBobPitch2 = ((PlayerInputOverride) instance).savedBobPitch;

                float var37 = (savedPitch2 - savedBobPitch2) * 0.5F;
                float xBob = savedBobPitch + var37;
                ((ClientPlayerEntity) rotationPlayer).renderPitch = xBob;
            }

            ((PlayerInputOverride) instance).字抺 = false;
        }
    }

    public static void restoreMovementBody(Object instance) {
        if (((PlayerInputOverride) instance).movementPlayer != null) {
            if (((PlayerInputOverride) instance).savedClientInput != null) {
                if (((PlayerInputOverride) instance).savedKeyPresses != null) {
                    PlayerInput keyPresses =
                            ((Input) ((PlayerInputOverride) instance).savedClientInput)
                                    .playerInput;
                    Object savedClientInput = ((PlayerInputOverride) instance).savedClientInput;
                    ClassInitialization.ensureInitialized(PlayerInput.class);

                    boolean var18 =
                            ((PlayerInput) ((PlayerInputOverride) instance).savedKeyPresses).forward();

                    boolean var20 =
                            ((PlayerInput) ((PlayerInputOverride) instance).savedKeyPresses).backward();

                    boolean var22 =
                            ((PlayerInput) ((PlayerInputOverride) instance).savedKeyPresses).left();

                    boolean var24 =
                            ((PlayerInput) ((PlayerInputOverride) instance).savedKeyPresses).right();
                    boolean var25 = keyPresses.jump();
                    boolean var26 = keyPresses.sneak();
                    boolean var27 = keyPresses.sprint();
                    PlayerInput keyPresses2 = new PlayerInput(var18, var20, var22, var24, var25, var26, var27);
                    ((Input) savedClientInput).playerInput = keyPresses2;

                    WardenInputAccessor savedClientInput2 =
                            (WardenInputAccessor) ((PlayerInputOverride) instance).savedClientInput;
                    Object savedMoveVector = ((PlayerInputOverride) instance).savedMoveVector;
                    savedClientInput2.diadlo$setMovementVector((Vec2f) savedMoveVector);

                    if (((PlayerInputOverride) instance).hasSavedMovementImpulses) {
                        Object movementPlayer = ((PlayerInputOverride) instance).movementPlayer;
                        float xxa = ((PlayerInputOverride) instance).savedStrafeImpulse;
                        ((ClientPlayerEntity) movementPlayer).sidewaysSpeed = xxa;
                        Object movementPlayer2 = ((PlayerInputOverride) instance).movementPlayer;
                        float zza = ((PlayerInputOverride) instance).savedForwardImpulse;
                        ((ClientPlayerEntity) movementPlayer2).forwardSpeed = zza;
                    }
                }
            }
        }

        ((PlayerInputOverride) instance).movementPlayer = (Object) null;

        ((PlayerInputOverride) instance).savedClientInput = (Object) null;

        ((PlayerInputOverride) instance).savedKeyPresses = (Object) null;

        ((PlayerInputOverride) instance).savedMoveVector = (Object) null;

        ((PlayerInputOverride) instance).hasSavedMovementImpulses = false;
    }

    public static void $vm$368861118cba2791(Object var0, Object var1, float var2, float var3) {
        if (((PlayerInputOverride) var0).movementPlayer == var1) {
            if (((PlayerInputOverride) var0).savedKeyPresses != null) {
                return;
            }
        }

        float var20 = var2 * var2;
        float var22 = var3 * var3;
        float var23 = var20 + var22;

        int var25 =
                var23 != 1.0E-8F
                        ? (!Float.isNaN(var23) && !Float.isNaN(1.0E-8F)
                                ? Float.compare(var23, 1.0E-8F)
                                : 1)
                        : 0;
        if (var25 >= 0) {
            restoreMovementBody(var0);
            ((PlayerInputOverride) var0).movementPlayer = var1;
            Input savedClientInput = ((ClientPlayerEntity) var1).input;
            ((PlayerInputOverride) var0).savedClientInput = savedClientInput;

            PlayerInput savedKeyPresses =
                    ((Input) ((PlayerInputOverride) var0).savedClientInput).playerInput;
            ((PlayerInputOverride) var0).savedKeyPresses = savedKeyPresses;

            Vec2f savedMoveVector =
                    ((Input) ((PlayerInputOverride) var0).savedClientInput).getMovementInput();
            ((PlayerInputOverride) var0).savedMoveVector = savedMoveVector;
            float savedYaw = ((PlayerInputOverride) var0).savedYaw;
            float yRot = ((ClientPlayerEntity) var1).getYaw();

            float var36 = MathHelper.wrapDegrees(savedYaw - yRot);
            float var37 = (float) (Math.PI / 180.0);
            float var38 = var36 * var37;

            float var41 = MathHelper.sin(var38);

            float var44 = MathHelper.cos(var38);
            float var45 = var2 * var44;
            float var46 = var3 * var41;
            float var47 = var45 - var46;
            float var48 = var3 * var44;
            float var49 = var2 * var41;
            float var50 = var48 + var49;
            Vec2f zero = Vec2f.ZERO;
            float var52 = -Float.MAX_VALUE;
            int var53 = -1;

            while (true) {
                if (var53 > 1) {
                    ((WardenInputAccessor) ((PlayerInputOverride) var0).savedClientInput)
                            .diadlo$setMovementVector(zero);
                    Object savedClientInput2 = ((PlayerInputOverride) var0).savedClientInput;
                    ClassInitialization.ensureInitialized(PlayerInput.class);
                    float y = zero.y;

                    int var72 =
                            y != 1.0E-4F
                                    ? (!Float.isNaN(y) && !Float.isNaN(1.0E-4F)
                                            ? Float.compare(y, 1.0E-4F)
                                            : -1)
                                    : 0;
                    boolean var73;
                    var73 = var72 > 0;

                    float y2 = zero.y;
                    float var75 = -1.0E-4F;
                    int var76 =
                            y2 != var75
                                    ? (!Float.isNaN(y2) && !Float.isNaN(var75)
                                            ? Float.compare(y2, var75)
                                            : 1)
                                    : 0;
                    boolean var77;
                    var77 = var76 < 0;

                    float x = zero.x;

                    int var80 =
                            x != 1.0E-4F
                                    ? (!Float.isNaN(x) && !Float.isNaN(1.0E-4F)
                                            ? Float.compare(x, 1.0E-4F)
                                            : -1)
                                    : 0;
                    boolean var81;
                    var81 = var80 > 0;

                    float x2 = zero.x;
                    float var83 = -1.0E-4F;
                    int var84 =
                            x2 != var83
                                    ? (!Float.isNaN(x2) && !Float.isNaN(var83)
                                            ? Float.compare(x2, var83)
                                            : 1)
                                    : 0;
                    boolean var85;
                    var85 = var84 < 0;

                    boolean var87 = ((PlayerInput) ((PlayerInputOverride) var0).savedKeyPresses).jump();

                    boolean var89 = ((PlayerInput) ((PlayerInputOverride) var0).savedKeyPresses).sneak();

                    boolean var91 = ((PlayerInput) ((PlayerInputOverride) var0).savedKeyPresses).sprint();
                    PlayerInput keyPresses = new PlayerInput(var73, var77, var81, var85, var87, var89, var91);
                    ((Input) savedClientInput2).playerInput = keyPresses;
                    return;
                }

                int var55 = -1;

                while (true) {
                    if (var55 > 1) {
                        var53++;
                        break;
                    }

                    if (var53 != 0 || var55 != 0) {
                        ClassInitialization.ensureInitialized(Vec2f.class);
                        float var57 = var53;
                        float var58 = var55;

                        Vec2f var60 = new Vec2f(var57, var58).normalize();

                        float var62 = var60.x * var47;

                        float var64 = var60.y * var50;
                        float var65 = var62 + var64;
                        int var66 =
                                var65 != var52
                                        ? (!Float.isNaN(var65) && !Float.isNaN(var52)
                                                ? Float.compare(var65, var52)
                                                : -1)
                                        : 0;
                        if (var66 > 0) {
                            var52 = var65;
                            zero = var60;
                        }
                    }

                    var55++;
                }
            }
        }
    }

    public static Runnable $vm$lambdaFactory$1387(PlayerInputOverride var0) {
        return new PlayerInputOverride.RecoveredLambda1387(var0);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1387 implements Runnable {
        private final PlayerInputOverride capture0;

        public RecoveredLambda1387(PlayerInputOverride var1) {
            this.capture0 = var1;
        }

        @Override
        public void run() {
            this.capture0.reset();
        }
    }
}

