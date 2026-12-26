package diadlo.module.impl.combat.nightix.rotation;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class NeuroRotationDataset {
    public static final String CSV_HEADER =
            "t,tid,yaw,pitch,tyaw,tpitch,syaw,spitch,dist,charge,ground,attack";
    public static final int TICKS_PER_SECOND = 20;
    private static final float MAX_CONTIGUOUS_YAW_STEP = 120.0F;
    private static final float MAX_CONTIGUOUS_PITCH_STEP = 90.0F;

    private NeuroRotationDataset() {}

    public static String formatRow(NeuroRotationSample sample) {
        return (String) formatRowBody(sample);
    }

    public static NeuroRotationSample parseRow(String line) {
        return (NeuroRotationSample) parseRowBody(line);
    }

    public static List readRows(Path path) throws IOException {
        try {
            return (List) $vm$eda8ef2045ec7885(path);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static int countRows(Path path) {
        return countRowsBody(path);
    }

    public static List splitSequences(List rows, int minimumSize) {
        return (List) splitSequencesBody(rows, minimumSize);
    }

    public static String formatDuration(int ticks) {
        return (String) formatDurationBody(ticks);
    }

    public static int countRowsBody(Object path) {
        try {
            try {
                Object var10 = path;
                int var11 = 0;

                try {
                    Charset utf8 = StandardCharsets.UTF_8;
                    BufferedReader var13 = Files.newBufferedReader((Path) var10, utf8);

                    try {
                        while (true) {
                            String var14 = var13.readLine();
                            if (var14 == null) {
                                break;
                            }

                            if (!var14.isBlank()) {
                                if (!var14.startsWith("t,")) {
                                    var11++;
                                }
                            }
                        }
                    } catch (Throwable failure) {
                        if (var13 != null) {
                            try {
                                var13.close();
                            } catch (Throwable failure2) {
                                failure.addSuppressed(failure2);
                            }
                        }

                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                    }

                    if (var13 != null) {
                        var13.close();
                    }
                } catch (Throwable failure3) {
                    if (failure3 instanceof IOException) {
                        java.io.IOException var25 = (java.io.IOException) failure3;

                        return 0;
                    } else {
                        throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
                    }
                }

                return var11;
            } catch (Throwable failure4) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure4);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object splitSequencesBody(Object rows, int minimumSize) {
        int var11 = minimumSize;
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var13 = new ArrayList();
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var14 = new ArrayList();
        NeuroRotationSample var15 = null;
        Iterator var16 = ((List) rows).iterator();

        while (true) {
            if (!var16.hasNext()) {
                if (var14.size() >= var11) {
                    var13.add(var14);
                }

                return var13;
            }

            NeuroRotationSample var19;
            boolean var39;
            label61:
            {
                Object var18 = var16.next();
                var19 = (NeuroRotationSample) var18;
                if (var15 != null) {
                    int tickResult = NeuroRotationSample.tickBody(var19);

                    int var23 = NeuroRotationSample.tickBody(var15) + 1;
                    if (tickResult == var23) {
                        int targetIdResult = NeuroRotationSample.targetIdBody(var19);
                        int targetIdResult2 = NeuroRotationSample.targetIdBody(var15);
                        if (targetIdResult == targetIdResult2) {
                            float yawResult = NeuroRotationSample.yawBody(var19);
                            float yawResult2 = NeuroRotationSample.yawBody(var15);

                            float var30 = Math.abs(AimMath.wrapDegrees(yawResult - yawResult2));

                            int var32 =
                                    var30 != 120.0F
                                            ? (!Float.isNaN(var30) && !Float.isNaN(120.0F)
                                                    ? Float.compare(var30, 120.0F)
                                                    : 1)
                                            : 0;
                            if (var32 <= 0) {
                                float pitchResult = NeuroRotationSample.pitchBody(var19);
                                float pitchResult2 = NeuroRotationSample.pitchBody(var15);

                                float var36 = Math.abs(pitchResult - pitchResult2);

                                int var38 =
                                        var36 != 90.0F
                                                ? (!Float.isNaN(var36) && !Float.isNaN(90.0F)
                                                        ? Float.compare(var36, 90.0F)
                                                        : 1)
                                                : 0;
                                if (var38 <= 0) {
                                    var39 = true;
                                    break label61;
                                }
                            }
                        }
                    }
                }

                var39 = false;
            }

            if (!var39) {
                if (var14.size() >= var11) {
                    var13.add(var14);
                }

                ClassInitialization.ensureInitialized(ArrayList.class);
                var14 = new ArrayList();
            }

            var14.add(var19);
            var15 = var19;
        }
    }

    public static Object formatDurationBody(int ticks) {
        Locale root = Locale.ROOT;

        Object[] var14 = new Object[1];

        Double var22 = ((double) ticks) / 1200.0;
        var14[0] = var22;
        return String.format(root, "%.1f мин", var14);
    }

    public static Object parseRowBody(Object line) {
        try {
            if (line != null) {
                if (!((String) line).isBlank()) {
                    if (!((String) line).startsWith("t,")) {
                        String[] var17 = ((String) line).trim().split(",");

                        if (Array.getLength(var17) != 12) {
                            return null;
                        }

                        try {
                            ClassInitialization.ensureInitialized(NeuroRotationSample.class);

                            int var23 = Integer.parseInt((String) ((Object) var17[0]));

                            int var26 = Integer.parseInt((String) ((Object) var17[1]));

                            float var29 = Float.parseFloat((String) ((Object) var17[2]));

                            float var32 = Float.parseFloat((String) ((Object) var17[3]));

                            float var35 = Float.parseFloat((String) ((Object) var17[4]));

                            float var38 = Float.parseFloat((String) ((Object) var17[5]));

                            float var41 = Float.parseFloat((String) ((Object) var17[6]));

                            float var44 = Float.parseFloat((String) ((Object) var17[7]));

                            float var47 = Float.parseFloat((String) ((Object) var17[8]));

                            float var50 = Float.parseFloat((String) ((Object) var17[9]));

                            Object var53 = var17[10];
                            boolean var54 = "1".equals(var53);

                            Object var57 = var17[11];
                            boolean var58 = "1".equals(var57);
                            NeuroRotationSample neuroRotationSample =
                                    new NeuroRotationSample(
                                            var23, var26, var29, var32, var35, var38, var41, var44,
                                            var47, var50, var54, var58);

                            if (!NeuroRotationSample.finiteBody(neuroRotationSample)) {
                                neuroRotationSample = null;
                            }

                            return neuroRotationSample;
                        } catch (NumberFormatException failure) {
                            return null;
                        }
                    }
                }
            }

            return null;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object $vm$eda8ef2045ec7885(Object var0) throws java.io.IOException {
        try {
            try {
                ClassInitialization.ensureInitialized(ArrayList.class);
                ArrayList var11 = new ArrayList();
                Charset utf8 = StandardCharsets.UTF_8;
                BufferedReader var13 = Files.newBufferedReader((Path) var0, utf8);

                try {
                    while (true) {
                        String var14 = var13.readLine();
                        if (var14 == null) {
                            break;
                        }

                        Object parseRowResult = parseRowBody(var14);
                        if (parseRowResult != null) {
                            var11.add(parseRowResult);
                        }
                    }
                } catch (Throwable failure) {
                    if (var13 != null) {
                        try {
                            var13.close();
                        } catch (Throwable failure2) {
                            failure.addSuppressed(failure2);
                        }
                    }

                    throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure);
                }

                if (var13 != null) {
                    var13.close();
                }

                return var11;
            } catch (Throwable failure3) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object formatRowBody(Object sample) {
        Locale root = Locale.ROOT;

        Object[] var14 = new Object[12];

        Integer tickResult = NeuroRotationSample.tickBody(sample);
        var14[0] = tickResult;

        Integer targetIdResult = NeuroRotationSample.targetIdBody(sample);
        var14[1] = targetIdResult;

        Float yawResult = NeuroRotationSample.yawBody(sample);
        var14[2] = yawResult;

        Float pitchResult = NeuroRotationSample.pitchBody(sample);
        var14[3] = pitchResult;

        Float targetYawResult = NeuroRotationSample.targetYawBody(sample);
        var14[4] = targetYawResult;

        Float targetPitchResult = NeuroRotationSample.targetPitchBody(sample);
        var14[5] = targetPitchResult;

        Float sizeYawResult = NeuroRotationSample.sizeYawBody(sample);
        var14[6] = sizeYawResult;

        Float sizePitchResult = NeuroRotationSample.sizePitchBody(sample);
        var14[7] = sizePitchResult;

        Float distanceResult = NeuroRotationSample.distanceBody(sample);
        var14[8] = distanceResult;

        Float cooldownResult = NeuroRotationSample.cooldownBody(sample);
        var14[9] = cooldownResult;

        boolean groundResult = NeuroRotationSample.groundBody(sample);
        byte var47;
        if (groundResult) {
            var47 = 1;
        } else {
            var47 = 0;
        }

        Integer var48 = Integer.valueOf(var47);
        var14[10] = var48;

        boolean attackResult = NeuroRotationSample.attackBody(sample);
        byte var51;
        if (attackResult) {
            var51 = 1;
        } else {
            var51 = 0;
        }

        Integer var52 = Integer.valueOf(var51);
        var14[11] = var52;
        return String.format(root, "%d,%d,%.5f,%.5f,%.5f,%.5f,%.4f,%.4f,%.4f,%.3f,%d,%d", var14);
    }
}
