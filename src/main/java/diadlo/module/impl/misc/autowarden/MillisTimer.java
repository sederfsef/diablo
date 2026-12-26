package diadlo.module.impl.misc.autowarden;

public final class MillisTimer {
    private volatile long timestampMillis;

    public MillisTimer() {
        this.timestampMillis = System.currentTimeMillis();
    }

    public void reset() {
        resetBody(this);
    }

    public void setElapsedMillis(long elapsedMillis) {
        setElapsedMillisBody(this, elapsedMillis);
    }

    public void setTimestampMillis(long newTimestampMillis) {
        setTimestampMillisBody(this, newTimestampMillis);
    }

    public long timestampMillis() {
        return timestampMillisBody(this);
    }

    public boolean hasElapsed(long durationMillis) {
        return hasElapsedBody(this, durationMillis);
    }

    public int elapsedMillisCapped() {
        return elapsedMillisCappedBody(this);
    }

    public boolean poll(long durationMillis) {
        return pollBody(this, durationMillis);
    }

    public boolean isDue() {
        return isDueBody(this);
    }

    public static void resetBody(Object instance) {
        long timestampMillis = System.currentTimeMillis();
        ((MillisTimer) instance).timestampMillis = timestampMillis;
    }

    public static boolean pollBody(Object instance, long durationMillis) {
        if (!hasElapsedBody(instance, durationMillis)) {
            return false;
        } else {
            resetBody(instance);
            return true;
        }
    }

    public static boolean hasElapsedBody(Object instance, long durationMillis) {
        int elapsedComparison =
                Long.compare((long) elapsedMillisCappedBody(instance), durationMillis);
        boolean elapsed;
        elapsed = elapsedComparison >= 0;

        return elapsed;
    }

    public static int elapsedMillisCappedBody(Object instance) {
        long nowMillis = System.currentTimeMillis();
        long timestampMillis = ((MillisTimer) instance).timestampMillis;

        return Math.toIntExact(Math.min(nowMillis - timestampMillis, 999999999L));
    }

    public static long timestampMillisBody(Object instance) {
        return ((MillisTimer) instance).timestampMillis;
    }

    public static boolean isDueBody(Object instance) {
        long timestampMillis = ((MillisTimer) instance).timestampMillis;
        long nowMillis = System.currentTimeMillis();
        int timeComparison = Long.compare(timestampMillis, nowMillis);
        boolean due;
        due = timeComparison <= 0;

        return due;
    }

    public static void setElapsedMillisBody(Object instance, long elapsedMillis) {
        long timestampMillis = System.currentTimeMillis() - elapsedMillis;
        ((MillisTimer) instance).timestampMillis = timestampMillis;
    }

    public static void setTimestampMillisBody(Object instance, long newTimestampMillis) {
        ((MillisTimer) instance).timestampMillis = newTimestampMillis;
    }
}
