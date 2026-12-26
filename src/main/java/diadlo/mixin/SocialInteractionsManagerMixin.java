package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.SocialInteractionsManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
@Mixin(SocialInteractionsManager.class)
public abstract class SocialInteractionsManagerMixin {
    private static final ConcurrentHashMap<UUID, Boolean> CACHE = new ConcurrentHashMap<>(64);
    private static final Set<UUID> IN_FLIGHT = ConcurrentHashMap.newKeySet();
    private static final long TTL_MS = 300000L;
    private static volatile long cacheTs = 0L;
    private static final ThreadLocal<Boolean> IS_ASYNC = new ThreadLocal<>();

    @Inject(
            method = "isPlayerMuted(Ljava/util/UUID;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            expect = 0)
    private void diadlo$asyncIsPlayerMuted(UUID uuid, CallbackInfoReturnable<Boolean> cir) {
        if (!Boolean.TRUE.equals(IS_ASYNC.get())) {
            if (uuid == null) {
                cir.setReturnValue(false);
            } else {
                long now = System.currentTimeMillis();
                if (now - cacheTs > 300000L) {
                    CACHE.clear();
                    IN_FLIGHT.clear();
                    cacheTs = now;
                }

                Boolean cached = CACHE.get(uuid);
                if (cached != null) {
                    cir.setReturnValue(cached);
                } else {
                    if (IN_FLIGHT.add(uuid)) {
                        SocialInteractionsManager self = (SocialInteractionsManager) (Object) this;
                        Thread t =
                                new Thread(
                                        () -> {
                                            IS_ASYNC.set(Boolean.TRUE);

                                            try {
                                                boolean muted = self.isPlayerMuted(uuid);
                                                CACHE.put(uuid, muted);
                                                cacheTs = System.currentTimeMillis();
                                            } catch (Throwable var6x) {
                                                CACHE.put(uuid, false);
                                            } finally {
                                                IN_FLIGHT.remove(uuid);
                                                IS_ASYNC.remove();
                                            }
                                        },
                                        "diadlo-mute-check");
                        t.setDaemon(true);
                        t.start();
                    }

                    cir.setReturnValue(false);
                }
            }
        }
    }
}
