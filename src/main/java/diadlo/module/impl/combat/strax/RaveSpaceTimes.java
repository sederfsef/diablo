package diadlo.module.impl.combat.strax;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Adapts the SpaceTimes state machine to the active Minecraft player. */
public final class RaveSpaceTimes {
    private final km state = new km();
    private long previousId = Long.MIN_VALUE;
    private double previousX, previousZ;
    private boolean hasPrevious;
    private int lastTick = Integer.MIN_VALUE;

    public StraxRotation update(LivingEntity target, boolean attackReady, float sensitivityStep) {
        var player = MinecraftClient.getInstance().player;
        if (player == null || target == null) return null;
        var box = target.getBoundingBox();
        Vec3d center = box.getCenter(), eye = player.getEyePos();
        long id = target.getId();
        boolean moving = target.getVelocity().horizontalLengthSquared() > .0025;
        if (hasPrevious && previousId == id) {
            double dx = target.getX() - previousX, dz = target.getZ() - previousZ;
            moving |= dx * dx + dz * dz > .0016;
        }
        previousId = id; previousX = target.getX(); previousZ = target.getZ(); hasPrevious = true;
        var tracked = new km.c(id, center.x, center.y, center.z,
                Math.max(.001, box.getLengthX() * .5), Math.max(.001, box.getLengthY() * .5),
                Math.max(.001, box.getLengthZ() * .5), moving);
        float cooldown = player.getAttackCooldownProgress(.5F);
        lastTick = player.age;
        var result = state.a(id, tracked, eye.x, eye.y, eye.z, player.getYaw(), player.getPitch(),
                sensitivityStep, cooldown >= .9F && attackReady, cooldown);
        return new StraxRotation(result.yaw(), result.pitch());
    }

    public void onAttack() { state.e(); }
    public void reset() { state.a(); previousId = Long.MIN_VALUE; hasPrevious = false; lastTick = Integer.MIN_VALUE; }
    public boolean blocksAttack(long targetId, boolean rayHitsTarget, boolean attackDelayElapsed) {
        var player = MinecraftClient.getInstance().player;
        if (player == null || player.age != lastTick || player.getAttackCooldownProgress(.5F) < .9F || !attackDelayElapsed) return true;
        return state.b(targetId) || !state.aM() || !rayHitsTarget;
    }
}
