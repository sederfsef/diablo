package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.AttackEvent;
import diadlo.event.player.EventInput;
import diadlo.event.Priority;
import diadlo.module.api.setting.impl.BindSettings;
import net.minecraft.util.Hand;
import net.minecraft.registry.tag.ItemTags;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ClickSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.MoveComponent;
import diadlo.module.impl.movement.AirStuck;

import java.util.Locale;

@IModule(
        name = "MaceHelper",
        description = "Автоматизирует удары булавой и синхронизирует с Aura при высоте от земли",
        category = Category.COMBAT)
@Environment(EnvType.CLIENT)
public class MaceHelper extends Module {
    private final BindSettings windBind = new BindSettings("Бинд заряда ветра", -1);
    private final BooleanSetting autoMace = new BooleanSetting("Автоматически брать булаву", true);
    private final BooleanSetting swordAfterHit = new BooleanSetting("Меч после удара", true);
    private final BooleanSetting maxDamage = new BooleanSetting("Максимальный урон", true);
    private final SliderSetting jumpDelay = new SliderSetting("Задержка прыжка", 1, 0, 3, 1);
    private boolean windKeyDown;
    private int windPhase, windOriginalSlot = -1, windInventorySlot = -1, windJumpTicks, swordTicks;
    public final ModeSetting mode =
            new ModeSetting("Смена булавы", "Брать в руку", "Брать в руку", "Пакетный");
    public final ModeSetting serverMode = new ModeSetting("Режим", "SpaceTime", "SpaceTime", "Spookytime");
    public final BooleanSetting auraSync = new BooleanSetting("Синхронизация с Aura", true);
    public final BooleanSetting takeOnFall = new BooleanSetting("Брать при падении", true);
    public final SliderSetting fallBlocks =
            new SliderSetting("Со скольки блоков брать", 2.0, 2.0, 20.0, 0.5)
                    .hidden(() -> !this.takeOnFall.get());
    public final SliderSetting groundDistance =
            new SliderSetting("Дистанция до земли", 1.15, 0.1, 3.0, 0.05);
    public final SliderSetting minFallDistance =
            new SliderSetting("Мин. падение", 2.0, 2.0, 5.0, 0.1);
    public final BooleanSetting airAttack = new BooleanSetting("Бить в воздухе", true);
    public final BooleanSetting onlyWindCharge =
            new BooleanSetting("Только Wind Charge", false).hidden(() -> true);
    public final BooleanSetting stopBeforeHit =
            new BooleanSetting("Стоп перед ударом", true).hidden(() -> true);
    public static final long STOP_PRE_TIME_MS = 100L;
    private static final long WIND_CHARGE_TIMEOUT_MS = 4000L;
    private static final long WIND_CHARGE_GROUND_MS = 250L;
    private static final long EQUIP_DELAY_MS = 50L;
    private static final int RESTORE_DELAY_TICKS = 3;
    public static boolean windChargeActive = false;
    public static long windChargeTime = 0L;
    public static boolean stopMovementActive = false;
    public static long stopStartTime = 0L;
    public static int originalHotbarSlot = -1;
    public static int originalInvSlot = -1;
    public static boolean inventorySwapped = false;
    private static int packetSlot = -1;
    private static long equipTime = 0L;
    private static boolean preStopDone = false;
    public static boolean maceAttackDone = false;
    private static long lastMaceAttackMs = 0L;
    private static final long MACE_ATTACK_GAP_MS = 300L;
    private static int pendingRestoreHotbar = -1;
    private static int pendingRestoreInv = -1;
    private static boolean pendingRestorePacket = false;
    private static int pendingRestoreTicks = 0;

    public MaceHelper() {
        this.addSettings(serverMode, this.fallBlocks, this.airAttack, windBind, autoMace, swordAfterHit, jumpDelay, maxDamage);
    }

    public boolean readyForMaceHit(LivingEntity target, double range) {
        if (!enable || !maxDamage.get() || mc.player == null || mc.world == null || target == null || !isMaceOnServer()) return true;
        var velocity = mc.player.getVelocity();
        if (velocity.y >= 0 || mc.player.isOnGround() || AirStuck.isActive()) return true;
        if (!mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(0, velocity.y * 2, 0))) return true;
        var eye = mc.player.getEyePos();
        var nextEye = eye.add(velocity.x, (velocity.y - .08) * .98, velocity.z);
        var box = target.getBoundingBox();
        var futureBox = box.offset(target.getVelocity());
        double current = squaredDistanceToBox(eye, box);
        double future = squaredDistanceToBox(nextEye, futureBox);
        return future > range * range || future >= current - .001 || mc.player.getY() <= target.getY() + target.getHeight() * .5;
    }

    private static double squaredDistanceToBox(net.minecraft.util.math.Vec3d pos, Box box) {
        double x = MathHelper.clamp(pos.x, box.minX, box.maxX) - pos.x;
        double y = MathHelper.clamp(pos.y, box.minY, box.maxY) - pos.y;
        double z = MathHelper.clamp(pos.z, box.minZ, box.maxZ) - pos.z;
        return x*x + y*y + z*z;
    }

    private static MaceHelper instance() {
        return Diadlo.get != null && Diadlo.get.manager != null
                ? Diadlo.get.manager.get(MaceHelper.class)
                : null;
    }

    private static void sendSlotPacket(int slot) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    private static boolean canSwapInventory() {
        return mc.player != null
                && mc.interactionManager != null
                && mc.player.currentScreenHandler == mc.player.playerScreenHandler;
    }

    public static boolean isWindChargeItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (stack.isOf(Items.WIND_CHARGE)) {
            return true;
        } else {
            String id = Registries.ITEM.getId(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
            return id.contains("wind_charge");
        }
    }

    public static boolean isHoldingMace() {
        return mc.player == null ? false : isMace(mc.player.getMainHandStack());
    }

    public static boolean isMace(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        } else if (!stack.isOf(Items.MACE) && !(stack.getItem() instanceof MaceItem)) {
            String path = Registries.ITEM.getId(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
            if (!path.equals("mace") && !path.endsWith("_mace") && !path.startsWith("mace_")) {
                String name = stack.getName().getString().toLowerCase(Locale.ROOT);
                return name.contains("булава") || name.matches(".*\\bmace\\b.*");
            } else {
                return true;
            }
        } else {
            return true;
        }
    }

    public static boolean isMaceOnServer() {
        if (mc.player == null) {
            return false;
        } else {
            return packetSlot >= 0 && packetSlot < 9
                    ? isMace(mc.player.getInventory().getStack(packetSlot))
                    : isHoldingMace();
        }
    }

    private static boolean isEquipSettled() {
        return equipTime == 0L || System.currentTimeMillis() - equipTime >= 50L;
    }

    private static boolean hasEquipState() {
        return windChargeActive || originalHotbarSlot != -1 || inventorySwapped || packetSlot != -1;
    }

    public static void onWindChargeUsed() {
        windChargeActive = true;
        windChargeTime = System.currentTimeMillis();
        maceAttackDone = false;
    }

    public static void onMaceAttack() {
        lastMaceAttackMs = System.currentTimeMillis();
        maceAttackDone = true;
        windChargeActive = false;
        releaseStopMovement();
        AirStuck airStuck = AirStuck.getInstance();
        if (airStuck != null && airStuck.enable && airStuck.maceUnstuckOnHit.get()) {
            airStuck.toggle();
        }

        if (hasEquipState() && !isRestorePending()) {
            scheduleRestore(originalHotbarSlot, inventorySwapped ? originalInvSlot : -1, 1);
        }
    }

    public static boolean isMaceAttackGapPassed() {
        return System.currentTimeMillis() - lastMaceAttackMs >= 300L;
    }

    public static void startStopMovement() {
        if (!stopMovementActive && mc.player != null) {
            stopMovementActive = true;
            stopStartTime = System.currentTimeMillis();
            MoveComponent.stopTicks = 2;
            MoveComponent.stop = true;
            mc.player.setSprinting(false);
            if (mc.options != null && mc.options.sprintKey != null) {
                mc.options.sprintKey.setPressed(false);
            }

            if (mc.getNetworkHandler() != null) {
                mc.getNetworkHandler()
                        .sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
            }
        }
    }

    public static void releaseStopMovement() {
        if (stopMovementActive) {
            stopMovementActive = false;
            stopStartTime = 0L;
            MoveComponent.stop = false;
            MoveComponent.stopTicks = 0;
        }
    }

    public static boolean isRestorePending() {
        return pendingRestoreTicks > 0;
    }

    public static void scheduleRestore() {
        if (pendingRestoreTicks <= 0) {
            scheduleRestore(originalHotbarSlot, inventorySwapped ? originalInvSlot : -1, 3);
        }
    }

    public static void scheduleRestore(int hotbarSlot, int invSlot) {
        scheduleRestore(hotbarSlot, invSlot, 2);
    }

    public static void scheduleRestore(int hotbarSlot, int invSlot, int ticks) {
        pendingRestoreHotbar = hotbarSlot;
        pendingRestoreInv = invSlot;
        pendingRestorePacket = packetSlot != -1;
        pendingRestoreTicks = Math.max(1, ticks);
    }

    public static void adoptSwap(int originalHotbar, int maceInvSlot) {
        if (originalHotbarSlot == -1) {
            originalHotbarSlot = originalHotbar;
        }

        if (maceInvSlot != -1 && !inventorySwapped) {
            inventorySwapped = true;
            originalInvSlot = maceInvSlot;
        }

        equipTime = System.currentTimeMillis();
    }

    private static void cancelDelayedRestore() {
        pendingRestoreTicks = 0;
        pendingRestoreHotbar = -1;
        pendingRestoreInv = -1;
        pendingRestorePacket = false;
    }

    public static void tickDelayedRestore() {
        if (pendingRestoreTicks > 0 && --pendingRestoreTicks <= 0) {
            if (pendingRestoreInv != -1 && !canSwapInventory()) {
                pendingRestoreTicks = 1;
                return;
            }
            performRestore(pendingRestoreHotbar, pendingRestoreInv, pendingRestorePacket);
            cancelDelayedRestore();
            clearEquipState();
        }
    }

    private static void performRestore(int hotbarSlot, int invSlot, boolean packet) {
        if (mc.player != null && mc.interactionManager != null) {
            if (packet) {
                sendSlotPacket(mc.player.getInventory().getSelectedSlot());
            }

            if (invSlot != -1) {
                mc.interactionManager.clickSlot(
                        mc.player.playerScreenHandler.syncId,
                        invSlot,
                        hotbarSlot >= 0 ? hotbarSlot : mc.player.getInventory().getSelectedSlot(),
                        SlotActionType.SWAP,
                        mc.player);
            }

            if (hotbarSlot != -1 && hotbarSlot != mc.player.getInventory().getSelectedSlot()) {
                mc.player.getInventory().setSelectedSlot(hotbarSlot);
                sendSlotPacket(hotbarSlot);
            }
        }
    }

    private static void clearEquipState() {
        inventorySwapped = false;
        originalInvSlot = -1;
        originalHotbarSlot = -1;
        packetSlot = -1;
        equipTime = 0L;
        windChargeActive = false;
    }

    public static void equipMaceToHand() {
        if (mc.player != null && mc.interactionManager != null && !isMaceOnServer()) {
            MaceHelper helper = instance();
            if (helper != null && helper.mode.is("Пакетный")) {
                equipMacePacket();
            } else {
                equipMaceReal();
            }
        }
    }

    private static void equipMacePacket() {
        int maceSlot = AttackAura.findMaceSlot();
        if (maceSlot != -1) {
            int currentSlot = mc.player.getInventory().getSelectedSlot();
            if (maceSlot != currentSlot) {
                packetSlot = maceSlot;
                equipTime = System.currentTimeMillis();
                sendSlotPacket(maceSlot);
            }
        }
    }

    private static void equipMaceReal() {
        if (mc.player == null || mc.interactionManager == null) return;
        int maceSlot = AttackAura.findMaceSlot();
        if (maceSlot < 0 && canSwapInventory() && mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
            for (int slot = 9; slot < 36; slot++) if (isMace(mc.player.getInventory().getStack(slot))) { maceSlot = slot; break; }
        }
        if (maceSlot < 0) return;
        int currentSlot = mc.player.getInventory().getSelectedSlot();
        if (maceSlot >= 9) {
            if (inventorySwapped) return;
            originalHotbarSlot = currentSlot; originalInvSlot = maceSlot;
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, maceSlot, currentSlot, SlotActionType.SWAP, mc.player);
            inventorySwapped = true; equipTime = System.currentTimeMillis();
        } else if (maceSlot != currentSlot) {
            if (originalHotbarSlot == -1) originalHotbarSlot = currentSlot;
            mc.player.getInventory().setSelectedSlot(maceSlot);
            sendSlotPacket(maceSlot); equipTime = System.currentTimeMillis();
        }
    }

    public static void restoreMace() {
        cancelDelayedRestore();
        if (inventorySwapped && mc.player != null && !canSwapInventory()) {
            mc.player.closeHandledScreen();
        }
        performRestore(
                originalHotbarSlot, inventorySwapped ? originalInvSlot : -1, packetSlot != -1);
        clearEquipState();
    }

    public static boolean isWindChargeActive() {
        return isMaceThreatOrFalling();
    }

    public static boolean isMaceThreatOrFalling() {
        if (maceAttackDone) {
            return false;
        } else if (mc.player == null) {
            return false;
        } else if (mc.player.isOnGround()) {
            return false;
        } else if (mc.player.isGliding()) {
            return false;
        } else if (!isEquipSettled()) {
            return false;
        } else if (!AirStuck.isActive()) {
            MaceHelper helper = instance();
            double minFall = helper != null ? Math.max(2.0, helper.minFallDistance.get()) : 2.0;
            if (windChargeActive) {
                if (System.currentTimeMillis() - windChargeTime > 4000L) {
                    windChargeActive = false;
                    return false;
                } else {
                    return mc.player.fallDistance >= minFall;
                }
            } else if (isHoldingMace()) {
                return mc.player.fallDistance >= minFall;
            } else if (helper != null && helper.takeOnFall.get()) {
                return mc.player.fallDistance
                        >= Math.max(2.0, (double) helper.fallBlocks.get().floatValue());
            } else {
                return helper != null && helper.onlyWindCharge.get()
                        ? false
                        : mc.player.fallDistance >= minFall;
            }
        } else {
            return isHoldingMace() || isMaceOnServer() || windChargeActive;
        }
    }

    public static double getDistanceToGround(Entity entity) {
        if (entity == null || entity.getEntityWorld() == null) {
            return 0.0;
        } else if (entity.isOnGround()) {
            return 0.0;
        } else {
            World world = entity.getEntityWorld();
            Box box = entity.getBoundingBox();
            double playerBottomY = box.minY;
            int minX = MathHelper.floor(box.minX);
            int maxX = MathHelper.floor(box.maxX);
            int minZ = MathHelper.floor(box.minZ);
            int maxZ = MathHelper.floor(box.maxZ);
            int startY = MathHelper.floor(playerBottomY);
            int endY = Math.max(world.getBottomY(), startY - 40);
            double highestGroundY = Double.NEGATIVE_INFINITY;
            Mutable mutablePos = new Mutable();

            for (int y = startY; y >= endY; y--) {
                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        mutablePos.set(x, y, z);
                        BlockState state = world.getBlockState(mutablePos);
                        VoxelShape shape = state.getCollisionShape(world, mutablePos);
                        if (!shape.isEmpty()) {
                            Box b = shape.getBoundingBox();
                            double blockTopY = y + b.maxY;
                            if (blockTopY <= playerBottomY + 0.001) {
                                double blockMinX = x + b.minX;
                                double blockMaxX = x + b.maxX;
                                double blockMinZ = z + b.minZ;
                                double blockMaxZ = z + b.maxZ;
                                if (box.maxX > blockMinX
                                        && box.minX < blockMaxX
                                        && box.maxZ > blockMinZ
                                        && box.minZ < blockMaxZ
                                        && blockTopY > highestGroundY) {
                                    highestGroundY = blockTopY;
                                }
                            }
                        }
                    }
                }

                if (highestGroundY != Double.NEGATIVE_INFINITY && y + 1.5 <= highestGroundY) {
                    break;
                }
            }

            return highestGroundY == Double.NEGATIVE_INFINITY
                    ? 40.0
                    : Math.max(0.0, playerBottomY - highestGroundY);
        }
    }

    public static LivingEntity getPreStopTarget() {
        if (mc.player != null && mc.world != null) {
            AttackAura aura =
                    Diadlo.get != null && Diadlo.get.manager != null
                            ? Diadlo.get.manager.get(AttackAura.class)
                            : null;
            MaceHelper helper = instance();
            if (helper != null
                    && helper.auraSync.get()
                    && aura != null
                    && aura.enable
                    && AttackAura.target != null
                    && AttackAura.target.isAlive()) {
                double range = aura.attackRange.get() + 0.5;
                if (mc.player.distanceTo(AttackAura.target) <= range) {
                    return AttackAura.target;
                }
            }

            TriggerBot triggerBot =
                    Diadlo.get != null && Diadlo.get.manager != null
                            ? Diadlo.get.manager.get(TriggerBot.class)
                            : null;
            if (triggerBot != null
                    && triggerBot.enable
                    && TriggerBot.target != null
                    && TriggerBot.target.isAlive()
                    && mc.player.distanceTo(TriggerBot.target) <= 4.0) {
                return TriggerBot.target;
            } else {
                return mc.crosshairTarget instanceof EntityHitResult hitResult
                                && hitResult.getEntity() instanceof LivingEntity living
                                && living.isAlive()
                                && living != mc.player
                                && mc.player.distanceTo(living) <= 4.0
                        ? living
                        : null;
            }
        } else {
            return null;
        }
    }

    private static void tickWindChargeState() {
        if (windChargeActive && mc.player != null && !AirStuck.isActive()) {
            long elapsed = System.currentTimeMillis() - windChargeTime;
            if (elapsed > 4000L) {
                windChargeActive = false;
            } else if (mc.player.isOnGround() && elapsed > 250L) {
                windChargeActive = false;
            }
        }
    }

    private boolean shouldPrepareMace() {
        if (maceAttackDone) {
            return false;
        } else if (mc.player == null || mc.player.isOnGround() || mc.player.isGliding()) {
            return false;
        } else if (AirStuck.isActive()) {
            return true;
        } else if (windChargeActive) {
            return mc.player.fallDistance >= 1.0;
        } else {
            LivingEntity target = getPreStopTarget();
            if (target != null) {
                double heightAboveTarget = mc.player.getY() - target.getY();
                if (heightAboveTarget < 1.5 && mc.player.fallDistance < 1.5) {
                    return false;
                }
            }

            MaceHelper helper = instance();
            double minFall = helper != null ? Math.max(1.5, helper.minFallDistance.get()) : 1.5;
            if (this.takeOnFall.get()) {
                double requiredFall = Math.max(serverMode.is("Spookytime") ? 2.0 : 1.5, this.fallBlocks.get());
                return mc.player.fallDistance >= requiredFall;
            } else {
                return this.onlyWindCharge.get() ? false : mc.player.fallDistance >= minFall;
            }
        }
    }

    private boolean shouldPreStop() {
        if (AirStuck.isActive()) {
            return false;
        } else if (maceAttackDone) {
            return false;
        } else if (!this.stopBeforeHit.get() || preStopDone || stopMovementActive) {
            return false;
        } else if (mc.player == null || mc.player.isOnGround() || mc.player.isGliding()) {
            return false;
        } else if (!isMaceOnServer()) {
            return false;
        } else {
            double fallSpeed = -mc.player.getVelocity().y;
            if (fallSpeed <= 0.0) {
                return false;
            } else {
                LivingEntity target = getPreStopTarget();
                if (target == null) {
                    return false;
                } else {
                    double heightAboveTarget = mc.player.getY() - target.getY();
                    if (heightAboveTarget < 1.5 && mc.player.fallDistance < 1.5) {
                        return false;
                    } else {
                        boolean targetInAir =
                                !target.isOnGround() && getDistanceToGround(target) > 1.5;
                        if (this.airAttack.get() && targetInAir) {
                            return mc.player.distanceTo(target) <= 3.8;
                        } else {
                            double reqDist = this.groundDistance.get();
                            double targetGroundDist =
                                    Math.max(0.0, mc.player.getY() - target.getY());
                            return targetGroundDist <= reqDist + fallSpeed * 1.2;
                        }
                    }
                }
            }
        }
    }

    @EventInit(Priority.LOWEST)
    public void windInput(EventInput event) {
        if (windPhase > 0) {
            event.setForward(0); event.setStrafe(0); event.setJump(false); event.setSneak(false); event.setSprint(false);
            if (mc.player != null) mc.player.setSprinting(false);
        }
        if (windJumpTicks > 0 && --windJumpTicks == 0 && mc.player != null && mc.player.isOnGround()) event.setJump(true);
    }

    private void updateWindAction() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) { windPhase = 0; windKeyDown = false; windJumpTicks = swordTicks = 0; return; }
        boolean down = mc.currentScreen == null && windBind.isPressed();
        if (down && !windKeyDown && windPhase == 0) {
            Box box = mc.player.getBoundingBox();
            if (mc.world.isSpaceEmpty(mc.player, new Box(box.minX, box.maxY, box.minZ, box.maxX, box.maxY + 2, box.maxZ))) windPhase = 1;
        }
        windKeyDown = down;
        if (swordTicks > 0 && --swordTicks == 0 && windPhase == 0) {
            for (int i = 0; i < 36; i++) if (mc.player.getInventory().getStack(i).isIn(ItemTags.SWORDS)) {
                int current = mc.player.getInventory().getSelectedSlot();
                if (i < 9) { mc.player.getInventory().setSelectedSlot(i); sendSlotPacket(i); }
                else if (canSwapInventory() && mc.player.currentScreenHandler.getCursorStack().isEmpty()) mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, current, SlotActionType.SWAP, mc.player);
                break;
            }
        }
        if (windPhase == 0) return;
        if (windPhase == 1) { windPhase = 2; return; }
        if (windPhase == 2) {
            Hand hand = null; int slot = -1;
            if (mc.player.getMainHandStack().isOf(Items.WIND_CHARGE)) hand = Hand.MAIN_HAND;
            else if (mc.player.getOffHandStack().isOf(Items.WIND_CHARGE)) hand = Hand.OFF_HAND;
            else for (int i = 0; i < 36; i++) if (mc.player.getInventory().getStack(i).isOf(Items.WIND_CHARGE)) { slot = i; break; }
            if (hand == null && slot < 0) { windPhase = 0; return; }
            ItemStack charge = hand == null ? mc.player.getInventory().getStack(slot) : mc.player.getStackInHand(hand);
            if (mc.player.getItemCooldownManager().isCoolingDown(charge)) { windPhase = 0; return; }
            windOriginalSlot = mc.player.getInventory().getSelectedSlot(); windInventorySlot = -1;
            if (hand == null) {
                if (slot < 9) { mc.player.getInventory().setSelectedSlot(slot); sendSlotPacket(slot); }
                else if (canSwapInventory() && mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                    windInventorySlot = slot;
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, windOriginalSlot, SlotActionType.SWAP, mc.player);
                } else { windPhase = 0; return; }
                hand = Hand.MAIN_HAND;
            }
            float pitch = mc.player.getPitch();
            try { mc.player.setPitch(90); mc.interactionManager.interactItem(mc.player, hand); }
            finally { mc.player.setPitch(pitch); }
            onWindChargeUsed(); windJumpTicks = Math.max(1, jumpDelay.get().intValue()); windPhase = 3; return;
        }
        if (windPhase == 3) {
            if (windInventorySlot >= 0 && (!canSwapInventory() || !mc.player.currentScreenHandler.getCursorStack().isEmpty())) return;
            if (windInventorySlot >= 0) mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, windInventorySlot, windOriginalSlot, SlotActionType.SWAP, mc.player);
            if (windOriginalSlot >= 0 && mc.player.getInventory().getSelectedSlot() != windOriginalSlot) { mc.player.getInventory().setSelectedSlot(windOriginalSlot); sendSlotPacket(windOriginalSlot); }
            windInventorySlot = windOriginalSlot = -1; windPhase = 0;
            if (autoMace.get()) equipMaceToHand();
        }
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        updateWindAction();
        if (mc.player == null) {
            cancelDelayedRestore();
            clearEquipState();
            releaseStopMovement();
            preStopDone = false;
            maceAttackDone = false;
        } else {
            tickDelayedRestore();
            tickWindChargeState();
            if (stopMovementActive) {
                long elapsed = System.currentTimeMillis() - stopStartTime;
                if (elapsed > 120L || mc.player.isOnGround()) {
                    releaseStopMovement();
                }
            }

            if (!mc.player.isOnGround()) {
                if (maceAttackDone) {
                    if (hasEquipState() && !isRestorePending()) {
                        scheduleRestore(
                                originalHotbarSlot, inventorySwapped ? originalInvSlot : -1, 1);
                    }
                } else {
                    if (this.shouldPrepareMace()) {
                        cancelDelayedRestore();
                        if (!isMaceOnServer()) {
                            equipMaceToHand();
                        }
                    }

                    if (this.shouldPreStop()) {
                        startStopMovement();
                        preStopDone = true;
                    }
                }
            } else {
                preStopDone = false;
                maceAttackDone = false;
                if (hasEquipState() && !isRestorePending()) {
                    scheduleRestore();
                }
            }
        }
    }

    @EventInit
    public void onAttack(AttackEvent event) {
        if (swordAfterHit.get() && isMaceOnServer()) swordTicks = 3;
        if (isMaceOnServer() && (hasEquipState() || isMaceThreatOrFalling())) {
            onMaceAttack();
        }
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (event.isSend()
                && event.getPacket() instanceof PlayerInteractItemC2SPacket p
                && mc.player != null
                && (isWindChargeItem(mc.player.getStackInHand(p.getHand()))
                        || isWindChargeItem(mc.player.getMainHandStack())
                        || isWindChargeItem(mc.player.getOffHandStack()))) {
            onWindChargeUsed();
        }
    }

    @Override
    public void onDisable() {
        if (windInventorySlot >= 0 && mc.player != null && mc.interactionManager != null && canSwapInventory()) mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, windInventorySlot, windOriginalSlot, SlotActionType.SWAP, mc.player);
        windPhase = windJumpTicks = swordTicks = 0; windInventorySlot = windOriginalSlot = -1; windKeyDown = false;
        restoreMace();
        releaseStopMovement();
        preStopDone = false;
        maceAttackDone = false;
        super.onDisable();
    }
}
