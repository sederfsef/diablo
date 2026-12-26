package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.utils.friends.FriendStorage;
import diadlo.utils.misc.ChatUtil;

@IModule(
        name = "ClickAction",
        description = "Быстрые действия: добавление друзей, выстрел и зарядка арбалета",
        category = Category.PLAYER)
@Environment(EnvType.CLIENT)
public class ClickAction extends Module {
    private final BindSettings friendKey = new BindSettings("Кнопка друзей", -1);
    private final BindSettings crossbowKey = new BindSettings("Кнопка выстрела арбалета", -1);
    private final BindSettings reloadKey = new BindSettings("Кнопка зарядки арбалета", -1);
    private boolean fireCrossbow = false;
    private boolean reloading = false;
    private boolean friendPressedLast = false;
    private boolean crossbowPressedLast = false;
    private boolean reloadPressedLast = false;

    public ClickAction() {
        this.addSettings(this.friendKey, this.crossbowKey);
    }

    @EventInit
    public void update(EventUpdate event) {
        if (mc.player != null && mc.currentScreen == null) {
            this.handleKeyStates();
            this.crossbowController();
            this.reloadController();
        }
    }

    private void handleKeyStates() {
        boolean friendDown = this.friendKey.key != -1 && this.friendKey.isPressed();
        boolean crossbowDown = this.crossbowKey.key != -1 && this.crossbowKey.isPressed();
        boolean reloadDown = this.reloadKey.key != -1 && this.reloadKey.isPressed();
        if (friendDown
                && !this.friendPressedLast
                && mc.targetedEntity instanceof PlayerEntity entity) {
            String entityName = entity.getName().getString();
            if (FriendStorage.isFriend(entityName)) {
                FriendStorage.removeFriend(entityName);
                ChatUtil.addText(Formatting.RESET + entityName + " Удален из списка друзей!");
            } else {
                FriendStorage.addFriend(entityName);
                ChatUtil.addText(Formatting.RESET + entityName + " Добавлен в список друзей!");
            }
        }

        this.friendPressedLast = friendDown;
        if (crossbowDown && !this.crossbowPressedLast) {
            this.fireCrossbow = true;
        }

        this.crossbowPressedLast = crossbowDown;
        if (reloadDown && !this.reloadPressedLast) {
            this.reloading = !this.reloading;
            if (!this.reloading && mc.options != null) {
                mc.options.useKey.setPressed(false);
            }
        }

        this.reloadPressedLast = reloadDown;
    }

    private void reloadController() {
        if (this.reloading) {
            ItemStack stack = mc.player.getMainHandStack();
            if (stack.getItem() instanceof CrossbowItem) {
                if (this.isCrossbowCharged(stack)) {
                    mc.options.useKey.setPressed(false);
                    this.reloading = false;
                } else {
                    mc.options.useKey.setPressed(true);
                }
            } else {
                int slot = -1;

                for (int i = 0; i < 9; i++) {
                    ItemStack s = mc.player.getInventory().getStack(i);
                    if (s.getItem() instanceof CrossbowItem && !this.isCrossbowCharged(s)) {
                        slot = i;
                        break;
                    }
                }

                if (slot != -1) {
                    mc.player.getInventory().setSelectedSlot(slot);
                } else {
                    this.reloading = false;
                }
            }
        }
    }

    private void crossbowController() {
        if (this.fireCrossbow) {
            ItemStack offHand = mc.player.getOffHandStack();
            if (offHand.getItem() instanceof CrossbowItem && this.isCrossbowCharged(offHand)) {
                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler()
                            .sendPacket(
                                    new PlayerInteractItemC2SPacket(
                                            Hand.OFF_HAND,
                                            0,
                                            mc.player.getYaw(),
                                            mc.player.getPitch()));
                    mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.OFF_HAND));
                }

                this.fireCrossbow = false;
            } else {
                int hotbarSlot = -1;

                for (int i = 0; i < 9; i++) {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    if (stack.getItem() instanceof CrossbowItem && this.isCrossbowCharged(stack)) {
                        hotbarSlot = i;
                        break;
                    }
                }

                if (hotbarSlot != -1 && mc.getNetworkHandler() != null) {
                    int currentSlot = mc.player.getInventory().getSelectedSlot();
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(hotbarSlot));
                    mc.getNetworkHandler()
                            .sendPacket(
                                    new PlayerInteractItemC2SPacket(
                                            Hand.MAIN_HAND,
                                            0,
                                            mc.player.getYaw(),
                                            mc.player.getPitch()));
                    mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(currentSlot));
                }

                this.fireCrossbow = false;
            }
        }
    }

    private boolean isCrossbowCharged(ItemStack stack) {
        if (!(stack.getItem() instanceof CrossbowItem)) {
            return false;
        } else {
            ChargedProjectilesComponent charged =
                    (ChargedProjectilesComponent) stack.get(DataComponentTypes.CHARGED_PROJECTILES);
            return charged != null && !charged.isEmpty();
        }
    }
}
