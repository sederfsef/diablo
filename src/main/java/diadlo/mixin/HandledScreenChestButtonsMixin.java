package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.utils.inventory.ContainerTransfer;

@Environment(EnvType.CLIENT)
@Mixin(HandledScreen.class)
public abstract class HandledScreenChestButtonsMixin extends Screen {
    @Shadow protected int x;
    @Shadow protected int y;
    @Shadow protected int backgroundWidth;
    @Shadow protected int backgroundHeight;
    @Unique private ButtonWidget diadlo$storeButton;
    @Unique private ButtonWidget diadlo$takeButton;
    @Unique private ButtonWidget diadlo$dropButton;

    private HandledScreenChestButtonsMixin(Text title) {
        super(title);
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void diadlo$addTransferButtons(CallbackInfo ci) {
        if ((Object) this instanceof GenericContainerScreen
                || (Object) this instanceof ShulkerBoxScreen) {
            int buttonX = this.x + this.backgroundWidth + 4;
            int buttonY = this.y + 3;
            this.diadlo$storeButton =
                    ButtonWidget.builder(
                                    Text.literal("Сложить"), button -> ContainerTransfer.storeAll())
                            .dimensions(buttonX, buttonY, 85, 20)
                            .build();
            this.diadlo$takeButton =
                    ButtonWidget.builder(
                                    Text.literal("Взять"), button -> ContainerTransfer.takeAll())
                            .dimensions(buttonX, buttonY + 26, 85, 20)
                            .build();
            this.diadlo$dropButton =
                    ButtonWidget.builder(
                                    Text.literal("Выбросить все"),
                                    button -> ContainerTransfer.dropAll())
                            .dimensions(buttonX, buttonY + 52, 85, 20)
                            .build();
            this.addDrawableChild(this.diadlo$storeButton);
            this.addDrawableChild(this.diadlo$takeButton);
            this.addDrawableChild(this.diadlo$dropButton);
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"))
    private void diadlo$updateTransferButtons(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (this.diadlo$storeButton != null) {
            boolean blocked = ContainerTransfer.isBlockedContainer();
            boolean hasContainerItems = !blocked && ContainerTransfer.hasContainerItems();
            boolean hasPlayerItems = !blocked && ContainerTransfer.hasPlayerItems();
            this.diadlo$storeButton.visible = !blocked;
            this.diadlo$takeButton.visible = !blocked;
            this.diadlo$dropButton.visible = !blocked;
            this.diadlo$storeButton.active = hasPlayerItems;
            this.diadlo$takeButton.active = hasContainerItems;
            this.diadlo$dropButton.active = hasContainerItems;
        }
    }
}
