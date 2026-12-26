package diadlo.engine.event;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class RatioEvent extends Event implements IEvent {
    private float a;

    public RatioEvent(float ratio) {
        this.a = ratio;
    }

    public void a(float ratio) {
        this.a = ratio;
    }

    public float b() {
        return this.a;
    }
}
