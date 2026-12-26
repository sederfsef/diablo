package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import diadlo.event.EventInit;
import diadlo.event.player.AttackEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.utils.friends.FriendStorage;

@IModule(
        name = "NoFriendDamage",
        description = "Предотвращает урон по друзьям",
        category = Category.COMBAT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class NoFriendDamage extends Module {
    private static NoFriendDamage instance;

    public NoFriendDamage() {
        instance = this;
    }

    @EventInit
    public void onAttack(AttackEvent event) {
        if (this.enable
                && event.getTarget() instanceof PlayerEntity player
                && shouldCancelAttack(player)) {
            event.cancel();
        }
    }

    public boolean shouldBlockAttack(Entity entity) {
        return this.enable && entity instanceof PlayerEntity player
                ? FriendStorage.isFriend(player.getName().getString())
                : false;
    }

    public static boolean shouldCancelAttack(Entity entity) {
        return instance != null && instance.shouldBlockAttack(entity);
    }

    public static boolean isFriend(Entity entity) {
        return instance != null && instance.enable && entity instanceof PlayerEntity player
                ? FriendStorage.isFriend(player.getName().getString())
                : false;
    }

    public static NoFriendDamage getInstance() {
        return instance;
    }
}
