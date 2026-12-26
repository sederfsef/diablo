package diadlo.engine.event;

import net.minecraft.item.Item;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class CooldownEvent extends Event implements IEvent {
    private final Item a;
    private final int b;

    public Item b() {
        return this.a;
    }

    public int c() {
        return this.b;
    }

    public CooldownEvent(Item item, int cooldown) {
        this.a = item;
        this.b = cooldown;
    }
}
