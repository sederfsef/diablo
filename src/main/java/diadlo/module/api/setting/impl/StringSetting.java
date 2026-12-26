package diadlo.module.api.setting.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.setting.Setting;
import diadlo.utils.render.math.animation.anim.util.Animation2;

import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class StringSetting extends Setting {
    public String input;
    public String description;
    public boolean active;
    public final Animation2 activeAnim = new Animation2();
    public final Animation2 charAnim = new Animation2();
    public int lastRenderedLength;

    public StringSetting(String name, String input) {
        this.name = name;
        this.input = input;
        this.lastRenderedLength = input != null ? input.length() : 0;
    }

    public String get() {
        return this.input;
    }

    public void set(String input) {
        this.input = input;
    }

    public void setValue(String input) {
        this.input = input;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !Boolean.TRUE.equals(this.hidden.get());
    }

    public StringSetting hidden(Supplier<Boolean> hidden) {
        this.hidden = hidden;
        return this;
    }
}
