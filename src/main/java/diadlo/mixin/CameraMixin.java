package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.event.EventManager;
import diadlo.event.player.EventRotation;
import diadlo.event.render.CameraClipEvent;
import diadlo.module.impl.combat.GodMode;
import diadlo.module.impl.movement.FreecamState;
import diadlo.module.impl.visuals.ThirdPerson;

@Environment(EnvType.CLIENT)
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Unique private EventRotation rotationEvent;
    @Unique private float originalYaw;
    @Unique private float originalPitch;
    @Unique private float diadlo$currentTickProgress;

    @Shadow
    protected abstract void setRotation(float var1, float var2);

    @Shadow
    protected abstract void setPos(Vec3d var1);

    @Shadow
    protected abstract void moveBy(float var1, float var2, float var3);

    @Inject(
            method = "update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V",
                            shift = Shift.AFTER))
    private void onUpdate(
            World area,
            Entity focusedEntity,
            boolean thirdPerson,
            boolean inverseView,
            float tickProgress,
            CallbackInfo ci) {
        this.diadlo$currentTickProgress = tickProgress;
        if (focusedEntity != null) {
            if (ThirdPerson.isActive()) {
                this.originalYaw = ThirdPerson.getCameraYaw();
                this.originalPitch = ThirdPerson.getCameraPitch();
                this.rotationEvent =
                        new EventRotation(this.originalYaw, this.originalPitch, tickProgress);
                this.setRotation(this.originalYaw, this.originalPitch);
                return;
            }

            this.originalYaw = focusedEntity.getYaw(tickProgress);
            this.originalPitch = focusedEntity.getPitch(tickProgress);
            this.rotationEvent =
                    new EventRotation(this.originalYaw, this.originalPitch, tickProgress);
            EventManager.call(this.rotationEvent);
            this.setRotation(this.rotationEvent.getYaw(), this.rotationEvent.getPitch());
        } else {
            this.rotationEvent = null;
        }
    }

    @Inject(
            method = "update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V",
            at = @At("RETURN"))
    private void onUpdateReturn(
            World area,
            Entity focusedEntity,
            boolean thirdPerson,
            boolean inverseView,
            float tickProgress,
            CallbackInfo ci) {
        this.rotationEvent = null;
        if (FreecamState.pos != null) {
            Vec3d renderPos =
                    FreecamState.prevPos != null
                            ? FreecamState.prevPos.lerp(FreecamState.pos, tickProgress)
                            : FreecamState.pos;
            this.setPos(renderPos);
            float renderYaw =
                    FreecamState.prevYaw + (FreecamState.yaw - FreecamState.prevYaw) * tickProgress;
            float renderPitch =
                    FreecamState.prevPitch
                            + (FreecamState.pitch - FreecamState.prevPitch) * tickProgress;
            this.setRotation(renderYaw, renderPitch);
        }
    }

    @Inject(method = "clipToSpace(F)F", at = @At("HEAD"), cancellable = true)
    private void onClipToSpaceInject(
            float desiredCameraDistance, CallbackInfoReturnable<Float> cir) {
        if (GodMode.isActive()) {
            cir.setReturnValue(
                    ThirdPerson.isCustomDistanceActive()
                            ? ThirdPerson.getCustomDistance()
                            : desiredCameraDistance);
        } else {
            CameraClipEvent event = new CameraClipEvent();
            EventManager.call(event);
            if (event.isCancelled()) {
                cir.setReturnValue(
                        ThirdPerson.isCustomDistanceActive()
                                ? ThirdPerson.getCustomDistance()
                                : desiredCameraDistance);
            }
        }
    }

    @ModifyVariable(method = "clipToSpace(F)F", at = @At("HEAD"), argsOnly = true)
    private float onClipToSpace(float desiredCameraDistance) {
        return ThirdPerson.isCustomDistanceActive()
                ? ThirdPerson.getCustomDistance()
                : desiredCameraDistance;
    }
}
