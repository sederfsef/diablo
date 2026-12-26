package diadlo.module.impl.combat.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;

@Environment(EnvType.CLIENT)
public final class UFunTimeRotations {
    private static LivingEntity trackedTarget;
    private static int lastTick = Integer.MIN_VALUE;
    private static long nextOrbitChange;
    private static double phase;
    private static double phaseStep;
    private static double radius;
    private static double heightOffset;
    private static double driftX;
    private static double driftZ;

    private UFunTimeRotations() {}

    public static void reset() {
        trackedTarget = null;
        lastTick = Integer.MIN_VALUE;
        nextOrbitChange = 0L;
        phase = radius = driftX = driftZ = 0.0;
    }

    public static void state() {
        reset();
    }

    public static void rotation(LivingEntity target, boolean canAttack, Vec3d point) {
        var player = IMinecraft.mc.player;
        if (player == null || target == null || !target.isAlive()) {
            reset();
            return;
        }
        if (trackedTarget != target) {
            reset();
            trackedTarget = target;
        }
        long now = System.currentTimeMillis();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (now >= nextOrbitChange) {
            phase = random.nextDouble(0.0, Math.PI * 2.0);
            radius = random.nextDouble(0.14, 0.26);
            phaseStep = Math.PI * 2.0 / random.nextDouble(40.0, 60.0);
            if (random.nextBoolean()) phaseStep = -phaseStep;
            heightOffset = random.nextDouble(-0.02, 0.02);
            driftX = driftZ = 0.0;
            nextOrbitChange = now + random.nextLong(1000, 2001);
        }
        if (lastTick != player.age) {
            lastTick = player.age;
            double distance = player.distanceTo(target);
            phase += phaseStep * MathHelper.clamp(0.8 + distance * 0.05, 0.8, 1.15);
            if (random.nextFloat() < 0.12F) phase += random.nextDouble(-0.025, 0.025);
            phase = (phase + Math.PI * 4.0) % (Math.PI * 2.0);
            driftX = MathHelper.clamp(driftX + random.nextDouble(-0.01, 0.01), -0.05, 0.05);
            driftZ = MathHelper.clamp(driftZ + random.nextDouble(-0.01, 0.01), -0.05, 0.05);
        }
        Box box = target.getBoundingBox();
        Vec3d center = point != null ? point : box.getCenter();
        double x = MathHelper.clamp(center.x + Math.cos(phase) * radius + driftX, box.minX + 0.01, box.maxX - 0.01);
        double y = MathHelper.clamp(center.y + heightOffset + Math.sin(phase) * 0.005, box.minY + 0.01, box.maxY - 0.01);
        double z = MathHelper.clamp(center.z + Math.sin(phase) * radius + driftZ, box.minZ + 0.01, box.maxZ - 0.01);
        Vec3d direction = new Vec3d(x, y, z).subtract(player.getEyePos());
        double horizontal = Math.hypot(direction.x, direction.z);
        if (horizontal < 1.0E-6 && Math.abs(direction.y) < 1.0E-6) return;
        float currentYaw = player.getYaw();
        float currentPitch = player.getPitch();
        float desiredYaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        float desiredPitch = (float) -Math.toDegrees(Math.atan2(direction.y, horizontal));
        float yawDelta = MathHelper.wrapDegrees(desiredYaw - currentYaw);
        float pitchDelta = desiredPitch - currentPitch;
        double angularDistance = Math.hypot(yawDelta, pitchDelta) / 90.0;
        float yawLimit = speed(angularDistance, 6.0F, 95.0F) * random.nextFloat(0.95F, 1.05F);
        float pitchLimit = speed(angularDistance, 5.0F, 75.0F) * random.nextFloat(0.95F, 1.05F);
        if (canAttack) {
            yawLimit = Math.max(yawLimit, 35.0F);
            pitchLimit = Math.max(pitchLimit, 25.0F);
        }
        float yawStep = MathHelper.clamp(yawDelta, -yawLimit, yawLimit);
        float pitchStep = MathHelper.clamp(pitchDelta, -pitchLimit, pitchLimit);
        if (Math.abs(yawDelta) > 1.0F && random.nextFloat() < 0.3F)
            yawStep = MathHelper.clamp(yawStep + random.nextFloat(-0.07F, 0.07F), -yawLimit, yawLimit);
        if (Math.abs(pitchDelta) > 1.0F && random.nextFloat() < 0.3F)
            pitchStep = MathHelper.clamp(pitchStep + random.nextFloat(-0.07F, 0.07F), -pitchLimit, pitchLimit);
        URotations.update(new Rotation(MathHelper.wrapDegrees(currentYaw + yawStep),
                        MathHelper.clamp(currentPitch + pitchStep, -89.5F, 89.5F)),
                180.0F, 180.0F, 25.0F, 22.0F, 0, 15, false);
    }

    private static float speed(double distance, float near, float far) {
        double approach = 1.0 - Math.exp(-distance * 4.2);
        double middle = Math.exp(-Math.pow(distance - 0.6, 2.0) * 8.0);
        return (float) (near + (far - near) * (approach + 0.15 * middle));
    }
}
