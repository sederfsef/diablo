package diadlo.renderengine.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import diadlo.event.render.EventRender3D;
import diadlo.module.impl.visuals.Ambience;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

@Environment(EnvType.CLIENT)
public final class WinterThemeRenderer {
    private static WinterThemeRenderer instance;
    public static final Identifier TEX_TORN1 =
            Identifier.of("diadlo", "textures/world/snowflake_torn1.png");
    public static final Identifier TEX_TORN2 =
            Identifier.of("diadlo", "textures/world/snowflake_torn2.png");
    public static final Identifier TEX_PILE =
            Identifier.of("diadlo", "textures/world/snow_pile.png");
    public static final Identifier GLOW_BLOOM =
            Identifier.of("diadlo", "images/world/pt/dashbloom.png");
    public static final Identifier GLOW_SAMPLE =
            Identifier.of("diadlo", "images/world/pt/dashbloomsample.png");
    private static final RenderPipeline SNOW_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "winter_snow_pipeline"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderPipeline GLOW_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "winter_snow_glow_pipeline"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer LAYER_TORN1 =
            RenderLayer.of(
                    "winter_snow_torn1",
                    RenderSetup.builder(SNOW_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", TEX_TORN1)
                            .build());
    private static final RenderLayer LAYER_TORN2 =
            RenderLayer.of(
                    "winter_snow_torn2",
                    RenderSetup.builder(SNOW_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", TEX_TORN2)
                            .build());
    private static final RenderLayer LAYER_PILE =
            RenderLayer.of(
                    "winter_snow_pile",
                    RenderSetup.builder(SNOW_PIPELINE)
                            .expectedBufferSize(32768)
                            .translucent()
                            .texture("Sampler0", TEX_PILE)
                            .build());
    private static final RenderLayer LAYER_GLOW_BLOOM =
            RenderLayer.of(
                    "winter_snow_glow_bloom",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", GLOW_BLOOM)
                            .build());
    private static final RenderLayer LAYER_GLOW_SAMPLE =
            RenderLayer.of(
                    "winter_snow_glow_sample",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", GLOW_SAMPLE)
                            .build());
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final Random random = new Random();
    private final List<WinterThemeRenderer.Snowflake> snowflakes = new ArrayList<>();
    private final List<WinterThemeRenderer.SnowPile> snowPiles = new ArrayList<>();
    private BufferAllocator allocator;
    private Immediate imm;

    public static WinterThemeRenderer getInstance() {
        if (instance == null) {
            instance = new WinterThemeRenderer();
        }

        return instance;
    }

    public void clear() {
        this.snowflakes.clear();
        this.snowPiles.clear();
        if (this.allocator != null) {
            this.allocator.close();
            this.allocator = null;
            this.imm = null;
        }
    }

    public void update() {
        if (this.mc.player != null
                && this.mc.world != null
                && Ambience.isWinter()
                && Ambience.isWinterSnow()) {
            ClientWorld world = this.mc.world;
            Vec3d playerPos = this.mc.player.getCameraPosVec(1.0F);
            int targetSnowCount = Ambience.getSnowflakeCount();
            if (this.snowflakes.size() < targetSnowCount) {
                boolean initial = this.snowflakes.isEmpty();
                int toSpawn =
                        initial
                                ? targetSnowCount
                                : Math.min(8, targetSnowCount - this.snowflakes.size());

                for (int i = 0; i < toSpawn; i++) {
                    double radius = 0.5 + Math.sqrt(this.random.nextDouble()) * 18.0;
                    double angle = this.random.nextDouble() * Math.PI * 2.0;
                    double sx = playerPos.x + Math.cos(angle) * radius;
                    double sz = playerPos.z + Math.sin(angle) * radius;
                    double sy =
                            initial
                                    ? playerPos.y - 0.5 + this.random.nextDouble() * 14.0
                                    : playerPos.y + 6.0 + this.random.nextDouble() * 12.0;
                    BlockPos spawnPos = BlockPos.ofFloored(sx, sy, sz);
                    if (world.getBlockState(spawnPos).isAir()) {
                        WinterThemeRenderer.Snowflake flake =
                                new WinterThemeRenderer.Snowflake(sx, sy, sz, this.random);
                        if (initial) {
                            flake.age = 20 + this.random.nextInt(200);
                        }

                        this.snowflakes.add(flake);
                    }
                }
            }

            Iterator<WinterThemeRenderer.Snowflake> sIt = this.snowflakes.iterator();

            while (sIt.hasNext()) {
                WinterThemeRenderer.Snowflake s = sIt.next();
                s.update(world, playerPos);
                if (s.landed) {
                    if (Ambience.isWinterSnowPiles() && this.snowPiles.size() < 220) {
                        this.snowPiles.add(
                                new WinterThemeRenderer.SnowPile(
                                        s.x,
                                        s.groundY + 0.015,
                                        s.z,
                                        s.getSize() * (1.8F + this.random.nextFloat() * 0.6F)));
                    }

                    sIt.remove();
                } else if (s.isDead(playerPos)) {
                    sIt.remove();
                }
            }

            Iterator<WinterThemeRenderer.SnowPile> pIt = this.snowPiles.iterator();

            while (pIt.hasNext()) {
                WinterThemeRenderer.SnowPile p = pIt.next();
                if (p.update(playerPos)) {
                    pIt.remove();
                }
            }
        } else {
            this.snowflakes.clear();
            this.snowPiles.clear();
        }
    }

    public void render(EventRender3D event) {
        if (this.mc.player != null
                && this.mc.world != null
                && Ambience.isWinter()
                && Ambience.isWinterSnow()) {
            if (this.allocator == null) {
                this.allocator = new BufferAllocator(1048576);
                this.imm = VertexConsumerProvider.immediate(this.allocator);
            }

            MatrixStack stack = event.getMatrixStack();
            Vec3d camPos = event.getCameraPos();
            float tickDelta = event.getTickDelta();
            Quaternionf camRot = event.getCameraRotation();
            stack.push();

            try {
                if (!this.snowPiles.isEmpty()) {
                    VertexConsumer pileBuf = this.imm.getBuffer(LAYER_PILE);

                    for (WinterThemeRenderer.SnowPile pile : this.snowPiles) {
                        pile.render(stack, pileBuf, camPos);
                    }
                }

                if (!this.snowflakes.isEmpty() && Ambience.isWinterSnowGlow()) {
                    VertexConsumer bloomBuf = this.imm.getBuffer(LAYER_GLOW_BLOOM);

                    for (WinterThemeRenderer.Snowflake s : this.snowflakes) {
                        s.renderGlow(
                                stack,
                                bloomBuf,
                                camPos,
                                camRot,
                                tickDelta,
                                s.getSize() * 2.3F,
                                0.28F);
                    }

                    VertexConsumer sampleBuf = this.imm.getBuffer(LAYER_GLOW_SAMPLE);

                    for (WinterThemeRenderer.Snowflake s : this.snowflakes) {
                        s.renderGlow(
                                stack,
                                sampleBuf,
                                camPos,
                                camRot,
                                tickDelta,
                                s.getSize() * 1.15F,
                                0.45F);
                    }
                }

                if (!this.snowflakes.isEmpty()) {
                    boolean hasTorn1 = false;
                    boolean hasTorn2 = false;

                    for (WinterThemeRenderer.Snowflake s : this.snowflakes) {
                        if (s.textureType == 0) {
                            hasTorn1 = true;
                        } else if (s.textureType == 1) {
                            hasTorn2 = true;
                        }
                    }

                    if (hasTorn1) {
                        VertexConsumer buf1 = this.imm.getBuffer(LAYER_TORN1);

                        for (WinterThemeRenderer.Snowflake sx : this.snowflakes) {
                            if (sx.textureType == 0) {
                                sx.render(stack, buf1, camPos, camRot, tickDelta);
                            }
                        }
                    }

                    if (hasTorn2) {
                        VertexConsumer buf2 = this.imm.getBuffer(LAYER_TORN2);

                        for (WinterThemeRenderer.Snowflake sxx : this.snowflakes) {
                            if (sxx.textureType == 1) {
                                sxx.render(stack, buf2, camPos, camRot, tickDelta);
                            }
                        }
                    }
                }

                this.imm.draw();
            } catch (Throwable var14) {
                var14.printStackTrace();
            } finally {
                stack.pop();
            }
        }
    }

    private static class SnowPile {
        final double x;
        final double y;
        final double z;
        final float size;
        final float rotation;
        final int maxAge;
        int age = 0;

        SnowPile(double x, double y, double z, float size) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.size = size;
            this.rotation = (float) (Math.random() * 360.0);
            this.maxAge = 400 + (int) (Math.random() * 300.0);
        }

        boolean update(Vec3d playerPos) {
            this.age++;
            double dx = this.x - playerPos.x;
            double dz = this.z - playerPos.z;
            return this.age >= this.maxAge || dx * dx + dz * dz > 784.0;
        }

        float getAlpha() {
            if (this.age < 15) {
                return this.age / 15.0F * 0.9F;
            } else {
                int remaining = this.maxAge - this.age;
                return remaining < 80 ? remaining / 80.0F * 0.9F : 0.9F;
            }
        }

        void render(MatrixStack stack, VertexConsumer buf, Vec3d camPos) {
            float a = this.getAlpha();
            if (!(a <= 0.01F)) {
                stack.push();

                try {
                    stack.translate(this.x - camPos.x, this.y - camPos.y, this.z - camPos.z);
                    stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(this.rotation));
                    Matrix4f mat = stack.peek().getPositionMatrix();
                    float h = this.size * 0.5F;
                    int aInt = MathHelper.clamp((int) (255.0F * a), 0, 255);
                    buf.vertex(mat, -h, 0.0F, -h).texture(0.0F, 0.0F).color(255, 255, 255, aInt);
                    buf.vertex(mat, -h, 0.0F, h).texture(0.0F, 1.0F).color(255, 255, 255, aInt);
                    buf.vertex(mat, h, 0.0F, h).texture(1.0F, 1.0F).color(255, 255, 255, aInt);
                    buf.vertex(mat, h, 0.0F, -h).texture(1.0F, 0.0F).color(255, 255, 255, aInt);
                } finally {
                    stack.pop();
                }
            }
        }
    }

    private static class Snowflake {
        double x;
        double y;
        double z;
        double prevX;
        double prevY;
        double prevZ;
        double vy;
        double vx;
        double vz;
        float spin;
        float prevSpin;
        float spinSpeed;
        float flutter;
        float prevFlutter;
        final float sizeRel;
        final float maxAlpha;
        final int textureType;
        final float phase;
        final int maxAge;
        int age = 0;
        boolean landed = false;
        double groundY = 0.0;

        Snowflake(double x, double y, double z, Random r) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.vy = -(0.035 + r.nextDouble() * 0.025);
            this.vx = 0.005 + (r.nextDouble() - 0.5) * 0.004;
            this.vz = 0.003 + (r.nextDouble() - 0.5) * 0.004;
            this.spin = this.prevSpin = (float) (r.nextDouble() * 360.0);
            this.spinSpeed = (float) ((r.nextBoolean() ? 1 : -1) * (0.4 + r.nextDouble() * 0.6));
            this.flutter = this.prevFlutter = 0.0F;
            this.sizeRel = (float) (0.85 + r.nextDouble() * 0.3);
            this.textureType = r.nextInt(2);
            this.maxAlpha = (float) (0.85 + r.nextDouble() * 0.14);
            this.phase = (float) (r.nextDouble() * Math.PI * 2.0);
            this.maxAge = 400 + r.nextInt(300);
        }

        public float getSize() {
            return this.sizeRel * Ambience.getSnowflakeSize();
        }

        void update(ClientWorld world, Vec3d playerPos) {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.prevSpin = this.spin;
            this.prevFlutter = this.flutter;
            this.age++;
            float speedMult = Ambience.getSnowflakeSpeed();
            double gentleSway = Math.sin(this.age * 0.025 + this.phase) * 0.003;
            this.x = this.x + (this.vx + gentleSway) * MathHelper.clamp(speedMult, 0.2F, 2.5F);
            this.y = this.y + this.vy * speedMult;
            this.z =
                    this.z + (this.vz + gentleSway * 0.6) * MathHelper.clamp(speedMult, 0.2F, 2.5F);
            this.spin = this.spin + this.spinSpeed * speedMult;
            this.flutter = (float) (Math.sin(this.age * 0.035 + this.phase) * 18.0);
            BlockPos bpos = BlockPos.ofFloored(this.x, this.y - 0.05, this.z);
            BlockState state = world.getBlockState(bpos);
            if (!state.isAir() && (state.blocksMovement() || state.isOpaque())) {
                double topY = bpos.getY() + 1.0;
                if (this.y <= topY + 0.1) {
                    this.landed = true;
                    this.groundY = topY;
                }
            }
        }

        boolean isDead(Vec3d playerPos) {
            double dx = this.x - playerPos.x;
            double dz = this.z - playerPos.z;
            return this.age >= this.maxAge
                    || dx * dx + dz * dz > 576.0
                    || this.y < playerPos.y - 12.0
                    || this.y > playerPos.y + 24.0;
        }

        float calculateAlpha() {
            float curAlpha = this.maxAlpha;
            if (this.age < 15) {
                curAlpha *= this.age / 15.0F;
            }

            int remaining = this.maxAge - this.age;
            if (remaining < 30) {
                curAlpha *= remaining / 30.0F;
            }

            return curAlpha;
        }

        void renderGlow(
                MatrixStack stack,
                VertexConsumer buf,
                Vec3d camPos,
                Quaternionf camRot,
                float tickDelta,
                float glowSize,
                float glowAlphaMult) {
            double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
            double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
            double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
            float curAlpha = this.calculateAlpha();
            stack.push();

            try {
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                Matrix4f mat = stack.peek().getPositionMatrix();
                float h = glowSize * 0.5F;
                int a = MathHelper.clamp((int) (255.0F * curAlpha * glowAlphaMult), 0, 255);
                buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 0.0F).color(190, 230, 255, a);
                buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 1.0F).color(190, 230, 255, a);
                buf.vertex(mat, h, h, 0.0F).texture(1.0F, 1.0F).color(190, 230, 255, a);
                buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 0.0F).color(190, 230, 255, a);
            } finally {
                stack.pop();
            }
        }

        void render(
                MatrixStack stack,
                VertexConsumer buf,
                Vec3d camPos,
                Quaternionf camRot,
                float tickDelta) {
            double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
            double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
            double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
            float iSpin = MathHelper.lerp(tickDelta, this.prevSpin, this.spin);
            float iFlutter = MathHelper.lerp(tickDelta, this.prevFlutter, this.flutter);
            float curAlpha = this.calculateAlpha();
            stack.push();

            try {
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(iSpin));
                stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(iFlutter));
                Matrix4f mat = stack.peek().getPositionMatrix();
                float h = this.getSize() * 0.5F;
                int a = MathHelper.clamp((int) (255.0F * curAlpha), 0, 255);
                buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 0.0F).color(255, 255, 255, a);
                buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 1.0F).color(255, 255, 255, a);
                buf.vertex(mat, h, h, 0.0F).texture(1.0F, 1.0F).color(255, 255, 255, a);
                buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 0.0F).color(255, 255, 255, a);
            } finally {
                stack.pop();
            }
        }
    }
}
