package diadlo.engine.render;

public class FontBuilder {
    private String name;

    public FontBuilder a(String name) {
        this.name = name;
        return this;
    }

    public Font a() {
        return new Font(this.name);
    }
}
