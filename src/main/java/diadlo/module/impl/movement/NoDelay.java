package diadlo.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.mixin.LivingEntityAccessor;
import diadlo.mixin.MinecraftClientAccessor;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;

@IModule(
        name = "NoDelay",
        description = "Повзоляет делать разные действия без задержек",
        category = Category.MOVEMENT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class NoDelay extends Module {
    public static BooleanSetting jump = new BooleanSetting("Прыжок", true);
    public static BooleanSetting bubbles = new BooleanSetting("Пузырьки", true);
    public static BooleanSetting blocks = new BooleanSetting("Блоки", true);

    public NoDelay() {
        this.addSettings(new MultiBooleanSetting("Действия", jump, bubbles, blocks));
    }

    @EventInit
    public void onTick(EventUpdate e) {
        if (this.enable && mc.player != null) {
            MinecraftClientAccessor mcAccessor = (MinecraftClientAccessor) mc;
            if (jump.get()) {
                LivingEntityAccessor livingAccessor = (LivingEntityAccessor) mc.player;
                livingAccessor.setJumpingCooldown(0);
            }

            if (bubbles.get()) {
                ItemStack main = mc.player.getMainHandStack();
                ItemStack off = mc.player.getOffHandStack();
                if (main.getItem() instanceof ExperienceBottleItem
                        || off.getItem() instanceof ExperienceBottleItem) {
                    mcAccessor.setItemUseCooldown(0);
                }
            }

            if (blocks.get()) {
                ItemStack main = mc.player.getMainHandStack();
                ItemStack off = mc.player.getOffHandStack();
                if (main.getItem() instanceof BlockItem || off.getItem() instanceof BlockItem) {
                    mcAccessor.setItemUseCooldown(0);
                }
            }
        }
    }
}
