package diadlo.engine.core;

import diadlo.engine.command.CommandProcessor;
import diadlo.engine.config.BaseProcessor;
import diadlo.engine.config.ModuleProcessor;
import diadlo.engine.config.ThemeProcessor;
import diadlo.engine.friend.FriendProcessor;
import diadlo.engine.handler.HandlerProcessor;
import diadlo.engine.handler.RotationProcessor;
import diadlo.engine.macro.MacrosProcessor;
import diadlo.engine.notification.NotificationProcessor;
import diadlo.engine.render.Draw2DProcessor;
import diadlo.engine.render.Draw3DProcessor;
import diadlo.engine.staff.StaffProcessor;
import diadlo.engine.ui.element.DragProcessor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Processor_2 implements Interface {
    private final List<BaseProcessor> c;
    private final MacrosProcessor d;
    private final FriendProcessor e;
    private final StaffProcessor f;
    private final Draw2DProcessor i;
    private final Draw3DProcessor j;
    private final NotificationProcessor m;
    private final ThemeProcessor o;
    private final DragProcessor s;
    private final ModuleProcessor t;
    private final CommandProcessor u;
    private final HandlerProcessor v;
    private final RotationProcessor k;

    public Processor_2() {
        Delta.h().a(this);
        this.c = new ArrayList<>();
        this.d = new MacrosProcessor();
        this.e = new FriendProcessor();
        this.f = new StaffProcessor();
        this.i = new Draw2DProcessor();
        this.j = new Draw3DProcessor();
        this.m = new NotificationProcessor();
        this.o = new ThemeProcessor();
        this.s = new DragProcessor();
        this.t = new ModuleProcessor();
        this.u = new CommandProcessor();
        this.v = new HandlerProcessor();
        this.k = new RotationProcessor();
    }

    public void a() {
        Collections.addAll(
                this.c, this.d, this.e, this.m, this.f, this.o, this.t, this.i, this.s, this.j,
                this.u, this.v, this.k);
        this.c.forEach(BaseProcessor::setup);
        EventManager.a(this.d);
        if (this.u.c() != null) {
            EventManager.a(this.u.c());
        }
    }

    public void b() {
        this.c.forEach(BaseProcessor::unSetup);
    }

    public RotationProcessor k() {
        return this.k;
    }

    public List<BaseProcessor> c() {
        return this.c;
    }

    public MacrosProcessor d() {
        return this.d;
    }

    public FriendProcessor e() {
        return this.e;
    }

    public StaffProcessor f() {
        return this.f;
    }

    public Draw2DProcessor i() {
        return this.i;
    }

    public Draw3DProcessor j() {
        return this.j;
    }

    public NotificationProcessor m() {
        return this.m;
    }

    public ThemeProcessor o() {
        return this.o;
    }

    public DragProcessor s() {
        return this.s;
    }

    public ModuleProcessor t() {
        return this.t;
    }

    public CommandProcessor u() {
        return this.u;
    }

    public HandlerProcessor v() {
        return this.v;
    }
}
