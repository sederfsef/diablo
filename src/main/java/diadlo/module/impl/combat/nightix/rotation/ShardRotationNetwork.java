package diadlo.module.impl.combat.nightix.rotation;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.Random;

import org.slf4j.LoggerFactory;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class ShardRotationNetwork {
    static final String RESOURCE_PATH = "/assets/nightix/shard/brain.bin";
    static final int FEATURE_COUNT = 15;
    static final float YAW_SCALE = 10.0F;
    static final float PITCH_SCALE = 5.0F;
    private static final int FILE_MAGIC = 1314411330;
    private static final int FILE_VERSION = 1;
    private static final float MIN_LOG_SIGMA = -6.0F;
    private static final float MAX_LOG_SIGMA = 3.0F;
    final int projectionSize;
    final int hiddenSize;
    final int mixtureCount;
    private final float[] projectionWeights;
    private final float[] projectionBias;
    private final float[] recurrentInputWeights;
    private final float[] recurrentHiddenWeights;
    private final float[] recurrentInputBias;
    private final float[] recurrentHiddenBias;
    private final float[] outputWeights;
    private final float[] outputBias;
    private static Object bundledNetwork;
    private static boolean bundledLoadAttempted;

    private ShardRotationNetwork(int var1, int var2, int var3) {
        this.projectionSize = var1;
        this.hiddenSize = var2;
        this.mixtureCount = var3;

        int var17 = var1 * 15;

        this.projectionWeights = (new float[var17]);

        this.projectionBias = (new float[var1]);

        int var22 = (3 * var2) * var1;

        this.recurrentInputWeights = (new float[var22]);

        int var26 = (3 * var2) * var2;

        this.recurrentHiddenWeights = (new float[var26]);

        int var29 = 3 * var2;

        this.recurrentInputBias = (new float[var29]);

        int var32 = 3 * var2;

        this.recurrentHiddenBias = (new float[var32]);

        int var36 = outputsBody(this) * var2;

        this.outputWeights = (new float[var36]);
        int outputsResult = outputsBody(this);

        this.outputBias = (new float[outputsResult]);
    }

    public int outputs() {
        return outputsBody(this);
    }

    static synchronized ShardRotationNetwork bundled() {
        return (ShardRotationNetwork) bundledBody();
    }

    static ShardRotationNetwork read(InputStream input) throws IOException {
        try {
            return (ShardRotationNetwork) $vm$1c133d34c9d91568(input);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    ShardRotationNetwork$State newState() {
        return (ShardRotationNetwork$State) newStateBody(this);
    }

    public void step(ShardRotationNetwork$State state, float[] features) {
        stepBody(this, state, features);
    }

    public void sample(
            ShardRotationNetwork$State state, Random random, float temperature, float[] output) {
        sampleBody(this, state, random, temperature, output);
    }

    public static Object bundledBody() {
        try {
            if (!bundledLoadAttempted) {
                bundledLoadAttempted = true;

                try {
                    InputStream resourceAsStream =
                            ShardRotationNetwork.class.getResourceAsStream(
                                    "/assets/nightix/shard/brain.bin");

                    try {
                        if (resourceAsStream == null) {
                            ClassInitialization.ensureInitialized(IOException.class);

                            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                    (Throwable)
                                            new IOException(
                                                    "нет ресурса /assets/nightix/shard/brain.bin"));
                        }

                        Object bundledNetwork2 = $vm$1c133d34c9d91568(resourceAsStream);
                        bundledNetwork = bundledNetwork2;
                    } catch (Throwable failure) {
                        if (resourceAsStream != null) {
                            try {
                                resourceAsStream.close();
                            } catch (Throwable failure2) {
                                failure.addSuppressed(failure2);
                            }
                        }

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }

                    if (resourceAsStream != null) {
                        resourceAsStream.close();
                    }
                } catch (Throwable failure3) {
                    if (failure3 instanceof RuntimeException || failure3 instanceof IOException) {
                        java.lang.Exception var26 = (java.lang.Exception) failure3;

                        LoggerFactory.getLogger("nightix/shard")
                                .error("Shard: веса сети не загрузились", var26);
                    } else {
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
                    }
                }
            }

            return bundledNetwork;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object newStateBody(Object instance) {
        ClassInitialization.ensureInitialized(ShardRotationNetwork$State.class);
        return new ShardRotationNetwork$State((ShardRotationNetwork) instance);
    }

    public static int outputsBody(Object instance) {
        int mixtureCount = ((ShardRotationNetwork) instance).mixtureCount;
        int var14 = 5 * mixtureCount;
        return 1 + var14;
    }

    public static Object $vm$1c133d34c9d91568(Object var0) throws java.io.IOException {
        try {
            try {
                ClassInitialization.ensureInitialized(DataInputStream.class);
                ClassInitialization.ensureInitialized(BufferedInputStream.class);
                BufferedInputStream bufferedInputStream =
                        new BufferedInputStream((InputStream) var0);
                DataInputStream dataInputStream = new DataInputStream(bufferedInputStream);

                if (dataInputStream.readInt() != 1314411330) {
                    ClassInitialization.ensureInitialized(IOException.class);

                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                            (Throwable) new IOException("не файл весов Shard"));
                } else {
                    if (dataInputStream.readInt() != 1) {
                        ClassInitialization.ensureInitialized(IOException.class);

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                (Throwable) new IOException("неизвестная версия весов Shard"));
                    } else {
                        int var21 = dataInputStream.readInt();
                        int var22 = dataInputStream.readInt();
                        int var23 = dataInputStream.readInt();
                        int var24 = dataInputStream.readInt();

                        if (var21 == 15) {
                            if (var22 >= 1) {
                                if (var22 <= 1024) {
                                    if (var23 >= 1) {
                                        if (var23 <= 1024) {
                                            if (var24 >= 1) {
                                                if (var24 <= 32) {
                                                    ClassInitialization.ensureInitialized(
                                                            ShardRotationNetwork.class);
                                                    ShardRotationNetwork shardRotationNetwork =
                                                            new ShardRotationNetwork(
                                                                    var22, var23, var24);

                                                    float[][] var40 = new float[8][];

                                                    float[] projectionWeights =
                                                            shardRotationNetwork.projectionWeights;
                                                    ((Object[]) var40)[0] = projectionWeights;

                                                    float[] projectionBias =
                                                            shardRotationNetwork.projectionBias;
                                                    ((Object[]) var40)[1] = projectionBias;

                                                    float[] recurrentInputWeights =
                                                            shardRotationNetwork
                                                                    .recurrentInputWeights;
                                                    ((Object[]) var40)[2] = recurrentInputWeights;

                                                    float[] recurrentHiddenWeights =
                                                            shardRotationNetwork
                                                                    .recurrentHiddenWeights;
                                                    ((Object[]) var40)[3] = recurrentHiddenWeights;

                                                    float[] recurrentInputBias =
                                                            shardRotationNetwork.recurrentInputBias;
                                                    ((Object[]) var40)[4] = recurrentInputBias;

                                                    float[] recurrentHiddenBias =
                                                            shardRotationNetwork
                                                                    .recurrentHiddenBias;
                                                    ((Object[]) var40)[5] = recurrentHiddenBias;

                                                    float[] outputWeights =
                                                            shardRotationNetwork.outputWeights;
                                                    ((Object[]) var40)[6] = outputWeights;

                                                    float[] outputBias =
                                                            shardRotationNetwork.outputBias;
                                                    ((Object[]) var40)[7] = outputBias;
                                                    int length = Array.getLength(var40);

                                                    for (int var58 = 0; var58 < length; var58++) {
                                                        Object var59 = ((Object[]) var40)[var58];
                                                        int var60 = 0;

                                                        while (true) {
                                                            int length2 = Array.getLength(var59);
                                                            if (var60 >= length2) {
                                                                break;
                                                            }

                                                            float var62 =
                                                                    dataInputStream.readFloat();

                                                            if (!Float.isFinite(var62)) {
                                                                ClassInitialization
                                                                        .ensureInitialized(
                                                                                IOException.class);

                                                                throw diadlo.module.impl.combat.nightix.recovery
                                                                        .ReferenceConversions
                                                                        .rethrow(
                                                                                (Throwable)
                                                                                        new IOException(
                                                                                                "нечисловой вес"));
                                                            }

                                                            ((float[]) var59)[var60] = var62;
                                                            var60++;
                                                        }
                                                    }

                                                    if (dataInputStream.read() != -1) {
                                                        ClassInitialization.ensureInitialized(
                                                                IOException.class);

                                                        throw diadlo.module.impl.combat.nightix.recovery
                                                                .ReferenceConversions.rethrow(
                                                                (Throwable)
                                                                        new IOException(
                                                                                "лишние байты в весах Shard"));
                                                    }

                                                    return shardRotationNetwork;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ClassInitialization.ensureInitialized(IOException.class);

                        String var36 =
                                Concatenation.join(
                                        "размеры сети не те: ",
                                        var21,
                                        "/",
                                        var22,
                                        "/",
                                        var23,
                                        "/",
                                        var24);

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(
                                (Throwable) new IOException(var36));
                    }
                }
            } catch (Throwable failure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void sampleBody(
            Object instance, Object state, Object random, float temperature, Object output) {
        Object var15 = instance;
        float var14 = temperature;
        float[] output2 = ((ShardRotationNetwork$State) state).output;
        float var20 = ((Random) random).nextFloat();

        float var23 = $vm$5c8ba85a1ce55db2(output2[0]);
        int var24 =
                var20 != var23
                        ? (!Float.isNaN(var20) && !Float.isNaN(var23)
                                ? Float.compare(var20, var23)
                                : 1)
                        : 0;
        if (var24 < 0) {
            ((float[]) output)[1] = 0.0F;
            ((float[]) output)[0] = 0.0F;
        } else {
            float negativeInfinity = Float.NEGATIVE_INFINITY;
            int var31 = 0;

            while (true) {
                int mixtureCount = ((ShardRotationNetwork) var15).mixtureCount;
                if (var31 >= mixtureCount) {
                    float var39 = 0.0F;
                    int var40 = 0;

                    while (true) {
                        int mixtureCount2 = ((ShardRotationNetwork) var15).mixtureCount;
                        if (var40 >= mixtureCount2) {
                            float var55 = ((Random) random).nextFloat() * var39;

                            int var58 = ((ShardRotationNetwork) var15).mixtureCount - 1;
                            int var59 = 0;

                            while (true) {
                                int mixtureCount3 = ((ShardRotationNetwork) var15).mixtureCount;
                                if (var59 >= mixtureCount3) {
                                    break;
                                }

                                int var63 = 5 * var59;
                                int var64 = 1 + var63;

                                float var72 =
                                        (float)
                                                Math.exp(
                                                        (double)
                                                                ((output2[var64] / var14)
                                                                        - negativeInfinity));
                                var55 -= var72;

                                int var74 =
                                        var55 != 0.0F
                                                ? (!Float.isNaN(var55) && !Float.isNaN(0.0F)
                                                        ? Float.compare(var55, 0.0F)
                                                        : 1)
                                                : 0;
                                if (var74 <= 0) {
                                    var58 = var59;
                                    break;
                                }

                                var59++;
                            }

                            int var77 = 5 * var58;
                            int var78 = 1 + var77;

                            int var80 = var78 + 3;
                            float var81 = output2[var80];
                            float var82 = -6.0F;

                            float var90 =
                                    ((float)
                                                    Math.exp(
                                                            (double)
                                                                    $vm$3e4bad4e00ee42a3(
                                                                            var81, var82, 3.0F)))
                                            * var14;

                            int var92 = var78 + 4;
                            float var93 = output2[var92];
                            float var94 = -6.0F;

                            float var102 =
                                    ((float)
                                                    Math.exp(
                                                            (double)
                                                                    $vm$3e4bad4e00ee42a3(
                                                                            var93, var94, 3.0F)))
                                            * var14;

                            int var105 = var78 + 1;
                            float var106 = output2[var105];

                            float var109 = (float) ((Random) random).nextGaussian();
                            float var110 = var90 * var109;

                            float var113 = (var106 + var110) * 10.0F;
                            ((float[]) output)[0] = var113;

                            int var116 = var78 + 2;
                            float var117 = output2[var116];

                            float var120 = (float) ((Random) random).nextGaussian();
                            float var121 = var102 * var120;

                            float var124 = (var117 + var121) * 5.0F;
                            ((float[]) output)[1] = var124;
                            return;
                        }

                        int var44 = 5 * var40;
                        int var45 = 1 + var44;

                        float var53 =
                                (float)
                                        Math.exp(
                                                (double)
                                                        ((output2[var45] / var14)
                                                                - negativeInfinity));
                        var39 += var53;
                        var40++;
                    }
                }

                int var35 = 5 * var31;
                int var36 = 1 + var35;

                float var38 = output2[var36] / var14;
                negativeInfinity = Math.max(negativeInfinity, var38);
                var31++;
            }
        }
    }

    public static void stepBody(Object instance, Object state, Object features) {
        Object var12 = instance;
        Object var13 = state;
        Object var14 = features;
        int var15 = 0;

        while (true) {
            int projectionSize = ((ShardRotationNetwork) var12).projectionSize;
            if (var15 >= projectionSize) {
                int var34 = 0;

                label59:
                while (true) {
                    int hiddenSize = ((ShardRotationNetwork) var12).hiddenSize;
                    int var37 = 3 * hiddenSize;
                    if (var34 >= var37) {
                        int var64 = 0;

                        while (true) {
                            int hiddenSize2 = ((ShardRotationNetwork) var12).hiddenSize;
                            if (var64 >= hiddenSize2) {
                                float[] var110 =
                                        ShardRotationNetwork$State.$vm$access$81(
                                                (ShardRotationNetwork$State) var13);

                                float[] hidden = ((ShardRotationNetwork$State) var13).hidden;

                                int hiddenSize3 = ((ShardRotationNetwork) var12).hiddenSize;
                                System.arraycopy(var110, (byte) 0, hidden, (byte) 0, hiddenSize3);
                                int var115 = 0;

                                while (true) {
                                    int outputsResult = outputsBody(var12);
                                    if (var115 >= outputsResult) {
                                        return;
                                    }

                                    float var118 =
                                            ((ShardRotationNetwork) var12).outputBias[var115];
                                    int var119 = 0;

                                    while (true) {
                                        int hiddenSize4 = ((ShardRotationNetwork) var12).hiddenSize;
                                        if (var119 >= hiddenSize4) {
                                            float[] output =
                                                    ((ShardRotationNetwork$State) var13).output;
                                            output[var115] = var118;
                                            var115++;
                                            break;
                                        }

                                        float[] outputWeights =
                                                ((ShardRotationNetwork) var12).outputWeights;
                                        int hiddenSize5 = ((ShardRotationNetwork) var12).hiddenSize;

                                        int var124 = (var115 * hiddenSize5) + var119;
                                        float var125 = outputWeights[var124];

                                        float var127 =
                                                ((ShardRotationNetwork$State) var13).hidden[var119];
                                        float var128 = var125 * var127;
                                        var118 += var128;
                                        var119++;
                                    }
                                }
                            }

                            float var67 =
                                    ShardRotationNetwork$State.$vm$access$79(
                                            (ShardRotationNetwork$State) var13)[var64];

                            float var69 =
                                    ShardRotationNetwork$State.$vm$access$80(
                                            (ShardRotationNetwork$State) var13)[var64];

                            float var71 = $vm$5c8ba85a1ce55db2(var67 + var69);
                            float[] var72 =
                                    ShardRotationNetwork$State.$vm$access$79(
                                            (ShardRotationNetwork$State) var13);

                            int var74 = ((ShardRotationNetwork) var12).hiddenSize + var64;
                            float var75 = var72[var74];
                            float[] var76 =
                                    ShardRotationNetwork$State.$vm$access$80(
                                            (ShardRotationNetwork$State) var13);

                            int var78 = ((ShardRotationNetwork) var12).hiddenSize + var64;
                            float var79 = var76[var78];

                            float var81 = $vm$5c8ba85a1ce55db2(var75 + var79);
                            float[] var82 =
                                    ShardRotationNetwork$State.$vm$access$79(
                                            (ShardRotationNetwork$State) var13);

                            int hiddenSize6 = ((ShardRotationNetwork) var12).hiddenSize;

                            int var86 = (2 * hiddenSize6) + var64;
                            float var87 = var82[var86];
                            float[] var88 =
                                    ShardRotationNetwork$State.$vm$access$80(
                                            (ShardRotationNetwork$State) var13);

                            int hiddenSize7 = ((ShardRotationNetwork) var12).hiddenSize;

                            int var92 = (2 * hiddenSize7) + var64;
                            float var93 = var88[var92];
                            float var94 = var71 * var93;

                            float var100 = (float) Math.tanh((double) (var87 + var94));
                            float[] var101 =
                                    ShardRotationNetwork$State.$vm$access$81(
                                            (ShardRotationNetwork$State) var13);

                            float var104 = (1.0F - var81) * var100;

                            float var107 = ((ShardRotationNetwork$State) var13).hidden[var64];
                            float var108 = var81 * var107;
                            float var109 = var104 + var108;
                            var101[var64] = var109;
                            var64++;
                        }
                    }

                    float var39 = ((ShardRotationNetwork) var12).recurrentInputBias[var34];

                    float var41 = ((ShardRotationNetwork) var12).recurrentHiddenBias[var34];
                    int var42 = 0;

                    while (true) {
                        int projectionSize2 = ((ShardRotationNetwork) var12).projectionSize;
                        if (var42 >= projectionSize2) {
                            int var52 = 0;

                            while (true) {
                                int hiddenSize8 = ((ShardRotationNetwork) var12).hiddenSize;
                                if (var52 >= hiddenSize8) {
                                    float[] var62 =
                                            ShardRotationNetwork$State.$vm$access$79(
                                                    (ShardRotationNetwork$State) var13);
                                    var62[var34] = var39;
                                    float[] var63 =
                                            ShardRotationNetwork$State.$vm$access$80(
                                                    (ShardRotationNetwork$State) var13);
                                    var63[var34] = var41;
                                    var34++;
                                    continue label59;
                                }

                                float[] recurrentHiddenWeights =
                                        ((ShardRotationNetwork) var12).recurrentHiddenWeights;
                                int hiddenSize9 = ((ShardRotationNetwork) var12).hiddenSize;

                                int var57 = (var34 * hiddenSize9) + var52;
                                float var58 = recurrentHiddenWeights[var57];

                                float var60 = ((ShardRotationNetwork$State) var13).hidden[var52];
                                float var61 = var58 * var60;
                                var41 += var61;
                                var52++;
                            }
                        }

                        float[] recurrentInputWeights =
                                ((ShardRotationNetwork) var12).recurrentInputWeights;
                        int projectionSize3 = ((ShardRotationNetwork) var12).projectionSize;

                        int var47 = (var34 * projectionSize3) + var42;
                        float var48 = recurrentInputWeights[var47];

                        float var50 =
                                ShardRotationNetwork$State.$vm$access$78(
                                        (ShardRotationNetwork$State) var13)[var42];
                        float var51 = var48 * var50;
                        var39 += var51;
                        var42++;
                    }
                }
            }

            float var18 = ((ShardRotationNetwork) var12).projectionBias[var15];
            int var19 = 0;

            while (true) {
                if (var19 >= 15) {
                    float[] var28 =
                            ShardRotationNetwork$State.$vm$access$78(
                                    (ShardRotationNetwork$State) var13);

                    float var33 = (float) Math.tanh((double) var18);
                    var28[var15] = var33;
                    var15++;
                    break;
                }

                float[] projectionWeights = ((ShardRotationNetwork) var12).projectionWeights;

                int var24 = (var15 * 15) + var19;
                float var25 = projectionWeights[var24];
                float var26 = ((float[]) var14)[var19];
                float var27 = var25 * var26;
                var18 += var27;
                var19++;
            }
        }
    }

    public static float $vm$3e4bad4e00ee42a3(float var0, float var1, float var2) {
        float var13 = var1;
        int var15 =
                var0 != var1
                        ? (!Float.isNaN(var0) && !Float.isNaN(var1) ? Float.compare(var0, var1) : 1)
                        : 0;
        if (var15 >= 0) {
            var13 = Math.min(var0, var2);
        }

        return var13;
    }

    public static float $vm$5c8ba85a1ce55db2(float var0) {
        float var18 = (float) Math.exp((double) (-var0));
        float var19 = 1.0F + var18;
        return 1.0F / var19;
    }
}
