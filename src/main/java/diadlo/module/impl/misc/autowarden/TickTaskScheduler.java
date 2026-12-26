package diadlo.module.impl.misc.autowarden;

import java.util.ArrayList;
import java.util.List;

/** Tick-ordered action queue used by the recovered Warden state machine. */
public final class TickTaskScheduler {
    private record Task(int tick, Runnable action) {}
    public final MillisTimer advanceTimer = new MillisTimer();
    private final List<Task> tasks = new ArrayList<>();
    private int currentTick, tailTick;

    public void enqueue(Runnable action) { enqueueAfter(action, tasks.isEmpty() ? 0 : 1); }
    public void enqueueAfter(Runnable action, int delayTicks) {
        tailTick += delayTicks;
        tasks.add(new Task(tailTick, action));
    }
    public void tick() {
        if (tasks.isEmpty()) return;
        tasks.removeIf(task -> {
            if (task.tick() > currentTick) return false;
            task.action().run();
            return true;
        });
        currentTick++;
        advanceTimer.reset();
    }
    public void reset() { currentTick = tailTick = 0; tasks.clear(); }
    public boolean isEmpty() { return tasks.isEmpty(); }
    public static void enqueueBody(Object queue, Object action) { ((TickTaskScheduler) queue).enqueue((Runnable) action); }
    public static void enqueueAfterBody(Object queue, Object action, int delay) { ((TickTaskScheduler) queue).enqueueAfter((Runnable) action, delay); }
    public static void tickBody(Object queue) { ((TickTaskScheduler) queue).tick(); }
    public static void resetBody(Object queue) { ((TickTaskScheduler) queue).reset(); }
    public static boolean isEmptyBody(Object queue) { return ((TickTaskScheduler) queue).isEmpty(); }
}
