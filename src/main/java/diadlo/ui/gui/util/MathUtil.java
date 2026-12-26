package diadlo.ui.gui.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MathUtil {
    public static boolean isHovered(
            float mouseX, float mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public static float fast(float current, float target, float speed) {
        float dt = (float) deltaTime();
        float factor = MathHelper.clamp(dt * speed, 0.0F, 1.0F);
        return current + (target - current) * factor;
    }

    public static double interpolate(double start, double end, double factor) {
        return start + (end - start) * factor;
    }

    public static float interpolate(float start, float end, double factor) {
        return (float) (start + (end - start) * factor);
    }

    public static int interpolate(int start, int end, double factor) {
        return (int) (start + (end - start) * factor);
    }

    public static double round(double num, double increment) {
        if (increment <= 0.0) {
            return num;
        } else {
            double v = Math.round(num / increment) * increment;
            BigDecimal bd = BigDecimal.valueOf(v);
            bd = bd.setScale(2, RoundingMode.HALF_UP);
            return bd.doubleValue();
        }
    }

    public static float round(float num, float increment) {
        if (increment <= 0.0F) {
            return num;
        } else {
            float v = Math.round(num / increment) * increment;
            BigDecimal bd = BigDecimal.valueOf((double) v);
            bd = bd.setScale(2, RoundingMode.HALF_UP);
            return bd.floatValue();
        }
    }

    public static double deltaTime() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int fps = mc.getCurrentFps();
        return fps > 5 ? 1.0 / fps : 0.016;
    }
}
