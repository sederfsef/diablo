package diadlo.module.impl.combat.nightix.rotation;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

import java.util.stream.Stream;
import diadlo.module.impl.combat.nightix.rotation.AimMath.History;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class NeuroRotationTrainer {
    public static final int MIN_TRAINING_TICKS = 6000;
    public static final int DEFAULT_EPOCHS = 60;
    public static final int 字扎 = 500;
    private static final int HIDDEN_SIZE = 96;
    private static final int BATCH_SIZE = 256;
    private static final int 字扑 = 10;
    private static final int 字扒 = 200;
    private static final int 字打 = 10;
    private static final int MAX_EVALUATION_TICKS = 8000;
    private static final float INITIAL_LEARNING_RATE = 0.002F;
    private static final float MIN_LEARNING_RATE = 1.0E-4F;
    private static final float WEIGHT_DECAY = 1.0E-5F;
    private static final float 字托 = 5.0F;

    private NeuroRotationTrainer() {}

    static NeuroRotationTrainer.Samples build(List sequences, boolean mirror) {
        return (NeuroRotationTrainer.Samples) buildBody(sequences, mirror);
    }

    public static int countTransitions(List sequences) {
        return countTransitionsBody(sequences);
    }

    public static NeuroRotationModel train(
            List sequences,
            int epochs,
            int workers,
            long seed,
            BooleanSupplier cancelled,
            Consumer progress)
            throws InterruptedException {
        try {
            return (NeuroRotationModel)
                    $vm$0e7b794ed6696797(sequences, epochs, workers, seed, cancelled, progress);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    static void evaluate(NeuroRotationModel model, List sequences, long seed) {
        evaluateBody(model, sequences, seed);
    }

    // $VF: synthetic method
    private static Double lambda$run$0(
            boolean var0,
            float[] var1,
            int var2,
            int var3,
            int[] var4,
            NeuroRotationModel var5,
            NeuroRotationTrainer.Samples var6,
            NeuroRotationModel$Work var7)
            throws Exception {
        try {
            return (Double) $vm$6546d34071906c2c(var0, var1, var2, var3, var4, var5, var6, var7);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    // $VF: synthetic method
    private static Thread lambda$train$0(Runnable var0) {
        return (Thread) $vm$8312aa01991d72e4(var0);
    }

    // $VF: synthetic method
    private static ToIntFunction integerValueFunction() {
        return $vm$lambdaFactory$728();
    }

    // $VF: synthetic method
    private static ThreadFactory trainingThreadFactory() {
        return $vm$lambdaFactory$729();
    }

    // $VF: synthetic method
    private static Callable<Double> 碌蕹掇(
            boolean var0,
            float[] var1,
            int var2,
            int var3,
            int[] var4,
            NeuroRotationModel var5,
            NeuroRotationTrainer.Samples var6,
            NeuroRotationModel$Work var7) {
        return $vm$lambdaFactory$730(var0, var1, var2, var3, var4, var5, var6, var7);
    }

    public static Object buildBody(Object sequences, boolean mirror) {
        boolean var12 = mirror;
        int var14 = 0;
        Iterator var15 = ((List) sequences).iterator();

        while (true) {
            if (!var15.hasNext()) {
                Object var25 =
                        NeuroRotationTrainer.Samples.$vm$ac76629f0c2c347d(
                                sequences, mirror, var14, true);

                if (((NeuroRotationTrainer.Samples) var25).count < 100) {
                    var25 =
                            NeuroRotationTrainer.Samples.$vm$ac76629f0c2c347d(
                                    sequences, mirror, var14, false);
                }

                return var25;
            }

            Object var17 = var15.next();

            int var21 = ((List) var17).size() - 1;
            byte var22;
            if (var12) {
                var22 = 2;
            } else {
                var22 = 1;
            }

            int var23 = var21 * var22;
            var14 += var23;
        }
    }

    // $VF: Could not inline inconsistent finally blocks
    // Please report this to the Vineflower issue tracker, at
    // https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have
    // the rights to distribute it!)
    public static void evaluateBody(Object model, Object sequences, long seed) {
        try {
            Object var15 = model;
            Object var16 = sequences;
            ClassInitialization.ensureInitialized(ArrayList.class);
            ArrayList var17 = new ArrayList();
            ClassInitialization.ensureInitialized(ArrayList.class);
            ArrayList var18 = new ArrayList();
            int var19 = 0;

            while (true) {
                int var20 = ((List) var16).size();
                if (var19 >= var20) {
                    if (var17.isEmpty()) {
                        var17 = var18;
                    }

                    Object motionReplay = ((NeuroRotationModel) model).motionReplay;
                    NeuroMotionReplay motionReplay2 = NeuroMotionReplay.build(var18, seed);
                    ((NeuroRotationModel) model).motionReplay = motionReplay2;
                    ClassInitialization.ensureInitialized(NeuroRotationDriver.class);
                    ClassInitialization.ensureInitialized(Random.class);
                    Random random = new Random(seed);
                    NeuroRotationDriver neuroRotationDriver = new NeuroRotationDriver(random);

                    float[] var35 = new float[5];

                    float[] var37 = new float[2];
                    long var38 = 0L;
                    long var40 = 0L;
                    long var42 = 0L;
                    long var44 = 0L;
                    long var46 = 0L;
                    long var48 = 0L;
                    double var50 = 0.0;
                    double var52 = 0.0;

                    try {
                        Iterator var54 = var17.iterator();

                        while (true) {
                            if (!var54.hasNext()) {
                                break;
                            }

                            Object var56 = var54.next();
                            List var57 = (List) var56;

                            if (Long.compare(var38, 8000L) >= 0) {
                                break;
                            }

                            NeuroRotationDriver.resetBody(neuroRotationDriver);

                            Object var62 = var57.get((byte) 0);

                            float yawResult =
                                    NeuroRotationSample.yawBody((NeuroRotationSample) var62);

                            Object var66 = var57.get((byte) 0);

                            float pitchResult =
                                    NeuroRotationSample.pitchBody((NeuroRotationSample) var66);
                            int var69 = 1;

                            while (true) {
                                int var70 = var57.size();
                                if (var69 >= var70) {
                                    break;
                                }

                                if (Long.compare(var38, 8000L) >= 0) {
                                    break;
                                }

                                boolean var7;
                                NeuroRotationSample var77;
                                NeuroRotationSample var79;
                                boolean var98;
                                label219:
                                {
                                    int var75 = var69 - 1;
                                    Object var76 = var57.get(var75);
                                    var77 = (NeuroRotationSample) var76;
                                    Object var78 = var57.get(var69);
                                    var79 = (NeuroRotationSample) var78;

                                    float targetYawResult =
                                            NeuroRotationSample.targetYawBody(var79);
                                    var35[0] = targetYawResult;

                                    float targetPitchResult =
                                            NeuroRotationSample.targetPitchBody(var79);
                                    var35[1] = targetPitchResult;

                                    float sizeYawResult = NeuroRotationSample.sizeYawBody(var79);
                                    var35[2] = sizeYawResult;

                                    float sizePitchResult =
                                            NeuroRotationSample.sizePitchBody(var79);
                                    var35[3] = sizePitchResult;

                                    float distanceResult = NeuroRotationSample.distanceBody(var79);
                                    var35[4] = distanceResult;
                                    var7 = NeuroRotationSample.attackBody(var79);
                                    boolean var91 = var7;
                                    label171:
                                    if (!var91) {
                                        float distanceResult2 =
                                                NeuroRotationSample.distanceBody(var79);

                                        int var94 =
                                                distanceResult2 != 3.5F
                                                        ? (!Float.isNaN(distanceResult2)
                                                                        && !Float.isNaN(3.5F)
                                                                ? Float.compare(
                                                                        distanceResult2, 3.5F)
                                                                : 1)
                                                        : 0;
                                        if (var94 <= 0) {
                                            float cooldownResult =
                                                    NeuroRotationSample.cooldownBody(var77);

                                            int var97 =
                                                    cooldownResult != 0.72F
                                                            ? (!Float.isNaN(cooldownResult)
                                                                            && !Float.isNaN(0.72F)
                                                                    ? Float.compare(
                                                                            cooldownResult, 0.72F)
                                                                    : -1)
                                                            : 0;
                                            if (var97 >= 0) {
                                                break label171;
                                            }
                                        }

                                        var98 = false;
                                        break label219;
                                    }

                                    var98 = true;
                                }

                                float cooldownResult2 = NeuroRotationSample.cooldownBody(var77);
                                boolean groundResult = NeuroRotationSample.groundBody(var77);

                                NeuroRotationDriver.stepWithAttackStateBody(
                                        neuroRotationDriver,
                                        var15,
                                        yawResult,
                                        pitchResult,
                                        var35,
                                        cooldownResult2,
                                        groundResult,
                                        var7,
                                        var98,
                                        0.0F,
                                        var37);

                                float var103 = var37[0];
                                yawResult += var103;

                                float var105 = var37[1];
                                pitchResult += var105;

                                if (NeuroRotationSample.attackBody(var79)) {
                                    NeuroRotationDriver.onAttackBody(neuroRotationDriver);
                                }

                                var38 += 1L;

                                if (NeuroRotationDriver.usingReplayBody(neuroRotationDriver)) {
                                    var46 += 1L;
                                }

                                if (NeuroRotationDriver.runBody(neuroRotationDriver) == 1) {
                                    if (NeuroRotationDriver.usingReplayBody(neuroRotationDriver)) {
                                        var48 += 1L;
                                    }
                                }

                                float yawResult2 = NeuroRotationSample.yawBody(var79);
                                float pitchResult2 = NeuroRotationSample.pitchBody(var79);

                                if (AimMath.$vm$67066e45c330829d(var79, yawResult2, pitchResult2)) {
                                    var40 += 1L;
                                }

                                if (AimMath.$vm$67066e45c330829d(var79, yawResult, pitchResult)) {
                                    var42 += 1L;
                                }

                                float var128 = var37[0];

                                float var130 = var37[1];

                                if (AimMath.方夀(var128, var130)) {
                                    var44 += 1L;
                                }

                                float yawResult3 = NeuroRotationSample.yawBody(var79);
                                float yawResult4 = NeuroRotationSample.yawBody(var77);

                                double var138 = AimMath.wrapDegrees(yawResult3 - yawResult4);
                                float pitchResult3 = NeuroRotationSample.pitchBody(var79);
                                float pitchResult4 = NeuroRotationSample.pitchBody(var77);

                                double var143 = pitchResult3 - pitchResult4;
                                double var145 = Math.hypot(var138, var143);
                                var50 += var145;

                                double var149 = var37[0];

                                double var153 = var37[1];
                                double var155 = Math.hypot(var149, var153);
                                var52 += var155;
                                var69++;
                            }
                        }
                    } catch (Throwable failure) {
                        ((NeuroRotationModel) var15).motionReplay = motionReplay;
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }

                    ((NeuroRotationModel) var15).motionReplay = motionReplay;

                    if (Long.compare(var38, 0L) == 0) {
                        return;
                    }

                    float var161 = (float) var40;
                    float var162 = (float) var38;
                    float humanHitboxRate = var161 / var162;
                    ((NeuroRotationModel) var15).humanHitboxRate = humanHitboxRate;
                    float var164 = (float) var42;
                    float var165 = (float) var38;
                    float modelHitboxRate = var164 / var165;
                    ((NeuroRotationModel) var15).modelHitboxRate = modelHitboxRate;
                    double var167 = var38;

                    float humanMeanStep = (float) (var50 / var167);
                    ((NeuroRotationModel) var15).humanMeanStep = humanMeanStep;
                    double var172 = var38;

                    float modelMeanStep = (float) (var52 / var172);
                    ((NeuroRotationModel) var15).modelMeanStep = modelMeanStep;
                    float var177 = (float) var44;
                    float var178 = (float) var38;
                    float modelStationaryFraction = var177 / var178;
                    ((NeuroRotationModel) var15).modelStationaryFraction = modelStationaryFraction;
                    float var180 = (float) var46;
                    float var181 = (float) var38;
                    float replayFraction = var180 / var181;
                    ((NeuroRotationModel) var15).replayFraction = replayFraction;

                    int var185 = Long.compare(var48, 0L);
                    float meanReplayRun;
                    if (var185 == 0) {
                        meanReplayRun = 0.0F;
                    } else {
                        float var187 = (float) var46;
                        float var188 = (float) var48;
                        meanReplayRun = var187 / var188;
                    }

                    ((NeuroRotationModel) var15).meanReplayRun = meanReplayRun;
                    return;
                }

                ArrayList var26;
                label206:
                {
                    if (((List) var16).size() >= 5) {
                        if ((var19 % 5) == 4) {
                            var26 = var17;
                            break label206;
                        }
                    }

                    var26 = var18;
                }

                Object var27 = ((List) var16).get(var19);
                List var28 = (List) var27;
                var26.add(var28);
                var19++;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object $vm$6546d34071906c2c(
            boolean var0,
            Object var1,
            int var2,
            int var3,
            Object var4,
            Object var5,
            Object var6,
            Object var7)
            throws java.lang.Exception {
        boolean var17 = var0;
        boolean var18 = var0;
        Object var21 = var1;
        int var19 = var2;
        int var20 = var3;
        Object var22 = var4;
        Object var23 = var5;
        Object var24 = var6;
        Object var25 = var7;
        if (var18) {
            Arrays.fill((float[]) var1, 0.0F);
        }

        double var27;
        for (var27 = 0.0; var19 < var20; var19++) {
            int var29 = ((int[]) var22)[var19];
            float[] features = ((NeuroRotationTrainer.Samples) var24).features;

            int var32 = var29 * 29;
            float[] normalizedInput = ((NeuroRotationModel$Work) var25).normalizedInput;
            NeuroRotationModel.normalizeBody(var23, features, var32, normalizedInput);
            NeuroRotationModel.forwardBody(var23, var25);

            float var35 = ((NeuroRotationTrainer.Samples) var24).targetYaw[var29];

            float var37 = ((NeuroRotationTrainer.Samples) var24).targetPitch[var29];

            boolean var39 = ((NeuroRotationTrainer.Samples) var24).stationary[var29];

            double lossResult =
                    NeuroRotationModel.lossBody(var23, var25, var35, var37, var39, var17);
            var27 += lossResult;
            if (var18) {
                NeuroRotationModel.backwardBody(var23, var25, var21);
            }
        }

        return var27;
    }

    public static Object $vm$8312aa01991d72e4(Object var0) {
        ClassInitialization.ensureInitialized(Thread.class);

        Thread thread = new Thread((Runnable) var0, "Nightix-Neuro-Worker");

        thread.setDaemon(true);

        thread.setPriority((byte) 1);
        return thread;
    }

    public static int countTransitionsBody(Object sequences) {
        int var11 = 0;
        Iterator var12 = ((List) sequences).iterator();

        while (true) {
            if (!var12.hasNext()) {
                return var11;
            }

            Object var14 = var12.next();

            int var18 = ((List) var14).size() - 1;
            var11 += var18;
        }
    }

    // $VF: Could not inline inconsistent finally blocks
    // Please report this to the Vineflower issue tracker, at
    // https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have
    // the rights to distribute it!)
    public static Object $vm$0e7b794ed6696797(
            Object var0, int var1, int var2, long var3, Object var5, Object var6)
            throws java.lang.InterruptedException {
        try {
            try {
                int var16 = var1;
                Object var21 = var5;
                Object var22 = var6;

                Object buildResult = buildBody(var0, true);

                if (Array.getLength(((NeuroRotationTrainer.Samples) buildResult).trainingIndexes)
                        == 0) {
                    ClassInitialization.ensureInitialized(IllegalArgumentException.class);

                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                            (Throwable) new IllegalArgumentException("нет обучающих примеров"));
                } else {
                    NeuroRotationModel var32 =
                            NeuroRotationModel.create((byte) 29, (byte) 96, (byte) 96, var3);
                    NeuroRotationTrainer.Samples.$vm$0fa008030f528802(var32, buildResult);
                    int maxStillTicks = ((NeuroRotationTrainer.Samples) buildResult).maxStillTicks;
                    var32.maxStillTicks = maxStillTicks;

                    int sampleCount = ((NeuroRotationTrainer.Samples) buildResult).count / 2;
                    var32.sampleCount = sampleCount;

                    int length = Array.getLength(var32.weights);
                    float[] var39 = new float[length];
                    float[] var40 = new float[length];

                    float[] var43 = (float[]) ((Object) var32.weights.clone());
                    float positiveInfinity = Float.POSITIVE_INFINITY;
                    int var45 = 0;
                    int var46 = 0;
                    ClassInitialization.ensureInitialized(Random.class);
                    Random random = new Random(var3);

                    int[] var50 =
                            (int[])
                                    ((Object)
                                            ((NeuroRotationTrainer.Samples) buildResult)
                                                    .trainingIndexes.clone());

                    int var52 = Math.max((byte) 1, var2);
                    ThreadFactory var53 = trainingThreadFactory();
                    ExecutorService var54 = Executors.newFixedThreadPool(var52, var53);

                    try {
                        float[][] var55 = new float[var52][length];
                        NeuroRotationModel$Work[] var56 = new NeuroRotationModel$Work[var52];

                        for (int var57 = 0; var57 < var52; var57++) {
                            Object newWorkResult = NeuroRotationModel.newWorkBody(var32);
                            ((Object[]) var56)[var57] = newWorkResult;
                        }

                        Locale root = Locale.ROOT;

                        Object[] var62 = new Object[4];

                        Integer length2 =
                                Array.getLength(
                                        ((NeuroRotationTrainer.Samples) buildResult)
                                                .trainingIndexes);
                        var62[0] = length2;

                        Integer length3 =
                                Array.getLength(
                                        ((NeuroRotationTrainer.Samples) buildResult)
                                                .validationIndexes);
                        var62[1] = length3;

                        Integer var72 = length;
                        var62[2] = var72;

                        Integer var74 = var52;
                        var62[3] = var74;
                        String var75 =
                                String.format(
                                        root,
                                        "примеров %d (с зеркалом), проверочных %d, параметров %d, потоков %d",
                                        var62);
                        ((Consumer) var22).accept(var75);
                        int var76 = 0;

                        label229:
                        while (var76 < var16) {
                            $vm$8ece51c5f9c1fe63(var50, random);

                            double pi = Math.PI;
                            double var83 = var76;
                            double var85 = pi * var83;

                            double var89 = Math.max((byte) 1, var16);

                            double var93 = Math.cos(var85 / var89);

                            float var97 = (float) (1.0 + var93);
                            float var98 = 9.500001E-4F * var97;
                            float var99 = 1.0E-4F + var98;
                            double var100 = 0.0;
                            int var102 = 0;

                            while (true) {
                                int length4 = Array.getLength(var50);
                                if (var102 >= length4) {
                                    double length5 = Array.getLength(var50);
                                    double var215 = var100 / length5;

                                    int length6 =
                                            Array.getLength(
                                                    ((NeuroRotationTrainer.Samples) buildResult)
                                                            .validationIndexes);
                                    float var219;
                                    if (length6 == 0) {
                                        var219 = (float) var215;
                                    } else {
                                        int[] validationIndexes =
                                                ((NeuroRotationTrainer.Samples) buildResult)
                                                        .validationIndexes;

                                        int length7 =
                                                Array.getLength(
                                                        ((NeuroRotationTrainer.Samples) buildResult)
                                                                .validationIndexes);

                                        double var227 =
                                                $vm$3528ae5900cfd3fd(
                                                        var54,
                                                        var32,
                                                        buildResult,
                                                        validationIndexes,
                                                        (byte) 0,
                                                        length7,
                                                        var56,
                                                        var55,
                                                        false);

                                        double length8 =
                                                Array.getLength(
                                                        ((NeuroRotationTrainer.Samples) buildResult)
                                                                .validationIndexes);

                                        var219 = (float) (var227 / length8);
                                    }

                                    if (!Float.isFinite(var219)) {
                                        ClassInitialization.ensureInitialized(
                                                IllegalStateException.class);

                                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                                (Throwable)
                                                        new IllegalStateException(
                                                                "обучение разошлось (nan)"));
                                    }

                                    float var239 = positiveInfinity - 1.0E-4F;
                                    int var240 =
                                            var219 != var239
                                                    ? (!Float.isNaN(var219) && !Float.isNaN(var239)
                                                            ? Float.compare(var219, var239)
                                                            : 1)
                                                    : 0;
                                    boolean var241;
                                    var241 = var240 < 0;

                                    if (var241) {
                                        positiveInfinity = var219;

                                        System.arraycopy(
                                                var32.weights, (byte) 0, var43, (byte) 0, length);
                                        var45 = 0;
                                    } else {
                                        var45++;
                                    }

                                    label247:
                                    {
                                        if (var76 != 0) {
                                            if (((var76 + 1) % 5) != 0) {
                                                int var250 = var16 - 1;
                                                if (var76 != var250) {
                                                    break label247;
                                                }
                                            }
                                        }

                                        Locale root2 = Locale.ROOT;

                                        Object[] var254 = new Object[5];

                                        Integer var258 = var76 + 1;
                                        var254[0] = var258;

                                        Integer var260 = var16;
                                        var254[1] = var260;

                                        Double var262 = var215;
                                        var254[2] = var262;

                                        Float var264 = var219;
                                        var254[3] = var264;

                                        String var266;
                                        if (var241) {
                                            var266 = " · лучшая";
                                        } else {
                                            var266 = "";
                                        }

                                        var254[4] = var266;
                                        String var267 =
                                                String.format(
                                                        root2,
                                                        "эпоха %d/%d · обучение %.3f · проверка %.3f%s",
                                                        var254);
                                        ((Consumer) var22).accept(var267);
                                    }

                                    if (var45 >= 10) {
                                        int var270 = var76 + 1;

                                        int var274 = (var16 * 3) / 4;
                                        if (var270 >= var274) {
                                            int var276 = var76 + 1;

                                            String var278 =
                                                    Concatenation.join(
                                                            "проверочная ошибка не падает 10 эпох — остановка на эпохе ",
                                                            var276);
                                            ((Consumer) var22).accept(var278);
                                            break label229;
                                        }
                                    }

                                    var76++;
                                    break;
                                }

                                if (((BooleanSupplier) var21).getAsBoolean()) {
                                    ClassInitialization.ensureInitialized(
                                            NeuroRotationTrainer.Cancelled.class);

                                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                            (Throwable) new NeuroRotationTrainer.Cancelled());
                                }

                                int length9 = Array.getLength(var50);

                                int var108 = var102 + 256;
                                int var109 = Math.min(length9, var108);

                                double var111 =
                                        $vm$3528ae5900cfd3fd(
                                                var54,
                                                var32,
                                                buildResult,
                                                var50,
                                                var102,
                                                var109,
                                                var56,
                                                var55,
                                                true);
                                var100 += var111;

                                Object var114 = ((Object[]) var55)[0];

                                for (int var115 = 1; var115 < var52; var115++) {
                                    for (int var116 = 0; var116 < length; var116++) {
                                        float var119 = ((float[]) var114)[var116];

                                        float var122 =
                                                ((float[]) ((Object[]) var55)[var115])[var116];
                                        float var123 = var119 + var122;
                                        ((float[]) var114)[var116] = var123;
                                    }
                                }

                                float var126 = var109 - var102;
                                float var127 = 1.0F / var126;
                                double var128 = 0.0;

                                for (int var130 = 0; var130 < length; var130 += 1) {
                                    float var134 = ((float[]) var114)[var130] * var127;
                                    ((float[]) var114)[var130] = var134;
                                    float var135 = ((float[]) var114)[var130];
                                    float var136 = ((float[]) var114)[var130];

                                    double var138 = var135 * var136;
                                    var128 += var138;
                                }

                                int var142 =
                                        var128 != 25.0
                                                ? (!Double.isNaN(var128) && !Double.isNaN(25.0)
                                                        ? Double.compare(var128, 25.0)
                                                        : -1)
                                                : 0;
                                float var149;
                                if (var142 > 0) {
                                    double var145 = Math.sqrt(var128);

                                    var149 = (float) (5.0 / var145);
                                } else {
                                    var149 = 1.0F;
                                }

                                var46++;

                                double var153 = var46;

                                float var157 = (float) Math.pow(0.9, var153);
                                float var158 = 1.0F - var157;

                                double var162 = var46;

                                float var166 = (float) Math.pow(0.999, var162);
                                float var167 = 1.0F - var166;

                                for (int var168 = 0; var168 < length; var168 += 1) {
                                    float var170 = ((float[]) var114)[var168] * var149;

                                    float var173 = var32.weights[var168];
                                    float var174 = 1.0E-5F * var173;
                                    float var175 = var170 + var174;

                                    float var179 = var39[var168];
                                    float var180 = 0.9F * var179;

                                    float var182 = 0.1F * var175;
                                    float var183 = var180 + var182;
                                    var39[var168] = var183;

                                    float var187 = var40[var168];
                                    float var188 = 0.999F * var187;

                                    float var191 = (0.001F * var175) * var175;
                                    float var192 = var188 + var191;
                                    var40[var168] = var192;
                                    float[] weights = var32.weights;
                                    float var195 = weights[var168];

                                    float var198 = var39[var168] / var158;
                                    float var199 = var99 * var198;

                                    float var209 =
                                            ((float) Math.sqrt((double) (var40[var168] / var167)))
                                                    + 1.0E-8F;
                                    float var210 = var199 / var209;
                                    float var211 = var195 - var210;
                                    weights[var168] = var211;
                                }

                                var102 += 256;
                            }
                        }
                    } catch (Throwable failure) {
                        var54.shutdownNow();
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }

                    var54.shutdownNow();

                    float[] weights2 = var32.weights;

                    System.arraycopy(var43, (byte) 0, weights2, (byte) 0, length);
                    var32.validationLoss = positiveInfinity;
                    float humanStationaryFraction =
                            ((NeuroRotationTrainer.Samples) buildResult).stationaryFraction;
                    var32.humanStationaryFraction = humanStationaryFraction;
                    NeuroMotionReplay motionReplay = NeuroMotionReplay.build((List) var0, var3);
                    var32.motionReplay = motionReplay;

                    long var287 = var3 ^ 25214903917L;
                    evaluateBody(var32, var0, var287);
                    long createdMillis = System.currentTimeMillis();
                    var32.createdMillis = createdMillis;
                    return var32;
                }
            } catch (Throwable failure2) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static double $vm$3528ae5900cfd3fd(
            Object var0,
            Object var1,
            Object var2,
            Object var3,
            int var4,
            int var5,
            Object var6,
            Object var7,
            boolean var8) {
        try {
            try {
                Object var21 = var0;
                Object var22 = var1;
                Object var23 = var2;
                Object var24 = var3;
                int var18 = var4;
                Object var25 = var6;
                Object var26 = var7;
                boolean var20 = var8;
                int length = Array.getLength(var6);
                int var28 = var5 - var4;
                ClassInitialization.ensureInitialized(ArrayList.class);
                ArrayList var29 = new ArrayList(length);

                for (int var30 = 0; var30 < length; var30++) {
                    long var31 = var28;
                    long var33 = var30;
                    long var35 = var31 * var33;
                    long var37 = length;

                    int var41 = (int) (var35 / var37);
                    int var42 = var18 + var41;
                    long var43 = var28;

                    long var47 = var30 + 1;
                    long var49 = var43 * var47;
                    long var51 = length;

                    int var55 = (int) (var49 / var51);
                    int var56 = var18 + var55;
                    Object var57 = ((Object[]) var25)[var30];
                    Object var58 = ((Object[]) var26)[var30];
                    Callable var59 =
                            碌蕹掇(
                                    var20,
                                    (float[]) var58,
                                    var42,
                                    var56,
                                    (int[]) var24,
                                    (NeuroRotationModel) var22,
                                    (NeuroRotationTrainer.Samples) var23,
                                    (NeuroRotationModel$Work) var57);
                    var29.add(var59);
                }

                double var60 = 0.0;

                try {
                    List var62 = ((ExecutorService) var21).invokeAll(var29);
                    Iterator var63 = var62.iterator();

                    while (true) {
                        if (!var63.hasNext()) {
                            return var60;
                        }

                        Object var65 = var63.next();

                        Object var67 = ((Future) var65).get();

                        double var69 = (Double) var67;
                        var60 += var69;
                    }
                } catch (Throwable failure) {
                    if (failure instanceof ExecutionException) {
                        Throwable cause =
                                ((java.util.concurrent.ExecutionException) failure).getCause();
                        boolean var73 = cause instanceof RuntimeException;
                        if (var73) {
                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                    (Throwable) ((RuntimeException) cause));
                        } else {
                            ClassInitialization.ensureInitialized(IllegalStateException.class);

                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                    (Throwable) new IllegalStateException(cause));
                        }
                    } else {
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }
                }
            } catch (Throwable failure2) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$8ece51c5f9c1fe63(Object var0, Object var1) {
        try {
            Object var11 = var0;
            Object var12 = var1;
            int length = Array.getLength(var0);

            for (int var15 = length - 1; var15 > 0; var15 += -1) {
                int var17 = var15 + 1;
                int var18 = ((Random) var12).nextInt(var17);
                int var19 = ((int[]) var11)[var15];
                int var21 = ((int[]) var11)[var18];
                ((int[]) var11)[var15] = var21;
                ((int[]) var11)[var18] = var19;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static ToIntFunction $vm$access$129() {
        return integerValueFunction();
    }

    public static ToIntFunction $vm$lambdaFactory$728() {
        return NeuroRotationTrainer.RecoveredLambda728.INSTANCE;
    }

    public static ThreadFactory $vm$lambdaFactory$729() {
        return NeuroRotationTrainer.RecoveredLambda729.INSTANCE;
    }

    public static Callable<Double> $vm$lambdaFactory$730(
            boolean var0,
            float[] var1,
            int var2,
            int var3,
            int[] var4,
            NeuroRotationModel var5,
            NeuroRotationTrainer.Samples var6,
            NeuroRotationModel$Work var7) {
        return new NeuroRotationTrainer.RecoveredLambda730(
                var0, var1, var2, var3, var4, var5, var6, var7);
    }

    public static Thread $vm$access$1091(Runnable var0) {
        return lambda$train$0(var0);
    }

    public static Double $vm$access$1092(
            boolean var0,
            float[] var1,
            int var2,
            int var3,
            int[] var4,
            NeuroRotationModel var5,
            NeuroRotationTrainer.Samples var6,
            NeuroRotationModel$Work var7) {
        try {
            return lambda$run$0(var0, var1, var2, var3, var4, var5, var6, var7);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static final class Cancelled extends RuntimeException {
        public Cancelled() {
            super("обучение остановлено");
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda728 implements ToIntFunction {
        public static final NeuroRotationTrainer.RecoveredLambda728 INSTANCE =
                new NeuroRotationTrainer.RecoveredLambda728();

        @Override
        public int applyAsInt(Object var1) {
            return (Integer) var1;
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda729 implements ThreadFactory {
        public static final NeuroRotationTrainer.RecoveredLambda729 INSTANCE =
                new NeuroRotationTrainer.RecoveredLambda729();

        @Override
        public Thread newThread(Runnable var1) {
            return NeuroRotationTrainer.$vm$access$1091(var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda730 implements Callable {
        private final boolean capture0;
        private final float[] capture1;
        private final int capture2;
        private final int capture3;
        private final int[] capture4;
        private final NeuroRotationModel capture5;
        private final NeuroRotationTrainer.Samples capture6;
        private final NeuroRotationModel$Work capture7;

        public RecoveredLambda730(
                boolean var1,
                float[] var2,
                int var3,
                int var4,
                int[] var5,
                NeuroRotationModel var6,
                NeuroRotationTrainer.Samples var7,
                NeuroRotationModel$Work var8) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var4;
            this.capture4 = var5;
            this.capture5 = var6;
            this.capture6 = var7;
            this.capture7 = var8;
        }

        @Override
        public Object call() {
            return NeuroRotationTrainer.$vm$access$1092(
                    this.capture0,
                    this.capture1,
                    this.capture2,
                    this.capture3,
                    this.capture4,
                    this.capture5,
                    this.capture6,
                    this.capture7);
        }
    }

    public static final class Samples {
        float[] features;
        float[] targetYaw;
        float[] targetPitch;
        boolean[] stationary;
        int[] trainingIndexes;
        int[] validationIndexes;
        int count;
        int maxStillTicks;
        float stationaryFraction;

        Samples() {
            this.maxStillTicks = 12;
        }

        public static void $vm$0fa008030f528802(Object var0, Object var1) {
            try {
                Object var11 = var0;
                Object var12 = var1;

                int length = Array.getLength(((NeuroRotationTrainer.Samples) var1).trainingIndexes);
                byte var15 = 29;
                double[] var16 = new double[var15];
                double[] var17 = new double[var15];
                int[] trainingIndexes = ((NeuroRotationTrainer.Samples) var1).trainingIndexes;
                int length2 = Array.getLength(trainingIndexes);

                for (int var20 = 0; var20 < length2; var20++) {
                    int var21 = trainingIndexes[var20];

                    for (int var22 = 0; var22 < var15; var22++) {
                        float[] features = ((NeuroRotationTrainer.Samples) var12).features;

                        int var25 = (var21 * var15) + var22;

                        double var27 = features[var25];

                        double var33 = var16[var22] + var27;
                        var16[var22] = var33;
                        double var37 = var17[var22];
                        double var41 = var27 * var27;
                        double var43 = var37 + var41;
                        var17[var22] = var43;
                    }
                }

                for (int var45 = 0; var45 < var15; var45++) {
                    double var46 = var16[var45];
                    double var48 = length;
                    double var50 = var46 / var48;

                    double var54 = var17[var45];
                    double var56 = length;
                    double var58 = var54 / var56;
                    double var62 = var50 * var50;
                    double var64 = var58 - var62;
                    double var66 = Math.max(0.0, var64);
                    float[] featureMean = ((NeuroRotationModel) var11).featureMean;
                    float var69 = (float) var50;
                    featureMean[var45] = var69;
                    float[] featureInverseStd = ((NeuroRotationModel) var11).featureInverseStd;

                    int var73 =
                            var66 != 1.0E-10
                                    ? (!Double.isNaN(var66) && !Double.isNaN(1.0E-10)
                                            ? Double.compare(var66, 1.0E-10)
                                            : 1)
                                    : 0;
                    float var74;
                    if (var73 < 0) {
                        var74 = 1.0F;
                    } else {
                        double var77 = Math.sqrt(var66);

                        var74 = (float) (1.0 / var77);
                    }

                    featureInverseStd[var45] = var74;
                }
            } catch (Throwable recoveredFailure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
            }
        }

        public static Object $vm$ac76629f0c2c347d(
                Object var0, boolean var1, int var2, boolean var3) {
            try {
                boolean var13 = var1;
                boolean var15 = var3;
                ClassInitialization.ensureInitialized(NeuroRotationTrainer.Samples.class);
                NeuroRotationTrainer.Samples samples = new NeuroRotationTrainer.Samples();

                int var19 = var2 * 29;
                float[] features = new float[var19];
                samples.features = features;
                float[] targetYaw = new float[var2];
                samples.targetYaw = targetYaw;
                float[] targetPitch = new float[var2];
                samples.targetPitch = targetPitch;
                boolean[] stationary = new boolean[var2];
                samples.stationary = stationary;
                boolean[] var24 = new boolean[var2];
                ClassInitialization.ensureInitialized(ArrayList.class);
                ArrayList var25 = new ArrayList();

                float[] var27 = new float[29];
                int var28 = 0;
                int var29 = 0;
                long var30 = 0L;
                Iterator var32 = ((List) var0).iterator();

                while (true) {
                    if (!var32.hasNext()) {
                        int var124 = 0;
                        int var125 = 0;

                        while (true) {
                            int count = samples.count;
                            if (var125 >= count) {
                                if (var124 == 0) {
                                    if (samples.count >= 10) {
                                        int count2 = samples.count;

                                        int var133 = samples.count / 10;
                                        int var134 = count2 - var133;

                                        while (true) {
                                            int count3 = samples.count;
                                            if (var134 >= count3) {
                                                var124 = samples.count / 10;
                                                break;
                                            }

                                            var24[var134] = true;
                                            var134 += 1;
                                        }
                                    }
                                }

                                int var141 = samples.count - var124;
                                int[] trainingIndexes = new int[var141];
                                samples.trainingIndexes = trainingIndexes;
                                int[] validationIndexes = new int[var124];
                                samples.validationIndexes = validationIndexes;
                                int var144 = 0;
                                int var145 = 0;
                                int var146 = 0;

                                while (true) {
                                    int count4 = samples.count;
                                    if (var144 >= count4) {
                                        if (!var25.isEmpty()) {
                                            Stream var154 = var25.stream();
                                            ToIntFunction var155 =
                                                    NeuroRotationTrainer.$vm$access$129();

                                            int[] var158 =
                                                    var154.mapToInt(var155).sorted().toArray();

                                            int var164 = Array.getLength(var158) - 1;

                                            int var173 =
                                                    (int)
                                                            (((double) Array.getLength(var158))
                                                                    * 0.95);
                                            int var174 = Math.min(var164, var173);

                                            int var177 = var158[var174] + 1;
                                            int var178 = Math.min((byte) 8, var177);
                                            int maxStillTicks = Math.max((byte) 2, var178);
                                            samples.maxStillTicks = maxStillTicks;
                                        } else {
                                            samples.maxStillTicks = 4;
                                        }

                                        float stationaryFraction;
                                        if (var29 == 0) {
                                            stationaryFraction = 0.0F;
                                        } else {
                                            float var182 = var28;
                                            float var183 = var29;
                                            stationaryFraction = var182 / var183;
                                        }

                                        samples.stationaryFraction = stationaryFraction;
                                        return samples;
                                    }

                                    if (var24[var144]) {
                                        int[] validationIndexes2 = samples.validationIndexes;
                                        int var150 = var146;
                                        var146 += 1;
                                        validationIndexes2[var150] = var144;
                                    } else {
                                        int[] trainingIndexes2 = samples.trainingIndexes;
                                        int var152 = var145;
                                        var145 += 1;
                                        trainingIndexes2[var152] = var144;
                                    }

                                    var144 += 1;
                                }
                            }

                            if (var24[var125]) {
                                var124++;
                            }

                            var125++;
                        }
                    }

                    Object var34 = var32.next();
                    List var35 = (List) var34;
                    int var36 = 0;

                    while (true) {
                        byte var37;
                        if (var13) {
                            var37 = 2;
                        } else {
                            var37 = 1;
                        }

                        if (var36 >= var37) {
                            long var122 = var35.size();
                            var30 += var122;
                            break;
                        }

                        ClassInitialization.ensureInitialized(History.class);
                        History history = new History();
                        Object var41;
                        if (var36 == 0) {
                            Object var40 = var35.get((byte) 0);
                            var41 = (NeuroRotationSample) var40;
                        } else {
                            Object var43 = var35.get((byte) 0);

                            var41 = NeuroRotationSample.mirroredBody((NeuroRotationSample) var43);
                        }

                        float targetYawResult = NeuroRotationSample.targetYawBody(var41);
                        float targetPitchResult = NeuroRotationSample.targetPitchBody(var41);
                        History.seedBody(history, targetYawResult, targetPitchResult);
                        int var47 = 0;
                        int var48 = 1;

                        while (true) {
                            int var49 = var35.size();
                            if (var48 >= var49) {
                                if (var36 == 0 && var47 > 0) {
                                    Integer var120 = var47;
                                    var25.add(var120);
                                }

                                var36++;
                                break;
                            }

                            Object var51;
                            if (var36 == 0) {
                                Object var50 = var35.get(var48);
                                var51 = (NeuroRotationSample) var50;
                            } else {
                                Object var52 = var35.get(var48);

                                var51 =
                                        NeuroRotationSample.mirroredBody(
                                                (NeuroRotationSample) var52);
                            }

                            float var66;
                            float var69;
                            label140:
                            {
                                float yawResult = NeuroRotationSample.yawBody(var41);
                                float pitchResult = NeuroRotationSample.pitchBody(var41);
                                float targetYawResult2 = NeuroRotationSample.targetYawBody(var51);
                                float targetPitchResult2 =
                                        NeuroRotationSample.targetPitchBody(var51);
                                float sizeYawResult = NeuroRotationSample.sizeYawBody(var51);
                                float sizePitchResult = NeuroRotationSample.sizePitchBody(var51);
                                float distanceResult = NeuroRotationSample.distanceBody(var51);
                                float cooldownResult = NeuroRotationSample.cooldownBody(var41);
                                boolean groundResult = NeuroRotationSample.groundBody(var41);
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
                                float yawResult2 = NeuroRotationSample.yawBody(var51);
                                float yawResult3 = NeuroRotationSample.yawBody(var41);

                                var66 = AimMath.wrapDegrees(yawResult2 - yawResult3);
                                float pitchResult2 = NeuroRotationSample.pitchBody(var51);
                                float pitchResult3 = NeuroRotationSample.pitchBody(var41);
                                var69 = pitchResult2 - pitchResult3;
                                float targetYawResult3 = NeuroRotationSample.targetYawBody(var51);
                                float yawResult4 = NeuroRotationSample.yawBody(var41);

                                float var73 = AimMath.wrapDegrees(targetYawResult3 - yawResult4);
                                float targetPitchResult3 =
                                        NeuroRotationSample.targetPitchBody(var51);
                                float pitchResult4 = NeuroRotationSample.pitchBody(var41);
                                float var76 = targetPitchResult3 - pitchResult4;
                                if (var15) {
                                    float sizeYawResult2 = NeuroRotationSample.sizeYawBody(var51);
                                    float sizePitchResult2 =
                                            NeuroRotationSample.sizePitchBody(var51);

                                    if (!AimMath.方壿(
                                            var73,
                                            var76,
                                            var66,
                                            var69,
                                            sizeYawResult2,
                                            sizePitchResult2)) {
                                        if (var36 == 0 && var47 > 0) {
                                            Integer var116 = var47;
                                            var25.add(var116);
                                            var47 = 0;
                                        }
                                        break label140;
                                    }
                                }

                                int count5 = samples.count;

                                int count6 = count5 + 1;
                                samples.count = count6;

                                float[] features2 = samples.features;

                                int var89 = count5 * 29;

                                System.arraycopy(var27, (byte) 0, features2, var89, (byte) 29);
                                float[] targetYaw2 = samples.targetYaw;
                                float var92 = AimMath.asinhScaled(var66);
                                targetYaw2[count5] = var92;
                                float[] targetPitch2 = samples.targetPitch;
                                float var94 = AimMath.asinhScaled(var69);
                                targetPitch2[count5] = var94;
                                boolean[] stationary2 = samples.stationary;
                                boolean var96 = AimMath.方夀(var66, var69);
                                stationary2[count5] = var96;
                                long var97 = var48;

                                int var111 = Long.compare(((var30 + var97) / 200L) % 10L, 9L);
                                boolean var112;
                                var112 = var111 == 0;

                                var24[count5] = var112;
                                if (var36 == 0) {
                                    var29++;

                                    if (samples.stationary[count5]) {
                                        var47++;
                                        var28++;
                                    } else if (var47 > 0) {
                                        Integer var115 = var47;
                                        var25.add(var115);
                                        var47 = 0;
                                    }
                                }
                            }

                            float targetYawResult4 = NeuroRotationSample.targetYawBody(var51);
                            float targetPitchResult4 = NeuroRotationSample.targetPitchBody(var51);
                            History.$vm$3779a36cbcd6473d(
                                    history, var66, var69, targetYawResult4, targetPitchResult4);

                            if (NeuroRotationSample.attackBody(var51)) {
                                History.$vm$11908d717909e736(history);
                            }

                            var41 = var51;
                            var48++;
                        }
                    }
                }
            } catch (Throwable recoveredFailure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
            }
        }
    }
}
