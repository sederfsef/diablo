package recovery;

import diadlo.engine.neuro.NeuroNetwork;

import java.util.Arrays;

public final class RecoverySmoke {
    public static void main(String[] args) {
        if (!diadlo.module.impl.movement.AutoSprint.shouldRequestSprint(1F, false, false)
                || diadlo.module.impl.movement.AutoSprint.shouldRequestSprint(0F, false, false)
                || diadlo.module.impl.movement.AutoSprint.shouldRequestSprint(-1F, false, false)
                || diadlo.module.impl.movement.AutoSprint.shouldRequestSprint(1F, true, false)
                || diadlo.module.impl.movement.AutoSprint.shouldRequestSprint(1F, false, true)) {
            throw new AssertionError("AutoSprint movement eligibility");
        }
        diadlo.module.impl.misc.autowarden.WardenTimerSmoke.run();
        diadlo.module.impl.combat.FoodAttackGuardSmoke.run();
        diadlo.module.impl.combat.strax.StraxGeometrySmoke.run();
        FarmSmoke.run();
        HudSmoke.run();
        diadlo.module.impl.combat.BackTrackSmoke.run();
        diadlo.module.impl.combat.nightix.rotation.NightixRotationSmoke.run();
        diadlo.module.impl.movement.MovementSmoke.run();
        Number[] starts = {0, 0.0, 0.0F, 0L, (short) 0, (byte) 0};
        Number[] ends = {10, 10.0, 10.0F, 10L, (short) 10, (byte) 10};
        for (int i = 0; i < starts.length; i++) {
            Number a =
                    diadlo.renderengine.utils.animation.anim2.Interpolator.lerp(
                            starts[i], ends[i], 0.5);
            Number b =
                    diadlo.utils.render.math.animation.anim2.Interpolator.lerp(
                            starts[i], ends[i], 0.5);
            if (a.getClass() != starts[i].getClass()
                    || b.getClass() != starts[i].getClass()
                    || a.doubleValue() != 5
                    || b.doubleValue() != 5)
                throw new AssertionError(
                        "Numeric interpolation type/value: " + starts[i].getClass());
        }
        NeuroNetwork original = new NeuroNetwork("recovery-test");
        float[] input = {0.2F, -0.3F, 0.5F, 1, 0, 0, 0.1F, 0, 0, 0};
        // The original serializer rounds weights to five decimal places.
        var saved = original.toJsonObject();
        if (!original.fromJsonObject(saved)) throw new AssertionError("Saved model rejected");
        float[] expected = original.predict(input);
        NeuroNetwork restored = new NeuroNetwork("restored");
        if (!restored.fromJsonObject(saved))
            throw new AssertionError("Network JSON rejected");
        if (!Arrays.equals(expected, restored.predict(input)))
            throw new AssertionError("Network prediction changed after serialization");
        double loss =
                restored.trainBatch(new float[][] {input}, new float[][] {{1, -1}}, 0.001, 0.85);
        if (!Double.isFinite(loss)) throw new AssertionError("Non-finite training loss");
        System.out.println(
                "PASS: six numeric types, both interpolation utilities, neural JSON round-trip and"
                    + " training");
    }
}
