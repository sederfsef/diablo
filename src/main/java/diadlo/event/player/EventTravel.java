package diadlo.event.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import diadlo.event.Event;

@Environment(EnvType.CLIENT)
public class EventTravel extends Event {
    private final LivingEntity entity;
    private final Vec3d movementInput;

    public EventTravel(LivingEntity entity, Vec3d movementInput) {
        this.entity = entity;
        this.movementInput = movementInput;
    }

    public LivingEntity getEntity() {
        return this.entity;
    }

    public Vec3d getMovementInput() {
        return this.movementInput;
    }
}
