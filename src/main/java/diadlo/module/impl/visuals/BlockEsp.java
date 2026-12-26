package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;

import org.joml.Matrix4f;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;

@IModule(
        name = "BlockEsp",
        description = "Подсветка контейнеров с эффектом свечения",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class BlockEsp extends Module {
    private final BooleanSetting glowEffect = new BooleanSetting("Свечение", true);
    private static final Identifier GLOW_TEXTURE_C =
            Identifier.of("diadlo", "textures/world/dashbloom.png");
    private static final RenderPipeline BOX_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "container_esp_box"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer BOX_LAYER =
            RenderLayer.of(
                    "container_esp_box",
                    RenderSetup.builder(BOX_PIPELINE)
                            .expectedBufferSize(2048)
                            .translucent()
                            .build());
    private static final RenderPipeline LINE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "container_esp_line"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.LINES)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer LINE_LAYER =
            RenderLayer.of(
                    "container_esp_line",
                    RenderSetup.builder(LINE_PIPELINE)
                            .expectedBufferSize(1024)
                            .translucent()
                            .build());
    private static final RenderPipeline TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "container_esp_glow"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer GLOW_LAYER =
            RenderLayer.of(
                    "container_esp_glow_layer",
                    RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                            .expectedBufferSize(1024)
                            .translucent()
                            .texture("Sampler0", GLOW_TEXTURE_C)
                            .build());
    private float smoothTopAlpha = -1.0F;
    private float smoothBottomAlpha = -1.0F;
    private BufferAllocator allocator = null;
    private Immediate immediate = null;

    public BlockEsp() {
        this.addSettings();
    }

    @EventInit
    private void onRender3D(EventRender3D event) {
        if (mc.world != null && mc.player != null) {
            this.updateAlphas();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            MatrixStack matrices = event.getMatrixStack();
            if (this.allocator == null) {
                this.allocator = new BufferAllocator(262144);
                this.immediate = VertexConsumerProvider.immediate(this.allocator);
            }

            try {
                int playerChunkX = mc.player.getChunkPos().x;
                int playerChunkZ = mc.player.getChunkPos().z;
                int radius = 8;

                for (int cx = playerChunkX - radius; cx <= playerChunkX + radius; cx++) {
                    for (int cz = playerChunkZ - radius; cz <= playerChunkZ + radius; cz++) {
                        if (mc.world.getChunkManager().isChunkLoaded(cx, cz)) {
                            WorldChunk chunk =
                                    mc.world.getChunkManager().getWorldChunk(cx, cz, false);
                            if (chunk != null) {
                                for (BlockEntity tile : chunk.getBlockEntities().values()) {
                                    int color = this.getContainerColor(tile);
                                    if (color != -1) {
                                        this.renderContainerEffect(
                                                matrices,
                                                this.immediate,
                                                tile.getPos(),
                                                color,
                                                cameraPos);
                                    }
                                }
                            }
                        }
                    }
                }

                for (Entity entity : mc.world.getEntities()) {
                    if (entity instanceof ChestMinecartEntity) {
                        this.renderContainerEffect(
                                matrices, this.immediate, entity.getBlockPos(), -807854, cameraPos);
                    }
                }

                this.immediate.draw();
            } catch (Exception var14) {
                if (this.allocator != null) {
                    try {
                        this.allocator.close();
                    } catch (Exception var13) {
                    }
                }

                this.allocator = null;
                this.immediate = null;
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.allocator != null) {
            try {
                this.allocator.close();
            } catch (Exception var2) {
            }

            this.allocator = null;
            this.immediate = null;
        }
    }

    @Override
    public void toggle() {
        this.enable = !this.enable;
        if (this.enable) {
            this.onEnable();
        } else {
            this.onDisable();
        }

        if (Diadlo.get.configManager != null) {
            Diadlo.get.configManager.autoSave();
        }
    }

    private void renderContainerEffect(
            MatrixStack matrices, Immediate immediate, BlockPos pos, int color, Vec3d cameraPos) {
        double minX = pos.getX() - cameraPos.x;
        double minY = pos.getY() - cameraPos.y;
        double minZ = pos.getZ() - cameraPos.z;
        double maxX = minX + 1.0;
        double maxY = minY + 1.0;
        double maxZ = minZ + 1.0;
        Box bb = new Box(minX, minY, minZ, maxX, maxY, maxZ);
        if (this.glowEffect.get()) {
            this.renderGlow(matrices, immediate, pos, color, cameraPos);
        }

        this.renderGradientBox(matrices, immediate, bb, color);
    }

    private int getContainerColor(BlockEntity tile) {
        if (tile instanceof ChestBlockEntity chest) {
            return chest instanceof TrappedChestBlockEntity ? -7377602 : -807854;
        } else if (tile instanceof EnderChestBlockEntity) {
            return -11390482;
        } else if (tile instanceof BarrelBlockEntity) {
            return -335554;
        } else if (tile instanceof ShulkerBoxBlockEntity) {
            return -623749;
        } else {
            return tile instanceof MobSpawnerBlockEntity ? -9376602 : -1;
        }
    }

    private void updateAlphas() {
        double timeSec = System.currentTimeMillis() / 1000.0;
        float t = (float) ((Math.sin(timeSec * 2.0 * Math.PI * 0.35) + 1.0) * 0.5);
        int targetTop = (int) (255.0F * (1.0F - t) + 30.0F * t);
        int targetBottom = (int) (30.0F * (1.0F - t) + 255.0F * t);
        if (this.smoothTopAlpha < 0.0F) {
            this.smoothTopAlpha = targetTop;
            this.smoothBottomAlpha = targetBottom;
        } else {
            this.smoothTopAlpha = this.smoothTopAlpha + (targetTop - this.smoothTopAlpha) * 0.06F;
            this.smoothBottomAlpha =
                    this.smoothBottomAlpha + (targetBottom - this.smoothBottomAlpha) * 0.06F;
        }
    }

    private void renderGradientBox(MatrixStack matrices, Immediate immediate, Box bb, int color) {
        float r = (color >> 16 & 0xFF) / 255.0F;
        float g = (color >> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float aT = this.smoothTopAlpha / 255.0F * 0.25F;
        float aB = this.smoothBottomAlpha / 255.0F * 0.25F;
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        VertexConsumer quadBuf = immediate.getBuffer(BOX_LAYER);
        float minX = (float) bb.minX;
        float minY = (float) bb.minY;
        float minZ = (float) bb.minZ;
        float maxX = (float) bb.maxX;
        float maxY = (float) bb.maxY;
        float maxZ = (float) bb.maxZ;
        quadBuf.vertex(matrix, minX, minY, minZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, maxX, minY, minZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, maxX, minY, maxZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, minX, minY, maxZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, minX, maxY, minZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, minX, maxY, maxZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, maxX, maxY, minZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, minX, minY, minZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, minX, maxY, minZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, maxX, maxY, minZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, maxX, minY, minZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, minX, minY, maxZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, maxX, minY, maxZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, minX, maxY, maxZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, minX, minY, minZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, minX, minY, maxZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, minX, maxY, maxZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, minX, maxY, minZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, maxX, minY, minZ).color(r, g, b, aB);
        quadBuf.vertex(matrix, maxX, maxY, minZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, aT);
        quadBuf.vertex(matrix, maxX, minY, maxZ).color(r, g, b, aB);
        VertexConsumer lineBuf = immediate.getBuffer(LINE_LAYER);
        float lineAlpha = 0.8F;
        this.drawLine(lineBuf, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, minX, minY, maxZ, minX, minY, minZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, minX, minY, minZ, minX, maxY, minZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, lineAlpha);
        this.drawLine(lineBuf, matrix, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, lineAlpha);
    }

    private void drawLine(
            VertexConsumer buf,
            Matrix4f matrix,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float r,
            float g,
            float b,
            float a) {
        buf.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buf.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }

    private void renderGlow(
            MatrixStack matrices,
            Immediate immediate,
            BlockPos blockPos,
            int color,
            Vec3d cameraPos) {
        double x = blockPos.getX() + 0.5 - cameraPos.x;
        double y = blockPos.getY() + 0.5 - cameraPos.y;
        double z = blockPos.getZ() + 0.5 - cameraPos.z;
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(
                RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
        matrices.multiply(
                RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
        VertexConsumer bloomBuf = immediate.getBuffer(GLOW_LAYER);
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float r = (color >> 16 & 0xFF) / 255.0F;
        float g = (color >> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        for (int i = 0; i < 3; i++) {
            float alpha = 0.2F - i * 0.05F;
            float size = 2.5F + i * 0.2F;
            float half = size / 2.0F;
            bloomBuf.vertex(matrix, -half, -half, 0.0F)
                    .color(r, g, b, alpha)
                    .texture(0.0F, 1.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
            bloomBuf.vertex(matrix, half, -half, 0.0F)
                    .color(r, g, b, alpha)
                    .texture(1.0F, 1.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
            bloomBuf.vertex(matrix, half, half, 0.0F)
                    .color(r, g, b, alpha)
                    .texture(1.0F, 0.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
            bloomBuf.vertex(matrix, -half, half, 0.0F)
                    .color(r, g, b, alpha)
                    .texture(0.0F, 0.0F)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
        }

        matrices.pop();
    }
}
