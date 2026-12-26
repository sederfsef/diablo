package diadlo.engine.event;

import net.minecraft.client.gui.DrawContext;

import diadlo.engine.core.Delta;
import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;
import diadlo.engine.core.Interface;
import diadlo.engine.render.Draw2DProcessor;
import diadlo.engine.render.Draw3DProcessor;

public class DrawEvent extends Event implements Interface, IEvent {
    private final Draw2DProcessor b = Delta.h().d().i();
    private final Draw3DProcessor c = Delta.h().d().j();
    private final DrawEvent.a d;
    private final float e;
    private final Object f;
    private DrawContext g;

    public Draw2DProcessor d() {
        return this.b;
    }

    public Draw3DProcessor e() {
        return this.c;
    }

    public DrawEvent.a f() {
        return this.d;
    }

    public float g() {
        return this.e;
    }

    public Object h() {
        if (this.f != null) {
            return this.f;
        } else {
            return this.g != null ? this.g.getMatrices() : null;
        }
    }

    public DrawContext i() {
        return this.g;
    }

    public DrawEvent(Object stack, float tickDelta, DrawEvent.a type) {
        this.f = stack;
        this.e = tickDelta;
        this.d = type;
    }

    public DrawEvent(DrawContext context, float tickDelta, DrawEvent.a type) {
        this.g = context;
        this.f = context != null ? context.getMatrices() : null;
        this.e = tickDelta;
        this.d = type;
        if (this.b != null) {
            this.b.setContext(context);
        }
    }

    public boolean b() {
        return this.d == DrawEvent.a.D2D;
    }

    public boolean c() {
        return this.d == DrawEvent.a.D3D;
    }

    public static enum a {
        D2D,
        D3D;
    }
}
