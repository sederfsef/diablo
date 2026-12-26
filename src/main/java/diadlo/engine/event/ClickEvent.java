package diadlo.engine.event;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class ClickEvent extends Event implements IEvent {
    private final ClickEvent.a action;
    private final double b;
    private final double c;
    private final int d;

    public ClickEvent.a e() {
        return this.action;
    }

    public double f() {
        return this.b;
    }

    public double g() {
        return this.c;
    }

    public int h() {
        return this.d;
    }

    public ClickEvent(double mouseX, double mouseY, int button, ClickEvent.a type) {
        this.b = mouseX;
        this.c = mouseY;
        this.d = button;
        this.action = type;
    }

    public boolean b() {
        return this.action == ClickEvent.a.PRESS;
    }

    public boolean c() {
        return this.action == ClickEvent.a.RELEASE;
    }

    public boolean d() {
        return this.action == ClickEvent.a.DRAG;
    }

    public static enum a {
        PRESS,
        RELEASE,
        DRAG;
    }
}
