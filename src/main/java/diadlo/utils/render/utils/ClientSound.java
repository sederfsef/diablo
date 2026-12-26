package diadlo.utils.render.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.engine.core.Delta;
import diadlo.engine.module.misc.Sounds;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.TitleSetting;

@Environment(EnvType.CLIENT)
public final class ClientSound {
    private static final String NONE = "Без звука";
    private static final String DEFAULT = "1";
    private static final String MODULE = "2";
    private static final String CHECKBOX = "3";
    public static final TitleSetting moduleSoundTitle = new TitleSetting("Звуки модулей");
    public static final ModeSetting moduleSound =
            new ModeSetting("Звук", "1", "1", "2", "3", "Без звука");
    public static final SliderSetting moduleSoundVolume =
            new SliderSetting("Громкость звука", 1.0, 0.0, 1.0, 0.05)
                    .hidden(() -> moduleSound.is("Без звука"));

    private ClientSound() {}

    public static boolean isSoundsEnabled() {
        try {
            if (Diadlo.get != null && Diadlo.get.manager != null) {
                Module mod = Diadlo.get.manager.get(Sounds.class);
                if (mod != null) {
                    return mod.isEnable();
                }

                mod = Diadlo.get.manager.get("Sounds");
                if (mod != null) {
                    return mod.isEnable();
                }
            }
        } catch (Throwable var1) {
        }

        return Delta.h() != null
                        && Delta.h().d() != null
                        && Delta.h().d().t() != null
                        && Delta.h().d().t().T() != null
                ? Delta.h().d().t().T().m()
                : false;
    }

    public static void playModuleToggle(boolean enabled) {
        if (isSoundsEnabled()
                && Delta.h() != null
                && Delta.h().d() != null
                && Delta.h().d().t() != null
                && Delta.h().d().t().T() != null) {
            Delta.h().d().t().T().d(enabled);
        }
    }

    private static String resolveEnableSound() {
        if (moduleSound.is("1")) {
            return "on";
        } else if (moduleSound.is("2")) {
            return "module_enable";
        } else {
            return moduleSound.is("3") ? "cb_on" : null;
        }
    }

    private static String resolveDisableSound() {
        if (moduleSound.is("1")) {
            return "off";
        } else if (moduleSound.is("2")) {
            return "module_disable";
        } else {
            return moduleSound.is("3") ? "cb_off" : null;
        }
    }
}
