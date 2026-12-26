package diadlo.ui;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.textures.GpuTextureView;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.session.Session;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import diadlo.mixin.MinecraftClientAccessor;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.cfg.ConfigManager;
import diadlo.utils.math.ScrollUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.utils.ClipboardUtil;
import diadlo.utils.render.utils.SoundUtil;

import java.io.File;
import java.io.FileReader;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Environment(EnvType.CLIENT)
public class AccountSwitcherWindow {
    private final List<AccountSwitcherWindow.AccountEntry> entries = new ArrayList<>();
    private int selectedAccount = -1;
    private boolean inputOpen = false;
    private final StringBuilder nickInput = new StringBuilder();
    private long cursorStart = 0L;
    private final ScrollUtil scroll = new ScrollUtil();
    private static final float ROW_HEIGHT=48, ROW_GAP=6;
    private float listTop;
    private float widgetX;
    private float widgetY;
    private float widgetW;
    private float widgetH;
    private float addBtnX;
    private float addBtnY;
    private float addBtnSize = 17.0F;
    private float rndBtnX;
    private float rndBtnY;
    private float rndBtnSize = 17.0F;
    private float inputX;
    private float inputY;
    private float inputW;
    private float inputH = 20.0F;
    private final Animation2 addHoverAnim = new Animation2();
    private final Animation2 rndHoverAnim = new Animation2();
    private static final Random RNG = new Random();
    private static final String ACCOUNTS_FILE = "accounts.json";
    private static final Map<String, Integer> skinGlCache = new ConcurrentHashMap<>();
    private static final Set<String> fetching =
            Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final String[] GEN_PREFIX =
            new String[] {"", "", "", "x", "i", "Its", "Mr", "The", "Yt", "Not", "Im"};
    private static final String[] GEN_CORE =
            new String[] {
                "Shadow", "Ghost", "Dream", "Frost", "Night", "Dark", "Storm", "Blaze", "Wolf",
                "Raven", "Toxic", "Silent", "Rapid", "Void", "Ender", "Crystal", "Phantom",
                "Reaper", "Savage", "Cyber", "Vortex", "Solar", "Lunar", "Echo", "Fury", "Venom",
                "Nova", "Zen", "Sniper", "Clutch", "Swift", "Grim", "Hyper", "Prime", "Neon",
                "Pixel", "Frozen", "Rogue", "Titan", "Onyx", "Alex", "Max", "Leo", "Kai", "Neo",
                "Danil", "Nikita", "Roman", "Vlad", "Kirill", "Egor", "Timur", "Artem", "Milo",
                "Finn"
            };
    private static final String[] GEN_SUFFIX =
            new String[] {
                "", "", "", "x", "Yt", "Pro", "God", "HD", "gg", "Play", "TV", "Craft", "MC", "z"
            };

    public AccountSwitcherWindow() {
        this.cursorStart = System.currentTimeMillis();
        this.loadAccounts();
    }

    public List<AccountSwitcherWindow.AccountEntry> getEntries() {
        return this.entries;
    }

    public String getSelectedAccount() {
        if (this.selectedAccount >= 0 && this.selectedAccount < this.entries.size()) {
            return this.entries.get(this.selectedAccount).nick;
        } else {
            MinecraftClient mc = MinecraftClient.getInstance();
            return mc != null && mc.getSession() != null ? mc.getSession().getUsername() : "Player";
        }
    }

    private int resolveGlId(Identifier skinId) {
        if (skinId == null) {
            return 0;
        } else {
            try {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc != null && mc.getTextureManager() != null) {
                    AbstractTexture at = mc.getTextureManager().getTexture(skinId);
                    if (at != null) {
                        GpuTextureView view = at.getGlTextureView();
                        if (view != null && view.texture() instanceof GlTexture glTex) {
                            return glTex.getGlId();
                        }
                    }
                }
            } catch (Throwable var7) {
            }

            return 0;
        }
    }

    private int getSkinGlId(String name) {
        if (name != null && !name.isEmpty()) {
            Integer cached = skinGlCache.get(name);
            if (cached != null && cached > 0) {
                return cached;
            } else {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc == null) {
                    return 0;
                } else {
                    try {
                        ClientPlayNetworkHandler nh = mc.getNetworkHandler();
                        if (nh != null) {
                            PlayerListEntry entry = nh.getPlayerListEntry(name);
                            if (entry != null) {
                                SkinTextures tex = entry.getSkinTextures();
                                if (tex != null && tex.body() != null) {
                                    int glId = this.resolveGlId(tex.body().texturePath());
                                    if (glId != 0) {
                                        skinGlCache.put(name, glId);
                                        return glId;
                                    }
                                }
                            }
                        }
                    } catch (Throwable var10) {
                    }

                    if (!fetching.contains(name)) {
                        fetching.add(name);
                        UUID uuid =
                                UUID.nameUUIDFromBytes(
                                        ("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
                        GameProfile profile = new GameProfile(uuid, name);

                        try {
                            PlayerSkinProvider skinProvider = mc.getSkinProvider();
                            if (skinProvider != null) {
                                skinProvider
                                        .fetchSkinTextures(profile)
                                        .thenAccept(
                                                opt ->
                                                        opt.ifPresent(
                                                                st -> {
                                                                    if (st.body() != null) {
                                                                        mc.execute(
                                                                                () -> {
                                                                                    int idx =
                                                                                            this
                                                                                                    .resolveGlId(
                                                                                                            st.body()
                                                                                                                    .texturePath());
                                                                                    if (idx != 0) {
                                                                                        skinGlCache
                                                                                                .put(
                                                                                                        name,
                                                                                                        idx);
                                                                                    }
                                                                                });
                                                                    }
                                                                }));
                            }
                        } catch (Throwable var9) {
                        }
                    }

                    try {
                        UUID uuid =
                                UUID.nameUUIDFromBytes(
                                        ("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
                        SkinTextures def = DefaultSkinHelper.getSkinTextures(uuid);
                        if (def != null && def.body() != null) {
                            int id = this.resolveGlId(def.body().texturePath());
                            if (id != 0) {
                                return id;
                            }
                        }
                    } catch (Throwable var8) {
                    }

                    return 0;
                }
            }
        } else {
            return 0;
        }
    }

    public void drawAvatar(Renderer2D r, float x, float y, float size, String nick) {
        float round = 3.5F;
        int glId = this.getSkinGlId(nick);
        if (glId != 0) {
            r.drawRgbaTextureWithUVRoundedNearest(
                    glId, x, y, size, size, 0.125F, 0.125F, 0.25F, 0.25F, round);
            r.drawRgbaTextureWithUVRoundedNearest(
                    glId, x, y, size, size, 0.625F, 0.125F, 0.75F, 0.25F, round);
        } else {
            r.rect(x, y, size, size, round, ColorUtil.getColor(0, 0, 0, 80));
            r.textCenter(
                    FontRegistry.SF_BOLD,
                    x + size / 2.0F,
                    y + size / 2.0F + 4.0F,
                    11.0F,
                    nick != null && !nick.isEmpty() ? nick.substring(0, 1).toUpperCase() : "?",
                    ColorUtil.getColor(220, 235, 255, 220));
        }
    }

    public void render(Renderer2D r, float wx, float wy, float ww, float wh, float mx, float my) {
        this.widgetX = wx;
        this.widgetY = wy;
        this.widgetW = ww;
        this.widgetH = wh;
        this.cleanupRemoved();
        this.addBtnSize = this.rndBtnSize = 36;
        this.addBtnX = wx + ww - 136;
        this.rndBtnX = addBtnX - 150;
        this.addBtnY = this.rndBtnY = wy;
        r.text(FontRegistry.SF_MEDIUM,wx,wy+24,30,"Сохранено   " + entries.size(),0xffb3bdcc,0);
        for (int i=0;i<2;i++) {
            float x=i==0?rndBtnX:addBtnX;
            boolean over=mx>=x && mx<x+136 && my>=wy && my<wy+36;
            r.rect(x,wy,136,36,7,over?0xff394455:0xff252c38);
            r.textCenter(FontRegistry.SF_MEDIUM,x+68,wy+23,28,
                    i==0?"Случайный":inputOpen?"Отмена":"+ Добавить",0xffedf1fa);
        }
        float contentY = wy + 52;
        if (this.inputOpen) {
            this.inputX = wx;
            this.inputY = contentY;
            this.inputW = ww;
            this.inputH = 40F;
            r.rect(
                    this.inputX,
                    this.inputY,
                    this.inputW,
                    this.inputH, 7F, 0xff19202c);
            r.rectOutline(inputX,inputY,inputW,inputH,7,0xff54647b,1);
            String text = this.nickInput.toString();
            String placeholder = "Никнейм   ·   Enter для сохранения";
            float fontSize = 30F;
            float tx = this.inputX + 14;
            float ty = this.inputY + this.inputH / 2 + 5;
            if (text.isEmpty()) {
                r.text(
                        FontRegistry.SF_MEDIUM,
                        tx,
                        ty,
                        fontSize,
                        placeholder,
                        ColorUtil.getColor(255, 255, 255, 175),
                        0.0F);
            } else {
                r.text(
                        FontRegistry.SF_MEDIUM,
                        tx,
                        ty,
                        fontSize,
                        text,
                        ColorUtil.getColor(255, 255, 255, 255),
                        0.0F);
            }

            float blink = (float) Math.sin((System.currentTimeMillis() - this.cursorStart) / 180.0);
            int cursorAlpha = (int) (MathHelper.clamp((blink + 1.0F) * 0.5F, 0.05F, 1.0F) * 255.0F);
            float cursorX =
                    tx
                            + (text.isEmpty()
                                    ? 0.0F
                                    : r.measureText(FontRegistry.SF_MEDIUM, text, fontSize).width
                                            + 1.0F);
            r.text(
                    FontRegistry.SF_MEDIUM,
                    cursorX,
                    ty,
                    fontSize,
                    "_",
                    ColorUtil.getColor(255, 255, 255, cursorAlpha),
                    0.0F);
            contentY += this.inputH + 10;
        }

        float listX = wx;
        float listY = contentY;
        float listW = ww;
        float listH = wy + wh - contentY - 4.0F;
        listTop = listY;
        float itemH = ROW_HEIGHT;
        float itemGap = ROW_GAP;
        float totalListH = 0.0F;

        for (AccountSwitcherWindow.AccountEntry ex : this.entries) {
            if (!ex.removing) {
                totalListH += itemH + itemGap;
            }
        }

        this.scroll.setEnabled(true);
        this.scroll.setMax(totalListH, listH);
        this.scroll.update();
        float scrollOff = this.scroll.getScroll();
        r.pushClipRect(listX, contentY, listW, listH);
        MinecraftClient mc = MinecraftClient.getInstance();
        String currentNick =
                mc != null && mc.getSession() != null ? mc.getSession().getUsername() : "";
        float curItemY = contentY + scrollOff;
        if (this.entries.isEmpty()) {
            r.textCenter(
                    FontRegistry.SF_MEDIUM,
                    listX + listW / 2.0F,
                    contentY + listH / 2.0F + 3.0F,
                    30F,
                    "Список пуст",
                    ColorUtil.getColor(255, 255, 255, 90));
        } else {
            for (int i = 0; i < this.entries.size(); i++) {
                AccountSwitcherWindow.AccountEntry entry = this.entries.get(i);
                if (!entry.removing) {
                    boolean hovered =
                            mx >= listX
                                    && mx <= listX + listW
                                    && my >= curItemY
                                    && my <= curItemY + itemH
                                    && my >= listY
                                    && my <= listY + listH;
                    entry.hoverAnim.update();
                    entry.hoverAnim.run(hovered ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
                    float hT = entry.hoverAnim.get();
                    boolean isCurrent = entry.nick.equalsIgnoreCase(currentNick);
                    {
                        int alpha = (isCurrent ? 32 : 12) + (int)(15*hT);
                        r.rect(
                                listX,
                                curItemY,
                                listW,
                                itemH,
                                7F,
                                ColorUtil.getColor(255, 255, 255, alpha));
                    }

                    float avSize = 28F;
                    float avX = listX + 12;
                    float avY = curItemY + (itemH - avSize) / 2.0F;
                    this.drawAvatar(r, avX, avY, avSize, entry.nick);
                    float nickX = avX + avSize + 14;
                    float nickY = curItemY + itemH / 2 + 5;
                    int nickCol =
                            isCurrent
                                    ? ColorUtil.getColor(255, 255, 255, 255)
                                    : ColorUtil.overCol(
                                            ColorUtil.getColor(255, 255, 255, 175),
                                            ColorUtil.getColor(255, 255, 255, 235),
                                            hT);
                    r.text(
                            isCurrent ? FontRegistry.SF_BOLD : FontRegistry.SF_MEDIUM,
                            nickX,
                            nickY,
                            30F,
                            entry.nick,
                            nickCol,
                            0.0F);
                    if (isCurrent) r.text(FontRegistry.SF_MEDIUM,listX+listW-92,nickY,26,"Активен",0xffa6dbbe,0);
                    curItemY += itemH + itemGap;
                }
            }
        }

        r.popClipRect();
    }

    public boolean mouseClicked(float mx, float my, int button) {
        if (button==0 && mx >= this.addBtnX
                && mx <= this.addBtnX + 136
                && my >= this.addBtnY
                && my <= this.addBtnY + this.addBtnSize) {
            this.inputOpen = !this.inputOpen;
            if (this.inputOpen) {
                this.nickInput.setLength(0);
                this.cursorStart = System.currentTimeMillis();
            }

            SoundUtil.playUi("click", 1.0F);
            return true;
        } else if (button==0 && mx >= this.rndBtnX
                && mx <= this.rndBtnX + 136
                && my >= this.rndBtnY
                && my <= this.rndBtnY + this.rndBtnSize) {
            this.generateAccount();
            SoundUtil.playUi("click", 1.0F);
            return true;
        } else if (this.inputOpen
                && mx >= this.inputX
                && mx <= this.inputX + this.inputW
                && my >= this.inputY
                && my <= this.inputY + this.inputH) {
            this.cursorStart = System.currentTimeMillis();
            return true;
        } else {
            float listX = this.widgetX;
            float listY =
                    listTop;
            float listW = this.widgetW;
            float listH = this.widgetY + this.widgetH - listY - 4.0F;
            if (mx >= listX && mx <= listX + listW && my >= listY && my <= listY + listH) {
                float itemH = ROW_HEIGHT;
                float itemGap = ROW_GAP;
                float curItemY = listY + this.scroll.getScroll();

                for (int i = 0; i < this.entries.size(); i++) {
                    AccountSwitcherWindow.AccountEntry entry = this.entries.get(i);
                    if (!entry.removing) {
                        if (mx >= listX
                                && mx <= listX + listW
                                && my >= curItemY
                                && my <= curItemY + itemH) {
                            if (button == 1) {
                                this.removeEntry(i);
                                SoundUtil.playUi("click", 1.0F);
                            } else if (button == 0) {
                                this.selectedAccount = i;
                                this.saveAccounts();
                                this.applySession(entry.nick);
                                SoundUtil.playUi("click", 1.0F);
                            }

                            return true;
                        }

                        curItemY += itemH + itemGap;
                    }
                }

                return true;
            } else {
                return false;
            }
        }
    }

    public boolean keyPressed(int key) {
        if (!this.inputOpen) {
            return false;
        } else if (key == 256) {
            this.inputOpen = false;
            return true;
        } else if (key == 257 || key == 335) {
            String nick = this.nickInput.toString().trim();
            if (!nick.isEmpty()) {
                this.addAccount(nick);
                this.inputOpen = false;
                SoundUtil.playUi("click", 1.0F);
            }

            return true;
        } else if (key == 259) {
            if (this.nickInput.length() > 0) {
                if (MinecraftClient.getInstance().isCtrlPressed()) {
                    this.nickInput.setLength(0);
                } else {
                    this.nickInput.deleteCharAt(this.nickInput.length() - 1);
                }

                this.cursorStart = System.currentTimeMillis();
            }

            return true;
        } else if (MinecraftClient.getInstance().isCtrlPressed() && key == 86) {
            String clip = ClipboardUtil.get();
            if (clip != null) {
                String filtered = clip.replaceAll("[^a-zA-Z0-9_]", "");
                if (this.nickInput.length() + filtered.length() <= 16) {
                    this.nickInput.append(filtered);
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean charTyped(CharInput input) {
        if (!this.inputOpen) {
            return false;
        } else {
            int cp = input.codepoint();
            if ((cp >= 97 && cp <= 122 || cp >= 65 && cp <= 90 || cp >= 48 && cp <= 57 || cp == 95)
                    && this.nickInput.length() < 16) {
                this.nickInput.append((char) cp);
                this.cursorStart = System.currentTimeMillis();
                return true;
            } else {
                return false;
            }
        }
    }

    public void scroll(double amount) {
        this.scroll.handleScroll(amount * 2.5);
    }

    private void removeEntry(int idx) {
        if (idx >= 0 && idx < this.entries.size()) {
            AccountSwitcherWindow.AccountEntry e = this.entries.get(idx);
            e.removing = true;
            if (this.selectedAccount == idx) {
                this.selectedAccount = -1;
            } else if (this.selectedAccount > idx) {
                this.selectedAccount--;
            }

            this.saveAccounts();
        }
    }

    private void addAccount(String nick) {
        if (nick != null && !nick.trim().isEmpty()) {
            nick = nick.trim();

            for (AccountSwitcherWindow.AccountEntry e : this.entries) {
                if (!e.removing && e.nick.equalsIgnoreCase(nick)) {
                    this.applySession(nick);
                    return;
                }
            }

            AccountSwitcherWindow.AccountEntry entry =
                    new AccountSwitcherWindow.AccountEntry(
                            nick, "", new SimpleDateFormat("dd.MM.yy - HH:mm").format(new Date()));
            this.entries.add(entry);
            this.selectedAccount = this.entries.size() - 1;
            this.saveAccounts();
            this.applySession(nick);
        }
    }

    public void generateAccount() {
        String nick = generateNick();

        for (int tries = 0; tries < 5; tries++) {
            boolean exists = false;

            for (AccountSwitcherWindow.AccountEntry e : this.entries) {
                if (!e.removing && e.nick.equalsIgnoreCase(nick)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                break;
            }

            nick = generateNick();
        }

        this.addAccount(nick);
    }

    private static String generateNick() {
        StringBuilder sb = new StringBuilder(18);
        int form = RNG.nextInt(4);
        if (RNG.nextInt(3) == 0) {
            sb.append(GEN_PREFIX[RNG.nextInt(GEN_PREFIX.length)]);
        }

        sb.append(GEN_CORE[RNG.nextInt(GEN_CORE.length)]);
        if (form == 0 || form == 3) {
            if (sb.length() < 11) {
                sb.append(GEN_CORE[RNG.nextInt(GEN_CORE.length)]);
            }
        } else if (RNG.nextInt(2) == 0) {
            sb.append(GEN_SUFFIX[RNG.nextInt(GEN_SUFFIX.length)]);
        }

        int tail = RNG.nextInt(3);
        if (tail == 0) {
            sb.append('_').append(2005 + RNG.nextInt(15));
        } else if (tail == 1) {
            sb.append(100 + RNG.nextInt(9900));
        } else {
            sb.append('_').append(RNG.nextInt(100));
        }

        if (sb.length() > 16) {
            sb.setLength(16);
        }

        return sb.toString();
    }

    private void saveAccounts() {
        try {
            JsonArray arr = new JsonArray();

            for (AccountSwitcherWindow.AccountEntry entry : this.entries) {
                if (!entry.removing) {
                    JsonObject obj = new JsonObject();
                    obj.addProperty("nick", entry.nick);
                    obj.addProperty("purpose", entry.server);
                    obj.addProperty("date", entry.addedDate);
                    arr.add(obj);
                }
            }

            JsonObject root = new JsonObject();
            root.add("accounts", arr);
            root.addProperty("selected", this.selectedAccount);
            Path file = accountFile();
            Path temp = Files.createTempFile(file.getParent(), "accounts-", ".tmp");
            try {
                Files.writeString(temp, new GsonBuilder().setPrettyPrinting().create().toJson(root));
                try {
                    Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException unsupported) {
                    Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);
                }
            } finally { Files.deleteIfExists(temp); }
        } catch (Exception failure) {
            System.err.println("Could not save local profile list: " + failure.getClass().getSimpleName());
        }
    }

    private static Path accountFile() throws java.io.IOException {
        Path dir = diadlo.Diadlo.get.root.toPath();
        Files.createDirectories(dir);
        Path file = dir.resolve(ACCOUNTS_FILE);
        Path previous = ConfigManager.configDirectory.toPath().resolve(ACCOUNTS_FILE);
        if (!Files.exists(file) && Files.isRegularFile(previous)) {
            JsonElement old = JsonParser.parseString(Files.readString(previous));
            if (old.isJsonObject() && old.getAsJsonObject().get("accounts") instanceof JsonArray)
                Files.move(previous,file);
        }
        return file;
    }

    private void loadAccounts() {
        try {
            File f = accountFile().toFile();
            if (!f.isFile()) return;
            try (FileReader reader = new FileReader(f, StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                if (root.has("accounts")) {
                    for (JsonElement el : root.getAsJsonArray("accounts")) {
                        String nick = "";
                        String server = "";
                        String date = "";
                        if (el.isJsonObject()) {
                            JsonObject o = el.getAsJsonObject();
                            nick = o.has("nick") ? o.get("nick").getAsString() : "";
                            server = o.has("purpose") ? o.get("purpose").getAsString() : "";
                            date = o.has("date") ? o.get("date").getAsString() : "";
                        } else {
                            nick = el.getAsString();
                        }

                        AccountSwitcherWindow.AccountEntry entry =
                                new AccountSwitcherWindow.AccountEntry(nick, server, date);
                        this.entries.add(entry);
                    }
                }

                if (root.has("selected")) {
                    this.selectedAccount = root.get("selected").getAsInt();
                    this.applySession();
                }
            }
        } catch (Exception var12) {
            System.err.println("Local profile list could not be read");
        }
    }

    private void cleanupRemoved() {
        this.entries.removeIf(e -> e.removing);
    }

    private void applySession() {
        String nick = this.getSelectedAccount();
        this.applySession(nick);
    }

    private void applySession(String nick) {
        if (nick != null && !nick.isEmpty()) {
            try {
                MinecraftClient mc = MinecraftClient.getInstance();
                Session session =
                        new Session(
                                nick, UUID.randomUUID(), "", Optional.empty(), Optional.empty());
                ((MinecraftClientAccessor) mc).setSession(session);
            } catch (Exception var4) {
            }
        }
    }

    public static class AccountEntry {
        public final String nick;
        public final String server;
        public final String addedDate;
        public final Animation2 hoverAnim = new Animation2();
        public final Animation2 alphaAnim = new Animation2();
        public boolean removing = false;

        AccountEntry(String nick, String server, String addedDate) {
            this.nick = nick;
            this.server = server;
            this.addedDate = addedDate;
            this.alphaAnim.set(1.0);
        }
    }
}
