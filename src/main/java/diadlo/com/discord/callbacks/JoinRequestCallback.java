package diadlo.com.discord.callbacks;

import com.sun.jna.Callback;

import diadlo.com.discord.DiscordUser;

public interface JoinRequestCallback extends Callback {
    void apply(DiscordUser var1);
}
