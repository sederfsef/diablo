package diadlo.module.impl.combat.nightix.rotation;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class AimMath {
    public static final int 字房 = 8;
    public static final int 字所 = 29;
    public static final int 字扁 = 20;
    static final float 字扂 = 0.5F;

    private AimMath() {}

    public static float wrapDegrees(float degrees) {
        return wrapDegreesBody(degrees);
    }

    public static float asinh(float value) {
        return asinhBody(value);
    }

    public static float asinhScaled(float value) {
        return asinhScaledBody(value);
    }

    public static float sinhScaled(float value) {
        return sinhScaledBody(value);
    }

    public static boolean 方夀(float var0, float var1) {
        return $vm$4ad32150020b3be4(var0, var1);
    }

    public static boolean 方壿(
            float var0, float var1, float var2, float var3, float var4, float var5) {
        return $vm$f7f07a4fe83ce7e9(var0, var1, var2, var3, var4, var5);
    }

    public static float[] 方夁(
            double var0,
            double var2,
            double var4,
            double var6,
            double var8,
            double var10,
            double var12,
            double var14,
            double var16) {
        return (float[])
                $vm$ed8e6ee71777aa19(var0, var2, var4, var6, var8, var10, var12, var14, var16);
    }

    public static float asinhBody(float value) {
        double var13 = Math.abs((double) value);

        double var25 = Math.sqrt((var13 * var13) + 1.0);

        double var29 = Math.log(var13 + var25);
        double var31 = value;

        return (float) Math.copySign(var29, var31);
    }

    public static float sinhScaledBody(float value) {
        return ((float) Math.sinh((double) value)) * 0.5F;
    }

    public static float asinhScaledBody(float value) {
        return asinhBody(value / 0.5F);
    }

    public static boolean $vm$f7f07a4fe83ce7e9(
            float var0, float var1, float var2, float var3, float var4, float var5) {
        float var22;
        float var23;
        float var25;
        float var27;
        float var29;
        float var31;
        boolean var36;
        label447:
        {
            var22 = wrapDegreesBody(var0 - var2);
            var23 = var1 - var3;

            var25 = Math.abs(var0) / var4;

            var27 = Math.abs(var1) / var5;

            var29 = Math.abs(var22) / var4;

            var31 = Math.abs(var23) / var5;

            int var33 =
                    var25 != 1.0F
                            ? (!Float.isNaN(var25) && !Float.isNaN(1.0F)
                                    ? Float.compare(var25, 1.0F)
                                    : 1)
                            : 0;
            if (var33 <= 0) {
                int var35 =
                        var27 != 1.0F
                                ? (!Float.isNaN(var27) && !Float.isNaN(1.0F)
                                        ? Float.compare(var27, 1.0F)
                                        : 1)
                                : 0;
                if (var35 <= 0) {
                    var36 = true;
                    break label447;
                }
            }

            var36 = false;
        }

        boolean var41;
        label429:
        {
            int var38 =
                    var29 != 1.0F
                            ? (!Float.isNaN(var29) && !Float.isNaN(1.0F)
                                    ? Float.compare(var29, 1.0F)
                                    : 1)
                            : 0;
            if (var38 <= 0) {
                int var40 =
                        var31 != 1.0F
                                ? (!Float.isNaN(var31) && !Float.isNaN(1.0F)
                                        ? Float.compare(var31, 1.0F)
                                        : 1)
                                : 0;
                if (var40 <= 0) {
                    var41 = true;
                    break label429;
                }
            }

            var41 = false;
        }

        if ($vm$4ad32150020b3be4(var2, var3) && !var36 && !var41) {
            int var44 =
                    var25 != 1.05F
                            ? (!Float.isNaN(var25) && !Float.isNaN(1.05F)
                                    ? Float.compare(var25, 1.05F)
                                    : -1)
                            : 0;
            if (var44 > 0) {
                return false;
            }

            int var46 =
                    var27 != 1.05F
                            ? (!Float.isNaN(var27) && !Float.isNaN(1.05F)
                                    ? Float.compare(var27, 1.05F)
                                    : -1)
                            : 0;
            if (var46 > 0) {
                return false;
            }
        }

        float var48 = Math.abs(var22);

        float var52 = Math.max(var4 * 1.15F, 4.0F);
        int var53 =
                var48 != var52
                        ? (!Float.isNaN(var48) && !Float.isNaN(var52)
                                ? Float.compare(var48, var52)
                                : -1)
                        : 0;
        if (var53 > 0) {
            float var54 = var2 * var0;

            int var56 =
                    var54 != 0.0F
                            ? (!Float.isNaN(var54) && !Float.isNaN(0.0F)
                                    ? Float.compare(var54, 0.0F)
                                    : 1)
                            : 0;
            if (var56 < 0) {
                float var57 = Math.abs(var2);

                int var59 =
                        var57 != 1.5F
                                ? (!Float.isNaN(var57) && !Float.isNaN(1.5F)
                                        ? Float.compare(var57, 1.5F)
                                        : -1)
                                : 0;
                if (var59 > 0) {
                    return false;
                }
            }
        }

        float var61 = Math.abs(var23);

        float var65 = Math.max(var5 * 1.15F, 4.0F);
        int var66 =
                var61 != var65
                        ? (!Float.isNaN(var61) && !Float.isNaN(var65)
                                ? Float.compare(var61, var65)
                                : -1)
                        : 0;
        if (var66 > 0) {
            float var67 = var3 * var1;

            int var69 =
                    var67 != 0.0F
                            ? (!Float.isNaN(var67) && !Float.isNaN(0.0F)
                                    ? Float.compare(var67, 0.0F)
                                    : 1)
                            : 0;
            if (var69 < 0) {
                float var70 = Math.abs(var3);

                int var72 =
                        var70 != 1.5F
                                ? (!Float.isNaN(var70) && !Float.isNaN(1.5F)
                                        ? Float.compare(var70, 1.5F)
                                        : -1)
                                : 0;
                if (var72 > 0) {
                    return false;
                }
            }
        }

        if (var36 && !var41) {
            float var74 = Math.abs(var22);

            float var78 = Math.max(var4 * 1.3F, 5.0F);
            int var79 =
                    var74 != var78
                            ? (!Float.isNaN(var74) && !Float.isNaN(var78)
                                    ? Float.compare(var74, var78)
                                    : -1)
                            : 0;
            if (var79 > 0) {
                float var80 = Math.abs(var22);

                float var83 = Math.abs(var0) + 2.5F;
                int var84 =
                        var80 != var83
                                ? (!Float.isNaN(var80) && !Float.isNaN(var83)
                                        ? Float.compare(var80, var83)
                                        : -1)
                                : 0;
                if (var84 > 0) {
                    return false;
                }
            }

            float var86 = Math.abs(var23);

            float var90 = Math.max(var5 * 1.3F, 5.0F);
            int var91 =
                    var86 != var90
                            ? (!Float.isNaN(var86) && !Float.isNaN(var90)
                                    ? Float.compare(var86, var90)
                                    : -1)
                            : 0;
            if (var91 > 0) {
                float var92 = Math.abs(var23);

                float var95 = Math.abs(var1) + 2.5F;
                int var96 =
                        var92 != var95
                                ? (!Float.isNaN(var92) && !Float.isNaN(var95)
                                        ? Float.compare(var92, var95)
                                        : -1)
                                : 0;
                if (var96 > 0) {
                    return false;
                }
            }
        }

        float var98 = var0 * var22;

        int var100 =
                var98 != 0.0F
                        ? (!Float.isNaN(var98) && !Float.isNaN(0.0F)
                                ? Float.compare(var98, 0.0F)
                                : 1)
                        : 0;
        if (var100 < 0) {
            float var101 = Math.abs(var22);

            float var105 = Math.max(var4 * 1.35F, 8.0F);
            int var106 =
                    var101 != var105
                            ? (!Float.isNaN(var101) && !Float.isNaN(var105)
                                    ? Float.compare(var101, var105)
                                    : -1)
                            : 0;
            if (var106 > 0) {
                return false;
            }
        }

        float var108 = var1 * var23;

        int var110 =
                var108 != 0.0F
                        ? (!Float.isNaN(var108) && !Float.isNaN(0.0F)
                                ? Float.compare(var108, 0.0F)
                                : 1)
                        : 0;
        if (var110 < 0) {
            float var111 = Math.abs(var23);

            float var115 = Math.max(var5 * 1.35F, 8.0F);
            int var116 =
                    var111 != var115
                            ? (!Float.isNaN(var111) && !Float.isNaN(var115)
                                    ? Float.compare(var111, var115)
                                    : -1)
                            : 0;
            if (var116 > 0) {
                return false;
            }
        }

        float var124;
        float var131;
        double var118 = var0;
        double var120 = var1;

        var124 = (float) Math.hypot(var118, var120);
        double var125 = var22;
        double var127 = var23;

        var131 = (float) Math.hypot(var125, var127);

        int var133 =
                var124 != 18.0F
                        ? (!Float.isNaN(var124) && !Float.isNaN(18.0F)
                                ? Float.compare(var124, 18.0F)
                                : -1)
                        : 0;
        label273:
        if (var133 > 0) {
            int var135 =
                    var25 != 1.4F
                            ? (!Float.isNaN(var25) && !Float.isNaN(1.4F)
                                    ? Float.compare(var25, 1.4F)
                                    : -1)
                            : 0;
            if (var135 <= 0) {
                int var137 =
                        var27 != 1.4F
                                ? (!Float.isNaN(var27) && !Float.isNaN(1.4F)
                                        ? Float.compare(var27, 1.4F)
                                        : -1)
                                : 0;
                if (var137 <= 0) {
                    break label273;
                }
            }

            float var138 = var124 - var131;

            int var140 =
                    var138 != 2.0F
                            ? (!Float.isNaN(var138) && !Float.isNaN(2.0F)
                                    ? Float.compare(var138, 2.0F)
                                    : 1)
                            : 0;
            if (var140 < 0) {
                return false;
            }
        }

        float var142 = Math.abs(var22);

        int var144 =
                var142 != 55.0F
                        ? (!Float.isNaN(var142) && !Float.isNaN(55.0F)
                                ? Float.compare(var142, 55.0F)
                                : -1)
                        : 0;
        if (var144 <= 0) {
            float var145 = Math.abs(var23);

            int var147 =
                    var145 != 45.0F
                            ? (!Float.isNaN(var145) && !Float.isNaN(45.0F)
                                    ? Float.compare(var145, 45.0F)
                                    : -1)
                            : 0;
            if (var147 <= 0) {
                return true;
            }
        }

        float var148 = var124 - var131;

        int var150 =
                var148 != 5.0F
                        ? (!Float.isNaN(var148) && !Float.isNaN(5.0F)
                                ? Float.compare(var148, 5.0F)
                                : 1)
                        : 0;
        return ((var150 < 0 ? 0 : 1) & 1) != 0;
    }

    public static boolean $vm$4ad32150020b3be4(float var0, float var1) {
        float var13 = Math.abs(var0);

        int var15 =
                var13 != 1.0E-4F
                        ? (!Float.isNaN(var13) && !Float.isNaN(1.0E-4F)
                                ? Float.compare(var13, 1.0E-4F)
                                : 1)
                        : 0;
        if (!(var15 < 0)) return false;
        float var16 = Math.abs(var1);
        int var18 =
                var16 != 1.0E-4F
                        ? (!Float.isNaN(var16) && !Float.isNaN(1.0E-4F)
                                ? Float.compare(var16, 1.0E-4F)
                                : 1)
                        : 0;
        return var18 < 0;
    }

    public static Object $vm$ed8e6ee71777aa19(
            double var0,
            double var2,
            double var4,
            double var6,
            double var8,
            double var10,
            double var12,
            double var14,
            double var16) {
        double var51 = ((var6 + var12) / 2.0) - var0;

        double var59 = ((var8 + var14) / 2.0) - var2;

        double var67 = ((var10 + var16) / 2.0) - var4;

        double var73 = Math.max(Math.hypot(var51, var67), 0.05);

        float var81 = ((float) Math.toDegrees(Math.atan2(var67, var51))) - 90.0F;

        float var88 = (float) (-Math.toDegrees(Math.atan2(var59, var73)));

        double var99 = Math.toDegrees(Math.atan2((var12 - var6) / 2.0, var73));

        float var103 = (float) Math.max(0.5, var99);

        double var114 = Math.toDegrees(Math.atan2((var14 - var8) / 2.0, var73));

        float var118 = (float) Math.max(0.5, var114);

        double var123 = Math.max(var6 - var0, 0.0);
        double var125 = var0 - var12;
        double var127 = Math.max(var123, var125);

        double var133 = Math.max(var8 - var2, 0.0);
        double var135 = var2 - var14;
        double var137 = Math.max(var133, var135);

        double var143 = Math.max(var10 - var4, 0.0);
        double var145 = var4 - var16;
        double var147 = Math.max(var143, var145);

        float[] var150 = new float[5];

        var150[0] = var81;

        var150[1] = var88;

        var150[2] = var103;

        var150[3] = var118;

        double var158 = var127 * var127;
        double var162 = var137 * var137;
        double var164 = var158 + var162;
        double var168 = var147 * var147;

        float var174 = (float) Math.sqrt(var164 + var168);
        var150[4] = var174;
        return var150;
    }

    public static float wrapDegreesBody(float degrees) {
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

    public static float $vm$61a42f8bdb8559cc(
            float var0,
            float var1,
            float var2,
            float var3,
            float var4,
            float var5,
            float var6,
            boolean var7) {
        boolean var24;
        float var26;
        float var27;
        boolean var32;
        label373:
        {
            var24 = var7;

            var26 = wrapDegrees(var3 - var1);
            var27 = var4 - var2;
            float var28 = Math.abs(var3);
            int var29 =
                    var28 != var5
                            ? (!Float.isNaN(var28) && !Float.isNaN(var5)
                                    ? Float.compare(var28, var5)
                                    : 1)
                            : 0;
            if (var29 <= 0) {
                float var30 = Math.abs(var4);
                int var31 =
                        var30 != var6
                                ? (!Float.isNaN(var30) && !Float.isNaN(var6)
                                        ? Float.compare(var30, var6)
                                        : 1)
                                : 0;
                if (var31 <= 0) {
                    var32 = true;
                    break label373;
                }
            }

            var32 = false;
        }

        boolean var37;
        label355:
        {
            float var33 = Math.abs(var26);
            int var34 =
                    var33 != var5
                            ? (!Float.isNaN(var33) && !Float.isNaN(var5)
                                    ? Float.compare(var33, var5)
                                    : 1)
                            : 0;
            if (var34 <= 0) {
                float var35 = Math.abs(var27);
                int var36 =
                        var35 != var6
                                ? (!Float.isNaN(var35) && !Float.isNaN(var6)
                                        ? Float.compare(var35, var6)
                                        : 1)
                                : 0;
                if (var36 <= 0) {
                    var37 = true;
                    break label355;
                }
            }

            var37 = false;
        }

        float var38 = Math.abs(var3);

        float var40 = var5 * 0.85F;
        int var41 =
                var38 != var40
                        ? (!Float.isNaN(var38) && !Float.isNaN(var40)
                                ? Float.compare(var38, var40)
                                : -1)
                        : 0;
        if (var41 > 0) {
            float var42 = var1 * var3;

            int var44 =
                    var42 != 0.0F
                            ? (!Float.isNaN(var42) && !Float.isNaN(0.0F)
                                    ? Float.compare(var42, 0.0F)
                                    : 1)
                            : 0;
            if (var44 < 0) {
                float var45 = Math.abs(var1);

                int var47 =
                        var45 != 0.75F
                                ? (!Float.isNaN(var45) && !Float.isNaN(0.75F)
                                        ? Float.compare(var45, 0.75F)
                                        : -1)
                                : 0;
                if (var47 > 0) {
                    return Float.POSITIVE_INFINITY;
                }
            }
        }

        float var49 = Math.abs(var4);

        float var51 = var6 * 0.85F;
        int var52 =
                var49 != var51
                        ? (!Float.isNaN(var49) && !Float.isNaN(var51)
                                ? Float.compare(var49, var51)
                                : -1)
                        : 0;
        if (var52 > 0) {
            float var53 = var2 * var4;

            int var55 =
                    var53 != 0.0F
                            ? (!Float.isNaN(var53) && !Float.isNaN(0.0F)
                                    ? Float.compare(var53, 0.0F)
                                    : 1)
                            : 0;
            if (var55 < 0) {
                float var56 = Math.abs(var2);

                int var58 =
                        var56 != 0.75F
                                ? (!Float.isNaN(var56) && !Float.isNaN(0.75F)
                                        ? Float.compare(var56, 0.75F)
                                        : -1)
                                : 0;
                if (var58 > 0) {
                    return Float.POSITIVE_INFINITY;
                }
            }
        }

        float var60;
        if (var24) {
            var60 = 0.9F;
        } else {
            var60 = 1.15F;
        }

        float var61 = var5 * var60;
        float var62;
        if (var24) {
            var62 = 0.0F;
        } else {
            var62 = 3.5F;
        }

        float var63 = Math.max(var61, var62);
        float var64;
        if (var24) {
            var64 = 0.9F;
        } else {
            var64 = 1.15F;
        }

        float var65 = var6 * var64;
        float var66;
        if (var24) {
            var66 = 0.0F;
        } else {
            var66 = 3.5F;
        }

        float var67 = Math.max(var65, var66);
        float var68 = var3 * var26;

        int var70 =
                var68 != 0.0F
                        ? (!Float.isNaN(var68) && !Float.isNaN(0.0F)
                                ? Float.compare(var68, 0.0F)
                                : 1)
                        : 0;
        if (var70 < 0) {
            float var71 = Math.abs(var26);
            int var72 =
                    var71 != var63
                            ? (!Float.isNaN(var71) && !Float.isNaN(var63)
                                    ? Float.compare(var71, var63)
                                    : -1)
                            : 0;
            if (var72 > 0) {
                return Float.POSITIVE_INFINITY;
            }
        }

        float var74 = var4 * var27;

        int var76 =
                var74 != 0.0F
                        ? (!Float.isNaN(var74) && !Float.isNaN(0.0F)
                                ? Float.compare(var74, 0.0F)
                                : 1)
                        : 0;
        if (var76 < 0) {
            float var77 = Math.abs(var27);
            int var78 =
                    var77 != var67
                            ? (!Float.isNaN(var77) && !Float.isNaN(var67)
                                    ? Float.compare(var77, var67)
                                    : -1)
                            : 0;
            if (var78 > 0) {
                return Float.POSITIVE_INFINITY;
            }
        }

        if (var32 && !var37) {
            if (var24) {
                return Float.POSITIVE_INFINITY;
            }

            float var80 = Math.abs(var26);

            float var82 = var5 * 1.25F;
            int var83 =
                    var80 != var82
                            ? (!Float.isNaN(var80) && !Float.isNaN(var82)
                                    ? Float.compare(var80, var82)
                                    : -1)
                            : 0;
            if (var83 > 0) {
                return Float.POSITIVE_INFINITY;
            }

            float var84 = Math.abs(var27);

            float var86 = var6 * 1.25F;
            int var87 =
                    var84 != var86
                            ? (!Float.isNaN(var84) && !Float.isNaN(var86)
                                    ? Float.compare(var84, var86)
                                    : -1)
                            : 0;
            if (var87 > 0) {
                return Float.POSITIVE_INFINITY;
            }
        }

        if (!var32 && !var37) {
            double var89 = var3;
            double var91 = var4;

            float var95 = (float) Math.hypot(var89, var91);
            double var96 = var26;
            double var98 = var27;

            float var102 = (float) Math.hypot(var96, var98);

            float var106 = var95 * 0.08F;
            float var107 = Math.min(1.0F, var106);
            float var108 = var95 - var107;
            int var109 =
                    var102 != var108
                            ? (!Float.isNaN(var102) && !Float.isNaN(var108)
                                    ? Float.compare(var102, var108)
                                    : -1)
                            : 0;
            if (var109 >= 0) {
                return Float.POSITIVE_INFINITY;
            }

            float var111 = Math.abs(var3);

            float var113 = var5 * 1.2F;
            int var114 =
                    var111 != var113
                            ? (!Float.isNaN(var111) && !Float.isNaN(var113)
                                    ? Float.compare(var111, var113)
                                    : -1)
                            : 0;
            if (var114 > 0) {
                float var115 = Math.abs(var26);

                float var118 = Math.abs(var3) - 0.4F;
                int var119 =
                        var115 != var118
                                ? (!Float.isNaN(var115) && !Float.isNaN(var118)
                                        ? Float.compare(var115, var118)
                                        : -1)
                                : 0;
                if (var119 >= 0) {
                    return Float.POSITIVE_INFINITY;
                }
            }

            float var121 = Math.abs(var4);

            float var123 = var6 * 1.2F;
            int var124 =
                    var121 != var123
                            ? (!Float.isNaN(var121) && !Float.isNaN(var123)
                                    ? Float.compare(var121, var123)
                                    : -1)
                            : 0;
            if (var124 > 0) {
                float var125 = Math.abs(var27);

                float var128 = Math.abs(var4) - 0.4F;
                int var129 =
                        var125 != var128
                                ? (!Float.isNaN(var125) && !Float.isNaN(var128)
                                        ? Float.compare(var125, var128)
                                        : -1)
                                : 0;
                if (var129 >= 0) {
                    return Float.POSITIVE_INFINITY;
                }
            }
        }

        float var132 = Math.abs(var26);

        float var134 = var5 * 0.7F;
        float var135 = var132 - var134;

        float var137 = Math.max(0.0F, var135) / var5;

        float var139 = Math.abs(var27);

        float var141 = var6 * 0.7F;
        float var142 = var139 - var141;

        float var144 = Math.max(0.0F, var142) / var6;
        double var145 = var137;
        double var147 = var144;

        float var151 = (float) Math.hypot(var145, var147);
        float var152;
        if (var24) {
            var152 = 3.5F;
        } else {
            var152 = 1.2F;
        }

        float var157 = (0.35F * var151) * var151;
        float var158 = var151 + var157;
        float var159 = var152 * var158;
        return var0 + var159;
    }

    public static boolean $vm$67066e45c330829d(Object var0, float var1, float var2) {
        float var18 = Math.abs(wrapDegrees(NeuroRotationSample.targetYawBody(var0) - var1));
        float sizeYawResult = NeuroRotationSample.sizeYawBody(var0);
        int var20 =
                var18 != sizeYawResult
                        ? (!Float.isNaN(var18) && !Float.isNaN(sizeYawResult)
                                ? Float.compare(var18, sizeYawResult)
                                : 1)
                        : 0;
        if (!(var20 <= 0)) return false;
        float var23 = Math.abs(NeuroRotationSample.targetPitchBody(var0) - var2);
        float sizePitchResult = NeuroRotationSample.sizePitchBody(var0);
        int var25 =
                var23 != sizePitchResult
                        ? (!Float.isNaN(var23) && !Float.isNaN(sizePitchResult)
                                ? Float.compare(var23, sizePitchResult)
                                : 1)
                        : 0;
        return var25 <= 0;
    }

    public static Object $vm$83a2b38900e7d00d(
            Object var0,
            Object var1,
            float var2,
            double var3,
            float var5,
            float var6,
            float var7,
            float var8,
            float var9) {
        double var29 = var2;
        Box var31 = ((Box) var1).expand(var29);

        if ($vm$7e21bbf4b2fc73a6(var0, var31, var7, var8, var3)) {
            return null;
        } else {
            Vec3d var34 = AuraRotationController.方堟((Vec3d) var0, (Box) var1, var7, var8);
            double x = var34.x;
            double x2 = ((Vec3d) var0).x;
            double var39 = x - x2;
            double y = var34.y;
            double y2 = ((Vec3d) var0).y;
            double var45 = y - y2;
            double z = var34.z;
            double z2 = ((Vec3d) var0).z;
            double var51 = z - z2;

            double var57 = Math.max(Math.hypot(var39, var51), 1.0E-4);

            float var65 = ((float) Math.toDegrees(Math.atan2(var51, var39))) - 90.0F;

            float var72 = (float) (-Math.toDegrees(Math.atan2(var45, var57)));

            float var74 = wrapDegrees(var65 - var5);
            float var75 = -58.0F;

            float var77 = MathHelper.clamp(var74, var75, 58.0F);
            float var78 = var72 - var6;
            float var79 = -42.0F;

            float var81 = MathHelper.clamp(var78, var79, 42.0F);

            int var83 =
                    var9 != 0.0F
                            ? (!Float.isNaN(var9) && !Float.isNaN(0.0F)
                                    ? Float.compare(var9, 0.0F)
                                    : -1)
                            : 0;
            if (var83 > 0) {
                var77 = ((float) Math.round(var77 / var9)) * var9;

                var81 = ((float) Math.round(var81 / var9)) * var9;
            }

            float var90 = var5 + var77;
            float var91 = var6 + var81;
            float var92 = -90.0F;

            float var94 = MathHelper.clamp(var91, var92, 90.0F);

            if (!$vm$7e21bbf4b2fc73a6(var0, var31, var90, var94, var3)) {
                double var98 = wrapDegrees(var65 - var90);

                double var101 = var72 - var94;
                double var103 = Math.hypot(var98, var101);

                double var107 = wrapDegrees(var65 - var7);

                double var110 = var72 - var8;
                double var112 = Math.hypot(var107, var110);
                int var114 =
                        var103 != var112
                                ? (!Double.isNaN(var103) && !Double.isNaN(var112)
                                        ? Double.compare(var103, var112)
                                        : 1)
                                : 0;
                if (var114 >= 0) {
                    return null;
                }
            }

            float[] var116 = new float[2];

            var116[0] = var90;

            var116[1] = var94;
            return var116;
        }
    }

    public static int $vm$d5dc788d11ba156c(Object var0, boolean var1) {
        boolean var11 = var1;
        int var13 = 0;
        Iterator var14 = ((List) var0).iterator();

        while (true) {
            if (!var14.hasNext()) {
                return var13;
            }

            Object var16 = var14.next();
            List var17 = (List) var16;
            int var18 = 0;

            while (true) {
                if (var18 >= 2) {
                    break;
                }

                Object var22;
                if (var18 == 0) {
                    Object var21 = var17.get((byte) 0);
                    var22 = (NeuroRotationSample) var21;
                } else {
                    Object var24 = var17.get((byte) 0);

                    var22 = NeuroRotationSample.mirroredBody((NeuroRotationSample) var24);
                }

                int var26 = 1;

                while (true) {
                    int var27 = var17.size();
                    if (var26 >= var27) {
                        var18++;
                        break;
                    }

                    Object var29;
                    if (var18 == 0) {
                        Object var28 = var17.get(var26);
                        var29 = (NeuroRotationSample) var28;
                    } else {
                        Object var30 = var17.get(var26);

                        var29 = NeuroRotationSample.mirroredBody((NeuroRotationSample) var30);
                    }

                    label38:
                    {
                        float yawResult = NeuroRotationSample.yawBody(var29);
                        float yawResult2 = NeuroRotationSample.yawBody(var22);

                        float var35 = wrapDegrees(yawResult - yawResult2);
                        float pitchResult = NeuroRotationSample.pitchBody(var29);
                        float pitchResult2 = NeuroRotationSample.pitchBody(var22);
                        float var38 = pitchResult - pitchResult2;
                        float targetYawResult = NeuroRotationSample.targetYawBody(var29);
                        float yawResult3 = NeuroRotationSample.yawBody(var22);

                        float var42 = wrapDegrees(targetYawResult - yawResult3);
                        float targetPitchResult = NeuroRotationSample.targetPitchBody(var29);
                        float pitchResult3 = NeuroRotationSample.pitchBody(var22);
                        float var45 = targetPitchResult - pitchResult3;
                        if (var11) {
                            float sizeYawResult = NeuroRotationSample.sizeYawBody(var29);
                            float sizePitchResult = NeuroRotationSample.sizePitchBody(var29);

                            if (!方壿(var42, var45, var35, var38, sizeYawResult, sizePitchResult)) {
                                break label38;
                            }
                        }

                        var13++;
                    }

                    var22 = var29;
                    var26++;
                }
            }
        }
    }

    public static boolean $vm$7e21bbf4b2fc73a6(
            Object var0, Object var1, float var2, float var3, double var4) {
        if (((Box) var1).contains((Vec3d) var0)) {
            return true;
        } else {
            Vec3d var24 = Vec3d.fromPolar(var3, var2).multiply(var4);
            Vec3d var26 = ((Vec3d) var0).add(var24);

            return ((Optional) ((Box) var1).raycast((Vec3d) var0, var26)).isPresent();
        }
    }

    public static final class History {
        private final float[] 字戸;
        private final float[] 字戹;
        private float 字戺;
        private float 字戻;
        private boolean 字戼;
        private int 字戽;
        private int 字戾;

        public History() {
            this.字戸 = (new float[8]);

            this.字戹 = (new float[8]);

            this.字戽 = 20;
        }

        public void reset() {
            resetBody(this);
        }

        public void seed(float var1, float var2) {
            seedBody(this, var1, var2);
        }

        public int 方夈() {
            return $vm$9cf08dfe600f5be6(this);
        }

        public float 方夅() {
            return $vm$b0256d28b0798c99(this);
        }

        public float 方处() {
            return $vm$bbf48dbc33742990(this);
        }

        public void 方备(float var1, float var2) {
            $vm$6705f1941db59e8a(this, var1, var2);
        }

        public void features(
                float var1,
                float var2,
                float var3,
                float var4,
                float var5,
                float var6,
                float var7,
                float var8,
                boolean var9,
                float[] var10) {
            featuresBody(this, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
        }

        public void 方夃(float var1, float var2, float var3, float var4) {
            $vm$3779a36cbcd6473d(this, var1, var2, var3, var4);
        }

        public void 方夆() {
            $vm$11908d717909e736(this);
        }

        public static void featuresBody(
                Object instance,
                float var1,
                float var2,
                float var3,
                float var4,
                float var5,
                float var6,
                float var7,
                float var8,
                boolean var9,
                Object var10) {
            Object var29 = instance;
            boolean var28 = var9;
            Object var30 = var10;

            if (!((AimMath.History) instance).字戼) {
                seedBody(instance, var3, var4);
            }

            float var33 = AimMath.wrapDegrees(var3 - var1);
            float var34 = var4 - var2;

            int var36 = 0 + 1;
            float var37 = AimMath.asinhScaled(var33);
            ((float[]) var10)[0] = var37;
            int var38 = var36 + 1;
            float var39 = AimMath.asinhScaled(var34);
            ((float[]) var10)[var36] = var39;
            int var40 = var38 + 1;

            float var42 = AimMath.asinh(var33 / var5);
            ((float[]) var10)[var38] = var42;
            int var43 = var40 + 1;

            float var45 = AimMath.asinh(var34 / var6);
            ((float[]) var10)[var40] = var45;
            int var46 = var43 + 1;
            float var47 = ((AimMath.History) instance).字戺;

            float var50 = AimMath.asinhScaled(AimMath.wrapDegrees(var3 - var47));
            ((float[]) var10)[var43] = var50;
            int var51 = var46 + 1;
            float var52 = ((AimMath.History) instance).字戻;

            float var54 = AimMath.asinhScaled(var4 - var52);
            ((float[]) var10)[var46] = var54;
            int var55 = 0;

            while (true) {
                if (var55 >= 8) {
                    int var64 = var51 + 1;

                    float var73 = (float) Math.log((double) (Math.max(var7, 0.05F) + 0.5F));
                    ((float[]) var30)[var51] = var73;
                    int var74 = var64 + 1;

                    float var79 = (float) Math.log((double) var5);
                    ((float[]) var30)[var64] = var79;
                    int var80 = var74 + 1;

                    float var85 = (float) Math.log((double) var6);
                    ((float[]) var30)[var74] = var85;
                    int var86 = var80 + 1;

                    float var90 = ((float) ((AimMath.History) var29).字戽) / 20.0F;
                    ((float[]) var30)[var80] = var90;
                    int var91 = var86 + 1;

                    float var94 = Math.min(1.0F, var8);
                    float var95 = Math.max(0.0F, var94);
                    ((float[]) var30)[var86] = var95;
                    int var96 = var91 + 1;
                    float var97;
                    if (var28) {
                        var97 = 1.0F;
                    } else {
                        var97 = 0.0F;
                    }

                    float var102;
                    label42:
                    {
                        ((float[]) var30)[var91] = var97;
                        float var98 = Math.abs(var33);
                        int var99 =
                                var98 != var5
                                        ? (!Float.isNaN(var98) && !Float.isNaN(var5)
                                                ? Float.compare(var98, var5)
                                                : 1)
                                        : 0;
                        if (var99 <= 0) {
                            float var100 = Math.abs(var34);
                            int var101 =
                                    var100 != var6
                                            ? (!Float.isNaN(var100) && !Float.isNaN(var6)
                                                    ? Float.compare(var100, var6)
                                                    : 1)
                                            : 0;
                            if (var101 <= 0) {
                                var102 = 1.0F;
                                break label42;
                            }
                        }

                        var102 = 0.0F;
                    }

                    ((float[]) var30)[var96] = var102;
                    return;
                }

                int var57 = var51 + 1;

                float var60 = AimMath.asinhScaled(((AimMath.History) var29).字戸[var55]);
                ((float[]) var30)[var51] = var60;
                var51 = var57 + 1;

                float var63 = AimMath.asinhScaled(((AimMath.History) var29).字戹[var55]);
                ((float[]) var30)[var57] = var63;
                var55++;
            }
        }

        public static void resetBody(Object instance) {
            Arrays.fill(((AimMath.History) instance).字戸, 0.0F);

            Arrays.fill(((AimMath.History) instance).字戹, 0.0F);

            ((AimMath.History) instance).字戼 = false;

            ((AimMath.History) instance).字戽 = 20;

            ((AimMath.History) instance).字戾 = 0;
        }

        public static void seedBody(Object instance, float var1, float var2) {
            ((AimMath.History) instance).字戺 = var1;
            ((AimMath.History) instance).字戻 = var2;

            ((AimMath.History) instance).字戼 = true;
        }

        public static void $vm$3779a36cbcd6473d(
                Object var0, float var1, float var2, float var3, float var4) {
            float[] var19 = ((AimMath.History) var0).字戸;

            float[] var21 = ((AimMath.History) var0).字戸;

            System.arraycopy(var19, (byte) 0, var21, (byte) 1, (byte) 7);
            float[] var24 = ((AimMath.History) var0).字戹;

            float[] var26 = ((AimMath.History) var0).字戹;

            System.arraycopy(var24, (byte) 0, var26, (byte) 1, (byte) 7);
            float[] var29 = ((AimMath.History) var0).字戸;

            var29[0] = var1;
            float[] var31 = ((AimMath.History) var0).字戹;

            var31[0] = var2;
            ((AimMath.History) var0).字戺 = var3;
            ((AimMath.History) var0).字戻 = var4;

            int var38 = Math.min(((AimMath.History) var0).字戽 + 1, (byte) 20);
            ((AimMath.History) var0).字戽 = var38;
            boolean var39 = AimMath.方夀(var1, var2);
            int var43;
            if (var39) {
                var43 = ((AimMath.History) var0).字戾 + 1;
            } else {
                var43 = 0;
            }

            ((AimMath.History) var0).字戾 = var43;
        }

        public static float $vm$bbf48dbc33742990(Object var0) {
            return ((AimMath.History) var0).字戹[0];
        }

        public static float $vm$b0256d28b0798c99(Object var0) {
            return ((AimMath.History) var0).字戸[0];
        }

        public static void $vm$11908d717909e736(Object var0) {
            ((AimMath.History) var0).字戽 = 0;
        }

        public static void $vm$6705f1941db59e8a(Object var0, float var1, float var2) {
            float[] var15 = ((AimMath.History) var0).字戸;

            var15[0] = var1;
            float[] var17 = ((AimMath.History) var0).字戹;

            var17[0] = var2;

            if (!AimMath.方夀(var1, var2)) {
                ((AimMath.History) var0).字戾 = 0;
            }
        }

        public static int $vm$9cf08dfe600f5be6(Object var0) {
            return ((AimMath.History) var0).字戾;
        }
    }
}
