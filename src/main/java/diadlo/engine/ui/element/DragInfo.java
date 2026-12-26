package diadlo.engine.ui.element;

import diadlo.engine.core.Delta;
import diadlo.engine.core.Interface;
import diadlo.engine.util.MathUtil;

public class DragInfo implements Interface {
    private float c;
    private float d;
    private float e;
    private float f;
    private final String i;
    private double g = 0.0;
    private double h = 0.0;
    private int j = 0;

    public void a(float x) {
        this.c = x;
    }

    public void b(float y) {
        this.d = y;
    }

    public void c(float width) {
        this.e = width;
    }

    public void d(float height) {
        this.f = height;
    }

    public void a(double offsetX) {
        this.g = offsetX;
    }

    public void b(double offsetY) {
        this.h = offsetY;
    }

    public void a(int status) {
        this.j = status;
    }

    public float f() {
        return this.e;
    }

    public float g() {
        return this.f;
    }

    public double h() {
        return this.g;
    }

    public double i() {
        return this.h;
    }

    public String j() {
        return this.i;
    }

    public int k() {
        return this.j;
    }

    public DragInfo(String name, float x, float y, float width, float height) {
        this.i = name;
        this.c = x;
        this.d = y;
        this.e = width;
        this.f = height;
        Delta.h().d().s().e().add(this);
    }

    public float a() {
        return MathUtil.b(
                this.c,
                0.0F,
                aM_.getWindow().getFramebufferWidth()
                                / aM_.getWindow().calculateScaleFactor(2, aM_.forcesUnicodeFont())
                        - this.e);
    }

    public float b() {
        return MathUtil.b(
                this.d,
                0.0F,
                aM_.getWindow().getFramebufferHeight()
                                / aM_.getWindow().calculateScaleFactor(2, aM_.forcesUnicodeFont())
                        - this.f);
    }

    public float c() {
        return this.c;
    }

    public float d() {
        return this.d;
    }

    public boolean a(float mouseX, float mouseY) {
        return MathUtil.a(mouseX, mouseY, this.a(), this.b(), this.f(), this.g());
    }
}
