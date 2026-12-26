package diadlo.engine.event;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class RotationEvent extends Event implements IEvent {
    public float a;
    public float b;

    public RotationEvent(float yaw, float pitch) {
        this.a = yaw;
        this.b = pitch;
    }

    public void a(float yaw) {
        this.a = yaw;
    }

    public void b(float pitch) {
        this.b = pitch;
    }

    public float b() {
        return this.a;
    }

    public float c() {
        return this.b;
    }
}
