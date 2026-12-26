package diadlo.engine.event;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class MotionEvent extends Event implements IEvent {
    private double a;
    private double b;
    private double c;
    private float d;
    private float e;
    private boolean f;
    private boolean g;
    private boolean h;

    public void a(double x) {
        this.a = x;
    }

    public void b(double y) {
        this.b = y;
    }

    public void c(double z) {
        this.c = z;
    }

    public void a(float yaw) {
        this.d = yaw;
    }

    public void b(float pitch) {
        this.e = pitch;
    }

    public void b(boolean onGround) {
        this.f = onGround;
    }

    public void c(boolean isCrouching) {
        this.g = isCrouching;
    }

    public void d(boolean isSprinting) {
        this.h = isSprinting;
    }

    public double b() {
        return this.a;
    }

    public double c() {
        return this.b;
    }

    public double d() {
        return this.c;
    }

    public float e() {
        return this.d;
    }

    public float f() {
        return this.e;
    }

    public boolean g() {
        return this.f;
    }

    public boolean h() {
        return this.g;
    }

    public boolean i() {
        return this.h;
    }

    public MotionEvent(
            double x,
            double y,
            double z,
            float yaw,
            float pitch,
            boolean onGround,
            boolean isCrouching,
            boolean isSprinting) {
        this.a = x;
        this.b = y;
        this.c = z;
        this.d = yaw;
        this.e = pitch;
        this.f = onGround;
        this.g = isCrouching;
        this.h = isSprinting;
    }
}
