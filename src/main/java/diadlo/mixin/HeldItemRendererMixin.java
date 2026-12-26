package diadlo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.event.EventManager;
import diadlo.event.render.HandAnimationEvent;
import diadlo.event.render.HandOffsetEvent;
import diadlo.event.render.ItemTransformEvent;
import diadlo.event.render.RenderItemEvent;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.movement.FreecamState;
import diadlo.module.impl.visuals.CustomHand;
import diadlo.module.impl.visuals.ItemReplacer;
import diadlo.module.impl.visuals.ShaderHands;
import diadlo.renderengine.postfx.HandsShader;

@Environment(EnvType.CLIENT)
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow private ItemStack mainHand;
    @Shadow private ItemStack offHand;
    @Shadow private float equipProgressMainHand;
    @Shadow private float lastEquipProgressMainHand;
    @Shadow private float equipProgressOffHand;
    @Shadow private float lastEquipProgressOffHand;

    @Inject(
            method =
                    "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onRenderItemHead(CallbackInfo ci) {
        if (FreecamState.pos != null) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onRenderHeldItem(
            LivingEntity entity,
            ItemStack stack,
            ItemDisplayContext renderMode,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci) {
        if (ItemReplacer.renderSwordReplacement(stack, renderMode, matrices, queue, light)
                || ItemReplacer.renderMaceReplacement(stack, renderMode, matrices, queue, light)) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At("HEAD"))
    private void onRenderItemPre(
            float tickProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue orderedRenderCommandQueue,
            ClientPlayerEntity player,
            int light,
            CallbackInfo ci) {
        if (FreecamState.pos == null
                && ShaderHands.getInstance() != null
                && ShaderHands.getInstance().enable) {
            HandsShader.getInstance().beforeRender();
        }
    }

    @Inject(
            method =
                    "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At("TAIL"))
    private void onRenderItemPost(
            float tickProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue orderedRenderCommandQueue,
            ClientPlayerEntity player,
            int light,
            CallbackInfo ci) {
        if (FreecamState.pos == null
                && ShaderHands.getInstance() != null
                && ShaderHands.getInstance().enable) {
            HandsShader.getInstance().afterRender();
        }
    }

    @Inject(
            method =
                    "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            at = @At("HEAD"))
    private void onRenderFirstPersonItem(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack stack,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci) {
        RenderItemEvent renderItemEvent = new RenderItemEvent(matrices, hand);
        EventManager.call(renderItemEvent);
    }

    @Redirect(
            method =
                    "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/network/ClientPlayerEntity;getPitch(F)F"))
    private float redirectPitch(ClientPlayerEntity instance, float tickDelta) {
        return FreeLookUtil.freePitch;
    }

    @Redirect(
            method =
                    "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/network/ClientPlayerEntity;getYaw(F)F"))
    private float redirectYaw(ClientPlayerEntity instance, float tickDelta) {
        return FreeLookUtil.freeYaw;
    }

    @Redirect(
            method =
                    "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F",
                            ordinal = 0))
    private float redirectPitchLerp(float delta, float start, float end) {
        return FreeLookUtil.freePitch;
    }

    @Redirect(
            method =
                    "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F",
                            ordinal = 1))
    private float redirectYawLerp(float delta, float start, float end) {
        return FreeLookUtil.freeYaw;
    }

    @Inject(
            method =
                    "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/util/math/MatrixStack;push()V",
                            shift = Shift.AFTER))
    private void handOffsetHook(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack stack,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci) {
        HandOffsetEvent event = new HandOffsetEvent(matrices, stack, hand);
        EventManager.call(event);
        float scale = event.getScale();
        if (scale != 1.0F) {
            matrices.scale(scale, scale, scale);
        }
    }

    @Inject(
            method =
                    "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"),
            require = 0)
    private void itemTransformHook(
            AbstractClientPlayerEntity player,
            float tickProgress,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack stack,
            float equipProgress,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            CallbackInfo ci) {
        EventManager.call(new ItemTransformEvent(matrices, stack, hand));
    }

    @WrapOperation(
            method =
                    "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V"))
    private void wrapApplyEquipOffset(
            HeldItemRenderer instance,
            MatrixStack matrices,
            Arm arm,
            float equipProgress,
            Operation<Void> original,
            @Local(ordinal = 0, argsOnly = true) AbstractClientPlayerEntity player,
            @Local(ordinal = 0, argsOnly = true) Hand hand,
            @Local(ordinal = 2, argsOnly = true) float swingProgress) {
        CustomHand customHand = Diadlo.get.getManager().get(CustomHand.class);
        if (customHand != null
                && customHand.willHandleSwing(hand)
                && !player.isUsingItem()
                && !player.isUsingRiptide()) {
            original.call(instance, matrices, arm, 0.0F);
            HandAnimationEvent event = new HandAnimationEvent(matrices, hand, swingProgress);
            EventManager.call(event);
        } else {
            original.call(instance, matrices, arm, equipProgress);
        }
    }

    @WrapOperation(
            method =
                    "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/item/HeldItemRenderer;swingArm(FLnet/minecraft/client/util/math/MatrixStack;ILnet/minecraft/util/Arm;)V"))
    private void handAnimationHook(
            HeldItemRenderer instance,
            float swingProgress,
            MatrixStack matrices,
            int armX,
            Arm arm,
            Operation<Void> original,
            @Local(ordinal = 0, argsOnly = true) AbstractClientPlayerEntity player,
            @Local(ordinal = 0, argsOnly = true) Hand hand) {
        CustomHand customHand = Diadlo.get.getManager().get(CustomHand.class);
        if (customHand == null
                || !customHand.willHandleSwing(hand)
                || player.isUsingItem()
                || player.isUsingRiptide()) {
            original.call(instance, swingProgress, matrices, armX, arm);
        }
    }

    @WrapOperation(
            method =
                    "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/entity/state/Lancing;method_75391(FLnet/minecraft/client/util/math/MatrixStack;ILnet/minecraft/util/Arm;)V"),
            require = 0)
    private void wrapStabSwing(
            float swingProgress,
            MatrixStack matrices,
            int armX,
            Arm arm,
            Operation<Void> original,
            @Local(ordinal = 0, argsOnly = true) AbstractClientPlayerEntity player,
            @Local(ordinal = 0, argsOnly = true) Hand hand) {
        CustomHand customHand = Diadlo.get.getManager().get(CustomHand.class);
        if (customHand == null
                || !customHand.willHandleSwing(hand)
                || player.isUsingItem()
                || player.isUsingRiptide()) {
            original.call(swingProgress, matrices, armX, arm);
        }
    }
}
