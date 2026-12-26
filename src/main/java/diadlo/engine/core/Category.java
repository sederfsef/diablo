package diadlo.engine.core;

public enum Category {
    Combat("V"),
    Movement("I"),
    Render("t"),
    Player("L"),
    Misc("D");

    private final String f;

    public String a() {
        return this.f;
    }

    private Category(String icon) {
        this.f = icon;
    }
}
