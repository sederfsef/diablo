package diadlo.module.impl.player;

import net.minecraft.block.Blocks;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.combat.CreeperGuard;
import diadlo.utils.player.FarmRules;

@IModule(name = "AutoSugarCane", description = "Срезает видимый тростник рядом, сохраняя нижний блок", category = Category.PLAYER, bind = -1)
public final class AutoSugarCane extends Module {
    private final SliderSetting range = new SliderSetting("Радиус", 4, 1, 4.5, 0.1);
    private final SliderSetting turnSpeed = new SliderSetting("Скорость поворота", 25, 5, 90, 1);
    private BlockPos target;
    private int searchTicks;
    private boolean breaking;
    public AutoSugarCane() { addSettings(range, turnSpeed); }
    private double reach() { return Math.min(range.get(), mc.player.getBlockInteractionRange()); }
    private boolean harvestable(BlockPos pos) {
        return pos != null && FarmRules.harvest(mc.world.getBlockState(pos).isOf(Blocks.SUGAR_CANE),
                mc.world.getBlockState(pos.down()).isOf(Blocks.SUGAR_CANE));
    }
    private BlockHitResult ray(Vec3d point) {
        return mc.world.raycast(new RaycastContext(mc.player.getEyePos(), point,
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
    }
    private boolean valid(BlockPos pos) {
        if (!harvestable(pos)) return false;
        BlockHitResult hit = ray(Vec3d.ofCenter(pos));
        return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)
                && mc.player.getEyePos().squaredDistanceTo(hit.getPos()) <= reach() * reach();
    }
    private BlockPos find() {
        BlockPos origin = mc.player.getBlockPos();
        int radius = (int) Math.ceil(reach());
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.iterate(origin.add(-radius, -radius, -radius), origin.add(radius, radius, radius))) {
            if (!harvestable(pos)) continue;
            double distance = mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos));
            if (distance < nearest && valid(pos)) { best = pos.toImmutable(); nearest = distance; }
        }
        return best;
    }
    private void stop() {
        if (breaking && mc.interactionManager != null) mc.interactionManager.cancelBlockBreaking();
        breaking = false;
    }
    @EventInit public void tick(EventUpdate event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || !mc.player.isAlive()
                || mc.currentScreen != null || !mc.isWindowFocused() || mc.player.isUsingItem()
                || mc.player.hasVehicle() || mc.player.isSpectator() || CreeperGuard.hasNearbyThreat()) {
            stop(); target = null; return;
        }
        if (!valid(target)) {
            stop(); target = null;
            if (searchTicks-- > 0) return;
            searchTicks = 3;
            target = find();
        }
        if (target == null) return;
        Vec3d delta = Vec3d.ofCenter(target).subtract(mc.player.getEyePos());
        float yaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90;
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, Math.hypot(delta.x, delta.z)));
        float speed = turnSpeed.get().floatValue();
        mc.player.setYaw(mc.player.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - mc.player.getYaw()), -speed, speed));
        mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + MathHelper.clamp(pitch - mc.player.getPitch(), -speed, speed), -90, 90));
        BlockHitResult hit = ray(mc.player.getEyePos().add(mc.player.getRotationVec(1).multiply(reach())));
        if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(target) && harvestable(target)) {
            breaking = true;
            if (mc.interactionManager.updateBlockBreakingProgress(target, hit.getSide())) mc.player.swingHand(Hand.MAIN_HAND);
        } else stop();
    }
    @EventInit public void worldChanged(EventChangeWorld event) { breaking = false; target = null; searchTicks = 0; }
    @Override public void onDisable() { stop(); target = null; searchTicks = 0; super.onDisable(); }
}
