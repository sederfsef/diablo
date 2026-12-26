package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.network.packet.s2c.play.BossBarS2CPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.Diadlo;
import diadlo.module.impl.visuals.NoRender;

import java.util.Map;
import java.util.UUID;

@Environment(EnvType.CLIENT)
@Mixin(BossBarHud.class)
public class BossBarHudMixin {
    @Shadow private Map<UUID, BossBar> bossBars;

    @Inject(
            method = "render(Lnet/minecraft/client/gui/DrawContext;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void onRender(CallbackInfo ci) {
        if (Diadlo.get.manager.get(NoRender.class).enable
                && NoRender.elements.get("Линия босса")) {
            ci.cancel();
        }
    }

    @Inject(
            method = "handlePacket(Lnet/minecraft/network/packet/s2c/play/BossBarS2CPacket;)V",
            at = @At("HEAD"))
    private void onHandlePacket(BossBarS2CPacket packet, CallbackInfo ci) {
        BossBarS2CPacketAccessor accessor = (BossBarS2CPacketAccessor) packet;
        UUID id = accessor.getUuid();
        if (id != null && !this.bossBars.containsKey(id) && !this.bossBars.isEmpty()) {
            BossBar existing = this.bossBars.values().iterator().next();
            this.bossBars.put(id, existing);
        }
    }
}
