package diadlo.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import diadlo.mixin.AbstractTextureAccessor;

import java.io.InputStream;
import java.util.Arrays;

public final class AnimatedCapeTexture {
    private static final int FRAME_COUNT = 150;
    private static final int FRAME_DELAY_MS = 45;
    private static final String SPRITE_PATH = "assets/diadlo/textures/cape/cape_animated.png";
    private static final int CAPE_W = 1280;
    private static final int CAPE_H = 640;
    private static final int DST_X = 0;
    private static final int DST_Y = 0;
    private static final int DST_W = 438;
    private static final int DST_H = 340;
    private static final Identifier[] frameIds = new Identifier[150];
    private static volatile NativeImage[] cpuFrames;
    private static final boolean[] uploaded = new boolean[150];
    private static volatile boolean framesReady = false;
    private static volatile boolean loadingStarted = false;
    private static volatile boolean failed = false;
    private static int currentFrame = 0;
    private static long lastFrameTime = 0L;
    private static GpuSampler linearSampler;

    private AnimatedCapeTexture() {}

    public static Identifier getCurrentFrame() {
        if (failed) {
            return null;
        } else if (!framesReady) {
            if (!loadingStarted) {
                startBackgroundLoad();
            }

            return null;
        } else {
            long now = System.currentTimeMillis();
            if (now - lastFrameTime >= 45L) {
                currentFrame = (currentFrame + 1) % 150;
                lastFrameTime = now;
            }

            ensureUploaded(currentFrame);
            return frameIds[currentFrame];
        }
    }

    private static void startBackgroundLoad() {
        loadingStarted = true;
        Thread worker =
                new Thread(
                        () -> {
                            try (InputStream stream =
                                    AnimatedCapeTexture.class
                                            .getClassLoader()
                                            .getResourceAsStream(
                                                    "assets/diadlo/textures/cape/cape_animated.png")) {
                                if (stream == null) {
                                    failed = true;
                                } else {
                                    NativeImage spriteSheet = NativeImage.read(stream);
                                    int srcFrameH = spriteSheet.getHeight() / 150;
                                    int srcFrameW = spriteSheet.getWidth();
                                    NativeImage[] frames = new NativeImage[150];

                                    for (int i = 0; i < 150; i++) {
                                        int frameOffsetY = i * srcFrameH;
                                        NativeImage capeFrame = new NativeImage(1280, 640, true);

                                        for (int dx = 0; dx < 438; dx++) {
                                            for (int dy = 0; dy < 340; dy++) {
                                                float srcX =
                                                        (dx + 0.5F) / 438.0F * srcFrameW - 0.5F;
                                                float srcY =
                                                        (dy + 0.5F) / 340.0F * srcFrameH - 0.5F;
                                                int color =
                                                        sampleBilinear(
                                                                spriteSheet,
                                                                srcX,
                                                                srcY,
                                                                frameOffsetY,
                                                                srcFrameW,
                                                                srcFrameH);
                                                capeFrame.setColorArgb(0 + dx, 0 + dy, color);
                                            }
                                        }

                                        frames[i] = capeFrame;
                                        frameIds[i] = Identifier.of("diadlo", "cape/anim_" + i);
                                    }

                                    spriteSheet.close();
                                    cpuFrames = frames;
                                    framesReady = true;
                                }
                            } catch (Throwable var15) {
                                failed = true;
                            }
                        },
                        "Diadlo-CapeLoader");
        worker.setDaemon(true);
        worker.setPriority(4);
        worker.start();
    }

    private static void ensureUploaded(int i) {
        if (!uploaded[i]) {
            NativeImage[] frames = cpuFrames;
            if (frames != null && frames[i] != null) {
                try {
                    MinecraftClient mc = MinecraftClient.getInstance();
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

                    final int capturedFrameIndex = i;
                    NativeImageBackedTexture tex =
                            new NativeImageBackedTexture(
                                    () -> "diadlo_cape_anim_" + capturedFrameIndex, frames[i]);

                    try {
                        ((AbstractTextureAccessor) tex).diadlo$setSampler(linearSampler);
                    } catch (Throwable var6) {
                    }

                    mc.getTextureManager().registerTexture(frameIds[i], tex);
                    uploaded[i] = true;
                    frames[i] = null;
                } catch (Throwable var7) {
                }
            }
        }
    }

    private static int sampleBilinear(
            NativeImage img, float fx, float fy, int frameOffsetY, int frameW, int frameH) {
        int x0 = (int) Math.floor(fx);
        int y0 = (int) Math.floor(fy);
        float wx = fx - x0;
        float wy = fy - y0;
        int x0c = clamp(x0, 0, frameW - 1);
        int x1c = clamp(x0 + 1, 0, frameW - 1);
        int y0c = clamp(y0, 0, frameH - 1);
        int y1c = clamp(y0 + 1, 0, frameH - 1);
        int c00 = img.getColorArgb(x0c, frameOffsetY + y0c);
        int c10 = img.getColorArgb(x1c, frameOffsetY + y0c);
        int c01 = img.getColorArgb(x0c, frameOffsetY + y1c);
        int c11 = img.getColorArgb(x1c, frameOffsetY + y1c);
        return lerpArgb(lerpArgb(c00, c10, wx), lerpArgb(c01, c11, wx), wy);
    }

    private static int lerpArgb(int a, int b, float t) {
        int aa = a >>> 24 & 0xFF;
        int ar = a >>> 16 & 0xFF;
        int ag = a >>> 8 & 0xFF;
        int ab = a & 0xFF;
        int ba = b >>> 24 & 0xFF;
        int br = b >>> 16 & 0xFF;
        int bg = b >>> 8 & 0xFF;
        int bb = b & 0xFF;
        int oa = Math.round(aa + (ba - aa) * t);
        int or = Math.round(ar + (br - ar) * t);
        int og = Math.round(ag + (bg - ag) * t);
        int ob = Math.round(ab + (bb - ab) * t);
        return oa << 24 | or << 16 | og << 8 | ob;
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    public static void reset() {
        NativeImage[] frames = cpuFrames;
        if (frames != null) {
            for (NativeImage img : frames) {
                if (img != null) {
                    try {
                        img.close();
                    } catch (Throwable var6) {
                    }
                }
            }
        }

        cpuFrames = null;
        framesReady = false;
        loadingStarted = false;
        failed = false;
        currentFrame = 0;
        lastFrameTime = 0L;
        Arrays.fill(uploaded, false);
    }
}
