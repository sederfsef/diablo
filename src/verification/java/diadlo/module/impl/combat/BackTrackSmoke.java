package diadlo.module.impl.combat;

import net.minecraft.entity.TrackedPosition;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class BackTrackSmoke {
    public static void run() {
        geometry();
        relativeMovement();
        queueOrderingAndSessions();
        queueLimits();
        System.out.println("PASS: BackTrack geometry, relative packet decoding, ordered delay queue, session isolation and flush limits");
    }

    private static void geometry() {
        Box bounds = new Box(0, 0, 0, 2, 2, 2);
        near(BackTrackGeometry.distance(new Vec3d(1, 1, 1), bounds), 0, "inside box");
        near(BackTrackGeometry.distance(new Vec3d(3, 1, 1), bounds), 1, "face distance");
        near(BackTrackGeometry.distance(new Vec3d(-1, -1, -1), bounds), Math.sqrt(3), "corner distance");
        vector(BackTrackGeometry.aimPoint(new Vec3d(.2, 1.3, 1.8), bounds), new Vec3d(1, 1.3, 1), "aim horizontal center");
        vector(BackTrackGeometry.aimPoint(new Vec3d(0, -20, 0), bounds), new Vec3d(1, .05, 1), "lower margin");
        vector(BackTrackGeometry.aimPoint(new Vec3d(0, 20, 0), bounds), new Vec3d(1, 1.95, 1), "upper margin");
        Box thin = new Box(0, 4, 0, 1, 4.2, 1);
        near(BackTrackGeometry.aimPoint(Vec3d.ZERO, thin).y, 4.02, "thin box proportional margin");
        Box translated = bounds.offset(100, -20, -8);
        near(BackTrackGeometry.distance(new Vec3d(103, -19, -7), translated), 1, "translated face");
    }

    private static void relativeMovement() {
        TrackedPosition codec = new TrackedPosition();
        codec.setPos(new Vec3d(10, 4, -10));
        vector(BackTrackGeometry.applyRelative(codec, (short) 4096, (short) -2048, (short) 1024),
                new Vec3d(11, 3.5, -9.75), "relative fixed point");
        vector(BackTrackGeometry.applyRelative(codec, (short) -4096, (short) 2048, (short) -1024),
                new Vec3d(10, 4, -10), "successive packet accumulation");
        codec.setPos(new Vec3d(.0002, -.0002, 0));
        vector(BackTrackGeometry.applyRelative(codec, (short) 0, (short) 0, (short) 0),
                new Vec3d(.0002, -.0002, 0), "zero delta retains exact base");
        codec.setPos(new Vec3d(-2, 1, 8));
        vector(BackTrackGeometry.applyRelative(codec, (short) 1, (short) -1, (short) 0),
                new Vec3d(-2 + 1.0 / 4096, 1 - 1.0 / 4096, 8), "sub-block signed deltas");
    }

    private static void queueOrderingAndSessions() {
        var queue = new BackTrackQueue<String, Object>();
        Object firstSession = new Object();
        Object secondSession = new Object();
        queue.add("first", firstSession, 100, 220);
        queue.add("second", firstSession, 100, 220);
        queue.add("third", firstSession, 150, 220);
        if (queue.poll(99, firstSession) != null || queue.size() != 3) fail("premature packet replay");
        if (!"first".equals(queue.poll(100, firstSession).packet())) fail("first-in first-out replay");
        if (!"second".equals(queue.poll(100, firstSession).packet())) fail("equal timestamp ordering");
        if (queue.poll(100, firstSession) != null || queue.size() != 1) fail("future packet was replayed");
        queue.add("new session", secondSession, 200, 220);
        if (!"new session".equals(queue.poll(Long.MAX_VALUE, secondSession).packet())) fail("session switch");
        if (!queue.isEmpty()) fail("stale session packet retained");
        queue.add("discard", secondSession, 300, 220);
        queue.clear();
        if (queue.poll(Long.MAX_VALUE, secondSession) != null) fail("world reset did not discard queue");
    }

    private static void queueLimits() {
        for (int limit : new int[] {220, 2048, 4096}) {
            var queue = new BackTrackQueue<Integer, Object>();
            Object session = new Object();
            for (int i = 0; i < limit; i++) {
                boolean flush = queue.add(i, session, i, limit);
                if (flush != (i == limit - 1)) fail("incorrect packet flush threshold: " + limit);
            }
            for (int i = 0; i < limit; i++) {
                var entry = queue.poll(Long.MAX_VALUE, session);
                if (entry == null || entry.packet() != i) fail("packet lost/reordered at flush limit");
            }
            if (!queue.isEmpty()) fail("flush did not empty queue");
        }
    }
    private static void vector(Vec3d actual, Vec3d expected, String message) {
        if (actual.squaredDistanceTo(expected) > 1e-18) fail(message + ": " + actual + " != " + expected);
    }
    private static void near(double actual, double expected, String message) {
        if (Math.abs(actual - expected) > 1e-9) fail(message + ": " + actual + " != " + expected);
    }
    private static void fail(String message) { throw new AssertionError(message); }
}
