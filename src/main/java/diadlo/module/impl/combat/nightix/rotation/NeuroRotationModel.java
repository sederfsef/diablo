package diadlo.module.impl.combat.nightix.rotation;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Arrays;
import java.util.Random;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class NeuroRotationModel {
    public static final int MIXTURE_COUNT = 4;
    public static final int OUTPUT_SIZE = 21;
    private static final int FILE_MAGIC = 1314410066;
    private static final int FILE_VERSION = 2;
    static final float MIN_LOG_SIGMA = -6.0F;
    static final float MAX_LOG_SIGMA = 3.0F;
    private static final float LOG_TWO_PI;
    private static final float MAX_SAMPLED_YAW_STEP = 60.0F;
    private static final float MAX_SAMPLED_PITCH_STEP = 45.0F;
    public final int inputSize;
    public final int hidden1Size;
    public final int hidden2Size;
    final float[] weights;
    final float[] featureMean;
    final float[] featureInverseStd;
    final int inputWeightsOffset;
    final int hidden1BiasOffset;
    final int hidden2WeightsOffset;
    final int hidden2BiasOffset;
    final int outputWeightsOffset;
    final int outputBiasOffset;
    int maxStillTicks;
    int sampleCount;
    float validationLoss;
    float humanHitboxRate;
    float modelHitboxRate;
    float humanMeanStep;
    float modelMeanStep;
    float humanStationaryFraction;
    float modelStationaryFraction;
    float replayFraction;
    float meanReplayRun;
    Object motionReplay;
    long createdMillis;

    public NeuroRotationModel(int var1, int var2, int var3) {
        this.maxStillTicks = 12;

        this.validationLoss = Float.intBitsToFloat(2143289344);
        this.inputSize = var1;
        this.hidden1Size = var2;
        this.hidden2Size = var3;

        this.inputWeightsOffset = 0;
        int inputWeightsOffset = this.inputWeightsOffset;
        int var21 = var2 * var1;

        this.hidden1BiasOffset = inputWeightsOffset + var21;

        this.hidden2WeightsOffset = this.hidden1BiasOffset + var2;
        int hidden2WeightsOffset = this.hidden2WeightsOffset;
        int var28 = var3 * var2;

        this.hidden2BiasOffset = hidden2WeightsOffset + var28;

        this.outputWeightsOffset = this.hidden2BiasOffset + var3;
        int outputWeightsOffset = this.outputWeightsOffset;

        int var36 = 21 * var3;

        this.outputBiasOffset = outputWeightsOffset + var36;

        int var41 = this.outputBiasOffset + 21;

        this.weights = (new float[var41]);

        this.featureMean = (new float[var1]);

        this.featureInverseStd = (new float[var1]);

        Arrays.fill(this.featureInverseStd, 1.0F);
    }

    static NeuroRotationModel create(int inputSize, int hidden1Size, int hidden2Size, long seed) {
        return (NeuroRotationModel) createBody(inputSize, hidden1Size, hidden2Size, seed);
    }

    public int maxStillTicks() {
        return maxStillTicksBody(this);
    }

    public int sampleCount() {
        return sampleCountBody(this);
    }

    public float validationLoss() {
        return validationLossBody(this);
    }

    public float humanHitboxRate() {
        return humanHitboxRateBody(this);
    }

    public float modelHitboxRate() {
        return modelHitboxRateBody(this);
    }

    public float humanMeanStep() {
        return humanMeanStepBody(this);
    }

    public float modelMeanStep() {
        return modelMeanStepBody(this);
    }

    public float humanStationaryFraction() {
        return humanStationaryFractionBody(this);
    }

    public float modelStationaryFraction() {
        return modelStationaryFractionBody(this);
    }

    public long created() {
        return createdBody(this);
    }

    public float replayFraction() {
        return replayFractionBody(this);
    }

    public float meanReplayRun() {
        return meanReplayRunBody(this);
    }

    public NeuroMotionReplay motionReplay() {
        return (NeuroMotionReplay) motionReplayBody(this);
    }

    public NeuroRotationModel$Work newWork() {
        return (NeuroRotationModel$Work) newWorkBody(this);
    }

    public void normalize(float[] features, int offset, float[] output) {
        normalizeBody(this, features, offset, output);
    }

    public void forward(NeuroRotationModel$Work work) {
        forwardBody(this, work);
    }

    public float loss(
            NeuroRotationModel$Work work,
            float targetYaw,
            float targetPitch,
            boolean stationary,
            boolean computeGradients) {
        return lossBody(this, work, targetYaw, targetPitch, stationary, computeGradients);
    }

    public void backward(NeuroRotationModel$Work work, float[] gradients) {
        backwardBody(this, work, gradients);
    }

    public void sample(
            float[] features,
            NeuroRotationModel$Work work,
            Random random,
            float temperature,
            boolean allowStationary,
            float[] output) {
        sampleBody(this, features, work, random, temperature, allowStationary, output);
    }

    public void sampleConstrained(
            float[] features,
            NeuroRotationModel$Work work,
            Random random,
            float temperature,
            boolean allowStationary,
            boolean urgent,
            float yawError,
            float pitchError,
            float yawHalfSize,
            float pitchHalfSize,
            float[] output) {
        sampleConstrainedBody(
                this,
                features,
                work,
                random,
                temperature,
                allowStationary,
                urgent,
                yawError,
                pitchError,
                yawHalfSize,
                pitchHalfSize,
                output);
    }

    public void save(Path path) throws IOException {
        try {
            $vm$9a7fe8ca88e45011(this, path);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static NeuroRotationModel load(Path path) throws IOException {
        try {
            return (NeuroRotationModel) $vm$d9163c2ff2e2066e(path);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static float sigmoid(float value) {
        return sigmoidBody(value);
    }

    public static float softplus(float value) {
        return softplusBody(value);
    }

    public static float clampSigma(float logSigma) {
        return clampSigmaBody(logSigma);
    }

    public static float clamp(float value, float minimum, float maximum) {
        return clampBody(value, minimum, maximum);
    }

    static {
        float logTwoPi = (float) Math.log(Math.PI * 2);
        LOG_TWO_PI = logTwoPi;
    }

    public static void backwardBody(Object instance, Object work, Object gradients) {
        Object var12 = instance;
        Object var13 = work;
        Object var14 = gradients;
        float[] weights = ((NeuroRotationModel) instance).weights;

        Arrays.fill(((NeuroRotationModel$Work) work).hidden2Gradients, 0.0F);
        int var18 = 0;

        while (true) {
            if (var18 >= 21) {
                Arrays.fill(((NeuroRotationModel$Work) var13).hidden1Gradients, 0.0F);
                int var52 = 0;

                while (true) {
                    int hidden2Size = ((NeuroRotationModel) var12).hidden2Size;
                    if (var52 >= hidden2Size) {
                        int var90 = 0;

                        while (true) {
                            int hidden1Size = ((NeuroRotationModel) var12).hidden1Size;
                            if (var90 >= hidden1Size) {
                                return;
                            }

                            float var93 = ((NeuroRotationModel$Work) var13).hidden1Gradients[var90];

                            float var96 = ((NeuroRotationModel$Work) var13).hidden1[var90];

                            float var98 = ((NeuroRotationModel$Work) var13).hidden1[var90];
                            float var99 = var96 * var98;
                            float var100 = 1.0F - var99;
                            float var101 = var93 * var100;

                            int var103 = ((NeuroRotationModel) var12).hidden1BiasOffset + var90;

                            float var106 = ((float[]) var14)[var103] + var101;
                            ((float[]) var14)[var103] = var106;
                            int inputWeightsOffset =
                                    ((NeuroRotationModel) var12).inputWeightsOffset;
                            int inputSize = ((NeuroRotationModel) var12).inputSize;
                            int var109 = var90 * inputSize;
                            int var110 = inputWeightsOffset + var109;
                            int var111 = 0;

                            while (true) {
                                int inputSize2 = ((NeuroRotationModel) var12).inputSize;
                                if (var111 >= inputSize2) {
                                    var90++;
                                    break;
                                }

                                int var113 = var110 + var111;
                                float var115 = ((float[]) var14)[var113];

                                float var117 =
                                        ((NeuroRotationModel$Work) var13).normalizedInput[var111];
                                float var118 = var101 * var117;
                                float var119 = var115 + var118;
                                ((float[]) var14)[var113] = var119;
                                var111++;
                            }
                        }
                    }

                    float var55 = ((NeuroRotationModel$Work) var13).hidden2Gradients[var52];

                    float var58 = ((NeuroRotationModel$Work) var13).hidden2[var52];

                    float var60 = ((NeuroRotationModel$Work) var13).hidden2[var52];
                    float var61 = var58 * var60;
                    float var62 = 1.0F - var61;
                    float var63 = var55 * var62;

                    int var65 = ((NeuroRotationModel) var12).hidden2BiasOffset + var52;

                    float var68 = ((float[]) var14)[var65] + var63;
                    ((float[]) var14)[var65] = var68;
                    int hidden2WeightsOffset = ((NeuroRotationModel) var12).hidden2WeightsOffset;
                    int hidden1Size2 = ((NeuroRotationModel) var12).hidden1Size;
                    int var71 = var52 * hidden1Size2;
                    int var72 = hidden2WeightsOffset + var71;
                    int var73 = 0;

                    while (true) {
                        int hidden1Size3 = ((NeuroRotationModel) var12).hidden1Size;
                        if (var73 >= hidden1Size3) {
                            var52++;
                            break;
                        }

                        int var75 = var72 + var73;
                        float var77 = ((float[]) var14)[var75];

                        float var79 = ((NeuroRotationModel$Work) var13).hidden1[var73];
                        float var80 = var63 * var79;
                        float var81 = var77 + var80;
                        ((float[]) var14)[var75] = var81;
                        float[] hidden1Gradients =
                                ((NeuroRotationModel$Work) var13).hidden1Gradients;
                        float var84 = hidden1Gradients[var73];
                        int var86 = var72 + var73;

                        float var88 = weights[var86] * var63;
                        float var89 = var84 + var88;
                        hidden1Gradients[var73] = var89;
                        var73++;
                    }
                }
            }

            float var21 = ((NeuroRotationModel$Work) var13).outputGradients[var18];

            int var23 =
                    var21 != 0.0F
                            ? (!Float.isNaN(var21) && !Float.isNaN(0.0F)
                                    ? Float.compare(var21, 0.0F)
                                    : -1)
                            : 0;
            if (var23 != 0) {
                int var25 = ((NeuroRotationModel) var12).outputBiasOffset + var18;

                float var28 = ((float[]) var14)[var25] + var21;
                ((float[]) var14)[var25] = var28;
                int outputWeightsOffset = ((NeuroRotationModel) var12).outputWeightsOffset;
                int hidden2Size2 = ((NeuroRotationModel) var12).hidden2Size;
                int var31 = var18 * hidden2Size2;
                int var32 = outputWeightsOffset + var31;
                int var33 = 0;

                while (true) {
                    int hidden2Size3 = ((NeuroRotationModel) var12).hidden2Size;
                    if (var33 >= hidden2Size3) {
                        break;
                    }

                    int var35 = var32 + var33;
                    float var37 = ((float[]) var14)[var35];

                    float var39 = ((NeuroRotationModel$Work) var13).hidden2[var33];
                    float var40 = var21 * var39;
                    float var41 = var37 + var40;
                    ((float[]) var14)[var35] = var41;
                    float[] hidden2Gradients = ((NeuroRotationModel$Work) var13).hidden2Gradients;
                    float var44 = hidden2Gradients[var33];
                    int var46 = var32 + var33;

                    float var48 = weights[var46] * var21;
                    float var49 = var44 + var48;
                    hidden2Gradients[var33] = var49;
                    var33++;
                }
            }

            var18++;
        }
    }

    public static float clampBody(float value, float minimum, float maximum) {
        float var15 = Math.min(maximum, value);
        return Math.max(minimum, var15);
    }

    public static float clampSigmaBody(float logSigma) {
        float var11 = -6.0F;

        return clampBody(logSigma, var11, 3.0F);
    }

    public static Object createBody(int var0, int var1, int var2, long seed) {
        ClassInitialization.ensureInitialized(NeuroRotationModel.class);
        NeuroRotationModel neuroRotationModel = new NeuroRotationModel(var0, var1, var2);
        ClassInitialization.ensureInitialized(Random.class);
        Random random = new Random(seed);
        int inputWeightsOffset = neuroRotationModel.inputWeightsOffset;
        $vm$f7389da82394eaa8(neuroRotationModel, random, inputWeightsOffset, var1, var0);
        int hidden2WeightsOffset = neuroRotationModel.hidden2WeightsOffset;
        $vm$f7389da82394eaa8(neuroRotationModel, random, hidden2WeightsOffset, var2, var1);
        int outputWeightsOffset = neuroRotationModel.outputWeightsOffset;

        $vm$f7389da82394eaa8(neuroRotationModel, random, outputWeightsOffset, (byte) 21, var2);
        return neuroRotationModel;
    }

    public static long createdBody(Object instance) {
        return ((NeuroRotationModel) instance).createdMillis;
    }

    public static void forwardBody(Object instance, Object work) {
        Object var11 = instance;
        Object var12 = work;
        float[] weights = ((NeuroRotationModel) instance).weights;
        int var14 = 0;

        while (true) {
            int hidden1Size = ((NeuroRotationModel) var11).hidden1Size;
            if (var14 >= hidden1Size) {
                int var36 = 0;

                while (true) {
                    int hidden2Size = ((NeuroRotationModel) var11).hidden2Size;
                    if (var36 >= hidden2Size) {
                        int var58 = 0;

                        while (true) {
                            if (var58 >= 21) {
                                return;
                            }

                            int var61 = ((NeuroRotationModel) var11).outputBiasOffset + var58;
                            float var62 = weights[var61];
                            int outputWeightsOffset =
                                    ((NeuroRotationModel) var11).outputWeightsOffset;
                            int hidden2Size2 = ((NeuroRotationModel) var11).hidden2Size;
                            int var65 = var58 * hidden2Size2;
                            int var66 = outputWeightsOffset + var65;
                            int var67 = 0;

                            while (true) {
                                int hidden2Size3 = ((NeuroRotationModel) var11).hidden2Size;
                                if (var67 >= hidden2Size3) {
                                    float[] outputs = ((NeuroRotationModel$Work) var12).outputs;
                                    outputs[var58] = var62;
                                    var58++;
                                    break;
                                }

                                int var69 = var66 + var67;
                                float var70 = weights[var69];

                                float var72 = ((NeuroRotationModel$Work) var12).hidden2[var67];
                                float var73 = var70 * var72;
                                var62 += var73;
                                var67++;
                            }
                        }
                    }

                    int var39 = ((NeuroRotationModel) var11).hidden2BiasOffset + var36;
                    float var40 = weights[var39];
                    int hidden2WeightsOffset = ((NeuroRotationModel) var11).hidden2WeightsOffset;
                    int hidden1Size2 = ((NeuroRotationModel) var11).hidden1Size;
                    int var43 = var36 * hidden1Size2;
                    int var44 = hidden2WeightsOffset + var43;
                    int var45 = 0;

                    while (true) {
                        int hidden1Size3 = ((NeuroRotationModel) var11).hidden1Size;
                        if (var45 >= hidden1Size3) {
                            float[] hidden2 = ((NeuroRotationModel$Work) var12).hidden2;

                            float var57 = (float) Math.tanh((double) var40);
                            hidden2[var36] = var57;
                            var36++;
                            break;
                        }

                        int var47 = var44 + var45;
                        float var48 = weights[var47];

                        float var50 = ((NeuroRotationModel$Work) var12).hidden1[var45];
                        float var51 = var48 * var50;
                        var40 += var51;
                        var45++;
                    }
                }
            }

            int var17 = ((NeuroRotationModel) var11).hidden1BiasOffset + var14;
            float var18 = weights[var17];
            int inputWeightsOffset = ((NeuroRotationModel) var11).inputWeightsOffset;
            int inputSize = ((NeuroRotationModel) var11).inputSize;
            int var21 = var14 * inputSize;
            int var22 = inputWeightsOffset + var21;
            int var23 = 0;

            while (true) {
                int inputSize2 = ((NeuroRotationModel) var11).inputSize;
                if (var23 >= inputSize2) {
                    float[] hidden1 = ((NeuroRotationModel$Work) var12).hidden1;

                    float var35 = (float) Math.tanh((double) var18);
                    hidden1[var14] = var35;
                    var14++;
                    break;
                }

                int var25 = var22 + var23;
                float var26 = weights[var25];

                float var28 = ((NeuroRotationModel$Work) var12).normalizedInput[var23];
                float var29 = var26 * var28;
                var18 += var29;
                var23++;
            }
        }
    }

    public static Object $vm$d9163c2ff2e2066e(Object var0) throws java.io.IOException {
        try {
            try {
                ClassInitialization.ensureInitialized(DataInputStream.class);
                ClassInitialization.ensureInitialized(BufferedInputStream.class);

                OpenOption[] var12 = new OpenOption[0];
                InputStream var13 = Files.newInputStream((Path) var0, var12);
                BufferedInputStream bufferedInputStream = new BufferedInputStream(var13);
                DataInputStream dataInputStream = new DataInputStream(bufferedInputStream);

                NeuroRotationModel var41;
                try {
                    label58:
                    {
                        if (dataInputStream.readInt() != 1314410066) {
                            ClassInitialization.ensureInitialized(IOException.class);

                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                    (Throwable) new IOException("не файл модели Neuro"));
                        }

                        int var20 = dataInputStream.readInt();

                        if (var20 != 2) {
                            ClassInitialization.ensureInitialized(IOException.class);

                            String var24 = Concatenation.join("версия модели ", var20, ", нужна 2");

                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                    (Throwable) new IOException(var24));
                        }

                        int var26 = dataInputStream.readInt();
                        int var27 = dataInputStream.readInt();
                        int var28 = dataInputStream.readInt();
                        int var29 = dataInputStream.readInt();

                        if (var26 == 29) {
                            if (var29 == 4) {
                                if (var27 >= 1) {
                                    if (var27 <= 1024) {
                                        if (var28 >= 1) {
                                            if (var28 <= 1024) {
                                                ClassInitialization.ensureInitialized(
                                                        NeuroRotationModel.class);
                                                var41 = new NeuroRotationModel(var26, var27, var28);
                                                int maxStillTicks = dataInputStream.readInt();
                                                var41.maxStillTicks = maxStillTicks;
                                                int sampleCount = dataInputStream.readInt();
                                                var41.sampleCount = sampleCount;
                                                float validationLoss = dataInputStream.readFloat();
                                                var41.validationLoss = validationLoss;
                                                float humanHitboxRate = dataInputStream.readFloat();
                                                var41.humanHitboxRate = humanHitboxRate;
                                                float modelHitboxRate = dataInputStream.readFloat();
                                                var41.modelHitboxRate = modelHitboxRate;
                                                float humanMeanStep = dataInputStream.readFloat();
                                                var41.humanMeanStep = humanMeanStep;
                                                float modelMeanStep = dataInputStream.readFloat();
                                                var41.modelMeanStep = modelMeanStep;
                                                float humanStationaryFraction =
                                                        dataInputStream.readFloat();
                                                var41.humanStationaryFraction =
                                                        humanStationaryFraction;
                                                float modelStationaryFraction =
                                                        dataInputStream.readFloat();
                                                var41.modelStationaryFraction =
                                                        modelStationaryFraction;
                                                float replayFraction = dataInputStream.readFloat();
                                                var41.replayFraction = replayFraction;
                                                float meanReplayRun = dataInputStream.readFloat();
                                                var41.meanReplayRun = meanReplayRun;
                                                long createdMillis = dataInputStream.readLong();
                                                var41.createdMillis = createdMillis;
                                                float[] featureMean = var41.featureMean;
                                                $vm$5b2ba0fc284c2d02(dataInputStream, featureMean);
                                                float[] featureInverseStd = var41.featureInverseStd;
                                                $vm$5b2ba0fc284c2d02(
                                                        dataInputStream, featureInverseStd);
                                                float[] weights = var41.weights;
                                                $vm$5b2ba0fc284c2d02(dataInputStream, weights);
                                                NeuroMotionReplay motionReplay =
                                                        NeuroMotionReplay.read(dataInputStream);
                                                var41.motionReplay = motionReplay;

                                                if (dataInputStream.read() != -1) {
                                                    ClassInitialization.ensureInitialized(
                                                            IOException.class);

                                                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions
                                                            .rethrow(
                                                                    (Throwable)
                                                                            new IOException(
                                                                                    "лишние данные в конце файла"));
                                                }

                                                if (var41.maxStillTicks >= 1) {
                                                    if (var41.maxStillTicks <= 200) {
                                                        break label58;
                                                    }
                                                }

                                                ClassInitialization.ensureInitialized(
                                                        IOException.class);

                                                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions
                                                        .rethrow(
                                                                (Throwable)
                                                                        new IOException(
                                                                                "испорченные метаданные"));
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ClassInitialization.ensureInitialized(IOException.class);

                        String var39 =
                                Concatenation.join(
                                        "модель другой формы (",
                                        var26,
                                        " входов, ",
                                        var29,
                                        " компонент)");

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                (Throwable) new IOException(var39));
                    }
                } catch (Throwable failure) {
                    try {
                        dataInputStream.close();
                    } catch (Throwable failure2) {
                        failure.addSuppressed(failure2);
                    }

                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }

                dataInputStream.close();
                return var41;
            } catch (Throwable failure3) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static float lossBody(
            Object instance,
            Object work,
            float targetYaw,
            float targetPitch,
            boolean stationary,
            boolean computeGradients) {
        Object var19 = work;
        float var15 = targetYaw;
        float var16 = targetPitch;
        boolean var17 = stationary;
        boolean var18 = computeGradients;
        float[] outputs = ((NeuroRotationModel$Work) work).outputs;
        float[] outputGradients = ((NeuroRotationModel$Work) work).outputGradients;

        float var23 = outputs[0];
        float var25;
        if (var17) {
            var25 = softplusBody(-var23);
        } else {
            var25 = softplusBody(var23);
        }

        if (var18) {
            Arrays.fill(outputGradients, 0.0F);

            float sigmoidResult = sigmoidBody(var23);
            float var29;
            if (var17) {
                var29 = 1.0F;
            } else {
                var29 = 0.0F;
            }

            float var30 = sigmoidResult - var29;
            outputGradients[0] = var30;
        }

        if (var17) {
            return var25;
        } else {
            double negativeInfinity = Double.NEGATIVE_INFINITY;
            int var33 = 0;

            while (true) {
                if (var33 >= 4) {
                    double var42 = 0.0;
                    int var44 = 0;

                    while (true) {
                        if (var44 >= 4) {
                            double var57 = Math.log(var42);
                            double var59 = negativeInfinity + var57;
                            double negativeInfinity2 = Double.NEGATIVE_INFINITY;
                            int var63 = 0;

                            while (true) {
                                if (var63 >= 4) {
                                    double var141 = 0.0;
                                    int var143 = 0;

                                    while (true) {
                                        if (var143 >= 4) {
                                            double var152 = Math.log(var141);
                                            double var154 = negativeInfinity2 + var152;

                                            float var158 = (float) (-var154);
                                            float var159 = var25 + var158;
                                            if (var18) {
                                                int var160 = 0;

                                                while (true) {
                                                    if (var160 >= 4) {
                                                        break;
                                                    }

                                                    int var164 = 5 * var160;
                                                    int var165 = 1 + var164;

                                                    float var173 =
                                                            (float)
                                                                    Math.exp(
                                                                            ((NeuroRotationModel$Work)
                                                                                                    var19)
                                                                                            .mixtureWeights[
                                                                                            var160]
                                                                                    - var154);

                                                    float var181 =
                                                            (float)
                                                                    Math.exp(
                                                                            ((double)
                                                                                            outputs[
                                                                                                    var165])
                                                                                    - var59);

                                                    int var183 = var165 + 3;

                                                    float clampSigmaResult =
                                                            clampSigmaBody(outputs[var183]);

                                                    int var187 = var165 + 4;

                                                    float clampSigmaResult2 =
                                                            clampSigmaBody(outputs[var187]);

                                                    float var196 =
                                                            (float)
                                                                    Math.exp(
                                                                            (double)
                                                                                    ((-2.0F)
                                                                                            * clampSigmaResult));

                                                    float var203 =
                                                            (float)
                                                                    Math.exp(
                                                                            (double)
                                                                                    ((-2.0F)
                                                                                            * clampSigmaResult2));

                                                    int var205 = var165 + 1;
                                                    float var206 = outputs[var205];
                                                    float var207 = var15 - var206;

                                                    int var209 = var165 + 2;
                                                    float var210 = outputs[var209];
                                                    float var211 = var16 - var210;
                                                    float var212 = var181 - var173;
                                                    outputGradients[var165] = var212;

                                                    int var214 = var165 + 1;

                                                    float var217 = ((-var173) * var207) * var196;
                                                    outputGradients[var214] = var217;

                                                    int var219 = var165 + 2;

                                                    float var222 = ((-var173) * var211) * var203;
                                                    outputGradients[var219] = var222;

                                                    int var224 = var165 + 3;

                                                    int var226 = var165 + 3;

                                                    boolean var228 =
                                                            $vm$ce49ea8a0dd37ac3(outputs[var226]);
                                                    float var234;
                                                    if (var228) {
                                                        float var232 = (var207 * var207) * var196;
                                                        float var233 = 1.0F - var232;
                                                        var234 = var173 * var233;
                                                    } else {
                                                        var234 = 0.0F;
                                                    }

                                                    outputGradients[var224] = var234;

                                                    int var236 = var165 + 4;

                                                    int var238 = var165 + 4;

                                                    boolean var240 =
                                                            $vm$ce49ea8a0dd37ac3(outputs[var238]);
                                                    float var246;
                                                    if (var240) {
                                                        float var244 = (var211 * var211) * var203;
                                                        float var245 = 1.0F - var244;
                                                        var246 = var173 * var245;
                                                    } else {
                                                        var246 = 0.0F;
                                                    }

                                                    outputGradients[var236] = var246;
                                                    var160 += 1;
                                                }
                                            }

                                            return var159;
                                        }

                                        double var150 =
                                                Math.exp(
                                                        ((NeuroRotationModel$Work) var19)
                                                                        .mixtureWeights[var143]
                                                                - negativeInfinity2);
                                        var141 += var150;
                                        var143 += 1;
                                    }
                                }

                                int var67 = 5 * var63;
                                int var68 = 1 + var67;

                                int var70 = var68 + 3;

                                float clampSigmaResult3 = clampSigmaBody(outputs[var70]);

                                int var74 = var68 + 4;

                                float clampSigmaResult4 = clampSigmaBody(outputs[var74]);

                                int var78 = var68 + 1;
                                float var79 = outputs[var78];

                                double var81 = var15 - var79;

                                double var86 = Math.exp((double) (-clampSigmaResult3));
                                double var88 = var81 * var86;

                                int var91 = var68 + 2;
                                float var92 = outputs[var91];

                                double var94 = var16 - var92;

                                double var99 = Math.exp((double) (-clampSigmaResult4));
                                double var101 = var94 * var99;
                                double[] mixtureWeights =
                                        ((NeuroRotationModel$Work) var19).mixtureWeights;

                                double var107 = ((double) outputs[var68]) - var59;

                                double var113 = var88 * var88;
                                double var117 = var101 * var101;
                                double var119 = var113 + var117;
                                double var121 = 0.5 * var119;
                                double var123 = var107 - var121;
                                double var125 = clampSigmaResult3;
                                double var127 = var123 - var125;
                                double var129 = clampSigmaResult4;
                                double var131 = var127 - var129;

                                double logTwoPi = LOG_TWO_PI;
                                double var136 = var131 - logTwoPi;
                                mixtureWeights[var63] = var136;

                                double var139 =
                                        ((NeuroRotationModel$Work) var19).mixtureWeights[var63];
                                negativeInfinity2 = Math.max(negativeInfinity2, var139);
                                var63++;
                            }
                        }

                        int var48 = 5 * var44;
                        int var49 = 1 + var48;

                        double var55 = Math.exp(((double) outputs[var49]) - negativeInfinity);
                        var42 += var55;
                        var44++;
                    }
                }

                int var37 = 5 * var33;
                int var38 = 1 + var37;

                double var40 = outputs[var38];
                negativeInfinity = Math.max(negativeInfinity, var40);
                var33++;
            }
        }
    }

    public static void normalizeBody(Object instance, Object features, int offset, Object output) {
        Object var14 = instance;
        Object var15 = features;
        int var13 = offset;
        Object var16 = output;
        int var17 = 0;

        while (true) {
            int inputSize = ((NeuroRotationModel) var14).inputSize;
            if (var17 >= inputSize) {
                return;
            }

            int var20 = var13 + var17;
            float var21 = ((float[]) var15)[var20];

            float var24 = ((NeuroRotationModel) var14).featureMean[var17];
            float var25 = var21 - var24;

            float var28 = ((NeuroRotationModel) var14).featureInverseStd[var17];
            float var29 = var25 * var28;
            ((float[]) var16)[var17] = var29;
            var17++;
        }
    }

    public static void $vm$9a7fe8ca88e45011(Object var0, Object var1) throws java.io.IOException {
        try {
            try {
                Object var11 = var0;
                Path parent = ((Path) var1).getParent();

                FileAttribute[] var15 = new FileAttribute[0];
                Files.createDirectories(parent, var15);

                String var20 =
                        Concatenation.join(String.valueOf(((Path) var1).getFileName()), ".part");
                Path var21 = ((Path) var1).resolveSibling(var20);
                ClassInitialization.ensureInitialized(DataOutputStream.class);
                ClassInitialization.ensureInitialized(BufferedOutputStream.class);

                OpenOption[] var23 = new OpenOption[0];
                OutputStream var24 = Files.newOutputStream(var21, var23);
                BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(var24);
                DataOutputStream dataOutputStream = new DataOutputStream(bufferedOutputStream);

                try {
                    dataOutputStream.writeInt(1314410066);

                    dataOutputStream.writeInt((byte) 2);
                    int inputSize = ((NeuroRotationModel) var11).inputSize;
                    dataOutputStream.writeInt(inputSize);
                    int hidden1Size = ((NeuroRotationModel) var11).hidden1Size;
                    dataOutputStream.writeInt(hidden1Size);
                    int hidden2Size = ((NeuroRotationModel) var11).hidden2Size;
                    dataOutputStream.writeInt(hidden2Size);

                    dataOutputStream.writeInt((byte) 4);
                    int maxStillTicks = ((NeuroRotationModel) var11).maxStillTicks;
                    dataOutputStream.writeInt(maxStillTicks);
                    int sampleCount = ((NeuroRotationModel) var11).sampleCount;
                    dataOutputStream.writeInt(sampleCount);

                    float[] var36 = new float[9];

                    float validationLoss = ((NeuroRotationModel) var11).validationLoss;
                    var36[0] = validationLoss;

                    float humanHitboxRate = ((NeuroRotationModel) var11).humanHitboxRate;
                    var36[1] = humanHitboxRate;

                    float modelHitboxRate = ((NeuroRotationModel) var11).modelHitboxRate;
                    var36[2] = modelHitboxRate;

                    float humanMeanStep = ((NeuroRotationModel) var11).humanMeanStep;
                    var36[3] = humanMeanStep;

                    float modelMeanStep = ((NeuroRotationModel) var11).modelMeanStep;
                    var36[4] = modelMeanStep;

                    float humanStationaryFraction =
                            ((NeuroRotationModel) var11).humanStationaryFraction;
                    var36[5] = humanStationaryFraction;

                    float modelStationaryFraction =
                            ((NeuroRotationModel) var11).modelStationaryFraction;
                    var36[6] = modelStationaryFraction;

                    float replayFraction = ((NeuroRotationModel) var11).replayFraction;
                    var36[7] = replayFraction;

                    float meanReplayRun = ((NeuroRotationModel) var11).meanReplayRun;
                    var36[8] = meanReplayRun;
                    int length = Array.getLength(var36);

                    for (int var56 = 0; var56 < length; var56++) {
                        float var57 = var36[var56];
                        dataOutputStream.writeFloat(var57);
                    }

                    long createdMillis = ((NeuroRotationModel) var11).createdMillis;
                    dataOutputStream.writeLong(createdMillis);
                    float[] featureMean = ((NeuroRotationModel) var11).featureMean;
                    int length2 = Array.getLength(featureMean);

                    for (int var62 = 0; var62 < length2; var62++) {
                        float var63 = featureMean[var62];
                        dataOutputStream.writeFloat(var63);
                    }

                    float[] featureInverseStd = ((NeuroRotationModel) var11).featureInverseStd;
                    int length3 = Array.getLength(featureInverseStd);

                    for (int var66 = 0; var66 < length3; var66++) {
                        float var67 = featureInverseStd[var66];
                        dataOutputStream.writeFloat(var67);
                    }

                    float[] weights = ((NeuroRotationModel) var11).weights;
                    int length4 = Array.getLength(weights);

                    for (int var70 = 0; var70 < length4; var70++) {
                        float var71 = weights[var70];
                        dataOutputStream.writeFloat(var71);
                    }

                    NeuroMotionReplay.$vm$8dced2261dea9a98(
                            ((NeuroRotationModel) var11).motionReplay, dataOutputStream);
                } catch (Throwable failure) {
                    try {
                        dataOutputStream.close();
                    } catch (Throwable failure2) {
                        failure.addSuppressed(failure2);
                    }

                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }

                dataOutputStream.close();

                CopyOption[] var76 = new CopyOption[2];

                StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                var76[0] = replaceExisting;

                StandardCopyOption atomicMove = StandardCopyOption.ATOMIC_MOVE;
                var76[1] = atomicMove;
                Files.move(var21, (Path) var1, var76);
            } catch (Throwable failure3) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static float sigmoidBody(float value) {
        float var18 = (float) Math.exp((double) (-value));
        float var19 = 1.0F + var18;
        return 1.0F / var19;
    }

    public static float softplusBody(float value) {
        int var12 =
                value != 0.0F
                        ? (!Float.isNaN(value) && !Float.isNaN(0.0F)
                                ? Float.compare(value, 0.0F)
                                : -1)
                        : 0;
        float var22;
        if (var12 > 0) {
            float var21 = (float) Math.log1p(Math.exp((double) (-value)));
            var22 = value + var21;
        } else {
            var22 = (float) Math.log1p(Math.exp((double) value));
        }

        return var22;
    }

    public static float meanReplayRunBody(Object instance) {
        return ((NeuroRotationModel) instance).meanReplayRun;
    }

    public static Object motionReplayBody(Object instance) {
        return ((NeuroRotationModel) instance).motionReplay;
    }

    public static float replayFractionBody(Object instance) {
        return ((NeuroRotationModel) instance).replayFraction;
    }

    public static float humanHitboxRateBody(Object instance) {
        return ((NeuroRotationModel) instance).humanHitboxRate;
    }

    public static float humanMeanStepBody(Object instance) {
        return ((NeuroRotationModel) instance).humanMeanStep;
    }

    public static float humanStationaryFractionBody(Object instance) {
        return ((NeuroRotationModel) instance).humanStationaryFraction;
    }

    public static int maxStillTicksBody(Object instance) {
        return ((NeuroRotationModel) instance).maxStillTicks;
    }

    public static float modelHitboxRateBody(Object instance) {
        return ((NeuroRotationModel) instance).modelHitboxRate;
    }

    public static float modelMeanStepBody(Object instance) {
        return ((NeuroRotationModel) instance).modelMeanStep;
    }

    public static float modelStationaryFractionBody(Object instance) {
        return ((NeuroRotationModel) instance).modelStationaryFraction;
    }

    public static void sampleBody(
            Object instance,
            Object features,
            Object work,
            Object random,
            float temperature,
            boolean allowStationary,
            Object output) {
        boolean var17 = allowStationary;

        float[] normalizedInput = ((NeuroRotationModel$Work) work).normalizedInput;
        normalizeBody(instance, features, (byte) 0, normalizedInput);
        forwardBody(instance, work);
        float[] outputs = ((NeuroRotationModel$Work) work).outputs;

        int var27 =
                temperature != 0.05F
                        ? (!Float.isNaN(temperature) && !Float.isNaN(0.05F)
                                ? Float.compare(temperature, 0.05F)
                                : 1)
                        : 0;
        boolean var28;
        var28 = var27 < 0;

        label138:
        {
            float sigmoidResult = sigmoidBody(outputs[0]);
            if (var17) {
                if (var28) {
                    int var33 =
                            sigmoidResult != 0.5F
                                    ? (!Float.isNaN(sigmoidResult) && !Float.isNaN(0.5F)
                                            ? Float.compare(sigmoidResult, 0.5F)
                                            : -1)
                                    : 0;
                    if (var33 > 0) {
                        break label138;
                    }
                } else {
                    float var34 = ((Random) random).nextFloat();
                    int var35 =
                            var34 != sigmoidResult
                                    ? (!Float.isNaN(var34) && !Float.isNaN(sigmoidResult)
                                            ? Float.compare(var34, sigmoidResult)
                                            : 1)
                                    : 0;
                    if (var35 < 0) {
                        break label138;
                    }
                }
            }

            int var41 = 0;
            double negativeInfinity = Double.NEGATIVE_INFINITY;
            int var44 = 0;

            while (true) {
                if (var44 >= 4) {
                    if (!var28) {
                        double var59 = 0.0;
                        int var61 = 0;

                        label82:
                        while (true) {
                            if (var61 >= 4) {
                                double var76 = ((Random) random).nextDouble() * var59;
                                int var78 = 0;

                                while (true) {
                                    if (var78 >= 4) {
                                        break label82;
                                    }

                                    int var82 = 5 * var78;
                                    int var83 = 1 + var82;

                                    double var89 =
                                            Math.exp(((double) outputs[var83]) - negativeInfinity);
                                    var76 -= var89;

                                    int var93 =
                                            var76 != 0.0
                                                    ? (!Double.isNaN(var76) && !Double.isNaN(0.0)
                                                            ? Double.compare(var76, 0.0)
                                                            : 1)
                                                    : 0;
                                    if (var93 <= 0) {
                                        var41 = var78;
                                        break label82;
                                    }

                                    var78++;
                                }
                            }

                            int var65 = 5 * var61;
                            int var66 = 1 + var65;

                            double var72 = Math.exp(((double) outputs[var66]) - negativeInfinity);
                            var59 += var72;
                            var61++;
                        }
                    }

                    int var96 = 5 * var41;
                    int var97 = 1 + var96;

                    int var99 = var97 + 1;
                    float var100 = outputs[var99];

                    int var102 = var97 + 2;
                    float var103 = outputs[var102];
                    if (!var28) {
                        float var106 = (float) ((Random) random).nextGaussian();

                        int var108 = var97 + 3;

                        float var115 = (float) Math.exp((double) clampSigmaBody(outputs[var108]));

                        float var117 = (var106 * var115) * temperature;
                        var100 += var117;

                        float var120 = (float) ((Random) random).nextGaussian();

                        int var122 = var97 + 4;

                        float var129 = (float) Math.exp((double) clampSigmaBody(outputs[var122]));

                        float var131 = (var120 * var129) * temperature;
                        var103 += var131;
                    }

                    float var133 = -8.0F;

                    float var136 = AimMath.sinhScaled(clampBody(var100, var133, 8.0F));
                    float var137 = -60.0F;

                    float clampResult = clampBody(var136, var137, 60.0F);
                    ((float[]) output)[0] = clampResult;

                    float var141 = -8.0F;

                    float var144 = AimMath.sinhScaled(clampBody(var103, var141, 8.0F));
                    float var145 = -45.0F;

                    float clampResult2 = clampBody(var144, var145, 45.0F);
                    ((float[]) output)[1] = clampResult2;
                    return;
                }

                int var48 = 5 * var44;
                int var49 = 1 + var48;

                double var51 = outputs[var49];
                int var53 =
                        var51 != negativeInfinity
                                ? (!Double.isNaN(var51) && !Double.isNaN(negativeInfinity)
                                        ? Double.compare(var51, negativeInfinity)
                                        : -1)
                                : 0;
                if (var53 > 0) {
                    int var56 = 5 * var44;
                    int var57 = 1 + var56;

                    negativeInfinity = outputs[var57];
                    var41 = var44;
                }

                var44++;
            }
        }

        ((float[]) output)[1] = 0.0F;
        ((float[]) output)[0] = 0.0F;
    }

    public static void sampleConstrainedBody(
            Object instance,
            Object features,
            Object work,
            Object random,
            float temperature,
            boolean allowStationary,
            boolean urgent,
            float yawError,
            float pitchError,
            float yawHalfSize,
            float pitchHalfSize,
            Object output) {
        float var21;
        boolean var22;
        boolean var23;
        float var24;
        float var25;
        float var26;
        float var27;
        Object var30;
        Object var31;
        float[] var35;
        boolean var44;
        label349:
        {
            var30 = work;
            var31 = random;
            var21 = temperature;
            var22 = allowStationary;
            var23 = urgent;
            var24 = yawError;
            var25 = pitchError;
            var26 = yawHalfSize;
            var27 = pitchHalfSize;

            float[] normalizedInput = ((NeuroRotationModel$Work) work).normalizedInput;
            normalizeBody(instance, features, (byte) 0, normalizedInput);
            forwardBody(instance, work);
            var35 = ((NeuroRotationModel$Work) work).outputs;
            float var36 = Math.abs(yawError);

            float var38 = yawHalfSize * 0.85F;
            int var39 =
                    var36 != var38
                            ? (!Float.isNaN(var36) && !Float.isNaN(var38)
                                    ? Float.compare(var36, var38)
                                    : 1)
                            : 0;
            if (var39 <= 0) {
                float var40 = Math.abs(pitchError);

                float var42 = pitchHalfSize * 0.85F;
                int var43 =
                        var40 != var42
                                ? (!Float.isNaN(var40) && !Float.isNaN(var42)
                                        ? Float.compare(var40, var42)
                                        : 1)
                                : 0;
                if (var43 <= 0) {
                    var44 = true;
                    break label349;
                }
            }

            var44 = false;
        }

        if (var22 && !var23 && var44) {
            float var45 = ((Random) random).nextFloat();

            float sigmoidResult = sigmoidBody(var35[0]);
            int var49 =
                    var45 != sigmoidResult
                            ? (!Float.isNaN(var45) && !Float.isNaN(sigmoidResult)
                                    ? Float.compare(var45, sigmoidResult)
                                    : 1)
                            : 0;
            if (var49 < 0) {
                ((float[]) output)[1] = 0.0F;
                ((float[]) output)[0] = 0.0F;
                return;
            }
        }

        int var55 = 0;
        double negativeInfinity = Double.NEGATIVE_INFINITY;
        int var58 = 0;

        while (true) {
            if (var58 >= 4) {
                double var73 = 0.0;
                int var75 = 0;

                while (true) {
                    if (var75 >= 4) {
                        float var93 = 0.0F;
                        float var94 = 0.0F;
                        float positiveInfinity = Float.POSITIVE_INFINITY;
                        float var96;
                        if (var23) {
                            var96 = 0.9F;
                        } else {
                            var96 = 1.15F;
                        }

                        float var97 = yawHalfSize * var96;
                        float var98;
                        if (var23) {
                            var98 = 0.0F;
                        } else {
                            var98 = 3.5F;
                        }

                        float var99 = Math.max(var97, var98);
                        float var100;
                        if (var23) {
                            var100 = 0.9F;
                        } else {
                            var100 = 1.15F;
                        }

                        float var101 = pitchHalfSize * var100;
                        float var102;
                        if (var23) {
                            var102 = 0.0F;
                        } else {
                            var102 = 3.5F;
                        }

                        float var103 = Math.max(var101, var102);
                        int var104 = 0;

                        while (true) {
                            if (var104 >= 8) {
                                ((float[]) output)[0] = var93;

                                ((float[]) output)[1] = var94;
                                return;
                            }

                            int var106 = var55;
                            if (var104 > 0) {
                                double var109 = ((Random) var31).nextDouble() * var73;
                                int var111 = 0;

                                while (true) {
                                    if (var111 >= 4) {
                                        break;
                                    }

                                    double var114 =
                                            ((NeuroRotationModel$Work) var30)
                                                    .mixtureWeights[var111];
                                    var109 -= var114;

                                    int var118 =
                                            var109 != 0.0
                                                    ? (!Double.isNaN(var109) && !Double.isNaN(0.0)
                                                            ? Double.compare(var109, 0.0)
                                                            : 1)
                                                    : 0;
                                    if (var118 <= 0) {
                                        var106 = var111;
                                        break;
                                    }

                                    var111++;
                                }
                            }

                            int var121 = 5 * var106;
                            int var122 = 1 + var121;

                            int var124 = var122 + 1;
                            float var125 = var35[var124];

                            int var127 = var122 + 2;
                            float var128 = var35[var127];
                            if (var104 > 0) {
                                int var130 =
                                        var21 != 0.05F
                                                ? (!Float.isNaN(var21) && !Float.isNaN(0.05F)
                                                        ? Float.compare(var21, 0.05F)
                                                        : -1)
                                                : 0;
                                if (var130 >= 0) {
                                    int var132 = var122 + 3;

                                    float var142 =
                                            Math.min(
                                                            (float)
                                                                    Math.exp(
                                                                            (double)
                                                                                    clampSigmaBody(
                                                                                            var35[
                                                                                                    var132])),
                                                            1.6F)
                                                    * var21;

                                    int var144 = var122 + 4;

                                    float var154 =
                                            Math.min(
                                                            (float)
                                                                    Math.exp(
                                                                            (double)
                                                                                    clampSigmaBody(
                                                                                            var35[
                                                                                                    var144])),
                                                            1.6F)
                                                    * var21;

                                    float var158 =
                                            ((float) ((Random) var31).nextGaussian()) * var142;
                                    var125 += var158;

                                    float var162 =
                                            ((float) ((Random) var31).nextGaussian()) * var154;
                                    var128 += var162;
                                }
                            }

                            float var163 = -8.0F;

                            float var166 = AimMath.sinhScaled(clampBody(var125, var163, 8.0F));
                            float var167 = -60.0F;

                            float clampResult = clampBody(var166, var167, 60.0F);
                            float var170 = -8.0F;

                            float var173 = AimMath.sinhScaled(clampBody(var128, var170, 8.0F));
                            float var174 = -45.0F;

                            float clampResult2 = clampBody(var173, var174, 45.0F);

                            float var178 = AimMath.wrapDegrees(var24 - clampResult);
                            float var179 = var25 - clampResult2;

                            float var181 = Math.abs(var178);

                            float var183 = var26 * 0.7F;
                            float var184 = var181 - var183;

                            float var186 = Math.max(0.0F, var184) / var26;

                            float var188 = Math.abs(var179);

                            float var190 = var27 * 0.7F;
                            float var191 = var188 - var190;

                            float var193 = Math.max(0.0F, var191) / var27;
                            double var194 = var186;
                            double var196 = var193;

                            float var200 = (float) Math.hypot(var194, var196);
                            float var201 = Math.abs(var24);

                            float var203 = var26 * 0.85F;
                            int var204 =
                                    var201 != var203
                                            ? (!Float.isNaN(var201) && !Float.isNaN(var203)
                                                    ? Float.compare(var201, var203)
                                                    : -1)
                                            : 0;
                            if (var204 > 0) {
                                float var205 = clampResult * var24;

                                int var207 =
                                        var205 != 0.0F
                                                ? (!Float.isNaN(var205) && !Float.isNaN(0.0F)
                                                        ? Float.compare(var205, 0.0F)
                                                        : 1)
                                                : 0;
                                if (var207 < 0) {
                                    float var208 = Math.abs(clampResult);

                                    int var210 =
                                            var208 != 0.75F
                                                    ? (!Float.isNaN(var208) && !Float.isNaN(0.75F)
                                                            ? Float.compare(var208, 0.75F)
                                                            : -1)
                                                    : 0;
                                    if (var210 > 0) {
                                        float var213 = Math.abs(clampResult) / var26;
                                        float var214 = 8.0F + var213;
                                        var200 += var214;
                                    }
                                }
                            }

                            float var215 = Math.abs(var25);

                            float var217 = var27 * 0.85F;
                            int var218 =
                                    var215 != var217
                                            ? (!Float.isNaN(var215) && !Float.isNaN(var217)
                                                    ? Float.compare(var215, var217)
                                                    : -1)
                                            : 0;
                            if (var218 > 0) {
                                float var219 = clampResult2 * var25;

                                int var221 =
                                        var219 != 0.0F
                                                ? (!Float.isNaN(var219) && !Float.isNaN(0.0F)
                                                        ? Float.compare(var219, 0.0F)
                                                        : 1)
                                                : 0;
                                if (var221 < 0) {
                                    float var222 = Math.abs(clampResult2);

                                    int var224 =
                                            var222 != 0.75F
                                                    ? (!Float.isNaN(var222) && !Float.isNaN(0.75F)
                                                            ? Float.compare(var222, 0.75F)
                                                            : -1)
                                                    : 0;
                                    if (var224 > 0) {
                                        float var227 = Math.abs(clampResult2) / var27;
                                        float var228 = 8.0F + var227;
                                        var200 += var228;
                                    }
                                }
                            }

                            float var229 = var24 * var178;

                            int var231 =
                                    var229 != 0.0F
                                            ? (!Float.isNaN(var229) && !Float.isNaN(0.0F)
                                                    ? Float.compare(var229, 0.0F)
                                                    : 1)
                                            : 0;
                            if (var231 < 0) {
                                float var232 = Math.abs(var178);
                                int var233 =
                                        var232 != var99
                                                ? (!Float.isNaN(var232) && !Float.isNaN(var99)
                                                        ? Float.compare(var232, var99)
                                                        : -1)
                                                : 0;
                                if (var233 > 0) {
                                    float var236 = Math.abs(var178) / var26;
                                    float var237 = 6.0F + var236;
                                    var200 += var237;
                                }
                            }

                            float var238 = var25 * var179;

                            int var240 =
                                    var238 != 0.0F
                                            ? (!Float.isNaN(var238) && !Float.isNaN(0.0F)
                                                    ? Float.compare(var238, 0.0F)
                                                    : 1)
                                            : 0;
                            if (var240 < 0) {
                                float var241 = Math.abs(var179);
                                int var242 =
                                        var241 != var103
                                                ? (!Float.isNaN(var241) && !Float.isNaN(var103)
                                                        ? Float.compare(var241, var103)
                                                        : -1)
                                                : 0;
                                if (var242 > 0) {
                                    float var245 = Math.abs(var179) / var27;
                                    float var246 = 6.0F + var245;
                                    var200 += var246;
                                }
                            }

                            int var248 =
                                    var200 != 0.01F
                                            ? (!Float.isNaN(var200) && !Float.isNaN(0.01F)
                                                    ? Float.compare(var200, 0.01F)
                                                    : 1)
                                            : 0;
                            if (var248 < 0) {
                                float var251 = ((Random) var31).nextFloat() * 0.08F;
                                var200 += var251;
                            }

                            int var252 =
                                    var200 != positiveInfinity
                                            ? (!Float.isNaN(var200)
                                                            && !Float.isNaN(positiveInfinity)
                                                    ? Float.compare(var200, positiveInfinity)
                                                    : 1)
                                            : 0;
                            if (var252 < 0) {
                                positiveInfinity = var200;
                                var93 = clampResult;
                                var94 = clampResult2;
                            }

                            var104++;
                        }
                    }

                    double[] mixtureWeights = ((NeuroRotationModel$Work) var30).mixtureWeights;

                    int var81 = 5 * var75;
                    int var82 = 1 + var81;

                    double var88 = Math.exp(((double) var35[var82]) - negativeInfinity);
                    mixtureWeights[var75] = var88;

                    double var91 = ((NeuroRotationModel$Work) var30).mixtureWeights[var75];
                    var73 += var91;
                    var75++;
                }
            }

            int var62 = 5 * var58;
            int var63 = 1 + var62;

            double var65 = var35[var63];
            int var67 =
                    var65 != negativeInfinity
                            ? (!Double.isNaN(var65) && !Double.isNaN(negativeInfinity)
                                    ? Double.compare(var65, negativeInfinity)
                                    : -1)
                            : 0;
            if (var67 > 0) {
                int var70 = 5 * var58;
                int var71 = 1 + var70;

                negativeInfinity = var35[var71];
                var55 = var58;
            }

            var58++;
        }
    }

    public static int sampleCountBody(Object instance) {
        return ((NeuroRotationModel) instance).sampleCount;
    }

    public static float validationLossBody(Object instance) {
        return ((NeuroRotationModel) instance).validationLoss;
    }

    public static Object newWorkBody(Object instance) {
        ClassInitialization.ensureInitialized(NeuroRotationModel$Work.class);
        return new NeuroRotationModel$Work((NeuroRotationModel) instance);
    }

    public static void $vm$5b2ba0fc284c2d02(Object var0, Object var1) {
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
                                (Throwable) new IOException("в весах nan/inf"));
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

    public static boolean $vm$ce49ea8a0dd37ac3(float var0) {
        float var11 = -6.0F;
        int var12 =
                var0 != var11
                        ? (!Float.isNaN(var0) && !Float.isNaN(var11)
                                ? Float.compare(var0, var11)
                                : -1)
                        : 0;
        if (!(var12 > 0)) return false;
        int var14 =
                var0 != 3.0F
                        ? (!Float.isNaN(var0) && !Float.isNaN(3.0F) ? Float.compare(var0, 3.0F) : 1)
                        : 0;
        return var14 < 0;
    }

    public static void $vm$f7389da82394eaa8(
            Object var0, Object var1, int var2, int var3, int var4) {
        Object var17 = var0;
        Object var18 = var1;
        int var14 = var2;
        int var15 = var3;
        int var16 = var4;

        double var22 = var3 + var4;

        float var28 = (float) Math.sqrt(6.0 / var22);
        int var29 = 0;

        while (true) {
            int var30 = var15 * var16;
            if (var29 >= var30) {
                return;
            }

            float[] weights = ((NeuroRotationModel) var17).weights;
            int var32 = var14 + var29;

            float var38 = ((((Random) var18).nextFloat() * 2.0F) - 1.0F) * var28;
            weights[var32] = var38;
            var29++;
        }
    }
}
