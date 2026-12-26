package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "HitBox",
        description = "Увеличивает хитбоксы игроков",
        category = Category.COMBAT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class HitBox extends Module {
    public final SliderSetting size = new SliderSetting("Размер", 0.2, 0.0, 3.0, 0.05);
    public final BooleanSetting visible = new BooleanSetting("Визуал", false);
    private static HitBox instance;

    public HitBox() {
        this.addSettings(this.size, this.visible);
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (this.visible.get() && mc.player != null) {
            double sizeMultiplier = this.size.get() * 2.5;

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (!this.isNotValid(player)) {
                    player.setBoundingBox(this.calculateBoundingBox(player, sizeMultiplier));
                }
            }
        }
    }

    private boolean isNotValid(PlayerEntity player) {
        return player == mc.player || !player.isAlive();
    }

    private Box calculateBoundingBox(Entity entity, double size) {
        double minX = entity.getX() - size;
        double minY = entity.getBoundingBox().minY;
        double minZ = entity.getZ() - size;
        double maxX = entity.getX() + size;
        double maxY = entity.getBoundingBox().maxY;
        double maxZ = entity.getZ() + size;
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static HitBox getInstance() {
        return instance;
    }
}
