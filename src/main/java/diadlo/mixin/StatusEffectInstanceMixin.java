package diadlo.mixin;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.engine.mixin.IStatusEffectInstance;
import diadlo.engine.render.AnimationUtil;

@Mixin(StatusEffectInstance.class)
public abstract class StatusEffectInstanceMixin implements IStatusEffectInstance {
    @Unique private final AnimationUtil animation = new AnimationUtil();
    @Unique private int initialDuration;

    @Shadow
    @Override
    public abstract int getDuration();

    @Shadow
    @Override
    public abstract int getAmplifier();

    @Shadow
    @Override
    public abstract RegistryEntry<StatusEffect> getEffectType();

    @Override
    public AnimationUtil getAnimation() {
        return this.animation;
    }

    @Override
    public int getInitialDuration() {
        if (this.initialDuration <= 0) {
            this.initialDuration = this.getDuration();
        }

        return this.initialDuration;
    }

    @Override
    public void setInitialDuration(int initialDuration) {
        this.initialDuration = initialDuration;
    }

    @Inject(
            method = "<init>*(Lnet/minecraft/registry/entry/RegistryEntry;)V",
            at = @At("RETURN"),
            require = 0)
    private void onInit(CallbackInfo ci) {
        if (this.initialDuration <= 0) {
            this.initialDuration = this.getDuration();
        }
    }
}
