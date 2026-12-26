package diadlo.module.impl.combat.nightix;

import diadlo.module.impl.combat.nightix.rotation.NeuroRotationService;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public final class NightixNeuroLifecycle {
    private static boolean initialized;

    public static synchronized void initialize() {
        if (initialized) return;
        initialized = true;
        ClientTickEvents.END_CLIENT_TICK.register(client -> NeuroRotationService.get().tick(client));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player == MinecraftClient.getInstance().player)
                NeuroRotationService.get().onAttack(entity);
            return ActionResult.PASS;
        });
    }
}
