package diadlo.utils.cfg;

import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.managers.impl.dragmanager.DraggingManager;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;

public final class DraggableManager {
    private static final DraggableManager INSTANCE = new DraggableManager();
    public static DraggableManager getInstance() { return INSTANCE; }
    public Map<String, NormalizedPosition> snapshotNormalizedPositions() {
        var result = new LinkedHashMap<String, NormalizedPosition>();
        var window = net.minecraft.client.MinecraftClient.getInstance().getWindow();
        if (window == null) return result;
        for (Dragging d : DraggingManager.getInstance().getRenderOrder())
            result.put(d.getName(), new NormalizedPosition(d.getX() / Math.max(1, window.getScaledWidth()), d.getY() / Math.max(1, window.getScaledHeight())));
        return result;
    }
    public void loadNormalizedPositions(Map<String, NormalizedPosition> positions) {
        var window = net.minecraft.client.MinecraftClient.getInstance().getWindow();
        if (window == null) return;
        for (Dragging d : DraggingManager.getInstance().getRenderOrder()) {
            var pos = positions.get(d.getName());
            if (pos != null && Float.isFinite(pos.x()) && Float.isFinite(pos.y())) {
                d.setX(pos.x() * window.getScaledWidth()); d.setY(pos.y() * window.getScaledHeight());
            }
        }
    }
    public Map<String, JsonObject> snapshotElementStates() {
        var result = new LinkedHashMap<String, JsonObject>();
        for (Dragging d : DraggingManager.getInstance().getRenderOrder()) {
            var state = new JsonObject(); state.addProperty("x", d.getX()); state.addProperty("y", d.getY());
            var settings = new JsonObject();
            for (var s : d.getSettings()) {
                if (s instanceof BooleanSetting b) settings.addProperty(s.name, b.get());
                else if (s instanceof ModeSetting m) settings.addProperty(s.name, m.get());
            }
            state.add("settings", settings); result.put(d.getName(), state);
        }
        return result;
    }
    public void loadElementStates(Map<String, JsonObject> states) {
        Dragging.stopAllDragging();
        for (Dragging d : DraggingManager.getInstance().getRenderOrder()) {
            var state = states.get(d.getName()); if (state == null) continue;
            if (state.has("x") && state.has("y")) {
                float x = state.get("x").getAsFloat(), y = state.get("y").getAsFloat();
                if (Float.isFinite(x) && Float.isFinite(y)) { d.setX(x); d.setY(y); }
            }
            var settings = state.getAsJsonObject("settings"); if (settings == null) continue;
            for (var s : d.getSettings()) if (settings.has(s.name)) {
                if (s instanceof BooleanSetting b) b.set(settings.get(s.name).getAsBoolean());
                else if (s instanceof ModeSetting m) m.set(settings.get(s.name).getAsString());
            }
        }
        DraggingManager.getInstance().save();
    }
    public void resetHudElements() {
        for (Dragging d : DraggingManager.getInstance().getRenderOrder()) d.resetPosition();
        DraggingManager.getInstance().save();
    }
    public record NormalizedPosition(float x, float y) {}
}
