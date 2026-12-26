package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Vec3d;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.event.EventManager;
import diadlo.event.entity.EntityDeathEvent;
import diadlo.event.player.EventJump;
import diadlo.event.player.EventTravel;
import diadlo.event.render.SwingDurationEvent;
import diadlo.module.impl.movement.NoPush;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique private final MinecraftClient client = MinecraftClient.getInstance();
    @Unique private static int jumpTicks = 0;

    @Shadow
    public abstract boolean hasStatusEffect(RegistryEntry<StatusEffect> var1);

    @Shadow
    @Nullable
    public abstract StatusEffectInstance getStatusEffect(RegistryEntry<StatusEffect> var1);

    @Inject(
            method = "travel(Lnet/minecraft/util/math/Vec3d;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onTravelHead(Vec3d movementInput, CallbackInfo ci) {
        if (Diadlo.isModInitialized()) {
            LivingEntity self = (LivingEntity) (Object) this;
            if (self instanceof ClientPlayerEntity) {
                EventTravel event = new EventTravel(self, movementInput);
                EventManager.call(event);
                if (event.isCancelled()) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = "jump()V", at = @At("HEAD"))
    public void jumpYo(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof ClientPlayerEntity) {
            EventManager.call(new EventJump());
        }
    }

    @Inject(method = "getHandSwingDuration()I", at = @At("HEAD"), cancellable = true)
    private void swingProgressHook(CallbackInfoReturnable<Integer> cir) {
        if (Diadlo.isModInitialized()) {
            MinecraftClient localClient = MinecraftClient.getInstance();
            if (localClient != null && localClient.player != null) {
                LivingEntity self = (LivingEntity) (Object) this;
                if (self == localClient.player) {
                    SwingDurationEvent event = new SwingDurationEvent();
                    EventManager.call(event);
                    if (event.isCancelled()) {
                        int duration = (int) Math.max(1.0F, event.getAnimation() * 6.0F);
                        cir.setReturnValue(duration);
                    }
                }
            }
        }
    }

    @ModifyConstant(method = "tickMovement()V", constant = @Constant(intValue = 10))
    private int modifyJumpTicks(int original) {
        return original;
    }

    @Inject(
            method = "pushAwayFrom(Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onPushAwayFrom(Entity entity, CallbackInfo ci) {
        if (Diadlo.isModInitialized()) {
            LivingEntity self = (LivingEntity) (Object) this;
            if (self instanceof ClientPlayerEntity) {
                NoPush noPush = NoPush.getInstance();
                if (noPush != null && noPush.enable) {
                    if (entity instanceof PlayerEntity && noPush.shouldIgnorePlayers()) {
                        ci.cancel();
                    } else if (entity instanceof FishingBobberEntity
                            && noPush.shouldIgnoreFishing()) {
                        ci.cancel();
                    }
                }
            }
        }
    }

    @Inject(method = "onDeath(Lnet/minecraft/entity/damage/DamageSource;)V", at = @At("TAIL"))
    private void triggerEntityDeathEvent(DamageSource damageSource, CallbackInfo ci) {
        if (Diadlo.isModInitialized()) {
            LivingEntity self = (LivingEntity) (Object) this;
            EventManager.call(new EntityDeathEvent(self, damageSource));
        }
    }
}
