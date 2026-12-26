package diadlo.module.impl.combat;
public final class FoodAttackGuardSmoke {
    public static void run() {
        var guard = new FoodAttackGuard();
        if (guard.blocked(true, false, 0)) throw new AssertionError("initial");
        if (!guard.blocked(true, true, 10)) throw new AssertionError("holding food");
        if (!guard.blocked(true, false, 20)) throw new AssertionError("switch starts delay");
        if (!guard.blocked(true, false, 300_000_019L)) throw new AssertionError("delay too short");
        if (guard.blocked(true, false, 300_000_020L)) throw new AssertionError("delay did not expire");
        if (!guard.blocked(true, true, 400_000_000L)) throw new AssertionError("food again");
        if (guard.blocked(false, true, 400_000_001L)) throw new AssertionError("setting disabled");
        if (guard.blocked(true, false, 400_000_002L)) throw new AssertionError("disabled reset");
        System.out.println("PASS: food guard, 300 ms switch delay and setting reset");
    }
}
