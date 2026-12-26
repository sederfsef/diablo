package diadlo.engine.mixin;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.entry.RegistryEntry;

import diadlo.engine.render.AnimationUtil;

public interface IStatusEffectInstance {
    AnimationUtil getAnimation();

    int getInitialDuration();

    void setInitialDuration(int var1);

    int getDuration();

    int getAmplifier();

    RegistryEntry<StatusEffect> getEffectType();
}
