package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.impl.combat.auraComponent.Attack;
import diadlo.module.impl.movement.AirStuck;

@IModule(
        name = "TriggerBot",
        description = "Автоматически бьет сущность, на которую наведен прицел",
        category = Category.COMBAT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class TriggerBot extends Module {
    public static MultiBooleanSetting targets =
            new MultiBooleanSetting(
                    "Цели",
                    new BooleanSetting("Игроки", true),
                    new BooleanSetting("Голые", true),
                    new BooleanSetting("Мобы", true));
    public static BooleanSetting onlyCrits = new BooleanSetting("Только Криты", true);
    public static BooleanSetting smartCrits = new BooleanSetting("Умные Криты", false);
    public static LivingEntity target;

    public TriggerBot() {
        this.addSettings(targets, onlyCrits, smartCrits);
    }

    @Override
    public void onEnable() {
        target = null;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        target = null;
        super.onDisable();
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        target = null;
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            HitResult hitResult = mc.crosshairTarget;
            if (hitResult != null && hitResult.getType() == Type.ENTITY) {
                EntityHitResult entityHitResult = (EntityHitResult) hitResult;
                if (entityHitResult.getEntity() instanceof LivingEntity livingTarget
                        && this.isValidTarget(livingTarget)) {
                    target = livingTarget;
                    MaceHelper maceHelper =
                            Diadlo.get != null && Diadlo.get.manager != null
                                    ? Diadlo.get.manager.get(MaceHelper.class)
                                    : null;
                    boolean isMaceHelperActive = maceHelper != null && maceHelper.enable;
                    boolean isHoldingMace = MaceHelper.isHoldingMace();
                    AttackAura aura =
                            Diadlo.get != null && Diadlo.get.manager != null
                                    ? Diadlo.get.manager.get(AttackAura.class)
                                    : null;
                    if (aura == null
                            || !aura.enable
                            || !MaceHelper.isWindChargeActive() && !isHoldingMace) {
                        boolean isAirStuck = AirStuck.isActive();
                        double heightAboveTarget = mc.player.getY() - livingTarget.getY();
                        boolean isMaceCombat = isHoldingMace && isMaceHelperActive;
                        boolean isAboveTargetOrHighFall =
                                heightAboveTarget >= 1.5
                                        || mc.player.fallDistance >= 1.5
                                        || isAirStuck;
                        if (isMaceCombat && isAboveTargetOrHighFall) {
                            if (mc.player.isOnGround()
                                    || mc.player.isGliding()
                                    || MaceHelper.maceAttackDone) {
                                return;
                            }

                            if (!isAirStuck) {
                                if (mc.player.getVelocity().y >= 0.0) {
                                    return;
                                }

                                double requiredDist =
                                        maceHelper != null ? maceHelper.groundDistance.get() : 1.15;
                                double targetGroundDist =
                                        Math.max(0.0, mc.player.getY() - livingTarget.getY());
                                double fallSpeed = Math.max(0.0, -mc.player.getVelocity().y);
                                boolean allowAir = maceHelper != null && maceHelper.airAttack.get();
                                boolean targetInAir =
                                        !livingTarget.isOnGround()
                                                && MaceHelper.getDistanceToGround(livingTarget)
                                                        > 1.5;
                                boolean inTargetWindow =
                                        targetGroundDist <= requiredDist + fallSpeed * 1.2;
                                boolean inAirWindow =
                                        allowAir
                                                && targetInAir
                                                && mc.player.distanceTo(livingTarget) <= 3.8;
                                if (!inTargetWindow && !inAirWindow) {
                                    return;
                                }
                            }

                            if (!MaceHelper.isMaceAttackGapPassed()) {
                                return;
                            }
                        }

                        if (!(mc.player.getAttackCooldownProgress(0.0F) < 1.0F)) {
                            boolean shouldAttack = true;
                            AirStuck airStuck = AirStuck.getInstance();
                            boolean airStuckAura =
                                    airStuck != null && airStuck.enable && airStuck.auraSync.get();
                            boolean isVanillaCrit =
                                    mc.player.fallDistance > 0.0
                                                    && mc.player.getVelocity().y < 0.0
                                                    && !mc.player.isOnGround()
                                                    && !mc.player.isClimbing()
                                                    && !mc.player.isTouchingWater()
                                                    && !mc.player.isInLava()
                                                    && !mc.player.hasVehicle()
                                                    && !mc.player.hasStatusEffect(
                                                            StatusEffects.BLINDNESS)
                                            || airStuckAura;
                            if (!smartCrits.get()) {
                                if (onlyCrits.get()) {
                                    shouldAttack = isVanillaCrit;
                                }
                            } else {
                                boolean isJumpingUp =
                                        !mc.player.isOnGround() && mc.player.getVelocity().y >= 0.0;
                                boolean canCritEnvironment =
                                        !mc.player.isTouchingWater()
                                                && !mc.player.isInLava()
                                                && !mc.player.isClimbing()
                                                && !mc.player.hasVehicle();
                                if (isJumpingUp && canCritEnvironment && !airStuckAura) {
                                    shouldAttack = false;
                                } else {
                                    shouldAttack = true;
                                }
                            }

                            if (shouldAttack) {
                                Attack.useEntity(target, () -> {}, () -> {}, Hand.MAIN_HAND, true);
                                if (isMaceCombat && isAboveTargetOrHighFall) {
                                    MaceHelper.onMaceAttack();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (!entity.isAlive()) {
            return false;
        } else if (entity == mc.player) {
            return false;
        } else {
            boolean isPlayer = entity instanceof PlayerEntity;
            if (isPlayer && !targets.get("Игроки")) {
                return false;
            } else if (!isPlayer && !targets.get("Мобы")) {
                return false;
            } else {
                if (isPlayer && !targets.get("Голые")) {
                    PlayerEntity player = (PlayerEntity) entity;
                    boolean hasArmor = false;
                    EquipmentSlot[] armorSlots =
                            new EquipmentSlot[] {
                                EquipmentSlot.HEAD,
                                EquipmentSlot.CHEST,
                                EquipmentSlot.LEGS,
                                EquipmentSlot.FEET
                            };

                    for (EquipmentSlot slot : armorSlots) {
                        if (!player.getEquippedStack(slot).isEmpty()) {
                            hasArmor = true;
                            break;
                        }
                    }

                    if (!hasArmor) {
                        return false;
                    }
                }

                return true;
            }
        }
    }
}
