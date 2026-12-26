package diadlo.module.impl.combat.nightix.rotation;

import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

public final class NightixRotationSmoke {
    public static void run() {
        FunTimeRotationDriver fa = new FunTimeRotationDriver(new Random(947));
        FunTimeRotationDriver fb = new FunTimeRotationDriver(new Random(947));
        SlothRotationDriver sa = new SlothRotationDriver(new Random(531));
        SlothRotationDriver sb = new SlothRotationDriver(new Random(531));
        ShardRotationNetwork network = ShardRotationNetwork.bundled();
        if (network == null) throw new AssertionError("Missing or invalid Shard brain resource");
        ShardRotationSampler ha = new ShardRotationSampler(network, new Random(113));
        ShardRotationSampler hb = new ShardRotationSampler(network, new Random(113));
        for (int pass = 0; pass < 2; pass++) {
            fa.reset(0, 0); fb.reset(0, 0);
            sa.reset(0, 0); sb.reset(0, 0);
            ha.reset(0, 0); hb.reset(0, 0);
            float[] f = {0, 0}, s = {0, 0}, h = {0, 0};
            for (int tick = 0; tick < 160; tick++) {
                double x = Math.sin(tick * 0.06) * 1.5;
                double[] box = {x - 0.3, -1.5, 2.7, x + 0.3, 0.3, 3.3};
                if (tick % 17 == 0) {
                    fa.onAttack(); fb.onAttack(); sa.onAttack(); sb.onAttack();
                    ha.onAttack(); hb.onAttack();
                }
                if (tick == 80) {
                    fa.retarget(); fb.retarget(); sa.retarget(); sb.retarget();
                    ha.retarget(); hb.retarget();
                }
                float[] nextF = fa.step(f[0], f[1], box, 0.15F, tick, 3.0).clone();
                check(nextF, fb.step(f[0], f[1], box, 0.15F, tick, 3.0), "FunTime");
                f = nextF;
                float[] nextS = sa.step(s[0], s[1], box, 0.5, 120, tick, 3.0).clone();
                check(nextS, sb.step(s[0], s[1], box, 0.5, 120, tick, 3.0), "Sloth");
                s = nextS;
                float[] nextH = ha.step(h[0], h[1], box, 0.15F, true, tick, 3.0).clone();
                check(nextH, hb.step(h[0], h[1], box, 0.15F, true, tick, 3.0), "Shard");
                h = nextH;
            }
        }
        modelRoundTrip();
        CustomRotationProfile profile = CustomRotationProfile.builtIns().getFirst().copy("smoke");
        Gson gson = new Gson();
        CustomRotationProfile restored = gson.fromJson(gson.toJson(profile), CustomRotationProfile.class).sanitize();
        for (float time = 0; time <= 12; time += 0.25F) {
            if (Float.compare(profile.value(time), restored.value(time)) != 0)
                throw new AssertionError("Custom curve changed after JSON round-trip");
        }
        System.out.println("PASS: Nightix seeded drivers, resets, retargets, Shard resource, Neuro binary and custom JSON round-trips");
    }

    private static void check(float[] actual, float[] repeated, String name) {
        if (!Arrays.equals(actual, repeated)) throw new AssertionError(name + " seeded output differs");
        if (actual.length != 2 || !Float.isFinite(actual[0]) || !Float.isFinite(actual[1])
                || Math.abs(actual[1]) > 90.001F)
            throw new AssertionError(name + " invalid rotation " + Arrays.toString(actual));
    }

    private static void modelRoundTrip() {
        Path file = null;
        try {
            file = Files.createTempFile("nightix-neuro-smoke-", ".bin");
            NeuroRotationModel model = NeuroRotationModel.create(29, 8, 6, 221L);
            model.motionReplay = NeuroMotionReplay.build(java.util.List.of(), 221L);
            model.save(file);
            NeuroRotationModel loaded = NeuroRotationModel.load(file);
            float[] features = new float[29];
            for (int i = 0; i < features.length; i++) features[i] = (float) Math.sin(i * 0.2);
            var before = model.newWork();
            var after = loaded.newWork();
            model.normalize(features, 0, before.normalizedInput);
            loaded.normalize(features, 0, after.normalizedInput);
            model.forward(before); loaded.forward(after);
            if (!Arrays.equals(before.outputs, after.outputs))
                throw new AssertionError("Neuro predictions changed after binary round-trip");
            for (float value : after.outputs)
                if (!Float.isFinite(value)) throw new AssertionError("Non-finite Neuro prediction");
        } catch (java.io.IOException failure) {
            throw new AssertionError("Neuro binary round-trip failed", failure);
        } finally {
            if (file != null) try { Files.deleteIfExists(file); }
            catch (java.io.IOException failure) { throw new AssertionError(failure); }
        }
    }
}
