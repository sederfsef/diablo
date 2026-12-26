package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.command.CommandSource;
import net.minecraft.text.ClickEvent.RunCommand;
import net.minecraft.text.HoverEvent.ShowText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import org.lwjgl.glfw.GLFW;

import diadlo.engine.util.ChatUtil;
import diadlo.utils.macro.MacroManager;

import java.util.Map;
import java.util.Map.Entry;

@Command(a = "macro", aliases = "m")
public class MacrosCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("add")
                                        .executes(
                                                context -> {
                                                    ChatUtil.a(
                                                            "Использование: .macro add <клавиша>"
                                                                + " <команда/сообщение>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("клавиша")
                                        .then(
                                                this.c("команда")
                                                        .executes(
                                                                context2 -> {
                                                                    String keyStr =
                                                                            this.a(
                                                                                    context2,
                                                                                    "клавиша");
                                                                    String cmd =
                                                                            this.a(
                                                                                    context2,
                                                                                    "команда");
                                                                    if (MacroManager.getInstance()
                                                                            .add(keyStr, cmd)) {
                                                                        ChatUtil.a(
                                                                                "Макрос для клавиши"
                                                                                    + " "
                                                                                        + keyStr
                                                                                                .toUpperCase()
                                                                                        + " успешно"
                                                                                        + " добавлен!");
                                                                    } else {
                                                                        ChatUtil.a(
                                                                                "Ошибка добавления"
                                                                                    + " макроса."
                                                                                    + " Проверьте"
                                                                                    + " название"
                                                                                    + " клавиши.");
                                                                    }

                                                                    return 1;
                                                                }))));
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("remove")
                                        .executes(
                                                context3 -> {
                                                    ChatUtil.a(
                                                            "Использование: .macro remove"
                                                                + " <клавиша>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("клавиша")
                                        .suggests(this.suggestMacroKeys())
                                        .executes(
                                                context4 -> {
                                                    String keyStr = this.a(context4, "клавиша");
                                                    if (MacroManager.getInstance().remove(keyStr)) {
                                                        ChatUtil.a(
                                                                "Макрос для клавиши "
                                                                        + keyStr.toUpperCase()
                                                                        + " удален!");
                                                    } else {
                                                        ChatUtil.a(
                                                                "Макрос для клавиши "
                                                                        + keyStr.toUpperCase()
                                                                        + " не найден.");
                                                    }

                                                    return 1;
                                                })));
        builder.then(
                this.a("clear")
                        .executes(
                                context5 -> {
                                    MacroManager.getInstance().clear();
                                    ChatUtil.a("Все макросы очищены.");
                                    return 1;
                                }));
        builder.then(
                this.a("list")
                        .executes(
                                context6 -> {
                                    Map<Integer, String> macros =
                                            MacroManager.getInstance().getMacros();
                                    if (macros != null && !macros.isEmpty()) {
                                        ChatUtil.a("Список макросов (" + macros.size() + "):");

                                        for (Entry<Integer, String> entry : macros.entrySet()) {
                                            String keyName = GLFW.glfwGetKeyName(entry.getKey(), 0);
                                            if (keyName == null) {
                                                keyName = "KEY_" + entry.getKey();
                                            }

                                            keyName = keyName.toUpperCase();
                                            MutableText line =
                                                    Text.literal(
                                                                    "  ● ["
                                                                            + keyName
                                                                            + "] -> \""
                                                                            + entry.getValue()
                                                                            + "\" ")
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.WHITE));
                                            String removeCmd = ".macro remove " + keyName;
                                            MutableText removeBtn =
                                                    Text.literal("[Удалить]")
                                                            .setStyle(
                                                                    Style.EMPTY
                                                                            .withFormatting(
                                                                                    Formatting.RED)
                                                                            .withClickEvent(
                                                                                    new RunCommand(
                                                                                            removeCmd))
                                                                            .withHoverEvent(
                                                                                    new ShowText(
                                                                                            Text
                                                                                                    .literal(
                                                                                                            "Удалить"
                                                                                                                + " макрос"
                                                                                                                + " для "
                                                                                                                    + keyName)
                                                                                                    .setStyle(
                                                                                                            Style
                                                                                                                    .EMPTY
                                                                                                                    .withFormatting(
                                                                                                                            Formatting
                                                                                                                                    .RED)))));
                                            ChatUtil.a(Text.empty().append(line).append(removeBtn));
                                        }

                                        return 1;
                                    } else {
                                        ChatUtil.a("Список макросов пуст.");
                                        return 1;
                                    }
                                }));
        builder.executes(
                context7 -> {
                    ChatUtil.a("Использование: .macro <add|remove|clear|list>");
                    return 1;
                });
    }

    private SuggestionProvider<CommandSource> suggestMacroKeys() {
        return (context, builder) -> {
            Map<Integer, String> macros = MacroManager.getInstance().getMacros();
            if (macros != null) {
                for (int key : macros.keySet()) {
                    String name = GLFW.glfwGetKeyName(key, 0);
                    if (name != null) {
                        builder.suggest(name.toUpperCase());
                    }
                }
            }

            return builder.buildFuture();
        };
    }
}
