package diadlo.module.impl.combat.strax;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public final class StraxGeometrySmoke {
    public static void run() {
        long halfSecond = java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(500);
        if (StraxAttackTiming.isReady(.95F, false, halfSecond - 1)) throw new AssertionError("attack delay");
        if (!StraxAttackTiming.isReady(.95F, false, halfSecond)) throw new AssertionError("attack ready");
        if (StraxAttackTiming.allowsHit(true, 0, true) || !StraxAttackTiming.allowsHit(false, .1, true)) throw new AssertionError("critical timing");
        var eye = Vec3d.ZERO;
        var box = new Box(-.3, -.3, 2, .3, .3, 3);
        if (Math.abs(StraxCombatGeometry.distanceSquared(eye, box) - 4.0) > 1e-9) throw new AssertionError("distance to nearest box surface");
        if (StraxCombatGeometry.distanceSquared(box.getCenter(), box) != 0.0) throw new AssertionError("distance inside box");
        if (StraxCombatGeometry.centerDistanceSquared(eye, box) != 6.25) throw new AssertionError("target sorting by center distance");
        if (StraxCombatGeometry.angularDistance(eye, box, 0, 0) > .001) throw new AssertionError("target sorting by angle");
        if (StraxCombatGeometry.hit(box, eye, 0, 0, 3).isEmpty()) throw new AssertionError("ray must hit target");
        if (StraxCombatGeometry.hit(box, eye, 90, 0, 3).isPresent()) throw new AssertionError("ray must miss target");
        if (StraxCombatGeometry.hit(box, eye, 0, 0, 1).isPresent()) throw new AssertionError("ray must respect range");
        var aim = StraxAuraAim.sampleAim(eye, box, box.getCenter(), new StraxRotation(0, 0), false, angle -> true);
        if (aim == null || !Float.isFinite(aim.yaw()) || !Float.isFinite(aim.pitch())) throw new AssertionError("Strax aim output");
        if (StraxCombatGeometry.hit(box, eye, aim.yaw(), aim.pitch(), 4).isEmpty()) throw new AssertionError("Strax aim must intersect target");
        var spooky = new StraxSpookyAim();
        var start = new StraxRotation(45, 0);
        java.util.function.Predicate<StraxRotation> hit = angle -> StraxCombatGeometry.hit(box, eye, angle.yaw(), angle.pitch(), 4).isPresent();
        var aligned = spooky.align(eye, box, box.getCenter(), start, hit);
        if (aligned == null || !hit.test(aligned)) throw new AssertionError("SpookyTime alignment");
        var unchanged = spooky.update(box, eye, box, box.getCenter(), aligned, 1, 4, false, hit);
        if (!unchanged.equals(aligned)) throw new AssertionError("SpookyTime keeps an existing hit");
        var quantizer = new RaveNewAcQuantizer();
        float accumulated = 0;
        for (int i = 0; i < 10; i++) accumulated += quantizer.a(.02F);
        if (accumulated <= 0 || Math.abs(accumulated - .2F) > .16F) throw new AssertionError("NewAC rotation retains fractional steps");
        quantizer.a();
        var spaceTarget = new km.c(7, 0, 1, 3, .3, .9, .3, false);
        var space = new km(42).a(7, spaceTarget, 0, 1.6, 0, 0, 0, .15F, false, .7F);
        if (!Float.isFinite(space.yaw()) || !Float.isFinite(space.pitch())) throw new AssertionError("SpaceTimes finite angles");
    }
}
