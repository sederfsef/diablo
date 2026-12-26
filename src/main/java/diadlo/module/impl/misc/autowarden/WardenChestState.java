package diadlo.module.impl.misc.autowarden;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class WardenChestState {
    public static final float 字梁 = 4.0F;
    public static final float 字梂 = 1.0F;
    public static final float 字梃 = 45.0F;
    public static final float 字梄 = 0.0F;
    private static final int 字梅 = 20;
    private static final Object LOGGER;
    private static final Object 字梇;
    private static final Object 字梈;
    private static long 字梉;
    private static long 字梊;
    public final MillisTimer openingTimer;
    public final MillisTimer 字梌;
    public WardenChestStatus status;
    public boolean 字梎;
    public String 字梏;
    public boolean 字梐;
    private Object 字梑;
    private boolean 字梒;
    private boolean hasOpeningTimestamp;
    private boolean 字梔;
    private boolean 字梕;
    private boolean 字梖;
    private int 字梗;
    private boolean 字梘;
    private long 字梙;
    private int openingCycle;
    private int 字梛;
    private int 字梜;
    private int 字條;
    private long 字梞;
    private long 字梟;

    public WardenChestState() {
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.openingTimer = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梌 = new MillisTimer();

        this.status = WardenChestStatus.unknown;

        this.字梏 = "";

        this.字梛 = -1;

        this.字梜 = -1;
    }

    public static void 方屎() {
        $vm$8a7a2adaf796aab2();
    }

    public static long 方屋() {
        return $vm$91e49615210dcc19();
    }

    public float secondsUntilOpening() {
        return secondsUntilOpeningBody(this);
    }

    public boolean 方屄() {
        return $vm$2c03f6bb6a343468(this);
    }

    public boolean 方屛() {
        return $vm$6225e2b41f341d0d(this);
    }

    public void 方屔(boolean var1, String var2, boolean var3) {
        $vm$7174d03cf645528d(this, var1, var2, var3);
    }

    public void 方屒() {
        $vm$ff7c4ace7d90173b(this);
    }

    public long openingTimestampMillis() {
        return openingTimestampMillisBody(this);
    }

    public void restoreOpeningTimestamp(long timestampMillis) {
        restoreOpeningTimestampBody(this, timestampMillis);
    }

    public boolean 方屏() {
        return $vm$48b2b933489e464b(this);
    }

    public boolean 方屗() {
        return $vm$3c04fee8f6ca81e4(this);
    }

    public boolean 方居() {
        return $vm$5a2ade03d3be8e9c(this);
    }

    public boolean 方屉() {
        return $vm$98f6d2d71110bebf(this);
    }

    public boolean 方屇() {
        return $vm$c8ce802dc5d4724a(this);
    }

    public boolean 方屈() {
        return $vm$c22b7a7404f97375(this);
    }

    public boolean 方屜() {
        return $vm$da4cbb0d38ae0a94(this);
    }

    public void 方屐() {
        $vm$bcbe4fe875976b5b(this);
    }

    public void observeTimerLabel(WardenTimerLabel label) {
        observeTimerLabelBody(this, label);
    }

    public void 方展() {
        $vm$0d97687a93c95926(this);
    }

    public void 方屚() {
        $vm$24abcbd21a3993a2(this);
    }

    public void 方屌() {
        $vm$611db34656f4860b(this);
    }

    public int openingCycle() {
        return openingCycleBody(this);
    }

    public boolean 方屍(int var1, boolean var2, boolean var3) {
        return $vm$28c6d31dffafed7d(this, var1, var2, var3);
    }

    static {
        Logger logger = LoggerFactory.getLogger("nightix/auto-warden");
        LOGGER = logger;
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var11 = new ArrayList();
        字梇 = var11;
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var12 = new ArrayList();
        字梈 = var12;
    }

    public static boolean $vm$2c03f6bb6a343468(Object var0) {
        return ((WardenChestState) var0).字梘;
    }

    public static boolean $vm$5a2ade03d3be8e9c(Object var0) {
        if (!(!((WardenChestState) var0).字梐)) return false;
        if (!(!((WardenChestState) var0).字梘)) return false;
        if (!((WardenChestState) var0).字梎) {
            float secondsUntilOpeningResult = secondsUntilOpeningBody(var0);

            int var16 =
                    secondsUntilOpeningResult != 0.0F
                            ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F)
                                    ? Float.compare(secondsUntilOpeningResult, 0.0F)
                                    : -1)
                            : 0;
            if (var16 <= 0) {
                return false;
            }
        }
        if (!(!((WardenChestState) var0).字梒)) return false;
        if (!$vm$48b2b933489e464b(var0)) return false;
        WardenChestStatus status = ((WardenChestState) var0).status;
        WardenChestStatus waiting = WardenChestStatus.waiting;
        if (status == waiting) {
            return true;
        }
        WardenChestStatus status2 = ((WardenChestState) var0).status;
        WardenChestStatus ready = WardenChestStatus.ready;
        return status2 == ready;
    }

    public static int openingCycleBody(Object instance) {
        return ((WardenChestState) instance).openingCycle;
    }

    public static boolean $vm$c8ce802dc5d4724a(Object var0) {
        if (!$vm$c22b7a7404f97375(var0)) return false;
        float secondsUntilOpeningResult = secondsUntilOpeningBody(var0);
        int var14 =
                secondsUntilOpeningResult != 4.0F
                        ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(4.0F)
                                ? Float.compare(secondsUntilOpeningResult, 4.0F)
                                : 1)
                        : 0;
        return var14 < 0;
    }

    public static boolean $vm$c22b7a7404f97375(Object var0) {
        return $vm$5a2ade03d3be8e9c(var0)
                && (!$vm$6688aafdb46cc4d7(var0))
                && (!$vm$da4cbb0d38ae0a94(var0));
    }

    public static boolean $vm$98f6d2d71110bebf(Object var0) {
        if (!$vm$c22b7a7404f97375(var0)) return false;
        if (((WardenChestState) var0).字梔) {
            if (!MillisTimer.hasElapsedBody(((WardenChestState) var0).字梌, 250L)) {
                return false;
            }
        }
        float secondsUntilOpeningResult = secondsUntilOpeningBody(var0);
        float var18 = -0.0F;
        int var19 =
                secondsUntilOpeningResult != var18
                        ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(var18)
                                ? Float.compare(secondsUntilOpeningResult, var18)
                                : 1)
                        : 0;
        return var19 <= 0;
    }

    public static long $vm$91e49615210dcc19() {
        return 字梉;
    }

    public static void $vm$611db34656f4860b(Object var0) {
        if (!((WardenChestState) var0).字梒) {
            Object logger = LOGGER;

            Object[] var15 = new Object[3];

            String var17 = ((WardenChestState) var0).字梏;
            var15[0] = var17;

            long timestampMillisResult =
                    MillisTimer.timestampMillisBody(((WardenChestState) var0).openingTimer);
            long var22 = System.currentTimeMillis();

            Long var30 = (timestampMillisResult - var22) / 1000L;
            var15[1] = var30;

            int var36 = Long.compare(((WardenChestState) var0).字梟, 0L);
            long var37;
            if (var36 == 0) {
                var37 = -1L;
            } else {
                long var39 = ((WardenChestState) var0).字梟;
                long var41 = System.currentTimeMillis();

                var37 = (var39 - var41) / 1000L;
            }

            Long var47 = var37;
            var15[2] = var47;
            ((Logger) logger)
                    .info(
                            "Сундук {}: исключён до нового цикла (до открытия {} с, закрытие через {} с)",
                            var15);
        }

        ((WardenChestState) var0).字梔 = false;
        long var50 = ((WardenChestState) var0).字梞;

        long timestampMillisResult2 =
                MillisTimer.timestampMillisBody(((WardenChestState) var0).openingTimer);
        long var57 = ((WardenChestState) var0).字梟;
        long var59 = Math.max(timestampMillisResult2, var57);
        long var61 = Math.max(var50, var59);
        ((WardenChestState) var0).字梞 = var61;

        ((WardenChestState) var0).字梒 = true;
        WardenChestStatus status = WardenChestStatus.unavailable;
        ((WardenChestState) var0).status = status;
    }

    public static boolean $vm$28c6d31dffafed7d(Object var0, int var1, boolean var2, boolean var3) {
        boolean var14 = var2;
        boolean var15 = var3;
        if (var15) {
            if (Long.compare(((WardenChestState) var0).字梙, 0L) == 0) {
                long var22 = System.currentTimeMillis();
                ((WardenChestState) var0).字梙 = var22;
            }
        }

        int openingCycle = ((WardenChestState) var0).openingCycle;
        if (var1 == openingCycle) {
            if (var15) {
                ((WardenChestState) var0).字梔 = false;

                ((WardenChestState) var0).字條 = 0;
                long var28 = ((WardenChestState) var0).字梞;

                long timestampMillisResult =
                        MillisTimer.timestampMillisBody(((WardenChestState) var0).openingTimer);
                long var35 = ((WardenChestState) var0).字梟;
                long var37 = Math.max(timestampMillisResult, var35);
                long var39 = Math.max(var28, var37);
                ((WardenChestState) var0).字梞 = var39;

                ((WardenChestState) var0).字梒 = true;
                WardenChestStatus status = WardenChestStatus.looted;
                ((WardenChestState) var0).status = status;
            } else {
                label35:
                {
                    int var43 = ((WardenChestState) var0).字梜;
                    int openingCycle2 = ((WardenChestState) var0).openingCycle;
                    if (var43 != openingCycle2) {
                        int openingCycle3 = ((WardenChestState) var0).openingCycle;
                        ((WardenChestState) var0).字梜 = openingCycle3;

                        ((WardenChestState) var0).字條 = 0;
                    }

                    int var51 = ((WardenChestState) var0).字條 + 1;
                    ((WardenChestState) var0).字條 = var51;

                    if (var51 < 2) {
                        if (!$vm$6688aafdb46cc4d7(var0)) {
                            break label35;
                        }
                    }

                    ((WardenChestState) var0).字梔 = false;
                    long var58 = ((WardenChestState) var0).字梞;

                    long timestampMillisResult2 =
                            MillisTimer.timestampMillisBody(((WardenChestState) var0).openingTimer);
                    long var65 = ((WardenChestState) var0).字梟;
                    long var67 = Math.max(timestampMillisResult2, var65);
                    long var69 = Math.max(var58, var67);
                    ((WardenChestState) var0).字梞 = var69;

                    ((WardenChestState) var0).字梒 = true;
                    WardenChestStatus status2 = WardenChestStatus.unavailable;
                    ((WardenChestState) var0).status = status2;
                }
            }
        }

        if (!var14) return false;
        int var73 = ((WardenChestState) var0).字梛;
        if (!(var1 > var73)) return false;
        ((WardenChestState) var0).字梛 = var1;
        return true;
    }

    public static void $vm$8a7a2adaf796aab2() {
        ((List) 字梇).clear();

        ((List) 字梈).clear();

        字梉 = 0L;

        字梊 = 0L;
    }

    public static boolean $vm$48b2b933489e464b(Object var0) {
        return ((WardenChestState) var0).hasOpeningTimestamp;
    }

    public static void $vm$bcbe4fe875976b5b(Object var0) {
        if (((WardenChestState) var0).字梎) {
            if (!((WardenChestState) var0).字梐) {
                if (!$vm$3c04fee8f6ca81e4(var0)) {
                    if (((WardenChestState) var0).hasOpeningTimestamp) {
                        if (!((WardenChestState) var0).字梒) {
                            float secondsUntilOpeningResult = secondsUntilOpeningBody(var0);

                            int var18 =
                                    secondsUntilOpeningResult != 0.0F
                                            ? (!Float.isNaN(secondsUntilOpeningResult)
                                                            && !Float.isNaN(0.0F)
                                                    ? Float.compare(secondsUntilOpeningResult, 0.0F)
                                                    : -1)
                                            : 0;
                            if (var18 > 0) {
                                return;
                            }
                        }
                    }

                    int var22 = ((WardenChestState) var0).字梗 + 1;
                    ((WardenChestState) var0).字梗 = var22;

                    if (var22 >= 2) {
                        ((WardenChestState) var0).字梗 = 0;
                        Object logger = LOGGER;

                        String var29 = ((WardenChestState) var0).字梏;
                        ((Logger) logger)
                                .info(
                                        "Сундук {}: дважды осмотрен без таймера, считаю готовым к луту",
                                        var29);
                        MillisTimer openingTimer = ((WardenChestState) var0).openingTimer;
                        long var31 = System.currentTimeMillis();
                        MillisTimer.setTimestampMillisBody(openingTimer, var31);

                        ((WardenChestState) var0).hasOpeningTimestamp = true;

                        ((WardenChestState) var0).字梒 = false;

                        ((WardenChestState) var0).字梕 = false;

                        ((WardenChestState) var0).字梟 = 0L;

                        ((WardenChestState) var0).字梙 = 0L;

                        int openingCycle = ((WardenChestState) var0).openingCycle + 1;
                        ((WardenChestState) var0).openingCycle = openingCycle;
                        WardenChestStatus status = WardenChestStatus.ready;
                        ((WardenChestState) var0).status = status;
                        return;
                    }
                }
            }
        }
    }

    public static void $vm$ff7c4ace7d90173b(Object var0) {
        ((WardenChestState) var0).字梎 = false;

        ((WardenChestState) var0).字梐 = true;
    }

    public static void observeTimerLabelBody(Object instance, Object label) {
        ((WardenChestState) instance).字梗 = 0;

        MillisTimer.resetBody(((WardenChestState) instance).字梌);
        long var15 = System.currentTimeMillis();
        Object var17 = ((WardenChestState) instance).字梑;
        boolean equalsResult = WardenTimerLabel.equalsBody(label, var17);
        boolean var19;
        var19 = !equalsResult;

        boolean var23;
        label145:
        {
            if (((WardenChestState) instance).字梑 != null) {
                if (WardenTimerLabel.openedBody(((WardenChestState) instance).字梑)) {
                    var23 = true;
                    break label145;
                }
            }

            var23 = false;
        }

        boolean var31;
        boolean var32;
        label140:
        {
            if (!((WardenChestState) instance).字梒) {
                if (((WardenChestState) instance).hasOpeningTimestamp) {
                    if (Long.compare(((WardenChestState) instance).字梟, 0L) == 0) {
                        var31 = false;
                        var32 = false;
                        break label140;
                    }
                }
            }

            var31 = true;
            var32 = true;
        }

        ((WardenChestState) instance).字梑 = label;

        if (WardenTimerLabel.openedBody(label)) {
            ((WardenChestState) instance).字梔 = false;

            if (((WardenChestState) instance).字梒) {
                if (WardenTimerLabel.closingSecondsBody(label) >= 0) {
                    long var38 = ((WardenChestState) instance).字梞;

                    long var49 =
                            (((long) WardenTimerLabel.closingSecondsBody(label)) + 1L) * 1000L;
                    long var51 = var15 + var49;
                    long var53 = Math.max(var38, var51);
                    ((WardenChestState) instance).字梞 = var53;
                }
            } else {
                if (!((WardenChestState) instance).hasOpeningTimestamp) {
                    int openingCycle = ((WardenChestState) instance).openingCycle + 1;
                    ((WardenChestState) instance).openingCycle = openingCycle;
                }

                if (var19) {
                    if (WardenTimerLabel.closingSecondsBody(label) >= 0) {
                        long var70 =
                                (((long) WardenTimerLabel.closingSecondsBody(label)) + 1L) * 1000L;
                        long var72 = var15 + var70;
                        ((WardenChestState) instance).字梟 = var72;
                    }
                }

                MillisTimer openingTimer = ((WardenChestState) instance).openingTimer;

                if (((WardenChestState) instance).hasOpeningTimestamp) {
                    var15 =
                            Math.min(
                                    MillisTimer.timestampMillisBody(
                                            ((WardenChestState) instance).openingTimer),
                                    var15);
                }

                MillisTimer.setTimestampMillisBody(openingTimer, var15);

                ((WardenChestState) instance).hasOpeningTimestamp = true;
                WardenChestStatus status = WardenChestStatus.ready;
                ((WardenChestState) instance).status = status;
            }
        } else {
            if (WardenTimerLabel.secondsBody(label) >= 0) {
                if (!((WardenChestState) instance).字梒) {
                    if (WardenTimerLabel.secondsBody(label) > 20) {
                        if (((WardenChestState) instance).hasOpeningTimestamp) {
                            float secondsUntilOpeningResult = secondsUntilOpeningBody(instance);

                            int var88 =
                                    secondsUntilOpeningResult != 0.0F
                                            ? (!Float.isNaN(secondsUntilOpeningResult)
                                                            && !Float.isNaN(0.0F)
                                                    ? Float.compare(secondsUntilOpeningResult, 0.0F)
                                                    : 1)
                                            : 0;
                            if (var88 <= 0) {
                                long var98 =
                                        (((long) WardenTimerLabel.secondsBody(label)) + 1L) * 1000L;
                                long var100 = var15 + var98;
                                Object logger = LOGGER;

                                String var104 = ((WardenChestState) instance).字梏;

                                Integer secondsResult = WardenTimerLabel.secondsBody(label);
                                ((Logger) logger)
                                        .info(
                                                "Сундук {}: снова таймер {} с — уже залутан, жду следующего открытия",
                                                var104,
                                                secondsResult);

                                MillisTimer.setTimestampMillisBody(
                                        ((WardenChestState) instance).openingTimer, var100);

                                ((WardenChestState) instance).字梔 = true;

                                ((WardenChestState) instance).字梟 = 0L;

                                ((WardenChestState) instance).字梙 = 0L;

                                ((WardenChestState) instance).字梕 = false;

                                int openingCycle2 = ((WardenChestState) instance).openingCycle + 1;
                                ((WardenChestState) instance).openingCycle = openingCycle2;

                                ((WardenChestState) instance).字條 = 0;
                                WardenChestStatus status2 = WardenChestStatus.waiting;
                                ((WardenChestState) instance).status = status2;
                                return;
                            }
                        }
                    }
                }

                if (!var19) {
                    if (!((WardenChestState) instance).字梒) {
                        ((WardenChestState) instance).字梔 = true;

                        if (WardenTimerLabel.secondsBody(label) == 0) {
                            long timestampMillisResult =
                                    MillisTimer.timestampMillisBody(
                                            ((WardenChestState) instance).openingTimer);

                            long var128 = var15 + 50L;

                            if (Long.compare(timestampMillisResult, var128) < 0) {
                                MillisTimer openingTimer2 =
                                        ((WardenChestState) instance).openingTimer;

                                long var134 = var15 + 50L;
                                MillisTimer.setTimestampMillisBody(openingTimer2, var134);
                            }
                        }
                    }
                } else {
                    long var145 = (((long) WardenTimerLabel.secondsBody(label)) + 1L) * 1000L;
                    long var147 = var15 + var145;

                    if (!((WardenChestState) instance).字梒) {
                        if (Long.compare(((WardenChestState) instance).字梟, 0L) != 0 && !var23) {
                            long var159 = ((WardenChestState) instance).字梟 + 3000L;

                            if (Long.compare(var147, var159) <= 0) {
                                return;
                            }
                        }
                    }

                    if (((WardenChestState) instance).字梒) {
                        if (WardenTimerLabel.secondsBody(label) == 0) {
                            return;
                        }

                        if (!var23) {
                            long var168 = ((WardenChestState) instance).字梞 + 3000L;

                            if (Long.compare(var147, var168) <= 0) {
                                return;
                            }
                        }
                    }

                    ((WardenChestState) instance).字梔 = true;

                    if (Long.compare(((WardenChestState) instance).字梙, 0L) != 0) {
                        Object var177 = 字梈;
                        long var178 = ((WardenChestState) instance).字梙;
                        long var180 = var147 - var178;
                        long var182 = 字梊;
                        long var184 = $vm$4d8f370254fd833b(var177, var180, var182);
                        字梊 = var184;
                    } else {
                        if (((WardenChestState) instance).hasOpeningTimestamp && var32) {
                            if (!((WardenChestState) instance).字梕) {
                                Object var188 = 字梇;

                                long timestampMillisResult2 =
                                        MillisTimer.timestampMillisBody(
                                                ((WardenChestState) instance).openingTimer);
                                long var192 = var147 - timestampMillisResult2;
                                long var194 = 字梉;
                                long var196 = $vm$4d8f370254fd833b(var188, var192, var194);
                                字梉 = var196;
                            }
                        }
                    }

                    label151:
                    {
                        ((WardenChestState) instance).字梙 = 0L;
                        if (!var32) {
                            long timestampMillisResult3 =
                                    MillisTimer.timestampMillisBody(
                                            ((WardenChestState) instance).openingTimer);

                            if (Long.compare(Math.abs(var147 - timestampMillisResult3), 5000L)
                                    <= 0) {
                                break label151;
                            }
                        }

                        Object logger2 = LOGGER;

                        Object[] var213 = new Object[5];

                        String var215 = ((WardenChestState) instance).字梏;
                        var213[0] = var215;

                        Integer secondsResult2 = WardenTimerLabel.secondsBody(label);
                        var213[1] = secondsResult2;

                        boolean hasOpeningTimestamp =
                                ((WardenChestState) instance).hasOpeningTimestamp;
                        long var228;
                        if (hasOpeningTimestamp) {
                            var228 =
                                    (MillisTimer.timestampMillisBody(
                                                            ((WardenChestState) instance)
                                                                    .openingTimer)
                                                    - var15)
                                            / 1000L;
                        } else {
                            var228 = -1L;
                        }

                        Long var230 = var228;
                        var213[2] = var230;

                        Boolean var232 = Boolean.valueOf(var31);
                        var213[3] = var232;

                        Boolean var235 = ((WardenChestState) instance).字梕;
                        var213[4] = var235;
                        ((Logger) logger2)
                                .info(
                                        "Сундук {}: таймер с таблички {} с (было {} с, новый цикл {}, прогноз {})",
                                        var213);
                    }

                    ((WardenChestState) instance).字梕 = false;

                    MillisTimer.setTimestampMillisBody(
                            ((WardenChestState) instance).openingTimer, var147);

                    ((WardenChestState) instance).hasOpeningTimestamp = true;

                    ((WardenChestState) instance).字梟 = 0L;
                    if (var32) {
                        int openingCycle3 = ((WardenChestState) instance).openingCycle + 1;
                        ((WardenChestState) instance).openingCycle = openingCycle3;

                        ((WardenChestState) instance).字條 = 0;
                    }

                    ((WardenChestState) instance).字梒 = false;
                    WardenChestStatus status3 = WardenChestStatus.waiting;
                    ((WardenChestState) instance).status = status3;
                }
            }
        }
    }

    public static void $vm$7174d03cf645528d(Object var0, boolean var1, Object var2, boolean var3) {
        boolean var14 = var1;
        boolean var15 = var3;
        if (var14) {
            ((WardenChestState) var0).字梘 = false;
        } else if (var15) {
            if (!((WardenChestState) var0).字梘) {
                ((WardenChestState) var0).字梘 = true;

                ((WardenChestState) var0).字梎 = false;
                Object logger = LOGGER;

                String var24 = ((WardenChestState) var0).字梏;
                ((Logger) logger)
                        .info("Сундук {}: вблизи на месте «{}», контейнера здесь нет", var24, var2);
            }
        }

        boolean var25 = ((WardenChestState) var0).字梖;
        if ((var14 != var25)) {
            Object logger2 = LOGGER;

            Object[] var29 = new Object[3];

            String var31 = ((WardenChestState) var0).字梏;
            var29[0] = var31;

            var29[1] = var2;

            Boolean var35 = ((WardenChestState) var0).字梖;
            var29[2] = var35;
            ((Logger) logger2)
                    .info("Сундук {}: блок на месте теперь «{}» (был контейнером: {})", var29);
            ((WardenChestState) var0).字梖 = var1;
            if (var14) {
                if (!((WardenChestState) var0).字梐) {
                    ((WardenChestState) var0).字梎 = true;
                }
            }
        }
    }

    public static void $vm$0d97687a93c95926(Object var0) {
        if (((WardenChestState) var0).字梔) {
            ((WardenChestState) var0).字梔 = false;

            if (!((WardenChestState) var0).字梒) {
                if (((WardenChestState) var0).hasOpeningTimestamp) {
                    float secondsUntilOpeningResult = secondsUntilOpeningBody(var0);

                    int var17 =
                            secondsUntilOpeningResult != 1.2F
                                    ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(1.2F)
                                            ? Float.compare(secondsUntilOpeningResult, 1.2F)
                                            : 1)
                                    : 0;
                    if (var17 <= 0) {
                        MillisTimer openingTimer = ((WardenChestState) var0).openingTimer;
                        long var19 = System.currentTimeMillis();
                        MillisTimer.setTimestampMillisBody(openingTimer, var19);
                        WardenChestStatus status = WardenChestStatus.ready;
                        ((WardenChestState) var0).status = status;
                    }
                }
            }
        }
    }

    public static long openingTimestampMillisBody(Object instance) {
        return MillisTimer.timestampMillisBody(((WardenChestState) instance).openingTimer);
    }

    public static boolean $vm$3c04fee8f6ca81e4(Object var0) {
        return (((WardenChestState) var0).字梑 != null)
                && (!MillisTimer.hasElapsedBody(((WardenChestState) var0).字梌, 3000L));
    }

    public static float secondsUntilOpeningBody(Object instance) {
        return ((float)
                        (-MillisTimer.elapsedMillisCappedBody(
                                ((WardenChestState) instance).openingTimer)))
                / 1000.0F;
    }

    public static void restoreOpeningTimestampBody(Object instance, long timestampMillis) {
        if (!((WardenChestState) instance).hasOpeningTimestamp) {
            MillisTimer.setTimestampMillisBody(
                    ((WardenChestState) instance).openingTimer, timestampMillis);

            ((WardenChestState) instance).hasOpeningTimestamp = true;

            ((WardenChestState) instance).字梎 = true;
            WardenChestStatus status = WardenChestStatus.waiting;
            ((WardenChestState) instance).status = status;
        }
    }

    public static void $vm$24abcbd21a3993a2(Object var0) {
        long var11;
        boolean var30;
        label72:
        {
            var11 = System.currentTimeMillis();

            if (Long.compare(((WardenChestState) var0).字梙, 0L) != 0) {
                if (Long.compare(字梊, 0L) > 0) {
                    long var23 = ((WardenChestState) var0).字梙;
                    long var25 = 字梊;

                    if (Long.compare(var23 + var25, var11) > 0) {
                        var30 = true;
                        break label72;
                    }
                }
            }

            var30 = false;
        }

        if (((WardenChestState) var0).字梒) {
            boolean hasOpeningTimestamp = ((WardenChestState) var0).hasOpeningTimestamp;
            label65:
            if (hasOpeningTimestamp) {
                if (!var30) {
                    if (Long.compare(字梉, 0L) <= 0) {
                        break label65;
                    }
                }

                if (((WardenChestState) var0).字梎) {
                    if (!$vm$3c04fee8f6ca81e4(var0)) {
                        long var44 = ((WardenChestState) var0).字梞 + 3000L;

                        if (Long.compare(var11, var44) >= 0) {
                            long var51;
                            if (var30) {
                                long var47 = ((WardenChestState) var0).字梙;
                                long var49 = 字梊;
                                var51 = var47 + var49;
                            } else {
                                var51 =
                                        MillisTimer.timestampMillisBody(
                                                ((WardenChestState) var0).openingTimer);
                            }

                            long var54 = ((WardenChestState) var0).字梞;
                            long var56 = Math.max(var11, var54);

                            if (Long.compare(var51, var56) <= 0) {
                                if (Long.compare(字梉, 0L) > 0) {
                                    long var66 = var56 - var51;
                                    long var68 = 字梉;

                                    long var74 = (var66 / var68) + 1L;
                                    long var76 = 字梉;
                                    long var78 = var74 * var76;
                                    var51 += var78;
                                }
                            }

                            if (Long.compare(var51, var56) <= 0) {
                                return;
                            }

                            Object logger = LOGGER;

                            Object[] var84 = new Object[3];

                            String var86 = ((WardenChestState) var0).字梏;
                            var84[0] = var86;

                            Long var94 = (var51 - var11) / 1000L;
                            var84[1] = var94;

                            Long var102 = 字梉 / 1000L;
                            var84[2] = var102;
                            ((Logger) logger)
                                    .info(
                                            "Сундук {}: прогноз следующего открытия через {} с (цикл {} с)",
                                            var84);

                            MillisTimer.setTimestampMillisBody(
                                    ((WardenChestState) var0).openingTimer, var51);

                            ((WardenChestState) var0).字梟 = 0L;

                            ((WardenChestState) var0).字梒 = false;

                            ((WardenChestState) var0).字梕 = true;

                            int openingCycle = ((WardenChestState) var0).openingCycle + 1;
                            ((WardenChestState) var0).openingCycle = openingCycle;
                            WardenChestStatus status = WardenChestStatus.waiting;
                            ((WardenChestState) var0).status = status;
                        }
                    }
                }
            }
        }

        if ($vm$5a2ade03d3be8e9c(var0)) {
            float secondsUntilOpeningResult = secondsUntilOpeningBody(var0);

            if ($vm$6688aafdb46cc4d7(var0)) {
                long var117 = ((WardenChestState) var0).字梟;
                ((WardenChestState) var0).字梙 = var117;
                $vm$611db34656f4860b(var0);
            } else {
                int var120 =
                        secondsUntilOpeningResult != 0.0F
                                ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F)
                                        ? Float.compare(secondsUntilOpeningResult, 0.0F)
                                        : 1)
                                : 0;
                WardenChestStatus status2;
                if (var120 <= 0) {
                    status2 = WardenChestStatus.ready;
                } else {
                    status2 = WardenChestStatus.waiting;
                }

                ((WardenChestState) var0).status = status2;
            }
        }
    }

    public static boolean $vm$6225e2b41f341d0d(Object var0) {
        if (!$vm$5a2ade03d3be8e9c(var0)) return false;
        float secondsUntilOpeningResult = secondsUntilOpeningBody(var0);
        int var14 =
                secondsUntilOpeningResult != 0.0F
                        ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F)
                                ? Float.compare(secondsUntilOpeningResult, 0.0F)
                                : -1)
                        : 0;
        return var14 > 0;
    }

    public static boolean $vm$da4cbb0d38ae0a94(Object var0) {
        if (!(((WardenChestState) var0).字梑 != null)) return false;
        if (!(!WardenTimerLabel.openedBody(((WardenChestState) var0).字梑))) return false;
        if (!(WardenTimerLabel.secondsBody(((WardenChestState) var0).字梑) > 20)) return false;
        if (!(!MillisTimer.hasElapsedBody(((WardenChestState) var0).字梌, 1500L))) return false;
        float secondsUntilOpeningResult = secondsUntilOpeningBody(var0);
        int var23 =
                secondsUntilOpeningResult != 0.0F
                        ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F)
                                ? Float.compare(secondsUntilOpeningResult, 0.0F)
                                : 1)
                        : 0;
        return var23 <= 0;
    }

    public static long $vm$4d8f370254fd833b(Object var0, long var1, long var3) {
        if (Long.compare(var1, 30000L) >= 0) {
            if (Long.compare(var1, 7200000L) <= 0) {
                if (((List) var0).size() == 9) {
                    ((List) var0).removeFirst();
                }

                Long var27 = var1;
                ((List) var0).add(var27);
                ClassInitialization.ensureInitialized(ArrayList.class);
                ArrayList var28 = new ArrayList((Collection) var0);

                var28.sort((Comparator) ((Object) null));

                int var33 = var28.size() / 2;
                Object var34 = var28.get(var33);

                return (Long) var34;
            }
        }

        return var3;
    }

    public static boolean $vm$6688aafdb46cc4d7(Object var0) {
        if (!(Long.compare(((WardenChestState) var0).字梟, 0L) != 0)) return false;
        long var16 = System.currentTimeMillis();
        long var18 = ((WardenChestState) var0).字梟;
        return Long.compare(var16, var18) >= 0;
    }
}
