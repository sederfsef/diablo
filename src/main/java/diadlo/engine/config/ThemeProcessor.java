package diadlo.engine.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

public class ThemeProcessor extends ConfigProcessor<ThemeConstructor> {
    private ThemeType e = ThemeType.DARK;

    @Override
    protected List<ThemeConstructor> a(String json) throws Exception {
        if (json != null && !json.isBlank() && !json.trim().startsWith("[")) {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            if (obj.has("type")) {
                this.e = ThemeType.valueOf(obj.get("type").getAsString());
            }

            this.d.clear();

            for (ThemeInfo themeInfo : ThemeInfo.values()) {
                ThemeConstructor defaults = themeInfo.a(this.e);
                this.d.add(
                        new ThemeConstructor(
                                defaults.c(),
                                defaults.d(),
                                defaults.e(),
                                defaults.f(),
                                defaults.g()));
            }

            if (obj.has("primary")) {
                ThemeConstructor primary = this.a(ThemeInfo.PRIMARY);
                if (primary != null) {
                    primary.a(obj.get("primary").getAsInt());
                }
            }

            return this.d;
        } else {
            this.d.clear();
            this.d.addAll(this.createDefaultThemes());
            return this.d;
        }
    }

    @Override
    protected String a(List<ThemeConstructor> data) throws Exception {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", this.e.name());
        obj.addProperty("primary", this.a(ThemeInfo.PRIMARY).a());
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(obj);
    }

    public ThemeType a() {
        return this.e;
    }

    @Override
    protected String b() {
        return "theme.json";
    }

    public ThemeConstructor a(ThemeInfo type) {
        return this.d.stream()
                .filter(constructor -> constructor.c().equalsIgnoreCase(type.a().c()))
                .findFirst()
                .orElse(type.a(this.e));
    }

    private List<ThemeConstructor> createDefaultThemes() {
        List<ThemeConstructor> themes = new ArrayList<>();

        for (ThemeInfo themeInfo : ThemeInfo.values()) {
            ThemeConstructor defaults = themeInfo.a(this.e);
            themes.add(
                    new ThemeConstructor(
                            defaults.c(), defaults.d(), defaults.e(), defaults.f(), defaults.g()));
        }

        return themes;
    }
}
