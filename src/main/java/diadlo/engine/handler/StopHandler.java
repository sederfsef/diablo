package diadlo.engine.handler;

import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.event.InputEvent;
import diadlo.engine.event.TickEvent;

public class StopHandler extends BaseHandler implements Interface {
    private int b = -1;

    public int c() {
        return this.b;
    }

    public void a(int ticks) {
        this.b = ticks;
    }

    public boolean a() {
        return this.b != -1;
    }

    public boolean b() {
        return this.b == 0;
    }

    @EventTarget
    public void a(TickEvent eventTick) {
        if (this.b > 0) {
            this.b--;
        } else if (this.b == 0) {
            this.b = -1;
        }
    }

    @EventTarget(a = 0)
    public void a(InputEvent eventInput) {
        if (this.b >= 0) {
            eventInput.a(0.0F);
            eventInput.b(0.0F);
            eventInput.b(false);
        }
    }
}
