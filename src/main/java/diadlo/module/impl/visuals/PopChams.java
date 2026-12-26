package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

import diadlo.access.ILivingEntityRendererAccess;
import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.setting.ColorSetting;
import diadlo.utils.render.ColorUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@IModule(
        name = "TotemEffect",
        description = "Рисует призрака при срабатывании тотема",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class PopChams extends Module {
    private final ModeSetting effect = new ModeSetting("Эффект", "Призрак", "Призрак", "Ангел", "Пламя");
    private final SliderSetting duration =
            new SliderSetting("Время жизни", 1500.0, 500.0, 5000.0, 100.0);
    private final SliderSetting fadeTime =
            new SliderSetting("Время затухания", 500.0, 100.0, 2000.0, 50.0);
    private final BooleanSetting fill = new BooleanSetting("Заливка", true);
    private final ModeSetting colorMode = new ModeSetting("Цвет", "Тема", "Тема", "Свой");
    private final ColorSetting customColor =
            new ColorSetting("Свой цвет", true, -65536, () -> this.colorMode.is("Свой"));
    private final BooleanSetting shine = new BooleanSetting("Сияние", false);
    private final BooleanSetting self = new BooleanSetting("На себе", true);
    private final BooleanSetting rising = new BooleanSetting("Взлёт", true);
    private final SliderSetting riseSpeed =
            new SliderSetting("Скорость подъёма", 0.5, 0.1, 2.0, 0.1);
    private static final RenderPipeline FILL_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/popchams_fill"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer FILL_LAYER =
            RenderLayer.of(
                    "diadlo_popchams_fill",
                    RenderSetup.builder(FILL_PIPELINE)
                            .expectedBufferSize(65536)
                            .translucent()
                            .build());
    private static final RenderPipeline FILL_SHINE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/popchams_fill_shine"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer FILL_SHINE_LAYER =
            RenderLayer.of(
                    "diadlo_popchams_fill_shine",
                    RenderSetup.builder(FILL_SHINE_PIPELINE)
                            .expectedBufferSize(65536)
                            .translucent()
                            .build());
    private static final RenderPipeline OUTLINE_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "pipeline/popchams_outline"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer OUTLINE_LAYER =
            RenderLayer.of(
                    "diadlo_popchams_outline",
                    RenderSetup.builder(OUTLINE_PIPELINE)
                            .expectedBufferSize(65536)
                            .translucent()
                            .build());
    private final List<PopChams.Ghost> ghosts = new CopyOnWriteArrayList<>();
    private BufferAllocator allocator = null;
    private Immediate imm = null;

    public PopChams() {
        this.addSettings(
                this.effect,
                this.riseSpeed);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.ghosts.clear();
        if (this.allocator != null) {
            try {
                this.allocator.close();
            } catch (Throwable var2) {
            }

            this.allocator = null;
            this.imm = null;
        }
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (!e.isSend()
                && mc.world != null
                && e.getPacket() instanceof EntityStatusS2CPacket packet
                && packet.getStatus() == 35
                && packet.getEntity(mc.world) instanceof PlayerEntity player
                && (player != mc.player || this.self.get())) {
            mc.execute(() -> this.spawnGhost(player));
        }
    }

    private void spawnGhost(PlayerEntity player) {
        if (player != null && mc.world != null) {
            Vec3d pos = new Vec3d(player.getX(), player.getY(), player.getZ());
            List<PopChams.Quad> quads = new ArrayList<>();

            try {
                if (mc.getEntityRenderDispatcher().getRenderer(player)
                                instanceof PlayerEntityRenderer playerRenderer
                        && player instanceof AbstractClientPlayerEntity clientPlayer) {
                    PlayerEntityRenderState state = playerRenderer.createRenderState();
                    playerRenderer.updateRenderState(clientPlayer, state, 1.0F);
                    PlayerEntityModel model = (PlayerEntityModel) playerRenderer.getModel();
                    MatrixStack matrices = new MatrixStack();
                    if (playerRenderer instanceof ILivingEntityRendererAccess access) {
                        access.diadlo$invokeSetupTransforms(
                                state, matrices, state.bodyYaw, state.baseScale);
                    } else {
                        matrices.multiply(
                                RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - state.bodyYaw));
                    }

                    matrices.scale(-1.0F, -1.0F, 1.0F);
                    if (playerRenderer instanceof ILivingEntityRendererAccess access) {
                        access.diadlo$invokeScale(state, matrices);
                    }

                    matrices.translate(0.0F, -1.501F, 0.0F);
                    model.setAngles(state);
                    PopChams.CapturingVertexConsumer consumer =
                            new PopChams.CapturingVertexConsumer();
                    model.render(matrices, consumer, 15, 0, -1);
                    quads.addAll(consumer.quads);
                }
            } catch (Throwable var10) {
                var10.printStackTrace();
            }

            if (quads.isEmpty()) {
                quads.addAll(this.buildFallbackLimbs(player));
            }

            if (this.effect.is("Ангел")) {
                this.addAngelWings(quads, player.getBodyYaw());
            }

            this.ghosts.add(new PopChams.Ghost(pos, quads, System.currentTimeMillis()));
        }
    }

    private void addAngelWings(List<PopChams.Quad> quads, float bodyYaw) {
        float yaw = (float) Math.toRadians(bodyYaw);
        for (int side : new int[] {-1, 1}) {
            for (int feather = 0; feather < 3; feather++) {
                float inner = side * (0.18F + feather * 0.18F);
                float outer = side * (0.55F + feather * 0.20F);
                quads.add(new PopChams.Quad(
                        wingPoint(inner, 1.45F, 0.15F, yaw),
                        wingPoint(outer, 1.75F - feather * 0.14F, 0.2F, yaw),
                        wingPoint(outer, 1.45F - feather * 0.18F, 0.2F, yaw),
                        wingPoint(inner, 1.10F, 0.15F, yaw)));
            }
        }
    }

    private Vector3f wingPoint(float x, float y, float z, float yaw) {
        return new Vector3f(x * MathHelper.cos(yaw) - z * MathHelper.sin(yaw), y,
                x * MathHelper.sin(yaw) + z * MathHelper.cos(yaw));
    }

    private List<PopChams.Quad> buildFallbackLimbs(PlayerEntity player) {
        List<PopChams.Quad> list = new ArrayList<>();
        float u = 0.0625F;
        float yaw = player.getBodyYaw();
        boolean sneak = player.isSneaking();
        float swing = MathHelper.sin(player.age * 0.6662F) * 0.6F;
        MatrixStack stack = new MatrixStack();
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
        stack.scale(-1.0F, -1.0F, 1.0F);
        stack.translate(0.0, -1.5, 0.0);
        if (sneak) {
            stack.translate(0.0, 0.2, 0.0);
            stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(28.0F));
        }

        this.addBoxQuads(
                list,
                stack.peek().getPositionMatrix(),
                -4.0F * u,
                0.0F,
                -2.0F * u,
                8.0F * u,
                12.0F * u,
                4.0F * u);
        this.addBoxQuads(
                list,
                stack.peek().getPositionMatrix(),
                -4.0F * u,
                -8.0F * u,
                -4.0F * u,
                8.0F * u,
                8.0F * u,
                8.0F * u);
        stack.push();
        stack.translate(-6.0F * u, 2.0F * u, 0.0F);
        stack.multiply(RotationAxis.POSITIVE_X.rotation(-swing));
        stack.translate(6.0F * u, -2.0F * u, 0.0F);
        this.addBoxQuads(
                list,
                stack.peek().getPositionMatrix(),
                -8.0F * u,
                -2.0F * u,
                -2.0F * u,
                4.0F * u,
                12.0F * u,
                4.0F * u);
        stack.pop();
        stack.push();
        stack.translate(6.0F * u, 2.0F * u, 0.0F);
        stack.multiply(RotationAxis.POSITIVE_X.rotation(swing));
        stack.translate(-6.0F * u, -2.0F * u, 0.0F);
        this.addBoxQuads(
                list,
                stack.peek().getPositionMatrix(),
                4.0F * u,
                -2.0F * u,
                -2.0F * u,
                4.0F * u,
                12.0F * u,
                4.0F * u);
        stack.pop();
        stack.push();
        stack.translate(-2.0F * u, 12.0F * u, 0.0F);
        stack.multiply(RotationAxis.POSITIVE_X.rotation(swing));
        stack.translate(2.0F * u, -12.0F * u, 0.0F);
        this.addBoxQuads(
                list,
                stack.peek().getPositionMatrix(),
                -4.0F * u,
                12.0F * u,
                -2.0F * u,
                4.0F * u,
                12.0F * u,
                4.0F * u);
        stack.pop();
        stack.push();
        stack.translate(2.0F * u, 12.0F * u, 0.0F);
        stack.multiply(RotationAxis.POSITIVE_X.rotation(-swing));
        stack.translate(-2.0F * u, -12.0F * u, 0.0F);
        this.addBoxQuads(
                list,
                stack.peek().getPositionMatrix(),
                0.0F,
                12.0F * u,
                -2.0F * u,
                4.0F * u,
                12.0F * u,
                4.0F * u);
        stack.pop();
        return list;
    }

    private void addBoxQuads(
            List<PopChams.Quad> list,
            Matrix4f m,
            float x,
            float y,
            float z,
            float sx,
            float sy,
            float sz) {
        float x2 = x + sx;
        float y2 = y + sy;
        float z2 = z + sz;
        this.addQuad(list, m, x, y, z2, x2, y, z2, x2, y2, z2, x, y2, z2);
        this.addQuad(list, m, x2, y, z, x, y, z, x, y2, z, x2, y2, z);
        this.addQuad(list, m, x, y, z, x, y, z2, x, y2, z2, x, y2, z);
        this.addQuad(list, m, x2, y, z2, x2, y, z, x2, y2, z, x2, y2, z2);
        this.addQuad(list, m, x, y2, z2, x2, y2, z2, x2, y2, z, x, y2, z);
        this.addQuad(list, m, x, y, z, x2, y, z, x2, y, z2, x, y, z2);
    }

    private void addQuad(
            List<PopChams.Quad> list,
            Matrix4f m,
            float x0,
            float y0,
            float z0,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float x3,
            float y3,
            float z3) {
        Vector3f p0 = m.transformPosition(x0, y0, z0, new Vector3f());
        Vector3f p1 = m.transformPosition(x1, y1, z1, new Vector3f());
        Vector3f p2 = m.transformPosition(x2, y2, z2, new Vector3f());
        Vector3f p3 = m.transformPosition(x3, y3, z3, new Vector3f());
        list.add(new PopChams.Quad(p0, p1, p2, p3));
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (mc.world != null && mc.player != null && !this.ghosts.isEmpty()) {
            long now = System.currentTimeMillis();
            float dur = this.duration.get().floatValue();
            float fade = this.fadeTime.get().floatValue();
            this.ghosts.removeIf(g -> (float) (now - g.time) >= dur);
            if (!this.ghosts.isEmpty()) {
                boolean doFill = true;
                boolean doOutline = false;
                if (doFill || doOutline) {
                    if (this.allocator == null) {
                        this.allocator = new BufferAllocator(1048576);
                        this.imm = VertexConsumerProvider.immediate(this.allocator);
                    }

                    MatrixStack matrices = event.getMatrixStack();
                    Vec3d cam = event.getCameraPos();
                    int baseCol = this.effect.is("Ангел") ? 0xFFFFE7A8
                            : this.effect.is("Пламя") ? 0xFFFF7438
                            : Renderer2D.ColorUtil.getMainColor(1, 255);
                    int baseAlpha = ColorUtil.alpha(baseCol);
                    int fillBaseCol = ColorUtil.replAlpha(baseCol, (int) (baseAlpha * 0.39F));
                    if (doFill) {
                        RenderLayer layer = this.effect.is("Ангел") ? FILL_SHINE_LAYER : FILL_LAYER;
                        VertexConsumer fillBuf = this.imm.getBuffer(layer);

                        for (PopChams.Ghost g : this.ghosts) {
                            long elapsed = now - g.time;
                            float t = (float) elapsed / dur;
                            if (!(t >= 1.0F)) {
                                float alphaMult =
                                        (float) elapsed > dur - fade
                                                ? 1.0F - ((float) elapsed - (dur - fade)) / fade
                                                : 1.0F;
                                alphaMult = MathHelper.clamp(alphaMult, 0.0F, 1.0F);
                                int fCol = ColorUtil.multAlpha(fillBaseCol, alphaMult);
                                if (fCol >>> 24 > 0) {
                                    int fr = ColorUtil.red(fCol);
                                    int fg = ColorUtil.green(fCol);
                                    int fb = ColorUtil.blue(fCol);
                                    int fa = ColorUtil.alpha(fCol);
                                    float rise =
                                            this.rising.get()
                                                    ? t * this.riseSpeed.get().floatValue() * 2.0F
                                                    : 0.0F;
                                    matrices.push();
                                    matrices.translate(
                                            (float) (g.pos.x - cam.x),
                                            (float) (g.pos.y - cam.y + rise),
                                            (float) (g.pos.z - cam.z));
                                    Matrix4f m = matrices.peek().getPositionMatrix();

                                    for (PopChams.Quad q : g.quads) {
                                        fillBuf.vertex(m, q.p0.x, q.p0.y, q.p0.z)
                                                .color(fr, fg, fb, fa);
                                        fillBuf.vertex(m, q.p1.x, q.p1.y, q.p1.z)
                                                .color(fr, fg, fb, fa);
                                        fillBuf.vertex(m, q.p2.x, q.p2.y, q.p2.z)
                                                .color(fr, fg, fb, fa);
                                        fillBuf.vertex(m, q.p3.x, q.p3.y, q.p3.z)
                                                .color(fr, fg, fb, fa);
                                    }

                                    matrices.pop();
                                }
                            }
                        }
                    }

                    if (doOutline) {
                        VertexConsumer lineBuf = this.imm.getBuffer(OUTLINE_LAYER);

                        for (PopChams.Ghost gx : this.ghosts) {
                            long elapsed = now - gx.time;
                            float t = (float) elapsed / dur;
                            if (!(t >= 1.0F)) {
                                float alphaMult =
                                        (float) elapsed > dur - fade
                                                ? 1.0F - ((float) elapsed - (dur - fade)) / fade
                                                : 1.0F;
                                alphaMult = MathHelper.clamp(alphaMult, 0.0F, 1.0F);
                                int oCol = ColorUtil.multAlpha(baseCol, alphaMult);
                                if (oCol >>> 24 > 0) {
                                    int or = ColorUtil.red(oCol);
                                    int og = ColorUtil.green(oCol);
                                    int ob = ColorUtil.blue(oCol);
                                    int oa = ColorUtil.alpha(oCol);
                                    float rise =
                                            this.rising.get()
                                                    ? t * this.riseSpeed.get().floatValue() * 2.0F
                                                    : 0.0F;
                                    matrices.push();
                                    matrices.translate(
                                            (float) (gx.pos.x - cam.x),
                                            (float) (gx.pos.y - cam.y + rise),
                                            (float) (gx.pos.z - cam.z));
                                    Matrix4f m = matrices.peek().getPositionMatrix();

                                    for (PopChams.Quad q : gx.quads) {
                                        lineBuf.vertex(m, q.p0.x, q.p0.y, q.p0.z)
                                                .color(or, og, ob, oa);
                                        lineBuf.vertex(m, q.p1.x, q.p1.y, q.p1.z)
                                                .color(or, og, ob, oa);
                                        lineBuf.vertex(m, q.p1.x, q.p1.y, q.p1.z)
                                                .color(or, og, ob, oa);
                                        lineBuf.vertex(m, q.p2.x, q.p2.y, q.p2.z)
                                                .color(or, og, ob, oa);
                                        lineBuf.vertex(m, q.p2.x, q.p2.y, q.p2.z)
                                                .color(or, og, ob, oa);
                                        lineBuf.vertex(m, q.p3.x, q.p3.y, q.p3.z)
                                                .color(or, og, ob, oa);
                                        lineBuf.vertex(m, q.p3.x, q.p3.y, q.p3.z)
                                                .color(or, og, ob, oa);
                                        lineBuf.vertex(m, q.p0.x, q.p0.y, q.p0.z)
                                                .color(or, og, ob, oa);
                                    }

                                    matrices.pop();
                                }
                            }
                        }
                    }

                    try {
                        this.imm.draw();
                    } catch (Throwable var30) {
                        var30.printStackTrace();
                    }
                }
            }
        }
    }

    private static class CapturingVertexConsumer implements VertexConsumer {
        final List<PopChams.Quad> quads = new ArrayList<>();
        private final Vector3f[] current = new Vector3f[4];
        private int count = 0;

        private void addVertex(float x, float y, float z) {
            this.current[this.count++] = new Vector3f(x, y, z);
            if (this.count == 4) {
                this.quads.add(
                        new PopChams.Quad(
                                this.current[0],
                                this.current[1],
                                this.current[2],
                                this.current[3]));
                this.count = 0;
            }
        }

        public VertexConsumer vertex(float x, float y, float z) {
            this.addVertex(x, y, z);
            return this;
        }

        public VertexConsumer vertex(Matrix4fc matrix, float x, float y, float z) {
            Vector3f v = matrix.transformPosition(x, y, z, new Vector3f());
            this.addVertex(v.x, v.y, v.z);
            return this;
        }

        public VertexConsumer vertex(Entry matrix, float x, float y, float z) {
            return this.vertex(matrix.getPositionMatrix(), x, y, z);
        }

        public void vertex(
                float x,
                float y,
                float z,
                int color,
                float u,
                float v,
                int overlay,
                int light,
                float normalX,
                float normalY,
                float normalZ) {
            this.addVertex(x, y, z);
        }

        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        public VertexConsumer color(int argb) {
            return this;
        }

        public VertexConsumer texture(float u, float v) {
            return this;
        }

        public VertexConsumer overlay(int u, int v) {
            return this;
        }

        public VertexConsumer light(int u, int v) {
            return this;
        }

        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        public VertexConsumer lineWidth(float width) {
            return this;
        }
    }

    private static class Ghost {
        final Vec3d pos;
        final List<PopChams.Quad> quads;
        final long time;

        Ghost(Vec3d pos, List<PopChams.Quad> quads, long time) {
            this.pos = pos;
            this.quads = quads;
            this.time = time;
        }
    }

    public static class Quad {
        public final Vector3f p0;
        public final Vector3f p1;
        public final Vector3f p2;
        public final Vector3f p3;

        public Quad(Vector3f p0, Vector3f p1, Vector3f p2, Vector3f p3) {
            this.p0 = p0;
            this.p1 = p1;
            this.p2 = p2;
            this.p3 = p3;
        }
    }
}
