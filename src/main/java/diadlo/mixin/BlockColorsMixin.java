package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.GrassBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LilyPadBlock;
import net.minecraft.block.MossBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.ShortPlantBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.module.impl.visuals.Ambience;

@Environment(EnvType.CLIENT)
@Mixin(BlockColors.class)
public class BlockColorsMixin {
    @Inject(
            method =
                    "getColor(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/util/math/BlockPos;I)I",
            at = @At("RETURN"),
            cancellable = true)
    private void diadlo$onGetColor(
            BlockState state,
            BlockRenderView world,
            BlockPos pos,
            int tintIndex,
            CallbackInfoReturnable<Integer> cir) {
        if (Ambience.isHalloweenFoliage()) {
            int original = (Integer) cir.getReturnValue();
            if (original != -1 && tintIndex >= 0 && isPlantOrGreen(state, original)) {
                cir.setReturnValue(Ambience.getHalloweenColor(pos, original));
            }
        } else if (Ambience.isWinterFoliage()) {
            int original = (Integer) cir.getReturnValue();
            if (original != -1 && tintIndex >= 0 && isPlantOrGreen(state, original)) {
                cir.setReturnValue(Ambience.getWinterColor(pos, original));
            }
        } else if (Ambience.isSakuraFoliage()) {
            int original = (Integer) cir.getReturnValue();
            if (original != -1 && tintIndex >= 0 && isPlantOrGreen(state, original)) {
                cir.setReturnValue(Ambience.getSakuraColor(pos, original));
            }
        }
    }

    @Inject(
            method =
                    "getParticleColor(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)I",
            at = @At("RETURN"),
            cancellable = true)
    private void diadlo$onGetParticleColor(
            BlockState state, World world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (Ambience.isHalloweenFoliage()) {
            int original = (Integer) cir.getReturnValue();
            if (original != -1 && isPlantOrGreen(state, original)) {
                cir.setReturnValue(Ambience.getHalloweenColor(pos, original));
            }
        } else if (Ambience.isWinterFoliage()) {
            int original = (Integer) cir.getReturnValue();
            if (original != -1 && isPlantOrGreen(state, original)) {
                cir.setReturnValue(Ambience.getWinterColor(pos, original));
            }
        } else if (Ambience.isSakuraFoliage()) {
            int original = (Integer) cir.getReturnValue();
            if (original != -1 && isPlantOrGreen(state, original)) {
                cir.setReturnValue(Ambience.getSakuraColor(pos, original));
            }
        }
    }

    private static boolean isPlantOrGreen(BlockState state, int originalColor) {
        if (state == null) {
            return false;
        } else if (!state.getFluidState().isEmpty()) {
            return false;
        } else {
            Block block = state.getBlock();
            if (block instanceof FluidBlock || block instanceof RedstoneWireBlock) {
                return false;
            } else if (state.isIn(BlockTags.LEAVES)
                    || block instanceof LeavesBlock
                    || block instanceof GrassBlock
                    || block instanceof ShortPlantBlock
                    || block instanceof TallPlantBlock
                    || block instanceof VineBlock
                    || block instanceof LilyPadBlock
                    || block instanceof SugarCaneBlock
                    || block instanceof MossBlock) {
                return true;
            } else if (originalColor == -1) {
                return false;
            } else {
                int r = originalColor >> 16 & 0xFF;
                int g = originalColor >> 8 & 0xFF;
                int b = originalColor & 0xFF;
                return g > 55 && g > r + 15 && g > b + 15;
            }
        }
    }
}
