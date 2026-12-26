package diadlo.engine.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.engine.core.Interface;

public class Rotation implements Interface {
    private float b;
    private float c;

    public void a(float yaw) {
        this.b = yaw;
    }

    public void b(float pitch) {
        this.c = pitch;
    }

    public Rotation() {}

    public Rotation(float yaw, float pitch) {
        this.b = yaw;
        this.c = pitch;
    }

    public float c() {
        return this.b;
    }

    public float d() {
        return this.c;
    }

    public Rotation(Entity entity) {
        this.b = entity.getYaw();
        this.c = entity.getPitch();
    }

    public double a(Rotation targetRotation) {
        if (targetRotation == null) {
            return 0.0;
        } else {
            double yawDelta = MathHelper.wrapDegrees(targetRotation.c() - this.b);
            double pitchDelta = MathHelper.wrapDegrees(targetRotation.d() - this.c);
            return Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
        }
    }

    public static Rotation a() {
        if (aM_.player == null) {
            return new Rotation(Look.b(), Look.c());
        } else {
            float py = aM_.player.getYaw();
            float fy = Look.b();
            return new Rotation(py + MathHelper.wrapDegrees(fy - py), Look.c());
        }
    }

    public static Rotation a(Vec3d eye, Vec3d point) {
        Vec3d diff = point.subtract(eye);
        double dist = Math.sqrt(diff.x * diff.x + diff.z * diff.z);
        float yaw = (float) Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0F;
        float pitch = (float) (-Math.toDegrees(Math.atan2(diff.y, dist)));
        return new Rotation(MathHelper.wrapDegrees(yaw), MathHelper.clamp(pitch, -90.0F, 90.0F));
    }

    public static Rotation b() {
        return aM_.player == null
                ? new Rotation(0.0F, 0.0F)
                : new Rotation(aM_.player.getYaw(), aM_.player.getPitch());
    }
}
