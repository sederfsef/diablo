package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.LightmapTextureManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.FullBright;
import diadlo.module.impl.visuals.Ambience;

@Environment(EnvType.CLIENT)
@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Redirect(
            method = "update(F)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 1))
    private float getGammaValue(Double instance) {
        if (Diadlo.get != null && Diadlo.get.manager != null) {
            FullBright module = Diadlo.get.manager.get(FullBright.class);
            if (module != null && module.enable && module.mode.is("Гамма")) {
                return module.gammaStrength.get().floatValue();
            }
        }

        return Ambience.getLightingGamma(instance.floatValue());
    }
}
