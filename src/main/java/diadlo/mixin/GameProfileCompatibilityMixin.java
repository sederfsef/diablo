package diadlo.mixin;

import com.mojang.authlib.GameProfile;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.UUID;

@Mixin(value = GameProfile.class, remap = false)
public class GameProfileCompatibilityMixin {
    @Unique
    public UUID getId() {
        return ((GameProfile) (Object) this).id();
    }

    @Unique
    public String getName() {
        return ((GameProfile) (Object) this).name();
    }
}
