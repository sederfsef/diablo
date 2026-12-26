package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.network.ServerInfo;

import diadlo.com.discord.DiscordEventHandlers;
import diadlo.com.discord.DiscordNativeLoader;
import diadlo.com.discord.DiscordRPC;
import diadlo.com.discord.DiscordRichPresence;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;

@IModule(
        name = "DiscordRPC",
        description = "Активность в дискорде",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public class DiscordRCP extends Module {
    private DiscordRPC rpc;
    private DiscordEventHandlers handlers;
    private final DiscordRichPresence presence = new DiscordRichPresence();
    private volatile boolean started = false;
    private volatile boolean ready = false;
    private volatile boolean shutdown = false;
    private Thread thread;
    private volatile DiscordRCP.ClientState currentState = DiscordRCP.ClientState.LOADING;
    private volatile long stateChangedAt = System.currentTimeMillis() / 1000L;
    private static final String LARGE_IMAGE_URL = "https://files.catbox.moe/630awh.jpg";
    private static final String LARGE_IMAGE_TOOLTIP = "Diadlo client 1.21.11";
    private static final String SMALL_IMAGE_URL = "";
    private static final String SMALL_IMAGE_TOOLTIP = "Diadlo client";

    public DiscordRCP() {
        this.enable = true;
        this.defaultEnabled = true;
        Thread initThread =
                new Thread(
                        () -> {
                            try {
                                Thread.sleep(1500L);
                            } catch (InterruptedException var2) {
                            }

                            if (this.enable) {
                                this.startRpc();
                            }
                        },
                        "TH-RPC-Init");
        initThread.setDaemon(true);
        initThread.start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::onShutdownEvent, "TH-RPC-Shutdown"));
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.startRpc();
    }

    public synchronized void startRpc() {
        if (!this.started) {
            try {
                DiscordNativeLoader.ensureLoaded();
                this.rpc = DiscordRPC.INSTANCE;
            } catch (Throwable var2) {
                this.started = false;
                System.out.println(
                        "[DiscordRPC] не удалось загрузить нативную библиотеку Discord RPC: "
                                + var2.getClass().getSimpleName()
                                + " "
                                + (var2.getMessage() == null ? "" : var2.getMessage()));
                var2.printStackTrace();
                return;
            }

            this.started = true;
            this.handlers =
                    new DiscordEventHandlers.Builder()
                            .ready(
                                    user -> {
                                        this.ready = true;
                                        System.out.println(
                                                "[DiscordRPC] Ready user="
                                                        + (user == null
                                                                ? "null"
                                                                : user.username
                                                                        + "#"
                                                                        + user.discriminator));
                                        this.updatePresence();
                                        this.rpc.Discord_UpdatePresence(this.presence);
                                    })
                            .errored(
                                    (code, message) ->
                                            System.out.println(
                                                    "[DiscordRPC] Error code="
                                                            + code
                                                            + " message="
                                                            + message))
                            .disconnected(
                                    (code, message) -> {
                                        this.ready = false;
                                        System.out.println(
                                                "[DiscordRPC] Disconnected code="
                                                        + code
                                                        + " message="
                                                        + message);
                                    })
                            .build();
            this.rpc.Discord_Initialize("1536446631896023231", this.handlers, true, "");
            this.presence.startTimestamp = System.currentTimeMillis() / 1000L;
            this.thread =
                    new Thread(
                            () -> {
                                try {
                                    for (;
                                            !Thread.currentThread().isInterrupted()
                                                    && !this.shutdown;
                                            Thread.sleep(3000L)) {
                                        this.rpc.Discord_RunCallbacks();
                                        DiscordRCP.ClientState newState = this.detectState();
                                        if (newState != this.currentState) {
                                            this.currentState = newState;
                                            this.stateChangedAt =
                                                    System.currentTimeMillis() / 1000L;
                                        }

                                        if (this.ready) {
                                            this.updatePresence();
                                            this.rpc.Discord_UpdatePresence(this.presence);
                                        }
                                    }
                                } catch (InterruptedException var2x) {
                                }
                            },
                            "TH-RPC-Handler");
            this.thread.setDaemon(true);
            this.thread.start();
        }
    }

    private DiscordRCP.ClientState detectState() {
        try {
            if (mc.player != null && mc.world != null) {
                return mc.getCurrentServerEntry() != null
                        ? DiscordRCP.ClientState.IN_GAME
                        : DiscordRCP.ClientState.SINGLEPLAYER;
            } else {
                Screen screen = mc.currentScreen;
                if (screen == null) {
                    return DiscordRCP.ClientState.LOADING;
                } else if (screen instanceof TitleScreen) {
                    return DiscordRCP.ClientState.MAIN_MENU;
                } else if (screen instanceof MultiplayerScreen) {
                    return DiscordRCP.ClientState.MULTIPLAYER_MENU;
                } else {
                    return screen instanceof SelectWorldScreen
                            ? DiscordRCP.ClientState.SINGLEPLAYER
                            : DiscordRCP.ClientState.MAIN_MENU;
                }
            }
        } catch (Exception var2) {
            return DiscordRCP.ClientState.LOADING;
        }
    }

    private void updatePresence() {
        DiscordRCP.ClientState state = this.currentState;
        this.presence.startTimestamp = this.stateChangedAt;
        this.presence.largeImageKey = "https://files.catbox.moe/630awh.jpg";
        this.presence.largeImageText = "Diadlo client 1.21.11";
        this.presence.smallImageKey = "".isEmpty() ? null : "";
        this.presence.smallImageText = "".isEmpty() ? null : "Diadlo client";
        this.presence.button_label_1 = "Наш Сайт";
        this.presence.button_url_1 = "https://www.diadloclient.xyz/";
        this.presence.button_label_2 = "Наш Telegram";
        this.presence.button_url_2 = "https://t.me/diadloclient";
        switch (state) {
            case LOADING:
                this.presence.details = "Загрузка клиента...";
                this.presence.state = "Загрузка";
                break;
            case MAIN_MENU:
                this.presence.details = "Главное меню";
                this.presence.state = "В меню";
                break;
            case SINGLEPLAYER:
                this.presence.details = "Одиночная игра";
                this.presence.state = "В игре";
                break;
            case MULTIPLAYER_MENU:
                this.presence.details = "Выбирает сервер";
                this.presence.state = "В меню";
                break;
            case IN_GAME:
                String serverIp = this.getServerIp();
                this.presence.details = serverIp.isEmpty() ? "Уже в сети" : serverIp;
                this.presence.state = "В игре";
                this.presence.smallImageKey = "https://i.gifer.com/2unv.gif";
                this.presence.smallImageText = "В сети";
        }
    }

    private String getServerIp() {
        try {
            ServerInfo entry = mc.getCurrentServerEntry();
            if (entry != null && entry.address != null) {
                return entry.address;
            }
        } catch (Exception var2) {
        }

        return "";
    }

    @Override
    public void onDisable() {
        this.started = false;
        this.ready = false;
        if (this.thread != null && this.thread.isAlive()) {
            this.thread.interrupt();
        }

        if (this.rpc != null) {
            this.rpc.Discord_ClearPresence();
            this.rpc.Discord_Shutdown();
        }

        super.onDisable();
    }

    public void onShutdownEvent() {
        this.shutdown = true;
        Thread t = this.thread;
        if (t != null && t.isAlive()) {
            t.interrupt();

            try {
                t.join(500L);
            } catch (InterruptedException var4) {
                Thread.currentThread().interrupt();
            }
        }

        try {
            if (this.rpc != null) {
                this.rpc.Discord_ClearPresence();
                this.rpc.Discord_Shutdown();
            }
        } catch (Throwable var3) {
        }

        this.started = false;
        this.ready = false;
    }

    public static enum ClientState {
        LOADING,
        MAIN_MENU,
        SINGLEPLAYER,
        MULTIPLAYER_MENU,
        IN_GAME;
    }
}
