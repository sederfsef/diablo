package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.component.ComponentType;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import diadlo.module.impl.combat.nightix.rotation.CustomRotationProfile.AimPoint;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class CustomAuraRotation {
    private final ThreadLocalRandom random;
    private int targetId;
    private Object target;
    private Object profile;
    private int pointSet;
    private Object aimPoint;
    private int 字忡;
    private double 字忢;
    private double 字忣;
    private float curveTime;
    private boolean 字忥;
    private boolean 字忦;
    private boolean paused;
    private float curveScale;
    private float 字忩;
    private float 字忪;
    private float 字快;
    private float 字忬;
    private int delayTicks;
    private int targetTicks;
    private int 字忯;
    private int 字忰;
    private int 字忱;
    private long pointSelectedAtMillis;
    private boolean overshooting;
    private int 字忴;
    private CustomAuraRotation.Special special;
    private int specialTicks;
    private int specialDuration;
    private float specialDirection;
    private int jitterTicks;
    private float jitterYaw;
    private float jitterPitch;
    private float targetJitterYaw;
    private float targetJitterPitch;
    private float accelerationSpeed;
    private long ticks;

    CustomAuraRotation() {
        try {
            this.random = ThreadLocalRandom.current();
            this.targetId = -1;
            this.pointSet = 0;
            this.curveScale = Float.intBitsToFloat(1065353216);
            this.special = CustomAuraRotation.Special.NONE;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    void reset() {
        resetBody(this);
    }

    boolean attackAllowed() {
        return attackAllowedBody(this);
    }

    void onAttack() {
        onAttackBody(this);
    }

    void apply(
            AuraRotationController controller,
            ClientPlayerEntity player,
            Vec3d eyePosition,
            LivingEntity target,
            float playerYaw,
            float playerPitch) {
        applyBody(this, controller, player, eyePosition, target, playerYaw, playerPitch);
    }

    public static void applyBody(
            Object instance,
            Object controller,
            Object player,
            Object eyePosition,
            Object var4,
            float playerYaw,
            float playerPitch) {
        float var16 = playerYaw;
        float var17 = playerPitch;

        long ticks = ((CustomAuraRotation) instance).ticks + 1L;
        ((CustomAuraRotation) instance).ticks = ticks;

        Object activeResult = CustomRotationProfiles.activeBody(CustomRotationProfiles.INSTANCE);
        float rotationYawResult = AuraRotationController.rotationYawBody(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchBody(controller);
        Object profile = ((CustomAuraRotation) instance).profile;
        if (activeResult != profile) {
            ((CustomAuraRotation) instance).profile = activeResult;

            ((CustomAuraRotation) instance).targetId = -1;
        }

        boolean paused = $vm$9492956085d779fa(instance, player);
        ((CustomAuraRotation) instance).paused = paused;

        if (((CustomAuraRotation) instance).paused) {
            AuraRotationController.setRotationAnglesBody(
                    controller, rotationYawResult, rotationPitchResult);
        } else {
            int id = ((LivingEntity) var4).getId();
            int targetId = ((CustomAuraRotation) instance).targetId;
            boolean var41;
            var41 = id != targetId;

            int pointSet;
            pointSet = $vm$2e0a66cec7509593(player, var4);
            label444:
            if (var41) {
                boolean var46;
                label442:
                {
                    if (((CustomAuraRotation) instance).target != null) {
                        if (((LivingEntity) ((CustomAuraRotation) instance).target)
                                .isDead()) {
                            var46 = true;
                            break label442;
                        }
                    }

                    var46 = false;
                }

                boolean var62;
                label430:
                {
                    int id2 = ((LivingEntity) var4).getId();
                    ((CustomAuraRotation) instance).targetId = id2;
                    ((CustomAuraRotation) instance).target = var4;

                    ((CustomAuraRotation) instance).targetTicks = 0;

                    ((CustomAuraRotation) instance).字忯 = 0;
                    ((CustomAuraRotation) instance).pointSet = pointSet;
                    CustomAuraRotation.Special none = CustomAuraRotation.Special.NONE;
                    ((CustomAuraRotation) instance).special = none;

                    ((CustomAuraRotation) instance).overshooting = false;
                    $vm$861da41ae88cc866(
                            instance, eyePosition, var4, rotationYawResult, rotationPitchResult);

                    float var54 =
                            CustomRotationProfile.getBody(
                                    ((CustomAuraRotation) instance).profile, "keepClose");

                    int var56 =
                            var54 != 0.0F
                                    ? (!Float.isNaN(var54) && !Float.isNaN(0.0F)
                                            ? Float.compare(var54, 0.0F)
                                            : -1)
                                    : 0;
                    if (var56 > 0) {
                        Object var59 = $vm$46d36f45648f6176(instance, eyePosition, var4, false);
                        float var60 =
                                $vm$692b4a0ad9ce4a66(
                                        eyePosition, var59, rotationYawResult, rotationPitchResult);
                        int var61 =
                                var60 != var54
                                        ? (!Float.isNaN(var60) && !Float.isNaN(var54)
                                                ? Float.compare(var60, var54)
                                                : 1)
                                        : 0;
                        if (var61 <= 0) {
                            var62 = true;
                            break label430;
                        }
                    }

                    var62 = false;
                }

                int delayTicks;
                if (var62) {
                    delayTicks = 0;
                } else {
                    float var67 =
                            CustomRotationProfile.getBody(
                                    ((CustomAuraRotation) instance).profile, "reaction");

                    float var70 = ((CustomAuraRotation) instance).random.nextFloat();

                    float var74 =
                            CustomRotationProfile.getBody(
                                    ((CustomAuraRotation) instance).profile, "reactionRandom");
                    float var75 = var70 * var74;
                    float var76 = var67 + var75;
                    float var80;
                    if (var46) {
                        var80 =
                                CustomRotationProfile.getBody(
                                        ((CustomAuraRotation) instance).profile, "killPause");
                    } else {
                        var80 = 0.0F;
                    }

                    delayTicks = Math.round(var76 + var80);
                }

                ((CustomAuraRotation) instance).delayTicks = delayTicks;

                if (!CustomRotationProfile.enabledBody(
                        ((CustomAuraRotation) instance).profile, "resetOnSwitch")) {
                    if (!Float.isNaN(((CustomAuraRotation) instance).curveTime)) {
                        break label444;
                    }
                }

                ((CustomAuraRotation) instance).字忥 = false;

                ((CustomAuraRotation) instance).字忦 = false;
                float curveTime = Float.intBitsToFloat(2143289344);
                ((CustomAuraRotation) instance).curveTime = curveTime;
            }

            int targetTicks = ((CustomAuraRotation) instance).targetTicks + 1;
            ((CustomAuraRotation) instance).targetTicks = targetTicks;
            int pointSet2 = ((CustomAuraRotation) instance).pointSet;
            if (pointSet != pointSet2) {
                ((CustomAuraRotation) instance).pointSet = pointSet;
                Object profile2 = ((CustomAuraRotation) instance).profile;
                int pointSet3 = ((CustomAuraRotation) instance).pointSet;
                Object effectivePointsResult =
                        CustomRotationProfile.effectivePointsBody(profile2, pointSet3);
                Object aimPoint = ((CustomAuraRotation) instance).aimPoint;

                if (!((List) effectivePointsResult).contains(aimPoint)) {
                    $vm$861da41ae88cc866(
                            instance, eyePosition, var4, rotationYawResult, rotationPitchResult);
                    float curveTime2 = Float.intBitsToFloat(2143289344);
                    ((CustomAuraRotation) instance).curveTime = curveTime2;
                }
            }

            if (((CustomAuraRotation) instance).delayTicks > 0) {
                int delayTicks2 = ((CustomAuraRotation) instance).delayTicks - 1;
                ((CustomAuraRotation) instance).delayTicks = delayTicks2;
                AuraRotationController.setRotationAnglesBody(
                        controller, rotationYawResult, rotationPitchResult);
            } else {
                float var107 =
                        CustomRotationProfile.getBody(
                                ((CustomAuraRotation) instance).profile, "switchMs");

                int var109 =
                        var107 != 0.0F
                                ? (!Float.isNaN(var107) && !Float.isNaN(0.0F)
                                        ? Float.compare(var107, 0.0F)
                                        : -1)
                                : 0;
                if (var109 > 0) {
                    if (!((CustomAuraRotation) instance).字忥) {
                        long var111 = System.currentTimeMillis();
                        long pointSelectedAtMillis =
                                ((CustomAuraRotation) instance).pointSelectedAtMillis;

                        float var117 = (float) (var111 - pointSelectedAtMillis);
                        int var118 =
                                var117 != var107
                                        ? (!Float.isNaN(var117) && !Float.isNaN(var107)
                                                ? Float.compare(var117, var107)
                                                : -1)
                                        : 0;
                        if (var118 >= 0) {
                            $vm$861da41ae88cc866(
                                    instance,
                                    eyePosition,
                                    var4,
                                    rotationYawResult,
                                    rotationPitchResult);
                            float curveTime3 = Float.intBitsToFloat(2143289344);
                            ((CustomAuraRotation) instance).curveTime = curveTime3;
                        }
                    }
                }

                if (((CustomAuraRotation) instance).字忥) {
                    if (((CustomAuraRotation) instance).字忦) {
                        float curveTime4 = ((CustomAuraRotation) instance).curveTime;

                        int var124 =
                                curveTime4 != 12.0F
                                        ? (!Float.isNaN(curveTime4) && !Float.isNaN(12.0F)
                                                ? Float.compare(curveTime4, 12.0F)
                                                : -1)
                                        : 0;
                        if (var124 >= 0) {
                            ((CustomAuraRotation) instance).字忦 = false;
                            $vm$861da41ae88cc866(
                                    instance,
                                    eyePosition,
                                    var4,
                                    rotationYawResult,
                                    rotationPitchResult);
                            float curveTime5 = Float.intBitsToFloat(2143289344);
                            ((CustomAuraRotation) instance).curveTime = curveTime5;
                        }
                    }
                }

                int var130 =
                        Math.round(
                                CustomRotationProfile.getBody(
                                        ((CustomAuraRotation) instance).profile, "respread"));
                if (var130 > 0) {
                    int var134 = ((CustomAuraRotation) instance).字忱 + 1;
                    ((CustomAuraRotation) instance).字忱 = var134;
                    if (var134 >= var130) {
                        ((CustomAuraRotation) instance).字忱 = 0;
                        $vm$213208d75c5df248(instance);
                    }
                }

                Vec3d var140 =
                        ((Vec3d) $vm$46d36f45648f6176(instance, eyePosition, var4, true))
                                .subtract((Vec3d) eyePosition);
                double x = var140.x;
                double x2 = var140.x;
                double var145 = x * x2;
                double z = var140.z;
                double z2 = var140.z;
                double var151 = z * z2;

                double var155 = Math.sqrt(var145 + var151);

                int var159 =
                        var155 != 1.0E-6
                                ? (!Double.isNaN(var155) && !Double.isNaN(1.0E-6)
                                        ? Double.compare(var155, 1.0E-6)
                                        : 1)
                                : 0;
                if (var159 < 0) {
                    double var162 = Math.abs(var140.y);

                    int var166 =
                            var162 != 1.0E-6
                                    ? (!Double.isNaN(var162) && !Double.isNaN(1.0E-6)
                                            ? Double.compare(var162, 1.0E-6)
                                            : 1)
                                    : 0;
                    if (var166 < 0) {
                        return;
                    }
                }

                double z3 = var140.z;
                double x3 = var140.x;

                float var177 = ((float) Math.toDegrees(Math.atan2(z3, x3))) - 90.0F;

                float var186 = (float) (-Math.toDegrees(Math.atan2(var140.y, var155)));

                float var188 = MathHelper.wrapDegrees(var177 - rotationYawResult);
                float var189 = var186 - rotationPitchResult;
                float var190 = rotationYawResult + var188;
                float var192 = var188 * var188;
                float var194 = var189 * var189;

                float var200 = (float) Math.sqrt((double) (var192 + var194));

                if (Float.isNaN(((CustomAuraRotation) instance).curveTime)) {
                    float var207 =
                            CustomRotationProfile.getBody(
                                            ((CustomAuraRotation) instance).profile, "fov")
                                    / 2.0F;
                    int var208 =
                            var200 != var207
                                    ? (!Float.isNaN(var200) && !Float.isNaN(var207)
                                            ? Float.compare(var200, var207)
                                            : -1)
                                    : 0;
                    if (var208 > 0) {
                        AuraRotationController.setRotationAnglesBody(
                                controller, rotationYawResult, rotationPitchResult);
                        return;
                    }

                    $vm$3618642897d9dcbb(instance, var188, var189, var200);
                }

                if (!((CustomAuraRotation) instance).字忥) {
                    Object profile3 = ((CustomAuraRotation) instance).profile;
                    float curveTime6 = ((CustomAuraRotation) instance).curveTime;

                    float hitT =
                            ((CustomRotationProfile) ((CustomAuraRotation) instance).profile).hitT;
                    float var214 = Math.min(curveTime6, hitT);
                    float CustomRotationProfileValue =
                            CustomRotationProfile.valueBody(profile3, var214);
                    float curveScale = ((CustomAuraRotation) instance).curveScale;
                    float var217 = CustomRotationProfileValue * curveScale;

                    float var219 = ((CustomAuraRotation) instance).字忩 * var217;

                    float var222 =
                            CustomRotationProfile.getBody(
                                    ((CustomAuraRotation) instance).profile, "yawFactor");

                    float var225 = (var219 * var222) / 100.0F;
                    var16 = var190 - var225;

                    float var227 = ((CustomAuraRotation) instance).字忪 * var217;

                    float var230 =
                            CustomRotationProfile.getBody(
                                    ((CustomAuraRotation) instance).profile, "pitchFactor");

                    float var233 = (var227 * var230) / 100.0F;
                    var17 = var186 - var233;
                    float curveTime7 = ((CustomAuraRotation) instance).curveTime;

                    float hitT2 =
                            ((CustomRotationProfile) ((CustomAuraRotation) instance).profile).hitT;
                    int var237 =
                            curveTime7 != hitT2
                                    ? (!Float.isNaN(curveTime7) && !Float.isNaN(hitT2)
                                            ? Float.compare(curveTime7, hitT2)
                                            : -1)
                                    : 0;
                    if (var237 >= 0) {
                        int var241 = ((CustomAuraRotation) instance).字忯 + 1;
                        ((CustomAuraRotation) instance).字忯 = var241;

                        if (((CustomAuraRotation) instance).字忯 == 1) {
                            if (CustomRotationProfile.enabledBody(
                                    ((CustomAuraRotation) instance).profile, "overshoot")) {
                                float var250 =
                                        ((CustomAuraRotation) instance).random.nextFloat() * 100.0F;

                                float var253 =
                                        CustomRotationProfile.getBody(
                                                ((CustomAuraRotation) instance).profile,
                                                "overshootChance");
                                int var254 =
                                        var250 != var253
                                                ? (!Float.isNaN(var250) && !Float.isNaN(var253)
                                                        ? Float.compare(var250, var253)
                                                        : 1)
                                                : 0;
                                if (var254 < 0) {
                                    ((CustomAuraRotation) instance).overshooting = true;

                                    ((CustomAuraRotation) instance).字忴 = 0;
                                }
                            }
                        }

                        float var259 =
                                CustomRotationProfile.getBody(
                                        ((CustomAuraRotation) instance).profile, "hitWindow");

                        int var261 =
                                var259 != 0.0F
                                        ? (!Float.isNaN(var259) && !Float.isNaN(0.0F)
                                                ? Float.compare(var259, 0.0F)
                                                : -1)
                                        : 0;
                        if (var261 > 0) {
                            float var263 = ((CustomAuraRotation) instance).字忯;
                            int var264 =
                                    var263 != var259
                                            ? (!Float.isNaN(var263) && !Float.isNaN(var259)
                                                    ? Float.compare(var263, var259)
                                                    : -1)
                                            : 0;
                            if (var264 > 0) {
                                $vm$861da41ae88cc866(
                                        instance,
                                        eyePosition,
                                        var4,
                                        rotationYawResult,
                                        rotationPitchResult);
                                float curveTime8 = Float.intBitsToFloat(2143289344);
                                ((CustomAuraRotation) instance).curveTime = curveTime8;
                            }
                        }
                    }

                    if (((CustomAuraRotation) instance).overshooting) {
                        float var267 = $vm$ed44f9c106fc0088(instance);

                        float var269 = ((CustomAuraRotation) instance).字忩 * var267;
                        var16 -= var269;

                        float var271 = ((CustomAuraRotation) instance).字忪 * var267;
                        var17 -= var271;
                    }

                    if (!Float.isNaN(((CustomAuraRotation) instance).curveTime)) {
                        float curveTime9 = ((CustomAuraRotation) instance).curveTime;

                        float hitT3 =
                                ((CustomRotationProfile) ((CustomAuraRotation) instance).profile)
                                        .hitT;
                        int var277 =
                                curveTime9 != hitT3
                                        ? (!Float.isNaN(curveTime9) && !Float.isNaN(hitT3)
                                                ? Float.compare(curveTime9, hitT3)
                                                : 1)
                                        : 0;
                        if (var277 < 0) {
                            float hitT4 =
                                    ((CustomRotationProfile)
                                                    ((CustomAuraRotation) instance).profile)
                                            .hitT;
                            float curveTime10 = ((CustomAuraRotation) instance).curveTime;
                            float var284 = $vm$8a3150a19462b931(instance, eyePosition, var4);
                            float var285 = curveTime10 + var284;
                            float curveTime11 = Math.min(hitT4, var285);
                            ((CustomAuraRotation) instance).curveTime = curveTime11;
                        }
                    }
                } else {
                    int var287 = ((CustomAuraRotation) instance).字忰;
                    float var292;
                    if (var287 > 0) {
                        int var291 = ((CustomAuraRotation) instance).字忰 - 1;
                        ((CustomAuraRotation) instance).字忰 = var291;
                        var292 = 0.0F;
                    } else {
                        int choiceResult =
                                CustomRotationProfile.choiceBody(
                                        ((CustomAuraRotation) instance).profile, "afterHit");
                        switch (choiceResult) {
                            case 1:
                                var292 = 0.0F;
                                break;
                            case 2:
                                float var298 =
                                        CustomRotationProfile.getBody(
                                                ((CustomAuraRotation) instance).profile,
                                                "awayFixed");
                                float curveTime12 = ((CustomAuraRotation) instance).curveTime;

                                float hitT5 =
                                        ((CustomRotationProfile)
                                                        ((CustomAuraRotation) instance).profile)
                                                .hitT;
                                float var302 = curveTime12 - hitT5;

                                float hitT6 =
                                        ((CustomRotationProfile)
                                                        ((CustomAuraRotation) instance).profile)
                                                .hitT;
                                float var307 = 12.0F - hitT6;
                                float var308 = Math.max(1.0F, var307);

                                float var310 = $vm$e82dc420c3667bb5(var302 / var308);
                                var292 = var298 * var310;
                                break;
                            default:
                                Object profile4 = ((CustomAuraRotation) instance).profile;
                                float curveTime13 = ((CustomAuraRotation) instance).curveTime;
                                float CustomRotationProfileValue2 =
                                        CustomRotationProfile.valueBody(profile4, curveTime13);

                                float var316 =
                                        CustomRotationProfile.getBody(
                                                ((CustomAuraRotation) instance).profile,
                                                "awayScale");

                                var292 = (CustomRotationProfileValue2 * var316) / 100.0F;
                        }

                        float curveTime14 = ((CustomAuraRotation) instance).curveTime;

                        int var321 =
                                curveTime14 != 12.0F
                                        ? (!Float.isNaN(curveTime14) && !Float.isNaN(12.0F)
                                                ? Float.compare(curveTime14, 12.0F)
                                                : 1)
                                        : 0;
                        if (var321 < 0) {
                            float curveTime15 = ((CustomAuraRotation) instance).curveTime;
                            float var326 = $vm$8a3150a19462b931(instance, eyePosition, var4);
                            float var327 = curveTime15 + var326;
                            float curveTime16 = Math.min(12.0F, var327);
                            ((CustomAuraRotation) instance).curveTime = curveTime16;
                        }
                    }

                    label346:
                    {
                        if (CustomRotationProfile.choiceBody(
                                        ((CustomAuraRotation) instance).profile, "afterHit")
                                == 3) {
                            if (((CustomAuraRotation) instance).字忰 == 0) {
                                float curveTime17 = ((CustomAuraRotation) instance).curveTime;

                                int var336 =
                                        curveTime17 != 12.0F
                                                ? (!Float.isNaN(curveTime17) && !Float.isNaN(12.0F)
                                                        ? Float.compare(curveTime17, 12.0F)
                                                        : 1)
                                                : 0;
                                if (var336 < 0) {
                                    break label346;
                                }
                            }
                        }

                        float var338 = ((CustomAuraRotation) instance).字快 * var292;
                        var16 = var190 + var338;

                        float var340 = ((CustomAuraRotation) instance).字忬 * var292;
                        var17 = var186 + var340;
                    }

                    float curveTime18 = ((CustomAuraRotation) instance).curveTime;

                    int var343 =
                            curveTime18 != 12.0F
                                    ? (!Float.isNaN(curveTime18) && !Float.isNaN(12.0F)
                                            ? Float.compare(curveTime18, 12.0F)
                                            : -1)
                                    : 0;
                    if (var343 >= 0) {
                        if (CustomRotationProfile.enabledBody(
                                ((CustomAuraRotation) instance).profile, "restartAfterHit")) {
                            ((CustomAuraRotation) instance).字忥 = false;
                            float curveTime19 = Float.intBitsToFloat(2143289344);
                            ((CustomAuraRotation) instance).curveTime = curveTime19;
                        }
                    }
                }

                float var350 = MathHelper.wrapDegrees(var16 - rotationYawResult);
                float var351 = var17 - rotationPitchResult;
                CustomAuraRotation.Special special = ((CustomAuraRotation) instance).special;
                CustomAuraRotation.Special none2 = CustomAuraRotation.Special.NONE;
                if (special == none2) {
                    boolean overshooting = ((CustomAuraRotation) instance).overshooting;
                    label281:
                    if (!overshooting) {
                        if (!((CustomAuraRotation) instance).字忥) {
                            float curveTime20 = ((CustomAuraRotation) instance).curveTime;

                            float hitT7 =
                                    ((CustomRotationProfile)
                                                    ((CustomAuraRotation) instance).profile)
                                            .hitT;
                            int var359 =
                                    curveTime20 != hitT7
                                            ? (!Float.isNaN(curveTime20) && !Float.isNaN(hitT7)
                                                    ? Float.compare(curveTime20, hitT7)
                                                    : -1)
                                            : 0;
                            if (var359 < 0) {
                                break label281;
                            }
                        }

                        float var361 = var350 * var350;
                        float var363 = var351 * var351;

                        double var367 = Math.sqrt((double) (var361 + var363));

                        double var372 =
                                CustomRotationProfile.getBody(
                                        ((CustomAuraRotation) instance).profile, "lostError");
                        int var374 =
                                var367 != var372
                                        ? (!Double.isNaN(var367) && !Double.isNaN(var372)
                                                ? Double.compare(var367, var372)
                                                : -1)
                                        : 0;
                        if (var374 > 0) {
                            if (CustomRotationProfile.choiceBody(
                                            ((CustomAuraRotation) instance).profile, "afterHit")
                                    != 3) {
                                $vm$3618642897d9dcbb(instance, var188, var189, var200);
                                var16 = rotationYawResult;
                                var17 = rotationPitchResult;
                            }
                        }
                    }
                }

                CustomAuraRotation.Special special2 = ((CustomAuraRotation) instance).special;
                CustomAuraRotation.Special none3 = CustomAuraRotation.Special.NONE;
                if (special2 != none3) {
                    float var385 = ((CustomAuraRotation) instance).specialTicks + 1;

                    float specialDuration = ((CustomAuraRotation) instance).specialDuration;
                    float var388 = var385 / specialDuration;
                    float var389 = Math.min(1.0F, var388);

                    int var391 = ((CustomAuraRotation) instance).special.ordinal();
                    switch (var391) {
                        case 1:
                            float var394 =
                                    ((CustomAuraRotation) instance).specialDirection * 360.0F;
                            float var395 = $vm$e8a9d6410c332c1b(var389);
                            float var396 = var394 * var395;
                            var16 = var190 + var396;
                            break;
                        case 2:
                            float var397 = $vm$e82dc420c3667bb5(var389);

                            float var400 =
                                    CustomRotationProfile.getBody(
                                            ((CustomAuraRotation) instance).profile,
                                            "lookDownPitch");
                            var17 = MathHelper.lerp(var397, var186, var400);
                            break;
                        case 3:
                            float specialDirection =
                                    ((CustomAuraRotation) instance).specialDirection;

                            float var404 =
                                    CustomRotationProfile.getBody(
                                            ((CustomAuraRotation) instance).profile,
                                            "lookAsideAngle");
                            float var405 = specialDirection * var404;
                            float var406 = $vm$e82dc420c3667bb5(var389);
                            float var407 = var405 * var406;
                            var16 = var190 + var407;
                    }

                    int specialTicks = ((CustomAuraRotation) instance).specialTicks + 1;
                    ((CustomAuraRotation) instance).specialTicks = specialTicks;
                    int specialDuration2 = ((CustomAuraRotation) instance).specialDuration;
                    if (specialTicks >= specialDuration2) {
                        CustomAuraRotation.Special none4 = CustomAuraRotation.Special.NONE;
                        ((CustomAuraRotation) instance).special = none4;
                    }
                }

                boolean var424;
                label260:
                {
                    if (!((CustomAuraRotation) instance).字忥) {
                        float curveTime21 = ((CustomAuraRotation) instance).curveTime;

                        float hitT8 =
                                ((CustomRotationProfile) ((CustomAuraRotation) instance).profile)
                                        .hitT;
                        int var423 =
                                curveTime21 != hitT8
                                        ? (!Float.isNaN(curveTime21) && !Float.isNaN(hitT8)
                                                ? Float.compare(curveTime21, hitT8)
                                                : -1)
                                        : 0;
                        if (var423 >= 0) {
                            var424 = true;
                            break label260;
                        }
                    }

                    var424 = false;
                }

                Object var425 = $vm$afa82a447a042051(instance, var424);

                float var427 = ((float[]) var425)[0];
                float var428 = var16 + var427;

                float var430 = ((float[]) var425)[1];
                float var431 = var17 + var430;
                CustomAuraRotation.Special special3 = ((CustomAuraRotation) instance).special;
                CustomAuraRotation.Special spin = CustomAuraRotation.Special.SPIN;
                boolean var435;
                var435 = special3 == spin;

                $vm$2c2e06d29fabc6e1(
                        instance,
                        controller,
                        rotationYawResult,
                        rotationPitchResult,
                        var428,
                        var431,
                        var435);
            }
        }
    }

    public static boolean attackAllowedBody(Object instance) {
        if (((CustomAuraRotation) instance).profile == null) {
            return true;
        } else {
            if (!(!((CustomAuraRotation) instance).paused)) return false;
            if (!(((CustomAuraRotation) instance).delayTicks <= 0)) return false;
            CustomAuraRotation.Special special = ((CustomAuraRotation) instance).special;
            CustomAuraRotation.Special none = CustomAuraRotation.Special.NONE;
            if (!(special == none)) return false;
            if (!(!((CustomAuraRotation) instance).overshooting)) return false;
            float targetTicks = ((CustomAuraRotation) instance).targetTicks;
            float var23 =
                    CustomRotationProfile.getBody(
                            ((CustomAuraRotation) instance).profile, "firstHitDelay");
            int var24 =
                    targetTicks != var23
                            ? (!Float.isNaN(targetTicks) && !Float.isNaN(var23)
                                    ? Float.compare(targetTicks, var23)
                                    : 1)
                            : 0;
            if (var24 < 0) {
                return false;
            }
            if (CustomRotationProfile.enabledBody(
                    ((CustomAuraRotation) instance).profile, "waitCurve")) {
                if (!((CustomAuraRotation) instance).字忥) {
                    if (Float.isNaN(((CustomAuraRotation) instance).curveTime)) {
                        return false;
                    }

                    float curveTime = ((CustomAuraRotation) instance).curveTime;

                    float hitT =
                            ((CustomRotationProfile) ((CustomAuraRotation) instance).profile).hitT;
                    int var35 =
                            curveTime != hitT
                                    ? (!Float.isNaN(curveTime) && !Float.isNaN(hitT)
                                            ? Float.compare(curveTime, hitT)
                                            : 1)
                                    : 0;
                    if (var35 < 0) {
                        return false;
                    }
                }
            }
            float var39 =
                    CustomRotationProfile.getBody(
                            ((CustomAuraRotation) instance).profile, "hitWindow");
            int var41 =
                    var39 != 0.0F
                            ? (!Float.isNaN(var39) && !Float.isNaN(0.0F)
                                    ? Float.compare(var39, 0.0F)
                                    : 1)
                            : 0;
            if (!(var41 > 0)) return true;
            if (!(!((CustomAuraRotation) instance).字忥)) return true;
            float var44 = ((CustomAuraRotation) instance).字忯;
            int var45 =
                    var44 != var39
                            ? (!Float.isNaN(var44) && !Float.isNaN(var39)
                                    ? Float.compare(var44, var39)
                                    : 1)
                            : 0;
            return !(var45 > 0);
        }
    }

    public static void onAttackBody(Object instance) {
        if (((CustomAuraRotation) instance).profile != null) {
            if (((CustomAuraRotation) instance).aimPoint != null) {
                ((CustomAuraRotation) instance).字忥 = true;

                ((CustomAuraRotation) instance).overshooting = false;

                float hitT = ((CustomRotationProfile) ((CustomAuraRotation) instance).profile).hitT;
                ((CustomAuraRotation) instance).curveTime = hitT;

                int var22 =
                        Math.round(
                                CustomRotationProfile.getBody(
                                        ((CustomAuraRotation) instance).profile, "afterHitDelay"));
                ((CustomAuraRotation) instance).字忰 = var22;

                int choiceResult =
                        CustomRotationProfile.choiceBody(
                                ((CustomAuraRotation) instance).profile, "awaySide");

                float var33 =
                        (float)
                                Math.toRadians(
                                        (double)
                                                CustomRotationProfile.getBody(
                                                        ((CustomAuraRotation) instance).profile,
                                                        "awayTilt"));

                float var37 = (float) ((CustomAuraRotation) instance).random.nextGaussian();
                float var38 = var33 * var37;
                switch (choiceResult) {
                    case 1:
                        float var39 = -1.0F;
                        ((CustomAuraRotation) instance).字快 = var39;

                        ((CustomAuraRotation) instance).字忬 = 0.0F;
                        break;
                    case 2:
                        ((CustomAuraRotation) instance).字快 = 1.0F;

                        ((CustomAuraRotation) instance).字忬 = 0.0F;
                        break;
                    case 3:
                        ((CustomAuraRotation) instance).字快 = 0.0F;
                        float var44 = -1.0F;
                        ((CustomAuraRotation) instance).字忬 = var44;
                        break;
                    case 4:
                        ((CustomAuraRotation) instance).字快 = 0.0F;

                        ((CustomAuraRotation) instance).字忬 = 1.0F;
                        break;
                    default:
                        boolean var48 = ((CustomAuraRotation) instance).random.nextBoolean();
                        float var49;
                        if (var48) {
                            var49 = 1.0F;
                        } else {
                            var49 = -1.0F;
                        }

                        float var54 = (float) Math.cos((double) var38);
                        float var55 = var49 * var54;
                        ((CustomAuraRotation) instance).字快 = var55;

                        float var60 = (float) Math.sin((double) var38);
                        ((CustomAuraRotation) instance).字忬 = var60;
                }

                boolean var68;
                label101:
                {
                    int choiceResult2 =
                            CustomRotationProfile.choiceBody(
                                    ((CustomAuraRotation) instance).profile, "newPoint");

                    label89:
                    if (choiceResult2 != 1) {
                        if (choiceResult2 == 0) {
                            if (!((AimPoint) ((CustomAuraRotation) instance).aimPoint)
                                    .holdAfterHit) {
                                break label89;
                            }
                        }

                        var68 = false;
                        break label101;
                    }

                    var68 = true;
                }

                ((CustomAuraRotation) instance).字忦 = var68;

                if (CustomRotationProfile.enabledBody(
                        ((CustomAuraRotation) instance).profile, "spin")) {
                    float var75 = ((CustomAuraRotation) instance).random.nextFloat() * 100.0F;

                    float var78 =
                            CustomRotationProfile.getBody(
                                    ((CustomAuraRotation) instance).profile, "spinChance");
                    int var79 =
                            var75 != var78
                                    ? (!Float.isNaN(var75) && !Float.isNaN(var78)
                                            ? Float.compare(var75, var78)
                                            : 1)
                                    : 0;
                    if (var79 < 0) {
                        CustomAuraRotation.Special spin = CustomAuraRotation.Special.SPIN;

                        int var85 =
                                Math.round(
                                        CustomRotationProfile.getBody(
                                                ((CustomAuraRotation) instance).profile,
                                                "spinTicks"));
                        $vm$d8560d8d36bbb51a(instance, spin, var85);
                        return;
                    }
                }

                if (CustomRotationProfile.enabledBody(
                        ((CustomAuraRotation) instance).profile, "lookDown")) {
                    float var92 = ((CustomAuraRotation) instance).random.nextFloat() * 100.0F;

                    float var95 =
                            CustomRotationProfile.getBody(
                                    ((CustomAuraRotation) instance).profile, "lookDownChance");
                    int var96 =
                            var92 != var95
                                    ? (!Float.isNaN(var92) && !Float.isNaN(var95)
                                            ? Float.compare(var92, var95)
                                            : 1)
                                    : 0;
                    if (var96 < 0) {
                        CustomAuraRotation.Special down = CustomAuraRotation.Special.DOWN;

                        int var102 =
                                Math.round(
                                        CustomRotationProfile.getBody(
                                                ((CustomAuraRotation) instance).profile,
                                                "lookDownTicks"));
                        $vm$d8560d8d36bbb51a(instance, down, var102);
                        return;
                    }
                }

                if (CustomRotationProfile.enabledBody(
                        ((CustomAuraRotation) instance).profile, "lookAside")) {
                    float var109 = ((CustomAuraRotation) instance).random.nextFloat() * 100.0F;

                    float var112 =
                            CustomRotationProfile.getBody(
                                    ((CustomAuraRotation) instance).profile, "lookAsideChance");
                    int var113 =
                            var109 != var112
                                    ? (!Float.isNaN(var109) && !Float.isNaN(var112)
                                            ? Float.compare(var109, var112)
                                            : 1)
                                    : 0;
                    if (var113 < 0) {
                        CustomAuraRotation.Special aside = CustomAuraRotation.Special.ASIDE;

                        int var119 =
                                Math.round(
                                        CustomRotationProfile.getBody(
                                                ((CustomAuraRotation) instance).profile,
                                                "lookAsideTicks"));
                        $vm$d8560d8d36bbb51a(instance, aside, var119);
                    }
                }

                return;
            }
        }
    }

    public static void resetBody(Object instance) {
        ((CustomAuraRotation) instance).targetId = -1;

        ((CustomAuraRotation) instance).target = (Object) null;

        ((CustomAuraRotation) instance).aimPoint = (Object) null;

        ((CustomAuraRotation) instance).字忥 = false;

        ((CustomAuraRotation) instance).字忦 = false;

        ((CustomAuraRotation) instance).overshooting = false;
        CustomAuraRotation.Special none = CustomAuraRotation.Special.NONE;
        ((CustomAuraRotation) instance).special = none;

        ((CustomAuraRotation) instance).curveTime = 0.0F;

        ((CustomAuraRotation) instance).accelerationSpeed = 0.0F;
    }

    public static void $vm$213208d75c5df248(Object var0) {
        if (((CustomAuraRotation) var0).aimPoint == null) {
            ((CustomAuraRotation) var0).字忣 = 0.0;
            ((CustomAuraRotation) var0).字忢 = 0.0;
        } else {
            double var20 = Math.sqrt(((CustomAuraRotation) var0).random.nextDouble());

            double spread = ((AimPoint) ((CustomAuraRotation) var0).aimPoint).spread;
            double var26 = var20 * spread;

            double var35 =
                    ((double)
                                    CustomRotationProfile.getBody(
                                            ((CustomAuraRotation) var0).profile, "spreadScale"))
                            / 100.0;
            double var37 = var26 * var35;

            double var40 = ((CustomAuraRotation) var0).random.nextDouble();
            double pi = Math.PI;

            double var48 = (var40 * pi) * 2.0;

            double var52 = Math.cos(var48) * var37;
            ((CustomAuraRotation) var0).字忢 = var52;

            double var56 = Math.sin(var48) * var37;
            ((CustomAuraRotation) var0).字忣 = var56;
        }
    }

    public static void $vm$2c2e06d29fabc6e1(
            Object var0,
            Object var1,
            float var2,
            float var3,
            float var4,
            float var5,
            boolean var6) {
        boolean var20 = var6;
        float var23;
        if (var20) {
            var23 = var4 - var2;
        } else {
            var23 = MathHelper.wrapDegrees(var4 - var2);
        }

        float var25;
        label160:
        {
            var25 = var5 - var3;
            float var27 = var23 * var23;
            float var29 = var25 * var25;

            float var35 = (float) Math.sqrt((double) (var27 + var29));

            float var38 =
                    CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "snapClose");

            float var41 =
                    CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "deadzone");

            int var43 =
                    var38 != 0.0F
                            ? (!Float.isNaN(var38) && !Float.isNaN(0.0F)
                                    ? Float.compare(var38, 0.0F)
                                    : -1)
                            : 0;
            if (var43 > 0) {
                int var44 =
                        var35 != var38
                                ? (!Float.isNaN(var35) && !Float.isNaN(var38)
                                        ? Float.compare(var35, var38)
                                        : 1)
                                : 0;
                if (var44 <= 0) {
                    break label160;
                }
            }

            int var46 =
                    var41 != 0.0F
                            ? (!Float.isNaN(var41) && !Float.isNaN(0.0F)
                                    ? Float.compare(var41, 0.0F)
                                    : -1)
                            : 0;
            if (var46 > 0) {
                int var47 =
                        var35 != var41
                                ? (!Float.isNaN(var35) && !Float.isNaN(var41)
                                        ? Float.compare(var35, var41)
                                        : 1)
                                : 0;
                if (var47 < 0) {
                    var23 = 0.0F;
                    var25 = 0.0F;
                }
            }
        }

        float var50 = CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "maxYaw");

        float var53 =
                CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "maxPitch");
        if (!var20) {
            int var55 =
                    var50 != 0.0F
                            ? (!Float.isNaN(var50) && !Float.isNaN(0.0F)
                                    ? Float.compare(var50, 0.0F)
                                    : -1)
                            : 0;
            if (var55 > 0) {
                float var56 = -var50;
                var23 = MathHelper.clamp(var23, var56, var50);
            }
        }

        int var58 =
                var53 != 0.0F
                        ? (!Float.isNaN(var53) && !Float.isNaN(0.0F)
                                ? Float.compare(var53, 0.0F)
                                : -1)
                        : 0;
        if (var58 > 0) {
            float var59 = -var53;
            var25 = MathHelper.clamp(var25, var59, var53);
        }

        float var62 = CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "accel");
        float var64 = var23 * var23;
        float var66 = var25 * var25;

        float accelerationSpeed = (float) Math.sqrt((double) (var64 + var66));

        int var74 =
                var62 != 0.0F
                        ? (!Float.isNaN(var62) && !Float.isNaN(0.0F)
                                ? Float.compare(var62, 0.0F)
                                : -1)
                        : 0;
        if (var74 > 0) {
            float var76 = ((CustomAuraRotation) var0).accelerationSpeed + var62;
            int var77 =
                    accelerationSpeed != var76
                            ? (!Float.isNaN(accelerationSpeed) && !Float.isNaN(var76)
                                    ? Float.compare(accelerationSpeed, var76)
                                    : -1)
                            : 0;
            if (var77 > 0) {
                int var79 =
                        accelerationSpeed != 1.0E-4F
                                ? (!Float.isNaN(accelerationSpeed) && !Float.isNaN(1.0E-4F)
                                        ? Float.compare(accelerationSpeed, 1.0E-4F)
                                        : -1)
                                : 0;
                if (var79 > 0) {
                    float var82 =
                            (((CustomAuraRotation) var0).accelerationSpeed + var62)
                                    / accelerationSpeed;
                    var23 *= var82;
                    var25 *= var82;

                    accelerationSpeed = ((CustomAuraRotation) var0).accelerationSpeed + var62;
                }
            }
        }

        ((CustomAuraRotation) var0).accelerationSpeed = accelerationSpeed;

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "gcd")) {
            var23 = MouseRotationQuantizer.quantizeDelta(var23);
            var25 = MouseRotationQuantizer.quantizeDelta(var25);
        }

        float var87 = var3 + var25;

        float var90 = CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "pitchUp");

        float var93 =
                CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "pitchDown");
        float var94 = MathHelper.clamp(var87, var90, var93);
        float var95 = var2 + var23;
        AuraRotationController.setRotationAnglesBody(var1, var95, var94);
    }

    public static int $vm$2e0a66cec7509593(Object var0, Object var1) {
        double x = ((ClientPlayerEntity) var0).getX();
        double x2 = ((LivingEntity) var1).getX();
        double var17 = x - x2;
        double z = ((ClientPlayerEntity) var0).getZ();
        double z2 = ((LivingEntity) var1).getZ();

        float var31 = ((float) Math.toDegrees(Math.atan2(z - z2, var17))) - 90.0F;
        float yBodyRot = ((LivingEntity) var1).bodyYaw;

        float var35 = Math.abs(MathHelper.wrapDegrees(var31 - yBodyRot));

        int var37 =
                var35 != 45.0F
                        ? (!Float.isNaN(var35) && !Float.isNaN(45.0F)
                                ? Float.compare(var35, 45.0F)
                                : 1)
                        : 0;
        byte var38;
        if (var37 <= 0) {
            var38 = 0;
        } else {
            int var40 =
                    var35 != 135.0F
                            ? (!Float.isNaN(var35) && !Float.isNaN(135.0F)
                                    ? Float.compare(var35, 135.0F)
                                    : -1)
                            : 0;
            if (var40 >= 0) {
                var38 = 2;
            } else {
                var38 = 1;
            }
        }

        return var38;
    }

    public static void $vm$3618642897d9dcbb(Object var0, float var1, float var2, float var3) {
        ((CustomAuraRotation) var0).字忥 = false;

        ((CustomAuraRotation) var0).overshooting = false;

        ((CustomAuraRotation) var0).字忯 = 0;

        ((CustomAuraRotation) var0).curveTime = 0.0F;

        float CustomRotationProfileValue =
                CustomRotationProfile.valueBody(((CustomAuraRotation) var0).profile, 0.0F);
        float var24 = Math.abs(CustomRotationProfileValue);

        int var26 =
                var24 != 0.5F
                        ? (!Float.isNaN(var24) && !Float.isNaN(0.5F)
                                ? Float.compare(var24, 0.5F)
                                : 1)
                        : 0;
        float curveScale;
        if (var26 < 0) {
            curveScale = 1.0F;
        } else {
            curveScale = var3 / CustomRotationProfileValue;
        }

        ((CustomAuraRotation) var0).curveScale = curveScale;

        int var29 =
                var3 != 0.001F
                        ? (!Float.isNaN(var3) && !Float.isNaN(0.001F)
                                ? Float.compare(var3, 0.001F)
                                : 1)
                        : 0;
        if (var29 < 0) {
            ((CustomAuraRotation) var0).字忩 = 1.0F;

            ((CustomAuraRotation) var0).字忪 = 0.0F;
        } else {
            float var32 = var1 / var3;
            ((CustomAuraRotation) var0).字忩 = var32;
            float var33 = var2 / var3;
            ((CustomAuraRotation) var0).字忪 = var33;
        }
    }

    public static Object $vm$46d36f45648f6176(Object var0, Object var1, Object var2, boolean var3) {
        boolean var13 = var3;
        Box var17 = AuraRotationController.effectiveBox((LivingEntity) var2);

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "predict")) {
            if (!AuraRotationController.isTracking((LivingEntity) var2)) {
                double var25 =
                        CustomRotationProfile.getBody(
                                ((CustomAuraRotation) var0).profile, "predictTicks");

                if (CustomRotationProfile.enabledBody(
                        ((CustomAuraRotation) var0).profile, "pingPredict")) {
                    ClientPlayNetworkHandler connection = MinecraftClient.getInstance().getNetworkHandler();
                    PlayerListEntry var32;
                    if (connection == null) {
                        var32 = null;
                    } else {
                        ClientPlayNetworkHandler connection2 = MinecraftClient.getInstance().getNetworkHandler();

                        UUID uuid = MinecraftClient.getInstance().player.getUuid();
                        var32 = connection2.getPlayerListEntry(uuid);
                    }

                    if (var32 != null) {
                        double var45 = ((double) var32.getLatency()) / 50.0;
                        double var47 = Math.min(10.0, var45);
                        var25 += var47;
                    }
                }

                Vec3d var49 = ((LivingEntity) var2).getEntityPos();
                double xo = ((LivingEntity) var2).lastX;
                double yo = ((LivingEntity) var2).lastY;
                double zo = ((LivingEntity) var2).lastZ;

                Vec3d var57 = var49.subtract(xo, yo, zo).multiply(var25);
                var17 = var17.offset(var57);
            }
        }

        Vec3d center = var17.getCenter();
        double x = center.x;
        double x2 = ((Vec3d) var1).x;
        double var63 = x - x2;
        double z = center.z;
        double z2 = ((Vec3d) var1).z;
        double var69 = z - z2;
        double var73 = var63 * var63;
        double var77 = var69 * var69;

        double var81 = Math.sqrt(var73 + var77);

        int var85 =
                var81 != 1.0E-6
                        ? (!Double.isNaN(var81) && !Double.isNaN(1.0E-6)
                                ? Double.compare(var81, 1.0E-6)
                                : 1)
                        : 0;
        double var86;
        if (var85 < 0) {
            var86 = 1.0;
        } else {
            var86 = (-var69) / var81;
        }

        int var92 =
                var81 != 1.0E-6
                        ? (!Double.isNaN(var81) && !Double.isNaN(1.0E-6)
                                ? Double.compare(var81, 1.0E-6)
                                : 1)
                        : 0;
        double var93;
        if (var92 < 0) {
            var93 = 0.0;
        } else {
            var93 = var63 / var81;
        }

        double xsize = var17.getLengthX();
        double zsize = var17.getLengthZ();
        double var99 = Math.min(xsize, zsize);

        double var104 =
                CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "margin");
        Object aimPoint = ((CustomAuraRotation) var0).aimPoint;
        float var107;
        if (aimPoint == null) {
            var107 = 0.0F;
        } else {
            var107 = ((AimPoint) ((CustomAuraRotation) var0).aimPoint).u;
        }

        Object aimPoint2 = ((CustomAuraRotation) var0).aimPoint;
        float var110;
        if (aimPoint2 == null) {
            var110 = 0.6F;
        } else {
            var110 = ((AimPoint) ((CustomAuraRotation) var0).aimPoint).v;
        }

        float var114 =
                CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "sideBias");

        double var118 = ((double) (var107 + var114)) * var99;

        double var126 = ((-var99) / 2.0) + var104;

        double var132 = (var99 / 2.0) - var104;
        double var134 = MathHelper.clamp(var118, var126, var132);
        double var136;
        if (var13) {
            var136 = ((CustomAuraRotation) var0).字忢;
        } else {
            var136 = 0.0;
        }

        double var138 = var134 + var136;
        double minY = var17.minY;

        float var144 =
                CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "headBias");

        double var149 = MathHelper.clamp(var110 + var144, 0.0F, 1.0F);
        double ysize = var17.getLengthY();
        double var153 = var149 * ysize;
        double var155 = minY + var153;
        double var157;
        if (var13) {
            var157 = ((CustomAuraRotation) var0).字忣;
        } else {
            var157 = 0.0;
        }

        double var159 = var155 + var157;
        ClassInitialization.ensureInitialized(Vec3d.class);
        double x3 = center.x;
        double var163 = var86 * var138;
        double var165 = x3 + var163;

        double var169 = var17.minY + var104;

        double var173 = var17.maxY - var104;
        double var175 = MathHelper.clamp(var159, var169, var173);
        double z3 = center.z;
        double var179 = var93 * var138;
        double var181 = z3 + var179;
        return new Vec3d(var165, var175, var181);
    }

    public static float $vm$692b4a0ad9ce4a66(Object var0, Object var1, float var2, float var3) {
        Vec3d var17 = ((Vec3d) var1).subtract((Vec3d) var0);
        double x = var17.x;
        double x2 = var17.x;
        double var22 = x * x2;
        double z = var17.z;
        double z2 = var17.z;
        double var28 = z * z2;

        double var32 = Math.sqrt(var22 + var28);
        double z3 = var17.z;
        double x3 = var17.x;

        float var44 = ((float) Math.toDegrees(Math.atan2(z3, x3))) - 90.0F;

        float var53 = (float) (-Math.toDegrees(Math.atan2(var17.y, var32)));

        float var55 = MathHelper.wrapDegrees(var44 - var2);
        float var56 = var53 - var3;
        float var58 = var55 * var55;
        float var60 = var56 * var56;

        return (float) Math.sqrt((double) (var58 + var60));
    }

    public static void $vm$861da41ae88cc866(
            Object var0, Object var1, Object var2, float var3, float var4) {
        Object var16 = var0;
        Object var17 = var1;
        Object var18 = var2;
        float var14 = var3;
        float var15 = var4;
        Object profile = ((CustomAuraRotation) var0).profile;
        Object var20;
        if (profile == null) {
            var20 = List.of();
        } else {
            Object profile2 = ((CustomAuraRotation) var0).profile;
            int pointSet = ((CustomAuraRotation) var0).pointSet;
            var20 = CustomRotationProfile.effectivePointsBody(profile2, pointSet);
        }

        long pointSelectedAtMillis = System.currentTimeMillis();
        ((CustomAuraRotation) var0).pointSelectedAtMillis = pointSelectedAtMillis;

        if (((List) var20).isEmpty()) {
            ((CustomAuraRotation) var0).aimPoint = (Object) null;
        } else {
            AimPoint aimPoint;

            int choiceResult =
                    CustomRotationProfile.choiceBody(((CustomAuraRotation) var0).profile, "pick");
            label92:
            switch (choiceResult) {
                case 1:
                    int var33 = ((CustomAuraRotation) var0).字忡 + 1;
                    int var34 = ((List) var20).size();
                    int var35 = var33 % var34;
                    ((CustomAuraRotation) var0).字忡 = var35;
                    int var36 = ((CustomAuraRotation) var0).字忡;
                    Object var37 = ((List) var20).get(var36);
                    aimPoint = (AimPoint) var37;
                    break;
                case 2:
                    Object first = ((List) var20).getFirst();
                    aimPoint = (AimPoint) first;
                    float maxValue = Float.MAX_VALUE;
                    Iterator var41 = ((List) var20).iterator();

                    while (true) {
                        if (!var41.hasNext()) {
                            break label92;
                        }

                        Object var43 = var41.next();
                        AimPoint aimPoint2 = (AimPoint) var43;
                        ((CustomAuraRotation) var16).aimPoint = aimPoint2;

                        Object var47 = $vm$46d36f45648f6176(var16, var17, var18, false);
                        float var48 = $vm$692b4a0ad9ce4a66(var17, var47, var14, var15);
                        int var49 =
                                var48 != maxValue
                                        ? (!Float.isNaN(var48) && !Float.isNaN(maxValue)
                                                ? Float.compare(var48, maxValue)
                                                : 1)
                                        : 0;
                        if (var49 < 0) {
                            maxValue = var48;
                            aimPoint = aimPoint2;
                        }
                    }
                case 3:
                    ThreadLocalRandom random = ((CustomAuraRotation) var0).random;
                    int var52 = ((List) var20).size();
                    int var53 = random.nextInt(var52);
                    Object var54 = ((List) var20).get(var53);
                    aimPoint = (AimPoint) var54;
                    break;
                default:
                    float var55 = 0.0F;
                    Iterator var56 = ((List) var20).iterator();

                    label77:
                    while (true) {
                        if (!var56.hasNext()) {
                            float var63 = ((CustomAuraRotation) var0).random.nextFloat() * var55;
                            Object last = ((List) var20).getLast();
                            aimPoint = (AimPoint) last;
                            Iterator var65 = ((List) var20).iterator();

                            AimPoint var68;
                            int var71;
                            do {
                                if (!var65.hasNext()) {
                                    break label77;
                                }

                                Object var67 = var65.next();
                                var68 = (AimPoint) var67;
                                float weight = var68.weight;
                                var63 -= weight;

                                var71 =
                                        var63 != 0.0F
                                                ? (!Float.isNaN(var63) && !Float.isNaN(0.0F)
                                                        ? Float.compare(var63, 0.0F)
                                                        : 1)
                                                : 0;
                            } while (var71 > 0);

                            aimPoint = var68;
                            break;
                        }

                        Object var58 = var56.next();

                        float weight2 = ((AimPoint) var58).weight;
                        var55 += weight2;
                    }
            }

            ((CustomAuraRotation) var16).aimPoint = aimPoint;

            if (CustomRotationProfile.enabledBody(
                    ((CustomAuraRotation) var16).profile, "onlyVisible")) {
                if (!$vm$a8b058b887ffa26c(var16, var17, var18)) {
                    Iterator var76 = ((List) var20).iterator();

                    while (true) {
                        if (!var76.hasNext()) {
                            ((CustomAuraRotation) var16).aimPoint = aimPoint;
                            break;
                        }

                        Object var78 = var76.next();
                        AimPoint aimPoint3 = (AimPoint) var78;
                        ((CustomAuraRotation) var16).aimPoint = aimPoint3;

                        if ($vm$a8b058b887ffa26c(var16, var17, var18)) {
                            return;
                        }
                    }
                }
            }

            $vm$213208d75c5df248(var16);
        }
    }

    public static float $vm$8a3150a19462b931(Object var0, Object var1, Object var2) {
        float var19 =
                CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "timeScale")
                        / 100.0F;

        float var24 =
                CustomRotationProfile.getBody(((CustomAuraRotation) var0).profile, "timeRandom")
                        / 100.0F;

        int var26 =
                var24 != 0.0F
                        ? (!Float.isNaN(var24) && !Float.isNaN(0.0F)
                                ? Float.compare(var24, 0.0F)
                                : -1)
                        : 0;
        if (var26 > 0) {
            float var34 = ((((CustomAuraRotation) var0).random.nextFloat() * 2.0F) - 1.0F) * var24;
            float var35 = 1.0F + var34;
            var19 *= var35;
        }

        if (CustomRotationProfile.enabledBody(
                ((CustomAuraRotation) var0).profile, "distanceSlow")) {
            Vec3d center = AuraRotationController.effectiveBox((LivingEntity) var2).getCenter();
            double var41 = ((Vec3d) var1).distanceTo(center);

            int var45 =
                    var41 != 3.0
                            ? (!Double.isNaN(var41) && !Double.isNaN(3.0)
                                    ? Double.compare(var41, 3.0)
                                    : -1)
                            : 0;
            if (var45 > 0) {
                double var50 = 3.0 / var41;

                float var54 = (float) Math.max(0.35, var50);
                var19 *= var54;
            }
        }

        return Math.max(0.05F, var19);
    }

    public static boolean $vm$9492956085d779fa(Object var0, Object var1) {
        MinecraftClient minecraft = MinecraftClient.getInstance();

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "onlyLmb")) {
            if (!minecraft.options.attackKey.isPressed()) {
                return true;
            }
        }

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "onlyWeapon")) {
            ItemStack mainHandItem = ((ClientPlayerEntity) var1).getMainHandStack();
            ComponentType weapon = DataComponentTypes.WEAPON;

            if (!mainHandItem.contains(weapon)) {
                ComponentType piercingWeapon = DataComponentTypes.PIERCING_WEAPON;

                if (!mainHandItem.contains(piercingWeapon)) {
                    ComponentType kineticWeapon = DataComponentTypes.KINETIC_WEAPON;

                    if (!mainHandItem.contains(kineticWeapon)) {
                        return true;
                    }
                }
            }
        }

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "pauseEating")) {
            if (((ClientPlayerEntity) var1).isUsingItem()) {
                return true;
            }
        }

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "pauseScreen")) {
            if (minecraft.currentScreen != null) {
                return true;
            }
        }

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "pauseWater")) {
            if (((ClientPlayerEntity) var1).isTouchingWater()) {
                return true;
            }
        }

        return CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "pauseElytra")
                && ((ClientPlayerEntity) var1).isGliding();
    }

    public static Object $vm$afa82a447a042051(Object var0, boolean var1) {
        float var13;
        float var14;
        label49:
        {
            boolean var11 = var1;
            var13 = 0.0F;
            var14 = 0.0F;

            boolean enabledResult =
                    CustomRotationProfile.enabledBody(
                            ((CustomAuraRotation) var0).profile, "jitter");
            label42:
            if (enabledResult) {
                if (CustomRotationProfile.enabledBody(
                                ((CustomAuraRotation) var0).profile, "jitterOnTarget")
                        && !var11) {
                    if (!((CustomAuraRotation) var0).字忥) {
                        break label42;
                    }
                }

                int var26 =
                        Math.round(
                                CustomRotationProfile.getBody(
                                        ((CustomAuraRotation) var0).profile, "jitterTicks"));
                int var27 = Math.max((byte) 1, var26);

                float var30 =
                        CustomRotationProfile.getBody(
                                ((CustomAuraRotation) var0).profile, "jitterYaw");

                float var33 =
                        CustomRotationProfile.getBody(
                                ((CustomAuraRotation) var0).profile, "jitterPitch");
                boolean var34 = ((CustomAuraRotation) var0).字忥;
                float var39;
                if (var34) {
                    var39 =
                            CustomRotationProfile.getBody(
                                            ((CustomAuraRotation) var0).profile, "jitterHit")
                                    / 100.0F;
                } else {
                    var39 = 1.0F;
                }

                int choiceResult =
                        CustomRotationProfile.choiceBody(
                                ((CustomAuraRotation) var0).profile, "jitterShape");
                if (choiceResult == 0) {
                    double ticks = ((CustomAuraRotation) var0).ticks;
                    double pi = Math.PI;

                    double var53 = (ticks * pi) * 2.0;

                    double var59 = ((double) var27) * 4.0;
                    double var61 = var53 / var59;

                    float var65 = (float) Math.sin(var61);
                    float targetJitterYaw = var30 * var65;
                    ((CustomAuraRotation) var0).targetJitterYaw = targetJitterYaw;

                    float var77 = (float) Math.sin((var61 * 1.37) + 1.1);
                    float targetJitterPitch = var33 * var77;
                    ((CustomAuraRotation) var0).targetJitterPitch = targetJitterPitch;
                } else {
                    int jitterTicks = ((CustomAuraRotation) var0).jitterTicks + 1;
                    ((CustomAuraRotation) var0).jitterTicks = jitterTicks;
                    if (jitterTicks >= var27) {
                        ((CustomAuraRotation) var0).jitterTicks = 0;

                        float var90 = (float) ((CustomAuraRotation) var0).random.nextGaussian();

                        float targetJitterYaw2 = (var30 * var90) * 0.6F;
                        ((CustomAuraRotation) var0).targetJitterYaw = targetJitterYaw2;

                        float var98 = (float) ((CustomAuraRotation) var0).random.nextGaussian();

                        float targetJitterPitch2 = (var33 * var98) * 0.6F;
                        ((CustomAuraRotation) var0).targetJitterPitch = targetJitterPitch2;
                    }
                }

                float var103;
                if (choiceResult == 2) {
                    var103 = 1.0F;
                } else {
                    float var111 =
                            (CustomRotationProfile.getBody(
                                                    ((CustomAuraRotation) var0).profile,
                                                    "jitterSmooth")
                                            / 100.0F)
                                    * 0.85F;
                    var103 = 1.0F - var111;
                }

                float jitterYaw = ((CustomAuraRotation) var0).jitterYaw;
                float targetJitterYaw3 = ((CustomAuraRotation) var0).targetJitterYaw;
                float jitterYaw2 = MathHelper.lerp(var103, jitterYaw, targetJitterYaw3);
                ((CustomAuraRotation) var0).jitterYaw = jitterYaw2;
                float jitterPitch = ((CustomAuraRotation) var0).jitterPitch;
                float targetJitterPitch3 = ((CustomAuraRotation) var0).targetJitterPitch;
                float jitterPitch2 = MathHelper.lerp(var103, jitterPitch, targetJitterPitch3);
                ((CustomAuraRotation) var0).jitterPitch = jitterPitch2;

                float var123 = ((CustomAuraRotation) var0).jitterYaw * var39;
                var13 += var123;

                float var125 = ((CustomAuraRotation) var0).jitterPitch * var39;
                var14 += var125;
                break label49;
            }

            ((CustomAuraRotation) var0).jitterPitch = 0.0F;
            ((CustomAuraRotation) var0).jitterYaw = 0.0F;
        }

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "tremor")) {
            float var134 =
                    CustomRotationProfile.getBody(
                            ((CustomAuraRotation) var0).profile, "tremorAmount");

            float var138 = (float) ((CustomAuraRotation) var0).random.nextGaussian();

            float var141 = (var134 * var138) * 0.5F;
            var13 += var141;

            float var145 = (float) ((CustomAuraRotation) var0).random.nextGaussian();

            float var148 = (var134 * var145) * 0.5F;
            var14 += var148;
        }

        if (CustomRotationProfile.enabledBody(((CustomAuraRotation) var0).profile, "drift")) {
            float var154 =
                    CustomRotationProfile.getBody(
                            ((CustomAuraRotation) var0).profile, "driftAmount");

            double var161 = ((double) ((CustomAuraRotation) var0).ticks) * 0.05;

            double var166 =
                    CustomRotationProfile.getBody(
                            ((CustomAuraRotation) var0).profile, "driftSpeed");

            double var172 = (var161 * var166) / 20.0;

            float var176 = (float) Math.sin(var172);
            float var177 = var154 * var176;
            var13 += var177;

            float var179 = var154 * 0.6F;

            float var186 = (float) Math.cos(var172 * 0.73);
            float var187 = var179 * var186;
            var14 += var187;
        }

        float[] var189 = new float[2];

        var189[0] = var13;

        var189[1] = var14;
        return var189;
    }

    public static void $vm$d8560d8d36bbb51a(Object var0, Object var1, int var2) {
        ((CustomAuraRotation) var0).special = (CustomAuraRotation.Special) var1;

        ((CustomAuraRotation) var0).specialTicks = 0;

        int specialDuration = Math.max((byte) 2, var2);
        ((CustomAuraRotation) var0).specialDuration = specialDuration;
        CustomAuraRotation.Special spin = CustomAuraRotation.Special.SPIN;
        int var21;
        if (var1 == spin) {
            var21 =
                    CustomRotationProfile.choiceBody(
                            ((CustomAuraRotation) var0).profile, "spinDir");
        } else {
            var21 = 0;
        }

        float specialDirection;
        if (var21 == 1) {
            specialDirection = -1.0F;
        } else {
            if (var21 == 2) {
                specialDirection = 1.0F;
            } else {
                if (((CustomAuraRotation) var0).random.nextBoolean()) {
                    specialDirection = 1.0F;
                } else {
                    specialDirection = -1.0F;
                }
            }
        }

        ((CustomAuraRotation) var0).specialDirection = specialDirection;
    }

    public static float $vm$e82dc420c3667bb5(float var0) {
        double pi = Math.PI;

        double var16 = MathHelper.clamp(var0, 0.0F, 1.0F);

        return (float) Math.sin(pi * var16);
    }

    public static float $vm$e8a9d6410c332c1b(float var0) {
        float var13 = MathHelper.clamp(var0, 0.0F, 1.0F);
        float var15 = var13 * var13;

        float var18 = 2.0F * var13;
        float var19 = 3.0F - var18;
        return var15 * var19;
    }

    public static float $vm$ed44f9c106fc0088(Object var0) {
        float var13 =
                CustomRotationProfile.getBody(
                        ((CustomAuraRotation) var0).profile, "overshootAmount");

        int var18 =
                Math.round(
                        CustomRotationProfile.getBody(
                                ((CustomAuraRotation) var0).profile, "overshootTicks"));
        int var19 = Math.max((byte) 1, var18);
        int var21 = ((CustomAuraRotation) var0).字忴;

        int var25 = var21 + 1;
        ((CustomAuraRotation) var0).字忴 = var25;

        float var32;
        if (var21 < 2) {
            float var29 = var21 + 1;

            var32 = (var13 * var29) / 2.0F;
        } else {
            if (CustomRotationProfile.choiceBody(
                            ((CustomAuraRotation) var0).profile, "overshootReturn")
                    == 1) {
                var32 = 0.0F;
            } else {
                float var41 = var21 - 1;
                float var42 = var19;
                float var43 = var41 / var42;

                float var45 = $vm$e8a9d6410c332c1b(Math.min(1.0F, var43));
                float var46 = 1.0F - var45;
                var32 = var13 * var46;
            }
        }

        int var48 =
                var32 != 0.01F
                        ? (!Float.isNaN(var32) && !Float.isNaN(0.01F)
                                ? Float.compare(var32, 0.01F)
                                : 1)
                        : 0;
        if (var48 <= 0) {
            if (var21 >= 2) {
                ((CustomAuraRotation) var0).overshooting = false;
            }
        }

        return var32;
    }

    public static boolean $vm$a8b058b887ffa26c(Object var0, Object var1, Object var2) {
        Object var16 = $vm$46d36f45648f6176(var0, var1, var2, false);
        World var17 = ((LivingEntity) var2).getEntityWorld();
        ClassInitialization.ensureInitialized(RaycastContext.class);
        ShapeType collider = ShapeType.COLLIDER;
        FluidHandling none = FluidHandling.NONE;
        RaycastContext clipContext =
                new RaycastContext((Vec3d) var1, (Vec3d) var16, collider, none, (Entity) var2);

        Type type = var17.raycast(clipContext).getType();
        Type miss = Type.MISS;
        boolean var24;
        var24 = type == miss;

        return var24;
    }

    public static enum Special {
        NONE,
        SPIN,
        DOWN,
        ASIDE;

        public static Object $vm$a5f89f2a696bad65(Object var0) {
            Enum var12 = Enum.valueOf(CustomAuraRotation.Special.class, (String) var0);
            return (CustomAuraRotation.Special) var12;
        }

        public static Object $vm$a4f1a40bdb909bb6() {
            return (CustomAuraRotation.Special[]) ((Object) values().clone());
        }

        public static Object $vm$fad9e84f65fbac3e() {
            CustomAuraRotation.Special[] var10 = new CustomAuraRotation.Special[4];

            CustomAuraRotation.Special none = NONE;
            var10[0] = none;

            CustomAuraRotation.Special spin = SPIN;
            var10[1] = spin;

            CustomAuraRotation.Special down = DOWN;
            var10[2] = down;

            CustomAuraRotation.Special aside = ASIDE;
            var10[3] = aside;
            return var10;
        }
    }
}
