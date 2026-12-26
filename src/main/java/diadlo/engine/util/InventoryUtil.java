package diadlo.engine.util;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntry.Reference;

import diadlo.engine.autobuy.AutoBuyEntry;
import diadlo.engine.core.Interface;

import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public class InventoryUtil implements Interface {

    private InventoryUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public static ItemStack a(ItemStack stack) {
        EquippableComponent equippable =
                (EquippableComponent) stack.get(DataComponentTypes.EQUIPPABLE);
        if (equippable != null && equippable.assetId().isPresent() && stack.getMaxDamage() > 0) {
            String percent = ((RegistryKey) equippable.assetId().get()).getValue().getPath();
            String percent2 = percent.substring(percent.lastIndexOf(95) + 1);
            if (percent2.matches("\\d+")) {
                ItemStack copy = stack.copy();
                copy.setDamage(copy.getMaxDamage() * (100 - Integer.parseInt(percent2)) / 100);
                return copy;
            }
        }

        return stack;
    }

    public static int a(Item item) {
        int count = 0;

        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = aM_.player.getInventory().getStack(slot);
            if (stack.getItem() == item) {
                count += stack.getCount();
            }
        }

        return count;
    }

    public static boolean a(ItemStack stack, RegistryKey<Enchantment> enchantment, int minLevel) {
        return ((ItemEnchantmentsComponent)
                                stack.getOrDefault(
                                        DataComponentTypes.ENCHANTMENTS,
                                        ItemEnchantmentsComponent.DEFAULT))
                        .getLevel(
                                aM_.world
                                        .getRegistryManager()
                                        .getOrThrow(RegistryKeys.ENCHANTMENT)
                                        .getOrThrow(enchantment))
                >= minLevel;
    }

    public static boolean a(ItemStack stack, String needle) {
        return stack.getTooltip(TooltipContext.DEFAULT, aM_.player, TooltipType.BASIC).stream()
                .anyMatch(line -> line.getString().contains(needle));
    }

    public static int a(Item item, boolean hotbar) {
        int end = hotbar ? 9 : 36;

        for (int i = 0; i < end; i++) {
            ItemStack stack = aM_.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                return i;
            }
        }

        return -1;
    }

    public static int b(Item item) {
        return a(item, false);
    }

    public static int a(Item item, boolean hotbar, boolean simple) {
        int end = hotbar ? 9 : 36;

        for (int i = 0; i < end; i++) {
            ItemStack stack = aM_.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item && (!simple || !stack.hasGlint())) {
                return i;
            }
        }

        return -1;
    }

    public static int a(ItemStack stack, boolean hotbar) {
        if (stack != null && !stack.isEmpty() && aM_.player != null) {
            int slotLimit = hotbar ? 9 : 36;
            String targetName =
                    stack.getCustomName() != null ? stack.getCustomName().getString() : null;

            for (int slotIndex = 0; slotIndex < slotLimit; slotIndex++) {
                ItemStack candidate = aM_.player.getInventory().getStack(slotIndex);
                if (!candidate.isEmpty() && candidate.getItem() == stack.getItem()) {
                    if (targetName == null) {
                        return slotIndex;
                    }

                    String candName = candidate.getName().getString();
                    if (candName.toLowerCase().contains(targetName.toLowerCase())) {
                        return slotIndex;
                    }
                }
            }

            for (int slotIndexx = 0; slotIndexx < slotLimit; slotIndexx++) {
                ItemStack candidate = aM_.player.getInventory().getStack(slotIndexx);
                if (!candidate.isEmpty() && candidate.getItem() == stack.getItem()) {
                    return slotIndexx;
                }
            }
        }

        return -1;
    }

    public static int b(ItemStack targetStack, boolean hotbar) {
        if (targetStack != null && !targetStack.isEmpty() && aM_.player != null) {
            AutoBuyEntry info =
                    Arrays.stream(AutoBuyEntry.values())
                            .filter(i -> i.a(targetStack))
                            .findFirst()
                            .orElse(null);
            if (info == null) {
                int direct = a(targetStack, hotbar);
                return direct == -1 && !hotbar
                        ? IntStream.range(0, 36)
                                .filter(
                                        slot -> {
                                            BundleContentsComponent contents =
                                                    (BundleContentsComponent)
                                                            aM_.player
                                                                    .getInventory()
                                                                    .getStack(slot)
                                                                    .get(
                                                                            DataComponentTypes
                                                                                    .BUNDLE_CONTENTS);
                                            return contents != null
                                                    ? StreamSupport.<ItemStack>stream(
                                                                    contents.iterate()
                                                                            .spliterator(),
                                                                    false)
                                                            .anyMatch(
                                                                    st -> {
                                                                        if (st.getItem()
                                                                                != targetStack
                                                                                        .getItem()) {
                                                                            return false;
                                                                        } else {
                                                                            return targetStack
                                                                                                    .getCustomName()
                                                                                            != null
                                                                                    ? st.getName()
                                                                                            .getString()
                                                                                            .toLowerCase()
                                                                                            .contains(
                                                                                                    targetStack
                                                                                                            .getCustomName()
                                                                                                            .getString()
                                                                                                            .toLowerCase())
                                                                                    : true;
                                                                        }
                                                                    })
                                                    : false;
                                        })
                                .findFirst()
                                .orElse(-1)
                        : direct;
            } else {
                int direct =
                        IntStream.range(0, hotbar ? 9 : 36)
                                .filter(slot -> info.a(aM_.player.getInventory().getStack(slot)))
                                .findFirst()
                                .orElse(-1);
                return direct == -1 && !hotbar
                        ? IntStream.range(0, 36)
                                .filter(
                                        slot -> {
                                            BundleContentsComponent contents =
                                                    (BundleContentsComponent)
                                                            aM_.player
                                                                    .getInventory()
                                                                    .getStack(slot)
                                                                    .get(
                                                                            DataComponentTypes
                                                                                    .BUNDLE_CONTENTS);
                                            return contents != null
                                                    ? StreamSupport.<ItemStack>stream(
                                                                    contents.iterate()
                                                                            .spliterator(),
                                                                    false)
                                                            .anyMatch(info::a)
                                                    : false;
                                        })
                                .findFirst()
                                .orElse(-1)
                        : direct;
            }
        } else {
            return -1;
        }
    }

    public static int a(ItemStack bundleStack, ItemStack targetStack) {
        if (bundleStack != null
                && targetStack != null
                && !bundleStack.isEmpty()
                && !targetStack.isEmpty()) {
            AutoBuyEntry info =
                    Arrays.stream(AutoBuyEntry.values())
                            .filter(i -> i.a(targetStack))
                            .findFirst()
                            .orElse(null);
            BundleContentsComponent contents =
                    (BundleContentsComponent) bundleStack.get(DataComponentTypes.BUNDLE_CONTENTS);
            if (contents == null) {
                return -1;
            } else {
                return info != null
                        ? IntStream.range(0, contents.size())
                                .filter(index -> info.a(contents.get(index)))
                                .findFirst()
                                .orElse(-1)
                        : IntStream.range(0, contents.size())
                                .filter(
                                        index -> {
                                            ItemStack st = contents.get(index);
                                            if (st.getItem() != targetStack.getItem()) {
                                                return false;
                                            } else {
                                                return targetStack.getCustomName() != null
                                                        ? st.getName()
                                                                .getString()
                                                                .toLowerCase()
                                                                .contains(
                                                                        targetStack
                                                                                .getCustomName()
                                                                                .getString()
                                                                                .toLowerCase())
                                                        : true;
                                            }
                                        })
                                .findFirst()
                                .orElse(-1);
            }
        } else {
            return -1;
        }
    }

    public static int c(ItemStack targetStack, boolean hotbar) {
        if (targetStack != null && !targetStack.isEmpty() && aM_.player != null) {
            AutoBuyEntry info =
                    Arrays.stream(AutoBuyEntry.values())
                            .filter(i -> i.a(targetStack))
                            .findFirst()
                            .orElse(null);
            return info == null
                    ? 0
                    : IntStream.range(0, hotbar ? 9 : 36)
                            .mapToObj(slot -> aM_.player.getInventory().getStack(slot))
                            .mapToInt(
                                    stack -> {
                                        BundleContentsComponent contents =
                                                (BundleContentsComponent)
                                                        stack.get(
                                                                DataComponentTypes.BUNDLE_CONTENTS);
                                        if (contents != null) {
                                            return StreamSupport.<ItemStack>stream(
                                                            contents.iterate().spliterator(), false)
                                                    .filter(info::a)
                                                    .mapToInt(ItemStack::getCount)
                                                    .sum();
                                        } else {
                                            return info.a(stack) ? stack.getCount() : 0;
                                        }
                                    })
                            .sum();
        } else {
            return 0;
        }
    }

    public static int c(Item item) {
        int fallbackSlot = -1;

        for (int i = 0; i < 45; i++) {
            if (i != 40 && aM_.player.getInventory().getStack(i).getItem() == item) {
                AttributeModifiersComponent modifiers;
                if (aM_.player
                                .getInventory()
                                .getStack(i)
                                .contains(DataComponentTypes.ATTRIBUTE_MODIFIERS)
                        && (modifiers =
                                        (AttributeModifiersComponent)
                                                aM_.player
                                                        .getInventory()
                                                        .getStack(i)
                                                        .get(
                                                                DataComponentTypes
                                                                        .ATTRIBUTE_MODIFIERS))
                                != null
                        && !modifiers.modifiers().isEmpty()) {
                    return i;
                }

                if (fallbackSlot == -1) {
                    fallbackSlot = i;
                }
            }
        }

        return fallbackSlot;
    }

    public static int a() {
        Registry<Enchantment> registry =
                aM_.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        Reference<Enchantment> protection = registry.getOrThrow(Enchantments.PROTECTION);
        int bestSlot = -1;
        double bestScore = 0.0;

        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = aM_.player.getInventory().getStack(slot);
            EquippableComponent equippable =
                    (EquippableComponent) stack.get(DataComponentTypes.EQUIPPABLE);
            if (equippable != null
                    && equippable.slot() == EquipmentSlot.CHEST
                    && !stack.isEmpty()
                    && !stack.isOf(Items.ELYTRA)) {
                double score = EnchantmentHelper.getLevel(protection, stack);
                AttributeModifiersComponent mods =
                        (AttributeModifiersComponent)
                                stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
                if (mods != null) {
                    for (Entry entry : mods.modifiers()) {
                        RegistryEntry<EntityAttribute> attribute = entry.attribute();
                        if (attribute == EntityAttributes.ARMOR
                                || attribute == EntityAttributes.ARMOR_TOUGHNESS) {
                            score += entry.modifier().value();
                        }
                    }
                }

                if (score > bestScore) {
                    bestScore = score;
                    bestSlot = slot;
                }
            }
        }

        return bestSlot;
    }
}
