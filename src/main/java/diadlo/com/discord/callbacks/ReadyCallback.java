package diadlo.com.discord.callbacks;

import com.sun.jna.Callback;

import diadlo.com.discord.DiscordUser;

public interface ReadyCallback extends Callback {
    void apply(DiscordUser var1);
}
