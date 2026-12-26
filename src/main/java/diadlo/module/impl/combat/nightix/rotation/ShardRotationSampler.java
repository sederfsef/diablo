package diadlo.module.impl.combat.nightix.rotation;

import java.lang.reflect.Array;
import java.util.Random;

public final class ShardRotationSampler {
    private static final double 字慃 = 5.0;
    private static final int 字慄 = 30;
    private static final float 字慅 = 45.0F;
    static final int 字慆 = 20;
    private static final int 字慇 = 8;
    private static final int 字慈 = 4;
    private static final int 字慉 = 2;
    private static final float 字慊 = 1.0F;
    private static final float[] 字態;
    static final float[] 字慌;
    static final float[] 字慍;
    static final float 字慎 = 32.0F;
    static final float 字慏 = 0.38F;
    static final float 字慐 = 2.0F;
    static final float 字慑 = 4.0F;
    static final float 字慒 = 1.0F;
    static final float 字慓 = 8.0F;
    private static final int 字慔 = 32;
    static final float[] 字慕;
    private final ShardRotationNetwork network;
    private final diadlo.module.impl.combat.nightix.rotation.ShardRotationNetwork$State state;
    private final Random random;
    private final float[] features;
    private final float[] sampledDelta;
    private boolean 字慛;
    private float 字慜;
    private float 字慝;
    private float 字慞;
    private float 字慟;
    private float 字慠;
    private float 字慡;
    private float 字慢;
    private int 字慣;
    private int 字慤;
    private int 字慥;
    private boolean 字慦;

    public ShardRotationSampler(ShardRotationNetwork var1, Random var2) {
        this.features = (new float[15]);

        this.sampledDelta = (new float[2]);

        this.字慣 = 30;
        this.network = var1;
        this.random = var2;

        this.state =
                (diadlo.module.impl.combat.nightix.rotation.ShardRotationNetwork$State)
                        ShardRotationNetwork.newStateBody(var1);
    }

    public void reset(float yaw, float pitch) {
        resetBody(this, yaw, pitch);
    }

    public void retarget() {
        retargetBody(this);
    }

    public void onAttack() {
        onAttackBody(this);
    }

    public float[] step(
            float var1,
            float var2,
            double[] var3,
            float var4,
            boolean var5,
            int var6,
            double var7) {
        return (float[]) $vm$17c49d6f5bc04d97(this, var1, var2, var3, var4, var5, var6, var7);
    }

    public float[] step(
            float var1,
            float var2,
            double[] var3,
            double[] var4,
            float var5,
            boolean var6,
            int var7,
            double var8) {
        return (float[]) $vm$0ad8234a32e0f20e(this, var1, var2, var3, var4, var5, var6, var7, var8);
    }

    public static float envelope(float[] values, float time) {
        return envelopeBody(values, time);
    }

    public static float quantize(float delta, float step) {
        return quantizeBody(delta, step);
    }

    public static float miss(double[] bounds, float yaw, float pitch) {
        return missBody(bounds, yaw, pitch);
    }

    public static double distance(double[] bounds) {
        return distanceBody(bounds);
    }

    public static boolean rayHits(double[] bounds, float yaw, float pitch, double range) {
        return rayHitsBody(bounds, yaw, pitch, range);
    }

    public static float pitchTo(double vertical, double horizontal) {
        return pitchToBody(vertical, horizontal);
    }

    public static float wrap(float degrees) {
        return wrapBody(degrees);
    }

    static {
        float[] var10 = new float[9];

        var10[0] = 0.0F;

        var10[1] = 0.75F;

        var10[2] = 1.5F;

        var10[3] = 3.0F;

        var10[4] = 6.0F;

        var10[5] = 12.0F;

        var10[6] = 24.0F;

        var10[7] = 48.0F;

        var10[8] = 96.0F;
        字態 = var10;

        float[] var30 = new float[9];

        var30[0] = 17.2F;

        var30[1] = 25.2F;

        var30[2] = 26.7F;

        var30[3] = 34.3F;

        var30[4] = 41.4F;

        var30[5] = 54.4F;

        var30[6] = 75.3F;

        var30[7] = 112.5F;

        var30[8] = 164.3F;
        字慌 = var30;

        float[] var50 = new float[9];

        var50[0] = 17.2F;

        var50[1] = 24.4F;

        var50[2] = 27.2F;

        var50[3] = 31.2F;

        var50[4] = 35.8F;

        var50[5] = 47.1F;

        var50[6] = 57.7F;

        var50[7] = 78.2F;

        var50[8] = 286.1F;
        字慍 = var50;

        float[] var70 = new float[8];

        var70[0] = 0.408F;

        var70[1] = 0.592F;

        var70[2] = 0.767F;

        var70[3] = 0.899F;

        var70[4] = 0.955F;

        var70[5] = 0.979F;

        var70[6] = 0.986F;

        var70[7] = 1.0F;
        字慕 = var70;
    }

    public static double distanceBody(Object bounds) {
        double var16 = Math.max(((double[]) bounds)[0], 0.0);

        double var21 = -((double[]) bounds)[3];
        double var23 = Math.max(var16, var21);

        double var30 = Math.max(((double[]) bounds)[1], 0.0);

        double var35 = -((double[]) bounds)[4];
        double var37 = Math.max(var30, var35);

        double var44 = Math.max(((double[]) bounds)[2], 0.0);

        double var49 = -((double[]) bounds)[5];
        double var51 = Math.max(var44, var49);
        double var55 = var23 * var23;
        double var59 = var37 * var37;
        double var61 = var55 + var59;
        double var65 = var51 * var51;

        return Math.sqrt(var61 + var65);
    }

    public static float envelopeBody(Object values, float time) {
        try {
            float var11 = time;

            float var15 = 字態[0];
            int var16 =
                    time != var15
                            ? (!Float.isNaN(time) && !Float.isNaN(var15)
                                    ? Float.compare(time, var15)
                                    : 1)
                            : 0;
            if (var16 <= 0) {
                return ((float[]) values)[0];
            } else {
                int var19 = 1;

                while (true) {
                    int length = Array.getLength(字態);
                    if (var19 >= length) {
                        int var51 = Array.getLength(values) - 1;
                        return ((float[]) values)[var51];
                    }

                    float var23 = 字態[var19];
                    int var24 =
                            var11 != var23
                                    ? (!Float.isNaN(var11) && !Float.isNaN(var23)
                                            ? Float.compare(var11, var23)
                                            : 1)
                                    : 0;
                    if (var24 <= 0) {
                        float[] var25 = 字態;

                        int var27 = var19 - 1;
                        float var28 = var25[var27];
                        float var29 = var11 - var28;

                        float var31 = 字態[var19];
                        float[] var32 = 字態;

                        int var34 = var19 - 1;
                        float var35 = var32[var34];
                        float var36 = var31 - var35;
                        float var37 = var29 / var36;

                        int var39 = var19 - 1;
                        float var40 = ((float[]) values)[var39];
                        float var41 = ((float[]) values)[var19];

                        int var43 = var19 - 1;
                        float var44 = ((float[]) values)[var43];
                        float var45 = var41 - var44;
                        float var46 = var37 * var45;
                        return var40 + var46;
                    }

                    var19++;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static float missBody(Object bounds, float yaw, float pitch) {
        double var16 = ((double[]) bounds)[0];

        double var19 = ((double[]) bounds)[3];

        double var25 = (var16 + var19) * 0.5;

        double var28 = ((double[]) bounds)[1];

        double var31 = ((double[]) bounds)[4];

        double var37 = (var28 + var31) * 0.5;

        double var40 = ((double[]) bounds)[2];

        double var43 = ((double[]) bounds)[5];

        double var49 = (var40 + var43) * 0.5;

        double var55 = Math.max(Math.hypot(var25, var49), 0.05);

        float var63 = ((float) Math.toDegrees(Math.atan2(var49, var25))) - 90.0F;

        double var65 = ((double[]) bounds)[3];

        double var68 = ((double[]) bounds)[0];

        float var80 = (float) Math.toDegrees(Math.atan2((var65 - var68) * 0.5, var55));

        float pitchToResult = pitchToBody(((double[]) bounds)[1], var55);

        float pitchToResult2 = pitchToBody(((double[]) bounds)[4], var55);

        float var91 = (pitchToResult - pitchToResult2) * 0.5F;

        float var96 = Math.abs(wrapBody(var63 - yaw)) - var80;
        float var97 = Math.max(0.0F, var96);

        float var102 = Math.abs(pitchToBody(var37, var55) - pitch) - var91;
        float var103 = Math.max(0.0F, var102);
        double var104 = var97;
        double var106 = var103;

        return (float) Math.hypot(var104, var106);
    }

    public static void onAttackBody(Object instance) {
        ((ShardRotationSampler) instance).字慣 = 0;
    }

    public static float pitchToBody(double vertical, double horizontal) {
        return (float) (-Math.toDegrees(Math.atan2(vertical, horizontal)));
    }

    public static float quantizeBody(float delta, float var1) {
        float var11 = delta;

        int var14 =
                var1 != 0.0F
                        ? (!Float.isNaN(var1) && !Float.isNaN(0.0F)
                                ? Float.compare(var1, 0.0F)
                                : -1)
                        : 0;
        if (var14 > 0) {
            var11 = ((float) Math.round(delta / var1)) * var1;
        }

        return var11;
    }

    public static boolean rayHitsBody(Object bounds, float yaw, float pitch, double range) {
        Object var18 = bounds;
        double var16 = range;

        double var20 = ((double[]) bounds)[0];

        int var24 =
                var20 != 0.0
                        ? (!Double.isNaN(var20) && !Double.isNaN(0.0)
                                ? Double.compare(var20, 0.0)
                                : 1)
                        : 0;
        if (var24 <= 0) {
            double var28 = ((double[]) bounds)[3];
            int var30 =
                    0.0 != var28
                            ? (!Double.isNaN(0.0) && !Double.isNaN(var28)
                                    ? Double.compare(0.0, var28)
                                    : 1)
                            : 0;
            if (var30 < 0) {
                double var32 = ((double[]) bounds)[1];

                int var36 =
                        var32 != 0.0
                                ? (!Double.isNaN(var32) && !Double.isNaN(0.0)
                                        ? Double.compare(var32, 0.0)
                                        : 1)
                                : 0;
                if (var36 <= 0) {
                    double var40 = ((double[]) bounds)[4];
                    int var42 =
                            0.0 != var40
                                    ? (!Double.isNaN(0.0) && !Double.isNaN(var40)
                                            ? Double.compare(0.0, var40)
                                            : 1)
                                    : 0;
                    if (var42 < 0) {
                        double var44 = ((double[]) bounds)[2];

                        int var48 =
                                var44 != 0.0
                                        ? (!Double.isNaN(var44) && !Double.isNaN(0.0)
                                                ? Double.compare(var44, 0.0)
                                                : 1)
                                        : 0;
                        if (var48 <= 0) {
                            double var52 = ((double[]) bounds)[5];
                            int var54 =
                                    0.0 != var52
                                            ? (!Double.isNaN(0.0) && !Double.isNaN(var52)
                                                    ? Double.compare(0.0, var52)
                                                    : 1)
                                            : 0;
                            if (var54 < 0) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        double var58 = Math.toRadians((double) yaw);

        double var62 = Math.toRadians((double) pitch);

        double[] var65 = new double[3];

        double var69 = -Math.sin(var58);
        double var71 = Math.cos(var62);
        double var73 = var69 * var71;
        var65[0] = var73;

        double var78 = -Math.sin(var62);
        var65[1] = var78;

        double var81 = Math.cos(var58);
        double var83 = Math.cos(var62);
        double var85 = var81 * var83;
        var65[2] = var85;
        double var87 = 0.0;
        int var89 = 0;

        while (true) {
            if (var89 >= 3) {
                return true;
            }

            double var93 = Math.abs(var65[var89]);

            int var97 =
                    var93 != 1.0E-9
                            ? (!Double.isNaN(var93) && !Double.isNaN(1.0E-9)
                                    ? Double.compare(var93, 1.0E-9)
                                    : 1)
                            : 0;
            if (var97 < 0) {
                double var100 = ((double[]) var18)[var89];
                int var102 =
                        0.0 != var100
                                ? (!Double.isNaN(0.0) && !Double.isNaN(var100)
                                        ? Double.compare(0.0, var100)
                                        : 1)
                                : 0;
                if (var102 < 0) {
                    break;
                }

                int var106 = var89 + 3;
                double var107 = ((double[]) var18)[var106];
                int var109 =
                        0.0 != var107
                                ? (!Double.isNaN(0.0) && !Double.isNaN(var107)
                                        ? Double.compare(0.0, var107)
                                        : -1)
                                : 0;
                if (var109 > 0) {
                    break;
                }
            } else {
                double var111 = ((double[]) var18)[var89];
                double var113 = var65[var89];
                double var115 = var111 / var113;

                int var118 = var89 + 3;
                double var119 = ((double[]) var18)[var118];
                double var121 = var65[var89];
                double var123 = var119 / var121;
                double var125 = Math.min(var115, var123);
                var87 = Math.max(var87, var125);
                double var127 = Math.max(var115, var123);
                var16 = Math.min(var16, var127);
                int var129 =
                        var87 != var16
                                ? (!Double.isNaN(var87) && !Double.isNaN(var16)
                                        ? Double.compare(var87, var16)
                                        : -1)
                                : 0;
                if (var129 > 0) {
                    return false;
                }
            }

            var89++;
        }

        return false;
    }

    public static void resetBody(Object instance, float yaw, float pitch) {
        boolean var33;
        label35:
        {
            diadlo.module.impl.combat.nightix.rotation.ShardRotationNetwork$State.clearBody(
                    ((ShardRotationSampler) instance).state);

            ((ShardRotationSampler) instance).字慛 = false;
            ((ShardRotationSampler) instance).字慞 = yaw;
            ((ShardRotationSampler) instance).字慟 = pitch;
            double var17 = yaw;
            double var19 = pitch;

            float var23 = (float) Math.hypot(var17, var19);
            ((ShardRotationSampler) instance).字慠 = var23;

            ((ShardRotationSampler) instance).字慢 = 0.0F;
            ((ShardRotationSampler) instance).字慡 = 0.0F;

            ((ShardRotationSampler) instance).字慣 = 30;

            ((ShardRotationSampler) instance).字慤 = 0;

            int var30 =
                    yaw != 0.0F
                            ? (!Float.isNaN(yaw) && !Float.isNaN(0.0F)
                                    ? Float.compare(yaw, 0.0F)
                                    : -1)
                            : 0;
            if (var30 == 0) {
                int var32 =
                        pitch != 0.0F
                                ? (!Float.isNaN(pitch) && !Float.isNaN(0.0F)
                                        ? Float.compare(pitch, 0.0F)
                                        : -1)
                                : 0;
                if (var32 == 0) {
                    var33 = true;
                    break label35;
                }
            }

            var33 = false;
        }

        ((ShardRotationSampler) instance).字慦 = var33;

        if (((ShardRotationSampler) instance).字慦) {
            $vm$1df6e53763d30595(instance);
        }
    }

    public static void retargetBody(Object instance) {
        ((ShardRotationSampler) instance).字慛 = false;
    }

    public static Object $vm$17c49d6f5bc04d97(
            Object var0,
            float var1,
            float var2,
            Object var3,
            float var4,
            boolean var5,
            int var6,
            double var7) {
        return $vm$0ad8234a32e0f20e(var0, var1, var2, var3, var3, var4, var5, var6, var7);
    }

    public static Object $vm$0ad8234a32e0f20e(
            Object var0,
            float var1,
            float var2,
            Object var3,
            Object var4,
            float var5,
            boolean var6,
            int var7,
            double var8) {
        $vm$4184d6333379957e(var0, var1, var2, var3, var6);
        ShardRotationNetwork network = ((ShardRotationSampler) var0).network;
        diadlo.module.impl.combat.nightix.rotation.ShardRotationNetwork$State state = ((ShardRotationSampler) var0).state;
        float[] features = ((ShardRotationSampler) var0).features;
        ShardRotationNetwork.stepBody(network, state, features);

        if (!$vm$842063566d316259(var0, var1, var2, var4, var5, var7, var8)) {
            $vm$0f23acd596915d37(var0);
        }

        float var33;
        float var34;
        label115:
        {
            var33 = 0.0F;
            var34 = 0.0F;

            float var37 = ((ShardRotationSampler) var0).sampledDelta[0];

            int var39 =
                    var37 != 0.0F
                            ? (!Float.isNaN(var37) && !Float.isNaN(0.0F)
                                    ? Float.compare(var37, 0.0F)
                                    : -1)
                            : 0;
            if (var39 == 0) {
                float var42 = ((ShardRotationSampler) var0).sampledDelta[1];

                int var44 =
                        var42 != 0.0F
                                ? (!Float.isNaN(var42) && !Float.isNaN(0.0F)
                                        ? Float.compare(var42, 0.0F)
                                        : -1)
                                : 0;
                if (var44 == 0) {
                    ((ShardRotationSampler) var0).字慢 = 0.0F;
                    ((ShardRotationSampler) var0).字慡 = 0.0F;
                    break label115;
                }
            }

            float var50 = ((ShardRotationSampler) var0).sampledDelta[0];
            float var51 = ((ShardRotationSampler) var0).字慡;
            float var52 = var50 + var51;

            float var55 = ((ShardRotationSampler) var0).sampledDelta[1];
            float var56 = ((ShardRotationSampler) var0).字慢;
            float var57 = var55 + var56;
            var33 = quantizeBody(var52, var5);
            var34 = quantizeBody(var57, var5);

            int var59 =
                    var5 != 0.0F
                            ? (!Float.isNaN(var5) && !Float.isNaN(0.0F)
                                    ? Float.compare(var5, 0.0F)
                                    : -1)
                            : 0;
            float var62;
            if (var59 > 0) {
                float var60 = var52 - var33;
                float var61 = -var5;
                var62 = $vm$5ecc31a0bb28fb8a(var60, var61, var5);
            } else {
                var62 = 0.0F;
            }

            ((ShardRotationSampler) var0).字慡 = var62;

            int var64 =
                    var5 != 0.0F
                            ? (!Float.isNaN(var5) && !Float.isNaN(0.0F)
                                    ? Float.compare(var5, 0.0F)
                                    : -1)
                            : 0;
            float var67;
            if (var64 > 0) {
                float var65 = var57 - var34;
                float var66 = -var5;
                var67 = $vm$5ecc31a0bb28fb8a(var65, var66, var5);
            } else {
                var67 = 0.0F;
            }

            ((ShardRotationSampler) var0).字慢 = var67;
        }

        float var71;
        label71:
        {
            float var68 = var2 + var34;
            float var69 = -90.0F;

            var71 = $vm$5ecc31a0bb28fb8a(var68, var69, 90.0F);

            double var74 = ((ShardRotationSampler) var0).字慞;

            double var78 = ((ShardRotationSampler) var0).字慟;

            float var82 = (float) Math.hypot(var74, var78);
            ((ShardRotationSampler) var0).字慠 = var82;
            ((ShardRotationSampler) var0).字慞 = var33;
            float var83 = var71 - var2;
            ((ShardRotationSampler) var0).字慟 = var83;
            float var84 = ((ShardRotationSampler) var0).字慞;

            int var86 =
                    var84 != 0.0F
                            ? (!Float.isNaN(var84) && !Float.isNaN(0.0F)
                                    ? Float.compare(var84, 0.0F)
                                    : -1)
                            : 0;
            if (var86 == 0) {
                float var87 = ((ShardRotationSampler) var0).字慟;

                int var89 =
                        var87 != 0.0F
                                ? (!Float.isNaN(var87) && !Float.isNaN(0.0F)
                                        ? Float.compare(var87, 0.0F)
                                        : -1)
                                : 0;
                if (var89 == 0) {
                    int var93 = ((ShardRotationSampler) var0).字慤 + 1;
                    ((ShardRotationSampler) var0).字慤 = var93;
                    break label71;
                }
            }

            ((ShardRotationSampler) var0).字慦 = false;
        }

        float[] var95 = new float[2];

        float var97 = var1 + var33;
        var95[0] = var97;

        var95[1] = var71;
        return var95;
    }

    public static float wrapBody(float degrees) {
        float var12 = degrees % 360.0F;

        int var14 =
                var12 != 180.0F
                        ? (!Float.isNaN(var12) && !Float.isNaN(180.0F)
                                ? Float.compare(var12, 180.0F)
                                : -1)
                        : 0;
        if (var14 >= 0) {
            var12 -= 360.0F;
        }

        float var16 = -180.0F;
        int var17 =
                var12 != var16
                        ? (!Float.isNaN(var12) && !Float.isNaN(var16)
                                ? Float.compare(var12, var16)
                                : 1)
                        : 0;
        if (var17 < 0) {
            var12 += 360.0F;
        }

        return var12;
    }

    public static void $vm$0f23acd596915d37(Object var0) {
        Object var10 = var0;
        float var11 = 0.0F;
        float var12 = 0.0F;
        float positiveInfinity = Float.POSITIVE_INFINITY;
        int var14 = 0;

        while (true) {
            if (var14 >= 32) {
                float[] sampledDelta = ((ShardRotationSampler) var10).sampledDelta;

                sampledDelta[0] = var11;
                float[] sampledDelta2 = ((ShardRotationSampler) var10).sampledDelta;

                sampledDelta2[1] = var12;
                return;
            }

            ShardRotationNetwork network = ((ShardRotationSampler) var10).network;
            diadlo.module.impl.combat.nightix.rotation.ShardRotationNetwork$State state =
                    ((ShardRotationSampler) var10).state;
            Random random = ((ShardRotationSampler) var10).random;

            float[] sampledDelta3 = ((ShardRotationSampler) var10).sampledDelta;
            ShardRotationNetwork.sampleBody(network, state, random, 1.0F, sampledDelta3);

            if (Float.isFinite(((ShardRotationSampler) var10).sampledDelta[0])) {
                if (Float.isFinite(((ShardRotationSampler) var10).sampledDelta[1])) {
                    float var32 = ((ShardRotationSampler) var10).sampledDelta[0];

                    float var36 = ((ShardRotationSampler) var10).sampledDelta[1];
                    float var37 = $vm$03bf35be9215d3ca(var10, var32, var36);

                    int var39 =
                            var37 != 0.0F
                                    ? (!Float.isNaN(var37) && !Float.isNaN(0.0F)
                                            ? Float.compare(var37, 0.0F)
                                            : -1)
                                    : 0;
                    if (var39 == 0) {
                        return;
                    }

                    int var40 =
                            var37 != positiveInfinity
                                    ? (!Float.isNaN(var37) && !Float.isNaN(positiveInfinity)
                                            ? Float.compare(var37, positiveInfinity)
                                            : 1)
                                    : 0;
                    if (var40 < 0) {
                        positiveInfinity = var37;

                        var11 = ((ShardRotationSampler) var10).sampledDelta[0];

                        var12 = ((ShardRotationSampler) var10).sampledDelta[1];
                    }
                }
            }

            var14++;
        }
    }

    public static void $vm$1df6e53763d30595(Object var0) {
        try {
            ((ShardRotationSampler) var0).字慤 = 1;

            float var13 = ((ShardRotationSampler) var0).random.nextFloat();

            int length = Array.getLength(字慕);
            ((ShardRotationSampler) var0).字慥 = length;
            int var16 = 0;

            while (true) {
                int length2 = Array.getLength(字慕);
                if (var16 >= length2) {
                    break;
                }

                float var20 = 字慕[var16];
                int var21 =
                        var13 != var20
                                ? (!Float.isNaN(var13) && !Float.isNaN(var20)
                                        ? Float.compare(var13, var20)
                                        : 1)
                                : 0;
                if (var21 <= 0) {
                    int var23 = var16 + 1;
                    ((ShardRotationSampler) var0).字慥 = var23;
                    break;
                }

                var16++;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$4184d6333379957e(
            Object var0, float var1, float var2, Object var3, boolean var4) {
        boolean var16 = var4;

        double var20 = ((double[]) var3)[0];

        double var23 = ((double[]) var3)[3];

        double var29 = (var20 + var23) * 0.5;

        double var32 = ((double[]) var3)[1];

        double var35 = ((double[]) var3)[4];

        double var41 = (var32 + var35) * 0.5;

        double var44 = ((double[]) var3)[2];

        double var47 = ((double[]) var3)[5];

        double var53 = (var44 + var47) * 0.5;

        double var59 = Math.max(Math.hypot(var29, var53), 0.05);

        float var67 = ((float) Math.toDegrees(Math.atan2(var53, var29))) - 90.0F;
        float pitchToResult = pitchToBody(var41, var59);

        double var70 = ((double[]) var3)[3];

        double var73 = ((double[]) var3)[0];

        float var85 = (float) Math.toDegrees(Math.atan2((var70 - var73) * 0.5, var59));

        float pitchToResult2 = pitchToBody(((double[]) var3)[1], var59);

        float pitchToResult3 = pitchToBody(((double[]) var3)[4], var59);

        float var96 = (pitchToResult2 - pitchToResult3) * 0.5F;
        boolean var97 = ((ShardRotationSampler) var0).字慛;
        float var103;
        if (var97) {
            float var98 = ((ShardRotationSampler) var0).字慜;

            float wrapResult = wrapBody(var67 - var98);
            float var101 = -45.0F;

            var103 = $vm$5ecc31a0bb28fb8a(wrapResult, var101, 45.0F);
        } else {
            var103 = 0.0F;
        }

        boolean var104 = ((ShardRotationSampler) var0).字慛;
        float var109;
        if (var104) {
            float var105 = ((ShardRotationSampler) var0).字慝;
            float var106 = pitchToResult - var105;
            float var107 = -45.0F;

            var109 = $vm$5ecc31a0bb28fb8a(var106, var107, 45.0F);
        } else {
            var109 = 0.0F;
        }

        float[] features = ((ShardRotationSampler) var0).features;

        float var115 = wrapBody(var67 - var1) / 45.0F;
        features[0] = var115;
        float[] features2 = ((ShardRotationSampler) var0).features;

        float var120 = (pitchToResult - var2) / 30.0F;
        features2[1] = var120;
        float[] features3 = ((ShardRotationSampler) var0).features;

        float var124 = var85 / 20.0F;
        features3[2] = var124;
        float[] features4 = ((ShardRotationSampler) var0).features;

        float var128 = var96 / 30.0F;
        features4[3] = var128;
        float[] features5 = ((ShardRotationSampler) var0).features;

        float var132 = var103 / 10.0F;
        features5[4] = var132;
        float[] features6 = ((ShardRotationSampler) var0).features;

        float var136 = var109 / 5.0F;
        features6[5] = var136;
        float[] features7 = ((ShardRotationSampler) var0).features;

        float var147 = ((float) Math.min(distanceBody(var3), 6.0)) / 3.0F;
        features7[6] = var147;
        float[] features8 = ((ShardRotationSampler) var0).features;

        float var151 = var2 / 45.0F;
        features8[7] = var151;
        float[] features9 = ((ShardRotationSampler) var0).features;

        float var156 = ((ShardRotationSampler) var0).字慞 / 10.0F;
        float var157 = -8.0F;

        float var159 = $vm$5ecc31a0bb28fb8a(var156, var157, 8.0F);
        features9[8] = var159;
        float[] features10 = ((ShardRotationSampler) var0).features;

        float var164 = ((ShardRotationSampler) var0).字慟 / 5.0F;
        float var165 = -8.0F;

        float var167 = $vm$5ecc31a0bb28fb8a(var164, var165, 8.0F);
        features10[9] = var167;
        float[] features11 = ((ShardRotationSampler) var0).features;

        boolean rayHitsResult = rayHitsBody(var3, var1, var2, 5.0);
        float var173;
        if (rayHitsResult) {
            var173 = 1.0F;
        } else {
            var173 = 0.0F;
        }

        features11[10] = var173;
        float[] features12 = ((ShardRotationSampler) var0).features;

        float var181 = ((float) Math.min(((ShardRotationSampler) var0).字慣, (byte) 30)) / 15.0F;
        features12[11] = var181;
        float[] features13 = ((ShardRotationSampler) var0).features;

        float var184;
        if (var16) {
            var184 = 1.0F;
        } else {
            var184 = 0.0F;
        }

        float[] var188;
        byte var189;
        float var196;
        label50:
        {
            features13[12] = var184;
            float[] features14 = ((ShardRotationSampler) var0).features;

            features14[13] = 1.0F;
            var188 = ((ShardRotationSampler) var0).features;
            var189 = 14;
            float var190 = ((ShardRotationSampler) var0).字慞;

            int var192 =
                    var190 != 0.0F
                            ? (!Float.isNaN(var190) && !Float.isNaN(0.0F)
                                    ? Float.compare(var190, 0.0F)
                                    : -1)
                            : 0;
            if (var192 == 0) {
                float var193 = ((ShardRotationSampler) var0).字慟;

                int var195 =
                        var193 != 0.0F
                                ? (!Float.isNaN(var193) && !Float.isNaN(0.0F)
                                        ? Float.compare(var193, 0.0F)
                                        : -1)
                                : 0;
                if (var195 == 0) {
                    var196 = 1.0F;
                    break label50;
                }
            }

            var196 = 0.0F;
        }

        var188[var189] = var196;
        ((ShardRotationSampler) var0).字慜 = var67;
        ((ShardRotationSampler) var0).字慝 = pitchToResult;

        ((ShardRotationSampler) var0).字慛 = true;

        int var203 = Math.min(((ShardRotationSampler) var0).字慣 + 1, (byte) 31);
        ((ShardRotationSampler) var0).字慣 = var203;
    }

    public static float $vm$5ecc31a0bb28fb8a(float var0, float var1, float var2) {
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

    public static boolean $vm$842063566d316259(
            Object var0, float var1, float var2, Object var3, float var4, int var5, double var6) {
        Object var23 = var0;
        float var17 = var1;
        float var18 = var2;
        Object var24 = var3;
        float var19 = var4;
        int var20 = var5;
        double var21 = var6;
        float var25 = 0.0F;
        byte var26;
        if (var5 <= 0) {
            var26 = 8;
        } else {
            if (var5 > 2) {
                return false;
            }

            var26 = 4;
            var25 = missBody(var3, var1, var2);
        }

        boolean var29 = false;
        boolean var30 = false;
        float var31 = 0.0F;
        float var32 = 0.0F;
        int var33 = 0;

        while (true) {
            if (var33 >= var26) {
                float[] sampledDelta = ((ShardRotationSampler) var23).sampledDelta;

                sampledDelta[0] = var31;
                float[] sampledDelta2 = ((ShardRotationSampler) var23).sampledDelta;

                sampledDelta2[1] = var32;
                return var29;
            }

            ShardRotationNetwork network = ((ShardRotationSampler) var23).network;
            diadlo.module.impl.combat.nightix.rotation.ShardRotationNetwork$State state =
                    ((ShardRotationSampler) var23).state;
            Random random = ((ShardRotationSampler) var23).random;

            float[] sampledDelta3 = ((ShardRotationSampler) var23).sampledDelta;
            ShardRotationNetwork.sampleBody(network, state, random, 1.0F, sampledDelta3);

            if (Float.isFinite(((ShardRotationSampler) var23).sampledDelta[0])) {
                if (Float.isFinite(((ShardRotationSampler) var23).sampledDelta[1])) {
                    float var50 = ((ShardRotationSampler) var23).sampledDelta[0];

                    float var54 = ((ShardRotationSampler) var23).sampledDelta[1];
                    float var55 = $vm$03bf35be9215d3ca(var23, var50, var54);

                    int var57 =
                            var55 != 0.0F
                                    ? (!Float.isNaN(var55) && !Float.isNaN(0.0F)
                                            ? Float.compare(var55, 0.0F)
                                            : -1)
                                    : 0;
                    if (var57 <= 0) {
                        if (!var30) {
                            var29 = true;
                            var30 = true;

                            var31 = ((ShardRotationSampler) var23).sampledDelta[0];

                            var32 = ((ShardRotationSampler) var23).sampledDelta[1];
                        }

                        float var62;
                        float var63;
                        label94:
                        {
                            var62 = var17;
                            var63 = var18;

                            float var66 = ((ShardRotationSampler) var23).sampledDelta[0];

                            int var68 =
                                    var66 != 0.0F
                                            ? (!Float.isNaN(var66) && !Float.isNaN(0.0F)
                                                    ? Float.compare(var66, 0.0F)
                                                    : -1)
                                            : 0;
                            if (var68 == 0) {
                                float var71 = ((ShardRotationSampler) var23).sampledDelta[1];

                                int var73 =
                                        var71 != 0.0F
                                                ? (!Float.isNaN(var71) && !Float.isNaN(0.0F)
                                                        ? Float.compare(var71, 0.0F)
                                                        : -1)
                                                : 0;
                                if (var73 == 0) {
                                    break label94;
                                }
                            }

                            float var76 = ((ShardRotationSampler) var23).sampledDelta[0];
                            float var77 = ((ShardRotationSampler) var23).字慡;

                            float quantizeResult = quantizeBody(var76 + var77, var19);
                            var62 = var17 + quantizeResult;

                            float var82 = ((ShardRotationSampler) var23).sampledDelta[1];
                            float var83 = ((ShardRotationSampler) var23).字慢;

                            float quantizeResult2 = quantizeBody(var82 + var83, var19);
                            float var86 = var18 + quantizeResult2;
                            float var87 = -90.0F;

                            var63 = $vm$5ecc31a0bb28fb8a(var86, var87, 90.0F);
                        }

                        if (var20 <= 0) {
                            if (rayHitsBody(var24, var62, var63, var21)) {
                                break;
                            }
                        } else {
                            int var91 =
                                    var25 != 0.0F
                                            ? (!Float.isNaN(var25) && !Float.isNaN(0.0F)
                                                    ? Float.compare(var25, 0.0F)
                                                    : -1)
                                            : 0;
                            if (var91 == 0) {
                                break;
                            }

                            float missResult = missBody(var24, var62, var63);
                            int var93 =
                                    missResult != var25
                                            ? (!Float.isNaN(missResult) && !Float.isNaN(var25)
                                                    ? Float.compare(missResult, var25)
                                                    : 1)
                                            : 0;
                            if (var93 < 0) {
                                break;
                            }
                        }
                    }
                }
            }

            var33++;
        }

        return true;
    }

    public static float $vm$03bf35be9215d3ca(Object var0, float var1, float var2) {
        float var23;
        boolean var32;
        label134:
        {
            double var16 = ((ShardRotationSampler) var0).字慞;

            double var19 = ((ShardRotationSampler) var0).字慟;

            var23 = (float) Math.hypot(var16, var19);

            if (((ShardRotationSampler) var0).字慦) {
                int var25 = ((ShardRotationSampler) var0).字慤;
                int var26 = ((ShardRotationSampler) var0).字慥;
                if (var25 >= var26) {
                    float var29 = ((ShardRotationSampler) var0).features[10];

                    int var31 =
                            var29 != 0.0F
                                    ? (!Float.isNaN(var29) && !Float.isNaN(0.0F)
                                            ? Float.compare(var29, 0.0F)
                                            : -1)
                                    : 0;
                    if (var31 == 0) {
                        var32 = true;
                        break label134;
                    }
                }
            }

            var32 = false;
        }

        double var33 = var1;
        double var35 = var2;

        float var39 = (float) Math.hypot(var33, var35);
        float var40 = ((ShardRotationSampler) var0).字慞;

        double var42 = var1 - var40;
        float var44 = ((ShardRotationSampler) var0).字慟;

        double var46 = var2 - var44;

        float var50 = (float) Math.hypot(var42, var46);

        float envelopeResult = envelopeBody(字慌, var23);
        float var54 = var39 - envelopeResult;
        float var55 = Math.max(0.0F, var54);

        float envelopeResult2 = envelopeBody(字慍, var23);
        float var59 = var50 - envelopeResult2;
        float var60 = Math.max(0.0F, var59);
        float var61 = var55 + var60;

        int var63 =
                var23 != 32.0F
                        ? (!Float.isNaN(var23) && !Float.isNaN(32.0F)
                                ? Float.compare(var23, 32.0F)
                                : -1)
                        : 0;
        float var67;
        if (var63 >= 0) {
            float var66 = 0.38F - var39;
            var67 = Math.max(0.0F, var66);
        } else {
            var67 = 0.0F;
        }

        float var68;
        float var77;
        label108:
        {
            var68 = var61 + var67;

            int var70 =
                    var23 != 0.0F
                            ? (!Float.isNaN(var23) && !Float.isNaN(0.0F)
                                    ? Float.compare(var23, 0.0F)
                                    : -1)
                            : 0;
            if (var70 == 0) {
                float var71 = ((ShardRotationSampler) var0).字慠;

                int var73 =
                        var71 != 2.0F
                                ? (!Float.isNaN(var71) && !Float.isNaN(2.0F)
                                        ? Float.compare(var71, 2.0F)
                                        : -1)
                                : 0;
                if (var73 >= 0) {
                    float var76 = var39 - 4.0F;
                    var77 = Math.max(0.0F, var76);
                    break label108;
                }
            }

            var77 = 0.0F;
        }

        float var78;
        float var87;
        label90:
        {
            var78 = var68 + var77;
            float var79 = ((ShardRotationSampler) var0).字慠;

            int var81 =
                    var79 != 1.0F
                            ? (!Float.isNaN(var79) && !Float.isNaN(1.0F)
                                    ? Float.compare(var79, 1.0F)
                                    : 1)
                            : 0;
            if (var81 <= 0) {
                int var83 =
                        var23 != 8.0F
                                ? (!Float.isNaN(var23) && !Float.isNaN(8.0F)
                                        ? Float.compare(var23, 8.0F)
                                        : -1)
                                : 0;
                if (var83 >= 0) {
                    float var86 = 1.0F - var39;
                    var87 = Math.max(0.0F, var86);
                    break label90;
                }
            }

            var87 = 0.0F;
        }

        float var88;
        byte var91;
        label78:
        {
            var88 = var78 + var87;
            if (var32) {
                int var90 =
                        var39 != 0.0F
                                ? (!Float.isNaN(var39) && !Float.isNaN(0.0F)
                                        ? Float.compare(var39, 0.0F)
                                        : -1)
                                : 0;
                if (var90 == 0) {
                    var91 = 1;
                    break label78;
                }
            }

            var91 = 0;
        }

        float var92 = var91;
        return var88 + var92;
    }
}
