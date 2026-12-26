package diadlo.renderengine.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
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
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap.Type;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import diadlo.event.render.EventRender3D;
import diadlo.module.impl.visuals.Ambience;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

@Environment(EnvType.CLIENT)
public final class SakuraThemeRenderer {
    private static SakuraThemeRenderer instance;
    public static final Identifier TEX_PETAL_1 =
            Identifier.of("diadlo", "textures/world/sakura_petal.png");
    public static final Identifier TEX_PETAL_2 =
            Identifier.of("diadlo", "textures/world/sakura_petal_deep.png");
    public static final Identifier TEX_PETAL_PILE =
            Identifier.of("diadlo", "textures/world/sakura_petal_pile.png");
    public static final Identifier GLOW_BLOOM =
            Identifier.of("diadlo", "images/world/pt/dashbloom.png");
    public static final Identifier GLOW_SAMPLE =
            Identifier.of("diadlo", "images/world/pt/dashbloomsample.png");
    private static final RenderPipeline SAKURA_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "sakura_petal_pipeline"))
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
                            .withLocation(Identifier.of("diadlo", "sakura_glow_pipeline"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer LAYER_PETAL_1 =
            RenderLayer.of(
                    "sakura_petal_1",
                    RenderSetup.builder(SAKURA_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", TEX_PETAL_1)
                            .build());
    private static final RenderLayer LAYER_PETAL_2 =
            RenderLayer.of(
                    "sakura_petal_2",
                    RenderSetup.builder(SAKURA_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", TEX_PETAL_2)
                            .build());
    private static final RenderLayer LAYER_PETAL_PILE =
            RenderLayer.of(
                    "sakura_petal_pile",
                    RenderSetup.builder(SAKURA_PIPELINE)
                            .expectedBufferSize(32768)
                            .translucent()
                            .texture("Sampler0", TEX_PETAL_PILE)
                            .build());
    private static final RenderLayer LAYER_GLOW_BLOOM =
            RenderLayer.of(
                    "sakura_glow_bloom",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", GLOW_BLOOM)
                            .build());
    private static final RenderLayer LAYER_GLOW_SAMPLE =
            RenderLayer.of(
                    "sakura_glow_sample",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", GLOW_SAMPLE)
                            .build());
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final Random random = new Random();
    private final List<SakuraThemeRenderer.TreePetal> treePetals = new ArrayList<>();
    private final List<SakuraThemeRenderer.PetalPile> petalPiles = new ArrayList<>();
    private final List<SakuraThemeRenderer.BlizzardPetal> blizzardPetals = new ArrayList<>();
    private final List<SakuraThemeRenderer.BlossomMote> blossomMotes = new ArrayList<>();
    private BufferAllocator allocator;
    private Immediate imm;

    public static SakuraThemeRenderer getInstance() {
        if (instance == null) {
            instance = new SakuraThemeRenderer();
        }

        return instance;
    }

    public void clear() {
        this.treePetals.clear();
        this.petalPiles.clear();
        this.blizzardPetals.clear();
        this.blossomMotes.clear();
        if (this.allocator != null) {
            this.allocator.close();
            this.allocator = null;
            this.imm = null;
        }
    }

    private BlockPos findTreeLeavesUnderside(ClientWorld world, Vec3d playerPos) {
        if (world == null) {
            return null;
        } else {
            for (int attempts = 0; attempts < 36; attempts++) {
                double dist = 2.0 + this.random.nextDouble() * 24.0;
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                int bx = (int) Math.floor(playerPos.x + Math.cos(angle) * dist);
                int bz = (int) Math.floor(playerPos.z + Math.sin(angle) * dist);
                if (world.isChunkLoaded(bx >> 4, bz >> 4)) {
                    int topY = world.getTopY(Type.MOTION_BLOCKING, bx, bz);
                    if (topY > world.getBottomY() && !(Math.abs(topY - playerPos.y) > 22.0)) {
                        for (int y = topY; y >= Math.max(world.getBottomY() + 1, topY - 16); y--) {
                            BlockPos pos = new BlockPos(bx, y, bz);
                            BlockState state = world.getBlockState(pos);
                            if ((state.getBlock() instanceof LeavesBlock
                                            || state.isIn(BlockTags.LEAVES))
                                    && world.getBlockState(pos.down()).isAir()) {
                                return pos;
                            }
                        }
                    }
                }
            }

            return null;
        }
    }

    public void update() {
        if (this.mc.player != null && this.mc.world != null && Ambience.isSakura()) {
            ClientWorld world = this.mc.world;
            Vec3d playerPos = this.mc.player.getCameraPosVec(1.0F);
            if (!Ambience.isSakuraTreePetals()) {
                this.treePetals.clear();
                this.petalPiles.clear();
            } else {
                int targetTreePetals = Ambience.getSakuraTreePetalCount();
                if (this.treePetals.size() < targetTreePetals) {
                    int toSpawn = Math.min(3, targetTreePetals - this.treePetals.size());

                    for (int i = 0; i < toSpawn; i++) {
                        BlockPos underside = this.findTreeLeavesUnderside(world, playerPos);
                        if (underside != null) {
                            double sx = underside.getX() + 0.15 + this.random.nextDouble() * 0.7;
                            double sz = underside.getZ() + 0.15 + this.random.nextDouble() * 0.7;
                            double sy = underside.getY() - 0.05;
                            BlockPos bpos = BlockPos.ofFloored(sx, sy, sz);
                            if (world.getBlockState(bpos).isAir()) {
                                this.treePetals.add(
                                        new SakuraThemeRenderer.TreePetal(sx, sy, sz, this.random));
                            }
                        }
                    }
                }

                if (Ambience.isSakuraPetalPiles()
                        && this.petalPiles.size() < 40
                        && this.random.nextFloat() < 0.3F) {
                    BlockPos underside = this.findTreeLeavesUnderside(world, playerPos);
                    if (underside != null) {
                        int gx = underside.getX();
                        int gz = underside.getZ();
                        Mutable mPos = new Mutable(gx, underside.getY() - 1, gz);

                        while (mPos.getY() > world.getBottomY()
                                && (world.getBlockState(mPos).isAir()
                                        || world.getBlockState(mPos).getBlock()
                                                instanceof LeavesBlock)) {
                            mPos.move(0, -1, 0);
                        }

                        BlockState gState = world.getBlockState(mPos);
                        if (!gState.isAir()
                                && !(gState.getBlock() instanceof LeavesBlock)
                                && (gState.blocksMovement() || gState.isOpaque())) {
                            double px = gx + 0.5 + (this.random.nextDouble() - 0.5) * 1.8;
                            double pz = gz + 0.5 + (this.random.nextDouble() - 0.5) * 1.8;
                            double py = mPos.getY() + 1.0 + 0.015;
                            this.petalPiles.add(
                                    new SakuraThemeRenderer.PetalPile(
                                            px, py, pz, 0.45F + this.random.nextFloat() * 0.25F));
                        }
                    }
                }

                Iterator<SakuraThemeRenderer.TreePetal> tpIt = this.treePetals.iterator();

                while (tpIt.hasNext()) {
                    SakuraThemeRenderer.TreePetal p = tpIt.next();
                    p.update(world, playerPos);
                    if (p.landed) {
                        if (Ambience.isSakuraPetalPiles() && this.petalPiles.size() < 220) {
                            this.petalPiles.add(
                                    new SakuraThemeRenderer.PetalPile(
                                            p.x,
                                            p.groundY + 0.015,
                                            p.z,
                                            Math.min(
                                                    0.6F,
                                                    p.getSize()
                                                            * (2.2F
                                                                    + this.random.nextFloat()
                                                                            * 0.6F))));
                        }

                        tpIt.remove();
                    } else if (p.isDead(playerPos)) {
                        tpIt.remove();
                    }
                }

                Iterator<SakuraThemeRenderer.PetalPile> pileIt = this.petalPiles.iterator();

                while (pileIt.hasNext()) {
                    SakuraThemeRenderer.PetalPile pile = pileIt.next();
                    if (pile.update(playerPos)) {
                        pileIt.remove();
                    }
                }
            }

            if (!Ambience.isSakuraBlizzard()) {
                this.blizzardPetals.clear();
            } else {
                int targetBlizzard = Ambience.getSakuraBlizzardCount();
                if (this.blizzardPetals.size() < targetBlizzard) {
                    boolean initial = this.blizzardPetals.isEmpty();
                    int toSpawn =
                            initial
                                    ? targetBlizzard
                                    : Math.min(8, targetBlizzard - this.blizzardPetals.size());

                    for (int ix = 0; ix < toSpawn; ix++) {
                        double radius = 0.5 + Math.sqrt(this.random.nextDouble()) * 18.0;
                        double angle = this.random.nextDouble() * Math.PI * 2.0;
                        double sx = playerPos.x + Math.cos(angle) * radius;
                        double sz = playerPos.z + Math.sin(angle) * radius;
                        double sy =
                                initial
                                        ? playerPos.y - 0.5 + this.random.nextDouble() * 14.0
                                        : playerPos.y + 6.0 + this.random.nextDouble() * 12.0;
                        BlockPos bpos = BlockPos.ofFloored(sx, sy, sz);
                        if (world.getBlockState(bpos).isAir()) {
                            SakuraThemeRenderer.BlizzardPetal bp =
                                    new SakuraThemeRenderer.BlizzardPetal(sx, sy, sz, this.random);
                            if (initial) {
                                bp.age = 20 + this.random.nextInt(200);
                            }

                            this.blizzardPetals.add(bp);
                        }
                    }
                }

                Iterator<SakuraThemeRenderer.BlizzardPetal> bpIt = this.blizzardPetals.iterator();

                while (bpIt.hasNext()) {
                    SakuraThemeRenderer.BlizzardPetal bp = bpIt.next();
                    bp.update(world, playerPos);
                    if (bp.isDead(playerPos)) {
                        bpIt.remove();
                    }
                }
            }

            if (Ambience.isSakuraGlow()) {
                int targetMotes = 35;
                if (this.blossomMotes.size() < targetMotes && this.random.nextFloat() < 0.35F) {
                    double dist = 1.0 + Math.sqrt(this.random.nextDouble()) * 14.0;
                    double angle = this.random.nextDouble() * Math.PI * 2.0;
                    double mx = playerPos.x + Math.cos(angle) * dist;
                    double mz = playerPos.z + Math.sin(angle) * dist;
                    double my = playerPos.y - 1.0 + this.random.nextDouble() * 6.0;
                    this.blossomMotes.add(
                            new SakuraThemeRenderer.BlossomMote(mx, my, mz, this.random));
                }

                Iterator<SakuraThemeRenderer.BlossomMote> mIt = this.blossomMotes.iterator();

                while (mIt.hasNext()) {
                    SakuraThemeRenderer.BlossomMote mote = mIt.next();
                    mote.update();
                    if (mote.isDead()) {
                        mIt.remove();
                    }
                }
            } else {
                this.blossomMotes.clear();
            }
        } else {
            this.clear();
        }
    }

    public void render(EventRender3D event) {
        if (this.mc.player != null && this.mc.world != null && Ambience.isSakura()) {
            boolean renderTree = Ambience.isSakuraTreePetals();
            boolean renderBlizzard = Ambience.isSakuraBlizzard();
            if (renderTree || renderBlizzard || !this.blossomMotes.isEmpty()) {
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
                    if (renderTree && Ambience.isSakuraPetalPiles() && !this.petalPiles.isEmpty()) {
                        VertexConsumer pileBuf = this.imm.getBuffer(LAYER_PETAL_PILE);

                        for (SakuraThemeRenderer.PetalPile pile : this.petalPiles) {
                            pile.render(stack, pileBuf, camPos);
                        }
                    }

                    if (Ambience.isSakuraGlow()) {
                        boolean hasBloom =
                                !this.blossomMotes.isEmpty()
                                        || renderTree && !this.treePetals.isEmpty()
                                        || renderBlizzard && !this.blizzardPetals.isEmpty()
                                        || renderTree
                                                && Ambience.isSakuraPetalPiles()
                                                && !this.petalPiles.isEmpty();
                        if (hasBloom) {
                            VertexConsumer bloomBuf = this.imm.getBuffer(LAYER_GLOW_BLOOM);
                            if (renderTree && Ambience.isSakuraPetalPiles()) {
                                for (SakuraThemeRenderer.PetalPile pile : this.petalPiles) {
                                    pile.renderBloom(stack, bloomBuf, camPos);
                                }
                            }

                            for (SakuraThemeRenderer.BlossomMote mote : this.blossomMotes) {
                                mote.renderBloom(stack, bloomBuf, camPos, camRot, tickDelta);
                            }

                            if (renderTree) {
                                for (SakuraThemeRenderer.TreePetal p : this.treePetals) {
                                    if (p.type == 0) {
                                        p.renderGlow(
                                                stack,
                                                bloomBuf,
                                                camPos,
                                                camRot,
                                                tickDelta,
                                                p.getSize() * 2.2F,
                                                0.32F,
                                                255,
                                                185,
                                                218);
                                    } else {
                                        p.renderGlow(
                                                stack,
                                                bloomBuf,
                                                camPos,
                                                camRot,
                                                tickDelta,
                                                p.getSize() * 2.2F,
                                                0.32F,
                                                255,
                                                125,
                                                175);
                                    }
                                }
                            }

                            if (renderBlizzard) {
                                for (SakuraThemeRenderer.BlizzardPetal bp : this.blizzardPetals) {
                                    if (bp.type == 0) {
                                        bp.renderGlow(
                                                stack,
                                                bloomBuf,
                                                camPos,
                                                camRot,
                                                tickDelta,
                                                bp.getSize() * 2.2F,
                                                0.32F,
                                                255,
                                                185,
                                                218);
                                    } else {
                                        bp.renderGlow(
                                                stack,
                                                bloomBuf,
                                                camPos,
                                                camRot,
                                                tickDelta,
                                                bp.getSize() * 2.2F,
                                                0.32F,
                                                255,
                                                125,
                                                175);
                                    }
                                }
                            }
                        }

                        boolean hasSample =
                                !this.blossomMotes.isEmpty()
                                        || renderTree && !this.treePetals.isEmpty()
                                        || renderBlizzard && !this.blizzardPetals.isEmpty();
                        if (hasSample) {
                            VertexConsumer sampleBuf = this.imm.getBuffer(LAYER_GLOW_SAMPLE);

                            for (SakuraThemeRenderer.BlossomMote mote : this.blossomMotes) {
                                mote.renderSample(stack, sampleBuf, camPos, camRot, tickDelta);
                            }

                            if (renderTree) {
                                for (SakuraThemeRenderer.TreePetal px : this.treePetals) {
                                    if (px.type == 0) {
                                        px.renderGlow(
                                                stack,
                                                sampleBuf,
                                                camPos,
                                                camRot,
                                                tickDelta,
                                                px.getSize() * 1.1F,
                                                0.5F,
                                                255,
                                                235,
                                                245);
                                    } else {
                                        px.renderGlow(
                                                stack,
                                                sampleBuf,
                                                camPos,
                                                camRot,
                                                tickDelta,
                                                px.getSize() * 1.1F,
                                                0.5F,
                                                255,
                                                210,
                                                230);
                                    }
                                }
                            }

                            if (renderBlizzard) {
                                for (SakuraThemeRenderer.BlizzardPetal bpx : this.blizzardPetals) {
                                    if (bpx.type == 0) {
                                        bpx.renderGlow(
                                                stack,
                                                sampleBuf,
                                                camPos,
                                                camRot,
                                                tickDelta,
                                                bpx.getSize() * 1.1F,
                                                0.5F,
                                                255,
                                                235,
                                                245);
                                    } else {
                                        bpx.renderGlow(
                                                stack,
                                                sampleBuf,
                                                camPos,
                                                camRot,
                                                tickDelta,
                                                bpx.getSize() * 1.1F,
                                                0.5F,
                                                255,
                                                210,
                                                230);
                                    }
                                }
                            }
                        }
                    }

                    boolean hasPetal1 = false;
                    if (renderTree) {
                        for (SakuraThemeRenderer.TreePetal pxx : this.treePetals) {
                            if (pxx.type == 0) {
                                hasPetal1 = true;
                                break;
                            }
                        }
                    }

                    if (!hasPetal1 && renderBlizzard) {
                        for (SakuraThemeRenderer.BlizzardPetal bpxx : this.blizzardPetals) {
                            if (bpxx.type == 0) {
                                hasPetal1 = true;
                                break;
                            }
                        }
                    }

                    if (hasPetal1) {
                        VertexConsumer buf1 = this.imm.getBuffer(LAYER_PETAL_1);
                        if (renderTree) {
                            for (SakuraThemeRenderer.TreePetal pxxx : this.treePetals) {
                                if (pxxx.type == 0) {
                                    pxxx.render(stack, buf1, camPos, camRot, tickDelta);
                                }
                            }
                        }

                        if (renderBlizzard) {
                            for (SakuraThemeRenderer.BlizzardPetal bpxxx : this.blizzardPetals) {
                                if (bpxxx.type == 0) {
                                    bpxxx.render(stack, buf1, camPos, camRot, tickDelta);
                                }
                            }
                        }
                    }

                    boolean hasPetal2 = false;
                    if (renderTree) {
                        for (SakuraThemeRenderer.TreePetal pxxxx : this.treePetals) {
                            if (pxxxx.type == 1) {
                                hasPetal2 = true;
                                break;
                            }
                        }
                    }

                    if (!hasPetal2 && renderBlizzard) {
                        for (SakuraThemeRenderer.BlizzardPetal bpxxxx : this.blizzardPetals) {
                            if (bpxxxx.type == 1) {
                                hasPetal2 = true;
                                break;
                            }
                        }
                    }

                    if (hasPetal2) {
                        VertexConsumer buf2 = this.imm.getBuffer(LAYER_PETAL_2);
                        if (renderTree) {
                            for (SakuraThemeRenderer.TreePetal pxxxxx : this.treePetals) {
                                if (pxxxxx.type == 1) {
                                    pxxxxx.render(stack, buf2, camPos, camRot, tickDelta);
                                }
                            }
                        }

                        if (renderBlizzard) {
                            for (SakuraThemeRenderer.BlizzardPetal bpxxxxx : this.blizzardPetals) {
                                if (bpxxxxx.type == 1) {
                                    bpxxxxx.render(stack, buf2, camPos, camRot, tickDelta);
                                }
                            }
                        }
                    }

                    this.imm.draw();
                } catch (Throwable var16) {
                    var16.printStackTrace();
                } finally {
                    stack.pop();
                }
            }
        }
    }

    private static class BlizzardPetal {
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
        final int type;
        final float phase;
        final int maxAge;
        int age = 0;

        BlizzardPetal(double x, double y, double z, Random r) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.vy = -(0.024 + r.nextDouble() * 0.02);
            this.vx = 0.008 + (r.nextDouble() - 0.5) * 0.006;
            this.vz = 0.005 + (r.nextDouble() - 0.5) * 0.006;
            this.spin = this.prevSpin = (float) (r.nextDouble() * 360.0);
            this.spinSpeed = (float) ((r.nextBoolean() ? 1 : -1) * (0.8 + r.nextDouble() * 1.4));
            this.flutter = this.prevFlutter = 0.0F;
            this.sizeRel = (float) (0.85 + r.nextDouble() * 0.3);
            this.type = r.nextInt(2);
            this.maxAlpha = (float) (0.88 + r.nextDouble() * 0.12);
            this.phase = (float) (r.nextDouble() * Math.PI * 2.0);
            this.maxAge = 350 + r.nextInt(250);
        }

        public float getSize() {
            return this.sizeRel * Ambience.getSakuraBlizzardSize();
        }

        void update(ClientWorld world, Vec3d playerPos) {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.prevSpin = this.spin;
            this.prevFlutter = this.flutter;
            this.age++;
            float speedMult = Ambience.getSakuraBlizzardSpeed();
            double gentleSway = Math.sin(this.age * 0.035 + this.phase) * 0.008;
            double crossSway = Math.cos(this.age * 0.025 + this.phase) * 0.005;
            this.x = this.x + (this.vx + gentleSway) * MathHelper.clamp(speedMult, 0.2F, 2.5F);
            this.y = this.y + this.vy * speedMult;
            this.z = this.z + (this.vz + crossSway) * MathHelper.clamp(speedMult, 0.2F, 2.5F);
            this.spin = this.spin + this.spinSpeed * speedMult;
            this.flutter = (float) (Math.sin(this.age * 0.045 + this.phase) * 20.0);
        }

        boolean isDead(Vec3d playerPos) {
            double dx = this.x - playerPos.x;
            double dz = this.z - playerPos.z;
            return this.age >= this.maxAge
                    || dx * dx + dz * dz > 676.0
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
                float glowAlphaMult,
                int r,
                int g,
                int b) {
            double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
            double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
            double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
            float curAlpha = this.calculateAlpha();
            if (!(curAlpha <= 0.01F)) {
                stack.push();

                try {
                    stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                    stack.multiply(camRot);
                    Matrix4f mat = stack.peek().getPositionMatrix();
                    float h = glowSize * 0.5F;
                    int a = MathHelper.clamp((int) (255.0F * curAlpha * glowAlphaMult), 0, 255);
                    buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 0.0F).color(r, g, b, a);
                    buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 1.0F).color(r, g, b, a);
                    buf.vertex(mat, h, h, 0.0F).texture(1.0F, 1.0F).color(r, g, b, a);
                    buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 0.0F).color(r, g, b, a);
                } finally {
                    stack.pop();
                }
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

    private static class BlossomMote {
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
        final float size;

        BlossomMote(double x, double y, double z, Random r) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.vx = (r.nextDouble() - 0.5) * 0.008;
            this.vy = 0.004 + r.nextDouble() * 0.008;
            this.vz = (r.nextDouble() - 0.5) * 0.008;
            this.maxAge = 40 + r.nextInt(35);
            this.size = 0.03F + r.nextFloat() * 0.025F;
        }

        boolean isDead() {
            return this.age >= this.maxAge;
        }

        void update() {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.age++;
            this.x = this.x + this.vx;
            this.y = this.y + this.vy;
            this.z = this.z + this.vz;
            this.vx *= 0.96;
            this.vy *= 0.98;
            this.vz *= 0.96;
        }

        void renderBloom(
                MatrixStack stack,
                VertexConsumer buf,
                Vec3d camPos,
                Quaternionf camRot,
                float tickDelta) {
            float progress = (float) this.age / this.maxAge;
            float alpha = (float) Math.sin(progress * Math.PI) * 0.7F;
            if (!(alpha <= 0.01F)) {
                double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
                double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
                double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
                stack.push();

                try {
                    stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                    stack.multiply(camRot);
                    Matrix4f mat = stack.peek().getPositionMatrix();
                    float h = this.size * 2.4F * 0.5F;
                    int a = MathHelper.clamp((int) (255.0F * alpha * 0.4F), 0, 255);
                    buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 0.0F).color(255, 175, 205, a);
                    buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 1.0F).color(255, 175, 205, a);
                    buf.vertex(mat, h, h, 0.0F).texture(1.0F, 1.0F).color(255, 175, 205, a);
                    buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 0.0F).color(255, 175, 205, a);
                } finally {
                    stack.pop();
                }
            }
        }

        void renderSample(
                MatrixStack stack,
                VertexConsumer buf,
                Vec3d camPos,
                Quaternionf camRot,
                float tickDelta) {
            float progress = (float) this.age / this.maxAge;
            float alpha = (float) Math.sin(progress * Math.PI) * 0.9F;
            if (!(alpha <= 0.01F)) {
                double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
                double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
                double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
                stack.push();

                try {
                    stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                    stack.multiply(camRot);
                    Matrix4f mat = stack.peek().getPositionMatrix();
                    float h = this.size * 1.2F * 0.5F;
                    int a = MathHelper.clamp((int) (255.0F * alpha * 0.7F), 0, 255);
                    buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 0.0F).color(255, 235, 195, a);
                    buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 1.0F).color(255, 235, 195, a);
                    buf.vertex(mat, h, h, 0.0F).texture(1.0F, 1.0F).color(255, 235, 195, a);
                    buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 0.0F).color(255, 235, 195, a);
                } finally {
                    stack.pop();
                }
            }
        }
    }

    private static class PetalPile {
        final double x;
        final double y;
        final double z;
        final float size;
        final float rotation;
        final int maxAge;
        int age = 0;

        PetalPile(double x, double y, double z, float size) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.size = size;
            this.rotation = (float) (Math.random() * 360.0);
            this.maxAge = 500 + (int) (Math.random() * 350.0);
        }

        boolean update(Vec3d playerPos) {
            this.age++;
            double dx = this.x - playerPos.x;
            double dz = this.z - playerPos.z;
            return this.age >= this.maxAge || dx * dx + dz * dz > 900.0;
        }

        float getAlpha() {
            if (this.age < 20) {
                return this.age / 20.0F * 0.95F;
            } else {
                int remaining = this.maxAge - this.age;
                return remaining < 60 ? remaining / 60.0F * 0.95F : 0.95F;
            }
        }

        void renderBloom(MatrixStack stack, VertexConsumer buf, Vec3d camPos) {
            float a = this.getAlpha();
            if (!(a <= 0.01F)) {
                stack.push();

                try {
                    stack.translate(
                            this.x - camPos.x, this.y - camPos.y + 0.006, this.z - camPos.z);
                    stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(this.rotation));
                    Matrix4f mat = stack.peek().getPositionMatrix();
                    float h = this.size * 1.45F * 0.5F;
                    int aInt = MathHelper.clamp((int) (255.0F * a * 0.22F), 0, 255);
                    buf.vertex(mat, -h, 0.0F, -h).texture(0.0F, 0.0F).color(255, 185, 218, aInt);
                    buf.vertex(mat, -h, 0.0F, h).texture(0.0F, 1.0F).color(255, 185, 218, aInt);
                    buf.vertex(mat, h, 0.0F, h).texture(1.0F, 1.0F).color(255, 185, 218, aInt);
                    buf.vertex(mat, h, 0.0F, -h).texture(1.0F, 0.0F).color(255, 185, 218, aInt);
                } finally {
                    stack.pop();
                }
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

    private static class TreePetal {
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
        float pitch;
        float prevPitch;
        float roll;
        float prevRoll;
        final float sizeRel;
        final float maxAlpha;
        final int type;
        final float phase;
        final double heading;
        final int maxAge;
        int age = 0;
        boolean landed = false;
        double groundY = 0.0;

        TreePetal(double x, double y, double z, Random r) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.vy = -(0.01 + r.nextDouble() * 0.012);
            this.vx = 0.004 + (r.nextDouble() - 0.5) * 0.005;
            this.vz = 0.002 + (r.nextDouble() - 0.5) * 0.005;
            this.heading = r.nextDouble() * Math.PI * 2.0;
            this.spin = this.prevSpin = (float) (r.nextDouble() * 360.0);
            this.spinSpeed = (float) ((r.nextBoolean() ? 1 : -1) * (0.8 + r.nextDouble() * 1.6));
            this.pitch = this.prevPitch = 0.0F;
            this.roll = this.prevRoll = 0.0F;
            this.type = r.nextInt(2);
            this.sizeRel = (float) (0.85 + r.nextDouble() * 0.3);
            this.maxAlpha = (float) (0.9 + r.nextDouble() * 0.1);
            this.phase = (float) (r.nextDouble() * Math.PI * 2.0);
            this.maxAge = 400 + r.nextInt(250);
        }

        public float getSize() {
            return this.sizeRel * Ambience.getSakuraTreePetalSize();
        }

        void update(ClientWorld world, Vec3d playerPos) {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.prevSpin = this.spin;
            this.prevPitch = this.pitch;
            this.prevRoll = this.roll;
            this.age++;
            this.y = this.y + this.vy;
            double sway = Math.sin(this.age * 0.06 + this.phase) * 0.018;
            double crossSway = Math.cos(this.age * 0.045 + this.phase) * 0.012;
            this.x =
                    this.x
                            + (this.vx
                                    + Math.cos(this.heading) * sway
                                    - Math.sin(this.heading) * crossSway);
            this.z =
                    this.z
                            + (this.vz
                                    + Math.sin(this.heading) * sway
                                    + Math.cos(this.heading) * crossSway);
            this.spin = this.spin + this.spinSpeed;
            this.pitch = (float) (Math.sin(this.age * 0.07 + this.phase) * 20.0);
            this.roll = (float) (Math.cos(this.age * 0.055 + this.phase) * 22.0);
            BlockPos bpos = BlockPos.ofFloored(this.x, this.y - 0.03, this.z);
            BlockState state = world.getBlockState(bpos);
            if (!state.isAir()
                    && !(state.getBlock() instanceof LeavesBlock)
                    && !state.isIn(BlockTags.LEAVES)
                    && (state.blocksMovement() || state.isOpaque())) {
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
                    || dx * dx + dz * dz > 1024.0
                    || this.y < playerPos.y - 18.0
                    || this.y > playerPos.y + 26.0;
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
                float glowAlphaMult,
                int r,
                int g,
                int b) {
            double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
            double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
            double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
            float curAlpha = this.calculateAlpha();
            if (!(curAlpha <= 0.01F)) {
                stack.push();

                try {
                    stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                    stack.multiply(camRot);
                    Matrix4f mat = stack.peek().getPositionMatrix();
                    float h = glowSize * 0.5F;
                    int a = MathHelper.clamp((int) (255.0F * curAlpha * glowAlphaMult), 0, 255);
                    buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 0.0F).color(r, g, b, a);
                    buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 1.0F).color(r, g, b, a);
                    buf.vertex(mat, h, h, 0.0F).texture(1.0F, 1.0F).color(r, g, b, a);
                    buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 0.0F).color(r, g, b, a);
                } finally {
                    stack.pop();
                }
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
            float iPitch = MathHelper.lerp(tickDelta, this.prevPitch, this.pitch);
            float iRoll = MathHelper.lerp(tickDelta, this.prevRoll, this.roll);
            float curAlpha = this.calculateAlpha();
            stack.push();

            try {
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(iSpin));
                stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(iPitch));
                stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(iRoll));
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
