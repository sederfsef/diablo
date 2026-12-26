package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import org.joml.Matrix4f;

import diadlo.event.EventInit;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.setting.ColorSetting;

import java.awt.Color;

@IModule(
        name = "BlockOverlay",
        description = "Улучшает визуальное отображение обводки блока при наводке",
        category = Category.VISUALS)
@Environment(EnvType.CLIENT)
public class BlockOverlay extends Module {
    private static BlockOverlay instance;
    private final ModeSetting mode =
            new ModeSetting("Режим", "Жидкое стекло", "Космос", "Жидкое стекло", "Дым");
    private final ModeSetting colorMode = new ModeSetting("Цвет", "Тема", "Тема", "Свой");
    private final ColorSetting customColor =
            new ColorSetting(
                    "Свой цвет",
                    true,
                    new Color(74, 214, 160, 180).getRGB(),
                    () -> this.colorMode.is("Свой"));
    private final BooleanSetting grid = new BooleanSetting("Сетка", false);
    private final SliderSetting gridStep = new SliderSetting("Ячейки сетки", 4.0, 2.0, 16.0, 1.0);
    private final SliderSetting animSpeed =
            new SliderSetting("Скорость анимации", 15.0, 10.0, 40.0, 1.0);
    private static final RenderPipeline FILL_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/block_overlay_fill"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer FILL_LAYER =
            RenderLayer.of(
                    "diadlo_block_overlay_fill",
                    RenderSetup.builder(FILL_PIPELINE)
                            .expectedBufferSize(2048)
                            .translucent()
                            .build());
    private static final RenderPipeline LINE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/block_overlay_line"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer LINE_LAYER =
            RenderLayer.of(
                    "diadlo_block_overlay_line",
                    RenderSetup.builder(LINE_PIPELINE)
                            .expectedBufferSize(4096)
                            .translucent()
                            .build());
    private Box currentBox = null;
    private long lastTime = 0L;
    private BufferAllocator allocator = null;
    private Immediate immediate = null;

    public BlockOverlay() {
        instance = this;
        this.gridStep.hidden(() -> !this.grid.get());
        this.addSettings(
                this.mode,
                this.colorMode,
                this.customColor,
                this.animSpeed);
    }

    public static BlockOverlay getInstance() {
        return instance;
    }

    @Override
    public void onDisable() {
        this.currentBox = null;
        this.lastTime = 0L;
        super.onDisable();
    }

    @EventInit
    private void onRender3D(EventRender3D event) {
        if (mc.world != null && mc.player != null) {
            Box target = this.getTargetBox();
            Box animated = this.animateBox(target);
            if (animated != null) {
                if (this.allocator == null) {
                    this.allocator = new BufferAllocator(65536);
                    this.immediate = VertexConsumerProvider.immediate(this.allocator);
                }

                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                MatrixStack matrices = event.getMatrixStack();
                matrices.push();
                matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                int col =
                        this.colorMode.is("Тема")
                                ? Renderer2D.ColorUtil.getMainColor(1, 255)
                                : this.customColor.get();
                float r = (col >> 16 & 0xFF) / 255.0F;
                float g = (col >> 8 & 0xFF) / 255.0F;
                float b = (col & 0xFF) / 255.0F;
                float a = (col >> 24 & 0xFF) / 255.0F;
                boolean doFill = true;
                boolean doOutline = !this.mode.is("Дым");
                double time = System.currentTimeMillis() / 1000.0;
                if (mode.is("Космос")) { r = 0.25F + 0.1F * (float)Math.sin(time); g = 0.12F; b = 0.85F; }
                if (mode.is("Дым")) {
                    for (int layer = 0; layer < 5; layer++) {
                        double inset = 0.015 * Math.sin(time * 1.7 + layer);
                        renderBoxFill(this.immediate.getBuffer(FILL_LAYER), matrix,
                            animated.expand(inset).offset(0, layer * 0.025 + 0.01 * Math.sin(time + layer), 0),
                            r * 0.6F, g * 0.6F, b * 0.6F, 0.025F);
                    }
                }
                if (doFill) {
                    float fillAlpha = mode.is("Дым") ? 0.02F : mode.is("Космос") ? 0.2F : 0.06F + 0.035F * (float)Math.sin(time * 2);
                    this.renderBoxFill(
                            this.immediate.getBuffer(FILL_LAYER),
                            matrix,
                            animated,
                            r,
                            g,
                            b,
                            fillAlpha);
                }

                if (mode.is("Космос")) {
                    for (int star = 0; star < 18; star++) {
                        double fx = (Math.sin(star * 91.3) + 1) * 0.5;
                        double fy = (Math.sin(star * 51.7 + 4) + 1) * 0.5;
                        double sx = MathHelper.lerp(fx, animated.minX, animated.maxX);
                        double sy = MathHelper.lerp(fy, animated.minY, animated.maxY);
                        double sz = star % 2 == 0 ? animated.minZ - 0.004 : animated.maxZ + 0.004;
                        float twinkle = 0.45F + 0.4F * (float)Math.sin(time * 2 + star);
                        renderBoxFill(this.immediate.getBuffer(FILL_LAYER), matrix,
                            new Box(sx-0.007, sy-0.007, sz-0.003, sx+0.007, sy+0.007, sz+0.003),
                            0.8F, 0.85F, 1, twinkle);
                    }
                }
                if (doOutline) {
                    VertexConsumer lineConsumer = this.immediate.getBuffer(LINE_LAYER);
                    this.renderBoxOutline(lineConsumer, matrix, animated, r, g, b, a);
                }

                if (this.grid.get()) {
                    VertexConsumer lineConsumer = this.immediate.getBuffer(LINE_LAYER);
                    float gridAlpha = Math.max(0.15686275F, a / 2.0F);
                    this.renderGrid(
                            lineConsumer,
                            matrix,
                            animated,
                            (int) this.gridStep.get().doubleValue(),
                            r,
                            g,
                            b,
                            gridAlpha);
                }

                this.immediate.draw();
                matrices.pop();
            }
        }
    }

    private Box getTargetBox() {
        if (mc.crosshairTarget instanceof BlockHitResult hitResult) {
            if (hitResult.getType() != Type.BLOCK) {
                return null;
            } else {
                BlockPos pos = hitResult.getBlockPos();
                VoxelShape shape = mc.world.getBlockState(pos).getOutlineShape(mc.world, pos);
                return shape.isEmpty() ? null : shape.getBoundingBox().offset(pos);
            }
        } else {
            return null;
        }
    }

    private Box animateBox(Box targetBox) {
        long now = System.nanoTime();
        float dt =
                this.lastTime == 0L
                        ? 0.016666668F
                        : Math.min(0.5F, (float) (now - this.lastTime) / 1.0E9F);
        this.lastTime = now;
        if (targetBox == null) {
            this.currentBox = null;
            return null;
        } else if (this.currentBox == null) {
            this.currentBox = targetBox;
            return this.currentBox;
        } else {
            float speed = this.animSpeed.get().floatValue();
            float factor = 1.0F - (float) Math.exp(-speed * dt);
            factor = MathHelper.clamp(factor, 0.0F, 1.0F);
            this.currentBox =
                    new Box(
                            MathHelper.lerp(factor, this.currentBox.minX, targetBox.minX),
                            MathHelper.lerp(factor, this.currentBox.minY, targetBox.minY),
                            MathHelper.lerp(factor, this.currentBox.minZ, targetBox.minZ),
                            MathHelper.lerp(factor, this.currentBox.maxX, targetBox.maxX),
                            MathHelper.lerp(factor, this.currentBox.maxY, targetBox.maxY),
                            MathHelper.lerp(factor, this.currentBox.maxZ, targetBox.maxZ));
            return this.currentBox;
        }
    }

    private void renderBoxFill(
            VertexConsumer buf, Matrix4f mat, Box b, float r, float g, float bCol, float a) {
        float x0 = (float) b.minX;
        float y0 = (float) b.minY;
        float z0 = (float) b.minZ;
        float x1 = (float) b.maxX;
        float y1 = (float) b.maxY;
        float z1 = (float) b.maxZ;
        buf.vertex(mat, x0, y0, z0).color(r, g, bCol, a);
        buf.vertex(mat, x1, y0, z0).color(r, g, bCol, a);
        buf.vertex(mat, x1, y0, z1).color(r, g, bCol, a);
        buf.vertex(mat, x0, y0, z1).color(r, g, bCol, a);
        buf.vertex(mat, x0, y1, z0).color(r, g, bCol, a);
        buf.vertex(mat, x0, y1, z1).color(r, g, bCol, a);
        buf.vertex(mat, x1, y1, z1).color(r, g, bCol, a);
        buf.vertex(mat, x1, y1, z0).color(r, g, bCol, a);
        buf.vertex(mat, x0, y0, z0).color(r, g, bCol, a);
        buf.vertex(mat, x0, y1, z0).color(r, g, bCol, a);
        buf.vertex(mat, x1, y1, z0).color(r, g, bCol, a);
        buf.vertex(mat, x1, y0, z0).color(r, g, bCol, a);
        buf.vertex(mat, x0, y0, z1).color(r, g, bCol, a);
        buf.vertex(mat, x1, y0, z1).color(r, g, bCol, a);
        buf.vertex(mat, x1, y1, z1).color(r, g, bCol, a);
        buf.vertex(mat, x0, y1, z1).color(r, g, bCol, a);
        buf.vertex(mat, x0, y0, z0).color(r, g, bCol, a);
        buf.vertex(mat, x0, y0, z1).color(r, g, bCol, a);
        buf.vertex(mat, x0, y1, z1).color(r, g, bCol, a);
        buf.vertex(mat, x0, y1, z0).color(r, g, bCol, a);
        buf.vertex(mat, x1, y0, z0).color(r, g, bCol, a);
        buf.vertex(mat, x1, y1, z0).color(r, g, bCol, a);
        buf.vertex(mat, x1, y1, z1).color(r, g, bCol, a);
        buf.vertex(mat, x1, y0, z1).color(r, g, bCol, a);
    }

    private void renderBoxOutline(
            VertexConsumer buf, Matrix4f mat, Box b, float r, float g, float bCol, float a) {
        float x0 = (float) b.minX;
        float y0 = (float) b.minY;
        float z0 = (float) b.minZ;
        float x1 = (float) b.maxX;
        float y1 = (float) b.maxY;
        float z1 = (float) b.maxZ;
        this.drawLine(buf, mat, x0, y0, z0, x1, y0, z0, r, g, bCol, a);
        this.drawLine(buf, mat, x1, y0, z0, x1, y0, z1, r, g, bCol, a);
        this.drawLine(buf, mat, x1, y0, z1, x0, y0, z1, r, g, bCol, a);
        this.drawLine(buf, mat, x0, y0, z1, x0, y0, z0, r, g, bCol, a);
        this.drawLine(buf, mat, x0, y1, z0, x1, y1, z0, r, g, bCol, a);
        this.drawLine(buf, mat, x1, y1, z0, x1, y1, z1, r, g, bCol, a);
        this.drawLine(buf, mat, x1, y1, z1, x0, y1, z1, r, g, bCol, a);
        this.drawLine(buf, mat, x0, y1, z1, x0, y1, z0, r, g, bCol, a);
        this.drawLine(buf, mat, x0, y0, z0, x0, y1, z0, r, g, bCol, a);
        this.drawLine(buf, mat, x1, y0, z0, x1, y1, z0, r, g, bCol, a);
        this.drawLine(buf, mat, x1, y0, z1, x1, y1, z1, r, g, bCol, a);
        this.drawLine(buf, mat, x0, y0, z1, x0, y1, z1, r, g, bCol, a);
    }

    private void renderGrid(
            VertexConsumer buf,
            Matrix4f mat,
            Box b,
            int steps,
            float r,
            float g,
            float bCol,
            float a) {
        if (steps >= 2) {
            double stepX = (b.maxX - b.minX) / steps;
            double stepY = (b.maxY - b.minY) / steps;
            double stepZ = (b.maxZ - b.minZ) / steps;

            for (int i = 1; i < steps; i++) {
                double px = b.minX + stepX * i;
                double py = b.minY + stepY * i;
                double pz = b.minZ + stepZ * i;
                this.drawLine(
                        buf,
                        mat,
                        (float) px,
                        (float) b.maxY,
                        (float) b.minZ,
                        (float) px,
                        (float) b.maxY,
                        (float) b.maxZ,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) b.minX,
                        (float) b.maxY,
                        (float) pz,
                        (float) b.maxX,
                        (float) b.maxY,
                        (float) pz,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) px,
                        (float) b.minY,
                        (float) b.minZ,
                        (float) px,
                        (float) b.minY,
                        (float) b.maxZ,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) b.minX,
                        (float) b.minY,
                        (float) pz,
                        (float) b.maxX,
                        (float) b.minY,
                        (float) pz,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) px,
                        (float) b.minY,
                        (float) b.minZ,
                        (float) px,
                        (float) b.maxY,
                        (float) b.minZ,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) b.minX,
                        (float) py,
                        (float) b.minZ,
                        (float) b.maxX,
                        (float) py,
                        (float) b.minZ,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) px,
                        (float) b.minY,
                        (float) b.maxZ,
                        (float) px,
                        (float) b.maxY,
                        (float) b.maxZ,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) b.minX,
                        (float) py,
                        (float) b.maxZ,
                        (float) b.maxX,
                        (float) py,
                        (float) b.maxZ,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) b.minX,
                        (float) py,
                        (float) b.minZ,
                        (float) b.minX,
                        (float) py,
                        (float) b.maxZ,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) b.minX,
                        (float) b.minY,
                        (float) pz,
                        (float) b.minX,
                        (float) b.maxY,
                        (float) pz,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) b.maxX,
                        (float) py,
                        (float) b.minZ,
                        (float) b.maxX,
                        (float) py,
                        (float) b.maxZ,
                        r,
                        g,
                        bCol,
                        a);
                this.drawLine(
                        buf,
                        mat,
                        (float) b.maxX,
                        (float) b.minY,
                        (float) pz,
                        (float) b.maxX,
                        (float) b.maxY,
                        (float) pz,
                        r,
                        g,
                        bCol,
                        a);
            }
        }
    }

    private void drawLine(
            VertexConsumer buf,
            Matrix4f mat,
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
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a);
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a);
    }
}
