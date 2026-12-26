package diadlo.engine.util;

public class TpsTracker {
    private static long lastUpdateNanos;
    private static float tps = 20.0F;
    private static boolean hasSample;

    public static synchronized void onWorldTimeUpdate() {
        long now = System.nanoTime();
        if (lastUpdateNanos != 0L) {
            double elapsedSeconds = (now - lastUpdateNanos) / 1_000_000_000.0;
            if (elapsedSeconds > 0.25 && elapsedSeconds < 5.0) {
                float measured = (float) Math.min(20.0, 20.0 / elapsedSeconds);
                tps = tps * 0.7F + measured * 0.3F;
                hasSample = true;
            } else {
                tps = 20.0F;
                hasSample = false;
            }
        }
        lastUpdateNanos = now;
    }

    public static synchronized float getTps() {
        return !hasSample || System.nanoTime() - lastUpdateNanos > 10_000_000_000L
                ? Float.NaN : tps;
    }
}
