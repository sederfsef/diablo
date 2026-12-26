package diadlo.module.impl.misc.autowarden;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import net.minecraft.item.ItemStack;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class ContainerTransferSession {
    private final MillisTimer contentTimer;
    private final MillisTimer openRetryTimer;
    private final MillisTimer transferTimer;
    private volatile boolean active;
    private int syncId;
    private int containerSlots;
    private int pendingSlot;
    private ItemStack pendingStack;
    private boolean contentReceived;
    private String failure;

    public ContainerTransferSession() {
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.contentTimer = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.openRetryTimer = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.transferTimer = new MillisTimer();

        this.syncId = -1;

        this.pendingSlot = -1;

        this.pendingStack = ItemStack.EMPTY;

        this.failure = "";
    }

    public void begin() {
        beginBody(this);
    }

    public boolean active() {
        return activeBody(this);
    }

    public boolean ready() {
        return readyBody(this);
    }

    public int containerSlots() {
        return containerSlotsBody(this);
    }

    public String failure() {
        return (String) failureBody(this);
    }

    public boolean pollOpenRetry() {
        return pollOpenRetryBody(this);
    }

    public void onPacket(MinecraftClient minecraft, Packet packet) {
        onPacketBody(this, minecraft, packet);
    }

    public void tick(MinecraftClient minecraft) {
        tickBody(this, minecraft);
    }

    public void quickMove(MinecraftClient minecraft, int slot) {
        quickMoveBody(this, minecraft, slot);
    }

    public void close(MinecraftClient minecraft) {
        closeBody(this, minecraft);
    }

    public void reset(MinecraftClient minecraft) {
        resetBody(this, minecraft);
    }

    public static boolean activeBody(Object instance) {
        return ((ContainerTransferSession) instance).active;
    }

    public static boolean readyBody(Object instance) {
        return ((ContainerTransferSession) instance).active
                && ((ContainerTransferSession) instance).contentReceived
                && (((ContainerTransferSession) instance).pendingSlot < 0);
    }

    public static void resetBody(Object instance, Object minecraft) {
        closeBody(instance, minecraft);

        ((ContainerTransferSession) instance).failure = "";
    }

    public static void beginBody(Object instance) {
        ((ContainerTransferSession) instance).syncId = -1;

        ((ContainerTransferSession) instance).pendingSlot = -1;

        ((ContainerTransferSession) instance).contentReceived = false;
        ItemStack empty = ItemStack.EMPTY;
        ((ContainerTransferSession) instance).pendingStack = empty;

        ((ContainerTransferSession) instance).failure = "";

        MillisTimer.resetBody(((ContainerTransferSession) instance).contentTimer);

        MillisTimer.setElapsedMillisBody(
                ((ContainerTransferSession) instance).openRetryTimer, 250L);

        ((ContainerTransferSession) instance).active = true;
    }

    public static void closeBody(Object instance, Object minecraft) {
        ((ContainerTransferSession) instance).active = false;

        if (((MinecraftClient) minecraft).player != null) {
            if (((ContainerTransferSession) instance).syncId >= 0) {
                int containerId = ((MinecraftClient) minecraft).player.currentScreenHandler.syncId;
                int containerId2 = ((ContainerTransferSession) instance).syncId;
                if (containerId == containerId2) {
                    ((MinecraftClient) minecraft).player.closeHandledScreen();
                }
            }
        }
    }

    public static int containerSlotsBody(Object instance) {
        return ((ContainerTransferSession) instance).containerSlots;
    }

    public static Object failureBody(Object instance) {
        return ((ContainerTransferSession) instance).failure;
    }

    public static void onPacketBody(Object instance, Object minecraft, Object packet) {
        if (((ContainerTransferSession) instance).active) {
            boolean var16 = packet instanceof OpenScreenS2CPacket;
            if (var16) {
                OpenScreenS2CPacket var17 = (OpenScreenS2CPacket) packet;

                ScreenHandler containerMenu = ((MinecraftClient) minecraft).player.currentScreenHandler;
                boolean var20 = containerMenu instanceof GenericContainerScreenHandler;
                if (var20) {
                    GenericContainerScreenHandler var21 = (GenericContainerScreenHandler) containerMenu;
                    int containerId = var17.getSyncId();
                    ((ContainerTransferSession) instance).syncId = containerId;

                    int containerSlots = var21.getRows() * 9;
                    ((ContainerTransferSession) instance).containerSlots = containerSlots;

                    ((ContainerTransferSession) instance).contentReceived = false;

                    ((ContainerTransferSession) instance).pendingSlot = -1;

                    MillisTimer.resetBody(((ContainerTransferSession) instance).contentTimer);
                }
            }

            boolean var29 = packet instanceof InventoryS2CPacket;
            if (var29) {
                InventoryS2CPacket var30 =
                        (InventoryS2CPacket) packet;
                int var31 = var30.syncId();
                int containerId2 = ((ContainerTransferSession) instance).syncId;
                if (var31 == containerId2) {
                    int var34 = ((List) var30.contents()).size();

                    int var38 = ((ContainerTransferSession) instance).containerSlots + 36;
                    boolean contentReceived;
                    contentReceived = var34 >= var38;

                    ((ContainerTransferSession) instance).contentReceived = contentReceived;

                    MillisTimer.resetBody(((ContainerTransferSession) instance).contentTimer);
                }
            }
        }
    }

    public static void quickMoveBody(Object instance, Object minecraft, int slot) {
        if (readyBody(instance)) {
            ((ContainerTransferSession) instance).pendingSlot = slot;

            ItemStack pendingStack =
                    ((MinecraftClient) minecraft).player.currentScreenHandler.getSlot(slot).getStack().copy();
            ((ContainerTransferSession) instance).pendingStack = pendingStack;

            MillisTimer.resetBody(((ContainerTransferSession) instance).transferTimer);
            ClientPlayerEntity player = ((MinecraftClient) minecraft).player;
            int containerId = ((ContainerTransferSession) instance).syncId;

            int stateId = ((MinecraftClient) minecraft).player.currentScreenHandler.getRevision();

            SlotActionType quickMove = SlotActionType.QUICK_MOVE;
            ContainerClickPackets.sendClickWithState(
                    player, containerId, stateId, slot, (byte) 0, quickMove);
        }
    }

    public static boolean pollOpenRetryBody(Object instance) {
        return ((ContainerTransferSession) instance).active
                && (((ContainerTransferSession) instance).syncId < 0)
                && MillisTimer.pollBody(((ContainerTransferSession) instance).openRetryTimer, 250L);
    }

    public static void tickBody(Object instance, Object minecraft) {
        if (((ContainerTransferSession) instance).active) {
            if (((ContainerTransferSession) instance).syncId >= 0) {
                int containerId = ((MinecraftClient) minecraft).player.currentScreenHandler.syncId;
                int containerId2 = ((ContainerTransferSession) instance).syncId;
                if (containerId != containerId2) {
                    failBody(instance, minecraft, "Сундук был закрыт до завершения переноса");
                    return;
                }
            }

            if (!((ContainerTransferSession) instance).contentReceived) {
                if (MillisTimer.hasElapsedBody(
                        ((ContainerTransferSession) instance).contentTimer, 2500L)) {
                    failBody(instance, minecraft, "Сервер не прислал содержимое сундука");
                    return;
                }
            }

            if (((ContainerTransferSession) instance).pendingSlot >= 0) {
                ScreenHandler containerMenu = ((MinecraftClient) minecraft).player.currentScreenHandler;
                int pendingSlot = ((ContainerTransferSession) instance).pendingSlot;

                ItemStack item = containerMenu.getSlot(pendingSlot).getStack();
                ItemStack pendingStack = ((ContainerTransferSession) instance).pendingStack;

                if (!ItemStack.areEqual(item, pendingStack)) {
                    ((ContainerTransferSession) instance).pendingSlot = -1;
                    ItemStack empty = ItemStack.EMPTY;
                    ((ContainerTransferSession) instance).pendingStack = empty;
                } else {
                    if (MillisTimer.hasElapsedBody(
                            ((ContainerTransferSession) instance).transferTimer, 1500L)) {
                        failBody(instance, minecraft, "Сервер не подтвердил перенос предмета");
                    }
                }
            }
        }
    }

    public static void failBody(Object instance, Object minecraft, Object message) {
        ((ContainerTransferSession) instance).failure = (String) message;
        closeBody(instance, minecraft);
    }
}
