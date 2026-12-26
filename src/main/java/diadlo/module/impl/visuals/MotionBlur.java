package diadlo.module.impl.visuals;
import diadlo.module.api.*;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;
@IModule(name="MotionBlur", description="Размытие при поворотах камеры", category=Category.VISUALS)
public class MotionBlur extends Module {
    private static MotionBlur instance;
    public final SliderSetting strength = new SliderSetting("Сила", 50, 0, 100, 1, true);
    public MotionBlur() { instance=this; addSettings(strength); }
    public static float amount() { return instance != null && instance.enable
        ? (float)Math.max(0, Math.min(1, instance.strength.get()/100.0)) : 0; }
}
