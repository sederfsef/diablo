package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.module.impl.misc.NameProtect;
import diadlo.utils.render.RenderUtil;

@Environment(EnvType.CLIENT)
@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {
    @Shadow protected TextFieldWidget chatField;

    protected ChatScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
    private void diadlo$renderDraggingOverlays(
            DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        RenderUtil.setCurrentDrawContext(context);
        NameProtect protect = NameProtect.getInstance();
        if (protect != null && protect.isCensorChatEnabled()) {
            TextFieldWidget field = this.chatField;
            if (field != null) {
                String text = field.getText();
                if (text != null && !text.isEmpty()) {
                    int censorStart = protect.getCensorStartIndex(text);
                    if (censorStart >= 0) {
                        int fieldX = 4;
                        int fieldY = this.height - 12;
                        int fieldRight = this.width - 4;
                        float startX = field.getCharacterX(censorStart);
                        float endX = field.getCharacterX(text.length());
                        if (endX > fieldRight) {
                            endX = fieldRight;
                        }

                        if (startX < fieldX) {
                            startX = fieldX;
                        }

                        if (!(endX <= startX)) {
                            int top = fieldY - 1;
                            int bottom = fieldY + 9;
                            context.createNewRootLayer();
                            context.fill(
                                    (int) startX, top, (int) Math.ceil(endX), bottom, -16777216);
                        }
                    }
                }
            }
        }
    }
}
