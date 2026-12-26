package diadlo.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import diadlo.cosmetic.animation.BoneAnimator;
import diadlo.cosmetic.animation.Keyframe;
import diadlo.cosmetic.animation.ModelAnimation;
import diadlo.cosmetic.animation.ModelBone;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;

import javax.imageio.ImageIO;

public class BbmodelParser {
    private static final Set<String> VANILLA_BONES =
            Set.of(
                    "Head",
                    "Body",
                    "RightArm",
                    "LeftArm",
                    "RightLeg",
                    "LeftLeg",
                    "Hat Layer",
                    "Neck");

    public static BbmodelParser.ParseResult parse(
            Path bbmodelFile, CosmeticCategory targetCategory) {
        try {
            String jsonContent = Files.readString(bbmodelFile, StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseString(jsonContent).getAsJsonObject();
            float resWidth = 64.0F;
            float resHeight = 64.0F;
            if (root.has("resolution")) {
                JsonObject res = root.getAsJsonObject("resolution");
                resWidth = res.has("width") ? res.get("width").getAsFloat() : 64.0F;
                resHeight = res.has("height") ? res.get("height").getAsFloat() : 64.0F;
            }

            BufferedImage texture = null;
            float uvWidth = resWidth;
            float uvHeight = resHeight;
            Map<Integer, float[]> texDimensions = new HashMap<>();
            if (root.has("textures")) {
                JsonArray textures = root.getAsJsonArray("textures");
                int texIndex = 0;

                for (JsonElement texElement : textures) {
                    if (texElement.isJsonObject()) {
                        JsonObject texObj = texElement.getAsJsonObject();
                        float tw =
                                texObj.has("uv_width")
                                        ? texObj.get("uv_width").getAsFloat()
                                        : resWidth;
                        float th =
                                texObj.has("uv_height")
                                        ? texObj.get("uv_height").getAsFloat()
                                        : resHeight;
                        texDimensions.put(texIndex, new float[] {tw, th});
                        if (texObj.has("id")) {
                            try {
                                int id = texObj.get("id").getAsInt();
                                texDimensions.put(id, new float[] {tw, th});
                            } catch (Exception var54) {
                            }
                        }

                        if (texture == null && texObj.has("source")) {
                            String source = texObj.get("source").getAsString();
                            if (source.startsWith("data:image/png;base64,")) {
                                String base64Data =
                                        source.substring("data:image/png;base64,".length());
                                byte[] imageBytes = Base64.getDecoder().decode(base64Data);

                                try (ByteArrayInputStream bis =
                                        new ByteArrayInputStream(imageBytes)) {
                                    texture = ImageIO.read(bis);
                                }

                                uvWidth = tw;
                                uvHeight = th;
                            }
                        }

                        texIndex++;
                    }
                }
            }

            if (texture == null) {
                Path parentDir = bbmodelFile.getParent();
                if (parentDir != null) {
                    Path avatarPng = parentDir.resolve("avatar.png");
                    if (Files.exists(avatarPng)) {
                        try {
                            texture = ImageIO.read(avatarPng.toFile());
                            if (texture != null) {
                                uvWidth = texture.getWidth();
                                uvHeight = texture.getHeight();
                            }
                        } catch (Exception var52) {
                        }
                    }
                }
            }

            Map<String, ModelBone> bones = new HashMap<>();
            if (root.has("groups") && root.get("groups").isJsonArray()) {
                for (JsonElement gEl : root.getAsJsonArray("groups")) {
                    if (gEl.isJsonObject()) {
                        JsonObject gObj = gEl.getAsJsonObject();
                        String name = gObj.has("name") ? gObj.get("name").getAsString() : "bone";
                        String uuid =
                                gObj.has("uuid")
                                        ? gObj.get("uuid").getAsString()
                                        : UUID.randomUUID().toString();
                        float ox = 0.0F;
                        float oy = 0.0F;
                        float oz = 0.0F;
                        if (gObj.has("origin") && gObj.get("origin").isJsonArray()) {
                            JsonArray oArr = gObj.getAsJsonArray("origin");
                            ox = oArr.get(0).getAsFloat();
                            oy = oArr.get(1).getAsFloat();
                            oz = oArr.get(2).getAsFloat();
                        }

                        ModelBone bone = new ModelBone(name, uuid, ox, oy, oz);
                        bones.put(uuid, bone);
                        if (!name.isEmpty()) {
                            bones.put(name, bone);
                        }
                    }
                }
            }

            Map<String, CosmeticCube> cubesByUuid = new HashMap<>();
            Map<String, List<CosmeticPolygon>> polysByUuid = new HashMap<>();
            List<CosmeticCube> cubes = new ArrayList<>();
            List<CosmeticPolygon> allPolygons = new ArrayList<>();
            if (root.has("elements")) {
                for (JsonElement elElement : root.getAsJsonArray("elements")) {
                    if (elElement.isJsonObject()) {
                        JsonObject elObj = elElement.getAsJsonObject();
                        String namex = elObj.has("name") ? elObj.get("name").getAsString() : "";
                        if (!VANILLA_BONES.contains(namex)) {
                            String elType =
                                    elObj.has("type") ? elObj.get("type").getAsString() : "cube";
                            String elementUuid =
                                    elObj.has("uuid")
                                            ? elObj.get("uuid").getAsString()
                                            : UUID.randomUUID().toString();
                            float oxx = 0.0F;
                            float oyx = 0.0F;
                            float ozx = 0.0F;
                            if (elObj.has("origin")) {
                                JsonElement origEl = elObj.get("origin");
                                if (origEl.isJsonArray()) {
                                    JsonArray oArr = origEl.getAsJsonArray();
                                    oxx = oArr.get(0).getAsFloat();
                                    oyx = oArr.get(1).getAsFloat();
                                    ozx = oArr.get(2).getAsFloat();
                                } else if (origEl.isJsonPrimitive()) {
                                    String[] p = origEl.getAsString().trim().split("\\s+");
                                    if (p.length >= 3) {
                                        try {
                                            oxx = Float.parseFloat(p[0]);
                                            oyx = Float.parseFloat(p[1]);
                                            ozx = Float.parseFloat(p[2]);
                                        } catch (Exception var51) {
                                        }
                                    }
                                }
                            }

                            float rx = 0.0F;
                            float ry = 0.0F;
                            float rz = 0.0F;
                            if (elObj.has("rotation")) {
                                JsonElement rotEl = elObj.get("rotation");
                                if (rotEl.isJsonArray()) {
                                    JsonArray rArr = rotEl.getAsJsonArray();
                                    rx = rArr.get(0).getAsFloat();
                                    ry = rArr.get(1).getAsFloat();
                                    rz = rArr.get(2).getAsFloat();
                                }
                            }

                            if ("mesh".equalsIgnoreCase(elType)) {
                                List<CosmeticPolygon> elementPolys = new ArrayList<>();
                                Map<String, float[]> meshVerts = new HashMap<>();
                                if (elObj.has("vertices") && elObj.get("vertices").isJsonObject()) {
                                    JsonObject vObj = elObj.getAsJsonObject("vertices");

                                    for (Entry<String, JsonElement> vEntry : vObj.entrySet()) {
                                        if (vEntry.getValue().isJsonArray()) {
                                            JsonArray arr = vEntry.getValue().getAsJsonArray();
                                            float vx = arr.get(0).getAsFloat();
                                            float vy = arr.get(1).getAsFloat();
                                            float vz = arr.get(2).getAsFloat();
                                            meshVerts.put(
                                                    vEntry.getKey(), new float[] {vx, vy, vz});
                                        }
                                    }
                                }

                                if (elObj.has("faces") && elObj.get("faces").isJsonObject()) {
                                    JsonObject fObj = elObj.getAsJsonObject("faces");

                                    for (Entry<String, JsonElement> fEntry : fObj.entrySet()) {
                                        if (fEntry.getValue().isJsonObject()) {
                                            JsonObject face = fEntry.getValue().getAsJsonObject();
                                            if (face.has("vertices") && face.has("uv")) {
                                                JsonArray vertKeys =
                                                        face.getAsJsonArray("vertices");
                                                JsonObject uvsObj = face.getAsJsonObject("uv");
                                                int count = vertKeys.size();
                                                if (count >= 3) {
                                                    int texIdx =
                                                            face.has("texture")
                                                                            && !face.get("texture")
                                                                                    .isJsonNull()
                                                                    ? face.get("texture").getAsInt()
                                                                    : 0;
                                                    float curTw = uvWidth;
                                                    float curTh = uvHeight;
                                                    if (texDimensions.containsKey(texIdx)) {
                                                        curTw = texDimensions.get(texIdx)[0];
                                                        curTh = texDimensions.get(texIdx)[1];
                                                    }

                                                    float[][] vList = new float[count][3];
                                                    float[][] uvList = new float[count][2];
                                                    boolean valid = true;

                                                    for (int i = 0; i < count; i++) {
                                                        String vKey = vertKeys.get(i).getAsString();
                                                        float[] pos = meshVerts.get(vKey);
                                                        if (pos == null) {
                                                            valid = false;
                                                            break;
                                                        }

                                                        vList[i] = pos;
                                                        if (uvsObj.has(vKey)
                                                                && uvsObj.get(vKey).isJsonArray()) {
                                                            JsonArray uvArr =
                                                                    uvsObj.getAsJsonArray(vKey);
                                                            uvList[i][0] =
                                                                    uvArr.get(0).getAsFloat()
                                                                            / curTw;
                                                            uvList[i][1] =
                                                                    uvArr.get(1).getAsFloat()
                                                                            / curTh;
                                                        } else {
                                                            uvList[i] = new float[] {0.0F, 0.0F};
                                                        }
                                                    }

                                                    if (valid) {
                                                        CosmeticPolygon poly =
                                                                new CosmeticPolygon(
                                                                        elementUuid,
                                                                        vList,
                                                                        oxx,
                                                                        oyx,
                                                                        ozx,
                                                                        rx,
                                                                        ry,
                                                                        rz,
                                                                        uvList);
                                                        elementPolys.add(poly);
                                                        allPolygons.add(poly);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                polysByUuid.put(elementUuid, elementPolys);
                            } else {
                                JsonArray fromArr = elObj.getAsJsonArray("from");
                                JsonArray toArr = elObj.getAsJsonArray("to");
                                float x1 = fromArr.get(0).getAsFloat();
                                float y1 = fromArr.get(1).getAsFloat();
                                float z1 = fromArr.get(2).getAsFloat();
                                float x2 = toArr.get(0).getAsFloat();
                                float y2 = toArr.get(1).getAsFloat();
                                float z2 = toArr.get(2).getAsFloat();
                                float sx = Math.abs(x2 - x1);
                                float sy = Math.abs(y2 - y1);
                                float sz = Math.abs(z2 - z1);
                                if (elObj.has("inflate")) {
                                    float inflate = elObj.get("inflate").getAsFloat();
                                    x1 -= inflate;
                                    y1 -= inflate;
                                    z1 -= inflate;
                                    x2 += inflate;
                                    y2 += inflate;
                                    z2 += inflate;
                                }

                                float[][] faceUVs = new float[6][];
                                String[] faceNames =
                                        new String[] {
                                            "north", "south", "east", "west", "up", "down"
                                        };
                                boolean anyFaceUv = false;
                                if (elObj.has("faces")) {
                                    JsonObject faces = elObj.getAsJsonObject("faces");

                                    for (int i = 0; i < faceNames.length; i++) {
                                        String faceName = faceNames[i];
                                        if (faces.has(faceName)) {
                                            JsonObject faceObj = faces.getAsJsonObject(faceName);
                                            if (faceObj.has("texture")) {
                                                JsonElement texEl = faceObj.get("texture");
                                                if (texEl.isJsonNull() || texEl.getAsInt() == -1) {
                                                    continue;
                                                }
                                            }

                                            if (faceObj.has("uv")) {
                                                JsonArray uvArr = faceObj.getAsJsonArray("uv");
                                                float u1 = uvArr.get(0).getAsFloat();
                                                float v1 = uvArr.get(1).getAsFloat();
                                                float u2 = uvArr.get(2).getAsFloat();
                                                float v2 = uvArr.get(3).getAsFloat();
                                                faceUVs[i] =
                                                        new float[] {
                                                            u1 / uvWidth,
                                                            v1 / uvHeight,
                                                            u2 / uvWidth,
                                                            v2 / uvHeight
                                                        };
                                                anyFaceUv = true;
                                            }
                                        }
                                    }
                                }

                                if (!anyFaceUv
                                        && elObj.has("uv")
                                        && elObj.get("uv").isJsonArray()) {
                                    JsonArray uvArr = elObj.getAsJsonArray("uv");
                                    if (uvArr.size() >= 2) {
                                        float bu = uvArr.get(0).getAsFloat();
                                        float bv = uvArr.get(1).getAsFloat();
                                        faceUVs[0] =
                                                normBoxUv(
                                                        bu + sz,
                                                        bv + sz,
                                                        bu + sz + sx,
                                                        bv + sz + sy,
                                                        uvWidth,
                                                        uvHeight);
                                        faceUVs[1] =
                                                normBoxUv(
                                                        bu + 2.0F * sz + sx,
                                                        bv + sz,
                                                        bu + 2.0F * sz + 2.0F * sx,
                                                        bv + sz + sy,
                                                        uvWidth,
                                                        uvHeight);
                                        faceUVs[2] =
                                                normBoxUv(
                                                        bu,
                                                        bv + sz,
                                                        bu + sz,
                                                        bv + sz + sy,
                                                        uvWidth,
                                                        uvHeight);
                                        faceUVs[3] =
                                                normBoxUv(
                                                        bu + sz + sx,
                                                        bv + sz,
                                                        bu + 2.0F * sz + sx,
                                                        bv + sz + sy,
                                                        uvWidth,
                                                        uvHeight);
                                        faceUVs[4] =
                                                normBoxUv(
                                                        bu + sz,
                                                        bv,
                                                        bu + sz + sx,
                                                        bv + sz,
                                                        uvWidth,
                                                        uvHeight);
                                        faceUVs[5] =
                                                normBoxUv(
                                                        bu + sz + sx,
                                                        bv,
                                                        bu + 2.0F * sz + sx,
                                                        bv + sz,
                                                        uvWidth,
                                                        uvHeight);
                                    }
                                }

                                CosmeticCube cube =
                                        new CosmeticCube(
                                                elementUuid,
                                                x1,
                                                y1,
                                                z1,
                                                x2,
                                                y2,
                                                z2,
                                                oxx,
                                                oyx,
                                                ozx,
                                                rx,
                                                ry,
                                                rz,
                                                faceUVs);
                                cubes.add(cube);
                                cubesByUuid.put(elementUuid, cube);
                            }
                        }
                    }
                }
            }

            String parentBone = targetCategory == CosmeticCategory.HEAD ? "Head" : "Body";
            if (root.has("outliner")) {
                for (JsonElement outlinerEl : root.getAsJsonArray("outliner")) {
                    if (outlinerEl.isJsonObject()) {
                        JsonObject group = outlinerEl.getAsJsonObject();
                        parseBone(group, null, bones, cubesByUuid, polysByUuid);
                    }
                }
            }

            if (targetCategory == CosmeticCategory.WINGS) {
                boolean hasExplicitWings = false;

                for (CosmeticCube c : cubes) {
                    if (isWingBoneName(c.boneName)) {
                        hasExplicitWings = true;
                        break;
                    }
                }

                if (!hasExplicitWings) {
                    for (CosmeticPolygon p : allPolygons) {
                        if (isWingBoneName(p.boneName)) {
                            hasExplicitWings = true;
                            break;
                        }
                    }
                }

                if (hasExplicitWings) {
                    cubes.removeIf(cx -> !isWingBoneName(cx.boneName));
                    allPolygons.removeIf(px -> !isWingBoneName(px.boneName));
                }
            }

            List<ModelAnimation> animations = new ArrayList<>();
            if (root.has("animations")) {
                for (JsonElement animEl : root.getAsJsonArray("animations")) {
                    if (animEl.isJsonObject()) {
                        JsonObject animObj = animEl.getAsJsonObject();
                        String animName =
                                animObj.has("name") ? animObj.get("name").getAsString() : "unnamed";
                        float length =
                                animObj.has("length") ? animObj.get("length").getAsFloat() : 0.0F;
                        String loopStr =
                                animObj.has("loop") && !animObj.get("loop").isJsonNull()
                                        ? animObj.get("loop").getAsString()
                                        : "once";
                        int loopMode;
                        if ("loop".equalsIgnoreCase(loopStr)) {
                            loopMode = 0;
                        } else if ("hold".equalsIgnoreCase(loopStr)) {
                            loopMode = 2;
                        } else {
                            loopMode = 1;
                        }

                        ModelAnimation modelAnim = new ModelAnimation(animName, length, loopMode);
                        if (animObj.has("animators") && animObj.get("animators").isJsonObject()) {
                            JsonObject animatorsObj = animObj.getAsJsonObject("animators");

                            for (Entry<String, JsonElement> entry : animatorsObj.entrySet()) {
                                String boneKey = entry.getKey();
                                if (entry.getValue().isJsonObject()) {
                                    JsonObject animatorObj = entry.getValue().getAsJsonObject();
                                    String boneName =
                                            animatorObj.has("name")
                                                    ? animatorObj.get("name").getAsString()
                                                    : boneKey;
                                    BoneAnimator animator = new BoneAnimator(boneName, boneKey);
                                    ModelBone existingBone = bones.get(boneKey);
                                    if (existingBone != null
                                            && (existingBone.name == null
                                                    || existingBone.name.isEmpty())) {
                                        existingBone.name = boneName;
                                        bones.put(boneName, existingBone);
                                    }

                                    if (animatorObj.has("keyframes")
                                            && animatorObj.get("keyframes").isJsonArray()) {
                                        for (JsonElement kfEl :
                                                animatorObj.getAsJsonArray("keyframes")) {
                                            if (kfEl.isJsonObject()) {
                                                JsonObject kfObj = kfEl.getAsJsonObject();
                                                String channel =
                                                        kfObj.has("channel")
                                                                ? kfObj.get("channel").getAsString()
                                                                : "rotation";
                                                float time =
                                                        kfObj.has("time")
                                                                ? kfObj.get("time").getAsFloat()
                                                                : 0.0F;
                                                String interpolation =
                                                        kfObj.has("interpolation")
                                                                ? kfObj.get("interpolation")
                                                                        .getAsString()
                                                                : "linear";
                                                float kx = 0.0F;
                                                float ky = 0.0F;
                                                float kz = 0.0F;
                                                if (kfObj.has("data_points")) {
                                                    JsonElement dpEl = kfObj.get("data_points");
                                                    if (dpEl.isJsonArray()) {
                                                        JsonArray dpArr = dpEl.getAsJsonArray();
                                                        if (dpArr.size() > 0
                                                                && dpArr.get(0).isJsonObject()) {
                                                            JsonObject dp =
                                                                    dpArr.get(0).getAsJsonObject();
                                                            kx = parseJsonFloat(dp, "x");
                                                            ky = parseJsonFloat(dp, "y");
                                                            kz = parseJsonFloat(dp, "z");
                                                        }
                                                    }
                                                }

                                                Keyframe kf =
                                                        new Keyframe(
                                                                time, kx, ky, kz, interpolation);
                                                if ("rotation".equalsIgnoreCase(channel)) {
                                                    animator.addRotationKeyframe(kf);
                                                } else if ("position".equalsIgnoreCase(channel)) {
                                                    animator.addPositionKeyframe(kf);
                                                } else if ("scale".equalsIgnoreCase(channel)) {
                                                    animator.addScaleKeyframe(kf);
                                                }
                                            }
                                        }
                                    }

                                    modelAnim.addAnimator(animator);
                                }
                            }
                        }

                        animations.add(modelAnim);
                    }
                }
            }

            return new BbmodelParser.ParseResult(
                    cubes, allPolygons, texture, parentBone, animations, bones);
        } catch (Exception var55) {
            System.err.println("[Diadlo client] Ошибка при парсинге bbmodel: " + bbmodelFile);
            var55.printStackTrace();
            return null;
        }
    }

    public static BbmodelParser.ParseResult parse(Path bbmodelFile) {
        return parse(bbmodelFile, CosmeticCategory.BACK);
    }

    private static void parseBone(
            JsonObject group,
            ModelBone parentBone,
            Map<String, ModelBone> outBones,
            Map<String, CosmeticCube> cubesByUuid,
            Map<String, List<CosmeticPolygon>> polysByUuid) {
        String uuid =
                group.has("uuid") ? group.get("uuid").getAsString() : UUID.randomUUID().toString();
        String name = group.has("name") ? group.get("name").getAsString() : "bone";
        ModelBone bone = outBones.get(uuid);
        if (bone == null) {
            float ox = 0.0F;
            float oy = 0.0F;
            float oz = 0.0F;
            if (group.has("origin") && group.get("origin").isJsonArray()) {
                JsonArray oArr = group.getAsJsonArray("origin");
                ox = oArr.get(0).getAsFloat();
                oy = oArr.get(1).getAsFloat();
                oz = oArr.get(2).getAsFloat();
            }

            bone = new ModelBone(name, uuid, ox, oy, oz);
            outBones.put(uuid, bone);
            if (!name.isEmpty()) {
                outBones.put(name, bone);
            }
        }

        if (parentBone != null) {
            parentBone.addChildBone(bone);
        }

        if (group.has("children")) {
            JsonElement childrenEl = group.get("children");
            if (childrenEl.isJsonArray()) {
                for (JsonElement childEl : childrenEl.getAsJsonArray()) {
                    if (childEl.isJsonObject()) {
                        parseBone(
                                childEl.getAsJsonObject(),
                                bone,
                                outBones,
                                cubesByUuid,
                                polysByUuid);
                    } else if (childEl.isJsonPrimitive()) {
                        String elUuid = childEl.getAsString();
                        bone.addChildCube(elUuid);
                        CosmeticCube cube = cubesByUuid.get(elUuid);
                        if (cube != null) {
                            cube.boneName = bone.name;
                            cube.boneUuid = uuid;
                        }

                        List<CosmeticPolygon> polys = polysByUuid.get(elUuid);
                        if (polys != null) {
                            for (CosmeticPolygon p : polys) {
                                p.boneName = bone.name;
                                p.boneUuid = uuid;
                            }
                        }
                    }
                }
            } else if (childrenEl.isJsonPrimitive()) {
                String str = childrenEl.getAsString();
                String[] uuids = str.trim().split("\\s+");

                for (String elUuidx : uuids) {
                    if (!elUuidx.isEmpty()) {
                        bone.addChildCube(elUuidx);
                        CosmeticCube cubex = cubesByUuid.get(elUuidx);
                        if (cubex != null) {
                            cubex.boneName = bone.name;
                            cubex.boneUuid = uuid;
                        }

                        List<CosmeticPolygon> polys = polysByUuid.get(elUuidx);
                        if (polys != null) {
                            for (CosmeticPolygon p : polys) {
                                p.boneName = bone.name;
                                p.boneUuid = uuid;
                            }
                        }
                    }
                }
            }
        }
    }

    private static float parseJsonFloat(JsonObject obj, String key) {
        if (!obj.has(key)) {
            return 0.0F;
        } else {
            JsonElement el = obj.get(key);

            try {
                if (el.isJsonPrimitive()) {
                    return el.getAsFloat();
                }
            } catch (Exception var4) {
            }

            return 0.0F;
        }
    }

    private static float[] normBoxUv(float u1, float v1, float u2, float v2, float tw, float th) {
        return new float[] {u1 / tw, v1 / th, u2 / tw, v2 / th};
    }

    private static boolean isWingBoneName(String raw) {
        if (raw == null) {
            return false;
        } else {
            String s = raw.toLowerCase().replace(" ", "").replace("_", "").replace("-", "");
            if (s.isEmpty()) {
                return false;
            } else if (s.contains("wing")) {
                return true;
            } else {
                return !s.equals("taila")
                                && !s.equals("tailb")
                                && !s.equals("tailc")
                                && !s.equals("taild")
                                && !s.equals("tail1")
                                && !s.equals("tail2")
                                && !s.equals("tail3")
                                && !s.equals("tail4")
                        ? s.matches("(left|right)(forearm|pointer|mid|ring)(wing)?")
                                || s.matches("(forearm|pointer|mid|ring)(wing)?(left|right)")
                        : true;
            }
        }
    }

    public static class ParseResult {
        public final List<CosmeticCube> cubes;
        public final List<CosmeticPolygon> polygons;
        public final BufferedImage texture;
        public final String parentBone;
        public final List<ModelAnimation> animations;
        public final Map<String, ModelBone> bones;

        public ParseResult(
                List<CosmeticCube> cubes,
                List<CosmeticPolygon> polygons,
                BufferedImage texture,
                String parentBone,
                List<ModelAnimation> animations,
                Map<String, ModelBone> bones) {
            this.cubes = (List<CosmeticCube>) (cubes != null ? cubes : new ArrayList<>());
            this.polygons =
                    (List<CosmeticPolygon>) (polygons != null ? polygons : new ArrayList<>());
            this.texture = texture;
            this.parentBone = parentBone;
            this.animations =
                    (List<ModelAnimation>) (animations != null ? animations : new ArrayList<>());
            this.bones = (Map<String, ModelBone>) (bones != null ? bones : new HashMap<>());
        }
    }
}
