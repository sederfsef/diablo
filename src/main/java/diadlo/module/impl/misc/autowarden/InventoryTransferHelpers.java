package diadlo.module.impl.misc.autowarden;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;

/** Inventory-capacity check used before collecting dropped items. */
final class InventoryTransferHelpers {
    private InventoryTransferHelpers() {}

    static boolean canAcceptStack(ClientPlayerEntity player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) return false;
        var handler = player.playerScreenHandler;
        for (int slot = 9; slot < 45 && slot < handler.slots.size(); slot++) {
            ItemStack existing = handler.getSlot(slot).getStack();
            if (existing.isEmpty() || (ItemStack.areItemsAndComponentsEqual(existing, stack)
                    && existing.getCount() < existing.getMaxCount())) return true;
        }
        return false;
    }
}
