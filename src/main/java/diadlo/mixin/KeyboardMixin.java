package diadlo.mixin;

import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.engine.core.EventManager;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.KeyEvent;
import diadlo.event.input.KeyInputEvent;
import diadlo.module.api.Module;
import diadlo.module.impl.misc.ItemDumper;
import diadlo.module.impl.player.AutoSell;
import diadlo.module.impl.player.LockSlot;
import diadlo.ui.gui.DropDown;
import diadlo.utils.macro.MacroManager;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(
            method = "onKey(JILnet/minecraft/client/input/KeyInput;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        int key = input.key();
        if (key != -1 && key != -1) {
            EventManager.a(
                    (IEvent) (new KeyEvent(key, input.scancode(), action, input.modifiers())));
        }

        KeyInputEvent keyInputEvent =
                new KeyInputEvent(window, key, input.scancode(), action, input.modifiers());
        diadlo.event.EventManager.call(keyInputEvent);
        if (keyInputEvent.isCancelled()) {
            ci.cancel();
        } else if (action == 1 && key != -1 && key != -1) {
            ItemDumper.checkKey(key);
            AutoSell.checkKeyOrMouse(key);
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.currentScreen == null) {
                if (mc.player != null
                        && mc.options.dropKey.matchesKey(input)
                        && LockSlot.shouldCancelSelectedDrop()) {
                    ci.cancel();
                } else if (key == 344) {
                    mc.setScreen(DropDown.getInstance());
                    if (mc.mouse != null) {
                        mc.mouse.unlockCursor();
                    }

                    ci.cancel();
                } else {
                    if (mc.player != null && Diadlo.get != null && Diadlo.get.manager != null) {
                        for (Module module : Diadlo.get.manager.getModules()) {
                            if (module.bind != -1 && module.bind == key) {
                                module.toggle();
                            }
                        }
                    }

                    if (mc.player != null) {
                        MacroManager.getInstance().onKeyPress(key);
                    }
                }
            }
        }
    }
}
