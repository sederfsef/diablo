package diadlo.module.impl.visuals;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.math.Vec3d;

import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.AttackEvent;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.visuals.particle.Particle3D;
import diadlo.module.impl.visuals.particle.ParticleRenderer;
import diadlo.module.impl.visuals.particle.ParticleSpawner;
import diadlo.module.impl.visuals.particle.ParticleType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

@IModule(
        name = "Particles",
        description = "Партиклы от различных событий (атака, тотем, ходьба, предметы, в мире)",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Particles extends Module {
    public final BooleanSetting trigAttack = new BooleanSetting("При атаке", true);
    public final BooleanSetting trigTotem = new BooleanSetting("При тотеме", true);
    public final BooleanSetting trigProjectiles = new BooleanSetting("От предметов", false);
    public final BooleanSetting trigWalk = new BooleanSetting("При ходьбе", true);
    public final BooleanSetting trigWorld = new BooleanSetting("В мире", false);
    public final MultiBooleanSetting triggers =
            new MultiBooleanSetting(
                    "Отображать",
                    this.trigAttack,
                    this.trigTotem,
                    this.trigProjectiles,
                    this.trigWalk,
                    this.trigWorld);
    public final BooleanSetting ptBloom = new BooleanSetting("Свечение", false);
    public final BooleanSetting ptStar = new BooleanSetting("Звёзды", false);
    public final BooleanSetting ptSnow = new BooleanSetting("Снежинки", false);
    public final BooleanSetting ptHeart = new BooleanSetting("Сердечки", false);
    public final BooleanSetting ptDollar = new BooleanSetting("Доллары", false);
    public final BooleanSetting ptTriangle = new BooleanSetting("Треугольники", false);
    public final BooleanSetting ptGenshin = new BooleanSetting("Геншин", true);
    public final BooleanSetting ptSakura = new BooleanSetting("Сакура", false);
    public final BooleanSetting ptCrown = new BooleanSetting("Короны", false);
    public final BooleanSetting ptLine = new BooleanSetting("Линии", false);
    public final BooleanSetting ptLightning = new BooleanSetting("Молнии", false);
    public final MultiBooleanSetting particlesSelect =
            new MultiBooleanSetting(
                    "Партиклы",
                    this.ptBloom,
                    this.ptStar,
                    this.ptSnow,
                    this.ptHeart,
                    this.ptDollar,
                    this.ptTriangle,
                    this.ptGenshin,
                    this.ptCrown,
                    this.ptLine,
                    this.ptLightning);
    public final ModeSetting attackMode =
            new ModeSetting("Атака", "Плавно", "Плавно", "Взрыв")
                    .hidden(() -> !this.trigAttack.get());
    public final ModeSetting colorMode = new ModeSetting("Цвет", "Тема", "Тема", "Свой");
    public final HueSetting customColor =
            new HueSetting("Свой цвет", 40.0F).hidden(() -> !this.colorMode.is("Свой"));
    public final SliderSetting count = new SliderSetting("Количество", 30.0, 5.0, 300.0, 1.0);
    public final SliderSetting countwalk =
            new SliderSetting("Количество при ходьбе", 1.0, 1.0, 100.0, 1.0)
                    .hidden(() -> !this.trigWalk.get());
    public final SliderSetting spread = new SliderSetting("Разброс", 1.0, 0.1, 3.0, 0.1);
    public final SliderSetting speed = new SliderSetting("Скорость", 1.5, 0.1, 3.0, 0.1);
    public final SliderSetting lifeTime = new SliderSetting("Время жизни", 2.0, 0.5, 10.0, 0.5);
    public final SliderSetting size = new SliderSetting("Размер", 0.25, 0.05, 1.0, 0.05);
    private static final boolean DEFAULT_PHYSICS = false;
    private static final String DEFAULT_GLOW_MODE = "Оба";
    private static final String DEFAULT_CUBE_STYLE = "Уголки";
    private final List<Particle3D> particles = new CopyOnWriteArrayList<>();
    private final Random random = new Random();
    private BufferAllocator allocator;
    private Immediate imm;
    private long lastRenderTime = System.currentTimeMillis();

    public Particles() {
        this.addSettings(
                this.triggers,
                this.particlesSelect,
                this.attackMode,
                this.colorMode,
                this.customColor,
                this.count,
                this.countwalk,
                this.spread,
                this.speed,
                this.lifeTime,
                this.size);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.particles.clear();
        if (this.allocator != null) {
            this.allocator.close();
            this.allocator = null;
            this.imm = null;
        }
    }

    private List<ParticleType> getSelectedTypes() {
        List<ParticleType> list = new ArrayList<>();
        if (this.ptBloom.get()) {
            list.add(ParticleType.BLOOM);
        }

        if (this.ptStar.get()) {
            list.add(ParticleType.STAR);
        }

        if (this.ptSnow.get()) {
            list.add(ParticleType.SNOW);
        }

        if (this.ptHeart.get()) {
            list.add(ParticleType.HEART);
        }

        if (this.ptDollar.get()) {
            list.add(ParticleType.DOLLAR);
        }

        if (this.ptTriangle.get()) {
            list.add(ParticleType.TRIANGLE);
        }

        if (this.ptGenshin.get()) {
            list.add(ParticleType.GENSHIN);
        }


        if (this.ptCrown.get()) {
            list.add(ParticleType.CROWN);
        }

        if (this.ptLine.get()) {
            list.add(ParticleType.LINE);
        }

        if (this.ptLightning.get()) {
            list.add(ParticleType.LIGHTNING);
        }

        if (list.isEmpty()) {
            list.add(ParticleType.GENSHIN);
        }

        return list;
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (this.trigTotem.get()
                && mc.world != null
                && event.getPacket() instanceof EntityStatusS2CPacket status
                && status.getStatus() == 35
                && status.getEntity(mc.world) instanceof LivingEntity living) {
            int total = (int) (this.count.get().floatValue() * 0.6F) + 20;
            List<ParticleType> types = this.getSelectedTypes();

            for (int i = 0; i < total; i++) {
                ParticleType type = ParticleSpawner.getRandomType(types, this.random);
                if (type != null) {
                    this.particles.add(
                            ParticleSpawner.createTotemParticle(
                                            living,
                                            type,
                                            this.spread.get().floatValue(),
                                            this.speed.get().floatValue(),
                                            this.size.get().floatValue(),
                                            this.lifeTime.get().floatValue(),
                                            this.random)
                                    .setPhysics(false));
                }
            }
        }
    }

    private int getParticleColor() {
        return this.colorMode.is("Свой")
                ? this.customColor.getRGB()
                : ParticleSpawner.getColor("Тема", this.random);
    }

    @EventInit
    public void onAttack(AttackEvent event) {
        if (this.trigAttack.get() && event.getTarget() != null) {
            int total = this.count.get().intValue();
            boolean smooth = this.attackMode.is("Плавно");
            List<ParticleType> types = this.getSelectedTypes();

            for (int i = 0; i < total; i++) {
                ParticleType type = ParticleSpawner.getRandomType(types, this.random);
                int color = this.getParticleColor();
                if (type != null) {
                    this.particles.add(
                            ParticleSpawner.createAttackParticle(
                                            event.getTarget(),
                                            type,
                                            color,
                                            this.spread.get().floatValue(),
                                            this.speed.get().floatValue(),
                                            this.size.get().floatValue(),
                                            this.lifeTime.get().floatValue(),
                                            smooth,
                                            this.random)
                                    .setPhysics(false));
                }
            }
        }
    }

    @EventInit
    public void onWorldChange(EventChangeWorld event) {
        this.particles.clear();
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player != null && mc.world != null) {
            this.handleWalk();
            this.handleProjectiles();
            this.handleWorld();
            this.particles.removeIf(Particle3D::isDead);
        } else {
            this.particles.clear();
        }
    }

    private void handleWalk() {
        if (this.trigWalk.get() && mc.player != null) {
            Vec3d vel = mc.player.getVelocity();
            boolean isMoving = vel.x * vel.x + vel.z * vel.z > 0.001;
            if (isMoving && !mc.player.isSubmergedInWater()) {
                int spawnAmount = Math.max(1, this.countwalk.get().intValue() / 15);
                List<ParticleType> types = this.getSelectedTypes();

                for (int i = 0; i < spawnAmount; i++) {
                    ParticleType type = ParticleSpawner.getRandomType(types, this.random);
                    if (type != null) {
                        int color = this.getParticleColor();
                        double px =
                                mc.player.getX()
                                        + (this.random.nextDouble() - 0.5)
                                                * 0.4
                                                * this.spread.get();
                        double py = mc.player.getY() + this.random.nextDouble() * 1.25;
                        double pz =
                                mc.player.getZ()
                                        + (this.random.nextDouble() - 0.5)
                                                * 0.4
                                                * this.spread.get();
                        double pSpeed = this.speed.get() * 0.05;
                        double pVx = (this.random.nextDouble() - 0.5) * pSpeed;
                        double pVy = (this.random.nextDouble() * 0.05 + 0.02) * this.speed.get();
                        double pVz = (this.random.nextDouble() - 0.5) * pSpeed;
                        double swayOffset = this.random.nextDouble() * 360.0;
                        long maxAgeMs =
                                (long)
                                        ((this.lifeTime.get()
                                                        + (this.random.nextDouble() - 0.5) * 0.3)
                                                * 1000.0);
                        float pSize =
                                (float) (this.size.get() * (0.8 + this.random.nextDouble() * 0.4));
                        Particle3D particle =
                                new Particle3D(
                                                px,
                                                py,
                                                pz,
                                                pVx,
                                                pVy,
                                                pVz,
                                                swayOffset,
                                                Math.max(200L, maxAgeMs),
                                                pSize,
                                                color,
                                                type)
                                        .setPhysics(false);
                        this.particles.add(particle);
                    }
                }
            }
        }
    }

    private void handleProjectiles() {
        if (this.trigProjectiles.get() && mc.world != null) {
            List<ParticleType> types = this.getSelectedTypes();

            for (Entity entity : mc.world.getEntities()) {
                if (this.isProjectile(entity)) {
                    int spawnAmount = Math.max(1, this.count.get().intValue() / 20);

                    for (int i = 0; i < spawnAmount; i++) {
                        ParticleType type = ParticleSpawner.getRandomType(types, this.random);
                        if (type != null) {
                            int color = this.getParticleColor();
                            double px = entity.getX() + (this.random.nextDouble() - 0.5) * 0.2;
                            double py =
                                    entity.getY()
                                            + entity.getHeight() / 2.0
                                            + (this.random.nextDouble() - 0.5) * 0.2;
                            double pz = entity.getZ() + (this.random.nextDouble() - 0.5) * 0.2;
                            double u = this.random.nextDouble();
                            double v = this.random.nextDouble();
                            double theta = u * 2.0 * Math.PI;
                            double phi = Math.acos(2.0 * v - 1.0);
                            double spd =
                                    (0.04 + this.random.nextDouble() * 0.08)
                                            * this.speed.get()
                                            * this.spread.get();
                            double pVx = spd * Math.sin(phi) * Math.cos(theta);
                            double pVy = spd * Math.sin(phi) * Math.sin(theta);
                            double pVz = spd * Math.cos(phi);
                            double swayOffset = this.random.nextDouble() * 360.0;
                            long maxAgeMs =
                                    (long)
                                            ((this.lifeTime.get() * 0.6
                                                            + this.random.nextDouble() * 0.3)
                                                    * 1000.0);
                            float pSize =
                                    (float)
                                            (this.size.get()
                                                    * 0.75
                                                    * (0.8 + this.random.nextDouble() * 0.4));
                            Particle3D particle =
                                    new Particle3D(
                                                    px,
                                                    py,
                                                    pz,
                                                    pVx,
                                                    pVy,
                                                    pVz,
                                                    swayOffset,
                                                    Math.max(200L, maxAgeMs),
                                                    pSize,
                                                    color,
                                                    type)
                                            .setPhysics(false);
                            this.particles.add(particle);
                        }
                    }
                }
            }
        }
    }

    private void handleWorld() {
        if (this.trigWorld.get() && mc.player != null && mc.world != null) {
            int worldTarget = this.count.get().intValue();
            long currentWorldCount = this.particles.stream().filter(p -> p.isWorldParticle).count();
            if (currentWorldCount < worldTarget) {
                List<ParticleType> types = this.getSelectedTypes();
                ParticleType type = ParticleSpawner.getRandomType(types, this.random);
                Vec3d pos = ParticleSpawner.findWorldSpawnPos(this.random, true);
                if (type != null && pos != null) {
                    pos = pos.add(0.0, 1.5 + this.random.nextDouble() * 5.0, 0.0);
                    double spd = 0.02 * this.speed.get();
                    double vy = (this.random.nextDouble() - 0.5) * spd;
                    double vx = (this.random.nextDouble() - 0.5) * spd;
                    double vz = (this.random.nextDouble() - 0.5) * spd;
                    Particle3D wp =
                            new Particle3D(
                                    pos.x,
                                    pos.y,
                                    pos.z,
                                    vx,
                                    vy,
                                    vz,
                                    this.random.nextDouble() * Math.PI * 2.0,
                                    (long) (this.lifeTime.get() * 1000.0 * 2.0),
                                    this.size.get().floatValue(),
                                    this.getParticleColor(),
                                    type);
                    wp.isWorldParticle = true;
                    wp.setPhysics(false);
                    this.particles.add(wp);
                }
            }
        }
    }

    private boolean isProjectile(Entity entity) {
        return entity != null && entity.isAlive() && entity != mc.player
                ? entity instanceof ProjectileEntity
                : false;
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (!this.particles.isEmpty() && mc.player != null) {
            long currentTime = System.currentTimeMillis();
            double dt = Math.min(0.1, (currentTime - this.lastRenderTime) / 1000.0);
            this.lastRenderTime = currentTime;

            for (Particle3D p : this.particles) {
                p.update(dt);
            }

            if (this.allocator == null) {
                this.allocator = new BufferAllocator(1048576);
                this.imm = VertexConsumerProvider.immediate(this.allocator);
            }

            try {
                ParticleRenderer.renderBatch(
                        event.getMatrixStack(),
                        this.imm,
                        this.particles,
                        "Уголки",
                        "Оба",
                        currentTime);
                this.imm.draw();
            } catch (Exception var8) {
                var8.printStackTrace();
            }
        }
    }
}
