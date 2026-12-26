package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;

@IModule(
        name = "NoEntityTrace",
        description = "Позволяет взаимодействовать с контейнерами сквозь сущности",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class NoEntityTrace extends Module {
    private final BooleanSetting noSword = new BooleanSetting("Выключать с мечом", true);
    private static NoEntityTrace instance;

    public NoEntityTrace() {
        this.addSettings(this.noSword);
        instance = this;
    }

    public static NoEntityTrace getInstance() {
        return instance;
    }

    public boolean shouldIgnoreEntityTrace() {
        if (!this.enable || mc.player == null) {
            return false;
        } else if (!this.noSword.get()) {
            return true;
        } else {
            ItemStack stack = mc.player.getMainHandStack();
            String key = stack.getItem().getTranslationKey().toLowerCase();
            return !key.contains("sword");
        }
    }
}
