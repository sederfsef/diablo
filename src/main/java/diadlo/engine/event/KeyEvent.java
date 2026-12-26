package diadlo.engine.event;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class KeyEvent extends Event implements IEvent {
    private final int a;
    private final int b;
    private final int c;
    private final int d;

    public int b() {
        return this.a;
    }

    public int c() {
        return this.b;
    }

    public int d() {
        return this.c;
    }

    public int e() {
        return this.d;
    }

    public KeyEvent(int key, int scanCode, int action, int modifiers) {
        this.a = key;
        this.b = scanCode;
        this.c = action;
        this.d = modifiers;
    }
}
