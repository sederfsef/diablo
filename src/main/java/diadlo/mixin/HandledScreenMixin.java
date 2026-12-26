package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import diadlo.engine.core.EventManager;
import diadlo.engine.core.IEvent;
import diadlo.engine.event.ContainerEvent;
import diadlo.event.impl.HandledScreenEvent;
import diadlo.event.impl.SlotRenderContext;
import diadlo.module.impl.misc.ItemHelper;
import diadlo.module.impl.player.ItemScroller;

@Environment(EnvType.CLIENT)
@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin extends Screen {
    @Shadow protected Slot focusedSlot;
    @Shadow public int backgroundWidth;
    @Shadow public int backgroundHeight;
    @Shadow protected int x;
    @Shadow protected int y;

    protected HandledScreenMixin(Text title) {
        super(title);
    }

    @Shadow
    protected abstract Slot getSlotAt(double var1, double var3);

    @Shadow
    protected abstract void onMouseClick(Slot var1, int var2, int var3, SlotActionType var4);

    @Inject(method = "init()V", at = @At("HEAD"))
    private void onInit(CallbackInfo ci) {
        ItemScroller.setLastSlotId(-1);
    }

    @Inject(method = "drawForeground(Lnet/minecraft/client/gui/DrawContext;II)V", at = @At("HEAD"))
    private void onDrawForeground(DrawContext context, int mouseX, int mouseY, CallbackInfo ci) {
        ContainerEvent event =
                new ContainerEvent((HandledScreen<?>) (Object) this, this.getTitle());
        EventManager.a((IEvent) event);
        if (event.i() != null && event.i() != this.getTitle()) {
            ((ScreenAccessor) (Object) this).setTitle(event.i());
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"))
    private void onRenderHead(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        EventManager.a(
                (IEvent)
                        (new ContainerEvent(
                                (HandledScreen<?>) (Object) this,
                                context,
                                mouseX,
                                mouseY,
                                ContainerEvent.Phase.PRE)));
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("RETURN"))
    private void onRender(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        this.processItemScroller(this.focusedSlot);
        diadlo.event.EventManager.call(
                new HandledScreenEvent(
                        context,
                        this.focusedSlot,
                        this.backgroundWidth,
                        this.backgroundHeight,
                        this.x,
                        this.y));
        EventManager.a(
                (IEvent)
                        (new ContainerEvent(
                                (HandledScreen<?>) (Object) this,
                                context,
                                mouseX,
                                mouseY,
                                ContainerEvent.Phase.POST)));
    }

    @Inject(
            method = "drawMouseoverTooltip(Lnet/minecraft/client/gui/DrawContext;II)V",
            at = @At("HEAD"),
            cancellable = true)
    private void diadlo$onDrawMouseoverTooltip(
            DrawContext context, int x, int y, CallbackInfo ci) {
        SlotRenderContext event = new SlotRenderContext(context, this.focusedSlot, x, y);
        diadlo.event.EventManager.call(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(
            method =
                    "drawSlot(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/screen/slot/Slot;II)V",
            at = @At("HEAD"))
    private void onDrawSlot(
            DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (slot != null && slot.hasStack()) {
            ItemHelper helper = ItemHelper.getInstance();
            if (helper != null && helper.isEnable()) {
                helper.renderHighlight(context, slot.getStack(), slot.x, slot.y);
            }
        }
    }

    @Inject(method = "mouseDragged(Lnet/minecraft/client/gui/Click;DD)Z", at = @At("HEAD"))
    private void onMouseDragged(
            Click click, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
        Slot slot = this.getSlotAt(click.x(), click.y());
        if (slot == null) {
            slot = this.focusedSlot;
        }

        if (slot != null) {
            this.processItemScroller(slot);
        }
    }

    @Inject(method = "mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z", at = @At("RETURN"))
    private void onMouseClicked(Click click, boolean bl, CallbackInfoReturnable<Boolean> cir) {
        ItemScroller scroller = ItemScroller.getInstance();
        if (scroller != null && scroller.isEnable() && click.button() == 0) {
            Slot slot = this.getSlotAt(click.x(), click.y());
            if (slot == null) {
                slot = this.focusedSlot;
            }

            if (slot != null) {
                ItemScroller.setLastSlotId(slot.id);
            }
        }
    }

    private void processItemScroller(Slot slot) {
        HandledScreen<?> screen = (HandledScreen<?>) (Object) this;
        if (screen.getScreenHandler() == null
                || screen.getScreenHandler().getCursorStack().isEmpty()) {
            ItemScroller.handleSlotHover(
                    slot, s -> this.onMouseClick(s, s.id, 0, SlotActionType.QUICK_MOVE));
        }
    }
    @Inject(method = "mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z", at = @At("HEAD"), cancellable = true)
    private void diadlo$quickAuctionLot(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (diadlo.module.impl.misc.AuctionHelper.handleQuickLotClick(click.x(), click.y(), click.button())) cir.setReturnValue(true);
    }

}
