package diadlo.mixin;

import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Vec3d;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityGravityMixin {
    private static final double STOP_EPSILON = 0.003;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void diadlo$stabilizeGroundItems(CallbackInfo ci) {
        ItemEntity item = (ItemEntity) (Object) this;
        if (item.getEntityWorld() != null && item.getEntityWorld().isClient()) {
            if (item.isOnGround()) {
                item.setNoGravity(true);
                Vec3d velocity = item.getVelocity();
                double vx = Math.abs(velocity.x) <= 0.003 ? 0.0 : velocity.x * 0.9;
                double vz = Math.abs(velocity.z) <= 0.003 ? 0.0 : velocity.z * 0.9;
                double vy =
                        !(velocity.y > 0.0) && !(Math.abs(velocity.y) <= 0.06)
                                ? velocity.y * 0.5
                                : 0.0;
                item.setVelocity(vx, vy, vz);
            } else if (item.hasNoGravity()) {
                item.setNoGravity(false);
            }
        }
    }
}
