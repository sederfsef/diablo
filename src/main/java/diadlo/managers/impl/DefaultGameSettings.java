package diadlo.managers.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.AttackIndicator;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.InactivityFpsLimit;
import net.minecraft.client.option.NarratorMode;
import net.minecraft.client.option.TextureFilteringMode;
import net.minecraft.client.render.ChunkBuilderMode;
import net.minecraft.particle.ParticlesMode;

@Environment(EnvType.CLIENT)
public class DefaultGameSettings {
    public static void apply(MinecraftClient mc) {
        if (mc != null && mc.options != null) {
            try {
                GameOptions o = mc.options;
                o.getFov().setValue(105);
                o.getNarrator().setValue(NarratorMode.OFF);
                o.getShowSubtitles().setValue(false);
                o.getHighContrast().setValue(false);
                o.getMenuBackgroundBlurriness().setValue(2);
                o.getTextBackgroundOpacity().setValue(0.5);
                o.getBackgroundForChatOnly().setValue(true);
                o.getChatOpacity().setValue(1.0);
                o.getChatLineSpacing().setValue(0.0);
                o.getChatDelay().setValue(0.0);
                o.getNotificationDisplayTime().setValue(1.0);
                o.getBobView().setValue(false);
                o.getDistortionEffectScale().setValue(0.0);
                o.getFovEffectScale().setValue(0.0);
                o.getDarknessEffectScale().setValue(1.0);
                o.getDamageTiltStrength().setValue(0.0);
                o.getGlintSpeed().setValue(0.0);
                o.getGlintStrength().setValue(0.0);
                o.getHideLightningFlashes().setValue(false);
                o.getPanoramaSpeed().setValue(1.0);
                o.getHideSplashTexts().setValue(false);
                o.getNarratorHotkey().setValue(true);
                o.getRotateWithMinecart().setValue(false);
                o.getHighContrastBlockOutline().setValue(false);
                o.getMaxFps().setValue(260);
                o.getEnableVsync().setValue(false);
                o.getInactivityFpsLimit().setValue(InactivityFpsLimit.MINIMIZED);
                o.getGuiScale().setValue(2);
                o.getFullscreen().setValue(false);
                o.getGamma().setValue(0.5);
                o.getPreset().setValue(GraphicsMode.CUSTOM);
                o.getBiomeBlendRadius().setValue(1);
                o.getViewDistance().setValue(8);
                o.getChunkBuilderMode().setValue(ChunkBuilderMode.NONE);
                o.getSimulationDistance().setValue(6);
                o.getAo().setValue(true);
                o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
                o.getParticles().setValue(ParticlesMode.MINIMAL);
                o.getMipmapLevels().setValue(2);
                o.getEntityShadows().setValue(true);
                o.getEntityDistanceScaling().setValue(0.75);
                o.getCloudRenderDistance().setValue(32);
                o.getCutoutLeaves().setValue(false);
                o.getImprovedTransparency().setValue(false);
                o.getTextureFiltering().setValue(TextureFilteringMode.NONE);
                o.getMaxAnisotropy().setValue(1);
                o.getWeatherRadius().setValue(5);
                o.getShowAutosaveIndicator().setValue(true);
                o.getVignette().setValue(false);
                o.getAttackIndicator().setValue(AttackIndicator.OFF);
                o.getChunkFade().setValue(0.75);
                mc.onResolutionChanged();
                o.write();
            } catch (Throwable var2) {
                System.err.println(
                        "[Diadlo client] Failed to apply default game settings: " + var2.getMessage());
            }
        }
    }
}
