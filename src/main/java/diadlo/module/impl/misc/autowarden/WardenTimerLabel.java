package diadlo.module.impl.misc.autowarden;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.Formatting;

/** Parsing rules transferred from Nightix's WardenTimerLabel. */
public record WardenTimerLabel(int seconds, boolean opened, int closingSeconds) {
    private static final Pattern CLOCK = Pattern.compile("(?<![0-9])([0-9]{1,5})\\s*:\\s*([0-9]{1,2})(?![0-9])");
    private static final Pattern DURATION = Pattern.compile("(?iu)(?<![0-9])(?:([0-9]{1,5})\\s*мин(?:ут[а-я]*)?\\s*)?([0-9]{1,5})\\s*(?:сек(?:унд[а-я]*)?|s)(?![\\p{L}\\p{N}_])");
    public static WardenTimerLabel read(List<String> lines) {
        boolean opened = false;
        int seconds = -1, closing = -1;
        for (String line : lines) {
            String clean = Formatting.strip(line);
            if (clean == null) continue;
            String lower = clean.toLowerCase(Locale.ROOT);
            opened |= lower.contains("сундук открыт") || lower.contains("закроется");
            if (lower.contains("испытани")) continue;
            int parsed = parseTime(clean);
            if (lower.contains("закроется")) closing = parsed;
            else if (seconds < 0) seconds = parsed;
        }
        return seconds < 0 && !opened ? null : new WardenTimerLabel(seconds, opened, closing);
    }
    public static boolean equalsBody(Object a, Object b) { return java.util.Objects.equals(a, b); }
    public static boolean openedBody(Object a) { return ((WardenTimerLabel) a).opened(); }
    public static int secondsBody(Object a) { return ((WardenTimerLabel) a).seconds(); }
    public static int closingSecondsBody(Object a) { return ((WardenTimerLabel) a).closingSeconds(); }
    private static int parseTime(String value) {
        Matcher clock = CLOCK.matcher(value);
        if (clock.find()) {
            int seconds = Integer.parseInt(clock.group(2));
            return seconds < 60 ? total(Integer.parseInt(clock.group(1)), seconds) : -1;
        }
        Matcher duration = DURATION.matcher(value);
        if (!duration.find()) return -1;
        return total(duration.group(1) == null ? 0 : Integer.parseInt(duration.group(1)), Integer.parseInt(duration.group(2)));
    }
    private static int total(int minutes, int seconds) {
        long result = (long) minutes * 60 + seconds;
        return result <= 2_147_483 ? (int) result : -1;
    }
}
