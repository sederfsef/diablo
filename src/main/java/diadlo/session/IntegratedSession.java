package diadlo.session;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.RunArgs;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import diadlo.Diadlo;
import diadlo.module.impl.misc.SessionMode;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.ZipInputStream;

/** Local session companion. No process injection, credentials on disk or console UI. */
public final class IntegratedSession {
    private static volatile RunArgs.Directories directories;
    private static volatile Process proxyProcess;
    private static volatile Process vanillaProcess;
    private static volatile int primaryPort = -1;
    private static final AtomicLong generation = new AtomicLong();
    private static final java.util.concurrent.ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Diadlo session setup");
        thread.setDaemon(true);
        return thread;
    });

    private IntegratedSession() {}
    public static void capture(RunArgs args) { directories = args.directories; }

    public static boolean connect(Screen parent, MinecraftClient client, ServerAddress address,
                                  ServerInfo info, boolean quickPlay, CookieStorage cookies) {
        if (address.getPort() == primaryPort && isLoopback(address.getAddress())) return false;
        if (Diadlo.get == null || Diadlo.get.manager == null) return false;
        SessionMode mode = Diadlo.get.manager.get(SessionMode.class);
        if (mode == null || !mode.enable) return false;
        long id = generation.incrementAndGet();
        stopPrevious();
        SessionProgressScreen progress = new SessionProgressScreen(parent, () -> {
            generation.incrementAndGet();
            stopPrevious();
        });
        client.setScreen(progress);
        // Snapshot the account selected by the user. It is passed through a pipe,
        // never a command line, log or configuration file.
        JsonObject config = new JsonObject();
        config.addProperty("host", address.getAddress());
        config.addProperty("port", address.getPort());
        config.addProperty("username", client.getSession().getUsername());
        config.addProperty("auth", "session");
        JsonObject session = new JsonObject();
        session.addProperty("username", client.getSession().getUsername());
        session.addProperty("uuid", client.getSession().getUuidOrNull().toString());
        session.addProperty("accessToken", client.getSession().getAccessToken());
        session.addProperty("online", client.getSession().getXuid().isPresent());
        config.add("session", session);
        worker.execute(() -> {
            try {
                if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
                    throw new IllegalStateException("Встроенный запуск пока поддерживает Windows x64.");
                }
                progress.status("Подготавливаю встроенные компоненты…");
                Path runtime = unpack(client.runDirectory.toPath());
                if (generation.get() != id) return;
                Process process = new ProcessBuilder(runtime.resolve("node.exe").toString(), runtime.resolve("integrated.js").toString())
                        .directory(runtime.toFile()).redirectError(runtime.resolve("service-errors.log").toFile()).start();
                proxyProcess = process;
                CompletableFuture<int[]> ready = new CompletableFuture<>();
                Thread monitor = new Thread(() -> monitor(process, ready), "Diadlo session monitor");
                monitor.setDaemon(true);
                monitor.start();
                try (var writer = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)) {
                    writer.write(config.toString());
                    writer.write('\n');
                }
                int[] ports = ready.get(20, TimeUnit.SECONDS);
                if (generation.get() != id) { process.destroy(); return; }
                primaryPort = ports[0];
                progress.status("Запускаю обычное окно Minecraft…");
                vanillaProcess = launchVanilla(client, ports[1]);
                client.execute(() -> {
                    if (generation.get() != id) return;
                    ConnectScreen.connect(parent, client,
                            ServerAddress.parse("127.0.0.1:" + ports[0]), info, quickPlay, cookies);
                });
            } catch (Exception failure) {
                if (generation.get() == id) {
                    stopPrevious();
                    client.execute(() -> client.setScreen(new DisconnectedScreen(parent, Text.literal("Общая сессия"),
                            Text.literal("Не удалось запустить общую сессию. Проверьте запуск Minecraft 1.21.11 и свободную память."))));
                }
            }
        });
        return true;
    }

    private static void monitor(Process process, CompletableFuture<int[]> ready) {
        try (var reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("READY ")) {
                    String[] parts = line.split(" ");
                    ready.complete(new int[] { Integer.parseInt(parts[1]), Integer.parseInt(parts[2]) });
                } else if (line.startsWith("ERROR ")) {
                    ready.completeExceptionally(new IllegalStateException("Session service failed"));
                }
            }
        } catch (Exception ignored) {
            ready.completeExceptionally(new IllegalStateException("Session service ended"));
        }
        ready.completeExceptionally(new IllegalStateException("Session service ended"));
        // Intentionally no JVM shutdown hook: this service must outlive Diadlo.
    }

    private static Path unpack(Path gameDir) throws Exception {
        String identity;
        try (var stream = IntegratedSession.class.getResourceAsStream("/session-runtime/windows-x64.sha256")) {
            if (stream == null) throw new IllegalStateException("Runtime was not bundled");
            identity = new String(stream.readAllBytes(), StandardCharsets.US_ASCII).trim();
        }
        if (!identity.matches("[a-f0-9]{64}")) throw new IllegalStateException("Invalid runtime identifier");
        Path root = gameDir.resolve(".diadlo/session-runtime").resolve(identity.substring(0, 16)).toAbsolutePath().normalize();
        if (Files.exists(root.resolve(".complete"))) return root;
        Files.createDirectories(root);
        try (var resource = IntegratedSession.class.getResourceAsStream("/session-runtime/windows-x64.zip")) {
            if (resource == null) throw new IllegalStateException("Runtime was not bundled");
            try (var zip = new ZipInputStream(resource)) {
                java.util.zip.ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    Path target = root.resolve(entry.getName()).normalize();
                    if (!target.startsWith(root)) throw new IllegalStateException("Invalid archive path");
                    if (entry.isDirectory()) Files.createDirectories(target);
                    else {
                        Files.createDirectories(target.getParent());
                        Files.copy(zip, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        }
        Files.writeString(root.resolve(".complete"), identity, StandardCharsets.US_ASCII);
        return root;
    }

    private static Process launchVanilla(MinecraftClient client, int port) throws Exception {
        if (directories == null) throw new IllegalStateException("Launch directories unavailable");
        Path gameDir = client.runDirectory.toPath().resolve(".diadlo/vanilla-session").toAbsolutePath();
        Files.createDirectories(gameDir);
        Path options = gameDir.resolve("options.txt");
        if (!Files.exists(options)) Files.writeString(options, "fullscreen:false\nguiScale:2\n", StandardCharsets.UTF_8);
        List<String> args = new ArrayList<>();
        args.add("-Xmx3G");
        String socketDir = System.getProperty("jdk.net.unixdomain.tmpdir", System.getProperty("java.io.tmpdir"));
        args.add("-Djdk.net.unixdomain.tmpdir=" + socketDir);
        for (String key : List.of("java.library.path", "org.lwjgl.librarypath")) {
            String value = System.getProperty(key);
            if (value != null) args.add("-D" + key + "=" + value);
        }
        args.addAll(List.of("-cp", System.getProperty("java.class.path"), "net.minecraft.client.main.Main",
                "--username", client.getSession().getUsername(), "--uuid", client.getSession().getUuidOrNull().toString(),
                "--accessToken", "0", "--version", "1.21.11", "--versionType", "release",
                "--gameDir", gameDir.toString(), "--assetsDir", directories.assetDir.getAbsolutePath(),
                "--assetIndex", directories.assetIndex, "--width", "1280", "--height", "720",
                "--quickPlayMultiplayer", "127.0.0.1:" + port, "--quickPlayPath", "quickPlay/session.json"));
        Path argfile = gameDir.resolve("launch.args");
        StringBuilder text = new StringBuilder();
        for (String arg : args) text.append('"').append(arg.replace("\\", "\\\\").replace("\"", "\\\"")).append("\"\n");
        Files.writeString(argfile, text, StandardCharsets.UTF_8);
        Path java = Path.of(System.getProperty("java.home"), "bin", "javaw.exe");
        return new ProcessBuilder(java.toString(), "@" + argfile).directory(gameDir.toFile())
                .redirectOutput(gameDir.resolve("launch.log").toFile()).redirectErrorStream(true).start();
    }

    private static boolean isLoopback(String host) {
        return host.equalsIgnoreCase("localhost") || host.equals("127.0.0.1") || host.equals("::1");
    }

    private static void stopPrevious() {
        Process service = proxyProcess;
        if (service != null && service.isAlive()) service.destroy();
        Process vanilla = vanillaProcess;
        if (vanilla != null && vanilla.isAlive()) vanilla.destroy();
        primaryPort = -1;
    }
}
