package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "BetterTab",
        description = "Увеличивает отображаемое кол-во игроков в табе",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class BetterTab extends Module {
    public static final SliderSetting maxplayers =
            new SliderSetting("Максимальное кол-во игроков", 25.0, 20.0, 100.0, 5.0);
    public static final SliderSetting maxcolumns =
            new SliderSetting("Максимальное кол-во колонок", 4.0, 1.0, 6.0, 1.0);

    public BetterTab() {
        this.addSettings(maxplayers, maxcolumns);
    }

    public static BetterTab getInstance() {
        return Diadlo.get != null && Diadlo.get.manager != null
                ? Diadlo.get.manager.get(BetterTab.class)
                : null;
    }

    public static boolean isTabExtended() {
        BetterTab bt = getInstance();
        return bt != null && bt.isEnable();
    }

    public static int getMaxPlayers() {
        BetterTab bt = getInstance();
        return bt != null && bt.isEnable() ? (int) maxplayers.get().doubleValue() : 80;
    }

    public static int getMaxColumns() {
        BetterTab bt = getInstance();
        return bt != null && bt.isEnable() ? (int) maxcolumns.get().doubleValue() : 1;
    }
}
