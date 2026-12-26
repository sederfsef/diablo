package diadlo.cosmetic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import diadlo.cosmetic.animation.BoneAnimator;
import diadlo.cosmetic.animation.CosmeticAnimationEngine;
import diadlo.cosmetic.animation.Keyframe;
import diadlo.cosmetic.animation.ModelAnimation;
import diadlo.cosmetic.animation.ModelBone;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.imageio.ImageIO;

public class PulseCosmeticParser {
    private static int polyIdGen = 0;

    public static CosmeticItem parse(Path jsonPath) {
        try {
            if (!Files.exists(jsonPath)) {
                return null;
            } else {
                String content = Files.readString(jsonPath, StandardCharsets.UTF_8);
                return parse(content, jsonPath.getFileName().toString().replace(".json", ""));
            }
        } catch (Exception var2) {
            System.err.println(
                    "[Diadlo client] Failed to parse Pulse cosmetic file "
                            + jsonPath
                            + ": "
                            + var2.getMessage());
            return null;
        }
    }

    public static CosmeticItem parse(InputStream in, String defaultId) {
        try {
            String content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return parse(content, defaultId);
        } catch (Exception var3) {
            System.err.println(
                    "[Diadlo client] Failed to parse Pulse cosmetic stream: " + var3.getMessage());
            return null;
        }
    }

    public static CosmeticItem parse(String jsonContent, String defaultId) {
        try {
            JsonObject root = JsonParser.parseString(jsonContent).getAsJsonObject();
            if (root.has("model") && root.get("model").isJsonObject()) {
                String rawName = root.has("name") ? root.get("name").getAsString() : defaultId;
                String cleanName =
                        rawName.replace("pulse_", "")
                                .replace("akvi4_", "")
                                .replace("bro9i_", "")
                                .replace("fluger_", "")
                                .replace("wota_", "")
                                .replace('_', ' ')
                                .trim();
                int pos = root.has("pos") ? root.get("pos").getAsInt() : -1;
                String type = root.has("type") ? root.get("type").getAsString().toLowerCase() : "";
                String lowerName = cleanName.toLowerCase();
                CosmeticCategory cat;
                if (pos == 2
                        || lowerName.contains("hat")
                        || lowerName.contains("nimb")
                        || lowerName.contains("mask")) {
                    cat = CosmeticCategory.HEAD;
                } else if (type.equals("wings") || lowerName.contains("wing")) {
                    cat = CosmeticCategory.WINGS;
                } else if (!type.equals("pet")
                        && !lowerName.contains("pet")
                        && !lowerName.contains("bee")
                        && !lowerName.contains("radish")) {
                    cat = CosmeticCategory.BACK;
                } else {
                    cat = CosmeticCategory.PETS;
                }

                float jx = root.has("x") ? root.get("x").getAsFloat() : 0.0F;
                float jy = root.has("y") ? root.get("y").getAsFloat() : 0.0F;
                float jz = root.has("z") ? root.get("z").getAsFloat() : 0.0F;
                float jscale = root.has("scale") ? root.get("scale").getAsFloat() : 1.0F;
                float yOffset = pos == 2 ? 0.0F : -0.3F;
                String parentVanillaBone = pos == 2 ? "Head" : "Body";
                BufferedImage texture = null;
                if (root.has("texture")) {
                    try {
                        byte[] bytes =
                                Base64.getDecoder().decode(root.get("texture").getAsString());
                        texture = ImageIO.read(new ByteArrayInputStream(bytes));
                    } catch (Exception var85) {
                    }
                }

                JsonObject modelObj = root.getAsJsonObject("model");
                JsonArray geomArray =
                        modelObj.has("minecraft:geometry")
                                ? modelObj.getAsJsonArray("minecraft:geometry")
                                : null;
                if (geomArray != null && !geomArray.isEmpty()) {
                    JsonObject geom = geomArray.get(0).getAsJsonObject();
                    JsonObject desc = geom.getAsJsonObject("description");
                    float texW =
                            desc.has("texture_width")
                                    ? desc.get("texture_width").getAsFloat()
                                    : 64.0F;
                    float texH =
                            desc.has("texture_height")
                                    ? desc.get("texture_height").getAsFloat()
                                    : 64.0F;
                    List<CosmeticPolygon> polygons = new ArrayList<>();
                    Map<String, ModelBone> bones = new HashMap<>();
                    JsonArray bonesArray = geom.getAsJsonArray("bones");
                    if (bonesArray != null) {
                        for (JsonElement be : bonesArray) {
                            JsonObject bo = be.getAsJsonObject();
                            String bname = bo.has("name") ? bo.get("name").getAsString() : "";
                            float pvx = jx * 16.0F;
                            float pvy = (jy + yOffset) * 16.0F + 24.0F;
                            float pvz = jz * 16.0F;
                            if (bo.has("pivot")) {
                                JsonArray pa = bo.getAsJsonArray("pivot");
                                pvx = -pa.get(0).getAsFloat() * jscale + jx * 16.0F;
                                pvy =
                                        pa.get(1).getAsFloat() * jscale
                                                + (jy + yOffset) * 16.0F
                                                + 24.0F;
                                pvz = pa.get(2).getAsFloat() * jscale + jz * 16.0F;
                            }

                            float brx = 0.0F;
                            float bry = 0.0F;
                            float brz = 0.0F;
                            if (bo.has("rotation")) {
                                JsonArray ra = bo.getAsJsonArray("rotation");
                                brx = -ra.get(0).getAsFloat();
                                bry = -ra.get(1).getAsFloat();
                                brz = ra.get(2).getAsFloat();
                            }

                            ModelBone bone =
                                    new ModelBone(bname, bname, pvx, pvy, pvz, brx, bry, brz);
                            bones.put(bname, bone);
                            if (bo.has("cubes")) {
                                for (JsonElement ce : bo.getAsJsonArray("cubes")) {
                                    JsonObject co = ce.getAsJsonObject();
                                    float[] orig =
                                            parseFloatArray(
                                                    co, "origin", new float[] {0.0F, 0.0F, 0.0F});
                                    float[] sz =
                                            parseFloatArray(
                                                    co, "size", new float[] {1.0F, 1.0F, 1.0F});
                                    float[] piv =
                                            parseFloatArray(co, "pivot", (float[]) orig.clone());
                                    float[] rot =
                                            parseFloatArray(
                                                    co, "rotation", new float[] {0.0F, 0.0F, 0.0F});
                                    float inf =
                                            co.has("inflate")
                                                    ? co.get("inflate").getAsFloat()
                                                    : 0.0F;
                                    float cpx = -piv[0] * jscale + jx * 16.0F;
                                    float cpy = piv[1] * jscale + (jy + yOffset) * 16.0F + 24.0F;
                                    float cpz = piv[2] * jscale + jz * 16.0F;
                                    float crx = -rot[0];
                                    float cry = -rot[1];
                                    float crz = rot[2];
                                    float x1_raw = orig[0] - inf;
                                    float x2_raw = orig[0] + sz[0] + inf;
                                    float y1_raw = orig[1] - inf;
                                    float y2_raw = orig[1] + sz[1] + inf;
                                    float z1_raw = orig[2] - inf;
                                    float z2_raw = orig[2] + sz[2] + inf;
                                    float minX = -x2_raw * jscale + jx * 16.0F;
                                    float maxX = -x1_raw * jscale + jx * 16.0F;
                                    float minY = y1_raw * jscale + (jy + yOffset) * 16.0F + 24.0F;
                                    float maxY = y2_raw * jscale + (jy + yOffset) * 16.0F + 24.0F;
                                    float minZ = z1_raw * jscale + jz * 16.0F;
                                    float maxZ = z2_raw * jscale + jz * 16.0F;
                                    boolean isPerFace = co.has("uv") && co.get("uv").isJsonObject();
                                    JsonObject uvFaces =
                                            isPerFace ? co.getAsJsonObject("uv") : null;
                                    float boxU = 0.0F;
                                    float boxV = 0.0F;
                                    if (co.has("uv") && co.get("uv").isJsonArray()) {
                                        JsonArray uva = co.getAsJsonArray("uv");
                                        boxU = uva.get(0).getAsFloat();
                                        boxV = uva.get(1).getAsFloat();
                                    }

                                    float w = sz[0] + 2.0F * inf;
                                    float h = sz[1] + 2.0F * inf;
                                    float d = sz[2] + 2.0F * inf;
                                    String[] faceKeys =
                                            new String[] {
                                                "north", "south", "east", "west", "up", "down"
                                            };

                                    for (String face : faceKeys) {
                                        int rotDeg = 0;
                                        float u;
                                        float v;
                                        float uw;
                                        float vh;
                                        if (isPerFace) {
                                            if (!uvFaces.has(face)) {
                                                continue;
                                            }

                                            JsonObject fo = uvFaces.getAsJsonObject(face);
                                            JsonArray uva = fo.getAsJsonArray("uv");
                                            JsonArray uvsza = fo.getAsJsonArray("uv_size");
                                            u = uva.get(0).getAsFloat() / texW;
                                            v = uva.get(1).getAsFloat() / texH;
                                            uw = uvsza.get(0).getAsFloat() / texW;
                                            vh = uvsza.get(1).getAsFloat() / texH;
                                            if (fo.has("uv_rotation")) {
                                                rotDeg = fo.get("uv_rotation").getAsInt();
                                            }
                                        } else {
                                            switch (face) {
                                                case "north":
                                                    u = (boxU + d) / texW;
                                                    v = (boxV + d) / texH;
                                                    uw = w / texW;
                                                    vh = h / texH;
                                                    break;
                                                case "south":
                                                    u = (boxU + d + w + d) / texW;
                                                    v = (boxV + d) / texH;
                                                    uw = w / texW;
                                                    vh = h / texH;
                                                    break;
                                                case "east":
                                                    u = boxU / texW;
                                                    v = (boxV + d) / texH;
                                                    uw = d / texW;
                                                    vh = h / texH;
                                                    break;
                                                case "west":
                                                    u = (boxU + d + w) / texW;
                                                    v = (boxV + d) / texH;
                                                    uw = d / texW;
                                                    vh = h / texH;
                                                    break;
                                                case "up":
                                                    u = (boxU + d) / texW;
                                                    v = boxV / texH;
                                                    uw = w / texW;
                                                    vh = d / texH;
                                                    break;
                                                case "down":
                                                    u = (boxU + d + w) / texW;
                                                    v = boxV / texH;
                                                    uw = w / texW;
                                                    vh = d / texH;
                                                    break;
                                                default:
                                                    continue;
                                            }
                                        }

                                        float[][] verts = new float[4][3];
                                        float[][] uvs = new float[4][2];
                                        float u2 = u + uw;
                                        float v2 = v + vh;
                                        switch (face) {
                                            case "north":
                                                verts[0] = new float[] {maxX, maxY, minZ};
                                                uvs[0] = new float[] {u, v};
                                                verts[1] = new float[] {minX, maxY, minZ};
                                                uvs[1] = new float[] {u2, v};
                                                verts[2] = new float[] {minX, minY, minZ};
                                                uvs[2] = new float[] {u2, v2};
                                                verts[3] = new float[] {maxX, minY, minZ};
                                                uvs[3] = new float[] {u, v2};
                                                break;
                                            case "south":
                                                verts[0] = new float[] {minX, maxY, maxZ};
                                                uvs[0] = new float[] {u, v};
                                                verts[1] = new float[] {maxX, maxY, maxZ};
                                                uvs[1] = new float[] {u2, v};
                                                verts[2] = new float[] {maxX, minY, maxZ};
                                                uvs[2] = new float[] {u2, v2};
                                                verts[3] = new float[] {minX, minY, maxZ};
                                                uvs[3] = new float[] {u, v2};
                                                break;
                                            case "east":
                                                verts[0] = new float[] {maxX, maxY, maxZ};
                                                uvs[0] = new float[] {u, v};
                                                verts[1] = new float[] {maxX, maxY, minZ};
                                                uvs[1] = new float[] {u2, v};
                                                verts[2] = new float[] {maxX, minY, minZ};
                                                uvs[2] = new float[] {u2, v2};
                                                verts[3] = new float[] {maxX, minY, maxZ};
                                                uvs[3] = new float[] {u, v2};
                                                break;
                                            case "west":
                                                verts[0] = new float[] {minX, maxY, minZ};
                                                uvs[0] = new float[] {u, v};
                                                verts[1] = new float[] {minX, maxY, maxZ};
                                                uvs[1] = new float[] {u2, v};
                                                verts[2] = new float[] {minX, minY, maxZ};
                                                uvs[2] = new float[] {u2, v2};
                                                verts[3] = new float[] {minX, minY, minZ};
                                                uvs[3] = new float[] {u, v2};
                                                break;
                                            case "up":
                                                verts[0] = new float[] {minX, maxY, minZ};
                                                uvs[0] = new float[] {u, v};
                                                verts[1] = new float[] {minX, maxY, maxZ};
                                                uvs[1] = new float[] {u, v2};
                                                verts[2] = new float[] {maxX, maxY, maxZ};
                                                uvs[2] = new float[] {u2, v2};
                                                verts[3] = new float[] {maxX, maxY, minZ};
                                                uvs[3] = new float[] {u2, v};
                                                break;
                                            case "down":
                                                verts[0] = new float[] {maxX, minY, minZ};
                                                uvs[0] = new float[] {u, v};
                                                verts[1] = new float[] {maxX, minY, maxZ};
                                                uvs[1] = new float[] {u, v2};
                                                verts[2] = new float[] {minX, minY, maxZ};
                                                uvs[2] = new float[] {u2, v2};
                                                verts[3] = new float[] {minX, minY, minZ};
                                                uvs[3] = new float[] {u2, v};
                                        }

                                        if (rotDeg == 90) {
                                            float[][] r = new float[4][2];
                                            r[0] = uvs[3];
                                            r[1] = uvs[0];
                                            r[2] = uvs[1];
                                            r[3] = uvs[2];
                                            uvs = r;
                                        } else if (rotDeg == 180) {
                                            float[][] r = new float[4][2];
                                            r[0] = uvs[2];
                                            r[1] = uvs[3];
                                            r[2] = uvs[0];
                                            r[3] = uvs[1];
                                            uvs = r;
                                        } else if (rotDeg == 270) {
                                            float[][] r = new float[4][2];
                                            r[0] = uvs[1];
                                            r[1] = uvs[2];
                                            r[2] = uvs[3];
                                            r[3] = uvs[0];
                                            uvs = r;
                                        }

                                        CosmeticPolygon poly =
                                                new CosmeticPolygon(
                                                        "pulse_poly_" + ++polyIdGen,
                                                        verts,
                                                        cpx,
                                                        cpy,
                                                        cpz,
                                                        crx,
                                                        cry,
                                                        crz,
                                                        uvs);
                                        poly.boneName = bname;
                                        poly.boneUuid = bname;
                                        poly.parentVanillaBone = parentVanillaBone;
                                        polygons.add(poly);
                                    }
                                }
                            }
                        }

                        for (JsonElement be : bonesArray) {
                            JsonObject box = be.getAsJsonObject();
                            String bnamex = box.has("name") ? box.get("name").getAsString() : "";
                            String parent =
                                    box.has("parent") ? box.get("parent").getAsString() : null;
                            if (parent != null
                                    && bones.containsKey(parent)
                                    && bones.containsKey(bnamex)) {
                                bones.get(parent).addChildBone(bones.get(bnamex));
                            }
                        }
                    }

                    String id = "pulse_" + defaultId;
                    CosmeticItem item =
                            new CosmeticItem(
                                    id,
                                    cleanName,
                                    cat,
                                    Collections.emptyList(),
                                    polygons,
                                    texture,
                                    parentVanillaBone);

                    for (ModelBone b : bones.values()) {
                        item.addBone(b);
                    }

                    if (root.has("animation") && root.get("animation").isJsonObject()) {
                        JsonObject animRoot = root.getAsJsonObject("animation");
                        if (animRoot.has("animations")
                                && animRoot.get("animations").isJsonObject()) {
                            JsonObject animsObj = animRoot.getAsJsonObject("animations");

                            for (Entry<String, JsonElement> entry : animsObj.entrySet()) {
                                String animName = entry.getKey();
                                JsonObject ao = entry.getValue().getAsJsonObject();
                                boolean loop = !ao.has("loop") || ao.get("loop").getAsBoolean();
                                float maxKeyTime = 0.0F;
                                List<BoneAnimator> animators = new ArrayList<>();
                                if (ao.has("bones") && ao.get("bones").isJsonObject()) {
                                    JsonObject bonesAnimObj = ao.getAsJsonObject("bones");

                                    for (Entry<String, JsonElement> bEntry :
                                            bonesAnimObj.entrySet()) {
                                        String boneName = bEntry.getKey();
                                        JsonObject box = bEntry.getValue().getAsJsonObject();
                                        BoneAnimator ba = new BoneAnimator(boneName, boneName);
                                        if (box.has("rotation")
                                                && box.get("rotation").isJsonObject()) {
                                            JsonObject rots = box.getAsJsonObject("rotation");

                                            for (Entry<String, JsonElement> timeEntry :
                                                    rots.entrySet()) {
                                                float time = Float.parseFloat(timeEntry.getKey());
                                                maxKeyTime = Math.max(maxKeyTime, time);
                                                float rx = 0.0F;
                                                float ry = 0.0F;
                                                float rz = 0.0F;
                                                if (timeEntry.getValue().isJsonArray()) {
                                                    JsonArray rarr =
                                                            timeEntry.getValue().getAsJsonArray();
                                                    rx = -rarr.get(0).getAsFloat();
                                                    ry = -rarr.get(1).getAsFloat();
                                                    rz = rarr.get(2).getAsFloat();
                                                } else if (timeEntry.getValue().isJsonObject()) {
                                                    JsonObject ko =
                                                            timeEntry.getValue().getAsJsonObject();
                                                    JsonArray rarr =
                                                            ko.has("vector")
                                                                    ? ko.getAsJsonArray("vector")
                                                                    : (ko.has("post")
                                                                            ? ko.getAsJsonArray(
                                                                                    "post")
                                                                            : (ko.has("pre")
                                                                                    ? ko
                                                                                            .getAsJsonArray(
                                                                                                    "pre")
                                                                                    : null));
                                                    if (rarr != null && rarr.size() >= 3) {
                                                        rx = -rarr.get(0).getAsFloat();
                                                        ry = -rarr.get(1).getAsFloat();
                                                        rz = rarr.get(2).getAsFloat();
                                                    }
                                                }

                                                ba.addRotationKeyframe(
                                                        new Keyframe(time, rx, ry, rz, "linear"));
                                            }
                                        }

                                        if (box.has("position")
                                                && box.get("position").isJsonObject()) {
                                            JsonObject poss = box.getAsJsonObject("position");

                                            for (Entry<String, JsonElement> timeEntry :
                                                    poss.entrySet()) {
                                                float time = Float.parseFloat(timeEntry.getKey());
                                                maxKeyTime = Math.max(maxKeyTime, time);
                                                float px = 0.0F;
                                                float py = 0.0F;
                                                float pz = 0.0F;
                                                if (timeEntry.getValue().isJsonArray()) {
                                                    JsonArray parr =
                                                            timeEntry.getValue().getAsJsonArray();
                                                    px = -parr.get(0).getAsFloat() * jscale;
                                                    py = parr.get(1).getAsFloat() * jscale;
                                                    pz = parr.get(2).getAsFloat() * jscale;
                                                } else if (timeEntry.getValue().isJsonObject()) {
                                                    JsonObject ko =
                                                            timeEntry.getValue().getAsJsonObject();
                                                    JsonArray parr =
                                                            ko.has("vector")
                                                                    ? ko.getAsJsonArray("vector")
                                                                    : (ko.has("post")
                                                                            ? ko.getAsJsonArray(
                                                                                    "post")
                                                                            : (ko.has("pre")
                                                                                    ? ko
                                                                                            .getAsJsonArray(
                                                                                                    "pre")
                                                                                    : null));
                                                    if (parr != null && parr.size() >= 3) {
                                                        px = -parr.get(0).getAsFloat() * jscale;
                                                        py = parr.get(1).getAsFloat() * jscale;
                                                        pz = parr.get(2).getAsFloat() * jscale;
                                                    }
                                                }

                                                ba.addPositionKeyframe(
                                                        new Keyframe(time, px, py, pz, "linear"));
                                            }
                                        }

                                        animators.add(ba);
                                    }
                                }

                                float length =
                                        ao.has("animation_length")
                                                ? ao.get("animation_length").getAsFloat()
                                                : (maxKeyTime > 0.0F ? maxKeyTime : 2.0F);
                                ModelAnimation ma = new ModelAnimation(animName, length, loop);

                                for (BoneAnimator bax : animators) {
                                    ma.addAnimator(bax);
                                }

                                item.addAnimation(ma);
                            }
                        }
                    }

                    CosmeticAnimationEngine.ensureDefaultAnimations(item);
                    return item;
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } catch (Exception var86) {
            System.err.println("[Diadlo client] Failed parsing Pulse cosmetic: " + var86.getMessage());
            return null;
        }
    }

    private static float[] parseFloatArray(JsonObject obj, String name, float[] def) {
        if (!obj.has(name)) {
            return def;
        } else {
            JsonArray arr = obj.getAsJsonArray(name);
            float[] res = new float[arr.size()];

            for (int i = 0; i < arr.size(); i++) {
                res[i] = arr.get(i).getAsFloat();
            }

            return res;
        }
    }
}
