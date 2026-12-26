package diadlo.module.impl.visuals;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(name = "CustomSky", description = "Шейдерное небо", category = Category.VISUALS)
public final class CustomSky extends Module {
    public final ModeSetting sky = new ModeSetting("Небо", "Облака", diadlo.renderengine.render.SkyShaderRenderer.MODE_NAMES);
    public final SliderSetting speed = new SliderSetting("Скорость", 1.0, 0.1, 5.0, 0.1);
    public final SliderSetting brightness = new SliderSetting("Сила", 1.0, 0.2, 2.0, 0.05);

    public CustomSky() {
        addSettings(sky, speed, brightness);
    }
}
