package diadlo.engine.config;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.stream.StreamSupport;

public class PotionCondition {
    private final RegistryEntry<StatusEffect> a;
    private final int b;
    private final int c;

    public RegistryEntry<StatusEffect> a() {
        return this.a;
    }

    public int b() {
        return this.b;
    }

    public int c() {
        return this.c;
    }

    public PotionCondition(
            RegistryEntry<StatusEffect> effect, int requiredLevel, int requiredDuration) {
        if (effect == null) {
            throw new IllegalArgumentException("Effect cannot be null");
        } else {
            this.a = effect;
            this.b = requiredLevel;
            this.c = requiredDuration;
        }
    }

    public boolean a(ItemStack stack) {
        PotionContentsComponent contents =
                (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
        return contents == null
                ? false
                : StreamSupport.<StatusEffectInstance>stream(
                                contents.getEffects().spliterator(), false)
                        .anyMatch(
                                effect ->
                                        effect.getEffectType().equals(this.a)
                                                && effect.getAmplifier() + 1 == this.b
                                                && effect.getDuration() >= this.c);
    }

    @Override
    public String toString() {
        return "PotionCondition{effect="
                + this.a.getKey().map(k -> k.getValue().toString()).orElse("unknown")
                + ", requiredLevel="
                + this.b
                + ", requiredDuration="
                + this.c
                + "}";
    }
}
