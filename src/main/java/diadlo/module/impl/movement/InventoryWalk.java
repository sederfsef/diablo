package diadlo.module.impl.movement;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.sync.ItemStackHash;
import org.lwjgl.glfw.GLFW;
import diadlo.event.EventInit;
import diadlo.event.Priority;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.EventInput;
import diadlo.event.player.ScreenCloseEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.ui.gui.DropDown;

@IModule(name = "GuiMove", description = "Ходьба с открытым инвентарём",
        category = Category.MOVEMENT, bind = -1)
public final class InventoryWalk extends Module {
    private final ModeSetting mode = new ModeSetting("Режим", "Spookytime", "Spookytime", "Grim", "SpaceTime");
    private final List<ClickSlotC2SPacket> pending = new ArrayList<>();
    private CloseHandledScreenC2SPacket closePacket;
    private boolean replaying;
    private Object connection;
    private boolean changed;
    private boolean pauseMovement;

    public boolean hasPendingInventoryClicks() { return enable && !pending.isEmpty(); }

    private void flush() {
        var network = mc.getNetworkHandler();
        if (network == null || network != connection) { pending.clear(); closePacket = null; return; }
        replaying = true;
        try {
            for (var packet : pending) network.sendPacket(packet);
            if (closePacket != null) network.sendPacket(closePacket);
        } finally { replaying = false; pending.clear(); closePacket = null; }
    }
    private int pauseTicks;

    public InventoryWalk() {
        addSettings(mode);
    }

    @Override
    public void load(JsonObject object) {
        super.load(object);
        MovementSettings.restore(mode, object);
    }

    private static boolean pressed(KeyBinding binding) {
        if (binding.isUnbound()) return false;
        var key = InputUtil.fromTranslationKey(binding.getBoundKeyTranslationKey());
        if (key.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), key.getCode()) == GLFW.GLFW_PRESS;
        }
        return key.getCategory() == InputUtil.Type.KEYSYM
                && InputUtil.isKeyPressed(mc.getWindow(), key.getCode());
    }

    private static int axis(KeyBinding positive, KeyBinding negative) {
        return (pressed(positive) ? 1 : 0) - (pressed(negative) ? 1 : 0);
    }

    @EventInit(Priority.HIGHEST)
    public void movement(EventInput event) {
        var screen = mc.currentScreen;
        if (screen == null || mc.player == null || mc.options == null || !mc.isWindowFocused()
                || screen.shouldPause() || screen instanceof ChatScreen || screen instanceof SignEditScreen
                || screen.getFocused() instanceof TextFieldWidget
                || (screen instanceof DropDown gui && gui.isSearchFocused())
                || (screen instanceof HandledScreen<?> && !(screen instanceof InventoryScreen))) return;
        var keys = mc.options;
        event.setForward(axis(keys.forwardKey, keys.backKey));
        event.setStrafe(axis(keys.leftKey, keys.rightKey));
        event.setJump(pressed(keys.jumpKey));
        event.setSprint(pressed(keys.sprintKey) || event.isSprint());
    }

    @EventInit
    public void onClick(EventPacket event) {
        if (replaying || !event.isSend() || event.isCancelled()
                || !(mc.currentScreen instanceof InventoryScreen) || mc.player == null) return;
        if (event.getPacket() instanceof ClickSlotC2SPacket click && click.syncId() == 0) {
            connection = mc.getNetworkHandler();
            changed |= !click.modifiedStacks().isEmpty() || !ItemStackHash.EMPTY.equals(click.cursor());
            if (mc.player.isSprinting() || mc.player.input.getMovementInput().lengthSquared() > 0) {
                pending.add(click);
                event.cancel();
            } else flush();
        }
    }

    @EventInit
    public void onClose(ScreenCloseEvent event) {
        if (replaying || event.getWindowId() != 0 || !(event.getScreen() instanceof InventoryScreen)) return;
        if ((mode.is("Grim") || mode.is("SpaceTime")) || changed) {
            connection = mc.getNetworkHandler();
            pauseTicks = 2;
            pauseMovement = true;
            closePacket = new CloseHandledScreenC2SPacket(event.getWindowId());
            changed = false;
            if (mc.player != null) mc.player.setSprinting(false);
            event.cancel();
        } else flush();
    }

    @EventInit
    public void tick(EventUpdate event) {
        if (connection != null && connection != mc.getNetworkHandler()) { reset(); return; }
        if (mc.player == null) { reset(); return; }
        pauseMovement = pauseTicks > 0;
        if (pauseTicks > 0) {
            mc.options.sprintKey.setPressed(false);
            mc.player.setSprinting(false);
            if (--pauseTicks == 0 || (closePacket != null && mc.currentScreen != null)) {
                pauseTicks = 0;
                flush();
            }
        } else if (!(mc.currentScreen instanceof InventoryScreen)) {
            flush();
            changed = false;
        }
    }

    @EventInit(Priority.LOWEST)
    public void suppressMovement(EventInput event) {
        if (mc.player == null) return;
        // DropDown also polls the movement keys directly, including while searching.
        boolean searching = mc.currentScreen instanceof DropDown gui && gui.isSearchFocused();
        if (!pauseMovement && !searching) return;

        event.setForward(0);
        event.setStrafe(0);
        event.setJump(false);
        event.setSprint(false);
        mc.player.setSprinting(false);
    }

    @EventInit
    public void onWorldChange(EventChangeWorld event) {
        reset();
    }

    private void reset() {
        pending.clear();
        closePacket = null;
        connection = null;
        pauseMovement = false;
        changed = false;
        pauseTicks = 0;
    }

    @Override
    public void onDisable() {
        flush();
        reset();
        super.onDisable();
    }
}
