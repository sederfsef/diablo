package diadlo.utils.cfg;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.managers.impl.ClientConfig;
import diadlo.module.api.Module;
import diadlo.renderengine.utils.animation.Animation;
import diadlo.renderengine.utils.animation.impl.EaseInOutQuad;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

@Environment(EnvType.CLIENT)
public final class Config implements ConfigUpdater {
    private final String name;
    private final File file;
    public Animation animation1 = new EaseInOutQuad(500, 1.0);
    public Animation animation2 = new EaseInOutQuad(300, 1.0);
    public Animation animation3 = new EaseInOutQuad(300, 1.0);
    public Animation animation4 = new EaseInOutQuad(300, 1.0);
    public Animation animation5 = new EaseInOutQuad(500, 1.0);

    public Config(String name) {
        this.name = name;
        this.file = new File(ConfigManager.configDirectory, name + ".json");
    }

    public File getFile() {
        return this.file;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public JsonObject save() {
        JsonObject jsonObject = new JsonObject();
        JsonObject modulesObject = new JsonObject();

        for (Module module : Diadlo.get.manager.module) {
            modulesObject.add(module.name, module.save());
        }

        jsonObject.add("Features", modulesObject);
        JsonObject draggablePositions = new JsonObject();
        Map<String, JsonObject> elementStates =
                DraggableManager.getInstance().snapshotElementStates();

        for (Entry<String, JsonObject> entry : elementStates.entrySet()) {
            draggablePositions.add(entry.getKey(), (JsonElement) entry.getValue());
        }

        jsonObject.add("DraggablePositions", draggablePositions);
        String activeTheme = ThemeEditor.getCurrentActiveTheme();
        if (activeTheme != null) {
            jsonObject.addProperty("activeTheme", activeTheme);
        }

        JsonObject themeColors = new JsonObject();

        for (ThemeSettings setting : ThemeSettings.values()) {
            themeColors.addProperty(setting.name(), ThemeEditor.getRawColor(setting));
        }

        jsonObject.add("themeColors", themeColors);
        return jsonObject;
    }

    @Override
    public void load(JsonObject object) {
        System.out.println("[Config] Loading config: " + this.name);
        if (object.has("Features")) {
            JsonObject modulesObject = object.getAsJsonObject("Features");
            int enabledCount = 0;

            for (Module module : Diadlo.get.manager.module) {
                if (module.enable) {
                    module.setState(false);
                }

                String savedName = module.name;
                if (!modulesObject.has(savedName)) for (String candidate : modulesObject.keySet()) {
                    String normalized = candidate.replace(" ", "").toLowerCase(java.util.Locale.ROOT);
                    String expected = module.name.replace(" ", "").toLowerCase(java.util.Locale.ROOT);
                    if (normalized.equals(expected) || (expected.equals("guimove") && normalized.equals("inventorywalk"))) { savedName = candidate; break; }
                }
                if (modulesObject.has(savedName)) {
                    module.load(modulesObject.getAsJsonObject(savedName));
                    if (module.enable) {
                        enabledCount++;
                        System.out.println("[Config] Module enabled: " + module.name);
                    }
                } else if (module.defaultEnabled) {
                    module.setState(true);
                    enabledCount++;
                    System.out.println("[Config] Module enabled by default: " + module.name);
                }
            }

            System.out.println("[Config] Total modules enabled: " + enabledCount);
        }

        if (object.has("DraggablePositions")) {
            JsonObject draggablePositions = object.getAsJsonObject("DraggablePositions");
            Map<String, JsonObject> elementStates = new HashMap<>();

            for (String key : draggablePositions.keySet()) {
                JsonObject posObject = draggablePositions.getAsJsonObject(key);
                elementStates.put(key, posObject);
            }

            DraggableManager.getInstance().loadElementStates(elementStates);
            System.out.println("[Config] Loaded " + elementStates.size() + " element states");
        }

        if (object.has("activeTheme")) {
            String activeTheme = object.get("activeTheme").getAsString();
            ClientConfig.getInstance().onThemeApplied(activeTheme);
            ThemeEditor.applyPreset(activeTheme);
        } else if (object.has("themeColors")) {
            JsonObject themeColors = object.getAsJsonObject("themeColors");

            for (ThemeSettings setting : ThemeSettings.values()) {
                if (themeColors.has(setting.name())) {
                    ThemeEditor.setColor(setting, themeColors.get(setting.name()).getAsInt());
                }
            }
        }
    }
}
