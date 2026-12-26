package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.NoRender;

@Environment(EnvType.CLIENT)
@Mixin(ParticleManager.class)
public class NoRenderParticleManagerMixin {
    @Inject(
            method =
                    "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onAddEmitter(
            Entity entity, ParticleEffect parameters, int maxAge, CallbackInfo ci) {
        if (Diadlo.get.manager.get(NoRender.class).enable
                && NoRender.elements.get("Партиклы тотема")
                && parameters.getType() == ParticleTypes.TOTEM_OF_UNDYING) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onAddParticle(
            ParticleEffect parameters,
            double x,
            double y,
            double z,
            double vx,
            double vy,
            double vz,
            CallbackInfoReturnable<Particle> cir) {
        if (parameters != null) {
            if (NoRender.isElementActive("Частицы")) {
                cir.setReturnValue(null);
            } else if (NoRender.isElementActive("Частицы удара")) {
                ParticleType<?> type = parameters.getType();
                if (type == ParticleTypes.CRIT
                        || type == ParticleTypes.ENCHANTED_HIT
                        || type == ParticleTypes.SWEEP_ATTACK) {
                    cir.setReturnValue(null);
                }
            }
        }
    }
}
