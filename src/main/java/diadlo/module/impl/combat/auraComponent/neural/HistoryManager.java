package diadlo.module.impl.combat.auraComponent.neural;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Environment(EnvType.CLIENT)
public final class HistoryManager {
    private static final int MAX_TRANSITIONS = 10000;
    private static final int STATE_SIZE = 33;
    private static final int RECORD_SIZE = 149;
    private static final byte[] MAGIC = new byte[] {78, 66, 82, 83};
    private static final int VERSION = 1;
    private static final int HEADER_SIZE = 24;
    private float[][] states = new float[10000][];
    private int[] actions = new int[10000];
    private float[] rewards = new float[10000];
    private long[] timestamps = new long[10000];
    private boolean[] hits = new boolean[10000];
    private int count = 0;
    private int totalBattles = 0;
    private int totalHits = 0;
    private int intAttacks = 0;
    private int ticksSinceLastSave = 0;
    private static final int SAVE_INTERVAL = 200;
    private int dirtyFrom = 0;
    private long lastLogTime = System.currentTimeMillis();
    private static final long LOG_INTERVAL = 300000L;
    private File historyFile;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public void setFile(File file) {
        this.historyFile = file;
    }

    public void load() {
        if (this.historyFile != null && this.historyFile.exists()) {
            this.lock.writeLock().lock();

            try (FileInputStream fis = new FileInputStream(this.historyFile)) {
                byte[] header = new byte[24];
                if (fis.read(header) < 24) {
                    return;
                }

                ByteBuffer hb = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
                byte[] magic = new byte[4];
                hb.get(magic);
                if (magic[0] != MAGIC[0]
                        || magic[1] != MAGIC[1]
                        || magic[2] != MAGIC[2]
                        || magic[3] != MAGIC[3]) {
                    return;
                }

                int version = hb.getInt();
                if (version != 1) {
                    return;
                }

                this.totalBattles = hb.getInt();
                this.totalHits = hb.getInt();
                this.intAttacks = hb.getInt();
                int fileCount = hb.getInt();
                int toRead = Math.min(fileCount, 10000);
                byte[] recordBuf = new byte[149];
                this.count = 0;

                for (int i = 0; i < toRead && fis.read(recordBuf) >= 149; i++) {
                    ByteBuffer rb = ByteBuffer.wrap(recordBuf).order(ByteOrder.LITTLE_ENDIAN);
                    int action = rb.getInt();
                    byte hitByte = rb.get();
                    float reward = rb.getFloat();
                    long ts = rb.getLong();
                    float[] state = new float[33];

                    for (int s = 0; s < 33; s++) {
                        state[s] = rb.getFloat();
                    }

                    this.actions[this.count] = action;
                    this.hits[this.count] = hitByte != 0;
                    this.rewards[this.count] = reward;
                    this.timestamps[this.count] = ts;
                    this.states[this.count] = state;
                    this.count++;
                }

                this.dirtyFrom = this.count;
            } catch (IOException var251) {
                return;
            } finally {
                this.lock.writeLock().unlock();
            }
        }
    }

    public void save() {
        if (this.historyFile != null) {
            this.lock.readLock().lock();

            try {
                this.historyFile.getParentFile().mkdirs();
                int totalRecords = this.count;
                int headerSize = 24;
                int fileSize = headerSize + totalRecords * 149;
                byte[] data = new byte[fileSize];
                ByteBuffer buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                buf.put(MAGIC);
                buf.putInt(1);
                buf.putInt(this.totalBattles);
                buf.putInt(this.totalHits);
                buf.putInt(this.intAttacks);
                buf.putInt(totalRecords);

                for (int i = 0; i < totalRecords; i++) {
                    buf.putInt(this.actions[i]);
                    buf.put((byte) (this.hits[i] ? 1 : 0));
                    buf.putFloat(this.rewards[i]);
                    buf.putLong(this.timestamps[i]);
                    float[] state = this.states[i];

                    for (int s = 0; s < 33; s++) {
                        buf.putFloat(state[s]);
                    }
                }

                try (FileOutputStream fos = new FileOutputStream(this.historyFile)) {
                    fos.write(data);
                }

                this.dirtyFrom = totalRecords;
            } catch (IOException var16) {
            } finally {
                this.lock.readLock().unlock();
            }
        }
    }

    public void saveIncremental() {
        if (this.historyFile != null && this.dirtyFrom < this.count) {
            this.lock.readLock().lock();

            try {
                if (!this.historyFile.exists() || this.dirtyFrom == 0) {
                    this.save();
                    return;
                }

                int newRecords = this.count - this.dirtyFrom;
                int appendSize = newRecords * 149;
                byte[] data = new byte[appendSize];
                ByteBuffer buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);

                for (int i = this.dirtyFrom; i < this.count; i++) {
                    buf.putInt(this.actions[i]);
                    buf.put((byte) (this.hits[i] ? 1 : 0));
                    buf.putFloat(this.rewards[i]);
                    buf.putLong(this.timestamps[i]);
                    float[] state = this.states[i];

                    for (int s = 0; s < 33; s++) {
                        buf.putFloat(state[s]);
                    }
                }

                try (FileOutputStream fos = new FileOutputStream(this.historyFile, true)) {
                    fos.write(data);
                }

                byte[] countBytes = new byte[4];
                ByteBuffer.wrap(countBytes).order(ByteOrder.LITTLE_ENDIAN).putInt(this.count);

                try (HistoryManager.RandomAccessFileWrapper var241 =
                        new HistoryManager.RandomAccessFileWrapper(this.historyFile, "rw")) {
                    var241.seek(20L);
                    var241.write(countBytes);
                }

                this.dirtyFrom = this.count;
            } catch (IOException var201) {
                return;
            } finally {
                this.lock.readLock().unlock();
            }
        }
    }

    public void addTransition(
            float[] state, int action, float reward, boolean hit, boolean isAttack) {
        this.lock.writeLock().lock();

        try {
            if (this.count < 10000) {
                if (this.states[this.count] == null) {
                    this.states[this.count] = new float[33];
                }

                System.arraycopy(state, 0, this.states[this.count], 0, Math.min(state.length, 33));
                this.actions[this.count] = action;
                this.rewards[this.count] = reward;
                this.timestamps[this.count] = System.currentTimeMillis();
                this.hits[this.count] = hit;
                this.count++;
            } else {
                System.arraycopy(this.states, 1, this.states, 0, 9999);
                System.arraycopy(this.actions, 1, this.actions, 0, 9999);
                System.arraycopy(this.rewards, 1, this.rewards, 0, 9999);
                System.arraycopy(this.timestamps, 1, this.timestamps, 0, 9999);
                System.arraycopy(this.hits, 1, this.hits, 0, 9999);
                this.states[9999] = (float[]) state.clone();
                this.actions[9999] = action;
                this.rewards[9999] = reward;
                this.timestamps[9999] = System.currentTimeMillis();
                this.hits[9999] = hit;
                this.dirtyFrom = 0;
            }

            if (isAttack) {
                this.intAttacks++;
                if (hit) {
                    this.totalHits++;
                }
            }

            this.ticksSinceLastSave++;
            if (this.ticksSinceLastSave >= 200) {
                this.ticksSinceLastSave = 0;
                this.saveIncremental();
            }
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    public void incrementBattles() {
        this.totalBattles++;
    }

    public void incrementBattleNow() {
        this.totalBattles++;
    }

    public void clear() {
        this.lock.writeLock().lock();

        try {
            this.count = 0;
            this.totalBattles = 0;
            this.totalHits = 0;
            this.intAttacks = 0;
            this.dirtyFrom = 0;

            for (int i = 0; i < 10000; i++) {
                this.states[i] = null;
                this.actions[i] = 0;
                this.rewards[i] = 0.0F;
                this.hits[i] = false;
            }
        } finally {
            this.lock.writeLock().unlock();
        }
    }

    public float[] getStates(int index) {
        this.lock.readLock().lock();

        float[] var2;
        try {
            var2 = index < this.count ? this.states[index] : null;
        } finally {
            this.lock.readLock().unlock();
        }

        return var2;
    }

    public int getAction(int index) {
        this.lock.readLock().lock();

        int var2;
        try {
            var2 = index < this.count ? this.actions[index] : 0;
        } finally {
            this.lock.readLock().unlock();
        }

        return var2;
    }

    public float getReward(int index) {
        this.lock.readLock().lock();

        float var2;
        try {
            var2 = index < this.count ? this.rewards[index] : 0.0F;
        } finally {
            this.lock.readLock().unlock();
        }

        return var2;
    }

    public int size() {
        return this.count;
    }

    public int getTotalBattles() {
        return this.totalBattles;
    }

    public int getTotalHits() {
        return this.totalHits;
    }

    public int getTotalAttacks() {
        return this.intAttacks;
    }

    public float getAccuracy() {
        return this.intAttacks > 0 ? (float) this.totalHits / this.intAttacks : 0.0F;
    }

    public boolean shouldLog() {
        long now = System.currentTimeMillis();
        if (now - this.lastLogTime >= 300000L) {
            this.lastLogTime = now;
            return true;
        } else {
            return false;
        }
    }

    public String getLogMessage() {
        float accuracy = this.getAccuracy() * 100.0F;
        float readiness = Math.min(100.0F, this.count / 10000.0F * 100.0F);
        return String.format(
                "§7[§bAI§7] §fБоёв: §a%d§f | Атак: §a%d§f | Попаданий: §a%d§f | Точность:"
                    + " §e%.1f%%§f | Готовность: §e%.0f%%",
                this.totalBattles, this.intAttacks, this.totalHits, accuracy, readiness);
    }

    public String getBestPattern() {
        if (this.count < 100) {
            return null;
        } else {
            int[] actionHits = new int[9];
            int[] actionTotal = new int[9];
            this.lock.readLock().lock();

            try {
                for (int i = 0; i < this.count; i++) {
                    int a = this.actions[i];
                    if (a >= 0 && a < 9) {
                        actionTotal[a]++;
                        if (this.hits[i]) {
                            actionHits[a]++;
                        }
                    }
                }
            } finally {
                this.lock.readLock().unlock();
            }

            String[] var101 =
                    new String[] {
                        "up",
                        "up-right",
                        "right",
                        "down-right",
                        "stay",
                        "down-left",
                        "left",
                        "up-left",
                        "down"
                    };
            int var111 = 0;
            float bestRate = 0.0F;

            for (int a = 0; a < 9; a++) {
                if (actionTotal[a] > 10) {
                    float rate = (float) actionHits[a] / actionTotal[a];
                    if (rate > bestRate) {
                        bestRate = rate;
                        var111 = a;
                    }
                }
            }

            return bestRate > 0.1F
                    ? String.format(
                            "§7[§bAI§7] §fЛучшее действие: §a%s§f (%.0f%% из %d попыток)",
                            var101[var111], bestRate * 100.0F, actionTotal[var111])
                    : null;
        }
    }

    private static class RandomAccessFileWrapper implements AutoCloseable {
        private final RandomAccessFile raf;

        RandomAccessFileWrapper(File file, String mode) throws IOException {
            this.raf = new RandomAccessFile(file, mode);
        }

        void seek(long pos) throws IOException {
            this.raf.seek(pos);
        }

        void write(byte[] data) throws IOException {
            this.raf.write(data);
        }

        @Override
        public void close() throws IOException {
            this.raf.close();
        }
    }
}
