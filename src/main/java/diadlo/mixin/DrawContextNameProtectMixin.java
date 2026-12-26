package diadlo.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import diadlo.module.impl.misc.NameProtect;

@Environment(EnvType.CLIENT)
@Mixin(DrawContext.class)
public class DrawContextNameProtectMixin {
    @ModifyVariable(
            method = "drawText(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;IIIZ)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private String diadlo$patchString(String text) {
        return this.diadlo$patch(text);
    }

    @ModifyVariable(
            method =
                    "drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private Text diadlo$patchText(Text text) {
        if (text != null && !diadlo$shouldBypassScreen() && !diadlo$shouldBypassText(text)) {
            NameProtect np = NameProtect.getInstance();
            return np != null && np.enable ? np.patchText(text) : text;
        } else {
            return text;
        }
    }

    private static boolean diadlo$shouldBypassScreen() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.currentScreen instanceof HandledScreen;
    }

    private static boolean diadlo$hasCustomFont(Text text) {
        if (text == null) {
            return false;
        } else if (text.getStyle() != null
                && text.getStyle().getFont() != null
                && !text.getStyle().getFont().equals(StyleSpriteSource.DEFAULT)) {
            return true;
        } else {
            for (Text sibling : text.getSiblings()) {
                if (diadlo$hasCustomFont(sibling)) {
                    return true;
                }
            }

            return false;
        }
    }

    private static boolean diadlo$shouldBypassText(Text text) {
        if (text == null) {
            return true;
        } else {
            return diadlo$hasCustomFont(text) ? true : diadlo$shouldBypass(text.getString());
        }
    }

    private String diadlo$patch(String text) {
        if (text != null
                && !text.isEmpty()
                && !diadlo$shouldBypassScreen()
                && !diadlo$shouldBypass(text)) {
            NameProtect np = NameProtect.getInstance();
            return np != null && np.enable ? np.patchIncomingText(text) : text;
        } else {
            return text;
        }
    }

    private static boolean diadlo$shouldBypass(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return true;
        } else if (trimmed.length() <= 4 && diadlo$isOverlayLike(trimmed)) {
            return true;
        } else if (diadlo$isNumericLike(trimmed)) {
            return true;
        } else {
            for (int i = 0; i < text.length(); i++) {
                char ch = text.charAt(i);
                if (ch >= '\ue000' && ch <= '\uf8ff'
                        || ch >= '\ufff0' && ch <= '\uffff'
                        || ch >= 9472 && ch <= 9599
                        || ch == 9731
                        || ch == 28450) {
                    return true;
                }
            }

            return false;
        }
    }

    private static boolean diadlo$isNumericLike(String text) {
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (!Character.isDigit(ch)
                    && !Character.isWhitespace(ch)
                    && ch != '+'
                    && ch != '-'
                    && ch != '.'
                    && ch != ','
                    && ch != ':'
                    && ch != '/'
                    && ch != '%'
                    && ch != '$'
                    && ch != 8381
                    && ch != 8364
                    && ch != 164) {
                return false;
            }
        }

        return true;
    }

    private static boolean diadlo$isOverlayLike(String text) {
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (!Character.isDigit(ch)
                    && !Character.isLetter(ch)
                    && ch != 'x'
                    && ch != 'X'
                    && ch != '/'
                    && ch != '.') {
                return false;
            }
        }

        return true;
    }
}
