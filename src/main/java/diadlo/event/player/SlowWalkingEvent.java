package diadlo.event.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.event.Event;

@Environment(EnvType.CLIENT)
public class SlowWalkingEvent extends Event {
    private float multiplier = 0.2F;
    private float moveForward;
    private float moveStrafe;

    public SlowWalkingEvent(float moveForward, float moveStrafe) {
        this.moveForward = moveForward;
        this.moveStrafe = moveStrafe;
    }

    public void hook() {}
    public float getMultiplier() { return multiplier; }
    public void setMultiplier(float value) {
        if (Float.isFinite(value)) multiplier = Math.max(0.2F, Math.min(1.0F, value));
    }

    public float getMoveForward() {
        return this.moveForward;
    }

    public float getMoveStrafe() {
        return this.moveStrafe;
    }

    public void setMoveForward(float moveForward) {
        this.moveForward = moveForward;
    }

    public void setMoveStrafe(float moveStrafe) {
        this.moveStrafe = moveStrafe;
    }
}
