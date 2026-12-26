package diadlo.module.impl.misc;

import java.net.InetSocketAddress;
import net.minecraft.text.Text;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;

@IModule(name = "SessionHandoff", category = Category.MISC,
        description = "Передаёт управление второму окну через локальный SessionProxy")
public final class SessionHandoff extends Module {
    @Override
    public void onEnable() {
        // One-shot action; no listeners, persisted enabled state or process hooks.
        this.enable = false;
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        var address = mc.getNetworkHandler().getConnection().getAddress();
        if (!(address instanceof InetSocketAddress inet)
                || inet.getAddress() == null || !inet.getAddress().isLoopbackAddress()) {
            mc.player.sendMessage(Text.literal("[SessionProxy] Сначала подключитесь к локальному прокси."), false);
            return;
        }
        mc.getNetworkHandler().sendChatCommand("diadlo-proxy handoff");
    }
}
