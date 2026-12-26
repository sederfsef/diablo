package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.engine.autobuy.AutoBuyItem;
import diadlo.engine.autosell.AutoSellItemList;
import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.input.KeyInputEvent;
import diadlo.event.input.MouseButtonEvent;
import diadlo.event.player.EventInput;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.misc.AuctionHelper;
import diadlo.utils.render.math.animation.anim.util.Easings;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@IModule(
        name = "AutoSell",
        description = "Автопродажа предметов на аукцион",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AutoSell extends Module {
    private static AutoSell instance;
    public static final SliderSetting pricePercent =
            new SliderSetting("Процент цены", 90.0, 1.0, 100.0, 1.0);
    public static final SliderSetting sellDelay =
            new SliderSetting("Задержка продажи", 200.0, 50.0, 1000.0, 25.0);
    public static final BooleanSetting sellFromInventory =
            new BooleanSetting("Продавать из инвентаря", true);
    public static final BindSettings bindKey = new BindSettings("Клавиша продажи", -1);
    public static final BooleanSetting antiAfk = new BooleanSetting("Анти афк", false);
    public static final SliderSetting autoParserPercent = pricePercent;
    public static final BindSettings sellHandKey = bindKey;
    public static final BooleanSetting autoSell =
            new BooleanSetting("Автоматически продавать", true);
    public static final ModeSetting sellMode = new ModeSetting("Режим продажи", "Авто", "Авто");
    public static final BooleanSetting autoParser = new BooleanSetting("Авто парсер", false);
    public static final SliderSetting parseDelay =
            new SliderSetting("Задержка парсера", 350.0, 150.0, 800.0, 50.0);
    public static final BooleanSetting soundAlert = new BooleanSetting("Уведомления", false);
    public static final BooleanSetting chatLogs = new BooleanSetting("Логи", false);
    private AutoSell.State state = AutoSell.State.IDLE;
    private long stopwatch = 0L;
    private final Set<String> failedItemNames = new HashSet<>();
    private final Map<String, Integer> sellAttempts = new HashMap<>();
    private ItemStack currentSellingStack = ItemStack.EMPTY;
    private String currentSellingName = "";
    private long pendingTotalPrice = -1L;
    private int pendingSellCount = 1;
    private boolean searchAttemptedTwice = false;
    private long antiAfkTimer = 0L;
    private int antiAfkStep = 0;
    private long antiAfkStepTimer = 0L;
    private boolean isParsing = false;
    private static final Pattern SPHERE_TALISMAN_PATTERN =
            Pattern.compile("(?i)(сфера|талисман)\\s+([а-яa-zё]+)");
    private static final Map<String, String> FUNTIME_LORE_MAPPINGS = new HashMap<>();

    private void recordFailedSell(String name) {
        if (name != null && !name.isBlank()) {
            String key = name.toLowerCase(Locale.ROOT);
            int attempts = this.sellAttempts.getOrDefault(key, 0) + 1;
            this.sellAttempts.put(key, attempts);
            if (attempts >= 2) {
                this.failedItemNames.add(key);
            }
        }
    }

    private void recordSuccessfulSell(String name) {
        if (name != null && !name.isBlank()) {
            String key = name.toLowerCase(Locale.ROOT);
            this.sellAttempts.remove(key);
            this.failedItemNames.remove(key);
        }
    }

    public AutoSell() {
        instance = this;
        soundAlert.set(false);
        chatLogs.set(false);
        this.addSettings(pricePercent, sellDelay, sellFromInventory, bindKey, antiAfk);
    }

    public static AutoSell getInstance() {
        return instance;
    }

    public static void checkKeyOrMouse(int key) {
        if (instance != null) {
            int targetKey = bindKey.get();
            if (targetKey != -1 && targetKey == key) {
                instance.startSellFromHand();
            }
        }
    }

    @Override
    public void onEnable() {
        try {
            EventManager.register(this);
        } catch (Exception var2) {
        }

        this.mAnim.run(1.0, 0.24F, Easings.QUART_OUT);
        this.resetState();
        this.failedItemNames.clear();
        this.sellAttempts.clear();
        if (antiAfk.get()) {
            this.resetAntiAfkTimer();
        }

        this.stopwatch = 0L;
        this.state = AutoSell.State.PICK;
    }

    @Override
    public void onDisable() {
        this.mAnim.run(0.0, 0.24F, Easings.QUART_OUT);

        try {
            EventManager.unregister(this);
        } catch (Exception var2) {
        }

        this.resetState();
        this.failedItemNames.clear();
        this.sellAttempts.clear();
        this.isParsing = false;
    }

    private void resetState() {
        this.state = AutoSell.State.IDLE;
        this.currentSellingStack = ItemStack.EMPTY;
        this.currentSellingName = "";
        this.pendingTotalPrice = -1L;
        this.pendingSellCount = 1;
        this.searchAttemptedTwice = false;
        this.stopwatch = 0L;
    }

    @EventInit
    public void onWorldChange(EventChangeWorld e) {
        this.resetState();
        this.failedItemNames.clear();
        this.sellAttempts.clear();
        this.isParsing = false;
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (!e.isSend()) {
            if (e.getPacket() instanceof DisconnectS2CPacket) {
                this.resetState();
                this.failedItemNames.clear();
                this.sellAttempts.clear();
                this.isParsing = false;
            } else if (e.getPacket() instanceof GameMessageS2CPacket p) {
                String msg = p.content().getString().toLowerCase(Locale.ROOT);
                if (this.isEnable()) {
                    if (msg.contains("максимальное количество")
                            || msg.contains("лимит лотов")
                            || msg.contains("у вас уже выставлено")
                            || msg.contains("нельзя выставить больше")) {
                        this.resetState();
                        this.toggle();
                        return;
                    }

                    if (msg.contains("нельзя прода") || msg.contains("запрещено прода")) {
                        if (!this.currentSellingName.isEmpty()) {
                            this.failedItemNames.add(
                                    this.currentSellingName.toLowerCase(Locale.ROOT));
                        }

                        if (this.state == AutoSell.State.AFTER_SELL
                                || this.state == AutoSell.State.SEND_SELL) {
                            this.state = AutoSell.State.PICK;
                            this.stopwatch = System.currentTimeMillis();
                        }
                    }
                }
            }
        }
    }

    @EventInit
    public void onKey(KeyInputEvent event) {
        if (mc.currentScreen == null && event.action() == 1) {
            int targetKey = bindKey.get();
            if (targetKey != -1 && targetKey == event.key()) {
                this.startSellFromHand();
            }
        }
    }

    @EventInit
    public void onMouse(MouseButtonEvent event) {
        if (mc.currentScreen == null && event.action() == 1) {
            int mouseKey = -(100 + event.button());
            int targetKey = bindKey.get();
            if (targetKey != -1 && targetKey == mouseKey) {
                this.startSellFromHand();
            }
        }
    }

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

    public void startSellFromHand() {
        if (mc.player != null) {
            if (this.state != AutoSell.State.IDLE) {
                this.resetState();
            } else {
                ItemStack stack = mc.player.getMainHandStack();
                if (stack != null && !stack.isEmpty()) {
                    String name = getItemSearchName(stack);
                    if (!name.isEmpty()) {
                        this.currentSellingStack = stack.copy();
                        this.currentSellingName = name;
                        this.searchAttemptedTwice = false;
                        this.stopwatch = System.currentTimeMillis();
                        if (mc.getNetworkHandler() != null) {
                            mc.getNetworkHandler()
                                    .sendChatCommand("ah search " + this.currentSellingName);
                        }

                        this.state = AutoSell.State.WAIT_LOTS;
                    }
                }
            }
        }
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null && mc.world != null) {
            if (!this.isEnable()) {
                if (this.state != AutoSell.State.IDLE) {
                    this.resetState();
                }
            } else {
                long now = System.currentTimeMillis();
                if (antiAfk.get()) {
                    this.updateAntiAfk(now);
                }

                switch (this.state) {
                    case IDLE:
                    default:
                        break;
                    case PICK:
                        long delay = (long) Math.max(100.0, sellDelay.get());
                        if (now - this.stopwatch < delay) {
                            return;
                        }

                        if (mc.currentScreen != null) {
                            mc.player.closeHandledScreen();
                            this.stopwatch = now;
                            return;
                        }

                        int foundSlot = -1;

                        for (int i = 0; i < 9; i++) {
                            ItemStack st = mc.player.getInventory().getStack(i);
                            if (this.isSellable(st)) {
                                String name = getItemSearchName(st);
                                if (!name.isEmpty()
                                        && !this.failedItemNames.contains(
                                                name.toLowerCase(Locale.ROOT))) {
                                    foundSlot = i;
                                    break;
                                }
                            }
                        }

                        if (foundSlot == -1 && sellFromInventory.get()) {
                            for (int ix = 9; ix < 36; ix++) {
                                ItemStack st = mc.player.getInventory().getStack(ix);
                                if (this.isSellable(st)) {
                                    String name = getItemSearchName(st);
                                    if (!name.isEmpty()
                                            && !this.failedItemNames.contains(
                                                    name.toLowerCase(Locale.ROOT))) {
                                        foundSlot = ix;
                                        break;
                                    }
                                }
                            }
                        }

                        if (foundSlot == -1) {
                            this.state = AutoSell.State.IDLE;
                            this.toggle();
                            return;
                        }

                        if (foundSlot < 9) {
                            if (mc.player.getInventory().selectedSlot != foundSlot) {
                                mc.player.getInventory().selectedSlot = foundSlot;
                                if (mc.player.networkHandler != null) {
                                    mc.player.networkHandler.sendPacket(
                                            new UpdateSelectedSlotC2SPacket(foundSlot));
                                }
                            }
                        } else {
                            int targetHotbarSlot = -1;

                            for (int h = 0; h < 9; h++) {
                                if (mc.player.getInventory().getStack(h).isEmpty()) {
                                    targetHotbarSlot = h;
                                    break;
                                }
                            }

                            if (targetHotbarSlot == -1) {
                                targetHotbarSlot = mc.player.getInventory().selectedSlot;
                            }

                            if (mc.player.getInventory().selectedSlot != targetHotbarSlot) {
                                mc.player.getInventory().selectedSlot = targetHotbarSlot;
                                if (mc.player.networkHandler != null) {
                                    mc.player.networkHandler.sendPacket(
                                            new UpdateSelectedSlotC2SPacket(targetHotbarSlot));
                                }
                            }

                            if (mc.interactionManager != null) {
                                mc.interactionManager.clickSlot(
                                        0,
                                        foundSlot,
                                        targetHotbarSlot,
                                        SlotActionType.SWAP,
                                        mc.player);
                            }

                            if (mc.player.networkHandler != null) {
                                mc.player.networkHandler.sendPacket(
                                        new CloseHandledScreenC2SPacket(0));
                            }
                        }

                        this.stopwatch = now;
                        this.state = AutoSell.State.SEARCH;
                        break;
                    case SEARCH:
                        if (now - this.stopwatch < 60L) {
                            return;
                        }

                        ItemStack hand = mc.player.getMainHandStack();
                        if (hand.isEmpty()) {
                            if (now - this.stopwatch < 350L) {
                                return;
                            }

                            this.stopwatch = now;
                            this.state = AutoSell.State.PICK;
                            return;
                        }

                        this.currentSellingStack = hand.copy();
                        this.currentSellingName = getItemSearchName(this.currentSellingStack);
                        this.searchAttemptedTwice = false;
                        if (this.currentSellingName.isEmpty()) {
                            this.stopwatch = now;
                            this.state = AutoSell.State.PICK;
                            return;
                        }

                        if (mc.getNetworkHandler() != null) {
                            mc.getNetworkHandler()
                                    .sendChatCommand("ah search " + this.currentSellingName);
                        }

                        this.stopwatch = now;
                        this.state = AutoSell.State.WAIT_LOTS;
                        break;
                    case WAIT_LOTS:
                        long elapsed = now - this.stopwatch;
                        if (mc.currentScreen instanceof GenericContainerScreen screen
                                && screen.getScreenHandler()
                                        instanceof GenericContainerScreenHandler handler
                                && (isAuctionScreenTitle(screen.getTitle().getString())
                                        || AuctionHelper.isSupportedAuctionScreen(
                                                screen, handler))) {
                            int rows = handler.getRows();
                            int scanSlots = Math.min(45, rows > 1 ? (rows - 1) * 9 : rows * 9);
                            double minUnitPrice = -1.0;
                            double exactMatchMinPrice = -1.0;

                            for (int ixx = 0;
                                    ixx < scanSlots && ixx < handler.slots.size();
                                    ixx++) {
                                Slot slot = handler.getSlot(ixx);
                                if (slot != null && slot.hasStack()) {
                                    ItemStack st = slot.getStack();
                                    if (!st.isEmpty()
                                            && !isAuctionGuiItem(st)
                                            && this.isMatchingItem(
                                                    st,
                                                    this.currentSellingStack,
                                                    this.currentSellingName)) {
                                        AutoSell.LotPriceInfo info = extractLotPriceInfo(st);
                                        if (info != null && info.unitPrice > 0.0) {
                                            if (hasMatchingEnchantments(
                                                            this.currentSellingStack, st)
                                                    && (exactMatchMinPrice == -1.0
                                                            || info.unitPrice
                                                                    < exactMatchMinPrice)) {
                                                exactMatchMinPrice = info.unitPrice;
                                            }

                                            if (minUnitPrice == -1.0
                                                    || info.unitPrice < minUnitPrice) {
                                                minUnitPrice = info.unitPrice;
                                            }
                                        }
                                    }
                                }
                            }

                            double bestPrice =
                                    exactMatchMinPrice > 0.0 ? exactMatchMinPrice : minUnitPrice;
                            if (bestPrice > 0.0) {
                                mc.player.closeHandledScreen();
                                double percent = pricePercent.get();
                                long unitSellPrice =
                                        Math.max(1L, Math.round(bestPrice * (percent / 100.0)));
                                int count = Math.max(1, mc.player.getMainHandStack().getCount());
                                this.pendingTotalPrice = unitSellPrice * count;
                                this.pendingSellCount = count;
                                this.stopwatch = now;
                                this.state = AutoSell.State.SEND_SELL;
                            } else {
                                if (elapsed < 850L) {
                                    return;
                                }

                                Item item = this.currentSellingStack.getItem();
                                String vanillaName =
                                        cleanItemSearchName(item.getName().getString());
                                if (!this.searchAttemptedTwice
                                        && !vanillaName.isEmpty()
                                        && !vanillaName.equalsIgnoreCase(this.currentSellingName)) {
                                    this.searchAttemptedTwice = true;
                                    this.currentSellingName = vanillaName;
                                    mc.player.closeHandledScreen();
                                    if (mc.getNetworkHandler() != null) {
                                        mc.getNetworkHandler()
                                                .sendChatCommand(
                                                        "ah search " + this.currentSellingName);
                                    }

                                    this.stopwatch = now;
                                    return;
                                }

                                AutoBuyItem customSetting =
                                        AutoSellItemList.getByName(this.currentSellingName);
                                if (customSetting == null) {
                                    customSetting = AutoSellItemList.getByName(vanillaName);
                                }

                                if (customSetting == null || customSetting.getMaxPrice() <= 0L) {
                                    mc.player.closeHandledScreen();
                                    this.recordFailedSell(this.currentSellingName);
                                    this.stopwatch = now;
                                    this.state =
                                            this.isEnable()
                                                    ? AutoSell.State.PICK
                                                    : AutoSell.State.IDLE;
                                    return;
                                }

                                mc.player.closeHandledScreen();
                                double percent = pricePercent.get();
                                long unitSellPrice =
                                        Math.max(
                                                1L,
                                                Math.round(
                                                        customSetting.getMaxPrice()
                                                                * (percent / 100.0)));
                                int count = Math.max(1, mc.player.getMainHandStack().getCount());
                                this.pendingTotalPrice = unitSellPrice * count;
                                this.pendingSellCount = count;
                                this.stopwatch = now;
                                this.state = AutoSell.State.SEND_SELL;
                            }
                        } else {
                            if (!this.searchAttemptedTwice
                                    && elapsed >= 700L
                                    && mc.currentScreen == null) {
                                this.searchAttemptedTwice = true;
                                if (mc.getNetworkHandler() != null
                                        && !this.currentSellingName.isEmpty()) {
                                    mc.getNetworkHandler()
                                            .sendChatCommand(
                                                    "ah search " + this.currentSellingName);
                                }

                                return;
                            }

                            if (elapsed >= 1600L) {
                                this.recordFailedSell(this.currentSellingName);
                                if (mc.player != null && mc.currentScreen != null) {
                                    mc.player.closeHandledScreen();
                                }

                                this.stopwatch = now;
                                this.state =
                                        this.isEnable() ? AutoSell.State.PICK : AutoSell.State.IDLE;
                            }
                        }
                        break;
                    case SEND_SELL:
                        if (now - this.stopwatch < 50L) {
                            return;
                        }

                        if (mc.getNetworkHandler() != null && this.pendingTotalPrice > 0L) {
                            mc.getNetworkHandler()
                                    .sendChatCommand("ah sell " + this.pendingTotalPrice);
                        }

                        this.stopwatch = now;
                        this.state = AutoSell.State.AFTER_SELL;
                        break;
                    case AFTER_SELL:
                        if (now - this.stopwatch < 50L) {
                            return;
                        }

                        ItemStack handx = mc.player.getMainHandStack();
                        if (handx.isEmpty()
                                || handx.getCount() < this.pendingSellCount
                                || !handx.isOf(this.currentSellingStack.getItem())) {
                            this.recordSuccessfulSell(this.currentSellingName);
                            this.stopwatch = now;
                            this.state =
                                    this.isEnable() ? AutoSell.State.PICK : AutoSell.State.IDLE;
                            return;
                        }

                        long timeout = (long) Math.max(1500.0, sellDelay.get() * 3.0);
                        if (now - this.stopwatch >= timeout) {
                            this.recordFailedSell(this.currentSellingName);
                            this.stopwatch = now;
                            this.state =
                                    this.isEnable() ? AutoSell.State.PICK : AutoSell.State.IDLE;
                        }
                }
            }
        }
    }

    private void updateAntiAfk(long now) {
        if (mc.currentScreen == null) {
            if (now - this.antiAfkTimer > 15000L) {
                this.antiAfkTimer = now;
                this.antiAfkStep = 1;
                this.antiAfkStepTimer = now;
            }

            if (this.antiAfkStep == 1 && now - this.antiAfkStepTimer > 150L) {
                this.antiAfkStep = 2;
                this.antiAfkStepTimer = now;
            } else if (this.antiAfkStep == 2 && now - this.antiAfkStepTimer > 100L) {
                this.antiAfkStep = 3;
                this.antiAfkStepTimer = now;
            } else if (this.antiAfkStep == 3 && now - this.antiAfkStepTimer > 150L) {
                this.antiAfkStep = 0;
            }
        }
    }

    public static boolean isAuctionScreenTitle(String title) {
        if (title == null) {
            return false;
        } else {
            String lower = title.toLowerCase(Locale.ROOT);
            if (!lower.contains("аукцион")
                    && !lower.contains("поиск:")
                    && !lower.contains("п:")
                    && !lower.contains("категория:")
                    && !lower.contains("рынок")
                    && !lower.contains("ah")
                    && !title.contains("☃")
                    && !title.contains("漢")) {
                for (int i = 0; i < title.length(); i++) {
                    char ch = title.charAt(i);
                    if (ch >= '\ue000' && ch <= '\uf8ff' || ch >= '\ufff0' && ch <= '\uffff') {
                        return true;
                    }
                }

                return false;
            } else {
                return true;
            }
        }
    }

    public static boolean isGearItem(Item item) {
        if (item == null) {
            return false;
        } else {
            String p = Registries.ITEM.getId(item).getPath();
            return p.endsWith("_sword")
                    || p.endsWith("_pickaxe")
                    || p.endsWith("_axe")
                    || p.endsWith("_shovel")
                    || p.endsWith("_hoe")
                    || p.endsWith("_helmet")
                    || p.endsWith("_chestplate")
                    || p.endsWith("_leggings")
                    || p.endsWith("_boots")
                    || p.equals("bow")
                    || p.equals("crossbow")
                    || p.equals("trident")
                    || p.equals("shield")
                    || p.equals("mace")
                    || p.equals("elytra");
        }
    }

    public static String getItemSearchName(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            String sphereTalisman = getSphereOrTalismanName(stack);
            if (!sphereTalisman.isEmpty()) {
                return sphereTalisman;
            } else {
                String special = getSpecialSetName(stack);
                if (!special.isEmpty()) {
                    return special;
                } else {
                    if (stack.isOf(Items.TIPPED_ARROW)) {
                        String arrow = getTippedArrowKey(stack);
                        if (!arrow.isEmpty()) {
                            return arrow;
                        }
                    }

                    if (stack.isOf(Items.ENCHANTED_BOOK)) {
                        String book = getEnchantedBookSearchName(stack);
                        if (!book.isEmpty()) {
                            return book;
                        }
                    }

                    if (stack.isOf(Items.POTION)
                            || stack.isOf(Items.SPLASH_POTION)
                            || stack.isOf(Items.LINGERING_POTION)) {
                        String pot = getPotionSearchName(stack);
                        if (!pot.isEmpty()) {
                            return pot;
                        }
                    }

                    String rawName = stack.getName().getString();
                    String cleanServerName = cleanItemSearchName(rawName);
                    AutoBuyItem customSetting = AutoSellItemList.getByName(cleanServerName);
                    if (customSetting != null
                            && customSetting.getSearchQuery() != null
                            && !customSetting.getSearchQuery().isEmpty()) {
                        return cleanItemSearchName(customSetting.getSearchQuery());
                    } else if (!cleanServerName.isEmpty()) {
                        return cleanServerName;
                    } else {
                        Item item = stack.getItem();
                        String vanillaName = cleanItemSearchName(item.getName().getString());
                        return !vanillaName.isEmpty()
                                ? vanillaName
                                : Registries.ITEM.getId(item).getPath().replace('_', ' ');
                    }
                }
            }
        } else {
            return "";
        }
    }

    public static String getSearchName(ItemStack stack) {
        return getItemSearchName(stack);
    }

    public static String getSphereOrTalismanName(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            String name = Formatting.strip(stack.getName().getString());
            if (name != null) {
                Matcher m = SPHERE_TALISMAN_PATTERN.matcher(name);
                if (m.find()) {
                    return m.group(1).toLowerCase(Locale.ROOT)
                            + " "
                            + m.group(2).toLowerCase(Locale.ROOT);
                }

                for (Entry<String, String> entry : FUNTIME_LORE_MAPPINGS.entrySet()) {
                    if (name.contains(entry.getKey())) {
                        return entry.getValue().toLowerCase(Locale.ROOT);
                    }
                }
            }

            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null) {
                for (Text line : lore.lines()) {
                    String lineStr = Formatting.strip(line.getString());
                    if (lineStr != null) {
                        Matcher m = SPHERE_TALISMAN_PATTERN.matcher(lineStr);
                        if (m.find()) {
                            return m.group(1).toLowerCase(Locale.ROOT)
                                    + " "
                                    + m.group(2).toLowerCase(Locale.ROOT);
                        }

                        for (Entry<String, String> entryx : FUNTIME_LORE_MAPPINGS.entrySet()) {
                            if (lineStr.contains(entryx.getKey())) {
                                return entryx.getValue().toLowerCase(Locale.ROOT);
                            }
                        }
                    }
                }
            }

            return "";
        } else {
            return "";
        }
    }

    public static String getSpecialSetName(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            String name = Formatting.strip(stack.getName().getString());
            String lower = name != null ? name.toLowerCase(Locale.ROOT) : "";
            if (lower.contains("крушител")) {
                for (String part :
                        new String[] {
                            "шлем",
                            "нагрудник",
                            "поножи",
                            "ботинки",
                            "меч",
                            "кирка",
                            "топор",
                            "булава",
                            "трезубец",
                            "арбалет",
                            "лук",
                            "элитры"
                        }) {
                    if (lower.contains(part)) {
                        return Character.toUpperCase(part.charAt(0))
                                + part.substring(1)
                                + " Крушителя";
                    }
                }

                return "Крушитель";
            } else {
                if (lower.contains("титан")) {
                    for (String partx :
                            new String[] {
                                "шлем",
                                "нагрудник",
                                "поножи",
                                "ботинки",
                                "меч",
                                "кирка",
                                "топор",
                                "булава",
                                "трезубец",
                                "арбалет",
                                "лук"
                            }) {
                        if (lower.contains(partx)) {
                            return Character.toUpperCase(partx.charAt(0))
                                    + partx.substring(1)
                                    + " Титана";
                        }
                    }
                }

                LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
                if (lore != null) {
                    for (Text line : lore.lines()) {
                        String str = Formatting.strip(line.getString());
                        if (str != null) {
                            String lStr = str.toLowerCase(Locale.ROOT);
                            if (lStr.contains("крушител")) {
                                for (String partxx :
                                        new String[] {
                                            "шлем",
                                            "нагрудник",
                                            "поножи",
                                            "ботинки",
                                            "меч",
                                            "кирка",
                                            "топор",
                                            "булава",
                                            "трезубец",
                                            "арбалет",
                                            "лук",
                                            "элитры"
                                        }) {
                                    if (lStr.contains(partxx) || lower.contains(partxx)) {
                                        return Character.toUpperCase(partxx.charAt(0))
                                                + partxx.substring(1)
                                                + " Крушителя";
                                    }
                                }

                                return "Крушитель";
                            }

                            if (lStr.contains("титан")) {
                                for (String partxxx :
                                        new String[] {
                                            "шлем",
                                            "нагрудник",
                                            "поножи",
                                            "ботинки",
                                            "меч",
                                            "кирка",
                                            "топор",
                                            "булава",
                                            "трезубец",
                                            "арбалет",
                                            "лук"
                                        }) {
                                    if (lStr.contains(partxxx) || lower.contains(partxxx)) {
                                        return Character.toUpperCase(partxxx.charAt(0))
                                                + partxxx.substring(1)
                                                + " Титана";
                                    }
                                }
                            }
                        }
                    }
                }

                return "";
            }
        } else {
            return "";
        }
    }

    public static String getCrusherItemName(ItemStack stack) {
        return getSpecialSetName(stack);
    }

    public static String getTippedArrowKey(ItemStack stack) {
        if (!stack.isOf(Items.TIPPED_ARROW)) {
            return "";
        } else {
            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null) {
                for (Text line : lore.lines()) {
                    String s = Formatting.strip(line.getString());
                    if (s != null) {
                        for (Entry<String, String> entry : FUNTIME_LORE_MAPPINGS.entrySet()) {
                            if (s.contains(entry.getKey())) {
                                return entry.getValue();
                            }
                        }
                    }
                }
            }

            PotionContentsComponent potion =
                    (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
            if (potion != null) {
                Iterator var8 = potion.getEffects().iterator();
                if (var8.hasNext()) {
                    StatusEffectInstance effect = (StatusEffectInstance) var8.next();
                    String n =
                            ((StatusEffect) effect.getEffectType().value()).getName().getString();
                    return n + " " + effect.getAmplifier();
                }
            }

            return "стрела";
        }
    }

    public static String getEnchantedBookSearchName(ItemStack stack) {
        if (!stack.isOf(Items.ENCHANTED_BOOK)) {
            return "";
        } else {
            ItemEnchantmentsComponent stored =
                    (ItemEnchantmentsComponent) stack.get(DataComponentTypes.STORED_ENCHANTMENTS);
            if (stored != null && !stored.isEmpty()) {
                for (RegistryEntry<Enchantment> ench : stored.getEnchantments()) {
                    String path = ench.getKey().map(k -> k.getValue().getPath()).orElse("");
                    String ru = getEnchantmentRuName(path);
                    if (!ru.isEmpty()) {
                        return ru;
                    }
                }
            }

            LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
            if (lore != null && !lore.lines().isEmpty()) {
                for (Text line : lore.lines()) {
                    String str = Formatting.strip(line.getString());
                    if (str != null && !str.isBlank()) {
                        String clean =
                                str.replaceAll("(?i)\\s+[IVX0-9]+$", "")
                                        .replaceAll("[^\\p{L} ]", " ")
                                        .replaceAll("\\s+", " ")
                                        .trim();
                        if (!clean.isEmpty()
                                && !clean.equalsIgnoreCase("зачарованная книга")
                                && !clean.toLowerCase(Locale.ROOT).contains("книга")) {
                            return clean;
                        }
                    }
                }
            }

            return "зачарованная книга";
        }
    }

    public static String getPotionSearchName(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            PotionContentsComponent potion =
                    (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
            if (potion != null) {
                if (potion.potion().isPresent()) {
                    String path =
                            potion.potion()
                                    .get()
                                    .getKey()
                                    .map(k -> k.getValue().getPath())
                                    .orElse("");
                    String name = getVanillaPotionRuName(path);
                    if (!name.isEmpty()) {
                        return name;
                    }
                }

                for (StatusEffectInstance effect : potion.getEffects()) {
                    String n = getEffectRuName(effect.getEffectType());
                    if (!n.isEmpty()) {
                        return n;
                    }
                }
            }

            String raw = stack.getName().getString();
            return cleanItemSearchName(raw);
        } else {
            return "";
        }
    }

    private static String getVanillaPotionRuName(String path) {
        if (path == null) {
            return "";
        } else {
            String p = path.toLowerCase(Locale.ROOT);
            if (p.contains("healing")) {
                return "зелье исцеления";
            } else if (p.contains("regeneration")) {
                return "зелье регенерации";
            } else if (p.contains("swiftness")) {
                return "зелье стремительности";
            } else if (p.contains("strength")) {
                return "зелье силы";
            } else if (p.contains("fire_resistance")) {
                return "зелье огнестойкости";
            } else if (p.contains("invisibility")) {
                return "зелье невидимости";
            } else if (p.contains("night_vision")) {
                return "зелье ночного зрения";
            } else if (p.contains("water_breathing")) {
                return "зелье подводного дыхания";
            } else if (p.contains("leaping")) {
                return "зелье прыгучести";
            } else if (p.contains("slowness")) {
                return "зелье замедления";
            } else if (p.contains("poison")) {
                return "зелье отравления";
            } else if (p.contains("harming")) {
                return "зелье урона";
            } else if (p.contains("weakness")) {
                return "зелье слабости";
            } else if (p.contains("turtle_master")) {
                return "зелье черепашьей мощи";
            } else if (p.contains("slow_falling")) {
                return "зелье плавного падения";
            } else if (p.contains("weaving")) {
                return "зелье плетения паутины";
            } else if (p.contains("oozing")) {
                return "зелье слизи";
            } else if (p.contains("wind_charged")) {
                return "зелье ветрового заряда";
            } else {
                return p.contains("infested") ? "зелье заражения" : "";
            }
        }
    }

    private static String getEffectRuName(RegistryEntry<StatusEffect> effect) {
        if (effect == null) {
            return "";
        } else if (effect.value() == StatusEffects.INSTANT_HEALTH.value()) {
            return "зелье исцеления";
        } else if (effect.value() == StatusEffects.STRENGTH.value()) {
            return "зелье силы";
        } else if (effect.value() == StatusEffects.SPEED.value()) {
            return "зелье стремительности";
        } else if (effect.value() == StatusEffects.FIRE_RESISTANCE.value()) {
            return "зелье огнестойкости";
        } else if (effect.value() == StatusEffects.INVISIBILITY.value()) {
            return "зелье невидимости";
        } else if (effect.value() == StatusEffects.NIGHT_VISION.value()) {
            return "зелье ночного зрения";
        } else if (effect.value() == StatusEffects.WATER_BREATHING.value()) {
            return "зелье подводного дыхания";
        } else if (effect.value() == StatusEffects.JUMP_BOOST.value()) {
            return "зелье прыгучести";
        } else if (effect.value() == StatusEffects.SLOWNESS.value()) {
            return "зелье замедления";
        } else if (effect.value() == StatusEffects.POISON.value()) {
            return "зелье отравления";
        } else if (effect.value() == StatusEffects.INSTANT_DAMAGE.value()) {
            return "зелье урона";
        } else if (effect.value() == StatusEffects.WEAKNESS.value()) {
            return "зелье слабости";
        } else {
            return effect.value() == StatusEffects.SLOW_FALLING.value()
                    ? "зелье плавного падения"
                    : "";
        }
    }

    private static String getEnchantmentRuName(String path) {
        return switch (path) {
            case "protection" -> "Защита";
            case "fire_protection" -> "Огнеупорность";
            case "feather_falling" -> "Невесомость";
            case "blast_protection" -> "Взрывоустойчивость";
            case "projectile_protection" -> "Защита от снарядов";
            case "respiration" -> "Подводное дыхание";
            case "aqua_affinity" -> "Подводник";
            case "thorns" -> "Шипы";
            case "depth_strider" -> "Подводная ходьба";
            case "frost_walker" -> "Ледоход";
            case "soul_speed" -> "Скорость души";
            case "swift_sneak" -> "Скрытность";
            case "sharpness" -> "Острота";
            case "smite" -> "Небесная кара";
            case "bane_of_arthropods" -> "Бич членистоногих";
            case "knockback" -> "Отдача";
            case "fire_aspect" -> "Заговор огня";
            case "looting" -> "Добыча";
            case "sweeping_edge" -> "Разящий клинок";
            case "efficiency" -> "Эффективность";
            case "silk_touch" -> "Шелковое касание";
            case "unbreaking" -> "Прочность";
            case "fortune" -> "Удача";
            case "power" -> "Сила";
            case "punch" -> "Опрокидывание";
            case "flame" -> "Воспламенение";
            case "infinity" -> "Бесконечность";
            case "luck_of_the_sea" -> "Везучий рыбак";
            case "lure" -> "Приманка";
            case "loyalty" -> "Верность";
            case "impaling" -> "Пронзатель";
            case "riptide" -> "Тягун";
            case "channeling" -> "Громовержец";
            case "multishot" -> "Залп";
            case "quick_charge" -> "Быстрая перезарядка";
            case "piercing" -> "Пронзающая стрела";
            case "mending" -> "Починка";
            case "density" -> "Плотность";
            case "breach" -> "Пробитие";
            case "wind_burst" -> "Ветровой заряд";
            default -> "";
        };
    }

    public static String cleanItemSearchName(String raw) {
        if (raw == null) {
            return "";
        } else {
            String s = Formatting.strip(raw);
            if (s == null) {
                return "";
            } else {
                s = s.replaceAll("&[0-9a-zA-Z]", " ");
                s =
                        s.replaceAll(
                                "(?i)\\[★\\]|\\[☠\\]|\\[✦\\]|\\[✧\\]|\\[\\]|\\["
                                    + " \\]|123|xxx|fff|ggg",
                                " ");
                s = s.replaceAll("[★☠✦✧⚡⚔♦●■▲▼✔✖❤❣✫✪☃漢]", " ");
                s =
                        s.replaceAll(
                                "(?iu)[\\[\\(]\\s*[0-9IVXLCDMivxlcdm]+\\s*(?:ур|lvl|level|уровен[ья]|шт|x|ед)?\\.?\\s*[\\]\\)]",
                                " ");
                s =
                        s.replaceAll(
                                "(?iu)[\\[\\(]\\s*(?:ур|lvl|level|уровен[ья]|шт|x|ед)\\.?\\s*[0-9IVXLCDMivxlcdm]+\\s*[\\]\\)]",
                                " ");
                s = s.replaceAll("^[0-9]+[xх]\\s*", " ");
                s = s.replaceAll("^x[0-9]+\\s*", " ");
                s = s.replaceAll("^[0-9]+[sшт\\.]+\\s*", " ");
                s = s.replaceAll("\\s+[0-9]+[xх]$", " ");
                s = s.replaceAll("\\s+x[0-9]+$", " ");
                s = s.replaceAll("\\s+[0-9]+[sшт\\.]+$", " ");
                s =
                        s.replaceAll(
                                "(?iu)\\s+[0-9IVXLCDMivxlcdm]+\\s*(?:ур|lvl|level|уровен[ья])\\.?$",
                                " ");
                s =
                        s.replaceAll(
                                "(?iu)\\s+(?:ур|lvl|level|уровен[ья])\\.?\\s*[0-9IVXLCDMivxlcdm]+$",
                                " ");
                s = s.replaceAll("(?iu)\\s+[IVXLCDMivxlcdm]+$", " ");
                s = s.replace('ё', 'е').replace('Ё', 'Е');
                s = s.replaceAll("[^\\p{L}0-9 ]", " ");
                return s.replaceAll("\\s+", " ").trim();
            }
        }
    }

    private boolean isSellable(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            Item item = stack.getItem();
            if (item == Items.AIR) {
                return false;
            } else {
                if (Block.getBlockFromItem(item) instanceof ShulkerBoxBlock) {
                    ContainerComponent container =
                            (ContainerComponent) stack.get(DataComponentTypes.CONTAINER);
                    if (container != null && container.iterateNonEmpty().iterator().hasNext()) {
                        return false;
                    }

                    LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
                    if (lore != null && !lore.lines().isEmpty()) {
                        for (Text t : lore.lines()) {
                            String str = t.getString().toLowerCase(Locale.ROOT);
                            if (str.contains("слот:")
                                    || str.contains("слотов:")
                                    || str.matches(".*\\d+\\s*(?:x|шт).*")) {
                                return false;
                            }
                        }
                    }
                }

                return true;
            }
        } else {
            return false;
        }
    }

    public static boolean hasMatchingEnchantments(ItemStack myStack, ItemStack aucStack) {
        if (myStack != null && aucStack != null) {
            ItemEnchantmentsComponent myEnch =
                    (ItemEnchantmentsComponent)
                            myStack.getOrDefault(
                                    DataComponentTypes.ENCHANTMENTS,
                                    ItemEnchantmentsComponent.DEFAULT);
            ItemEnchantmentsComponent aucEnch =
                    (ItemEnchantmentsComponent)
                            aucStack.getOrDefault(
                                    DataComponentTypes.ENCHANTMENTS,
                                    ItemEnchantmentsComponent.DEFAULT);
            if (myEnch.isEmpty() && aucEnch.isEmpty()) {
                return true;
            } else {
                return !myEnch.isEmpty() && !aucEnch.isEmpty() ? myEnch.equals(aucEnch) : false;
            }
        } else {
            return false;
        }
    }

    private boolean isMatchingItem(ItemStack auctionStack, ItemStack myStack, String myCleanName) {
        if (auctionStack == null
                || auctionStack.isEmpty()
                || myStack == null
                || myStack.isEmpty()) {
            return false;
        } else if (isAuctionGuiItem(auctionStack)) {
            return false;
        } else if (AuctionHelper.isUnavailableLot(auctionStack)) {
            return false;
        } else {
            String mySphere = getSphereOrTalismanName(myStack);
            String aucSphere = getSphereOrTalismanName(auctionStack);
            if (mySphere.isEmpty() && aucSphere.isEmpty()) {
                String mySpecial = getSpecialSetName(myStack);
                String aucSpecial = getSpecialSetName(auctionStack);
                if (!mySpecial.isEmpty() || !aucSpecial.isEmpty()) {
                    return mySpecial.equalsIgnoreCase(aucSpecial);
                } else if (myStack.isOf(Items.TIPPED_ARROW)) {
                    return auctionStack.isOf(Items.TIPPED_ARROW)
                            && getTippedArrowKey(myStack)
                                    .equalsIgnoreCase(getTippedArrowKey(auctionStack));
                } else if (myStack.isOf(Items.ENCHANTED_BOOK)) {
                    if (!auctionStack.isOf(Items.ENCHANTED_BOOK)) {
                        return false;
                    } else {
                        String myBook = getEnchantedBookSearchName(myStack);
                        String aucBook = getEnchantedBookSearchName(auctionStack);
                        return !myBook.isEmpty() && !aucBook.isEmpty()
                                ? myBook.equalsIgnoreCase(aucBook)
                                        || aucBook.contains(myBook)
                                        || myBook.contains(aucBook)
                                : true;
                    }
                } else if (!myStack.isOf(Items.POTION)
                        && !myStack.isOf(Items.SPLASH_POTION)
                        && !myStack.isOf(Items.LINGERING_POTION)) {
                    String aucRealName =
                            cleanItemSearchName(auctionStack.getName().getString())
                                    .toLowerCase(Locale.ROOT);
                    String myRealName =
                            cleanItemSearchName(myStack.getName().getString())
                                    .toLowerCase(Locale.ROOT);
                    if (aucRealName.isEmpty()
                            || myRealName.isEmpty()
                            || !aucRealName.equals(myRealName)
                                    && !aucRealName.contains(myRealName)
                                    && !myRealName.contains(aucRealName)) {
                        if (!auctionStack.isOf(myStack.getItem())) {
                            return false;
                        } else if (!aucRealName.isEmpty()
                                && !myRealName.isEmpty()
                                && !aucRealName.equals(myRealName)) {
                            return false;
                        } else {
                            ItemEnchantmentsComponent myEnch =
                                    (ItemEnchantmentsComponent)
                                            myStack.getOrDefault(
                                                    DataComponentTypes.ENCHANTMENTS,
                                                    ItemEnchantmentsComponent.DEFAULT);
                            if (myEnch.isEmpty()) {
                                return true;
                            } else {
                                ItemEnchantmentsComponent aucEnch =
                                        (ItemEnchantmentsComponent)
                                                auctionStack.getOrDefault(
                                                        DataComponentTypes.ENCHANTMENTS,
                                                        ItemEnchantmentsComponent.DEFAULT);
                                if (!aucEnch.isEmpty()) {
                                    for (RegistryEntry<Enchantment> ench :
                                            myEnch.getEnchantments()) {
                                        if (aucEnch.getLevel(ench) > 0) {
                                            return true;
                                        }
                                    }
                                }

                                return true;
                            }
                        }
                    } else {
                        return true;
                    }
                } else {
                    String myPot = getPotionSearchName(myStack);
                    String aucPot = getPotionSearchName(auctionStack);
                    return myPot.equalsIgnoreCase(aucPot) || aucPot.contains(myPot);
                }
            } else {
                return mySphere.equalsIgnoreCase(aucSphere);
            }
        }
    }

    public static boolean isAuctionGuiItem(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            Item item = stack.getItem();
            if (item != Items.GRAY_STAINED_GLASS_PANE
                    && item != Items.BLACK_STAINED_GLASS_PANE
                    && item != Items.RED_STAINED_GLASS_PANE
                    && item != Items.LIME_STAINED_GLASS_PANE
                    && item != Items.BARRIER
                    && item != Items.ARROW
                    && item != Items.COMPASS
                    && item != Items.CLOCK
                    && item != Items.HOPPER
                    && item != Items.CHEST) {
                return false;
            } else {
                String name = stack.getName().getString().toLowerCase(Locale.ROOT);
                return name.contains("назад")
                        || name.contains("вперед")
                        || name.contains("вперёд")
                        || name.contains("поиск")
                        || name.contains("сортировк")
                        || name.contains("категори")
                        || name.contains("баланс")
                        || name.contains("информация")
                        || name.contains("закрыть")
                        || name.contains("меню")
                        || name.contains("фильтр")
                        || name.contains("обновить");
            }
        } else {
            return false;
        }
    }

    public static AutoSell.LotPriceInfo extractLotPriceInfo(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        } else if (!stack.isOf(Items.GRAY_DYE) && !stack.isOf(Items.BARRIER)) {
            String rawName = stack.getName().getString();
            String nameLower = Formatting.strip(rawName).toLowerCase(Locale.ROOT);
            if (!nameLower.contains("не актуален")
                    && !nameLower.contains("продан")
                    && !nameLower.contains("убран")
                    && !nameLower.contains("недоступен")) {
                int qty = AuctionHelper.extractQuantity(stack);
                if (qty <= 0) {
                    qty = Math.max(1, stack.getCount());
                }

                int helperPrice = AuctionHelper.extractPrice(stack);
                if (helperPrice > 0) {
                    double unit = (double) helperPrice / qty;
                    return new AutoSell.LotPriceInfo(unit, helperPrice, qty);
                } else {
                    LoreComponent lore = (LoreComponent) stack.get(DataComponentTypes.LORE);
                    if (lore != null && !lore.lines().isEmpty()) {
                        long totalPrice = -1L;
                        double explicitUnitPrice = -1.0;

                        for (Text lineText : lore.lines()) {
                            if (lineText != null) {
                                String rawLine = Formatting.strip(lineText.getString());
                                if (rawLine != null && !rawLine.isBlank()) {
                                    String line =
                                            rawLine.toLowerCase(Locale.ROOT)
                                                    .replace('o', 'о')
                                                    .replace('e', 'е')
                                                    .replace('a', 'а')
                                                    .replace('c', 'с')
                                                    .replace(' ', ' ')
                                                    .replace(' ', ' ')
                                                    .trim();
                                    if (!line.contains("продавец")
                                            && !line.contains("seller")
                                            && !line.contains("баланс")
                                            && !line.contains("комисси")
                                            && !line.contains("кошелек")) {
                                        boolean isUnit =
                                                line.contains("за 1")
                                                        || line.contains("за шт")
                                                        || line.contains("за штуку")
                                                        || line.contains("/шт")
                                                        || line.contains("/ шт")
                                                        || line.contains("/1");
                                        if (isUnit) {
                                            String cleaned =
                                                    line.replaceAll(
                                                                    "(?iu)(?:за|по|купить|цена)?\\s*1\\s*(?:шт|штук[уа]|ед)?",
                                                                    " ")
                                                            .replaceAll(
                                                                    "(?iu)(?:/|за)\\s*(?:шт|штук[уа]|ед)",
                                                                    " ");
                                            long val = parseNumberFromLine(cleaned);
                                            if (val > 0L) {
                                                explicitUnitPrice = val;
                                            }
                                        } else if (line.contains("цена")
                                                || line.contains("монет")
                                                || line.contains("$")
                                                || line.contains("стоимост")
                                                || line.contains("купить")) {
                                            long val = parseNumberFromLine(line);
                                            if (val > 0L && totalPrice == -1L) {
                                                totalPrice = val;
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        double unitPrice = -1.0;
                        if (explicitUnitPrice > 0.0) {
                            unitPrice = explicitUnitPrice;
                            if (totalPrice <= 0L) {
                                totalPrice = Math.round(explicitUnitPrice * qty);
                            }
                        } else if (totalPrice > 0L) {
                            unitPrice = (double) totalPrice / qty;
                        }

                        return !(unitPrice <= 0.0) && totalPrice > 0L
                                ? new AutoSell.LotPriceInfo(unitPrice, totalPrice, qty)
                                : null;
                    } else {
                        return null;
                    }
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public static long parseNumberFromLine(String line) {
        if (line == null) {
            return -1L;
        } else {
            String s = line.trim();
            Matcher mSuffix =
                    Pattern.compile("([0-9][0-9\\s,\\.]*)\\s*(кк|kk|млн|m|м|к|k|тыс)", 2)
                            .matcher(s);
            if (mSuffix.find()) {
                String numStr = mSuffix.group(1).replace(" ", "").replace(',', '.');
                String suf = mSuffix.group(2).toLowerCase(Locale.ROOT);
                long mult = 1L;
                if (suf.contains("кк")
                        || suf.contains("kk")
                        || suf.contains("млн")
                        || suf.equals("m")
                        || suf.equals("м")) {
                    mult = 1000000L;
                } else if (suf.contains("к") || suf.contains("k") || suf.contains("тыс")) {
                    mult = 1000L;
                }

                try {
                    double val = Double.parseDouble(numStr);
                    return Math.round(val * mult);
                } catch (Exception var10) {
                }
            }

            int paren = s.indexOf(40);
            if (paren > 0) {
                s = s.substring(0, paren).trim();
            }

            String digits = s.replaceAll("\\D", "");
            if (!digits.isEmpty() && digits.length() <= 12) {
                try {
                    return Long.parseLong(digits);
                } catch (NumberFormatException var9) {
                }
            }

            return -1L;
        }
    }

    public static double extractUnitPriceFromLore(ItemStack stack) {
        AutoSell.LotPriceInfo info = extractLotPriceInfo(stack);
        return info != null ? info.unitPrice : -1.0;
    }

    public static long extractTotalPriceFromLore(ItemStack stack) {
        AutoSell.LotPriceInfo info = extractLotPriceInfo(stack);
        return info != null ? info.totalPrice : -1L;
    }

    public static String stripAll(String text) {
        return text == null
                ? ""
                : text.toLowerCase(Locale.ROOT)
                        .replace('ё', 'е')
                        .replaceAll("§.", "")
                        .replaceAll("&[0-9a-zA-Z]", "")
                        .replaceAll("[^a-zA-Z0-9а-яА-ЯёЁ]", "")
                        .trim();
    }

    public boolean isParsingActive() {
        return this.isParsing;
    }

    public void startParser() {
        this.isParsing = true;
    }

    public void stopParser() {
        this.isParsing = false;
    }

    public void startFromScreen() {
        if (!this.isEnable()) {
            this.toggle();
        } else {
            this.resetState();
            this.failedItemNames.clear();
            this.state = AutoSell.State.PICK;
            this.stopwatch = 0L;
        }
    }

    public void stopFromScreen() {
        if (this.isEnable()) {
            this.toggle();
        }

        this.resetState();
    }

    public void resetAntiAfkTimer() {
        this.antiAfkTimer = System.currentTimeMillis();
        this.antiAfkStep = 0;
    }

    static {
        FUNTIME_LORE_MAPPINGS.put("Хаос искажает реальность", "сфера Хаоса");
        FUNTIME_LORE_MAPPINGS.put("Шёпот Сатира звучит", "сфера Сатира");
        FUNTIME_LORE_MAPPINGS.put("Звериная дикая мощь", "сфера Бестии");
        FUNTIME_LORE_MAPPINGS.put("Дух Ареса пылает внутри", "сфера Ареса");
        FUNTIME_LORE_MAPPINGS.put("Живучесть темных глубин", "сфера Гидры");
        FUNTIME_LORE_MAPPINGS.put("Хранит волю Икара", "сфера Икара");
        FUNTIME_LORE_MAPPINGS.put("Мощь Титанов крепка", "сфера Титана");
        FUNTIME_LORE_MAPPINGS.put("Холод Эриды вечен", "сфера Эрида");
        FUNTIME_LORE_MAPPINGS.put("Несокрушимая мощь", "талисман Крушителя");
        FUNTIME_LORE_MAPPINGS.put("Раздор жаждает хаоса", "талисман Раздора");
        FUNTIME_LORE_MAPPINGS.put("Тиран подавляет слабых", "талисман Тирана");
        FUNTIME_LORE_MAPPINGS.put("Чистая, дикая агрессия", "талисман Ярости");
        FUNTIME_LORE_MAPPINGS.put("Вихрь не знает покоя", "талисман Вихря");
        FUNTIME_LORE_MAPPINGS.put("Мрак сгущается рядом", "талисман Мрака");
        FUNTIME_LORE_MAPPINGS.put("Несёт строгий приговор", "талисман Карателя");
        FUNTIME_LORE_MAPPINGS.put("Печать разжигает ярость", "талисман Демона");
        FUNTIME_LORE_MAPPINGS.put("Мучительная стрела", "Мучительная стрела");
        FUNTIME_LORE_MAPPINGS.put("Стрела Зевса", "Стрела Зевса");
        FUNTIME_LORE_MAPPINGS.put("Кровавая стрела", "Кровавая стрела");
        FUNTIME_LORE_MAPPINGS.put("Стрела обледенения", "Стрела обледенения");
        FUNTIME_LORE_MAPPINGS.put("Световая стрела", "Световая стрела");
        FUNTIME_LORE_MAPPINGS.put("Стрела терапии", "Стрела терапии");
        FUNTIME_LORE_MAPPINGS.put("Иссушение III", "Мучительная стрела");
        FUNTIME_LORE_MAPPINGS.put("Замедление III", "Стрела Зевса");
        FUNTIME_LORE_MAPPINGS.put("Тошнота", "Кровавая стрела");
        FUNTIME_LORE_MAPPINGS.put("Спешка III", "Световая стрела");
        FUNTIME_LORE_MAPPINGS.put("Замедление V", "Стрела терапии");
        FUNTIME_LORE_MAPPINGS.put("Замедление IX", "Стрела обледенения");
    }

    public static class LotPriceInfo {
        public final double unitPrice;
        public final long totalPrice;
        public final int quantity;

        public LotPriceInfo(double unitPrice, long totalPrice, int quantity) {
            this.unitPrice = unitPrice;
            this.totalPrice = totalPrice;
            this.quantity = quantity;
        }
    }

    private static enum State {
        IDLE,
        PICK,
        SEARCH,
        WAIT_LOTS,
        SEND_SELL,
        AFTER_SELL;
    }
}
