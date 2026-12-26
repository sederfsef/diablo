package diadlo.engine.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.command.CommandSource;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import diadlo.engine.config.BaseProcessor;
import diadlo.engine.core.NativeMethodLookup;
import diadlo.engine.util.ChatUtil;

import java.util.ArrayList;
import java.util.List;

public class CommandProcessor extends BaseProcessor {
    private final List<BaseCommand> d = new ArrayList<>();
    private final WayCommand e = new WayCommand();
    private final GPSCommand f = new GPSCommand();
    private final LayoutCommand g = new LayoutCommand();
    private final RCTCommand h = new RCTCommand();
    private final BlockESPCommand i = new BlockESPCommand();
    private final String k = ".";
    private final CommandDispatcher<CommandSource> c =
            new CommandDispatcher(new CaseInsensitiveLiteral.a());
    private final ClientCommandSource j =
            new ClientCommandSource(
                    (ClientPlayNetworkHandler) null, MinecraftClient.getInstance(), perm -> true);

    @Override
    public void setup() {
        this.a(
                this.e,
                this.f,
                this.g,
                this.h,
                this.i,
                new MacrosCommand(),
                new FriendCommand(),
                new StaffCommand(),
                new WardenCommand(),
                new ConfigCommand(),
                new BindCommand(),
                new WaypointCommand(),
                new InventoryCommand(),
                new NukerCommand(),
                new PrefixCommand(),
                new AutoContractCommand(),
                new HelpCommand(),
                new VClipCommand(),
                new HClipCommand(),
                new CCCommand());
    }

    public CommandDispatcher<CommandSource> a() {
        return this.c;
    }

    public List<BaseCommand> b() {
        return this.d;
    }

    public WayCommand c() {
        return this.e;
    }

    public GPSCommand d() {
        return this.f;
    }

    public LayoutCommand e() {
        return this.g;
    }

    public RCTCommand f() {
        return this.h;
    }

    public BlockESPCommand g() {
        return this.i;
    }

    public ClientCommandSource h() {
        return this.j;
    }

    public String i() {
        return ".";
    }

    @Override
    public void unSetup() {}

    public void a(BaseCommand... commands) {
        for (BaseCommand command : commands) {
            this.d.add(command);
            command.a(this.c);
        }
    }

    public boolean isClientCommand(String commandName) {
        if (commandName != null && !commandName.trim().isEmpty()) {
            String name = commandName.trim().toLowerCase();
            String p = diadlo.utils.commands.impl.PrefixCommand.prefix;
            if (p != null && !p.isEmpty() && name.startsWith(p)) {
                name = name.substring(p.length());
            } else if (name.startsWith(".")) {
                name = name.substring(1);
            }

            for (CommandNode<CommandSource> node : this.c.getRoot().getChildren()) {
                if (node.getName().equalsIgnoreCase(name)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public void a(String message, CallbackInfo ci) {
        if (this.handleMessage(message)) {
            ci.cancel();
        }
    }

    public boolean handleMessage(String message) {
        if (message == null) {
            return false;
        } else {
            String p = diadlo.utils.commands.impl.PrefixCommand.prefix;
            if (p == null || p.isEmpty()) {
                p = ".";
            }

            if (!message.startsWith(p) && !message.startsWith(".")) {
                return false;
            } else {
                String cmd;
                if (message.startsWith(p)) {
                    cmd = message.substring(p.length()).trim();
                } else {
                    cmd = message.substring(1).trim();
                }

                if (cmd.isEmpty()) {
                    return false;
                } else {
                    try {
                        ParseResults<CommandSource> results = this.c.parse(cmd, this.j);

                        for (ParsedCommandNode<CommandSource> parsed :
                                results.getContext().getNodes()) {
                            if (parsed.getNode()
                                    instanceof LiteralCommandNode<CommandSource> literal) {
                                int typedLength = parsed.getRange().getLength();
                                if (typedLength != literal.getLiteral().length()) {
                                    return false;
                                }
                            }
                        }

                        this.c.execute(results);
                        return true;
                    } catch (CommandSyntaxException var9) {
                        ChatUtil.a(
                                "&cНеизвестная команда или неверный синтаксис: &7"
                                        + var9.getMessage());
                        return true;
                    } catch (RuntimeException var10) {
                        ChatUtil.a("&cОшибка выполнения команды: &7" + var10.getMessage());
                        return true;
                    }
                }
            }
        }
    }

    public static <T> RequiredArgumentBuilder<CommandSource, T> a(
            String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    static {
        NativeMethodLookup.lookup(CommandProcessor.class, 22);
    }
}
