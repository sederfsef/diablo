package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.command.CommandSource;

import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.event.TickEvent;
import diadlo.engine.friend.FriendConstructor;
import diadlo.engine.util.ServerUtil;

@Command(a = "ccc")
public class CCCommand extends BaseCommand {
    private int c;

    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(
                context -> {
                    if (!ServerUtil.a.a() && !ServerUtil.d.a()) {
                        return 1;
                    } else {
                        StringBuilder name = new StringBuilder();

                        for (int i = 0; i < 3 + (int) (Math.random() * 3.0); i++) {
                            name.append(
                                    "абвгдежзийклмнопрстуфхцчшщъыьэюяАБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯabcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
                                            .charAt(
                                                    (int)
                                                            (Math.random()
                                                                    * "абвгдежзийклмнопрстуфхцчшщъыьэюяАБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯabcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
                                                                            .length())));
                        }

                        aM_.player.networkHandler.sendChatMessage("/clan create " + name);
                        this.c = aM_.player.age + 2;
                        return 1;
                    }
                });
    }

    @EventTarget
    public void a(TickEvent eventTick) {
        if (this.c >= aM_.player.age) {
            for (FriendConstructor constructor : Delta.h().d().e().e()) {
                PlayerListEntry entry =
                        aM_.player.networkHandler.getPlayerList().stream()
                                .filter(
                                        listEntry ->
                                                listEntry
                                                        .getProfile()
                                                        .name()
                                                        .equalsIgnoreCase(constructor.a()))
                                .findFirst()
                                .orElse(null);
                if (entry != null && !constructor.a().equals(aM_.getSession().getUsername())) {
                    aM_.player.networkHandler.sendChatMessage("/clan invite " + constructor.a());
                }
            }

            this.c = -3;
        }
    }
}
