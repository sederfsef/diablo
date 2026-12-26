package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;

@IModule(
        name = "OpenWalls",
        description = "Позволяет открывать контейнеры сквозь блоки",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class OpenWalls extends Module {
    private static OpenWalls instance;

    public OpenWalls() {
        instance = this;
    }

    public static OpenWalls getInstance() {
        return instance;
    }

    public static boolean isEnabled() {
        return instance != null && instance.enable;
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (this.enable
                && mc.player != null
                && mc.world != null
                && mc.options.useKey.isPressed()
                && !(mc.currentScreen instanceof HandledScreen)) {
            Vec3d eyePos = mc.player.getEyePos();
            Vec3d lookVec = mc.player.getRotationVec(1.0F);
            double reach = 5.0;
            Vec3d endPos = eyePos.add(lookVec.multiply(reach));
            BlockHitResult initialHit =
                    mc.world.raycast(
                            new RaycastContext(
                                    eyePos,
                                    endPos,
                                    ShapeType.COLLIDER,
                                    FluidHandling.NONE,
                                    mc.player));
            if (initialHit != null && initialHit.getType() == Type.BLOCK) {
                Block block = mc.world.getBlockState(initialHit.getBlockPos()).getBlock();
                if (this.isContainer(block)) {
                    return;
                }
            }

            for (double d = 0.5; d <= reach; d += 0.5) {
                Vec3d checkPos = eyePos.add(lookVec.multiply(d));
                BlockPos blockPos = BlockPos.ofFloored(checkPos);
                Block block = mc.world.getBlockState(blockPos).getBlock();
                if (this.isContainer(block)) {
                    mc.player.swingHand(Hand.MAIN_HAND);
                    mc.interactionManager.interactBlock(
                            mc.player,
                            Hand.MAIN_HAND,
                            new BlockHitResult(
                                    new Vec3d(
                                            blockPos.getX() + 0.5,
                                            blockPos.getY() + 1.0,
                                            blockPos.getZ() + 0.5),
                                    Direction.UP,
                                    blockPos,
                                    false));
                    return;
                }
            }
        }
    }

    private boolean isContainer(Block block) {
        return block instanceof ChestBlock
                || block instanceof BarrelBlock
                || block instanceof EnderChestBlock
                || block instanceof ShulkerBoxBlock
                || block instanceof HopperBlock;
    }
}
