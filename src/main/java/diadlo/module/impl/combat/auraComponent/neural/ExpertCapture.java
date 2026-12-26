package diadlo.module.impl.combat.auraComponent.neural;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Environment(EnvType.CLIENT)
public final class ExpertCapture {
    public static final int MAGIC = 1162037328;
    public static final int VERSION = 3;
    public static final int STATE_SIZE = 43;
    public static final int SAMPLE_BYTES = 205;
    public static final int HEADER_BYTES = 12;
    public static final int MIN_SAMPLES = 200;
    private static final int CONTEXT_WINDOW = 5;
    private static final float[] rawYawWindow = new float[5];
    private static final float[] rawPitchWindow = new float[5];
    private static int rawWindowIndex = 0;
    private static int rawWindowFilled = 0;
    private static File activeFile;
    private static FileChannel channel;
    private static boolean recording = false;
    private static int recordedCount = 0;
    private static String activeServerId = "default";
    private static final Object LOCK = new Object();
    private static final int RING_SIZE = 8;
    private static final float[] RING_DY = new float[8];
    private static final float[] RING_DP = new float[8];
    private static final float[] RING_RAW_YAW = new float[8];
    private static final float[] RING_RAW_PITCH = new float[8];
    private static int ringIndex = 0;
    private static int ringFilled = 0;
    private static float lastFreeLookCaptured = 0.0F;
    private static volatile boolean debugMode = false;
    private static long lastDebugLogMs = 0L;

    private ExpertCapture() {}

    public static File getBaseDir() {
        String os = System.getProperty("os.name").toLowerCase();
        File dir;
        if (os.contains("win")) {
            dir = new File("C:\\Vesence\\Vesence");
        } else {
            dir = new File(System.getProperty("user.home"), ".vesence");
        }

        dir.mkdirs();
        return dir;
    }

    public static String currentServerId() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null) {
                return "default";
            }

            if (mc.getCurrentServerEntry() != null && mc.getCurrentServerEntry().address != null) {
                return sanitize(mc.getCurrentServerEntry().address);
            }

            if (mc.player != null
                    && mc.player.networkHandler != null
                    && mc.player.networkHandler.getConnection() != null) {
                SocketAddress addr = mc.player.networkHandler.getConnection().getAddress();
                if (addr != null) {
                    return sanitize(addr.toString());
                }
            }
        } catch (Throwable var2) {
        }

        return "singleplayer";
    }

    private static String sanitize(String raw) {
        if (raw != null && !raw.isEmpty()) {
            String s = raw.toLowerCase().replaceAll("[^a-z0-9._-]", "_");
            if (s.length() > 80) {
                s = s.substring(0, 80);
            }

            return s;
        } else {
            return "default";
        }
    }

    public static File captureFile(String serverId) {
        return new File(getBaseDir(), "expert_capture_" + sanitize(serverId) + ".bin");
    }

    public static File brainFile(String serverId) {
        return new File(getBaseDir(), "aim_brain_bc_" + sanitize(serverId) + ".json");
    }

    public static boolean isRecording() {
        synchronized (LOCK) {
            return recording;
        }
    }

    public static void setDebug(boolean on) {
        debugMode = on;
    }

    public static boolean isDebug() {
        return debugMode;
    }

    public static void pushRing(float dy, float dp, float rawYaw, float rawPitch) {
        synchronized (LOCK) {
            RING_DY[ringIndex] = dy;
            RING_DP[ringIndex] = dp;
            RING_RAW_YAW[ringIndex] = rawYaw;
            RING_RAW_PITCH[ringIndex] = rawPitch;
            ringIndex = (ringIndex + 1) % 8;
            if (ringFilled < 8) {
                ringFilled++;
            }
        }
    }

    public static float ringMeanDy() {
        synchronized (LOCK) {
            if (ringFilled == 0) {
                return 0.0F;
            } else {
                float s = 0.0F;

                for (int i = 0; i < ringFilled; i++) {
                    s += RING_DY[i];
                }

                return s / ringFilled;
            }
        }
    }

    public static float ringMeanDp() {
        synchronized (LOCK) {
            if (ringFilled == 0) {
                return 0.0F;
            } else {
                float s = 0.0F;

                for (int i = 0; i < ringFilled; i++) {
                    s += RING_DP[i];
                }

                return s / ringFilled;
            }
        }
    }

    public static float ringMeanRawYaw() {
        synchronized (LOCK) {
            if (ringFilled == 0) {
                return 0.0F;
            } else {
                float s = 0.0F;

                for (int i = 0; i < ringFilled; i++) {
                    s += RING_RAW_YAW[i];
                }

                return s / ringFilled;
            }
        }
    }

    public static float ringMeanRawPitch() {
        synchronized (LOCK) {
            if (ringFilled == 0) {
                return 0.0F;
            } else {
                float s = 0.0F;

                for (int i = 0; i < ringFilled; i++) {
                    s += RING_RAW_PITCH[i];
                }

                return s / ringFilled;
            }
        }
    }

    public static boolean ringHasData() {
        return ringFilled > 0;
    }

    public static void pushRawWindow(float rawYaw, float rawPitch) {
        rawYawWindow[rawWindowIndex] = rawYaw;
        rawPitchWindow[rawWindowIndex] = rawPitch;
        rawWindowIndex = (rawWindowIndex + 1) % 5;
        if (rawWindowFilled < 5) {
            rawWindowFilled++;
        }
    }

    public static float[] getWindowContext() {
        float[] ctx = new float[10];

        for (int i = 0; i < 5; i++) {
            int idx = (rawWindowIndex - 1 - i + 10) % 5;
            ctx[i] = rawWindowFilled > i ? rawYawWindow[idx] : 0.0F;
            ctx[5 + i] = rawWindowFilled > i ? rawPitchWindow[idx] : 0.0F;
        }

        return ctx;
    }

    public static void resetRawWindow() {
        rawWindowIndex = 0;
        rawWindowFilled = 0;
        Arrays.fill(rawYawWindow, 0.0F);
        Arrays.fill(rawPitchWindow, 0.0F);
    }

    public static void markFreeLookHijack() {
        lastFreeLookCaptured = 1.0F;
    }

    public static float consumeFreeLookHijack() {
        float v = lastFreeLookCaptured;
        lastFreeLookCaptured = 0.0F;
        return v;
    }

    public static void maybeLogDebug(String line) {
        if (debugMode) {
            long now = System.currentTimeMillis();
            if (now - lastDebugLogMs >= 1500L) {
                lastDebugLogMs = now;

                try {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc.player != null) {
                        mc.player.sendMessage(Text.of("§7[§bAim§7] §f" + line), false);
                    }
                } catch (Throwable var4) {
                }
            }
        }
    }

    public static int count() {
        synchronized (LOCK) {
            return recording ? recordedCount : countOnDisk(activeFile);
        }
    }

    public static int countForServer(String serverId) {
        return countOnDisk(captureFile(serverId));
    }

    public static String activeServer() {
        synchronized (LOCK) {
            return activeServerId;
        }
    }

    public static boolean start(String serverId) {
        synchronized (LOCK) {
            if (recording) {
                return false;
            } else {
                activeServerId = sanitize(serverId == null ? currentServerId() : serverId);
                activeFile = captureFile(activeServerId);

                boolean var10000;
                try {
                    activeFile.getParentFile().mkdirs();
                    channel = new RandomAccessFile(activeFile, "rw").getChannel();
                    boolean headerOk = false;
                    if (channel.size() >= 12L) {
                        ByteBuffer header = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN);
                        channel.position(0L);
                        if (channel.read(header) == 12) {
                            header.flip();
                            int magic = header.getInt();
                            int version = header.getInt();
                            if (magic == 1162037328 && version == 3) {
                                headerOk = true;
                            }
                        }
                    }

                    if (!headerOk) {
                        channel.position(0L);
                        channel.truncate(0L);
                        ByteBuffer header = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN);
                        header.putInt(1162037328);
                        header.putInt(3);
                        header.putInt(0);
                        header.flip();
                        channel.write(header, 0L);
                    }

                    channel.position(channel.size());
                    recordedCount = countOnDisk(activeFile);
                    recording = true;
                    resetRawWindow();
                    var10000 = true;
                } catch (IOException var8) {
                    tryClose();
                    channel = null;
                    activeFile = null;
                    return false;
                }

                return var10000;
            }
        }
    }

    public static boolean stop() {
        synchronized (LOCK) {
            if (!recording) {
                return false;
            } else {
                int finalCount = recordedCount;
                File fileToUpdate = activeFile;
                tryClose();
                recording = false;
                recordedCount = 0;
                if (fileToUpdate != null) {
                    try (RandomAccessFile raf = new RandomAccessFile(fileToUpdate, "rw")) {
                        ByteBuffer h = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN);
                        h.putInt(1162037328);
                        h.putInt(3);
                        h.putInt(finalCount);
                        h.flip();
                        raf.getChannel().write(h, 0L);
                    } catch (IOException var9) {
                    }
                }

                return finalCount >= 0;
            }
        }
    }

    private static void tryClose() {
        if (channel != null) {
            try {
                channel.force(true);
            } catch (IOException var2) {
            }

            try {
                channel.close();
            } catch (IOException var1) {
            }

            channel = null;
        }
    }

    public static void record(
            float[] state,
            float dy,
            float dp,
            float rawMouseDx,
            float rawMouseDy,
            boolean hit,
            int targetId,
            float aimLocalX,
            float aimLocalY,
            float aimLocalZ) {
        synchronized (LOCK) {
            if (recording
                    && channel != null
                    && state != null
                    && state.length == 43
                    && recordedCount < 200000
                    && !(Math.abs(dy) > 90.0F)
                    && !(Math.abs(dp) > 60.0F)) {
                try {
                    ByteBuffer buf = ByteBuffer.allocate(205).order(ByteOrder.LITTLE_ENDIAN);

                    for (int i = 0; i < 43; i++) {
                        buf.putFloat(state[i]);
                    }

                    buf.putFloat(dy);
                    buf.putFloat(dp);
                    buf.putFloat(rawMouseDx);
                    buf.putFloat(rawMouseDy);
                    buf.put((byte) (hit ? 1 : 0));
                    buf.putInt(targetId);
                    buf.putFloat(aimLocalX);
                    buf.putFloat(aimLocalY);
                    buf.putFloat(aimLocalZ);
                    buf.flip();
                    long pos = channel.position();
                    channel.write(buf, pos);
                    channel.position(pos + 205L);
                    recordedCount++;
                } catch (IOException var15) {
                }
            }
        }
    }

    public static boolean clear(String serverId) {
        synchronized (LOCK) {
            if (recording) {
                return false;
            } else {
                File f = captureFile(serverId);
                return f.exists() ? f.delete() : true;
            }
        }
    }

    public static boolean clearAll() {
        synchronized (LOCK) {
            if (recording) {
                return false;
            } else {
                File dir = getBaseDir();
                File[] files =
                        dir.listFiles(
                                (d, name) ->
                                        name.startsWith("expert_capture_")
                                                && name.endsWith(".bin"));
                if (files == null) {
                    return true;
                } else {
                    boolean ok = true;

                    for (File f : files) {
                        if (!f.delete()) {
                            ok = false;
                        }
                    }

                    return ok;
                }
            }
        }
    }

    public static int countOnDisk(File file) {
        if (file != null && file.exists()) {
            long size = file.length();
            return size < 12L ? 0 : (int) ((size - 12L) / 205L);
        } else {
            return 0;
        }
    }

    public static List<ExpertCapture.Sample> loadAll(File file) {
        List<ExpertCapture.Sample> out = new ArrayList<>();
        if (file != null && file.exists()) {
            try {
                Object var32;
                try (RandomAccessFile raf = new RandomAccessFile(file, "r");
                        FileChannel ch = raf.getChannel(); ) {
                    long size = ch.size();
                    if (size < 12L) {
                        return out;
                    }

                    ByteBuffer header = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN);
                    ch.position(0L);
                    if (ch.read(header) != 12) {
                        return out;
                    }

                    header.flip();
                    int magic = header.getInt();
                    int version = header.getInt();
                    if (magic == 1162037328 && version == 3) {
                        long bodySize = size - 12L;
                        int realCount = (int) (bodySize / 205L);
                        int leftover = (int) (bodySize - realCount * 205L);
                        if (realCount > 0 && leftover == 0) {
                            ByteBuffer body =
                                    ByteBuffer.allocate((int) bodySize)
                                            .order(ByteOrder.LITTLE_ENDIAN);
                            ch.position(12L);
                            ch.read(body);
                            body.flip();

                            for (int i = 0; i < realCount; i++) {
                                float[] state = new float[43];

                                for (int j = 0; j < 43; j++) {
                                    state[j] = body.getFloat();
                                }

                                float dy = body.getFloat();
                                float dp = body.getFloat();
                                float rawMouseDx = body.getFloat();
                                float rawMouseDy = body.getFloat();
                                byte hb = body.get();
                                int tid = body.getInt();
                                float aimX = body.getFloat();
                                float aimY = body.getFloat();
                                float aimZ = body.getFloat();
                                out.add(
                                        new ExpertCapture.Sample(
                                                state,
                                                dy,
                                                dp,
                                                rawMouseDx,
                                                rawMouseDy,
                                                hb != 0,
                                                tid,
                                                aimX,
                                                aimY,
                                                aimZ));
                            }

                            return out;
                        }

                        return out;
                    }

                    var32 = out;
                }

                return (List<ExpertCapture.Sample>) var32;
            } catch (IOException var291) {
                return out;
            }
        } else {
            return out;
        }
    }

    public static float[][] loadStatesForAugmentation(File file, int cap) {
        List<ExpertCapture.Sample> samples = loadAll(file);
        int n = Math.min(samples.size(), cap);
        float[][] arr = new float[n][];

        for (int i = 0; i < n; i++) {
            arr[i] = samples.get(i).state;
        }

        return arr;
    }

    public static String status() {
        synchronized (LOCK) {
            String sid = activeServerId;
            int rec = recordedCount;
            boolean r = recording;
            int disk = countOnDisk(activeFile);
            return "Сервер: "
                    + sid
                    + " | Захват: "
                    + (r ? "АКТИВЕН" : "выключен")
                    + " | Сэмплов на диске: "
                    + disk
                    + (r ? " | В буфере: " + rec : "");
        }
    }

    public static List<ExpertCapture.ServerInfo> listServers() {
        List<ExpertCapture.ServerInfo> out = new ArrayList<>();
        File dir = getBaseDir();
        File[] files =
                dir.listFiles(
                        (d, namex) ->
                                namex.startsWith("expert_capture_") && namex.endsWith(".bin"));
        String currentId = currentServerId();
        String activeId;
        synchronized (LOCK) {
            activeId = activeServerId;
        }

        if (files != null) {
            for (File f : files) {
                String name = f.getName();
                String id =
                        name.substring("expert_capture_".length(), name.length() - ".bin".length());
                int count = countOnDisk(f);
                File bc = brainFile(id);
                boolean hasBc = bc.exists();
                out.add(
                        new ExpertCapture.ServerInfo(
                                id,
                                count,
                                hasBc,
                                f.lastModified(),
                                f.length(),
                                id.equals(currentId),
                                id.equals(activeId)));
            }
        }

        out.sort((a, b) -> Long.compare(b.lastModified, a.lastModified));
        return out;
    }

    public static ExpertCapture.ServerInfo getServerInfo(String serverId) {
        File f = captureFile(serverId);
        if (!f.exists()) {
            return null;
        } else {
            int count = countOnDisk(f);
            File bc = brainFile(serverId);
            String currentId = currentServerId();
            String activeId;
            synchronized (LOCK) {
                activeId = activeServerId;
            }

            return new ExpertCapture.ServerInfo(
                    serverId,
                    count,
                    bc.exists(),
                    f.lastModified(),
                    f.length(),
                    serverId.equals(currentId),
                    serverId.equals(activeId));
        }
    }

    public static String getActiveServerId() {
        synchronized (LOCK) {
            return activeServerId;
        }
    }

    public static void setActiveServerId(String id) {
        synchronized (LOCK) {
            activeServerId = sanitize(id != null && !id.isEmpty() ? id : currentServerId());
        }
    }

    public static String resolveServerId(String arg) {
        return arg != null && !arg.isEmpty() ? sanitize(arg) : getActiveServerId();
    }

    public static final class Sample {
        public final float[] state;
        public final float dy;
        public final float dp;
        public final float rawMouseDx;
        public final float rawMouseDy;
        public final boolean hit;
        public final int targetId;
        public final float aimLocalX;
        public final float aimLocalY;
        public final float aimLocalZ;

        public Sample(
                float[] state,
                float dy,
                float dp,
                float rawMouseDx,
                float rawMouseDy,
                boolean hit,
                int targetId,
                float aimLocalX,
                float aimLocalY,
                float aimLocalZ) {
            this.state = state;
            this.dy = dy;
            this.dp = dp;
            this.rawMouseDx = rawMouseDx;
            this.rawMouseDy = rawMouseDy;
            this.hit = hit;
            this.targetId = targetId;
            this.aimLocalX = aimLocalX;
            this.aimLocalY = aimLocalY;
            this.aimLocalZ = aimLocalZ;
        }
    }

    public static final class ServerInfo {
        public final String id;
        public final int samples;
        public final boolean hasBc;
        public final long lastModified;
        public final long fileSize;
        public final boolean isCurrent;
        public final boolean isActive;

        public ServerInfo(
                String id,
                int samples,
                boolean hasBc,
                long lastModified,
                long fileSize,
                boolean isCurrent,
                boolean isActive) {
            this.id = id;
            this.samples = samples;
            this.hasBc = hasBc;
            this.lastModified = lastModified;
            this.fileSize = fileSize;
            this.isCurrent = isCurrent;
            this.isActive = isActive;
        }
    }
}
