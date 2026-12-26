package diadlo.renderengine.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

@Environment(EnvType.CLIENT)
public enum BlendMode {
    NORMAL,
    DARKEN,
    MULTIPLY,
    PLUS_DARKER,
    COLOR_BURN,
    LIGHTEN,
    SCREEN,
    PLUS_LIGHTER,
    COLOR_DODGE,
    DIFFERENCE,
    EXCLUSION,
    ADD,
    OVERLAY,
    SOFT_LIGHT,
    HARD_LIGHT,
    HUE,
    SATURATION,
    COLOR,
    LUMINOSITY;

    public boolean isSoft() {
        return this.softId() >= 0;
    }

    public int softId() {
        return switch (this) {
            case OVERLAY -> 0;
            case SOFT_LIGHT -> 1;
            case HARD_LIGHT -> 2;
            case HUE -> 3;
            case SATURATION -> 4;
            case COLOR -> 5;
            case LUMINOSITY -> 6;
            default -> -1;
        };
    }

    public void apply() {
        GL11.glEnable(3042);
        switch (this) {
            case NORMAL:
                GL14.glBlendEquation(32774);
                GL14.glBlendFuncSeparate(1, 771, 1, 771);
                break;
            case DARKEN:
                GL14.glBlendEquation(32775);
                GL14.glBlendFuncSeparate(1, 1, 1, 1);
                break;
            case MULTIPLY:
            case COLOR_BURN:
                GL14.glBlendEquation(32774);
                GL14.glBlendFuncSeparate(774, 771, 1, 771);
                break;
            case PLUS_DARKER:
                GL14.glBlendEquation(32779);
                GL14.glBlendFuncSeparate(1, 1, 1, 1);
                break;
            case LIGHTEN:
                GL14.glBlendEquation(32776);
                GL14.glBlendFuncSeparate(1, 1, 1, 1);
                break;
            case SCREEN:
            case EXCLUSION:
                GL14.glBlendEquation(32774);
                GL14.glBlendFuncSeparate(1, 769, 1, 771);
                break;
            case PLUS_LIGHTER:
            case COLOR_DODGE:
            case ADD:
                GL14.glBlendEquation(32774);
                GL14.glBlendFuncSeparate(1, 1, 1, 1);
                break;
            case DIFFERENCE:
                GL14.glBlendEquation(32779);
                GL14.glBlendFuncSeparate(1, 1, 1, 1);
                break;
            default:
                GL14.glBlendEquation(32774);
                GL14.glBlendFuncSeparate(1, 771, 1, 771);
        }
    }

    public static void restoreDefault() {
        GL11.glEnable(3042);
        GL14.glBlendEquation(32774);
        GL14.glBlendFuncSeparate(1, 771, 1, 771);
    }
}
