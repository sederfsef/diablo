package diadlo.event.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.slot.Slot;

import diadlo.event.Event;

@Environment(EnvType.CLIENT)
public class SlotRenderContext extends Event {
    private final DrawContext context;
    private final Slot slot;
    private final int mouseX;
    private final int mouseY;

    public SlotRenderContext(DrawContext context, Slot slot, int mouseX, int mouseY) {
        this.context = context;
        this.slot = slot;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    public DrawContext getContext() {
        return this.context;
    }

    public DrawContext getDrawContext() {
        return this.context;
    }

    public Slot getSlot() {
        return this.slot;
    }

    public int getMouseX() {
        return this.mouseX;
    }

    public int getMouseY() {
        return this.mouseY;
    }
}
