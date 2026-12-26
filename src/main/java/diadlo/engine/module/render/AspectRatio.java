package diadlo.engine.module.render;

import diadlo.engine.core.Category;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Module;
import diadlo.engine.core.ModuleRegister;
import diadlo.engine.event.RatioEvent;
import diadlo.engine.setting.ModeSetting;
import diadlo.engine.setting.SliderSetting;

@ModuleRegister(a = "Aspect Ratio", b = "Изменяет соотношение сторон экрана", c = Category.Render)
public class AspectRatio extends Module {
    public final ModeSetting b =
            new ModeSetting(
                    "Соотношение сторон", "4:3", "4:3", "16:9", "1:1", "16:10", "Пользовательский");
    public final SliderSetting c =
            new SliderSetting("Соотношение", 1.33F, 0.1F, 5.0F, 0.05F)
                    .a(() -> this.b.l("Пользовательский"));

    public AspectRatio() {
        this.a(this.b, this.c);
    }

    @EventTarget
    public void a(RatioEvent event) {
        if (this.m()) {
            event.a(this.q());
        }
    }

    public float q() {
        if (!this.m()) {
            return -1.0F;
        } else {
            String var1 = this.b.c();
            switch (var1) {
                case "4:3":
                    return 1.3333334F;
                case "16:9":
                    return 1.7777778F;
                case "1:1":
                    return 1.0F;
                case "16:10":
                    return 1.6F;
                default:
                    return this.c.c();
            }
        }
    }
}
