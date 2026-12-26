package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.engine.core.EventManager;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.TooltipEvent;
import diadlo.module.impl.misc.AuctionHelper;
import diadlo.module.impl.misc.ItemHelper;

import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin(Screen.class)
public abstract class ScreenTooltipMixin {
    @Inject(
            method =
                    "getTooltipFromItem(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN"))
    private static void onGetTooltip(
            MinecraftClient client, ItemStack stack, CallbackInfoReturnable<List<Text>> cir) {
        AuctionHelper.appendPerUnitTooltip(stack, (List<Text>) cir.getReturnValue());
        ItemHelper.appendNbtTooltip(stack, (List<Text>) cir.getReturnValue());
        if (cir.getReturnValue() != null) {
            EventManager.a((IEvent) (new TooltipEvent(stack, (List<Text>) cir.getReturnValue())));
        }
    }
}
