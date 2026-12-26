package diadlo.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.MotionEvent;
import diadlo.engine.event.TickEvent;
import diadlo.event.EventManager;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.EventMotion;
import diadlo.event.player.EventPostMotion;
import diadlo.event.player.SlowWalkingEvent;
import diadlo.event.player.UsingItemEvent;
import diadlo.module.impl.movement.NoPush;
import diadlo.module.impl.movement.NoSlow;

@Environment(EnvType.CLIENT)
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    @Shadow protected Input input;

    @ModifyExpressionValue(method = "applyMovementSpeedFactors",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getActiveItemSpeedMultiplier()F"))
    private float diadlo$itemUseMultiplier(float original) {
        NoSlow module = NoSlow.getInstance();
        return module != null ? module.a(original) : original;
    }

    @Inject(method = "isBlockedFromSprinting()Z", at = @At("HEAD"), cancellable = true)
    private void diadlo$allowItemSprint(CallbackInfoReturnable<Boolean> cir) {
        NoSlow noSlow = NoSlow.getInstance();
        if (noSlow != null && noSlow.allowSprint((ClientPlayerEntity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void onTickHead(CallbackInfo ci) {
        EventManager.call(new EventUpdate());
        diadlo.engine.core.EventManager.a((IEvent) (new TickEvent()));
    }

    @Redirect(
            method = "tickMovement()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/Input;tick()V"))
    private void deltaTickMovement(Input input) {
        input.tick();
        diadlo.module.impl.misc.autowarden.RotationController.方徃((ClientPlayerEntity) (Object) this);
    }

    @Inject(method = "sendMovementPackets()V", at = @At("HEAD"))
    private void onSendMovementPackets(CallbackInfo ci) {
        diadlo.module.impl.misc.autowarden.RotationController.方彶((ClientPlayerEntity) (Object) this);
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        diadlo.engine.core.EventManager.a(
                (IEvent)
                        (new MotionEvent(
                                player.getX(),
                                player.getY(),
                                player.getZ(),
                                player.getYaw(),
                                player.getPitch(),
                                player.isOnGround(),
                                player.isSneaking(),
                                player.isSprinting())));
    }

    @Inject(method = "sendMovementPackets()V", at = @At("TAIL"))
    private void onSendMovementPacketsTail(CallbackInfo ci) {
        diadlo.module.impl.misc.autowarden.RotationController.方彴((ClientPlayerEntity) (Object) this);
        EventManager.call(new EventPostMotion());
    }

    @Redirect(
            method = "tickMovementInput()V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F"))
    private float redirectRenderPitchUpdate(ClientPlayerEntity instance) {
        return instance.getPitch();
    }

    @ModifyExpressionValue(
            method =
                    "applyMovementSpeedFactors(Lnet/minecraft/util/math/Vec2f;)Lnet/minecraft/util/math/Vec2f;",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    private boolean usingItemHook(boolean original) {
        if (original) {
            UsingItemEvent event = new UsingItemEvent((byte) 1);
            EventManager.call(event);
            if (event.isCancelled()) {
                return false;
            }
        }

        return original;
    }

    @Redirect(
            method = "tickMovementInput()V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F"))
    private float redirectRenderYawUpdate(ClientPlayerEntity instance) {
        return instance.getYaw();
    }

    @Inject(method = "tickMovement()V", at = @At("HEAD"))
    private void onUpdateWalkingPlayer(CallbackInfo ci) {
        diadlo.module.impl.misc.autowarden.RotationController.方彵((ClientPlayerEntity) (Object) this);
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        if (player != null) {
            Box axisalignedbb = player.getBoundingBox();
            EventMotion eventPre =
                    new EventMotion(
                            player.getYaw(),
                            player.getPitch(),
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            player.isOnGround(),
                            axisalignedbb,
                            null);
            EventManager.call(eventPre);
            if (!eventPre.isCancelled()) {
                if (eventPre.getYaw() != player.getYaw()
                        || eventPre.getPitch() != player.getPitch()) {
                    player.setYaw(eventPre.getYaw());
                    player.setPitch(eventPre.getPitch());
                }

                if (eventPre.getPosX() != player.getX()
                        || eventPre.getPosY() != player.getY()
                        || eventPre.getPosZ() != player.getZ()) {
                    player.refreshPositionAndAngles(
                            eventPre.getPosX(),
                            eventPre.getPosY(),
                            eventPre.getPosZ(),
                            eventPre.getYaw(),
                            eventPre.getPitch());
                }

                boolean isAirborneElytra =
                        (player.isGliding()
                                        || player.getEquippedStack(EquipmentSlot.CHEST)
                                                .isOf(Items.ELYTRA))
                                && !player.isOnGround();
                if (isAirborneElytra) {
                    eventPre.setOnGround(false);
                    player.setOnGround(false);
                } else if (eventPre.isOnGround() != player.isOnGround()) {
                    player.setOnGround(eventPre.isOnGround());
                }
            }
        }
    }

    @Inject(method = "tickMovement()V", at = @At("RETURN"))
    private void diadlo$wardenRestoreRotation(CallbackInfo ci) {
        diadlo.module.impl.misc.autowarden.RotationController.方彳();
    }

    @Inject(method = "tickMovementInput()V", at = @At("RETURN"))
    private void diadlo$wardenRestoreInput(CallbackInfo ci) {
        diadlo.module.impl.misc.autowarden.RotationController.方彸((ClientPlayerEntity) (Object) this);
    }

    @Redirect(
            method =
                    "applyMovementSpeedFactors(Lnet/minecraft/util/math/Vec2f;)Lnet/minecraft/util/math/Vec2f;",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/util/math/Vec2f;multiply(F)Lnet/minecraft/util/math/Vec2f;",
                            ordinal = 1))
    private Vec2f preventSlowdownMultiply(Vec2f vec, float multiplier) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        if (multiplier == 0.2F && player.isUsingItem() && !player.hasVehicle()) {
            float moveForward = vec.y;
            float moveStrafe = vec.x;
            SlowWalkingEvent event = new SlowWalkingEvent(moveForward, moveStrafe);
            EventManager.call(event);
            event.hook();
            if (event.isCancelled()) {
                return vec;
            }
            return vec.multiply(event.getMultiplier());
        }

        return vec.multiply(multiplier);
    }

    @Inject(method = "pushOutOfBlocks(DD)V", at = @At("HEAD"), cancellable = true)
    private void onPushOutOfBlocks(double x, double z, CallbackInfo ci) {
        if (Diadlo.isModInitialized()) {
            NoPush noPush = NoPush.getInstance();
            if (noPush != null && noPush.enable && noPush.shouldIgnoreBlocks()) {
                ci.cancel();
            }
        }
    }

    @Unique
    private static float getMovementMultiplier(boolean positive, boolean negative) {
        if (positive == negative) {
            return 0.0F;
        } else {
            return positive ? 1.0F : -1.0F;
        }
    }
}
