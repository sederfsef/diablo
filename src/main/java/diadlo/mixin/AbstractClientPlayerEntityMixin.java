package diadlo.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.module.impl.misc.NameProtect;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {
    @Unique private String diadlo$cachedPlayerName;

    @Inject(
            method = "getSkin()Lnet/minecraft/entity/player/SkinTextures;",
            at = @At("RETURN"),
            cancellable = true)
    private void diadlo$injectCape(CallbackInfoReturnable<SkinTextures> cir) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) {
                return;
            }

            AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
            String playerName = self.getName().getString();
            if (this.diadlo$cachedPlayerName == null) {
                this.diadlo$cachedPlayerName = mc.player.getName().getString();
            }

            SkinTextures result = (SkinTextures) cir.getReturnValue();
            if (result == null) {
                return;
            }

            boolean changed = false;
            NameProtect np = NameProtect.getInstance();
            if (np != null && np.shouldForceDefaultSkins()) {
                SkinTextures def = DefaultSkinHelper.getSkinTextures(self.getUuid());
                if (def != null) {
                    result = def;
                    changed = true;
                }
            }

            if (changed) {
                cir.setReturnValue(result);
            }
        } catch (Throwable var9) {
        }
    }
}
