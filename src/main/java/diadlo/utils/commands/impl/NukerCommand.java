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
public class NukerCommand implements Command {
    private static final NukerCommand INSTANCE = new NukerCommand();

    public static NukerCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "nuker";
    }

    @Override
    public List<String> aliases() {
        return List.of("nuker", "nuk");
    }

    @Override
    public String usage() {
        return ".nuker <add/remove/clear/list> [block]";
    }

    @Override
    public String description() {
        return "Управление списком блоков для Nuker";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            ChatUtil.addText(
                    Text.literal("Команда Nuker выполнена.")
                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
        } else {
            throw new CommandException("Использование: " + this.usage());
        }
    }
}
