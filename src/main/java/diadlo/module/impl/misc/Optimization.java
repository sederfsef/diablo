package diadlo.module.impl.misc;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;

@IModule(name = "Optimization", category = Category.MISC,
        description = "Оптимизация отрисовки интерфейса и расчёта ширины текста")
public final class Optimization extends Module {
    private static volatile boolean active;

    public static boolean active() {
        return active;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        active = this.enable;
    }

    @Override
    public void onDisable() {
        active = false;
        super.onDisable();
    }
}
