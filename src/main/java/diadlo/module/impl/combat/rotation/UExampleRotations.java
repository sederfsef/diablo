package diadlo.module.impl.combat.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.auraComponent.RayTraceUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;

public final class UExampleRotations {
    private static int lastTick = Integer.MIN_VALUE;
    private static int ticks;
    private static float slamSign = -1.0F;
    private static float yawSpeed = 24.0F, pitchSpeed = 6.0F;
    private static LivingEntity tracked;
    private static String activeMode;
    private static net.minecraft.client.network.ClientPlayerEntity lockedPlayer;
    private static float lockedBodyYaw;
    private UExampleRotations() {}

    public static void reset() {
        lastTick = Integer.MIN_VALUE;
        ticks = 0;
        slamSign = -1.0F;
        yawSpeed = 24.0F;
        pitchSpeed = 6.0F;
        tracked = null;
        activeMode = null;
        unlockBody();
    }

    public static void unlockBody() {
        lockedPlayer = null;
    }

    public static boolean pinBody() {
        var player = IMinecraft.mc.player;
        if (player == null || lockedPlayer != player) return false;
        player.bodyYaw = lockedBodyYaw;
        player.lastBodyYaw = lockedBodyYaw;
        return true;
    }

    public static void syncBodyLock(boolean enabled) {
        var player = IMinecraft.mc.player;
        if (!enabled || player == null) {
            unlockBody();
            return;
        }
        if (lockedPlayer != player) {
            lockedPlayer = player;
            lockedBodyYaw = player.bodyYaw;
        }
        pinBody();
    }

    public static void rotation(String mode, LivingEntity target, Vec3d point) {
        var player = IMinecraft.mc.player;
        if (player == null || target == null || point == null) return;
        if (tracked != target || !mode.equals(activeMode)) {
            lastTick = Integer.MIN_VALUE;
            ticks = 0;
            slamSign = -1.0F;
            yawSpeed = 24.0F;
            pitchSpeed = 6.0F;
            tracked = target;
            activeMode = mode;
        }
        if (lastTick == player.age) return;
        lastTick = player.age;
        Vec3d direction = point.subtract(player.getEyePos());
        if (direction.lengthSquared() < 1.0E-7) return;
        float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(direction.y, Math.hypot(direction.x, direction.z)));
        var random = ThreadLocalRandom.current();
        if (mode.equals("SpaceTime")) {
            ticks++;
            boolean slam = player.getAttackCooldownProgress(0.5F) <= 0.9F && (ticks & 1) == 0;
            if (slam) slamSign = -slamSign;
            yaw += random.nextFloat(-1.0F, 1.0F) * (slam ? 3.0F : 0.25F);
            pitch += (slam ? slamSign * 55.0F : 0.0F)
                    + random.nextFloat(-1.0F, 1.0F) * (slam ? 6.0F : 0.25F);
            pitch = MathHelper.clamp(pitch, -89.5F, 89.5F);
            float yawDelta = MathHelper.clamp(MathHelper.wrapDegrees(yaw - player.getYaw()), -55.0F, 55.0F);
            float pitchDelta = MathHelper.clamp(pitch - player.getPitch(), -90.0F, 90.0F);
            URotations.update(new Rotation(player.getYaw() + yawDelta, player.getPitch() + pitchDelta),
                    55.0F, 90.0F, 25.0F, 22.0F, 0, 15, false);
            pinBody();
        } else {
            boolean lookingAtTarget = RayTraceUtil.rayTraceEntity(player.getYaw(), player.getPitch(), 5.0, target);
            float targetYawSpeed = lookingAtTarget ? 0.0F : random.nextFloat(35.0F, 40.0F);
            float targetPitchSpeed = lookingAtTarget ? 0.0F : random.nextFloat(4.0F, 8.0F);
            yawSpeed += (targetYawSpeed - yawSpeed) * 0.3F;
            pitchSpeed += (targetPitchSpeed - pitchSpeed) * 0.3F;
            URotations.update(new Rotation(yaw, MathHelper.clamp(pitch, -90.0F, 90.0F)),
                    yawSpeed, pitchSpeed, 360.0F, 360.0F, 3, 15, false);
        }
    }
}
