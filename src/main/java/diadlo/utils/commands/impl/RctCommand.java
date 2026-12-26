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
public class RctCommand implements Command {
    private static final RctCommand INSTANCE = new RctCommand();

    public static RctCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "rct";
    }

    @Override
    public List<String> aliases() {
        return List.of("rct");
    }

    @Override
    public String usage() {
        return ".rct";
    }

    @Override
    public String description() {
        return "Переподключение к серверу";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        ChatUtil.addText(
                Text.literal("Команда RCT выполнена.")
                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
    }
}
