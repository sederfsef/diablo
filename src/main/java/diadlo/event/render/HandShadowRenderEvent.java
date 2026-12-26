package diadlo.event.render;

import net.minecraft.client.util.math.MatrixStack;

import diadlo.event.Event;

public class HandShadowRenderEvent extends Event {
    private HandShadowRenderEvent.Phase phase;
    private MatrixStack matrices;
    private float tickDelta;

    public HandShadowRenderEvent(
            HandShadowRenderEvent.Phase phase, MatrixStack matrices, float tickDelta) {
        this.phase = phase;
        this.matrices = matrices;
        this.tickDelta = tickDelta;
    }

    public HandShadowRenderEvent.Phase getPhase() {
        return this.phase;
    }

    public MatrixStack getMatrices() {
        return this.matrices;
    }

    public float getTickDelta() {
        return this.tickDelta;
    }

    public void setPhase(HandShadowRenderEvent.Phase phase) {
        this.phase = phase;
    }

    public void setMatrices(MatrixStack matrices) {
        this.matrices = matrices;
    }

    public void setTickDelta(float tickDelta) {
        this.tickDelta = tickDelta;
    }

    public static enum Phase {
        PRE,
        POST;
    }
}
