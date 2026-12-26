package diadlo.cosmetic;

public class CosmeticCube {
    public final String uuid;
    public final float x1;
    public final float y1;
    public final float z1;
    public final float x2;
    public final float y2;
    public final float z2;
    public final float originX;
    public final float originY;
    public final float originZ;
    public final float rotX;
    public final float rotY;
    public final float rotZ;
    public final float[][] faceUVs;
    public String boneName;
    public String boneUuid;

    public CosmeticCube(
            String uuid,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float originX,
            float originY,
            float originZ,
            float rotX,
            float rotY,
            float rotZ,
            float[][] faceUVs) {
        this.uuid = uuid;
        this.x1 = x1;
        this.y1 = y1;
        this.z1 = z1;
        this.x2 = x2;
        this.y2 = y2;
        this.z2 = z2;
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
        this.rotX = rotX;
        this.rotY = rotY;
        this.rotZ = rotZ;
        this.faceUVs = faceUVs;
    }

    public CosmeticCube(
            String uuid,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float originX,
            float originY,
            float originZ,
            float[][] faceUVs) {
        this(uuid, x1, y1, z1, x2, y2, z2, originX, originY, originZ, 0.0F, 0.0F, 0.0F, faceUVs);
    }

    public CosmeticCube(
            float x1, float y1, float z1, float x2, float y2, float z2, float[][] faceUVs) {
        this(null, x1, y1, z1, x2, y2, z2, 0.0F, 0.0F, 0.0F, faceUVs);
    }
}
