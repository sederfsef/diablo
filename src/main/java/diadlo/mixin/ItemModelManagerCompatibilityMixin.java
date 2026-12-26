package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin(ItemModelManager.class)
public class ItemModelManagerCompatibilityMixin {
    @Unique
    public void method_65597(
            ItemRenderState renderState,
            ItemStack stack,
            ItemDisplayContext displayContext,
            boolean leftHand,
            LivingEntity entity) {
        ((ItemModelManager) (Object) this)
                .updateForLivingEntity(renderState, stack, displayContext, entity);
    }

    @Unique
    public void updateForLivingEntity(
            ItemRenderState renderState,
            ItemStack stack,
            ItemDisplayContext displayContext,
            boolean leftHand,
            LivingEntity entity) {
        ((ItemModelManager) (Object) this)
                .updateForLivingEntity(renderState, stack, displayContext, entity);
    }
}
