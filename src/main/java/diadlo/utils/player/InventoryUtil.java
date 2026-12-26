package diadlo.utils.player;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;

import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;

import diadlo.event.impl.EventPacket;
import diadlo.utils.other.IMinecraft;

public class InventoryUtil implements IMinecraft {
    public static int getSlot(Item item) {
        if (mc != null && mc.player != null) {
            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty() && stack.getItem() == item) {
                    return i;
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    public static int getSlotInInventoryOrHotbar(Item item, boolean inHotBar) {
        if (mc != null && mc.player != null) {
            int firstSlot = inHotBar ? 0 : 9;
            int lastSlot = inHotBar ? 9 : 36;

            for (int i = firstSlot; i < lastSlot; i++) {
                if (mc.player.getInventory().getStack(i).getItem() == item) {
                    return i;
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    public static boolean isOnHotBar(int index) {
        return index >= 0 && index < 9;
    }

    public static int findEmptySlot(boolean inHotBar) {
        if (mc != null && mc.player != null) {
            int start = inHotBar ? 0 : 9;
            int end = inHotBar ? 9 : 36;

            for (int i = start; i < end; i++) {
                if (mc.player.getInventory().getStack(i).isEmpty()) {
                    return i;
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    public static int findEmptyInventorySlot() {
        return findEmptySlot(false);
    }

    public static boolean isChestplate(ItemStack stack) {
        if (stack != null && !stack.isEmpty() && !stack.isOf(Items.ELYTRA)) {
            EquippableComponent eq = (EquippableComponent) stack.get(DataComponentTypes.EQUIPPABLE);
            return eq != null && eq.slot() == EquipmentSlot.CHEST;
        } else {
            return false;
        }
    }

    public static int getChestPlateSlot() {
        if (mc != null && mc.player != null) {
            for (int i = 0; i < 36; i++) {
                ItemStack itemStack = mc.player.getInventory().getStack(i);
                if (isChestplate(itemStack)) {
                    return i;
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    public static void pickupItem(int slot, int button) {
        if (mc.player != null && mc.interactionManager != null) {
            int syncId =
                    mc.player.currentScreenHandler != null
                            ? mc.player.currentScreenHandler.syncId
                            : 0;
            mc.interactionManager.clickSlot(syncId, slot, button, SlotActionType.PICKUP, mc.player);
        }
    }

    public static void swapItem(int from, int to) {
        if (mc.player != null && mc.interactionManager != null && from != to) {
            int syncId =
                    mc.player.currentScreenHandler != null
                            ? mc.player.currentScreenHandler.syncId
                            : 0;
            int invFrom = from < 9 ? from + 36 : from;
            mc.interactionManager.clickSlot(syncId, invFrom, to, SlotActionType.SWAP, mc.player);
        }
    }

    public static void moveToArmor(int fromSlot, int armorSlot) {
        if (mc.player != null && mc.interactionManager != null) {
            int syncId =
                    mc.player.currentScreenHandler != null
                            ? mc.player.currentScreenHandler.syncId
                            : 0;
            int invFrom = fromSlot < 9 ? fromSlot + 36 : fromSlot;
            mc.interactionManager.clickSlot(syncId, invFrom, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(syncId, armorSlot, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(syncId, invFrom, 0, SlotActionType.PICKUP, mc.player);
        }
    }

    public static void inventorySwapClick(Item item) {
        if (mc.player != null && mc.interactionManager != null) {
            int slot = getSlot(item);
            if (slot != -1) {
                int currentSlot = mc.player.getInventory().selectedSlot;
                boolean isInHotbar = slot < 9;
                if (isInHotbar && slot == currentSlot) {
                    useItemInHand();
                } else if (isInHotbar) {
                    swapAndUseItem(slot, currentSlot);
                } else {
                    int hotbarSlot = currentSlot % 8 + 1;
                    int syncId =
                            mc.player.currentScreenHandler != null
                                    ? mc.player.currentScreenHandler.syncId
                                    : 0;
                    mc.interactionManager.clickSlot(
                            syncId, slot, hotbarSlot, SlotActionType.SWAP, mc.player);
                    swapAndUseItem(hotbarSlot, currentSlot);
                    mc.interactionManager.clickSlot(
                            syncId, slot, hotbarSlot, SlotActionType.SWAP, mc.player);
                }
            }
        }
    }

    private static void useItemInHand() {
        if (mc.player != null && mc.interactionManager != null) {
            net.minecraft.util.Hand hand =
                    mc.player.isUsingItem() && !mc.player.isBlocking()
                            ? net.minecraft.util.Hand.OFF_HAND
                            : net.minecraft.util.Hand.MAIN_HAND;
            mc.interactionManager.interactItem(mc.player, hand);
        }
    }

    private static void swapAndUseItem(int targetSlot, int currentSlot) {
        if (mc.player != null && mc.getNetworkHandler() != null && mc.interactionManager != null) {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(targetSlot));
            mc.interactionManager.interactItem(mc.player, net.minecraft.util.Hand.MAIN_HAND);
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(currentSlot));
        }
    }

    @SafeVarargs
    public static boolean stackHasAnyEffect(
            ItemStack stack,
            boolean includeRegular,
            boolean includeSplash,
            boolean includeLingering,
            RegistryEntry<StatusEffect>... effects) {
        if (stack != null && !stack.isEmpty()) {
            Item item = stack.getItem();
            boolean typeOk =
                    includeRegular && item == Items.POTION
                            || includeSplash && item == Items.SPLASH_POTION
                            || includeLingering && item == Items.LINGERING_POTION;
            if (!typeOk) {
                return false;
            } else {
                PotionContentsComponent comp =
                        (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
                if (comp == null) {
                    return false;
                } else {
                    for (StatusEffectInstance inst : comp.getEffects()) {
                        for (RegistryEntry<StatusEffect> effect : effects) {
                            if (inst.getEffectType().equals(effect)) {
                                return true;
                            }
                        }
                    }

                    return false;
                }
            }
        } else {
            return false;
        }
    }

    public static int findBestToolForBlock(BlockState blockState) {
        if (mc.player != null && blockState != null) {
            int bestSlot = -1;
            float bestSpeed = 1.0F;

            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    float speed = calculateItemDigSpeed(stack, blockState);
                    if (speed > bestSpeed) {
                        bestSpeed = speed;
                        bestSlot = i;
                    }
                }
            }

            return bestSlot;
        } else {
            return -1;
        }
    }

    public static float calculateItemDigSpeed(ItemStack stack, BlockState blockState) {
        if (stack != null && !stack.isEmpty() && blockState != null) {
            float speed = stack.getMiningSpeedMultiplier(blockState);
            if (speed > 1.0F) {
                ItemEnchantmentsComponent enchants =
                        (ItemEnchantmentsComponent)
                                stack.getOrDefault(
                                        DataComponentTypes.ENCHANTMENTS,
                                        ItemEnchantmentsComponent.DEFAULT);

                for (Entry<RegistryEntry<Enchantment>> entry : enchants.getEnchantmentEntries()) {
                    if (((RegistryEntry) entry.getKey()).matchesKey(Enchantments.EFFICIENCY)) {
                        int efficiency = entry.getIntValue();
                        if (efficiency > 0) {
                            speed += efficiency * efficiency + 1;
                        }
                        break;
                    }
                }
            }

            return speed;
        } else {
            return 1.0F;
        }
    }

    public static class Hand {
        public static boolean isEnabled;
        private boolean isChangingItem;
        private int originalSlot = -1;

        public void onEventPacket(EventPacket eventPacket) {
            if (eventPacket.isSend()
                    && eventPacket.getPacket() instanceof UpdateSelectedSlotS2CPacket) {
                this.isChangingItem = true;
            }
        }

        public void handleItemChange(boolean resetItem) {
            if (this.isChangingItem && this.originalSlot != -1) {
                isEnabled = true;
                IMinecraft.mc.player.getInventory().selectedSlot = this.originalSlot;
                if (resetItem) {
                    this.isChangingItem = false;
                    this.originalSlot = -1;
                    isEnabled = false;
                }
            }
        }

        public void setOriginalSlot(int slot) {
            this.originalSlot = slot;
        }
    }
}
