package diadlo.module.impl.visuals;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.impl.combat.AttackAura;

@IModule(name = "TargetESP", description = "Эффекты вокруг цели", category = Category.VISUALS)
public final class TargetESPOptions extends Module {
    public TargetESPOptions() {
        defaultEnabled = true;
        enable = true;
        addSettings(AttackAura.targetEspMode, AttackAura.espRhombusSize,
                AttackAura.espColorMode, AttackAura.espColor, TargetESP.typeTargetEsp);
    }
}
