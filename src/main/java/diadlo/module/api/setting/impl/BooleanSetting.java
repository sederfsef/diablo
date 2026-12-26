package diadlo.module.api.setting.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.Module;
import diadlo.module.api.setting.Setting;
import diadlo.utils.render.math.animation.anim.util.Animation2;

import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class BooleanSetting extends Setting<Boolean> {
    private boolean enabled;
    private final boolean defaultValue;
    public Animation2 anim = new Animation2();
    public boolean defaultVal;
    private int bind = -1;
    private boolean keybindvisible = true;
    private Module.ToggleMode toggleMode = Module.ToggleMode.TOGGLE;

    public BooleanSetting(String name, boolean enabled) {
        this.name = name;
        this.enabled = enabled;
        this.defaultValue = enabled;
        this.defaultVal = enabled;
    }

    public Boolean get() {
        return this.enabled;
    }

    public boolean getDefault() {
        return this.defaultValue;
    }

    public void set(boolean state) {
        this.enabled = state;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !this.hidden.get();
    }

    public int getBind() {
        return this.bind;
    }

    public void setBind(int bind) {
        this.bind = bind;
    }

    public boolean isKeybindvisible() {
        return this.keybindvisible;
    }

    public void setKeybindvisible(boolean keybindvisible) {
        this.keybindvisible = keybindvisible;
    }

    public Module.ToggleMode getToggleMode() {
        return this.toggleMode;
    }

    public void setToggleMode(Module.ToggleMode toggleMode) {
        this.toggleMode = toggleMode;
    }

    public BooleanSetting hidden(Supplier<Boolean> hidden) {
        this.hidden = hidden;
        return this;
    }
}
