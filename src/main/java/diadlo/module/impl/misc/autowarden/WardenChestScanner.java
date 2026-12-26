package diadlo.module.impl.misc.autowarden;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.util.Formatting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.text.Text;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DisplayEntity.TextDisplayEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class WardenChestScanner {
    private final Map labelsByChest;
    private final Map 字楹;
    private final MillisTimer scanTimer;
    private Object level;
    private int anarchy;
    private boolean dirty;

    public WardenChestScanner() {
        ClassInitialization.ensureInitialized(HashMap.class);

        this.labelsByChest = new HashMap();
        ClassInitialization.ensureInitialized(HashMap.class);

        this.字楹 = new HashMap();
        ClassInitialization.ensureInitialized(MillisTimer.class);

        this.scanTimer = new MillisTimer();

        this.dirty = true;

        Iterator var15 = WardenChestRoutes.ROUTES.iterator();

        while (true) {
            if (!var15.hasNext()) {
                return;
            }

            Object var17 = var15.next();
            WardenChestRoute var18 = (WardenChestRoute) var17;
            Map var19 = this.字楹;
            Object chestResult = WardenChestRoute.chestBody(var18);
            ClassInitialization.ensureInitialized(Box.class);

            BlockPos var23 =
                    BlockPos.ofFloored((Position) WardenChestRoute.chestBody(var18)).down();

            Box var31 = new Box(var23).expand(1.0, 4.0, 1.0);
            var19.put(chestResult, var31);
        }
    }

    public void reset() {
        resetBody(this);
    }

    public void invalidate() {
        invalidateBody(this);
    }

    public void scan(MinecraftClient minecraft, WardenWorldState worldState, int anarchy) {
        scanBody(this, minecraft, worldState, anarchy);
    }

    // $VF: synthetic method
    private static List lambda$collect_label$0(Vec3d var0) {
        return (List) $vm$652890516323f2a5(var0);
    }

    // $VF: synthetic method
    private static Consumer<List> 燱锂筵() {
        return $vm$lambdaFactory$526();
    }

    // $VF: synthetic method
    private static Function<Vec3d, List> 檋伅砥() {
        return $vm$lambdaFactory$527();
    }

    public static Object $vm$652890516323f2a5(Object var0) {
        ClassInitialization.ensureInitialized(ArrayList.class);
        return new ArrayList();
    }

    public static void resetBody(Object instance) {
        ((WardenChestScanner) instance).level = (Object) null;

        ((WardenChestScanner) instance).labelsByChest.clear();

        ((WardenChestScanner) instance).dirty = true;
    }

    public static void invalidateBody(Object instance) {
        ((WardenChestScanner) instance).dirty = true;
    }

    public static void scanBody(Object instance, Object minecraft, Object worldState, int var3) {
        Object var14 = instance;
        Object var15 = minecraft;
        Object var16 = worldState;

        if (((MinecraftClient) minecraft).world != null) {
            if (var3 > 100) {
                label134:
                {
                    Object level = ((WardenChestScanner) instance).level;
                    ClientWorld level2 = ((MinecraftClient) minecraft).world;
                    if (level == level2) {
                        if (((WardenChestScanner) instance).anarchy == var3) {
                            break label134;
                        }
                    }

                    ((WardenChestScanner) instance).labelsByChest.clear();
                    ClientWorld level3 = ((MinecraftClient) minecraft).world;
                    ((WardenChestScanner) instance).level = level3;
                    ((WardenChestScanner) instance).anarchy = var3;

                    ((WardenChestScanner) instance).dirty = true;
                }

                boolean var32;
                label129:
                {
                    int anarchy = ((WardenChestScanner) instance).anarchy;
                    double next_opening_secondsResult =
                            WardenWorldState.next_opening_secondsBody(worldState, anarchy);

                    if (!Double.isNaN(next_opening_secondsResult)) {
                        int var31 =
                                next_opening_secondsResult != 5.0
                                        ? (!Double.isNaN(next_opening_secondsResult)
                                                        && !Double.isNaN(5.0)
                                                ? Double.compare(next_opening_secondsResult, 5.0)
                                                : 1)
                                        : 0;
                        if (var31 < 0) {
                            var32 = true;
                            break label129;
                        }
                    }

                    var32 = false;
                }

                if (!((WardenChestScanner) instance).dirty && !var32) {
                    if (!MillisTimer.hasElapsedBody(
                            ((WardenChestScanner) instance).scanTimer, 100L)) {
                        return;
                    }
                }

                ((WardenChestScanner) instance).dirty = false;

                MillisTimer.resetBody(((WardenChestScanner) instance).scanTimer);
                int anarchy2 = ((WardenChestScanner) instance).anarchy;
                WardenWorldState.register_routesBody(worldState, anarchy2);

                Collection var42 = ((WardenChestScanner) instance).labelsByChest.values();
                Consumer var43 = 燱锂筵();
                var42.forEach(var43);

                Iterator var45 = WardenChestRoutes.ROUTES.iterator();

                while (true) {
                    if (!var45.hasNext()) {
                        Iterator var71 =
                                ((Iterable)
                                                ((ClientWorld) ((WardenChestScanner) var14).level)
                                                        .getEntities())
                                        .iterator();

                        while (true) {
                            if (!var71.hasNext()) {
                                Iterator var76 = WardenChestRoutes.ROUTES.iterator();

                                while (true) {
                                    if (!var76.hasNext()) {
                                        return;
                                    }

                                    Object var78 = var76.next();

                                    Object chestResult =
                                            WardenChestRoute.chestBody((WardenChestRoute) var78);

                                    BlockPos var82 =
                                            BlockPos.ofFloored((Position) chestResult).down();

                                    if (((ClientWorld) ((WardenChestScanner) var14).level)
                                            .isChunkLoaded(var82)) {
                                        Object var86 =
                                                ((WardenChestScanner) var14)
                                                        .labelsByChest.get(chestResult);
                                        List var87 = (List) var86;
                                        int anarchy3 = ((WardenChestScanner) var14).anarchy;

                                        Object var90 =
                                                ((Map) WardenWorldState.chestsBody(var16, anarchy3))
                                                        .get(chestResult);
                                        WardenChestState var91 = (WardenChestState) var90;
                                        if (var87 != null) {
                                            if ($vm$000a0924b9c0dd04(var87)) {
                                                WardenChestState.$vm$ff7c4ace7d90173b(var91);
                                                continue;
                                            }
                                        }

                                        WardenTimerLabel var94;
                                        label88:
                                        {
                                            if (var87 != null) {
                                                if (!var87.isEmpty()) {
                                                    var94 = WardenTimerLabel.read(var87);
                                                    break label88;
                                                }
                                            }

                                            var94 = null;
                                        }

                                        if (var94 != null) {
                                            WardenChestState.observeTimerLabelBody(var91, var94);
                                        } else {
                                            if (((MinecraftClient) var15).player != null) {
                                                double var98 =
                                                        ((MinecraftClient) var15)
                                                                .player
                                                                .getEntityPos()
                                                                .squaredDistanceTo((Vec3d) chestResult);

                                                int var102 =
                                                        var98 != 400.0
                                                                ? (!Double.isNaN(var98)
                                                                                && !Double.isNaN(
                                                                                        400.0)
                                                                        ? Double.compare(
                                                                                var98, 400.0)
                                                                        : 1)
                                                                : 0;
                                                if (var102 < 0) {
                                                    WardenChestState.$vm$0d97687a93c95926(var91);
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Object var73 = var71.next();
                            Entity var74 = (Entity) var73;
                            $vm$d616fcd34c08ea7c(var14, var74);
                        }
                    }

                    Object var47 = var45.next();

                    BlockPos var51 =
                            BlockPos.ofFloored(
                                            (Position)
                                                    WardenChestRoute.chestBody(
                                                            (WardenChestRoute) var47))
                                    .down();

                    if (((ClientWorld) ((WardenChestScanner) var14).level).isChunkLoaded(var51)) {
                        int var54;
                        BlockState var57;
                        boolean var68;
                        label113:
                        {
                            var54 = ((WardenChestScanner) var14).anarchy;

                            var57 =
                                    ((ClientWorld) ((WardenChestScanner) var14).level)
                                            .getBlockState(var51);

                            if (((MinecraftClient) var15).player != null) {
                                Vec3d var60 = ((MinecraftClient) var15).player.getEntityPos();
                                Vec3d var62 = Vec3d.ofCenter(var51);
                                double var63 = var60.squaredDistanceTo(var62);

                                int var67 =
                                        var63 != 25.0
                                                ? (!Double.isNaN(var63) && !Double.isNaN(25.0)
                                                        ? Double.compare(var63, 25.0)
                                                        : 1)
                                                : 0;
                                if (var67 < 0) {
                                    var68 = true;
                                    break label113;
                                }
                            }

                            var68 = false;
                        }

                        WardenWorldState.observe_blockBody(var16, var54, var51, var57, var68);
                    }
                }
            }
        }
    }

    public static boolean $vm$000a0924b9c0dd04(Object var0) {
        Iterator var11 = ((List) var0).iterator();

        while (true) {
            if (!var11.hasNext()) {
                return false;
            }

            Object var13 = var11.next();

            String var15 = Formatting.strip((String) var13);
            if (var15 != null) {
                Locale root = Locale.ROOT;

                if (var15.toLowerCase(root).contains("испытани")) {
                    return true;
                }
            }
        }
    }

    public static void $vm$d616fcd34c08ea7c(Object var0, Object var1) {
        if (!((Entity) var1).isRemoved()) {
            boolean var14 = var1 instanceof TextDisplayEntity;
            Text var16;
            if (var14) {
                var16 = ((TextDisplayEntity) var1).getText();
            } else {
                boolean var17 = var1 instanceof ArmorStandEntity;
                if (!var17) {
                    return;
                }

                var16 = ((Entity) var1).getCustomName();
            }

            if (var16 != null) {
                Vec3d var18 = ((Entity) var1).getEntityPos();
                Object var19 = $vm$35534551596a8183(var0, var18);
                if (var19 != null) {
                    Map labelsByChest = ((WardenChestScanner) var0).labelsByChest;
                    Function var21 = 檋伅砥();
                    Object var22 = labelsByChest.computeIfAbsent(var19, var21);
                    List var23 = (List) var22;
                    String string = var16.getString();
                    var23.add(string);
                }
            }
        }
    }

    public static Object $vm$35534551596a8183(Object var0, Object var1) {
        Object var12 = var1;

        Vec3d var14 = Vec3d.ofCenter(BlockPos.ofFloored((Position) var1));

        if (WardenChestRoutes.find(var14) != null) {
            return var14;
        } else {
            Vec3d var16 = null;
            double positiveInfinity = Double.POSITIVE_INFINITY;

            Iterator var21 = ((WardenChestScanner) var0).字楹.entrySet().iterator();

            while (true) {
                if (!var21.hasNext()) {
                    return var16;
                }

                Object var23 = var21.next();
                Entry var24 = (Entry) var23;
                Object key = var24.getKey();
                Vec3d var26 = (Vec3d) key;
                double var27 = ((Vec3d) var12).squaredDistanceTo(var26);
                int var29 =
                        var27 != positiveInfinity
                                ? (!Double.isNaN(var27) && !Double.isNaN(positiveInfinity)
                                        ? Double.compare(var27, positiveInfinity)
                                        : 1)
                                : 0;
                if (var29 < 0) {
                    Object var30 = var24.getValue();

                    if (((Box) var30).contains((Vec3d) var12)) {
                        Object key2 = var24.getKey();
                        var16 = (Vec3d) key2;
                        positiveInfinity = var27;
                    }
                }
            }
        }
    }

    public static Consumer<List> $vm$lambdaFactory$526() {
        return WardenChestScanner.RecoveredLambda526.INSTANCE;
    }

    public static Function<Vec3d, List> $vm$lambdaFactory$527() {
        return WardenChestScanner.RecoveredLambda527.INSTANCE;
    }

    public static List $vm$access$919(Vec3d var0) {
        return lambda$collect_label$0(var0);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda526 implements Consumer {
        public static final WardenChestScanner.RecoveredLambda526 INSTANCE =
                new WardenChestScanner.RecoveredLambda526();

        @Override
        public void accept(Object var1) {
            ((List) var1).clear();
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda527 implements Function {
        public static final WardenChestScanner.RecoveredLambda527 INSTANCE =
                new WardenChestScanner.RecoveredLambda527();

        @Override
        public Object apply(Object var1) {
            return WardenChestScanner.$vm$access$919((Vec3d) var1);
        }
    }
}
