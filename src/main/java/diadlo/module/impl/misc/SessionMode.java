package diadlo.module.impl.misc;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

@IModule(name = "SessionMode", category = Category.MISC,
        description = "Сам запускает обычное окно Minecraft и общую серверную сессию")
public final class SessionMode extends Module {
    public SessionMode() {
        this.defaultEnabled = readPreference();
        this.enable = this.defaultEnabled;
    }

    @Override public void onEnable() { super.onEnable(); savePreference(true); }
    @Override public void onDisable() { super.onDisable(); savePreference(false); }

    private static Path preference() {
        return FabricLoader.getInstance().getConfigDir().resolve("diadlo-safe-mod.txt");
    }

    private static boolean readPreference() {
        try { return !Files.exists(preference()) || Boolean.parseBoolean(Files.readString(preference()).trim()); }
        catch (Exception ignored) { return true; }
    }

    private static void savePreference(boolean value) {
        try {
            Files.createDirectories(preference().getParent());
            Files.writeString(preference(), Boolean.toString(value));
        } catch (Exception ignored) {}
    }
}
