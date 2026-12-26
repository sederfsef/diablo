package diadlo.module.impl.misc.autowarden;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import diadlo.mixin.ClientPlayerRotationAccessor;
import diadlo.module.impl.combat.nightix.rotation.MouseRotationQuantizer;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public final class RotationController {
    private static final Object 字洐;
    private static final int 字洑 = 30;
    private static final float 字洒 = 38.0F;
    private static Object owner;
    private static Object requester;
    private static float yaw;
    private static float pitch;
    private static float targetYaw;
    private static float targetPitch;
    private static boolean smooth;
    private static boolean returning;
    private static boolean neuro;
    private static boolean frameDriven;
    private static float prevYaw;
    private static float prevPitch;
    private static final Object 字洟;
    private static final float[] speedState;
    private static int turnTicks;
    private static int ticks;
    private static int synced;

    private RotationController() {}

    public static RotationController.State save() {
        return (RotationController.State) saveBody();
    }

    public static void restore(RotationController.State state) {
        restoreBody(state);
    }

    public static void setRotation(ClientPlayerEntity player, float yaw, float pitch, int ticks) {
        setRotationBody(player, yaw, pitch, ticks);
    }

    public static void setOwnedRotation(
            Object requester, ClientPlayerEntity player, float yaw, float pitch, int ticks) {
        setOwnedRotationBody(requester, player, yaw, pitch, ticks);
    }

    public static void setFrameDrivenRotation(
            Object requester, ClientPlayerEntity player, float yaw, float pitch, int ticks) {
        setFrameDrivenRotationBody(requester, player, yaw, pitch, ticks);
    }

    public static boolean 方往(Object var0, ClientPlayerEntity var1) {
        return $vm$0cb45a36a50b4d14(var0, var1);
    }

    public static void release(Object var0) {
        $vm$45617982165da901(var0);
    }

    public static void 方待(Object var0) {
        $vm$53f1352ecf7da74a(var0);
    }

    public static void 方彼(ClientPlayerEntity var0, float var1, float var2, int var3) {
        $vm$78a0be778e35b2b7(var0, var1, var2, var3);
    }

    public static void 方彻(ClientPlayerEntity var0, float var1, float var2, int var3) {
        $vm$7479c0e544d8aee5(var0, var1, var2, var3);
    }

    public static boolean 方彷(ClientPlayerEntity var0) {
        return $vm$46fb25833236518b(var0);
    }

    public static boolean 方徆(ClientPlayerEntity var0) {
        return $vm$55283aca316d5c5c(var0);
    }

    public static void 方彿(ClientPlayerEntity var0) {
        $vm$047a1813e498f39e(var0);
    }

    public static float yaw() {
        return yawBody();
    }

    public static float interpolatedYaw(float partialTick) {
        return interpolatedYawBody(partialTick);
    }

    public static float interpolatedPitch(float partialTick) {
        return interpolatedPitchBody(partialTick);
    }

    public static float pitch() {
        return pitchBody();
    }

    public static void release() {
        $vm$660741e30b73ab2d();
    }

    public static void 方彵(ClientPlayerEntity var0) {
        $vm$3c27217636f5dd67(var0);
    }

    public static void 方彳() {
        $vm$1fe3806a8bebaee3();
    }

    public static void 方徃(ClientPlayerEntity var0) {
        $vm$796f830ea8be3e3f(var0);
    }

    public static void 方彸(ClientPlayerEntity var0) {
        $vm$c8f08f52f234689c(var0);
    }

    public static void 方彶(ClientPlayerEntity var0) {
        $vm$d611e0a2b14c1214(var0);
    }

    public static void 方彴(ClientPlayerEntity var0) {
        $vm$dc93cfcb33510232(var0);
    }

    static {
        ClassInitialization.ensureInitialized(PlayerInputOverride.class);
        PlayerInputOverride playerInputOverride = new PlayerInputOverride();
        字洐 = playerInputOverride;
        ClassInitialization.ensureInitialized(RotationStepController.class);
        RotationStepController rotationStepController = new RotationStepController();
        字洟 = rotationStepController;

        float[] speedState2 = new float[1];
        speedState = speedState2;
    }

    public static void $vm$660741e30b73ab2d() {
        PlayerInputOverride.resetBody(字洐);

        owner = (Object) null;

        requester = (Object) null;

        ticks = 0;

        synced = 0;

        smooth = false;

        returning = false;

        neuro = false;

        frameDriven = false;
        float[] speedState2 = speedState;

        speedState2[0] = 0.0F;
    }

    public static void $vm$45617982165da901(Object var0) {
        if (requester == var0) {
            $vm$660741e30b73ab2d();
        }
    }

    public static Object saveBody() {
        ClassInitialization.ensureInitialized(RotationController.State.class);
        Object owner2 = owner;
        Object requester2 = requester;
        float yaw2 = yaw;
        float pitch2 = pitch;
        float targetYaw2 = targetYaw;
        float targetPitch2 = targetPitch;
        boolean smooth2 = smooth;
        boolean returning2 = returning;
        boolean neuro2 = neuro;
        boolean frameDriven2 = frameDriven;
        float prevYaw2 = prevYaw;
        float prevPitch2 = prevPitch;

        float var23 = speedState[0];
        int turnTicks2 = turnTicks;
        int ticks2 = ticks;
        int synced2 = synced;
        return new RotationController.State(
                (ClientPlayerEntity) owner2,
                requester2,
                yaw2,
                pitch2,
                targetYaw2,
                targetPitch2,
                smooth2,
                returning2,
                neuro2,
                frameDriven2,
                prevYaw2,
                prevPitch2,
                var23,
                turnTicks2,
                ticks2,
                synced2);
    }

    public static void $vm$1fe3806a8bebaee3() {
        PlayerInputOverride.restoreRotationBody(字洐);
    }

    public static void $vm$dc93cfcb33510232(Object var0) {
        PlayerInputOverride.restoreRotationBody(字洐);

        PlayerInputOverride.restoreMovementBody(字洐);

        if ($vm$46fb25833236518b(var0)) {
            if (!smooth) {
                int synced2 = synced + 1;
                synced = synced2;

                int ticks2 = ticks - 1;
                ticks = ticks2;
                if (ticks2 <= 0) {
                    $vm$660741e30b73ab2d();
                }
            } else {
                if (!returning) {
                    float targetYaw2 = targetYaw;
                    float targetPitch2 = targetPitch;

                    if ($vm$1ee0c3f42db6f646(targetYaw2, targetPitch2)) {
                        int synced3 = synced + 1;
                        synced = synced3;

                        int ticks3 = ticks - 1;
                        ticks = ticks3;
                        if (ticks3 <= 0) {
                            returning = true;

                            turnTicks = 0;

                            if (neuro) {
                                RotationStepController.resetModeBody(字洟, true);
                            }
                        }
                    } else {
                        if (turnTicks > 30) {
                            returning = true;

                            turnTicks = 0;

                            if (neuro) {
                                RotationStepController.resetModeBody(字洟, true);
                            }
                        }
                    }
                } else {
                    float yRot = ((ClientPlayerEntity) var0).getYaw();
                    float xRot = ((ClientPlayerEntity) var0).getPitch();

                    if (!$vm$1ee0c3f42db6f646(yRot, xRot)) {
                        if (turnTicks <= 30) {
                            return;
                        }
                    }

                    $vm$660741e30b73ab2d();
                }
            }
        }
    }

    public static void $vm$3c27217636f5dd67(Object var0) {
        if ($vm$46fb25833236518b(var0)) {
            float prevYaw2 = yaw;
            prevYaw = prevYaw2;
            float prevPitch2 = pitch;
            prevPitch = prevPitch2;

            if (smooth) {
                boolean returning2 = returning;
                float var16;
                if (returning2) {
                    var16 = ((ClientPlayerEntity) var0).getYaw();
                } else {
                    var16 = targetYaw;
                }

                boolean returning3 = returning;
                float var18;
                if (returning3) {
                    var18 = ((ClientPlayerEntity) var0).getPitch();
                } else {
                    var18 = targetPitch;
                }

                if (!$vm$1ee0c3f42db6f646(var16, var18)) {
                    boolean neuro2 = neuro;
                    Object var24;
                    if (neuro2) {
                        Object var21 = 字洟;
                        float yaw2 = yaw;
                        float pitch2 = pitch;
                        var24 = RotationStepController.stepBody(var21, yaw2, pitch2, var16, var18);
                    } else {
                        float yaw3 = yaw;
                        float pitch3 = pitch;
                        float[] speedState2 = speedState;

                        var24 =
                                MouseRotationQuantizer.方庮(
                                        yaw3, pitch3, var16, var18, speedState2, 38.0F);
                    }

                    float yaw4 = ((float[]) var24)[0];
                    yaw = yaw4;

                    float pitch4 = ((float[]) var24)[1];
                    pitch = pitch4;

                    int turnTicks2 = turnTicks + 1;
                    turnTicks = turnTicks2;
                }
            }

            Object var36 = 字洐;
            float yaw5 = yaw;
            float pitch5 = pitch;

            PlayerInputOverride.$vm$23f29c79c254fc67(var36, var0, yaw5, pitch5, true);
        }
    }

    public static void $vm$d611e0a2b14c1214(Object var0) {
        if ($vm$46fb25833236518b(var0)) {
            float var13 = ((ClientPlayerRotationAccessor) var0).diadlo$getLastSentYaw();

            float var17 = MathHelper.wrapDegrees(yaw - var13);
            float yaw2 = var13 + var17;
            float targetYaw2 = targetYaw;
            float yaw3 = yaw;
            float var21 = yaw2 - yaw3;
            float targetYaw3 = targetYaw2 + var21;
            targetYaw = targetYaw3;
            float prevYaw2 = prevYaw;
            float yaw4 = yaw;
            float var25 = yaw2 - yaw4;
            float prevYaw3 = prevYaw2 + var25;
            prevYaw = prevYaw3;
            yaw = yaw2;
            Object var27 = 字洐;
            float yaw5 = yaw;
            float pitch2 = pitch;

            PlayerInputOverride.$vm$23f29c79c254fc67(var27, var0, yaw5, pitch2, false);
        }
    }

    public static boolean $vm$46fb25833236518b(Object var0) {
        if (owner != null) {
            Object owner2 = owner;

            ClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (owner2 != player) {
                $vm$660741e30b73ab2d();
            }
        }

        return (var0 != null) && (owner == var0) && (ticks > 0);
    }

    public static void $vm$c8f08f52f234689c(Object var0) {
        PlayerInputOverride.$vm$bdcf0a8e87416bfd(字洐, var0);
    }

    public static void setOwnedRotationBody(
            Object var0, Object player, float var2, float var3, int var4) {
        boolean var35;
        label63:
        {
            frameDriven = false;

            if (requester == var0) {
                if (owner == player) {
                    if (ticks > 0) {
                        if (!smooth) {
                            float yaw2 = yaw;

                            float var27 = Math.abs(MathHelper.wrapDegrees(var2 - yaw2));

                            int var29 =
                                    var27 != 0.5F
                                            ? (!Float.isNaN(var27) && !Float.isNaN(0.5F)
                                                    ? Float.compare(var27, 0.5F)
                                                    : 1)
                                            : 0;
                            if (var29 < 0) {
                                float pitch2 = pitch;

                                float var32 = Math.abs(var3 - pitch2);

                                int var34 =
                                        var32 != 0.5F
                                                ? (!Float.isNaN(var32) && !Float.isNaN(0.5F)
                                                        ? Float.compare(var32, 0.5F)
                                                        : 1)
                                                : 0;
                                if (var34 < 0) {
                                    var35 = true;
                                    break label63;
                                }
                            }
                        }
                    }
                }
            }

            var35 = false;
        }

        requester = var0;
        if (!var35) {
            synced = 0;
        }

        if (smooth) {
            smooth = false;

            returning = false;
        }

        owner = player;

        float var41 = ((ClientPlayerRotationAccessor) player).diadlo$getLastSentYaw();

        float var44 = MathHelper.wrapDegrees(var2 - var41);
        float yaw3 = var41 + var44;
        yaw = yaw3;
        float var46 = -90.0F;

        float pitch3 = MathHelper.clamp(var3, var46, 90.0F);
        pitch = pitch3;
        if (!var35) {
            float prevYaw2 = yaw;
            prevYaw = prevYaw2;
            float prevPitch2 = pitch;
            prevPitch = prevPitch2;
        }

        int var51;
        if (var35) {
            var51 = ticks;
        } else {
            var51 = 0;
        }

        int ticks2 = Math.max(var51, var4);
        ticks = ticks2;
    }

    public static void setRotationBody(Object player, float var1, float var2, int var3) {
        setOwnedRotationBody((Object) null, player, var1, var2, var3);
    }

    public static void $vm$7479c0e544d8aee5(Object var0, float var1, float var2, int var3) {
        $vm$944ee90899a98924(var0, var1, var2, var3, true);
    }

    public static void $vm$78a0be778e35b2b7(Object var0, float var1, float var2, int var3) {
        $vm$944ee90899a98924(var0, var1, var2, var3, false);
    }

    public static void setFrameDrivenRotationBody(
            Object var0, Object player, float var2, float var3, int var4) {
        setOwnedRotationBody(var0, player, var2, var3, var4);

        frameDriven = true;
    }

    public static void $vm$047a1813e498f39e(Object var0) {
        if ($vm$46fb25833236518b(var0)) {
            if (!smooth) {
                $vm$660741e30b73ab2d();
            } else {
                if (!returning) {
                    returning = true;

                    turnTicks = 0;

                    if (neuro) {
                        RotationStepController.resetModeBody(字洟, true);
                    }
                }
            }
        }
    }

    public static boolean $vm$0cb45a36a50b4d14(Object var0, Object var1) {
        return $vm$46fb25833236518b(var1) && (requester == var0);
    }

    public static float pitchBody() {
        return pitch;
    }

    public static float interpolatedPitchBody(float partialTick) {
        boolean frameDriven2 = frameDriven;
        float var12;
        if (frameDriven2) {
            var12 = pitch;
        } else {
            float prevPitch2 = prevPitch;
            float pitch2 = pitch;
            var12 = MathHelper.lerp(partialTick, prevPitch2, pitch2);
        }

        return var12;
    }

    public static void $vm$796f830ea8be3e3f(Object var0) {
        PlayerInputOverride.$vm$e7f70d21fb3334f4(字洐, var0);
    }

    public static void restoreBody(Object state) {
        if (state == null) {
            owner = (Object) null;

            requester = (Object) null;

            ticks = 0;

            synced = 0;

            smooth = false;

            returning = false;

            neuro = false;

            frameDriven = false;
            float[] speedState2 = speedState;

            speedState2[0] = 0.0F;

            turnTicks = 0;
        } else {
            Object owner2 = RotationController.State.ownerBody(state);
            owner = owner2;
            Object requester2 = RotationController.State.requesterBody(state);
            requester = requester2;
            float yaw2 = RotationController.State.yawBody(state);
            yaw = yaw2;
            float pitch2 = RotationController.State.pitchBody(state);
            pitch = pitch2;
            float targetYaw2 = RotationController.State.targetYawBody(state);
            targetYaw = targetYaw2;
            float targetPitch2 = RotationController.State.targetPitchBody(state);
            targetPitch = targetPitch2;
            boolean smooth2 = RotationController.State.smoothBody(state);
            smooth = smooth2;
            boolean returning2 = RotationController.State.returningBody(state);
            returning = returning2;
            boolean neuro2 = RotationController.State.neuroBody(state);
            neuro = neuro2;
            boolean frameDriven2 = RotationController.State.frameDrivenBody(state);
            frameDriven = frameDriven2;
            float prevYaw2 = RotationController.State.prevYawBody(state);
            prevYaw = prevYaw2;
            float prevPitch2 = RotationController.State.prevPitchBody(state);
            prevPitch = prevPitch2;
            float[] speedState3 = speedState;

            float speedResult = RotationController.State.speedBody(state);
            speedState3[0] = speedResult;
            int turnTicks2 = RotationController.State.turnTicksBody(state);
            turnTicks = turnTicks2;
            int ticks2 = RotationController.State.ticksBody(state);
            ticks = ticks2;
            int synced2 = RotationController.State.syncedBody(state);
            synced = synced2;
        }
    }

    public static void $vm$53f1352ecf7da74a(Object var0) {
        if (requester == var0) {
            if ($vm$46fb25833236518b(owner)) {
                if (!returning) {
                    frameDriven = false;

                    smooth = true;

                    returning = true;

                    neuro = false;

                    turnTicks = 0;
                    float[] speedState2 = speedState;

                    speedState2[0] = 0.0F;
                    float prevYaw2 = yaw;
                    prevYaw = prevYaw2;
                    float prevPitch2 = pitch;
                    prevPitch = prevPitch2;
                    return;
                }
            }
        }
    }

    public static boolean $vm$55283aca316d5c5c(Object var0) {
        return $vm$46fb25833236518b(var0) && (synced > 0) && (!returning);
    }

    public static float yawBody() {
        return yaw;
    }

    public static float interpolatedYawBody(float partialTick) {
        boolean frameDriven2 = frameDriven;
        float var12;
        if (frameDriven2) {
            var12 = yaw;
        } else {
            float prevYaw2 = prevYaw;
            float yaw2 = yaw;
            var12 = MathHelper.lerpAngleDegrees(partialTick, prevYaw2, yaw2);
        }

        return var12;
    }

    public static boolean $vm$1ee0c3f42db6f646(float var0, float var1) {
        float var16 = MouseRotationQuantizer.gcd() * 1.5F;
        float var17 = Math.max(0.35F, var16);
        float yaw2 = yaw;

        float var21 = Math.abs(MathHelper.wrapDegrees(var0 - yaw2));
        int var22 =
                var21 != var17
                        ? (!Float.isNaN(var21) && !Float.isNaN(var17)
                                ? Float.compare(var21, var17)
                                : 1)
                        : 0;
        if (!(var22 <= 0)) return false;
        float pitch2 = pitch;
        float var25 = Math.abs(var1 - pitch2);
        int var26 =
                var25 != var17
                        ? (!Float.isNaN(var25) && !Float.isNaN(var17)
                                ? Float.compare(var25, var17)
                                : 1)
                        : 0;
        return var26 <= 0;
    }

    public static Object $vm$39a02dc4d66494b9(Object var0) {
        boolean var11 = 方彷((ClientPlayerEntity) var0);
        ClassInitialization.ensureInitialized(LookRotation.class);
        float var12;
        if (var11) {
            var12 = pitch();
        } else {
            var12 = ((ClientPlayerEntity) var0).getPitch();
        }

        float var13;
        if (var11) {
            var13 = yaw();
        } else {
            var13 = ((ClientPlayerEntity) var0).getYaw();
        }

        return new LookRotation(var12, var13);
    }

    public static void $vm$4334d62e66cc42b0(Object var0, Object var1, Object var2) {
        ClientPlayerEntity player = ((MinecraftClient) var1).player;
        boolean var16 = 方彷(player);
        ClassInitialization.ensureInitialized(LookRotation.class);
        float var17;
        if (var16) {
            var17 = pitch();
        } else {
            var17 = player.getPitch();
        }

        float var18;
        if (var16) {
            var18 = yaw();
        } else {
            var18 = player.getYaw();
        }

        LookRotation lookRotation = new LookRotation(var17, var18);

        Object var22 = ((SimpleOption) ((MinecraftClient) var1).options.getMouseSensitivity()).getValue();

        double var24 = (Double) var22;
        Object quantizedResult = LookRotation.quantizedBody(var2, lookRotation, var24);
        float yawResult = LookRotation.yawBody(quantizedResult);
        float pitchResult = LookRotation.pitchBody(quantizedResult);

        setOwnedRotation(var0, player, yawResult, pitchResult, (byte) 2);
    }

    public static Object $vm$8c028570ced186b1(Object var0, Object var1) {
        boolean var13 = 方往(var0, (ClientPlayerEntity) var1);
        LookRotation var16;
        if (var13) {
            ClassInitialization.ensureInitialized(LookRotation.class);
            float var14 = pitch();
            float var15 = yaw();
            var16 = new LookRotation(var14, var15);
        } else {
            ClassInitialization.ensureInitialized(LookRotation.class);
            float xRot = ((ClientPlayerEntity) var1).getPitch();
            float yRot = ((ClientPlayerEntity) var1).getYaw();
            var16 = new LookRotation(xRot, yRot);
        }

        return var16;
    }

    public static void $vm$944ee90899a98924(
            Object var0, float var1, float var2, int var3, boolean var4) {
        boolean var18;
        ClientPlayerRotationAccessor var22;
        boolean var26;
        label82:
        {
            var18 = var4;

            frameDriven = false;

            requester = (Object) null;
            var22 = (ClientPlayerRotationAccessor) var0;

            if (owner == var0) {
                if (ticks > 0) {
                    if (smooth) {
                        var26 = true;
                        break label82;
                    }
                }
            }

            var26 = false;
        }

        boolean var39;
        label76:
        {
            if (var26) {
                if (!returning) {
                    float targetYaw2 = targetYaw;

                    float var31 = Math.abs(MathHelper.wrapDegrees(var1 - targetYaw2));

                    int var33 =
                            var31 != 0.5F
                                    ? (!Float.isNaN(var31) && !Float.isNaN(0.5F)
                                            ? Float.compare(var31, 0.5F)
                                            : 1)
                                    : 0;
                    if (var33 < 0) {
                        float targetPitch2 = targetPitch;

                        float var36 = Math.abs(var2 - targetPitch2);

                        int var38 =
                                var36 != 0.5F
                                        ? (!Float.isNaN(var36) && !Float.isNaN(0.5F)
                                                ? Float.compare(var36, 0.5F)
                                                : 1)
                                        : 0;
                        if (var38 < 0) {
                            var39 = true;
                            break label76;
                        }
                    }
                }
            }

            var39 = false;
        }

        if (!var26) {
            float yaw2 = var22.diadlo$getLastSentYaw();
            yaw = yaw2;
            float pitch2 = var22.diadlo$getLastSentPitch();
            pitch = pitch2;
            float[] speedState2 = speedState;

            speedState2[0] = 0.0F;
        }

        if (!var39) {
            synced = 0;

            turnTicks = 0;
        }

        if (!var26) {
            float prevYaw2 = yaw;
            prevYaw = prevYaw2;
            float prevPitch2 = pitch;
            prevPitch = prevPitch2;
        }

        label51:
        if (var18) {
            if (var26) {
                if (neuro && var39) {
                    break label51;
                }
            }

            RotationStepController.resetModeBody(字洟, true);
        }

        neuro = var4;
        owner = var0;

        smooth = true;

        returning = false;
        float yaw3 = yaw;
        float yaw4 = yaw;

        float var57 = MathHelper.wrapDegrees(var1 - yaw4);
        float targetYaw3 = yaw3 + var57;
        targetYaw = targetYaw3;
        float var59 = -90.0F;

        float targetPitch3 = MathHelper.clamp(var2, var59, 90.0F);
        targetPitch = targetPitch3;
        int var62;
        if (var39) {
            var62 = ticks;
        } else {
            var62 = 0;
        }

        int ticks2 = Math.max(var62, var3);
        ticks = ticks2;
    }

    public static void $vm$d3b0e62130f166b2(Object var0, Object var1, Object var2) {
        ClientPlayerEntity player = ((MinecraftClient) var1).player;
        boolean var16 = 方彷(player);
        ClassInitialization.ensureInitialized(LookRotation.class);
        float var17;
        if (var16) {
            var17 = pitch();
        } else {
            var17 = player.getPitch();
        }

        float var18;
        if (var16) {
            var18 = yaw();
        } else {
            var18 = player.getYaw();
        }

        LookRotation lookRotation = new LookRotation(var17, var18);

        Object var22 = ((SimpleOption) ((MinecraftClient) var1).options.getMouseSensitivity()).getValue();

        double var24 = (Double) var22;
        Object quantizedResult = LookRotation.quantizedBody(var2, lookRotation, var24);
        float yawResult = LookRotation.yawBody(quantizedResult);
        float pitchResult = LookRotation.pitchBody(quantizedResult);

        setOwnedRotation(var0, player, yawResult, pitchResult, (byte) 2);
    }

    public record State(
            ClientPlayerEntity owner,
            Object requester,
            float yaw,
            float pitch,
            float targetYaw,
            float targetPitch,
            boolean smooth,
            boolean returning,
            boolean neuro,
            boolean frameDriven,
            float prevYaw,
            float prevPitch,
            float speed,
            int turnTicks,
            int ticks,
            int synced) {
        public State(
                ClientPlayerEntity owner,
                Object requester,
                float yaw,
                float pitch,
                float targetYaw,
                float targetPitch,
                boolean smooth,
                boolean returning,
                boolean neuro,
                boolean frameDriven,
                float prevYaw,
                float prevPitch,
                float speed,
                int turnTicks,
                int ticks,
                int synced) {
            this.owner = owner;
            this.requester = requester;
            this.yaw = yaw;
            this.pitch = pitch;
            this.targetYaw = targetYaw;
            this.targetPitch = targetPitch;
            this.smooth = smooth;
            this.returning = returning;
            this.neuro = neuro;
            this.frameDriven = frameDriven;
            this.prevYaw = prevYaw;
            this.prevPitch = prevPitch;
            this.speed = speed;
            this.turnTicks = turnTicks;
            this.ticks = ticks;
            this.synced = synced;
        }

        @Override
        public final String toString() {
            return (String) toStringBody(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeBody(this);
        }

        @Override
        public final boolean equals(Object var1) {
            return equalsBody(this, var1);
        }

        public ClientPlayerEntity owner() {
            return (ClientPlayerEntity) ownerBody(this);
        }

        public Object requester() {
            return requesterBody(this);
        }

        public float yaw() {
            return yawBody(this);
        }

        public float pitch() {
            return pitchBody(this);
        }

        public float targetYaw() {
            return targetYawBody(this);
        }

        public float targetPitch() {
            return targetPitchBody(this);
        }

        public boolean smooth() {
            return smoothBody(this);
        }

        public boolean returning() {
            return returningBody(this);
        }

        public boolean neuro() {
            return neuroBody(this);
        }

        public boolean frameDriven() {
            return frameDrivenBody(this);
        }

        public float prevYaw() {
            return prevYawBody(this);
        }

        public float prevPitch() {
            return prevPitchBody(this);
        }

        public float speed() {
            return speedBody(this);
        }

        public int turnTicks() {
            return turnTicksBody(this);
        }

        public int ticks() {
            return ticksBody(this);
        }

        public int synced() {
            return syncedBody(this);
        }

        // $VF: synthetic method
        private static String 蜚峥請(RotationController.State var0) {
            return RecordMethods.toString(
                    var0,
                    RotationController.State.class,
                    "owner;requester;yaw;pitch;targetYaw;targetPitch;smooth;returning;neuro;frameDriven;prevYaw;prevPitch;speed;turnTicks;ticks;synced",
                    "1:owner\n1:requester\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:smooth\n1:returning\n1:neuro\n1:frameDriven\n1:prevYaw\n1:prevPitch\n1:speed\n1:turnTicks\n1:ticks\n1:synced");
        }

        // $VF: synthetic method
        private static int 無堦衅(RotationController.State var0) {
            return RecordMethods.hashCode(
                    var0,
                    RotationController.State.class,
                    "owner;requester;yaw;pitch;targetYaw;targetPitch;smooth;returning;neuro;frameDriven;prevYaw;prevPitch;speed;turnTicks;ticks;synced",
                    "1:owner\n1:requester\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:smooth\n1:returning\n1:neuro\n1:frameDriven\n1:prevYaw\n1:prevPitch\n1:speed\n1:turnTicks\n1:ticks\n1:synced");
        }

        // $VF: synthetic method
        private static boolean 潆撝灧(RotationController.State var0, Object var1) {
            return RecordMethods.equals(
                    var0,
                    var1,
                    RotationController.State.class,
                    "owner;requester;yaw;pitch;targetYaw;targetPitch;smooth;returning;neuro;frameDriven;prevYaw;prevPitch;speed;turnTicks;ticks;synced",
                    "1:owner\n1:requester\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:smooth\n1:returning\n1:neuro\n1:frameDriven\n1:prevYaw\n1:prevPitch\n1:speed\n1:turnTicks\n1:ticks\n1:synced");
        }

        public static boolean equalsBody(Object instance, Object var1) {
            return 潆撝灧((RotationController.State) instance, var1);
        }

        public static boolean frameDrivenBody(Object instance) {
            return ((RotationController.State) instance).frameDriven;
        }

        public static int hashCodeBody(Object instance) {
            return 無堦衅((RotationController.State) instance);
        }

        public static boolean neuroBody(Object instance) {
            return ((RotationController.State) instance).neuro;
        }

        public static Object ownerBody(Object instance) {
            return ((RotationController.State) instance).owner;
        }

        public static float pitchBody(Object instance) {
            return ((RotationController.State) instance).pitch;
        }

        public static float prevPitchBody(Object instance) {
            return ((RotationController.State) instance).prevPitch;
        }

        public static float prevYawBody(Object instance) {
            return ((RotationController.State) instance).prevYaw;
        }

        public static Object requesterBody(Object instance) {
            return ((RotationController.State) instance).requester;
        }

        public static boolean returningBody(Object instance) {
            return ((RotationController.State) instance).returning;
        }

        public static boolean smoothBody(Object instance) {
            return ((RotationController.State) instance).smooth;
        }

        public static float speedBody(Object instance) {
            return ((RotationController.State) instance).speed;
        }

        public static int syncedBody(Object instance) {
            return ((RotationController.State) instance).synced;
        }

        public static float targetPitchBody(Object instance) {
            return ((RotationController.State) instance).targetPitch;
        }

        public static float targetYawBody(Object instance) {
            return ((RotationController.State) instance).targetYaw;
        }

        public static int ticksBody(Object instance) {
            return ((RotationController.State) instance).ticks;
        }

        public static Object toStringBody(Object instance) {
            return 蜚峥請((RotationController.State) instance);
        }

        public static int turnTicksBody(Object instance) {
            return ((RotationController.State) instance).turnTicks;
        }

        public static float yawBody(Object instance) {
            return ((RotationController.State) instance).yaw;
        }
    }
}
