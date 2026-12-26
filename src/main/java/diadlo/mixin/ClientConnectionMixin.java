package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.engine.core.IEvent;
import diadlo.engine.util.TpsTracker;
import diadlo.engine.event.PacketEvent;
import diadlo.event.EventManager;
import diadlo.event.impl.EventPacket;
import diadlo.event.player.ScreenCloseEvent;
import diadlo.utils.network.NetworkUtils;
import diadlo.module.impl.movement.NoSlow;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;

@Environment(EnvType.CLIENT)
@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
    @Inject(
            method =
                    "handlePacket(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;)V",
            at = @At("HEAD"),
            cancellable = true)
    private static <T extends PacketListener> void handlePacketPre(
            Packet<T> packet, PacketListener listener, CallbackInfo info) {
        if (packet != null) {
            if (packet instanceof WorldTimeUpdateS2CPacket) {
                TpsTracker.onWorldTimeUpdate();
            }
            if (packet instanceof CommonPingS2CPacket) {
                NoSlow module = NoSlow.getInstance();
                if (module != null && module.enable) {
                    EventPacket itemEvent = new EventPacket(packet, EventPacket.Type.RECEIVE);
                    module.a(itemEvent);
                    if (itemEvent.isCancelled()) info.cancel();
                }
            }
            String name = packet.getClass().getSimpleName();
            if (!name.contains("KeepAlive") && !name.contains("Ping") && !name.contains("Pong")) {
                try {
                    EventPacket packetEvent = new EventPacket(packet, EventPacket.Type.RECEIVE);
                    EventManager.call(packetEvent);
                    if (packetEvent.isCancelled()) {
                        info.cancel();
                    }

                    PacketEvent pEvent = new PacketEvent(packet, PacketEvent.Type.RECEIVE);
                    diadlo.engine.core.EventManager.a((IEvent) pEvent);
                    if (pEvent.a()) {
                        info.cancel();
                    }
                } catch (Throwable var6) {
                }
            }
        }
    }

    @Inject(
            method = "send(Lnet/minecraft/network/packet/Packet;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void sendPre(Packet<?> packet, CallbackInfo info) {
        if (packet != null) {
            if (packet instanceof CommonPongC2SPacket) {
                NoSlow module = NoSlow.getInstance();
                if (module != null && module.enable) {
                    EventPacket itemEvent = new EventPacket(packet, EventPacket.Type.SEND);
                    module.a(itemEvent);
                    if (itemEvent.isCancelled()) info.cancel();
                }
            }
            String name = packet.getClass().getSimpleName();
            if (!name.contains("KeepAlive")
                    && !name.contains("Ping")
                    && !name.contains("Pong")
                    && !NetworkUtils.isSending()) {
                try {
                    EventPacket packetEvent = new EventPacket(packet, EventPacket.Type.SEND);
                    EventManager.call(packetEvent);
                    if (packetEvent.isCancelled()) {
                        info.cancel();
                    }

                    PacketEvent pEvent = new PacketEvent(packet, PacketEvent.Type.SEND);
                    diadlo.engine.core.EventManager.a((IEvent) pEvent);
                    if (pEvent.a()) {
                        info.cancel();
                    }

                    if (packet instanceof CloseHandledScreenC2SPacket closePacket) {
                        MinecraftClient mc = MinecraftClient.getInstance();
                        ScreenCloseEvent screenCloseEvent =
                                new ScreenCloseEvent(mc.currentScreen, closePacket.getSyncId());
                        EventManager.call(screenCloseEvent);
                        if (screenCloseEvent.isCancelled()) {
                            info.cancel();
                        }
                    }
                } catch (Throwable var9) {
                }
            }
        }
    }
}
