package diadlo.utils.render;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class HitBubbleEffect {
    private static final int ROTATE_SPEED = 4;
    private static final long ROTATION_PERIOD_MS = 900L;
    private final List<HitBubbleEffect.Bubble> bubbles = new ArrayList<>();

    public void clear() {
        this.bubbles.clear();
    }

    public boolean isEmpty() {
        return this.bubbles.isEmpty();
    }

    public void spawn(Vec3d pos, float yaw, float pitch, float maxTimeMs) {
        this.bubbles.add(
                new HitBubbleEffect.Bubble(pos, yaw, pitch, maxTimeMs, System.currentTimeMillis()));
    }

    public void render(
            MatrixStack ms,
            Vec3d cameraPos,
            VertexConsumer quadBuffer,
            VertexConsumer voronoiFill,
            VertexConsumer voronoiLine,
            float moduleAlpha,
            HitBubbleEffect.ColorMode colorMode,
            int themeColor1,
            int themeColor2,
            boolean voronoiActive,
            int voronoiPoints) {
        if (!this.bubbles.isEmpty() && ms != null && cameraPos != null && !(moduleAlpha < 0.05F)) {
            long now = System.currentTimeMillis();
            Iterator<HitBubbleEffect.Bubble> it = this.bubbles.iterator();

            while (it.hasNext()) {
                HitBubbleEffect.Bubble bubble = it.next();
                float delta = bubble.getDeltaTime(now);
                if (delta >= 1.0F) {
                    it.remove();
                } else {
                    this.drawBubble(
                            ms,
                            bubble,
                            moduleAlpha,
                            cameraPos,
                            quadBuffer,
                            voronoiFill,
                            voronoiLine,
                            voronoiActive,
                            voronoiPoints,
                            colorMode,
                            themeColor1,
                            themeColor2,
                            now,
                            delta);
                }
            }
        }
    }

    public void tick() {
        long now = System.currentTimeMillis();
        this.bubbles.removeIf(b -> b.getDeltaTime(now) >= 1.0F);
    }

    private void drawBubble(
            MatrixStack ms,
            HitBubbleEffect.Bubble bubble,
            float alphaPC,
            Vec3d cameraPos,
            VertexConsumer quadBuffer,
            VertexConsumer voronoiFill,
            VertexConsumer voronoiLine,
            boolean voronoiActive,
            int voronoiPoints,
            HitBubbleEffect.ColorMode colorMode,
            int themeColor1,
            int themeColor2,
            long now,
            float delta) {
        if (!(delta <= 0.0F)) {
            float aPC =
                    (float)
                                    easeInOutQuadWave(
                                            MathHelper.clamp((delta + 0.1F) * alphaPC, 0.0F, 1.0F))
                            * 2.0F;
            if (aPC > 1.0F) {
                aPC = 1.0F;
            }

            if (delta > 0.5F) {
                aPC *= aPC;
            }

            aPC *= alphaPC;
            if (!(aPC <= 0.01F)) {
                double x = bubble.pos.x - cameraPos.x;
                double y = bubble.pos.y - cameraPos.y;
                double z = bubble.pos.z - cameraPos.z;
                ms.push();
                ms.translate(x, y, z);
                if (!voronoiActive) {
                    ms.translate(
                            -bubble.pitchSin * delta / 3.0F,
                            bubble.yawSin * delta / 2.0F,
                            -bubble.pitchCos * delta / 3.0F);
                }

                ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-bubble.viewYaw));
                ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(bubble.viewPitch));
                ms.scale(-0.1F, -0.1F, 0.1F);
                float rBase = 12.5F;
                float r = rBase * aPC;
                float rotation = (float) (now % 900L) / 10.0F * 4.0F;
                if (voronoiActive) {
                    UVoronoiIntegration integration = bubble.getVoronoiIntegration(voronoiPoints);
                    if (integration != null) {
                        ms.push();
                        ms.scale(rBase, rBase, 1.0F);
                        integration.setMatrix(ms.peek().getPositionMatrix());
                        float timePC = Math.min(delta / 0.75F, 1.0F);
                        timePC = (float) easeInOutExpo(0.25F + timePC);
                        float voronoiAPC =
                                Math.max(
                                        1.0F
                                                - Math.min(delta * 1.5F, 1.0F)
                                                - (1.0F - Math.min(delta / 0.2F, 1.0F)),
                                        0.0F);
                        int fill0 = stateColor(0, 1.0F, colorMode, themeColor1, themeColor2, now);
                        int fill1 = stateColor(270, 1.0F, colorMode, themeColor1, themeColor2, now);
                        int fill2 = stateColor(540, 1.0F, colorMode, themeColor1, themeColor2, now);
                        int fill3 = stateColor(810, 1.0F, colorMode, themeColor1, themeColor2, now);
                        integration.renderFillSegments(
                                voronoiFill,
                                true,
                                timePC * 0.8F + delta * 0.2F,
                                60.0F * timePC + 40.0F * delta,
                                voronoiAPC,
                                fill0,
                                fill1,
                                fill2,
                                fill3);
                        if (voronoiLine != null) {
                            int lineWhite = -1;
                            integration.renderLineSegments(
                                    voronoiLine,
                                    true,
                                    timePC * 0.8F + delta * 0.2F,
                                    60.0F * timePC + 40.0F * delta,
                                    voronoiAPC * timePC,
                                    lineWhite,
                                    lineWhite,
                                    lineWhite,
                                    lineWhite);
                        }

                        ms.pop();
                        ms.pop();
                        return;
                    }
                }

                ms.push();
                ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation));
                Matrix4f quadMatrix = ms.peek().getPositionMatrix();
                this.drawBubbleQuad(
                        quadBuffer, quadMatrix, r, aPC, colorMode, themeColor1, themeColor2, now);
                ms.pop();
                ms.pop();
            }
        }
    }

    private void drawBubbleQuad(
            VertexConsumer buffer,
            Matrix4f matrix,
            float size,
            float alphaPC,
            HitBubbleEffect.ColorMode colorMode,
            int themeColor1,
            int themeColor2,
            long now) {
        float half = size / 2.0F;
        int c1 = stateColor(0, alphaPC, colorMode, themeColor1, themeColor2, now);
        int c2 = stateColor(90, alphaPC, colorMode, themeColor1, themeColor2, now);
        int c3 = stateColor(180, alphaPC, colorMode, themeColor1, themeColor2, now);
        int c4 = stateColor(270, alphaPC, colorMode, themeColor1, themeColor2, now);
        putVertex(buffer, matrix, -half, -half, 0.0F, 0.0F, 0.0F, c1);
        putVertex(buffer, matrix, -half, half, 0.0F, 0.0F, 1.0F, c2);
        putVertex(buffer, matrix, half, half, 0.0F, 1.0F, 1.0F, c3);
        putVertex(buffer, matrix, half, -half, 0.0F, 1.0F, 0.0F, c4);
    }

    private static int stateColor(
            int index,
            float alphaPC,
            HitBubbleEffect.ColorMode colorMode,
            int themeColor1,
            int themeColor2,
            long now) {
        int color =
                switch (colorMode) {
                    case RAINBOW -> ColorUtil.rainbow(8, index, 0.85F, 1.0F, 1.0F);
                    default -> {
                        float t = (float) ((Math.sin(now / 300.0 + index * 0.05) + 1.0) * 0.5);
                        yield ColorUtil.interpolate(themeColor1, themeColor2, t);
                    }
                };
        int alpha = (int) (ColorUtil.alpha(color) * alphaPC);
        return ColorUtil.replAlpha(color, MathHelper.clamp(alpha, 0, 255));
    }

    private static int blendWithWhite(int color, float amount) {
        int white = ColorUtil.replAlpha(-1, ColorUtil.alpha(color));
        return ColorUtil.interpolate(color, white, amount);
    }

    private static void putVertex(
            VertexConsumer buffer,
            Matrix4f matrix,
            float x,
            float y,
            float z,
            float u,
            float v,
            int color) {
        buffer.vertex(matrix, x, y, z)
                .color(
                        ColorUtil.red(color),
                        ColorUtil.green(color),
                        ColorUtil.blue(color),
                        ColorUtil.alpha(color))
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
    }

    private static double easeInOutQuadWave(double t) {
        t = MathHelper.clamp((float) t, 0.0F, 1.0F);
        double s = Math.sin(Math.PI * t);
        return s * s;
    }

    private static double easeInOutExpo(double t) {
        t = MathHelper.clamp((float) t, 0.0F, 1.0F);
        if (t == 0.0) {
            return 0.0;
        } else if (t == 1.0) {
            return 1.0;
        } else {
            return t < 0.5
                    ? Math.pow(2.0, 20.0 * t - 10.0) / 2.0
                    : (2.0 - Math.pow(2.0, -20.0 * t + 10.0)) / 2.0;
        }
    }

    private static final class Bubble {
        private final Vec3d pos;
        private final float viewYaw;
        private final float viewPitch;
        private final float yawSin;
        private final float pitchSin;
        private final float pitchCos;
        private final long startTime;
        private final float maxTime;
        private UVoronoiIntegration voronoi;
        private int voronoiPoints;

        private Bubble(Vec3d pos, float viewYaw, float viewPitch, float maxTime, long startTime) {
            this.pos = pos;
            this.viewYaw = viewYaw;
            this.viewPitch = viewPitch;
            this.maxTime = maxTime;
            this.startTime = startTime;
            float yawRad = (float) Math.toRadians(viewYaw);
            float pitchRad = (float) Math.toRadians(viewPitch);
            this.yawSin = MathHelper.sin(yawRad);
            this.pitchSin = MathHelper.sin(pitchRad);
            this.pitchCos = MathHelper.cos(pitchRad);
        }

        private float getDeltaTime(long now) {
            return this.maxTime <= 0.0F ? 1.0F : (float) (now - this.startTime) / this.maxTime;
        }

        private UVoronoiIntegration getVoronoiIntegration(int points) {
            if (this.voronoi == null || this.voronoiPoints != points) {
                this.voronoi = UVoronoiIntegration.generateDefault(points, false);
                this.voronoiPoints = points;
            }

            return this.voronoi;
        }
    }

    public static enum ColorMode {
        RAINBOW,
        CLIENT;
    }
}
