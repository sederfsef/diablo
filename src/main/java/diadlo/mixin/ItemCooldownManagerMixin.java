package diadlo.mixin;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.engine.mixin.IItemCooldownManager;
import diadlo.module.impl.misc.ItemHelper;

import java.util.stream.StreamSupport;

@Mixin(ItemCooldownManager.class)
public abstract class ItemCooldownManagerMixin implements IItemCooldownManager {
    @Override
    public void setHealCooldown(int duration) {
        ((ItemCooldownManager) (Object) this).set(Identifier.of("diadlo", "heal"), duration);
    }

    @ModifyVariable(
            method = "set(Lnet/minecraft/item/ItemStack;I)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private int diadlo$decreaseCooldown(int duration, ItemStack stack) {
        ItemHelper helper = ItemHelper.getInstance();
        if (helper != null
                && helper.isEnable()
                && helper.decreaseCooldown.get()
                && stack != null
                && stack.contains(DataComponentTypes.FOOD)) {
            int reduction = 16;
            if (duration > reduction && !stack.isOf(Items.DRIED_KELP)) {
                return duration - reduction;
            }
        }

        return duration;
    }

    @Inject(
            method = "getGroup(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/util/Identifier;",
            at = @At("HEAD"),
            cancellable = true)
    private void getGroup(ItemStack stack, CallbackInfoReturnable<Identifier> cir) {
        if (stack.getItem() == Items.POTION) {
            PotionContentsComponent contents =
                    (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
            boolean heal =
                    contents != null
                            && StreamSupport.<StatusEffectInstance>stream(
                                            contents.getEffects().spliterator(), false)
                                    .anyMatch(
                                            effect ->
                                                    effect.getEffectType()
                                                            == StatusEffects.INSTANT_HEALTH);
            if (heal) {
                cir.setReturnValue(Identifier.of("diadlo", "heal"));
            }
        }
    }
}
