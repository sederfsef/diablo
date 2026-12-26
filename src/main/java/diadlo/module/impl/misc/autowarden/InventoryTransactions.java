package diadlo.module.impl.misc.autowarden;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;

/** Runs inventory-only operations against the current player session. */
final class InventoryTransactions {
    private InventoryTransactions() {}

    static boolean run(MinecraftClient client, Runnable action) {
        if (client == null || client.player == null || client.interactionManager == null
                || client.getNetworkHandler() == null
                || client.player.currentScreenHandler != client.player.playerScreenHandler
                || !client.player.currentScreenHandler.getCursorStack().isEmpty()) return false;
        action.run();
        client.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(client.player.playerScreenHandler.syncId));
        return true;
    }

    static int toMenuSlot(int slot) {
        return slot == 40 ? 45 : slot >= 0 && slot < 9 ? slot + 36 : slot;
    }

    static void click(MinecraftClient client, int slot, int button, SlotActionType action) {
        client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, slot, button, action, client.player);
    }
}
