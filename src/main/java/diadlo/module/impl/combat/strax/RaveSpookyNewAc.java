package diadlo.module.impl.combat.strax;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Render-step rotation used by the Shpak Aura's SpookyNEWAC mode. */
public final class RaveSpookyNewAc {
    private final RaveNewAcYaw yaw = new RaveNewAcYaw();
    private final RaveNewAcPitch pitch = new RaveNewAcPitch();
    private final RaveNewAcQuantizer yawSteps = new RaveNewAcQuantizer();
    private final RaveNewAcQuantizer pitchSteps = new RaveNewAcQuantizer();
    private int lastTick;
    private boolean attacking;

    public void prepare(LivingEntity target, boolean attackReady, boolean recentAttack, float attackRange) {
        var player = MinecraftClient.getInstance().player;
        if (target == null || player == null) return;
        lastTick = player.age;
        attacking = attackReady || recentAttack;
        if (attackReady && StraxCombatGeometry.distanceSquared(player.getEyePos(), target.getBoundingBox()) < attackRange * attackRange) yaw.a();
    }

    public StraxRotation render(LivingEntity target, float tickProgress, boolean rotationOwned) {
        var player = MinecraftClient.getInstance().player;
        if (target == null || player == null || !rotationOwned || player.age - lastTick > 1) return null;
        float currentYaw = player.getYaw(), currentPitch = player.getPitch();
        Vec3d eye = player.getCameraPosVec(tickProgress);
        var box = target.getBoundingBox().offset(target.getLerpedPos(tickProgress).subtract(target.getEntityPos())).expand(target.getTargetingMargin());
        boolean needsAim = attacking && box.raycast(eye, eye.add(Vec3d.fromPolar(currentPitch, currentYaw).multiply(8))).isEmpty();
        return new StraxRotation(currentYaw + yawSteps.a(yaw.a(target, tickProgress, currentYaw, currentPitch, needsAim)),
                MathHelper.clamp(currentPitch + pitchSteps.a(pitch.a(target, tickProgress, currentPitch, needsAim)), -90F, 90F));
    }

    public void reset() {
        yaw.c(); pitch.a(); yawSteps.a(); pitchSteps.a();
    }
}
