package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.module.impl.visuals.Ambience;
import diadlo.renderengine.render.pipeline.SaturationPipeline;

@Environment(EnvType.CLIENT)
@Mixin(value = InGameHud.class, priority = 900)
public class SaturationGameRendererMixin {
    @Unique private SaturationPipeline saturationPipeline;
    @Unique private diadlo.renderengine.postfx.MotionBlurRenderer motionBlur;

    @Unique
    private diadlo.module.impl.visuals.MotionBlur DiadloModule() {
        return diadlo.Diadlo.get != null && diadlo.Diadlo.get.manager != null
            ? diadlo.Diadlo.get.manager.get(diadlo.module.impl.visuals.MotionBlur.class) : null;
    }
    @Inject(
            method =
                    "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At("HEAD"))
    private void onBeforeHudRender(
            DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (motionBlur == null) motionBlur = new diadlo.renderengine.postfx.MotionBlurRenderer();
        try { motionBlur.render(mc); }
        catch (RuntimeException error) {
            motionBlur.close();
            System.err.println("[Diadlo client] Motion Blur failed: " + error);
            diadlo.module.impl.visuals.MotionBlur module = DiadloModule();
            if (module != null && module.enable) module.setState(false);
        }
        if (Ambience.isEnabled()
                && Ambience.changeSaturation.get()
                && mc.player != null
                && mc.world != null) {
            float saturation = Ambience.getSaturation();
            if (saturation != 1.0F) {
                if (this.saturationPipeline == null) {
                    this.saturationPipeline = new SaturationPipeline();
                }

                try {
                    this.saturationPipeline.applySaturation(mc, saturation);
                } catch (Exception var7) {
                    System.err.println("[Diadlo client] Saturation error: " + var7.getMessage());
                }
            }
        }
    }
}
