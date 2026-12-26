package diadlo.engine.autosell;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.apache.commons.io.FilenameUtils;

import diadlo.Diadlo;
import diadlo.engine.autobuy.AutoBuyItem;
import diadlo.module.impl.player.AutoSell;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Environment(EnvType.CLIENT)
public final class AutoSellConfigManager {
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();

    private AutoSellConfigManager() {}

    public static File getConfigDirectory() {
        File dir;
        if (Diadlo.get != null && Diadlo.get.root != null) {
            dir = new File(Diadlo.get.root, "configs" + File.separator + "autosell");
        } else {
            String sysDrive = System.getenv("SystemDrive");
            if (sysDrive == null) {
                sysDrive = "C:";
            }

            dir =
                    new File(
                            sysDrive
                                    + File.separator
                                    + "Diadlo client"
                                    + File.separator
                                    + "configs"
                                    + File.separator
                                    + "autosell");
        }

        if (!dir.exists()) {
            dir.mkdirs();
        }

        return dir;
    }

    public static List<String> getSavedConfigs() {
        File dir = getConfigDirectory();
        File[] files = dir.listFiles();
        List<String> list = new ArrayList<>();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()
                        && "json".equalsIgnoreCase(FilenameUtils.getExtension(file.getName()))) {
                    list.add(FilenameUtils.removeExtension(file.getName()));
                }
            }
        }

        Collections.sort(list, String.CASE_INSENSITIVE_ORDER);
        return list;
    }

    public static boolean saveConfig(String name) {
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            File dir = getConfigDirectory();
            File file = new File(dir, name + ".json");

            try {
                JsonObject root = new JsonObject();
                JsonObject settings = new JsonObject();
                settings.addProperty("sellMode", AutoSell.sellMode.get());
                settings.addProperty("bindKey", AutoSell.bindKey.get());
                settings.addProperty("autoParser", AutoSell.autoParser.get());
                settings.addProperty("autoParserPercent", AutoSell.autoParserPercent.get());
                settings.addProperty("antiAfk", AutoSell.antiAfk.get());
                settings.addProperty("sellFromInventory", AutoSell.sellFromInventory.get());
                settings.addProperty("soundAlert", AutoSell.soundAlert.get());
                settings.addProperty("chatLogs", AutoSell.chatLogs.get());
                root.add("settings", settings);
                JsonArray itemsArray = new JsonArray();

                for (AutoBuyItem item : AutoSellItemList.getItems()) {
                    JsonObject itemObj = new JsonObject();
                    itemObj.addProperty("name", item.getName());
                    itemObj.addProperty("enabled", item.isEnabled());
                    itemObj.addProperty("maxPrice", item.getMaxPrice());
                    itemsArray.add(itemObj);
                }

                root.add("items", itemsArray);

                try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                    PRETTY_GSON.toJson(root, writer);
                }

                return true;
            } catch (Exception var11) {
                var11.printStackTrace();
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean loadConfig(String name) {
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            File dir = getConfigDirectory();
            File file = new File(dir, name + ".json");
            if (!file.exists()) {
                return false;
            } else {
                try {
                    boolean var16;
                    try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
                        JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                        if (root.has("settings")) {
                            JsonObject settings = root.getAsJsonObject("settings");
                            if (settings.has("sellMode")) {
                                AutoSell.sellMode.set(settings.get("sellMode").getAsString());
                            }

                            if (settings.has("bindKey")) {
                                AutoSell.bindKey.set(settings.get("bindKey").getAsInt());
                            }

                            if (settings.has("autoParser")) {
                                AutoSell.autoParser.set(settings.get("autoParser").getAsBoolean());
                            }

                            if (settings.has("autoParserPercent")) {
                                AutoSell.autoParserPercent.set(
                                        settings.get("autoParserPercent").getAsDouble());
                            }

                            if (settings.has("antiAfk")) {
                                AutoSell.antiAfk.set(settings.get("antiAfk").getAsBoolean());
                            }

                            if (settings.has("sellFromInventory")) {
                                AutoSell.sellFromInventory.set(
                                        settings.get("sellFromInventory").getAsBoolean());
                            }

                            if (settings.has("soundAlert")) {
                                AutoSell.soundAlert.set(settings.get("soundAlert").getAsBoolean());
                            }

                            if (settings.has("chatLogs")) {
                                AutoSell.chatLogs.set(settings.get("chatLogs").getAsBoolean());
                            }
                        }

                        for (AutoBuyItem item : AutoSellItemList.getItems()) {
                            item.setEnabled(false);
                            item.setMaxPrice(0L);
                        }

                        if (root.has("items")) {
                            for (JsonElement el : root.getAsJsonArray("items")) {
                                if (el.isJsonObject()) {
                                    JsonObject itemObj = el.getAsJsonObject();
                                    if (itemObj.has("name")) {
                                        String itemName = itemObj.get("name").getAsString();
                                        AutoBuyItem target = AutoSellItemList.getByName(itemName);
                                        if (target != null) {
                                            if (itemObj.has("enabled")) {
                                                target.setEnabled(
                                                        itemObj.get("enabled").getAsBoolean());
                                            }

                                            if (itemObj.has("maxPrice")) {
                                                target.setMaxPrice(
                                                        itemObj.get("maxPrice").getAsLong());
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        var16 = true;
                    }

                    return var16;
                } catch (Exception var12) {
                    var12.printStackTrace();
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    public static boolean deleteConfig(String name) {
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            File dir = getConfigDirectory();
            File file = new File(dir, name + ".json");
            return file.exists() ? file.delete() : false;
        } else {
            return false;
        }
    }
}
