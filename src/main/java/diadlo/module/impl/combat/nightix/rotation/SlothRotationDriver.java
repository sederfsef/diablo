package diadlo.module.impl.combat.nightix.rotation;

import java.lang.reflect.Array;
import java.util.Random;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class SlothRotationDriver {
    static final int 字憥 = 20;
    private static final float 字憦 = 45.0F;
    private static final double 字憧 = 3.0;
    private static final double 字憨 = 1.2;
    private static final float 字憩 = 1.875F;
    private static final float 字憪 = 1.5F;
    private static final float 字憫 = 0.55F;
    private static final float 字憬 = 0.05F;
    private static final int 字憭 = 16;
    private static final int 字憮 = 60;
    private final Random random;
    private final SlothRotationDriver.Hand hand;
    private final SlothRotationDriver.Submove[] submoves;
    private final float[] rotation;
    private double 字憳;
    private double 字憴;
    private double 字憵;
    private double 字憶;
    private double 字憷;
    private float 字憸;
    private float 字憹;
    private float 字憺;
    private float 字憻;
    private float 字憼;
    private float 字憽;
    private float 字憾;
    private float 字憿;
    private float 字懀;
    private float 字懁;
    private float 字懂;
    private float 字懃;
    private float 字懄;
    private float 字懅;
    private double 字懆;
    private double 字懇;
    private float 字懈;
    private float 字應;
    private float 字懊;
    private float 字懋;
    private float 字懌;
    private float 字懍;
    private float 字懎;
    private double 字懏;
    private double 字懐;
    private double 字懑;
    private boolean 字懒;
    private boolean 字懓;
    private float 字懔;
    private int 字懕;
    private float 字懖;
    private float 字懗;
    private float 字懘;
    private float 字懙;
    private float 字懚;
    private float 字懛;
    private final float[] 字懜;
    private final float[] 字懝;
    private final float[] 字懞;
    private final float[] 字懟;
    private final float[] 字懠;
    private final float[] 字懡;
    private final float[] 字懢;
    private final float[] 字懣;
    private final double[] 字懤;
    private final double[] 字懥;
    private final double[] 字懦;
    private int 字懧;
    private int 字懨;
    private float 字懩;
    private float 字懪;
    private float 字懫;
    private float 字懬;
    private float 字懭;
    private float 字懮;
    private float 字懯;
    private float 字懰;

    public SlothRotationDriver(Random var1) {
        SlothRotationDriver.Submove[] submoves = new SlothRotationDriver.Submove[4];

        ClassInitialization.ensureInitialized(SlothRotationDriver.Submove.class);
        SlothRotationDriver.Submove submove = new SlothRotationDriver.Submove();
        submoves[0] = submove;

        ClassInitialization.ensureInitialized(SlothRotationDriver.Submove.class);
        SlothRotationDriver.Submove submove2 = new SlothRotationDriver.Submove();
        submoves[1] = submove2;

        ClassInitialization.ensureInitialized(SlothRotationDriver.Submove.class);
        SlothRotationDriver.Submove submove3 = new SlothRotationDriver.Submove();
        submoves[2] = submove3;

        ClassInitialization.ensureInitialized(SlothRotationDriver.Submove.class);
        SlothRotationDriver.Submove submove4 = new SlothRotationDriver.Submove();
        submoves[3] = submove4;
        this.submoves = submoves;

        this.rotation = (new float[2]);

        this.字憸 = 1.0F;

        this.字憹 = 1.0F;

        this.字懆 = Double.longBitsToDouble(9221120237041090560L);

        this.字懎 = 1.0F;

        this.字懑 = 0.15;

        this.字懚 = 5.0F;

        this.字懛 = 10.0F;

        this.字懜 = (new float[16]);

        this.字懝 = (new float[16]);

        this.字懞 = (new float[16]);

        this.字懟 = (new float[16]);

        this.字懠 = (new float[16]);

        this.字懡 = (new float[16]);

        this.字懢 = (new float[16]);

        this.字懣 = (new float[16]);

        this.字懤 = (new double[16]);

        this.字懥 = (new double[16]);

        this.字懦 = (new double[16]);
        this.random = var1;
        ClassInitialization.ensureInitialized(SlothRotationDriver.Hand.class);

        this.hand = new SlothRotationDriver.Hand(var1);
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
            double var4,
            double var6,
            int var8,
            double var9) {
        return (float[]) stepBody(this, var1, var2, var3, var4, var6, var8, var9);
    }

    public static boolean rayHits(double[] bounds, float yaw, float pitch, double range) {
        return rayHitsBody(bounds, yaw, pitch, range);
    }

    public static double distance(double[] bounds) {
        return distanceBody(bounds);
    }

    public static float pitchTo(double vertical, double horizontal) {
        return pitchToBody(vertical, horizontal);
    }

    public static float wrap(float degrees) {
        return wrapBody(degrees);
    }

    public static float minimumJerk(float progress) {
        return minimumJerkBody(progress);
    }

    private static float range(Random random, float minimum, float maximum) {
        return rangeBody(random, minimum, maximum);
    }

    public static float $vm$access$0(Random var0, float var1, float var2) {
        return range(var0, var1, var2);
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

    public static float minimumJerkBody(float progress) {
        float var13 = (progress * progress) * progress;

        float var15 = -15.0F;

        float var18 = 6.0F * progress;
        float var19 = var15 + var18;
        float var20 = progress * var19;
        float var21 = 10.0F + var20;
        return var13 * var21;
    }

    public static void onAttackBody(Object instance) {
        int var12 = $vm$1d09362a5474fcbc(instance);
        ((SlothRotationDriver) instance).字懕 = var12;

        float var14 = ((SlothRotationDriver) instance).random.nextFloat();

        int var16 =
                var14 != 0.55F
                        ? (!Float.isNaN(var14) && !Float.isNaN(0.55F)
                                ? Float.compare(var14, 0.55F)
                                : 1)
                        : 0;
        if (var16 < 0) {
            $vm$729580c9dfec55a5(instance);
        }
    }

    public static float pitchToBody(double vertical, double horizontal) {
        return (float) (-Math.toDegrees(Math.atan2(vertical, horizontal)));
    }

    public static float rangeBody(Object var0, float minimum, float maximum) {
        float var15 = ((Random) var0).nextFloat();
        float var17 = maximum - minimum;
        float var18 = var15 * var17;
        return minimum + var18;
    }

    public static boolean rayHitsBody(Object bounds, float yaw, float pitch, double var3) {
        Object var18 = bounds;
        double var16 = var3;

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
        try {
            SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver) instance).submoves;
            int length = Array.getLength(submoves);

            for (int var17 = 0; var17 < length; var17++) {
                Object var18 = submoves[var17];

                ((SlothRotationDriver.Submove) var18).字憣 = false;
            }

            ((SlothRotationDriver) instance).字憳 = 0.0;

            float var32 =
                    (float) Math.exp(((SlothRotationDriver) instance).random.nextGaussian() * 0.1);
            ((SlothRotationDriver) instance).字憸 = var32;

            ((SlothRotationDriver) instance).字憹 = 1.0F;

            double var36 = ((SlothRotationDriver) instance).random.nextDouble();
            ((SlothRotationDriver) instance).字懏 = var36;

            double var40 = ((SlothRotationDriver) instance).random.nextDouble();
            ((SlothRotationDriver) instance).字懐 = var40;
            float var42 = $vm$ee6b69ed3cc09023(yaw);
            ((SlothRotationDriver) instance).字憺 = var42;
            float var43 = $vm$ee6b69ed3cc09023(pitch);
            ((SlothRotationDriver) instance).字憻 = var43;

            ((SlothRotationDriver) instance).字憽 = 0.0F;
            ((SlothRotationDriver) instance).字憼 = 0.0F;
            float var49 = ((SlothRotationDriver) instance).字憺;
            ((SlothRotationDriver) instance).字懄 = var49;
            ((SlothRotationDriver) instance).字憾 = var49;
            float var53 = ((SlothRotationDriver) instance).字憻;
            ((SlothRotationDriver) instance).字懅 = var53;
            ((SlothRotationDriver) instance).字憿 = var53;
            double var55 = Double.longBitsToDouble(9221120237041090560L);
            ((SlothRotationDriver) instance).字懆 = var55;

            ((SlothRotationDriver) instance).字應 = 0.0F;
            ((SlothRotationDriver) instance).字懈 = 0.0F;

            ((SlothRotationDriver) instance).字懃 = 0.0F;
            ((SlothRotationDriver) instance).字懂 = 0.0F;

            ((SlothRotationDriver) instance).字懍 = 0.0F;
            ((SlothRotationDriver) instance).字懌 = 0.0F;
            ((SlothRotationDriver) instance).字懋 = 0.0F;
            ((SlothRotationDriver) instance).字懊 = 0.0F;

            ((SlothRotationDriver) instance).字懎 = 1.0F;

            ((SlothRotationDriver) instance).字懨 = 0;

            ((SlothRotationDriver) instance).字懩 = 0.0F;
            $vm$729580c9dfec55a5(instance);
            float var74 = ((SlothRotationDriver) instance).字懘;
            ((SlothRotationDriver) instance).字懖 = var74;
            float var76 = ((SlothRotationDriver) instance).字懙;
            ((SlothRotationDriver) instance).字懗 = var76;

            ((SlothRotationDriver) instance).字懒 = false;
            int var79 = $vm$1d09362a5474fcbc(instance);
            ((SlothRotationDriver) instance).字懕 = var79;
            double var81 = ((SlothRotationDriver) instance).字憳;
            float var84 = ((SlothRotationDriver) instance).字憺;
            float var86 = ((SlothRotationDriver) instance).字憻;
            float var87 = $vm$d180bc4ed271bf9e(var84, var86);

            int var89 =
                    var87 != 0.05F
                            ? (!Float.isNaN(var87) && !Float.isNaN(0.05F)
                                    ? Float.compare(var87, 0.05F)
                                    : -1)
                            : 0;
            double var95;
            if (var89 > 0) {
                var95 = rangeBody(((SlothRotationDriver) instance).random, 0.5F, 1.5F);
            } else {
                var95 = $vm$81d7d267528157c2(instance);
            }

            double var98 = var81 + var95;
            ((SlothRotationDriver) instance).字憵 = var98;
            double var101 = ((SlothRotationDriver) instance).字憵;
            ((SlothRotationDriver) instance).字憴 = var101;

            ((SlothRotationDriver) instance).字憷 = 0.0;
            ((SlothRotationDriver) instance).字憶 = 0.0;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void retargetBody(Object instance) {
        ((SlothRotationDriver) instance).字懨 = 0;

        ((SlothRotationDriver) instance).字懩 = 0.0F;
        $vm$729580c9dfec55a5(instance);

        ((SlothRotationDriver) instance).字懒 = false;
        double var15 = ((SlothRotationDriver) instance).字憵;
        double var18 = ((SlothRotationDriver) instance).字憳;

        double var25 = $vm$81d7d267528157c2(instance) * 0.6;
        double var27 = var18 + var25;
        double var29 = Math.max(var15, var27);
        ((SlothRotationDriver) instance).字憵 = var29;
        double var32 = ((SlothRotationDriver) instance).字憴;
        double var35 = ((SlothRotationDriver) instance).字憵;
        double var37 = Math.max(var32, var35);
        ((SlothRotationDriver) instance).字憴 = var37;
    }

    public static Object stepBody(
            Object instance,
            float var1,
            float var2,
            Object var3,
            double var4,
            double var6,
            int var8,
            double var9) {
        Object var29 = instance;
        float var20 = var1;
        float var21 = var2;
        int var26 = var8;

        int var33 =
                var4 != 0.0
                        ? (!Double.isNaN(var4) && !Double.isNaN(0.0)
                                ? Double.compare(var4, 0.0)
                                : -1)
                        : 0;
        if (var33 > 0) {
            if (Double.isFinite(var4)) {
                double var41 = var4 * 0.15;
                ((SlothRotationDriver) instance).字懑 = var41;

                double var44 = ((double[]) var3)[0];

                double var47 = ((double[]) var3)[3];

                double var53 = (var44 + var47) * 0.5;

                double var56 = ((double[]) var3)[2];

                double var59 = ((double[]) var3)[5];

                double var65 = (var56 + var59) * 0.5;

                double var71 = Math.max(Math.hypot(var53, var65), 0.05);

                float var79 = ((float) Math.toDegrees(Math.atan2(var65, var53))) - 90.0F;

                float pitchToResult = pitchToBody(((double[]) var3)[4], var71);

                float pitchToResult2 = pitchToBody(((double[]) var3)[1], var71);

                float var90 = (pitchToResult + pitchToResult2) * 0.5F;

                double var93 = ((double[]) var3)[3];

                double var96 = ((double[]) var3)[0];

                float var108 = (float) Math.toDegrees(Math.atan2((var93 - var96) * 0.5, var71));
                float var109 = Math.max(0.2F, var108);

                float var113 = (pitchToResult2 - pitchToResult) * 0.5F;
                float var114 = Math.max(0.2F, var113);
                ((SlothRotationDriver) instance).字懚 = var109;
                ((SlothRotationDriver) instance).字懛 = var114;

                double var116 = ((double[]) var3)[1];

                double var119 = ((double[]) var3)[4];
                $vm$dbc745758592759c(
                        instance, var1, var2, var79, var90, var109, var114, var116, var119, var71);
                $vm$8a6c00820b049cbd(instance, var8);
                double var121 = ((SlothRotationDriver) instance).字憳;

                double var127 = ((SlothRotationDriver) instance).字憳 + 1.0;
                boolean var130 = ((SlothRotationDriver) instance).字懒;

                double var136 = distanceBody(var3) + 1.0;
                double var138 = Math.max(var9, var136);
                boolean rayHitsResult = rayHitsBody(var3, var1, var2, var138);
                boolean var141 = var130 | rayHitsResult;
                ((SlothRotationDriver) instance).字懒 = var141;
                double distanceResult = distanceBody(var3);

                double var146 = var9 + 0.3;
                int var148 =
                        distanceResult != var146
                                ? (!Double.isNaN(distanceResult) && !Double.isNaN(var146)
                                        ? Double.compare(distanceResult, var146)
                                        : -1)
                                : 0;
                boolean var149;
                var149 = var148 > 0;

                boolean var162;
                label60:
                {
                    ((SlothRotationDriver) instance).字懓 = var149;

                    float var159 =
                            $vm$e88d367c2ccf74b1(
                                    ((float) (distanceResult - 1.8)) / 1.5F, 0.0F, 1.0F);
                    ((SlothRotationDriver) instance).字懔 = var159;

                    if (((SlothRotationDriver) instance).字懒) {
                        int var161 = ((SlothRotationDriver) instance).字懕;
                        if (var8 > var161) {
                            var162 = false;
                            break label60;
                        }
                    }

                    var162 = true;
                }

                $vm$e58a5ea16c5bc9fa(instance, var162);
                $vm$945c6b0a4c3f3239(instance, var1, var2);
                int var163 = 0;

                while (true) {
                    double var164 = ((SlothRotationDriver) var29).字憴;
                    int var166 =
                            var164 != var127
                                    ? (!Double.isNaN(var164) && !Double.isNaN(var127)
                                            ? Double.compare(var164, var127)
                                            : 1)
                                    : 0;
                    if (var166 >= 0) {
                        break;
                    }

                    if (var163 >= 3) {
                        break;
                    }

                    double var171 = Math.max(((SlothRotationDriver) var29).字憴, var121);
                    $vm$38842264bc17af37(var29, var171, var20, var21, var26, var162);
                    var163 += 1;
                }

                if (var26 <= 1) {
                    float var175 = ((SlothRotationDriver) var29).字懖 * var109;
                    float var176 = var79 + var175;

                    double var178 = ((double[]) var3)[1];

                    double var181 = ((SlothRotationDriver) var29).字懗;

                    double var184 = ((double[]) var3)[4];

                    double var187 = ((double[]) var3)[1];
                    double var189 = var184 - var187;
                    double var191 = var181 * var189;

                    float pitchToResult3 = pitchToBody(var178 + var191, var71);
                    float var196 = -90.0F;

                    float var198 = $vm$e88d367c2ccf74b1(pitchToResult3, var196, 90.0F);
                    $vm$ba46e3e13dcb43dc(
                            var29, var121, var26, var20, var21, var3, var9, var79, var90, var109,
                            var114, var176, var198);
                }

                Object var199 = $vm$e46c6d1d157786c0(var29, var20, var21, var4, var6, var121);
                ((SlothRotationDriver) var29).字憳 = var127;
                return var199;
            }
        }

        float[] var36 = new float[2];

        var36[0] = var1;

        var36[1] = var2;
        return var36;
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

    public static int $vm$1d09362a5474fcbc(Object var0) {
        float var12 = ((SlothRotationDriver) var0).hand.字憖;

        float var18 = ((float) ((SlothRotationDriver) var0).random.nextGaussian()) * 0.8F;

        return Math.round($vm$e88d367c2ccf74b1(var12 + var18, 2.0F, 6.0F));
    }

    public static void $vm$38842264bc17af37(
            Object var0, double var1, float var3, float var4, int var5, boolean var6) {
        try {
            Object var23 = var0;
            double var16 = var1;
            boolean var22 = var6;

            if (((SlothRotationDriver) var0).字懨 != 0) {
                double var25 = ((SlothRotationDriver) var0).字憵;
                int var27 =
                        var1 != var25
                                ? (!Double.isNaN(var1) && !Double.isNaN(var25)
                                        ? Double.compare(var1, var25)
                                        : 1)
                                : 0;
                if (var27 >= 0) {
                    float var37 = ((SlothRotationDriver) var0).字懈;
                    float var38 = var3 + var37;
                    double var40 = ((SlothRotationDriver) var0).字憳;
                    double var42 = var1 - var40;
                    float var44 = $vm$8d853c512da36b0f(var0, var42);
                    float var45 = var38 + var44;
                    float var46 = ((SlothRotationDriver) var0).字應;
                    float var47 = var4 + var46;
                    double var49 = ((SlothRotationDriver) var0).字憳;
                    double var51 = var1 - var49;
                    float var53 = $vm$b87fe4bf2aa4cab8(var0, var51);
                    float var54 = var47 + var53;
                    float var55 = 0.0F;
                    float var56 = 0.0F;
                    SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver) var0).submoves;
                    int length = Array.getLength(submoves);

                    for (int var59 = 0; var59 < length; var59++) {
                        Object var60 = submoves[var59];

                        if (((SlothRotationDriver.Submove) var60).字憣) {
                            float[] rotation = ((SlothRotationDriver) var23).rotation;
                            SlothRotationDriver.Submove.positionBody(var60, var16, rotation);

                            float var65 = ((SlothRotationDriver) var23).rotation[0];
                            float var66 = ((SlothRotationDriver.Submove) var60).字憡;
                            float var67 = var65 - var66;
                            var45 += var67;

                            float var70 = ((SlothRotationDriver) var23).rotation[1];
                            float var71 = ((SlothRotationDriver.Submove) var60).字憢;
                            float var72 = var70 - var71;
                            var54 += var72;
                            float yawDelta = ((SlothRotationDriver.Submove) var60).yawDelta;

                            float var76 = ((SlothRotationDriver) var23).rotation[0];
                            float var77 = yawDelta - var76;
                            var55 += var77;
                            float pitchDelta = ((SlothRotationDriver.Submove) var60).pitchDelta;

                            float var81 = ((SlothRotationDriver) var23).rotation[1];
                            float var82 = pitchDelta - var81;
                            var56 += var82;
                        }
                    }

                    double var85 = ((SlothRotationDriver) var23).字憳 - var16;

                    double var90 = ((SlothRotationDriver) var23).hand.字慫;
                    double var92 = var85 + var90;
                    $vm$a5a44fc08cbb6a6d(var23, var92);

                    double var97 = ((SlothRotationDriver) var23).hand.字慬;
                    double var99 = var85 + var97;
                    float var101 = $vm$67233730d8992e8c(var23, var99);
                    float var102 = ((SlothRotationDriver) var23).字懯;

                    float var104 = ((SlothRotationDriver) var23).hand.字慯;
                    float var105 = ((SlothRotationDriver) var23).字懯;

                    float wrapResult = wrapBody(var45 - var105);
                    float var108 = var104 * wrapResult;

                    float var110 = (var102 + var108) + var55;
                    float var111 = ((SlothRotationDriver) var23).字懰;

                    float var113 = ((SlothRotationDriver) var23).hand.字慯;
                    float var114 = ((SlothRotationDriver) var23).字懰;
                    float var115 = var54 - var114;
                    float var116 = var113 * var115;

                    float var118 = (var111 + var116) + var56;
                    float var119 = ((SlothRotationDriver) var23).字懪;
                    float var120 = ((SlothRotationDriver) var23).字懖;
                    float var121 = ((SlothRotationDriver) var23).字懊;
                    float var122 = var120 + var121;
                    float var123 = ((SlothRotationDriver) var23).字懬;
                    float var124 = var122 * var123;
                    float var125 = var119 + var124;
                    float var126 = ((SlothRotationDriver) var23).字懮;
                    float var127 = ((SlothRotationDriver) var23).字懋;
                    float var128 = ((SlothRotationDriver) var23).字懭;
                    float var129 = var127 * var128;
                    float var130 = var126 + var129;

                    float wrapResult2 = wrapBody(var125 - var110);
                    float var133 = var130 - var118;
                    float var134 = $vm$d180bc4ed271bf9e(wrapResult2, var133);
                    double var135 = $vm$ec4b21aaa2eb7ff9(var23, var134, wrapResult2, var133);

                    float var138 = ((SlothRotationDriver) var23).random.nextFloat();
                    float var139 = ((SlothRotationDriver) var23).字懔;

                    float var141 = ((SlothRotationDriver) var23).hand.字憑;

                    float var145 = ((SlothRotationDriver) var23).hand.字憒 * 0.5F;
                    float var146 = $vm$3468376a03b4dafd(var139, var141, var145);
                    int var147 =
                            var138 != var146
                                    ? (!Float.isNaN(var138) && !Float.isNaN(var146)
                                            ? Float.compare(var138, var146)
                                            : 1)
                                    : 0;
                    boolean var148;
                    var148 = var147 < 0;

                    float var149 = $vm$d180bc4ed271bf9e(wrapResult2, var133);

                    float var152 = $vm$fce279ec92763294(var23, var149, wrapResult2, var133);
                    float var153 = 3.0F * var152;
                    int var154 =
                            var149 != var153
                                    ? (!Float.isNaN(var149) && !Float.isNaN(var153)
                                            ? Float.compare(var149, var153)
                                            : -1)
                                    : 0;
                    boolean var155;
                    var155 = var154 > 0;

                    float var156;
                    if (!var148 && !var155) {
                        var156 = (float) var135;
                    } else {
                        var156 = 0.0F;
                    }

                    float var157 = ((SlothRotationDriver) var23).字懫;

                    float var164 =
                            (float) (((double) ((SlothRotationDriver) var23).hand.字慫) + var135);
                    float var165 = var157 * var164;

                    float var167 = ((SlothRotationDriver) var23).hand.字慭;
                    float var168 = var165 * var167;
                    float var169 = wrapResult2 + var168;

                    float var171 = ((SlothRotationDriver) var23).字憾 * var156;
                    float var172 = var169 - var171;

                    float var174 = ((SlothRotationDriver) var23).hand.字慫;
                    float var175 = var101 * var174;

                    float var177 = ((SlothRotationDriver) var23).hand.字慮;
                    float var178 = var175 * var177;
                    float var179 = var133 + var178;

                    float var183 = (((SlothRotationDriver) var23).字憿 * var156) * 0.5F;
                    float var184 = var179 - var183;

                    float var186 = ((SlothRotationDriver) var23).hand.字憋;
                    float var191;
                    if (var22) {
                        float var188 = ((SlothRotationDriver) var23).hand.字慰;

                        float var190;
                        if (var5 <= 1) {
                            var190 = 0.8F;
                        } else {
                            var190 = 1.0F;
                        }

                        var191 = var188 * var190;
                    } else {
                        float var193 = ((SlothRotationDriver) var23).hand.字慱;
                        boolean var194 = ((SlothRotationDriver) var23).字懓;
                        float var195;
                        if (var194) {
                            var195 = 1.6F;
                        } else {
                            var195 = 1.0F;
                        }

                        var191 = var193 * var195;
                    }

                    float var196 = var186 * var191;
                    float var197 = Math.abs(var172);

                    float var199 = ((SlothRotationDriver) var23).字懬 * var196;
                    int var200 =
                            var197 != var199
                                    ? (!Float.isNaN(var197) && !Float.isNaN(var199)
                                            ? Float.compare(var197, var199)
                                            : -1)
                                    : 0;
                    boolean var201;
                    var201 = var200 > 0;

                    float var202 = Math.abs(var184);

                    float var204 = ((SlothRotationDriver) var23).字懭 * var196;

                    float var206 = ((SlothRotationDriver) var23).hand.字慲;
                    float var207 = var204 * var206;
                    int var208 =
                            var202 != var207
                                    ? (!Float.isNaN(var202) && !Float.isNaN(var207)
                                            ? Float.compare(var202, var207)
                                            : -1)
                                    : 0;
                    boolean var209;
                    var209 = var208 > 0;

                    if (!var201 && !var209) {
                        double var213 = $vm$011f1083b3f5da55(var23);

                        double rangeResult =
                                rangeBody(((SlothRotationDriver) var23).random, 0.5F, 1.0F);
                        double var222 = var213 * rangeResult;
                        double var224 = Math.max(1.2, var222);
                        double var226 = var16 + var224;
                        ((SlothRotationDriver) var23).字憴 = var226;

                        float var229 = ((SlothRotationDriver) var23).random.nextFloat();
                        float var230 = ((SlothRotationDriver) var23).字懔;

                        float var232 = ((SlothRotationDriver) var23).hand.字憐;

                        float var234 = ((SlothRotationDriver) var23).hand.字憒;
                        float var235 = $vm$3468376a03b4dafd(var230, var232, var234);
                        int var236 =
                                var229 != var235
                                        ? (!Float.isNaN(var229) && !Float.isNaN(var235)
                                                ? Float.compare(var229, var235)
                                                : 1)
                                        : 0;
                        if (var236 < 0) {
                            double var240 = $vm$011f1083b3f5da55(var23);

                            double rangeResult2 =
                                    rangeBody(((SlothRotationDriver) var23).random, 0.8F, 1.8F);
                            double var249 = var240 * rangeResult2;

                            float var253 = ((SlothRotationDriver) var23).字懔;

                            double var255 = 1.0F + var253;
                            double var257 = var249 * var255;
                            double var259 = Math.max(1.2, var257);
                            double var261 = var16 + var259;
                            ((SlothRotationDriver) var23).字憴 = var261;
                            double var264 = ((SlothRotationDriver) var23).字憴;
                            ((SlothRotationDriver) var23).字憶 = var264;
                        }

                        return;
                    }

                    if (!var209) {
                        float var269 = ((SlothRotationDriver) var23).random.nextFloat() * 0.6F;
                        var184 *= var269;
                    } else if (!var201) {
                        float rangeResult3 =
                                rangeBody(((SlothRotationDriver) var23).random, 0.2F, 0.7F);
                        var172 *= rangeResult3;
                    }

                    double var275 =
                            $vm$c9aa5aac1593744d(var23, var16, var172, var184, var5, var6, false);
                    if (var148) {
                        int var279 =
                                var275 != 0.0
                                        ? (!Double.isNaN(var275) && !Double.isNaN(0.0)
                                                ? Double.compare(var275, 0.0)
                                                : -1)
                                        : 0;
                        if (var279 > 0) {
                            double var280 = var16 + var275;
                            Random random = ((SlothRotationDriver) var23).random;

                            float var286 = ((SlothRotationDriver) var23).hand.字憓;

                            float var289 = ((SlothRotationDriver) var23).hand.字憔;

                            double rangeResult4 = rangeBody(random, var286, var289);
                            double var293 = var280 + rangeResult4;
                            ((SlothRotationDriver) var23).字憴 = var293;
                            double var296 = ((SlothRotationDriver) var23).字憴;
                            ((SlothRotationDriver) var23).字憶 = var296;
                            return;
                        }
                    }

                    ((SlothRotationDriver) var23).字憶 = var16;
                    if (var155) {
                        int var300 =
                                var275 != 0.0
                                        ? (!Double.isNaN(var275) && !Double.isNaN(0.0)
                                                ? Double.compare(var275, 0.0)
                                                : -1)
                                        : 0;
                        if (var300 > 0) {
                            double rangeResult5 =
                                    rangeBody(((SlothRotationDriver) var23).random, 0.7F, 0.9F);
                            double var308 = var275 * rangeResult5;
                            double var310 = var16 + var308;
                            ((SlothRotationDriver) var23).字憷 = var310;
                        }
                    }

                    float var319;
                    if (var155) {
                        Random random2 = ((SlothRotationDriver) var23).random;

                        float var314 = ((SlothRotationDriver) var23).hand.字慵;

                        float var318 = ((SlothRotationDriver) var23).hand.字慵 + 0.2F;
                        var319 = rangeBody(random2, var314, var318);
                    } else {
                        Random random3 = ((SlothRotationDriver) var23).random;

                        float var322 = ((SlothRotationDriver) var23).hand.字慴;

                        float var326 = ((SlothRotationDriver) var23).hand.字慴 + 0.25F;
                        var319 = rangeBody(random3, var322, var326);
                    }

                    int var329 =
                            var275 != 0.0
                                    ? (!Double.isNaN(var275) && !Double.isNaN(0.0)
                                            ? Double.compare(var275, 0.0)
                                            : -1)
                                    : 0;
                    double var336;
                    if (var329 > 0) {
                        double var332 = var319;
                        double var334 = var275 * var332;
                        var336 = Math.max(1.2, var334);
                    } else {
                        double var341 = $vm$011f1083b3f5da55(var23);

                        double rangeResult6 =
                                rangeBody(((SlothRotationDriver) var23).random, 0.5F, 1.0F);
                        double var350 = var341 * rangeResult6;
                        var336 = Math.max(1.2, var350);
                    }

                    double var352 = var16 + var336;
                    ((SlothRotationDriver) var23).字憴 = var352;
                    return;
                }
            }

            double var30 = var1 + 0.5;
            double var33 = ((SlothRotationDriver) var0).字憵;
            double var35 = Math.max(var30, var33);
            ((SlothRotationDriver) var0).字憴 = var35;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$729580c9dfec55a5(Object var0) {
        float var15 = (float) ((SlothRotationDriver) var0).random.nextGaussian();

        float var18 = ((SlothRotationDriver) var0).hand.字憘;

        float var21 = (var15 * var18) * 1.6F;
        float var22 = -0.6F;

        float var24 = $vm$e88d367c2ccf74b1(var21, var22, 0.6F);
        ((SlothRotationDriver) var0).字懘 = var24;

        float var27 = ((SlothRotationDriver) var0).hand.字憗;

        float var34 = ((float) ((SlothRotationDriver) var0).random.nextGaussian()) * 0.08F;

        float var38 = $vm$e88d367c2ccf74b1(var27 + var34, 0.3F, 0.88F);
        ((SlothRotationDriver) var0).字懙 = var38;
    }

    public static double $vm$81d7d267528157c2(Object var0) {
        Object var10 = var0;
        double var11 = 0.0;
        int var13 = 0;

        while (true) {
            if (var13 >= 3) {
                double var36 = (var11 / 3.0) * 1.8;

                double var39 = ((SlothRotationDriver) var10).字憸;
                double var41 = var36 * var39;
                double var43 = 1.0 + var41;
                double var45 = Math.min(8.0, var43);
                return Math.max(1.2, var45);
            }

            double var18 = ((SlothRotationDriver) var10).random.nextDouble();

            double var22 = Math.log(1.0 - var18);
            var11 -= var22;
            var13++;
        }
    }

    public static void $vm$8a6c00820b049cbd(Object var0, int var1) {
        float var14 = ((SlothRotationDriver) var0).字憸;

        float var21 = ((float) ((SlothRotationDriver) var0).random.nextGaussian()) * 0.01F;

        float var25 = $vm$e88d367c2ccf74b1(var14 + var21, 0.75F, 1.35F);
        ((SlothRotationDriver) var0).字憸 = var25;
        float var27 = ((SlothRotationDriver) var0).字憹;

        float var31 = ((SlothRotationDriver) var0).字憹;
        float var32 = 1.0F - var31;
        float var33 = 0.05F * var32;
        float var34 = var27 + var33;

        float var41 = ((float) ((SlothRotationDriver) var0).random.nextGaussian()) * 0.02F;

        float var45 = $vm$e88d367c2ccf74b1(var34 + var41, 0.75F, 1.35F);
        ((SlothRotationDriver) var0).字憹 = var45;

        if (var1 > 3) {
            float var48 = ((SlothRotationDriver) var0).random.nextFloat();

            int var50 =
                    var48 != 0.012F
                            ? (!Float.isNaN(var48) && !Float.isNaN(0.012F)
                                    ? Float.compare(var48, 0.012F)
                                    : 1)
                            : 0;
            if (var50 < 0) {
                $vm$729580c9dfec55a5(var0);
            }
        }

        float var52 = ((SlothRotationDriver) var0).字懖;

        float var55 = ((SlothRotationDriver) var0).字懘;
        float var57 = ((SlothRotationDriver) var0).字懖;
        float var58 = var55 - var57;
        float var59 = 0.08F * var58;
        float var60 = var52 + var59;

        float var67 = ((float) ((SlothRotationDriver) var0).random.nextGaussian()) * 0.012F;
        float var68 = var60 + var67;
        float var69 = -0.65F;

        float var71 = $vm$e88d367c2ccf74b1(var68, var69, 0.65F);
        ((SlothRotationDriver) var0).字懖 = var71;
        float var73 = ((SlothRotationDriver) var0).字懗;

        float var76 = ((SlothRotationDriver) var0).字懙;
        float var78 = ((SlothRotationDriver) var0).字懗;
        float var79 = var76 - var78;
        float var80 = 0.08F * var79;
        float var81 = var73 + var80;

        float var88 = ((float) ((SlothRotationDriver) var0).random.nextGaussian()) * 0.008F;

        float var92 = $vm$e88d367c2ccf74b1(var81 + var88, 0.25F, 0.9F);
        ((SlothRotationDriver) var0).字懗 = var92;
    }

    public static void $vm$945c6b0a4c3f3239(Object var0, float var1, float var2) {
        try {
            float var16 = ((SlothRotationDriver) var0).字憾;
            ((SlothRotationDriver) var0).字懀 = var16;
            float var18 = ((SlothRotationDriver) var0).字憿;
            ((SlothRotationDriver) var0).字懁 = var18;

            double var23 = ((SlothRotationDriver) var0).字憳 + 0.5;
            double var25 = ((SlothRotationDriver) var0).字憶;
            int var27 =
                    var23 != var25
                            ? (!Double.isNaN(var23) && !Double.isNaN(var25)
                                    ? Double.compare(var23, var25)
                                    : 1)
                            : 0;
            if (var27 < 0) {
                float var31 = ((SlothRotationDriver) var0).字懂 * 0.3F;
                ((SlothRotationDriver) var0).字懂 = var31;

                float var35 = ((SlothRotationDriver) var0).字懃 * 0.3F;
                ((SlothRotationDriver) var0).字懃 = var35;
                float var37 = ((SlothRotationDriver) var0).字憾;

                float var41 = ((SlothRotationDriver) var0).hand.字憕;
                float var42 = 1.0F - var41;
                float var43 = var37 * var42;
                ((SlothRotationDriver) var0).字憾 = var43;
                float var45 = ((SlothRotationDriver) var0).字憿;

                float var49 = ((SlothRotationDriver) var0).hand.字憕;
                float var50 = 1.0F - var49;
                float var51 = var45 * var50;
                ((SlothRotationDriver) var0).字憿 = var51;
                float var53 = ((SlothRotationDriver) var0).字憾;
                ((SlothRotationDriver) var0).字懄 = var53;
                float var55 = ((SlothRotationDriver) var0).字憿;
                ((SlothRotationDriver) var0).字懅 = var55;
                float var56 = ((SlothRotationDriver) var0).字憾;
                float var57 = ((SlothRotationDriver) var0).字憿;
                float var58 = $vm$d180bc4ed271bf9e(var56, var57);

                int var60 =
                        var58 != 0.05F
                                ? (!Float.isNaN(var58) && !Float.isNaN(0.05F)
                                        ? Float.compare(var58, 0.05F)
                                        : 1)
                                : 0;
                if (var60 < 0) {
                    ((SlothRotationDriver) var0).字憿 = 0.0F;
                    ((SlothRotationDriver) var0).字憾 = 0.0F;
                }
            } else {
                float var64 = 0.0F;
                float var65 = 0.0F;

                if (((SlothRotationDriver) var0).字懨 > 0) {
                    double var67 = ((SlothRotationDriver) var0).字憳;
                    double var69 = ((SlothRotationDriver) var0).字憵;
                    int var71 =
                            var67 != var69
                                    ? (!Double.isNaN(var67) && !Double.isNaN(var69)
                                            ? Double.compare(var67, var69)
                                            : -1)
                                    : 0;
                    if (var71 >= 0) {
                        double var76 = ((SlothRotationDriver) var0).字憳 + 0.5;
                        double var78 = ((SlothRotationDriver) var0).字憷;
                        int var80 =
                                var76 != var78
                                        ? (!Double.isNaN(var76) && !Double.isNaN(var78)
                                                ? Double.compare(var76, var78)
                                                : -1)
                                        : 0;
                        if (var80 >= 0) {
                            double var84 = ((SlothRotationDriver) var0).hand.字慫;
                            $vm$a5a44fc08cbb6a6d(var0, var84);

                            float var87 = ((SlothRotationDriver) var0).hand.字憆;
                            float var88 = ((SlothRotationDriver) var0).字懫;
                            float var89 = var87 * var88;

                            float var91 = ((SlothRotationDriver) var0).hand.字憇;

                            double var95 = ((SlothRotationDriver) var0).hand.字慬;
                            float var97 = $vm$67233730d8992e8c(var0, var95);
                            float var98 = var91 * var97;
                            float var99 = 0.0F;
                            float var100 = 0.0F;
                            SlothRotationDriver.Submove[] submoves =
                                    ((SlothRotationDriver) var0).submoves;
                            int length = Array.getLength(submoves);

                            for (int var103 = 0; var103 < length; var103++) {
                                Object var104 = submoves[var103];

                                if (((SlothRotationDriver.Submove) var104).字憣) {
                                    float yawDelta =
                                            ((SlothRotationDriver.Submove) var104).yawDelta;
                                    float var107 = ((SlothRotationDriver.Submove) var104).字憡;
                                    float var108 = yawDelta - var107;
                                    var99 += var108;
                                    float pitchDelta =
                                            ((SlothRotationDriver.Submove) var104).pitchDelta;
                                    float var110 = ((SlothRotationDriver.Submove) var104).字憢;
                                    float var111 = pitchDelta - var110;
                                    var100 += var111;
                                }
                            }

                            float var112 = ((SlothRotationDriver) var0).字懯;

                            float var114 = ((SlothRotationDriver) var0).hand.字慯;
                            float var115 = ((SlothRotationDriver) var0).字懈;
                            float var116 = var1 + var115;
                            float var117 = ((SlothRotationDriver) var0).字懯;

                            float wrapResult = wrapBody(var116 - var117);
                            float var120 = var114 * wrapResult;

                            float var122 = (var112 + var120) + var99;
                            float var123 = ((SlothRotationDriver) var0).字懰;

                            float var125 = ((SlothRotationDriver) var0).hand.字慯;
                            float var126 = ((SlothRotationDriver) var0).字應;
                            float var127 = var2 + var126;
                            float var128 = ((SlothRotationDriver) var0).字懰;
                            float var129 = var127 - var128;
                            float var130 = var125 * var129;

                            float var132 = (var123 + var130) + var100;
                            float var133 = ((SlothRotationDriver) var0).字懬;

                            float var135 = ((SlothRotationDriver) var0).hand.字憊;
                            float var136 = var133 * var135;
                            float var137 = ((SlothRotationDriver) var0).字懭;

                            float var139 = ((SlothRotationDriver) var0).hand.字憊;
                            float var140 = var137 * var139;
                            float var141 = ((SlothRotationDriver) var0).字懪;
                            float var142 = ((SlothRotationDriver) var0).字懖;
                            float var143 = ((SlothRotationDriver) var0).字懊;
                            float var144 = var142 + var143;
                            float var145 = ((SlothRotationDriver) var0).字懬;
                            float var146 = var144 * var145;

                            float wrapResult2 = wrapBody((var141 + var146) - var122);
                            float var150 = ((SlothRotationDriver) var0).字懮;
                            float var151 = ((SlothRotationDriver) var0).字懋;
                            float var152 = ((SlothRotationDriver) var0).字懭;
                            float var153 = var151 * var152;

                            float var155 = (var150 + var153) - var132;

                            float var157 = ((SlothRotationDriver) var0).hand.字憈;
                            float var158 = -var136;
                            float var159 = $vm$e88d367c2ccf74b1(wrapResult2, var158, var136);
                            float var160 = var157 * var159;
                            var64 = var89 + var160;

                            float var162 = ((SlothRotationDriver) var0).hand.字憈;

                            float var164 = ((SlothRotationDriver) var0).hand.字憉;
                            float var165 = var162 * var164;
                            float var166 = -var140;
                            float var167 = $vm$e88d367c2ccf74b1(var155, var166, var140);
                            float var168 = var165 * var167;
                            var65 = var98 + var168;
                        }
                    }
                }

                float var170 = ((SlothRotationDriver) var0).hand.字憏;

                float var173 = var170 * var170;

                float var179 = (float) Math.sqrt((double) (1.0F - var173));
                float var181 = ((SlothRotationDriver) var0).字懂;
                float var182 = var170 * var181;

                float var187 = (float) ((SlothRotationDriver) var0).random.nextGaussian();
                float var188 = var179 * var187;

                float var191 = ((SlothRotationDriver) var0).hand.字憎;
                float var192 = var188 * var191;
                float var194 = ((SlothRotationDriver) var0).字憹;
                float var195 = var192 * var194;
                float var196 = var182 + var195;
                ((SlothRotationDriver) var0).字懂 = var196;
                float var198 = ((SlothRotationDriver) var0).字懃;
                float var199 = var170 * var198;

                float var204 = (float) ((SlothRotationDriver) var0).random.nextGaussian();
                float var205 = var179 * var204;

                float var208 = ((SlothRotationDriver) var0).hand.字憎;

                float var211 = (var205 * var208) * 0.5F;
                float var213 = ((SlothRotationDriver) var0).字憹;
                float var214 = var211 * var213;
                float var215 = var199 + var214;
                ((SlothRotationDriver) var0).字懃 = var215;
                float var217 = ((SlothRotationDriver) var0).字懄;
                float var219 = ((SlothRotationDriver) var0).字懂;
                float var220 = var64 + var219;
                float var222 = ((SlothRotationDriver) var0).字懄;
                float var223 = var220 - var222;

                float var226 = ((SlothRotationDriver) var0).hand.字憌;
                float var227 = var223 * var226;
                float var228 = var217 + var227;
                ((SlothRotationDriver) var0).字懄 = var228;
                float var230 = ((SlothRotationDriver) var0).字懅;
                float var232 = ((SlothRotationDriver) var0).字懃;
                float var233 = var65 + var232;
                float var235 = ((SlothRotationDriver) var0).字懅;
                float var236 = var233 - var235;

                float var239 = ((SlothRotationDriver) var0).hand.字憍;
                float var240 = var236 * var239;
                float var241 = var230 + var240;
                ((SlothRotationDriver) var0).字懅 = var241;
                float var243 = ((SlothRotationDriver) var0).字憾;
                float var245 = ((SlothRotationDriver) var0).字懄;
                float var247 = ((SlothRotationDriver) var0).字憾;
                float var248 = var245 - var247;

                float var251 = ((SlothRotationDriver) var0).hand.字憌;
                float var252 = var248 * var251;
                float var253 = var243 + var252;
                ((SlothRotationDriver) var0).字憾 = var253;
                float var255 = ((SlothRotationDriver) var0).字憿;
                float var257 = ((SlothRotationDriver) var0).字懅;
                float var259 = ((SlothRotationDriver) var0).字憿;
                float var260 = var257 - var259;

                float var263 = ((SlothRotationDriver) var0).hand.字憍;
                float var264 = var260 * var263;
                float var265 = var255 + var264;
                ((SlothRotationDriver) var0).字憿 = var265;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$ba46e3e13dcb43dc(
            Object var0,
            double var1,
            int var3,
            float var4,
            float var5,
            Object var6,
            double var7,
            float var9,
            float var10,
            float var11,
            float var12,
            float var13,
            float var14) {
        try {
            Object var37 = var0;
            double var24 = var1;
            SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver) var0).submoves;
            int length = Array.getLength(submoves);

            for (int var41 = 0; var41 < length; var41++) {
                Object var42 = submoves[var41];

                if (((SlothRotationDriver.Submove) var42).字憣) {
                    if (((SlothRotationDriver.Submove) var42).字憤) {
                        return;
                    }
                }
            }

            int var47 = Math.max((byte) 0, var3);

            double var49 = 1 + var47;
            float var51 = ((SlothRotationDriver) var0).字懈;
            float var52 = var4 + var51;

            float var55 = $vm$8d853c512da36b0f(var0, 1.0);
            float var56 = var52 + var55;
            float var57 = ((SlothRotationDriver) var0).字憾;

            float var62 = (float) (var49 - 1.0);
            float var63 = var57 * var62;
            float var64 = var56 + var63;
            float var65 = ((SlothRotationDriver) var0).字應;
            float var66 = var5 + var65;

            float var69 = $vm$b87fe4bf2aa4cab8(var0, 1.0);
            float var70 = var66 + var69;
            float var71 = ((SlothRotationDriver) var0).字憿;

            float var76 = (float) (var49 - 1.0);
            float var77 = var71 * var76;
            float var78 = var70 + var77;
            float var79 = 0.0F;
            float var80 = 0.0F;
            SlothRotationDriver.Submove[] submoves2 = ((SlothRotationDriver) var0).submoves;
            int length2 = Array.getLength(submoves2);

            for (int var83 = 0; var83 < length2; var83++) {
                Object var84 = submoves2[var83];

                if (((SlothRotationDriver.Submove) var84).字憣) {
                    double var86 = var24 + var49;
                    float[] rotation = ((SlothRotationDriver) var37).rotation;
                    SlothRotationDriver.Submove.positionBody(var84, var86, rotation);

                    float var91 = ((SlothRotationDriver) var37).rotation[0];
                    float var92 = ((SlothRotationDriver.Submove) var84).字憡;
                    float var93 = var91 - var92;
                    var64 += var93;

                    float var96 = ((SlothRotationDriver) var37).rotation[1];
                    float var97 = ((SlothRotationDriver.Submove) var84).字憢;
                    float var98 = var96 - var97;
                    var78 += var98;
                    float yawDelta = ((SlothRotationDriver.Submove) var84).yawDelta;

                    float var102 = ((SlothRotationDriver) var37).rotation[0];
                    float var103 = yawDelta - var102;
                    var79 += var103;
                    float pitchDelta = ((SlothRotationDriver.Submove) var84).pitchDelta;

                    float var107 = ((SlothRotationDriver) var37).rotation[1];
                    float var108 = pitchDelta - var107;
                    var80 += var108;
                }
            }

            if (!rayHitsBody(var6, var64, var78, var7)) {
                float var110 = var64 + var79;
                float var111 = var78 + var80;

                float wrapResult = wrapBody(var110 - var9);

                float var117 = (-var11) * 0.55F;

                float var119 = var11 * 0.55F;
                float var120 = $vm$e88d367c2ccf74b1(wrapResult, var117, var119);
                float var121 = var9 + var120;

                float var123 = var12 * 0.55F;
                float var124 = var10 - var123;

                float var126 = var12 * 0.55F;
                float var127 = var10 + var126;
                float var128 = $vm$e88d367c2ccf74b1(var111, var124, var127);

                float rangeResult = rangeBody(((SlothRotationDriver) var37).random, 0.0F, 0.6F);

                float var136 = wrapBody(var13 - var121) * rangeResult;
                float var137 = var121 + var136;

                float var140 = (var14 - var128) * rangeResult;
                float var141 = var128 + var140;

                float wrapResult2 = wrapBody(var137 - var110);
                float var144 = var141 - var111;
                float var145 = $vm$d180bc4ed271bf9e(wrapResult2, var144);
                double var146 = var145;
                double var148 = ((SlothRotationDriver) var37).字懑;
                int var150 =
                        var146 != var148
                                ? (!Double.isNaN(var146) && !Double.isNaN(var148)
                                        ? Double.compare(var146, var148)
                                        : -1)
                                : 0;
                if (var150 >= 0) {
                    float var155;
                    if (var3 > 1) {
                        var155 = rangeBody(((SlothRotationDriver) var37).random, 3.2F, 4.4F);
                    } else if (var3 > 0) {
                        var155 = rangeBody(((SlothRotationDriver) var37).random, 2.6F, 3.6F);
                    } else {
                        var155 = rangeBody(((SlothRotationDriver) var37).random, 2.0F, 2.8F);
                    }

                    float var163 = 1.875F * var145;

                    float var165 = ((SlothRotationDriver) var37).hand.字慸;
                    float var166 = var163 / var165;

                    double var168 = Math.max(var155, var166);

                    double var176 =
                            ((double) ((SlothRotationDriver) var37).random.nextFloat()) * 0.3;
                    double var178 = var24 + var176;

                    float var186 =
                            ((float) ((SlothRotationDriver) var37).random.nextGaussian()) * 0.05F;
                    float var187 = 1.0F + var186;
                    float var188 = wrapResult2 * var187;
                    float var189 = var144 * var187;

                    if ($vm$d2cbf4db5297b6f5(var37, var178, var168, var188, var189, true) != null) {
                        double var193 = ((SlothRotationDriver) var37).字憴;

                        double rangeResult2 =
                                rangeBody(((SlothRotationDriver) var37).random, 0.6F, 0.9F);
                        double var202 = var168 * rangeResult2;
                        double var204 = var178 + var202;
                        double var206 = Math.max(var193, var204);
                        ((SlothRotationDriver) var37).字憴 = var206;
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static float $vm$d180bc4ed271bf9e(float var0, float var1) {
        float var14 = var0 * var0;
        float var16 = var1 * var1;

        return (float) Math.sqrt((double) (var14 + var16));
    }

    public static void $vm$dbc745758592759c(
            Object var0,
            float var1,
            float var2,
            float var3,
            float var4,
            float var5,
            float var6,
            double var7,
            double var9,
            double var11) {
        float var35;
        float var36;
        float var47;
        float var56;
        var35 = 0.0F;
        var36 = 0.0F;
        int var37 = ((SlothRotationDriver) var0).字懨;
        label41:
        if (var37 > 0) {
            float[] var38 = ((SlothRotationDriver) var0).字懜;
            int var39 = ((SlothRotationDriver) var0).字懧;
            float var40 = var38[var39];
            float[] var41 = ((SlothRotationDriver) var0).字懝;
            int var42 = ((SlothRotationDriver) var0).字懧;
            float var43 = var41[var42];

            float wrapResult = wrapBody(var3 - var40);
            var47 = var40 + wrapResult;
            float[] var48 = ((SlothRotationDriver) var0).字懢;
            int var49 = ((SlothRotationDriver) var0).字懧;
            float var50 = var48[var49];
            float[] var51 = ((SlothRotationDriver) var0).字懢;
            int var52 = ((SlothRotationDriver) var0).字懧;
            float var53 = var51[var52];

            float wrapResult2 = wrapBody(var1 - var53);
            var56 = var50 + wrapResult2;
            var35 = var47 - var40;
            var36 = var4 - var43;
            float var57 = Math.abs(var35);

            int var59 =
                    var57 != 45.0F
                            ? (!Float.isNaN(var57) && !Float.isNaN(45.0F)
                                    ? Float.compare(var57, 45.0F)
                                    : -1)
                            : 0;
            if (var59 <= 0) {
                float var60 = Math.abs(var36);

                int var62 =
                        var60 != 45.0F
                                ? (!Float.isNaN(var60) && !Float.isNaN(45.0F)
                                        ? Float.compare(var60, 45.0F)
                                        : -1)
                                : 0;
                if (var62 <= 0) {
                    break label41;
                }
            }

            var35 = 0.0F;
            var36 = var35;

            ((SlothRotationDriver) var0).字懩 = 0.0F;
        } else {
            var56 = var1;

            float wrapResult3 = wrapBody(var3 - var1);
            var47 = var1 + wrapResult3;
        }

        float var68 = ((SlothRotationDriver) var0).字懩;

        float var71 = ((SlothRotationDriver) var0).字懩;
        float var72 = var35 - var71;
        float var73 = 0.5F * var72;
        float var74 = var68 + var73;
        ((SlothRotationDriver) var0).字懩 = var74;

        int var80 = (((SlothRotationDriver) var0).字懧 + 1) % 16;
        ((SlothRotationDriver) var0).字懧 = var80;

        int var85 = ((SlothRotationDriver) var0).字懨 + 1;
        int var86 = Math.min((byte) 16, var85);
        ((SlothRotationDriver) var0).字懨 = var86;
        float[] var87 = ((SlothRotationDriver) var0).字懜;
        int var88 = ((SlothRotationDriver) var0).字懧;
        var87[var88] = var47;
        float[] var89 = ((SlothRotationDriver) var0).字懝;
        int var90 = ((SlothRotationDriver) var0).字懧;
        var89[var90] = var4;
        float[] var91 = ((SlothRotationDriver) var0).字懞;
        int var92 = ((SlothRotationDriver) var0).字懧;
        float var93 = ((SlothRotationDriver) var0).字懩;
        var91[var92] = var93;
        float[] var94 = ((SlothRotationDriver) var0).字懟;
        int var95 = ((SlothRotationDriver) var0).字懧;
        var94[var95] = var36;
        float[] var96 = ((SlothRotationDriver) var0).字懠;
        int var97 = ((SlothRotationDriver) var0).字懧;
        var96[var97] = var5;
        float[] var98 = ((SlothRotationDriver) var0).字懡;
        int var99 = ((SlothRotationDriver) var0).字懧;
        var98[var99] = var6;
        float[] var100 = ((SlothRotationDriver) var0).字懢;
        int var101 = ((SlothRotationDriver) var0).字懧;
        var100[var101] = var56;
        float[] var102 = ((SlothRotationDriver) var0).字懣;
        int var103 = ((SlothRotationDriver) var0).字懧;
        var102[var103] = var2;
        double[] var104 = ((SlothRotationDriver) var0).字懤;
        int var105 = ((SlothRotationDriver) var0).字懧;
        var104[var105] = var7;
        double[] var106 = ((SlothRotationDriver) var0).字懥;
        int var107 = ((SlothRotationDriver) var0).字懧;
        var106[var107] = var9;
        double[] var108 = ((SlothRotationDriver) var0).字懦;
        int var109 = ((SlothRotationDriver) var0).字懧;
        var108[var109] = var11;
    }

    public static Object $vm$e46c6d1d157786c0(
            Object var0, float var1, float var2, double var3, double var5, double var7) {
        try {
            Object var26 = var0;
            double var20 = var3;
            double var22 = var5;
            double var24 = var7;

            double var29 = var7 + 1.0;

            if (!Double.isFinite(var5)) {
                var22 = 60.0;
            }

            double var42;
            label165:
            {
                double var38 = Math.min(1000.0, var22);
                double var40 = Math.max(10.0, var38);
                var42 = 20.0 / var40;
                double var44 = ((SlothRotationDriver) var0).字懆;

                double var48 = var7 - 1.0;
                int var50 =
                        var44 != var48
                                ? (!Double.isNaN(var44) && !Double.isNaN(var48)
                                        ? Double.compare(var44, var48)
                                        : -1)
                                : 0;
                if (var50 >= 0) {
                    double var51 = ((SlothRotationDriver) var0).字懆;
                    int var53 =
                            var51 != var29
                                    ? (!Double.isNaN(var51) && !Double.isNaN(var29)
                                            ? Double.compare(var51, var29)
                                            : -1)
                                    : 0;
                    if (var53 < 0) {
                        break label165;
                    }
                }

                double var58 = ((SlothRotationDriver) var0).random.nextDouble() * var42;
                double var60 = var7 - var58;
                ((SlothRotationDriver) var0).字懆 = var60;
                ((SlothRotationDriver) var0).字懇 = var42;
            }

            float var62 = 0.0F;
            float var63 = 0.0F;
            float var64 = ((SlothRotationDriver) var0).字憺;
            float var65 = ((SlothRotationDriver) var0).字憻;
            float var66 = $vm$d180bc4ed271bf9e(var64, var65);

            int var68 =
                    var66 != 0.0F
                            ? (!Float.isNaN(var66) && !Float.isNaN(0.0F)
                                    ? Float.compare(var66, 0.0F)
                                    : -1)
                            : 0;
            if (var68 > 0) {
                float var70 = ((SlothRotationDriver) var0).hand.字憅;

                float var73 = var70 * var70;

                float var79 = (float) Math.sqrt((double) (1.0F - var73));
                float var81 = ((SlothRotationDriver) var0).字憼;
                float var82 = var70 * var81;

                float var87 = (float) ((SlothRotationDriver) var0).random.nextGaussian();
                float var88 = var79 * var87;
                float var89 = var82 + var88;
                ((SlothRotationDriver) var0).字憼 = var89;
                float var91 = ((SlothRotationDriver) var0).字憽;
                float var92 = var70 * var91;

                float var97 = (float) ((SlothRotationDriver) var0).random.nextGaussian();
                float var98 = var79 * var97;
                float var99 = var92 + var98;
                ((SlothRotationDriver) var0).字憽 = var99;

                float var101 = ((SlothRotationDriver) var0).hand.字憄;
                float var102 = var66 * var101;
                float var103 = ((SlothRotationDriver) var0).字憹;
                float var104 = var102 * var103;
                float var105 = ((SlothRotationDriver) var0).字憼;
                var62 = var104 * var105;

                float var107 = ((SlothRotationDriver) var0).hand.字憄;
                float var108 = var66 * var107;
                float var109 = ((SlothRotationDriver) var0).字憹;
                float var110 = var108 * var109;
                float var111 = ((SlothRotationDriver) var0).字憽;

                var63 = (var110 * var111) * 0.5F;
            } else {
                ((SlothRotationDriver) var0).字憽 = 0.0F;
                ((SlothRotationDriver) var0).字憼 = 0.0F;
            }

            float var117 = var1;
            float var118 = var2;
            float var119 = 0.0F;
            float var120 = 0.0F;
            int var121 = 0;

            while (true) {
                double var122 = ((SlothRotationDriver) var26).字懆;
                double var124 = ((SlothRotationDriver) var26).字懇;
                double var126 = var122 + var124;
                int var128 =
                        var126 != var29
                                ? (!Double.isNaN(var126) && !Double.isNaN(var29)
                                        ? Double.compare(var126, var29)
                                        : 1)
                                : 0;
                if (var128 >= 0) {
                    break;
                }

                if (var121 >= 60) {
                    break;
                }

                double var130 = ((SlothRotationDriver) var26).字懆;

                double var134 = var24 - 1.0;
                double var136 = Math.max(var130, var134);
                double var139 = ((SlothRotationDriver) var26).字懆;
                double var142 = ((SlothRotationDriver) var26).字懇;
                double var144 = var139 + var142;
                ((SlothRotationDriver) var26).字懆 = var144;

                double var148 = ((SlothRotationDriver) var26).random.nextGaussian();

                double var153 = ((SlothRotationDriver) var26).hand.字憙;

                double var157 = Math.exp(var148 * var153);
                double var159 = var42 * var157;
                ((SlothRotationDriver) var26).字懇 = var159;

                float var162 = ((SlothRotationDriver) var26).random.nextFloat();

                int var164 =
                        var162 != 0.01F
                                ? (!Float.isNaN(var162) && !Float.isNaN(0.01F)
                                        ? Float.compare(var162, 0.01F)
                                        : 1)
                                : 0;
                if (var164 < 0) {
                    double var166 = ((SlothRotationDriver) var26).字懇;

                    double rangeResult =
                            rangeBody(((SlothRotationDriver) var26).random, 2.0F, 4.0F);
                    double var175 = var166 * rangeResult;
                    ((SlothRotationDriver) var26).字懇 = var175;
                }

                double var179 = ((SlothRotationDriver) var26).字懆 - var24;

                double var183 = ((SlothRotationDriver) var26).字懆 - var136;
                float var185 = $vm$8d853c512da36b0f(var26, var179);
                float var186 = $vm$b87fe4bf2aa4cab8(var26, var179);

                double var189 = ((double) var62) * var183;

                double var192 = ((SlothRotationDriver) var26).字懈;
                double var194 = var189 + var192;
                double var196 = var185;
                double var198 = var194 + var196;
                double var200 = var119;
                double var202 = var198 - var200;

                double var206 = ((double) var63) * var183;

                double var209 = ((SlothRotationDriver) var26).字應;
                double var211 = var206 + var209;
                double var213 = var186;
                double var215 = var211 + var213;
                double var217 = var120;
                double var219 = var215 - var217;

                ((SlothRotationDriver) var26).字應 = 0.0F;
                ((SlothRotationDriver) var26).字懈 = 0.0F;
                var119 = var185;
                var120 = var186;
                SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver) var26).submoves;
                int length = Array.getLength(submoves);

                for (int var226 = 0; var226 < length; var226 += 1) {
                    Object var227 = submoves[var226];

                    if (((SlothRotationDriver.Submove) var227).字憣) {
                        double var229 = ((SlothRotationDriver) var26).字懆;
                        float[] rotation = ((SlothRotationDriver) var26).rotation;
                        SlothRotationDriver.Submove.positionBody(var227, var229, rotation);

                        float var234 = ((SlothRotationDriver) var26).rotation[0];
                        float var235 = ((SlothRotationDriver.Submove) var227).字憡;

                        double var237 = var234 - var235;
                        var202 += var237;

                        float var241 = ((SlothRotationDriver) var26).rotation[1];
                        float var242 = ((SlothRotationDriver.Submove) var227).字憢;

                        double var244 = var241 - var242;
                        var219 += var244;

                        float var248 = ((SlothRotationDriver) var26).rotation[0];
                        ((SlothRotationDriver.Submove) var227).字憡 = var248;

                        float var251 = ((SlothRotationDriver) var26).rotation[1];
                        ((SlothRotationDriver.Submove) var227).字憢 = var251;
                    }
                }

                double var253 = ((SlothRotationDriver) var26).字懏;
                double var256 = ((SlothRotationDriver) var26).字懑;
                double var258 = var202 / var256;
                double var260 = var253 + var258;
                ((SlothRotationDriver) var26).字懏 = var260;
                double var263 = ((SlothRotationDriver) var26).字懐;
                double var266 = ((SlothRotationDriver) var26).字懑;
                double var268 = var219 / var266;
                double var270 = var263 + var268;
                ((SlothRotationDriver) var26).字懐 = var270;

                double var274 = Math.floor(((SlothRotationDriver) var26).字懏);

                double var278 = Math.floor(((SlothRotationDriver) var26).字懐);

                double var283 = ((SlothRotationDriver) var26).字懏 - var274;
                ((SlothRotationDriver) var26).字懏 = var283;

                double var288 = ((SlothRotationDriver) var26).字懐 - var278;
                ((SlothRotationDriver) var26).字懐 = var288;

                int var292 =
                        var274 != 0.0
                                ? (!Double.isNaN(var274) && !Double.isNaN(0.0)
                                        ? Double.compare(var274, 0.0)
                                        : -1)
                                : 0;
                if (var292 != 0) {
                    float var297 = ((float) (var274 * var20)) * 0.15F;
                    var117 += var297;
                }

                int var300 =
                        var278 != 0.0
                                ? (!Double.isNaN(var278) && !Double.isNaN(0.0)
                                        ? Double.compare(var278, 0.0)
                                        : -1)
                                : 0;
                if (var300 != 0) {
                    float var305 = ((float) (var278 * var20)) * 0.15F;
                    float var306 = var118 + var305;
                    float var307 = -90.0F;

                    var118 = $vm$e88d367c2ccf74b1(var306, var307, 90.0F);
                }

                var121++;
            }

            float var310 = ((SlothRotationDriver) var26).字懈;

            float var315 = $vm$8d853c512da36b0f(var26, 1.0) - var119;
            float var316 = var310 + var315;
            ((SlothRotationDriver) var26).字懈 = var316;
            float var318 = ((SlothRotationDriver) var26).字應;

            float var323 = $vm$b87fe4bf2aa4cab8(var26, 1.0) - var120;
            float var324 = var318 + var323;
            ((SlothRotationDriver) var26).字應 = var324;
            SlothRotationDriver.Submove[] submoves2 = ((SlothRotationDriver) var26).submoves;
            int length2 = Array.getLength(submoves2);

            for (int var327 = 0; var327 < length2; var327 += 1) {
                Object var328 = submoves2[var327];

                if (((SlothRotationDriver.Submove) var328).字憣) {
                    double endResult = SlothRotationDriver.Submove.endBody(var328);
                    double var332 = ((SlothRotationDriver) var26).字懆;
                    int var334 =
                            endResult != var332
                                    ? (!Double.isNaN(endResult) && !Double.isNaN(var332)
                                            ? Double.compare(endResult, var332)
                                            : 1)
                                    : 0;
                    if (var334 <= 0) {
                        ((SlothRotationDriver.Submove) var328).字憣 = false;
                    }
                }
            }

            float var336 = var117 - var1;
            ((SlothRotationDriver) var26).字憺 = var336;
            float var337 = var118 - var2;
            ((SlothRotationDriver) var26).字憻 = var337;

            float[] var339 = new float[2];

            var339[0] = var117;

            var339[1] = var118;
            return var339;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$e58a5ea16c5bc9fa(Object var0, boolean var1) {
        boolean var11 = var1;
        float var13 = -1.0F;

        float var15 = ((SlothRotationDriver) var0).hand.字憃;
        float var16 = ((SlothRotationDriver) var0).字憸;
        float var17 = var15 * var16;

        float var23 = (float) Math.exp((double) (var13 / var17));

        float var26 = var23 * var23;

        float var32 = (float) Math.sqrt((double) (1.0F - var26));
        float var34 = ((SlothRotationDriver) var0).字懌;
        float var35 = var23 * var34;

        float var40 = (float) ((SlothRotationDriver) var0).random.nextGaussian();
        float var41 = var32 * var40;
        float var42 = var35 + var41;
        ((SlothRotationDriver) var0).字懌 = var42;
        float var44 = ((SlothRotationDriver) var0).字懍;
        float var45 = var23 * var44;

        float var50 = (float) ((SlothRotationDriver) var0).random.nextGaussian();
        float var51 = var32 * var50;
        float var52 = var45 + var51;
        ((SlothRotationDriver) var0).字懍 = var52;
        float var54 = ((SlothRotationDriver) var0).字懎;
        float var57;
        if (var11) {
            var57 = ((SlothRotationDriver) var0).hand.字憂;
        } else {
            var57 = 1.0F;
        }

        float var59 = ((SlothRotationDriver) var0).字懎;
        float var60 = var57 - var59;
        float var61;
        if (var11) {
            var61 = 0.45F;
        } else {
            var61 = 0.12F;
        }

        float var62 = var60 * var61;
        float var63 = var54 + var62;
        ((SlothRotationDriver) var0).字懎 = var63;
        float var65 = ((SlothRotationDriver) var0).字懊;
        float var67 = ((SlothRotationDriver) var0).字懌;

        float var70 = ((SlothRotationDriver) var0).hand.字憀;
        float var71 = var67 * var70;
        float var73 = ((SlothRotationDriver) var0).字懎;
        float var74 = var71 * var73;
        float var76 = ((SlothRotationDriver) var0).字懊;
        float var77 = var74 - var76;

        float var79 = 1.0F - var23;

        float var82 = (var77 * var79) * 2.0F;
        float var83 = var65 + var82;
        ((SlothRotationDriver) var0).字懊 = var83;
        float var85 = ((SlothRotationDriver) var0).字懋;
        float var87 = ((SlothRotationDriver) var0).字懍;

        float var90 = ((SlothRotationDriver) var0).hand.字憁;
        float var91 = var87 * var90;
        float var93 = ((SlothRotationDriver) var0).字懎;
        float var94 = var91 * var93;
        float var96 = ((SlothRotationDriver) var0).字懋;
        float var97 = var94 - var96;

        float var99 = 1.0F - var23;

        float var102 = (var97 * var99) * 2.0F;
        float var103 = var85 + var102;
        ((SlothRotationDriver) var0).字懋 = var103;
    }

    public static float $vm$e88d367c2ccf74b1(float var0, float var1, float var2) {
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

    public static float $vm$ee6b69ed3cc09023(float var0) {
        float var10 = var0;

        if (!Float.isFinite(var0)) {
            var10 = 0.0F;
        }

        return var10;
    }

    public static double $vm$011f1083b3f5da55(Object var0) {
        Object var10 = var0;
        double var11 = 0.0;
        int var13 = 0;

        while (true) {
            if (var13 >= 4) {
                double var26 = var11 / 4.0;

                double var30 = ((SlothRotationDriver) var10).hand.字慳;
                double var32 = var26 * var30;

                double var35 = ((SlothRotationDriver) var10).字憸;
                return var32 * var35;
            }

            double var18 = ((SlothRotationDriver) var10).random.nextDouble();

            double var22 = Math.log(1.0 - var18);
            var11 -= var22;
            var13++;
        }
    }

    public static float $vm$3468376a03b4dafd(float var0, float var1, float var2) {
        float var17 = (var2 - var1) * var0;
        return var1 + var17;
    }

    public static float $vm$67233730d8992e8c(Object var0, double var1) {
        Object var14 = var0;
        double var12 = var1;
        float var15 = 0.0F;
        int var16 = -1;

        while (true) {
            if (var16 > 1) {
                return var15 / 3.0F;
            }

            double var20 = var16;
            double var22 = var12 + var20;

            double var27 = ((SlothRotationDriver) var14).字懨 - 1;
            double var29 = Math.min(var22, var27);
            double var31 = Math.max(0.0, var29);

            int var35 = (int) Math.floor(var31);

            int var37 = var35 + 1;

            int var40 = ((SlothRotationDriver) var14).字懨 - 1;
            int var41 = Math.min(var37, var40);
            double var42 = var35;

            float var46 = (float) (var31 - var42);

            int var52 = ((((SlothRotationDriver) var14).字懧 - var35) + 16) % 16;

            int var58 = ((((SlothRotationDriver) var14).字懧 - var41) + 16) % 16;

            float var60 = ((SlothRotationDriver) var14).字懟[var52];

            float var62 = ((SlothRotationDriver) var14).字懟[var58];
            float var63 = $vm$3468376a03b4dafd(var46, var60, var62);
            var15 += var63;
            var16++;
        }
    }

    public static float $vm$8d853c512da36b0f(Object var0, double var1) {
        double var18 = ((double) ((SlothRotationDriver) var0).字懀) * var1;
        float var20 = ((SlothRotationDriver) var0).字憾;
        float var21 = ((SlothRotationDriver) var0).字懀;

        double var31 = ((((double) (var20 - var21)) * var1) * var1) * 0.5;

        return (float) (var18 + var31);
    }

    public static void $vm$a5a44fc08cbb6a6d(Object var0, double var1) {
        double var20 = ((SlothRotationDriver) var0).字懨 - 1;
        double var22 = Math.min(var1, var20);
        double var24 = Math.max(0.0, var22);

        int var28 = (int) Math.floor(var24);

        int var30 = var28 + 1;

        int var33 = ((SlothRotationDriver) var0).字懨 - 1;
        int var34 = Math.min(var30, var33);
        double var35 = var28;

        float var39 = (float) (var24 - var35);

        int var45 = ((((SlothRotationDriver) var0).字懧 - var28) + 16) % 16;

        int var51 = ((((SlothRotationDriver) var0).字懧 - var34) + 16) % 16;

        float var54 = ((SlothRotationDriver) var0).字懜[var45];

        float var57 = ((SlothRotationDriver) var0).字懜[var51];
        float var58 = $vm$3468376a03b4dafd(var39, var54, var57);
        ((SlothRotationDriver) var0).字懪 = var58;

        float var61 = ((SlothRotationDriver) var0).字懞[var45];

        float var64 = ((SlothRotationDriver) var0).字懞[var51];
        float var65 = $vm$3468376a03b4dafd(var39, var61, var64);
        ((SlothRotationDriver) var0).字懫 = var65;

        float var68 = ((SlothRotationDriver) var0).字懠[var45];

        float var71 = ((SlothRotationDriver) var0).字懠[var51];
        float var72 = $vm$3468376a03b4dafd(var39, var68, var71);
        ((SlothRotationDriver) var0).字懬 = var72;

        float var75 = ((SlothRotationDriver) var0).字懡[var45];

        float var78 = ((SlothRotationDriver) var0).字懡[var51];
        float var79 = $vm$3468376a03b4dafd(var39, var75, var78);
        ((SlothRotationDriver) var0).字懭 = var79;

        float var82 = ((SlothRotationDriver) var0).字懢[var45];

        float var85 = ((SlothRotationDriver) var0).字懢[var51];
        float var86 = $vm$3468376a03b4dafd(var39, var82, var85);
        ((SlothRotationDriver) var0).字懯 = var86;

        float var89 = ((SlothRotationDriver) var0).字懣[var45];

        float var92 = ((SlothRotationDriver) var0).字懣[var51];
        float var93 = $vm$3468376a03b4dafd(var39, var89, var92);
        ((SlothRotationDriver) var0).字懰 = var93;

        double var95 = ((SlothRotationDriver) var0).字懤[var45];

        double var98 = ((SlothRotationDriver) var0).字懤[var51];

        double var101 = ((SlothRotationDriver) var0).字懤[var45];
        double var103 = var98 - var101;
        double var105 = var39;
        double var107 = var103 * var105;
        double var109 = var95 + var107;

        double var112 = ((SlothRotationDriver) var0).字懥[var45];

        double var115 = ((SlothRotationDriver) var0).字懥[var51];

        double var118 = ((SlothRotationDriver) var0).字懥[var45];
        double var120 = var115 - var118;
        double var122 = var39;
        double var124 = var120 * var122;
        double var126 = var112 + var124;

        double var129 = ((SlothRotationDriver) var0).字懦[var45];

        double var132 = ((SlothRotationDriver) var0).字懦[var51];

        double var135 = ((SlothRotationDriver) var0).字懦[var45];
        double var137 = var132 - var135;
        double var139 = var39;
        double var141 = var137 * var139;
        double var143 = var129 + var141;

        double var147 = ((SlothRotationDriver) var0).字懗;
        double var151 = var126 - var109;
        double var153 = var147 * var151;

        float pitchToResult = pitchToBody(var109 + var153, var143);
        float var158 = -90.0F;

        float var160 = $vm$e88d367c2ccf74b1(pitchToResult, var158, 90.0F);
        ((SlothRotationDriver) var0).字懮 = var160;
    }

    public static float $vm$b87fe4bf2aa4cab8(Object var0, double var1) {
        double var18 = ((double) ((SlothRotationDriver) var0).字懁) * var1;
        float var20 = ((SlothRotationDriver) var0).字憿;
        float var21 = ((SlothRotationDriver) var0).字懁;

        double var31 = ((((double) (var20 - var21)) * var1) * var1) * 0.5;

        return (float) (var18 + var31);
    }

    public static double $vm$c9aa5aac1593744d(
            Object var0,
            double var1,
            float var3,
            float var4,
            int var5,
            boolean var6,
            boolean var7) {
        boolean var22 = var6;
        float var25 = $vm$d180bc4ed271bf9e(var3, var4);
        double var26 = var25;

        double var32 = ((SlothRotationDriver) var0).字懑;
        double var34 = 2.0 * var32;
        double var36 = Math.max((double) 0.3F, var34);
        int var38 =
                var26 != var36
                        ? (!Double.isNaN(var26) && !Double.isNaN(var36)
                                ? Double.compare(var26, var36)
                                : -1)
                        : 0;
        if (var38 < 0) {
            return 0.0;
        } else {
            double var41 = $vm$ec4b21aaa2eb7ff9(var0, var25, var3, var4);
            if (var22 && var5 > 0) {
                if (var5 < 20) {
                    double var48 = ((SlothRotationDriver) var0).字憳 + 1.0;
                    double var50 = var5;

                    double var54 = (var48 + var50) - var1;

                    double var62 = ((double) ((SlothRotationDriver) var0).random.nextFloat()) * 0.8;
                    double var64 = var54 - var62;

                    double var68 = Math.max(3.0, var64);
                    var41 = Math.min(var41, var68);
                }
            }

            float var72 = $vm$fce279ec92763294(var0, var25, var3, var4);
            float var73 = 3.0F * var72;
            int var74 =
                    var25 != var73
                            ? (!Float.isNaN(var25) && !Float.isNaN(var73)
                                    ? Float.compare(var25, var73)
                                    : -1)
                            : 0;
            boolean var75;
            var75 = var74 > 0;

            float var84;
            if (var75) {
                float var77 = ((SlothRotationDriver) var0).random.nextFloat();

                float var79 = ((SlothRotationDriver) var0).hand.字慺;
                int var80 =
                        var77 != var79
                                ? (!Float.isNaN(var77) && !Float.isNaN(var79)
                                        ? Float.compare(var77, var79)
                                        : 1)
                                : 0;
                if (var80 < 0) {
                    var84 = rangeBody(((SlothRotationDriver) var0).random, 1.02F, 1.12F);
                } else {
                    float var86 = ((SlothRotationDriver) var0).hand.字慹;

                    float var92 =
                            ((float) ((SlothRotationDriver) var0).random.nextGaussian()) * 0.04F;
                    var84 = var86 + var92;
                }
            } else {
                float var99 = ((float) ((SlothRotationDriver) var0).random.nextGaussian()) * 0.12F;
                var84 = 1.0F + var99;
            }

            float var102 = $vm$e88d367c2ccf74b1(var84, 0.65F, 1.2F);
            float var103 = var25 * var102;

            float var108 = (float) ((SlothRotationDriver) var0).random.nextGaussian();

            float var110 = ((SlothRotationDriver) var0).hand.字慻;
            float var111 = var108 * var110;
            float var112 = 1.0F + var111;
            float var113 = var103 * var112;

            float var117 = (float) ((SlothRotationDriver) var0).random.nextGaussian();
            float var118 = var25 * var117;

            float var120 = ((SlothRotationDriver) var0).hand.字慼;
            float var121 = var118 * var120;
            float var122 = var3 / var25;
            float var123 = var4 / var25;
            float var124 = var122 * var113;
            float var125 = var123 * var121;
            float var126 = var124 - var125;
            float var127 = var123 * var113;
            float var128 = var122 * var121;
            float var129 = var127 + var128;

            float var131 = $vm$d180bc4ed271bf9e(var126, var129);
            float var132 = 1.875F * var131;

            float var134 = ((SlothRotationDriver) var0).hand.字慸;

            double var136 = var132 / var134;
            double var138 = Math.max(var41, var136);

            if ($vm$d2cbf4db5297b6f5(var0, var1, var138, var126, var129, var7) == null) {
                var138 = 0.0;
            }

            return var138;
        }
    }

    public static Object $vm$d2cbf4db5297b6f5(
            Object var0, double var1, double var3, float var5, float var6, boolean var7) {
        try {
            Object var25 = null;
            SlothRotationDriver.Submove[] submoves = ((SlothRotationDriver) var0).submoves;
            int length = Array.getLength(submoves);

            for (int var28 = 0; var28 < length; var28++) {
                Object var29 = submoves[var28];

                if (!((SlothRotationDriver.Submove) var29).字憣) {
                    var25 = var29;
                    break;
                }
            }

            float var31 = $vm$d180bc4ed271bf9e(var5, var6);
            if (var25 != null) {
                int var33 =
                        var31 != 0.0F
                                ? (!Float.isNaN(var31) && !Float.isNaN(0.0F)
                                        ? Float.compare(var31, 0.0F)
                                        : -1)
                                : 0;
                if (var33 > 0) {
                    if (Float.isFinite(var31)) {
                        float var37 = ((SlothRotationDriver) var0).hand.字慾;

                        float var41 = (float) ((SlothRotationDriver) var0).random.nextGaussian();

                        float var43 = ((SlothRotationDriver) var0).hand.字慽;
                        float var44 = var41 * var43;

                        float var46 = (var37 + var44) * var31;
                        ((SlothRotationDriver.Submove) var25).yawDelta = var5;
                        ((SlothRotationDriver.Submove) var25).pitchDelta = var6;

                        float yawCurve = ((-var6) / var31) * var46;
                        ((SlothRotationDriver.Submove) var25).yawCurve = yawCurve;

                        float pitchCurve = (var5 / var31) * var46;
                        ((SlothRotationDriver.Submove) var25).pitchCurve = pitchCurve;

                        float var53 = ((SlothRotationDriver) var0).hand.字慿;

                        float var59 =
                                ((float) ((SlothRotationDriver) var0).random.nextGaussian())
                                        * 0.04F;

                        float timeExponent = $vm$e88d367c2ccf74b1(var53 + var59, 0.7F, 1.05F);
                        ((SlothRotationDriver.Submove) var25).timeExponent = timeExponent;
                        ((SlothRotationDriver.Submove) var25).startTime = var1;

                        double duration = Math.max(1.0, var3);
                        ((SlothRotationDriver.Submove) var25).duration = duration;

                        ((SlothRotationDriver.Submove) var25).字憢 = 0.0F;
                        ((SlothRotationDriver.Submove) var25).字憡 = 0.0F;
                        ((SlothRotationDriver.Submove) var25).字憤 = var7;

                        ((SlothRotationDriver.Submove) var25).字憣 = true;
                        return var25;
                    }
                }
            }

            return null;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static double $vm$ec4b21aaa2eb7ff9(Object var0, float var1, float var2, float var3) {
        int var18 =
                var1 != 0.0F
                        ? (!Float.isNaN(var1) && !Float.isNaN(0.0F)
                                ? Float.compare(var1, 0.0F)
                                : -1)
                        : 0;
        if (var18 <= 0) {
            return 3.0;
        } else {
            float var22 = $vm$fce279ec92763294(var0, var1, var2, var3);

            double var28 = Math.log((double) ((var1 / var22) + 1.0F));

            double var32 = Math.log(2.0);

            float var36 = (float) (var28 / var32);
            float var37 = ((SlothRotationDriver) var0).字憸;

            float var39 = ((SlothRotationDriver) var0).hand.字慶;

            float var42 = ((SlothRotationDriver) var0).hand.字慷 * var36;
            float var43 = var39 + var42;

            double var45 = var37 * var43;

            double var54 = Math.exp(((SlothRotationDriver) var0).random.nextGaussian() * 0.15);
            double var56 = var45 * var54;

            float var61 = 1.875F * var1;

            float var63 = ((SlothRotationDriver) var0).hand.字慸;

            double var65 = var61 / var63;
            double var67 = Math.max(var56, var65);
            return Math.max(3.0, var67);
        }
    }

    public static float $vm$fce279ec92763294(Object var0, float var1, float var2, float var3) {
        int var18 =
                var1 != 0.0F
                        ? (!Float.isNaN(var1) && !Float.isNaN(0.0F)
                                ? Float.compare(var1, 0.0F)
                                : -1)
                        : 0;
        if (var18 <= 0) {
            return 1.5F;
        } else {
            float var22 = Math.abs(var2);
            float var23 = ((SlothRotationDriver) var0).字懚;
            float var24 = var22 * var23;
            float var25 = Math.abs(var3);
            float var26 = ((SlothRotationDriver) var0).字懛;
            float var27 = var25 * var26;
            float var28 = var24 + var27;

            float var30 = (2.0F * var28) / var1;
            return Math.max(1.5F, var30);
        }
    }

    public static final class Hand {
        final float 字慫;
        final float 字慬;
        final float 字慭;
        final float 字慮;
        final float 字慯;
        final float 字慰;
        final float 字慱;
        final float 字慲;
        final float 字慳;
        final float 字慴;
        final float 字慵;
        final float 字慶;
        final float 字慷;
        final float 字慸;
        final float 字慹;
        final float 字慺;
        final float 字慻;
        final float 字慼;
        final float 字慽;
        final float 字慾;
        final float 字慿;
        final float 字憀;
        final float 字憁;
        final float 字憂;
        final float 字憃;
        final float 字憄;
        final float 字憅;
        final float 字憆;
        final float 字憇;
        final float 字憈;
        final float 字憉;
        final float 字憊;
        final float 字憋;
        final float 字憌;
        final float 字憍;
        final float 字憎;
        final float 字憏;
        final float 字憐;
        final float 字憑;
        final float 字憒;
        final float 字憓;
        final float 字憔;
        final float 字憕;
        final float 字憖;
        final float 字憗;
        final float 字憘;
        final float 字憙;

        Hand(Random var1) {
            this.字慫 = SlothRotationDriver.$vm$access$0(var1, 2.0F, 3.4F);

            this.字慬 = SlothRotationDriver.$vm$access$0(var1, 0.3F, 1.5F);

            this.字慭 = SlothRotationDriver.$vm$access$0(var1, 0.5F, 0.9F);

            this.字慮 = SlothRotationDriver.$vm$access$0(var1, 0.55F, 0.85F);

            this.字慯 = SlothRotationDriver.$vm$access$0(var1, 0.5F, 0.85F);

            this.字慰 = SlothRotationDriver.$vm$access$0(var1, 0.35F, 0.6F);

            this.字慱 = SlothRotationDriver.$vm$access$0(var1, 0.8F, 1.4F);

            this.字慲 = SlothRotationDriver.$vm$access$0(var1, 1.6F, 2.4F);

            this.字慳 = SlothRotationDriver.$vm$access$0(var1, 2.0F, 3.0F);

            this.字慴 = SlothRotationDriver.$vm$access$0(var1, 0.35F, 0.55F);

            this.字慵 = SlothRotationDriver.$vm$access$0(var1, 0.75F, 0.95F);

            this.字慶 = SlothRotationDriver.$vm$access$0(var1, 3.0F, 4.2F);

            this.字慷 = SlothRotationDriver.$vm$access$0(var1, 1.0F, 1.6F);

            this.字慸 = SlothRotationDriver.$vm$access$0(var1, 38.0F, 58.0F);

            this.字慹 = SlothRotationDriver.$vm$access$0(var1, 0.86F, 0.95F);

            this.字慺 = SlothRotationDriver.$vm$access$0(var1, 0.1F, 0.3F);

            this.字慻 = SlothRotationDriver.$vm$access$0(var1, 0.06F, 0.11F);

            this.字慼 = SlothRotationDriver.$vm$access$0(var1, 0.03F, 0.06F);

            this.字慽 = SlothRotationDriver.$vm$access$0(var1, 0.02F, 0.07F);
            float var69 = -0.04F;

            this.字慾 = SlothRotationDriver.$vm$access$0(var1, var69, 0.04F);

            this.字慿 = SlothRotationDriver.$vm$access$0(var1, 0.8F, 0.95F);

            this.字憀 = SlothRotationDriver.$vm$access$0(var1, 0.6F, 1.2F);

            this.字憁 = SlothRotationDriver.$vm$access$0(var1, 0.08F, 0.2F);

            this.字憂 = SlothRotationDriver.$vm$access$0(var1, 0.2F, 0.4F);

            this.字憃 = SlothRotationDriver.$vm$access$0(var1, 6.0F, 12.0F);

            this.字憄 = SlothRotationDriver.$vm$access$0(var1, 0.005F, 0.015F);

            this.字憅 = SlothRotationDriver.$vm$access$0(var1, 0.5F, 0.8F);

            this.字憆 = SlothRotationDriver.$vm$access$0(var1, 0.25F, 0.45F);

            this.字憇 = SlothRotationDriver.$vm$access$0(var1, 0.45F, 0.7F);

            this.字憈 = SlothRotationDriver.$vm$access$0(var1, 0.07F, 0.14F);

            this.字憉 = SlothRotationDriver.$vm$access$0(var1, 0.3F, 0.55F);

            this.字憊 = SlothRotationDriver.$vm$access$0(var1, 1.5F, 2.5F);

            this.字憋 = SlothRotationDriver.$vm$access$0(var1, 1.4F, 2.0F);

            this.字憌 = SlothRotationDriver.$vm$access$0(var1, 0.45F, 0.7F);

            this.字憍 = SlothRotationDriver.$vm$access$0(var1, 0.6F, 0.85F);

            this.字憎 = SlothRotationDriver.$vm$access$0(var1, 0.1F, 0.25F);

            this.字憏 = SlothRotationDriver.$vm$access$0(var1, 0.6F, 0.85F);

            this.字憐 = SlothRotationDriver.$vm$access$0(var1, 0.15F, 0.35F);

            this.字憑 = SlothRotationDriver.$vm$access$0(var1, 0.03F, 0.08F);

            this.字憒 = SlothRotationDriver.$vm$access$0(var1, 0.6F, 0.9F);

            this.字憓 = SlothRotationDriver.$vm$access$0(var1, 1.0F, 2.0F);
            float var136 = this.字憓;

            float var139 = SlothRotationDriver.$vm$access$0(var1, 1.5F, 3.5F);

            this.字憔 = var136 + var139;

            this.字憕 = SlothRotationDriver.$vm$access$0(var1, 0.7F, 0.9F);

            this.字憖 = SlothRotationDriver.$vm$access$0(var1, 2.5F, 4.5F);

            this.字憗 = SlothRotationDriver.$vm$access$0(var1, 0.58F, 0.8F);

            this.字憘 = SlothRotationDriver.$vm$access$0(var1, 0.12F, 0.25F);

            this.字憙 = SlothRotationDriver.$vm$access$0(var1, 0.03F, 0.1F);
        }
    }

    public static final class Submove {
        double startTime;
        double duration;
        float yawDelta;
        float pitchDelta;
        float yawCurve;
        float pitchCurve;
        float timeExponent;
        float 字憡;
        float 字憢;
        boolean 字憣;
        boolean 字憤;

        double end() {
            return endBody(this);
        }

        void position(double time, float[] output) {
            positionBody(this, time, output);
        }

        public static double endBody(Object instance) {
            double startTime = ((SlothRotationDriver.Submove) instance).startTime;
            double duration = ((SlothRotationDriver.Submove) instance).duration;
            return startTime + duration;
        }

        public static void positionBody(Object instance, double time, Object output) {
            double startTime = ((SlothRotationDriver.Submove) instance).startTime;
            double var19 = time - startTime;
            double duration = ((SlothRotationDriver.Submove) instance).duration;
            double var23 = var19 / duration;

            int var27 =
                    var23 != 0.0
                            ? (!Double.isNaN(var23) && !Double.isNaN(0.0)
                                    ? Double.compare(var23, 0.0)
                                    : 1)
                            : 0;
            if (var27 <= 0) {
                ((float[]) output)[1] = 0.0F;
                ((float[]) output)[0] = 0.0F;
            } else {
                int var35 =
                        var23 != 1.0
                                ? (!Double.isNaN(var23) && !Double.isNaN(1.0)
                                        ? Double.compare(var23, 1.0)
                                        : -1)
                                : 0;
                if (var35 >= 0) {
                    float yawDelta = ((SlothRotationDriver.Submove) instance).yawDelta;
                    ((float[]) output)[0] = yawDelta;

                    float pitchDelta = ((SlothRotationDriver.Submove) instance).pitchDelta;
                    ((float[]) output)[1] = pitchDelta;
                } else {
                    double timeExponent = ((SlothRotationDriver.Submove) instance).timeExponent;

                    float var46 =
                            SlothRotationDriver.minimumJerk((float) Math.pow(var23, timeExponent));
                    double pi = Math.PI;
                    double var49 = var46;

                    float var55 = (float) Math.sin(pi * var49);

                    float var58 = ((SlothRotationDriver.Submove) instance).yawDelta * var46;

                    float var60 = ((SlothRotationDriver.Submove) instance).yawCurve * var55;
                    float var61 = var58 + var60;
                    ((float[]) output)[0] = var61;

                    float var64 = ((SlothRotationDriver.Submove) instance).pitchDelta * var46;

                    float var66 = ((SlothRotationDriver.Submove) instance).pitchCurve * var55;
                    float var67 = var64 + var66;
                    ((float[]) output)[1] = var67;
                }
            }
        }
    }
}
