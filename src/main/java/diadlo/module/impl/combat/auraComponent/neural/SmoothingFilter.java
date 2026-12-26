package diadlo.module.impl.combat.auraComponent.neural;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SmoothingFilter {
    private float emaValue;
    private float runningMean;
    private float runningM2;
    private int sampleCount;
    private final float alpha;
    private final float clipSigma;

    public SmoothingFilter(float alpha) {
        this(alpha, 2.0F);
    }

    public SmoothingFilter(float alpha, float clipSigma) {
        this.alpha = alpha;
        this.clipSigma = clipSigma;
    }

    public float filter(float rawValue) {
        this.emaValue = this.alpha * rawValue + (1.0F - this.alpha) * this.emaValue;
        this.sampleCount++;
        float delta = this.emaValue - this.runningMean;
        this.runningMean = this.runningMean + delta / this.sampleCount;
        float delta2 = this.emaValue - this.runningMean;
        this.runningM2 += delta * delta2;
        if (this.sampleCount > 10) {
            float variance = this.runningM2 / this.sampleCount;
            if (variance > 1.0E-4F) {
                float std = (float) Math.sqrt(variance);
                float low = this.runningMean - this.clipSigma * std;
                float high = this.runningMean + this.clipSigma * std;
                if (this.emaValue < low) {
                    this.emaValue = low;
                }

                if (this.emaValue > high) {
                    this.emaValue = high;
                }
            }
        }

        return this.emaValue;
    }

    public float get() {
        return this.emaValue;
    }

    public float getMean() {
        return this.sampleCount > 0 ? this.runningMean : this.emaValue;
    }

    public float getStd() {
        if (this.sampleCount < 2) {
            return 0.5F;
        } else {
            float variance = this.runningM2 / (this.sampleCount - 1);
            return variance > 0.0F ? (float) Math.sqrt(variance) : 0.5F;
        }
    }

    public void reset() {
        this.emaValue = 0.0F;
        this.runningMean = 0.0F;
        this.runningM2 = 0.0F;
        this.sampleCount = 0;
    }

    public void reset(float initialValue) {
        this.emaValue = initialValue;
        this.runningMean = initialValue;
        this.runningM2 = 0.0F;
        this.sampleCount = 1;
    }
}
