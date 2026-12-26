package diadlo.module.impl.combat.auraComponent.neural;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ProfileDefaults {
    public static final float AGGRESSIVE_SPEED = 56.0F;
    public static final float NORMAL_SPEED = 47.5F;
    public static final float CALM_SPEED = 25.0F;
    public static final float AGGRESSIVE_JITTER = 0.55F;
    public static final float NORMAL_JITTER = 1.3F;
    public static final float CALM_JITTER = 2.25F;
    public static final float AGGRESSIVE_OVERSHOOT = 0.08F;
    public static final float NORMAL_OVERSHOOT = 0.18F;
    public static final float CALM_OVERSHOOT = 0.3F;
    public static final float AGGRESSIVE_OU_THETA = 0.92F;
    public static final float NORMAL_OU_THETA = 0.85F;
    public static final float CALM_OU_THETA = 0.78F;
    public static final float AGGRESSIVE_OU_SIGMA = 0.15F;
    public static final float NORMAL_OU_SIGMA = 0.3F;
    public static final float CALM_OU_SIGMA = 0.5F;
    public static final float AGGRESSIVE_PERLIN = 0.15F;
    public static final float NORMAL_PERLIN = 0.25F;
    public static final float CALM_PERLIN = 0.35F;

    private ProfileDefaults() {}
}
