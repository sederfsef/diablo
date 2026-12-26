package diadlo.module.impl.misc.autowarden;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerInteractionManager;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.PlayerInput;

import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class WardenSupplyController {
    private static void clickInventory(MinecraftClient client, int slot, int button, SlotActionType action) {
        client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, slot, button, action, client.player);
    }
    private static boolean runInventory(MinecraftClient client, Runnable action) {
        if (client.player == null || client.interactionManager == null || client.getNetworkHandler() == null) return false;
        action.run();
        client.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(client.player.playerScreenHandler.syncId));
        return true;
    }
    static boolean isDamagePotion(ItemStack stack) {
        if (!stack.isOf(Items.SPLASH_POTION) && !stack.isOf(Items.LINGERING_POTION)) return false;
        var contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) return false;
        boolean found = false;
        for (var effect : contents.getEffects()) {
            if (!effect.getEffectType().equals(net.minecraft.entity.effect.StatusEffects.INSTANT_DAMAGE)) return false;
            found = true;
        }
        return found;
    }
    private static void useDown(MinecraftClient client, float yaw) {
        var player = client.player;
        float oldYaw = player.getYaw(), oldPitch = player.getPitch();
        try {
            player.setYaw(yaw); player.setPitch(90F);
            client.interactionManager.interactItem(player, net.minecraft.util.Hand.MAIN_HAND);
        } finally { player.setYaw(oldYaw); player.setPitch(oldPitch); }
    }
    private static final Object 字楟;
    private final ContainerTransferSession 字楠;
    private final Map 字楡;
    private final MillisTimer 字楢;
    private final MillisTimer 字楣;
    private final MillisTimer 字楤;
    private final MillisTimer 字楥;
    private boolean 字楦;
    private int 字楧;
    private int 字楨;
    private boolean 字楩;
    private final Consumer 字楪;
    private final Object 字楫;
    private final WardenModifierTimers 字楬;
    private WardenSupplyController.Mode 字業;
    private WardenSupplyController.Stage 字楮;
    private volatile boolean 字楯;
    private boolean 字楰;
    private boolean 字楱;
    private boolean 字楲;
    private int 字楳;
    private Object 字楴;
    private Object 字極;
    private Object 字楶;
    private String 字楷;

    public WardenSupplyController(Object var1, WardenModifierTimers var2, Consumer var3) {
        ClassInitialization.ensureInitialized(ContainerTransferSession.class);

        this.字楠 = new ContainerTransferSession();
        ClassInitialization.ensureInitialized(HashMap.class);

        this.字楡 = new HashMap();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字楢 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字楣 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字楤 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字楥 = new MillisTimer();

        this.字楦 = true;

        this.字楨 = -1;

        this.字業 = WardenSupplyController.Mode.deposit;

        this.字楮 = WardenSupplyController.Stage.deposit;

        this.字楷 = "Разгрузка на складе";
        this.字楫 = var1;
        this.字楬 = var2;
        this.字楪 = var3;
    }

    public void 方峚(WardenSupplyController.Mode var1) {
        $vm$8440c47065e5c08f(this, var1);
    }

    public void cancel(MinecraftClient var1) {
        cancelBody(this, var1);
    }

    public boolean 方峘() {
        return $vm$3e678000fe22a8d2(this);
    }

    public boolean active() {
        return activeBody(this);
    }

    public boolean complete() {
        return completeBody(this);
    }

    public boolean 方峫() {
        return $vm$aa87daeef66ccf48(this);
    }

    public boolean 方峦() {
        return $vm$408aab0d906ce8ff(this);
    }

    public Vec3d 方峜() {
        return (Vec3d) $vm$2e57a62d566a1f94(this);
    }

    public BlockPos target() {
        return (BlockPos) targetBody(this);
    }

    public BlockPos 方峭() {
        return (BlockPos) $vm$3bb6af00a470f58e(this);
    }

    public String status() {
        return (String) statusBody(this);
    }

    public boolean 方峤(MinecraftClient var1) {
        return $vm$b5b8747188ed2bf7(this, var1);
    }

    public boolean 方峥(MinecraftClient var1) {
        return $vm$b2b98287792ae1e3(this, var1);
    }

    public boolean 方峣(MinecraftClient var1) {
        return $vm$e2dac4e6ada105f0(this, var1);
    }

    public void 方峬(MinecraftClient var1, Packet var2) {
        $vm$6f67688fae0a0bbf(this, var1, var2);
    }

    public void 方峴(
            MinecraftClient var1,
            WardenRouteConfig var2,
            WardenSupplyController.Mode var3,
            boolean var4) {
        $vm$4c1cbce5b492d164(this, var1, var2, var3, var4);
    }

    public static boolean 方峛(ItemStack var0) {
        return $vm$a8f5eaf0a01077a8(var0);
    }

    private static boolean 方峵(ItemStack var0) {
        return $vm$b2d4caeea46c50a3(var0);
    }

    private static boolean 方峡(ItemStack var0) {
        return $vm$8a5874250bef76c2(var0);
    }

    // $VF: synthetic method
    private static void lambda$equip$0(MinecraftClient var0, int var1) {
        $vm$c992cb8b4ae01af4(var0, var1);
    }

    // $VF: synthetic method
    private void lambda$tick$0(MinecraftClient var1, LootableContainerBlockEntity var2, String var3) {
        $vm$8695a1cde07bc9ec(this, var1, var2, var3);
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 鞏聛緮() {
        return $vm$lambdaFactory$1949();
    }

    // $VF: synthetic method
    private static BiConsumer<LootableContainerBlockEntity, String> 墏鋷狏(
            WardenSupplyController var0, MinecraftClient var1) {
        return $vm$lambdaFactory$1950(var0, var1);
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 巏搝翵() {
        return $vm$lambdaFactory$1951();
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 礬孲栬() {
        return $vm$lambdaFactory$1952();
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 嫜嗧諛() {
        return $vm$lambdaFactory$1953();
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 瞰搹宗() {
        return $vm$lambdaFactory$1954();
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 娾豤澃() {
        return $vm$lambdaFactory$1955();
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 窄渗誧() {
        return $vm$lambdaFactory$1956();
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 祋厳偀() {
        return $vm$lambdaFactory$1957();
    }

    // $VF: synthetic method
    private static Runnable 鰌挄歕(MinecraftClient var0, int var1) {
        return $vm$lambdaFactory$1958(var0, var1);
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 蜥奻愪() {
        return $vm$lambdaFactory$1959();
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 歘悯伪() {
        return $vm$lambdaFactory$1960();
    }

    static {
        Logger logger = LoggerFactory.getLogger("nightix/auto-warden");
        字楟 = logger;
    }

    public static boolean activeBody(Object instance) {
        return ((WardenSupplyController) instance).字楯;
    }

    public static void cancelBody(Object instance, Object var1) {
        ContainerTransferSession.resetBody(((WardenSupplyController) instance).字楠, var1);

        if (((WardenSupplyController) instance).字楯) {
            WardenSupplyController.Stage var15 = ((WardenSupplyController) instance).字楮;
            WardenSupplyController.Stage equip = WardenSupplyController.Stage.equip;
            if (var15 == equip) {
                if (((WardenSupplyController) instance).字楲) {
                    if (((MinecraftClient) var1).player != null) {
                        ScreenHandler containerMenu =
                                ((MinecraftClient) var1).player.currentScreenHandler;

                        PlayerScreenHandler inventoryMenu = ((MinecraftClient) var1).player.playerScreenHandler;
                        if (containerMenu == inventoryMenu) {
                            ((MinecraftClient) var1).player.closeHandledScreen();
                        }
                    }
                }
            }
        }

        WardenModifierTimers.markPendingBody(((WardenSupplyController) instance).字楬, (Object) null);

        ((WardenSupplyController) instance).字楯 = false;

        ((WardenSupplyController) instance).字楱 = false;

        ((WardenSupplyController) instance).字楴 = (Object) null;

        ((WardenSupplyController) instance).字極 = (Object) null;

        ((WardenSupplyController) instance).字楶 = (Object) null;
    }

    public static boolean completeBody(Object instance) {
        if (!((WardenSupplyController) instance).字楯) return false;
        WardenSupplyController.Stage var12 = ((WardenSupplyController) instance).字楮;
        WardenSupplyController.Stage complete = WardenSupplyController.Stage.complete;
        return var12 == complete;
    }

    public static void $vm$c992cb8b4ae01af4(Object var0, int var1) {
        PlayerScreenHandler inventoryMenu = ((MinecraftClient) var0).player.playerScreenHandler;

        if (!inventoryMenu.getCursorStack().isEmpty()) {
            SlotActionType pickup = SlotActionType.PICKUP;
            clickInventory((MinecraftClient) var0, var1, (byte) 0, pickup);
        }

        SlotActionType pickup2 = SlotActionType.PICKUP;
        clickInventory((MinecraftClient) var0, var1, (byte) 0, pickup2);

        SlotActionType pickup3 = SlotActionType.PICKUP;
        clickInventory((MinecraftClient) var0, (byte) 6, (byte) 0, pickup3);

        if (!inventoryMenu.getCursorStack().isEmpty()) {
            SlotActionType pickup4 = SlotActionType.PICKUP;
            clickInventory((MinecraftClient) var0, var1, (byte) 0, pickup4);
        }
    }

    public static void $vm$8695a1cde07bc9ec(Object var0, Object var1, Object var2, Object var3) {
        ClientWorld level = ((MinecraftClient) var1).world;
        BlockPos blockPos = ((LootableContainerBlockEntity) var2).getPos();

        if (level.getBlockEntity(blockPos) == var2) {
            Map var20 = ((WardenSupplyController) var0).字楡;
            String var21 = ((String) var3).strip();
            var20.put(var21, var2);
        }
    }

    public static Object statusBody(Object instance) {
        return ((WardenSupplyController) instance).字楷;
    }

    public static Object targetBody(Object instance) {
        return ((WardenSupplyController) instance).字極;
    }

    public static boolean $vm$3e678000fe22a8d2(Object var0) {
        return ((WardenSupplyController) var0).字楯
                && ContainerTransferSession.activeBody(((WardenSupplyController) var0).字楠);
    }

    public static void $vm$8440c47065e5c08f(Object var0, Object var1) {
        ((WardenSupplyController) var0).字業 = (WardenSupplyController.Mode) var1;
        WardenSupplyController.Mode deposit = WardenSupplyController.Mode.deposit;
        WardenSupplyController.Stage var14;
        if (var1 == deposit) {
            var14 = WardenSupplyController.Stage.deposit;
        } else {
            var14 = WardenSupplyController.Stage.supplies;
        }

        ((WardenSupplyController) var0).字楮 = var14;

        ((WardenSupplyController) var0).字楡.clear();

        ((WardenSupplyController) var0).字楰 = false;

        ((WardenSupplyController) var0).字楱 = false;

        ((WardenSupplyController) var0).字楧 = 0;

        ((WardenSupplyController) var0).字楩 = false;

        ((WardenSupplyController) var0).字楨 = -1;

        ((WardenSupplyController) var0).字楲 = false;

        ((WardenSupplyController) var0).字楳 = 0;

        MillisTimer.resetBody(((WardenSupplyController) var0).字楢);

        MillisTimer.setElapsedMillisBody(((WardenSupplyController) var0).字楣, 200L);

        ((WardenSupplyController) var0).字楯 = true;
    }

    public static boolean $vm$a8f5eaf0a01077a8(Object var0) {
        return (!((ItemStack) var0).isEmpty())
                && (!$vm$b2d4caeea46c50a3(var0))
                && (!$vm$8a5874250bef76c2(var0))
                && (!$vm$1f0d42be9dc1413b(var0))
                && (!isDamagePotion((ItemStack) var0));
    }

    public static Object $vm$2e57a62d566a1f94(Object var0) {
        return ((WardenSupplyController) var0).字楴;
    }

    public static boolean $vm$8a5874250bef76c2(Object var0) {
        Item feather = Items.FEATHER;

        if (!((ItemStack) var0).isOf(feather)) return false;
        if (WardenModifierTimers.is_modifier((ItemStack) var0)) {
            return true;
        }
        ComponentType lore = DataComponentTypes.LORE;
        return ((ItemStack) var0).contains(lore);
    }

    public static boolean $vm$e2dac4e6ada105f0(Object var0, Object var1) {
        if (!(((MinecraftClient) var1).player != null)) return false;
        Predicate var13 = 鞏聛緮();
        return $vm$a23dd9d05067aab3(var1, var13) >= 0;
    }

    public static boolean $vm$b5b8747188ed2bf7(Object var0, Object var1) {
        return (((MinecraftClient) var1).player != null) && $vm$f256ee33647e9931(var1);
    }

    public static boolean $vm$b2b98287792ae1e3(Object var0, Object var1) {
        return (((MinecraftClient) var1).player != null) && (!$vm$0f191c9e9e3c5ab1(var1));
    }

    public static boolean $vm$408aab0d906ce8ff(Object var0) {
        if (!((WardenSupplyController) var0).字楯) return false;
        WardenSupplyController.Stage var12 = ((WardenSupplyController) var0).字楮;
        WardenSupplyController.Stage activate = WardenSupplyController.Stage.activate;
        if (var12 == activate) {
            return true;
        }
        WardenSupplyController.Stage var14 = ((WardenSupplyController) var0).字楮;
        WardenSupplyController.Stage flight = WardenSupplyController.Stage.flight;
        return var14 == flight;
    }

    public static boolean $vm$aa87daeef66ccf48(Object var0) {
        return ((WardenSupplyController) var0).字楰;
    }

    public static void $vm$6f67688fae0a0bbf(Object var0, Object var1, Object var2) {
        ContainerTransferSession.onPacketBody(((WardenSupplyController) var0).字楠, var1, var2);
    }

    public static Object $vm$3bb6af00a470f58e(Object var0) {
        return ((WardenSupplyController) var0).字楶;
    }

    public static void $vm$4c1cbce5b492d164(
            Object var0, Object var1, Object var2, Object var3, boolean var4) {
        boolean var14;
        label252:
        {
            var14 = var4;

            if (((WardenSupplyController) var0).字楯) {
                if (((WardenSupplyController) var0).字業 == var3) {
                    break label252;
                }
            }

            $vm$8440c47065e5c08f(var0, var3);
        }

        int supply_anarchyResult = WardenRouteConfig.supply_anarchyBody(var2);
        int storage_anarchyResult = WardenRouteConfig.storage_anarchyBody(var2);
        boolean var23;
        boolean var24;
        if (supply_anarchyResult == storage_anarchyResult) {
            var23 = true;
            var24 = true;
        } else {
            var23 = false;
            var24 = false;
        }

        ((WardenSupplyController) var0).字楴 = (Object) null;

        ((WardenSupplyController) var0).字極 = (Object) null;

        ((WardenSupplyController) var0).字楶 = (Object) null;

        ContainerTransferSession.tickBody(((WardenSupplyController) var0).字楠, var1);

        Object var30 = ContainerTransferSession.failureBody(((WardenSupplyController) var0).字楠);

        if (!((String) var30).isEmpty()) {
            ((WardenSupplyController) var0).字楪.accept(var30);
        } else {
            WardenSupplyController.Stage var33 = ((WardenSupplyController) var0).字楮;
            WardenSupplyController.Stage deposit = WardenSupplyController.Stage.deposit;
            if (var33 != deposit) {
                WardenSupplyController.Stage var35 = ((WardenSupplyController) var0).字楮;
                WardenSupplyController.Stage supplies = WardenSupplyController.Stage.supplies;
                if (var35 != supplies) {
                    WardenSupplyController.Stage var168 = ((WardenSupplyController) var0).字楮;
                    WardenSupplyController.Stage equip = WardenSupplyController.Stage.equip;
                    if (var168 == equip) {
                        WardenSupplyController.Mode deposit2 = WardenSupplyController.Mode.deposit;
                        if (var3 == deposit2 && !var24) {
                            if ($vm$0f191c9e9e3c5ab1(var1)) {
                                ((WardenSupplyController) var0).字楰 = true;
                                WardenSupplyController.Stage complete =
                                        WardenSupplyController.Stage.complete;
                                $vm$696221fc3ee281fc(var0, complete);
                                return;
                            }
                        }

                        $vm$4b6ede38bec26cb1(var0, var1);
                        return;
                    }

                    WardenSupplyController.Mode supply = WardenSupplyController.Mode.supply;
                    if (var3 == supply && !var24) {
                        WardenSupplyController.Stage var175 = ((WardenSupplyController) var0).字楮;
                        WardenSupplyController.Stage activate =
                                WardenSupplyController.Stage.activate;
                        if (var175 == activate) {
                            WardenModifierTimers var177 = ((WardenSupplyController) var0).字楬;
                            Item feather = Items.FEATHER;

                            if (WardenModifierTimers.activeBody(var177, feather)) {
                                WardenSupplyController.Stage complete2 =
                                        WardenSupplyController.Stage.complete;
                                $vm$696221fc3ee281fc(var0, complete2);
                                return;
                            }

                            Predicate var181 = 巏搝翵();
                            int var182 = $vm$a23dd9d05067aab3(var1, var181);
                            if (var182 < 0) {
                                ((WardenSupplyController) var0)
                                        .字楪.accept("В инвентаре нет модификатора полёта");
                                return;
                            }

                            if (!$vm$f33f8ca389e9600f(var0, var1, var182)) {
                                return;
                            }

                            ((WardenSupplyController) var0).字楱 = true;
                            WardenSupplyController.Stage flight =
                                    WardenSupplyController.Stage.flight;
                            $vm$696221fc3ee281fc(var0, flight);
                            return;
                        }

                        ((WardenSupplyController) var0).字楷 = "Подтверждаю активацию модификатора";

                        if ($vm$98e0b2c67ba76260(var0, var1)) {
                            return;
                        }

                        WardenModifierTimers var190 = ((WardenSupplyController) var0).字楬;
                        Item feather2 = Items.FEATHER;
                        boolean activeResult = WardenModifierTimers.activeBody(var190, feather2);
                        label185:
                        if (!activeResult) {
                            if (((WardenSupplyController) var0).字楱) {
                                Predicate var194 = 礬孲栬();

                                if ($vm$a23dd9d05067aab3(var1, var194) < 0) {
                                    if (MillisTimer.hasElapsedBody(
                                            ((WardenSupplyController) var0).字楢, 350L)) {
                                        break label185;
                                    }
                                }
                            }

                            if (MillisTimer.hasElapsedBody(
                                    ((WardenSupplyController) var0).字楢, 8000L)) {
                                ((WardenSupplyController) var0)
                                        .字楪.accept(
                                                "Сервер не подтвердил активацию модификатора полёта");
                            }

                            return;
                        }

                        WardenSupplyController.Stage complete3 =
                                WardenSupplyController.Stage.complete;
                        $vm$696221fc3ee281fc(var0, complete3);
                        return;
                    }

                    if (var14) {
                        WardenSupplyController.Stage complete4 =
                                WardenSupplyController.Stage.complete;
                        $vm$696221fc3ee281fc(var0, complete4);
                        return;
                    }

                    WardenSupplyController.Stage var208 = ((WardenSupplyController) var0).字楮;
                    WardenSupplyController.Stage activate2 = WardenSupplyController.Stage.activate;
                    if (var208 == activate2) {
                        WardenModifierTimers var210 = ((WardenSupplyController) var0).字楬;
                        Item feather3 = Items.FEATHER;

                        if (WardenModifierTimers.activeBody(var210, feather3)) {
                            WardenSupplyController.Stage flight2 =
                                    WardenSupplyController.Stage.flight;
                            $vm$696221fc3ee281fc(var0, flight2);
                            return;
                        }

                        Predicate var214 = 嫜嗧諛();
                        int var215 = $vm$a23dd9d05067aab3(var1, var214);
                        if (var215 < 0) {
                            WardenSupplyController.Mode deposit3 =
                                    WardenSupplyController.Mode.deposit;
                            if (var3 == deposit3 && !var24) {
                                WardenSupplyController.Stage flight3 =
                                        WardenSupplyController.Stage.flight;
                                $vm$696221fc3ee281fc(var0, flight3);
                                return;
                            }

                            ((WardenSupplyController) var0)
                                    .字楪.accept("В инвентаре нет модификатора полёта");
                            return;
                        }

                        if (!$vm$f33f8ca389e9600f(var0, var1, var215)) {
                            return;
                        }

                        ((WardenSupplyController) var0).字楱 = true;
                        WardenSupplyController.Stage flight4 = WardenSupplyController.Stage.flight;
                        $vm$696221fc3ee281fc(var0, flight4);
                        return;
                    }

                    ((WardenSupplyController) var0).字楷 = "Включаю полёт";

                    if ($vm$98e0b2c67ba76260(var0, var1)) {
                        return;
                    }

                    if (MillisTimer.pollBody(((WardenSupplyController) var0).字楤, 1200L)) {
                        WardenCommandSender.send((MinecraftClient) var1, "fly");
                    }

                    MillisTimer var230 = ((WardenSupplyController) var0).字楢;
                    WardenSupplyController.Mode deposit4 = WardenSupplyController.Mode.deposit;
                    long var232;
                    if (var3 == deposit4 && !var24) {
                        var232 = 3200L;
                    } else {
                        var232 = 5000L;
                    }

                    if (MillisTimer.hasElapsedBody(var230, var232)) {
                        WardenSupplyController.Mode deposit5 = WardenSupplyController.Mode.deposit;
                        if (var3 == deposit5 && !var24) {
                            ((WardenSupplyController) var0).字楰 = true;
                            WardenSupplyController.Stage complete5 =
                                    WardenSupplyController.Stage.complete;
                            $vm$696221fc3ee281fc(var0, complete5);
                            return;
                        }

                        ((WardenSupplyController) var0)
                                .字楪.accept("Сервер не подтвердил полёт после снабжения");
                    }

                    return;
                }
            }

            WardenSupplyController.Stage var37 = ((WardenSupplyController) var0).字楮;
            WardenSupplyController.Stage deposit6 = WardenSupplyController.Stage.deposit;
            if (var37 == deposit6) {
                if (!ContainerTransferSession.activeBody(((WardenSupplyController) var0).字楠)) {
                    if (!$vm$f256ee33647e9931(var1)) {
                        WardenSupplyController.Stage var42;
                        if (var24) {
                            var42 = WardenSupplyController.Stage.supplies;
                        } else {
                            var42 = WardenSupplyController.Stage.equip;
                        }

                        $vm$696221fc3ee281fc(var0, var42);
                        return;
                    }
                }
            }

            WardenSupplyController.Stage var43 = ((WardenSupplyController) var0).字楮;
            WardenSupplyController.Stage supplies2 = WardenSupplyController.Stage.supplies;
            if (var43 == supplies2) {
                if (!ContainerTransferSession.activeBody(((WardenSupplyController) var0).字楠)) {
                    if (!MillisTimer.hasElapsedBody(((WardenSupplyController) var0).字楢, 150L)) {
                        ((WardenSupplyController) var0).字楷 = "Перехожу к снабжению";
                        return;
                    }
                }
            }

            if (MillisTimer.pollBody(((WardenSupplyController) var0).字楣, 200L)) {
                ((WardenSupplyController) var0).字楡.clear();
                ClientWorld level = ((MinecraftClient) var1).world;

                List var59 = LoadedChunkIndex.blockEntities(((MinecraftClient) var1).world);

                Vec3d var61 = ((MinecraftClient) var1).player.getEntityPos();
                BiConsumer var62 = 墏鋷狏((WardenSupplyController) var0, (MinecraftClient) var1);
                ContainerSignScanner.scan(level, var59, var61, var62);
            }

            boolean var63;
            boolean var64;
            if (var24 && var14) {
                var63 = true;
                var64 = true;
            } else {
                var63 = false;
                var64 = false;
            }

            boolean var69;
            label235:
            {
                if (!var64) {
                    WardenModifierTimers var66 = ((WardenSupplyController) var0).字楬;
                    Item feather4 = Items.FEATHER;

                    if (!WardenModifierTimers.activeBody(var66, feather4)) {
                        var69 = true;
                        break label235;
                    }
                }

                var69 = false;
            }

            label260:
            {
                ((WardenSupplyController) var0).字楦 = var69;
                WardenSupplyController.Stage var70 = ((WardenSupplyController) var0).字楮;
                WardenSupplyController.Stage supplies3 = WardenSupplyController.Stage.supplies;
                if (var70 == supplies3) {
                    if (!$vm$0f191c9e9e3c5ab1(var1)) {
                        if (!$vm$2bb6e056b2d78cd4(var0, var1, var63)) {
                            PlayerScreenHandler inventoryMenu = ((MinecraftClient) var1).player.playerScreenHandler;

                            boolean var79 = ((WardenSupplyController) var0).字楦;

                            if ($vm$535b11ad93b7bcb0(
                                            var1, inventoryMenu, (byte) 9, (byte) 45, var79)
                                    < 0) {
                                if (!((WardenSupplyController) var0).字楦) {
                                    break label260;
                                }

                                if ($vm$cef5a092b36ccfee(
                                                ((MinecraftClient) var1).player.playerScreenHandler,
                                                (byte) 9,
                                                (byte) 45)
                                        <= 1) {
                                    break label260;
                                }
                            }
                        }
                    }
                }

                WardenSupplyController.Stage var90 = ((WardenSupplyController) var0).字楮;
                WardenSupplyController.Stage deposit7 = WardenSupplyController.Stage.deposit;
                Object var92;
                if (var90 == deposit7) {
                    var92 = WardenRouteConfig.loot_containerBody(var2);
                } else {
                    var92 = WardenRouteConfig.supply_containerBody(var2);
                }

                Object var94 = ((WardenSupplyController) var0).字楡.get(var92);
                LootableContainerBlockEntity var95 = (LootableContainerBlockEntity) var94;
                if (var95 != null) {
                    ClientWorld level2 = ((MinecraftClient) var1).world;
                    BlockPos blockPos = var95.getPos();

                    if (level2.getBlockEntity(blockPos) == var95) {
                        ClientWorld level3 = ((MinecraftClient) var1).world;

                        Vec3d eyePosition = ((MinecraftClient) var1).player.getEyePos();
                        BlockPos var113 =
                                ContainerSignScanner.nearestContainerHalf(
                                        level3, var95, eyePosition);
                        ((WardenSupplyController) var0).字極 = var113;
                        double var114 = BlockInteractionPosition.cappedReach((MinecraftClient) var1);
                        ClientWorld level4 = ((MinecraftClient) var1).world;
                        Object var117 = ((WardenSupplyController) var0).字極;
                        BlockState blockState = level4.getBlockState((BlockPos) var117);
                        ClientWorld level5 = ((MinecraftClient) var1).world;
                        Object var120 = ((WardenSupplyController) var0).字極;
                        VoxelShape shape = blockState.getOutlineShape(level5, (BlockPos) var120);
                        boolean empty = shape.isEmpty();
                        Box var124;
                        if (empty) {
                            ClassInitialization.ensureInitialized(Box.class);
                            Object var123 = ((WardenSupplyController) var0).字極;
                            var124 = new Box((BlockPos) var123);
                        } else {
                            Box var125 = shape.getBoundingBox();
                            Object var126 = ((WardenSupplyController) var0).字極;
                            var124 = var125.offset((BlockPos) var126);
                        }

                        Box var129 = var124.contract(0.05);

                        Vec3d eyePosition2 = ((MinecraftClient) var1).player.getEyePos();
                        Vec3d var132 =
                                WardenVisibility.closestPoint(var129, eyePosition2);

                        if (!ContainerTransferSession.activeBody(
                                ((WardenSupplyController) var0).字楠)) {
                            Object var136 = ((WardenSupplyController) var0).字極;

                            Vec3d var139 = ((MinecraftClient) var1).player.getEntityPos();
                            Vec3d var140 =
                                    BlockInteractionPosition.position(
                                            (MinecraftClient) var1, (BlockPos) var136, var139, var114);
                            ((WardenSupplyController) var0).字楴 = var140;

                            String var143 = Concatenation.join("Подлетаю к сундуку «", var92, "»");
                            ((WardenSupplyController) var0).字楷 = var143;

                            double var146 =
                                    ((MinecraftClient) var1)
                                            .player
                                            .getEyePos()
                                            .squaredDistanceTo(var132);
                            double var150 = var114 * var114;
                            int var152 =
                                    var146 != var150
                                            ? (!Double.isNaN(var146) && !Double.isNaN(var150)
                                                    ? Double.compare(var146, var150)
                                                    : -1)
                                            : 0;
                            if (var152 > 0) {
                                return;
                            }

                            ContainerTransferSession.beginBody(((WardenSupplyController) var0).字楠);
                        }

                        Vec3d var155 = ((MinecraftClient) var1).player.getEntityPos();
                        ((WardenSupplyController) var0).字楴 = var155;

                        if (ContainerTransferSession.pollOpenRetryBody(
                                ((WardenSupplyController) var0).字楠)) {
                            Object var159 = ((WardenSupplyController) var0).字極;
                            ((WardenSupplyController) var0).字楶 = var159;
                        }

                        if (!ContainerTransferSession.readyBody(
                                ((WardenSupplyController) var0).字楠)) {
                            String var164 = Concatenation.join("Жду ответ сундука «", var92, "»");
                            ((WardenSupplyController) var0).字楷 = var164;
                            return;
                        }

                        WardenSupplyController.Stage var165 = ((WardenSupplyController) var0).字楮;
                        WardenSupplyController.Stage deposit8 =
                                WardenSupplyController.Stage.deposit;
                        if (var165 == deposit8) {
                            $vm$06b2b7a2067b3d55(var0, var1, var23);
                        } else {
                            if (!$vm$d9d78a77ce088131(var0, var1)) {
                                $vm$51cc193a4a276c30(var0, var1);
                            }
                        }

                        return;
                    }
                }

                String var101 = Concatenation.join("Ищу сундук с табличкой «", var92, "»");
                ((WardenSupplyController) var0).字楷 = var101;

                if (MillisTimer.hasElapsedBody(((WardenSupplyController) var0).字楢, 5000L)) {
                    Consumer var106 = ((WardenSupplyController) var0).字楪;

                    String var109 =
                            Concatenation.join("Не найден сундук с табличкой «", var92, "»");
                    var106.accept(var109);
                }

                return;
            }

            ContainerTransferSession.closeBody(((WardenSupplyController) var0).字楠, var1);
            WardenSupplyController.Stage equip2 = WardenSupplyController.Stage.equip;
            $vm$696221fc3ee281fc(var0, equip2);
        }
    }

    public static boolean $vm$b2d4caeea46c50a3(Object var0) {
        Item elytra = Items.ELYTRA;

        return ((ItemStack) var0).isOf(elytra) && (!((ItemStack) var0).willBreakNextUse());
    }

    public static void $vm$06b2b7a2067b3d55(Object var0, Object var1, boolean var2) {
        boolean var12 = var2;

        ScreenHandler containerMenu = ((MinecraftClient) var1).player.currentScreenHandler;

        int var18 = ContainerTransferSession.containerSlotsBody(((WardenSupplyController) var0).字楠);

        ((WardenSupplyController) var0).字楷 = "Складываю добычу в сундук";
        int var20 = var18;

        while (true) {
            int var22 = ((DefaultedList) containerMenu.slots).size();
            if (var20 >= var22) {
                ContainerTransferSession.closeBody(((WardenSupplyController) var0).字楠, var1);
                WardenSupplyController.Stage var35;
                if (var12) {
                    var35 = WardenSupplyController.Stage.supplies;
                } else {
                    var35 = WardenSupplyController.Stage.equip;
                }

                $vm$696221fc3ee281fc(var0, var35);
                return;
            }

            ItemStack item = containerMenu.getSlot(var20).getStack();

            if (!item.isEmpty()) {
                if (!$vm$b2d4caeea46c50a3(item)) {
                    if (!$vm$8a5874250bef76c2(item)) {
                        if (!$vm$1f0d42be9dc1413b(item)) {
                            if (!isDamagePotion(item)) {
                                if (!$vm$e2477560935dfe97(containerMenu, var18, item)) {
                                    ((WardenSupplyController) var0)
                                            .字楪.accept(
                                                    "Сундук для добычи заполнен; предметы оставлены в инвентаре");
                                    return;
                                }

                                ContainerTransferSession.quickMoveBody(
                                        ((WardenSupplyController) var0).字楠, var1, var20);
                                return;
                            }
                        }
                    }
                }
            }

            var20++;
        }
    }

    public static boolean $vm$0f191c9e9e3c5ab1(Object var0) {
        if (!$vm$ea339db436cbe430(var0)) return false;
        Predicate var12 = 歘悯伪();
        return $vm$a23dd9d05067aab3(var0, var12) < 0;
    }

    public static boolean $vm$1f0d42be9dc1413b(Object var0) {
        Item enderPearl = Items.ENDER_PEARL;

        if (!((ItemStack) var0).isOf(enderPearl)) return false;
        if (WardenModifierTimers.is_modifier((ItemStack) var0)) {
            return true;
        }
        ComponentType lore = DataComponentTypes.LORE;
        return ((ItemStack) var0).contains(lore);
    }

    public static boolean $vm$2bb6e056b2d78cd4(Object var0, Object var1, boolean var2) {
        if (!(!var2)) return false;
        WardenModifierTimers var15 = ((WardenSupplyController) var0).字楬;
        Item feather = Items.FEATHER;
        if (!(!WardenModifierTimers.activeBody(var15, feather))) return false;
        Predicate var18 = 蜥奻愪();
        return $vm$a23dd9d05067aab3(var1, var18) < 0;
    }

    public static void $vm$4b6ede38bec26cb1(Object var0, Object var1) {
        ((WardenSupplyController) var0).字楷 = "Надеваю элитры";

        if (!$vm$ea339db436cbe430(var1)) {
            WardenSupplyController.Stage activate = WardenSupplyController.Stage.activate;
            $vm$696221fc3ee281fc(var0, activate);
        } else {
            if (((WardenSupplyController) var0).字楲) {
                if (MillisTimer.hasElapsedBody(((WardenSupplyController) var0).字楢, 1500L)) {
                    $vm$8f65a5d4e6372c89(var0, var1, "элитры не появились в слоте нагрудника");
                }
            } else {
                MillisTimer var22 = ((WardenSupplyController) var0).字楢;
                int var23 = ((WardenSupplyController) var0).字楳;
                long var24;
                if (var23 == 0) {
                    var24 = 0L;
                } else {
                    var24 = 400L;
                }

                if (MillisTimer.hasElapsedBody(var22, var24)) {
                    Predicate var27 = 祋厳偀();
                    int var28 = $vm$a23dd9d05067aab3(var1, var27);
                    if (var28 < 0) {
                        ((WardenSupplyController) var0)
                                .字楪.accept("В инвентаре нет исправных элитр для экипировки");
                    } else {
                        ScreenHandler containerMenu =
                                ((MinecraftClient) var1).player.currentScreenHandler;

                        PlayerScreenHandler inventoryMenu = ((MinecraftClient) var1).player.playerScreenHandler;
                        if (containerMenu != inventoryMenu) {
                            ((MinecraftClient) var1).player.closeHandledScreen();
                        }

                        Runnable var37 = 鰌挄歕((MinecraftClient) var1, var28);

                        if (runInventory((MinecraftClient) var1, var37)) {
                            ((WardenSupplyController) var0).字楲 = true;

                            MillisTimer.resetBody(((WardenSupplyController) var0).字楢);
                        }
                    }
                }
            }
        }
    }

    public static void $vm$51cc193a4a276c30(Object var0, Object var1) {
        boolean var13 = $vm$0f191c9e9e3c5ab1(var1);
        Predicate var14;
        if (var13) {
            var14 = 娾豤澃();
        } else {
            var14 = 窄渗誧();
        }

        ScreenHandler containerMenu = ((MinecraftClient) var1).player.currentScreenHandler;

        int var19 = ContainerTransferSession.containerSlotsBody(((WardenSupplyController) var0).字楠);
        int var20 = $vm$fac8967197aa4a3c(containerMenu, (byte) 0, var19, var14);
        String var21;
        if (var13) {
            var21 = "Беру элитры из снабжения";
        } else {
            var21 = "Беру модификатор полёта";
        }

        ((WardenSupplyController) var0).字楷 = var21;
        if (var20 < 0) {
            Consumer var22 = ((WardenSupplyController) var0).字楪;
            String var23;
            if (var13) {
                var23 = "В сундуке снабжения нет исправных элитр";
            } else {
                var23 = "В сундуке снабжения нет модификатора полёта";
            }

            var22.accept(var23);
        } else {
            ContainerTransferSession.quickMoveBody(((WardenSupplyController) var0).字楠, var1, var20);
        }
    }

    public static int $vm$535b11ad93b7bcb0(
            Object var0, Object var1, int var2, int var3, boolean var4) {
        Object var18 = var1;
        int var14 = var2;
        int var15 = var3;
        boolean var16 = var4;

        for (boolean var19 = $vm$ea339db436cbe430(var0); var14 < var15; var14++) {
            ItemStack item = ((ScreenHandler) var18).getSlot(var14).getStack();

            if ($vm$b2d4caeea46c50a3(item)) {
                if (!var19) {
                    return var14;
                }

                var19 = false;
            } else {
                if ($vm$8a5874250bef76c2(item)) {
                    if (!var16) {
                        return var14;
                    }

                    var16 = false;
                } else {
                    if ($vm$1f0d42be9dc1413b(item)) {
                        return var14;
                    }
                }
            }
        }

        return -1;
    }

    public static void $vm$696221fc3ee281fc(Object var0, Object var1) {
        ((WardenSupplyController) var0).字楮 = (WardenSupplyController.Stage) var1;

        MillisTimer.resetBody(((WardenSupplyController) var0).字楢);

        MillisTimer.setElapsedMillisBody(((WardenSupplyController) var0).字楤, 1200L);
    }

    public static boolean $vm$98e0b2c67ba76260(Object var0, Object var1) {
        if (!((WardenSupplyController) var0).字楱) return false;
        WardenModifierTimers var14 = ((WardenSupplyController) var0).字楬;
        Item feather = Items.FEATHER;
        if (!(!WardenModifierTimers.activeBody(var14, feather))) return false;
        int var18;
        boolean var21;
        label41:
        {
            var18 = $vm$b398db33ac002a66(var1);

            if (((WardenSupplyController) var0).字楨 >= 0) {
                int var20 = ((WardenSupplyController) var0).字楨;
                if (var18 < var20) {
                    var21 = true;
                    break label41;
                }
            }

            var21 = false;
        }
        if (!((WardenSupplyController) var0).字楩) {
            if (var21 || var18 == 0) {
                return false;
            }

            if (((WardenSupplyController) var0).字楧 >= 4) {
                return false;
            }

            if (!MillisTimer.hasElapsedBody(((WardenSupplyController) var0).字楥, 900L)) {
                return false;
            }
        }
        Predicate var30 = 瞰搹宗();
        int var31 = $vm$a23dd9d05067aab3(var1, var30);
        if (var31 < 0) {
            return false;
        }
        ((WardenSupplyController) var0).字楩 = true;
        ((WardenSupplyController) var0).字楷 = "Повторно активирую модификатор полёта";
        if (!$vm$f33f8ca389e9600f(var0, var1, var31)) {
            return true;
        }
        ((WardenSupplyController) var0).字楩 = false;
        return true;
    }

    public static int $vm$a23dd9d05067aab3(Object var0, Object var1) {
        return $vm$fac8967197aa4a3c(
                ((MinecraftClient) var0).player.playerScreenHandler, (byte) 9, (byte) 45, var1);
    }

    public static int $vm$cef5a092b36ccfee(Object var0, int var1, int var2) {
        Object var14 = var0;
        int var12 = var1;
        int var13 = var2;

        int var15;
        for (var15 = 0; var12 < var13; var12++) {
            if ($vm$8a5874250bef76c2(((ScreenHandler) var14).getSlot(var12).getStack())) {
                int count = ((ScreenHandler) var14).getSlot(var12).getStack().getCount();
                var15 += count;
            }
        }

        return var15;
    }

    public static boolean $vm$d9d78a77ce088131(Object var0, Object var1) {
        ScreenHandler containerMenu = ((MinecraftClient) var1).player.currentScreenHandler;

        int var16 = ContainerTransferSession.containerSlotsBody(((WardenSupplyController) var0).字楠);

        if ($vm$06cfa409112f365c(var0, var1, containerMenu, var16)) {
            return true;
        } else {
            int var21 = ((DefaultedList) containerMenu.slots).size();
            boolean var22 = ((WardenSupplyController) var0).字楦;
            int var23 = $vm$535b11ad93b7bcb0(var1, containerMenu, var16, var21, var22);
            if (var23 < 0) {
                return false;
            } else {
                ((WardenSupplyController) var0).字楷 = "Складываю элитры и модификаторы в снабжение";

                ItemStack item = containerMenu.getSlot(var23).getStack();

                if (!$vm$e2477560935dfe97(containerMenu, var16, item)) {
                    ((WardenSupplyController) var0)
                            .字楪.accept(
                                    "Сундук снабжения заполнен; лишние элитры и модификаторы оставлены в инвентаре");
                    return true;
                } else {
                    ContainerTransferSession.quickMoveBody(
                            ((WardenSupplyController) var0).字楠, var1, var23);
                    return true;
                }
            }
        }
    }

    public static boolean $vm$f256ee33647e9931(Object var0) {
        PlayerScreenHandler inventoryMenu = ((MinecraftClient) var0).player.playerScreenHandler;
        int var13 = 9;

        while (true) {
            if (var13 >= 45) {
                return false;
            }

            ItemStack item = inventoryMenu.getSlot(var13).getStack();

            if (!item.isEmpty()) {
                if (!$vm$b2d4caeea46c50a3(item)) {
                    if (!$vm$8a5874250bef76c2(item)) {
                        if (!$vm$1f0d42be9dc1413b(item)) {
                            if (!isDamagePotion(item)) {
                                return true;
                            }
                        }
                    }
                }
            }

            var13++;
        }
    }

    public static boolean $vm$f33f8ca389e9600f(Object var0, Object var1, int var2) {
        ScreenHandler containerMenu = ((MinecraftClient) var1).player.currentScreenHandler;

        PlayerScreenHandler inventoryMenu = ((MinecraftClient) var1).player.playerScreenHandler;
        if (containerMenu != inventoryMenu) {
            ((MinecraftClient) var1).player.closeHandledScreen();

            MillisTimer.resetBody(((WardenSupplyController) var0).字楥);
            return false;
        } else {
            if (!((MinecraftClient) var1).player.playerScreenHandler.getCursorStack().isEmpty()) {
                return false;
            } else {
                if (!$vm$8a5874250bef76c2(
                        ((MinecraftClient) var1).player.playerScreenHandler.getSlot((byte) 44).getStack())) {
                    ClientPlayerInteractionManager gameMode = ((MinecraftClient) var1).interactionManager;

                    SlotActionType swap = SlotActionType.SWAP;
                    ClientPlayerEntity player = ((MinecraftClient) var1).player;
                    gameMode.clickSlot((byte) 0, var2, (byte) 8, swap, player);

                    ClientPlayNetworkHandler connection = ((MinecraftClient) var1).player.networkHandler;
                    ClassInitialization.ensureInitialized(CloseHandledScreenC2SPacket.class);

                    CloseHandledScreenC2SPacket serverboundContainerClosePacket =
                            new CloseHandledScreenC2SPacket((byte) 0);
                    connection.sendPacket(serverboundContainerClosePacket);

                    MillisTimer.resetBody(((WardenSupplyController) var0).字楥);
                    return false;
                } else {
                    if (((MinecraftClient) var1).player.getInventory().getSelectedSlot() != 8) {
                        ((MinecraftClient) var1).player.getInventory().setSelectedSlot((byte) 8);

                        ((MinecraftClient) var1).player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket(8));

                        MillisTimer.resetBody(((WardenSupplyController) var0).字楥);
                        return false;
                    } else {
                        if (!MillisTimer.hasElapsedBody(((WardenSupplyController) var0).字楥, 100L)) {
                            return false;
                        } else {
                            int var59 = $vm$b398db33ac002a66(var1);
                            ((WardenSupplyController) var0).字楨 = var59;

                            int var63 = ((WardenSupplyController) var0).字楧 + 1;
                            ((WardenSupplyController) var0).字楧 = var63;

                            MillisTimer.resetBody(((WardenSupplyController) var0).字楥);

                            float var67 = ((MinecraftClient) var1).player.getYaw();
                            ClientPlayNetworkHandler connection2 = ((MinecraftClient) var1).player.networkHandler;
                            ClassInitialization.ensureInitialized(
                                    PlayerInputC2SPacket.class);
                            ClassInitialization.ensureInitialized(PlayerInput.class);

                            PlayerInput input = new PlayerInput(false, false, false, false, false, true, false);
                            PlayerInputC2SPacket serverboundPlayerInputPacket =
                                    new PlayerInputC2SPacket(input);
                            connection2.sendPacket(serverboundPlayerInputPacket);
                            WardenModifierTimers var86 = ((WardenSupplyController) var0).字楬;
                            Item feather = Items.FEATHER;
                            WardenModifierTimers.markPendingBody(var86, feather);
                            useDown((MinecraftClient) var1, var67);

                            ClientPlayNetworkHandler connection3 = ((MinecraftClient) var1).player.networkHandler;
                            ClassInitialization.ensureInitialized(
                                    PlayerInputC2SPacket.class);

                            PlayerInput keyPresses = ((MinecraftClient) var1).player.input.playerInput;
                            PlayerInputC2SPacket serverboundPlayerInputPacket2 =
                                    new PlayerInputC2SPacket(keyPresses);
                            connection3.sendPacket(serverboundPlayerInputPacket2);
                            return true;
                        }
                    }
                }
            }
        }
    }

    public static boolean $vm$06cfa409112f365c(Object var0, Object var1, Object var2, int var3) {
        Object var16 = var2;
        int var13 = var3;

        if (((WardenSupplyController) var0).字楦) {
            if (ContainerTransferSession.readyBody(((WardenSupplyController) var0).字楠)) {
                if (((ScreenHandler) var2).getCursorStack().isEmpty()) {
                    int var23 = 0;
                    int var24 = var3;

                    while (true) {
                        int var26 = ((DefaultedList) ((ScreenHandler) var16).slots).size();
                        if (var24 >= var26) {
                            if (var23 <= 1) {
                                return false;
                            }

                            int var35 = var3;

                            while (true) {
                                int var37 =
                                        ((DefaultedList) ((ScreenHandler) var16).slots)
                                                .size();
                                if (var35 >= var37) {
                                    return false;
                                }

                                ItemStack item =
                                        ((ScreenHandler) var16).getSlot(var35).getStack();

                                if ($vm$8a5874250bef76c2(item)) {
                                    if (!$vm$e2477560935dfe97(var16, var3, item)) {
                                        ((WardenSupplyController) var0)
                                                .字楪.accept(
                                                        "Сундук снабжения заполнен; лишние модификаторы оставлены в инвентаре");
                                        return true;
                                    }

                                    ((WardenSupplyController) var0).字楷 =
                                            "Складываю лишние модификаторы полёта в снабжение";

                                    if (item.getCount() > 1) {
                                        int count = item.getCount();
                                        if (var23 == count) {
                                            int var49 = -1;

                                            for (int var50 = 0;
                                                    var50 < var13 && var49 < 0;
                                                    var50++) {
                                                ItemStack item2 =
                                                        ((ScreenHandler) var16)
                                                                .getSlot(var50)
                                                                .getStack();

                                                if (!item2.isEmpty()) {
                                                    if (!ItemStack.areItemsAndComponentsEqual(
                                                            item2, item)) {
                                                        continue;
                                                    }

                                                    int count2 = item2.getCount();
                                                    int count3 = item.getCount();

                                                    int var59 = (count2 + count3) - 1;

                                                    int maxStackSize =
                                                            ((ScreenHandler) var16)
                                                                    .getSlot(var50)
                                                                    .getMaxItemCount(item);
                                                    if (var59 > maxStackSize) {
                                                        continue;
                                                    }
                                                }

                                                var49 = var50;
                                            }

                                            if (var49 < 0) {
                                                ((WardenSupplyController) var0)
                                                        .字楪.accept(
                                                                "Сундук снабжения заполнен; лишние модификаторы оставлены в инвентаре");
                                                return true;
                                            }

                                            ClientPlayerEntity player = ((MinecraftClient) var1).player;
                                            ClientPlayerInteractionManager gameMode =
                                                    ((MinecraftClient) var1).interactionManager;
                                            int containerId =
                                                    ((ScreenHandler) var16).syncId;

                                            SlotActionType pickup = SlotActionType.PICKUP;
                                            gameMode.clickSlot(
                                                    containerId, var35, (byte) 0, pickup, player);
                                            ClientPlayerInteractionManager gameMode2 =
                                                    ((MinecraftClient) var1).interactionManager;
                                            int containerId2 =
                                                    ((ScreenHandler) var16).syncId;

                                            SlotActionType pickup2 = SlotActionType.PICKUP;
                                            gameMode2.clickSlot(
                                                    containerId2, var35, (byte) 1, pickup2, player);
                                            ClientPlayerInteractionManager gameMode3 =
                                                    ((MinecraftClient) var1).interactionManager;
                                            int containerId3 =
                                                    ((ScreenHandler) var16).syncId;

                                            SlotActionType pickup3 = SlotActionType.PICKUP;
                                            gameMode3.clickSlot(
                                                    containerId3, var49, (byte) 0, pickup3, player);
                                            return true;
                                        }
                                    }

                                    ContainerTransferSession.quickMoveBody(
                                            ((WardenSupplyController) var0).字楠, var1, var35);
                                    return true;
                                }

                                var35++;
                            }
                        }

                        if ($vm$8a5874250bef76c2(
                                ((ScreenHandler) var16).getSlot(var24).getStack())) {
                            int count4 =
                                    ((ScreenHandler) var16)
                                            .getSlot(var24)
                                            .getStack()
                                            .getCount();
                            var23 += count4;
                        }

                        var24++;
                    }
                }
            }
        }

        return false;
    }

    public static void $vm$8f65a5d4e6372c89(Object var0, Object var1, Object var2) {
        int var18 = ((WardenSupplyController) var0).字楳 + 1;
        ((WardenSupplyController) var0).字楳 = var18;

        if (var18 >= 5) {
            Consumer var22 = ((WardenSupplyController) var0).字楪;

            String var25 = Concatenation.join("Сервер не подтвердил надевание элитр (", var2, ")");
            var22.accept(var25);
        } else {
            Object var26 = 字楟;

            Integer var29 = ((WardenSupplyController) var0).字楳;
            ((Logger) var26).info("Надевание элитр: повтор {} ({})", var29, var2);

            ContainerClickPackets.closeContainer(((MinecraftClient) var1).player, (byte) 0);

            PlayerScreenHandler inventoryMenu = ((MinecraftClient) var1).player.playerScreenHandler;
            ItemStack empty = ItemStack.EMPTY;
            inventoryMenu.setCursorStack(empty);

            ((WardenSupplyController) var0).字楲 = false;

            MillisTimer.resetBody(((WardenSupplyController) var0).字楢);
        }
    }

    public static int $vm$b398db33ac002a66(Object var0) {
        Object var10 = var0;
        int var11 = 0;
        int var12 = 9;

        while (true) {
            if (var12 >= 45) {
                return var11;
            }

            ItemStack item = ((MinecraftClient) var10).player.playerScreenHandler.getSlot(var12).getStack();

            if ($vm$8a5874250bef76c2(item)) {
                int count = item.getCount();
                var11 += count;
            }

            var12++;
        }
    }

    public static boolean $vm$e2477560935dfe97(Object var0, int var1, Object var2) {
        Object var13 = var0;
        int var12 = var1;
        Object var14 = var2;
        int var15 = 0;

        while (true) {
            if (var15 >= var12) {
                return false;
            }

            ItemStack item = ((ScreenHandler) var13).getSlot(var15).getStack();

            if (item.isEmpty()) {
                break;
            }

            if (ItemStack.areItemsAndComponentsEqual(item, (ItemStack) var14)) {
                int count = item.getCount();

                int maxStackSize =
                        ((ScreenHandler) var13)
                                .getSlot(var15)
                                .getMaxItemCount((ItemStack) var14);
                if (count < maxStackSize) {
                    break;
                }
            }

            var15++;
        }

        return true;
    }

    public static boolean $vm$ea339db436cbe430(Object var0) {
        ClientPlayerEntity player = ((MinecraftClient) var0).player;
        EquipmentSlot chest = EquipmentSlot.CHEST;

        boolean var14 = $vm$b2d4caeea46c50a3(player.getEquippedStack(chest));
        boolean var15;
        var15 = !var14;

        return var15;
    }

    public static int $vm$fac8967197aa4a3c(Object var0, int var1, int var2, Object var3) {
        Object var15 = var0;
        int var13 = var1;
        int var14 = var2;

        for (Object var16 = var3; var13 < var14; var13++) {
            ItemStack item = ((ScreenHandler) var15).getSlot(var13).getStack();

            if (((Predicate) var16).test(item)) {
                return var13;
            }
        }

        return -1;
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1949() {
        return WardenSupplyController.RecoveredLambda1949.INSTANCE;
    }

    public static BiConsumer<LootableContainerBlockEntity, String> $vm$lambdaFactory$1950(
            WardenSupplyController var0, MinecraftClient var1) {
        return new WardenSupplyController.RecoveredLambda1950(var0, var1);
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1951() {
        return WardenSupplyController.RecoveredLambda1951.INSTANCE;
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1952() {
        return WardenSupplyController.RecoveredLambda1952.INSTANCE;
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1953() {
        return WardenSupplyController.RecoveredLambda1953.INSTANCE;
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1954() {
        return WardenSupplyController.RecoveredLambda1954.INSTANCE;
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1955() {
        return WardenSupplyController.RecoveredLambda1955.INSTANCE;
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1956() {
        return WardenSupplyController.RecoveredLambda1956.INSTANCE;
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1957() {
        return WardenSupplyController.RecoveredLambda1957.INSTANCE;
    }

    public static Runnable $vm$lambdaFactory$1958(MinecraftClient var0, int var1) {
        return new WardenSupplyController.RecoveredLambda1958(var0, var1);
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1959() {
        return WardenSupplyController.RecoveredLambda1959.INSTANCE;
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1960() {
        return WardenSupplyController.RecoveredLambda1960.INSTANCE;
    }

    public static boolean $vm$access$2071(ItemStack var0) {
        return 方峡(var0);
    }

    public static void $vm$access$2072(
            WardenSupplyController var0,
            MinecraftClient var1,
            LootableContainerBlockEntity var2,
            String var3) {
        var0.lambda$tick$0(var1, var2, var3);
    }

    public static boolean $vm$access$2073(ItemStack var0) {
        return 方峵(var0);
    }

    public static void $vm$access$2074(MinecraftClient var0, int var1) {
        lambda$equip$0(var0, var1);
    }

    public static enum Mode {
        deposit,
        supply;

        public static Object $vm$64adc1ce634bf569(Object var0) {
            Enum var12 = Enum.valueOf(WardenSupplyController.Mode.class, (String) var0);
            return (WardenSupplyController.Mode) var12;
        }

        public static Object $vm$9e3f61d03b8c6b02() {
            return (WardenSupplyController.Mode[]) ((Object) values().clone());
        }

        public static Object $vm$b08c86c0eff8324e() {
            WardenSupplyController.Mode[] var10 = new WardenSupplyController.Mode[2];

            WardenSupplyController.Mode deposit2 = deposit;
            var10[0] = deposit2;

            WardenSupplyController.Mode supply2 = supply;
            var10[1] = supply2;
            return var10;
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1949 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1949 INSTANCE =
                new WardenSupplyController.RecoveredLambda1949();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2071((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1950 implements BiConsumer {
        private final WardenSupplyController capture0;
        private final MinecraftClient capture1;

        public RecoveredLambda1950(WardenSupplyController var1, MinecraftClient var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public void accept(Object var1, Object var2) {
            WardenSupplyController.$vm$access$2072(
                    this.capture0,
                    this.capture1,
                    (LootableContainerBlockEntity) var1,
                    (String) var2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1951 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1951 INSTANCE =
                new WardenSupplyController.RecoveredLambda1951();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2071((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1952 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1952 INSTANCE =
                new WardenSupplyController.RecoveredLambda1952();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2071((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1953 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1953 INSTANCE =
                new WardenSupplyController.RecoveredLambda1953();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2071((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1954 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1954 INSTANCE =
                new WardenSupplyController.RecoveredLambda1954();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2071((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1955 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1955 INSTANCE =
                new WardenSupplyController.RecoveredLambda1955();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2073((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1956 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1956 INSTANCE =
                new WardenSupplyController.RecoveredLambda1956();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2071((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1957 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1957 INSTANCE =
                new WardenSupplyController.RecoveredLambda1957();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2073((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1958 implements Runnable {
        private final MinecraftClient capture0;
        private final int capture1;

        public RecoveredLambda1958(MinecraftClient var1, int var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public void run() {
            WardenSupplyController.$vm$access$2074(this.capture0, this.capture1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1959 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1959 INSTANCE =
                new WardenSupplyController.RecoveredLambda1959();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2071((ItemStack) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1960 implements Predicate {
        public static final WardenSupplyController.RecoveredLambda1960 INSTANCE =
                new WardenSupplyController.RecoveredLambda1960();

        @Override
        public boolean test(Object var1) {
            return WardenSupplyController.$vm$access$2073((ItemStack) var1);
        }
    }

    public static enum Stage {
        deposit,
        supplies,
        equip,
        activate,
        flight,
        complete;

        public static Object $vm$23923f76c8c06d9f(Object var0) {
            Enum var12 = Enum.valueOf(WardenSupplyController.Stage.class, (String) var0);
            return (WardenSupplyController.Stage) var12;
        }

        public static Object $vm$9147b3cf935ece71() {
            return (WardenSupplyController.Stage[]) ((Object) values().clone());
        }

        public static Object $vm$5f43efa21993da94() {
            WardenSupplyController.Stage[] var10 = new WardenSupplyController.Stage[6];

            WardenSupplyController.Stage deposit2 = deposit;
            var10[0] = deposit2;

            WardenSupplyController.Stage supplies2 = supplies;
            var10[1] = supplies2;

            WardenSupplyController.Stage equip2 = equip;
            var10[2] = equip2;

            WardenSupplyController.Stage activate2 = activate;
            var10[3] = activate2;

            WardenSupplyController.Stage flight2 = flight;
            var10[4] = flight2;

            WardenSupplyController.Stage complete2 = complete;
            var10[5] = complete2;
            return var10;
        }
    }
}
