package diadlo.module.impl.combat.strax;
public record StraxRotation(float yaw, float pitch) {
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
}
