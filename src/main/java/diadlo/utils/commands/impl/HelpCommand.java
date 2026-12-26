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
import diadlo.utils.commands.CommandManager;
import diadlo.utils.misc.ChatUtil;

import java.util.List;

@Environment(EnvType.CLIENT)
public class HelpCommand implements Command {
    private static final HelpCommand INSTANCE = new HelpCommand();

    public static HelpCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public List<String> aliases() {
        return List.of("help");
    }

    @Override
    public String usage() {
        return ".help";
    }

    @Override
    public String description() {
        return "Показывает список доступных команд клиента";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        List<CommandManager.RegisteredCommand> commands =
                CommandManager.getInstance().getRegisteredCommands();
        ChatUtil.addText(
                Text.literal("Доступные команды Diadlo:")
                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));

        for (CommandManager.RegisteredCommand reg : commands) {
            Command cmd = reg.command();
            MutableText line =
                    Text.empty()
                            .append(
                                    Text.literal("● .")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)))
                            .append(
                                    Text.literal(cmd.name())
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE)))
                            .append(
                                    Text.literal(" - " + cmd.description())
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
            ChatUtil.addText(line);
        }
    }
}
