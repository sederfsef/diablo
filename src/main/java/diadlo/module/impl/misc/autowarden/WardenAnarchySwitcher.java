package diadlo.module.impl.misc.autowarden;
import diadlo.module.impl.combat.nightix.rotation.AnarchyServerContext;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class WardenAnarchySwitcher {
    public final MillisTimer 字浆;
    private final MillisTimer 字浇;
    private Object 字浈;
    private Object 字浉;
    private int targetAnarchy;
    private long generation;
    private boolean 字浌;
    private long 字浍;
    private long 字济;
    private WardenAnarchySwitcher.Detour detour;
    private int 字浐;
    private int 字浑;
    private long 字浒;
    private long 字浓;
    private final Set 字浔;
    private List allowedAnarchies;

    public WardenAnarchySwitcher() {
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字浆 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字浇 = new MillisTimer();

        this.字浍 = 150L;

        this.字济 = 900L;

        this.detour = WardenAnarchySwitcher.Detour.none;
        ClassInitialization.ensureInitialized(HashSet.class);

        this.字浔 = new HashSet();
        List allowedAnarchies = List.of();
        this.allowedAnarchies = allowedAnarchies;
    }

    public void 方忡(MinecraftClient var1) {
        $vm$85cb95cc4c2ef8fc(this, var1);
    }

    public void request(int anarchy) {
        requestBody(this, anarchy);
    }

    public void 方忤(int var1) {
        $vm$0eedc252ba324e81(this, var1);
    }

    public void cancel() {
        cancelBody(this);
    }

    public boolean isSwitching() {
        return isSwitchingBody(this);
    }

    public void tick(MinecraftClient var1) {
        tickBody(this, var1);
    }

    public void setAllowedAnarchies(List anarchies) {
        setAllowedAnarchiesBody(this, anarchies);
    }

    public int 方忞(String var1) {
        return $vm$80d26c670ad94f22(this, var1);
    }

    // $VF: synthetic method
    private void lambda$tick$3() {
        $vm$c4323e9f7b061383(this);
    }

    // $VF: synthetic method
    private boolean lambda$tick$2(long var1, int var3, MinecraftClient var4, ClientWorld var5) {
        return $vm$6fa92d3b4bdc05f3(this, var1, var3, var4, var5);
    }

    // $VF: synthetic method
    private void lambda$tick$1() {
        $vm$2fa0f896c47581b1(this);
    }

    // $VF: synthetic method
    private boolean lambda$tick$0(long var1, int var3, MinecraftClient var4, ClientWorld var5) {
        return $vm$9cd12be816e913a3(this, var1, var3, var4, var5);
    }

    // $VF: synthetic method
    private static BooleanSupplier 隝鋧豶(
            WardenAnarchySwitcher var0, long var1, int var3, MinecraftClient var4, ClientWorld var5) {
        return $vm$lambdaFactory$564(var0, var1, var3, var4, var5);
    }

    // $VF: synthetic method
    private static Runnable 玄詆荱(WardenAnarchySwitcher var0) {
        return $vm$lambdaFactory$565(var0);
    }

    // $VF: synthetic method
    private static BooleanSupplier 腭蠂澼(
            WardenAnarchySwitcher var0, long var1, int var3, MinecraftClient var4, ClientWorld var5) {
        return $vm$lambdaFactory$566(var0, var1, var3, var4, var5);
    }

    // $VF: synthetic method
    private static Runnable 椅鬶嘋(WardenAnarchySwitcher var0) {
        return $vm$lambdaFactory$567(var0);
    }

    public static void cancelBody(Object instance) {
        $vm$741faf1f7393f45f(instance);

        ((WardenAnarchySwitcher) instance).targetAnarchy = 0;

        long generation = ((WardenAnarchySwitcher) instance).generation + 1L;
        ((WardenAnarchySwitcher) instance).generation = generation;

        ((WardenAnarchySwitcher) instance).字浌 = false;
    }

    public static boolean $vm$9cd12be816e913a3(
            Object var0, long var1, int var3, Object var4, Object var5) {
        if (!(Long.compare(((WardenAnarchySwitcher) var0).generation, var1) == 0)) return false;
        WardenAnarchySwitcher.Detour detour = ((WardenAnarchySwitcher) var0).detour;
        WardenAnarchySwitcher.Detour other = WardenAnarchySwitcher.Detour.other;
        if (!(detour == other)) return false;
        if (!(((WardenAnarchySwitcher) var0).字浐 == var3)) return false;
        return ((MinecraftClient) var4).world == var5;
    }

    public static void $vm$2fa0f896c47581b1(Object var0) {
        ((WardenAnarchySwitcher) var0).字浌 = true;
    }

    public static boolean $vm$6fa92d3b4bdc05f3(
            Object var0, long var1, int var3, Object var4, Object var5) {
        return (Long.compare(((WardenAnarchySwitcher) var0).generation, var1) == 0)
                && (((WardenAnarchySwitcher) var0).targetAnarchy == var3)
                && (((MinecraftClient) var4).world == var5);
    }

    public static void $vm$c4323e9f7b061383(Object var0) {
        ((WardenAnarchySwitcher) var0).字浌 = true;
    }

    public static int $vm$80d26c670ad94f22(Object var0, Object var1) {
        String var13 = ((String) var1).strip();
        Locale root = Locale.ROOT;
        String var15 = var13.toLowerCase(root);

        if (((WardenAnarchySwitcher) var0).targetAnarchy != 0) {
            if ($vm$4b14f2811664cf14(var15)) {
                long var18 = System.currentTimeMillis();
                WardenAnarchySwitcher.Detour detour = ((WardenAnarchySwitcher) var0).detour;
                WardenAnarchySwitcher.Detour other = WardenAnarchySwitcher.Detour.other;
                if (detour == other) {
                    int var23 = $vm$51650dd456d12b78(var0);
                    ((WardenAnarchySwitcher) var0).字浐 = var23;

                    long var28 = $vm$784f2283a1e10da2(1000L, 2000L);
                    long var30 = var18 + var28;
                    ((WardenAnarchySwitcher) var0).字浓 = var30;
                } else {
                    label27:
                    {
                        WardenAnarchySwitcher.Detour detour2 =
                                ((WardenAnarchySwitcher) var0).detour;
                        WardenAnarchySwitcher.Detour none = WardenAnarchySwitcher.Detour.none;
                        if (detour2 == none) {
                            if (((WardenAnarchySwitcher) var0).字浑 > 0) {
                                long var35 = ((WardenAnarchySwitcher) var0).字浒;

                                if (Long.compare(var18 - var35, 60000L) < 0) {
                                    WardenAnarchySwitcher.Detour detour3 =
                                            WardenAnarchySwitcher.Detour.other;
                                    ((WardenAnarchySwitcher) var0).detour = detour3;

                                    ((WardenAnarchySwitcher) var0).字浑 = 0;
                                    int var45 = $vm$51650dd456d12b78(var0);
                                    ((WardenAnarchySwitcher) var0).字浐 = var45;

                                    long var50 = $vm$784f2283a1e10da2(1000L, 2000L);
                                    long var52 = var18 + var50;
                                    ((WardenAnarchySwitcher) var0).字浓 = var52;
                                    break label27;
                                }
                            }
                        }

                        WardenAnarchySwitcher.Detour detour4 =
                                ((WardenAnarchySwitcher) var0).detour;
                        WardenAnarchySwitcher.Detour none2 = WardenAnarchySwitcher.Detour.none;
                        if (detour4 == none2) {
                            ((WardenAnarchySwitcher) var0).字浑 = 1;
                            ((WardenAnarchySwitcher) var0).字浒 = var18;

                            long var59 = var18 + 5000L;
                            ((WardenAnarchySwitcher) var0).字浓 = var59;
                        }
                    }
                }

                ((WardenAnarchySwitcher) var0).字浌 = false;
                MillisTimer var62 = ((WardenAnarchySwitcher) var0).字浇;
                long var63 = ((WardenAnarchySwitcher) var0).字济;
                MillisTimer.setElapsedMillisBody(var62, var63);
                return 0;
            }
        }

        if (((WardenAnarchySwitcher) var0).targetAnarchy != 0) {
            if (((WardenAnarchySwitcher) var0).字浌) {
                if (!var15.contains("[⚠] данной команды не существует!")) {
                    if (!var15.equals("данной анархии не существует")) {
                        if (!var15.equals("данной анархии не существует!")) {
                            return 0;
                        }
                    }
                }

                int targetAnarchy = ((WardenAnarchySwitcher) var0).targetAnarchy;
                cancelBody(var0);
                return targetAnarchy;
            }
        }

        return 0;
    }

    public static boolean isSwitchingBody(Object instance) {
        int targetAnarchy = ((WardenAnarchySwitcher) instance).targetAnarchy;
        boolean var12;
        var12 = targetAnarchy != 0;

        return var12;
    }

    public static void $vm$85cb95cc4c2ef8fc(Object var0, Object var1) {
        Object var13 = ((WardenAnarchySwitcher) var0).字浈;
        ClientPlayerEntity player = ((MinecraftClient) var1).player;
        if (var13 == player) {
            Object var15 = ((WardenAnarchySwitcher) var0).字浉;
            ClientWorld level = ((MinecraftClient) var1).world;
            if (var15 == level) {
                return;
            }
        }

        ClientPlayerEntity player2 = ((MinecraftClient) var1).player;
        ((WardenAnarchySwitcher) var0).字浈 = player2;
        ClientWorld level2 = ((MinecraftClient) var1).world;
        ((WardenAnarchySwitcher) var0).字浉 = level2;

        ((WardenAnarchySwitcher) var0).字浌 = false;

        MillisTimer.resetBody(((WardenAnarchySwitcher) var0).字浆);
    }

    public static void requestBody(Object instance, int anarchy) {
        if (((WardenAnarchySwitcher) instance).targetAnarchy != anarchy) {
            $vm$741faf1f7393f45f(instance);
            ((WardenAnarchySwitcher) instance).targetAnarchy = anarchy;

            long generation = ((WardenAnarchySwitcher) instance).generation + 1L;
            ((WardenAnarchySwitcher) instance).generation = generation;

            ((WardenAnarchySwitcher) instance).字浌 = false;
            MillisTimer var22 = ((WardenAnarchySwitcher) instance).字浇;
            long var23 = ((WardenAnarchySwitcher) instance).字济;
            MillisTimer.setElapsedMillisBody(var22, var23);
        }
    }

    public static void $vm$0eedc252ba324e81(Object var0, int var1) {
        requestBody(var0, var1);
        MillisTimer var13 = ((WardenAnarchySwitcher) var0).字浇;
        long var14 = ((WardenAnarchySwitcher) var0).字济;
        MillisTimer.setElapsedMillisBody(var13, var14);
    }

    public static void setAllowedAnarchiesBody(Object instance, Object anarchies) {
        ((WardenAnarchySwitcher) instance).allowedAnarchies = (List) anarchies;
    }

    public static void tickBody(Object instance, Object var1) {
        if (((MinecraftClient) var1).player != null) {
            if (AnarchyServerContext.isFuntime()) {
                int var15 = AnarchyServerContext.anarchy();

                if (((WardenAnarchySwitcher) instance).targetAnarchy == 0) {
                    return;
                }

                int targetAnarchy = ((WardenAnarchySwitcher) instance).targetAnarchy;
                if (var15 == targetAnarchy) {
                    cancelBody(instance);
                    return;
                }

                MillisTimer var18 = ((WardenAnarchySwitcher) instance).字浆;
                long var19 = ((WardenAnarchySwitcher) instance).字浍;

                if (!MillisTimer.hasElapsedBody(var18, var19)) {
                    return;
                }

                long var22 = System.currentTimeMillis();
                long var24 = ((WardenAnarchySwitcher) instance).字浓;

                if (Long.compare(var22, var24) < 0) {
                    return;
                }

                WardenAnarchySwitcher.Detour detour = ((WardenAnarchySwitcher) instance).detour;
                WardenAnarchySwitcher.Detour other = WardenAnarchySwitcher.Detour.other;
                if (detour == other) {
                    int var29 = ((WardenAnarchySwitcher) instance).字浐;
                    if (var15 == var29) {
                        WardenAnarchySwitcher.Detour detour2 = WardenAnarchySwitcher.Detour.hub;
                        ((WardenAnarchySwitcher) instance).detour = detour2;

                        long var35 = $vm$784f2283a1e10da2(1000L, 2000L);
                        long var37 = var22 + var35;
                        ((WardenAnarchySwitcher) instance).字浓 = var37;

                        MillisTimer.setElapsedMillisBody(
                                ((WardenAnarchySwitcher) instance).字浇, 2000L);
                        return;
                    }

                    MillisTimer var42 = ((WardenAnarchySwitcher) instance).字浇;
                    long var43 = ((WardenAnarchySwitcher) instance).字济;

                    if (!MillisTimer.pollBody(var42, var43)) {
                        if (var15 != -1) {
                            return;
                        }

                        MillisTimer var47 = ((WardenAnarchySwitcher) instance).字浇;

                        long var52 = ((WardenAnarchySwitcher) instance).字济 / 2L;

                        if (!MillisTimer.pollBody(var47, var52)) {
                            return;
                        }
                    }

                    int var55 = ((WardenAnarchySwitcher) instance).字浐;
                    long generation = ((WardenAnarchySwitcher) instance).generation;
                    ClientWorld level = ((MinecraftClient) var1).world;

                    String var60 = Concatenation.join("an", var55);
                    BooleanSupplier var62 =
                            隝鋧豶(
                                    (WardenAnarchySwitcher) instance,
                                    generation,
                                    var55,
                                    (MinecraftClient) var1,
                                    level);
                    Runnable var63 = 玄詆荱((WardenAnarchySwitcher) instance);
                    WardenCommandSender.send((MinecraftClient) var1, var60, var62, var63);

                    ContainerClickPackets.closeContainer(((MinecraftClient) var1).player, (byte) 0);
                    return;
                }

                WardenAnarchySwitcher.Detour detour3 = ((WardenAnarchySwitcher) instance).detour;
                WardenAnarchySwitcher.Detour hub = WardenAnarchySwitcher.Detour.hub;
                if (detour3 == hub) {
                    if (var15 != -1) {
                        if (MillisTimer.pollBody(((WardenAnarchySwitcher) instance).字浇, 2000L)) {
                            WardenCommandSender.send((MinecraftClient) var1, "hub");

                            ContainerClickPackets.closeContainer(
                                    ((MinecraftClient) var1).player, (byte) 0);
                        }

                        return;
                    }

                    WardenAnarchySwitcher.Detour detour4 = WardenAnarchySwitcher.Detour.none;
                    ((WardenAnarchySwitcher) instance).detour = detour4;

                    ((WardenAnarchySwitcher) instance).字浔.clear();
                    MillisTimer var78 = ((WardenAnarchySwitcher) instance).字浇;
                    long var79 = ((WardenAnarchySwitcher) instance).字济;
                    MillisTimer.setElapsedMillisBody(var78, var79);
                }

                MillisTimer var81 = ((WardenAnarchySwitcher) instance).字浇;
                long var82 = ((WardenAnarchySwitcher) instance).字济;

                if (!MillisTimer.pollBody(var81, var82)) {
                    if (var15 != -1) {
                        return;
                    }

                    MillisTimer var86 = ((WardenAnarchySwitcher) instance).字浇;

                    long var91 = ((WardenAnarchySwitcher) instance).字济 / 2L;

                    if (!MillisTimer.pollBody(var86, var91)) {
                        return;
                    }
                }

                int targetAnarchy2 = ((WardenAnarchySwitcher) instance).targetAnarchy;
                long generation2 = ((WardenAnarchySwitcher) instance).generation;
                ClientWorld level2 = ((MinecraftClient) var1).world;

                String var99 = Concatenation.join("an", targetAnarchy2);
                BooleanSupplier var101 =
                        腭蠂澼(
                                (WardenAnarchySwitcher) instance,
                                generation2,
                                targetAnarchy2,
                                (MinecraftClient) var1,
                                level2);
                Runnable var102 = 椅鬶嘋((WardenAnarchySwitcher) instance);
                WardenCommandSender.send((MinecraftClient) var1, var99, var101, var102);

                ContainerClickPackets.closeContainer(((MinecraftClient) var1).player, (byte) 0);
                return;
            }
        }
    }

    public static boolean $vm$4b14f2811664cf14(Object var0) {
        if (!((String) var0).contains("кикнут")) return false;
        if (((String) var0).contains("при подключении")) {
            return true;
        }
        return ((String) var0).contains("привяжите");
    }

    public static int $vm$51650dd456d12b78(Object var0) {
        Object var10 = var0;
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var11 = new ArrayList();

        Iterator var13 = WardenAnarchyPresets.ANARCHIES.iterator();

        while (true) {
            if (!var13.hasNext()) {
                if (var11.isEmpty()) {
                    ((WardenAnarchySwitcher) var10).字浔.clear();

                    Iterator var29 = WardenAnarchyPresets.ANARCHIES.iterator();

                    while (true) {
                        if (!var29.hasNext()) {
                            break;
                        }

                        Object var31 = var29.next();

                        int var33 = (Integer) var31;
                        int targetAnarchy = ((WardenAnarchySwitcher) var10).targetAnarchy;
                        if (var33 != targetAnarchy) {
                            Integer var35 = var33;
                            var11.add(var35);
                        }
                    }
                }

                ThreadLocalRandom var36 = ThreadLocalRandom.current();
                int var38 = var11.size();
                int var39 = var36.nextInt(var38);
                Object var40 = var11.get(var39);

                int var42 = (Integer) var40;
                Set var43 = ((WardenAnarchySwitcher) var10).字浔;
                Integer var44 = var42;
                var43.add(var44);
                return var42;
            }

            Object var15 = var13.next();

            int var17 = (Integer) var15;
            int targetAnarchy2 = ((WardenAnarchySwitcher) var10).targetAnarchy;
            if (var17 != targetAnarchy2) {
                List allowedAnarchies = ((WardenAnarchySwitcher) var10).allowedAnarchies;
                Integer var20 = var17;

                if (!allowedAnarchies.contains(var20)) {
                    Set var22 = ((WardenAnarchySwitcher) var10).字浔;
                    Integer var23 = var17;

                    if (!var22.contains(var23)) {
                        Integer var25 = var17;
                        var11.add(var25);
                    }
                }
            }
        }
    }

    public static void $vm$741faf1f7393f45f(Object var0) {
        WardenAnarchySwitcher.Detour detour = WardenAnarchySwitcher.Detour.none;
        ((WardenAnarchySwitcher) var0).detour = detour;

        ((WardenAnarchySwitcher) var0).字浐 = 0;

        ((WardenAnarchySwitcher) var0).字浔.clear();

        ((WardenAnarchySwitcher) var0).字浑 = 0;

        ((WardenAnarchySwitcher) var0).字浓 = 0L;
    }

    public static long $vm$784f2283a1e10da2(long var0, long var2) {
        ThreadLocalRandom var17 = ThreadLocalRandom.current();

        long var20 = var2 + 1L;
        return var17.nextLong(var0, var20);
    }

    public static BooleanSupplier $vm$lambdaFactory$564(
            WardenAnarchySwitcher var0, long var1, int var3, MinecraftClient var4, ClientWorld var5) {
        return new WardenAnarchySwitcher.RecoveredLambda564(var0, var1, var3, var4, var5);
    }

    public static Runnable $vm$lambdaFactory$565(WardenAnarchySwitcher var0) {
        return new WardenAnarchySwitcher.RecoveredLambda565(var0);
    }

    public static BooleanSupplier $vm$lambdaFactory$566(
            WardenAnarchySwitcher var0, long var1, int var3, MinecraftClient var4, ClientWorld var5) {
        return new WardenAnarchySwitcher.RecoveredLambda566(var0, var1, var3, var4, var5);
    }

    public static Runnable $vm$lambdaFactory$567(WardenAnarchySwitcher var0) {
        return new WardenAnarchySwitcher.RecoveredLambda567(var0);
    }

    public static boolean $vm$access$954(
            WardenAnarchySwitcher var0, long var1, int var3, MinecraftClient var4, ClientWorld var5) {
        return var0.lambda$tick$0(var1, var3, var4, var5);
    }

    public static void $vm$access$955(WardenAnarchySwitcher var0) {
        var0.lambda$tick$1();
    }

    public static boolean $vm$access$956(
            WardenAnarchySwitcher var0, long var1, int var3, MinecraftClient var4, ClientWorld var5) {
        return var0.lambda$tick$2(var1, var3, var4, var5);
    }

    public static void $vm$access$957(WardenAnarchySwitcher var0) {
        var0.lambda$tick$3();
    }

    public static enum Detour {
        none,
        other,
        hub;

        public static Object $vm$ceafee8630b8b686(Object var0) {
            Enum var12 = Enum.valueOf(WardenAnarchySwitcher.Detour.class, (String) var0);
            return (WardenAnarchySwitcher.Detour) var12;
        }

        public static Object $vm$a6f0b48f1ee26a66() {
            return (WardenAnarchySwitcher.Detour[]) ((Object) values().clone());
        }

        public static Object $vm$31fe4c4d1ea22e26() {
            WardenAnarchySwitcher.Detour[] var10 = new WardenAnarchySwitcher.Detour[3];

            WardenAnarchySwitcher.Detour none2 = none;
            var10[0] = none2;

            WardenAnarchySwitcher.Detour other2 = other;
            var10[1] = other2;

            WardenAnarchySwitcher.Detour hub2 = hub;
            var10[2] = hub2;
            return var10;
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda564 implements BooleanSupplier {
        private final WardenAnarchySwitcher capture0;
        private final long capture1;
        private final int capture2;
        private final MinecraftClient capture3;
        private final ClientWorld capture4;

        public RecoveredLambda564(
                WardenAnarchySwitcher var1, long var2, int var4, MinecraftClient var5, ClientWorld var6) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var4;
            this.capture3 = var5;
            this.capture4 = var6;
        }

        @Override
        public boolean getAsBoolean() {
            return WardenAnarchySwitcher.$vm$access$954(
                    this.capture0, this.capture1, this.capture2, this.capture3, this.capture4);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda565 implements Runnable {
        private final WardenAnarchySwitcher capture0;

        public RecoveredLambda565(WardenAnarchySwitcher var1) {
            this.capture0 = var1;
        }

        @Override
        public void run() {
            WardenAnarchySwitcher.$vm$access$955(this.capture0);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda566 implements BooleanSupplier {
        private final WardenAnarchySwitcher capture0;
        private final long capture1;
        private final int capture2;
        private final MinecraftClient capture3;
        private final ClientWorld capture4;

        public RecoveredLambda566(
                WardenAnarchySwitcher var1, long var2, int var4, MinecraftClient var5, ClientWorld var6) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var4;
            this.capture3 = var5;
            this.capture4 = var6;
        }

        @Override
        public boolean getAsBoolean() {
            return WardenAnarchySwitcher.$vm$access$956(
                    this.capture0, this.capture1, this.capture2, this.capture3, this.capture4);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda567 implements Runnable {
        private final WardenAnarchySwitcher capture0;

        public RecoveredLambda567(WardenAnarchySwitcher var1) {
            this.capture0 = var1;
        }

        @Override
        public void run() {
            WardenAnarchySwitcher.$vm$access$957(this.capture0);
        }
    }
}
