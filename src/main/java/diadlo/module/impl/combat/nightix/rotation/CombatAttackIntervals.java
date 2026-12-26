package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.util.math.MathHelper;

import java.util.SplittableRandom;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class CombatAttackIntervals {
    private static final int BATCH_SIZE = 100;
    private static final double MIN_INTERVAL_MILLIS = 460.0;
    private static final double MAX_INTERVAL_MILLIS = 650.0;
    private static Object random;
    private static long seedNanos;
    private static double baseDelayMillis;
    private static double concentration;
    private static double fastSampleChance;
    private static double driftAmplitude;
    private static double driftDecay;
    private static double previousSampleGain;
    private static double drift;
    private static double previousSampleMillis;
    private static final long[] intervals;
    private static int index;

    private CombatAttackIntervals() {}

    static void reset() {
        resetBody();
    }

    public static long currentMillis() {
        return currentMillisBody();
    }

    public static void advance() {
        advanceBody();
    }

    public static String preview() {
        return (String) previewBody();
    }

    public static long seedNanos() {
        return seedNanosBody();
    }

    static {
        double previousSampleMillis = -1.0;
        diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.previousSampleMillis = previousSampleMillis;

        long[] intervals2 = new long[100];
        intervals = intervals2;
    }

    public static void advanceBody() {
        ensureInitializedBody();

        int index = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.index + 1;
        diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.index = index;

        if (index >= 100) {
            refillBody();
        }
    }

    public static void resetBody() {
        diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random = (Object) null;
    }

    public static long currentMillisBody() {
        ensureInitializedBody();
        long[] intervals = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.intervals;
        int index = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.index;
        return intervals[index];
    }

    public static Object previewBody() {
        ensureInitializedBody();
        ClassInitialization.ensureInitialized(StringBuilder.class);
        StringBuilder stringBuilder = new StringBuilder();
        int index = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.index;

        int var13 = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.index + 5;

        for (int var15 = Math.min(var13, (byte) 100); index < var15; index++) {
            long var17 = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.intervals[index];

            stringBuilder.append(var17).append((char) ((byte) 32));
        }

        return stringBuilder.toString().trim();
    }

    public static long seedNanosBody() {
        return diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.seedNanos;
    }

    public static void ensureInitializedBody() {
        if (diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random == null) {
            long seedNanos = System.nanoTime();
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.seedNanos = seedNanos;
            ClassInitialization.ensureInitialized(SplittableRandom.class);
            long seedNanos2 = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.seedNanos;
            SplittableRandom splittableRandom = new SplittableRandom(seedNanos2);
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random = splittableRandom;

            double var22 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random).nextDouble()
                            * 50.0;
            double baseDelayMillis = 505.0 + var22;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.baseDelayMillis = baseDelayMillis;

            double var33 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random).nextDouble()
                            * 6.0;
            double concentration = 3.0 + var33;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.concentration = concentration;

            double var44 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random).nextDouble()
                            * 0.07;
            double fastSampleChance = 0.03 + var44;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.fastSampleChance = fastSampleChance;

            double var55 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random).nextDouble()
                            * 12.0;
            double driftAmplitude = 8.0 + var55;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.driftAmplitude = driftAmplitude;

            double var66 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random).nextDouble()
                            * 0.06;
            double driftDecay = 0.06 + var66;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.driftDecay = driftDecay;

            double var77 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random).nextDouble()
                            * 0.2;
            double previousSampleGain = 0.15 + var77;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.previousSampleGain = previousSampleGain;

            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.drift = 0.0;
            double previousSampleMillis = -1.0;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.previousSampleMillis = previousSampleMillis;
            refillBody();
        }
    }

    public static void refillBody() {
        int var9 = 0;

        while (true) {
            if (var9 >= 100) {
                diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.index = 0;
                return;
            }

            double drift = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.drift;
            double driftDecay = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.driftDecay;
            double drift2 = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.drift;
            double var17 = driftDecay * drift2;
            double var19 = drift - var17;

            double var22 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random)
                            .nextGaussian();
            double driftAmplitude = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.driftAmplitude;

            double var30 = (var22 * driftAmplitude) * 0.5;
            double var32 = var19 + var30;

            double var36 = -diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.driftAmplitude;
            double driftAmplitude2 = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.driftAmplitude;
            double drift3 = MathHelper.clamp(var32, var36, driftAmplitude2);
            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.drift = drift3;
            double baseDelayMillis = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.baseDelayMillis;
            double drift4 = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.drift;
            double var46 = baseDelayMillis + drift4;

            double var49 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random)
                            .nextDouble();
            double fastSampleChance = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.fastSampleChance;
            int var53 =
                    var49 != fastSampleChance
                            ? (!Double.isNaN(var49) && !Double.isNaN(fastSampleChance)
                                    ? Double.compare(var49, fastSampleChance)
                                    : 1)
                            : 0;
            double previousSampleMillis;
            if (var53 < 0) {
                double var61 =
                        ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random)
                                        .nextDouble()
                                * 16.0;
                previousSampleMillis = 482.0 + var61;
            } else {
                double var77 = MathHelper.clamp((var46 - 460.0) / 190.0, 0.08, 0.92);

                double concentration = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.concentration;
                double var87 = var77 * concentration;
                double var89 = 1.0 + var87;

                double var95 = 1.0 - var77;
                double concentration2 = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.concentration;
                double var99 = var95 * concentration2;
                double var101 = 1.0 + var99;
                double sampleBetaResult = sampleBetaBody(var89, var101);
                double var105 = 190.0 * sampleBetaResult;
                previousSampleMillis = 460.0 + var105;
                double previousSampleMillis2 =
                        diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.previousSampleMillis;

                int var111 =
                        previousSampleMillis2 != 0.0
                                ? (!Double.isNaN(previousSampleMillis2) && !Double.isNaN(0.0)
                                        ? Double.compare(previousSampleMillis2, 0.0)
                                        : -1)
                                : 0;
                if (var111 >= 0) {
                    double previousSampleGain =
                            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.previousSampleGain;

                    double var116 =
                            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.previousSampleMillis - var46;
                    double var118 = previousSampleGain * var116;

                    previousSampleMillis = MathHelper.clamp(previousSampleMillis + var118, 460.0, 650.0);
                }
            }

            diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.previousSampleMillis = previousSampleMillis;
            long[] intervals = diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.intervals;
            long var127 = Math.round(previousSampleMillis);
            intervals[var9] = var127;
            var9++;
        }
    }

    public static double sampleBetaBody(double alpha, double beta) {
        double sampleGammaResult = sampleGammaBody(alpha);
        double sampleGammaResult2 = sampleGammaBody(beta);
        double var23 = sampleGammaResult + sampleGammaResult2;
        return sampleGammaResult / var23;
    }

    public static double sampleGammaBody(double shape) {
        int var15 =
                shape != 1.0
                        ? (!Double.isNaN(shape) && !Double.isNaN(1.0)
                                ? Double.compare(shape, 1.0)
                                : 1)
                        : 0;
        if (var15 < 0) {
            double sampleGammaResult = sampleGammaBody(shape + 1.0);

            double var23 =
                    ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random)
                            .nextDouble();

            double var27 = 1.0 / shape;
            double var29 = Math.pow(var23, var27);
            return sampleGammaResult * var29;
        } else {
            double var35 = shape - 0.3333333333333333;

            double var43 = Math.sqrt(9.0 * var35);
            double var45 = 1.0 / var43;

            while (true) {
                double var48 =
                        ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random)
                                .nextGaussian();

                double var52 = var45 * var48;
                double var54 = 1.0 + var52;

                int var58 =
                        var54 != 0.0
                                ? (!Double.isNaN(var54) && !Double.isNaN(0.0)
                                        ? Double.compare(var54, 0.0)
                                        : 1)
                                : 0;
                if (var58 > 0) {
                    double var63 = (var54 * var54) * var54;

                    double var66 =
                            ((SplittableRandom) diadlo.module.impl.combat.nightix.rotation.CombatAttackIntervals.random)
                                    .nextDouble();

                    double var78 = (((0.0331 * var48) * var48) * var48) * var48;
                    double var80 = 1.0 - var78;
                    int var82 =
                            var66 != var80
                                    ? (!Double.isNaN(var66) && !Double.isNaN(var80)
                                            ? Double.compare(var66, var80)
                                            : 1)
                                    : 0;
                    if (var82 < 0) {
                        return var35 * var63;
                    }

                    double var85 = Math.log(var66);

                    double var91 = (0.5 * var48) * var48;

                    double var95 = 1.0 - var63;
                    double var97 = Math.log(var63);
                    double var99 = var95 + var97;
                    double var101 = var35 * var99;
                    double var103 = var91 + var101;
                    int var105 =
                            var85 != var103
                                    ? (!Double.isNaN(var85) && !Double.isNaN(var103)
                                            ? Double.compare(var85, var103)
                                            : 1)
                                    : 0;
                    if (var105 < 0) {
                        return var35 * var63;
                    }
                }
            }
        }
    }
}
