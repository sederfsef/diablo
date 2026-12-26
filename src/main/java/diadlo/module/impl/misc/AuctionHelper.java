package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

import diadlo.engine.autobuy.AutoBuyManager;
import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.impl.EventUpdate;
import diadlo.event.impl.HandledScreenEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.render.ColorUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@IModule(
        name = "AuctionHelper",
        description =
                "Подсвечивает самые дешёвые лоты аукциона, считает цену за штуку и ищет предмет из"
                    + " руки",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public final class AuctionHelper extends Module {
    private static final int MAX_HIGHLIGHT = 8;
    private static final int[] SLOT_COLORS =
            new int[] {65348, 6749952, 11206400, 16776960, 16763904, 16746496, 16729088, 16711680};
    private static AuctionHelper INSTANCE;
    private final BooleanSetting quickBuy = new BooleanSetting("Быстрая покупка", false);
    private Slot quickSlot;
    private ItemStack quickSnapshot = ItemStack.EMPTY;
    private int quickPrice, quickX, quickY, quickSync = -1;
    private long quickRendered, quickLastClick;

    private final BooleanSetting filterThorns = new BooleanSetting("Фильтр шипов", true);
    private final BooleanSetting pricePerItem = new BooleanSetting("Цена за предмет", true);
    private final BooleanSetting unitPriceTip = new BooleanSetting("Цена за штуку", true);
    private final BooleanSetting affordableOnly = new BooleanSetting("Только доступные", false);
    private final BindSettings searchHeldItem = new BindSettings("Поиск предмета в руке", -1);
    private final List<Slot> cheapestSlots = new ArrayList<>(8);
    private int lastSyncId = -1;
    private int lastRevision = -1;
    private long lastContentHash = -1L;
    private long lastScanTime = 0L;
    private boolean searchKeyWasDown = false;
    private static final Pattern BALANCE_PATTERN =
            Pattern.compile(
                    "(?iu)(?:баланс|деньги|money|coins|кошел[её]к|cash)\\s*[:=]?\\s*([\\d\\s.,]+)");
    private static final Pattern CURRENCY_NEAR_NUMBER =
            Pattern.compile("([\\d\\s.,]{2,})\\s*[$₽€¥¢⛃◊]");
    private static final Pattern LOT_PRICE_KEYWORD_PATTERN =
            Pattern.compile(
                    "(?iu)(?:цена|price|стоимост|стоит|купить|покупк|общая\\s+цена|общая\\s+стоимост|всего|итого|к\\s+оплате|cost|buy)[^0-9\\n"
                        + "]{0,35}?([0-9][0-9\\s,\\.]*\\s*(?:ккк|kkk|млрд|кк|kk|млн|тк|тыс|k|к|m|м|b|б)?)");
    private static final Pattern CURRENCY_PREFIX_PATTERN =
            Pattern.compile(
                    "(?iu)[$⛁¤₽€]\\s*([0-9][0-9\\s,\\.]*\\s*(?:ккк|kkk|млрд|кк|kk|млн|тк|тыс|k|к|m|м|b|б)?)");
    private static final Pattern CURRENCY_SUFFIX_PATTERN =
            Pattern.compile(
                    "(?iu)([0-9][0-9\\s,\\.]*\\s*(?:ккк|kkk|млрд|кк|kk|млн|тк|тыс|k|к|m|м|b|б)?)\\s*(?:[$⛁¤₽€]|тк|монет|руб|coins)");

    public AuctionHelper() {
        INSTANCE = this;
        this.defaultEnabled = true;
        this.enable = true;
        this.addSettings(
                this.quickBuy,
                this.filterThorns,
                this.pricePerItem,
                this.unitPriceTip,
                this.affordableOnly,
                this.searchHeldItem);

        try {
            EventManager.register(this);
        } catch (Exception var2) {
        }
    }

    public static AuctionHelper getInstance() {
        return INSTANCE;
    }

    @Override
    public void onEnable() {
        this.resetState();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        this.resetState();
        this.searchKeyWasDown = false;
        super.onDisable();
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player != null && !(mc.currentScreen instanceof ChatScreen)) {
            boolean down = this.searchHeldItem.isPressed();
            if (down && !this.searchKeyWasDown && mc.currentScreen == null) {
                this.searchHeldItem();
            }

            this.searchKeyWasDown = down;
        } else {
            this.searchKeyWasDown = false;
        }
    }

    @EventInit
    public void onHandledScreen(HandledScreenEvent event) {
        if (mc.player != null
                && mc.player.currentScreenHandler
                        instanceof GenericContainerScreenHandler handler) {
            Screen var19 = mc.currentScreen;
            boolean allowed = this.enable || AutoBuyManager.getInstance().highlightCheapest;
            if (allowed && isSupportedAuctionScreen(var19, handler)) {
                this.refreshSlotsIfNeeded(handler);
                if (enable && quickBuy.get()) drawQuickLot(event, handler);
                DrawContext context = event.getDrawContext();
                int baseX = event.getScreenX();
                int baseY = event.getScreenY();
                float pulse =
                        (float) Math.abs(Math.sin(System.currentTimeMillis() / 800.0 * Math.PI));

                for (int i = 0; i < this.cheapestSlots.size(); i++) {
                    Slot slot = this.cheapestSlots.get(i);
                    if (slot != null) {
                        int rgb = SLOT_COLORS[i];
                        int r = rgb >> 16 & 0xFF;
                        int g = rgb >> 8 & 0xFF;
                        int b = rgb & 0xFF;
                        int sx = baseX + slot.x;
                        int sy = baseY + slot.y;
                        if (i != 0) {
                            int alpha = Math.max(40, (int) (112.0F * (0.5F + pulse * 0.3F)));
                            context.fill(
                                    sx, sy, sx + 16, sy + 16, ColorUtil.getColor(r, g, b, alpha));
                        } else {
                            for (int layer = 3; layer >= 1; layer--) {
                                int a = (int) ((28.0F + pulse * 22.0F) * (4 - layer) / 3.0);
                                context.fill(
                                        sx - layer,
                                        sy - layer,
                                        sx + 16 + layer,
                                        sy + 16 + layer,
                                        ColorUtil.getColor(r, g, b, Math.max(0, a)));
                            }

                            int fillAlpha = (int) (90.0F + pulse * 80.0F);
                            context.fill(
                                    sx,
                                    sy,
                                    sx + 16,
                                    sy + 16,
                                    ColorUtil.getColor(r, g, b, fillAlpha));
                        }
                    }
                }
            } else {
                this.resetState();
            }
        } else {
            this.resetState();
        }
    }

    public static void appendPerUnitTooltip(ItemStack stack, List<Text> tooltip) {
        boolean allowed =
                INSTANCE != null && INSTANCE.enable && INSTANCE.unitPriceTip.get()
                        || AutoBuyManager.getInstance().unitPriceTooltip;
        if (allowed
                && stack != null
                && !stack.isEmpty()
                && tooltip != null
                && onSupportedAuctionScreen()
                && !isUnavailableLot(stack)) {
            int totalPrice = extractPrice(stack);
            if (totalPrice > 0) {
                int qty = extractQuantity(stack);
                double explicitUnit = extractExplicitUnitPrice(stack);
                long unitPrice;
                if (isShulkerBox(stack)) {
                    unitPrice = Math.round((double) totalPrice / Math.max(1, qty));
                } else {
                    unitPrice =
                            explicitUnit > 0.0
                                    ? Math.round(explicitUnit)
                                    : Math.round((double) totalPrice / Math.max(1, qty));
                }

                String priceStr = "$" + formatMoney(unitPrice);
                int containerQty = extractContainerItems(stack);
                String qtyStr;
                if (isShulkerBox(stack)) {
                    if (containerQty > 0) {
                        qtyStr = " (" + containerQty + " шт. внутри)";
                    } else {
                        qtyStr = " (пустой)";
                    }
                } else if (containerQty > 0) {
                    qtyStr = " (" + containerQty + " шт. в шалкере)";
                } else if (qty > 1) {
                    qtyStr = " (x" + qty + ")";
                } else {
                    qtyStr = "";
                }

                tooltip.add(Text.empty());
                MutableText line =
                        Text.literal("Цена за штуку: ")
                                .formatted(Formatting.GRAY)
                                .append(Text.literal(priceStr).formatted(Formatting.GREEN))
                                .append(Text.literal(qtyStr).formatted(Formatting.DARK_GRAY));
                tooltip.add(line);
            }
        }
    }

    private long computeContentHash(GenericContainerScreenHandler handler) {
        long hash = 1L;
        int topSlots =
                Math.min(
                        45,
                        handler.getRows() > 1
                                ? (handler.getRows() - 1) * 9
                                : handler.getRows() * 9);

        for (int i = 0; i < topSlots && i < handler.slots.size(); i++) {
            Slot s = handler.getSlot(i);
            if (s != null && s.hasStack()) {
                ItemStack stack = s.getStack();
                hash = 31L * hash + System.identityHashCode(stack.getItem()) + stack.getCount();
                LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
                if (lore != null) {
                    hash = 31L * hash + lore.hashCode();
                }

                Text customName = (Text) stack.get(DataComponentTypes.CUSTOM_NAME);
                if (customName != null) {
                    hash = 31L * hash + customName.getString().hashCode();
                }
            }
        }

        return hash;
    }

    private void refreshSlotsIfNeeded(GenericContainerScreenHandler handler) {
        long now = System.currentTimeMillis();
        long currentHash = this.computeContentHash(handler);
        boolean syncChanged = handler.syncId != this.lastSyncId;
        boolean revisionChanged = handler.getRevision() != this.lastRevision;
        boolean hashChanged = currentHash != this.lastContentHash;
        boolean timeElapsed = now - this.lastScanTime > 350L;
        boolean needsRefresh =
                syncChanged
                        || revisionChanged
                        || hashChanged
                        || this.cheapestSlots.isEmpty() && now - this.lastScanTime > 100L
                        || timeElapsed;
        if (needsRefresh) {
            this.updateSlots(handler);
            this.lastSyncId = handler.syncId;
            this.lastRevision = handler.getRevision();
            this.lastContentHash = currentHash;
            this.lastScanTime = now;
        }
    }

    private void updateSlots(GenericContainerScreenHandler handler) {
        List<AuctionHelper.SlotData> allCandidates = new ArrayList<>();
        List<AuctionHelper.SlotData> affordableCandidates = new ArrayList<>();
        int topSlots =
                Math.min(
                        45,
                        handler.getRows() > 1
                                ? (handler.getRows() - 1) * 9
                                : handler.getRows() * 9);
        long balance = this.affordableOnly.get() ? this.getPlayerBalance() : Long.MAX_VALUE;

        for (int i = 0; i < topSlots && i < handler.slots.size(); i++) {
            Slot slot = handler.getSlot(i);
            if (slot != null && slot.hasStack()) {
                ItemStack stack = slot.getStack();
                if (!isUnavailableLot(stack)
                        && (!this.filterThorns.get() || !this.hasThorns(stack))) {
                    int price = extractPrice(stack);
                    if (price > 0) {
                        int quantity = extractQuantity(stack);
                        double explicitUnit = extractExplicitUnitPrice(stack);
                        double unitPrice;
                        if (isShulkerBox(stack)) {
                            unitPrice = (double) price / Math.max(1, quantity);
                        } else {
                            unitPrice =
                                    explicitUnit > 0.0
                                            ? explicitUnit
                                            : (double) price / Math.max(1, quantity);
                        }

                        double sortKey = this.pricePerItem.get() ? unitPrice : price;
                        AuctionHelper.SlotData data =
                                new AuctionHelper.SlotData(
                                        slot, price, quantity, unitPrice, sortKey);
                        allCandidates.add(data);
                        if (balance > 0L && price <= balance) {
                            affordableCandidates.add(data);
                        }
                    }
                }
            }
        }

        List<AuctionHelper.SlotData> candidates;
        if (this.affordableOnly.get() && balance > 0L && !affordableCandidates.isEmpty()) {
            candidates = affordableCandidates;
        } else {
            candidates = allCandidates;
        }

        candidates.sort(
                Comparator.comparingDouble(AuctionHelper.SlotData::sortKey)
                        .thenComparingInt(AuctionHelper.SlotData::totalPrice));
        this.cheapestSlots.clear();
        quickSlot = candidates.stream().min(Comparator.comparingInt(AuctionHelper.SlotData::totalPrice))
                .map(AuctionHelper.SlotData::slot).orElse(null);

        for (int ix = 0; ix < Math.min(8, candidates.size()); ix++) {
            this.cheapestSlots.add(candidates.get(ix).slot());
        }
    }

    private long getPlayerBalance() {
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
                } catch (Throwable var7) {
                }

                return -1L;
            }
        } else {
            return -1L;
        }
    }

    private static long scanScoreboardObjective(Scoreboard sb, ScoreboardObjective objective) {
        try {
            Collection<ScoreboardEntry> entries = sb.getScoreboardEntries(objective);
            if (entries != null) {
                for (ScoreboardEntry entry : entries) {
                    if (!entry.hidden()) {
                        Team team = sb.getScoreHolderTeam(entry.owner());
                        Text fullText = Team.decorateName(team, entry.name());
                        String line = fullText.getString();
                        long money = parseMoneyFromText(line);
                        if (money >= 0L) {
                            return money;
                        }
                    }
                }
            }

            for (ScoreHolder holder : sb.getKnownScoreHolders()) {
                String name = holder.getNameForScoreboard();
                if (name != null) {
                    Team team = sb.getScoreHolderTeam(name);
                    String fullLine = name;
                    if (team != null) {
                        fullLine =
                                team.getPrefix().getString() + name + team.getSuffix().getString();
                    }

                    long money = parseMoneyFromText(fullLine);
                    if (money >= 0L) {
                        return money;
                    }
                }
            }

            long fromTitle = parseMoneyFromText(objective.getDisplayName().getString());
            if (fromTitle >= 0L) {
                return fromTitle;
            }
        } catch (Throwable var10) {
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

                Matcher m2 = CURRENCY_NEAR_NUMBER.matcher(cleaned);
                if (m2.find()) {
                    String lower = cleaned.toLowerCase(Locale.ROOT);
                    if (!lower.contains("онлайн")
                            && !lower.contains("online")
                            && !lower.contains("убийств")
                            && !lower.contains("kills")
                            && !lower.contains("смерт")
                            && !lower.contains("deaths")) {
                        long parsed = parseDigits(m2.group(1));
                        if (parsed >= 0L) {
                            return parsed;
                        }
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

    private static int parseDigitsToInt(String chunk) {
        if (chunk == null) {
            return -1;
        } else {
            String digits = chunk.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) {
                return -1;
            } else {
                try {
                    long val = Long.parseLong(digits);
                    return val > 2147483647L ? Integer.MAX_VALUE : (int) val;
                } catch (NumberFormatException var4) {
                    return -1;
                }
            }
        }
    }

    private static boolean onSupportedAuctionScreen() {
        return mc.player != null
                        && mc.player.currentScreenHandler
                                instanceof GenericContainerScreenHandler handler
                ? isSupportedAuctionScreen(mc.currentScreen, handler)
                : false;
    }

    public static boolean isSupportedAuctionScreen(
            Screen screen, GenericContainerScreenHandler handler) {
        if (screen != null && handler != null) {
            Text screenTitleText = screen.getTitle();
            String rawTitle = screenTitleText != null ? screenTitleText.getString() : "";
            String title = normalize(rawTitle);
            if (!title.contains("аукцион")
                    && !title.contains("auction")
                    && !title.contains("поиск")
                    && !title.contains("search")
                    && !title.contains("найден")
                    && !title.contains("результат")
                    && !title.contains("рынок")
                    && !title.contains("market")
                    && !title.contains("торгов")
                    && !title.contains("лот")
                    && !title.contains("скуп")
                    && !title.contains("базар")
                    && !title.contains("bazaar")
                    && !title.contains("магазин")
                    && !title.contains("shop")
                    && !title.contains("продаж")
                    && !title.contains("покупк")
                    && !title.contains("ah")
                    && !rawTitle.contains("☃")
                    && !rawTitle.contains("漢")) {
                for (int cIdx = 0; cIdx < rawTitle.length(); cIdx++) {
                    char ch = rawTitle.charAt(cIdx);
                    if (ch >= '\ue000' && ch <= '\uf8ff' || ch >= '\ufff0' && ch <= '\uffff') {
                        return true;
                    }
                }

                int rows = handler.getRows();
                if (rows >= 5) {
                    int startSlot = Math.max(0, (rows - 1) * 9);
                    int endSlot = Math.min(rows * 9, handler.slots.size());

                    for (int i = startSlot; i < endSlot; i++) {
                        Slot slot = handler.getSlot(i);
                        if (slot != null && slot.hasStack()) {
                            ItemStack stack = slot.getStack();
                            if (!stack.isEmpty()) {
                                if (stack.isOf(Items.CLOCK)
                                        || stack.isOf(Items.NETHER_STAR)
                                        || stack.isOf(Items.FEATHER)
                                        || stack.isOf(Items.SUNFLOWER)
                                        || stack.isOf(Items.EMERALD)
                                        || stack.isOf(Items.COMPASS)
                                        || stack.isOf(Items.ARROW)
                                        || stack.isOf(Items.SPECTRAL_ARROW)
                                        || stack.isOf(Items.HOPPER)
                                        || stack.isOf(Items.SPYGLASS)
                                        || stack.isOf(Items.CHEST)
                                        || stack.isOf(Items.ENDER_CHEST)
                                        || stack.isOf(Items.NAME_TAG)
                                        || stack.isOf(Items.BOOK)) {
                                    return true;
                                }

                                String itemName = normalize(stack.getName().getString());
                                if (isAuctionControlKeyword(itemName)) {
                                    return true;
                                }

                                for (String loreLine : extractRawLore(stack)) {
                                    if (isAuctionControlKeyword(normalize(loreLine))) {
                                        return true;
                                    }
                                }
                            }
                        }
                    }
                }

                int topSlots = Math.min(45, rows > 1 ? (rows - 1) * 9 : rows * 9);

                for (int ix = 0; ix < topSlots && ix < handler.slots.size(); ix++) {
                    Slot s = handler.getSlot(ix);
                    if (s != null && s.hasStack() && extractPrice(s.getStack()) > 0) {
                        return true;
                    }
                }

                return false;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    private static boolean isAuctionControlKeyword(String text) {
        return text != null && !text.isEmpty()
                ? text.contains("обнов")
                        || text.contains("refresh")
                        || text.contains("перез")
                        || text.contains("поиск")
                        || text.contains("search")
                        || text.contains("категор")
                        || text.contains("category")
                        || text.contains("сортиров")
                        || text.contains("sort")
                        || text.contains("фильтр")
                        || text.contains("filter")
                        || text.contains("мои лот")
                        || text.contains("мои товар")
                        || text.contains("баланс")
                        || text.contains("balance")
                        || text.contains("страниц")
                        || text.contains("page")
                        || text.contains("следующ")
                        || text.contains("предыдущ")
                        || text.contains("аукцион")
                        || text.contains("назад")
                        || text.contains("вперед")
                        || text.contains("вперёд")
                : false;
    }

    private void searchHeldItem() {
        if (mc.player != null && mc.getNetworkHandler() != null) {
            ItemStack stack = mc.player.getMainHandStack();
            if (stack.isEmpty()) {
                stack = mc.player.getOffHandStack();
            }

            if (stack.isEmpty()) {
                sendMessage("AuctionHelper: возьмите предмет в руку.");
            } else {
                String query = sanitizeAuctionSearchName(stack.getName().getString());
                if (query.isEmpty()) {
                    sendMessage("AuctionHelper: не удалось построить запрос для поиска.");
                } else {
                    mc.getNetworkHandler().sendChatCommand("ah search " + query);
                    sendMessage("AuctionHelper: поиск " + query + ".");
                }
            }
        }
    }

    private boolean hasThorns(ItemStack stack) {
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

        ItemEnchantmentsComponent stored =
                (ItemEnchantmentsComponent)
                        stack.getOrDefault(
                                DataComponentTypes.STORED_ENCHANTMENTS,
                                ItemEnchantmentsComponent.DEFAULT);

        for (RegistryEntry<Enchantment> enchantmentx : stored.getEnchantments()) {
            String id = enchantmentx.getKey().map(key -> key.getValue().getPath()).orElse("");
            if (id.contains("thorns")) {
                return true;
            }
        }

        return false;
    }

    public static boolean isUnavailableLot(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (!stack.isOf(Items.BARRIER)
                && !stack.isOf(Items.GRAY_DYE)
                && !stack.isOf(Items.BLACK_STAINED_GLASS_PANE)
                && !stack.isOf(Items.GRAY_STAINED_GLASS_PANE)) {
            String name = normalize(stack.getName().getString());
            if (!name.contains("товар не актуален")
                    && !name.contains("лот продан")
                    && !name.contains("убрано с продажи")
                    && !name.contains("недоступен")) {
                for (String line : extractRawLore(stack)) {
                    String norm = normalize(line);
                    if (norm.contains("товар не актуален")
                            || norm.contains("лот продан")
                            || norm.contains("убрано с продажи")) {
                        return true;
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

    public static boolean isForbiddenLine(String norm) {
        return norm != null && !norm.isEmpty()
                ? norm.contains("баланс")
                        || norm.contains("balance")
                        || norm.contains("кошелек")
                        || norm.contains("кошел")
                        || norm.contains("комисси")
                        || norm.contains("комиссия")
                        || norm.contains("tax")
                        || norm.contains("скидк")
                : false;
    }

    public static boolean isUnitPriceLine(String norm) {
        if (norm != null && !norm.isEmpty()) {
            return !norm.startsWith("цена за")
                            && !norm.startsWith("стоимость за")
                            && !norm.startsWith("стоит за")
                            && !norm.startsWith("за шт")
                            && !norm.startsWith("за 1")
                            && !norm.startsWith("за ед")
                            && !norm.startsWith("/шт")
                            && !norm.startsWith("/ шт")
                            && !norm.startsWith("per item")
                            && !norm.startsWith("per unit")
                            && !norm.startsWith("each")
                    ? !norm.contains("общая")
                            && !norm.contains("всего")
                            && !norm.contains("итого")
                            && !norm.contains("к оплате")
                            && (norm.contains("цена за штуку")
                                    || norm.contains("цена за 1")
                                    || norm.contains("цена за шт")
                                    || norm.contains("цена за ед"))
                    : true;
        } else {
            return false;
        }
    }

    public static int parsePriceValue(String raw) {
        if (raw == null) {
            return -1;
        } else {
            String clean =
                    raw.replace(' ', ' ')
                            .replace(' ', ' ')
                            .replace('\u200b', ' ')
                            .replace('\ufeff', ' ')
                            .replaceAll("§.", "")
                            .trim()
                            .toLowerCase(Locale.ROOT);
            if (clean.isEmpty()) {
                return -1;
            } else {
                long mult = 1L;
                if (clean.endsWith("ккк")
                        || clean.endsWith("kkk")
                        || clean.endsWith("млрд")
                        || clean.endsWith("b")
                        || clean.endsWith("б")) {
                    mult = 1000000000L;
                    clean = clean.replaceAll("(?iu)(?:ккк|kkk|млрд|b|б)$", "").trim();
                } else if (clean.endsWith("кк")
                        || clean.endsWith("kk")
                        || clean.endsWith("млн")
                        || clean.endsWith("m")
                        || clean.endsWith("м")) {
                    mult = 1000000L;
                    clean = clean.replaceAll("(?iu)(?:кк|kk|млн|m|м)$", "").trim();
                } else if (clean.endsWith("тк")) {
                    mult = 1000L;
                    clean = clean.replaceAll("(?iu)тк$", "").trim();
                } else if (clean.endsWith("тыс") || clean.endsWith("k") || clean.endsWith("к")) {
                    mult = 1000L;
                    clean = clean.replaceAll("(?iu)(?:тыс|k|к)$", "").trim();
                }

                clean = clean.replace(',', '.');
                if (mult > 1L && clean.contains(".")) {
                    try {
                        double d = Double.parseDouble(clean.replaceAll("[^0-9.]", ""));
                        long res = Math.round(d * mult);
                        if (res > 2147483647L) {
                            return Integer.MAX_VALUE;
                        }

                        return (int) res;
                    } catch (Exception var9) {
                    }
                }

                String digits = clean.replaceAll("[^0-9]", "");
                if (digits.isEmpty()) {
                    return -1;
                } else {
                    try {
                        long val = Long.parseLong(digits) * mult;
                        if (val > 2147483647L) {
                            return Integer.MAX_VALUE;
                        } else {
                            return val <= 0L ? -1 : (int) val;
                        }
                    } catch (NumberFormatException var8) {
                        return -1;
                    }
                }
            }
        }
    }

    public static int extractPrice(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            List<String> rawLore = extractRawLore(stack);
            List<String> checkLines = new ArrayList<>(rawLore);
            if (stack.getName() != null) {
                checkLines.add(stack.getName().getString());
            }

            if (checkLines.isEmpty()) {
                return -1;
            } else {
                for (String line : checkLines) {
                    String norm = normalizeForPrice(line);
                    if (!isForbiddenLine(norm) && !isUnitPriceLine(norm)) {
                        Matcher m = LOT_PRICE_KEYWORD_PATTERN.matcher(norm);
                        if (m.find()) {
                            int val = parsePriceValue(m.group(1));
                            if (val > 0) {
                                return val;
                            }
                        }
                    }
                }

                for (String linex : checkLines) {
                    String norm = normalizeForPrice(linex);
                    if (!isForbiddenLine(norm) && !isUnitPriceLine(norm)) {
                        Matcher mPrefix = CURRENCY_PREFIX_PATTERN.matcher(norm);
                        if (mPrefix.find()) {
                            int val = parsePriceValue(mPrefix.group(1));
                            if (val > 0) {
                                return val;
                            }
                        }

                        Matcher mSuffix = CURRENCY_SUFFIX_PATTERN.matcher(norm);
                        if (mSuffix.find()) {
                            int val = parsePriceValue(mSuffix.group(1));
                            if (val > 0) {
                                return val;
                            }
                        }
                    }
                }

                for (String linexx : checkLines) {
                    String norm = normalizeForPrice(linexx);
                    if (!isForbiddenLine(norm)
                            && !isUnitPriceLine(norm)
                            && (norm.contains("цена")
                                    || norm.contains("price")
                                    || norm.contains("стоим")
                                    || norm.contains("стоит")
                                    || norm.contains("купить"))) {
                        Matcher m =
                                Pattern.compile(
                                                "([0-9][0-9\\s,\\.]*\\s*(?:ккк|kkk|млрд|кк|kk|млн|тк|тыс|k|к|m|м|b|б)?)")
                                        .matcher(norm);

                        while (m.find()) {
                            int val = parsePriceValue(m.group(1));
                            if (val > 0) {
                                return val;
                            }
                        }
                    }
                }

                double unitPrice = extractExplicitUnitPrice(stack);
                if (unitPrice > 0.0) {
                    int quantity = extractQuantity(stack);
                    return (int) Math.round(unitPrice * Math.max(1, quantity));
                } else {
                    return -1;
                }
            }
        } else {
            return -1;
        }
    }

    private static int extractContainerItems(ItemStack stack) {
        try {
            ContainerComponent container =
                    (ContainerComponent) stack.get(DataComponentTypes.CONTAINER);
            if (container != null) {
                DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);

                try {
                    container.copyTo(items);
                } catch (Throwable var6) {
                }

                int sum = 0;

                for (ItemStack inner : items) {
                    if (inner != null && !inner.isEmpty()) {
                        sum += inner.getCount();
                    }
                }

                if (sum > 0) {
                    return sum;
                }
            }
        } catch (Throwable var7) {
        }

        return 0;
    }

    private static int extractLoreQuantity(ItemStack stack) {
        for (String line : extractRawLore(stack)) {
            String norm = normalizeForPrice(line);
            if (!isForbiddenLine(norm)) {
                Matcher m =
                        Pattern.compile(
                                        "(?iu)(?:кол(?:-во|во|ичество)?|count|qty|amount)\\s*:?\\s*(\\d+)")
                                .matcher(norm);
                if (m.find()) {
                    try {
                        int q = Integer.parseInt(m.group(1));
                        if (q > 0) {
                            return q;
                        }
                    } catch (NumberFormatException var8) {
                    }
                }

                if (!norm.contains("цена")
                        && !norm.contains("price")
                        && !norm.contains("стоим")
                        && !norm.contains("стоит")
                        && !norm.contains("$")
                        && !norm.contains("¤")
                        && !norm.contains("₽")) {
                    Matcher m2 =
                            Pattern.compile(
                                            "(?iu)(?:^|[\\s(])(\\d+)\\s*(?:шт|штук[уа]?|pcs)(?:[\\s)]|$)")
                                    .matcher(norm);
                    if (m2.find()) {
                        try {
                            int q = Integer.parseInt(m2.group(1));
                            if (q > 0) {
                                return q;
                            }
                        } catch (NumberFormatException var9) {
                        }
                    }

                    Matcher m3 =
                            Pattern.compile("(?iu)(?:^|[\\s(])x\\s*(\\d+)(?:[\\s)]|$)")
                                    .matcher(norm);
                    if (m3.find()) {
                        try {
                            int q = Integer.parseInt(m3.group(1));
                            if (q > 0) {
                                return q;
                            }
                        } catch (NumberFormatException var10) {
                        }
                    }
                }
            }
        }

        return 0;
    }

    public static boolean isShulkerBox(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            Item item = stack.getItem();
            if (item != null) {
                if (item instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock) {
                    return true;
                }

                Identifier id = Registries.ITEM.getId(item);
                if (id != null && id.getPath().contains("shulker_box")) {
                    return true;
                }
            }

            String name = normalize(stack.getName().getString());
            return name.contains("шалкер") || name.contains("shulker");
        } else {
            return false;
        }
    }

    public static int extractQuantity(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 1;
        } else if (isShulkerBox(stack)) {
            return Math.max(1, stack.getCount());
        } else {
            int containerCount = extractContainerItems(stack);
            if (containerCount > 0) {
                return containerCount;
            } else {
                int loreCount = extractLoreQuantity(stack);
                int stackCount = stack.getCount();
                return Math.max(1, Math.max(loreCount, stackCount));
            }
        }
    }

    public static double extractExplicitUnitPrice(ItemStack stack) {
        for (String line : extractRawLore(stack)) {
            String norm = normalizeForPrice(line);
            if (!isForbiddenLine(norm)) {
                boolean hasUnitIndicator =
                        isUnitPriceLine(norm)
                                || norm.contains("/шт")
                                || norm.contains("/ шт")
                                || norm.contains("/ед")
                                || norm.contains("за шт")
                                || norm.contains("за 1 шт")
                                || norm.contains("per unit")
                                || norm.contains("each");
                if (hasUnitIndicator) {
                    String cleaned =
                            norm.replaceAll(
                                            "(?iu)за\\s*1\\s*(?:шт|штук[уае]?|ед(?:иницу)?|pcs|item)",
                                            " ")
                                    .replaceAll(
                                            "(?iu)/\\s*1\\s*(?:шт|штук[уае]?|ед(?:иницу)?|pcs|item)",
                                            " ")
                                    .replaceAll(
                                            "(?iu)за\\s*(?:шт|штук[уае]?|ед(?:иницу)?|pcs|item)",
                                            " ")
                                    .replaceAll(
                                            "(?iu)/\\s*(?:шт|штук[уае]?|ед(?:иницу)?|pcs|item)",
                                            " ")
                                    .replaceAll("(?iu)per\\s*(?:unit|item|piece|each)", " ")
                                    .replaceAll("(?iu)each", " ");
                    Matcher m = LOT_PRICE_KEYWORD_PATTERN.matcher(cleaned);
                    if (m.find()) {
                        int val = parsePriceValue(m.group(1));
                        if (val > 0) {
                            return val;
                        }
                    }

                    Matcher mPrefix = CURRENCY_PREFIX_PATTERN.matcher(cleaned);
                    if (mPrefix.find()) {
                        int val = parsePriceValue(mPrefix.group(1));
                        if (val > 0) {
                            return val;
                        }
                    }

                    Matcher mSuffix = CURRENCY_SUFFIX_PATTERN.matcher(cleaned);
                    if (mSuffix.find()) {
                        int val = parsePriceValue(mSuffix.group(1));
                        if (val > 0) {
                            return val;
                        }
                    }

                    Matcher mDigits =
                            Pattern.compile(
                                            "([0-9][0-9\\s,\\.]*\\s*(?:ккк|kkk|млрд|кк|kk|млн|тк|тыс|k|к|m|м|b|б)?)")
                                    .matcher(cleaned);
                    if (mDigits.find()) {
                        int val = parsePriceValue(mDigits.group(1));
                        if (val > 0) {
                            return val;
                        }
                    }
                }
            }
        }

        return -1.0;
    }

    public static List<String> extractRawLore(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            List<String> lines = new ArrayList<>();
            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null && !lore.lines().isEmpty()) {
                for (Text line : lore.lines()) {
                    lines.add(line.getString());
                }
            }

            if (lines.isEmpty() && mc != null && mc.player != null) {
                try {
                    List<Text> tooltip =
                            stack.getTooltip(TooltipContext.DEFAULT, mc.player, TooltipType.BASIC);
                    if (tooltip != null) {
                        for (Text line : tooltip) {
                            lines.add(line.getString());
                        }
                    }
                } catch (Throwable var6) {
                }
            }

            return lines;
        } else {
            return List.of();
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

    private static String sanitizeAuctionSearchName(String value) {
        if (value == null) {
            return "";
        } else {
            String cleaned = value.replaceAll("§.", "").trim();
            cleaned = cleaned.replaceAll("^.{1,3}\\s+", "");
            cleaned = cleaned.replaceAll("\\s+.{1,3}$", "");
            return cleaned.toLowerCase(Locale.ROOT)
                    .replace('ё', 'е')
                    .replaceAll("[^\\p{L} ]", " ")
                    .replaceAll("\\s+", " ")
                    .trim();
        }
    }

    private static String stripFormatting(String raw) {
        return raw == null
                ? ""
                : raw.replace(' ', ' ')
                        .replace(' ', ' ')
                        .replace('\u200b', ' ')
                        .replace('\ufeff', ' ')
                        .replaceAll("§.", " ")
                        .replaceAll("&[0-9a-zA-Z]", " ")
                        .trim();
    }

    private static String normalizeForPrice(String raw) {
        return raw == null
                ? ""
                : raw.replace(' ', ' ')
                        .replace(' ', ' ')
                        .replace('\u200b', ' ')
                        .replace('\ufeff', ' ')
                        .replaceAll("§.", " ")
                        .replaceAll("&[0-9a-zA-Z]", " ")
                        .toLowerCase(Locale.ROOT)
                        .replace('ё', 'е')
                        .trim();
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.replace(' ', ' ')
                        .replace(' ', ' ')
                        .replace('\u200b', ' ')
                        .replace('\ufeff', ' ')
                        .toLowerCase(Locale.ROOT)
                        .replace('ё', 'е')
                        .replaceAll("§.", " ")
                        .replaceAll("[^\\p{L}_:\\- ]", " ")
                        .replaceAll("\\s+", " ")
                        .trim();
    }

    private static void sendMessage(String text) {
        ChatUtil.addText(text);
    }

    private void resetState() {
        this.cheapestSlots.clear();
        this.lastSyncId = -1;
        this.lastRevision = -1;
        this.lastContentHash = -1L;
        this.lastScanTime = 0L;
    }

    private record SlotData(
            Slot slot, int totalPrice, int quantity, double unitPrice, double sortKey) {}
    private void drawQuickLot(HandledScreenEvent event, GenericContainerScreenHandler handler) {
        if (quickSlot == null || !quickSlot.hasStack()) { quickSync = -1; return; }
        quickSnapshot = quickSlot.getStack().copy(); quickPrice = extractPrice(quickSnapshot);
        quickSync = handler.syncId;
        quickX = event.getScreenX() + event.getBackgroundWidth() + 6;
        if (quickX + 112 > mc.currentScreen.width) quickX = Math.max(2, event.getScreenX() - 118);
        quickY = event.getScreenY() + 8; quickRendered = System.currentTimeMillis();
        var draw = event.getDrawContext();
        draw.fill(quickX, quickY, quickX + 112, quickY + 72, 0xEE151923);
        draw.fill(quickX, quickY, quickX + 2, quickY + 72, 0xFF8DAAFF);
        draw.drawText(mc.textRenderer, "Дешёвый лот", quickX + 7, quickY + 6, 0xFFC9D5FF, false);
        draw.drawItem(quickSnapshot, quickX + 7, quickY + 20);
        draw.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(quickSnapshot.getName().getString(), 75), quickX + 29, quickY + 22, 0xFFFFFFFF, false);
        draw.drawText(mc.textRenderer, "$" + formatMoney(quickPrice), quickX + 7, quickY + 41, 0xFF9DE6B2, false);
        draw.fill(quickX + 5, quickY + 54, quickX + 107, quickY + 68, 0xFF34456A);
        draw.drawText(mc.textRenderer, "Выбрать лот", quickX + 13, quickY + 57, 0xFFFFFFFF, false);
    }
    public static boolean handleQuickLotClick(double x, double y, int button) {
        AuctionHelper helper = INSTANCE;
        if (helper == null || !helper.enable || !helper.quickBuy.get() || button != 0
                || x < helper.quickX || x > helper.quickX + 112 || y < helper.quickY || y > helper.quickY + 72
                || mc.player == null || mc.interactionManager == null
                || !(mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?> screen)
                || !isSupportedAuctionScreen(screen, screen.getScreenHandler() instanceof GenericContainerScreenHandler generic ? generic : null)) return false;
        long now = System.currentTimeMillis();
        if (now - helper.quickRendered > 1000 || now - helper.quickLastClick < 350) return true;
        var handler = mc.player.currentScreenHandler;
        if (handler.syncId != helper.quickSync || helper.quickSlot == null
                || helper.quickSlot.id >= handler.slots.size()) return true;
        ItemStack current = handler.getSlot(helper.quickSlot.id).getStack();
        if (!ItemStack.areEqual(current, helper.quickSnapshot) || extractPrice(current) != helper.quickPrice) return true;
        helper.quickLastClick = now;
        mc.interactionManager.clickSlot(handler.syncId, helper.quickSlot.id, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, mc.player);
        return true;
    }

}
