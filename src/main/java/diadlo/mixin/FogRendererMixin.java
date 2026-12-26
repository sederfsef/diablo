package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.world.ClientWorld;

import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.module.impl.visuals.Ambience;

@Environment(EnvType.CLIENT)
@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Inject(
            method =
                    "getFogColor(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/world/ClientWorld;IF)Lorg/joml/Vector4f;",
            at = @At("RETURN"),
            cancellable = true)
    private static void onGetFogColor(
            Camera camera,
            float tickProgress,
            ClientWorld world,
            int viewDistance,
            float skyDarkness,
            CallbackInfoReturnable<Vector4f> cir) {
        diadlo.module.impl.visuals.Fog custom = diadlo.module.impl.visuals.Fog.active();
        if (custom != null && camera.getSubmersionType() == net.minecraft.block.enums.CameraSubmersionType.NONE) {
            int rgb = custom.color.getRGB();
            cir.setReturnValue(new Vector4f((rgb >> 16 & 255)/255F,(rgb >> 8 & 255)/255F,(rgb & 255)/255F,1));
            return;
        }
        Ambience ambience = Ambience.getInstance();
        if (ambience != null && Ambience.isEnabled() && ambience.shouldOverrideFog()) {
            int color = ambience.getFogColorValue();
            float r = (color >> 16 & 0xFF) / 255.0F;
            float g = (color >> 8 & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            cir.setReturnValue(new Vector4f(r, g, b, 1.0F));
        }
    }

    @ModifyVariable(
            method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"),
            ordinal = 2,
            argsOnly = true,
            require = 0)
    private float diadlo$fogStart(float renderDistanceStart) {
        diadlo.module.impl.visuals.Fog custom = diadlo.module.impl.visuals.Fog.active();
        if (custom != null && MinecraftClient.getInstance().world != null
                && MinecraftClient.getInstance().gameRenderer.getCamera().getSubmersionType()
                    == net.minecraft.block.enums.CameraSubmersionType.NONE) return custom.startDistance();
        Ambience amb = Ambience.getInstance();
        if (amb != null && Ambience.isEnabled()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null
                    || client.gameRenderer == null
                    || client.world == null
                    || client.player == null) {
                return renderDistanceStart;
            } else if (amb.isFogClearMode()) {
                return 1.0E7F;
            } else if (amb.isFogOverrideMode()) {
                float viewDistance = client.gameRenderer.getFarPlaneDistance();
                float fogEnd = viewDistance * amb.getFogEndMultiplier();
                return fogEnd * amb.getFogStartMultiplier();
            } else {
                return renderDistanceStart;
            }
        } else {
            return renderDistanceStart;
        }
    }

    @ModifyVariable(
            method = "applyFog(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V",
            at = @At("HEAD"),
            ordinal = 3,
            argsOnly = true,
            require = 0)
    private float diadlo$fogEnd(float renderDistanceEnd) {
        diadlo.module.impl.visuals.Fog custom = diadlo.module.impl.visuals.Fog.active();
        if (custom != null && MinecraftClient.getInstance().world != null
                && MinecraftClient.getInstance().gameRenderer.getCamera().getSubmersionType()
                    == net.minecraft.block.enums.CameraSubmersionType.NONE) return custom.endDistance();
        Ambience amb = Ambience.getInstance();
        if (amb != null && Ambience.isEnabled()) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null
                    || client.gameRenderer == null
                    || client.world == null
                    || client.player == null) {
                return renderDistanceEnd;
            } else if (amb.isFogClearMode()) {
                return 1.0000001E7F;
            } else if (amb.isFogOverrideMode()) {
                float viewDistance = client.gameRenderer.getFarPlaneDistance();
                return viewDistance * amb.getFogEndMultiplier();
            } else {
                return renderDistanceEnd;
            }
        } else {
            return renderDistanceEnd;
        }
    }
}
