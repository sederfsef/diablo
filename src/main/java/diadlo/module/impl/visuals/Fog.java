package diadlo.module.impl.visuals;
import diadlo.module.api.*;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.*;
@IModule(name="CustomFog", description="Цвет и дальность тумана в блоках", category=Category.VISUALS)
public class Fog extends Module {
    private static Fog instance;
    public final HueSetting color = new HueSetting("Цвет", 65, 0.4F, 0.8F);
    public final SliderSetting start = new SliderSetting("Начало", 16, 0, 512, 1);
    public final SliderSetting end = new SliderSetting("Дальность", 96, 1, 1024, 1);
    public Fog() { instance=this; addSettings(color,start,end); }
    public static Fog active() { return instance != null && instance.enable ? instance : null; }
    public float endDistance() { return (float)Math.max(1,Math.min(1024,end.get())); }
    public float startDistance() { return (float)Math.max(0,Math.min(endDistance()-1,start.get())); }
}
