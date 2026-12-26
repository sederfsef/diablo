package diadlo.utils.waypoint;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import diadlo.event.EventInit;
import diadlo.event.render.EventScreenPre;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.text.TextRenderer;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
public final class EventWaypointStorage {
    private static final EventWaypointStorage INSTANCE = new EventWaypointStorage();
    private static final long EVENT_TTL_MS = 300000L;
    private static final Identifier WAYPOINT_ICON =
            Identifier.of("diadlo", "textures/events/waypoint.png");
    private static final Identifier ICON_MAYAK =
            Identifier.of("diadlo", "textures/events/may.png");
    private static final Identifier ICON_VULKAN =
            Identifier.of("diadlo", "textures/events/vul.png");
    private static final Identifier ICON_METEOR =
            Identifier.of("diadlo", "textures/events/met.png");
    private static final Identifier ICON_GEYSER =
            Identifier.of("diadlo", "textures/events/gez.png");
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final Map<String, EventWaypointStorage.Entry> waypoints = new ConcurrentHashMap<>();

    public static EventWaypointStorage getInstance() {
        return INSTANCE;
    }

    private EventWaypointStorage() {}

    public void addEventWaypoint(String name, String rarity, int x, int y, int z) {
        this.addEventWaypointInternal(name, rarity, x, y, z, true);
    }

    public void addEventWaypointSilent(String name, String rarity, int x, int y, int z) {
        this.addEventWaypointInternal(name, rarity, x, y, z, false);
    }

    private void addEventWaypointInternal(
            String name, String rarity, int x, int y, int z, boolean notify) {
        this.clearEventWaypoints();
        this.waypoints.put(
                name,
                new EventWaypointStorage.Entry(
                        x, y, z, rarity == null ? "" : rarity, System.currentTimeMillis()));
        if (notify && this.mc.player != null) {
            this.mc.player.sendMessage(
                    Text.literal(
                            "[EventParser] "
                                    + name
                                    + (rarity != null && !rarity.isEmpty()
                                            ? " [" + rarity + "]"
                                            : "")
                                    + " -> "
                                    + x
                                    + " "
                                    + y
                                    + " "
                                    + z),
                    false);
        }
    }

    public void clearEventWaypoints() {
        this.waypoints.clear();
    }

    public void clearAll() {
        this.waypoints.clear();
    }

    public boolean isEmpty() {
        return this.waypoints.isEmpty();
    }

    public int size() {
        return this.waypoints.size();
    }

    public Map<String, EventWaypointStorage.Entry> getWaypoints() {
        return this.waypoints;
    }

    public void tickEventWaypoints() {
        long now = System.currentTimeMillis();
        boolean changed = false;
        Iterator<Map.Entry<String, EventWaypointStorage.Entry>> iterator =
                this.waypoints.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, EventWaypointStorage.Entry> entry = iterator.next();
            if (now - entry.getValue().createdAt > 300000L) {
                iterator.remove();
                changed = true;
            }
        }
    }

    @EventInit
    public void onRender(EventScreenPre event) {
        if (this.mc.player != null && this.mc.world != null && !this.waypoints.isEmpty()) {
            Renderer2D renderer = event.renderer();
            FontObject titleFont = FontRegistry.SF_MEDIUM;
            FontObject smallFont = FontRegistry.SF_MEDIUM;
            if (titleFont != null && smallFont != null) {
                float scale = (float) Mathf.getScaleFactor();
                Camera camera = this.mc.gameRenderer.getCamera();
                Vec3d camPos = camera.getCameraPos();
                double yawRad = Math.toRadians(camera.getYaw());
                double pitchRad = Math.toRadians(camera.getPitch());
                double cosPitch = Math.cos(pitchRad);
                double fx = -Math.sin(yawRad) * cosPitch;
                double fy = -Math.sin(pitchRad);
                double fz = Math.cos(yawRad) * cosPitch;
                int themeColor = Renderer2D.ColorUtil.getClientColor();

                for (Map.Entry<String, EventWaypointStorage.Entry> mapEntry :
                        this.waypoints.entrySet()) {
                    EventWaypointStorage.Entry waypoint = mapEntry.getValue();
                    Vec3d worldPos =
                            new Vec3d(waypoint.x + 0.5, waypoint.y + 1.5, waypoint.z + 0.5);
                    double dx = worldPos.x - camPos.x;
                    double dy = worldPos.y - camPos.y;
                    double dz = worldPos.z - camPos.z;
                    double dot = dx * fx + dy * fy + dz * fz;
                    if (!(dot <= 0.05)) {
                        Vec3d screen = Mathf.worldSpaceToScreenSpace(worldPos);
                        if (screen != null
                                && Float.isFinite((float) screen.x)
                                && Float.isFinite((float) screen.y)) {
                            int distance =
                                    (int)
                                            camPos.distanceTo(
                                                    new Vec3d(waypoint.x, waypoint.y, waypoint.z));
                            float cx = (float) screen.x * scale;
                            float cy = (float) screen.y * scale;
                            this.renderEventWaypoint(
                                    renderer,
                                    titleFont,
                                    smallFont,
                                    cx,
                                    cy,
                                    mapEntry.getKey(),
                                    waypoint.rarity,
                                    distance + "m",
                                    themeColor);
                        }
                    }
                }
            }
        }
    }

    private void renderEventWaypoint(
            Renderer2D renderer,
            FontObject titleFont,
            FontObject smallFont,
            float cx,
            float cy,
            String name,
            String rarity,
            String distText,
            int themeColor) {
        float titleSize = 22.0F;
        float smallSize = 16.0F;
        float iconSize = 34.0F;
        float bgH = 24.0F;
        float textPad = 6.0F;
        float distPad = 10.0F;
        float rightPad = 10.0F;
        float lineGap = 2.0F;
        boolean hasRarity = rarity != null && !rarity.isEmpty();
        TextRenderer.TextMetrics nameM = renderer.measureText(titleFont, name, titleSize);
        TextRenderer.TextMetrics rarM =
                hasRarity ? renderer.measureText(smallFont, rarity, smallSize) : null;
        TextRenderer.TextMetrics distM = renderer.measureText(smallFont, distText, smallSize);
        float nameW = nameM.width;
        float rarW = hasRarity ? rarM.width : 0.0F;
        float distW = distM.width;
        float textBlockW = Math.max(nameW, rarW);
        float bgW = iconSize + textPad + textBlockW + distPad + distW + rightPad;
        float bgX = cx - bgW / 2.0F;
        float bgY = cy - bgH / 2.0F;
        renderer.rect(bgX, bgY, bgW, bgH, 5.0F, ColorUtil.getColor(12, 12, 12, 190));
        renderer.gradientOutline(
                bgX,
                bgY,
                bgW,
                bgH,
                5.0F,
                ColorUtil.multAlpha(ColorUtil.multDark(themeColor, 1.0F), 0.85F),
                ColorUtil.multAlpha(ColorUtil.multDark(themeColor, 1.0F), 0.85F),
                ColorUtil.multAlpha(ColorUtil.BLACK, 0.0F),
                ColorUtil.multAlpha(ColorUtil.BLACK, 0.0F),
                1.0F,
                true);
        float iconOverhang = (iconSize - bgH) / 2.0F;
        renderer.drawImage(
                this.getEventIcon(name), bgX, bgY - iconOverhang, iconSize, iconSize, themeColor);
        float textX = bgX + iconSize + textPad;
        int white = ColorUtil.getColor(255, 255, 255, 255);
        if (hasRarity) {
            float blockHeight = nameM.height + lineGap + rarM.height;
            float blockTop = bgY + (bgH - blockHeight) / 2.0F;
            renderer.text(titleFont, textX, blockTop + nameM.height, titleSize, name, white);
            renderer.text(
                    smallFont,
                    textX,
                    blockTop + nameM.height + lineGap + rarM.height,
                    smallSize,
                    rarity,
                    this.getRarityColor(rarity, themeColor));
        } else {
            renderer.text(
                    titleFont, textX, bgY + (bgH + nameM.height) / 2.0F, titleSize, name, white);
        }

        renderer.text(
                smallFont,
                bgX + bgW - rightPad - distW,
                bgY + (bgH + distM.height) / 2.0F,
                smallSize,
                distText,
                themeColor);
    }

    private Identifier getEventIcon(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("маяк")) {
            return ICON_MAYAK;
        } else if (lower.contains("вулкан")) {
            return ICON_VULKAN;
        } else if (lower.contains("метеор")) {
            return ICON_METEOR;
        } else {
            return lower.contains("гейзер") ? ICON_GEYSER : WAYPOINT_ICON;
        }
    }

    private int getRarityColor(String rarity, int fallback) {
        String lower = rarity.toLowerCase();
        if (lower.contains("легенд")) {
            return ColorUtil.getColor(255, 165, 0, 255);
        } else if (lower.contains("элит")) {
            return ColorUtil.getColor(255, 100, 0, 255);
        } else if (lower.contains("эпич")) {
            return ColorUtil.getColor(163, 53, 238, 255);
        } else if (lower.contains("редк")) {
            return ColorUtil.getColor(0, 112, 221, 255);
        } else if (!lower.contains("необыч") && !lower.contains("солид")) {
            return lower.contains("обычн") ? ColorUtil.getColor(160, 160, 160, 255) : fallback;
        } else {
            return ColorUtil.getColor(30, 200, 30, 255);
        }
    }

    public static final class Entry {
        private final int x;
        private final int y;
        private final int z;
        private final String rarity;
        private final long createdAt;

        public Entry(int x, int y, int z, String rarity, long createdAt) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.rarity = rarity;
            this.createdAt = createdAt;
        }

        public int getX() {
            return this.x;
        }

        public int getY() {
            return this.y;
        }

        public int getZ() {
            return this.z;
        }

        public String getRarity() {
            return this.rarity;
        }

        public long getCreatedAt() {
            return this.createdAt;
        }
    }
}
