package diadlo.module.impl.visuals.custompet;

import java.util.Locale;

public enum CustomPetVariant {
    DEFAULT("Обычная"),
    NITWIT("Нитвит"),
    GARDENER("Фермер"),
    FISHERMAN("Рыбак"),
    MERCHANT("Путешественник"),
    SORCERER("Ведьма");

    private final String settingValue;

    private CustomPetVariant(String settingValue) {
        this.settingValue = settingValue;
    }

    public String getSettingValue() {
        return this.settingValue;
    }

    public static String[] settingValues() {
        CustomPetVariant[] values = values();
        String[] settingValues = new String[values.length - 1];
        int index = 0;

        for (CustomPetVariant variant : values) {
            if (variant != DEFAULT) {
                settingValues[index++] = variant.settingValue;
            }
        }

        return settingValues;
    }

    public static CustomPetVariant fromSettingValue(String value) {
        if (value != null && !value.isBlank()) {
            for (CustomPetVariant variant : values()) {
                if (variant.settingValue.equalsIgnoreCase(value)) {
                    return variant;
                }
            }

            String var5 = value.trim().toLowerCase(Locale.ROOT);

            return switch (var5) {
                case "default", "обычная" -> NITWIT;
                case "nitwit" -> NITWIT;
                case "gardener", "farmer", "садовник" -> GARDENER;
                case "fisherman" -> FISHERMAN;
                case "merchant", "traveler", "traveller", "торговец" -> MERCHANT;
                case "sorcerer", "witch", "колдун" -> SORCERER;
                default -> NITWIT;
            };
        } else {
            return NITWIT;
        }
    }

    public boolean usesMerchantBody() {
        return this == MERCHANT;
    }

    public boolean usesMerchantLeaf() {
        return this == MERCHANT;
    }

    public boolean usesGardenerGear() {
        return this == GARDENER;
    }

    public boolean usesSorcererHat() {
        return this == SORCERER;
    }

    public boolean usesFishermanGear() {
        return this == FISHERMAN;
    }
}
