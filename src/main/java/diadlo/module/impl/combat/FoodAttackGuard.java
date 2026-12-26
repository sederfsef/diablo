package diadlo.module.impl.combat;

/** Blocks attacks while food is held in the main hand and briefly after it leaves that hand. */
final class FoodAttackGuard {
    private static final long DELAY_NANOS = 300_000_000L;
    private boolean wasHoldingFood;
    private long waitStarted;
    private boolean waiting;

    void reset() { wasHoldingFood = false; waiting = false; }
    boolean blocked(boolean enabled, boolean foodHeld, long now) {
        if (!enabled) { reset(); return false; }
        if (foodHeld) { wasHoldingFood = true; waiting = false; return true; }
        if (wasHoldingFood) { wasHoldingFood = false; waiting = true; waitStarted = now; }
        if (waiting && now - waitStarted >= DELAY_NANOS) waiting = false;
        return waiting;
    }
}
