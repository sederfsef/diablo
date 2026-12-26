package diadlo.engine.macro;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.engine.config.ConfigProcessor;
import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.NativeMethodLookup;
import diadlo.engine.event.KeyEvent;
import diadlo.engine.util.KeyUtil;

import java.util.ArrayList;
import java.util.List;

public class MacrosProcessor extends ConfigProcessor<MacrosConstructor> {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    @Override
    protected List<MacrosConstructor> a(String json) throws Exception {
        ArrayList<MacrosConstructor> list = new ArrayList<>();
        if (json != null && !json.trim().isEmpty()) {
            JsonElement element = JsonParser.parseString(json);
            if (element.isJsonArray()) {
                for (JsonElement item : element.getAsJsonArray()) {
                    if (item.isJsonObject()) {
                        JsonObject obj = item.getAsJsonObject();
                        String key = obj.has("key") ? obj.get("key").getAsString() : "";
                        String command = obj.has("command") ? obj.get("command").getAsString() : "";
                        list.add(new MacrosConstructor(key, command));
                    }
                }
            }

            return list;
        } else {
            return list;
        }
    }

    @Override
    protected String a(List<MacrosConstructor> data) throws Exception {
        JsonArray array = new JsonArray();

        for (MacrosConstructor macro : data) {
            JsonObject obj = new JsonObject();
            obj.addProperty("key", macro.a());
            obj.addProperty("command", macro.b());
            array.add(obj);
        }

        return GSON.toJson(array);
    }

    @Override
    protected String b() {
        return "macros.json";
    }

    @EventTarget
    public void a(KeyEvent event) {
        if (event.d() == 1 && aM_.currentScreen == null && aM_.player != null) {
            for (MacrosConstructor constructor : this.d) {
                if (KeyUtil.a(event.b()) == KeyUtil.a(constructor.a())) {
                    if (constructor.b().startsWith("/")) {
                        aM_.player.networkHandler.sendChatCommand(constructor.b().substring(1));
                    } else if (constructor.b().startsWith(".")) {
                        Delta.h().d().u().a(constructor.b(), new CallbackInfo("macro", true));
                    } else {
                        aM_.player.networkHandler.sendChatMessage(constructor.b());
                    }
                }
            }
        }
    }

    public List<MacrosConstructor> a() {
        return new ArrayList<>(this.d);
    }

    public void a(String str, String str2) {
        this.d.add(new MacrosConstructor(str, str2));
    }

    public void b(String str) {
        this.d.removeIf(macro -> macro.a().equals(str));
    }

    public void f() {
        this.d.clear();
    }

    static {
        NativeMethodLookup.lookup(MacrosProcessor.class, 32);
    }
}
