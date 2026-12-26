package diadlo.module.api.setting.impl;

import diadlo.module.api.setting.Setting;

import java.util.function.Supplier;

public class ClickSetting extends Setting<Void> {
    private final Runnable action;

    public ClickSetting(String name, Runnable action) {
        super(name);
        this.action = action;
    }

    public ClickSetting(String name, Runnable action, Supplier<Boolean> visible) {
        super(name);
        this.action = action;
        this.hidden = () -> !visible.get();
    }

    public void performAction() {
        if (this.action != null) {
            this.action.run();
        }
    }

    public ClickSetting hidden(Supplier<Boolean> hidden) {
        this.hidden = hidden;
        return this;
    }

    @Override
    public boolean isVisible() {
        return this.hidden == null || !this.hidden.get();
    }
}
