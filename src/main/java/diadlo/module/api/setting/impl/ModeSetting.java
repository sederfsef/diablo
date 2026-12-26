package diadlo.module.api.setting.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.setting.Setting;
import diadlo.utils.render.math.animation.Animation;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.impl.EaseInOutQuad;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class ModeSetting extends Setting {
    public final List<String> modes;
    public final List<String> strings;
    public String currentMode;
    private final String defaultMode;
    public String defaultVal;
    public String description;
    public Animation animation = new EaseInOutQuad(300, 1.0);
    public int index;
    public boolean opened;
    public Animation2 openAnimation = new Animation2();

    public ModeSetting(String name, String currentMode, String... options) {
        this.name = name;
        this.modes = new ArrayList<>(Arrays.asList(options));
        this.strings = this.modes;
        this.index = this.modes.indexOf(currentMode);
        this.currentMode =
                this.index >= 0
                        ? this.modes.get(this.index)
                        : (options.length > 0 ? options[0] : currentMode);
        this.defaultMode = currentMode;
        this.defaultVal = currentMode;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !Boolean.TRUE.equals(this.hidden.get());
    }

    public String getDefault() {
        return this.defaultMode;
    }

    public String get() {
        return this.currentMode;
    }

    public boolean is(String mode) {
        return this.currentMode.equalsIgnoreCase(mode);
    }

    public void set(String mode) {
        if (this.modes.contains(mode)) {
            this.currentMode = mode;
            this.index = this.modes.indexOf(mode);
        }
    }

    public void addOption(String option) {
        if (option != null && !option.isEmpty() && !this.modes.contains(option)) {
            this.modes.add(option);
        }
    }

    public ModeSetting hidden(Supplier<Boolean> hidden) {
        this.hidden = hidden;
        return this;
    }
}
