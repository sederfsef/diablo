package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.friends.FriendStorage;
import diadlo.utils.other.ReplaceUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@IModule(
        name = "NameProtect",
        description = "Скрывает ваш никнейм и приватность на стримах",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public class NameProtect extends Module {
    private static NameProtect instance;
    public static String fakeName = "";
    private static final String BRAND = "diadlo";
    public StringSetting name = new StringSetting("Ваше новое имя", "Player");
    public BooleanSetting hideFriends = new BooleanSetting("Скрывать друзей", false);
    public StringSetting friendFakeName =
            new StringSetting("Имя для друзей", "Friend").hidden(() -> !this.hideFriends.get());
    public BooleanSetting streamerMode = new BooleanSetting("Режим media", false);
    public BooleanSetting grief = new BooleanSetting("Скрывать Аннархию", false);
    public BooleanSetting hideSpheres = new BooleanSetting("Скрывать шары/сферы", false);
    public BooleanSetting defaultSkins = new BooleanSetting("Дефолтные скины", false);
    public BooleanSetting hideFrames = new BooleanSetting("Скрывать рамки/баннеры", false);
    public BooleanSetting hideServerWords = new BooleanSetting("Скрывать сервер", false);
    private static final Pattern ANARCHY_PATTERN =
            Pattern.compile(
                    "((?:Анархи[яи]|Anarchy|Лайт|Lite|Классик|Classic|Classik|Гриф(?:ерский)?)\\s*(?:PvP\\s*)?(?:[#№:\\-]|\\s)+)(\\d{1,4})",
                    2);
    private static final Pattern HOLY_PATTERNS =
            Pattern.compile("(?:play\\.)?(?:holyworld|hollyworld|playhw)(?:\\.[a-z0-9_.-]+)*", 2);
    private static final Pattern HOLY_NAME =
            Pattern.compile("Holy\\s*World|HolyWorld|HollyWorld", 2);
    private static final Pattern IP_PATTERN =
            Pattern.compile(
                    "(?<![A-Za-z0-9_-])(?:(?:[a-z0-9-]+\\.)+[a-z]{2,63}|(?:\\d{1,3}\\.){3}\\d{1,3})(?::\\d{1,5})?(?![A-Za-z0-9_-])",
                    2);
    private static final Pattern COORDS_PATTERN =
            Pattern.compile(
                    "(?<![\\d.-])-?\\d{1,8}(?:\\.\\d+)?(?:\\s*(?:,|/|;)\\s*)-?\\d{1,8}(?:\\.\\d+)?(?:\\s*(?:,|/|;)\\s*)-?\\d{1,8}(?:\\.\\d+)?(?![\\d.])");
    private static final Pattern XYZ_PATTERN =
            Pattern.compile("(?:(?:[xXyYzZ])\\s*[:=]\\s*-?\\d{1,8}(?:\\.\\d+)?\\s*[,;/]?\\s*){3}");
    private static final Pattern SERVER_WORD_PATTERN =
            Pattern.compile(
                    "(?iu)\\b(?:spooky\\s*time|funtime|spookytime|fun\\s*time|sky\\s*wars|skywars|spooky|skyblock|skypvp|(?:spooky|funtime|fun|sky|time)(?=[\\s.\\-#:!,]|\\d|$))(?:\\.(?:su|net|ru|com|org|gg|fun|club|pro|online))?",
                    256);
    private static final int RED_DARK_RED_RGB_C = 16733525;
    private static final int RED_DARK_RED_RGB_4 = 11141120;
    private static final int WHITE_RGB = 16777215;
    private static final String[] CENSORED_COMMANDS =
            new String[] {
                "/tpa", "/login", "/l", "/reg", "/register", "/warp", "/pay", ".friend add"
            };
    private static final String[] CENSORED_COMMANDS_FROM_START = new String[] {"/an"};
    private final Map<String, String> playerObfuscationMap = new HashMap<>();
    private String lastServerIp = "";
    private int lastPlayerAge = -1;
    private Pattern compiledPlayerPattern;
    private boolean needsPatternRebuild = true;
    private static final int PATTERN_CACHE_LIMIT = 64;
    private static final Map<String, Pattern> PATTERN_CACHE =
            new LinkedHashMap<String, Pattern>(16, 0.75F, true) {
                @Override
                protected boolean removeEldestEntry(Entry<String, Pattern> eldest) {
                    return this.size() > 64;
                }
            };
    private static final String[] SPHERE_ITEM_KEYWORDS =
            new String[] {"сфера", "сферу", "сферы", "шар", "orb", "sphere"};
    private static final Map<UUID, NameProtect.HeadStack> HEAD_STACK_CACHE =
            new ConcurrentHashMap<>();

    public NameProtect() {
        instance = this;
        this.addSettings(
                this.name,
                this.hideFriends,
                this.friendFakeName,
                this.streamerMode,
                this.grief,
                this.hideSpheres,
                this.defaultSkins,
                this.hideFrames,
                this.hideServerWords);
    }

    @Override
    public String getDisplayName() {
        return "Streamer Mode";
    }

    @EventInit
    private void onUpdate(EventUpdate e) {
        fakeName = this.getFormattedReplacementString();
        if (this.streamerMode.get()) {
            this.updateStreamerPlayers();
        }
    }

    private void updateStreamerPlayers() {
        if (mc.player != null && mc.player.networkHandler != null) {
            String serverIp =
                    mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "";
            if (!Objects.equals(this.lastServerIp, serverIp)) {
                this.playerObfuscationMap.clear();
                this.lastServerIp = serverIp;
                this.lastPlayerAge = -1;
                this.needsPatternRebuild = true;
            }

            if (this.lastPlayerAge != mc.player.age) {
                this.lastPlayerAge = mc.player.age;

                for (PlayerListEntry entry : mc.player.networkHandler.getPlayerList()) {
                    if (entry.getProfile() != null) {
                        String pName = entry.getProfile().name();
                        String pId =
                                entry.getProfile().id() != null
                                        ? entry.getProfile().id().toString()
                                        : pName.toLowerCase(Locale.ROOT);
                        this.registerPlayerForObfuscation(pName, pId);
                    }
                }

                if (mc.world != null) {
                    for (PlayerEntity p : mc.world.getPlayers()) {
                        this.registerPlayerForObfuscation(
                                p.getName().getString(), p.getUuidAsString());
                    }
                }
            }
        }
    }

    private void registerPlayerForObfuscation(String pName, String pId) {
        if (this.isValidPlayerName(pName)
                && mc.getSession() != null
                && !pName.equalsIgnoreCase(mc.getSession().getUsername())) {
            this.playerObfuscationMap.computeIfAbsent(
                    pName,
                    k -> {
                        this.needsPatternRebuild = true;
                        return this.generatePlayerId(pId);
                    });
        }
    }

    private String generatePlayerId(String idStr) {
        int code = Math.floorMod(idStr.hashCode(), 900) + 100;
        Set<String> existing = new HashSet<>(this.playerObfuscationMap.values());

        for (int i = 0; i < 900; i++) {
            String candidate = "P" + code;
            if (!existing.contains(candidate)) {
                return candidate;
            }

            if (++code > 999) {
                code = 100;
            }
        }

        return "P" + (this.playerObfuscationMap.size() + 1000);
    }

    private boolean isValidPlayerName(String s) {
        if (s != null && s.length() >= 3 && s.length() <= 16) {
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if ((c < 'A' || c > 'Z')
                        && (c < 'a' || c > 'z')
                        && (c < '0' || c > '9')
                        && c != '_') {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public static String getReplaced(String input) {
        NameProtect np = instance;
        if (np != null && np.enable && input != null) {
            String replacement = np.getFormattedReplacementString();
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null) {
                if (mc.getSession() != null && mc.getSession().getUsername() != null) {
                    input = np.replaceIgnoreCase(input, mc.getSession().getUsername(), replacement);
                }

                if (mc.player != null && mc.player.getName() != null) {
                    String pName = mc.player.getName().getString();
                    if (mc.getSession() == null
                            || !pName.equalsIgnoreCase(mc.getSession().getUsername())) {
                        input = np.replaceIgnoreCase(input, pName, replacement);
                    }
                }
            }

            if (np.hideFriends.get()) {
                String friendName = np.friendFakeName.get();
                if (friendName == null || friendName.isBlank()) {
                    friendName = "Friend";
                }

                for (String friend : FriendStorage.getFriends()) {
                    input = np.replaceIgnoreCase(input, friend, friendName);
                }
            }

            return input;
        } else {
            return input;
        }
    }

    public static boolean isEnabled() {
        return instance != null && instance.enable;
    }

    public static NameProtect getInstance() {
        return instance;
    }

    public boolean mightContainTarget(String text) {
        if (text != null && !text.isEmpty()) {
            MinecraftClient client = mc != null ? mc : MinecraftClient.getInstance();
            if (client != null) {
                if (client.getSession() != null
                        && client.getSession().getUsername() != null
                        && ReplaceUtils.containsIgnoreCase(
                                text, client.getSession().getUsername())) {
                    return true;
                }

                if (client.player != null && client.player.getName() != null) {
                    String pName = client.player.getName().getString();
                    if (ReplaceUtils.containsIgnoreCase(text, pName)) {
                        return true;
                    }
                }
            }

            if (this.hideFriends.get()) {
                for (String friend : FriendStorage.getFriends()) {
                    if (ReplaceUtils.containsIgnoreCase(text, friend)) {
                        return true;
                    }
                }
            }

            if (this.streamerMode.get()) {
                Pattern p = this.getPlayerObfuscationPattern();
                if (p != null && p.matcher(text).find()) {
                    return true;
                }

                if (COORDS_PATTERN.matcher(text).find()) {
                    return true;
                }

                if (ANARCHY_PATTERN.matcher(text).find()) {
                    return true;
                }

                if (HOLY_NAME.matcher(text).find()) {
                    return true;
                }

                if (IP_PATTERN.matcher(text).find()) {
                    return true;
                }
            }

            return !this.grief.get()
                            || !text.contains("Анархия-")
                                    && !text.contains("ГРИФ #")
                                    && !ReplaceUtils.containsIgnoreCase(text, "funtime.su")
                                    && !ReplaceUtils.containsIgnoreCase(text, "spookytime.net")
                    ? this.hideServerWords.get() && SERVER_WORD_PATTERN.matcher(text).find()
                    : true;
        } else {
            return false;
        }
    }

    public boolean mightContainTarget(Text text) {
        if (text == null) {
            return false;
        } else {
            String raw = text.getString();
            return raw != null && !raw.isEmpty() ? this.mightContainTarget(raw) : false;
        }
    }

    public String patch(String text) {
        if (this.shouldPatch() && this.mightContainTarget(text)) {
            String replacement = this.getFormattedReplacementString();
            String out = text;
            if (mc.getSession() != null && mc.getSession().getUsername() != null) {
                out = this.replaceIgnoreCase(text, mc.getSession().getUsername(), replacement);
            }

            if (mc.player != null && mc.player.getName() != null) {
                String pName = mc.player.getName().getString();
                if (mc.getSession() == null
                        || !pName.equalsIgnoreCase(mc.getSession().getUsername())) {
                    out = this.replaceIgnoreCase(out, pName, replacement);
                }
            }

            if (this.hideFriends.get()) {
                String friendName = this.friendFakeName.get();
                if (friendName == null || friendName.isBlank()) {
                    friendName = "Friend";
                }

                for (String friend : FriendStorage.getFriends()) {
                    out = this.replaceIgnoreCase(out, friend, friendName);
                }
            }

            if (this.streamerMode.get()) {
                out = this.patchStreamerMode(out);
            }

            return this.patchGrief(out);
        } else {
            return text;
        }
    }

    public String patchIncomingText(String text) {
        return this.patch(text);
    }

    public Text patchText(Text text) {
        if (text == null) {
            return null;
        } else if (this.shouldPatch() && this.mightContainTarget(text)) {
            String replacement = this.getReplacementName();
            Style repStyle = getReplacementStyle();
            Text output = text;
            if (mc.getSession() != null && mc.getSession().getUsername() != null) {
                output =
                        ReplaceUtils.replace(
                                text, mc.getSession().getUsername(), replacement, repStyle);
            }

            if (mc.player != null && mc.player.getName() != null) {
                String pName = mc.player.getName().getString();
                if (mc.getSession() == null
                        || !pName.equalsIgnoreCase(mc.getSession().getUsername())) {
                    output = ReplaceUtils.replace(output, pName, replacement, repStyle);
                }
            }

            if (this.hideFriends.get()) {
                String friendName = this.friendFakeName.get();
                if (friendName == null || friendName.isBlank()) {
                    friendName = "Friend";
                }

                for (String friend : FriendStorage.getFriends()) {
                    output = ReplaceUtils.replace(output, friend, friendName);
                }
            }

            if (this.streamerMode.get()) {
                Pattern p = this.getPlayerObfuscationPattern();
                if (p != null) {
                    for (Entry<String, String> entry : this.playerObfuscationMap.entrySet()) {
                        if (ReplaceUtils.containsIgnoreCase(output.getString(), entry.getKey())) {
                            output = ReplaceUtils.replace(output, entry.getKey(), entry.getValue());
                        }
                    }
                }
            }

            return output;
        } else {
            return text;
        }
    }

    private String patchStreamerMode(String text) {
        if (text != null && !text.isEmpty()) {
            text = this.obfuscatePlayers(text);
            text = XYZ_PATTERN.matcher(text).replaceAll("");
            if (!text.contains("$")
                    && !text.contains("₽")
                    && !text.contains("€")
                    && !text.contains("¤")
                    && !text.toLowerCase(Locale.ROOT).contains("цена")
                    && !text.toLowerCase(Locale.ROOT).contains("price")) {
                text = COORDS_PATTERN.matcher(text).replaceAll("—");
            }

            Matcher anarchyMatcher = ANARCHY_PATTERN.matcher(text);
            if (anarchyMatcher.find()) {
                text = anarchyMatcher.replaceAll("$1—");
            }

            text = HOLY_PATTERNS.matcher(text).replaceAll("server.local");
            text = HOLY_NAME.matcher(text).replaceAll("Server");
            return IP_PATTERN.matcher(text).replaceAll("server.local");
        } else {
            return text;
        }
    }

    private String obfuscatePlayers(String text) {
        Pattern pattern = this.getPlayerObfuscationPattern();
        if (pattern == null) {
            return text;
        } else {
            Matcher matcher = pattern.matcher(text);
            if (!matcher.find()) {
                return text;
            } else {
                StringBuffer sb = new StringBuffer();

                do {
                    String match = matcher.group();
                    String repl = this.playerObfuscationMap.get(match);
                    matcher.appendReplacement(
                            sb, Matcher.quoteReplacement(repl != null ? repl : match));
                } while (matcher.find());

                matcher.appendTail(sb);
                return sb.toString();
            }
        }
    }

    private Pattern getPlayerObfuscationPattern() {
        if (this.needsPatternRebuild) {
            if (this.playerObfuscationMap.isEmpty()) {
                this.compiledPlayerPattern = null;
            } else {
                List<String> keys = new ArrayList<>(this.playerObfuscationMap.keySet());
                keys.sort(Comparator.comparingInt(String::length).reversed());
                StringBuilder sb = new StringBuilder("(?<![A-Za-z0-9_])(?:");

                for (int i = 0; i < keys.size(); i++) {
                    if (i > 0) {
                        sb.append('|');
                    }

                    sb.append(Pattern.quote(keys.get(i)));
                }

                sb.append(")(?![A-Za-z0-9_])");
                this.compiledPlayerPattern = Pattern.compile(sb.toString());
            }

            this.needsPatternRebuild = false;
        }

        return this.compiledPlayerPattern;
    }

    public String getReplacementName() {
        String value = this.name.get();
        return value != null && !value.isBlank() ? value : "diadlo";
    }

    public static Style getReplacementStyle() {
        int color = ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL) & 16777215;
        return Style.EMPTY.withColor(TextColor.fromRgb(color)).withFormatting(Formatting.BOLD);
    }

    public String getFormattedReplacementString() {
        String baseName = this.getReplacementName();
        int color = ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL) & 16777215;
        String hex = String.format(Locale.ROOT, "%06x", color);
        StringBuilder sb = new StringBuilder(24 + baseName.length());
        sb.append("§x");

        for (int i = 0; i < 6; i++) {
            sb.append('§').append(hex.charAt(i));
        }

        sb.append("§l").append(baseName).append("§r");
        return sb.toString();
    }

    public boolean shouldHideGrief() {
        return this.grief.get();
    }

    public boolean isCensorChatEnabled() {
        return false;
    }

    public int getCensorStartIndex(String text) {
        if (this.isCensorChatEnabled() && text != null && !text.isEmpty()) {
            String lower = text.toLowerCase(Locale.ROOT);

            for (String cmd : CENSORED_COMMANDS_FROM_START) {
                if (lower.startsWith(cmd) || cmd.startsWith(lower)) {
                    return 0;
                }
            }

            for (String cmdx : CENSORED_COMMANDS) {
                if (lower.startsWith(cmdx)) {
                    int len = cmdx.length();
                    if (lower.length() == len) {
                        return len;
                    }

                    if (lower.charAt(len) == ' ') {
                        return len;
                    }
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    private String replaceIgnoreCase(String text, String target, String replacement) {
        if (text != null && target != null && !target.isEmpty()) {
            Pattern pattern = getOrCachePattern(target);
            return pattern.matcher(text).replaceAll(Matcher.quoteReplacement(replacement));
        } else {
            return text;
        }
    }

    private static Pattern getOrCachePattern(String target) {
        synchronized (PATTERN_CACHE) {
            Pattern cached = PATTERN_CACHE.get(target);
            if (cached != null) {
                return cached;
            } else {
                Pattern compiled = Pattern.compile(Pattern.quote(target), 2);
                PATTERN_CACHE.put(target, compiled);
                return compiled;
            }
        }
    }

    private String patchGrief(String text) {
        if (text == null) {
            return null;
        } else {
            String out = text;
            if (this.grief.get()) {
                out = text.replaceAll("Анархия-\\d+", "diadlo");
                out = out.replaceAll("ГРИФ #\\d+", "diadlo");
                out = out.replaceAll("(?i)funtime\\.su", "diadlo");
                out = out.replaceAll("(?i)spookytime\\.net", "diadlo");
            }

            return this.patchServerWords(out);
        }
    }

    private String patchServerWords(String text) {
        if (text != null && !text.isEmpty() && this.hideServerWords.get()) {
            String stripped = stripColorCodes(text);
            if (!SERVER_WORD_PATTERN.matcher(stripped).find()) {
                return text;
            } else {
                String replaced = SERVER_WORD_PATTERN.matcher(stripped).replaceAll("diadlo");
                return replaced.replaceAll(
                        Pattern.quote("diadlo") + "(?:[\\s\\-]*" + Pattern.quote("diadlo") + ")+",
                        "diadlo");
            }
        } else {
            return text;
        }
    }

    private static String stripColorCodes(String s) {
        if (s == null) {
            return "";
        } else {
            String out = s.replaceAll("(?i)&#[0-9a-f]{6}", "");
            out = out.replaceAll("[<{][0-9a-fA-F]{6}[>}]", "");
            return out.replaceAll("(?i)[§&$][0-9a-fk-orx]", "");
        }
    }

    public String applyServerWords(String text) {
        return this.patchServerWords(text);
    }

    public String patchServerAndGrief(String text) {
        return this.patchGrief(text);
    }

    public boolean shouldHideSpheres() {
        return this.enable && this.hideSpheres.get();
    }

    public boolean isSphereItemName(String displayName) {
        if (displayName != null && !displayName.isEmpty()) {
            String lower = displayName.toLowerCase(Locale.ROOT);

            for (String kw : SPHERE_ITEM_KEYWORDS) {
                if (lower.contains(kw)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public ItemStack buildHeadReplacement(PlayerEntity holder) {
        if (holder == null) {
            return null;
        } else {
            UUID uuid = holder.getUuid();
            if (uuid == null) {
                return null;
            } else {
                NameProtect.HeadStack cached = HEAD_STACK_CACHE.get(uuid);
                if (cached != null && cached.stack != null) {
                    return cached.stack;
                } else {
                    try {
                        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
                        head.set(
                                DataComponentTypes.PROFILE,
                                ProfileComponent.ofStatic(holder.getGameProfile()));
                        NameProtect.HeadStack hs = new NameProtect.HeadStack();
                        hs.stack = head;
                        HEAD_STACK_CACHE.put(uuid, hs);
                        return head;
                    } catch (Throwable var6) {
                        return null;
                    }
                }
            }
        }
    }

    public boolean shouldForceDefaultSkins() {
        return this.enable && this.defaultSkins.get();
    }

    public boolean shouldHideFrames() {
        return this.enable && this.hideFrames.get();
    }

    public boolean shouldScoreboardRedToWhite() {
        return false;
    }

    public int remapScoreboardColor(int argb) {
        if (!this.shouldScoreboardRedToWhite()) {
            return argb;
        } else {
            int rgb = argb & 16777215;
            int alpha = argb & 0xFF000000;
            return isRedColor(rgb) ? alpha | 16777215 : argb;
        }
    }

    public Text recolorRedToWhite(Text text) {
        return text != null && this.shouldScoreboardRedToWhite() ? rebuildRedToWhite(text) : text;
    }

    private static Text rebuildRedToWhite(Text node) {
        Style style = node.getStyle();
        TextColor color = style.getColor();
        if (color != null && isRedColor(color.getRgb() & 16777215)) {
            style = style.withColor(TextColor.fromRgb(16777215));
        }

        MutableText rebuilt = MutableText.of(node.getContent()).setStyle(style);

        for (Text sibling : node.getSiblings()) {
            rebuilt.append(rebuildRedToWhite(sibling));
        }

        return rebuilt;
    }

    private static boolean isRedColor(int rgb) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        return r >= 90 && g <= 120 && b <= 120 && r - g >= 45 && r - b >= 45;
    }

    private boolean shouldPatch() {
        return this.enable && mc != null && mc.player != null && mc.world != null;
    }

    private static final class HeadStack {
        ItemStack stack;
    }
}
