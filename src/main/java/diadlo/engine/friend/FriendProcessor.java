package diadlo.engine.friend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import diadlo.engine.config.ConfigProcessor;

import java.util.ArrayList;
import java.util.List;

public class FriendProcessor extends ConfigProcessor<FriendConstructor> {
    @Override
    protected List<FriendConstructor> a(String json) throws Exception {
        if (json != null && !json.trim().isEmpty() && !"[]".equals(json.trim())) {
            JsonArray array = JsonParser.parseString(json).getAsJsonArray();
            List<FriendConstructor> list = new ArrayList<>();

            for (JsonElement el : array) {
                if (el.isJsonObject()) {
                    JsonObject obj = el.getAsJsonObject();
                    if (obj.has("name")) {
                        list.add(new FriendConstructor(obj.get("name").getAsString()));
                    }
                }
            }

            return list;
        } else {
            return new ArrayList<>();
        }
    }

    @Override
    protected String a(List<FriendConstructor> data) throws Exception {
        JsonArray array = new JsonArray();

        for (FriendConstructor constructor : data) {
            JsonObject obj = new JsonObject();
            obj.addProperty("name", constructor.a());
            array.add(obj);
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(array);
    }

    @Override
    protected String b() {
        return "friends.json";
    }

    public List<FriendConstructor> a() {
        return new ArrayList<>(this.d);
    }

    public void b(String name) {
        if (!this.d(name)) {
            this.d.add(new FriendConstructor(name));
        }
    }

    public void c(String name) {
        this.d.removeIf(friend -> friend.a().equalsIgnoreCase(name));
    }

    public boolean d(String name) {
        return this.d.stream().anyMatch(friend -> friend.a().equalsIgnoreCase(name));
    }

    public void f() {
        this.d.clear();
    }
}
