package diadlo.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;

import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;
import net.minecraft.util.math.MathHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.accessor.IItemGuiElementRenderState;
import diadlo.utils.render.RenderUtil;

@Mixin(GuiRenderer.class)
public class GuiRendererMixin {
    @ModifyArg(
            method =
                    "prepareItem(Lnet/minecraft/client/gui/render/state/ItemGuiElementRenderState;FFII)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/render/state/TexturedQuadGuiElementRenderState;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/texture/TextureSetup;Lorg/joml/Matrix3x2f;IIIIFFFFILnet/minecraft/client/gui/ScreenRect;Lnet/minecraft/client/gui/ScreenRect;)V"),
            index = 11)
    private int diadlo$applyItemAlpha(
            int originalColor, @Local(argsOnly = true) ItemGuiElementRenderState state) {
        if ((Object) state instanceof IItemGuiElementRenderState ext) {
            float alpha = ext.diadlo$getAlpha();
            if (alpha < 0.999F) {
                int a = MathHelper.clamp((int) (alpha * 255.0F), 0, 255);
                return a << 24 | a << 16 | a << 8 | a;
            }
        }

        return originalColor;
    }

    @Inject(method = "render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", at = @At("RETURN"))
    private void diadlo$onPostGuiRender(GpuBufferSlice slice, CallbackInfo ci) {
        RenderUtil.renderPostItemOverlays();
    }
}
