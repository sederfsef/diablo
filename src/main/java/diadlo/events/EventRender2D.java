package diadlo.events;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;

import diadlo.event.Event;

@Environment(EnvType.CLIENT)
public class EventRender2D extends Event {
    private MatrixStack matrixStack;
    private float partialTicks;
    private EventRender2D.Type type;

    public EventRender2D(MatrixStack matrixStack, float partialTicks) {
        this.matrixStack = matrixStack;
        this.partialTicks = partialTicks;
    }

    public MatrixStack getMatrixStack() {
        return this.matrixStack;
    }

    public void setMatrixStack(MatrixStack matrixStack) {
        this.matrixStack = matrixStack;
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }

    public void setPartialTicks(float partialTicks) {
        this.partialTicks = partialTicks;
    }

    public EventRender2D.Type getType() {
        return this.type;
    }

    public void setType(EventRender2D.Type type) {
        this.type = type;
    }

    public static enum Type {
        PRE,
        POST,
        HIGH;
    }
}
