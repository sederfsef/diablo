package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.module.impl.visuals.Ambience;

@Environment(EnvType.CLIENT)
@Mixin(World.class)
public class ClientWorldTimeMixin {
    @Inject(method = "getTimeOfDay()J", at = @At("RETURN"), cancellable = true)
    private void onGetTimeOfDay(CallbackInfoReturnable<Long> cir) {
        if ((Object) this instanceof ClientWorld && Ambience.isEnabled()) {
            cir.setReturnValue(Ambience.getVisualTime((Long) cir.getReturnValue()));
        }
    }
}
