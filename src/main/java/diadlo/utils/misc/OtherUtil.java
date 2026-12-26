package diadlo.utils.misc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Locale;

public class OtherUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static int cachedPing = 0;
    private static long lastUpdateTime = 0L;

    public static String getPlayerCoordinates() {
        PlayerEntity player = mc.player;
        if (player != null) {
            int posX = (int) player.getX();
            int posY = (int) player.getY();
            int posZ = (int) player.getZ();
            return String.format("%d %d %d", posX, posY, posZ);
        } else {
            return "";
        }
    }

    public static String calculateBPS() {
        PlayerEntity player = mc.player;
        if (player != null) {
            double deltaX = player.getX() - player.lastRenderX;
            double deltaZ = player.getZ() - player.lastRenderZ;
            double deltaY = player.getY() - player.lastRenderY;
            double distance = Math.hypot(deltaX, deltaZ);
            distance = Math.hypot(distance, deltaY);
            return String.format(Locale.US, "%.1f", distance * 20.0);
        } else {
            return "0.0";
        }
    }

    public static int calculatePing() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdateTime > 100L) {
            if (mc.getNetworkHandler() != null && mc.player != null) {
                PlayerListEntry entry =
                        mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) {
                    cachedPing = entry.getLatency();
                } else {
                    cachedPing = 0;
                }
            } else {
                cachedPing = 0;
            }

            lastUpdateTime = currentTime;
        }

        return cachedPing;
    }
}
