package diadlo.engine.ui.element;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.gui.screen.ChatScreen;

import diadlo.engine.config.ConfigProcessor;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.event.ClickEvent;
import diadlo.engine.event.DrawEvent;

import java.util.ArrayList;
import java.util.List;

public class DragProcessor extends ConfigProcessor<DragInfo> implements Interface {
    private final DragProcessor.b e = new DragProcessor.b();
    private final DragProcessor.b f = new DragProcessor.b();
    private DragInfo g = null;

    public DragInfo g() {
        return this.g;
    }

    @Override
    protected List<DragInfo> a(String json) throws Exception {
        if (json != null && !json.trim().isEmpty() && !"[]".equals(json.trim())) {
            for (JsonElement el : JsonParser.parseString(json).getAsJsonArray()) {
                if (el.isJsonObject()) {
                    JsonObject obj = el.getAsJsonObject();
                    String name = obj.get("name").getAsString();

                    for (DragInfo info : this.e()) {
                        if (info.j().equals(name)) {
                            if (obj.has("x")) {
                                info.a(obj.get("x").getAsFloat());
                            }

                            if (obj.has("y")) {
                                info.b(obj.get("y").getAsFloat());
                            }

                            if (obj.has("width")) {
                                info.c(obj.get("width").getAsFloat());
                            }

                            if (obj.has("height")) {
                                info.d(obj.get("height").getAsFloat());
                            }
                        }
                    }
                }
            }

            return new ArrayList<>(this.e());
        } else {
            return new ArrayList<>(this.e());
        }
    }

    @Override
    protected String a(List<DragInfo> data) throws Exception {
        JsonArray array = new JsonArray();

        for (DragInfo info : data) {
            JsonObject obj = new JsonObject();
            obj.addProperty("name", info.j());
            obj.addProperty("x", info.c());
            obj.addProperty("y", info.d());
            obj.addProperty("width", info.f());
            obj.addProperty("height", info.g());
            array.add(obj);
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(array);
    }

    @Override
    protected String b() {
        return "drag.json";
    }

    @EventTarget
    public void a(ClickEvent event) {
        if (aM_.currentScreen instanceof ChatScreen) {
            if (event.b()) {
                if (event.h() == 0) {
                    for (DragInfo info : this.e()) {
                        if (info.a((float) event.f(), (float) event.g())) {
                            this.g = info;
                            this.e.a((float) (event.f() - info.c()));
                            this.f.a((float) (event.g() - info.d()));
                            event.a(true);
                            break;
                        }
                    }
                }
            } else if (event.c()) {
                boolean wasDragging = this.g != null;
                this.g = null;
                if (wasDragging) {
                    try {
                        this.unSetup();
                    } catch (Throwable var4) {
                    }
                }
            }
        }
    }

    @EventTarget
    public void a(DrawEvent event) {
        if (event.b() && this.g != null && aM_.currentScreen instanceof ChatScreen) {
            double mouseX = aM_.mouse.getX() / aM_.getWindow().getScaleFactor();
            double mouseY = aM_.mouse.getY() / aM_.getWindow().getScaleFactor();
            this.g.a((float) (mouseX - this.e.a()));
            this.g.b((float) (mouseY - this.f.a()));
        }
    }

    public static class b {
        private float a;

        public float a() {
            return this.a;
        }

        public void a(float val) {
            this.a = val;
        }
    }
}
