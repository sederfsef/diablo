package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;

import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventUpdate;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@IModule(
        name = "FireFly",
        description = "Светлячки с тонким лазерным шлейфом вокруг игрока",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class FireFly extends Module {
    public final SliderSetting count = new SliderSetting("Количество", 25.0, 5.0, 120.0, 1.0);
    public final ModeSetting colorMode = new ModeSetting("Цвет", "Тема", "Тема", "Свой");
    public final HueSetting customColor =
            new HueSetting("Свой цвет", 40.0F).hidden(() -> !this.colorMode.is("Свой"));
    private static final float SPEED = 0.42F;
    private static final float SPAWN_RADIUS = 35.0F;
    private static final int TRAIL_LENGTH = 22;
    private static final Identifier GLOW_TEXTURE =
            Identifier.of("diadlo", "images/world/bloom.png");
    private static final RenderPipeline FIREFLY_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/firefly_glow"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer GLOW_LAYER =
            RenderLayer.of(
                    "firefly_glow",
                    RenderSetup.builder(FIREFLY_PIPELINE)
                            .expectedBufferSize(4096)
                            .translucent()
                            .texture("Sampler0", GLOW_TEXTURE)
                            .build());
    private final List<FireFly.FireFlyEntity> flies = new ArrayList<>();
    private final List<FireFly.GlowSpark> sparks = new ArrayList<>();
    private final Random random = new Random();
    private BufferAllocator allocator;
    private Immediate imm;

    public static int getThemeColor(int index) {
        int c1 = ThemeEditor.getColor(ThemeSettings.LOGO);
        int c2 = ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL);
        float ratio =
                (float) ((Math.sin(System.currentTimeMillis() / 800.0 + index * 0.2) + 1.0) * 0.5);
        return ColorUtil.interpolate(c1, c2, ratio);
    }

    public FireFly() {
        this.addSettings(this.count, this.colorMode, this.customColor);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flies.clear();
        this.sparks.clear();
        if (this.allocator != null) {
            this.allocator.close();
            this.allocator = null;
            this.imm = null;
        }
    }

    @EventInit
    public void onWorldChange(EventChangeWorld event) {
        this.flies.clear();
        this.sparks.clear();
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player != null && mc.world != null) {
            Vec3d playerPos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            float maxSpeed = 0.63F;
            boolean useTheme = this.colorMode.is("Тема");

            for (FireFly.FireFlyEntity f : this.flies) {
                int color = useTheme ? getThemeColor(f.idIndex) : this.customColor.getRGB();
                f.update(0.42F, maxSpeed, playerPos, this.sparks, color);
            }

            this.flies.removeIf(FireFly.FireFlyEntity::isFullyDead);

            for (FireFly.GlowSpark s : this.sparks) {
                s.update(0.05);
            }

            this.sparks.removeIf(FireFly.GlowSpark::isDead);
            int target = this.count.get().intValue();
            int activeCount = 0;

            for (FireFly.FireFlyEntity f : this.flies) {
                if (!f.isDying) {
                    activeCount++;
                }
            }

            if (activeCount > target) {
                for (FireFly.FireFlyEntity fx : this.flies) {
                    if (!fx.isDying) {
                        fx.startDying();
                        if (--activeCount <= target) {
                            break;
                        }
                    }
                }
            } else {
                while (activeCount < target) {
                    this.spawnFly(playerPos);
                    activeCount++;
                }
            }
        }
    }

    private void spawnFly(Vec3d playerPos) {
        double dist = this.random.nextDouble() * 27.0 + 5.0;
        double yaw = Math.toRadians(this.random.nextDouble() * 360.0);
        double pitch = Math.toRadians((this.random.nextDouble() - 0.5) * 60.0);
        double velX = -Math.sin(yaw) * Math.cos(pitch) * 0.42F;
        double velY = Math.sin(pitch) * 0.42F * 0.5;
        double velZ = Math.cos(yaw) * Math.cos(pitch) * 0.42F;
        int[] palette = new int[] {16766720, 16776960, 65280, 65535, 16738740, 16753920, 49151};
        int color = palette[this.random.nextInt(palette.length)];
        this.flies.add(
                new FireFly.FireFlyEntity(
                        playerPos.x - Math.sin(yaw) * dist,
                        playerPos.y + (this.random.nextDouble() - 0.3) * 6.0 + 1.0,
                        playerPos.z + Math.cos(yaw) * dist,
                        velX,
                        velY,
                        velZ,
                        color,
                        this.random.nextInt(100)));
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (mc.player != null
                && mc.world != null
                && (!this.flies.isEmpty() || !this.sparks.isEmpty())) {
            if (this.allocator == null) {
                this.allocator = new BufferAllocator(1048576);
                this.imm = VertexConsumerProvider.immediate(this.allocator);
            }

            Camera camera = mc.gameRenderer.getCamera();
            Vec3d camPos = camera.getCameraPos();
            float tickDelta = event.getTickDelta();
            boolean useTheme = this.colorMode.is("Тема");
            MatrixStack stack = event.getMatrixStack();
            stack.push();
            stack.translate(-camPos.x, -camPos.y, -camPos.z);
            Matrix4f globalMat = stack.peek().getPositionMatrix();
            VertexConsumer buf = this.imm.getBuffer(GLOW_LAYER);

            for (FireFly.FireFlyEntity fly : this.flies) {
                float alpha = fly.getAlpha();
                if (!(alpha <= 0.001F)) {
                    int segCount = fly.trailCount;
                    int baseColor =
                            useTheme ? getThemeColor(fly.idIndex) : this.customColor.getRGB();
                    if (segCount >= 2) {
                        double currX = fly.interpX(tickDelta);
                        double currY = fly.interpY(tickDelta);
                        double currZ = fly.interpZ(tickDelta);

                        for (int i = 0; i < segCount - 1; i++) {
                            double nextX = i == 0 ? fly.prevX : fly.getTrailX(i);
                            double nextY = i == 0 ? fly.prevY : fly.getTrailY(i);
                            double nextZ = i == 0 ? fly.prevZ : fly.getTrailZ(i);
                            float t1 = (float) i / segCount;
                            float t2 = (float) (i + 1) / segCount;
                            float w1 = 0.009F * (1.0F - t1);
                            float w2 = 0.009F * (1.0F - t2);
                            float a1 =
                                    i == 0
                                            ? 0.85F * alpha
                                            : (float) Math.pow(1.0F - t1, 2.5) * alpha;
                            float a2 = (float) Math.pow(1.0F - t2, 2.5) * alpha;
                            double dirX = nextX - currX;
                            double dirY = nextY - currY;
                            double dirZ = nextZ - currZ;
                            double lenSq = dirX * dirX + dirY * dirY + dirZ * dirZ;
                            if (!(lenSq < 1.0E-4)) {
                                double invLen = 1.0 / Math.sqrt(lenSq);
                                dirX *= invLen;
                                dirY *= invLen;
                                dirZ *= invLen;
                                double camDirX = currX - camPos.x;
                                double camDirY = currY - camPos.y;
                                double camDirZ = currZ - camPos.z;
                                double camLenInv =
                                        1.0
                                                / Math.sqrt(
                                                        camDirX * camDirX
                                                                + camDirY * camDirY
                                                                + camDirZ * camDirZ);
                                camDirX *= camLenInv;
                                camDirY *= camLenInv;
                                camDirZ *= camLenInv;
                                double sideX = dirY * camDirZ - dirZ * camDirY;
                                double sideY = dirZ * camDirX - dirX * camDirZ;
                                double sideZ = dirX * camDirY - dirY * camDirX;
                                int r = baseColor >> 16 & 0xFF;
                                int g = baseColor >> 8 & 0xFF;
                                int b = baseColor & 0xFF;
                                int c1 = MathHelper.clamp((int) (a1 * 255.0F), 0, 255);
                                int c2 = MathHelper.clamp((int) (a2 * 255.0F), 0, 255);
                                buf.vertex(
                                                globalMat,
                                                (float) (currX + sideX * w1),
                                                (float) (currY + sideY * w1),
                                                (float) (currZ + sideZ * w1))
                                        .texture(0.5F, 0.0F)
                                        .color(r, g, b, c1);
                                buf.vertex(
                                                globalMat,
                                                (float) (currX - sideX * w1),
                                                (float) (currY - sideY * w1),
                                                (float) (currZ - sideZ * w1))
                                        .texture(0.5F, 1.0F)
                                        .color(r, g, b, c1);
                                buf.vertex(
                                                globalMat,
                                                (float) (nextX - sideX * w2),
                                                (float) (nextY - sideY * w2),
                                                (float) (nextZ - sideZ * w2))
                                        .texture(0.5F, 1.0F)
                                        .color(r, g, b, c2);
                                buf.vertex(
                                                globalMat,
                                                (float) (nextX + sideX * w2),
                                                (float) (nextY + sideY * w2),
                                                (float) (nextZ + sideZ * w2))
                                        .texture(0.5F, 0.0F)
                                        .color(r, g, b, c2);
                                currX = nextX;
                                currY = nextY;
                                currZ = nextZ;
                            }
                        }
                    }
                }
            }

            for (FireFly.GlowSpark s : this.sparks) {
                float alpha = s.getAlpha();
                if (!(alpha <= 0.001F)) {
                    float currentSize = s.getCurrentSize();
                    if (!(currentSize <= 1.0E-4F)) {
                        double sx = s.interpX(tickDelta);
                        double sy = s.interpY(tickDelta);
                        double sz = s.interpZ(tickDelta);
                        stack.push();
                        stack.translate(sx, sy, sz);
                        stack.multiply(camera.getRotation());
                        Matrix4f mat = stack.peek().getPositionMatrix();
                        int sr = s.color >> 16 & 0xFF;
                        int sg = s.color >> 8 & 0xFF;
                        int sb = s.color & 0xFF;
                        emitQuad(
                                buf,
                                mat,
                                currentSize * 2.0F,
                                sr,
                                sg,
                                sb,
                                (int) (alpha * 0.45F * 255.0F));
                        emitQuad(
                                buf,
                                mat,
                                currentSize * 0.65F,
                                255,
                                255,
                                255,
                                (int) (alpha * 0.9F * 255.0F));
                        stack.pop();
                    }
                }
            }

            for (FireFly.FireFlyEntity flyx : this.flies) {
                float alpha = flyx.getAlpha();
                if (!(alpha <= 0.001F)) {
                    int baseColor =
                            useTheme ? getThemeColor(flyx.idIndex) : this.customColor.getRGB();
                    float p = flyx.pulseAlpha() * alpha;
                    double px = flyx.interpX(tickDelta);
                    double py = flyx.interpY(tickDelta);
                    double pz = flyx.interpZ(tickDelta);
                    stack.push();
                    stack.translate(px, py, pz);
                    stack.multiply(camera.getRotation());
                    Matrix4f mat = stack.peek().getPositionMatrix();
                    int fr = baseColor >> 16 & 0xFF;
                    int fg = baseColor >> 8 & 0xFF;
                    int fb = baseColor & 0xFF;
                    emitQuad(buf, mat, 0.7F, fr, fg, fb, (int) (p * 0.15F * 255.0F));
                    emitQuad(buf, mat, 0.3F, fr, fg, fb, (int) (p * 0.5F * 255.0F));
                    emitQuad(buf, mat, 0.12F, 255, 255, 255, (int) (p * 0.95F * 255.0F));
                    stack.pop();
                }
            }

            stack.pop();
            this.imm.draw();
        }
    }

    private static void emitQuad(
            VertexConsumer buf, Matrix4f mat, float size, int r, int g, int b, int a) {
        float h = size * 0.5F;
        int clampedA = MathHelper.clamp(a, 0, 255);
        buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 1.0F).color(r, g, b, clampedA);
        buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 1.0F).color(r, g, b, clampedA);
        buf.vertex(mat, h, h, 0.0F).texture(1.0F, 0.0F).color(r, g, b, clampedA);
        buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 0.0F).color(r, g, b, clampedA);
    }

    private static class FireFlyEntity {
        double x;
        double y;
        double z;
        double prevX;
        double prevY;
        double prevZ;
        double velX;
        double velY;
        double velZ;
        double targetVelX;
        double targetVelY;
        double targetVelZ;
        final int baseRandomColor;
        final int idIndex;
        final long spawnTime = System.currentTimeMillis();
        final long maxLifeTime;
        long lastDirectionChange = System.currentTimeMillis();
        final double[] trailX = new double[22];
        final double[] trailY = new double[22];
        final double[] trailZ = new double[22];
        int trailHead = 0;
        int trailCount = 0;
        boolean isDying = false;
        long deathStartTime = 0L;
        final Random rng = new Random();

        FireFlyEntity(
                double x,
                double y,
                double z,
                double velX,
                double velY,
                double velZ,
                int baseRandomColor,
                int idIndex) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.velX = this.targetVelX = velX;
            this.velY = this.targetVelY = velY;
            this.velZ = this.targetVelZ = velZ;
            this.baseRandomColor = baseRandomColor & 16777215 | 0xFF000000;
            this.idIndex = idIndex;
            this.maxLifeTime = 10000 + this.rng.nextInt(7000);
        }

        void startDying() {
            if (!this.isDying) {
                this.isDying = true;
                this.deathStartTime = System.currentTimeMillis();
            }
        }

        void update(
                float speedMult,
                float maxSpeed,
                Vec3d playerPos,
                List<FireFly.GlowSpark> sparks,
                int color) {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            long now = System.currentTimeMillis();
            if (!this.isDying) {
                double dx = this.x - playerPos.x;
                double dy = this.y - playerPos.y;
                double dz = this.z - playerPos.z;
                if (dx * dx + dy * dy + dz * dz > 3600.0
                        || now - this.spawnTime > this.maxLifeTime) {
                    this.startDying();
                }
            }

            if (now - this.lastDirectionChange > 1500 + this.rng.nextInt(1500)) {
                double angle = Math.toRadians(this.rng.nextDouble() * 360.0);
                double pitch = Math.toRadians((this.rng.nextDouble() - 0.5) * 40.0);
                this.targetVelX = -Math.sin(angle) * Math.cos(pitch) * speedMult;
                this.targetVelY = Math.sin(pitch) * speedMult * 0.3;
                this.targetVelZ = Math.cos(angle) * Math.cos(pitch) * speedMult;
                this.lastDirectionChange = now;
            }

            double dx = playerPos.x - this.x;
            double dy = playerPos.y + 1.0 - this.y;
            double dz = playerPos.z - this.z;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > 1225.0) {
                double dist = Math.sqrt(distSq);
                this.targetVelX += dx / dist * speedMult * 0.15;
                this.targetVelY += dy / dist * speedMult * 0.15;
                this.targetVelZ += dz / dist * speedMult * 0.15;
            }

            double lerpF = 0.025;
            this.velX = this.velX + (this.targetVelX - this.velX) * lerpF;
            this.velY = this.velY + (this.targetVelY - this.velY) * lerpF;
            this.velZ = this.velZ + (this.targetVelZ - this.velZ) * lerpF;
            double wobble = 0.025;
            this.velX = this.velX + (this.rng.nextDouble() - 0.5) * wobble;
            this.velY = this.velY + (this.rng.nextDouble() - 0.5) * wobble;
            this.velZ = this.velZ + (this.rng.nextDouble() - 0.5) * wobble;
            this.velX = MathHelper.clamp(this.velX, -maxSpeed, maxSpeed);
            this.velY = MathHelper.clamp(this.velY, -maxSpeed, maxSpeed);
            this.velZ = MathHelper.clamp(this.velZ, -maxSpeed, maxSpeed);
            this.x = this.x + this.velX;
            this.y = this.y + this.velY;
            this.z = this.z + this.velZ;
            this.trailX[this.trailHead] = this.x;
            this.trailY[this.trailHead] = this.y;
            this.trailZ[this.trailHead] = this.z;
            this.trailHead = (this.trailHead + 1) % 22;
            if (this.trailCount < 22) {
                this.trailCount++;
            }

            if (!this.isDying && this.rng.nextFloat() < 0.7F) {
                double svx = (this.rng.nextDouble() - 0.5) * 0.03 - this.velX * 0.08;
                double svy = (this.rng.nextDouble() - 0.5) * 0.03 - this.velY * 0.08;
                double svz = (this.rng.nextDouble() - 0.5) * 0.03 - this.velZ * 0.08;
                float size = 0.06F + this.rng.nextFloat() * 0.08F;
                long life = 500 + this.rng.nextInt(500);
                sparks.add(
                        new FireFly.GlowSpark(
                                this.x, this.y, this.z, svx, svy, svz, size, color, life));
            }

            if (!this.isDying && this.trailCount > 2) {
                int sparkCount = 2 + this.rng.nextInt(3);

                for (int s = 0; s < sparkCount; s++) {
                    int i1 = this.rng.nextInt(this.trailCount);
                    int i2 = (i1 + 1) % this.trailCount;
                    double lerpFactor = this.rng.nextDouble();
                    double tx = MathHelper.lerp(lerpFactor, this.getTrailX(i1), this.getTrailX(i2));
                    double ty = MathHelper.lerp(lerpFactor, this.getTrailY(i1), this.getTrailY(i2));
                    double tz = MathHelper.lerp(lerpFactor, this.getTrailZ(i1), this.getTrailZ(i2));
                    double angle = this.rng.nextDouble() * Math.PI * 2.0;
                    double pitch = (this.rng.nextDouble() - 0.5) * Math.PI;
                    double sparkSpeed = 0.015 + this.rng.nextDouble() * 0.035;
                    double svx = Math.cos(angle) * Math.cos(pitch) * sparkSpeed;
                    double svy = Math.sin(pitch) * sparkSpeed;
                    double svz = Math.sin(angle) * Math.cos(pitch) * sparkSpeed;
                    float sparkSize = 0.05F + this.rng.nextFloat() * 0.07F;
                    long life = 450 + this.rng.nextInt(550);
                    sparks.add(
                            new FireFly.GlowSpark(
                                    tx, ty, tz, svx, svy, svz, sparkSize, color, life));
                }
            }
        }

        boolean isFullyDead() {
            return this.isDying && System.currentTimeMillis() - this.deathStartTime >= 1000L;
        }

        double interpX(float td) {
            return MathHelper.lerp(td, this.prevX, this.x);
        }

        double interpY(float td) {
            return MathHelper.lerp(td, this.prevY, this.y);
        }

        double interpZ(float td) {
            return MathHelper.lerp(td, this.prevZ, this.z);
        }

        float getAlpha() {
            long now = System.currentTimeMillis();
            if (this.isDying) {
                float fade = 1.0F - (float) (now - this.deathStartTime) / 1000.0F;
                return MathHelper.clamp(fade, 0.0F, 1.0F);
            } else {
                long age = now - this.spawnTime;
                return age < 1000L ? (float) age / 1000.0F : 1.0F;
            }
        }

        float pulseAlpha() {
            return (float)
                    (0.9 + 0.1 * Math.sin((System.currentTimeMillis() - this.spawnTime) / 140.0));
        }

        double getTrailX(int i) {
            return this.trailX[(this.trailHead - 1 - i + 22) % 22];
        }

        double getTrailY(int i) {
            return this.trailY[(this.trailHead - 1 - i + 22) % 22];
        }

        double getTrailZ(int i) {
            return this.trailZ[(this.trailHead - 1 - i + 22) % 22];
        }
    }

    private static class GlowSpark {
        double x;
        double y;
        double z;
        double prevX;
        double prevY;
        double prevZ;
        double vx;
        double vy;
        double vz;
        final long spawnTime = System.currentTimeMillis();
        final long maxAge;
        final float baseSize;
        final int color;

        GlowSpark(
                double x,
                double y,
                double z,
                double vx,
                double vy,
                double vz,
                float baseSize,
                int color,
                long maxAge) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.baseSize = baseSize;
            this.color = color & 16777215 | 0xFF000000;
            this.maxAge = maxAge;
        }

        void update(double dt) {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.x = this.x + this.vx * dt * 20.0;
            this.y = this.y + this.vy * dt * 20.0;
            this.z = this.z + this.vz * dt * 20.0;
            this.vy += 6.0E-4 * dt * 20.0;
            double damping = Math.pow(0.91, dt * 20.0);
            this.vx *= damping;
            this.vy *= damping;
            this.vz *= damping;
        }

        boolean isDead() {
            return System.currentTimeMillis() - this.spawnTime >= this.maxAge;
        }

        float getProgress() {
            long age = System.currentTimeMillis() - this.spawnTime;
            return MathHelper.clamp((float) age / (float) this.maxAge, 0.0F, 1.0F);
        }

        float getAlpha() {
            float p = this.getProgress();
            if (!(p <= 0.0F) && !(p >= 1.0F)) {
                float fadeIn = MathHelper.clamp(p / 0.15F, 0.0F, 1.0F);
                float fadeOut = 1.0F - p;
                return fadeIn * fadeOut * fadeOut;
            } else {
                return 0.0F;
            }
        }

        float getCurrentSize() {
            float p = this.getProgress();
            return this.baseSize * (float) Math.sin(p * Math.PI);
        }

        double interpX(float td) {
            return MathHelper.lerp(td, this.prevX, this.x);
        }

        double interpY(float td) {
            return MathHelper.lerp(td, this.prevY, this.y);
        }

        double interpZ(float td) {
            return MathHelper.lerp(td, this.prevZ, this.z);
        }
    }
}
