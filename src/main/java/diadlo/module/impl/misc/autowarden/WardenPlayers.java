package diadlo.module.impl.misc.autowarden;

import diadlo.utils.friends.FriendStorage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

final class WardenPlayers {
    private WardenPlayers() {}

    static boolean hasNearbyOtherPlayer(MinecraftClient client, Vec3d position) {
        if (client == null || client.world == null || client.player == null || position == null) return false;
        for (var player : client.world.getPlayers()) {
            if (player != client.player && player.isAlive() && !player.isSpectator()
                    && !FriendStorage.isFriend(player.getName().getString())
                    && player.squaredDistanceTo(position) <= 100) return true;
        }
        return false;
    }
}
