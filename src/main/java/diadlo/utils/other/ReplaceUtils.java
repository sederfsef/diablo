package diadlo.utils.other;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent.Literal;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Environment(EnvType.CLIENT)
public class ReplaceUtils {
    public static Text replace(Text input, String target, String replacement) {
        return replace(input, target, replacement, null);
    }

    public static Text replace(
            Text input, String target, String replacement, Style replacementStyle) {
        if (input != null && target != null && !target.isEmpty() && replacement != null) {
            String raw = input.getString();
            return raw != null && !raw.isEmpty() && containsIgnoreCase(raw, target)
                    ? replaceNode(input, target, replacement, replacementStyle)
                    : input;
        } else {
            return input;
        }
    }

    private static Text replaceNode(
            Text current, String target, String replacement, Style replacementStyle) {
        if (current == null) {
            return null;
        } else {
            TextContent content = current.getContent();
            Style style = current.getStyle();
            MutableText rebuilt;
            if (content instanceof Literal literal) {
                String str = literal.string();
                if (str != null && containsIgnoreCase(str, target)) {
                    Pattern pattern = Pattern.compile(Pattern.quote(target), 2);
                    Matcher matcher = pattern.matcher(str);
                    int lastIndex = 0;

                    for (rebuilt = Text.empty().setStyle(style);
                            matcher.find();
                            lastIndex = matcher.end()) {
                        if (matcher.start() > lastIndex) {
                            rebuilt.append(
                                    Text.literal(str.substring(lastIndex, matcher.start()))
                                            .setStyle(style));
                        }

                        Style effectiveStyle =
                                replacementStyle != null
                                        ? (style.getFont() != null
                                                ? replacementStyle.withFont(style.getFont())
                                                : replacementStyle)
                                        : style;
                        rebuilt.append(Text.literal(replacement).setStyle(effectiveStyle));
                    }

                    if (lastIndex < str.length()) {
                        rebuilt.append(Text.literal(str.substring(lastIndex)).setStyle(style));
                    }
                } else {
                    rebuilt = MutableText.of(content).setStyle(style);
                }
            } else {
                rebuilt = MutableText.of(content).setStyle(style);
            }

            for (Text sibling : current.getSiblings()) {
                rebuilt.append(replaceNode(sibling, target, replacement, replacementStyle));
            }

            return rebuilt;
        }
    }

    public static boolean containsIgnoreCase(String src, String what) {
        if (src != null && what != null) {
            int length = what.length();
            if (length == 0) {
                return true;
            } else {
                char firstLo = Character.toLowerCase(what.charAt(0));
                char firstUp = Character.toUpperCase(what.charAt(0));

                for (int i = src.length() - length; i >= 0; i--) {
                    char ch = src.charAt(i);
                    if ((ch == firstLo || ch == firstUp)
                            && src.regionMatches(true, i, what, 0, length)) {
                        return true;
                    }
                }

                return false;
            }
        } else {
            return false;
        }
    }
}
