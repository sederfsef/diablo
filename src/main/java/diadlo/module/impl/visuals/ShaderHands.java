package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.postfx.HandsShader;

@IModule(
        name = "ShaderHands",
        description = "Применяет шейдерные эффекты к рукам и предметам",
        category = Category.VISUALS)
@Environment(EnvType.CLIENT)
public class ShaderHands extends Module {
    private static ShaderHands instance;
    private final ModeSetting mode = new ModeSetting("Режим", "Красивый", "Красивый", "Свечение");
    private final SliderSetting waveSpeed =
            new SliderSetting("Скорость волн", 1.2, 0.1, 5.0, 0.1)
                    .hidden(() -> !this.isPrettyMode());
    private final SliderSetting waveFrequency =
            new SliderSetting("Частота волн", 1.0, 1.0, 3.0, 0.1)
                    .hidden(() -> !this.isPrettyMode());
    private final SliderSetting glowPower = new SliderSetting("Сила свечения", 1.0, 0.0, 1.0, 0.1);
    private final SliderSetting glowRadius =
            new SliderSetting("Радиус свечения", 4.0, 1.0, 4.0, 1.0)
                    .hidden(() -> this.glowPower.get() <= 0.001);
    private final SliderSetting glowSpread =
            new SliderSetting("Разброс свечения", 2.0, 1.0, 4.0, 0.1)
                    .hidden(() -> this.glowPower.get() <= 0.001);
    private final SliderSetting fill = new SliderSetting("Заливка", 0.6, 0.0, 1.0, 0.01);
    private final SliderSetting alpha = new SliderSetting("Прозрачность", 1.0, 0.0, 1.0, 0.05);
    private final BooleanSetting autoColor =
            new BooleanSetting("Авто цвет", false).hidden(() -> !this.hasEffectActive());
    private final SliderSetting saturation =
            new SliderSetting("Насыщенность", 1.0, 0.0, 2.0, 0.1)
                    .hidden(() -> !this.hasEffectActive() || !this.autoColor.get());
    private final ModeSetting colorMode =
            new ModeSetting("Цвет", "Тема", "Тема", "Свой")
                    .hidden(() -> !this.hasEffectActive() || this.autoColor.get());
    private final HueSetting customColor =
            new HueSetting("Свой цвет", 220.0F)
                    .hidden(
                            () ->
                                    !this.hasEffectActive()
                                            || this.autoColor.get()
                                            || !this.colorMode.is("Свой"));
    private final HueSetting customColor2 =
            new HueSetting("Свой цвет 2", 280.0F)
                    .hidden(
                            () ->
                                    !this.hasEffectActive()
                                            || this.autoColor.get()
                                            || !this.colorMode.is("Свой")
                                            || !this.isPrettyMode());
    private final BooleanSetting trail =
            new BooleanSetting("Шлейф", true).hidden(() -> this.glowPower.get() <= 0.001);
    private final SliderSetting fadeSpeed =
            new SliderSetting("Скорость затухания", 0.012, 0.002, 0.2, 0.002)
                    .hidden(() -> !this.isTrailActive());
    private final SliderSetting trailRise =
            new SliderSetting("Подъём", 0.2, 0.0, 1.5, 0.05).hidden(() -> !this.isTrailActive());
    private final SliderSetting trailWobble =
            new SliderSetting("Качание", 0.05, 0.0, 0.2, 0.005).hidden(() -> !this.isTrailActive());
    private final SliderSetting turbulence =
            new SliderSetting("Турбулентность", 0.0, 0.0, 0.6, 0.01)
                    .hidden(() -> !this.isTrailActive());
    private final SliderSetting flicker =
            new SliderSetting("Мерцание", 0.0, 0.0, 0.2, 0.01).hidden(() -> !this.isTrailActive());
    private final BooleanSetting blowOnHit =
            new BooleanSetting("Сдув при ударе", true).hidden(() -> !this.isTrailActive());
    private final SliderSetting blowForce =
            new SliderSetting("Сила сдува", 4.0, 1.0, 10.0, 0.5)
                    .hidden(() -> !this.isTrailActive() || !this.blowOnHit.get());
    private final BooleanSetting modelTrail =
            new BooleanSetting("Шлейф модели", false).hidden(() -> !this.isTrailActive());
    private final SliderSetting modelAlpha =
            new SliderSetting("Прозрачность модели", 0.6, 0.1, 1.0, 0.05)
                    .hidden(() -> !this.isTrailActive() || !this.modelTrail.get());

    public ShaderHands() {
        instance = this;
        this.addSettings(
                this.mode,
                this.glowPower,
                this.glowRadius,
                this.fill,
                this.alpha,
                this.colorMode,
                this.customColor,
                this.trail);
    }

    public static ShaderHands getInstance() {
        return instance;
    }

    public boolean isPrettyMode() {
        return this.mode.is("Красивый");
    }

    public boolean hasEffectActive() {
        return this.glowPower.get() > 0.001 || this.fill.get() > 0.001 && this.alpha.get() > 0.001;
    }

    public boolean isTrailActive() {
        return this.glowPower.get() > 0.001 && this.trail.get();
    }

    public float getWaveSpeed() {
        return this.waveSpeed.get().floatValue();
    }

    public float getWaveFrequency() {
        return this.waveFrequency.get().floatValue();
    }

    public boolean isAutoColor() {
        return this.autoColor.get();
    }

    public float getSaturation() {
        return this.saturation.get().floatValue();
    }

    public boolean isEffectCustomColor() {
        return this.colorMode.is("Свой");
    }

    public int getCustomColor() {
        return this.customColor.getRGB();
    }

    public int getCustomColor2() {
        return this.customColor2.getRGB();
    }

    public float getGlowPower() {
        return this.glowPower.get().floatValue();
    }

    public int getGlowRadius() {
        return Math.max(1, Math.round(this.glowRadius.get().floatValue()));
    }

    public float getGlowSpread() {
        return this.glowSpread.get().floatValue();
    }

    public float getFill() {
        return this.fill.get().floatValue();
    }

    public float getAlpha() {
        return this.alpha.get().floatValue();
    }

    public boolean isTrail() {
        return this.glowPower.get() > 0.001 && this.trail.get();
    }

    public float getFadeSpeed() {
        return this.fadeSpeed.get().floatValue();
    }

    public float getTrailRise() {
        return this.trailRise.get().floatValue();
    }

    public float getTrailWobble() {
        return this.trailWobble.get().floatValue();
    }

    public float getTurbulence() {
        return this.turbulence.get().floatValue();
    }

    public float getFlicker() {
        return this.flicker.get().floatValue();
    }

    public boolean isSwingBoost() {
        return this.blowOnHit.get();
    }

    public float getBoostAmp() {
        return this.blowForce.get().floatValue();
    }

    public float getExposure() {
        return this.glowPower.get().floatValue();
    }

    public boolean isOutlineOnly() {
        return this.fill.get() <= 0.001;
    }

    public boolean isModelTrail() {
        return this.modelTrail.get();
    }

    public float getModelAlpha() {
        return this.modelAlpha.get().floatValue();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (HandsShader.getInstance() != null) {
            HandsShader.getInstance().cleanup();
        }
    }
}
