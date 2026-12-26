package diadlo.engine.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import platform.inject.invokers.MinecraftClientInvoker;

import diadlo.engine.core.Category;
import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.core.Module;
import diadlo.engine.core.ModuleRegister;
import diadlo.engine.event.InputEvent;
import diadlo.engine.event.TickEvent;
import diadlo.engine.event.WillLandEvent;
import diadlo.engine.setting.BooleanSetting;
import diadlo.engine.setting.ModeSetting;
import diadlo.engine.setting.MultiModeSetting;
import diadlo.engine.util.CounterUtil;
import diadlo.engine.util.InventoryUtil;
import diadlo.engine.util.Look;
import diadlo.engine.util.MathUtil;
import diadlo.engine.util.MoveUtil;
import diadlo.ui.clickgui.GuiClient;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@ModuleRegister(
        a = "Trigger Bot",
        b = "Автоматически наносит удар при наведении прицела на цель",
        c = Category.Combat)
public class TriggerBot extends Module {
    private int l;
    boolean c;
    public int d;
    private int m;
    private float n;
    private LivingEntity o;
    private final MultiModeSetting f =
            new MultiModeSetting(
                    "Цели для атаки",
                    new BooleanSetting("Игроки", true),
                    new BooleanSetting("Животные", false),
                    new BooleanSetting("Мобы", false),
                    new BooleanSetting("Друзья", true));
    private final MultiModeSetting g =
            new MultiModeSetting(
                    "Дополнительно",
                    new BooleanSetting("Только критические удары", true),
                    new BooleanSetting("Адаптивные удары", true),
                    new BooleanSetting("Случайные промахи", true));
    private final MultiModeSetting h =
            new MultiModeSetting(
                    "Не бить когда",
                    new BooleanSetting("Используется предмет", true),
                    new BooleanSetting("Открыт контейнер", true),
                    new BooleanSetting("Враг за стеной", false));
    private final ModeSetting i = new ModeSetting("Сброс спринта", "Легитный", "Легитный", "Рейдж");
    private final ModeSetting j =
            new ModeSetting("Выбор таргета", "Свободный", "Свободный", "Фиксирующий");
    BooleanSetting b = new BooleanSetting("Преследование цели", false);
    private final CounterUtil k = new CounterUtil();
    boolean e = false;

    public int r() {
        return this.d;
    }

    public LivingEntity s() {
        return this.o;
    }

    public TriggerBot() {
        this.a(this.f, this.g, this.h, this.i, this.j, this.b);
    }

    @Override
    public void c() {
        super.c();
        this.o = null;
        this.l = 0;
        this.d = 0;
        this.k.b();
    }

    @EventTarget
    public void a(InputEvent e) {
        if (this.b.c() && this.o != null) {
            MoveUtil.a(e, this.n, 3);
        }

        if (this.o != null) {
            Vec3d targetPosition = AuraUtil.a(Interface.aM_.player.getEyePos(), this.o, 3.0, true);
            this.n =
                    targetPosition == Vec3d.ZERO
                            ? Look.b()
                            : (float)
                                    MathHelper.wrapDegrees(
                                            Math.toDegrees(
                                                            Math.atan2(
                                                                    targetPosition.z,
                                                                    targetPosition.x))
                                                    - 90.0);
        }

        if (this.i.l("Легитный") && this.l > 0) {
            e.a(0.0F);
            e.b(0.0F);
            this.l--;
        }
    }

    @EventTarget
    public void a(TickEvent event) {
        this.t();
    }

    @EventTarget
    public void a(WillLandEvent e) {
        this.c = e.b() && !Interface.aM_.player.isOnGround();
    }

    private void t() {
        this.d++;
        this.v();
        if (this.o != null
                && this.g.a("Случайные промахи").c()
                && this.d >= 2
                && this.m >= 30
                && (Math.random() > 0.5 && this.d >= 1 || this.d == 4)
                && (!this.e
                        || !AuraUtil.a(
                                Interface.aM_.player.getYaw(),
                                Interface.aM_.player.getPitch(),
                                3.0,
                                this.o,
                                false))) {
            ((MinecraftClientInvoker) Interface.aM_).invokeDoAttack();
            this.e = !this.e;
            this.m = (int) MathUtil.a(-10.0F, 10.0F);
        }

        if (this.o != null && AuraUtil.a(this.d, this.o, false)) {
            this.l = 1;
        }

        this.u();
    }

    private void u() {
        if (this.o != null
                && this.q()
                && AuraUtil.a(
                        Interface.aM_.player.getYaw(),
                        Interface.aM_.player.getPitch(),
                        3.0,
                        this.o,
                        !this.h.a("Враг за стеной").c())
                && !this.w()) {
            Interface.aM_.interactionManager.attackEntity(Interface.aM_.player, this.o);
            Interface.aM_.player.swingHand(Hand.MAIN_HAND);
            if (Math.random() <= 0.89999974F) {
                this.m++;
            }

            this.d = 0;
        }
    }

    private void v() {
        if (!this.j.l("Фиксирующий")) {
            LivingEntity aimed = this.d(true);
            if (aimed != null) {
                this.o = aimed;
                this.k.b();
            } else if (this.o != null && this.k.a(1000L)) {
                this.o = null;
            }
        } else if (!this.a(this.o)
                || MaceUtil.a()
                        && !this.c
                        && !Interface.aM_
                                .player
                                .getItemCooldownManager()
                                .isCoolingDown(Items.MACE.getDefaultStack())) {
            this.o = this.d(false);
        }
    }

    private boolean a(LivingEntity entity) {
        return entity != null
                && entity.isAlive()
                && !entity.isSpectator()
                && entity != Interface.aM_.player
                && this.b(entity)
                && this.d(entity);
    }

    private boolean b(LivingEntity entity) {
        return Delta.h().d().t().G().m() && Interface.aM_.player.isGliding()
                ? true
                : AuraUtil.a(
                        (Entity) entity,
                        4.0
                                + Interface.aM_.player.getVelocity().length() * 3.0
                                + (InventoryUtil.b(Items.MACE) != -1
                                                && !(Interface.aM_.player.fallDistance <= 1.5)
                                        ? 1.5F
                                        : 0.0F));
    }

    private boolean c(LivingEntity entity) {
        return Stream.of(
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.FEET)
                .anyMatch(s -> !entity.getEquippedStack(s).isEmpty());
    }

    private boolean w() {
        if (!Interface.aM_.player.lastSprinting
                || Interface.aM_.player.isTouchingWater()
                || Interface.aM_.player.isInLava()
                || Interface.aM_.player.isSwimming()
                || Interface.aM_.player.isOnGround()) {
            return false;
        } else if (this.i.l("Рейдж")) {
            Interface.aM_.player.lastSprinting = false;
            Interface.aM_.player.setSprinting(false);
            Interface.aM_.player.networkHandler.sendPacket(
                    new ClientCommandC2SPacket(Interface.aM_.player, Mode.STOP_SPRINTING));
            this.l = 1;
            return false;
        } else {
            this.l = 1;
            return Interface.aM_.player.lastSprinting;
        }
    }

    public boolean q() {
        if (this.h.a("Используется предмет") != null
                && this.h.a("Используется предмет").c()
                && Interface.aM_.player.isUsingItem()
                && Interface.aM_.player.getItemUseTimeLeft() > 0
                && this.d >= 8) {
            this.d = 8;
            return false;
        } else if (this.h.a("Открыт контейнер") != null
                && this.h.a("Открыт контейнер").c()
                && Interface.aM_.currentScreen != null
                && !(Interface.aM_.currentScreen instanceof GuiClient)) {
            return false;
        } else if (!AuraUtil.a(this.o, 3.0)) {
            return false;
        } else {
            if (Interface.aM_.player.fallDistance > 1.5) {
                if (Interface.aM_
                        .player
                        .getItemCooldownManager()
                        .isCoolingDown(Interface.aM_.player.getMainHandStack())) {
                    return false;
                }
            } else if (MaceUtil.a()) {
                if (Interface.aM_
                                .player
                                .getItemCooldownManager()
                                .isCoolingDown(Interface.aM_.player.getMainHandStack())
                        || Interface.aM_.player.getAttackCooldownProgress(0.5F) < 0.9F) {
                    return false;
                }
            } else if (Interface.aM_.player.getAttackCooldownProgress(0.5F) < 0.9F || this.d < 10) {
                return false;
            }

            return AuraUtil.c()
                    || this.g.a("Адаптивные удары").c()
                            && Interface.aM_.player.isOnGround()
                            && !Interface.aM_.player.input.playerInput.jump()
                    || !AuraUtil.b();
        }
    }

    private LivingEntity d(boolean aimed) {
        if (!aimed) {
            return (this.h.a("Враг за стеной").c()
                            ? this.e(false).or(() -> this.e(true))
                            : this.e(true))
                    .orElse(null);
        } else {
            float yaw = Interface.aM_.player.getYaw();
            float pitch = Interface.aM_.player.getPitch();
            return this.x()
                    .filter(e -> AuraUtil.a(yaw, pitch, 3.0, e, !this.h.a("Враг за стеной").c()))
                    .min(Comparator.comparingDouble(v0 -> AuraUtil.a(v0)))
                    .orElse(null);
        }
    }

    private Optional<LivingEntity> e(boolean allowBehindWalls) {
        Vec3d eye = Interface.aM_.player.getEyePos();
        Comparator<? super LivingEntity> comparatorComparingDouble;
        if (MaceUtil.a()) {
            Vec3d landing = MaceUtil.a(Interface.aM_.player, Interface.aM_.world).orElse(null);
            Vec3d landingEye =
                    landing != null
                            ? landing.add(0.0, Interface.aM_.player.getStandingEyeHeight(), 0.0)
                            : null;
            comparatorComparingDouble =
                    Comparator.<LivingEntity, Boolean>comparing(
                                    e ->
                                            !AuraUtil.a(eye, e, 4.0)
                                                    && (landingEye == null
                                                            || !AuraUtil.a(landingEye, e, 4.0)))
                            .thenComparing(
                                    e2 -> Interface.aM_.player.fallDistance > 1.0 && !this.c(e2))
                            .thenComparingDouble(v0 -> AuraUtil.a(v0));
        } else {
            comparatorComparingDouble =
                    Comparator.comparingDouble(
                            e3 ->
                                    Math.acos(
                                            MathHelper.clamp(
                                                    Vec3d.fromPolar(
                                                                    Interface.aM_.player.getPitch(),
                                                                    Interface.aM_.player.getYaw())
                                                            .dotProduct(
                                                                    e3.getBoundingBox()
                                                                            .getCenter()
                                                                            .subtract(eye)
                                                                            .normalize()),
                                                    -1.0,
                                                    1.0)));
        }

        Stream<LivingEntity> stream = this.x();
        if (!allowBehindWalls) {
            stream = stream.filter(e4 -> AuraUtil.a(eye, e4, 4.0));
        }

        return stream.min(comparatorComparingDouble);
    }

    private Stream<LivingEntity> x() {
        return StreamSupport.<Entity>stream(Interface.aM_.world.getEntities().spliterator(), false)
                .filter(LivingEntity.class::isInstance)
                .map(LivingEntity.class::cast)
                .filter(this::a);
    }

    private boolean d(LivingEntity e) {
        if (!(e instanceof PlayerEntity p)) {
            if (e instanceof MobEntity) {
                return this.f.a("Мобы").c();
            } else {
                return e instanceof AnimalEntity ? this.f.a("Животные").c() : false;
            }
        } else {
            return this.f.a("Игроки").c()
                    && (this.f.a("Друзья").c() || !Delta.h().d().e().d(p.getName().getString()));
        }
    }
}
