package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.module.impl.visuals.Animations;
import diadlo.utils.render.math.animation.AnimationUtils;

@Environment(EnvType.CLIENT)
@Mixin(HandledScreen.class)
public abstract class HandledScreenAnimationMixin {
    @Unique private boolean diadlo$pushed;

    @Unique
    private boolean diadlo$animEnabled() {
        Animations a = Animations.getInstance();
        return a != null && a.isInventoryEnabled();
    }

    @Inject(
            method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/screen/ingame/HandledScreen;drawBackground(Lnet/minecraft/client/gui/DrawContext;FII)V",
                            shift = Shift.BEFORE))
    private void diadlo$onBeforeDrawBackground(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!this.diadlo$animEnabled()) {
            this.diadlo$pushed = false;
        } else {
            AnimationUtils anim = Animations.getInstance().inventoryOpenAnim();
            anim.update(1.0F);
            float v = anim.getValue();
            MinecraftClient mc = MinecraftClient.getInstance();
            float pivotX = mc.getWindow().getScaledWidth() / 2.0F;
            float pivotY = mc.getWindow().getScaledHeight() / 2.0F;
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate(pivotX, pivotY);
            matrices.scale(v, v);
            matrices.translate(-pivotX, -pivotY);
            this.diadlo$pushed = true;
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("RETURN"))
    private void diadlo$onRenderReturn(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (this.diadlo$pushed) {
            context.getMatrices().popMatrix();
            this.diadlo$pushed = false;
        }
    }

    @Inject(method = "removed()V", at = @At("HEAD"))
    private void diadlo$onRemoved(CallbackInfo ci) {
        Animations a = Animations.getInstance();
        if (a != null) {
            a.inventoryOpenAnim().setValue(0.5F);
        }
    }
}
