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
public class PrefixCommand implements Command {
    private static final PrefixCommand INSTANCE = new PrefixCommand();
    public static String prefix = ".";

    public static PrefixCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "prefix";
    }

    @Override
    public List<String> aliases() {
        return List.of("prefix");
    }

    @Override
    public String usage() {
        return ".prefix <char>";
    }

    @Override
    public String description() {
        return "Изменение префикса команд клиента";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            String newPrefix = input.trim();
            prefix = newPrefix;
            ChatUtil.addText(
                    Text.literal("Префикс команд изменен на: " + newPrefix)
                            .setStyle(Style.EMPTY.withFormatting(Formatting.GREEN)));
        } else {
            ChatUtil.addText(
                    Text.literal("Текущий префикс команд: " + prefix)
                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
        }
    }
}
