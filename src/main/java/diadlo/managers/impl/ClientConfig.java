package diadlo.managers.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import diadlo.Diadlo;
import diadlo.ui.gui.themes.DefaultThemePresets;
import diadlo.ui.gui.themes.ThemeEditor;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final ClientConfig INSTANCE = new ClientConfig();
    private String selectedTheme = "Имя: Персиковая";
    private String selectedConfig = "default";

    public static ClientConfig getInstance() {
        return INSTANCE;
    }

    public String getSelectedTheme() {
        return this.selectedTheme;
    }

    public void setSelectedTheme(String selectedTheme) {
        this.selectedTheme = selectedTheme;
    }

    public String getSelectedConfig() {
        return this.selectedConfig;
    }

    public void setSelectedConfig(String selectedConfig) {
        this.selectedConfig = selectedConfig;
    }

    public static File getConfigFile() {
        File dir;
        if (Diadlo.get != null && Diadlo.get.root != null) {
            dir = new File(Diadlo.get.root, "temp");
        } else {
            String sysDrive = System.getenv("SystemDrive");
            if (sysDrive == null) {
                sysDrive = "C:";
            }

            dir = new File(sysDrive + File.separator + "Diadlo client" + File.separator + "temp");
        }

        if (!dir.exists()) {
            dir.mkdirs();
        }

        return new File(dir, "client_config.json");
    }

    public void saveCurrentSettings() {
        try {
            File file = getConfigFile();
            JsonObject obj = new JsonObject();
            if (this.selectedTheme != null) {
                obj.addProperty("selectedTheme", this.selectedTheme);
            }

            if (this.selectedConfig != null) {
                obj.addProperty("selectedConfig", this.selectedConfig);
            }

            Files.writeString(file.toPath(), GSON.toJson(obj), StandardCharsets.UTF_8);
        } catch (Exception var3) {
            System.err.println("[ClientConfig] Failed to save settings: " + var3.getMessage());
        }
    }

    public void applySettings() {
        try {
            File file = getConfigFile();
            if (!file.exists()) {
                File oldFile = new File(file.getParentFile(), "client_config.file");
                if (!oldFile.exists()) {
                    return;
                }

                file = oldFile;
            }

            String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            JsonObject obj = JsonParser.parseString(content).getAsJsonObject();
            if (obj.has("selectedTheme")) {
                this.selectedTheme = obj.get("selectedTheme").getAsString();
            }

            if (obj.has("selectedConfig")) {
                this.selectedConfig = obj.get("selectedConfig").getAsString();
            }

            this.applyThemeSettings();
        } catch (Exception var4) {
            System.err.println("[ClientConfig] Failed to apply settings: " + var4.getMessage());
        }
    }

    public void applyThemeSettings() {
        if (this.selectedTheme != null && !this.selectedTheme.trim().isEmpty()) {
            int[] colors = ThemeEditor.findPresetColors(this.selectedTheme);
            if (colors != null) {
                String clean = this.selectedTheme.trim();
                if (clean.contains(": ")) {
                    clean = clean.substring(clean.indexOf(": ") + 2).trim();
                }

                String canonicalName = "Имя: " + clean;
                boolean isCustom =
                        !DefaultThemePresets.getDefaultPresets().containsKey(canonicalName);
                ThemeEditor.applyPresetDirect(colors, canonicalName, isCustom);
            }
        }
    }

    public void onThemeApplied(String themeName) {
        this.selectedTheme = themeName;
        this.saveCurrentSettings();
    }

    public void onConfigSelected(String configName) {
        this.selectedConfig = configName;
        this.saveCurrentSettings();
    }
}
