package diadlo.utils.waypoint;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.render.EventScreenPre;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.commands.impl.GpsCommand;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.FontRegistry;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Environment(EnvType.CLIENT)
public final class WaypointManager {
    private static final WaypointManager INSTANCE = new WaypointManager();
    private static final float FONT_SIZE = 26.0F;
    private static final float INFO_FONT_SIZE = 21.0F;
    private static final double BASE_WALK_SPEED_PER_SEC = 4.317;
    private static final double DEFAULT_SPEED_ATTR = 0.1;
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final CopyOnWriteArrayList<Waypoint> waypoints = new CopyOnWriteArrayList<>();
    private boolean loaded = false;

    public static WaypointManager getInstance() {
        return INSTANCE;
    }

    private WaypointManager() {}

    public List<Waypoint> getWaypoints() {
        return this.waypoints;
    }

    public Waypoint find(String name) {
        for (Waypoint w : this.waypoints) {
            if (w.name.equalsIgnoreCase(name)) {
                return w;
            }
        }

        return null;
    }

    public boolean add(String name, double x, double y, double z) {
        Waypoint existing = this.find(name);
        if (existing != null) {
            existing.x = x;
            existing.y = y;
            existing.z = z;
        } else {
            this.waypoints.add(new Waypoint(name, x, y, z));
        }

        this.save();
        return true;
    }

    public boolean remove(String name) {
        Waypoint w = this.find(name);
        if (w == null) {
            return false;
        } else {
            this.waypoints.remove(w);
            this.save();
            return true;
        }
    }

    public int clear() {
        int count = this.waypoints.size();
        this.waypoints.clear();
        this.save();
        return count;
    }

    private File getFile() {
        File root = Diadlo.get != null ? Diadlo.get.root : new File("Diadlo client");
        return new File(root, "waypoints.json");
    }

    public synchronized void load() {
        if (!this.loaded) {
            this.loaded = true;
            this.waypoints.clear();
            File file = this.getFile();
            if (file.exists()) {
                try (FileReader reader = new FileReader(file)) {
                    JsonElement parsed = JsonParser.parseReader(reader);
                    if (parsed.isJsonArray()) {
                        for (JsonElement element : parsed.getAsJsonArray()) {
                            try {
                                JsonObject obj = element.getAsJsonObject();
                                String name = obj.get("name").getAsString();
                                double x = obj.get("x").getAsDouble();
                                double y = obj.get("y").getAsDouble();
                                double z = obj.get("z").getAsDouble();
                                this.waypoints.add(new Waypoint(name, x, y, z));
                            } catch (Exception var15) {
                            }
                        }
                    }
                } catch (Exception var17) {
                }
            }
        }
    }

    public synchronized void save() {
        File file = this.getFile();

        try {
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
        } catch (Exception var9) {
        }

        JsonArray array = new JsonArray();

        for (Waypoint w : this.waypoints) {
            JsonObject obj = new JsonObject();
            obj.addProperty("name", w.name);
            obj.addProperty("x", w.x);
            obj.addProperty("y", w.y);
            obj.addProperty("z", w.z);
            array.add(obj);
        }

        try (FileWriter writer = new FileWriter(file)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(array, writer);
        } catch (Exception var8) {
        }
    }

    private static String pluralRu(long n, String one, String few, String many) {
        long mod100 = Math.abs(n) % 100L;
        long mod10 = Math.abs(n) % 10L;
        if (mod100 >= 11L && mod100 <= 14L) {
            return many;
        } else if (mod10 == 1L) {
            return one;
        } else {
            return mod10 >= 2L && mod10 <= 4L ? few : many;
        }
    }

    private static String formatEta(int totalSeconds) {
        if (totalSeconds < 0) {
            totalSeconds = 0;
        }

        int hours = totalSeconds / 3600;
        int minutes = totalSeconds % 3600 / 60;
        int seconds = totalSeconds % 60;
        StringBuilder sb = new StringBuilder();
        if (hours > 0) {
            sb.append(hours)
                    .append(' ')
                    .append(pluralRu(hours, "час", "часа", "часов"))
                    .append(' ');
        }

        if (minutes > 0) {
            sb.append(minutes)
                    .append(' ')
                    .append(pluralRu(minutes, "минута", "минуты", "минут"))
                    .append(' ');
        }

        sb.append(seconds).append(' ').append(pluralRu(seconds, "секунда", "секунды", "секунд"));
        return sb.toString();
    }

    @EventInit
    private void onRender(EventScreenPre event) {
        if (this.mc.world != null && this.mc.player != null) {
            Renderer2D renderer = event.renderer();
            float scale = (float) Mathf.getScaleFactor();
            if (GpsCommand.gpsEnabled) {
                double gx = GpsCommand.x;
                double gz = GpsCommand.z;
                double px = this.mc.player.getX();
                double pz = this.mc.player.getZ();
                int dst = (int) Math.round(Math.hypot(gx - px, gz - pz));
                float screenWidth = this.mc.getWindow().getScaledWidth() * scale;
                float screenHeight = this.mc.getWindow().getScaledHeight() * scale;
                float drawX = screenWidth / 2.0F;
                float drawY = screenHeight / 2.0F - 180.0F;
                renderer.textCenter(
                        FontRegistry.VESENCE, drawX, drawY, 32.0F, "N", ColorUtil.WHITE);
                renderer.textCenter(
                        FontRegistry.MONTSERRAT,
                        drawX,
                        drawY + 26.0F,
                        18.0F,
                        dst + "m",
                        ColorUtil.WHITE);
            }

            if (!this.waypoints.isEmpty()) {
                Camera camera = this.mc.gameRenderer.getCamera();
                Vec3d camPos = camera.getCameraPos();
                double yawRad = Math.toRadians(camera.getYaw());
                double pitchRad = Math.toRadians(camera.getPitch());
                double cosPitch = Math.cos(pitchRad);
                double fx = -Math.sin(yawRad) * cosPitch;
                double fy = -Math.sin(pitchRad);
                double fz = Math.cos(yawRad) * cosPitch;
                double px = this.mc.player.getX();
                double pz = this.mc.player.getZ();

                for (Waypoint w : this.waypoints) {
                    Vec3d worldPos = new Vec3d(w.x + 0.5, w.y + 0.5, w.z + 0.5);
                    double dx = worldPos.x - camPos.x;
                    double dy = worldPos.y - camPos.y;
                    double dz = worldPos.z - camPos.z;
                    double dot = dx * fx + dy * fy + dz * fz;
                    if (!(dot <= 0.05)) {
                        Vec3d screen = Mathf.worldSpaceToScreenSpace(worldPos);
                        if (Float.isFinite((float) screen.x) && Float.isFinite((float) screen.y)) {
                            float sx = (float) screen.x * scale;
                            float sy = (float) screen.y * scale;
                            int dist = (int) Math.round(Math.hypot(px - w.x, pz - w.z));
                            String label = w.name + ": " + dist + "m";
                            Identifier wpIcon =
                                    Identifier.of("diadlo", "textures/events/waypoint.png");
                            renderer.drawImage(
                                    wpIcon, sx - 20.0F, sy - 40.0F, 40.0F, 40.0F, ColorUtil.WHITE);
                            renderer.textCenter(
                                    FontRegistry.MONTSERRAT,
                                    sx,
                                    sy + 8.0F,
                                    20.0F,
                                    label,
                                    ColorUtil.WHITE);
                        }
                    }
                }
            }
        }
    }
}
