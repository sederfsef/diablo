package diadlo.engine.staff;

import diadlo.engine.render.AnimationUtil;

public class StaffConstructor {
    private String a;
    private final AnimationUtil b = new AnimationUtil();

    public void a(String name) {
        this.a = name;
    }

    public StaffConstructor() {}

    public String a() {
        return this.a;
    }

    public AnimationUtil b() {
        return this.b;
    }

    public StaffConstructor(String name) {
        this.a = name;
    }
}
