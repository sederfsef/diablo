package diadlo.module.impl.player;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(name = "AutoMine", description = "Добывает выбранные видимые блоки", category = Category.PLAYER, bind = -1)
public class AutoMine extends Module {
    private final MultiBooleanSetting blocks = new MultiBooleanSetting("Блоки",
            new BooleanSetting("Камень", true), new BooleanSetting("Глубинный сланец", false),
            new BooleanSetting("Уголь", false), new BooleanSetting("Железо", false),
            new BooleanSetting("Медь", false), new BooleanSetting("Золото", false),
            new BooleanSetting("Лазурит", false), new BooleanSetting("Редстоун", false),
            new BooleanSetting("Алмаз", false), new BooleanSetting("Изумруд", false),
            new BooleanSetting("Незер-кварц", false), new BooleanSetting("Древние обломки", false));
    private final SliderSetting range = new SliderSetting("Радиус", 4.0, 1.0, 4.5, 0.1);
    private final SliderSetting turnSpeed = new SliderSetting("Скорость поворота", 15.0, 3.0, 45.0, 1.0);
    private BlockPos target;
    private boolean breaking;

    public AutoMine() { addSettings(blocks, range, turnSpeed); }
    private boolean selected(Block block) {
        return blocks.get("Камень") && block == Blocks.STONE
            || blocks.get("Глубинный сланец") && block == Blocks.DEEPSLATE
            || blocks.get("Уголь") && (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE)
            || blocks.get("Железо") && (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE)
            || blocks.get("Медь") && (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE)
            || blocks.get("Золото") && (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE)
            || blocks.get("Лазурит") && (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE)
            || blocks.get("Редстоун") && (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE)
            || blocks.get("Алмаз") && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE)
            || blocks.get("Изумруд") && (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE)
            || blocks.get("Незер-кварц") && block == Blocks.NETHER_QUARTZ_ORE
            || blocks.get("Древние обломки") && block == Blocks.ANCIENT_DEBRIS;
    }
    private BlockHitResult visible(BlockPos pos) {
        Vec3d eye = mc.player.getEyePos();
        return mc.world.raycast(new RaycastContext(eye, Vec3d.ofCenter(pos), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
    }
    private boolean valid(BlockPos pos) {
        if (pos == null || !selected(mc.world.getBlockState(pos).getBlock())) return false;
        BlockHitResult hit = visible(pos);
        return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)
                && mc.player.getEyePos().squaredDistanceTo(hit.getPos()) <= range.get() * range.get();
    }
    private BlockPos findTarget() {
        BlockPos origin = mc.player.getBlockPos(); int radius = (int) Math.ceil(range.get()) + 1;
        BlockPos best = null; double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.iterate(origin.add(-radius, -radius, -radius), origin.add(radius, radius, radius))) {
            if (!selected(mc.world.getBlockState(pos).getBlock())) continue;
            double distance = mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos));
            if (distance < bestDistance && valid(pos)) { bestDistance = distance; best = pos.toImmutable(); }
        }
        return best;
    }
    private void stopBreaking() {
        if (breaking && mc.interactionManager != null) mc.interactionManager.cancelBlockBreaking();
        breaking = false;
    }
    @EventInit public void onUpdate(EventUpdate event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) {
            stopBreaking(); target = null; return;
        }
        if (!valid(target)) { stopBreaking(); target = findTarget(); }
        if (target == null) return;
        Vec3d eye = mc.player.getEyePos(); Vec3d point = Vec3d.ofCenter(target); Vec3d delta = point.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)));
        float speed = turnSpeed.get().floatValue();
        mc.player.setYaw(mc.player.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - mc.player.getYaw()), -speed, speed));
        mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + MathHelper.clamp(pitch - mc.player.getPitch(), -speed, speed), -90.0F, 90.0F));
        Vec3d end = eye.add(mc.player.getRotationVec(1.0F).multiply(range.get()));
        BlockHitResult hit = mc.world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
        if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(target)) {
            if (mc.interactionManager.updateBlockBreakingProgress(target, hit.getSide())) {
                mc.player.swingHand(Hand.MAIN_HAND); breaking = true;
            }
        } else stopBreaking();
    }
    @Override public void onDisable() { stopBreaking(); target = null; super.onDisable(); }
}
