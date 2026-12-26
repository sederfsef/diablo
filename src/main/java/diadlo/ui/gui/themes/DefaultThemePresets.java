package diadlo.ui.gui.themes;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DefaultThemePresets {
    private static final LinkedHashMap<String, int[]> PRESETS = new LinkedHashMap<>();

    private static void put(String val, int[] key) {
        PRESETS.put(val, key);
    }

    private DefaultThemePresets() {}

    private static void accentPreset(String name, String baseName, int accent, int background) {
        int[] base = PRESETS.get(baseName);
        if (base == null) return;
        int[] colors = base.clone();
        colors[0] = background;
        for (int index : new int[] {1, 6, 11, 15, 18, 24}) colors[index] = accent;
        PRESETS.put(name, colors);
    }

    public static Map<String, int[]> getDefaultPresets() {
        return Collections.unmodifiableMap(PRESETS);
    }

    static {
        put(
                "Имя: 3132",
                new int[] {
                    2131303686,
                    -5703268,
                    -1392508929,
                    -1392508929,
                    -2894893,
                    -1965562625,
                    -5703268,
                    -1,
                    474235984,
                    -1,
                    -6466990,
                    -5703268,
                    1630086951,
                    698939804,
                    16777215,
                    -5703268,
                    -894895716,
                    223499421,
                    -5703268,
                    -1840657,
                    -1358888174,
                    -2628353,
                    2131303686,
                    -1840657,
                    -5703268
                });
        put(
                "Имя: Персиковая",
                new int[] {
                    -652337634,
                    -488856,
                    -1392508929,
                    -1392508929,
                    -2894893,
                    -1965562625,
                    -488856,
                    -1,
                    474235984,
                    -1,
                    -6466990,
                    -638023064,
                    1630021417,
                    821594728,
                    16777215,
                    -488856,
                    -705131928,
                    223499421,
                    -488856,
                    -1840657,
                    -1358888174,
                    -2628353,
                    -652337634,
                    -1840657,
                    -488856
                });
        put(
                "Имя: Голубая",
                new int[] {
                    -652337634,
                    -9978115,
                    -1392508929,
                    -1465603157,
                    -5514757,
                    -1965562625,
                    -9978115,
                    -1,
                    475157661,
                    -1,
                    -6466990,
                    -9978115,
                    1630021417,
                    627556093,
                    16777215,
                    -9978115,
                    -1519927555,
                    223499421,
                    -9978115,
                    -1840657,
                    -1358888174,
                    -2628353,
                    -652337634,
                    -1840657,
                    -9978115
                });
        put(
                "Имя: Лавандовая",
                new int[] {
                    -652337634,
                    -4544771,
                    -1392508929,
                    -1392508929,
                    -2894893,
                    -1965562625,
                    -4544771,
                    -1,
                    474235984,
                    -1,
                    -6466990,
                    -4544771,
                    1630086951,
                    817538813,
                    16777215,
                    -4544771,
                    -1011177731,
                    223499421,
                    -4544771,
                    -1840657,
                    -1358888174,
                    -2628353,
                    -770173159,
                    -1840657,
                    -4544771
                });
        accentPreset("Имя: Ночь", "Имя: Голубая", 0xFF75A7FF, 0xCC101622);
        accentPreset("Имя: Изумруд", "Имя: Голубая", 0xFF75DDB9, 0xCC101E1B);
        accentPreset("Имя: Закат", "Имя: Персиковая", 0xFFFFA86F, 0xCC241713);
    }
}
