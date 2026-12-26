package recovery;

import diadlo.utils.player.FarmRules;

public final class FarmSmoke {
    public static void run() {
        if (FarmRules.harvest(true, false) || FarmRules.harvest(false, true)
                || FarmRules.harvest(false, false) || !FarmRules.harvest(true, true))
            throw new AssertionError("Only cane above another cane may be cut");
        if (!FarmRules.retreat(3, false, false) || FarmRules.retreat(4, false, false)
                || !FarmRules.retreat(7, true, false) || FarmRules.retreat(9, true, false)
                || !FarmRules.retreat(10, true, true))
            throw new AssertionError("Creeper approach, fuse and charged fuse distances");
        for (int yaw : new int[] {0, 90, 180, 270, -45}) {
            for (double[] direction : new double[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}}) {
                float[] input = FarmRules.movement(direction[0], direction[1], yaw);
                double angle = Math.toRadians(yaw), length = Math.hypot(direction[0], direction[1]);
                double x = -Math.sin(angle) * input[0] + Math.cos(angle) * input[1];
                double z = Math.cos(angle) * input[0] + Math.sin(angle) * input[1];
                if (Math.abs(x - direction[0] / length) > 0.00001 || Math.abs(z - direction[1] / length) > 0.00001)
                    throw new AssertionError("Retreat must move away at every camera yaw");
            }
        }
        for (int yaw : new int[] {0, 23, 90, 177, -45}) {
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(yaw) + i * Math.PI / 4;
                double dx = Math.cos(angle), dz = Math.sin(angle);
                float[] keys = FarmRules.movement(dx, dz, yaw);
                for (int j = 0; j < 2; j++) keys[j] = Math.abs(keys[j]) < 0.25F ? 0 : Math.signum(keys[j]);
                double a = Math.toRadians(yaw);
                double x = -Math.sin(a) * keys[0] + Math.cos(a) * keys[1];
                double z = Math.cos(a) * keys[0] + Math.sin(a) * keys[1];
                double length = Math.hypot(x, z);
                if (Math.abs(x / length - dx) > 0.00001 || Math.abs(z / length - dz) > 0.00001)
                    throw new AssertionError("Checked escape path must match actual keyboard direction");
            }
        }
        float[] stopped = FarmRules.movement(0, 0, 123);
        if (stopped[0] != 0 || stopped[1] != 0) throw new AssertionError("No valid path must stop movement");
        System.out.println("PASS: sugar cane roots, creeper threat distances and world-space retreat directions");
    }
}
