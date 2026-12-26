package diadlo.module.impl.misc.autowarden;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.ItemEntity;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;
import diadlo.module.impl.combat.nightix.recovery.RecordMethods;

public final class CollisionPathPlanner {
    private static final int DEFAULT_NODE_BUDGET = 14000;
    private static final double CLEARANCE_SAMPLE_STEP = 0.35;
    private static final int[][] NEIGHBORS;
    private Object pathPoints;
    private int pathIndex;
    private Object pathTarget;
    private Object lastPosition;
    private int stalledTicks;
    private int replanCooldown;
    private int escapeTicks;
    private Object escapeTarget;
    private final boolean avoidHazards;
    private final int nodeBudget;

    public CollisionPathPlanner() {
        this(false);
    }

    public CollisionPathPlanner(boolean var1) {
        this(var1, 14000);
    }

    public CollisionPathPlanner(boolean var1, int var2) {
        this.avoidHazards = var1;
        this.nodeBudget = var2;
    }

    public void reset() {
        resetBody(this);
    }

    public Vec3d aim(ClientPlayerEntity player, Vec3d target) {
        return (Vec3d) aimBody(this, player, target);
    }

    public static boolean clear(ClientPlayerEntity player, Vec3d from, Vec3d to) {
        return clearDefaultBody(player, from, to);
    }

    public static boolean clear(ClientPlayerEntity player, Vec3d from, Vec3d to, boolean avoidHazards) {
        return clearSweptBody(player, from, to, avoidHazards);
    }

    public static boolean containsHazard(World level, Box bounds) {
        return containsHazardBody(level, bounds);
    }

    public static List path(ClientPlayerEntity player, Vec3d from, Vec3d to) {
        return (List) pathDefaultBody(player, from, to);
    }

    public static List path(ClientPlayerEntity player, Vec3d from, Vec3d to, boolean avoidHazards) {
        return (List) smoothedPathBody(player, from, to, avoidHazards);
    }

    // $VF: synthetic method
    private static int lambda$plan$0(
            CollisionPathPlanner.Node left, CollisionPathPlanner.Node right) {
        return $vm$6add44e6bd5f10b2(left, right);
    }

    // $VF: synthetic method
    private static Comparator<CollisionPathPlanner.Node> nodePriorityComparator() {
        return $vm$lambdaFactory$1752();
    }

    static {
        Object neighbors = createNeighborsBody();
        NEIGHBORS = (int[][]) neighbors;
    }

    public static Object aimBody(Object instance, Object player, Object target) {
        Object var12 = instance;
        Object var13 = player;
        Object var14 = target;
        World var15 = ((ClientPlayerEntity) player).getEntityWorld();
        Vec3d var16 = ((ClientPlayerEntity) player).getEntityPos();
        observeProgressBody(instance, var16);

        if (((CollisionPathPlanner) instance).replanCooldown > 0) {
            int replanCooldown = ((CollisionPathPlanner) instance).replanCooldown - 1;
            ((CollisionPathPlanner) instance).replanCooldown = replanCooldown;
        }

        if (((CollisionPathPlanner) instance).escapeTicks > 0) {
            int escapeTicks = ((CollisionPathPlanner) instance).escapeTicks - 1;
            ((CollisionPathPlanner) instance).escapeTicks = escapeTicks;

            if (((CollisionPathPlanner) instance).escapeTarget != null) {
                Object escapeTarget = ((CollisionPathPlanner) instance).escapeTarget;
                double var29 = var16.squaredDistanceTo((Vec3d) escapeTarget);

                int var33 =
                        var29 != 0.36
                                ? (!Double.isNaN(var29) && !Double.isNaN(0.36)
                                        ? Double.compare(var29, 0.36)
                                        : -1)
                                : 0;
                if (var33 > 0) {
                    Object escapeTarget2 = ((CollisionPathPlanner) instance).escapeTarget;
                    boolean avoidHazards = ((CollisionPathPlanner) instance).avoidHazards;

                    if (clearSweptBody(player, var16, escapeTarget2, avoidHazards)) {
                        return ((CollisionPathPlanner) instance).escapeTarget;
                    }
                }
            }

            ((CollisionPathPlanner) instance).escapeTicks = 0;

            ((CollisionPathPlanner) instance).pathPoints = (Object) null;
        } else {
            if (((CollisionPathPlanner) instance).stalledTicks >= 12) {
                boolean avoidHazards2 = ((CollisionPathPlanner) instance).avoidHazards;
                Object escapeTarget3 = $vm$36ac5a2d00022ee5(player, var16, avoidHazards2);
                ((CollisionPathPlanner) instance).escapeTarget = escapeTarget3;

                ((CollisionPathPlanner) instance).stalledTicks = 0;

                ((CollisionPathPlanner) instance).pathPoints = (Object) null;

                if (((CollisionPathPlanner) instance).escapeTarget != null) {
                    ((CollisionPathPlanner) instance).escapeTicks = 30;
                    return ((CollisionPathPlanner) instance).escapeTarget;
                }
            }
        }

        Vec3d var50 = ((Vec3d) target).subtract(var16);
        double var51 = var50.length();

        int var55 =
                var51 != 24.0
                        ? (!Double.isNaN(var51) && !Double.isNaN(24.0)
                                ? Double.compare(var51, 24.0)
                                : -1)
                        : 0;
        Object var61;
        if (var55 > 0) {
            double var58 = 24.0 / var51;
            Vec3d var60 = var50.multiply(var58);
            var61 = var16.add(var60);
        } else {
            var61 = target;
        }

        boolean avoidHazards3 = ((CollisionPathPlanner) instance).avoidHazards;

        if (clearSweptBody(player, var16, var61, avoidHazards3)) {
            if (((CollisionPathPlanner) instance).stalledTicks < 12) {
                ((CollisionPathPlanner) instance).pathPoints = (Object) null;
                return target;
            }
        }

        boolean var74;
        label168:
        {
            if (((CollisionPathPlanner) instance).pathTarget != null) {
                double var69 =
                        ((Vec3d) ((CollisionPathPlanner) instance).pathTarget)
                                .squaredDistanceTo((Vec3d) target);

                int var73 =
                        var69 != 4.0
                                ? (!Double.isNaN(var69) && !Double.isNaN(4.0)
                                        ? Double.compare(var69, 4.0)
                                        : -1)
                                : 0;
                if (var73 <= 0) {
                    var74 = false;
                    break label168;
                }
            }

            var74 = true;
        }

        boolean var85;
        label156:
        {
            if (((CollisionPathPlanner) instance).pathPoints != null) {
                int pathIndex = ((CollisionPathPlanner) instance).pathIndex;

                int var78 = ((List) ((CollisionPathPlanner) instance).pathPoints).size();
                if (pathIndex < var78) {
                    Object pathPoints = ((CollisionPathPlanner) instance).pathPoints;
                    int pathIndex2 = ((CollisionPathPlanner) instance).pathIndex;
                    Object var81 = ((List) pathPoints).get(pathIndex2);
                    Vec3d var82 = (Vec3d) var81;
                    boolean avoidHazards4 = ((CollisionPathPlanner) instance).avoidHazards;

                    if (!clearSweptBody(player, var16, var82, avoidHazards4)) {
                        var85 = true;
                        break label156;
                    }
                }
            }

            var85 = false;
        }

        label150:
        {
            if (((CollisionPathPlanner) instance).pathPoints != null && !var74 && !var85) {
                int pathIndex3 = ((CollisionPathPlanner) instance).pathIndex;

                int var89 = ((List) ((CollisionPathPlanner) instance).pathPoints).size();
                if (pathIndex3 < var89) {
                    break label150;
                }
            }

            if (((CollisionPathPlanner) instance).replanCooldown == 0) {
                Object pathPoints2 = $vm$39fd7b00eb1e17d2(instance, player, var15, var16, target);
                ((CollisionPathPlanner) instance).pathPoints = pathPoints2;

                ((CollisionPathPlanner) instance).pathIndex = 0;
                ((CollisionPathPlanner) instance).pathTarget = target;

                ((CollisionPathPlanner) instance).stalledTicks = 0;

                ((CollisionPathPlanner) instance).replanCooldown = 5;
            }
        }

        if (((CollisionPathPlanner) instance).pathPoints != null) {
            if (!((List) ((CollisionPathPlanner) instance).pathPoints).isEmpty()) {
                while (true) {
                    int pathIndex4 = ((CollisionPathPlanner) var12).pathIndex;

                    int var103 = ((List) ((CollisionPathPlanner) var12).pathPoints).size() - 1;
                    if (pathIndex4 >= var103) {
                        break;
                    }

                    Object pathPoints3 = ((CollisionPathPlanner) var12).pathPoints;
                    int pathIndex5 = ((CollisionPathPlanner) var12).pathIndex;
                    Object var106 = ((List) pathPoints3).get(pathIndex5);
                    Vec3d var107 = (Vec3d) var106;
                    double var108 = var16.squaredDistanceTo(var107);

                    int var112 =
                            var108 != 0.81
                                    ? (!Double.isNaN(var108) && !Double.isNaN(0.81)
                                            ? Double.compare(var108, 0.81)
                                            : 1)
                                    : 0;
                    if (var112 >= 0) {
                        break;
                    }

                    int pathIndex6 = ((CollisionPathPlanner) var12).pathIndex + 1;
                    ((CollisionPathPlanner) var12).pathIndex = pathIndex6;
                }

                int pathIndex7 = ((CollisionPathPlanner) var12).pathIndex;

                int var121 = ((List) ((CollisionPathPlanner) var12).pathPoints).size() - 1;

                while (true) {
                    int pathIndex8 = ((CollisionPathPlanner) var12).pathIndex;
                    if (var121 <= pathIndex8) {
                        break;
                    }

                    Object var124 = ((List) ((CollisionPathPlanner) var12).pathPoints).get(var121);
                    Vec3d var125 = (Vec3d) var124;
                    double var126 = var16.squaredDistanceTo(var125);

                    int var130 =
                            var126 != 400.0
                                    ? (!Double.isNaN(var126) && !Double.isNaN(400.0)
                                            ? Double.compare(var126, 400.0)
                                            : -1)
                                    : 0;
                    if (var130 <= 0) {
                        Object var132 =
                                ((List) ((CollisionPathPlanner) var12).pathPoints).get(var121);
                        Vec3d var133 = (Vec3d) var132;
                        boolean avoidHazards5 = ((CollisionPathPlanner) var12).avoidHazards;

                        if (clearSweptBody(var13, var16, var133, avoidHazards5)) {
                            pathIndex7 = var121;
                            break;
                        }
                    }

                    var121 += -1;
                }

                ((CollisionPathPlanner) var12).pathIndex = pathIndex7;
                int pathIndex9 = ((CollisionPathPlanner) var12).pathIndex;

                int var140 = ((List) ((CollisionPathPlanner) var12).pathPoints).size() - 1;
                if (pathIndex9 == var140) {
                    Object pathPoints4 = ((CollisionPathPlanner) var12).pathPoints;
                    int pathIndex10 = ((CollisionPathPlanner) var12).pathIndex;
                    Object var143 = ((List) pathPoints4).get(pathIndex10);
                    Vec3d var144 = (Vec3d) var143;
                    double var145 = var16.squaredDistanceTo(var144);

                    int var149 =
                            var145 != 0.81
                                    ? (!Double.isNaN(var145) && !Double.isNaN(0.81)
                                            ? Double.compare(var145, 0.81)
                                            : 1)
                                    : 0;
                    if (var149 < 0) {
                        ((CollisionPathPlanner) var12).pathPoints = (Object) null;
                    }
                }

                if (((CollisionPathPlanner) var12).pathPoints != null) {
                    Object pathPoints5 = ((CollisionPathPlanner) var12).pathPoints;
                    int pathIndex11 = ((CollisionPathPlanner) var12).pathIndex;
                    Object var154 = ((List) pathPoints5).get(pathIndex11);
                    var14 = (Vec3d) var154;
                }

                return var14;
            }
        }

        return target;
    }

    public static boolean clearDefaultBody(Object player, Object from, Object to) {
        return clearSweptBody(player, from, to, false);
    }

    public static boolean clearSweptBody(
            Object player, Object from, Object to, boolean avoidHazards) {
        Object var14 = player;
        boolean var13 = avoidHazards;
        Vec3d var17 = ((Vec3d) to).subtract((Vec3d) from);
        double var18 = var17.length();
        Box boundingBox = ((ClientPlayerEntity) player).getBoundingBox();
        Vec3d var21 = ((ClientPlayerEntity) player).getEntityPos();
        Vec3d var22 = ((Vec3d) from).subtract(var21);

        Box var26 = boundingBox.offset(var22).contract(0.02);

        int var34 = (int) Math.ceil(var18 / 0.35);
        int var35 = Math.max((byte) 1, var34);

        for (int var36 = 1; var36 <= var35; var36++) {
            double var37 = var36;
            double var39 = var35;
            double var41 = var37 / var39;
            Vec3d var43 = var17.multiply(var41);
            Box var44 = var26.offset(var43);

            if (!((ClientPlayerEntity) var14).getEntityWorld().isSpaceEmpty((Entity) var14, var44)) {
                return false;
            }

            if (var13) {
                if (containsHazardBody(((ClientPlayerEntity) var14).getEntityWorld(), var44)) {
                    return false;
                }
            }
        }

        return true;
    }

    public static int $vm$6add44e6bd5f10b2(Object var0, Object var1) {
        double var13 = CollisionPathPlanner.Node.$vm$access$74((CollisionPathPlanner.Node) var0);
        double var15 = CollisionPathPlanner.Node.$vm$access$74((CollisionPathPlanner.Node) var1);
        return Double.compare(var13, var15);
    }

    public static Object pathDefaultBody(Object player, Object from, Object to) {
        return smoothedPathBody(player, from, to, false);
    }

    public static Object smoothedPathBody(
            Object player, Object from, Object to, boolean avoidHazards) {
        Object var14 = player;
        boolean var13 = avoidHazards;
        boolean clearSweptResult = clearSweptBody(player, from, to, avoidHazards);
        Object var18;
        if (clearSweptResult) {
            var18 = List.of(from, to);
        } else {
            ClassInitialization.ensureInitialized(CollisionPathPlanner.class);
            CollisionPathPlanner collisionPathPlanner = new CollisionPathPlanner(avoidHazards);
            World var21 = ((ClientPlayerEntity) player).getEntityWorld();

            var18 =
                    CollisionPathPlanner.Node.$vm$28ba78a46862d33c(
                            collisionPathPlanner, player, var21, from, to, 150000);
        }

        if (var18 != null) {
            if (!((List) var18).isEmpty()) {
                Object last = ((List) var18).getLast();

                double var26 = ((Vec3d) last).squaredDistanceTo((Vec3d) to);

                int var30 =
                        var26 != 0.25
                                ? (!Double.isNaN(var26) && !Double.isNaN(0.25)
                                        ? Double.compare(var26, 0.25)
                                        : -1)
                                : 0;
                if (var30 <= 0) {
                    ClassInitialization.ensureInitialized(ArrayList.class);
                    ArrayList var32 = new ArrayList();
                    var32.add(from);
                    int var33 = 0;

                    while (true) {
                        int var36 = ((List) var18).size() - 1;
                        if (var33 >= var36) {
                            Object last2 = var32.getLast();

                            double var53 = ((Vec3d) last2).squaredDistanceTo((Vec3d) to);

                            int var57 =
                                    var53 != 1.0E-4
                                            ? (!Double.isNaN(var53) && !Double.isNaN(1.0E-4)
                                                    ? Double.compare(var53, 1.0E-4)
                                                    : -1)
                                            : 0;
                            if (var57 > 0) {
                                var32.add(to);
                            }

                            return var32;
                        }

                        int var38 = var33 + 1;

                        int var41 = ((List) var18).size() - 1;

                        while (true) {
                            int var43 = var33 + 1;
                            if (var41 <= var43) {
                                break;
                            }

                            Object last3 = var32.getLast();
                            Vec3d var45 = (Vec3d) last3;
                            Object var46 = ((List) var18).get(var41);
                            Vec3d var47 = (Vec3d) var46;

                            if (clearSweptBody(var14, var45, var47, var13)) {
                                var38 = var41;
                                break;
                            }

                            var41 += -1;
                        }

                        Object var49 = ((List) var18).get(var38);
                        Vec3d var50 = (Vec3d) var49;
                        var32.add(var50);
                        var33 = var38;
                    }
                }
            }
        }

        return null;
    }

    public static void resetBody(Object instance) {
        ((CollisionPathPlanner) instance).pathPoints = (Object) null;

        ((CollisionPathPlanner) instance).pathIndex = 0;

        ((CollisionPathPlanner) instance).pathTarget = (Object) null;

        ((CollisionPathPlanner) instance).lastPosition = (Object) null;

        ((CollisionPathPlanner) instance).escapeTicks = 0;
        ((CollisionPathPlanner) instance).replanCooldown = 0;
        ((CollisionPathPlanner) instance).stalledTicks = 0;

        ((CollisionPathPlanner) instance).escapeTarget = (Object) null;
    }

    public static boolean containsHazardBody(Object level, Object bounds) {
        Object var11 = level;

        Box var15 = ((Box) bounds).expand(0.25);
        ClassInitialization.ensureInitialized(Mutable.class);
        Mutable mutableBlockPos = new Mutable();

        int var21 = (int) Math.floor(var15.maxX);

        int var26 = (int) Math.floor(var15.maxY);

        int var31 = (int) Math.floor(var15.maxZ);

        double var34 = Math.floor(var15.minX);

        for (int var36 = (int) var34; var36 <= var21; var36++) {
            double var39 = Math.floor(var15.minY);

            for (int var41 = (int) var39; var41 <= var26; var41++) {
                double var44 = Math.floor(var15.minZ);

                for (int var46 = (int) var44; var46 <= var31; var46++) {
                    Mutable var47 = mutableBlockPos.set(var36, var41, var46);

                    if (isHazardStateBody(((World) var11).getBlockState(var47))) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static Comparator $vm$access$99() {
        return nodePriorityComparator();
    }

    public static int[][] $vm$access$100() {
        return NEIGHBORS;
    }

    public static boolean $vm$access$101(CollisionPathPlanner var0) {
        return var0.avoidHazards;
    }

    public static Object $vm$36ac5a2d00022ee5(Object var0, Object var1, boolean var2) {
        Object var13 = var0;
        Object var14 = var1;
        boolean var12 = var2;
        int var15 = 6;

        while (true) {
            if (var15 < 2) {
                return null;
            }

            double var19 = var15;

            Vec3d var23 = ((Vec3d) var14).add(0.0, var19, 0.0);

            if (clearSweptBody(var13, var14, var23, var12)) {
                return var23;
            }

            var15 += -1;
        }
    }

    public static Object $vm$39fd7b00eb1e17d2(
            Object var0, Object var1, Object var2, Object var3, Object var4) {
        int nodeBudget = ((CollisionPathPlanner) var0).nodeBudget;
        return CollisionPathPlanner.Node.$vm$28ba78a46862d33c(
                var0, var1, var2, var3, var4, nodeBudget);
    }

    public static void observeProgressBody(Object instance, Object position) {
        label25:
        {
            if (((CollisionPathPlanner) instance).lastPosition != null) {
                Object lastPosition = ((CollisionPathPlanner) instance).lastPosition;
                double var15 = ((Vec3d) position).squaredDistanceTo((Vec3d) lastPosition);

                int var19 =
                        var15 != 4.0E-4
                                ? (!Double.isNaN(var15) && !Double.isNaN(4.0E-4)
                                        ? Double.compare(var15, 4.0E-4)
                                        : 1)
                                : 0;
                if (var19 < 0) {
                    int stalledTicks = ((CollisionPathPlanner) instance).stalledTicks + 1;
                    ((CollisionPathPlanner) instance).stalledTicks = stalledTicks;
                    break label25;
                }
            }

            int var28 = ((CollisionPathPlanner) instance).stalledTicks - 2;
            int stalledTicks2 = Math.max((byte) 0, var28);
            ((CollisionPathPlanner) instance).stalledTicks = stalledTicks2;
        }

        ((CollisionPathPlanner) instance).lastPosition = position;
    }

    public static boolean isHazardStateBody(Object state) {
        Fluid type = ((BlockState) state).getFluidState().getFluid();
        FlowableFluid lava = Fluids.LAVA;

        if (!(!type.matchesType(lava))) return true;
        Block fire = Blocks.FIRE;
        if (!(!((BlockState) state).isOf(fire))) return true;
        Block soulFire = Blocks.SOUL_FIRE;
        if (!(!((BlockState) state).isOf(soulFire))) return true;
        TagKey fire2 = BlockTags.FIRE;
        return !(!((BlockState) state).isIn(fire2));
    }

    public static Object createNeighborsBody() {
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var9 = new ArrayList();
        int var10 = -1;

        while (true) {
            if (var10 > 1) {
                int[][] var22 = new int[0][];
                Object[] var23 = var9.toArray((Object[]) var22);
                return (int[][]) var23;
            }

            int var12 = -1;

            while (true) {
                if (var12 > 1) {
                    var10++;
                    break;
                }

                int var14 = -1;

                while (true) {
                    if (var14 > 1) {
                        var12++;
                        break;
                    }

                    if (var10 != 0 || var12 != 0 || var14 != 0) {
                        int[] var17 = new int[3];

                        var17[0] = var10;

                        var17[1] = var12;

                        var17[2] = var14;
                        var9.add(var17);
                    }

                    var14++;
                }
            }
        }
    }

    public static boolean $vm$376d3e9de218a940(Object var0, Object var1, Object var2) {
        EntityPose standing = EntityPose.STANDING;
        EntityDimensions dimensions = ((ClientPlayerEntity) var1).getDimensions(standing);
        Vec3d var17 = ((ItemEntity) var2).getEntityPos();
        Box var18 = dimensions.getBoxAt(var17);
        Box boundingBox = ((ItemEntity) var2).getBoundingBox();

        if (!(!containsHazard((World) var0, boundingBox))) return false;
        Box var23 = var18.contract(0.01);
        if (!((ClientWorld) var0).isSpaceEmpty((Entity) var1, var23)) return false;
        return !containsHazard((World) var0, var18);
    }

    public static Object $vm$0519246b7f037622(Object var0, Object var1, Object var2) {
        ClassInitialization.ensureInitialized(Vec3d.class);
        double x = ((Vec3d) var2).x;
        double var17 = -25.0;
        double z = ((Vec3d) var2).z;
        Vec3d vec3 = new Vec3d(x, var17, z);
        World var22 = ((ClientPlayerEntity) var0).getEntityWorld();
        BlockPos var23 = BlockPos.ofFloored((Position) var2);

        if (!var22.isChunkLoaded(var23)) {
            return vec3;
        } else {
            if (clear((ClientPlayerEntity) var0, vec3, (Vec3d) var2)) {
                return vec3;
            } else {
                Object safeResult = WardenChestRoute.safeBody(var1);

                if (clear((ClientPlayerEntity) var0, (Vec3d) safeResult, (Vec3d) var2)) {
                    return WardenChestRoute.safeBody(var1);
                } else {
                    ClassInitialization.ensureInitialized(Vec3d.class);

                    double x2 = ((Vec3d) WardenChestRoute.safeBody(var1)).x;
                    double var32 = -25.0;

                    double z2 = ((Vec3d) WardenChestRoute.safeBody(var1)).z;
                    Object var37 = new Vec3d(x2, var32, z2);
                    World var38 = ((ClientPlayerEntity) var0).getEntityWorld();
                    EntityPose standing = EntityPose.STANDING;

                    Box var45 =
                            ((ClientPlayerEntity) var0)
                                    .getDimensions(standing)
                                    .getBoxAt((Vec3d) var37)
                                    .contract(0.02);

                    if (!var38.isSpaceEmpty((Entity) var0, var45)) {
                        var37 = WardenChestRoute.safeBody(var1);
                    }

                    return var37;
                }
            }
        }
    }

    public static double $vm$85d5e4ed79372ad9(
            Object var0,
            Object var1,
            Object var2,
            Object var3,
            boolean var4,
            double var5,
            Object var7,
            double var8) {
        boolean var19 = var4;

        double eyeHeight = ((ClientPlayerEntity) var1).getEyeHeight(((ClientPlayerEntity) var1).getPose());

        Vec3d var36 = ((Vec3d) var3).add(0.0, eyeHeight, 0.0);
        ClassInitialization.ensureInitialized(Box.class);

        Vec3d var41 =
                WardenVisibility.closestPoint(
                        new Box((BlockPos) var2).contract(0.05), var36);

        double var44 = var5 - 0.35;
        double var46 = var36.squaredDistanceTo(var41);
        double var50 = var44 * var44;
        int var52 =
                var46 != var50
                        ? (!Double.isNaN(var46) && !Double.isNaN(var50)
                                ? Double.compare(var46, var50)
                                : -1)
                        : 0;
        if (var52 > 0) {
            return Double.POSITIVE_INFINITY;
        } else {
            Vec3d var55 = Vec3d.ofCenter((Vec3i) var2);
            double x = ((Vec3d) var3).x;
            double x2 = var55.x;
            double var60 = x - x2;
            double z = ((Vec3d) var3).z;
            double z2 = var55.z;
            double var66 = z - z2;
            double var68 = Math.hypot(var60, var66);
            double y = var36.y;

            double y2 = ((BlockPos) var2).getY();
            int var75 =
                    y != y2
                            ? (!Double.isNaN(y) && !Double.isNaN(y2) ? Double.compare(y, y2) : 1)
                            : 0;
            boolean var76;
            var76 = var75 < 0;

            double var81 = ((Vec3d) var3).distanceTo((Vec3d) var7) * 0.15;
            double var83;
            if (var76) {
                var83 = 0.0;
            } else {
                var83 = 3.0;
            }

            double var85 = var81 + var83;

            double var89 = var68 * 1.2;
            double var91 = var85 + var89;
            double var93;
            if (var19) {
                var93 = 5.0;
            } else {
                var93 = 0.0;
            }

            double var95 = var91 - var93;
            int var97 =
                    var95 != var8
                            ? (!Double.isNaN(var95) && !Double.isNaN(var8)
                                    ? Double.compare(var95, var8)
                                    : -1)
                            : 0;
            if (var97 >= 0) {
                return Double.POSITIVE_INFINITY;
            } else {
                EntityPose standing = EntityPose.STANDING;

                Box var102 =
                        ((ClientPlayerEntity) var1).getDimensions(standing).getBoxAt((Vec3d) var3);

                Box var105 = var102.contract(0.01);

                if (((ClientWorld) var0).isSpaceEmpty((Entity) var1, var105)) {
                    if (!containsHazard((World) var0, var102)) {
                        if (WardenVisibility.visible(
                                        (ClientWorld) var0, (ClientPlayerEntity) var1, var36, (BlockPos) var2, var5)
                                != null) {
                            Box var113 = var102.expand(1.5);

                            if (containsHazard((World) var0, var113)) {
                                var95 += 4.0;
                            }

                            return var95;
                        }
                    }
                }

                return Double.POSITIVE_INFINITY;
            }
        }
    }

    public static Comparator<CollisionPathPlanner.Node> $vm$lambdaFactory$1752() {
        return CollisionPathPlanner.RecoveredLambda1752.INSTANCE;
    }

    public static int $vm$access$1916(
            CollisionPathPlanner.Node var0, CollisionPathPlanner.Node var1) {
        return lambda$plan$0(var0, var1);
    }

    public record Node(
            long key, int x, int y, int z, double g, double f, CollisionPathPlanner.Node parent) {
        public Node(
                long key,
                int x,
                int y,
                int z,
                double g,
                double f,
                CollisionPathPlanner.Node parent) {
            this.key = key;
            this.x = x;
            this.y = y;
            this.z = z;
            this.g = g;
            this.f = f;
            this.parent = parent;
        }

        @Override
        public final String toString() {
            return (String) toStringBody(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeBody(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsBody(this, other);
        }

        public long key() {
            return keyBody(this);
        }

        public int x() {
            return $vm$da5a0d159ed47296(this);
        }

        public int y() {
            return $vm$bb1de2368a9ceacd(this);
        }

        public int z() {
            return $vm$d0d1679ebcd28d3e(this);
        }

        public double g() {
            return $vm$705d04ccca609b90(this);
        }

        public double f() {
            return $vm$d2a37ede039327d9(this);
        }

        public CollisionPathPlanner.Node parent() {
            return (CollisionPathPlanner.Node) parentBody(this);
        }

        // $VF: synthetic method
        private static String 戀聒醒(CollisionPathPlanner.Node var0) {
            return RecordMethods.toString(
                    var0,
                    CollisionPathPlanner.Node.class,
                    "key;x;y;z;g;f;parent",
                    "1:key\n1:x\n1:y\n1:z\n1:g\n1:f\n1:parent");
        }

        // $VF: synthetic method
        private static int 愱晦毭(CollisionPathPlanner.Node var0) {
            return RecordMethods.hashCode(
                    var0,
                    CollisionPathPlanner.Node.class,
                    "key;x;y;z;g;f;parent",
                    "1:key\n1:x\n1:y\n1:z\n1:g\n1:f\n1:parent");
        }

        // $VF: synthetic method
        private static boolean 鋰嵼贕(CollisionPathPlanner.Node var0, Object var1) {
            return RecordMethods.equals(
                    var0,
                    var1,
                    CollisionPathPlanner.Node.class,
                    "key;x;y;z;g;f;parent",
                    "1:key\n1:x\n1:y\n1:z\n1:g\n1:f\n1:parent");
        }

        public static boolean equalsBody(Object instance, Object other) {
            return 鋰嵼贕((CollisionPathPlanner.Node) instance, other);
        }

        public static double $vm$d2a37ede039327d9(Object var0) {
            return ((CollisionPathPlanner.Node) var0).f;
        }

        public static double $vm$705d04ccca609b90(Object var0) {
            return ((CollisionPathPlanner.Node) var0).g;
        }

        public static int hashCodeBody(Object instance) {
            return 愱晦毭((CollisionPathPlanner.Node) instance);
        }

        public static long keyBody(Object instance) {
            return ((CollisionPathPlanner.Node) instance).key;
        }

        public static Object parentBody(Object instance) {
            return ((CollisionPathPlanner.Node) instance).parent;
        }

        public static Object toStringBody(Object instance) {
            return 戀聒醒((CollisionPathPlanner.Node) instance);
        }

        public static int $vm$da5a0d159ed47296(Object var0) {
            return ((CollisionPathPlanner.Node) var0).x;
        }

        public static int $vm$bb1de2368a9ceacd(Object var0) {
            return ((CollisionPathPlanner.Node) var0).y;
        }

        public static int $vm$d0d1679ebcd28d3e(Object var0) {
            return ((CollisionPathPlanner.Node) var0).z;
        }

        public static double $vm$access$74(CollisionPathPlanner.Node var0) {
            return var0.f;
        }

        public static Object $vm$28ba78a46862d33c(
                Object var0, Object var1, Object var2, Object var3, Object var4, int var5) {
            try {
                Object var16 = var0;
                Object var17 = var2;
                int var15 = var5;
                double x = ((Vec3d) var3).x;

                double var26 = ((Vec3d) var3).y + 0.1;
                double z = ((Vec3d) var3).z;
                BlockPos var30 = BlockPos.ofFloored(x, var26, z);
                int x2 = var30.getX();
                int y = var30.getY();
                int z2 = var30.getZ();

                if (!$vm$0ec224ffbf2940b3(var2, x2, y, z2)) {
                    int x3 = var30.getX();

                    int var38 = var30.getY() + 1;
                    int z3 = var30.getZ();

                    if (!$vm$0ec224ffbf2940b3(var2, x3, var38, z3)) {
                        return null;
                    }

                    var30 = var30.up();
                }

                BlockPos var42 = BlockPos.ofFloored((Position) var4);
                ClassInitialization.ensureInitialized(PriorityQueue.class);
                Comparator var43 = CollisionPathPlanner.$vm$access$99();
                PriorityQueue priorityQueue = new PriorityQueue(var43);
                ClassInitialization.ensureInitialized(HashMap.class);
                HashMap var45 = new HashMap();
                ClassInitialization.ensureInitialized(CollisionPathPlanner.Node.class);
                long var46 = var30.asLong();
                int x4 = var30.getX();
                int y2 = var30.getY();
                int z4 = var30.getZ();

                int x5 = var30.getX();
                int y3 = var30.getY();
                int z5 = var30.getZ();
                double var56 = $vm$752224c8ca79132c(x5, y3, z5, var42);

                CollisionPathPlanner.Node node =
                        new CollisionPathPlanner.Node(
                                var46,
                                x4,
                                y2,
                                z4,
                                0.0,
                                var56,
                                (CollisionPathPlanner.Node) ((Object) null));
                priorityQueue.add(node);

                Long key = node.key;

                Double var65 = 0.0;
                var45.put(key, var65);
                CollisionPathPlanner.Node var66 = node;
                double f = node.f;
                int var69 = 0;

                while (true) {
                    if (priorityQueue.isEmpty()) {
                        break;
                    }

                    if ((var69++) >= var15) {
                        break;
                    }

                    Object var72 = priorityQueue.poll();
                    CollisionPathPlanner.Node var73 = (CollisionPathPlanner.Node) var72;
                    double g = var73.g;

                    Long key2 = var73.key;

                    Double maxValue = Double.MAX_VALUE;
                    Object orDefault = var45.getOrDefault(key2, maxValue);

                    double var84 = (Double) orDefault;
                    int var86 =
                            g != var84
                                    ? (!Double.isNaN(g) && !Double.isNaN(var84)
                                            ? Double.compare(g, var84)
                                            : -1)
                                    : 0;
                    if (var86 <= 0) {
                        int x6 = var73.x;
                        int y4 = var73.y;
                        int z6 = var73.z;
                        double var90 = $vm$752224c8ca79132c(x6, y4, z6, var42);
                        int var92 =
                                var90 != f
                                        ? (!Double.isNaN(var90) && !Double.isNaN(f)
                                                ? Double.compare(var90, f)
                                                : 1)
                                        : 0;
                        if (var92 < 0) {
                            f = var90;
                            var66 = var73;
                        }

                        int var95 =
                                var90 != 1.5
                                        ? (!Double.isNaN(var90) && !Double.isNaN(1.5)
                                                ? Double.compare(var90, 1.5)
                                                : 1)
                                        : 0;
                        if (var95 <= 0) {
                            var66 = var73;
                            break;
                        }

                        int[][] var96 = CollisionPathPlanner.$vm$access$100();
                        int length = Array.getLength(var96);

                        for (int var98 = 0; var98 < length; var98++) {
                            Object var99 = ((Object[]) var96)[var98];
                            int x7 = var73.x;

                            int var102 = ((int[]) var99)[0];
                            int var103 = x7 + var102;
                            int y5 = var73.y;

                            int var106 = ((int[]) var99)[1];
                            int var107 = y5 + var106;
                            int z7 = var73.z;

                            int var110 = ((int[]) var99)[2];
                            int var111 = z7 + var110;
                            ClassInitialization.ensureInitialized(BlockPos.class);
                            BlockPos blockPos = new BlockPos(var103, var107, var111);

                            if (((World) var17).isChunkLoaded(blockPos)) {
                                int var116 = ((World) var17).getBottomY() + 1;
                                if (var107 >= var116) {
                                    int var119 = ((World) var17).getTopYInclusive() - 2;
                                    if (var107 <= var119) {
                                        if ($vm$0ec224ffbf2940b3(var17, var103, var107, var111)) {
                                            if (CollisionPathPlanner.$vm$access$101(
                                                    (CollisionPathPlanner) var16)) {
                                                if ($vm$988465e06435225c(
                                                        var17, var103, var107, var111)) {
                                                    continue;
                                                }

                                                int var124 = var107 + 1;

                                                if ($vm$988465e06435225c(
                                                        var17, var103, var124, var111)) {
                                                    continue;
                                                }
                                            }

                                            if (((int[]) var99)[0] != 0) {
                                                if (((int[]) var99)[2] != 0) {
                                                    int x8 = var73.x;

                                                    int var132 = ((int[]) var99)[0];
                                                    int var133 = x8 + var132;
                                                    int y6 = var73.y;
                                                    int z8 = var73.z;

                                                    if (!$vm$0ec224ffbf2940b3(
                                                            var17, var133, y6, z8)) {
                                                        continue;
                                                    }

                                                    int x9 = var73.x;
                                                    int y7 = var73.y;
                                                    int z9 = var73.z;

                                                    int var141 = ((int[]) var99)[2];
                                                    int var142 = z9 + var141;

                                                    if (!$vm$0ec224ffbf2940b3(
                                                            var17, x9, y7, var142)) {
                                                        continue;
                                                    }
                                                }
                                            }

                                            int var145 = ((int[]) var99)[1];
                                            label143:
                                            if (var145 != 0) {
                                                if (((int[]) var99)[0] == 0) {
                                                    if (((int[]) var99)[2] == 0) {
                                                        break label143;
                                                    }
                                                }

                                                int x10 = var73.x;
                                                int z10 = var73.z;

                                                if (!$vm$0ec224ffbf2940b3(
                                                        var17, x10, var107, z10)) {
                                                    continue;
                                                }

                                                int y8 = var73.y;

                                                if (!$vm$0ec224ffbf2940b3(
                                                        var17, var103, y8, var111)) {
                                                    continue;
                                                }
                                            }

                                            int var156 = ((int[]) var99)[0];

                                            int var158 = ((int[]) var99)[0];
                                            int var159 = var156 * var158;

                                            int var161 = ((int[]) var99)[1];

                                            int var163 = ((int[]) var99)[1];
                                            int var164 = var161 * var163;
                                            int var165 = var159 + var164;

                                            int var167 = ((int[]) var99)[2];

                                            int var169 = ((int[]) var99)[2];
                                            int var170 = var167 * var169;

                                            double var174 = Math.sqrt((double) (var165 + var170));

                                            double var178 = var73.g + var174;
                                            boolean var180 =
                                                    $vm$8182eb6b21eee575(
                                                            var17, var103, var107, var111);
                                            double var181;
                                            if (var180) {
                                                var181 = 0.6;
                                            } else {
                                                var181 = 0.0;
                                            }

                                            double var183;
                                            double var187;
                                            label132:
                                            {
                                                var183 = var178 + var181;

                                                if (CollisionPathPlanner.$vm$access$101(
                                                        (CollisionPathPlanner) var16)) {
                                                    if ($vm$86beed2f67730c34(
                                                            var17, var103, var107, var111)) {
                                                        var187 = 3.0;
                                                        break label132;
                                                    }
                                                }

                                                var187 = 0.0;
                                            }

                                            double var189 = var183 + var187;
                                            long var191 = BlockPos.asLong(var103, var107, var111);
                                            Long var193 = var191;

                                            Double maxValue2 = Double.MAX_VALUE;
                                            Object orDefault2 =
                                                    var45.getOrDefault(var193, maxValue2);

                                            double var199 = (Double) orDefault2;
                                            int var201 =
                                                    var189 != var199
                                                            ? (!Double.isNaN(var189)
                                                                            && !Double.isNaN(var199)
                                                                    ? Double.compare(var189, var199)
                                                                    : -1)
                                                            : 0;
                                            if (var201 < 0) {
                                                Long var202 = var191;
                                                Double var203 = var189;
                                                var45.put(var202, var203);
                                                ClassInitialization.ensureInitialized(
                                                        CollisionPathPlanner.Node.class);

                                                double var213 =
                                                        $vm$752224c8ca79132c(
                                                                        var103, var107, var111,
                                                                        var42)
                                                                * 1.3;
                                                double var215 = var189 + var213;
                                                CollisionPathPlanner.Node node2 =
                                                        new CollisionPathPlanner.Node(
                                                                var191, var103, var107, var111,
                                                                var189, var215, var73);
                                                priorityQueue.add(node2);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (var66 == node) {
                    return null;
                } else {
                    ClassInitialization.ensureInitialized(ArrayList.class);

                    ArrayList var219;
                    for (var219 = new ArrayList(); var66 != null; var66 = var66.parent) {
                        ClassInitialization.ensureInitialized(Vec3d.class);

                        double var225 = ((double) var66.x) + 0.5;

                        double var232 = ((double) var66.y) + 0.05;

                        double var239 = ((double) var66.z) + 0.5;
                        Vec3d vec3 = new Vec3d(var225, var232, var239);
                        var219.add(vec3);
                    }

                    Collections.reverse(var219);

                    int var244 =
                            f != 1.5
                                    ? (!Double.isNaN(f) && !Double.isNaN(1.5)
                                            ? Double.compare(f, 1.5)
                                            : 1)
                                    : 0;
                    if (var244 <= 0) {
                        var219.add(var4);
                    }

                    return var219;
                }
            } catch (Throwable recoveredFailure) {
                throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
            }
        }

        public static boolean $vm$0ec224ffbf2940b3(Object var0, int var1, int var2, int var3) {
            if (!$vm$68f6a8609ea3aa3a(var0, var1, var2, var3)) return false;
            int var19 = var2 + 1;
            if (!$vm$68f6a8609ea3aa3a(var0, var1, var19, var3)) return false;
            int var22 = var2 - 1;
            return !$vm$573a670a7a6370d0(var0, var1, var22, var3);
        }

        public static double $vm$752224c8ca79132c(int var0, int var1, int var2, Object var3) {
            int x = ((BlockPos) var3).getX();

            double var19 = var0 - x;
            int y = ((BlockPos) var3).getY();

            double var23 = var1 - y;
            int z = ((BlockPos) var3).getZ();

            double var27 = var2 - z;
            double var31 = var19 * var19;
            double var35 = var23 * var23;
            double var37 = var31 + var35;
            double var41 = var27 * var27;

            return Math.sqrt(var37 + var41);
        }

        public static boolean $vm$8182eb6b21eee575(Object var0, int var1, int var2, int var3) {
            int var18 = var1 + 1;

            if (!$vm$68f6a8609ea3aa3a(var0, var18, var2, var3)) return true;
            int var21 = var1 - 1;
            if (!$vm$68f6a8609ea3aa3a(var0, var21, var2, var3)) return true;
            int var24 = var3 + 1;
            if (!$vm$68f6a8609ea3aa3a(var0, var1, var2, var24)) return true;
            int var27 = var3 - 1;
            if (!$vm$68f6a8609ea3aa3a(var0, var1, var2, var27)) return true;
            int var30 = var2 + 2;
            if (!$vm$68f6a8609ea3aa3a(var0, var1, var30, var3)) return true;
            int var33 = var2 - 1;
            return !$vm$68f6a8609ea3aa3a(var0, var1, var33, var3);
        }

        public static boolean $vm$86beed2f67730c34(Object var0, int var1, int var2, int var3) {
            Object var16 = var0;
            int var13 = var1;
            int var14 = var2;
            int var15 = var3;
            int var17 = 0;

            while (true) {
                if (var17 > 1) {
                    int var37 = var14 + 2;

                    if (!(!$vm$988465e06435225c(var16, var13, var37, var15))) return true;
                    int var40 = var14 - 1;
                    return !(!$vm$988465e06435225c(var16, var13, var40, var15));
                }

                int var20 = var13 + 1;
                int var21 = var14 + var17;

                if ($vm$988465e06435225c(var16, var20, var21, var15)) {
                    break;
                }

                int var24 = var13 - 1;
                int var25 = var14 + var17;

                if ($vm$988465e06435225c(var16, var24, var25, var15)) {
                    break;
                }

                int var27 = var14 + var17;

                int var29 = var15 + 1;

                if ($vm$988465e06435225c(var16, var13, var27, var29)) {
                    break;
                }

                int var31 = var14 + var17;

                int var33 = var15 - 1;

                if ($vm$988465e06435225c(var16, var13, var31, var33)) {
                    break;
                }

                var17++;
            }

            return true;
        }

        public static boolean $vm$988465e06435225c(Object var0, int var1, int var2, int var3) {
            ClassInitialization.ensureInitialized(BlockPos.class);
            BlockPos blockPos = new BlockPos(var1, var2, var3);

            return CollisionPathPlanner.isHazardStateBody(((World) var0).getBlockState(blockPos));
        }

        public static boolean $vm$573a670a7a6370d0(Object var0, int var1, int var2, int var3) {
            ClassInitialization.ensureInitialized(BlockPos.class);
            BlockPos blockPos = new BlockPos(var1, var2, var3);

            VoxelShape collisionShape =
                    ((World) var0)
                            .getBlockState(blockPos)
                            .getCollisionShape((BlockView) var0, blockPos);

            if (!(!collisionShape.isEmpty())) return false;
            Axis y = Axis.Y;
            double var22 = collisionShape.getMax(y);
            int var26 =
                    var22 != 1.0
                            ? (!Double.isNaN(var22) && !Double.isNaN(1.0)
                                    ? Double.compare(var22, 1.0)
                                    : -1)
                            : 0;
            return var26 > 0;
        }

        public static boolean $vm$68f6a8609ea3aa3a(Object var0, int var1, int var2, int var3) {
            ClassInitialization.ensureInitialized(BlockPos.class);
            BlockPos blockPos = new BlockPos(var1, var2, var3);
            BlockState blockState = ((World) var0).getBlockState(blockPos);

            if (!blockState.getCollisionShape((BlockView) var0, blockPos).isEmpty()) return false;
            FluidState fluidState = blockState.getFluidState();
            TagKey lava = FluidTags.LAVA;
            return !fluidState.isIn(lava);
        }
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1752 implements Comparator {
        public static final CollisionPathPlanner.RecoveredLambda1752 INSTANCE =
                new CollisionPathPlanner.RecoveredLambda1752();

        @Override
        public int compare(Object var1, Object var2) {
            return CollisionPathPlanner.$vm$access$1916(
                    (CollisionPathPlanner.Node) var1, (CollisionPathPlanner.Node) var2);
        }
    }
}
