package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;

import diadlo.event.EventInit;
import diadlo.event.entity.EntityDeathEvent;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventUpdate;
import diadlo.event.player.AttackEvent;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

@IModule(
        name = "KillEffect",
        description = "Отображает эффект молнии или частицы при смерти игрока",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class KillEffect extends Module {
    private static final Identifier BLOOM_TEXTURE =
            Identifier.of("diadlo", "textures/particle/bloom.png");
    private static final Random RANDOM = new Random();
    private static final RenderPipeline KILL_EFFECT_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(
                                    Identifier.of(
                                            "diadlo", "pipeline/world/kill_effects_rockstar"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    public final ModeSetting mode = new ModeSetting("Режим", "Частицы", "Молния", "Частицы", "Искры", "Импульс");
    public final ModeSetting particlePhysics =
            new ModeSetting("Физика частиц", "Разлет", "Гравитация", "Разлет")
                    .hidden(() -> !this.mode.is("Частицы"));
    public final ModeSetting colorMode = new ModeSetting("Цвет", "Тема", "Тема", "Свой");
    public final HueSetting customColor =
            new HueSetting("Свой цвет", 40.0F).hidden(() -> !this.colorMode.is("Свой"));
    private final List<KillEffect.LightningEffect> lightningList = new CopyOnWriteArrayList<>();
    private final List<KillEffect.ParticleEffect> particleList = new CopyOnWriteArrayList<>();
    private final Map<Integer, KillEffect.TrackedTarget> trackedTargets = new HashMap<>();
    private final Set<Integer> handledDeathIds = new HashSet<>();
    private BufferAllocator bufferAllocator = null;

    public KillEffect() {
        this.addSettings(this.mode, this.particlePhysics, this.colorMode, this.customColor);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.lightningList.clear();
        this.particleList.clear();
        this.trackedTargets.clear();
        this.handledDeathIds.clear();
        if (this.bufferAllocator != null) {
            this.bufferAllocator.close();
            this.bufferAllocator = null;
        }
    }

    private int getColor() {
        return this.colorMode.is("Тема")
                ? ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL)
                : this.customColor.getRGB();
    }

    @EventInit
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity != null
                && entity != mc.player
                && !entity.isRemoved()
                && !(entity instanceof ArmorStandEntity)
                && !this.handledDeathIds.contains(entity.getId())) {
            this.handledDeathIds.add(entity.getId());
            this.spawnEffectForEntity(entity);
        }
    }

    @EventInit
    public void onAttack(AttackEvent event) {
        if (mc.world != null && mc.player != null) {
            Entity target = event.getTarget();
            if (target instanceof LivingEntity living
                    && target != mc.player
                    && !(target instanceof ArmorStandEntity)) {
                this.trackedTargets.put(
                        target.getId(),
                        new KillEffect.TrackedTarget(
                                new Vec3d(target.getX(), target.getY(), target.getZ()),
                                living.getHeight(),
                                living.getWidth(),
                                living.getBodyYaw(),
                                System.currentTimeMillis()));
            }
        }
    }

    @EventInit
    public void onWorldChange(EventChangeWorld event) {
        this.lightningList.clear();
        this.particleList.clear();
        this.trackedTargets.clear();
        this.handledDeathIds.clear();
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.world != null && mc.player != null) {
            long now = System.currentTimeMillis();
            Iterator<Entry<Integer, KillEffect.TrackedTarget>> it =
                    this.trackedTargets.entrySet().iterator();

            while (it.hasNext()) {
                Entry<Integer, KillEffect.TrackedTarget> entry = it.next();
                int entityId = entry.getKey();
                KillEffect.TrackedTarget data = entry.getValue();
                if (now - data.lastAttackTime > 3000L) {
                    it.remove();
                } else {
                    Entity target = mc.world.getEntityById(entityId);
                    if (target == null) {
                        if (data.pos != null && !this.handledDeathIds.contains(entityId)) {
                            this.handledDeathIds.add(entityId);
                            this.spawnEffectAt(data.pos, data.height, data.width, data.bodyYaw);
                        }

                        it.remove();
                    } else {
                        boolean isDead = false;
                        if (target instanceof LivingEntity living) {
                            if (living.getHealth() <= 0.0F
                                    || !living.isAlive()
                                    || living.deathTime > 0) {
                                isDead = true;
                            }
                        } else if (!target.isAlive()) {
                            isDead = true;
                        }

                        if (isDead) {
                            if (data.pos != null && !this.handledDeathIds.contains(entityId)) {
                                this.handledDeathIds.add(entityId);
                                this.spawnEffectAt(data.pos, data.height, data.width, data.bodyYaw);
                            }

                            it.remove();
                        } else {
                            data.pos = new Vec3d(target.getX(), target.getY(), target.getZ());
                            data.height = target.getHeight();
                            data.width = target.getWidth();
                            if (target instanceof LivingEntity livingx) {
                                data.bodyYaw = livingx.getBodyYaw();
                            }
                        }
                    }
                }
            }

            if (this.handledDeathIds.size() > 100) {
                this.handledDeathIds.clear();
            }
        }
    }

    private void spawnEffectForEntity(LivingEntity entity) {
        this.spawnEffectAt(new Vec3d(entity.getX(), entity.getY(), entity.getZ()),
                entity.getHeight(), entity.getWidth(), entity.getBodyYaw());
    }

    private void spawnEffectAt(Vec3d pos, float height, float width, float bodyYaw) {
        int col = this.getColor();
        if (mc.world == null) return;
        if (this.mode.is("Частицы")) { this.spawnEntityParticles(pos, height, width, bodyYaw, col); return; }
        if (mode.is("Молния")) {
            mc.world.addParticleClient(net.minecraft.particle.TintedParticleEffect.create(net.minecraft.particle.ParticleTypes.FLASH, col), pos.x, pos.y + height * 0.5, pos.z, 0, 0, 0);
            for (int i = 0; i < 36; i++) {
                double y = height * i / 35.0;
                mc.world.addParticleClient(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK,
                    pos.x + Math.sin(i * 1.8) * 0.11, pos.y + y, pos.z + Math.cos(i * 1.5) * 0.11,
                    0, 0.02, 0);
            }
        } else if (mode.is("Искры")) {
            for (int i = 0; i < 30; i++) {
                double angle = RANDOM.nextDouble() * Math.PI * 2, velocity = 0.1 + RANDOM.nextDouble() * 0.12;
                mc.world.addParticleClient(net.minecraft.particle.ParticleTypes.FIREWORK, pos.x, pos.y + height * 0.5, pos.z,
                        Math.cos(angle) * velocity, 0.05 + RANDOM.nextDouble() * 0.14, Math.sin(angle) * velocity);
            }
        } else if (mode.is("Импульс")) {
            for (int i = 0; i < 48; i++) {
                double angle = i * Math.PI * 2 / 48;
                mc.world.addParticleClient(net.minecraft.particle.ParticleTypes.CLOUD,
                    pos.x + Math.cos(angle) * 0.35, pos.y + 0.1, pos.z + Math.sin(angle) * 0.35,
                    Math.cos(angle) * 0.16, 0.01, Math.sin(angle) * 0.16);
            }
        }
    }

    private void spawnEntityParticles(
            Vec3d pos, float height, float width, float bodyYaw, int col) {
        float yawRad = (float) Math.toRadians(-bodyYaw + 90.0F);
        boolean isGravity = this.particlePhysics.is("Гравитация");
        int total = 100;
        float headY = height - 0.2F;
        float headRadius = width * 0.4F;
        this.spawnHeadParticles(
                pos.add(0.0, headY, 0.0), headRadius, total / 10, yawRad, col, isGravity);
        float torsoTop = height * 0.85F;
        float torsoBottom = height * 0.4F;
        float torsoW = width * 0.4F;
        float torsoD = width * 0.2F;
        this.spawnTorsoParticles(
                pos, torsoBottom, torsoTop, torsoW, torsoD, yawRad, total / 4, col, isGravity);
        float armH = height * 0.4F;
        float armW = width * 0.15F;

        for (int side = -1; side <= 1; side += 2) {
            Vec3d offset =
                    new Vec3d(
                            Math.sin(yawRad) * width * 0.5 * side,
                            height * 0.75F,
                            Math.cos(yawRad) * width * 0.5 * side);
            this.spawnLimbParticles(pos.add(offset), armH, armW, yawRad, total / 8, col, isGravity);
        }

        float legH = height * 0.45F;
        float legW = width * 0.15F;

        for (int side = -1; side <= 1; side += 2) {
            Vec3d offset =
                    new Vec3d(
                            Math.sin(yawRad) * width * 0.15F * side,
                            height * 0.4F,
                            Math.cos(yawRad) * width * 0.15F * side);
            this.spawnLimbParticles(pos.add(offset), legH, legW, yawRad, total / 6, col, isGravity);
        }
    }

    private void spawnHeadParticles(
            Vec3d center, float radius, int count, float yaw, int col, boolean gravity) {
        for (int i = 0; i < count; i++) {
            float phi = RANDOM.nextFloat() * (float) Math.PI * 2.0F;
            float theta = (float) Math.acos(2.0F * RANDOM.nextFloat() - 1.0F);
            float r = radius * (float) Math.cbrt(RANDOM.nextFloat());
            float rx = r * (float) (Math.sin(theta) * Math.cos(phi));
            float ry = r * (float) (Math.sin(theta) * Math.sin(phi));
            float rz = r * (float) Math.cos(theta);
            float speed = gravity ? 0.02F : 0.008F;
            float vx = (RANDOM.nextFloat() - 0.5F) * speed;
            float vy =
                    gravity
                            ? 0.03F + RANDOM.nextFloat() * 0.04F
                            : (RANDOM.nextFloat() - 0.5F) * 0.008F;
            float vz = (RANDOM.nextFloat() - 0.5F) * speed;
            this.particleList.add(
                    new KillEffect.ParticleEffect(center, rx, ry, rz, vx, vy, vz, col, gravity));
        }
    }

    private void spawnTorsoParticles(
            Vec3d base,
            float minY,
            float maxY,
            float halfW,
            float halfD,
            float yaw,
            int count,
            int col,
            boolean gravity) {
        for (int i = 0; i < count; i++) {
            float localX = (RANDOM.nextFloat() - 0.5F) * halfW * 2.0F;
            float localY = minY + RANDOM.nextFloat() * (maxY - minY);
            float localZ = (RANDOM.nextFloat() - 0.5F) * halfD * 2.0F;
            float rx = (float) (localX * Math.cos(yaw) - localZ * Math.sin(yaw));
            float rz = (float) (localX * Math.sin(yaw) + localZ * Math.cos(yaw));
            float speed = gravity ? 0.025F : 0.01F;
            float vx = (RANDOM.nextFloat() - 0.5F) * speed;
            float vy =
                    gravity
                            ? 0.04F + RANDOM.nextFloat() * 0.05F
                            : (RANDOM.nextFloat() - 0.5F) * 0.01F;
            float vz = (RANDOM.nextFloat() - 0.5F) * speed;
            this.particleList.add(
                    new KillEffect.ParticleEffect(base, rx, localY, rz, vx, vy, vz, col, gravity));
        }
    }

    private void spawnLimbParticles(
            Vec3d base, float length, float halfW, float yaw, int count, int col, boolean gravity) {
        for (int i = 0; i < count; i++) {
            float t = RANDOM.nextFloat();
            float localX = (RANDOM.nextFloat() - 0.5F) * halfW * 2.0F;
            float localY = -t * length;
            float localZ = (RANDOM.nextFloat() - 0.5F) * halfW * 2.0F;
            float speed = gravity ? 0.018F : 0.006F;
            float vx = (RANDOM.nextFloat() - 0.5F) * speed;
            float vy =
                    gravity
                            ? 0.025F + RANDOM.nextFloat() * 0.035F
                            : (RANDOM.nextFloat() - 0.5F) * 0.006F;
            float vz = (RANDOM.nextFloat() - 0.5F) * speed;
            this.particleList.add(
                    new KillEffect.ParticleEffect(
                            base, localX, localY, localZ, vx, vy, vz, col, gravity));
        }
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if ((!this.lightningList.isEmpty() || !this.particleList.isEmpty())
                && mc.world != null
                && mc.gameRenderer != null) {
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            MatrixStack matrices = event.getMatrixStack();
            if (this.bufferAllocator == null) {
                this.bufferAllocator = new BufferAllocator(262144);
            }

            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            RenderLayer renderLayer =
                    RenderLayer.of(
                            BLOOM_TEXTURE.toString(),
                            RenderSetup.builder(KILL_EFFECT_PIPELINE)
                                    .expectedBufferSize(8192)
                                    .translucent()
                                    .texture("Sampler0", BLOOM_TEXTURE)
                                    .build());
            VertexConsumer buffer = immediate.getBuffer(renderLayer);

            for (KillEffect.ParticleEffect particle : this.particleList) {
                if (!particle.isDead()) {
                    particle.update(mc);
                    float fade = particle.getFade();
                    if (!(fade <= 0.001F)) {
                        int col = particle.color;
                        int r = col >> 16 & 0xFF;
                        int g = col >> 8 & 0xFF;
                        int b = col & 0xFF;
                        int aCore = MathHelper.clamp((int) (229.5F * fade), 0, 255);
                        this.renderBillboard(
                                buffer,
                                matrices,
                                camera,
                                cameraPos,
                                particle.x,
                                particle.y,
                                particle.z,
                                0.1F,
                                0.1F,
                                r,
                                g,
                                b,
                                aCore);
                        int aGlow = MathHelper.clamp((int) (38.25F * fade), 0, 255);
                        this.renderBillboard(
                                buffer,
                                matrices,
                                camera,
                                cameraPos,
                                particle.x,
                                particle.y,
                                particle.z,
                                0.5F,
                                0.5F,
                                r,
                                g,
                                b,
                                aGlow);
                    }
                }
            }

            this.particleList.removeIf(KillEffect.ParticleEffect::isDead);

            for (KillEffect.LightningEffect lightning : this.lightningList) {
                float alpha = lightning.getAlpha();
                if (!(alpha <= 0.001F)) {
                    int col = lightning.color;
                    int r = col >> 16 & 0xFF;
                    int g = col >> 8 & 0xFF;
                    int b = col & 0xFF;
                    int a = MathHelper.clamp((int) (255.0F * alpha * 0.4F), 0, 255);

                    for (Vec3d seg : lightning.segments) {
                        float size = 0.14F;
                        this.renderBillboard(
                                buffer, matrices, camera, cameraPos, seg.x, seg.y, seg.z, size,
                                size, r, g, b, a);
                    }
                }
            }

            this.lightningList.removeIf(KillEffect.LightningEffect::isDead);
            immediate.draw();
        }
    }

    private void renderBillboard(
            VertexConsumer buffer,
            MatrixStack matrices,
            Camera camera,
            Vec3d cameraPos,
            double x,
            double y,
            double z,
            float w,
            float h,
            int r,
            int g,
            int b,
            int a) {
        matrices.push();
        matrices.translate(x - cameraPos.x, y - cameraPos.y, z - cameraPos.z);
        matrices.multiply(camera.getRotation());
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float hw = w * 0.5F;
        float hh = h * 0.5F;
        buffer.vertex(mat, -hw, -hh, 0.0F).texture(0.0F, 0.0F).color(r, g, b, a);
        buffer.vertex(mat, -hw, hh, 0.0F).texture(0.0F, 1.0F).color(r, g, b, a);
        buffer.vertex(mat, hw, hh, 0.0F).texture(1.0F, 1.0F).color(r, g, b, a);
        buffer.vertex(mat, hw, -hh, 0.0F).texture(1.0F, 0.0F).color(r, g, b, a);
        matrices.pop();
    }

    static class LightningEffect {
        final Vec3d startPos;
        final int color;
        boolean alive = true;
        final long spawnTime = System.currentTimeMillis();
        long fadeStartTime = 0L;
        final List<Vec3d> segments = new ArrayList<>();

        LightningEffect(Vec3d startPos, int color) {
            this.startPos = startPos;
            this.color = color;
            Vec3d curr = startPos.add(0.0, 3.0, 0.0);

            for (int i = 0; i < 24; i++) {
                float dx = (KillEffect.RANDOM.nextFloat() - 0.5F) * 0.12F;
                float dz = (KillEffect.RANDOM.nextFloat() - 0.5F) * 0.12F;
                curr = curr.add(dx, -0.125, dz);
                this.segments.add(curr);
            }
        }

        float getAlpha() {
            long now = System.currentTimeMillis();
            if (this.alive) {
                float progress =
                        MathHelper.clamp((float) (now - this.spawnTime) / 300.0F, 0.0F, 1.0F);
                if (progress >= 1.0F) {
                    this.alive = false;
                    this.fadeStartTime = now;
                }

                return progress;
            } else {
                float fade =
                        1.0F
                                - MathHelper.clamp(
                                        (float) (now - this.fadeStartTime) / 500.0F, 0.0F, 1.0F);
                return Math.max(0.0F, fade);
            }
        }

        boolean isDead() {
            return !this.alive && System.currentTimeMillis() - this.fadeStartTime > 500L;
        }
    }

    static class ParticleEffect {
        double x;
        double y;
        double z;
        float vx;
        float vy;
        float vz;
        long startTime;
        long lastTime;
        long maxLifetime;
        boolean gravity;
        float gravityAccel;
        float friction;
        int color;

        ParticleEffect(
                Vec3d origin,
                float ox,
                float oy,
                float oz,
                float vx,
                float vy,
                float vz,
                int color,
                boolean gravity) {
            this.x = origin.x + ox;
            this.y = origin.y + oy;
            this.z = origin.z + oz;
            this.color = color;
            this.startTime = System.currentTimeMillis();
            this.lastTime = this.startTime;
            this.gravity = gravity;
            this.gravityAccel = 0.005F + KillEffect.RANDOM.nextFloat() * 0.005F;
            this.maxLifetime = 1500L + KillEffect.RANDOM.nextInt(1500);
            this.friction = gravity ? 0.999F : 0.995F;
            float speedScale = gravity ? 0.04F : 0.03F;
            this.vx = (KillEffect.RANDOM.nextFloat() - 0.5F) * speedScale + vx;
            this.vy =
                    (gravity
                                    ? 0.025F + KillEffect.RANDOM.nextFloat() * 0.035F
                                    : (KillEffect.RANDOM.nextFloat() - 0.5F) * 0.03F)
                            + vy;
            this.vz = (KillEffect.RANDOM.nextFloat() - 0.5F) * speedScale + vz;
        }

        void update(MinecraftClient mc) {
            long now = System.currentTimeMillis();
            float dt = Math.min(5.0F, (float) (now - this.lastTime) / 16.67F);
            this.lastTime = now;
            if (this.gravity) {
                this.vy = this.vy - this.gravityAccel * dt;
            }

            float decay = (float) Math.pow(this.friction, dt);
            this.vx *= decay;
            this.vy *= decay;
            this.vz *= decay;
            double nx = this.x + this.vx * dt;
            double ny = this.y + this.vy * dt;
            double nz = this.z + this.vz * dt;
            if (this.gravity && mc.world != null) {
                BlockPos bpY = BlockPos.ofFloored(this.x, ny - 0.05, this.z);
                if (!mc.world.getBlockState(bpY).isAir()) {
                    this.vy = -this.vy * 0.5F;
                    ny = this.y;
                }

                BlockPos bpX = BlockPos.ofFloored(nx, this.y, this.z);
                if (!mc.world.getBlockState(bpX).isAir()) {
                    this.vx = -this.vx * 0.5F;
                    nx = this.x;
                }

                BlockPos bpZ = BlockPos.ofFloored(this.x, this.y, nz);
                if (!mc.world.getBlockState(bpZ).isAir()) {
                    this.vz = -this.vz * 0.5F;
                    nz = this.z;
                }
            }

            if (Math.abs(this.vy) <= 1.0E-4F) {
                this.vx = 0.0F;
                this.vz = 0.0F;
            }

            this.x = nx;
            this.y = ny;
            this.z = nz;
        }

        boolean isDead() {
            return System.currentTimeMillis() - this.startTime > this.maxLifetime;
        }

        float getFade() {
            float progress =
                    MathHelper.clamp(
                            (float) (System.currentTimeMillis() - this.startTime)
                                    / (float) this.maxLifetime,
                            0.0F,
                            1.0F);
            return 1.0F - progress;
        }
    }

    private static class TrackedTarget {
        Vec3d pos;
        float height;
        float width;
        float bodyYaw;
        long lastAttackTime;

        TrackedTarget(Vec3d pos, float height, float width, float bodyYaw, long lastAttackTime) {
            this.pos = pos;
            this.height = height;
            this.width = width;
            this.bodyYaw = bodyYaw;
            this.lastAttackTime = lastAttackTime;
        }
    }
}
