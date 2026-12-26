package diadlo.engine.event;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

import java.util.Collections;
import java.util.List;

public class ContainerEvent extends Event implements IEvent {
    private final HandledScreen<?> screen;
    private final ScreenHandler handler;
    private final DrawContext context;
    private final List<Slot> slots;
    private final int mouseX;
    private final int mouseY;
    private final ContainerEvent.Phase phase;
    private Text title;

    public HandledScreen<?> b() {
        return this.screen;
    }

    public ScreenHandler c() {
        return this.handler;
    }

    public DrawContext d() {
        return this.context;
    }

    public List<Slot> e() {
        return this.slots;
    }

    public int f() {
        return this.mouseX;
    }

    public int g() {
        return this.mouseY;
    }

    public ContainerEvent.Phase h() {
        return this.phase;
    }

    public Text i() {
        return this.title;
    }

    public void a(Text title) {
        this.title = title;
    }

    public ContainerEvent(
            HandledScreen<?> screen,
            ScreenHandler handler,
            DrawContext context,
            List<Slot> slots,
            int mouseX,
            int mouseY,
            ContainerEvent.Phase phase,
            Text title) {
        this.screen = screen;
        this.handler = handler;
        this.context = context;
        this.slots = slots;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.phase = phase;
        this.title = title;
    }

    public ContainerEvent(
            HandledScreen<?> screen,
            ScreenHandler handler,
            DrawContext context,
            List<Slot> slots,
            int mouseX,
            int mouseY,
            ContainerEvent.Phase phase) {
        this(screen, handler, context, slots, mouseX, mouseY, phase, null);
    }

    public ContainerEvent(HandledScreen<?> screen, Text title) {
        this(
                screen,
                screen != null ? screen.getScreenHandler() : null,
                null,
                (List<Slot>)
                        (screen != null && screen.getScreenHandler() != null
                                ? screen.getScreenHandler().slots
                                : Collections.emptyList()),
                0,
                0,
                ContainerEvent.Phase.TITLE,
                title);
    }

    public ContainerEvent(
            HandledScreen<?> screen,
            DrawContext context,
            int mouseX,
            int mouseY,
            ContainerEvent.Phase phase) {
        this(
                screen,
                screen != null ? screen.getScreenHandler() : null,
                context,
                (List<Slot>)
                        (screen != null && screen.getScreenHandler() != null
                                ? screen.getScreenHandler().slots
                                : Collections.emptyList()),
                mouseX,
                mouseY,
                phase,
                null);
    }

    public static enum Phase {
        PRE,
        POST,
        TITLE;
    }
}
