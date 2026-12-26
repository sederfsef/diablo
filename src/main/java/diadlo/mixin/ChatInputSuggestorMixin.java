package diadlo.mixin;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;

import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.screen.ChatInputSuggestor.SuggestionWindow;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.CommandSource;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.engine.command.CommandProcessor;
import diadlo.engine.core.Delta;

import java.util.concurrent.CompletableFuture;

@Mixin(ChatInputSuggestor.class)
public abstract class ChatInputSuggestorMixin {
    @Shadow @Final TextFieldWidget textField;
    @Shadow boolean completingSuggestions;
    @Shadow private ParseResults<CommandSource> parse;
    @Shadow private CompletableFuture<Suggestions> pendingSuggestions;
    @Shadow private SuggestionWindow window;

    @Shadow
    protected abstract void showCommandSuggestions();

    @Inject(
            method = "refresh()V",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lcom/mojang/brigadier/StringReader;canRead()Z",
                            remap = false),
            cancellable = true)
    public void onRefresh(CallbackInfo callbackInfo) {
        if (Delta.h() != null && Delta.h().d() != null && Delta.h().d().u() != null) {
            CommandProcessor commandProcessor = Delta.h().d().u();
            String text = this.textField.getText();
            if (text != null && text.startsWith(".")) {
                int prefixLen = 1;
                int cursor = this.textField.getCursor();
                StringReader reading = new StringReader(text);
                reading.setCursor(prefixLen);
                this.parse = commandProcessor.a().parse(reading, commandProcessor.h());
                if (cursor >= prefixLen && (this.window == null || !this.completingSuggestions)) {
                    this.pendingSuggestions =
                            commandProcessor.a().getCompletionSuggestions(this.parse, cursor);
                    this.pendingSuggestions.thenRun(
                            () -> {
                                if (this.pendingSuggestions != null
                                        && this.pendingSuggestions.isDone()) {
                                    this.showCommandSuggestions();
                                }
                            });
                }

                callbackInfo.cancel();
            }
        }
    }
}
