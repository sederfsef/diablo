package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;

@IModule(
        name = "Removals",
        description = "Убирает различные элементы отрисовки",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class NoRender extends Module {
    public static final MultiBooleanSetting elements =
            new MultiBooleanSetting(
                    "Оверлеи",
                    new BooleanSetting("Огонь на экране", true),
                    new BooleanSetting("Лава на экране", false),
                    new BooleanSetting("Вода на экране", false),
                    new BooleanSetting("Оверлей в блоке", false),
                    new BooleanSetting("Портал на экране", false),
                    new BooleanSetting("Виньетка", false),
                    new BooleanSetting("Тошнота", false),
                    new BooleanSetting("Анимация тотема", true),
                    new BooleanSetting("Партиклы тотема", true),
                    new BooleanSetting("Тряску камеры", true),
                    new BooleanSetting("Плохие эффекты", true),
                    new BooleanSetting("Блеск зачарования", false),
                    new BooleanSetting("Сердца визера", false),
                    new BooleanSetting("Плохие сердца", false),
                    new BooleanSetting("Дождь", true),
                    new BooleanSetting("Облака", false),
                    new BooleanSetting("Звёзды", false),
                    new BooleanSetting("Тени", false),
                    new BooleanSetting("Частицы", false),
                    new BooleanSetting("Частицы удара", false),
                    new BooleanSetting("Свечение", false));

    public NoRender() {
        this.addSettings(elements);
    }

    public static boolean isElementActive(String element) {
        try {
            NoRender inst = Diadlo.get.manager.get(NoRender.class);
            return inst != null && inst.enable && elements.get(element);
        } catch (Throwable var2) {
            return false;
        }
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null) {
            if (elements.get("Плохие эффекты")) {
                if (mc.player.hasStatusEffect(StatusEffects.DARKNESS)) {
                    mc.player.removeStatusEffect(StatusEffects.DARKNESS);
                }

                if (mc.player.hasStatusEffect(StatusEffects.BLINDNESS)) {
                    mc.player.removeStatusEffect(StatusEffects.BLINDNESS);
                }

                if (mc.player.hasStatusEffect(StatusEffects.NAUSEA)) {
                    mc.player.removeStatusEffect(StatusEffects.NAUSEA);
                }
            }

            if (elements.get("Свечение") && mc.player.hasStatusEffect(StatusEffects.GLOWING)) {
                mc.player.removeStatusEffect(StatusEffects.GLOWING);
            }
        }
    }
}
