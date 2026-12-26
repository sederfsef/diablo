package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.event.EventInit;
import diadlo.event.player.EventLook;
import diadlo.event.render.EventScreen;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "AimHelper",
        description = "Плавно помогает доводить прицел до цели",
        category = Category.COMBAT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AimAssist extends Module {
    public static MultiBooleanSetting targets =
            new MultiBooleanSetting(
                    "Цели",
                    new BooleanSetting("Игроки", true),
                    new BooleanSetting("Голые", true),
                    new BooleanSetting("Мобы", false));
    public static SliderSetting fov = new SliderSetting("FOV", 65.0, 5.0, 180.0, 1.0);
    public static BooleanSetting showFov = new BooleanSetting("Отображать Fov", true);
    public static SliderSetting speed = new SliderSetting("Скорость", 45.0, 1.0, 100.0, 1.0, true);
    public static SliderSetting smooth = new SliderSetting("Плавность", 60.0, 1.0, 95.0, 1.0, true);
    public static BooleanSetting onlyVisible = new BooleanSetting("Только видимые", true);
    public static BooleanSetting ignoreFriends = new BooleanSetting("Игнор друзей", true);
    public static BooleanSetting ignoreBots = new BooleanSetting("Игнор ботов", true);
    private LivingEntity target;
    private float assistYaw;
    private float assistPitch;

    public AimAssist() {
        this.addSettings(
                targets, fov, showFov, speed, smooth, onlyVisible, ignoreFriends, ignoreBots);
    }

    @Override
    public void onEnable() {
        this.target = null;
        this.assistYaw = 0.0F;
        this.assistPitch = 0.0F;
        super.onEnable();
    }

    @Override
    public void onDisable() {
        this.target = null;
        this.assistYaw = 0.0F;
        this.assistPitch = 0.0F;
        super.onDisable();
    }

    @EventInit
    public void onRender2D(EventScreen event) {
        if (this.enable && showFov.get() && mc.player != null && mc.world != null) {
            float sw = event.viewportWidth() / 2.0F;
            float sh = event.viewportHeight() / 2.0F;
            float gameFov = ((Integer) mc.options.getFov().getValue()).floatValue();
            float moduleFov = fov.get().floatValue();
            float radius =
                    (float)
                            (Math.tan(Math.toRadians(moduleFov / 2.0))
                                    / Math.tan(Math.toRadians(gameFov / 2.0))
                                    * sh);
            event.renderer().circleOutline(sw, sh, radius, 0.0F, 1.0F, -2130706433, 1.0F);
        }
    }

    @EventInit
    public void onLook(EventLook event) {
        if (this.enable
                && mc.player != null
                && mc.world != null
                && mc.currentScreen == null
                && !event.isCancelled()) {
            this.target = this.selectTarget();
            if (this.target == null) {
                this.resetAssist();
            } else {
                Vec3d aimPoint = this.target.getBoundingBox().getCenter();
                Vec3d eye = mc.player.getEyePos();
                Vec3d diff = aimPoint.subtract(eye);
                double horizontal = Math.hypot(diff.x, diff.z);
                float targetYaw = (float) (Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0);
                float targetPitch = (float) (-Math.toDegrees(Math.atan2(diff.y, horizontal)));
                float yawDelta = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
                float pitchDelta =
                        MathHelper.clamp(targetPitch - mc.player.getPitch(), -90.0F, 90.0F);
                float baseSpeed = (float) speed.get().doubleValue() / 100.0F;
                float smoothFactor = 1.0F - (float) smooth.get().doubleValue() / 100.0F;
                float desiredYaw =
                        MathHelper.clamp(yawDelta, -baseSpeed * 50.0F, baseSpeed * 50.0F);
                float desiredPitch =
                        MathHelper.clamp(pitchDelta, -baseSpeed * 50.0F, baseSpeed * 50.0F);
                this.assistYaw = this.assistYaw + (desiredYaw - this.assistYaw) * smoothFactor;
                this.assistPitch =
                        this.assistPitch + (desiredPitch - this.assistPitch) * smoothFactor;
                event.setYaw(event.getYaw() + this.assistYaw);
                event.setPitch(MathHelper.clamp(event.getPitch() + this.assistPitch, -90.0, 90.0));
            }
        } else {
            this.resetAssist();
        }
    }

    private LivingEntity selectTarget() {
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;

        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity living && this.isValidTarget(living)) {
                Vec3d point = living.getBoundingBox().getCenter();
                float[] rotations = this.getRotationsTo(point);
                double angle = Math.hypot(rotations[0], rotations[1]);
                if (!(angle > fov.get() * 0.5)) {
                    double distance = mc.player.distanceTo(living);
                    double score = angle + distance * 2.0;
                    if (score < bestScore) {
                        bestScore = score;
                        best = living;
                    }
                }
            }
        }

        return best;
    }

    private boolean isValidTarget(LivingEntity entity) {
        if (entity != mc.player
                && entity.isAlive()
                && !entity.isInvulnerable()
                && !(entity instanceof ArmorStandEntity)) {
            if (mc.player.distanceTo(entity) > 3.5) {
                return false;
            } else if (onlyVisible.get() && !mc.player.canSee(entity)) {
                return false;
            } else if (ignoreFriends.get() && NoFriendDamage.isFriend(entity)) {
                return false;
            } else if (ignoreBots.get() && AntiBot.isBot(entity)) {
                return false;
            } else {
                boolean player = entity instanceof PlayerEntity;
                if (player && !targets.get("Игроки")) {
                    return false;
                } else if (player && !targets.get("Голые") && entity.getArmor() == 0) {
                    return false;
                } else if (!player && !targets.get("Мобы")) {
                    return false;
                } else {
                    return !player
                                    && !(entity instanceof Monster)
                                    && !(entity instanceof SlimeEntity)
                                    && !(entity instanceof VillagerEntity)
                                    && !(entity instanceof AnimalEntity)
                            ? false
                            : !(entity instanceof PlayerEntity playerEntity
                                    && playerEntity.isCreative());
                }
            }
        } else {
            return false;
        }
    }

    private float[] getRotationsTo(Vec3d point) {
        Vec3d eye = mc.player.getEyePos();
        Vec3d diff = point.subtract(eye);
        double horizontal = Math.hypot(diff.x, diff.z);
        float yaw = (float) (Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(diff.y, horizontal)));
        return new float[] {
            MathHelper.wrapDegrees(yaw - mc.player.getYaw()), pitch - mc.player.getPitch()
        };
    }

    private void resetAssist() {
        this.target = null;
        this.assistYaw *= 0.5F;
        this.assistPitch *= 0.5F;
        if (Math.abs(this.assistYaw) < 0.01F) {
            this.assistYaw = 0.0F;
        }

        if (Math.abs(this.assistPitch) < 0.01F) {
            this.assistPitch = 0.0F;
        }
    }
}
