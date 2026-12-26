package diadlo.cosmetic.animation;

public class Keyframe {
    public final float time;
    public final float x;
    public final float y;
    public final float z;
    public final String interpolation;

    public Keyframe(float time, float x, float y, float z, String interpolation) {
        this.time = time;
        this.x = x;
        this.y = y;
        this.z = z;
        this.interpolation = interpolation != null ? interpolation : "linear";
    }
}
