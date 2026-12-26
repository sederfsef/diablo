package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.PlayerInput;

import diadlo.event.EventInit;
import diadlo.event.impl.EventBlockDamage;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.impl.movement.AutoSprint;
import diadlo.utils.player.InventoryUtil;

@IModule(
        name = "AutoTool",
        description =
                "Автоматически выбирает лучший инструмент в инвентаре для добычи блоков и атаки"
                    + " противника",
        category = Category.PLAYER)
@Environment(EnvType.CLIENT)
public class AutoTool extends Module {
    public final BooleanSetting takeFromInventory = new BooleanSetting("Брать из инвентаря", true);
    private int lastSlot = -1;
    private int swappedInvSlot = -1;
    private boolean isSwappedFromInv = false;
    private boolean isMining = false;
    private int ticksSinceMining = 0;
    private boolean sprintCancelled = false;

    public AutoTool() {
        this.addSettings();
    }

    private void cancelSprint(int ticks) {
        if (mc.player != null && mc.player.isSprinting()) {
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

    private void swapBypass(int invSlot, int hotbarTarget) {
        if (mc.player != null && mc.interactionManager != null) {
            this.cancelSprint(1);
            this.sendEmptyPlayerInput();
            mc.interactionManager.clickSlot(
                    0, invSlot, hotbarTarget, SlotActionType.SWAP, mc.player);
            if (mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(0));
            }

            this.restorePlayerInput();
            this.restoreSprint();
        }
    }

    @EventInit
    public void onBlockDamage(EventBlockDamage e) {
        if (mc.player != null) {
            if (e.getState() == EventBlockDamage.State.START) {
                this.ticksSinceMining = 0;
                BlockState state = e.getBlockState();
                if (state == null) {
                    return;
                }

                int bestHotbarSlot = this.findBestHotbarTool(state);
                float hotbarSpeed =
                        bestHotbarSlot != -1
                                ? InventoryUtil.calculateItemDigSpeed(
                                        mc.player.getInventory().getStack(bestHotbarSlot), state)
                                : 1.0F;
                int bestInvSlot = -1;
                float invSpeed = 1.0F;
                if (this.takeFromInventory.get()) {
                    bestInvSlot = this.findBestInventoryTool(state);
                    if (bestInvSlot != -1) {
                        invSpeed =
                                InventoryUtil.calculateItemDigSpeed(
                                        mc.player.getInventory().getStack(bestInvSlot), state);
                    }
                }

                if (this.lastSlot == -1) {
                    this.lastSlot = mc.player.getInventory().selectedSlot;
                }

                if (this.takeFromInventory.get()
                        && bestInvSlot != -1
                        && invSpeed > hotbarSpeed
                        && invSpeed > 1.0F) {
                    if (!this.isSwappedFromInv) {
                        this.swapBypass(bestInvSlot, 8);
                        this.swappedInvSlot = bestInvSlot;
                        this.isSwappedFromInv = true;
                    }

                    mc.player.getInventory().selectedSlot = 8;
                    this.isMining = true;
                } else if (bestHotbarSlot != -1 && hotbarSpeed > 1.0F) {
                    mc.player.getInventory().selectedSlot = bestHotbarSlot;
                    this.isMining = true;
                }
            } else if (e.getState() == EventBlockDamage.State.STOP
                    && !this.takeFromInventory.get()
                    && this.lastSlot != -1) {
                mc.player.getInventory().selectedSlot = this.lastSlot;
                this.lastSlot = -1;
                this.isMining = false;
            }
        }
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null && this.isMining) {
            this.ticksSinceMining++;
            boolean stop =
                    !mc.options.attackKey.isPressed()
                            || mc.currentScreen != null
                            || this.ticksSinceMining > 6;
            if (stop) {
                this.stopMining();
            }
        }
    }

    private void stopMining() {
        if (this.isSwappedFromInv
                && this.swappedInvSlot != -1
                && mc.player != null
                && mc.interactionManager != null) {
            this.swapBypass(this.swappedInvSlot, 8);
            this.isSwappedFromInv = false;
            this.swappedInvSlot = -1;
        }

        if (this.lastSlot != -1 && mc.player != null) {
            mc.player.getInventory().selectedSlot = this.lastSlot;
            this.lastSlot = -1;
        }

        this.isMining = false;
        this.ticksSinceMining = 0;
    }

    private int findBestHotbarTool(BlockState blockState) {
        if (mc.player != null && blockState != null) {
            int bestSlot = -1;
            float bestSpeed = 1.0F;

            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    float speed = InventoryUtil.calculateItemDigSpeed(stack, blockState);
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

    private int findBestInventoryTool(BlockState blockState) {
        if (mc.player != null && blockState != null) {
            int bestSlot = -1;
            float bestSpeed = 1.0F;

            for (int i = 9; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    float speed = InventoryUtil.calculateItemDigSpeed(stack, blockState);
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

    @Override
    public void onDisable() {
        super.onDisable();
        this.stopMining();
        this.restoreSprint();
    }
}
