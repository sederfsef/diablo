package diadlo.module.impl.combat.auraComponent.neural;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class ProfileManager {
    private static float currentAggression = 0.5F;
    private static float currentSpeed = 47.5F;
    private static float currentJitter = 1.3F;
    private static float currentOvershoot = 0.18F;
    private static float currentOuTheta = 0.85F;
    private static float currentOuSigma = 0.3F;
    private static float currentPerlinFreq = 0.25F;

    public static void tick() {}

    public static void reset() {
        currentAggression = 0.5F;
        currentSpeed = 47.5F;
        currentJitter = 1.3F;
        currentOvershoot = 0.18F;
        currentOuTheta = 0.85F;
        currentOuSigma = 0.3F;
        currentPerlinFreq = 0.25F;
    }

    public static void setAggression(float v) {
        currentAggression = MathHelper.clamp(v, 0.0F, 1.0F);
    }

    public static float getAggression() {
        return currentAggression;
    }

    public static void setSpeed(float v) {
        currentSpeed = v;
    }

    public static float getSpeed() {
        return currentSpeed;
    }

    public static void setJitter(float v) {
        currentJitter = v;
    }

    public static float getJitter() {
        return currentJitter;
    }

    public static void setOvershoot(float v) {
        currentOvershoot = MathHelper.clamp(v, 0.0F, 1.0F);
    }

    public static float getOvershoot() {
        return currentOvershoot;
    }

    public static void setOuTheta(float v) {
        currentOuTheta = MathHelper.clamp(v, 0.0F, 1.0F);
    }

    public static float getOuTheta() {
        return currentOuTheta;
    }

    public static void setOuSigma(float v) {
        currentOuSigma = MathHelper.clamp(v, 0.0F, 1.0F);
    }

    public static float getOuSigma() {
        return currentOuSigma;
    }

    public static void setPerlinFreq(float v) {
        currentPerlinFreq = v;
    }

    public static float getPerlinFreq() {
        return currentPerlinFreq;
    }

    private ProfileManager() {}
}
