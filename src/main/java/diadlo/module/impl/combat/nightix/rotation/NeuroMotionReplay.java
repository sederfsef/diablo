package diadlo.module.impl.combat.nightix.rotation;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import diadlo.module.impl.combat.nightix.rotation.AimMath.History;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class NeuroMotionReplay {
    private static final int[] FEATURE_INDICES;
    private static final float[] FEATURE_WEIGHTS;
    public static final int FEATURE_COUNT;
    static final int MAX_SAMPLES = 40000;
    static final float 字扤 = 1.8F;
    private static final int MAX_CANDIDATES = 16;
    private static final int RECENT_COUNT = 8;
    private static final int 字执 = 12;
    private static final float 字扨 = 32.0F;
    private final float[] featureMean;
    private final float[] featureScales;
    private final float[] standardizedFeatures;
    private final float[] yawDeltas;
    private final float[] pitchDeltas;
    private final int[] successorIndexes;
    private final int sampleCount;
    private float fallbackCost;

    private NeuroMotionReplay(int var1) {
        int featureCount = FEATURE_COUNT;

        this.featureMean = (new float[featureCount]);
        int featureCount2 = FEATURE_COUNT;

        this.featureScales = (new float[featureCount2]);

        this.fallbackCost = Float.POSITIVE_INFINITY;
        this.sampleCount = var1;
        int featureCount3 = FEATURE_COUNT;
        int var18 = var1 * featureCount3;

        this.standardizedFeatures = (new float[var18]);

        this.yawDeltas = (new float[var1]);

        this.pitchDeltas = (new float[var1]);

        this.successorIndexes = (new int[var1]);
    }

    public int size() {
        return sizeBody(this);
    }

    public float fallbackCost() {
        return fallbackCostBody(this);
    }

    static NeuroMotionReplay build(List sequences, long seed) {
        return (NeuroMotionReplay) buildBody(sequences, seed);
    }

    public boolean sample(
            float[] features,
            NeuroMotionReplay.Cursor cursor,
            boolean allowStationary,
            float[] output) {
        return sampleBody(this, features, cursor, allowStationary, output);
    }

    public boolean sampleConstrained(
            float[] features,
            NeuroMotionReplay.Cursor cursor,
            float yawError,
            float pitchError,
            float yawHalfSize,
            float pitchHalfSize,
            boolean allowStationary,
            boolean urgent,
            float[] output) {
        return sampleConstrainedBody(
                this,
                features,
                cursor,
                yawError,
                pitchError,
                yawHalfSize,
                pitchHalfSize,
                allowStationary,
                urgent,
                output);
    }

    public void write(DataOutputStream output) throws IOException {
        try {
            $vm$8dced2261dea9a98(this, output);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    static NeuroMotionReplay read(DataInputStream input) throws IOException {
        try {
            return (NeuroMotionReplay) $vm$5ee462d801bc8846(input);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    static {
        try {
            int[] featureIndices = new int[15];

            featureIndices[0] = 2;

            featureIndices[1] = 3;

            featureIndices[2] = 0;

            featureIndices[3] = 1;

            featureIndices[4] = 4;

            featureIndices[5] = 5;

            featureIndices[6] = 6;

            featureIndices[7] = 7;

            featureIndices[8] = 8;

            featureIndices[9] = 9;

            featureIndices[10] = 10;

            featureIndices[11] = 11;

            featureIndices[12] = 25;

            featureIndices[13] = 26;

            featureIndices[14] = 22;
            FEATURE_INDICES = featureIndices;

            float[] featureWeights = new float[15];

            featureWeights[0] = 2.4F;

            featureWeights[1] = 1.9F;

            featureWeights[2] = 1.4F;

            featureWeights[3] = 1.1F;

            featureWeights[4] = 1.0F;

            featureWeights[5] = 0.6F;

            featureWeights[6] = 0.9F;

            featureWeights[7] = 0.6F;

            featureWeights[8] = 0.45F;

            featureWeights[9] = 0.3F;

            featureWeights[10] = 0.25F;

            featureWeights[11] = 0.2F;

            featureWeights[12] = 0.5F;

            featureWeights[13] = 0.5F;

            featureWeights[14] = 0.4F;
            FEATURE_WEIGHTS = featureWeights;

            int length = Array.getLength(FEATURE_INDICES);
            FEATURE_COUNT = length;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object buildBody(Object sequences, long seed) {
        int var16 = AimMath.$vm$d5dc788d11ba156c(sequences, true);

        boolean var18;
        var18 = var16 >= 100;

        if (!var18) {
            var16 = AimMath.$vm$d5dc788d11ba156c(sequences, false);
        }

        int var22 = var16 - '鱀';
        int var23 = Math.max((byte) 0, var22);
        ClassInitialization.ensureInitialized(NeuroMotionReplay.class);
        int var24 = var16 - var23;
        NeuroMotionReplay neuroMotionReplay = new NeuroMotionReplay(var24);

        float[] var27 = new float[29];
        int sampleCount = neuroMotionReplay.sampleCount;
        int featureCount = FEATURE_COUNT;
        int var30 = sampleCount * featureCount;
        float[] var31 = new float[var30];
        int sampleCount2 = neuroMotionReplay.sampleCount;
        int[] var33 = new int[sampleCount2];
        int var34 = 0;
        int var35 = 0;
        int var36 = 0;
        Iterator var37 = ((List) sequences).iterator();

        while (true) {
            if (!var37.hasNext()) {
                int var103 = 0;

                while (true) {
                    int featureCount2 = FEATURE_COUNT;
                    if (var103 >= featureCount2) {
                        int var160 = 0;

                        while (true) {
                            int sampleCount3 = neuroMotionReplay.sampleCount;
                            if (var160 >= sampleCount3) {
                                ClassInitialization.ensureInitialized(Random.class);
                                Random random = new Random(seed);
                                float fallbackCost =
                                        $vm$d5142d7c7f2fab7c(neuroMotionReplay, var33, random);
                                neuroMotionReplay.fallbackCost = fallbackCost;
                                return neuroMotionReplay;
                            }

                            int var162 = 0;

                            while (true) {
                                int featureCount3 = FEATURE_COUNT;
                                if (var162 >= featureCount3) {
                                    var160 += 1;
                                    break;
                                }

                                float[] standardizedFeatures =
                                        neuroMotionReplay.standardizedFeatures;
                                int featureCount4 = FEATURE_COUNT;

                                int var167 = (var160 * featureCount4) + var162;
                                int featureCount5 = FEATURE_COUNT;

                                int var170 = (var160 * featureCount5) + var162;
                                float var171 = var31[var170];

                                float var173 = neuroMotionReplay.featureMean[var162];
                                float var174 = var171 - var173;

                                float var176 = neuroMotionReplay.featureScales[var162];
                                float var177 = var174 * var176;
                                standardizedFeatures[var167] = var177;
                                var162 += 1;
                            }
                        }
                    }

                    double var105 = 0.0;
                    double var107 = 0.0;
                    int var109 = 0;

                    while (true) {
                        int sampleCount4 = neuroMotionReplay.sampleCount;
                        if (var109 >= sampleCount4) {
                            int sampleCount5 = neuroMotionReplay.sampleCount;
                            double var122;
                            if (sampleCount5 == 0) {
                                var122 = 0.0;
                            } else {
                                double sampleCount6 = neuroMotionReplay.sampleCount;
                                var122 = var105 / sampleCount6;
                            }

                            int sampleCount7 = neuroMotionReplay.sampleCount;
                            double var128;
                            if (sampleCount7 == 0) {
                                var128 = 1.0;
                            } else {
                                double sampleCount8 = neuroMotionReplay.sampleCount;
                                double var135 = var107 / sampleCount8;
                                double var139 = var122 * var122;
                                double var141 = var135 - var139;
                                var128 = Math.max(0.0, var141);
                            }

                            float[] featureMean = neuroMotionReplay.featureMean;
                            float var144 = (float) var122;
                            featureMean[var103] = var144;
                            float[] featureScales = neuroMotionReplay.featureScales;

                            double var149 = FEATURE_WEIGHTS[var103];

                            double var155 = Math.sqrt(Math.max(var128, 1.0E-6));

                            float var159 = (float) (var149 / var155);
                            featureScales[var103] = var159;
                            var103++;
                            break;
                        }

                        int featureCount6 = FEATURE_COUNT;

                        int var113 = (var109 * featureCount6) + var103;

                        double var115 = var31[var113];
                        var105 += var115;
                        double var119 = var115 * var115;
                        var107 += var119;
                        var109++;
                    }
                }
            }

            Object var39 = var37.next();
            List var40 = (List) var39;
            int var41 = 0;

            while (true) {
                if (var41 >= 2) {
                    var36++;
                    break;
                }

                ClassInitialization.ensureInitialized(History.class);
                History history = new History();
                Object var46;
                if (var41 == 0) {
                    Object var45 = var40.get((byte) 0);
                    var46 = (NeuroRotationSample) var45;
                } else {
                    Object var48 = var40.get((byte) 0);

                    var46 = NeuroRotationSample.mirroredBody((NeuroRotationSample) var48);
                }

                float targetYawResult = NeuroRotationSample.targetYawBody(var46);
                float targetPitchResult = NeuroRotationSample.targetPitchBody(var46);
                History.seedBody(history, targetYawResult, targetPitchResult);
                int var52 = -1;
                int var53 = 1;

                while (true) {
                    int var54 = var40.size();
                    if (var53 >= var54) {
                        var41++;
                        break;
                    }

                    Object var56;
                    if (var41 == 0) {
                        Object var55 = var40.get(var53);
                        var56 = (NeuroRotationSample) var55;
                    } else {
                        Object var57 = var40.get(var53);

                        var56 = NeuroRotationSample.mirroredBody((NeuroRotationSample) var57);
                    }

                    float var71;
                    float var74;
                    boolean var85;
                    label106:
                    {
                        float yawResult = NeuroRotationSample.yawBody(var46);
                        float pitchResult = NeuroRotationSample.pitchBody(var46);
                        float targetYawResult2 = NeuroRotationSample.targetYawBody(var56);
                        float targetPitchResult2 = NeuroRotationSample.targetPitchBody(var56);
                        float sizeYawResult = NeuroRotationSample.sizeYawBody(var56);
                        float sizePitchResult = NeuroRotationSample.sizePitchBody(var56);
                        float distanceResult = NeuroRotationSample.distanceBody(var56);
                        float cooldownResult = NeuroRotationSample.cooldownBody(var46);
                        boolean groundResult = NeuroRotationSample.groundBody(var46);
                        History.featuresBody(
                                history,
                                yawResult,
                                pitchResult,
                                targetYawResult2,
                                targetPitchResult2,
                                sizeYawResult,
                                sizePitchResult,
                                distanceResult,
                                cooldownResult,
                                groundResult,
                                var27);
                        float yawResult2 = NeuroRotationSample.yawBody(var56);
                        float yawResult3 = NeuroRotationSample.yawBody(var46);

                        var71 = AimMath.wrapDegrees(yawResult2 - yawResult3);
                        float pitchResult2 = NeuroRotationSample.pitchBody(var56);
                        float pitchResult3 = NeuroRotationSample.pitchBody(var46);
                        var74 = pitchResult2 - pitchResult3;
                        float targetYawResult3 = NeuroRotationSample.targetYawBody(var56);
                        float yawResult4 = NeuroRotationSample.yawBody(var46);

                        float var78 = AimMath.wrapDegrees(targetYawResult3 - yawResult4);
                        float targetPitchResult3 = NeuroRotationSample.targetPitchBody(var56);
                        float pitchResult4 = NeuroRotationSample.pitchBody(var46);
                        float var81 = targetPitchResult3 - pitchResult4;
                        if (var18) {
                            float sizeYawResult2 = NeuroRotationSample.sizeYawBody(var56);
                            float sizePitchResult2 = NeuroRotationSample.sizePitchBody(var56);

                            if (!AimMath.方壿(
                                    var78, var81, var71, var74, sizeYawResult2, sizePitchResult2)) {
                                var85 = false;
                                break label106;
                            }
                        }

                        var85 = true;
                    }

                    if (!var85) {
                        var52 = -1;
                    } else {
                        if ((var35++) < var23) {
                            var52 = -1;
                        } else {
                            int var87 = 0;

                            while (true) {
                                int featureCount7 = FEATURE_COUNT;
                                if (var87 >= featureCount7) {
                                    float[] yawDeltas = neuroMotionReplay.yawDeltas;
                                    yawDeltas[var34] = var71;
                                    float[] pitchDeltas = neuroMotionReplay.pitchDeltas;
                                    pitchDeltas[var34] = var74;
                                    int[] successorIndexes = neuroMotionReplay.successorIndexes;

                                    successorIndexes[var34] = -1;
                                    if (var52 >= 0) {
                                        int[] successorIndexes2 =
                                                neuroMotionReplay.successorIndexes;
                                        successorIndexes2[var52] = var34;
                                    }

                                    var33[var34] = var36;
                                    var52 = var34++;
                                    break;
                                }

                                int featureCount8 = FEATURE_COUNT;

                                int var91 = (var34 * featureCount8) + var87;

                                int var93 = FEATURE_INDICES[var87];
                                float var94 = var27[var93];
                                var31[var91] = var94;
                                var87++;
                            }
                        }
                    }

                    float targetYawResult4 = NeuroRotationSample.targetYawBody(var56);
                    float targetPitchResult4 = NeuroRotationSample.targetPitchBody(var56);
                    History.$vm$3779a36cbcd6473d(
                            history, var71, var74, targetYawResult4, targetPitchResult4);

                    if (NeuroRotationSample.attackBody(var56)) {
                        History.$vm$11908d717909e736(history);
                    }

                    var46 = var56;
                    var53++;
                }
            }
        }
    }

    public static float fallbackCostBody(Object instance) {
        return ((NeuroMotionReplay) instance).fallbackCost;
    }

    public static Object $vm$5ee462d801bc8846(Object var0) throws java.io.IOException {
        try {
            try {
                Object var10 = var0;
                int var11 = ((DataInputStream) var0).readInt();
                int var12 = ((DataInputStream) var0).readInt();
                if (var11 >= 0) {
                    if (var11 <= '鱀') {
                        int featureCount = FEATURE_COUNT;
                        if (var12 == featureCount) {
                            ClassInitialization.ensureInitialized(NeuroMotionReplay.class);
                            NeuroMotionReplay neuroMotionReplay = new NeuroMotionReplay(var11);
                            float fallbackCost = ((DataInputStream) var0).readFloat();
                            neuroMotionReplay.fallbackCost = fallbackCost;

                            if (!Float.isNaN(neuroMotionReplay.fallbackCost)) {
                                float fallbackCost2 = neuroMotionReplay.fallbackCost;

                                int var23 =
                                        fallbackCost2 != 0.0F
                                                ? (!Float.isNaN(fallbackCost2) && !Float.isNaN(0.0F)
                                                        ? Float.compare(fallbackCost2, 0.0F)
                                                        : 1)
                                                : 0;
                                if (var23 >= 0) {
                                    float[] featureMean = neuroMotionReplay.featureMean;
                                    $vm$b12e77fe1d0e900b(var0, featureMean);
                                    float[] featureScales = neuroMotionReplay.featureScales;
                                    $vm$b12e77fe1d0e900b(var0, featureScales);
                                    float[] standardizedFeatures =
                                            neuroMotionReplay.standardizedFeatures;
                                    $vm$b12e77fe1d0e900b(var0, standardizedFeatures);
                                    int var29 = 0;

                                    while (true) {
                                        if (var29 >= var11) {
                                            return neuroMotionReplay;
                                        }

                                        float[] yawDeltas = neuroMotionReplay.yawDeltas;
                                        float var31 = ((DataInputStream) var10).readFloat();
                                        yawDeltas[var29] = var31;
                                        float[] pitchDeltas = neuroMotionReplay.pitchDeltas;
                                        float var33 = ((DataInputStream) var10).readFloat();
                                        pitchDeltas[var29] = var33;
                                        int[] successorIndexes = neuroMotionReplay.successorIndexes;
                                        int var35 = ((DataInputStream) var10).readInt();
                                        successorIndexes[var29] = var35;

                                        if (!Float.isFinite(neuroMotionReplay.yawDeltas[var29])) {
                                            break;
                                        }

                                        if (!Float.isFinite(neuroMotionReplay.pitchDeltas[var29])) {
                                            break;
                                        }

                                        float var44 = Math.abs(neuroMotionReplay.yawDeltas[var29]);

                                        int var46 =
                                                var44 != 180.0F
                                                        ? (!Float.isNaN(var44)
                                                                        && !Float.isNaN(180.0F)
                                                                ? Float.compare(var44, 180.0F)
                                                                : -1)
                                                        : 0;
                                        if (var46 > 0) {
                                            break;
                                        }

                                        float var49 =
                                                Math.abs(neuroMotionReplay.pitchDeltas[var29]);

                                        int var51 =
                                                var49 != 180.0F
                                                        ? (!Float.isNaN(var49)
                                                                        && !Float.isNaN(180.0F)
                                                                ? Float.compare(var49, 180.0F)
                                                                : -1)
                                                        : 0;
                                        if (var51 > 0) {
                                            break;
                                        }

                                        if (neuroMotionReplay.successorIndexes[var29] < -1) {
                                            break;
                                        }

                                        if (neuroMotionReplay.successorIndexes[var29] >= var11) {
                                            break;
                                        }

                                        var29++;
                                    }

                                    ClassInitialization.ensureInitialized(IOException.class);

                                    String var58 =
                                            Concatenation.join("испорченное движение #", var29);

                                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                            (Throwable) new IOException(var58));
                                }
                            }

                            ClassInitialization.ensureInitialized(IOException.class);

                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                    (Throwable) new IOException("испорченный порог"));
                        }
                    }
                }

                ClassInitialization.ensureInitialized(IOException.class);

                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                        (Throwable) new IOException("испорченная запись движений в модели"));
            } catch (Throwable failure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static int sizeBody(Object instance) {
        return ((NeuroMotionReplay) instance).sampleCount;
    }

    public static void $vm$8dced2261dea9a98(Object var0, Object var1) throws java.io.IOException {
        try {
            Object var11 = var0;
            Object var12 = var1;
            int sampleCount = ((NeuroMotionReplay) var0).sampleCount;
            ((DataOutputStream) var1).writeInt(sampleCount);
            int featureCount = FEATURE_COUNT;
            ((DataOutputStream) var1).writeInt(featureCount);
            float fallbackCost = ((NeuroMotionReplay) var0).fallbackCost;
            ((DataOutputStream) var1).writeFloat(fallbackCost);
            float[] featureMean = ((NeuroMotionReplay) var0).featureMean;
            int length = Array.getLength(featureMean);

            for (int var18 = 0; var18 < length; var18++) {
                float var19 = featureMean[var18];
                ((DataOutputStream) var12).writeFloat(var19);
            }

            float[] featureScales = ((NeuroMotionReplay) var0).featureScales;
            int length2 = Array.getLength(featureScales);

            for (int var22 = 0; var22 < length2; var22++) {
                float var23 = featureScales[var22];
                ((DataOutputStream) var12).writeFloat(var23);
            }

            float[] standardizedFeatures = ((NeuroMotionReplay) var0).standardizedFeatures;
            int length3 = Array.getLength(standardizedFeatures);

            for (int var26 = 0; var26 < length3; var26++) {
                float var27 = standardizedFeatures[var26];
                ((DataOutputStream) var12).writeFloat(var27);
            }

            int var28 = 0;

            while (true) {
                int sampleCount2 = ((NeuroMotionReplay) var11).sampleCount;
                if (var28 >= sampleCount2) {
                    return;
                }

                float var31 = ((NeuroMotionReplay) var11).yawDeltas[var28];
                ((DataOutputStream) var12).writeFloat(var31);

                float var33 = ((NeuroMotionReplay) var11).pitchDeltas[var28];
                ((DataOutputStream) var12).writeFloat(var33);

                int var35 = ((NeuroMotionReplay) var11).successorIndexes[var28];
                ((DataOutputStream) var12).writeInt(var35);
                var28++;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static boolean sampleConstrainedBody(
            Object instance,
            Object features,
            Object cursor,
            float yawError,
            float pitchError,
            float yawHalfSize,
            float pitchHalfSize,
            boolean allowStationary,
            boolean urgent,
            Object output) {
        Object var25 = instance;
        Object var26 = features;
        Object var27 = cursor;
        float var19 = yawError;
        float var20 = pitchError;
        float var21 = yawHalfSize;
        float var22 = pitchHalfSize;
        boolean var23 = allowStationary;
        boolean var24 = urgent;

        if (((NeuroMotionReplay) instance).sampleCount == 0) {
            return false;
        } else {
            float[] var31 =
                    NeuroMotionReplay.Cursor.$vm$access$20((NeuroMotionReplay.Cursor) cursor);
            int var32 = 0;

            while (true) {
                int featureCount = FEATURE_COUNT;
                if (var32 >= featureCount) {
                    float var48 = Math.min(((NeuroMotionReplay) var25).fallbackCost, 32.0F);
                    int[] var49 =
                            NeuroMotionReplay.Cursor.$vm$access$21(
                                    (NeuroMotionReplay.Cursor) cursor);
                    float[] var50 =
                            NeuroMotionReplay.Cursor.$vm$access$22(
                                    (NeuroMotionReplay.Cursor) cursor);
                    int var51 = 0;
                    float var52 = var48;
                    int var53 = 0;
                    int var54 = 0;

                    while (true) {
                        int sampleCount = ((NeuroMotionReplay) var25).sampleCount;
                        if (var54 >= sampleCount) {
                            int var76 = -1;
                            float positiveInfinity = Float.POSITIVE_INFINITY;

                            for (int var78 = 0; var78 < var51; var78++) {
                                int var79 = var49[var78];
                                float var80 = var50[var78];

                                float var82 = ((NeuroMotionReplay) var25).yawDeltas[var79];

                                float var84 = ((NeuroMotionReplay) var25).pitchDeltas[var79];
                                float var85 =
                                        AimMath.$vm$61a42f8bdb8559cc(
                                                var80, var82, var84, var19, var20, var21, var22,
                                                var24);
                                int var86 =
                                        var85 != positiveInfinity
                                                ? (!Float.isNaN(var85)
                                                                && !Float.isNaN(positiveInfinity)
                                                        ? Float.compare(var85, positiveInfinity)
                                                        : 1)
                                                : 0;
                                if (var86 < 0) {
                                    positiveInfinity = var85;
                                    var76 = var79;
                                }
                            }

                            int var87;
                            int var93;
                            label136:
                            {
                                var87 = var76;

                                if (NeuroMotionReplay.Cursor.$vm$access$23(
                                                (NeuroMotionReplay.Cursor) var27)
                                        >= 0) {
                                    if (NeuroMotionReplay.Cursor.$vm$access$24(
                                                    (NeuroMotionReplay.Cursor) var27)
                                            < 12) {
                                        int[] successorIndexes =
                                                ((NeuroMotionReplay) var25).successorIndexes;
                                        int var92 =
                                                NeuroMotionReplay.Cursor.$vm$access$23(
                                                        (NeuroMotionReplay.Cursor) var27);
                                        var93 = successorIndexes[var92];
                                        break label136;
                                    }
                                }

                                var93 = -1;
                            }

                            if (var93 >= 0 && var93 != var76) {
                                boolean recentIndex =
                                        NeuroMotionReplay.Cursor.isRecentIndexBody(var27, var93);
                                label129:
                                if (!recentIndex) {
                                    if (!var23) {
                                        float var96 = ((NeuroMotionReplay) var25).yawDeltas[var93];

                                        float var98 =
                                                ((NeuroMotionReplay) var25).pitchDeltas[var93];

                                        if (AimMath.方夀(var96, var98)) {
                                            break label129;
                                        }
                                    }

                                    float var100 = $vm$2933abf804e81ad3(var25, var31, var93, var48);
                                    int var101 =
                                            var100 != var48
                                                    ? (!Float.isNaN(var100) && !Float.isNaN(var48)
                                                            ? Float.compare(var100, var48)
                                                            : 1)
                                                    : 0;
                                    if (var101 < 0) {
                                        float var103 = ((NeuroMotionReplay) var25).yawDeltas[var93];

                                        float var105 =
                                                ((NeuroMotionReplay) var25).pitchDeltas[var93];
                                        float var106 =
                                                AimMath.$vm$61a42f8bdb8559cc(
                                                        var100, var103, var105, var19, var20, var21,
                                                        var22, var24);
                                        boolean finite = Float.isFinite(var106);
                                        label116:
                                        if (finite) {
                                            if (var76 >= 0) {
                                                float var109 = positiveInfinity + 1.8F;
                                                int var110 =
                                                        var106 != var109
                                                                ? (!Float.isNaN(var106)
                                                                                && !Float.isNaN(
                                                                                        var109)
                                                                        ? Float.compare(
                                                                                var106, var109)
                                                                        : 1)
                                                                : 0;
                                                if (var110 > 0) {
                                                    break label116;
                                                }
                                            }

                                            var87 = var93;
                                        }
                                    }
                                }
                            }

                            if (var87 < 0) {
                                NeuroMotionReplay.Cursor.resetBody(var27);
                                return false;
                            }

                            int var115;
                            if (var87 == var93) {
                                var115 =
                                        NeuroMotionReplay.Cursor.$vm$access$24(
                                                        (NeuroMotionReplay.Cursor) var27)
                                                + 1;
                            } else {
                                var115 = 1;
                            }

                            NeuroMotionReplay.Cursor.$vm$access$25(
                                    (NeuroMotionReplay.Cursor) var27, var115);
                            NeuroMotionReplay.Cursor.$vm$access$26(
                                    (NeuroMotionReplay.Cursor) var27, var87);
                            NeuroMotionReplay.Cursor.rememberIndexBody(var27, var87);

                            float var118 = ((NeuroMotionReplay) var25).yawDeltas[var87];
                            ((float[]) output)[0] = var118;

                            float var121 = ((NeuroMotionReplay) var25).pitchDeltas[var87];
                            ((float[]) output)[1] = var121;
                            return true;
                        }

                        label205:
                        {
                            if (!var23) {
                                float var57 = ((NeuroMotionReplay) var25).yawDeltas[var54];

                                float var59 = ((NeuroMotionReplay) var25).pitchDeltas[var54];

                                if (AimMath.方夀(var57, var59)) {
                                    break label205;
                                }
                            }

                            if (!NeuroMotionReplay.Cursor.isRecentIndexBody(var27, var54)) {
                                float var62 = $vm$2933abf804e81ad3(var25, var31, var54, var52);
                                int var63 =
                                        var62 != var52
                                                ? (!Float.isNaN(var62) && !Float.isNaN(var52)
                                                        ? Float.compare(var62, var52)
                                                        : -1)
                                                : 0;
                                if (var63 < 0) {
                                    if (var51 < 16) {
                                        var49[var51] = var54;
                                        var50[var51] = var62;
                                        var51++;

                                        if (var51 == 16) {
                                            var52 = var50[0];
                                            var53 = 0;
                                            int var67 = 1;

                                            while (true) {
                                                if (var67 >= 16) {
                                                    break;
                                                }

                                                float var69 = var50[var67];
                                                int var70 =
                                                        var69 != var52
                                                                ? (!Float.isNaN(var69)
                                                                                && !Float.isNaN(
                                                                                        var52)
                                                                        ? Float.compare(
                                                                                var69, var52)
                                                                        : -1)
                                                                : 0;
                                                if (var70 > 0) {
                                                    var52 = var50[var67];
                                                    var53 = var67;
                                                }

                                                var67++;
                                            }
                                        }
                                    } else {
                                        var49[var53] = var54;
                                        var50[var53] = var62;

                                        var52 = var50[0];
                                        var53 = 0;
                                        int var72 = 1;

                                        while (true) {
                                            if (var72 >= 16) {
                                                break;
                                            }

                                            float var74 = var50[var72];
                                            int var75 =
                                                    var74 != var52
                                                            ? (!Float.isNaN(var74)
                                                                            && !Float.isNaN(var52)
                                                                    ? Float.compare(var74, var52)
                                                                    : -1)
                                                            : 0;
                                            if (var75 > 0) {
                                                var52 = var50[var72];
                                                var53 = var72;
                                            }

                                            var72++;
                                        }
                                    }
                                }
                            }
                        }

                        var54++;
                    }
                }

                int var36 = FEATURE_INDICES[var32];
                float var37 = ((float[]) var26)[var36];

                float var40 = ((NeuroMotionReplay) var25).featureMean[var32];
                float var41 = var37 - var40;

                float var44 = ((NeuroMotionReplay) var25).featureScales[var32];
                float var45 = var41 * var44;
                var31[var32] = var45;
                var32++;
            }
        }
    }

    public static boolean sampleBody(
            Object instance,
            Object features,
            Object cursor,
            boolean allowStationary,
            Object output) {
        return sampleConstrainedBody(
                instance,
                features,
                cursor,
                0.0F,
                0.0F,
                180.0F,
                180.0F,
                allowStationary,
                false,
                output);
    }

    public static float $vm$2933abf804e81ad3(Object var0, Object var1, int var2, float var3) {
        Object var15 = var0;
        Object var16 = var1;
        float var14 = var3;
        float var17 = 0.0F;
        int featureCount = FEATURE_COUNT;
        int var19 = var2 * featureCount;
        int var20 = 0;

        while (true) {
            int featureCount2 = FEATURE_COUNT;
            if (var20 >= featureCount2) {
                return var17;
            }

            float var22 = ((float[]) var16)[var20];
            float[] standardizedFeatures = ((NeuroMotionReplay) var15).standardizedFeatures;
            int var24 = var19 + var20;
            float var25 = standardizedFeatures[var24];
            float var26 = var22 - var25;
            float var28 = var26 * var26;
            var17 += var28;
            int var29 =
                    var17 != var14
                            ? (!Float.isNaN(var17) && !Float.isNaN(var14)
                                    ? Float.compare(var17, var14)
                                    : -1)
                            : 0;
            if (var29 >= 0) {
                return var17;
            }

            var20++;
        }
    }

    public static void $vm$b12e77fe1d0e900b(Object var0, Object var1) {
        try {
            try {
                Object var11 = var0;
                Object var12 = var1;
                int var13 = 0;

                while (true) {
                    int length = Array.getLength(var12);
                    if (var13 >= length) {
                        return;
                    }

                    float var15 = ((DataInputStream) var11).readFloat();

                    if (!Float.isFinite(var15)) {
                        ClassInitialization.ensureInitialized(IOException.class);

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                (Throwable) new IOException("в записи движений nan/inf"));
                    }

                    ((float[]) var12)[var13] = var15;
                    var13++;
                }
            } catch (Throwable failure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static float $vm$d5142d7c7f2fab7c(Object var0, Object var1, Object var2) {
        Object var12 = var0;
        Object var13 = var1;
        Object var14 = var2;

        if (((NeuroMotionReplay) var0).sampleCount < 100) {
            return Float.POSITIVE_INFINITY;
        } else {
            int sampleCount = ((NeuroMotionReplay) var0).sampleCount;
            int var20 = Math.min((short) 1500, sampleCount);
            float[] var21 = new float[var20];
            int featureCount = FEATURE_COUNT;
            float[] var23 = new float[featureCount];

            for (int var24 = 0; var24 < var20; var24++) {
                int sampleCount2 = ((NeuroMotionReplay) var12).sampleCount;
                int var26 = ((Random) var14).nextInt(sampleCount2);
                float[] standardizedFeatures = ((NeuroMotionReplay) var12).standardizedFeatures;
                int featureCount2 = FEATURE_COUNT;
                int var29 = var26 * featureCount2;

                int featureCount3 = FEATURE_COUNT;
                System.arraycopy(standardizedFeatures, var29, var23, (byte) 0, featureCount3);
                float positiveInfinity = Float.POSITIVE_INFINITY;
                int var33 = 0;

                while (true) {
                    int sampleCount3 = ((NeuroMotionReplay) var12).sampleCount;
                    if (var33 >= sampleCount3) {
                        var21[var24] = positiveInfinity;
                        break;
                    }

                    int var35 = ((int[]) var13)[var33];
                    int var36 = ((int[]) var13)[var26];
                    if (var35 != var36) {
                        float var38 = $vm$2933abf804e81ad3(var12, var23, var33, positiveInfinity);
                        positiveInfinity = Math.min(positiveInfinity, var38);
                    }

                    var33++;
                }
            }

            Arrays.sort(var21);

            int var45 = ((int) (((float) var20) * 0.9F)) - 1;
            int var46 = Math.max((byte) 0, var45);
            float var47 = var21[var46];
            boolean finite = Float.isFinite(var47);
            float var52;
            if (finite) {
                var52 = (var47 * 1.4F) + 0.5F;
            } else {
                var52 = Float.POSITIVE_INFINITY;
            }

            return var52;
        }
    }

    public static final class Cursor {
        private int index;
        private int run;
        private int recentWriteIndex;
        private final float[] queryFeatures;
        private final int[] recentIndexes;
        private final int[] candidateIndexes;
        private final float[] candidateCosts;

        public Cursor() {
            this.index = -1;
            int featureCount = NeuroMotionReplay.FEATURE_COUNT;

            this.queryFeatures = (new float[featureCount]);

            this.recentIndexes = (new int[8]);

            this.candidateIndexes = (new int[16]);

            this.candidateCosts = (new float[16]);

            Arrays.fill(this.recentIndexes, (byte) -1);
        }

        public void reset() {
            resetBody(this);
        }

        public int run() {
            return runBody(this);
        }

        public static float[] $vm$access$20(NeuroMotionReplay.Cursor var0) {
            return var0.queryFeatures;
        }

        public static int[] $vm$access$21(NeuroMotionReplay.Cursor var0) {
            return var0.candidateIndexes;
        }

        public static float[] $vm$access$22(NeuroMotionReplay.Cursor var0) {
            return var0.candidateCosts;
        }

        public static int $vm$access$23(NeuroMotionReplay.Cursor var0) {
            return var0.index;
        }

        public static int $vm$access$24(NeuroMotionReplay.Cursor var0) {
            return var0.run;
        }

        public static void $vm$access$25(NeuroMotionReplay.Cursor var0, int var1) {
            var0.run = var1;
        }

        public static void $vm$access$26(NeuroMotionReplay.Cursor var0, int var1) {
            var0.index = var1;
        }

        public static void resetBody(Object instance) {
            ((NeuroMotionReplay.Cursor) instance).index = -1;

            ((NeuroMotionReplay.Cursor) instance).run = 0;

            ((NeuroMotionReplay.Cursor) instance).recentWriteIndex = 0;

            Arrays.fill(((NeuroMotionReplay.Cursor) instance).recentIndexes, (byte) -1);
        }

        public static int runBody(Object instance) {
            return ((NeuroMotionReplay.Cursor) instance).run;
        }

        public static void rememberIndexBody(Object instance, int index) {
            int[] recentIndexes = ((NeuroMotionReplay.Cursor) instance).recentIndexes;
            int recentWriteIndex = ((NeuroMotionReplay.Cursor) instance).recentWriteIndex;
            recentIndexes[recentWriteIndex] = index;

            int recentWriteIndex2 =
                    (((NeuroMotionReplay.Cursor) instance).recentWriteIndex + 1) % 8;
            ((NeuroMotionReplay.Cursor) instance).recentWriteIndex = recentWriteIndex2;
        }

        public static boolean isRecentIndexBody(Object instance, int index) {
            try {
                int var11 = index;
                int[] recentIndexes = ((NeuroMotionReplay.Cursor) instance).recentIndexes;
                int length = Array.getLength(recentIndexes);

                for (int var15 = 0; var15 < length; var15++) {
                    if (recentIndexes[var15] == var11) {
                        return true;
                    }
                }

                return false;
            } catch (Throwable recoveredFailure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
            }
        }
    }
}
