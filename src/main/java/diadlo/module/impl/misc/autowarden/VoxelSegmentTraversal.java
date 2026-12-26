package diadlo.module.impl.misc.autowarden;

import java.util.function.Predicate;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class VoxelSegmentTraversal {
    private VoxelSegmentTraversal() {}

    public static boolean allCellsMatch(Vec3d from, Vec3d to, Predicate predicate) {
        return allCellsMatchBody(from, to, predicate);
    }

    public static boolean allCellsMatchBody(Object from, Object to, Object predicate) {
        Object var14 = predicate;

        if (((Vec3d) from).equals(to)) {
            return true;
        } else {
            double var17 = -1.0E-7;
            double x = ((Vec3d) to).x;
            double x2 = ((Vec3d) from).x;
            double var23 = MathHelper.lerp(var17, x, x2);
            double var25 = -1.0E-7;
            double y = ((Vec3d) to).y;
            double y2 = ((Vec3d) from).y;
            double var31 = MathHelper.lerp(var25, y, y2);
            double var33 = -1.0E-7;
            double z = ((Vec3d) to).z;
            double z2 = ((Vec3d) from).z;
            double var39 = MathHelper.lerp(var33, z, z2);
            double var41 = -1.0E-7;
            double x3 = ((Vec3d) from).x;
            double x4 = ((Vec3d) to).x;
            double var47 = MathHelper.lerp(var41, x3, x4);
            double var49 = -1.0E-7;
            double y3 = ((Vec3d) from).y;
            double y4 = ((Vec3d) to).y;
            double var55 = MathHelper.lerp(var49, y3, y4);
            double var57 = -1.0E-7;
            double z3 = ((Vec3d) from).z;
            double z4 = ((Vec3d) to).z;
            double var63 = MathHelper.lerp(var57, z3, z4);
            int var65 = MathHelper.floor(var47);
            int var66 = MathHelper.floor(var55);
            int var67 = MathHelper.floor(var63);
            ClassInitialization.ensureInitialized(Mutable.class);
            Mutable mutableBlockPos = new Mutable(var65, var66, var67);

            if (!((Predicate) predicate).test(mutableBlockPos)) {
                return false;
            } else {
                double var71 = var23 - var47;
                double var73 = var31 - var55;
                double var75 = var39 - var63;
                int var77 = MathHelper.sign(var71);
                int var78 = MathHelper.sign(var73);
                int var79 = MathHelper.sign(var75);
                double var80;
                if (var77 == 0) {
                    var80 = Double.MAX_VALUE;
                } else {
                    var80 = ((double) var77) / var71;
                }

                double var84;
                if (var78 == 0) {
                    var84 = Double.MAX_VALUE;
                } else {
                    var84 = ((double) var78) / var73;
                }

                double var88;
                if (var79 == 0) {
                    var88 = Double.MAX_VALUE;
                } else {
                    var88 = ((double) var79) / var75;
                }

                double var96;
                if (var77 > 0) {
                    double var94 = MathHelper.fractionalPart(var47);
                    var96 = 1.0 - var94;
                } else {
                    var96 = MathHelper.fractionalPart(var47);
                }

                double var98 = var80 * var96;
                double var104;
                if (var78 > 0) {
                    double var102 = MathHelper.fractionalPart(var55);
                    var104 = 1.0 - var102;
                } else {
                    var104 = MathHelper.fractionalPart(var55);
                }

                double var106 = var84 * var104;
                double var112;
                if (var79 > 0) {
                    double var110 = MathHelper.fractionalPart(var63);
                    var112 = 1.0 - var110;
                } else {
                    var112 = MathHelper.fractionalPart(var63);
                }

                double var114 = var88 * var112;

                boolean var130;
                do {
                    int var118 =
                            var98 != 1.0
                                    ? (!Double.isNaN(var98) && !Double.isNaN(1.0)
                                            ? Double.compare(var98, 1.0)
                                            : 1)
                                    : 0;
                    if (var118 > 0) {
                        int var121 =
                                var106 != 1.0
                                        ? (!Double.isNaN(var106) && !Double.isNaN(1.0)
                                                ? Double.compare(var106, 1.0)
                                                : 1)
                                        : 0;
                        if (var121 > 0) {
                            int var124 =
                                    var114 != 1.0
                                            ? (!Double.isNaN(var114) && !Double.isNaN(1.0)
                                                    ? Double.compare(var114, 1.0)
                                                    : 1)
                                            : 0;
                            if (var124 > 0) {
                                return true;
                            }
                        }
                    }

                    label171:
                    {
                        int var125 =
                                var98 != var106
                                        ? (!Double.isNaN(var98) && !Double.isNaN(var106)
                                                ? Double.compare(var98, var106)
                                                : 1)
                                        : 0;
                        if (var125 < 0) {
                            int var126 =
                                    var98 != var114
                                            ? (!Double.isNaN(var98) && !Double.isNaN(var114)
                                                    ? Double.compare(var98, var114)
                                                    : 1)
                                            : 0;
                            if (var126 < 0) {
                                var65 += var77;
                                var98 += var80;
                                break label171;
                            }
                        }

                        int var127 =
                                var98 != var106
                                        ? (!Double.isNaN(var98) && !Double.isNaN(var106)
                                                ? Double.compare(var98, var106)
                                                : -1)
                                        : 0;
                        if (var127 >= 0) {
                            int var128 =
                                    var106 != var114
                                            ? (!Double.isNaN(var106) && !Double.isNaN(var114)
                                                    ? Double.compare(var106, var114)
                                                    : 1)
                                            : 0;
                            if (var128 < 0) {
                                var66 += var78;
                                var106 += var84;
                                break label171;
                            }
                        }

                        var67 += var79;
                        var114 += var88;
                    }

                    Mutable var129 = mutableBlockPos.set(var65, var66, var67);
                    var130 = ((Predicate) var14).test(var129);
                } while (var130);

                return false;
            }
        }
    }
}
