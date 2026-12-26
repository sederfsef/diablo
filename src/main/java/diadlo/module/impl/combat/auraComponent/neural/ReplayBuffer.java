package diadlo.module.impl.combat.auraComponent.neural;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class ReplayBuffer {
    public static final int CAPACITY = 10000;
    private final float[][] states = new float[10000][];
    private final float[][] nextStates = new float[10000][];
    private final int[] actions = new int[10000];
    private final float[] rewards = new float[10000];
    private final boolean[] dones = new boolean[10000];
    private int head = 0;
    private int size = 0;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public void add(float[] s, int a, float r, float[] sNext, boolean done) {
        this.lock.writeLock().lock();

        try {
            if (this.states[this.head] == null || this.states[this.head].length != s.length) {
                this.states[this.head] = new float[s.length];
                this.nextStates[this.head] = new float[sNext.length];
            }

            System.arraycopy(s, 0, this.states[this.head], 0, s.length);
            System.arraycopy(sNext, 0, this.nextStates[this.head], 0, sNext.length);
            this.actions[this.head] = a;
            this.rewards[this.head] = r;
            this.dones[this.head] = done;
            this.head = (this.head + 1) % 10000;
            if (this.size < 10000) {
                this.size++;
            }
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    public int size() {
        this.lock.readLock().lock();

        int var1;
        try {
            var1 = this.size;
        } finally {
            this.lock.readLock().unlock();
        }

        return var1;
    }

    public ReplayBuffer.ReplaySample[] sample(int batchSize) {
        this.lock.readLock().lock();

        ReplayBuffer.ReplaySample[] var10;
        try {
            int n = Math.min(batchSize, this.size);
            ReplayBuffer.ReplaySample[] batch = new ReplayBuffer.ReplaySample[n];
            ThreadLocalRandom rng = ThreadLocalRandom.current();

            for (int i = 0; i < n; i++) {
                int idx = rng.nextInt(this.size);
                batch[i] =
                        new ReplayBuffer.ReplaySample(
                                this.states[idx],
                                this.actions[idx],
                                this.rewards[idx],
                                this.nextStates[idx],
                                this.dones[idx]);
            }

            var10 = batch;
        } finally {
            this.lock.readLock().unlock();
        }

        return var10;
    }

    public void clear() {
        this.lock.writeLock().lock();

        try {
            this.head = 0;
            this.size = 0;
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    public static final class ReplaySample {
        public final float[] state;
        public final int action;
        public final float reward;
        public final float[] nextState;
        public final boolean done;

        public ReplaySample(
                float[] state, int action, float reward, float[] nextState, boolean done) {
            this.state = state;
            this.action = action;
            this.reward = reward;
            this.nextState = nextState;
            this.done = done;
        }
    }
}
