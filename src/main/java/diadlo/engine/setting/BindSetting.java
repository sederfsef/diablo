package diadlo.engine.setting;

import diadlo.engine.core.Action;
import diadlo.engine.ui.element.BindElement;
import diadlo.engine.ui.element.Element_2;

public class BindSetting extends Setting<Integer> {
    private Action a;
    private Action b;
    private final int c;

    public Action k() {
        return this.a;
    }

    public Action l() {
        return this.b;
    }

    public int m() {
        return this.c;
    }

    public BindSetting(String name, Integer defaultVal) {
        super(name, defaultVal);
        this.c = 1;
    }

    public BindSetting(String name, Integer defaultVal, int type) {
        super(name, defaultVal);
        this.c = type;
    }

    public BindSetting a(Action action) {
        this.a = action;
        return this;
    }

    public BindSetting b(Action release) {
        this.b = release;
        return this;
    }

    @Override
    public Element_2<?> d() {
        return new BindElement(this);
    }
}
