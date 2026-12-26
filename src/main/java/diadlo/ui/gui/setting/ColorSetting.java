package diadlo.ui.gui.setting;

import diadlo.module.api.setting.Setting;

import java.util.function.Supplier;

public class ColorSetting extends Setting<Integer> {
    private int value;
    public int defaultVal;
    public boolean alphaBar;
    private Runnable onChange;

    public ColorSetting(String name, boolean alphaBar, Integer defaultVal) {
        super(name);
        this.defaultVal = defaultVal != null ? defaultVal : -1;
        this.value = this.defaultVal;
        this.alphaBar = alphaBar;
    }

    public ColorSetting(
            String name, boolean alphaBar, Integer defaultVal, Supplier<Boolean> visible) {
        this(name, alphaBar, defaultVal);
        this.hidden = visible != null ? () -> !Boolean.TRUE.equals(visible.get()) : () -> false;
    }

    public Integer get() {
        return this.value;
    }

    public void set(int value) {
        this.value = value;
        if (this.onChange != null) {
            try {
                this.onChange.run();
            } catch (Exception var3) {
            }
        }
    }

    public float getAlpha() {
        return this.get() >> 24 & 0xFF;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !Boolean.TRUE.equals(this.hidden.get());
    }

    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    public Runnable getOnChange() {
        return this.onChange;
    }
}
