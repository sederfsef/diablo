package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "ChestStealer",
        description = "Автоматически забирает предметы из сундука",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ChestStealer extends Module {
    public final SliderSetting delay = new SliderSetting("Задержка", 100.0, 0.0, 1000.0, 1.0);
    private long lastStealTime = 0L;
    private static ChestStealer instance;

    public ChestStealer() {
        this.addSettings(this.delay);
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null
                && mc.player.currentScreenHandler
                        instanceof GenericContainerScreenHandler container) {
            int size = container.getInventory().size();

            for (int index = 0; index < size; index++) {
                ItemStack stack = container.getInventory().getStack(index);
                if (!stack.isEmpty()) {
                    if (this.delay.get() == 0.0) {
                        mc.interactionManager.clickSlot(
                                container.syncId, index, 0, SlotActionType.QUICK_MOVE, mc.player);
                    } else if (System.currentTimeMillis() - this.lastStealTime
                            >= this.delay.get().longValue()) {
                        mc.interactionManager.clickSlot(
                                container.syncId, index, 0, SlotActionType.QUICK_MOVE, mc.player);
                        this.lastStealTime = System.currentTimeMillis();
                    }
                }
            }
        }
    }

    public static ChestStealer getInstance() {
        return instance;
    }
}
