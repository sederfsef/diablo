package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;

import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.utils.friends.FriendStorage;

import java.util.Locale;

@IModule(
        name = "AutoAccept",
        description = "Автоматически принимает телепорт",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AutoAccept extends Module {
    private final BooleanSetting onlyFriend = new BooleanSetting("Только друзья", false);
    private static AutoAccept instance;

    public AutoAccept() {
        instance = this;
        this.addSettings(this.onlyFriend);
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (mc.player != null
                && mc.world != null
                && !e.isSend()
                && e.getPacket() instanceof GameMessageS2CPacket p) {
            String raw = p.content().getString().toLowerCase(Locale.ROOT);
            if (raw.contains("телепортироваться")
                    || raw.contains("has requested teleport")
                    || raw.contains("просит к вам телепортироваться")) {
                if (this.onlyFriend.get()) {
                    boolean isFriend = false;

                    for (String friend : FriendStorage.getFriends()) {
                        if (raw.contains(friend.toLowerCase(Locale.ROOT))) {
                            isFriend = true;
                            break;
                        }
                    }

                    if (!isFriend) {
                        return;
                    }
                }

                mc.player.networkHandler.sendChatCommand("tpaccept");
            }
        }
    }

    public static AutoAccept getInstance() {
        return instance;
    }
}
