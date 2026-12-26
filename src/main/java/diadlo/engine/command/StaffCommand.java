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
import diadlo.utils.staff.StaffStorage;

import java.util.Set;

@Command(a = "staff")
public class StaffCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("add")
                                        .executes(
                                                context -> {
                                                    ChatUtil.a("Использование: .staff add <ник>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("ник")
                                        .executes(
                                                context2 -> {
                                                    String name = this.a(context2, "ник");
                                                    StaffStorage.addStaff(name);
                                                    ChatUtil.a(
                                                            "Игрок "
                                                                    + name
                                                                    + " добавлен в список стаффа!");
                                                    return 1;
                                                })));
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("remove")
                                        .executes(
                                                context3 -> {
                                                    ChatUtil.a(
                                                            "Использование: .staff remove <ник>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("ник")
                                        .suggests(this.suggestStaff())
                                        .executes(
                                                context4 -> {
                                                    String name = this.a(context4, "ник");
                                                    StaffStorage.removeStaff(name);
                                                    ChatUtil.a(
                                                            "Игрок "
                                                                    + name
                                                                    + " удален из списка стаффа!");
                                                    return 1;
                                                })));
        builder.then(
                this.a("clear")
                        .executes(
                                context5 -> {
                                    StaffStorage.clearStaff();
                                    ChatUtil.a("Список стаффа очищен.");
                                    return 1;
                                }));
        builder.then(
                this.a("list")
                        .executes(
                                context6 -> {
                                    Set<String> staff = StaffStorage.getStaff();
                                    if (staff.isEmpty()) {
                                        ChatUtil.a("Список стаффа пуст.");
                                        return 1;
                                    } else {
                                        ChatUtil.a("Список стаффа (" + staff.size() + "):");

                                        for (String s : staff) {
                                            MutableText staffText =
                                                    Text.literal("  ● " + s)
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.WHITE));
                                            String removeCmd = ".staff remove " + s;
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
                                                                                                                    + s
                                                                                                                    + " из стаффа")
                                                                                                    .setStyle(
                                                                                                            Style
                                                                                                                    .EMPTY
                                                                                                                    .withFormatting(
                                                                                                                            Formatting
                                                                                                                                    .RED)))));
                                            ChatUtil.a(
                                                    Text.empty()
                                                            .append(staffText)
                                                            .append(removeBtn));
                                        }

                                        return 1;
                                    }
                                }));
        builder.executes(
                context7 -> {
                    ChatUtil.a("Использование: .staff <add|remove|clear|list>");
                    return 1;
                });
    }

    private SuggestionProvider<CommandSource> suggestStaff() {
        return (context, builder) -> {
            StaffStorage.getStaff().forEach(builder::suggest);
            return builder.buildFuture();
        };
    }
}
