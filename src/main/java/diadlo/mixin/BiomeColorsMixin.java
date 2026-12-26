package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.module.impl.visuals.Ambience;

@Environment(EnvType.CLIENT)
@Mixin(BiomeColors.class)
public class BiomeColorsMixin {
    @Inject(
            method =
                    "getGrassColor(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/util/math/BlockPos;)I",
            at = @At("RETURN"),
            cancellable = true)
    private static void diadlo$onGetGrassColor(
            BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (Ambience.isHalloweenFoliage()) {
            cir.setReturnValue(Ambience.getHalloweenColor(pos, (Integer) cir.getReturnValue()));
        } else if (Ambience.isWinterFoliage()) {
            cir.setReturnValue(Ambience.getWinterColor(pos, (Integer) cir.getReturnValue()));
        } else if (Ambience.isSakuraFoliage()) {
            cir.setReturnValue(Ambience.getSakuraColor(pos, (Integer) cir.getReturnValue()));
        }
    }

    @Inject(
            method =
                    "getFoliageColor(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/util/math/BlockPos;)I",
            at = @At("RETURN"),
            cancellable = true)
    private static void diadlo$onGetFoliageColor(
            BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (Ambience.isHalloweenFoliage()) {
            cir.setReturnValue(Ambience.getHalloweenColor(pos, (Integer) cir.getReturnValue()));
        } else if (Ambience.isWinterFoliage()) {
            cir.setReturnValue(Ambience.getWinterColor(pos, (Integer) cir.getReturnValue()));
        } else if (Ambience.isSakuraFoliage()) {
            cir.setReturnValue(Ambience.getSakuraColor(pos, (Integer) cir.getReturnValue()));
        }
    }

    @Inject(
            method =
                    "getDryFoliageColor(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/util/math/BlockPos;)I",
            at = @At("RETURN"),
            cancellable = true)
    private static void diadlo$onGetDryFoliageColor(
            BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (Ambience.isHalloweenFoliage()) {
            cir.setReturnValue(Ambience.getHalloweenColor(pos, (Integer) cir.getReturnValue()));
        } else if (Ambience.isWinterFoliage()) {
            cir.setReturnValue(Ambience.getWinterColor(pos, (Integer) cir.getReturnValue()));
        } else if (Ambience.isSakuraFoliage()) {
            cir.setReturnValue(Ambience.getSakuraColor(pos, (Integer) cir.getReturnValue()));
        }
    }
}
