package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.engine.core.IEvent;
import diadlo.engine.event.LookEvent;
import diadlo.event.EventManager;
import diadlo.event.input.MouseUpdateEvent;
import diadlo.event.player.EventLook;
import diadlo.module.impl.visuals.ThirdPerson;

@Environment(EnvType.CLIENT)
@Mixin(Mouse.class)
public abstract class MouseMixin {
    @Inject(method = "updateMouse(D)V", at = @At("HEAD"), cancellable = true)
    private void cancelCameraMovement(CallbackInfo ci) {
        MouseUpdateEvent event = new MouseUpdateEvent(MinecraftClient.getInstance());
        EventManager.call(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "updateMouse(D)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"))
    private void onLook(ClientPlayerEntity player, double yaw, double pitch) {
        if (ThirdPerson.isActive()) {
            ThirdPerson tp = ThirdPerson.getInstance();
            if (tp != null) {
                tp.onMouseLook(yaw, pitch);
            }
        } else {
            LookEvent deltaLook = new LookEvent((float) yaw, (float) pitch);
            diadlo.engine.core.EventManager.a((IEvent) deltaLook);
            if (!deltaLook.a()) {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client != null && client.player != null) {
                    EventLook event = new EventLook(yaw, pitch);
                    EventManager.call(event);
                    if (!event.isCancelled()) {
                        player.changeLookDirection(event.yaw, event.pitch);
                    }
                }
            }
        }
    }

}
