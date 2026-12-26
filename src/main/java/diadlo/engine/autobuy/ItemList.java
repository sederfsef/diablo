package diadlo.engine.autobuy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import diadlo.ui.wheel.ItemStorageUtil;

import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Environment(EnvType.CLIENT)
public final class ItemList {
    private static final List<AutoBuyItem> ITEMS = new ArrayList<>();
    private static boolean itemsLoaded = false;

    public static List<AutoBuyItem> getItems() {
        if (!itemsLoaded) {
            itemsLoaded = true;
            loadAllItems();
        }

        return Collections.unmodifiableList(ITEMS);
    }

    public static void reloadIfWorldLoaded() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.world != null) {
            loadAllItems();
        }
    }

    public static String cleanName(String raw) {
        if (raw == null) {
            return "";
        } else {
            String s = raw.replaceAll("§.", "").replaceAll("&[0-9a-zA-Z]", "").trim();
            s = s.replaceAll("(?i)123|xxx", "");
            s = s.replace("[☠]", "[★]").replace("[ ]", "[★]").replace("[]", "[★]");
            return s.replaceAll("\\s+", " ").trim();
        }
    }

    public static String cleanSearchQuery(String cleanName) {
        if (cleanName == null) {
            return "";
        } else {
            String q =
                    cleanName.replaceAll("(?i)\\[★\\]|\\[☠\\]|\\[\\]|\\[ \\]|123|xxx", "").trim();
            q = q.replaceAll("\\s+", " ").trim();
            return q.isEmpty() ? cleanName : q;
        }
    }

    public static boolean isIgnoredItem(String name) {
        if (name == null) {
            return true;
        } else {
            String lower = name.toLowerCase(Locale.ROOT);
            return lower.contains("spookytime")
                    || lower.startsWith("shop.")
                    || lower.contains("выбор сервера")
                    || lower.contains("выбор серверов");
        }
    }

    public static void applyCustomStack(String rawName, ItemStack customStack) {
        applyCustomStack(rawName, customStack, null);
    }

    public static String cleanLoreKeyword(String text) {
        return text == null
                ? ""
                : text.toLowerCase(Locale.ROOT)
                        .replace('ё', 'е')
                        .replaceAll("§.", "")
                        .replaceAll("&[0-9a-zA-Z]", "")
                        .replaceAll("(?i)123|xxx", "")
                        .replaceAll("[^a-zA-Z0-9а-яА-ЯёЁ]", "")
                        .trim();
    }

    private static void extractLoreText(JsonElement elem, StringBuilder sb) {
        if (elem != null) {
            if (elem.isJsonPrimitive()) {
                sb.append(elem.getAsString());
            } else if (elem.isJsonObject()) {
                JsonObject obj = elem.getAsJsonObject();
                if (obj.has("text")) {
                    sb.append(obj.get("text").getAsString());
                }

                if (obj.has("extra") && obj.get("extra").isJsonArray()) {
                    for (JsonElement child : obj.getAsJsonArray("extra")) {
                        extractLoreText(child, sb);
                    }
                }
            } else if (elem.isJsonArray()) {
                for (JsonElement child : elem.getAsJsonArray()) {
                    extractLoreText(child, sb);
                }
            }
        }
    }

    public static void applyCustomStack(String rawName, ItemStack customStack, String rawJson) {
        if (rawName != null && !isIgnoredItem(rawName)) {
            String name = cleanName(rawName);
            if (!name.isEmpty() && !isIgnoredItem(name)) {
                String searchQuery = cleanSearchQuery(name);
                AutoBuyItem targetItem = null;

                for (AutoBuyItem item : ITEMS) {
                    if (item.getName().equalsIgnoreCase(name)) {
                        targetItem = item;
                        break;
                    }
                }

                if (targetItem == null) {
                    targetItem = new AutoBuyItem(customStack, name, false);
                    ITEMS.add(targetItem);
                } else if (customStack != null && !customStack.isEmpty()) {
                    targetItem.setStack(customStack);
                }

                targetItem.searchQuery(searchQuery);
                if (customStack != null && !customStack.isEmpty()) {
                    if (targetItem.getItem() == null || targetItem.getItem() == Items.AIR) {
                        targetItem.setItem(customStack.getItem());
                    }

                    if (targetItem.getRequiredEnchantments().isEmpty()) {
                        ItemEnchantmentsComponent enchComp =
                                (ItemEnchantmentsComponent)
                                        customStack.getOrDefault(
                                                DataComponentTypes.ENCHANTMENTS,
                                                ItemEnchantmentsComponent.DEFAULT);
                        if (enchComp.isEmpty()
                                && customStack.contains(DataComponentTypes.STORED_ENCHANTMENTS)) {
                            enchComp =
                                    (ItemEnchantmentsComponent)
                                            customStack.getOrDefault(
                                                    DataComponentTypes.STORED_ENCHANTMENTS,
                                                    ItemEnchantmentsComponent.DEFAULT);
                        }

                        for (RegistryEntry<Enchantment> entry : enchComp.getEnchantments()) {
                            String enchId =
                                    entry.getKey()
                                            .map(
                                                    k ->
                                                            k.getValue()
                                                                    .getPath()
                                                                    .toLowerCase(Locale.ROOT))
                                            .orElse("");
                            if (!enchId.isEmpty()) {
                                targetItem.addRequiredEnchantment(enchId, enchComp.getLevel(entry));
                            }
                        }
                    }

                    if (targetItem.getRequiredLoreKeywords().isEmpty()) {
                        LoreComponent loreComp =
                                (LoreComponent) customStack.get(DataComponentTypes.LORE);
                        if (loreComp != null) {
                            boolean foundOrig = false;

                            for (Text line : loreComp.lines()) {
                                String cl = cleanLoreKeyword(line.getString());
                                if (cl.contains("оригинальныйпредмет")) {
                                    targetItem.addRequiredLoreKeyword("оригинальныйпредмет");
                                    foundOrig = true;
                                    break;
                                }
                            }

                            if (!foundOrig) {
                                for (Text linex : loreComp.lines()) {
                                    String cl = cleanLoreKeyword(linex.getString());
                                    if (!cl.contains("цена")
                                            && !cl.contains("баланс")
                                            && !cl.contains("купить")
                                            && !cl.contains("клик")
                                            && !cl.contains("лкм")
                                            && !cl.contains("пкм")
                                            && cl.length() >= 4) {
                                        targetItem.addRequiredLoreKeyword(
                                                cl.length() > 12 ? cl.substring(0, 12) : cl);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }

                if (rawJson != null && !rawJson.isEmpty()) {
                    try {
                        JsonObject root = JsonParser.parseString(rawJson).getAsJsonObject();
                        if (root.has("id")) {
                            Identifier id = Identifier.tryParse(root.get("id").getAsString());
                            if (id != null) {
                                Item mcItem = (Item) Registries.ITEM.get(id);
                                if (mcItem != null && mcItem != Items.AIR) {
                                    targetItem.setItem(mcItem);
                                    if (targetItem.getStack() == null
                                            || targetItem.getStack().isEmpty()) {
                                        targetItem.setStack(new ItemStack(mcItem));
                                    }
                                }
                            }
                        }

                        if (root.has("components")) {
                            JsonObject comp = root.getAsJsonObject("components");
                            if (comp.has("minecraft:enchantments")) {
                                JsonObject enchs = comp.getAsJsonObject("minecraft:enchantments");

                                for (String k : enchs.keySet()) {
                                    int lvl = enchs.get(k).getAsInt();
                                    String enchName =
                                            k.replace("minecraft:", "").toLowerCase(Locale.ROOT);
                                    targetItem.addRequiredEnchantment(enchName, lvl);
                                }
                            }

                            if (comp.has("minecraft:lore")) {
                                JsonElement loreElem = comp.get("minecraft:lore");
                                List<String> loreLines = new ArrayList<>();
                                if (loreElem.isJsonArray()) {
                                    for (JsonElement lineElem : loreElem.getAsJsonArray()) {
                                        StringBuilder sb = new StringBuilder();
                                        extractLoreText(lineElem, sb);
                                        String cl = cleanLoreKeyword(sb.toString());
                                        if (!cl.isEmpty()) {
                                            loreLines.add(cl);
                                        }
                                    }
                                }

                                boolean foundOrig = false;

                                for (String linexx : loreLines) {
                                    if (linexx.contains("оригинальныйпредмет")) {
                                        targetItem.addRequiredLoreKeyword("оригинальныйпредмет");
                                        foundOrig = true;
                                        break;
                                    }
                                }

                                if (!foundOrig) {
                                    for (String linexxx : loreLines) {
                                        if (!linexxx.contains("цена")
                                                && !linexxx.contains("баланс")
                                                && !linexxx.contains("купить")
                                                && !linexxx.contains("клик")
                                                && !linexxx.contains("лкм")
                                                && !linexxx.contains("пкм")
                                                && linexxx.length() >= 4) {
                                            targetItem.addRequiredLoreKeyword(
                                                    linexxx.length() > 12
                                                            ? linexxx.substring(0, 12)
                                                            : linexxx);
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Throwable var14) {
                    }
                }
            }
        }
    }

    private static void loadAllItems() {
        loadBundledItems();
        loadCustomItems();
        ITEMS.removeIf(item -> isIgnoredItem(item.getName()));
    }

    private static void loadBundledItems() {
        try {
            label71:
            {
                try (InputStream in =
                        ItemList.class.getResourceAsStream("/assets/diadlo/autobuy_items.json")) {
                    if (in != null) {
                        try (InputStreamReader reader =
                                new InputStreamReader(in, StandardCharsets.UTF_8)) {
                            JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();

                            for (String key : obj.keySet()) {
                                if (!isIgnoredItem(key)) {
                                    String json = obj.get(key).getAsString();
                                    ItemStack stack = ItemStorageUtil.decode(json);
                                    applyCustomStack(key, stack, json);
                                }
                            }
                            break label71;
                        }
                    }
                }

                return;
            }
        } catch (Throwable var11) {
        }
    }

    public static void loadCustomItems() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null || mc.runDirectory == null) {
                return;
            }

            File file = new File(mc.runDirectory, "diadlo_custom_items.json");
            if (!file.exists()) {
                return;
            }

            try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
                JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();

                for (String key : obj.keySet()) {
                    if (!isIgnoredItem(key)) {
                        String json = obj.get(key).getAsString();
                        ItemStack stack = ItemStorageUtil.decode(json);
                        applyCustomStack(key, stack, json);
                    }
                }
            }
        } catch (Throwable var10) {
        }
    }

    public static AutoBuyItem getByName(String name) {
        if (name == null) {
            return null;
        } else {
            for (AutoBuyItem item : ITEMS) {
                if (item.getName().equalsIgnoreCase(name)) {
                    return item;
                }
            }

            return null;
        }
    }
}
