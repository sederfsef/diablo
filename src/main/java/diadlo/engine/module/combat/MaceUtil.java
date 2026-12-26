package diadlo.engine.module.combat;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import diadlo.engine.core.Interface;

import java.util.Optional;

public class MaceUtil implements Interface {

    private MaceUtil() {
        throw new UnsupportedOperationException(
                "This is a utility class and cannot be instantiated");
    }

    public static boolean a() {
        return aM_.player != null && aM_.player.getMainHandStack().isOf(Items.MACE);
    }

    public static Optional<Vec3d> a(ClientPlayerEntity player, World world) {
        if (world == null || player.isOnGround()) {
            return Optional.empty();
        } else if (player.getAbilities().flying
                || player.isGliding()
                || player.hasVehicle()
                || player.isClimbing()) {
            return Optional.empty();
        } else if (player.hasStatusEffect(StatusEffects.LEVITATION)) {
            return Optional.empty();
        } else if (!player.isTouchingWater() && !player.isInLava()) {
            double gravity = 0.08;
            Box baseBox = player.getBoundingBox();
            double ox = 0.0;
            double oy = 0.0;
            double oz = 0.0;
            Vec3d velocity = player.getVelocity();
            Vec3d playerPos = new Vec3d(player.getX(), player.getY(), player.getZ());

            for (int tick = 0; tick < 400; tick++) {
                double vx = velocity.x * 0.98;
                double vy = (velocity.y - gravity) * 0.98;
                double vz = velocity.z * 0.98;
                Vec3d step = new Vec3d(vx, vy, vz);
                ox += step.x;
                oy += step.y;
                oz += step.z;
                Box simBox = baseBox.offset(ox, oy, oz);
                if (!world.isSpaceEmpty(player, simBox)) {
                    return Optional.of(playerPos.add(ox, oy, oz));
                }

                if (a(world, simBox)) {
                    return Optional.of(playerPos.add(ox, oy, oz));
                }

                velocity = new Vec3d(vx, vy, vz);
                if (velocity.lengthSquared() < 1.0E-12 && step.y >= -1.0E-4) {
                    break;
                }
            }

            return Optional.empty();
        } else {
            return Optional.empty();
        }
    }

    public static boolean b() {
        return aM_.world != null && aM_.player != null
                ? aM_.player.fallDistance > 0.0 && !aM_.player.isOnGround()
                : false;
    }

    private static boolean a(World world, Box box) {
        for (BlockPos pos :
                BlockPos.iterate(
                        BlockPos.ofFloored(box.minX, box.minY, box.minZ),
                        BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ))) {
            FluidState fluid = world.getBlockState(pos).getFluidState();
            if (!fluid.isEmpty() && (fluid.isIn(FluidTags.WATER) || fluid.isIn(FluidTags.LAVA))) {
                return true;
            }
        }

        return false;
    }

    public static double getDistanceToGround() {
        if (aM_.player != null && aM_.world != null) {
            if (aM_.player.isOnGround()) {
                return 0.0;
            } else {
                Box box = aM_.player.getBoundingBox();
                double minX = box.minX;
                double maxX = box.maxX;
                double minZ = box.minZ;
                double maxZ = box.maxZ;
                double y = box.minY;

                for (double checkY = y; checkY >= y - 10.0; checkY -= 0.05) {
                    Box check = new Box(minX, checkY - 0.05, minZ, maxX, checkY, maxZ);
                    if (!aM_.world.isSpaceEmpty(aM_.player, check)) {
                        return Math.max(0.0, y - checkY);
                    }
                }

                return 10.0;
            }
        } else {
            return 0.0;
        }
    }
}
