package diadlo.mixin;

import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.ColorHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.Nametags;
import diadlo.module.impl.visuals.SeeInvisibles;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Redirect(
            method =
                    "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/ColorHelper;mix(II)I"))
    private int onColorMix(int j, int mixColor) {
        if (j == 654311423 && Diadlo.isModInitialized()) {
            SeeInvisibles module = Diadlo.get.manager.get(SeeInvisibles.class);
            if (module != null && module.enable) {
                int alpha = (int) Math.round(SeeInvisibles.alpha.get().doubleValue() * 255.0);
                j = alpha << 24 | 16777215;
            }
        }

        return ColorHelper.mix(j, mixColor);
    }

    @Inject(
            method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z",
            at = @At("HEAD"),
            cancellable = true)
    private void onHasLabel(
            LivingEntity entity, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (Diadlo.get != null && Diadlo.get.manager != null) {
            Nametags nametags = Diadlo.get.manager.get(Nametags.class);
            if (nametags != null && nametags.enable && nametags.hidesVanillaLabel(entity)) {
                cir.setReturnValue(false);
            }
        }
    }
}
