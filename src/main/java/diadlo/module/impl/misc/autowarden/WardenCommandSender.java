package diadlo.module.impl.misc.autowarden;
import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;

final class WardenCommandSender {
    private static volatile boolean enabled;
    static void setEnabled(boolean value) { enabled = value; }
    static void send(MinecraftClient client, String command) { send(client, command, () -> true, null); }
    static void send(MinecraftClient client, String command, BooleanSupplier valid, Runnable sent) {
        if (!enabled || client.player == null || client.getNetworkHandler() == null || (valid != null && !valid.getAsBoolean())) return;
        client.getNetworkHandler().sendChatCommand(command.startsWith("/") ? command.substring(1) : command);
        if (sent != null) sent.run();
    }
}
