package diadlo.com.discord;

import com.sun.jna.Structure;

import diadlo.com.discord.callbacks.DisconnectedCallback;
import diadlo.com.discord.callbacks.ErroredCallback;
import diadlo.com.discord.callbacks.JoinGameCallback;
import diadlo.com.discord.callbacks.JoinRequestCallback;
import diadlo.com.discord.callbacks.ReadyCallback;
import diadlo.com.discord.callbacks.SpectateGameCallback;

import java.util.Arrays;
import java.util.List;

public class DiscordEventHandlers extends Structure {
    public DisconnectedCallback disconnected;
    public JoinRequestCallback joinRequest;
    public SpectateGameCallback spectateGame;
    public ReadyCallback ready;
    public ErroredCallback errored;
    public JoinGameCallback joinGame;

    protected List<String> getFieldOrder() {
        return Arrays.asList(
                "ready", "disconnected", "errored", "joinGame", "spectateGame", "joinRequest");
    }

    public static class Builder {
        private final DiscordEventHandlers handlers = new DiscordEventHandlers();

        public DiscordEventHandlers build() {
            return this.handlers;
        }

        public DiscordEventHandlers.Builder disconnected(DisconnectedCallback var1) {
            this.handlers.disconnected = var1;
            return this;
        }

        public DiscordEventHandlers.Builder errored(ErroredCallback var1) {
            this.handlers.errored = var1;
            return this;
        }

        public DiscordEventHandlers.Builder ready(ReadyCallback var1) {
            this.handlers.ready = var1;
            return this;
        }

        public DiscordEventHandlers.Builder joinRequest(JoinRequestCallback var1) {
            this.handlers.joinRequest = var1;
            return this;
        }

        public DiscordEventHandlers.Builder joinGame(JoinGameCallback var1) {
            this.handlers.joinGame = var1;
            return this;
        }

        public DiscordEventHandlers.Builder spectateGame(SpectateGameCallback var1) {
            this.handlers.spectateGame = var1;
            return this;
        }
    }
}
