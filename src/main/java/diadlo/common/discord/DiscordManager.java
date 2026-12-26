package diadlo.common.discord;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import diadlo.com.discord.DiscordEventHandlers;
import diadlo.com.discord.DiscordNativeLoader;
import diadlo.com.discord.DiscordRPC;
import diadlo.com.discord.DiscordRichPresence;
import diadlo.com.discord.helpers.RPCButton;

public class DiscordManager {
    private static final String APPLICATION_ID = "1536446631896023231";
    private final DiscordManager.DiscordDaemonThread discordDaemonThread =
            new DiscordManager.DiscordDaemonThread();
    private boolean running = true;
    private DiscordManager.DiscordInfo info = new DiscordManager.DiscordInfo("Unknown", "", "");
    private Identifier avatarId;

    public void init() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (!os.contains("linux")) {
            try {
                DiscordNativeLoader.ensureLoaded();
                DiscordEventHandlers handlers =
                        new DiscordEventHandlers.Builder()
                                .ready(
                                        user -> {
                                            this.info =
                                                    new DiscordManager.DiscordInfo(
                                                            user.username,
                                                            "https://cdn.discordapp.com/avatars/"
                                                                    + user.userId
                                                                    + "/"
                                                                    + user.avatar
                                                                    + ".png",
                                                            user.userId);
                                            this.pushPresence();
                                        })
                                .build();
                DiscordRPC.INSTANCE.Discord_Initialize("1536446631896023231", handlers, true, "");
                this.pushPresence();
                this.discordDaemonThread.start();
            } catch (Throwable var3) {
                this.running = false;
                System.out.println(
                        "[DiscordRPC] не удалось инициализировать Discord Rich Presence: " + var3);
            }
        }
    }

    public void stopRPC() {
        this.running = false;

        try {
            DiscordRPC.INSTANCE.Discord_ClearPresence();
        } catch (Throwable var3) {
        }

        try {
            DiscordRPC.INSTANCE.Discord_Shutdown();
        } catch (Throwable var2) {
        }
    }

    public void pushPresence() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getSession() != null) {
            mc.getSession().getUsername();
        } else {
            String state = "Unknown";
        }

        String state = mc != null && mc.player != null && mc.world != null ? "In game" : "In menu";
        DiscordRichPresence richPresence =
                new DiscordRichPresence.Builder()
                        .setStartTimestamp(System.currentTimeMillis() / 1000L)
                        .setDetails("Diadlo client 1.21.11")
                        .setState(state)
                        .setLargeImage(
                                "https://files.catbox.moe/630awh.jpg", "Diadlo client 1.21.11")
                        .setSmallImage(this.info.avatarUrl, "Diadlo client")
                        .setButtons(
                                RPCButton.create("Наш Сайт", "https://www.diadloclient.xyz/"),
                                RPCButton.create("Наш Telegram", "https://t.me/diadloclient"))
                        .build();
        DiscordRPC.INSTANCE.Discord_UpdatePresence(richPresence);
    }

    public boolean isRunning() {
        return this.running;
    }

    public DiscordManager.DiscordInfo getInfo() {
        return this.info;
    }

    public Identifier getAvatarId() {
        return this.avatarId;
    }

    private class DiscordDaemonThread extends Thread {
        @Override
        public void run() {
            this.setName("Discord-RPC");

            try {
                while (DiscordManager.this.isRunning()) {
                    DiscordRPC.INSTANCE.Discord_RunCallbacks();
                    DiscordManager.this.pushPresence();
                    Thread.sleep(15000L);
                }
            } catch (Exception var2) {
                System.out.println(
                        "[DiscordRPC] поток Discord-RPC остановлен из-за исключения: " + var2);
                DiscordManager.this.stopRPC();
            }
        }
    }

    public record DiscordInfo(String userName, String avatarUrl, String userId) {}
}
