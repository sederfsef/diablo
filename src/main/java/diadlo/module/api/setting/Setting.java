package diadlo.module.api.setting;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.utils.render.math.animation.anim.util.Animation2;

import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class Setting<T> extends Config {
    public String name;
    public Supplier<Boolean> hidden = () -> false;
    public Animation2 visibilityAnim = new Animation2();

    public Setting() {
        this.visibilityAnim.set(1.0);
    }

    public Setting(String name) {
        this.name = name;
        this.visibilityAnim.set(1.0);
    }

    public String getName() {
        return this.name;
    }

    public T get() {
        return null;
    }

    public float getVisibility() {
        return this.hidden != null && Boolean.TRUE.equals(this.hidden.get()) ? 0.0F : 1.0F;
    }

    public boolean isVisible() {
        return this.hidden == null || !Boolean.TRUE.equals(this.hidden.get());
    }
}
