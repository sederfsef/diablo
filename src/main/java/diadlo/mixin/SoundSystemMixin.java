package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.Channel.SourceManager;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.SoundSystem.PlayResult;
import net.minecraft.sound.SoundCategory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.module.impl.visuals.MaceSounds;
import diadlo.ui.MainScreen;

import java.util.Map;

@Environment(EnvType.CLIENT)
@Mixin(SoundSystem.class)
public abstract class SoundSystemMixin {
    @Shadow private Map<SoundInstance, SourceManager> sources;

    @Inject(
            method =
                    "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$cancelMaceSound(
            SoundInstance sound, CallbackInfoReturnable<PlayResult> cir) {
        try {
            if (sound != null
                    && MaceSounds.isMuteVanillaActive()
                    && MaceSounds.shouldMuteVanillaSound(sound)) {
                cir.setReturnValue(PlayResult.NOT_STARTED);
            }
        } catch (Throwable var4) {
        }
    }

    @Inject(
            method = "play(Lnet/minecraft/client/sound/SoundInstance;I)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$cancelMaceSoundDelayed(SoundInstance sound, int delay, CallbackInfo ci) {
        try {
            if (sound != null
                    && MaceSounds.isMuteVanillaActive()
                    && MaceSounds.shouldMuteVanillaSound(sound)) {
                ci.cancel();
            }
        } catch (Throwable var5) {
        }
    }

    @Inject(
            method = "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F",
            at = @At("RETURN"),
            cancellable = true)
    private void diadlo$muteMenuMusic(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
        try {
            if (MainScreen.isMenuMusicActive()
                    && sound != null
                    && sound.getCategory() == SoundCategory.MUSIC) {
                cir.setReturnValue(0.0F);
            }

            if (sound != null
                    && MaceSounds.isMuteVanillaActive()
                    && MaceSounds.shouldMuteVanillaSound(sound)) {
                cir.setReturnValue(0.0F);
            }
        } catch (Throwable var4) {
        }
    }
}
