package diadlo.ui.gui.themes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import diadlo.Diadlo;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ThemeManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static File getThemeDirectory() {
        File dir;
        if (Diadlo.get != null && Diadlo.get.root != null) {
            dir = new File(Diadlo.get.root, "themes");
        } else {
            String sysDrive = System.getenv("SystemDrive");
            if (sysDrive == null) {
                sysDrive = "C:";
            }

            dir = new File(sysDrive + File.separator + "Diadlo client" + File.separator + "themes");
        }

        if (!dir.exists()) {
            dir.mkdirs();
        }

        return dir;
    }

    public List<String> getThemeNames() {
        File dir = getThemeDirectory();
        File[] files =
                dir.listFiles((d, namex) -> namex.endsWith(".json") || namex.endsWith(".file"));
        if (files == null) {
            return Collections.emptyList();
        } else {
            List<String> names = new ArrayList<>();

            for (File file : files) {
                String name = file.getName();
                if (name.endsWith(".json")) {
                    names.add(name.substring(0, name.length() - 5));
                } else if (name.endsWith(".file")) {
                    names.add(name.substring(0, name.length() - 5));
                }
            }

            return names;
        }
    }

    public ThemeManager.Theme loadTheme(String name) {
        if (name != null && !name.trim().isEmpty()) {
            File dir = getThemeDirectory();
            File file = new File(dir, name.trim() + ".json");
            if (!file.exists()) {
                file = new File(dir, name.trim() + ".file");
            }

            if (!file.exists()) {
                return null;
            } else {
                ThemeManager.Theme theme = new ThemeManager.Theme(name);

                try {
                    String fileContent = Files.readString(file.toPath(), StandardCharsets.UTF_8);
                    JsonObject config = JsonParser.parseString(fileContent).getAsJsonObject();
                    if (config.has("presetName")) {
                        theme.presetName = config.get("presetName").getAsString();
                    }

                    if (config.has("creator")) {
                        theme.creator = config.get("creator").getAsString();
                    }

                    if (config.has("presetColors")) {
                        JsonArray colorsArray = config.getAsJsonArray("presetColors");
                        theme.presetColors = new int[colorsArray.size()];

                        for (int i = 0; i < colorsArray.size(); i++) {
                            theme.presetColors[i] = colorsArray.get(i).getAsInt();
                        }
                    }
                } catch (Exception var9) {
                    System.err.println(
                            "[ThemeManager] Failed to load theme: "
                                    + name
                                    + " - "
                                    + var9.getMessage());
                }

                return theme;
            }
        } else {
            return null;
        }
    }

    public void saveTheme(String name, ThemeEditor.ThemePreset preset, String creator) {
        if (name != null && !name.trim().isEmpty() && preset != null) {
            try {
                File dir = getThemeDirectory();
                File file = new File(dir, name.trim() + ".json");
                JsonObject config = new JsonObject();
                config.addProperty("presetName", preset.getName());
                config.addProperty("creator", creator != null ? creator : "User");
                JsonArray colorsArray = new JsonArray();

                for (int color : preset.getColors()) {
                    colorsArray.add(color);
                }

                config.add("presetColors", colorsArray);
                Files.writeString(file.toPath(), GSON.toJson(config), StandardCharsets.UTF_8);
            } catch (Exception var12) {
                System.err.println(
                        "[ThemeManager] Failed to save theme: "
                                + name
                                + " - "
                                + var12.getMessage());
            }
        }
    }

    public boolean deleteTheme(String name) {
        if (name != null && !name.trim().isEmpty()) {
            File dir = getThemeDirectory();
            File file = new File(dir, name.trim() + ".json");
            if (file.exists()) {
                return file.delete();
            } else {
                File fileOld = new File(dir, name.trim() + ".file");
                return fileOld.exists() ? fileOld.delete() : false;
            }
        } else {
            return false;
        }
    }

    public static class Theme {
        private final String name;
        private final File file;
        private String presetName;
        private int[] presetColors;
        private String creator;

        public Theme(String name) {
            this.name = name;
            this.file = new File(ThemeManager.getThemeDirectory(), name + ".json");
        }

        public String getName() {
            return this.name;
        }

        public File getFile() {
            return this.file;
        }

        public String getPresetName() {
            return this.presetName;
        }

        public void setPresetName(String presetName) {
            this.presetName = presetName;
        }

        public int[] getPresetColors() {
            return this.presetColors;
        }

        public void setPresetColors(int[] presetColors) {
            this.presetColors = presetColors;
        }

        public String getCreator() {
            return this.creator;
        }

        public void setCreator(String creator) {
            this.creator = creator;
        }
    }
}
