package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.network.packet.c2s.play.BundleItemSelectedC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;

import org.lwjgl.glfw.GLFW;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.EventInput;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.impl.combat.MaceHelper;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.MoveComponent;
import diadlo.module.impl.movement.AutoSprint;
import diadlo.ui.PotionMenuScreen;
import diadlo.ui.wheel.ItemStorageUtil;
import diadlo.ui.wheel.WheelScreen;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.notifications.Notifications;
import diadlo.utils.other.Mathf;
import diadlo.utils.other.TimerUtil;
import diadlo.utils.player.InventoryActionUtil;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;

@IModule(
        name = "ServerHelper",
        description = "Быстрое использование предметов по кнопке",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Assist extends Module {
    private static Assist instance;
    public final ModeSetting mode =
            new ModeSetting("Режим", "SpookyTime", "SpookyTime", "Funtime", "HolyWorld", "Funsky");
    public final BindSettings windChargeBind =
            new BindSettings("Виндхоп", -1).hidden(() -> !this.mode.is("HolyWorld"));
    public final BooleanSetting ftAutoAura =
            new BooleanSetting("Авто божья аура", true).hidden(() -> !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings hwExplosiveTrapBind =
            new BindSettings("Взрывная трапка", -1).hidden(() -> !this.mode.is("HolyWorld"));
    public final BindSettings hwStanBind =
            new BindSettings("Стан", -1).hidden(() -> !this.mode.is("HolyWorld"));
    public final BindSettings hwExplosiveThingBind =
            new BindSettings("Взрывная штучка", -1).hidden(() -> !this.mode.is("HolyWorld"));
    public final BindSettings hwTrapBind =
            new BindSettings("Трапка", -1).hidden(() -> !this.mode.is("HolyWorld"));
    public final BindSettings hwSnowballBind =
            new BindSettings("Ком снега", -1).hidden(() -> !this.mode.is("HolyWorld"));
    public final BooleanSetting hwBypass =
            new BooleanSetting("Обход", true).hidden(() -> !this.mode.is("HolyWorld"));
    public final BooleanSetting autoChorus =
            new BooleanSetting("Авто хорус", false).hidden(() -> !this.mode.is("HolyWorld"));
    private boolean usingChorus = false;
    private int chorusPrevSlot = -1;
    private int chorusInvSlot = -1;
    private final TimerUtil chorusTargetTimer = new TimerUtil();
    private final TimerUtil chorusWaitTimer = new TimerUtil();
    private double chorusPrevX;
    private double chorusPrevZ;
    private boolean chorusPosInit = false;
    private Assist.FtActionState ftState = Assist.FtActionState.IDLE;
    private int ftOriginalSlot = -1;
    private int ftInventorySlot = -1;
    private int ftLegitInventorySlot = -1;
    private Assist.Action ftCurrentAction = null;
    private boolean ftSprintCancelled = false;
    private final List<Assist.Action> ftActionQueue = new ArrayList<>();
    private final TimerUtil ftQueueTimer = new TimerUtil();
    private long lastAutoAuraTime = 0L;
    private Assist.HWState hwState = Assist.HWState.IDLE;
    private Item hwCurrentItem = null;
    private int hwOldHotbarSlot = -1;
    private int hwTargetHotbarSlot = -1;
    private int hwSwappedFromSlot = -1;
    private boolean hwRestoreSwappedSlot = false;
    private long hwActionStartTime = 0L;
    private final Random hwRandom = new Random();
    public final BindSettings disorientationKey =
            new BindSettings("Дезориентация", -1)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings trapKey =
            new BindSettings("Трапка", -1)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings plastKey =
            new BindSettings("Пласт", -1)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings dustKey =
            new BindSettings("Явная пыль", -1)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings snegKey =
            new BindSettings("Снег заморозки", -1)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings auraKey =
            new BindSettings("Божья аура", -1)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings fireTornadoKey =
            new BindSettings("Огненный смерч", -1)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings windChargeKey =
            new BindSettings("Заряд ветра", -1)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final ModeSetting potionUsageMode =
            new ModeSetting("Как использовать Зелья", "Обычно", "Обычно", "Колесо")
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public final BindSettings potionWheelBind =
            new BindSettings("Бинд колеса зелий", -1)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || !this.potionUsageMode.is("Колесо"));
    public final SliderSetting potionWheelSlots =
            new SliderSetting("Ячейки зелий", 4.0, 3.0, 8.0, 1.0, true)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || !this.potionUsageMode.is("Колесо"));
    public final StringSetting pSlot1 =
            new StringSetting("Зелье 1", "minecraft:air").hidden(() -> true);
    public final StringSetting pSlot2 =
            new StringSetting("Зелье 2", "minecraft:air").hidden(() -> true);
    public final StringSetting pSlot3 =
            new StringSetting("Зелье 3", "minecraft:air").hidden(() -> true);
    public final StringSetting pSlot4 =
            new StringSetting("Зелье 4", "minecraft:air").hidden(() -> true);
    public final StringSetting pSlot5 =
            new StringSetting("Зелье 5", "minecraft:air").hidden(() -> true);
    public final StringSetting pSlot6 =
            new StringSetting("Зелье 6", "minecraft:air").hidden(() -> true);
    public final StringSetting pSlot7 =
            new StringSetting("Зелье 7", "minecraft:air").hidden(() -> true);
    public final StringSetting pSlot8 =
            new StringSetting("Зелье 8", "minecraft:air").hidden(() -> true);
    public final BindSettings hlopushkaKey =
            new BindSettings("Хлопушка", -1)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BooleanSetting hlopushkaUnderSelf =
            new BooleanSetting("Хлопушка под себя", false)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BindSettings holyWaterKey =
            new BindSettings("Святая вода", -1)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BooleanSetting holyWaterUnderSelf =
            new BooleanSetting("Святая вода под себя", false)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BindSettings gnevKey =
            new BindSettings("Зелье Гнева", -1)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BooleanSetting gnevUnderSelf =
            new BooleanSetting("Зелье Гнева под себя", false)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BindSettings paladinKey =
            new BindSettings("Зелье Палладина", -1)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BooleanSetting paladinUnderSelf =
            new BooleanSetting("Зелье Палладина под себя", false)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BindSettings assassinKey =
            new BindSettings("Зелье Ассасина", -1)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BooleanSetting assassinUnderSelf =
            new BooleanSetting("Зелье Ассасина под себя", false)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BindSettings radiationKey =
            new BindSettings("Зелье Радиации", -1)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BooleanSetting radiationUnderSelf =
            new BooleanSetting("Зелье Радиации под себя", false)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BindSettings snotvornoeKey =
            new BindSettings("Снотворное", -1)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BooleanSetting snotvornoeUnderSelf =
            new BooleanSetting("Снотворное под себя", false)
                    .hidden(
                            () ->
                                    !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky"))
                                            || this.potionUsageMode.is("Колесо"));
    public final BooleanSetting swingArm =
            new BooleanSetting("Анимация руки", true)
                    .hidden(() -> !this.mode.is("SpookyTime") && !(this.mode.is("Funtime") || this.mode.is("Funsky")));
    public BindSettings[] actionBinds;
    public Assist.Action[] actionMap;
    private boolean[] spookyWasPressed;
    private boolean wasWind;
    private boolean wasPotionWheelPressed = false;
    public static final Map<String, Integer> CUSTOM_POTION_BINDS = new HashMap<>();
    private final Map<String, Boolean> customPotionWasPressed = new HashMap<>();
    public static final Map<String, Boolean> POTION_UNDER_SELF = new HashMap<>();
    private final ArrayDeque<Assist.Action> testQueue = new ArrayDeque<>();
    private boolean testActive = false;
    private int testBypassTicks = 0;
    private Assist.Action testBypassAction = null;
    private boolean testBypassWasSprinting = false;
    private int testUseCooldownTicks = 0;
    private static final int TEST_USE_COOLDOWN_TICKS = 3;
    private Assist.Action testWaitStillAction = null;
    private long testWaitStillDeadline = 0L;
    private static final long TEST_WAIT_STILL_MAX_MS = 110L;
    private static final double TEST_PLAST_STILL_EPSILON = 0.02;
    public static volatile boolean SUPPRESS_VANILLA_USE = false;
    private String lastMode = null;
    private long hwLastActionTime = 0L;
    public static ItemStack currentCustomPotionTarget = null;
    private long windChargeThrowTime = 0L;
    public static boolean windJumpActive = false;
    private boolean windJumpKeyHeld = false;

    public static Assist getInstance() {
        return instance != null
                ? instance
                : (Diadlo.get != null && Diadlo.get.manager != null
                        ? (Assist) Diadlo.get.manager.getModule(Assist.class)
                        : null);
    }

    public static boolean isPotionUnderSelf(String potionName) {
        if (potionName == null) {
            return false;
        } else {
            String clean =
                    PotionMenuScreen.cleanPotionName(potionName).toLowerCase(Locale.ROOT).trim();
            if (clean.isEmpty()) {
                return false;
            } else {
                Boolean exact = POTION_UNDER_SELF.get(clean);
                if (exact != null) {
                    return exact;
                } else {
                    String cleanNoSpace = clean.replace(" ", "");
                    Boolean noSpaceExact = POTION_UNDER_SELF.get(cleanNoSpace);
                    if (noSpaceExact != null) {
                        return noSpaceExact;
                    } else {
                        Assist assist = instance;
                        if (assist != null) {
                            if (clean.contains("хлопушк") || clean.contains("вспышк")) {
                                return assist.hlopushkaUnderSelf.get();
                            }

                            if (clean.contains("вод")
                                    || clean.contains("медик")
                                    || clean.contains("свят")) {
                                return assist.holyWaterUnderSelf.get();
                            }

                            if (clean.contains("гнев") || clean.contains("киллер")) {
                                return assist.gnevUnderSelf.get();
                            }

                            if (clean.contains("палад")
                                    || clean.contains("паллад")
                                    || clean.contains("победител")) {
                                return assist.paladinUnderSelf.get();
                            }

                            if (clean.contains("ассас")
                                    || clean.contains("асас")
                                    || clean.contains("агент")
                                    || clean.contains("флеш")) {
                                return assist.assassinUnderSelf.get();
                            }

                            if (clean.contains("радиац")
                                    || clean.contains("кислот")
                                    || clean.contains("серная")) {
                                return assist.radiationUnderSelf.get();
                            }

                            if (clean.contains("снотворн") || clean.contains("отрыжк")) {
                                return assist.snotvornoeUnderSelf.get();
                            }
                        }

                        if (clean.contains("хлопушк") || clean.contains("вспышк")) {
                            Boolean b = getUnderSelfAlias("хлопушка", "хлопушки", "вспышка");
                            if (b != null) {
                                return b;
                            }
                        }

                        if (clean.contains("вод")
                                || clean.contains("медик")
                                || clean.contains("свят")) {
                            Boolean b =
                                    getUnderSelfAlias("святая вода", "святаявода", "святой воды");
                            if (b != null) {
                                return b;
                            }
                        }

                        if (clean.contains("гнев") || clean.contains("киллер")) {
                            Boolean b =
                                    getUnderSelfAlias("зелье гнева", "зельегнева", "зелья гнева");
                            if (b != null) {
                                return b;
                            }
                        }

                        if (clean.contains("палад")
                                || clean.contains("паллад")
                                || clean.contains("победител")) {
                            Boolean b =
                                    getUnderSelfAlias(
                                            "зелье палладина",
                                            "зелье паладина",
                                            "зельепалладина",
                                            "зельепаладина",
                                            "зелья палладина",
                                            "зелья паладина");
                            if (b != null) {
                                return b;
                            }
                        }

                        if (clean.contains("ассас")
                                || clean.contains("асас")
                                || clean.contains("агент")
                                || clean.contains("флеш")) {
                            Boolean b =
                                    getUnderSelfAlias(
                                            "зелье ассасина", "зельеассасина", "зелья ассасина");
                            if (b != null) {
                                return b;
                            }
                        }

                        if (clean.contains("радиац")
                                || clean.contains("кислот")
                                || clean.contains("серная")) {
                            Boolean b =
                                    getUnderSelfAlias(
                                            "зелье радиации", "зельерадиации", "зелья радиации");
                            if (b != null) {
                                return b;
                            }
                        }

                        if (clean.contains("снотворн") || clean.contains("отрыжк")) {
                            Boolean b = getUnderSelfAlias("снотворное", "снотворного");
                            if (b != null) {
                                return b;
                            }
                        }

                        for (Entry<String, Boolean> entry : POTION_UNDER_SELF.entrySet()) {
                            if (!entry.getValue()) {
                                String key =
                                        PotionMenuScreen.cleanPotionName(entry.getKey())
                                                .toLowerCase(Locale.ROOT)
                                                .trim();
                                if (!key.isEmpty()) {
                                    String keyNoSpace = key.replace(" ", "");
                                    if (clean.equals(key)
                                            || cleanNoSpace.equals(keyNoSpace)
                                            || key.length() >= 4 && clean.contains(key)
                                            || clean.length() >= 4 && key.contains(clean)) {
                                        return false;
                                    }
                                }
                            }
                        }

                        for (Entry<String, Boolean> entryx : POTION_UNDER_SELF.entrySet()) {
                            if (entryx.getValue()) {
                                String key =
                                        PotionMenuScreen.cleanPotionName(entryx.getKey())
                                                .toLowerCase(Locale.ROOT)
                                                .trim();
                                if (!key.isEmpty()) {
                                    String keyNoSpace = key.replace(" ", "");
                                    if (clean.equals(key)
                                            || cleanNoSpace.equals(keyNoSpace)
                                            || key.length() >= 4 && clean.contains(key)
                                            || clean.length() >= 4 && key.contains(clean)) {
                                        return true;
                                    }
                                }
                            }
                        }

                        return false;
                    }
                }
            }
        }
    }

    private static Boolean getUnderSelfAlias(String... aliases) {
        for (String a : aliases) {
            Boolean val = POTION_UNDER_SELF.get(a);
            if (val != null) {
                return val;
            }
        }

        return null;
    }

    private static boolean isPredefinedPotionAction(Assist.Action act) {
        return act == Assist.Action.HLOPUSHKA
                || act == Assist.Action.HOLY_WATER
                || act == Assist.Action.GNEV
                || act == Assist.Action.PALADIN
                || act == Assist.Action.ASSASSIN
                || act == Assist.Action.RADIATION
                || act == Assist.Action.SNOTVORNOE;
    }

    public boolean isActionRequiringPitchDown(Assist.Action act) {
        if (act == null) {
            return false;
        } else if (act == Assist.Action.WIND_CHARGE) {
            return true;
        } else if (act == Assist.Action.CUSTOM_POTION) {
            return currentCustomPotionTarget != null && !currentCustomPotionTarget.isEmpty()
                    ? isPotionUnderSelf(currentCustomPotionTarget.getName().getString())
                    : false;
        } else if (isPredefinedPotionAction(act)) {
            return this.isActionUnderSelf(act);
        } else if (this.isActionUnderSelf(act)) {
            return true;
        } else {
            if (mc.player != null) {
                ItemStack main = mc.player.getMainHandStack();
                if (this.isPotion(main)
                        && this.matchesAction(main, act)
                        && isPotionUnderSelf(main.getName().getString())) {
                    return true;
                }

                ItemStack off = mc.player.getOffHandStack();
                if (this.isPotion(off)
                        && this.matchesAction(off, act)
                        && isPotionUnderSelf(off.getName().getString())) {
                    return true;
                }

                for (int i = 0; i < 36; i++) {
                    ItemStack st = mc.player.getInventory().getStack(i);
                    if (this.isPotion(st)
                            && this.matchesAction(st, act)
                            && isPotionUnderSelf(st.getName().getString())) {
                        return true;
                    }
                }
            }

            return false;
        }
    }

    public boolean isActionUnderSelf(Assist.Action act) {
        if (act == null || act == Assist.Action.WIND_CHARGE) {
            return false;
        } else if (act != Assist.Action.CUSTOM_POTION) {
            switch (act) {
                case HLOPUSHKA:
                    return this.hlopushkaUnderSelf.get();
                case HOLY_WATER:
                    return this.holyWaterUnderSelf.get();
                case GNEV:
                    return this.gnevUnderSelf.get();
                case PALADIN:
                    return this.paladinUnderSelf.get();
                case ASSASSIN:
                    return this.assassinUnderSelf.get();
                case RADIATION:
                    return this.radiationUnderSelf.get();
                case SNOTVORNOE:
                    return this.snotvornoeUnderSelf.get();
                default:
                    return !act.query.isEmpty() ? isPotionUnderSelf(act.query) : false;
            }
        } else {
            return currentCustomPotionTarget != null && !currentCustomPotionTarget.isEmpty()
                    ? isPotionUnderSelf(currentCustomPotionTarget.getName().getString())
                    : false;
        }
    }

    public Assist() {
        instance = this;
        this.addSettings(
                this.mode,
                this.autoChorus,
                this.windChargeBind,
                this.ftAutoAura,
                this.hwExplosiveTrapBind,
                this.hwStanBind,
                this.hwExplosiveThingBind,
                this.hwTrapBind,
                this.hwSnowballBind,
                this.hwBypass,
                this.disorientationKey,
                this.trapKey,
                this.plastKey,
                this.dustKey,
                this.snegKey,
                this.auraKey,
                this.fireTornadoKey,
                this.windChargeKey,
                this.potionUsageMode,
                this.potionWheelBind,
                this.potionWheelSlots,
                this.hlopushkaKey,
                this.hlopushkaUnderSelf,
                this.holyWaterKey,
                this.holyWaterUnderSelf,
                this.gnevKey,
                this.gnevUnderSelf,
                this.paladinKey,
                this.paladinUnderSelf,
                this.assassinKey,
                this.assassinUnderSelf,
                this.radiationKey,
                this.radiationUnderSelf,
                this.snotvornoeKey,
                this.snotvornoeUnderSelf,
                this.pSlot1,
                this.pSlot2,
                this.pSlot3,
                this.pSlot4,
                this.pSlot5,
                this.pSlot6,
                this.pSlot7,
                this.pSlot8);
        this.actionBinds =
                new BindSettings[] {
                    this.disorientationKey,
                    this.trapKey,
                    this.plastKey,
                    this.dustKey,
                    this.snegKey,
                    this.auraKey,
                    this.fireTornadoKey,
                    this.windChargeKey,
                    this.hlopushkaKey,
                    this.holyWaterKey,
                    this.gnevKey,
                    this.paladinKey,
                    this.assassinKey,
                    this.radiationKey,
                    this.snotvornoeKey
                };
        this.actionMap =
                new Assist.Action[] {
                    Assist.Action.DISORIENTATION,
                    Assist.Action.TRAP,
                    Assist.Action.PLAST,
                    Assist.Action.DUST,
                    Assist.Action.FREEZE_SNOW,
                    Assist.Action.AURA,
                    Assist.Action.FIRE_TORNADO,
                    Assist.Action.WIND_CHARGE,
                    Assist.Action.HLOPUSHKA,
                    Assist.Action.HOLY_WATER,
                    Assist.Action.GNEV,
                    Assist.Action.PALADIN,
                    Assist.Action.ASSASSIN,
                    Assist.Action.RADIATION,
                    Assist.Action.SNOTVORNOE
                };
        this.spookyWasPressed = new boolean[this.actionBinds.length];
        PotionMenuScreen.loadCustomPotionBinds();
        PotionMenuScreen.loadCustomPotionUnderSelf();
    }

    @Override
    public void onEnable() {
        PotionMenuScreen.loadCustomPotionUnderSelf();
        PotionMenuScreen.loadCustomPotionBinds();
        this.resetTestState();
        this.lastMode = this.mode.get();
        super.onEnable();
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (this.enable) {
            this.handleWindJump();
            if (mc.player != null
                    && mc.world != null
                    && mc.interactionManager != null
                    && mc.getNetworkHandler() != null) {
                this.handleModeSwitch();
                if (this.mode.is("SpookyTime")) {
                    this.checkBinds();
                    this.testTick();
                } else if ((this.mode.is("Funtime") || this.mode.is("Funsky"))) {
                    this.handleFunTime();
                } else {
                    this.handleAutoChorus();
                    if (mc.currentScreen == null) {
                        this.handleHolyWorld();
                    }
                }
            } else {
                this.testQueue.clear();
            }
        }
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (this.enable
                && !this.mode.is("SpookyTime")
                && this.autoChorus.get()
                && this.usingChorus
                && !e.isSend()) {
            LivingEntity target = AttackAura.target;
            if (target != null
                    && e.getPacket() instanceof EntityPositionSyncS2CPacket p
                    && p.id() == target.getId()) {
                this.chorusWaitTimer.reset();
            }
        }
    }

    private void handleModeSwitch() {
        String cur = this.mode.get();
        if (this.lastMode == null) {
            this.lastMode = cur;
        } else if (!cur.equals(this.lastMode)) {
            this.lastMode = cur;
            this.stopChorus();
            this.ftActionQueue.clear();
            this.resetFtState();
            this.resetHWState();
            this.resetTestState();
            MoveComponent.stop = false;
            MoveComponent.stopTicks = 0;
            GrimBypass.ACTIVE = false;
            GrimBypass.reset();
            SUPPRESS_VANILLA_USE = false;
        }
    }

    private void handleAutoChorus() {
        if (this.autoChorus.get()
                && mc.player != null
                && mc.world != null
                && mc.currentScreen == null) {
            LivingEntity target = AttackAura.target;
            if (this.usingChorus) {
                mc.options.useKey.setPressed(true);
                double cx = mc.player.getX();
                double cz = mc.player.getZ();
                if (this.chorusPosInit
                        && Math.hypot(cx - this.chorusPrevX, cz - this.chorusPrevZ) > 2.0) {
                    this.stopChorus();
                } else {
                    this.chorusPrevX = cx;
                    this.chorusPrevZ = cz;
                    this.chorusPosInit = true;
                    if (this.chorusWaitTimer.hasReached(2500.0)) {
                        this.stopChorus();
                    }
                }
            } else if (target != null && target.isAlive() && mc.player.distanceTo(target) < 5.0F) {
                boolean targetEating =
                        target.isUsingItem() && target.getActiveItem().isOf(Items.CHORUS_FRUIT);
                if (!targetEating) {
                    this.chorusTargetTimer.reset();
                } else if (this.chorusTargetTimer.hasReached(200.0)) {
                    this.startChorus();
                    if (AttackAura.target == null) {
                        AttackAura.target = target;
                    }
                }
            } else {
                this.chorusTargetTimer.reset();
            }
        } else {
            this.stopChorus();
        }
    }

    private void startChorus() {
        int slot = this.findChorusSlot();
        if (slot != -1) {
            this.chorusPrevSlot = mc.player.getInventory().getSelectedSlot();
            if (slot <= 8) {
                this.chorusInvSlot = -1;
                InventoryActionUtil.selectSlot(slot);
            } else {
                this.chorusInvSlot = slot;
                InventoryActionUtil.swapWithHotbar(slot, this.chorusPrevSlot);
            }

            mc.options.useKey.setPressed(true);
            this.usingChorus = true;
            this.chorusPrevX = mc.player.getX();
            this.chorusPrevZ = mc.player.getZ();
            this.chorusPosInit = true;
            this.chorusWaitTimer.reset();
        }
    }

    private void stopChorus() {
        if (this.usingChorus) {
            if (mc.options != null && mc.options.useKey != null) {
                mc.options.useKey.setPressed(false);
            }

            if (mc.player != null) {
                if (this.chorusInvSlot >= 0) {
                    InventoryActionUtil.swapWithHotbar(this.chorusInvSlot, this.chorusPrevSlot);
                } else if (this.chorusPrevSlot >= 0 && this.chorusPrevSlot <= 8) {
                    InventoryActionUtil.selectSlot(this.chorusPrevSlot);
                }
            }

            this.usingChorus = false;
            this.chorusPrevSlot = -1;
            this.chorusInvSlot = -1;
            this.chorusPosInit = false;
        }
    }

    private int findChorusSlot() {
        int hotbar = InventoryActionUtil.findItem(Items.CHORUS_FRUIT, true);
        return hotbar != -1 ? hotbar : InventoryActionUtil.findItem(Items.CHORUS_FRUIT, false);
    }

    private void cancelFtSprint(int ticks) {
        if (mc.player != null && mc.player.isSprinting()) {
            mc.player.setSprinting(false);
            if (mc.options != null && mc.options.sprintKey != null) {
                mc.options.sprintKey.setPressed(false);
            }

            this.ftSprintCancelled = true;
            AutoSprint.legitSprintResetTicks = Math.max(AutoSprint.legitSprintResetTicks, ticks);
        }
    }

    private void restoreFtSprint() {
        if (this.ftSprintCancelled) {
            if (mc.options != null && mc.options.sprintKey != null && mc.getWindow() != null) {
                mc.options.sprintKey.setPressed(
                        InputUtil.isKeyPressed(
                                mc.getWindow(), mc.options.sprintKey.getDefaultKey().getCode()));
            }

            this.ftSprintCancelled = false;
        }
    }

    private void sendEmptyPlayerInput() {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler()
                    .sendPacket(
                            new PlayerInputC2SPacket(
                                    new PlayerInput(
                                            false, false, false, false, false, false, false)));
        }
    }

    private void restorePlayerInput() {
        if (mc.getNetworkHandler() != null && mc.player != null && mc.player.input != null) {
            mc.getNetworkHandler()
                    .sendPacket(new PlayerInputC2SPacket(mc.player.input.playerInput));
        }
    }

    private void handleFunTime() {
        if (mc.player != null && mc.world != null) {
            if (this.ftState == Assist.FtActionState.RESTORE) {
                this.finishFtLegitAction();
            } else if (this.ftState == Assist.FtActionState.INVENTORY_USE) {
                this.executeFtInventoryUse();
            }

            this.checkBinds();
            if (this.ftState == Assist.FtActionState.IDLE) {
                if (this.ftAutoAura.get()) {
                    boolean hasNegative = false;
                    StatusEffectInstance poison = mc.player.getStatusEffect(StatusEffects.POISON);
                    if (poison != null
                            && poison.getAmplifier() >= 0
                            && poison.getDuration() >= 1000) {
                        hasNegative = true;
                    }

                    StatusEffectInstance slowness =
                            mc.player.getStatusEffect(StatusEffects.SLOWNESS);
                    if (slowness != null
                            && slowness.getAmplifier() >= 2
                            && slowness.getDuration() >= 1800) {
                        hasNegative = true;
                    }

                    StatusEffectInstance weakness =
                            mc.player.getStatusEffect(StatusEffects.WEAKNESS);
                    if (weakness != null
                            && weakness.getAmplifier() >= 1
                            && weakness.getDuration() >= 1800) {
                        hasNegative = true;
                    }

                    StatusEffectInstance wither = mc.player.getStatusEffect(StatusEffects.WITHER);
                    if (wither != null
                            && wither.getAmplifier() >= 3
                            && wither.getDuration() >= 600) {
                        hasNegative = true;
                    }

                    if (hasNegative && System.currentTimeMillis() - this.lastAutoAuraTime > 2000L) {
                        this.lastAutoAuraTime = System.currentTimeMillis();
                        this.triggerFtAction(Assist.Action.AURA);
                    }
                }

                if (this.ftState == Assist.FtActionState.IDLE
                        && !this.ftActionQueue.isEmpty()
                        && this.ftQueueTimer.hasReached(100.0)) {
                    Assist.Action nextAction = this.ftActionQueue.remove(0);
                    if (nextAction != null) {
                        this.triggerFtAction(nextAction);
                        this.ftQueueTimer.reset();
                    }
                }
            }
        } else {
            this.resetFtState();
        }
    }

    public void triggerFtAction(Assist.Action action) {
        if (mc.player != null && mc.world != null) {
            if (this.matchesAction(mc.player.getMainHandStack(), action)) {
                if (mc.player
                        .getItemCooldownManager()
                        .isCoolingDown(mc.player.getMainHandStack())) {
                    Notifications.add(
                            mc.player.getMainHandStack().copy(), action.query + " в кулдауне");
                } else {
                    boolean down = this.isActionRequiringPitchDown(action);
                    this.testUseHand(Hand.MAIN_HAND, down, action == Assist.Action.WIND_CHARGE);
                    Notifications.add(mc.player.getMainHandStack().copy(), action.successText);
                }
            } else if (this.matchesAction(mc.player.getOffHandStack(), action)) {
                if (mc.player.getItemCooldownManager().isCoolingDown(mc.player.getOffHandStack())) {
                    Notifications.add(
                            mc.player.getOffHandStack().copy(), action.query + " в кулдауне");
                } else {
                    boolean down = this.isActionRequiringPitchDown(action);
                    this.testUseHand(Hand.OFF_HAND, down, action == Assist.Action.WIND_CHARGE);
                    Notifications.add(mc.player.getOffHandStack().copy(), action.successText);
                }
            } else {
                Slot slot = this.findFtSlot(action);
                if (slot != null) {
                    ItemStack stack = slot.getStack();
                    if (mc.player.getItemCooldownManager().isCoolingDown(stack)) {
                        Notifications.add(
                                stack.isEmpty() ? new ItemStack(action.item) : stack,
                                action.query + " в кулдауне");
                    } else if (this.ftState == Assist.FtActionState.IDLE) {
                        this.startFtActionLegit(slot, action);
                    } else if (!this.ftActionQueue.contains(action)) {
                        this.ftActionQueue.add(action);
                    }
                } else {
                    Slot anySlot = this.findAnyMatchingFtSlot(action);
                    if (anySlot != null
                            && mc.player
                                    .getItemCooldownManager()
                                    .isCoolingDown(anySlot.getStack())) {
                        Notifications.add(anySlot.getStack(), action.query + " в кулдауне");
                    } else {
                        Notifications.add(new ItemStack(action.item), action.failText);
                    }
                }
            }
        }
    }

    private void startFtActionLegit(Slot slot, Assist.Action action) {
        if (mc.player != null) {
            this.ftOriginalSlot = mc.player.getInventory().selectedSlot;
            this.ftCurrentAction = action;
            ItemStack notifStack =
                    slot.getStack().isEmpty() ? new ItemStack(action.item) : slot.getStack().copy();
            Notifications.add(notifStack, action.successText);
            boolean isHotbar = slot.id >= 36 && slot.id < 45;
            boolean down = this.isActionRequiringPitchDown(action);
            if (isHotbar) {
                int hotbarSlot = slot.id - 36;
                this.ftLegitInventorySlot = -1;
                this.ftInventorySlot = -1;
                mc.player.getInventory().selectedSlot = hotbarSlot;
                this.testUseHand(Hand.MAIN_HAND, down, action == Assist.Action.WIND_CHARGE);
                this.ftState = Assist.FtActionState.RESTORE;
            } else {
                this.ftLegitInventorySlot = slot.id;
                this.ftInventorySlot = slot.id;
                this.cancelFtSprint(2);
                this.ftState = Assist.FtActionState.INVENTORY_USE;
            }
        }
    }

    private void executeFtInventoryUse() {
        if (mc.player != null && mc.interactionManager != null) {
            int currentSlot = mc.player.getInventory().selectedSlot;
            this.sendEmptyPlayerInput();
            mc.interactionManager.clickSlot(
                    0, this.ftInventorySlot, currentSlot, SlotActionType.SWAP, mc.player);
            boolean down = this.isActionRequiringPitchDown(this.ftCurrentAction);
            this.testUseHand(
                    Hand.MAIN_HAND, down, this.ftCurrentAction == Assist.Action.WIND_CHARGE);
            this.restorePlayerInput();
            this.ftInventorySlot = -1;
            this.ftState = Assist.FtActionState.RESTORE;
        } else {
            this.resetFtState();
        }
    }

    private void finishFtLegitAction() {
        if (mc.player == null) {
            this.resetFtState();
        } else {
            if (this.ftLegitInventorySlot != -1 && mc.interactionManager != null) {
                this.sendEmptyPlayerInput();
                mc.interactionManager.clickSlot(
                        0,
                        this.ftLegitInventorySlot,
                        mc.player.getInventory().selectedSlot,
                        SlotActionType.SWAP,
                        mc.player);
                this.restorePlayerInput();
            }

            if (this.ftOriginalSlot != -1) {
                mc.player.getInventory().selectedSlot = this.ftOriginalSlot;
            }

            this.restoreFtSprint();
            this.resetFtState();
        }
    }

    private Slot findFtSlot(Assist.Action action) {
        if (mc.player != null && mc.player.playerScreenHandler != null) {
            List<Slot> slots = mc.player.playerScreenHandler.slots;
            int[][] ranges = new int[][] {{36, 44}, {9, 35}};

            for (int[] range : ranges) {
                for (int i = range[0]; i <= range[1]; i++) {
                    if (i < slots.size()) {
                        Slot slot = slots.get(i);
                        ItemStack stack = slot.getStack();
                        if (!stack.isEmpty()
                                && this.matchesAction(stack, action)
                                && !mc.player.getItemCooldownManager().isCoolingDown(stack)) {
                            return slot;
                        }
                    }
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private Slot findAnyMatchingFtSlot(Assist.Action action) {
        if (mc.player != null && mc.player.playerScreenHandler != null) {
            List<Slot> slots = mc.player.playerScreenHandler.slots;
            int[][] ranges = new int[][] {{36, 44}, {9, 35}};

            for (int[] range : ranges) {
                for (int i = range[0]; i <= range[1]; i++) {
                    if (i < slots.size()) {
                        Slot slot = slots.get(i);
                        ItemStack stack = slot.getStack();
                        if (!stack.isEmpty() && this.matchesAction(stack, action)) {
                            return slot;
                        }
                    }
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private void resetFtState() {
        if (this.ftSprintCancelled) {
            this.restoreFtSprint();
        }

        this.ftState = Assist.FtActionState.IDLE;
        this.ftOriginalSlot = -1;
        this.ftInventorySlot = -1;
        this.ftLegitInventorySlot = -1;
        this.ftCurrentAction = null;
    }

    private void handleHolyWorld() {
        if (mc.currentScreen == null) {
            this.checkHolyWorldBinds();
            if (this.hwState != Assist.HWState.IDLE) {
                long now = System.currentTimeMillis();
                switch (this.hwState) {
                    case USE:
                        if (now - this.hwActionStartTime >= 30 + this.hwRandom.nextInt(20)) {
                            if (this.hwCurrentItem == Items.WIND_CHARGE) {
                                float yaw = mc.player.getYaw();
                                float pitch = 90.0F;
                                mc.interactionManager.sendSequencedPacket(
                                        mc.world,
                                        sequence ->
                                                new PlayerInteractItemC2SPacket(
                                                        Hand.MAIN_HAND, sequence, yaw, pitch));
                                if (true) {
                                    mc.player.swingHand(Hand.MAIN_HAND);
                                }

                                MaceHelper.onWindChargeUsed();
                                this.startWindJump();
                            } else {
                                InventoryActionUtil.useHand(Hand.MAIN_HAND);
                            }

                            this.hwState = Assist.HWState.SWAP_BACK;
                            this.hwActionStartTime = now;
                        }
                        break;
                    case SWAP_BACK:
                        if (now - this.hwActionStartTime >= 45 + this.hwRandom.nextInt(15)) {
                            this.resetHWState();
                        }
                }
            }
        }
    }

    private void checkHolyWorldBinds() {
        if (this.hwState == Assist.HWState.IDLE
                && mc.currentScreen == null
                && System.currentTimeMillis() - this.hwLastActionTime >= 250L) {
            Item selectedItem = null;
            if (this.hwExplosiveTrapBind.key != -1 && this.hwExplosiveTrapBind.isPressed()) {
                selectedItem = Items.PRISMARINE_SHARD;
            } else if (this.hwStanBind.key != -1 && this.hwStanBind.isPressed()) {
                selectedItem = Items.NETHER_STAR;
            } else if (this.hwExplosiveThingBind.key != -1
                    && this.hwExplosiveThingBind.isPressed()) {
                selectedItem = Items.FIRE_CHARGE;
            } else if (this.hwTrapBind.key != -1 && this.hwTrapBind.isPressed()) {
                selectedItem = Items.POPPED_CHORUS_FRUIT;
            } else if (this.hwSnowballBind.key != -1 && this.hwSnowballBind.isPressed()) {
                selectedItem = Items.SNOWBALL;
            } else if (this.windChargeBind.key != -1 && this.windChargeBind.isPressed()) {
                selectedItem = Items.WIND_CHARGE;
            }

            if (selectedItem != null) {
                this.hwLastActionTime = System.currentTimeMillis();
                if (mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(selectedItem))) {
                    return;
                }

                if (this.hwBypass.get()) {
                    MoveComponent.stopTicks = (int) Mathf.randomValue(1.0F, 2.0F);
                    MoveComponent.stop = true;
                }

                this.hwCurrentItem = selectedItem;
                this.hwOldHotbarSlot = mc.player.getInventory().getSelectedSlot();
                int hotbarSlot = this.findItemSlot(null, selectedItem, true);
                if (hotbarSlot != -1) {
                    if (hotbarSlot == this.hwOldHotbarSlot) {
                        this.hwTargetHotbarSlot = this.hwOldHotbarSlot;
                        this.hwState = Assist.HWState.USE;
                        this.hwActionStartTime = System.currentTimeMillis();
                    } else {
                        InventoryActionUtil.swapHotbarSlots(this.hwOldHotbarSlot, hotbarSlot);
                        this.hwTargetHotbarSlot = this.hwOldHotbarSlot;
                        this.hwRestoreSwappedSlot = true;
                        this.hwSwappedFromSlot = hotbarSlot;
                        this.hwState = Assist.HWState.USE;
                        this.hwActionStartTime = System.currentTimeMillis();
                    }
                } else {
                    int invSlot = this.findItemSlot(null, selectedItem, false);
                    if (invSlot == -1) {
                        if (this.hwBypass.get()) {
                            MoveComponent.stop = false;
                            MoveComponent.stopTicks = 0;
                        }

                        return;
                    }

                    this.hwTargetHotbarSlot = this.hwOldHotbarSlot;
                    this.hwSwappedFromSlot = invSlot;
                    if (mc.player
                            .getInventory()
                            .getStack(invSlot)
                            .contains(DataComponentTypes.BUNDLE_CONTENTS)) {
                        int fScreenSlot = invSlot < 9 ? 36 + invSlot : invSlot;
                        int fHotScreen = 36 + this.hwOldHotbarSlot;
                        mc.interactionManager.clickSlot(
                                0, fScreenSlot, 1, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(
                                0, fHotScreen, 0, SlotActionType.PICKUP, mc.player);
                        if (mc.player.currentScreenHandler != null
                                && !mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                            mc.interactionManager.clickSlot(
                                    0, fScreenSlot, 0, SlotActionType.PICKUP, mc.player);
                        }

                        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(0));
                        this.hwRestoreSwappedSlot = false;
                    } else {
                        this.hwRestoreSwappedSlot =
                                InventoryActionUtil.swapWithHotbar(invSlot, this.hwOldHotbarSlot);
                        if (!this.hwRestoreSwappedSlot) {
                            if (this.hwBypass.get()) {
                                MoveComponent.stop = false;
                                MoveComponent.stopTicks = 0;
                            }

                            this.resetHWState();
                            return;
                        }
                    }

                    this.hwState = Assist.HWState.USE;
                    this.hwActionStartTime = System.currentTimeMillis();
                }
            }
        }
    }

    private void resetHWState() {
        if (this.hwSwappedFromSlot != -1 && this.hwTargetHotbarSlot >= 0 && mc.player != null) {
            ItemStack originStack = mc.player.getInventory().getStack(this.hwSwappedFromSlot);
            if (originStack.contains(DataComponentTypes.BUNDLE_CONTENTS)) {
                int fScreenSlot =
                        this.hwSwappedFromSlot < 9
                                ? 36 + this.hwSwappedFromSlot
                                : this.hwSwappedFromSlot;
                int fHotScreen = 36 + this.hwTargetHotbarSlot;
                mc.interactionManager.clickSlot(0, fHotScreen, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(
                        0, fScreenSlot, 0, SlotActionType.PICKUP, mc.player);
                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(0));
            } else if (this.hwRestoreSwappedSlot) {
                if (this.hwSwappedFromSlot < 9) {
                    InventoryActionUtil.swapHotbarSlots(
                            this.hwTargetHotbarSlot, this.hwSwappedFromSlot);
                } else {
                    InventoryActionUtil.swapWithHotbar(
                            this.hwSwappedFromSlot, this.hwTargetHotbarSlot);
                }
            }
        }

        this.hwState = Assist.HWState.IDLE;
        this.hwCurrentItem = null;
        this.hwOldHotbarSlot = -1;
        this.hwTargetHotbarSlot = -1;
        this.hwSwappedFromSlot = -1;
        this.hwRestoreSwappedSlot = false;
        if (this.hwBypass.get()) {
            MoveComponent.stop = false;
            MoveComponent.stopTicks = 0;
        }
    }

    private int findItemSlot(String nameSubstring, Item fallbackItem, boolean inHotbar) {
        int start = inHotbar ? 0 : 9;
        int end = inHotbar ? 9 : 36;

        for (int i = start; i < end; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                if (nameSubstring != null) {
                    String displayName = normalizeName(stack.getName().getString());
                    String query = normalizeName(nameSubstring);
                    if (displayName.contains(query)
                            || displayName.contains(decodeMojibake(query))) {
                        return i;
                    }
                }

                if (fallbackItem != null && stack.isOf(fallbackItem)) {
                    return i;
                }
            }
        }

        if (!inHotbar && mc.player != null) {
            for (int ix = 0; ix < 36; ix++) {
                ItemStack stack = mc.player.getInventory().getStack(ix);
                if (stack.contains(DataComponentTypes.BUNDLE_CONTENTS)) {
                    BundleContentsComponent contents =
                            (BundleContentsComponent) stack.get(DataComponentTypes.BUNDLE_CONTENTS);
                    if (contents != null) {
                        for (int idx = 0; idx < contents.size(); idx++) {
                            ItemStack itemInBundle = contents.get(idx);
                            if (nameSubstring != null) {
                                String displayName =
                                        normalizeName(itemInBundle.getName().getString());
                                String query = normalizeName(nameSubstring);
                                if (displayName.contains(query)
                                        || displayName.contains(decodeMojibake(query))) {
                                    int screenSlot = ix < 9 ? 36 + ix : ix;
                                    mc.player.networkHandler.sendPacket(
                                            new BundleItemSelectedC2SPacket(screenSlot, idx));
                                    return ix;
                                }
                            }

                            if (fallbackItem != null && itemInBundle.isOf(fallbackItem)) {
                                int screenSlot = ix < 9 ? 36 + ix : ix;
                                mc.player.networkHandler.sendPacket(
                                        new BundleItemSelectedC2SPacket(screenSlot, idx));
                                return ix;
                            }
                        }
                    }
                }
            }
        }

        return -1;
    }

    public static String normalizeName(String value) {
        return value == null ? "" : value.replaceAll("§.", "").toLowerCase(Locale.ROOT);
    }

    public static String decodeMojibake(String value) {
        if (value != null && !value.isEmpty()) {
            try {
                byte[] bytes = value.getBytes(Charset.forName("windows-1251"));
                String decoded = new String(bytes, StandardCharsets.UTF_8);
                if (!decoded.isEmpty() && !decoded.contains("�")) {
                    return decoded;
                }
            } catch (Throwable var3) {
            }

            return value;
        } else {
            return "";
        }
    }

    private void resetTestState() {
        this.testQueue.clear();
        this.testActive = false;
        this.testWaitStillAction = null;
        this.testBypassTicks = 0;
        this.testBypassAction = null;
        this.testBypassWasSprinting = false;
        this.testUseCooldownTicks = 0;
        currentCustomPotionTarget = null;
        if (this.spookyWasPressed != null) {
            Arrays.fill(this.spookyWasPressed, false);
        }

        this.wasWind = false;
    }

    public boolean isPotion(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (stack.getItem() instanceof PotionItem) {
            return true;
        } else {
            return !stack.isOf(Items.SPLASH_POTION) && !stack.isOf(Items.LINGERING_POTION)
                    ? stack.contains(DataComponentTypes.POTION_CONTENTS)
                    : true;
        }
    }

    public int getPotionWheelSlotCount() {
        return MathHelper.clamp((int) Math.round(this.potionWheelSlots.get()), 3, 8);
    }

    public ItemStack getPotionStackForIndex(int index) {
        List<StringSetting> s = this.getPotionSlots();
        if (index >= 0 && index < s.size()) {
            String raw = s.get(index).get();
            return ItemStorageUtil.decode(raw);
        } else {
            return ItemStack.EMPTY;
        }
    }

    public void setPotionSlotString(int index, String value) {
        List<StringSetting> s = this.getPotionSlots();
        if (index >= 0 && index < s.size()) {
            s.get(index).set(value);

            try {
                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            } catch (Throwable var5) {
            }
        }
    }

    private List<StringSetting> getPotionSlots() {
        List<StringSetting> list = new ArrayList<>();
        list.add(this.pSlot1);
        list.add(this.pSlot2);
        list.add(this.pSlot3);
        list.add(this.pSlot4);
        list.add(this.pSlot5);
        list.add(this.pSlot6);
        list.add(this.pSlot7);
        list.add(this.pSlot8);
        return list;
    }

    public void testExecutePotion(ItemStack st) {
        if (st != null && !st.isEmpty()) {
            currentCustomPotionTarget = st.copy();

            for (Assist.Action act : Assist.Action.values()) {
                if (act != Assist.Action.FIREWORK
                        && act != Assist.Action.CUSTOM_POTION
                        && this.matchesAction(st, act)) {
                    if ((this.mode.is("Funtime") || this.mode.is("Funsky"))) {
                        this.triggerFtAction(act);
                    } else if (this.testQueue.isEmpty() || this.testQueue.peekLast() != act) {
                        this.testQueue.addLast(act);
                    }

                    return;
                }
            }

            if ((this.mode.is("Funtime") || this.mode.is("Funsky"))) {
                this.triggerFtAction(Assist.Action.CUSTOM_POTION);
            } else if (this.testQueue.isEmpty()
                    || this.testQueue.peekLast() != Assist.Action.CUSTOM_POTION) {
                this.testQueue.addLast(Assist.Action.CUSTOM_POTION);
            }
        }
    }

    private void checkBinds() {
        if (this.potionUsageMode.is("Колесо")
                && mc.currentScreen instanceof WheelScreen ws
                && ws.isOwner(this)) {
            boolean isHeld = this.potionWheelBind.key != -1 && this.potionWheelBind.isPressed();
            if (!isHeld) {
                ws.releaseAndSwap();
            }
        }

        if (this.potionUsageMode.is("Колесо")) {
            boolean wheelPressed =
                    this.potionWheelBind.key != -1 && this.potionWheelBind.isPressed();
            if (wheelPressed && !this.wasPotionWheelPressed) {
                if (mc.currentScreen == null) {
                    WheelScreen wsx =
                            new WheelScreen(
                                    this,
                                    this::getPotionWheelSlotCount,
                                    this::getPotionStackForIndex,
                                    idx -> {
                                        ItemStack stx = this.getPotionStackForIndex(idx);
                                        if (!stx.isEmpty()) {
                                            this.testExecutePotion(stx);
                                        }
                                    },
                                    this::setPotionSlotString,
                                    idx -> this.setPotionSlotString(idx, "minecraft:air"));
                    wsx.setPickFilter(this::isPotion);
                    mc.setScreen(wsx);
                } else if (mc.currentScreen instanceof WheelScreen wsx && wsx.isOwner(this)) {
                    mc.setScreen(null);
                }
            }

            this.wasPotionWheelPressed = wheelPressed;
        }

        if (mc.currentScreen == null) {
            for (int i = 0; i < this.actionBinds.length; i++) {
                BindSettings b = this.actionBinds[i];
                boolean pressed = b.key != -1 && b.isPressed();
                if (pressed && !this.spookyWasPressed[i]) {
                    Assist.Action a = this.actionMap[i];
                    if ((this.mode.is("Funtime") || this.mode.is("Funsky"))) {
                        this.triggerFtAction(a);
                    } else if (this.testQueue.isEmpty() || this.testQueue.peekLast() != a) {
                        this.testQueue.addLast(a);
                    }
                }

                this.spookyWasPressed[i] = pressed;
            }

            for (Entry<String, Integer> entry : CUSTOM_POTION_BINDS.entrySet()) {
                int key = entry.getValue();
                if (key != -1) {
                    boolean pressed = isKeyOrMousePressed(key);
                    String name = entry.getKey();
                    boolean wasPressed = this.customPotionWasPressed.getOrDefault(name, false);
                    if (pressed && !wasPressed) {
                        ItemStack st = PotionMenuScreen.getPotionStackByName(name);
                        if (st != null && !st.isEmpty()) {
                            this.testExecutePotion(st);
                        }
                    }

                    this.customPotionWasPressed.put(name, pressed);
                }
            }
        }
    }

    public static boolean isKeyOrMousePressed(int key) {
        if (key == -1) {
            return false;
        } else if (mc == null || mc.getWindow() == null) {
            return false;
        } else if (key <= -100) {
            int btn = -key - 100;
            return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), btn) == 1;
        } else {
            return InputUtil.isKeyPressed(mc.getWindow(), key);
        }
    }

    private void msg(String s) {
        ChatUtil.addText(s);
    }

    private void setTestActive(boolean b) {
        this.testActive = b;
        MoveComponent.stop = b;
    }

    private void runInv(Runnable r) {
        r.run();
    }

    private void testTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            this.testWaitStillAction = null;
            this.testBypassTicks = 0;
            this.testBypassAction = null;
        } else if (mc.currentScreen != null) {
            this.testWaitStillAction = null;
        } else {
            if (this.testUseCooldownTicks > 0) {
                this.testUseCooldownTicks--;
            }

            if (this.testBypassTicks > 0) {
                this.testBypassTicks--;
                if (this.testBypassTicks == 1) {
                    Assist.Action act = this.testBypassAction;
                    this.testBypassAction = null;
                    this.setTestActive(false);
                    if (act != null) {
                        this.testExecuteUse(act);
                    }
                } else if (this.testBypassTicks == 0) {
                    currentCustomPotionTarget = null;
                    if (this.testBypassWasSprinting) {
                        try {
                            mc.player.networkHandler.sendPacket(
                                    new PlayerInputC2SPacket(mc.player.input.playerInput));
                        } catch (Throwable var4) {
                        }

                        this.testBypassWasSprinting = false;
                    }

                    SUPPRESS_VANILLA_USE = false;
                    this.setTestActive(false);
                    this.testUseCooldownTicks = 3;
                } else {
                    this.setTestActive(true);
                    SUPPRESS_VANILLA_USE = true;
                }
            } else if (this.testWaitStillAction != null) {
                this.setTestActive(true);
                SUPPRESS_VANILLA_USE = true;
                boolean still = mc.player.getVelocity().horizontalLengthSquared() < 0.02;
                boolean timedOut = System.currentTimeMillis() >= this.testWaitStillDeadline;
                if (still || timedOut) {
                    Assist.Action a = this.testWaitStillAction;
                    this.testWaitStillAction = null;
                    this.beginBypass(a);
                }
            } else if (this.testUseCooldownTicks <= 0) {
                Assist.Action next = this.testQueue.peekFirst();
                if (next == null) {
                    if (GrimBypass.ACTIVE) {
                        GrimBypass.ACTIVE = false;
                        GrimBypass.reset();
                    }

                    if (this.testActive) {
                        this.setTestActive(false);
                        SUPPRESS_VANILLA_USE = false;
                    }
                } else {
                    this.testQueue.pollFirst();
                    if (this.testNeedsStill(next)
                            && mc.player.getVelocity().horizontalLengthSquared() >= 0.02) {
                        this.testWaitStillAction = next;
                        this.testWaitStillDeadline = System.currentTimeMillis() + 110L;
                    } else {
                        this.beginBypass(next);
                    }
                }
            }
        }
    }

    private void beginBypass(Assist.Action act) {
        this.testBypassWasSprinting = false;
        if (mc.player != null && mc.player.isSprinting()) {
            try {
                mc.player.networkHandler.sendPacket(
                        new PlayerInputC2SPacket(
                                new PlayerInput(false, false, false, false, false, false, false)));
                mc.player.setSprinting(false);
                mc.player.networkHandler.sendPacket(
                        new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                mc.options.sprintKey.setPressed(false);
                this.testBypassWasSprinting = true;
            } catch (Throwable var3) {
            }
        }

        this.setTestActive(true);
        SUPPRESS_VANILLA_USE = true;
        this.testBypassAction = act;
        this.testBypassTicks = 2;
    }

    private boolean testNeedsStill(Assist.Action act) {
        return act == Assist.Action.PLAST;
    }

    private boolean testIsWindCharge(Assist.Action act) {
        return act == Assist.Action.WIND_CHARGE;
    }

    public void startWindJump() {
        this.windChargeThrowTime = System.currentTimeMillis();
        windJumpActive = true;
    }

    @EventInit
    public void onInput(EventInput event) {
        if (this.enable && windJumpActive) {
            long elapsed = System.currentTimeMillis() - this.windChargeThrowTime;
            if (elapsed >= 40L && elapsed <= 120L) {
                event.setJump(true);
            }
        }
    }

    private void handleWindJump() {
        if (windJumpActive && mc.player != null && mc.options != null) {
            long elapsed = System.currentTimeMillis() - this.windChargeThrowTime;
            if (elapsed >= 40L && elapsed <= 120L) {
                mc.options.jumpKey.setPressed(true);
                mc.player.setJumping(true);
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }

                this.windJumpKeyHeld = true;
            } else if (elapsed > 120L) {
                if (this.windJumpKeyHeld) {
                    boolean physicalPressed = false;
                    if (mc.getWindow() != null) {
                        long handle = mc.getWindow().getHandle();
                        physicalPressed = GLFW.glfwGetKey(handle, 32) == 1;
                    }

                    mc.options.jumpKey.setPressed(physicalPressed);
                    mc.player.setJumping(physicalPressed);
                    this.windJumpKeyHeld = false;
                }

                windJumpActive = false;
            }
        }
    }

    private void testUseHand(Hand hand, boolean isDown, boolean isWindCharge) {
        if (mc.player != null && mc.interactionManager != null && mc.world != null) {
            if (isWindCharge) {
                float yaw = mc.player.getYaw();
                float pitch = 90.0F;
                if (mc.player.networkHandler != null) {
                    double x = mc.player.getX();
                    double y = mc.player.getY();
                    double z = mc.player.getZ();
                    boolean onGround = mc.player.isOnGround();
                    boolean horiz = mc.player.horizontalCollision;
                    mc.player.networkHandler.sendPacket(
                            new Full(x, y, z, yaw, pitch, onGround, horiz));
                }

                mc.interactionManager.sendSequencedPacket(
                        mc.world,
                        sequence -> new PlayerInteractItemC2SPacket(hand, sequence, yaw, pitch));
                if (true) {
                    mc.player.swingHand(hand);
                }

                MaceHelper.onWindChargeUsed();
                this.startWindJump();
            } else if (isDown) {
                float yawx = mc.player.getYaw();
                if (mc.player.networkHandler != null) {
                    double x = mc.player.getX();
                    double y = mc.player.getY();
                    double z = mc.player.getZ();
                    boolean onGround = mc.player.isOnGround();
                    boolean horiz = mc.player.horizontalCollision;
                    mc.player.networkHandler.sendPacket(
                            new Full(x, y, z, yawx, 90.0F, onGround, horiz));
                }

                mc.interactionManager.sendSequencedPacket(
                        mc.world,
                        sequence -> new PlayerInteractItemC2SPacket(hand, sequence, yawx, 90.0F));
                if (true) {
                    mc.player.swingHand(hand);
                }
            } else {
                mc.interactionManager.interactItem(mc.player, hand);
                if (true) {
                    mc.player.swingHand(hand);
                }
            }
        }
    }

    public boolean useFirework(boolean stopSprint) {
        if (mc.player != null
                && mc.world != null
                && mc.interactionManager != null
                && mc.getNetworkHandler() != null) {
            if (stopSprint && mc.player.isSprinting()) {
                try {
                    mc.player.networkHandler.sendPacket(
                            new PlayerInputC2SPacket(
                                    new PlayerInput(
                                            false, false, false, false, false, false, false)));
                    mc.player.setSprinting(false);
                    mc.player.networkHandler.sendPacket(
                            new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
                    mc.options.sprintKey.setPressed(false);
                } catch (Throwable var3) {
                }
            }

            return this.testExecuteUse(Assist.Action.FIREWORK, false);
        } else {
            return false;
        }
    }

    private boolean testExecuteUse(Assist.Action act) {
        return this.testExecuteUse(act, true);
    }

    private boolean testExecuteUse(Assist.Action act, boolean announce) {
        if (mc.player != null
                && mc.interactionManager != null
                && mc.world != null
                && mc.player.networkHandler != null) {
            boolean isUsingItem = mc.player.isUsingItem();
            boolean down = this.isActionRequiringPitchDown(act);
            boolean windCharge = this.testIsWindCharge(act);
            if (this.matchesAction(mc.player.getMainHandStack(), act)) {
                if (this.testCheckCooldown(mc.player.getMainHandStack(), act, announce)) {
                    return false;
                } else {
                    if (!isUsingItem) {
                        this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                    }

                    if (announce) {
                        this.msg(act.successText);
                    }

                    return true;
                }
            } else {
                int oldSlot = mc.player.getInventory().getSelectedSlot();
                if (this.matchesAction(mc.player.getOffHandStack(), act)) {
                    if (this.testCheckCooldown(mc.player.getOffHandStack(), act, announce)) {
                        return false;
                    } else {
                        this.runInv(
                                () -> {
                                    mc.interactionManager.clickSlot(
                                            0, 45, oldSlot, SlotActionType.SWAP, mc.player);
                                    this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                                    mc.interactionManager.clickSlot(
                                            0, 45, oldSlot, SlotActionType.SWAP, mc.player);
                                    mc.player.networkHandler.sendPacket(
                                            new CloseHandledScreenC2SPacket(0));
                                });
                        if (announce) {
                            this.msg(act.successText);
                        }

                        return true;
                    }
                } else {
                    int hotbarInv = this.findFirstNonCooldownSlot(act, 0, 8);
                    int invSlot = this.findFirstNonCooldownSlot(act, 9, 35);
                    int bundleSlot = -1;
                    int bundleItemIndex = -1;
                    if (hotbarInv == -1 && invSlot == -1) {
                        for (int i = 0; i < 36; i++) {
                            ItemStack stack = mc.player.getInventory().getStack(i);
                            if (stack.contains(DataComponentTypes.BUNDLE_CONTENTS)) {
                                BundleContentsComponent contents =
                                        (BundleContentsComponent)
                                                stack.get(DataComponentTypes.BUNDLE_CONTENTS);
                                if (contents != null) {
                                    for (int idx = 0; idx < contents.size(); idx++) {
                                        ItemStack itemInBundle = contents.get(idx);
                                        if (this.matchesAction(itemInBundle, act)
                                                && !mc.player
                                                        .getItemCooldownManager()
                                                        .isCoolingDown(itemInBundle)) {
                                            bundleSlot = i;
                                            bundleItemIndex = idx;
                                            break;
                                        }
                                    }
                                }
                            }

                            if (bundleSlot != -1) {
                                break;
                            }
                        }
                    }

                    if (hotbarInv == -1 && invSlot == -1 && bundleSlot == -1) {
                        int anySlot = this.findMatchingSlot(act, 0, 35);
                        if (anySlot != -1) {
                            this.testCheckCooldown(
                                    mc.player.getInventory().getStack(anySlot), act, announce);
                        } else if (announce) {
                            this.msg(act.failText);
                        }

                        return false;
                    } else if (bundleSlot != -1) {
                        int fScreenSlot = bundleSlot < 9 ? 36 + bundleSlot : bundleSlot;
                        int fIndex = bundleItemIndex;
                        this.runInv(
                                () -> {
                                    int emptySlot = this.findEmptySlot();
                                    if (emptySlot != -1) {
                                        int emptyScreenSlot =
                                                emptySlot < 9 ? 36 + emptySlot : emptySlot;
                                        mc.player.networkHandler.sendPacket(
                                                new BundleItemSelectedC2SPacket(
                                                        fScreenSlot, fIndex));
                                        mc.interactionManager.clickSlot(
                                                0,
                                                fScreenSlot,
                                                1,
                                                SlotActionType.PICKUP,
                                                mc.player);
                                        mc.interactionManager.clickSlot(
                                                0,
                                                emptyScreenSlot,
                                                0,
                                                SlotActionType.PICKUP,
                                                mc.player);
                                        mc.interactionManager.clickSlot(
                                                0,
                                                emptyScreenSlot,
                                                oldSlot,
                                                SlotActionType.SWAP,
                                                mc.player);
                                        this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                                        mc.interactionManager.clickSlot(
                                                0,
                                                emptyScreenSlot,
                                                oldSlot,
                                                SlotActionType.SWAP,
                                                mc.player);
                                        if (mc.player.currentScreenHandler != null
                                                && !mc.player
                                                        .currentScreenHandler
                                                        .getSlot(emptyScreenSlot)
                                                        .getStack()
                                                        .isEmpty()) {
                                            mc.interactionManager.clickSlot(
                                                    0,
                                                    emptyScreenSlot,
                                                    0,
                                                    SlotActionType.PICKUP,
                                                    mc.player);
                                            mc.interactionManager.clickSlot(
                                                    0,
                                                    fScreenSlot,
                                                    0,
                                                    SlotActionType.PICKUP,
                                                    mc.player);
                                        }

                                        if (mc.player.currentScreenHandler != null
                                                && !mc.player
                                                        .currentScreenHandler
                                                        .getCursorStack()
                                                        .isEmpty()) {
                                            mc.interactionManager.clickSlot(
                                                    0,
                                                    emptyScreenSlot,
                                                    0,
                                                    SlotActionType.PICKUP,
                                                    mc.player);
                                        }
                                    } else {
                                        boolean mainHandWasEmpty =
                                                mc.player.getMainHandStack().isEmpty();
                                        mc.player.networkHandler.sendPacket(
                                                new BundleItemSelectedC2SPacket(
                                                        fScreenSlot, fIndex));
                                        mc.interactionManager.clickSlot(
                                                0,
                                                fScreenSlot,
                                                1,
                                                SlotActionType.PICKUP,
                                                mc.player);
                                        mc.interactionManager.clickSlot(
                                                0,
                                                36 + oldSlot,
                                                0,
                                                SlotActionType.PICKUP,
                                                mc.player);
                                        this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                                        if (!mainHandWasEmpty) {
                                            mc.interactionManager.clickSlot(
                                                    0,
                                                    36 + oldSlot,
                                                    0,
                                                    SlotActionType.PICKUP,
                                                    mc.player);
                                            if (mc.player.currentScreenHandler != null
                                                    && !mc.player
                                                            .currentScreenHandler
                                                            .getCursorStack()
                                                            .isEmpty()) {
                                                mc.interactionManager.clickSlot(
                                                        0,
                                                        fScreenSlot,
                                                        0,
                                                        SlotActionType.PICKUP,
                                                        mc.player);
                                            }
                                        } else if (mc.player.currentScreenHandler != null
                                                && !mc.player
                                                        .currentScreenHandler
                                                        .getSlot(36 + oldSlot)
                                                        .getStack()
                                                        .isEmpty()) {
                                            mc.interactionManager.clickSlot(
                                                    0,
                                                    36 + oldSlot,
                                                    0,
                                                    SlotActionType.PICKUP,
                                                    mc.player);
                                            mc.interactionManager.clickSlot(
                                                    0,
                                                    fScreenSlot,
                                                    0,
                                                    SlotActionType.PICKUP,
                                                    mc.player);
                                        }
                                    }

                                    mc.player.networkHandler.sendPacket(
                                            new CloseHandledScreenC2SPacket(0));
                                });
                        this.testUseCooldownTicks = 8;
                        if (announce) {
                            this.msg(act.successText);
                        }

                        return true;
                    } else if (isUsingItem) {
                        if (hotbarInv != -1) {
                            mc.player.getInventory().setSelectedSlot(hotbarInv);
                            if (mc.player.networkHandler != null) {
                                mc.player.networkHandler.sendPacket(
                                        new UpdateSelectedSlotC2SPacket(hotbarInv));
                            }

                            this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                            if (mc.player.networkHandler != null) {
                                mc.player.networkHandler.sendPacket(
                                        new UpdateSelectedSlotC2SPacket(oldSlot));
                            }

                            mc.player.getInventory().setSelectedSlot(oldSlot);
                            if (announce) {
                                this.msg(act.successText);
                            }

                            return true;
                        } else {
                            this.runInv(
                                    () -> {
                                        mc.interactionManager.clickSlot(
                                                0,
                                                invSlot,
                                                oldSlot,
                                                SlotActionType.SWAP,
                                                mc.player);
                                        this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                                        mc.interactionManager.clickSlot(
                                                0,
                                                invSlot,
                                                oldSlot,
                                                SlotActionType.SWAP,
                                                mc.player);
                                        mc.player.networkHandler.sendPacket(
                                                new CloseHandledScreenC2SPacket(0));
                                    });
                            if (announce) {
                                this.msg(act.successText);
                            }

                            return true;
                        }
                    } else if (hotbarInv != -1) {
                        mc.player.getInventory().setSelectedSlot(hotbarInv);
                        if (mc.player.networkHandler != null) {
                            mc.player.networkHandler.sendPacket(
                                    new UpdateSelectedSlotC2SPacket(hotbarInv));
                        }

                        this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                        if (mc.player.networkHandler != null) {
                            mc.player.networkHandler.sendPacket(
                                    new UpdateSelectedSlotC2SPacket(oldSlot));
                        }

                        mc.player.getInventory().setSelectedSlot(oldSlot);
                        if (announce) {
                            this.msg(act.successText);
                        }

                        return true;
                    } else {
                        int freeHotbar = this.findFreeHotbarSlot(oldSlot);
                        if (freeHotbar != oldSlot) {
                            this.runInv(
                                    () -> {
                                        mc.interactionManager.clickSlot(
                                                0,
                                                invSlot,
                                                freeHotbar,
                                                SlotActionType.SWAP,
                                                mc.player);
                                        mc.player.getInventory().setSelectedSlot(freeHotbar);
                                        if (mc.player.networkHandler != null) {
                                            mc.player.networkHandler.sendPacket(
                                                    new UpdateSelectedSlotC2SPacket(freeHotbar));
                                        }

                                        this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                                        if (mc.player.networkHandler != null) {
                                            mc.player.networkHandler.sendPacket(
                                                    new UpdateSelectedSlotC2SPacket(oldSlot));
                                        }

                                        mc.player.getInventory().setSelectedSlot(oldSlot);
                                        mc.interactionManager.clickSlot(
                                                0,
                                                invSlot,
                                                freeHotbar,
                                                SlotActionType.SWAP,
                                                mc.player);
                                        mc.player.networkHandler.sendPacket(
                                                new CloseHandledScreenC2SPacket(0));
                                    });
                        } else {
                            this.runInv(
                                    () -> {
                                        mc.interactionManager.clickSlot(
                                                0,
                                                invSlot,
                                                oldSlot,
                                                SlotActionType.SWAP,
                                                mc.player);
                                        this.testUseHand(Hand.MAIN_HAND, down, windCharge);
                                        mc.interactionManager.clickSlot(
                                                0,
                                                invSlot,
                                                oldSlot,
                                                SlotActionType.SWAP,
                                                mc.player);
                                        mc.player.networkHandler.sendPacket(
                                                new CloseHandledScreenC2SPacket(0));
                                    });
                        }

                        if (announce) {
                            this.msg(act.successText);
                        }

                        return true;
                    }
                }
            }
        } else {
            return false;
        }
    }

    private boolean testCheckCooldown(ItemStack stack, Assist.Action act, boolean verbose) {
        if (stack != null && !stack.isEmpty()) {
            if (mc.player.getItemCooldownManager().isCoolingDown(stack)) {
                if (verbose) {
                    this.msg("У предмета " + act.cooldownName + " есть кд");
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private int findEmptySlot() {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 36; i++) {
                if (mc.player.getInventory().getStack(i).isEmpty()) {
                    return i;
                }
            }

            return -1;
        }
    }

    private int findFirstNonCooldownSlot(Assist.Action act, int start, int end) {
        for (int i = start; i <= end; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (this.matchesAction(stack, act)
                    && !mc.player.getItemCooldownManager().isCoolingDown(stack)) {
                return i;
            }
        }

        return -1;
    }

    private int findMatchingSlot(Assist.Action action, int start, int end) {
        for (int slot = start; slot <= end; slot++) {
            if (this.matchesAction(mc.player.getInventory().getStack(slot), action)) {
                return slot;
            }
        }

        return -1;
    }

    public boolean matchesAction(ItemStack var1, Assist.Action var2) {
        if (var1 == null || var1.isEmpty()) {
            return false;
        } else if (var2 != Assist.Action.CUSTOM_POTION) {
            boolean isPotionAction = var2.item == Items.SPLASH_POTION;
            if (isPotionAction) {
                if (var1.getItem() != Items.SPLASH_POTION
                        && var1.getItem() != Items.LINGERING_POTION) {
                    return false;
                }
            } else if (var1.getItem() != var2.item) {
                return false;
            }

            if (var2 == Assist.Action.WIND_CHARGE || var2 == Assist.Action.FIREWORK) {
                return true;
            } else if (var2.effects != null
                    && !var2.effects.isEmpty()
                    && this.matchesPotionEffects(var1, var2.effects)) {
                return true;
            } else {
                String name =
                        normalizeName(var1.getName().getString())
                                .toLowerCase(Locale.ROOT)
                                .replace(" ", "");
                String decoded = decodeMojibake(name).replace(" ", "");
                String query = normalizeName(var2.query).toLowerCase(Locale.ROOT).replace(" ", "");
                if (query.isEmpty() || !name.contains(query) && !decoded.contains(query)) {
                    switch (var2) {
                        case DISORIENTATION:
                            return name.contains("дез") || decoded.contains("дез");
                        case TRAP:
                            return name.contains("трап") || decoded.contains("трап");
                        case PLAST:
                            return name.contains("пласт") || decoded.contains("пласт");
                        case DUST:
                            return name.contains("явн")
                                    || name.contains("пыл")
                                    || decoded.contains("явн")
                                    || decoded.contains("пыл");
                        case FREEZE_SNOW:
                            return name.contains("снеж")
                                    || name.contains("замороз")
                                    || name.contains("снег")
                                    || decoded.contains("снеж")
                                    || decoded.contains("замороз")
                                    || decoded.contains("снег");
                        case AURA:
                            return name.contains("божь")
                                    || name.contains("аур")
                                    || decoded.contains("божь")
                                    || decoded.contains("аур");
                        case FIRE_TORNADO:
                            return name.contains("смерч")
                                    || name.contains("огнен")
                                    || decoded.contains("смерч")
                                    || decoded.contains("огнен");
                        case HLOPUSHKA:
                            return name.contains("хлопуш")
                                    || name.contains("вспышк")
                                    || decoded.contains("хлопуш")
                                    || decoded.contains("вспышк");
                        case HOLY_WATER:
                            return name.contains("свят")
                                    || name.contains("медик")
                                    || decoded.contains("свят")
                                    || decoded.contains("медик");
                        case GNEV:
                            return name.contains("гнев")
                                    || name.contains("киллер")
                                    || decoded.contains("гнев")
                                    || decoded.contains("киллер");
                        case PALADIN:
                            return name.contains("палладин")
                                    || name.contains("победител")
                                    || decoded.contains("палладин")
                                    || decoded.contains("победител");
                        case ASSASSIN:
                            return name.contains("ассасин")
                                    || name.contains("агент")
                                    || name.contains("мочафлеша")
                                    || name.contains("флеш")
                                    || decoded.contains("ассасин")
                                    || decoded.contains("агент")
                                    || decoded.contains("мочафлеша")
                                    || decoded.contains("флеш");
                        case RADIATION:
                            return name.contains("радиац")
                                    || name.contains("серная")
                                    || name.contains("кислот")
                                    || decoded.contains("радиац")
                                    || decoded.contains("серная")
                                    || decoded.contains("кислот");
                        case SNOTVORNOE:
                            return name.contains("снотворн")
                                    || name.contains("отрыжк")
                                    || decoded.contains("снотворн")
                                    || decoded.contains("отрыжк");
                        default:
                            return false;
                    }
                } else {
                    return true;
                }
            }
        } else if (!this.isPotion(var1)) {
            return false;
        } else if (currentCustomPotionTarget != null && !currentCustomPotionTarget.isEmpty()) {
            if (var1.getItem() != currentCustomPotionTarget.getItem()) {
                return false;
            } else {
                String name1 =
                        normalizeName(var1.getName().getString())
                                .toLowerCase(Locale.ROOT)
                                .replace(" ", "");
                String name2 =
                        normalizeName(currentCustomPotionTarget.getName().getString())
                                .toLowerCase(Locale.ROOT)
                                .replace(" ", "");
                return !name1.isEmpty() && !name2.isEmpty()
                        ? name1.equals(name2) || name1.contains(name2) || name2.contains(name1)
                        : ItemStack.areItemsAndComponentsEqual(var1, currentCustomPotionTarget);
            }
        } else {
            return true;
        }
    }

    private Map<RegistryEntry<StatusEffect>, Integer> getPotionEffects(ItemStack stack) {
        Map<RegistryEntry<StatusEffect>, Integer> effects = new HashMap<>();
        if (stack != null && !stack.isEmpty()) {
            PotionContentsComponent potionContents =
                    (PotionContentsComponent) stack.get(DataComponentTypes.POTION_CONTENTS);
            if (potionContents == null) {
                return effects;
            } else {
                for (StatusEffectInstance effect : potionContents.customEffects()) {
                    effects.put(effect.getEffectType(), effect.getAmplifier());
                }

                return effects;
            }
        } else {
            return effects;
        }
    }

    private boolean matchesPotionEffects(
            ItemStack stack, List<Assist.EffectRequirement> requirements) {
        if (requirements != null && !requirements.isEmpty()) {
            if (stack.getItem() != Items.SPLASH_POTION
                    && stack.getItem() != Items.LINGERING_POTION) {
                return false;
            } else {
                Map<RegistryEntry<StatusEffect>, Integer> effects = this.getPotionEffects(stack);
                if (effects.isEmpty()) {
                    return false;
                } else {
                    int matchCount = 0;

                    for (Assist.EffectRequirement req : requirements) {
                        Integer amplifier = effects.get(req.effect);
                        if (amplifier != null && amplifier >= req.minAmplifier) {
                            matchCount++;
                        }
                    }

                    return matchCount >= Math.min(2, requirements.size());
                }
            }
        } else {
            return false;
        }
    }

    private boolean throwWindChargeDown(boolean swing) {
        if (mc.world == null || mc.player == null || mc.interactionManager == null) {
            return false;
        } else if (mc.player.networkHandler == null) {
            return false;
        } else {
            boolean isOffhand = mc.player.getOffHandStack().getItem() == Items.WIND_CHARGE;
            if (!isOffhand && this.findHotbarWindCharge() == -1) {
                int invSlot = -1;

                for (int i = 9; i < 36; i++) {
                    if (mc.player.getInventory().getStack(i).getItem() == Items.WIND_CHARGE) {
                        invSlot = i;
                        break;
                    }
                }

                if (invSlot == -1) {
                    return false;
                } else {
                    int oldSlot = mc.player.getInventory().getSelectedSlot();
                    int tempSlot = this.findFreeHotbarSlot(oldSlot);
                    mc.interactionManager.clickSlot(
                            0, invSlot, tempSlot, SlotActionType.SWAP, mc.player);
                    mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(0));
                    mc.player.getInventory().setSelectedSlot(tempSlot);
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(tempSlot));
                    this.sendInteract(Hand.MAIN_HAND, swing);
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
                    mc.player.getInventory().setSelectedSlot(oldSlot);
                    mc.interactionManager.clickSlot(
                            0, invSlot, tempSlot, SlotActionType.SWAP, mc.player);
                    mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(0));
                    MaceHelper.onWindChargeUsed();
                    return true;
                }
            } else {
                int hotbarSlot = isOffhand ? -1 : this.findHotbarWindCharge();
                int oldSlot = mc.player.getInventory().getSelectedSlot();
                if (!isOffhand && oldSlot != hotbarSlot) {
                    mc.player.getInventory().setSelectedSlot(hotbarSlot);
                    mc.player.networkHandler.sendPacket(
                            new UpdateSelectedSlotC2SPacket(hotbarSlot));
                }

                Hand hand = isOffhand ? Hand.OFF_HAND : Hand.MAIN_HAND;
                this.sendInteract(hand, swing);
                if (!isOffhand && oldSlot != hotbarSlot) {
                    mc.player.getInventory().setSelectedSlot(oldSlot);
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
                }

                MaceHelper.onWindChargeUsed();
                return true;
            }
        }
    }

    private void sendInteract(Hand hand, boolean swing) {
        mc.interactionManager.interactItem(mc.player, hand);
        if (swing) {
            mc.player.swingHand(hand);
        }
    }

    private int findHotbarWindCharge() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.WIND_CHARGE) {
                return i;
            }
        }

        return -1;
    }

    private int findFreeHotbarSlot(int selected) {
        for (int i = 0; i < 9; i++) {
            if (i != selected && mc.player.getInventory().getStack(i).isEmpty()) {
                return i;
            }
        }

        return selected;
    }

    public List<Assist.HudBoundItem> getHudBoundItems() {
        List<Assist.HudBoundItem> out = new ArrayList<>();
        if (mc.player != null && (this.mode.is("SpookyTime") || (this.mode.is("Funtime") || this.mode.is("Funsky")))) {
            for (int i = 0; i < this.actionBinds.length; i++) {
                BindSettings b = this.actionBinds[i];
                if (b.key != -1) {
                    Assist.Action a = this.actionMap[i];
                    int slot = this.findMatchingSlot(a, 0, 35);
                    if (slot != -1) {
                        ItemStack stack = mc.player.getInventory().getStack(slot);
                        if (!stack.isEmpty()) {
                            int count = this.countMatching(a);
                            if (count != 0) {
                                out.add(new Assist.HudBoundItem(stack.copy(), b.label(), count));
                            }
                        }
                    }
                }
            }

            this.addSimpleHudBind(out, this.windChargeKey, Items.WIND_CHARGE);
            return out;
        } else {
            return out;
        }
    }

    private int countMatching(Assist.Action a) {
        int count = 0;
        int size = mc.player.getInventory().size();

        for (int i = 0; i < size; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (this.matchesAction(s, a)) {
                count += s.getCount();
            }
        }

        return count;
    }

    private void addSimpleHudBind(List<Assist.HudBoundItem> out, BindSettings bind, Item item) {
        if (bind.key != -1 && mc.player != null) {
            ItemStack found = ItemStack.EMPTY;
            int count = 0;
            int size = mc.player.getInventory().size();

            for (int i = 0; i < size; i++) {
                ItemStack s = mc.player.getInventory().getStack(i);
                if (s.getItem() == item) {
                    if (found.isEmpty()) {
                        found = s;
                    }

                    count += s.getCount();
                }
            }

            if (count != 0 && !found.isEmpty()) {
                out.add(new Assist.HudBoundItem(found.copy(), bind.label(), count));
            }
        }
    }

    @Override
    public void onDisable() {
        this.stopChorus();
        this.ftActionQueue.clear();
        this.resetFtState();
        MoveComponent.stop = false;
        MoveComponent.stopTicks = 0;
        if (this.hwState != Assist.HWState.IDLE && this.hwBypass.get()) {
            MoveComponent.stop = false;
            MoveComponent.stopTicks = 0;
        }

        this.resetHWState();
        this.resetTestState();
        GrimBypass.ACTIVE = false;
        GrimBypass.reset();
        SUPPRESS_VANILLA_USE = false;
        if (this.windJumpKeyHeld && mc.options != null) {
            boolean physicalPressed = false;
            if (mc.getWindow() != null) {
                long handle = mc.getWindow().getHandle();
                physicalPressed = GLFW.glfwGetKey(handle, 32) == 1;
            }

            mc.options.jumpKey.setPressed(physicalPressed);
            this.windJumpKeyHeld = false;
        }

        windJumpActive = false;
        super.onDisable();
    }

    public static enum Action {
        DISORIENTATION(
                "дезориентация",
                "дезориентации",
                Items.ENDER_EYE,
                "Использовал дезориентацию!",
                "Дезориентация не найдена!"),
        TRAP(
                "трапка",
                "трапки",
                Items.NETHERITE_SCRAP,
                "Использовал трапку!",
                "Трапка не найдена!"),
        PLAST("пласт", "пласта", Items.DRIED_KELP, "Использовал пласт!", "Пласт не найден!"),
        DUST("явная пыль", "пыли", Items.SUGAR, "Использовал пыль!", "Пыль не найдена!"),
        FREEZE_SNOW("заморозка", "снега", Items.SNOWBALL, "Использовал снег!", "Снег не найден!"),
        AURA("божья", "ауры", Items.PHANTOM_MEMBRANE, "Использовал ауру!", "Аура не найдена!"),
        FIRE_TORNADO(
                "огненный",
                "смерча",
                Items.FIRE_CHARGE,
                "Использовал огненный смерч!",
                "Огненный смерч не найден!"),
        HLOPUSHKA(
                "хлопушка",
                "хлопушки",
                Items.SPLASH_POTION,
                "Использовал хлопушку!",
                "Хлопушка не найдена!",
                List.of(
                        new Assist.EffectRequirement(StatusEffects.SLOWNESS, 9),
                        new Assist.EffectRequirement(StatusEffects.SPEED, 4),
                        new Assist.EffectRequirement(StatusEffects.BLINDNESS, 9),
                        new Assist.EffectRequirement(StatusEffects.GLOWING, 0))),
        HOLY_WATER(
                "святая вода",
                "святой воды",
                Items.SPLASH_POTION,
                "Использовал святую воду!",
                "Святая вода не найдена!",
                List.of(
                        new Assist.EffectRequirement(StatusEffects.REGENERATION, 2),
                        new Assist.EffectRequirement(StatusEffects.INVISIBILITY, 1),
                        new Assist.EffectRequirement(StatusEffects.INSTANT_HEALTH, 1))),
        GNEV(
                "зелье гнева",
                "зелья гнева",
                Items.SPLASH_POTION,
                "Использовал зелье гнева!",
                "Зелье гнева не найдено!",
                List.of(
                        new Assist.EffectRequirement(StatusEffects.STRENGTH, 4),
                        new Assist.EffectRequirement(StatusEffects.SLOWNESS, 3))),
        PALADIN(
                "зелье палладина",
                "зелья палладина",
                Items.SPLASH_POTION,
                "Использовал зелье палладина!",
                "Зелье палладина не найдено!",
                List.of(
                        new Assist.EffectRequirement(StatusEffects.RESISTANCE, 0),
                        new Assist.EffectRequirement(StatusEffects.FIRE_RESISTANCE, 0),
                        new Assist.EffectRequirement(StatusEffects.INVISIBILITY, 0),
                        new Assist.EffectRequirement(StatusEffects.HEALTH_BOOST, 2))),
        ASSASSIN(
                "зелье ассасина",
                "зелья ассасина",
                Items.SPLASH_POTION,
                "Использовал зелье ассасина!",
                "Зелье ассасина не найдено!",
                List.of(
                        new Assist.EffectRequirement(StatusEffects.STRENGTH, 3),
                        new Assist.EffectRequirement(StatusEffects.SPEED, 2),
                        new Assist.EffectRequirement(StatusEffects.HASTE, 0),
                        new Assist.EffectRequirement(StatusEffects.INSTANT_DAMAGE, 1))),
        RADIATION(
                "зелье радиации",
                "зелья радиации",
                Items.SPLASH_POTION,
                "Использовал зелье радиации!",
                "Зелье радиации не найдено!",
                List.of(
                        new Assist.EffectRequirement(StatusEffects.POISON, 1),
                        new Assist.EffectRequirement(StatusEffects.WITHER, 1),
                        new Assist.EffectRequirement(StatusEffects.SLOWNESS, 2),
                        new Assist.EffectRequirement(StatusEffects.HUNGER, 4),
                        new Assist.EffectRequirement(StatusEffects.GLOWING, 0))),
        SNOTVORNOE(
                "снотворное",
                "снотворного",
                Items.SPLASH_POTION,
                "Использовал снотворное!",
                "Снотворное не найдено!",
                List.of(
                        new Assist.EffectRequirement(StatusEffects.WEAKNESS, 1),
                        new Assist.EffectRequirement(StatusEffects.MINING_FATIGUE, 1),
                        new Assist.EffectRequirement(StatusEffects.WITHER, 2),
                        new Assist.EffectRequirement(StatusEffects.BLINDNESS, 0))),
        WIND_CHARGE(
                "ветер",
                "заряда ветра",
                Items.WIND_CHARGE,
                "Использовал заряд ветра!",
                "Заряд ветра не найден!"),
        CUSTOM_POTION("", "зелья", Items.SPLASH_POTION, "Использовал зелье!", "Зелье не найдено!"),
        FIREWORK(
                "",
                "фейерверка",
                Items.FIREWORK_ROCKET,
                "Использовал фейерверк!",
                "Фейерверк не найден!");

        public final String query;
        public final String cooldownName;
        public final Item item;
        public final String successText;
        public final String failText;
        public final List<Assist.EffectRequirement> effects;

        private Action(
                String query, String cooldownName, Item item, String successText, String failText) {
            this(query, cooldownName, item, successText, failText, null);
        }

        private Action(
                String query,
                String cooldownName,
                Item item,
                String successText,
                String failText,
                List<Assist.EffectRequirement> effects) {
            this.query = query;
            this.cooldownName = cooldownName;
            this.item = item;
            this.successText = successText;
            this.failText = failText;
            this.effects = effects;
        }
    }

    private static class EffectRequirement {
        final RegistryEntry<StatusEffect> effect;
        final int minAmplifier;

        EffectRequirement(RegistryEntry<StatusEffect> effect, int minAmplifier) {
            this.effect = effect;
            this.minAmplifier = minAmplifier;
        }
    }

    private static enum FtActionState {
        IDLE,
        INVENTORY_USE,
        RESTORE;
    }

    private static enum HWState {
        IDLE,
        USE,
        SWAP_BACK;
    }

    public record HudBoundItem(ItemStack stack, String bindKey, int count) {}
}
