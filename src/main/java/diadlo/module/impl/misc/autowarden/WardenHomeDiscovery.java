package diadlo.module.impl.misc.autowarden;
import diadlo.module.impl.combat.nightix.rotation.AnarchyServerContext;

import com.mojang.brigadier.suggestion.Suggestion;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;

import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class WardenHomeDiscovery {
    private final WardenWorldState worldState;
    private final WardenAnarchySwitcher anarchySwitcher;
    private final Consumer onMessage;
    private final WardenHomeStore homeStore;
    private final Set 字椏;
    private final ArrayDeque 字椐;
    private final MillisTimer 字椑;
    private final MillisTimer 字椒;
    private int 字椓;
    private int 字椔;
    private boolean 字椕;
    private boolean 字椖;
    private Object 字椗;
    private Object 字椘;
    private Object 字椙;
    private String 字椚;

    public WardenHomeDiscovery(WardenWorldState var1, WardenAnarchySwitcher var2, Consumer var3) {
        ClassInitialization.ensureInitialized(WardenHomeStore.class);

        this.homeStore = new WardenHomeStore();
        ClassInitialization.ensureInitialized(HashSet.class);

        this.字椏 = new HashSet();
        ClassInitialization.ensureInitialized(ArrayDeque.class);

        this.字椐 = new ArrayDeque();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椑 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椒 = new MillisTimer();

        this.字椓 = -1;

        this.字椔 = -1;

        this.字椚 = "Чтение точек дома";
        this.worldState = var1;
        this.anarchySwitcher = var2;
        this.onMessage = var3;
    }

    public void 方岤(MinecraftClient var1) {
        $vm$3dbee25bbc2d2dff(this, var1);
    }

    public void cancel() {
        cancelBody(this);
    }

    public String status() {
        return (String) statusBody(this);
    }

    public boolean prepare(MinecraftClient var1, List var2) {
        return prepareBody(this, var1, var2);
    }

    public void suggestions(MinecraftClient var1, CommandSuggestionsS2CPacket var2) {
        suggestionsBody(this, var1, var2);
    }

    public boolean 方岥(int var1) {
        return $vm$55d9c475401da52b(this, var1);
    }

    public boolean 方岩(MinecraftClient var1) {
        return $vm$074e871c21043a89(this, var1);
    }

    // $VF: synthetic method
    private static boolean lambda$suggestions$0(String var0, WardenHome var1) {
        return $vm$9f32d350ad27d3b2(var0, var1);
    }

    // $VF: synthetic method
    private boolean lambda$prepare$1(Integer var1) {
        return $vm$7da6476f530fd8a0(this, var1);
    }

    // $VF: synthetic method
    private boolean lambda$prepare$0(Integer var1) {
        return $vm$dd46fb47541f893e(this, var1);
    }

    // $VF: synthetic method
    private static Predicate<Integer> 哣詷茫(WardenHomeDiscovery var0) {
        return $vm$lambdaFactory$1280(var0);
    }

    // $VF: synthetic method
    private static Predicate<Integer> 擟怜噪(WardenHomeDiscovery var0) {
        return $vm$lambdaFactory$1281(var0);
    }

    // $VF: synthetic method
    private static IntPredicate 碪濋牠() {
        return $vm$lambdaFactory$1282();
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 浉鉘竫(String var0) {
        return $vm$lambdaFactory$1283(var0);
    }

    public static void cancelBody(Object instance) {
        ((WardenHomeDiscovery) instance).字椓 = -1;

        ((WardenHomeDiscovery) instance).字椔 = -1;

        ((WardenHomeDiscovery) instance).字椕 = false;

        ((WardenHomeDiscovery) instance).字椖 = false;

        ((WardenHomeDiscovery) instance).字椗 = (Object) null;

        ((WardenHomeDiscovery) instance).字椘 = (Object) null;

        ((WardenHomeDiscovery) instance).字椐.clear();
    }

    public static boolean $vm$dd46fb47541f893e(Object var0, Object var1) {
        WardenWorldState worldState = ((WardenHomeDiscovery) var0).worldState;
        int var14 = (Integer) var1;

        return ((List) WardenWorldState.homesBody(worldState, var14)).isEmpty();
    }

    public static boolean $vm$7da6476f530fd8a0(Object var0, Object var1) {
        boolean var14 = ((WardenHomeDiscovery) var0).字椏.contains(var1);
        boolean var15;
        var15 = !var14;

        return var15;
    }

    public static boolean $vm$9f32d350ad27d3b2(Object var0, Object var1) {
        return ((String) WardenHome.nameBody(var1)).equals(var0);
    }

    public static Object statusBody(Object instance) {
        return ((WardenHomeDiscovery) instance).字椚;
    }

    public static void $vm$3dbee25bbc2d2dff(Object var0, Object var1) {
        cancelBody(var0);

        ((WardenHomeDiscovery) var0).字椏.clear();
        WardenHomeStore homeStore = ((WardenHomeDiscovery) var0).homeStore;
        WardenWorldState worldState = ((WardenHomeDiscovery) var0).worldState;
        WardenHomeStore.loadBody(homeStore, var1, worldState);
    }

    public static boolean $vm$55d9c475401da52b(Object var0, int var1) {
        int var13 = ((WardenHomeDiscovery) var0).字椔;
        return (var1 == var13)
                && (((WardenHomeDiscovery) var0).字椓 >= 0)
                && (((WardenHomeDiscovery) var0).字椗 == null)
                && ((WardenHomeDiscovery) var0).字椐.isEmpty();
    }

    public static boolean prepareBody(Object instance, Object var1, Object var2) {
        Object var12 = instance;
        WardenHomeStore homeStore = ((WardenHomeDiscovery) instance).homeStore;
        WardenWorldState worldState = ((WardenHomeDiscovery) instance).worldState;

        if (WardenHomeStore.loadBody(homeStore, var1, worldState)) {
            cancelBody(instance);

            ((WardenHomeDiscovery) instance).字椏.clear();
        }

        Set var19 = ((WardenHomeDiscovery) instance).字椏;
        Predicate var20 = 哣詷茫((WardenHomeDiscovery) instance);
        var19.removeIf(var20);
        Iterator var21 = ((List) var2).iterator();

        while (true) {
            if (!var21.hasNext()) {
                Stream var32 = ((List) var2).stream();
                Predicate var33 = 擟怜噪((WardenHomeDiscovery) var12);

                Object var37 = var32.filter(var33).findFirst().orElse((Object) null);
                Integer var38 = (Integer) var37;
                if (var38 == null) {
                    return true;
                } else {
                    int var40 = ((WardenHomeDiscovery) var12).字椔;
                    int var41 = var38;
                    if (var40 != var41) {
                        cancelBody(var12);
                        int var42 = var38;
                        ((WardenHomeDiscovery) var12).字椔 = var42;
                    }

                    int var43 = AnarchyServerContext.anarchy();
                    int var44 = ((WardenHomeDiscovery) var12).字椔;
                    if (var43 != var44) {
                        WardenAnarchySwitcher anarchySwitcher =
                                ((WardenHomeDiscovery) var12).anarchySwitcher;
                        int var46 = ((WardenHomeDiscovery) var12).字椔;
                        WardenAnarchySwitcher.requestBody(anarchySwitcher, var46);
                        int var48 = ((WardenHomeDiscovery) var12).字椔;

                        String var50 =
                                Concatenation.join("Загрузка домов: переход на анархию ", var48);
                        ((WardenHomeDiscovery) var12).字椚 = var50;
                        return false;
                    } else {
                        if (!MillisTimer.hasElapsedBody(
                                ((WardenHomeDiscovery) var12).anarchySwitcher.字浆, 500L)) {
                            return false;
                        } else {
                            if (((WardenHomeDiscovery) var12).字椓 >= 0) {
                                if (MillisTimer.hasElapsedBody(
                                        ((WardenHomeDiscovery) var12).字椑, 3000L)) {
                                    if (!((WardenHomeDiscovery) var12).字椖) {
                                        ((WardenHomeDiscovery) var12).字椖 = true;

                                        $vm$0f9cf4296f39bac1(var12, var1, "home ");
                                    } else {
                                        $vm$04c135f836a5b5d0(
                                                var12, "Сервер не ответил на запрос точек warden*");
                                    }
                                }

                                return false;
                            } else {
                                if (((WardenHomeDiscovery) var12).字椗 == null) {
                                    if (!((WardenHomeDiscovery) var12).字椐.isEmpty()) {
                                        Object var95 =
                                                ((WardenHomeDiscovery) var12).字椐.removeFirst();
                                        String var96 = (String) var95;
                                        ((WardenHomeDiscovery) var12).字椗 = var96;

                                        ((WardenHomeDiscovery) var12).字椘 = (Object) null;

                                        MillisTimer.resetBody(((WardenHomeDiscovery) var12).字椑);
                                        Object var99 = ((WardenHomeDiscovery) var12).字椗;

                                        String var101 = Concatenation.join("home ", var99);
                                        WardenCommandSender.send((MinecraftClient) var1, var101);
                                        Object var103 = ((WardenHomeDiscovery) var12).字椗;

                                        String var105 =
                                                Concatenation.join("Загрузка координат: ", var103);
                                        ((WardenHomeDiscovery) var12).字椚 = var105;
                                        return false;
                                    } else {
                                        if (!((WardenHomeDiscovery) var12).字椕) {
                                            $vm$0f9cf4296f39bac1(var12, var1, "home warden");
                                            return false;
                                        } else {
                                            WardenWorldState worldState2 =
                                                    ((WardenHomeDiscovery) var12).worldState;
                                            int var111 = ((WardenHomeDiscovery) var12).字椔;

                                            if (((List)
                                                            WardenWorldState.homesBody(
                                                                    worldState2, var111))
                                                    .isEmpty()) {
                                                int var115 = ((WardenHomeDiscovery) var12).字椔;

                                                String var117 =
                                                        Concatenation.join(
                                                                "Сервер не вернул точки warden* для анархии ",
                                                                var115);
                                                $vm$04c135f836a5b5d0(var12, var117);
                                                return false;
                                            } else {
                                                Set var119 = ((WardenHomeDiscovery) var12).字椏;

                                                Integer var121 = ((WardenHomeDiscovery) var12).字椔;
                                                var119.add(var121);
                                                return false;
                                            }
                                        }
                                    }
                                } else {
                                    if (((WardenHomeDiscovery) var12).字椘 != null) {
                                        if (MillisTimer.hasElapsedBody(
                                                ((WardenHomeDiscovery) var12).字椒, 150L)) {
                                            WardenWorldState worldState3 =
                                                    ((WardenHomeDiscovery) var12).worldState;
                                            ClassInitialization.ensureInitialized(WardenHome.class);
                                            Object var75 = ((WardenHomeDiscovery) var12).字椗;
                                            Object var76 = ((WardenHomeDiscovery) var12).字椘;
                                            int var77 = ((WardenHomeDiscovery) var12).字椔;
                                            ClassInitialization.ensureInitialized(
                                                    MillisTimer.class);
                                            MillisTimer millisTimer = new MillisTimer();
                                            WardenHome wardenHome =
                                                    new WardenHome(
                                                            (String) var75,
                                                            (Vec3d) var76,
                                                            var77,
                                                            millisTimer);
                                            WardenWorldState.register_homeBody(
                                                    worldState3, wardenHome);

                                            ((WardenHomeDiscovery) var12).字椗 = (Object) null;

                                            ((WardenHomeDiscovery) var12).字椘 = (Object) null;
                                            return false;
                                        }
                                    }

                                    if (MillisTimer.hasElapsedBody(
                                            ((WardenHomeDiscovery) var12).字椑, 15000L)) {
                                        Object var87 = ((WardenHomeDiscovery) var12).字椗;

                                        String var89 =
                                                Concatenation.join(
                                                        "Не получены координаты дома ", var87);
                                        $vm$04c135f836a5b5d0(var12, var89);
                                    }

                                    return false;
                                }
                            }
                        }
                    }
                }
            }

            Object var23 = var21.next();

            int var25 = (Integer) var23;
            int var26 = ((WardenHomeDiscovery) var12).字椔;
            if (var25 != var26) {
                if (!((List)
                                WardenWorldState.homesBody(
                                        ((WardenHomeDiscovery) var12).worldState, var25))
                        .isEmpty()) {
                    Set var30 = ((WardenHomeDiscovery) var12).字椏;
                    Integer var31 = var25;
                    var30.add(var31);
                }
            }
        }
    }

    public static void suggestionsBody(Object instance, Object var1, Object var2) {
        Object var12 = instance;

        if (((WardenHomeDiscovery) instance).字椓 >= 0) {
            int var16 = ((CommandSuggestionsS2CPacket) var2).id();
            int var17 = ((WardenHomeDiscovery) instance).字椓;
            if (var16 == var17) {
                int var18 = AnarchyServerContext.anarchy();
                int var19 = ((WardenHomeDiscovery) instance).字椔;
                if (var18 == var19) {
                    ((WardenHomeDiscovery) instance).字椓 = -1;
                    ClassInitialization.ensureInitialized(LinkedHashSet.class);
                    LinkedHashSet linkedHashSet = new LinkedHashSet();

                    Iterator var24 =
                            ((List)
                                            ((CommandSuggestionsS2CPacket) var2)
                                                    .getSuggestions()
                                                    .getList())
                                    .iterator();

                    while (true) {
                        if (!var24.hasNext()) {
                            if (linkedHashSet.isEmpty()) {
                                if (!((WardenHomeDiscovery) var12).字椖) {
                                    ((WardenHomeDiscovery) var12).字椖 = true;

                                    $vm$0f9cf4296f39bac1(var12, var1, "home ");
                                    return;
                                }
                            }

                            ((WardenHomeDiscovery) var12).字椕 = true;
                            Iterator var50 = linkedHashSet.iterator();

                            while (true) {
                                if (!var50.hasNext()) {
                                    return;
                                }

                                Object var52 = var50.next();
                                String var53 = (String) var52;
                                WardenWorldState worldState =
                                        ((WardenHomeDiscovery) var12).worldState;
                                int var55 = ((WardenHomeDiscovery) var12).字椔;

                                Stream var57 =
                                        ((List) WardenWorldState.homesBody(worldState, var55))
                                                .stream();
                                Predicate var58 = 浉鉘竫(var53);

                                if (var57.noneMatch(var58)) {
                                    ((WardenHomeDiscovery) var12).字椐.addLast(var53);
                                }
                            }
                        }

                        Object var26 = var24.next();
                        Suggestion var27 = (Suggestion) var26;
                        Object var28 = ((WardenHomeDiscovery) var12).字椙;

                        String var30 = Concatenation.join("/", var28);
                        String var31 = var27.apply(var30);

                        if (var31.startsWith("/home ")) {
                            int var35 = "/home ".length();

                            String var37 = var31.substring(var35).trim();
                            Locale root = Locale.ROOT;

                            if (var37.toLowerCase(root).startsWith("warden")) {
                                IntStream var42 = var37.chars();
                                IntPredicate var43 = 碪濋牠();

                                if (var42.noneMatch(var43)) {
                                    linkedHashSet.add(var37);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean $vm$074e871c21043a89(Object var0, Object var1) {
        int var13 = AnarchyServerContext.anarchy();

        if (((WardenHomeDiscovery) var0).字椗 != null) {
            if (var13 >= 0) {
                int var15 = ((WardenHomeDiscovery) var0).字椔;
                if (var13 != var15) {
                    return false;
                }
            }

            Vec3d var18 = ((MinecraftClient) var1).player.getEntityPos();
            ClassInitialization.ensureInitialized(Vec3d.class);

            Vec3d vec3 = new Vec3d(0.5, 90.0, 0.5);

            if (!var18.equals(vec3)) {
                ((WardenHomeDiscovery) var0).字椘 = var18;

                MillisTimer.resetBody(((WardenHomeDiscovery) var0).字椒);
            }

            return true;
        } else {
            return false;
        }
    }

    public static void $vm$04c135f836a5b5d0(Object var0, Object var1) {
        WardenWorldState worldState = ((WardenHomeDiscovery) var0).worldState;
        int var14 = ((WardenHomeDiscovery) var0).字椔;

        if (!((List) WardenWorldState.homesBody(worldState, var14)).isEmpty()) {
            Set var17 = ((WardenHomeDiscovery) var0).字椏;

            Integer var19 = ((WardenHomeDiscovery) var0).字椔;
            var17.add(var19);
            cancelBody(var0);
        } else {
            cancelBody(var0);

            ((WardenHomeDiscovery) var0).onMessage.accept(var1);
        }
    }

    public static void $vm$0f9cf4296f39bac1(Object var0, Object var1, Object var2) {
        Object var12 = var0;
        Object var13 = var1;
        Object var14 = var2;
        ((WardenHomeDiscovery) var0).字椙 = var2;
        int var15 = 1;

        while (true) {
            int var16 = ((String) var14).length();
            if (var15 > var16) {
                MillisTimer.resetBody(((WardenHomeDiscovery) var12).字椑);
                int var24 = ((WardenHomeDiscovery) var12).字椔;

                String var26 = Concatenation.join("Чтение точек warden*: анархия ", var24);
                ((WardenHomeDiscovery) var12).字椚 = var26;
                return;
            }

            ClientPlayNetworkHandler connection = ((MinecraftClient) var13).player.networkHandler;

            String var20 = ((String) var14).substring((byte) 0, var15);
            int var21 = CommandSuggestionRequests.sendWithId(connection, var20);
            ((WardenHomeDiscovery) var12).字椓 = var21;
            var15++;
        }
    }

    public static Predicate<Integer> $vm$lambdaFactory$1280(WardenHomeDiscovery var0) {
        return new WardenHomeDiscovery.RecoveredLambda1280(var0);
    }

    public static Predicate<Integer> $vm$lambdaFactory$1281(WardenHomeDiscovery var0) {
        return new WardenHomeDiscovery.RecoveredLambda1281(var0);
    }

    public static IntPredicate $vm$lambdaFactory$1282() {
        return WardenHomeDiscovery.RecoveredLambda1282.INSTANCE;
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$1283(String var0) {
        return new WardenHomeDiscovery.RecoveredLambda1283(var0);
    }

    public static boolean $vm$access$1523(WardenHomeDiscovery var0, Integer var1) {
        return var0.lambda$prepare$0(var1);
    }

    public static boolean $vm$access$1524(WardenHomeDiscovery var0, Integer var1) {
        return var0.lambda$prepare$1(var1);
    }

    public static boolean $vm$access$1525(String var0, WardenHome var1) {
        return lambda$suggestions$0(var0, var1);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1280 implements Predicate {
        private final WardenHomeDiscovery capture0;

        public RecoveredLambda1280(WardenHomeDiscovery var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenHomeDiscovery.$vm$access$1523(this.capture0, (Integer) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1281 implements Predicate {
        private final WardenHomeDiscovery capture0;

        public RecoveredLambda1281(WardenHomeDiscovery var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenHomeDiscovery.$vm$access$1524(this.capture0, (Integer) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1282 implements IntPredicate {
        public static final WardenHomeDiscovery.RecoveredLambda1282 INSTANCE =
                new WardenHomeDiscovery.RecoveredLambda1282();

        @Override
        public boolean test(int var1) {
            return Character.isWhitespace(var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1283 implements Predicate {
        private final String capture0;

        public RecoveredLambda1283(String var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenHomeDiscovery.$vm$access$1525(this.capture0, (WardenHome) var1);
        }
    }
}
