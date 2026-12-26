package diadlo.cosmetic.pulse.geckolib;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import diadlo.cosmetic.pulse.geo.GeoBone;
import diadlo.cosmetic.pulse.geo.GeoCube;
import diadlo.cosmetic.pulse.geo.GeoModel;
import diadlo.cosmetic.pulse.geo.GeoQuad;
import diadlo.cosmetic.pulse.geo.GeoVertex;
import diadlo.cosmetic.pulse.model.PulseCosmeticModel;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public class GeckolibCosmeticRenderer {
    private static GeckolibCosmeticRenderer instance;
    private final Map<Integer, GeoModel> modelCache = new ConcurrentHashMap<>();
    private final Map<Integer, Map<String, GeckolibCosmeticRenderer.CosmeticAnimationData>>
            allAnimationsCache = new ConcurrentHashMap<>();
    private final Map<Integer, String> activeAnimationName = new ConcurrentHashMap<>();
    private final Set<Integer> noAnimationSet = ConcurrentHashMap.newKeySet();
    private final Map<Integer, Long> animationStartTime = new ConcurrentHashMap<>();
    private final Map<Integer, Map<String, float[]>> initialBoneTransforms =
            new ConcurrentHashMap<>();
    private final GeckolibModelParser modelParser = new GeckolibModelParser();

    public static GeckolibCosmeticRenderer getInstance() {
        if (instance == null) {
            instance = new GeckolibCosmeticRenderer();
        }

        return instance;
    }

    public void renderCosmetic(
            PulseCosmeticModel cosmetic,
            MatrixStack matrices,
            VertexConsumer vertexConsumer,
            int light) {
        this.renderCosmetic(cosmetic, matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV);
    }

    public void renderCosmetic(
            PulseCosmeticModel cosmetic,
            MatrixStack matrices,
            VertexConsumer vertexConsumer,
            int light,
            int overlay) {
        if (cosmetic != null && vertexConsumer != null) {
            GeoModel geoModel = this.getOrParseModel(cosmetic);
            if (geoModel != null) {
                GeckolibCosmeticRenderer.CosmeticAnimationData animationData =
                        this.getOrParseAnimation(cosmetic);
                if (animationData != null) {
                    this.applyAnimations(geoModel, animationData, cosmetic.getId());
                }

                int effectiveOverlay = overlay != 0 ? overlay : OverlayTexture.DEFAULT_UV;

                for (GeoBone bone : geoModel.topLevelBones) {
                    this.renderBone(
                            bone,
                            matrices,
                            vertexConsumer,
                            light,
                            effectiveOverlay,
                            1.0F,
                            1.0F,
                            1.0F,
                            1.0F);
                }
            }
        }
    }

    public GeoModel getOrParseModel(PulseCosmeticModel cosmetic) {
        int id = cosmetic.getId();
        if (this.modelCache.containsKey(id)) {
            return this.modelCache.get(id);
        } else {
            GeoModel model = this.modelParser.parseModel(cosmetic);
            if (model != null) {
                this.modelCache.put(id, model);
                this.saveInitialBoneTransforms(id, model);
            }

            return model;
        }
    }

    public void applyAnimationsForPreview(PulseCosmeticModel cosmetic) {
        GeoModel geoModel = this.getOrParseModel(cosmetic);
        if (geoModel != null) {
            GeckolibCosmeticRenderer.CosmeticAnimationData animationData =
                    this.getOrParseAnimation(cosmetic);
            if (animationData != null) {
                this.applyAnimations(geoModel, animationData, cosmetic.getId());
            }
        }
    }

    private void saveInitialBoneTransforms(int id, GeoModel model) {
        HashMap<String, float[]> map = new HashMap<>();

        for (GeoBone bone : model.topLevelBones) {
            this.saveBonesRecursive(bone, map);
        }

        this.initialBoneTransforms.put(id, map);
    }

    private void saveBonesRecursive(GeoBone bone, Map<String, float[]> map) {
        map.put(
                bone.name,
                new float[] {
                    bone.getRotationX(),
                    bone.getRotationY(),
                    bone.getRotationZ(),
                    bone.getPositionX(),
                    bone.getPositionY(),
                    bone.getPositionZ(),
                    bone.getScaleX(),
                    bone.getScaleY(),
                    bone.getScaleZ()
                });

        for (GeoBone child : bone.childBones) {
            this.saveBonesRecursive(child, map);
        }
    }

    private void renderBone(
            GeoBone bone,
            MatrixStack matrices,
            VertexConsumer consumer,
            int light,
            int overlay,
            float r,
            float g,
            float b,
            float a) {
        if (!bone.isHidden) {
            matrices.push();
            GeckoRenderHelper.translate(bone, matrices);
            GeckoRenderHelper.moveToPivot(bone, matrices);
            GeckoRenderHelper.rotate(bone, matrices);
            GeckoRenderHelper.scale(bone, matrices);
            GeckoRenderHelper.moveBackFromPivot(bone, matrices);

            for (GeoCube cube : bone.childCubes) {
                this.renderCube(cube, matrices, consumer, light, overlay, r, g, b, a);
            }

            for (GeoBone child : bone.childBones) {
                this.renderBone(child, matrices, consumer, light, overlay, r, g, b, a);
            }

            matrices.pop();
        }
    }

    private void renderCube(
            GeoCube cube,
            MatrixStack matrices,
            VertexConsumer consumer,
            int light,
            int overlay,
            float r,
            float g,
            float b,
            float a) {
        matrices.push();
        GeckoRenderHelper.moveToPivot(cube, matrices);
        GeckoRenderHelper.rotate(cube, matrices);
        GeckoRenderHelper.moveBackFromPivot(cube, matrices);
        Matrix4f posMat = matrices.peek().getPositionMatrix();
        Matrix3f normMat = matrices.peek().getNormalMatrix();

        for (GeoQuad quad : cube.quads) {
            if (quad != null) {
                Vector3f normal =
                        new Vector3f(quad.normal.getX(), quad.normal.getY(), quad.normal.getZ());
                normMat.transform(normal);
                float nx = normal.x();
                float ny = normal.y();
                float nz = normal.z();
                if ((cube.size.getY() == 0.0F || cube.size.getZ() == 0.0F) && nx < 0.0F) {
                    nx = -nx;
                }

                if ((cube.size.getX() == 0.0F || cube.size.getZ() == 0.0F) && ny < 0.0F) {
                    ny = -ny;
                }

                if ((cube.size.getX() == 0.0F || cube.size.getY() == 0.0F) && nz < 0.0F) {
                    nz = -nz;
                }

                for (GeoVertex vertex : quad.vertices) {
                    consumer.vertex(
                                    posMat,
                                    vertex.position.getX(),
                                    vertex.position.getY(),
                                    vertex.position.getZ())
                            .color(r, g, b, a)
                            .texture(vertex.textureU, vertex.textureV)
                            .overlay(overlay)
                            .light(light)
                            .normal(nx, ny, nz);
                }
            }
        }

        matrices.pop();
    }

    private GeckolibCosmeticRenderer.CosmeticAnimationData getOrParseAnimation(
            PulseCosmeticModel cosmetic) {
        return this.getActiveAnimation(cosmetic);
    }

    public GeckolibCosmeticRenderer.CosmeticAnimationData getActiveAnimation(
            PulseCosmeticModel cosmetic) {
        Map<String, GeckolibCosmeticRenderer.CosmeticAnimationData> map =
                this.getOrParseAnimations(cosmetic);
        if (map != null && !map.isEmpty()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            boolean isGliding = mc != null && mc.player != null && mc.player.isGliding();
            boolean isMoving =
                    mc != null
                            && mc.player != null
                            && (mc.player.getVelocity().horizontalLength() > 0.01
                                    || mc.player.isSprinting());
            GeckolibCosmeticRenderer.CosmeticAnimationData selected = null;
            if (isGliding) {
                for (Entry<String, GeckolibCosmeticRenderer.CosmeticAnimationData> e :
                        map.entrySet()) {
                    String n = e.getKey().toLowerCase();
                    if (!n.contains("gui")
                            && (n.contains("elytra")
                                    || n.contains("fly")
                                    || n.contains("flight"))) {
                        selected = e.getValue();
                        break;
                    }
                }
            }

            if (selected == null && isMoving) {
                for (Entry<String, GeckolibCosmeticRenderer.CosmeticAnimationData> ex :
                        map.entrySet()) {
                    String n = ex.getKey().toLowerCase();
                    if (!n.contains("gui")
                            && (n.contains("walk") || n.contains("moving") || n.contains("run"))) {
                        selected = ex.getValue();
                        break;
                    }
                }
            }

            if (selected == null) {
                for (Entry<String, GeckolibCosmeticRenderer.CosmeticAnimationData> exx :
                        map.entrySet()) {
                    String n = exx.getKey().toLowerCase();
                    if (!n.contains("gui")
                            && (n.contains("idle") || n.contains("main") || n.contains("stand"))) {
                        selected = exx.getValue();
                        break;
                    }
                }
            }

            if (selected == null) {
                for (Entry<String, GeckolibCosmeticRenderer.CosmeticAnimationData> exxx :
                        map.entrySet()) {
                    String n = exxx.getKey().toLowerCase();
                    if (!n.contains("gui")) {
                        selected = exxx.getValue();
                        break;
                    }
                }
            }

            if (selected == null) {
                selected = map.values().iterator().next();
            }

            int id = cosmetic.getId();
            String prevAnim = this.activeAnimationName.put(id, selected.animationName);
            if (prevAnim != null && !prevAnim.equals(selected.animationName)) {
                this.animationStartTime.put(id, System.currentTimeMillis());
            }

            return selected;
        } else {
            return null;
        }
    }

    private Map<String, GeckolibCosmeticRenderer.CosmeticAnimationData> getOrParseAnimations(
            PulseCosmeticModel cosmetic) {
        int id = cosmetic.getId();
        if (this.allAnimationsCache.containsKey(id)) {
            return this.allAnimationsCache.get(id);
        } else if (this.noAnimationSet.contains(id)) {
            return null;
        } else {
            JsonObject animJson = cosmetic.getAnimationJson();
            if (animJson == null) {
                this.noAnimationSet.add(id);
                return null;
            } else {
                try {
                    Map<String, GeckolibCosmeticRenderer.CosmeticAnimationData> map =
                            this.parseAllAnimationData(animJson);
                    if (map != null && !map.isEmpty()) {
                        this.allAnimationsCache.put(id, map);
                    } else {
                        this.noAnimationSet.add(id);
                    }

                    return map;
                } catch (Exception var5) {
                    this.noAnimationSet.add(id);
                    return null;
                }
            }
        }
    }

    private Map<String, GeckolibCosmeticRenderer.CosmeticAnimationData> parseAllAnimationData(
            JsonObject animJson) {
        if (!animJson.has("animations")) {
            return null;
        } else {
            JsonObject anims = animJson.getAsJsonObject("animations");
            Map<String, GeckolibCosmeticRenderer.CosmeticAnimationData> map = new LinkedHashMap<>();

            for (Entry<String, JsonElement> entry : anims.entrySet()) {
                String name = entry.getKey();
                JsonObject ao = entry.getValue().getAsJsonObject();
                GeckolibCosmeticRenderer.CosmeticAnimationData data =
                        new GeckolibCosmeticRenderer.CosmeticAnimationData();
                data.animationName = name;
                data.loop = !ao.has("loop") || ao.get("loop").getAsBoolean();
                data.length =
                        ao.has("animation_length") ? ao.get("animation_length").getAsFloat() : 1.0F;
                if (ao.has("bones")) {
                    JsonObject bonesObj = ao.getAsJsonObject("bones");

                    for (Entry<String, JsonElement> bEntry : bonesObj.entrySet()) {
                        String bname = bEntry.getKey();
                        JsonObject bo = bEntry.getValue().getAsJsonObject();
                        GeckolibCosmeticRenderer.BoneAnimationData bad =
                                new GeckolibCosmeticRenderer.BoneAnimationData();
                        if (bo.has("rotation")) {
                            bad.rotationKeyframes = this.parseKeyframes(bo.get("rotation"));
                        }

                        if (bo.has("position")) {
                            bad.positionKeyframes = this.parseKeyframes(bo.get("position"));
                        }

                        if (bo.has("scale")) {
                            bad.scaleKeyframes = this.parseKeyframes(bo.get("scale"));
                        }

                        data.boneAnimations.put(bname, bad);
                    }
                }

                map.put(name, data);
            }

            return map;
        }
    }

    private Map<Float, float[]> parseKeyframes(JsonElement elem) {
        Map<Float, float[]> map = new TreeMap<>();
        if (elem.isJsonObject()) {
            JsonObject obj = elem.getAsJsonObject();

            for (Entry<String, JsonElement> entry : obj.entrySet()) {
                try {
                    float time = Float.parseFloat(entry.getKey());
                    JsonElement val = entry.getValue();
                    float[] vec = new float[3];
                    if (val.isJsonObject()) {
                        JsonObject vo = val.getAsJsonObject();
                        JsonArray va =
                                vo.has("vector")
                                        ? vo.getAsJsonArray("vector")
                                        : (vo.has("post")
                                                ? vo.getAsJsonArray("post")
                                                : (vo.has("pre")
                                                        ? vo.getAsJsonArray("pre")
                                                        : null));
                        if (va != null) {
                            vec[0] = va.get(0).getAsFloat();
                            vec[1] = va.get(1).getAsFloat();
                            vec[2] = va.get(2).getAsFloat();
                        }
                    } else if (val.isJsonArray()) {
                        JsonArray va = val.getAsJsonArray();
                        vec[0] = va.get(0).getAsFloat();
                        vec[1] = va.get(1).getAsFloat();
                        vec[2] = va.get(2).getAsFloat();
                    }

                    map.put(time, vec);
                } catch (Exception var11) {
                }
            }
        }

        return map;
    }

    private void applyAnimations(
            GeoModel model, GeckolibCosmeticRenderer.CosmeticAnimationData data, int id) {
        Map<String, float[]> initialTransforms = this.initialBoneTransforms.get(id);
        if (initialTransforms != null) {
            long startTime =
                    this.animationStartTime.computeIfAbsent(id, k -> System.currentTimeMillis());
            float elapsed = (float) (System.currentTimeMillis() - startTime) / 1000.0F;
            float time;
            if (data.loop && data.length > 0.0F) {
                time = elapsed % data.length;
            } else {
                time = Math.min(elapsed, data.length);
            }

            for (GeoBone topBone : model.topLevelBones) {
                this.resetBoneRecursive(topBone, initialTransforms);
            }

            for (Entry<String, GeckolibCosmeticRenderer.BoneAnimationData> entry :
                    data.boneAnimations.entrySet()) {
                String bname = entry.getKey();
                GeckolibCosmeticRenderer.BoneAnimationData bad = entry.getValue();
                GeoBone bone = this.findBone(model, bname);
                if (bone != null) {
                    float[] init =
                            initialTransforms.getOrDefault(
                                    bname,
                                    new float[] {
                                        0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F
                                    });
                    if (!bad.rotationKeyframes.isEmpty()) {
                        float[] rot = this.interpolateKeyframes(bad.rotationKeyframes, time);
                        bone.setRotationX(init[0] + (float) Math.toRadians(-rot[0]));
                        bone.setRotationY(init[1] + (float) Math.toRadians(-rot[1]));
                        bone.setRotationZ(init[2] + (float) Math.toRadians(rot[2]));
                    }

                    if (!bad.positionKeyframes.isEmpty()) {
                        float[] pos = this.interpolateKeyframes(bad.positionKeyframes, time);
                        bone.setPositionX(init[3] + pos[0]);
                        bone.setPositionY(init[4] + pos[1]);
                        bone.setPositionZ(init[5] + pos[2]);
                    }

                    if (!bad.scaleKeyframes.isEmpty()) {
                        float[] sc = this.interpolateKeyframes(bad.scaleKeyframes, time);
                        bone.setScaleX(init[6] * sc[0]);
                        bone.setScaleY(init[7] * sc[1]);
                        bone.setScaleZ(init[8] * sc[2]);
                    }
                }
            }
        }
    }

    private void resetBoneRecursive(GeoBone bone, Map<String, float[]> initialTransforms) {
        float[] init = initialTransforms.get(bone.name);
        if (init != null) {
            bone.setRotationX(init[0]);
            bone.setRotationY(init[1]);
            bone.setRotationZ(init[2]);
            bone.setPositionX(init[3]);
            bone.setPositionY(init[4]);
            bone.setPositionZ(init[5]);
            bone.setScaleX(init[6]);
            bone.setScaleY(init[7]);
            bone.setScaleZ(init[8]);
        }

        for (GeoBone child : bone.childBones) {
            this.resetBoneRecursive(child, initialTransforms);
        }
    }

    private GeoBone findBone(GeoModel model, String name) {
        for (GeoBone topBone : model.topLevelBones) {
            GeoBone found = this.findBoneRecursive(topBone, name);
            if (found != null) {
                return found;
            }
        }

        return null;
    }

    private GeoBone findBoneRecursive(GeoBone bone, String name) {
        if (bone.name.equals(name)) {
            return bone;
        } else {
            for (GeoBone child : bone.childBones) {
                GeoBone found = this.findBoneRecursive(child, name);
                if (found != null) {
                    return found;
                }
            }

            return null;
        }
    }

    private float[] interpolateKeyframes(Map<Float, float[]> keyframes, float time) {
        if (keyframes.isEmpty()) {
            return new float[] {0.0F, 0.0F, 0.0F};
        } else {
            Float prevTime = null;
            Float nextTime = null;
            float[] prevVal = null;
            float[] nextVal = null;

            for (Entry<Float, float[]> entry : keyframes.entrySet()) {
                float kTime = entry.getKey();
                if (kTime <= time && (prevTime == null || kTime > prevTime)) {
                    prevTime = kTime;
                    prevVal = entry.getValue();
                }

                if (kTime >= time && (nextTime == null || kTime < nextTime)) {
                    nextTime = kTime;
                    nextVal = entry.getValue();
                }
            }

            if (prevTime == null && nextVal != null) {
                return nextVal;
            } else if (nextTime == null && prevVal != null) {
                return prevVal;
            } else if (prevTime != null && prevTime.equals(nextTime)) {
                return prevVal;
            } else if (prevVal != null && nextVal != null) {
                float factor = (time - prevTime) / (nextTime - prevTime);
                return new float[] {
                    prevVal[0] + (nextVal[0] - prevVal[0]) * factor,
                    prevVal[1] + (nextVal[1] - prevVal[1]) * factor,
                    prevVal[2] + (nextVal[2] - prevVal[2]) * factor
                };
            } else {
                return new float[] {0.0F, 0.0F, 0.0F};
            }
        }
    }

    public static class BoneAnimationData {
        public Map<Float, float[]> rotationKeyframes = new TreeMap<>();
        public Map<Float, float[]> positionKeyframes = new TreeMap<>();
        public Map<Float, float[]> scaleKeyframes = new TreeMap<>();
    }

    public static class CosmeticAnimationData {
        public String animationName;
        public boolean loop = true;
        public float length = 1.0F;
        public Map<String, GeckolibCosmeticRenderer.BoneAnimationData> boneAnimations =
                new HashMap<>();
    }
}
