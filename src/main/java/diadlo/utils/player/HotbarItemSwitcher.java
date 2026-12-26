package diadlo.utils.player;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;

import java.util.Arrays;
import java.util.List;

public final class HotbarItemSwitcher {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static InventorySlotResult findInHotbar(Item item) {
        if (mc.player == null) {
            return InventorySlotResult.notFound();
        } else {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.getItem() == item && stack.getDamage() < 430) {
                    return new InventorySlotResult(i, true, stack);
                }
            }

            return InventorySlotResult.notFound();
        }
    }

    public static InventorySlotResult findInHotbar(List<Item> items) {
        if (mc.player == null) {
            return InventorySlotResult.notFound();
        } else {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (items.contains(stack.getItem()) && stack.getDamage() < 430) {
                    return new InventorySlotResult(i, true, stack);
                }
            }

            return InventorySlotResult.notFound();
        }
    }

    public static InventorySlotResult findInHotbar(Item... items) {
        return findInHotbar(Arrays.asList(items));
    }

    public static InventorySlotResult findInInventory(Item item) {
        if (mc.player == null) {
            return InventorySlotResult.notFound();
        } else {
            ItemStack offhand = mc.player.getOffHandStack();
            if (offhand != null && offhand.getItem() == item && offhand.getDamage() < 430) {
                return new InventorySlotResult(-2, true, offhand);
            } else {
                for (int i = 36; i >= 0; i--) {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    if (stack.getItem() == item && stack.getDamage() < 430) {
                        int slot = i < 9 ? i + 36 : i;
                        return new InventorySlotResult(slot, true, stack);
                    }
                }

                return InventorySlotResult.notFound();
            }
        }
    }

    public static void setSelectedSlot(int slot) {
        if (mc.player != null
                && mc.getNetworkHandler() != null
                && mc.player.getInventory().selectedSlot != slot) {
            mc.player.getInventory().selectedSlot = slot;
        }
    }

    public static void sendSelectedSlotPacket(int slot) {
        if (mc.player != null && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    public static void sendPacket(Packet<?> packet) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(packet);
        }
    }

    public static void clickSlot(int slot, SlotActionType actionType) {
        if (slot != -1 && mc.interactionManager != null && mc.player != null) {
            mc.interactionManager.clickSlot(
                    mc.player.playerScreenHandler.syncId, slot, 0, actionType, mc.player);
        }
    }

    public static void clickSlot(int slot, int button, SlotActionType actionType) {
        if (slot != -1 && mc.interactionManager != null && mc.player != null) {
            mc.interactionManager.clickSlot(
                    mc.player.playerScreenHandler.syncId, slot, button, actionType, mc.player);
        }
    }

    private HotbarItemSwitcher() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }
}
