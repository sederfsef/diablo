package diadlo.module.impl.misc.autowarden;

import java.lang.reflect.Array;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class WardenChestLooter {
    private static final Object 字椰;
    private final MillisTimer 字椱;
    private final MillisTimer 字椲;
    private final MillisTimer 字椳;
    private final MillisTimer 字椴;
    private final MillisTimer 字椵;
    private final MillisTimer 字椶;
    private volatile boolean active;
    private volatile int 字椸;
    private int 字椹;
    private long[] 字椺;
    private int 字椻;
    private int 字椼;
    private boolean 字椽;
    private boolean 字椾;
    private boolean 字椿;
    private boolean 字楀;
    private Object chestPosition;
    private int targetAnarchy;
    private int openingCycle;
    private int 字楄;
    private String statusMessage;

    public WardenChestLooter() {
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椱 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椲 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椳 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椴 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椵 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椶 = new MillisTimer();

        this.字椸 = -1;

        this.字椻 = -1;

        this.statusMessage = "";
    }

    public void start(Vec3d chestPosition, int anarchy, int openingCycle) {
        startBody(this, chestPosition, anarchy, openingCycle);
    }

    public boolean active() {
        return activeBody(this);
    }

    public boolean 方峄() {
        return $vm$4269002d3efc0c2a(this);
    }

    public boolean 方岽() {
        return $vm$b0312caf8552aea7(this);
    }

    public boolean 方岷(int var1) {
        return $vm$c58d85250c43acb5(this, var1);
    }

    public boolean 方峂() {
        return $vm$ffa69fbfdfa960ee(this);
    }

    public boolean 方峁() {
        return $vm$e0d83dd3d12e5e01(this);
    }

    public boolean 方峀() {
        return $vm$8f5db7be9a6ad311(this);
    }

    public String status() {
        return (String) statusBody(this);
    }

    public void 方岿(boolean var1) {
        $vm$feb792586a004624(this, var1);
    }

    public boolean 方岻() {
        return $vm$ecc26beb5cf7c3d4(this);
    }

    public Vec3d chestPosition() {
        return (Vec3d) chestPositionBody(this);
    }

    public int anarchy() {
        return anarchyBody(this);
    }

    public int openingCycle() {
        return openingCycleBody(this);
    }

    public void 方岾(MinecraftClient var1, Packet var2) {
        $vm$c96f45da2bc249b6(this, var1, var2);
    }

    public boolean 方峃(MinecraftClient var1) {
        return $vm$bb0a04adc3beddc1(this, var1);
    }

    public void cancel(MinecraftClient var1) {
        cancelBody(this, var1);
    }

    static {
        Logger logger = LoggerFactory.getLogger("nightix/auto-warden");
        字椰 = logger;
    }

    public static boolean activeBody(Object instance) {
        return ((WardenChestLooter) instance).active;
    }

    public static int anarchyBody(Object instance) {
        return ((WardenChestLooter) instance).targetAnarchy;
    }

    public static void cancelBody(Object instance, Object var1) {
        if (((WardenChestLooter) instance).active) {
            $vm$75520cc631e63756(instance, var1);
        }

        ((WardenChestLooter) instance).chestPosition = (Object) null;

        ((WardenChestLooter) instance).字椺 = (long[]) ((Object) null);
    }

    public static void startBody(Object instance, Object var1, int var2, int var3) {
        ((WardenChestLooter) instance).chestPosition = var1;
        ((WardenChestLooter) instance).targetAnarchy = var2;
        ((WardenChestLooter) instance).openingCycle = var3;

        ((WardenChestLooter) instance).字椸 = -1;

        ((WardenChestLooter) instance).字椹 = 0;

        ((WardenChestLooter) instance).字椻 = -1;

        ((WardenChestLooter) instance).字椽 = false;

        ((WardenChestLooter) instance).字椾 = false;

        ((WardenChestLooter) instance).字椿 = false;

        ((WardenChestLooter) instance).字楀 = false;

        ((WardenChestLooter) instance).字楄 = 0;

        ((WardenChestLooter) instance).statusMessage = "";

        MillisTimer.resetBody(((WardenChestLooter) instance).字椱);

        MillisTimer.resetBody(((WardenChestLooter) instance).字椴);

        MillisTimer.setElapsedMillisBody(((WardenChestLooter) instance).字椶, 60L);

        ((WardenChestLooter) instance).active = true;
    }

    public static int openingCycleBody(Object instance) {
        return ((WardenChestLooter) instance).openingCycle;
    }

    public static boolean $vm$c58d85250c43acb5(Object var0, int var1) {
        return ((WardenChestLooter) var0).active && (((WardenChestLooter) var0).字楄 > 0 && var1 > 0);
    }

    public static Object statusBody(Object instance) {
        return ((WardenChestLooter) instance).statusMessage;
    }

    public static boolean $vm$ecc26beb5cf7c3d4(Object var0) {
        return ((WardenChestLooter) var0).字椿;
    }

    public static Object chestPositionBody(Object instance) {
        return ((WardenChestLooter) instance).chestPosition;
    }

    public static boolean $vm$b0312caf8552aea7(Object var0) {
        return ((WardenChestLooter) var0).active;
    }

    public static void $vm$c96f45da2bc249b6(Object var0, Object var1, Object var2) {
        try {
            if (((WardenChestLooter) var0).active) {
                if (((MinecraftClient) var1).player != null) {
                    boolean var17 = var2 instanceof OpenScreenS2CPacket;
                    if (var17) {
                        OpenScreenS2CPacket var18 = (OpenScreenS2CPacket) var2;

                        ScreenHandler containerMenu =
                                ((MinecraftClient) var1).player.currentScreenHandler;

                        PlayerScreenHandler inventoryMenu = ((MinecraftClient) var1).player.playerScreenHandler;
                        int var26;
                        if (containerMenu != inventoryMenu) {
                            var26 = ((DefaultedList) containerMenu.slots).size() - 36;
                        } else {
                            var26 = 0;
                        }

                        int containerId = var18.getSyncId();
                        int var28 = ((WardenChestLooter) var0).字椸;
                        if (containerId != var28 && var26 > 0) {
                            if (((WardenChestLooter) var0).字椻 < 0) {
                                int var30 = $vm$68e7818e380c3ba3(var1);
                                ((WardenChestLooter) var0).字椻 = var30;
                                int var32 = ((WardenChestLooter) var0).字椻;
                                ((WardenChestLooter) var0).字椼 = var32;
                            }

                            ((WardenChestLooter) var0).字椹 = var26;
                            int var34 = ((WardenChestLooter) var0).字椹;
                            long[] var35 = new long[var34];
                            ((WardenChestLooter) var0).字椺 = var35;

                            ((WardenChestLooter) var0).字椽 = false;

                            ((WardenChestLooter) var0).字楀 = false;

                            MillisTimer.resetBody(((WardenChestLooter) var0).字椵);

                            MillisTimer.resetBody(((WardenChestLooter) var0).字椲);

                            MillisTimer.resetBody(((WardenChestLooter) var0).字椳);
                            int containerId2 = var18.getSyncId();
                            ((WardenChestLooter) var0).字椸 = containerId2;
                        }

                        return;
                    }

                    boolean var42 = var2 instanceof InventoryS2CPacket;
                    if (var42) {
                        InventoryS2CPacket var43 =
                                (InventoryS2CPacket) var2;
                        int var44 = var43.syncId();
                        int var45 = ((WardenChestLooter) var0).字椸;
                        if (var44 == var45) {
                            int var47 = ((List) var43.contents()).size();
                            int var48 = ((WardenChestLooter) var0).字椹;
                            if (var47 < var48) {
                                return;
                            }

                            if (!((WardenChestLooter) var0).字椽) {
                                MillisTimer.resetBody(((WardenChestLooter) var0).字椳);

                                MillisTimer.resetBody(((WardenChestLooter) var0).字椵);
                            }

                            ((WardenChestLooter) var0).字椽 = true;

                            MillisTimer.resetBody(((WardenChestLooter) var0).字椲);
                            $vm$5477160a8c0d396f(var0, var1);
                            return;
                        }
                    }

                    boolean var54 = var2 instanceof ScreenHandlerSlotUpdateS2CPacket;
                    if (var54) {
                        ScreenHandlerSlotUpdateS2CPacket var55 =
                                (ScreenHandlerSlotUpdateS2CPacket) var2;
                        int containerId3 = var55.getSyncId();
                        int var57 = ((WardenChestLooter) var0).字椸;
                        if (containerId3 == var57) {
                            if (var55.getSlot() >= 0) {
                                int slot = var55.getSlot();
                                int var60 = ((WardenChestLooter) var0).字椹;
                                if (slot < var60) {
                                    if (!((WardenChestLooter) var0).字椽) {
                                        ((WardenChestLooter) var0).字椽 = true;

                                        MillisTimer.resetBody(((WardenChestLooter) var0).字椳);

                                        MillisTimer.resetBody(((WardenChestLooter) var0).字椵);
                                    }

                                    if (((WardenChestLooter) var0).字椺 != null) {
                                        int slot2 = var55.getSlot();

                                        int length = Array.getLength(((WardenChestLooter) var0).字椺);
                                        if (slot2 < length) {
                                            long[] var69 = ((WardenChestLooter) var0).字椺;
                                            int slot3 = var55.getSlot();

                                            var69[slot3] = 0L;
                                        }
                                    }
                                }
                            }

                            MillisTimer.resetBody(((WardenChestLooter) var0).字椲);
                            $vm$5477160a8c0d396f(var0, var1);
                        } else {
                            if (var55.getSyncId() == 0) {
                                $vm$5477160a8c0d396f(var0, var1);
                            }
                        }
                    }

                    boolean var75 = var2 instanceof SetPlayerInventoryS2CPacket;
                    if (var75) {
                        $vm$5477160a8c0d396f(var0, var1);
                    }

                    return;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void $vm$feb792586a004624(Object var0, boolean var1) {
        if (var1) {
            int var16 = ((WardenChestLooter) var0).字楄 + 1;
            ((WardenChestLooter) var0).字楄 = var16;

            MillisTimer.resetBody(((WardenChestLooter) var0).字椴);
        }
    }

    public static boolean $vm$8f5db7be9a6ad311(Object var0) {
        return ((WardenChestLooter) var0).字椽;
    }

    public static boolean $vm$e0d83dd3d12e5e01(Object var0) {
        return ((WardenChestLooter) var0).字椾;
    }

    public static boolean $vm$ffa69fbfdfa960ee(Object var0) {
        return $vm$4269002d3efc0c2a(var0)
                && (!MillisTimer.hasElapsedBody(((WardenChestLooter) var0).字椱, 2000L))
                && MillisTimer.pollBody(((WardenChestLooter) var0).字椴, 300L);
    }

    public static boolean $vm$bb0a04adc3beddc1(Object var0, Object var1) {
        Object var11 = var0;

        if (!((WardenChestLooter) var0).active) {
            return false;
        } else {
            if ($vm$4269002d3efc0c2a(var0)) {
                if (MillisTimer.hasElapsedBody(((WardenChestLooter) var0).字椱, 2000L)) {
                    return $vm$75520cc631e63756(var0, var1);
                }
            }

            if (((WardenChestLooter) var0).字椸 >= 0) {
                if (!((WardenChestLooter) var0).字椽) {
                    if (MillisTimer.hasElapsedBody(((WardenChestLooter) var0).字椵, 1500L)) {
                        return $vm$75520cc631e63756(var0, var1);
                    }
                }
            }

            if (((WardenChestLooter) var0).字椸 >= 0) {
                int containerId = ((MinecraftClient) var1).player.currentScreenHandler.syncId;
                int var31 = ((WardenChestLooter) var0).字椸;
                if (containerId != var31) {
                    $vm$5477160a8c0d396f(var0, var1);
                    return $vm$75520cc631e63756(var0, var1);
                }
            }

            ScreenHandler containerMenu = ((MinecraftClient) var1).player.currentScreenHandler;

            if (((WardenChestLooter) var0).字椽) {
                PlayerScreenHandler inventoryMenu = ((MinecraftClient) var1).player.playerScreenHandler;
                if (containerMenu != inventoryMenu) {
                    int var39 = ((DefaultedList) containerMenu.slots).size();

                    int var42 = ((WardenChestLooter) var0).字椹 + 36;
                    if (var39 >= var42) {
                        $vm$5477160a8c0d396f(var0, var1);
                        boolean var44 = false;
                        boolean var45 = false;
                        long var46 = System.currentTimeMillis();
                        int var48 = 0;

                        while (true) {
                            int var49 = ((WardenChestLooter) var11).字椹;
                            if (var48 >= var49) {
                                break;
                            }

                            ItemStack item = containerMenu.getSlot(var48).getStack();

                            if (!item.isEmpty()) {
                                if (!WardenLootFilter.shouldDiscard(item)) {
                                    var44 = true;
                                    int var54 = ((WardenChestLooter) var11).字椹;

                                    if ($vm$bfaac74fcee7bba1(containerMenu, var54, item)) {
                                        var45 = true;

                                        long var57 = ((WardenChestLooter) var11).字椺[var48];

                                        if (Long.compare(var46, var57) >= 0) {
                                            if (MillisTimer.hasElapsedBody(
                                                    ((WardenChestLooter) var11).字椶, 45L)) {
                                                long[] var64 = ((WardenChestLooter) var11).字椺;

                                                long var67 = var46 + 250L;
                                                var64[var48] = var67;

                                                MillisTimer.resetBody(
                                                        ((WardenChestLooter) var11).字椶);

                                                MillisTimer.resetBody(
                                                        ((WardenChestLooter) var11).字椲);

                                                ((WardenChestLooter) var11).字楀 = true;

                                                if (((MinecraftClient) var1).interactionManager != null) {
                                                    ClientPlayerInteractionManager gameMode =
                                                            ((MinecraftClient) var1).interactionManager;
                                                    int var74 = ((WardenChestLooter) var11).字椸;

                                                    SlotActionType quickMove =
                                                            SlotActionType.QUICK_MOVE;
                                                    ClientPlayerEntity player = ((MinecraftClient) var1).player;
                                                    gameMode.clickSlot(
                                                            var74, var48, (byte) 0, quickMove,
                                                            player);
                                                }
                                                break;
                                            }
                                        }
                                    }
                                }
                            }

                            var48++;
                        }

                        if (var44) {
                            if (!var45) {
                                ((WardenChestLooter) var11).字椿 = true;
                                return $vm$75520cc631e63756(var11, var1);
                            }

                            if (MillisTimer.hasElapsedBody(((WardenChestLooter) var11).字椳, 5000L)) {
                                ((WardenChestLooter) var11).statusMessage =
                                        "Сервер не подтвердил перенос предметов из сундука";
                                return $vm$75520cc631e63756(var11, var1);
                            }

                            return true;
                        }

                        if (MillisTimer.hasElapsedBody(((WardenChestLooter) var11).字椵, 200L)) {
                            if (MillisTimer.hasElapsedBody(((WardenChestLooter) var11).字椲, 150L)) {
                                return $vm$75520cc631e63756(var11, var1);
                            }
                        }

                        return true;
                    }
                }
            }

            return true;
        }
    }

    public static boolean $vm$4269002d3efc0c2a(Object var0) {
        return ((WardenChestLooter) var0).active && (((WardenChestLooter) var0).字椸 < 0);
    }

    public static void $vm$5477160a8c0d396f(Object var0, Object var1) {
        if (((WardenChestLooter) var0).字椽) {
            if (((MinecraftClient) var1).player != null) {
                int var15;
                label18:
                {
                    label17:
                    {
                        var15 = $vm$68e7818e380c3ba3(var1);

                        if (((WardenChestLooter) var0).字椻 >= 0) {
                            int var17 = ((WardenChestLooter) var0).字椻;
                            if (var15 > var17) {
                                break label17;
                            }
                        }

                        int var18 = ((WardenChestLooter) var0).字椼;
                        if (var15 <= var18) {
                            break label18;
                        }
                    }

                    ((WardenChestLooter) var0).字椾 = true;

                    MillisTimer.resetBody(((WardenChestLooter) var0).字椳);
                }

                ((WardenChestLooter) var0).字椼 = var15;
                return;
            }
        }
    }

    public static int $vm$68e7818e380c3ba3(Object var0) {
        Object var10 = var0;
        int var11 = 0;
        int var12 = 9;

        while (true) {
            if (var12 >= 45) {
                return var11;
            }

            int count =
                    ((MinecraftClient) var10).player.playerScreenHandler.getSlot(var12).getStack().getCount();
            var11 += count;
            var12++;
        }
    }

    public static boolean $vm$75520cc631e63756(Object var0, Object var1) {
        label29:
        {
            if (((WardenChestLooter) var0).字椻 >= 0) {
                if (((MinecraftClient) var1).player != null) {
                    int var15 = $vm$68e7818e380c3ba3(var1);
                    int var17 = ((WardenChestLooter) var0).字椻;
                    boolean var18;
                    var18 = var15 > var17;

                    ((WardenChestLooter) var0).字椾 = var18;
                    break label29;
                }
            }

            $vm$5477160a8c0d396f(var0, var1);
        }

        ((WardenChestLooter) var0).active = false;

        if (!((WardenChestLooter) var0).字椽) {
            Object var21 = 字椰;

            Object[] var24 = new Object[3];

            Object chestPosition = ((WardenChestLooter) var0).chestPosition;
            var24[0] = chestPosition;

            Integer targetAnarchy = ((WardenChestLooter) var0).targetAnarchy;
            var24[1] = targetAnarchy;

            Integer var32 = ((WardenChestLooter) var0).字楄;
            var24[2] = var32;
            ((Logger) var21)
                    .info(
                            "Сундук {} на анархии {}: отправлено попыток открытия {}, содержимое от сервера не получено",
                            var24);
        }

        if (((MinecraftClient) var1).player != null) {
            if (((WardenChestLooter) var0).字椸 >= 0) {
                int containerId = ((MinecraftClient) var1).player.currentScreenHandler.syncId;
                int var38 = ((WardenChestLooter) var0).字椸;
                if (containerId == var38) {
                    ((MinecraftClient) var1).player.closeHandledScreen();
                }
            }
        }

        return false;
    }

    public static boolean $vm$bfaac74fcee7bba1(Object var0, int var1, Object var2) {
        Object var13 = var0;
        int var12 = var1;
        Object var14 = var2;

        if (((ItemStack) var2).isEmpty()) {
            return false;
        } else {
            while (true) {
                int var18 = ((DefaultedList) ((ScreenHandler) var13).slots).size();
                if (var12 >= var18) {
                    return false;
                }

                Slot slot = ((ScreenHandler) var13).getSlot(var12);
                ItemStack item = slot.getStack();

                if (item.isEmpty()) {
                    break;
                }

                if (ItemStack.areItemsAndComponentsEqual(item, (ItemStack) var14)) {
                    int count = item.getCount();
                    int maxStackSize = slot.getMaxItemCount((ItemStack) var14);
                    if (count < maxStackSize) {
                        break;
                    }
                }

                var12++;
            }

            return true;
        }
    }
}
