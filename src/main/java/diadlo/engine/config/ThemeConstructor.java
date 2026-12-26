package diadlo.engine.config;

import diadlo.engine.render.ColorUtil;

public class ThemeConstructor {
    private String a;
    private int b;
    private int c;
    private int d;
    private int e;

    public void a(String name) {
        this.a = name;
    }

    public void b(int r) {
        this.b = r;
    }

    public void c(int g) {
        this.c = g;
    }

    public void d(int b) {
        this.d = b;
    }

    public void e(int a) {
        this.e = a;
    }

    public ThemeConstructor() {}

    public ThemeConstructor(String name, int r, int g, int b, int a) {
        this.a = name;
        this.b = r;
        this.c = g;
        this.d = b;
        this.e = a;
    }

    public String c() {
        return this.a;
    }

    public int d() {
        return this.b;
    }

    public int e() {
        return this.c;
    }

    public int f() {
        return this.d;
    }

    public int g() {
        return this.e;
    }

    public int a() {
        return ColorUtil.a(this.b, this.c, this.d, this.e);
    }

    public void a(int color) {
        int[] components = ColorUtil.b(color);
        this.b = components[0];
        this.c = components[1];
        this.d = components[2];
        this.e = components[3];
    }

    public float b() {
        return this.e / 255.0F;
    }
}
