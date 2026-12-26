package diadlo.module.impl.misc.autowarden;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import java.util.OptionalDouble;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import java.util.stream.Stream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.client.gui.screen.DeathScreen;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;

import net.minecraft.entity.Entity;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerAbilities;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import diadlo.module.impl.misc.autowarden.WardenExitController.Pickup;
import diadlo.module.impl.misc.autowarden.WardenSupplyController.Mode;
import diadlo.mixin.BossBarHudAccessor;
import diadlo.module.impl.combat.nightix.rotation.AnarchyServerContext;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.Concatenation;

public final class AutoWardenController {
    public final WardenWorldState worldState;
    public final WardenModifierTimers modifierTimers;
    public final WardenAnarchySwitcher anarchySwitcher;
    public final WardenHomeDiscovery homeDiscovery;
    public final WardenChestLooter chestLooter;
    public final WardenExitController exitController;
    public final WardenRouteSelector routeSelector;
    public final WardenSupplyController supplyController;
    public final MillisTimer 字梳;
    public boolean 字梴;
    private final TickTaskScheduler 字梵;
    private final MillisTimer 字梶;
    private final MillisTimer 字梷;
    private final MillisTimer 字梸;
    private final MillisTimer 字梹;
    private final MillisTimer 字梺;
    private final MillisTimer 字梻;
    private final MillisTimer 字梼;
    private final MillisTimer 字梽;
    private final MillisTimer 字梾;
    private final MillisTimer 字梿;
    private final MillisTimer 字检;
    private final MillisTimer 字棁;
    private final MillisTimer 字棂;
    private final Consumer onMessage;
    private final BotAimController 字棄;
    private final WardenPathFallback 字棅;
    private final List 字棆;
    private boolean 字棇;
    private int 字棈;
    private boolean 字棉;
    private long 字棊;
    private boolean 字棋;
    private long 字棌;
    private long 字棍;
    private Object 字棎;
    private Object 字棏;
    private final MillisTimer 字棐;
    private int 字棑;
    private Object 字棒;
    private Object 字棓;
    private boolean 字棔;
    private boolean 字棕;
    private Object 字棖;
    private Object 字棗;
    private boolean 字棘;
    private AutoWardenController.ServiceTask 字棙;
    private boolean 字棚;
    private boolean 字棛;
    private volatile boolean 字棜;
    private volatile boolean 字棝;
    private Object 字棞;
    private Object 字棟;
    private boolean 字棠;
    private boolean 字棡;
    private boolean 字棢;
    private boolean 字棣;
    private boolean 字棤;
    private boolean 字棥;
    private boolean 字棦;
    private volatile boolean 字棧;
    private volatile boolean 字棨;
    private boolean 字棩;
    private Object 字棪;
    private int 字棫;
    private boolean 字棬;
    private Object 字棭;
    private int 字森;
    private int 字棯;
    private List 字棰;
    private final Set 字棱;
    private long 字棲;
    private static final float 字棳 = 7.0F;
    private static final float 字棴 = 5.0F;
    private double 字棵;
    private Object 字棶;
    private String 字棷;

    public AutoWardenController(Consumer var1) {
        ClassInitialization.ensureInitialized(WardenWorldState.class);

        this.worldState = new WardenWorldState();
        ClassInitialization.ensureInitialized(WardenModifierTimers.class);

        this.modifierTimers = new WardenModifierTimers();
        ClassInitialization.ensureInitialized(WardenAnarchySwitcher.class);

        this.anarchySwitcher = new WardenAnarchySwitcher();
        ClassInitialization.ensureInitialized(WardenChestLooter.class);

        this.chestLooter = new WardenChestLooter();
        ClassInitialization.ensureInitialized(WardenExitController.class);

        this.exitController = new WardenExitController();
        ClassInitialization.ensureInitialized(WardenRouteSelector.class);

        this.routeSelector = new WardenRouteSelector();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梳 = new MillisTimer();
        ClassInitialization.ensureInitialized(TickTaskScheduler.class);

        this.字梵 = new TickTaskScheduler();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梶 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梷 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梸 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梹 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梺 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梻 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梼 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梽 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梾 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字梿 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字检 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字棁 = new MillisTimer();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字棂 = new MillisTimer();
        ClassInitialization.ensureInitialized(BotAimController.class);
        ClassInitialization.ensureInitialized(Object.class);
        Object var33 = new Object();

        this.字棄 = new BotAimController(var33);
        ClassInitialization.ensureInitialized(WardenPathFallback.class);

        this.字棅 = new WardenPathFallback();
        ClassInitialization.ensureInitialized(ArrayList.class);

        this.字棆 = new ArrayList();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.字棐 = new MillisTimer();

        this.字棙 = AutoWardenController.ServiceTask.none;

        this.字棫 = -1;

        this.字森 = -1;

        this.字棯 = -1;
        List var42 = List.of();
        this.字棰 = var42;
        ClassInitialization.ensureInitialized(HashSet.class);

        this.字棱 = new HashSet();

        this.字棵 = 4.3;

        this.字棷 = "Ожидание";
        this.onMessage = var1;
        ClassInitialization.ensureInitialized(WardenHomeDiscovery.class);
        WardenWorldState worldState = this.worldState;
        WardenAnarchySwitcher anarchySwitcher = this.anarchySwitcher;

        this.homeDiscovery = new WardenHomeDiscovery(worldState, anarchySwitcher, var1);
        ClassInitialization.ensureInitialized(WardenSupplyController.class);
        WardenModifierTimers modifierTimers = this.modifierTimers;

        this.supplyController = new WardenSupplyController(this, modifierTimers, var1);
    }

    public void 方屰(MinecraftClient var1) {
        $vm$416c24bc584fa51f(this, var1);
    }

    public void 方屯() {
        $vm$172d73d3be229cbe(this);
    }

    public void 方岇() {
        $vm$0f4071ceabe97bb8(this);
    }

    public void died(MinecraftClient var1) {
        diedBody(this, var1);
    }

    public void 方岉(MinecraftClient var1) {
        $vm$7f09bdc10ab329c2(this, var1);
    }

    public String status() {
        return (String) statusBody(this);
    }

    public void 方屺(String var1) {
        $vm$b7e84b0103f16ac9(this, var1);
    }

    public void 方岂(String var1) {
        $vm$7ac7e002880658fe(this, var1);
    }

    public Vec3d 方岑() {
        return (Vec3d) $vm$1aa4db5928877fb7(this);
    }

    public void 方岔(MinecraftClient var1) {
        $vm$7cc950c389759a8c(this, var1);
    }

    public void 方屵(MinecraftClient var1) {
        $vm$0b5b5a461a26f462(this, var1);
    }

    public Vec3d 方岀(ClientPlayerEntity var1, Vec3d var2, double var3) {
        return (Vec3d) $vm$81c04fba2b2d36f7(this, var1, var2, var3);
    }

    public void 方層(MinecraftClient var1, WardenRouteConfig var2, double var3) {
        $vm$ae45e0ba3c601447(this, var1, var2, var3);
    }

    public void 方屢(MinecraftClient var1) {
        $vm$73d50a1e63d5fb9a(this, var1);
    }

    public boolean 方岒(Vec3d var1, int var2) {
        return $vm$b945dd4d14e6de1d(this, var1, var2);
    }

    public int 方岌(List var1) {
        return $vm$42389daaa1707e7d(this, var1);
    }

    // $VF: synthetic method
    private static void lambda$restore_elytra$0(MinecraftClient var0, int var1) {
        $vm$6cec94f5960a601d(var0, var1);
    }

    // $VF: synthetic method
    private static void lambda$stow_elytra$0(MinecraftClient var0, int var1) {
        $vm$3b63271e111bc425(var0, var1);
    }

    // $VF: synthetic method
    private static void lambda$equip_elytra$0(MinecraftClient var0, int var1, ClientPlayerEntity var2) {
        $vm$7fb30d2f247166c9(var0, var1, var2);
    }

    // $VF: synthetic method
    private void lambda$service_storage$0(
            MinecraftClient var1, LookRotation var2, BlockPos var3, double var4) {
        $vm$4fb35c173f15f37d(this, var1, var2, var3, var4);
    }

    // $VF: synthetic method
    private static void lambda$has_storage_container$0(
            WardenRouteConfig var0,
            boolean[] var1,
            LootableContainerBlockEntity var2,
            String var3) {
        $vm$f416d9c8be50a82c(var0, var1, var2, var3);
    }

    // $VF: synthetic method
    private static boolean lambda$return_to_warden$0(WardenRouteConfig var0, WardenHome var1) {
        return $vm$c9b1eabd7981f5f0(var0, var1);
    }

    // $VF: synthetic method
    private void lambda$return_home$0(MinecraftClient var1, ClientPlayerEntity var2) {
        $vm$4b49e1f17d7a2767(this, var1, var2);
    }

    // $VF: synthetic method
    private void lambda$queue_chest_open$0(MinecraftClient var1, BlockPos var2, Vec3d var3, double var4) {
        $vm$524fccbe2ce8a9d0(this, var1, var2, var3, var4);
    }

    // $VF: synthetic method
    private static double lambda$choose_chest$7(Entry var0) {
        return $vm$49f66e95565cd28b(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$choose_chest$6(Entry var0) {
        return $vm$475bdbe2c03b6d5c(var0);
    }

    // $VF: synthetic method
    private static double lambda$choose_chest$5(Entry var0) {
        return $vm$10ec97729e4d5a28(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$choose_chest$4(Entry var0) {
        return $vm$8e398e07d3fa2afe(var0);
    }

    // $VF: synthetic method
    private static double lambda$choose_chest$3(Vec3d var0, double var1, Entry var3) {
        return $vm$3196b8598f637094(var0, var1, var3);
    }

    // $VF: synthetic method
    private static boolean lambda$choose_chest$2(Entry var0) {
        return $vm$3e793b30f636a694(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$choose_chest$1(Entry var0, float var1, Entry var2) {
        return $vm$1e8e9b1a1f114136(var0, var1, var2);
    }

    // $VF: synthetic method
    private boolean lambda$choose_chest$0(int var1, Entry var2) {
        return $vm$678e8373ecef2662(this, var1, var2);
    }

    // $VF: synthetic method
    private static boolean lambda$chests$0(Entry var0) {
        return $vm$e1666a328f0ad33b(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$before_tick$3(WardenRouteConfig var0, WardenHome var1) {
        return $vm$061342dabad5ef0a(var0, var1);
    }

    // $VF: synthetic method
    private static boolean lambda$before_tick$2(WardenRouteConfig var0, WardenHome var1) {
        return $vm$c8b80d430d65fded(var0, var1);
    }

    // $VF: synthetic method
    private static boolean lambda$before_tick$1(ClientBossBar var0) {
        return $vm$c059a8c5ab9b8f57(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$before_tick$0(ClientBossBar var0) {
        return $vm$8bdb1fc418383048(var0);
    }

    // $VF: synthetic method
    private static boolean lambda$died$0(Vec3d var0, WardenHome var1) {
        return $vm$e4871a7139474245(var0, var1);
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 霐囁鄐(Vec3d var0) {
        return $vm$lambdaFactory$1968(var0);
    }

    // $VF: synthetic method
    private static Predicate<ClientBossBar> 鍻璂牽() {
        return $vm$lambdaFactory$1969();
    }

    // $VF: synthetic method
    private static Predicate<ClientBossBar> 轸鑭邷() {
        return $vm$lambdaFactory$1970();
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 緯爓捘(WardenRouteConfig var0) {
        return $vm$lambdaFactory$1971(var0);
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 汬讉钚(WardenRouteConfig var0) {
        return $vm$lambdaFactory$1972(var0);
    }

    // $VF: synthetic method
    private static Predicate<Entry> 炶天尀() {
        return $vm$lambdaFactory$1973();
    }

    // $VF: synthetic method
    private static Predicate<WardenChestState> 渴棙怩() {
        return $vm$lambdaFactory$1974();
    }

    // $VF: synthetic method
    private static ToDoubleFunction 袈荗婇() {
        return $vm$lambdaFactory$1975();
    }

    // $VF: synthetic method
    private static Predicate<Entry> 駿溏蛇(AutoWardenController var0, int var1) {
        return $vm$lambdaFactory$1976(var0, var1);
    }

    // $VF: synthetic method
    private static Predicate<Entry> 璫荘憌(Entry var0, float var1) {
        return $vm$lambdaFactory$1977(var0, var1);
    }

    // $VF: synthetic method
    private static Predicate<Entry> 瀢潩烸() {
        return $vm$lambdaFactory$1978();
    }

    // $VF: synthetic method
    private static ToDoubleFunction 拝毗魢(Vec3d var0, double var1) {
        return $vm$lambdaFactory$1979(var0, var1);
    }

    // $VF: synthetic method
    private static Predicate<Entry> 淖煱巫() {
        return $vm$lambdaFactory$1980();
    }

    // $VF: synthetic method
    private static ToDoubleFunction 屣聿嫹() {
        return $vm$lambdaFactory$1981();
    }

    // $VF: synthetic method
    private static Predicate<Entry> 颊镢秓() {
        return $vm$lambdaFactory$1982();
    }

    // $VF: synthetic method
    private static ToDoubleFunction 岂薍塙() {
        return $vm$lambdaFactory$1983();
    }

    // $VF: synthetic method
    private static Runnable 籛荄錪(
            AutoWardenController var0, MinecraftClient var1, BlockPos var2, Vec3d var3, double var4) {
        return $vm$lambdaFactory$1984(var0, var1, var2, var3, var4);
    }

    // $VF: synthetic method
    private static Runnable 収籗价(AutoWardenController var0, MinecraftClient var1, ClientPlayerEntity var2) {
        return $vm$lambdaFactory$1985(var0, var1, var2);
    }

    // $VF: synthetic method
    private static Predicate<WardenHome> 闩櫠肌(WardenRouteConfig var0) {
        return $vm$lambdaFactory$1986(var0);
    }

    // $VF: synthetic method
    private static BiConsumer<LootableContainerBlockEntity, String> 鄺辭镈(
            WardenRouteConfig var0, boolean[] var1) {
        return $vm$lambdaFactory$1987(var0, var1);
    }

    // $VF: synthetic method
    private static Runnable 芛綀艂(
            AutoWardenController var0,
            MinecraftClient var1,
            LookRotation var2,
            BlockPos var3,
            double var4) {
        return $vm$lambdaFactory$1988(var0, var1, var2, var3, var4);
    }

    // $VF: synthetic method
    private static Runnable 摋匰荣(MinecraftClient var0, int var1, ClientPlayerEntity var2) {
        return $vm$lambdaFactory$1989(var0, var1, var2);
    }

    // $VF: synthetic method
    private static Runnable 僒刑晛(MinecraftClient var0, int var1) {
        return $vm$lambdaFactory$1990(var0, var1);
    }

    // $VF: synthetic method
    private static Runnable 傤釉吡(MinecraftClient var0, int var1) {
        return $vm$lambdaFactory$1991(var0, var1);
    }

    public static boolean $vm$8bdb1fc418383048(Object var0) {
        return ((ClientBossBar) var0).getName().getString().contains("PvP");
    }

    public static boolean $vm$c059a8c5ab9b8f57(Object var0) {
        return ((ClientBossBar) var0).getName().getString().contains("осталось времени");
    }

    public static boolean $vm$c8b80d430d65fded(Object var0, Object var1) {
        Object nameResult = WardenHome.nameBody(var1);
        Object warden_homeResult = WardenRouteConfig.warden_homeBody(var0);
        return ((String) nameResult).equalsIgnoreCase((String) warden_homeResult);
    }

    public static boolean $vm$061342dabad5ef0a(Object var0, Object var1) {
        Object nameResult = WardenHome.nameBody(var1);
        Object warden_homeResult = WardenRouteConfig.warden_homeBody(var0);
        return ((String) nameResult).equalsIgnoreCase((String) warden_homeResult);
    }

    public static boolean $vm$e1666a328f0ad33b(Object var0) {
        Object key = ((Entry) var0).getKey();

        WardenChestRoute var13 = WardenChestRoutes.find((Vec3d) key);
        boolean var14;
        var14 = var13 != null;

        return var14;
    }

    public static boolean $vm$678e8373ecef2662(Object var0, int var1, Object var2) {
        Object var15 = ((AutoWardenController) var0).字棎;
        Object key = ((Entry) var2).getKey();
        Vec3d var17 = (Vec3d) key;

        if (!WardenApproachSession.matchesBody(var15, var17, var1)) return false;
        Object var19 = ((Entry) var2).getValue();
        return WardenChestState.$vm$c22b7a7404f97375((WardenChestState) var19);
    }

    public static boolean $vm$1e8e9b1a1f114136(Object var0, float var1, Object var2) {
        if (!(var2 != var0)) return false;
        Object var15 = ((Entry) var2).getValue();
        if (!WardenChestState.$vm$c8ce802dc5d4724a((WardenChestState) var15)) return false;
        Object var18 = ((Entry) var2).getValue();
        float secondsUntilOpeningResult =
                WardenChestState.secondsUntilOpeningBody((WardenChestState) var18);
        int var21 =
                secondsUntilOpeningResult != var1
                        ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(var1)
                                ? Float.compare(secondsUntilOpeningResult, var1)
                                : 1)
                        : 0;
        return var21 < 0;
    }

    public static boolean $vm$3e793b30f636a694(Object var0) {
        Object var11 = ((Entry) var0).getValue();

        return WardenChestState.$vm$c8ce802dc5d4724a((WardenChestState) var11);
    }

    public static double $vm$3196b8598f637094(Object var0, double var1, Object var3) {
        Object key = ((Entry) var3).getKey();

        WardenChestRoute var19 = WardenChestRoutes.find((Vec3d) key);
        double var20;
        if (var19 == null) {
            var20 = 0.0;
        } else {
            Object approachResult = WardenChestRoute.approachBody(var19);

            var20 = FixedDepthRouteGeometry.distance((Vec3d) var0, (Vec3d) approachResult) / var1;
        }

        Object var25 = ((Entry) var3).getValue();

        double var30 =
                Math.max(
                        (double) WardenChestState.secondsUntilOpeningBody((WardenChestState) var25),
                        var20);

        double var34 = var20 * 0.1;
        return var30 + var34;
    }

    public static boolean $vm$8e398e07d3fa2afe(Object var0) {
        Object var11 = ((Entry) var0).getValue();

        return WardenChestState.$vm$5a2ade03d3be8e9c((WardenChestState) var11);
    }

    public static double $vm$10ec97729e4d5a28(Object var0) {
        Object var11 = ((Entry) var0).getValue();

        return WardenChestState.secondsUntilOpeningBody((WardenChestState) var11);
    }

    public static boolean $vm$475bdbe2c03b6d5c(Object var0) {
        Object var11 = ((Entry) var0).getValue();

        if (!WardenChestState.$vm$5a2ade03d3be8e9c((WardenChestState) var11)) return false;
        Object var14 = ((Entry) var0).getValue();
        float secondsUntilOpeningResult =
                WardenChestState.secondsUntilOpeningBody((WardenChestState) var14);
        int var18 =
                secondsUntilOpeningResult != 4.0F
                        ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(4.0F)
                                ? Float.compare(secondsUntilOpeningResult, 4.0F)
                                : -1)
                        : 0;
        return var18 >= 0;
    }

    public static double $vm$49f66e95565cd28b(Object var0) {
        Object var11 = ((Entry) var0).getValue();

        return WardenChestState.secondsUntilOpeningBody((WardenChestState) var11);
    }

    public static boolean $vm$e4871a7139474245(Object var0, Object var1) {
        double var14 = ((Vec3d) WardenHome.positionBody(var1)).squaredDistanceTo((Vec3d) var0);

        int var18 =
                var14 != 256.0
                        ? (!Double.isNaN(var14) && !Double.isNaN(256.0)
                                ? Double.compare(var14, 256.0)
                                : 1)
                        : 0;
        boolean var19;
        var19 = var18 <= 0;

        return var19;
    }

    public static void $vm$7fb30d2f247166c9(Object var0, int var1, Object var2) {
        ClientPlayerInteractionManager gameMode = ((MinecraftClient) var0).interactionManager;

        SlotActionType quickMove = SlotActionType.QUICK_MOVE;
        gameMode.clickSlot((byte) 0, var1, (byte) 0, quickMove, (PlayerEntity) var2);
    }

    public static void $vm$f416d9c8be50a82c(Object var0, Object var1, Object var2, Object var3) {
        String var16 = ((String) var3).strip();
        Object loot_containerResult = WardenRouteConfig.loot_containerBody(var0);

        if (!var16.equals(loot_containerResult)) {
            Object supply_containerResult = WardenRouteConfig.supply_containerBody(var0);

            if (!var16.equals(supply_containerResult)) {
                return;
            }
        }

        ((boolean[]) var1)[0] = true;
    }

    public static void $vm$524fccbe2ce8a9d0(
            Object var0, Object var1, Object var2, Object var3, double var4) {
        if (WardenChestLooter.$vm$4269002d3efc0c2a(((AutoWardenController) var0).chestLooter)) {
            if (WardenChestLooter.$vm$b0312caf8552aea7(((AutoWardenController) var0).chestLooter)) {
                if (((MinecraftClient) var1).player != null) {
                    if (((MinecraftClient) var1).world != null) {
                        Object var27 = $vm$0c6f0261a4cc5349(var1, var2);
                        if (var27 == null) {
                            var27 = var3;
                        }

                        LookRotation var30 =
                                LookRotation.between(
                                        ((MinecraftClient) var1).player.getEyePos(), (Vec3d) var27);

                        $vm$89da9322136e25b3(var0, var1, var30, (byte) 2);
                        WardenChestLooter chestLooter = ((AutoWardenController) var0).chestLooter;
                        boolean var33 =
                                BlockInteractionPackets.$vm$4becc30828d77e6d(
                                        var1, var2, var4, var30);
                        WardenChestLooter.$vm$feb792586a004624(chestLooter, var33);
                        return;
                    }
                }
            }
        }
    }

    public static void $vm$6cec94f5960a601d(Object var0, int var1) {
        SlotActionType pickup = SlotActionType.PICKUP;
        InventoryTransactions.click((MinecraftClient) var0, var1, (byte) 0, pickup);

        SlotActionType pickup2 = SlotActionType.PICKUP;
        InventoryTransactions.click((MinecraftClient) var0, (byte) 6, (byte) 0, pickup2);
    }

    public static void $vm$4b49e1f17d7a2767(Object var0, Object var1, Object var2) {
        if (((MinecraftClient) var1).player == var2) {
            if (((ClientPlayerEntity) var2).isAlive()) {
                WardenExitController.leaveBody(((AutoWardenController) var0).exitController, var1);

                ((AutoWardenController) var0).字棘 = false;

                ClientPacketDelayBuffer.resetBody(ClientPacketDelayBuffer.INSTANCE);
                return;
            }
        }
    }

    public static boolean $vm$c9b1eabd7981f5f0(Object var0, Object var1) {
        Object nameResult = WardenHome.nameBody(var1);
        Object warden_homeResult = WardenRouteConfig.warden_homeBody(var0);
        return ((String) nameResult).equalsIgnoreCase((String) warden_homeResult);
    }

    public static void $vm$4fb35c173f15f37d(
            Object var0, Object var1, Object var2, Object var3, double var4) {
        if (WardenSupplyController.$vm$3e678000fe22a8d2(
                ((AutoWardenController) var0).supplyController)) {
            $vm$89da9322136e25b3(var0, var1, var2, (byte) 2);
            BlockInteractionPackets.$vm$4becc30828d77e6d(var1, var3, var4, var2);
        }
    }

    public static void $vm$3b63271e111bc425(Object var0, int var1) {
        SlotActionType pickup = SlotActionType.PICKUP;
        InventoryTransactions.click((MinecraftClient) var0, (byte) 6, (byte) 0, pickup);

        SlotActionType pickup2 = SlotActionType.PICKUP;
        InventoryTransactions.click((MinecraftClient) var0, var1, (byte) 0, pickup2);
    }

    public static Object statusBody(Object instance) {
        return ((AutoWardenController) instance).字棷;
    }

    public static void $vm$73d50a1e63d5fb9a(Object var0, Object var1) {
        TickTaskScheduler.tickBody(((AutoWardenController) var0).字梵);
        ClientPlayerEntity player = ((MinecraftClient) var1).player;
        if (player != null) {
            if (player.isAlive()) {
                if (((AutoWardenController) var0).字梴) {
                    MillisTimer.resetBody(((AutoWardenController) var0).字棂);
                }

                if (((AutoWardenController) var0).字梴) {
                    if (((AutoWardenController) var0).字棫 < 0) {
                        if (!((AutoWardenController) var0).字棬) {
                            EquipmentSlot chest = EquipmentSlot.CHEST;
                            ItemStack itemBySlot = player.getEquippedStack(chest);
                            Item elytra = Items.ELYTRA;

                            if (itemBySlot.isOf(elytra)) {
                                boolean var34;
                                boolean var35;
                                label67:
                                {
                                    if (((AutoWardenController) var0).字棒 != null) {
                                        if (!((AutoWardenController) var0).字棢) {
                                            Vec3d var27 = player.getEntityPos();
                                            Object var28 = ((AutoWardenController) var0).字棒;
                                            double var29 = var27.squaredDistanceTo((Vec3d) var28);

                                            int var33 =
                                                    var29 != 0.04
                                                            ? (!Double.isNaN(var29)
                                                                            && !Double.isNaN(0.04)
                                                                    ? Double.compare(var29, 0.04)
                                                                    : -1)
                                                            : 0;
                                            if (var33 > 0) {
                                                var34 = true;
                                                var35 = true;
                                                break label67;
                                            }
                                        }
                                    }

                                    var34 = false;
                                    var35 = false;
                                }

                                if (!var35) {
                                    if (player.isOnGround()) {
                                        double fallDistance = player.fallDistance;

                                        int var41 =
                                                fallDistance != 0.0
                                                        ? (!Double.isNaN(fallDistance)
                                                                        && !Double.isNaN(0.0)
                                                                ? Double.compare(fallDistance, 0.0)
                                                                : -1)
                                                        : 0;
                                        if (var41 <= 0) {
                                            return;
                                        }
                                    }
                                }

                                $vm$08f46b88cd4397b1(player, var34);
                                if (!var35) {
                                    Vec3d zero = Vec3d.ZERO;
                                    player.setVelocity(zero);
                                }

                                return;
                            }
                        }
                    }
                }

                if (ClientPacketDelayBuffer.isActiveBody(ClientPacketDelayBuffer.INSTANCE)) {
                    if (!((AutoWardenController) var0).字棢) {
                        player.onLanding();
                    }
                }

                return;
            }
        }
    }

    public static void $vm$ae45e0ba3c601447(Object var0, Object var1, Object var2, double var3) {
        ClientPlayerEntity player = ((MinecraftClient) var1).player;

        double var22 = Math.max(0.1, var3);
        ((AutoWardenController) var0).字棵 = var22;
        if (player != null) {
            if (((MinecraftClient) var1).world != null) {
                if (!player.isAlive()) {
                    diedBody(var0, var1);
                    return;
                }

                if (((AutoWardenController) var0).字棩) {
                    Object var27 = ((AutoWardenController) var0).字棭;
                    if (player == var27) {
                        boolean var30 = ((MinecraftClient) var1).currentScreen instanceof DeathScreen;
                        if (var30) {
                            return;
                        }
                    }

                    ((AutoWardenController) var0).字棩 = false;

                    ((AutoWardenController) var0).字棭 = (Object) null;
                }

                ((AutoWardenController) var0).字棒 = (Object) null;

                ((AutoWardenController) var0).字棓 = (Object) null;

                ((AutoWardenController) var0).字棔 = false;

                ((AutoWardenController) var0).字棕 = false;

                ((AutoWardenController) var0).字棖 = (Object) null;

                ((AutoWardenController) var0).字棗 = (Object) null;
                int anarchyResult = WardenRouteConfig.anarchyBody(var2);
                ((AutoWardenController) var0).字森 = anarchyResult;
                Object anarchiesResult = WardenRouteConfig.anarchiesBody(var2);
                ((AutoWardenController) var0).字棰 = (List) anarchiesResult;

                if (((AutoWardenController) var0).字棬) {
                    if (!$vm$d66e11271fc68e5e(var0, var1)) {
                        ((AutoWardenController) var0).字棷 = "Надеваю элитры после сундука";
                        return;
                    }
                }

                if (((AutoWardenController) var0).字棉) {
                    ((AutoWardenController) var0).字棉 = false;

                    int var49 = ((AutoWardenController) var0).字棈 + 1;
                    ((AutoWardenController) var0).字棈 = var49;

                    if (var49 >= 2) {
                        ((AutoWardenController) var0).字棈 = 0;

                        long var58 = System.currentTimeMillis() + 120000L;
                        ((AutoWardenController) var0).字棊 = var58;
                    }
                }

                long var60 = System.currentTimeMillis();
                long var62 = ((AutoWardenController) var0).字棊;

                if (Long.compare(var60, var62) < 0) {
                    long var66 = ((AutoWardenController) var0).字棊;
                    long var68 = System.currentTimeMillis();

                    long var78 = ((var66 - var68) + 999L) / 1000L;

                    String var82 =
                            Concatenation.join("Пауза после смертей у точки дома: ", var78, " с");
                    ((AutoWardenController) var0).字棷 = var82;
                    return;
                }

                long var83 = System.currentTimeMillis();

                if (WardenEscapeIntegration.active()) {
                    ((AutoWardenController) var0).字棷 = "KTLeave: выход из боя";

                    if (((AutoWardenController) var0).字棋) {
                        long var88 = ((AutoWardenController) var0).字棌;

                        if (Long.compare(var83 - var88, 30000L) > 0) {
                            diadlo.module.api.Module ktLeaveModule = WardenEscapeIntegration.module();
                            if (ktLeaveModule != null) {
                                ktLeaveModule.setState(false);
                            }
                        }
                    }

                    return;
                }

                if (((AutoWardenController) var0).字棋) {
                    ((AutoWardenController) var0).字棋 = false;

                    long var104 = var83 + 20000L;
                    ((AutoWardenController) var0).字棍 = var104;

                    ((AutoWardenController) var0).字棷 = "KTLeave завершён";
                }

                long var107 = ((AutoWardenController) var0).字棍;
                int var109 = Long.compare(var83, var107);
                label359:
                if (var109 >= 0) {
                    if (player.hurtTime <= 0) {
                        if (MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梹, 3000L)) {
                            break label359;
                        }
                    }

                    int var115 = AnarchyServerContext.anarchy();
                    int anarchyResult2 = WardenRouteConfig.anarchyBody(var2);
                    if (var115 == anarchyResult2) {
                        if (WardenEscapeIntegration.ready(player)) {
                            Stream var124 =
                                    ((Map)
                                                    ((BossBarHudAccessor)
                                                                    ((MinecraftClient) var1)
                                                                            .inGameHud.getBossBarHud())
                                                            .getBossBars())
                                            .values().stream();
                            Predicate var125 = 鍻璂牽();

                            if (var124.anyMatch(var125)) {
                                diadlo.module.api.Module ktLeaveModule2 = WardenEscapeIntegration.module();
                                if (ktLeaveModule2 != null) {
                                    $vm$0f4071ceabe97bb8(var0);

                                    WardenAnarchySwitcher.cancelBody(
                                            ((AutoWardenController) var0).anarchySwitcher);

                                    WardenExitController.resetBody(
                                            ((AutoWardenController) var0).exitController);

                                    ((AutoWardenController) var0).字棘 = false;
                                    AutoWardenController.ServiceTask none =
                                            AutoWardenController.ServiceTask.none;
                                    ((AutoWardenController) var0).字棙 = none;

                                    ((AutoWardenController) var0).字棚 = false;
                                    $vm$b2886f87a808c8be(var0);

                                    ((AutoWardenController) var0).字棠 = false;
                                    $vm$c7f0356d4f1a2ece(var0);

                                    ((AutoWardenController) var0).字棋 = true;
                                    ((AutoWardenController) var0).字棌 = var83;

                                    ktLeaveModule2.setState(true);

                                    ((AutoWardenController) var0).字棷 = "KTLeave: выход из боя";
                                    return;
                                }
                            }
                        }
                    }
                }

                if (player.hurtTime > 0) {
                    MillisTimer.resetBody(((AutoWardenController) var0).字梹);
                }

                boolean var146;
                label352:
                {
                    if (!((AutoWardenController) var0).字梴) {
                        if (!ClientPacketDelayBuffer.isActiveBody(
                                ClientPacketDelayBuffer.INSTANCE)) {
                            var146 = true;
                            break label352;
                        }
                    }

                    var146 = false;
                }

                ((AutoWardenController) var0).字棣 = var146;
                boolean var148 = ((AutoWardenController) var0).字棣;
                ((AutoWardenController) var0).字棢 = var148;

                if (!((String)
                                WardenExitController.$vm$b7880efb16db41fe(
                                        ((AutoWardenController) var0).exitController))
                        .isEmpty()) {
                    Consumer onMessage = ((AutoWardenController) var0).onMessage;

                    Object var154 =
                            WardenExitController.$vm$b7880efb16db41fe(
                                    ((AutoWardenController) var0).exitController);
                    onMessage.accept(var154);
                    return;
                }

                if (WardenChestLooter.activeBody(((AutoWardenController) var0).chestLooter)) {
                    Object chestPositionResult =
                            WardenChestLooter.chestPositionBody(
                                    ((AutoWardenController) var0).chestLooter);
                    ((AutoWardenController) var0).字棖 = chestPositionResult;

                    BlockPos var163 =
                            BlockPos.ofFloored(
                                            (Position)
                                                    WardenChestLooter.chestPositionBody(
                                                            ((AutoWardenController) var0)
                                                                    .chestLooter))
                                    .down();
                    double var164 = $vm$e3d31b56857c6453(var1);
                    Object var166 = $vm$0c6f0261a4cc5349(var1, var163);

                    boolean var169 =
                            WardenChestLooter.$vm$4269002d3efc0c2a(
                                    ((AutoWardenController) var0).chestLooter);
                    String var170;
                    if (var169) {
                        var170 = "Жду открытия сундука";
                    } else {
                        var170 = "Забираю предметы";
                    }

                    label343:
                    {
                        ((AutoWardenController) var0).字棷 = var170;
                        if (var166 != null) {
                            double var172 = player.getEyePos().squaredDistanceTo((Vec3d) var166);
                            double var176 = var164 * var164;
                            int var178 =
                                    var172 != var176
                                            ? (!Double.isNaN(var172) && !Double.isNaN(var176)
                                                    ? Double.compare(var172, var176)
                                                    : -1)
                                            : 0;
                            if (var178 > 0) {
                                Vec3d var179 = player.getEntityPos();
                                Object var180 =
                                        InteractionPositionCandidates.$vm$e8abfbc5cef40bf3(
                                                var1, var163, var164, var179);
                                if (var180 == null) {
                                    Vec3d var181 = player.getEntityPos();

                                    double var188 = Math.min(var164 - 0.2, 3.75);
                                    var180 =
                                            BlockInteractionPosition.position(
                                                    (MinecraftClient) var1, var163, var181, var188);
                                }

                                ((AutoWardenController) var0).字棒 = var180;
                                Object var191 = ((AutoWardenController) var0).字棒;
                                ((AutoWardenController) var0).字棓 = var191;

                                ((AutoWardenController) var0).字棔 = true;
                                break label343;
                            }
                        }

                        Vec3d var193 = player.getEntityPos();
                        ((AutoWardenController) var0).字棒 = var193;
                        Object var195 = ((AutoWardenController) var0).字棒;
                        ((AutoWardenController) var0).字棓 = var195;
                    }

                    if (WardenChestLooter.$vm$ffa69fbfdfa960ee(
                                    ((AutoWardenController) var0).chestLooter)
                            && var166 != null) {
                        double var199 = player.getEyePos().squaredDistanceTo((Vec3d) var166);
                        double var203 = var164 * var164;
                        int var205 =
                                var199 != var203
                                        ? (!Double.isNaN(var199) && !Double.isNaN(var203)
                                                ? Double.compare(var199, var203)
                                                : 1)
                                        : 0;
                        if (var205 <= 0) {
                            $vm$fd14062f6d27c966(var0, var1, var163, var164, var166);
                        }
                    }

                    if (WardenChestLooter.$vm$bb0a04adc3beddc1(
                            ((AutoWardenController) var0).chestLooter, var1)) {
                        return;
                    }

                    ((AutoWardenController) var0).字棎 = (Object) null;

                    if (((AutoWardenController) var0).字棫 >= 0) {
                        if (!$vm$d66e11271fc68e5e(var0, var1)) {
                            ((AutoWardenController) var0).字棬 = true;
                        }
                    }

                    WardenWorldState worldState = ((AutoWardenController) var0).worldState;

                    int anarchyResult3 =
                            WardenChestLooter.anarchyBody(
                                    ((AutoWardenController) var0).chestLooter);

                    Object chestPositionResult2 =
                            WardenChestLooter.chestPositionBody(
                                    ((AutoWardenController) var0).chestLooter);

                    int openingCycleResult =
                            WardenChestLooter.openingCycleBody(
                                    ((AutoWardenController) var0).chestLooter);

                    boolean var220 =
                            WardenChestLooter.$vm$e0d83dd3d12e5e01(
                                    ((AutoWardenController) var0).chestLooter);

                    boolean var222 =
                            WardenChestLooter.$vm$8f5db7be9a6ad311(
                                    ((AutoWardenController) var0).chestLooter);
                    WardenWorldState.$vm$b1ed6772bd0de8e1(
                            worldState,
                            anarchyResult3,
                            chestPositionResult2,
                            openingCycleResult,
                            var220,
                            var222);
                    $vm$0c1bb497b621234c(player);

                    if (!((String)
                                    WardenChestLooter.statusBody(
                                            ((AutoWardenController) var0).chestLooter))
                            .isEmpty()) {
                        Consumer onMessage2 = ((AutoWardenController) var0).onMessage;

                        Object statusResult =
                                WardenChestLooter.statusBody(
                                        ((AutoWardenController) var0).chestLooter);
                        onMessage2.accept(statusResult);
                        return;
                    }

                    boolean var239;
                    label394:
                    {
                        if (!WardenChestLooter.$vm$e0d83dd3d12e5e01(
                                ((AutoWardenController) var0).chestLooter)) {
                            boolean var234 =
                                    WardenChestLooter.$vm$ecc26beb5cf7c3d4(
                                            ((AutoWardenController) var0).chestLooter);
                            label311:
                            if (!var234) {
                                if (!((AutoWardenController) var0).字梴) {
                                    if (ClientPacketDelayBuffer.isActiveBody(
                                            ClientPacketDelayBuffer.INSTANCE)) {
                                        break label311;
                                    }
                                }

                                var239 = false;
                                break label394;
                            }
                        }

                        var239 = true;
                    }

                    ((AutoWardenController) var0).字棘 = var239;

                    if (!((AutoWardenController) var0).字棘) {
                        ClientPacketDelayBuffer.resetBody(ClientPacketDelayBuffer.INSTANCE);
                    }

                    MillisTimer.resetBody(((AutoWardenController) var0).字梶);

                    boolean var245 =
                            WardenChestLooter.$vm$ecc26beb5cf7c3d4(
                                    ((AutoWardenController) var0).chestLooter);
                    String var246;
                    if (var245) {
                        var246 = "Инвентарь заполнен, возврат на склад";
                    } else {
                        if (WardenChestLooter.$vm$e0d83dd3d12e5e01(
                                ((AutoWardenController) var0).chestLooter)) {
                            var246 = "Лут получен, возврат на точку";
                        } else {
                            if (((AutoWardenController) var0).字棘) {
                                var246 = "Восстановление полёта через точку дома";
                            } else {
                                var246 = "Сундук пропущен, продолжаю обход";
                            }
                        }
                    }

                    ((AutoWardenController) var0).字棷 = var246;

                    if (((AutoWardenController) var0).字棬) {
                        return;
                    }
                }

                if (AnarchyServerContext.isFuntime()) {
                    if (TickTaskScheduler.isEmptyBody(((AutoWardenController) var0).字梵)) {
                        Stream var262 =
                                ((Map)
                                                ((BossBarHudAccessor)
                                                                ((MinecraftClient) var1)
                                                                        .inGameHud.getBossBarHud())
                                                        .getBossBars())
                                        .values().stream();
                        Predicate var263 = 轸鑭邷();

                        if (var262.anyMatch(var263)) {
                            ((AutoWardenController) var0)
                                    .onMessage.accept("На анархии осталось времени до перезапуска");
                            return;
                        }

                        int var267 = AnarchyServerContext.anarchy();

                        if (WardenExitController.leavingBody(
                                ((AutoWardenController) var0).exitController)) {
                            WardenAnarchySwitcher.cancelBody(
                                    ((AutoWardenController) var0).anarchySwitcher);

                            boolean var273 =
                                    WardenExitController.$vm$f43cab2f21b3219c(
                                            ((AutoWardenController) var0).exitController);
                            String var274;
                            if (var273) {
                                var274 = "Выбрасываю ресурсы под себя";
                            } else {
                                var274 = "Выход через /hub";
                            }

                            ((AutoWardenController) var0).字棷 = var274;

                            if (WardenExitController.$vm$f43cab2f21b3219c(
                                    ((AutoWardenController) var0).exitController)) {
                                boolean var277 = player.isOnGround();
                                Object var278;
                                if (var277) {
                                    var278 = player.getEntityPos();
                                } else {
                                    var278 = $vm$1509734e5a1f0494(var1, player);
                                }

                                ((AutoWardenController) var0).字棒 = var278;

                                float yawResult =
                                        LookRotation.yawBody(
                                                RotationController.$vm$39a02dc4d66494b9(player));

                                RotationController.方彼(player, yawResult, 90.0F, (byte) 3);
                            }

                            if (WardenExitController.leftBody(
                                    ((AutoWardenController) var0).exitController, var1, var267)) {
                                $vm$b06803bbd220aeae(var0);
                            }

                            return;
                        }

                        if (((AutoWardenController) var0).字棠) {
                            $vm$c28c450b53686fa9(var0, var1, var2, var267);
                            return;
                        }

                        AutoWardenController.ServiceTask var287 = ((AutoWardenController) var0).字棙;
                        AutoWardenController.ServiceTask deposit =
                                AutoWardenController.ServiceTask.deposit;
                        if (var287 == deposit) {
                            int storage_anarchyResult = WardenRouteConfig.storage_anarchyBody(var2);
                            if (var267 != storage_anarchyResult) {
                                ((AutoWardenController) var0).字棚 = false;
                                $vm$b2886f87a808c8be(var0);

                                WardenSupplyController.cancelBody(
                                        ((AutoWardenController) var0).supplyController, var1);
                                WardenAnarchySwitcher anarchySwitcher =
                                        ((AutoWardenController) var0).anarchySwitcher;
                                int storage_anarchyResult2 =
                                        WardenRouteConfig.storage_anarchyBody(var2);
                                WardenAnarchySwitcher.requestBody(
                                        anarchySwitcher, storage_anarchyResult2);
                                int storage_anarchyResult3 =
                                        WardenRouteConfig.storage_anarchyBody(var2);

                                String var296 =
                                        Concatenation.join(
                                                "Переход на склад, анархия ",
                                                storage_anarchyResult3);
                                ((AutoWardenController) var0).字棷 = var296;
                                return;
                            }

                            if (!((AutoWardenController) var0).字棚) {
                                $vm$f3eb6036e712ce68(var0, var1, var2);
                                return;
                            }

                            Mode deposit2 = Mode.deposit;
                            $vm$75fc4feac4a5bafb(var0, var1, var2, deposit2);
                            return;
                        }

                        AutoWardenController.ServiceTask var299 = ((AutoWardenController) var0).字棙;
                        AutoWardenController.ServiceTask supply =
                                AutoWardenController.ServiceTask.supply;
                        if (var299 == supply) {
                            int supply_anarchyResult = WardenRouteConfig.supply_anarchyBody(var2);
                            if (var267 != supply_anarchyResult) {
                                ((AutoWardenController) var0).字棚 = false;
                                $vm$b2886f87a808c8be(var0);

                                WardenSupplyController.cancelBody(
                                        ((AutoWardenController) var0).supplyController, var1);
                                WardenAnarchySwitcher anarchySwitcher2 =
                                        ((AutoWardenController) var0).anarchySwitcher;
                                int supply_anarchyResult2 =
                                        WardenRouteConfig.supply_anarchyBody(var2);
                                WardenAnarchySwitcher.requestBody(
                                        anarchySwitcher2, supply_anarchyResult2);
                                int supply_anarchyResult3 =
                                        WardenRouteConfig.supply_anarchyBody(var2);

                                String var308 =
                                        Concatenation.join(
                                                "Переход за ресурсами на анархию ",
                                                supply_anarchyResult3);
                                ((AutoWardenController) var0).字棷 = var308;
                                return;
                            }

                            int supply_anarchyResult4 = WardenRouteConfig.supply_anarchyBody(var2);
                            int storage_anarchyResult4 =
                                    WardenRouteConfig.storage_anarchyBody(var2);
                            if (supply_anarchyResult4 == storage_anarchyResult4) {
                                if (!((AutoWardenController) var0).字棚) {
                                    $vm$f3eb6036e712ce68(var0, var1, var2);
                                    return;
                                }
                            } else {
                                if (!((AutoWardenController) var0).字棦) {
                                    ((AutoWardenController) var0).字棦 = true;

                                    WardenCommandSender.send((MinecraftClient) var1, "modifiers");
                                }

                                if (!MillisTimer.hasElapsedBody(
                                        ((AutoWardenController) var0).anarchySwitcher.字浆, 300L)) {
                                    int supply_anarchyResult5 =
                                            WardenRouteConfig.supply_anarchyBody(var2);

                                    String var322 =
                                            Concatenation.join(
                                                    "Ожидание прогрузки анархии снабжения ",
                                                    supply_anarchyResult5);
                                    ((AutoWardenController) var0).字棷 = var322;
                                    return;
                                }
                            }

                            Mode supply2 = Mode.supply;
                            $vm$75fc4feac4a5bafb(var0, var1, var2, supply2);
                            return;
                        }

                        if (WardenExitController.collectingBody(
                                ((AutoWardenController) var0).exitController)) {
                            int anarchyResult4 = WardenRouteConfig.anarchyBody(var2);
                            if (var267 != anarchyResult4) {
                                WardenExitController.pauseBody(
                                        ((AutoWardenController) var0).exitController);
                                $vm$b06803bbd220aeae(var0);
                                return;
                            }

                            Object tick_pickupResult =
                                    WardenExitController.tick_pickupBody(
                                            ((AutoWardenController) var0).exitController, var1);

                            Object var331 =
                                    WardenExitController.$vm$ee1904ab5a37d01c(
                                            ((AutoWardenController) var0).exitController);
                            if (var331 == null) {
                                var331 = player.getEntityPos();
                            }

                            ((AutoWardenController) var0).字棒 = var331;

                            ((AutoWardenController) var0).字棷 = "Подбираю ресурсы на точке дома";
                            Pickup failed = Pickup.failed;
                            if (tick_pickupResult == failed) {
                                Consumer onMessage3 = ((AutoWardenController) var0).onMessage;

                                Object var336 =
                                        WardenExitController.$vm$b7880efb16db41fe(
                                                ((AutoWardenController) var0).exitController);
                                onMessage3.accept(var336);
                                return;
                            }

                            Pickup complete = Pickup.complete;
                            if (tick_pickupResult != complete) {
                                Pickup full = Pickup.full;
                                if (tick_pickupResult != full) {
                                    return;
                                }
                            }

                            $vm$0c1bb497b621234c(player);

                            ClientPacketDelayBuffer.resetBody(ClientPacketDelayBuffer.INSTANCE);

                            if (!WardenSupplyController.$vm$b5b8747188ed2bf7(
                                    ((AutoWardenController) var0).supplyController, var1)) {
                                if (WardenSupplyController.$vm$b2b98287792ae1e3(
                                        ((AutoWardenController) var0).supplyController, var1)) {
                                    $vm$4111da08b5e6b254(var1, player);
                                    $vm$b06803bbd220aeae(var0);

                                    ((AutoWardenController) var0).字棷 =
                                            "Добычи нет, только элитры — возвращаюсь на варден";
                                    return;
                                }
                            }

                            if (!WardenSupplyController.$vm$b5b8747188ed2bf7(
                                    ((AutoWardenController) var0).supplyController, var1)) {
                                if (!WardenSupplyController.$vm$b2b98287792ae1e3(
                                        ((AutoWardenController) var0).supplyController, var1)) {
                                    $vm$446c2ff14534fcde(var0);

                                    ((AutoWardenController) var0).字棷 =
                                            "Элитры закончились, переход на анархию снабжения";
                                    return;
                                }
                            }

                            $vm$d6f5c80d56eee655(var0);

                            ((AutoWardenController) var0).字棷 =
                                    "Ресурсы подобраны, телепорт на склад";
                            return;
                        }

                        if (((AutoWardenController) var0).字棘) {
                            int anarchyResult5 = WardenRouteConfig.anarchyBody(var2);
                            if (var267 != anarchyResult5) {
                                $vm$b06803bbd220aeae(var0);
                                return;
                            }

                            Stream var355 =
                                    ((List)
                                                    WardenWorldState.homesBody(
                                                            ((AutoWardenController) var0)
                                                                    .worldState,
                                                            var267))
                                            .stream();
                            Predicate var356 = 緯爓捘((WardenRouteConfig) var2);

                            Object var360 = var355.filter(var356).findFirst().orElse((Object) null);
                            WardenHome var361 = (WardenHome) var360;
                            if (var361 == null) {
                                $vm$b06803bbd220aeae(var0);
                                Object warden_homeResult = WardenRouteConfig.warden_homeBody(var2);

                                String var364 =
                                        Concatenation.join("Загрузка точки ", warden_homeResult);
                                ((AutoWardenController) var0).字棷 = var364;
                                return;
                            }

                            if (MillisTimer.isDueBody(((AutoWardenController) var0).字梶)) {
                                $vm$346145a743990f1d(var0, var1, var267, var361);
                            }

                            return;
                        }

                        if ($vm$f7cd70f38f38d781(var0, var1)) {
                            EquipmentSlot chest = EquipmentSlot.CHEST;
                            ItemStack itemBySlot = player.getEquippedStack(chest);
                            int anarchyResult6 = WardenRouteConfig.anarchyBody(var2);
                            if (var267 == anarchyResult6) {
                                Item elytra = Items.ELYTRA;

                                if (itemBySlot.isOf(elytra)) {
                                    if (!itemBySlot.willBreakNextUse()) {
                                        if (!WardenSupplyController.$vm$e2dac4e6ada105f0(
                                                ((AutoWardenController) var0).supplyController,
                                                var1)) {
                                            if (!MillisTimer.hasElapsedBody(
                                                    ((AutoWardenController) var0).字棂, 2200L)) {
                                                if (MillisTimer.pollBody(
                                                        ((AutoWardenController) var0).字棁, 1000L)) {
                                                    WardenCommandSender.send(
                                                            (MinecraftClient) var1, "fly");
                                                }

                                                Vec3d var385 = player.getEntityPos();
                                                ((AutoWardenController) var0).字棒 = var385;

                                                ((AutoWardenController) var0).字棷 = "Включаю /fly";
                                                return;
                                            }
                                        }
                                    }
                                }
                            }

                            boolean var388 =
                                    WardenSupplyController.$vm$b5b8747188ed2bf7(
                                            ((AutoWardenController) var0).supplyController, var1);
                            label277:
                            if (!var388) {
                                if (WardenSupplyController.$vm$b2b98287792ae1e3(
                                        ((AutoWardenController) var0).supplyController, var1)) {
                                    WardenModifierTimers modifierTimers =
                                            ((AutoWardenController) var0).modifierTimers;
                                    Item feather = Items.FEATHER;

                                    if (WardenModifierTimers.activeBody(modifierTimers, feather)) {
                                        break label277;
                                    }

                                    if (WardenSupplyController.$vm$e2dac4e6ada105f0(
                                            ((AutoWardenController) var0).supplyController, var1)) {
                                        break label277;
                                    }
                                }

                                $vm$446c2ff14534fcde(var0);
                                int supply_anarchyResult6 =
                                        WardenRouteConfig.supply_anarchyBody(var2);

                                String var399 =
                                        Concatenation.join(
                                                "Возврат за ресурсами на анархию ",
                                                supply_anarchyResult6);
                                ((AutoWardenController) var0).字棷 = var399;
                                return;
                            }

                            $vm$d6f5c80d56eee655(var0);

                            ((AutoWardenController) var0).字棷 = "Телепорт на склад";
                            return;
                        }

                        label291:
                        {
                            MillisTimer.resetBody(((AutoWardenController) var0).字棂);
                            int anarchyResult7 = WardenRouteConfig.anarchyBody(var2);
                            if (var267 == anarchyResult7) {
                                Box var403 = ((AutoWardenController) var0).worldState.字榀;
                                Box boundingBox = player.getBoundingBox();

                                if (!var403.intersects(boundingBox)) {
                                    Stream var408 =
                                            ((List)
                                                            WardenWorldState.homesBody(
                                                                    ((AutoWardenController) var0)
                                                                            .worldState,
                                                                    var267))
                                                    .stream();
                                    Predicate var409 = 汬讉钚((WardenRouteConfig) var2);

                                    Object var413 =
                                            var408.filter(var409).findFirst().orElse((Object) null);
                                    WardenHome var414 = (WardenHome) var413;
                                    if (var414 == null) {
                                        break label291;
                                    }

                                    Box var416 = ((AutoWardenController) var0).worldState.字榀;
                                    Object positionResult = WardenHome.positionBody(var414);

                                    if (var416.contains((Vec3d) positionResult)) {
                                        break label291;
                                    }
                                }
                            }

                            int anarchyResult8 = WardenRouteConfig.anarchyBody(var2);
                            $vm$e9723fdb0bb894f2(var0, var1, anarchyResult8, var267);
                            return;
                        }

                        $vm$b06803bbd220aeae(var0);

                        ((AutoWardenController) var0).字棷 =
                                "Вне региона Warden, телепорт на точку дома";
                        return;
                    }
                }

                return;
            }
        }
    }

    public static void diedBody(Object instance, Object var1) {
        if (!((AutoWardenController) instance).字棩) {
            if (!WardenEscapeIntegration.active()) {
                ((AutoWardenController) instance).字棩 = true;
                ClientPlayerEntity player = ((MinecraftClient) var1).player;
                ((AutoWardenController) instance).字棭 = player;
                int var17 = AnarchyServerContext.anarchy();

                Vec3d var19 = ((MinecraftClient) var1).player.getEntityPos();
                int var20 = ((AutoWardenController) instance).字森;
                if (var17 == var20) {
                    Stream var23 =
                            ((List)
                                            WardenWorldState.homesBody(
                                                    ((AutoWardenController) instance).worldState,
                                                    var17))
                                    .stream();
                    Predicate var24 = 霐囁鄐(var19);

                    if (var23.anyMatch(var24)) {
                        ((AutoWardenController) instance).字棉 = true;
                    }
                }

                $vm$0f4071ceabe97bb8(instance);

                WardenAnarchySwitcher.cancelBody(((AutoWardenController) instance).anarchySwitcher);

                WardenHomeDiscovery.cancelBody(((AutoWardenController) instance).homeDiscovery);

                WardenExitController.pauseBody(((AutoWardenController) instance).exitController);

                ((AutoWardenController) instance).字棘 = false;

                ((AutoWardenController) instance).字棠 = false;
                $vm$c7f0356d4f1a2ece(instance);
                $vm$446c2ff14534fcde(instance);

                ((AutoWardenController) instance).字梴 = false;

                ((AutoWardenController) instance).字棷 = "Восстановление после смерти";

                ((MinecraftClient) var1).player.requestRespawn();
                return;
            }
        }
    }

    public static void $vm$172d73d3be229cbe(Object var0) {
        WardenAnarchySwitcher.cancelBody(((AutoWardenController) var0).anarchySwitcher);

        WardenHomeDiscovery.cancelBody(((AutoWardenController) var0).homeDiscovery);

        WardenWorldState.$vm$512adaed905b3d21(((AutoWardenController) var0).worldState);
        $vm$0f4071ceabe97bb8(var0);

        WardenExitController.resetBody(((AutoWardenController) var0).exitController);

        ((AutoWardenController) var0).字棘 = false;
        AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
        ((AutoWardenController) var0).字棙 = none;

        ((AutoWardenController) var0).字棚 = false;
        $vm$b2886f87a808c8be(var0);

        ((AutoWardenController) var0).字棠 = false;
        $vm$c7f0356d4f1a2ece(var0);

        ((AutoWardenController) var0).字森 = -1;

        ((AutoWardenController) var0).字棩 = false;

        ((AutoWardenController) var0).字棭 = (Object) null;

        ((AutoWardenController) var0).字梴 = false;

        ((AutoWardenController) var0).字棷 = "Выключен";
    }

    public static void $vm$416c24bc584fa51f(Object var0, Object var1) {
        boolean var40;
        label12:
        {
            $vm$0f4071ceabe97bb8(var0);

            WardenAnarchySwitcher.cancelBody(((AutoWardenController) var0).anarchySwitcher);

            WardenHomeDiscovery.$vm$3dbee25bbc2d2dff(
                    ((AutoWardenController) var0).homeDiscovery, var1);

            WardenWorldState.$vm$512adaed905b3d21(((AutoWardenController) var0).worldState);

            WardenExitController.resetBody(((AutoWardenController) var0).exitController);

            ((AutoWardenController) var0).字棘 = false;
            AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
            ((AutoWardenController) var0).字棙 = none;

            ((AutoWardenController) var0).字棚 = false;
            $vm$b2886f87a808c8be(var0);

            ((AutoWardenController) var0).字棠 = false;
            $vm$c7f0356d4f1a2ece(var0);

            ((AutoWardenController) var0).字棩 = false;

            ((AutoWardenController) var0).字棭 = (Object) null;

            ((AutoWardenController) var0).字森 = -1;

            ((AutoWardenController) var0).字棢 = false;

            ((AutoWardenController) var0).字棈 = 0;

            ((AutoWardenController) var0).字棉 = false;

            ((AutoWardenController) var0).字棊 = 0L;

            ((AutoWardenController) var0).字棋 = false;

            ((AutoWardenController) var0).字棍 = 0L;

            MillisTimer.setElapsedMillisBody(((AutoWardenController) var0).字梹, 60000L);

            WardenRouteSelector.resetBody(((AutoWardenController) var0).routeSelector);

            if (((MinecraftClient) var1).player != null) {
                if (((MinecraftClient) var1).player.getAbilities().allowFlying) {
                    var40 = true;
                    break label12;
                }
            }

            var40 = false;
        }

        ((AutoWardenController) var0).字梴 = var40;

        ((AutoWardenController) var0).字棤 = true;

        ((AutoWardenController) var0).字棥 = false;

        ((AutoWardenController) var0).字棦 = false;

        ((AutoWardenController) var0).字棯 = -1;

        ((AutoWardenController) var0).字棱.clear();
        $vm$b06803bbd220aeae(var0);

        ((AutoWardenController) var0).字棷 = "Телепорт на точку дома";
    }

    public static void $vm$0b5b5a461a26f462(Object var0, Object var1) {
        BotAimController.interpolateFrameBody(((AutoWardenController) var0).字棄, var1);
    }

    public static void $vm$b7e84b0103f16ac9(Object var0, Object var1) {
        ((AutoWardenController) var0).字棒 = (Object) null;

        ((AutoWardenController) var0).字棓 = (Object) null;

        ((AutoWardenController) var0).字棖 = (Object) null;

        ((AutoWardenController) var0).字棗 = (Object) null;
        ((AutoWardenController) var0).字棷 = (String) var1;
    }

    public static Object $vm$81c04fba2b2d36f7(Object var0, Object var1, Object var2, double var3) {
        if (((AutoWardenController) var0).字棒 == null) {
            WardenPathFallback.pauseBody(((AutoWardenController) var0).字棅);
            return var2;
        } else {
            Vec3d var21 = ((ClientPlayerEntity) var1).getEntityPos();
            Object var23 = ((AutoWardenController) var0).字棓;
            Object var25;
            if (var23 == null) {
                var25 = ((AutoWardenController) var0).字棒;
            } else {
                var25 = ((AutoWardenController) var0).字棓;
            }

            if ($vm$10b34e64ed592cb8(var0, var1, var25)) {
                WardenPathFallback.pauseBody(((AutoWardenController) var0).字棅);

                if (!WardenSupplyController.activeBody(
                        ((AutoWardenController) var0).supplyController)) {
                    if (!WardenExitController.collectingBody(
                            ((AutoWardenController) var0).exitController)) {
                        return var2;
                    }
                }

                ClassInitialization.ensureInitialized(Vec3d.class);

                double x = ((Vec3d) ((AutoWardenController) var0).字棒).x;
                double y = var21.y;

                double z = ((Vec3d) ((AutoWardenController) var0).字棒).z;
                Vec3d vec3 = new Vec3d(x, y, z);

                double var44 = Math.min(var3, 0.2);
                Vec3d var46 = FixedDepthRouteGeometry.cappedDelta(var21, vec3, var44);
                ClassInitialization.ensureInitialized(Vec3d.class);
                double x2 = var46.x;
                double y2 = ((Vec3d) var2).y;
                double z2 = var46.z;
                return new Vec3d(x2, y2, z2);
            } else {
                WardenPathFallback var54 = ((AutoWardenController) var0).字棅;
                Object var55 = ((AutoWardenController) var0).字棒;
                Object var56 = ((AutoWardenController) var0).字棓;
                Object var57;
                if (var56 == null) {
                    var57 = ((AutoWardenController) var0).字棒;
                } else {
                    var57 = ((AutoWardenController) var0).字棓;
                }

                boolean var58 = ((AutoWardenController) var0).字棔;
                boolean var59 = ((AutoWardenController) var0).字棕;
                Object var60 = WardenPathFallback.aimBody(var54, var1, var55, var57, var58, var59);

                double speedResult =
                        WardenPathFallback.speedBody(((AutoWardenController) var0).字棅, var3);
                return FixedDepthRouteGeometry.cappedDelta(var21, (Vec3d) var60, speedResult);
            }
        }
    }

    public static void $vm$7ac7e002880658fe(Object var0, Object var1) {
        Locale root = Locale.ROOT;
        String var14 = ((String) var1).toLowerCase(root);

        if (((AutoWardenController) var0).字棠) {
            if (((AutoWardenController) var0).字棡) {
                if (((String) var1).contains("Телепортирование к")) {
                    MillisTimer.resetBody(((AutoWardenController) var0).字梼);

                    MillisTimer.resetBody(((AutoWardenController) var0).字梻);

                    ((AutoWardenController) var0).字棨 = true;

                    ((AutoWardenController) var0).字棧 = true;
                } else {
                    if (var14.contains("отменен")) {
                        ((AutoWardenController) var0).字棧 = false;

                        ((AutoWardenController) var0).字棨 = false;
                    } else {
                        if (((String) var1).contains("Телепортация!")) {
                            MillisTimer.resetBody(((AutoWardenController) var0).字梻);

                            ((AutoWardenController) var0).字棧 = true;
                        }
                    }
                }

                return;
            }
        }

        AutoWardenController.ServiceTask var31 = ((AutoWardenController) var0).字棙;
        AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
        if (var31 != none) {
            if (!((AutoWardenController) var0).字棚) {
                if (((AutoWardenController) var0).字棛) {
                    if (!var14.contains("телепортирование")) {
                        if (!var14.contains("телепортирован")) {
                            if (var14.contains("отменен")) {
                                ((AutoWardenController) var0).字棜 = false;

                                ((AutoWardenController) var0).字棝 = false;
                            } else {
                                if (var14.contains("телепортация")) {
                                    MillisTimer.resetBody(((AutoWardenController) var0).字梿);

                                    ((AutoWardenController) var0).字棜 = true;
                                    return;
                                }
                            }

                            return;
                        }
                    }

                    MillisTimer.resetBody(((AutoWardenController) var0).字检);

                    MillisTimer.resetBody(((AutoWardenController) var0).字梿);

                    ((AutoWardenController) var0).字棝 = true;

                    ((AutoWardenController) var0).字棜 = true;
                }
            }
        }
    }

    public static void $vm$0f4071ceabe97bb8(Object var0) {
        WardenChestLooter chestLooter = ((AutoWardenController) var0).chestLooter;
        MinecraftClient minecraft = MinecraftClient.getInstance();
        WardenChestLooter.cancelBody(chestLooter, minecraft);

        ClientPacketDelayBuffer.resetBody(ClientPacketDelayBuffer.INSTANCE);

        if (((AutoWardenController) var0).字棫 >= 0) {
            ((AutoWardenController) var0).字棬 = true;
            MinecraftClient minecraft2 = MinecraftClient.getInstance();
            $vm$d66e11271fc68e5e(var0, minecraft2);
        }

        WardenRouteSelector.clearSelectionBody(((AutoWardenController) var0).routeSelector);
        WardenSupplyController supplyController = ((AutoWardenController) var0).supplyController;
        MinecraftClient minecraft3 = MinecraftClient.getInstance();
        WardenSupplyController.cancelBody(supplyController, minecraft3);

        TickTaskScheduler.resetBody(((AutoWardenController) var0).字梵);

        WardenPathFallback.resetBody(((AutoWardenController) var0).字棅);

        ((AutoWardenController) var0).字棆.clear();

        ((AutoWardenController) var0).字棇 = false;

        ((AutoWardenController) var0).字棒 = (Object) null;

        ((AutoWardenController) var0).字棓 = (Object) null;

        ((AutoWardenController) var0).字棖 = (Object) null;

        ((AutoWardenController) var0).字棗 = (Object) null;

        ((AutoWardenController) var0).字棎 = (Object) null;

        BotAimController.resetBody(((AutoWardenController) var0).字棄);
        RotationController.release(var0);
    }

    public static void $vm$7f09bdc10ab329c2(Object var0, Object var1) {
        $vm$0f4071ceabe97bb8(var0);

        ((AutoWardenController) var0).字棩 = false;

        ((AutoWardenController) var0).字棭 = (Object) null;

        boolean mayfly = ((MinecraftClient) var1).player.getAbilities().allowFlying;
        ((AutoWardenController) var0).字梴 = mayfly;

        if (((AutoWardenController) var0).字棚) {
            ((AutoWardenController) var0).字棚 = false;
            $vm$b2886f87a808c8be(var0);
        }
    }

    public static int $vm$42389daaa1707e7d(Object var0, Object var1) {
        Integer var14 = ((AutoWardenController) var0).字棯;

        if (!((List) var1).contains(var14)) {
            int var16 = AnarchyServerContext.anarchy();
            Integer var17 = var16;

            if (!((List) var1).contains(var17)) {
                Object first = ((List) var1).getFirst();

                var16 = (Integer) first;
            }

            ((AutoWardenController) var0).字棯 = var16;
        }

        return ((AutoWardenController) var0).字棯;
    }

    public static Object $vm$1aa4db5928877fb7(Object var0) {
        return ((AutoWardenController) var0).字棖;
    }

    public static boolean $vm$b945dd4d14e6de1d(Object var0, Object var1, int var2) {
        if (!(((AutoWardenController) var0).字森 > 0)) return false;
        if (var2 >= 0) {
            int var16 = ((AutoWardenController) var0).字森;
            if (var2 != var16) {
                return false;
            }
        }
        ClassInitialization.ensureInitialized(Vec3d.class);
        Vec3d vec3 = new Vec3d(0.5, 90.0, 0.5);
        if (!(!((Vec3d) var1).equals(vec3))) return false;
        if (((AutoWardenController) var0).字棠) {
            if (((AutoWardenController) var0).字棡) {
                ((AutoWardenController) var0).字棶 = var1;

                MillisTimer.resetBody(((AutoWardenController) var0).字梸);
                return true;
            }
        }
        AutoWardenController.ServiceTask var30 = ((AutoWardenController) var0).字棙;
        AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
        if (!(var30 != none)) return false;
        if (!(!((AutoWardenController) var0).字棚)) return false;
        if (!((AutoWardenController) var0).字棛) return false;
        ((AutoWardenController) var0).字棟 = var1;
        MillisTimer.resetBody(((AutoWardenController) var0).字梸);
        return true;
    }

    public static void $vm$7cc950c389759a8c(Object var0, Object var1) {
        boolean var24;
        label69:
        {
            if (((MinecraftClient) var1).player != null) {
                if (((AutoWardenController) var0).字棒 != null) {
                    Vec3d var16 = ((MinecraftClient) var1).player.getEntityPos();
                    Object var17 = ((AutoWardenController) var0).字棓;
                    Object var18;
                    if (var17 == null) {
                        var18 = ((AutoWardenController) var0).字棒;
                    } else {
                        var18 = ((AutoWardenController) var0).字棓;
                    }

                    double var19 = var16.squaredDistanceTo((Vec3d) var18);

                    int var23 =
                            var19 != 4.0
                                    ? (!Double.isNaN(var19) && !Double.isNaN(4.0)
                                            ? Double.compare(var19, 4.0)
                                            : 1)
                                    : 0;
                    if (var23 < 0) {
                        var24 = true;
                        break label69;
                    }
                }
            }

            var24 = false;
        }

        boolean var30;
        label55:
        {
            if (((AutoWardenController) var0).字棖 != null) {
                if (((AutoWardenController) var0).字棗 == null) {
                    WardenRouteSelector routeSelector = ((AutoWardenController) var0).routeSelector;
                    Object var28 = ((AutoWardenController) var0).字棖;

                    if (WardenRouteSelector.$vm$7287ca6708ee56fa(routeSelector, var28)) {
                        var30 = true;
                        break label55;
                    }
                }
            }

            var30 = false;
        }

        if (((AutoWardenController) var0).字棖 != null) {
            ClientPlayerEntity player = ((MinecraftClient) var1).player;
            label48:
            if (player != null) {
                if (!var30) {
                    if (((AutoWardenController) var0).字棗 == null || !var24) {
                        break label48;
                    }
                }

                if (!WardenChestLooter.activeBody(((AutoWardenController) var0).chestLooter)) {
                    if (TickTaskScheduler.isEmptyBody(((AutoWardenController) var0).字梵)) {
                        if (!WardenSupplyController.$vm$408aab0d906ce8ff(
                                ((AutoWardenController) var0).supplyController)) {
                            BotAimController var41 = ((AutoWardenController) var0).字棄;
                            Object var42 = ((AutoWardenController) var0).字棗;
                            Object var43;
                            if (var42 == null) {
                                var43 = ((AutoWardenController) var0).字棖;
                            } else {
                                var43 = ((AutoWardenController) var0).字棗;
                            }

                            BotAimController.targetBody(var41, var1, var43);
                            return;
                        }
                    }
                }
            }
        }

        BotAimController.pauseBody(((AutoWardenController) var0).字棄);
    }

    public static void $vm$08f46b88cd4397b1(Object var0, boolean var1) {
        boolean var11 = var1;
        PlayerAbilities abilities = ((ClientPlayerEntity) var0).getAbilities();

        if (!abilities.allowFlying) {
            abilities.allowFlying = true;
        }

        if (!abilities.flying) {
            if (var11) {
                if (((ClientPlayerEntity) var0).isOnGround()) {
                    ((ClientPlayerEntity) var0).jump();
                }
            }

            abilities.flying = true;
            ((ClientPlayerEntity) var0).sendAbilitiesUpdate();
        }

        ((ClientPlayerEntity) var0).onLanding();
    }

    public static void $vm$0c1bb497b621234c(Object var0) {
        Object var10 = var0;
        ScreenHandler containerMenu = ((ClientPlayerEntity) var0).currentScreenHandler;
        PlayerScreenHandler inventoryMenu = ((ClientPlayerEntity) var0).playerScreenHandler;
        if (containerMenu == inventoryMenu) {
            int var13 = 36;

            while (true) {
                if (var13 >= 45) {
                    return;
                }

                ItemStack item = ((ClientPlayerEntity) var10).playerScreenHandler.getSlot(var13).getStack();

                if (!item.isEmpty()) {
                    ComponentType equippable = DataComponentTypes.EQUIPPABLE;

                    if (!item.contains(equippable)) {
                        int stateId = ((ClientPlayerEntity) var10).playerScreenHandler.getRevision();

                        SlotActionType quickMove = SlotActionType.QUICK_MOVE;
                        ContainerClickPackets.sendClickWithState(
                                (ClientPlayerEntity) var10, (byte) 0, stateId, var13, (byte) 0, quickMove);
                    }
                }

                var13++;
            }
        }
    }

    public static Object $vm$0c6f0261a4cc5349(Object var0, Object var1) {
        BlockState blockState = ((MinecraftClient) var0).world.getBlockState((BlockPos) var1);
        ClientWorld level = ((MinecraftClient) var0).world;
        VoxelShape shape = blockState.getOutlineShape(level, (BlockPos) var1);

        if (shape.isEmpty()) {
            return null;
        } else {
            Box var23 = shape.getBoundingBox().offset((BlockPos) var1).contract(0.1);

            Vec3d eyePosition = ((MinecraftClient) var0).player.getEyePos();
            return InteractionPositionCandidates.closestPoint(var23, eyePosition);
        }
    }

    public static boolean $vm$10b34e64ed592cb8(Object var0, Object var1, Object var2) {
        boolean var14 = ((AutoWardenController) var0).字棢;
        boolean var15;
        var15 = var14 && var2 != null;

        return var15;
    }

    public static Object $vm$1509734e5a1f0494(Object var0, Object var1) {
        Object var11 = var0;

        Mutable var14 = ((ClientPlayerEntity) var1).getBlockPos().mutableCopy();
        int var15 = 0;

        while (true) {
            if (var15 >= 64) {
                break;
            }

            int y = var14.getY();

            int minY = ((MinecraftClient) var11).world.getBottomY();
            if (y <= minY) {
                break;
            }

            var14.move((byte) 0, (byte) -1, (byte) 0);

            BlockState blockState = ((MinecraftClient) var11).world.getBlockState(var14);
            ClientWorld level = ((MinecraftClient) var11).world;
            VoxelShape collisionShape = blockState.getCollisionShape(level, var14);

            if (!collisionShape.isEmpty()) {
                ClassInitialization.ensureInitialized(Vec3d.class);
                double x = ((ClientPlayerEntity) var1).getX();

                double y2 = var14.getY();
                Axis y3 = Axis.Y;
                double var34 = collisionShape.getMax(y3);
                double var36 = y2 + var34;
                double z = ((ClientPlayerEntity) var1).getZ();
                return new Vec3d(x, var36, z);
            }

            var15++;
        }

        return ((ClientPlayerEntity) var1).getEntityPos();
    }

    public static void $vm$346145a743990f1d(Object var0, Object var1, int var2, Object var3) {
        Object positionResult = WardenHome.positionBody(var3);

        double var19 = ((MinecraftClient) var1).player.squaredDistanceTo((Vec3d) positionResult);
        ClientPlayerEntity player = ((MinecraftClient) var1).player;
        boolean var22 = $vm$10b34e64ed592cb8(var0, player, positionResult);
        double var23;
        if (var22) {
            var23 = 4.0;
        } else {
            var23 = 1.0;
        }

        int var25 =
                var19 != var23
                        ? (!Double.isNaN(var19) && !Double.isNaN(var23)
                                ? Double.compare(var19, var23)
                                : -1)
                        : 0;
        if (var25 > 0) {
            $vm$56e2e22de9d783c3(var0, var1, positionResult);

            ((AutoWardenController) var0).字棷 = "Возврат с добычей на точку";
        } else {
            WardenHomeDiscovery.cancelBody(((AutoWardenController) var0).homeDiscovery);

            WardenAnarchySwitcher.cancelBody(((AutoWardenController) var0).anarchySwitcher);

            WardenExitController.$vm$123e9e5850f2a542(
                    ((AutoWardenController) var0).exitController, var2, positionResult);

            Vec3d var31 = ((MinecraftClient) var1).player.getEntityPos();
            ((AutoWardenController) var0).字棒 = var31;
            ClientPlayerEntity player2 = ((MinecraftClient) var1).player;

            float yawResult =
                    LookRotation.yawBody(RotationController.$vm$39a02dc4d66494b9(player2));

            RotationController.方彼(player2, yawResult, 90.0F, (byte) 3);
            TickTaskScheduler var38 = ((AutoWardenController) var0).字梵;
            Runnable var39 = 収籗价((AutoWardenController) var0, (MinecraftClient) var1, player2);

            TickTaskScheduler.enqueueAfterBody(var38, var39, (byte) 0);

            ((AutoWardenController) var0).字棷 = "Оставляю ресурсы на точке и выхожу через /hub";
        }
    }

    public static void $vm$4111da08b5e6b254(Object var0, Object var1) {
        Object var12 = var1;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = ((ClientPlayerEntity) var1).getEquippedStack(chest);
        Item elytra = Items.ELYTRA;

        if (!itemBySlot.isOf(elytra)) {
            int var17 = 9;

            while (true) {
                if (var17 >= 45) {
                    return;
                }

                ItemStack item = ((ClientPlayerEntity) var12).playerScreenHandler.getSlot(var17).getStack();
                Item elytra2 = Items.ELYTRA;

                if (item.isOf(elytra2)) {
                    if (!item.willBreakNextUse()) {
                        Runnable var26 = 摋匰荣((MinecraftClient) var0, var17, (ClientPlayerEntity) var12);
                        InventoryTransactions.run((MinecraftClient) var0, var26);
                        return;
                    }
                }

                var17++;
            }
        }
    }

    public static void $vm$446c2ff14534fcde(Object var0) {
        AutoWardenController.ServiceTask supply = AutoWardenController.ServiceTask.supply;
        ((AutoWardenController) var0).字棙 = supply;

        ((AutoWardenController) var0).字棚 = false;
        $vm$b2886f87a808c8be(var0);

        MillisTimer.resetBody(((AutoWardenController) var0).字梾);

        WardenHomeDiscovery.cancelBody(((AutoWardenController) var0).homeDiscovery);
    }

    public static void $vm$75fc4feac4a5bafb(Object var0, Object var1, Object var2, Object var3) {
        WardenSupplyController supplyController = ((AutoWardenController) var0).supplyController;
        boolean var18 = ((AutoWardenController) var0).字梴;
        WardenSupplyController.$vm$4c1cbce5b492d164(supplyController, var1, var2, var3, var18);

        Object var21 =
                WardenSupplyController.$vm$2e57a62d566a1f94(
                        ((AutoWardenController) var0).supplyController);
        ((AutoWardenController) var0).字棒 = var21;

        Object statusResult =
                WardenSupplyController.statusBody(((AutoWardenController) var0).supplyController);
        ((AutoWardenController) var0).字棷 = (String) statusResult;

        Object targetResult =
                WardenSupplyController.targetBody(((AutoWardenController) var0).supplyController);
        if (targetResult != null) {
            Vec3d var28 = Vec3d.ofCenter(((BlockPos) targetResult).up());
            ((AutoWardenController) var0).字棖 = var28;
            Object var29 = $vm$0c6f0261a4cc5349(var1, targetResult);
            ((AutoWardenController) var0).字棗 = var29;
        }

        Object var31 =
                WardenSupplyController.$vm$3bb6af00a470f58e(
                        ((AutoWardenController) var0).supplyController);
        if (var31 != null) {
            Object var32 = $vm$0c6f0261a4cc5349(var1, var31);
            if (var32 != null) {
                LookRotation var35 =
                        LookRotation.between(
                                ((MinecraftClient) var1).player.getEyePos(), (Vec3d) var32);
                double var36 = $vm$e3d31b56857c6453(var1);

                $vm$89da9322136e25b3(var0, var1, var35, (byte) 2);
                TickTaskScheduler var39 = ((AutoWardenController) var0).字梵;
                Runnable var40 =
                        芛綀艂(
                                (AutoWardenController) var0,
                                (MinecraftClient) var1,
                                var35,
                                (BlockPos) var31,
                                var36);

                TickTaskScheduler.enqueueAfterBody(var39, var40, (byte) 0);
            }
        }

        if (WardenSupplyController.completeBody(((AutoWardenController) var0).supplyController)) {
            boolean var47;
            label31:
            {
                Mode deposit = Mode.deposit;
                if (var3 == deposit) {
                    if (WardenSupplyController.$vm$aa87daeef66ccf48(
                            ((AutoWardenController) var0).supplyController)) {
                        var47 = true;
                        break label31;
                    }
                }

                var47 = false;
            }

            WardenSupplyController.cancelBody(((AutoWardenController) var0).supplyController, var1);
            if (var47) {
                $vm$446c2ff14534fcde(var0);
                int supply_anarchyResult = WardenRouteConfig.supply_anarchyBody(var2);

                String var51 =
                        Concatenation.join(
                                "Ресурсы закончились, переход на анархию снабжения ",
                                supply_anarchyResult);
                ((AutoWardenController) var0).字棷 = var51;
            } else {
                AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
                ((AutoWardenController) var0).字棙 = none;

                ((AutoWardenController) var0).字棚 = false;
                $vm$b2886f87a808c8be(var0);

                ((AutoWardenController) var0).字棥 = true;
                $vm$b06803bbd220aeae(var0);
                Mode supply = Mode.supply;
                String var58;
                if (var3 == supply) {
                    int anarchyResult = WardenRouteConfig.anarchyBody(var2);

                    var58 =
                            Concatenation.join(
                                    "Снабжение получено, возврат на анархию ", anarchyResult);
                } else {
                    var58 = "Добыча сложена, возврат на варден";
                }

                ((AutoWardenController) var0).字棷 = var58;
            }
        }
    }

    public static void $vm$89da9322136e25b3(Object var0, Object var1, Object var2, int var3) {
        Object var18 = RotationController.$vm$39a02dc4d66494b9(((MinecraftClient) var1).player);

        Object var21 = ((SimpleOption) ((MinecraftClient) var1).options.getMouseSensitivity()).getValue();

        double var23 = (Double) var21;
        Object quantizedResult = LookRotation.quantizedBody(var2, var18, var23);
        ClientPlayerEntity player = ((MinecraftClient) var1).player;
        float yawResult = LookRotation.yawBody(quantizedResult);
        float pitchResult = LookRotation.pitchBody(quantizedResult);
        RotationController.setOwnedRotation(var0, player, yawResult, pitchResult, var3);
    }

    public static void $vm$b06803bbd220aeae(Object var0) {
        ((AutoWardenController) var0).字棠 = true;
        $vm$c7f0356d4f1a2ece(var0);

        WardenHomeDiscovery.cancelBody(((AutoWardenController) var0).homeDiscovery);
    }

    public static void $vm$b2886f87a808c8be(Object var0) {
        ((AutoWardenController) var0).字棛 = false;

        ((AutoWardenController) var0).字棜 = false;

        ((AutoWardenController) var0).字棝 = false;

        ((AutoWardenController) var0).字棞 = (Object) null;

        ((AutoWardenController) var0).字棟 = (Object) null;
    }

    public static void $vm$c28c450b53686fa9(Object var0, Object var1, Object var2, int var3) {
        int anarchyResult = WardenRouteConfig.anarchyBody(var2);
        if (var3 != anarchyResult) {
            $vm$c7f0356d4f1a2ece(var0);
            WardenAnarchySwitcher anarchySwitcher = ((AutoWardenController) var0).anarchySwitcher;
            int anarchyResult2 = WardenRouteConfig.anarchyBody(var2);
            WardenAnarchySwitcher.requestBody(anarchySwitcher, anarchyResult2);
            int anarchyResult3 = WardenRouteConfig.anarchyBody(var2);

            String var22 = Concatenation.join("Возвращаюсь на анархию ", anarchyResult3);
            ((AutoWardenController) var0).字棷 = var22;
        } else {
            label83:
            {
                if (((AutoWardenController) var0).字棡) {
                    if (((AutoWardenController) var0).字棶 != null) {
                        if (MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梸, 50L)) {
                            if (((AutoWardenController) var0).字棨) {
                                long timestampMillisResult =
                                        MillisTimer.timestampMillisBody(
                                                ((AutoWardenController) var0).字梸);

                                long timestampMillisResult2 =
                                        MillisTimer.timestampMillisBody(
                                                ((AutoWardenController) var0).字梼);

                                if (Long.compare(
                                                Math.abs(
                                                        timestampMillisResult
                                                                - timestampMillisResult2),
                                                1500L)
                                        <= 0) {
                                    break label83;
                                }
                            }

                            Box var44 = ((AutoWardenController) var0).worldState.字榀;
                            Object var45 = ((AutoWardenController) var0).字棶;

                            if (var44.contains((Vec3d) var45)) {
                                break label83;
                            }
                        }
                    }
                }

                if (!((AutoWardenController) var0).字棤) {
                    if (!((AutoWardenController) var0).字棥) {
                        if (!((AutoWardenController) var0).字棡) {
                            if (!WardenExitController.$vm$09965bad48a4d74f(
                                    ((AutoWardenController) var0).exitController)) {
                                if (MillisTimer.hasElapsedBody(
                                        ((AutoWardenController) var0).anarchySwitcher.字浆, 100L)) {
                                    Box var75 = ((AutoWardenController) var0).worldState.字榀;

                                    Box boundingBox = ((MinecraftClient) var1).player.getBoundingBox();

                                    if (var75.intersects(boundingBox)) {
                                        Stream var81 =
                                                ((List)
                                                                WardenWorldState.homesBody(
                                                                        ((AutoWardenController)
                                                                                        var0)
                                                                                .worldState,
                                                                        var3))
                                                        .stream();
                                        Predicate var82 = 闩櫠肌((WardenRouteConfig) var2);

                                        if (var81.anyMatch(var82)) {
                                            ((AutoWardenController) var0).字棠 = false;
                                            $vm$c7f0356d4f1a2ece(var0);

                                            MillisTimer.resetBody(((AutoWardenController) var0).字梳);

                                            WardenRouteSelector.clearSelectionBody(
                                                    ((AutoWardenController) var0).routeSelector);

                                            ((AutoWardenController) var0).字棷 =
                                                    "Уже в регионе Warden, /home не нужен";
                                            return;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (((AutoWardenController) var0).字棡) {
                    if (((AutoWardenController) var0).字棧) {
                        if (MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梻, 12000L)) {
                            ((AutoWardenController) var0).字棧 = false;

                            ((AutoWardenController) var0).字棨 = false;
                        }
                    }
                }

                boolean elapsed =
                        MillisTimer.hasElapsedBody(
                                ((AutoWardenController) var0).anarchySwitcher.字浆, 100L);
                label65:
                if (elapsed) {
                    if (((AutoWardenController) var0).字棡) {
                        if (((AutoWardenController) var0).字棧) {
                            break label65;
                        }

                        if (!MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梺, 900L)) {
                            break label65;
                        }
                    }

                    if (!((AutoWardenController) var0).字棡) {
                        MillisTimer.resetBody(((AutoWardenController) var0).字梷);
                    }

                    Object warden_homeResult = WardenRouteConfig.warden_homeBody(var2);

                    String var111 = Concatenation.join("home ", warden_homeResult);
                    WardenCommandSender.send((MinecraftClient) var1, var111);

                    ((AutoWardenController) var0).字棡 = true;

                    ((AutoWardenController) var0).字棶 = (Object) null;

                    MillisTimer.resetBody(((AutoWardenController) var0).字梺);
                }

                if (((AutoWardenController) var0).字棡) {
                    if (MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梷, 45000L)) {
                        Consumer onMessage = ((AutoWardenController) var0).onMessage;
                        Object warden_homeResult2 = WardenRouteConfig.warden_homeBody(var2);

                        String var123 =
                                Concatenation.join(
                                        "Сервер не подтвердил /home ", warden_homeResult2);
                        onMessage.accept(var123);
                        return;
                    }
                }

                Object warden_homeResult3 = WardenRouteConfig.warden_homeBody(var2);

                String var126 = Concatenation.join("Возвращаюсь через /home ", warden_homeResult3);
                ((AutoWardenController) var0).字棷 = var126;
                return;
            }

            WardenWorldState worldState = ((AutoWardenController) var0).worldState;
            ClassInitialization.ensureInitialized(WardenHome.class);
            Object warden_homeResult4 = WardenRouteConfig.warden_homeBody(var2);
            Object var49 = ((AutoWardenController) var0).字棶;
            ClassInitialization.ensureInitialized(MillisTimer.class);
            MillisTimer millisTimer = new MillisTimer();
            WardenHome wardenHome =
                    new WardenHome((String) warden_homeResult4, (Vec3d) var49, var3, millisTimer);
            WardenWorldState.register_homeBody(worldState, wardenHome);

            ((AutoWardenController) var0).字棠 = false;

            ((AutoWardenController) var0).字棤 = false;

            ((AutoWardenController) var0).字棥 = false;
            $vm$c7f0356d4f1a2ece(var0);

            MillisTimer.resetBody(((AutoWardenController) var0).字梳);

            WardenRouteSelector.clearSelectionBody(((AutoWardenController) var0).routeSelector);

            if (!((AutoWardenController) var0).字棦) {
                ((AutoWardenController) var0).字棦 = true;

                WardenCommandSender.send((MinecraftClient) var1, "modifiers");
            }

            if (WardenExitController.$vm$09965bad48a4d74f(
                    ((AutoWardenController) var0).exitController)) {
                WardenExitController.$vm$d11db428dc300bef(
                        ((AutoWardenController) var0).exitController);
            }

            ((AutoWardenController) var0).字棷 = "Возврат на точку подтверждён";
        }
    }

    public static void $vm$c7f0356d4f1a2ece(Object var0) {
        ((AutoWardenController) var0).字棡 = false;

        ((AutoWardenController) var0).字棧 = false;

        ((AutoWardenController) var0).字棨 = false;

        ((AutoWardenController) var0).字棶 = (Object) null;
    }

    public static boolean $vm$d66e11271fc68e5e(Object var0, Object var1) {
        ClientPlayerEntity player = ((MinecraftClient) var1).player;

        if (((AutoWardenController) var0).字棫 >= 0 && player != null) {
            Object var15 = ((AutoWardenController) var0).字棪;
            if (player == var15) {
                if (player.isAlive()) {
                    EquipmentSlot chest = EquipmentSlot.CHEST;

                    if (!player.getEquippedStack(chest).isEmpty()) {
                        EquipmentSlot chest2 = EquipmentSlot.CHEST;
                        ItemStack itemBySlot = player.getEquippedStack(chest2);
                        Item elytra = Items.ELYTRA;

                        if (!itemBySlot.isOf(elytra)) return false;
                        ((AutoWardenController) var0).字棫 = -1;
                        ((AutoWardenController) var0).字棪 = (Object) null;
                        ((AutoWardenController) var0).字棬 = false;
                        return true;
                    }

                    int var33 = ((AutoWardenController) var0).字棫;

                    ItemStack item = player.playerScreenHandler.getSlot(var33).getStack();
                    Item elytra2 = Items.ELYTRA;

                    if (!item.isOf(elytra2)) {
                        return false;
                    }

                    Runnable var41 = 傤釉吡((MinecraftClient) var1, var33);

                    if (!InventoryTransactions.run((MinecraftClient) var1, var41)) {
                        return false;
                    }

                    ((AutoWardenController) var0).字棫 = -1;

                    ((AutoWardenController) var0).字棪 = (Object) null;

                    ((AutoWardenController) var0).字棬 = false;
                    return true;
                }
            }
        }

        ((AutoWardenController) var0).字棫 = -1;

        ((AutoWardenController) var0).字棪 = (Object) null;

        ((AutoWardenController) var0).字棬 = false;
        return false;
    }

    public static void $vm$d6f5c80d56eee655(Object var0) {
        AutoWardenController.ServiceTask deposit = AutoWardenController.ServiceTask.deposit;
        ((AutoWardenController) var0).字棙 = deposit;

        ((AutoWardenController) var0).字棚 = false;
        $vm$b2886f87a808c8be(var0);

        MillisTimer.resetBody(((AutoWardenController) var0).字梾);

        WardenHomeDiscovery.cancelBody(((AutoWardenController) var0).homeDiscovery);
    }

    public static double $vm$e3d31b56857c6453(Object var0) {
        double var14 = ((MinecraftClient) var0).player.getBlockInteractionRange();
        return Math.min(4.5, var14);
    }

    public static void $vm$e9723fdb0bb894f2(Object var0, Object var1, int var2, int var3) {
        if (var3 != var2) {
            $vm$344ee23b0ad8c358(var0, var2);
        } else {
            Object var17 = ((AutoWardenController) var0).字棎;
            Entry var18;
            if (var17 == null) {
                var18 = null;
            } else {
                Object var19 = $vm$a2b497e4c01a58ad(var0, var3);
                Predicate var20 = 駿溏蛇((AutoWardenController) var0, var3);

                Object var24 = ((Stream) var19).filter(var20).findFirst().orElse((Object) null);
                var18 = (Entry) var24;
            }

            Entry var25;
            var25 = null;
            label135:
            if (var18 != null) {
                Object var26 = var18.getValue();

                float secondsUntilOpeningResult =
                        WardenChestState.secondsUntilOpeningBody((WardenChestState) var26);
                Object var29 = $vm$a2b497e4c01a58ad(var0, var3);
                Predicate var30 = 璫荘憌(var18, secondsUntilOpeningResult);
                boolean var31 = ((Stream) var29).anyMatch(var30);

                int var33 =
                        secondsUntilOpeningResult != 8.0F
                                ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(8.0F)
                                        ? Float.compare(secondsUntilOpeningResult, 8.0F)
                                        : 1)
                                : 0;
                if (var33 >= 0) {
                    int var35 =
                            secondsUntilOpeningResult != 45.0F
                                    ? (!Float.isNaN(secondsUntilOpeningResult)
                                                    && !Float.isNaN(45.0F)
                                            ? Float.compare(secondsUntilOpeningResult, 45.0F)
                                            : 1)
                                    : 0;
                    if (var35 >= 0 || var31) {
                        break label135;
                    }
                }

                var25 = var18;
            }

            if (var25 == null) {
                ((AutoWardenController) var0).字棎 = (Object) null;

                Vec3d var38 = ((MinecraftClient) var1).player.getEntityPos();

                double var45 = ((AutoWardenController) var0).字棵 * 20.0;
                double var47 = Math.max(0.1, var45);
                Object var49 = $vm$a2b497e4c01a58ad(var0, var3);
                Predicate var50 = 瀢潩烸();
                Stream var51 = ((Stream) var49).filter(var50);

                Comparator var53 = Comparator.comparingDouble(拝毗魢(var38, var47));

                Object var56 = var51.min(var53).orElse((Object) null);
                var25 = (Entry) var56;
            }

            int var57 = ((AutoWardenController) var0).字棫;
            label112:
            if (var57 >= 0) {
                if (var25 != null) {
                    if (((AutoWardenController) var0).字棎 != null) {
                        Object var59 = ((AutoWardenController) var0).字棎;
                        Object key = var25.getKey();
                        Vec3d var61 = (Vec3d) key;

                        if (WardenApproachSession.matchesBody(var59, var61, var3)) {
                            break label112;
                        }
                    }
                }

                if (!$vm$d66e11271fc68e5e(var0, var1)) {
                    ((AutoWardenController) var0).字棬 = true;

                    ((AutoWardenController) var0).字棷 = "Надеваю элитры после осмотра сундука";
                    return;
                }
            }

            if (var25 != null) {
                WardenRouteSelector.clearSelectionBody(((AutoWardenController) var0).routeSelector);
                $vm$2745edd28d30acaa(var0, var1, var25);
            } else {
                Box var68 = ((AutoWardenController) var0).worldState.字榀;

                Box boundingBox = ((MinecraftClient) var1).player.getBoundingBox();

                if (!var68.intersects(boundingBox)) {
                    ((AutoWardenController) var0).字棷 = "Подойди к региону Warden";
                } else {
                    if (WardenRouteSelector.completedCyclesBody(
                                    ((AutoWardenController) var0).routeSelector, var3)
                            > 0) {
                        Set var76 = ((AutoWardenController) var0).字棱;
                        Integer var77 = var3;
                        var76.add(var77);
                        Object var78 = $vm$a2b497e4c01a58ad(var0, var3);
                        Predicate var79 = 淖煱巫();
                        Stream var80 = ((Stream) var78).filter(var79);
                        ToDoubleFunction var81 = 屣聿嫹();

                        OptionalDouble var83 = var80.mapToDouble(var81).min();
                        double maxValue = Float.MAX_VALUE;

                        float var88 = (float) var83.orElse(maxValue);

                        if ($vm$86453b1d2542f861(var0, var3, var88, true)) {
                            return;
                        }
                    }

                    WardenRouteSelector routeSelector = ((AutoWardenController) var0).routeSelector;
                    WardenWorldState worldState = ((AutoWardenController) var0).worldState;

                    Vec3d var93 = ((MinecraftClient) var1).player.getEntityPos();
                    Object nextResult =
                            WardenRouteSelector.nextBody(routeSelector, worldState, var3, var93);
                    if (nextResult != null) {
                        Object chestResult = WardenChestRoute.chestBody(nextResult);
                        ((AutoWardenController) var0).字棖 = chestResult;

                        Object aimPositionResult =
                                WardenRouteSelector.aimPositionBody(
                                        ((AutoWardenController) var0).routeSelector);
                        $vm$56e2e22de9d783c3(var0, var1, aimPositionResult);

                        int visitedCountResult =
                                WardenRouteSelector.visitedCountBody(
                                        ((AutoWardenController) var0).routeSelector, var3);

                        int var103 = WardenChestRoutes.ROUTES.size();

                        String var106 =
                                Concatenation.join(
                                        "Обход Warden: ", visitedCountResult, "/", var103);
                        ((AutoWardenController) var0).字棷 = var106;
                    } else {
                        Object var107 = $vm$a2b497e4c01a58ad(var0, var3);
                        Predicate var108 = 颊镢秓();
                        Stream var109 = ((Stream) var107).filter(var108);

                        Comparator var111 = Comparator.comparingDouble(岂薍塙());

                        Object var114 = var109.min(var111).orElse((Object) null);
                        Entry var115 = (Entry) var114;
                        Set var116 = ((AutoWardenController) var0).字棱;
                        Integer var117 = var3;
                        var116.add(var117);
                        float var118;
                        if (var115 == null) {
                            var118 = Float.MAX_VALUE;
                        } else {
                            Object var119 = var115.getValue();

                            var118 =
                                    WardenChestState.secondsUntilOpeningBody(
                                            (WardenChestState) var119);
                        }

                        if (!$vm$27c5784ad9015e15(var0, var3, var118)) {
                            if (var115 != null) {
                                Object key2 = var115.getKey();
                                Vec3d var123 = (Vec3d) key2;
                                ((AutoWardenController) var0).字棖 = var123;
                                Object key3 = var115.getKey();

                                WardenChestRoute var126 = WardenChestRoutes.find((Vec3d) key3);
                                Vec3d var135;
                                if (var126 != null) {
                                    ClassInitialization.ensureInitialized(Vec3d.class);

                                    double x = ((Vec3d) WardenChestRoute.approachBody(var126)).x;
                                    double var130 = -25.0;

                                    double z = ((Vec3d) WardenChestRoute.approachBody(var126)).z;
                                    var135 = new Vec3d(x, var130, z);
                                } else {
                                    ClassInitialization.ensureInitialized(Vec3d.class);

                                    double x2 = ((MinecraftClient) var1).player.getX();
                                    double var139 = -25.0;

                                    double z2 = ((MinecraftClient) var1).player.getZ();
                                    var135 = new Vec3d(x2, var139, z2);
                                }

                                double var146 =
                                        ((MinecraftClient) var1).player.getEntityPos().squaredDistanceTo(var135);

                                int var150 =
                                        var146 != 1.0
                                                ? (!Double.isNaN(var146) && !Double.isNaN(1.0)
                                                        ? Double.compare(var146, 1.0)
                                                        : -1)
                                                : 0;
                                if (var150 > 0) {
                                    $vm$56e2e22de9d783c3(var0, var1, var135);
                                } else {
                                    Vec3d var152 = ((MinecraftClient) var1).player.getEntityPos();
                                    ((AutoWardenController) var0).字棒 = var152;
                                }

                                Object var153 = var115.getValue();

                                int var160 =
                                        (int)
                                                Math.ceil(
                                                        (double)
                                                                WardenChestState
                                                                        .secondsUntilOpeningBody(
                                                                                (WardenChestState)
                                                                                        var153));

                                String var163 =
                                        Concatenation.join("До открытия сундука: ", var160, " с");
                                ((AutoWardenController) var0).字棷 = var163;
                            } else {
                                double y = ((MinecraftClient) var1).player.getY();
                                double var167 = -26.0;
                                int var169 =
                                        y != var167
                                                ? (!Double.isNaN(y) && !Double.isNaN(var167)
                                                        ? Double.compare(y, var167)
                                                        : 1)
                                                : 0;
                                if (var169 < 0) {
                                    ClassInitialization.ensureInitialized(Vec3d.class);

                                    double x3 = ((MinecraftClient) var1).player.getX();
                                    double var174 = -25.0;

                                    double z3 = ((MinecraftClient) var1).player.getZ();
                                    Vec3d vec3 = new Vec3d(x3, var174, z3);
                                    $vm$56e2e22de9d783c3(var0, var1, vec3);
                                }

                                ((AutoWardenController) var0).字棷 =
                                        "Круг завершён, обновляю таймеры";
                            }
                        }
                    }
                }
            }
        }
    }

    public static void $vm$f3eb6036e712ce68(Object var0, Object var1, Object var2) {
        label86:
        {
            if (((AutoWardenController) var0).字棛) {
                if (((AutoWardenController) var0).字棟 != null) {
                    if (MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梸, 50L)) {
                        if (((AutoWardenController) var0).字棝) {
                            long timestampMillisResult =
                                    MillisTimer.timestampMillisBody(
                                            ((AutoWardenController) var0).字梸);

                            long timestampMillisResult2 =
                                    MillisTimer.timestampMillisBody(
                                            ((AutoWardenController) var0).字检);

                            if (Long.compare(
                                            Math.abs(
                                                    timestampMillisResult - timestampMillisResult2),
                                            1500L)
                                    <= 0) {
                                break label86;
                            }
                        }

                        if (((AutoWardenController) var0).字棞 != null) {
                            Object var36 = ((AutoWardenController) var0).字棟;
                            Object var37 = ((AutoWardenController) var0).字棞;
                            double var38 = ((Vec3d) var36).squaredDistanceTo((Vec3d) var37);

                            int var42 =
                                    var38 != 16.0
                                            ? (!Double.isNaN(var38) && !Double.isNaN(16.0)
                                                    ? Double.compare(var38, 16.0)
                                                    : -1)
                                            : 0;
                            if (var42 > 0) {
                                break label86;
                            }
                        }

                        Box var44 = ((AutoWardenController) var0).worldState.字榀;

                        Box boundingBox = ((MinecraftClient) var1).player.getBoundingBox();

                        if (!var44.intersects(boundingBox)) {
                            if ($vm$39de2b853d26d7f2(var1, var2)) {
                                break label86;
                            }
                        }
                    }
                }
            }

            if (((AutoWardenController) var0).字棛) {
                if (((AutoWardenController) var0).字棜) {
                    if (MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梿, 12000L)) {
                        ((AutoWardenController) var0).字棜 = false;

                        ((AutoWardenController) var0).字棝 = false;
                    }
                }
            }

            boolean elapsed =
                    MillisTimer.hasElapsedBody(
                            ((AutoWardenController) var0).anarchySwitcher.字浆, 100L);
            label60:
            if (elapsed) {
                label89:
                {
                    if (!((AutoWardenController) var0).字棛) {
                        if (MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梾, 100L)) {
                            break label89;
                        }
                    }

                    if (!((AutoWardenController) var0).字棛) {
                        break label60;
                    }

                    if (((AutoWardenController) var0).字棜) {
                        break label60;
                    }

                    if (!MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梾, 5500L)) {
                        break label60;
                    }
                }

                if (!((AutoWardenController) var0).字棛) {
                    MillisTimer.resetBody(((AutoWardenController) var0).字梽);

                    Vec3d var82 = ((MinecraftClient) var1).player.getEntityPos();
                    ((AutoWardenController) var0).字棞 = var82;
                }

                Object storage_clan_homeResult = WardenRouteConfig.storage_clan_homeBody(var2);

                String var85 = Concatenation.join("clan home ", storage_clan_homeResult);
                WardenCommandSender.send((MinecraftClient) var1, var85);

                ((AutoWardenController) var0).字棛 = true;

                ((AutoWardenController) var0).字棟 = (Object) null;

                MillisTimer.resetBody(((AutoWardenController) var0).字梾);
            }

            if (((AutoWardenController) var0).字棛) {
                if (MillisTimer.hasElapsedBody(((AutoWardenController) var0).字梽, 45000L)) {
                    Consumer onMessage = ((AutoWardenController) var0).onMessage;
                    Object storage_clan_homeResult2 = WardenRouteConfig.storage_clan_homeBody(var2);

                    String var97 =
                            Concatenation.join(
                                    "Сервер не подтвердил /clan home ", storage_clan_homeResult2);
                    onMessage.accept(var97);
                    return;
                }
            }

            Object storage_clan_homeResult3 = WardenRouteConfig.storage_clan_homeBody(var2);

            String var100 =
                    Concatenation.join("Телепорт на склад /clan home ", storage_clan_homeResult3);
            ((AutoWardenController) var0).字棷 = var100;
            return;
        }

        ((AutoWardenController) var0).字棚 = true;
        $vm$b2886f87a808c8be(var0);

        MillisTimer.resetBody(((AutoWardenController) var0).字梳);

        if (!((AutoWardenController) var0).字棦) {
            ((AutoWardenController) var0).字棦 = true;

            WardenCommandSender.send((MinecraftClient) var1, "modifiers");
        }

        ((AutoWardenController) var0).字棷 = "Прибыл на клан хом склада";
    }

    public static boolean $vm$f7cd70f38f38d781(Object var0, Object var1) {
        if (!(((AutoWardenController) var0).字棫 < 0)) return false;
        if (!(!((AutoWardenController) var0).字棬)) return false;
        ClientPlayerEntity player = ((MinecraftClient) var1).player;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = player.getEquippedStack(chest);
        Item elytra = Items.ELYTRA;
        if (itemBySlot.isOf(elytra)) {
            if (!itemBySlot.willBreakNextUse()) {
                return (!((AutoWardenController) var0).字梴)
                        && (!ClientPacketDelayBuffer.isActiveBody(ClientPacketDelayBuffer.INSTANCE))
                        && MillisTimer.hasElapsedBody(
                                ((AutoWardenController) var0).anarchySwitcher.字浆, 800L);
            }
        }
        return true;
    }

    public static void $vm$fd14062f6d27c966(
            Object var0, Object var1, Object var2, double var3, Object var5) {
        LookRotation var23 =
                LookRotation.between(((MinecraftClient) var1).player.getEyePos(), (Vec3d) var5);

        $vm$89da9322136e25b3(var0, var1, var23, (byte) 2);
        TickTaskScheduler var25 = ((AutoWardenController) var0).字梵;
        Runnable var26 =
                籛荄錪(
                        (AutoWardenController) var0,
                        (MinecraftClient) var1,
                        (BlockPos) var2,
                        (Vec3d) var5,
                        var3);

        TickTaskScheduler.enqueueAfterBody(var25, var26, (byte) 0);
    }

    public static void $vm$2745edd28d30acaa(Object var0, Object var1, Object var2) {
        ClientPlayerEntity player = ((MinecraftClient) var1).player;

        Box var17 = ((AutoWardenController) var0).worldState.字榀;
        Box boundingBox = player.getBoundingBox();

        if (!var17.intersects(boundingBox)) {
            ((AutoWardenController) var0).字棷 = "Подойди к региону Warden";
        } else {
            if (((AutoWardenController) var0).字棎 != null) {
                if (WardenApproachSession.waitingBody(((AutoWardenController) var0).字棎)) {
                    WardenPathFallback.resetProgressTimerBody(((AutoWardenController) var0).字棅);
                }
            }

            if (((AutoWardenController) var0).字棎 != null) {
                if (WardenPathFallback.hasTimedOutBody(((AutoWardenController) var0).字棅)) {
                    Object var28 = ((Entry) var2).getValue();

                    WardenChestState.$vm$611db34656f4860b((WardenChestState) var28);

                    ((AutoWardenController) var0).字棎 = (Object) null;

                    WardenPathFallback.resetBody(((AutoWardenController) var0).字棅);

                    ((AutoWardenController) var0).字棷 = "Нет пути к сундуку, пропускаю";
                    return;
                }
            }

            Object key = ((Entry) var2).getKey();

            WardenChestRoute var35 = WardenChestRoutes.find((Vec3d) key);
            Object key2 = ((Entry) var2).getKey();
            Vec3d var37 = (Vec3d) key2;
            ((AutoWardenController) var0).字棖 = var37;
            Object var38 = ((Entry) var2).getValue();

            double secondsUntilOpeningResult =
                    WardenChestState.secondsUntilOpeningBody((WardenChestState) var38);
            Object key3 = ((Entry) var2).getKey();

            BlockPos var46 = BlockPos.ofFloored((Position) key3).down();
            double var47 = $vm$e3d31b56857c6453(var1);

            if (((AutoWardenController) var0).字棎 == null) {
                Object var50 = $vm$3d307b1498f9c68e(var1, var46, var35, var47);
                ClassInitialization.ensureInitialized(WardenApproachSession.class);
                int var51 = AnarchyServerContext.anarchy();
                Object var53 = CollisionPathPlanner.$vm$0519246b7f037622(player, var35, var50);
                WardenApproachSession var54 =
                        new WardenApproachSession(var35, var51, (Vec3d) var53, (Vec3d) var50);
                ((AutoWardenController) var0).字棎 = var54;

                ((AutoWardenController) var0).字棏 = (Object) null;

                ((AutoWardenController) var0).字棑 = 0;
            } else {
                if (((MinecraftClient) var1).world.isChunkLoaded(var46)) {
                    Object var60 =
                            WardenApproachSession.approachPositionBody(
                                    ((AutoWardenController) var0).字棎);

                    double var63 = var47 - 0.05;

                    if (!$vm$5dd241302dac8d4b(var1, var46, var60, var63)) {
                        Object approachResult = WardenChestRoute.approachBody(var35);
                        Object var67 =
                                InteractionPositionCandidates.$vm$e8abfbc5cef40bf3(
                                        var1, var46, var47, approachResult);
                        if (var67 != null) {
                            Object var68 = ((AutoWardenController) var0).字棎;
                            Object var69 =
                                    CollisionPathPlanner.$vm$0519246b7f037622(player, var35, var67);
                            WardenApproachSession.updatePositionsBody(var68, var69, var67);
                        }
                    }
                }
            }

            if (!WardenApproachSession.isPathPreparedBody(((AutoWardenController) var0).字棎)) {
                if (((MinecraftClient) var1).world.isChunkLoaded(var46)) {
                    Object var74 = ((AutoWardenController) var0).字棎;
                    $vm$6e2ef3f100cbad5a(player, var35, var74);
                }
            }

            Object key4 = ((Entry) var2).getKey();
            Vec3d var76 = (Vec3d) key4;
            boolean var77 = WardenPlayers.hasNearbyOtherPlayer((MinecraftClient) var1, var76);

            Object var79 = WardenApproachSession.waitPositionBody(((AutoWardenController) var0).字棎);

            Object var81 =
                    WardenApproachSession.approachPositionBody(((AutoWardenController) var0).字棎);
            double var82 = ((Vec3d) var79).distanceTo((Vec3d) var81);

            double var88 = ((AutoWardenController) var0).字棵 * 20.0;
            double var90 = var82 / var88;
            double var102;
            if (var77) {
                double var98 = var90 + 0.35;
                double var100 = Math.max(1.15, var98);
                var102 = Math.min(1.8, var100);
            } else {
                double var108 = var90 + 0.5;
                var102 = Math.max(1.6, var108);
            }

            Object var110 = ((AutoWardenController) var0).字棎;
            Vec3d var111 = player.getEntityPos();
            Object var112 =
                    WardenApproachSession.targetBody(
                            var110, var111, secondsUntilOpeningResult, var102);

            boolean var115 =
                    WardenApproachSession.isApproachReleasedBody(((AutoWardenController) var0).字棎);
            Object var119;
            if (var115) {
                Object var117 = ((AutoWardenController) var0).字棎;
                Vec3d var118 = player.getEntityPos();
                var119 = WardenApproachSession.pathWaypointBody(var117, var118);
            } else {
                if (WardenApproachSession.waitingBody(((AutoWardenController) var0).字棎)) {
                    var119 = var112;
                } else {
                    var119 = FixedDepthRouteGeometry.nextWaypoint(player.getEntityPos(), (Vec3d) var112);
                }
            }

            ((AutoWardenController) var0).字棒 = var119;
            ((AutoWardenController) var0).字棓 = var112;

            boolean var126 =
                    WardenApproachSession.isApproachReleasedBody(((AutoWardenController) var0).字棎);
            ((AutoWardenController) var0).字棔 = var126;

            boolean waitingResult =
                    WardenApproachSession.waitingBody(((AutoWardenController) var0).字棎);
            ((AutoWardenController) var0).字棕 = waitingResult;

            if (WardenApproachSession.isApproachReleasedBody(((AutoWardenController) var0).字棎)) {
                if (!((AutoWardenController) var0).字棇) {
                    ((AutoWardenController) var0).字棆.clear();

                    ((AutoWardenController) var0).字棇 = true;

                    if (WardenApproachSession.pathBody(((AutoWardenController) var0).字棎) != null) {
                        List var137 = ((AutoWardenController) var0).字棆;

                        Object var139 =
                                WardenApproachSession.pathBody(((AutoWardenController) var0).字棎);
                        var137.addAll((Collection) var139);
                    }
                }

                Object var141 = WardenApproachSession.pathBody(((AutoWardenController) var0).字棎);
                label181:
                if (var141 == null) {
                    if (!((AutoWardenController) var0).字棆.isEmpty()) {
                        Object last = ((AutoWardenController) var0).字棆.getLast();
                        Vec3d var146 = (Vec3d) last;
                        Vec3d var147 = player.getEntityPos();
                        double var148 = var146.squaredDistanceTo(var147);

                        int var152 =
                                var148 != 1.0
                                        ? (!Double.isNaN(var148) && !Double.isNaN(1.0)
                                                ? Double.compare(var148, 1.0)
                                                : -1)
                                        : 0;
                        if (var152 < 0) {
                            break label181;
                        }
                    }

                    List var153 = ((AutoWardenController) var0).字棆;
                    Vec3d var154 = player.getEntityPos();
                    var153.add(var154);
                }
            } else {
                ((AutoWardenController) var0).字棇 = false;
                Object var156 = $vm$e621705a30af4d6a(var0, player);
                if (var156 != null) {
                    ((AutoWardenController) var0).字棒 = var156;
                    ((AutoWardenController) var0).字棓 = var156;

                    ((AutoWardenController) var0).字棕 = false;
                }
            }

            Object var158 = $vm$0c6f0261a4cc5349(var1, var46);
            if (var158 == null) {
                Vec3d var159 = player.getEntityPos();
                Vec3d var160 = Vec3d.ofCenter(var46);
                double var161 = var159.squaredDistanceTo(var160);

                int var165 =
                        var161 != 36.0
                                ? (!Double.isNaN(var161) && !Double.isNaN(36.0)
                                        ? Double.compare(var161, 36.0)
                                        : 1)
                                : 0;
                if (var165 < 0) {
                    Object var166 = ((Entry) var2).getValue();

                    WardenChestState.$vm$611db34656f4860b((WardenChestState) var166);

                    ((AutoWardenController) var0).字棎 = (Object) null;

                    ((AutoWardenController) var0).字棷 = "Сундука нет на месте, пропускаю";
                }
            } else {
                ((AutoWardenController) var0).字棗 = var158;

                boolean waitingResult2 =
                        WardenApproachSession.waitingBody(((AutoWardenController) var0).字棎);
                String var180;
                if (waitingResult2) {
                    int var176 = (int) Math.ceil(secondsUntilOpeningResult);
                    int var177 = Math.max((byte) 0, var176);

                    var180 = Concatenation.join("Жду над сундуком: ", var177, " с");
                } else {
                    if (WardenApproachSession.isApproachReleasedBody(
                            ((AutoWardenController) var0).字棎)) {
                        var180 = "Спуск к сундуку";
                    } else {
                        var180 = "Лечу над сундуком";
                    }
                }

                ((AutoWardenController) var0).字棷 = var180;

                double var185 = player.getEyePos().squaredDistanceTo((Vec3d) var158);
                double var189 = var47 * var47;
                int var191 =
                        var185 != var189
                                ? (!Double.isNaN(var185) && !Double.isNaN(var189)
                                        ? Double.compare(var185, var189)
                                        : 1)
                                : 0;
                boolean var192;
                var192 = var191 <= 0;

                boolean var194 =
                        WardenApproachSession.isApproachReleasedBody(
                                ((AutoWardenController) var0).字棎);
                label157:
                if (var194 && !var192) {
                    if (((AutoWardenController) var0).字棏 != null) {
                        Vec3d var196 = player.getEntityPos();
                        Object var197 = ((AutoWardenController) var0).字棏;
                        double var198 = var196.squaredDistanceTo((Vec3d) var197);

                        int var202 =
                                var198 != 0.25
                                        ? (!Double.isNaN(var198) && !Double.isNaN(0.25)
                                                ? Double.compare(var198, 0.25)
                                                : -1)
                                        : 0;
                        if (var202 <= 0) {
                            if (MillisTimer.hasElapsedBody(
                                    ((AutoWardenController) var0).字棐, 2500L)) {
                                MillisTimer.resetBody(((AutoWardenController) var0).字棐);

                                int var213 = ((AutoWardenController) var0).字棑 + 1;
                                ((AutoWardenController) var0).字棑 = var213;

                                if (var213 > 3) {
                                    Object var217 = ((Entry) var2).getValue();

                                    WardenChestState.$vm$611db34656f4860b(
                                            (WardenChestState) var217);

                                    ((AutoWardenController) var0).字棎 = (Object) null;

                                    ((AutoWardenController) var0).字棏 = (Object) null;

                                    ((AutoWardenController) var0).字棑 = 0;

                                    ((AutoWardenController) var0).字棷 =
                                            "Не могу подлететь к сундуку, пропускаю";
                                    return;
                                }

                                label140:
                                {
                                    Vec3d var223 = player.getEntityPos();
                                    Object var224 =
                                            InteractionPositionCandidates.$vm$e8abfbc5cef40bf3(
                                                    var1, var46, var47, var223);
                                    if (var224 != null) {
                                        Object var226 =
                                                WardenApproachSession.approachPositionBody(
                                                        ((AutoWardenController) var0).字棎);

                                        if (!((Vec3d) var224).equals(var226)) {
                                            Object var228 = ((AutoWardenController) var0).字棎;

                                            Object var230 =
                                                    WardenApproachSession.waitPositionBody(
                                                            ((AutoWardenController) var0).字棎);
                                            WardenApproachSession.updatePositionsBody(
                                                    var228, var230, var224);
                                            break label140;
                                        }
                                    }

                                    WardenApproachSession.clearPathBody(
                                            ((AutoWardenController) var0).字棎);
                                }

                                ((AutoWardenController) var0).字棷 = "Перестраиваю путь к сундуку";
                            }
                            break label157;
                        }
                    }

                    Vec3d var203 = player.getEntityPos();
                    ((AutoWardenController) var0).字棏 = var203;

                    MillisTimer.resetBody(((AutoWardenController) var0).字棐);
                } else {
                    ((AutoWardenController) var0).字棏 = (Object) null;
                }

                Object var234 = ((Entry) var2).getValue();

                if (WardenChestState.$vm$98f6d2d71110bebf((WardenChestState) var234) && var192) {
                    ((AutoWardenController) var0).字棷 = "Открытие сундука";
                    Vec3d var238 = player.getEntityPos();
                    ((AutoWardenController) var0).字棒 = var238;
                    Object var240 = ((AutoWardenController) var0).字棒;
                    ((AutoWardenController) var0).字棓 = var240;

                    if (((AutoWardenController) var0).字棫 < 0) {
                        EquipmentSlot chest = EquipmentSlot.CHEST;
                        ItemStack itemBySlot = player.getEquippedStack(chest);
                        Item elytra = Items.ELYTRA;

                        if (itemBySlot.isOf(elytra)) {
                            if (!$vm$af23519ac4c4e66f(var0, var1)) {
                                return;
                            }
                        }
                    }

                    diadlo.module.impl.movement.InventoryWalk inventoryMoveModule =
                            diadlo.Diadlo.get == null || diadlo.Diadlo.get.manager == null ? null : diadlo.Diadlo.get.manager.get(diadlo.module.impl.movement.InventoryWalk.class);
                    if (inventoryMoveModule != null) {
                        if (inventoryMoveModule.hasPendingInventoryClicks()) {
                            ((AutoWardenController) var0).字棷 = "Жду снятия элитр на сервере";
                            return;
                        }
                    }

                    ContainerClickPackets.closeContainer(player, (byte) 0);
                    WardenChestLooter chestLooter = ((AutoWardenController) var0).chestLooter;
                    Object key5 = ((Entry) var2).getKey();
                    Vec3d var256 = (Vec3d) key5;
                    int var257 = AnarchyServerContext.anarchy();
                    Object var258 = ((Entry) var2).getValue();

                    int openingCycleResult =
                            WardenChestState.openingCycleBody((WardenChestState) var258);
                    WardenChestLooter.startBody(chestLooter, var256, var257, openingCycleResult);

                    ClientPacketDelayBuffer.set_delayBody(
                            ClientPacketDelayBuffer.INSTANCE, (short) 500);
                    $vm$fd14062f6d27c966(var0, var1, var46, var47, var158);
                }
            }
        }
    }

    public static boolean $vm$27c5784ad9015e15(Object var0, int var1, float var2) {
        return $vm$86453b1d2542f861(var0, var1, var2, true);
    }

    public static void $vm$344ee23b0ad8c358(Object var0, int var1) {
        ((AutoWardenController) var0).字棥 = true;
        $vm$b06803bbd220aeae(var0);

        String var15 = Concatenation.join("Переход на анархию ", var1);
        ((AutoWardenController) var0).字棷 = var15;
    }

    public static boolean $vm$39de2b853d26d7f2(Object var0, Object var1) {
        boolean[] var14 = new boolean[1];

        var14[0] = false;
        ClientWorld level = ((MinecraftClient) var0).world;

        List var19 = LoadedChunkIndex.blockEntities(((MinecraftClient) var0).world);

        Vec3d var21 = ((MinecraftClient) var0).player.getEntityPos();
        BiConsumer var22 = 鄺辭镈((WardenRouteConfig) var1, var14);
        ContainerSignScanner.scan(level, var19, var21, var22);

        return var14[0];
    }

    public static void $vm$56e2e22de9d783c3(Object var0, Object var1, Object var2) {
        ((AutoWardenController) var0).字棇 = false;
        ClientPlayerEntity player = ((MinecraftClient) var1).player;
        Object var17 = $vm$e621705a30af4d6a(var0, player);
        if (var17 != null) {
            ((AutoWardenController) var0).字棒 = var17;
            ((AutoWardenController) var0).字棓 = var17;
        } else {
            Vec3d var20 =
                    FixedDepthRouteGeometry.nextWaypoint(
                            ((MinecraftClient) var1).player.getEntityPos(), (Vec3d) var2);
            ((AutoWardenController) var0).字棒 = var20;
            ((AutoWardenController) var0).字棓 = var2;
        }
    }

    public static boolean $vm$86453b1d2542f861(Object var0, int var1, float var2, boolean var3) {
        Object var16 = var0;
        int var13 = var1;
        boolean var15 = var3;

        if (((AutoWardenController) var0).字棰.size() < 2) {
            return false;
        } else {
            int var21 = -1;
            float maxValue = Float.MAX_VALUE;

            Iterator var24 = ((AutoWardenController) var0).字棰.iterator();

            while (true) {
                if (!var24.hasNext()) {
                    if (!(var21 >= 0)) return false;
                    float maxValue2 = Float.MAX_VALUE;
                    int var51 =
                            maxValue != maxValue2
                                    ? (!Float.isNaN(maxValue) && !Float.isNaN(maxValue2)
                                            ? Float.compare(maxValue, maxValue2)
                                            : -1)
                                    : 0;
                    if (!(var51 != 0)) return false;
                    int var53 =
                            var2 != 7.0F
                                    ? (!Float.isNaN(var2) && !Float.isNaN(7.0F)
                                            ? Float.compare(var2, 7.0F)
                                            : 1)
                                    : 0;
                    if (!(var53 > 0)) return false;
                    float var55 = var2 - 5.0F;
                    int var56 =
                            maxValue != var55
                                    ? (!Float.isNaN(maxValue) && !Float.isNaN(var55)
                                            ? Float.compare(maxValue, var55)
                                            : -1)
                                    : 0;
                    if (!(var56 < 0)) return false;
                    long var58 = System.currentTimeMillis();
                    long var60 = ((AutoWardenController) var16).字棲;
                    if (Long.compare(var58 - var60, 30000L) < 0) {
                        return false;
                    }
                    ((AutoWardenController) var16).字棲 = var58;
                    ((AutoWardenController) var16).字棯 = var21;
                    $vm$344ee23b0ad8c358(var16, var21);
                    String var69 = Concatenation.join("Сундук раньше откроется на анархии ", var21);
                    ((AutoWardenController) var16).字棷 = var69;
                    return true;
                }

                Object var26 = var24.next();

                int var28 = (Integer) var26;
                if (var28 != var13) {
                    Set var29 = ((AutoWardenController) var16).字棱;
                    Integer var30 = var28;
                    boolean var31 = var29.contains(var30);
                    float var32;
                    if (!var31) {
                        if (!var15) {
                            continue;
                        }

                        var32 = 0.0F;
                    } else {
                        Map chestsByAnarchy =
                                ((AutoWardenController) var16).worldState.chestsByAnarchy;
                        Integer var35 = var28;
                        Object var36 = chestsByAnarchy.get(var35);
                        Map var37 = (Map) var36;
                        if (var37 == null) {
                            var32 = Float.MAX_VALUE;
                        } else {
                            Stream var39 = var37.values().stream();
                            Predicate var40 = 渴棙怩();
                            Stream var41 = var39.filter(var40);
                            ToDoubleFunction var42 = 袈荗婇();

                            OptionalDouble var44 = var41.mapToDouble(var42).min();
                            double maxValue3 = Float.MAX_VALUE;

                            var32 = (float) var44.orElse(maxValue3);
                        }
                    }

                    int var49 =
                            var32 != maxValue
                                    ? (!Float.isNaN(var32) && !Float.isNaN(maxValue)
                                            ? Float.compare(var32, maxValue)
                                            : 1)
                                    : 0;
                    if (var49 < 0) {
                        maxValue = var32;
                        var21 = var28;
                    }
                }
            }
        }
    }

    public static Object $vm$a2b497e4c01a58ad(Object var0, int var1) {
        if (var1 < 0) {
            return Stream.empty();
        } else {
            Stream var17 =
                    ((Map)
                                    WardenWorldState.chestsBody(
                                            ((AutoWardenController) var0).worldState, var1))
                            .entrySet().stream();
            Predicate var18 = 炶天尀();
            return var17.filter(var18);
        }
    }

    public static Object $vm$3d307b1498f9c68e(Object var0, Object var1, Object var2, double var3) {
        if (!((MinecraftClient) var0).world.isChunkLoaded((BlockPos) var1)) {
            return WardenChestRoute.approachBody(var2);
        } else {
            Object approachResult = WardenChestRoute.approachBody(var2);

            double var25 = var3 - 0.05;

            if ($vm$5dd241302dac8d4b(var0, var1, approachResult, var25)) {
                return WardenChestRoute.approachBody(var2);
            } else {
                Object approachResult2 = WardenChestRoute.approachBody(var2);

                double var36 = Math.min(var3 - 0.15, 3.75);
                Vec3d var38 =
                        BlockInteractionPosition.position(
                                (MinecraftClient) var0, (BlockPos) var1, (Vec3d) approachResult2, var36);

                double var41 = var3 - 0.05;

                if ($vm$5dd241302dac8d4b(var0, var1, var38, var41)) {
                    return var38;
                } else {
                    Object approachResult3 = WardenChestRoute.approachBody(var2);
                    Object var45 =
                            InteractionPositionCandidates.$vm$e8abfbc5cef40bf3(
                                    var0, var1, var3, approachResult3);
                    if (var45 == null) {
                        var45 = var38;
                    }

                    return var45;
                }
            }
        }
    }

    public static boolean $vm$5dd241302dac8d4b(Object var0, Object var1, Object var2, double var3) {
        BlockState blockState = ((MinecraftClient) var0).world.getBlockState((BlockPos) var1);
        ClientWorld level = ((MinecraftClient) var0).world;
        VoxelShape shape = blockState.getOutlineShape(level, (BlockPos) var1);

        if (shape.isEmpty()) {
            return true;
        } else {
            double eyeHeight = ((MinecraftClient) var0).player.getStandingEyeHeight();

            Vec3d var33 = ((Vec3d) var2).add(0.0, eyeHeight, 0.0);

            Vec3d var39 =
                    InteractionPositionCandidates.closestPoint(
                            shape.getBoundingBox().offset((BlockPos) var1).contract(0.1), var33);
            double var40 = var33.squaredDistanceTo(var39);
            double var44 = var3 * var3;
            int var46 =
                    var40 != var44
                            ? (!Double.isNaN(var40) && !Double.isNaN(var44)
                                    ? Double.compare(var40, var44)
                                    : 1)
                            : 0;
            if (!(var46 <= 0)) return false;
            ClientWorld level2 = ((MinecraftClient) var0).world;
            ClientPlayerEntity player = ((MinecraftClient) var0).player;
            ClientPlayerEntity player2 = ((MinecraftClient) var0).player;
            EntityPose standing = EntityPose.STANDING;
            Box var55 = player2.getDimensions(standing).getBoxAt((Vec3d) var2).contract(0.02);
            return level2.isSpaceEmpty(player, var55);
        }
    }

    public static void $vm$6e2ef3f100cbad5a(Object var0, Object var1, Object var2) {
        try {
            Object var12 = var0;
            Object var15 = WardenApproachSession.approachPositionBody(var2);

            Vec3d[] var17 = new Vec3d[5];

            boolean var19 = WardenApproachSession.isApproachReleasedBody(var2);
            Object var20;
            if (var19) {
                var20 = ((ClientPlayerEntity) var0).getEntityPos();
            } else {
                var20 = WardenApproachSession.waitPositionBody(var2);
            }

            ((Object[]) var17)[0] = var20;

            Object var22 = WardenApproachSession.waitPositionBody(var2);
            ((Object[]) var17)[1] = var22;

            ClassInitialization.ensureInitialized(Vec3d.class);
            double x = ((Vec3d) var15).x;
            double var26 = -25.0;
            double z = ((Vec3d) var15).z;
            Vec3d vec3 = new Vec3d(x, var26, z);
            var17[2] = vec3;

            Object safeResult = WardenChestRoute.safeBody(var1);
            ((Object[]) var17)[3] = safeResult;

            ClassInitialization.ensureInitialized(Vec3d.class);

            double x2 = ((Vec3d) WardenChestRoute.safeBody(var1)).x;
            double var37 = -25.0;

            double z2 = ((Vec3d) WardenChestRoute.safeBody(var1)).z;
            Vec3d vec32 = new Vec3d(x2, var37, z2);
            var17[4] = vec32;
            int length = Array.getLength(var17);

            for (int var44 = 0; var44 < length; var44++) {
                Object var45 = var17[var44];
                World var46 = ((ClientPlayerEntity) var12).getEntityWorld();
                EntityPose standing = EntityPose.STANDING;

                Box var53 =
                        ((ClientPlayerEntity) var12)
                                .getDimensions(standing)
                                .getBoxAt((Vec3d) var45)
                                .contract(0.02);

                if (var46.isSpaceEmpty((Entity) var12, var53)) {
                    List var55 =
                            CollisionPathPlanner.path(
                                    (ClientPlayerEntity) var12, (Vec3d) var45, (Vec3d) var15);
                    if (var55 != null) {
                        WardenApproachSession.setWaitPositionAndPathBody(var2, var45, var55);
                        return;
                    }
                }
            }

            WardenApproachSession.setPathBody(var2, (Object) null);
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static boolean $vm$af23519ac4c4e66f(Object var0, Object var1) {
        ClientPlayerEntity player = ((MinecraftClient) var1).player;

        int freeSlot = player.getInventory().getEmptySlot();
        if (freeSlot < 0) {
            ((AutoWardenController) var0)
                    .onMessage.accept("Нет свободного слота, чтобы снять элитры перед лутанием");
            return false;
        } else {
            int var19 = InventoryTransactions.toMenuSlot(freeSlot);
            Runnable var21 = 僒刑晛((MinecraftClient) var1, var19);

            if (!InventoryTransactions.run((MinecraftClient) var1, var21)) {
                ((AutoWardenController) var0).字棷 = "Жду инвентарь, чтобы снять элитры";
                return false;
            } else {
                ((AutoWardenController) var0).字棪 = player;
                ((AutoWardenController) var0).字棫 = var19;
                return true;
            }
        }
    }

    public static Object $vm$e621705a30af4d6a(Object var0, Object var1) {
        Object var11 = var0;
        Object var12 = var1;
        Vec3d var13 = ((ClientPlayerEntity) var1).getEntityPos();

        while (true) {
            if (((AutoWardenController) var11).字棆.isEmpty()) {
                break;
            }

            Object last = ((AutoWardenController) var11).字棆.getLast();
            Vec3d var18 = (Vec3d) last;
            double var19 = var13.distanceTo(var18);

            int var23 =
                    var19 != 8.0
                            ? (!Double.isNaN(var19) && !Double.isNaN(8.0)
                                    ? Double.compare(var19, 8.0)
                                    : -1)
                            : 0;
            if (var23 > 0) {
                ((AutoWardenController) var11).字棆.clear();
                return null;
            }

            int var28 =
                    var19 != 1.0
                            ? (!Double.isNaN(var19) && !Double.isNaN(1.0)
                                    ? Double.compare(var19, 1.0)
                                    : -1)
                            : 0;
            if (var28 >= 0) {
                break;
            }

            ((AutoWardenController) var11).字棆.removeLast();
        }

        if (((AutoWardenController) var11).字棆.isEmpty()) {
            return null;
        } else {
            int var33 = 0;

            while (true) {
                int var37 = ((AutoWardenController) var11).字棆.size() - 1;
                if (var33 >= var37) {
                    break;
                }

                Object var39 = ((AutoWardenController) var11).字棆.get(var33);
                Vec3d var40 = (Vec3d) var39;

                if (CollisionPathPlanner.clear((ClientPlayerEntity) var12, var13, var40)) {
                    List var42 = ((AutoWardenController) var11).字棆;

                    int var44 = var33 + 1;

                    int var46 = ((AutoWardenController) var11).字棆.size();

                    var42.subList(var44, var46).clear();
                    break;
                }

                var33 += 3;
            }

            Object last2 = ((AutoWardenController) var11).字棆.getLast();
            return (Vec3d) last2;
        }
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$1968(Vec3d var0) {
        return new AutoWardenController.RecoveredLambda1968(var0);
    }

    public static Predicate<ClientBossBar> $vm$lambdaFactory$1969() {
        return AutoWardenController.RecoveredLambda1969.INSTANCE;
    }

    public static Predicate<ClientBossBar> $vm$lambdaFactory$1970() {
        return AutoWardenController.RecoveredLambda1970.INSTANCE;
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$1971(WardenRouteConfig var0) {
        return new AutoWardenController.RecoveredLambda1971(var0);
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$1972(WardenRouteConfig var0) {
        return new AutoWardenController.RecoveredLambda1972(var0);
    }

    public static Predicate<Entry> $vm$lambdaFactory$1973() {
        return AutoWardenController.RecoveredLambda1973.INSTANCE;
    }

    public static Predicate<WardenChestState> $vm$lambdaFactory$1974() {
        return AutoWardenController.RecoveredLambda1974.INSTANCE;
    }

    public static ToDoubleFunction $vm$lambdaFactory$1975() {
        return AutoWardenController.RecoveredLambda1975.INSTANCE;
    }

    public static Predicate<Entry> $vm$lambdaFactory$1976(AutoWardenController var0, int var1) {
        return new AutoWardenController.RecoveredLambda1976(var0, var1);
    }

    public static Predicate<Entry> $vm$lambdaFactory$1977(Entry var0, float var1) {
        return new AutoWardenController.RecoveredLambda1977(var0, var1);
    }

    public static Predicate<Entry> $vm$lambdaFactory$1978() {
        return AutoWardenController.RecoveredLambda1978.INSTANCE;
    }

    public static ToDoubleFunction $vm$lambdaFactory$1979(Vec3d var0, double var1) {
        return new AutoWardenController.RecoveredLambda1979(var0, var1);
    }

    public static Predicate<Entry> $vm$lambdaFactory$1980() {
        return AutoWardenController.RecoveredLambda1980.INSTANCE;
    }

    public static ToDoubleFunction $vm$lambdaFactory$1981() {
        return AutoWardenController.RecoveredLambda1981.INSTANCE;
    }

    public static Predicate<Entry> $vm$lambdaFactory$1982() {
        return AutoWardenController.RecoveredLambda1982.INSTANCE;
    }

    public static ToDoubleFunction $vm$lambdaFactory$1983() {
        return AutoWardenController.RecoveredLambda1983.INSTANCE;
    }

    public static Runnable $vm$lambdaFactory$1984(
            AutoWardenController var0, MinecraftClient var1, BlockPos var2, Vec3d var3, double var4) {
        return new AutoWardenController.RecoveredLambda1984(var0, var1, var2, var3, var4);
    }

    public static Runnable $vm$lambdaFactory$1985(
            AutoWardenController var0, MinecraftClient var1, ClientPlayerEntity var2) {
        return new AutoWardenController.RecoveredLambda1985(var0, var1, var2);
    }

    public static Predicate<WardenHome> $vm$lambdaFactory$1986(WardenRouteConfig var0) {
        return new AutoWardenController.RecoveredLambda1986(var0);
    }

    public static BiConsumer<LootableContainerBlockEntity, String> $vm$lambdaFactory$1987(
            WardenRouteConfig var0, boolean[] var1) {
        return new AutoWardenController.RecoveredLambda1987(var0, var1);
    }

    public static Runnable $vm$lambdaFactory$1988(
            AutoWardenController var0,
            MinecraftClient var1,
            LookRotation var2,
            BlockPos var3,
            double var4) {
        return new AutoWardenController.RecoveredLambda1988(var0, var1, var2, var3, var4);
    }

    public static Runnable $vm$lambdaFactory$1989(MinecraftClient var0, int var1, ClientPlayerEntity var2) {
        return new AutoWardenController.RecoveredLambda1989(var0, var1, var2);
    }

    public static Runnable $vm$lambdaFactory$1990(MinecraftClient var0, int var1) {
        return new AutoWardenController.RecoveredLambda1990(var0, var1);
    }

    public static Runnable $vm$lambdaFactory$1991(MinecraftClient var0, int var1) {
        return new AutoWardenController.RecoveredLambda1991(var0, var1);
    }

    public static boolean $vm$access$2081(Vec3d var0, WardenHome var1) {
        return lambda$died$0(var0, var1);
    }

    public static boolean $vm$access$2082(ClientBossBar var0) {
        return lambda$before_tick$0(var0);
    }

    public static boolean $vm$access$2083(ClientBossBar var0) {
        return lambda$before_tick$1(var0);
    }

    public static boolean $vm$access$2084(WardenRouteConfig var0, WardenHome var1) {
        return lambda$before_tick$2(var0, var1);
    }

    public static boolean $vm$access$2085(WardenRouteConfig var0, WardenHome var1) {
        return lambda$before_tick$3(var0, var1);
    }

    public static boolean $vm$access$2086(Entry var0) {
        return lambda$chests$0(var0);
    }

    public static boolean $vm$access$2087(AutoWardenController var0, int var1, Entry var2) {
        return var0.lambda$choose_chest$0(var1, var2);
    }

    public static boolean $vm$access$2088(Entry var0, float var1, Entry var2) {
        return lambda$choose_chest$1(var0, var1, var2);
    }

    public static boolean $vm$access$2089(Entry var0) {
        return lambda$choose_chest$2(var0);
    }

    public static double $vm$access$2090(Vec3d var0, double var1, Entry var3) {
        return lambda$choose_chest$3(var0, var1, var3);
    }

    public static boolean $vm$access$2091(Entry var0) {
        return lambda$choose_chest$4(var0);
    }

    public static double $vm$access$2092(Entry var0) {
        return lambda$choose_chest$5(var0);
    }

    public static boolean $vm$access$2093(Entry var0) {
        return lambda$choose_chest$6(var0);
    }

    public static double $vm$access$2094(Entry var0) {
        return lambda$choose_chest$7(var0);
    }

    public static void $vm$access$2095(
            AutoWardenController var0, MinecraftClient var1, BlockPos var2, Vec3d var3, double var4) {
        var0.lambda$queue_chest_open$0(var1, var2, var3, var4);
    }

    public static void $vm$access$2096(
            AutoWardenController var0, MinecraftClient var1, ClientPlayerEntity var2) {
        var0.lambda$return_home$0(var1, var2);
    }

    public static boolean $vm$access$2097(WardenRouteConfig var0, WardenHome var1) {
        return lambda$return_to_warden$0(var0, var1);
    }

    public static void $vm$access$2098(
            WardenRouteConfig var0,
            boolean[] var1,
            LootableContainerBlockEntity var2,
            String var3) {
        lambda$has_storage_container$0(var0, var1, var2, var3);
    }

    public static void $vm$access$2099(
            AutoWardenController var0,
            MinecraftClient var1,
            LookRotation var2,
            BlockPos var3,
            double var4) {
        var0.lambda$service_storage$0(var1, var2, var3, var4);
    }

    public static void $vm$access$2100(MinecraftClient var0, int var1, ClientPlayerEntity var2) {
        lambda$equip_elytra$0(var0, var1, var2);
    }

    public static void $vm$access$2101(MinecraftClient var0, int var1) {
        lambda$stow_elytra$0(var0, var1);
    }

    public static void $vm$access$2102(MinecraftClient var0, int var1) {
        lambda$restore_elytra$0(var0, var1);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1968 implements Predicate {
        private final Vec3d capture0;

        public RecoveredLambda1968(Vec3d var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2081(this.capture0, (WardenHome) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1969 implements Predicate {
        public static final AutoWardenController.RecoveredLambda1969 INSTANCE =
                new AutoWardenController.RecoveredLambda1969();

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2082((ClientBossBar) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1970 implements Predicate {
        public static final AutoWardenController.RecoveredLambda1970 INSTANCE =
                new AutoWardenController.RecoveredLambda1970();

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2083((ClientBossBar) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1971 implements Predicate {
        private final WardenRouteConfig capture0;

        public RecoveredLambda1971(WardenRouteConfig var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2084(this.capture0, (WardenHome) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1972 implements Predicate {
        private final WardenRouteConfig capture0;

        public RecoveredLambda1972(WardenRouteConfig var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2085(this.capture0, (WardenHome) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1973 implements Predicate {
        public static final AutoWardenController.RecoveredLambda1973 INSTANCE =
                new AutoWardenController.RecoveredLambda1973();

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2086((Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1974 implements Predicate {
        public static final AutoWardenController.RecoveredLambda1974 INSTANCE =
                new AutoWardenController.RecoveredLambda1974();

        @Override
        public boolean test(Object var1) {
            return ((WardenChestState) var1).方居();
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1975 implements ToDoubleFunction {
        public static final AutoWardenController.RecoveredLambda1975 INSTANCE =
                new AutoWardenController.RecoveredLambda1975();

        @Override
        public double applyAsDouble(Object var1) {
            return ((WardenChestState) var1).secondsUntilOpening();
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1976 implements Predicate {
        private final AutoWardenController capture0;
        private final int capture1;

        public RecoveredLambda1976(AutoWardenController var1, int var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2087(this.capture0, this.capture1, (Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1977 implements Predicate {
        private final Entry capture0;
        private final float capture1;

        public RecoveredLambda1977(Entry var1, float var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2088(this.capture0, this.capture1, (Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1978 implements Predicate {
        public static final AutoWardenController.RecoveredLambda1978 INSTANCE =
                new AutoWardenController.RecoveredLambda1978();

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2089((Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1979 implements ToDoubleFunction {
        private final Vec3d capture0;
        private final double capture1;

        public RecoveredLambda1979(Vec3d var1, double var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public double applyAsDouble(Object var1) {
            return AutoWardenController.$vm$access$2090(this.capture0, this.capture1, (Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1980 implements Predicate {
        public static final AutoWardenController.RecoveredLambda1980 INSTANCE =
                new AutoWardenController.RecoveredLambda1980();

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2091((Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1981 implements ToDoubleFunction {
        public static final AutoWardenController.RecoveredLambda1981 INSTANCE =
                new AutoWardenController.RecoveredLambda1981();

        @Override
        public double applyAsDouble(Object var1) {
            return AutoWardenController.$vm$access$2092((Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1982 implements Predicate {
        public static final AutoWardenController.RecoveredLambda1982 INSTANCE =
                new AutoWardenController.RecoveredLambda1982();

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2093((Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1983 implements ToDoubleFunction {
        public static final AutoWardenController.RecoveredLambda1983 INSTANCE =
                new AutoWardenController.RecoveredLambda1983();

        @Override
        public double applyAsDouble(Object var1) {
            return AutoWardenController.$vm$access$2094((Entry) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1984 implements Runnable {
        private final AutoWardenController capture0;
        private final MinecraftClient capture1;
        private final BlockPos capture2;
        private final Vec3d capture3;
        private final double capture4;

        public RecoveredLambda1984(
                AutoWardenController var1, MinecraftClient var2, BlockPos var3, Vec3d var4, double var5) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var4;
            this.capture4 = var5;
        }

        @Override
        public void run() {
            AutoWardenController.$vm$access$2095(
                    this.capture0, this.capture1, this.capture2, this.capture3, this.capture4);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1985 implements Runnable {
        private final AutoWardenController capture0;
        private final MinecraftClient capture1;
        private final ClientPlayerEntity capture2;

        public RecoveredLambda1985(AutoWardenController var1, MinecraftClient var2, ClientPlayerEntity var3) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
        }

        @Override
        public void run() {
            AutoWardenController.$vm$access$2096(this.capture0, this.capture1, this.capture2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1986 implements Predicate {
        private final WardenRouteConfig capture0;

        public RecoveredLambda1986(WardenRouteConfig var1) {
            this.capture0 = var1;
        }

        @Override
        public boolean test(Object var1) {
            return AutoWardenController.$vm$access$2097(this.capture0, (WardenHome) var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1987 implements BiConsumer {
        private final WardenRouteConfig capture0;
        private final boolean[] capture1;

        public RecoveredLambda1987(WardenRouteConfig var1, boolean[] var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public void accept(Object var1, Object var2) {
            AutoWardenController.$vm$access$2098(
                    this.capture0,
                    this.capture1,
                    (LootableContainerBlockEntity) var1,
                    (String) var2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1988 implements Runnable {
        private final AutoWardenController capture0;
        private final MinecraftClient capture1;
        private final LookRotation capture2;
        private final BlockPos capture3;
        private final double capture4;

        public RecoveredLambda1988(
                AutoWardenController var1,
                MinecraftClient var2,
                LookRotation var3,
                BlockPos var4,
                double var5) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var4;
            this.capture4 = var5;
        }

        @Override
        public void run() {
            AutoWardenController.$vm$access$2099(
                    this.capture0, this.capture1, this.capture2, this.capture3, this.capture4);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1989 implements Runnable {
        private final MinecraftClient capture0;
        private final int capture1;
        private final ClientPlayerEntity capture2;

        public RecoveredLambda1989(MinecraftClient var1, int var2, ClientPlayerEntity var3) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
        }

        @Override
        public void run() {
            AutoWardenController.$vm$access$2100(this.capture0, this.capture1, this.capture2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1990 implements Runnable {
        private final MinecraftClient capture0;
        private final int capture1;

        public RecoveredLambda1990(MinecraftClient var1, int var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public void run() {
            AutoWardenController.$vm$access$2101(this.capture0, this.capture1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1991 implements Runnable {
        private final MinecraftClient capture0;
        private final int capture1;

        public RecoveredLambda1991(MinecraftClient var1, int var2) {
            this.capture0 = var1;
            this.capture1 = var2;
        }

        @Override
        public void run() {
            AutoWardenController.$vm$access$2102(this.capture0, this.capture1);
        }
    }

    public static enum ServiceTask {
        none,
        deposit,
        supply;

        public static Object $vm$a56232cbe8339626(Object var0) {
            Enum var12 = Enum.valueOf(AutoWardenController.ServiceTask.class, (String) var0);
            return (AutoWardenController.ServiceTask) var12;
        }

        public static Object $vm$2324897352c933f4() {
            return (AutoWardenController.ServiceTask[]) ((Object) values().clone());
        }

        public static Object $vm$d79554fe1da7c5c9() {
            AutoWardenController.ServiceTask[] var10 = new AutoWardenController.ServiceTask[3];

            AutoWardenController.ServiceTask none2 = none;
            var10[0] = none2;

            AutoWardenController.ServiceTask deposit2 = deposit;
            var10[1] = deposit2;

            AutoWardenController.ServiceTask supply2 = supply;
            var10[2] = supply2;
            return var10;
        }
    }
}
