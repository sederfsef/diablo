package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.world.World;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;

import java.util.concurrent.ThreadLocalRandom;
public final class CombatAttackCooldown {
    private static long lastTimedAttackNanos;
    private static Object player;
    private static Object level;
    private static Object heldItem;
    private static int selectedSlot;
    private static float swordCooldownThreshold;
    private static boolean maceAttackUsed;
    private static int elapsedTicks;
    private static int lastObservedTick;
    private static int nextAttackTick;
    private static Object tickPlayer;

    private CombatAttackCooldown() {}

    public static void update(ClientPlayerEntity player) {
        updateBody(player);
    }

    public static boolean ready(
            ClientPlayerEntity player, ItemStack stack, int lookaheadTicks, boolean enforceInterval) {
        return readyBody(player, stack, lookaheadTicks, enforceInterval);
    }

    public static void onAttack(ClientPlayerEntity player, ItemStack stack, boolean timed) {
        onAttackBody(player, stack, timed);
    }

    public static void reset() {
        resetBody();
    }

    static {
        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.selectedSlot = -1;
        float swordCooldownThreshold = sampleSwordThresholdBody();
        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.swordCooldownThreshold = swordCooldownThreshold;

        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.lastObservedTick = -1;
    }

    public static boolean readyBody(
            Object var0, Object stack, int lookaheadTicks, boolean enforceInterval) {
        boolean var14 = enforceInterval;
        updateBody(var0);
        if (var14) {
            if (Long.compare(diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.lastTimedAttackNanos, 0L)
                    != 0) {
                long var22 = System.nanoTime();
                long lastTimedAttackNanos =
                        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.lastTimedAttackNanos;

                long var30 = (var22 - lastTimedAttackNanos) / 1000000L;

                long var36 = ((long) lookaheadTicks) * 50L;
                long var38 = var30 + var36;
                long var40 = CombatAttackIntervals.currentMillis();

                if (Long.compare(var38, var40) < 0) {
                    return false;
                }
            }
        }

        if (((ClientPlayerEntity) var0).isTouchingWater()) {
            float var45 = lookaheadTicks;
            float attackStrengthScale = ((ClientPlayerEntity) var0).getAttackCooldownProgress(var45);

            int var48 =
                    attackStrengthScale != 1.0F
                            ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(1.0F)
                                    ? Float.compare(attackStrengthScale, 1.0F)
                                    : -1)
                            : 0;
            boolean var49;
            var49 = var48 >= 0;

            return var49;
        } else {
            Item mace = Items.MACE;

            if (((ItemStack) stack).isOf(mace)) {
                if (!(!diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.maceAttackUsed)) return false;
                if (!(!((ClientPlayerEntity) var0).isOnGround())) return false;
                double y = ((ClientPlayerEntity) var0).getVelocity().y;
                int var59 =
                        y != 0.0
                                ? (!Double.isNaN(y) && !Double.isNaN(0.0)
                                        ? Double.compare(y, 0.0)
                                        : 1)
                                : 0;
                if (var59 >= 0) {
                    if (!diadlo.module.impl.movement.AirStuck.isActive()) {
                        return false;
                    }
                }
                if (!MaceItem.shouldDealAdditionalDamage((LivingEntity) var0)) return false;
                return true;
            } else {
                int var65 = diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.elapsedTicks + lookaheadTicks;
                int nextAttackTick = diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.nextAttackTick;
                if (var65 < nextAttackTick) {
                    return false;
                } else {
                    TagKey swords = ItemTags.SWORDS;
                    boolean var69 = ((ItemStack) stack).isIn(swords);
                    float var70;
                    if (var69) {
                        var70 = diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.swordCooldownThreshold;
                    } else {
                        var70 = 1.0F;
                    }

                    float var71 = lookaheadTicks;
                    float attackStrengthScale2 = ((ClientPlayerEntity) var0).getAttackCooldownProgress(var71);
                    int var73 =
                            attackStrengthScale2 != var70
                                    ? (!Float.isNaN(attackStrengthScale2) && !Float.isNaN(var70)
                                            ? Float.compare(attackStrengthScale2, var70)
                                            : -1)
                                    : 0;
                    boolean var74;
                    var74 = var73 >= 0;

                    return var74;
                }
            }
        }
    }

    public static void resetBody() {
        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.lastTimedAttackNanos = 0L;
        CombatAttackIntervals.reset();

        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.player = (Object) null;

        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.level = (Object) null;

        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.heldItem = (Object) null;

        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.selectedSlot = -1;

        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.maceAttackUsed = false;
        float swordCooldownThreshold = sampleSwordThresholdBody();
        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.swordCooldownThreshold = swordCooldownThreshold;

        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.nextAttackTick = 0;
    }

    public static void updateBody(Object var0) {
        if (diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.tickPlayer != var0) {
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.tickPlayer = var0;

            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.lastObservedTick = -1;
        }

        int tickCount = ((ClientPlayerEntity) var0).age;
        int lastObservedTick = diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.lastObservedTick;
        if (tickCount != lastObservedTick) {
            int tickCount2 = ((ClientPlayerEntity) var0).age;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.lastObservedTick = tickCount2;

            int elapsedTicks = diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.elapsedTicks + 1;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.elapsedTicks = elapsedTicks;
        }

        Item heldItem;
        int selectedSlot;
        label47:
        {
            heldItem = ((ClientPlayerEntity) var0).getMainHandStack().getItem();

            selectedSlot = ((ClientPlayerEntity) var0).getInventory().getSelectedSlot();

            if (diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.player == var0) {
                Object level = diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.level;
                World var25 = ((ClientPlayerEntity) var0).getEntityWorld();
                if (level == var25) {
                    break label47;
                }
            }

            resetBody();
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.player = var0;
            World level2 = ((ClientPlayerEntity) var0).getEntityWorld();
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.level = level2;
        }

        label42:
        {
            if (diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.heldItem == heldItem) {
                if (diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.selectedSlot == selectedSlot) {
                    break label42;
                }
            }

            float swordCooldownThreshold = sampleSwordThresholdBody();
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.swordCooldownThreshold = swordCooldownThreshold;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.heldItem = heldItem;
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.selectedSlot = selectedSlot;
        }

        if (!((ClientPlayerEntity) var0).isTouchingWater()) {
            if (!((ClientPlayerEntity) var0).isOnGround()) {
                double y = ((ClientPlayerEntity) var0).getVelocity().y;

                int var37 =
                        y != 0.0
                                ? (!Double.isNaN(y) && !Double.isNaN(0.0)
                                        ? Double.compare(y, 0.0)
                                        : -1)
                                : 0;
                if (var37 < 0) {
                    return;
                }
            }
        }

        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.maceAttackUsed = false;
    }

    public static void onAttackBody(Object var0, Object stack, boolean timed) {
        if (timed) {
            long lastTimedAttackNanos = System.nanoTime();
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.lastTimedAttackNanos = lastTimedAttackNanos;
            CombatAttackIntervals.advance();
        }

        Item mace = Items.MACE;

        if (((ItemStack) stack).isOf(mace)) {
            if (!((ClientPlayerEntity) var0).isTouchingWater()) {
                diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.maceAttackUsed = true;
            }
        }

        TagKey swords = ItemTags.SWORDS;

        if (((ItemStack) stack).isIn(swords)) {
            float swordCooldownThreshold = sampleSwordThresholdBody();
            diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.swordCooldownThreshold = swordCooldownThreshold;
        }

        int elapsedTicks = diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.elapsedTicks;

        int var28 = ThreadLocalRandom.current().nextInt((byte) 0, (byte) 4);
        int nextAttackTick = elapsedTicks + var28;
        diadlo.module.impl.combat.nightix.rotation.CombatAttackCooldown.nextAttackTick = nextAttackTick;
    }

    public static float sampleSwordThresholdBody() {
        return ThreadLocalRandom.current().nextFloat(0.72F, 0.92F);
    }
}
