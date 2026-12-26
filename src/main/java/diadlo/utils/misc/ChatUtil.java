package diadlo.utils.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.other.IMinecraft;
import diadlo.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public class ChatUtil implements IMinecraft {
    public static final char COLOR_CODE = '§';

    public static void addText(Object message, Object... objects) {
        if (mc != null) {
            if (!mc.isOnThread()) {
                mc.execute(() -> addText(message, objects));
            } else if (mc.player != null) {
                if (message == null) {
                    addText("Object is null");
                } else {
                    String prefix = "Diadlo client ⇨";
                    int startColor = Renderer2D.ColorUtil.getClientColor1();
                    int endColor = ColorUtil.darker(startColor, 2);
                    MutableText finalText = Text.empty();

                    for (int i = 0; i < prefix.length(); i++) {
                        char c = prefix.charAt(i);
                        MutableText letter = Text.literal(String.valueOf(c));
                        Style style;
                        if (c == 8680) {
                            style = Style.EMPTY.withColor(TextColor.fromRgb(8947848));
                        } else {
                            float progress = (float) i / Math.max(1, prefix.length() - 1);
                            int gradientColor =
                                    ColorUtil.getOverallColorFrom(startColor, endColor, progress);
                            style =
                                    Style.EMPTY
                                            .withColor(TextColor.fromRgb(gradientColor & 16777215))
                                            .withFormatting(Formatting.BOLD);
                        }

                        letter.setStyle(style);
                        finalText.append(letter);
                    }

                    finalText.append(Text.literal(" "));
                    if (message instanceof Text text) {
                        finalText.append(text);
                    } else {
                        String msg = String.format(message.toString(), objects).replace('&', '§');
                        finalText.append(Text.literal(msg));
                    }

                    if (mc.inGameHud != null && mc.inGameHud.getChatHud() != null) {
                        if (mc.isOnThread()) {
                            mc.inGameHud.getChatHud().addMessage(finalText);
                        } else {
                            mc.execute(
                                    () -> {
                                        if (mc.inGameHud != null
                                                && mc.inGameHud.getChatHud() != null) {
                                            mc.inGameHud.getChatHud().addMessage(finalText);
                                        }
                                    });
                        }
                    }
                }
            }
        }
    }
}
