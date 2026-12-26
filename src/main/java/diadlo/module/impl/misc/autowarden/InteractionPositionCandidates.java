package diadlo.module.impl.misc.autowarden;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import net.minecraft.entity.EntityPose;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class InteractionPositionCandidates {
    private InteractionPositionCandidates() {}

    public static List candidates(
            Box var0,
            List var1,
            Vec3d var2,
            double var3,
            LookRotation var5,
            SegmentBoxPredicate var6,
            float var7,
            float var8,
            int var9) {
        return (List) candidatesBody(var0, var1, var2, var3, var5, var6, var7, var8, var9);
    }

    public static Vec3d closestPoint(Box box, Vec3d point) {
        return (Vec3d) closestPointBody(box, point);
    }

    public static List 方徥(Box var0, Vec3d var1) {
        return (List) $vm$d45e706a62c1fadf(var0, var1);
    }

    public static boolean is_visible(World var0, Vec3d var1, Vec3d var2, Box var3) {
        return is_visibleBody(var0, var1, var2, var3);
    }

    // $VF: synthetic method
    private static boolean lambda$is_visible$0(
            World var0, Vec3d var1, Vec3d var2, Box var3, BlockPos var4) {
        return $vm$4b2bc03b58604f3c(var0, var1, var2, var3, var4);
    }

    // $VF: synthetic method
    private static Predicate<BlockPos> 峮憕操(World var0, Vec3d var1, Vec3d var2, Box var3) {
        return $vm$lambdaFactory$1452(var0, var1, var2, var3);
    }

    public static Object candidatesBody(
            Object var0,
            Object var1,
            Object var2,
            double var3,
            Object var5,
            Object var6,
            float var7,
            float var8,
            int var9) {
        Object var24 = var0;
        double var19 = var3;
        Object var27 = var5;
        Object var28 = var6;
        float var21 = var7;
        float var22 = var8;
        int var23 = var9;
        double xsize = ((Box) var0).getLengthX();

        int var34 =
                xsize != 0.0
                        ? (!Double.isNaN(xsize) && !Double.isNaN(0.0)
                                ? Double.compare(xsize, 0.0)
                                : -1)
                        : 0;
        double var35;
        if (var34 > 0) {
            var35 = 0.01;
        } else {
            var35 = 0.0;
        }

        double ysize = ((Box) var0).getLengthY();

        int var42 =
                ysize != 0.0
                        ? (!Double.isNaN(ysize) && !Double.isNaN(0.0)
                                ? Double.compare(ysize, 0.0)
                                : -1)
                        : 0;
        double var43;
        if (var42 > 0) {
            var43 = 0.01;
        } else {
            var43 = 0.0;
        }

        double zsize = ((Box) var0).getLengthZ();

        int var50 =
                zsize != 0.0
                        ? (!Double.isNaN(zsize) && !Double.isNaN(0.0)
                                ? Double.compare(zsize, 0.0)
                                : -1)
                        : 0;
        double var51;
        if (var50 > 0) {
            var51 = 0.01;
        } else {
            var51 = 0.0;
        }

        Box var53 = ((Box) var0).contract(var35, var43, var51);
        Object var54 = $vm$d45e706a62c1fadf(var53, var2);
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var55 = new ArrayList();
        Iterator var56 = ((List) var1).iterator();

        while (true) {
            if (!var56.hasNext()) {
                return var55;
            }

            Object var58 = var56.next();
            Vec3d var59 = (Vec3d) var58;
            Object closestPointResult = closestPointBody(var53, var59);
            LookRotation.$vm$2348606e6e0f7da7(
                    var55,
                    var59,
                    closestPointResult,
                    var24,
                    var19,
                    var27,
                    var28,
                    var21,
                    var22,
                    var23);
            Iterator var61 = ((List) var54).iterator();

            while (true) {
                if (!var61.hasNext()) {
                    break;
                }

                Object var63 = var61.next();
                Vec3d var64 = (Vec3d) var63;
                LookRotation.$vm$2348606e6e0f7da7(
                        var55, var59, var64, var24, var19, var27, var28, var21, var22, var23);
            }
        }
    }

    public static boolean $vm$4b2bc03b58604f3c(
            Object var0, Object var1, Object var2, Object var3, Object var4) {
        BlockHitResult var21 =
                ((World) var0)
                        .getBlockState((BlockPos) var4)
                        .getOutlineShape((BlockView) var0, (BlockPos) var4)
                        .raycast((Vec3d) var1, (Vec3d) var2, (BlockPos) var4);
        if (!(var21 != null)) return true;
        Vec3d location = var21.getPos();
        return !(!((Box) var3).contains(location));
    }

    public static Object closestPointBody(Object box, Object point) {
        ClassInitialization.ensureInitialized(Vec3d.class);
        double x = ((Vec3d) point).x;
        double minX = ((Box) box).minX;
        double maxX = ((Box) box).maxX;
        double var19 = MathHelper.clamp(x, minX, maxX);
        double y = ((Vec3d) point).y;
        double minY = ((Box) box).minY;
        double maxY = ((Box) box).maxY;
        double var27 = MathHelper.clamp(y, minY, maxY);
        double z = ((Vec3d) point).z;
        double minZ = ((Box) box).minZ;
        double maxZ = ((Box) box).maxZ;
        double var35 = MathHelper.clamp(z, minZ, maxZ);
        return new Vec3d(var19, var27, var35);
    }

    public static boolean is_visibleBody(Object var0, Object var1, Object var2, Object var3) {
        Box var19 = ((Box) var3).expand(1.0E-10);
        Predicate var22 = 峮憕操((World) var0, (Vec3d) var1, (Vec3d) var2, var19);
        return VoxelSegmentTraversal.allCellsMatch((Vec3d) var1, (Vec3d) var2, var22);
    }

    public static Object $vm$d45e706a62c1fadf(Object var0, Object var1) {
        Object var11 = var0;
        ClassInitialization.ensureInitialized(Vec3d.class);
        double xsize = ((Box) var0).getLengthX();
        double ysize = ((Box) var0).getLengthY();
        double zsize = ((Box) var0).getLengthZ();
        Vec3d vec3 = new Vec3d(xsize, ysize, zsize);

        Vec3d var22 = ((Vec3d) var1).multiply(0.9999999999);
        Vec3d var23 = vec3.multiply(var22);
        ClassInitialization.ensureInitialized(ArrayList.class);
        ArrayList var24 = new ArrayList();
        double minX = ((Box) var0).minX;

        while (true) {
            double maxX = ((Box) var11).maxX;
            int var29 =
                    minX != maxX
                            ? (!Double.isNaN(minX) && !Double.isNaN(maxX)
                                    ? Double.compare(minX, maxX)
                                    : 1)
                            : 0;
            if (var29 >= 0) {
                double minX2 = ((Box) var11).minX;

                while (true) {
                    double maxX2 = ((Box) var11).maxX;
                    int var49 =
                            minX2 != maxX2
                                    ? (!Double.isNaN(minX2) && !Double.isNaN(maxX2)
                                            ? Double.compare(minX2, maxX2)
                                            : 1)
                                    : 0;
                    if (var49 >= 0) {
                        double minY = ((Box) var11).minY;

                        while (true) {
                            double maxY = ((Box) var11).maxY;
                            int var69 =
                                    minY != maxY
                                            ? (!Double.isNaN(minY) && !Double.isNaN(maxY)
                                                    ? Double.compare(minY, maxY)
                                                    : 1)
                                            : 0;
                            if (var69 >= 0) {
                                return var24;
                            }

                            double minZ = ((Box) var11).minZ;

                            while (true) {
                                double maxZ = ((Box) var11).maxZ;
                                int var74 =
                                        minZ != maxZ
                                                ? (!Double.isNaN(minZ) && !Double.isNaN(maxZ)
                                                        ? Double.compare(minZ, maxZ)
                                                        : 1)
                                                : 0;
                                if (var74 >= 0) {
                                    double y = var23.y;
                                    minY += y;
                                    break;
                                }

                                ClassInitialization.ensureInitialized(Vec3d.class);
                                double minX3 = ((Box) var11).minX;
                                Vec3d vec32 = new Vec3d(minX3, minY, minZ);
                                var24.add(vec32);
                                ClassInitialization.ensureInitialized(Vec3d.class);
                                double maxX3 = ((Box) var11).maxX;
                                Vec3d vec33 = new Vec3d(maxX3, minY, minZ);
                                var24.add(vec33);
                                double z = var23.z;
                                minZ += z;
                            }
                        }
                    }

                    double minZ2 = ((Box) var11).minZ;

                    while (true) {
                        double maxZ2 = ((Box) var11).maxZ;
                        int var54 =
                                minZ2 != maxZ2
                                        ? (!Double.isNaN(minZ2) && !Double.isNaN(maxZ2)
                                                ? Double.compare(minZ2, maxZ2)
                                                : 1)
                                        : 0;
                        if (var54 >= 0) {
                            double x = var23.x;
                            minX2 += x;
                            break;
                        }

                        ClassInitialization.ensureInitialized(Vec3d.class);
                        double minY2 = ((Box) var11).minY;
                        Vec3d vec34 = new Vec3d(minX2, minY2, minZ2);
                        var24.add(vec34);
                        ClassInitialization.ensureInitialized(Vec3d.class);
                        double maxY2 = ((Box) var11).maxY;
                        Vec3d vec35 = new Vec3d(minX2, maxY2, minZ2);
                        var24.add(vec35);
                        double z2 = var23.z;
                        minZ2 += z2;
                    }
                }
            }

            double minY3 = ((Box) var11).minY;

            while (true) {
                double maxY3 = ((Box) var11).maxY;
                int var34 =
                        minY3 != maxY3
                                ? (!Double.isNaN(minY3) && !Double.isNaN(maxY3)
                                        ? Double.compare(minY3, maxY3)
                                        : 1)
                                : 0;
                if (var34 >= 0) {
                    double x2 = var23.x;
                    minX += x2;
                    break;
                }

                ClassInitialization.ensureInitialized(Vec3d.class);
                double minZ3 = ((Box) var11).minZ;
                Vec3d vec36 = new Vec3d(minX, minY3, minZ3);
                var24.add(vec36);
                ClassInitialization.ensureInitialized(Vec3d.class);
                double maxZ3 = ((Box) var11).maxZ;
                Vec3d vec37 = new Vec3d(minX, minY3, maxZ3);
                var24.add(vec37);
                double y2 = var23.y;
                minY3 += y2;
            }
        }
    }

    public static Object $vm$061c3b5b17298856(Object var0, Object var1) {
        BlockState blockState = ((MinecraftClient) var0).world.getBlockState((BlockPos) var1);
        ClientWorld level = ((MinecraftClient) var0).world;
        VoxelShape shape = blockState.getOutlineShape(level, (BlockPos) var1);

        if (shape.isEmpty()) {
            return null;
        } else {
            Box var23 = shape.getBoundingBox().offset((BlockPos) var1).contract(0.1);

            Vec3d eyePosition = ((MinecraftClient) var0).player.getEyePos();
            return closestPoint(var23, eyePosition);
        }
    }

    public static Object $vm$96694b87e688efc2(Object var0, Object var1) {
        BlockState blockState = ((MinecraftClient) var0).world.getBlockState((BlockPos) var1);
        ClientWorld level = ((MinecraftClient) var0).world;
        VoxelShape shape = blockState.getOutlineShape(level, (BlockPos) var1);

        if (shape.isEmpty()) {
            return null;
        } else {
            Box var23 = shape.getBoundingBox().offset((BlockPos) var1).contract(0.1);

            Vec3d eyePosition = ((MinecraftClient) var0).player.getEyePos();
            return closestPoint(var23, eyePosition);
        }
    }

    public static Object $vm$e8abfbc5cef40bf3(Object var0, Object var1, double var2, Object var4) {
        try {
            Object var16 = var0;
            Object var18 = var4;

            BlockState blockState = ((MinecraftClient) var0).world.getBlockState((BlockPos) var1);
            ClientWorld level = ((MinecraftClient) var0).world;
            VoxelShape shape = blockState.getOutlineShape(level, (BlockPos) var1);

            if (shape.isEmpty()) {
                return null;
            } else {
                Box var26 = shape.getBoundingBox().offset((BlockPos) var1);

                Box var29 = var26.contract(0.1);
                Vec3d center = var26.getCenter();

                double eyeHeight = ((MinecraftClient) var0).player.getStandingEyeHeight();

                double var37 = var2 - 0.2;
                Vec3d var39 = null;
                double positiveInfinity = Double.POSITIVE_INFINITY;

                double var44 = center.y - eyeHeight;

                double[] var47 = new double[13];

                var47[0] = var44;

                double var52 = var44 - 0.5;
                var47[1] = var52;

                double var57 = var44 + 0.5;
                var47[2] = var57;

                double var62 = var44 - 1.0;
                var47[3] = var62;

                double var67 = var44 + 1.0;
                var47[4] = var67;

                double y = ((BlockPos) var1).getY();
                var47[5] = y;

                double var79 = ((double) ((BlockPos) var1).getY()) + 0.5;
                var47[6] = var79;

                double var87 = ((double) ((BlockPos) var1).getY()) + 1.0;
                var47[7] = var87;

                double var95 = ((double) ((BlockPos) var1).getY()) + 1.5;
                var47[8] = var95;

                double var103 = ((double) ((BlockPos) var1).getY()) + 2.0;
                var47[9] = var103;

                double var111 = ((double) ((BlockPos) var1).getY()) + 2.5;
                var47[10] = var111;

                double var119 = ((double) ((BlockPos) var1).getY()) - 1.0;
                var47[11] = var119;

                double var127 = ((double) ((BlockPos) var1).getY()) - 2.0;
                var47[12] = var127;
                int length = Array.getLength(var47);

                for (int var130 = 0; var130 < length; var130 += 1) {
                    double var131 = var47[var130];

                    double[] var134 = new double[6];

                    var134[0] = 0.0;

                    var134[1] = 1.0;

                    var134[2] = 1.5;

                    var134[3] = 2.0;

                    var134[4] = 2.5;

                    var134[5] = 3.0;
                    int length2 = Array.getLength(var134);

                    for (int var154 = 0; var154 < length2; var154 += 1) {
                        double var155 = var134[var154];
                        int var157 = 0;

                        while (true) {
                            if (var157 >= 16) {
                                break;
                            }

                            double var159 = var157;
                            double pi = Math.PI;

                            double var167 = (var159 * pi) / 8.0;
                            ClassInitialization.ensureInitialized(Vec3d.class);
                            double x = center.x;

                            double var173 = Math.cos(var167) * var155;
                            double var175 = x + var173;
                            double z = center.z;

                            double var181 = Math.sin(var167) * var155;
                            double var183 = z + var181;
                            Vec3d vec3 = new Vec3d(var175, var131, var183);

                            Vec3d var190 = vec3.add(0.0, eyeHeight, 0.0);
                            Vec3d var191 = closestPoint(var29, var190);
                            double var192 = var190.squaredDistanceTo(var191);
                            double var196 = var37 * var37;
                            int var198 =
                                    var192 != var196
                                            ? (!Double.isNaN(var192) && !Double.isNaN(var196)
                                                    ? Double.compare(var192, var196)
                                                    : -1)
                                            : 0;
                            if (var198 <= 0) {
                                ClientWorld level2 = ((MinecraftClient) var16).world;
                                ClientPlayerEntity player = ((MinecraftClient) var16).player;
                                ClientPlayerEntity player2 = ((MinecraftClient) var16).player;
                                EntityPose standing = EntityPose.STANDING;

                                Box var207 =
                                        player2.getDimensions(standing)
                                                .getBoxAt(vec3)
                                                .contract(0.001);

                                if (level2.isSpaceEmpty(player, var207)) {
                                    ClientWorld level3 = ((MinecraftClient) var16).world;

                                    BlockPos var211 = BlockPos.ofFloored(vec3).down();
                                    BlockState blockState2 = level3.getBlockState(var211);
                                    ClientWorld level4 = ((MinecraftClient) var16).world;

                                    BlockPos var215 = BlockPos.ofFloored(vec3).down();

                                    boolean empty =
                                            blockState2.getCollisionShape(level4, var215).isEmpty();
                                    boolean var218;
                                    var218 = !empty;

                                    boolean var220 =
                                            is_visible(
                                                    ((MinecraftClient) var16).world,
                                                    var190,
                                                    var191,
                                                    var26);
                                    double var221;
                                    if (var220) {
                                        var221 = 0.0;
                                    } else {
                                        var221 = 1000.0;
                                    }

                                    double var229 = Math.abs(var131 - var44) * 6.0;
                                    double var231 = var221 + var229;

                                    double var237 = vec3.distanceTo((Vec3d) var18) * 1.5;
                                    double var239 = var231 + var237;
                                    double var241;
                                    if (var218) {
                                        var241 = 4.0;
                                    } else {
                                        var241 = 0.0;
                                    }

                                    double var243 = var239 - var241;
                                    int var245 =
                                            var243 != positiveInfinity
                                                    ? (!Double.isNaN(var243)
                                                                    && !Double.isNaN(
                                                                            positiveInfinity)
                                                            ? Double.compare(
                                                                    var243, positiveInfinity)
                                                            : 1)
                                                    : 0;
                                    if (var245 < 0) {
                                        var39 = vec3;
                                        positiveInfinity = var243;
                                    }
                                }
                            }

                            var157 += 1;
                        }
                    }
                }

                return var39;
            }
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }

    public static Predicate<BlockPos> $vm$lambdaFactory$1452(
            World var0, Vec3d var1, Vec3d var2, Box var3) {
        return new InteractionPositionCandidates.RecoveredLambda1452(var0, var1, var2, var3);
    }

    public static boolean $vm$access$1666(
            World var0, Vec3d var1, Vec3d var2, Box var3, BlockPos var4) {
        return lambda$is_visible$0(var0, var1, var2, var3, var4);
    }

    // $VF: synthetic class
    public static final class RecoveredLambda1452 implements Predicate {
        private final World capture0;
        private final Vec3d capture1;
        private final Vec3d capture2;
        private final Box capture3;

        public RecoveredLambda1452(World var1, Vec3d var2, Vec3d var3, Box var4) {
            this.capture0 = var1;
            this.capture1 = var2;
            this.capture2 = var3;
            this.capture3 = var4;
        }

        @Override
        public boolean test(Object var1) {
            return InteractionPositionCandidates.$vm$access$1666(
                    this.capture0, this.capture1, this.capture2, this.capture3, (BlockPos) var1);
        }
    }
}
