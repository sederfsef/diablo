package diadlo.module.impl.combat;

import java.util.ArrayDeque;
import net.minecraft.util.math.Vec3d;

final class BackTrackHistory {
    private final ArrayDeque<Vec3d> positions = new ArrayDeque<>();

    static int capacity(int latencyMs, int offsetMs) {
        return Math.max(1, (latencyMs - offsetMs) / 50);
    }

    void record(Vec3d position, int capacity) {
        if (positions.isEmpty() || positions.getLast().distanceTo(position) > 0.05) {
            positions.addLast(position);
        }
        while (positions.size() > capacity) positions.removeFirst();
    }

    Vec3d nearest(Vec3d origin) {
        Vec3d best = null;
        double distance = Double.POSITIVE_INFINITY;
        for (Vec3d position : positions) {
            double candidate = position.squaredDistanceTo(origin);
            if (candidate < distance) {
                best = position;
                distance = candidate;
            }
        }
        return best;
    }
}
