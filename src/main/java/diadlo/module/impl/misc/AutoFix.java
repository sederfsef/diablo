package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.EventMotion;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;

@IModule(
        name = "AutoFix",
        description = "Автоматически чинит предметы",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AutoFix extends Module {
    public ModeSetting mode = new ModeSetting("Режим", "Команда", "Команда", "Зелье");
    public StringSetting name = new StringSetting("Команда для починки", "/fix all");
    public BindSettings bind = new BindSettings("Кнопка", -1);
    public SliderSetting delay = new SliderSetting("Задержка", 50.0, 0.0, 500.0, 1.0);
    private long lastUseTime = 0L;
    private long lastThrowTime = 0L;
    private static AutoFix instance;

    public AutoFix() {
        this.addSettings(this.name, this.bind, this.delay);
    }

    @EventInit
    public void onMotion(EventMotion e) {
        if (this.mode.is("Зелье")
                && mc.currentScreen == null
                && this.bind.isPressed()
                && this.isOnGroundSafe()) {
            ItemStack fixItem = this.findFixItem();
            if (!fixItem.isEmpty()) {
                int xpSlot = this.findXpBottleHotbar();
                int xpSlotInv = this.findXpBottleInventory();
                if (xpSlot != -1 || xpSlotInv != -1) {
                    e.setPitch(90.0F);
                }
            }
        }
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (this.mode.is("Команда")
                && System.currentTimeMillis() - this.lastUseTime >= 1000L
                && this.needsFix(mc.player.getMainHandStack())) {
            mc.player.networkHandler.sendChatMessage(this.name.get());
            this.lastUseTime = System.currentTimeMillis();
        }

        if (this.mode.is("Зелье")) {
            if (mc.currentScreen != null) {
                return;
            }

            if (!this.bind.isPressed()) {
                return;
            }

            ItemStack fixItem = this.findFixItem();
            if (!fixItem.isEmpty()
                    && this.isOnGroundSafe()
                    && System.currentTimeMillis() - this.lastThrowTime
                            >= this.delay.get().longValue()) {
                int xpSlot = this.findXpBottleHotbar();
                if (xpSlot != -1) {
                    mc.player.getInventory().setSelectedSlot(xpSlot);
                    mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                    this.lastThrowTime = System.currentTimeMillis();
                } else {
                    int xpSlotInv = this.findXpBottleInventory();
                    if (xpSlotInv != -1) {
                        mc.interactionManager.clickSlot(
                                mc.player.currentScreenHandler.syncId,
                                xpSlotInv,
                                0,
                                SlotActionType.PICKUP,
                                mc.player);
                        this.lastThrowTime = System.currentTimeMillis();
                    }
                }
            }
        }
    }

    private boolean isOnGroundSafe() {
        return mc.player.isOnGround() || mc.player.isClimbing() || mc.player.hasVehicle();
    }

    private int findXpBottleHotbar() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.EXPERIENCE_BOTTLE)) {
                return i;
            }
        }

        return -1;
    }

    private int findXpBottleInventory() {
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.EXPERIENCE_BOTTLE)) {
                return i;
            }
        }

        return -1;
    }

    private boolean needsFix(ItemStack item) {
        return item.isDamageable() && item.getMaxDamage() - item.getDamage() <= 3;
    }

    private ItemStack findFixItem() {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()
                    && stack.isDamageable()
                    && stack.getDamage() > 0
                    && this.hasMending(stack)) {
                return stack;
            }
        }

        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()
                    && stack.isDamageable()
                    && stack.getDamage() > 0
                    && this.hasMending(stack)) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    private boolean hasMending(ItemStack stack) {
        return stack.getEnchantments().getEnchantments().stream()
                .anyMatch(e -> e.getIdAsString().contains("mending"));
    }

    public static AutoFix getInstance() {
        return instance;
    }
}
