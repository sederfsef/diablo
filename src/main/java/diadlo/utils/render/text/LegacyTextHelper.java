package diadlo.utils.render.text;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class LegacyTextHelper {
    private static final char LEGACY_PREFIX_SECTION = '§';
    private static final char LEGACY_PREFIX_AMP = '&';
    private static final char LEGACY_PREFIX_DOLLAR = '$';

    public static Text resolve(Text text, int defaultColor) {
        if (text == null) {
            return Text.empty();
        } else {
            int baseColor = defaultColor & 16777215;
            String raw = extractRaw(text);
            if (containsLegacyCodes(raw)) {
                return parse(raw, baseColor);
            } else {
                return hasExplicitColor(text) ? text : applyDefaultColor(text, baseColor);
            }
        }
    }

    public static List<LegacyTextHelper.ColoredSegment> parseSegments(
            String input, int defaultColor) {
        List<LegacyTextHelper.ColoredSegment> segments = new ArrayList<>();
        if (input != null && !input.isEmpty()) {
            StringBuilder buffer = new StringBuilder();
            int currentColor = 0xFF000000 | defaultColor & 16777215;
            int baseColor = currentColor;
            int length = input.length();

            for (int i = 0; i < length; i++) {
                char c = input.charAt(i);
                if (c == '<' || c == '{') {
                    char end = (char) (c == '<' ? 62 : 125);
                    if (isWrappedHexSequence(input, i, end)) {
                        flushSegment(buffer, segments, currentColor);
                        int rgb = parseHexColorPlain(input, i + 2);
                        currentColor = 0xFF000000 | rgb;
                        i += 8;
                        continue;
                    }
                }

                if (isLegacyPrefix(c) && i + 1 < length) {
                    char code = Character.toLowerCase(input.charAt(i + 1));
                    if (code == 'x' && isValidHexSequence(input, i)) {
                        flushSegment(buffer, segments, currentColor);
                        int rgb = parseHexColorLegacy(input, i);
                        currentColor = 0xFF000000 | rgb;
                        i += 13;
                        continue;
                    }

                    if (code == '#' && isHexSequence(input, i + 2, 6)) {
                        flushSegment(buffer, segments, currentColor);
                        int rgb = parseHexColorPlain(input, i + 2);
                        currentColor = 0xFF000000 | rgb;
                        i += 7;
                        continue;
                    }

                    Formatting formatting = Formatting.byCode(code);
                    if (formatting != null) {
                        flushSegment(buffer, segments, currentColor);
                        if (formatting == Formatting.RESET) {
                            currentColor = baseColor;
                        } else if (formatting.isColor()) {
                            Integer rgb = formatting.getColorValue();
                            if (rgb != null) {
                                currentColor = 0xFF000000 | rgb;
                            }
                        }

                        i++;
                        continue;
                    }
                }

                buffer.append(c);
            }

            flushSegment(buffer, segments, currentColor);
            return segments;
        } else {
            return segments;
        }
    }

    public static String extractRaw(Text text) {
        if (text == null) {
            return "";
        } else {
            StringBuilder visited = new StringBuilder();
            text.visit(
                    (style, string) -> {
                        if (style != null && style.getColor() != null) {
                            int rgb = style.getColor().getRgb() & 16777215;
                            String hex = Integer.toHexString(rgb);
                            visited.append("&#");

                            for (int i = 0; i < 6 - hex.length(); i++) {
                                visited.append('0');
                            }

                            visited.append(hex);
                        }

                        visited.append(string);
                        return Optional.empty();
                    },
                    Style.EMPTY);
            return visited.toString();
        }
    }

    public static boolean containsLegacyCodes(String input) {
        if (input != null && input.length() >= 2) {
            int length = input.length();

            for (int i = 0; i < length - 1; i++) {
                char c = input.charAt(i);
                if (c != '<' && c != '{') {
                    if (isLegacyPrefix(c)) {
                        char code = Character.toLowerCase(input.charAt(i + 1));
                        if (isLegacyCode(code)) {
                            return true;
                        }

                        if (code == 'x' && isValidHexSequence(input, i)) {
                            return true;
                        }

                        if (code == '#' && isHexSequence(input, i + 2, 6)) {
                            return true;
                        }
                    }
                } else if (isWrappedHexSequence(input, i, (char) (c == '<' ? '>' : '}'))) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public static Text parse(String input, int defaultColor) {
        if (input != null && !input.isEmpty()) {
            MutableText result = Text.empty();
            StringBuilder buffer = new StringBuilder();
            int baseColor = defaultColor & 16777215;
            Style current = Style.EMPTY.withColor(TextColor.fromRgb(baseColor));
            int length = input.length();

            for (int i = 0; i < length; i++) {
                char c = input.charAt(i);
                if (c == '<' || c == '{') {
                    char end = (char) (c == '<' ? 62 : 125);
                    if (isWrappedHexSequence(input, i, end)) {
                        flush(buffer, result, current);
                        int rgb = parseHexColorPlain(input, i + 2);
                        current = current.withColor(TextColor.fromRgb(rgb));
                        i += 8;
                        continue;
                    }
                }

                if (isLegacyPrefix(c) && i + 1 < length) {
                    char code = Character.toLowerCase(input.charAt(i + 1));
                    if (code == 'x' && isValidHexSequence(input, i)) {
                        flush(buffer, result, current);
                        int rgb = parseHexColorLegacy(input, i);
                        current = current.withColor(TextColor.fromRgb(rgb));
                        i += 13;
                        continue;
                    }

                    if (code == '#' && isHexSequence(input, i + 2, 6)) {
                        flush(buffer, result, current);
                        int rgb = parseHexColorPlain(input, i + 2);
                        current = current.withColor(TextColor.fromRgb(rgb));
                        i += 7;
                        continue;
                    }

                    Formatting formatting = Formatting.byCode(code);
                    if (formatting != null) {
                        flush(buffer, result, current);
                        if (formatting == Formatting.RESET) {
                            current = Style.EMPTY.withColor(TextColor.fromRgb(baseColor));
                        } else if (formatting.isColor()) {
                            current = Style.EMPTY.withFormatting(formatting);
                        } else {
                            current = current.withFormatting(formatting);
                        }

                        i++;
                        continue;
                    }
                }

                buffer.append(c);
            }

            flush(buffer, result, current);
            return result;
        } else {
            return Text.empty();
        }
    }

    private static void flush(StringBuilder buffer, MutableText result, Style style) {
        if (buffer.length() != 0) {
            result.append(Text.literal(buffer.toString()).setStyle(style));
            buffer.setLength(0);
        }
    }

    private static void flushSegment(
            StringBuilder buffer, List<LegacyTextHelper.ColoredSegment> segments, int color) {
        if (buffer.length() != 0) {
            segments.add(new LegacyTextHelper.ColoredSegment(buffer.toString(), color));
            buffer.setLength(0);
        }
    }

    private static boolean isLegacyPrefix(char c) {
        return c == 167 || c == '&' || c == '$';
    }

    private static boolean isLegacyCode(char code) {
        return code >= '0' && code <= '9'
                || code >= 'a' && code <= 'f'
                || code == 'k'
                || code == 'l'
                || code == 'm'
                || code == 'n'
                || code == 'o'
                || code == 'r';
    }

    private static boolean isValidHexSequence(String input, int startIndex) {
        int length = input.length();
        if (startIndex + 13 >= length) {
            return false;
        } else {
            for (int i = 0; i < 6; i++) {
                int base = startIndex + 2 + i * 2;
                char prefix = input.charAt(base);
                char hex = input.charAt(base + 1);
                if (!isLegacyPrefix(prefix) || !isHexDigit(hex)) {
                    return false;
                }
            }

            return true;
        }
    }

    private static int parseHexColorLegacy(String input, int startIndex) {
        StringBuilder hex = new StringBuilder(6);

        for (int i = 0; i < 6; i++) {
            int base = startIndex + 2 + i * 2;
            hex.append(input.charAt(base + 1));
        }

        return Integer.parseInt(hex.toString(), 16);
    }

    private static int parseHexColorPlain(String input, int startIndex) {
        return Integer.parseInt(input.substring(startIndex, startIndex + 6), 16);
    }

    private static boolean isHexDigit(char c) {
        return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F';
    }

    private static boolean isHexSequence(String input, int start, int length) {
        if (start >= 0 && start + length <= input.length()) {
            for (int i = 0; i < length; i++) {
                if (!isHexDigit(input.charAt(start + i))) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static boolean isWrappedHexSequence(String input, int startIndex, char endChar) {
        if (startIndex + 8 >= input.length()) {
            return false;
        } else if (input.charAt(startIndex + 1) != '#') {
            return false;
        } else {
            return !isHexSequence(input, startIndex + 2, 6)
                    ? false
                    : input.charAt(startIndex + 8) == endChar;
        }
    }

    private static Text applyDefaultColor(Text text, int defaultColor) {
        if (hasExplicitColor(text)) {
            return text;
        } else {
            Style base = Style.EMPTY.withColor(TextColor.fromRgb(defaultColor));
            return Text.literal("").setStyle(base).append(text);
        }
    }

    private static boolean hasExplicitColor(Text text) {
        boolean[] hasColor = new boolean[] {false};
        text.visit(
                (style, string) -> {
                    if (style.getColor() != null) {
                        hasColor[0] = true;
                        return Optional.of(true);
                    } else {
                        return Optional.empty();
                    }
                },
                Style.EMPTY);
        return hasColor[0];
    }

    private LegacyTextHelper() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public record ColoredSegment(String text, int color) {}
}
