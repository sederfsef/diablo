package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.module.impl.misc.NameProtect;

@Environment(EnvType.CLIENT)
@Mixin(ChatHud.class)
public class ChatHudMixin {
    @Inject(
            method =
                    "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$ensureOnRenderThread(
            Text message,
            MessageSignatureData signatureData,
            MessageIndicator indicator,
            CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && !client.isOnThread()) {
            client.execute(
                    () -> ((ChatHud) (Object) this).addMessage(message, signatureData, indicator));
            ci.cancel();
        }
    }

    @ModifyVariable(
            method =
                    "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private Text diadlo$patchChatMessage(Text message) {
        NameProtect np = NameProtect.getInstance();
        return np != null && np.enable && message != null ? np.patchText(message) : message;
    }
    @org.spongepowered.asm.mixin.Unique private long diadlo$lastMessage;
    @org.spongepowered.asm.mixin.Unique private boolean diadlo$chatMatrix;
    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At("RETURN"))
    private void diadlo$rememberMessage(Text message, MessageSignatureData signature, MessageIndicator indicator, CallbackInfo ci) {
        diadlo$lastMessage = System.nanoTime();
    }
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V", at = @At("HEAD"))
    private void diadlo$chatAnimation(net.minecraft.client.gui.DrawContext context, net.minecraft.client.font.TextRenderer textRenderer,
            int tick, int mouseX, int mouseY, boolean focused, boolean extra, CallbackInfo ci) {
        var animations = diadlo.module.impl.visuals.Animations.getInstance();
        diadlo$chatMatrix = animations != null && animations.enable && animations.mode.get("Чат");
        if (diadlo$chatMatrix) {
            context.getMatrices().pushMatrix();
            double age = (System.nanoTime() - diadlo$lastMessage) / 1e6;
            context.getMatrices().translate((float)(-10 * Math.exp(-age / 65.0)), 0);
        }
    }
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V", at = @At("RETURN"))
    private void diadlo$finishChatAnimation(net.minecraft.client.gui.DrawContext context, net.minecraft.client.font.TextRenderer textRenderer,
            int tick, int mouseX, int mouseY, boolean focused, boolean extra, CallbackInfo ci) {
        if (diadlo$chatMatrix) { context.getMatrices().popMatrix(); diadlo$chatMatrix = false; }
    }

}
