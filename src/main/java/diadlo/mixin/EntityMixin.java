package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.event.EventManager;
import diadlo.event.player.EventOnMovePost;
import diadlo.module.impl.visuals.NoRender;
import diadlo.module.impl.visuals.SeeInvisibles;

@Environment(EnvType.CLIENT)
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(
            method = "isInvisibleTo(Lnet/minecraft/entity/player/PlayerEntity;)Z",
            at = @At("HEAD"),
            cancellable = true)
    private void onIsInvisibleTo(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
        if (Diadlo.isModInitialized() && Diadlo.get.manager.get(SeeInvisibles.class).enable) {
            Entity self = (Entity) (Object) this;
            if (self instanceof PlayerEntity && self != MinecraftClient.getInstance().player) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "getTargetingMargin()F", at = @At("RETURN"), cancellable = true)
    private void client$getTargetingMargin(CallbackInfoReturnable<Float> cir) {}

    @Inject(method = "updateVelocity(FLnet/minecraft/util/math/Vec3d;)V", at = @At("TAIL"))
    private void onUpdateVelocity(float speed, Vec3d movementInput, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (MinecraftClient.getInstance().player != null
                && self.getId() == MinecraftClient.getInstance().player.getId()) {
            EventManager.call(new EventOnMovePost(speed, movementInput));
        }
    }

    @Inject(method = "isGlowing()Z", at = @At("HEAD"), cancellable = true)
    private void onIsGlowing(CallbackInfoReturnable<Boolean> cir) {
        if (NoRender.isElementActive("Свечение")) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null && (Object) this == mc.player) {
                cir.setReturnValue(false);
            }
        }
    }
}
