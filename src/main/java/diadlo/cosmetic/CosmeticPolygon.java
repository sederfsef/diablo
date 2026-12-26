package diadlo.cosmetic;

public class CosmeticPolygon {
    public final String uuid;
    public final float[][] localVertices;
    public final float ox;
    public final float oy;
    public final float oz;
    public final float rx;
    public final float ry;
    public final float rz;
    public final float[][] uvs;
    public String boneName;
    public String boneUuid;
    public String parentVanillaBone = "Body";

    public CosmeticPolygon(
            String uuid,
            float[][] localVertices,
            float ox,
            float oy,
            float oz,
            float rx,
            float ry,
            float rz,
            float[][] uvs) {
        this.uuid = uuid;
        this.localVertices = localVertices;
        this.ox = ox;
        this.oy = oy;
        this.oz = oz;
        this.rx = rx;
        this.ry = ry;
        this.rz = rz;
        this.uvs = uvs;
    }
}
