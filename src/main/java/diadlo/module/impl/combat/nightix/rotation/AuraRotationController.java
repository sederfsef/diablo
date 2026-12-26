package diadlo.module.impl.combat.nightix.rotation;

import diadlo.Diadlo;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.impl.combat.BackTrack;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.strax.RaveFunSky;
import diadlo.module.impl.combat.strax.RaveSpaceTimes;
import diadlo.module.impl.combat.strax.RaveSpookyNewAc;
import diadlo.module.impl.combat.strax.StraxRotation;

/** Adapts the recovered Nightix rotation algorithms to Diablo's rotation lifecycle. */
public final class AuraRotationController {
    private final JitteredAuraRotation normal = new JitteredAuraRotation();
    private final QuantizedAuraRotation snap = new QuantizedAuraRotation();
    private final SpookyTimeAuraRotation spooky = new SpookyTimeAuraRotation();
    private final BacktrackAuraRotation hvh = new BacktrackAuraRotation();
    private final ShardAuraRotation shard = new ShardAuraRotation();
    private final SlothAuraRotation sloth = new SlothAuraRotation();
    private final CustomAuraRotation custom = new CustomAuraRotation();
    private final RaveFunSky raveFunSky = new RaveFunSky();
    private final RaveSpaceTimes raveSpace = new RaveSpaceTimes();
    private final RaveSpookyNewAc raveNewAc = new RaveSpookyNewAc();
    private long raveLastAttack;
    private float yaw, pitch;
    private Object player;
    private String mode = "";
    private int lastTick = -1;

    public float yaw() { return yaw; }
    public float pitch() { return pitch; }

    public void reset() {
        player = null;
        mode = "";
        lastTick = -1;
        normal.reset();
        spooky.reset();
        custom.reset();
        resetRave();
    }

    private void resetRave() {
        raveFunSky.g(); raveSpace.reset(); raveNewAc.reset();
        raveLastAttack = 0;
    }

    public void aim(AttackAura aura, ClientPlayerEntity player, LivingEntity target, boolean ready) {
        String selected = aura.componentMode.get();
        if (this.player != player || !selected.equals(mode)) {
            yaw = player.getYaw();
            pitch = player.getPitch();
            normal.reset();
            spooky.reset();
            shard.reset(yaw, pitch);
            sloth.reset(yaw, pitch);
            custom.reset();
            resetRave();
            lastTick = -1;
            this.player = player;
            mode = selected;
        }
        if (lastTick == player.age) return;
        lastTick = player.age;
        Box bounds = effectiveBox(target);
        Vec3d eye = player.getEyePos();
        normal.setAttackReady(ready);
        Vec3d point = aimPoint(eye, bounds);
        if (selected.equals("Snap")) point = 方堟(eye, bounds, yaw, pitch);
        Vec3d delta = point.subtract(eye);
        float targetYaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90F;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalLength()));
        switch (selected) {
            case "SpookyNEWAC" -> {
                raveNewAc.prepare(target, ready, System.nanoTime() - raveLastAttack < 150_000_000L, aura.attackRange.get().floatValue());
                return;
            }
            case "SpaceTimes" -> applyRave(raveSpace.update(target, System.nanoTime() - raveLastAttack >= 500_000_000L, mouseStep()));
            case "FunSky" -> applyRave(raveFunSky.update(target, aura.attackRange.get(), false));
            case "Snap" -> snap.apply(this, aura.snapModeSetting.get(), targetYaw, targetPitch);
            case "SpookyTime" -> {
                spooky.apply(this, player, bounds, aura.attackRange.get());
            }
            case "Shard" -> shard.apply(this, eye, bounds, target.getId(), player.isOnGround(), 20, aura.attackRange.get());
            case "Sloth" -> sloth.apply(this, eye, bounds, target.getId(), 20, aura.attackRange.get());
            case "HVH" -> hvh.apply(this, player, eye, target);
            case "Custom" -> custom.apply(this, player, eye, target, player.getYaw(), player.getPitch());
            default -> normal.apply(this, targetYaw, targetPitch);
        }
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            yaw = player.getYaw();
            pitch = player.getPitch();
            return;
        }
        URotations.update(new Rotation(yaw, pitch), 360, 180, 90, 45, 3, 100, false);
        if (selected.equals("SpookyTime")) { yaw = player.getYaw(); pitch = player.getPitch(); }
    }

    public void onAttack() {
        raveLastAttack = System.nanoTime();
        switch (mode) {
            case "SpaceTimes" -> raveSpace.onAttack();
            case "FunSky" -> raveFunSky.f();
            case "SpookyTime" -> spooky.onAttack();
            case "Shard" -> shard.onAttack();
            case "Sloth" -> sloth.onAttack();
            case "Custom" -> custom.onAttack();
        }
    }

    private void applyRave(StraxRotation angle) {
        if (angle != null) { yaw = angle.yaw(); pitch = angle.pitch(); }
    }

    private float mouseStep() {
        var client = MinecraftClient.getInstance();
        double value = client.options.getMouseSensitivity().getValue();
        return (float)(Math.pow(value * .6F + .2F, 3) * 8 * .15);
    }

    public void renderStrax(LivingEntity target, float tickProgress) {
        if (!"SpookyNEWAC".equals(mode)) return;
        StraxRotation angle = raveNewAc.render(target, tickProgress, true);
        if (angle == null) return;
        applyRave(angle);
        URotations.update(new Rotation(yaw, pitch), 360, 180, 90, 45, 3, 100, false);
    }

    public boolean straxBlocksAttack(LivingEntity target, float range) {
        var client = MinecraftClient.getInstance();
        if (client.player == null || target == null) return true;
        if ("SpaceTimes".equals(mode)) {
            Vec3d eye = client.player.getEyePos();
            Box box = effectiveBox(target).expand(target.getTargetingMargin());
            boolean hit = box.contains(eye) || box.raycast(eye, eye.add(Vec3d.fromPolar(client.player.getPitch(), client.player.getYaw()).multiply(range))).isPresent();
            return raveSpace.blocksAttack(target.getId(), hit, System.nanoTime() - raveLastAttack >= 500_000_000L);
        }
        return false;
    }

    public static float recordingYaw(ClientPlayerEntity player) {
        return FreeLookUtil.active ? FreeLookUtil.freeYaw : player.getYaw();
    }
    public static float recordingPitch(ClientPlayerEntity player) {
        return FreeLookUtil.active ? FreeLookUtil.freePitch : player.getPitch();
    }
    public static float rotationYawBody(Object controller) { return ((AuraRotationController) controller).yaw; }
    public static float rotationPitchBody(Object controller) { return ((AuraRotationController) controller).pitch; }
    public static void clearSmoothVisualStateBody(Object controller) { }
    public static void setRotationAnglesBody(Object controller, float yaw, float pitch) {
        ((AuraRotationController) controller).yaw = yaw;
        ((AuraRotationController) controller).pitch = MathHelper.clamp(pitch, -90F, 90F);
    }

    private static BackTrack backtrack() {
        return Diadlo.get == null || Diadlo.get.manager == null ? null : Diadlo.get.manager.get(BackTrack.class);
    }
    public static Box effectiveBox(Entity entity) {
        BackTrack module = backtrack();
        return module != null && module.enable ? module.attackBox(entity) : entity.getBoundingBox();
    }
    public static boolean isTracking(Entity entity) {
        BackTrack module = backtrack();
        return module != null && module.enable && module.isTracking(entity);
    }
    public static Vec3d aimPoint(Vec3d eye, Box bounds) { return BackTrack.aimPoint(eye, bounds); }

    /** Original Nightix ray/box aim-point projection used by the trained rotation drivers. */
    public static Vec3d 方堟(Vec3d eye, Box bounds, float yaw, float pitch) {
        Box inner = bounds.contract(Math.min(.08, bounds.getLengthX() * .2), .08,
                Math.min(.08, bounds.getLengthZ() * .2));
        Vec3d direction = Vec3d.fromPolar(pitch, yaw);
        var hit = inner.raycast(eye, eye.add(direction.multiply(8)));
        if (hit.isPresent()) return hit.get();
        Vec3d projected = eye.add(direction.multiply(Math.max(.5, eye.distanceTo(bounds.getCenter()))));
        return new Vec3d(MathHelper.clamp(projected.x, inner.minX, inner.maxX),
                MathHelper.clamp(projected.y, inner.minY, inner.maxY),
                MathHelper.clamp(projected.z, inner.minZ, inner.maxZ));
    }

    private static float[] pitchRange(Vec3d eye, Box box) {
        double x = MathHelper.clamp(eye.x, box.minX, box.maxX) - eye.x;
        double z = MathHelper.clamp(eye.z, box.minZ, box.maxZ) - eye.z;
        double horizontal = Math.max(1E-6, Math.sqrt(x*x + z*z));
        return new float[] { (float) -Math.toDegrees(Math.atan2(box.maxY-eye.y, horizontal)),
                (float) -Math.toDegrees(Math.atan2(box.minY-eye.y, horizontal)) };
    }
}

