package diadlo.cosmetic;

public enum CosmeticCategory {
    WINGS("Крылья"),
    BACK("На спину"),
    HEAD("На голову"),
    PETS("Питомцы");

    private final String displayName;

    private CosmeticCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}
