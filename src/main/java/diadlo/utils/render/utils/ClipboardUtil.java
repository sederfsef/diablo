package diadlo.utils.render.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public final class ClipboardUtil {
    public static final int MODE_PRINTABLE = 0;
    public static final int MODE_ALNUM_SPACE = 1;
    public static final int MODE_NUMERIC = 2;
    public static final int MODE_ASCII = 3;

    private ClipboardUtil() {}

    public static boolean isCtrl(int modifiers) {
        return (modifiers & 2) != 0 || (modifiers & 8) != 0;
    }

    public static String get() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.keyboard != null) {
                String s = mc.keyboard.getClipboard();
                return s == null ? "" : s;
            }
        } catch (Throwable var2) {
        }

        return "";
    }

    public static void set(String text) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && mc.keyboard != null) {
                mc.keyboard.setClipboard(text == null ? "" : text);
            }
        } catch (Throwable var2) {
        }
    }

    public static String appendFiltered(String base, String add, int maxLen, int mode) {
        StringBuilder sb = new StringBuilder(base == null ? "" : base);
        if (add != null && !add.isEmpty()) {
            for (int i = 0; i < add.length() && sb.length() < maxLen; i++) {
                char c = add.charAt(i);
                if (isAllowed(c, mode)) {
                    sb.append(c);
                }
            }

            return sb.toString();
        } else {
            return sb.toString();
        }
    }

    private static boolean isAllowed(char c, int mode) {
        if (c >= ' ' && c != 127) {
            switch (mode) {
                case 0:
                default:
                    return true;
                case 1:
                    return c >= 'a' && c <= 'z'
                            || c >= 'A' && c <= 'Z'
                            || c >= '0' && c <= '9'
                            || c == ' ';
                case 2:
                    return c >= '0' && c <= '9' || c == '.' || c == ',' || c == '-';
                case 3:
                    return c < 127;
            }
        } else {
            return false;
        }
    }
}
