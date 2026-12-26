package diadlo.engine.util;

import net.minecraft.util.math.MathHelper;

import diadlo.engine.core.EventManager;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.event.LookEvent;
import diadlo.engine.event.RotationEvent;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;

public class Look implements Interface {
    private boolean b;
    private static float c;
    private static float d;

    public boolean a() {
        return this.b;
    }

    public static float b() {
        return FreeLookUtil.freeYaw;
    }

    public static float c() {
        return FreeLookUtil.freePitch;
    }

    public static void a(float freeYaw) {
        c = freeYaw;
    }

    public static void b(float freePitch) {
        d = freePitch;
    }

    public Look() {
        EventManager.a(this);
    }

    @EventTarget
    private void a(LookEvent e) {
        if (this.b) {
            this.a(e.a, e.b);
            e.a(true);
        }
    }

    @EventTarget
    private void a(RotationEvent e) {
        if (this.b) {
            e.a(c);
            e.b(d);
        } else {
            c = e.b();
            d = e.c();
        }
    }

    public void a(boolean state) {
        if (this.b != state) {
            this.b = state;
            d();
        }
    }

    private void a(double yaw, double pitch) {
        double d0 = pitch * 0.15000001238751678;
        double d1 = yaw * 0.15000001238751678;
        d = (float) (d + d0);
        c = (float) (c + d1);
        d = MathHelper.clamp(d, -90.0F, 90.0F);
    }

    private static void d() {
        if (aM_.player != null) {
            float py = aM_.player.getYaw();
            float fy = c;
            aM_.player.setYaw(py + MathHelper.wrapDegrees(fy - py));
            aM_.player.setPitch(d);
        }
    }
}
