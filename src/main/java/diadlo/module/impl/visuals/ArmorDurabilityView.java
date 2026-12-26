package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

import diadlo.Diadlo;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;

@IModule(
        name = "ArmorDurabilityView",
        description = "Красит броню в зависимости от прочности",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ArmorDurabilityView extends Module {
    private static final float[][] COLOR_TABLE =
            new float[][] {
                {0.6F, 0.0F, 0.0F},
                {0.8F, 0.0F, 0.0F},
                {1.0F, 0.0F, 0.0F},
                {1.0F, 0.2F, 0.0F},
                {1.0F, 0.4F, 0.0F},
                {1.0F, 0.6F, 0.0F},
                {1.0F, 0.8F, 0.0F},
                {1.0F, 1.0F, 0.0F},
                {0.9F, 1.0F, 0.0F},
                {0.7F, 1.0F, 0.0F},
                {0.5F, 1.0F, 0.0F},
                {0.0F, 0.6F, 0.0F},
                {0.0F, 0.7F, 0.0F},
                {0.0F, 0.8F, 0.0F},
                {0.0F, 0.9F, 0.0F},
                {0.0F, 1.0F, 0.0F},
                {0.2F, 1.0F, 0.2F},
                {0.4F, 1.0F, 0.4F},
                {0.6F, 1.0F, 0.6F},
                {0.8F, 1.0F, 0.8F},
                {1.0F, 1.0F, 1.0F}
            };

    public static ArmorDurabilityView getInstance() {
        return Diadlo.get != null && Diadlo.get.manager != null
                ? Diadlo.get.manager.get(ArmorDurabilityView.class)
                : null;
    }

    public static float[] getDurabilityColor(float durability) {
        if (!(durability < 0.0F) && !(durability > 1.0F)) {
            int interval = (int) (durability * 100.0F / 5.0F);
            return COLOR_TABLE[Math.min(interval, COLOR_TABLE.length - 1)];
        } else {
            return new float[] {1.0F, 1.0F, 1.0F};
        }
    }

    public static int getColorInt(float durability) {
        float[] rgb = getDurabilityColor(durability);
        int r = (int) (rgb[0] * 255.0F);
        int g = (int) (rgb[1] * 255.0F);
        int b = (int) (rgb[2] * 255.0F);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static int getColorForStack(ItemStack stack) {
        if (stack != null && !stack.isEmpty() && stack.isDamageable()) {
            int max = stack.getMaxDamage();
            int damage = stack.getDamage();
            float fraction = Math.max(0.0F, Math.min(1.0F, (float) (max - damage) / max));
            return getColorInt(fraction);
        } else {
            return -1;
        }
    }
}
