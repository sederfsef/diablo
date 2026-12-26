package diadlo.engine.autobuy;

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
import diadlo.module.impl.player.AutoBuy;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Environment(EnvType.CLIENT)
public final class AutoBuyConfigManager {
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();

    private AutoBuyConfigManager() {}

    public static File getConfigDirectory() {
        File dir;
        if (Diadlo.get != null && Diadlo.get.root != null) {
            dir = new File(Diadlo.get.root, "configs" + File.separator + "autobuy");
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
                                    + "autobuy");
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
                settings.addProperty("autoParser", AutoBuy.autoParser.get());
                settings.addProperty("autoParserPercent", AutoBuy.autoParserPercent.get());
                settings.addProperty("antiAfk", AutoBuy.antiAfk.get());
                settings.addProperty("shulkerValuation", AutoBuy.shulkerValuation.get());
                settings.addProperty("autoRefresh", AutoBuy.autoRefresh.get());
                settings.addProperty("soundAlert", AutoBuy.soundAlert.get());
                settings.addProperty("chatLogs", AutoBuy.chatLogs.get());
                root.add("settings", settings);
                JsonArray itemsArray = new JsonArray();

                for (AutoBuyItem item : ItemList.getItems()) {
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
                    boolean var20;
                    try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
                        JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                        if (root.has("settings")) {
                            JsonObject settings = root.getAsJsonObject("settings");
                            if (settings.has("autoParser")) {
                                AutoBuy.autoParser.set(settings.get("autoParser").getAsBoolean());
                            }

                            if (settings.has("autoParserPercent")) {
                                AutoBuy.autoParserPercent.set(
                                        settings.get("autoParserPercent").getAsDouble());
                            }

                            if (settings.has("antiAfk")) {
                                AutoBuy.antiAfk.set(settings.get("antiAfk").getAsBoolean());
                            }

                            if (settings.has("shulkerValuation")) {
                                AutoBuy.shulkerValuation.set(
                                        settings.get("shulkerValuation").getAsBoolean());
                            }

                            if (settings.has("autoRefresh")) {
                                AutoBuy.autoRefresh.set(settings.get("autoRefresh").getAsBoolean());
                            }

                            if (settings.has("soundAlert")) {
                                AutoBuy.soundAlert.set(settings.get("soundAlert").getAsBoolean());
                            }

                            if (settings.has("chatLogs")) {
                                AutoBuy.chatLogs.set(settings.get("chatLogs").getAsBoolean());
                            }
                        }

                        if (root.has("items")) {
                            JsonArray itemsArray = root.getAsJsonArray("items");

                            for (AutoBuyItem item : ItemList.getItems()) {
                                item.setEnabled(false);
                            }

                            for (JsonElement el : itemsArray) {
                                if (el.isJsonObject()) {
                                    JsonObject obj = el.getAsJsonObject();
                                    String itemName =
                                            obj.has("name") ? obj.get("name").getAsString() : "";
                                    boolean enabled =
                                            obj.has("enabled") && obj.get("enabled").getAsBoolean();
                                    long maxPrice =
                                            obj.has("maxPrice")
                                                    ? obj.get("maxPrice").getAsLong()
                                                    : 0L;

                                    for (AutoBuyItem it : ItemList.getItems()) {
                                        if (it.getName().equalsIgnoreCase(itemName)) {
                                            it.setEnabled(enabled);
                                            it.setMaxPrice(maxPrice);
                                            break;
                                        }
                                    }
                                }
                            }
                        }

                        var20 = true;
                    }

                    return var20;
                } catch (Exception var17) {
                    var17.printStackTrace();
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    public static boolean deleteConfig(String name) {
        if (name != null && !name.trim().isEmpty()) {
            File dir = getConfigDirectory();
            File file = new File(dir, name.trim() + ".json");
            return file.exists() ? file.delete() : false;
        } else {
            return false;
        }
    }
}
