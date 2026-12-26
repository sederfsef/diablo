package diadlo.utils.commands;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;

import diadlo.engine.core.Delta;
import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.utils.commands.impl.PrefixCommand;

@Environment(EnvType.CLIENT)
public final class CommandHandler {
    private static final CommandHandler INSTANCE = new CommandHandler();
    private boolean initialized = false;

    private CommandHandler() {}

    public static CommandHandler getInstance() {
        return INSTANCE;
    }

    public void initialize() {
        if (!this.initialized) {
            this.initialized = true;
        }
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (event.isSend() && event.getPacket() instanceof ChatMessageC2SPacket packet) {
            String message = packet.chatMessage();
            if (message != null) {
                String prefix = PrefixCommand.prefix;
                if (prefix == null || prefix.isEmpty()) {
                    prefix = ".";
                }

                if (message.startsWith(".") || message.startsWith(prefix)) {
                    boolean handled = false;
                    if (Delta.h() != null && Delta.h().d() != null && Delta.h().d().u() != null) {
                        try {
                            handled = Delta.h().d().u().handleMessage(message);
                        } catch (Exception var7) {
                        }
                    }

                    if (!handled) {
                        handled = CommandManager.getInstance().handleMessage(message);
                    }

                    if (handled) {
                        event.cancel();
                    }
                }
            }
        }
    }
}
