package diadlo.event.render;

import net.minecraft.client.util.math.MatrixStack;

import diadlo.event.Event;

public class GlassHandsRenderEvent extends Event {
    private GlassHandsRenderEvent.Phase phase;
    private MatrixStack matrices;
    private float tickDelta;

    public GlassHandsRenderEvent(
            GlassHandsRenderEvent.Phase phase, MatrixStack matrices, float tickDelta) {
        this.phase = phase;
        this.matrices = matrices;
        this.tickDelta = tickDelta;
    }

    public GlassHandsRenderEvent.Phase getPhase() {
        return this.phase;
    }

    public MatrixStack getMatrices() {
        return this.matrices;
    }

    public float getTickDelta() {
        return this.tickDelta;
    }

    public void setPhase(GlassHandsRenderEvent.Phase phase) {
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
