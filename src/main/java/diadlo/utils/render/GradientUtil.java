package diadlo.utils.render;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

public final class GradientUtil {
    public static Text gradient(String text, int startColor, int endColor) {
        if (text != null && !text.isEmpty()) {
            MutableText component = Text.empty();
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
            return Text.literal("");
        }
    }

    public static Text gradient(String text, int startColor, int endColor, int speed) {
        if (text != null && !text.isEmpty()) {
            MutableText component = Text.empty();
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
            return Text.literal("");
        }
    }

    public static Text gradient(String text, int startColor, int endColor, int speed, float ratio) {
        if (text != null && !text.isEmpty()) {
            MutableText component = Text.empty();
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
            return Text.literal("");
        }
    }

    public static Text gradient(String text, int speed, float ratio, int... colors) {
        if (text != null && !text.isEmpty()) {
            MutableText component = Text.empty();
            int length = text.length();

            for (int i = 0; i < length; i++) {
                char c = text.charAt(i);
                int index = (int) (i * ratio);
                int color = ColorUtil.gradient2(speed, index, colors);
                MutableText letter = Text.literal(String.valueOf(c));
                letter.setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color & 16777215)));
                component.append(letter);
            }

            return component;
        } else {
            return Text.literal("");
        }
    }
}
