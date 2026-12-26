package diadlo.module.impl.combat.auraComponent.neural;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

public final class QNetwork implements Serializable {
    private static final long serialVersionUID = 2L;
    public static final int NUM_ACTIONS = 25;
    private transient SmileMLP qnet;
    private transient SmileMLP targetQnet;
    private int updateCounter = 0;
    private static final int TARGET_UPDATE_FREQ = 100;
    private final int stateSize;

    public QNetwork(int stateSize) {
        this.stateSize = stateSize;
        this.qnet = new SmileMLP(stateSize, 25);
        this.targetQnet = this.qnet.deepCopy();
    }

    public int selectActionEpsilonGreedy(float[] state, float epsilon) {
        if (ThreadLocalRandom.current().nextFloat() < epsilon) {
            return ThreadLocalRandom.current().nextInt(25);
        } else {
            float[] qvalues = this.qnet.forward(state);
            int best = 0;
            float bestVal = qvalues[0];

            for (int a = 1; a < 25; a++) {
                if (qvalues[a] > bestVal) {
                    bestVal = qvalues[a];
                    best = a;
                }
            }

            return best;
        }
    }

    public int selectGreedy(float[] state) {
        return this.selectActionEpsilonGreedy(state, 0.0F);
    }

    public float[] getQValues(float[] state) {
        return this.qnet.forward(state);
    }

    public void update(ReplayBuffer.ReplaySample[] batch, float gamma, float lr) {
        if (batch != null && batch.length != 0) {
            float[][] states = new float[batch.length][this.stateSize];
            float[][] targets = new float[batch.length][25];
            double totalReward = 0.0;
            double totalMaxQ = 0.0;

            for (int i = 0; i < batch.length; i++) {
                states[i] = batch[i].state;
                float[] qCurrent = this.qnet.forward(batch[i].state);
                System.arraycopy(qCurrent, 0, targets[i], 0, 25);
                float[] qNext = this.targetQnet.forward(batch[i].nextState);
                float maxQNext = Float.NEGATIVE_INFINITY;

                for (float v : qNext) {
                    if (v > maxQNext) {
                        maxQNext = v;
                    }
                }

                float target = batch[i].reward + (batch[i].done ? 0.0F : gamma * maxQNext);
                targets[i][batch[i].action] = target;
                totalReward += batch[i].reward;
                totalMaxQ += maxQNext;
            }

            this.qnet.trainOnBatch(states, targets, 1, lr);
            this.updateCounter++;
            if (this.updateCounter >= 100) {
                this.targetQnet = this.qnet.deepCopy();
                this.updateCounter = 0;
            }
        }
    }

    public void save(File file) {
        if (file != null) {
            file.getParentFile().mkdirs();

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(this);
            } catch (IOException var7) {
            }
        }
    }

    public static QNetwork load(File file) {
        if (file != null && file.exists()) {
            try {
                QNetwork var7;
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    if (!(ois.readObject() instanceof QNetwork q)) {
                        return null;
                    }

                    if (q.qnet == null) {
                        q.qnet = new SmileMLP(q.stateSize, 25);
                    }

                    if (q.targetQnet == null) {
                        q.targetQnet = q.qnet.deepCopy();
                    }

                    var7 = q;
                }

                return var7;
            } catch (ClassNotFoundException | IOException var6) {
                return null;
            }
        } else {
            return null;
        }
    }

    public int getStateSize() {
        return this.stateSize;
    }
}
