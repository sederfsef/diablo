package diadlo.ui;

import com.google.gson.Gson;
import diadlo.Diadlo;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Local presentation preferences, independent of gameplay configuration profiles. */
final class MainMenuPreferences {
    enum Style { CLOUDS, SUNSET, EMBER }
    Style style = Style.CLOUDS;
    float dim = 0.08F;

    private static Path file() {
        return Diadlo.get.root.toPath().resolve("temp/main-menu.json");
    }

    static MainMenuPreferences load() {
        try {
            if (Files.isRegularFile(file())) {
                MainMenuPreferences p = new Gson().fromJson(Files.readString(file(), StandardCharsets.UTF_8), MainMenuPreferences.class);
                if (p != null) {
                    if (p.style == null) p.style = Style.CLOUDS;
                    p.dim = Float.isFinite(p.dim) ? Math.clamp(p.dim, 0F, 0.55F) : 0.08F;
                    return p;
                }
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger("Diadlo client").warn("Could not load main menu preferences", e);
        }
        return new MainMenuPreferences();
    }

    void save() {
        try {
            Files.createDirectories(file().getParent());
            Path pending = file().resolveSibling("main-menu.json.tmp");
            Files.writeString(pending, new Gson().toJson(this), StandardCharsets.UTF_8);
            Files.move(pending, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger("Diadlo client").warn("Could not save main menu preferences", e);
        }
    }
}
