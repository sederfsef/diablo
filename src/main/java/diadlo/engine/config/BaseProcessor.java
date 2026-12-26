package diadlo.engine.config;

import diadlo.engine.core.EventManager;
import diadlo.engine.core.Interface;

public abstract class BaseProcessor implements Interface {
    public abstract void setup();

    public abstract void unSetup();

    public BaseProcessor() {
        EventManager.a(this);
    }
}
