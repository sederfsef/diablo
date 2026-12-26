package diadlo.module.impl.combat.auraComponent.neural;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public final class RLAgent implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int STATE_SIZE = 43;
    public static final float EPSILON_START = 0.3F;
    public static final float EPSILON_MIN = 0.05F;
    public static final float EPSILON_DECAY = 0.9995F;
    public static final float GAMMA = 0.95F;
    public static final float LR = 0.001F;
    public static final int BATCH_SIZE = 32;
    public static final int TRAIN_EVERY_N_STEPS = 4;
    private transient QNetwork qnet;
    private final ReplayBuffer buffer = new ReplayBuffer();
    private float epsilon = 0.3F;
    private int totalSteps = 0;
    private int trainCounter = 0;
    private static final int LOG_EVERY = 100;
    private final String serverId;

    public RLAgent(String serverId) {
        this.serverId = serverId;
        this.qnet = new QNetwork(43);
    }

    public int selectAction(float[] state) {
        return state == null ? 12 : this.qnet.selectActionEpsilonGreedy(state, this.epsilon);
    }

    public int selectGreedy(float[] state) {
        return this.qnet.selectGreedy(state);
    }

    public void observe(float[] s, int a, float r, float[] sNext, boolean done) {
        if (s != null && sNext != null) {
            this.buffer.add(s, a, r, sNext, done);
            this.totalSteps++;
            this.epsilon = Math.max(0.05F, this.epsilon * 0.9995F);
            if (this.buffer.size() >= 32 && this.totalSteps % 4 == 0) {
                this.trainStep();
            }
        }
    }

    public void trainStep() {
        ReplayBuffer.ReplaySample[] batch = this.buffer.sample(32);
        this.qnet.update(batch, 0.95F, 0.001F);
        this.trainCounter++;
        if (this.trainCounter % 100 == 0) {
            double avgReward = 0.0;

            for (ReplayBuffer.ReplaySample s : batch) {
                avgReward += s.reward;
            }

            avgReward /= batch.length;
            System.out.println(
                    "[AI-RL] steps="
                            + this.totalSteps
                            + " epsilon="
                            + String.format("%.4f", this.epsilon)
                            + " buffer="
                            + this.buffer.size()
                            + " avgReward="
                            + String.format("%.4f", avgReward));
        }
    }

    public void warmupFromHistory(HistoryManager history) {
        if (history != null) {
            int n = history.size();
            if (n >= 2) {
                float[] prevState = null;
                int prevAction = 0;
                float prevReward = 0.0F;

                for (int i = 0; i < n; i++) {
                    float[] state = history.getStates(i);
                    int action = history.getAction(i);
                    float reward = history.getReward(i);
                    if (prevState != null && state != null) {
                        this.buffer.add(prevState, prevAction, prevReward, state, false);
                    }

                    prevState = state;
                    prevAction = action;
                    prevReward = reward;
                }

                for (int warm = 0; warm < 50 && this.buffer.size() >= 32; warm++) {
                    this.trainStep();
                }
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

    public static RLAgent load(File file) {
        if (file != null && file.exists()) {
            try {
                RLAgent var7;
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    if (!(ois.readObject() instanceof RLAgent agent)) {
                        return null;
                    }

                    if (agent.qnet == null) {
                        agent.qnet = new QNetwork(43);
                    }

                    var7 = agent;
                }

                return var7;
            } catch (ClassNotFoundException | IOException var6) {
                return null;
            }
        } else {
            return null;
        }
    }

    public float getEpsilon() {
        return this.epsilon;
    }

    public int getBufferSize() {
        return this.buffer.size();
    }

    public int getTotalSteps() {
        return this.totalSteps;
    }

    public String getServerId() {
        return this.serverId;
    }

    public QNetwork getQNetwork() {
        return this.qnet;
    }
}
