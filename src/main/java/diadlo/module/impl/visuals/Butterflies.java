package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.GrassBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.MossBlock;
import net.minecraft.block.ShortPlantBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap.Type;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import diadlo.event.EventInit;
import diadlo.event.player.EventMotion;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.other.TimerUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

@IModule(
        name = "Butterflies",
        description = "3D полупрозрачные бабочки в цветах темы клиента, летающие над землёй",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Butterflies extends Module {
    private static final Identifier GLOW_BLOOM =
            Identifier.of("diadlo", "images/world/pt/dashbloom.png");
    private static final Identifier GLOW_SAMPLE =
            Identifier.of("diadlo", "images/world/pt/dashbloomsample.png");
    private static final RenderPipeline COLOR_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "butterflies_color"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderPipeline GLOW_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "butterflies_glow"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer COLOR_LAYER =
            RenderLayer.of(
                    "butterflies_color",
                    RenderSetup.builder(COLOR_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .build());
    private static final RenderLayer GLOW_BLOOM_LAYER =
            RenderLayer.of(
                    "butterflies_glow_bloom",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(8192)
                            .translucent()
                            .texture("Sampler0", GLOW_BLOOM)
                            .build());
    private static final RenderLayer GLOW_SAMPLE_LAYER =
            RenderLayer.of(
                    "butterflies_glow_sample",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(8192)
                            .translucent()
                            .texture("Sampler0", GLOW_SAMPLE)
                            .build());
    public static final SliderSetting count =
            new SliderSetting("Количество", 20.0, 5.0, 60.0, 1.0, false);
    public static final SliderSetting size = new SliderSetting("Размер", 1.2, 0.5, 2.5, 0.1, false);
    public static final SliderSetting speed =
            new SliderSetting("Скорость полёта", 1.0, 0.3, 2.5, 0.05, false);
    public static final ModeSetting colorMode = new ModeSetting("Цвет", "Тема", "Тема", "Свой");
    public static final HueSetting customColor =
            new HueSetting("Свой цвет", 60.0F, 0.85F, 1.0F).hidden(() -> !colorMode.is("Свой"));
    public static final BooleanSetting bloom = new BooleanSetting("Свечение (Glow)", false);
    public static final BooleanSetting pollen = new BooleanSetting("Пыльца при взлёте", false);
    private final List<Butterflies.Butterfly> butterflies = new ArrayList<>();
    private final List<Butterflies.PollenDust> pollenParticles = new ArrayList<>();
    private final TimerUtil.satosTime spawnTimer = new TimerUtil.satosTime();
    private final Random random = new Random();
    private BufferAllocator allocator;
    private Immediate imm;
    private static final float[][] BF_FOREWING_OUTER =
            new float[][] {
                {0.0F, -0.007F},
                {0.012F, -0.015F},
                {0.026F, -0.024F},
                {0.04F, -0.031F},
                {0.052F, -0.033F},
                {0.06F, -0.027F},
                {0.061F, -0.018F},
                {0.056F, -0.008F},
                {0.048F, 0.001F},
                {0.038F, 0.007F},
                {0.027F, 0.01F},
                {0.014F, 0.007F},
                {0.0F, 0.001F}
            };
    private static final float[][] BF_HINDWING_OUTER =
            new float[][] {
                {0.0F, 0.002F},
                {0.014F, 0.007F},
                {0.027F, 0.014F},
                {0.037F, 0.022F},
                {0.04F, 0.03F},
                {0.035F, 0.038F},
                {0.024F, 0.042F},
                {0.011F, 0.036F},
                {0.0F, 0.018F}
            };
    private static final float[] COS8 = new float[8];
    private static final float[] SIN8 = new float[8];

    public Butterflies() {
        this.addSettings(count, size, speed, colorMode, customColor);
    }

    @Override
    public void onDisable() {
        this.butterflies.clear();
        this.pollenParticles.clear();
        if (this.allocator != null) {
            this.allocator.close();
            this.allocator = null;
            this.imm = null;
        }

        super.onDisable();
    }

    @EventInit
    public void onMotion(EventMotion event) {
        if (mc.player != null && mc.world != null) {
            int desiredCount = count.get().intValue();
            Vec3d playerPos = mc.player.getEntityPos();

            while (this.butterflies.size() > desiredCount) {
                this.butterflies.remove(0);
            }

            if (this.butterflies.size() < desiredCount
                    && (this.butterflies.isEmpty() || this.spawnTimer.hasReached(140L))) {
                this.spawnButterfly(mc.world, playerPos);
                this.spawnTimer.reset();
            }

            Iterator<Butterflies.Butterfly> bIter = this.butterflies.iterator();

            while (bIter.hasNext()) {
                Butterflies.Butterfly b = bIter.next();
                b.update(mc.world, playerPos, this.pollenParticles);
                if (b.isDead(playerPos)) {
                    bIter.remove();
                }
            }

            Iterator<Butterflies.PollenDust> pIter = this.pollenParticles.iterator();

            while (pIter.hasNext()) {
                Butterflies.PollenDust p = pIter.next();
                p.update();
                if (p.isDead()) {
                    pIter.remove();
                }
            }
        } else {
            this.butterflies.clear();
            this.pollenParticles.clear();
        }
    }

    private void spawnButterfly(ClientWorld world, Vec3d playerPos) {
        BlockPos foliagePos = this.findFoliageSpot(world, playerPos, 3.5, 20.0);
        if (foliagePos != null) {
            double sx = foliagePos.getX() + 0.5 + (this.random.nextDouble() - 0.5) * 0.4;
            double sy = foliagePos.getY() + 0.12;
            double sz = foliagePos.getZ() + 0.5 + (this.random.nextDouble() - 0.5) * 0.4;
            this.butterflies.add(new Butterflies.Butterfly(sx, sy, sz, this.butterflies.size()));
        }
    }

    private BlockPos findFoliageSpot(ClientWorld world, Vec3d playerPos, double minR, double maxR) {
        if (world == null) {
            return null;
        } else {
            for (int attempts = 0; attempts < 16; attempts++) {
                double dist = minR + this.random.nextDouble() * (maxR - minR);
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                int bx = (int) Math.floor(playerPos.x + Math.cos(angle) * dist);
                int bz = (int) Math.floor(playerPos.z + Math.sin(angle) * dist);
                if (world.isChunkLoaded(bx >> 4, bz >> 4)) {
                    int topY = world.getTopY(Type.MOTION_BLOCKING, bx, bz);
                    if (topY > world.getBottomY() && !(Math.abs(topY - playerPos.y) > 22.0)) {
                        BlockPos posTop = new BlockPos(bx, topY, bz);
                        BlockPos posBelow = posTop.down();
                        BlockState stateTop = world.getBlockState(posTop);
                        BlockState stateBelow = world.getBlockState(posBelow);
                        if (stateTop.getBlock() instanceof ShortPlantBlock
                                || stateTop.getBlock() instanceof TallPlantBlock
                                || stateTop.getBlock() instanceof LeavesBlock
                                || stateTop.isIn(BlockTags.FLOWERS)
                                || stateTop.isIn(BlockTags.CROPS)
                                || stateTop.isIn(BlockTags.LEAVES)) {
                            return posTop;
                        }

                        if (stateTop.getBlock() instanceof GrassBlock
                                || stateBelow.getBlock() instanceof GrassBlock
                                || stateTop.getBlock() instanceof MossBlock
                                || stateBelow.getBlock() instanceof MossBlock
                                || stateBelow.getBlock() instanceof LeavesBlock
                                || stateBelow.isIn(BlockTags.DIRT)) {
                            return posTop;
                        }
                    }
                }
            }

            int fallbackX = (int) Math.floor(playerPos.x + (this.random.nextDouble() - 0.5) * 8.0);
            int fallbackZ = (int) Math.floor(playerPos.z + (this.random.nextDouble() - 0.5) * 8.0);
            if (world.isChunkLoaded(fallbackX >> 4, fallbackZ >> 4)) {
                int topY = world.getTopY(Type.MOTION_BLOCKING, fallbackX, fallbackZ);
                return new BlockPos(fallbackX, topY, fallbackZ);
            } else {
                return null;
            }
        }
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (!this.butterflies.isEmpty() && mc.player != null && mc.world != null) {
            if (this.allocator == null) {
                this.allocator = new BufferAllocator(1048576);
                this.imm = VertexConsumerProvider.immediate(this.allocator);
            }

            MatrixStack stack = event.getMatrixStack();
            Vec3d camPos = event.getCameraPos();
            float tickDelta = event.getTickDelta();
            Quaternionf camRot = event.getCameraRotation();
            float scaleFactor = size.get().floatValue();
            boolean renderBloom = bloom.get();
            stack.push();

            try {
                VertexConsumer colorBuf = this.imm.getBuffer(COLOR_LAYER);

                for (Butterflies.Butterfly b : this.butterflies) {
                    b.renderColor(stack, colorBuf, camPos, tickDelta, scaleFactor);
                }

                if (!renderBloom) {
                    if (!this.pollenParticles.isEmpty()) {
                        VertexConsumer bloomBuf = this.imm.getBuffer(GLOW_BLOOM_LAYER);

                        for (Butterflies.PollenDust p : this.pollenParticles) {
                            p.renderBloom(stack, bloomBuf, camPos, camRot, tickDelta);
                        }
                    }
                } else {
                    VertexConsumer bloomBuf = this.imm.getBuffer(GLOW_BLOOM_LAYER);

                    for (Butterflies.Butterfly b : this.butterflies) {
                        b.renderBloom(stack, bloomBuf, camPos, camRot, tickDelta, scaleFactor);
                    }

                    for (Butterflies.PollenDust p : this.pollenParticles) {
                        p.renderBloom(stack, bloomBuf, camPos, camRot, tickDelta);
                    }

                    VertexConsumer sampleBuf = this.imm.getBuffer(GLOW_SAMPLE_LAYER);

                    for (Butterflies.Butterfly b : this.butterflies) {
                        b.renderSample(stack, sampleBuf, camPos, camRot, tickDelta, scaleFactor);
                    }

                    for (Butterflies.PollenDust p : this.pollenParticles) {
                        p.renderSample(stack, sampleBuf, camPos, camRot, tickDelta);
                    }
                }

                this.imm.draw();
            } finally {
                stack.pop();
            }
        }
    }

    public static int resolveColor(int index, float phase) {
        return colorMode.is("Свой")
                ? customColor.getRGB()
                : Renderer2D.ColorUtil.getMainColor(1, 255);
    }

    private static int lerpColor(int c1, int c2, float t) {
        t = MathHelper.clamp(t, 0.0F, 1.0F);
        int r1 = c1 >> 16 & 0xFF;
        int g1 = c1 >> 8 & 0xFF;
        int b1 = c1 & 0xFF;
        int a1 = c1 >> 24 & 0xFF;
        int r2 = c2 >> 16 & 0xFF;
        int g2 = c2 >> 8 & 0xFF;
        int b2 = c2 & 0xFF;
        int a2 = c2 >> 24 & 0xFF;
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        int a = (int) (a1 + (a2 - a1) * t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    public static void drawGlowQuad(
            VertexConsumer buf, Matrix4f mat, float glowSize, int r, int g, int b, float alpha) {
        float h = glowSize * 0.5F;
        int a = MathHelper.clamp((int) (255.0F * alpha), 0, 255);
        buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 0.0F).color(r, g, b, a);
        buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 1.0F).color(r, g, b, a);
        buf.vertex(mat, h, h, 0.0F).texture(1.0F, 1.0F).color(r, g, b, a);
        buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 0.0F).color(r, g, b, a);
    }

    private static void renderCapsuleSegment(
            VertexConsumer buf,
            Matrix4f mat,
            float z0,
            float rx0,
            float ry0,
            float z1,
            float rx1,
            float ry1,
            int r,
            int g,
            int b,
            int a) {
        for (int i = 0; i < 8; i++) {
            int next = i + 1 & 7;
            float c0 = COS8[i];
            float s0 = SIN8[i];
            float c1 = COS8[next];
            float s1 = SIN8[next];
            float yNorm = (s0 + s1) * 0.5F;
            float light = 1.0F + yNorm * 0.28F;
            int cr = MathHelper.clamp((int) (r * light), 0, 255);
            int cg = MathHelper.clamp((int) (g * light), 0, 255);
            int cb = MathHelper.clamp((int) (b * light), 0, 255);
            float x0a = c0 * rx0;
            float y0a = s0 * ry0;
            float x0b = c1 * rx0;
            float y0b = s1 * ry0;
            float x1a = c0 * rx1;
            float y1a = s0 * ry1;
            float x1b = c1 * rx1;
            float y1b = s1 * ry1;
            buf.vertex(mat, x0a, y0a, z0).color(cr, cg, cb, a);
            buf.vertex(mat, x1a, y1a, z1).color(cr, cg, cb, a);
            buf.vertex(mat, x1b, y1b, z1).color(cr, cg, cb, a);
            buf.vertex(mat, x0b, y0b, z0).color(cr, cg, cb, a);
        }
    }

    private static void renderDome(
            VertexConsumer buf,
            Matrix4f mat,
            float zBase,
            float rx,
            float ry,
            float zTip,
            int r,
            int g,
            int b,
            int a,
            boolean front) {
        for (int i = 0; i < 8; i++) {
            int next = i + 1 & 7;
            float c0 = COS8[i];
            float s0 = SIN8[i];
            float c1 = COS8[next];
            float s1 = SIN8[next];
            float yNorm = (s0 + s1) * 0.5F;
            float light = 1.0F + yNorm * 0.25F;
            int cr = MathHelper.clamp((int) (r * light), 0, 255);
            int cg = MathHelper.clamp((int) (g * light), 0, 255);
            int cb = MathHelper.clamp((int) (b * light), 0, 255);
            float x0 = c0 * rx;
            float y0 = s0 * ry;
            float x1 = c1 * rx;
            float y1 = s1 * ry;
            if (front) {
                buf.vertex(mat, x0, y0, zBase).color(cr, cg, cb, a);
                buf.vertex(mat, 0.0F, 0.0F, zTip).color(cr, cg, cb, a);
                buf.vertex(mat, x1, y1, zBase).color(cr, cg, cb, a);
                buf.vertex(mat, x1, y1, zBase).color(cr, cg, cb, a);
            } else {
                buf.vertex(mat, x0, y0, zBase).color(cr, cg, cb, a);
                buf.vertex(mat, x1, y1, zBase).color(cr, cg, cb, a);
                buf.vertex(mat, 0.0F, 0.0F, zTip).color(cr, cg, cb, a);
                buf.vertex(mat, 0.0F, 0.0F, zTip).color(cr, cg, cb, a);
            }
        }
    }

    private static void renderEye(
            VertexConsumer buf,
            Matrix4f mat,
            float cx,
            float cy,
            float cz,
            float radius,
            int r,
            int g,
            int b,
            int a) {
        for (int i = 0; i < 8; i++) {
            int next = i + 1 & 7;
            float c0 = COS8[i] * radius;
            float s0 = SIN8[i] * radius;
            float c1 = COS8[next] * radius;
            float s1 = SIN8[next] * radius;
            buf.vertex(mat, cx + c0, cy + s0, cz).color(r, g, b, a);
            buf.vertex(mat, cx + c1, cy + s1, cz).color(r, g, b, a);
            buf.vertex(mat, cx, cy, cz - radius * 0.8F)
                    .color(Math.min(255, r + 40), Math.min(255, g + 40), Math.min(255, b + 40), a);
            buf.vertex(mat, cx, cy, cz - radius * 0.8F)
                    .color(Math.min(255, r + 40), Math.min(255, g + 40), Math.min(255, b + 40), a);
        }
    }

    private static void renderCurvedAntenna(
            VertexConsumer buf, Matrix4f mat, float sign, float zHead, int a, int r, int g, int b) {
        float p0x = sign * 0.002F;
        float p0y = 0.0028F;
        float p1x = sign * 0.004F;
        float p1y = 0.006F;
        float p1z = zHead - 0.0055F;
        float p2x = sign * 0.008F;
        float p2y = 0.0088F;
        float p2z = zHead - 0.0115F;
        float p3x = sign * 0.0125F;
        float p3y = 0.0105F;
        float p3z = zHead - 0.0165F;
        float w = 6.5E-4F;
        buf.vertex(mat, p0x - w, p0y, zHead).color(r, g, b, a);
        buf.vertex(mat, p1x - w, p1y, p1z).color(r, g, b, a);
        buf.vertex(mat, p1x + w, p1y, p1z).color(r, g, b, a);
        buf.vertex(mat, p0x + w, p0y, zHead).color(r, g, b, a);
        buf.vertex(mat, p1x - w, p1y, p1z).color(r, g, b, a);
        buf.vertex(mat, p2x - w, p2y, p2z).color(r, g, b, a);
        buf.vertex(mat, p2x + w, p2y, p2z).color(r, g, b, a);
        buf.vertex(mat, p1x + w, p1y, p1z).color(r, g, b, a);
        buf.vertex(mat, p2x - w, p2y, p2z).color(r, g, b, a);
        buf.vertex(mat, p3x - w, p3y, p3z).color(r, g, b, a);
        buf.vertex(mat, p3x + w, p3y, p3z).color(r, g, b, a);
        buf.vertex(mat, p2x + w, p2y, p2z).color(r, g, b, a);
        float tipR = 0.0013F;

        for (int i = 0; i < 6; i++) {
            int next = (i + 1) % 6;
            double a0 = i * Math.PI * 2.0 / 6.0;
            double a1 = next * Math.PI * 2.0 / 6.0;
            float cx0 = (float) Math.cos(a0) * tipR;
            float cy0 = (float) Math.sin(a0) * tipR;
            float cx1 = (float) Math.cos(a1) * tipR;
            float cy1 = (float) Math.sin(a1) * tipR;
            buf.vertex(mat, p3x + cx0, p3y + cy0, p3z).color(r, g, b, a);
            buf.vertex(mat, p3x + cx1, p3y + cy1, p3z).color(r, g, b, a);
            buf.vertex(mat, p3x, p3y, p3z - tipR).color(r, g, b, a);
            buf.vertex(mat, p3x, p3y, p3z - tipR).color(r, g, b, a);
        }
    }

    static {
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI * 2.0 / 8.0;
            COS8[i] = (float) Math.cos(a);
            SIN8[i] = (float) Math.sin(a);
        }
    }

    private static class Butterfly {
        final int index;
        final double homeX;
        final double homeY;
        final double homeZ;
        double x;
        double y;
        double z;
        double prevX;
        double prevY;
        double prevZ;
        double velX;
        double velY;
        double velZ;
        double targetX;
        double targetY;
        double targetZ;
        float yaw;
        float prevYaw;
        float pitch;
        float prevPitch;
        float roll;
        float prevRoll;
        int age;
        final int maxAge;
        final double phase;
        int behaviorState;
        int stateTimer;
        float wingAngle;

        Butterfly(double x, double y, double z, int index) {
            this.index = index;
            this.homeX = this.x = this.prevX = this.targetX = x;
            this.homeY = this.y = this.prevY = this.targetY = y;
            this.homeZ = this.z = this.prevZ = z;
            Random r = new Random();
            this.phase = r.nextDouble() * Math.PI * 2.0;
            this.maxAge = 800 + r.nextInt(600);
            this.yaw = this.prevYaw = (float) (r.nextDouble() * 360.0);
            this.pitch = this.prevPitch = 0.0F;
            this.roll = this.prevRoll = 0.0F;
            this.behaviorState = 1;
            this.stateTimer = 50 + r.nextInt(80);
            this.wingAngle = 65.0F;
        }

        boolean isDead(Vec3d playerPos) {
            double dx = this.x - playerPos.x;
            double dz = this.z - playerPos.z;
            return this.age >= this.maxAge || dx * dx + dz * dz > 1296.0;
        }

        float getAlpha() {
            float fadeIn = Math.min(1.0F, this.age / 25.0F);
            float fadeOut = Math.min(1.0F, (this.maxAge - this.age) / 35.0F);
            return Math.max(0.0F, fadeIn * fadeOut);
        }

        void update(ClientWorld world, Vec3d playerPos, List<Butterflies.PollenDust> pollenList) {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.prevYaw = this.yaw;
            this.prevPitch = this.pitch;
            this.prevRoll = this.roll;
            this.age++;
            double moveSpeed = Butterflies.speed.get();
            if (--this.stateTimer <= 0) {
                Random r = new Random();
                if (this.behaviorState == 1) {
                    this.behaviorState = 0;
                    double a = r.nextDouble() * Math.PI * 2.0;
                    double dist = 1.0 + r.nextDouble() * 2.8;
                    this.targetX = this.homeX + Math.cos(a) * dist;
                    this.targetZ = this.homeZ + Math.sin(a) * dist;
                    int bx = (int) Math.floor(this.targetX);
                    int bz = (int) Math.floor(this.targetZ);
                    double groundY = this.homeY;
                    if (world.isChunkLoaded(bx >> 4, bz >> 4)) {
                        int topY = world.getTopY(Type.MOTION_BLOCKING, bx, bz);
                        if (topY > world.getBottomY()) {
                            groundY = topY;
                        }
                    }

                    this.targetY = groundY + 0.35 + r.nextDouble() * 0.65;
                    this.stateTimer = (int) ((90 + r.nextInt(120)) / Math.max(0.4, moveSpeed));
                    if (Butterflies.pollen.get()) {
                        int col = Butterflies.resolveColor(this.index, (float) this.phase);

                        for (int k = 0; k < 4; k++) {
                            pollenList.add(new Butterflies.PollenDust(this.x, this.y, this.z, col));
                        }
                    }
                } else {
                    this.behaviorState = 1;
                    int bxx = (int) Math.floor(this.x);
                    int bzx = (int) Math.floor(this.z);
                    double groundYx = this.homeY;
                    if (world.isChunkLoaded(bxx >> 4, bzx >> 4)) {
                        int topY = world.getTopY(Type.MOTION_BLOCKING, bxx, bzx);
                        if (topY > world.getBottomY()) {
                            groundYx = topY;
                        }
                    }

                    this.targetY = groundYx + 0.08;
                    this.velX = this.velY = this.velZ = 0.0;
                    this.stateTimer = 90 + r.nextInt(140);
                }
            }

            if (this.behaviorState == 0) {
                double dx = this.targetX - this.x;
                double dy = this.targetY - this.y;
                double dz = this.targetZ - this.z;
                double distx = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (distx > 0.03) {
                    double accel = 0.01 * moveSpeed;
                    this.velX += dx / distx * accel;
                    this.velY += dy / distx * accel * 0.75;
                    this.velZ += dz / distx * accel;
                }

                this.velX *= 0.88;
                this.velY *= 0.88;
                this.velZ *= 0.88;
                this.x = this.x + this.velX;
                this.y =
                        this.y
                                + (this.velY
                                        + Math.sin(this.age * 0.18 + this.phase)
                                                * 0.005
                                                * moveSpeed);
                this.z = this.z + this.velZ;
                double horizDist = Math.sqrt(this.velX * this.velX + this.velZ * this.velZ);
                if (horizDist > 1.0E-5) {
                    float targetYaw =
                            (float) Math.toDegrees(Math.atan2(this.velZ, this.velX)) - 90.0F;
                    this.yaw = MathHelper.lerpAngleDegrees(0.1F, this.yaw, targetYaw);
                    float targetPitch =
                            (float) Math.toDegrees(-Math.atan2(this.velY, horizDist)) * 0.35F;
                    this.pitch = MathHelper.lerp(0.1F, this.pitch, targetPitch);
                    float turnRate = MathHelper.wrapDegrees(targetYaw - this.yaw);
                    float targetRoll = MathHelper.clamp(turnRate * 0.85F, -24.0F, 24.0F);
                    this.roll = MathHelper.lerp(0.08F, this.roll, targetRoll);
                }

                float flapCycle = (float) Math.sin(this.age * 0.28 * moveSpeed + this.phase);
                this.wingAngle = flapCycle * 38.0F + 20.0F;
                if (Butterflies.pollen.get() && this.age % 8 == 0 && Math.random() < 0.5) {
                    int col = Butterflies.resolveColor(this.index, (float) this.phase);
                    pollenList.add(
                            new Butterflies.PollenDust(
                                    this.x + (Math.random() - 0.5) * 0.06,
                                    this.y + (Math.random() - 0.5) * 0.04,
                                    this.z + (Math.random() - 0.5) * 0.06,
                                    col));
                }
            } else {
                double fan = Math.sin(this.age * 0.045 + this.phase);
                this.wingAngle = (float) (62.0 + Math.max(0.0, fan) * 14.0);
                this.pitch = MathHelper.lerp(0.1F, this.pitch, 0.0F);
                this.roll = MathHelper.lerp(0.1F, this.roll, 0.0F);
                if (Butterflies.pollen.get() && this.age % 20 == 0 && Math.random() < 0.3) {
                    int col = Butterflies.resolveColor(this.index, (float) this.phase);
                    pollenList.add(
                            new Butterflies.PollenDust(
                                    this.x + (Math.random() - 0.5) * 0.04,
                                    this.y + 0.02 + Math.random() * 0.03,
                                    this.z + (Math.random() - 0.5) * 0.04,
                                    col));
                }
            }
        }

        void renderColor(
                MatrixStack stack,
                VertexConsumer colorBuf,
                Vec3d camPos,
                float tickDelta,
                float scaleFactor) {
            float alpha = this.getAlpha();
            if (!(alpha <= 0.01F)) {
                double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
                double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
                double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
                float iYaw = MathHelper.lerpAngleDegrees(tickDelta, this.prevYaw, this.yaw);
                float iPitch = MathHelper.lerp(tickDelta, this.prevPitch, this.pitch);
                float iRoll = MathHelper.lerp(tickDelta, this.prevRoll, this.roll);
                stack.push();
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-iYaw));
                stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(iPitch));
                stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(iRoll));
                stack.scale(scaleFactor, scaleFactor, scaleFactor);
                Matrix4f mat = stack.peek().getPositionMatrix();
                int themeCol = Butterflies.resolveColor(this.index, (float) this.phase);
                int tr = themeCol >> 16 & 0xFF;
                int tg = themeCol >> 8 & 0xFF;
                int tb = themeCol & 0xFF;
                int bodyA = (int) (alpha * 230.0F);
                int wingMembraneA = (int) (alpha * 195.0F);
                int wingBorderA = (int) (alpha * 240.0F);
                int pearlDotA = (int) (alpha * 255.0F);
                int veinA = (int) (alpha * 225.0F);
                Butterflies.renderDome(
                        colorBuf,
                        mat,
                        -0.01F,
                        0.0033F,
                        0.003F,
                        -0.016F,
                        Math.max(15, (int) (tr * 0.25F)),
                        Math.max(15, (int) (tg * 0.25F)),
                        Math.max(15, (int) (tb * 0.25F)),
                        bodyA,
                        true);
                Butterflies.renderEye(
                        colorBuf, mat, -0.0028F, 0.001F, -0.0125F, 0.0016F, 40, 40, 45, bodyA);
                Butterflies.renderEye(
                        colorBuf, mat, 0.0028F, 0.001F, -0.0125F, 0.0016F, 40, 40, 45, bodyA);
                Butterflies.renderCurvedAntenna(colorBuf, mat, -1.0F, -0.012F, bodyA, tr, tg, tb);
                Butterflies.renderCurvedAntenna(colorBuf, mat, 1.0F, -0.012F, bodyA, tr, tg, tb);
                int thR = Math.max(18, (int) (tr * 0.32F));
                int thG = Math.max(18, (int) (tg * 0.32F));
                int thB = Math.max(18, (int) (tb * 0.32F));
                Butterflies.renderCapsuleSegment(
                        colorBuf, mat, -0.01F, 0.0033F, 0.003F, -0.004F, 0.0052F, 0.0046F, thR, thG,
                        thB, bodyA);
                Butterflies.renderCapsuleSegment(
                        colorBuf, mat, -0.004F, 0.0052F, 0.0046F, 0.003F, 0.0046F, 0.004F, thR, thG,
                        thB, bodyA);
                int abR = Math.max(15, (int) (tr * 0.28F));
                int abG = Math.max(15, (int) (tg * 0.28F));
                int abB = Math.max(15, (int) (tb * 0.28F));
                Butterflies.renderCapsuleSegment(
                        colorBuf, mat, 0.003F, 0.0044F, 0.0038F, 0.007F, 0.0042F, 0.0036F, abR, abG,
                        abB, bodyA);
                Butterflies.renderCapsuleSegment(
                        colorBuf, mat, 0.007F, 0.0042F, 0.0036F, 0.011F, 0.0038F, 0.0032F, abR, abG,
                        abB, bodyA);
                Butterflies.renderCapsuleSegment(
                        colorBuf, mat, 0.011F, 0.0038F, 0.0032F, 0.015F, 0.0031F, 0.0026F, abR, abG,
                        abB, bodyA);
                Butterflies.renderCapsuleSegment(
                        colorBuf, mat, 0.015F, 0.0031F, 0.0026F, 0.019F, 0.0022F, 0.0018F, abR, abG,
                        abB, bodyA);
                Butterflies.renderDome(
                        colorBuf, mat, 0.019F, 0.0022F, 0.0018F, 0.023F, abR, abG, abB, bodyA,
                        false);
                int highlightR = Math.min(255, (int) (tr * 1.25F + 40.0F));
                int highlightG = Math.min(255, (int) (tg * 1.25F + 40.0F));
                int highlightB = Math.min(255, (int) (tb * 1.25F + 40.0F));
                int borderR = Math.max(20, (int) (tr * 0.22F));
                int borderG = Math.max(20, (int) (tg * 0.22F));
                int borderB = Math.max(20, (int) (tb * 0.22F));
                int veinR = Math.max(30, (int) (tr * 0.4F));
                int veinG = Math.max(30, (int) (tg * 0.4F));
                int veinB = Math.max(30, (int) (tb * 0.4F));

                for (int side = 0; side < 2; side++) {
                    float sign = side == 0 ? -1.0F : 1.0F;
                    float angle = side == 0 ? this.wingAngle : -this.wingAngle;
                    stack.push();
                    stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
                    Matrix4f wMat = stack.peek().getPositionMatrix();
                    float rootX = 0.0F;
                    float rootY = 0.001F;
                    float rootZ = -0.003F;

                    for (int k = 0; k < 12; k++) {
                        float p0x = Butterflies.BF_FOREWING_OUTER[k][0] * sign;
                        float p0z = Butterflies.BF_FOREWING_OUTER[k][1];
                        float p1x = Butterflies.BF_FOREWING_OUTER[k + 1][0] * sign;
                        float p1z = Butterflies.BF_FOREWING_OUTER[k + 1][1];
                        float q0x = p0x * 0.82F;
                        float q0z = p0z * 0.82F - 0.001F;
                        float q1x = p1x * 0.82F;
                        float q1z = p1z * 0.82F - 0.001F;
                        colorBuf.vertex(wMat, p0x, 0.0F, p0z)
                                .color(borderR, borderG, borderB, wingBorderA);
                        colorBuf.vertex(wMat, p1x, 0.0F, p1z)
                                .color(borderR, borderG, borderB, wingBorderA);
                        colorBuf.vertex(wMat, q1x, 0.0F, q1z)
                                .color(borderR + 10, borderG + 10, borderB + 10, wingBorderA);
                        colorBuf.vertex(wMat, q0x, 0.0F, q0z)
                                .color(borderR + 10, borderG + 10, borderB + 10, wingBorderA);
                        colorBuf.vertex(wMat, rootX, rootY, rootZ)
                                .color(highlightR, highlightG, highlightB, wingMembraneA);
                        colorBuf.vertex(wMat, q0x, 0.0F, q0z).color(tr, tg, tb, wingMembraneA);
                        colorBuf.vertex(wMat, q1x, 0.0F, q1z)
                                .color(
                                        (int) (tr * 0.9F),
                                        (int) (tg * 0.9F),
                                        (int) (tb * 0.9F),
                                        wingMembraneA);
                        colorBuf.vertex(wMat, rootX, rootY, rootZ)
                                .color(highlightR, highlightG, highlightB, wingMembraneA);
                        if (k >= 4 && k <= 9) {
                            float dotX = (p0x + q0x) * 0.5F;
                            float dotZ = (p0z + q0z) * 0.5F;
                            float ds = 9.0E-4F;
                            colorBuf.vertex(wMat, dotX - ds, 2.0E-4F, dotZ - ds)
                                    .color(255, 255, 255, pearlDotA);
                            colorBuf.vertex(wMat, dotX + ds, 2.0E-4F, dotZ - ds)
                                    .color(255, 255, 255, pearlDotA);
                            colorBuf.vertex(wMat, dotX + ds, 2.0E-4F, dotZ + ds)
                                    .color(255, 255, 255, pearlDotA);
                            colorBuf.vertex(wMat, dotX - ds, 2.0E-4F, dotZ + ds)
                                    .color(255, 255, 255, pearlDotA);
                        }

                        if (k == 2 || k == 4 || k == 6 || k == 8 || k == 10) {
                            float vw = 4.5E-4F;
                            colorBuf.vertex(wMat, rootX, rootY + 1.0E-4F, rootZ)
                                    .color(veinR, veinG, veinB, veinA);
                            colorBuf.vertex(wMat, q0x - vw * sign, 1.0E-4F, q0z)
                                    .color(veinR, veinG, veinB, veinA);
                            colorBuf.vertex(wMat, q0x + vw * sign, 1.0E-4F, q0z)
                                    .color(veinR, veinG, veinB, veinA);
                            colorBuf.vertex(wMat, rootX, rootY + 1.0E-4F, rootZ)
                                    .color(veinR, veinG, veinB, veinA);
                        }
                    }

                    float hindRootX = 0.0F;
                    float hindRootY = -5.0E-4F;
                    float hindRootZ = 0.008F;

                    for (int k = 0; k < 8; k++) {
                        float p0xx = Butterflies.BF_HINDWING_OUTER[k][0] * sign;
                        float p0zx = Butterflies.BF_HINDWING_OUTER[k][1];
                        float p1xx = Butterflies.BF_HINDWING_OUTER[k + 1][0] * sign;
                        float p1zx = Butterflies.BF_HINDWING_OUTER[k + 1][1];
                        float q0xx = p0xx * 0.8F;
                        float q0zx = p0zx * 0.8F + 0.002F;
                        float q1xx = p1xx * 0.8F;
                        float q1zx = p1zx * 0.8F + 0.002F;
                        colorBuf.vertex(wMat, p0xx, 0.0F, p0zx)
                                .color(borderR, borderG, borderB, wingBorderA);
                        colorBuf.vertex(wMat, p1xx, 0.0F, p1zx)
                                .color(borderR, borderG, borderB, wingBorderA);
                        colorBuf.vertex(wMat, q1xx, 0.0F, q1zx)
                                .color(borderR + 10, borderG + 10, borderB + 10, wingBorderA);
                        colorBuf.vertex(wMat, q0xx, 0.0F, q0zx)
                                .color(borderR + 10, borderG + 10, borderB + 10, wingBorderA);
                        colorBuf.vertex(wMat, hindRootX, hindRootY, hindRootZ)
                                .color(highlightR, highlightG, highlightB, wingMembraneA);
                        colorBuf.vertex(wMat, q0xx, 0.0F, q0zx).color(tr, tg, tb, wingMembraneA);
                        colorBuf.vertex(wMat, q1xx, 0.0F, q1zx)
                                .color(
                                        (int) (tr * 0.85F),
                                        (int) (tg * 0.85F),
                                        (int) (tb * 0.85F),
                                        wingMembraneA);
                        colorBuf.vertex(wMat, hindRootX, hindRootY, hindRootZ)
                                .color(highlightR, highlightG, highlightB, wingMembraneA);
                        if (k >= 3 && k <= 6) {
                            float dotX = (p0xx + q0xx) * 0.5F;
                            float dotZ = (p0zx + q0zx) * 0.5F;
                            float ds = 8.0E-4F;
                            colorBuf.vertex(wMat, dotX - ds, 2.0E-4F, dotZ - ds)
                                    .color(255, 255, 255, pearlDotA);
                            colorBuf.vertex(wMat, dotX + ds, 2.0E-4F, dotZ - ds)
                                    .color(255, 255, 255, pearlDotA);
                            colorBuf.vertex(wMat, dotX + ds, 2.0E-4F, dotZ + ds)
                                    .color(255, 255, 255, pearlDotA);
                            colorBuf.vertex(wMat, dotX - ds, 2.0E-4F, dotZ + ds)
                                    .color(255, 255, 255, pearlDotA);
                        }

                        if (k == 2 || k == 4 || k == 6) {
                            float vw = 4.5E-4F;
                            colorBuf.vertex(wMat, hindRootX, hindRootY + 1.0E-4F, hindRootZ)
                                    .color(veinR, veinG, veinB, veinA);
                            colorBuf.vertex(wMat, q0xx - vw * sign, 1.0E-4F, q0zx)
                                    .color(veinR, veinG, veinB, veinA);
                            colorBuf.vertex(wMat, q0xx + vw * sign, 1.0E-4F, q0zx)
                                    .color(veinR, veinG, veinB, veinA);
                            colorBuf.vertex(wMat, hindRootX, hindRootY + 1.0E-4F, hindRootZ)
                                    .color(veinR, veinG, veinB, veinA);
                        }
                    }

                    stack.pop();
                }

                stack.pop();
            }
        }

        void renderBloom(
                MatrixStack stack,
                VertexConsumer bloomBuf,
                Vec3d camPos,
                Quaternionf camRot,
                float tickDelta,
                float scaleFactor) {
            float alpha = this.getAlpha();
            if (!(alpha <= 0.01F)) {
                double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
                double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
                double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
                stack.push();
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                Matrix4f gMat = stack.peek().getPositionMatrix();
                float pulse = 0.88F + (float) Math.sin(this.age * 0.14F + this.phase) * 0.12F;
                if (this.behaviorState == 0) {
                    pulse *= 1.15F;
                }

                float glowSize = 0.24F * scaleFactor * pulse;
                int col = Butterflies.resolveColor(this.index, (float) this.phase);
                int r = col >> 16 & 0xFF;
                int g = col >> 8 & 0xFF;
                int b = col & 0xFF;
                Butterflies.drawGlowQuad(bloomBuf, gMat, glowSize, r, g, b, alpha * 0.42F);
                stack.pop();
            }
        }

        void renderSample(
                MatrixStack stack,
                VertexConsumer sampleBuf,
                Vec3d camPos,
                Quaternionf camRot,
                float tickDelta,
                float scaleFactor) {
            float alpha = this.getAlpha();
            if (!(alpha <= 0.01F)) {
                double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
                double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
                double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
                stack.push();
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                Matrix4f gMat = stack.peek().getPositionMatrix();
                float pulse = 0.88F + (float) Math.sin(this.age * 0.14F + this.phase) * 0.12F;
                if (this.behaviorState == 0) {
                    pulse *= 1.15F;
                }

                float glowSize = 0.11F * scaleFactor * pulse;
                int col = Butterflies.resolveColor(this.index, (float) this.phase);
                int r = Math.min(255, (col >> 16 & 0xFF) + 60);
                int g = Math.min(255, (col >> 8 & 0xFF) + 60);
                int b = Math.min(255, (col & 0xFF) + 60);
                Butterflies.drawGlowQuad(sampleBuf, gMat, glowSize, r, g, b, alpha * 0.68F);
                stack.pop();
            }
        }
    }

    private static class PollenDust {
        double x;
        double y;
        double z;
        double prevX;
        double prevY;
        double prevZ;
        double vx;
        double vy;
        double vz;
        int age;
        final int maxAge;
        final int color;
        final float size;

        PollenDust(double x, double y, double z, int color) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.color = color;
            Random r = new Random();
            double angle = r.nextDouble() * Math.PI * 2.0;
            double horizSpeed = 0.002 + r.nextDouble() * 0.005;
            this.vx = Math.cos(angle) * horizSpeed;
            this.vy = 0.001 + r.nextDouble() * 0.004;
            this.vz = Math.sin(angle) * horizSpeed;
            this.age = 0;
            this.maxAge = 18 + r.nextInt(14);
            this.size = 0.04F + r.nextFloat() * 0.025F;
        }

        boolean isDead() {
            return this.age >= this.maxAge;
        }

        float getAlpha() {
            float progress = (float) this.age / this.maxAge;
            return 1.0F - progress;
        }

        void update() {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.age++;
            this.x = this.x + this.vx;
            this.y = this.y + this.vy;
            this.z = this.z + this.vz;
            this.vx *= 0.94;
            this.vy -= 2.0E-4;
            this.vz *= 0.94;
        }

        void renderBloom(
                MatrixStack stack,
                VertexConsumer bloomBuf,
                Vec3d camPos,
                Quaternionf camRot,
                float tickDelta) {
            float alpha = this.getAlpha();
            if (!(alpha <= 0.01F)) {
                double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
                double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
                double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
                stack.push();
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                Matrix4f gMat = stack.peek().getPositionMatrix();
                int r = this.color >> 16 & 0xFF;
                int g = this.color >> 8 & 0xFF;
                int b = this.color & 0xFF;
                Butterflies.drawGlowQuad(bloomBuf, gMat, this.size * 2.0F, r, g, b, alpha * 0.45F);
                stack.pop();
            }
        }

        void renderSample(
                MatrixStack stack,
                VertexConsumer sampleBuf,
                Vec3d camPos,
                Quaternionf camRot,
                float tickDelta) {
            float alpha = this.getAlpha();
            if (!(alpha <= 0.01F)) {
                double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
                double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
                double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
                stack.push();
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                Matrix4f gMat = stack.peek().getPositionMatrix();
                Butterflies.drawGlowQuad(
                        sampleBuf, gMat, this.size * 0.85F, 255, 255, 255, alpha * 0.75F);
                stack.pop();
            }
        }
    }
}
