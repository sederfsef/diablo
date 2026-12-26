package diadlo.mixin;

import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import diadlo.access.ILivingEntityRendererAccess;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererAccessor implements ILivingEntityRendererAccess {
    @Shadow
    protected abstract void setupTransforms(
            LivingEntityRenderState var1, MatrixStack var2, float var3, float var4);

    @Shadow
    protected abstract void scale(LivingEntityRenderState var1, MatrixStack var2);

    @Override
    public void diadlo$invokeSetupTransforms(
            LivingEntityRenderState state, MatrixStack matrices, float bodyYaw, float scale) {
        this.setupTransforms(state, matrices, bodyYaw, scale);
    }

    @Override
    public void diadlo$invokeScale(LivingEntityRenderState state, MatrixStack matrices) {
        this.scale(state, matrices);
    }
}
