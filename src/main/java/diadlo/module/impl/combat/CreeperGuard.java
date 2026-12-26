package diadlo.module.impl.combat;

import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.Priority;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.EventInput;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.utils.player.FarmRules;
import diadlo.utils.player.InventoryActionUtil;

@IModule(name = "CreeperGuard", description = "Атакует только криперов и отходит при угрозе взрыва; не даёт неуязвимость", category = Category.COMBAT, bind = -1)
public final class CreeperGuard extends Module {
    private final BooleanSetting autoWeapon = new BooleanSetting("Выбирать меч", true);
    private Vec3d escapeDirection = Vec3d.ZERO;
    private boolean retreating;
    private int previousSlot = -1, weaponSlot = -1;
    private Object connection;
    private int weaponReadyTick;
    public CreeperGuard() { addSettings(autoWeapon); }
    private static boolean primed(CreeperEntity creeper) { return creeper.getFuseSpeed() > 0 || creeper.isIgnited(); }
    private static List<CreeperEntity> nearby() {
        return mc.world.getEntitiesByClass(CreeperEntity.class, mc.player.getBoundingBox().expand(12),
                c -> c.isAlive() && !c.isRemoved() && mc.player.squaredDistanceTo(c) <= 144);
    }
    public static boolean hasNearbyThreat() {
        CreeperGuard guard = Diadlo.get != null && Diadlo.get.manager != null ? Diadlo.get.manager.get(CreeperGuard.class) : null;
        if (guard == null || !guard.enable || mc.world == null || mc.player == null) return false;
        return !nearby().isEmpty();
    }
    private static boolean hazardous(BlockPos pos) {
        var state = mc.world.getBlockState(pos);
        return state.isOf(Blocks.LAVA) || state.isOf(Blocks.FIRE) || state.isOf(Blocks.SOUL_FIRE)
                || state.isOf(Blocks.CACTUS) || state.isOf(Blocks.MAGMA_BLOCK)
                || state.isOf(Blocks.CAMPFIRE) || state.isOf(Blocks.SOUL_CAMPFIRE)
                || state.isOf(Blocks.SWEET_BERRY_BUSH) || state.isOf(Blocks.POWDER_SNOW);
    }
    private static boolean walkable(Vec3d direction) {
        for (double step : new double[] {0.5, 1.0, 1.5}) {
            double dx = direction.x * step, dz = direction.z * step;
            if (!mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(dx, 0, dz))) return false;
            for (double cornerX : new double[] {-0.25, 0.25}) {
                for (double cornerZ : new double[] {-0.25, 0.25}) {
                    BlockPos floor = BlockPos.ofFloored(mc.player.getX() + dx + cornerX,
                            mc.player.getBoundingBox().minY - 0.1, mc.player.getZ() + dz + cornerZ);
                    if (mc.world.getBlockState(floor).getCollisionShape(mc.world, floor).isEmpty()
                            || !mc.world.getFluidState(floor).isEmpty() || hazardous(floor)
                            || hazardous(floor.up()) || hazardous(floor.up(2))) return false;
                }
            }
        }
        return true;
    }
    private static double clearance(Vec3d point, List<CreeperEntity> creepers) {
        double nearest = Double.MAX_VALUE;
        for (var c : creepers) {
            double radius = primed(c) ? (c.isCharged() ? 11 : 8) : 3.6;
            nearest = Math.min(nearest, Math.hypot(point.x - c.getX(), point.z - c.getZ()) - radius);
        }
        return nearest;
    }
    private static Vec3d chooseEscape(List<CreeperEntity> creepers) {
        Vec3d origin = mc.player.getEntityPos();
        double bestScore = clearance(origin, creepers) + 0.03;
        Vec3d best = Vec3d.ZERO;
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(mc.player.getYaw()) + i * Math.PI / 4;
            Vec3d direction = new Vec3d(Math.cos(angle), 0, Math.sin(angle));
            double score = clearance(origin.add(direction), creepers);
            if (score > bestScore && walkable(direction)) { bestScore = score; best = direction; }
        }
        return best;
    }
    private static Vec3d closestPoint(CreeperEntity creeper, Vec3d point) {
        var box = creeper.getBoundingBox();
        return new Vec3d(Math.clamp(point.x, box.minX, box.maxX),
                Math.clamp(point.y, box.minY, box.maxY), Math.clamp(point.z, box.minZ, box.maxZ));
    }
    private void face(Vec3d point) {
        Vec3d delta = point.subtract(mc.player.getEyePos());
        mc.player.setYaw((float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90);
        mc.player.setPitch((float) -Math.toDegrees(Math.atan2(delta.y, Math.hypot(delta.x, delta.z))));
    }
    private static int swordScore(ItemStack stack) {
        if (!stack.isIn(ItemTags.SWORDS)) return -1;
        if (stack.isOf(Items.NETHERITE_SWORD)) return 70;
        if (stack.isOf(Items.DIAMOND_SWORD)) return 60;
        if (stack.isOf(Items.IRON_SWORD)) return 50;
        if (stack.isOf(Items.STONE_SWORD)) return 40;
        return 30;
    }
    private void selectWeapon() {
        if (!autoWeapon.get()) return;
        int selected = mc.player.getInventory().getSelectedSlot();
        int best = selected, score = swordScore(mc.player.getMainHandStack());
        for (int i = 0; i < 9; i++) {
            int candidate = swordScore(mc.player.getInventory().getStack(i));
            if (candidate > score) { best = i; score = candidate; }
        }
        if (best != selected) {
            if (previousSlot < 0) previousSlot = selected;
            weaponSlot = best;
            InventoryActionUtil.selectSlot(best);
            weaponReadyTick = mc.player.age + 2;
        }
    }
    private void restoreWeapon() {
        if (previousSlot >= 0 && mc.player != null && mc.getNetworkHandler() == connection
                && mc.player.getInventory().getSelectedSlot() == weaponSlot)
            InventoryActionUtil.selectSlot(previousSlot);
        previousSlot = weaponSlot = -1;
    }
    @EventInit(Priority.LOWEST) public void tick(EventUpdate event) {
        retreating = false; escapeDirection = Vec3d.ZERO;
        if (mc.getNetworkHandler() != connection) { previousSlot = weaponSlot = -1; weaponReadyTick = 0; connection = mc.getNetworkHandler(); }
        if (mc.player == null || mc.world == null || mc.interactionManager == null || !mc.player.isAlive()
                || mc.currentScreen != null || !mc.isWindowFocused() || mc.player.isSpectator()
                || mc.player.hasVehicle() || mc.player.isGliding()) { restoreWeapon(); return; }
        List<CreeperEntity> creepers = nearby();
        if (creepers.isEmpty()) { restoreWeapon(); return; }
        CreeperEntity target = null;
        double targetDistance = Double.MAX_VALUE;
        boolean urgent = false;
        for (var c : creepers) {
            double distance = mc.player.distanceTo(c);
            if (FarmRules.retreat(distance, primed(c), c.isCharged())) {
                retreating = true;
                urgent |= primed(c) || distance < 2.5;
            }
            double reach = Math.min(3, mc.player.getEntityInteractionRange());
            if (distance < targetDistance && mc.player.getEyePos().squaredDistanceTo(closestPoint(c, mc.player.getEyePos())) <= reach * reach
                    && mc.player.canSee(c)) { target = c; targetDistance = distance; }
        }
        if (retreating) escapeDirection = chooseEscape(creepers);
        if (urgent) {
            if (escapeDirection.lengthSquared() > 0) face(mc.player.getEyePos().add(escapeDirection.multiply(5)));
            return;
        }
        if (target != null && !mc.player.isUsingItem() && mc.player.getAttackCooldownProgress(0.5F) >= 0.98F) {
            selectWeapon();
            // Switching a weapon restarts its cooldown; wait before swinging.
            if (mc.player.age < weaponReadyTick || mc.player.getAttackCooldownProgress(0.5F) < 0.98F) return;
            face(target.getEyePos());
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
    @EventInit(Priority.LOWEST) public void input(EventInput event) {
        if (!retreating || mc.player == null || mc.currentScreen != null || !mc.isWindowFocused()) return;
        // KeyboardInput supports eight directions, not arbitrary analogue vectors.
        // Re-evaluate after camera turns, and validate the actual direction that will be sent.
        escapeDirection = chooseEscape(nearby());
        float[] movement = FarmRules.movement(escapeDirection.x, escapeDirection.z, mc.player.getYaw());
        movement[0] = Math.abs(movement[0]) < 0.25F ? 0 : Math.signum(movement[0]);
        movement[1] = Math.abs(movement[1]) < 0.25F ? 0 : Math.signum(movement[1]);
        event.setForward(movement[0]); event.setStrafe(movement[1]);
        event.setSprint(movement[0] > 0.8F);
        event.setJump(false);
        if (movement[0] <= 0.8F) mc.player.setSprinting(false);
    }
    @EventInit public void worldChanged(EventChangeWorld event) {
        retreating = false; escapeDirection = Vec3d.ZERO; previousSlot = weaponSlot = -1; weaponReadyTick = 0; connection = null;
    }
    @Override public void onDisable() {
        restoreWeapon(); retreating = false; escapeDirection = Vec3d.ZERO; connection = null; super.onDisable();
    }
}
