package diadlo.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import diadlo.module.impl.visuals.ItemReplacer;
import diadlo.renderengine.render.Renderer2D;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import javax.imageio.ImageIO;

@Environment(EnvType.CLIENT)
public class SwordPreviewRenderer {
    private static final Map<ItemReplacer.SwordVariant, Integer> previewTexCache =
            new ConcurrentHashMap<>();
    private static final Map<ItemReplacer.SwordVariant, BufferedImage> pendingImages =
            new ConcurrentHashMap<>();
    private static final Set<ItemReplacer.SwordVariant> loadingSet =
            Collections.synchronizedSet(new HashSet<>());
    private static final AtomicInteger COUNTER = new AtomicInteger();
    private static final ExecutorService PREVIEW_EXECUTOR =
            Executors.newFixedThreadPool(
                    4,
                    r -> {
                        Thread t = new Thread(r, "SwordPreview-Worker");
                        t.setDaemon(true);
                        return t;
                    });

    public static int getPreviewTexture(ItemReplacer.SwordVariant variant) {
        if (variant == null) {
            return 0;
        } else {
            Integer cached = previewTexCache.get(variant);
            if (cached != null && cached > 0) {
                return cached;
            } else {
                BufferedImage readyImage = pendingImages.remove(variant);
                if (readyImage != null) {
                    int texId = uploadImage(readyImage);
                    if (texId > 0) {
                        previewTexCache.put(variant, texId);
                        return texId;
                    }
                }

                if (!loadingSet.contains(variant) && (cached == null || cached == 0)) {
                    loadingSet.add(variant);
                    PREVIEW_EXECUTOR.submit(
                            () -> {
                                try {
                                    BufferedImage img = generatePreviewImage(variant);
                                    if (img != null) {
                                        pendingImages.put(variant, img);
                                    }
                                } catch (Throwable var5) {
                                    var5.printStackTrace();
                                } finally {
                                    loadingSet.remove(variant);
                                }
                            });
                }

                return 0;
            }
        }
    }

    public static void renderPreview(
            Renderer2D r,
            ItemReplacer.SwordVariant variant,
            float x,
            float y,
            float size,
            float anim) {
        if (variant != null) {
            int texId = getPreviewTexture(variant);
            if (texId > 0) {
                r.drawImage(texId, x, y, size, size, -1, false, 0.0F);
            }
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

            String name = "swordpreview_" + COUNTER.incrementAndGet();
            Supplier<String> nameSupplier = () -> name;
            NativeImageBackedTexture tex = new NativeImageBackedTexture(nameSupplier, nativeImage);
            tex.upload();
            Identifier id = Identifier.of("diadlo", "swordpreview/" + name);
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
            return tex.getGlTexture() instanceof GlTexture glTex ? glTex.getGlId() : 0;
        }
    }

    private static BufferedImage generatePreviewImage(ItemReplacer.SwordVariant variant) {
        String modelPath =
                "assets/diadlo/item_replacer/sword/models/" + variant.modelName + ".json";

        JsonObject root;
        try {
            label202:
            {
                Object textureMap;
                try (InputStream in =
                        ItemReplacer.class.getClassLoader().getResourceAsStream(modelPath)) {
                    if (in != null) {
                        root =
                                JsonParser.parseReader(
                                                new InputStreamReader(in, StandardCharsets.UTF_8))
                                        .getAsJsonObject();
                        break label202;
                    }

                    textureMap = null;
                }

                return (BufferedImage) textureMap;
            }
        } catch (Exception var47) {
            return null;
        }

        JsonObject texturesObj = root.getAsJsonObject("textures");
        if (texturesObj == null) {
            return null;
        } else {
            Map<String, BufferedImage> textureMap = new HashMap<>();
            Map<String, String> texturePathMap = new HashMap<>();

            for (Entry<String, JsonElement> entry : texturesObj.entrySet()) {
                String key = entry.getKey();
                String rawPath = entry.getValue().getAsString();
                String path =
                        rawPath.contains("/")
                                ? rawPath.substring(rawPath.lastIndexOf(47) + 1)
                                : rawPath;
                path = path.toLowerCase().replace(" ", "_");
                texturePathMap.put(key, path);
                texturePathMap.put("#" + key, path);
                String texResPath = "assets/diadlo/item_replacer/sword/textures/" + path + ".png";

                try (InputStream tin =
                        ItemReplacer.class.getClassLoader().getResourceAsStream(texResPath)) {
                    if (tin != null) {
                        BufferedImage bi = ImageIO.read(tin);
                        if (bi != null) {
                            textureMap.put(key, bi);
                            textureMap.put("#" + key, bi);
                        }
                    }
                } catch (Exception var45) {
                }
            }

            if (textureMap.isEmpty()) {
                return null;
            } else {
                BufferedImage primaryTex = textureMap.get("0");
                if (primaryTex == null && textureMap.containsKey("1")) {
                    primaryTex = textureMap.get("1");
                }

                if (primaryTex == null) {
                    primaryTex = textureMap.values().iterator().next();
                }

                JsonArray elements = root.getAsJsonArray("elements");
                if (elements == null) {
                    return null;
                } else {
                    List<SwordPreviewRenderer.Quad> quads = new ArrayList<>();
                    float PIXEL = 0.0625F;

                    for (JsonElement el : elements) {
                        JsonObject obj = el.getAsJsonObject();
                        JsonArray from = obj.getAsJsonArray("from");
                        JsonArray to = obj.getAsJsonArray("to");
                        if (from != null && to != null) {
                            float fx1 = from.get(0).getAsFloat();
                            float fy1 = from.get(1).getAsFloat();
                            float fz1 = from.get(2).getAsFloat();
                            float fx2 = to.get(0).getAsFloat();
                            float fy2 = to.get(1).getAsFloat();
                            float fz2 = to.get(2).getAsFloat();
                            float dx = Math.abs(fx2 - fx1);
                            float dy = Math.abs(fy2 - fy1);
                            float dz = Math.abs(fz2 - fz1);
                            if (!(dx < 0.02F) && !(dy < 0.02F) && !(dz < 0.02F)) {
                                JsonObject faces = obj.getAsJsonObject("faces");
                                if (faces != null) {
                                    float x1 = fx1 * PIXEL;
                                    float y1 = fy1 * PIXEL;
                                    float z1 = fz1 * PIXEL;
                                    float x2 = fx2 * PIXEL;
                                    float y2 = fy2 * PIXEL;
                                    float z2 = fz2 * PIXEL;
                                    float rotOrigX = 0.0F;
                                    float rotOrigY = 0.0F;
                                    float rotOrigZ = 0.0F;
                                    float rotSin = 0.0F;
                                    float rotCos = 1.0F;
                                    int rotAxis = 0;
                                    if (obj.has("rotation")) {
                                        JsonObject rot = obj.getAsJsonObject("rotation");
                                        JsonArray origin = rot.getAsJsonArray("origin");
                                        if (origin != null) {
                                            rotOrigX = origin.get(0).getAsFloat() * PIXEL;
                                            rotOrigY = origin.get(1).getAsFloat() * PIXEL;
                                            rotOrigZ = origin.get(2).getAsFloat() * PIXEL;
                                        }

                                        String axis = rot.get("axis").getAsString().toLowerCase();
                                        float angle = rot.get("angle").getAsFloat();
                                        float rad = (float) Math.toRadians(angle);
                                        rotSin = (float) Math.sin(rad);
                                        rotCos = (float) Math.cos(rad);
                                        if ("x".equals(axis)) {
                                            rotAxis = 1;
                                        } else if ("y".equals(axis)) {
                                            rotAxis = 2;
                                        } else if ("z".equals(axis)) {
                                            rotAxis = 3;
                                        }
                                    }

                                    addFace(
                                            quads,
                                            faces,
                                            "north",
                                            x2,
                                            y1,
                                            z1,
                                            x1,
                                            y1,
                                            z1,
                                            x1,
                                            y2,
                                            z1,
                                            x2,
                                            y2,
                                            z1,
                                            0.0F,
                                            0.0F,
                                            -1.0F,
                                            rotAxis,
                                            rotOrigX,
                                            rotOrigY,
                                            rotOrigZ,
                                            rotSin,
                                            rotCos,
                                            textureMap,
                                            primaryTex);
                                    addFace(
                                            quads,
                                            faces,
                                            "south",
                                            x1,
                                            y1,
                                            z2,
                                            x2,
                                            y1,
                                            z2,
                                            x2,
                                            y2,
                                            z2,
                                            x1,
                                            y2,
                                            z2,
                                            0.0F,
                                            0.0F,
                                            1.0F,
                                            rotAxis,
                                            rotOrigX,
                                            rotOrigY,
                                            rotOrigZ,
                                            rotSin,
                                            rotCos,
                                            textureMap,
                                            primaryTex);
                                    addFace(
                                            quads,
                                            faces,
                                            "east",
                                            x2,
                                            y1,
                                            z2,
                                            x2,
                                            y1,
                                            z1,
                                            x2,
                                            y2,
                                            z1,
                                            x2,
                                            y2,
                                            z2,
                                            1.0F,
                                            0.0F,
                                            0.0F,
                                            rotAxis,
                                            rotOrigX,
                                            rotOrigY,
                                            rotOrigZ,
                                            rotSin,
                                            rotCos,
                                            textureMap,
                                            primaryTex);
                                    addFace(
                                            quads,
                                            faces,
                                            "west",
                                            x1,
                                            y1,
                                            z1,
                                            x1,
                                            y1,
                                            z2,
                                            x2,
                                            y2,
                                            z2,
                                            x1,
                                            y2,
                                            z1,
                                            -1.0F,
                                            0.0F,
                                            0.0F,
                                            rotAxis,
                                            rotOrigX,
                                            rotOrigY,
                                            rotOrigZ,
                                            rotSin,
                                            rotCos,
                                            textureMap,
                                            primaryTex);
                                    addFace(
                                            quads,
                                            faces,
                                            "up",
                                            x1,
                                            y2,
                                            z1,
                                            x1,
                                            y2,
                                            z2,
                                            x2,
                                            y2,
                                            z2,
                                            x2,
                                            y2,
                                            z1,
                                            0.0F,
                                            1.0F,
                                            0.0F,
                                            rotAxis,
                                            rotOrigX,
                                            rotOrigY,
                                            rotOrigZ,
                                            rotSin,
                                            rotCos,
                                            textureMap,
                                            primaryTex);
                                    addFace(
                                            quads,
                                            faces,
                                            "down",
                                            x1,
                                            y1,
                                            z2,
                                            x1,
                                            y1,
                                            z1,
                                            x2,
                                            y1,
                                            z1,
                                            x2,
                                            y1,
                                            z2,
                                            0.0F,
                                            -1.0F,
                                            0.0F,
                                            rotAxis,
                                            rotOrigX,
                                            rotOrigY,
                                            rotOrigZ,
                                            rotSin,
                                            rotCos,
                                            textureMap,
                                            primaryTex);
                                }
                            }
                        }
                    }

                    if (quads.isEmpty()) {
                        return null;
                    } else {
                        float minX = Float.MAX_VALUE;
                        float minY = Float.MAX_VALUE;
                        float minZ = Float.MAX_VALUE;
                        float maxX = -Float.MAX_VALUE;
                        float maxY = -Float.MAX_VALUE;
                        float maxZ = -Float.MAX_VALUE;

                        for (SwordPreviewRenderer.Quad q : quads) {
                            for (int i = 0; i < 4; i++) {
                                minX = Math.min(minX, q.vx[i]);
                                maxX = Math.max(maxX, q.vx[i]);
                                minY = Math.min(minY, q.vy[i]);
                                maxY = Math.max(maxY, q.vy[i]);
                                minZ = Math.min(minZ, q.vz[i]);
                                maxZ = Math.max(maxZ, q.vz[i]);
                            }
                        }

                        float midX = (minX + maxX) / 2.0F;
                        float midY = (minY + maxY) / 2.0F;
                        float midZ = (minZ + maxZ) / 2.0F;
                        float spanX = Math.max(0.01F, maxX - minX);
                        float spanY = Math.max(0.01F, maxY - minY);
                        float spanZ = Math.max(0.01F, maxZ - minZ);
                        float maxSpan = Math.max(spanX, Math.max(spanY, spanZ));
                        int size = 128;
                        float scale = size * 0.88F / maxSpan;
                        float angleZ = -45.0F;
                        if (spanX > spanY * 1.3F) {
                            angleZ = 45.0F;
                        }

                        BufferedImage preview = new BufferedImage(size, size, 2);
                        float[][] zBuf = new float[size][size];

                        for (int row = 0; row < size; row++) {
                            Arrays.fill(zBuf[row], -9999.0F);
                        }

                        for (SwordPreviewRenderer.Quad q : quads) {
                            if (q.texImg != null) {
                                float[] p0 =
                                        project(
                                                q.vx[0] - midX,
                                                q.vy[0] - midY,
                                                q.vz[0] - midZ,
                                                angleZ,
                                                scale,
                                                size);
                                float[] p1 =
                                        project(
                                                q.vx[1] - midX,
                                                q.vy[1] - midY,
                                                q.vz[1] - midZ,
                                                angleZ,
                                                scale,
                                                size);
                                float[] p2 =
                                        project(
                                                q.vx[2] - midX,
                                                q.vy[2] - midY,
                                                q.vz[2] - midZ,
                                                angleZ,
                                                scale,
                                                size);
                                float[] p3 =
                                        project(
                                                q.vx[3] - midX,
                                                q.vy[3] - midY,
                                                q.vz[3] - midZ,
                                                angleZ,
                                                scale,
                                                size);
                                float light =
                                        Math.max(
                                                0.48F,
                                                0.72F
                                                        + 0.28F
                                                                * (q.nx * 0.35F
                                                                        + q.ny * 0.7F
                                                                        - q.nz * 0.45F));
                                rasterizeTri(
                                        preview, zBuf, q.texImg, p0, p1, p2, q.u[0], q.v[0], q.u[1],
                                        q.v[1], q.u[2], q.v[2], light, size);
                                rasterizeTri(
                                        preview, zBuf, q.texImg, p0, p2, p3, q.u[0], q.v[0], q.u[2],
                                        q.v[2], q.u[3], q.v[3], light, size);
                            }
                        }

                        return preview;
                    }
                }
            }
        }
    }

    private static void addFace(
            List<SwordPreviewRenderer.Quad> quads,
            JsonObject faces,
            String faceName,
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
            float nx,
            float ny,
            float nz,
            int rotAxis,
            float ox,
            float oy,
            float oz,
            float sin,
            float cos,
            Map<String, BufferedImage> textureMap,
            BufferedImage defaultTex) {
        if (faces.has(faceName)) {
            JsonObject f = faces.getAsJsonObject(faceName);
            JsonArray uv = f.getAsJsonArray("uv");
            if (uv != null && uv.size() >= 4) {
                float u1 = uv.get(0).getAsFloat() / 16.0F;
                float v1 = uv.get(1).getAsFloat() / 16.0F;
                float u2 = uv.get(2).getAsFloat() / 16.0F;
                float v2 = uv.get(3).getAsFloat() / 16.0F;
                BufferedImage texImg = defaultTex;
                if (f.has("texture")) {
                    String tKey = f.get("texture").getAsString();
                    if (textureMap.containsKey(tKey)) {
                        texImg = textureMap.get(tKey);
                    }
                }

                float[] v0 = rotVert(x0, y0, z0, rotAxis, ox, oy, oz, sin, cos);
                float[] v1_ = rotVert(x1, y1, z1, rotAxis, ox, oy, oz, sin, cos);
                float[] v2_ = rotVert(x2, y2, z2, rotAxis, ox, oy, oz, sin, cos);
                float[] v3_ = rotVert(x3, y3, z3, rotAxis, ox, oy, oz, sin, cos);
                float[] uArr = new float[] {u1, u2, u2, u1};
                float[] vArr = new float[] {v2, v2, v1, v1};
                if (!"north".equals(faceName)
                        && !"south".equals(faceName)
                        && !"east".equals(faceName)
                        && !"west".equals(faceName)) {
                    uArr = new float[] {u1, u1, u2, u2};
                    vArr = new float[] {v1, v2, v2, v1};
                }

                SwordPreviewRenderer.Quad q = new SwordPreviewRenderer.Quad();
                q.vx = new float[] {v0[0], v1_[0], v2_[0], v3_[0]};
                q.vy = new float[] {v0[1], v1_[1], v2_[1], v3_[1]};
                q.vz = new float[] {v0[2], v1_[2], v2_[2], v3_[2]};
                q.u = uArr;
                q.v = vArr;
                q.nx = nx;
                q.ny = ny;
                q.nz = nz;
                q.texImg = texImg;
                quads.add(q);
            }
        }
    }

    private static float[] rotVert(
            float x,
            float y,
            float z,
            int axis,
            float ox,
            float oy,
            float oz,
            float sin,
            float cos) {
        if (axis == 0) {
            return new float[] {x, y, z};
        } else {
            float dx = x - ox;
            float dy = y - oy;
            float dz = z - oz;
            if (axis == 1) {
                y = oy + dy * cos - dz * sin;
                z = oz + dy * sin + dz * cos;
            } else if (axis == 2) {
                x = ox + dx * cos + dz * sin;
                z = oz - dx * sin + dz * cos;
            } else if (axis == 3) {
                x = ox + dx * cos - dy * sin;
                y = oy + dx * sin + dy * cos;
            }

            return new float[] {x, y, z};
        }
    }

    private static float[] project(float x, float y, float z, float angleZ, float scale, int size) {
        float radZ = (float) Math.toRadians(angleZ);
        float cosZ = (float) Math.cos(radZ);
        float sinZ = (float) Math.sin(radZ);
        float xz = x * cosZ - y * sinZ;
        float yz = x * sinZ + y * cosZ;
        float radY = (float) Math.toRadians(30.0);
        float cosY = (float) Math.cos(radY);
        float sinY = (float) Math.sin(radY);
        float xy = xz * cosY + z * sinY;
        float zy = -xz * sinY + z * cosY;
        float radX = (float) Math.toRadians(-18.0);
        float cosX = (float) Math.cos(radX);
        float sinX = (float) Math.sin(radX);
        float fy = yz * cosX - zy * sinX;
        float fz = yz * sinX + zy * cosX;
        float sx = size * 0.5F + xy * scale;
        float sy = size * 0.5F - fy * scale;
        return new float[] {sx, sy, fz};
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
            int size) {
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
                    if (w0 >= -0.01F && w1 >= -0.01F && w2 >= -0.01F) {
                        float z = w0 * p0[2] + w1 * p1[2] + w2 * p2[2];
                        if (z > zBuf[y][x]) {
                            float u = w0 * u0 + w1 * u1 + w2 * u2;
                            float v = w0 * v0 + w1 * v1 + w2 * v2;
                            int tx = Math.min(tw - 1, Math.max(0, (int) (u * tw)));
                            int ty = Math.min(th - 1, Math.max(0, (int) (v * th)));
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

    static {
        PREVIEW_EXECUTOR.submit(
                () -> {
                    for (ItemReplacer.SwordVariant variant : ItemReplacer.SWORD_VARIANTS) {
                        try {
                            if (!pendingImages.containsKey(variant)
                                    && !previewTexCache.containsKey(variant)) {
                                BufferedImage img = generatePreviewImage(variant);
                                if (img != null) {
                                    pendingImages.put(variant, img);
                                }
                            }
                        } catch (Throwable var5) {
                        }
                    }
                });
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
        BufferedImage texImg;
    }
}
