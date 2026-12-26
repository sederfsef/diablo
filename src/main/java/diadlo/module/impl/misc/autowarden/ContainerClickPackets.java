package diadlo.module.impl.misc.autowarden;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;

final class ContainerClickPackets {
    static void sendClickWithState(ClientPlayerEntity player, int syncId, int revision, int slot, int button, net.minecraft.screen.slot.SlotActionType action) {
        var cursor = net.minecraft.screen.sync.ItemStackHash.fromItemStack(player.currentScreenHandler.getCursorStack(), player.networkHandler.getComponentHasher());
        player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket(syncId, revision, (short) slot, (byte) button, action, it.unimi.dsi.fastutil.ints.Int2ObjectMaps.emptyMap(), cursor));
    }
    static void closeContainer(ClientPlayerEntity player, int syncId) {
        if (player != null && player.networkHandler != null)
            player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(syncId));
    }
}
