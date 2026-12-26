package diadlo.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.network.packet.s2c.play.CooldownUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.registry.Registries;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.engine.core.Delta;
import diadlo.engine.core.EventManager;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.CooldownEvent;
import diadlo.engine.event.SyncEvent;
import diadlo.module.impl.visuals.NoRender;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "sendChatMessage(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void onSendChatMessage(String content, CallbackInfo ci) {
        if (content != null
                && content.startsWith(".")
                && Delta.h() != null
                && Delta.h().d() != null
                && Delta.h().d().u() != null
                && Delta.h().d().u().handleMessage(content)) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "onCooldownUpdate(Lnet/minecraft/network/packet/s2c/play/CooldownUpdateS2CPacket;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onCooldownUpdate(CooldownUpdateS2CPacket packet, CallbackInfo ci) {
        Item item = (Item) Registries.ITEM.get(packet.cooldownGroup());
        if (item != null) {
            CooldownEvent event = new CooldownEvent(item, packet.cooldown());
            EventManager.a((IEvent) event);
            if (event.a()) {
                ci.cancel();
            }
        }
    }

    @Inject(
            method =
                    "onScreenHandlerSlotUpdate(Lnet/minecraft/network/packet/s2c/play/ScreenHandlerSlotUpdateS2CPacket;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onScreenHandlerSlotUpdate(
            ScreenHandlerSlotUpdateS2CPacket packet, CallbackInfo ci) {
        SyncEvent event = new SyncEvent(packet.getSlot(), packet.getStack());
        EventManager.a((IEvent) event);
        if (event.a()) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "onEntityStatusEffect(Lnet/minecraft/network/packet/s2c/play/EntityStatusEffectS2CPacket;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onEntityStatusEffect(EntityStatusEffectS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null
                && packet.getEntityId() == mc.player.getId()
                && NoRender.isElementActive("Свечение")
                && packet.getEffectId().equals(StatusEffects.GLOWING)) {
            ci.cancel();
        }
    }
}
