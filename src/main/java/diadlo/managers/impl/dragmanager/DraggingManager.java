package diadlo.managers.impl.dragmanager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;

import org.lwjgl.glfw.GLFW;

import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class DraggingManager {
    private static DraggingManager instance;
    private final CopyOnWriteArrayList<Dragging> draggables = new CopyOnWriteArrayList<>();
    private final List<Dragging> renderView = java.util.Collections.unmodifiableList(draggables);
    private final File saveFile =
            new File(MinecraftClient.getInstance().runDirectory, "diadlo_draggables.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static boolean wasLeftMouseDown = false;
    private static boolean wasRightMouseDown = false;
    private static boolean wasMiddleMouseDown = false;
    private static boolean leftJustPressed = false;
    private static boolean rightJustPressed = false;
    private static boolean middleJustPressed = false;

    public static void updateMouseState(MinecraftClient mc) {
        long windowHandle = mc.getWindow() != null ? mc.getWindow().getHandle() : 0L;
        boolean leftDown = mc.isWindowFocused() && windowHandle != 0L && GLFW.glfwGetMouseButton(windowHandle, 0) == 1;
        boolean rightDown = mc.isWindowFocused() && windowHandle != 0L && GLFW.glfwGetMouseButton(windowHandle, 1) == 1;
        boolean middleDown = mc.isWindowFocused() && windowHandle != 0L && GLFW.glfwGetMouseButton(windowHandle, 2) == 1;
        leftJustPressed = leftDown && !wasLeftMouseDown;
        rightJustPressed = rightDown && !wasRightMouseDown;
        middleJustPressed = middleDown && !wasMiddleMouseDown;
        wasLeftMouseDown = leftDown;
        wasRightMouseDown = rightDown;
        wasMiddleMouseDown = middleDown;
    }

    public static boolean isLeftDown() {
        return wasLeftMouseDown;
    }

    public static boolean isLeftJustPressed() {
        return leftJustPressed;
    }

    public static boolean isRightJustPressed() {
        return rightJustPressed;
    }

    public static boolean isMiddleJustPressed() {
        return middleJustPressed;
    }

    public static synchronized DraggingManager getInstance() {
        if (instance == null) {
            instance = new DraggingManager();
        }

        return instance;
    }

    public void addDraggable(Dragging dragging) {
        if (!this.draggables.contains(dragging)) {
            this.draggables.add(dragging);
        }
    }

    public List<Dragging> getRenderOrder() {
        return renderView;
    }

    public void bringToFront(Dragging dragging) {
        if (this.draggables.remove(dragging)) {
            this.draggables.add(dragging);
        }
    }

    public Dragging getTopmostDraggable(float mouseX, float mouseY) {
        List<Dragging> list = this.getRenderOrder();

        for (int i = list.size() - 1; i >= 0; i--) {
            Dragging d = list.get(i);
            if (d != null && d.isVisible() && d.isInside(mouseX, mouseY)) {
                return d;
            }
        }

        return null;
    }

    public boolean handleMouseClicked(float mouseX, float mouseY, int button) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!mc.isWindowFocused() || !(mc.currentScreen instanceof ChatScreen)) {
            return false;
        } else {
            Dragging openSettingsDragging = null;

            for (Dragging d : this.draggables) {
                if (d.isSettingsVisible()) {
                    openSettingsDragging = d;
                    break;
                }
            }

            if (openSettingsDragging != null) {
                if (openSettingsDragging.isMouseOverSettings(mouseX, mouseY)) {
                    return openSettingsDragging.handleSettingsClick(mouseX, mouseY, button);
                } else {
                    openSettingsDragging.setSettingsVisible(false);
                    Dragging clickedDraggable = this.getTopmostDraggable(mouseX, mouseY);
                    if (clickedDraggable != null) {
                        if (button == 1) {
                            clickedDraggable.toggleSettings(mouseX, mouseY);
                            this.bringToFront(clickedDraggable);
                            return true;
                        }

                        if (button == 2) {
                            if (clickedDraggable.isDraggable()) {
                                clickedDraggable.resetPosition();
                                this.save();
                            }

                            return true;
                        }

                        if (button == 0 && clickedDraggable.isDraggable()) {
                            clickedDraggable.startDragging(mouseX, mouseY);
                            this.bringToFront(clickedDraggable);
                            return true;
                        }
                    }

                    return true;
                }
            } else {
                Dragging target = this.getTopmostDraggable(mouseX, mouseY);
                if (target != null) {
                    if (button == 1) {
                        target.toggleSettings(mouseX, mouseY);
                        this.bringToFront(target);
                        return true;
                    }

                    if (button == 2) {
                        if (target.isDraggable()) {
                            target.resetPosition();
                            this.save();
                        }

                        return true;
                    }

                    if (button == 0 && target.isDraggable()) {
                        target.startDragging(mouseX, mouseY);
                        this.bringToFront(target);
                        return true;
                    }
                }

                return false;
            }
        }
    }

    public boolean handleMouseReleased(float mouseX, float mouseY, int button) {
        if (button == 0) {
            Dragging dragging = Dragging.getCurrentlyDragging();
            if (dragging != null) {
                dragging.stopDragging();
                this.save();
                return true;
            }
        }

        return false;
    }

    public synchronized void save() {
        try {
            JsonObject config = new JsonObject();
            JsonObject positions = new JsonObject();
            JsonObject settings = new JsonObject();

            for (Dragging d : this.draggables) {
                JsonObject pos = new JsonObject();
                pos.addProperty("x", d.getX());
                pos.addProperty("y", d.getY());
                positions.add(d.getName(), pos);
                JsonObject dragSettings = new JsonObject();

                for (Setting<?> s : d.getSettings()) {
                    if (s instanceof BooleanSetting bs) {
                        dragSettings.addProperty(bs.name, bs.get());
                    } else if (s instanceof ModeSetting ms) {
                        dragSettings.addProperty(ms.name, ms.get());
                    }
                }

                if (dragSettings.size() > 0) {
                    settings.add(d.getName(), dragSettings);
                }
            }

            config.add("positions", positions);
            config.add("settings", settings);

            try (FileWriter writer = new FileWriter(this.saveFile)) {
                this.gson.toJson(config, writer);
            }
        } catch (Exception var14) {
        }
    }

    public synchronized void load() {
        if (this.saveFile.exists()) {
            try (FileReader reader = new FileReader(this.saveFile)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (parsed != null && parsed.isJsonObject()) {
                    JsonObject config = parsed.getAsJsonObject();
                    if (config.has("positions")) {
                        JsonObject positions = config.getAsJsonObject("positions");

                        for (Dragging d : this.draggables) {
                            if (positions.has(d.getName())) {
                                JsonObject pos = positions.getAsJsonObject(d.getName());
                                if (pos.has("x") && pos.has("y")) {
                                    float x = pos.get("x").getAsFloat();
                                    float y = pos.get("y").getAsFloat();
                                    if (Float.isFinite(x) && Float.isFinite(y)) { d.setX(x); d.setY(y); }

                                }
                            }
                        }
                    }

                    if (config.has("settings")) {
                        JsonObject settings = config.getAsJsonObject("settings");

                        for (Dragging dx : this.draggables) {
                            if (settings.has(dx.getName())) {
                                JsonObject dragSettings = settings.getAsJsonObject(dx.getName());

                                for (Setting<?> s : dx.getSettings()) {
                                    if (dragSettings.has(s.name)) {
                                        if (s instanceof BooleanSetting bs) {
                                            bs.set(dragSettings.get(s.name).getAsBoolean());
                                        } else if (s instanceof ModeSetting ms) {
                                            ms.set(dragSettings.get(s.name).getAsString());
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception var14) {
            }
        }
    }
}
