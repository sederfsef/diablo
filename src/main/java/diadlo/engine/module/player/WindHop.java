package diadlo.engine.module.player;

import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;

import diadlo.engine.core.Category;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.core.Module;
import diadlo.engine.core.ModuleRegister;
import diadlo.engine.event.InputEvent;
import diadlo.engine.event.PacketEvent;
import diadlo.engine.event.TickEvent;
import diadlo.engine.setting.BooleanSetting;

@ModuleRegister(
        a = "Wind Hop",
        b = "Автоматически прыгает после использования заряда ветра",
        c = Category.Player)
public class WindHop extends Module implements Interface {
    private final BooleanSetting b = new BooleanSetting("Поворачивать голову вниз", true);
    private int c = -1;

    public BooleanSetting q() {
        return this.b;
    }

    public WindHop() {
        this.a(this.b);
    }

    @EventTarget
    public void a(PacketEvent event) {
        if (event.b()) {
            PlayerInteractItemC2SPacket class_2886VarD = (PlayerInteractItemC2SPacket) event.d();
            if (class_2886VarD instanceof PlayerInteractItemC2SPacket
                    && aM_.player
                            .getStackInHand(class_2886VarD.getHand())
                            .isOf(Items.WIND_CHARGE)) {
                this.c = 2;
            }
        }
    }

    @EventTarget
    public void a(TickEvent event) {
        if (this.c > 0) {
            this.c--;
        }
    }

    @EventTarget
    public void a(InputEvent event) {
        if (this.c == 0) {
            event.b(true);
            this.c = -1;
        }
    }
}
