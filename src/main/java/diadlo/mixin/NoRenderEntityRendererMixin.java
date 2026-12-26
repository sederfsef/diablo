package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.NoRender;
import diadlo.renderengine.EntityFramebufferCaptureManager;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderer.class)
public class NoRenderEntityRendererMixin {
    @Inject(
            method =
                    "getShadowRadius(Lnet/minecraft/client/render/entity/state/EntityRenderState;)F",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$hideShadow(EntityRenderState state, CallbackInfoReturnable<Float> cir) {
        if (diadlo$captureActive()) {
            cir.setReturnValue(0.0F);
        } else if (Diadlo.isModInitialized()) {
            NoRender nr = Diadlo.get.manager.get(NoRender.class);
            if (nr != null && nr.enable && NoRender.elements.get("Тени")) {
                cir.setReturnValue(0.0F);
            }
        }
    }

    @Inject(
            method =
                    "renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$hideNameInCapture(
            EntityRenderState state,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            CameraRenderState cameraState,
            CallbackInfo ci) {
        if (diadlo$captureActive()) {
            ci.cancel();
        }
    }

    private static boolean diadlo$captureActive() {
        EntityFramebufferCaptureManager capture = EntityFramebufferCaptureManager.getInstance();
        return capture.isCaptureFrameActive() || capture.isExecutingCapturePass();
    }
}
