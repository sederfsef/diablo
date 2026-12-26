package diadlo.module.impl.misc.autowarden;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

public final class BlockInteractionPosition {
    private BlockInteractionPosition() {}

    public static double cappedReach(MinecraftClient minecraft) {
        return cappedReachBody(minecraft);
    }

    public static Vec3d position(
            MinecraftClient minecraft, BlockPos blockPosition, Vec3d origin, double reach) {
        return (Vec3d) positionBody(minecraft, blockPosition, origin, reach);
    }

    public static Object positionBody(
            Object minecraft, Object blockPosition, Object origin, double reach) {
        Object var16 = minecraft;
        Object var18 = origin;

        BlockState blockState =
                ((MinecraftClient) minecraft).world.getBlockState((BlockPos) blockPosition);
        ClientWorld level = ((MinecraftClient) minecraft).world;
        VoxelShape shape = blockState.getOutlineShape(level, (BlockPos) blockPosition);

        if (shape.isEmpty()) {
            return origin;
        } else {
            double eyeHeight = ((MinecraftClient) minecraft).player.getStandingEyeHeight();

            Vec3d var32 = ((Vec3d) origin).add(0.0, eyeHeight, 0.0);

            Vec3d var35 =
                    WardenVisibility.closestPoint(
                            shape.getBoundingBox().offset((BlockPos) blockPosition), var32);
            Vec3d var36 = var32.subtract(var35);
            double var37 = var36.length();

            double var43 = reach - 0.25;
            double var45 = Math.max(0.5, var43);
            int var47 =
                    var37 != var45
                            ? (!Double.isNaN(var37) && !Double.isNaN(var45)
                                    ? Double.compare(var37, var45)
                                    : 1)
                            : 0;
            if (var47 <= 0) {
                return origin;
            } else {
                double var48 = var45 / var37;
                Vec3d var50 = var36.multiply(var48);
                Vec3d var51 = var35.add(var50);

                double var54 = -eyeHeight;

                Vec3d var58 = var51.add(0.0, var54, 0.0);

                Box boundingBox = ((MinecraftClient) minecraft).player.getBoundingBox();

                Vec3d var62 = ((MinecraftClient) minecraft).player.getEntityPos();
                Vec3d var63 = ((Vec3d) origin).subtract(var62);
                Box var64 = boundingBox.offset(var63);
                Vec3d var65 = var58.subtract((Vec3d) origin);
                double var66 = var65.length();

                int var70 =
                        var66 != 0.0
                                ? (!Double.isNaN(var66) && !Double.isNaN(0.0)
                                        ? Double.compare(var66, 0.0)
                                        : -1)
                                : 0;
                if (var70 == 0) {
                    return origin;
                } else {
                    double var73 = Math.min(4.0, var66);

                    int var82 = (int) Math.ceil(var73 / 0.25);
                    int var83 = Math.max((byte) 1, var82);
                    Object var84 = origin;

                    for (int var85 = 1; var85 <= var83; var85++) {
                        double var86 = var85;
                        double var88 = var73 * var86;

                        double var92 = ((double) var83) * var66;
                        double var94 = var88 / var92;
                        Vec3d var96 = var65.multiply(var94);
                        ClientWorld level2 = ((MinecraftClient) var16).world;
                        ClientPlayerEntity player = ((MinecraftClient) var16).player;
                        Box var99 = var64.offset(var96);

                        if (!level2.isSpaceEmpty(player, var99)) {
                            break;
                        }

                        var84 = ((Vec3d) var18).add(var96);
                    }

                    return var84;
                }
            }
        }
    }

    public static double cappedReachBody(Object minecraft) {
        double var14 = ((MinecraftClient) minecraft).player.getBlockInteractionRange();
        return Math.min(3.0, var14);
    }
}
