package diadlo.utils.commands.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.utils.commands.Command;
import diadlo.utils.commands.CommandContext;
import diadlo.utils.commands.CommandException;
import diadlo.utils.misc.ChatUtil;

import java.util.List;

@Environment(EnvType.CLIENT)
public class MacroCommand implements Command {
    private static final MacroCommand INSTANCE = new MacroCommand();

    public static MacroCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "macro";
    }

    @Override
    public List<String> aliases() {
        return List.of("macro", "mac", "macros");
    }

    @Override
    public String usage() {
        return ".macro <add/remove/clear/list> [name] [key] [command]";
    }

    @Override
    public String description() {
        return "Управление биндами макросов";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            String[] parts = input.trim().split("\\s+");
            String action = parts[0].toLowerCase();
            switch (action) {
                case "add":
                    {
                        if (parts.length < 4) {
                            throw new CommandException(
                                    "Использование: .macro add <name> <key> <command>");
                        }

                        String name = parts[1];
                        String key = parts[2];
                        StringBuilder cmd = new StringBuilder();

                        for (int i = 3; i < parts.length; i++) {
                            cmd.append(parts[i]).append(" ");
                        }

                        ChatUtil.addText(
                                Text.literal("Макрос '" + name + "' на клавишу " + key + " создан!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GREEN)));
                        break;
                    }
                case "remove":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .macro remove <name>");
                        }

                        String name = parts[1];
                        ChatUtil.addText(
                                Text.literal("Макрос '" + name + "' удален!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                case "clear":
                    {
                        ChatUtil.addText(
                                Text.literal("Все макросы удалены!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                case "list":
                    {
                        ChatUtil.addText(
                                Text.literal("Список макросов пуст!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                default:
                    {
                        throw new CommandException(
                                "Неизвестное действие: "
                                        + action
                                        + ". Допустимы: add, remove, clear, list");
                    }
            }
        } else {
            throw new CommandException("Использование: " + this.usage());
        }
    }
}
