package diadlo.engine.event;

import net.minecraft.item.ItemStack;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class SyncEvent extends Event implements IEvent {
    private final int a;
    private ItemStack b;

    public void a(ItemStack stack) {
        this.b = stack;
    }

    public int b() {
        return this.a;
    }

    public ItemStack c() {
        return this.b;
    }

    public SyncEvent(int slot, ItemStack stack) {
        this.a = slot;
        this.b = stack;
    }
}
