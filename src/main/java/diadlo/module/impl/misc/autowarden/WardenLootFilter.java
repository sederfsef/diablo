package diadlo.module.impl.misc.autowarden;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.registry.DefaultedRegistry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import net.minecraft.registry.RegistryKey;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.component.type.ItemEnchantmentsComponent;

public final class WardenLootFilter {
    private static final Object UNWANTED_PATHS;
    private static final Object CHECKED_DIAMOND_ITEMS;
    private static final Object RETAINED_SPAWN_EGGS;
    private static final Object ALWAYS_DISCARDED_PATHS;

    private WardenLootFilter() {}

    public static boolean shouldDiscard(ItemStack stack) {
        return shouldDiscardBody(stack);
    }

    static boolean unwanted(String itemPath) {
        return unwantedBody(itemPath);
    }

    static {
        String[] var10 = new String[19];

        var10[0] = "cooked_porkchop";

        var10[1] = "pufferfish";

        var10[2] = "book";

        var10[3] = "sculk";

        var10[4] = "glass_bottle";

        var10[5] = "honey_bottle";

        var10[6] = "bookshelf";

        var10[7] = "anvil";

        var10[8] = "chipped_anvil";

        var10[9] = "damaged_anvil";

        var10[10] = "leather";

        var10[11] = "name_tag";

        var10[12] = "sculk_sensor";

        var10[13] = "wither_rose";

        var10[14] = "cooked_mutton";

        var10[15] = "sculk_catalyst";

        var10[16] = "ink_sac";

        var10[17] = "enchanting_table";

        var10[18] = "echo_shard";
        Set unwantedPaths = Set.of(var10);
        UNWANTED_PATHS = unwantedPaths;

        Set checkedDiamondItems =
                Set.of(
                        "diamond_shovel",
                        "diamond_pickaxe",
                        "diamond_axe",
                        "diamond_hoe",
                        "diamond_sword",
                        "diamond_helmet",
                        "diamond_chestplate",
                        "diamond_leggings",
                        "diamond_boots",
                        "diamond_horse_armor");
        CHECKED_DIAMOND_ITEMS = checkedDiamondItems;

        Set retainedSpawnEggs =
                Set.of(
                        "villager_spawn_egg",
                        "zombie_villager_spawn_egg",
                        "creeper_spawn_egg",
                        "witch_spawn_egg",
                        "shulker_spawn_egg",
                        "evoker_spawn_egg",
                        "blaze_spawn_egg");
        RETAINED_SPAWN_EGGS = retainedSpawnEggs;

        Set alwaysDiscardedPaths =
                Set.of("dragon_breath", "arrow", "spectral_arrow", "tipped_arrow");
        ALWAYS_DISCARDED_PATHS = alwaysDiscardedPaths;
    }

    public static boolean unwantedBody(Object itemPath) {
        if (!((Set) UNWANTED_PATHS).contains(itemPath)) {
            if (!((String) itemPath).startsWith("music_disc_")) {
                if (((String) itemPath).endsWith("_spawn_egg")) {
                    boolean var19 = ((Set) RETAINED_SPAWN_EGGS).contains(itemPath);
                    boolean var20;
                    var20 = !var19;

                    return var20;
                }

                return !((!((String) itemPath).endsWith("_banner"))
                        && (!((String) itemPath).endsWith("_banner_pattern"))
                        && (!((String) itemPath).endsWith("_armor_trim_smithing_template")));
            }
        }

        return true;
    }

    public static boolean shouldDiscardBody(Object stack) {
        DefaultedRegistry item = Registries.ITEM;
        Item item2 = ((ItemStack) stack).getItem();

        String path = item.getId(item2).getPath();

        if (((Set) ALWAYS_DISCARDED_PATHS).contains(path)) {
            return true;
        } else {
            if (hasCustomMetadataBody(stack)) {
                return false;
            } else {
                if (path.equals("enchanted_book")) {
                    boolean valuableStoredEnchantment = hasValuableStoredEnchantmentBody(stack);
                    boolean var23;
                    var23 = !valuableStoredEnchantment;

                    return var23;
                } else {
                    if (((Set) CHECKED_DIAMOND_ITEMS).contains(path)) {
                        boolean valuableEquipmentEnchantment =
                                hasValuableEquipmentEnchantmentBody(stack);
                        boolean var27;
                        var27 = !valuableEquipmentEnchantment;

                        return var27;
                    } else {
                        return unwantedBody(path);
                    }
                }
            }
        }
    }

    public static boolean hasValuableStoredEnchantmentBody(Object stack) {
        ComponentType storedEnchantments = DataComponentTypes.STORED_ENCHANTMENTS;
        Object var12 = ((ItemStack) stack).get(storedEnchantments);
        ItemEnchantmentsComponent var13 = (ItemEnchantmentsComponent) var12;
        if (!(var13 != null)) return false;
        if (!(!var13.isEmpty())) return false;
        Iterator var17 = ((Set) var13.getEnchantmentEntries()).iterator();
        while (true) {
            if (!var17.hasNext()) {
                return false;
            }

            Object var19 = var17.next();
            Entry var20 = (Entry) var19;
            Object key = var20.getKey();
            RegistryEntry var22 = (RegistryEntry) key;
            int intValue = var20.getIntValue();
            Object var24 = var22.value();

            int maxLevel = ((Enchantment) var24).getMaxLevel();
            if (intValue > maxLevel) {
                break;
            }

            RegistryKey mending = Enchantments.MENDING;

            if (var22.matchesKey(mending)) {
                break;
            }

            RegistryKey silkTouch = Enchantments.SILK_TOUCH;

            if (var22.matchesKey(silkTouch)) {
                break;
            }

            RegistryKey unbreaking = Enchantments.UNBREAKING;

            if (var22.matchesKey(unbreaking)) {
                if (intValue >= 3) {
                    break;
                }
            }

            RegistryKey protection = Enchantments.PROTECTION;

            if (var22.matchesKey(protection)) {
                if (intValue >= 4) {
                    break;
                }
            }

            RegistryKey sharpness = Enchantments.SHARPNESS;

            if (var22.matchesKey(sharpness)) {
                if (intValue >= 5) {
                    break;
                }
            }

            RegistryKey efficiency = Enchantments.EFFICIENCY;

            if (var22.matchesKey(efficiency)) {
                if (intValue >= 5) {
                    break;
                }
            }

            RegistryKey looting = Enchantments.LOOTING;

            if (var22.matchesKey(looting)) {
                if (intValue >= 3) {
                    break;
                }
            }

            RegistryKey fortune = Enchantments.FORTUNE;

            if (var22.matchesKey(fortune)) {
                if (intValue >= 3) {
                    break;
                }
            }

            RegistryKey swiftSneak = Enchantments.SWIFT_SNEAK;

            if (var22.matchesKey(swiftSneak)) {
                if (intValue >= 3) {
                    break;
                }
            }
        }
        return true;
    }

    public static boolean hasCustomMetadataBody(Object stack) {
        ComponentType customName = DataComponentTypes.CUSTOM_NAME;

        if (((ItemStack) stack).contains(customName)) {
            return true;
        } else {
            ComponentType lore = DataComponentTypes.LORE;
            Object var15 = ((ItemStack) stack).get(lore);
            LoreComponent var16 = (LoreComponent) var15;
            if (var16 != null) {
                if (!((List) var16.lines()).isEmpty()) {
                    return true;
                }
            }

            ComponentType customData = DataComponentTypes.CUSTOM_DATA;
            Object var21 = ((ItemStack) stack).get(customData);
            NbtComponent var22 = (NbtComponent) var21;
            if (var22 != null) {
                if (!var22.isEmpty()) {
                    return true;
                }
            }

            ComponentType itemName = DataComponentTypes.ITEM_NAME;
            Object var26 = ((ItemStack) stack).get(itemName);
            Text var27 = (Text) var26;
            if (!(var27 != null)) return false;
            String string =
                    ((ItemStack) stack).getItem().getDefaultStack().getName().getString();
            return !var27.getString().equals(string);
        }
    }

    public static boolean hasValuableEquipmentEnchantmentBody(Object stack) {
        ComponentType enchantments = DataComponentTypes.ENCHANTMENTS;
        Object var12 = ((ItemStack) stack).get(enchantments);
        ItemEnchantmentsComponent var13 = (ItemEnchantmentsComponent) var12;
        if (!(var13 != null)) return false;
        if (!(!var13.isEmpty())) return false;
        Iterator var17 = ((Set) var13.getEnchantmentEntries()).iterator();
        while (true) {
            if (!var17.hasNext()) {
                return false;
            }

            Object var19 = var17.next();
            Entry var20 = (Entry) var19;
            Object key = var20.getKey();
            RegistryEntry var22 = (RegistryEntry) key;
            int intValue = var20.getIntValue();
            Object var24 = var22.value();

            int maxLevel = ((Enchantment) var24).getMaxLevel();
            if (intValue > maxLevel) {
                break;
            }

            RegistryKey mending = Enchantments.MENDING;

            if (var22.matchesKey(mending)) {
                break;
            }

            RegistryKey unbreaking = Enchantments.UNBREAKING;

            if (var22.matchesKey(unbreaking)) {
                if (intValue >= 4) {
                    break;
                }
            }

            RegistryKey protection = Enchantments.PROTECTION;

            if (var22.matchesKey(protection)) {
                if (intValue >= 4) {
                    break;
                }
            }

            RegistryKey sharpness = Enchantments.SHARPNESS;

            if (var22.matchesKey(sharpness)) {
                if (intValue >= 5) {
                    break;
                }
            }
        }
        return true;
    }
}
