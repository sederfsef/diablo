package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.World;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.combat.auraComponent.GCDUtil;
import diadlo.module.impl.combat.auraComponent.RayTraceUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.module.impl.combat.rotation.UShardRotation;
import diadlo.module.impl.movement.AutoSprint;
import diadlo.utils.friends.FriendStorage;
import diadlo.utils.player.HotbarItemSwitcher;
import diadlo.utils.player.InventorySlotResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@IModule(
        name = "DonutSMP",
        description = "Автоматический Crystal & Anchor комбо с защитой ног и собственной ротацией",
        category = Category.COMBAT)
@Environment(EnvType.CLIENT)
public class DonutSMP extends Module {
    public final ModeSetting mode =
            new ModeSetting("Режим", "Умный", "Умный", "Кристаллы", "Якоря");
    public final ModeSetting smartAnchorMode =
            new ModeSetting(
                            "Якоря в Умном",
                            "Больше якорей",
                            "Больше якорей",
                            "Приоритет якорей",
                            "Попеременно",
                            "По ситуации")
                    .hidden(() -> !this.mode.is("Умный"));
    public final ModeSetting targetFilter =
            new ModeSetting("Цели", "Только игроки", "Только игроки", "Игроки и мобы", "Все");
    public final BooleanSetting surround = new BooleanSetting("Закрывать ноги", true);
    public final ModeSetting surroundMode =
            new ModeSetting("Режим ног", "При опасности", "При опасности", "Всегда");
    public final BooleanSetting hitEnemy = new BooleanSetting("Ударять противника", true);
    public final ModeSetting rotationMode =
            new ModeSetting(
                    "Ротация", "Сайлент", "Сайлент", "Пакетная", "Плавная", "Быстрая", "Отключена");
    public final SliderSetting rotationSpeed =
            new SliderSetting("Скорость ротации", 180.0, 30.0, 180.0, 5.0);
    public final SliderSetting targetRange =
            new SliderSetting("Дистанция цели", 6.0, 3.0, 10.0, 0.5);
    public final SliderSetting placeRange =
            new SliderSetting("Дистанция установки", 4.5, 2.0, 5.5, 0.1);
    public final SliderSetting breakRange =
            new SliderSetting("Дистанция взрыва", 4.5, 2.0, 5.5, 0.1);
    public final SliderSetting speedDelay = new SliderSetting("Задержка цикла", 0.0, 0.0, 5.0, 1.0);
    public final SliderSetting placeDelay =
            new SliderSetting("Задержка установки", 0.0, 0.0, 5.0, 1.0);
    public final SliderSetting breakDelay =
            new SliderSetting("Задержка взрыва", 0.0, 0.0, 5.0, 1.0);
    public final BooleanSetting pearlThrow = new BooleanSetting("Бросок перла", true);
    public final BindSettings pearlKey = new BindSettings("Кнопка перла", -1);
    public final ModeSetting pearlMode =
            new ModeSetting("Режим перла", "Legit", "Legit", "Default");
    public final ModeSetting pearlPosition =
            new ModeSetting(
                    "Позиция для взрыва", "Сзади цели", "Сзади цели", "Перед целью", "Сбоку");
    public final BooleanSetting autoPearl = new BooleanSetting("Авто бросок по дистанции", false);
    public final SliderSetting pearlDistance =
            new SliderSetting("Дистанция авто броска", 7.0, 4.0, 20.0, 0.5)
                    .hidden(() -> !this.autoPearl.get());
    public final BooleanSetting fastPlace = new BooleanSetting("Быстрая установка", true);
    public final BooleanSetting fastBreak = new BooleanSetting("Быстрый взрыв", true);
    public final BooleanSetting autoSwitch = new BooleanSetting("Авто свап", true);
    public final BooleanSetting switchBack = new BooleanSetting("Возвращать оружие", true);
    private LivingEntity currentTarget = null;
    private int cycleDelayTicks = 0;
    private int placeDelayTicks = 0;
    private int breakDelayTicks = 0;
    private int silentIdleTicks = 0;
    private int smartComboStep = 0;
    private boolean wasPearlPressed = false;
    private long lastPearlThrowTime = 0L;
    private boolean sprintCancelled = false;

    public DonutSMP() {
        this.addSettings(
                this.mode,
                this.smartAnchorMode,
                this.targetFilter,
                this.surround,
                this.surroundMode,
                this.hitEnemy,
                this.pearlThrow,
                this.pearlKey,
                this.pearlMode,
                this.pearlPosition,
                this.autoPearl,
                this.pearlDistance,
                this.rotationMode,
                this.rotationSpeed,
                this.targetRange,
                this.placeRange,
                this.breakRange,
                this.speedDelay,
                this.placeDelay,
                this.breakDelay,
                this.fastPlace,
                this.fastBreak,
                this.autoSwitch,
                this.switchBack);
    }

    @Override
    public void onEnable() {
        this.currentTarget = null;
        this.cycleDelayTicks = 0;
        this.placeDelayTicks = 0;
        this.breakDelayTicks = 0;
        this.silentIdleTicks = 0;
        this.wasPearlPressed = false;
        this.lastPearlThrowTime = 0L;
        this.sprintCancelled = false;
        this.smartComboStep = 0;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        if (this.sprintCancelled) {
            this.restoreSprint();
        }

        if (FreeLookUtil.active) {
            if (mc.player != null) {
                mc.player.setYaw(FreeLookUtil.freeYaw);
                mc.player.setPitch(FreeLookUtil.freePitch);
            }

            FreeLookUtil.active = false;
        }

        if (URotations.isRotating()) {
            URotations.currentTask = URotations.RotationTask.IDLE;
        }

        this.currentTarget = null;
        this.silentIdleTicks = 0;
        super.onDisable();
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null) {
            if (this.cycleDelayTicks > 0) {
                this.cycleDelayTicks--;
            }

            if (this.placeDelayTicks > 0) {
                this.placeDelayTicks--;
            }

            if (this.breakDelayTicks > 0) {
                this.breakDelayTicks--;
            }

            if (this.cycleDelayTicks <= 0) {
                this.currentTarget = this.findTarget(this.targetRange.get().floatValue());
                if (this.pearlThrow.get()) {
                    boolean isPearlDown = this.pearlKey.isPressed();
                    if (!this.wasPearlPressed
                            && isPearlDown
                            && System.currentTimeMillis() - this.lastPearlThrowTime > 300L
                            && this.executePearlAction()) {
                        this.cycleDelayTicks = this.speedDelay.get().intValue();
                        this.silentIdleTicks = 0;
                        this.wasPearlPressed = isPearlDown;
                        return;
                    }

                    this.wasPearlPressed = isPearlDown;
                    if (this.autoPearl.get()
                            && this.currentTarget != null
                            && mc.player.distanceTo(this.currentTarget) >= this.pearlDistance.get()
                            && System.currentTimeMillis() - this.lastPearlThrowTime > 1500L
                            && this.executePearlAction()) {
                        this.cycleDelayTicks = this.speedDelay.get().intValue();
                        this.silentIdleTicks = 0;
                        return;
                    }
                }

                if (this.shouldSurround() && this.doSurround()) {
                    this.cycleDelayTicks = this.speedDelay.get().intValue();
                    this.silentIdleTicks = 0;
                } else if (this.currentTarget == null) {
                    this.handleSilentIdle();
                } else {
                    String currentMode = this.mode.get();
                    boolean useCrystals =
                            "Умный".equalsIgnoreCase(currentMode)
                                    || "Кристаллы".equalsIgnoreCase(currentMode);
                    boolean canExplodeAnchors = mc.world.getRegistryKey() != World.NETHER;
                    boolean useAnchors =
                            ("Умный".equalsIgnoreCase(currentMode)
                                            || "Якоря".equalsIgnoreCase(currentMode))
                                    && canExplodeAnchors;
                    if (useAnchors
                            && this.breakDelayTicks <= 0
                            && this.doAnchorInteractions(this.currentTarget)) {
                        this.breakDelayTicks = this.breakDelay.get().intValue();
                        this.cycleDelayTicks = this.speedDelay.get().intValue();
                        this.silentIdleTicks = 0;
                    } else if (useCrystals
                            && this.breakDelayTicks <= 0
                            && this.doBreakCrystals(this.currentTarget)) {
                        this.breakDelayTicks = this.breakDelay.get().intValue();
                        this.cycleDelayTicks = this.speedDelay.get().intValue();
                        this.silentIdleTicks = 0;
                    } else {
                        if (this.placeDelayTicks <= 0) {
                            if ("Якоря".equalsIgnoreCase(currentMode)) {
                                if (useAnchors && this.doPlaceAnchor(this.currentTarget)) {
                                    this.placeDelayTicks = this.placeDelay.get().intValue();
                                    this.cycleDelayTicks = this.speedDelay.get().intValue();
                                    this.silentIdleTicks = 0;
                                    return;
                                }
                            } else if ("Кристаллы".equalsIgnoreCase(currentMode)) {
                                if (useCrystals && this.doPlaceCrystal(this.currentTarget)) {
                                    this.placeDelayTicks = this.placeDelay.get().intValue();
                                    this.cycleDelayTicks = this.speedDelay.get().intValue();
                                    this.silentIdleTicks = 0;
                                    return;
                                }
                            } else if ("Умный".equalsIgnoreCase(currentMode)
                                    && this.executeSmartPlacement(
                                            this.currentTarget, canExplodeAnchors)) {
                                this.placeDelayTicks = this.placeDelay.get().intValue();
                                this.cycleDelayTicks = this.speedDelay.get().intValue();
                                this.silentIdleTicks = 0;
                                return;
                            }
                        }

                        if (this.hitEnemy.get() && this.doMeleeAttack(this.currentTarget)) {
                            this.cycleDelayTicks = this.speedDelay.get().intValue();
                            this.silentIdleTicks = 0;
                        } else {
                            this.handleSilentIdle();
                        }
                    }
                }
            }
        }
    }

    private void handleSilentIdle() {
        if (FreeLookUtil.active
                && (this.rotationMode.is("Сайлент") || this.rotationMode.is("Silent"))) {
            this.silentIdleTicks++;
            if (this.silentIdleTicks > 3) {
                if (mc.player != null) {
                    mc.player.setYaw(FreeLookUtil.freeYaw);
                    mc.player.setPitch(FreeLookUtil.freePitch);
                }

                FreeLookUtil.active = false;
                this.silentIdleTicks = 0;
            }
        }
    }

    private boolean shouldSurround() {
        if (!this.surround.get()) {
            return false;
        } else if (mc.player == null || mc.world == null) {
            return false;
        } else if (!this.hasItem(Items.OBSIDIAN)) {
            return false;
        } else if (!mc.player.isOnGround()) {
            return false;
        } else if (this.surroundMode.is("Всегда")) {
            return true;
        } else {
            for (EndCrystalEntity c :
                    mc.world.getEntitiesByClass(
                            EndCrystalEntity.class,
                            mc.player.getBoundingBox().expand(4.2),
                            Entity::isAlive)) {
                if (this.hasExplosionLineOfSight(
                        mc.player.getEyePos(), c.getBoundingBox().getCenter())) {
                    return true;
                }
            }

            if (this.isHostileAnchorThreatNearby(4.0)) {
                return true;
            } else {
                return this.currentTarget != null && mc.player.distanceTo(this.currentTarget) <= 4.8
                        ? !mc.player.isSprinting()
                                || !(mc.player.getVelocity().horizontalLength() > 0.22)
                        : false;
            }
        }
    }

    private boolean isHostileAnchorThreatNearby(double range) {
        if (mc.player != null && mc.world != null) {
            BlockPos playerPos = mc.player.getBlockPos();
            int r = (int) Math.ceil(range);
            double rangeSq = range * range;

            for (int x = -r; x <= r; x++) {
                for (int y = -r; y <= r; y++) {
                    for (int z = -r; z <= r; z++) {
                        BlockPos pos = playerPos.add(x, y, z);
                        Vec3d center =
                                new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                        if (mc.player.squaredDistanceTo(center) <= rangeSq) {
                            BlockState state = mc.world.getBlockState(pos);
                            if (state.isOf(Blocks.RESPAWN_ANCHOR)) {
                                int charges = (Integer) state.get(RespawnAnchorBlock.CHARGES);
                                if (charges > 0
                                        && this.hasExplosionLineOfSight(
                                                mc.player.getEyePos(), center)) {
                                    return true;
                                }
                            }
                        }
                    }
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean hasExplosionLineOfSight(Vec3d from, Vec3d to) {
        if (mc.world == null) {
            return true;
        } else {
            HitResult result =
                    mc.world.raycast(
                            new RaycastContext(
                                    from, to, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
            return result == null
                    || result.getType() == Type.MISS
                    || result.getPos().distanceTo(to) < 0.8;
        }
    }

    private boolean doSurround() {
        if (mc.player != null && mc.world != null) {
            if (!this.hasItem(Items.OBSIDIAN)) {
                return false;
            } else {
                Box playerBB = mc.player.getBoundingBox();
                int minX = (int) Math.floor(playerBB.minX);
                int maxX = (int) Math.floor(playerBB.maxX);
                int minZ = (int) Math.floor(playerBB.minZ);
                int maxZ = (int) Math.floor(playerBB.maxZ);
                int feetY = (int) Math.floor(playerBB.minY);
                Set<BlockPos> feetPositions = new HashSet<>();

                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        feetPositions.add(new BlockPos(x, feetY, z));
                    }
                }

                Direction[] horizontalDirs =
                        new Direction[] {
                            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
                        };
                int placed = 0;
                int maxPerTick = this.fastPlace.get() ? 4 : 1;

                for (BlockPos footPos : feetPositions) {
                    for (Direction dir : horizontalDirs) {
                        BlockPos offsetPos = footPos.offset(dir);
                        if (!feetPositions.contains(offsetPos)
                                && !this.isBlastResistant(offsetPos)
                                && this.canPlaceBlockAt(offsetPos)) {
                            DonutSMP.PlaceData data = this.getPlaceData(offsetPos);
                            if (data == null) {
                                BlockPos down = offsetPos.down();
                                if (this.canPlaceBlockAt(down)) {
                                    DonutSMP.PlaceData baseData = this.getPlaceData(down);
                                    if (baseData != null
                                            && this.executePlace(Items.OBSIDIAN, baseData, false)) {
                                        if (++placed >= maxPerTick) {
                                            return true;
                                        }
                                    }
                                }
                            } else if (this.executePlace(Items.OBSIDIAN, data, false)) {
                                if (++placed >= maxPerTick) {
                                    return true;
                                }
                            }
                        }
                    }
                }

                if (placed > 0) {
                    if (this.switchBack.get()) {
                        int weapon = this.findWeaponSlot();
                        if (weapon != -1) {
                            this.setSlot(weapon);
                        }
                    }

                    return true;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    private boolean doBreakCrystals(LivingEntity target) {
        if (mc.player != null && mc.world != null) {
            double bRange = this.breakRange.get();
            Box searchBox = mc.player.getBoundingBox().expand(bRange);
            List<EndCrystalEntity> crystals =
                    mc.world.getEntitiesByClass(
                            EndCrystalEntity.class,
                            searchBox,
                            c -> c.isAlive() && mc.player.distanceTo(c) <= bRange);
            if (crystals.isEmpty()) {
                return false;
            } else {
                crystals.removeIf(c -> !this.isCrystalSafeAndEffective(c, target));
                if (crystals.isEmpty()) {
                    return false;
                } else {
                    crystals.sort(
                            Comparator.comparingDouble(
                                    c ->
                                            target != null
                                                    ? c.distanceTo(target)
                                                    : mc.player.distanceTo(c)));
                    boolean broken = false;

                    for (EndCrystalEntity crystal : crystals) {
                        Vec3d crystalCenter = crystal.getBoundingBox().getCenter();
                        this.applyRotation(crystalCenter);
                        mc.interactionManager.attackEntity(mc.player, crystal);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        broken = true;
                        if (!this.fastBreak.get()) {
                            break;
                        }
                    }

                    return broken;
                }
            }
        } else {
            return false;
        }
    }

    private boolean isCrystalSafeAndEffective(EndCrystalEntity crystal, LivingEntity target) {
        if (mc.player != null && crystal != null && crystal.isAlive()) {
            double distToPlayer = mc.player.distanceTo(crystal);
            double distToTarget = target != null ? target.distanceTo(crystal) : Double.MAX_VALUE;
            return target != null && distToTarget > 4.5
                    ? false
                    : this.isPlayerFeetSurrounded()
                            || !(distToPlayer < 2.0)
                            || !(distToPlayer < distToTarget);
        } else {
            return false;
        }
    }

    private boolean doPlaceCrystal(LivingEntity target) {
        if (mc.player != null && mc.world != null && target != null) {
            double pRange = this.placeRange.get();
            Vec3d eyePos = mc.player.getEyePos();
            BlockPos targetFeet = target.getBlockPos();
            List<BlockPos> candidatePositions = this.getTargetCandidatePositions(targetFeet);
            BlockPos bestSpot = null;
            double bestDist = Double.MAX_VALUE;

            for (BlockPos pos : candidatePositions) {
                Vec3d centerTop = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
                if (!(eyePos.distanceTo(centerTop) > pRange)) {
                    BlockState state = mc.world.getBlockState(pos);
                    if (!state.isOf(Blocks.OBSIDIAN) && !state.isOf(Blocks.BEDROCK)) {
                        if (this.hasItem(Items.OBSIDIAN)
                                && this.canPlaceBlockAt(pos)
                                && this.getPlaceData(pos) != null) {
                            BlockPos up = pos.up();
                            if (mc.world.getBlockState(up).isAir()
                                    || mc.world.getBlockState(up).isReplaceable()) {
                                double d = target.squaredDistanceTo(centerTop);
                                if (d < bestDist) {
                                    bestDist = d;
                                    bestSpot = pos;
                                }
                            }
                        }
                    } else if (this.canPlaceCrystalOn(pos)) {
                        double d = target.squaredDistanceTo(centerTop);
                        if (d < bestDist) {
                            bestDist = d;
                            bestSpot = pos;
                        }
                    }
                }
            }

            if (bestSpot == null) {
                return false;
            } else {
                BlockState spotState = mc.world.getBlockState(bestSpot);
                if (!spotState.isOf(Blocks.OBSIDIAN) && !spotState.isOf(Blocks.BEDROCK)) {
                    if (this.hasItem(Items.OBSIDIAN)) {
                        DonutSMP.PlaceData data = this.getPlaceData(bestSpot);
                        if (data != null) {
                            boolean placed =
                                    this.executePlace(Items.OBSIDIAN, data, !this.fastPlace.get());
                            if (placed && this.fastPlace.get() && this.hasItem(Items.END_CRYSTAL)) {
                                this.executePlaceCrystal(bestSpot);
                            }

                            return placed;
                        }
                    }
                } else if (this.hasItem(Items.END_CRYSTAL)) {
                    return this.executePlaceCrystal(bestSpot);
                }

                return false;
            }
        } else {
            return false;
        }
    }

    private boolean executePlaceCrystal(BlockPos obsidianPos) {
        if (mc.player != null && mc.interactionManager != null) {
            Hand hand = this.getHandForItem(Items.END_CRYSTAL);
            int oldSlot = mc.player.getInventory().selectedSlot;
            int crystalSlot = -1;
            if (hand == Hand.MAIN_HAND) {
                crystalSlot = this.findItem(Items.END_CRYSTAL);
                if (crystalSlot == -1) {
                    return false;
                }

                this.setSlot(crystalSlot);
            }

            Vec3d hitVec =
                    new Vec3d(
                            obsidianPos.getX() + 0.5,
                            obsidianPos.getY() + 1.0,
                            obsidianPos.getZ() + 0.5);
            this.applyRotation(hitVec);
            BlockHitResult hit = new BlockHitResult(hitVec, Direction.UP, obsidianPos, false);
            mc.interactionManager.interactBlock(mc.player, hand, hit);
            mc.player.swingHand(hand);
            if (this.fastBreak.get()) {
                this.doBreakCrystals(this.currentTarget);
            }

            if (this.switchBack.get()
                    && hand == Hand.MAIN_HAND
                    && oldSlot != crystalSlot
                    && crystalSlot != -1) {
                int weapon = this.findWeaponSlot();
                this.setSlot(weapon != -1 ? weapon : oldSlot);
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean executeSmartPlacement(LivingEntity target, boolean canExplodeAnchors) {
        boolean hasAnchorItems =
                canExplodeAnchors
                        && this.hasItem(Items.RESPAWN_ANCHOR)
                        && this.hasItem(Items.GLOWSTONE);
        boolean hasCrystalItems =
                this.hasItem(Items.END_CRYSTAL)
                        && (this.hasItem(Items.OBSIDIAN) || this.hasExistingObsidianNear(target));
        if (!hasAnchorItems && !hasCrystalItems) {
            return false;
        } else if (hasAnchorItems && !hasCrystalItems) {
            return this.doPlaceAnchor(target);
        } else if (!hasAnchorItems && hasCrystalItems) {
            return this.doPlaceCrystal(target);
        } else {
            String pref = this.smartAnchorMode.get();
            boolean targetFeetProtected = this.isTargetSurrounded(target);
            if (targetFeetProtected) {
                if (this.doPlaceAnchor(target)) {
                    this.smartComboStep++;
                    return true;
                } else {
                    return this.doPlaceCrystal(target);
                }
            } else if ("Приоритет якорей".equalsIgnoreCase(pref)) {
                if (this.doPlaceAnchor(target)) {
                    this.smartComboStep++;
                    return true;
                } else {
                    return this.doPlaceCrystal(target);
                }
            } else if ("Попеременно".equalsIgnoreCase(pref)) {
                if (this.smartComboStep % 2 == 0) {
                    if (this.doPlaceAnchor(target)) {
                        this.smartComboStep++;
                        return true;
                    }

                    if (this.doPlaceCrystal(target)) {
                        this.smartComboStep++;
                        return true;
                    }
                } else {
                    if (this.doPlaceCrystal(target)) {
                        this.smartComboStep++;
                        return true;
                    }

                    if (this.doPlaceAnchor(target)) {
                        this.smartComboStep++;
                        return true;
                    }
                }

                return false;
            } else if ("По ситуации".equalsIgnoreCase(pref)) {
                if (this.hasExistingObsidianNear(target)) {
                    if (this.doPlaceCrystal(target)) {
                        this.smartComboStep++;
                        return true;
                    } else {
                        return this.doPlaceAnchor(target);
                    }
                } else if (this.doPlaceAnchor(target)) {
                    this.smartComboStep++;
                    return true;
                } else {
                    return this.doPlaceCrystal(target);
                }
            } else {
                if (this.smartComboStep % 3 < 2) {
                    if (this.doPlaceAnchor(target)) {
                        this.smartComboStep++;
                        return true;
                    }

                    if (this.doPlaceCrystal(target)) {
                        this.smartComboStep++;
                        return true;
                    }
                } else {
                    if (this.doPlaceCrystal(target)) {
                        this.smartComboStep++;
                        return true;
                    }

                    if (this.doPlaceAnchor(target)) {
                        this.smartComboStep++;
                        return true;
                    }
                }

                return false;
            }
        }
    }

    private boolean isTargetSurrounded(LivingEntity target) {
        if (mc.world != null && target != null) {
            BlockPos feet = target.getBlockPos();
            int blastCount = 0;
            Direction[] dirs =
                    new Direction[] {
                        Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
                    };

            for (Direction d : dirs) {
                BlockPos p = feet.offset(d);
                if (this.isBlastResistant(p)) {
                    blastCount++;
                }
            }

            return blastCount >= 2;
        } else {
            return false;
        }
    }

    private boolean hasExistingObsidianNear(LivingEntity target) {
        if (mc.world != null && target != null) {
            BlockPos feet = target.getBlockPos();

            for (BlockPos p : this.getTargetCandidatePositions(feet)) {
                BlockState s = mc.world.getBlockState(p);
                if ((s.isOf(Blocks.OBSIDIAN) || s.isOf(Blocks.BEDROCK))
                        && this.canPlaceCrystalOn(p)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean doAnchorInteractions(LivingEntity target) {
        if (mc.player != null && mc.world != null && target != null) {
            double pRange = this.placeRange.get();
            BlockPos targetFeet = target.getBlockPos();
            List<BlockPos> candidatePositions = this.getTargetCandidatePositions(targetFeet);
            BlockPos anchorPos = null;
            double bestDist = Double.MAX_VALUE;

            for (BlockPos pos : candidatePositions) {
                Vec3d center = new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                if (!(mc.player.getEyePos().distanceTo(center) > pRange)) {
                    BlockState state = mc.world.getBlockState(pos);
                    if (state.isOf(Blocks.RESPAWN_ANCHOR)
                            && this.isAnchorSafeAndEffective(pos, target)) {
                        double d = target.squaredDistanceTo(center);
                        if (d < bestDist) {
                            bestDist = d;
                            anchorPos = pos;
                        }
                    }
                }
            }

            if (anchorPos == null) {
                return false;
            } else {
                BlockState state = mc.world.getBlockState(anchorPos);
                int charges = (Integer) state.get(RespawnAnchorBlock.CHARGES);
                if (charges != 0) {
                    return this.executeDetonateAnchor(anchorPos);
                } else {
                    return this.hasItem(Items.GLOWSTONE)
                            ? this.executeChargeAnchor(anchorPos)
                            : false;
                }
            }
        } else {
            return false;
        }
    }

    private boolean doPlaceAnchor(LivingEntity target) {
        if (mc.player != null && mc.world != null && target != null) {
            if (this.hasItem(Items.RESPAWN_ANCHOR) && this.hasItem(Items.GLOWSTONE)) {
                double pRange = this.placeRange.get();
                Vec3d eyePos = mc.player.getEyePos();
                BlockPos targetFeet = target.getBlockPos();
                List<BlockPos> candidatePositions = this.getTargetCandidatePositions(targetFeet);
                BlockPos bestSpot = null;
                double bestDist = Double.MAX_VALUE;

                for (BlockPos pos : candidatePositions) {
                    Vec3d centerPos =
                            new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (!(eyePos.distanceTo(centerPos) > pRange)
                            && this.isPlacementPositionSafe(pos, target)
                            && this.canPlaceBlockAt(pos)) {
                        DonutSMP.PlaceData data = this.getPlaceData(pos);
                        if (data != null) {
                            double d = target.squaredDistanceTo(centerPos);
                            if (this.isTargetSurrounded(target) && pos.getY() > targetFeet.getY()) {
                                d *= 0.5;
                            }

                            if (d < bestDist) {
                                bestDist = d;
                                bestSpot = pos;
                            }
                        }
                    }
                }

                if (bestSpot == null) {
                    return false;
                } else {
                    DonutSMP.PlaceData data = this.getPlaceData(bestSpot);
                    if (data == null) {
                        return false;
                    } else {
                        boolean placed =
                                this.executePlace(
                                        Items.RESPAWN_ANCHOR, data, !this.fastPlace.get());
                        if (placed && this.fastPlace.get() && this.hasItem(Items.GLOWSTONE)) {
                            this.executeChargeAnchor(bestSpot);
                        }

                        return placed;
                    }
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean isAnchorSafeAndEffective(BlockPos anchorPos, LivingEntity target) {
        if (mc.player != null && target != null) {
            Vec3d center =
                    new Vec3d(
                            anchorPos.getX() + 0.5, anchorPos.getY() + 0.5, anchorPos.getZ() + 0.5);
            double distToPlayer = mc.player.getEyePos().distanceTo(center);
            double distToTargetSq = target.squaredDistanceTo(center);
            return distToTargetSq > 10.240000000000002
                    ? false
                    : this.isPlayerFeetSurrounded()
                            || !(distToPlayer < 2.2)
                            || !(distToPlayer * distToPlayer < distToTargetSq);
        } else {
            return false;
        }
    }

    private boolean isPlacementPositionSafe(BlockPos pos, LivingEntity target) {
        if (mc.player != null && target != null) {
            Vec3d center = new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            double distToPlayer = mc.player.getEyePos().distanceTo(center);
            double distToTargetSq = target.squaredDistanceTo(center);
            return distToTargetSq > 10.240000000000002
                    ? false
                    : this.isPlayerFeetSurrounded()
                            || !(distToPlayer < 2.2)
                            || !(distToPlayer * distToPlayer < distToTargetSq);
        } else {
            return false;
        }
    }

    private boolean isPlayerFeetSurrounded() {
        if (mc.player != null && mc.world != null) {
            BlockPos feet = mc.player.getBlockPos();
            Direction[] dirs =
                    new Direction[] {
                        Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
                    };
            int count = 0;

            for (Direction d : dirs) {
                if (this.isBlastResistant(feet.offset(d))) {
                    count++;
                }
            }

            return count >= 3;
        } else {
            return false;
        }
    }

    private boolean executeChargeAnchor(BlockPos anchorPos) {
        if (mc.player != null && mc.interactionManager != null) {
            Hand hand = this.getHandForItem(Items.GLOWSTONE);
            int oldSlot = mc.player.getInventory().selectedSlot;
            int glowSlot = -1;
            if (hand == Hand.MAIN_HAND) {
                glowSlot = this.findItem(Items.GLOWSTONE);
                if (glowSlot == -1) {
                    return false;
                }

                this.setSlot(glowSlot);
            }

            Vec3d hitVec =
                    new Vec3d(
                            anchorPos.getX() + 0.5, anchorPos.getY() + 1.0, anchorPos.getZ() + 0.5);
            this.applyRotation(hitVec);
            BlockHitResult hit = new BlockHitResult(hitVec, Direction.UP, anchorPos, false);
            mc.interactionManager.interactBlock(mc.player, hand, hit);
            mc.player.swingHand(hand);
            if (this.fastBreak.get()) {
                this.executeDetonateAnchor(anchorPos);
            } else if (this.switchBack.get()
                    && hand == Hand.MAIN_HAND
                    && oldSlot != glowSlot
                    && glowSlot != -1) {
                int weapon = this.findWeaponSlot();
                this.setSlot(weapon != -1 ? weapon : oldSlot);
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean executeDetonateAnchor(BlockPos anchorPos) {
        if (mc.player != null && mc.interactionManager != null) {
            int nonGlowSlot = this.findNonGlowstoneSlot();
            if (nonGlowSlot != -1) {
                this.setSlot(nonGlowSlot);
            }

            Vec3d hitVec =
                    new Vec3d(
                            anchorPos.getX() + 0.5, anchorPos.getY() + 1.0, anchorPos.getZ() + 0.5);
            this.applyRotation(hitVec);
            BlockHitResult hit = new BlockHitResult(hitVec, Direction.UP, anchorPos, false);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
            if (this.switchBack.get()) {
                int weapon = this.findWeaponSlot();
                if (weapon != -1) {
                    this.setSlot(weapon);
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean doMeleeAttack(LivingEntity target) {
        if (mc.player != null && mc.interactionManager != null && target != null) {
            double dist = mc.player.distanceTo(target);
            if (dist > 3.8) {
                return false;
            } else if (mc.player.getAttackCooldownProgress(0.0F) < 0.9F) {
                return false;
            } else {
                int weaponSlot = this.findWeaponSlot();
                int oldSlot = mc.player.getInventory().selectedSlot;
                if (weaponSlot != -1 && weaponSlot != oldSlot) {
                    this.setSlot(weaponSlot);
                }

                Vec3d kneeVec = UShardRotation.getKneePoint(target);
                this.applyRotation(kneeVec);
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
                return true;
            }
        } else {
            return false;
        }
    }

    private boolean executePlace(Item item, DonutSMP.PlaceData data) {
        return this.executePlace(item, data, true);
    }

    private boolean executePlace(Item item, DonutSMP.PlaceData data, boolean autoReturnWeapon) {
        if (mc.player != null && mc.interactionManager != null) {
            Hand hand = this.getHandForItem(item);
            int oldSlot = mc.player.getInventory().selectedSlot;
            int itemSlot = -1;
            if (hand == Hand.MAIN_HAND) {
                itemSlot = this.findItem(item);
                if (itemSlot == -1) {
                    return false;
                }

                this.setSlot(itemSlot);
            }

            this.applyRotation(data.hitVec);
            BlockHitResult hit = new BlockHitResult(data.hitVec, data.side, data.neighbor, false);
            mc.interactionManager.interactBlock(mc.player, hand, hit);
            mc.player.swingHand(hand);
            if (autoReturnWeapon
                    && this.switchBack.get()
                    && hand == Hand.MAIN_HAND
                    && oldSlot != itemSlot
                    && itemSlot != -1) {
                int weapon = this.findWeaponSlot();
                this.setSlot(weapon != -1 ? weapon : oldSlot);
            }

            return true;
        } else {
            return false;
        }
    }

    private List<BlockPos> getTargetCandidatePositions(BlockPos targetFeet) {
        List<BlockPos> list = new ArrayList<>();
        Direction[] dirs =
                new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

        for (Direction d : dirs) {
            list.add(targetFeet.offset(d));
        }

        list.add(targetFeet.down());

        for (Direction d : dirs) {
            list.add(targetFeet.offset(d).down());
        }

        for (Direction d : dirs) {
            list.add(targetFeet.offset(d).up());
        }

        list.add(targetFeet.up(2));
        list.add(targetFeet.add(1, 0, 1));
        list.add(targetFeet.add(1, 0, -1));
        list.add(targetFeet.add(-1, 0, 1));
        list.add(targetFeet.add(-1, 0, -1));
        list.add(targetFeet.add(1, 1, 1));
        list.add(targetFeet.add(1, 1, -1));
        list.add(targetFeet.add(-1, 1, 1));
        list.add(targetFeet.add(-1, 1, -1));
        list.add(targetFeet.add(1, -1, 1));
        list.add(targetFeet.add(1, -1, -1));
        list.add(targetFeet.add(-1, -1, 1));
        list.add(targetFeet.add(-1, -1, -1));
        return list;
    }

    private boolean canPlaceBlockAt(BlockPos pos) {
        if (mc.world == null) {
            return false;
        } else {
            BlockState state = mc.world.getBlockState(pos);
            if (!state.isAir() && !state.isReplaceable()) {
                return false;
            } else {
                Box box = new Box(pos);
                List<Entity> blockers =
                        mc.world.getEntitiesByClass(
                                Entity.class,
                                box,
                                e ->
                                        !(e instanceof ItemEntity)
                                                && !(e instanceof ExperienceOrbEntity));
                return blockers.isEmpty();
            }
        }
    }

    private boolean canPlaceCrystalOn(BlockPos obsidianPos) {
        if (mc.world == null) {
            return false;
        } else {
            BlockState state = mc.world.getBlockState(obsidianPos);
            if (!state.isOf(Blocks.OBSIDIAN) && !state.isOf(Blocks.BEDROCK)) {
                return false;
            } else {
                BlockPos up = obsidianPos.up();
                BlockState upState = mc.world.getBlockState(up);
                if (!upState.isAir() && !upState.isReplaceable()) {
                    return false;
                } else {
                    Box crystalBox =
                            new Box(
                                    obsidianPos.getX(),
                                    obsidianPos.getY() + 1.0,
                                    obsidianPos.getZ(),
                                    obsidianPos.getX() + 1.0,
                                    obsidianPos.getY() + 2.0,
                                    obsidianPos.getZ() + 1.0);
                    List<Entity> blockers =
                            mc.world.getEntitiesByClass(
                                    Entity.class,
                                    crystalBox,
                                    e ->
                                            !(e instanceof ItemEntity)
                                                    && !(e instanceof ExperienceOrbEntity));
                    return blockers.isEmpty();
                }
            }
        }
    }

    private boolean isBlastResistant(BlockPos pos) {
        if (mc.world == null) {
            return false;
        } else {
            BlockState state = mc.world.getBlockState(pos);
            return state.isOf(Blocks.OBSIDIAN)
                    || state.isOf(Blocks.BEDROCK)
                    || state.isOf(Blocks.RESPAWN_ANCHOR)
                    || state.isOf(Blocks.ENDER_CHEST)
                    || state.isOf(Blocks.ANVIL)
                    || state.isOf(Blocks.CHIPPED_ANVIL)
                    || state.isOf(Blocks.DAMAGED_ANVIL);
        }
    }

    private DonutSMP.PlaceData getPlaceData(BlockPos targetPos) {
        if (mc.world != null && mc.player != null) {
            double reach = this.placeRange.get();
            Vec3d eyePos = mc.player.getEyePos();
            BlockPos down = targetPos.down();
            BlockState downState = mc.world.getBlockState(down);
            if (!downState.isAir()
                    && !downState.isReplaceable()
                    && downState.isSolidBlock(mc.world, down)) {
                Vec3d hitVec =
                        new Vec3d(targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5);
                if (eyePos.distanceTo(hitVec) <= reach) {
                    return new DonutSMP.PlaceData(down, Direction.UP, hitVec);
                }
            }

            for (Direction dir : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                BlockPos neighbor = targetPos.offset(dir);
                BlockState neighborState = mc.world.getBlockState(neighbor);
                if (!neighborState.isAir()
                        && !neighborState.isReplaceable()
                        && neighborState.isSolidBlock(mc.world, neighbor)) {
                    Direction side = dir.getOpposite();
                    Vec3d hitVec =
                            new Vec3d(
                                    neighbor.getX() + 0.5 + side.getOffsetX() * 0.5,
                                    neighbor.getY() + 0.5 + side.getOffsetY() * 0.5,
                                    neighbor.getZ() + 0.5 + side.getOffsetZ() * 0.5);
                    if (eyePos.distanceTo(hitVec) <= reach) {
                        return new DonutSMP.PlaceData(neighbor, side, hitVec);
                    }
                }
            }

            BlockPos up = targetPos.up();
            BlockState upState = mc.world.getBlockState(up);
            if (!upState.isAir()
                    && !upState.isReplaceable()
                    && upState.isSolidBlock(mc.world, up)) {
                Vec3d hitVec =
                        new Vec3d(
                                targetPos.getX() + 0.5,
                                targetPos.getY() + 1.0,
                                targetPos.getZ() + 0.5);
                if (eyePos.distanceTo(hitVec) <= reach) {
                    return new DonutSMP.PlaceData(up, Direction.DOWN, hitVec);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private void applyRotation(Vec3d targetVec) {
        if (targetVec != null && mc.player != null) {
            float[] rots = calculateRotations(targetVec);
            this.applyRotation(rots[0], rots[1]);
        }
    }

    private void applyRotation(float targetYaw, float targetPitch) {
        if (mc.player != null) {
            String rMode = this.rotationMode.get();
            if (!"Отключена".equalsIgnoreCase(rMode)) {
                float speed = this.rotationSpeed.get().floatValue();
                if ("Сайлент".equalsIgnoreCase(rMode) || "Silent".equalsIgnoreCase(rMode)) {
                    float clientYaw = mc.player.getYaw();
                    float clientPitch = mc.player.getPitch();
                    float gcdYaw = GCDUtil.snapToCameraGCD(clientYaw, targetYaw);
                    float gcdPitch = GCDUtil.snapPitchToCameraGCD(clientPitch, targetPitch);
                    if (!FreeLookUtil.active) {
                        FreeLookUtil.freeYaw = clientYaw;
                        FreeLookUtil.freePitch = clientPitch;
                        FreeLookUtil.active = true;
                    }

                    mc.player.setYaw(gcdYaw);
                    mc.player.setPitch(gcdPitch);
                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler()
                                .sendPacket(
                                        new LookAndOnGround(
                                                gcdYaw,
                                                gcdPitch,
                                                mc.player.isOnGround(),
                                                mc.player.horizontalCollision));
                    }

                    this.silentIdleTicks = 0;
                } else if ("Пакетная".equalsIgnoreCase(rMode)) {
                    URotations.update(new Rotation(targetYaw, targetPitch), speed, speed, 3, 15);
                } else if ("Плавная".equalsIgnoreCase(rMode)) {
                    float currentYaw = mc.player.getYaw();
                    float currentPitch = mc.player.getPitch();
                    float yawDiff = MathHelper.wrapDegrees(targetYaw - currentYaw);
                    float pitchDiff = targetPitch - currentPitch;
                    float stepYaw = MathHelper.clamp(yawDiff, -speed, speed);
                    float stepPitch = MathHelper.clamp(pitchDiff, -speed, speed);
                    mc.player.setYaw(GCDUtil.snapToCameraGCD(currentYaw, currentYaw + stepYaw));
                    mc.player.setPitch(
                            GCDUtil.snapPitchToCameraGCD(currentPitch, currentPitch + stepPitch));
                } else if ("Быстрая".equalsIgnoreCase(rMode)) {
                    mc.player.setYaw(GCDUtil.snapToCameraGCD(mc.player.getYaw(), targetYaw));
                    mc.player.setPitch(
                            GCDUtil.snapPitchToCameraGCD(mc.player.getPitch(), targetPitch));
                }
            }
        }
    }

    private boolean executePearlAction() {
        if (mc.player != null && mc.world != null) {
            if (mc.player
                    .getItemCooldownManager()
                    .isCoolingDown(new ItemStack(Items.ENDER_PEARL))) {
                return false;
            } else {
                LivingEntity target =
                        this.currentTarget != null
                                ? this.currentTarget
                                : this.findTarget(this.targetRange.get().floatValue());
                if (target == null) {
                    return this.throwPearl(mc.player.getYaw(), mc.player.getPitch());
                } else {
                    Vec3d targetPos = new Vec3d(target.getX(), target.getY(), target.getZ());
                    String posMode = this.pearlPosition.get();
                    Vec3d optimalSpot;
                    if ("Сзади цели".equalsIgnoreCase(posMode)) {
                        Vec3d look = Vec3d.fromPolar(0.0F, target.getYaw()).normalize();
                        optimalSpot = targetPos.subtract(look.multiply(2.2));
                    } else if ("Сбоку".equalsIgnoreCase(posMode)) {
                        Vec3d look = Vec3d.fromPolar(0.0F, target.getYaw() + 90.0F).normalize();
                        optimalSpot = targetPos.add(look.multiply(2.2));
                    } else {
                        Vec3d playerPos =
                                new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
                        Vec3d dir =
                                playerPos.subtract(targetPos).multiply(1.0, 0.0, 1.0).normalize();
                        if (dir.lengthSquared() < 0.01) {
                            dir = Vec3d.fromPolar(0.0F, target.getYaw() - 180.0F).normalize();
                        }

                        optimalSpot = targetPos.add(dir.multiply(2.2));
                    }

                    optimalSpot = this.getGroundPosition(optimalSpot);
                    float[] traj =
                            this.calculatePearlTrajectory(mc.player.getEyePos(), optimalSpot);
                    boolean thrown = this.throwPearl(traj[0], traj[1]);
                    if (thrown) {
                        this.lastPearlThrowTime = System.currentTimeMillis();
                        this.silentIdleTicks = 0;
                    }

                    return thrown;
                }
            }
        } else {
            return false;
        }
    }

    private boolean throwPearl(float yaw, float pitch) {
        if (mc.player != null && mc.interactionManager != null) {
            if (mc.player
                    .getItemCooldownManager()
                    .isCoolingDown(new ItemStack(Items.ENDER_PEARL))) {
                return false;
            } else {
                InventorySlotResult hotbar = HotbarItemSwitcher.findInHotbar(Items.ENDER_PEARL);
                boolean hasOffhand = mc.player.getOffHandStack().isOf(Items.ENDER_PEARL);
                InventorySlotResult inv =
                        hotbar.found()
                                ? null
                                : HotbarItemSwitcher.findInInventory(Items.ENDER_PEARL);
                if (hotbar.found() || hasOffhand || inv != null && inv.found()) {
                    this.applyRotation(yaw, pitch);
                    boolean isLegit = this.pearlMode.is("Legit");
                    if (hasOffhand) {
                        mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
                        mc.player.swingHand(Hand.OFF_HAND);
                        return true;
                    } else if (hotbar.found()) {
                        int oldSlot = mc.player.getInventory().selectedSlot;
                        int pearlSlot = hotbar.slot();
                        if (isLegit) {
                            this.cancelSprint(2);
                            this.setSlot(pearlSlot);
                            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                            mc.player.swingHand(Hand.MAIN_HAND);
                            this.restoreSprint();
                            if (this.switchBack.get()) {
                                int weapon = this.findWeaponSlot();
                                this.setSlot(weapon != -1 ? weapon : oldSlot);
                            }
                        } else {
                            this.setSlot(pearlSlot);
                            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                            mc.player.swingHand(Hand.MAIN_HAND);
                            if (this.switchBack.get()) {
                                int weapon = this.findWeaponSlot();
                                this.setSlot(weapon != -1 ? weapon : oldSlot);
                            }
                        }

                        return true;
                    } else if (inv != null && inv.found() && !inv.isHotbar()) {
                        int currentSlot = mc.player.getInventory().selectedSlot;
                        if (isLegit) {
                            this.cancelSprint(2);
                        }

                        this.sendEmptyPlayerInput();
                        mc.interactionManager.clickSlot(
                                0, inv.slot(), currentSlot, SlotActionType.SWAP, mc.player);
                        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        mc.interactionManager.clickSlot(
                                0, inv.slot(), currentSlot, SlotActionType.SWAP, mc.player);
                        this.restorePlayerInput();
                        if (isLegit) {
                            this.restoreSprint();
                        }

                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    private Vec3d getGroundPosition(Vec3d pos) {
        if (mc.world == null) {
            return pos;
        } else {
            BlockPos blockPos = BlockPos.ofFloored(pos.x, pos.y, pos.z);

            for (int dy = 2; dy >= -4; dy--) {
                BlockPos checkPos = blockPos.up(dy);
                BlockState state = mc.world.getBlockState(checkPos);
                if (!state.isAir()
                        && !state.isReplaceable()
                        && state.isSolidBlock(mc.world, checkPos)) {
                    return new Vec3d(pos.x, checkPos.getY() + 1.0, pos.z);
                }
            }

            return pos;
        }
    }

    private float[] calculatePearlTrajectory(Vec3d startPos, Vec3d targetLanding) {
        double dx = targetLanding.x - startPos.x;
        double dz = targetLanding.z - startPos.z;
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float bestPitch = -45.0F;
        double closestDist = Double.MAX_VALUE;

        for (float testPitch = -75.0F; testPitch <= 35.0F; testPitch++) {
            Vec3d dir = RayTraceUtil.getVectorForRotation(testPitch, yaw);
            Vec3d vel = dir.multiply(1.5);
            Vec3d simPos = startPos;

            for (int tick = 0; tick < 60; tick++) {
                Vec3d nextPos = simPos.add(vel);
                HitResult hit =
                        mc.world != null
                                ? mc.world.raycast(
                                        new RaycastContext(
                                                simPos,
                                                nextPos,
                                                ShapeType.COLLIDER,
                                                FluidHandling.NONE,
                                                mc.player))
                                : null;
                if (hit != null && hit.getType() == Type.BLOCK) {
                    double dist = hit.getPos().distanceTo(targetLanding);
                    if (dist < closestDist) {
                        closestDist = dist;
                        bestPitch = testPitch;
                    }
                    break;
                }

                simPos = nextPos;
                vel = vel.multiply(0.99).subtract(0.0, 0.03, 0.0);
                if (nextPos.y < targetLanding.y - 4.0) {
                    double dist = nextPos.distanceTo(targetLanding);
                    if (dist < closestDist) {
                        closestDist = dist;
                        bestPitch = testPitch;
                    }
                    break;
                }
            }
        }

        return new float[] {yaw, bestPitch};
    }

    private void cancelSprint(int ticks) {
        if (mc.player != null && mc.player.isSprinting()) {
            mc.player.setSprinting(false);
            mc.options.sprintKey.setPressed(false);
            this.sprintCancelled = true;
            AutoSprint.legitSprintResetTicks = Math.max(AutoSprint.legitSprintResetTicks, ticks);
        }
    }

    private void restoreSprint() {
        if (this.sprintCancelled && mc.player != null) {
            mc.options.sprintKey.setPressed(
                    InputUtil.isKeyPressed(
                            mc.getWindow(), mc.options.sprintKey.getDefaultKey().getCode()));
            this.sprintCancelled = false;
        }
    }

    private void sendEmptyPlayerInput() {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler()
                    .sendPacket(
                            new PlayerInputC2SPacket(
                                    new PlayerInput(
                                            false, false, false, false, false, false, false)));
        }
    }

    private void restorePlayerInput() {
        if (mc.getNetworkHandler() != null && mc.player != null) {
            mc.getNetworkHandler()
                    .sendPacket(new PlayerInputC2SPacket(mc.player.input.playerInput));
        }
    }

    public static float[] calculateRotations(Vec3d targetVec) {
        if (mc.player == null) {
            return new float[] {0.0F, 0.0F};
        } else {
            Vec3d eyes = mc.player.getEyePos();
            double diffX = targetVec.x - eyes.x;
            double diffY = targetVec.y - eyes.y;
            double diffZ = targetVec.z - eyes.z;
            double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
            float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
            float pitch = (float) (-Math.toDegrees(Math.atan2(diffY, diffXZ)));
            return new float[] {
                mc.player.getYaw() + MathHelper.wrapDegrees(yaw - mc.player.getYaw()),
                MathHelper.clamp(pitch, -90.0F, 90.0F)
            };
        }
    }

    private boolean hasItem(Item item) {
        if (mc.player == null) {
            return false;
        } else if (mc.player.getOffHandStack().isOf(item)) {
            return true;
        } else if (this.findItemInHotbar(item) != -1) {
            return true;
        } else if (!this.autoSwitch.get()) {
            return false;
        } else {
            InventorySlotResult inv = HotbarItemSwitcher.findInInventory(item);
            return inv != null && inv.found();
        }
    }

    private Hand getHandForItem(Item item) {
        if (mc.player == null) {
            return Hand.MAIN_HAND;
        } else {
            return mc.player.getOffHandStack().isOf(item) ? Hand.OFF_HAND : Hand.MAIN_HAND;
        }
    }

    private int findItem(Item item) {
        if (mc.player == null) {
            return -1;
        } else {
            int hotbarSlot = this.findItemInHotbar(item);
            if (hotbarSlot != -1) {
                return hotbarSlot;
            } else {
                if (this.autoSwitch.get() && mc.interactionManager != null) {
                    InventorySlotResult inv = HotbarItemSwitcher.findInInventory(item);
                    if (inv != null && inv.found() && !inv.isHotbar()) {
                        int targetSlot = this.findRefillTargetSlot();
                        mc.interactionManager.clickSlot(
                                0, inv.slot(), targetSlot, SlotActionType.SWAP, mc.player);
                        return targetSlot;
                    }
                }

                return -1;
            }
        }
    }

    private int findItemInHotbar(Item item) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty() && stack.isOf(item)) {
                    return i;
                }
            }

            return -1;
        }
    }

    private int findRefillTargetSlot() {
        if (mc.player == null) {
            return 0;
        } else {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).isEmpty()) {
                    return i;
                }
            }

            for (int ix = 8; ix >= 0; ix--) {
                ItemStack s = mc.player.getInventory().getStack(ix);
                if (!s.isOf(Items.MACE)
                        && !s.isIn(ItemTags.SWORDS)
                        && !s.isIn(ItemTags.AXES)
                        && !s.isOf(Items.TOTEM_OF_UNDYING)
                        && !s.isOf(Items.GOLDEN_APPLE)
                        && !s.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                    return ix;
                }
            }

            return mc.player.getInventory().selectedSlot;
        }
    }

    private int findWeaponSlot() {
        if (mc.player == null) {
            return -1;
        } else {
            int bestSlot = -1;
            int bestRank = -1;

            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (!stack.isEmpty()) {
                    Item item = stack.getItem();
                    int rank = -1;
                    if (stack.isOf(Items.MACE)) {
                        rank = 3;
                    } else if (stack.isIn(ItemTags.SWORDS)) {
                        rank = 2;
                    } else if (stack.isIn(ItemTags.AXES)) {
                        rank = 1;
                    }

                    if (rank > bestRank) {
                        bestRank = rank;
                        bestSlot = i;
                    }
                }
            }

            return bestSlot;
        }
    }

    private int findNonGlowstoneSlot() {
        if (mc.player == null) {
            return -1;
        } else {
            int weapon = this.findWeaponSlot();
            if (weapon != -1) {
                return weapon;
            } else {
                for (int i = 0; i < 9; i++) {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    if (!stack.isEmpty()
                            && !stack.isOf(Items.GLOWSTONE)
                            && !stack.isOf(Items.RESPAWN_ANCHOR)) {
                        return i;
                    }
                }

                for (int ix = 0; ix < 9; ix++) {
                    ItemStack stack = mc.player.getInventory().getStack(ix);
                    if (!stack.isOf(Items.GLOWSTONE) && !stack.isOf(Items.RESPAWN_ANCHOR)) {
                        return ix;
                    }
                }

                return mc.player.getInventory().selectedSlot;
            }
        }
    }

    private void setSlot(int slot) {
        if (mc.player != null
                && mc.getNetworkHandler() != null
                && slot >= 0
                && slot < 9
                && mc.player.getInventory().selectedSlot != slot) {
            mc.player.getInventory().selectedSlot = slot;
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    private LivingEntity findTarget(float range) {
        if (mc.player != null && mc.world != null) {
            LivingEntity bestEntity = null;
            double closestDist = range;
            boolean playersOnly = this.targetFilter.is("Только игроки");
            boolean allowMobs = this.targetFilter.is("Игроки и мобы");

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity living
                        && living != mc.player
                        && living.isAlive()) {
                    double dist = mc.player.distanceTo(living);
                    if (!(dist > closestDist)) {
                        if (living instanceof PlayerEntity player) {
                            if (player.isCreative() || player.isSpectator()) {
                                continue;
                            }

                            String playerName = player.getName().getString();
                            if (FriendStorage.isFriend(playerName)
                                    || Diadlo.get != null
                                            && Diadlo.get.friendManager != null
                                            && Diadlo.get.friendManager.isFriend(playerName)) {
                                continue;
                            }
                        } else if (playersOnly
                                || !allowMobs
                                        && !(living instanceof Monster)
                                        && !(living instanceof SlimeEntity)
                                || (living instanceof AnimalEntity
                                                || living instanceof VillagerEntity)
                                        && !this.targetFilter.is("Все")) {
                            continue;
                        }

                        bestEntity = living;
                        closestDist = dist;
                    }
                }
            }

            return bestEntity;
        } else {
            return null;
        }
    }

    private static class PlaceData {
        final BlockPos neighbor;
        final Direction side;
        final Vec3d hitVec;

        PlaceData(BlockPos neighbor, Direction side, Vec3d hitVec) {
            this.neighbor = neighbor;
            this.side = side;
            this.hitVec = hitVec;
        }
    }
}
