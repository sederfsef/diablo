package diadlo.mixin;

import net.minecraft.client.gui.render.state.ItemGuiElementRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import diadlo.accessor.IItemGuiElementRenderState;

@Mixin(ItemGuiElementRenderState.class)
public class ItemGuiElementRenderStateMixin implements IItemGuiElementRenderState {
    @Unique private float diadlo$alpha = 1.0F;

    @Override
    public float diadlo$getAlpha() {
        return this.diadlo$alpha;
    }

    @Override
    public void diadlo$setAlpha(float alpha) {
        this.diadlo$alpha = alpha;
    }
}
