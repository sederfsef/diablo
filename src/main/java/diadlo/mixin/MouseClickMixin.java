package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.input.MouseInput;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.engine.core.Delta;
import diadlo.engine.core.EventManager;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.ClickEvent;
import diadlo.engine.event.KeyEvent;
import diadlo.event.input.CursorLockEvent;
import diadlo.event.input.MouseButtonEvent;
import diadlo.managers.impl.dragmanager.DraggingManager;
import diadlo.module.api.Module;
import diadlo.module.impl.player.AutoSell;

@Environment(EnvType.CLIENT)
@Mixin(Mouse.class)
public class MouseClickMixin {
    @Inject(
            method = "onMouseButton(JLnet/minecraft/client/input/MouseInput;I)V",
            at = @At("HEAD"),
            cancellable = true)
    private void handleMenuMouseClick(long window, MouseInput input, int action, CallbackInfo ci) {
        double[] xPos = new double[1];
        double[] yPos = new double[1];
        GLFW.glfwGetCursorPos(window, xPos, yPos);
        MinecraftClient client = MinecraftClient.getInstance();
        int mouseKey = -100 - input.button();
        if (client != null && client.currentScreen == null) {
            EventManager.a((IEvent) (new KeyEvent(mouseKey, 0, action, input.modifiers())));
        }

        if (action == 1
                && input.button() != 0
                && client != null
                && client.currentScreen == null
                && Diadlo.get != null
                && Diadlo.get.manager != null) {
            for (Module module : Diadlo.get.manager.getModules()) {
                if (module.bind != -1 && module.bind != -100 && module.bind == mouseKey) {
                    module.toggle();
                }
            }
        }

        MouseButtonEvent event =
                new MouseButtonEvent(
                        window, input.button(), action, input.modifiers(), xPos[0], yPos[0]);
        if (action == 1 && client != null && client.currentScreen == null) {
            AutoSell.checkKeyOrMouse(mouseKey);
        }

        diadlo.event.EventManager.call(event);
        if (event.isCancelled()) {
            ci.cancel();
        } else {
            if (client != null
                    && client.currentScreen instanceof ChatScreen
                    && client.getWindow() != null) {
                float mouseX =
                        (float)
                                (client.mouse.getX()
                                        * client.getWindow().getScaledWidth()
                                        / client.getWindow().getWidth());
                float mouseY =
                        (float)
                                (client.mouse.getY()
                                        * client.getWindow().getScaledHeight()
                                        / client.getWindow().getHeight());
                if (action == 1) {
                    if (DraggingManager.getInstance()
                            .handleMouseClicked(mouseX, mouseY, input.button())) {
                        ci.cancel();
                        return;
                    }
                } else if (action == 0
                        && DraggingManager.getInstance()
                                .handleMouseReleased(mouseX, mouseY, input.button())) {
                    ci.cancel();
                    return;
                }
            }

            if (client != null && Delta.h() != null) {
                double scaledX = client.mouse.getX() / client.getWindow().getScaleFactor();
                double scaledY = client.mouse.getY() / client.getWindow().getScaleFactor();
                if (action == 1) {
                    ClickEvent deltaEvent =
                            new ClickEvent(scaledX, scaledY, input.button(), ClickEvent.a.PRESS);
                    EventManager.a((IEvent) deltaEvent);
                    if (deltaEvent.a()) {
                        ci.cancel();
                        return;
                    }
                } else if (action == 0) {
                    ClickEvent deltaEvent =
                            new ClickEvent(scaledX, scaledY, input.button(), ClickEvent.a.RELEASE);
                    EventManager.a((IEvent) deltaEvent);
                    if (deltaEvent.a()) {
                        ci.cancel();
                        return;
                    }
                }
            }
        }
    }

    @Inject(method = "lockCursor()V", at = @At("HEAD"), cancellable = true)
    private void preventCursorLock(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        long handle = 0L;
        if (client != null && client.getWindow() != null) {
            handle = client.getWindow().getHandle();
        }

        CursorLockEvent event = new CursorLockEvent(client, handle);
        diadlo.event.EventManager.call(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}
