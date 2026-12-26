package diadlo.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import diadlo.engine.mixin.IItemCooldownManager;
import diadlo.engine.render.AnimationUtil;

@Mixin(targets = "net/minecraft/entity/player/ItemCooldownManager$Entry")
public class ItemCooldownManagerEntryMixin implements IItemCooldownManager {
    @Unique private final AnimationUtil animation = new AnimationUtil();

    @Override
    public AnimationUtil getAnimation() {
        return this.animation;
    }
}
