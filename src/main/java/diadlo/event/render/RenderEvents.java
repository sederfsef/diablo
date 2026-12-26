package diadlo.event.render;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.Profilers;

public class RenderEvents {
    public static final Event<RenderEvents.RenderEvent<MatrixStack>> AFTER_WORLD = create();
    public static final Event<RenderEvents.RenderEvent<DrawContext>> HUD = create();

    private static <T> Event<RenderEvents.RenderEvent<T>> create() {
        return EventFactory.createArrayBacked(
                RenderEvents.RenderEvent.class,
                listeners ->
                        element -> {
                            Profiler prof = Profilers.get();

                            for (RenderEvents.RenderEvent<T> listener : listeners) {
                                prof.push("handler: " + listener.toString());
                                listener.rendered((T) element);
                                prof.pop();
                            }
                        });
    }

    @FunctionalInterface
    public interface RenderEvent<T> {
        void rendered(T var1);
    }
}
