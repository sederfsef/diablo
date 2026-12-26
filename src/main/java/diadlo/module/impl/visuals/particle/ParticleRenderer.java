package diadlo.module.impl.visuals.particle;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class ParticleRenderer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static final Identifier GLOW_BLOOM =
            Identifier.of("diadlo", "images/world/pt/dashbloom.png");
    public static final Identifier GLOW_BLOOM_SAMPLE =
            Identifier.of("diadlo", "images/world/pt/dashbloomsample.png");
    public static final RenderPipeline PARTICLE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/particles_render"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    public static final RenderPipeline PARTICLE_CUBE_QUADS_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/particle_cube_quads"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    public static final RenderPipeline PARTICLE_CUBE_LINES_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/particle_cube_lines"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final Map<Identifier, RenderLayer> LAYER_CACHE = new ConcurrentHashMap<>();
    public static final RenderLayer CUBE_QUADS_LAYER =
            RenderLayer.of(
                    "particle_cube_quads",
                    RenderSetup.builder(PARTICLE_CUBE_QUADS_PIPELINE)
                            .expectedBufferSize(2048)
                            .translucent()
                            .build());
    public static final RenderLayer CUBE_LINES_LAYER =
            RenderLayer.of(
                    "particle_cube_lines",
                    RenderSetup.builder(PARTICLE_CUBE_LINES_PIPELINE)
                            .expectedBufferSize(2048)
                            .translucent()
                            .build());

    public static RenderLayer getParticleLayer(Identifier texture) {
        return LAYER_CACHE.computeIfAbsent(
                texture,
                tex ->
                        RenderLayer.of(
                                tex.toString(),
                                RenderSetup.builder(PARTICLE_PIPELINE)
                                        .expectedBufferSize(2048)
                                        .translucent()
                                        .texture("Sampler0", tex)
                                        .build()));
    }

    public static void renderBatch(
            MatrixStack stack,
            Immediate imm,
            List<Particle3D> particles,
            String cubeStyle,
            String glowMode,
            long currentTime) {
        if (!particles.isEmpty() && mc.player != null) {
            Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
            Map<ParticleType, List<Particle3D>> grouped = new EnumMap<>(ParticleType.class);

            for (Particle3D p : particles) {
                float alpha = p.getAlpha();
                if (!(alpha <= 0.001F)) {
                    grouped.computeIfAbsent(p.type, k -> new ArrayList<>()).add(p);
                }
            }

            if (!grouped.isEmpty()) {
                for (Entry<ParticleType, List<Particle3D>> entry : grouped.entrySet()) {
                    ParticleType type = entry.getKey();
                    List<Particle3D> list = entry.getValue();
                    if (type == ParticleType.CUBES) {
                        float rotationAnim = (float) (currentTime % 9000L) / 9000.0F * 360.0F;
                        VertexConsumer quadBuffer = imm.getBuffer(CUBE_QUADS_LAYER);

                        for (Particle3D px : list) {
                            stack.push();
                            stack.translate(px.x - cam.x, px.y - cam.y, px.z - cam.z);
                            stack.multiply(
                                    RotationAxis.POSITIVE_Y.rotationDegrees(
                                            rotationAnim + (float) Math.toDegrees(px.swayOffset)));
                            stack.multiply(
                                    RotationAxis.POSITIVE_X.rotationDegrees(rotationAnim * 0.5F));
                            drawCubeQuads(
                                    quadBuffer,
                                    stack.peek().getPositionMatrix(),
                                    multAlpha(px.color, px.getAlpha() * 0.2F),
                                    px.size);
                            stack.pop();
                        }

                        VertexConsumer lineBuffer = imm.getBuffer(CUBE_LINES_LAYER);
                        boolean useCorners = "Уголки".equals(cubeStyle);

                        for (Particle3D px : list) {
                            stack.push();
                            stack.translate(px.x - cam.x, px.y - cam.y, px.z - cam.z);
                            stack.multiply(
                                    RotationAxis.POSITIVE_Y.rotationDegrees(
                                            rotationAnim + (float) Math.toDegrees(px.swayOffset)));
                            stack.multiply(
                                    RotationAxis.POSITIVE_X.rotationDegrees(rotationAnim * 0.5F));
                            Matrix4f mat = stack.peek().getPositionMatrix();
                            int colorLines = multAlpha(px.color, px.getAlpha() * 0.45F);
                            if (useCorners) {
                                drawCubeCorners(lineBuffer, mat, colorLines, px.size);
                            } else {
                                drawCubeLines(lineBuffer, mat, colorLines, px.size);
                            }

                            stack.pop();
                        }
                    } else {
                        Identifier tex = type.getTexture();
                        if (tex != null) {
                            RenderLayer layer = getParticleLayer(tex);
                            VertexConsumer buf = imm.getBuffer(layer);

                            for (Particle3D px : list) {
                                stack.push();
                                stack.translate(px.x - cam.x, px.y - cam.y, px.z - cam.z);
                                stack.multiply(mc.gameRenderer.getCamera().getRotation());
                                int pColor = replAlpha(px.color, (int) (px.getAlpha() * 255.0F));
                                drawQuad(buf, stack.peek().getPositionMatrix(), px.size, pColor);
                                stack.pop();
                            }
                        }
                    }
                }

                if (!"Выкл".equals(glowMode)) {
                    if ("Bloom".equals(glowMode) || "Оба".equals(glowMode)) {
                        RenderLayer layerBloom = getParticleLayer(GLOW_BLOOM);
                        VertexConsumer bloomBuf = imm.getBuffer(layerBloom);

                        for (Particle3D px : particles) {
                            float alpha = px.getAlpha();
                            if (!(alpha <= 0.001F)) {
                                float glowSize = px.type.isCube() ? px.size * 2.2F : px.size * 1.8F;
                                stack.push();
                                stack.translate(px.x - cam.x, px.y - cam.y, px.z - cam.z);
                                stack.multiply(mc.gameRenderer.getCamera().getRotation());
                                drawGlowQuad(
                                        bloomBuf,
                                        stack.peek().getPositionMatrix(),
                                        glowSize,
                                        px.color,
                                        alpha * 0.35F);
                                stack.pop();
                            }
                        }
                    }

                    if ("Bloom Sample".equals(glowMode) || "Оба".equals(glowMode)) {
                        RenderLayer layerSample = getParticleLayer(GLOW_BLOOM_SAMPLE);
                        VertexConsumer sampleBuf = imm.getBuffer(layerSample);

                        for (Particle3D pxx : particles) {
                            float alpha = pxx.getAlpha();
                            if (!(alpha <= 0.001F)) {
                                float glowSize =
                                        pxx.type.isCube() ? pxx.size * 0.9F : pxx.size * 0.7F;
                                stack.push();
                                stack.translate(pxx.x - cam.x, pxx.y - cam.y, pxx.z - cam.z);
                                stack.multiply(mc.gameRenderer.getCamera().getRotation());
                                drawGlowQuad(
                                        sampleBuf,
                                        stack.peek().getPositionMatrix(),
                                        glowSize,
                                        pxx.color,
                                        alpha * 0.55F);
                                stack.pop();
                            }
                        }
                    }
                }
            }
        }
    }

    public static void drawQuad(VertexConsumer buf, Matrix4f mat, float size, int argb) {
        float h = size * 0.5F;
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int b = argb & 0xFF;
        int a = argb >>> 24;
        buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 1.0F).color(r, g, b, a);
        buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 1.0F).color(r, g, b, a);
        buf.vertex(mat, h, h, 0.0F).texture(1.0F, 0.0F).color(r, g, b, a);
        buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 0.0F).color(r, g, b, a);
    }

    public static void drawGlowQuad(
            VertexConsumer buf, Matrix4f mat, float glowSize, int color, float alpha) {
        float h = glowSize * 0.5F;
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = Math.min(255, Math.max(0, (int) (255.0F * alpha)));
        buf.vertex(mat, -h, -h, 0.0F).texture(0.0F, 0.0F).color(r, g, b, a);
        buf.vertex(mat, -h, h, 0.0F).texture(0.0F, 1.0F).color(r, g, b, a);
        buf.vertex(mat, h, h, 0.0F).texture(1.0F, 1.0F).color(r, g, b, a);
        buf.vertex(mat, h, -h, 0.0F).texture(1.0F, 0.0F).color(r, g, b, a);
    }

    public static void drawCubeQuads(VertexConsumer b, Matrix4f m, int color, float s) {
        float h = s / 2.0F;
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int bl = color & 0xFF;
        int a = color >>> 24;
        b.vertex(m, -h, h, -h).color(r, g, bl, a);
        b.vertex(m, -h, h, h).color(r, g, bl, a);
        b.vertex(m, h, h, h).color(r, g, bl, a);
        b.vertex(m, h, h, -h).color(r, g, bl, a);
        b.vertex(m, -h, -h, -h).color(r, g, bl, a);
        b.vertex(m, h, -h, -h).color(r, g, bl, a);
        b.vertex(m, h, -h, h).color(r, g, bl, a);
        b.vertex(m, -h, -h, h).color(r, g, bl, a);
        b.vertex(m, -h, h, h).color(r, g, bl, a);
        b.vertex(m, -h, -h, h).color(r, g, bl, a);
        b.vertex(m, h, -h, h).color(r, g, bl, a);
        b.vertex(m, h, h, h).color(r, g, bl, a);
        b.vertex(m, -h, h, -h).color(r, g, bl, a);
        b.vertex(m, h, h, -h).color(r, g, bl, a);
        b.vertex(m, h, -h, -h).color(r, g, bl, a);
        b.vertex(m, -h, -h, -h).color(r, g, bl, a);
        b.vertex(m, -h, h, -h).color(r, g, bl, a);
        b.vertex(m, -h, -h, -h).color(r, g, bl, a);
        b.vertex(m, -h, -h, h).color(r, g, bl, a);
        b.vertex(m, -h, h, h).color(r, g, bl, a);
        b.vertex(m, h, h, -h).color(r, g, bl, a);
        b.vertex(m, h, h, h).color(r, g, bl, a);
        b.vertex(m, h, -h, h).color(r, g, bl, a);
        b.vertex(m, h, -h, -h).color(r, g, bl, a);
    }

    public static void drawCubeLines(VertexConsumer b, Matrix4f m, int c, float s) {
        float h = s / 2.0F;
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int bl = c & 0xFF;
        int a = c >>> 24;
        line(b, m, -h, -h, -h, h, -h, -h, r, g, bl, a);
        line(b, m, h, -h, -h, h, -h, h, r, g, bl, a);
        line(b, m, h, -h, h, -h, -h, h, r, g, bl, a);
        line(b, m, -h, -h, h, -h, -h, -h, r, g, bl, a);
        line(b, m, -h, h, -h, h, h, -h, r, g, bl, a);
        line(b, m, h, h, -h, h, h, h, r, g, bl, a);
        line(b, m, h, h, h, -h, h, h, r, g, bl, a);
        line(b, m, -h, h, h, -h, h, -h, r, g, bl, a);
        line(b, m, -h, -h, -h, -h, h, -h, r, g, bl, a);
        line(b, m, h, -h, -h, h, h, -h, r, g, bl, a);
        line(b, m, h, -h, h, h, h, h, r, g, bl, a);
        line(b, m, -h, -h, h, -h, h, h, r, g, bl, a);
    }

    public static void drawCubeCorners(VertexConsumer b, Matrix4f m, int c, float s) {
        float h = s / 2.0F;
        float len = h * 0.35F;
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int bl = c & 0xFF;
        int a = c >>> 24;
        line(b, m, -h, -h, -h, -h + len, -h, -h, r, g, bl, a);
        line(b, m, -h, -h, -h, -h, -h + len, -h, r, g, bl, a);
        line(b, m, -h, -h, -h, -h, -h, -h + len, r, g, bl, a);
        line(b, m, h, -h, -h, h - len, -h, -h, r, g, bl, a);
        line(b, m, h, -h, -h, h, -h + len, -h, r, g, bl, a);
        line(b, m, h, -h, -h, h, -h, -h + len, r, g, bl, a);
        line(b, m, h, -h, h, h - len, -h, h, r, g, bl, a);
        line(b, m, h, -h, h, h, -h + len, h, r, g, bl, a);
        line(b, m, h, -h, h, h, -h, h - len, r, g, bl, a);
        line(b, m, -h, -h, h, -h + len, -h, h, r, g, bl, a);
        line(b, m, -h, -h, h, -h, -h + len, h, r, g, bl, a);
        line(b, m, -h, -h, h, -h, -h, h - len, r, g, bl, a);
        line(b, m, -h, h, -h, -h + len, h, -h, r, g, bl, a);
        line(b, m, -h, h, -h, -h, h - len, -h, r, g, bl, a);
        line(b, m, -h, h, -h, -h, h, -h + len, r, g, bl, a);
        line(b, m, h, h, -h, h - len, h, -h, r, g, bl, a);
        line(b, m, h, h, -h, h, h - len, -h, r, g, bl, a);
        line(b, m, h, h, -h, h, h, -h + len, r, g, bl, a);
        line(b, m, h, h, h, h - len, h, h, r, g, bl, a);
        line(b, m, h, h, h, h, -h + len, h, r, g, bl, a);
        line(b, m, h, h, h, h, h, h - len, r, g, bl, a);
        line(b, m, -h, h, h, -h + len, h, h, r, g, bl, a);
        line(b, m, -h, h, h, -h, h - len, h, r, g, bl, a);
        line(b, m, -h, h, h, -h, h, h - len, r, g, bl, a);
    }

    private static void line(
            VertexConsumer b,
            Matrix4f m,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            int r,
            int g,
            int bl,
            int a) {
        b.vertex(m, x1, y1, z1).color(r, g, bl, a);
        b.vertex(m, x2, y2, z2).color(r, g, bl, a);
    }

    public static int multAlpha(int color, float alphaFactor) {
        int a = (int) ((color >> 24 & 0xFF) * alphaFactor);
        return color & 16777215 | a << 24;
    }

    public static int replAlpha(int color, int newAlpha) {
        return color & 16777215 | (newAlpha & 0xFF) << 24;
    }
}
