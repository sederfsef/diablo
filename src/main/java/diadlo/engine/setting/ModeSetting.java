package diadlo.engine.setting;

import diadlo.engine.ui.element.Element_2;
import diadlo.engine.ui.element.ModeElement;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> a;

    public List<String> k() {
        return this.a;
    }

    public ModeSetting(String name, String defaultVal, String... strings) {
        super(name, defaultVal);
        this.a = Arrays.asList(strings);
    }

    public boolean l(String settingName) {
        return this.c().equalsIgnoreCase(settingName);
    }

    @Override
    public Element_2<?> d() {
        return new ModeElement(this);
    }
}
