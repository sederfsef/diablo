package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.module.impl.movement.NoPush;
import diadlo.module.impl.movement.NoSlow;

@Environment(EnvType.CLIENT)
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "clipAtLedge()Z", at = @At("HEAD"), cancellable = true)
    private void diadlo$allowFall(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this != net.minecraft.client.MinecraftClient.getInstance().player) return;
        NoSlow noSlow = NoSlow.getInstance();
        if (noSlow != null && noSlow.enable) cir.setReturnValue(false);
    }

    @Inject(method = "isPushedByFluids()Z", at = @At("HEAD"), cancellable = true)
    private void onIsPushedByFluids(CallbackInfoReturnable<Boolean> cir) {
        if (Diadlo.isModInitialized()) {
            PlayerEntity self = (PlayerEntity) (Object) this;
            if (self instanceof ClientPlayerEntity) {
                NoPush noPush = NoPush.getInstance();
                if (noPush != null && noPush.enable && noPush.shouldIgnoreWater()) {
                    cir.setReturnValue(false);
                }
            }
        }
    }
}
