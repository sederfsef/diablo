package diadlo.cosmetic.pulse.geo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.HashMap;

public class GeoModelParser {
    public static GeoModel parse(String jsonStr) {
        try {
            JsonObject root = JsonParser.parseString(jsonStr).getAsJsonObject();
            return parseModel(root);
        } catch (Exception var2) {
            System.err.println("[Diadlo client] Failed to parse Bedrock model: " + var2.getMessage());
            return null;
        }
    }

    private static GeoModel parseModel(JsonObject root) {
        JsonArray geomArray = root.getAsJsonArray("minecraft:geometry");
        if (geomArray != null && !geomArray.isEmpty()) {
            JsonObject geom = geomArray.get(0).getAsJsonObject();
            JsonObject desc = geom.getAsJsonObject("description");
            int texW = desc.has("texture_width") ? desc.get("texture_width").getAsInt() : 64;
            int texH = desc.has("texture_height") ? desc.get("texture_height").getAsInt() : 64;
            GeoModel model = new GeoModel();
            model.textureWidth = texW;
            model.textureHeight = texH;
            JsonArray bonesArray = geom.getAsJsonArray("bones");
            if (bonesArray != null) {
                HashMap<String, GeoBone> boneMap = new HashMap<>();

                for (JsonElement elem : bonesArray) {
                    JsonObject bo = elem.getAsJsonObject();
                    GeoBone bone = parseBone(bo, texW, texH);
                    boneMap.put(bone.name, bone);
                }

                for (JsonElement elem : bonesArray) {
                    JsonObject bo = elem.getAsJsonObject();
                    String bname = bo.get("name").getAsString();
                    GeoBone bone = boneMap.get(bname);
                    if (bo.has("parent")) {
                        String parentName = bo.get("parent").getAsString();
                        GeoBone parent = boneMap.get(parentName);
                        if (parent != null) {
                            parent.childBones.add(bone);
                            bone.parent = parent;
                        }
                    } else {
                        model.topLevelBones.add(bone);
                    }
                }
            }

            return model;
        } else {
            System.err.println("[Diadlo client] No minecraft:geometry found in model");
            return null;
        }
    }

    private static GeoBone parseBone(JsonObject bo, int texW, int texH) {
        String name = bo.get("name").getAsString();
        GeoBone bone = new GeoBone(name);
        if (bo.has("pivot")) {
            JsonArray pa = bo.getAsJsonArray("pivot");
            bone.rotationPointX = -pa.get(0).getAsFloat();
            bone.rotationPointY = pa.get(1).getAsFloat();
            bone.rotationPointZ = pa.get(2).getAsFloat();
        }

        if (bo.has("rotation")) {
            JsonArray ra = bo.getAsJsonArray("rotation");
            bone.setRotationX((float) Math.toRadians(-ra.get(0).getAsFloat()));
            bone.setRotationY((float) Math.toRadians(-ra.get(1).getAsFloat()));
            bone.setRotationZ((float) Math.toRadians(ra.get(2).getAsFloat()));
        }

        if (bo.has("cubes")) {
            for (JsonElement ce : bo.getAsJsonArray("cubes")) {
                JsonObject co = ce.getAsJsonObject();
                GeoCube cube = parseCube(co, texW, texH);
                bone.childCubes.add(cube);
            }
        }

        return bone;
    }

    private static GeoCube parseCube(JsonObject co, int texW, int texH) {
        float[] orig = parseFloatArray(co, "origin", new float[] {0.0F, 0.0F, 0.0F});
        float[] sz = parseFloatArray(co, "size", new float[] {1.0F, 1.0F, 1.0F});
        float[] piv = parseFloatArray(co, "pivot", (float[]) orig.clone());
        float[] rot = parseFloatArray(co, "rotation", new float[] {0.0F, 0.0F, 0.0F});
        float inf = co.has("inflate") ? co.get("inflate").getAsFloat() : 0.0F;
        boolean mirror = co.has("mirror") && co.get("mirror").getAsBoolean();
        GeoCube cube = new GeoCube(sz[0], sz[1], sz[2]);
        cube.pivot = new Vec3F(-piv[0], piv[1], piv[2]);
        cube.rotation =
                new Vec3F(
                        (float) Math.toRadians(-rot[0]),
                        (float) Math.toRadians(-rot[1]),
                        (float) Math.toRadians(rot[2]));
        cube.inflate = inf;
        cube.mirror = mirror;
        buildCubeQuads(cube, orig, sz, inf, mirror, co, texW, texH);
        return cube;
    }

    private static void buildCubeQuads(
            GeoCube cube,
            float[] orig,
            float[] sz,
            float inf,
            boolean mirror,
            JsonObject co,
            int texW,
            int texH) {
        float ox = orig[0] - inf;
        float oy = orig[1] - inf;
        float oz = orig[2] - inf;
        float sx = sz[0] + inf * 2.0F;
        float sy = sz[1] + inf * 2.0F;
        float szz = sz[2] + inf * 2.0F;
        float boxU = 0.0F;
        float boxV = 0.0F;
        boolean isPerFace = false;
        JsonObject uvObj = null;
        if (co.has("uv")) {
            JsonElement uvElem = co.get("uv");
            if (uvElem.isJsonArray()) {
                JsonArray uva = uvElem.getAsJsonArray();
                boxU = uva.get(0).getAsFloat();
                boxV = uva.get(1).getAsFloat();
            } else if (uvElem.isJsonObject()) {
                isPerFace = true;
                uvObj = uvElem.getAsJsonObject();
            }
        }

        float minX = -(ox + sx) / 16.0F;
        float minY = oy / 16.0F;
        float minZ = oz / 16.0F;
        float maxX = -ox / 16.0F;
        float maxY = (oy + sy) / 16.0F;
        float maxZ = (oz + szz) / 16.0F;
        if (isPerFace && uvObj != null) {
            cube.quads[0] =
                    buildQuadPerFace(
                            uvObj, "west", minX, minY, minZ, minX, maxY, maxZ, -1.0F, 0.0F, 0.0F,
                            texW, texH);
            cube.quads[1] =
                    buildQuadPerFace(
                            uvObj, "east", maxX, minY, minZ, maxX, maxY, maxZ, 1.0F, 0.0F, 0.0F,
                            texW, texH);
            cube.quads[2] =
                    buildQuadPerFace(
                            uvObj, "down", minX, minY, minZ, maxX, minY, maxZ, 0.0F, -1.0F, 0.0F,
                            texW, texH);
            cube.quads[3] =
                    buildQuadPerFace(
                            uvObj, "up", minX, maxY, minZ, maxX, maxY, maxZ, 0.0F, 1.0F, 0.0F, texW,
                            texH);
            cube.quads[4] =
                    buildQuadPerFace(
                            uvObj, "north", minX, minY, minZ, maxX, maxY, minZ, 0.0F, 0.0F, -1.0F,
                            texW, texH);
            cube.quads[5] =
                    buildQuadPerFace(
                            uvObj, "south", minX, minY, maxZ, maxX, maxY, maxZ, 0.0F, 0.0F, 1.0F,
                            texW, texH);
        } else {
            cube.quads[0] =
                    buildQuadBox(
                            minX, minY, minZ, minX, maxY, maxZ, -1.0F, 0.0F, 0.0F, boxU, boxV, szz,
                            sy, sx, texW, texH, "west");
            cube.quads[1] =
                    buildQuadBox(
                            maxX, minY, minZ, maxX, maxY, maxZ, 1.0F, 0.0F, 0.0F, boxU, boxV, szz,
                            sy, sx, texW, texH, "east");
            cube.quads[2] =
                    buildQuadBox(
                            minX, minY, minZ, maxX, minY, maxZ, 0.0F, -1.0F, 0.0F, boxU, boxV, szz,
                            sy, sx, texW, texH, "down");
            cube.quads[3] =
                    buildQuadBox(
                            minX, maxY, minZ, maxX, maxY, maxZ, 0.0F, 1.0F, 0.0F, boxU, boxV, szz,
                            sy, sx, texW, texH, "up");
            cube.quads[4] =
                    buildQuadBox(
                            minX, minY, minZ, maxX, maxY, minZ, 0.0F, 0.0F, -1.0F, boxU, boxV, szz,
                            sy, sx, texW, texH, "north");
            cube.quads[5] =
                    buildQuadBox(
                            minX, minY, maxZ, maxX, maxY, maxZ, 0.0F, 0.0F, 1.0F, boxU, boxV, szz,
                            sy, sx, texW, texH, "south");
        }
    }

    private static GeoQuad buildQuadPerFace(
            JsonObject uvObj,
            String face,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float nx,
            float ny,
            float nz,
            int texW,
            int texH) {
        if (!uvObj.has(face)) {
            return null;
        } else {
            JsonObject fo = uvObj.getAsJsonObject(face);
            JsonArray uva = fo.getAsJsonArray("uv");
            JsonArray uvsza = fo.getAsJsonArray("uv_size");
            float u = uva.get(0).getAsFloat() / texW;
            float v = uva.get(1).getAsFloat() / texH;
            float uw = uvsza.get(0).getAsFloat() / texW;
            float vh = uvsza.get(1).getAsFloat() / texH;
            GeoVertex[] verts = buildFaceVertices(face, x1, y1, z1, x2, y2, z2, u, v, uw, vh);
            return new GeoQuad(verts, nx, ny, nz);
        }
    }

    private static GeoQuad buildQuadBox(
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float nx,
            float ny,
            float nz,
            float boxU,
            float boxV,
            float szz,
            float sy,
            float sx,
            float texW,
            float texH,
            String face) {
        float u;
        float v;
        float uw;
        float vh;
        switch (face) {
            case "north":
                u = (boxU + szz) / texW;
                v = (boxV + szz) / texH;
                uw = sx / texW;
                vh = sy / texH;
                break;
            case "south":
                u = (boxU + szz + sx + szz) / texW;
                v = (boxV + szz) / texH;
                uw = sx / texW;
                vh = sy / texH;
                break;
            case "east":
                u = boxU / texW;
                v = (boxV + szz) / texH;
                uw = szz / texW;
                vh = sy / texH;
                break;
            case "west":
                u = (boxU + szz + sx) / texW;
                v = (boxV + szz) / texH;
                uw = szz / texW;
                vh = sy / texH;
                break;
            case "up":
                u = (boxU + szz) / texW;
                v = boxV / texH;
                uw = sx / texW;
                vh = szz / texH;
                break;
            case "down":
                u = (boxU + szz + sx) / texW;
                v = boxV / texH;
                uw = sx / texW;
                vh = szz / texH;
                break;
            default:
                u = 0.0F;
                v = 0.0F;
                uw = 0.0F;
                vh = 0.0F;
        }

        GeoVertex[] verts = buildFaceVertices(face, x1, y1, z1, x2, y2, z2, u, v, uw, vh);
        return new GeoQuad(verts, nx, ny, nz);
    }

    private static GeoVertex[] buildFaceVertices(
            String face,
            float minX,
            float minY,
            float minZ,
            float maxX,
            float maxY,
            float maxZ,
            float u,
            float v,
            float uw,
            float vh) {
        GeoVertex[] verts = new GeoVertex[4];
        float u2 = u + uw;
        float v2 = v + vh;
        switch (face) {
            case "north":
                verts[0] = new GeoVertex(maxX, maxY, minZ, u, v);
                verts[1] = new GeoVertex(minX, maxY, minZ, u2, v);
                verts[2] = new GeoVertex(minX, minY, minZ, u2, v2);
                verts[3] = new GeoVertex(maxX, minY, minZ, u, v2);
                break;
            case "south":
                verts[0] = new GeoVertex(minX, maxY, maxZ, u, v);
                verts[1] = new GeoVertex(maxX, maxY, maxZ, u2, v);
                verts[2] = new GeoVertex(maxX, minY, maxZ, u2, v2);
                verts[3] = new GeoVertex(minX, minY, maxZ, u, v2);
                break;
            case "east":
                verts[0] = new GeoVertex(maxX, maxY, maxZ, u, v);
                verts[1] = new GeoVertex(maxX, maxY, minZ, u2, v);
                verts[2] = new GeoVertex(maxX, minY, minZ, u2, v2);
                verts[3] = new GeoVertex(maxX, minY, maxZ, u, v2);
                break;
            case "west":
                verts[0] = new GeoVertex(minX, maxY, minZ, u, v);
                verts[1] = new GeoVertex(minX, maxY, maxZ, u2, v);
                verts[2] = new GeoVertex(minX, minY, maxZ, u2, v2);
                verts[3] = new GeoVertex(minX, minY, minZ, u, v2);
                break;
            case "up":
                verts[0] = new GeoVertex(minX, maxY, minZ, u, v);
                verts[1] = new GeoVertex(minX, maxY, maxZ, u, v2);
                verts[2] = new GeoVertex(maxX, maxY, maxZ, u2, v2);
                verts[3] = new GeoVertex(maxX, maxY, minZ, u2, v);
                break;
            case "down":
                verts[0] = new GeoVertex(maxX, minY, minZ, u, v);
                verts[1] = new GeoVertex(maxX, minY, maxZ, u, v2);
                verts[2] = new GeoVertex(minX, minY, maxZ, u2, v2);
                verts[3] = new GeoVertex(minX, minY, minZ, u2, v);
        }

        return verts;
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
