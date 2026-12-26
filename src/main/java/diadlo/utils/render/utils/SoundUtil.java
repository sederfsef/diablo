package diadlo.utils.render.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.libc.LibCStdlib;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent.Type;

@Environment(EnvType.CLIENT)
public class SoundUtil {
    private static final String[] FORMATS = new String[] {".wav", ".ogg"};
    private static final int MAX_CLIPS = 16;
    private static volatile Clip currentClip = null;
    private static final CopyOnWriteArrayList<Clip> CLIPS_LIST = new CopyOnWriteArrayList<>();
    private static final ConcurrentHashMap<String, Long> LAST_PLAY = new ConcurrentHashMap<>();
    private static final ExecutorService AUDIO_EXEC =
            Executors.newSingleThreadExecutor(
                    r -> {
                        Thread t = new Thread(r, "Diadlo-Audio");
                        t.setDaemon(true);
                        return t;
                    });
    private static final long DEFAULT_MIN_INTERVAL_MS = 55L;

    public static void playUi(String location, float volume, long minIntervalMs) {
        long now = System.currentTimeMillis();
        Long last = LAST_PLAY.get(location);
        if (last == null || now - last >= minIntervalMs) {
            LAST_PLAY.put(location, now);

            try {
                AUDIO_EXEC.execute(() -> playSound_wav(location, volume));
            } catch (Exception var8) {
            }
        }
    }

    public static void playUi(String location, float volume) {
        playUi(location, volume, 55L);
    }

    public static void playSound_mp3(String sound, float value, boolean nonstop) {
        stopCurrent();
        float normalized = value > 1.0F ? value / 100.0F : value;
        Clip clip = loadClip(stripExtension(sound));
        if (clip != null) {
            try {
                applyVolume(clip, normalized);
                if (nonstop) {
                    clip.addLineListener(
                            event -> {
                                if (event.getType() == Type.STOP && clip == currentClip) {
                                    clip.setFramePosition(0);
                                    clip.start();
                                }
                            });
                    clip.loop(-1);
                } else {
                    clip.start();
                }

                currentClip = clip;
            } catch (Exception var6) {
                safeClose(clip);
            }
        }
    }

    public static void playSound_wav(String location, float volume) {
        pruneFinishedClips();
        Clip clip = loadClip(location);
        if (clip != null) {
            try {
                applyVolume(clip, volume);
                clip.addLineListener(
                        event -> {
                            if (event.getType() == Type.STOP) {
                                safeClose(clip);
                                CLIPS_LIST.remove(clip);
                            }
                        });
                clip.start();
                CLIPS_LIST.add(clip);
            } catch (Exception var4) {
                safeClose(clip);
            }
        }
    }

    public static void setCurrentVolume(float volume) {
        Clip clip = currentClip;
        if (clip != null) {
            try {
                applyVolume(clip, volume);
            } catch (Exception var3) {
            }
        }
    }

    public static void stopCurrent() {
        Clip clip = currentClip;
        currentClip = null;
        if (clip != null) {
            try {
                clip.stop();
            } catch (Exception var2) {
            }

            safeClose(clip);
        }
    }

    public static void stopAll() {
        stopCurrent();

        for (Clip clip : CLIPS_LIST) {
            try {
                clip.stop();
            } catch (Exception var3) {
            }

            safeClose(clip);
        }

        CLIPS_LIST.clear();
    }

    private static Clip loadClip(String location) {
        for (String format : FORMATS) {
            String loc =
                    location.endsWith(format)
                            ? location.substring(0, location.length() - format.length())
                            : location;
            String path = "/assets/diadlo/sounds/" + loc + format;
            InputStream stream = SoundUtil.class.getResourceAsStream(path);
            if (stream != null) {
                try {
                    InputStream in = stream;

                    Clip var10;
                    label117:
                    {
                        try {
                            Clip clip = ".ogg".equals(format) ? openOggClip(in) : openPcmClip(in);
                            if (clip != null) {
                                var10 = clip;
                                break label117;
                            }
                        } catch (Throwable var15) {
                            if (stream != null) {
                                try {
                                    in.close();
                                } catch (Throwable var12) {
                                    var15.addSuppressed(var12);
                                }
                            }

                            throw var15;
                        }

                        if (stream != null) {
                            stream.close();
                        }
                        continue;
                    }

                    if (stream != null) {
                        stream.close();
                    }

                    return var10;
                } catch (Exception var16) {
                }
            }
        }

        File file = new File(location);
        if (!file.exists()) {
            file = new File("diadlo/mace_sounds", location);
            if (!file.exists()) {
                for (String formatx : FORMATS) {
                    File test = new File("diadlo/mace_sounds", location + formatx);
                    if (test.exists()) {
                        file = test;
                        break;
                    }
                }
            }
        }

        if (file.exists() && file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                String lower = file.getName().toLowerCase(Locale.ROOT);
                Clip clip = lower.endsWith(".ogg") ? openOggClip(in) : openPcmClip(in);
                if (clip != null) {
                    return clip;
                }

                return null;
            } catch (Exception var14) {
            }
        }

        return null;
    }

    private static Clip openPcmClip(InputStream rawStream) throws Exception {
        Clip var4;
        try (BufferedInputStream bis = new BufferedInputStream(rawStream);
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(bis); ) {
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            var4 = clip;
        }

        return var4;
    }

    private static Clip openOggClip(InputStream rawStream) throws Exception {
        byte[] fileBytes = readAll(rawStream);
        ByteBuffer encoded = MemoryUtil.memAlloc(fileBytes.length);
        ShortBuffer pcm = null;

        try {
            encoded.put(fileBytes);
            encoded.flip();
            MemoryStack stack = MemoryStack.stackPush();

            Object var22;
            label192:
            {
                Clip var14;
                label193:
                {
                    Object sampleCount;
                    try {
                        IntBuffer channelsBuf = stack.mallocInt(1);
                        IntBuffer sampleRateBuf = stack.mallocInt(1);
                        pcm =
                                STBVorbis.stb_vorbis_decode_memory(
                                        encoded, channelsBuf, sampleRateBuf);
                        if (pcm == null) {
                            var22 = null;
                            break label192;
                        }

                        int channels = channelsBuf.get(0);
                        int sampleRate = sampleRateBuf.get(0);
                        if (channels > 0 && sampleRate > 0) {
                            int sampleCountx = pcm.remaining();
                            byte[] pcmBytes = new byte[sampleCountx * 2];
                            ByteBuffer wrapper =
                                    ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN);

                            for (int i = 0; i < sampleCountx; i++) {
                                wrapper.putShort(pcm.get(i));
                            }

                            AudioFormat audioFormat =
                                    new AudioFormat(sampleRate, 16, channels, true, false);
                            Clip clip = AudioSystem.getClip();
                            clip.open(audioFormat, pcmBytes, 0, pcmBytes.length);
                            var14 = clip;
                            break label193;
                        }

                        sampleCount = null;
                    } catch (Throwable var22x) {
                        if (stack != null) {
                            try {
                                stack.close();
                            } catch (Throwable var21) {
                                var22x.addSuppressed(var21);
                            }
                        }

                        throw var22x;
                    }

                    if (stack != null) {
                        stack.close();
                    }

                    return (Clip) sampleCount;
                }

                if (stack != null) {
                    stack.close();
                }

                return var14;
            }

            if (stack != null) {
                stack.close();
            }

            return (Clip) var22;
        } finally {
            if (pcm != null) {
                LibCStdlib.free(pcm);
            }

            MemoryUtil.memFree(encoded);
        }
    }

    private static void applyVolume(Clip clip, float volume) {
        float clamped = volume < 0.0F ? 0.0F : volume;
        if (clip.isControlSupported(javax.sound.sampled.FloatControl.Type.MASTER_GAIN)) {
            FloatControl control =
                    (FloatControl)
                            clip.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
            float gain;
            if (clamped <= 1.0E-4F) {
                gain = control.getMinimum();
            } else {
                gain = (float) (Math.log10(clamped) * 20.0);
                gain = Math.max(control.getMinimum(), Math.min(control.getMaximum(), gain));
            }

            control.setValue(gain);
        }
    }

    private static void pruneFinishedClips() {
        for (Clip clip : CLIPS_LIST) {
            if (clip != null && !clip.isRunning()) {
                safeClose(clip);
                CLIPS_LIST.remove(clip);
            }
        }

        while (CLIPS_LIST.size() > 16) {
            Clip oldest = CLIPS_LIST.remove(0);
            safeClose(oldest);
        }
    }

    private static void safeClose(Clip clip) {
        if (clip != null) {
            try {
                if (clip.isOpen()) {
                    clip.close();
                }
            } catch (Exception var2) {
            }
        }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(16, in.available()));
        byte[] buffer = new byte[8192];

        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }

        return out.toByteArray();
    }

    private static String stripExtension(String name) {
        int dot = name.lastIndexOf(46);
        return dot > 0 ? name.substring(0, dot) : name;
    }
}
