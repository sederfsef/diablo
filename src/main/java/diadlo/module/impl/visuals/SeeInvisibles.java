package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "SeeInvisibles",
        description = "Позволяет видеть игроков в невидимости",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class SeeInvisibles extends Module {
    public static SliderSetting alpha = new SliderSetting("Прозрачность", 0.40, 0.0, 1.0, 0.01);

    public SeeInvisibles() {
        this.addSettings(alpha);
    }
}
