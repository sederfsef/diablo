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
public class AutoContractCommand implements Command {
    private static final AutoContractCommand INSTANCE = new AutoContractCommand();

    public static AutoContractCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "autocontract";
    }

    @Override
    public List<String> aliases() {
        return List.of("autocontract", "act");
    }

    @Override
    public String usage() {
        return ".act <add/remove/clear/list> [contract]";
    }

    @Override
    public String description() {
        return "Управление списком авто-контрактов";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            ChatUtil.addText(
                    Text.literal("Команда AutoContract выполнена.")
                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
        } else {
            throw new CommandException("Использование: " + this.usage());
        }
    }
}
