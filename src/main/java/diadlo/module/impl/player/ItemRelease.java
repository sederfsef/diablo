package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.TridentItem;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "ItemRelease",
        description = "Автоматически отпускает предметы при натягивании",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ItemRelease extends Module {
    private final BooleanSetting bow = new BooleanSetting("Лук", true);
    private final BooleanSetting трезубец = new BooleanSetting("Трезубец", false);
    private final BooleanSetting арбалет = new BooleanSetting("Арбалет", true);
    private final MultiBooleanSetting items =
            new MultiBooleanSetting("Предметы", this.bow, this.трезубец, this.арбалет);
    private final SliderSetting delay = new SliderSetting("Время натягивания", 4.0, 2.0, 20.0, 0.5);
    private static ItemRelease instance;

    public ItemRelease() {
        this.addSettings(this.items, this.delay);
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null) {
            if (this.bow.get()
                    && mc.player.getMainHandStack().getItem() instanceof BowItem
                    && mc.player.isUsingItem()
                    && mc.player.getItemUseTime() >= this.delay.get().floatValue()) {
                mc.interactionManager.stopUsingItem(mc.player);
            }

            if (this.трезубец.get()
                    && mc.player.getMainHandStack().getItem() instanceof TridentItem
                    && mc.player.isUsingItem()
                    && mc.player.getItemUseTime() >= 10) {
                mc.interactionManager.stopUsingItem(mc.player);
            }

            if (this.арбалет.get()
                    && mc.player.getMainHandStack().getItem() instanceof CrossbowItem
                    && mc.player.isUsingItem()
                    && mc.player.getItemUseTime() >= 25) {
                mc.interactionManager.stopUsingItem(mc.player);
            }
        }
    }

    public static ItemRelease getInstance() {
        return instance;
    }
}
