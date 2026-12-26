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

import diadlo.engine.util.ChatUtil;
import diadlo.utils.friends.FriendStorage;

import java.util.Set;

@Command(a = "friend", aliases = "f")
public class FriendCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("add")
                                        .executes(
                                                context -> {
                                                    ChatUtil.a("Использование: .friend add <ник>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("ник")
                                        .executes(
                                                context2 -> {
                                                    String name = this.a(context2, "ник");
                                                    if (FriendStorage.isFriend(name)) {
                                                        ChatUtil.a(
                                                                "Игрок "
                                                                        + name
                                                                        + " уже в списке друзей!");
                                                        return 1;
                                                    } else {
                                                        FriendStorage.addFriend(name);
                                                        ChatUtil.a(
                                                                "Игрок "
                                                                        + name
                                                                        + " успешно добавлен в"
                                                                        + " список друзей!");
                                                        return 1;
                                                    }
                                                })));
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("remove")
                                        .executes(
                                                context3 -> {
                                                    ChatUtil.a(
                                                            "Использование: .friend remove <ник>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("ник")
                                        .suggests(this.suggestFriends())
                                        .executes(
                                                context4 -> {
                                                    String name = this.a(context4, "ник");
                                                    if (!FriendStorage.isFriend(name)) {
                                                        ChatUtil.a(
                                                                "Игрок "
                                                                        + name
                                                                        + " не найден в списке"
                                                                        + " друзей.");
                                                        return 1;
                                                    } else {
                                                        FriendStorage.removeFriend(name);
                                                        ChatUtil.a(
                                                                "Игрок "
                                                                        + name
                                                                        + " успешно удален из"
                                                                        + " списка друзей!");
                                                        return 1;
                                                    }
                                                })));
        builder.then(
                this.a("clear")
                        .executes(
                                context5 -> {
                                    FriendStorage.clearFriends();
                                    ChatUtil.a("Список друзей очищен.");
                                    return 1;
                                }));
        builder.then(
                this.a("list")
                        .executes(
                                context6 -> {
                                    Set<String> friends = FriendStorage.getFriends();
                                    if (friends.isEmpty()) {
                                        ChatUtil.a("Список друзей пуст.");
                                        return 1;
                                    } else {
                                        ChatUtil.a("Список друзей (" + friends.size() + "):");

                                        for (String friend : friends) {
                                            MutableText friendText =
                                                    Text.literal("  ● " + friend)
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.WHITE));
                                            String removeCmd = ".friend remove " + friend;
                                            MutableText removeBtn =
                                                    Text.literal(" [Удалить]")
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
                                                                                                                + " "
                                                                                                                    + friend
                                                                                                                    + " из друзей")
                                                                                                    .setStyle(
                                                                                                            Style
                                                                                                                    .EMPTY
                                                                                                                    .withFormatting(
                                                                                                                            Formatting
                                                                                                                                    .RED)))));
                                            ChatUtil.a(
                                                    Text.empty()
                                                            .append(friendText)
                                                            .append(removeBtn));
                                        }

                                        return 1;
                                    }
                                }));
        builder.executes(
                context7 -> {
                    ChatUtil.a("Использование: .friend <add|remove|clear|list>");
                    return 1;
                });
    }

    private SuggestionProvider<CommandSource> suggestFriends() {
        return (context, builder) -> {
            FriendStorage.getFriends().forEach(builder::suggest);
            return builder.buildFuture();
        };
    }
}
