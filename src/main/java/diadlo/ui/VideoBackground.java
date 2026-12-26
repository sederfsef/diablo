package diadlo.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import diadlo.mixin.AbstractTextureAccessor;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import javax.imageio.ImageIO;

@Environment(EnvType.CLIENT)
public final class VideoBackground {
    private static final int DECODER_THREADS = 3;
    private static final int BUFFER_AHEAD = 6;
    private static final double DEFAULT_FPS = 30.0;
    private static final Map<String, VideoBackground> CACHE = new ConcurrentHashMap<>();
    private final String dir;
    private final String key;
    private final Identifier texId;
    private volatile boolean started = false;
    private volatile boolean ready = false;
    private volatile boolean failed = false;
    private volatile int count;
    private volatile int w;
    private volatile int h;
    private long frameDurationNanos;
    private final Map<Integer, NativeImage> buffer = new ConcurrentHashMap<>();
    private final Set<Integer> failedFrames = ConcurrentHashMap.newKeySet();
    private final AtomicInteger decodeCursor = new AtomicInteger(0);
    private volatile int playHead = 0;
    private boolean shownAny = false;
    private long startNanos = -1L;
    private long nextDueNanos = 0L;
    private long lastProgressNanos = 0L;
    private static GpuSampler linearSampler;

    private VideoBackground(String dir) {
        this.dir = dir.endsWith("/") ? dir.substring(0, dir.length() - 1) : dir;
        this.key = this.dir.replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase(Locale.ROOT);
        this.texId = Identifier.of("diadlo", "menu_video/" + this.key + ".png");
    }

    public static VideoBackground of(String framesDir) {
        VideoBackground v = CACHE.get(framesDir);
        if (v == null) {
            v = new VideoBackground(framesDir);
            VideoBackground prev = CACHE.putIfAbsent(framesDir, v);
            if (prev != null) {
                return prev;
            }
        }

        return v;
    }

    public int getWidth() {
        return this.w;
    }

    public int getHeight() {
        return this.h;
    }

    public Identifier currentFrameId() {
        if (this.failed) {
            return null;
        } else {
            if (!this.started) {
                this.start();
            }

            if (!this.ready) {
                return null;
            } else {
                long now = System.nanoTime();
                if (this.startNanos < 0L) {
                    this.startNanos = now;
                    this.nextDueNanos = now;
                    this.lastProgressNanos = now;
                }

                if (!this.shownAny || now >= this.nextDueNanos) {
                    while (this.failedFrames.remove(this.playHead)) {
                        this.buffer.remove(this.playHead);
                        this.playHead++;
                    }

                    NativeImage img = this.buffer.remove(this.playHead);
                    if (img != null) {
                        this.uploadFrame(this.playHead, img);
                        this.playHead++;
                        this.lastProgressNanos = now;
                        this.nextDueNanos = this.nextDueNanos + this.frameDurationNanos;
                        if (now - this.nextDueNanos > this.frameDurationNanos * 4L) {
                            this.nextDueNanos = now + this.frameDurationNanos;
                        }
                    } else if (now - this.lastProgressNanos > 1000000000L) {
                        this.playHead++;
                        this.lastProgressNanos = now;
                        this.nextDueNanos = now + this.frameDurationNanos;
                    }
                }

                return this.shownAny ? this.texId : null;
            }
        }
    }

    private void uploadFrame(int absIdx, NativeImage img) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null || mc.getTextureManager() == null) {
                img.close();
                return;
            }

            if (linearSampler == null) {
                linearSampler =
                        RenderSystem.getSamplerCache()
                                .get(
                                        AddressMode.CLAMP_TO_EDGE,
                                        AddressMode.CLAMP_TO_EDGE,
                                        FilterMode.LINEAR,
                                        FilterMode.LINEAR,
                                        false);
            }

            NativeImageBackedTexture tex =
                    new NativeImageBackedTexture(
                            () -> "diadlo_menu_video_" + this.key + "_" + absIdx, img);

            try {
                ((AbstractTextureAccessor) tex).diadlo$setSampler(linearSampler);
            } catch (Throwable var9) {
            }

            mc.getTextureManager().registerTexture(this.texId, tex);

            try {
                tex.getGlTextureView();
            } catch (Throwable var8) {
            }

            this.shownAny = true;
        } catch (Throwable var10) {
            try {
                img.close();
            } catch (Throwable var7) {
            }
        }
    }

    private synchronized void start() {
        if (!this.started) {
            try {
                label105:
                {
                    try (InputStream is = res(this.dir + "/meta.txt")) {
                        if (is == null) {
                            this.failed = true;
                            return;
                        }

                        String[] p = new String(is.readAllBytes()).trim().split("\\s+");
                        int cnt = Integer.parseInt(p[0]);
                        double fps = p.length > 1 ? Double.parseDouble(p[1]) : 30.0;
                        if (cnt > 0) {
                            if (fps <= 0.0) {
                                fps = 30.0;
                            }

                            this.count = cnt;
                            this.frameDurationNanos = Math.max(1L, (long) (1.0E9 / fps));
                            if (p.length > 3) {
                                this.w = Integer.parseInt(p[2]);
                                this.h = Integer.parseInt(p[3]);
                            }
                            break label105;
                        }

                        this.failed = true;
                    }

                    return;
                }
            } catch (Throwable var8) {
                System.err.println("[Diadlo client] VideoBackground meta load failed: " + var8);
                this.failed = true;
                return;
            }

            this.started = true;
            this.ready = true;

            for (int i = 0; i < 3; i++) {
                Thread t = new Thread(this::decodeLoop, "Diadlo-VideoBg-" + this.key + "-" + i);
                t.setDaemon(true);
                t.setPriority(1);
                t.start();
            }
        }
    }

    private void decodeLoop() {
        try {
            while (this.started) {
                int abs = this.decodeCursor.getAndIncrement();

                while (this.started && abs - this.playHead >= 6) {
                    Thread.sleep(2L);
                }

                if (!this.started) {
                    return;
                }

                NativeImage img = this.decodeFrame(abs % this.count);
                if (img != null) {
                    if (this.w == 0) {
                        this.w = img.getWidth();
                        this.h = img.getHeight();
                    }

                    this.buffer.put(abs, img);
                } else {
                    this.failedFrames.add(abs);
                }
            }
        } catch (InterruptedException var3) {
        } catch (Throwable var4) {
            System.err.println("[Diadlo client] VideoBackground decode thread error: " + var4);
        }
    }

    private NativeImage decodeFrame(int fileIdx) {
        String path = this.dir + "/" + String.format(Locale.ROOT, "f%04d.jpg", fileIdx);

        byte[] bytes;
        try {
            label86:
            {
                Object t;
                try (InputStream is = res(path)) {
                    if (is != null) {
                        bytes = is.readAllBytes();
                        break label86;
                    }

                    t = null;
                }

                return (NativeImage) t;
            }
        } catch (Throwable var17) {
            return null;
        }

        try {
            return NativeImage.read(new ByteArrayInputStream(bytes));
        } catch (Throwable var15) {
            try {
                BufferedImage bi = ImageIO.read(new ByteArrayInputStream(bytes));
                if (bi == null) {
                    return null;
                } else {
                    int iw = bi.getWidth();
                    int ih = bi.getHeight();
                    int[] argb = bi.getRGB(0, 0, iw, ih, null, 0, iw);
                    NativeImage img = new NativeImage(iw, ih, false);

                    for (int y = 0; y < ih; y++) {
                        int rowo = y * iw;

                        for (int x = 0; x < iw; x++) {
                            img.setColorArgb(x, y, 0xFF000000 | argb[rowo + x] & 16777215);
                        }
                    }

                    return img;
                }
            } catch (Throwable var141) {
                return null;
            }
        }
    }

    private static InputStream res(String path) {
        InputStream is = VideoBackground.class.getClassLoader().getResourceAsStream(path);
        if (is == null) {
            is = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);
        }

        return is;
    }
}
