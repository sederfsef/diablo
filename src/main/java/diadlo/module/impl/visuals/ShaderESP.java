package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterAnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import org.joml.Quaternionf;

import diadlo.event.EventInit;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.EntityFramebufferCaptureManager;
import diadlo.renderengine.postfx.ShaderEspRenderer;
import diadlo.utils.friends.FriendStorage;

@IModule(
        name = "ShaderESP",
        description = "Красивые шейдерные эффекты для энтити",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class ShaderESP extends Module {
    private static ShaderESP instance;
    public final BooleanSetting targetSelf = new BooleanSetting("Себя", false);
    public final BooleanSetting targetPlayers = new BooleanSetting("Игроки", true);
    public final BooleanSetting targetFriends = new BooleanSetting("Друзья", true);
    public final BooleanSetting targetNaked = new BooleanSetting("Голые", true);
    public final BooleanSetting targetAnimals = new BooleanSetting("Животные", false);
    public final BooleanSetting targetMobs = new BooleanSetting("Мобы", false);
    public final MultiBooleanSetting targets =
            new MultiBooleanSetting(
                    "Отображать",
                    this.targetSelf,
                    this.targetPlayers,
                    this.targetFriends,
                    this.targetNaked,
                    this.targetAnimals,
                    this.targetMobs);
    public final ModeSetting mode =
            new ModeSetting("Режим", "Свечение", "Свечение");
    public final SliderSetting waveSpeed =
            new SliderSetting("Скорость волн", 1.2, 0.1, 5.0, 0.1)
                    .hidden(() -> !this.isPrettyMode());
    public final SliderSetting waveFrequency =
            new SliderSetting("Частота волн", 1.0, 1.0, 3.0, 0.1)
                    .hidden(() -> !this.isPrettyMode());
    public final SliderSetting glowPower =
            new SliderSetting("Сила свечения", 1.0, 0.0, 1.0, 0.1)
                    .hidden(() -> this.isClassicMode());
    public final SliderSetting glowRadius =
            new SliderSetting("Радиус свечения", 4.0, 1.0, 4.0, 1.0)
                    .hidden(() -> this.isClassicMode() || this.glowPower.get() <= 0.001);
    public final SliderSetting glowSpread =
            new SliderSetting("Разброс свечения", 2.0, 1.0, 4.0, 0.1)
                    .hidden(() -> this.isClassicMode() || this.glowPower.get() <= 0.001);
    public final SliderSetting fill = new SliderSetting("Заливка", 0.6, 0.0, 1.0, 0.01);
    public final SliderSetting alpha =
            new SliderSetting("Прозрачность", 1.0, 0.0, 1.0, 0.05)
                    .hidden(() -> this.isClassicMode());
    public final ModeSetting effectColorMode =
            new ModeSetting("Цвет эффекта", "Интерфейс", "Интерфейс", "Свой")
                    .hidden(() -> this.isClassicMode() || !this.hasEffectActive());
    public final HueSetting customColor =
            new HueSetting("Свой цвет", 220.0F)
                    .hidden(
                            () ->
                                    this.isClassicMode()
                                            || !this.hasEffectActive()
                                            || !this.effectColorMode.is("Свой"));
    public final HueSetting customColor2 =
            new HueSetting("Свой цвет 2", 280.0F)
                    .hidden(
                            () ->
                                    this.isClassicMode()
                                            || !this.hasEffectActive()
                                            || !this.effectColorMode.is("Свой")
                                            || !this.isPrettyMode());
    public final BooleanSetting trail =
            new BooleanSetting("Шлейф", false)
                    .hidden(() -> this.isClassicMode() || this.glowPower.get() <= 0.001);
    public final SliderSetting fadeSpeed =
            new SliderSetting("Скорость затухания", 0.012, 0.002, 0.2, 0.002)
                    .hidden(() -> this.isClassicMode() || !this.isTrailActive());
    public final SliderSetting trailRise =
            new SliderSetting("Подъём", 0.2, 0.0, 1.5, 0.05)
                    .hidden(() -> this.isClassicMode() || !this.isTrailActive());
    public final SliderSetting trailWobble =
            new SliderSetting("Качание", 0.05, 0.0, 0.2, 0.005)
                    .hidden(() -> this.isClassicMode() || !this.isTrailActive());
    public final SliderSetting turbulence =
            new SliderSetting("Турбулентность", 0.0, 0.0, 0.6, 0.01)
                    .hidden(() -> this.isClassicMode() || !this.isTrailActive());
    public final SliderSetting flicker =
            new SliderSetting("Мерцание", 0.0, 0.0, 0.2, 0.01)
                    .hidden(() -> this.isClassicMode() || !this.isTrailActive());
    public final BooleanSetting blowOnHit =
            new BooleanSetting("Сдув при ударе", true)
                    .hidden(() -> this.isClassicMode() || !this.isTrailActive());
    public final SliderSetting blowForce =
            new SliderSetting("Сила сдува", 4.0, 1.0, 10.0, 0.5)
                    .hidden(
                            () ->
                                    this.isClassicMode()
                                            || !this.isTrailActive()
                                            || !this.blowOnHit.get());
    public final BooleanSetting modelTrail =
            new BooleanSetting("Шлейф модели", false)
                    .hidden(() -> this.isClassicMode() || !this.isTrailActive());
    public final SliderSetting modelAlpha =
            new SliderSetting("Прозрачность модели", 0.6, 0.1, 1.0, 0.05)
                    .hidden(
                            () ->
                                    this.isClassicMode()
                                            || !this.isTrailActive()
                                            || !this.modelTrail.get());
    public final ModeSetting classicColorMode =
            new ModeSetting("Цвет", "Тема", "Тема", "Свой").hidden(() -> !this.isClassicMode());
    public final HueSetting classicCustomColor =
            new HueSetting("Свой цвет", 40.0F)
                    .hidden(() -> !this.isClassicMode() || !this.classicColorMode.is("Свой"));
    public final ModeSetting classicEffect =
            new ModeSetting(
                            "Эффект (классич.)",
                            "Контур",
                            "Выкл",
                            "Контур",
                            "Свечение",
                            "Свечение с контуром")
                    .hidden(() -> !this.isClassicMode());
    public final SliderSetting classicGlowRadius =
            new SliderSetting("Радиус (классич.)", 1.0, 1.0, 10.0, 0.1)
                    .hidden(() -> !this.isClassicMode());

    public ShaderESP() {
        instance = this;
        this.addSettings(
                this.targets,
                this.waveSpeed,
                this.waveFrequency,
                this.glowPower,
                this.glowRadius,
                this.glowSpread,
                this.fill,
                this.alpha,
                this.effectColorMode,
                this.customColor,
                this.customColor2,
                this.trail,
                this.fadeSpeed,
                this.trailRise,
                this.trailWobble,
                this.turbulence,
                this.flicker,
                this.blowOnHit,
                this.blowForce,
                this.classicColorMode,
                this.classicCustomColor,
                this.classicEffect,
                this.classicGlowRadius);
    }

    public static ShaderESP getInstance() {
        return instance;
    }

    public boolean isPrettyMode() {
        return this.mode.is("Красивый");
    }

    public boolean isClassicMode() {
        return this.mode.is("Классический");
    }

    public boolean hasEffectActive() {
        return this.glowPower.get() > 0.001 || this.fill.get() > 0.001 && this.alpha.get() > 0.001;
    }

    public boolean isTrailActive() {
        return !this.isClassicMode() && this.glowPower.get() > 0.001 && this.trail.get();
    }

    public boolean isEffectCustomColor() {
        return this.effectColorMode.is("Свой");
    }

    public int getCustomColor() {
        return this.customColor.getRGB();
    }

    public int getCustomColor2() {
        return this.customColor2.getRGB();
    }

    public float getWaveSpeed() {
        return this.waveSpeed.get().floatValue();
    }

    public float getWaveFrequency() {
        return this.waveFrequency.get().floatValue();
    }

    public float getGlowPower() {
        return this.glowPower.get().floatValue();
    }

    public int getGlowRadius() {
        return this.isClassicMode()
                ? Math.max(1, Math.round(this.classicGlowRadius.get().floatValue()))
                : Math.max(1, Math.round(this.glowRadius.get().floatValue()));
    }

    public float getGlowSpread() {
        return this.glowSpread.get().floatValue();
    }

    public float getFill() {
        return this.fill.get().floatValue();
    }

    public float getAlpha() {
        return this.alpha.get().floatValue();
    }

    public boolean isTrail() {
        return this.trail.get();
    }

    public float getFadeSpeed() {
        return this.fadeSpeed.get().floatValue();
    }

    public float getTrailRise() {
        return this.trailRise.get().floatValue();
    }

    public float getTrailWobble() {
        return this.trailWobble.get().floatValue();
    }

    public float getTurbulence() {
        return this.turbulence.get().floatValue();
    }

    public float getFlicker() {
        return this.flicker.get().floatValue();
    }

    public boolean isBlowOnHit() {
        return this.blowOnHit.get();
    }

    public float getBlowForce() {
        return this.blowForce.get().floatValue();
    }

    public boolean isModelTrail() {
        return this.modelTrail.get();
    }

    public float getModelAlpha() {
        return this.modelAlpha.get().floatValue();
    }

    public boolean isOutlineOnly() {
        return this.fill.get() <= 0.001;
    }

    public boolean isClassicCustomColor() {
        return this.classicColorMode.is("Свой");
    }

    public int getClassicCustomColor() {
        return this.classicCustomColor.getRGB();
    }

    public int getColorMode() {
        return 1;
    }

    public int getEffectMode() {
        if (this.classicEffect.is("Контур")) {
            return 3;
        } else {
            return !this.classicEffect.is("Свечение")
                            && !this.classicEffect.is("Свечение с контуром")
                    ? 0
                    : 4;
        }
    }

    public boolean isGlowThinOutline() {
        return this.classicEffect.is("Свечение с контуром");
    }

    public int getGlowQuality() {
        return 1;
    }

    public float getFillAlpha() {
        return this.fill.get().floatValue();
    }

    public boolean shouldRenderEntity(Entity entity) {
        if (!this.enable || entity == null || !entity.isAlive()) {
            return false;
        } else if (entity == mc.player) {
            return this.targets.get("Себя")
                    && (mc.options == null || !mc.options.getPerspective().isFirstPerson());
        } else if (entity instanceof PlayerEntity player) {
            boolean isFriend = FriendStorage.isFriend(player.getName().getString());
            if (isFriend && !this.targets.get("Друзья")) {
                return false;
            } else {
                return !isFriend && !this.targets.get("Игроки")
                        ? false
                        : !isNaked(player) || this.targets.get("Голые");
            }
        } else if (!(entity instanceof AnimalEntity) && !(entity instanceof WaterAnimalEntity)) {
            return entity instanceof MobEntity ? this.targets.get("Мобы") : false;
        } else {
            return this.targets.get("Животные");
        }
    }

    private static boolean isNaked(PlayerEntity player) {
        for (EquipmentSlot slot :
                new EquipmentSlot[] {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
                }) {
            if (!player.getEquippedStack(slot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        EntityFramebufferCaptureManager.getInstance().setEnabled(true);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        EntityFramebufferCaptureManager.getInstance().setEnabled(false);
        if (ShaderEspRenderer.getInstance() != null) {
            ShaderEspRenderer.getInstance().cleanup();
        }
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (this.enable && mc.world != null && mc.player != null && mc.gameRenderer != null) {
            Camera camera = mc.gameRenderer.getCamera();
            if (camera != null) {
                Vec3d camPos = camera.getCameraPos();
                Quaternionf camRot = camera.getRotation();
                EntityFramebufferCaptureManager capture =
                        EntityFramebufferCaptureManager.getInstance();
                capture.setEnabled(true);
                capture.beginFrame(camPos, camRot);
                float tickDelta = event.getTickDelta();
                MatrixStack matrices = event.getMatrixStack();

                for (Entity entity : mc.world.getEntities()) {
                    if (this.shouldRenderEntity(entity)) {
                        capture.captureEntity(
                                entity, camPos.x, camPos.y, camPos.z, tickDelta, matrices);
                    }
                }

                capture.endFrame();
                if (capture.hasCapturedFrame()) {
                    ShaderEspRenderer.getInstance().render(this);
                }
            }
        }
    }
}
