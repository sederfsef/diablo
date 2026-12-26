package diadlo.ui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import diadlo.cosmetic.CosmeticCategory;
import diadlo.cosmetic.CosmeticCube;
import diadlo.cosmetic.CosmeticItem;
import diadlo.cosmetic.CosmeticPolygon;
import diadlo.cosmetic.animation.BoneAnimator;
import diadlo.cosmetic.animation.CosmeticAnimationEngine;
import diadlo.cosmetic.animation.ModelAnimation;
import diadlo.cosmetic.animation.ModelBone;
import diadlo.renderengine.render.Renderer2D;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import javax.imageio.ImageIO;

@Environment(EnvType.CLIENT)
public class PlayerPreviewRenderer {
    private static final Map<String, Integer> previewTexCache = new ConcurrentHashMap<>();
    private static final Map<String, BufferedImage> pendingImages = new ConcurrentHashMap<>();
    private static final Set<String> loadingSet = Collections.synchronizedSet(new HashSet<>());
    private static final AtomicInteger COUNTER = new AtomicInteger();
    private static final ExecutorService EXECUTOR =
            Executors.newFixedThreadPool(
                    2,
                    r -> {
                        Thread t = new Thread(r, "PlayerPreview-Worker");
                        t.setDaemon(true);
                        return t;
                    });
    private static final Map<String, int[]> animSequenceCache = new ConcurrentHashMap<>();
    private static final Map<String, List<BufferedImage>> pendingSequences =
            new ConcurrentHashMap<>();
    private static final Set<String> animLoading = Collections.synchronizedSet(new HashSet<>());
    private static final AtomicBoolean dragLoading = new AtomicBoolean(false);
    private static final Map<String, Integer> dragTexMap = new ConcurrentHashMap<>();
    private static final Map<String, BufferedImage> dragPending = new ConcurrentHashMap<>();
    private static final Map<String, Integer> lastRenderedTex = new ConcurrentHashMap<>();

    public static void clearCache() {
        animSequenceCache.clear();
        pendingSequences.clear();
        dragTexMap.clear();
        dragPending.clear();
        lastRenderedTex.clear();
        previewTexCache.clear();
        pendingImages.clear();
    }

    public static int getPreviewTexture(int poseIndex) {
        return getPreviewTexture(poseIndex, 0.0F, 0.0F);
    }

    public static int getPreviewTexture(int poseIndex, float yawOffset, float pitchOffset) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null) {
            int yStep = Math.round(yawOffset / 2.0F) * 2;
            int pStep = Math.round(pitchOffset / 2.0F) * 2;
            String key =
                    mc.player.getUuidAsString() + "_pose_" + poseIndex + "_" + yStep + "_" + pStep;
            Integer cached = previewTexCache.get(key);
            if (cached != null && cached > 0) {
                return cached;
            } else {
                BufferedImage ready = pendingImages.remove(key);
                if (ready != null) {
                    int texId = uploadImage(ready);
                    if (texId > 0) {
                        previewTexCache.put(key, texId);
                        return texId;
                    }
                }

                if (!loadingSet.contains(key) && (cached == null || cached == 0)) {
                    loadingSet.add(key);
                    EXECUTOR.submit(
                            () -> {
                                try {
                                    BufferedImage skin = extractPlayerSkin(mc);
                                    if (skin != null) {
                                        float rotY = rotYForPose(poseIndex) + yStep;
                                        float rotX = 10.0F + pStep;
                                        BufferedImage preview = renderPlayer(skin, rotY, rotX);
                                        if (preview != null) {
                                            pendingImages.put(key, preview);
                                        }
                                    }
                                } catch (Throwable var12) {
                                    var12.printStackTrace();
                                } finally {
                                    loadingSet.remove(key);
                                }
                            });
                }

                return 0;
            }
        } else {
            return 0;
        }
    }

    public static void renderPreview(
            Renderer2D r, int poseIndex, float x, float y, float size, float anim) {
        renderPreview(r, poseIndex, x, y, size, anim, 0.0F, 0.0F);
    }

    public static void renderPreview(
            Renderer2D r,
            int poseIndex,
            float x,
            float y,
            float size,
            float anim,
            float yawOffset,
            float pitchOffset) {
        int texId = getPreviewTexture(poseIndex, yawOffset, pitchOffset);
        if (texId > 0) {
            r.drawImage(texId, x, y, size, size, -1, false, 0.0F);
        }
    }

    public static void renderPreview(
            Renderer2D r,
            int poseIndex,
            CosmeticItem cosmetic,
            float x,
            float y,
            float size,
            float anim) {
        renderPreview(r, poseIndex, cosmetic, x, y, size, anim, 0.0F, 0.0F);
    }

    public static void renderPreview(
            Renderer2D r,
            int poseIndex,
            CosmeticItem cosmetic,
            float x,
            float y,
            float size,
            float anim,
            float yawOffset,
            float pitchOffset) {
        int texId = getAnimatedPreviewTexture(poseIndex, cosmetic, yawOffset, pitchOffset);
        if (texId > 0) {
            r.drawImage(texId, x, y, size, size, -1, false, 0.0F);
        }
    }

    private static float rotYForPose(int poseIndex) {
        return switch (poseIndex) {
            case 0 -> -22.0F;
            case 1 -> 158.0F;
            case 2 -> 0.0F;
            default -> 25.0F;
        };
    }

    private static int getAnimatedPreviewTexture(
            int poseIndex, CosmeticItem cosmetic, float yawOffset, float pitchOffset) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null && cosmetic != null) {
            String itemKey = cosmetic.getId();
            boolean isDefault = Math.abs(yawOffset) < 0.2F && Math.abs(pitchOffset) < 0.2F;
            if (isDefault) {
                String seqKey = mc.player.getUuidAsString() + "_" + poseIndex + "_seq_" + itemKey;
                int[] cached = animSequenceCache.get(seqKey);
                float animLen = getCosmeticAnimLength(cosmetic);
                long cycleMs = Math.max(100L, (long) (animLen * 1000.0F));
                if (cached != null && cached.length > 0) {
                    int frameIdx =
                            (int)
                                            ((float) (System.currentTimeMillis() % cycleMs)
                                                    / (float) cycleMs
                                                    * cached.length)
                                    % cached.length;
                    int texId = cached[frameIdx];
                    if (texId > 0) {
                        lastRenderedTex.put(itemKey, texId);
                        return texId;
                    }
                }

                List<BufferedImage> ready = pendingSequences.remove(seqKey);
                if (ready != null && !ready.isEmpty()) {
                    int[] texIds = new int[ready.size()];

                    for (int i = 0; i < ready.size(); i++) {
                        texIds[i] = uploadImage(ready.get(i));
                    }

                    animSequenceCache.put(seqKey, texIds);
                    int frameIdx =
                            (int)
                                            ((float) (System.currentTimeMillis() % cycleMs)
                                                    / (float) cycleMs
                                                    * texIds.length)
                                    % texIds.length;
                    int texId = texIds[frameIdx];
                    if (texId > 0) {
                        lastRenderedTex.put(itemKey, texId);
                        return texId;
                    }
                }

                if (!animLoading.contains(seqKey) && cached == null) {
                    animLoading.add(seqKey);
                    float targetAnimLen = animLen;
                    EXECUTOR.submit(
                            () -> {
                                try {
                                    BufferedImage skin = extractPlayerSkin(mc);
                                    if (skin != null) {
                                        int totalFrames = 36;
                                        List<BufferedImage> frames = new ArrayList<>(totalFrames);

                                        for (int f = 0; f < totalFrames; f++) {
                                            float t = (float) f / totalFrames * targetAnimLen;
                                            float rotY = rotYForPose(poseIndex);
                                            float rotX = 10.0F;
                                            BufferedImage img =
                                                    renderPlayerWithCosmetic(
                                                            skin, rotY, rotX, cosmetic, t);
                                            if (img != null) {
                                                frames.add(img);
                                            }
                                        }

                                        if (!frames.isEmpty()) {
                                            pendingSequences.put(seqKey, frames);
                                        }
                                    }
                                } catch (Throwable var16x) {
                                    var16x.printStackTrace();
                                } finally {
                                    animLoading.remove(seqKey);
                                }
                            });
                }
            } else {
                BufferedImage readyx = dragPending.remove(itemKey);
                if (readyx != null) {
                    int texId = uploadImage(readyx);
                    if (texId > 0) {
                        dragTexMap.put(itemKey, texId);
                        lastRenderedTex.put(itemKey, texId);
                        return texId;
                    }
                }

                if (dragLoading.compareAndSet(false, true)) {
                    EXECUTOR.submit(
                            () -> {
                                try {
                                    BufferedImage skin = extractPlayerSkin(mc);
                                    if (skin != null) {
                                        float animLength = getCosmeticAnimLength(cosmetic);
                                        float t =
                                                (float)
                                                                (System.currentTimeMillis()
                                                                        % Math.max(
                                                                                100L,
                                                                                (long)
                                                                                        (animLength
                                                                                                * 1000.0F)))
                                                        / 1000.0F;
                                        float rotY = rotYForPose(poseIndex) + yawOffset;
                                        float rotX = 10.0F + pitchOffset;
                                        BufferedImage img =
                                                renderPlayerWithCosmetic(
                                                        skin, rotY, rotX, cosmetic, t);
                                        if (img != null) {
                                            dragPending.put(itemKey, img);
                                        }
                                    }
                                } catch (Throwable var15x) {
                                } finally {
                                    dragLoading.set(false);
                                }
                            });
                }

                Integer lastTex = dragTexMap.get(itemKey);
                if (lastTex != null && lastTex > 0) {
                    lastRenderedTex.put(itemKey, lastTex);
                    return lastTex;
                }

                Integer prevTex = lastRenderedTex.get(itemKey);
                if (prevTex != null && prevTex > 0) {
                    return prevTex;
                }
            }

            return getPreviewTexture(poseIndex, yawOffset, pitchOffset);
        } else {
            return 0;
        }
    }

    private static float getCosmeticAnimLength(CosmeticItem item) {
        if (item == null) {
            return 2.0F;
        } else {
            List<ModelAnimation> anims = selectPreviewAnimations(item);
            return anims != null && !anims.isEmpty() && anims.get(0).getLength() > 0.1F
                    ? anims.get(0).getLength()
                    : 2.0F;
        }
    }

    private static List<ModelAnimation> selectPreviewAnimations(CosmeticItem item) {
        if (item != null && !item.getAnimations().isEmpty()) {
            if (item.getId() != null) {
                item.getId().toLowerCase();
            } else {
                String var1 = "";
            }

            if (item.getCategory() == CosmeticCategory.WINGS) {
                for (ModelAnimation anim : item.getAnimations()) {
                    String n = anim.getName().toLowerCase();
                    if (!n.contains("gui")
                            && (n.contains("elytra")
                                    || n.contains("fly")
                                    || n.contains("flight")
                                    || n.contains("flap"))
                            && anim.getLength() > 0.01F) {
                        return Collections.singletonList(anim);
                    }
                }
            }

            for (ModelAnimation animx : item.getAnimations()) {
                String n = animx.getName().toLowerCase();
                if (!n.contains("gui")
                        && (n.equals("idle")
                                || n.contains(".idle")
                                || n.contains("idle")
                                || n.equals("main")
                                || n.equals("stand"))
                        && animx.getLength() > 0.01F) {
                    return Collections.singletonList(animx);
                }
            }

            for (ModelAnimation animxx : item.getAnimations()) {
                String n = animxx.getName().toLowerCase();
                if (!n.contains("gui")
                        && (n.contains("moving") || n.contains("walk") || n.contains("run"))
                        && animxx.getLength() > 0.01F) {
                    return Collections.singletonList(animxx);
                }
            }

            for (ModelAnimation animxxx : item.getAnimations()) {
                String n = animxxx.getName().toLowerCase();
                if (!n.contains("gui") && animxxx.getLength() > 0.01F) {
                    return Collections.singletonList(animxxx);
                }
            }

            return Collections.singletonList(item.getAnimations().get(0));
        } else {
            return Collections.emptyList();
        }
    }

    private static BufferedImage extractPlayerSkin(MinecraftClient mc) {
        if (mc.player == null) {
            return null;
        } else {
            try {
                SkinTextures st = null;
                if (mc.getNetworkHandler() != null) {
                    PlayerListEntry entry =
                            mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    if (entry != null) {
                        st = entry.getSkinTextures();
                    }
                }

                if (st == null) {
                    st = DefaultSkinHelper.getSkinTextures(mc.player.getUuid());
                }

                if (st != null && st.body() != null) {
                    Identifier path = st.body().texturePath();
                    if (mc.getResourceManager() != null) {
                        Optional<Resource> opt = mc.getResourceManager().getResource(path);
                        if (opt.isPresent()) {
                            try (InputStream in = opt.get().getInputStream()) {
                                BufferedImage bi = ImageIO.read(in);
                                if (bi != null) {
                                    return bi;
                                }
                            }
                        }
                    }
                }
            } catch (Throwable var12) {
            }

            try {
                if (mc.getResourceManager() != null) {
                    Identifier defaultSkinId =
                            Identifier.of("minecraft", "textures/entity/player/wide/steve.png");
                    Optional<Resource> opt = mc.getResourceManager().getResource(defaultSkinId);
                    if (opt.isPresent()) {
                        try (InputStream inx = opt.get().getInputStream()) {
                            BufferedImage bi = ImageIO.read(inx);
                            if (bi != null) {
                                return bi;
                            }
                        }
                    }
                }
            } catch (Throwable var10) {
            }

            BufferedImage steve = new BufferedImage(64, 64, 2);

            for (int y = 0; y < 64; y++) {
                for (int x = 0; x < 64; x++) {
                    steve.setRGB(x, y, -9416656);
                }
            }

            return steve;
        }
    }

    private static int uploadImage(BufferedImage img) {
        if (img == null) {
            return 0;
        } else {
            int w = img.getWidth();
            int h = img.getHeight();
            NativeImage nativeImage = new NativeImage(w, h, false);

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    nativeImage.setColorArgb(x, y, img.getRGB(x, y));
                }
            }

            String name = "playerpreview_" + COUNTER.incrementAndGet();
            Supplier<String> nameSupplier = () -> name;
            NativeImageBackedTexture tex = new NativeImageBackedTexture(nameSupplier, nativeImage);
            tex.upload();
            Identifier id = Identifier.of("diadlo", "playerpreview/" + name);
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
            return tex.getGlTexture() instanceof GlTexture glTex ? glTex.getGlId() : 0;
        }
    }

    public static BufferedImage renderPlayer(BufferedImage skin, float rotY, float rotX) {
        List<PlayerPreviewRenderer.Quad> quads = new ArrayList<>();
        addBox(quads, -4.0F, 24.0F, -4.0F, 4.0F, 32.0F, 4.0F, 8, 8, 8, 8, 8, false);
        addBox(quads, -4.5F, 23.5F, -4.5F, 4.5F, 32.5F, 4.5F, 40, 8, 8, 8, 8, true);
        addBox(quads, -4.0F, 12.0F, -2.0F, 4.0F, 24.0F, 2.0F, 20, 20, 8, 12, 4, false);
        addBox(quads, -4.25F, 11.75F, -2.25F, 4.25F, 24.25F, 2.25F, 20, 36, 8, 12, 4, true);
        addBox(quads, -8.0F, 12.0F, -2.0F, -4.0F, 24.0F, 2.0F, 44, 20, 4, 12, 4, false);
        addBox(quads, -8.25F, 11.75F, -2.25F, -3.75F, 24.25F, 2.25F, 44, 36, 4, 12, 4, true);
        addBox(quads, 4.0F, 12.0F, -2.0F, 8.0F, 24.0F, 2.0F, 36, 52, 4, 12, 4, false);
        addBox(quads, 3.75F, 11.75F, -2.25F, 8.25F, 24.25F, 2.25F, 52, 52, 4, 12, 4, true);
        addBox(quads, -3.9F, 0.0F, -2.0F, -0.1F, 12.0F, 2.0F, 4, 20, 4, 12, 4, false);
        addBox(quads, -4.15F, -0.25F, -2.25F, 0.15F, 12.25F, 2.25F, 4, 36, 4, 12, 4, true);
        addBox(quads, 0.1F, 0.0F, -2.0F, 3.9F, 12.0F, 2.0F, 20, 52, 4, 12, 4, false);
        addBox(quads, -0.15F, -0.25F, -2.25F, 4.15F, 12.25F, 2.25F, 4, 52, 4, 12, 4, true);
        int size = 128;
        BufferedImage preview = new BufferedImage(size, size, 2);
        float[][] zBuf = new float[size][size];

        for (int row = 0; row < size; row++) {
            Arrays.fill(zBuf[row], -9999.0F);
        }

        float midX = 0.0F;
        float midY = 16.0F;
        float midZ = 0.0F;
        float scale = size * 0.84F / 32.0F;

        for (PlayerPreviewRenderer.Quad q : quads) {
            float[] p0 =
                    project(
                            q.vx[0] - midX,
                            q.vy[0] - midY,
                            q.vz[0] - midZ,
                            rotY,
                            rotX,
                            scale,
                            size);
            float[] p1 =
                    project(
                            q.vx[1] - midX,
                            q.vy[1] - midY,
                            q.vz[1] - midZ,
                            rotY,
                            rotX,
                            scale,
                            size);
            float[] p2 =
                    project(
                            q.vx[2] - midX,
                            q.vy[2] - midY,
                            q.vz[2] - midZ,
                            rotY,
                            rotX,
                            scale,
                            size);
            float[] p3 =
                    project(
                            q.vx[3] - midX,
                            q.vy[3] - midY,
                            q.vz[3] - midZ,
                            rotY,
                            rotX,
                            scale,
                            size);
            float light =
                    Math.max(0.55F, 0.78F + 0.22F * (q.nx * 0.4F + q.ny * 0.6F - q.nz * 0.5F));
            rasterizeTri(
                    preview, zBuf, skin, p0, p1, p2, q.u[0], q.v[0], q.u[1], q.v[1], q.u[2], q.v[2],
                    light, size, q.isLayer);
            rasterizeTri(
                    preview, zBuf, skin, p0, p2, p3, q.u[0], q.v[0], q.u[2], q.v[2], q.u[3], q.v[3],
                    light, size, q.isLayer);
        }

        return preview;
    }

    public static BufferedImage renderPlayerWithCosmetic(
            BufferedImage skin, float rotY, float rotX, CosmeticItem cosmetic, float animTime) {
        List<PlayerPreviewRenderer.Quad> quads = new ArrayList<>();
        addBox(quads, -4.0F, 24.0F, -4.0F, 4.0F, 32.0F, 4.0F, 8, 8, 8, 8, 8, false);
        addBox(quads, -4.5F, 23.5F, -4.5F, 4.5F, 32.5F, 4.5F, 40, 8, 8, 8, 8, true);
        addBox(quads, -4.0F, 12.0F, -2.0F, 4.0F, 24.0F, 2.0F, 20, 20, 8, 12, 4, false);
        addBox(quads, -4.25F, 11.75F, -2.25F, 4.25F, 24.25F, 2.25F, 20, 36, 8, 12, 4, true);
        addBox(quads, -8.0F, 12.0F, -2.0F, -4.0F, 24.0F, 2.0F, 44, 20, 4, 12, 4, false);
        addBox(quads, -8.25F, 11.75F, -2.25F, -3.75F, 24.25F, 2.25F, 44, 36, 4, 12, 4, true);
        addBox(quads, 4.0F, 12.0F, -2.0F, 8.0F, 24.0F, 2.0F, 36, 52, 4, 12, 4, false);
        addBox(quads, 3.75F, 11.75F, -2.25F, 8.25F, 24.25F, 2.25F, 52, 52, 4, 12, 4, true);
        addBox(quads, -3.9F, 0.0F, -2.0F, -0.1F, 12.0F, 2.0F, 4, 20, 4, 12, 4, false);
        addBox(quads, -4.15F, -0.25F, -2.25F, 0.15F, 12.25F, 2.25F, 4, 36, 4, 12, 4, true);
        addBox(quads, 0.1F, 0.0F, -2.0F, 3.9F, 12.0F, 2.0F, 20, 52, 4, 12, 4, false);
        addBox(quads, -0.15F, -0.25F, -2.25F, 4.15F, 12.25F, 2.25F, 4, 52, 4, 12, 4, true);
        int size = 128;
        BufferedImage preview = new BufferedImage(size, size, 2);
        float[][] zBuf = new float[size][size];

        for (int row = 0; row < size; row++) {
            Arrays.fill(zBuf[row], -9999.0F);
        }

        float midX = 0.0F;
        float midY = 16.0F;
        float midZ = 0.0F;
        float scale = size * 0.84F / 32.0F;

        for (PlayerPreviewRenderer.Quad q : quads) {
            float[] p0 =
                    project(
                            q.vx[0] - midX,
                            q.vy[0] - midY,
                            q.vz[0] - midZ,
                            rotY,
                            rotX,
                            scale,
                            size);
            float[] p1 =
                    project(
                            q.vx[1] - midX,
                            q.vy[1] - midY,
                            q.vz[1] - midZ,
                            rotY,
                            rotX,
                            scale,
                            size);
            float[] p2 =
                    project(
                            q.vx[2] - midX,
                            q.vy[2] - midY,
                            q.vz[2] - midZ,
                            rotY,
                            rotX,
                            scale,
                            size);
            float[] p3 =
                    project(
                            q.vx[3] - midX,
                            q.vy[3] - midY,
                            q.vz[3] - midZ,
                            rotY,
                            rotX,
                            scale,
                            size);
            float light =
                    Math.max(0.55F, 0.78F + 0.22F * (q.nx * 0.4F + q.ny * 0.6F - q.nz * 0.5F));
            rasterizeTri(
                    preview, zBuf, skin, p0, p1, p2, q.u[0], q.v[0], q.u[1], q.v[1], q.u[2], q.v[2],
                    light, size, q.isLayer);
            rasterizeTri(
                    preview, zBuf, skin, p0, p2, p3, q.u[0], q.v[0], q.u[2], q.v[2], q.u[3], q.v[3],
                    light, size, q.isLayer);
        }

        if (cosmetic != null && cosmetic.getTexture() != null) {
            BufferedImage cosmeticTex = cosmetic.getTexture();
            List<ModelAnimation> anims = selectPreviewAnimations(cosmetic);
            String id = cosmetic.getId() != null ? cosmetic.getId().toLowerCase() : "";
            boolean isPulse = id.startsWith("pulse_");
            if (isPulse && cosmetic.getPolygons() != null && !cosmetic.getPolygons().isEmpty()) {
                renderHierarchicalPulseCosmetic(
                        preview,
                        zBuf,
                        cosmeticTex,
                        cosmetic,
                        anims,
                        animTime,
                        rotY,
                        rotX,
                        scale,
                        size,
                        midX,
                        midY,
                        midZ);
            } else {
                List<float[][]> cubeVerts = new ArrayList<>();
                List<float[][]> cubeUvs = new ArrayList<>();
                List<boolean[]> cubeFlat = new ArrayList<>();
                if (cosmetic.getCubes() != null) {
                    for (CosmeticCube cube : cosmetic.getCubes()) {
                        float[][] c =
                                CosmeticAnimationEngine.transformCubeVerticesBB(
                                        cube,
                                        cosmetic,
                                        anims,
                                        animTime,
                                        cosmetic.getCategory(),
                                        false,
                                        false,
                                        false);

                        for (float[] pt : c) {
                            pt[0] = -pt[0];
                            pt[2] = -pt[2];
                        }

                        cubeVerts.add(c);
                        cubeUvs.add(cube.faceUVs);
                        cubeFlat.add(
                                new boolean[] {
                                    Math.abs(cube.x2 - cube.x1) < 1.0E-4F,
                                    Math.abs(cube.y2 - cube.y1) < 1.0E-4F,
                                    Math.abs(cube.z2 - cube.z1) < 1.0E-4F
                                });
                    }
                }

                List<float[][]> polyVerts = new ArrayList<>();
                List<float[][]> polyUvs = new ArrayList<>();
                if (cosmetic.getPolygons() != null) {
                    for (CosmeticPolygon poly : cosmetic.getPolygons()) {
                        float[][] v =
                                CosmeticAnimationEngine.transformPolygonVerticesBB(
                                        poly,
                                        cosmetic,
                                        anims,
                                        animTime,
                                        cosmetic.getCategory(),
                                        false,
                                        false,
                                        false);
                        if (v.length >= 3 && poly.uvs.length >= 3) {
                            for (float[] pt : v) {
                                pt[0] = -pt[0];
                                pt[2] = -pt[2];
                            }

                            polyVerts.add(v);
                            polyUvs.add(poly.uvs);
                        }
                    }
                }

                if (cosmetic.getCategory() == CosmeticCategory.WINGS) {
                    float wingScale = CosmeticAnimationEngine.isDragonModel(cosmetic) ? 0.7F : 0.8F;
                    float px = 0.0F;
                    float py = 21.5F;
                    if (id.contains("charizard_y")) {
                        py = 25.5F;
                    } else if (id.contains("lightfury") || id.contains("enderdragon")) {
                        py = 17.5F;
                    }

                    float pz = -2.6F;

                    for (float[][] c : cubeVerts) {
                        for (float[] pt : c) {
                            pt[0] = px + (pt[0] - px) * wingScale;
                            pt[1] = py + (pt[1] - py) * wingScale;
                            pt[2] = pz + (pt[2] - pz) * wingScale - 0.6F;
                        }
                    }

                    for (float[][] v : polyVerts) {
                        for (float[] pt : v) {
                            pt[0] = px + (pt[0] - px) * wingScale;
                            pt[1] = py + (pt[1] - py) * wingScale;
                            pt[2] = pz + (pt[2] - pz) * wingScale - 0.6F;
                        }
                    }
                } else if (cosmetic.getCategory() == CosmeticCategory.BACK) {
                    float backScale = 1.02F;
                    float px = 0.0F;
                    float py = 18.0F;
                    float pz = -2.0F;

                    for (float[][] c : cubeVerts) {
                        for (float[] pt : c) {
                            pt[0] = px + (pt[0] - px) * backScale;
                            pt[1] = py + (pt[1] - py) * backScale;
                            pt[2] = pz + (pt[2] - pz) * backScale;
                        }
                    }

                    for (float[][] v : polyVerts) {
                        for (float[] pt : v) {
                            pt[0] = px + (pt[0] - px) * backScale;
                            pt[1] = py + (pt[1] - py) * backScale;
                            pt[2] = pz + (pt[2] - pz) * backScale;
                        }
                    }
                }

                for (int i = 0; i < cubeVerts.size(); i++) {
                    emitCubeQuads(
                            preview,
                            zBuf,
                            cosmeticTex,
                            cubeVerts.get(i),
                            cubeUvs.get(i),
                            cubeFlat.get(i)[0],
                            cubeFlat.get(i)[1],
                            cubeFlat.get(i)[2],
                            rotY,
                            rotX,
                            scale,
                            size,
                            midX,
                            midY,
                            midZ);
                }

                float light = 0.95F;

                for (int i = 0; i < polyVerts.size(); i++) {
                    float[][] v = polyVerts.get(i);
                    float[][] uvs = polyUvs.get(i);
                    int count = v.length;
                    float[] p0 =
                            project(
                                    v[0][0] - midX,
                                    v[0][1] - midY,
                                    v[0][2] - midZ,
                                    rotY,
                                    rotX,
                                    scale,
                                    size);
                    float[] p1 =
                            project(
                                    v[1][0] - midX,
                                    v[1][1] - midY,
                                    v[1][2] - midZ,
                                    rotY,
                                    rotX,
                                    scale,
                                    size);
                    float[] p2 =
                            project(
                                    v[2][0] - midX,
                                    v[2][1] - midY,
                                    v[2][2] - midZ,
                                    rotY,
                                    rotX,
                                    scale,
                                    size);
                    rasterizeTri(
                            preview,
                            zBuf,
                            cosmeticTex,
                            p0,
                            p1,
                            p2,
                            uvs[0][0],
                            uvs[0][1],
                            uvs[1][0],
                            uvs[1][1],
                            uvs[2][0],
                            uvs[2][1],
                            light,
                            size,
                            false);
                    if (count >= 4) {
                        float[] p3 =
                                project(
                                        v[3][0] - midX,
                                        v[3][1] - midY,
                                        v[3][2] - midZ,
                                        rotY,
                                        rotX,
                                        scale,
                                        size);
                        rasterizeTri(
                                preview,
                                zBuf,
                                cosmeticTex,
                                p0,
                                p2,
                                p3,
                                uvs[0][0],
                                uvs[0][1],
                                uvs[2][0],
                                uvs[2][1],
                                uvs[3][0],
                                uvs[3][1],
                                light,
                                size,
                                false);
                    }
                }
            }
        }

        return preview;
    }

    private static void renderHierarchicalPulseCosmetic(
            BufferedImage img,
            float[][] zBuf,
            BufferedImage tex,
            CosmeticItem cosmetic,
            List<ModelAnimation> anims,
            float animTime,
            float rotY,
            float rotX,
            float scale,
            int size,
            float midX,
            float midY,
            float midZ) {
        Map<String, List<CosmeticPolygon>> polyByBone = new HashMap<>();

        for (CosmeticPolygon p : cosmetic.getPolygons()) {
            polyByBone.computeIfAbsent(p.boneName, k -> new ArrayList<>()).add(p);
        }

        List<ModelBone> topBones = new ArrayList<>();

        for (ModelBone b : cosmetic.getBones().values()) {
            if (b.parent == null) {
                topBones.add(b);
            }
        }

        Matrix4f rootMat = new Matrix4f();
        boolean isBack =
                cosmetic.getCategory() == CosmeticCategory.WINGS
                        || cosmetic.getCategory() == CosmeticCategory.BACK;

        for (ModelBone top : topBones) {
            renderBoneTree(
                    img,
                    zBuf,
                    tex,
                    top,
                    rootMat,
                    polyByBone,
                    anims,
                    animTime,
                    isBack,
                    rotY,
                    rotX,
                    scale,
                    size,
                    midX,
                    midY,
                    midZ);
        }
    }

    private static void renderBoneTree(
            BufferedImage img,
            float[][] zBuf,
            BufferedImage tex,
            ModelBone bone,
            Matrix4f parentMat,
            Map<String, List<CosmeticPolygon>> polyByBone,
            List<ModelAnimation> anims,
            float animTime,
            boolean isBack,
            float rotY,
            float rotX,
            float scale,
            int size,
            float midX,
            float midY,
            float midZ) {
        float ox = bone.originX;
        float oy = bone.originY;
        float oz = bone.originZ;
        float rx = bone.defaultRotX;
        float ry = bone.defaultRotY;
        float rz = bone.defaultRotZ;
        float px = 0.0F;
        float py = 0.0F;
        float pz = 0.0F;
        float sx = 1.0F;
        float sy = 1.0F;
        float sz = 1.0F;
        if (anims != null && !anims.isEmpty()) {
            for (ModelAnimation anim : anims) {
                BoneAnimator ba = anim.getAnimatorFor(bone);
                if (ba != null) {
                    float t = anim.sampleTime(animTime);
                    Vector3f r = ba.evaluateRotation(t);
                    Vector3f p = ba.evaluatePosition(t);
                    Vector3f s = ba.evaluateScale(t);
                    if (r != null) {
                        rx += r.x;
                        ry += r.y;
                        rz += r.z;
                    }

                    if (p != null) {
                        px = p.x;
                        py = p.y;
                        pz = p.z;
                    }

                    if (s != null) {
                        sx = s.x;
                        sy = s.y;
                        sz = s.z;
                    }
                    break;
                }
            }
        }

        Matrix4f boneMat = new Matrix4f(parentMat);
        boneMat.translate(ox + px, oy + py, oz + pz);
        boneMat.rotateZ((float) Math.toRadians(rz));
        boneMat.rotateY((float) Math.toRadians(ry));
        boneMat.rotateX((float) Math.toRadians(rx));
        boneMat.scale(sx, sy, sz);
        boneMat.translate(-ox, -oy, -oz);
        List<CosmeticPolygon> polys = polyByBone.get(bone.name);
        if (polys != null) {
            for (CosmeticPolygon poly : polys) {
                Matrix4f polyMat = new Matrix4f(boneMat);
                polyMat.translate(poly.ox, poly.oy, poly.oz);
                polyMat.rotateZ((float) Math.toRadians(poly.rz));
                polyMat.rotateY((float) Math.toRadians(poly.ry));
                polyMat.rotateX((float) Math.toRadians(poly.rx));
                polyMat.translate(-poly.ox, -poly.oy, -poly.oz);
                Vector4f v0 =
                        new Vector4f(
                                poly.localVertices[0][0],
                                poly.localVertices[0][1],
                                poly.localVertices[0][2],
                                1.0F);
                Vector4f v1 =
                        new Vector4f(
                                poly.localVertices[1][0],
                                poly.localVertices[1][1],
                                poly.localVertices[1][2],
                                1.0F);
                Vector4f v2 =
                        new Vector4f(
                                poly.localVertices[2][0],
                                poly.localVertices[2][1],
                                poly.localVertices[2][2],
                                1.0F);
                Vector4f v3 =
                        new Vector4f(
                                poly.localVertices[3][0],
                                poly.localVertices[3][1],
                                poly.localVertices[3][2],
                                1.0F);
                polyMat.transform(v0);
                polyMat.transform(v1);
                polyMat.transform(v2);
                polyMat.transform(v3);
                float px0 = isBack ? v0.x : -v0.x;
                float pz0 = isBack ? -v0.z : -v0.z;
                float px1 = isBack ? v1.x : -v1.x;
                float pz1 = isBack ? -v1.z : -v1.z;
                float px2 = isBack ? v2.x : -v2.x;
                float pz2 = isBack ? -v2.z : -v2.z;
                float px3 = isBack ? v3.x : -v3.x;
                float pz3 = isBack ? -v3.z : -v3.z;
                float[] p0 = project(px0 - midX, v0.y - midY, pz0 - midZ, rotY, rotX, scale, size);
                float[] p1 = project(px1 - midX, v1.y - midY, pz1 - midZ, rotY, rotX, scale, size);
                float[] p2 = project(px2 - midX, v2.y - midY, pz2 - midZ, rotY, rotX, scale, size);
                float[] p3 = project(px3 - midX, v3.y - midY, pz3 - midZ, rotY, rotX, scale, size);
                float light = 0.95F;
                rasterizeTri(
                        img,
                        zBuf,
                        tex,
                        p0,
                        p1,
                        p2,
                        poly.uvs[0][0],
                        poly.uvs[0][1],
                        poly.uvs[1][0],
                        poly.uvs[1][1],
                        poly.uvs[2][0],
                        poly.uvs[2][1],
                        light,
                        size,
                        false);
                rasterizeTri(
                        img,
                        zBuf,
                        tex,
                        p0,
                        p2,
                        p3,
                        poly.uvs[0][0],
                        poly.uvs[0][1],
                        poly.uvs[2][0],
                        poly.uvs[2][1],
                        poly.uvs[3][0],
                        poly.uvs[3][1],
                        light,
                        size,
                        false);
            }
        }

        for (ModelBone child : bone.childBones) {
            renderBoneTree(
                    img,
                    zBuf,
                    tex,
                    child,
                    boneMat,
                    polyByBone,
                    anims,
                    animTime,
                    isBack,
                    rotY,
                    rotX,
                    scale,
                    size,
                    midX,
                    midY,
                    midZ);
        }
    }

    private static void emitCubeQuads(
            BufferedImage img,
            float[][] zBuf,
            BufferedImage tex,
            float[][] c,
            float[][] uvs,
            boolean flatX,
            boolean flatY,
            boolean flatZ,
            float rotY,
            float rotX,
            float scale,
            int size,
            float midX,
            float midY,
            float midZ) {
        int[][] faces =
                new int[][] {
                    {1, 0, 3, 2},
                    {4, 5, 6, 7},
                    {5, 1, 2, 6},
                    {0, 4, 7, 3},
                    {7, 6, 2, 3},
                    {0, 1, 5, 4}
                };
        boolean[] skipFlat = new boolean[] {flatZ, flatZ, flatX, flatX, flatY, flatY};

        for (int f = 0; f < 6; f++) {
            if (uvs != null && uvs[f] != null && !skipFlat[f]) {
                float[] u = uvs[f];
                boolean down = f == 5;
                float[][] uvc = new float[4][2];
                if (!down) {
                    uvc[0] = new float[] {u[0], u[3]};
                    uvc[1] = new float[] {u[2], u[3]};
                    uvc[2] = new float[] {u[2], u[1]};
                    uvc[3] = new float[] {u[0], u[1]};
                } else {
                    uvc[0] = new float[] {u[0], u[1]};
                    uvc[1] = new float[] {u[2], u[1]};
                    uvc[2] = new float[] {u[2], u[3]};
                    uvc[3] = new float[] {u[0], u[3]};
                }

                float[] p0 =
                        project(
                                c[faces[f][0]][0] - midX,
                                c[faces[f][0]][1] - midY,
                                c[faces[f][0]][2] - midZ,
                                rotY,
                                rotX,
                                scale,
                                size);
                float[] p1 =
                        project(
                                c[faces[f][1]][0] - midX,
                                c[faces[f][1]][1] - midY,
                                c[faces[f][1]][2] - midZ,
                                rotY,
                                rotX,
                                scale,
                                size);
                float[] p2 =
                        project(
                                c[faces[f][2]][0] - midX,
                                c[faces[f][2]][1] - midY,
                                c[faces[f][2]][2] - midZ,
                                rotY,
                                rotX,
                                scale,
                                size);
                float[] p3 =
                        project(
                                c[faces[f][3]][0] - midX,
                                c[faces[f][3]][1] - midY,
                                c[faces[f][3]][2] - midZ,
                                rotY,
                                rotX,
                                scale,
                                size);
                float light = 0.95F;
                rasterizeTri(
                        img, zBuf, tex, p0, p1, p2, uvc[0][0], uvc[0][1], uvc[1][0], uvc[1][1],
                        uvc[2][0], uvc[2][1], light, size, false);
                rasterizeTri(
                        img, zBuf, tex, p0, p2, p3, uvc[0][0], uvc[0][1], uvc[2][0], uvc[2][1],
                        uvc[3][0], uvc[3][1], light, size, false);
            }
        }
    }

    private static void addBox(
            List<PlayerPreviewRenderer.Quad> quads,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            int u0,
            int v0,
            int dx,
            int dy,
            int dz,
            boolean isLayer) {
        float inv = 0.015625F;
        float uTop1 = u0 * inv;
        float vTop1 = (v0 - dz) * inv;
        float uTop2 = (u0 + dx) * inv;
        float vTop2 = v0 * inv;
        float uBot1 = (u0 + dx) * inv;
        float vBot1 = (v0 - dz) * inv;
        float uBot2 = (u0 + 2 * dx) * inv;
        float vBot2 = v0 * inv;
        float uR1 = (u0 - dz) * inv;
        float vR1 = v0 * inv;
        float uR2 = u0 * inv;
        float vR2 = (v0 + dy) * inv;
        float uF1 = u0 * inv;
        float vF1 = v0 * inv;
        float uF2 = (u0 + dx) * inv;
        float vF2 = (v0 + dy) * inv;
        float uL1 = (u0 + dx) * inv;
        float vL1 = v0 * inv;
        float uL2 = (u0 + dx + dz) * inv;
        float vL2 = (v0 + dy) * inv;
        float uB1 = (u0 + dx + dz) * inv;
        float vB1 = v0 * inv;
        float uB2 = (u0 + 2 * dx + dz) * inv;
        float vB2 = (v0 + dy) * inv;
        addQuad(
                quads, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, uF1, vF2, uF2, vF2, uF2, vF1,
                uF1, vF1, 0.0F, 0.0F, 1.0F, isLayer);
        addQuad(
                quads, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, uB1, vB2, uB2, vB2, uB2, vB1,
                uB1, vB1, 0.0F, 0.0F, -1.0F, isLayer);
        addQuad(
                quads, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, uL1, vL2, uL2, vL2, uL2, vL1,
                uL1, vL1, 1.0F, 0.0F, 0.0F, isLayer);
        addQuad(
                quads, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, uR1, vR2, uR2, vR2, uR2, vR1,
                uR1, vR1, -1.0F, 0.0F, 0.0F, isLayer);
        addQuad(
                quads, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, uTop1, vTop2, uTop2, vTop2,
                uTop2, vTop1, uTop1, vTop1, 0.0F, 1.0F, 0.0F, isLayer);
        addQuad(
                quads, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, uBot1, vBot1, uBot2, vBot1,
                uBot2, vBot2, uBot1, vBot2, 0.0F, -1.0F, 0.0F, isLayer);
    }

    private static void addQuad(
            List<PlayerPreviewRenderer.Quad> quads,
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float x3,
            float y3,
            float z3,
            float u0,
            float v0,
            float u1,
            float v1,
            float u2,
            float v2,
            float u3,
            float v3,
            float nx,
            float ny,
            float nz,
            boolean isLayer) {
        PlayerPreviewRenderer.Quad q = new PlayerPreviewRenderer.Quad();
        q.vx = new float[] {x0, x1, x2, x3};
        q.vy = new float[] {y0, y1, y2, y3};
        q.vz = new float[] {z0, z1, z2, z3};
        q.u = new float[] {u0, u1, u2, u3};
        q.v = new float[] {v0, v1, v2, v3};
        q.nx = nx;
        q.ny = ny;
        q.nz = nz;
        q.isLayer = isLayer;
        quads.add(q);
    }

    private static float[] project(
            float x, float y, float z, float rotY, float rotX, float scale, int size) {
        float radY = (float) Math.toRadians(rotY);
        float cosY = (float) Math.cos(radY);
        float sinY = (float) Math.sin(radY);
        float x1 = x * cosY - z * sinY;
        float z1 = x * sinY + z * cosY;
        float radX = (float) Math.toRadians(rotX);
        float cosX = (float) Math.cos(radX);
        float sinX = (float) Math.sin(radX);
        float y2 = y * cosX - z1 * sinX;
        float z2 = y * sinX + z1 * cosX;
        float sx = size * 0.5F + x1 * scale;
        float sy = size * 0.5F - y2 * scale;
        return new float[] {sx, sy, z2};
    }

    private static void rasterizeTri(
            BufferedImage img,
            float[][] zBuf,
            BufferedImage tex,
            float[] p0,
            float[] p1,
            float[] p2,
            float u0,
            float v0,
            float u1,
            float v1,
            float u2,
            float v2,
            float light,
            int size,
            boolean isLayer) {
        int minX = Math.max(0, (int) Math.floor(Math.min(p0[0], Math.min(p1[0], p2[0]))));
        int maxX = Math.min(size - 1, (int) Math.ceil(Math.max(p0[0], Math.max(p1[0], p2[0]))));
        int minY = Math.max(0, (int) Math.floor(Math.min(p0[1], Math.min(p1[1], p2[1]))));
        int maxY = Math.min(size - 1, (int) Math.ceil(Math.max(p0[1], Math.max(p1[1], p2[1]))));
        float denom = (p1[1] - p2[1]) * (p0[0] - p2[0]) + (p2[0] - p1[0]) * (p0[1] - p2[1]);
        if (!(Math.abs(denom) < 1.0E-5F)) {
            int tw = tex.getWidth();
            int th = tex.getHeight();

            for (int y = minY; y <= maxY; y++) {
                for (int x = minX; x <= maxX; x++) {
                    float w0 =
                            ((p1[1] - p2[1]) * (x - p2[0]) + (p2[0] - p1[0]) * (y - p2[1])) / denom;
                    float w1 =
                            ((p2[1] - p0[1]) * (x - p2[0]) + (p0[0] - p2[0]) * (y - p2[1])) / denom;
                    float w2 = 1.0F - w0 - w1;
                    if (w0 >= -0.005F && w1 >= -0.005F && w2 >= -0.005F) {
                        float z = w0 * p0[2] + w1 * p1[2] + w2 * p2[2];
                        if (z > zBuf[y][x]) {
                            float u = w0 * u0 + w1 * u1 + w2 * u2;
                            float v = w0 * v0 + w1 * v1 + w2 * v2;
                            float uu = (u % 1.0F + 1.0F) % 1.0F;
                            float vv = (v % 1.0F + 1.0F) % 1.0F;
                            int tx = (int) (uu * tw);
                            int ty = (int) (vv * th);
                            if (tx >= tw) {
                                tx = tw - 1;
                            }

                            if (ty >= th) {
                                ty = th - 1;
                            }

                            if (tx < 0) {
                                tx = 0;
                            }

                            if (ty < 0) {
                                ty = 0;
                            }

                            int argb = tex.getRGB(tx, ty);
                            int a = argb >> 24 & 0xFF;
                            if (a > 30) {
                                zBuf[y][x] = z;
                                int r = Math.min(255, (int) ((argb >> 16 & 0xFF) * light));
                                int g = Math.min(255, (int) ((argb >> 8 & 0xFF) * light));
                                int b = Math.min(255, (int) ((argb & 0xFF) * light));
                                img.setRGB(x, y, a << 24 | r << 16 | g << 8 | b);
                            }
                        }
                    }
                }
            }
        }
    }

    private static class Quad {
        float[] vx;
        float[] vy;
        float[] vz;
        float[] u;
        float[] v;
        float nx;
        float ny;
        float nz;
        boolean isLayer;
    }
}
