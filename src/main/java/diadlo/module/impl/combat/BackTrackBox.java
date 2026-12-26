package diadlo.module.impl.combat;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import diadlo.event.render.EventRender3D;
import diadlo.utils.render.ColorUtil;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Nightix glow-cube visual adapted to the 1.21.11 render pipeline. */
final class BackTrackBox {
    private static final RenderPipeline PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
                    .withLocation(Identifier.of("diadlo", "backtrack_box"))
                    .withVertexShader(Identifier.of("diadlo", "core/backtrack_box"))
                    .withFragmentShader(Identifier.of("diadlo", "core/backtrack_box"))
                    .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                    .withCull(false).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                    .withDepthWrite(false).withBlend(BlendFunction.ADDITIVE).build());
    private static final RenderLayer LAYER = RenderLayer.of("backtrack_box",
            RenderSetup.builder(PIPELINE).expectedBufferSize(4096).translucent().build());
    private static final int[][] FACES = {
            {0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1},
            {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}
    };
    private BufferAllocator allocator;
    private VertexConsumerProvider.Immediate buffers;
    private Box displayed;
    private long frame;
    private float opacity;

    void reset() {
        displayed = null; frame = 0; opacity = 0;
        if (allocator != null) { allocator.close(); allocator = null; buffers = null; }
    }

    void draw(EventRender3D event, Box desired) {
        long now = System.nanoTime();
        float dt = frame == 0 ? 1f / 60 : MathHelper.clamp((now - frame) * 1e-9f, 0, .05f);
        frame = now;
        opacity += ((desired == null ? 0 : 1) - opacity) * (1 - (float) Math.exp(-dt * 14));
        if (desired != null) {
            double t = displayed == null || opacity < .05 ? 1 : 1 - Math.exp(-dt * 20);
            displayed = displayed == null ? desired : new Box(
                    lerp(displayed.minX, desired.minX, t), lerp(displayed.minY, desired.minY, t),
                    lerp(displayed.minZ, desired.minZ, t), lerp(displayed.maxX, desired.maxX, t),
                    lerp(displayed.maxY, desired.maxY, t), lerp(displayed.maxZ, desired.maxZ, t));
        }
        if (opacity < .004 || displayed == null) return;
        if (allocator == null) { allocator = new BufferAllocator(4096); buffers = VertexConsumerProvider.immediate(allocator); }
        Vec3d camera = event.getCameraPos();
        Box box = displayed.offset(-camera.x, -camera.y, -camera.z);
        int rgb = ColorUtil.fade();
        Matrix4f matrix = event.getMatrixStack().peek().getPositionMatrix();
        VertexConsumer vertices = buffers.getBuffer(LAYER);
        for (int[] face : FACES) {
            for (int corner = 0; corner < 4; corner++) {
                int index = face[corner];
                vertices.vertex(matrix, (float) ((index & 4) == 0 ? box.minX : box.maxX),
                                (float) ((index & 2) == 0 ? box.minY : box.maxY),
                                (float) ((index & 1) == 0 ? box.minZ : box.maxZ))
                        .texture(corner == 1 || corner == 2 ? 1 : 0, corner >= 2 ? 1 : 0)
                        .color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, (int) (opacity * .85f * 255));
            }
        }
        buffers.draw();
    }
    private static double lerp(double from, double to, double t) { return from + (to - from) * t; }
}
