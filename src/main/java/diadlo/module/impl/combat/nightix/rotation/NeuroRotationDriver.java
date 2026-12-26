package diadlo.module.impl.combat.nightix.rotation;

import java.util.Random;
import diadlo.module.impl.combat.nightix.rotation.AimMath.History;
import diadlo.module.impl.combat.nightix.rotation.NeuroMotionReplay.Cursor;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class NeuroRotationDriver {
    private static final float MAX_YAW_STEP = 40.0F;
    private static final float MAX_PITCH_STEP = 28.0F;
    private static final float MAX_URGENT_YAW_STEP = 54.0F;
    private static final float MAX_URGENT_PITCH_STEP = 38.0F;
    private final History history;
    private final Cursor replayCursor;
    private final float[] features;
    private final Random random;
    private Object currentModel;
    private Object work;
    private boolean usingReplay;
    private int outsideTargetTicks;

    public NeuroRotationDriver(Random var1) {
        ClassInitialization.ensureInitialized(History.class);

        this.history = new History();
        ClassInitialization.ensureInitialized(Cursor.class);

        this.replayCursor = new Cursor();

        this.features = (new float[29]);
        this.random = var1;
    }

    public void reset() {
        resetBody(this);
    }

    public void onAttack() {
        onAttackBody(this);
    }

    public void recordCorrection(float yawDelta, float pitchDelta) {
        recordCorrectionBody(this, yawDelta, pitchDelta);
    }

    public boolean usingReplay() {
        return usingReplayBody(this);
    }

    public int run() {
        return runBody(this);
    }

    public void step(
            NeuroRotationModel model,
            float yaw,
            float pitch,
            float[] targetBounds,
            float cooldown,
            boolean onGround,
            float mouseStep,
            float[] output) {
        stepBody(this, model, yaw, pitch, targetBounds, cooldown, onGround, mouseStep, output);
    }

    public void stepWithAttackState(
            NeuroRotationModel model,
            float yaw,
            float pitch,
            float[] targetBounds,
            float cooldown,
            boolean onGround,
            boolean attackReady,
            boolean urgent,
            float mouseStep,
            float[] output) {
        stepWithAttackStateBody(
                this,
                model,
                yaw,
                pitch,
                targetBounds,
                cooldown,
                onGround,
                attackReady,
                urgent,
                mouseStep,
                output);
    }

    public static void resetBody(Object instance) {
        History.resetBody(((NeuroRotationDriver) instance).history);

        Cursor.resetBody(((NeuroRotationDriver) instance).replayCursor);

        ((NeuroRotationDriver) instance).outsideTargetTicks = 0;
    }

    public static int runBody(Object instance) {
        return Cursor.runBody(((NeuroRotationDriver) instance).replayCursor);
    }

    public static boolean usingReplayBody(Object instance) {
        return ((NeuroRotationDriver) instance).usingReplay;
    }

    public static void onAttackBody(Object instance) {
        History.$vm$11908d717909e736(((NeuroRotationDriver) instance).history);
    }

    public static void recordCorrectionBody(Object instance, float yawDelta, float pitchDelta) {
        History.$vm$6705f1941db59e8a(
                ((NeuroRotationDriver) instance).history, yawDelta, pitchDelta);
    }

    public static void stepBody(
            Object instance,
            Object model,
            float yaw,
            float pitch,
            Object targetBounds,
            float cooldown,
            boolean onGround,
            float mouseStep,
            Object output) {
        boolean var27;
        boolean var36;
        label31:
        {
            var27 = false;

            int var30 =
                    cooldown != 0.72F
                            ? (!Float.isNaN(cooldown) && !Float.isNaN(0.72F)
                                    ? Float.compare(cooldown, 0.72F)
                                    : -1)
                            : 0;
            if (var30 >= 0) {
                float var33 = ((float[]) targetBounds)[4];

                int var35 =
                        var33 != 3.5F
                                ? (!Float.isNaN(var33) && !Float.isNaN(3.5F)
                                        ? Float.compare(var33, 3.5F)
                                        : 1)
                                : 0;
                if (var35 <= 0) {
                    var36 = true;
                    break label31;
                }
            }

            var36 = false;
        }

        stepWithAttackStateBody(
                instance,
                model,
                yaw,
                pitch,
                targetBounds,
                cooldown,
                onGround,
                var27,
                var36,
                mouseStep,
                output);
    }

    public static void stepWithAttackStateBody(
            Object instance,
            Object model,
            float yaw,
            float pitch,
            Object targetBounds,
            float cooldown,
            boolean onGround,
            boolean attackReady,
            boolean urgent,
            float mouseStep,
            Object output) {
        boolean var25 = attackReady;
        boolean var27 = urgent;
        Object currentModel = ((NeuroRotationDriver) instance).currentModel;
        if (model != currentModel) {
            ((NeuroRotationDriver) instance).currentModel = model;
            Object work = NeuroRotationModel.newWorkBody(model);
            ((NeuroRotationDriver) instance).work = work;
            resetBody(instance);
        }

        float var38;
        float var41;
        float var43;
        float var45;
        float var47;
        float var49;
        boolean var54;
        label192:
        {
            var38 = AimMath.wrapDegrees(((float[]) targetBounds)[0] - yaw);

            var41 = ((float[]) targetBounds)[1] - pitch;

            var43 = ((float[]) targetBounds)[2];

            var45 = ((float[]) targetBounds)[3];

            var47 = Math.min(var43, 26.0F);

            var49 = Math.min(var45, 20.0F);
            float var50 = Math.abs(var38);
            int var51 =
                    var50 != var47
                            ? (!Float.isNaN(var50) && !Float.isNaN(var47)
                                    ? Float.compare(var50, var47)
                                    : 1)
                            : 0;
            if (var51 <= 0) {
                float var52 = Math.abs(var41);
                int var53 =
                        var52 != var49
                                ? (!Float.isNaN(var52) && !Float.isNaN(var49)
                                        ? Float.compare(var52, var49)
                                        : 1)
                                : 0;
                if (var53 <= 0) {
                    var54 = true;
                    break label192;
                }
            }

            var54 = false;
        }

        int outsideTargetTicks;
        if (var54) {
            outsideTargetTicks = 0;
        } else {
            outsideTargetTicks = ((NeuroRotationDriver) instance).outsideTargetTicks + 1;
        }

        ((NeuroRotationDriver) instance).outsideTargetTicks = outsideTargetTicks;
        boolean var59;
        boolean var60;
        if (!var25 && !var27) {
            var59 = false;
            var60 = false;
        } else {
            var59 = true;
            var60 = true;
        }

        boolean var66;
        boolean var67;
        label174:
        {
            int var63 = Math.min(NeuroRotationModel.maxStillTicksBody(model), (byte) 6);
            if (var54 && !var25) {
                if (History.$vm$9cf08dfe600f5be6(((NeuroRotationDriver) instance).history)
                        < var63) {
                    var66 = true;
                    var67 = true;
                    break label174;
                }
            }

            var66 = false;
            var67 = false;
        }

        boolean usingReplay;
        label168:
        {
            History history = ((NeuroRotationDriver) instance).history;

            float var70 = ((float[]) targetBounds)[0];

            float var72 = ((float[]) targetBounds)[1];

            float var74 = ((float[]) targetBounds)[4];
            float[] features = ((NeuroRotationDriver) instance).features;
            History.featuresBody(
                    history, yaw, pitch, var70, var72, var43, var45, var74, cooldown, onGround,
                    features);

            if (NeuroRotationModel.motionReplayBody(model) != null) {
                Object motionReplayResult = NeuroRotationModel.motionReplayBody(model);
                float[] features2 = ((NeuroRotationDriver) instance).features;
                Cursor replayCursor = ((NeuroRotationDriver) instance).replayCursor;

                if (NeuroMotionReplay.sampleConstrainedBody(
                        motionReplayResult,
                        features2,
                        replayCursor,
                        var38,
                        var41,
                        var47,
                        var49,
                        var66,
                        var59,
                        output)) {
                    usingReplay = true;
                    break label168;
                }
            }

            usingReplay = false;
        }

        ((NeuroRotationDriver) instance).usingReplay = usingReplay;

        if (!((NeuroRotationDriver) instance).usingReplay) {
            float[] features3 = ((NeuroRotationDriver) instance).features;
            Object work2 = ((NeuroRotationDriver) instance).work;
            Random random = ((NeuroRotationDriver) instance).random;
            float var88;
            if (var60) {
                var88 = 0.55F;
            } else {
                var88 = 0.72F;
            }

            NeuroRotationModel.sampleConstrainedBody(
                    model, features3, work2, random, var88, var66, var59, var38, var41, var47,
                    var49, output);
        }

        float humanMeanStepResult = NeuroRotationModel.humanMeanStepBody(model);

        int var93 =
                humanMeanStepResult != 0.5F
                        ? (!Float.isNaN(humanMeanStepResult) && !Float.isNaN(0.5F)
                                ? Float.compare(humanMeanStepResult, 0.5F)
                                : -1)
                        : 0;
        float var94;
        if (var93 > 0) {
            var94 = NeuroRotationModel.humanMeanStepBody(model);
        } else {
            var94 = 10.0F;
        }

        float var95 = Math.min(24.0F, var94);
        float var96 = Math.max(6.0F, var95);

        float var100 = ((float[]) output)[0];

        float var103 = History.$vm$b0256d28b0798c99(((NeuroRotationDriver) instance).history);

        float var107 =
                $vm$b8f03e0e2a040a8c(
                        instance,
                        var100,
                        var38,
                        var47,
                        var103,
                        var96,
                        attackReady,
                        urgent,
                        40.0F,
                        54.0F,
                        true);
        ((float[]) output)[0] = var107;

        float var111 = ((float[]) output)[1];

        float var114 = History.$vm$bbf48dbc33742990(((NeuroRotationDriver) instance).history);

        float var116 = var96 * 0.75F;

        float var120 =
                $vm$b8f03e0e2a040a8c(
                        instance,
                        var111,
                        var41,
                        var49,
                        var114,
                        var116,
                        attackReady,
                        urgent,
                        28.0F,
                        38.0F,
                        false);
        ((float[]) output)[1] = var120;

        float var122 = Math.max(mouseStep, 0.05F);
        if (!var67) {
            float var125 = Math.abs(((float[]) output)[0]);

            float var127 = var122 * 0.5F;
            int var128 =
                    var125 != var127
                            ? (!Float.isNaN(var125) && !Float.isNaN(var127)
                                    ? Float.compare(var125, var127)
                                    : 1)
                            : 0;
            if (var128 < 0) {
                float var131 = Math.abs(((float[]) output)[1]);

                float var133 = var122 * 0.5F;
                int var134 =
                        var131 != var133
                                ? (!Float.isNaN(var131) && !Float.isNaN(var133)
                                        ? Float.compare(var131, var133)
                                        : 1)
                                : 0;
                label139:
                if (var134 < 0) {
                    float var135 = Math.abs(var38);
                    int var136 =
                            var135 != var122
                                    ? (!Float.isNaN(var135) && !Float.isNaN(var122)
                                            ? Float.compare(var135, var122)
                                            : -1)
                                    : 0;
                    if (var136 <= 0) {
                        float var137 = Math.abs(var41);
                        int var138 =
                                var137 != var122
                                        ? (!Float.isNaN(var137) && !Float.isNaN(var122)
                                                ? Float.compare(var137, var122)
                                                : -1)
                                        : 0;
                        if (var138 <= 0) {
                            break label139;
                        }
                    }

                    float var139 = Math.abs(var38);
                    float var140 = Math.abs(var41);
                    int var141 =
                            var139 != var140
                                    ? (!Float.isNaN(var139) && !Float.isNaN(var140)
                                            ? Float.compare(var139, var140)
                                            : -1)
                                    : 0;
                    if (var141 >= 0) {
                        float var143 = Math.copySign(var122, var38);
                        ((float[]) output)[0] = var143;
                    } else {
                        float var145 = Math.copySign(var122, var41);
                        ((float[]) output)[1] = var145;
                    }
                }
            }
        }

        int var147 =
                mouseStep != 0.0F
                        ? (!Float.isNaN(mouseStep) && !Float.isNaN(0.0F)
                                ? Float.compare(mouseStep, 0.0F)
                                : -1)
                        : 0;
        if (var147 > 0) {
            float var153 =
                    $vm$43886fe6fd2e17d1(
                            ((float[]) output)[0], var38, var47, attackReady, mouseStep, true);
            ((float[]) output)[0] = var153;

            float var159 =
                    $vm$43886fe6fd2e17d1(
                            ((float[]) output)[1], var41, var49, attackReady, mouseStep, false);
            ((float[]) output)[1] = var159;
        }

        float var160 = -90.0F;

        float var163 = ((float[]) output)[1];
        float var164 = pitch + var163;
        float var165 = Math.min(90.0F, var164);

        float var168 = Math.max(var160, var165) - pitch;
        ((float[]) output)[1] = var168;
        History history2 = ((NeuroRotationDriver) instance).history;

        float var171 = ((float[]) output)[0];

        float var173 = ((float[]) output)[1];

        float var175 = ((float[]) targetBounds)[0];

        float var177 = ((float[]) targetBounds)[1];
        History.$vm$3779a36cbcd6473d(history2, var171, var173, var175, var177);
    }

    public static float $vm$43886fe6fd2e17d1(
            float var0, float var1, float var2, boolean var3, float var4, boolean var5) {
        boolean var18 = var3;

        float var24 = ((float) Math.round(var0 / var4)) * var4;
        if (var18) {
            float var25 = $vm$189a73c3cf2facb9(var1, var24, var5);
            float var26 = Math.abs(var25);

            float var28 = var2 * 0.92F;
            int var29 =
                    var26 != var28
                            ? (!Float.isNaN(var26) && !Float.isNaN(var28)
                                    ? Float.compare(var26, var28)
                                    : -1)
                            : 0;
            if (var29 > 0) {
                float var30 = Math.copySign(var4, var25);
                float var31 = var24 + var30;

                float var33 = Math.abs($vm$189a73c3cf2facb9(var1, var31, var5));
                float var34 = Math.abs(var25);
                int var35 =
                        var33 != var34
                                ? (!Float.isNaN(var33) && !Float.isNaN(var34)
                                        ? Float.compare(var33, var34)
                                        : 1)
                                : 0;
                if (var35 < 0) {
                    var24 = var31;
                }
            }
        }

        return var24;
    }

    public static float $vm$b8f03e0e2a040a8c(
            Object var0,
            float var1,
            float var2,
            float var3,
            float var4,
            float var5,
            boolean var6,
            boolean var7,
            float var8,
            float var9,
            boolean var10) {
        float var20 = var1;
        boolean var25 = var6;
        boolean var26 = var7;
        float var31 = Math.abs(var2);
        int var32 =
                var31 != var3
                        ? (!Float.isNaN(var31) && !Float.isNaN(var3)
                                ? Float.compare(var31, var3)
                                : 1)
                        : 0;
        boolean var33;
        var33 = var32 <= 0;

        boolean var34;
        var34 = !(!var25 && !var26);

        float var35 = $vm$189a73c3cf2facb9(var2, var1, var10);

        float var37 = var3 * 0.85F;
        int var38 =
                var31 != var37
                        ? (!Float.isNaN(var31) && !Float.isNaN(var37)
                                ? Float.compare(var31, var37)
                                : -1)
                        : 0;
        if (var38 > 0) {
            float var39 = var1 * var2;

            int var41 =
                    var39 != 0.0F
                            ? (!Float.isNaN(var39) && !Float.isNaN(0.0F)
                                    ? Float.compare(var39, 0.0F)
                                    : 1)
                            : 0;
            if (var41 < 0) {
                float var42 = var4 * var2;

                int var44 =
                        var42 != 0.0F
                                ? (!Float.isNaN(var42) && !Float.isNaN(0.0F)
                                        ? Float.compare(var42, 0.0F)
                                        : -1)
                                : 0;
                float var45;
                if (var44 > 0) {
                    var45 = Math.abs(var4);
                } else {
                    var45 = 0.0F;
                }

                float var46;
                if (var25) {
                    var46 = 0.85F;
                } else if (var26) {
                    var46 = 0.55F;
                } else {
                    var46 = 0.34F;
                }

                float var48 = var45 * 0.6F;

                float var53 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.08F;
                float var54 = var46 + var53;
                float var55 = var31 * var54;
                float var56 = Math.max(var48, var55);
                float var57 = Math.min(var31, var56);
                float var58;
                if (var34) {
                    var58 = var9;
                } else {
                    var58 = var8;
                }

                var20 = Math.copySign(Math.min(var57, var58), var2);
                var35 = $vm$189a73c3cf2facb9(var2, var20, var10);
            }
        }

        float var60;
        if (var25) {
            var60 = 0.72F;
        } else if (var26) {
            var60 = 0.85F;
        } else {
            var60 = 1.05F;
        }

        float var61 = var3 * var60;
        float var62 = var2 * var35;

        int var64 =
                var62 != 0.0F
                        ? (!Float.isNaN(var62) && !Float.isNaN(0.0F)
                                ? Float.compare(var62, 0.0F)
                                : 1)
                        : 0;
        if (var64 < 0) {
            float var65 = Math.abs(var35);
            int var66 =
                    var65 != var61
                            ? (!Float.isNaN(var65) && !Float.isNaN(var61)
                                    ? Float.compare(var65, var61)
                                    : -1)
                            : 0;
            if (var66 > 0) {
                float var71 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.35F;
                float var72 = 0.6F + var71;

                float var76 = -Math.copySign(var61 * var72, var2);
                var20 = $vm$189a73c3cf2facb9(var2, var76, var10);
                var35 = $vm$189a73c3cf2facb9(var2, var20, var10);
            }
        }

        float var77;
        if (var25) {
            var77 = 0.82F;
        } else if (var26) {
            var77 = 0.9F;
        } else {
            var77 = 1.1F;
        }

        float var78 = var3 * var77;
        if (var33) {
            float var79 = Math.abs(var35);
            int var80 =
                    var79 != var78
                            ? (!Float.isNaN(var79) && !Float.isNaN(var78)
                                    ? Float.compare(var79, var78)
                                    : -1)
                            : 0;
            if (var80 > 0) {
                float var85 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.28F;
                float var86 = 0.65F + var85;

                float var88 = Math.copySign(var78 * var86, var35);
                var20 = $vm$189a73c3cf2facb9(var2, var88, var10);
                var35 = $vm$189a73c3cf2facb9(var2, var20, var10);
            }
        }

        float var94;
        if (var25) {
            float var93 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.22F;
            var94 = 0.55F + var93;
        } else if (var26) {
            float var99 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.16F;
            var94 = 0.68F + var99;
        } else {
            float var104 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.14F;
            var94 = 0.78F + var104;
        }

        float var105 = var3 * var94;
        float var106;
        if (var25) {
            var106 = 0.86F;
        } else {
            var106 = 0.95F;
        }

        float var107 = var3 * var106;
        float var108 = Math.abs(var35);
        int var109 =
                var108 != var107
                        ? (!Float.isNaN(var108) && !Float.isNaN(var107)
                                ? Float.compare(var108, var107)
                                : -1)
                        : 0;
        if (var109 > 0) {
            int var110 =
                    var31 != var105
                            ? (!Float.isNaN(var31) && !Float.isNaN(var105)
                                    ? Float.compare(var31, var105)
                                    : -1)
                            : 0;
            if (var110 > 0) {
                float var111 = var31 - var105;
                float var112 = var4 * var2;

                int var114 =
                        var112 != 0.0F
                                ? (!Float.isNaN(var112) && !Float.isNaN(0.0F)
                                        ? Float.compare(var112, 0.0F)
                                        : -1)
                                : 0;
                float var115;
                if (var114 > 0) {
                    var115 = Math.abs(var4);
                } else {
                    var115 = 0.0F;
                }

                float var116 = var20 * var2;

                int var118 =
                        var116 != 0.0F
                                ? (!Float.isNaN(var116) && !Float.isNaN(0.0F)
                                        ? Float.compare(var116, 0.0F)
                                        : -1)
                                : 0;
                float var119;
                if (var118 > 0) {
                    var119 = Math.abs(var20);
                } else {
                    var119 = 0.0F;
                }

                float var127;
                if (var25) {
                    float var124 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.14F;
                    float var125 = 0.92F + var124;
                    float var126 = var9 * var125;
                    var127 = Math.min(var111, var126);
                } else if (var26) {
                    float var132 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.16F;
                    float var133 = 0.54F + var132;

                    float var135 = var115 * 1.75F;

                    float var137 = var5 * 1.15F;
                    float var138 = var135 + var137;

                    float var140 = var5 * 1.4F;
                    float var141 = Math.max(var138, var140);

                    float var143 = var8 * 1.1F;

                    float var147 = Math.max(var111 * var133, 2.5F);
                    float var148 = Math.min(var141, var147);
                    float var149 = Math.min(var143, var148);
                    var127 = Math.min(var111, var149);
                } else {
                    int outsideTargetTicks = ((NeuroRotationDriver) var0).outsideTargetTicks;

                    float var152;
                    if (outsideTargetTicks <= 1) {
                        var152 = 0.24F;
                    } else {
                        if (((NeuroRotationDriver) var0).outsideTargetTicks == 2) {
                            var152 = 0.34F;
                        } else {
                            var152 = 0.44F;
                        }
                    }

                    float var158 = ((NeuroRotationDriver) var0).random.nextFloat() * 0.1F;
                    float var159 = var152 + var158;

                    float var161 = var115 * 1.65F;

                    float var163 = var5 * 0.95F;
                    float var164 = var161 + var163;

                    float var166 = var5 * 1.1F;
                    float var167 = Math.max(var164, var166);

                    float var171 = Math.max(var111 * var159, 1.5F);
                    float var172 = Math.min(var167, var171);
                    float var173 = Math.min(var8, var172);
                    var127 = Math.min(var111, var173);
                }

                int var174 =
                        var119 != var127
                                ? (!Float.isNaN(var119) && !Float.isNaN(var127)
                                        ? Float.compare(var119, var127)
                                        : 1)
                                : 0;
                if (var174 < 0) {
                    var20 = Math.copySign(var127, var2);
                }
            }
        }

        float var176;
        if (var34) {
            var176 = var9 * 1.08F;
        } else {
            var176 = var8 * 1.15F;
        }

        float var178 = -var176;
        float var179 = Math.min(var176, var20);
        return Math.max(var178, var179);
    }

    public static float $vm$189a73c3cf2facb9(float var0, float var1, boolean var2) {
        boolean var14 = var2;
        float var16;
        if (var14) {
            var16 = AimMath.wrapDegrees(var0 - var1);
        } else {
            var16 = var0 - var1;
        }

        return var16;
    }
}
