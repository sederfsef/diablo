package diadlo.engine.module.misc;

import diadlo.engine.core.Category;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.core.Module;
import diadlo.engine.core.ModuleRegister;
import diadlo.engine.event.TickEvent;
import diadlo.engine.setting.BooleanSetting;
import diadlo.engine.util.ServerUtil;

@ModuleRegister(
        a = "ChatHelper",
        b = "Расширяет возможности чата и его настройки",
        c = Category.Misc)
public class ChatHelper extends Module {
    private final BooleanSetting b = new BooleanSetting("Ширина под сообщение", false);
    private final BooleanSetting c = new BooleanSetting("Автоматическое /event delay", false);
    private int d = -1;

    public BooleanSetting q() {
        return this.b;
    }

    public ChatHelper() {
        this.a(this.c);
    }

    @EventTarget
    public void a(TickEvent event) {
        if (this.c.c()) {
            int iB;
            if (ServerUtil.a.a()) {
                iB = ServerUtil.a.d();
            } else {
                iB = ServerUtil.d.a() ? ServerUtil.d.b() : -1;
            }

            if (iB == -1) {
                this.d = 0;
                return;
            }

            if (this.d == -1) {
                this.d = iB;
            } else if (iB != this.d
                    && Interface.aM_.player != null
                    && Interface.aM_.player.age >= 5) {
                Interface.aM_.player.networkHandler.sendChatCommand("event delay");
                this.d = iB;
            }
        }
    }
}
