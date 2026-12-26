package diadlo.engine.setting;

import diadlo.engine.ui.element.ColorElement;
import diadlo.engine.ui.element.Element_2;

public class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, Integer defaultVal) {
        super(name, defaultVal);
    }

    @Override
    public Element_2<?> d() {
        return new ColorElement(this);
    }
}
