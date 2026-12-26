package diadlo.module.impl.visuals.particle;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class Particle3D {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public double x;
    public double y;
    public double z;
    public double vx;
    public double vy;
    public double vz;
    public double swayOffset;
    public final long spawnTime;
    public final long maxAge;
    public final float size;
    public int color;
    public final ParticleType type;
    public boolean isSettled = false;
    public long settleTime = 0L;
    public boolean physics = false;
    public boolean isWorldParticle = false;
    public double damping = 0.98;

    public Particle3D(
            double x,
            double y,
            double z,
            double vx,
            double vy,
            double vz,
            double swayOffset,
            long maxAge,
            float size,
            int color,
            ParticleType type) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.vx = vx;
        this.vy = vy;
        this.vz = vz;
        this.swayOffset = swayOffset;
        this.spawnTime = System.currentTimeMillis();
        this.maxAge = maxAge;
        this.size = size;
        this.color = color;
        this.type = type;
    }

    public Particle3D setPhysics(boolean physics) {
        this.physics = physics;
        return this;
    }

    public Particle3D setDamping(double damping) {
        this.damping = damping;
        return this;
    }

    public void update(double dt) {
        if (!this.isSettled) {
            if (this.physics) {
                this.vy -= 0.003 * dt * 20.0;
            }

            this.vx = this.vx * Math.pow(this.damping, dt * 20.0);
            this.vy = this.vy * Math.pow(this.damping, dt * 20.0);
            this.vz = this.vz * Math.pow(this.damping, dt * 20.0);
            double nextX = this.x + this.vx * dt * 20.0;
            double nextY = this.y + this.vy * dt * 20.0;
            double nextZ = this.z + this.vz * dt * 20.0;
            if (mc.world != null && mc.player != null) {
                Vec3d currentPos = new Vec3d(this.x, this.y, this.z);
                Vec3d nextPos = new Vec3d(nextX, nextY, nextZ);
                BlockHitResult hit =
                        mc.world.raycast(
                                new RaycastContext(
                                        currentPos,
                                        nextPos,
                                        ShapeType.COLLIDER,
                                        FluidHandling.NONE,
                                        mc.player));
                if (hit.getType() != Type.MISS) {
                    Direction side = hit.getSide();
                    Vec3d hitPos = hit.getPos();
                    switch (side.getAxis()) {
                        case X:
                            this.vx = -this.vx * 0.6;
                            this.x = hitPos.x + side.getOffsetX() * 0.03;
                            break;
                        case Y:
                            this.vy = -this.vy * 0.6;
                            this.y = hitPos.y + side.getOffsetY() * 0.03;
                            break;
                        case Z:
                            this.vz = -this.vz * 0.6;
                            this.z = hitPos.z + side.getOffsetZ() * 0.03;
                    }
                } else {
                    this.x = nextX;
                    this.y = nextY;
                    this.z = nextZ;
                }
            } else {
                this.x = nextX;
                this.y = nextY;
                this.z = nextZ;
            }
        }
    }

    public float getAlpha() {
        long now = System.currentTimeMillis();
        if (this.isSettled) {
            long settledAge = now - this.settleTime;
            return Math.max(0.0F, 1.0F - (float) settledAge / 1200.0F);
        } else {
            long age = now - this.spawnTime;
            return age >= this.maxAge
                    ? 0.0F
                    : (float) Math.sin((float) age / (float) this.maxAge * Math.PI);
        }
    }

    public boolean isDead() {
        return this.isSettled
                ? System.currentTimeMillis() - this.settleTime >= 1200L
                : System.currentTimeMillis() - this.spawnTime >= this.maxAge;
    }
}
