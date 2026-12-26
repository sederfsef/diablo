package diadlo.module.impl.misc.autowarden;

import java.lang.reflect.Array;
import java.util.Random;
import diadlo.module.impl.misc.autowarden.AimMotionProfiles.Profile;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public final class AimMotionEngine {
    private static final double[] 字怀;
    private static final double 字态 = 1.68;
    private final Random random;
    private final Random noiseRandom;
    private final AimMotionEngine.Easing[] easingBag;
    private int easingCursor;
    private AimMotionEngine.Easing yawEasing;
    private AimMotionEngine.Easing pitchEasing;
    private int lastTurnTick;
    private int 字怉;
    private int 字怊;
    private int 字怋;
    private int 字怌;
    private Object cachedTurn;
    private double segmentStartYaw;
    private double segmentStartPitch;
    private double segmentTargetYaw;
    private double segmentTargetPitch;
    private double 字怒;
    private double 字怓;
    private double yawStep;
    private double pitchStep;
    private double yawRemainder;
    private double pitchRemainder;
    private double lastTargetYaw;
    private double lastTargetPitch;
    private double targetYawDelta;
    private double targetPitchDelta;
    private double 字怜;
    private double 字思;
    private double 字怞;
    private int 字怟;
    private double 字怠;
    private double 字怡;
    private double 字怢;
    private double 字怣;
    private double yawStepChange;
    private double pitchStepChange;
    private AimMotionEngine.Phase phase;
    private boolean 字性;
    private boolean 字怨;
    private int 字怩;
    private int 字怪;
    private double 字怫;
    private double 字怬;
    private Object 字怭;
    private Object profile;
    private int profileIndex;
    private AimMotionEngine.Point currentAimPoint;
    private AimMotionEngine.Point targetAimPoint;
    private int lastAimPointTick;
    private double 字怳;
    private double 字怴;
    private double 字怵;
    private double 字怶;

    public AimMotionEngine(Random var1) {
        try {
            this.easingBag = AimMotionEngine.Easing.values();

            this.easingCursor = Array.getLength(this.easingBag);

            this.yawEasing = AimMotionEngine.Easing.IN_OUT_SINE;

            this.pitchEasing = AimMotionEngine.Easing.OUT_SINE;

            this.lastTurnTick = Integer.MIN_VALUE;

            this.字怡 = 1.0;

            this.phase = AimMotionEngine.Phase.AIM;

            this.字怩 = Integer.MIN_VALUE;

            this.profileIndex = -1;
            ClassInitialization.ensureInitialized(AimMotionEngine.Point.class);

            this.currentAimPoint = new AimMotionEngine.Point(0.5, 0.58, 0.5);

            this.targetAimPoint = this.currentAimPoint;

            this.lastAimPointTick = Integer.MIN_VALUE;
            this.random = var1;
            ClassInitialization.ensureInitialized(Random.class);
            long var34 = var1.nextLong();

            this.noiseRandom = new Random(var34);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public void reset() {
        resetBody(this);
    }

    AimMotionEngine.Turn gaze(
            int tick,
            float currentYaw,
            float currentPitch,
            float targetYaw,
            float targetPitch,
            float yawExtent,
            float pitchExtent,
            boolean aiming) {
        return (AimMotionEngine.Turn)
                gazeBody(
                        this,
                        tick,
                        currentYaw,
                        currentPitch,
                        targetYaw,
                        targetPitch,
                        yawExtent,
                        pitchExtent,
                        aiming);
    }

    AimMotionEngine.Point aimPoint(int tick, AimMotionEngine.Context context) {
        return (AimMotionEngine.Point) aimPointBody(this, tick, context);
    }

    void onAttack(int tick) {
        onAttackBody(this, tick);
    }

    public AimMotionEngine.Turn step(
            int tick,
            float currentYaw,
            float currentPitch,
            float targetYaw,
            float targetPitch,
            float quantum,
            AimMotionEngine.Context context) {
        return (AimMotionEngine.Turn)
                stepBody(
                        this,
                        tick,
                        currentYaw,
                        currentPitch,
                        targetYaw,
                        targetPitch,
                        quantum,
                        context);
    }

    private static double clamp(double value, double minimum, double maximum) {
        return clampBody(value, minimum, maximum);
    }

    static {
        double[] var10 = new double[3];

        var10[0] = 0.45;

        var10[1] = 1.0;

        var10[2] = 0.35;
        字怀 = var10;
    }

    public static double $vm$access$44(double var0, double var2, double var4) {
        return clamp(var0, var2, var4);
    }

    public static Object aimPointBody(Object instance, int tick, Object context) {
        if (((AimMotionEngine) instance).lastAimPointTick == tick) {
            return ((AimMotionEngine) instance).currentAimPoint;
        } else {
            label115:
            {
                if (((AimMotionEngine) instance).字怌 != 0) {
                    int var18 = ((AimMotionEngine) instance).字怋;
                    if (tick >= var18) {
                        int var19 = ((AimMotionEngine) instance).字怋;
                        int var20 = tick - var19;
                        int var21 = ((AimMotionEngine) instance).字怌;
                        if (var20 < var21) {
                            break label115;
                        }
                    }
                }

                $vm$4ba7545321c681be(instance, tick, false);
            }

            double var369;
            double var382;
            double var395;
            label103:
            {
                double var24 = ((AimMotionEngine) instance).字怶;

                double var28 =
                        AimMotionEngine.Context.$vm$access$49((AimMotionEngine.Context) context);
                double var30 =
                        AimMotionEngine.Context.$vm$access$50((AimMotionEngine.Context) context);

                double clampResult = clampBody((var28 + var30) * 0.13, 0.0, 0.11);
                double var44 = 0.19 + clampResult;
                double var46 = var24 + var44;
                ((AimMotionEngine) instance).字怶 = var46;

                double var59 =
                        (AimMotionEngine.Point.$vm$access$51(
                                                ((AimMotionEngine) instance).targetAimPoint)
                                        - 0.5)
                                * 0.55;
                double var61 = 0.5 + var59;

                double var69 = Math.sin(((AimMotionEngine) instance).字怶) * 0.3;
                double var71 = var61 + var69;

                double var77 = ((AimMotionEngine) instance).字怶 * 0.43;
                double var79 = ((AimMotionEngine) instance).字怠;

                double var87 = Math.sin(var77 + var79) * 0.08;

                double clampResult2 = clampBody(var71 + var87, 0.08, 0.92);

                double var108 =
                        (AimMotionEngine.Point.$vm$access$52(
                                                ((AimMotionEngine) instance).targetAimPoint)
                                        - 0.53)
                                * 0.55;
                double var110 = 0.53 + var108;

                double var116 = ((AimMotionEngine) instance).字怶 * 0.73;
                double var118 = ((AimMotionEngine) instance).字怠;

                double var126 = Math.sin(var116 + var118) * 0.29;
                double var128 = var110 + var126;

                double var140 = Math.cos(((AimMotionEngine) instance).字怶 * 0.31) * 0.07;
                double var142 = var128 + var140;

                double var148 =
                        AimMotionEngine.Context.$vm$access$53((AimMotionEngine.Context) context)
                                * 0.04;
                double var150 = -0.04;

                double clampResult3 = clampBody(var148, var150, 0.04);

                double clampResult4 = clampBody(var142 + clampResult3, 0.16, 0.9);

                double var175 =
                        (AimMotionEngine.Point.$vm$access$54(
                                                ((AimMotionEngine) instance).targetAimPoint)
                                        - 0.5)
                                * 0.55;
                double var177 = 0.5 + var175;

                double var183 = ((AimMotionEngine) instance).字怶 * 0.91;
                double var185 = ((AimMotionEngine) instance).字怠;

                double var193 = Math.cos(var183 + var185) * 0.3;
                double var195 = var177 + var193;

                double var207 = Math.sin(((AimMotionEngine) instance).字怶 * 0.37) * 0.08;

                double clampResult5 = clampBody(var195 + var207, 0.08, 0.92);
                double var218 = ((AimMotionEngine) instance).字怳;

                double var222 =
                        AimMotionEngine.Point.$vm$access$51(
                                ((AimMotionEngine) instance).currentAimPoint);

                double var228 = (clampResult2 - var222) * 0.22;

                double var235 = ((AimMotionEngine) instance).字怳 * 0.4;
                double var237 = var228 - var235;
                double var239 = -0.028;

                double clampResult6 = clampBody(var237, var239, 0.028);
                double var245 = var218 + clampResult6;
                ((AimMotionEngine) instance).字怳 = var245;
                double var248 = ((AimMotionEngine) instance).字怴;

                double var252 =
                        AimMotionEngine.Point.$vm$access$52(
                                ((AimMotionEngine) instance).currentAimPoint);

                double var258 = (clampResult4 - var252) * 0.22;

                double var265 = ((AimMotionEngine) instance).字怴 * 0.4;
                double var267 = var258 - var265;
                double var269 = -0.028;

                double clampResult7 = clampBody(var267, var269, 0.028);
                double var275 = var248 + clampResult7;
                ((AimMotionEngine) instance).字怴 = var275;
                double var278 = ((AimMotionEngine) instance).字怵;

                double var282 =
                        AimMotionEngine.Point.$vm$access$54(
                                ((AimMotionEngine) instance).currentAimPoint);

                double var288 = (clampResult5 - var282) * 0.22;

                double var295 = ((AimMotionEngine) instance).字怵 * 0.4;
                double var297 = var288 - var295;
                double var299 = -0.028;

                double clampResult8 = clampBody(var297, var299, 0.028);
                double var305 = var278 + clampResult8;
                ((AimMotionEngine) instance).字怵 = var305;

                double var313 = ((AimMotionEngine) instance).字怳;
                double var315 = ((AimMotionEngine) instance).字怳;
                double var317 = var313 * var315;
                double var319 = ((AimMotionEngine) instance).字怴;
                double var321 = ((AimMotionEngine) instance).字怴;
                double var323 = var319 * var321;
                double var325 = var317 + var323;
                double var327 = ((AimMotionEngine) instance).字怵;
                double var329 = ((AimMotionEngine) instance).字怵;
                double var331 = var327 * var329;

                double var335 = Math.sqrt(var325 + var331);
                double var337 = Math.max(1.0E-4, var335);
                double var339 = 0.112 / var337;
                double var341 = Math.min(1.0, var339);

                double var346 = ((AimMotionEngine) instance).字怳 * var341;
                ((AimMotionEngine) instance).字怳 = var346;

                double var351 = ((AimMotionEngine) instance).字怴 * var341;
                ((AimMotionEngine) instance).字怴 = var351;

                double var356 = ((AimMotionEngine) instance).字怵 * var341;
                ((AimMotionEngine) instance).字怵 = var356;

                double var359 =
                        AimMotionEngine.Point.$vm$access$51(
                                ((AimMotionEngine) instance).currentAimPoint);
                double var361 = ((AimMotionEngine) instance).字怳;

                var369 = clampBody(var359 + var361, 0.08, 0.92);

                double var372 =
                        AimMotionEngine.Point.$vm$access$52(
                                ((AimMotionEngine) instance).currentAimPoint);
                double var374 = ((AimMotionEngine) instance).字怴;

                var382 = clampBody(var372 + var374, 0.16, 0.9);

                double var385 =
                        AimMotionEngine.Point.$vm$access$54(
                                ((AimMotionEngine) instance).currentAimPoint);
                double var387 = ((AimMotionEngine) instance).字怵;

                var395 = clampBody(var385 + var387, 0.08, 0.92);

                int var399 =
                        var369 != 0.08
                                ? (!Double.isNaN(var369) && !Double.isNaN(0.08)
                                        ? Double.compare(var369, 0.08)
                                        : -1)
                                : 0;
                if (var399 != 0) {
                    int var402 =
                            var369 != 0.92
                                    ? (!Double.isNaN(var369) && !Double.isNaN(0.92)
                                            ? Double.compare(var369, 0.92)
                                            : -1)
                                    : 0;
                    if (var402 != 0) {
                        break label103;
                    }
                }

                double var404 = ((AimMotionEngine) instance).字怳;
                double var406 = -0.25;
                double var408 = var404 * var406;
                ((AimMotionEngine) instance).字怳 = var408;
            }

            label85:
            {
                int var412 =
                        var382 != 0.16
                                ? (!Double.isNaN(var382) && !Double.isNaN(0.16)
                                        ? Double.compare(var382, 0.16)
                                        : -1)
                                : 0;
                if (var412 != 0) {
                    int var415 =
                            var382 != 0.9
                                    ? (!Double.isNaN(var382) && !Double.isNaN(0.9)
                                            ? Double.compare(var382, 0.9)
                                            : -1)
                                    : 0;
                    if (var415 != 0) {
                        break label85;
                    }
                }

                double var417 = ((AimMotionEngine) instance).字怴;
                double var419 = -0.25;
                double var421 = var417 * var419;
                ((AimMotionEngine) instance).字怴 = var421;
            }

            label67:
            {
                int var425 =
                        var395 != 0.08
                                ? (!Double.isNaN(var395) && !Double.isNaN(0.08)
                                        ? Double.compare(var395, 0.08)
                                        : -1)
                                : 0;
                if (var425 != 0) {
                    int var428 =
                            var395 != 0.92
                                    ? (!Double.isNaN(var395) && !Double.isNaN(0.92)
                                            ? Double.compare(var395, 0.92)
                                            : -1)
                                    : 0;
                    if (var428 != 0) {
                        break label67;
                    }
                }

                double var430 = ((AimMotionEngine) instance).字怵;
                double var432 = -0.25;
                double var434 = var430 * var432;
                ((AimMotionEngine) instance).字怵 = var434;
            }

            ClassInitialization.ensureInitialized(AimMotionEngine.Point.class);
            AimMotionEngine.Point point = new AimMotionEngine.Point(var369, var382, var395);
            ((AimMotionEngine) instance).currentAimPoint = point;
            ((AimMotionEngine) instance).lastAimPointTick = tick;
            return ((AimMotionEngine) instance).currentAimPoint;
        }
    }

    public static Object gazeBody(
            Object instance,
            int tick,
            float currentYaw,
            float currentPitch,
            float targetYaw,
            float targetPitch,
            float yawExtent,
            float pitchExtent,
            boolean aiming) {
        boolean var25 = aiming;
        int var27 = ((AimMotionEngine) instance).字怩;
        if (tick == var27) {
            if (((AimMotionEngine) instance).字怭 != null) {
                return ((AimMotionEngine) instance).字怭;
            }
        }

        int var30 = ((AimMotionEngine) instance).字怩;
        if (tick < var30) {
            resetBody(instance);
        }

        AimMotionEngine.Phase phase;
        if (var25) {
            phase = AimMotionEngine.Phase.AIM;
        } else {
            phase = AimMotionEngine.Phase.RELEASE;
        }

        label91:
        {
            if (((AimMotionEngine) instance).字性) {
                if (((AimMotionEngine) instance).phase == phase) {
                    break label91;
                }
            }

            ((AimMotionEngine) instance).字怊 = 0;

            ((AimMotionEngine) instance).targetPitchDelta = 0.0;
            ((AimMotionEngine) instance).targetYawDelta = 0.0;

            ((AimMotionEngine) instance).字怨 = true;

            ((AimMotionEngine) instance).字性 = true;
            ((AimMotionEngine) instance).字怪 = tick;
        }

        ((AimMotionEngine) instance).phase = phase;
        ((AimMotionEngine) instance).字怩 = tick;
        AimMotionEngine.Phase aim = AimMotionEngine.Phase.AIM;
        if (phase == aim) {
            ClassInitialization.ensureInitialized(AimMotionEngine.Turn.class);
            AimMotionEngine.Turn turn = new AimMotionEngine.Turn(targetYaw, targetPitch);
            ((AimMotionEngine) instance).字怭 = turn;
            return turn;
        } else {
            boolean var73;
            label79:
            {
                double var45 = ((AimMotionEngine) instance).字怫;
                double var47 = targetYaw;

                double var53 = Math.abs(wrapDegreesBody(var45 - var47));

                double var57 = yawExtent + 5.0F;
                int var59 =
                        var53 != var57
                                ? (!Double.isNaN(var53) && !Double.isNaN(var57)
                                        ? Double.compare(var53, var57)
                                        : 1)
                                : 0;
                if (var59 < 0) {
                    double var60 = ((AimMotionEngine) instance).字怬;
                    double var62 = targetPitch;

                    double var66 = Math.abs(var60 - var62);

                    double var70 = pitchExtent + 4.0F;
                    int var72 =
                            var66 != var70
                                    ? (!Double.isNaN(var66) && !Double.isNaN(var70)
                                            ? Double.compare(var66, var70)
                                            : 1)
                                    : 0;
                    if (var72 < 0) {
                        var73 = true;
                        break label79;
                    }
                }

                var73 = false;
            }

            int var74 = ((AimMotionEngine) instance).字怪;
            if (tick >= var74 || var73) {
                double var80 = Math.abs(wrapDegreesBody((double) (currentYaw - targetYaw)));

                double var84 = yawExtent + 4.0F;
                int var86 =
                        var80 != var84
                                ? (!Double.isNaN(var80) && !Double.isNaN(var84)
                                        ? Double.compare(var80, var84)
                                        : -1)
                                : 0;
                double var92;
                if (var86 > 0) {
                    var92 = Math.signum(wrapDegreesBody((double) (currentYaw - targetYaw)));
                } else {
                    boolean var95 = ((AimMotionEngine) instance).random.nextBoolean();
                    byte var96;
                    if (var95) {
                        var96 = 1;
                    } else {
                        var96 = -1;
                    }

                    var92 = var96;
                }

                double var97 = targetYaw;

                double var103 = Math.min(75.0F, yawExtent) + 7.0F;

                double var111 = ((AimMotionEngine) instance).random.nextDouble() * 12.0;
                double var113 = var103 + var111;
                double var115 = var92 * var113;
                double var117 = var97 + var115;
                ((AimMotionEngine) instance).字怫 = var117;

                double var123 = ((double) currentPitch) * 0.5;

                double var135 = (((AimMotionEngine) instance).random.nextDouble() - 0.5) * 20.0;
                double var137 = var123 + var135;
                double var139 = -65.0;

                double clampResult = clampBody(var137, var139, 65.0);
                ((AimMotionEngine) instance).字怬 = clampResult;

                int var146 = tick + 13;

                int var150 = ((AimMotionEngine) instance).random.nextInt((byte) 24);
                int var151 = var146 + var150;
                ((AimMotionEngine) instance).字怪 = var151;
            }

            ClassInitialization.ensureInitialized(AimMotionEngine.Turn.class);
            double var153 = ((AimMotionEngine) instance).字怫;

            double var159 = ((double) tick) * 0.083;
            double var162 = ((AimMotionEngine) instance).字怠;

            double var170 = Math.sin(var159 + var162) * 2.3;

            float var174 = (float) (var153 + var170);
            double var176 = ((AimMotionEngine) instance).字怬;

            double var182 = ((double) tick) * 0.067;
            double var185 = ((AimMotionEngine) instance).字怠;

            double var193 = Math.sin(var182 + var185) * 1.4;
            double var195 = var176 + var193;
            double var197 = -85.0;

            float clampResult2 = (float) clampBody(var195, var197, 85.0);
            AimMotionEngine.Turn turn2 = new AimMotionEngine.Turn(var174, clampResult2);
            ((AimMotionEngine) instance).字怭 = turn2;
            return turn2;
        }
    }

    public static void onAttackBody(Object instance, int tick) {
        $vm$4ba7545321c681be(instance, tick, true);
    }

    public static void resetBody(Object instance) {
        int minValue = Integer.MIN_VALUE;
        ((AimMotionEngine) instance).lastTurnTick = minValue;

        ((AimMotionEngine) instance).cachedTurn = (Object) null;

        ((AimMotionEngine) instance).字怌 = 0;
        ((AimMotionEngine) instance).字怊 = 0;

        ((AimMotionEngine) instance).pitchRemainder = 0.0;
        ((AimMotionEngine) instance).yawRemainder = 0.0;
        ((AimMotionEngine) instance).pitchStep = 0.0;
        ((AimMotionEngine) instance).yawStep = 0.0;

        ((AimMotionEngine) instance).targetPitchDelta = 0.0;
        ((AimMotionEngine) instance).targetYawDelta = 0.0;
        ((AimMotionEngine) instance).lastTargetPitch = 0.0;
        ((AimMotionEngine) instance).lastTargetYaw = 0.0;

        ((AimMotionEngine) instance).字怓 = 0.0;
        ((AimMotionEngine) instance).字怒 = 0.0;

        ((AimMotionEngine) instance).字怞 = 0.0;
        ((AimMotionEngine) instance).字思 = 0.0;
        ((AimMotionEngine) instance).字怜 = 0.0;

        ((AimMotionEngine) instance).字怟 = 0;

        ((AimMotionEngine) instance).pitchStepChange = 0.0;
        ((AimMotionEngine) instance).yawStepChange = 0.0;
        ((AimMotionEngine) instance).字怣 = 0.0;
        AimMotionEngine.Phase aim = AimMotionEngine.Phase.AIM;
        ((AimMotionEngine) instance).phase = aim;

        ((AimMotionEngine) instance).字性 = false;
        int minValue2 = Integer.MIN_VALUE;
        ((AimMotionEngine) instance).字怩 = minValue2;

        ((AimMotionEngine) instance).字怭 = (Object) null;

        ((AimMotionEngine) instance).字怨 = true;

        ((AimMotionEngine) instance).profile = (Object) null;

        ((AimMotionEngine) instance).profileIndex = -1;

        double var69 = ((AimMotionEngine) instance).random.nextDouble();
        double pi = Math.PI;

        double var77 = (var69 * pi) * 2.0;
        ((AimMotionEngine) instance).字怠 = var77;
        ClassInitialization.ensureInitialized(AimMotionEngine.Point.class);

        AimMotionEngine.Point point = new AimMotionEngine.Point(0.5, 0.58, 0.5);
        ((AimMotionEngine) instance).targetAimPoint = point;
        ((AimMotionEngine) instance).currentAimPoint = point;
        int minValue3 = Integer.MIN_VALUE;
        ((AimMotionEngine) instance).lastAimPointTick = minValue3;

        ((AimMotionEngine) instance).字怵 = 0.0;
        ((AimMotionEngine) instance).字怴 = 0.0;
        ((AimMotionEngine) instance).字怳 = 0.0;
        double var98 = ((AimMotionEngine) instance).字怠;
        ((AimMotionEngine) instance).字怶 = var98;
    }

    public static double clampBody(double value, double minimum, double maximum) {
        double var21 = Math.min(maximum, value);
        return Math.max(minimum, var21);
    }

    public static Object stepBody(
            Object instance,
            int tick,
            float currentYaw,
            float currentPitch,
            float targetYaw,
            float targetPitch,
            float quantum,
            Object context) {
        try {
            int lastTurnTick = ((AimMotionEngine) instance).lastTurnTick;
            if (tick == lastTurnTick) {
                if (((AimMotionEngine) instance).cachedTurn != null) {
                    return ((AimMotionEngine) instance).cachedTurn;
                }
            }

            int lastTurnTick2 = ((AimMotionEngine) instance).lastTurnTick;
            if (tick < lastTurnTick2) {
                resetBody(instance);
            }

            double var31 = quantum;
            double var33 = Math.max(1.0E-4, var31);

            double wrapDegreesResult = wrapDegreesBody((double) (targetYaw - currentYaw));
            double var40 = targetPitch;
            double var42 = -90.0;

            double clampResult = clampBody(var40, var42, 90.0);
            double var48 = currentPitch;
            double var50 = clampResult - var48;
            AimMotionEngine.Phase phase = ((AimMotionEngine) instance).phase;
            AimMotionEngine.Phase aim = AimMotionEngine.Phase.AIM;
            boolean var54;
            var54 = phase == aim;

            boolean var55 = ((AimMotionEngine) instance).字怨;
            boolean var56;
            var56 = var55 && var54;

            double var57;
            if (var54) {
                var57 = 1.68;
            } else {
                var57 = 1.0;
            }

            label265:
            {
                if (!((AimMotionEngine) instance).字怨) {
                    if (((AimMotionEngine) instance).cachedTurn != null) {
                        int lastTurnTick3 = ((AimMotionEngine) instance).lastTurnTick;

                        if ((tick - lastTurnTick3) == 1) {
                            double var64 = targetYaw;
                            double lastTargetYaw = ((AimMotionEngine) instance).lastTargetYaw;

                            double wrapDegreesResult2 = wrapDegreesBody(var64 - lastTargetYaw);
                            double var72 = targetPitch;
                            double lastTargetPitch = ((AimMotionEngine) instance).lastTargetPitch;
                            double var76 = var72 - lastTargetPitch;
                            double var78 = Math.abs(wrapDegreesResult2);

                            int var82 =
                                    var78 != 35.0
                                            ? (!Double.isNaN(var78) && !Double.isNaN(35.0)
                                                    ? Double.compare(var78, 35.0)
                                                    : 1)
                                            : 0;
                            double targetYawDelta;
                            if (var82 < 0) {
                                targetYawDelta =
                                        interpolateBody(
                                                ((AimMotionEngine) instance).targetYawDelta,
                                                wrapDegreesResult2,
                                                0.65);
                            } else {
                                targetYawDelta = 0.0;
                            }

                            ((AimMotionEngine) instance).targetYawDelta = targetYawDelta;
                            double var90 = Math.abs(var76);

                            int var94 =
                                    var90 != 20.0
                                            ? (!Double.isNaN(var90) && !Double.isNaN(20.0)
                                                    ? Double.compare(var90, 20.0)
                                                    : 1)
                                            : 0;
                            double targetPitchDelta;
                            if (var94 < 0) {
                                targetPitchDelta =
                                        interpolateBody(
                                                ((AimMotionEngine) instance).targetPitchDelta,
                                                var76,
                                                0.65);
                            } else {
                                targetPitchDelta = 0.0;
                            }

                            ((AimMotionEngine) instance).targetPitchDelta = targetPitchDelta;
                            break label265;
                        }
                    }
                }

                ((AimMotionEngine) instance).targetPitchDelta = 0.0;
                ((AimMotionEngine) instance).targetYawDelta = 0.0;
            }

            label282:
            {
                double lastTargetYaw2 = targetYaw;
                ((AimMotionEngine) instance).lastTargetYaw = lastTargetYaw2;
                double lastTargetPitch2 = targetPitch;
                ((AimMotionEngine) instance).lastTargetPitch = lastTargetPitch2;

                ((AimMotionEngine) instance).字怨 = false;

                if (((AimMotionEngine) instance).字怊 != 0) {
                    int var113 = ((AimMotionEngine) instance).字怉;

                    double var117 = ((double) (tick - var113)) * var57;

                    double var120 = ((AimMotionEngine) instance).字怊;
                    int var122 =
                            var117 != var120
                                    ? (!Double.isNaN(var117) && !Double.isNaN(var120)
                                            ? Double.compare(var117, var120)
                                            : -1)
                                    : 0;
                    if (var122 < 0) {
                        double var123 = targetYaw;
                        double segmentTargetYaw = ((AimMotionEngine) instance).segmentTargetYaw;

                        double var131 = Math.abs(wrapDegreesBody(var123 - segmentTargetYaw));

                        int var135 =
                                var131 != 85.0
                                        ? (!Double.isNaN(var131) && !Double.isNaN(85.0)
                                                ? Double.compare(var131, 85.0)
                                                : -1)
                                        : 0;
                        if (var135 <= 0) {
                            double var136 = targetPitch;
                            double segmentTargetPitch =
                                    ((AimMotionEngine) instance).segmentTargetPitch;

                            double var142 = Math.abs(var136 - segmentTargetPitch);

                            int var146 =
                                    var142 != 40.0
                                            ? (!Double.isNaN(var142) && !Double.isNaN(40.0)
                                                    ? Double.compare(var142, 40.0)
                                                    : -1)
                                            : 0;
                            if (var146 <= 0) {
                                break label282;
                            }
                        }
                    }
                }

                double var224;
                label209:
                {
                    double segmentStartYaw = currentYaw;
                    ((AimMotionEngine) instance).segmentStartYaw = segmentStartYaw;
                    double segmentStartPitch = currentPitch;
                    ((AimMotionEngine) instance).segmentStartPitch = segmentStartPitch;
                    double segmentTargetYaw2 = targetYaw;
                    ((AimMotionEngine) instance).segmentTargetYaw = segmentTargetYaw2;
                    double segmentTargetPitch2 = targetPitch;
                    ((AimMotionEngine) instance).segmentTargetPitch = segmentTargetPitch2;
                    double targetYawDelta2 = ((AimMotionEngine) instance).targetYawDelta;
                    double initialLeadResult = initialLeadBody(wrapDegreesResult, targetYawDelta2);
                    ((AimMotionEngine) instance).字怒 = initialLeadResult;
                    double targetPitchDelta2 = ((AimMotionEngine) instance).targetPitchDelta;
                    double initialLeadResult2 = initialLeadBody(var50, targetPitchDelta2);
                    ((AimMotionEngine) instance).字怓 = initialLeadResult2;
                    ((AimMotionEngine) instance).字怉 = tick;
                    Random random = ((AimMotionEngine) instance).random;
                    double var167 = Math.hypot(wrapDegreesResult, var50);
                    double var169 =
                            AimMotionEngine.Context.$vm$access$55(
                                    (AimMotionEngine.Context) context);
                    double var171 =
                            AimMotionEngine.Context.$vm$access$49(
                                    (AimMotionEngine.Context) context);
                    double var173 =
                            AimMotionEngine.Context.$vm$access$50(
                                    (AimMotionEngine.Context) context);
                    int profileIndex = ((AimMotionEngine) instance).profileIndex;
                    int profileIndex2 =
                            AimMotionProfiles.select(
                                    random, var167, var169, var171, var173, profileIndex);
                    ((AimMotionEngine) instance).profileIndex = profileIndex2;

                    Profile profile =
                            AimMotionProfiles.get(((AimMotionEngine) instance).profileIndex);
                    ((AimMotionEngine) instance).profile = profile;

                    int ticksResult = Profile.ticksBody(((AimMotionEngine) instance).profile);
                    ((AimMotionEngine) instance).字怊 = ticksResult;
                    Object yawEasing = nextEasingBody(instance);
                    ((AimMotionEngine) instance).yawEasing = (AimMotionEngine.Easing) yawEasing;
                    Object pitchEasing = nextEasingBody(instance);
                    ((AimMotionEngine) instance).pitchEasing = (AimMotionEngine.Easing) pitchEasing;

                    double var196 = ((AimMotionEngine) instance).random.nextDouble() * 0.24;
                    double var198 = 0.88 + var196;
                    ((AimMotionEngine) instance).字怡 = var198;
                    double var200 = Math.abs(wrapDegreesResult);

                    int var204 =
                            var200 != 8.0
                                    ? (!Double.isNaN(var200) && !Double.isNaN(8.0)
                                            ? Double.compare(var200, 8.0)
                                            : -1)
                                    : 0;
                    if (var204 > 0) {
                        double var207 = ((AimMotionEngine) instance).random.nextDouble();

                        int var211 =
                                var207 != 0.13
                                        ? (!Double.isNaN(var207) && !Double.isNaN(0.13)
                                                ? Double.compare(var207, 0.13)
                                                : 1)
                                        : 0;
                        if (var211 < 0) {
                            double var220 = ((AimMotionEngine) instance).random.nextDouble() * 0.65;

                            var224 = Math.copySign(0.25 + var220, wrapDegreesResult);
                            break label209;
                        }
                    }

                    var224 = 0.0;
                }

                ((AimMotionEngine) instance).字怢 = var224;
            }

            int var226 = ((AimMotionEngine) instance).字怉;

            double var232 = ((double) ((tick - var226) + 1)) * var57;

            double var235 = ((AimMotionEngine) instance).字怊;

            double clampResult2 = clampBody(var232 / var235, 0.0, 1.0);

            double yawProgressResult =
                    Profile.yawProgressBody(((AimMotionEngine) instance).profile, var232);
            double var250 = 0.94 * yawProgressResult;

            double var255 =
                    AimMotionEngine.Easing.applyBody(
                            ((AimMotionEngine) instance).yawEasing, clampResult2);
            double var257 = 0.06 * var255;
            double var259 = var250 + var257;

            double pitchProgressResult =
                    Profile.pitchProgressBody(((AimMotionEngine) instance).profile, var232);
            double var266 = 0.94 * pitchProgressResult;

            double var271 =
                    AimMotionEngine.Easing.applyBody(
                            ((AimMotionEngine) instance).pitchEasing, clampResult2);
            double var273 = 0.06 * var271;
            double var275 = var266 + var273;
            double segmentStartYaw2 = ((AimMotionEngine) instance).segmentStartYaw;
            double segmentTargetYaw3 = ((AimMotionEngine) instance).segmentTargetYaw;
            double segmentStartYaw3 = ((AimMotionEngine) instance).segmentStartYaw;

            double wrapDegreesResult3 = wrapDegreesBody(segmentTargetYaw3 - segmentStartYaw3);
            double var287 = ((AimMotionEngine) instance).字怒;

            double var291 = (wrapDegreesResult3 - var287) * var259;
            double var293 = segmentStartYaw2 + var291;
            double var295 = ((AimMotionEngine) instance).字怒;
            double var297 = var293 + var295;
            double var299 = targetYaw;
            double segmentTargetYaw4 = ((AimMotionEngine) instance).segmentTargetYaw;

            double wrapDegreesResult4 = wrapDegreesBody(var299 - segmentTargetYaw4);
            double var307 = var297 + wrapDegreesResult4;
            double var309 = ((AimMotionEngine) instance).字怢;
            double pi = Math.PI;

            double var315 = Math.sin(clampResult2 * pi);
            double var317 = var309 * var315;
            double var319 = var307 + var317;
            double segmentTargetYaw5 = ((AimMotionEngine) instance).segmentTargetYaw;
            double segmentStartYaw4 = ((AimMotionEngine) instance).segmentStartYaw;

            double wrapDegreesResult5 = wrapDegreesBody(segmentTargetYaw5 - segmentStartYaw4);
            double segmentTargetPitch3 = ((AimMotionEngine) instance).segmentTargetPitch;
            double segmentStartPitch2 = ((AimMotionEngine) instance).segmentStartPitch;
            double var333 = segmentTargetPitch3 - segmentStartPitch2;

            double pitchArcResult =
                    Profile.pitchArcBody(((AimMotionEngine) instance).profile, var232);
            double var338 = Math.abs(wrapDegreesResult5);

            double var344 = (pitchArcResult * var338) * 0.22;
            double var346 = -2.0;

            double clampResult3 = clampBody(var344, var346, 2.0);
            double segmentStartPitch3 = ((AimMotionEngine) instance).segmentStartPitch;
            double segmentTargetPitch4 = ((AimMotionEngine) instance).segmentTargetPitch;
            double segmentStartPitch4 = ((AimMotionEngine) instance).segmentStartPitch;
            double var358 = segmentTargetPitch4 - segmentStartPitch4;
            double var360 = ((AimMotionEngine) instance).字怓;

            double var364 = (var358 - var360) * var275;
            double var366 = segmentStartPitch3 + var364;
            double var368 = ((AimMotionEngine) instance).字怓;
            double var370 = var366 + var368;
            double var372 = targetPitch;
            double var374 = var370 + var372;
            double segmentTargetPitch5 = ((AimMotionEngine) instance).segmentTargetPitch;

            double var380 = (var374 - segmentTargetPitch5) + clampResult3;

            double distanceScaleResult =
                    distanceScaleBody(
                            AimMotionEngine.Context.$vm$access$55(
                                    (AimMotionEngine.Context) context));

            double clampResult4 =
                    clampBody(
                            AimMotionEngine.Context.$vm$access$49((AimMotionEngine.Context) context)
                                    * 0.5,
                            0.0,
                            0.24);
            double var400 = 1.0 + clampResult4;

            double clampResult5 =
                    clampBody(
                            AimMotionEngine.Context.$vm$access$56((AimMotionEngine.Context) context)
                                    * 0.012,
                            0.0,
                            0.1);
            double var414 = var400 + clampResult5;

            double clampResult6 =
                    clampBody(
                            AimMotionEngine.Context.$vm$access$57(
                                    (AimMotionEngine.Context) context),
                            0.0,
                            1.0);
            double pi2 = Math.PI;

            double var432 = Math.sin(clampResult6 * pi2) * 0.07;
            double var434 = var414 + var432;

            double clampResult7 =
                    clampBody(
                            AimMotionEngine.Context.$vm$access$50((AimMotionEngine.Context) context)
                                    * 0.45,
                            0.0,
                            0.2);
            double var448 = var434 + clampResult7;

            double clampResult8 =
                    clampBody(
                            Math.abs(
                                            AimMotionEngine.Context.$vm$access$53(
                                                    (AimMotionEngine.Context) context))
                                    * 0.12,
                            0.0,
                            0.1);
            double var464 = var448 + clampResult8;

            double clampResult9 =
                    clampBody(
                            Math.abs(
                                            AimMotionEngine.Context.$vm$access$58(
                                                    (AimMotionEngine.Context) context))
                                    * 0.3,
                            0.0,
                            0.12);
            double var480 = var464 + clampResult9;

            double var487 = ((AimMotionEngine) instance).字怣 * 0.94;

            double var495 = ((AimMotionEngine) instance).random.nextGaussian() * 0.014;
            double var497 = var487 + var495;
            double var499 = -0.12;

            double clampResult10 = clampBody(var497, var499, 0.12);
            ((AimMotionEngine) instance).字怣 = clampResult10;

            double clampResult11 =
                    clampBody(
                            Math.abs(((AimMotionEngine) instance).targetYawDelta) / 85.0,
                            0.0,
                            0.16);
            double var519;
            if (var54) {
                var519 = 1.36;
            } else {
                var519 = 0.72;
            }

            double var530;
            double var543;
            double var586;
            double var621;

            double var523 = Math.hypot(wrapDegreesResult5, var333);

            double angleResult = Profile.angleBody(((AimMotionEngine) instance).profile);
            double var528 = var523 / angleResult;
            var530 = Math.max(0.04, var528);
            double var532 = Math.abs(var333);

            double pitchMagnitudeResult =
                    Profile.pitchMagnitudeBody(((AimMotionEngine) instance).profile);
            double var539 = Math.max(1.0, pitchMagnitudeResult);
            double var541 = var532 / var539;
            var543 = Math.max(var530, var541);
            double var545 = distanceScaleResult * var480;
            double var547 = ((AimMotionEngine) instance).字怡;
            double var549 = var545 * var547;

            double var553 = ((AimMotionEngine) instance).字怣;

            double var557 = (1.0 + var553) + clampResult11;

            double var561 = (var549 * var557) * var519;

            double var568 = Profile.peakYawBody(((AimMotionEngine) instance).profile) * var530;

            double var580 = (Math.abs(((AimMotionEngine) instance).targetYawDelta) * 1.3) + 2.0;

            double var584 = Math.max(var568, var580) * var561;
            var586 = Math.min(87.48002, var584);

            double var594 = var586 * 0.65;
            double var596 = Math.max(8.0, var594);

            double var601 = Profile.peakPitchBody(((AimMotionEngine) instance).profile) * var543;

            double var613 = (Math.abs(((AimMotionEngine) instance).targetPitchDelta) * 1.3) + 1.0;

            double var617 = Math.max(var601, var613) * var561;
            double var619 = Math.min(var596, var617);
            var621 = Math.min(21.3000014, var619);

            double var628 = ((AimMotionEngine) instance).字怜 * 0.69;

            double var636 = ((AimMotionEngine) instance).noiseRandom.nextGaussian() * 0.24;
            double var638 = var628 + var636;
            double var640 = -1.0;

            double clampResult12 = clampBody(var638, var640, 1.0);
            ((AimMotionEngine) instance).字怜 = clampResult12;

            double var651 = ((AimMotionEngine) instance).字思 * 0.84;

            double var659 = ((AimMotionEngine) instance).noiseRandom.nextGaussian() * 0.11;
            double var661 = var651 + var659;
            double var663 = -1.0;

            double clampResult13 = clampBody(var661, var663, 1.0);
            ((AimMotionEngine) instance).字思 = clampResult13;
            double var669 = Math.abs(wrapDegreesResult);

            int var673 =
                    var669 != 4.0
                            ? (!Double.isNaN(var669) && !Double.isNaN(4.0)
                                    ? Double.compare(var669, 4.0)
                                    : -1)
                            : 0;
            label190:
            if (var673 > 0) {
                if (!var56) {
                    if (((AimMotionEngine) instance).字怟 != 0) {
                        break label190;
                    }

                    if (((AimMotionEngine) instance).noiseRandom.nextInt((byte) 24) != 0) {
                        break label190;
                    }
                }

                double var685 = ((AimMotionEngine) instance).noiseRandom.nextDouble() * 0.55;
                double var687 = 1.05 + var685;

                if (!((AimMotionEngine) instance).noiseRandom.nextBoolean()) {
                    var687 = -var687;
                }

                ((AimMotionEngine) instance).字怞 = var687;

                int length = Array.getLength(字怀);
                ((AimMotionEngine) instance).字怟 = length;
            }

            double var694 = 0.0;

            if (((AimMotionEngine) instance).字怟 > 0) {
                double var697 = ((AimMotionEngine) instance).字怞;
                double[] var699 = 字怀;

                int length2 = Array.getLength(字怀);
                int var702 = ((AimMotionEngine) instance).字怟;
                int var703 = length2 - var702;
                double var704 = var699[var703];
                var694 = var697 * var704;

                int var709 = ((AimMotionEngine) instance).字怟 - 1;
                ((AimMotionEngine) instance).字怟 = var709;
            }

            double var728;
            if (var54) {
                double clampResult14 =
                        clampBody(Math.hypot(wrapDegreesResult, var50) / 12.0, 0.0, 1.0);
                double var726 = 0.55 * clampResult14;
                var728 = 0.45 + var726;
            } else {
                var728 = 1.0;
            }

            double var738 = ((((AimMotionEngine) instance).字怜 * 0.34) + var694) * var728;

            double var744 = ((AimMotionEngine) instance).字思 * 0.22;

            double var748 = var694 * 0.12;

            double var752 = (var744 - var748) * var728;

            double var756 = ((double) targetYaw) + var738;
            double var758 = currentYaw;

            double wrapDegreesResult6 = wrapDegreesBody(var756 - var758);

            double var766 = ((double) targetPitch) + var752;
            double var768 = -90.0;

            double clampResult15 = clampBody(var766, var768, 90.0);
            double var774 = currentPitch;
            double var776 = clampResult15 - var774;

            double var784 = Math.max(var33 * 0.52, 0.055);

            double var788 = (distanceScaleResult * var480) * var519;

            double var796 = ((AimMotionEngine) instance).字怣 * 0.5;
            double var798 = 1.0 + var796;
            double var800 = var788 * var798;

            double var809 =
                    Profile.accelerationYawBody(((AimMotionEngine) instance).profile) * var530;

            double var813 = Math.max(4.0, var809) * var800;
            double var815 = Math.min(69.955752, var813);

            double var824 =
                    Profile.accelerationPitchBody(((AimMotionEngine) instance).profile) * var543;

            double var828 = Math.max(2.0, var824) * var800;
            double var830 = Math.min(20.4, var828);

            double var839 = Profile.jerkYawBody(((AimMotionEngine) instance).profile) * var530;

            double var843 = Math.max(6.0, var839) * var800;
            double var845 = Math.min(89.1643825, var843);

            double var854 = Profile.jerkPitchBody(((AimMotionEngine) instance).profile) * var543;

            double var858 = Math.max(3.0, var854) * var800;
            double var860 = Math.min(32.1, var858);
            double var862 = var319 + var738;
            double var864 = currentYaw;

            double wrapDegreesResult7 = wrapDegreesBody(var862 - var864);
            double yawStep = ((AimMotionEngine) instance).yawStep;
            double targetYawDelta3 = ((AimMotionEngine) instance).targetYawDelta;
            double yawStepChange = ((AimMotionEngine) instance).yawStepChange;
            double yawStep2 =
                    boundedStepBody(
                            wrapDegreesResult7,
                            wrapDegreesResult6,
                            yawStep,
                            var586,
                            var815,
                            var845,
                            var784,
                            targetYawDelta3,
                            yawStepChange);
            double var878 = var380 + var752;
            double var880 = currentPitch;
            double var882 = var878 - var880;
            double pitchStep = ((AimMotionEngine) instance).pitchStep;
            double targetPitchDelta3 = ((AimMotionEngine) instance).targetPitchDelta;
            double pitchStepChange = ((AimMotionEngine) instance).pitchStepChange;
            double pitchStep2 =
                    boundedStepBody(
                            var882,
                            var776,
                            pitchStep,
                            var621,
                            var830,
                            var860,
                            var784,
                            targetPitchDelta3,
                            pitchStepChange);
            double yawStep3 = ((AimMotionEngine) instance).yawStep;
            double yawStepChange2 = yawStep2 - yawStep3;
            ((AimMotionEngine) instance).yawStepChange = yawStepChange2;
            double pitchStep3 = ((AimMotionEngine) instance).pitchStep;
            double pitchStepChange2 = pitchStep2 - pitchStep3;
            ((AimMotionEngine) instance).pitchStepChange = pitchStepChange2;
            ((AimMotionEngine) instance).yawStep = yawStep2;
            ((AimMotionEngine) instance).pitchStep = pitchStep2;
            double var902 = Math.abs(wrapDegreesResult6);
            int var904 =
                    var902 != var784
                            ? (!Double.isNaN(var902) && !Double.isNaN(var784)
                                    ? Double.compare(var902, var784)
                                    : 1)
                            : 0;
            if (var904 <= 0) {
                ((AimMotionEngine) instance).yawRemainder = 0.0;
            }

            double var907 = Math.abs(var776);
            int var909 =
                    var907 != var784
                            ? (!Double.isNaN(var907) && !Double.isNaN(var784)
                                    ? Double.compare(var907, var784)
                                    : 1)
                            : 0;
            if (var909 <= 0) {
                ((AimMotionEngine) instance).pitchRemainder = 0.0;
            }

            double yawRemainder = ((AimMotionEngine) instance).yawRemainder;
            double var914 = yawStep2 + yawRemainder;
            double var916 = -var586;
            double quantizeBoundedResult = quantizeBoundedBody(var914, var33, var916, var586);
            double pitchRemainder = ((AimMotionEngine) instance).pitchRemainder;
            double var922 = pitchStep2 + pitchRemainder;
            double var924 = -var621;

            double var928 = (-90.0F) - currentPitch;
            double var930 = Math.max(var924, var928);

            double var934 = 90.0F - currentPitch;
            double var936 = Math.min(var621, var934);
            double quantizeBoundedResult2 = quantizeBoundedBody(var922, var33, var930, var936);
            double var940 = Math.abs(wrapDegreesResult6);
            int var942 =
                    var940 != var784
                            ? (!Double.isNaN(var940) && !Double.isNaN(var784)
                                    ? Double.compare(var940, var784)
                                    : 1)
                            : 0;
            double yawRemainder2;
            if (var942 <= 0) {
                yawRemainder2 = 0.0;
            } else {
                double yawRemainder3 = ((AimMotionEngine) instance).yawRemainder;

                double var950 = (yawStep2 + yawRemainder3) - quantizeBoundedResult;
                double var952 = -var33;
                yawRemainder2 = clampBody(var950, var952, var33);
            }

            ((AimMotionEngine) instance).yawRemainder = yawRemainder2;
            double var954 = Math.abs(var776);
            int var956 =
                    var954 != var784
                            ? (!Double.isNaN(var954) && !Double.isNaN(var784)
                                    ? Double.compare(var954, var784)
                                    : 1)
                            : 0;
            double pitchRemainder2;
            if (var956 <= 0) {
                pitchRemainder2 = 0.0;
            } else {
                double pitchRemainder3 = ((AimMotionEngine) instance).pitchRemainder;

                double var964 = (pitchStep2 + pitchRemainder3) - quantizeBoundedResult2;
                double var966 = -var33;
                pitchRemainder2 = clampBody(var964, var966, var33);
            }

            ((AimMotionEngine) instance).pitchRemainder = pitchRemainder2;
            ((AimMotionEngine) instance).lastTurnTick = tick;
            ClassInitialization.ensureInitialized(AimMotionEngine.Turn.class);

            float var972 = (float) (((double) currentYaw) + quantizeBoundedResult);

            float var977 = (float) (((double) currentPitch) + quantizeBoundedResult2);
            AimMotionEngine.Turn turn = new AimMotionEngine.Turn(var972, var977);
            ((AimMotionEngine) instance).cachedTurn = turn;
            return turn;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static double boundedStepBody(
            double trajectoryError,
            double targetError,
            double previousStep,
            double maxStep,
            double maxAcceleration,
            double maxJerk,
            double deadband,
            double targetDelta,
            double previousAcceleration) {
        double var45 = Math.abs(targetError);
        int var47 =
                var45 != deadband
                        ? (!Double.isNaN(var45) && !Double.isNaN(deadband)
                                ? Double.compare(var45, deadband)
                                : 1)
                        : 0;
        if (var47 <= 0) {
            return 0.0;
        } else {
            double var52 = targetDelta * 0.15;
            double var54 = trajectoryError + var52;
            double var56 = -maxStep;

            double var60 = clampBody(var54, var56, maxStep) - previousStep;
            double var62 = -maxAcceleration;

            double var68 = clampBody(var60, var62, maxAcceleration) - previousAcceleration;
            double var70 = -maxJerk;
            double clampResult = clampBody(var68, var70, maxJerk);
            double var74 = previousAcceleration + clampResult;
            double var76 = -maxAcceleration;
            double clampResult2 = clampBody(var74, var76, maxAcceleration);
            double var80 = previousStep + clampResult2;

            double var86 = Math.abs(targetError) + 0.24;

            double var90 = -Math.min(maxStep, var86);

            double var96 = Math.abs(targetError) + 0.24;
            double var98 = Math.min(maxStep, var96);
            return clampBody(var80, var90, var98);
        }
    }

    public static double wrapDegreesBody(double value) {
        double var27 = Math.floor((value + 180.0) / 360.0) * 360.0;
        return value - var27;
    }

    public static void $vm$4ba7545321c681be(Object var0, int var1, boolean var2) {
        Object var14 = var0;
        boolean var13 = var2;
        int var15 = 0;

        AimMotionEngine.Point targetAimPoint;
        byte var56;
        do {
            ClassInitialization.ensureInitialized(AimMotionEngine.Point.class);

            double var23 = ((AimMotionEngine) var14).random.nextDouble() * 0.76;
            double var25 = 0.12 + var23;

            double var34 = ((AimMotionEngine) var14).random.nextDouble() * 0.66;
            double var36 = 0.2 + var34;

            double var45 = ((AimMotionEngine) var14).random.nextDouble() * 0.76;
            double var47 = 0.12 + var45;
            targetAimPoint = new AimMotionEngine.Point(var25, var36, var47);

            double var51 =
                    AimMotionEngine.Point.$vm$f020a318bce0605c(
                            ((AimMotionEngine) var14).currentAimPoint, targetAimPoint);

            int var55 =
                    var51 != 0.25
                            ? (!Double.isNaN(var51) && !Double.isNaN(0.25)
                                    ? Double.compare(var51, 0.25)
                                    : 1)
                            : 0;
            if (var55 >= 0) {
                break;
            }

            var15++;
            var56 = 12;
        } while (var15 < var56);

        double var58 =
                AimMotionEngine.Point.$vm$f020a318bce0605c(
                        ((AimMotionEngine) var14).currentAimPoint, targetAimPoint);

        int var62 =
                var58 != 0.25
                        ? (!Double.isNaN(var58) && !Double.isNaN(0.25)
                                ? Double.compare(var58, 0.25)
                                : 1)
                        : 0;
        if (var62 < 0) {
            ClassInitialization.ensureInitialized(AimMotionEngine.Point.class);

            double var64 =
                    AimMotionEngine.Point.$vm$access$51(((AimMotionEngine) var14).currentAimPoint);

            int var68 =
                    var64 != 0.5
                            ? (!Double.isNaN(var64) && !Double.isNaN(0.5)
                                    ? Double.compare(var64, 0.5)
                                    : 1)
                            : 0;
            double var69;
            if (var68 < 0) {
                var69 = 0.86;
            } else {
                var69 = 0.14;
            }

            double var72 =
                    AimMotionEngine.Point.$vm$access$52(((AimMotionEngine) var14).currentAimPoint);

            int var76 =
                    var72 != 0.53
                            ? (!Double.isNaN(var72) && !Double.isNaN(0.53)
                                    ? Double.compare(var72, 0.53)
                                    : 1)
                            : 0;
            double var77;
            if (var76 < 0) {
                var77 = 0.82;
            } else {
                var77 = 0.24;
            }

            double var80 =
                    AimMotionEngine.Point.$vm$access$54(((AimMotionEngine) var14).currentAimPoint);

            int var84 =
                    var80 != 0.5
                            ? (!Double.isNaN(var80) && !Double.isNaN(0.5)
                                    ? Double.compare(var80, 0.5)
                                    : 1)
                            : 0;
            double var85;
            if (var84 < 0) {
                var85 = 0.86;
            } else {
                var85 = 0.14;
            }

            targetAimPoint = new AimMotionEngine.Point(var69, var77, var85);
        }

        if (var13) {
            double var87 = AimMotionEngine.Point.$vm$access$52(targetAimPoint);

            double var90 =
                    AimMotionEngine.Point.$vm$access$52(((AimMotionEngine) var14).currentAimPoint);

            double var94 = Math.abs(var87 - var90);

            int var98 =
                    var94 != 0.18
                            ? (!Double.isNaN(var94) && !Double.isNaN(0.18)
                                    ? Double.compare(var94, 0.18)
                                    : 1)
                            : 0;
            if (var98 < 0) {
                ClassInitialization.ensureInitialized(AimMotionEngine.Point.class);
                double var99 = AimMotionEngine.Point.$vm$access$51(targetAimPoint);

                double var102 =
                        AimMotionEngine.Point.$vm$access$52(
                                ((AimMotionEngine) var14).currentAimPoint);

                int var106 =
                        var102 != 0.53
                                ? (!Double.isNaN(var102) && !Double.isNaN(0.53)
                                        ? Double.compare(var102, 0.53)
                                        : 1)
                                : 0;
                double var107;
                if (var106 < 0) {
                    var107 = 0.82;
                } else {
                    var107 = 0.24;
                }

                double var109 = AimMotionEngine.Point.$vm$access$54(targetAimPoint);
                targetAimPoint = new AimMotionEngine.Point(var99, var107, var109);
            }
        }

        ((AimMotionEngine) var14).targetAimPoint = targetAimPoint;
        ((AimMotionEngine) var14).字怋 = var1;
        int var115;
        if (var13) {
            int var114 = ((AimMotionEngine) var14).random.nextInt((byte) 6);
            var115 = 6 + var114;
        } else {
            int var119 = ((AimMotionEngine) var14).random.nextInt((byte) 13);
            var115 = 9 + var119;
        }

        double var122 =
                AimMotionEngine.Point.$vm$f020a318bce0605c(
                        ((AimMotionEngine) var14).currentAimPoint, targetAimPoint);
        double pi = Math.PI;

        int var134 = (int) Math.ceil((var122 * pi) / 0.22);
        int var135 = Math.max(var115, var134);
        ((AimMotionEngine) var14).字怌 = var135;
    }

    public static double initialLeadBody(double error, double targetDelta) {
        double var17 = error * targetDelta;

        int var21 =
                var17 != 0.0
                        ? (!Double.isNaN(var17) && !Double.isNaN(0.0)
                                ? Double.compare(var17, 0.0)
                                : 1)
                        : 0;
        if (var21 > 0) {
            double var22 = Math.abs(error);

            double var32 = (Math.abs(targetDelta) * 2.0) + 8.0;
            int var34 =
                    var22 != var32
                            ? (!Double.isNaN(var22) && !Double.isNaN(var32)
                                    ? Double.compare(var22, var32)
                                    : -1)
                            : 0;
            if (var34 <= 0) {
                double var35 = Math.abs(error);
                double var37 = Math.abs(targetDelta);

                return Math.copySign(Math.min(var35, var37), error);
            }
        }

        return 0.0;
    }

    public static Object nextEasingBody(Object instance) {
        try {
            Object var10 = instance;
            int easingCursor = ((AimMotionEngine) instance).easingCursor;

            int length = Array.getLength(((AimMotionEngine) instance).easingBag);
            if (easingCursor >= length) {
                AimMotionEngine.Easing[] easingBag = ((AimMotionEngine) instance).easingBag;

                int var18 = Array.getLength(((AimMotionEngine) instance).easingBag) - 1;
                Object var19 = easingBag[var18];

                int length2 = Array.getLength(((AimMotionEngine) instance).easingBag);

                for (int var23 = length2 - 1; var23 > 0; var23 += -1) {
                    Random random = ((AimMotionEngine) var10).random;

                    int var26 = var23 + 1;
                    int var27 = random.nextInt(var26);

                    Object var29 = ((AimMotionEngine) var10).easingBag[var23];
                    AimMotionEngine.Easing[] easingBag2 = ((AimMotionEngine) var10).easingBag;

                    Object var32 = ((AimMotionEngine) var10).easingBag[var27];
                    ((Object[]) easingBag2)[var23] = var32;
                    AimMotionEngine.Easing[] easingBag3 = ((AimMotionEngine) var10).easingBag;
                    ((Object[]) easingBag3)[var27] = var29;
                }

                if (((Object) ((AimMotionEngine) var10).easingBag[0]) == var19) {
                    Object var39 = ((AimMotionEngine) var10).easingBag[0];
                    AimMotionEngine.Easing[] easingBag4 = ((AimMotionEngine) var10).easingBag;

                    Object var44 = ((AimMotionEngine) var10).easingBag[1];
                    ((Object[]) easingBag4)[0] = var44;
                    AimMotionEngine.Easing[] easingBag5 = ((AimMotionEngine) var10).easingBag;

                    ((Object[]) easingBag5)[1] = var39;
                }

                ((AimMotionEngine) var10).easingCursor = 0;
            }

            AimMotionEngine.Easing[] easingBag6 = ((AimMotionEngine) var10).easingBag;
            int easingCursor2 = ((AimMotionEngine) var10).easingCursor;

            int easingCursor3 = easingCursor2 + 1;
            ((AimMotionEngine) var10).easingCursor = easingCursor3;
            return easingBag6[easingCursor2];
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static double distanceScaleBody(double distance) {
        double var23 = (Math.max(0.0, distance) - 2.6) / 1.65;

        double var33 = Math.exp((-var23) * var23);
        double var35 = 0.14 * var33;
        return 0.86 + var35;
    }

    public static double interpolateBody(double from, double to, double progress) {
        double var25 = (to - from) * progress;
        return from + var25;
    }

    public static double quantizeBoundedBody(
            double value, double quantum, double minimum, double maximum) {
        double var29 = Math.round(value / quantum);

        double var33 = Math.ceil(minimum / quantum);

        double var37 = Math.floor(maximum / quantum);

        return clampBody(var29, var33, var37) * quantum;
    }

    public record Context(
            double distance,
            double speed,
            double fallDistance,
            double swing,
            double targetSpeed,
            double verticalSpeed,
            double closingSpeed) {
        @Override
        public final String toString() {
            return (String) toStringBody(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeBody(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsBody(this, other);
        }

        public double distance() {
            return distanceBody(this);
        }

        public double speed() {
            return speedBody(this);
        }

        public double fallDistance() {
            return fallDistanceBody(this);
        }

        public double swing() {
            return swingBody(this);
        }

        public double targetSpeed() {
            return targetSpeedBody(this);
        }

        public double verticalSpeed() {
            return verticalSpeedBody(this);
        }

        public double closingSpeed() {
            return closingSpeedBody(this);
        }

        // $VF: synthetic method
        private static String 躓區覗(AimMotionEngine.Context var0) {
            return RecordMethods.toString(
                    var0,
                    AimMotionEngine.Context.class,
                    "distance;speed;fallDistance;swing;targetSpeed;verticalSpeed;closingSpeed",
                    "1:distance\n1:speed\n1:fallDistance\n1:swing\n1:targetSpeed\n1:verticalSpeed\n1:closingSpeed");
        }

        // $VF: synthetic method
        private static int 橺珯荬(AimMotionEngine.Context var0) {
            return RecordMethods.hashCode(
                    var0,
                    AimMotionEngine.Context.class,
                    "distance;speed;fallDistance;swing;targetSpeed;verticalSpeed;closingSpeed",
                    "1:distance\n1:speed\n1:fallDistance\n1:swing\n1:targetSpeed\n1:verticalSpeed\n1:closingSpeed");
        }

        // $VF: synthetic method
        private static boolean 涭騐愯(AimMotionEngine.Context var0, Object var1) {
            return RecordMethods.equals(
                    var0,
                    var1,
                    AimMotionEngine.Context.class,
                    "distance;speed;fallDistance;swing;targetSpeed;verticalSpeed;closingSpeed",
                    "1:distance\n1:speed\n1:fallDistance\n1:swing\n1:targetSpeed\n1:verticalSpeed\n1:closingSpeed");
        }

        public static double $vm$access$49(AimMotionEngine.Context var0) {
            return var0.speed;
        }

        public static double $vm$access$50(AimMotionEngine.Context var0) {
            return var0.targetSpeed;
        }

        public static double $vm$access$53(AimMotionEngine.Context var0) {
            return var0.verticalSpeed;
        }

        public static double $vm$access$55(AimMotionEngine.Context var0) {
            return var0.distance;
        }

        public static double $vm$access$56(AimMotionEngine.Context var0) {
            return var0.fallDistance;
        }

        public static double $vm$access$57(AimMotionEngine.Context var0) {
            return var0.swing;
        }

        public static double $vm$access$58(AimMotionEngine.Context var0) {
            return var0.closingSpeed;
        }

        public static double closingSpeedBody(Object instance) {
            return ((AimMotionEngine.Context) instance).closingSpeed;
        }

        public static double distanceBody(Object instance) {
            return ((AimMotionEngine.Context) instance).distance;
        }

        public static boolean equalsBody(Object instance, Object other) {
            return 涭騐愯((AimMotionEngine.Context) instance, other);
        }

        public static double fallDistanceBody(Object instance) {
            return ((AimMotionEngine.Context) instance).fallDistance;
        }

        public static int hashCodeBody(Object instance) {
            return 橺珯荬((AimMotionEngine.Context) instance);
        }

        public static double speedBody(Object instance) {
            return ((AimMotionEngine.Context) instance).speed;
        }

        public static double swingBody(Object instance) {
            return ((AimMotionEngine.Context) instance).swing;
        }

        public static double targetSpeedBody(Object instance) {
            return ((AimMotionEngine.Context) instance).targetSpeed;
        }

        public static Object toStringBody(Object instance) {
            return 躓區覗((AimMotionEngine.Context) instance);
        }

        public static double verticalSpeedBody(Object instance) {
            return ((AimMotionEngine.Context) instance).verticalSpeed;
        }
    }

    public static enum Easing {
        IN_SINE,
        OUT_SINE,
        IN_OUT_SINE,
        IN_QUAD,
        OUT_QUAD,
        IN_OUT_QUAD,
        IN_CUBIC,
        OUT_CUBIC,
        IN_OUT_CUBIC,
        IN_QUART,
        OUT_QUART,
        IN_OUT_QUART,
        IN_QUINT,
        OUT_QUINT,
        IN_OUT_QUINT,
        IN_EXPO,
        OUT_EXPO,
        IN_OUT_EXPO,
        IN_CIRC,
        OUT_CIRC,
        IN_OUT_CIRC,
        IN_BACK,
        OUT_BACK,
        IN_OUT_BACK,
        IN_ELASTIC,
        OUT_ELASTIC,
        IN_OUT_ELASTIC,
        IN_BOUNCE,
        OUT_BOUNCE,
        IN_OUT_BOUNCE;

        double apply(double progress) {
            return applyBody(this, progress);
        }

        public static double applyBody(Object instance, double progress) {
            double var19 = AimMotionEngine.$vm$access$44(progress, 0.0, 1.0);

            int var23 =
                    var19 != 0.0
                            ? (!Double.isNaN(var19) && !Double.isNaN(0.0)
                                    ? Double.compare(var19, 0.0)
                                    : -1)
                            : 0;
            if (var23 != 0) {
                int var26 =
                        var19 != 1.0
                                ? (!Double.isNaN(var19) && !Double.isNaN(1.0)
                                        ? Double.compare(var19, 1.0)
                                        : -1)
                                : 0;
                if (var26 != 0) {
                    int var29 = ((AimMotionEngine.Easing) instance).ordinal() / 3;

                    int var32 = ((AimMotionEngine.Easing) instance).ordinal() % 3;
                    if (var32 == 0) {
                        return $vm$1931a8082d0473a5(var29, var19);
                    }

                    if (var32 == 1) {
                        double var40 = 1.0 - var19;
                        double var42 = $vm$1931a8082d0473a5(var29, var40);
                        return 1.0 - var42;
                    }

                    int var48 =
                            var19 != 0.5
                                    ? (!Double.isNaN(var19) && !Double.isNaN(0.5)
                                            ? Double.compare(var19, 0.5)
                                            : 1)
                                    : 0;
                    double var57;
                    if (var48 < 0) {
                        double var51 = var19 * 2.0;

                        var57 = $vm$1931a8082d0473a5(var29, var51) / 2.0;
                    } else {
                        double var65 = var19 * 2.0;
                        double var67 = 2.0 - var65;

                        double var73 = $vm$1931a8082d0473a5(var29, var67) / 2.0;
                        var57 = 1.0 - var73;
                    }

                    return var57;
                }
            }

            return var19;
        }

        public static Object $vm$bae9de1075c0db3e(Object var0) {
            Enum var12 = Enum.valueOf(AimMotionEngine.Easing.class, (String) var0);
            return (AimMotionEngine.Easing) var12;
        }

        public static Object $vm$5931be1335f6b641() {
            return (AimMotionEngine.Easing[]) ((Object) values().clone());
        }

        public static double $vm$1931a8082d0473a5(int var0, double var1) {
            double var27;
            switch (var0) {
                case 0:
                    double pi = Math.PI;

                    double var25 = Math.cos((var1 * pi) / 2.0);
                    var27 = 1.0 - var25;
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                    double var31 = var0 + 1;
                    var27 = Math.pow(var1, var31);
                    break;
                case 5:
                    double var41 = (10.0 * var1) - 10.0;
                    var27 = Math.pow(2.0, var41);
                    break;
                case 6:
                    double var51 = var1 * var1;
                    double var53 = 1.0 - var51;

                    double var57 = Math.sqrt(Math.max(0.0, var53));
                    var27 = 1.0 - var57;
                    break;
                case 7:
                    double var65 = ((2.70158 * var1) * var1) * var1;

                    double var71 = (1.70158 * var1) * var1;
                    var27 = var65 - var71;
                    break;
                case 8:
                    double var81 = (10.0 * var1) - 10.0;

                    double var85 = -Math.pow(2.0, var81);

                    double var97 = ((10.0 * var1) - 10.75) * 2.0;
                    double pi2 = Math.PI;

                    double var107 = Math.sin((var97 * pi2) / 3.0);
                    var27 = var85 * var107;
                    break;
                default:
                    double var115 = $vm$014922e33beaf424(1.0 - var1);
                    var27 = 1.0 - var115;
            }

            return var27;
        }

        public static Object $vm$bdf19bc972084f46() {
            AimMotionEngine.Easing[] var10 = new AimMotionEngine.Easing[30];

            AimMotionEngine.Easing inSine = IN_SINE;
            var10[0] = inSine;

            AimMotionEngine.Easing outSine = OUT_SINE;
            var10[1] = outSine;

            AimMotionEngine.Easing inOutSine = IN_OUT_SINE;
            var10[2] = inOutSine;

            AimMotionEngine.Easing inQuad = IN_QUAD;
            var10[3] = inQuad;

            AimMotionEngine.Easing outQuad = OUT_QUAD;
            var10[4] = outQuad;

            AimMotionEngine.Easing inOutQuad = IN_OUT_QUAD;
            var10[5] = inOutQuad;

            AimMotionEngine.Easing inCubic = IN_CUBIC;
            var10[6] = inCubic;

            AimMotionEngine.Easing outCubic = OUT_CUBIC;
            var10[7] = outCubic;

            AimMotionEngine.Easing inOutCubic = IN_OUT_CUBIC;
            var10[8] = inOutCubic;

            AimMotionEngine.Easing inQuart = IN_QUART;
            var10[9] = inQuart;

            AimMotionEngine.Easing outQuart = OUT_QUART;
            var10[10] = outQuart;

            AimMotionEngine.Easing inOutQuart = IN_OUT_QUART;
            var10[11] = inOutQuart;

            AimMotionEngine.Easing inQuint = IN_QUINT;
            var10[12] = inQuint;

            AimMotionEngine.Easing outQuint = OUT_QUINT;
            var10[13] = outQuint;

            AimMotionEngine.Easing inOutQuint = IN_OUT_QUINT;
            var10[14] = inOutQuint;

            AimMotionEngine.Easing inExpo = IN_EXPO;
            var10[15] = inExpo;

            AimMotionEngine.Easing outExpo = OUT_EXPO;
            var10[16] = outExpo;

            AimMotionEngine.Easing inOutExpo = IN_OUT_EXPO;
            var10[17] = inOutExpo;

            AimMotionEngine.Easing inCirc = IN_CIRC;
            var10[18] = inCirc;

            AimMotionEngine.Easing outCirc = OUT_CIRC;
            var10[19] = outCirc;

            AimMotionEngine.Easing inOutCirc = IN_OUT_CIRC;
            var10[20] = inOutCirc;

            AimMotionEngine.Easing inBack = IN_BACK;
            var10[21] = inBack;

            AimMotionEngine.Easing outBack = OUT_BACK;
            var10[22] = outBack;

            AimMotionEngine.Easing inOutBack = IN_OUT_BACK;
            var10[23] = inOutBack;

            AimMotionEngine.Easing inElastic = IN_ELASTIC;
            var10[24] = inElastic;

            AimMotionEngine.Easing outElastic = OUT_ELASTIC;
            var10[25] = outElastic;

            AimMotionEngine.Easing inOutElastic = IN_OUT_ELASTIC;
            var10[26] = inOutElastic;

            AimMotionEngine.Easing inBounce = IN_BOUNCE;
            var10[27] = inBounce;

            AimMotionEngine.Easing outBounce = OUT_BOUNCE;
            var10[28] = outBounce;

            AimMotionEngine.Easing inOutBounce = IN_OUT_BOUNCE;
            var10[29] = inOutBounce;
            return var10;
        }

        public static double $vm$014922e33beaf424(double var0) {
            int var15 =
                    var0 != 0.36363636363636365
                            ? (!Double.isNaN(var0) && !Double.isNaN(0.36363636363636365)
                                    ? Double.compare(var0, 0.36363636363636365)
                                    : 1)
                            : 0;
            if (var15 < 0) {
                return (7.5625 * var0) * var0;
            } else {
                int var24 =
                        var0 != 0.7272727272727273
                                ? (!Double.isNaN(var0) && !Double.isNaN(0.7272727272727273)
                                        ? Double.compare(var0, 0.7272727272727273)
                                        : 1)
                                : 0;
                if (var24 < 0) {
                    double var27 = var0 - 0.5454545454545454;

                    return ((7.5625 * var27) * var27) + 0.75;
                } else {
                    int var41 =
                            var0 != 0.9090909090909091
                                    ? (!Double.isNaN(var0) && !Double.isNaN(0.9090909090909091)
                                            ? Double.compare(var0, 0.9090909090909091)
                                            : 1)
                                    : 0;
                    if (var41 < 0) {
                        double var44 = var0 - 0.8181818181818182;

                        return ((7.5625 * var44) * var44) + 0.9375;
                    } else {
                        double var58 = var0 - 0.9545454545454546;

                        return ((7.5625 * var58) * var58) + 0.984375;
                    }
                }
            }
        }
    }

    public static enum Phase {
        AIM,
        RELEASE;

        public static Object $vm$574b96de00de57a5(Object var0) {
            Enum var12 = Enum.valueOf(AimMotionEngine.Phase.class, (String) var0);
            return (AimMotionEngine.Phase) var12;
        }

        public static Object $vm$93cd3fb5c8da8ea2() {
            return (AimMotionEngine.Phase[]) ((Object) values().clone());
        }

        public static Object $vm$57e3086c5c58fb18() {
            AimMotionEngine.Phase[] var10 = new AimMotionEngine.Phase[2];

            AimMotionEngine.Phase aim = AIM;
            var10[0] = aim;

            AimMotionEngine.Phase release = RELEASE;
            var10[1] = release;
            return var10;
        }
    }

    public record Point(double x, double y, double z) {
        @Override
        public final String toString() {
            return (String) toStringBody(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeBody(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsBody(this, other);
        }

        public double x() {
            return $vm$92873280de105973(this);
        }

        public double y() {
            return $vm$55058fe46435345f(this);
        }

        public double z() {
            return $vm$18079bee96f36463(this);
        }

        // $VF: synthetic method
        private static String 哪拓靱(AimMotionEngine.Point var0) {
            return RecordMethods.toString(
                    var0, AimMotionEngine.Point.class, "x;y;z", "1:x\n1:y\n1:z");
        }

        // $VF: synthetic method
        private static int 偛蘡罭(AimMotionEngine.Point var0) {
            return RecordMethods.hashCode(
                    var0, AimMotionEngine.Point.class, "x;y;z", "1:x\n1:y\n1:z");
        }

        // $VF: synthetic method
        private static boolean 偠狣紖(AimMotionEngine.Point var0, Object var1) {
            return RecordMethods.equals(
                    var0, var1, AimMotionEngine.Point.class, "x;y;z", "1:x\n1:y\n1:z");
        }

        public static double $vm$access$51(AimMotionEngine.Point var0) {
            return var0.x;
        }

        public static double $vm$access$52(AimMotionEngine.Point var0) {
            return var0.y;
        }

        public static double $vm$access$54(AimMotionEngine.Point var0) {
            return var0.z;
        }

        public static boolean equalsBody(Object instance, Object other) {
            return 偠狣紖((AimMotionEngine.Point) instance, other);
        }

        public static int hashCodeBody(Object instance) {
            return 偛蘡罭((AimMotionEngine.Point) instance);
        }

        public static Object toStringBody(Object instance) {
            return 哪拓靱((AimMotionEngine.Point) instance);
        }

        public static double $vm$92873280de105973(Object var0) {
            return ((AimMotionEngine.Point) var0).x;
        }

        public static double $vm$55058fe46435345f(Object var0) {
            return ((AimMotionEngine.Point) var0).y;
        }

        public static double $vm$18079bee96f36463(Object var0) {
            return ((AimMotionEngine.Point) var0).z;
        }

        public static double $vm$f020a318bce0605c(Object var0, Object var1) {
            double x = ((AimMotionEngine.Point) var0).x;
            double x2 = ((AimMotionEngine.Point) var1).x;

            double var21 = Math.pow(x - x2, 2.0);
            double y = ((AimMotionEngine.Point) var0).y;
            double y2 = ((AimMotionEngine.Point) var1).y;

            double var31 = Math.pow(y - y2, 2.0);
            double var33 = var21 + var31;
            double z = ((AimMotionEngine.Point) var0).z;
            double z2 = ((AimMotionEngine.Point) var1).z;

            double var43 = Math.pow(z - z2, 2.0);

            return Math.sqrt(var33 + var43);
        }
    }

    public record Turn(float yaw, float pitch) {
        @Override
        public final String toString() {
            return (String) toStringBody(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeBody(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsBody(this, other);
        }

        public float yaw() {
            return yawBody(this);
        }

        public float pitch() {
            return pitchBody(this);
        }

        // $VF: synthetic method
        private static String 潞謇偮(AimMotionEngine.Turn var0) {
            return RecordMethods.toString(
                    var0, AimMotionEngine.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        // $VF: synthetic method
        private static int 涋皤庂(AimMotionEngine.Turn var0) {
            return RecordMethods.hashCode(
                    var0, AimMotionEngine.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        // $VF: synthetic method
        private static boolean 耧歐瓀(AimMotionEngine.Turn var0, Object var1) {
            return RecordMethods.equals(
                    var0, var1, AimMotionEngine.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        public static boolean equalsBody(Object instance, Object other) {
            return 耧歐瓀((AimMotionEngine.Turn) instance, other);
        }

        public static int hashCodeBody(Object instance) {
            return 涋皤庂((AimMotionEngine.Turn) instance);
        }

        public static float pitchBody(Object instance) {
            return ((AimMotionEngine.Turn) instance).pitch;
        }

        public static Object toStringBody(Object instance) {
            return 潞謇偮((AimMotionEngine.Turn) instance);
        }

        public static float yawBody(Object instance) {
            return ((AimMotionEngine.Turn) instance).yaw;
        }
    }
}
