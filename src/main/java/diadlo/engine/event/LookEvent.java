package diadlo.engine.event;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class LookEvent extends Event implements IEvent {
    public double a;
    public double b;

    public LookEvent(double yaw, double pitch) {
        this.a = yaw;
        this.b = pitch;
    }

    public double b() {
        return this.a;
    }

    public double c() {
        return this.b;
    }
}
