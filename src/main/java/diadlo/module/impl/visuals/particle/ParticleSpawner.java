package diadlo.module.impl.visuals.particle;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import diadlo.module.impl.visuals.FireFly;

import java.awt.Color;
import java.util.List;
import java.util.Random;

public class ParticleSpawner {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static ParticleType getRandomType(List<ParticleType> selectedTypes, Random random) {
        return selectedTypes != null && !selectedTypes.isEmpty()
                ? selectedTypes.get(random.nextInt(selectedTypes.size()))
                : null;
    }

    public static int getColor(String colorMode, Random random) {
        if ("Тема".equals(colorMode)) {
            return FireFly.getThemeColor(random.nextInt(360));
        } else if ("Радуга".equals(colorMode)) {
            float hue =
                    (float) (System.currentTimeMillis() % 4000L) / 4000.0F
                            + random.nextFloat() * 0.1F;
            return 0xFF000000 | Color.HSBtoRGB(hue, 0.8F, 1.0F) & 16777215;
        } else {
            return 0xFF000000 | Color.HSBtoRGB(random.nextFloat(), 0.75F, 1.0F) & 16777215;
        }
    }

    public static Vec3d findWorldSpawnPos(Random random, boolean isAmbient) {
        if (mc.player != null && mc.world != null) {
            Vec3d eyePos = new Vec3d(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ());

            for (int i = 0; i < 12; i++) {
                double theta = random.nextDouble() * Math.PI * 2.0;
                double minDist = 3.5;
                double maxDist = isAmbient ? 22.0 : 16.0;
                double dist = minDist + (maxDist - minDist) * Math.sqrt(random.nextDouble());
                double heightOffset = random.nextDouble() * 8.0 - 4.0;
                Vec3d candidate =
                        eyePos.add(Math.cos(theta) * dist, heightOffset, Math.sin(theta) * dist);
                BlockHitResult hit =
                        mc.world.raycast(
                                new RaycastContext(
                                        eyePos,
                                        candidate,
                                        ShapeType.COLLIDER,
                                        FluidHandling.NONE,
                                        mc.player));
                if (hit.getType() == Type.MISS) {
                    return candidate;
                }

                Vec3d hitPos = hit.getPos();
                if (!(hitPos.distanceTo(eyePos) < 2.5)) {
                    return hitPos.subtract(hitPos.subtract(eyePos).normalize().multiply(0.4));
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public static Particle3D createAttackParticle(
            Entity target,
            ParticleType type,
            int color,
            float spread,
            float speed,
            float size,
            float lifeTime,
            boolean smooth,
            Random random) {
        double px = target.getX() + (random.nextDouble() - 0.5) * 0.2;
        double py = target.getY() + random.nextDouble() * target.getHeight();
        double pz = target.getZ() + (random.nextDouble() - 0.5) * 0.2;
        double vx;
        double vy;
        double vz;
        if (smooth) {
            vx = (random.nextDouble() - 0.5) * 0.3 * spread * speed;
            vy = (random.nextDouble() - 0.5) * 0.3 * spread * speed;
            vz = (random.nextDouble() - 0.5) * 0.3 * spread * speed;
        } else {
            double u = random.nextDouble();
            double v = random.nextDouble();
            double theta = u * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * v - 1.0);
            double spd = (0.65 + random.nextDouble() * 0.45) * spread * speed;
            vx = Math.sin(phi) * Math.cos(theta) * spd;
            vy = Math.cos(phi) * spd;
            vz = Math.sin(phi) * Math.sin(theta) * spd;
        }

        long lifeMs = (long) (lifeTime * 1000.0F);
        float pSize = (0.8F + random.nextFloat() * 0.4F) * size;
        return new Particle3D(
                px,
                py,
                pz,
                vx,
                vy,
                vz,
                random.nextDouble() * Math.PI * 2.0,
                lifeMs,
                pSize,
                color,
                type);
    }

    public static Particle3D createTotemParticle(
            LivingEntity living,
            ParticleType type,
            float spread,
            float speed,
            float size,
            float lifeTime,
            Random random) {
        Box bb = living.getBoundingBox();
        Vec3d center = bb.getCenter();
        double u = random.nextDouble();
        double v = random.nextDouble();
        double theta = u * 2.0 * Math.PI;
        double phi = Math.acos(2.0 * v - 1.0);
        double dirX = Math.sin(phi) * Math.cos(theta);
        double dirY = Math.cos(phi);
        double dirZ = Math.sin(phi) * Math.sin(theta);
        Vec3d spawnPos = center.add(dirX * 0.4, dirY * 0.4, dirZ * 0.4);
        double expSpeed = (0.35 + random.nextDouble() * 0.45) * spread * speed;
        float hue =
                random.nextBoolean()
                        ? 0.11F + random.nextFloat() * 0.07F
                        : 0.27F + random.nextFloat() * 0.12F;
        int color = 0xFF000000 | Color.HSBtoRGB(hue, 0.9F, 1.0F) & 16777215;
        long lifeMs = (long) (lifeTime * 800.0F + random.nextInt(400));
        return new Particle3D(
                spawnPos.x,
                spawnPos.y,
                spawnPos.z,
                dirX * expSpeed,
                (0.1 + random.nextDouble() * 0.3) * speed,
                dirZ * expSpeed,
                random.nextDouble() * Math.PI * 2.0,
                lifeMs,
                (1.0F + random.nextFloat() * 0.3F) * size,
                color,
                type);
    }
}
