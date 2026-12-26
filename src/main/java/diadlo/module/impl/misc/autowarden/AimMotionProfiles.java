package diadlo.module.impl.misc.autowarden;

import java.lang.reflect.Array;
import java.util.Arrays;

import java.util.Random;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

final class AimMotionProfiles {
    static final double MAX_YAW_STEP = 87.48002;
    static final double MAX_PITCH_STEP = 21.3000014;
    static final double MAX_YAW_ACCELERATION = 69.955752;
    static final double MAX_PITCH_ACCELERATION = 20.4;
    static final double MAX_YAW_JERK = 89.1643825;
    static final double MAX_PITCH_JERK = 32.1;
    private static final AimMotionProfiles.Profile[] PROFILES;
    private static final Object selectionWeights;

    static AimMotionProfiles.Profile get(int index) {
        return (AimMotionProfiles.Profile) getBody(index);
    }

    static int select(
            Random random,
            double angle,
            double distance,
            double speed,
            double targetSpeed,
            int previousIndex) {
        return selectBody(random, angle, distance, speed, targetSpeed, previousIndex);
    }

    private static double[] cumulative(double[] samples, boolean absolute) {
        return (double[]) cumulativeBody(samples, absolute);
    }

    private static double interpolate(double[] samples, double tick) {
        return interpolateBody(samples, tick);
    }

    private static double differencePeak(double[] samples, int order) {
        return differencePeakBody(samples, order);
    }

    private AimMotionProfiles() {}

    // $VF: synthetic method
    private static double[] lambda$static$0() {
        return (double[]) newWeightBufferBody();
    }

    // $VF: synthetic method
    private static DoubleUnaryOperator absoluteValueOperator() {
        return $vm$lambdaFactory$1722();
    }

    // $VF: synthetic method
    private static Supplier<double[]> weightBufferFactory() {
        return $vm$lambdaFactory$1723();
    }

    public static double[] $vm$access$14(double[] var0, boolean var1) {
        return cumulative(var0, var1);
    }

    public static double $vm$access$15(double[] var0, int var1) {
        return differencePeak(var0, var1);
    }

    static {
        AimMotionProfiles.Profile[] profiles = new AimMotionProfiles.Profile[36];
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var1 = new double[3];
        var1[0] = 1.7995605;
        var1[1] = 8.850098;
        var1[2] = 3.0002441;
        double[] var2 = new double[3];
        var2[0] = -0.8999939;
        var2[1] = -5.8499928;
        var2[2] = 0.2999992;
        AimMotionProfiles.Profile profile =
                new AimMotionProfiles.Profile(0.0139691, 0.2433168, 0.1259618, var1, var2);
        profiles[0] = profile;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var4 = new double[3];
        var4[0] = 3.4484863;
        var4[1] = 8.248779;
        var4[2] = 2.848877;
        double[] var5 = new double[3];
        var5[0] = 0.300003;
        var5[1] = -0.1500015;
        var5[2] = 0.1500015;
        AimMotionProfiles.Profile profile2 =
                new AimMotionProfiles.Profile(0.6626662, 0.1951833, 0.1598904, var4, var5);
        profiles[1] = profile2;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var7 = new double[3];
        var7[0] = 2.8486328;
        var7[1] = 6.449951;
        var7[2] = 1.9499512;
        double[] var8 = new double[3];
        var8[0] = 1.2000122;
        var8[1] = -3.1500092;
        var8[2] = -19.649998;
        AimMotionProfiles.Profile profile3 =
                new AimMotionProfiles.Profile(0.1437468, 0.2128454, 0.1321699, var7, var8);
        profiles[2] = profile3;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var10 = new double[3];
        var10[0] = 11.8498535;
        var10[1] = 18.29956;
        var10[2] = 8.850342;
        double[] var11 = new double[3];
        var11[0] = -13.050003;
        var11[1] = -10.800002;
        var11[2] = -0.3000002;
        AimMotionProfiles.Profile profile4 =
                new AimMotionProfiles.Profile(1.0549441, 0.1579389, 0.1932233, var10, var11);
        profiles[3] = profile4;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var13 = new double[4];
        var13[0] = 0.4494629;
        var13[1] = 4.9501953;
        var13[2] = 13.950195;
        var13[3] = 12.150391;
        double[] var14 = new double[4];
        var14[0] = 5.7000046;
        var14[1] = 7.799999;
        var14[2] = 11.099991;
        var14[3] = 2.4000015;
        AimMotionProfiles.Profile profile5 =
                new AimMotionProfiles.Profile(0.0444214, 0.2381783, 0.1236088, var13, var14);
        profiles[4] = profile5;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var16 = new double[3];
        var16[0] = 8.399414;
        var16[1] = 19.799316;
        var16[2] = 9.300293;
        double[] var17 = new double[3];
        var17[0] = -1.9499931;
        var17[1] = -2.9999943;
        var17[2] = -5.700001;
        AimMotionProfiles.Profile profile6 =
                new AimMotionProfiles.Profile(0.6575918, 0.2079108, 0.1765167, var16, var17);
        profiles[5] = profile6;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var19 = new double[4];
        var19[0] = 1.7993164;
        var19[1] = 14.549805;
        var19[2] = 22.948486;
        var19[3] = 18.599121;
        double[] var20 = new double[4];
        var20[0] = 0.0;
        var20[1] = -0.7500038;
        var20[2] = -8.85;
        var20[3] = -11.100004;
        AimMotionProfiles.Profile profile7 =
                new AimMotionProfiles.Profile(1.7771862, 0.179293, 0.1524484, var19, var20);
        profiles[6] = profile7;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var22 = new double[4];
        var22[0] = 9.0;
        var22[1] = 36.450684;
        var22[2] = 22.950928;
        var22[3] = 5.8498535;
        double[] var23 = new double[4];
        var23[0] = -2.2499962;
        var23[1] = -0.7499981;
        var23[2] = 4.649994;
        var23[3] = 2.5499954;
        AimMotionProfiles.Profile profile8 =
                new AimMotionProfiles.Profile(1.2899411, 0.1710833, 0.1907092, var22, var23);
        profiles[7] = profile8;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var25 = new double[5];
        var25[0] = 0.7495117;
        var25[1] = 4.048584;
        var25[2] = 14.099609;
        var25[3] = 34.198486;
        var25[4] = 4.7993164;
        double[] var26 = new double[5];
        var26[0] = 2.4000168;
        var26[1] = 3.450016;
        var26[2] = 2.4000092;
        var26[3] = -16.199997;
        var26[4] = -16.35;
        AimMotionProfiles.Profile profile9 =
                new AimMotionProfiles.Profile(0.2544348, 0.0816732, 0.0, var25, var26);
        profiles[8] = profile9;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var28 = new double[3];
        var28[0] = 37.80005;
        var28[1] = 54.0;
        var28[2] = 32.699463;
        double[] var29 = new double[3];
        var29[0] = -14.549988;
        var29[1] = -4.199997;
        var29[2] = -4.500002;
        AimMotionProfiles.Profile profile10 =
                new AimMotionProfiles.Profile(0.6597578, 0.1078408, 0.1722421, var28, var29);
        profiles[9] = profile10;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var31 = new double[4];
        var31[0] = 26.250488;
        var31[1] = 57.0;
        var31[2] = 41.70117;
        var31[3] = 40.35083;
        double[] var32 = new double[4];
        var32[0] = -6.5999947;
        var32[1] = -9.449982;
        var32[2] = -2.099987;
        var32[3] = 2.250019;
        AimMotionProfiles.Profile profile11 =
                new AimMotionProfiles.Profile(0.0, 0.1278689, 0.1238136, var31, var32);
        profiles[10] = profile11;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var34 = new double[4];
        var34[0] = 1.8007812;
        var34[1] = 25.5;
        var34[2] = 84.599365;
        var34[3] = 52.50049;
        double[] var35 = new double[4];
        var35[0] = 8.10001;
        var35[1] = 11.100018;
        var35[2] = -9.599991;
        var35[3] = -8.849979;
        AimMotionProfiles.Profile profile12 =
                new AimMotionProfiles.Profile(0.4573524, 0.1501831, 0.2333689, var34, var35);
        profiles[11] = profile12;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var37 = new double[3];
        var37[0] = 3.2999878;
        var37[1] = 5.550003;
        var37[2] = 0.8999786;
        double[] var38 = new double[3];
        var38[0] = 3.899999;
        var38[1] = 7.950001;
        var38[2] = 5.250002;
        AimMotionProfiles.Profile profile13 =
                new AimMotionProfiles.Profile(1.1312111, 0.4370151, 0.2513514, var37, var38);
        profiles[12] = profile13;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var40 = new double[3];
        var40[0] = 3.0000305;
        var40[1] = 11.25;
        var40[2] = 1.3500061;
        double[] var41 = new double[3];
        var41[0] = 0.2999992;
        var41[1] = 2.699995;
        var41[2] = 1.3499966;
        AimMotionProfiles.Profile profile14 =
                new AimMotionProfiles.Profile(1.5189835, 0.1574177, 0.0567001, var40, var41);
        profiles[13] = profile14;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var43 = new double[3];
        var43[0] = 2.3999977;
        var43[1] = 4.5;
        var43[2] = 1.9500008;
        double[] var44 = new double[3];
        var44[0] = -0.8999977;
        var44[1] = -1.4999962;
        var44[2] = 0.2999992;
        AimMotionProfiles.Profile profile15 =
                new AimMotionProfiles.Profile(1.9059171, 0.0480018, 0.2234077, var43, var44);
        profiles[14] = profile15;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var46 = new double[3];
        var46[0] = 7.6500244;
        var46[1] = 15.150024;
        var46[2] = 8.400024;
        double[] var47 = new double[3];
        var47[0] = 0.9000092;
        var47[1] = -3.4500008;
        var47[2] = -9.299999;
        AimMotionProfiles.Profile profile16 =
                new AimMotionProfiles.Profile(1.8613813, 0.0, 0.3105348, var46, var47);
        profiles[15] = profile16;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var49 = new double[4];
        var49[0] = 4.8000183;
        var49[1] = 8.549957;
        var49[2] = 8.550018;
        var49[3] = 2.8500366;
        double[] var50 = new double[4];
        var50[0] = -10.800001;
        var50[1] = -1.0500011;
        var50[2] = 3.6000023;
        var50[3] = 5.1000004;
        AimMotionProfiles.Profile profile17 =
                new AimMotionProfiles.Profile(1.0271773, 0.1775186, 0.1615187, var49, var50);
        profiles[16] = profile17;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var52 = new double[4];
        var52[0] = 1.6500244;
        var52[1] = 6.8999634;
        var52[2] = 19.649963;
        var52[3] = 0.4500122;
        double[] var53 = new double[4];
        var53[0] = 1.0499992;
        var53[1] = -6.6000023;
        var53[2] = -15.450003;
        var53[3] = 0.4499989;
        AimMotionProfiles.Profile profile18 =
                new AimMotionProfiles.Profile(0.9665977, 0.0773969, 0.1592862, var52, var53);
        profiles[17] = profile18;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var55 = new double[4];
        var55[0] = 3.899994;
        var55[1] = 13.199951;
        var55[2] = 28.949982;
        var55[3] = 17.699982;
        double[] var56 = new double[4];
        var56[0] = 0.1499996;
        var56[1] = 1.7999992;
        var56[2] = 4.649994;
        var56[3] = 1.5000038;
        AimMotionProfiles.Profile profile19 =
                new AimMotionProfiles.Profile(0.7850009, 0.1712541, 0.1030369, var55, var56);
        profiles[18] = profile19;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var58 = new double[5];
        var58[0] = 4.9499817;
        var58[1] = 29.100037;
        var58[2] = 10.200012;
        var58[3] = 1.2000122;
        var58[4] = 5.100006;
        double[] var59 = new double[5];
        var59[0] = -2.5500011;
        var59[1] = -19.200003;
        var59[2] = -29.850004;
        var59[3] = -17.250004;
        var59[4] = -10.799999;
        AimMotionProfiles.Profile profile20 =
                new AimMotionProfiles.Profile(2.6609281, 0.2623268, 0.0187257, var58, var59);
        profiles[19] = profile20;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var61 = new double[4];
        var61[0] = 19.650002;
        var61[1] = 35.850014;
        var61[2] = 24.450005;
        var61[3] = 6.5999985;
        double[] var62 = new double[4];
        var62[0] = -1.0499992;
        var62[1] = 0.0;
        var62[2] = 2.25;
        var62[3] = -0.7499981;
        AimMotionProfiles.Profile profile21 =
                new AimMotionProfiles.Profile(0.8267778, 0.1800141, 0.1858962, var61, var62);
        profiles[20] = profile21;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var64 = new double[4];
        var64[0] = 13.649963;
        var64[1] = 43.950012;
        var64[2] = 62.100098;
        var64[3] = 12.150024;
        double[] var65 = new double[4];
        var65[0] = 5.3999996;
        var65[1] = 7.199999;
        var65[2] = 6.9000053;
        var65[3] = -1.9500008;
        AimMotionProfiles.Profile profile22 =
                new AimMotionProfiles.Profile(0.3008718, 0.1494448, 0.0358085, var64, var65);
        profiles[21] = profile22;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var67 = new double[5];
        var67[0] = 8.399998;
        var67[1] = 40.50001;
        var67[2] = 71.09999;
        var67[3] = 42.600006;
        var67[4] = 5.25;
        double[] var68 = new double[5];
        var68[0] = -3.300003;
        var68[1] = -6.1500053;
        var68[2] = -5.0999994;
        var68[3] = -1.1999989;
        var68[4] = 0.4499989;
        AimMotionProfiles.Profile profile23 =
                new AimMotionProfiles.Profile(1.548491, 0.2325113, 0.2868069, var67, var68);
        profiles[22] = profile23;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var70 = new double[4];
        var70[0] = 5.699997;
        var70[1] = 32.549995;
        var70[2] = 44.850014;
        var70[3] = 16.050003;
        double[] var71 = new double[4];
        var71[0] = -0.5999985;
        var71[1] = -7.199997;
        var71[2] = -13.500008;
        var71[3] = -7.5;
        AimMotionProfiles.Profile profile24 =
                new AimMotionProfiles.Profile(0.6695054, 0.0596471, 0.0, var70, var71);
        profiles[23] = profile24;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var73 = new double[3];
        var73[0] = 2.1;
        var73[1] = 6.15;
        var73[2] = 1.65;
        double[] var74 = new double[3];
        var74[0] = 1.65;
        var74[1] = -4.5;
        var74[2] = -19.05;
        AimMotionProfiles.Profile profile25 =
                new AimMotionProfiles.Profile(1.7952, 0.0, 0.0, var73, var74);
        profiles[24] = profile25;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var76 = new double[3];
        var76[0] = 2.4;
        var76[1] = 5.25;
        var76[2] = 0.75;
        double[] var77 = new double[3];
        var77[0] = 0.6;
        var77[1] = 0.9;
        var77[2] = 0.75;
        AimMotionProfiles.Profile profile26 =
                new AimMotionProfiles.Profile(1.652, 0.0, 0.0, var76, var77);
        profiles[25] = profile26;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var79 = new double[3];
        var79[0] = 3.75;
        var79[1] = 10.8;
        var79[2] = 4.2;
        double[] var80 = new double[3];
        var80[0] = 1.65;
        var80[1] = 2.25;
        var80[2] = -2.1;
        AimMotionProfiles.Profile profile27 =
                new AimMotionProfiles.Profile(2.2941, 0.0, 0.0, var79, var80);
        profiles[26] = profile27;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var82 = new double[3];
        var82[0] = 2.5493;
        var82[1] = 13.5;
        var82[2] = 8.2495;
        double[] var83 = new double[3];
        var83[0] = 3.0;
        var83[1] = 7.8;
        var83[2] = 8.4;
        AimMotionProfiles.Profile profile28 =
                new AimMotionProfiles.Profile(1.7447, 0.0, 0.0, var82, var83);
        profiles[27] = profile28;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var85 = new double[3];
        var85[0] = 4.35;
        var85[1] = 21.7499;
        var85[2] = 17.4;
        double[] var86 = new double[3];
        var86[0] = 1.2;
        var86[1] = -4.65;
        var86[2] = -3.6;
        AimMotionProfiles.Profile profile29 =
                new AimMotionProfiles.Profile(1.0583, 0.0, 0.0, var85, var86);
        profiles[28] = profile29;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var88 = new double[3];
        var88[0] = 8.4;
        var88[1] = 13.65;
        var88[2] = 2.7;
        double[] var89 = new double[3];
        var89[0] = 1.05;
        var89[1] = 3.0;
        var89[2] = -2.25;
        AimMotionProfiles.Profile profile30 =
                new AimMotionProfiles.Profile(0.3869, 0.0, 0.0, var88, var89);
        profiles[29] = profile30;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var91 = new double[3];
        var91[0] = 14.2502;
        var91[1] = 29.5498;
        var91[2] = 15.3;
        double[] var92 = new double[3];
        var92[0] = -3.9;
        var92[1] = 2.4;
        var92[2] = 3.0;
        AimMotionProfiles.Profile profile31 =
                new AimMotionProfiles.Profile(0.5198, 0.0, 0.0, var91, var92);
        profiles[30] = profile31;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var94 = new double[4];
        var94[0] = 2.1;
        var94[1] = 24.9;
        var94[2] = 23.55;
        var94[3] = 4.2;
        double[] var95 = new double[4];
        var95[0] = 0.15;
        var95[1] = -18.9;
        var95[2] = -12.15;
        var95[3] = -2.4;
        AimMotionProfiles.Profile profile32 =
                new AimMotionProfiles.Profile(0.16835, 0.0, 0.0, var94, var95);
        profiles[31] = profile32;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var97 = new double[4];
        var97[0] = 3.3;
        var97[1] = 21.3;
        var97[2] = 34.65;
        var97[3] = 16.35;
        double[] var98 = new double[4];
        var98[0] = 1.35;
        var98[1] = 5.7;
        var98[2] = 5.7;
        var98[3] = 3.9;
        AimMotionProfiles.Profile profile33 =
                new AimMotionProfiles.Profile(1.5607, 0.0, 0.0, var97, var98);
        profiles[32] = profile33;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var100 = new double[5];
        var100[0] = 13.8;
        var100[1] = 15.3;
        var100[2] = 54.0001;
        var100[3] = 51.15;
        var100[4] = 2.25;
        double[] var101 = new double[5];
        var101[0] = -9.0;
        var101[1] = 3.9;
        var101[2] = 12.0;
        var101[3] = 2.85;
        var101[4] = 1.65;
        AimMotionProfiles.Profile profile34 =
                new AimMotionProfiles.Profile(1.2772, 0.0, 0.0, var100, var101);
        profiles[33] = profile34;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var103 = new double[5];
        var103[0] = 9.75;
        var103[1] = 15.0005;
        var103[2] = 73.6504;
        var103[3] = 68.25;
        var103[4] = 16.0503;
        double[] var104 = new double[5];
        var104[0] = 0.3;
        var104[1] = 2.25;
        var104[2] = -1.35;
        var104[3] = 4.8;
        var104[4] = 4.2;
        AimMotionProfiles.Profile profile35 =
                new AimMotionProfiles.Profile(1.0524, 0.0, 0.0, var103, var104);
        profiles[34] = profile35;
        ClassInitialization.ensureInitialized(AimMotionProfiles.Profile.class);
        double[] var106 = new double[4];
        var106[0] = 4.3496;
        var106[1] = 27.6006;
        var106[2] = 45.4497;
        var106[3] = 26.9995;
        double[] var107 = new double[4];
        var107[0] = 1.95;
        var107[1] = 12.0;
        var107[2] = 6.3;
        var107[3] = 0.15;
        AimMotionProfiles.Profile profile36 =
                new AimMotionProfiles.Profile(0.2562, 0.0, 0.0, var106, var107);
        profiles[35] = profile36;
        PROFILES = profiles;

        ThreadLocal selectionWeights2 = ThreadLocal.withInitial((Supplier) weightBufferFactory());
        selectionWeights = selectionWeights2;
    }

    public static double $vm$access$48(double[] var0, double var1) {
        return interpolate(var0, var1);
    }

    public static Object getBody(int index) {
        return PROFILES[index];
    }

    public static Object newWeightBufferBody() {
        try {
            int length = Array.getLength(PROFILES);
            return new double[length];
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static int selectBody(
            Object random,
            double angle,
            double distance,
            double speed,
            double targetSpeed,
            int previousIndex) {
        try {
            double var19 = angle;
            double var21 = distance;
            double var23 = speed;
            double var25 = targetSpeed;
            int var27 = previousIndex;

            Object var30 = ((ThreadLocal) selectionWeights).get();
            double[] var31 = (double[]) var30;
            double var32 = 0.0;
            int var34 = 0;

            while (true) {
                int length = Array.getLength(PROFILES);
                if (var34 >= length) {
                    double var120 = ((Random) random).nextDouble() * var32;
                    int var122 = 0;

                    while (true) {
                        int length2 = Array.getLength(var31);
                        if (var122 >= length2) {
                            return 0;
                        }

                        double var124 = var31[var122];
                        double var126 = var120 - var124;
                        var120 = var126;

                        int var130 =
                                var126 != 0.0
                                        ? (!Double.isNaN(var126) && !Double.isNaN(0.0)
                                                ? Double.compare(var126, 0.0)
                                                : 1)
                                        : 0;
                        if (var130 <= 0) {
                            double var131 = var31[var122];

                            int var135 =
                                    var131 != 0.0
                                            ? (!Double.isNaN(var131) && !Double.isNaN(0.0)
                                                    ? Double.compare(var131, 0.0)
                                                    : -1)
                                            : 0;
                            if (var135 > 0) {
                                return var122;
                            }
                        }

                        var122++;
                    }
                }

                Object var38 = PROFILES[var34];

                double var41 = var19 + 1.0;

                double var47 = AimMotionProfiles.Profile.angleBody(var38) + 1.0;

                double var57 = Math.abs(Math.log(var41 / var47)) * 2.5;

                double ticksResult = AimMotionProfiles.Profile.ticksBody(var38);

                int var64 =
                        var19 != 45.0
                                ? (!Double.isNaN(var19) && !Double.isNaN(45.0)
                                        ? Double.compare(var19, 45.0)
                                        : -1)
                                : 0;
                double var65;
                if (var64 > 0) {
                    var65 = 0.12;
                } else {
                    var65 = 0.055;
                }

                double var67 = ticksResult * var65;
                double var69 = var57 + var67;
                double var71 =
                        AimMotionProfiles.Profile.$vm$access$70((AimMotionProfiles.Profile) var38);

                double var79 = Math.abs(var21 - var71) * 0.035;
                double var81 = var69 + var79;
                double var83 =
                        AimMotionProfiles.Profile.$vm$access$71((AimMotionProfiles.Profile) var38);

                double var91 = Math.abs(var23 - var83) * 0.3;
                double var93 = var81 + var91;
                double var95 =
                        AimMotionProfiles.Profile.$vm$access$72((AimMotionProfiles.Profile) var38);

                double var103 = Math.abs(var25 - var95) * 0.3;
                double var105 = var93 + var103;
                double var108;
                if (var34 == var27) {
                    var108 = 0.0;
                } else {
                    var108 = Math.exp((-var105) * 4.0);
                }

                var31[var34] = var108;
                double var116 = var31[var34];
                var32 += var116;
                var34++;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static double interpolateBody(Object samples, double tick) {
        try {
            double var22 = Math.min((double) (Array.getLength(samples) - 1), tick);
            double var24 = Math.max(0.0, var22);
            int var26 = (int) var24;

            int var29 = Array.getLength(samples) - 1;
            double var30;
            if (var26 == var29) {
                var30 = ((double[]) samples)[var26];
            } else {
                double var32 = ((double[]) samples)[var26];

                int var35 = var26 + 1;
                double var36 = ((double[]) samples)[var35];
                double var38 = ((double[]) samples)[var26];
                double var40 = var36 - var38;
                double var42 = var26;
                double var44 = var24 - var42;
                double var46 = var40 * var44;
                var30 = var32 + var46;
            }

            return var30;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static double differencePeakBody(Object samples, int order) {
        try {
            int var11 = order;

            int var17 = (Array.getLength(samples) + order) + 1;
            double[] var18 = Arrays.copyOf((double[]) samples, var17);

            for (int var19 = 0; var19 < var11; var19++) {
                double var20 = 0.0;
                int var22 = 0;

                while (true) {
                    int length = Array.getLength(var18);
                    if (var22 >= length) {
                        break;
                    }

                    double var24 = var18[var22];

                    double var30 = var18[var22] - var20;
                    var18[var22] = var30;
                    var20 = var24;
                    var22++;
                }
            }

            DoubleStream var32 = Arrays.stream(var18);
            DoubleUnaryOperator var33 = absoluteValueOperator();

            return var32.map(var33).max().orElse(0.0);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object cumulativeBody(Object samples, boolean absolute) {
        try {
            Object var12 = samples;
            boolean var11 = absolute;

            int var15 = Array.getLength(samples) + 1;
            double[] var16 = new double[var15];
            int var17 = 0;

            while (true) {
                int length = Array.getLength(var12);
                if (var17 >= length) {
                    return var16;
                }

                int var20 = var17 + 1;
                double var22 = var16[var17];
                double var26;
                if (var11) {
                    var26 = Math.abs(((double[]) var12)[var17]);
                } else {
                    var26 = ((double[]) var12)[var17];
                }

                double var28 = var22 + var26;
                var16[var20] = var28;
                var17++;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static DoubleUnaryOperator $vm$lambdaFactory$1722() {
        return AimMotionProfiles.RecoveredLambda1722.INSTANCE;
    }

    public static Supplier<double[]> $vm$lambdaFactory$1723() {
        return AimMotionProfiles.RecoveredLambda1723.INSTANCE;
    }

    public static double[] $vm$access$1896() {
        return lambda$static$0();
    }

    public static final class Profile {
        private final int ticks;
        private final double distance;
        private final double speed;
        private final double targetSpeed;
        private final double[] yawCumulative;
        private final double[] pitchCumulative;
        private final double[] signedPitchCumulative;
        private final double angle;
        private final double pitchMagnitude;
        private final double netPitch;
        private final double peakYaw;
        private final double peakPitch;
        private final double accelerationYaw;
        private final double accelerationPitch;
        private final double jerkYaw;
        private final double jerkPitch;

        public Profile(double var1, double var3, double var5, double[] var7, double[] var8) {
            try {
                this.ticks = Array.getLength(var7);
                this.distance = var1;
                this.speed = var3;
                this.targetSpeed = var5;

                this.yawCumulative = AimMotionProfiles.$vm$access$14(var7, true);

                this.pitchCumulative = AimMotionProfiles.$vm$access$14(var8, true);

                this.signedPitchCumulative = AimMotionProfiles.$vm$access$14(var8, false);
                double[] yawCumulative = this.yawCumulative;
                int length = Array.getLength(var7);

                this.angle = yawCumulative[length];
                double[] pitchCumulative = this.pitchCumulative;
                int length2 = Array.getLength(var8);

                this.pitchMagnitude = pitchCumulative[length2];
                double[] signedPitchCumulative = this.signedPitchCumulative;
                int length3 = Array.getLength(var8);

                this.netPitch = signedPitchCumulative[length3];

                this.peakYaw = AimMotionProfiles.$vm$access$15(var7, (byte) 0);

                this.peakPitch = AimMotionProfiles.$vm$access$15(var8, (byte) 0);

                this.accelerationYaw = AimMotionProfiles.$vm$access$15(var7, (byte) 1);

                this.accelerationPitch = AimMotionProfiles.$vm$access$15(var8, (byte) 1);

                this.jerkYaw = AimMotionProfiles.$vm$access$15(var7, (byte) 2);

                this.jerkPitch = AimMotionProfiles.$vm$access$15(var8, (byte) 2);
            } catch (Throwable recoveredFailure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
            }
        }

        int ticks() {
            return ticksBody(this);
        }

        double angle() {
            return angleBody(this);
        }

        double pitchMagnitude() {
            return pitchMagnitudeBody(this);
        }

        double peakYaw() {
            return peakYawBody(this);
        }

        double peakPitch() {
            return peakPitchBody(this);
        }

        double accelerationYaw() {
            return accelerationYawBody(this);
        }

        double accelerationPitch() {
            return accelerationPitchBody(this);
        }

        double jerkYaw() {
            return jerkYawBody(this);
        }

        double jerkPitch() {
            return jerkPitchBody(this);
        }

        double yawProgress(double tick) {
            return yawProgressBody(this, tick);
        }

        double pitchProgress(double tick) {
            return pitchProgressBody(this, tick);
        }

        double pitchArc(double tick) {
            return pitchArcBody(this, tick);
        }

        public static double accelerationPitchBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).accelerationPitch;
        }

        public static double accelerationYawBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).accelerationYaw;
        }

        public static double angleBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).angle;
        }

        public static double jerkPitchBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).jerkPitch;
        }

        public static double jerkYawBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).jerkYaw;
        }

        public static double peakPitchBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).peakPitch;
        }

        public static double peakYawBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).peakYaw;
        }

        public static double pitchArcBody(Object instance, double tick) {
            double var16 =
                    AimMotionProfiles.$vm$access$48(
                            ((AimMotionProfiles.Profile) instance).signedPitchCumulative, tick);
            double netPitch = ((AimMotionProfiles.Profile) instance).netPitch;
            double yawProgressResult = yawProgressBody(instance, tick);
            double var22 = netPitch * yawProgressResult;
            double var24 = var16 - var22;
            double angle = ((AimMotionProfiles.Profile) instance).angle;
            return var24 / angle;
        }

        public static double pitchMagnitudeBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).pitchMagnitude;
        }

        public static double pitchProgressBody(Object instance, double tick) {
            double pitchMagnitude = ((AimMotionProfiles.Profile) instance).pitchMagnitude;

            int var19 =
                    pitchMagnitude != 0.01
                            ? (!Double.isNaN(pitchMagnitude) && !Double.isNaN(0.01)
                                    ? Double.compare(pitchMagnitude, 0.01)
                                    : 1)
                            : 0;
            double var20;
            if (var19 < 0) {
                var20 = yawProgressBody(instance, tick);
            } else {
                double var23 =
                        AimMotionProfiles.$vm$access$48(
                                ((AimMotionProfiles.Profile) instance).pitchCumulative, tick);
                double pitchMagnitude2 = ((AimMotionProfiles.Profile) instance).pitchMagnitude;
                var20 = var23 / pitchMagnitude2;
            }

            return var20;
        }

        public static int ticksBody(Object instance) {
            return ((AimMotionProfiles.Profile) instance).ticks;
        }

        public static double yawProgressBody(Object instance, double tick) {
            double var16 =
                    AimMotionProfiles.$vm$access$48(
                            ((AimMotionProfiles.Profile) instance).yawCumulative, tick);
            double angle = ((AimMotionProfiles.Profile) instance).angle;
            return var16 / angle;
        }

        public static double $vm$access$70(AimMotionProfiles.Profile var0) {
            return var0.distance;
        }

        public static double $vm$access$71(AimMotionProfiles.Profile var0) {
            return var0.speed;
        }

        public static double $vm$access$72(AimMotionProfiles.Profile var0) {
            return var0.targetSpeed;
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1722 implements DoubleUnaryOperator {
        public static final AimMotionProfiles.RecoveredLambda1722 INSTANCE =
                new AimMotionProfiles.RecoveredLambda1722();

        @Override
        public double applyAsDouble(double var1) {
            return Math.abs(var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1723 implements Supplier {
        public static final AimMotionProfiles.RecoveredLambda1723 INSTANCE =
                new AimMotionProfiles.RecoveredLambda1723();

        @Override
        public Object get() {
            return AimMotionProfiles.$vm$access$1896();
        }
    }
}
