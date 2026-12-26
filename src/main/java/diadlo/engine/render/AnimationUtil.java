package diadlo.engine.render;

import diadlo.engine.core.Interface;
import diadlo.engine.util.MathUtil;

public class AnimationUtil implements Interface {
    private float b;
    private float c;
    private float d = 0.3F;
    private float g;
    private float e = 0.0F;
    private float f = 1.0F;
    private long h = System.currentTimeMillis();

    public void c(float value) {
        this.b = value;
    }

    public void d(float prevValue) {
        this.c = prevValue;
    }

    public float a() {
        return this.b;
    }

    public float b() {
        return this.c;
    }

    public float c() {
        return this.g;
    }

    public void e(float animationValue) {
        this.g = animationValue;
    }

    public void a(boolean expanding) {
        this.c = this.b;
        float direction = expanding ? 1.0F : -1.0F;
        this.b = MathUtil.b(this.b + direction * this.d * 20.0F * this.d(), this.e, this.f);
    }

    public void a(
            float fromValue,
            float toValue,
            float animationSpeed,
            EasingList.a easing,
            float partialTicks) {
        this.d = animationSpeed;
        this.e = fromValue;
        this.f = toValue;
        this.g = MathUtil.a(this.c, this.b, partialTicks);
    }

    public void a(float amount) {
        this.f += amount;
    }

    public void b(float value) {
        this.f = value;
        this.b = value;
    }

    public float a(float min, float max, float speed) {
        this.f = MathUtil.b(this.f, min, max);
        this.b = MathUtil.c(this.b, this.f, speed);
        return this.b;
    }

    public float a(float target, float speed) {
        return this.a(target, target, speed);
    }

    private float d() {
        long now = System.currentTimeMillis();
        float delta = (float) (now - this.h) / 1000.0F;
        this.h = now;
        return delta;
    }
}
