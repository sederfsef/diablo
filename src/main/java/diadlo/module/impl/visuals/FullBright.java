package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

import diadlo.event.EventInit;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "FullBright ",
        description = "Максимальная яркость через гамму",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class FullBright extends Module {
    public ModeSetting mode = new ModeSetting("Тип", "Гамма", "Гамма", "Эффект");
    public SliderSetting gammaStrength = new SliderSetting("Сила гаммы", 5.0, 1.0, 15.0, 0.1)
            .hidden(() -> !mode.is("Гамма"));

    public FullBright() {
        this.addSettings(this.mode, this.gammaStrength);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.worldRenderer != null && this.mode.is("Гамма")) {
            mc.worldRenderer.reload();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.worldRenderer != null && this.mode.is("Гамма")) {
            mc.worldRenderer.reload();
        }

        if (this.mode.is("Эффект")) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    @EventInit
    public void onUpdate(ClientTickEvent e) {
        if (mc.player != null) {
            if (this.mode.is("Гамма")) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }

            if (this.mode.is("Эффект")) {
                mc.player.addStatusEffect(
                        new StatusEffectInstance(StatusEffects.NIGHT_VISION, 300, 0, false, false));
            }
        }
    }
}
