package diadlo.module.impl.combat;

import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.sync.ItemStackHash;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import diadlo.Diadlo;
import diadlo.module.impl.combat.nightix.rotation.*;
import diadlo.module.impl.combat.nightix.NightixNeuroLifecycle;
import diadlo.module.impl.combat.nightix.NightixNeuroScreen;
import diadlo.module.impl.combat.nightix.NightixRotationEditorScreen;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.decoration.MannequinEntity;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.event.player.EventInput;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ClickSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.combat.auraComponent.AuraUtil;
import diadlo.module.impl.combat.auraComponent.RayTraceUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.FreeLookUtil;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.MoveComponent;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.module.impl.combat.rotation.NeuroRotation;
import diadlo.module.impl.combat.rotation.UExampleRotations;
import diadlo.module.impl.combat.rotation.Spooky2CritSystem;
import diadlo.module.impl.combat.rotation.UFunTestRotation;
import diadlo.module.impl.combat.rotation.UFunTimeRotations;
import diadlo.module.impl.combat.rotation.UHolyWorldRotation;
import diadlo.module.impl.combat.rotation.UShardRotation;
import diadlo.module.impl.combat.rotation.USpooky2Rotation;
import diadlo.module.impl.combat.rotation.USpookytime;
import diadlo.module.impl.movement.AirStuck;
import diadlo.module.impl.movement.AutoSprint;
import diadlo.ui.NeuroScreen;
import diadlo.ui.gui.setting.ColorSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.other.TimerUtil;
import diadlo.utils.player.MoveUtil;
import diadlo.utils.player.MovementManager;
import diadlo.utils.player.PlayerUtil;
import diadlo.utils.render.ColorUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@IModule(
        name = "AttackAura",
        description = "Автоматически атакует существ в радиусе атаки",
        category = Category.COMBAT,
        bind = 82)
@Environment(EnvType.CLIENT)
public class AttackAura extends Module {
    public static LivingEntity target = null;
    public final ModeSetting componentMode =
            new ModeSetting("Режим ротации", "ReallyWorld", "ReallyWorld", "Snap", "SpookyTime", "HVH", "Shard", "Sloth", "Custom", "SpookyNEWAC", "SpaceTimes", "FunSky");
    public final ClickSetting openNeuroMenu =
            new ClickSetting(
                            "Открыть меню",
                            () -> {
                                if (mc != null) {
                                    mc.setScreen(new NightixNeuroScreen(mc.currentScreen));
                                }
                            })
                    .hidden(() -> !this.componentMode.is("Neuro"));
    public final SliderSetting neuroSpeed =
            new SliderSetting("Скорость нейроротации", 1.0, 0.2, 3.0, 0.1)
                    .hidden(() -> !this.componentMode.is("Neuro"));
    public final SliderSetting shardSpeed =
            new SliderSetting("Скорость Shard", 1.0, 0.2, 3.0, 0.1)
                    .hidden(() -> !this.componentMode.is("Shard"));
    public final SliderSetting shardPitchHeight =
            new SliderSetting("Высота Shard", 0.14, 0.05, 0.35, 0.01)
                    .hidden(() -> !this.componentMode.is("Shard"));
    public final BooleanSetting showNeuroHud =
            new BooleanSetting("Худ семплов", false).hidden(() -> !this.componentMode.is("Neuro"));
    public final MultiBooleanSetting checks =
            new MultiBooleanSetting(
                    "Прочее",
                    new BooleanSetting("Не бить когда ешь", true),
                    new BooleanSetting("Бить только с оружием", false));
    public final MultiBooleanSetting targets =
            new MultiBooleanSetting(
                    "Цели",
                    new BooleanSetting("Игроки", true),
                    new BooleanSetting("Друзья", false),
                    new BooleanSetting("Голые", true),
                    new BooleanSetting("Животные", false),
                    new BooleanSetting("Мобы", false),
                    new BooleanSetting("Невидимые", false),
                    new BooleanSetting("Жители", false),
                    new BooleanSetting("NPC", false));
    public final ModeSetting sortMode =
            new ModeSetting(
                    "Сортировка целей", "Наводка", "Наводка", "Адаптивный", "Дистанция", "Здоровье");
    public final SliderSetting attackRange = new SliderSetting("Радиус атаки", 3.0, 3.0, 6.0, 0.1);
    public final SliderSetting rotateDistance =
            new SliderSetting("Радиус прицеливания", 5.0, 0.0, 10.0, 0.1);
    private final BooleanSetting onlycrit = new BooleanSetting("Бить только критами", false);
    public final ModeSetting correctionType =
            new ModeSetting("Коррекция движения", "Focus", "Free", "Focus", "Target");
    public final ModeSetting wallMode = new ModeSetting("Проверка стен", "Полные", "Полные", "Неполные", "Выключено");
    public final BooleanSetting attackThroughWalls = new BooleanSetting("Совместимость проверки стен", false) {
        @Override public Boolean get() { return !wallMode.is("Неполные"); }
    };
    private final BooleanSetting shielbreaker = new BooleanSetting("Ломать Щит ", true);
    private final BooleanSetting SHEIS = new BooleanSetting("Отжимать Щит ", false);
    public final BooleanSetting onlySpaceCritical = new BooleanSetting("Умные криты", false);

    public final ModeSetting snapModeSetting = new ModeSetting("Snap mode", "Normal", "Normal", "Fov", "Random").hidden(() -> !componentMode.is("Snap"));
    public final SliderSetting fovSetting = new SliderSetting("Fov", 60, 5, 180, 1).hidden(() -> !componentMode.is("Snap") || !snapModeSetting.is("Fov"));
    public final BooleanSetting throughWallsSetting = new BooleanSetting("Through walls", false);
    public final ModeSetting gorilaSetting = new ModeSetting("Wall", "None", "None", "Shard", "FunTime").hidden(() -> !throughWallsSetting.get());
    public final BooleanSetting onlyCritsSetting = onlycrit;
    public final BooleanSetting smartCritsSetting = onlySpaceCritical;
    private final FoodAttackGuard foodAttackGuard = new FoodAttackGuard();
    private net.minecraft.client.network.ClientPlayerEntity foodGuardPlayer;
    public final BooleanSetting donTAttackWhileEatingSetting = new BooleanSetting("Не бить с едой в основной руке", true);
    public final BooleanSetting swapToMaxDamageSetting = new BooleanSetting("Swap To Max Damage", false);
    private final ClickSetting rotationConstructorSetting = new ClickSetting("Конструктор ротаций", () -> mc.setScreen(new NightixRotationEditorScreen(mc.currentScreen)));
    private final AuraRotationController nightixRotation = new AuraRotationController();
    private final AuraOffhandSwap nightixOffhand = new AuraOffhandSwap();

    public boolean canCrit;
    private float attackJitter = 0.0F;
    private int lastMsShift = 999;
    TimerUtil stopWatch = new TimerUtil();
    int tickSprint;
    public float yawDelta;
    long rayTraceDisabledTime = -1L;
    private final float[] stYawWindow = new float[5];
    private int stYawWindowIdx = 0;
    private long stLastTick = 0L;
    private int deltaAttackTicks = 0;
    private float deltaAttackPending = 0.0F;
    private float deltaHitJitter = 0.0F;
    private float deltaResetTimer = 2.0F;
    private int deltaHitCount = 0;
    private final float[] deltaPitchHistory = new float[30];
    public static final ModeSetting targetEspMode =
            new ModeSetting(
                    "Отображение цели",
                    "Кольцо",
                    "Не отображать",
                    "Духи",
                    "Кристаллы",
                    "Ромб",
                    "Ромб 2",
                    "Кольцо",
                    "Призраки",
                    "Молнии");
    public static final SliderSetting espRhombusSize =
            new SliderSetting("Размер ромба", 1.0, 0.1, 3.0, 0.1)
                    .hidden(() -> !targetEspMode.is("Ромб") && !targetEspMode.is("Ромб 2"));
    public static final ModeSetting espColorMode =
            new ModeSetting("Цвет", "Тема", "Тема", "Свой")
                    .hidden(() -> targetEspMode.is("Не отображать") || targetEspMode.is("Выкл"));
    public static final ColorSetting espColor =
            new ColorSetting(
                    "Свой цвет",
                    true,
                    -1,
                    () ->
                            !targetEspMode.is("Не отображать")
                                    && !targetEspMode.is("Выкл")
                                    && espColorMode.is("Свой"));
    public static final BooleanSetting espColorOnHit =
            new BooleanSetting("Окрашивать при ударе", false)
                    .hidden(() -> targetEspMode.is("Не отображать") || targetEspMode.is("Выкл"));
    public static final ColorSetting espHitColor =
            new ColorSetting(
                    "Цвет удара",
                    true,
                    -65536,
                    () ->
                            !targetEspMode.is("Не отображать")
                                    && !targetEspMode.is("Выкл")
                                    && espColorOnHit.get());
    public static final BooleanSetting hurtColor = espColorOnHit;
    private static final double[][] SPOOKY_PRESET =
            new double[][] {
                {0.0, 0.52, 0.0},
                {0.0, 0.48, 0.0},
                {0.0, 0.55, 0.0},
                {0.0, 0.45, 0.0},
                {0.0, 0.5, 0.0},
                {0.0, 0.56, 0.0},
                {0.0, 0.44, 0.0},
                {0.2, 0.52, 0.0},
                {-0.2, 0.52, 0.0},
                {0.0, 0.52, 0.2},
                {0.0, 0.52, -0.2},
                {0.2, 0.48, 0.2},
                {0.2, 0.48, -0.2},
                {-0.2, 0.48, 0.2},
                {-0.2, 0.48, -0.2},
                {0.28, 0.5, 0.0},
                {-0.28, 0.5, 0.0},
                {0.0, 0.5, 0.28},
                {0.0, 0.5, -0.28},
                {0.16, 0.46, 0.16},
                {0.16, 0.46, -0.16},
                {-0.16, 0.46, 0.16},
                {-0.16, 0.46, -0.16}
            };

    public static int getESPColor(int index, float alpha, LivingEntity target) {
        int finalAlpha = MathHelper.clamp((int) (alpha * 255.0F), 0, 255);
        int color;
        if (espColorMode.is("Тема")) {
            int base = ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL);
            int themeAlpha =
                    (int) (ThemeEditor.getAlpha(ThemeSettings.MODULE_VISUAL) / 255.0F * finalAlpha);
            color = ColorUtil.applyOpacity(base, MathHelper.clamp(themeAlpha, 0, 255));
        } else {
            int base = espColor.get();
            int baseAlpha = base >> 24 & 0xFF;
            color =
                    ColorUtil.applyOpacity(
                            base, MathHelper.clamp((int) (baseAlpha * alpha), 0, 255));
        }

        if (espColorOnHit.get() && target != null && target.hurtTime > 0) {
            float hurtPC = (float) Math.sin(target.hurtTime * (Math.PI / 10));
            if (hurtPC > 0.0F) {
                int hit = espHitColor.get();
                int hitA = MathHelper.clamp((int) ((hit >> 24 & 0xFF) * alpha), 0, 255);
                hit = ColorUtil.applyOpacity(hit, hitA);
                int ca = color >> 24 & 0xFF;
                int cr = color >> 16 & 0xFF;
                int cg = color >> 8 & 0xFF;
                int cb = color & 0xFF;
                int ha = hit >> 24 & 0xFF;
                int hr = hit >> 16 & 0xFF;
                int hg = hit >> 8 & 0xFF;
                int hb = hit & 0xFF;
                color =
                        ColorUtil.getColor(
                                MathHelper.clamp((int) (cr + (hr - cr) * hurtPC), 0, 255),
                                MathHelper.clamp((int) (cg + (hg - cg) * hurtPC), 0, 255),
                                MathHelper.clamp((int) (cb + (hb - cb) * hurtPC), 0, 255),
                                MathHelper.clamp((int) (ca + (ha - ca) * hurtPC), 0, 255));
            }
        }

        return color;
    }

    public BooleanSetting getOnlycrit() {
        return this.onlycrit;
    }

    public AttackAura() {
        NightixNeuroLifecycle.initialize();
        addSettings(componentMode, rotationConstructorSetting, snapModeSetting, fovSetting,
                targets, sortMode, correctionType, attackRange, rotateDistance,
                donTAttackWhileEatingSetting, throughWallsSetting, gorilaSetting,
                onlycrit, onlySpaceCritical, swapToMaxDamageSetting, shielbreaker);
    }

    public static LivingEntity getTarget() {
        return target;
    }

    @Override
    public void onEnable() {
        foodAttackGuard.reset();
        foodGuardPlayer = null;
        nightixRotation.reset();
        CombatAttackCooldown.reset();
        super.onEnable();
    }

    @Override
    public void onDisable() {
        foodAttackGuard.reset();
        foodGuardPlayer = null;
        nightixOffhand.reset(mc.player);
        nightixRotation.reset();
        CombatAttackCooldown.reset();
        target = null;
        URotations.currentTask = URotations.RotationTask.RESET;
        URotations.currentYawReturnSpeed = 90;
        URotations.currentPitchReturnSpeed = 45;
        URotations.currentTimeout = 3;
        super.onDisable();
    }

    @EventInit
    public void onEvent(ClientTickEvent e) {
        if (!enable || mc.player == null || mc.world == null) return;
        foodBlocksAttack();
        nightixOffhand.方培(mc.player);
        CombatAttackCooldown.update(mc.player);
    }

    @EventInit
    public void onInput(EventInput eventInput) {
        if (this.enable && target != null && mc.player != null) {
            if (!MoveComponent.stop
                    && MoveComponent.stopTicks <= 0
                    && !MovementManager.getInstance().isMovementLocked()) {
                boolean rotateActive = target != null;
                boolean anyBlockBetween =
                        this.attackThroughWalls.get()
                                && target != null
                                && this.isAnyBlockBetween(target);
                if (this.correctionType.is("Free") && rotateActive) {
                    float freeYaw = FreeLookUtil.active ? FreeLookUtil.freeYaw : mc.player.getYaw();
                    MoveUtil.fixMovement(eventInput, freeYaw);
                }

                if (this.correctionType.is("Target")
                        && rotateActive
                        && target != null
                        && !anyBlockBetween) {
                    MoveUtil.moveToPosition(
                            eventInput, this.getTargetApproachPoint(0.0), mc.player.getYaw());
                }
            } else {
                eventInput.setForward(0.0F);
                eventInput.setStrafe(0.0F);
                eventInput.setJump(false);
                eventInput.setSprint(false);
            }
        }
    }

    private Vec3d getTargetApproachPoint(double stopOffset) {
        if (target != null && mc.player != null) {
            double dx = mc.player.getX() - target.getX();
            double dz = mc.player.getZ() - target.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 0.001) {
                return new Vec3d(target.getX(), target.getY(), target.getZ());
            } else {
                dx /= len;
                dz /= len;
                double edgeOffset = target.getWidth() * 0.5 + stopOffset;
                return new Vec3d(
                        target.getX() + dx * edgeOffset,
                        target.getY(),
                        target.getZ() + dz * edgeOffset);
            }
        } else {
            return mc.player != null
                    ? new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ())
                    : Vec3d.ZERO;
        }
    }

    @EventInit
    public void onEvent(EventUpdate e) {
        if (!enable || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!mc.player.isAlive()) { setState(false); return; }
        if (target == null || !isValidTarget(target)) target = findTarget();
        if (target == null) { nightixRotation.reset(); nightixOffhand.reset(mc.player); return; }
        BackTrack backtrack = Diadlo.get.manager.get(BackTrack.class);
        if (backtrack != null && backtrack.enable) backtrack.onAuraTarget(target);
        updateRotation();
        updateAttack();
    }

    private void updateRotation() {
        if (target != null && mc.player != null)
            nightixRotation.aim(this, mc.player, target, canAttack());
    }

    @EventInit
    public void onStraxRender(diadlo.event.render.EventRender3D event) {
        if (enable && target != null && mc.player != null && componentMode.is("SpookyNEWAC")) {
            nightixRotation.renderStrax(target, event.getTickDelta());
        }
    }

    private Vec3d getAttackPoint(LivingEntity target) {
        if (target != null && mc.player != null) {
            Box box = AuraUtil.getEffectiveBox(target);
            Vec3d center = box.getCenter();
            if (this.componentMode.is("Neuro")) {
                return new Vec3d(center.x, box.minY + box.getLengthY() * 0.6, center.z);
            } else if (this.componentMode.is("Shard")) {
                return UShardRotation.getKneePoint(
                        target, this.shardPitchHeight.get().floatValue());
            } else {
                Vec3d eyePos = mc.player.getEyePos();
                float range =
                        (float) this.attackDistance() + this.rotateDistance.get().floatValue();
                boolean ignoreWalls = this.attackThroughWalls.get();
                List<Vec3d> candidates = new ArrayList<>();
                double halfX = box.getLengthX() * 0.5;
                double halfZ = box.getLengthZ() * 0.5;
                double heightY = box.getLengthY();

                for (double[] preset : SPOOKY_PRESET) {
                    Vec3d p =
                            new Vec3d(
                                    center.x + halfX * preset[0],
                                    box.minY + heightY * preset[1],
                                    center.z + halfZ * preset[2]);
                    if (this.isValidPoint(p, range, ignoreWalls)) {
                        candidates.add(p);
                    }
                }

                Vec3d defaultPoint = new Vec3d(center.x, box.minY + heightY * 0.5, center.z);
                if (candidates.isEmpty()) {
                    return defaultPoint;
                } else {
                    float currentYaw = mc.player.getYaw();
                    float currentPitch = mc.player.getPitch();
                    return candidates.stream()
                            .min(
                                    Comparator.comparingDouble(
                                            px -> {
                                                Vec3d dir = px.subtract(eyePos);
                                                float yaw =
                                                        (float)
                                                                Math.toDegrees(
                                                                        Math.atan2(-dir.x, dir.z));
                                                float pitch =
                                                        (float)
                                                                Math.toDegrees(
                                                                        -Math.atan2(
                                                                                dir.y,
                                                                                Math.hypot(
                                                                                        dir.x,
                                                                                        dir.z)));
                                                float dy = MathHelper.wrapDegrees(yaw - currentYaw);
                                                float dp = pitch - currentPitch;
                                                return Math.hypot(dy, dp);
                                            }))
                            .orElse(defaultPoint);
                }
            }
        } else {
            return null;
        }
    }

    private boolean isValidPoint(Vec3d point, float range, boolean ignoreWalls) {
        if (mc.player != null && mc.world != null) {
            Vec3d eyePos = mc.player.getEyePos();
            if (eyePos.distanceTo(point) > range) {
                return false;
            } else {
                return !ignoreWalls
                        ? mc.world
                                        .raycast(
                                                new RaycastContext(
                                                        eyePos,
                                                        point,
                                                        ShapeType.COLLIDER,
                                                        FluidHandling.NONE,
                                                        mc.player))
                                        .getType()
                                == Type.MISS
                        : true;
            }
        } else {
            return false;
        }
    }

    private void updateAttack() {
        if (!canAttack() || !rayTrace() || mc.player == null || mc.interactionManager == null) return;
        if (nightixRotation.straxBlocksAttack(target, attackRange.get().floatValue())) return;
        if (!nightixOffhand.方埾(this, mc.player)) return;
        if (target instanceof PlayerEntity player && shielbreaker.get() && player.isBlocking()) {
            breakShieldPlayer(player);
            return;
        }
        nightixOffhand.方埸(this, mc.player);
        ItemStack weapon = mc.player.getMainHandStack();
        boolean sprint = mc.player.isSprinting();
        if (sprint) {
            mc.player.setSprinting(false);
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
        }
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        CombatAttackCooldown.onAttack(mc.player, weapon, componentMode.is("SpookyTime"));
        AuraWallChecks.updateObstructionCooldown(this, mc.player, target);
        nightixRotation.onAttack();
        nightixOffhand.方埶(mc.player);
    }

    private void attackWithMaceSwap(Entity entity, int maceSlot) {
        if (mc.player != null && mc.interactionManager != null) {
            int currentSlot = mc.player.getInventory().getSelectedSlot();
            MaceHelper maceHelper =
                    Diadlo.get != null && Diadlo.get.manager != null
                            ? Diadlo.get.manager.get(MaceHelper.class)
                            : null;
            boolean isPacketMode = maceHelper != null && maceHelper.mode.is("Пакетный");
            if (maceSlot == currentSlot) {
                this.attackEntity(entity, true);
            } else if (!isPacketMode) {
                if (maceSlot >= 0 && maceSlot < 9) {
                    MaceHelper.adoptSwap(currentSlot, -1);
                    mc.player.getInventory().setSelectedSlot(maceSlot);
                    if (mc.getNetworkHandler() != null) {
                        mc.getNetworkHandler()
                                .sendPacket(new UpdateSelectedSlotC2SPacket(maceSlot));
                    }

                    this.attackEntity(entity, true);
                } else if (maceSlot >= 9 && maceSlot < 36
                        && mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
                    MaceHelper.adoptSwap(currentSlot, maceSlot);
                    mc.interactionManager.clickSlot(
                            mc.player.playerScreenHandler.syncId,
                            maceSlot, currentSlot, SlotActionType.SWAP, mc.player);
                    this.attackEntity(entity, true);
                }
            } else if (maceSlot >= 0 && maceSlot < 9) {
                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(maceSlot));
                }

                this.attackEntity(entity, true);
                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(currentSlot));
                }
            } else if (maceSlot >= 9 && maceSlot < 36) {
                int tempHotbarSlot = -1;

                for (int i = 0; i < 9; i++) {
                    if (i != currentSlot && mc.player.getInventory().getStack(i).isEmpty()) {
                        tempHotbarSlot = i;
                        break;
                    }
                }

                if (tempHotbarSlot == -1) {
                    tempHotbarSlot = currentSlot == 8 ? 0 : currentSlot + 1;
                }

                mc.interactionManager.clickSlot(
                        0, maceSlot, tempHotbarSlot, SlotActionType.SWAP, mc.player);
                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler()
                            .sendPacket(new UpdateSelectedSlotC2SPacket(tempHotbarSlot));
                }

                this.attackEntity(entity, true);
                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(currentSlot));
                }

                mc.interactionManager.clickSlot(
                        0, maceSlot, tempHotbarSlot, SlotActionType.SWAP, mc.player);
                if (mc.player.networkHandler != null) {
                    mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(0));
                }
            }

            MaceHelper.releaseStopMovement();
        }
    }

    public static boolean isMace(ItemStack stack) {
        return MaceHelper.isMace(stack);
    }

    public static int findMaceSlot() {
        if (mc.player == null) {
            return -1;
        } else if (isMace(mc.player.getMainHandStack())) {
            return mc.player.getInventory().getSelectedSlot();
        } else {
            for (int i = 0; i < 9; i++) {
                if (isMace(mc.player.getInventory().getStack(i))) {
                    return i;
                }
            }

            return -1;
        }
    }

    private void attackEntity(Entity entity) {
        this.attackEntity(entity, false);
    }

    private void attackEntity(Entity entity, boolean maceHit) {
        this.attackEntity(entity, maceHit, true);
    }

    private void attackEntity(Entity entity, boolean maceHit, boolean allowSwapOnHit) {
        if (mc.interactionManager != null && mc.player != null) {
            AirStuck criticals = AirStuck.getInstance();
            Runnable attackAction = () -> {
                mc.interactionManager.attackEntity(mc.player, entity);
                mc.player.swingHand(Hand.MAIN_HAND);
            };
            if (maceHit || criticals == null || !criticals.runPacketCritical(attackAction)) {
                attackAction.run();
            }
            if (maceHit) {
                MaceHelper.onMaceAttack();
            }

            this.deltaAttackTicks = 0;
            this.deltaAttackPending = 1.0F;
            this.deltaHitJitter = (float) (8.0 + Math.random() * 2.0);
            this.deltaHitCount++;
        }
    }

    private void sendSwapPacket(ScreenHandler handler, PlayerInput input, int slotId) {
        if (mc.player != null
                && mc.getNetworkHandler() != null
                && mc.getNetworkHandler().getConnection() != null) {
            mc.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(PlayerInput.DEFAULT));
            mc.getNetworkHandler()
                    .getConnection()
                    .send(
                            new ClickSlotC2SPacket(
                                    handler.syncId,
                                    handler.getRevision(),
                                    (short) 0,
                                    (byte) 0,
                                    SlotActionType.PICKUP,
                                    Int2ObjectMaps.emptyMap(),
                                    ItemStackHash.EMPTY),
                            null);
            mc.getNetworkHandler()
                    .getConnection()
                    .send(
                            new ClickSlotC2SPacket(
                                    handler.syncId,
                                    handler.getRevision(),
                                    (short) slotId,
                                    (byte) 40,
                                    SlotActionType.SWAP,
                                    Int2ObjectMaps.emptyMap(),
                                    ItemStackHash.EMPTY),
                            null);
            mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(0));
            mc.getNetworkHandler().sendPacket(new PlayerInputC2SPacket(input));
        }
    }

    public static double getItemAttackDamage(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            AttributeModifiersComponent component =
                    (AttributeModifiersComponent) stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            if (component == null) {
                return 0.0;
            } else {
                double damage = 0.0;

                for (Entry entry : component.modifiers()) {
                    if (entry.attribute().matches(EntityAttributes.ATTACK_DAMAGE)) {
                        damage += entry.modifier().value();
                    }
                }

                return damage;
            }
        } else {
            return 0.0;
        }
    }

    public static List<Slot> getPlayerInventorySlots() {
        if (mc.player != null && mc.player.currentScreenHandler != null) {
            ScreenHandler handler = mc.player.currentScreenHandler;
            int size = handler.slots.size();
            if (size < 37) {
                return List.of();
            } else {
                List<Slot> slots = new ArrayList<>();

                for (int i = size - 37; i < size; i++) {
                    slots.add(handler.getSlot(i));
                }

                return slots;
            }
        } else {
            return List.of();
        }
    }

    public static Slot findBestDamageSlot() {
        return mc.player != null && mc.player.currentScreenHandler != null
                ? getPlayerInventorySlots().stream()
                        .filter(
                                slot ->
                                        slot.getStack().isOf(Items.PLAYER_HEAD)
                                                || slot.getStack().isOf(Items.TOTEM_OF_UNDYING))
                        .filter(slot -> getItemAttackDamage(slot.getStack()) > 0.0)
                        .max(
                                Comparator.comparingDouble(
                                        slot -> getItemAttackDamage(slot.getStack())))
                        .orElse(null)
                : null;
    }

    private void breakShieldPlayer(PlayerEntity entity) {
        if (entity.isUsingItem() && entity.getActiveItem().getItem() instanceof ShieldItem) {
            int axeSlot = -1;

            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                    axeSlot = i;
                    break;
                }
            }

            if (axeSlot != -1 && mc.getNetworkHandler() != null) {
                int currentSlot = mc.player.getInventory().getSelectedSlot();
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(axeSlot));
                this.attackEntity(entity, false, false);
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(currentSlot));
            }
        }
    }

    private boolean checkReturn() {
        if (mc.player == null) {
            return false;
        } else {
            ItemStack activeItem = mc.player.getActiveItem();
            boolean isConsuming =
                    mc.player.isUsingItem()
                            && (activeItem
                                            .getItem()
                                            .getComponents()
                                            .contains(DataComponentTypes.FOOD)
                                    || activeItem
                                            .getItem()
                                            .getComponents()
                                            .contains(DataComponentTypes.POTION_CONTENTS)
                                    || activeItem.getItem() instanceof PotionItem
                                    || activeItem.isOf(Items.EXPERIENCE_BOTTLE)
                                    || activeItem.isOf(Items.POTION)
                                    || activeItem.isOf(Items.SPLASH_POTION)
                                    || activeItem.isOf(Items.LINGERING_POTION)
                                    || activeItem.isOf(Items.MILK_BUCKET)
                                    || activeItem.isOf(Items.HONEY_BOTTLE));
            boolean isWeapon =
                    mc.player.getMainHandStack().isIn(ItemTags.AXES)
                            || mc.player.getMainHandStack().isIn(ItemTags.SWORDS)
                            || isMace(mc.player.getMainHandStack());
            return isConsuming && this.checks.get("Не бить когда ешь")
                    || !isWeapon && this.checks.get("Бить только с оружием");
        }
    }

    private boolean foodBlocksAttack() {
        if (foodGuardPlayer != mc.player) {
            foodAttackGuard.reset();
            foodGuardPlayer = mc.player;
        }
        if (mc.player == null) return false;
        boolean holdingFood = mc.player.getMainHandStack().contains(DataComponentTypes.FOOD);
        return foodAttackGuard.blocked(donTAttackWhileEatingSetting.get(), holdingFood, System.nanoTime());
    }

    @Override public void load(com.google.gson.JsonObject object) {
        if (object != null && object.has("Settings") && object.get("Settings").isJsonObject()) {
            object = object.deepCopy();
            var settings = object.getAsJsonObject("Settings");
            if (!settings.has("Wall") && settings.has("gorila")) settings.add("Wall", settings.get("gorila"));
            if (!settings.has("Не бить с едой в основной руке") && settings.has("Don't attack while eating"))
                settings.add("Не бить с едой в основной руке", settings.get("Don't attack while eating"));
        }
        super.load(object);
    }

    public boolean canAttack() {
        if (foodBlocksAttack()) return false;
        if (mc.player == null || mc.world == null || mc.interactionManager == null || target == null || !target.isAlive()) return false;
        if (!CombatItemUseRules.canAttackWhileUsing(this, mc.player)) return false;
        ItemStack held = mc.player.getMainHandStack();
        if (!CombatAttackCooldown.ready(mc.player, held, 0, componentMode.is("SpookyTime"))) return false;
        if (!criticalReady()) return false;
        MaceHelper helper = Diadlo.get == null || Diadlo.get.manager == null ? null : Diadlo.get.manager.get(MaceHelper.class);
        if (helper != null && !helper.readyForMaceHit(target, attackRange.get())) return false;
        return getTargetStrictDistance(target) <= attackRange.get()
                && AuraWallChecks.canAttack(this, mc.player, target);
    }

    private boolean criticalReady() {
        if (!onlycrit.get()) return true;
        if (diadlo.module.impl.movement.AirStuck.isActive()) return true;
        boolean cannotCrit = mc.player.isTouchingWater() || mc.player.isInLava()
                || mc.player.isClimbing() || mc.player.hasVehicle() || mc.player.isGliding()
                || mc.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.BLINDNESS);
        boolean jumping = mc.options.jumpKey.isPressed() || mc.player.input.playerInput.jump();
        if (onlySpaceCritical.get() && (cannotCrit || (mc.player.isOnGround() && !jumping))) return true;
        return !cannotCrit && !mc.player.isOnGround() && mc.player.fallDistance > 0
                && mc.player.getVelocity().y < 0;
    }

    public static double getDistanceToGround(Entity entity) {
        return MaceHelper.getDistanceToGround(entity);
    }

    private LivingEntity findTarget() {
        if (mc.world == null || mc.player == null) return null;
        Vec3d eye = mc.player.getEyePos();
        ArrayList<LivingEntity> candidates = new ArrayList<>();
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || !isValidTarget(living)) continue;
            candidates.add(living);
        }
        Comparator<LivingEntity> angle = Comparator.comparingDouble(e -> {
            Vec3d d = e.getEyePos().subtract(eye);
            float yaw = (float)Math.toDegrees(Math.atan2(d.z, d.x)) - 90F;
            float pitch = (float)-Math.toDegrees(Math.atan2(d.y, d.horizontalLength()));
            return Math.hypot(MathHelper.wrapDegrees(yaw - AuraRotationController.recordingYaw(mc.player)),
                    pitch - AuraRotationController.recordingPitch(mc.player));
        });
        Comparator<LivingEntity> distance = Comparator.comparingDouble(this::getTargetStrictDistance);
        Comparator<LivingEntity> health = Comparator.comparingDouble(e -> e.getHealth() + e.getAbsorptionAmount());
        Comparator<LivingEntity> comparator = switch (sortMode.get()) {
            case "Адаптивный" -> Comparator.<LivingEntity>comparingInt(e -> -e.getArmor()).thenComparing(angle).thenComparing(distance).thenComparing(health);
            case "Дистанция" -> distance.thenComparing(health);
            case "Здоровье" -> health.thenComparing(distance);
            default -> angle.thenComparing(distance).thenComparing(health).thenComparingInt(e -> -e.getArmor());
        };
        return candidates.stream().min(comparator.thenComparingInt(Entity::getId)).orElse(null);
    }

    public double getEntityArmor(PlayerEntity playerTarget) {
        return playerTarget.getArmor();
    }

    public double getEntityHealth(Entity ent) {
        if (ent instanceof PlayerEntity player) {
            double armorValue = this.getEntityArmor(player) / 20.0;
            return (player.getHealth() + player.getAbsorptionAmount()) * armorValue;
        } else {
            return ent instanceof LivingEntity living ? living.getHealth() : 0.0;
        }
    }

    public double attackDistance() {
        return attackRange.get();
    }

    public double getTargetStrictDistance(LivingEntity entity) {
        if (entity == null || mc.player == null) return Double.MAX_VALUE;
        Vec3d eye = mc.player.getEyePos();
        return eye.distanceTo(AuraRotationController.aimPoint(eye, AuraRotationController.effectiveBox(entity)));
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (mc.player == null || mc.world == null || entity == mc.player || !entity.isAlive() || entity.isRemoved()
                || entity.isSpectator() || !entity.isAttackable() || entity.getEntityWorld() != mc.world) return false;
        if (entity.isInvisible() && !targets.get("Невидимые")) return false;
        if (getTargetStrictDistance(entity) > attackRange.get() + rotateDistance.get()) return false;
        if (!AuraWallChecks.canAttack(this, mc.player, entity)) return false;
        if (componentMode.is("Snap") && snapModeSetting.is("Fov")) {
            Vec3d eye = mc.player.getEyePos();
            float viewYaw = AuraRotationController.recordingYaw(mc.player), viewPitch = AuraRotationController.recordingPitch(mc.player);
            Vec3d delta = AuraRotationController.方堟(eye, AuraRotationController.effectiveBox(entity), viewYaw, viewPitch).subtract(eye);
            double dyaw = MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(delta.z, delta.x))-90-viewYaw);
            double dpitch = -Math.toDegrees(Math.atan2(delta.y,delta.horizontalLength()))-viewPitch;
            if (Math.hypot(dyaw,dpitch)>fovSetting.get()/2) return false;
        }
        if (entity instanceof MannequinEntity) return targets.get("NPC");
        if (entity instanceof PlayerEntity player) {
            if (Diadlo.get.friendManager != null && Diadlo.get.friendManager.isFriend(player.getName().getString())) return false;
            if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(player.getUuid()) == null) return targets.get("NPC");
            return player.getArmor() > 0 ? targets.get("Игроки") : targets.get("Голые");
        }
        if (entity instanceof MerchantEntity) return targets.get("Жители");
        if (entity instanceof AnimalEntity || entity instanceof WaterCreatureEntity || entity instanceof AmbientEntity) return targets.get("Животные");
        return entity instanceof MobEntity && targets.get("Мобы");
    }

    private void reset() {
        if (target != null || URotations.isRotating()) {
            URotations.targetRotation = null;
        }

        target = null;
        this.canCrit = false;
        this.rayTraceDisabledTime = -1L;
        this.deltaAttackTicks = 0;
        this.deltaAttackPending = 0.0F;
        this.deltaHitJitter = 0.0F;
        this.deltaResetTimer = 2.0F;
        USpookytime.reset();
        UFunTimeRotations.reset();
        NeuroRotation.reset();
        MaceHelper.releaseStopMovement();
    }

    private boolean rayTrace() {
        if (target == null || mc.player == null) return false;
        Vec3d eye = mc.player.getEyePos();
        Vec3d end = eye.add(Vec3d.fromPolar(nightixRotation.pitch(), nightixRotation.yaw()).multiply(attackRange.get()));
        Box bounds = AuraRotationController.effectiveBox(target).expand(target.getTargetingMargin());
        Vec3d hit = bounds.contains(eye) ? eye : bounds.raycast(eye, end).orElse(null);
        return hit != null && AuraWallChecks.canTrace(this, mc.player, eye, hit);
    }

    private boolean rayTraceBox(float yaw, float pitch, double distance, Box box) {
        if (mc.player != null && box != null) {
            Vec3d eyeVec = mc.player.getEyePos();
            Vec3d lookVec = RayTraceUtil.getVectorForRotation(pitch, yaw);
            Vec3d extendedVec = eyeVec.add(lookVec.multiply(distance));
            return box.contains(eyeVec) || box.raycast(eyeVec, extendedVec).isPresent();
        } else {
            return false;
        }
    }

    private boolean isAnyBlockBetween(Entity targetEntity) {
        if (wallMode.is("Выключено") || mc.world == null || mc.player == null || targetEntity == null) return false;
        return obstructed(targetEntity.getEyePos()) && obstructed(targetEntity.getBoundingBox().getCenter());
    }
    private boolean obstructed(Vec3d end) {
        Vec3d start = mc.player.getEyePos();
        if (wallMode.is("Неполные")) return mc.world.raycast(new RaycastContext(start, end,
                ShapeType.COLLIDER, FluidHandling.NONE, mc.player)).getType() == Type.BLOCK;
        int samples = Math.max(1, (int) Math.ceil(start.distanceTo(end) * 16));
        for (int i = 1; i < samples; i++) {
            var pos = net.minecraft.util.math.BlockPos.ofFloored(start.lerp(end, (double) i / samples));
            if (mc.world.getBlockState(pos).isFullCube(mc.world, pos)) return true;
        }
        return false;
    }
}
