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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;

import diadlo.event.EventInit;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.utils.render.ColorUtil;

import java.util.ArrayList;
import java.util.List;

@IModule(
        name = "Trails",
        description = "Красивый след за игроком",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Trails extends Module {
    public final diadlo.module.api.setting.impl.ModeSetting style = new diadlo.module.api.setting.impl.ModeSetting("Вид", "Лента", "Лента", "Шлейф", "Волна", "Линия");
    public final SliderSetting duration =
            new SliderSetting("Длительность", 300.0, 100.0, 1000.0, 10.0);
    private static final int MAX_POINTS = 1024;
    private final Trails.Point[] pointBuffer = new Trails.Point[1024];
    private int pointHead = 0;
    private int pointSize = 0;
    private final List<Trails.Point> pointsView = new ArrayList<>(1024);
    private BufferAllocator trailAllocClassic = null;
    private static final RenderPipeline STRIP_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/world/trails_strip"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLE_STRIP)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer STRIP_LAYER =
            RenderLayer.of(
                    "diadlo_trails_strip",
                    RenderSetup.builder(STRIP_PIPELINE)
                            .expectedBufferSize(262144)
                            .translucent()
                            .build());
    private static final RenderPipeline LINE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("minecraft", "rendertype_lines"))
                            .withVertexFormat(
                                    VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINE_STRIP)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer LINE_LAYER =
            RenderLayer.of(
                    "diadlo_trails_line",
                    RenderSetup.builder(LINE_PIPELINE)
                            .expectedBufferSize(131072)
                            .translucent()
                            .build());

    public Trails() {
        this.addSettings(style, this.duration);

        for (int i = 0; i < 1024; i++) {
            this.pointBuffer[i] = new Trails.Point();
        }
    }

    @Override
    public void onDisable() {
        this.pointSize = 0;
        this.pointHead = 0;
        if (this.trailAllocClassic != null) {
            this.trailAllocClassic.close();
            this.trailAllocClassic = null;
        }

        super.onDisable();
    }

    @EventInit
    public void onRender(EventRender3D event) {
        if (mc.player != null && mc.world != null && !mc.options.getPerspective().isFirstPerson()) {
            long now = System.currentTimeMillis();
            float lifetime = (float) this.duration.get().doubleValue();
            this.evictExpired(now, lifetime);
            this.appendCurrentPosition(now, event.getTickDelta());
            this.render3DPoints(event.getMatrixStack());
        }
    }

    private void evictExpired(long now, float lifetimeMs) {
        while (this.pointSize > 0) {
            Trails.Point oldest = this.pointBuffer[this.logicalIndex(0)];
            if ((float) (now - oldest.time) > lifetimeMs) {
                this.pointHead = (this.pointHead + 1) % 1024;
                this.pointSize--;
                continue;
            }
            break;
        }
    }

    private int logicalIndex(int i) {
        return (this.pointHead + i) % 1024;
    }

    private void appendCurrentPosition(long now, float partialTicks) {
        int writeIdx;
        if (this.pointSize < 1024) {
            writeIdx = (this.pointHead + this.pointSize) % 1024;
            this.pointSize++;
        } else {
            writeIdx = this.pointHead;
            this.pointHead = (this.pointHead + 1) % 1024;
        }

        Trails.Point p = this.pointBuffer[writeIdx];
        p.x = MathHelper.lerp(partialTicks, mc.player.lastRenderX, mc.player.getX());
        p.y = MathHelper.lerp(partialTicks, mc.player.lastRenderY, mc.player.getY());
        p.z = MathHelper.lerp(partialTicks, mc.player.lastRenderZ, mc.player.getZ());
        p.time = now;
    }

    private void buildPointsView() {
        this.pointsView.clear();

        for (int i = 0; i < this.pointSize; i++) {
            this.pointsView.add(this.pointBuffer[this.logicalIndex(i)]);
        }
    }

    private void render3DPoints(MatrixStack matrixStack) {
        if (this.pointSize >= 2) {
            this.buildPointsView();
            Vec3d view = mc.gameRenderer.getCamera().getCameraPos();
            matrixStack.push();
            matrixStack.translate(-view.x, -view.y, -view.z);
            Matrix4f matrix = matrixStack.peek().getPositionMatrix();
            float height = style.is("Линия") ? 0.035F : style.is("Шлейф") ? 0.3F : mc.player.getHeight();
            if (this.trailAllocClassic == null) {
                this.trailAllocClassic = new BufferAllocator(262144);
            }

            Immediate immediate = VertexConsumerProvider.immediate(this.trailAllocClassic);
            VertexConsumer strip = immediate.getBuffer(STRIP_LAYER);
            int total = this.pointsView.size();
            int index = 0;

            for (Trails.Point p : this.pointsView) {
                int col = ColorUtil.gradientInterface(index * 4);
                int r = col >> 16 & 0xFF;
                int g = col >> 8 & 0xFF;
                int b = col & 0xFF;
                int a = (int) ((float) index / total * 0.7F * 255.0F);
                strip.vertex(matrix, (float) p.x, (float) (p.y + height + (style.is("Волна") ? Math.sin(p.time / 85.0) * 0.12 : 0)), (float) p.z)
                        .color(r, g, b, a);
                strip.vertex(matrix, (float) p.x, (float) p.y, (float) p.z).color(r, g, b, a);
                index++;
            }

            VertexConsumer lineTop = immediate.getBuffer(LINE_LAYER);
            index = 0;

            for (Trails.Point p : this.pointsView) {
                int col = ColorUtil.gradientInterface(index * 4);
                int r = col >> 16 & 0xFF;
                int g = col >> 8 & 0xFF;
                int b = col & 0xFF;
                int a = (int) (Math.min((float) index / total * 1.5F, 1.0F) * 255.0F);
                lineTop.vertex(matrix, (float) p.x, (float) (p.y + height + (style.is("Волна") ? Math.sin(p.time / 85.0) * 0.12 : 0)), (float) p.z)
                        .color(r, g, b, a)
                        .normal(0.0F, 1.0F, 0.0F);
                index++;
            }

            immediate.draw();
            Immediate imm2 = VertexConsumerProvider.immediate(this.trailAllocClassic);
            VertexConsumer lineBot = imm2.getBuffer(LINE_LAYER);
            index = 0;

            for (Trails.Point p : this.pointsView) {
                int col = ColorUtil.gradientInterface(index * 4);
                int r = col >> 16 & 0xFF;
                int g = col >> 8 & 0xFF;
                int b = col & 0xFF;
                int a = (int) (Math.min((float) index / total * 1.5F, 1.0F) * 255.0F);
                lineBot.vertex(matrix, (float) p.x, (float) p.y, (float) p.z)
                        .color(r, g, b, a)
                        .normal(0.0F, 1.0F, 0.0F);
                index++;
            }

            imm2.draw();
            matrixStack.pop();
        }
    }

    private static class Point {
        double x;
        double y;
        double z;
        long time;
    }
}
