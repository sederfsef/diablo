package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;

@Environment(EnvType.CLIENT)
@Mixin(DrawContext.class)
public class DrawContextStackOverlayMixin {
    @ModifyArg(
            method =
                    "drawStackCount(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;IIIZ)V"),
            index = 4)
    private int diadlo$applyStackCountAlpha(int color) {
        return RenderUtil.currentItemAlpha < 0.999F
                ? ColorUtil.applyOpacity(color, RenderUtil.currentItemAlpha)
                : color;
    }

    @ModifyArg(
            method = "drawItemBar(Lnet/minecraft/item/ItemStack;II)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/DrawContext;fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V"),
            index = 5)
    private int diadlo$applyItemBarAlpha(int color) {
        return RenderUtil.currentItemAlpha < 0.999F
                ? ColorUtil.applyOpacity(color, RenderUtil.currentItemAlpha)
                : color;
    }

    @ModifyArg(
            method = "drawCooldownProgress(Lnet/minecraft/item/ItemStack;II)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/DrawContext;fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V"),
            index = 5)
    private int diadlo$applyCooldownAlpha(int color) {
        if (RenderUtil.disableVanillaCooldown) {
            return 0;
        } else {
            return RenderUtil.currentItemAlpha < 0.999F
                    ? ColorUtil.applyOpacity(color, RenderUtil.currentItemAlpha)
                    : color;
        }
    }
}
