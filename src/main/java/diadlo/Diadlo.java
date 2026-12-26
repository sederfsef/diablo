package diadlo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;

import diadlo.cosmetic.CosmeticRegistry;
import diadlo.engine.core.Delta;
import diadlo.engine.neuro.NeuroRecorder;
import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.render.RenderEvent;
import diadlo.managers.impl.ClientConfig;
import diadlo.managers.impl.DefaultGameSettings;
import diadlo.managers.impl.dragmanager.DraggingManager;
import diadlo.module.api.GuiManager;
import diadlo.module.api.ModuleManager;
import diadlo.module.impl.combat.auraComponent.rotationComponent.ComponentManager;
import diadlo.module.impl.visuals.TargetESP;
import diadlo.module.impl.visuals.custompet.CustomPetRegistry;
import diadlo.module.impl.visuals.custompet.CustomPetRenderer;
import diadlo.renderengine.GlContextManager;
import diadlo.renderengine.providers.GlBackend;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.NeuroHud;
import diadlo.ui.TestScreen;
import diadlo.ui.clickgui.GuiClient;
import diadlo.ui.gui.DropDown;
import diadlo.utils.cfg.ConfigManager;
import diadlo.utils.commands.CommandBootstrap;
import diadlo.utils.commands.CommandHandler;
import diadlo.utils.config.friend.FriendManager;
import diadlo.utils.debug.FreezeWatchdog;
import diadlo.utils.player.PlayerInventoryTracker;
import diadlo.utils.render.ResourceManager;
import diadlo.utils.render.animation.util.AnimationSystem;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim2.Animation;
import diadlo.utils.render.math.animation.anim2.Easing;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.waypoint.EventWaypointStorage;
import diadlo.utils.waypoint.WaypointManager;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Environment(EnvType.CLIENT)
public class Diadlo implements ClientModInitializer {
    public static Diadlo get;
    public ModuleManager manager;
    public final String name = "Diadlo client";
    public static Animation alpha = new Animation(Easing.EASE_OUT_SINE, 1500L);
    public static Animation2 animation = new Animation2();
    public static Animation2 alphaPC = new Animation2();
    public final String version = "v1";
    public final File root = new File(System.getProperty("diadlo.dataDir", "C:\\Diadlo client"));
    public static final String rootRes = "diadlo";
    private static volatile boolean modInitialized = false;
    private static volatile boolean initialized = false;
    private static volatile boolean bootStarted = false;
    public GuiManager guiManager;
    public FriendManager friendManager;
    public ComponentManager componentManager;
    public ConfigManager configManager;
    private static GlBackend backend;
    private static Renderer2D renderer2D;
    private static volatile boolean fontsInitialized = false;
    private static volatile long renderFrameId = 0L;

    public static boolean isModInitialized() {
        return modInitialized;
    }

    public static boolean areFontsInitialized() {
        return initialized;
    }

    public static Renderer2D getRenderer() {
        return renderer2D;
    }

    public static long getRenderFrameId() {
        return renderFrameId;
    }

    public ModuleManager getManager() {
        return this.manager;
    }

    public String getName() {
        return "Diadlo client";
    }

    public String getVersion() {
        return "v1";
    }

    public File getRoot() {
        return this.root;
    }

    public String getRootRes() {
        return "diadlo";
    }

    public GuiManager getGuiManager() {
        return this.guiManager;
    }

    public ComponentManager getComponentManager() {
        return this.componentManager;
    }

    public ConfigManager getConfigManager() {
        return this.configManager;
    }

    public FriendManager getFriendManager() {
        return this.friendManager;
    }

    public void setManager(ModuleManager manager) {
        this.manager = manager;
    }

    public void setGuiManager(GuiManager guiManager) {
        this.guiManager = guiManager;
    }

    public static Diadlo getInstance() {
        return get;
    }

    public ModuleManager getModuleManager() {
        return this.manager;
    }

    public DropDown getDropDown() {
        return DropDown.getInstance();
    }

    public boolean hasLifetime() {
        return true;
    }

    public void setComponentManager(ComponentManager componentManager) {
        this.componentManager = componentManager;
    }

    public void setConfigManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public void setFriendManager(FriendManager friendManager) {
        this.friendManager = friendManager;
    }

    public void onInitializeClient() {
        if (!bootStarted) {
            bootStarted = true;
            get = this;

            try {
                FreezeWatchdog.start();
            } catch (Throwable var5) {
                System.err.println(
                        "[Diadlo client] Failed to start FreezeWatchdog: " + var5.getMessage());
            }

            try {
                CustomPetRegistry.register();
                EntityRendererRegistry.register(
                        CustomPetRegistry.CUSTOM_PET, CustomPetRenderer::new);
            } catch (Throwable var4) {
            }

            new Delta();
            this.manager = new ModuleManager();
            this.manager.init();

            try {
                Path figuraAssetsPath = Paths.get("Figura Module/figura_assets");
                if (!Files.exists(figuraAssetsPath)) {
                    figuraAssetsPath = root.toPath().resolve("Figura Module/figura_assets");
                }

                CosmeticRegistry.getInstance().loadAsync(figuraAssetsPath);
                System.out.println("[Diadlo client] Cosmetic registry loading started...");
            } catch (Throwable var3) {
                System.err.println(
                        "[Diadlo client] Failed to start cosmetic registry: " + var3.getMessage());
            }

            this.friendManager = new FriendManager();
            FriendManager.init();
            this.componentManager = new ComponentManager();
            this.componentManager.init();
            this.configManager = new ConfigManager();
            this.guiManager = new GuiManager();
            this.guiManager.init();
            CommandBootstrap.initialize();
            CommandHandler.getInstance().initialize();
            EventManager.register(CommandHandler.getInstance());
            WaypointManager.getInstance().load();
            EventManager.register(WaypointManager.getInstance());
            EventManager.register(EventWaypointStorage.getInstance());
            GuiClient.registerEventHandlers();
            DropDown.registerEventHandlers();
            TestScreen.registerRenderHandler();
            EventManager.register(new TargetESP());
            PlayerInventoryTracker.init();
            NeuroHud.ensureRegistered();
            NeuroRecorder.ensureRegistered();
            EventManager.register(this);

            try {
                if (Delta.h() != null && Delta.h().d() != null && Delta.h().d().s() != null) {
                    Delta.h().d().s().setup();
                }
            } catch (Throwable var2) {
                System.err.println(
                        "[Diadlo client] Failed to load widget positions: " + var2.getMessage());
            }

            ClientConfig.getInstance().applySettings();
            DefaultGameSettings.apply(MinecraftClient.getInstance());
            net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            if (this.configManager != null) {
                this.configManager.load();
                String activeCfg = ClientConfig.getInstance().getSelectedConfig();
                if (activeCfg == null || activeCfg.isEmpty()) {
                    activeCfg = "default";
                }

                if (this.configManager.findConfig(activeCfg) != null) {
                    this.configManager.loadConfig(activeCfg);
                } else if (this.configManager.findConfig("default") != null) {
                    this.configManager.loadConfig("default");
                } else {
                    this.configManager.saveConfig(activeCfg);
                }
            }
            });

            Runtime.getRuntime()
                    .addShutdownHook(
                            new Thread(
                                    () -> {
                                        try {
                                            if (Delta.h() != null) {
                                                Delta.h().b();
                                            }
                                        } catch (Throwable var4x) {
                                        }

                                        if (this.configManager != null) {
                                            String activeCfgx = ConfigManager.getLastLoadedConfig();
                                            if (activeCfgx == null || activeCfgx.isEmpty()) {
                                                activeCfgx =
                                                        ClientConfig.getInstance()
                                                                .getSelectedConfig();
                                            }

                                            if (activeCfgx == null || activeCfgx.isEmpty()) {
                                                activeCfgx = "default";
                                            }

                                            this.configManager.saveConfig(activeCfgx);
                                            ClientConfig.getInstance()
                                                    .setSelectedConfig(activeCfgx);
                                        }

                                        try {
                                            ClientConfig.getInstance().saveCurrentSettings();
                                        } catch (Throwable var3x) {
                                        }

                                        try {
                                            DraggingManager.getInstance().save();
                                        } catch (Throwable var2x) {
                                        }
                                    },
                                    "diadlo-shutdown-save"));
            modInitialized = true;
        }
    }

    public static void ensureRendererInitialized() {
        GlContextManager.onRenderFrame();
        if (!initialized) {
            onInit();
        }
    }

    private static synchronized void onInit() {
        if (!initialized) {
            backend = new GlBackend();
            renderer2D = new Renderer2D(backend);
            GlContextManager.initialize();
            FontRegistry.initialize(backend, renderer2D);
            initialized = true;
            System.out.println("[Diadlo client] MSDF font system initialized successfully");
        }
    }

    public static void invalidateGlContext() {
        System.out.println("[Diadlo client] OpenGL context lost - invalidating all cached GL resources");
        if (backend != null) {
            try {
                backend.destroy();
            } catch (Exception var1) {
                System.err.println("[Diadlo client] Error destroying backend: " + var1.getMessage());
            }

            backend = null;
        }

        if (renderer2D != null) {
            renderer2D.reset();
            renderer2D = null;
        }

        ResourceManager.clearCache();
        Renderer2D.clearImageTextureCache();
        FontRegistry.reset();
        initialized = false;
        fontsInitialized = false;
    }

    public static void onRender() {
        FreezeWatchdog.beat("render");
        GlContextManager.onRenderFrame();
        if (modInitialized) {
            GlState.Snapshot snapshot = GlState.push();

            try {
                ensureRendererInitialized();
                if (!initialized || renderer2D == null) {
                    return;
                }

                MinecraftClient client = MinecraftClient.getInstance();
                if (client == null || client.getWindow() == null) {
                    return;
                }

                int width = client.getWindow().getFramebufferWidth();
                int height = client.getWindow().getFramebufferHeight();
                if (width <= 0 || height <= 0) {
                    return;
                }

                renderFrameId++;
                AnimationSystem.getInstance().tickOnceForFrame(renderFrameId);
                boolean rendererBegun = false;

                try {
                    renderer2D.begin(width, height);
                    rendererBegun = true;

                    try {
                        EventManager.call(
                                new RenderEvent(
                                        client, renderer2D, FontRegistry.SF_MEDIUM, width, height));
                    } finally {
                        if (rendererBegun) {
                            renderer2D.end();
                        }
                    }
                } catch (Exception var21) {
                    System.err.println("[Diadlo client] Error in onRender: " + var21.getMessage());
                } finally {
                    ;
                }
            } finally {
                GlState.pop(snapshot);
            }
        }
    }

    public static Renderer2D getRenderer2D() {
        return renderer2D;
    }

    @EventInit
    public void onWorldChange(EventChangeWorld event) {
        if (this.configManager != null) {
            this.configManager.autoSave();
            System.out.println("[Diadlo client] Config auto-saved on world change");
        }
    }
}
