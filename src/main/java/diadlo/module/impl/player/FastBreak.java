package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.mixin.ClientPlayerInteractionManagerAccessor;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "FastBreak",
        description = "Ускоряет разрушение блоков",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class FastBreak extends Module {
    public SliderSetting speed = new SliderSetting("Скорость", 0.7, 0.3, 1.0, 0.1);
    private static FastBreak instance;

    public FastBreak() {
        this.addSettings(this.speed);
        instance = this;
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null && mc.interactionManager != null) {
            ((ClientPlayerInteractionManagerAccessor) mc.interactionManager)
                    .setBlockBreakingCooldown(0);
        }
    }

    public static FastBreak getInstance() {
        return instance;
    }
}
