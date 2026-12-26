package diadlo.engine.util;

import net.minecraft.text.HoverEvent.ShowText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import diadlo.engine.core.Interface;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.ColorUtil;

public class ChatUtil implements Interface {

    private ChatUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public static void a(Object message) {
        a("Diadlo client", message);
    }

    public static void a(String prefix, Object message) {
        if (aM_ != null && aM_.player != null) {
            if (!aM_.isOnThread()) {
                aM_.execute(() -> a(prefix, message));
            } else {
                MutableText class_5250VarB;
                if (prefix != null && !prefix.isEmpty()) {
                    class_5250VarB = a(prefix).copy().append(b(message));
                } else {
                    class_5250VarB = b(message);
                }

                aM_.player.sendMessage(class_5250VarB, false);
            }
        }
    }

    public static MutableText b(Object message) {
        if (message instanceof MutableText mutableText) {
            return mutableText;
        } else {
            return message instanceof Text text
                    ? text.copy()
                    : Text.literal(("&7" + message).replace('&', '§'));
        }
    }

    public static MutableText a(Object message, Text hover) {
        String strValueOf;
        if (message instanceof Text text) {
            strValueOf = text.getString();
        } else {
            strValueOf = String.valueOf(message);
        }

        return Text.literal(strValueOf.replace('&', '§'))
                .setStyle(Style.EMPTY.withHoverEvent(new ShowText(hover.copy())));
    }

    private static MutableText a(String prefix) {
        String fullPrefix = prefix + " ⇨";
        int startColor = Renderer2D.ColorUtil.getClientColor1();
        int endColor = ColorUtil.darker(startColor, 2);
        MutableText finalText = Text.empty();

        for (int i = 0; i < fullPrefix.length(); i++) {
            char c = fullPrefix.charAt(i);
            MutableText letter = Text.literal(String.valueOf(c));
            Style style;
            if (c == 8680) {
                style = Style.EMPTY.withColor(TextColor.fromRgb(8947848));
            } else {
                float progress = (float) i / Math.max(1, fullPrefix.length() - 1);
                int gradientColor = ColorUtil.getOverallColorFrom(startColor, endColor, progress);
                style =
                        Style.EMPTY
                                .withColor(TextColor.fromRgb(gradientColor & 16777215))
                                .withFormatting(Formatting.BOLD);
            }

            letter.setStyle(style);
            finalText.append(letter);
        }

        finalText.append(Text.literal(" "));
        return finalText;
    }
}
