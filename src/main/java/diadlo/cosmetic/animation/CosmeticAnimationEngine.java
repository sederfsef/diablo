package diadlo.cosmetic.animation;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import diadlo.cosmetic.CosmeticCategory;
import diadlo.cosmetic.CosmeticCube;
import diadlo.cosmetic.CosmeticItem;
import diadlo.cosmetic.CosmeticPolygon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CosmeticAnimationEngine {
    private static final float SCALE = 0.0625F;
    public static final float BODY_PIVOT_Y = 24.0F;

    public static List<ModelAnimation> selectAnimations(
            CosmeticItem item,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving,
            boolean isSneaking,
            float verticalVelocity) {
        List<ModelAnimation> out = new ArrayList<>(3);
        if (item == null) {
            return out;
        } else {
            if (item.getCategory() == CosmeticCategory.WINGS) {
                ModelAnimation flightAnim =
                        firstOf(item, "elytra", "fly", "flying", "moving", "sprint", "walk");
                if (flightAnim != null) {
                    addIfNotNull(out, flightAnim);
                    return out;
                }
            }

            if (item.getCategory() == CosmeticCategory.PETS) {
                if (isGliding) {
                    ModelAnimation a =
                            firstOf(item, "elytra", "flying", "fly", "swimming", "main", "idle");
                    if (a != null) {
                        addIfNotNull(out, a);
                        return out;
                    }
                } else if (isSprinting) {
                    ModelAnimation a =
                            firstOf(
                                    item, "run", "running", "moving", "flying", "fly", "main",
                                    "idle");
                    if (a != null) {
                        addIfNotNull(out, a);
                        return out;
                    }
                } else if (isMoving) {
                    ModelAnimation a =
                            firstOf(item, "moving", "run", "walk", "flying", "fly", "main", "idle");
                    if (a != null) {
                        addIfNotNull(out, a);
                        return out;
                    }
                }

                ModelAnimation idle =
                        firstOf(item, "main", "idle", "afk", "flying", "fly", "anim", "animation");
                if (idle != null) {
                    addIfNotNull(out, idle);
                    return out;
                }
            }

            if (isGliding) {
                ModelAnimation main;
                if (verticalVelocity > 0.15F) {
                    main = firstOf(item, "elytra_up", "fly", "flying", "elytra");
                } else if (verticalVelocity < -0.35F) {
                    main = firstOf(item, "elytra_down", "elytradown", "fly", "elytra");
                } else {
                    main = firstOf(item, "elytra", "fly", "flying", "swimming", "swimmings");
                }

                addIfNotNull(out, main);
                addIfNotNull(out, firstOf(item, "elytra_tail"));
            } else {
                if (isSneaking) {
                    addIfNotNull(out, firstOf(item, "sneak", "crouch"));
                }

                if (isSprinting) {
                    addIfNotNull(
                            out,
                            firstOf(item, "sprint", "run", "running", "moving", "walk", "walking"));
                } else if (isMoving) {
                    addIfNotNull(out, firstOf(item, "walk", "walking", "moving", "run", "running"));
                }

                if (out.isEmpty()) {
                    addIfNotNull(
                            out,
                            firstOf(
                                    item,
                                    "idle",
                                    "idling",
                                    "main",
                                    "afk",
                                    "anim",
                                    "animation",
                                    "gui",
                                    "wingsclosed"));
                    addIfNotNull(out, firstOf(item, "tail_idle"));
                }
            }

            if (out.isEmpty() && !item.getAnimations().isEmpty()) {
                out.add(item.getAnimations().get(0));
            }

            return out;
        }
    }

    public static ModelAnimation firstOf(CosmeticItem item, String... names) {
        for (String name : names) {
            ModelAnimation a = item.getAnimation(name);
            if (a != null) {
                return a;
            }
        }

        return null;
    }

    private static void addIfNotNull(List<ModelAnimation> list, ModelAnimation anim) {
        if (anim != null) {
            list.add(anim);
        }
    }

    public static Matrix4f buildBoneMatrix(
            ModelBone target,
            CosmeticItem item,
            List<ModelAnimation> anims,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving) {
        List<ModelBone> chain = new ArrayList<>();

        for (ModelBone cur = target; cur != null; cur = cur.parent) {
            chain.add(cur);
        }

        Matrix4f global = new Matrix4f();
        Matrix4f local = new Matrix4f();

        for (int i = chain.size() - 1; i >= 0; i--) {
            ModelBone b = chain.get(i);
            float ox = b.originX;
            float oy = b.originY;
            float oz = b.originZ;
            float rx = b.defaultRotX;
            float ry = b.defaultRotY;
            float rz = b.defaultRotZ;
            float px = 0.0F;
            float py = 0.0F;
            float pz = 0.0F;
            float sx = 1.0F;
            float sy = 1.0F;
            float sz = 1.0F;
            boolean animated = false;
            if (anims != null) {
                for (ModelAnimation anim : anims) {
                    BoneAnimator ba = anim.getAnimatorFor(b);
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

                        animated = r != null || p != null || s != null;
                        break;
                    }
                }
            }

            if (!animated) {
                float[] pose =
                        proceduralPose(b, category, animTime, isGliding, isSprinting, isMoving);
                rx += pose[0];
                ry += pose[1];
                rz += pose[2];
            }

            local.identity();
            local.translate(ox + px, oy + py, oz + pz);
            if (rx != 0.0F || ry != 0.0F || rz != 0.0F) {
                local.rotateXYZ(
                        (float) Math.toRadians(rx),
                        (float) Math.toRadians(ry),
                        (float) Math.toRadians(rz));
            }

            if (sx != 1.0F || sy != 1.0F || sz != 1.0F) {
                local.scale(sx, sy, sz);
            }

            local.translate(-ox, -oy, -oz);
            global.mul(local);
        }

        return global;
    }

    private static float[] proceduralPose(
            ModelBone b,
            CosmeticCategory category,
            float animTime,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving) {
        return new float[] {0.0F, 0.0F, 0.0F};
    }

    private static Matrix4f buildElementRotation(
            float ox, float oy, float oz, float rx, float ry, float rz) {
        Matrix4f m = new Matrix4f();
        m.translate(ox, oy, oz);
        m.rotateXYZ(
                (float) Math.toRadians(rx), (float) Math.toRadians(ry), (float) Math.toRadians(rz));
        m.translate(-ox, -oy, -oz);
        return m;
    }

    private static ModelBone resolveBone(CosmeticItem item, String boneUuid, String boneName) {
        ModelBone bone = null;
        if (boneUuid != null) {
            bone = item.getBone(boneUuid);
        }

        if (bone == null && boneName != null) {
            bone = item.getBone(boneName);
        }

        return bone;
    }

    private static float zOffsetFor(CosmeticCategory category) {
        return category != CosmeticCategory.BACK && category != CosmeticCategory.WINGS
                ? 0.0F
                : 0.125F;
    }

    public static float[][] transformCubeVerticesBB(
            CosmeticCube cube,
            CosmeticItem item,
            List<ModelAnimation> anims,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving) {
        ModelBone bone = resolveBone(item, cube.boneUuid, cube.boneName);
        Matrix4f boneMat =
                buildBoneMatrix(
                        bone, item, anims, animTime, category, isGliding, isSprinting, isMoving);
        Matrix4f elemMat =
                buildElementRotation(
                        cube.originX, cube.originY, cube.originZ, cube.rotX, cube.rotY, cube.rotZ);
        float[][] base =
                new float[][] {
                    {cube.x1, cube.y1, cube.z1},
                    {cube.x2, cube.y1, cube.z1},
                    {cube.x2, cube.y2, cube.z1},
                    {cube.x1, cube.y2, cube.z1},
                    {cube.x1, cube.y1, cube.z2},
                    {cube.x2, cube.y1, cube.z2},
                    {cube.x2, cube.y2, cube.z2},
                    {cube.x1, cube.y2, cube.z2}
                };
        float[][] result = new float[8][3];
        Vector3f pt = new Vector3f();

        for (int i = 0; i < 8; i++) {
            pt.set(base[i][0], base[i][1], base[i][2]);
            elemMat.transformPosition(pt);
            boneMat.transformPosition(pt);
            result[i][0] = pt.x;
            result[i][1] = pt.y;
            result[i][2] = pt.z;
        }

        return result;
    }

    public static float[][] transformCubeVerticesBB(
            CosmeticCube cube,
            CosmeticItem item,
            List<ModelAnimation> anims,
            float animTime,
            CosmeticCategory category) {
        return transformCubeVerticesBB(cube, item, anims, animTime, category, false, false, false);
    }

    public static float[][] transformPolygonVerticesBB(
            CosmeticPolygon poly,
            CosmeticItem item,
            List<ModelAnimation> anims,
            float animTime,
            CosmeticCategory category) {
        return transformPolygonVerticesBB(
                poly, item, anims, animTime, category, false, false, false);
    }

    public static float[][] transformPolygonVerticesBB(
            CosmeticPolygon poly,
            CosmeticItem item,
            List<ModelAnimation> anims,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving) {
        float[][] v = poly.localVertices;
        int count = v.length;
        ModelBone bone = resolveBone(item, poly.boneUuid, poly.boneName);
        Matrix4f boneMat =
                buildBoneMatrix(
                        bone, item, anims, animTime, category, isGliding, isSprinting, isMoving);
        Matrix4f elemMat =
                buildElementRotation(poly.ox, poly.oy, poly.oz, poly.rx, poly.ry, poly.rz);
        float[][] result = new float[count][3];
        Vector3f pt = new Vector3f();

        for (int i = 0; i < count; i++) {
            pt.set(v[i][0], v[i][1], v[i][2]);
            elemMat.transformPosition(pt);
            boneMat.transformPosition(pt);
            result[i][0] = pt.x;
            result[i][1] = pt.y;
            result[i][2] = pt.z;
        }

        return result;
    }

    public static float[][] transformCubeVertices(
            CosmeticCube cube,
            CosmeticItem item,
            List<ModelAnimation> anims,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving) {
        float[][] bb =
                transformCubeVerticesBB(
                        cube, item, anims, animTime, category, isGliding, isSprinting, isMoving);
        return toModelSpace(bb, category, item);
    }

    public static float[][] transformPolygonVertices(
            CosmeticPolygon poly,
            CosmeticItem item,
            List<ModelAnimation> anims,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving) {
        float[][] bb =
                transformPolygonVerticesBB(
                        poly, item, anims, animTime, category, isGliding, isSprinting, isMoving);
        return toModelSpace(bb, category, item);
    }

    private static float[][] toModelSpace(
            float[][] bb, CosmeticCategory category, CosmeticItem item) {
        float zOffset = 0.0F;
        float yOffset = 0.0F;
        boolean isPulse =
                item != null
                        && item.getId() != null
                        && item.getId().toLowerCase().startsWith("pulse_");
        if (!isPulse) {
            zOffset = zOffsetFor(category);
            if (category == CosmeticCategory.WINGS && item != null && item.getId() != null) {
                String id = item.getId().toLowerCase();
                if (id.contains("charizard_y")) {
                    yOffset = -0.35F;
                } else if (!id.contains("lightfury") && !id.contains("enderdragon")) {
                    yOffset = -0.1F;
                } else {
                    yOffset = 0.14F;
                }
            }
        }

        float[][] out = new float[bb.length][3];

        for (int i = 0; i < bb.length; i++) {
            out[i][0] = -bb[i][0] * 0.0625F;
            out[i][1] = -(bb[i][1] - 24.0F) * 0.0625F + yOffset;
            out[i][2] = bb[i][2] * 0.0625F + zOffset;
        }

        return out;
    }

    public static float[][] transformCubeVertices(
            CosmeticCube cube,
            CosmeticItem item,
            ModelAnimation activeAnim,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving) {
        List<ModelAnimation> anims =
                activeAnim != null
                        ? Collections.singletonList(activeAnim)
                        : Collections.emptyList();
        return transformCubeVertices(
                cube, item, anims, animTime, category, isGliding, isSprinting, isMoving);
    }

    public static float[][] transformPolygonVertices(
            CosmeticPolygon poly,
            CosmeticItem item,
            ModelAnimation activeAnim,
            float animTime,
            CosmeticCategory category,
            boolean isGliding,
            boolean isSprinting,
            boolean isMoving) {
        List<ModelAnimation> anims =
                activeAnim != null
                        ? Collections.singletonList(activeAnim)
                        : Collections.emptyList();
        return transformPolygonVertices(
                poly, item, anims, animTime, category, isGliding, isSprinting, isMoving);
    }

    public static float[][] transformPolygonVertices(
            CosmeticPolygon poly,
            CosmeticItem item,
            ModelAnimation activeAnim,
            float animTime,
            CosmeticCategory category) {
        return transformPolygonVertices(
                poly, item, activeAnim, animTime, category, false, false, false);
    }

    public static float[][] transformCubeVertices(
            CosmeticCube cube,
            CosmeticItem item,
            ModelAnimation activeAnim,
            float animTime,
            CosmeticCategory category) {
        return transformCubeVertices(
                cube, item, activeAnim, animTime, category, false, false, false);
    }

    public static void ensureDefaultAnimations(CosmeticItem item) {
        if (item != null && item.getAnimations().isEmpty()) {
            CosmeticCategory cat = item.getCategory();
            if (cat == CosmeticCategory.WINGS) {
                if (isDragonModel(item)) {
                    generateDragonWingAnimations(item, 15.0F, 0.3F, 10.0F, 0.4F, 40.0F, false);
                } else {
                    generateWingAnimations(item);
                }
            } else if (cat == CosmeticCategory.BACK) {
                generateBackAnimations(item);
            } else if (cat == CosmeticCategory.HEAD) {
                generateHeadAnimations(item);
            }
        }
    }

    public static boolean isDragonModel(CosmeticItem item) {
        return item.getBone("LW") != null
                || item.getBone("RW") != null
                || item.getBone("two") != null
                || item.getBone("two2") != null;
    }

    private static void addRotKeyframe(
            ModelAnimation anim, ModelBone bone, float time, float rx, float ry, float rz) {
        BoneAnimator ba = anim.getAnimator(bone.name);
        if (ba == null) {
            ba = new BoneAnimator(bone.name, bone.uuid);
            anim.addAnimator(ba);
        }

        ba.addRotationKeyframe(new Keyframe(time, rx, ry, rz, "linear"));
    }

    public static void generateDragonWingAnimations(
            CosmeticItem item,
            float strength,
            float speed,
            float rotOffset,
            float curve,
            float groundRot,
            boolean invert) {
        ModelBone lw = item.getBone("LW");
        ModelBone rw = item.getBone("RW");
        ModelBone[] leftSegs =
                new ModelBone[] {
                    item.getBone("two"),
                    item.getBone("three"),
                    item.getBone("four"),
                    item.getBone("five"),
                    item.getBone("six"),
                    item.getBone("seven"),
                    item.getBone("eight")
                };
        ModelBone[] rightSegs =
                new ModelBone[] {
                    item.getBone("two2"),
                    item.getBone("three2"),
                    item.getBone("four2"),
                    item.getBone("five2"),
                    item.getBone("six2"),
                    item.getBone("seven2"),
                    item.getBone("eight2")
                };
        float[] mults = new float[] {1.0F, 2.0F, 3.0F, 3.0F, 3.0F, 3.0F, 3.0F};
        float flyCycle = (float) ((Math.PI * 2) / Math.max(0.05F, speed)) / 20.0F;
        ModelAnimation elytra = new ModelAnimation("elytra", flyCycle, 0);
        int steps = 16;

        for (int i = 0; i <= steps; i++) {
            float tSec = (float) i / steps * flyCycle;
            float timeTicks = tSec * 20.0F;
            float flapSin = (float) Math.sin(timeTicks * speed);
            float rl = -(flapSin * strength) * curve;
            float rr = flapSin * strength * curve;
            float lwRotY = rotOffset - flapSin * strength * (invert ? -1 : 1);
            float rwRotY = -rotOffset + flapSin * strength * (invert ? -1 : 1);
            if (lw != null) {
                addRotKeyframe(elytra, lw, tSec, 0.0F, lwRotY, 0.0F);
            }

            if (rw != null) {
                addRotKeyframe(elytra, rw, tSec, 0.0F, rwRotY, 0.0F);
            }

            for (int s = 0; s < leftSegs.length; s++) {
                if (leftSegs[s] != null) {
                    addRotKeyframe(elytra, leftSegs[s], tSec, 0.0F, rl * mults[s], 0.0F);
                }
            }

            for (int sx = 0; sx < rightSegs.length; sx++) {
                if (rightSegs[sx] != null) {
                    addRotKeyframe(elytra, rightSegs[sx], tSec, 0.0F, rr * mults[sx], 0.0F);
                }
            }
        }

        item.addAnimation(elytra);
        float walkCycle = 1.25F;
        ModelAnimation walk = new ModelAnimation("walk", walkCycle, 0);

        for (int i = 0; i <= steps; i++) {
            float tSecx = (float) i / steps * walkCycle;
            float walkSin = (float) Math.sin(tSecx * ((Math.PI * 2) / walkCycle));
            float capeX = walkSin * 14.0F;
            float rlx = -(capeX / 8.0F);
            float rrx = capeX / 8.0F;
            if (lw != null) {
                addRotKeyframe(walk, lw, tSecx, capeX / 8.0F, rotOffset - capeX / 8.0F, groundRot);
            }

            if (rw != null) {
                addRotKeyframe(
                        walk, rw, tSecx, capeX / 8.0F, -rotOffset + capeX / 8.0F, -groundRot);
            }

            float[] walkMults = new float[] {1.0F, 1.5F, 2.0F, 3.5F, 5.0F, 6.5F, 8.0F};

            for (int sxx = 0; sxx < leftSegs.length; sxx++) {
                if (leftSegs[sxx] != null) {
                    addRotKeyframe(walk, leftSegs[sxx], tSecx, 0.0F, rlx * walkMults[sxx], 0.0F);
                }
            }

            for (int sxxx = 0; sxxx < rightSegs.length; sxxx++) {
                if (rightSegs[sxxx] != null) {
                    addRotKeyframe(walk, rightSegs[sxxx], tSecx, 0.0F, rrx * walkMults[sxxx], 0.0F);
                }
            }
        }

        item.addAnimation(walk);
        float sprintCycle = 0.8F;
        ModelAnimation sprint = new ModelAnimation("sprint", sprintCycle, 0);

        for (int i = 0; i <= steps; i++) {
            float tSecxx = (float) i / steps * sprintCycle;
            float sprintSin = (float) Math.sin(tSecxx * ((Math.PI * 2) / sprintCycle));
            float capeXx = sprintSin * 24.0F;
            float rlxx = -(capeXx / 8.0F);
            float rrxx = capeXx / 8.0F;
            if (lw != null) {
                addRotKeyframe(
                        sprint, lw, tSecxx, capeXx / 8.0F, rotOffset - capeXx / 8.0F, groundRot);
            }

            if (rw != null) {
                addRotKeyframe(
                        sprint, rw, tSecxx, capeXx / 8.0F, -rotOffset + capeXx / 8.0F, -groundRot);
            }

            float[] sprintMults = new float[] {1.0F, 1.5F, 2.0F, 3.5F, 5.0F, 6.5F, 8.0F};

            for (int sxxxx = 0; sxxxx < leftSegs.length; sxxxx++) {
                if (leftSegs[sxxxx] != null) {
                    addRotKeyframe(
                            sprint, leftSegs[sxxxx], tSecxx, 0.0F, rlxx * sprintMults[sxxxx], 0.0F);
                }
            }

            for (int sxxxxx = 0; sxxxxx < rightSegs.length; sxxxxx++) {
                if (rightSegs[sxxxxx] != null) {
                    addRotKeyframe(
                            sprint,
                            rightSegs[sxxxxx],
                            tSecxx,
                            0.0F,
                            rrxx * sprintMults[sxxxxx],
                            0.0F);
                }
            }
        }

        item.addAnimation(sprint);
        float idleCycle = 2.5F;
        ModelAnimation idle = new ModelAnimation("idle", idleCycle, 0);

        for (int i = 0; i <= steps; i++) {
            float tSecxxx = (float) i / steps * idleCycle;
            float breath = (float) Math.sin(tSecxxx * ((Math.PI * 2) / idleCycle)) * 2.5F;
            if (lw != null) {
                addRotKeyframe(
                        idle,
                        lw,
                        tSecxxx,
                        breath * 0.3F,
                        rotOffset + breath * 0.5F,
                        groundRot + breath);
            }

            if (rw != null) {
                addRotKeyframe(
                        idle,
                        rw,
                        tSecxxx,
                        breath * 0.3F,
                        -rotOffset - breath * 0.5F,
                        -groundRot - breath);
            }

            for (int sxxxxxx = 0; sxxxxxx < leftSegs.length; sxxxxxx++) {
                if (leftSegs[sxxxxxx] != null) {
                    addRotKeyframe(idle, leftSegs[sxxxxxx], tSecxxx, 0.0F, breath * 0.8F, 0.0F);
                }
            }

            for (int sxxxxxxx = 0; sxxxxxxx < rightSegs.length; sxxxxxxx++) {
                if (rightSegs[sxxxxxxx] != null) {
                    addRotKeyframe(idle, rightSegs[sxxxxxxx], tSecxxx, 0.0F, -breath * 0.8F, 0.0F);
                }
            }
        }

        item.addAnimation(idle);
        ModelAnimation crouch = new ModelAnimation("crouch", 0.5F, 2);
        if (lw != null) {
            addRotKeyframe(crouch, lw, 0.0F, 0.0F, rotOffset, 0.0F);
        }

        if (rw != null) {
            addRotKeyframe(crouch, rw, 0.0F, 0.0F, -rotOffset, 0.0F);
        }

        item.addAnimation(crouch);
    }

    private static void generateWingAnimations(CosmeticItem item) {
        List<ModelBone> rightWings = new ArrayList<>();
        List<ModelBone> leftWings = new ArrayList<>();

        for (ModelBone b : item.getBones().values()) {
            String n = b.name != null ? b.name.toLowerCase() : "";
            if (n.equals("rw")
                    || n.contains("rightwing")
                    || n.contains("wingright")
                    || n.contains("wing_r")
                    || n.contains("wingr")) {
                rightWings.add(b);
            } else if (n.equals("lw")
                    || n.contains("leftwing")
                    || n.contains("wingleft")
                    || n.contains("wing_l")
                    || n.contains("wingl")) {
                leftWings.add(b);
            }
        }

        if (!rightWings.isEmpty() || !leftWings.isEmpty()) {
            ModelAnimation idle = new ModelAnimation("idle", 2.0F, 0);

            for (ModelBone r : rightWings) {
                BoneAnimator ba = new BoneAnimator(r.name, r.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 20.0F, 25.0F, 25.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 28.0F, 38.0F, 42.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 20.0F, 25.0F, 25.0F, "linear"));
                idle.addAnimator(ba);
            }

            for (ModelBone l : leftWings) {
                BoneAnimator ba = new BoneAnimator(l.name, l.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 20.0F, -25.0F, -25.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 28.0F, -38.0F, -42.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 20.0F, -25.0F, -25.0F, "linear"));
                idle.addAnimator(ba);
            }

            item.addAnimation(idle);
            ModelAnimation walk = new ModelAnimation("walk", 1.25F, 0);

            for (ModelBone r : rightWings) {
                BoneAnimator ba = new BoneAnimator(r.name, r.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 24.0F, 28.0F, 20.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.31F, 33.0F, 40.0F, 41.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.63F, 27.0F, 35.0F, 38.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.94F, 33.0F, 40.0F, 41.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.25F, 24.0F, 28.0F, 20.0F, "linear"));
                walk.addAnimator(ba);
            }

            for (ModelBone l : leftWings) {
                BoneAnimator ba = new BoneAnimator(l.name, l.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 24.0F, -28.0F, -20.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.31F, 33.0F, -40.0F, -41.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.63F, 27.0F, -35.0F, -38.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.94F, 33.0F, -40.0F, -41.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.25F, 24.0F, -28.0F, -20.0F, "linear"));
                walk.addAnimator(ba);
            }

            item.addAnimation(walk);
            ModelAnimation sprint = new ModelAnimation("sprint", 0.8F, 0);

            for (ModelBone r : rightWings) {
                BoneAnimator ba = new BoneAnimator(r.name, r.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 25.0F, 25.0F, 15.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.4F, 40.0F, 52.0F, 60.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.8F, 25.0F, 25.0F, 15.0F, "linear"));
                sprint.addAnimator(ba);
            }

            for (ModelBone l : leftWings) {
                BoneAnimator ba = new BoneAnimator(l.name, l.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 25.0F, -25.0F, -15.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.4F, 40.0F, -52.0F, -60.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.8F, 25.0F, -25.0F, -15.0F, "linear"));
                sprint.addAnimator(ba);
            }

            item.addAnimation(sprint);
            ModelAnimation elytra = new ModelAnimation("elytra", 2.0F, 0);

            for (ModelBone r : rightWings) {
                BoneAnimator ba = new BoneAnimator(r.name, r.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, 30.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.5F, 0.0F, 18.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 0.0F, 7.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.5F, 0.0F, 18.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 0.0F, 30.0F, 0.0F, "linear"));
                elytra.addAnimator(ba);
            }

            for (ModelBone l : leftWings) {
                BoneAnimator ba = new BoneAnimator(l.name, l.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, -30.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.5F, 0.0F, -18.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 0.0F, -7.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.5F, 0.0F, -18.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 0.0F, -30.0F, 0.0F, "linear"));
                elytra.addAnimator(ba);
            }

            item.addAnimation(elytra);
            ModelAnimation crouch = new ModelAnimation("crouch", 0.5F, 2);

            for (ModelBone r : rightWings) {
                BoneAnimator ba = new BoneAnimator(r.name, r.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, 27.5F, 0.0F, "linear"));
                crouch.addAnimator(ba);
            }

            for (ModelBone l : leftWings) {
                BoneAnimator ba = new BoneAnimator(l.name, l.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, -27.5F, 0.0F, "linear"));
                crouch.addAnimator(ba);
            }

            item.addAnimation(crouch);
        }
    }

    private static void generateBackAnimations(CosmeticItem item) {
        ModelBone pe1 = null;
        ModelBone pe2 = null;
        ModelBone tt = null;
        ModelBone bp = null;

        for (ModelBone b : item.getBones().values()) {
            String n = b.name != null ? b.name.toLowerCase() : "";
            if (n.equals("pe1") || n.contains("ear1") || n.contains("leftear")) {
                pe1 = b;
            }

            if (n.equals("pe2") || n.contains("ear2") || n.contains("rightear")) {
                pe2 = b;
            }

            if (n.equals("tt") || n.contains("tail")) {
                tt = b;
            }

            if (n.equals("main") || n.equals("bp")) {
                bp = b;
            }
        }

        if (pe1 != null || pe2 != null || tt != null || bp != null) {
            ModelAnimation idle = new ModelAnimation("idle", 2.0F, 0);
            if (pe1 != null) {
                BoneAnimator ba = new BoneAnimator(pe1.name, pe1.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, 0.0F, -3.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 8.0F, 0.0F, -7.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 0.0F, 0.0F, -3.0F, "linear"));
                idle.addAnimator(ba);
            }

            if (pe2 != null) {
                BoneAnimator ba = new BoneAnimator(pe2.name, pe2.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, 0.0F, 3.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 8.0F, 0.0F, 7.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 0.0F, 0.0F, 3.0F, "linear"));
                idle.addAnimator(ba);
            }

            if (tt != null) {
                BoneAnimator ba = new BoneAnimator(tt.name, tt.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, -8.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 0.0F, 8.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 0.0F, -8.0F, 0.0F, "linear"));
                idle.addAnimator(ba);
            }

            if (bp != null) {
                BoneAnimator ba = new BoneAnimator(bp.name, bp.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, 0.0F, -1.5F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 0.0F, 0.0F, 1.5F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 0.0F, 0.0F, -1.5F, "linear"));
                idle.addAnimator(ba);
            }

            item.addAnimation(idle);
            ModelAnimation walk = new ModelAnimation("walk", 1.0F, 0);
            if (pe1 != null) {
                BoneAnimator ba = new BoneAnimator(pe1.name, pe1.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, -6.0F, 0.0F, -4.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.5F, 18.0F, 0.0F, -12.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, -6.0F, 0.0F, -4.0F, "linear"));
                walk.addAnimator(ba);
            }

            if (pe2 != null) {
                BoneAnimator ba = new BoneAnimator(pe2.name, pe2.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, -6.0F, 0.0F, 4.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.5F, 18.0F, 0.0F, 12.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, -6.0F, 0.0F, 4.0F, "linear"));
                walk.addAnimator(ba);
            }

            if (tt != null) {
                BoneAnimator ba = new BoneAnimator(tt.name, tt.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 6.0F, -18.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.5F, 6.0F, 18.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 6.0F, -18.0F, 0.0F, "linear"));
                walk.addAnimator(ba);
            }

            if (bp != null) {
                BoneAnimator ba = new BoneAnimator(bp.name, bp.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 2.0F, 0.0F, -3.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.5F, 2.0F, 0.0F, 3.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 2.0F, 0.0F, -3.0F, "linear"));
                walk.addAnimator(ba);
            }

            item.addAnimation(walk);
            ModelAnimation sprint = new ModelAnimation("sprint", 0.65F, 0);
            if (pe1 != null) {
                BoneAnimator ba = new BoneAnimator(pe1.name, pe1.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, -12.0F, 0.0F, -6.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.325F, 26.0F, 0.0F, -16.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.65F, -12.0F, 0.0F, -6.0F, "linear"));
                sprint.addAnimator(ba);
            }

            if (pe2 != null) {
                BoneAnimator ba = new BoneAnimator(pe2.name, pe2.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, -12.0F, 0.0F, 6.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.325F, 26.0F, 0.0F, 16.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.65F, -12.0F, 0.0F, 6.0F, "linear"));
                sprint.addAnimator(ba);
            }

            if (tt != null) {
                BoneAnimator ba = new BoneAnimator(tt.name, tt.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 10.0F, -25.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.325F, 10.0F, 25.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(0.65F, 10.0F, -25.0F, 0.0F, "linear"));
                sprint.addAnimator(ba);
            }

            item.addAnimation(sprint);
        }
    }

    private static void generateHeadAnimations(CosmeticItem item) {
        ModelBone el = null;
        ModelBone er = null;

        for (ModelBone b : item.getBones().values()) {
            String n = b.name != null ? b.name.toLowerCase() : "";
            if (n.contains("earleft") || n.contains("leftear")) {
                el = b;
            }

            if (n.contains("earright") || n.contains("rightear")) {
                er = b;
            }
        }

        if (el != null || er != null) {
            ModelAnimation idle = new ModelAnimation("idle", 2.5F, 0);
            if (el != null) {
                BoneAnimator ba = new BoneAnimator(el.name, el.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, 0.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.0F, 0.0F, 0.0F, 6.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.2F, 0.0F, 0.0F, -4.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.4F, 0.0F, 0.0F, 6.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.5F, 0.0F, 0.0F, 0.0F, "linear"));
                idle.addAnimator(ba);
            }

            if (er != null) {
                BoneAnimator ba = new BoneAnimator(er.name, er.uuid);
                ba.addRotationKeyframe(new Keyframe(0.0F, 0.0F, 0.0F, 0.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(1.8F, 0.0F, 0.0F, -6.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.0F, 0.0F, 0.0F, 4.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.2F, 0.0F, 0.0F, -6.0F, "linear"));
                ba.addRotationKeyframe(new Keyframe(2.5F, 0.0F, 0.0F, 0.0F, "linear"));
                idle.addAnimator(ba);
            }

            item.addAnimation(idle);
        }
    }
}
