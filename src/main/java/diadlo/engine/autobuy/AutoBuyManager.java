package diadlo.engine.autobuy;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.impl.EventUpdate;
import diadlo.event.impl.HandledScreenEvent;
import diadlo.module.impl.misc.AuctionHelper;
import diadlo.utils.misc.ChatUtil;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Environment(EnvType.CLIENT)
public class AutoBuyManager {
    private static AutoBuyManager instance;
    public boolean autoBuyEnabled = false;
    public boolean checkBalance = true;
    public boolean filterThorns = true;
    public boolean playSound = true;
    public boolean autoDetectServer = true;
    public boolean parseUnitPrice = true;
    public boolean parseSeller = true;
    public boolean ignoreUnavailable = true;
    public boolean highlightCheapest = true;
    public boolean unitPriceTooltip = true;
    public boolean chatNotifications = true;
    private final Set<AutoBuyEntry> enabledEntries = new HashSet<>();
    private long lastPurchaseTime = 0L;
    private static final long PURCHASE_COOLDOWN_MS = 250L;
    private static final Pattern PATTERN_FUNTIME = Pattern.compile("(?iu)цен[аa].*?([0-9,]+)");
    private static final Pattern PATTERN_SPOOKY =
            Pattern.compile("(?iu)\\$\\s*цена:\\s*\\$([0-9,]+)");
    private static final Pattern PATTERN_HOLY = Pattern.compile("(?iu)цена:\\s*([\\d ]+)¤");
    private static final Pattern PATTERN_HOLY_UNIT =
            Pattern.compile("(?iu)цена за 1 ед\\.:\\s*([\\d ]+)¤");
    private static final Pattern PATTERN_GENERAL =
            Pattern.compile("(?iu)цен[аa]\\s*:?\\s*([\\d\\s,.]+)");
    private static final Pattern PATTERN_QUANTITY =
            Pattern.compile("(?iu)(?:кол(?:-во|во|ичество)?)\\s*:?\\s*(\\d+)");
    private static final Pattern PATTERN_SELLER = Pattern.compile("(?iu)продавец:\\s*(\\S+)");
    private static final Pattern BALANCE_PATTERN =
            Pattern.compile(
                    "(?iu)(?:баланс|деньги|money|coins|кошел[её]к|cash)\\s*[:=]?\\s*([\\d\\s.,]+)");
    private static final Pattern CURRENCY_NEAR_NUMBER =
            Pattern.compile("([\\d\\s.,]{2,})\\s*[$₽€¥¢⛃◊]");

    public AutoBuyManager() {
        instance = this;
        EventManager.register(this);
    }

    public static synchronized AutoBuyManager getInstance() {
        if (instance == null) {
            instance = new AutoBuyManager();
        }

        return instance;
    }

    public boolean isEntryEnabled(AutoBuyEntry entry) {
        return this.enabledEntries.contains(entry);
    }

    public void toggleEntry(AutoBuyEntry entry) {
        if (this.enabledEntries.contains(entry)) {
            this.enabledEntries.remove(entry);
        } else {
            this.enabledEntries.add(entry);
        }
    }

    public void setEntryEnabled(AutoBuyEntry entry, boolean state) {
        if (state) {
            this.enabledEntries.add(entry);
        } else {
            this.enabledEntries.remove(entry);
        }
    }

    public Set<AutoBuyEntry> getEnabledEntries() {
        return this.enabledEntries;
    }

    public void clearAllEntries() {
        this.enabledEntries.clear();
    }

    public String getCurrentServerName() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getNetworkHandler() == null) {
            return "Не в сети";
        } else if (mc.getNetworkHandler().getServerInfo() != null
                && mc.getNetworkHandler().getServerInfo().address != null) {
            String addr = mc.getNetworkHandler().getServerInfo().address.toLowerCase(Locale.ROOT);
            if (addr.contains("funtime")) {
                return "FunTime";
            } else if (addr.contains("holyworld")) {
                return "HolyWorld";
            } else if (!addr.contains("spookytime") && !addr.contains("spooky")) {
                return addr.contains("reallyworld")
                        ? "ReallyWorld"
                        : mc.getNetworkHandler().getServerInfo().address;
            } else {
                return "SpookyTime";
            }
        } else {
            if (mc.getNetworkHandler().getBrand() != null) {
                String brand = mc.getNetworkHandler().getBrand().toLowerCase(Locale.ROOT);
                if (brand.contains("botfilter")) {
                    return "FunTime";
                }

                if (brand.contains("holyworld")) {
                    return "HolyWorld";
                }

                if (brand.contains("spooky")) {
                    return "SpookyTime";
                }
            }

            return "Vanilla";
        }
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null
                && mc.interactionManager != null
                && mc.currentScreen instanceof GenericContainerScreen screen
                && mc.player.currentScreenHandler
                        instanceof GenericContainerScreenHandler handler) {
            long var8 = System.currentTimeMillis();
            if (this.autoBuyEnabled
                    && !this.enabledEntries.isEmpty()
                    && this.isSupportedAuctionScreen(screen, handler)
                    && var8 - this.lastPurchaseTime >= 250L) {
                this.processAuctionScreen(mc, handler);
            }
        }
    }

    @EventInit
    public void onHandledScreen(HandledScreenEvent event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null
                && mc.interactionManager != null
                && mc.currentScreen instanceof GenericContainerScreen screen
                && mc.player.currentScreenHandler
                        instanceof GenericContainerScreenHandler handler) {
            long var8 = System.currentTimeMillis();
            if (this.autoBuyEnabled
                    && !this.enabledEntries.isEmpty()
                    && this.isSupportedAuctionScreen(screen, handler)
                    && var8 - this.lastPurchaseTime >= 250L) {
                this.processAuctionScreen(mc, handler);
            }
        }
    }

    private void processAuctionScreen(MinecraftClient mc, GenericContainerScreenHandler handler) {
        int topSlots = Math.min(45, handler.getRows() * 9);
        long balance = this.checkBalance ? this.getPlayerBalance(mc) : Long.MAX_VALUE;

        for (int i = 0; i < topSlots && i < handler.slots.size(); i++) {
            Slot slot = handler.getSlot(i);
            if (slot != null && slot.hasStack()) {
                ItemStack stack = slot.getStack();
                if (!stack.isEmpty()
                        && (!this.ignoreUnavailable || !this.isUnavailableLot(stack))
                        && (!this.filterThorns || !this.hasThorns(stack))) {
                    AutoBuyEntry matched = null;

                    for (AutoBuyEntry entry : this.enabledEntries) {
                        if (entry.a(stack)) {
                            matched = entry;
                            break;
                        }
                    }

                    if (matched != null) {
                        int price = this.extractPrice(stack);
                        if (price > 0 && (!this.checkBalance || balance < 0L || price <= balance)) {
                            this.lastPurchaseTime = System.currentTimeMillis();
                            mc.interactionManager.clickSlot(
                                    handler.syncId, slot.id, 0, SlotActionType.PICKUP, mc.player);
                            if (this.playSound && mc.player != null) {
                                mc.player.playSound(
                                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
                            }

                            if (this.chatNotifications) {
                                String cleanName = matched.b().replace("[★] ", "").trim();
                                ChatUtil.addText(
                                        "§d[Автопокупка] §fПокупка предмета §a"
                                                + cleanName
                                                + " §fза §6$"
                                                + formatMoney(price));
                            }
                            break;
                        }
                    }
                }
            }
        }
    }

    public int extractPrice(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null && !lore.lines().isEmpty()) {
                String server = this.getCurrentServerName();
                Pattern serverPattern = null;
                if ("FunTime".equalsIgnoreCase(server)) {
                    serverPattern = PATTERN_FUNTIME;
                } else if ("HolyWorld".equalsIgnoreCase(server)) {
                    serverPattern = PATTERN_HOLY;
                } else if ("SpookyTime".equalsIgnoreCase(server)) {
                    serverPattern = PATTERN_SPOOKY;
                }

                if (serverPattern != null) {
                    for (Text line : lore.lines()) {
                        String str = line.getString();
                        if (!"HolyWorld".equalsIgnoreCase(server) || !str.contains("за 1 ед.")) {
                            Matcher m = serverPattern.matcher(str);
                            if (m.find()) {
                                try {
                                    return Integer.parseInt(
                                            m.group(1)
                                                    .replace(",", "")
                                                    .replace(" ", "")
                                                    .replace(".", ""));
                                } catch (Exception var11) {
                                }
                            }
                        }
                    }
                }

                for (Text linex : lore.lines()) {
                    String str = normalizeText(linex.getString());
                    Matcher m = PATTERN_GENERAL.matcher(str);
                    if (m.find()) {
                        try {
                            return Integer.parseInt(
                                    m.group(1).replace(" ", "").replace(",", "").replace(".", ""));
                        } catch (Exception var10) {
                        }
                    }
                }

                int ahPrice = AuctionHelper.extractPrice(stack);
                return ahPrice > 0 ? ahPrice : -1;
            } else {
                return -1;
            }
        } else {
            return -1;
        }
    }

    public int extractQuantity(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null) {
                for (Text line : lore.lines()) {
                    Matcher matcher = PATTERN_QUANTITY.matcher(normalizeText(line.getString()));
                    if (matcher.find()) {
                        try {
                            return Integer.parseInt(matcher.group(1));
                        } catch (NumberFormatException var7) {
                            return Math.max(1, stack.getCount());
                        }
                    }
                }
            }

            return Math.max(1, stack.getCount());
        } else {
            return 1;
        }
    }

    public String extractSeller(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null) {
                for (Text line : lore.lines()) {
                    Matcher matcher = PATTERN_SELLER.matcher(line.getString());
                    if (matcher.find()) {
                        return matcher.group(1);
                    }
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public boolean isUnavailableLot(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (!stack.isOf(Items.BARRIER) && !stack.isOf(Items.GRAY_DYE)) {
            String name = normalize(stack.getName().getString());
            if (!name.contains("не актуален") && !name.contains("убрано с продажи")) {
                LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
                if (lore != null) {
                    for (Text line : lore.lines()) {
                        String str = normalize(line.getString());
                        if (str.contains("не актуален") || str.contains("убрано с продажи")) {
                            return true;
                        }
                    }
                }

                return false;
            } else {
                return true;
            }
        } else {
            return true;
        }
    }

    public boolean hasThorns(ItemStack stack) {
        ItemEnchantmentsComponent enchantments =
                (ItemEnchantmentsComponent)
                        stack.getOrDefault(
                                DataComponentTypes.ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT);

        for (RegistryEntry<Enchantment> enchantment : enchantments.getEnchantments()) {
            String id = enchantment.getKey().map(key -> key.getValue().getPath()).orElse("");
            if (id.contains("thorns")) {
                return true;
            }
        }

        return false;
    }

    public boolean isSupportedAuctionScreen(
            GenericContainerScreen screen, GenericContainerScreenHandler handler) {
        return AuctionHelper.isSupportedAuctionScreen(screen, handler);
    }

    public long getPlayerBalance(MinecraftClient mc) {
        if (mc.world != null && mc.player != null) {
            Scoreboard sb = mc.world.getScoreboard();
            if (sb == null) {
                return -1L;
            } else {
                ScoreboardObjective sidebar = sb.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
                if (sidebar != null) {
                    long fromSidebar = scanScoreboardObjective(sb, sidebar);
                    if (fromSidebar >= 0L) {
                        return fromSidebar;
                    }
                }

                try {
                    PlayerListEntry self =
                            mc.getNetworkHandler() != null
                                    ? mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid())
                                    : null;
                    if (self != null) {
                        Text display = self.getDisplayName();
                        if (display != null) {
                            long money = parseMoneyFromText(display.getString());
                            if (money >= 0L) {
                                return money;
                            }
                        }

                        long money = parseMoneyFromText(mc.player.getName().getString());
                        if (money >= 0L) {
                            return money;
                        }
                    }
                } catch (Throwable var8) {
                }

                return -1L;
            }
        } else {
            return -1L;
        }
    }

    private static long scanScoreboardObjective(Scoreboard sb, ScoreboardObjective objective) {
        try {
            for (ScoreHolder holder : sb.getKnownScoreHolders()) {
                String name = holder.getNameForScoreboard();
                if (name != null) {
                    long money = parseMoneyFromText(name);
                    if (money >= 0L) {
                        return money;
                    }

                    Team team = sb.getScoreHolderTeam(name);
                    if (team != null) {
                        long pref = parseMoneyFromText(team.getPrefix().getString());
                        if (pref >= 0L) {
                            return pref;
                        }

                        long suf = parseMoneyFromText(team.getSuffix().getString());
                        if (suf >= 0L) {
                            return suf;
                        }
                    }
                }
            }

            long fromTitle = parseMoneyFromText(objective.getDisplayName().getString());
            if (fromTitle >= 0L) {
                return fromTitle;
            }
        } catch (Throwable var12) {
        }

        return -1L;
    }

    private static long parseMoneyFromText(String raw) {
        if (raw != null && !raw.isEmpty()) {
            String cleaned = raw.replaceAll("§.", " ").trim();
            if (cleaned.isEmpty()) {
                return -1L;
            } else {
                Matcher m = BALANCE_PATTERN.matcher(cleaned);
                if (m.find()) {
                    long parsed = parseDigits(m.group(1));
                    if (parsed >= 0L) {
                        return parsed;
                    }
                }

                m = CURRENCY_NEAR_NUMBER.matcher(cleaned);
                if (m.find()) {
                    long parsed = parseDigits(m.group(1));
                    if (parsed >= 0L) {
                        return parsed;
                    }
                }

                return -1L;
            }
        } else {
            return -1L;
        }
    }

    private static long parseDigits(String chunk) {
        if (chunk == null) {
            return -1L;
        } else {
            String digits = chunk.replaceAll("[\\s.,]", "");
            if (digits.isEmpty()) {
                return -1L;
            } else {
                try {
                    return Long.parseLong(digits);
                } catch (NumberFormatException var3) {
                    return -1L;
                }
            }
        }
    }

    private static String formatMoney(long value) {
        String s = Long.toString(value);
        StringBuilder sb = new StringBuilder();
        int start = s.length() % 3;
        if (start > 0) {
            sb.append(s, 0, start);
        }

        for (int i = start; i < s.length(); i += 3) {
            if (sb.length() > 0) {
                sb.append(' ');
            }

            sb.append(s, i, i + 3);
        }

        return sb.toString();
    }

    private static String normalizeText(String value) {
        return value == null
                ? ""
                : value.toLowerCase(Locale.ROOT)
                        .replace('ё', 'е')
                        .replace('—', '-')
                        .replace('–', '-')
                        .replaceAll("§.", " ")
                        .replaceAll("[^\\p{L}\\p{Nd}_:\\- ]", " ")
                        .replaceAll("\\s+", " ")
                        .trim();
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.toLowerCase(Locale.ROOT)
                        .replace('ё', 'е')
                        .replaceAll("§.", " ")
                        .replaceAll("[^\\p{L}_:\\- ]", " ")
                        .replaceAll("\\s+", " ")
                        .trim();
    }
}
