package diadlo.utils.player;

import net.minecraft.item.ItemStack;

public record InventorySlotResult(int slot, boolean found, ItemStack stack) {
    private static final InventorySlotResult NOT_FOUND_RESULT =
            new InventorySlotResult(-1, false, null);

    public static InventorySlotResult notFound() {
        return NOT_FOUND_RESULT;
    }

    public boolean isHotbar() {
        return this.slot >= 0 && this.slot < 9;
    }
}
