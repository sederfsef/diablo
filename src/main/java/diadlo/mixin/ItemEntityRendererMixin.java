package diadlo.mixin;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.accessor.IItemEntityRenderState;
import diadlo.module.impl.visuals.ItemPhysic;

import java.util.HashMap;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin
        extends EntityRenderer<ItemEntity, ItemEntityRenderState> {
    @Shadow @Final private Random random;
    @Unique private static final HashMap<Integer, Integer> diadlo$groundHoldMap = new HashMap<>();

    protected ItemEntityRendererMixin(Context context) {
        super(context);
    }

    @Inject(
            method =
                    "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V",
            at = @At("TAIL"))
    private void onUpdateRenderState(
            ItemEntity entity, ItemEntityRenderState state, float tickDelta, CallbackInfo ci) {
        boolean stableGround = diadlo$resolveGroundState(entity, entity.isOnGround());
        ((IItemEntityRenderState) state).setOnGround(stableGround);
    }

    @Inject(
            method =
                    "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onRender(
            ItemEntityRenderState state,
            MatrixStack matrixStack,
            OrderedRenderCommandQueue orderedRenderCommandQueue,
            CameraRenderState cameraRenderState,
            CallbackInfo ci) {
        if (Diadlo.get != null && Diadlo.get.manager != null) {
            ItemPhysic itemPhysic = Diadlo.get.manager.get(ItemPhysic.class);
            if (itemPhysic != null && itemPhysic.enable) {
                if (state.itemRenderState.isEmpty()) {
                    ci.cancel();
                    return;
                }

                matrixStack.push();
                Box box = state.itemRenderState.getModelBoundingBox();
                float f6 = (float) (-box.minY);
                matrixStack.translate(0.0F, f6, 0.0F);
                float itemRotation = ItemEntity.getRotation(state.age, state.uniqueOffset);
                boolean onGround = ((IItemEntityRenderState) state).isOnGround();
                if (onGround) {
                    matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                } else {
                    matrixStack.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(itemRotation * 300.0F));
                    matrixStack.multiply(RotationAxis.POSITIVE_Y.rotation(itemRotation));
                }

                ItemEntityRenderer.render(
                        matrixStack,
                        orderedRenderCommandQueue,
                        state.light,
                        state,
                        this.random,
                        box);
                matrixStack.pop();
                super.render(state, matrixStack, orderedRenderCommandQueue, cameraRenderState);
                ci.cancel();
            }
        }
    }

    @Unique
    private static boolean diadlo$resolveGroundState(ItemEntity entity, boolean onGround) {
        int entityId = entity.getId();
        if (onGround) {
            diadlo$groundHoldMap.put(entityId, 8);
            if (diadlo$groundHoldMap.size() > 4096) {
                diadlo$groundHoldMap.clear();
            }

            return true;
        } else {
            Integer holdTicks = diadlo$groundHoldMap.get(entityId);
            if (holdTicks != null && holdTicks > 0) {
                Vec3d velocity = entity.getVelocity();
                boolean lowMotion =
                        Math.abs(velocity.x) <= 0.08
                                && Math.abs(velocity.y) <= 0.08
                                && Math.abs(velocity.z) <= 0.08;
                if (!lowMotion) {
                    diadlo$groundHoldMap.remove(entityId);
                    return false;
                } else {
                    if (holdTicks == 1) {
                        diadlo$groundHoldMap.remove(entityId);
                    } else {
                        diadlo$groundHoldMap.put(entityId, holdTicks - 1);
                    }

                    return true;
                }
            } else {
                return false;
            }
        }
    }
}
