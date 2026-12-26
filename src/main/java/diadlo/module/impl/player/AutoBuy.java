package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.registry.Registries;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

import diadlo.engine.autobuy.AutoBuyItem;
import diadlo.engine.autobuy.ItemList;
import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.impl.HandledScreenEvent;
import diadlo.event.player.EventInput;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ClickSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.misc.AuctionHelper;
import diadlo.ui.TestScreen;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.render.math.animation.anim.util.Easings;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@IModule(
        name = "AutoBuy",
        description = "Автопокупка предметов",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AutoBuy extends Module {
    private static AutoBuy instance;
    public static final BooleanSetting autoParser = new BooleanSetting("Авто парсер", false);
    public static final SliderSetting autoParserPercent =
            new SliderSetting("Процент цены", 90.0, 1.0, 100.0, 1.0);
    public static final SliderSetting parseDelay =
            new SliderSetting("Задержка парсера (сек)", 5.0, 3.0, 30.0, 1.0);
    public static final BooleanSetting antiAfk = new BooleanSetting("Анти афк", false);
    public static final BooleanSetting autoRefresh = new BooleanSetting("Авто-обновление", true);
    public static final BooleanSetting shulkerValuation =
            new BooleanSetting("Смотреть шалкера", false);
    public static final BooleanSetting soundAlert = new BooleanSetting("Уведомления", true);
    public static final BooleanSetting chatLogs = new BooleanSetting("Логи", true);
    public final ClickSetting openWindow =
            new ClickSetting(
                    "Открыть окно",
                    () -> {
                        if (mc != null) {
                            mc.setScreen(new TestScreen());
                        }
                    });
    private static final Map<ItemStack, String> displayNameCache = new WeakHashMap<>();
    private static final long ACTION_INTERVAL_MS = 1500L;
    private long lastActionTime = 0L;
    private long lastSearchTime = 0L;
    private long lastBuyTime = 0L;
    private long lastUpdateTime = 0L;
    private long nextUpdateInterval = 350L;
    private static boolean isParsing = false;
    private static int currentParseIndex = -1;
    private static final List<AutoBuyItem> itemsToParse = new ArrayList<>();
    private static AutoBuyItem searchingItem = null;
    private static long parseTimer = 0L;
    private static long containerOpenTime = 0L;
    private static boolean waitingForSearchContainer = false;
    private static boolean delayBeforeNextSearch = false;
    private long antiAfkTimer = 0L;
    private int antiAfkStep = 0;
    private long antiAfkStepTimer = 0L;
    private long noScreenTimer = 0L;
    private boolean antiAfkReopenAh = false;
    private final Map<Integer, Long> slotCooldowns = new HashMap<>();
    private int lastAttemptedSlot = -1;
    private int slotAttemptCount = 0;
    private long cachedPlayerBalance = -1L;
    private long balanceCacheTime = 0L;
    private static final Pattern BAL_K_PATTERN =
            Pattern.compile(
                    "(?iu)(?:баланс|деньги|кошел[её]к|монет|balance|coins|cash).*?([0-9]+(?:[\\.,][0-9]+)?)\\s*(кк|kk|m|м|k|к)\\b");
    private static final Pattern BAL_NUM_PATTERN =
            Pattern.compile(
                    "(?iu)(?:баланс|деньги|кошел[её]к|монет|balance|coins|cash).*?([0-9][0-9\\s,\\.]*)");
    private static final Pattern CURRENCY_SUFFIX_PATTERN =
            Pattern.compile("([0-9][0-9\\s,\\.]*)\\s*[$₽€¤⛁]");
    private static final Pattern CURRENCY_PREFIX_PATTERN =
            Pattern.compile("[$₽€¤⛁]\\s*([0-9][0-9\\s,\\.]*)");

    @EventInit
    public void onInput(EventInput e) {
        if (this.isEnable() && antiAfk.get()) {
            if (this.antiAfkStep == 1) {
                e.setForward(1.0F);
            } else if (this.antiAfkStep == 3) {
                e.setJump(true);
            }
        }
    }

    public AutoBuy() {
        instance = this;
        this.addSettings(this.openWindow, parseDelay);
        autoParser.set(false);
        autoRefresh.set(true);

        try {
            EventManager.register(this);
        } catch (Exception var2) {
        }
    }

    public static AutoBuy getInstance() {
        return instance;
    }

    @Override
    public void toggle() {
        if (mc != null && !(mc.currentScreen instanceof TestScreen)) {
            mc.setScreen(new TestScreen());
        } else {
            super.toggle();
        }
    }

    @Override
    public void setState(boolean enable) {
        if (!enable || mc == null || mc.currentScreen instanceof TestScreen) {
            super.setState(enable);
        }
    }

    public void startFromScreen() {
        if (!this.isEnable()) {
            super.toggle();
            if (this.isEnable() && antiAfk.get()) {
                this.resetAntiAfkTimer();
            }
        }
    }

    public void stopFromScreen() {
        if (this.isEnable()) {
            super.toggle();
        }
    }

    public void resetAntiAfkTimer() {
        this.antiAfkTimer = System.currentTimeMillis() - 11000L;
        this.antiAfkStep = 0;
        this.releaseAntiAfkKeys();

        try {
            EventManager.register(this);
        } catch (Exception var2) {
        }
    }

    private void releaseAntiAfkKeys() {
        if (mc.options != null) {
            if (mc.options.forwardKey != null && mc.options.forwardKey.isPressed()) {
                mc.options.forwardKey.setPressed(false);
            }

            if (mc.options.jumpKey != null && mc.options.jumpKey.isPressed()) {
                mc.options.jumpKey.setPressed(false);
            }
        }
    }

    @EventInit
    public void onWorldChange(EventChangeWorld e) {
        autoParser.set(false);
        this.stopParsing(false);
        ItemList.reloadIfWorldLoaded();
    }

    @Override
    public void onEnable() {
        try {
            EventManager.register(this);
        } catch (Exception var2) {
        }

        this.mAnim.run(1.0, 0.24F, Easings.QUART_OUT);
        this.clearCaches();
        this.slotCooldowns.clear();
        this.lastAttemptedSlot = -1;
        this.slotAttemptCount = 0;
        this.lastBuyTime = System.currentTimeMillis();
        this.lastUpdateTime = System.currentTimeMillis();
        this.antiAfkTimer = System.currentTimeMillis() - 11000L;
        this.noScreenTimer = System.currentTimeMillis();
        ItemList.reloadIfWorldLoaded();
    }

    @Override
    public void onDisable() {
        this.mAnim.run(0.0, 0.24F, Easings.QUART_OUT);

        try {
            EventManager.register(this);
        } catch (Exception var2) {
        }

        this.clearCaches();
        this.slotCooldowns.clear();
        this.lastAttemptedSlot = -1;
        this.slotAttemptCount = 0;
        this.antiAfkStep = 0;
        this.releaseAntiAfkKeys();
        this.stopParsing(false);
    }

    private void clearCaches() {
        displayNameCache.clear();
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (mc.player != null && !e.isSend()) {
            if (e.getPacket() instanceof DisconnectS2CPacket) {
                autoParser.set(false);
                this.stopParsing(false);
            } else if (e.getPacket() instanceof GameMessageS2CPacket p) {
                String msg = p.content().getString().toLowerCase(Locale.ROOT);
                if (this.isEnable() && (msg.contains("подождите перед") || msg.contains("слишком часто")
                        || msg.contains("не так быстро") || msg.contains("не спамьте"))) {
                    lastActionTime = System.currentTimeMillis() + 10000L;
                }
                if (this.isEnable()) {
                    if (!msg.contains("вы успешно купили")
                            && !msg.contains("успешно куплен")
                            && !msg.contains("покупка совершен")
                            && !msg.contains("лот куплен")) {
                        if (!msg.contains("недостаточно денег")
                                && !msg.contains("не хватает средств")
                                && !msg.contains("нет денег")) {
                            if ((msg.contains("этот лот уже купили")
                                            || msg.contains("предмет уже продан")
                                            || msg.contains("лот недоступен"))
                                    && this.lastAttemptedSlot >= 0) {
                                this.slotCooldowns.put(
                                        this.lastAttemptedSlot,
                                        System.currentTimeMillis() + 30000L);
                                this.lastAttemptedSlot = -1;
                                this.slotAttemptCount = 0;
                            }
                        } else if (chatLogs.get()) {
                            ChatUtil.addText("§c[AutoBuy] Недостаточно средств для покупки!");
                        }
                    } else {
                        if (soundAlert.get() && mc.player != null) {
                            mc.player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 1.0F, 1.0F);
                        }

                        if (chatLogs.get()) {
                            ChatUtil.addText("§a[AutoBuy] Покупка успешно подтверждена сервером!");
                        }

                        this.slotCooldowns.clear();
                        this.lastAttemptedSlot = -1;
                        this.slotAttemptCount = 0;
                    }

                    if (antiAfk.get()
                            && (msg.contains("аукцион закрыт")
                                    || msg.contains("вы были кикнуты")
                                    || msg.contains("слишком долго"))) {
                        this.antiAfkReopenAh = true;
                    }

                    if (msg.contains("баланс") || msg.contains("кошел") || msg.contains("деньги")) {
                        long bal = parseBalanceFromText(msg);
                        if (bal > 0L) {
                            this.updateCachedBalance(bal);
                        }
                    }
                }

                if (isParsing && searchingItem != null) {
                    if (msg.contains("ничего не найден")
                            || msg.contains("лотов не найден")
                            || msg.contains("нет подходящих")
                            || msg.contains("предмет не найден")
                            || msg.contains("не найдено лотов")
                            || msg.contains("не найдены")
                            || msg.contains("no items found")
                            || msg.contains("no results")) {
                        this.finishItemSearch();
                        return;
                    }

                    if (msg.contains("подождите перед")
                            || msg.contains("слишком часто")
                            || msg.contains("не так быстро")
                            || msg.contains("не спамьте")) {
                        lastActionTime = System.currentTimeMillis() + 10000L;
                        this.stopParsing(false);
                        ChatUtil.addText("§c[AutoBuy] Парсер остановлен: сервер просит отправлять команды реже. Увеличьте задержку парсера.");
                        return;
                    }
                }
            }
        }
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null && mc.world != null) {
            long now = System.currentTimeMillis();
            if (this.isEnable() && antiAfk.get()) {
                if (isParsing || autoParser.get()) {
                    this.antiAfkTimer = now;
                    this.antiAfkStep = 0;
                    this.releaseAntiAfkKeys();
                } else if (mc.currentScreen != null
                        && !(mc.currentScreen instanceof GenericContainerScreen)) {
                    this.antiAfkTimer = now;
                    this.antiAfkStep = 0;
                    this.releaseAntiAfkKeys();
                } else if (this.antiAfkStep != 0) {
                    this.noScreenTimer = now;
                    if (this.antiAfkStep == 1) {
                        if (mc.options != null && mc.options.forwardKey != null) {
                            mc.options.forwardKey.setPressed(true);
                        }

                        if (now - this.antiAfkStepTimer >= 350L) {
                            if (mc.options != null && mc.options.forwardKey != null) {
                                mc.options.forwardKey.setPressed(false);
                            }

                            this.antiAfkStep = 2;
                            this.antiAfkStepTimer = now;
                        }
                    } else if (this.antiAfkStep == 2) {
                        if (now - this.antiAfkStepTimer >= 150L) {
                            this.antiAfkStep = 3;
                            this.antiAfkStepTimer = now;
                        }
                    } else if (this.antiAfkStep == 3) {
                        if (mc.options != null && mc.options.jumpKey != null) {
                            mc.options.jumpKey.setPressed(true);
                        }

                        if (now - this.antiAfkStepTimer >= 200L) {
                            if (mc.options != null && mc.options.jumpKey != null) {
                                mc.options.jumpKey.setPressed(false);
                            }

                            this.antiAfkStep = 4;
                            this.antiAfkStepTimer = now;
                        }
                    } else if (this.antiAfkStep == 4 && now - this.antiAfkStepTimer >= 600L) {
                        if (mc.getNetworkHandler() != null && now - lastActionTime >= ACTION_INTERVAL_MS) {
                            mc.getNetworkHandler().sendChatCommand("ah");
                            lastActionTime = now;
                        }

                        this.antiAfkStep = 0;
                        this.antiAfkTimer = now;
                    }
                } else {
                    if (mc.currentScreen instanceof GenericContainerScreen) {
                        this.noScreenTimer = now;
                    } else if (mc.currentScreen == null && now - this.noScreenTimer > 5000L) {
                        if (mc.getNetworkHandler() != null && now - lastActionTime >= ACTION_INTERVAL_MS) {
                            mc.getNetworkHandler().sendChatCommand("ah");
                            lastActionTime = now;
                        }

                        this.noScreenTimer = now;
                    }

                    if (this.antiAfkReopenAh) {
                        this.antiAfkReopenAh = false;
                        if (mc.getNetworkHandler() != null && now - lastActionTime >= ACTION_INTERVAL_MS) {
                            mc.getNetworkHandler().sendChatCommand("ah");
                            lastActionTime = now;
                        }

                        this.antiAfkTimer = now;
                    }

                    if (now - this.antiAfkTimer >= 120000L) {
                        if (mc.player != null) {
                            mc.player.closeHandledScreen();
                        }

                        if (mc.currentScreen != null) {
                            mc.setScreen(null);
                        }

                        this.antiAfkStep = 1;
                        this.antiAfkStepTimer = now;
                    }
                }
            }

            if (isParsing) {
                try {
                    if (mc.currentScreen instanceof GenericContainerScreen screen
                            && screen.getScreenHandler()
                                    instanceof GenericContainerScreenHandler handler) {
                        this.handleParsingScreen(screen, handler);
                    }
                } catch (Throwable var9) {
                    try {
                        this.finishItemSearch();
                    } catch (Throwable var8) {
                    }
                }

                try {
                    this.tickParsing();
                } catch (Throwable var7) {
                }
            }
        } else if (isParsing || autoParser.get()) {
            autoParser.set(false);
            this.stopParsing(false);
        }
    }

    @EventInit
    public void onScreen(HandledScreenEvent e) {
        if ((this.isEnable() || isParsing)
                && mc.currentScreen instanceof GenericContainerScreen screen
                && screen.getScreenHandler() instanceof GenericContainerScreenHandler handler
                && !isParsing
                && this.isEnable()) {
            this.handleAutoBuyScreen(screen, handler);
        }
    }

    private void handleParsingScreen(
            GenericContainerScreen screen, GenericContainerScreenHandler handler) {
        if (searchingItem != null) {
            try {
                if (containerOpenTime == 0L) {
                    containerOpenTime = System.currentTimeMillis();
                    return;
                }

                long elapsed = System.currentTimeMillis() - containerOpenTime;
                double minUnitPrice = Double.MAX_VALUE;
                long bestLotTotalPrice = -1L;
                int bestLotQty = 1;
                int foundLots = 0;
                boolean hasNoResultsMarker = false;
                boolean hasAnyContainerContent = false;
                int scanSlots = Math.min(45, handler.getRows() * 9);

                for (int i = 0; i < scanSlots && i < handler.slots.size(); i++) {
                    Slot slot = handler.getSlot(i);
                    if (slot != null && slot.hasStack()) {
                        ItemStack stack = slot.getStack();
                        if (!stack.isEmpty()) {
                            hasAnyContainerContent = true;
                            if (isNoResultsMarker(stack)) {
                                hasNoResultsMarker = true;
                            } else if (!isAuctionGuiItem(stack)
                                    && matchesSettingForParser(stack, searchingItem)) {
                                AutoBuy.LotPriceInfo info = extractLotPriceInfo(stack);
                                if (info != null && info.unitPrice > 0.0) {
                                    if (info.unitPrice < minUnitPrice) {
                                        minUnitPrice = info.unitPrice;
                                        bestLotTotalPrice = info.totalPrice;
                                        bestLotQty = info.quantity;
                                    }

                                    foundLots++;
                                }
                            }
                        }
                    }
                }

                if (foundLots > 0 && minUnitPrice != Double.MAX_VALUE && elapsed >= 40L) {
                    double percent = autoParserPercent.get();
                    long calculatedMaxPrice =
                            Math.max(1L, Math.round(minUnitPrice * (percent / 100.0)));
                    searchingItem.setMaxPrice(calculatedMaxPrice);
                    this.finishItemSearch();
                    return;
                }

                if (hasNoResultsMarker && elapsed >= 40L) {
                    this.finishItemSearch();
                    return;
                }

                if (elapsed >= 300L && hasAnyContainerContent) {
                    this.finishItemSearch();
                    return;
                }

                if (elapsed >= 550L) {
                    this.finishItemSearch();
                }
            } catch (Throwable var18) {
                this.finishItemSearch();
            }
        }
    }

    private void handleAutoBuyScreen(
            GenericContainerScreen screen, GenericContainerScreenHandler handler) {
        long now = System.currentTimeMillis();
        if (now - this.lastActionTime < ACTION_INTERVAL_MS) return;
        if (this.isSupportedAuctionScreen(screen, handler)) {
            boolean isBuyingLot = this.lastAttemptedSlot >= 0 && this.slotAttemptCount > 0;
            if (!isBuyingLot
                    && autoRefresh.get()
                    && now - this.lastUpdateTime >= this.nextUpdateInterval) {
                int refSlot = this.findRefreshSlot(handler);
                if (refSlot >= 0) {
                    this.clickSlot(handler.syncId, refSlot, SlotActionType.PICKUP);
                    this.lastUpdateTime = now;
                    this.nextUpdateInterval = 3000L;
                    return;
                }
                this.lastUpdateTime = now;
                this.nextUpdateInterval = 3000L;
            }

            if (now - this.lastBuyTime >= 550L) {
                List<AutoBuy.BuyCandidate> candidates = new ArrayList<>();
                long currentBalance = this.getPlayerBalance(handler);
                int scanSlots = Math.min(45, handler.getRows() * 9);

                for (int i = 0; i < scanSlots && i < handler.slots.size(); i++) {
                    Slot slot = handler.getSlot(i);
                    if (slot != null && slot.hasStack()) {
                        if (this.slotCooldowns.containsKey(i)) {
                            if (now < this.slotCooldowns.get(i)) {
                                continue;
                            }

                            this.slotCooldowns.remove(i);
                        }

                        ItemStack stack = slot.getStack();
                        if (!stack.isEmpty()) {
                            AutoBuyItem itemSetting = this.getMatchingItemSetting(stack);
                            boolean matchedInsideShulker = false;
                            if (itemSetting == null
                                    && shulkerValuation.get()
                                    && this.isShulkerBox(stack)) {
                                itemSetting = this.findMatchingItemInShulker(stack);
                                if (itemSetting != null) {
                                    matchedInsideShulker = true;
                                }
                            }

                            if (itemSetting != null && itemSetting.isEnabled()) {
                                AutoBuy.LotPriceInfo priceInfo = extractLotPriceInfo(stack);
                                if (priceInfo != null
                                        && priceInfo.totalPrice > 0L
                                        && !(priceInfo.unitPrice <= 0.0)) {
                                    long maxAllowedTotalPrice;
                                    if (matchedInsideShulker) {
                                        maxAllowedTotalPrice =
                                                this.getShulkerMaxPrice(stack, itemSetting);
                                    } else {
                                        maxAllowedTotalPrice =
                                                itemSetting.getMaxPrice() * priceInfo.quantity;
                                    }

                                    if (maxAllowedTotalPrice > 0L
                                            && priceInfo.totalPrice <= maxAllowedTotalPrice
                                            && (currentBalance <= 0L
                                                    || priceInfo.totalPrice <= currentBalance)) {
                                        candidates.add(
                                                new AutoBuy.BuyCandidate(
                                                        i,
                                                        slot,
                                                        stack,
                                                        itemSetting,
                                                        matchedInsideShulker,
                                                        priceInfo.totalPrice,
                                                        priceInfo.quantity,
                                                        priceInfo.unitPrice));
                                    }
                                }
                            }
                        }
                    }
                }

                if (!candidates.isEmpty()) {
                    candidates.sort(
                            Comparator.<AutoBuy.BuyCandidate>comparingDouble(c -> c.unitPrice)
                                    .thenComparing(c -> -c.quantity)
                                    .thenComparingLong(c -> c.totalPrice));
                    AutoBuy.BuyCandidate best = candidates.get(0);
                    int targetSlot = best.slotIndex;
                    if (this.lastAttemptedSlot == targetSlot) {
                        this.slotAttemptCount++;
                        if (this.slotAttemptCount > 3) {
                            this.slotCooldowns.put(targetSlot, now + 15000L);
                            this.slotAttemptCount = 0;
                            this.lastAttemptedSlot = -1;
                            if (chatLogs.get()) {
                                ChatUtil.addText(
                                        "§c[AutoBuy] Не удалось купить §e"
                                                + best.itemSetting.getName()
                                                + " после 3 попыток. Пропуск.");
                            }

                            int refSlot = this.findRefreshSlot(handler);
                            if (refSlot >= 0) {
                                this.clickSlot(handler.syncId, refSlot, SlotActionType.PICKUP);
                                this.lastUpdateTime = now;
                            }

                            return;
                        }
                    } else {
                        this.lastAttemptedSlot = targetSlot;
                        this.slotAttemptCount = 1;
                    }

                    this.shiftClickSlot(handler.syncId, targetSlot);
                    this.lastBuyTime = now;
                    if (soundAlert.get() && mc.player != null) {
                        mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
                    }

                    if (chatLogs.get()) {
                        String attemptStr =
                                this.slotAttemptCount > 1
                                        ? " §7(попытка " + this.slotAttemptCount + ")"
                                        : "";
                        long roundedUnit = Math.round(best.unitPrice);
                        if (best.matchedInsideShulker) {
                            ChatUtil.addText(
                                    "§a[AutoBuy] §fПокупка шалкера с §e"
                                            + best.itemSetting.getName()
                                            + " §fза §6$"
                                            + best.totalPrice
                                            + attemptStr);
                        } else if (best.quantity > 1) {
                            ChatUtil.addText(
                                    "§a[AutoBuy] §fПокупка лота §e"
                                            + best.itemSetting.getName()
                                            + " §7(x"
                                            + best.quantity
                                            + ") §fза §6$"
                                            + best.totalPrice
                                            + " §7($"
                                            + roundedUnit
                                            + "/шт)"
                                            + attemptStr);
                        } else {
                            ChatUtil.addText(
                                    "§a[AutoBuy] §fПокупка лота §e"
                                            + best.itemSetting.getName()
                                            + " §fза §6$"
                                            + best.totalPrice
                                            + attemptStr);
                        }
                    }
                }
            }
        }
    }

    private void finishItemSearch() {
        searchingItem = null;
        waitingForSearchContainer = false;
        containerOpenTime = 0L;

        try {
            if (mc.currentScreen != null) {
                mc.setScreen(null);
            }
        } catch (Throwable var3) {
        }

        try {
            if (mc.player != null) {
                mc.player.closeHandledScreen();
            }
        } catch (Throwable var2) {
        }

        currentParseIndex++;
        this.sendNextSearchCommand();
    }

    private int findRefreshSlot(GenericContainerScreenHandler handler) {
        int totalSlots = Math.min(handler.slots.size(), handler.getRows() * 9);
        int lastRowStart = Math.max(0, (handler.getRows() - 1) * 9);

        for (int i = lastRowStart; i < totalSlots; i++) {
            Slot s = handler.getSlot(i);
            if (s != null && s.hasStack()) {
                ItemStack st = s.getStack();
                if (st.isOf(Items.FEATHER)
                        || st.isOf(Items.CLOCK)
                        || st.isOf(Items.SUNFLOWER)
                        || st.isOf(Items.EMERALD)
                        || st.isOf(Items.ARROW)
                        || st.isOf(Items.COMPASS)) {
                    return i;
                }

                String name = st.getName().getString().toLowerCase(Locale.ROOT);
                if (name.contains("обнов")
                        || name.contains("refresh")
                        || name.contains("перезагруз")) {
                    return i;
                }
            }
        }

        return -1;
    }

    private void startParsing() {
        try {
            EventManager.register(this);
        } catch (Exception var3) {
        }

        isParsing = true;
        currentParseIndex = 0;
        searchingItem = null;
        waitingForSearchContainer = false;
        delayBeforeNextSearch = true;
        containerOpenTime = 0L;
        parseTimer = System.currentTimeMillis();
        itemsToParse.clear();

        for (AutoBuyItem setting : ItemList.getItems()) {
            if (setting.isEnabled()) {
                itemsToParse.add(setting);
            }
        }

        if (itemsToParse.isEmpty()) {
            this.stopParsing(false);
        }
    }

    private void sendNextSearchCommand() {
        if (currentParseIndex >= 0 && currentParseIndex < itemsToParse.size()) {
            waitingForSearchContainer = false;
            delayBeforeNextSearch = true;
            containerOpenTime = 0L;
            parseTimer = System.currentTimeMillis();
        } else {
            this.finishParsing();
        }
    }

    private void tickParsing() {
        if (isParsing) {
            long now = System.currentTimeMillis();
            if (delayBeforeNextSearch) {
                long reqDelay = (long) (Math.max(3.0, Math.min(30.0, parseDelay.get())) * 1000L);
                if (now - parseTimer >= reqDelay && now - lastSearchTime >= reqDelay
                        && now - lastActionTime >= ACTION_INTERVAL_MS) {
                    delayBeforeNextSearch = false;
                    if (currentParseIndex >= 0 && currentParseIndex < itemsToParse.size()) {
                        searchingItem = itemsToParse.get(currentParseIndex);
                        String nameToSearch = searchingItem.getSearchQuery();
                        if (nameToSearch == null || nameToSearch.isEmpty()) {
                            nameToSearch = searchingItem.getName();
                        }

                        nameToSearch = ItemList.cleanSearchQuery(nameToSearch);

                        try {
                            if (mc.currentScreen != null) {
                                mc.setScreen(null);
                            }
                        } catch (Throwable var8) {
                        }

                        try {
                            if (mc.player != null) {
                                mc.player.closeHandledScreen();
                            }
                        } catch (Throwable var7) {
                        }

                        if (mc.getNetworkHandler() != null) {
                            mc.getNetworkHandler()
                                    .sendChatCommand("ah search " + nameToSearch.trim());
                            lastActionTime = now;
                            lastSearchTime = now;
                        } else {
                            this.stopParsing(false);
                            return;
                        }

                        waitingForSearchContainer = true;
                        containerOpenTime = 0L;
                        parseTimer = now;
                    } else {
                        this.finishParsing();
                    }
                }
            } else if (waitingForSearchContainer && searchingItem != null) {
                long maxWait = containerOpenTime > 0L ? 800L : 1400L;
                if (now - parseTimer >= maxWait) {
                    this.finishItemSearch();
                }
            }
        }
    }

    private void finishParsing() {
        ChatUtil.addText("§a[AutoBuy] Автоматический парсинг цен успешно окончен!");
        isParsing = false;
        searchingItem = null;
        waitingForSearchContainer = false;
        delayBeforeNextSearch = false;
        containerOpenTime = 0L;
        autoParser.set(false);
        if (mc.player != null) {
            mc.player.closeHandledScreen();
        }

        mc.setScreen(new TestScreen());
    }

    private void stopParsing(boolean cancelled) {
        isParsing = false;
        searchingItem = null;
        waitingForSearchContainer = false;
        delayBeforeNextSearch = false;
        containerOpenTime = 0L;
        autoParser.set(false);
    }

    public void startParser() {
        boolean hasEnabled = false;

        for (AutoBuyItem item : ItemList.getItems()) {
            if (item.isEnabled()) {
                hasEnabled = true;
                break;
            }
        }

        if (!hasEnabled) {
            ChatUtil.addText("§c[AutoBuy] Не выбрано ни одного предмета для парсинга!");
            autoParser.set(false);
            this.stopParsing(false);
        } else {
            try {
                EventManager.register(this);
            } catch (Exception var4) {
            }

            autoParser.set(true);
            this.startParsing();
        }
    }

    public void stopParser() {
        autoParser.set(false);
        this.stopParsing(true);
    }

    public boolean isParsingActive() {
        return isParsing;
    }

    public static String stripAll(String text) {
        return text == null
                ? ""
                : text.toLowerCase(Locale.ROOT)
                        .replace('ё', 'е')
                        .replaceAll("§.", "")
                        .replaceAll("&[0-9a-zA-Z]", "")
                        .replaceAll("(?i)123|xxx", "")
                        .replaceAll("[^a-zA-Z0-9а-яА-ЯёЁ]", "")
                        .trim();
    }

    private boolean matchesSetting(ItemStack stack, AutoBuyItem setting) {
        if (stack != null && !stack.isEmpty() && setting != null) {
            if (setting.getItem() != null
                    && setting.getItem() != Items.AIR
                    && stack.getItem() != setting.getItem()) {
                return false;
            } else {
                String targetName = stripAll(setting.getName());
                String currentName =
                        displayNameCache.computeIfAbsent(
                                stack, s -> stripAll(s.getName().getString()));
                if (!targetName.isEmpty()
                        && !currentName.isEmpty()
                        && !currentName.contains(targetName)
                        && !targetName.contains(currentName)) {
                    return false;
                } else {
                    Map<String, Integer> reqEnchants = setting.getRequiredEnchantments();
                    if (!reqEnchants.isEmpty()) {
                        Map<String, Integer> actualEnchants = new HashMap<>();
                        ItemEnchantmentsComponent enchComp =
                                (ItemEnchantmentsComponent)
                                        stack.getOrDefault(
                                                DataComponentTypes.ENCHANTMENTS,
                                                ItemEnchantmentsComponent.DEFAULT);
                        if (enchComp.isEmpty()
                                && stack.contains(DataComponentTypes.STORED_ENCHANTMENTS)) {
                            enchComp =
                                    (ItemEnchantmentsComponent)
                                            stack.getOrDefault(
                                                    DataComponentTypes.STORED_ENCHANTMENTS,
                                                    ItemEnchantmentsComponent.DEFAULT);
                        }

                        for (RegistryEntry<Enchantment> entry : enchComp.getEnchantments()) {
                            String enchId =
                                    entry.getKey()
                                            .map(
                                                    k ->
                                                            k.getValue()
                                                                    .getPath()
                                                                    .toLowerCase(Locale.ROOT))
                                            .orElse("");
                            if (!enchId.isEmpty()) {
                                actualEnchants.put(enchId, enchComp.getLevel(entry));
                            }
                        }

                        LoreComponent loreComp = (LoreComponent) stack.get(DataComponentTypes.LORE);
                        if (loreComp != null) {
                            for (Text line : loreComp.lines()) {
                                String cleanLine = stripAll(line.getString());
                                if (cleanLine.contains("крушитель")
                                        || cleanLine.contains("krushitel")) {
                                    actualEnchants.put(
                                            "sharpness",
                                            Math.max(
                                                    actualEnchants.getOrDefault("sharpness", 0),
                                                    6));
                                }

                                if (cleanLine.contains("защита") && cleanLine.contains("v")) {
                                    actualEnchants.put(
                                            "protection",
                                            Math.max(
                                                    actualEnchants.getOrDefault("protection", 0),
                                                    5));
                                }

                                if (cleanLine.contains("острота") && cleanLine.contains("vi")) {
                                    actualEnchants.put(
                                            "sharpness",
                                            Math.max(
                                                    actualEnchants.getOrDefault("sharpness", 0),
                                                    6));
                                }
                            }
                        }

                        if (reqEnchants.size() >= 3) {
                            int matched = 0;

                            for (Entry<String, Integer> req : reqEnchants.entrySet()) {
                                Integer actualLvl = actualEnchants.get(req.getKey());
                                if (actualLvl != null
                                        && actualLvl >= Math.max(1, req.getValue() - 1)) {
                                    matched++;
                                }
                            }

                            int threshold = Math.max(3, (int) Math.ceil(reqEnchants.size() * 0.6));
                            if (matched < threshold) {
                                return false;
                            }
                        } else {
                            for (Entry<String, Integer> reqx : reqEnchants.entrySet()) {
                                Integer actualLvl = actualEnchants.get(reqx.getKey());
                                if (actualLvl == null || actualLvl < reqx.getValue()) {
                                    return false;
                                }
                            }
                        }
                    }

                    List<String> reqLore = setting.getRequiredLoreKeywords();
                    if (!reqLore.isEmpty()) {
                        LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
                        if (lore == null || lore.lines().isEmpty()) {
                            return false;
                        }

                        List<String> cleanLoreLines = new ArrayList<>();

                        for (Text line : lore.lines()) {
                            String cl = stripAll(line.getString());
                            if (!cl.isEmpty()) {
                                cleanLoreLines.add(cl);
                            }
                        }

                        for (String kw : reqLore) {
                            boolean found = false;

                            for (String cl : cleanLoreLines) {
                                if (cl.contains(kw)) {
                                    found = true;
                                    break;
                                }
                            }

                            if (!found) {
                                return false;
                            }
                        }
                    }

                    return true;
                }
            }
        } else {
            return false;
        }
    }

    public static boolean isNoResultsMarker(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            String name = stack.getName().getString().toLowerCase(Locale.ROOT);
            if (!name.contains("ничего не")
                    && !name.contains("не найден")
                    && !name.contains("лотов нет")
                    && !name.contains("нет лотов")
                    && !name.contains("ничего нет")
                    && !name.contains("результатов нет")
                    && !name.contains("пусто")
                    && !name.contains("no items")
                    && !name.contains("no results")) {
                if (!stack.isOf(Items.BARRIER)
                        || !name.contains("товар")
                                && !name.contains("поиск")
                                && !name.contains("аукцион")
                                && !name.contains("результат")) {
                    LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
                    if (lore != null && !lore.lines().isEmpty()) {
                        for (Text line : lore.lines()) {
                            if (line != null) {
                                String loreStr = line.getString().toLowerCase(Locale.ROOT);
                                if (loreStr.contains("ничего не")
                                        || loreStr.contains("не найден")
                                        || loreStr.contains("лотов нет")
                                        || loreStr.contains("нет лотов")
                                        || loreStr.contains("нет предметов")
                                        || loreStr.contains("no items")
                                        || loreStr.contains("no results")) {
                                    return true;
                                }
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
        } else {
            return false;
        }
    }

    public static boolean isAuctionGuiItem(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            Item item = stack.getItem();
            if (item != Items.GRAY_STAINED_GLASS_PANE
                    && item != Items.BLACK_STAINED_GLASS_PANE
                    && item != Items.WHITE_STAINED_GLASS_PANE
                    && item != Items.BARRIER
                    && item != Items.CLOCK
                    && item != Items.SUNFLOWER
                    && item != Items.COMPASS
                    && item != Items.ARROW
                    && item != Items.FEATHER
                    && item != Items.RED_DYE
                    && item != Items.LIME_DYE) {
                String name = stack.getName().getString().toLowerCase(Locale.ROOT);
                return name.contains("обновить")
                        || name.contains("поиск")
                        || name.contains("следующая")
                        || name.contains("предыдущая")
                        || name.contains("сортировка")
                        || name.contains("баланс")
                        || name.contains("закрыть")
                        || name.contains("назад")
                        || name.contains("фильтр")
                        || name.contains("информация")
                        || name.contains("товар не актуален")
                        || name.contains("лот продан");
            } else {
                return true;
            }
        } else {
            return true;
        }
    }

    public static boolean matchesSettingForParser(ItemStack stack, AutoBuyItem setting) {
        if (stack == null || stack.isEmpty() || setting == null) {
            return false;
        } else if (isAuctionGuiItem(stack)) {
            return false;
        } else {
            Item setItem = setting.getItem();
            if (setItem != null && setItem != Items.AIR && stack.getItem() != setItem) {
                return false;
            } else {
                String targetName = stripAll(setting.getName());
                String currentName = stripAll(stack.getName().getString());
                if (targetName.isEmpty()) {
                    return true;
                } else if (!currentName.contains(targetName) && !targetName.contains(currentName)) {
                    String[] words =
                            setting.getName()
                                    .toLowerCase(Locale.ROOT)
                                    .replaceAll("§.", "")
                                    .replaceAll("&[0-9a-zA-Z]", "")
                                    .replaceAll("(?i)123|xxx", "")
                                    .replace('[', ' ')
                                    .replace(']', ' ')
                                    .replace('★', ' ')
                                    .split("\\s+");
                    boolean hasTokens = false;
                    boolean allTokensMatch = true;

                    for (String w : words) {
                        String cleanW = stripAll(w);
                        if (cleanW.length() >= 3) {
                            hasTokens = true;
                            if (!currentName.contains(cleanW)) {
                                allTokensMatch = false;
                                break;
                            }
                        }
                    }

                    if (hasTokens && allTokensMatch) {
                        return true;
                    } else {
                        if (setItem != null && setItem != Items.AIR) {
                            String vanillaName = stripAll(setItem.getName().getString());
                            if (targetName.contains(vanillaName)
                                    || vanillaName.contains(targetName)) {
                                return true;
                            }
                        }

                        String searchQuery = setting.getSearchQuery();
                        if (searchQuery != null && !searchQuery.isEmpty()) {
                            String cleanQuery = stripAll(ItemList.cleanSearchQuery(searchQuery));
                            if (!cleanQuery.isEmpty() && currentName.contains(cleanQuery)) {
                                return true;
                            }
                        }

                        return false;
                    }
                } else {
                    return true;
                }
            }
        }
    }

    private AutoBuyItem getMatchingItemSetting(ItemStack stack) {
        for (AutoBuyItem setting : ItemList.getItems()) {
            if (this.matchesSetting(stack, setting)) {
                return setting;
            }
        }

        return null;
    }

    private boolean isShulkerBox(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (stack.contains(DataComponentTypes.CONTAINER)) {
            return true;
        } else {
            Item item = stack.getItem();
            if (item != null) {
                Identifier id = Registries.ITEM.getId(item);
                if (id != null && id.getPath().contains("shulker_box")) {
                    return true;
                }
            }

            String name = stack.getName().getString().toLowerCase(Locale.ROOT);
            return name.contains("шалкер") || name.contains("shulker");
        }
    }

    private AutoBuyItem findMatchingItemInShulker(ItemStack shulker) {
        if (shulker != null && !shulker.isEmpty()) {
            ContainerComponent container =
                    (ContainerComponent) shulker.get(DataComponentTypes.CONTAINER);
            if (container != null) {
                try {
                    DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
                    container.copyTo(items);

                    for (ItemStack innerStack : items) {
                        if (innerStack != null && !innerStack.isEmpty()) {
                            AutoBuyItem setting = this.getMatchingItemSetting(innerStack);
                            if (setting != null
                                    && setting.isEnabled()
                                    && setting.getMaxPrice() > 0L) {
                                return setting;
                            }
                        }
                    }
                } catch (Throwable var16) {
                }
            }

            LoreComponent lore = (LoreComponent) shulker.get(DataComponentTypes.LORE);
            if (lore != null && !lore.lines().isEmpty()) {
                List<String> cleanLines = new ArrayList<>();

                for (Text line : lore.lines()) {
                    if (line != null) {
                        String cl = stripAll(line.getString());
                        if (!cl.isEmpty()) {
                            cleanLines.add(cl);
                        }
                    }
                }

                for (AutoBuyItem setting : ItemList.getItems()) {
                    if (setting.isEnabled() && setting.getMaxPrice() > 0L) {
                        String targetName = stripAll(setting.getName());
                        if (!targetName.isEmpty()) {
                            for (String cl : cleanLines) {
                                if (cl.contains(targetName)) {
                                    boolean loreKeywordsOk = true;

                                    for (String reqKw : setting.getRequiredLoreKeywords()) {
                                        boolean kwFound = false;

                                        for (String l : cleanLines) {
                                            if (l.contains(reqKw)) {
                                                kwFound = true;
                                                break;
                                            }
                                        }

                                        if (!kwFound) {
                                            loreKeywordsOk = false;
                                            break;
                                        }
                                    }

                                    if (loreKeywordsOk) {
                                        return setting;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private long getShulkerMaxPrice(ItemStack shulker, AutoBuyItem matchedSetting) {
        if (shulker != null && !shulker.isEmpty() && matchedSetting != null) {
            long totalValue = 0L;
            ContainerComponent container =
                    (ContainerComponent) shulker.get(DataComponentTypes.CONTAINER);
            if (container != null) {
                try {
                    DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
                    container.copyTo(items);

                    for (ItemStack innerStack : items) {
                        if (innerStack != null && !innerStack.isEmpty()) {
                            AutoBuyItem match = this.getMatchingItemSetting(innerStack);
                            if (match != null && match.isEnabled() && match.getMaxPrice() > 0L) {
                                totalValue += match.getMaxPrice() * innerStack.getCount();
                            }
                        }
                    }
                } catch (Throwable var10) {
                }
            }

            return totalValue > 0L ? totalValue : matchedSetting.getMaxPrice();
        } else {
            return 0L;
        }
    }

    public static AutoBuy.LotPriceInfo extractLotPriceInfo(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            int quantity = AuctionHelper.extractQuantity(stack);
            if (quantity <= 0) {
                quantity = Math.max(1, stack.getCount());
            }

            double explicitUnit = extractExplicitUnitPrice(stack);
            long totalPrice = extractTotalPriceFromLore(stack);
            if (totalPrice <= 0L && explicitUnit > 0.0) {
                totalPrice = Math.round(explicitUnit * quantity);
            } else if (totalPrice > 0L && explicitUnit <= 0.0) {
                explicitUnit = (double) totalPrice / quantity;
            }

            if (totalPrice <= 0L && explicitUnit <= 0.0) {
                return null;
            } else {
                double unitPrice =
                        explicitUnit > 0.0 ? explicitUnit : (double) totalPrice / quantity;
                return new AutoBuy.LotPriceInfo(totalPrice, quantity, unitPrice);
            }
        } else {
            return null;
        }
    }

    public static double extractExplicitUnitPrice(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null && !lore.lines().isEmpty()) {
                for (Text line : lore.lines()) {
                    if (line != null) {
                        String norm = normalizeForPrice(line.getString());
                        if (!norm.contains("баланс")
                                && !norm.contains("balance")
                                && !norm.contains("кошелек")
                                && !norm.contains("комисси")) {
                            boolean hasUnitMarker =
                                    norm.contains("за 1")
                                            || norm.contains("за шт")
                                            || norm.contains("за штуку")
                                            || norm.contains("за штучку")
                                            || norm.contains("за ед")
                                            || norm.contains("/шт")
                                            || norm.contains("/ шт")
                                            || norm.contains("/ 1");
                            if (hasUnitMarker) {
                                String cleaned =
                                        norm.replaceAll(
                                                        "(?iu)за\\s*1\\s*(?:шт|штук[уа]|ед(?:иницу)?)?",
                                                        " ")
                                                .replaceAll(
                                                        "(?iu)/\\s*1\\s*(?:шт|штук[уа]|ед(?:иницу)?)?",
                                                        " ")
                                                .replaceAll(
                                                        "(?iu)за\\s*(?:шт|штук[уа]|ед(?:иницу)?)",
                                                        " ")
                                                .replaceAll(
                                                        "(?iu)/\\s*(?:шт|штук[уа]|ед(?:иницу)?)",
                                                        " ");
                                Matcher m =
                                        Pattern.compile(
                                                        "(?iu)[$⛁¤₽€]\\s*([0-9][0-9\\s,\\.]*\\s*(?:кк|kk|к|k|m|м)?)")
                                                .matcher(cleaned);
                                if (m.find()) {
                                    long val = parsePriceValue(m.group(1));
                                    if (val > 0L) {
                                        return val;
                                    }
                                }

                                Matcher m2 =
                                        Pattern.compile(
                                                        "(?iu)([0-9][0-9\\s,\\.]*\\s*(?:кк|kk|к|k|m|м)?)\\s*(?:тк|монет|\\$|¤|₽|руб)")
                                                .matcher(cleaned);
                                if (m2.find()) {
                                    long val = parsePriceValue(m2.group(1));
                                    if (val > 0L) {
                                        return val;
                                    }
                                }

                                Matcher m3 =
                                        Pattern.compile(
                                                        "(?iu)(?:цена|price|стоимост|стоит|купить|покупк).*?([0-9][0-9\\s,\\.]*\\s*(?:кк|kk|к|k|m|м)?)")
                                                .matcher(cleaned);
                                if (m3.find()) {
                                    long val = parsePriceValue(m3.group(1));
                                    if (val > 0L) {
                                        return val;
                                    }
                                }

                                Matcher m4 =
                                        Pattern.compile(
                                                        "([0-9][0-9\\s,\\.]*\\s*(?:кк|kk|к|k|m|м)?)")
                                                .matcher(cleaned);
                                if (m4.find()) {
                                    long val = parsePriceValue(m4.group(1));
                                    if (val > 0L) {
                                        return val;
                                    }
                                }
                            }
                        }
                    }
                }

                return -1.0;
            } else {
                return -1.0;
            }
        } else {
            return -1.0;
        }
    }

    public static long extractTotalPriceFromLore(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null && !lore.lines().isEmpty()) {
                List<String> rawLines = new ArrayList<>();

                for (Text line : lore.lines()) {
                    if (line != null) {
                        rawLines.add(line.getString());
                    }
                }

                for (String linex : rawLines) {
                    String norm = normalizeForPrice(linex);
                    if (!norm.contains("баланс")
                            && !norm.contains("balance")
                            && !norm.contains("кошелек")
                            && !norm.contains("комисси")) {
                        boolean perUnit =
                                norm.contains("за 1")
                                        || norm.contains("за шт")
                                        || norm.contains("за штуку")
                                        || norm.contains("за штучку")
                                        || norm.contains("за ед")
                                        || norm.contains("/шт")
                                        || norm.contains("/ шт")
                                        || norm.contains("/ 1");
                        if (!perUnit) {
                            Matcher m =
                                    Pattern.compile(
                                                    "(?iu)(?:цена|price|стоимост|купить|покупк|стоит).*?([0-9][0-9\\s,\\.]*\\s*(?:кк|kk|к|k|m|м)?)")
                                            .matcher(norm);
                            if (m.find()) {
                                long val = parsePriceValue(m.group(1));
                                if (val > 0L) {
                                    return val;
                                }
                            }
                        }
                    }
                }

                for (String linexx : rawLines) {
                    String norm = normalizeForPrice(linexx);
                    if (!norm.contains("баланс")
                            && !norm.contains("balance")
                            && !norm.contains("кошелек")
                            && !norm.contains("комисси")) {
                        boolean perUnit =
                                norm.contains("за 1")
                                        || norm.contains("за шт")
                                        || norm.contains("за штуку")
                                        || norm.contains("за штучку")
                                        || norm.contains("за ед")
                                        || norm.contains("/шт")
                                        || norm.contains("/ шт")
                                        || norm.contains("/ 1");
                        if (!perUnit) {
                            Matcher m =
                                    Pattern.compile(
                                                    "(?iu)[$⛁¤₽€]\\s*([0-9][0-9\\s,\\.]*\\s*(?:кк|kk|к|k|m|м)?)")
                                            .matcher(norm);
                            if (m.find()) {
                                long val = parsePriceValue(m.group(1));
                                if (val > 0L) {
                                    return val;
                                }
                            }

                            Matcher m2 =
                                    Pattern.compile(
                                                    "(?iu)([0-9][0-9\\s,\\.]*\\s*(?:кк|kk|к|k|m|м)?)\\s*(?:тк|монет|\\$|¤|₽|руб)")
                                            .matcher(norm);
                            if (m2.find()) {
                                long val = parsePriceValue(m2.group(1));
                                if (val > 0L) {
                                    return val;
                                }
                            }
                        }
                    }
                }

                for (String linexxx : rawLines) {
                    String norm = normalizeForPrice(linexxx);
                    if (!norm.contains("баланс")
                            && !norm.contains("balance")
                            && !norm.contains("кошелек")
                            && !norm.contains("комисси")) {
                        Matcher mx =
                                Pattern.compile(
                                                "(?iu)(?:цена|price|стоимост|купить|покупк|стоит).*?([0-9][0-9\\s,\\.]*\\s*(?:кк|kk|к|k|m|м)?)")
                                        .matcher(norm);
                        if (mx.find()) {
                            long val = parsePriceValue(mx.group(1));
                            if (val > 0L) {
                                int qty = AuctionHelper.extractQuantity(stack);
                                return val * Math.max(1, qty);
                            }
                        }
                    }
                }

                return -1L;
            } else {
                return -1L;
            }
        } else {
            return -1L;
        }
    }

    public static long extractPriceNeverBuy(ItemStack stack) {
        AutoBuy.LotPriceInfo info = extractLotPriceInfo(stack);
        return info != null ? info.totalPrice : -1L;
    }

    private static String normalizeForPrice(String raw) {
        return raw == null
                ? ""
                : raw.replaceAll("§.", " ")
                        .replaceAll("&[0-9a-zA-Z]", " ")
                        .toLowerCase(Locale.ROOT)
                        .replace('ё', 'е')
                        .trim();
    }

    private static long parsePriceValue(String raw) {
        if (raw == null) {
            return -1L;
        } else {
            String s = raw.trim().toLowerCase(Locale.ROOT);
            long mult = 1L;
            if (s.endsWith("кк") || s.endsWith("kk")) {
                mult = 1000000L;
                s = s.substring(0, s.length() - 2).trim();
            } else if (!s.endsWith("m") && !s.endsWith("м")) {
                if ((s.endsWith("к") || s.endsWith("k")) && !s.endsWith("тк")) {
                    mult = 1000L;
                    s = s.substring(0, s.length() - 1).trim();
                } else if (s.endsWith("тк")) {
                    s = s.substring(0, s.length() - 2).trim();
                }
            } else {
                mult = 1000000L;
                s = s.substring(0, s.length() - 1).trim();
            }

            s = s.replace(',', '.');
            if (mult > 1L && s.contains(".")) {
                try {
                    return (long) (Double.parseDouble(s.replaceAll("[^0-9.]", "")) * mult);
                } catch (Exception var7) {
                }
            }

            String digits = s.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) {
                return -1L;
            } else {
                try {
                    return Long.parseLong(digits) * mult;
                } catch (NumberFormatException var6) {
                    return -1L;
                }
            }
        }
    }

    private static long parseDigits(String str) {
        if (str == null) {
            return -1L;
        } else {
            String digits = str.replaceAll("[^0-9]", "");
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

    private boolean isSupportedAuctionScreen(
            GenericContainerScreen screen, GenericContainerScreenHandler handler) {
        return AuctionHelper.isSupportedAuctionScreen(screen, handler)
                ? true
                : handler.getRows() >= 5 && this.findRefreshSlot(handler) >= 0;
    }

    private void clickSlot(int syncId, int slot, SlotActionType actionType) {
        if (mc.interactionManager != null && mc.player != null) {
            mc.interactionManager.clickSlot(syncId, slot, 0, actionType, mc.player);
            lastActionTime = System.currentTimeMillis();
        }
    }

    private void shiftClickSlot(int syncId, int slot) {
        if (mc.interactionManager != null && mc.player != null) {
            mc.interactionManager.clickSlot(syncId, slot, 0, SlotActionType.QUICK_MOVE, mc.player);
            lastActionTime = System.currentTimeMillis();
        }
    }

    private long updateCachedBalance(long val) {
        if (val >= 0L) {
            this.cachedPlayerBalance = val;
            this.balanceCacheTime = System.currentTimeMillis();
        }

        return val;
    }

    private long getPlayerBalance(GenericContainerScreenHandler handler) {
        long now = System.currentTimeMillis();
        if (handler != null) {
            int totalSlots = handler.slots.size();
            int scanStart = Math.max(0, (handler.getRows() - 1) * 9);

            for (int i = scanStart; i < totalSlots; i++) {
                Slot s = handler.getSlot(i);
                if (s != null && s.hasStack()) {
                    ItemStack st = s.getStack();
                    if (!st.isEmpty()) {
                        long bal = this.checkStackForBalance(st);
                        if (bal > 0L) {
                            return this.updateCachedBalance(bal);
                        }
                    }
                }
            }

            for (int ix = 0; ix < scanStart && ix < totalSlots; ix++) {
                Slot s = handler.getSlot(ix);
                if (s != null && s.hasStack()) {
                    ItemStack st = s.getStack();
                    if (!st.isEmpty()
                            && (st.isOf(Items.PLAYER_HEAD)
                                    || st.isOf(Items.GOLD_NUGGET)
                                    || st.isOf(Items.EMERALD)
                                    || st.isOf(Items.BOOK))) {
                        long bal = this.checkStackForBalance(st);
                        if (bal > 0L) {
                            return this.updateCachedBalance(bal);
                        }
                    }
                }
            }
        }

        if (mc.world != null) {
            Scoreboard sb = mc.world.getScoreboard();
            if (sb != null) {
                ScoreboardObjective sidebar = sb.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
                if (sidebar != null) {
                    for (ScoreHolder holder : sb.getKnownScoreHolders()) {
                        String holderName = holder.getNameForScoreboard();
                        if (holderName != null) {
                            long bal = parseBalanceFromText(holderName);
                            if (bal > 0L) {
                                return this.updateCachedBalance(bal);
                            }
                        }

                        Team team = sb.getScoreHolderTeam(holderName);
                        if (team != null) {
                            long pref = parseBalanceFromText(team.getPrefix().getString());
                            if (pref > 0L) {
                                return this.updateCachedBalance(pref);
                            }

                            long suf = parseBalanceFromText(team.getSuffix().getString());
                            if (suf > 0L) {
                                return this.updateCachedBalance(suf);
                            }
                        }
                    }

                    long titleBal = parseBalanceFromText(sidebar.getDisplayName().getString());
                    if (titleBal > 0L) {
                        return this.updateCachedBalance(titleBal);
                    }
                }
            }
        }

        try {
            if (mc.getNetworkHandler() != null && mc.player != null) {
                PlayerListEntry self =
                        mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (self != null && self.getDisplayName() != null) {
                    long tabBal = parseBalanceFromText(self.getDisplayName().getString());
                    if (tabBal > 0L) {
                        return this.updateCachedBalance(tabBal);
                    }
                }
            }
        } catch (Throwable var14) {
        }

        return this.cachedPlayerBalance > 0L && now - this.balanceCacheTime <= 90000L
                ? this.cachedPlayerBalance
                : -1L;
    }

    private long checkStackForBalance(ItemStack st) {
        String name = st.getName() != null ? st.getName().getString() : "";
        long nameBal = parseBalanceFromText(name);
        if (nameBal > 0L) {
            return nameBal;
        } else {
            LoreComponent lore = (LoreComponent) st.get(DataComponentTypes.LORE);
            if (lore != null) {
                for (Text t : lore.lines()) {
                    if (t != null) {
                        long lineBal = parseBalanceFromText(t.getString());
                        if (lineBal > 0L) {
                            return lineBal;
                        }
                    }
                }
            }

            return -1L;
        }
    }

    private static long parseBalanceFromText(String raw) {
        if (raw != null && !raw.isEmpty()) {
            String clean =
                    raw.replaceAll("§.", " ").trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
            if (clean.isEmpty()) {
                return -1L;
            } else {
                Matcher mSuff = BAL_K_PATTERN.matcher(clean);
                if (mSuff.find()) {
                    try {
                        label63:
                        {
                            double num = Double.parseDouble(mSuff.group(1).replace(',', '.'));
                            String s = mSuff.group(2).toLowerCase(Locale.ROOT);
                            if (!s.equals("кк")
                                    && !s.equals("kk")
                                    && !s.equals("m")
                                    && !s.equals("м")) {
                                if (!s.equals("k") && !s.equals("к")) {
                                    break label63;
                                }

                                return (long) (num * 1000.0);
                            }

                            return (long) (num * 1000000.0);
                        }
                    } catch (Exception var8) {
                    }
                }

                Matcher mNum = BAL_NUM_PATTERN.matcher(clean);
                if (mNum.find()) {
                    long val = parseDigits(mNum.group(1));
                    if (val > 0L) {
                        return val;
                    }
                }

                if (clean.contains("баланс")
                        || clean.contains("balance")
                        || clean.contains("кошел")) {
                    Matcher mCur = CURRENCY_SUFFIX_PATTERN.matcher(clean);
                    if (mCur.find()) {
                        long val = parseDigits(mCur.group(1));
                        if (val > 0L) {
                            return val;
                        }
                    }

                    Matcher mCurPre = CURRENCY_PREFIX_PATTERN.matcher(clean);
                    if (mCurPre.find()) {
                        long val = parseDigits(mCurPre.group(1));
                        if (val > 0L) {
                            return val;
                        }
                    }
                }

                return -1L;
            }
        } else {
            return -1L;
        }
    }

    private static class BuyCandidate {
        final int slotIndex;
        final Slot slot;
        final ItemStack stack;
        final AutoBuyItem itemSetting;
        final boolean matchedInsideShulker;
        final long totalPrice;
        final int quantity;
        final double unitPrice;

        BuyCandidate(
                int slotIndex,
                Slot slot,
                ItemStack stack,
                AutoBuyItem itemSetting,
                boolean matchedInsideShulker,
                long totalPrice,
                int quantity,
                double unitPrice) {
            this.slotIndex = slotIndex;
            this.slot = slot;
            this.stack = stack;
            this.itemSetting = itemSetting;
            this.matchedInsideShulker = matchedInsideShulker;
            this.totalPrice = totalPrice;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }

    public static class LotPriceInfo {
        public final long totalPrice;
        public final int quantity;
        public final double unitPrice;

        public LotPriceInfo(long totalPrice, int quantity, double unitPrice) {
            this.totalPrice = totalPrice;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }
    }
}
