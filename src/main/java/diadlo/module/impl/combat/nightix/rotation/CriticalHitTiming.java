package diadlo.module.impl.combat.nightix.rotation;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.block.BlockState;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.Entity;
import net.minecraft.item.MaceItem;
import net.minecraft.world.World;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.Random;

import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class CriticalHitTiming {
    private static final Object 字影;
    private static double 字彲;
    private static final int 字彳 = 2;

    private CriticalHitTiming() {}

    public static boolean 方埔(
            AttackAura var0, MinecraftClient var1, ClientPlayerEntity var2, LivingEntity var3) {
        return $vm$065c3c59cac5e87d(var0, var1, var2, var3);
    }

    public static boolean 方埖(
            AttackAura var0, MinecraftClient var1, ClientPlayerEntity var2, LivingEntity var3) {
        return $vm$7be8b3588c397190(var0, var1, var2, var3);
    }

    static int ticksUntilCritical(
            AttackAura var0, MinecraftClient var1, ClientPlayerEntity var2, int var3) {
        return ticksUntilCriticalBody(var0, var1, var2, var3);
    }

    static boolean shouldDelayCeilingJump(AttackAura var0, ClientPlayerEntity var1) {
        return shouldDelayCeilingJumpBody(var0, var1);
    }

    static boolean hasLowCeiling(ClientPlayerEntity var0) {
        return hasLowCeilingBody(var0);
    }

    public static boolean 方埙(ClientPlayerEntity var0, LivingEntity var1) {
        return $vm$65816f7d4cc3e74b(var0, var1);
    }

    public static boolean 方埗(ClientPlayerEntity var0) {
        return $vm$c30626a3138309ac(var0);
    }

    static {
        ClassInitialization.ensureInitialized(Random.class);
        Random random = new Random();
        字影 = random;
        double var10 = $vm$aa84c8fbc223cedd();
        字彲 = var10;
    }

    public static boolean hasLowCeilingBody(Object var0) {
        Box var18 = ((ClientPlayerEntity) var0).getBoundingBox().contract(0.001, 0.0, 0.001);
        ClassInitialization.ensureInitialized(Box.class);
        double minX = var18.minX;
        double maxY = var18.maxY;
        double minZ = var18.minZ;
        double maxX = var18.maxX;

        double var31 = var18.maxY + 0.42;
        double maxZ = var18.maxZ;
        Box aabb = new Box(minX, maxY, minZ, maxX, var31, maxZ);

        boolean var37 = ((ClientPlayerEntity) var0).getEntityWorld().isSpaceEmpty((Entity) var0, aabb);
        boolean var38;
        var38 = !var37;

        return var38;
    }

    public static boolean shouldDelayCeilingJumpBody(Object var0, Object var1) {
        Object var14 = ((BooleanSetting) ((AttackAura) var0).onlyCritsSetting).get();

        if (!((boolean) ((Boolean) var14))) return false;
        if (!((ClientPlayerEntity) var1).isOnGround()) return false;
        if (!((ClientPlayerEntity) var1).input.playerInput.jump()) return false;
        if (!(!((ClientPlayerEntity) var1).isTouchingWater())) return false;
        if (!(!((ClientPlayerEntity) var1).isClimbing())) return false;
        if (!(!((ClientPlayerEntity) var1).hasVehicle())) return false;
        if (!(!((ClientPlayerEntity) var1).isSwimming())) return false;
        if (!(!$vm$c30626a3138309ac(var1))) return false;
        ItemStack mainHandItem = ((ClientPlayerEntity) var1).getMainHandStack();
        Item mace = Items.MACE;
        if (!(!mainHandItem.isOf(mace))) return false;
        if (!(!$vm$df881fea5e84ae87(var1))) return false;
        if (!hasLowCeilingBody(var1)) return false;
        float attackStrengthScale = ((ClientPlayerEntity) var1).getAttackCooldownProgress(2.5F);
        int var36 =
                attackStrengthScale != 0.9F
                        ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(0.9F)
                                ? Float.compare(attackStrengthScale, 0.9F)
                                : 1)
                        : 0;
        if (!(var36 > 0)) return true;
        ItemStack mainHandItem2 = ((ClientPlayerEntity) var1).getMainHandStack();
        Object var42 = ((ModeSetting) ((AttackAura) var0).componentMode).get();
        boolean var43 = "SpookyTime".equals(var42);
        return !CombatAttackCooldown.ready((ClientPlayerEntity) var1, mainHandItem2, (byte) 2, var43);
    }

    public static int ticksUntilCriticalBody(Object var0, Object var1, Object var2, int var3) {
        Object var16 = var2;
        int var13 = var3;

        Object var18 = ((BooleanSetting) ((AttackAura) var0).onlyCritsSetting).get();

        if (((boolean) ((Boolean) var18))) {
            if (!((ClientPlayerEntity) var2).isTouchingWater()) {
                if (!$vm$df881fea5e84ae87(var2)) {
                    if (!$vm$c30626a3138309ac(var2)) {
                        boolean var31;
                        label120:
                        {
                            if (!((MinecraftClient) var1).options.jumpKey.isPressed()) {
                                if (!((ClientPlayerEntity) var2).input.playerInput.jump()) {
                                    var31 = false;
                                    break label120;
                                }
                            }

                            var31 = true;
                        }

                        Object var33 =
                                ((BooleanSetting) ((AttackAura) var0).smartCritsSetting)
                                        .get();

                        if (((boolean) ((Boolean) var33))) {
                            if (((ClientPlayerEntity) var2).isOnGround() && !var31) {
                                return 0;
                            }
                        }

                        if (!((ClientPlayerEntity) var2).isClimbing()) {
                            if (!((ClientPlayerEntity) var2).isSwimming()) {
                                if (!((ClientPlayerEntity) var2).hasVehicle()) {
                                    int var41;
                                    for (var41 = 0; var41 < var13; var41++) {
                                        float var44 = ((float) var41) + 0.5F;
                                        float attackStrengthScale =
                                                ((ClientPlayerEntity) var16).getAttackCooldownProgress(var44);

                                        int var47 =
                                                attackStrengthScale != 0.9F
                                                        ? (!Float.isNaN(attackStrengthScale)
                                                                        && !Float.isNaN(0.9F)
                                                                ? Float.compare(
                                                                        attackStrengthScale, 0.9F)
                                                                : 1)
                                                        : 0;
                                        if (var47 > 0) {
                                            break;
                                        }
                                    }

                                    int var55;
                                    label135:
                                    {
                                        boolean var48 =
                                                diadlo.module.impl.movement.AirStuck.isActive();
                                        label84:
                                        if (!var48) {
                                            if (!((ClientPlayerEntity) var16).isOnGround()) {
                                                double fallDistance =
                                                        ((ClientPlayerEntity) var16).fallDistance;
                                                double var52 = $vm$306c5c5bfd2d1bd0(var0, var16);
                                                int var54 =
                                                        fallDistance != var52
                                                                ? (!Double.isNaN(fallDistance)
                                                                                && !Double.isNaN(
                                                                                        var52)
                                                                        ? Double.compare(
                                                                                fallDistance, var52)
                                                                        : -1)
                                                                : 0;
                                                if (var54 > 0) {
                                                    break label84;
                                                }
                                            }

                                            if (((ClientPlayerEntity) var16).isOnGround() && !var31) {
                                                var55 = var13;
                                                break label135;
                                            }

                                            boolean var57 = ((ClientPlayerEntity) var16).isOnGround();
                                            double var64;
                                            if (var57) {
                                                RegistryEntry jumpStrength = EntityAttributes.JUMP_STRENGTH;
                                                double attributeValue =
                                                        ((ClientPlayerEntity) var16)
                                                                .getAttributeValue(jumpStrength);

                                                double jumpBoostPower =
                                                        ((ClientPlayerEntity) var16).getJumpBoostVelocityModifier();
                                                var64 = attributeValue + jumpBoostPower;
                                            } else {
                                                var64 = ((ClientPlayerEntity) var16).getVelocity().y;
                                            }

                                            double gravity = ((ClientPlayerEntity) var16).getFinalGravity();
                                            var55 = 1;

                                            while (true) {
                                                int var71 =
                                                        var64 != 0.0
                                                                ? (!Double.isNaN(var64)
                                                                                && !Double.isNaN(
                                                                                        0.0)
                                                                        ? Double.compare(var64, 0.0)
                                                                        : -1)
                                                                : 0;
                                                if (var71 < 0 || var55 >= var13) {
                                                    break label135;
                                                }

                                                var64 = (var64 - gravity) * 0.98;
                                                var55++;
                                            }
                                        }

                                        var55 = 0;
                                    }

                                    int var76 = Math.max(var41, var55);
                                    return Math.min(var13, var76);
                                }
                            }
                        }

                        return var3;
                    }
                }
            }
        }

        return 0;
    }

    public static boolean $vm$065c3c59cac5e87d(Object var0, Object var1, Object var2, Object var3) {
        return $vm$b0620c3c540ac897(var0, var1, var2, var3, false);
    }

    public static boolean $vm$7be8b3588c397190(Object var0, Object var1, Object var2, Object var3) {
        return $vm$b0620c3c540ac897(var0, var1, var2, var3, true);
    }

    public static boolean $vm$c30626a3138309ac(Object var0) {
        RegistryEntry blindness = StatusEffects.BLINDNESS;

        if (!(!((ClientPlayerEntity) var0).hasStatusEffect(blindness))) return true;
        RegistryEntry slowFalling = StatusEffects.SLOW_FALLING;
        if (!(!((ClientPlayerEntity) var0).hasStatusEffect(slowFalling))) return true;
        RegistryEntry levitation = StatusEffects.LEVITATION;
        return !(!((ClientPlayerEntity) var0).hasStatusEffect(levitation));
    }

    public static boolean $vm$65816f7d4cc3e74b(Object var0, Object var1) {
        return $vm$11d9155c5941942c(var0, var1, false, 0.0);
    }

    public static boolean $vm$11d9155c5941942c(
            Object var0, Object var1, boolean var2, double var3) {
        float attackStrengthScale = ((ClientPlayerEntity) var0).getAttackCooldownProgress(0.5F);

        int var22 =
                attackStrengthScale != 0.9F
                        ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(0.9F)
                                ? Float.compare(attackStrengthScale, 0.9F)
                                : -1)
                        : 0;
        return (var22 > 0) && $vm$5ad672ba5fdfea2f(var0, var1, var2, var3);
    }

    public static double $vm$306c5c5bfd2d1bd0(Object var0, Object var1) {
        Object var15 = ((ModeSetting) ((AttackAura) var0).componentMode).get();

        if (!"SpookyTime".equals(var15)) {
            return 0.0;
        } else {
            if (((ClientPlayerEntity) var1).isOnGround()) {
                double var20 = $vm$aa84c8fbc223cedd();
                字彲 = var20;
            }

            return 字彲;
        }
    }

    public static double $vm$aa84c8fbc223cedd() {
        double var16 = ((Random) 字影).nextDouble() * 0.38;
        return 0.03 + var16;
    }

    public static boolean $vm$b0620c3c540ac897(
            Object var0, Object var1, Object var2, Object var3, boolean var4) {
        Object var20 = ((BooleanSetting) ((AttackAura) var0).onlyCritsSetting).get();

        if (!((boolean) ((Boolean) var20))) {
            return true;
        } else {
            if (((ClientPlayerEntity) var2).isTouchingWater()) {
                return true;
            } else {
                if ($vm$df881fea5e84ae87(var2)) {
                    return true;
                } else {
                    if ($vm$c30626a3138309ac(var2)) {
                        return true;
                    } else {
                        Object var31 =
                                ((BooleanSetting) ((AttackAura) var0).smartCritsSetting)
                                        .get();

                        if (((boolean) ((Boolean) var31))) {
                            if (((ClientPlayerEntity) var2).isOnGround()) {
                                if (!((MinecraftClient) var1).options.jumpKey.isPressed()) {
                                    if (!((ClientPlayerEntity) var2).input.playerInput.jump()) {
                                        return true;
                                    }
                                }
                            }
                        }

                        ItemStack mainHandItem = ((ClientPlayerEntity) var2).getMainHandStack();
                        Item mace = Items.MACE;

                        if (!mainHandItem.isOf(mace)) {
                            boolean lowCeiling = hasLowCeilingBody(var2);
                            double var52;
                            if (lowCeiling) {
                                var52 = 0.0;
                            } else {
                                var52 = $vm$306c5c5bfd2d1bd0(var0, var2);
                            }

                            return $vm$11d9155c5941942c(var2, var3, var4, var52);
                        } else {
                            return MaceItem.shouldDealAdditionalDamage((LivingEntity) var2)
                                    && $vm$5ad672ba5fdfea2f(var2, var3, var4, 0.0);
                        }
                    }
                }
            }
        }
    }

    public static boolean $vm$df881fea5e84ae87(Object var0) {
        Object var10 = var0;
        Box boundingBox = ((ClientPlayerEntity) var0).getBoundingBox();

        int var16 = (int) Math.floor(boundingBox.minX);

        int var23 = (int) Math.floor(Math.nextDown(boundingBox.maxX));

        int var28 = (int) Math.floor(boundingBox.minY);

        int var35 = (int) Math.floor(Math.nextDown(boundingBox.maxY));

        int var40 = (int) Math.floor(boundingBox.minZ);

        double var45 = Math.floor(Math.nextDown(boundingBox.maxZ));

        for (int var47 = (int) var45; var16 <= var23; var16++) {
            for (int var48 = var28; var48 <= var35; var48++) {
                for (int var49 = var40; var49 <= var47; var49++) {
                    ClassInitialization.ensureInitialized(BlockPos.class);
                    BlockPos blockPos = new BlockPos(var16, var48, var49);

                    BlockState blockState = ((ClientPlayerEntity) var10).getEntityWorld().getBlockState(blockPos);
                    Block cobweb = Blocks.COBWEB;

                    if (blockState.isOf(cobweb)) {
                        World var55 = ((ClientPlayerEntity) var10).getEntityWorld();
                        VoxelShape shape = blockState.getOutlineShape(var55, blockPos);

                        if (!shape.isEmpty()) {
                            Box var58 = shape.getBoundingBox();
                            double var59 = var16;
                            double var61 = var48;
                            double var63 = var49;
                            Box var65 = var58.offset(var59, var61, var63);

                            if (boundingBox.intersects(var65)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public static boolean $vm$5ad672ba5fdfea2f(
            Object var0, Object var1, boolean var2, double var3) {
        boolean var14 = var2;
        if (!(var1 != null)) return false;
        double fallDistance = ((ClientPlayerEntity) var0).fallDistance;
        int var21 =
                fallDistance != var3
                        ? (!Double.isNaN(fallDistance) && !Double.isNaN(var3)
                                ? Double.compare(fallDistance, var3)
                                : -1)
                        : 0;
        if (var21 <= 0) {
            if (!diadlo.module.impl.movement.AirStuck.isActive()) {
                return false;
            }
        }
        if (!(!((ClientPlayerEntity) var0).isOnGround())) return false;
        if (!(!((ClientPlayerEntity) var0).isClimbing())) return false;
        if (!(!((ClientPlayerEntity) var0).isTouchingWater())) return false;
        if (!(!((ClientPlayerEntity) var0).isSwimming())) return false;
        if (!(!((ClientPlayerEntity) var0).hasVehicle())) return false;
        if (var14) {
            return true;
        }
        return !((ClientPlayerEntity) var0).isSprinting();
    }
}
