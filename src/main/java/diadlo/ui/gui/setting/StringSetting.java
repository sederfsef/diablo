package diadlo.ui.gui.setting;

import java.util.function.Supplier;

public class StringSetting {
    private final String name;
    private String value = "";
    private Supplier<Boolean> visible = () -> true;

    public StringSetting(String name) {
        this.name = name;
    }

    public StringSetting(String name, String defaultValue) {
        this.name = name;
        this.value = defaultValue != null ? defaultValue : "";
    }

    public String getName() {
        return this.name;
    }

    public String get() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value != null ? value : "";
    }

    public void set(String value) {
        this.setValue(value);
    }

    public boolean isVisible() {
        return this.visible == null || this.visible.get();
    }
}
