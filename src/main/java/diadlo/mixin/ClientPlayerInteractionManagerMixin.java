package diadlo.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.Diadlo;
import diadlo.event.EventManager;
import diadlo.event.impl.ClickSlotEvent;
import diadlo.event.player.AttackEvent;
import diadlo.module.impl.combat.BackTrack;
import diadlo.module.impl.combat.MaceHelper;
import diadlo.module.impl.player.NoEntityTrace;

@Environment(EnvType.CLIENT)
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
    @WrapMethod(method = "attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V")
    private void diadlo$attackEntity(PlayerEntity player, Entity target, Operation<Void> original) {
        // MaceHelper may clear this flag while handling the attack event.
        boolean windCharge = MaceHelper.windChargeActive;
        AttackEvent event = new AttackEvent(target);
        EventManager.call(event);
        if (event.isCancelled()) return;

        BackTrack module = Diadlo.get == null || Diadlo.get.manager == null
                ? null : Diadlo.get.manager.get(BackTrack.class);
        Vec3d position = module == null || windCharge ? null : module.attackPosition(target);
        if (position == null || position.equals(target.getEntityPos())) {
            original.call(player, target);
            return;
        }

        Vec3d current = target.getEntityPos();
        var bounds = target.getBoundingBox();
        try {
            target.setPosition(position.x, position.y, position.z);
            original.call(player, target);
        } finally {
            target.setPosition(current.x, current.y, current.z);
            target.setBoundingBox(bounds);
        }
    }

    @Inject(
            method =
                    "interactEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;",
            at = @At("HEAD"),
            cancellable = true)
    private void onInteractEntity(
            PlayerEntity player,
            Entity entity,
            Hand hand,
            CallbackInfoReturnable<ActionResult> cir) {
        if (Diadlo.isModInitialized() && hand == Hand.MAIN_HAND) {
            NoEntityTrace noEntityTrace = NoEntityTrace.getInstance();
            if (noEntityTrace != null
                    && noEntityTrace.enable
                    && noEntityTrace.shouldIgnoreEntityTrace()) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null && mc.world != null && mc.getNetworkHandler() != null) {
                    Vec3d eyePos = mc.player.getEyePos();
                    Vec3d lookVec = mc.player.getRotationVec(1.0F);
                    Vec3d endPos = eyePos.add(lookVec.multiply(5.0));
                    BlockHitResult blockHit =
                            mc.world.raycast(
                                    new RaycastContext(
                                            eyePos,
                                            endPos,
                                            ShapeType.COLLIDER,
                                            FluidHandling.NONE,
                                            mc.player));
                    if (blockHit != null && blockHit.getType() == Type.BLOCK) {
                        mc.getNetworkHandler()
                                .sendPacket(
                                        new PlayerInteractBlockC2SPacket(
                                                Hand.MAIN_HAND, blockHit, 0));
                        mc.player.swingHand(hand);
                    }

                    cir.setReturnValue(ActionResult.FAIL);
                }
            }
        }
    }

    @Shadow
    private void syncSelectedSlot() {}

    @Inject(method = "cancelBlockBreaking()V", at = @At("HEAD"))
    private void onCancelBlockBreaking(CallbackInfo ci) {
        this.syncSelectedSlot();
    }

    @Inject(
            method =
                    "clickSlot(IIILnet/minecraft/screen/slot/SlotActionType;Lnet/minecraft/entity/player/PlayerEntity;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onClickSlot(
            int syncId,
            int slotId,
            int button,
            SlotActionType actionType,
            PlayerEntity player,
            CallbackInfo ci) {
        ClickSlotEvent event = new ClickSlotEvent(syncId, slotId, button, actionType);
        EventManager.call(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}
