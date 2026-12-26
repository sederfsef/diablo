package diadlo.module.impl.misc.autowarden;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.Position;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.entity.ItemEntity;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;

import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class WardenExitController {
    private final MillisTimer 字棸;
    private final MillisTimer 字棹;
    private final MillisTimer 字棺;
    private final MillisTimer 字棻;
    private volatile WardenExitController.Stage stage;
    private Object 字棽;
    private Object 字棾;
    private Object 字棿;
    private Object 字椀;
    private int 字椁;
    private String statusMessage;
    private volatile boolean 字椃;
    private boolean 字椄;
    private int 字椅;
    private final MillisTimer 字椆;
    private final MillisTimer 字椇;
    private long 字椈;
    private boolean 字椉;
    private final List 字椊;

    public WardenExitController() {
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字棸 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字棹 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字棺 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字棻 = new MillisTimer();

        this.stage = WardenExitController.Stage.idle;

        this.statusMessage = "";
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椆 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字椇 = new MillisTimer();
        ClassInitialization.ensureInitialized(ArrayList.class);

        this.字椊 = new ArrayList();
    }

    public boolean leaving() {
        return leavingBody(this);
    }

    public boolean collecting() {
        return collectingBody(this);
    }

    public boolean 方岜() {
        return $vm$09965bad48a4d74f(this);
    }

    public Vec3d 方岗() {
        return (Vec3d) $vm$ee1904ab5a37d01c(this);
    }

    public String 方岘() {
        return (String) $vm$b7880efb16db41fe(this);
    }

    public void reset() {
        resetBody(this);
    }

    public void 方岝(int var1, Vec3d var2) {
        $vm$123e9e5850f2a542(this, var1, var2);
    }

    public void leave(MinecraftClient var1) {
        leaveBody(this, var1);
    }

    public boolean 方岢() {
        return $vm$f43cab2f21b3219c(this);
    }

    public boolean left(MinecraftClient var1, int var2) {
        return leftBody(this, var1, var2);
    }

    public void 方岖() {
        $vm$d11db428dc300bef(this);
    }

    public void pause() {
        pauseBody(this);
    }

    public void 方岛(MinecraftClient var1, Packet var2) {
        $vm$8d3ce41e5d4fd3db(this, var1, var2);
    }

    public WardenExitController.Pickup tick_pickup(MinecraftClient var1) {
        return (WardenExitController.Pickup) tick_pickupBody(this, var1);
    }

    // $VF: synthetic method
    private boolean lambda$tick_pickup$0(ItemEntity var1) {
        return $vm$407813e7526cf8ee(this, var1);
    }

    // $VF: synthetic method
    private static boolean lambda$tick_pickup$1(ItemEntity var0, ItemStack var1) {
        return $vm$a4f498c71dde1b96(var0, var1);
    }

    // $VF: synthetic method
    private void lambda$throw_some$0(List var1, MinecraftClient var2) {
        $vm$2b44dc440fda82ae(this, var1, var2);
    }

    // $VF: synthetic method
    private static Runnable 鮹濗灾(WardenExitController var0, List var1, MinecraftClient var2) {
        return $vm$lambdaFactory$1756(var0, var1, var2);
    }

    // $VF: synthetic method
    private static Predicate<ItemEntity> 奊荿騹(WardenExitController var0) {
        return $vm$lambdaFactory$1757(var0);
    }

    // $VF: synthetic method
    private static Predicate<ItemStack> 孉沔蟾(ItemEntity var0) {
        return $vm$lambdaFactory$1758(var0);
    }

    public static boolean collectingBody(Object instance) {
        WardenExitController.Stage stage = ((WardenExitController) instance).stage;
        WardenExitController.Stage collecting = WardenExitController.Stage.collecting;
        boolean var13;
        var13 = stage == collecting;

        return var13;
    }

    public static void $vm$2b44dc440fda82ae(Object var0, Object var1, Object var2) {
        Object var12 = var0;
        Object var14 = var2;
        Iterator var15 = ((List) var1).iterator();

        while (true) {
            if (!var15.hasNext()) {
                return;
            }

            Object var17 = var15.next();

            int var19 = (Integer) var17;
            ClientPlayerInteractionManager gameMode = ((MinecraftClient) var14).interactionManager;

            SlotActionType var23 = SlotActionType.THROW;
            Object var24 = ((WardenExitController) var12).字棽;
            gameMode.clickSlot((byte) 0, var19, (byte) 1, var23, (PlayerEntity) var24);
        }
    }

    public static boolean $vm$407813e7526cf8ee(Object var0, Object var1) {
        if (!(!((ItemEntity) var1).isRemoved())) return false;
        if (!(!((ItemEntity) var1).getStack().isEmpty())) return false;
        Stream var17 = ((WardenExitController) var0).字椊.stream();
        Predicate var18 = 孉沔蟾((ItemEntity) var1);
        return var17.anyMatch(var18);
    }

    public static boolean $vm$a4f498c71dde1b96(Object var0, Object var1) {
        ItemStack item = ((ItemEntity) var0).getStack();
        return ItemStack.areItemsAndComponentsEqual((ItemStack) var1, item);
    }

    public static void leaveBody(Object instance, Object var1) {
        Object var11 = instance;

        ScreenHandler containerMenu = ((MinecraftClient) var1).player.currentScreenHandler;

        PlayerScreenHandler inventoryMenu = ((MinecraftClient) var1).player.playerScreenHandler;
        if (containerMenu != inventoryMenu) {
            ((WardenExitController) instance).statusMessage =
                    "Инвентарь занят другим окном; выход через /hub отменён";
        } else {
            ClientPlayerEntity player = ((MinecraftClient) var1).player;
            ((WardenExitController) instance).字棽 = player;
            ClientWorld level = ((MinecraftClient) var1).world;
            ((WardenExitController) instance).字棾 = level;
            WardenExitController.Stage stage = WardenExitController.Stage.leaving;
            ((WardenExitController) instance).stage = stage;

            MillisTimer.resetBody(((WardenExitController) instance).字棸);

            ((WardenExitController) instance).statusMessage = "";

            ((WardenExitController) instance).字椊.clear();

            ((WardenExitController) instance).字椄 = false;

            ((WardenExitController) instance).字椅 = 0;

            ((WardenExitController) instance).字椉 = false;

            ((WardenExitController) instance).字椈 = 0L;

            MillisTimer.resetBody(((WardenExitController) instance).字椆);

            ClientPacketDelayBuffer.resetBody(ClientPacketDelayBuffer.INSTANCE);
            int var31 = 0;

            while (true) {
                int var35 =
                        ((DefaultedList)
                                        ((ClientPlayerEntity) ((WardenExitController) var11).字棽)
                                                .playerScreenHandler
                                                .slots)
                                .size();
                if (var31 >= var35) {
                    return;
                }

                ItemStack item =
                        ((ClientPlayerEntity) ((WardenExitController) var11).字棽)
                                .playerScreenHandler
                                .getSlot(var31)
                                .getStack();

                if (!item.isEmpty()) {
                    List var41 = ((WardenExitController) var11).字椊;
                    ItemStack var42 = item.copy();
                    var41.add(var42);
                }

                var31++;
            }
        }
    }

    public static boolean leavingBody(Object instance) {
        WardenExitController.Stage stage = ((WardenExitController) instance).stage;
        WardenExitController.Stage leaving = WardenExitController.Stage.leaving;
        boolean var13;
        var13 = stage == leaving;

        return var13;
    }

    public static boolean leftBody(Object instance, Object var1, int var2) {
        if (!leavingBody(instance)) {
            return true;
        } else {
            if (!((WardenExitController) instance).字椄) {
                Object var18 = ((WardenExitController) instance).字棽;
                ClientPlayerEntity player = ((MinecraftClient) var1).player;
                if (var18 == player) {
                    Object var20 = ((WardenExitController) instance).字棾;
                    ClientWorld level = ((MinecraftClient) var1).world;
                    if (var20 == level) {
                        boolean var6 = $vm$e1b113d58565159b(instance);
                        boolean var23 = var6;
                        if (var23) {
                            if (!((WardenExitController) instance).字椉) {
                                MillisTimer.resetBody(((WardenExitController) instance).字椇);
                            }
                        }

                        boolean var30;
                        label62:
                        {
                            ((WardenExitController) instance).字椉 = var6;
                            if (var23) {
                                if (MillisTimer.hasElapsedBody(
                                        ((WardenExitController) instance).字椇, 300L)) {
                                    var30 = true;
                                    break label62;
                                }
                            }

                            var30 = false;
                        }

                        if (!var30) {
                            if (!MillisTimer.hasElapsedBody(
                                    ((WardenExitController) instance).字棸, 8000L)) {
                                if (!var23) {
                                    if ($vm$0d1829119e916e32(var1)) {
                                        if ($vm$87ffc2ced664e6a4(var1)) {
                                            MillisTimer var37 =
                                                    ((WardenExitController) instance).字椆;
                                            long var38 = ((WardenExitController) instance).字椈;

                                            if (MillisTimer.hasElapsedBody(var37, var38)) {
                                                ScreenHandler containerMenu =
                                                        ((MinecraftClient) var1).player.currentScreenHandler;

                                                PlayerScreenHandler inventoryMenu =
                                                        ((MinecraftClient) var1).player.playerScreenHandler;
                                                if (containerMenu == inventoryMenu) {
                                                    $vm$056811a6558d1074(instance, var1);
                                                }
                                            }
                                        }
                                    }
                                }

                                return false;
                            }
                        }

                        ((WardenExitController) instance).字椄 = true;
                        $vm$ea51d97b2eca58cb(instance, var1);

                        MillisTimer.resetBody(((WardenExitController) instance).字棸);
                        return false;
                    }
                }
            }

            Object var49 = ((WardenExitController) instance).字棽;
            ClientPlayerEntity player2 = ((MinecraftClient) var1).player;
            if (var49 == player2) {
                Object var51 = ((WardenExitController) instance).字棾;
                ClientWorld level2 = ((MinecraftClient) var1).world;
                if (var51 == level2) {
                    int var53 = ((WardenExitController) instance).字椁;
                    if (var2 == var53) {
                        Vec3d var55 = ((MinecraftClient) var1).player.getEntityPos();
                        Object var56 = ((WardenExitController) instance).字棿;
                        double var57 = var55.squaredDistanceTo((Vec3d) var56);

                        int var61 =
                                var57 != 256.0
                                        ? (!Double.isNaN(var57) && !Double.isNaN(256.0)
                                                ? Double.compare(var57, 256.0)
                                                : -1)
                                        : 0;
                        if (var61 <= 0) {
                            if (MillisTimer.hasElapsedBody(
                                    ((WardenExitController) instance).字棸, 15000L)) {
                                ((WardenExitController) instance).statusMessage =
                                        "Сервер не подтвердил выход через /hub";
                                return false;
                            }

                            if (MillisTimer.hasElapsedBody(
                                    ((WardenExitController) instance).字棹, 1200L)) {
                                $vm$ea51d97b2eca58cb(instance, var1);
                            }

                            return false;
                        }
                    }
                }
            }

            WardenExitController.Stage stage = WardenExitController.Stage.waiting;
            ((WardenExitController) instance).stage = stage;

            ((WardenExitController) instance).字棽 = (Object) null;

            ((WardenExitController) instance).字棾 = (Object) null;
            return true;
        }
    }

    public static void pauseBody(Object instance) {
        if (collectingBody(instance)) {
            WardenExitController.Stage stage = WardenExitController.Stage.waiting;
            ((WardenExitController) instance).stage = stage;
        }

        ((WardenExitController) instance).字椀 = (Object) null;
    }

    public static void resetBody(Object instance) {
        WardenExitController.Stage stage = WardenExitController.Stage.idle;
        ((WardenExitController) instance).stage = stage;

        ((WardenExitController) instance).字棽 = (Object) null;

        ((WardenExitController) instance).字棾 = (Object) null;

        ((WardenExitController) instance).字棿 = (Object) null;

        ((WardenExitController) instance).字椀 = (Object) null;

        ((WardenExitController) instance).statusMessage = "";

        ((WardenExitController) instance).字椊.clear();
    }

    public static void $vm$d11db428dc300bef(Object var0) {
        if ($vm$09965bad48a4d74f(var0)) {
            WardenExitController.Stage stage = WardenExitController.Stage.collecting;
            ((WardenExitController) var0).stage = stage;

            ((WardenExitController) var0).字椀 = (Object) null;

            ((WardenExitController) var0).字椃 = false;

            MillisTimer.resetBody(((WardenExitController) var0).字棸);

            MillisTimer.resetBody(((WardenExitController) var0).字棺);

            MillisTimer.resetBody(((WardenExitController) var0).字棻);
        }
    }

    public static Object $vm$ee1904ab5a37d01c(Object var0) {
        return ((WardenExitController) var0).字椀;
    }

    public static Object $vm$b7880efb16db41fe(Object var0) {
        return ((WardenExitController) var0).statusMessage;
    }

    public static void $vm$8d3ce41e5d4fd3db(Object var0, Object var1, Object var2) {
        if (collectingBody(var0)) {
            boolean var16 = var2 instanceof ItemPickupAnimationS2CPacket;
            if (var16) {
                int playerId = ((ItemPickupAnimationS2CPacket) var2).getCollectorEntityId();

                int id = ((MinecraftClient) var1).player.getId();
                if (playerId == id) {
                    MillisTimer.resetBody(((WardenExitController) var0).字棻);

                    MillisTimer.resetBody(((WardenExitController) var0).字棺);

                    ((WardenExitController) var0).字椃 = true;
                }
            }
        }
    }

    public static boolean $vm$09965bad48a4d74f(Object var0) {
        WardenExitController.Stage stage = ((WardenExitController) var0).stage;
        WardenExitController.Stage idle = WardenExitController.Stage.idle;
        boolean var13;
        var13 = stage != idle;

        return var13;
    }

    public static void $vm$123e9e5850f2a542(Object var0, int var1, Object var2) {
        ((WardenExitController) var0).字椁 = var1;
        ((WardenExitController) var0).字棿 = var2;
        WardenExitController.Stage stage = WardenExitController.Stage.waiting;
        ((WardenExitController) var0).stage = stage;

        ((WardenExitController) var0).statusMessage = "";
    }

    public static boolean $vm$f43cab2f21b3219c(Object var0) {
        return leavingBody(var0) && (!((WardenExitController) var0).字椄);
    }

    public static Object tick_pickupBody(Object instance, Object var1) {
        Object var12 = var1;

        ((WardenExitController) instance).字椀 = (Object) null;

        if (!collectingBody(instance)) {
            return WardenExitController.Pickup.waiting;
        } else {
            if (((WardenExitController) instance).字椃) {
                if ($vm$9b9370d0b0276a1d(instance, var1)) {
                    return $vm$201a00733f6c5309(instance);
                }
            }

            ClientWorld level = ((MinecraftClient) var1).world;

            BlockPos var21 = BlockPos.ofFloored((Position) ((WardenExitController) instance).字棿);

            if (!level.isChunkLoaded(var21)) {
                return WardenExitController.Pickup.waiting;
            } else {
                ClassInitialization.ensureInitialized(Box.class);
                Object var24 = ((WardenExitController) instance).字棿;
                Object var25 = ((WardenExitController) instance).字棿;

                Box var29 = new Box((Vec3d) var24, (Vec3d) var25).expand(8.0);
                ClientWorld level2 = ((MinecraftClient) var1).world;
                Class<ItemEntity> var31 = ItemEntity.class;
                Predicate var32 = 奊荿騹((WardenExitController) instance);
                List entitiesOfClass = level2.getEntitiesByClass(var31, var29, var32);

                if (entitiesOfClass.isEmpty()) {
                    if (((WardenExitController) instance).字椃) {
                        if (!MillisTimer.hasElapsedBody(
                                ((WardenExitController) instance).字棺, 250L)) {
                            return WardenExitController.Pickup.waiting;
                        }
                    } else {
                        if (!MillisTimer.hasElapsedBody(
                                ((WardenExitController) instance).字棸, 1200L)) {
                            return WardenExitController.Pickup.waiting;
                        }
                    }

                    return $vm$201a00733f6c5309(instance);
                } else {
                    MillisTimer.resetBody(((WardenExitController) instance).字棺);
                    ItemEntity var47 = null;
                    double positiveInfinity = Double.POSITIVE_INFINITY;
                    Iterator var50 = entitiesOfClass.iterator();

                    while (true) {
                        if (!var50.hasNext()) {
                            if (var47 == null) {
                                pauseBody(instance);
                                return WardenExitController.Pickup.full;
                            }

                            Vec3d var63 = var47.getEntityPos();
                            ((WardenExitController) instance).字椀 = var63;

                            if (MillisTimer.hasElapsedBody(
                                    ((WardenExitController) instance).字棻, 15000L)) {
                                ((WardenExitController) instance).statusMessage =
                                        "Не удалось подобрать оставшиеся ресурсы на точке дома";
                                return WardenExitController.Pickup.failed;
                            }

                            return WardenExitController.Pickup.waiting;
                        }

                        Object var52 = var50.next();
                        ItemEntity var53 = (ItemEntity) var52;
                        ClientPlayerEntity player = ((MinecraftClient) var12).player;
                        ItemStack item = var53.getStack();

                        if (InventoryTransferHelpers.canAcceptStack(player, item)) {
                            Vec3d var58 = ((MinecraftClient) var12).player.getEntityPos();
                            double var59 = var53.squaredDistanceTo(var58);
                            int var61 =
                                    var59 != positiveInfinity
                                            ? (!Double.isNaN(var59)
                                                            && !Double.isNaN(positiveInfinity)
                                                    ? Double.compare(var59, positiveInfinity)
                                                    : 1)
                                            : 0;
                            if (var61 < 0) {
                                var47 = var53;
                                positiveInfinity = var59;
                            }
                        }
                    }
                }
            }
        }
    }

    public static void $vm$056811a6558d1074(Object var0, Object var1) {
        Object var11 = var0;
        ThreadLocalRandom var13 = ThreadLocalRandom.current();

        int var15 = var13.nextInt((byte) 10);

        byte var17;
        if (var15 < 7) {
            var17 = 1;
        } else {
            var17 = 2;
        }

        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var18 = new ArrayList();
        int var19 = 1;

        while (true) {
            int var23 =
                    ((DefaultedList)
                                    ((ClientPlayerEntity) ((WardenExitController) var11).字棽)
                                            .playerScreenHandler
                                            .slots)
                            .size();
            if (var19 >= var23) {
                break;
            }

            if (var18.size() >= var17) {
                break;
            }

            if (!((ClientPlayerEntity) ((WardenExitController) var11).字棽)
                    .playerScreenHandler
                    .getSlot(var19)
                    .getStack()
                    .isEmpty()) {
                Integer var30 = var19;
                var18.add(var30);
            }

            var19++;
        }

        if (!var18.isEmpty()) {
            Runnable var33 = 鮹濗灾((WardenExitController) var11, var18, (MinecraftClient) var1);

            if (InventoryTransactions.run((MinecraftClient) var1, var33)) {
                int var38 = ((WardenExitController) var11).字椅 + 1;
                ((WardenExitController) var11).字椅 = var38;

                MillisTimer.resetBody(((WardenExitController) var11).字椆);

                int var42 = var13.nextInt((byte) 60);

                long var44 = 55 + var42;
                ((WardenExitController) var11).字椈 = var44;
            }
        }
    }

    public static boolean $vm$0d1829119e916e32(Object var0) {
        float var13 = ((diadlo.mixin.ClientPlayerRotationAccessor) ((MinecraftClient) var0).player).diadlo$getLastSentPitch();

        int var15 =
                var13 != 89.0F
                        ? (!Float.isNaN(var13) && !Float.isNaN(89.0F)
                                ? Float.compare(var13, 89.0F)
                                : -1)
                        : 0;
        return (var15 >= 0) && RotationController.方徆(((MinecraftClient) var0).player);
    }

    public static Object $vm$201a00733f6c5309(Object var0) {
        WardenExitController.Stage stage = WardenExitController.Stage.idle;
        ((WardenExitController) var0).stage = stage;

        ((WardenExitController) var0).字棿 = (Object) null;

        ((WardenExitController) var0).字椊.clear();
        return WardenExitController.Pickup.complete;
    }

    public static boolean $vm$87ffc2ced664e6a4(Object var0) {
        Vec3d deltaMovement = ((MinecraftClient) var0).player.getVelocity();

        if (!((MinecraftClient) var0).player.isOnGround()) return false;
        if (!(!((MinecraftClient) var0).player.getAbilities().flying)) return false;
        double x = deltaMovement.x;
        double x2 = deltaMovement.x;
        double var22 = x * x2;
        double z = deltaMovement.z;
        double z2 = deltaMovement.z;
        double var28 = z * z2;
        double var30 = var22 + var28;
        int var34 =
                var30 != 1.0E-4
                        ? (!Double.isNaN(var30) && !Double.isNaN(1.0E-4)
                                ? Double.compare(var30, 1.0E-4)
                                : 1)
                        : 0;
        return var34 < 0;
    }

    public static boolean $vm$9b9370d0b0276a1d(Object var0, Object var1) {
        Object var11 = var0;
        Object var12 = var1;

        Iterator var14 = ((WardenExitController) var0).字椊.iterator();

        label40:
        while (true) {
            if (!var14.hasNext()) {
                return true;
            }

            Object var16 = var14.next();
            ItemStack var17 = (ItemStack) var16;
            int var18 = 0;
            int var19 = 0;

            Iterator var21 = ((WardenExitController) var11).字椊.iterator();

            while (true) {
                if (!var21.hasNext()) {
                    int var27 = 0;

                    while (true) {
                        int var31 =
                                ((DefaultedList) ((MinecraftClient) var12).player.playerScreenHandler.slots)
                                        .size();
                        if (var27 >= var31) {
                            if (var19 < var18) {
                                break label40;
                            }
                            continue label40;
                        }

                        ItemStack item =
                                ((MinecraftClient) var12).player.playerScreenHandler.getSlot(var27).getStack();

                        if (!item.isEmpty()) {
                            if (ItemStack.areItemsAndComponentsEqual(item, var17)) {
                                int count = item.getCount();
                                var19 += count;
                            }
                        }

                        var27++;
                    }
                }

                Object var23 = var21.next();
                ItemStack var24 = (ItemStack) var23;

                if (ItemStack.areItemsAndComponentsEqual(var24, var17)) {
                    int count2 = var24.getCount();
                    var18 += count2;
                }
            }
        }

        return false;
    }

    public static boolean $vm$e1b113d58565159b(Object var0) {
        Object var10 = var0;
        int var11 = 1;

        while (true) {
            int var15 =
                    ((DefaultedList)
                                    ((ClientPlayerEntity) ((WardenExitController) var10).字棽)
                                            .playerScreenHandler
                                            .slots)
                            .size();
            if (var11 >= var15) {
                return true;
            }

            if (!((ClientPlayerEntity) ((WardenExitController) var10).字棽)
                    .playerScreenHandler
                    .getSlot(var11)
                    .getStack()
                    .isEmpty()) {
                return false;
            }

            var11++;
        }
    }

    public static void $vm$ea51d97b2eca58cb(Object var0, Object var1) {
        WardenCommandSender.send((MinecraftClient) var1, "hub");

        ContainerClickPackets.closeContainer(((MinecraftClient) var1).player, (byte) 0);

        MillisTimer.resetBody(((WardenExitController) var0).字棹);
    }

    public static Runnable $vm$lambdaFactory$1756(
            WardenExitController var0, List var1, MinecraftClient var2) {
        return new WardenExitController.RecoveredLambda1756(var0, var1, var2);
    }

    public static Predicate<ItemEntity> $vm$lambdaFactory$1757(WardenExitController var0) {
        return new WardenExitController.RecoveredLambda1757(var0);
    }

    public static Predicate<ItemStack> $vm$lambdaFactory$1758(ItemEntity var0) {
        return new WardenExitController.RecoveredLambda1758(var0);
    }

    public static void $vm$access$1919(WardenExitController var0, List var1, MinecraftClient var2) {
        var0.lambda$throw_some$0(var1, var2);
    }

    public static boolean $vm$access$1920(WardenExitController var0, ItemEntity var1) {
        return var0.lambda$tick_pickup$0(var1);
    }

    public static boolean $vm$access$1921(ItemEntity var0, ItemStack var1) {
        return lambda$tick_pickup$1(var0, var1);
    }

    public static enum Pickup {
        waiting,
        complete,
        full,
        failed;

        public static Object $vm$695b79ba5c58fe90(Object var0) {
            Enum var12 = Enum.valueOf(WardenExitController.Pickup.class, (String) var0);
            return (WardenExitController.Pickup) var12;
        }

        public static Object $vm$d46e5bfc0a73bf67() {
            return (WardenExitController.Pickup[]) ((Object) values().clone());
        }

        public static Object $vm$243312ceac770714() {
            WardenExitController.Pickup[] var10 = new WardenExitController.Pickup[4];

            WardenExitController.Pickup waiting2 = waiting;
            var10[0] = waiting2;

            WardenExitController.Pickup complete2 = complete;
            var10[1] = complete2;

            WardenExitController.Pickup full2 = full;
            var10[2] = full2;

            WardenExitController.Pickup failed2 = failed;
            var10[3] = failed2;
            return var10;
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1756 implements Runnable {
        private final WardenExitController capture0;
        private final List capture1;
        private final MinecraftClient capture2;

        public RecoveredLambda1756(WardenExitController var1, List var2, MinecraftClient var3) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
        }

        @Override
        public void run() {
            WardenExitController.$vm$access$1919(this.capture0, this.capture1, this.capture2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1757 implements Predicate {
        private final WardenExitController capture0;

        public RecoveredLambda1757(WardenExitController var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenExitController.$vm$access$1920(this.capture0, (ItemEntity) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1758 implements Predicate {
        private final ItemEntity capture0;

        public RecoveredLambda1758(ItemEntity var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return WardenExitController.$vm$access$1921(this.capture0, (ItemStack) var1);
        }
    }

    public static enum Stage {
        idle,
        leaving,
        waiting,
        collecting;

        public static Object $vm$001059dc9714fe70(Object var0) {
            Enum var12 = Enum.valueOf(WardenExitController.Stage.class, (String) var0);
            return (WardenExitController.Stage) var12;
        }

        public static Object $vm$2515996f4cfa6e48() {
            return (WardenExitController.Stage[]) ((Object) values().clone());
        }

        public static Object $vm$cf117b0582396e6d() {
            WardenExitController.Stage[] var10 = new WardenExitController.Stage[4];

            WardenExitController.Stage idle2 = idle;
            var10[0] = idle2;

            WardenExitController.Stage leaving2 = leaving;
            var10[1] = leaving2;

            WardenExitController.Stage waiting2 = waiting;
            var10[2] = waiting2;

            WardenExitController.Stage collecting2 = collecting;
            var10[3] = collecting2;
            return var10;
        }
    }
}
