package diadlo.utils.cfg;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.apache.commons.io.FilenameUtils;

import diadlo.Diadlo;
import diadlo.managers.impl.ClientConfig;
import diadlo.managers.impl.dragmanager.DraggingManager;
import diadlo.module.api.Module;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;

@Environment(EnvType.CLIENT)
public final class ConfigManager extends Manager<Config> {
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String OS = System.getProperty("os.name").toLowerCase();
    private static final boolean IS_WINDOWS = OS.contains("win");
    private static final boolean IS_LINUX =
            OS.contains("nix") || OS.contains("nux") || OS.contains("aix");
    public static final File configDirectory = getConfigDirectory();
    private static final ArrayList<Config> loadedConfigs = new ArrayList<>();
    private static String lastLoadedConfig = "default";
    private volatile boolean saving = false;
    private volatile boolean loading = false;
    private final java.util.concurrent.ScheduledExecutorService saveWorker = java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> { Thread t = new Thread(r, "Diadlo config save"); t.setDaemon(true); return t; });
    private java.util.concurrent.ScheduledFuture<?> pendingSave;
    private long configGeneration;

    private static File getConfigDirectory() {
        if (IS_LINUX) {
            String homeDir = System.getProperty("user.home");
            return new File(
                    homeDir, ".diadlo" + File.separator + "configs" + File.separator + "cfg");
        } else if (Diadlo.get != null && Diadlo.get.root != null) {
            return new File(Diadlo.get.root, "configs" + File.separator + "cfg");
        } else {
            String sysDrive = System.getenv("SystemDrive");
            if (sysDrive == null) {
                sysDrive = "C:";
            }

            return new File(
                    sysDrive
                            + File.separator
                            + "Diadlo client"
                            + File.separator
                            + "configs"
                            + File.separator
                            + "cfg");
        }
    }

    public ConfigManager() {
        this.setContents(loadConfigs());
        configDirectory.mkdirs();
    }

    private static ArrayList<Config> loadConfigs() {
        File[] files = configDirectory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (FilenameUtils.getExtension(file.getName()).equals("json")) {
                    loadedConfigs.add(new Config(FilenameUtils.removeExtension(file.getName())));
                }
            }
        }

        return loadedConfigs;
    }

    public static ArrayList<Config> getLoadedConfigs() {
        return loadedConfigs;
    }

    public void load() {
        if (!configDirectory.exists()) {
            configDirectory.mkdirs();
        }

        if (configDirectory != null) {
            File[] files =
                    configDirectory.listFiles(
                            fx ->
                                    !fx.isDirectory()
                                            && FilenameUtils.getExtension(fx.getName())
                                                    .equals("json"));

            for (File f : files) {
                String configName = FilenameUtils.removeExtension(f.getName()).replace(" ", "");
                if (this.findConfig(configName) == null) {
                    Config config = new Config(configName);
                    loadedConfigs.add(config);
                }
            }
        }
    }

    public static String getLastLoadedConfig() {
        return lastLoadedConfig;
    }

    public static void setLastLoadedConfig(String name) {
        lastLoadedConfig = name;
    }

    public synchronized boolean loadConfig(String configName) {
        if (configName == null || configName.isBlank()) return false;
        configName = configName.trim().replaceFirst("(?i)\\.json$", "");
        Config config = findConfig(configName);
        if (config == null) return false;
        loading = true; configGeneration++;
        if (pendingSave != null) pendingSave.cancel(false);
        try (BufferedReader reader = Files.newBufferedReader(config.getFile().toPath(), StandardCharsets.UTF_8)) {
            JsonObject object = JsonParser.parseReader(reader).getAsJsonObject();
            if (!object.has("Features")) {
                for (String key : new String[]{"Modules", "modules", "features"})
                    if (object.has(key) && object.get(key).isJsonObject()) { object.add("Features", object.get(key)); break; }
            }
            if (!object.has("Features") || !object.get("Features").isJsonObject()) return false;
            config.load(object);
            lastLoadedConfig = config.getName();
            ClientConfig.getInstance().onConfigSelected(lastLoadedConfig);
            return true;
        } catch (Exception failure) {
            org.slf4j.LoggerFactory.getLogger("Diadlo client").warn("Could not load config {}", configName, failure);
            return false;
        } finally { loading = false; }
    }

    public synchronized boolean saveConfig(String configName) {
        if (configName != null && !configName.trim().isEmpty()) {
            Config config = this.findConfig(configName);
            if (config == null) {
                config = new Config(configName);
                this.getContents().add(config);
            }

            try {
                String contentPrettyPrint = PRETTY_GSON.toJson(config.save());
                File targetFile = config.getFile();
                File dir = targetFile.getParentFile();
                if (dir != null && !dir.exists()) {
                    dir.mkdirs();
                }

                File tempFile = new File(dir, targetFile.getName() + ".tmp");
                Files.writeString(tempFile.toPath(), contentPrettyPrint, StandardCharsets.UTF_8);
                try {
                    Files.move(tempFile.toPath(), targetFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
                } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
                    Files.move(tempFile.toPath(), targetFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                boolean success = true;
                if (success) {
                    lastLoadedConfig = configName;
                    ClientConfig.getInstance().onConfigSelected(configName);
                }

                return success;
            } catch (Exception var8) {
                System.err.println(
                        "[Diadlo client] Failed to save config '"
                                + configName
                                + "': "
                                + var8.getMessage());
                return false;
            }
        } else {
            return false;
        }
    }

    public Config findConfig(String configName) {
        if (configName == null) {
            return null;
        } else {
            for (Config config : this.getContents()) {
                if (config.getName().equalsIgnoreCase(configName)) {
                    return config;
                }
            }

            File file = new File(configDirectory, configName + ".json");
            return file.exists() && file.length() > 2L ? new Config(configName) : null;
        }
    }

    public boolean deleteConfig(String configName) {
        if (configName == null) {
            return false;
        } else {
            Config config = this.findConfig(configName);
            if (config == null) {
                return false;
            } else {
                File f = config.getFile();
                this.getContents().remove(config);
                return f.exists() && f.delete();
            }
        }
    }

    public synchronized void autoSave() {
        if (loading || Diadlo.get == null || Diadlo.get.configManager == null) return;
        long generation = configGeneration;
        if (pendingSave != null) pendingSave.cancel(false);
        pendingSave = saveWorker.schedule(() -> net.minecraft.client.MinecraftClient.getInstance().execute(() -> {
            synchronized (this) {
                if (loading || configGeneration != generation) return;
                saveConfig(lastLoadedConfig == null ? "default" : lastLoadedConfig);
                DraggingManager.getInstance().save();
            }
        }), 350, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    public void resetToDefaults() {
        if (Diadlo.get != null && Diadlo.get.manager != null) {
            for (Module module : Diadlo.get.manager.module) {
                if (module.enable) {
                    module.setState(false);
                }

                module.bind = 0;

                for (Setting set : module.getSettings()) {
                    try {
                        if (set instanceof BooleanSetting bs) {
                            bs.set(bs.defaultVal);
                        } else if (set instanceof SliderSetting ss) {
                            ss.set(ss.defaultVal);
                        } else if (set instanceof ModeSetting ms) {
                            ms.set(ms.defaultVal);
                        } else if (set instanceof StringSetting str) {
                            str.setValue("");
                        }
                    } catch (Exception var9) {
                    }
                }
            }

            this.autoSave();
        }
    }
}
