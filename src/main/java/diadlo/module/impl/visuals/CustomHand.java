package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.render.HandAnimationEvent;
import diadlo.event.render.SwingDurationEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.combat.AttackAura;

@IModule(
        name = "SwordAnimation",
        description = "Анимация взмаха меча",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class CustomHand extends Module {
    public static CustomHand INSTANCE;
    private final ModeSetting swingType =
            new ModeSetting(
                    "Тип взмаха",
                    "Мод 1",
                    "Выкл",
                    "Мод 1",
                    "Мод 2",
                    "Мод 3",
                    "Мод 4",
                    "Мод 5",
                    "Мод 6",
                    "Мод 7",
                    "Мод 8",
                    "Мод 9",
                    "Мод 10",
                    "Мод 11");
    public final SliderSetting swipePower = new SliderSetting("Сила наклона", 8.0, 1.0, 10.0, 1.0);
    public final SliderSetting swipeSpeed =
            new SliderSetting("Скорость удара", 11.0, 1.0, 20.0, 1.0);
    public final SliderSetting transform =
            new SliderSetting("Сила взмаха вниз", 0.0, 0.0, 1.0, 0.1F);
    public final SliderSetting angle =
            new SliderSetting("Угол", 100.0, 0.0, 360.0, 1.0)
                    .hidden(() -> !this.swingType.is("Мод 2") && !this.swingType.is("Мод 4"));
    private final BooleanSetting onlyAura = new BooleanSetting("Только с AttackAura", false);

    public CustomHand() {
        INSTANCE = this;
        this.addSettings(
                this.swingType,
                this.swipePower,
                this.swipeSpeed,
                this.angle,
                this.onlyAura);
    }

    public boolean willHandleSwing(Hand hand) {
        if (!this.enable || this.swingType.is("Выкл")) {
            return false;
        } else if (!Hand.MAIN_HAND.equals(hand)) {
            return false;
        } else {
            if (Diadlo.get.getManager().get(AttackAura.class).enable) {
                AttackAura var10000 = Diadlo.get.getManager().get(AttackAura.class);
                if (AttackAura.target != null) {
                    boolean var3 = true;
                    return !this.onlyAura.get() || var3;
                }
            }

            boolean var3 = false;
            return !this.onlyAura.get() || var3;
        }
    }

    @EventInit
    public void onHandAnimation(HandAnimationEvent e) {
        if (this.enable && !this.swingType.is("Выкл") && e.getHand().equals(Hand.MAIN_HAND)) {
            boolean var3;
            label22:
            {
                if (Diadlo.get.getManager().get(AttackAura.class).enable) {
                    AttackAura var10000 = Diadlo.get.getManager().get(AttackAura.class);
                    if (AttackAura.target != null) {
                        var3 = true;
                        break label22;
                    }
                }

                var3 = false;
            }

            if (!this.onlyAura.get() || var3) {
                this.applyCustomAnimation(e);
                e.cancel();
            }
        }
    }

    @EventInit
    public void onSwingDuration(SwingDurationEvent e) {
        if (this.enable && !this.swingType.is("Выкл")) {
            boolean var3;
            label21:
            {
                if (Diadlo.get.getManager().get(AttackAura.class).enable) {
                    AttackAura var10000 = Diadlo.get.getManager().get(AttackAura.class);
                    if (AttackAura.target != null) {
                        var3 = true;
                        break label21;
                    }
                }

                var3 = false;
            }

            if (!this.onlyAura.get() || var3) {
                e.setAnimation(this.swipeSpeed.get().floatValue() / 6.0F);
                e.cancel();
            }
        }
    }

    private void applyCustomAnimation(HandAnimationEvent e) {
        MatrixStack matrix = e.getMatrices();
        float swingProgress = e.getSwingProgress();
        int i = mc.player.getMainArm().equals(Arm.RIGHT) ? 1 : -1;
        float strength = (float) (this.swipePower.get() / 8.0);
        String var7 = this.swingType.get();
        switch (var7) {
            case "Мод 1":
                {
                    float swingSqrt = MathHelper.sqrt(swingProgress);
                    float direction = i;
                    matrix.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(
                                    direction
                                            * (45.0F
                                                    + MathHelper.sin(
                                                                    swingProgress
                                                                            * swingProgress
                                                                            * (float) Math.PI)
                                                            / 4.0F
                                                            * -20.0F)));
                    matrix.multiply(
                            RotationAxis.POSITIVE_Z.rotationDegrees(
                                    direction
                                            * MathHelper.sin(swingSqrt * (float) Math.PI)
                                            * -20.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    MathHelper.sin(swingSqrt * (float) Math.PI)
                                            * -this.swipePower.get().floatValue()
                                            * 10.0F));
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-direction * 45.0F));
                    break;
                }
            case "Мод 2":
                {
                    float anim = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    matrix.translate(0.0F, 0.15F, -0.3F);
                    matrix.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(i == -1 ? -90.0F : 90.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_Z.rotationDegrees(i == -1 ? 60.0F : -60.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    -this.angle.get().floatValue()
                                            - this.swipePower.get().floatValue() * 10.0F * anim));
                    break;
                }
            case "Мод 3":
                {
                    float anim = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    swingProgress * (float) Math.PI
                                            - this.swipePower.get().floatValue() * 10.0F * anim));
                    break;
                }
            case "Мод 4":
                {
                    float anim = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    matrix.translate(0.0F, 0.15F, -0.3F);
                    matrix.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(i == -1 ? -70.0F : 70.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_Z.rotationDegrees(i == -1 ? 30.0F : -30.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    -this.angle.get().floatValue()
                                            - this.swipePower.get().floatValue() * 10.0F * anim));
                    break;
                }
            case "Мод 5":
                {
                    float anim = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    float direction = i;
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction * 45.0F));
                    matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(anim * -20.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_Z.rotationDegrees(direction * anim * -20.0F));
                    matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(anim * -80.0F));
                    matrix.translate(direction * 0.4F, 0.2F, 0.2F);
                    matrix.translate(direction * -0.5F, 0.08F, 0.0F);
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction * 20.0F));
                    matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F));
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction * 20.0F));
                    break;
                }
            case "Мод 6":
                {
                    float direction = i;
                    float rotation =
                            swingProgress * 360.0F * this.swipePower.get().floatValue() / 5.0F;
                    float swingSqrt = MathHelper.sqrt(swingProgress);
                    matrix.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(
                                    direction
                                            * (45.0F
                                                    + MathHelper.sin(
                                                                    swingProgress
                                                                            * swingProgress
                                                                            * (float) Math.PI)
                                                            * -20.0F)));
                    matrix.multiply(
                            RotationAxis.POSITIVE_Z.rotationDegrees(
                                    direction
                                            * MathHelper.sin(swingSqrt * (float) Math.PI)
                                            * -20.0F));
                    matrix.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-rotation));
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction * -45.0F));
                    break;
                }
            case "Мод 7":
                {
                    float anim = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    matrix.translate(0.4F, 0.0F, -0.5F);
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    anim * -(this.swipePower.get().floatValue() * 5.0F) - 5.0F));
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
                    matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-60.0F));
                    matrix.multiply(
                            RotationAxis.NEGATIVE_Y.rotationDegrees(
                                    -this.swipePower.get().floatValue() * 2.0F * anim));
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    -40.0F + this.swipePower.get().floatValue() * 2.0F * anim));
                    break;
                }
            case "Мод 8":
                {
                    float anim = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    float direction = i;
                    float backSwing = MathHelper.sin(swingProgress * (float) Math.PI * 0.5F);
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction * 30.0F));
                    matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(direction * 15.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    backSwing * this.swipePower.get().floatValue() * 8.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_Z.rotationDegrees(
                                    -direction * anim * this.swipePower.get().floatValue() * 4.0F));
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-direction * 30.0F));
                    break;
                }
            case "Мод 9":
                {
                    float anim = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    float direction = i;
                    matrix.translate(0.0F, 0.1F, -0.25F);
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction * 60.0F));
                    matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(direction * -25.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    -50.0F - this.swipePower.get().floatValue() * 7.0F * anim));
                    matrix.multiply(
                            RotationAxis.POSITIVE_Z.rotationDegrees(
                                    direction * anim * this.swipePower.get().floatValue() * 3.0F));
                    break;
                }
            case "Мод 10":
                {
                    float direction = i;
                    float thrust = MathHelper.sin(swingProgress * (float) Math.PI);
                    matrix.translate(0.0F, -0.05F * thrust, -0.5F * thrust);
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(direction * 20.0F));
                    matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(direction * -10.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    -this.swipePower.get().floatValue() * 8.0F * thrust));
                    matrix.translate(0.0F, -0.1F * thrust, -0.3F * thrust);
                    break;
                }
            case "Мод 11":
                {
                    float direction = i;
                    float arc = MathHelper.sin(swingProgress * (float) Math.PI);
                    float earlyArc =
                            MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
                    matrix.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(
                                    direction * (25.0F - earlyArc * 70.0F)));
                    matrix.multiply(
                            RotationAxis.POSITIVE_Z.rotationDegrees(direction * arc * -15.0F));
                    matrix.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    -earlyArc * this.swipePower.get().floatValue() * 9.0F));
                    matrix.translate(direction * 0.05F * arc, 0.1F * arc, -0.1F * arc);
                    matrix.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-direction * 25.0F));
                }
        }
    }
}
