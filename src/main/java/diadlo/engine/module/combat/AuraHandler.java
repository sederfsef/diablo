package diadlo.engine.module.combat;

import net.minecraft.entity.LivingEntity;

import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.GlobalEvent;
import diadlo.engine.core.Interface;
import diadlo.engine.event.DrawEvent;
import diadlo.engine.event.TickEvent;
import diadlo.engine.handler.BaseHandler;
import diadlo.engine.render.AnimationUtil;

public class AuraHandler extends BaseHandler implements Interface {
    private final AnimationUtil e = new AnimationUtil();
    private LivingEntity f;

    public AnimationUtil a() {
        return this.e;
    }

    @EventTarget
    public void a(DrawEvent event) {}

    @EventTarget
    public void a(GlobalEvent event) {
        if (aM_.player != null
                && Delta.h() != null
                && Delta.h().d() != null
                && Delta.h().d().t() != null
                && Delta.h().d().t().B() != null) {
            Delta.h().d().t().B().b++;
        }
    }

    @EventTarget
    public void a(TickEvent event) {
        if (Delta.h() != null && Delta.h().d() != null && Delta.h().d().t() != null) {
            Aura aura = Delta.h().d().t().B();
            if (aura != null) {
                LivingEntity current = aura.s();
                boolean changed = current != null && this.f != null && current != this.f;
                boolean visible = current != null && !changed;
                if (visible) {
                    this.f = current;
                }

                this.e.a(visible);
                if (!visible && this.e.a() <= 0.0F) {
                    this.f = changed ? current : null;
                }
            }
        }
    }
}
