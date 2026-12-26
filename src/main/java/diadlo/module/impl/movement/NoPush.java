package diadlo.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;

@IModule(
        name = "NoPush",
        description = "Убирает отталкивание от тех или иных энтити",
        category = Category.MOVEMENT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class NoPush extends Module {
    public final MultiBooleanSetting modes =
            new MultiBooleanSetting(
                    "Игнорировать",
                    new BooleanSetting("Игроков", true),
                    new BooleanSetting("Воду", false),
                    new BooleanSetting("Блоки", true),
                    new BooleanSetting("Удочку", true));
    public NoPush() { this.addSettings(this.modes); }

    public static NoPush getInstance() {
        return Diadlo.get == null || Diadlo.get.manager == null ? null : Diadlo.get.manager.get(NoPush.class);
    }

    public boolean shouldIgnorePlayers() {
        return this.modes.get("Игроков");
    }

    public boolean shouldIgnoreWater() {
        return this.modes.get("Воду");
    }

    public boolean shouldIgnoreBlocks() {
        return this.modes.get("Блоки");
    }

    public boolean shouldIgnoreFishing() {
        return this.modes.get("Удочку");
    }

}
