package diadlo.engine.handler;

import diadlo.engine.config.BaseProcessor;
import diadlo.engine.core.EventManager;
import diadlo.engine.module.combat.AuraHandler;

public class HandlerProcessor extends BaseProcessor {
    private final InventoryHandler c = new InventoryHandler();
    private final UseableHandler d = new UseableHandler();
    private final StopHandler e = new StopHandler();
    private final AuraHandler f = new AuraHandler();

    @Override
    public void setup() {
        EventManager.a(this.c);
        EventManager.a(this.d);
        EventManager.a(this.e);
        EventManager.a(this.f);
    }

    @Override
    public void unSetup() {
        EventManager.b(this.c);
        EventManager.b(this.d);
        EventManager.b(this.e);
        EventManager.b(this.f);
    }

    public InventoryHandler a() {
        return this.c;
    }

    public UseableHandler b() {
        return this.d;
    }

    public StopHandler c() {
        return this.e;
    }
}
