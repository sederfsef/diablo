package diadlo.utils.commands;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.utils.commands.impl.AutoContractCommand;
import diadlo.utils.commands.impl.BindCommand;
import diadlo.utils.commands.impl.BlockESPCommand;
import diadlo.utils.commands.impl.ConfigCommand;
import diadlo.utils.commands.impl.DumpItemCommand;
import diadlo.utils.commands.impl.FriendCommand;
import diadlo.utils.commands.impl.GpsCommand;
import diadlo.utils.commands.impl.HelpCommand;
import diadlo.utils.commands.impl.InventoryCommand;
import diadlo.utils.commands.impl.MacroCommand;
import diadlo.utils.commands.impl.NukerCommand;
import diadlo.utils.commands.impl.PrefixCommand;
import diadlo.utils.commands.impl.RctCommand;
import diadlo.utils.commands.impl.StaffCommand;
import diadlo.utils.commands.impl.WaypointCommand;

import java.util.concurrent.atomic.AtomicBoolean;

@Environment(EnvType.CLIENT)
public final class CommandBootstrap {
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    private CommandBootstrap() {}

    public static void initialize() {
        if (INITIALIZED.compareAndSet(false, true)) {
            CommandManager manager = CommandManager.getInstance();
            manager.register(AutoContractCommand.getInstance());
            manager.register(BindCommand.getInstance());
            manager.register(BlockESPCommand.getInstance());
            manager.register(ConfigCommand.getInstance());
            manager.register(FriendCommand.getInstance());
            manager.register(GpsCommand.getInstance());
            manager.register(HelpCommand.getInstance());
            manager.register(InventoryCommand.getInstance());
            manager.register(MacroCommand.getInstance());
            manager.register(NukerCommand.getInstance());
            manager.register(PrefixCommand.getInstance());
            manager.register(RctCommand.getInstance());
            manager.register(StaffCommand.getInstance());
            manager.register(WaypointCommand.getInstance());
            manager.register(DumpItemCommand.getInstance());
        }
    }
}
