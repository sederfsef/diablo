package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.math.MathHelper;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.engine.core.EventManager;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.RatioEvent;
import diadlo.module.impl.visuals.Animations;
import diadlo.module.impl.visuals.AspectRatio;
import diadlo.utils.render.math.animation.AnimationUtils;
import diadlo.utils.render.math.animation.anim.util.Easings;

@Environment(EnvType.CLIENT)
@Mixin(GameRenderer.class)
public abstract class GameRendererAnimationFovMixin {
    @Unique private Perspective diadlo$lastPerspective;
    @Unique private AnimationUtils diadlo$zoomAnim;
    @Unique private AnimationUtils diadlo$perspAnim;

    @Shadow
    public abstract float getFarPlaneDistance();

    @Unique
    private AnimationUtils diadlo$ensureZoom() {
        if (this.diadlo$zoomAnim == null) {
            this.diadlo$zoomAnim = new AnimationUtils(1.0F, 12.0F, Easings.CUBIC_OUT);
        }

        return this.diadlo$zoomAnim;
    }

    @Unique
    private AnimationUtils diadlo$ensurePersp() {
        if (this.diadlo$perspAnim == null) {
            this.diadlo$perspAnim = new AnimationUtils(1.0F, 12.0F, Easings.CUBIC_OUT);
        }

        return this.diadlo$perspAnim;
    }

    @Inject(
            method = "getFov(Lnet/minecraft/client/render/Camera;FZ)F",
            at = @At("RETURN"),
            cancellable = true)
    private void diadlo$onGetFov(
            Camera camera,
            float tickDelta,
            boolean changingFov,
            CallbackInfoReturnable<Float> cir) {
        Animations animations = Animations.getInstance();
        if (animations != null && animations.enable) {
            float fov = cir.getReturnValueF();
            float multiplier = 1.0F;
            boolean changed = false;
            if (animations.isCameraZoomEnabled()) {
                AnimationUtils zoom = this.diadlo$ensureZoom();
                boolean screenOpen = MinecraftClient.getInstance().currentScreen != null;
                float target = screenOpen ? 0.95F : 1.0F;
                zoom.update(target);
                multiplier *= zoom.getValue();
                changed = true;
            }

            if (animations.isPerspectiveEnabled()) {
                Perspective current = MinecraftClient.getInstance().options.getPerspective();
                if (this.diadlo$lastPerspective == null) {
                    this.diadlo$lastPerspective = current;
                } else if (current != this.diadlo$lastPerspective) {
                    this.diadlo$lastPerspective = current;
                    this.diadlo$ensurePersp().setValue(0.7F);
                    this.diadlo$ensurePersp().update(1.0F);
                }

                AnimationUtils persp = this.diadlo$ensurePersp();
                if (persp.isAlive()) {
                    persp.update(1.0F);
                    multiplier *= MathHelper.clamp(persp.getValue(), 0.5F, 1.0F);
                    changed = true;
                }
            }

            if (changed) {
                cir.setReturnValue(fov * multiplier);
            }
        }
    }

    @Inject(
            method = "getBasicProjectionMatrix(F)Lorg/joml/Matrix4f;",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$getBasicProjectionMatrix(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        float ratio = -1.0F;
        RatioEvent event = new RatioEvent(-1.0F);
        EventManager.a((IEvent) event);
        if (event.b() > 0.0F) {
            ratio = event.b();
        }

        if (ratio <= 0.0F) {
            AspectRatio ar = AspectRatio.getInstance();
            if (ar != null && ar.enable) {
                ratio = ar.getRatio();
            }
        }

        if (ratio > 0.0F) {
            Matrix4f matrix4f = new Matrix4f();
            matrix4f.perspective(
                    fov * (float) (Math.PI / 180.0), ratio, 0.05F, this.getFarPlaneDistance());
            cir.setReturnValue(matrix4f);
        }
    }
}
