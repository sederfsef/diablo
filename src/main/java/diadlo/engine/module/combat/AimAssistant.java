package diadlo.engine.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.engine.core.Category;
import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.core.Module;
import diadlo.engine.core.ModuleRegister;
import diadlo.engine.event.LookEvent;
import diadlo.engine.event.TickEvent;
import diadlo.engine.setting.BooleanSetting;
import diadlo.engine.setting.MultiModeSetting;
import diadlo.engine.setting.SliderSetting;

import java.util.Comparator;
import java.util.stream.StreamSupport;

@ModuleRegister(a = "Aim Helper", b = "Доводит прицел до цели", c = Category.Combat)
public class AimAssistant extends Module {
    private final MultiModeSetting b =
            new MultiModeSetting(
                    "Цели для наведения",
                    new BooleanSetting("Игроки", true),
                    new BooleanSetting("Животные", false),
                    new BooleanSetting("Мобы", false),
                    new BooleanSetting("Друзья", true));
    private final BooleanSetting c = new BooleanSetting("Наводить за стеной", false);
    private final SliderSetting d = new SliderSetting("Сила", 5.0F, 1.0F, 5.0F, 0.25F);
    private final BooleanSetting e = new BooleanSetting("Только с оружием", true);
    private LivingEntity f;
    private Vec3d g;

    public LivingEntity q() {
        return this.f;
    }

    public AimAssistant() {
        this.a(this.b, this.c, this.d, this.e);
    }

    @Override
    public void c() {
        super.c();
        this.f = null;
    }

    @EventTarget
    public void a(TickEvent event) {
        TriggerBot trigger = Delta.h().d().t().X();
        LivingEntity found = trigger.m() ? trigger.s() : this.r();
        if (found != this.f) {
            this.g = null;
        }

        this.f = found;
    }

    @EventTarget
    public void a(LookEvent event) {
        if (this.a(this.f) && !Interface.aM_.player.isUsingItem() && (!this.e.c() || this.s())) {
            Vec3d position = AuraUtil.a(Interface.aM_.player.getEyePos(), this.f, 3.0, this.c.c());
            if (position == Vec3d.ZERO) {
                return;
            }

            this.g = this.g == null ? position : this.g.lerp(position, 0.2000000448441151);
            float yaw =
                    (float)
                            MathHelper.wrapDegrees(
                                    Math.toDegrees(Math.atan2(this.g.z, this.g.x)) - 90.0);
            float pitch =
                    (float) (-Math.toDegrees(Math.atan2(this.g.y, Math.hypot(this.g.x, this.g.z))));
            float deltaYaw = MathHelper.wrapDegrees(yaw - Interface.aM_.player.getYaw());
            float deltaPitch = pitch - Interface.aM_.player.getPitch();
            if (Math.abs(deltaPitch) <= 13.0F
                    && Math.abs(deltaYaw) < 8.0F
                    && AuraUtil.a(
                            Interface.aM_.player.getYaw(),
                            Interface.aM_.player.getPitch(),
                            3.0,
                            this.f,
                            this.c.c())) {
                deltaPitch = 0.0F;
            }

            float frame = Interface.aM_.getRenderTickCounter().getDynamicDeltaTicks();
            float ease =
                    MathHelper.clamp((float) Math.hypot(deltaYaw, deltaPitch) / 4.0F, 0.0F, 1.0F);
            float speed = this.d.c() * frame * ease;
            if (speed <= 0.0F) {
                return;
            }

            float step =
                    Math.min(
                            1.0F,
                            speed / Math.max(Math.abs(deltaYaw), Math.abs(deltaPitch) * 2.0F));
            Interface.aM_.player.setYaw(Interface.aM_.player.getYaw() + deltaYaw * step);
            if (deltaPitch != 0.0F) {
                Interface.aM_.player.setPitch(
                        MathHelper.clamp(
                                Interface.aM_.player.getPitch() + deltaPitch * step,
                                -90.0F,
                                90.0F));
            }
        }
    }

    private LivingEntity r() {
        Vec3d eye = Interface.aM_.player.getEyePos();
        Vec3d look =
                Vec3d.fromPolar(Interface.aM_.player.getPitch(), Interface.aM_.player.getYaw());
        return StreamSupport.<Entity>stream(Interface.aM_.world.getEntities().spliterator(), false)
                .filter(LivingEntity.class::isInstance)
                .map(LivingEntity.class::cast)
                .filter(entity -> this.a(entity) && (this.c.c() || AuraUtil.a(eye, entity, 4.0)))
                .min(
                        Comparator.comparingDouble(
                                entity2 ->
                                        Math.acos(
                                                MathHelper.clamp(
                                                        look.dotProduct(
                                                                entity2.getBoundingBox()
                                                                        .getCenter()
                                                                        .subtract(eye)
                                                                        .normalize()),
                                                        -1.0,
                                                        1.0))))
                .orElse(null);
    }

    private boolean s() {
        ItemStack stack = Interface.aM_.player.getMainHandStack();
        return stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.AXES) || stack.isOf(Items.MACE);
    }

    private boolean a(LivingEntity entity) {
        return entity != null
                && entity.isAlive()
                && !entity.isRemoved()
                && entity != Interface.aM_.player
                && AuraUtil.a(
                        (Entity) entity, 4.0 + Interface.aM_.player.getVelocity().length() * 3.0)
                && this.b(entity);
    }

    private boolean b(LivingEntity entity) {
        if (entity instanceof PlayerEntity player) {
            return this.b.a("Игроки").c()
                    && (this.b.a("Друзья").c()
                            || !Delta.h().d().e().d(player.getName().getString()));
        } else {
            return entity instanceof MobEntity
                    ? this.b.a("Мобы").c()
                    : entity instanceof AnimalEntity && this.b.a("Животные").c();
        }
    }
}
