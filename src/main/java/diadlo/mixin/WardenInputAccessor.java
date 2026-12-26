package diadlo.mixin;
import net.minecraft.client.input.Input;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(Input.class)
public interface WardenInputAccessor {
    @Accessor("movementVector") void diadlo$setMovementVector(Vec2f value);
}
