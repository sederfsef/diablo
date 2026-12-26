package diadlo.module.impl.combat;

import net.minecraft.entity.TrackedPosition;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Geometry and fixed-point movement decoding used by Nightix BackTrack. */
final class BackTrackGeometry {
    private BackTrackGeometry() {}

    static Vec3d aimPoint(Vec3d observer, Box bounds) {
        double margin = Math.min(.05, (bounds.maxY - bounds.minY) * .1);
        return new Vec3d((bounds.minX + bounds.maxX) / 2,
                MathHelper.clamp(observer.y, bounds.minY + margin, bounds.maxY - margin),
                (bounds.minZ + bounds.maxZ) / 2);
    }

    static double distance(Vec3d observer, Box bounds) {
        return Math.sqrt(bounds.squaredMagnitude(observer));
    }

    static Vec3d applyRelative(TrackedPosition codec, short x, short y, short z) {
        Vec3d next = codec.withDelta(x, y, z);
        codec.setPos(next);
        return next;
    }
}
