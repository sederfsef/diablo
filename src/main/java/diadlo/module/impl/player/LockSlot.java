package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

import diadlo.event.EventInit;
import diadlo.event.impl.ClickSlotEvent;
import diadlo.event.impl.EventPacket;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;

@IModule(
        name = "LockSlot",
        description = "Блокирует выброс предметов из выбранных слотов",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class LockSlot extends Module {
    private final BooleanSetting slot1 = new BooleanSetting("Слот 1", false);
    private final BooleanSetting slot2 = new BooleanSetting("Слот 2", false);
    private final BooleanSetting slot3 = new BooleanSetting("Слот 3", false);
    private final BooleanSetting slot4 = new BooleanSetting("Слот 4", false);
    private final BooleanSetting slot5 = new BooleanSetting("Слот 5", false);
    private final BooleanSetting slot6 = new BooleanSetting("Слот 6", false);
    private final BooleanSetting slot7 = new BooleanSetting("Слот 7", false);
    private final BooleanSetting slot8 = new BooleanSetting("Слот 8", false);
    private final BooleanSetting slot9 = new BooleanSetting("Слот 9", false);
    private final MultiBooleanSetting lockedSlots =
            new MultiBooleanSetting(
                    "Не выбрасывать",
                    this.slot1,
                    this.slot2,
                    this.slot3,
                    this.slot4,
                    this.slot5,
                    this.slot6,
                    this.slot7,
                    this.slot8,
                    this.slot9);
    private final BooleanSetting protectSword = new BooleanSetting("Не выбрасывать меч", true);
    private static LockSlot instance;

    public LockSlot() {
        this.addSettings(this.lockedSlots, this.protectSword);
        instance = this;
    }

    public static LockSlot getInstance() {
        return instance;
    }

    public static boolean shouldCancelSelectedDrop() {
        LockSlot module = getInstance();
        return module != null && module.enable && mc.player != null
                ? module.isLockedHotbarSlot(mc.player.getInventory().getSelectedSlot())
                : false;
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (this.enable
                && event.isSend()
                && mc.player != null
                && event.getPacket() instanceof PlayerActionC2SPacket packet) {
            Action action = packet.getAction();
            if ((action == Action.DROP_ITEM || action == Action.DROP_ALL_ITEMS)
                    && this.isLockedHotbarSlot(mc.player.getInventory().getSelectedSlot())) {
                event.cancel();
            }
        }
    }

    @EventInit
    public void onClickSlot(ClickSlotEvent event) {
        if (this.enable
                && mc.player != null
                && event.getActionType() == SlotActionType.THROW
                && event.getSlotId() >= 0
                && event.getSlotId() < mc.player.currentScreenHandler.slots.size()) {
            Slot slot = mc.player.currentScreenHandler.getSlot(event.getSlotId());
            if (slot.inventory instanceof PlayerInventory) {
                int inventorySlot = slot.getIndex();
                if (inventorySlot >= 0
                        && inventorySlot < 9
                        && this.isLockedHotbarSlot(inventorySlot)) {
                    event.cancel();
                }
            }
        }
    }

    private boolean isLockedHotbarSlot(int hotbarSlot) {
        return hotbarSlot >= 0 && hotbarSlot <= 8
                ? this.isManuallyLocked(hotbarSlot) || hotbarSlot == this.findProtectedSwordSlot()
                : false;
    }

    private boolean isManuallyLocked(int hotbarSlot) {
        return switch (hotbarSlot) {
            case 0 -> this.slot1.get();
            case 1 -> this.slot2.get();
            case 2 -> this.slot3.get();
            case 3 -> this.slot4.get();
            case 4 -> this.slot5.get();
            case 5 -> this.slot6.get();
            case 6 -> this.slot7.get();
            case 7 -> this.slot8.get();
            case 8 -> this.slot9.get();
            default -> false;
        };
    }

    private int findProtectedSwordSlot() {
        if (this.protectSword.get() && mc.player != null) {
            int bestSlot = -1;
            float bestDamage = -1.0F;

            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = mc.player.getInventory().getStack(slot);
                if (stack.isIn(ItemTags.SWORDS)) {
                    float damage =
                            ((AttributeModifiersComponent)
                                            stack.getOrDefault(
                                                    DataComponentTypes.ATTRIBUTE_MODIFIERS,
                                                    AttributeModifiersComponent.DEFAULT))
                                    .modifiers().stream()
                                            .filter(
                                                    modifier ->
                                                            modifier.modifier()
                                                                    .id()
                                                                    .toString()
                                                                    .contains("attack_damage"))
                                            .map(modifier -> (float) modifier.modifier().value())
                                            .reduce(0.0F, Float::max);
                    if (damage > bestDamage) {
                        bestDamage = damage;
                        bestSlot = slot;
                    }
                }
            }

            return bestSlot;
        } else {
            return -1;
        }
    }
}
