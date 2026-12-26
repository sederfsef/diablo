package diadlo.managers;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;

import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.render.EventRender3D;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Environment(EnvType.CLIENT)
public class GhostBoxManager {
    private static final GhostBoxManager INSTANCE = new GhostBoxManager();
    private static final List<Box> GHOST_BOXES = new CopyOnWriteArrayList<>();
    private static final RenderPipeline BOX_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "ghost_box_quads"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer BOX_LAYER =
            RenderLayer.of(
                    "ghost_box_quads",
                    RenderSetup.builder(BOX_PIPELINE)
                            .expectedBufferSize(2048)
                            .translucent()
                            .build());
    private static final RenderPipeline LINE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "ghost_box_lines"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.LINES)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer LINE_LAYER =
            RenderLayer.of(
                    "ghost_box_lines",
                    RenderSetup.builder(LINE_PIPELINE)
                            .expectedBufferSize(1024)
                            .translucent()
                            .build());
    private static BufferAllocator allocator;
    private static Immediate immediate;
    private static boolean registered = false;

    public static synchronized void ensureRegistered() {
        if (!registered) {
            EventManager.register(INSTANCE);
            registered = true;
        }
    }

    public static void clear() {
        GHOST_BOXES.clear();
    }

    public static void add(Box box) {
        if (box != null) {
            GHOST_BOXES.add(box);
            ensureRegistered();
        }
    }

    public static List<Box> getBoxes() {
        return GHOST_BOXES;
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (!GHOST_BOXES.isEmpty()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world != null && mc.player != null) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                MatrixStack matrices = event.getMatrixStack();
                if (allocator == null) {
                    allocator = new BufferAllocator(32768);
                    immediate = VertexConsumerProvider.immediate(allocator);
                }

                try {
                    for (Box box : GHOST_BOXES) {
                        renderBox(matrices, immediate, box, cameraPos);
                    }

                    immediate.draw();
                } catch (Exception var8) {
                    if (allocator != null) {
                        try {
                            allocator.close();
                        } catch (Exception var7) {
                        }
                    }

                    allocator = null;
                    immediate = null;
                }
            }
        }
    }

    @EventInit
    public void onChangeWorld(EventChangeWorld event) {
        clear();
    }

    private static void renderBox(
            MatrixStack matrices, Immediate immediate, Box box, Vec3d cameraPos) {
        double minX = box.minX - cameraPos.x;
        double minY = box.minY - cameraPos.y;
        double minZ = box.minZ - cameraPos.z;
        double maxX = box.maxX - cameraPos.x;
        double maxY = box.maxY - cameraPos.y;
        double maxZ = box.maxZ - cameraPos.z;
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float r = 0.2F;
        float g = 0.7F;
        float b = 1.0F;
        float aF = 0.25F;
        float aL = 0.85F;
        VertexConsumer quadBuf = immediate.getBuffer(BOX_LAYER);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, aF);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, aF);
        VertexConsumer lineBuf = immediate.getBuffer(LINE_LAYER);
        drawLine(
                lineBuf,
                matrix,
                (float) minX,
                (float) minY,
                (float) minZ,
                (float) maxX,
                (float) minY,
                (float) minZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) maxX,
                (float) minY,
                (float) minZ,
                (float) maxX,
                (float) minY,
                (float) maxZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) maxX,
                (float) minY,
                (float) maxZ,
                (float) minX,
                (float) minY,
                (float) maxZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) minX,
                (float) minY,
                (float) maxZ,
                (float) minX,
                (float) minY,
                (float) minZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) minX,
                (float) maxY,
                (float) minZ,
                (float) maxX,
                (float) maxY,
                (float) minZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) maxX,
                (float) maxY,
                (float) minZ,
                (float) maxX,
                (float) maxY,
                (float) maxZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) maxX,
                (float) maxY,
                (float) maxZ,
                (float) minX,
                (float) maxY,
                (float) maxZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) minX,
                (float) maxY,
                (float) maxZ,
                (float) minX,
                (float) maxY,
                (float) minZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) minX,
                (float) minY,
                (float) minZ,
                (float) minX,
                (float) maxY,
                (float) minZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) maxX,
                (float) minY,
                (float) minZ,
                (float) maxX,
                (float) maxY,
                (float) minZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) maxX,
                (float) minY,
                (float) maxZ,
                (float) maxX,
                (float) maxY,
                (float) maxZ,
                r,
                g,
                b,
                aL);
        drawLine(
                lineBuf,
                matrix,
                (float) minX,
                (float) minY,
                (float) maxZ,
                (float) minX,
                (float) maxY,
                (float) maxZ,
                r,
                g,
                b,
                aL);
    }

    private static void drawLine(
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
}
