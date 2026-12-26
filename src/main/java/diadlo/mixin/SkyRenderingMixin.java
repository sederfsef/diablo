package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.util.math.MatrixStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.Ambience;
import diadlo.module.impl.visuals.CustomSky;
import diadlo.module.impl.visuals.NoRender;
import diadlo.renderengine.render.SkyShaderRenderer;

@Environment(EnvType.CLIENT)
@Mixin(SkyRendering.class)
public class SkyRenderingMixin {
    private static boolean diadlo$skyActive() {
        try {
            CustomSky sky = Diadlo.get.manager.get(CustomSky.class);
            return sky != null && sky.enable;
        } catch (Throwable var1) {
            return false;
        }
    }

    @Inject(method = "renderTopSky(I)V", at = @At("HEAD"), cancellable = true)
    private void diadlo$renderTopSky(int color, CallbackInfo ci) {
        if (diadlo$skyActive()) {
            try {
                MinecraftClient mc = MinecraftClient.getInstance();
                Camera camera = mc.gameRenderer != null ? mc.gameRenderer.getCamera() : null;
                if (camera != null) {
                    CustomSky sky = Diadlo.get.manager.get(CustomSky.class);
                    SkyShaderRenderer.getInstance()
                            .render(
                                    sky.sky.get(),
                                    camera,
                                    sky.speed.get().floatValue(),
                                    sky.brightness.get().floatValue(),
                                    false,
                                    0,
                                    0.0F);
                }
            } catch (Exception var9) {
            }

            ci.cancel();
        }
    }

    @Inject(method = "renderSkyDark()V", at = @At("HEAD"), cancellable = true)
    private void diadlo$renderSkyDark(CallbackInfo ci) {
        if (diadlo$skyActive()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderGlowingSky(Lnet/minecraft/client/util/math/MatrixStack;FI)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$renderGlowingSky(
            MatrixStack matrices, float tickDelta, int color, CallbackInfo ci) {
        if (diadlo$skyActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderEndSky()V", at = @At("HEAD"), cancellable = true)
    private void diadlo$renderEndSky(CallbackInfo ci) {
        if (diadlo$skyActive()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderStars(FLnet/minecraft/client/util/math/MatrixStack;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$renderStars(CallbackInfo ci) {
        NoRender nr =
                Diadlo.get != null && Diadlo.get.manager != null
                        ? Diadlo.get.manager.get(NoRender.class)
                        : null;
        if (nr != null && nr.enable && NoRender.elements.get("Звёзды") || diadlo$skyActive()) {
            ci.cancel();
        }
    }
    @Inject(method = "renderCelestialBodies", at = @At("HEAD"), cancellable = true)
    private void diadlo$hideVanillaSunAndMoon(CallbackInfo ci) {
        if (diadlo$skyActive()) ci.cancel();
    }

}
