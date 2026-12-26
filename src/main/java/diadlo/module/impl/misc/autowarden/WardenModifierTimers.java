package diadlo.module.impl.misc.autowarden;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.LoreComponent;
import org.apache.commons.lang3.StringUtils;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class WardenModifierTimers {
    private final Map timersByItem;
    private final Map durationSecondsByItem;
    private final List 字楈;
    private final Set activatedItems;
    private Object pendingItem;

    public WardenModifierTimers() {
        ClassInitialization.ensureInitialized(HashMap.class);

        this.timersByItem = new HashMap();
        Item var11 = Items.ENDER_PEARL;

        Integer var13 = 86400000;
        Item var14 = Items.FEATHER;

        Integer var16 = 10800000;
        Map var17 = Map.of(var11, var13, var14, var16);
        this.durationSecondsByItem = var17;
        ClassInitialization.ensureInitialized(ArrayList.class);

        this.字楈 = new ArrayList();
        ClassInitialization.ensureInitialized(HashSet.class);

        this.activatedItems = new HashSet();
        Map var20 = this.timersByItem;
        Item var21 = Items.ENDER_PEARL;
        ClassInitialization.ensureInitialized(MillisTimer.class);
        MillisTimer var22 = new MillisTimer();
        var20.put(var21, var22);
        Map var23 = this.timersByItem;
        Item var24 = Items.FEATHER;
        ClassInitialization.ensureInitialized(MillisTimer.class);
        MillisTimer var25 = new MillisTimer();
        var23.put(var24, var25);
    }

    public MillisTimer timer(Item var1) {
        return (MillisTimer) timerBody(this, var1);
    }

    public boolean active(Item var1) {
        return activeBody(this, var1);
    }

    public void markPending(Item item) {
        markPendingBody(this, item);
    }

    public void observeChat(String message) {
        observeChatBody(this, message);
    }

    public void observe_slot(ItemStack var1, ItemStack var2) {
        observe_slotBody(this, var1, var2);
    }

    public static boolean is_modifier(ItemStack var0) {
        return is_modifierBody(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$is_modifier$1(String var0) {
        return $vm$2d7f2643dee0d048(var0);
    }

    // $VF: synthetic method
    private static Optional lambda$is_modifier$0(NbtCompound var0) {
        return (Optional) $vm$0b19cb069dca12f0(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$observe_slot$1(MillisTimer var0) {
        return $vm$d7465a1cde5baace(var0);
    }

    // $VF: synthetic method
    private static String lambda$observe_slot$0(Text var0) {
        return (String) $vm$cab3d9e926e7f86a(var0);
    }

    // $VF: synthetic method
    private static Function<Text, String> 悿輶菪() {
        return $vm$lambdaFactory$1533();
    }

    // $VF: synthetic method
    private static Predicate<MillisTimer> 蛪蠕变() {
        return $vm$lambdaFactory$1534();
    }

    // $VF: synthetic method
    private static Function<NbtCompound, Optional> 犊靖兞() {
        return $vm$lambdaFactory$1535();
    }

    // $VF: synthetic method
    private static Predicate<String> 崸挫醇() {
        return $vm$lambdaFactory$1536();
    }

    public static boolean activeBody(Object instance, Object var1) {

        if (!((WardenModifierTimers) instance).activatedItems.contains(var1)) return false;
        Object var16 = ((WardenModifierTimers) instance).timersByItem.get(var1);
        return !MillisTimer.isDueBody((MillisTimer) var16);
    }

    public static Object $vm$0b19cb069dca12f0(Object var0) {

        return ((NbtCompound) var0).getString("minecraft:ftid");
    }

    public static boolean $vm$2d7f2643dee0d048(Object var0) {

        return ((String) var0).startsWith("modificator");
    }

    public static Object $vm$cab3d9e926e7f86a(Object var0) {
        return ((Text) var0).getString();
    }

    public static boolean $vm$d7465a1cde5baace(Object var0) {
        boolean var11 = MillisTimer.isDueBody(var0);
        boolean var12;
        var12 = !var11;

        return var12;
    }

    public static Object timerBody(Object instance, Object var1) {

        Object var14 = ((WardenModifierTimers) instance).timersByItem.get(var1);
        return (MillisTimer) var14;
    }

    public static void markPendingBody(Object instance, Object item) {
        ((WardenModifierTimers) instance).pendingItem = item;
    }

    public static boolean is_modifierBody(Object var0) {
        ComponentType var11 = DataComponentTypes.CUSTOM_DATA;
        NbtComponent var12 = NbtComponent.DEFAULT;
        Object var13 = ((ItemStack) var0).getOrDefault(var11, var12);

        Optional var17 = ((NbtComponent) var13).copyNbt().getCompound("PublicBukkitValues");
        Function var18 = 犊靖兞();
        Optional var19 = var17.flatMap(var18);
        Predicate var20 = 崸挫醇();

        return var19.filter(var20).isPresent();
    }

    public static void observeChatBody(Object instance, Object message) {

        if (((String) message).equals("[✔]  Модификатор активирован успешно!")) {
            ClassInitialization.ensureInitialized(MillisTimer.class);
            MillisTimer var15 = new MillisTimer();

            MillisTimer.setElapsedMillisBody(var15, -100L);

            ((WardenModifierTimers) instance).字楈.add(var15);

            if (((WardenModifierTimers) instance).pendingItem != null) {
                Map var20 = ((WardenModifierTimers) instance).timersByItem;
                Object var21 = ((WardenModifierTimers) instance).pendingItem;
                Object var22 = var20.get(var21);
                MillisTimer var23 = (MillisTimer) var22;
                Map var24 = ((WardenModifierTimers) instance).durationSecondsByItem;
                Object var25 = ((WardenModifierTimers) instance).pendingItem;
                Object var26 = var24.get(var25);

                long var30 = -((int) ((Integer) var26));
                MillisTimer.setElapsedMillisBody(var23, var30);
                Set var32 = ((WardenModifierTimers) instance).activatedItems;
                Object var33 = ((WardenModifierTimers) instance).pendingItem;
                var32.add(var33);

                ((WardenModifierTimers) instance).pendingItem = (Object) null;
            }
        } else {

            if (((String) message).startsWith("● ")) {

                String var39 =
                        StringUtils.substringBetween(
                                (String) message, " Модификатор ", " - осталось: ");
                if (var39 != null) {
                    byte var40 = -1;
                    int var41 = var39.hashCode();
                    switch (var41) {
                        case 1534864644:
                            if (var39.equals("телепортации")) {
                                var40 = 0;
                            }
                            break;
                        case 2091420291:
                            if (var39.equals("полёта")) {
                                var40 = 1;
                            }
                    }

                    Item var46;
                    switch (var40) {
                        case 0:
                            var46 = Items.ENDER_PEARL;
                            break;
                        case 1:
                            var46 = Items.FEATHER;
                            break;
                        default:
                            var46 = null;
                    }

                    if (var46 != null) {

                        String var49 =
                                StringUtils.substringBetween((String) message, " - осталось:", "с");
                        if (var49 != null) {

                            String[] var64 =
                                    var49.replace("д", "")
                                            .replace("ч", "")
                                            .replace("м", "")
                                            .replace("с", "")
                                            .strip()
                                            .split("\\s+");

                            int var68 = $vm$158e98a3be4f34e7(var64, (byte) 4) * 24;

                            int var70 = $vm$158e98a3be4f34e7(var64, (byte) 3);

                            int var73 = (var68 + var70) * 60;

                            int var75 = $vm$158e98a3be4f34e7(var64, (byte) 2);

                            int var78 = (var73 + var75) * 60;

                            int var80 = $vm$158e98a3be4f34e7(var64, (byte) 1);
                            int var81 = var78 + var80;

                            Object var83 =
                                    ((WardenModifierTimers) instance).timersByItem.get(var46);
                            MillisTimer var84 = (MillisTimer) var83;

                            long var88 = (-var81) * 1000;
                            MillisTimer.setElapsedMillisBody(var84, var88);
                            if (var81 > 0) {

                                ((WardenModifierTimers) instance).activatedItems.add(var46);
                            } else {

                                ((WardenModifierTimers) instance).activatedItems.remove(var46);
                            }
                        }
                    }
                }
            }
        }
    }

    public static void observe_slotBody(Object instance, Object var1, Object var2) {
        Map var15 = ((WardenModifierTimers) instance).timersByItem;
        Item var16 = ((ItemStack) var2).getItem();

        if (var15.containsKey(var16)) {

            if (is_modifierBody(var2)) {
                ComponentType var19 = DataComponentTypes.LORE;
                LoreComponent var20 = LoreComponent.DEFAULT;
                Object var21 = ((ItemStack) var2).getOrDefault(var19, var20);

                Stream var24 = ((List) ((LoreComponent) var21).lines()).stream();
                Function var25 = 悿輶菪();
                Stream var26 = var24.map(var25);
                List var27 = var26.toList();

                if (var27.size() < 13) {
                    return;
                }

                Object var30 = var27.getLast();
                String var31 = (String) var30;

                if (!var31.startsWith("Осталось: ")) {
                    return;
                }

                String var36 = StringUtils.substringBetween(var31, " ", "д");
                String var37;
                if (var36 == null) {
                    var37 = "";
                } else {
                    var37 = var36;
                }

                String var39 = Concatenation.join(var37, " ");

                String var41 = StringUtils.substringBetween(var31, var39, "ч");
                String var42;
                if (var41 == null) {
                    var42 = "";
                } else {
                    var42 = var41;
                }

                String var44 = Concatenation.join(var42, " ");

                String var46 = StringUtils.substringBetween(var31, var44, "м");

                int var49 = $vm$0bd0e7932a2a2528(var36) * 1440;

                int var52 = $vm$0bd0e7932a2a2528(var41) * 60;
                int var53 = var49 + var52;
                int var54 = $vm$0bd0e7932a2a2528(var46);
                int var55 = var53 + var54;
                Map var56 = ((WardenModifierTimers) instance).timersByItem;
                Item var57 = ((ItemStack) var2).getItem();
                Object var58 = var56.get(var57);
                MillisTimer var59 = (MillisTimer) var58;

                long var63 = (-var55) * '\uea60';
                MillisTimer.setElapsedMillisBody(var59, var63);
                return;
            }
        }

        if (((ItemStack) var2).isEmpty()) {

            if (is_modifierBody(var1)) {
                List var67 = ((WardenModifierTimers) instance).字楈;
                Predicate var68 = 蛪蠕变();

                if (var67.removeIf(var68)) {
                    Map var70 = ((WardenModifierTimers) instance).timersByItem;
                    Item var71 = ((ItemStack) var1).getItem();
                    Object var72 = var70.get(var71);
                    MillisTimer var73 = (MillisTimer) var72;
                    if (var73 != null) {
                        Map var74 = ((WardenModifierTimers) instance).durationSecondsByItem;
                        Item var75 = ((ItemStack) var1).getItem();
                        Object var76 = var74.get(var75);

                        long var80 = -((int) ((Integer) var76));
                        MillisTimer.setElapsedMillisBody(var73, var80);
                    }

                    return;
                }
            }
        }
    }

    public static int $vm$0bd0e7932a2a2528(Object var0) {
        try {

            if (var0 != null) {

                if (!((String) var0).isEmpty()) {
                    return Integer.parseInt((String) var0);
                }
            }

            return 0;

        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static int $vm$158e98a3be4f34e7(Object var0, int var1) {
        try {

            int var13 = Array.getLength(var0);
            int var18;
            if (var13 >= var1) {

                int var16 = Array.getLength(var0) - var1;

                var18 = Integer.parseInt((String) ((Object[]) var0)[var16]);
            } else {
                var18 = 0;
            }

            return var18;

        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Function<Text, String> $vm$lambdaFactory$1533() {
        return WardenModifierTimers.RecoveredLambda1533.INSTANCE;
    }

    public static Predicate<MillisTimer> $vm$lambdaFactory$1534() {
        return WardenModifierTimers.RecoveredLambda1534.INSTANCE;
    }

    public static Function<NbtCompound, Optional> $vm$lambdaFactory$1535() {
        return WardenModifierTimers.RecoveredLambda1535.INSTANCE;
    }

    public static Predicate<String> $vm$lambdaFactory$1536() {
        return WardenModifierTimers.RecoveredLambda1536.INSTANCE;
    }

    public static String $vm$access$1735(Text var0) {
        return lambda$observe_slot$0(var0);
    }

    public static boolean $vm$access$1736(MillisTimer var0) {
        return lambda$observe_slot$1(var0);
    }

    public static Optional $vm$access$1737(NbtCompound var0) {
        return lambda$is_modifier$0(var0);
    }

    public static boolean $vm$access$1738(String var0) {
        return lambda$is_modifier$1(var0);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1533 implements Function {
        public static final WardenModifierTimers.RecoveredLambda1533 INSTANCE =
                new WardenModifierTimers.RecoveredLambda1533();

        @Override
        public Object apply(Object var1) {
            return WardenModifierTimers.$vm$access$1735((Text) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1534 implements Predicate {
        public static final WardenModifierTimers.RecoveredLambda1534 INSTANCE =
                new WardenModifierTimers.RecoveredLambda1534();

        @Override
        public boolean test(Object var1) {
            return WardenModifierTimers.$vm$access$1736((MillisTimer) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1535 implements Function {
        public static final WardenModifierTimers.RecoveredLambda1535 INSTANCE =
                new WardenModifierTimers.RecoveredLambda1535();

        @Override
        public Object apply(Object var1) {
            return WardenModifierTimers.$vm$access$1737((NbtCompound) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1536 implements Predicate {
        public static final WardenModifierTimers.RecoveredLambda1536 INSTANCE =
                new WardenModifierTimers.RecoveredLambda1536();

        @Override
        public boolean test(Object var1) {
            return WardenModifierTimers.$vm$access$1738((String) var1);
        }
    }
}
