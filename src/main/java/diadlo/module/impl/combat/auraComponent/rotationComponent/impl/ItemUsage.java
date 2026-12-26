package diadlo.module.impl.combat.auraComponent.rotationComponent.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.Hand;

import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.module.impl.combat.auraComponent.rotationComponent.Component;
import diadlo.utils.other.IMinecraft;

import java.util.Objects;

@Environment(EnvType.CLIENT)
public class ItemUsage extends Component implements IMinecraft {
    public static final ItemUsage INSTANCE = new ItemUsage();
    public boolean useItem;
    public boolean releaseItem = true;

    @EventInit
    public void onPacket(EventPacket e) {
        Packet var10000 = e.getPacket();
        Objects.requireNonNull(var10000);
        Objects.requireNonNull(var10000);
        switch (var10000) {
            case PlayerActionC2SPacket player
            when player.getAction().equals(Action.RELEASE_USE_ITEM):
                this.releaseItem = true;
                break;
            case ClientStatusC2SPacket status
            when status.getMode().equals(Mode.PERFORM_RESPAWN):
                this.releaseItem = true;
                break;
            case PlayerRespawnS2CPacket respawn:
                this.releaseItem = true;
                break;
            case GameJoinS2CPacket join:
                this.releaseItem = true;
                break;
            default:
        }
    }

    public void useHand(Hand hand) {
        if (this.releaseItem) {
            mc.interactionManager.interactItem(mc.player, hand);
            this.releaseItem = false;
        }

        this.useItem = true;
    }

    public void setUseItem(boolean useItem) {
        this.useItem = useItem;
    }

    public void setReleaseItem(boolean releaseItem) {
        this.releaseItem = releaseItem;
    }

    public boolean isUseItem() {
        return this.useItem;
    }

    public boolean isReleaseItem() {
        return this.releaseItem;
    }
}
