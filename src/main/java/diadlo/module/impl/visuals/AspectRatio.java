package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "AspectRatio",
        description = "Изменяет соотношение сторон экрана",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AspectRatio extends Module {
    private static AspectRatio instance;
    public final ModeSetting mode =
            new ModeSetting(
                    "Соотношение сторон", "4:3", "4:3", "16:9", "1:1", "16:10", "Кастомный");
    public final SliderSetting customRatio =
            new SliderSetting("Соотношение", 1.33, 0.1, 5.0, 0.05)
                    .hidden(() -> !this.mode.is("Кастомный"));

    public AspectRatio() {
        instance = this;
        this.addSettings(this.mode, this.customRatio);
    }

    public static AspectRatio getInstance() {
        return instance;
    }

    public static boolean isEnabled() {
        return instance != null && instance.enable;
    }

    public float getRatio() {
        if (!this.enable) {
            return -1.0F;
        } else {
            String var1 = this.mode.get();
            switch (var1) {
                case "4:3":
                    return 1.3333334F;
                case "16:9":
                    return 1.7777778F;
                case "1:1":
                    return 1.0F;
                case "16:10":
                    return 1.6F;
                case "Кастомный":
                default:
                    return this.customRatio.get().floatValue();
            }
        }
    }
}
