package diadlo.module.impl.combat.nightix.rotation;

import java.lang.reflect.Array;
import java.util.Random;
import net.minecraft.util.math.MathHelper;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public final class FunTime2RotationSampler {
    private static final double[] YAW_QUANTILES;
    private static final double[] PITCH_QUANTILES;
    static final double 字怽 = 0.522;
    private static final double 字怾 = 0.813;
    private static final double 字怿 = 0.805;
    private static final double 字恀 = 0.05;
    private static final double 字恁 = 0.18;
    private static final double 字恂 = 0.13;
    private static final double 字恃 = 0.418;
    private static final double 字恄 = 0.34;
    private static final double 字恅 = 0.138;
    private static final double 字恆 = 0.041;
    private static final double 字恇 = 1.35;
    private static final double 字恈 = 0.6;
    private static final int 字恉 = 3;
    private static final double 字恊 = 0.3;
    private static final double referenceHalfWidthDegrees;
    private static final double 字恌 = 0.55;
    private final Random random;
    private boolean hasPreviousInput;
    private float lastInputYaw;
    private float lastInputPitch;
    private int postAttackTicks;
    private double yawResidual;
    private double pitchResidual;

    public FunTime2RotationSampler(Random random) {
        this.random = random;
    }

    public void reset() {
        resetBody(this);
    }

    public void onAttack() {
        onAttackBody(this);
    }

    FunTime2RotationSampler.Turn step(
            float yaw,
            float pitch,
            FunTime2RotationSampler.View view,
            boolean slowTracking,
            boolean constrainToView,
            float mouseStep) {
        return (FunTime2RotationSampler.Turn)
                stepBody(this, yaw, pitch, view, slowTracking, constrainToView, mouseStep);
    }

    public static double normalCdf(double value) {
        return normalCdfBody(value);
    }

    static {
        double[] yawQuantiles = new double[21];

        yawQuantiles[0] = 1.0;

        yawQuantiles[1] = 1.0;

        yawQuantiles[2] = 1.0;

        yawQuantiles[3] = 1.5;

        yawQuantiles[4] = 1.5;

        yawQuantiles[5] = 2.0;

        yawQuantiles[6] = 2.0;

        yawQuantiles[7] = 2.5;

        yawQuantiles[8] = 2.5;

        yawQuantiles[9] = 2.5;

        yawQuantiles[10] = 3.0;

        yawQuantiles[11] = 3.5;

        yawQuantiles[12] = 4.0;

        yawQuantiles[13] = 4.92;

        yawQuantiles[14] = 5.0;

        yawQuantiles[15] = 6.5;

        yawQuantiles[16] = 7.5;

        yawQuantiles[17] = 8.0;

        yawQuantiles[18] = 8.55;

        yawQuantiles[19] = 10.5;

        yawQuantiles[20] = 14.0;
        YAW_QUANTILES = yawQuantiles;

        double[] pitchQuantiles = new double[21];

        pitchQuantiles[0] = 1.0;

        pitchQuantiles[1] = 1.0;

        pitchQuantiles[2] = 1.0;

        pitchQuantiles[3] = 1.5;

        pitchQuantiles[4] = 1.5;

        pitchQuantiles[5] = 1.5;

        pitchQuantiles[6] = 2.0;

        pitchQuantiles[7] = 2.0;

        pitchQuantiles[8] = 2.5;

        pitchQuantiles[9] = 2.6;

        pitchQuantiles[10] = 3.0;

        pitchQuantiles[11] = 3.0;

        pitchQuantiles[12] = 3.5;

        pitchQuantiles[13] = 3.5;

        pitchQuantiles[14] = 4.5;

        pitchQuantiles[15] = 5.5;

        pitchQuantiles[16] = 6.5;

        pitchQuantiles[17] = 7.5;

        pitchQuantiles[18] = 8.2;

        pitchQuantiles[19] = 9.0;

        pitchQuantiles[20] = 13.0;
        PITCH_QUANTILES = pitchQuantiles;

        double referenceHalfWidthDegrees2 = Math.toDegrees(Math.atan2(0.3, 1.62));
        referenceHalfWidthDegrees = referenceHalfWidthDegrees2;
    }

    public static double normalCdfBody(double value) {
        double var13 = Math.abs(value);

        double var17 = Math.sqrt(2.0);
        double var19 = var13 / var17;

        double var27 = 0.3275911 * var19;
        double var29 = 1.0 + var27;
        double var31 = 1.0 / var29;

        double var59 =
                (((((((1.061405429 * var31) - 1.453152027) * var31) + 1.421413741) * var31)
                                        - 0.284496736)
                                * var31)
                        + 0.254829592;
        double var61 = var59 * var31;

        double var67 = Math.exp((-var19) * var19);
        double var69 = var61 * var67;
        double var71 = 1.0 - var69;

        int var75 =
                value != 0.0
                        ? (!Double.isNaN(value) && !Double.isNaN(0.0)
                                ? Double.compare(value, 0.0)
                                : -1)
                        : 0;
        double var82;
        if (var75 >= 0) {
            double var80 = 1.0 + var71;
            var82 = 0.5 * var80;
        } else {
            double var88 = 1.0 - var71;
            var82 = 0.5 * var88;
        }

        return var82;
    }

    public static void onAttackBody(Object instance) {
        ((FunTime2RotationSampler) instance).postAttackTicks = 3;
    }

    public static void resetBody(Object instance) {
        ((FunTime2RotationSampler) instance).hasPreviousInput = false;

        ((FunTime2RotationSampler) instance).postAttackTicks = 0;

        ((FunTime2RotationSampler) instance).yawResidual = 0.0;

        ((FunTime2RotationSampler) instance).pitchResidual = 0.0;
    }

    public static Object stepBody(
            Object instance,
            float yaw,
            float pitch,
            Object view,
            boolean slowTracking,
            boolean constrainToView,
            float mouseStep) {
        boolean var18 = slowTracking;
        boolean var19 = constrainToView;
        float aimYawResult = FunTime2RotationSampler.View.aimYawBody(view);

        double var26 = MathHelper.wrapDegrees(yaw - aimYawResult);
        float aimPitchResult = FunTime2RotationSampler.View.aimPitchBody(view);

        double var30 = pitch - aimPitchResult;
        boolean hasPreviousInput = ((FunTime2RotationSampler) instance).hasPreviousInput;
        double var37;
        if (hasPreviousInput) {
            float lastInputYaw = ((FunTime2RotationSampler) instance).lastInputYaw;
            float aimYawResult2 = FunTime2RotationSampler.View.aimYawBody(view);

            var37 = MathHelper.wrapDegrees(lastInputYaw - aimYawResult2);
        } else {
            var37 = var26;
        }

        boolean hasPreviousInput2 = ((FunTime2RotationSampler) instance).hasPreviousInput;
        double var43;
        if (hasPreviousInput2) {
            float lastInputPitch = ((FunTime2RotationSampler) instance).lastInputPitch;
            float aimPitchResult2 = FunTime2RotationSampler.View.aimPitchBody(view);

            var43 = lastInputPitch - aimPitchResult2;
        } else {
            var43 = var30;
        }

        ((FunTime2RotationSampler) instance).hasPreviousInput = true;
        ((FunTime2RotationSampler) instance).lastInputYaw = yaw;
        ((FunTime2RotationSampler) instance).lastInputPitch = pitch;
        int postAttackTicks = ((FunTime2RotationSampler) instance).postAttackTicks;
        double var47;
        if (postAttackTicks > 0 || var19) {
            var47 = 1.35;
        } else if (var18) {
            var47 = 0.6;
        } else {
            var47 = 1.0;
        }

        if (((FunTime2RotationSampler) instance).postAttackTicks > 0) {
            int postAttackTicks2 = ((FunTime2RotationSampler) instance).postAttackTicks - 1;
            ((FunTime2RotationSampler) instance).postAttackTicks = postAttackTicks2;
        }

        double halfWidthResult = FunTime2RotationSampler.View.halfWidthBody(view);
        double var59 = Math.max(0.5, halfWidthResult);

        float feetResult = FunTime2RotationSampler.View.feetBody(view);
        float topResult = FunTime2RotationSampler.View.topBody(view);

        double var70 = ((double) (feetResult - topResult)) * 0.5;
        double var72 = Math.max(0.5, var70);

        double var76 = 0.813 * var47;
        double referenceHalfWidthDegrees =
                diadlo.module.impl.combat.nightix.rotation.FunTime2RotationSampler.referenceHalfWidthDegrees;

        double clampResult = clampBody(var59 / referenceHalfWidthDegrees, 0.55, 1.0);
        double var88 = var76 * clampResult;

        double var91 = ((FunTime2RotationSampler) instance).random.nextGaussian();

        double var95 = Math.sqrt(0.3519749999999999);

        double var98 = ((FunTime2RotationSampler) instance).random.nextDouble();

        int var102 =
                var98 != 0.05
                        ? (!Double.isNaN(var98) && !Double.isNaN(0.05)
                                ? Double.compare(var98, 0.05)
                                : 1)
                        : 0;
        boolean var103;
        var103 = var102 < 0;

        double var110;
        label185:
        {
            if (!var103) {
                double var105 = ((FunTime2RotationSampler) instance).random.nextDouble();

                int var109 =
                        var105 != 0.18
                                ? (!Double.isNaN(var105) && !Double.isNaN(0.18)
                                        ? Double.compare(var105, 0.18)
                                        : 1)
                                : 0;
                if (var109 >= 0) {
                    double[] yawQuantiles = diadlo.module.impl.combat.nightix.rotation.FunTime2RotationSampler.YAW_QUANTILES;

                    double var115 = 0.805 * var91;

                    double var119 = ((FunTime2RotationSampler) instance).random.nextGaussian();
                    double var121 = var95 * var119;
                    double var123 = var115 + var121;
                    double sampleQuantileResult =
                            sampleQuantileBody(instance, yawQuantiles, var123);
                    var110 = var88 * sampleQuantileResult;
                    break label185;
                }
            }

            var110 = 0.0;
        }

        double var133;
        label173:
        {
            if (!var103) {
                double var128 = ((FunTime2RotationSampler) instance).random.nextDouble();

                int var132 =
                        var128 != 0.13
                                ? (!Double.isNaN(var128) && !Double.isNaN(0.13)
                                        ? Double.compare(var128, 0.13)
                                        : 1)
                                : 0;
                if (var132 >= 0) {
                    double[] pitchQuantiles =
                            diadlo.module.impl.combat.nightix.rotation.FunTime2RotationSampler.PITCH_QUANTILES;

                    double var138 = 0.805 * var91;

                    double var142 = ((FunTime2RotationSampler) instance).random.nextGaussian();
                    double var144 = var95 * var142;
                    double var146 = var138 + var144;
                    double sampleQuantileResult2 =
                            sampleQuantileBody(instance, pitchQuantiles, var146);
                    var133 = var88 * sampleQuantileResult2;
                    break label173;
                }
            }

            var133 = 0.0;
        }

        int var152 =
                var110 != 0.0
                        ? (!Double.isNaN(var110) && !Double.isNaN(0.0)
                                ? Double.compare(var110, 0.0)
                                : -1)
                        : 0;
        double var153;
        if (var152 == 0) {
            var153 = 0.0;
        } else {
            double var159 = Math.abs(var37);

            double var163 = (0.418 * var159) / var59;
            double correctiveDirectionResult = correctiveDirectionBody(instance, var37, var163);
            double var167 = var110 * correctiveDirectionResult;

            double var171 = 0.138 * var26;
            var153 = var167 - var171;
        }

        int var175 =
                var133 != 0.0
                        ? (!Double.isNaN(var133) && !Double.isNaN(0.0)
                                ? Double.compare(var133, 0.0)
                                : -1)
                        : 0;
        double var176;
        if (var175 == 0) {
            var176 = 0.0;
        } else {
            double var182 = Math.abs(var43);

            double var186 = (0.34 * var182) / var72;
            double correctiveDirectionResult2 = correctiveDirectionBody(instance, var43, var186);
            double var190 = var133 * correctiveDirectionResult2;

            double var194 = 0.041 * var30;
            var176 = var190 - var194;
        }

        float centerYawResult = FunTime2RotationSampler.View.centerYawBody(view);

        double var199 = MathHelper.wrapDegrees(yaw - centerYawResult);

        double var205 = -FunTime2RotationSampler.View.halfWidthBody(view);

        double halfWidthResult2 = FunTime2RotationSampler.View.halfWidthBody(view);
        double outsideRangeErrorResult = outsideRangeErrorBody(var199, var205, halfWidthResult2);
        double var212 = 0.3 * outsideRangeErrorResult;
        double var214 = var153 - var212;

        double var218 = pitch;

        double topResult2 = FunTime2RotationSampler.View.topBody(view);

        double feetResult2 = FunTime2RotationSampler.View.feetBody(view);
        double outsideRangeErrorResult2 = outsideRangeErrorBody(var218, topResult2, feetResult2);
        double var228 = 0.3 * outsideRangeErrorResult2;
        double var230 = var176 - var228;
        if (var19) {
            float feetResult3 = FunTime2RotationSampler.View.feetBody(view);
            float topResult3 = FunTime2RotationSampler.View.topBody(view);

            double var235 = feetResult3 - topResult3;
            double var237 = var199 + var214;

            double var241 = ((double) pitch) + var230;
            boolean occludedResult = FunTime2RotationSampler.View.occludedBody(view);
            double var268;
            double var288;
            if (occludedResult) {
                float aimYawResult3 = FunTime2RotationSampler.View.aimYawBody(view);
                float centerYawResult2 = FunTime2RotationSampler.View.centerYawBody(view);

                double var248 = MathHelper.wrapDegrees(aimYawResult3 - centerYawResult2);

                double var255 = ((double) FunTime2RotationSampler.View.halfWidthBody(view)) * 0.15;
                double var257 = var248 - var255;

                double var264 = ((double) FunTime2RotationSampler.View.halfWidthBody(view)) * 0.15;
                double var266 = var248 + var264;
                var268 = clampBody(var237, var257, var266);

                double aimPitchResult3 = FunTime2RotationSampler.View.aimPitchBody(view);

                double var275 = var235 * 0.1;
                double var277 = aimPitchResult3 - var275;

                double aimPitchResult4 = FunTime2RotationSampler.View.aimPitchBody(view);

                double var284 = var235 * 0.1;
                double var286 = aimPitchResult4 + var284;
                var288 = clampBody(var241, var277, var286);
            } else {
                double var296 =
                        ((double) (-FunTime2RotationSampler.View.halfWidthBody(view))) * 0.85;

                double var303 = ((double) FunTime2RotationSampler.View.halfWidthBody(view)) * 0.85;
                var268 = clampBody(var237, var296, var303);

                double topResult4 = FunTime2RotationSampler.View.topBody(view);

                double var310 = var235 * 0.1;
                double var312 = topResult4 + var310;

                double feetResult4 = FunTime2RotationSampler.View.feetBody(view);

                double var319 = var235 * 0.1;
                double var321 = feetResult4 - var319;
                var288 = clampBody(var241, var312, var321);
            }

            var214 = var268 - var199;
            double var323 = pitch;
            var230 = var288 - var323;
        }

        double var325 = -87.48002;

        double clampResult2 = clampBody(var214, var325, 87.48002);
        double var331 = -21.3000014;
        double var333 = -90.0;
        double var335 = pitch;
        double var337 = var333 - var335;
        double var339 = Math.max(var331, var337);

        double var345 = pitch;
        double var347 = 90.0 - var345;
        double var349 = Math.min(21.3000014, var347);
        double clampResult3 = clampBody(var230, var339, var349);

        int var355 =
                clampResult2 != 0.0
                        ? (!Double.isNaN(clampResult2) && !Double.isNaN(0.0)
                                ? Double.compare(clampResult2, 0.0)
                                : -1)
                        : 0;
        double var356;
        if (var355 == 0) {
            var356 = 0.0;
        } else {
            double yawResidual = ((FunTime2RotationSampler) instance).yawResidual;
            double var360 = clampResult2 + yawResidual;
            double var362 = mouseStep;
            var356 = quantizeBody(var360, var362);
        }

        int var366 =
                clampResult3 != 0.0
                        ? (!Double.isNaN(clampResult3) && !Double.isNaN(0.0)
                                ? Double.compare(clampResult3, 0.0)
                                : -1)
                        : 0;
        double var367;
        if (var366 == 0) {
            var367 = 0.0;
        } else {
            double pitchResidual = ((FunTime2RotationSampler) instance).pitchResidual;
            double var371 = clampResult3 + pitchResidual;
            double var373 = mouseStep;
            var367 = quantizeBody(var371, var373);
        }

        int var377 =
                clampResult2 != 0.0
                        ? (!Double.isNaN(clampResult2) && !Double.isNaN(0.0)
                                ? Double.compare(clampResult2, 0.0)
                                : -1)
                        : 0;
        if (var377 != 0) {
            double yawResidual2 = ((FunTime2RotationSampler) instance).yawResidual;

            double var383 = (clampResult2 + yawResidual2) - var356;

            double var386 = -mouseStep;
            double var388 = mouseStep;
            double yawResidual3 = clampBody(var383, var386, var388);
            ((FunTime2RotationSampler) instance).yawResidual = yawResidual3;
        }

        int var394 =
                clampResult3 != 0.0
                        ? (!Double.isNaN(clampResult3) && !Double.isNaN(0.0)
                                ? Double.compare(clampResult3, 0.0)
                                : -1)
                        : 0;
        if (var394 != 0) {
            double pitchResidual2 = ((FunTime2RotationSampler) instance).pitchResidual;

            double var400 = (clampResult3 + pitchResidual2) - var367;

            double var403 = -mouseStep;
            double var405 = mouseStep;
            double pitchResidual3 = clampBody(var400, var403, var405);
            ((FunTime2RotationSampler) instance).pitchResidual = pitchResidual3;
        }

        ClassInitialization.ensureInitialized(FunTime2RotationSampler.Turn.class);

        float var413 = (float) (((double) yaw) + var356);

        double var416 = ((double) pitch) + var367;
        double var418 = -90.0;

        float clampResult4 = (float) clampBody(var416, var418, 90.0);
        return new FunTime2RotationSampler.Turn(var413, clampResult4);
    }

    public static double clampBody(double value, double minimum, double maximum) {
        double var17 = minimum;
        int var21 =
                value != minimum
                        ? (!Double.isNaN(value) && !Double.isNaN(minimum)
                                ? Double.compare(value, minimum)
                                : 1)
                        : 0;
        if (var21 >= 0) {
            var17 = Math.min(value, maximum);
        }

        return var17;
    }

    public static double correctiveDirectionBody(Object instance, double error, double bias) {
        int var21 =
                error != 0.0
                        ? (!Double.isNaN(error) && !Double.isNaN(0.0)
                                ? Double.compare(error, 0.0)
                                : -1)
                        : 0;
        if (var21 == 0) {
            boolean var23 = ((FunTime2RotationSampler) instance).random.nextBoolean();
            double var24;
            if (var23) {
                var24 = 1.0;
            } else {
                var24 = -1.0;
            }

            return var24;
        } else {
            double var28 = -Math.signum(error);

            double var31 = ((FunTime2RotationSampler) instance).random.nextDouble();

            double clampResult = clampBody(0.5 + bias, 0.5, 0.97);
            int var43 =
                    var31 != clampResult
                            ? (!Double.isNaN(var31) && !Double.isNaN(clampResult)
                                    ? Double.compare(var31, clampResult)
                                    : 1)
                            : 0;
            if (var43 >= 0) {
                var28 = -var28;
            }

            return var28;
        }
    }

    public static double outsideRangeErrorBody(double value, double minimum, double maximum) {
        int var21 =
                value != minimum
                        ? (!Double.isNaN(value) && !Double.isNaN(minimum)
                                ? Double.compare(value, minimum)
                                : 1)
                        : 0;
        double var22;
        if (var21 < 0) {
            var22 = value - minimum;
        } else {
            int var24 =
                    value != maximum
                            ? (!Double.isNaN(value) && !Double.isNaN(maximum)
                                    ? Double.compare(value, maximum)
                                    : -1)
                            : 0;
            if (var24 > 0) {
                var22 = value - maximum;
            } else {
                var22 = 0.0;
            }
        }

        return var22;
    }

    public static double sampleQuantileBody(
            Object instance, Object quantiles, double normalSample) {
        try {
            double clampResult = clampBody(normalCdfBody(normalSample), 0.0, 1.0);

            double var28 = Array.getLength(quantiles) - 1;
            double var30 = clampResult * var28;

            int var34 = Array.getLength(quantiles) - 2;
            int var35 = (int) var30;
            int var36 = Math.min(var34, var35);
            double var37 = ((double[]) quantiles)[var36];

            int var40 = var36 + 1;
            double var41 = ((double[]) quantiles)[var40];
            double var43 = ((double[]) quantiles)[var36];
            double var45 = var41 - var43;
            double var47 = var36;
            double var49 = var30 - var47;
            double var51 = var45 * var49;
            double var53 = var37 + var51;

            double var66 = (((FunTime2RotationSampler) instance).random.nextDouble() - 0.5) * 0.5;
            double var68 = var53 + var66;
            return Math.max(0.0, var68);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static double quantizeBody(double delta, double mouseStep) {
        double var13 = delta;

        int var19 =
                mouseStep != 0.0
                        ? (!Double.isNaN(mouseStep) && !Double.isNaN(0.0)
                                ? Double.compare(mouseStep, 0.0)
                                : 1)
                        : 0;
        if (var19 > 0) {
            var13 = ((double) Math.round(delta / mouseStep)) * mouseStep;
        }

        return var13;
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
        private static String recordToString(FunTime2RotationSampler.Turn turn) {
            return RecordMethods.toString(
                    turn, FunTime2RotationSampler.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        // $VF: synthetic method
        private static int recordHashCode(FunTime2RotationSampler.Turn turn) {
            return RecordMethods.hashCode(
                    turn, FunTime2RotationSampler.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        // $VF: synthetic method
        private static boolean recordEquals(FunTime2RotationSampler.Turn turn, Object other) {
            return RecordMethods.equals(
                    turn, other, FunTime2RotationSampler.Turn.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        public static boolean equalsBody(Object instance, Object other) {
            return recordEquals((FunTime2RotationSampler.Turn) instance, other);
        }

        public static int hashCodeBody(Object instance) {
            return recordHashCode((FunTime2RotationSampler.Turn) instance);
        }

        public static float pitchBody(Object instance) {
            return ((FunTime2RotationSampler.Turn) instance).pitch;
        }

        public static Object toStringBody(Object instance) {
            return recordToString((FunTime2RotationSampler.Turn) instance);
        }

        public static float yawBody(Object instance) {
            return ((FunTime2RotationSampler.Turn) instance).yaw;
        }
    }

    public record View(
            float centerYaw,
            float halfWidth,
            float top,
            float feet,
            float aimYaw,
            float aimPitch,
            boolean occluded) {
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

        public float centerYaw() {
            return centerYawBody(this);
        }

        public float halfWidth() {
            return halfWidthBody(this);
        }

        public float top() {
            return topBody(this);
        }

        public float feet() {
            return feetBody(this);
        }

        public float aimYaw() {
            return aimYawBody(this);
        }

        public float aimPitch() {
            return aimPitchBody(this);
        }

        public boolean occluded() {
            return occludedBody(this);
        }

        // $VF: synthetic method
        private static String recordToString(FunTime2RotationSampler.View view) {
            return RecordMethods.toString(
                    view,
                    FunTime2RotationSampler.View.class,
                    "centerYaw;halfWidth;top;feet;aimYaw;aimPitch;occluded",
                    "1:centerYaw\n1:halfWidth\n1:top\n1:feet\n1:aimYaw\n1:aimPitch\n1:occluded");
        }

        // $VF: synthetic method
        private static int recordHashCode(FunTime2RotationSampler.View view) {
            return RecordMethods.hashCode(
                    view,
                    FunTime2RotationSampler.View.class,
                    "centerYaw;halfWidth;top;feet;aimYaw;aimPitch;occluded",
                    "1:centerYaw\n1:halfWidth\n1:top\n1:feet\n1:aimYaw\n1:aimPitch\n1:occluded");
        }

        // $VF: synthetic method
        private static boolean recordEquals(FunTime2RotationSampler.View view, Object other) {
            return RecordMethods.equals(
                    view,
                    other,
                    FunTime2RotationSampler.View.class,
                    "centerYaw;halfWidth;top;feet;aimYaw;aimPitch;occluded",
                    "1:centerYaw\n1:halfWidth\n1:top\n1:feet\n1:aimYaw\n1:aimPitch\n1:occluded");
        }

        public static float aimPitchBody(Object instance) {
            return ((FunTime2RotationSampler.View) instance).aimPitch;
        }

        public static float aimYawBody(Object instance) {
            return ((FunTime2RotationSampler.View) instance).aimYaw;
        }

        public static float centerYawBody(Object instance) {
            return ((FunTime2RotationSampler.View) instance).centerYaw;
        }

        public static boolean equalsBody(Object instance, Object other) {
            return recordEquals((FunTime2RotationSampler.View) instance, other);
        }

        public static float feetBody(Object instance) {
            return ((FunTime2RotationSampler.View) instance).feet;
        }

        public static float halfWidthBody(Object instance) {
            return ((FunTime2RotationSampler.View) instance).halfWidth;
        }

        public static int hashCodeBody(Object instance) {
            return recordHashCode((FunTime2RotationSampler.View) instance);
        }

        public static boolean occludedBody(Object instance) {
            return ((FunTime2RotationSampler.View) instance).occluded;
        }

        public static Object toStringBody(Object instance) {
            return recordToString((FunTime2RotationSampler.View) instance);
        }

        public static float topBody(Object instance) {
            return ((FunTime2RotationSampler.View) instance).top;
        }
    }
}
