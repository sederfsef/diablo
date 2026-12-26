package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.command.CommandSource;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.engine.util.ChatUtil;

@Command(a = "help")
public class HelpCommand extends BaseCommand {
    private static final HelpCommand.CommandHelp[] COMMANDS =
            new HelpCommand.CommandHelp[] {
                new HelpCommand.CommandHelp(
                        "config",
                        ".cfg",
                        "<save|load|list|remove|delete|dir|clear>",
                        "Управление конфигурациями клиента"),
                new HelpCommand.CommandHelp(
                        "point",
                        ".waypoint",
                        "<add|remove|clear|list>",
                        "Управление метками точек на карте"),
                new HelpCommand.CommandHelp(
                        "inventory", ".inv", "[никнейм]", "Просмотр и инспекция инвентаря игрока"),
                new HelpCommand.CommandHelp(
                        "friend", ".f", "<add|remove|clear|list>", "Управление списком друзей"),
                new HelpCommand.CommandHelp(
                        "bind",
                        ".b",
                        "<set|clear|list> [модуль] [клавиша]",
                        "Привязка клавиш к модулям"),
                new HelpCommand.CommandHelp(
                        "gps", "", "<x z | off | info>", "Навигация по координатам"),
                new HelpCommand.CommandHelp(
                        "staff", "", "<add|remove|clear|list>", "Управление списком стаффа"),
                new HelpCommand.CommandHelp(
                        "macro", ".m", "<add|remove|clear|list>", "Управление макросами клавиш"),
                new HelpCommand.CommandHelp(
                        "way", "", "[x y z | parse]", "Навигация Way и парсинг точек из чата"),
                new HelpCommand.CommandHelp(
                        "blockesp",
                        "",
                        "<add|remove|clear|list>",
                        "Подсветка выбранных блоков в мире"),
                new HelpCommand.CommandHelp(
                        "rct", "", "[номер]", "Быстрый реконнект к серверу/анархии"),
                new HelpCommand.CommandHelp(
                        "prefix", "", "<символ>", "Изменение префикса команд клиента"),
                new HelpCommand.CommandHelp(
                        "autocontract", ".act", "[никнейм]", "Управление ботом авто-контрактов"),
                new HelpCommand.CommandHelp("help", "", "", "Список доступных команд")
            };

    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(
                context -> {
                    ChatUtil.a(
                            Text.literal("══════ Список команд Diadlo ══════")
                                    .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));

                    for (HelpCommand.CommandHelp ch : COMMANDS) {
                        MutableText nameText =
                                Text.literal(" ." + ch.name)
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE));
                        if (!ch.aliases.isEmpty()) {
                            nameText.append(
                                    Text.literal(" (" + ch.aliases + ")")
                                            .setStyle(
                                                    Style.EMPTY.withFormatting(
                                                            Formatting.DARK_GRAY)));
                        }

                        if (!ch.usage.isEmpty()) {
                            nameText.append(
                                    Text.literal(" " + ch.usage)
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        }

                        nameText.append(
                                Text.literal(" - " + ch.desc)
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        ChatUtil.a(nameText);
                    }

                    ChatUtil.a(
                            Text.literal("═══════════════════════════════════")
                                    .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                    return 1;
                });
    }

    private record CommandHelp(String name, String aliases, String usage, String desc) {}
}
