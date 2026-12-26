package diadlo.engine.event;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class WillLandEvent extends Event implements IEvent {
    private final boolean a;

    public WillLandEvent(boolean willLand) {
        this.a = willLand;
    }

    public boolean b() {
        return this.a;
    }
}
