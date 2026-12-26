package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

import java.util.concurrent.ThreadLocalRandom;

public final class MouseRotationQuantizer {
    private static double mouseDeltaX;
    private static double mouseDeltaY;
    private static double candidateScale;
    private static int consistentSamples;
    private static double calibratedScale;
    private static double sampledSensitivity;
    private static boolean sampledScoping;
    private static int inconsistentSamples;

    private MouseRotationQuantizer() {}

    public static void recordMouseDeltas(double deltaX, double deltaY) {
        recordMouseDeltasBody(deltaX, deltaY);
    }

    public static void clearMouseDeltas() {
        clearMouseDeltasBody();
    }

    public static void recordRotationDeltas(double deltaYaw, double deltaPitch) {
        recordRotationDeltasBody(deltaYaw, deltaPitch);
    }

    public static float gcd() {
        return gcdBody();
    }

    public static double sensitivityScale() {
        return sensitivityScaleBody();
    }

    public static float quantizeDelta(float delta) {
        return quantizeDeltaBody(delta);
    }

    public static float[] 方庮(
            float var0, float var1, float var2, float var3, float[] var4, float var5) {
        return (float[]) $vm$b25d600e9dd515e4(var0, var1, var2, var3, var4, var5);
    }

    static {
        double mouseDeltaX2 = Double.longBitsToDouble(9221120237041090560L);
        mouseDeltaX = mouseDeltaX2;
        double mouseDeltaY2 = Double.longBitsToDouble(9221120237041090560L);
        mouseDeltaY = mouseDeltaY2;
        double sampledSensitivity2 = Double.longBitsToDouble(9221120237041090560L);
        sampledSensitivity = sampledSensitivity2;
    }

    public static float gcdBody() {
        MinecraftClient minecraft = MinecraftClient.getInstance();

        if (minecraft.options.smoothCameraEnabled) {
            return 0.0F;
        } else {
            boolean var31;
            label43:
            {
                double calibratedScale2 = calibratedScale;

                int var17 =
                        calibratedScale2 != 0.0
                                ? (!Double.isNaN(calibratedScale2) && !Double.isNaN(0.0)
                                        ? Double.compare(calibratedScale2, 0.0)
                                        : -1)
                                : 0;
                if (var17 > 0) {
                    if (inconsistentSamples < 2) {
                        double sampledSensitivity2 = sampledSensitivity;

                        Object var24 = ((SimpleOption) minecraft.options.getMouseSensitivity()).getValue();

                        double var26 = (Double) var24;
                        int var28 =
                                sampledSensitivity2 != var26
                                        ? (!Double.isNaN(sampledSensitivity2)
                                                        && !Double.isNaN(var26)
                                                ? Double.compare(sampledSensitivity2, var26)
                                                : -1)
                                        : 0;
                        if (var28 == 0) {
                            boolean sampledScoping2 = sampledScoping;
                            boolean var30 = $vm$a21f5ae8b872e433(minecraft);
                            if ((sampledScoping2 == var30)) {
                                var31 = true;
                                break label43;
                            }
                        }
                    }
                }

                var31 = false;
            }

            double var32;
            if (var31) {
                var32 = calibratedScale;
            } else {
                var32 = $vm$fe7c7b4124f0f6df(minecraft);
            }

            return (float) (var32 * 0.15);
        }
    }

    public static void recordMouseDeltasBody(double deltaX, double deltaY) {
        mouseDeltaX = deltaX;
        mouseDeltaY = deltaY;
    }

    public static void clearMouseDeltasBody() {
        double var9 = Double.longBitsToDouble(9221120237041090560L);
        mouseDeltaY = var9;
        mouseDeltaX = var9;
    }

    public static void recordRotationDeltasBody(double deltaYaw, double deltaPitch) {
        double var13 = deltaYaw;

        if (!Double.isNaN(mouseDeltaX)) {
            double var22 = Math.abs(mouseDeltaX);

            double var26 = Math.abs(mouseDeltaY);
            int var28 =
                    var22 != var26
                            ? (!Double.isNaN(var22) && !Double.isNaN(var26)
                                    ? Double.compare(var22, var26)
                                    : -1)
                            : 0;
            double var29;
            if (var28 >= 0) {
                var29 = mouseDeltaX;
            } else {
                var29 = mouseDeltaY;
            }

            double var33 = Math.abs(mouseDeltaX);

            double var37 = Math.abs(mouseDeltaY);
            int var39 =
                    var33 != var37
                            ? (!Double.isNaN(var33) && !Double.isNaN(var37)
                                    ? Double.compare(var33, var37)
                                    : -1)
                            : 0;
            if (var39 < 0) {
                var13 = deltaPitch;
            }

            double var40 = Double.longBitsToDouble(9221120237041090560L);
            mouseDeltaY = var40;
            mouseDeltaX = var40;
            double var42 = Math.abs(var29);

            int var46 =
                    var42 != 0.5
                            ? (!Double.isNaN(var42) && !Double.isNaN(0.5)
                                    ? Double.compare(var42, 0.5)
                                    : 1)
                            : 0;
            if (var46 >= 0) {
                double var47 = Math.abs(var13);

                int var51 =
                        var47 != 1.0E-9
                                ? (!Double.isNaN(var47) && !Double.isNaN(1.0E-9)
                                        ? Double.compare(var47, 1.0E-9)
                                        : 1)
                                : 0;
                if (var51 >= 0) {
                    double candidateScale2 = Math.abs(var13 / var29);
                    double calibratedScale2 = calibratedScale;

                    int var60 =
                            calibratedScale2 != 0.0
                                    ? (!Double.isNaN(calibratedScale2) && !Double.isNaN(0.0)
                                            ? Double.compare(calibratedScale2, 0.0)
                                            : -1)
                                    : 0;
                    if (var60 > 0) {
                        double calibratedScale3 = calibratedScale;

                        if ($vm$2b1d6195d827ad8b(candidateScale2, calibratedScale3)) {
                            inconsistentSamples = 0;
                        } else {
                            int inconsistentSamples2 = inconsistentSamples + 1;
                            inconsistentSamples = inconsistentSamples2;
                        }
                    }

                    label72:
                    {
                        double candidateScale3 = candidateScale;

                        int var72 =
                                candidateScale3 != 0.0
                                        ? (!Double.isNaN(candidateScale3) && !Double.isNaN(0.0)
                                                ? Double.compare(candidateScale3, 0.0)
                                                : -1)
                                        : 0;
                        if (var72 > 0) {
                            double candidateScale4 = candidateScale;

                            if ($vm$2b1d6195d827ad8b(candidateScale2, candidateScale4)) {
                                int consistentSamples2 = consistentSamples + 1;
                                consistentSamples = consistentSamples2;
                                break label72;
                            }
                        }

                        candidateScale = candidateScale2;

                        consistentSamples = 1;
                    }

                    if (consistentSamples >= 3) {
                        MinecraftClient minecraft = MinecraftClient.getInstance();
                        double calibratedScale4 = candidateScale;
                        calibratedScale = calibratedScale4;

                        Object var87 = ((SimpleOption) minecraft.options.getMouseSensitivity()).getValue();

                        double sampledSensitivity2 = (Double) var87;
                        sampledSensitivity = sampledSensitivity2;
                        boolean sampledScoping2 = $vm$a21f5ae8b872e433(minecraft);
                        sampledScoping = sampledScoping2;

                        inconsistentSamples = 0;
                    }

                    return;
                }
            }
        }
    }

    public static float quantizeDeltaBody(float delta) {
        float var10 = delta;
        float gcdResult = gcdBody();

        int var13 =
                gcdResult != 0.0F
                        ? (!Float.isNaN(gcdResult) && !Float.isNaN(0.0F)
                                ? Float.compare(gcdResult, 0.0F)
                                : 1)
                        : 0;
        if (var13 > 0) {
            var10 = ((float) Math.round(delta / gcdResult)) * gcdResult;
        }

        return var10;
    }

    public static Object $vm$b25d600e9dd515e4(
            float var0, float var1, float var2, float var3, Object var4, float var5) {
        ThreadLocalRandom var21 = ThreadLocalRandom.current();

        float var23 = MathHelper.wrapDegrees(var2 - var0);
        float var24 = var3 - var1;
        float var26 = var23 * var23;
        float var28 = var24 * var24;

        float var34 = (float) Math.sqrt((double) (var26 + var28));

        int var36 =
                var34 != 0.001F
                        ? (!Float.isNaN(var34) && !Float.isNaN(0.001F)
                                ? Float.compare(var34, 0.001F)
                                : 1)
                        : 0;
        if (var36 < 0) {
            ((float[]) var4)[0] = 0.0F;

            float[] var40 = new float[2];

            var40[0] = var0;

            var40[1] = var1;
            return var40;
        } else {
            float var46 = var21.nextFloat() * 0.18F;
            float var47 = 0.42F + var46;

            float var50 = (var34 * var47) + 1.5F;
            float var51 = Math.min(var5, var50);

            float var57 = (((float[]) var4)[0] * 1.6F) + 6.0F;

            float var60 = var21.nextFloat() * 4.0F;
            float var61 = var57 + var60;
            float var62 = Math.min(var51, var61);
            float var63 = Math.min(var34, var62);

            ((float[]) var4)[0] = var63;
            float var65 = var63 / var34;
            float var66 = var23 * var65;
            float var67 = var24 * var65;
            float var68 = var34 - var63;

            int var70 =
                    var68 != 2.0F
                            ? (!Float.isNaN(var68) && !Float.isNaN(2.0F)
                                    ? Float.compare(var68, 2.0F)
                                    : -1)
                            : 0;
            if (var70 > 0) {
                float var72 = var63 * 0.06F;

                float var76 = ((float) var21.nextGaussian()) * var72;
                var66 += var76;

                float var82 = (((float) var21.nextGaussian()) * var72) * 0.6F;
                var67 += var82;
            }

            float quantizeDeltaResult = quantizeDeltaBody(var66);
            float quantizeDeltaResult2 = quantizeDeltaBody(var67);

            float[] var86 = new float[2];

            float var88 = var0 + quantizeDeltaResult;
            var86[0] = var88;

            float var90 = var1 + quantizeDeltaResult2;
            float var91 = -90.0F;

            float var93 = MathHelper.clamp(var90, var91, 90.0F);
            var86[1] = var93;
            return var86;
        }
    }

    public static double sensitivityScaleBody() {
        MinecraftClient minecraft = MinecraftClient.getInstance();

        Object var12 = ((SimpleOption) minecraft.options.getMouseSensitivity()).getValue();

        double var14 = (Double) var12;

        double var22 = (var14 * ((double) 0.6F)) + ((double) 0.2F);
        boolean var24 = $vm$a21f5ae8b872e433(minecraft);
        double var29;
        if (var24) {
            var29 = (var22 * var22) * var22;
        } else {
            var29 = ((var22 * var22) * var22) * 8.0;
        }

        boolean var51;
        label48:
        {
            double calibratedScale2 = calibratedScale;

            int var43 =
                    calibratedScale2 != 0.0
                            ? (!Double.isNaN(calibratedScale2) && !Double.isNaN(0.0)
                                    ? Double.compare(calibratedScale2, 0.0)
                                    : -1)
                            : 0;
            if (var43 > 0) {
                if (inconsistentSamples < 2) {
                    double sampledSensitivity2 = sampledSensitivity;
                    int var48 =
                            sampledSensitivity2 != var14
                                    ? (!Double.isNaN(sampledSensitivity2) && !Double.isNaN(var14)
                                            ? Double.compare(sampledSensitivity2, var14)
                                            : -1)
                                    : 0;
                    if (var48 == 0) {
                        boolean sampledScoping2 = sampledScoping;
                        boolean var50 = $vm$a21f5ae8b872e433(minecraft);
                        if ((sampledScoping2 == var50)) {
                            var51 = true;
                            break label48;
                        }
                    }
                }
            }

            var51 = false;
        }

        if (var51) {
            if (!$vm$2b1d6195d827ad8b(calibratedScale, var29)) {
                var29 = calibratedScale;
            }
        }

        return var29;
    }

    public static boolean $vm$2b1d6195d827ad8b(double var0, double var2) {
        double var19 = Math.abs(var0 - var2);

        double var25 = Math.max(var0, var2) * 0.003;
        int var27 =
                var19 != var25
                        ? (!Double.isNaN(var19) && !Double.isNaN(var25)
                                ? Double.compare(var19, var25)
                                : 1)
                        : 0;
        boolean var28;
        var28 = var27 <= 0;

        return var28;
    }

    public static boolean $vm$a21f5ae8b872e433(Object var0) {
        return (((MinecraftClient) var0).player != null)
                && ((MinecraftClient) var0).options.getPerspective().isFirstPerson()
                && ((MinecraftClient) var0).player.isUsingSpyglass();
    }

    public static double $vm$fe7c7b4124f0f6df(Object var0) {
        Object var13 = ((SimpleOption) ((MinecraftClient) var0).options.getMouseSensitivity()).getValue();

        double var23 = (((double) ((Double) var13)) * 0.6) + 0.2;

        double var29 = (var23 * var23) * var23;

        if (!$vm$a21f5ae8b872e433(var0)) {
            var29 *= 8.0;
        }

        return var29;
    }
}
