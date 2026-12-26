package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.text.Text;
import net.minecraft.registry.RegistryKey;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.Iterator;
import java.util.List;

import java.util.OptionalDouble;
public final class ItemAttackDamage {
    private ItemAttackDamage() {}

    public static double maxAttackModifier(ItemStack stack, EquipmentSlot slot, double fallback) {
        return maxAttackModifierBody(stack, slot, fallback);
    }

    public static double loreDamage(ItemStack stack, double fallback) {
        return loreDamageBody(stack, fallback);
    }

    public static OptionalDouble maxLoreValue(ItemStack stack, String suffix) {
        return (OptionalDouble) maxLoreValueBody(stack, suffix);
    }

    public static double maxAttackModifierBody(Object stack, Object slot, double fallback) {
        Object var16 = slot;
        ComponentType attributeModifiers = DataComponentTypes.ATTRIBUTE_MODIFIERS;
        AttributeModifiersComponent empty = AttributeModifiersComponent.DEFAULT;
        Object orDefault = ((ItemStack) stack).getOrDefault(attributeModifiers, empty);
        AttributeModifiersComponent var20 = (AttributeModifiersComponent) orDefault;

        Object var24 = ((RegistryEntry) EntityAttributes.ATTACK_DAMAGE).getKey().orElse((Object) null);
        RegistryKey var25 = (RegistryKey) var24;
        double negativeInfinity = Double.NEGATIVE_INFINITY;
        boolean var28 = false;

        Iterator var30 = ((List) var20.modifiers()).iterator();

        while (true) {
            if (!var30.hasNext()) {
                if (!var28) {
                    negativeInfinity = fallback;
                }

                return negativeInfinity;
            }

            Object var32 = var30.next();
            Entry var33 = (Entry) var32;

            if (((RegistryEntry) var33.attribute()).matchesKey(var25)) {
                if (var33.slot().matches((EquipmentSlot) var16)) {
                    double var39 = var33.modifier().value();
                    negativeInfinity = Math.max(negativeInfinity, var39);
                    var28 = true;
                }
            }
        }
    }

    public static double loreDamageBody(Object stack, double fallback) {
        Object var16 = maxLoreValueBody(stack, " урон атаки");

        Object var18 = maxLoreValueBody(stack, " к урону");

        double var21 = ((OptionalDouble) maxLoreValueBody(stack, " к силе")).orElse(fallback);
        double var23 = ((OptionalDouble) var18).orElse(var21);
        return ((OptionalDouble) var16).orElse(var23);
    }

    public static Object maxLoreValueBody(Object stack, Object suffix) {
        try {
            Object var12 = suffix;
            ComponentType lore = DataComponentTypes.LORE;
            LoreComponent empty = LoreComponent.DEFAULT;
            Object orDefault = ((ItemStack) stack).getOrDefault(lore, empty);
            LoreComponent var16 = (LoreComponent) orDefault;
            double negativeInfinity = Double.NEGATIVE_INFINITY;
            boolean var19 = false;

            Iterator var21 = ((List) var16.lines()).iterator();

            while (true) {
                if (!var21.hasNext()) {
                    OptionalDouble var35;
                    if (var19) {
                        var35 = OptionalDouble.of(negativeInfinity);
                    } else {
                        var35 = OptionalDouble.empty();
                    }

                    return var35;
                }

                Object var23 = var21.next();

                String var26 = ((Text) var23).getString().toLowerCase();

                if (var26.contains((CharSequence) var12)) {
                    double var33 =
                            Double.parseDouble(
                                    var26.replace((CharSequence) var12, "").replace("+", ""));
                    negativeInfinity = Math.max(negativeInfinity, var33);
                    var19 = true;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }
}
