package diadlo.cosmetic.animation;

import java.util.ArrayList;
import java.util.List;

public class ModelBone {
    public String name;
    public final String uuid;
    public float originX;
    public float originY;
    public float originZ;
    public float defaultRotX;
    public float defaultRotY;
    public float defaultRotZ;
    public String parentVanillaBone = "Body";
    public final List<String> childCubeUuids = new ArrayList<>();
    public final List<ModelBone> childBones = new ArrayList<>();
    public ModelBone parent;

    public ModelBone(String name, String uuid, float originX, float originY, float originZ) {
        this(name, uuid, originX, originY, originZ, 0.0F, 0.0F, 0.0F);
    }

    public ModelBone(
            String name,
            String uuid,
            float originX,
            float originY,
            float originZ,
            float rotX,
            float rotY,
            float rotZ) {
        this.name = name;
        this.uuid = uuid;
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
        this.defaultRotX = rotX;
        this.defaultRotY = rotY;
        this.defaultRotZ = rotZ;
    }

    public void addChildCube(String cubeUuid) {
        this.childCubeUuids.add(cubeUuid);
    }

    public void addChildBone(ModelBone bone) {
        this.childBones.add(bone);
        bone.parent = this;
    }
}
