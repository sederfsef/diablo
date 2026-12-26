package diadlo.ui.gui.animate;

import net.minecraft.util.math.MathHelper;

public class AnimationUtil {
    private float currentValue;
    private float targetValue;
    private float fromValue;
    private float speed;
    private Easing easing;
    private long startTime;
    private double duration;
    private boolean isRunning;

    public AnimationUtil(float initialValue, float speed, Easing easing) {
        this.currentValue = initialValue;
        this.targetValue = initialValue;
        this.fromValue = initialValue;
        this.speed = speed;
        this.easing = easing != null ? easing : Easings.LINEAR;
        this.startTime = 0L;
        this.duration = 0.0;
        this.isRunning = false;
    }

    public AnimationUtil(float initialValue, float speed) {
        this(initialValue, speed, Easings.LINEAR);
    }

    public void update(float target) {
        if (this.targetValue != target
                || !this.isRunning && Math.abs(this.currentValue - target) > 1.0E-4F) {
            this.targetValue = target;
            this.fromValue = this.currentValue;
            this.startTime = System.nanoTime();
            this.duration = 1.0 / Math.max(0.001F, this.speed) * 2.0;
            this.isRunning = true;
        }

        if (this.isDone()) {
            this.currentValue = this.targetValue;
            this.isRunning = false;
        } else {
            double part = this.calculatePart();
            float easedPart = (float) this.easing.ease(part);
            this.currentValue = MathHelper.lerp(easedPart, this.fromValue, this.targetValue);
        }
    }

    private double calculatePart() {
        if (!this.isRunning) {
            return 1.0;
        } else {
            long now = System.nanoTime();
            double elapsed = (now - this.startTime) / 1.0E9;
            return MathHelper.clamp(elapsed / Math.max(1.0E-6, this.duration), 0.0, 1.0);
        }
    }

    public float getValue() {
        return this.currentValue;
    }

    public void setValue(float value) {
        this.currentValue = value;
        this.targetValue = value;
        this.fromValue = value;
        this.isRunning = false;
    }

    public float getTarget() {
        return this.targetValue;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
        this.duration = 1.0 / Math.max(0.001F, speed);
    }

    public void setEasing(Easing easing) {
        this.easing = easing != null ? easing : Easings.LINEAR;
    }

    public boolean isDone() {
        return this.calculatePart() >= 1.0;
    }

    public boolean isAlive() {
        return !this.isDone();
    }
}
