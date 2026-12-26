package diadlo.utils.commands.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.impl.misc.ItemDumper;
import diadlo.utils.commands.Command;
import diadlo.utils.commands.CommandContext;
import diadlo.utils.commands.CommandException;

import java.util.List;

@Environment(EnvType.CLIENT)
public class DumpItemCommand implements Command {
    private static final DumpItemCommand INSTANCE = new DumpItemCommand();

    public static DumpItemCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "copyitem";
    }

    @Override
    public List<String> aliases() {
        return List.of("copyitem", "dumpitem", "dump", "nbt");
    }

    @Override
    public String usage() {
        return ".copyitem (копирует NBT и иконку предмета из руки или инвентаря)";
    }

    @Override
    public String description() {
        return "Копирует NBT и иконку предмета в буфер обмена и файл";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        ItemDumper.dumpCurrentItem();
    }
}
