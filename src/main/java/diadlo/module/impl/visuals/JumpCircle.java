package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.player.EventJump;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.render.pipeline.JumpCirclePipeline;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

@IModule(
        name = "JumpCircle",
        description = "Создает эффект круга на земле при прыжке",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class JumpCircle extends Module {
    public static JumpCircle INSTANCE;
    public final ModeSetting image = new ModeSetting("Режим", "Shader", "Shader", "Default");
    public final SliderSetting radiusSize = new SliderSetting("Радиус", 1.8, 0.5, 4.0, 0.1);
    public final SliderSetting lifetime = new SliderSetting("Время жизни", 1.2, 0.3, 3.0, 0.1);
    public final ModeSetting colorMode = new ModeSetting("Цвет", "Тема", "Тема", "Свой");
    public final HueSetting customColor =
            new HueSetting("Свой цвет", 75.0F).hidden(() -> !this.colorMode.is("Свой"));
    private static final int SHADER_STYLE_ID = 1;
    private static final float SHADER_ANIM_SPEED = 1.0F;
    private static final float SHADER_DISTORTION = 0.07F;
    private static final float SHADER_EDGE_BRIGHTNESS = 1.6F;
    private static final boolean SHADER_SHOW_STARS = false;
    private static final float GLOW_LINE_RADIUS = 0.74F;
    private static final float GLOW_LINE_WIDTH = 0.03F;
    private static final float GLOW_LINE_INTENSITY = 1.5F;
    private static final Identifier CIRCLE_TEXTURE =
            Identifier.of("diadlo", "images/world/circle.png");
    public static final RenderPipeline JUMP_TEX_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(
                                    Identifier.of("diadlo", "pipeline/world/jump_circle_tex"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    public static final Function<Identifier, RenderLayer> JUMP_LAYER =
            Util.memoize(
                    texture ->
                            RenderLayer.of(
                                    "jump_circle_tex_" + texture.getPath(),
                                    RenderSetup.builder(JUMP_TEX_PIPELINE)
                                            .expectedBufferSize(2048)
                                            .translucent()
                                            .texture("Sampler0", texture)
                                            .build()));
    public static final RenderPipeline JUMP_RING_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(
                                    Identifier.of("diadlo", "pipeline/world/jump_circle_ring"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    public static final RenderLayer JUMP_RING_LAYER =
            RenderLayer.of(
                    "jump_circle_ring",
                    RenderSetup.builder(JUMP_RING_PIPELINE)
                            .expectedBufferSize(4096)
                            .translucent()
                            .build());
    private final List<JumpCircle.Circle> circles = new CopyOnWriteArrayList<>();
    private final JumpCirclePipeline jumpCirclePipeline = new JumpCirclePipeline();
    private BufferAllocator allocator;
    private Immediate imm;
    private long startMillis = -1L;
    private boolean wasOnGround = true;

    public JumpCircle() {
        INSTANCE = this;
        this.addSettings(
                this.image, this.radiusSize, this.lifetime, this.colorMode, this.customColor);
    }

    @Override
    public void onDisable() {
        this.startMillis = -1L;
        this.circles.clear();
        this.jumpCirclePipeline.close();
        if (this.allocator != null) {
            this.allocator.close();
            this.allocator = null;
            this.imm = null;
        }

        super.onDisable();
    }

    @EventInit
    public void onWorldChange(EventChangeWorld event) {
        this.circles.clear();
    }

    private void spawnCircle() {
        if (mc.player != null && mc.world != null) {
            Vec3d pos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            if (!this.circles.isEmpty()) {
                JumpCircle.Circle last = this.circles.get(this.circles.size() - 1);
                if (System.currentTimeMillis() - last.start < 180L) {
                    return;
                }
            }

            double yBelow = this.raycastDownY(pos.add(0.0, 0.1, 0.0), 3.5);
            double y = Double.isFinite(yBelow) ? yBelow + 0.015 : pos.y + 0.015;
            this.circles.add(new JumpCircle.Circle(new Vec3d(pos.x, y, pos.z)));
        }
    }

    @EventInit
    public void onJump(EventJump event) {
        this.spawnCircle();
    }

    @EventInit
    public void onRender(EventRender3D e) {
        if (mc.player != null && mc.world != null) {
            boolean onGround = mc.player.isOnGround();
            if (this.wasOnGround && !onGround && mc.player.getVelocity().y > 0.02) {
                this.spawnCircle();
            }

            this.wasOnGround = onGround;
            this.circles.removeIf(c -> !c.alive());
            if (!this.circles.isEmpty()) {
                if (this.image.is("Shader")) {
                    this.renderShaderCircles();
                } else {
                    this.renderTextureCircles(e);
                }
            }
        }
    }

    private void renderTextureCircles(EventRender3D e) {
        if (this.allocator == null) {
            this.allocator = new BufferAllocator(262144);
            this.imm = VertexConsumerProvider.immediate(this.allocator);
        }

        MatrixStack stack = e.getMatrixStack();
        Vec3d camPos = mc.gameRenderer.getCamera().getCameraPos();
        VertexConsumer consumer = this.imm.getBuffer(JUMP_LAYER.apply(CIRCLE_TEXTURE));

        for (JumpCircle.Circle c : this.circles) {
            float alpha = c.getAlpha();
            if (!(alpha <= 0.001F)) {
                float sz = c.getRadius();
                int a = (int) (alpha * 255.0F);
                Color c1 = injectAlpha(c.getColor1(), a);
                Color c2 = injectAlpha(c.getColor2(), a);
                stack.push();
                stack.translate(c.pos.x - camPos.x, c.pos.y - camPos.y, c.pos.z - camPos.z);
                Matrix4f model = stack.peek().getPositionMatrix();
                this.drawQuad(consumer, model, sz, c1, c2);
                stack.pop();
            }
        }

        VertexConsumer ringConsumer = this.imm.getBuffer(JUMP_RING_LAYER);

        for (JumpCircle.Circle cx : this.circles) {
            float alpha = cx.getAlpha();
            if (!(alpha <= 0.001F)) {
                float sz = cx.getRadius();
                Color c1 = cx.getColor1();
                Color c2 = cx.getColor2();
                stack.push();
                stack.translate(cx.pos.x - camPos.x, cx.pos.y - camPos.y, cx.pos.z - camPos.z);
                Matrix4f model = stack.peek().getPositionMatrix();
                this.drawThinNeonRing(ringConsumer, model, sz, alpha, c1, c2, 1.5F);
                stack.pop();
            }
        }

        this.imm.draw();
    }

    private void drawThinNeonRing(
            VertexConsumer ringConsumer,
            Matrix4f model,
            float radius,
            float alpha,
            Color c1,
            Color c2,
            float intensity) {
        if (!(radius <= 0.05F) && !(alpha <= 0.01F)) {
            int segments = 90;
            float baseWidth = 0.03F;
            float hwCore = Math.max(0.002F, baseWidth * 0.25F);
            float hwLine = Math.max(0.005F, baseWidth * 0.7F);
            float hwAura = Math.max(0.012F, baseWidth * 1.5F);
            float trackRadius = radius * 0.74F;

            for (int i = 0; i < segments; i++) {
                float angle1 = (float) (i * 2.0 * Math.PI / segments);
                float angle2 = (float) ((i + 1) * 2.0 * Math.PI / segments);
                float cos1 = (float) Math.cos(angle1);
                float sin1 = (float) Math.sin(angle1);
                float cos2 = (float) Math.cos(angle2);
                float sin2 = (float) Math.sin(angle2);
                float ratio1 = (float) i / segments;
                float ratio2 = (float) (i + 1) / segments;
                Color col1 = interpolateColor(c1, c2, Math.abs(ratio1 * 2.0F - 1.0F));
                Color col2 = interpolateColor(c1, c2, Math.abs(ratio2 * 2.0F - 1.0F));
                int aAura = MathHelper.clamp((int) (alpha * 0.4F * intensity * 255.0F), 0, 255);
                this.emitSmoothRingSegment(
                        ringConsumer,
                        model,
                        trackRadius,
                        hwAura,
                        cos1,
                        sin1,
                        cos2,
                        sin2,
                        col1,
                        col2,
                        aAura);
                int aLine = MathHelper.clamp((int) (alpha * 0.9F * intensity * 255.0F), 0, 255);
                this.emitSmoothRingSegment(
                        ringConsumer,
                        model,
                        trackRadius,
                        hwLine,
                        cos1,
                        sin1,
                        cos2,
                        sin2,
                        col1,
                        col2,
                        aLine);
                int aCore = MathHelper.clamp((int) (alpha * 0.95F * intensity * 255.0F), 0, 255);
                Color core1 = interpolateColor(col1, Color.WHITE, 0.85F);
                Color core2 = interpolateColor(col2, Color.WHITE, 0.85F);
                this.emitSmoothRingSegment(
                        ringConsumer,
                        model,
                        trackRadius,
                        hwCore,
                        cos1,
                        sin1,
                        cos2,
                        sin2,
                        core1,
                        core2,
                        aCore);
            }
        }
    }

    private void emitSmoothRingSegment(
            VertexConsumer consumer,
            Matrix4f mat,
            float rMid,
            float hw,
            float cos1,
            float sin1,
            float cos2,
            float sin2,
            Color c1,
            Color c2,
            int peakAlpha) {
        float rIn = rMid - hw;
        float rOut = rMid + hw;
        float y = 0.001F;
        int colorMid1 = injectAlpha(c1, peakAlpha).getRGB();
        int colorMid2 = injectAlpha(c2, peakAlpha).getRGB();
        int colorZero1 = injectAlpha(c1, 0).getRGB();
        int colorZero2 = injectAlpha(c2, 0).getRGB();
        consumer.vertex(mat, rIn * cos1, y, rIn * sin1).color(colorZero1);
        consumer.vertex(mat, rMid * cos1, y, rMid * sin1).color(colorMid1);
        consumer.vertex(mat, rMid * cos2, y, rMid * sin2).color(colorMid2);
        consumer.vertex(mat, rIn * cos2, y, rIn * sin2).color(colorZero2);
        consumer.vertex(mat, rMid * cos1, y, rMid * sin1).color(colorMid1);
        consumer.vertex(mat, rOut * cos1, y, rOut * sin1).color(colorZero1);
        consumer.vertex(mat, rOut * cos2, y, rOut * sin2).color(colorZero2);
        consumer.vertex(mat, rMid * cos2, y, rMid * sin2).color(colorMid2);
    }

    private void drawQuad(VertexConsumer consumer, Matrix4f model, float sz, Color c1, Color c2) {
        this.drawVertex(consumer, model, -sz, -sz, 0.0F, 0.0F, c1.getRGB());
        this.drawVertex(consumer, model, -sz, sz, 0.0F, 1.0F, c2.getRGB());
        this.drawVertex(consumer, model, sz, sz, 1.0F, 1.0F, c1.getRGB());
        this.drawVertex(consumer, model, sz, -sz, 1.0F, 0.0F, c2.getRGB());
    }

    private static Color interpolateColor(Color a, Color b, float factor) {
        float f = MathHelper.clamp(factor, 0.0F, 1.0F);
        int red = (int) (a.getRed() + (b.getRed() - a.getRed()) * f);
        int green = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * f);
        int blue = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * f);
        return new Color(red, green, blue);
    }

    public void renderShaderCircles() {
        if (!this.circles.isEmpty() && mc.player != null && mc.world != null) {
            if (this.startMillis < 0L) {
                this.startMillis = System.currentTimeMillis();
            }

            GpuTextureView colorView = mc.getFramebuffer().getColorAttachmentView();
            GpuTextureView depthView = mc.getFramebuffer().getDepthAttachmentView();
            if (colorView != null && depthView != null) {
                int fw = mc.getWindow().getFramebufferWidth();
                int fh = mc.getWindow().getFramebufferHeight();
                float timeSeconds =
                        (float) (System.currentTimeMillis() - this.startMillis) / 1000.0F;
                Camera cam = mc.gameRenderer.getCamera();
                Vec3d camPosVec = cam.getCameraPos();
                Vector3f camPos =
                        new Vector3f((float) camPosVec.x, (float) camPosVec.y, (float) camPosVec.z);
                float dynamicFov = ((Integer) mc.options.getFov().getValue()).floatValue();

                try {
                    dynamicFov =
                            mc.gameRenderer.getFov(
                                    cam, mc.getRenderTickCounter().getTickProgress(true), true);
                } catch (Throwable var18) {
                }

                float fovRad = (float) Math.toRadians(dynamicFov);
                float aspect = (float) fw / fh;
                float nearPlane = 0.05F;
                float farPlane = mc.gameRenderer.getFarPlaneDistance();
                Matrix4f projMatrix =
                        new Matrix4f().setPerspective(fovRad, aspect, nearPlane, farPlane);
                Matrix4f viewMatrix = new Matrix4f().rotation(cam.getRotation()).invert();
                Matrix4f invProj = new Matrix4f(projMatrix).invert();
                Matrix4f invView = new Matrix4f(viewMatrix).invert();
                this.jumpCirclePipeline.render(
                        colorView,
                        colorView,
                        depthView,
                        fw,
                        fh,
                        timeSeconds,
                        this.circles,
                        0.07F,
                        false,
                        1,
                        1.6F,
                        projMatrix,
                        viewMatrix,
                        invProj,
                        invView,
                        camPos);
            }
        }
    }

    private void drawVertex(
            VertexConsumer vc, Matrix4f matrix, float x, float z, float u, float v, int color) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >>> 24;
        vc.vertex(matrix, x, 0.0F, z).texture(u, v).color(r, g, b, a);
    }

    private static Color injectAlpha(Color color, int alpha) {
        return new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                Math.max(0, Math.min(255, alpha)));
    }

    private double raycastDownY(Vec3d origin, double max) {
        if (mc.world == null) {
            return Double.NaN;
        } else {
            for (double dy = 0.0; dy <= max; dy += 0.05) {
                Vec3d p = origin.subtract(0.0, dy, 0.0);
                BlockPos pos = BlockPos.ofFloored(p);
                BlockState state = mc.world.getBlockState(pos);
                VoxelShape shape = state.getCollisionShape(mc.world, pos);
                if (!shape.isEmpty()) {
                    Box box = shape.getBoundingBox();
                    return pos.getY() + box.maxY;
                }
            }

            return Double.NaN;
        }
    }

    public static class Circle implements JumpCirclePipeline.CircleRenderData {
        public final Vec3d pos;
        public final long start = System.currentTimeMillis();
        public final float startSize = 0.1F;

        public Circle(Vec3d pos) {
            this.pos = pos;
        }

        public long getDuration() {
            float speed =
                    JumpCircle.INSTANCE != null && JumpCircle.INSTANCE.image.is("Shader")
                            ? 1.0F
                            : 1.0F;
            float life =
                    JumpCircle.INSTANCE != null
                            ? JumpCircle.INSTANCE.lifetime.get().floatValue()
                            : 1.2F;
            return Math.max(50L, (long) (life * 1000.0F / speed));
        }

        public float t() {
            return Math.min(
                    1.0F,
                    (float) (System.currentTimeMillis() - this.start) / (float) this.getDuration());
        }

        private float easeOutQuart(float x) {
            float i = 1.0F - x;
            return 1.0F - i * i * i * i;
        }

        public boolean alive() {
            return System.currentTimeMillis() - this.start <= this.getDuration();
        }

        @Override
        public Vector3f getPos() {
            return new Vector3f((float) this.pos.x, (float) this.pos.y, (float) this.pos.z);
        }

        @Override
        public float getRadius() {
            float rad =
                    JumpCircle.INSTANCE != null
                            ? JumpCircle.INSTANCE.radiusSize.get().floatValue()
                            : 1.8F;
            return 0.1F + (rad - 0.1F) * this.easeOutQuart(this.t());
        }

        @Override
        public float getAlpha() {
            float p = this.t();
            return (1.0F - p) * (1.0F - p);
        }

        @Override
        public float getProgress() {
            return this.t();
        }

        @Override
        public Color getColor1() {
            if (JumpCircle.INSTANCE != null && JumpCircle.INSTANCE.colorMode.is("Свой")) {
                return JumpCircle.INSTANCE.customColor.getColor();
            } else {
                int c1 = ThemeEditor.getColor(ThemeSettings.LOGO);
                return new Color(c1, true);
            }
        }

        @Override
        public Color getColor2() {
            if (JumpCircle.INSTANCE != null && JumpCircle.INSTANCE.colorMode.is("Свой")) {
                return JumpCircle.INSTANCE.customColor.getColor();
            } else {
                int c2 = ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL);
                return new Color(c2, true);
            }
        }
    }
}
