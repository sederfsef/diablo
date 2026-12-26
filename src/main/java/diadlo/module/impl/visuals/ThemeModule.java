package diadlo.module.impl.visuals;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.render.EventScreen;
import diadlo.module.Theme;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ThemeSetting;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;

@IModule(
        name = "Theme",
        description = "Управление темой оформления",
        category = Category.VISUALS,
        bind = 0)
public class ThemeModule extends Module {
    public final ThemeSetting theme = new ThemeSetting("Тема клиента", Theme.Sky);

    public ThemeModule() {
        this.addSettings(this.theme);
        this.hiddenFromGui = true;
        this.setState(true);
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.enable = true;
        super.onEnable();
    }

    public static Theme getCurrentTheme() {
        try {
            ThemeModule tm = Diadlo.get.manager.get(ThemeModule.class);
            if (tm != null && tm.theme != null) {
                return tm.theme.get();
            }
        } catch (Exception var1) {
        }

        return Theme.Sky;
    }

    public static Theme getPreviousTheme() {
        try {
            ThemeModule tm = Diadlo.get.manager.get(ThemeModule.class);
            if (tm != null && tm.theme != null) {
                return tm.theme.getPrevious();
            }
        } catch (Exception var1) {
        }

        return Theme.Sky;
    }

    public static float getThemeTransition() {
        try {
            ThemeModule tm = Diadlo.get.manager.get(ThemeModule.class);
            if (tm != null && tm.theme != null) {
                return tm.theme.getTransition();
            }
        } catch (Exception var1) {
        }

        return 1.0F;
    }

    @EventInit
    public void onRender(EventScreen event) {
        this.theme.transitionAnim.update();
        this.theme.transitionAnim.run(1.0, 0.4, Easings.CUBIC_OUT);

        for (Theme t : this.theme.themes) {
            Animation2 anim = this.theme.themeAnimations.get(t);
            if (anim != null) {
                anim.update();
                anim.run(t == this.theme.get() ? 1.0 : 0.0, 0.5, Easings.BACK_OUT, true);
            }
        }
    }
}
