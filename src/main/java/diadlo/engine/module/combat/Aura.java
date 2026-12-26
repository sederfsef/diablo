package diadlo.engine.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import diadlo.engine.core.Category;
import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.GlobalEvent;
import diadlo.engine.core.Interface;
import diadlo.engine.core.Module;
import diadlo.engine.core.ModuleRegister;
import diadlo.engine.event.InputEvent;
import diadlo.engine.event.WillLandEvent;
import diadlo.engine.handler.InventoryHandler;
import diadlo.engine.setting.BooleanSetting;
import diadlo.engine.setting.ModeSetting;
import diadlo.engine.setting.MultiModeSetting;
import diadlo.engine.setting.SliderSetting;
import diadlo.engine.util.InventoryUtil;
import diadlo.engine.util.Look;
import diadlo.engine.util.MathUtil;
import diadlo.engine.util.MoveUtil;
import diadlo.engine.util.Rotation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@ModuleRegister(a = "Aura", b = "Автоматически атакует цели рядом с вами", c = Category.Combat)
public class Aura extends Module {
    private LivingEntity t;
    boolean d;
    public final ModeSetting h =
            new ModeSetting("Выберите тип наведения", "ФанТайм", "ФанТайм", "ФанТайм ФОВ", "Легит");
    public final MultiModeSetting i =
            new MultiModeSetting(
                    "Цели для атаки",
                    new BooleanSetting("Без брони", true),
                    new BooleanSetting("Враждебные мобы", false),
                    new BooleanSetting("Животные", false),
                    new BooleanSetting("Друзья", false),
                    new BooleanSetting("Игроки", true));
    public final SliderSetting j = new SliderSetting("Дистанция атаки", 3.0F, 0.1F, 6.0F, 0.1F);
    public final SliderSetting k =
            new SliderSetting("Дополнительная дистанция", 0.5F, 0.1F, 3.0F, 0.1F);
    public final BooleanSetting l = new BooleanSetting("Только критические удары", true);
    public final BooleanSetting m =
            new BooleanSetting("Адаптивные удары", true).a(() -> this.l.c());
    public final MultiModeSetting n =
            new MultiModeSetting(
                    "Не бить когда",
                    new BooleanSetting("Используется предмет", true),
                    new BooleanSetting("Открыт контейнер", true),
                    new BooleanSetting("Враг за стеной", true));
    public final BooleanSetting o = new BooleanSetting("Пробитие щита", true);
    public final BooleanSetting p = new BooleanSetting("Умный спринт", false);
    public final ModeSetting q =
            new ModeSetting("Приоритет цели", "Прицел", "Прицел", "Дистанция", "ХП");
    public final ModeSetting r =
            new ModeSetting("Коррекция движения", "Фокус", "Фокус", "Свободно");
    public final ModeSetting s =
            new ModeSetting("Визуализация цели", "Сферы", "Сферы", "Круг", "Тест");
    public int b = 0;
    float[] c =
            new float[] {
                -1.0F, -1.0F, -1.0F, -1.0F, 0.0F, -1.0F, -1.0F, -1.0F, -1.0F, -1.0F, -1.0F, -1.0F
            };
    private final float[] u = new float[30];
    int[] e = new int[] {-1, -1};
    boolean f = false;

    public ModeSetting r() {
        return this.s;
    }

    public LivingEntity s() {
        return this.t;
    }

    public Aura() {
        this.a(
                this.j, this.k, this.h, this.r, this.s, this.q, this.i, this.n, this.l, this.m,
                this.o, this.p);
    }

    @Override
    public void b() {
        if (this.c[9] == -1.0F) {
            this.c[9] = (int) MathUtil.a(9.0F, 13.0F);
        }

        super.b();
        this.c[8] = 2.0F;
        this.c[10] = 0.0F;
        this.c[11] = 0.0F;
        Arrays.fill(this.u, Interface.aM_.player != null ? Interface.aM_.player.getPitch() : 0.0F);
        this.t = null;
    }

    @Override
    public void c() {
        super.c();
        this.c[10] = 0.0F;
        this.t = null;
    }

    @EventTarget
    public void a(InputEvent e) {
        if (this.t != null) {
            MoveUtil.a(e, !this.r.l("Фокус") ? Look.b() : this.c[1], 2);
        }

        if (this.c[0] > 0.0F
                && this.t != null
                && AuraUtil.a(this.t, (double) this.j.c().floatValue())) {
            e.a(0.0F);
            e.b(0.0F);
            float[] fArr = this.c;
            fArr[0]--;
        }
    }

    @EventTarget
    public void a(GlobalEvent e) {
        if (this.t == null
                || !this.b(this.t)
                || MaceUtil.a()
                        && !this.d
                        && Interface.aM_.player != null
                        && !Interface.aM_
                                .player
                                .getItemCooldownManager()
                                .isCoolingDown(Interface.aM_.player.getMainHandStack())) {
            LivingEntity prev = this.t;
            boolean fresh = prev == null || !this.b(prev);
            this.t =
                    fresh && this.n.a("Враг за стеной").c()
                            ? this.d(false).or(() -> this.d(true)).orElse(null)
                            : this.v().orElse(null);
            if (this.t != prev && this.t != null) {
                this.c[10] = 0.0F;
                this.c[11] = 0.0F;
                Arrays.fill(
                        this.u,
                        Interface.aM_.player != null ? Interface.aM_.player.getPitch() : 0.0F);
            }
        }

        this.t();
        if (this.t != null) {
            this.w();
            this.u();
        } else {
            this.c[8] = 1.0F;
        }
    }

    @EventTarget
    public void a(WillLandEvent e) {
        this.d = e.b() && Interface.aM_.player != null && !Interface.aM_.player.isOnGround();
    }

    private int a(int from, int to) {
        if (Interface.aM_.player == null) {
            return -1;
        } else {
            for (int i = from; i < to; i++) {
                if (Interface.aM_.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                    return i;
                }
            }

            return -1;
        }
    }

    private void t() {
        if (Interface.aM_.player != null
                && (!this.o.c() || this.t == null || !this.t.isBlocking())) {
            if (this.e[0] != -1) {
                Interface.aM_.player.getInventory().selectedSlot = this.e[0];
                this.e[0] = -1;
            }

            if (this.e[1] != -1 && Delta.h().d().v().a().a().isEmpty()) {
                InventoryHandler var10000 = Delta.h().d().v().a();
                int var10002 = this.e[1];
                var10000.a(Interface.aM_.player.getInventory().selectedSlot, var10002, 1);
                this.e[1] = -1;
            }
        }
    }

    private void u() {
        if (Interface.aM_.player != null
                && this.t != null
                && AuraUtil.a(
                        Interface.aM_.player.getYaw(),
                        Interface.aM_.player.getPitch(),
                        this.j.c().floatValue(),
                        this.t,
                        !this.n.a("Враг за стеной").c())) {
            if (this.o.c() && this.t.isBlocking()) {
                if (Interface.aM_.player.getMainHandStack().getItem() instanceof AxeItem) {
                    if (Interface.aM_.interactionManager != null) {
                        Interface.aM_.interactionManager.attackEntity(Interface.aM_.player, this.t);
                    }

                    Interface.aM_.player.swingHand(Hand.MAIN_HAND);
                    this.b = 0;
                    return;
                }

                int hotbar = this.a(0, 9);
                if (hotbar != -1) {
                    if (Interface.aM_.player.getInventory().selectedSlot != hotbar) {
                        if (this.e[0] == -1) {
                            this.e[0] = Interface.aM_.player.getInventory().selectedSlot;
                        }

                        Interface.aM_.player.getInventory().selectedSlot = hotbar;
                    }
                } else {
                    int inventory = this.a(9, 36);
                    if (inventory != -1 && this.e[1] == -1 && Delta.h().d().v().a().a().isEmpty()) {
                        this.e[1] = inventory;
                        Delta.h()
                                .d()
                                .v()
                                .a()
                                .a(inventory, Interface.aM_.player.getInventory().selectedSlot, 1);
                    }
                }
            }

            if (this.q()) {
                if (Interface.aM_.player.isSprinting()
                        && !Interface.aM_.player.isTouchingWater()
                        && !Interface.aM_.player.isInLava()
                        && !Interface.aM_.player.isSwimming()
                        && !Interface.aM_.player.isOnGround()) {
                    if (!this.p.c()) {
                        Interface.aM_.player.setSprinting(false);
                        if (Interface.aM_.player.networkHandler != null) {
                            Interface.aM_.player.networkHandler.sendPacket(
                                    new ClientCommandC2SPacket(
                                            Interface.aM_.player, Mode.STOP_SPRINTING));
                        }

                        this.c[0] = 1.0F;
                    } else {
                        this.c[0] = 1.0F;
                        if (Interface.aM_.player.isSprinting()) {
                            this.c[0] = 1.0F;
                            return;
                        }
                    }
                }

                if (Interface.aM_.interactionManager != null) {
                    this.c[3] = 0.0F;
                    Interface.aM_.interactionManager.attackEntity(Interface.aM_.player, this.t);
                    Interface.aM_.player.swingHand(Hand.MAIN_HAND);
                    this.b = 0;
                    this.c[5] = MathUtil.a(8.0F, 10.0F);
                    this.c[9] = (int) MathUtil.a(9.0F, 13.0F);
                    if (this.c[2] == -1.0F) {
                        this.c[4] = (int) MathUtil.a(30.0F, 35.0F);
                    }

                    float[] fArr = this.c;
                    fArr[2]++;
                }
            }
        }
    }

    public boolean q() {
        if (Interface.aM_.player == null || this.t == null) {
            return false;
        } else if (this.n.a("Используется предмет") != null
                && this.n.a("Используется предмет").c()
                && Interface.aM_.player.isUsingItem()
                && Interface.aM_.player.getItemUseTimeLeft() > 0
                && this.b >= 8) {
            this.b = 8;
            return false;
        } else if ((this.n.a("Открыт контейнер") == null
                        || !this.n.a("Открыт контейнер").c()
                        || Interface.aM_.currentScreen == null)
                && AuraUtil.a(this.t, (double) this.j.c().floatValue())) {
            return !Interface.aM_
                                    .player
                                    .getItemCooldownManager()
                                    .isCoolingDown(Interface.aM_.player.getMainHandStack())
                            && !(Interface.aM_.player.getAttackCooldownProgress(0.5F) < 0.9F)
                            && this.b >= 10
                    ? AuraUtil.c()
                            || this.m.c()
                                    && Interface.aM_.player.isOnGround()
                                    && !Interface.aM_.player.input.playerInput.jump()
                            || !AuraUtil.b()
                    : false;
        } else {
            return false;
        }
    }

    private boolean a(LivingEntity entity) {
        if (Interface.aM_.player == null) {
            return false;
        } else {
            return Delta.h().d().t().G().m() && Interface.aM_.player.isGliding()
                    ? true
                    : AuraUtil.a(
                            (Entity) entity,
                            this.j.c()
                                    + this.k.c()
                                    + Interface.aM_.player.getVelocity().length() * 3.0
                                    + (InventoryUtil.b(Items.MACE) != -1
                                                    && !(Interface.aM_.player.fallDistance <= 1.5)
                                            ? 1.5F
                                            : 0.0F));
        }
    }

    private Optional<LivingEntity> v() {
        return this.d(true);
    }

    private Optional<LivingEntity> d(boolean allowBehindWalls) {
        if (Interface.aM_.world != null && Interface.aM_.player != null) {
            Vec3d eye = Interface.aM_.player.getEyePos();
            double reach = this.j.c() + this.k.c();
            Comparator<LivingEntity> order;
            if (MaceUtil.a()) {
                Vec3d landing = MaceUtil.a(Interface.aM_.player, Interface.aM_.world).orElse(null);
                Vec3d landingEye =
                        landing != null
                                ? landing.add(0.0, Interface.aM_.player.getStandingEyeHeight(), 0.0)
                                : null;
                order =
                        Comparator.<LivingEntity, Boolean>comparing(
                                        e ->
                                                !AuraUtil.a(eye, e, reach)
                                                        && (landingEye == null
                                                                || !AuraUtil.a(
                                                                        landingEye, e, reach)))
                                .thenComparing(
                                        e2 ->
                                                Interface.aM_.player.fallDistance > 1.0
                                                        && !this.c(e2))
                                .thenComparingDouble(v0 -> AuraUtil.a(v0));
            } else {
                String var8 = this.q.c();

                order =
                        switch (var8) {
                            case "Дистанция" -> Comparator.comparingDouble(v0 -> AuraUtil.a(v0));
                            case "ХП" -> Comparator.comparingDouble(v0 -> v0.getHealth());
                            default ->
                                    Comparator.comparingDouble(
                                            e3 ->
                                                    Math.acos(
                                                            MathHelper.clamp(
                                                                    Vec3d.fromPolar(
                                                                                    Interface.aM_
                                                                                            .player
                                                                                            .getPitch(),
                                                                                    Interface.aM_
                                                                                            .player
                                                                                            .getYaw())
                                                                            .dotProduct(
                                                                                    e3.getBoundingBox()
                                                                                            .getCenter()
                                                                                            .subtract(
                                                                                                    eye)
                                                                                            .normalize()),
                                                                    -1.0,
                                                                    1.0)));
                        };
            }

            Stream<LivingEntity> stream2 =
                    StreamSupport.<Entity>stream(
                                    Interface.aM_.world.getEntities().spliterator(), false)
                            .filter(LivingEntity.class::isInstance)
                            .map(LivingEntity.class::cast)
                            .filter(e4 -> e4 != Interface.aM_.player && e4.isAlive())
                            .filter(this::a)
                            .filter(this::b);
            if (!allowBehindWalls) {
                stream2 = stream2.filter(e5 -> AuraUtil.a(eye, e5, reach));
            }

            return stream2.min(order);
        } else {
            return Optional.empty();
        }
    }

    private boolean b(LivingEntity entity) {
        if (entity == null || !entity.isAlive() || !this.a(entity)) {
            return false;
        } else if (entity instanceof PlayerEntity) {
            boolean isFriend = Delta.h().d().e().d(entity.getName().getString());
            boolean naked = !this.c(entity);
            if (!this.a("Игроки")) {
                return false;
            } else {
                return isFriend ? this.a("Друзья") : !naked || this.a("Без брони");
            }
        } else if (!(entity instanceof HostileEntity)
                && !(entity instanceof SlimeEntity)
                && !(entity instanceof EnderDragonEntity)) {
            return !(entity instanceof PassiveEntity)
                            && !(entity instanceof GolemEntity)
                            && !(entity instanceof AllayEntity)
                            && !(entity instanceof AmbientEntity)
                    ? false
                    : this.a("Животные");
        } else {
            return this.a("Враждебные мобы");
        }
    }

    private boolean a(String name) {
        BooleanSetting setting = this.i.a(name);
        return setting != null && setting.c();
    }

    private boolean c(LivingEntity entity) {
        for (EquipmentSlot s :
                new EquipmentSlot[] {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
                }) {
            if (!entity.getEquippedStack(s).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    private void w() {
        if (Interface.aM_.player != null && this.t != null) {
            Vec3d eye = Interface.aM_.player.getEyePos();
            LivingEntity target = this.t;
            double reach = this.j.c() + this.k.c();
            boolean allowBehindWalls =
                    this.h.c().contains("ФанТайм") || !this.n.a("Враг за стеной").c();
            Vec3d targetPosition = AuraUtil.a(eye, target, reach, allowBehindWalls);
            if (targetPosition.equals(Vec3d.ZERO)) {
                targetPosition = target.getBoundingBox().getCenter().subtract(eye);
            }

            float yawToTarget =
                    (float)
                            MathHelper.wrapDegrees(
                                    Math.toDegrees(Math.atan2(targetPosition.z, targetPosition.x))
                                            - 90.0);
            float pitchToTarget =
                    (float)
                            (-Math.toDegrees(
                                    Math.atan2(
                                            targetPosition.y,
                                            Math.hypot(targetPosition.x, targetPosition.z))));
            System.arraycopy(this.u, 0, this.u, 1, 29);
            this.u[0] = pitchToTarget;
            float targetHp = this.t.getHealth() + this.t.getAbsorptionAmount();
            if (this.t != null
                    && this.b >= 2
                    && (targetHp > 6.0F || this.c[2] > 43.0F)
                    && this.c[2] >= 33.0F) {
                if (Math.random() > 0.5) {
                    this.f = !this.f;
                }

                this.c[2] = (int) MathUtil.a(-10.0F, 10.0F);
            }

            boolean skip =
                    this.n.a("Используется предмет").c()
                                    && Interface.aM_.player.isUsingItem()
                                    && Interface.aM_.player.getItemUseTimeLeft() > 0
                                    && this.b >= 8
                            || this.n.a("Открыт контейнер") != null
                                    && this.n.a("Открыт контейнер").c()
                                    && Interface.aM_.currentScreen != null;
            if (this.c[3] <= 0.0F && this.q() || AuraUtil.a(this.b, this.t, skip)) {
                this.c[3] = 1.0F;
                if (!Interface.aM_.player.isTouchingWater()
                        && this.p.c()
                        && !Interface.aM_.player.isOnGround()) {
                    this.c[0] = 1.0F;
                }
            }

            if (Delta.h().d().t().F().m()
                    && this.q()
                    && AuraUtil.a(this.t, 3.0)
                    && Interface.aM_.player.isGliding()) {
                Delta.h().d().k().a(new Rotation(yawToTarget, pitchToTarget), 180.0F, 0, 3);
            }

            if (!this.h.c().contains("ФанТайм") && InventoryUtil.b(Items.MACE) != -1) {
                float t =
                        Interface.aM_.player.age
                                + Interface.aM_.getRenderTickCounter().getTickProgress(false);
                float smoothW =
                        (float)
                                        ((Math.sin(t * 0.31F) * 0.5
                                                        + Math.sin(t * 0.73F + 1.1F)
                                                                * 0.3000000314327426
                                                        + Math.sin(t * 1.7F + 2.6F)
                                                                * 0.2000000098386085)
                                                * 8.0)
                                / 8.0F;
                float finalYaw = AuraUtil.a(Interface.aM_.player.getYaw(), yawToTarget, 0.8F);
                float finalPitch = AuraUtil.a(Interface.aM_.player.getPitch(), pitchToTarget, 0.8F);
                Delta.h()
                        .d()
                        .k()
                        .a(new Rotation(finalYaw + smoothW, finalPitch + smoothW), 180.0F, 1, 2);
            }

            String var15 = this.h.c();
            switch (var15) {
                case "ФанТайм":
                case "ФанТайм ФОВ":
                    this.a(yawToTarget, pitchToTarget, targetPosition);
                    break;
                case "Легит":
                    this.b(yawToTarget, pitchToTarget, targetPosition);
            }

            float[] fArr = this.c;
            fArr[3]--;
            float[] fArr2 = this.c;
            fArr2[5]--;
            float[] fArr3 = this.c;
            fArr3[8]--;
            this.c[1] =
                    (float)
                            MathHelper.wrapDegrees(
                                    Math.toDegrees(
                                                    Math.atan2(
                                                            this.t.getZ()
                                                                    - Interface.aM_.player.getZ(),
                                                            this.t.getX()
                                                                    - Interface.aM_.player.getX()))
                                            - 90.0);
        }
    }

    private void a(float yawToTarget, float pitchToTarget, Vec3d vec3d) {
        float t =
                Interface.aM_.player.age
                        + Interface.aM_.getRenderTickCounter().getTickProgress(false);
        float smoothW =
                (float)
                        (Math.sin(t * 0.4000000008323731) * 3.0
                                + Math.sin(t * 0.9500002390239708 + 1.4000004888461306) * 2.0);
        float smoothH =
                (float)
                        (Math.cos(t * 0.5 + 0.7000001555309916) * 0.5
                                + Math.cos(t * 0.7800000620494261 + 3.10000031689524) * 1.5);
        float finalPitch =
                AuraUtil.a(
                        Interface.aM_.player.getPitch(),
                        this.u[MathHelper.clamp(10 - this.b, 0, 29)] + smoothH * 1.5F,
                        MathUtil.a(0.1F, 0.5F));
        float finalYaw =
                AuraUtil.a(
                        Interface.aM_.player.getYaw(),
                        yawToTarget + smoothW,
                        MathUtil.a(0.1F, 0.4F));
        if (this.c[3] >= 0.0F) {
            if (!AuraUtil.a(
                            Interface.aM_.player.getYaw(),
                            Interface.aM_.player.getPitch(),
                            this.j.c().floatValue(),
                            this.t,
                            true)
                    && this.c[8] <= 0.0F) {
                finalYaw = yawToTarget;
            }

            if (!AuraUtil.a(yawToTarget, finalPitch, this.j.c().floatValue(), this.t, true)
                    && this.c[8] <= 0.0F) {
                finalPitch = pitchToTarget;
            }

            if (!AuraUtil.a(
                            Interface.aM_.player.getYaw() + smoothW,
                            Interface.aM_.player.getYaw() + smoothH,
                            this.j.c().floatValue(),
                            this.t,
                            true)
                    && AuraUtil.a(
                            Interface.aM_.player.getYaw(),
                            Interface.aM_.player.getPitch(),
                            this.j.c().floatValue(),
                            this.t,
                            true)) {
                smoothW = MathHelper.clamp(smoothW, -0.05F, 0.05F);
                smoothH = MathHelper.clamp(smoothH, -0.05F, 0.05F);
            }
        }

        if (this.b <= 4 && this.c[2] % 2.0F == 0.0F) {
            finalYaw = Interface.aM_.player.getYaw();
        }

        Delta.h().d().k().a(new Rotation(finalYaw + smoothW, finalPitch + smoothH), 220.0F, 1, 1);
    }

    private void b(float defaultYaw, float defaultPitch, Vec3d vec3d) {
        if (this.t != null && Interface.aM_.player != null && Interface.aM_.world != null) {
            Vec3d eye = Interface.aM_.player.getEyePos();
            double reach = this.j.c() + this.k.c();
            boolean allowBehindWalls = !this.n.a("Враг за стеной").c();
            Box bb = this.t.getBoundingBox();
            float curYaw = Interface.aM_.player.getYaw();
            float curPitch = Interface.aM_.player.getPitch();
            Vec3d targetPt = null;
            if (AuraUtil.a(curYaw, curPitch, reach, this.t, allowBehindWalls)) {
                float yawRad = -curYaw * (float) (Math.PI / 180.0) - (float) Math.PI;
                float pitchRad = -curPitch * (float) (Math.PI / 180.0);
                float cosY = (float) Math.cos(yawRad);
                float sinY = (float) Math.sin(yawRad);
                float cosP = -((float) Math.cos(pitchRad));
                float sinP = (float) Math.sin(pitchRad);
                Vec3d dir = new Vec3d(sinY * cosP, sinP, cosY * cosP);
                Optional<Vec3d> hit = bb.raycast(eye, eye.add(dir.multiply(reach)));
                if (hit.isPresent()) {
                    targetPt = hit.get();
                }
            }

            if (targetPt == null) {
                List<Vec3d> candidates = new ArrayList<>();
                double cx = (bb.minX + bb.maxX) * 0.5;
                double cz = (bb.minZ + bb.maxZ) * 0.5;
                candidates.add(new Vec3d(cx, bb.minY + (bb.maxY - bb.minY) * 0.65, cz));
                candidates.add(new Vec3d(cx, this.t.getEyeY() - 0.1, cz));
                candidates.add(new Vec3d(cx, bb.minY + (bb.maxY - bb.minY) * 0.5, cz));
                double[] xOffsets = new double[] {-0.12, 0.0, 0.12};
                double[] yFractions = new double[] {0.4, 0.65, 0.85};
                double[] zOffsets = new double[] {-0.12, 0.0, 0.12};

                for (double xo : xOffsets) {
                    for (double yf : yFractions) {
                        for (double zo : zOffsets) {
                            candidates.add(
                                    new Vec3d(
                                            cx + xo, bb.minY + (bb.maxY - bb.minY) * yf, cz + zo));
                        }
                    }
                }

                double minAngular = Double.MAX_VALUE;

                for (Vec3d pt : candidates) {
                    Vec3d diff = pt.subtract(eye);
                    double dist = diff.length();
                    if (!(dist > reach)) {
                        if (!allowBehindWalls) {
                            HitResult blockHit =
                                    Interface.aM_.world.raycast(
                                            new RaycastContext(
                                                    eye,
                                                    pt,
                                                    ShapeType.COLLIDER,
                                                    FluidHandling.NONE,
                                                    Interface.aM_.player));
                            if (blockHit != null
                                    && blockHit.getType() != Type.MISS
                                    && blockHit.getPos().squaredDistanceTo(eye)
                                            < pt.squaredDistanceTo(eye) - 0.05) {
                                continue;
                            }
                        }

                        float ptYaw =
                                (float)
                                        MathHelper.wrapDegrees(
                                                Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0);
                        float ptPitch =
                                (float)
                                        (-Math.toDegrees(
                                                Math.atan2(diff.y, Math.hypot(diff.x, diff.z))));
                        float yDiff = Math.abs(MathHelper.wrapDegrees(ptYaw - curYaw));
                        float pDiff = Math.abs(ptPitch - curPitch);
                        double angDist = yDiff * 1.2 + pDiff;
                        if (angDist < minAngular) {
                            minAngular = angDist;
                            targetPt = pt;
                        }
                    }
                }
            }

            if (targetPt == null) {
                targetPt =
                        new Vec3d(
                                (bb.minX + bb.maxX) * 0.5,
                                bb.minY + (bb.maxY - bb.minY) * 0.6,
                                (bb.minZ + bb.maxZ) * 0.5);
            }

            Vec3d diff = targetPt.subtract(eye);
            float calcYaw =
                    (float)
                            MathHelper.wrapDegrees(
                                    Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0);
            float calcPitch =
                    (float)
                            MathHelper.clamp(
                                    -Math.toDegrees(Math.atan2(diff.y, Math.hypot(diff.x, diff.z))),
                                    -89.0,
                                    89.0);
            float yawDelta = MathHelper.wrapDegrees(calcYaw - curYaw);
            float pitchDelta = calcPitch - curPitch;
            float totalDelta = (float) Math.hypot(yawDelta, pitchDelta);
            boolean isRayOnTarget = AuraUtil.a(curYaw, curPitch, reach, this.t, allowBehindWalls);
            float smoothSpeed;
            if (isRayOnTarget) {
                smoothSpeed = (float) (0.08 + Math.random() * 0.04);
            } else if (totalDelta < 6.0F) {
                smoothSpeed = (float) (0.12 + totalDelta / 6.0F * 0.18 + Math.random() * 0.03);
            } else if (totalDelta < 25.0F) {
                smoothSpeed = (float) (0.24 + Math.random() * 0.05);
            } else {
                smoothSpeed = (float) (0.32 + Math.random() * 0.06);
            }

            float t =
                    Interface.aM_.player.age
                            + Interface.aM_.getRenderTickCounter().getTickProgress(false);
            float microJitterYaw = (float) (Math.sin(t * 0.6) * 0.08 + Math.cos(t * 1.3) * 0.04);
            float microJitterPitch = (float) (Math.cos(t * 0.7) * 0.06 + Math.sin(t * 1.1) * 0.03);
            if (isRayOnTarget) {
                microJitterYaw *= 0.3F;
                microJitterPitch *= 0.3F;
            }

            float nextYaw = curYaw + yawDelta * smoothSpeed + microJitterYaw;
            float nextPitch =
                    MathHelper.clamp(
                            curPitch + pitchDelta * smoothSpeed + microJitterPitch, -89.0F, 89.0F);
            Delta.h().d().k().a(new Rotation(nextYaw, nextPitch), 180.0F, 1, 1);
        }
    }
}
