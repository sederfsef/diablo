package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.world.GameMode;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.impl.movement.AutoSprint;
import diadlo.utils.notifications.Notifications;
import diadlo.utils.player.HotbarItemSwitcher;
import diadlo.utils.player.InventorySlotResult;

@IModule(
        name = "ClickPearl",
        description = "Бросок эндер-жемчуга при нажатии клавиши",
        category = Category.PLAYER)
@Environment(EnvType.CLIENT)
public class ClickPearl extends Module {
    private final ModeSetting mode = new ModeSetting("Режим", "Default", "Default", "Legit");
    private final BindSettings key = new BindSettings("Клавиша", -1);
    private boolean wasPressed = false;
    private long lastThrowTime = 0L;
    private ClickPearl.UseState useState = ClickPearl.UseState.IDLE;
    private int inventorySlot = -1;
    private boolean sprintCancelled = false;
    private int originalSlot = -1;
    private int legitInventorySlot = -1;

    public ClickPearl() {
        this.addSettings(this.mode, this.key);
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player == null || mc.world == null) {
            this.reset();
        } else if (this.useState == ClickPearl.UseState.RESTORE) {
            this.finishLegitThrow();
        } else if (this.useState == ClickPearl.UseState.INVENTORY_THROW) {
            this.executeInventoryThrow();
        } else {
            boolean isDown = this.key.isPressed();
            if (!this.wasPressed
                    && isDown
                    && System.currentTimeMillis() - this.lastThrowTime > 100L
                    && !this.isSpectatorKeyConflict()) {
                this.lastThrowTime = System.currentTimeMillis();
                if (this.mode.is("Default")) {
                    this.throwPearlDefault();
                } else {
                    this.throwPearlLegit();
                }
            }

            this.wasPressed = isDown;
        }
    }

    private void throwPearlDefault() {
        if (mc.currentScreen == null) {
            InventorySlotResult hotbarResult = HotbarItemSwitcher.findInHotbar(Items.ENDER_PEARL);
            if (hotbarResult.found()) {
                int currentSlot = mc.player.getInventory().selectedSlot;
                mc.player.getInventory().selectedSlot = hotbarResult.slot();
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.getInventory().selectedSlot = currentSlot;
            } else {
                InventorySlotResult invResult =
                        HotbarItemSwitcher.findInInventory(Items.ENDER_PEARL);
                if (invResult.found() && !invResult.isHotbar()) {
                    this.inventorySlot = invResult.slot();
                    this.cancelSprint(1);
                    this.useState = ClickPearl.UseState.INVENTORY_THROW;
                } else {
                    Notifications.add(
                            new ItemStack(Items.ENDER_PEARL), "Нету предмета: Эндер-жемчуг");
                }
            }
        }
    }

    private void throwPearlLegit() {
        if (mc.currentScreen == null) {
            this.originalSlot = mc.player.getInventory().selectedSlot;
            this.legitInventorySlot = -1;
            InventorySlotResult hotbarResult = HotbarItemSwitcher.findInHotbar(Items.ENDER_PEARL);
            if (hotbarResult.found()) {
                mc.player.getInventory().selectedSlot = hotbarResult.slot();
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                this.useState = ClickPearl.UseState.RESTORE;
            } else {
                InventorySlotResult invResult =
                        HotbarItemSwitcher.findInInventory(Items.ENDER_PEARL);
                if (invResult.found() && !invResult.isHotbar()) {
                    this.legitInventorySlot = invResult.slot();
                    this.inventorySlot = invResult.slot();
                    this.cancelSprint(2);
                    this.useState = ClickPearl.UseState.INVENTORY_THROW;
                } else {
                    Notifications.add(
                            new ItemStack(Items.ENDER_PEARL), "Нету предмета: Эндер-жемчуг");
                    this.originalSlot = -1;
                }
            }
        }
    }

    private void cancelSprint(int ticks) {
        if (mc.player.isSprinting()) {
            mc.player.setSprinting(false);
            mc.options.sprintKey.setPressed(false);
            this.sprintCancelled = true;
            AutoSprint.legitSprintResetTicks = Math.max(AutoSprint.legitSprintResetTicks, ticks);
        }
    }

    private void restoreSprint() {
        if (this.sprintCancelled) {
            mc.options.sprintKey.setPressed(
                    InputUtil.isKeyPressed(
                            mc.getWindow(), mc.options.sprintKey.getDefaultKey().getCode()));
            this.sprintCancelled = false;
        }
    }

    private void executeInventoryThrow() {
        if (mc.player == null) {
            this.reset();
        } else {
            int currentSlot = mc.player.getInventory().selectedSlot;
            this.sendEmptyPlayerInput();
            mc.interactionManager.clickSlot(
                    0, this.inventorySlot, currentSlot, SlotActionType.SWAP, mc.player);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            if (this.mode.is("Default")) {
                mc.interactionManager.clickSlot(
                        0, this.inventorySlot, currentSlot, SlotActionType.SWAP, mc.player);
                this.restorePlayerInput();
                this.restoreSprint();
                this.reset();
            } else {
                this.restorePlayerInput();
                this.inventorySlot = -1;
                this.useState = ClickPearl.UseState.RESTORE;
            }
        }
    }

    private void finishLegitThrow() {
        if (mc.player == null) {
            this.reset();
        } else {
            if (this.legitInventorySlot != -1) {
                this.sendEmptyPlayerInput();
                mc.interactionManager.clickSlot(
                        0,
                        this.legitInventorySlot,
                        mc.player.getInventory().selectedSlot,
                        SlotActionType.SWAP,
                        mc.player);
                this.restorePlayerInput();
            }

            if (this.originalSlot != -1) {
                mc.player.getInventory().selectedSlot = this.originalSlot;
            }

            this.restoreSprint();
            this.reset();
        }
    }

    private void sendEmptyPlayerInput() {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler()
                    .sendPacket(
                            new PlayerInputC2SPacket(
                                    new PlayerInput(
                                            false, false, false, false, false, false, false)));
        }
    }

    private void restorePlayerInput() {
        if (mc.getNetworkHandler() != null && mc.player != null) {
            mc.getNetworkHandler()
                    .sendPacket(new PlayerInputC2SPacket(mc.player.input.playerInput));
        }
    }

    private void reset() {
        this.useState = ClickPearl.UseState.IDLE;
        this.inventorySlot = -1;
        this.originalSlot = -1;
        this.legitInventorySlot = -1;
    }

    @Override
    public void onDisable() {
        if (this.sprintCancelled) {
            this.restoreSprint();
        }

        this.reset();
        super.onDisable();
    }

    private boolean isSpectatorKeyConflict() {
        return mc.interactionManager != null
                        && mc.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR
                ? this.key.isPressed()
                : false;
    }

    private static enum UseState {
        IDLE,
        INVENTORY_THROW,
        RESTORE;
    }
}
