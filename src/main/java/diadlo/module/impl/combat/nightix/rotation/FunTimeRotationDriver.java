package diadlo.module.impl.combat.nightix.rotation;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Random;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class FunTimeRotationDriver {
    static final int 字恺 = 20;
    static final float 字恻 = 0.05F;
    private static final float 字恼 = 45.0F;
    private static final float 字恽 = 0.9F;
    private static final float 字恾 = 0.55F;
    private static final float 字恿 = 2.5F;
    private static final float 字悀 = 0.3F;
    private static final float 字悁 = 3.5F;
    private static final int 字悂 = 3;
    private static final float 字悃 = 2.0F;
    private static final float 字悄 = 1.5F;
    private static final int 字悅 = 8;
    private final Random random;
    private final FunTimeRotationDriver.Hand hand;
    private final float[] 字悈;
    private final float[] 字悉;
    private final float[] rotation;
    private int 字悋;
    private float 字悌;
    private float 字悍;
    private float 字悎;
    private float 字悏;
    private float 字悐;
    private float 字悑;
    private float 字悒;
    private float 字悓;
    private float 字悔;
    private float 字悕;
    private float 字悖;
    private float 字悗;
    private float 字悘;
    private final float[] 字悙;
    private final float[] 字悚;
    private final float[] 字悛;
    private final float[] 字悜;
    private final float[] 字悝;
    private final float[] 字悞;
    private final boolean[] 字悟;
    private float 字悠;
    private float 字悡;
    private float 字悢;
    private float 字患;
    private float 字悤;
    private float 字悥;
    private float 字悦;
    private int 字悧;
    private int 字您;
    private int 字悩;
    private boolean 字悪;
    private FunTimeRotationDriver.Miss miss;
    private float 字悬;
    private float 字悭;
    private boolean missAllowed;
    private boolean 字悯;

    public FunTimeRotationDriver(Random var1) {
        this.字悈 = (new float[8]);

        this.字悉 = (new float[8]);

        this.rotation = (new float[2]);

        this.字悐 = 1.0F;

        this.字悙 = (new float[3]);

        this.字悚 = (new float[3]);

        this.字悛 = (new float[3]);

        this.字悜 = (new float[3]);

        this.字悝 = (new float[3]);

        this.字悞 = (new float[3]);

        this.字悟 = (new boolean[3]);

        this.miss = FunTimeRotationDriver.Miss.NONE;

        this.missAllowed = true;
        this.random = var1;
        ClassInitialization.ensureInitialized(FunTimeRotationDriver.Hand.class);

        this.hand = new FunTimeRotationDriver.Hand(var1);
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

    public void onMiss() {
        onMissBody(this);
    }

    public void allowMiss(boolean allowed) {
        allowMissBody(this, allowed);
    }

    public boolean missCycle() {
        return missCycleBody(this);
    }

    public float[] step(float var1, float var2, double[] var3, float var4, int var5, double var6) {
        return (float[]) stepBody(this, var1, var2, var3, var4, var5, var6);
    }

    public static float minimumJerk(float progress) {
        return minimumJerkBody(progress);
    }

    private static float range(Random random, float minimum, float maximum) {
        return rangeBody(random, minimum, maximum);
    }

    public static float $vm$access$2(Random var0, float var1, float var2) {
        return range(var0, var1, var2);
    }

    public static void allowMissBody(Object instance, boolean allowed) {
        boolean var12 = allowed;
        ((FunTimeRotationDriver) instance).missAllowed = allowed;
        if (!var12) {
            FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
            ((FunTimeRotationDriver) instance).miss = none;

            ((FunTimeRotationDriver) instance).字悯 = false;
        }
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

    public static boolean missCycleBody(Object instance) {
        FunTimeRotationDriver.Miss miss = ((FunTimeRotationDriver) instance).miss;
        FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
        boolean var13;
        var13 = miss != none;

        return var13;
    }

    public static void onAttackBody(Object instance) {
        FunTimeRotationDriver.Miss miss = ((FunTimeRotationDriver) instance).miss;
        FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
        boolean var14;
        var14 = miss != none;

        ((FunTimeRotationDriver) instance).字悯 = var14;
        $vm$0ba66568a481588e(instance);
    }

    public static void onMissBody(Object instance) {
        ((FunTimeRotationDriver) instance).字悯 = false;
        $vm$0ba66568a481588e(instance);
    }

    public static float rangeBody(Object var0, float minimum, float maximum) {
        float var15 = ((Random) var0).nextFloat();
        float var17 = maximum - minimum;
        float var18 = var15 * var17;
        return minimum + var18;
    }

    public static void resetBody(Object instance, float yaw, float pitch) {
        int var67;
        label31:
        {
            ((FunTimeRotationDriver) instance).字悋 = 0;

            ((FunTimeRotationDriver) instance).字悏 = 0.0F;
            ((FunTimeRotationDriver) instance).字悎 = 0.0F;

            float var29 =
                    (float)
                            Math.exp(
                                    ((FunTimeRotationDriver) instance).random.nextGaussian() * 0.1);
            ((FunTimeRotationDriver) instance).字悐 = var29;
            ((FunTimeRotationDriver) instance).字悓 = yaw;
            ((FunTimeRotationDriver) instance).字悑 = yaw;
            ((FunTimeRotationDriver) instance).字悔 = pitch;
            ((FunTimeRotationDriver) instance).字悒 = pitch;

            ((FunTimeRotationDriver) instance).字悖 = 0.0F;
            ((FunTimeRotationDriver) instance).字悕 = 0.0F;

            float var43 = (float) ((FunTimeRotationDriver) instance).random.nextGaussian();

            float var46 = ((FunTimeRotationDriver) instance).hand.字恩;
            float var47 = var43 * var46;
            ((FunTimeRotationDriver) instance).字悗 = var47;

            float var52 = (float) ((FunTimeRotationDriver) instance).random.nextGaussian();

            float var55 = ((FunTimeRotationDriver) instance).hand.字恪;
            float var56 = var52 * var55;
            ((FunTimeRotationDriver) instance).字悘 = var56;
            $vm$c49426c922ccb103(instance);
            ((FunTimeRotationDriver) instance).字悢 = yaw;
            ((FunTimeRotationDriver) instance).字患 = pitch;
            float var57 = $vm$41798925f46270fe(yaw, pitch);
            ((FunTimeRotationDriver) instance).字悤 = var57;

            ((FunTimeRotationDriver) instance).字悦 = 0.0F;
            ((FunTimeRotationDriver) instance).字悥 = 0.0F;

            ((FunTimeRotationDriver) instance).字悧 = 0;

            int var63 =
                    yaw != 0.0F
                            ? (!Float.isNaN(yaw) && !Float.isNaN(0.0F)
                                    ? Float.compare(yaw, 0.0F)
                                    : -1)
                            : 0;
            if (var63 == 0) {
                int var65 =
                        pitch != 0.0F
                                ? (!Float.isNaN(pitch) && !Float.isNaN(0.0F)
                                        ? Float.compare(pitch, 0.0F)
                                        : -1)
                                : 0;
                if (var65 == 0) {
                    var67 = $vm$3dc385425bdcc6a1(instance);
                    break label31;
                }
            }

            var67 = 0;
        }

        ((FunTimeRotationDriver) instance).字您 = var67;

        ((FunTimeRotationDriver) instance).字悪 = false;

        ((FunTimeRotationDriver) instance).字悯 = false;
        $vm$0ba66568a481588e(instance);
    }

    public static void retargetBody(Object instance) {
        ((FunTimeRotationDriver) instance).字悋 = 0;

        ((FunTimeRotationDriver) instance).字悏 = 0.0F;
        ((FunTimeRotationDriver) instance).字悎 = 0.0F;
        $vm$c49426c922ccb103(instance);

        ((FunTimeRotationDriver) instance).字悪 = false;
        int var17 = ((FunTimeRotationDriver) instance).字您;

        int var23 = ($vm$3dc385425bdcc6a1(instance) + 1) / 2;
        int var24 = Math.max(var17, var23);
        ((FunTimeRotationDriver) instance).字您 = var24;
    }

    public static Object stepBody(
            Object instance,
            float var1,
            float var2,
            Object var3,
            float var4,
            int var5,
            double var6) {
        Object var23 = instance;

        double var26 = ((double[]) var3)[0];

        double var29 = ((double[]) var3)[3];

        double var35 = (var26 + var29) * 0.5;

        double var38 = ((double[]) var3)[2];

        double var41 = ((double[]) var3)[5];

        double var47 = (var38 + var41) * 0.5;

        double var53 = Math.max(Math.hypot(var35, var47), 0.05);

        float var61 = ((float) Math.toDegrees(Math.atan2(var47, var35))) - 90.0F;

        float var65 = ShardRotationSampler.pitchTo(((double[]) var3)[4], var53);

        float var69 = ShardRotationSampler.pitchTo(((double[]) var3)[1], var53);

        float var72 = (var65 + var69) * 0.5F;

        double var75 = ((double[]) var3)[3];

        double var78 = ((double[]) var3)[0];

        float var90 = (float) Math.toDegrees(Math.atan2((var75 - var78) * 0.5, var53));
        float var91 = Math.max(0.2F, var90);

        float var95 = (var69 - var65) * 0.5F;
        float var96 = Math.max(0.2F, var95);
        float var97 = $vm$cadc0e8c73655633(instance, var61, var72);

        double var103 = ShardRotationSampler.distance((double[]) var3) + 1.0;
        double var105 = Math.max(var6, var103);
        boolean var107 = ShardRotationSampler.rayHits((double[]) var3, var1, var2, var105);

        boolean var110 = ((FunTimeRotationDriver) instance).字悪 | var107;
        ((FunTimeRotationDriver) instance).字悪 = var110;

        boolean var112;
        var112 = var5 >= 20;

        boolean var115;
        boolean var116;
        label231:
        {
            int var113 = ((FunTimeRotationDriver) instance).字悩;
            if (var5 > var113) {
                if (((FunTimeRotationDriver) instance).字悪) {
                    var115 = false;
                    var116 = false;
                    break label231;
                }
            }

            var115 = true;
            var116 = true;
        }

        float var143;
        float var157;
        float var160;
        float var170;
        boolean var174;
        label226:
        {
            float var118 = ((FunTimeRotationDriver) instance).字悐;

            float var125 =
                    ((float) ((FunTimeRotationDriver) instance).random.nextGaussian()) * 0.01F;

            float var129 = $vm$3eeaa3a0d90dc563(var118 + var125, 0.75F, 1.35F);
            ((FunTimeRotationDriver) instance).字悐 = var129;
            float[] var131 = ((FunTimeRotationDriver) instance).字悈;

            float var134 = ((FunTimeRotationDriver) instance).hand.字恔;
            float var135 = $vm$4966ce4fd6f27529(instance, var131, var134);
            float var136 = ((FunTimeRotationDriver) instance).字悎;

            float var138 = ((FunTimeRotationDriver) instance).hand.字恔;
            float var139 = var136 * var138;

            float var141 = ((FunTimeRotationDriver) instance).hand.字恖;
            float var142 = var139 * var141;
            var143 = var135 + var142;
            float[] var145 = ((FunTimeRotationDriver) instance).字悉;

            float var148 = ((FunTimeRotationDriver) instance).hand.字恕;
            float var149 = $vm$4966ce4fd6f27529(instance, var145, var148);
            float var150 = ((FunTimeRotationDriver) instance).字悏;

            float var152 = ((FunTimeRotationDriver) instance).hand.字恕;
            float var153 = var150 * var152;

            float var155 = ((FunTimeRotationDriver) instance).hand.字恖;
            float var156 = var153 * var155;
            var157 = var149 + var156;
            $vm$9d3c4a3491be86c7(instance, var115);

            float var159 = ((FunTimeRotationDriver) instance).字悗 * var91;
            var160 = var143 + var159;

            float var163 = ((FunTimeRotationDriver) instance).hand.字恭;

            float var166 = (0.5F - var163) * 2.0F;
            float var167 = ((FunTimeRotationDriver) instance).字悘;

            float var169 = (var166 + var167) * var96;
            var170 = var157 + var169;
            FunTimeRotationDriver.Miss miss = ((FunTimeRotationDriver) instance).miss;
            FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
            if (miss != none && var116) {
                if (((FunTimeRotationDriver) instance).字悪) {
                    var174 = true;
                    break label226;
                }
            }

            var174 = false;
        }

        if (var174) {
            int var176 = ((FunTimeRotationDriver) instance).miss.ordinal();
            switch (var176) {
                case 1:
                    double var179 = Math.abs(var35);

                    double var182 = ((double[]) var3)[3];

                    double var185 = ((double[]) var3)[0];

                    double var191 = (var182 - var185) * 0.5;

                    double var197 = Math.max(var179 - var191, 0.0);
                    double var199 = Math.abs(var47);

                    double var202 = ((double[]) var3)[5];

                    double var205 = ((double[]) var3)[2];

                    double var211 = (var202 - var205) * 0.5;

                    double var217 = Math.max(var199 - var211, 0.0);
                    double var219 = Math.hypot(var197, var217);

                    double var227 = Math.max(0.3, var219) - 0.25;

                    double var234 = ((double) ((FunTimeRotationDriver) instance).字悭) * 0.55;
                    double var236 = var227 - var234;
                    double var238 = Math.max(0.25, var236);

                    float var243 = (((FunTimeRotationDriver) instance).字悗 * var91) * 0.5F;
                    var160 = var143 + var243;

                    float var247 = ShardRotationSampler.pitchTo(((double[]) var3)[1], var238);

                    var170 = (var157 + var247) - var72;
                    break;
                case 2:
                    float var250 = ((FunTimeRotationDriver) instance).字悬 * var91;

                    float var254 = ((FunTimeRotationDriver) instance).字悭 * 0.8F;
                    float var255 = 1.3F + var254;
                    float var256 = var250 * var255;
                    var160 = var143 + var256;
                    break;
                case 3:
                    float var260 = ((FunTimeRotationDriver) instance).字悭 * 0.5F;
                    float var261 = 1.15F + var260;
                    float var262 = var96 * var261;
                    var170 = var157 - var262;
            }
        }

        float var264 = ShardRotationSampler.wrap(var160 - var1);
        float var265 = -90.0F;

        float var268 = $vm$3eeaa3a0d90dc563(var170, var265, 90.0F) - var2;
        int var269 = 0;

        while (true) {
            if (var269 >= 3) {
                float var283;
                if (var174) {
                    var283 = 0.15F;
                } else if (var116) {
                    var283 = ((FunTimeRotationDriver) var23).hand.字恢;
                } else {
                    var283 = ((FunTimeRotationDriver) var23).hand.字恡;
                }

                float var287 = ((FunTimeRotationDriver) var23).hand.字恣;
                float var288 = var96 * var287;
                float var289;
                if (var174) {
                    var289 = 0.15F;
                } else if (var116) {
                    var289 = 0.5F;
                } else {
                    var289 = 0.8F;
                }

                float var290 = var288 * var289;
                float var291 = $vm$6e6aa5531c82bf1e(var268, var290);
                float var292 = var264 / var91;

                float var294 = var96 * 1.5F;
                float var295 = var291 / var294;

                float var297 = $vm$41798925f46270fe(var292, var295) - var283;
                float var299;
                if (var116) {
                    var299 = ((FunTimeRotationDriver) var23).hand.字恛;
                } else {
                    var299 = ((FunTimeRotationDriver) var23).hand.字恚;
                }

                float var301 = ((FunTimeRotationDriver) var23).字悐;
                float var302 = var299 / var301;

                int var304 =
                        var297 != 0.0F
                                ? (!Float.isNaN(var297) && !Float.isNaN(0.0F)
                                        ? Float.compare(var297, 0.0F)
                                        : -1)
                                : 0;
                float var307;
                if (var304 > 0) {
                    float var305 = var302 * var297;
                    float var306 = var297 + var283;
                    var307 = var305 / var306;
                } else {
                    var307 = 0.0F;
                }

                float var309 = ((FunTimeRotationDriver) var23).hand.字恘;
                float var310 = ((FunTimeRotationDriver) var23).字悎;
                float var311 = var309 * var310;
                float var312 = var307 * var264;
                float var313 = var311 + var312;

                float var315 = ((FunTimeRotationDriver) var23).hand.字恙;
                float var316 = ((FunTimeRotationDriver) var23).字悏;
                float var317 = var315 * var316;
                float var319;
                if (var116) {
                    var319 = ((FunTimeRotationDriver) var23).hand.字恝;
                } else {
                    var319 = ((FunTimeRotationDriver) var23).hand.字恜;
                }

                float var321 = ((FunTimeRotationDriver) var23).字悐;

                float var323 = (var319 / var321) * var291;
                float var324 = var317 + var323;

                float var327 = ((FunTimeRotationDriver) var23).hand.字恧;

                float var329 = ((FunTimeRotationDriver) var23).hand.字恧;
                float var330 = var327 * var329;

                float var336 = (float) Math.sqrt((double) (1.0F - var330));

                float var338 = ((FunTimeRotationDriver) var23).hand.字恥;
                float var339 = Math.abs(var313);
                float var340 = var338 * var339;

                float var342 = ((FunTimeRotationDriver) var23).hand.字恦;
                float var343 = var340 + var342;

                float var345 = ((FunTimeRotationDriver) var23).hand.字恥;
                float var346 = Math.abs(var324);
                float var347 = var345 * var346;

                float var349 = ((FunTimeRotationDriver) var23).hand.字恦;

                float var351 = ((FunTimeRotationDriver) var23).hand.字恨;
                float var352 = var349 * var351;
                float var353 = var347 + var352;
                float var355 = ((FunTimeRotationDriver) var23).字悕;

                float var358 = ((FunTimeRotationDriver) var23).hand.字恧;
                float var359 = var355 * var358;

                float var366 =
                        (((float) ((FunTimeRotationDriver) var23).random.nextGaussian()) * var343)
                                * var336;
                float var367 = var359 + var366;
                ((FunTimeRotationDriver) var23).字悕 = var367;
                float var369 = ((FunTimeRotationDriver) var23).字悖;

                float var372 = ((FunTimeRotationDriver) var23).hand.字恧;
                float var373 = var369 * var372;

                float var380 =
                        (((float) ((FunTimeRotationDriver) var23).random.nextGaussian()) * var353)
                                * var336;
                float var381 = var373 + var380;
                ((FunTimeRotationDriver) var23).字悖 = var381;
                float var382 = ((FunTimeRotationDriver) var23).字悕;
                float var383 = var313 + var382;
                float var384 = ((FunTimeRotationDriver) var23).字悖;
                float var385 = var324 + var384;

                float var389 = ((FunTimeRotationDriver) var23).字悠 + 1.0F;
                ((FunTimeRotationDriver) var23).字悠 = var389;

                if (((FunTimeRotationDriver) var23).字悧 == 0) {
                    if (((FunTimeRotationDriver) var23).字您 == 0) {
                        int var393 =
                                var297 != 0.0F
                                        ? (!Float.isNaN(var297) && !Float.isNaN(0.0F)
                                                ? Float.compare(var297, 0.0F)
                                                : -1)
                                        : 0;
                        if (var393 > 0) {
                            float var394 = ((FunTimeRotationDriver) var23).字悠;
                            float var395 = ((FunTimeRotationDriver) var23).字悡;
                            int var396 =
                                    var394 != var395
                                            ? (!Float.isNaN(var394) && !Float.isNaN(var395)
                                                    ? Float.compare(var394, var395)
                                                    : -1)
                                            : 0;
                            if (var396 >= 0) {
                                float var398;
                                if (var116) {
                                    var398 = ((FunTimeRotationDriver) var23).hand.字恠;
                                } else {
                                    var398 = ((FunTimeRotationDriver) var23).hand.字恟;
                                }

                                float var400 = ((FunTimeRotationDriver) var23).字悐;
                                float var401 = var398 / var400;

                                float var403 = ((FunTimeRotationDriver) var23).random.nextFloat();

                                float var411 = (float) Math.exp((double) ((-var401) * var297));
                                float var412 = 1.0F - var411;
                                int var413 =
                                        var403 != var412
                                                ? (!Float.isNaN(var403) && !Float.isNaN(var412)
                                                        ? Float.compare(var403, var412)
                                                        : 1)
                                                : 0;
                                if (var413 < 0) {
                                    if (!var174) {
                                        float var416 = ((FunTimeRotationDriver) var23).hand.字恞;
                                        var268 = var291 * var416;
                                    }

                                    int var417;
                                    if (var116) {
                                        var417 = var5;
                                    } else {
                                        var417 = 20;
                                    }

                                    $vm$e10bbaeac6df4a2b(
                                            var23, var264, var268, var91, var96, var417);
                                }
                            }
                        }
                    }
                }

                float var419 = ((FunTimeRotationDriver) var23).hand.字恤;

                float var425 = (float) Math.sqrt((double) ((FunTimeRotationDriver) var23).字悐);
                float var426 = var419 / var425;
                float var428 = ((FunTimeRotationDriver) var23).字悑;
                float var430 = ((FunTimeRotationDriver) var23).字悑;
                float var431 = var383 - var430;
                float var432 = var426 * var431;
                float var433 = var428 + var432;
                ((FunTimeRotationDriver) var23).字悑 = var433;
                float var435 = ((FunTimeRotationDriver) var23).字悒;
                float var437 = ((FunTimeRotationDriver) var23).字悒;
                float var438 = var385 - var437;
                float var439 = var426 * var438;
                float var440 = var435 + var439;
                ((FunTimeRotationDriver) var23).字悒 = var440;
                float var442 = ((FunTimeRotationDriver) var23).字悓;
                float var444 = ((FunTimeRotationDriver) var23).字悑;
                float var446 = ((FunTimeRotationDriver) var23).字悓;
                float var447 = var444 - var446;
                float var448 = var426 * var447;
                float var449 = var442 + var448;
                ((FunTimeRotationDriver) var23).字悓 = var449;
                float var451 = ((FunTimeRotationDriver) var23).字悔;
                float var453 = ((FunTimeRotationDriver) var23).字悒;
                float var455 = ((FunTimeRotationDriver) var23).字悔;
                float var456 = var453 - var455;
                float var457 = var426 * var456;
                float var458 = var451 + var457;
                ((FunTimeRotationDriver) var23).字悔 = var458;
                float[] rotation = ((FunTimeRotationDriver) var23).rotation;

                float var461 = ((FunTimeRotationDriver) var23).字悓;
                rotation[0] = var461;
                float[] rotation2 = ((FunTimeRotationDriver) var23).rotation;

                float var464 = ((FunTimeRotationDriver) var23).字悔;
                rotation2[1] = var464;
                boolean var465 = $vm$ded7650b46636fcb(var23);

                if (((FunTimeRotationDriver) var23).字您 > 0) {
                    int var470 = ((FunTimeRotationDriver) var23).字您 - 1;
                    ((FunTimeRotationDriver) var23).字您 = var470;
                    float[] rotation3 = ((FunTimeRotationDriver) var23).rotation;

                    float[] rotation4 = ((FunTimeRotationDriver) var23).rotation;

                    rotation4[1] = 0.0F;
                    rotation3[0] = 0.0F;

                    ((FunTimeRotationDriver) var23).字悔 = 0.0F;
                    ((FunTimeRotationDriver) var23).字悓 = 0.0F;
                    ((FunTimeRotationDriver) var23).字悒 = 0.0F;
                    ((FunTimeRotationDriver) var23).字悑 = 0.0F;
                } else {
                    if (((FunTimeRotationDriver) var23).字悧 > 0) {
                        int var488 = ((FunTimeRotationDriver) var23).字悧 - 1;
                        ((FunTimeRotationDriver) var23).字悧 = var488;
                        float[] rotation5 = ((FunTimeRotationDriver) var23).rotation;

                        float[] rotation6 = ((FunTimeRotationDriver) var23).rotation;

                        rotation6[1] = 0.0F;
                        rotation5[0] = 0.0F;

                        float var498 = ((FunTimeRotationDriver) var23).字悑 * 0.3F;
                        ((FunTimeRotationDriver) var23).字悑 = var498;

                        float var502 = ((FunTimeRotationDriver) var23).字悒 * 0.3F;
                        ((FunTimeRotationDriver) var23).字悒 = var502;

                        float var506 = ((FunTimeRotationDriver) var23).字悓 * 0.3F;
                        ((FunTimeRotationDriver) var23).字悓 = var506;

                        float var510 = ((FunTimeRotationDriver) var23).字悔 * 0.3F;
                        ((FunTimeRotationDriver) var23).字悔 = var510;
                    } else if (!var465 && !var174 && (!var116 || var107)) {
                        float var512;
                        if (var112) {
                            var512 = ((FunTimeRotationDriver) var23).hand.字恵;
                        } else {
                            var512 = ((FunTimeRotationDriver) var23).hand.字恴;
                        }

                        float var515 = ((FunTimeRotationDriver) var23).random.nextFloat();
                        int var516 =
                                var515 != var512
                                        ? (!Float.isNaN(var515) && !Float.isNaN(var512)
                                                ? Float.compare(var515, var512)
                                                : 1)
                                        : 0;
                        if (var516 < 0) {
                            Random random = ((FunTimeRotationDriver) var23).random;

                            float var521 = ((FunTimeRotationDriver) var23).hand.字恶;

                            float var524 = ((FunTimeRotationDriver) var23).hand.字恷;

                            int var526 = Math.round(rangeBody(random, var521, var524));
                            ((FunTimeRotationDriver) var23).字悧 = var526;
                        }
                    }
                }

                if (!var465) {
                    float var529 = ((FunTimeRotationDriver) var23).rotation[0];

                    float var532 = ((FunTimeRotationDriver) var23).rotation[1];
                    float var533 = $vm$41798925f46270fe(var529, var532);

                    float var535 = ((FunTimeRotationDriver) var23).hand.字恸;
                    int var536 =
                            var533 != var535
                                    ? (!Float.isNaN(var533) && !Float.isNaN(var535)
                                            ? Float.compare(var533, var535)
                                            : 1)
                                    : 0;
                    if (var536 < 0) {
                        float[] rotation7 = ((FunTimeRotationDriver) var23).rotation;

                        float[] rotation8 = ((FunTimeRotationDriver) var23).rotation;

                        rotation8[1] = 0.0F;
                        rotation7[0] = 0.0F;
                    }
                }

                float[] rotation9 = ((FunTimeRotationDriver) var23).rotation;
                $vm$95124f2bccb9b752(var23, rotation9);
                if (var5 <= 0) {
                    if (var174) {
                        $vm$21280e5d205df3d7(var23, var1, var2, var3, var4, var6, var160, var170);
                    } else {
                        $vm$7872bf70c09c5752(
                                var23, var1, var2, var3, var4, var6, var97, var72, var91, var96,
                                var160, var170);
                    }
                }

                if (Float.isFinite(((FunTimeRotationDriver) var23).rotation[0])) {
                    if (Float.isFinite(((FunTimeRotationDriver) var23).rotation[1])) {
                        return $vm$30daa813e00cb547(var23, var1, var2, var4);
                    }
                }

                float[] rotation10 = ((FunTimeRotationDriver) var23).rotation;

                float[] rotation11 = ((FunTimeRotationDriver) var23).rotation;

                rotation11[1] = 0.0F;
                rotation10[0] = 0.0F;
                return $vm$30daa813e00cb547(var23, var1, var2, var4);
            }

            if (((FunTimeRotationDriver) var23).字悟[var269]) {
                float var274 = ((FunTimeRotationDriver) var23).字悙[var269];

                float var276 = ((FunTimeRotationDriver) var23).字悝[var269];
                float var277 = var274 - var276;
                var264 -= var277;

                float var279 = ((FunTimeRotationDriver) var23).字悚[var269];

                float var281 = ((FunTimeRotationDriver) var23).字悞[var269];
                float var282 = var279 - var281;
                var268 -= var282;
            }

            var269 += 1;
        }
    }

    public static void $vm$0ba66568a481588e(Object var0) {
        float var13 = ((FunTimeRotationDriver) var0).hand.字恹;

        float var20 = ((float) ((FunTimeRotationDriver) var0).random.nextGaussian()) * 0.8F;

        int var25 = Math.round($vm$3eeaa3a0d90dc563(var13 + var20, 2.0F, 7.0F));
        ((FunTimeRotationDriver) var0).字悩 = var25;
        boolean missAllowed = ((FunTimeRotationDriver) var0).missAllowed;
        label55:
        if (missAllowed) {
            if (!((FunTimeRotationDriver) var0).字悯) {
                float var29 = ((FunTimeRotationDriver) var0).random.nextFloat();

                int var31 =
                        var29 != 0.05F
                                ? (!Float.isNaN(var29) && !Float.isNaN(0.05F)
                                        ? Float.compare(var29, 0.05F)
                                        : -1)
                                : 0;
                if (var31 >= 0) {
                    break label55;
                }
            }

            ((FunTimeRotationDriver) var0).字悯 = false;

            float var35 = ((FunTimeRotationDriver) var0).random.nextFloat();

            int var37 =
                    var35 != 0.55F
                            ? (!Float.isNaN(var35) && !Float.isNaN(0.55F)
                                    ? Float.compare(var35, 0.55F)
                                    : 1)
                            : 0;
            FunTimeRotationDriver.Miss miss;
            if (var37 < 0) {
                miss = FunTimeRotationDriver.Miss.FLOOR;
            } else {
                int var40 =
                        var35 != 0.85F
                                ? (!Float.isNaN(var35) && !Float.isNaN(0.85F)
                                        ? Float.compare(var35, 0.85F)
                                        : 1)
                                : 0;
                if (var40 < 0) {
                    miss = FunTimeRotationDriver.Miss.SIDE;
                } else {
                    miss = FunTimeRotationDriver.Miss.HIGH;
                }
            }

            ((FunTimeRotationDriver) var0).miss = miss;

            boolean var43 = ((FunTimeRotationDriver) var0).random.nextBoolean();
            float var44;
            if (var43) {
                var44 = 1.0F;
            } else {
                var44 = -1.0F;
            }

            ((FunTimeRotationDriver) var0).字悬 = var44;

            float var47 = ((FunTimeRotationDriver) var0).random.nextFloat();
            ((FunTimeRotationDriver) var0).字悭 = var47;
            return;
        }

        FunTimeRotationDriver.Miss none = FunTimeRotationDriver.Miss.NONE;
        ((FunTimeRotationDriver) var0).miss = none;
    }

    public static void $vm$21280e5d205df3d7(
            Object var0,
            float var1,
            float var2,
            Object var3,
            float var4,
            double var5,
            float var7,
            float var8) {
        float var30 = ((FunTimeRotationDriver) var0).rotation[0];

        float var34 = ((FunTimeRotationDriver) var0).rotation[1];
        Object var35 = $vm$ce88ab45fcf2f697(var0, var1, var2, var30, var34, var4);

        float var37 = ((float[]) var35)[0];

        float var39 = ((float[]) var35)[1];

        if (ShardRotationSampler.rayHits((double[]) var3, var37, var39, var5)) {
            float var43 = ShardRotationSampler.wrap(var7 - var1);
            float var44 = -90.0F;

            float var48 = $vm$3eeaa3a0d90dc563(var8, var44, 90.0F) - var2;

            $vm$8aa4197aa77ccdb0(var0, var1, var2, var3, var4, var5, var43, var48, var35, false);
        }
    }

    public static Object $vm$30daa813e00cb547(Object var0, float var1, float var2, float var3) {
        float var17;
        float var18;
        label107:
        {
            var17 = 0.0F;
            var18 = 0.0F;

            float var21 = ((FunTimeRotationDriver) var0).rotation[0];

            int var23 =
                    var21 != 0.0F
                            ? (!Float.isNaN(var21) && !Float.isNaN(0.0F)
                                    ? Float.compare(var21, 0.0F)
                                    : -1)
                            : 0;
            if (var23 == 0) {
                float var26 = ((FunTimeRotationDriver) var0).rotation[1];

                int var28 =
                        var26 != 0.0F
                                ? (!Float.isNaN(var26) && !Float.isNaN(0.0F)
                                        ? Float.compare(var26, 0.0F)
                                        : -1)
                                : 0;
                if (var28 == 0) {
                    ((FunTimeRotationDriver) var0).字悦 = 0.0F;
                    ((FunTimeRotationDriver) var0).字悥 = 0.0F;
                    break label107;
                }
            }

            float var34 = ((FunTimeRotationDriver) var0).rotation[0];
            float var35 = ((FunTimeRotationDriver) var0).字悥;
            float var36 = var34 + var35;

            float var39 = ((FunTimeRotationDriver) var0).rotation[1];
            float var40 = ((FunTimeRotationDriver) var0).字悦;
            float var41 = var39 + var40;
            var17 = ShardRotationSampler.quantize(var36, var3);
            var18 = ShardRotationSampler.quantize(var41, var3);

            int var43 =
                    var3 != 0.0F
                            ? (!Float.isNaN(var3) && !Float.isNaN(0.0F)
                                    ? Float.compare(var3, 0.0F)
                                    : -1)
                            : 0;
            float var46;
            if (var43 > 0) {
                float var44 = var36 - var17;
                float var45 = -var3;
                var46 = $vm$3eeaa3a0d90dc563(var44, var45, var3);
            } else {
                var46 = 0.0F;
            }

            ((FunTimeRotationDriver) var0).字悥 = var46;

            int var48 =
                    var3 != 0.0F
                            ? (!Float.isNaN(var3) && !Float.isNaN(0.0F)
                                    ? Float.compare(var3, 0.0F)
                                    : -1)
                            : 0;
            float var51;
            if (var48 > 0) {
                float var49 = var41 - var18;
                float var50 = -var3;
                var51 = $vm$3eeaa3a0d90dc563(var49, var50, var3);
            } else {
                var51 = 0.0F;
            }

            ((FunTimeRotationDriver) var0).字悦 = var51;

            int var53 =
                    var3 != 0.0F
                            ? (!Float.isNaN(var3) && !Float.isNaN(0.0F)
                                    ? Float.compare(var3, 0.0F)
                                    : -1)
                            : 0;
            if (var53 > 0) {
                float var54 = $vm$41798925f46270fe(var17, var18);
                float var56 = ((FunTimeRotationDriver) var0).字悢;
                float var58 = ((FunTimeRotationDriver) var0).字患;
                float var59 = $vm$41798925f46270fe(var56, var58);
                float var60 = $vm$92dff403c9b8d536(var0, var59);
                int var61 =
                        var54 != var60
                                ? (!Float.isNaN(var54) && !Float.isNaN(var60)
                                        ? Float.compare(var54, var60)
                                        : 1)
                                : 0;
                if (var61 < 0) {
                    float var65 = Math.signum(((FunTimeRotationDriver) var0).rotation[0]);

                    float var75 =
                            (float)
                                    Math.ceil(
                                            (double)
                                                    (Math.abs(
                                                                    ((FunTimeRotationDriver) var0)
                                                                            .rotation[0])
                                                            / var3));

                    var17 = (var65 * var75) * var3;

                    float var80 = Math.signum(((FunTimeRotationDriver) var0).rotation[1]);

                    float var90 =
                            (float)
                                    Math.ceil(
                                            (double)
                                                    (Math.abs(
                                                                    ((FunTimeRotationDriver) var0)
                                                                            .rotation[1])
                                                            / var3));

                    var18 = (var80 * var90) * var3;

                    ((FunTimeRotationDriver) var0).字悦 = 0.0F;
                    ((FunTimeRotationDriver) var0).字悥 = 0.0F;
                }
            }
        }

        float var95 = var2 + var18;
        float var96 = -90.0F;

        float var98 = $vm$3eeaa3a0d90dc563(var95, var96, 90.0F);
        float var100 = ((FunTimeRotationDriver) var0).字悢;
        float var102 = ((FunTimeRotationDriver) var0).字患;
        float var103 = $vm$41798925f46270fe(var100, var102);
        ((FunTimeRotationDriver) var0).字悤 = var103;
        ((FunTimeRotationDriver) var0).字悢 = var17;
        float var104 = var98 - var2;
        ((FunTimeRotationDriver) var0).字患 = var104;

        float[] var106 = new float[2];

        float var108 = var1 + var17;
        var106[0] = var108;

        var106[1] = var98;
        return var106;
    }

    public static int $vm$3dc385425bdcc6a1(Object var0) {
        try {
            float var12 = ((FunTimeRotationDriver) var0).random.nextFloat();
            int var13 = 0;

            while (true) {
                int length = Array.getLength(ShardRotationSampler.字慕);
                if (var13 >= length) {
                    return Array.getLength(ShardRotationSampler.字慕);
                }

                float var17 = ShardRotationSampler.字慕[var13];
                int var18 =
                        var12 != var17
                                ? (!Float.isNaN(var12) && !Float.isNaN(var17)
                                        ? Float.compare(var12, var17)
                                        : 1)
                                : 0;
                if (var18 <= 0) {
                    return var13 + 1;
                }

                var13++;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static float $vm$3eeaa3a0d90dc563(float var0, float var1, float var2) {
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

    public static float $vm$41798925f46270fe(float var0, float var1) {
        float var14 = var0 * var0;
        float var16 = var1 * var1;

        return (float) Math.sqrt((double) (var14 + var16));
    }

    public static float $vm$4966ce4fd6f27529(Object var0, Object var1, float var2) {
        float var18 = ((FunTimeRotationDriver) var0).字悋 - 1;
        float var19 = Math.min(var2, var18);

        int var21 =
                var19 != 0.0F
                        ? (!Float.isNaN(var19) && !Float.isNaN(0.0F)
                                ? Float.compare(var19, 0.0F)
                                : 1)
                        : 0;
        if (var21 <= 0) {
            return ((float[]) var1)[0];
        } else {
            int var24 = (int) var19;
            float var25 = var24;
            float var26 = var19 - var25;

            int var28 = var24 + 1;
            int var29 = ((FunTimeRotationDriver) var0).字悋;
            float var30;
            if (var28 >= var29) {
                var30 = ((float[]) var1)[var24];
            } else {
                float var31 = ((float[]) var1)[var24];

                int var33 = var24 + 1;
                float var34 = ((float[]) var1)[var33];
                float var35 = ((float[]) var1)[var24];

                float var37 = (var34 - var35) * var26;
                var30 = var31 + var37;
            }

            return var30;
        }
    }

    public static float $vm$6e6aa5531c82bf1e(float var0, float var1) {
        float var13 = Math.signum(var0);

        float var16 = Math.abs(var0) - var1;
        float var17 = Math.max(0.0F, var16);
        return var13 * var17;
    }

    public static void $vm$7872bf70c09c5752(
            Object var0,
            float var1,
            float var2,
            Object var3,
            float var4,
            double var5,
            float var7,
            float var8,
            float var9,
            float var10,
            float var11,
            float var12) {
        float var38 = ((FunTimeRotationDriver) var0).rotation[0];

        float var42 = ((FunTimeRotationDriver) var0).rotation[1];
        Object var43 = $vm$ce88ab45fcf2f697(var0, var1, var2, var38, var42, var4);

        float var45 = ((float[]) var43)[0];

        float var47 = ((float[]) var43)[1];

        if (!ShardRotationSampler.rayHits((double[]) var3, var45, var47, var5)) {
            float var53 = ShardRotationSampler.wrap(((float[]) var43)[0] - var7);

            float var56 = (-var9) * 0.55F;

            float var58 = var9 * 0.55F;
            float var59 = $vm$3eeaa3a0d90dc563(var53, var56, var58);
            float var60 = var7 + var59;

            float var62 = ((float[]) var43)[1];

            float var64 = var10 * 0.55F;
            float var65 = var8 - var64;

            float var67 = var10 * 0.55F;
            float var68 = var8 + var67;
            float var69 = $vm$3eeaa3a0d90dc563(var62, var65, var68);

            float rangeResult = rangeBody(((FunTimeRotationDriver) var0).random, 0.0F, 0.6F);

            float var77 = ShardRotationSampler.wrap(var11 - var60) * rangeResult;
            float var78 = var60 + var77;

            float var80 = var10 * 0.55F;
            float var81 = var8 - var80;

            float var83 = var10 * 0.55F;
            float var84 = var8 + var83;

            float var88 = ($vm$3eeaa3a0d90dc563(var12, var81, var84) - var69) * rangeResult;
            float var89 = var69 + var88;

            float var92 = ShardRotationSampler.wrap(var78 - var1);
            float var94 = var89 - var2;

            $vm$8aa4197aa77ccdb0(var0, var1, var2, var3, var4, var5, var92, var94, var43, true);
        }
    }

    public static void $vm$95124f2bccb9b752(Object var0, Object var1) {
        Object var11 = var0;
        Object var12 = var1;
        float var13 = ((FunTimeRotationDriver) var0).字悢;
        float var14 = ((FunTimeRotationDriver) var0).字患;
        float var15 = $vm$41798925f46270fe(var13, var14);

        float var19 = ShardRotationSampler.envelope(ShardRotationSampler.字慌, var15) * 0.9F;

        int var21 =
                var15 != 0.0F
                        ? (!Float.isNaN(var15) && !Float.isNaN(0.0F)
                                ? Float.compare(var15, 0.0F)
                                : -1)
                        : 0;
        if (var21 == 0) {
            float var22 = ((FunTimeRotationDriver) var0).字悤;

            int var24 =
                    var22 != 2.0F
                            ? (!Float.isNaN(var22) && !Float.isNaN(2.0F)
                                    ? Float.compare(var22, 2.0F)
                                    : -1)
                            : 0;
            if (var24 >= 0) {
                var19 = Math.min(var19, 3.6F);
            }
        }

        float var29 = ShardRotationSampler.envelope(ShardRotationSampler.字慍, var15) * 0.9F;
        int var30 = 0;

        while (true) {
            if (var30 >= 2) {
                float var69 = ((float[]) var12)[0];

                float var71 = ((float[]) var12)[1];
                float var72 = $vm$41798925f46270fe(var69, var71);

                float var75 = $vm$92dff403c9b8d536(var11, var15) * 1.25F;
                int var76 =
                        var72 != var75
                                ? (!Float.isNaN(var72) && !Float.isNaN(var75)
                                        ? Float.compare(var72, var75)
                                        : 1)
                                : 0;
                if (var76 < 0) {
                    int var78 =
                            var15 != 0.0F
                                    ? (!Float.isNaN(var15) && !Float.isNaN(0.0F)
                                            ? Float.compare(var15, 0.0F)
                                            : -1)
                                    : 0;
                    if (var78 > 0) {
                        float var82 = (((FunTimeRotationDriver) var11).字悢 / var15) * var75;
                        ((float[]) var12)[0] = var82;

                        float var86 = (((FunTimeRotationDriver) var11).字患 / var15) * var75;
                        ((float[]) var12)[1] = var86;
                    }
                }

                return;
            }

            float var33 = ((float[]) var12)[0];

            float var35 = ((float[]) var12)[1];
            float var36 = $vm$41798925f46270fe(var33, var35);
            int var37 =
                    var36 != var19
                            ? (!Float.isNaN(var36) && !Float.isNaN(var19)
                                    ? Float.compare(var36, var19)
                                    : -1)
                            : 0;
            if (var37 > 0) {
                float var40 = ((float[]) var12)[0];
                float var41 = var19 / var36;
                float var42 = var40 * var41;
                ((float[]) var12)[0] = var42;

                float var45 = ((float[]) var12)[1];
                float var46 = var19 / var36;
                float var47 = var45 * var46;
                ((float[]) var12)[1] = var47;
            }

            float var49 = ((float[]) var12)[0];
            float var50 = ((FunTimeRotationDriver) var11).字悢;
            float var51 = var49 - var50;

            float var53 = ((float[]) var12)[1];
            float var54 = ((FunTimeRotationDriver) var11).字患;
            float var55 = var53 - var54;
            float var56 = $vm$41798925f46270fe(var51, var55);
            int var57 =
                    var56 != var29
                            ? (!Float.isNaN(var56) && !Float.isNaN(var29)
                                    ? Float.compare(var56, var29)
                                    : -1)
                            : 0;
            if (var57 > 0) {
                float var59 = ((FunTimeRotationDriver) var11).字悢;

                float var61 = (var51 * var29) / var56;
                float var62 = var59 + var61;
                ((float[]) var12)[0] = var62;

                float var64 = ((FunTimeRotationDriver) var11).字患;

                float var66 = (var55 * var29) / var56;
                float var67 = var64 + var66;
                ((float[]) var12)[1] = var67;
            }

            var30++;
        }
    }

    public static void $vm$9d3c4a3491be86c7(Object var0, boolean var1) {
        boolean var11 = var1;
        float var14;
        if (var11) {
            var14 = ((FunTimeRotationDriver) var0).hand.字恬;
        } else {
            var14 = 1.0F;
        }

        float var17 = ((FunTimeRotationDriver) var0).hand.字恫;
        float var18 = 1.0F / var17;
        float var19;
        if (var11) {
            var19 = 2.5F;
        } else {
            var19 = 1.0F;
        }

        float var20 = var18 * var19;

        float var27 = (float) Math.sqrt((double) (2.0F * var20));
        float var29 = ((FunTimeRotationDriver) var0).字悗;

        float var33 = (-((FunTimeRotationDriver) var0).字悗) * var20;

        float var38 = (float) ((FunTimeRotationDriver) var0).random.nextGaussian();

        float var41 = ((FunTimeRotationDriver) var0).hand.字恩;

        float var44 = ((var38 * var41) * var14) * var27;
        float var45 = var33 + var44;
        float var46 = var29 + var45;
        ((FunTimeRotationDriver) var0).字悗 = var46;
        float var48 = ((FunTimeRotationDriver) var0).字悘;

        float var52 = (-((FunTimeRotationDriver) var0).字悘) * var20;

        float var57 = (float) ((FunTimeRotationDriver) var0).random.nextGaussian();

        float var60 = ((FunTimeRotationDriver) var0).hand.字恪;

        float var63 = ((var57 * var60) * var14) * var27;
        float var64 = var52 + var63;
        float var65 = var48 + var64;
        ((FunTimeRotationDriver) var0).字悘 = var65;
        float var67 = ((FunTimeRotationDriver) var0).字悗;
        float var68 = -2.5F;

        float var70 = $vm$3eeaa3a0d90dc563(var67, var68, 2.5F);
        ((FunTimeRotationDriver) var0).字悗 = var70;
        float var72 = ((FunTimeRotationDriver) var0).字悘;
        float var73 = -1.2F;

        float var75 = $vm$3eeaa3a0d90dc563(var72, var73, 1.2F);
        ((FunTimeRotationDriver) var0).字悘 = var75;
    }

    public static void $vm$c49426c922ccb103(Object var0) {
        Arrays.fill(((FunTimeRotationDriver) var0).字悟, false);

        ((FunTimeRotationDriver) var0).字悠 = 99.0F;

        ((FunTimeRotationDriver) var0).字悡 = 0.0F;
    }

    public static float $vm$cadc0e8c73655633(Object var0, float var1, float var2) {
        int var15 = ((FunTimeRotationDriver) var0).字悋;
        label44:
        if (var15 > 0) {
            float var16 = ((FunTimeRotationDriver) var0).字悍;

            float var18 = ShardRotationSampler.wrap(var1 - var16);
            float var19 = Math.abs(var18);

            int var21 =
                    var19 != 45.0F
                            ? (!Float.isNaN(var19) && !Float.isNaN(45.0F)
                                    ? Float.compare(var19, 45.0F)
                                    : -1)
                            : 0;
            if (var21 <= 0) {
                float var24 = ((FunTimeRotationDriver) var0).字悉[0];

                float var26 = Math.abs(var2 - var24);

                int var28 =
                        var26 != 45.0F
                                ? (!Float.isNaN(var26) && !Float.isNaN(45.0F)
                                        ? Float.compare(var26, 45.0F)
                                        : -1)
                                : 0;
                if (var28 <= 0) {
                    float var32 = ((FunTimeRotationDriver) var0).字悌 + var18;
                    ((FunTimeRotationDriver) var0).字悌 = var32;
                    break label44;
                }
            }

            ((FunTimeRotationDriver) var0).字悋 = 0;
        }

        if (((FunTimeRotationDriver) var0).字悋 == 0) {
            ((FunTimeRotationDriver) var0).字悌 = var1;

            ((FunTimeRotationDriver) var0).字悏 = 0.0F;
            ((FunTimeRotationDriver) var0).字悎 = 0.0F;
        }

        ((FunTimeRotationDriver) var0).字悍 = var1;
        float[] var37 = ((FunTimeRotationDriver) var0).字悈;

        float[] var39 = ((FunTimeRotationDriver) var0).字悈;

        System.arraycopy(var37, (byte) 0, var39, (byte) 1, (byte) 7);
        float[] var42 = ((FunTimeRotationDriver) var0).字悉;

        float[] var44 = ((FunTimeRotationDriver) var0).字悉;

        System.arraycopy(var42, (byte) 0, var44, (byte) 1, (byte) 7);
        float[] var47 = ((FunTimeRotationDriver) var0).字悈;

        float var49 = ((FunTimeRotationDriver) var0).字悌;
        var47[0] = var49;
        float[] var50 = ((FunTimeRotationDriver) var0).字悉;

        var50[0] = var2;

        int var57 = Math.min(((FunTimeRotationDriver) var0).字悋 + 1, (byte) 8);
        ((FunTimeRotationDriver) var0).字悋 = var57;
        float[] var59 = ((FunTimeRotationDriver) var0).字悈;

        float var62 = ((FunTimeRotationDriver) var0).hand.字恔;
        float var63 = $vm$4966ce4fd6f27529(var0, var59, var62);
        float[] var65 = ((FunTimeRotationDriver) var0).字悈;

        float var70 = ((FunTimeRotationDriver) var0).hand.字恔 + 1.0F;
        float var71 = $vm$4966ce4fd6f27529(var0, var65, var70);
        float var72 = var63 - var71;
        float[] var74 = ((FunTimeRotationDriver) var0).字悉;

        float var77 = ((FunTimeRotationDriver) var0).hand.字恕;
        float var78 = $vm$4966ce4fd6f27529(var0, var74, var77);
        float[] var80 = ((FunTimeRotationDriver) var0).字悉;

        float var85 = ((FunTimeRotationDriver) var0).hand.字恕 + 1.0F;
        float var86 = $vm$4966ce4fd6f27529(var0, var80, var85);
        float var87 = var78 - var86;
        float var89 = ((FunTimeRotationDriver) var0).字悎;

        float var92 = ((FunTimeRotationDriver) var0).hand.字恗;
        float var94 = ((FunTimeRotationDriver) var0).字悎;
        float var95 = var72 - var94;
        float var96 = var92 * var95;
        float var97 = var89 + var96;
        ((FunTimeRotationDriver) var0).字悎 = var97;
        float var99 = ((FunTimeRotationDriver) var0).字悏;

        float var102 = ((FunTimeRotationDriver) var0).hand.字恗;
        float var104 = ((FunTimeRotationDriver) var0).字悏;
        float var105 = var87 - var104;
        float var106 = var102 * var105;
        float var107 = var99 + var106;
        ((FunTimeRotationDriver) var0).字悏 = var107;
        return ((FunTimeRotationDriver) var0).字悌;
    }

    public static boolean $vm$ded7650b46636fcb(Object var0) {
        Object var10 = var0;
        boolean var11 = false;
        int var12 = 0;

        while (true) {
            if (var12 >= 3) {
                return var11;
            }

            if (((FunTimeRotationDriver) var10).字悟[var12]) {
                var11 = true;
                float[] var16 = ((FunTimeRotationDriver) var10).字悜;

                float var20 = var16[var12] + 1.0F;
                var16[var12] = var20;

                float var23 = ((FunTimeRotationDriver) var10).字悜[var12];

                float var25 = ((FunTimeRotationDriver) var10).字悛[var12];
                float var26 = var23 / var25;
                float var27 = Math.min(1.0F, var26);

                float minimumJerkResult = minimumJerkBody((float) Math.pow((double) var27, 1.08));

                float var38 = ((FunTimeRotationDriver) var10).字悙[var12] * minimumJerkResult;

                float var41 = ((FunTimeRotationDriver) var10).字悚[var12] * minimumJerkResult;
                float[] rotation = ((FunTimeRotationDriver) var10).rotation;

                float var44 = rotation[0];

                float var46 = ((FunTimeRotationDriver) var10).字悝[var12];
                float var47 = var38 - var46;
                float var48 = var44 + var47;
                rotation[0] = var48;
                float[] rotation2 = ((FunTimeRotationDriver) var10).rotation;

                float var51 = rotation2[1];

                float var53 = ((FunTimeRotationDriver) var10).字悞[var12];
                float var54 = var41 - var53;
                float var55 = var51 + var54;
                rotation2[1] = var55;
                float[] var56 = ((FunTimeRotationDriver) var10).字悝;
                var56[var12] = var38;
                float[] var57 = ((FunTimeRotationDriver) var10).字悞;
                var57[var12] = var41;

                int var59 =
                        var27 != 1.0F
                                ? (!Float.isNaN(var27) && !Float.isNaN(1.0F)
                                        ? Float.compare(var27, 1.0F)
                                        : -1)
                                : 0;
                if (var59 >= 0) {
                    boolean[] var60 = ((FunTimeRotationDriver) var10).字悟;

                    var60[var12] = false;
                }
            }

            var12++;
        }
    }

    public static void $vm$e10bbaeac6df4a2b(
            Object var0, float var1, float var2, float var3, float var4, int var5) {
        Object var20 = var0;
        float var21 = $vm$41798925f46270fe(var1, var2);

        int var23 =
                var21 != 0.05F
                        ? (!Float.isNaN(var21) && !Float.isNaN(0.05F)
                                ? Float.compare(var21, 0.05F)
                                : 1)
                        : 0;
        if (var23 >= 0) {
            float var27 = Math.abs(var1) * var3;

            float var29 = Math.abs(var2) * var4;
            float var30 = var27 + var29;

            float var32 = (2.0F * var30) / var21;
            float var33 = Math.max(1.5F, var32);

            double var39 = Math.log((double) ((var21 / var33) + 1.0F));

            double var43 = Math.log(2.0);

            float var47 = (float) (var39 / var43);
            float var48 = ((FunTimeRotationDriver) var0).字悐;

            float var50 = ((FunTimeRotationDriver) var0).hand.字恮;

            float var53 = ((FunTimeRotationDriver) var0).hand.字息 * var47;
            float var54 = var50 + var53;
            float var55 = var48 * var54;

            float var65 =
                    (float) Math.exp(((FunTimeRotationDriver) var0).random.nextGaussian() * 0.15);
            float var66 = var55 * var65;
            if (var5 > 0) {
                if (var5 < 20) {
                    float var69 = var5;
                    float var70 = Math.max(3.5F, var69);
                    var66 = Math.min(var66, var70);
                }
            }

            float var72 = Math.max(3.5F, var66);

            float var75 = ((FunTimeRotationDriver) var0).hand.字恘;
            float var76 = 1.0F - var75;
            float var77 = var72 * var76;

            float var79 = ((FunTimeRotationDriver) var0).hand.字恖;
            float var80 = var77 * var79;

            float var82 = ((FunTimeRotationDriver) var0).字悎 * var80;
            float var83 = var1 + var82;

            float var85 = ((FunTimeRotationDriver) var0).字悏 * var80;
            float var86 = var2 + var85;

            float var88 = ((FunTimeRotationDriver) var0).random.nextFloat();

            float var90 = ((FunTimeRotationDriver) var0).hand.字恱;
            int var91 =
                    var88 != var90
                            ? (!Float.isNaN(var88) && !Float.isNaN(var90)
                                    ? Float.compare(var88, var90)
                                    : 1)
                            : 0;
            float var95;
            if (var91 < 0) {
                var95 = rangeBody(((FunTimeRotationDriver) var0).random, 1.03F, 1.15F);
            } else {
                float var97 = ((FunTimeRotationDriver) var0).hand.字恰;

                float var103 =
                        ((float) ((FunTimeRotationDriver) var0).random.nextGaussian()) * 0.06F;
                var95 = var97 + var103;
            }

            double var105 = ((FunTimeRotationDriver) var0).random.nextGaussian();

            double var109 = ((FunTimeRotationDriver) var0).hand.字恲;

            double var113 = Math.toRadians(var105 * var109);

            float var117 = (float) Math.cos(var113);

            float var120 = (float) Math.sin(var113);
            int var121 = 0;
            int var122 = 0;

            while (true) {
                if (var122 >= 3) {
                    break;
                }

                if (!((FunTimeRotationDriver) var20).字悟[var122]) {
                    var121 = var122;
                    break;
                }

                float var127 = ((FunTimeRotationDriver) var20).字悜[var122];

                float var129 = ((FunTimeRotationDriver) var20).字悛[var122];
                float var130 = var127 / var129;

                float var132 = ((FunTimeRotationDriver) var20).字悜[var121];

                float var134 = ((FunTimeRotationDriver) var20).字悛[var121];
                float var135 = var132 / var134;
                int var136 =
                        var130 != var135
                                ? (!Float.isNaN(var130) && !Float.isNaN(var135)
                                        ? Float.compare(var130, var135)
                                        : -1)
                                : 0;
                if (var136 > 0) {
                    var121 = var122;
                }

                var122++;
            }

            if (((FunTimeRotationDriver) var20).字悟[var121]) {
                float var140 = ((FunTimeRotationDriver) var20).字悙[var121];

                float var142 = ((FunTimeRotationDriver) var20).字悝[var121];

                float var144 = (var140 - var142) / var95;
                var83 += var144;

                float var146 = ((FunTimeRotationDriver) var20).字悚[var121];

                float var148 = ((FunTimeRotationDriver) var20).字悞[var121];

                float var150 = (var146 - var148) / var95;
                var86 += var150;
            }

            float[] var151 = ((FunTimeRotationDriver) var20).字悙;
            float var152 = var83 * var117;
            float var153 = var86 * var120;

            float var155 = (var152 - var153) * var95;
            var151[var121] = var155;
            float[] var156 = ((FunTimeRotationDriver) var20).字悚;
            float var157 = var83 * var120;
            float var158 = var86 * var117;

            float var160 = (var157 + var158) * var95;
            var156[var121] = var160;
            float[] var161 = ((FunTimeRotationDriver) var20).字悛;

            float var165 = ((FunTimeRotationDriver) var20).字悙[var121];

            float var168 = ((FunTimeRotationDriver) var20).字悚[var121];
            float var169 = $vm$41798925f46270fe(var165, var168);

            float var172 = (2.0F * var169) / 48.0F;
            float var173 = Math.max(var72, var172);
            var161[var121] = var173;
            float[] var174 = ((FunTimeRotationDriver) var20).字悜;

            var174[var121] = 0.0F;
            float[] var176 = ((FunTimeRotationDriver) var20).字悝;
            float[] var177 = ((FunTimeRotationDriver) var20).字悞;

            var177[var121] = 0.0F;
            var176[var121] = 0.0F;
            boolean[] var181 = ((FunTimeRotationDriver) var20).字悟;

            var181[var121] = true;

            ((FunTimeRotationDriver) var20).字悠 = 0.0F;

            float var187 = ((FunTimeRotationDriver) var20).字悛[var121];

            float var190 = ((FunTimeRotationDriver) var20).hand.字恳;
            float var191 = var187 * var190;
            float var192 = Math.max(2.0F, var191);

            float var195 = ((FunTimeRotationDriver) var20).random.nextFloat();
            float var196 = var192 + var195;
            ((FunTimeRotationDriver) var20).字悡 = var196;

            ((FunTimeRotationDriver) var20).字悧 = 0;
        }
    }

    public static void $vm$8aa4197aa77ccdb0(
            Object var0,
            float var1,
            float var2,
            Object var3,
            float var4,
            double var5,
            float var7,
            float var8,
            Object var9,
            boolean var10) {
        boolean var27 = var10;

        float[] var32 = new float[2];

        var32[0] = var7;

        var32[1] = var8;

        float var36 = var32[0];

        float var39 = ((FunTimeRotationDriver) var0).rotation[0];
        float var40 = var36 - var39;

        float var42 = var32[1];

        float var45 = ((FunTimeRotationDriver) var0).rotation[1];
        float var46 = var42 - var45;
        float var47 = $vm$41798925f46270fe(var40, var46);

        float var52 = ((FunTimeRotationDriver) var0).rotation[0];

        float var55 = ((FunTimeRotationDriver) var0).rotation[1];
        float var56 = $vm$41798925f46270fe(var52, var55);
        float var57 = 0.3F * var56;
        float var58 = 2.5F + var57;
        int var59 =
                var47 != var58
                        ? (!Float.isNaN(var47) && !Float.isNaN(var58)
                                ? Float.compare(var47, var58)
                                : -1)
                        : 0;
        if (var59 > 0) {
            float var63 = ((FunTimeRotationDriver) var0).rotation[0];

            float var65 = (var40 * var58) / var47;
            float var66 = var63 + var65;
            var32[0] = var66;

            float var70 = ((FunTimeRotationDriver) var0).rotation[1];

            float var72 = (var46 * var58) / var47;
            float var73 = var70 + var72;
            var32[1] = var73;
        }

        $vm$95124f2bccb9b752(var0, var32);

        float var75 = var32[0];

        float var77 = var32[1];
        Object var78 = $vm$ce88ab45fcf2f697(var0, var1, var2, var75, var77, var4);

        float var80 = ((float[]) var78)[0];

        float var82 = ((float[]) var78)[1];
        boolean var83 = ShardRotationSampler.rayHits((double[]) var3, var80, var82, var5);
        if (var27) {
            if (!var83) {
                float var85 = ((float[]) var78)[0];

                float var87 = ((float[]) var78)[1];
                float var88 = ShardRotationSampler.miss((double[]) var3, var85, var87);

                float var90 = ((float[]) var9)[0];

                float var92 = ((float[]) var9)[1];
                float var93 = ShardRotationSampler.miss((double[]) var3, var90, var92);
                int var94 =
                        var88 != var93
                                ? (!Float.isNaN(var88) && !Float.isNaN(var93)
                                        ? Float.compare(var88, var93)
                                        : -1)
                                : 0;
                if (var94 >= 0) {
                    return;
                }
            }
        } else if (var83) {
            return;
        }

        float[] rotation = ((FunTimeRotationDriver) var0).rotation;

        float var98 = var32[0];
        rotation[0] = var98;
        float[] rotation2 = ((FunTimeRotationDriver) var0).rotation;

        float var102 = var32[1];
        rotation2[1] = var102;

        float var109 = ((FunTimeRotationDriver) var0).rotation[0] * 0.5F;
        ((FunTimeRotationDriver) var0).字悑 = var109;
        ((FunTimeRotationDriver) var0).字悓 = var109;

        float var116 = ((FunTimeRotationDriver) var0).rotation[1] * 0.5F;
        ((FunTimeRotationDriver) var0).字悒 = var116;
        ((FunTimeRotationDriver) var0).字悔 = var116;
        $vm$c49426c922ccb103(var0);
    }

    public static float $vm$92dff403c9b8d536(Object var0, float var1) {
        int var14 =
                var1 != 32.0F
                        ? (!Float.isNaN(var1) && !Float.isNaN(32.0F)
                                ? Float.compare(var1, 32.0F)
                                : -1)
                        : 0;
        if (var14 >= 0) {
            return 0.38F;
        } else {
            float var16 = ((FunTimeRotationDriver) var0).字悤;

            int var18 =
                    var16 != 1.0F
                            ? (!Float.isNaN(var16) && !Float.isNaN(1.0F)
                                    ? Float.compare(var16, 1.0F)
                                    : 1)
                            : 0;
            if (var18 <= 0) {
                int var20 =
                        var1 != 8.0F
                                ? (!Float.isNaN(var1) && !Float.isNaN(8.0F)
                                        ? Float.compare(var1, 8.0F)
                                        : -1)
                                : 0;
                if (var20 >= 0) {
                    return 1.0F;
                }
            }

            return 0.0F;
        }
    }

    public static Object $vm$ce88ab45fcf2f697(
            Object var0, float var1, float var2, float var3, float var4, float var5) {
        int var22 =
                var3 != 0.0F
                        ? (!Float.isNaN(var3) && !Float.isNaN(0.0F)
                                ? Float.compare(var3, 0.0F)
                                : -1)
                        : 0;
        if (var22 == 0) {
            int var24 =
                    var4 != 0.0F
                            ? (!Float.isNaN(var4) && !Float.isNaN(0.0F)
                                    ? Float.compare(var4, 0.0F)
                                    : -1)
                            : 0;
            if (var24 == 0) {
                float[] var26 = new float[2];

                var26[0] = var1;

                var26[1] = var2;
                return var26;
            }
        }

        float[] var30 = new float[2];

        float var32 = ((FunTimeRotationDriver) var0).字悥;

        float var34 = ShardRotationSampler.quantize(var3 + var32, var5);
        float var35 = var1 + var34;
        var30[0] = var35;

        float var37 = ((FunTimeRotationDriver) var0).字悦;

        float var39 = ShardRotationSampler.quantize(var4 + var37, var5);
        float var40 = var2 + var39;
        float var41 = -90.0F;

        float var43 = $vm$3eeaa3a0d90dc563(var40, var41, 90.0F);
        var30[1] = var43;
        return var30;
    }

    public static final class Hand {
        final float 字恔;
        final float 字恕;
        final float 字恖;
        final float 字恗;
        final float 字恘;
        final float 字恙;
        final float 字恚;
        final float 字恛;
        final float 字恜;
        final float 字恝;
        final float 字恞;
        final float 字恟;
        final float 字恠;
        final float 字恡;
        final float 字恢;
        final float 字恣;
        final float 字恤;
        final float 字恥;
        final float 字恦;
        final float 字恧;
        final float 字恨;
        final float 字恩;
        final float 字恪;
        final float 字恫;
        final float 字恬;
        final float 字恭;
        final float 字恮;
        final float 字息;
        final float 字恰;
        final float 字恱;
        final float 字恲;
        final float 字恳;
        final float 字恴;
        final float 字恵;
        final float 字恶;
        final float 字恷;
        final float 字恸;
        final float 字恹;

        Hand(Random var1) {
            this.字恔 = FunTimeRotationDriver.$vm$access$2(var1, 0.1F, 0.8F);

            this.字恕 = FunTimeRotationDriver.$vm$access$2(var1, 0.0F, 0.6F);

            this.字恖 = FunTimeRotationDriver.$vm$access$2(var1, 0.2F, 0.6F);

            this.字恗 = FunTimeRotationDriver.$vm$access$2(var1, 0.7F, 0.95F);

            this.字恘 = FunTimeRotationDriver.$vm$access$2(var1, 0.45F, 0.7F);

            this.字恙 = FunTimeRotationDriver.$vm$access$2(var1, 0.15F, 0.4F);

            this.字恚 = FunTimeRotationDriver.$vm$access$2(var1, 0.0F, 0.03F);

            this.字恛 = FunTimeRotationDriver.$vm$access$2(var1, 0.06F, 0.12F);

            this.字恜 = FunTimeRotationDriver.$vm$access$2(var1, 0.08F, 0.14F);

            this.字恝 = FunTimeRotationDriver.$vm$access$2(var1, 0.14F, 0.22F);

            this.字恞 = FunTimeRotationDriver.$vm$access$2(var1, 0.25F, 0.5F);

            this.字恟 = FunTimeRotationDriver.$vm$access$2(var1, 0.25F, 0.45F);

            this.字恠 = FunTimeRotationDriver.$vm$access$2(var1, 0.8F, 1.3F);

            this.字恡 = FunTimeRotationDriver.$vm$access$2(var1, 0.6F, 1.0F);

            this.字恢 = FunTimeRotationDriver.$vm$access$2(var1, 0.3F, 0.5F);

            this.字恣 = FunTimeRotationDriver.$vm$access$2(var1, 0.5F, 0.8F);

            this.字恤 = FunTimeRotationDriver.$vm$access$2(var1, 0.6F, 0.85F);

            this.字恥 = FunTimeRotationDriver.$vm$access$2(var1, 0.06F, 0.12F);

            this.字恦 = FunTimeRotationDriver.$vm$access$2(var1, 0.8F, 2.0F);

            this.字恧 = FunTimeRotationDriver.$vm$access$2(var1, 0.82F, 0.92F);

            this.字恨 = FunTimeRotationDriver.$vm$access$2(var1, 0.08F, 0.2F);

            this.字恩 = FunTimeRotationDriver.$vm$access$2(var1, 0.35F, 0.75F);

            this.字恪 = FunTimeRotationDriver.$vm$access$2(var1, 0.25F, 0.5F);

            this.字恫 = FunTimeRotationDriver.$vm$access$2(var1, 8.0F, 18.0F);

            this.字恬 = FunTimeRotationDriver.$vm$access$2(var1, 0.3F, 0.5F);

            this.字恭 = FunTimeRotationDriver.$vm$access$2(var1, 0.38F, 0.62F);

            this.字恮 = FunTimeRotationDriver.$vm$access$2(var1, 2.5F, 3.5F);

            this.字息 = FunTimeRotationDriver.$vm$access$2(var1, 0.9F, 1.5F);

            this.字恰 = FunTimeRotationDriver.$vm$access$2(var1, 0.82F, 0.95F);

            this.字恱 = FunTimeRotationDriver.$vm$access$2(var1, 0.1F, 0.25F);

            this.字恲 = FunTimeRotationDriver.$vm$access$2(var1, 2.0F, 5.0F);

            this.字恳 = FunTimeRotationDriver.$vm$access$2(var1, 0.45F, 0.75F);

            this.字恴 = FunTimeRotationDriver.$vm$access$2(var1, 0.004F, 0.012F);

            this.字恵 = FunTimeRotationDriver.$vm$access$2(var1, 0.04F, 0.09F);

            this.字恶 = FunTimeRotationDriver.$vm$access$2(var1, 1.5F, 2.5F);

            this.字恷 = FunTimeRotationDriver.$vm$access$2(var1, 4.0F, 6.0F);

            this.字恸 = FunTimeRotationDriver.$vm$access$2(var1, 0.03F, 0.08F);

            this.字恹 = FunTimeRotationDriver.$vm$access$2(var1, 3.0F, 6.0F);
        }
    }

    public static enum Miss {
        NONE,
        FLOOR,
        SIDE,
        HIGH;

        public static Object $vm$9e138abe9e454e82(Object var0) {
            Enum var12 = Enum.valueOf(FunTimeRotationDriver.Miss.class, (String) var0);
            return (FunTimeRotationDriver.Miss) var12;
        }

        public static Object $vm$bd750f323534b83c() {
            return (FunTimeRotationDriver.Miss[]) ((Object) values().clone());
        }

        public static Object $vm$c6ee2831335e1a79() {
            FunTimeRotationDriver.Miss[] var10 = new FunTimeRotationDriver.Miss[4];

            FunTimeRotationDriver.Miss none = NONE;
            var10[0] = none;

            FunTimeRotationDriver.Miss floor = FLOOR;
            var10[1] = floor;

            FunTimeRotationDriver.Miss side = SIDE;
            var10[2] = side;

            FunTimeRotationDriver.Miss high = HIGH;
            var10[3] = high;
            return var10;
        }
    }
}
