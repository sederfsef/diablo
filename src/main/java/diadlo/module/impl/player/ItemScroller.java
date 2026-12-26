package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.slot.Slot;

import org.lwjgl.glfw.GLFW;

import diadlo.Diadlo;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.utils.other.TimerUtil;

import java.util.function.Consumer;

@IModule(
        name = "ItemScroller",
        description = "Позволяет быстро перекладывать вещи в инвентаре при зажатом Shift + ЛКМ",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ItemScroller extends Module {
    public final SliderSetting delay = new SliderSetting("Задержка", 15.0, 0.0, 100.0, 5.0);
    private final TimerUtil timer = new TimerUtil();
    private static int lastSlotId = -1;

    public ItemScroller() {
        this.addSettings(this.delay);
    }

    public static ItemScroller getInstance() {
        return Diadlo.get != null && Diadlo.get.manager != null
                ? Diadlo.get.manager.get(ItemScroller.class)
                : null;
    }

    public static int getLastSlotId() {
        return lastSlotId;
    }

    public static void setLastSlotId(int id) {
        lastSlotId = id;
    }

    public TimerUtil getTimer() {
        return this.timer;
    }

    @Override
    public void onDisable() {
        lastSlotId = -1;
        super.onDisable();
    }

    public static boolean isShiftAndLmbPressed() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getWindow() != null) {
            long handle = client.getWindow().getHandle();
            boolean isShift =
                    GLFW.glfwGetKey(handle, 340) == 1 || GLFW.glfwGetKey(handle, 344) == 1;
            boolean isLmb = GLFW.glfwGetMouseButton(handle, 0) == 1;
            return isShift && isLmb;
        } else {
            return false;
        }
    }

    public static void handleSlotHover(Slot slot, Consumer<Slot> clickAction) {
        ItemScroller scroller = getInstance();
        if (scroller == null || !scroller.isEnable()) {
            lastSlotId = -1;
        } else if (!isShiftAndLmbPressed()) {
            lastSlotId = -1;
        } else if (slot != null && slot.hasStack()) {
            long delayMs = scroller.delay.get().longValue();
            if (slot.id != lastSlotId
                    && (delayMs == 0L || scroller.timer.hasTimeElapsed(delayMs))) {
                lastSlotId = slot.id;
                clickAction.accept(slot);
                scroller.timer.reset();
            }
        }
    }
}
