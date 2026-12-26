package diadlo.module.impl.combat.nightix.rotation;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import net.minecraft.component.ComponentType;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.consume.UseAction;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.ProjectileItem;
import net.minecraft.item.EnderEyeItem;
import net.minecraft.item.SpyglassItem;
import net.minecraft.item.TridentItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.BrushItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BoatItem;
import net.minecraft.item.Items;
import net.minecraft.item.Item;

public final class CombatItemUseRules {
    private CombatItemUseRules() {}

    public static boolean isEatingOrDrinking(ClientPlayerEntity player) {
        return isEatingOrDrinkingBody(player);
    }

    public static boolean canAttackWhileUsing(AttackAura aura, ClientPlayerEntity player) {
        return canAttackWhileUsingBody(aura, player);
    }

    public static boolean requiresUsePriority(ItemStack stack) {
        return requiresUsePriorityBody(stack);
    }

    public static boolean canAttackWhileUsingBody(Object aura, Object player) {
        if (!((ClientPlayerEntity) player).isUsingItem()) {
            return true;
        } else {
            if (isEatingOrDrinkingBody(player)) {
                if (((ClientPlayerEntity) player).getActiveHand() == net.minecraft.util.Hand.OFF_HAND) return true;
                Object var17 =
                        ((BooleanSetting) ((AttackAura) aura).donTAttackWhileEatingSetting).get();

                boolean var19 = (Boolean) var17;
                boolean var20;
                var20 = !var19;

                return var20;
            } else {
                boolean blocksAttackAnimationResult =
                        blocksAttackAnimationBody(
                                ((ClientPlayerEntity) player).getActiveItem().getUseAction());
                boolean var24;
                var24 = !blocksAttackAnimationResult;

                return var24;
            }
        }
    }

    public static boolean isEatingOrDrinkingBody(Object player) {
        if (!((ClientPlayerEntity) player).isUsingItem()) {
            return false;
        } else {
            UseAction useAnimation = ((ClientPlayerEntity) player).getActiveItem().getUseAction();
            UseAction eat = UseAction.EAT;
            if (!(useAnimation != eat)) return true;
            UseAction drink = UseAction.DRINK;
            return !(useAnimation != drink);
        }
    }

    public static boolean requiresUsePriorityBody(Object stack) {
        if (!(!((ItemStack) stack).isEmpty())) return false;
        Item fireworkRocket = Items.FIREWORK_ROCKET;
        if (!(!((ItemStack) stack).isOf(fireworkRocket))) return false;
        Item item = ((ItemStack) stack).getItem();
        boolean var16 = item instanceof ProjectileItem;
        if (!(!var16)) return true;
        boolean var17 = item instanceof RangedWeaponItem;
        if (!(!var17)) return true;
        boolean var18 = item instanceof EnderPearlItem;
        if (!(!var18)) return true;
        boolean var19 = item instanceof FishingRodItem;
        if (!(!var19)) return true;
        boolean var20 = item instanceof TridentItem;
        if (!(!var20)) return true;
        boolean var21 = item instanceof BucketItem;
        if (!(!var21)) return true;
        boolean var22 = item instanceof BoatItem;
        if (!(!var22)) return true;
        boolean var23 = item instanceof EnderEyeItem;
        if (!(!var23)) return true;
        boolean var24 = item instanceof SpyglassItem;
        if (!(!var24)) return true;
        boolean var25 = item instanceof BrushItem;
        if (!(!var25)) return true;
        ComponentType kineticWeapon = DataComponentTypes.KINETIC_WEAPON;
        if (!(!((ItemStack) stack).contains(kineticWeapon))) return true;
        ComponentType piercingWeapon = DataComponentTypes.PIERCING_WEAPON;
        return !(!((ItemStack) stack).contains(piercingWeapon));
    }

    public static boolean blocksAttackAnimationBody(Object animation) {
        int[] caseByUseAnimation = ItemUseAnimationSwitch.CASE_BY_USE_ANIMATION;
        int var12 = ((UseAction) animation).ordinal();
        int var13 = caseByUseAnimation[var12];
        boolean var14;
        switch (var13) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
                var14 = true;
                break;
            default:
                var14 = false;
        }

        return var14;
    }

    public static boolean holdsUsePriorityItemBody(Object player) {
        return !((!requiresUsePriority(((ClientPlayerEntity) player).getMainHandStack()))
                && (!requiresUsePriority(((ClientPlayerEntity) player).getOffHandStack())));
    }
}
