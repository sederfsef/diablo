package diadlo.module.impl.player;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import diadlo.event.render.EventRender3D;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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

@IModule(name = "MineHelper", description = "Добывает выбранные видимые блоки", category = Category.PLAYER, bind = -1)
public class MineHelper extends Module {
    private final MultiBooleanSetting blocks = new MultiBooleanSetting("Копать",
            new BooleanSetting("Уголь", false), new BooleanSetting("Железо", false),
            new BooleanSetting("Золото", false),
            new BooleanSetting("Лазурит", false), new BooleanSetting("Редстоун", false),
            new BooleanSetting("Алмаз", false), new BooleanSetting("Изумруд", false),
            new BooleanSetting("Незер-кварц", false), new BooleanSetting("Древние обломки", false));
    private final MultiBooleanSetting highlightedBlocks = new MultiBooleanSetting("Подсвечивать",
            new BooleanSetting("Уголь", false), new BooleanSetting("Железо", false),
            new BooleanSetting("Медь", false), new BooleanSetting("Золото", false),
            new BooleanSetting("Лазурит", false), new BooleanSetting("Редстоун", false),
            new BooleanSetting("Алмаз", false), new BooleanSetting("Изумруд", false),
            new BooleanSetting("Незер-кварц", false), new BooleanSetting("Древние обломки", false));
    private final SliderSetting range = new SliderSetting("Радиус", 4.0, 1.0, 4.5, 0.1);
    private final SliderSetting turnSpeed = new SliderSetting("Скорость поворота", 15.0, 3.0, 45.0, 1.0);
    private final BooleanSetting bulldozer = new BooleanSetting("Бульдозер 3x3", false);
    private final BooleanSetting dropJunk = new BooleanSetting("Выбрасывать мусор", false);
    private final MultiBooleanSetting junk = new MultiBooleanSetting("Что выбрасывать",
            new BooleanSetting("Камень", false), new BooleanSetting("Булыжник", false), new BooleanSetting("Гранит", false),
            new BooleanSetting("Диорит", false), new BooleanSetting("Андезит", false),
            new BooleanSetting("Булыжный сланец", false), new BooleanSetting("Гравий", false),
            new BooleanSetting("Земля", false), new BooleanSetting("Незерак", false));
    private int dropCooldown;
    private final BooleanSetting highlight = new BooleanSetting("Подсветка руды", false);
    private final SliderSetting highlightRange = new SliderSetting("Радиус подсветки", 10.0, 4.0, 16.0, 1.0).hidden(() -> !highlight.get());
    private static final RenderPipeline PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
            .withLocation(Identifier.of("diadlo", "minehelper_ores"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false).withBlend(BlendFunction.TRANSLUCENT).build());
    private static final RenderLayer LAYER = RenderLayer.of("minehelper_ores", RenderSetup.builder(PIPELINE).expectedBufferSize(8192).translucent().build());
    private final List<BlockPos> highlighted = new ArrayList<>();
    private BufferAllocator allocator;
    private VertexConsumerProvider.Immediate buffers;
    private int scanTicks;
    private BlockPos target;
    private boolean breaking;
    private float silentYaw, silentPitch;
    private boolean rotationActive;
    private Vec3d previousPosition;
    private int stationaryTicks;

    public MineHelper() { addSettings(blocks, range, turnSpeed, bulldozer, highlight, highlightRange, highlightedBlocks, dropJunk, junk); }
    private boolean selected(MultiBooleanSetting choices, Block block) {
        return choices.get("Камень") && block == Blocks.STONE
            || choices.get("Глубинный сланец") && block == Blocks.DEEPSLATE
            || choices.get("Уголь") && (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE)
            || choices.get("Железо") && (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE)
            || choices.get("Медь") && (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE)
            || choices.get("Золото") && (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE)
            || choices.get("Лазурит") && (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE)
            || choices.get("Редстоун") && (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE)
            || choices.get("Алмаз") && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE)
            || choices.get("Изумруд") && (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE)
            || choices.get("Незер-кварц") && block == Blocks.NETHER_QUARTZ_ORE
            || choices.get("Древние обломки") && block == Blocks.ANCIENT_DEBRIS;
    }
    private boolean inside(BlockPos p) {
        return p.getX() >= 69 && p.getX() <= 89 && p.getY() >= 76 && p.getY() <= 85 && p.getZ() >= -8 && p.getZ() <= 11;
    }
    private BlockHitResult visible(BlockPos pos) {
        Vec3d eye = mc.player.getEyePos();
        double[][] points = {{0.5,0.5,0.5},{0.05,0.5,0.5},{0.95,0.5,0.5},{0.5,0.05,0.5},{0.5,0.95,0.5},{0.5,0.5,0.05},{0.5,0.5,0.95}};
        for (double[] point : points) {
            Vec3d end = new Vec3d(pos.getX()+point[0], pos.getY()+point[1], pos.getZ()+point[2]);
            BlockHitResult hit = mc.world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
            if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos) && eye.squaredDistanceTo(hit.getPos()) <= range.get() * range.get()) return hit;
        }
        return null;
    }
    private boolean valid(BlockPos pos) {
        if (pos == null || !inside(pos) || !selected(blocks, mc.world.getBlockState(pos).getBlock())) return false;
        BlockHitResult hit = visible(pos);
        return hit != null && (!bulldozer.get() || areaInside(pos, hit.getSide()));
    }
    private BlockPos areaPos(BlockPos center, Direction side, int a, int b) {
        return switch (side.getAxis()) {
            case X -> center.add(0, a, b);
            case Y -> center.add(a, 0, b);
            case Z -> center.add(a, b, 0);
        };
    }
    private boolean areaInside(BlockPos center, Direction side) {
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++)
            if (!inside(areaPos(center, side, a, b))) return false;
        return true;
    }
    private int areaScore(BlockPos center, Direction side) {
        int score = 0;
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++)
            if (selected(blocks, mc.world.getBlockState(areaPos(center, side, a, b)).getBlock())) score++;
        return score;
    }
    private BlockPos findTarget() {
        BlockPos origin = mc.player.getBlockPos(); int radius = (int) Math.ceil(range.get()) + 1;
        BlockPos best = null; double bestDistance = Double.MAX_VALUE; int bestScore = -1;
        for (BlockPos pos : BlockPos.iterate(origin.add(-radius, -radius, -radius), origin.add(radius, radius, radius))) {
            if (!inside(pos) || !selected(blocks, mc.world.getBlockState(pos).getBlock())) continue;
            double distance = mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos));
            BlockHitResult hit = visible(pos);
            if (hit == null || bulldozer.get() && !areaInside(pos, hit.getSide())) continue;
            int score = bulldozer.get() ? areaScore(pos, hit.getSide()) : 0;
            if (score > bestScore || score == bestScore && distance < bestDistance) {
                bestScore = score; bestDistance = distance; best = pos.toImmutable();
            }
        }
        return best;
    }
    private void stopBreaking() {
        if (breaking && mc.interactionManager != null) mc.interactionManager.cancelBlockBreaking();
        breaking = false;
    }
    @EventInit public void onUpdate(EventUpdate event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) {
            resetRotation(); stopBreaking(); target = null; highlighted.clear(); scanTicks = 0; rotationActive = false; previousPosition = null; stationaryTicks = 0; return;
        }
        discardJunk();
        if (highlight.get()) {
            if (--scanTicks <= 0) { scanTicks = 20; scanOres(); }
        } else { highlighted.clear(); scanTicks = 0; }
        if (!valid(target)) { stopBreaking(); target = findTarget(); }
        if (target == null) { resetRotation(); return; }
        Vec3d eye = mc.player.getEyePos();
        BlockHitResult visibleHit = visible(target);
        if (visibleHit == null) { stopBreaking(); target = null; resetRotation(); return; }
        Vec3d point = visibleHit.getPos().lerp(Vec3d.ofCenter(target), 0.02);
        Vec3d delta = point.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z)));
        if (!rotationActive) { silentYaw = mc.player.getYaw(); silentPitch = mc.player.getPitch(); rotationActive = true; }
        float speed = turnSpeed.get().floatValue();
        silentYaw += MathHelper.clamp(MathHelper.wrapDegrees(yaw - silentYaw), -speed, speed);
        silentPitch = MathHelper.clamp(silentPitch + MathHelper.clamp(pitch - silentPitch, -speed, speed), -90.0F, 90.0F);
        Vec3d end = eye.add(Vec3d.fromPolar(silentPitch, silentYaw).multiply(range.get()));
        BlockHitResult hit = mc.world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
        if (mc.getNetworkHandler() != null) mc.getNetworkHandler().sendPacket(new LookAndOnGround(silentYaw, silentPitch, mc.player.isOnGround(), mc.player.horizontalCollision));
        if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(target)
                && (!bulldozer.get() || areaInside(target, hit.getSide()))) {
            if (mc.interactionManager.updateBlockBreakingProgress(target, hit.getSide())) {
                mc.player.swingHand(Hand.MAIN_HAND); breaking = true;
            }
        } else stopBreaking();
    }

    public boolean isAutomaticBreaking() {
        return enable && breaking && target != null && mc.currentScreen == null;
    }
    private void resetRotation() {
        if (rotationActive && mc.player != null && mc.getNetworkHandler() != null)
            mc.getNetworkHandler().sendPacket(new LookAndOnGround(mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround(), mc.player.horizontalCollision));
        rotationActive = false;
    }
    private boolean isJunk(ItemStack stack) {
        return junk.get("Камень") && stack.isOf(Items.STONE)
            || junk.get("Булыжник") && stack.isOf(Items.COBBLESTONE)
            || junk.get("Гранит") && stack.isOf(Items.GRANITE)
            || junk.get("Диорит") && stack.isOf(Items.DIORITE)
            || junk.get("Андезит") && stack.isOf(Items.ANDESITE)
            || junk.get("Булыжный сланец") && stack.isOf(Items.COBBLED_DEEPSLATE)
            || junk.get("Гравий") && stack.isOf(Items.GRAVEL)
            || junk.get("Земля") && stack.isOf(Items.DIRT)
            || junk.get("Туф") && stack.isOf(Items.TUFF)
            || junk.get("Незерак") && stack.isOf(Items.NETHERRACK);
    }
    private void discardJunk() {
        Vec3d position = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        boolean still = previousPosition != null && previousPosition.squaredDistanceTo(position) < 0.0001
                && mc.player.isOnGround()
                && mc.player.getVelocity().x * mc.player.getVelocity().x
                   + mc.player.getVelocity().z * mc.player.getVelocity().z < 0.0001
                && !mc.options.forwardKey.isPressed() && !mc.options.backKey.isPressed()
                && !mc.options.leftKey.isPressed() && !mc.options.rightKey.isPressed() && !mc.options.jumpKey.isPressed();
        previousPosition = position;
        stationaryTicks = still ? stationaryTicks + 1 : 0;
        if (!dropJunk.get()) { dropCooldown = 0; return; }
        if (stationaryTicks < 5) return;
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler
                || !mc.player.playerScreenHandler.getCursorStack().isEmpty()) return;
        if (dropCooldown > 0) { dropCooldown--; return; }
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && isJunk(stack)) {
                int slot = i < 9 ? i + 36 : i;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 1, SlotActionType.THROW, mc.player);
                dropCooldown = 10;
                break;
            }
        }
    }
    private void scanOres() {
        highlighted.clear();
        int radius = highlightRange.get().intValue(); BlockPos origin = mc.player.getBlockPos();
        for (BlockPos pos : BlockPos.iterate(origin.add(-radius, -radius, -radius), origin.add(radius, radius, radius))) {
            if (!mc.world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) continue;
            if (origin.getSquaredDistance(pos) > radius * radius) continue;
            Block block = mc.world.getBlockState(pos).getBlock();
            if (selected(highlightedBlocks, block)) highlighted.add(pos.toImmutable());
        }
    }
    @EventInit private void renderOres(EventRender3D event) {
        if (!highlight.get() || mc.world == null || mc.player == null || highlighted.isEmpty()) return;
        if (allocator == null) { allocator = new BufferAllocator(262144); buffers = VertexConsumerProvider.immediate(allocator); }
        Vec3d camera = mc.gameRenderer.getCamera().getCameraPos();
        Matrix4f matrix = event.getMatrixStack().peek().getPositionMatrix();
        VertexConsumer vertices = buffers.getBuffer(LAYER);
        for (BlockPos pos : highlighted) {
            Block block = mc.world.getBlockState(pos).getBlock();
            if (!selected(highlightedBlocks, block)) continue;
            int color = blockColor(block);
            float x = (float)(pos.getX() - camera.x), y = (float)(pos.getY() - camera.y), z = (float)(pos.getZ() - camera.z);
            face(vertices, matrix, color, x,y,z, x+1,y,z, x+1,y+1,z, x,y+1,z);
            face(vertices, matrix, color, x,y,z+1, x+1,y,z+1, x+1,y+1,z+1, x,y+1,z+1);
            face(vertices, matrix, color, x,y,z, x,y,z+1, x,y+1,z+1, x,y+1,z);
            face(vertices, matrix, color, x+1,y,z, x+1,y,z+1, x+1,y+1,z+1, x+1,y+1,z);
            face(vertices, matrix, color, x,y,z, x+1,y,z, x+1,y,z+1, x,y,z+1);
            face(vertices, matrix, color, x,y+1,z, x+1,y+1,z, x+1,y+1,z+1, x,y+1,z+1);
        }
        buffers.draw();
    }
    private static int blockColor(Block block) {
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) return 0x44e5f2;
        if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE) return 0x365ce8;
        if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE) return 0xf23737;
        if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) return 0x30e66b;
        if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE) return 0xffd12d;
        if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) return 0xe7be9a;
        if (block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE) return 0xf58236;
        if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE) return 0x606070;
        if (block == Blocks.NETHER_QUARTZ_ORE) return 0xf3eeee;
        if (block == Blocks.ANCIENT_DEBRIS) return 0x986047;
        if (block == Blocks.DEEPSLATE) return 0x777e93;
        return 0xb9b9b9;
    }
    private static void face(VertexConsumer v, Matrix4f m, int color, float ax,float ay,float az,float bx,float by,float bz,float cx,float cy,float cz,float dx,float dy,float dz) {
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        v.vertex(m,ax,ay,az).color(r,g,b,0.28f); v.vertex(m,bx,by,bz).color(r,g,b,0.28f);
        v.vertex(m,cx,cy,cz).color(r,g,b,0.28f); v.vertex(m,dx,dy,dz).color(r,g,b,0.28f);
    }
    @Override public void onDisable() { resetRotation(); stopBreaking(); target = null; highlighted.clear(); scanTicks = 0; rotationActive = false; previousPosition = null; stationaryTicks = 0; if (allocator != null) { allocator.close(); allocator = null; buffers = null; } super.onDisable(); }
}
