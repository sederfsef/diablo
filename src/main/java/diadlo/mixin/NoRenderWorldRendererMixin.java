package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.NoRender;

@Environment(EnvType.CLIENT)
@Mixin(WorldRenderer.class)
public class NoRenderWorldRendererMixin {
    @Inject(
            method =
                    "renderWeather(Lnet/minecraft/client/render/FrameGraphBuilder;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onRenderWeather(CallbackInfo ci) {
        if (Diadlo.get.manager.get(NoRender.class).enable && NoRender.elements.get("Дождь")) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "renderClouds(Lnet/minecraft/client/render/FrameGraphBuilder;Lnet/minecraft/client/option/CloudRenderMode;Lnet/minecraft/util/math/Vec3d;JFIF)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onRenderClouds(CallbackInfo ci) {
        NoRender nr = Diadlo.get.manager.get(NoRender.class);
        if (nr != null && nr.enable && NoRender.elements.get("Облака")) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "renderBlockEntities(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/state/WorldRenderState;Lnet/minecraft/client/render/command/OrderedRenderCommandQueueImpl;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onRenderBlockEntities(CallbackInfo ci) {
        NoRender nr = Diadlo.get.manager.get(NoRender.class);
        if (nr != null && nr.enable && NoRender.elements.get("Блок-сущности")) {
            ci.cancel();
        }
    }
}
