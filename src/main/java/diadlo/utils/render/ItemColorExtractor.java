package diadlo.utils.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
public class ItemColorExtractor {
    private static final Map<Item, Integer> COLOR_CACHE = new ConcurrentHashMap<>();

    public static int getDominantColor(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            DyedColorComponent dyedColor =
                    (DyedColorComponent) stack.get(DataComponentTypes.DYED_COLOR);
            if (dyedColor != null) {
                return dyedColor.rgb();
            } else {
                Item item = stack.getItem();
                Integer cached = COLOR_CACHE.get(item);
                if (cached != null) {
                    return cached;
                } else {
                    int color = getColorByName(item);
                    COLOR_CACHE.put(item, color);
                    return color;
                }
            }
        } else {
            return 0;
        }
    }

    private static int getColorByName(Item item) {
        Identifier id = Registries.ITEM.getId(item);
        String path = id.getPath();
        if (path.contains("netherite")) {
            return 5061423;
        } else if (path.contains("diamond")) {
            return 4910553;
        } else if (path.contains("gold")) {
            return 16110658;
        } else if (path.contains("iron")) {
            return 13158600;
        } else if (path.contains("copper")) {
            return 12609600;
        } else if (path.contains("stone")
                && !path.contains("reds")
                && !path.contains("glow")
                && !path.contains("end")) {
            return 8026746;
        } else if (path.contains("wooden")) {
            return 10382144;
        } else if (path.contains("oak_log") || path.contains("oak_wood")) {
            return 7033136;
        } else if (path.contains("spruce_log") || path.contains("spruce_wood")) {
            return 3876880;
        } else if (path.contains("birch_log") || path.contains("birch_wood")) {
            return 13945242;
        } else if (path.contains("jungle_log") || path.contains("jungle_wood")) {
            return 5914656;
        } else if (path.contains("acacia_log") || path.contains("acacia_wood")) {
            return 7226400;
        } else if (path.contains("dark_oak_log") || path.contains("dark_oak_wood")) {
            return 3811090;
        } else if (path.contains("mangrove_log") || path.contains("mangrove_wood")) {
            return 7024680;
        } else if (path.contains("cherry_log") || path.contains("cherry_wood")) {
            return 13136522;
        } else if (path.contains("bamboo_block")) {
            return 11905088;
        } else if (path.contains("pale_oak")) {
            return 13156528;
        } else if (path.contains("_log") || path.contains("_wood")) {
            return 7032880;
        } else if (path.contains("oak_planks")) {
            return 10516554;
        } else if (path.contains("spruce_planks")) {
            return 7031590;
        } else if (path.contains("birch_planks")) {
            return 13154424;
        } else if (path.contains("jungle_planks")) {
            return 10516552;
        } else if (path.contains("acacia_planks")) {
            return 11558960;
        } else if (path.contains("dark_oak_planks")) {
            return 4073748;
        } else if (path.contains("mangrove_planks")) {
            return 8075312;
        } else if (path.contains("cherry_planks")) {
            return 14987448;
        } else if (path.contains("bamboo_planks")) {
            return 13154384;
        } else if (path.contains("_planks")) {
            return 10383424;
        } else if (path.contains("trident")) {
            return 1620152;
        } else if (path.contains("mace")) {
            return 6180414;
        } else if (path.contains("crossbow")) {
            return 5917244;
        } else if (path.contains("bow")) {
            return 9132602;
        } else if (path.contains("totem")) {
            return 2662496;
        } else if (path.contains("ender_pearl")) {
            return 1103984;
        } else if (path.contains("ender_eye") || path.contains("eye_of_ender")) {
            return 1370214;
        } else if (path.contains("blaze_rod")) {
            return 16755200;
        } else if (path.contains("blaze_powder")) {
            return 16763904;
        } else if (path.contains("fire_charge")) {
            return 16733440;
        } else if (path.contains("firework")) {
            return 16729156;
        } else if (path.contains("emerald")) {
            return 1562187;
        } else if (path.contains("amethyst")) {
            return 11032012;
        } else if (path.contains("lapis")) {
            return 2245836;
        } else if (path.contains("redstone")) {
            return 13369344;
        } else if (path.contains("glowstone")) {
            return 16768324;
        } else if (path.contains("prismarine")) {
            return 4892826;
        } else if (path.contains("quartz")) {
            return 15525082;
        } else if (path.contains("coal")) {
            return 3158064;
        } else if (path.contains("nether_star")) {
            return 16776680;
        } else if (path.contains("torch") || path.contains("lantern")) {
            return 16752688;
        } else if (path.contains("candle")) {
            return 15251552;
        } else if (path.contains("fire")) {
            return 16732176;
        } else if (path.contains("magma")) {
            return 13386752;
        } else if (path.contains("golden_apple") || path.contains("enchanted_golden_apple")) {
            return 16766720;
        } else if (path.contains("apple")) {
            return 13382451;
        } else if (path.contains("golden_carrot")) {
            return 16756736;
        } else if (path.contains("potion")) {
            return 12272878;
        } else if (path.contains("enchanted_book")) {
            return 10044671;
        } else if (path.contains("experience_bottle")) {
            return 8978244;
        } else if (path.contains("heart_of_the_sea")) {
            return 2130175;
        } else if (path.contains("nautilus")) {
            return 16759705;
        } else if (path.contains("conduit")) {
            return 8446207;
        } else if (path.contains("beacon")) {
            return 8454092;
        } else if (path.contains("shield")) {
            return 10188096;
        } else if (path.contains("lava_bucket")) {
            return 16737792;
        } else if (path.contains("water_bucket")) {
            return 3368703;
        } else if (path.contains("milk_bucket")) {
            return 16775408;
        } else if (path.contains("egg")) {
            return 16773328;
        } else if (path.contains("snowball")) {
            return 15266047;
        } else if (path.contains("slime")) {
            return 6736964;
        } else if (path.contains("wither")) {
            return 2236962;
        } else if (path.contains("soul")) {
            return 4508876;
        } else if (path.contains("warped")) {
            return 1356960;
        } else if (path.contains("crimson")) {
            return 10489888;
        } else if (path.contains("shroomlight")) {
            return 16755268;
        } else if (path.contains("crying_obsidian")) {
            return 6693580;
        } else if (path.contains("chorus")) {
            return 11167436;
        } else if (path.contains("end_crystal")) {
            return 16746700;
        } else if (path.contains("shulker")) {
            return 11171771;
        } else if (path.contains("elytra")) {
            return 10061994;
        } else {
            return path.contains("dragon") ? 1710638 : 0;
        }
    }

    public static void clearCache() {
        COLOR_CACHE.clear();
    }
}
