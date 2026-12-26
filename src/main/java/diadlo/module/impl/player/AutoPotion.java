package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.utils.other.StopWatch;

@IModule(
        name = "AutoPotion",
        description = "Автоматически бросает зелья",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AutoPotion extends Module {
    public final BooleanSetting autoOff = new BooleanSetting("Авто отключение", false);
    public final MultiBooleanSetting potions =
            new MultiBooleanSetting(
                    "Бросать",
                    new BooleanSetting("Силу", true),
                    new BooleanSetting("Скорость", true),
                    new BooleanSetting("Огнестойкость", false));
    private final StopWatch timer = new StopWatch();
    private boolean isActive = false;
    private int selectedSlot = -1;
    private int throwTicks = 0;

    public AutoPotion() {
        this.addSettings(this.potions, this.autoOff);
    }

    @Override
    public void onDisable() {
        this.isActive = false;
        this.throwTicks = 0;
        this.selectedSlot = -1;
        super.onDisable();
    }

    private int findPotionSlot(AutoPotion.PotionType type) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.isOf(Items.SPLASH_POTION)) {
                    PotionContentsComponent potionComponent =
                            (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
                    if (potionComponent != null) {
                        for (StatusEffectInstance effect : potionComponent.getEffects()) {
                            if (effect.getEffectType() == type.effect) {
                                return i;
                            }
                        }
                    }
                }
            }

            return -1;
        }
    }

    private boolean hasEffect(RegistryEntry<StatusEffect> effect) {
        return mc.player != null && mc.player.hasStatusEffect(effect);
    }

    private boolean canBuff(AutoPotion.PotionType type) {
        return this.hasEffect(type.effect)
                ? false
                : type.isEnabled(this) && this.findPotionSlot(type) != -1;
    }

    private boolean shouldThrow() {
        return mc.player != null && mc.world != null
                ? (this.canBuff(AutoPotion.PotionType.STRENGTH)
                                || this.canBuff(AutoPotion.PotionType.SPEED)
                                || this.canBuff(AutoPotion.PotionType.FIRE_RESISTANCE))
                        && mc.player.isOnGround()
                        && this.timer.finished(500.0)
                : false;
    }

    @EventInit
    public void onTick(EventUpdate event) {
        if (mc.player != null && mc.world != null) {
            if (this.isActive) {
                this.throwTicks++;
                if (this.throwTicks < 2) {
                    if (this.throwTicks > 10) {
                        if (this.selectedSlot != -1) {
                            mc.getNetworkHandler()
                                    .sendPacket(new UpdateSelectedSlotC2SPacket(this.selectedSlot));
                        }

                        this.isActive = false;
                        this.throwTicks = 0;
                        this.selectedSlot = -1;
                    }
                } else {
                    boolean threwAny = false;
                    if (this.canBuff(AutoPotion.PotionType.STRENGTH)) {
                        this.throwPotion(AutoPotion.PotionType.STRENGTH);
                        threwAny = true;
                    }

                    if (this.canBuff(AutoPotion.PotionType.SPEED)) {
                        this.throwPotion(AutoPotion.PotionType.SPEED);
                        threwAny = true;
                    }

                    if (this.canBuff(AutoPotion.PotionType.FIRE_RESISTANCE)) {
                        this.throwPotion(AutoPotion.PotionType.FIRE_RESISTANCE);
                        threwAny = true;
                    }

                    if (this.selectedSlot != -1) {
                        mc.getNetworkHandler()
                                .sendPacket(new UpdateSelectedSlotC2SPacket(this.selectedSlot));
                    }

                    this.timer.reset();
                    this.isActive = false;
                    this.throwTicks = 0;
                    this.selectedSlot = -1;
                    if (this.autoOff.get() || !threwAny) {
                        this.setState(false);
                    }
                }
            } else if (this.shouldThrow()) {
                this.isActive = true;
                this.throwTicks = 0;
                this.selectedSlot = mc.player.getInventory().getSelectedSlot();
            }
        }
    }

    private void throwPotion(AutoPotion.PotionType type) {
        if (type.isEnabled(this)
                && !this.hasEffect(type.effect)
                && mc.player != null
                && mc.getNetworkHandler() != null) {
            int slot = this.findPotionSlot(type);
            if (slot != -1) {
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
                mc.getNetworkHandler()
                        .sendPacket(
                                new PlayerInteractItemC2SPacket(
                                        Hand.MAIN_HAND, 0, mc.player.getYaw(), 90.0F));
            }
        }
    }

    private static enum PotionType {
        STRENGTH(StatusEffects.STRENGTH, "Силу"),
        SPEED(StatusEffects.SPEED, "Скорость"),
        FIRE_RESISTANCE(StatusEffects.FIRE_RESISTANCE, "Огнестойкость");

        final RegistryEntry<StatusEffect> effect;
        final String settingName;

        private PotionType(RegistryEntry<StatusEffect> effect, String settingName) {
            this.effect = effect;
            this.settingName = settingName;
        }

        public boolean isEnabled(AutoPotion module) {
            return module.potions.get(this.settingName);
        }
    }
}
