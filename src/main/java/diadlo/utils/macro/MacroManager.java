package diadlo.utils.macro;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import org.lwjgl.glfw.GLFW;

import diadlo.Diadlo;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

@Environment(EnvType.CLIENT)
public final class MacroManager {
    private static final MacroManager INSTANCE = new MacroManager();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Map<Integer, String> macros = new LinkedHashMap<>();
    private File file;
    private boolean loaded = false;

    private MacroManager() {}

    public static MacroManager getInstance() {
        return INSTANCE;
    }

    private File file() {
        if (this.file == null) {
            File dir = new File(Diadlo.get.root, "configs");
            dir.mkdirs();
            this.file = new File(dir, "macros.json");
        }

        return this.file;
    }

    public boolean add(String keyName, String command) {
        int key = keyToGlfw(keyName);
        if (key != -1 && command != null && !command.isBlank()) {
            this.macros.put(key, command.trim());
            this.save();
            return true;
        } else {
            return false;
        }
    }

    public boolean remove(String keyName) {
        int key = keyToGlfw(keyName);
        if (this.macros.remove(key) != null) {
            this.save();
            return true;
        } else {
            return false;
        }
    }

    public void clear() {
        this.macros.clear();
        this.save();
    }

    public Map<Integer, String> getMacros() {
        this.ensureLoaded();
        return this.macros;
    }

    public void onKeyPress(int key) {
        this.ensureLoaded();
        String command = this.macros.get(key);
        if (command != null) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && mc.player.networkHandler != null) {
                try {
                    if (command.startsWith("/")) {
                        mc.player.networkHandler.sendChatCommand(command.substring(1));
                    } else {
                        mc.player.networkHandler.sendChatMessage(command);
                    }
                } catch (Exception var5) {
                }
            }
        }
    }

    public static String keyName(int key) {
        String name = GLFW.glfwGetKeyName(key, 0);
        return name != null && !name.isEmpty() ? name.toUpperCase(Locale.ROOT) : "KEY_" + key;
    }

    public static int keyToGlfw(String s) {
        if (s != null && !s.isEmpty()) {
            String up = s.trim().toUpperCase(Locale.ROOT);
            if (up.length() == 1) {
                char c = up.charAt(0);
                if (c >= 'A' && c <= 'Z') {
                    return 65 + (c - 65);
                }

                if (c >= '0' && c <= '9') {
                    return 48 + (c - 48);
                }
            }

            switch (up) {
                case "SPACE":
                    return 32;
                case "ENTER":
                case "RETURN":
                    return 257;
                case "TAB":
                    return 258;
                case "LSHIFT":
                    return 340;
                case "RSHIFT":
                    return 344;
                case "LCTRL":
                case "LCONTROL":
                    return 341;
                case "RCTRL":
                case "RCONTROL":
                    return 345;
                default:
                    return -1;
            }
        } else {
            return -1;
        }
    }

    private void ensureLoaded() {
        if (!this.loaded) {
            this.loaded = true;

            try {
                File f = this.file();
                if (f.exists()) {
                    try (FileReader reader = new FileReader(f)) {
                        Type type = (new TypeToken<LinkedHashMap<String, String>>() {}).getType();
                        Map<String, String> raw = (Map<String, String>) GSON.fromJson(reader, type);
                        if (raw != null) {
                            this.macros.clear();

                            for (Entry<String, String> e : raw.entrySet()) {
                                try {
                                    this.macros.put(Integer.parseInt(e.getKey()), e.getValue());
                                } catch (NumberFormatException var9) {
                                }
                            }
                        }
                    }
                }
            } catch (Exception var11) {
            }
        }
    }

    private void save() {
        try {
            Map<String, String> raw = new LinkedHashMap<>();

            for (Entry<Integer, String> e : this.macros.entrySet()) {
                raw.put(String.valueOf(e.getKey()), e.getValue());
            }

            try (FileWriter writer = new FileWriter(this.file())) {
                GSON.toJson(raw, writer);
            }
        } catch (Exception var7) {
        }
    }
}
