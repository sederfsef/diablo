package diadlo.module.api.setting.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.setting.Setting;

import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class RangeSliderSetting extends Setting<double[]> {
    public double valueFrom;
    public double valueTo;
    public double minimum;
    public double maximum;
    public double increment;
    public boolean percent;
    public String description;
    public int draggingThumb = 0;

    public RangeSliderSetting(
            String name,
            double valueFrom,
            double valueTo,
            double minimum,
            double maximum,
            double increment,
            boolean percent) {
        this.name = name;
        this.minimum = minimum;
        this.maximum = maximum;
        this.increment = increment;
        this.percent = percent;
        this.valueFrom = this.clampSnap(valueFrom);
        this.valueTo = this.clampSnap(valueTo);
        if (this.valueFrom > this.valueTo) {
            double tmp = this.valueFrom;
            this.valueFrom = this.valueTo;
            this.valueTo = tmp;
        }
    }

    public RangeSliderSetting(
            String name,
            double valueFrom,
            double valueTo,
            double minimum,
            double maximum,
            double increment) {
        this(name, valueFrom, valueTo, minimum, maximum, increment, false);
    }

    public double[] get() {
        return new double[] {this.valueFrom, this.valueTo};
    }

    public double getFrom() {
        return this.valueFrom;
    }

    public double getTo() {
        return this.valueTo;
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

    public void setFrom(double value) {
        this.valueFrom = this.clampSnap(value);
        if (this.valueFrom > this.valueTo) {
            this.valueFrom = this.valueTo;
        }
    }

    public void setTo(double value) {
        this.valueTo = this.clampSnap(value);
        if (this.valueTo < this.valueFrom) {
            this.valueTo = this.valueFrom;
        }
    }

    public double clampSnap(double value) {
        double snapped =
                Math.round((value - this.minimum) / this.increment) * this.increment + this.minimum;
        return Math.max(this.minimum, Math.min(this.maximum, snapped));
    }

    public RangeSliderSetting hidden(Supplier<Boolean> hidden) {
        this.hidden = hidden;
        return this;
    }
}
