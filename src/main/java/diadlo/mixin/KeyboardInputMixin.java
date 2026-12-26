package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.event.EventManager;
import diadlo.event.player.EventInput;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.MoveComponent;
import diadlo.utils.player.MovementManager;

@Environment(EnvType.CLIENT)
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
    @Inject(
            method = "tick()V",
            at =
                    @At(
                            value = "FIELD",
                            target =
                                    "Lnet/minecraft/client/input/KeyboardInput;playerInput:Lnet/minecraft/util/PlayerInput;",
                            opcode = 181,
                            shift = Shift.AFTER))
    private void onTickAfterPlayerInput(CallbackInfo ci) {
        KeyboardInput self = (KeyboardInput) (Object) this;
        PlayerInput current = self.playerInput;
        boolean stopped =
                MoveComponent.stop
                        || MoveComponent.stopTicks > 0
                        || MovementManager.getInstance().isMovementLocked();
        float f = stopped ? 0.0F : getMovementMultiplier(current.forward(), current.backward());
        float g = stopped ? 0.0F : getMovementMultiplier(current.left(), current.right());
        boolean jump = !stopped && current.jump();
        boolean sprint = !stopped && current.sprint();
        boolean sneak = current.sneak();
        EventInput inputEvent = new EventInput(f, g, jump, sneak, sprint, 0.3);
        EventManager.call(inputEvent);
        if (stopped) {
            inputEvent.setForward(0.0F);
            inputEvent.setStrafe(0.0F);
            inputEvent.setJump(false);
            inputEvent.setSprint(false);
            if (MoveComponent.stopTicks > 0) {
                MoveComponent.stopTicks--;
                if (MoveComponent.stopTicks == 0) {
                    MoveComponent.stop = false;
                }
            } else {
                MoveComponent.stop = false;
            }
        }

        boolean forward = inputEvent.getForward() > 0.0F;
        boolean backward = inputEvent.getForward() < 0.0F;
        boolean left = inputEvent.getStrafe() > 0.0F;
        boolean right = inputEvent.getStrafe() < 0.0F;
        boolean outSprint = inputEvent.isSprint();
        if (inputEvent.getForward() == 0.0F && inputEvent.getStrafe() == 0.0F) {
            outSprint = false;
        }

        PlayerInput modifiedInput =
                new PlayerInput(
                        forward,
                        backward,
                        left,
                        right,
                        inputEvent.isJump(),
                        inputEvent.isSneak(),
                        outSprint);
        self.playerInput = modifiedInput;
    }

    @Unique
    private static float getMovementMultiplier(boolean positive, boolean negative) {
        if (positive == negative) {
            return 0.0F;
        } else {
            return positive ? 1.0F : -1.0F;
        }
    }
}
