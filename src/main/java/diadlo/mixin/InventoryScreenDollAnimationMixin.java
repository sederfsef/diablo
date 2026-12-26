package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import diadlo.module.impl.visuals.Animations;
import diadlo.utils.render.math.animation.AnimationUtils;

@Environment(EnvType.CLIENT)
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenDollAnimationMixin {
    @ModifyArgs(
            method =
                    "drawEntity(Lnet/minecraft/client/gui/DrawContext;IIIIIFFFLnet/minecraft/entity/LivingEntity;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/DrawContext;addEntity(Lnet/minecraft/client/render/entity/state/EntityRenderState;FLorg/joml/Vector3f;Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;IIII)V"))
    private static void diadlo$scaleDoll(Args args) {
        Animations a = Animations.getInstance();
        if (a != null && a.isInventoryEnabled()) {
            AnimationUtils anim = a.inventoryOpenAnim();
            float v = anim.getValue();
            if (!(Math.abs(v - 1.0F) < 1.0E-4F)) {
                MinecraftClient mc = MinecraftClient.getInstance();
                float pivotX = mc.getWindow().getScaledWidth() / 2.0F;
                float pivotY = mc.getWindow().getScaledHeight() / 2.0F;
                float size = (Float) args.get(1);
                int x1 = (Integer) args.get(5);
                int y1 = (Integer) args.get(6);
                int x2 = (Integer) args.get(7);
                int y2 = (Integer) args.get(8);
                args.set(1, size * v);
                args.set(5, (int) (pivotX + (x1 - pivotX) * v));
                args.set(6, (int) (pivotY + (y1 - pivotY) * v));
                args.set(7, (int) (pivotX + (x2 - pivotX) * v));
                args.set(8, (int) (pivotY + (y2 - pivotY) * v));
            }
        }
    }
}
