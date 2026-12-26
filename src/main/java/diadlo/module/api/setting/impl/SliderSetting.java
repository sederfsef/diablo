package diadlo.module.api.setting.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.setting.Setting;

import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class SliderSetting extends Setting<Double> {
    public double current;
    public double minimum;
    public double maximum;
    public double increment;
    public final double defaultValue;
    public float sliderWidth;
    public boolean sliding;
    public boolean percent;
    public String description;
    public boolean editing;
    public String editBuffer = "";
    public float min;
    public float max;
    public float defaultVal;

    public SliderSetting(
            String name,
            double current,
            double minimum,
            double maximum,
            double increment,
            boolean percent) {
        this.name = name;
        this.minimum = minimum;
        this.current = current;
        this.maximum = maximum;
        this.increment = increment;
        this.percent = percent;
        this.defaultValue = current;
        this.min = (float) minimum;
        this.max = (float) maximum;
        this.defaultVal = (float) current;
    }

    public SliderSetting(
            String name, double current, double minimum, double maximum, double increment) {
        this(name, current, minimum, maximum, increment, false);
    }

    public void set(double value) {
        this.current = value;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !this.hidden.get();
    }

    public Double get() {
        return this.current;
    }

    public double getDefault() {
        return this.defaultValue;
    }

    public double getMin() {
        return this.minimum;
    }

    public double getMax() {
        return this.maximum;
    }

    public double getStep() {
        return this.increment;
    }

    public void setValue(double value) {
        this.current = value;
    }

    public SliderSetting hidden(Supplier<Boolean> hidden) {
        this.hidden = hidden;
        return this;
    }
}
