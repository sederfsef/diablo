package diadlo.engine.core;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.minecraft.client.MinecraftClient;

public class Delta {
    private static Delta a;
    private Processor_2 b;
    private User e;

    protected void a() {
        this.e =
                new User(
                        "1",
                        "Diadlo client",
                        "Diadlo client",
                        "Владелец",
                        "01.01.2099 00:00",
                        "");
        a = this;
        this.b = new Processor_2();
        ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping) client -> this.a(client));
        EventManager.a(this);
        this.b.a();
    }

    public void b() {
        if (this.b != null) {
            this.b.b();
        }
    }

    public static Delta h() {
        return a;
    }

    public Processor_2 d() {
        return this.b;
    }

    public User g() {
        return this.e;
    }

    public Delta() {
        this.a();
    }

    public void a(Processor_2 processor) {
        this.b = processor;
    }

    public void a(MinecraftClient client) {
        this.b();
    }
}
