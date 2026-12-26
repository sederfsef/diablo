package diadlo.mixin;

import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.accessor.IItemGuiElementRenderState;
import diadlo.utils.render.RenderUtil;

@Mixin(GuiRenderState.class)
public class GuiRenderStateMixin {
    @Inject(
            method = "addItem(Lnet/minecraft/client/gui/render/state/ItemGuiElementRenderState;)V",
            at = @At("HEAD"))
    private void diadlo$onAddItem(ItemGuiElementRenderState state, CallbackInfo ci) {
        if ((Object) state instanceof IItemGuiElementRenderState ext) {
            ext.diadlo$setAlpha(RenderUtil.currentItemAlpha);
        }
    }
}
