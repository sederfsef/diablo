package diadlo.cosmetic;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.Identifier;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import diadlo.cosmetic.animation.CosmeticAnimationEngine;
import diadlo.cosmetic.animation.ModelAnimation;
import diadlo.cosmetic.animation.ModelBone;
import diadlo.cosmetic.pulse.loader.PulseCosmeticLoader;
import diadlo.cosmetic.pulse.model.PulseCosmeticModel;
import diadlo.cosmetic.pulse.render.PulseCosmeticRenderer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@Environment(EnvType.CLIENT)
public class CosmeticFeatureRenderer
        extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public CosmeticFeatureRenderer(
            FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    public void render(
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            PlayerEntityRenderState state,
            float limbAngle,
            float limbDistance) {
        var cosmetics = diadlo.module.impl.visuals.Cosmetics.getInstance();
        if (cosmetics == null || !cosmetics.enable) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            boolean isSelf = state.id == mc.player.getId();
            if (!isSelf && state.playerName != null) {
                String name = state.playerName.getString();
                if (name.equals(mc.player.getNameForScoreboard())
                        || name.equals(mc.player.getName().getString())) {
                    isSelf = true;
                }
            }

            if (isSelf) {
                CosmeticRegistry registry = CosmeticRegistry.getInstance();
                if (registry.isLoaded()) {
                    PlayerEntityModel model = (PlayerEntityModel) this.getContextModel();
                    int overlay = OverlayTexture.DEFAULT_UV;
                    float animTime = (float) (System.currentTimeMillis() % 10000000L) / 1000.0F;
                    boolean isGliding = state.glidingTicks > 0.0F || mc.player.isGliding();
                    boolean isSprinting = mc.player.isSprinting();
                    boolean isMoving =
                            state.limbSwingAmplitude > 0.01F
                                    || mc.player.getVelocity().horizontalLength() > 0.01;
                    boolean isSneaking =
                            state.isInPose(EntityPose.CROUCHING) || mc.player.isSneaking();
                    float verticalVel = (float) mc.player.getVelocity().y;

                    for (CosmeticCategory cat : CosmeticCategory.values()) {
                        CosmeticItem item = registry.getSelected(cat);
                        if (item != null) {
                            if (item.getPulseModel() != null) {
                                PulseCosmeticModel pModel = item.getPulseModel();
                                Identifier pTexId = pModel.getTextureId();
                                if (pTexId == null) {
                                    pTexId =
                                            PulseCosmeticLoader.getInstance()
                                                    .getOrUploadTexture(pModel);
                                }

                                if (pTexId != null) {
                                    RenderLayer pulseLayer =
                                            RenderLayers.entityCutoutNoCull(pTexId);
                                    queue.submitCustom(
                                            matrices,
                                            pulseLayer,
                                            (entryStack, consumer) -> {
                                                MatrixStack localMatrices = new MatrixStack();
                                                localMatrices.multiplyPositionMatrix(
                                                        entryStack.getPositionMatrix());
                                                localMatrices
                                                        .peek()
                                                        .getNormalMatrix()
                                                        .set(entryStack.getNormalMatrix());
                                                PulseCosmeticRenderer.getInstance()
                                                        .renderCosmetic(
                                                                pModel,
                                                                localMatrices,
                                                                consumer,
                                                                light,
                                                                overlay,
                                                                model);
                                            });
                                    continue;
                                }
                            }

                            boolean hasCubes =
                                    item.getCubes() != null && !item.getCubes().isEmpty();
                            boolean hasPolys =
                                    item.getPolygons() != null && !item.getPolygons().isEmpty();
                            if (hasCubes || hasPolys) {
                                Identifier textureId =
                                        CosmeticWorldRenderer.getOrUploadTexture(item);
                                if (textureId != null) {
                                    RenderLayer layer = RenderLayers.entityCutoutNoCull(textureId);
                                    List<ModelAnimation> activeAnims =
                                            CosmeticAnimationEngine.selectAnimations(
                                                    item,
                                                    isGliding,
                                                    isSprinting,
                                                    isMoving,
                                                    isSneaking,
                                                    verticalVel);
                                    int lightVal = light;
                                    int overlayVal = overlay;
                                    float curAnimTime = animTime;
                                    CosmeticCategory curCat = cat;
                                    CosmeticItem curItem = item;
                                    List<ModelAnimation> curAnims = activeAnims;
                                    if (hasCubes) {
                                        Map<String, List<CosmeticCube>> cubesByBone =
                                                new HashMap<>();

                                        for (CosmeticCube cube : item.getCubes()) {
                                            String vanillaBone =
                                                    resolveVanillaBone(
                                                            cube.boneUuid,
                                                            cube.boneName,
                                                            item,
                                                            cat);
                                            cubesByBone
                                                    .computeIfAbsent(
                                                            vanillaBone, k -> new ArrayList<>())
                                                    .add(cube);
                                        }

                                        for (Entry<String, List<CosmeticCube>> entry :
                                                cubesByBone.entrySet()) {
                                            String vBone = entry.getKey();
                                            List<CosmeticCube> groupCubes = entry.getValue();
                                            matrices.push();
                                            applyVanillaTransform(model, vBone, curCat, matrices);
                                            queue.submitCustom(
                                                    matrices,
                                                    layer,
                                                    (entryStack, consumer) ->
                                                            renderCubes(
                                                                    entryStack,
                                                                    consumer,
                                                                    groupCubes,
                                                                    curItem,
                                                                    curAnims,
                                                                    curAnimTime,
                                                                    curCat,
                                                                    isGliding,
                                                                    isSprinting,
                                                                    isMoving,
                                                                    lightVal,
                                                                    overlayVal));
                                            matrices.pop();
                                        }
                                    } else if (hasPolys) {
                                        Map<String, List<CosmeticPolygon>> polysByBone =
                                                new HashMap<>();

                                        for (CosmeticPolygon poly : item.getPolygons()) {
                                            String vanillaBone =
                                                    resolveVanillaBone(
                                                            poly.boneUuid,
                                                            poly.boneName,
                                                            item,
                                                            cat);
                                            polysByBone
                                                    .computeIfAbsent(
                                                            vanillaBone, k -> new ArrayList<>())
                                                    .add(poly);
                                        }

                                        for (Entry<String, List<CosmeticPolygon>> entry :
                                                polysByBone.entrySet()) {
                                            String vBone = entry.getKey();
                                            List<CosmeticPolygon> groupPolys = entry.getValue();
                                            matrices.push();
                                            applyVanillaTransform(model, vBone, curCat, matrices);
                                            queue.submitCustom(
                                                    matrices,
                                                    layer,
                                                    (entryStack, consumer) ->
                                                            renderPolygons(
                                                                    entryStack,
                                                                    consumer,
                                                                    groupPolys,
                                                                    curItem,
                                                                    curAnims,
                                                                    curAnimTime,
                                                                    curCat,
                                                                    isGliding,
                                                                    isSprinting,
                                                                    isMoving,
                                                                    lightVal,
                                                                    overlayVal));
                                            matrices.pop();
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static String resolveVanillaBone(
            String boneUuid, String boneName, CosmeticItem item, CosmeticCategory cat) {
        if (cat == CosmeticCategory.HEAD) {
            return "Head";
        } else {
            ModelBone bone = null;
            if (boneUuid != null) {
                bone = item.getBone(boneUuid);
            }

            if (bone == null && boneName != null) {
                bone = item.getBone(boneName);
            }

            for (; bone != null; bone = bone.parent) {
                String name = bone.name;
                if (name != null) {
                    if ("Head".equalsIgnoreCase(name)
                            || "Head2".equalsIgnoreCase(name)
                            || "LeftHorn".equalsIgnoreCase(name)
                            || "RightHorn".equalsIgnoreCase(name)) {
                        return "Head";
                    }

                    if ("RightArm".equalsIgnoreCase(name)) {
                        return "RightArm";
                    }

                    if ("LeftArm".equalsIgnoreCase(name)) {
                        return "LeftArm";
                    }

                    if ("RightLeg".equalsIgnoreCase(name)) {
                        return "RightLeg";
                    }

                    if ("LeftLeg".equalsIgnoreCase(name)) {
                        return "LeftLeg";
                    }

                    if ("Body".equalsIgnoreCase(name) || "Wings".equalsIgnoreCase(name)) {
                        return "Body";
                    }
                }
            }

            String p = item.getParentBone();
            return p != null && !p.isEmpty() ? p : "Body";
        }
    }

    private static void applyVanillaTransform(
            PlayerEntityModel model,
            String vanillaBone,
            CosmeticCategory category,
            MatrixStack matrices) {
        if (category != CosmeticCategory.PETS) {
            if ("Head".equalsIgnoreCase(vanillaBone)) {
                model.head.applyTransform(matrices);
            } else if ("RightArm".equalsIgnoreCase(vanillaBone)) {
                model.rightArm.applyTransform(matrices);
            } else if ("LeftArm".equalsIgnoreCase(vanillaBone)) {
                model.leftArm.applyTransform(matrices);
            } else if ("RightLeg".equalsIgnoreCase(vanillaBone)) {
                model.rightLeg.applyTransform(matrices);
            } else if ("LeftLeg".equalsIgnoreCase(vanillaBone)) {
                model.leftLeg.applyTransform(matrices);
            } else {
                model.body.applyTransform(matrices);
            }
        }
    }

    private static void renderPolygons(
            net.minecraft.client.util.math.MatrixStack.Entry entry,
            VertexConsumer consumer,
            List<CosmeticPolygon> polygons,
            CosmeticItem item,
            List<ModelAnimation> activeAnims,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving,
            int light,
            int overlay) {
        Matrix4f posMat = entry.getPositionMatrix();
        Vector3f normVec = new Vector3f();

        for (CosmeticPolygon poly : polygons) {
            float[][] v =
                    CosmeticAnimationEngine.transformPolygonVertices(
                            poly,
                            item,
                            activeAnims,
                            animTime,
                            category,
                            isGliding,
                            isSprinting,
                            isMoving);
            float[][] uvs = poly.uvs;
            int count = v.length;
            if (count == 4) {
                emitFaceQuad(
                        posMat, entry, consumer, v[0], v[1], v[2], v[3], uvs[0], uvs[1], uvs[2],
                        uvs[3], light, overlay, normVec);
            } else if (count == 3) {
                emitFaceQuad(
                        posMat, entry, consumer, v[0], v[1], v[2], v[2], uvs[0], uvs[1], uvs[2],
                        uvs[2], light, overlay, normVec);
            }
        }
    }

    private static void renderCubes(
            net.minecraft.client.util.math.MatrixStack.Entry entry,
            VertexConsumer consumer,
            List<CosmeticCube> cubes,
            CosmeticItem item,
            List<ModelAnimation> activeAnims,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving,
            int light,
            int overlay) {
        Matrix4f posMat = entry.getPositionMatrix();
        Vector3f normVec = new Vector3f();

        for (CosmeticCube cube : cubes) {
            float[][] v =
                    CosmeticAnimationEngine.transformCubeVertices(
                            cube,
                            item,
                            activeAnims,
                            animTime,
                            category,
                            isGliding,
                            isSprinting,
                            isMoving);
            float[][] uvs = cube.faceUVs;
            boolean flatX = Math.abs(cube.x2 - cube.x1) < 1.0E-4F;
            boolean flatY = Math.abs(cube.y2 - cube.y1) < 1.0E-4F;
            boolean flatZ = Math.abs(cube.z2 - cube.z1) < 1.0E-4F;
            if (uvs[0] != null) {
                emitFaceQuad(
                        posMat, entry, consumer, v[2], v[3], v[0], v[1], uvs[0], light, overlay,
                        normVec);
            }

            if (uvs[1] != null && !flatZ) {
                emitFaceQuad(
                        posMat, entry, consumer, v[7], v[6], v[5], v[4], uvs[1], light, overlay,
                        normVec);
            }

            if (uvs[2] != null && !flatX) {
                emitFaceQuad(
                        posMat, entry, consumer, v[6], v[2], v[1], v[5], uvs[2], light, overlay,
                        normVec);
            }

            if (uvs[3] != null && !flatX) {
                emitFaceQuad(
                        posMat, entry, consumer, v[3], v[7], v[4], v[0], uvs[3], light, overlay,
                        normVec);
            }

            if (uvs[4] != null) {
                emitFaceQuad(
                        posMat, entry, consumer, v[3], v[2], v[6], v[7], uvs[4], light, overlay,
                        normVec);
            }

            if (uvs[5] != null && !flatY) {
                emitFaceQuad(
                        posMat, entry, consumer, v[4], v[5], v[1], v[0], uvs[5], light, overlay,
                        normVec);
            }
        }
    }

    private static void emitFaceQuad(
            Matrix4f posMat,
            net.minecraft.client.util.math.MatrixStack.Entry entry,
            VertexConsumer consumer,
            float[] p0,
            float[] p1,
            float[] p2,
            float[] p3,
            float[] uv,
            int light,
            int overlay,
            Vector3f normVec) {
        emitFaceQuad(
                posMat,
                entry,
                consumer,
                p0,
                p1,
                p2,
                p3,
                new float[] {uv[0], uv[1]},
                new float[] {uv[2], uv[1]},
                new float[] {uv[2], uv[3]},
                new float[] {uv[0], uv[3]},
                light,
                overlay,
                normVec);
    }

    private static void emitFaceQuad(
            Matrix4f posMat,
            net.minecraft.client.util.math.MatrixStack.Entry entry,
            VertexConsumer consumer,
            float[] p0,
            float[] p1,
            float[] p2,
            float[] p3,
            float[] uv0,
            float[] uv1,
            float[] uv2,
            float[] uv3,
            int light,
            int overlay,
            Vector3f normVec) {
        float ax = p1[0] - p0[0];
        float ay = p1[1] - p0[1];
        float az = p1[2] - p0[2];
        float bx = p2[0] - p0[0];
        float by = p2[1] - p0[1];
        float bz = p2[2] - p0[2];
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-4F) {
            nx /= len;
            ny /= len;
            nz /= len;
        } else {
            nx = 0.0F;
            ny = -1.0F;
            nz = 0.0F;
        }

        entry.transformNormal(nx, ny, nz, normVec);
        emitVertex(
                posMat, consumer, p0[0], p0[1], p0[2], uv0[0], uv0[1], normVec.x, normVec.y,
                normVec.z, light, overlay);
        emitVertex(
                posMat, consumer, p1[0], p1[1], p1[2], uv1[0], uv1[1], normVec.x, normVec.y,
                normVec.z, light, overlay);
        emitVertex(
                posMat, consumer, p2[0], p2[1], p2[2], uv2[0], uv2[1], normVec.x, normVec.y,
                normVec.z, light, overlay);
        emitVertex(
                posMat, consumer, p3[0], p3[1], p3[2], uv3[0], uv3[1], normVec.x, normVec.y,
                normVec.z, light, overlay);
    }

    private static void emitVertex(
            Matrix4f posMat,
            VertexConsumer consumer,
            float x,
            float y,
            float z,
            float u,
            float v,
            float nx,
            float ny,
            float nz,
            int light,
            int overlay) {
        Vector3f pos = new Vector3f(x, y, z);
        posMat.transformPosition(pos);
        consumer.vertex(pos.x, pos.y, pos.z, -1, u, v, overlay, light, nx, ny, nz);
    }
}
