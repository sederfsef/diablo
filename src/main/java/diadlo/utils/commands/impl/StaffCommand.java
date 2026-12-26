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
import diadlo.utils.staff.StaffStorage;

import java.util.List;
import java.util.Set;

@Environment(EnvType.CLIENT)
public class StaffCommand implements Command {
    private static final StaffCommand INSTANCE = new StaffCommand();

    public static StaffCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "staff";
    }

    @Override
    public List<String> aliases() {
        return List.of("staff");
    }

    @Override
    public String usage() {
        return ".staff <add/remove/clear/list> [name]";
    }

    @Override
    public String description() {
        return "Управление списком стаффа/модераторов";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            String[] parts = input.trim().split("\\s+");
            String action = parts[0].toLowerCase();
            switch (action) {
                case "add":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .staff add <name>");
                        }

                        String name = parts[1];
                        StaffStorage.addStaff(name);
                        ChatUtil.addText(
                                Text.literal(name + " Добавлен в список стаффа!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GREEN)));
                        break;
                    }
                case "remove":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .staff remove <name>");
                        }

                        String name = parts[1];
                        StaffStorage.removeStaff(name);
                        ChatUtil.addText(
                                Text.literal(name + " Удален из списка стаффа!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                case "clear":
                    {
                        StaffStorage.clearStaff();
                        ChatUtil.addText(
                                Text.literal("Список стаффа очищен!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                case "list":
                    {
                        Set<String> staffList = StaffStorage.getStaff();
                        if (staffList.isEmpty()) {
                            ChatUtil.addText(
                                    Text.literal("Список стаффа пуст!")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                            return;
                        }

                        ChatUtil.addText(
                                Text.literal("Список стаффа:")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));

                        for (String staff : staffList) {
                            ChatUtil.addText(
                                    Text.literal("● " + staff)
                                            .setStyle(
                                                    Style.EMPTY.withFormatting(Formatting.WHITE)));
                        }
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
