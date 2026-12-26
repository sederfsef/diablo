package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.utils.player.InventoryActionUtil;

@IModule(
        name = "AutoEat",
        description = "Автоматически ест еду при определенном уровне голода",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AutoEat extends Module {
    public static SliderSetting hungerLevel =
            new SliderSetting("Уровень голода", 14.0, 1.0, 20.0, 1.0);
    private boolean isEating = false;
    private int prevSlot = -1;
    private int swappedFoodSlot = -1;
    private Hand eatHand = Hand.MAIN_HAND;

    public AutoEat() {
        hungerLevel.name = "Уровень голода";
        this.addSettings(hungerLevel);
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (this.enable && mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (mc.currentScreen != null) {
                if (this.isEating) {
                    this.stopEating();
                }
            } else if (!this.isEating) {
                int foodLevel = mc.player.getHungerManager().getFoodLevel();
                if (foodLevel <= this.getConfiguredHungerLevel() && mc.player.canConsume(false)) {
                    ItemStack offhand = mc.player.getStackInHand(Hand.OFF_HAND);
                    if (this.isFood(offhand)) {
                        this.eatHand = Hand.OFF_HAND;
                        this.swappedFoodSlot = -1;
                        this.startEating(Hand.OFF_HAND);
                    } else {
                        int hotbarSlot = this.findFoodSlot(0, 9);
                        if (hotbarSlot != -1) {
                            this.prevSlot = mc.player.getInventory().getSelectedSlot();
                            this.eatHand = Hand.MAIN_HAND;
                            this.swappedFoodSlot = -1;
                            if (this.prevSlot != hotbarSlot) {
                                InventoryActionUtil.selectSlot(hotbarSlot);
                            }

                            this.startEating(Hand.MAIN_HAND);
                        } else {
                            int invSlot = this.findFoodSlot(9, 36);
                            if (invSlot != -1 && InventoryActionUtil.swapWithOffhand(invSlot)) {
                                this.swappedFoodSlot = invSlot;
                                this.eatHand = Hand.OFF_HAND;
                                this.startEating(Hand.OFF_HAND);
                            }
                        }
                    }
                }
            } else if (mc.player.isUsingItem() && this.isFood(mc.player.getActiveItem())) {
                mc.options.useKey.setPressed(true);
            } else {
                this.stopEating();
            }
        }
    }

    private void startEating(Hand hand) {
        mc.options.useKey.setPressed(true);
        mc.interactionManager.interactItem(mc.player, hand);
        this.isEating = true;
    }

    private void stopEating() {
        mc.options.useKey.setPressed(false);
        this.isEating = false;
        this.restoreSwappedFood();
        if (this.eatHand == Hand.MAIN_HAND && this.prevSlot != -1) {
            InventoryActionUtil.selectSlot(this.prevSlot);
        }

        this.prevSlot = -1;
        this.eatHand = Hand.MAIN_HAND;
    }

    private void restoreSwappedFood() {
        if (this.swappedFoodSlot != -1 && mc.player != null) {
            if (this.swappedFoodSlot < 9) {
                InventoryActionUtil.swapHotbarWithOffhandPacket(this.swappedFoodSlot);
            } else {
                InventoryActionUtil.swapWithOffhand(this.swappedFoodSlot);
            }

            this.swappedFoodSlot = -1;
        } else {
            this.swappedFoodSlot = -1;
        }
    }

    private int findFoodSlot(int start, int end) {
        for (int i = start; i < end; i++) {
            if (this.isFood(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }

        return -1;
    }

    private int getConfiguredHungerLevel() {
        return hungerLevel.get().intValue();
    }

    private boolean isFood(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.contains(DataComponentTypes.FOOD);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.isEating) {
            this.stopEating();
        } else {
            this.restoreSwappedFood();
        }
    }
}
