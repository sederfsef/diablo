package diadlo.renderengine;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.lwjgl.opengl.GL11;

import diadlo.Diadlo;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

@Environment(EnvType.CLIENT)
public final class GlContextManager {
    private static int sentinelTexture = -1;
    private static boolean contextLost = false;

    private GlContextManager() {}

    public static void initialize() {
        sentinelTexture = GL11.glGenTextures();
        GL11.glBindTexture(3553, sentinelTexture);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        ByteBuffer pixel = ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder());
        pixel.put(new byte[] {-1, -1, -1, -1});
        pixel.flip();
        GL11.glTexImage2D(3553, 0, 6408, 1, 1, 0, 6408, 5121, pixel);
        GL11.glBindTexture(3553, 0);
        contextLost = false;
    }

    public static boolean isContextValid() {
        if (contextLost) {
            return false;
        } else if (sentinelTexture <= 0) {
            return true;
        } else if (!GL11.glIsTexture(sentinelTexture)) {
            contextLost = true;
            return false;
        } else {
            return true;
        }
    }

    public static void onRenderFrame() {
        if (!isContextValid()) {
            Diadlo.invalidateGlContext();
            contextLost = false;
            sentinelTexture = -1;
        }
    }

    public static boolean needsReinitialize() {
        return sentinelTexture <= 0;
    }
}
