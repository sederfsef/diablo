package diadlo.engine.setting;

import diadlo.engine.ui.element.Element_2;
import diadlo.engine.ui.element.StringElement;

public class StringSetting extends Setting<String> {
    private final boolean a;

    public boolean k() {
        return this.a;
    }

    public StringSetting(String name, String defaultVal) {
        super(name, defaultVal);
        this.a = false;
    }

    public StringSetting(String name, String defaultVal, boolean numbers) {
        super(name, defaultVal);
        this.a = numbers;
    }

    @Override
    public Element_2<?> d() {
        return new StringElement(this);
    }
}
