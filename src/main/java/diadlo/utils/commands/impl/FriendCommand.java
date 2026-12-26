package diadlo.utils.commands.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.utils.commands.Command;
import diadlo.utils.commands.CommandContext;
import diadlo.utils.commands.CommandException;
import diadlo.utils.friends.FriendStorage;
import diadlo.utils.misc.ChatUtil;

import java.util.List;
import java.util.Set;

@Environment(EnvType.CLIENT)
public class FriendCommand implements Command {
    private static final FriendCommand INSTANCE = new FriendCommand();

    public static FriendCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "friend";
    }

    @Override
    public List<String> aliases() {
        return List.of("friend", "fr");
    }

    @Override
    public String usage() {
        return ".friend <add/remove/clear/list> [name]";
    }

    @Override
    public String description() {
        return "Управление списком друзей";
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
                            throw new CommandException("Использование: .friend add <name>");
                        }

                        String name = parts[1];
                        FriendStorage.addFriend(name);
                        ChatUtil.addText(Formatting.RESET + name + " Добавлен в список друзей!");
                        break;
                    }
                case "remove":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .friend remove <name>");
                        }

                        String name = parts[1];
                        FriendStorage.removeFriend(name);
                        ChatUtil.addText(Formatting.RESET + name + " Удален из списка друзей!");
                        break;
                    }
                case "clear":
                    {
                        FriendStorage.clearFriends();
                        ChatUtil.addText(
                                Text.literal("Список друзей очищен!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                case "list":
                    {
                        Set<String> friends = FriendStorage.getFriends();
                        if (friends.isEmpty()) {
                            ChatUtil.addText(
                                    Text.literal("Список друзей пуст!")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                            return;
                        }

                        ChatUtil.addText(
                                Text.literal("Список друзей:")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));

                        for (String friend : friends) {
                            MutableText line =
                                    Text.empty()
                                            .append(
                                                    Text.literal("● ")
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.GRAY)))
                                            .append(
                                                    Text.literal(friend)
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.WHITE)));
                            ChatUtil.addText(line);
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
