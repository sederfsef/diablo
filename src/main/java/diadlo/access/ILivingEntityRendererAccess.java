package diadlo.access;

import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public interface ILivingEntityRendererAccess {
    void diadlo$invokeSetupTransforms(
            LivingEntityRenderState var1, MatrixStack var2, float var3, float var4);

    void diadlo$invokeScale(LivingEntityRenderState var1, MatrixStack var2);
}
