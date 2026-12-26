package diadlo.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import diadlo.session.IntegratedSession;

@Mixin(MinecraftClient.class)
public class SessionLaunchMixin {
    @Inject(method = "<init>(Lnet/minecraft/client/RunArgs;)V", at = @At("HEAD"))
    private static void diadlo$captureLaunch(RunArgs args, CallbackInfo ci) { IntegratedSession.capture(args); }
}
