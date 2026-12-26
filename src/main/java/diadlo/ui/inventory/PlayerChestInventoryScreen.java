package diadlo.ui.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

import diadlo.utils.player.TrackedPlayerInventory;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class PlayerChestInventoryScreen extends GenericContainerScreen {
    public PlayerChestInventoryScreen(
            GenericContainerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    public static PlayerChestInventoryScreen create(TrackedPlayerInventory target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        SimpleInventory containerInv = new SimpleInventory(54);
        if (target != null) {
            ItemStack helmet = target.getArmor(EquipmentSlot.HEAD);
            if (helmet != null && !helmet.isEmpty() && helmet.getItem() != Items.DRAGON_HEAD) {
                containerInv.setStack(0, helmet.copy());
            }

            ItemStack chest = target.getArmor(EquipmentSlot.CHEST);
            if (chest != null && !chest.isEmpty()) {
                containerInv.setStack(1, chest.copy());
            }

            ItemStack legs = target.getArmor(EquipmentSlot.LEGS);
            if (legs != null && !legs.isEmpty()) {
                containerInv.setStack(2, legs.copy());
            }

            ItemStack boots = target.getArmor(EquipmentSlot.FEET);
            if (boots != null && !boots.isEmpty()) {
                containerInv.setStack(3, boots.copy());
            }

            ItemStack mainHand = target.getMainHand();
            if (mainHand != null
                    && !mainHand.isEmpty()
                    && mainHand.getItem() != Items.DRAGON_HEAD) {
                containerInv.setStack(5, mainHand.copy());
            }

            ItemStack offHand = target.getOffHand();
            if (offHand != null && !offHand.isEmpty() && offHand.getItem() != Items.DRAGON_HEAD) {
                containerInv.setStack(6, offHand.copy());
            }

            List<ItemStack> observed = target.getObservedItems();
            int slotIdx = 9;
            List<ItemStack> displayed = new ArrayList<>();
            synchronized (observed) {
                for (ItemStack stack : observed) {
                    if (slotIdx >= 54) {
                        break;
                    }

                    if (stack != null
                            && !stack.isEmpty()
                            && stack.getItem() != Items.DRAGON_HEAD
                            && stack.getItem() != Items.PLAYER_HEAD) {
                        boolean already = false;

                        for (ItemStack d : displayed) {
                            if (TrackedPlayerInventory.isSameItem(d, stack)) {
                                already = true;
                                break;
                            }
                        }

                        if (!already) {
                            displayed.add(stack);
                            containerInv.setStack(slotIdx++, stack.copy());
                        }
                    }
                }
            }
        }

        if (mc.player == null) {
            return null;
        } else {
            PlayerInventory playerInv = mc.player.getInventory();
            GenericContainerScreenHandler handler =
                    new GenericContainerScreenHandler(
                            ScreenHandlerType.GENERIC_9X6, 0, playerInv, containerInv, 6);
            String titleName =
                    target != null && target.getName() != null ? target.getName() : "Инвентарь";
            return new PlayerChestInventoryScreen(
                    handler, playerInv, Text.literal("Инвентарь: " + titleName));
        }
    }

    protected void onMouseClick(Slot slot, int slotId, int button, SlotActionType actionType) {}
}
