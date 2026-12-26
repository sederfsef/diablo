package diadlo.engine.event;

import net.minecraft.network.packet.Packet;

import diadlo.engine.core.Event;
import diadlo.engine.core.IEvent;

public class PacketEvent extends Event implements IEvent {
    private final Packet<?> packet;
    private final PacketEvent.Type type;

    public Packet<?> d() {
        return this.packet;
    }

    public PacketEvent.Type e() {
        return this.type;
    }

    public PacketEvent(Packet<?> packet, PacketEvent.Type type) {
        this.packet = packet;
        this.type = type;
    }

    public boolean b() {
        return this.type == PacketEvent.Type.SEND;
    }

    public boolean c() {
        return this.type == PacketEvent.Type.RECEIVE;
    }

    public static enum Type {
        SEND,
        RECEIVE;
    }
}
