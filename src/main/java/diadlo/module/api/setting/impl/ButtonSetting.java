package diadlo.module.api.setting.impl;

import diadlo.module.api.setting.Setting;

public class ButtonSetting extends Setting<Boolean> {
    public String openText;
    public String closeText;
    public boolean value;
    public boolean defaultVal;

    public ButtonSetting(String name, boolean defaultValue, String openText, String closeText) {
        super(name);
        this.value = defaultValue;
        this.defaultVal = defaultValue;
        this.openText = openText;
        this.closeText = closeText;
    }

    public Boolean get() {
        return this.value;
    }

    public void set(Boolean value) {
        this.value = value;
    }

    public String getTextOn() {
        return this.closeText;
    }

    public String getTextOff() {
        return this.openText;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !this.hidden.get();
    }
}
