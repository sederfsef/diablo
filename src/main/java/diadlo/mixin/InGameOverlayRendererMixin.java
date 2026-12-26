package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.NoRender;

@Environment(EnvType.CLIENT)
@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(
            method =
                    "renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/texture/Sprite;)V",
            at = @At("HEAD"),
            cancellable = true)
    private static void onRenderFireOverlay(CallbackInfo ci) {
        NoRender nr = Diadlo.get.manager.get(NoRender.class);
        if (nr != null && nr.enable) {
            if (NoRender.elements.get("Огонь на экране")) {
                ci.cancel();
            } else {
                MinecraftClient client = MinecraftClient.getInstance();
                if (NoRender.elements.get("Лава на экране")
                        && client.player != null
                        && client.player.isInLava()) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(
            method =
                    "renderUnderwaterOverlay(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"),
            cancellable = true)
    private static void diadlo$onRenderUnderwaterOverlay(CallbackInfo ci) {
        NoRender nr = Diadlo.get.manager.get(NoRender.class);
        if (nr != null && nr.enable && NoRender.elements.get("Вода на экране")) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "renderInWallOverlay(Lnet/minecraft/client/texture/Sprite;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"),
            cancellable = true)
    private static void diadlo$onRenderInWallOverlay(CallbackInfo ci) {
        NoRender nr = Diadlo.get.manager.get(NoRender.class);
        if (nr != null && nr.enable && NoRender.elements.get("Оверлей в блоке")) {
            ci.cancel();
        }
    }
}
