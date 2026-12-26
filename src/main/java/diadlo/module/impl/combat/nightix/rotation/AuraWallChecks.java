package diadlo.module.impl.combat.nightix.rotation;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.registry.Registries;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.block.Block;
import net.minecraft.registry.DefaultedRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos;

import java.lang.reflect.Array;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class AuraWallChecks {
    private static final String[] NEW_BLOCK_NAME_PARTS;
    private static final Object NEW_BLOCK_NAMES;
    private static final Object newBlockCache;
    private static long obstructionDeadlineNanos;
    private static final Object RANDOM;

    private AuraWallChecks() {}

    public static boolean canAttack(
            AttackAura aura, ClientPlayerEntity player, LivingEntity target) {
        return canAttackBody(aura, player, target);
    }

    public static boolean canTrace(AttackAura aura, ClientPlayerEntity player, Vec3d from, Vec3d to) {
        return canTraceBody(aura, player, from, to);
    }

    public static void updateObstructionCooldown(
            AttackAura aura, ClientPlayerEntity player, LivingEntity target) {
        updateObstructionCooldownBody(aura, player, target);
    }

    public static Vec3d visiblePoint(ClientPlayerEntity player, Box box) {
        return (Vec3d) visiblePointBody(player, box);
    }

    static boolean isNew(Block block) {
        return isNewBody(block);
    }

    // $VF: synthetic method
    private static Boolean lambda$isNew$0(Block block) {
        return (Boolean) $vm$1e8128fb1a523336(block);
    }

    // $VF: synthetic method
    private static Boolean lambda$onlyNewBlocks$1(Object context) {
        return (Boolean) $vm$2f7186dc0266e592(context);
    }

    // $VF: synthetic method
    private static Boolean lambda$onlyNewBlocks$0(
            BlockView level,
            ShapeContext collisionContext,
            Vec3d from,
            Vec3d to,
            Object context,
            BlockPos position) {
        return (Boolean) $vm$d38405b604993248(level, collisionContext, from, to, context, position);
    }

    // $VF: synthetic method
    private static Boolean lambda$thinWall$1(Object context) {
        return (Boolean) $vm$63f3cade7462aa97(context);
    }

    // $VF: synthetic method
    private static Boolean lambda$thinWall$0(
            BlockView level,
            ShapeContext collisionContext,
            Vec3d from,
            Vec3d to,
            int[] intersections,
            Object context,
            BlockPos position) {
        return (Boolean)
                $vm$bd163603705fe4e5(
                        level, collisionContext, from, to, intersections, context, position);
    }

    // $VF: synthetic method
    private static BiFunction<Object, BlockPos, Boolean> thinWallTraversal(
            BlockView level,
            ShapeContext collisionContext,
            Vec3d from,
            Vec3d to,
            int[] intersections) {
        return $vm$lambdaFactory$204(level, collisionContext, from, to, intersections);
    }

    // $VF: synthetic method
    private static Function<Object, Boolean> thinWallMiss() {
        return $vm$lambdaFactory$205();
    }

    // $VF: synthetic method
    private static BiFunction<Object, BlockPos, Boolean> newBlockTraversal(
            BlockView level, ShapeContext collisionContext, Vec3d from, Vec3d to) {
        return $vm$lambdaFactory$206(level, collisionContext, from, to);
    }

    // $VF: synthetic method
    private static Function<Object, Boolean> newBlockMiss() {
        return $vm$lambdaFactory$207();
    }

    // $VF: synthetic method
    private static Function<Block, Boolean> newBlockClassifier() {
        return $vm$lambdaFactory$208();
    }

    static {
        String[] newBlockNameParts = new String[67];

        newBlockNameParts[0] = "deepslate";

        newBlockNameParts[1] = "copper";

        newBlockNameParts[2] = "amethyst";

        newBlockNameParts[3] = "tuff";

        newBlockNameParts[4] = "calcite";

        newBlockNameParts[5] = "dripstone";

        newBlockNameParts[6] = "azalea";

        newBlockNameParts[7] = "cave_vines";

        newBlockNameParts[8] = "spore_blossom";

        newBlockNameParts[9] = "glow_lichen";

        newBlockNameParts[10] = "hanging_roots";

        newBlockNameParts[11] = "rooted_dirt";

        newBlockNameParts[12] = "dripleaf";

        newBlockNameParts[13] = "raw_iron_block";

        newBlockNameParts[14] = "raw_copper_block";

        newBlockNameParts[15] = "raw_gold_block";

        newBlockNameParts[16] = "tinted_glass";

        newBlockNameParts[17] = "candle";

        newBlockNameParts[18] = "lightning_rod";

        newBlockNameParts[19] = "powder_snow";

        newBlockNameParts[20] = "sculk";

        newBlockNameParts[21] = "mud";

        newBlockNameParts[22] = "mangrove";

        newBlockNameParts[23] = "frogspawn";

        newBlockNameParts[24] = "froglight";

        newBlockNameParts[25] = "cherry";

        newBlockNameParts[26] = "bamboo_planks";

        newBlockNameParts[27] = "bamboo_mosaic";

        newBlockNameParts[28] = "bamboo_block";

        newBlockNameParts[29] = "stripped_bamboo_block";

        newBlockNameParts[30] = "bamboo_stairs";

        newBlockNameParts[31] = "bamboo_slab";

        newBlockNameParts[32] = "bamboo_fence";

        newBlockNameParts[33] = "bamboo_door";

        newBlockNameParts[34] = "bamboo_trapdoor";

        newBlockNameParts[35] = "bamboo_button";

        newBlockNameParts[36] = "bamboo_pressure_plate";

        newBlockNameParts[37] = "bamboo_sign";

        newBlockNameParts[38] = "bamboo_wall_sign";

        newBlockNameParts[39] = "bamboo_hanging_sign";

        newBlockNameParts[40] = "bamboo_wall_hanging_sign";

        newBlockNameParts[41] = "hanging_sign";

        newBlockNameParts[42] = "chiseled_bookshelf";

        newBlockNameParts[43] = "decorated_pot";

        newBlockNameParts[44] = "suspicious_sand";

        newBlockNameParts[45] = "suspicious_gravel";

        newBlockNameParts[46] = "torchflower";

        newBlockNameParts[47] = "pitcher";

        newBlockNameParts[48] = "sniffer_egg";

        newBlockNameParts[49] = "crafter";

        newBlockNameParts[50] = "trial_spawner";

        newBlockNameParts[51] = "vault";

        newBlockNameParts[52] = "heavy_core";

        newBlockNameParts[53] = "pale_";

        newBlockNameParts[54] = "creaking_heart";

        newBlockNameParts[55] = "resin";

        newBlockNameParts[56] = "eyeblossom";

        newBlockNameParts[57] = "leaf_litter";

        newBlockNameParts[58] = "wildflowers";

        newBlockNameParts[59] = "cactus_flower";

        newBlockNameParts[60] = "dry_grass";

        newBlockNameParts[61] = "dried_ghast";

        newBlockNameParts[62] = "pink_petals";

        newBlockNameParts[63] = "ochre";

        newBlockNameParts[64] = "verdant";

        newBlockNameParts[65] = "pearlescent";

        newBlockNameParts[66] = "reinforced_deepslate";
        NEW_BLOCK_NAME_PARTS = newBlockNameParts;

        Set newBlockNames = Set.of("moss_block", "moss_carpet", "bush", "firefly_bush");
        NEW_BLOCK_NAMES = newBlockNames;
        ClassInitialization.ensureInitialized(ConcurrentHashMap.class);
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        newBlockCache = concurrentHashMap;
        ClassInitialization.ensureInitialized(Random.class);
        Random random = new Random();
        RANDOM = random;
    }

    public static boolean isNewBody(Object block) {
        Object newBlockCache2 = newBlockCache;
        Function var12 = newBlockClassifier();
        Object var13 = ((Map) newBlockCache2).computeIfAbsent(block, var12);

        return (Boolean) var13;
    }

    public static Object $vm$1e8128fb1a523336(Object var0) {
        try {
            String path = ((DefaultedRegistry) Registries.BLOCK).getId((net.minecraft.block.Block) var0).getPath();

            if (((Set) NEW_BLOCK_NAMES).contains(path)) {
                return Boolean.valueOf(true);
            } else {
                String[] newBlockNameParts = NEW_BLOCK_NAME_PARTS;
                int length = Array.getLength(newBlockNameParts);

                for (int var20 = 0; var20 < length; var20++) {
                    Object var21 = newBlockNameParts[var20];

                    if (path.contains((CharSequence) var21)) {
                        return Boolean.valueOf(true);
                    }
                }

                return Boolean.valueOf(false);
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Object $vm$d38405b604993248(
            Object var0, Object var1, Object var2, Object var3, Object var4, Object var5) {
        BlockState blockState = ((BlockView) var0).getBlockState((BlockPos) var5);

        if (blockState.isAir()) {
            return null;
        } else {
            VoxelShape collisionShape =
                    blockState.getCollisionShape(
                            (BlockView) var0, (BlockPos) var5, (ShapeContext) var1);

            if (!collisionShape.isEmpty()) {
                if (collisionShape.raycast((Vec3d) var2, (Vec3d) var3, (BlockPos) var5) != null) {
                    boolean var28 = isNewBody(blockState.getBlock());
                    Boolean var29;
                    if (var28) {
                        var29 = null;
                    } else {
                        var29 = Boolean.TRUE;
                    }

                    return var29;
                }
            }

            return null;
        }
    }

    public static Object $vm$2f7186dc0266e592(Object var0) {
        return Boolean.FALSE;
    }

    public static Object $vm$bd163603705fe4e5(
            Object var0,
            Object var1,
            Object var2,
            Object var3,
            Object var4,
            Object var5,
            Object var6) {
        BlockState blockState = ((BlockView) var0).getBlockState((BlockPos) var6);

        if (blockState.isAir()) {
            return null;
        } else {
            VoxelShape collisionShape =
                    blockState.getCollisionShape(
                            (BlockView) var0, (BlockPos) var6, (ShapeContext) var1);

            if (!collisionShape.isEmpty()) {
                if (collisionShape.raycast((Vec3d) var2, (Vec3d) var3, (BlockPos) var6) != null) {
                    int var32 = ((int[]) var4)[0] + 1;
                    ((int[]) var4)[0] = var32;

                    Boolean var35;
                    if (var32 > 1) {
                        var35 = Boolean.TRUE;
                    } else {
                        var35 = null;
                    }

                    return var35;
                }
            }

            return null;
        }
    }

    public static Object $vm$63f3cade7462aa97(Object var0) {
        return Boolean.FALSE;
    }

    public static boolean canAttackBody(Object aura, Object player, Object target) {
        try {
            Object var13;
            Box var15;
            boolean var19;
            boolean var20;
            label60:
            {
                var13 = player;
                var15 = AuraRotationController.effectiveBox((LivingEntity) target);
                boolean lineOfSight = visiblePointBody(player, var15) != null;
                label48:
                if (!lineOfSight) {
                    if (AuraRotationController.isTracking((LivingEntity) target)) {
                        if (visiblePointBody(player, var15) != null) {
                            break label48;
                        }
                    }

                    var19 = false;
                    var20 = false;
                    break label60;
                }

                var19 = true;
                var20 = true;
            }

            Object var22 =
                    ((BooleanSetting) ((AttackAura) aura).throughWallsSetting).get();

            if (!((boolean) ((Boolean) var22))) {
                return var19;
            } else {
                if ($vm$5d70a814726d0106(aura)) {
                    if (!var20) {
                        if (visiblePointBody(player, var15) == null) {
                            Vec3d eyePosition = ((ClientPlayerEntity) player).getEyePos();
                            Vec3d center = var15.getCenter();
                            return $vm$e5679b8117ddba8b(player, eyePosition, center);
                        }
                    }

                    return true;
                } else {
                    Object var34 =
                            ((ModeSetting) ((AttackAura) aura).gorilaSetting)
                                    .get();

                    if (!"FunTime".equals(var34)) {
                        return true;
                    } else if (var20) {
                        return true;
                    } else {
                        Vec3d eyePosition2 = ((ClientPlayerEntity) player).getEyePos();
                        Vec3d center2 = var15.getCenter();

                        Vec3d[] var41 = new Vec3d[3];

                        var41[0] = center2;

                        ClassInitialization.ensureInitialized(Vec3d.class);
                        double x = center2.x;

                        double var50 = var15.maxY - 0.2;
                        double z = center2.z;
                        Vec3d vec3 = new Vec3d(x, var50, z);
                        var41[1] = vec3;

                        ClassInitialization.ensureInitialized(Vec3d.class);
                        double x2 = center2.x;

                        double var62 = var15.minY + 0.3;
                        double z2 = center2.z;
                        Vec3d vec32 = new Vec3d(x2, var62, z2);
                        var41[2] = vec32;
                        int length = Array.getLength(var41);

                        for (int var68 = 0; var68 < length; var68++) {
                            Object var69 = var41[var68];

                            if ($vm$9e850105c7105355(var13, eyePosition2, var69)) {
                                return true;
                            }
                        }

                        return false;
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static void updateObstructionCooldownBody(Object aura, Object player, Object target) {
        Box var15 = AuraRotationController.effectiveBox((LivingEntity) target);
        boolean var16 = AuraRotationController.isTracking((LivingEntity) target);
        boolean var18;
        if (var16) {
            var18 = visiblePointBody(player, var15) != null;
        } else {
            var18 = ((ClientPlayerEntity) player).canSee((Entity) target);
        }

        if ($vm$5d70a814726d0106(aura) && !var18) {
            Vec3d eyePosition = ((ClientPlayerEntity) player).getEyePos();

            Vec3d var25 = ((ClientPlayerEntity) player).getRotationVec(1.0F).multiply(8.0);
            Vec3d var26 = eyePosition.add(var25);
            World var27 = ((ClientPlayerEntity) player).getEntityWorld();
            ClassInitialization.ensureInitialized(RaycastContext.class);
            RaycastContext.ShapeType collider =
                    RaycastContext.ShapeType.COLLIDER;
            FluidHandling none = FluidHandling.NONE;
            RaycastContext clipContext =
                    new RaycastContext(eyePosition, var26, collider, none, (Entity) player);
            BlockHitResult var31 = var27.raycast(clipContext);

            double pickRadius = ((LivingEntity) target).getTargetingMargin();

            Object var38 =
                    ((Optional) var15.expand(pickRadius).raycast(eyePosition, var26))
                            .orElse((Object) null);
            Vec3d var39 = (Vec3d) var38;
            Type type = var31.getType();
            Type miss = Type.MISS;
            if (type != miss && var39 != null) {
                Vec3d location = var31.getPos();
                double var43 = eyePosition.squaredDistanceTo(location);
                double var45 = eyePosition.squaredDistanceTo(var39);
                int var47 =
                        var43 != var45
                                ? (!Double.isNaN(var43) && !Double.isNaN(var45)
                                        ? Double.compare(var43, var45)
                                        : 1)
                                : 0;
                if (var47 < 0) {
                    long var48 = System.nanoTime();

                    int var53 = ((Random) RANDOM).nextInt((short) 700);

                    long var59 = ((long) (700 + var53)) * 1000000L;
                    long obstructionDeadlineNanos2 = var48 + var59;
                    obstructionDeadlineNanos = obstructionDeadlineNanos2;
                }
            }
        }
    }

    public static boolean canTraceBody(Object aura, Object player, Object from, Object to) {
        Object var18 = ((BooleanSetting) ((AttackAura) aura).throughWallsSetting).get();

        if (!((boolean) ((Boolean) var18))) {
            var clientPlayer = (ClientPlayerEntity) player;
            var hit = clientPlayer.getEntityWorld().raycast(new RaycastContext(
                    (Vec3d) from, (Vec3d) to, RaycastContext.ShapeType.COLLIDER,
                    FluidHandling.NONE, clientPlayer));
            return hit.getType() == Type.MISS
                    || ((Vec3d) from).squaredDistanceTo(hit.getPos()) + 1.0e-6
                       >= ((Vec3d) from).squaredDistanceTo((Vec3d) to);
        } else {
            if (!$vm$5d70a814726d0106(aura)) {
                Object var32 =
                        ((ModeSetting) ((AttackAura) aura).gorilaSetting).get();

                return (boolean)
                        (!"FunTime".equals(var32) ? 1 : $vm$9e850105c7105355(player, from, to));
            } else {
                long var23 = System.nanoTime();
                long obstructionDeadlineNanos2 = obstructionDeadlineNanos;

                return (Long.compare(var23, obstructionDeadlineNanos2) >= 0)
                        && $vm$e5679b8117ddba8b(player, from, to);
            }
        }
    }

    public static Object visiblePointBody(Object player, Object box) {
        try {
            Object var11 = player;
            Object var12 = box;
            Vec3d eyePosition = ((ClientPlayerEntity) player).getEyePos();
            Vec3d center = ((Box) box).getCenter();
            Vec3d var15 = null;
            double maxValue = Double.MAX_VALUE;

            double[] var19 = new double[5];

            var19[0] = 0.75;

            var19[1] = 0.55;

            var19[2] = 0.9;

            var19[3] = 0.35;

            var19[4] = 0.15;
            int length = Array.getLength(var19);

            for (int var36 = 0; var36 < length; var36++) {
                double var37 = var19[var36];

                double[] var40 = new double[3];

                var40[0] = 0.5;

                var40[1] = 0.15;

                var40[2] = 0.85;
                int length2 = Array.getLength(var40);

                for (int var51 = 0; var51 < length2; var51++) {
                    double var52 = var40[var51];

                    double[] var55 = new double[3];

                    var55[0] = 0.5;

                    var55[1] = 0.15;

                    var55[2] = 0.85;
                    int length3 = Array.getLength(var55);

                    for (int var66 = 0; var66 < length3; var66++) {
                        double var67 = var55[var66];
                        ClassInitialization.ensureInitialized(Vec3d.class);
                        double minX = ((Box) var12).minX;
                        double maxX = ((Box) var12).maxX;
                        double minX2 = ((Box) var12).minX;

                        double var77 = (maxX - minX2) * var52;
                        double var79 = minX + var77;
                        double minY = ((Box) var12).minY;
                        double maxY = ((Box) var12).maxY;
                        double minY2 = ((Box) var12).minY;

                        double var89 = (maxY - minY2) * var37;
                        double var91 = minY + var89;
                        double minZ = ((Box) var12).minZ;
                        double maxZ = ((Box) var12).maxZ;
                        double minZ2 = ((Box) var12).minZ;

                        double var101 = (maxZ - minZ2) * var67;
                        double var103 = minZ + var101;
                        Vec3d vec3 = new Vec3d(var79, var91, var103);
                        double var106 = vec3.squaredDistanceTo(center);
                        int var108 =
                                var106 != maxValue
                                        ? (!Double.isNaN(var106) && !Double.isNaN(maxValue)
                                                ? Double.compare(var106, maxValue)
                                                : -1)
                                        : 0;
                        if (var108 < 0) {
                            World var109 = ((ClientPlayerEntity) var11).getEntityWorld();
                            ClassInitialization.ensureInitialized(RaycastContext.class);
                            RaycastContext.ShapeType collider =
                                    RaycastContext.ShapeType.COLLIDER;
                            FluidHandling none = FluidHandling.NONE;
                            RaycastContext clipContext =
                                    new RaycastContext(
                                            eyePosition, vec3, collider, none, (Entity) var11);

                            Type type = var109.raycast(clipContext).getType();
                            Type miss = Type.MISS;
                            if (type == miss) {
                                var15 = vec3;
                                maxValue = var106;
                            }
                        }
                    }
                }

                if (var15 != null) {
                    return var15;
                }
            }

            return null;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static boolean $vm$5d70a814726d0106(Object var0) {
        Object var12 = ((BooleanSetting) ((AttackAura) var0).throughWallsSetting).get();

        if (!((boolean) ((Boolean) var12))) return false;
        Object var17 = ((ModeSetting) ((AttackAura) var0).gorilaSetting).get();
        return "Shard".equals(var17);
    }

    public static boolean $vm$9e850105c7105355(Object var0, Object var1, Object var2) {
        World var15 = ((ClientPlayerEntity) var0).getEntityWorld();
        ShapeContext var16 = ShapeContext.of((Entity) var0);

        BiFunction var20 = newBlockTraversal(var15, var16, (Vec3d) var1, (Vec3d) var2);
        Function var21 = newBlockMiss();
        Object var22 =
                BlockView.raycast((Vec3d) var1, (Vec3d) var2, (Object) null, var20, var21);
        Boolean var23 = (Boolean) var22;

        boolean var25 = Boolean.TRUE.equals(var23);
        boolean var26;
        var26 = !var25;

        return var26;
    }

    public static boolean $vm$e5679b8117ddba8b(Object var0, Object var1, Object var2) {
        World var15 = ((ClientPlayerEntity) var0).getEntityWorld();
        ShapeContext var16 = ShapeContext.of((Entity) var0);

        int[] var18 = new int[1];

        var18[0] = 0;

        BiFunction var24 = thinWallTraversal(var15, var16, (Vec3d) var1, (Vec3d) var2, var18);
        Function var25 = thinWallMiss();
        Object var26 =
                BlockView.raycast((Vec3d) var1, (Vec3d) var2, (Object) null, var24, var25);
        Boolean var27 = (Boolean) var26;

        boolean var29 = Boolean.TRUE.equals(var27);
        boolean var30;
        var30 = !var29;

        return var30;
    }

    public static BiFunction<Object, BlockPos, Boolean> $vm$lambdaFactory$204(
            BlockView var0, ShapeContext var1, Vec3d var2, Vec3d var3, int[] var4) {
        return new AuraWallChecks.RecoveredLambda204(var0, var1, var2, var3, var4);
    }

    public static Function<Object, Boolean> $vm$lambdaFactory$205() {
        return AuraWallChecks.RecoveredLambda205.INSTANCE;
    }

    public static BiFunction<Object, BlockPos, Boolean> $vm$lambdaFactory$206(
            BlockView var0, ShapeContext var1, Vec3d var2, Vec3d var3) {
        return new AuraWallChecks.RecoveredLambda206(var0, var1, var2, var3);
    }

    public static Function<Object, Boolean> $vm$lambdaFactory$207() {
        return AuraWallChecks.RecoveredLambda207.INSTANCE;
    }

    public static Function<Block, Boolean> $vm$lambdaFactory$208() {
        return AuraWallChecks.RecoveredLambda208.INSTANCE;
    }

    public static Boolean $vm$access$637(
            BlockView var0,
            ShapeContext var1,
            Vec3d var2,
            Vec3d var3,
            int[] var4,
            Object var5,
            BlockPos var6) {
        return lambda$thinWall$0(var0, var1, var2, var3, var4, var5, var6);
    }

    public static Boolean $vm$access$638(Object var0) {
        return lambda$thinWall$1(var0);
    }

    public static Boolean $vm$access$639(
            BlockView var0,
            ShapeContext var1,
            Vec3d var2,
            Vec3d var3,
            Object var4,
            BlockPos var5) {
        return lambda$onlyNewBlocks$0(var0, var1, var2, var3, var4, var5);
    }

    public static Boolean $vm$access$640(Object var0) {
        return lambda$onlyNewBlocks$1(var0);
    }

    public static Boolean $vm$access$641(Block var0) {
        return lambda$isNew$0(var0);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda204 implements BiFunction {
        private final BlockView capture0;
        private final ShapeContext capture1;
        private final Vec3d capture2;
        private final Vec3d capture3;
        private final int[] capture4;

        public RecoveredLambda204(
                BlockView var1, ShapeContext var2, Vec3d var3, Vec3d var4, int[] var5) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var4;
            this.capture4 = var5;
        }

        @Override
        public Object apply(Object var1, Object var2) {
            return AuraWallChecks.$vm$access$637(
                    this.capture0,
                    this.capture1,
                    this.capture2,
                    this.capture3,
                    this.capture4,
                    var1,
                    (BlockPos) var2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda205 implements Function {
        public static final AuraWallChecks.RecoveredLambda205 INSTANCE =
                new AuraWallChecks.RecoveredLambda205();

        @Override
        public Object apply(Object var1) {
            return AuraWallChecks.$vm$access$638(var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda206 implements BiFunction {
        private final BlockView capture0;
        private final ShapeContext capture1;
        private final Vec3d capture2;
        private final Vec3d capture3;

        public RecoveredLambda206(BlockView var1, ShapeContext var2, Vec3d var3, Vec3d var4) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var4;
        }

        @Override
        public Object apply(Object var1, Object var2) {
            return AuraWallChecks.$vm$access$639(
                    this.capture0,
                    this.capture1,
                    this.capture2,
                    this.capture3,
                    var1,
                    (BlockPos) var2);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda207 implements Function {
        public static final AuraWallChecks.RecoveredLambda207 INSTANCE =
                new AuraWallChecks.RecoveredLambda207();

        @Override
        public Object apply(Object var1) {
            return AuraWallChecks.$vm$access$640(var1);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda208 implements Function {
        public static final AuraWallChecks.RecoveredLambda208 INSTANCE =
                new AuraWallChecks.RecoveredLambda208();

        @Override
        public Object apply(Object var1) {
            return AuraWallChecks.$vm$access$641((Block) var1);
        }
    }
}
