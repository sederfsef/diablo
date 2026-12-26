package diadlo.engine.event;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class InputEvent extends Event implements IEvent {
    private float a;
    private float b;
    private boolean c;
    private boolean d;

    public void a(float forward) {
        this.a = forward;
    }

    public void b(float strafe) {
        this.b = strafe;
    }

    public void b(boolean jump) {
        this.c = jump;
    }

    public void c(boolean sneak) {
        this.d = sneak;
    }

    public float b() {
        return this.a;
    }

    public float c() {
        return this.b;
    }

    public boolean d() {
        return this.c;
    }

    public boolean e() {
        return this.d;
    }

    public InputEvent(float forward, float strafe, boolean jump, boolean sneak) {
        this.a = forward;
        this.b = strafe;
        this.c = jump;
        this.d = sneak;
    }
}
