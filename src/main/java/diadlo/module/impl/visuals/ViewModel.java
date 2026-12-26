package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

import diadlo.event.EventInit;
import diadlo.event.render.HandOffsetEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ClickSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "ViewModel",
        description = "Позволяет изменить положение рук",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ViewModel extends Module {
    public final SliderSetting right_x = new SliderSetting("Правая рука X", 0.0, -2.0, 2.0, 0.1);
    public final SliderSetting right_y = new SliderSetting("Правая рука Y", 0.0, -2.0, 2.0, 0.1);
    public final SliderSetting right_z = new SliderSetting("Правая рука Z", 0.0, -2.0, 2.0, 0.1);
    public final SliderSetting right_scale =
            new SliderSetting("Размер правой руки", 1.0, 0.1, 3.0, 0.05);
    public final SliderSetting left_x = new SliderSetting("Левая рука X", 0.0, -2.0, 2.0, 0.1);
    public final SliderSetting left_y = new SliderSetting("Левая рука Y", 0.0, -2.0, 2.0, 0.1);
    public final SliderSetting left_z = new SliderSetting("Левая рука Z", 0.0, -2.0, 2.0, 0.1);
    public final SliderSetting left_scale =
            new SliderSetting("Размер левой руки", 1.0, 0.1, 3.0, 0.05);
    public final ClickSetting reset =
            new ClickSetting(
                    "Сбросить",
                    () -> {
                        this.right_x.set(0.0);
                        this.right_y.set(0.0);
                        this.right_z.set(0.0);
                        this.right_scale.set(1.0);
                        this.left_x.set(0.0);
                        this.left_y.set(0.0);
                        this.left_z.set(0.0);
                        this.left_scale.set(1.0);
                    });

    public ViewModel() {
        this.addSettings(
                this.right_x,
                this.right_y,
                this.right_z,
                this.right_scale,
                this.left_x,
                this.left_y,
                this.left_z,
                this.left_scale,
                this.reset);
    }

    @EventInit
    public void onHandOffset(HandOffsetEvent event) {
        MatrixStack matrixStack = event.getMatrices();
        if (matrixStack != null && mc.player != null) {
            boolean isRightHand =
                    event.getHand() == Hand.MAIN_HAND && mc.player.getMainArm() == Arm.RIGHT
                            || event.getHand() == Hand.OFF_HAND
                                    && mc.player.getMainArm() == Arm.LEFT;
            if (isRightHand) {
                matrixStack.translate(
                        this.right_x.get().floatValue(),
                        this.right_y.get().floatValue(),
                        this.right_z.get().floatValue());
                float rs = this.right_scale.get().floatValue();
                if (rs != 1.0F) {
                    matrixStack.translate(0.56F, -0.52F, -0.72F);
                    matrixStack.scale(rs, rs, rs);
                    matrixStack.translate(-0.56F, 0.52F, 0.72F);
                }
            } else {
                matrixStack.translate(
                        this.left_x.get().floatValue(),
                        this.left_y.get().floatValue(),
                        this.left_z.get().floatValue());
                float ls = this.left_scale.get().floatValue();
                if (ls != 1.0F) {
                    matrixStack.translate(-0.56F, -0.52F, -0.72F);
                    matrixStack.scale(ls, ls, ls);
                    matrixStack.translate(0.56F, 0.52F, 0.72F);
                }
            }
        }
    }
}
