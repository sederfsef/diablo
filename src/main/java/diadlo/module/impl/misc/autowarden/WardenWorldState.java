package diadlo.module.impl.misc.autowarden;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class WardenWorldState {
    public final Map homesByAnarchy;
    public final Map chestsByAnarchy;
    public final Box 字榀;
    public int 字榁;
    private final Map 字概;
    private Runnable homeChangeListener;

    public WardenWorldState() {
        ClassInitialization.ensureInitialized(HashMap.class);

        this.homesByAnarchy = new HashMap();
        ClassInitialization.ensureInitialized(HashMap.class);

        this.chestsByAnarchy = new HashMap();
        ClassInitialization.ensureInitialized(Box.class);
        double var12 = -2079.5;
        double var14 = -90.0;
        double var16 = -2079.5;
        double var18 = -1918.5;

        double var22 = -1918.5;

        this.字榀 = new Box(var12, var14, var16, var18, 11.0, var22);
        ClassInitialization.ensureInitialized(HashMap.class);

        this.字概 = new HashMap();

        this.homeChangeListener = 凮骀鋰();
    }

    public List homes(int var1) {
        return (List) homesBody(this, var1);
    }

    public Map chests(int var1) {
        return (Map) chestsBody(this, var1);
    }

    public void observe_block(int var1, BlockPos var2, BlockState var3, boolean var4) {
        observe_blockBody(this, var1, var2, var3, var4);
    }

    public void register_routes(int var1) {
        register_routesBody(this, var1);
    }

    public int timer_count(int var1) {
        return timer_countBody(this, var1);
    }

    public double next_opening_seconds(int var1) {
        return next_opening_secondsBody(this, var1);
    }

    public void 方峾(int var1, Vec3d var2, int var3, boolean var4, boolean var5) {
        $vm$b1ed6772bd0de8e1(this, var1, var2, var3, var4, var5);
    }

    public void setHomeChangeListener(Runnable listener) {
        setHomeChangeListenerBody(this, listener);
    }

    public void register_home(WardenHome var1) {
        register_homeBody(this, var1);
    }

    public void 方峼() {
        $vm$512adaed905b3d21(this);
    }

    public void observe_command(String var1, Vec3d var2, int var3) {
        observe_commandBody(this, var1, var2, var3);
    }

    public void observe_home_message(String var1, int var2) {
        observe_home_messageBody(this, var1, var2);
    }

    public void 方崇() {
        $vm$a62258cb820409a8(this);
    }

    // $VF: synthetic method
    private boolean lambda$observe_home_message$1(String var1, WardenHome var2) {
        return $vm$940cd2a3c7d1481a(this, var1, var2);
    }

    // $VF: synthetic method
    private static boolean lambda$observe_home_message$0(String var0, WardenHome var1) {
        return $vm$f7db112f0b322383(var0, var1);
    }

    // $VF: synthetic method
    private static boolean lambda$observe_command$0(String var0, WardenHome var1) {
        return $vm$57e68fb5cb264b12(var0, var1);
    }

    // $VF: synthetic method
    private static boolean lambda$register_home$0(WardenHome var0, WardenHome var1) {
        return $vm$7549ded0088fc49b(var0, var1);
    }

    // $VF: synthetic method
    private static double lambda$next_opening_seconds$0(WardenChestState var0) {
        return $vm$3ec73749be99bfaf(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$timer_count$0(WardenChestState var0) {
        return $vm$49c3ea2f43d23563(var0);
    }

    // $VF: synthetic method
    private static WardenChestState lambda$register_routes$0(Vec3d var0) {
        return (WardenChestState) $vm$5eb8688aa553a575(var0);
    }

    // $VF: synthetic method
    private static WardenChestState lambda$observe_block$0(Vec3d var0) {
        return (WardenChestState) $vm$0f11a3695d54df90(var0);
    }

    // $VF: synthetic method
    private static Map lambda$chests$0(Integer var0) {
        return (Map) $vm$2d45c0187173b33c(var0);
    }

    // $VF: synthetic method
    private static List lambda$homes$0(Integer var0) {
        return (List) $vm$2992ccf953aa1149(var0);
    }

    // $VF: synthetic method
    private static void lambda$new$0() {
        $vm$34b63b2a51270ac5();
    }

    // $VF: synthetic method
    private static Runnable 凮骀鋰() {
        return $vm$lambdaFactory$2045();
    }

    // $VF: synthetic method
    private static Function<Integer, List> 嫮豕蛃() {
        return $vm$lambdaFactory$2046();
    }

    // $VF: synthetic method
    private static Function<Integer, Map> 堸硶塏() {
        return $vm$lambdaFactory$2047();
    }

    // $VF: synthetic method
    private static Function<Vec3d, WardenChestState> 釆鐢矬() {
        return $vm$lambdaFactory$2048();
    }

    // $VF: synthetic method
    private static Function<Vec3d, WardenChestState> 猲尤獑() {
        return $vm$lambdaFactory$2049();
    }

    // $VF: synthetic method
    private static Predicate<WardenChestState> 檈釟萠() {
        return $vm$lambdaFactory$2050();
    }

    // $VF: synthetic method
    private static Predicate<WardenChestState> 韮礊轻() {
        return $vm$lambdaFactory$2051();
    }

    // $VF: synthetic method
    private static ToDoubleFunction 務墩警() {
        return $vm$lambdaFactory$2052();
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 鏈憨偻(WardenHome var0) {
        return $vm$lambdaFactory$2053(var0);
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 挧欅琫(String var0) {
        return $vm$lambdaFactory$2054(var0);
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 癌媎忱(String var0) {
        return $vm$lambdaFactory$2055(var0);
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 鞑腭垔(WardenWorldState var0, String var1) {
        return $vm$lambdaFactory$2056(var0, var1);
    }

    // $VF: synthetic method
    private static Predicate<MillisTimer> 胡猆慆() {
        return $vm$lambdaFactory$2057();
    }

    // $VF: synthetic method
    private static Consumer<WardenChestState> 篭儞镤() {
        return $vm$lambdaFactory$2058();
    }

    public static Object chestsBody(Object instance, int var1) {
        Map chestsByAnarchy = ((WardenWorldState) instance).chestsByAnarchy;
        Integer var14 = var1;
        Function var15 = 堸硶塏();
        Object var16 = chestsByAnarchy.computeIfAbsent(var14, var15);
        return (Map) var16;
    }

    public static Object $vm$2d45c0187173b33c(Object var0) {
        ClassInitialization.ensureInitialized(HashMap.class);
        return new HashMap();
    }

    public static Object $vm$2992ccf953aa1149(Object var0) {
        ClassInitialization.ensureInitialized(ArrayList.class);
        return new ArrayList();
    }

    public static void $vm$34b63b2a51270ac5() {}

    public static double $vm$3ec73749be99bfaf(Object var0) {
        double secondsUntilOpeningResult = WardenChestState.secondsUntilOpeningBody(var0);
        return Math.max(0.0, secondsUntilOpeningResult);
    }

    public static Object $vm$0f11a3695d54df90(Object var0) {
        ClassInitialization.ensureInitialized(WardenChestState.class);
        return new WardenChestState();
    }

    public static boolean $vm$57e68fb5cb264b12(Object var0, Object var1) {
        return ((String) WardenHome.nameBody(var1)).equals(var0);
    }

    public static boolean $vm$f7db112f0b322383(Object var0, Object var1) {
        return ((String) WardenHome.nameBody(var1)).equals(var0);
    }

    public static boolean $vm$940cd2a3c7d1481a(Object var0, Object var1, Object var2) {
        return $vm$47c5f2e9efc97b7a(var0, var2, var1);
    }

    public static boolean $vm$7549ded0088fc49b(Object var0, Object var1) {
        Object nameResult = WardenHome.nameBody(var1);
        Object nameResult2 = WardenHome.nameBody(var0);
        return ((String) nameResult).equals(nameResult2);
    }

    public static Object $vm$5eb8688aa553a575(Object var0) {
        ClassInitialization.ensureInitialized(WardenChestState.class);
        return new WardenChestState();
    }

    public static boolean $vm$49c3ea2f43d23563(Object var0) {
        return (!((WardenChestState) var0).字梐) && WardenChestState.$vm$48b2b933489e464b(var0);
    }

    public static void $vm$512adaed905b3d21(Object var0) {
        ((WardenWorldState) var0).字概.clear();
    }

    public static void $vm$b1ed6772bd0de8e1(
            Object var0, int var1, Object var2, int var3, boolean var4, boolean var5) {
        Object var22 = ((Map) chestsBody(var0, var1)).get(var2);
        WardenChestState var23 = (WardenChestState) var22;
        if (var23 != null) {
            if (WardenChestState.$vm$28c6d31dffafed7d(var23, var3, var4, var5)) {
                int var27 = ((WardenWorldState) var0).字榁 + 1;
                ((WardenWorldState) var0).字榁 = var27;
            }
        }
    }

    public static Object homesBody(Object instance, int var1) {
        Map homesByAnarchy = ((WardenWorldState) instance).homesByAnarchy;
        Integer var14 = var1;
        Function var15 = 嫮豕蛃();
        Object var16 = homesByAnarchy.computeIfAbsent(var14, var15);
        return (List) var16;
    }

    public static double next_opening_secondsBody(Object instance, int var1) {
        Stream var15 = ((Map) chestsBody(instance, var1)).values().stream();
        Predicate var16 = 韮礊轻();
        Stream var17 = var15.filter(var16);
        ToDoubleFunction var18 = 務墩警();

        OptionalDouble var20 = var17.mapToDouble(var18).min();
        double var21 = Double.longBitsToDouble(9221120237041090560L);
        return var20.orElse(var21);
    }

    public static void observe_blockBody(
            Object instance, int var1, Object var2, Object var3, boolean var4) {
        if (var1 > 100) {
            Vec3d var21 = Vec3d.ofCenter(((BlockPos) var2).up());

            if (WardenChestRoutes.find(var21) != null) {
                Block voidAir = Blocks.VOID_AIR;

                if (!((BlockState) var3).isOf(voidAir)) {
                    WardenChestState var28;
                    boolean var35;
                    label22:
                    {
                        Object chestsResult = chestsBody(instance, var1);
                        Function var26 = 釆鐢矬();
                        Object var27 = ((Map) chestsResult).computeIfAbsent(var21, var26);
                        var28 = (WardenChestState) var27;
                        Block chest = Blocks.CHEST;

                        if (!((BlockState) var3).isOf(chest)) {
                            Block trappedChest = Blocks.TRAPPED_CHEST;

                            if (!((BlockState) var3).isOf(trappedChest)) {
                                Block barrel = Blocks.BARREL;

                                if (!((BlockState) var3).isOf(barrel)) {
                                    var35 = false;
                                    break label22;
                                }
                            }
                        }

                        var35 = true;
                    }

                    String string = ((BlockState) var3).getBlock().getName().getString();
                    WardenChestState.$vm$7174d03cf645528d(var28, var35, string, var4);
                }
            }
        }
    }

    public static void observe_commandBody(Object instance, Object var1, Object var2, int var3) {
        try {
            String[] var18 = ((String) var1).split(" ");

            if (Array.getLength(var18) >= 2) {
                if (((String) ((Object) var18[0])).equals("sethome")) {
                    if (!((String) ((Object) var18[1])).isBlank()) {
                        Object var29 = var18[1];

                        Collection var31 = ((WardenWorldState) instance).字概.values();
                        Predicate var32 = 挧欅琫((String) var29);
                        var31.removeIf(var32);
                        ClassInitialization.ensureInitialized(MillisTimer.class);
                        MillisTimer millisTimer = new MillisTimer();

                        MillisTimer.setElapsedMillisBody(millisTimer, -15000L);
                        Map var36 = ((WardenWorldState) instance).字概;
                        ClassInitialization.ensureInitialized(WardenHome.class);
                        ClassInitialization.ensureInitialized(MillisTimer.class);
                        MillisTimer millisTimer2 = new MillisTimer();
                        WardenHome wardenHome =
                                new WardenHome((String) var29, (Vec3d) var2, var3, millisTimer2);
                        var36.put(millisTimer, wardenHome);
                        return;
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void observe_home_messageBody(Object instance, Object var1, int var2) {
        if (((String) var1).startsWith("[⚝] Точка дома ")) {
            if (((String) var1).endsWith(" удалена")) {
                String var22 =
                        ((String) var1).replace("[⚝] Точка дома ", "").replace(" удалена", "");

                if (!var22.isEmpty()) {
                    Object homesResult = homesBody(instance, var2);
                    Predicate var25 = 癌媎忱(var22);

                    if (((List) homesResult).removeIf(var25)) {
                        ((WardenWorldState) instance).homeChangeListener.run();
                    }
                }

                return;
            }
        }

        if (((String) var1).equals("⚡ Точка дома установлена.")) {
            if (!((WardenWorldState) instance).字概.isEmpty()) {
                Object var35 = ((WardenWorldState) instance).字概.values().iterator().next();

                Object nameResult = WardenHome.nameBody((WardenHome) var35);

                Collection var39 = ((WardenWorldState) instance).字概.values();
                Predicate var40 = 鞑腭垔((WardenWorldState) instance, (String) nameResult);
                var39.removeIf(var40);
                return;
            }
        }
    }

    public static void setHomeChangeListenerBody(Object instance, Object listener) {
        ((WardenWorldState) instance).homeChangeListener = (Runnable) listener;
    }

    public static void register_homeBody(Object instance, Object var1) {
        int anarchyResult = WardenHome.anarchyBody(var1);
        Object homesResult = homesBody(instance, anarchyResult);
        Predicate var15 = 鏈憨偻((WardenHome) var1);
        ((List) homesResult).removeIf(var15);
        ((List) homesResult).add(var1);

        ((WardenWorldState) instance).homeChangeListener.run();
    }

    public static void register_routesBody(Object instance, int var1) {
        int var11 = var1;
        Object chestsResult = chestsBody(instance, var1);

        Iterator var15 = WardenChestRoutes.ROUTES.iterator();

        while (true) {
            if (!var15.hasNext()) {
                return;
            }

            Object var17 = var15.next();
            WardenChestRoute var18 = (WardenChestRoute) var17;
            Object chestResult = WardenChestRoute.chestBody(var18);
            Function var20 = 猲尤獑();
            Object var21 = ((Map) chestsResult).computeIfAbsent(chestResult, var20);
            WardenChestState var22 = (WardenChestState) var21;

            int var28 = (int) Math.floor(((Vec3d) WardenChestRoute.chestBody(var18)).x);

            int var34 = (int) Math.floor(((Vec3d) WardenChestRoute.chestBody(var18)).y);

            int var40 = (int) Math.floor(((Vec3d) WardenChestRoute.chestBody(var18)).z);

            String var44 = Concatenation.join(var11, "@", var28, ",", var34, ",", var40);
            var22.字梏 = var44;
        }
    }

    public static void $vm$a62258cb820409a8(Object var0) {
        Set var12 = ((WardenWorldState) var0).字概.keySet();
        Predicate var13 = 胡猆慆();
        var12.removeIf(var13);

        Iterator var16 = ((WardenWorldState) var0).chestsByAnarchy.values().iterator();

        while (true) {
            if (!var16.hasNext()) {
                return;
            }

            Object var18 = var16.next();

            Collection var20 = ((Map) var18).values();
            Consumer var21 = 篭儞镤();
            var20.forEach(var21);
        }
    }

    public static int timer_countBody(Object instance, int var1) {
        Stream var15 = ((Map) chestsBody(instance, var1)).values().stream();
        Predicate var16 = 檈釟萠();

        return (int) var15.filter(var16).count();
    }

    public static boolean $vm$47c5f2e9efc97b7a(Object var0, Object var1, Object var2) {
        if (!((String) WardenHome.nameBody(var1)).equals(var2)) {
            return false;
        } else {
            register_homeBody(var0, var1);
            return true;
        }
    }

    public static Runnable $vm$lambdaFactory$2045() {
        return WardenWorldState.RecoveredLambda2045.INSTANCE;
    }

    public static Function<Integer, List> $vm$lambdaFactory$2046() {
        return WardenWorldState.RecoveredLambda2046.INSTANCE;
    }

    public static Function<Integer, Map> $vm$lambdaFactory$2047() {
        return WardenWorldState.RecoveredLambda2047.INSTANCE;
    }

    public static Function<Vec3d, WardenChestState> $vm$lambdaFactory$2048() {
        return WardenWorldState.RecoveredLambda2048.INSTANCE;
    }

    public static Function<Vec3d, WardenChestState> $vm$lambdaFactory$2049() {
        return WardenWorldState.RecoveredLambda2049.INSTANCE;
    }

    public static Predicate<WardenChestState> $vm$lambdaFactory$2050() {
        return WardenWorldState.RecoveredLambda2050.INSTANCE;
    }

    public static Predicate<WardenChestState> $vm$lambdaFactory$2051() {
        return WardenWorldState.RecoveredLambda2051.INSTANCE;
    }

    public static ToDoubleFunction $vm$lambdaFactory$2052() {
        return WardenWorldState.RecoveredLambda2052.INSTANCE;
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$2053(WardenHome var0) {
        return new WardenWorldState.RecoveredLambda2053(var0);
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$2054(String var0) {
        return new WardenWorldState.RecoveredLambda2054(var0);
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$2055(String var0) {
        return new WardenWorldState.RecoveredLambda2055(var0);
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$2056(WardenWorldState var0, String var1) {
        return new WardenWorldState.RecoveredLambda2056(var0, var1);
    }

    public static Predicate<MillisTimer> $vm$lambdaFactory$2057() {
        return WardenWorldState.RecoveredLambda2057.INSTANCE;
    }

    public static Consumer<WardenChestState> $vm$lambdaFactory$2058() {
        return WardenWorldState.RecoveredLambda2058.INSTANCE;
    }

    public static void $vm$access$2149() {
        lambda$new$0();
    }

    public static List $vm$access$2150(Integer var0) {
        return lambda$homes$0(var0);
    }

    public static Map $vm$access$2151(Integer var0) {
        return lambda$chests$0(var0);
    }

    public static WardenChestState $vm$access$2152(Vec3d var0) {
        return lambda$observe_block$0(var0);
    }

    public static WardenChestState $vm$access$2153(Vec3d var0) {
        return lambda$register_routes$0(var0);
    }

    public static boolean $vm$access$2154(WardenChestState var0) {
        return lambda$timer_count$0(var0);
    }

    public static double $vm$access$2155(WardenChestState var0) {
        return lambda$next_opening_seconds$0(var0);
    }

    public static boolean $vm$access$2156(WardenHome var0, WardenHome var1) {
        return lambda$register_home$0(var0, var1);
    }

    public static boolean $vm$access$2157(String var0, WardenHome var1) {
        return lambda$observe_command$0(var0, var1);
    }

    public static boolean $vm$access$2158(String var0, WardenHome var1) {
        return lambda$observe_home_message$0(var0, var1);
    }

    public static boolean $vm$access$2159(WardenWorldState var0, String var1, WardenHome var2) {
        return var0.lambda$observe_home_message$1(var1, var2);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2045 implements Runnable {
        public static final WardenWorldState.RecoveredLambda2045 INSTANCE =
                new WardenWorldState.RecoveredLambda2045();

        @Override
        public void run() {
            WardenWorldState.$vm$access$2149();
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2046 implements Function {
        public static final WardenWorldState.RecoveredLambda2046 INSTANCE =
                new WardenWorldState.RecoveredLambda2046();

        @Override
        public Object apply(Object var1) {
            return WardenWorldState.$vm$access$2150((Integer) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2047 implements Function {
        public static final WardenWorldState.RecoveredLambda2047 INSTANCE =
                new WardenWorldState.RecoveredLambda2047();

        @Override
        public Object apply(Object var1) {
            return WardenWorldState.$vm$access$2151((Integer) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2048 implements Function {
        public static final WardenWorldState.RecoveredLambda2048 INSTANCE =
                new WardenWorldState.RecoveredLambda2048();

        @Override
        public Object apply(Object var1) {
            return WardenWorldState.$vm$access$2152((Vec3d) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2049 implements Function {
        public static final WardenWorldState.RecoveredLambda2049 INSTANCE =
                new WardenWorldState.RecoveredLambda2049();

        @Override
        public Object apply(Object var1) {
            return WardenWorldState.$vm$access$2153((Vec3d) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2050 implements Predicate {
        public static final WardenWorldState.RecoveredLambda2050 INSTANCE =
                new WardenWorldState.RecoveredLambda2050();

        @Override
        public boolean test(Object var1) {
            return WardenWorldState.$vm$access$2154((WardenChestState) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2051 implements Predicate {
        public static final WardenWorldState.RecoveredLambda2051 INSTANCE =
                new WardenWorldState.RecoveredLambda2051();

        @Override
        public boolean test(Object var1) {
            return ((WardenChestState) var1).方居();
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2052 implements ToDoubleFunction {
        public static final WardenWorldState.RecoveredLambda2052 INSTANCE =
                new WardenWorldState.RecoveredLambda2052();

        @Override
        public double applyAsDouble(Object var1) {
            return WardenWorldState.$vm$access$2155((WardenChestState) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2053 implements Predicate {
        private final WardenHome capture0;

        public RecoveredLambda2053(WardenHome var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenWorldState.$vm$access$2156(this.capture0, (WardenHome) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2054 implements Predicate {
        private final String capture0;

        public RecoveredLambda2054(String var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenWorldState.$vm$access$2157(this.capture0, (WardenHome) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2055 implements Predicate {
        private final String capture0;

        public RecoveredLambda2055(String var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenWorldState.$vm$access$2158(this.capture0, (WardenHome) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2056 implements Predicate {
        private final WardenWorldState capture0;
        private final String capture1;

        public RecoveredLambda2056(WardenWorldState var1, String var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public boolean test(Object var1) {
            return WardenWorldState.$vm$access$2159(
                    this.capture0, this.capture1, (WardenHome) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2057 implements Predicate {
        public static final WardenWorldState.RecoveredLambda2057 INSTANCE =
                new WardenWorldState.RecoveredLambda2057();

        @Override
        public boolean test(Object var1) {
            return ((MillisTimer) var1).isDue();
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda2058 implements Consumer {
        public static final WardenWorldState.RecoveredLambda2058 INSTANCE =
                new WardenWorldState.RecoveredLambda2058();

        @Override
        public void accept(Object var1) {
            ((WardenChestState) var1).方屚();
        }
    }
}
