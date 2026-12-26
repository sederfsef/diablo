package diadlo.module.api.setting.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.setting.Setting;

@Environment(EnvType.CLIENT)
public class TitleSetting extends Setting {
    public TitleSetting(String name) {
        super(name);
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !Boolean.TRUE.equals(this.hidden.get());
    }
}
