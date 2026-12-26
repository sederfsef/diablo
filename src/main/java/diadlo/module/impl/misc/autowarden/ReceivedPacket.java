package diadlo.module.impl.misc.autowarden;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.Packet;

record ReceivedPacket(Packet<?> packet, ClientPlayNetworkHandler listener, long received) {
    static Object packetBody(Object value) { return ((ReceivedPacket) value).packet(); }
    static Object listenerBody(Object value) { return ((ReceivedPacket) value).listener(); }
    static long receivedBody(Object value) { return ((ReceivedPacket) value).received(); }
}
