package diadlo.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import diadlo.cosmetic.pulse.loader.PulseCosmeticLoader;
import diadlo.event.EventInit;
import diadlo.event.render.WorldRenderEvent;
import diadlo.utils.render.world.WorldGeometryEmitter;
import diadlo.utils.render.world.WorldRenderLayers;
import diadlo.utils.render.world.WorldRenderer;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class CosmeticWorldRenderer {
    private static final Map<String, Identifier> textureCache = new ConcurrentHashMap<>();
    private static final AtomicInteger COUNTER = new AtomicInteger();
    private static final float SCALE = 0.0625F;

    @EventInit
    public void onWorldRender(WorldRenderEvent event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null && mc.world != null) {
            CosmeticRegistry registry = CosmeticRegistry.getInstance();
            if (registry.isLoaded()) {
                WorldRenderer wr = event.worldRenderer();
                float tickDelta = event.frameDepth();
                PlayerEntity player = mc.player;
                this.renderCosmeticOnPlayer(player, wr, tickDelta);
                wr.flush();
            }
        }
    }

    private void renderCosmeticOnPlayer(PlayerEntity player, WorldRenderer wr, float tickDelta) {
        CosmeticRegistry registry = CosmeticRegistry.getInstance();

        for (CosmeticCategory cat : CosmeticCategory.values()) {
            CosmeticItem item = registry.getSelected(cat);
            if (item != null
                    && item.getCubes() != null
                    && !item.getCubes().isEmpty()
                    && item.getTexture() != null) {
                Identifier texId = getOrUploadTexture(item);
                if (texId != null) {
                    Vec3d pos = player.getLerpedPos(tickDelta);
                    MatrixStack matrixStack = wr.matrixStack();
                    matrixStack.push();
                    matrixStack.translate(pos.x, pos.y, pos.z);
                    float bodyYaw = player.getBodyYaw();
                    matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-bodyYaw));
                    RenderLayer layer = WorldRenderLayers.TEXTURED_QUADS(texId);
                    VertexConsumer consumer = wr.getBuffer(layer);
                    WorldGeometryEmitter emitter =
                            new WorldGeometryEmitter(wr.camera(), matrixStack.peek(), consumer);
                    this.renderCosmeticCubes(item.getCubes(), emitter);
                    matrixStack.pop();
                }
            }
        }
    }

    private void renderCosmeticCubes(List<CosmeticCube> cubes, WorldGeometryEmitter emitter) {
        int white = -1;

        for (CosmeticCube cube : cubes) {
            float x1 = cube.x1 * 0.0625F;
            float y1 = cube.y1 * 0.0625F;
            float z1 = cube.z1 * 0.0625F;
            float x2 = cube.x2 * 0.0625F;
            float y2 = cube.y2 * 0.0625F;
            float z2 = cube.z2 * 0.0625F;
            float[][] uvs = cube.faceUVs;
            if (uvs[0] != null) {
                float[] uv = uvs[0];
                emitter.emitTexturedQuad(
                        new Vec3d(x2, y2, z1),
                        new Vec3d(x1, y2, z1),
                        new Vec3d(x1, y1, z1),
                        new Vec3d(x2, y1, z1),
                        uv[0],
                        uv[1],
                        uv[2],
                        uv[1],
                        uv[2],
                        uv[3],
                        uv[0],
                        uv[3],
                        white);
            }

            if (uvs[1] != null) {
                float[] uv = uvs[1];
                emitter.emitTexturedQuad(
                        new Vec3d(x1, y2, z2),
                        new Vec3d(x2, y2, z2),
                        new Vec3d(x2, y1, z2),
                        new Vec3d(x1, y1, z2),
                        uv[0],
                        uv[1],
                        uv[2],
                        uv[1],
                        uv[2],
                        uv[3],
                        uv[0],
                        uv[3],
                        white);
            }

            if (uvs[2] != null) {
                float[] uv = uvs[2];
                emitter.emitTexturedQuad(
                        new Vec3d(x2, y2, z2),
                        new Vec3d(x2, y2, z1),
                        new Vec3d(x2, y1, z1),
                        new Vec3d(x2, y1, z2),
                        uv[0],
                        uv[1],
                        uv[2],
                        uv[1],
                        uv[2],
                        uv[3],
                        uv[0],
                        uv[3],
                        white);
            }

            if (uvs[3] != null) {
                float[] uv = uvs[3];
                emitter.emitTexturedQuad(
                        new Vec3d(x1, y2, z1),
                        new Vec3d(x1, y2, z2),
                        new Vec3d(x1, y1, z2),
                        new Vec3d(x1, y1, z1),
                        uv[0],
                        uv[1],
                        uv[2],
                        uv[1],
                        uv[2],
                        uv[3],
                        uv[0],
                        uv[3],
                        white);
            }

            if (uvs[4] != null) {
                float[] uv = uvs[4];
                emitter.emitTexturedQuad(
                        new Vec3d(x1, y2, z1),
                        new Vec3d(x2, y2, z1),
                        new Vec3d(x2, y2, z2),
                        new Vec3d(x1, y2, z2),
                        uv[0],
                        uv[1],
                        uv[2],
                        uv[1],
                        uv[2],
                        uv[3],
                        uv[0],
                        uv[3],
                        white);
            }

            if (uvs[5] != null) {
                float[] uv = uvs[5];
                emitter.emitTexturedQuad(
                        new Vec3d(x1, y1, z2),
                        new Vec3d(x2, y1, z2),
                        new Vec3d(x2, y1, z1),
                        new Vec3d(x1, y1, z1),
                        uv[0],
                        uv[1],
                        uv[2],
                        uv[1],
                        uv[2],
                        uv[3],
                        uv[0],
                        uv[3],
                        white);
            }
        }
    }

    public static Identifier getOrUploadTexture(CosmeticItem item) {
        String key = item.getId();
        Identifier existing = textureCache.get(key);
        if (existing != null) {
            return existing;
        } else {
            if (item.getPulseModel() != null) {
                Identifier pulseId =
                        PulseCosmeticLoader.getInstance().getOrUploadTexture(item.getPulseModel());
                if (pulseId != null) {
                    textureCache.put(key, pulseId);
                    return pulseId;
                }
            }

            BufferedImage img = item.getTexture();
            if (img == null) {
                return null;
            } else {
                try {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc == null) {
                        return null;
                    } else {
                        int w = img.getWidth();
                        int h = img.getHeight();
                        NativeImage nativeImage = new NativeImage(w, h, false);

                        for (int y = 0; y < h; y++) {
                            for (int x = 0; x < w; x++) {
                                nativeImage.setColorArgb(x, y, img.getRGB(x, y));
                            }
                        }

                        String safeName =
                                key.toLowerCase()
                                        .replace(" ", "_")
                                        .replace("!", "")
                                        .replace("(", "")
                                        .replace(")", "");
                        Supplier<String> nameSupplier = () -> "cosmetic_" + safeName;
                        NativeImageBackedTexture tex =
                                new NativeImageBackedTexture(nameSupplier, nativeImage);
                        tex.upload();
                        Identifier id =
                                Identifier.of(
                                        "diadlo",
                                        "cosmetic/" + safeName + "_" + COUNTER.incrementAndGet());
                        mc.getTextureManager().registerTexture(id, tex);
                        textureCache.put(key, id);
                        System.out.println(
                                "[Diadlo client] Косметическая текстура загружена: " + key + " -> " + id);
                        return id;
                    }
                } catch (Throwable var12) {
                    System.err.println("[Diadlo client] Ошибка при загрузке текстуры косметики: " + key);
                    var12.printStackTrace();
                    return null;
                }
            }
        }
    }

    public static void clearTextureCache() {
        textureCache.clear();
    }
}
