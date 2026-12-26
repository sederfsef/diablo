package diadlo.engine.event;

import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

import java.util.List;

public class TooltipEvent extends Event implements IEvent {
    private final ItemStack a;
    private final List<Text> b;

    public ItemStack b() {
        return this.a;
    }

    public List<Text> c() {
        return this.b;
    }

    public TooltipEvent(ItemStack stack, List<Text> lines) {
        this.a = stack;
        this.b = lines;
    }
}
