package diadlo.renderengine.render;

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
public final class HalloweenThemeRenderer {
    private static HalloweenThemeRenderer instance;
    public static final Identifier GLOW_BLOOM =
            Identifier.of("diadlo", "images/world/pt/dashbloom.png");
    public static final Identifier GLOW_SAMPLE =
            Identifier.of("diadlo", "images/world/pt/dashbloomsample.png");
    private static final RenderPipeline COLOR_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "halloween_insects_color"))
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
                            .withLocation(Identifier.of("diadlo", "halloween_insects_glow"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer COLOR_LAYER =
            RenderLayer.of(
                    "halloween_insects_color",
                    RenderSetup.builder(COLOR_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .build());
    private static final RenderLayer GLOW_BLOOM_LAYER =
            RenderLayer.of(
                    "halloween_insects_glow_bloom",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(8192)
                            .translucent()
                            .texture("Sampler0", GLOW_BLOOM)
                            .build());
    private static final RenderLayer GLOW_SAMPLE_LAYER =
            RenderLayer.of(
                    "halloween_insects_glow_sample",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(8192)
                            .translucent()
                            .texture("Sampler0", GLOW_SAMPLE)
                            .build());
    public static final Identifier TEX_LEAF_MAPLE =
            Identifier.of("diadlo", "textures/world/leaf_maple.png");
    public static final Identifier TEX_LEAF_OAK =
            Identifier.of("diadlo", "textures/world/leaf_oak.png");
    public static final Identifier TEX_LEAF_PILE =
            Identifier.of("diadlo", "textures/world/leaf_pile.png");
    private static final RenderPipeline LEAF_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "halloween_leaf_pipeline"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer LAYER_LEAF_MAPLE =
            RenderLayer.of(
                    "halloween_leaf_maple",
                    RenderSetup.builder(LEAF_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", TEX_LEAF_MAPLE)
                            .build());
    private static final RenderLayer LAYER_LEAF_OAK =
            RenderLayer.of(
                    "halloween_leaf_oak",
                    RenderSetup.builder(LEAF_PIPELINE)
                            .expectedBufferSize(16384)
                            .translucent()
                            .texture("Sampler0", TEX_LEAF_OAK)
                            .build());
    private static final RenderLayer LAYER_LEAF_PILE =
            RenderLayer.of(
                    "halloween_leaf_pile",
                    RenderSetup.builder(LEAF_PIPELINE)
                            .expectedBufferSize(32768)
                            .translucent()
                            .texture("Sampler0", TEX_LEAF_PILE)
                            .build());
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final Random random = new Random();
    private final List<HalloweenThemeRenderer.MothEntity> moths = new ArrayList<>();
    private final List<HalloweenThemeRenderer.ButterflyEntity> butterflies = new ArrayList<>();
    private final List<HalloweenThemeRenderer.PollenParticle> pollenParticles = new ArrayList<>();
    private final List<HalloweenThemeRenderer.FallingLeaf> fallingLeaves = new ArrayList<>();
    private final List<HalloweenThemeRenderer.LeafPile> leafPiles = new ArrayList<>();
    private BufferAllocator allocator;
    private Immediate imm;
    private static final float[] COS8 = new float[8];
    private static final float[] SIN8 = new float[8];
    private static final float[][] BF_FOREWING_OUTER;
    private static final float[][] BF_HINDWING_OUTER;
    private static final float[][] MOTH_WING_OUTER;

    public static HalloweenThemeRenderer getInstance() {
        if (instance == null) {
            instance = new HalloweenThemeRenderer();
        }

        return instance;
    }

    public void clear() {
        this.moths.clear();
        this.butterflies.clear();
        this.pollenParticles.clear();
        this.fallingLeaves.clear();
        this.leafPiles.clear();
        if (this.allocator != null) {
            this.allocator.close();
            this.allocator = null;
            this.imm = null;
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
                if (topY > world.getBottomY()) {
                    return new BlockPos(fallbackX, topY, fallbackZ);
                }
            }

            return null;
        }
    }

    private BlockPos findTreeCrown(ClientWorld world, Vec3d playerPos) {
        if (world == null) {
            return null;
        } else {
            for (int attempts = 0; attempts < 14; attempts++) {
                double dist = 4.0 + this.random.nextDouble() * 20.0;
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                int bx = (int) Math.floor(playerPos.x + Math.cos(angle) * dist);
                int bz = (int) Math.floor(playerPos.z + Math.sin(angle) * dist);
                if (world.isChunkLoaded(bx >> 4, bz >> 4)) {
                    int topY = world.getTopY(Type.MOTION_BLOCKING, bx, bz);
                    if (topY > world.getBottomY()) {
                        for (int y = topY; y >= Math.max(world.getBottomY(), topY - 7); y--) {
                            BlockPos pos = new BlockPos(bx, y, bz);
                            BlockState state = world.getBlockState(pos);
                            if (state.getBlock() instanceof LeavesBlock
                                    || state.isIn(BlockTags.LEAVES)) {
                                return pos;
                            }
                        }
                    }
                }
            }

            return null;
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
        if (this.mc.player != null && this.mc.world != null && Ambience.isHalloween()) {
            Vec3d playerPos = this.mc.player.getEyePos();
            if (!Ambience.isHalloweenInsects()) {
                this.moths.clear();
                this.butterflies.clear();
                this.pollenParticles.clear();
            } else {
                int targetMoths = (int) Ambience.mothCount.get().doubleValue();
                int targetButterflies = (int) Ambience.butterflyCount.get().doubleValue();

                for (HalloweenThemeRenderer.MothEntity m : this.moths) {
                    m.update();
                }

                this.moths.removeIf(m -> m.isDead(playerPos));
                long swarmMoths = this.moths.stream().filter(m -> m.isSwarmMoth).count();
                if (swarmMoths < 14L && this.moths.size() < targetMoths) {
                    BlockPos treePos = this.findTreeCrown(this.mc.world, playerPos);
                    if (treePos != null) {
                        double tx = treePos.getX() + 0.5;
                        double ty = treePos.getY() + 0.5;
                        double tz = treePos.getZ() + 0.5;
                        int swarmCount = Math.min(15, targetMoths - this.moths.size());

                        for (int i = 0; i < swarmCount; i++) {
                            this.moths.add(new HalloweenThemeRenderer.MothEntity(tx, ty, tz, true));
                        }
                    }
                }

                for (int spawnTries = 0;
                        this.moths.size() < targetMoths && spawnTries < 20;
                        spawnTries++) {
                    this.spawnMoth(this.mc.world, playerPos);
                }

                for (HalloweenThemeRenderer.ButterflyEntity b : this.butterflies) {
                    b.update(this.mc.world, this.pollenParticles);
                }

                this.butterflies.removeIf(b -> b.isDead(playerPos));

                for (int var28 = 0;
                        this.butterflies.size() < targetButterflies && var28 < 20;
                        var28++) {
                    this.spawnButterfly(this.mc.world, playerPos);
                }

                Iterator<HalloweenThemeRenderer.PollenParticle> it =
                        this.pollenParticles.iterator();

                while (it.hasNext()) {
                    HalloweenThemeRenderer.PollenParticle p = it.next();
                    p.update();
                    if (p.isDead()) {
                        it.remove();
                    }
                }
            }

            if (Ambience.isHalloweenLeafFall()) {
                int targetLeaves = Ambience.getHalloweenLeafCount();
                if (this.fallingLeaves.size() < targetLeaves) {
                    int toSpawn = Math.min(3, targetLeaves - this.fallingLeaves.size());

                    for (int i = 0; i < toSpawn; i++) {
                        BlockPos underside = this.findTreeLeavesUnderside(this.mc.world, playerPos);
                        if (underside != null) {
                            double sx = underside.getX() + 0.15 + this.random.nextDouble() * 0.7;
                            double sz = underside.getZ() + 0.15 + this.random.nextDouble() * 0.7;
                            double sy = underside.getY() - 0.05;
                            BlockPos bpos = BlockPos.ofFloored(sx, sy, sz);
                            if (this.mc.world.getBlockState(bpos).isAir()) {
                                this.fallingLeaves.add(
                                        new HalloweenThemeRenderer.FallingLeaf(
                                                sx, sy, sz, this.random));
                            }
                        }
                    }
                }

                if (Ambience.isHalloweenLeafPiles()
                        && this.leafPiles.size() < 45
                        && this.random.nextFloat() < 0.35F) {
                    BlockPos underside = this.findTreeLeavesUnderside(this.mc.world, playerPos);
                    if (underside != null) {
                        int gx = underside.getX();
                        int gz = underside.getZ();
                        Mutable mPos = new Mutable(gx, underside.getY() - 1, gz);

                        while (mPos.getY() > this.mc.world.getBottomY()
                                && (this.mc.world.getBlockState(mPos).isAir()
                                        || this.mc.world.getBlockState(mPos).getBlock()
                                                instanceof LeavesBlock)) {
                            mPos.move(0, -1, 0);
                        }

                        BlockState gState = this.mc.world.getBlockState(mPos);
                        if (!gState.isAir()
                                && !(gState.getBlock() instanceof LeavesBlock)
                                && (gState.blocksMovement() || gState.isOpaque())) {
                            double px = gx + 0.5 + (this.random.nextDouble() - 0.5) * 1.8;
                            double pz = gz + 0.5 + (this.random.nextDouble() - 0.5) * 1.8;
                            double py = mPos.getY() + 1.0 + 0.015;
                            this.leafPiles.add(
                                    new HalloweenThemeRenderer.LeafPile(
                                            px, py, pz, 0.45F + this.random.nextFloat() * 0.25F));
                        }
                    }
                }

                Iterator<HalloweenThemeRenderer.FallingLeaf> lIt = this.fallingLeaves.iterator();

                while (lIt.hasNext()) {
                    HalloweenThemeRenderer.FallingLeaf leaf = lIt.next();
                    leaf.update(this.mc.world, playerPos);
                    if (leaf.landed) {
                        if (Ambience.isHalloweenLeafPiles() && this.leafPiles.size() < 220) {
                            this.leafPiles.add(
                                    new HalloweenThemeRenderer.LeafPile(
                                            leaf.x,
                                            leaf.groundY + 0.015,
                                            leaf.z,
                                            Math.min(
                                                    0.65F,
                                                    leaf.size
                                                            * (2.2F
                                                                    + this.random.nextFloat()
                                                                            * 0.6F))));
                        }

                        lIt.remove();
                    } else if (leaf.isDead(playerPos)) {
                        lIt.remove();
                    }
                }

                Iterator<HalloweenThemeRenderer.LeafPile> pIt = this.leafPiles.iterator();

                while (pIt.hasNext()) {
                    HalloweenThemeRenderer.LeafPile p = pIt.next();
                    if (p.update(playerPos)) {
                        pIt.remove();
                    }
                }
            } else {
                this.fallingLeaves.clear();
                this.leafPiles.clear();
            }
        } else {
            this.clear();
        }
    }

    private void spawnMoth(ClientWorld world, Vec3d playerPos) {
        BlockPos spot = this.findFoliageSpot(world, playerPos, 2.0, 18.0);
        if (spot != null) {
            double sx = spot.getX() + 0.25 + this.random.nextDouble() * 0.5;
            double sz = spot.getZ() + 0.25 + this.random.nextDouble() * 0.5;
            double sy = spot.getY() + 0.06 + this.random.nextDouble() * 0.16;
            this.moths.add(new HalloweenThemeRenderer.MothEntity(sx, sy, sz, false));
        }
    }

    private void spawnButterfly(ClientWorld world, Vec3d playerPos) {
        BlockPos spot = this.findFoliageSpot(world, playerPos, 2.5, 20.0);
        if (spot != null) {
            double sx = spot.getX() + 0.25 + this.random.nextDouble() * 0.5;
            double sz = spot.getZ() + 0.25 + this.random.nextDouble() * 0.5;
            double sy = spot.getY() + 0.1 + this.random.nextDouble() * 0.22;
            this.butterflies.add(new HalloweenThemeRenderer.ButterflyEntity(sx, sy, sz));
        }
    }

    public void render(EventRender3D event) {
        if (this.mc.player != null && this.mc.world != null && Ambience.isHalloween()) {
            boolean renderInsects = Ambience.isHalloweenInsects();
            boolean renderLeaves = Ambience.isHalloweenLeafFall();
            if (renderInsects || renderLeaves) {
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
                    if (renderLeaves
                            && Ambience.isHalloweenLeafPiles()
                            && !this.leafPiles.isEmpty()) {
                        VertexConsumer pileBuf = this.imm.getBuffer(LAYER_LEAF_PILE);

                        for (HalloweenThemeRenderer.LeafPile pile : this.leafPiles) {
                            pile.render(stack, pileBuf, camPos);
                        }
                    }

                    if (renderLeaves && !this.fallingLeaves.isEmpty()) {
                        boolean hasMaple = false;
                        boolean hasOak = false;

                        for (HalloweenThemeRenderer.FallingLeaf leaf : this.fallingLeaves) {
                            if (leaf.type == 0) {
                                hasMaple = true;
                            } else if (leaf.type == 1) {
                                hasOak = true;
                            }
                        }

                        if (hasMaple) {
                            VertexConsumer mapleBuf = this.imm.getBuffer(LAYER_LEAF_MAPLE);

                            for (HalloweenThemeRenderer.FallingLeaf leafx : this.fallingLeaves) {
                                if (leafx.type == 0) {
                                    leafx.render(stack, mapleBuf, camPos, camRot, tickDelta);
                                }
                            }
                        }

                        if (hasOak) {
                            VertexConsumer oakBuf = this.imm.getBuffer(LAYER_LEAF_OAK);

                            for (HalloweenThemeRenderer.FallingLeaf leafxx : this.fallingLeaves) {
                                if (leafxx.type == 1) {
                                    leafxx.render(stack, oakBuf, camPos, camRot, tickDelta);
                                }
                            }
                        }
                    }

                    if (renderInsects) {
                        VertexConsumer colorBuf = this.imm.getBuffer(COLOR_LAYER);

                        for (HalloweenThemeRenderer.MothEntity moth : this.moths) {
                            moth.renderColor(stack, colorBuf, camPos, tickDelta);
                        }

                        for (HalloweenThemeRenderer.ButterflyEntity butterfly : this.butterflies) {
                            butterfly.renderColor(stack, colorBuf, camPos, tickDelta);
                        }

                        if (!Ambience.isInsectGlow()) {
                            VertexConsumer bloomBuf = this.imm.getBuffer(GLOW_BLOOM_LAYER);

                            for (HalloweenThemeRenderer.PollenParticle pollen :
                                    this.pollenParticles) {
                                pollen.renderBloom(stack, bloomBuf, camPos, camRot, tickDelta);
                            }
                        } else {
                            VertexConsumer bloomBuf = this.imm.getBuffer(GLOW_BLOOM_LAYER);

                            for (HalloweenThemeRenderer.MothEntity moth : this.moths) {
                                moth.renderBloom(stack, bloomBuf, camPos, camRot, tickDelta);
                            }

                            for (HalloweenThemeRenderer.ButterflyEntity butterfly :
                                    this.butterflies) {
                                butterfly.renderBloom(stack, bloomBuf, camPos, camRot, tickDelta);
                            }

                            for (HalloweenThemeRenderer.PollenParticle pollen :
                                    this.pollenParticles) {
                                pollen.renderBloom(stack, bloomBuf, camPos, camRot, tickDelta);
                            }

                            VertexConsumer sampleBuf = this.imm.getBuffer(GLOW_SAMPLE_LAYER);

                            for (HalloweenThemeRenderer.MothEntity moth : this.moths) {
                                moth.renderSample(stack, sampleBuf, camPos, camRot, tickDelta);
                            }

                            for (HalloweenThemeRenderer.ButterflyEntity butterfly :
                                    this.butterflies) {
                                butterfly.renderSample(stack, sampleBuf, camPos, camRot, tickDelta);
                            }

                            for (HalloweenThemeRenderer.PollenParticle pollen :
                                    this.pollenParticles) {
                                pollen.renderSample(stack, sampleBuf, camPos, camRot, tickDelta);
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
            VertexConsumer buf, Matrix4f mat, float sign, float zHead, int a, boolean isButterfly) {
        int r = isButterfly ? 35 : 180;
        int g = isButterfly ? 25 : 245;
        int b = isButterfly ? 25 : 190;
        float p0x = sign * 0.002F;
        float p0y = 0.0028F;
        float p0z = zHead;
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
        if (isButterfly) {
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
        } else {
            for (float t = 0.25F; t <= 0.85F; t += 0.2F) {
                float mx = MathHelper.lerp(t, p0x, p3x);
                float my = MathHelper.lerp(t, p0y, p3y);
                float mz = MathHelper.lerp(t, p0z, p3z);
                float combLen = 0.0035F;
                buf.vertex(mat, mx, my, mz).color(r, g, b, (int) (a * 0.75F));
                buf.vertex(mat, mx + sign * combLen, my + 0.0015F, mz)
                        .color(r, g, b, (int) (a * 0.75F));
                buf.vertex(mat, mx + sign * combLen, my + 0.0015F, mz - 8.0E-4F)
                        .color(r, g, b, (int) (a * 0.75F));
                buf.vertex(mat, mx, my, mz - 8.0E-4F).color(r, g, b, (int) (a * 0.75F));
            }
        }
    }

    static {
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI * 2.0 / 8.0;
            COS8[i] = (float) Math.cos(a);
            SIN8[i] = (float) Math.sin(a);
        }

        BF_FOREWING_OUTER =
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
        BF_HINDWING_OUTER =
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
        MOTH_WING_OUTER =
                new float[][] {
                    {0.0F, -0.006F},
                    {0.016F, -0.012F},
                    {0.032F, -0.016F},
                    {0.046F, -0.014F},
                    {0.054F, -0.007F},
                    {0.052F, 0.003F},
                    {0.044F, 0.013F},
                    {0.033F, 0.021F},
                    {0.02F, 0.026F},
                    {0.009F, 0.019F},
                    {0.0F, 0.007F}
                };
    }

    private static class ButterflyEntity {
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
        int behaviorState = 1;
        int stateTimer;
        float wingAngle = 65.0F;

        ButterflyEntity(double x, double y, double z) {
            this.homeX = this.x = this.prevX = this.targetX = x;
            this.homeY = this.y = this.prevY = this.targetY = y;
            this.homeZ = this.z = this.prevZ = z;
            Random r = new Random();
            this.phase = r.nextDouble() * Math.PI * 2.0;
            this.maxAge = 750 + r.nextInt(500);
            this.yaw = this.prevYaw = (float) (r.nextDouble() * 360.0);
            this.pitch = this.prevPitch = 0.0F;
            this.roll = this.prevRoll = 0.0F;
            this.behaviorState = 1;
            this.stateTimer = 60 + r.nextInt(90);
            this.wingAngle = 65.0F;
        }

        boolean isDead(Vec3d playerPos) {
            double dx = this.x - playerPos.x;
            double dz = this.z - playerPos.z;
            return this.age >= this.maxAge || dx * dx + dz * dz > 1156.0;
        }

        float getAlpha() {
            float fadeIn = Math.min(1.0F, this.age / 25.0F);
            float fadeOut = Math.min(1.0F, (this.maxAge - this.age) / 35.0F);
            return Math.max(0.0F, fadeIn * fadeOut);
        }

        void update(ClientWorld world, List<HalloweenThemeRenderer.PollenParticle> pollenList) {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.prevYaw = this.yaw;
            this.prevPitch = this.pitch;
            this.prevRoll = this.roll;
            this.age++;
            if (--this.stateTimer <= 0) {
                Random r = new Random();
                if (this.behaviorState == 1) {
                    this.behaviorState = 0;
                    double a = r.nextDouble() * Math.PI * 2.0;
                    double dist = 0.6 + r.nextDouble() * 1.4;
                    this.targetX = this.homeX + Math.cos(a) * dist;
                    this.targetZ = this.homeZ + Math.sin(a) * dist;
                    this.targetY = this.homeY + 0.25 + r.nextDouble() * 0.4;
                    this.stateTimer = 80 + r.nextInt(90);

                    for (int k = 0; k < 3; k++) {
                        pollenList.add(
                                new HalloweenThemeRenderer.PollenParticle(this.x, this.y, this.z));
                    }
                } else {
                    this.behaviorState = 1;
                    this.targetY = this.homeY + 0.08;
                    this.velX = this.velY = this.velZ = 0.0;
                    this.stateTimer = 90 + r.nextInt(150);
                }
            }

            if (this.behaviorState == 0) {
                double dx = this.targetX - this.x;
                double dy = this.targetY - this.y;
                double dz = this.targetZ - this.z;
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dist > 0.03) {
                    double speed = 0.009;
                    this.velX += dx / dist * speed;
                    this.velY += dy / dist * speed * 0.7;
                    this.velZ += dz / dist * speed;
                }

                this.velX *= 0.88;
                this.velY *= 0.88;
                this.velZ *= 0.88;
                this.x = this.x + this.velX;
                this.y = this.y + this.velY;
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
                    float targetRoll = MathHelper.clamp(turnRate * 0.8F, -22.0F, 22.0F);
                    this.roll = MathHelper.lerp(0.08F, this.roll, targetRoll);
                }

                float flapCycle = (float) Math.sin(this.age * 0.28 + this.phase);
                this.wingAngle = flapCycle * 38.0F + 20.0F;
            } else {
                double fan = Math.sin(this.age * 0.045 + this.phase);
                this.wingAngle = (float) (62.0 + Math.max(0.0, fan) * 14.0);
                this.pitch = MathHelper.lerp(0.1F, this.pitch, 0.0F);
                this.roll = MathHelper.lerp(0.1F, this.roll, 0.0F);
                if (this.age % 5 == 0 && Math.random() < 0.65) {
                    pollenList.add(
                            new HalloweenThemeRenderer.PollenParticle(
                                    this.x + (Math.random() - 0.5) * 0.06,
                                    this.y + 0.02 + Math.random() * 0.04,
                                    this.z + (Math.random() - 0.5) * 0.06));
                }
            }
        }

        void renderColor(
                MatrixStack stack, VertexConsumer colorBuf, Vec3d camPos, float tickDelta) {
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
                Matrix4f mat = stack.peek().getPositionMatrix();
                int bodyA = (int) (alpha * 245.0F);
                HalloweenThemeRenderer.renderDome(
                        colorBuf, mat, -0.01F, 0.0033F, 0.003F, -0.016F, 38, 28, 28, bodyA, true);
                HalloweenThemeRenderer.renderEye(
                        colorBuf, mat, -0.0028F, 0.001F, -0.0125F, 0.0016F, 55, 38, 30, bodyA);
                HalloweenThemeRenderer.renderEye(
                        colorBuf, mat, 0.0028F, 0.001F, -0.0125F, 0.0016F, 55, 38, 30, bodyA);
                HalloweenThemeRenderer.renderCurvedAntenna(
                        colorBuf, mat, -1.0F, -0.012F, bodyA, true);
                HalloweenThemeRenderer.renderCurvedAntenna(
                        colorBuf, mat, 1.0F, -0.012F, bodyA, true);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, -0.01F, 0.0033F, 0.003F, -0.004F, 0.0052F, 0.0046F, 34, 25,
                        25, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, -0.004F, 0.0052F, 0.0046F, 0.003F, 0.0046F, 0.004F, 34, 25,
                        25, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, 0.003F, 0.0044F, 0.0038F, 0.007F, 0.0042F, 0.0036F, 28, 20,
                        20, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, 0.007F, 0.0042F, 0.0036F, 0.011F, 0.0038F, 0.0032F, 26, 19,
                        19, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, 0.011F, 0.0038F, 0.0032F, 0.015F, 0.0031F, 0.0026F, 24, 18,
                        18, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, 0.015F, 0.0031F, 0.0026F, 0.019F, 0.0022F, 0.0018F, 22, 16,
                        16, bodyA);
                HalloweenThemeRenderer.renderDome(
                        colorBuf, mat, 0.019F, 0.0022F, 0.0018F, 0.023F, 20, 15, 15, bodyA, false);
                int orangeA = (int) (alpha * 230.0F);
                int borderA = (int) (alpha * 245.0F);
                int dotA = (int) (alpha * 250.0F);
                int veinA = (int) (alpha * 235.0F);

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
                        float p0x = HalloweenThemeRenderer.BF_FOREWING_OUTER[k][0] * sign;
                        float p0z = HalloweenThemeRenderer.BF_FOREWING_OUTER[k][1];
                        float p1x = HalloweenThemeRenderer.BF_FOREWING_OUTER[k + 1][0] * sign;
                        float p1z = HalloweenThemeRenderer.BF_FOREWING_OUTER[k + 1][1];
                        float q0x = p0x * 0.82F;
                        float q0z = p0z * 0.82F - 0.001F;
                        float q1x = p1x * 0.82F;
                        float q1z = p1z * 0.82F - 0.001F;
                        colorBuf.vertex(wMat, p0x, 0.0F, p0z).color(26, 18, 18, borderA);
                        colorBuf.vertex(wMat, p1x, 0.0F, p1z).color(26, 18, 18, borderA);
                        colorBuf.vertex(wMat, q1x, 0.0F, q1z).color(30, 20, 20, borderA);
                        colorBuf.vertex(wMat, q0x, 0.0F, q0z).color(30, 20, 20, borderA);
                        colorBuf.vertex(wMat, rootX, rootY, rootZ).color(255, 185, 45, orangeA);
                        colorBuf.vertex(wMat, q0x, 0.0F, q0z).color(245, 125, 20, orangeA);
                        colorBuf.vertex(wMat, q1x, 0.0F, q1z).color(235, 105, 15, orangeA);
                        colorBuf.vertex(wMat, rootX, rootY, rootZ).color(255, 185, 45, orangeA);
                        if (k >= 4 && k <= 9) {
                            float dotX = (p0x + q0x) * 0.5F;
                            float dotZ = (p0z + q0z) * 0.5F;
                            float ds = 9.0E-4F;
                            colorBuf.vertex(wMat, dotX - ds, 2.0E-4F, dotZ - ds)
                                    .color(255, 255, 255, dotA);
                            colorBuf.vertex(wMat, dotX + ds, 2.0E-4F, dotZ - ds)
                                    .color(255, 255, 255, dotA);
                            colorBuf.vertex(wMat, dotX + ds, 2.0E-4F, dotZ + ds)
                                    .color(255, 255, 255, dotA);
                            colorBuf.vertex(wMat, dotX - ds, 2.0E-4F, dotZ + ds)
                                    .color(255, 255, 255, dotA);
                        }

                        if (k == 2 || k == 4 || k == 6 || k == 8 || k == 10) {
                            float vw = 4.5E-4F;
                            colorBuf.vertex(wMat, rootX, rootY + 1.0E-4F, rootZ)
                                    .color(45, 30, 25, veinA);
                            colorBuf.vertex(wMat, q0x - vw * sign, 1.0E-4F, q0z)
                                    .color(45, 30, 25, veinA);
                            colorBuf.vertex(wMat, q0x + vw * sign, 1.0E-4F, q0z)
                                    .color(45, 30, 25, veinA);
                            colorBuf.vertex(wMat, rootX, rootY + 1.0E-4F, rootZ)
                                    .color(45, 30, 25, veinA);
                        }
                    }

                    float hindRootX = 0.0F;
                    float hindRootY = -5.0E-4F;
                    float hindRootZ = 0.008F;

                    for (int k = 0; k < 8; k++) {
                        float p0xx = HalloweenThemeRenderer.BF_HINDWING_OUTER[k][0] * sign;
                        float p0zx = HalloweenThemeRenderer.BF_HINDWING_OUTER[k][1];
                        float p1xx = HalloweenThemeRenderer.BF_HINDWING_OUTER[k + 1][0] * sign;
                        float p1zx = HalloweenThemeRenderer.BF_HINDWING_OUTER[k + 1][1];
                        float q0xx = p0xx * 0.8F;
                        float q0zx = p0zx * 0.8F + 0.002F;
                        float q1xx = p1xx * 0.8F;
                        float q1zx = p1zx * 0.8F + 0.002F;
                        colorBuf.vertex(wMat, p0xx, 0.0F, p0zx).color(26, 18, 18, borderA);
                        colorBuf.vertex(wMat, p1xx, 0.0F, p1zx).color(26, 18, 18, borderA);
                        colorBuf.vertex(wMat, q1xx, 0.0F, q1zx).color(30, 20, 20, borderA);
                        colorBuf.vertex(wMat, q0xx, 0.0F, q0zx).color(30, 20, 20, borderA);
                        colorBuf.vertex(wMat, hindRootX, hindRootY, hindRootZ)
                                .color(255, 175, 40, orangeA);
                        colorBuf.vertex(wMat, q0xx, 0.0F, q0zx).color(240, 115, 20, orangeA);
                        colorBuf.vertex(wMat, q1xx, 0.0F, q1zx).color(230, 95, 15, orangeA);
                        colorBuf.vertex(wMat, hindRootX, hindRootY, hindRootZ)
                                .color(255, 175, 40, orangeA);
                        if (k >= 3 && k <= 6) {
                            float dotX = (p0xx + q0xx) * 0.5F;
                            float dotZ = (p0zx + q0zx) * 0.5F;
                            float ds = 8.0E-4F;
                            colorBuf.vertex(wMat, dotX - ds, 2.0E-4F, dotZ - ds)
                                    .color(255, 255, 255, dotA);
                            colorBuf.vertex(wMat, dotX + ds, 2.0E-4F, dotZ - ds)
                                    .color(255, 255, 255, dotA);
                            colorBuf.vertex(wMat, dotX + ds, 2.0E-4F, dotZ + ds)
                                    .color(255, 255, 255, dotA);
                            colorBuf.vertex(wMat, dotX - ds, 2.0E-4F, dotZ + ds)
                                    .color(255, 255, 255, dotA);
                        }

                        if (k == 2 || k == 4 || k == 6) {
                            float vw = 4.5E-4F;
                            colorBuf.vertex(wMat, hindRootX, hindRootY + 1.0E-4F, hindRootZ)
                                    .color(45, 30, 25, veinA);
                            colorBuf.vertex(wMat, q0xx - vw * sign, 1.0E-4F, q0zx)
                                    .color(45, 30, 25, veinA);
                            colorBuf.vertex(wMat, q0xx + vw * sign, 1.0E-4F, q0zx)
                                    .color(45, 30, 25, veinA);
                            colorBuf.vertex(wMat, hindRootX, hindRootY + 1.0E-4F, hindRootZ)
                                    .color(45, 30, 25, veinA);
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
                float pulse = 0.88F + (float) Math.sin(this.age * 0.14F + this.phase) * 0.12F;
                if (this.behaviorState == 0) {
                    pulse *= 1.15F;
                }

                float glowSize = 0.22F * pulse;
                HalloweenThemeRenderer.drawGlowQuad(
                        bloomBuf, gMat, glowSize, 255, 130, 25, alpha * 0.4F);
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
                float pulse = 0.88F + (float) Math.sin(this.age * 0.14F + this.phase) * 0.12F;
                if (this.behaviorState == 0) {
                    pulse *= 1.15F;
                }

                float glowSize = 0.105F * pulse;
                HalloweenThemeRenderer.drawGlowQuad(
                        sampleBuf, gMat, glowSize, 255, 215, 55, alpha * 0.65F);
                stack.pop();
            }
        }
    }

    public static class FallingLeaf {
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
        final float size;
        final float maxAlpha;
        final int type;
        final float phase;
        final double heading;
        final int maxAge;
        int age = 0;
        boolean landed = false;
        double groundY = 0.0;

        FallingLeaf(double x, double y, double z, Random r) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            this.vy = -(0.012 + r.nextDouble() * 0.012);
            this.vx = 0.005 + (r.nextDouble() - 0.5) * 0.006;
            this.vz = 0.003 + (r.nextDouble() - 0.5) * 0.006;
            this.heading = r.nextDouble() * Math.PI * 2.0;
            this.spin = this.prevSpin = (float) (r.nextDouble() * 360.0);
            this.spinSpeed = (float) ((r.nextBoolean() ? 1 : -1) * (0.6 + r.nextDouble() * 1.4));
            this.pitch = this.prevPitch = 0.0F;
            this.roll = this.prevRoll = 0.0F;
            this.type = r.nextInt(2);
            float baseSize = Ambience.getHalloweenLeafSize();
            this.size = baseSize * (0.85F + (float) r.nextDouble() * 0.3F);
            this.maxAlpha = (float) (0.92 + r.nextDouble() * 0.08);
            this.phase = (float) (r.nextDouble() * Math.PI * 2.0);
            this.maxAge = 400 + r.nextInt(300);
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
            double sway = Math.sin(this.age * 0.055 + this.phase) * 0.02;
            double crossSway = Math.cos(this.age * 0.04 + this.phase) * 0.014;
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
            this.pitch = (float) (Math.sin(this.age * 0.065 + this.phase) * 22.0);
            this.roll = (float) (Math.cos(this.age * 0.055 + this.phase) * 24.0);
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
            float curAlpha = this.maxAlpha;
            if (this.age < 15) {
                curAlpha *= this.age / 15.0F;
            }

            int remaining = this.maxAge - this.age;
            if (remaining < 30) {
                curAlpha *= remaining / 30.0F;
            }

            stack.push();

            try {
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(iSpin));
                stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(iPitch));
                stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(iRoll));
                Matrix4f mat = stack.peek().getPositionMatrix();
                float h = this.size * 0.5F;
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

    public static class LeafPile {
        final double x;
        final double y;
        final double z;
        final float size;
        final float rotation;
        final int maxAge;
        int age = 0;

        LeafPile(double x, double y, double z, float size) {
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
                return this.age / 20.0F * 0.92F;
            } else {
                int remaining = this.maxAge - this.age;
                return remaining < 80 ? remaining / 80.0F * 0.92F : 0.92F;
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

    private static class MothEntity {
        final double homeX;
        final double homeY;
        final double homeZ;
        final boolean isSwarmMoth;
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
        int age;
        final int maxAge;
        final double phase;
        final double swarmRadius;
        final double swarmSpeed;
        final double swarmHeightOffset;
        boolean isResting;
        int stateTimer;
        float flap;

        MothEntity(double x, double y, double z, boolean isSwarm) {
            this.homeX = this.x = this.prevX = this.targetX = x;
            this.homeY = this.y = this.prevY = this.targetY = y;
            this.homeZ = this.z = this.prevZ = this.targetZ = z;
            this.isSwarmMoth = isSwarm;
            Random r = new Random();
            this.phase = r.nextDouble() * Math.PI * 2.0;
            this.maxAge = 650 + r.nextInt(450);
            this.yaw = this.prevYaw = (float) (r.nextDouble() * 360.0);
            if (isSwarm) {
                this.isResting = false;
                this.swarmRadius = 1.3 + r.nextDouble() * 1.6;
                this.swarmSpeed = (0.024 + r.nextDouble() * 0.016) * (r.nextBoolean() ? 1 : -1);
                this.swarmHeightOffset = (r.nextDouble() - 0.4) * 1.5;
                this.stateTimer = 99999;
            } else {
                this.isResting = true;
                this.swarmRadius = 0.0;
                this.swarmSpeed = 0.0;
                this.swarmHeightOffset = 0.0;
                this.stateTimer = 60 + r.nextInt(100);
            }
        }

        boolean isDead(Vec3d playerPos) {
            double dx = this.x - playerPos.x;
            double dz = this.z - playerPos.z;
            return this.age >= this.maxAge || dx * dx + dz * dz > 1024.0;
        }

        float getAlpha() {
            float fadeIn = Math.min(1.0F, this.age / 20.0F);
            float fadeOut = Math.min(1.0F, (this.maxAge - this.age) / 30.0F);
            return Math.max(0.0F, fadeIn * fadeOut);
        }

        void update() {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.prevYaw = this.yaw;
            this.age++;
            if (this.isSwarmMoth) {
                double t = this.age * this.swarmSpeed + this.phase;
                this.targetX =
                        this.homeX + Math.cos(t) * this.swarmRadius + Math.sin(t * 1.8) * 0.35;
                this.targetZ =
                        this.homeZ + Math.sin(t) * this.swarmRadius + Math.cos(t * 1.5) * 0.35;
                this.targetY = this.homeY + this.swarmHeightOffset + Math.sin(t * 2.4) * 0.25;
                double dx = this.targetX - this.x;
                double dy = this.targetY - this.y;
                double dz = this.targetZ - this.z;
                this.velX += dx * 0.018;
                this.velY += dy * 0.02;
                this.velZ += dz * 0.018;
                this.velX *= 0.88;
                this.velY *= 0.88;
                this.velZ *= 0.88;
                this.x = this.x + this.velX;
                this.y = this.y + this.velY;
                this.z = this.z + this.velZ;
                double horizDist = this.velX * this.velX + this.velZ * this.velZ;
                if (horizDist > 1.0E-5) {
                    float targetYaw =
                            (float) Math.toDegrees(Math.atan2(this.velZ, this.velX)) - 90.0F;
                    this.yaw = MathHelper.lerpAngleDegrees(0.14F, this.yaw, targetYaw);
                }

                this.flap = (float) Math.sin(this.age * 1.6 + this.phase) * 28.0F;
            } else {
                if (--this.stateTimer <= 0) {
                    Random r = new Random();
                    if (this.isResting) {
                        this.isResting = false;
                        double a = r.nextDouble() * Math.PI * 2.0;
                        double dist = 0.15 + r.nextDouble() * 0.35;
                        this.targetX = this.homeX + Math.cos(a) * dist;
                        this.targetZ = this.homeZ + Math.sin(a) * dist;
                        this.targetY = this.homeY + 0.1 + r.nextDouble() * 0.2;
                        this.stateTimer = 40 + r.nextInt(50);
                    } else {
                        this.isResting = true;
                        this.targetY = this.homeY + 0.04;
                        this.velX = this.velY = this.velZ = 0.0;
                        this.stateTimer = 80 + r.nextInt(140);
                    }
                }

                if (!this.isResting) {
                    double dx = this.targetX - this.x;
                    double dy = this.targetY - this.y;
                    double dz = this.targetZ - this.z;
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > 0.02) {
                        double speed = 0.007;
                        this.velX += dx / dist * speed;
                        this.velY += dy / dist * speed * 0.6;
                        this.velZ += dz / dist * speed;
                    }

                    this.velX *= 0.85;
                    this.velY *= 0.85;
                    this.velZ *= 0.85;
                    this.x = this.x + this.velX;
                    this.y = this.y + this.velY;
                    this.z = this.z + this.velZ;
                    double horizDist = this.velX * this.velX + this.velZ * this.velZ;
                    if (horizDist > 1.0E-5) {
                        float targetYaw =
                                (float) Math.toDegrees(Math.atan2(this.velZ, this.velX)) - 90.0F;
                        this.yaw = MathHelper.lerpAngleDegrees(0.15F, this.yaw, targetYaw);
                    }

                    this.flap = (float) Math.sin(this.age * 1.5 + this.phase) * 26.0F;
                } else {
                    float twitch = (float) Math.sin(this.age * 0.06 + this.phase);
                    this.flap = twitch > 0.85F ? (twitch - 0.85F) * 18.0F : 0.0F;
                }
            }
        }

        void renderColor(
                MatrixStack stack, VertexConsumer colorBuf, Vec3d camPos, float tickDelta) {
            float alpha = this.getAlpha();
            if (!(alpha <= 0.01F)) {
                double ix = MathHelper.lerp(tickDelta, this.prevX, this.x);
                double iy = MathHelper.lerp(tickDelta, this.prevY, this.y);
                double iz = MathHelper.lerp(tickDelta, this.prevZ, this.z);
                float iYaw = MathHelper.lerpAngleDegrees(tickDelta, this.prevYaw, this.yaw);
                stack.push();
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-iYaw));
                Matrix4f mat = stack.peek().getPositionMatrix();
                int bodyA = (int) (alpha * 240.0F);
                HalloweenThemeRenderer.renderDome(
                        colorBuf, mat, -0.008F, 0.0038F, 0.0034F, -0.014F, 155, 250, 175, bodyA,
                        true);
                HalloweenThemeRenderer.renderCurvedAntenna(
                        colorBuf, mat, -1.0F, -0.01F, bodyA, false);
                HalloweenThemeRenderer.renderCurvedAntenna(
                        colorBuf, mat, 1.0F, -0.01F, bodyA, false);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, -0.008F, 0.0038F, 0.0034F, -0.002F, 0.0062F, 0.0052F, 125,
                        240, 145, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, -0.002F, 0.0062F, 0.0052F, 0.004F, 0.0055F, 0.0046F, 135,
                        245, 155, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, 0.004F, 0.0052F, 0.0043F, 0.008F, 0.0048F, 0.0039F, 145, 250,
                        165, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, 0.008F, 0.0048F, 0.0039F, 0.012F, 0.004F, 0.0032F, 150, 252,
                        170, bodyA);
                HalloweenThemeRenderer.renderCapsuleSegment(
                        colorBuf, mat, 0.012F, 0.004F, 0.0032F, 0.016F, 0.0028F, 0.0022F, 155, 255,
                        175, bodyA);
                HalloweenThemeRenderer.renderDome(
                        colorBuf, mat, 0.016F, 0.0028F, 0.0022F, 0.02F, 160, 255, 180, bodyA,
                        false);
                int wingA = (int) (alpha * 190.0F);
                int borderA = (int) (alpha * 170.0F);
                int veinA = (int) (alpha * 210.0F);
                int spotA = (int) (alpha * 215.0F);

                for (int side = 0; side < 2; side++) {
                    float sign = side == 0 ? -1.0F : 1.0F;
                    float angle = side == 0 ? this.flap : -this.flap;
                    stack.push();
                    stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
                    Matrix4f wMat = stack.peek().getPositionMatrix();
                    float rootX = 0.0F;
                    float rootY = 0.001F;
                    float rootZ = 0.0F;

                    for (int k = 0; k < 10; k++) {
                        float p0x = HalloweenThemeRenderer.MOTH_WING_OUTER[k][0] * sign;
                        float p0z = HalloweenThemeRenderer.MOTH_WING_OUTER[k][1];
                        float p1x = HalloweenThemeRenderer.MOTH_WING_OUTER[k + 1][0] * sign;
                        float p1z = HalloweenThemeRenderer.MOTH_WING_OUTER[k + 1][1];
                        float q0x = p0x * 0.82F;
                        float q0z = p0z * 0.82F;
                        float q1x = p1x * 0.82F;
                        float q1z = p1z * 0.82F;
                        colorBuf.vertex(wMat, p0x, 0.0F, p0z).color(90, 235, 120, borderA);
                        colorBuf.vertex(wMat, p1x, 0.0F, p1z).color(90, 235, 120, borderA);
                        colorBuf.vertex(wMat, q1x, 0.0F, q1z).color(130, 245, 155, borderA);
                        colorBuf.vertex(wMat, q0x, 0.0F, q0z).color(130, 245, 155, borderA);
                        colorBuf.vertex(wMat, rootX, rootY, rootZ).color(210, 255, 225, wingA);
                        colorBuf.vertex(wMat, q0x, 0.0F, q0z).color(170, 255, 195, wingA);
                        colorBuf.vertex(wMat, q1x, 0.0F, q1z).color(150, 245, 175, wingA);
                        colorBuf.vertex(wMat, rootX, rootY, rootZ).color(210, 255, 225, wingA);
                        if (k == 2 || k == 4 || k == 7) {
                            float vw = 5.0E-4F;
                            colorBuf.vertex(wMat, rootX, rootY + 1.0E-4F, rootZ)
                                    .color(225, 255, 240, veinA);
                            colorBuf.vertex(wMat, q0x - vw * sign, 1.0E-4F, q0z)
                                    .color(225, 255, 240, veinA);
                            colorBuf.vertex(wMat, q0x + vw * sign, 1.0E-4F, q0z)
                                    .color(225, 255, 240, veinA);
                            colorBuf.vertex(wMat, rootX, rootY + 1.0E-4F, rootZ)
                                    .color(225, 255, 240, veinA);
                        }
                    }

                    float spotCx = 0.026F * sign;
                    float spotCz = 0.002F;
                    float spotR = 0.0042F;

                    for (int i = 0; i < 8; i++) {
                        int next = i + 1 & 7;
                        float ca0 = HalloweenThemeRenderer.COS8[i];
                        float sa0 = HalloweenThemeRenderer.SIN8[i];
                        float ca1 = HalloweenThemeRenderer.COS8[next];
                        float sa1 = HalloweenThemeRenderer.SIN8[next];
                        colorBuf.vertex(wMat, spotCx + ca0 * spotR, 2.0E-4F, spotCz + sa0 * spotR)
                                .color(55, 160, 85, spotA);
                        colorBuf.vertex(wMat, spotCx + ca1 * spotR, 2.0E-4F, spotCz + sa1 * spotR)
                                .color(55, 160, 85, spotA);
                        colorBuf.vertex(
                                        wMat,
                                        spotCx + ca1 * (spotR * 0.6F),
                                        2.0E-4F,
                                        spotCz + sa1 * (spotR * 0.6F))
                                .color(225, 255, 235, spotA);
                        colorBuf.vertex(
                                        wMat,
                                        spotCx + ca0 * (spotR * 0.6F),
                                        2.0E-4F,
                                        spotCz + sa0 * (spotR * 0.6F))
                                .color(225, 255, 235, spotA);
                        colorBuf.vertex(
                                        wMat,
                                        spotCx + ca0 * (spotR * 0.6F),
                                        3.0E-4F,
                                        spotCz + sa0 * (spotR * 0.6F))
                                .color(225, 255, 235, spotA);
                        colorBuf.vertex(
                                        wMat,
                                        spotCx + ca1 * (spotR * 0.6F),
                                        3.0E-4F,
                                        spotCz + sa1 * (spotR * 0.6F))
                                .color(225, 255, 235, spotA);
                        colorBuf.vertex(wMat, spotCx, 3.0E-4F, spotCz).color(45, 120, 65, spotA);
                        colorBuf.vertex(wMat, spotCx, 3.0E-4F, spotCz).color(45, 120, 65, spotA);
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
                float pulse = 0.85F + (float) Math.sin(this.age * 0.16F + this.phase) * 0.15F;
                float baseScale = this.isSwarmMoth ? 1.25F : 1.0F;
                float glowSize = 0.22F * baseScale * pulse;
                HalloweenThemeRenderer.drawGlowQuad(
                        bloomBuf, gMat, glowSize, 75, 255, 135, alpha * 0.42F);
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
                float pulse = 0.85F + (float) Math.sin(this.age * 0.16F + this.phase) * 0.15F;
                float baseScale = this.isSwarmMoth ? 1.25F : 1.0F;
                float glowSize = 0.11F * baseScale * pulse;
                HalloweenThemeRenderer.drawGlowQuad(
                        sampleBuf, gMat, glowSize, 180, 255, 220, alpha * 0.68F);
                stack.pop();
            }
        }
    }

    private static class PollenParticle {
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
        final int r;
        final int g;
        final int b;

        PollenParticle(double x, double y, double z) {
            this.x = this.prevX = x;
            this.y = this.prevY = y;
            this.z = this.prevZ = z;
            Random rnd = new Random();
            this.vx = (rnd.nextDouble() - 0.5) * 0.005;
            this.vy = 0.003 + rnd.nextDouble() * 0.005;
            this.vz = (rnd.nextDouble() - 0.5) * 0.005;
            this.maxAge = 35 + rnd.nextInt(30);
            this.size = 0.022F + rnd.nextFloat() * 0.018F;
            this.r = 255;
            this.g = 205 + rnd.nextInt(40);
            this.b = 40 + rnd.nextInt(40);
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
            this.vx *= 0.94;
            this.vy *= 0.96;
            this.vz *= 0.94;
        }

        void renderBloom(
                MatrixStack stack,
                VertexConsumer bloomBuf,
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
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                Matrix4f mat = stack.peek().getPositionMatrix();
                HalloweenThemeRenderer.drawGlowQuad(
                        bloomBuf, mat, this.size * 2.6F, this.r, this.g, this.b, alpha * 0.4F);
                stack.pop();
            }
        }

        void renderSample(
                MatrixStack stack,
                VertexConsumer sampleBuf,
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
                stack.translate(ix - camPos.x, iy - camPos.y, iz - camPos.z);
                stack.multiply(camRot);
                Matrix4f mat = stack.peek().getPositionMatrix();
                HalloweenThemeRenderer.drawGlowQuad(
                        sampleBuf, mat, this.size * 1.3F, 255, 235, 110, alpha * 0.7F);
                stack.pop();
            }
        }
    }
}
