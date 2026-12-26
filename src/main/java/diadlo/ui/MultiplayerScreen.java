package diadlo.ui;

import com.mojang.blaze3d.textures.GpuTextureView;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.world.WorldIcon;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ServerInfo.ServerType;
import net.minecraft.client.network.ServerInfo.Status;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.network.NetworkingBackend;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import diadlo.Diadlo;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.math.ScrollUtil;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.ColorFormat;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.utils.ClipboardUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Environment(EnvType.CLIENT)
public class MultiplayerScreen extends Screen {
    private static final float PAD = 40.0F;
    private static final float CARD_H = 72.0F;
    private static final float CARD_GAP = 10.0F;
    private static final float CORNER = 20.0F;
    private static final float INTRO_DURATION = 0.55F;
    private static final float INTRO_STAGGER = 0.07F;
    private static final float INTRO_Y_SLIDE = 26.0F;
    private final Screen parent;
    private long introStartMillis = 0L;
    private boolean closing = false;
    private long closeStartMillis = 0L;
    private static final float OUTRO_DURATION = 0.3F;
    private boolean russian = false;
    private ServerList serverList;
    private final List<MultiplayerScreen.Entry> entries = new ArrayList<>();
    private final ScrollUtil scroll = new ScrollUtil();
    private final Animation2 emptyAnim = new Animation2();
    private final MultiplayerServerListPinger pinger = new MultiplayerServerListPinger();
    private NetworkingBackend networkingBackend;
    private static final ExecutorService PING_POOL =
            Executors.newCachedThreadPool(
                    r -> {
                        Thread t = new Thread(r, "Diadlo Server Pinger");
                        t.setDaemon(true);
                        return t;
                    });
    private boolean mouseDown = false;
    private float listX;
    private float listY;
    private float listW;
    private float listH;
    private float cardX;
    private float cardW;
    private float addX;
    private float addY;
    private float addW;
    private float addH;
    private float backX;
    private float backY;
    private float backW;
    private float backH;
    private float refreshX;
    private float refreshY;
    private float refreshW;
    private float refreshH;
    private final Animation2 addHover = new Animation2();
    private final Animation2 backHover = new Animation2();
    private final Animation2 refreshHover = new Animation2();
    private boolean formOpen = false;
    private int editIndex = -1;
    private final Animation2 formAnim = new Animation2();
    private final StringBuilder nameInput = new StringBuilder();
    private final StringBuilder addrInput = new StringBuilder();
    private int focusedField = 0;
    private boolean selectAll = false;
    private long cursorStart = 0L;
    private float fNameX;
    private float fNameY;
    private float fNameW;
    private float fNameH;
    private float fAddrX;
    private float fAddrY;
    private float fAddrW;
    private float fAddrH;
    private float fSaveX;
    private float fSaveY;
    private float fSaveW;
    private float fSaveH;
    private float fCancelX;
    private float fCancelY;
    private float fCancelW;
    private float fCancelH;
    private final Animation2 saveHover = new Animation2();
    private final Animation2 cancelHover = new Animation2();
    private float mxFb;
    private float myFb;

    public MultiplayerScreen(Screen parent) {
        super(Text.literal("Diadlo client Multiplayer"));
        this.parent = parent;
    }

    public MultiplayerScreen setRussian(boolean russian) {
        this.russian = russian;
        return this;
    }

    public void init() {
        super.init();
        MinecraftClient mc = MinecraftClient.getInstance();
        this.serverList = new ServerList(mc);
        this.serverList.loadFile();
        this.rebuildEntries();
        this.introStartMillis = 0L;
        this.cursorStart = System.currentTimeMillis();
        this.pingAll();
    }

    private void pingAll() {
        if (this.networkingBackend == null) {
            try {
                this.networkingBackend = NetworkingBackend.remote(true);
            } catch (Throwable var4) {
            }
        }

        if (this.networkingBackend != null) {
            for (MultiplayerScreen.Entry e : this.entries) {
                if (!e.removing && e.info != null && e.info.getStatus() != Status.PINGING) {
                    ServerInfo info = e.info;
                    info.setStatus(Status.PINGING);
                    PING_POOL.submit(
                            () -> {
                                try {
                                    this.pinger.add(
                                            info, () -> {}, () -> {}, this.networkingBackend);
                                } catch (Throwable var3x) {
                                }
                            });
                }
            }
        }
    }

    public void tick() {
        super.tick();

        try {
            this.pinger.tick();
        } catch (Throwable var2) {
        }
    }

    private void rebuildEntries() {
        this.entries.clear();

        for (int i = 0; i < this.serverList.size(); i++) {
            MultiplayerScreen.Entry e = new MultiplayerScreen.Entry(this.serverList.get(i));
            e.alpha.set(1.0);
            e.xAnim.set(0.0);
            e.displayY = i * 82.0F;
            this.entries.add(e);
        }
    }

    private float introProgress(int order) {
        if (this.introStartMillis == 0L) {
            return 1.0F;
        } else {
            float elapsed = (float) (System.currentTimeMillis() - this.introStartMillis) / 1000.0F;
            float local = (elapsed - order * 0.07F) / 0.55F;
            if (local <= 0.0F) {
                return 0.0F;
            } else {
                return local >= 1.0F ? 1.0F : (float) Easings.CUBIC_OUT.ease(local);
            }
        }
    }

    private boolean splashFadeStarted(MinecraftClient mc) {
        Overlay overlay = mc.getOverlay();
        return overlay == null;
    }

    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null && Diadlo.isModInitialized()) {
            int width = mc.getWindow().getFramebufferWidth();
            int height = mc.getWindow().getFramebufferHeight();
            if (width > 0 && height > 0) {
                GlState.Snapshot snapshot = GlState.push();
                Framebuffer mainFb = mc.getFramebuffer();
                int tempFbo = 0;

                try {
                    if (mainFb != null
                            && mainFb.getColorAttachment() instanceof GlTexture glColor) {
                        tempFbo = GL30.glGenFramebuffers();
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, glColor.getGlId(), 0);
                        GL11.glDrawBuffer(36064);
                        if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                            GL30.glDeleteFramebuffers(tempFbo);
                            tempFbo = 0;
                        }
                    } else {
                        GL30.glBindFramebuffer(36160, 0);
                    }

                    Diadlo.ensureRendererInitialized();
                    Renderer2D renderer = Diadlo.getRenderer();
                    if (renderer != null) {
                        this.preloadFavicons();
                        renderer.begin(width, height);

                        try {
                            this.renderDiadlo(renderer, width, height, mc);
                        } finally {
                            renderer.end();
                        }
                    }
                } catch (Exception var22) {
                    System.err.println(
                            "[Diadlo client] MultiplayerScreen render error: " + var22.getMessage());
                } finally {
                    if (tempFbo != 0) {
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
                    }

                    GlState.pop(snapshot);
                    if (tempFbo != 0) {
                        GL30.glDeleteFramebuffers(tempFbo);
                    }
                }
            }
        } else {
            context.fill(0, 0, this.width, this.height, -16777216);
        }
    }

    private void renderDiadlo(Renderer2D r, int sw, int sh, MinecraftClient mc) {
        if (this.introStartMillis == 0L && this.splashFadeStarted(mc)) {
            this.introStartMillis = System.currentTimeMillis();
        }

        double[] gx = new double[1];
        double[] gy = new double[1];
        GLFW.glfwGetCursorPos(mc.getWindow().getHandle(), gx, gy);
        this.mxFb = (float) (gx[0] * ((double) sw / mc.getWindow().getWidth()));
        this.myFb = (float) (gy[0] * ((double) sh / mc.getWindow().getHeight()));
        Identifier bg = Identifier.of("diadlo", "textures/hero-sunset.png");
        r.drawImage(bg, 0.0F, 0.0F, sw, sh, -1, false, 0.0F);
        float outro = 1.0F;
        if (this.closing) {
            float e = (float) (System.currentTimeMillis() - this.closeStartMillis) / 1000.0F / 0.3F;
            outro = 1.0F - Math.max(0.0F, Math.min(1.0F, e));
            if (e >= 1.0F) {
                this.closing = false;
                mc.setScreen(this.parent);
                return;
            }
        }

        r.pushAlpha(outro);
        float titleP = this.introProgress(0);
        float titleYOff = (1.0F - titleP) * 26.0F;
        r.pushAlpha(titleP);
        r.text(
                FontRegistry.SF_SEMI,
                40.0F,
                70.0F + titleYOff,
                75.0F,
                this.t("Сетевая игра", "MultiPlayer"),
                new int[] {ColorUtil.getColor(255, 255), ColorUtil.getColor(255, 211, 251, 255)},
                0.0F,
                -1.5F);
        r.text(
                FontRegistry.SF_SEMI,
                40.0F,
                110.0F + titleYOff,
                50.0F,
                this.t("Выберите сервер для подключения.", "Choose a server to connect."),
                ColorUtil.getColor(255, 174, 247, 180),
                -1.2F);
        r.popAlpha();
        this.listX = 40.0F;
        this.listY = 150.0F;
        this.listW = sw - 80.0F;
        this.listH = sh - this.listY - 80.0F;
        this.renderList(r);
        this.renderBottomBar(r, sw, sh);
        if (this.formAnim.get() > 0.001 || this.formOpen) {
            this.renderForm(r, sw, sh);
        }

        r.popAlpha();
    }

    private String t(String ru, String eng) {
        return this.russian ? ru : eng;
    }

    private int statusColor(ServerInfo info) {
        if (info == null) {
            return ColorUtil.getColor(150, 150, 165, 255);
        } else {
            Status s = info.getStatus();
            if (s == Status.SUCCESSFUL) {
                return ColorUtil.getColor(120, 230, 140, 255);
            } else {
                return s != Status.PINGING && s != Status.INITIAL
                        ? ColorUtil.getColor(235, 80, 90, 255)
                        : ColorUtil.getColor(255, 200, 100, 255);
            }
        }
    }

    private void preloadFavicons() {
        MinecraftClient mc = MinecraftClient.getInstance();

        for (MultiplayerScreen.Entry e : this.entries) {
            if (!e.removing) {
                byte[] bytes = null;

                try {
                    bytes = e.info.getFavicon();
                } catch (Throwable var6) {
                }

                if (bytes != null && bytes.length > 0) {
                    if (!e.faviconLoaded
                            || e.faviconBytes == null
                            || !Arrays.equals(bytes, e.faviconBytes)) {
                        try {
                            if (e.icon == null) {
                                e.icon =
                                        WorldIcon.forServer(
                                                mc.getTextureManager(),
                                                e.info.address == null
                                                        ? e.info.name
                                                        : e.info.address);
                            }

                            NativeImage img = NativeImage.read(bytes);
                            e.icon.load(img);
                            e.faviconBytes = bytes;
                            e.faviconLoaded = true;
                        } catch (Throwable var8) {
                            e.faviconLoaded = false;
                        }
                    }
                } else {
                    if (e.icon != null) {
                        try {
                            e.icon.destroy();
                        } catch (Throwable var7) {
                        }

                        e.icon = null;
                    }

                    e.faviconLoaded = false;
                    e.faviconBytes = null;
                }
            }
        }
    }

    private int resolveFavicon(MultiplayerScreen.Entry e) {
        if (e.faviconLoaded && e.icon != null) {
            try {
                Identifier id = e.icon.getTextureId();
                AbstractTexture tex =
                        MinecraftClient.getInstance().getTextureManager().getTexture(id);
                if (tex != null) {
                    GpuTextureView view = tex.getGlTextureView();
                    if (view != null && view.texture() instanceof GlTexture glTex) {
                        int gl = glTex.getGlId();
                        if (gl > 0) {
                            return gl;
                        }
                    }
                }
            } catch (Throwable var7) {
            }

            return 0;
        } else {
            return 0;
        }
    }

    private void renderList(Renderer2D r) {
        this.entries.removeIf(ex -> ex.removing && ex.alpha.get() < 0.01F);
        float totalH = this.entries.size() * 82.0F + 15.0F;
        this.scroll.setMax(totalH, this.listH);
        this.scroll.setEnabled(totalH > this.listH);
        this.scroll.update();
        float sOff = this.scroll.getScroll();
        this.cardW = Math.min(this.listW, 640.0F);
        this.cardX = this.listX + (this.listW - this.cardW) / 2.0F;
        this.emptyAnim.update();
        this.emptyAnim.run(this.entries.isEmpty() ? 1.0 : 0.0, 0.35, Easings.CUBIC_OUT);
        float emptyA = this.emptyAnim.get();
        if (emptyA > 0.01F) {
            r.pushAlpha(emptyA);
            r.textCenter(
                    FontRegistry.SF_SEMI,
                    this.listX + this.listW / 2.0F,
                    this.listY + this.listH / 2.0F - 65.0F,
                    55.0F,
                    ColorFormat.color(255, 255, 255)
                            + this.t(
                                    "Серверы не найдены.\nДобавьте первый.",
                                    "No servers were found.\nAdd your first one."),
                    new int[] {
                        ColorUtil.getColor(255, 174, 247), ColorUtil.getColor(255, 174, 247, 120)
                    });
            r.popAlpha();
        }

        r.pushClipRect(this.listX, this.listY, this.listW, this.listH - 25.0F);
        r.getTransformStack().pushTranslation(0.0F, sOff);

        for (int i = 0; i < this.entries.size(); i++) {
            MultiplayerScreen.Entry e = this.entries.get(i);
            e.alpha.update();
            e.xAnim.update();
            float targetY = this.listY + i * 82.0F;
            e.displayY = e.displayY + (targetY - e.displayY) * 0.2F;
            float eY = e.displayY;
            float ea = Math.max(0.0F, Math.min(1.0F, e.alpha.get()));
            if (!(ea < 0.01F)) {
                float introP = this.introProgress(2 + i);
                ea *= introP;
                float xOff = e.xAnim.get();
                float introYOff = (1.0F - introP) * 26.0F;
                boolean hover =
                        !this.formOpen
                                && this.mxFb >= this.cardX
                                && this.mxFb <= this.cardX + this.cardW
                                && this.myFb >= eY + sOff
                                && this.myFb <= eY + sOff + 72.0F;
                e.hover.update();
                e.hover.run(hover ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
                float blend = e.hover.get();
                r.pushAlpha(ea);
                r.getTransformStack().pushTranslation(xOff, introYOff);
                int cardBg =
                        ColorUtil.overCol(
                                ColorUtil.getColor(0, 0, 0, 145),
                                ColorUtil.getColor(255, 174, 247, 74),
                                blend * 0.5F);
                r.blurSquircle(
                        this.cardX,
                        eY,
                        this.cardW,
                        72.0F,
                        15.0F,
                        7.0F,
                        BorderRadius.all(35.0F),
                        1.0F);
                r.drawSquircle(
                        this.cardX, eY, this.cardW, 72.0F, 7.0F, BorderRadius.all(35.0F), cardBg);
                float icoS = 52.0F;
                float icoX = this.cardX + 12.0F;
                float icoY = eY + 10.0F;
                int favTex = this.resolveFavicon(e);
                if (favTex > 0) {
                    r.drawRgbaTextureWithUVRounded(
                            favTex, icoX, icoY, icoS, icoS, 0.0F, 0.0F, 1.0F, 1.0F, 5.0F);
                } else {
                    r.textCenter(
                            FontRegistry.VESENCE,
                            icoX + icoS / 2.0F,
                            icoY + icoS / 2.0F + 9.0F,
                            45.0F,
                            "X",
                            ColorUtil.getColor(255, 125, 125, 220));
                }

                float dotR = 4.5F;
                float txX = icoX + icoS + 14.0F;
                r.text(
                        FontRegistry.SF_SEMI,
                        txX,
                        eY + 35.0F,
                        37.0F,
                        e.info.name == null ? "" : e.info.name,
                        ColorUtil.overCol(ColorUtil.getColor(255, 125), -1, blend),
                        -0.5F);
                r.text(
                        FontRegistry.SF_MEDIUM,
                        txX,
                        eY + 55.0F,
                        32.0F,
                        e.info.address == null ? "" : e.info.address,
                        ColorUtil.overCol(
                                ColorUtil.getColor(255, 65), ColorUtil.getColor(255, 165), blend),
                        -0.5F);
                String motd = e.info.label != null ? e.info.label.getString() : "";
                if (motd.isEmpty() && e.info.getStatus() == Status.PINGING) {
                    motd = this.t("Пинг...", "Pinging...");
                }

                String players =
                        e.info.playerCountLabel != null ? e.info.playerCountLabel.getString() : "";
                float delS = 45.0F;
                float delX = this.cardX + this.cardW - delS - 13.0F;
                if (!players.isEmpty()) {
                    r.textRight(
                            FontRegistry.SF_MEDIUM,
                            delX - 19.0F,
                            eY + 43.0F,
                            33.0F,
                            players,
                            ColorUtil.overCol(ColorUtil.getColor(255, 255, 255, 125), -1, blend));
                }

                float delY = eY + (72.0F - delS) / 2.0F;
                boolean delHov =
                        !this.formOpen
                                && this.mxFb >= delX
                                && this.mxFb <= delX + delS
                                && this.myFb >= delY + sOff
                                && this.myFb <= delY + sOff + delS;
                e.delHover.update();
                e.delHover.run(delHov ? 1.0 : 0.0, 0.18, Easings.CUBIC_OUT);
                float dhT = e.delHover.get();
                int delBg =
                        ColorUtil.overCol(
                                ColorUtil.getColor(150, 45, 55, 45),
                                ColorUtil.getColor(195, 55, 65, 220),
                                dhT);
                int delOut =
                        ColorUtil.overCol(
                                ColorUtil.getColor(150, 45, 55, 65),
                                ColorUtil.getColor(195, 55, 65, 255),
                                dhT);
                r.rect(delX, delY, delS, delS, 12.0F, delBg);
                r.rectOutline(delX, delY, delS, delS, 12.0F, delOut, 1.0F);
                r.textCenter(
                        FontRegistry.VESENCE,
                        delX + delS / 2.0F + 0.5F,
                        delY + delS / 2.0F + 5.0F,
                        24.0F,
                        "X",
                        ColorUtil.getColor(255, 225, 227, 255));
                r.popTransform();
                r.popAlpha();
            }
        }

        r.getTransformStack().pop();
        r.popClipRect();
    }

    private void renderBottomBar(Renderer2D r, int sw, int sh) {
        float by = sh - 90;
        float bh = 55.0F;
        this.addW = 250.0F;
        this.addH = bh;
        this.addX = sw - 40.0F - this.addW;
        this.addY = by;
        this.backW = 250.0F;
        this.backH = bh;
        this.backX = 40.0F;
        this.backY = by;
        float addP = this.introProgress(1);
        boolean addHov =
                !this.formOpen
                        && this.mxFb >= this.addX
                        && this.mxFb <= this.addX + this.addW
                        && this.myFb >= this.addY
                        && this.myFb <= this.addY + this.addH;
        this.addHover.update();
        this.addHover.run(addHov ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
        float aT = this.addHover.get();
        r.pushAlpha(addP);
        r.blurSquircle(
                this.addX,
                this.addY + (1.0F - addP) * 26.0F,
                this.addW,
                this.addH,
                15.0F,
                7.0F,
                BorderRadius.all(35.0F),
                1.0F);
        r.drawSquircle(
                this.addX,
                this.addY + (1.0F - addP) * 26.0F,
                this.addW,
                this.addH,
                7.0F,
                BorderRadius.all(35.0F),
                ColorUtil.getColor(0, 0, 0, 145));
        r.drawSquircleGradient(
                this.addX,
                this.addY + (1.0F - addP) * 26.0F,
                this.addW,
                this.addH,
                7.0F,
                BorderRadius.all(18.0F),
                0,
                0,
                ColorUtil.overCol(
                        ColorUtil.getColor(124, 176, 255, 0),
                        ColorUtil.getColor(255, 174, 247, 90),
                        aT),
                ColorUtil.overCol(
                        ColorUtil.getColor(124, 176, 255, 0),
                        ColorUtil.getColor(255, 174, 247, 90),
                        aT));
        r.textCenter(
                FontRegistry.SF_SEMI,
                this.addX + this.addW / 2.0F,
                this.addY + (1.0F - addP) * 26.0F + this.addH / 2.0F + 7.0F,
                35.0F,
                this.t("Добавить сервер", "Add Server"),
                ColorUtil.overCol(ColorUtil.replAlpha(-1, 180), -1, aT));
        r.popAlpha();
        float backP = this.introProgress(1);
        boolean backHov =
                !this.formOpen
                        && this.mxFb >= this.backX
                        && this.mxFb <= this.backX + this.backW
                        && this.myFb >= this.backY
                        && this.myFb <= this.backY + this.backH;
        this.backHover.update();
        this.backHover.run(backHov ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
        float bT = this.backHover.get();
        r.pushAlpha(backP);
        r.blurSquircle(
                this.backX,
                this.backY + (1.0F - backP) * 26.0F,
                this.backW,
                this.backH,
                15.0F,
                7.0F,
                BorderRadius.all(35.0F),
                1.0F);
        r.drawSquircle(
                this.backX,
                this.backY + (1.0F - backP) * 26.0F,
                this.backW,
                this.backH,
                7.0F,
                BorderRadius.all(35.0F),
                ColorUtil.getColor(0, 0, 0, 145));
        r.drawSquircleGradient(
                this.backX,
                this.backY + (1.0F - backP) * 26.0F,
                this.backW,
                this.backH,
                7.0F,
                BorderRadius.all(18.0F),
                0,
                0,
                ColorUtil.overCol(
                        ColorUtil.getColor(255, 174, 247, 0),
                        ColorUtil.getColor(255, 125, 125, 75),
                        bT),
                ColorUtil.overCol(
                        ColorUtil.getColor(255, 125, 125, 0),
                        ColorUtil.getColor(255, 125, 125, 75),
                        bT));
        r.textCenter(
                FontRegistry.SF_SEMI,
                this.backX + this.backW / 2.0F,
                this.backY + (1.0F - backP) * 26.0F + this.backH / 2.0F + 7.0F,
                35.0F,
                this.t("Назад", "Back"),
                ColorUtil.overCol(ColorUtil.replAlpha(-1, 180), -1, bT));
        r.popAlpha();
        this.refreshW = 250.0F;
        this.refreshH = bh;
        this.refreshX = (sw - this.refreshW) / 2.0F;
        this.refreshY = by;
        float refP = this.introProgress(1);
        boolean refHov =
                !this.formOpen
                        && this.mxFb >= this.refreshX
                        && this.mxFb <= this.refreshX + this.refreshW
                        && this.myFb >= this.refreshY
                        && this.myFb <= this.refreshY + this.refreshH;
        this.refreshHover.update();
        this.refreshHover.run(refHov ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
        float rT = this.refreshHover.get();
        float refYOff = (1.0F - refP) * 26.0F;
        r.pushAlpha(refP);
        r.blurSquircle(
                this.refreshX,
                this.refreshY + refYOff,
                this.refreshW,
                this.refreshH,
                15.0F,
                7.0F,
                BorderRadius.all(35.0F),
                1.0F);
        r.drawSquircle(
                this.refreshX,
                this.refreshY + refYOff,
                this.refreshW,
                this.refreshH,
                7.0F,
                BorderRadius.all(35.0F),
                ColorUtil.getColor(0, 0, 0, 145));
        r.drawSquircleGradient(
                this.refreshX,
                this.refreshY + refYOff,
                this.refreshW,
                this.refreshH,
                7.0F,
                BorderRadius.all(18.0F),
                0,
                0,
                ColorUtil.overCol(
                        ColorUtil.getColor(150, 235, 170, 0),
                        ColorUtil.getColor(150, 235, 170, 80),
                        rT),
                ColorUtil.overCol(
                        ColorUtil.getColor(150, 235, 170, 0),
                        ColorUtil.getColor(150, 235, 170, 80),
                        rT));
        r.textCenter(
                FontRegistry.SF_SEMI,
                this.refreshX + this.refreshW / 2.0F,
                this.refreshY + refYOff + this.refreshH / 2.0F + 7.0F,
                35.0F,
                this.t("Обновить", "Refresh"),
                ColorUtil.overCol(ColorUtil.replAlpha(-1, 180), -1, rT));
        r.popAlpha();
    }

    private void renderForm(Renderer2D r, int sw, int sh) {
        this.formAnim.update();
        this.formAnim.run(this.formOpen ? 1.0 : 0.0, 0.2, Easings.SINE_OUT, true);
        float a = this.formAnim.get();
        if (!(a < 0.001F)) {
            r.pushAlpha(a);
            float fw = 460.0F;
            float fh = 244.0F;
            float fx = (sw - fw) / 2.0F;
            float fy = (sh - fh) / 2.0F;
            r.blurSquircle(fx, fy, fw, fh, 18.0F, 7.0F, BorderRadius.all(50.0F), 1.0F);
            r.drawSquircle(
                    fx,
                    fy,
                    fw,
                    fh,
                    7.0F,
                    BorderRadius.all(50.0F),
                    ColorUtil.getColor(0, 0, 0, 125));
            r.text(
                    FontRegistry.SF_SEMI,
                    fx + 25.0F,
                    fy + 46.0F,
                    47.0F,
                    this.editIndex >= 0
                            ? this.t("Изменить сервер", "Edit Server")
                            : this.t("Добавить сервер", "Add Server"),
                    new int[] {
                        ColorUtil.getColor(255, 255), ColorUtil.getColor(255, 211, 251, 255)
                    },
                    0.0F,
                    -1.0F);
            this.fNameX = fx + 24.0F;
            this.fNameY = fy + 70.0F;
            this.fNameW = fw - 48.0F;
            this.fNameH = 42.0F;
            r.rect(
                    this.fNameX,
                    this.fNameY,
                    this.fNameW,
                    this.fNameH,
                    10.0F,
                    ColorUtil.getColor(255, 255, 255, this.focusedField == 1 ? 22 : 12));
            r.rectOutline(
                    this.fNameX,
                    this.fNameY,
                    this.fNameW,
                    this.fNameH,
                    10.0F,
                    ColorUtil.getColor(255, 255, 255, this.focusedField == 1 ? 22 : 12),
                    1.0F);
            this.drawField(
                    r,
                    this.fNameX + 14.0F,
                    this.fNameY + this.fNameH / 2.0F + 7.0F,
                    this.nameInput.toString(),
                    this.t("Название сервера", "Server name"),
                    this.focusedField == 1);
            this.fAddrX = fx + 24.0F;
            this.fAddrY = fy + 124.0F;
            this.fAddrW = fw - 48.0F;
            this.fAddrH = 42.0F;
            r.rect(
                    this.fAddrX,
                    this.fAddrY,
                    this.fAddrW,
                    this.fAddrH,
                    10.0F,
                    ColorUtil.getColor(255, 255, 255, this.focusedField == 2 ? 22 : 12));
            r.rectOutline(
                    this.fAddrX,
                    this.fAddrY,
                    this.fAddrW,
                    this.fAddrH,
                    10.0F,
                    ColorUtil.getColor(255, 255, 255, this.focusedField == 2 ? 22 : 12),
                    1.0F);
            this.drawField(
                    r,
                    this.fAddrX + 14.0F,
                    this.fAddrY + this.fAddrH / 2.0F + 7.0F,
                    this.addrInput.toString(),
                    this.t("Адрес (ip или домен)", "Address (ip or domain)"),
                    this.focusedField == 2);
            float bw = (fw - 48.0F - 12.0F) / 2.0F;
            this.fSaveX = fx + 24.0F;
            this.fSaveY = fy + fh - 60.0F;
            this.fSaveW = bw;
            this.fSaveH = 42.0F;
            this.fCancelX = this.fSaveX + bw + 12.0F;
            this.fCancelY = this.fSaveY;
            this.fCancelW = bw;
            this.fCancelH = 42.0F;
            boolean saveHov =
                    this.mxFb >= this.fSaveX
                            && this.mxFb <= this.fSaveX + this.fSaveW
                            && this.myFb >= this.fSaveY
                            && this.myFb <= this.fSaveY + this.fSaveH;
            this.saveHover.update();
            this.saveHover.run(saveHov ? 1.0 : 0.0, 0.18, Easings.CUBIC_OUT);
            float sT = this.saveHover.get();
            r.rect(
                    this.fSaveX,
                    this.fSaveY,
                    this.fSaveW,
                    this.fSaveH,
                    10.0F,
                    ColorUtil.overCol(
                            ColorUtil.getColor(124, 176, 255, 40),
                            ColorUtil.getColor(124, 176, 255, 110),
                            sT));
            r.rectOutline(
                    this.fSaveX,
                    this.fSaveY,
                    this.fSaveW,
                    this.fSaveH,
                    10.0F,
                    ColorUtil.overCol(
                            ColorUtil.getColor(124, 176, 255, 55),
                            ColorUtil.getColor(124, 176, 255, 125),
                            sT),
                    1.0F);
            r.text(
                    FontRegistry.SF_SEMI,
                    this.fSaveX + 14.0F,
                    this.fSaveY + this.fSaveH / 2.0F + 7.0F,
                    29.0F,
                    this.t("Сохранить", "Save"),
                    ColorUtil.getColor(255, 255, 255));
            r.textRight(
                    FontRegistry.VESENCE,
                    this.fSaveX + this.fSaveW - 14.0F,
                    this.fSaveY + this.fSaveH / 2.0F + 6.0F,
                    26.0F,
                    "Y",
                    ColorUtil.getColor(255, 255, 255));
            boolean cancelHov =
                    this.mxFb >= this.fCancelX
                            && this.mxFb <= this.fCancelX + this.fCancelW
                            && this.myFb >= this.fCancelY
                            && this.myFb <= this.fCancelY + this.fCancelH;
            this.cancelHover.update();
            this.cancelHover.run(cancelHov ? 1.0 : 0.0, 0.18, Easings.CUBIC_OUT);
            float cT = this.cancelHover.get();
            r.rect(
                    this.fCancelX,
                    this.fCancelY,
                    this.fCancelW,
                    this.fCancelH,
                    10.0F,
                    ColorUtil.overCol(
                            ColorUtil.getColor(255, 125, 125, 60),
                            ColorUtil.getColor(255, 125, 125, 115),
                            cT));
            r.rectOutline(
                    this.fCancelX,
                    this.fCancelY,
                    this.fCancelW,
                    this.fCancelH,
                    10.0F,
                    ColorUtil.overCol(
                            ColorUtil.getColor(255, 125, 125, 75),
                            ColorUtil.getColor(255, 125, 125, 175),
                            cT),
                    1.0F);
            r.text(
                    FontRegistry.SF_SEMI,
                    this.fCancelX + 14.0F,
                    this.fCancelY + this.fCancelH / 2.0F + 7.0F,
                    29.0F,
                    this.t("Отмена", "Cancel"),
                    ColorUtil.getColor(255, 255, 255));
            r.textRight(
                    FontRegistry.VESENCE,
                    this.fCancelX + this.fCancelW - 14.0F,
                    this.fCancelY + this.fCancelH / 2.0F + 6.0F,
                    26.0F,
                    "X",
                    ColorUtil.getColor(255, 255, 255));
            r.popAlpha();
        }
    }

    private void drawField(
            Renderer2D r,
            float x,
            float baselineY,
            String text,
            String placeholder,
            boolean focused) {
        boolean blink = (System.currentTimeMillis() - this.cursorStart) / 500L % 2L == 0L;
        if (text.isEmpty() && !focused) {
            r.text(
                    FontRegistry.SF_MEDIUM,
                    x,
                    baselineY,
                    29.0F,
                    placeholder,
                    ColorUtil.getColor(130, 130, 145, 200));
        } else {
            r.text(
                    FontRegistry.SF_MEDIUM,
                    x,
                    baselineY,
                    29.0F,
                    focused && blink ? text + "|" : text,
                    ColorUtil.getColor(235, 235, 240, 255));
        }
    }

    public boolean mouseClicked(Click click, boolean doubled) {
        int button = click.button();
        boolean left = button == 0;
        boolean right = button == 1;
        if (!left && !right) {
            return super.mouseClicked(click, doubled);
        } else {
            MinecraftClient mc = MinecraftClient.getInstance();
            double scale =
                    (double) mc.getWindow().getFramebufferWidth() / mc.getWindow().getScaledWidth();
            float mx = (float) (click.x() * scale);
            float my = (float) (click.y() * scale);
            this.mouseDown = left;
            if (this.formOpen) {
                if (!left) {
                    return true;
                } else if (inside(mx, my, this.fNameX, this.fNameY, this.fNameW, this.fNameH)) {
                    this.focusedField = 1;
                    this.selectAll = false;
                    this.cursorStart = System.currentTimeMillis();
                    return true;
                } else if (inside(mx, my, this.fAddrX, this.fAddrY, this.fAddrW, this.fAddrH)) {
                    this.focusedField = 2;
                    this.selectAll = false;
                    this.cursorStart = System.currentTimeMillis();
                    return true;
                } else if (inside(mx, my, this.fSaveX, this.fSaveY, this.fSaveW, this.fSaveH)) {
                    this.saveForm();
                    return true;
                } else if (inside(
                        mx, my, this.fCancelX, this.fCancelY, this.fCancelW, this.fCancelH)) {
                    this.closeForm();
                    return true;
                } else {
                    return true;
                }
            } else if (left && inside(mx, my, this.addX, this.addY, this.addW, this.addH)) {
                this.openForm(-1);
                return true;
            } else if (left
                    && inside(mx, my, this.refreshX, this.refreshY, this.refreshW, this.refreshH)) {
                this.refreshList();
                return true;
            } else if (left && inside(mx, my, this.backX, this.backY, this.backW, this.backH)) {
                this.beginClose();
                return true;
            } else if (inside(mx, my, this.listX, this.listY, this.listW, this.listH)) {
                float sOff = this.scroll.getScroll();
                float delS = 45.0F;
                float delX = this.cardX + this.cardW - delS - 13.0F;

                for (int i = 0; i < this.entries.size(); i++) {
                    MultiplayerScreen.Entry e = this.entries.get(i);
                    if (!e.removing) {
                        float eY = e.displayY + sOff;
                        float delY = eY + (72.0F - delS) / 2.0F;
                        if (mx >= this.cardX
                                && mx <= this.cardX + this.cardW
                                && my >= eY
                                && my <= eY + 72.0F) {
                            if (right) {
                                this.openForm(i);
                                return true;
                            }

                            if (inside(mx, my, delX, delY, delS, delS)) {
                                this.removeEntry(i);
                                return true;
                            }

                            this.connect(e);
                            return true;
                        }
                    }
                }

                return true;
            } else {
                return super.mouseClicked(click, doubled);
            }
        }
    }

    public boolean mouseReleased(Click click) {
        this.mouseDown = false;
        return super.mouseReleased(click);
    }

    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!this.formOpen) {
            this.scroll.handleScroll(verticalAmount * 2.5);
        }

        return true;
    }

    public boolean charTyped(CharInput input) {
        if (this.formOpen && this.focusedField != 0) {
            StringBuilder buf = this.focusedField == 1 ? this.nameInput : this.addrInput;
            int cp = input.codepoint();
            if (cp >= 32 && cp < 127) {
                if (this.selectAll) {
                    buf.setLength(0);
                    this.selectAll = false;
                }

                if (buf.length() < 64) {
                    buf.append((char) cp);
                    this.cursorStart = System.currentTimeMillis();
                }

                return true;
            }
        }

        return super.charTyped(input);
    }

    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (key == 256) {
            if (this.formOpen) {
                this.closeForm();
                return true;
            } else {
                this.beginClose();
                return true;
            }
        } else {
            if (this.formOpen && this.focusedField != 0) {
                StringBuilder buf = this.focusedField == 1 ? this.nameInput : this.addrInput;
                boolean ctrl = ClipboardUtil.isCtrl(input.modifiers());
                if (ctrl && key == 65) {
                    this.selectAll = buf.length() > 0;
                    return true;
                }

                if (ctrl && key == 67) {
                    if (buf.length() > 0) {
                        ClipboardUtil.set(buf.toString());
                    }

                    return true;
                }

                if (ctrl && key == 88) {
                    if (buf.length() > 0) {
                        ClipboardUtil.set(buf.toString());
                        buf.setLength(0);
                        this.cursorStart = System.currentTimeMillis();
                    }

                    this.selectAll = false;
                    return true;
                }

                if (ctrl && key == 86) {
                    String base = this.selectAll ? "" : buf.toString();
                    String res = ClipboardUtil.appendFiltered(base, ClipboardUtil.get(), 64, 3);
                    buf.setLength(0);
                    buf.append(res);
                    this.selectAll = false;
                    this.cursorStart = System.currentTimeMillis();
                    return true;
                }

                if (key == 259) {
                    if (this.selectAll) {
                        buf.setLength(0);
                        this.selectAll = false;
                        this.cursorStart = System.currentTimeMillis();
                    } else if (buf.length() > 0) {
                        if (ctrl) {
                            buf.setLength(0);
                        } else {
                            buf.deleteCharAt(buf.length() - 1);
                        }

                        this.cursorStart = System.currentTimeMillis();
                    }

                    return true;
                }

                if (key == 258) {
                    this.selectAll = false;
                    this.focusedField = this.focusedField == 1 ? 2 : 1;
                    this.cursorStart = System.currentTimeMillis();
                    return true;
                }

                if (key == 257 || key == 335) {
                    this.selectAll = false;
                    this.saveForm();
                    return true;
                }
            }

            return super.keyPressed(input);
        }
    }

    public boolean shouldCloseOnEsc() {
        return false;
    }

    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    private static boolean inside(float px, float py, float x, float y, float w, float h) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    private void openForm(int index) {
        this.formOpen = true;
        this.editIndex = index;
        this.focusedField = 1;
        this.selectAll = false;
        this.cursorStart = System.currentTimeMillis();
        this.nameInput.setLength(0);
        this.addrInput.setLength(0);
        if (index >= 0 && index < this.entries.size()) {
            ServerInfo info = this.entries.get(index).info;
            if (info.name != null) {
                this.nameInput.append(info.name);
            }

            if (info.address != null) {
                this.addrInput.append(info.address);
            }
        }
    }

    private void closeForm() {
        this.formOpen = false;
        this.focusedField = 0;
        this.selectAll = false;
    }

    private void saveForm() {
        String name = this.nameInput.toString().trim();
        String addr = this.addrInput.toString().trim();
        if (name.isEmpty()) {
            name = addr;
        }

        if (addr.isEmpty()) {
            this.closeForm();
        } else {
            if (this.editIndex >= 0 && this.editIndex < this.serverList.size()) {
                ServerInfo info = this.serverList.get(this.editIndex);
                info.name = name;
                info.address = addr;
            } else {
                ServerInfo info = new ServerInfo(name, addr, ServerType.OTHER);
                this.serverList.add(info, false);
            }

            this.serverList.saveFile();
            this.rebuildEntries();
            this.closeForm();
            this.pingAll();
        }
    }

    private void refreshList() {
        this.serverList.loadFile();
        this.rebuildEntries();

        try {
            this.pinger.cancel();
        } catch (Throwable var2) {
        }

        this.pingAll();
        this.introStartMillis = System.currentTimeMillis();
    }

    private void beginClose() {
        if (!this.closing) {
            this.closing = true;
            this.closeStartMillis = System.currentTimeMillis();
        }
    }

    private void removeEntry(int index) {
        if (index >= 0 && index < this.entries.size()) {
            MultiplayerScreen.Entry e = this.entries.get(index);
            e.removing = true;
            e.alpha.run(0.0, 0.25, Easings.CUBIC_OUT);
            e.xAnim.run(60.0, 0.25, Easings.CUBIC_OUT);
            if (e.icon != null) {
                try {
                    e.icon.destroy();
                } catch (Throwable var5) {
                }

                e.icon = null;
                e.faviconLoaded = false;
            }

            try {
                this.serverList.remove(e.info);
                this.serverList.saveFile();
            } catch (Throwable var4) {
            }
        }
    }

    public void removed() {
        try {
            this.pinger.cancel();
        } catch (Throwable var5) {
        }

        for (MultiplayerScreen.Entry e : this.entries) {
            if (e.icon != null) {
                try {
                    e.icon.destroy();
                } catch (Throwable var4) {
                }

                e.icon = null;
            }
        }

        super.removed();
    }

    private void connect(MultiplayerScreen.Entry e) {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            ServerAddress addr = ServerAddress.parse(e.info.address);
            ConnectScreen.connect(this, mc, addr, e.info, false, null);
        } catch (Throwable var4) {
            System.err.println("[Diadlo client] connect failed: " + var4.getMessage());
        }
    }

    private static class Entry {
        ServerInfo info;
        final Animation2 alpha = new Animation2();
        final Animation2 xAnim = new Animation2();
        final Animation2 hover = new Animation2();
        final Animation2 delHover = new Animation2();
        float displayY = 0.0F;
        boolean removing = false;
        WorldIcon icon = null;
        byte[] faviconBytes = null;
        boolean faviconLoaded = false;

        Entry(ServerInfo info) {
            this.info = info;
        }
    }
}
