package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;

import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.module.impl.visuals.Animations;
import diadlo.module.impl.visuals.BetterTab;
import diadlo.utils.render.math.animation.AnimationUtils;

@Environment(EnvType.CLIENT)
@Mixin(PlayerListHud.class)
public abstract class PlayerListHudAnimationMixin {
    @Unique private boolean diadlo$pushed;

    @Inject(
            method =
                    "render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
            at = @At("HEAD"))
    private void diadlo$onRenderHead(
            DrawContext context,
            int scaledWindowWidth,
            Scoreboard scoreboard,
            ScoreboardObjective objective,
            CallbackInfo ci) {
        Animations animations = Animations.getInstance();
        if (animations != null && animations.isPlayerListEnabled()) {
            AnimationUtils anim = animations.playerListAnim();
            anim.update(1.0F);
            float slideProgress = anim.getValue();
            if (slideProgress >= 0.999F) {
                this.diadlo$pushed = false;
            } else {
                float slideDistance = MinecraftClient.getInstance().getWindow().getScaledHeight();
                Matrix3x2fStack matrices = context.getMatrices();
                matrices.pushMatrix();
                matrices.translate(0.0F, -(1.0F - slideProgress) * slideDistance);
                this.diadlo$pushed = true;
            }
        } else {
            this.diadlo$pushed = false;
        }
    }

    @Inject(
            method =
                    "render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
            at = @At("RETURN"))
    private void diadlo$onRenderTail(
            DrawContext context,
            int scaledWindowWidth,
            Scoreboard scoreboard,
            ScoreboardObjective objective,
            CallbackInfo ci) {
        if (this.diadlo$pushed) {
            context.getMatrices().popMatrix();
            this.diadlo$pushed = false;
        }
    }

    @Inject(method = "setVisible(Z)V", at = @At("HEAD"))
    private void diadlo$onSetVisible(boolean visible, CallbackInfo ci) {
        Animations animations = Animations.getInstance();
        if (animations != null && animations.isPlayerListEnabled() && !visible) {
            animations.playerListAnim().setValue(0.0F);
        }
    }

    @ModifyConstant(
            method = "collectPlayerEntries()Ljava/util/List;",
            constant = @Constant(longValue = 80L))
    private long diadlo$modifyTabLimit(long original) {
        return BetterTab.isTabExtended()
                ? (long) (BetterTab.maxplayers.get() * BetterTab.maxcolumns.get())
                : original;
    }
}
