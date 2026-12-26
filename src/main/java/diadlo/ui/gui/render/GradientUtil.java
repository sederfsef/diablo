package diadlo.ui.gui.render;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

public final class GradientUtil {
    public static MutableText gradient(String text, int startColor, int endColor) {
        MutableText component = Text.empty();
        if (text != null && !text.isEmpty()) {
            int length = text.length();

            for (int i = 0; i < length; i++) {
                char c = text.charAt(i);
                float ratio = length == 1 ? 0.0F : (float) i / (length - 1);
                int color = ColorUtil.interpolate(startColor, endColor, ratio);
                MutableText letter = Text.literal(String.valueOf(c));
                letter.setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color & 16777215)));
                component.append(letter);
            }

            return component;
        } else {
            return component;
        }
    }

    public static MutableText gradient(String text, int startColor, int endColor, int speed) {
        MutableText component = Text.empty();
        if (text != null && !text.isEmpty()) {
            int length = text.length();

            for (int i = 0; i < length; i++) {
                char c = text.charAt(i);
                int color = ColorUtil.gradient2(speed, i, startColor, endColor);
                MutableText letter = Text.literal(String.valueOf(c));
                letter.setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color & 16777215)));
                component.append(letter);
            }

            return component;
        } else {
            return component;
        }
    }

    public static MutableText gradient(
            String text, int startColor, int endColor, int speed, float ratio) {
        MutableText component = Text.empty();
        if (text != null && !text.isEmpty()) {
            int length = text.length();

            for (int i = 0; i < length; i++) {
                char c = text.charAt(i);
                int index = (int) (i * ratio);
                int color = ColorUtil.gradient2(speed, index, startColor, endColor);
                MutableText letter = Text.literal(String.valueOf(c));
                letter.setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color & 16777215)));
                component.append(letter);
            }

            return component;
        } else {
            return component;
        }
    }
}
