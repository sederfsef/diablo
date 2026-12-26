package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import diadlo.module.impl.visuals.Ambience;

@Environment(EnvType.CLIENT)
@Mixin(World.class)
public abstract class CustomWorldWeatherMixin {
    @Inject(method = "getRainGradient(F)F", at = @At("RETURN"), cancellable = true)
    private void diadlo$rain(float tickDelta, CallbackInfoReturnable<Float> cir) {
        if (MinecraftClient.getInstance().world != (Object) this || !Ambience.isEnabled()) return;
        if (Ambience.weather.is("Ясно")) cir.setReturnValue(0.0F);
        else if (Ambience.weather.is("Дождь") || Ambience.weather.is("Гроза")) cir.setReturnValue(1.0F);
    }

    @Inject(method = "getThunderGradient(F)F", at = @At("RETURN"), cancellable = true)
    private void diadlo$thunder(float tickDelta, CallbackInfoReturnable<Float> cir) {
        if (MinecraftClient.getInstance().world != (Object) this || !Ambience.isEnabled()) return;
        if (Ambience.weather.is("Ясно") || Ambience.weather.is("Дождь")) cir.setReturnValue(0.0F);
        else if (Ambience.weather.is("Гроза")) cir.setReturnValue(1.0F);
    }
}
