package diadlo.module.impl.movement;

import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.player.EventInput;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@IModule(name = "AutoSprint", description = "Автоматический спринт при движении вперёд", category = Category.MOVEMENT)
@Environment(EnvType.CLIENT)
public class AutoSprint extends Module {
    // Other modules use this to briefly release sprint while switching or using items.
    public static int legitSprintResetTicks;

    @Override
    public void onEnable() {
        legitSprintResetTicks = 0;
        super.onEnable();
    }

    @EventInit
    public void onInput(EventInput event) {
        if (mc.player == null || mc.world == null) return;
        if (legitSprintResetTicks > 0) {
            legitSprintResetTicks--;
            event.setSprint(false);
            return;
        }
        if (shouldRequestSprint(event.getForward(), event.isSneak(), mc.player.isGliding())) {
            event.setSprint(true);
        }
    }

    public static boolean shouldRequestSprint(float forward, boolean sneaking, boolean gliding) {
        return forward > 0.0F && !sneaking && !gliding;
    }

    @EventInit
    public void onWorldChange(EventChangeWorld event) {
        legitSprintResetTicks = 0;
    }

    @Override
    public void onDisable() {
        legitSprintResetTicks = 0;
        super.onDisable();
    }
}
