package diadlo.event.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;

import diadlo.event.Event;

@Environment(EnvType.CLIENT)
public class EventPacket extends Event {
    private Packet<?> packet;
    private EventPacket.Type type;

    public boolean isSend() {
        return this.type.equals(EventPacket.Type.SEND);
    }

    public boolean isReceive() {
        return this.type.equals(EventPacket.Type.RECEIVE);
    }

    public Packet<?> getPacket() {
        return this.packet;
    }

    public EventPacket.Type getType() {
        return this.type;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }

    public void setType(EventPacket.Type type) {
        this.type = type;
    }

    public EventPacket(Packet<?> packet, EventPacket.Type type) {
        this.packet = packet;
        this.type = type;
    }

    @Environment(EnvType.CLIENT)
    public static enum Type {
        SEND,
        RECEIVE;
    }
}
