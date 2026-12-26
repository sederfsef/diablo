package diadlo.engine.macro;

public class MacrosConstructor {
    private String a;
    private String b;

    public void a(String key) {
        this.a = key;
    }

    public void b(String command) {
        this.b = command;
    }

    public MacrosConstructor() {}

    public MacrosConstructor(String key, String command) {
        this.a = key;
        this.b = command;
    }

    public String a() {
        return this.a;
    }

    public String b() {
        return this.b;
    }
}
