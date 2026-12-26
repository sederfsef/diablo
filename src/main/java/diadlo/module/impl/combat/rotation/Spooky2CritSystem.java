package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.utils.other.IMinecraft;

import java.util.concurrent.ThreadLocalRandom;

@Environment(EnvType.CLIENT)
public final class Spooky2CritSystem {
    public static boolean cfgOnlyCritical = false;
    public static boolean cfgMaceCrit = true;
    public static float cfgCritRandom = 0.0F;

    private Spooky2CritSystem() {}

    public static void configure(boolean onlyCritical, boolean maceCrit, float critRandom) {
        cfgOnlyCritical = onlyCritical;
        cfgMaceCrit = maceCrit;
        cfgCritRandom = critRandom;
    }

    public static void tick() {}

    public static void onAttack() {}

    public static void reset() {}

    public static boolean shouldCritAttack() {
        if (IMinecraft.mc.player == null) {
            return false;
        } else if (isOnWaterSurface()) {
            return false;
        } else if (isCritImpossible()) {
            return true;
        } else {
            try {
                return shouldCritAttackSim();
            } catch (Throwable var1) {
                return reactiveCritDecision();
            }
        }
    }

    private static boolean shouldCritAttackSim() {
        boolean lowCeilingMode = isLowCeiling() && !IMinecraft.mc.player.isTouchingWater();
        boolean canCrit;
        if (!lowCeilingMode && !cfgOnlyCritical) {
            canCrit = canAttack(2);
        } else {
            canCrit = canCrit(0);
        }

        if (canCrit) {
            float chance = cfgCritRandom;
            if (chance > 0.0F && ThreadLocalRandom.current().nextFloat() * 100.0F < chance) {
                return false;
            }
        }

        return canCrit;
    }

    private static boolean reactiveCritDecision() {
        if (IMinecraft.mc.player == null) {
            return false;
        } else {
            boolean onGround = IMinecraft.mc.player.isOnGround();
            double velY = IMinecraft.mc.player.getVelocity().y;
            boolean fall = IMinecraft.mc.player.fallDistance > 0.0;
            boolean critNow = !onGround && velY < 0.0 && fall;
            if (cfgMaceCrit && isHoldingMace()) {
                return !onGround && velY < 0.0 && IMinecraft.mc.player.fallDistance > 1.5;
            } else {
                return cfgOnlyCritical ? critNow : true;
            }
        }
    }

    public static boolean canAttack(int ticks) {
        for (int i = 0; i <= ticks; i++) {
            if (canCrit(i)) {
                return true;
            }
        }

        return false;
    }

    public static boolean canCrit(int ticks) {
        Spooky2SimPlayer simulated = Spooky2SimPlayer.simulateLocalPlayer(ticks);
        if (cfgMaceCrit && isHoldingMace()) {
            return isMaceSmashReady(simulated);
        } else {
            boolean spookyLowCeilingOverride =
                    !cfgOnlyCritical
                            && isLowCeiling()
                            && !simulated.isSubmergedInWater()
                            && !simulated.player.isTouchingWater();
            if (spookyLowCeilingOverride) {
                return true;
            } else if (cfgOnlyCritical && !hasMovementRestrictions(simulated)) {
                return simulated.onGround && isLowCeiling() && !simulated.player.isTouchingWater()
                        ? false
                        : isPlayerInCriticalState(simulated, ticks);
            } else if (isLowCeiling()
                    && !simulated.isSubmergedInWater()
                    && !simulated.player.isTouchingWater()) {
                return simulated.onGround ? false : isPlayerInCriticalState(simulated, ticks);
            } else {
                return true;
            }
        }
    }

    private static boolean hasMovementRestrictions(Spooky2SimPlayer simulated) {
        return simulated.hasStatusEffect(StatusEffects.BLINDNESS)
                || simulated.hasStatusEffect(StatusEffects.LEVITATION)
                || isBoxInBlock(simulated.boundingBox.expand(-0.001), Blocks.COBWEB)
                || simulated.isSubmergedInWater()
                || simulated.isInLava()
                || simulated.isClimbing()
                || !canChangeIntoPose(EntityPose.STANDING, simulated.pos) && !isLowCeiling()
                || simulated.player.getAbilities().flying;
    }

    private static boolean isPlayerInCriticalState(Spooky2SimPlayer simulated, int ticks) {
        boolean fall =
                simulated.fallDistance > 0.0F
                        && (simulated.fallDistance < 0.08F
                                || !Spooky2SimPlayer.simulateLocalPlayer(ticks + 1).onGround);
        boolean lowCeiling = isLowCeiling() && simulated.fallDistance > 0.0F;
        boolean descending = simulated.velocity == null || simulated.velocity.y < 0.0;
        return !simulated.onGround && (fall && descending || lowCeiling);
    }

    private static boolean isHoldingMace() {
        if (IMinecraft.mc.player == null) {
            return false;
        } else {
            Item item = IMinecraft.mc.player.getMainHandStack().getItem();
            return item instanceof MaceItem || item == Items.MACE;
        }
    }

    private static boolean isMaceSmashReady(Spooky2SimPlayer simulated) {
        return !simulated.onGround && !simulated.isFallFlying
                ? simulated.velocity.y < 0.0 && simulated.fallDistance > 1.5F
                : false;
    }

    public static boolean isLowCeiling() {
        if (IMinecraft.mc.player != null && IMinecraft.mc.world != null) {
            double topY = IMinecraft.mc.player.getY() + IMinecraft.mc.player.getHeight();
            double x = IMinecraft.mc.player.getX();
            double z = IMinecraft.mc.player.getZ();
            if (!IMinecraft.mc.world.getBlockState(BlockPos.ofFloored(x, topY + 0.01, z)).isAir()) {
                return true;
            } else if (!IMinecraft.mc
                    .world
                    .getBlockState(BlockPos.ofFloored(x, topY + 0.33, z))
                    .isAir()) {
                return true;
            } else if (!IMinecraft.mc
                    .world
                    .getBlockState(BlockPos.ofFloored(x, topY + 0.42, z))
                    .isAir()) {
                return true;
            } else {
                Vec3d adjusted33 =
                        IMinecraft.mc.player.adjustMovementForCollisions(new Vec3d(0.0, 0.33, 0.0));
                if (adjusted33.y < 0.3) {
                    return true;
                } else {
                    Vec3d adjusted42 =
                            IMinecraft.mc.player.adjustMovementForCollisions(
                                    new Vec3d(0.0, 0.42, 0.0));
                    return adjusted42.y < 0.4;
                }
            }
        } else {
            return false;
        }
    }

    public static boolean isInCobweb() {
        if (IMinecraft.mc.player != null && IMinecraft.mc.world != null) {
            Box box = IMinecraft.mc.player.getBoundingBox();

            for (BlockPos pos :
                    BlockPos.iterate(
                            MathHelper.floor(box.minX),
                            MathHelper.floor(box.minY),
                            MathHelper.floor(box.minZ),
                            MathHelper.floor(box.maxX),
                            MathHelper.floor(box.maxY),
                            MathHelper.floor(box.maxZ))) {
                if (IMinecraft.mc.world.getBlockState(pos).isOf(Blocks.COBWEB)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public static boolean isCritImpossible() {
        return IMinecraft.mc.player == null
                ? true
                : IMinecraft.mc.player.isClimbing()
                        || IMinecraft.mc.player.isInLava()
                        || IMinecraft.mc.player.isSwimming()
                        || IMinecraft.mc.player.isTouchingWater()
                        || IMinecraft.mc.player.hasStatusEffect(StatusEffects.LEVITATION)
                        || IMinecraft.mc.player.hasStatusEffect(StatusEffects.SLOW_FALLING)
                        || IMinecraft.mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
                        || isInCobweb()
                        || IMinecraft.mc.player.isGliding()
                        || IMinecraft.mc.player.hasVehicle()
                        || IMinecraft.mc.player.getAbilities().flying;
    }

    public static boolean isOnWaterSurface() {
        if (IMinecraft.mc.player == null || IMinecraft.mc.world == null) {
            return false;
        } else if (IMinecraft.mc.player.isSubmergedInWater()) {
            return false;
        } else {
            BlockPos posBelow =
                    BlockPos.ofFloored(
                            IMinecraft.mc.player.getX(),
                            IMinecraft.mc.player.getY() - 0.4,
                            IMinecraft.mc.player.getZ());
            return IMinecraft.mc.world.getBlockState(posBelow).isOf(Blocks.WATER)
                    ? true
                    : IMinecraft.mc.player.isTouchingWater() && !IMinecraft.mc.player.isSwimming();
        }
    }

    private static boolean isBoxInBlock(Box box, Block block) {
        if (IMinecraft.mc.world == null) {
            return false;
        } else {
            for (BlockPos pos :
                    BlockPos.iterate(
                            MathHelper.floor(box.minX),
                            MathHelper.floor(box.minY),
                            MathHelper.floor(box.minZ),
                            MathHelper.floor(box.maxX),
                            MathHelper.floor(box.maxY),
                            MathHelper.floor(box.maxZ))) {
                if (IMinecraft.mc.world.getBlockState(pos).isOf(block)) {
                    return true;
                }
            }

            return false;
        }
    }

    private static boolean canChangeIntoPose(EntityPose pose, Vec3d pos) {
        if (IMinecraft.mc.player != null && IMinecraft.mc.world != null) {
            Box box = IMinecraft.mc.player.getDimensions(pose).getBoxAt(pos).contract(1.0E-7);
            return IMinecraft.mc.world.isSpaceEmpty(IMinecraft.mc.player, box);
        } else {
            return true;
        }
    }
}
