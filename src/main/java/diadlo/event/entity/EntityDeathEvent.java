package diadlo.event.entity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

import org.jetbrains.annotations.Nullable;

import diadlo.event.Event;

public class EntityDeathEvent extends Event {
    private final LivingEntity entity;
    private final DamageSource source;

    public EntityDeathEvent(LivingEntity entity, DamageSource source) {
        this.entity = entity;
        this.source = source;
    }

    public EntityDeathEvent(LivingEntity entity) {
        this.entity = entity;
        this.source = null;
    }

    public LivingEntity getEntity() {
        return this.entity;
    }

    @Nullable
    public DamageSource getSource() {
        return this.source;
    }

    @Nullable
    public LivingEntity getKillerEntity() {
        return this.entity != null ? this.entity.getPrimeAdversary() : null;
    }
}
