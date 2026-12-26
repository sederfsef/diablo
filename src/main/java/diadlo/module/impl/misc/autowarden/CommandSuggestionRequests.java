package diadlo.module.impl.misc.autowarden;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
final class CommandSuggestionRequests {
    private static final AtomicInteger NEXT = new AtomicInteger(Integer.MIN_VALUE);
    static int sendWithId(ClientPlayNetworkHandler connection, String command) {
        int id = NEXT.getAndUpdate(value -> value == -1 ? Integer.MIN_VALUE : value + 1);
        connection.sendPacket(new RequestCommandCompletionsC2SPacket(id, "/" + command));
        return id;
    }
}
