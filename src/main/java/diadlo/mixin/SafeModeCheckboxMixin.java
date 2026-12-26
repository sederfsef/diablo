package diadlo.mixin;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import diadlo.Diadlo;
import diadlo.module.impl.misc.SessionMode;

@Mixin(MultiplayerScreen.class)
public abstract class SafeModeCheckboxMixin extends Screen {
    @Unique private CheckboxWidget diadlo$safeMod;
    protected SafeModeCheckboxMixin() { super(Text.empty()); }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void diadlo$addSafeMod(CallbackInfo ci) {
        SessionMode mode = Diadlo.get == null || Diadlo.get.manager == null ? null : Diadlo.get.manager.get(SessionMode.class);
        diadlo$safeMod = CheckboxWidget.builder(Text.literal("safe mod"), textRenderer)
                .pos(Math.max(8, width - 110), 8).checked(mode != null && mode.enable)
                .tooltip(Tooltip.of(Text.literal("Общая сессия с обычным окном Minecraft")))
                .callback((checkbox, checked) -> {
                    SessionMode current = Diadlo.get.manager.get(SessionMode.class);
                    if (current != null) current.setState(checked);
                }).build();
        diadlo$safeMod.active = mode != null;
        addDrawableChild(diadlo$safeMod);
    }

    @Inject(method = "refreshWidgetPositions()V", at = @At("TAIL"))
    private void diadlo$positionSafeMod(CallbackInfo ci) {
        if (diadlo$safeMod != null) {
            diadlo$safeMod.setX(Math.max(8, width - diadlo$safeMod.getWidth() - 12));
            diadlo$safeMod.setY(8);
        }
    }
}
