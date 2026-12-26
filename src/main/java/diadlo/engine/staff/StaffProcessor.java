package diadlo.engine.staff;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import diadlo.engine.config.ConfigProcessor;

import java.util.ArrayList;
import java.util.List;

public class StaffProcessor extends ConfigProcessor<StaffConstructor> {
    @Override
    protected List<StaffConstructor> a(String json) throws Exception {
        if (json != null && !json.trim().isEmpty() && !"[]".equals(json.trim())) {
            JsonArray array = JsonParser.parseString(json).getAsJsonArray();
            List<StaffConstructor> list = new ArrayList<>();

            for (JsonElement el : array) {
                if (el.isJsonObject()) {
                    JsonObject obj = el.getAsJsonObject();
                    if (obj.has("name")) {
                        list.add(new StaffConstructor(obj.get("name").getAsString()));
                    }
                }
            }

            return list;
        } else {
            return new ArrayList<>();
        }
    }

    @Override
    protected String a(List<StaffConstructor> data) throws Exception {
        JsonArray array = new JsonArray();

        for (StaffConstructor constructor : data) {
            JsonObject obj = new JsonObject();
            obj.addProperty("name", constructor.a());
            array.add(obj);
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(array);
    }

    @Override
    protected String b() {
        return "staff.json";
    }

    public List<StaffConstructor> a() {
        return new ArrayList<>(this.d);
    }

    public void b(String name) {
        if (!this.d(name)) {
            this.d.add(new StaffConstructor(name));
        }
    }

    public void c(String name) {
        this.d.removeIf(staff -> staff.a().equalsIgnoreCase(name));
    }

    public boolean d(String name) {
        return this.d.stream().anyMatch(staff -> staff.a().equalsIgnoreCase(name));
    }

    public void f() {
        this.d.clear();
    }
}
