package diadlo.engine.notification;

import net.minecraft.item.ItemStack;

import diadlo.engine.render.AnimationUtil;
import diadlo.engine.util.CounterUtil;

public class Notification {
    private final AnimationUtil a = new AnimationUtil();
    private final CounterUtil b = new CounterUtil();
    private final Object c;
    private final Object d;
    private final int e;
    private int f;

    public void a(int time) {
        this.f = time;
    }

    public AnimationUtil a() {
        return this.a;
    }

    public CounterUtil b() {
        return this.b;
    }

    public Object c() {
        return this.c;
    }

    public Object d() {
        return this.d;
    }

    public int e() {
        return this.e;
    }

    public int f() {
        return this.f;
    }

    public Notification(Object symbol, int color, Object message, int time) {
        if (!(symbol instanceof String) && !(symbol instanceof ItemStack)) {
            throw new IllegalArgumentException("Icon must be either String or ItemStack");
        } else {
            this.d = symbol;
            this.e = color;
            this.c = message;
            this.f = time;
        }
    }

    public Notification(Object symbol, Object message, int time) {
        this(symbol, -1, message, time);
    }
}
