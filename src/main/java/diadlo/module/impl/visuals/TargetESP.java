package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.render.EventRender3D;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.impl.combat.TriggerBot;
import diadlo.module.impl.visuals.particle.ParticleRenderer;
import diadlo.renderengine.render.TorusReflectionRenderer;
import diadlo.renderengine.utils.animation.Animation;
import diadlo.renderengine.utils.animation.Direction;
import diadlo.renderengine.utils.animation.impl.EaseInOutQuad;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.HitBubbleEffect;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

@Environment(EnvType.CLIENT)
public class TargetESP {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static ModeSetting typeTargetEsp =
            new ModeSetting(
                    "Доп. эффект",
                    "Выключено",
                    "Выключено",
                    "Картинка",
                    "Призраки",
                    "Кольцо",
                    "Кубики",
                    "Кристаллы",
                    "Кольцо 2",
                    "Цепи",
                    "Призрачные орбиты",
                    "Райдер",
                    "Циркуль",
                    "Череп",
                    "Пентограма 1",
                    "Торус",
                    "Духи",
                    "Молнии");
    public static BooleanSetting throughWalls = new BooleanSetting("Сквозь стены", false);
    public static BooleanSetting torusDepth =
            new BooleanSetting("Глубина", false).hidden(() -> !typeTargetEsp.is("Торус"));
    public static SliderSetting torusSize =
            new SliderSetting("Размер", 1.3, 0.5, 3.0, 0.05)
                    .hidden(() -> !typeTargetEsp.is("Торус"));
    public static SliderSetting torusWidth =
            new SliderSetting("Ширина", 0.3, 0.05, 0.7, 0.01)
                    .hidden(() -> !typeTargetEsp.is("Торус"));
    public static SliderSetting torusGlow =
            new SliderSetting("Свечение", 1.0, 0.0, 3.0, 0.05)
                    .hidden(() -> !typeTargetEsp.is("Торус"));
    public static BooleanSetting hurtColor = new BooleanSetting("Окрашивание при ударе", false);
    public static SliderSetting rotateSpeed =
            new SliderSetting("Скорость вращения", 1.2, 0.2, 4.0, 0.05)
                    .hidden(() -> !typeTargetEsp.is("Картинка"));
    public static SliderSetting bmwGhostCount =
            new SliderSetting("Кол-во призраков", 3.0, 2.0, 5.0, 1.0)
                    .hidden(() -> !typeTargetEsp.is("Райдер"));
    public static SliderSetting bmwGhostLife =
            new SliderSetting("Время жизни (мс)", 350.0, 150.0, 500.0, 25.0)
                    .hidden(() -> !typeTargetEsp.is("Райдер"));
    public static SliderSetting bmwStrengthXZ =
            new SliderSetting("Цикл XZ", 2000.0, 1000.0, 5000.0, 100.0)
                    .hidden(() -> !typeTargetEsp.is("Райдер"));
    public static SliderSetting bmwStrengthY =
            new SliderSetting("Цикл Y", 1700.0, 1000.0, 5000.0, 100.0)
                    .hidden(() -> !typeTargetEsp.is("Райдер"));
    public static SliderSetting pentagramSpeed =
            new SliderSetting("Скорость пентограмы", 1.0, 0.1, 5.0, 0.1)
                    .hidden(() -> !typeTargetEsp.is("Пентограма 1"));
    public static SliderSetting ringRadius =
            new SliderSetting("Радиус кольца", 0.5, 0.3, 1.5, 0.05)
                    .hidden(() -> !typeTargetEsp.is("Кольцо"));
    public static SliderSetting ringSpeed =
            new SliderSetting("Скорость кольца", 1.0, 0.3, 3.0, 0.1)
                    .hidden(() -> !typeTargetEsp.is("Кольцо"));
    public static BooleanSetting hitBubbleEffect =
            new BooleanSetting("Раскол таргета", false).hidden(() -> !typeTargetEsp.is("Картинка"));
    public static ModeSetting hitBubbleColor =
            new ModeSetting("Цвет пузыря", "Клиент", "Радужный", "Клиент")
                    .hidden(() -> !typeTargetEsp.is("Картинка") || !hitBubbleEffect.get());
    public static BooleanSetting hitBubbleVoronoi =
            new BooleanSetting("Осколки", true)
                    .hidden(() -> !typeTargetEsp.is("Картинка") || !hitBubbleEffect.get());
    public static ModeSetting hitBubbleVoronoiPriority =
            new ModeSetting(
                            "Режим осколков",
                            "Сбалансированное",
                            "Производительность",
                            "Сбалансированное",
                            "Множество",
                            "Ультра")
                    .hidden(
                            () ->
                                    !typeTargetEsp.is("Картинка")
                                            || !hitBubbleEffect.get()
                                            || !hitBubbleVoronoi.get());
    public static ModeSetting typeImage =
            new ModeSetting(
                            "Режим картинки",
                            "Картинка 3",
                            "Картинка 1",
                            "Картинка 2",
                            "Картинка 3",
                            "Картинка 4")
                    .hidden(() -> !typeTargetEsp.is("Картинка"));
    public static SliderSetting imageSize =
            new SliderSetting("Размер картинки", 1.15, 0.6, 2.5, 0.05)
                    .hidden(() -> !typeTargetEsp.is("Картинка"));
    public static ModeSetting typeCube =
            new ModeSetting("Режим кубиков", "Новый", "Новый", "Старый")
                    .hidden(() -> !typeTargetEsp.is("Кубики"));
    private static final Identifier GLOW_TEXTURE =
            Identifier.of("diadlo", "textures/world/glow.png");
    private static final Identifier GLOW_TEXTURE_C =
            Identifier.of("diadlo", "textures/world/dashbloom.png");
    private static final Identifier CRYSTAL_GLOW_TEXTURE =
            Identifier.of("diadlo", "textures/world/dashbloom.png");
    private static final Identifier CHAIN_TEXTURE =
            Identifier.of("diadlo", "textures/targetesp/chain.png");
    private static final Identifier ESP_BLOOM_TEXTURE =
            Identifier.of("diadlo", "textures/targetesp/bloom.png");
    private static final Identifier PENTAGRAM_CIRCLE_1 =
            Identifier.of("diadlo", "textures/targetesp/circles1.png");
    private static final Identifier SKULL_0 =
            Identifier.of("diadlo", "textures/targetesp/skull_state_0.png");
    private static final Identifier SKULL_1 =
            Identifier.of("diadlo", "textures/targetesp/skull_state_1.png");
    private static final Identifier SKULL_2 =
            Identifier.of("diadlo", "textures/targetesp/skull_state_2.png");
    private static final float CHAINS_SCALE = 1.3F;
    private static final Identifier IMAGE_1 =
            Identifier.of("diadlo", "textures/targetesp/targetesp_1.png");
    private static final Identifier IMAGE_2 =
            Identifier.of("diadlo", "textures/targetesp/targetesp_2.png");
    private static final Identifier IMAGE_3 =
            Identifier.of("diadlo", "textures/targetesp/targetesp_3.png");
    private static final Identifier IMAGE_4 =
            Identifier.of("diadlo", "textures/targetesp/targetesp_4.png");
    public static Animation2 alpha = new Animation2();
    public static Animation2 size = new Animation2();
    private LivingEntity lastTarget = null;
    private BufferAllocator targetEspAllocator = null;
    private BufferAllocator targetEspAllocator2 = null;
    private BufferAllocator targetEspAllocQuad = null;
    private BufferAllocator targetEspAllocFill = null;
    private static long lastTime = 0L;
    private float animationNurik = 0.0F;
    private long currentTimeSpirits = 0L;
    private final ArrayList<TargetESP.OldCubeParticle> oldCubeParticles = new ArrayList<>();
    private static long oldCubeLastTime = System.currentTimeMillis();
    private static float oldCubeDeltaTime = 0.0F;
    private static final long OLD_CUBE_LIFE_TIME = 1000L;
    private static final int OLD_CUBE_PARTICLES_PER_SPAWN = 1;
    private static final float OLD_CUBE_SPAWN_INTERVAL = 0.02F;
    private static final int MAX_PARTICLES = 50;
    private float oldCubeSpawnAccumulator = 0.0F;
    private float spiritsRingAngle = 0.0F;
    private long spiritsRingLastTime = 0L;
    private static final int QUAD_BUFFER_SIZE_BYTES = 1024;
    private static final int RING2_TOTAL_POINTS = 138;
    private static final int RING2_TAIL_SEGMENTS = 26;
    private static final float RING2_HEAD_SIZE = 0.25F;
    private static final float[] RING2_COS = new float[138];
    private static final float[] RING2_SIN = new float[138];
    private static final float[] RING2_TAIL_PROGRESS = new float[26];
    private static final float[] RING2_TAIL_ALPHA = new float[26];
    private static final float[] RING2_TAIL_SIZE = new float[26];
    private final Animation2 ring2InterpolationAnimation = new Animation2();
    private float ring2Alpha;
    private float previousRing2Alpha;
    private float ring2Step;
    private final int[] ring2TailColors = new int[26];
    private final float[] ring2TailYOffsetFactors = new float[26];
    private static final float RING2_SPEED = 0.012F;
    private final Animation2 crystalAlphaAnimation = new Animation2();
    private final Animation2 hurtColorAnimation = new Animation2();
    private final Animation2 rhombusAlphaAnim = new Animation2();
    private final Animation2 rhombusSizeAnim = new Animation2();
    private final Animation2 rhombusHurtScaleAnim = new Animation2();
    private LivingEntity lstRhombusTarget;
    private Vec3d lstRhombusPos;
    private float lstRhombusHH;
    private boolean lstRhombusHadTarget;
    private long rhombusRotMs;
    private double rhombusRotPh;
    private static final RenderPipeline TEXTURED_QUADS_PIPELINE;
    private static final RenderPipeline TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE;
    private static final RenderPipeline RING_STRIP_PIPELINE;
    private static final RenderPipeline RING_LINE_PIPELINE;
    private static final RenderLayer RING_STRIP_LAYER;
    private static final RenderLayer RING_LINE_LAYER;
    private static final RenderPipeline COLOR_QUADS_PIPELINE;
    private static final RenderLayer COLOR_QUADS_LAYER;
    private static final RenderPipeline COLOR_LINES_PIPELINE;
    private static final RenderPipeline CUBE_LINES_PIPELINE;
    private static final RenderLayer CUBE_LINES_LAYER;
    private static final RenderPipeline TORUS_BODY_PIPELINE;
    private static final RenderLayer TORUS_BODY_LAYER;
    private static final RenderPipeline CRYSTAL_TRIANGLES_PIPELINE;
    private static final RenderLayer CRYSTAL_TRIANGLES_LAYER;
    private static final RenderPipeline TEXTURED_QUADS_ADDITIVE_PIPELINE;
    private static final RenderLayer CRYSTAL_GLOW_LAYER;
    private static final Identifier TARGET_RHOMBUS_TEXTURE;
    private static final RenderLayer RHOMBUS_LAYER;
    private static final RenderLayer RING2_GLOW_LAYER;
    private static final RenderLayer GLOW_NO_DEPTH_LAYER;
    private static final RenderLayer SPIRITS_GLOW_LAYER;
    private static final RenderLayer SPIRITS_BLOOM_LAYER;
    private static final RenderLayer SPIRITS_ADDITIVE_LAYER;
    private static final RenderLayer CHAIN_LAYER;
    private static final RenderLayer PENTAGRAM_CIRCLE_LAYER;
    private static final RenderLayer ESP_BLOOM_LAYER;
    private static final RenderLayer ESP_BLOOM_NO_DEPTH_LAYER;
    private static final RenderLayer SKULL_0_LAYER;
    private static final RenderLayer SKULL_1_LAYER;
    private static final RenderLayer SKULL_2_LAYER;
    private static final RenderLayer IMAGE_1_LAYER;
    private static final RenderLayer IMAGE_2_LAYER;
    private static final RenderLayer IMAGE_3_LAYER;
    private static final RenderLayer IMAGE_4_LAYER;
    private static final RenderPipeline HITBUBBLE_FILL_PIPELINE;
    private static final RenderLayer IMG1_BUBBLE_QUAD;
    private static final RenderLayer IMG2_BUBBLE_QUAD;
    private static final RenderLayer IMG3_BUBBLE_QUAD;
    private static final RenderLayer IMG4_BUBBLE_QUAD;
    private static final RenderLayer IMG1_BUBBLE_FILL;
    private static final RenderLayer IMG2_BUBBLE_FILL;
    private static final RenderLayer IMG3_BUBBLE_FILL;
    private static final RenderLayer IMG4_BUBBLE_FILL;
    private float appearValue = 0.0F;
    private float renderPartialTicks = 0.0F;
    private long riderLastSpawn;
    private LivingEntity lastHandledTarget = null;
    private Vec3d lastTargetPos = null;
    private float lastTargetHeight = 1.8F;
    private float lastTargetWidth = 0.6F;
    private final CopyOnWriteArrayList<TargetESP.GlowPoint> bmwPoints =
            new CopyOnWriteArrayList<>();
    private static final int ORBIT_PARTICLE_COUNT = 3;
    private static final float ORBIT_BASE_RADIUS = 0.4F;
    private static final float ORBIT_BASE_MUL = 0.1F;
    private static final float ORBIT_SPEED = 15.0F;
    private static final int ORBIT_TRAIL_LENGTH = 40;
    private static final float[] ORBIT_SCALE_CACHE;
    private final Vec3d[] orbitPositions = new Vec3d[3];
    private final Vec3d[] orbitMotions = new Vec3d[3];
    private final List<Vec3d>[] orbitTrails = new List[3];
    private float orbitMovingAngle = 0.0F;
    private long orbitLastTime = 0L;
    private float orbitShrinkValue = 0.0F;
    private LivingEntity orbitLastTarget = null;
    private float compassValue23 = 0.0F;
    private long compassTimestamp4 = System.currentTimeMillis();
    private long compassTimestamp5 = System.nanoTime();
    private final ArrayList<TargetESP.PentParticle> pentagramParticles = new ArrayList<>();
    private final ArrayDeque<TargetESP.PentParticle> pentagramPool = new ArrayDeque<>();
    private long lastPentagramParticleTime = 0L;
    private static final int MAX_PENTAGRAM_PARTICLES = 120;
    private static final float PENTAGRAM_PARTICLE_SPAWN_INTERVAL_MS = 35.0F;
    private long lastSkullTime = 0L;
    private float skullFadeProgress = 1.0F;
    private int skullCurrentState = -1;
    private int skullNextState = -1;
    private long skullShakeStart = 0L;
    private final HitBubbleEffect hitBubbleShatter = new HitBubbleEffect();
    private boolean hitBubbleShatterEmitted = false;
    private Vec3d hitBubbleLastMarkerPos = null;
    private float scaleValue = 0.0F;
    private float rotProgress = 0.0F;
    private float rotFrom = -280.0F;
    private float rotTo = 280.0F;
    private long lastRotateUpdate = System.currentTimeMillis();
    private static final int MAX_LIGHTNING_SEGMENTS = 512;
    private final TargetESP.LightningSegment[] lightningSegments =
            new TargetESP.LightningSegment[512];
    private int lightningSegmentCount = 0;
    private long lastLightningTime = 0L;
    private float lightningTimer = 0.0F;
    private Immediate markerImmediate;

    private RenderLayer skullLayer(int state) {
        return state == 0 ? SKULL_0_LAYER : (state == 1 ? SKULL_1_LAYER : SKULL_2_LAYER);
    }

    private RenderLayer imageLayer() {
        if (typeImage.is("Картинка 1")) {
            return IMAGE_1_LAYER;
        } else if (typeImage.is("Картинка 2")) {
            return IMAGE_2_LAYER;
        } else {
            return typeImage.is("Картинка 4") ? IMAGE_4_LAYER : IMAGE_3_LAYER;
        }
    }

    private Identifier imageTexture() {
        if (typeImage.is("Картинка 1")) {
            return IMAGE_1;
        } else if (typeImage.is("Картинка 2")) {
            return IMAGE_2;
        } else {
            return typeImage.is("Картинка 4") ? IMAGE_4 : IMAGE_3;
        }
    }

    private static RenderLayer hitBubbleQuadLayer(Identifier tex) {
        return RenderLayer.of(
                "diadlo_hitbubble_quad_" + tex.getPath(),
                RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                        .expectedBufferSize(4096)
                        .translucent()
                        .texture("Sampler0", tex)
                        .build());
    }

    private static RenderLayer hitBubbleFillLayer(Identifier tex) {
        return RenderLayer.of(
                "diadlo_hitbubble_fill_" + tex.getPath(),
                RenderSetup.builder(HITBUBBLE_FILL_PIPELINE)
                        .expectedBufferSize(262144)
                        .translucent()
                        .texture("Sampler0", tex)
                        .build());
    }

    private RenderLayer bubbleQuadLayer() {
        if (typeImage.is("Картинка 1")) {
            return IMG1_BUBBLE_QUAD;
        } else if (typeImage.is("Картинка 2")) {
            return IMG2_BUBBLE_QUAD;
        } else {
            return typeImage.is("Картинка 4") ? IMG4_BUBBLE_QUAD : IMG3_BUBBLE_QUAD;
        }
    }

    private RenderLayer bubbleFillLayer() {
        if (typeImage.is("Картинка 1")) {
            return IMG1_BUBBLE_FILL;
        } else if (typeImage.is("Картинка 2")) {
            return IMG2_BUBBLE_FILL;
        } else {
            return typeImage.is("Картинка 4") ? IMG4_BUBBLE_FILL : IMG3_BUBBLE_FILL;
        }
    }

    public TargetESP() {
        for (int i = 0; i < 3; i++) {
            this.orbitTrails[i] = new ArrayList<>();
            this.orbitMotions[i] = Vec3d.ZERO;
        }

        for (int i = 0; i < 512; i++) {
            this.lightningSegments[i] = new TargetESP.LightningSegment();
        }
    }

    public void cleanup() {
        if (this.targetEspAllocator != null) {
            this.targetEspAllocator.close();
            this.targetEspAllocator = null;
        }

        if (this.targetEspAllocator2 != null) {
            this.targetEspAllocator2.close();
            this.targetEspAllocator2 = null;
        }

        if (this.targetEspAllocQuad != null) {
            this.targetEspAllocQuad.close();
            this.targetEspAllocQuad = null;
        }

        if (this.targetEspAllocFill != null) {
            this.targetEspAllocFill.close();
            this.targetEspAllocFill = null;
        }
    }

    @EventInit
    public void onRender(EventRender3D e) {
        TargetESPOptions options = Diadlo.get != null && Diadlo.get.manager != null
                ? Diadlo.get.manager.get(TargetESPOptions.class) : null;
        if (options == null || !options.enable) return;
        alpha.update();
        this.rhombusAlphaAnim.update();
        this.rhombusSizeAnim.update();
        this.rhombusHurtScaleAnim.update();
        this.renderPartialTicks = e.getTickDelta();
        LivingEntity target = AttackAura.target != null ? AttackAura.target : TriggerBot.target;
        if (mc.world != null && mc.player != null) {
            AttackAura hitAura = (AttackAura) Diadlo.get.manager.getModule(AttackAura.class);
            TriggerBot triggerBot = (TriggerBot) Diadlo.get.manager.getModule(TriggerBot.class);
            if (hitAura != null || triggerBot != null) {
                boolean hasTargetNow = target != null && target.isAlive();
                this.appearValue =
                        this.animateTo(this.appearValue, hasTargetNow ? 1.0F : 0.0F, 0.05F);
                this.scaleValue =
                        this.animateTo(this.scaleValue, hasTargetNow ? 1.0F : 0.5F, 0.05F);
                if (hasTargetNow) {
                    this.lastHandledTarget = target;
                    float td = e.getTickDelta();
                    this.lastTargetPos =
                            new Vec3d(
                                    MathHelper.lerp(td, target.lastRenderX, target.getX()),
                                    MathHelper.lerp(td, target.lastRenderY, target.getY()),
                                    MathHelper.lerp(td, target.lastRenderZ, target.getZ()));
                    this.lastTargetHeight = target.getHeight();
                    this.lastTargetWidth = target.getWidth();
                }

                alpha.run(target == null ? 0.0 : 1.0, 0.35F, Easings.QUART_OUT);
                this.tickHitBubbleEffect(hasTargetNow);
                this.renderHitBubbleShatter(e);
                if (alpha.getValue() > 0.0) {
                    if (target != null) {
                        if (this.lastTarget != target) {
                            lastTime = 0L;
                            this.currentTimeSpirits = 0L;
                            this.animationNurik = 0.0F;
                            this.spiritsRingLastTime = 0L;
                            this.spiritsRingAngle = 0.0F;
                        }

                        this.lastTarget = target;
                    }

                    if (this.lastTarget != null
                            && ((!AttackAura.targetEspMode.is("Выкл") && !AttackAura.targetEspMode.is("Не отображать")) || !typeTargetEsp.is("Выключено"))) {
                        if (this.targetEspAllocator == null) {
                            this.targetEspAllocator = new BufferAllocator(1048576);
                        }

                        Immediate immediate =
                                VertexConsumerProvider.immediate(this.targetEspAllocator);
                        if (AttackAura.targetEspMode.is("Призраки 2")
                                || AttackAura.targetEspMode.is("Призраки")) {
                            this.renderSpiritsRing(
                                    e.getMatrixStack(),
                                    immediate,
                                    this.lastTarget,
                                    e.getTickDelta());
                        }

                        if (AttackAura.targetEspMode.is("Кольцо")) {
                            this.renderRing(
                                    e.getMatrixStack(),
                                    immediate,
                                    this.lastTarget,
                                    e.getTickDelta());
                        }

                        if (AttackAura.targetEspMode.is("Кристаллы")) {
                            this.renderCrystals(
                                    e.getMatrixStack(),
                                    immediate,
                                    this.lastTarget,
                                    e.getTickDelta());
                        }

                        if (AttackAura.targetEspMode.is("Духи")) {
                            this.renderSpirits(
                                    e.getMatrixStack(),
                                    immediate,
                                    this.lastTarget,
                                    e.getTickDelta());
                        }

                        if (AttackAura.targetEspMode.is("Ромб")) {
                            this.renderRhombus(
                                    e.getMatrixStack(),
                                    immediate,
                                    hasTargetNow ? target : null,
                                    e.getTickDelta(),
                                    RHOMBUS_LAYER);
                        }

                        if (AttackAura.targetEspMode.is("Ромб 2")) {
                            this.renderRhombus(
                                    e.getMatrixStack(),
                                    immediate,
                                    hasTargetNow ? target : null,
                                    e.getTickDelta(),
                                    IMAGE_3_LAYER);
                        }

                        if (AttackAura.targetEspMode.is("Молнии") || typeTargetEsp.is("Молнии")) {
                            this.renderLightningTarget(
                                    e.getMatrixStack(),
                                    immediate,
                                    this.lastTarget,
                                    e.getTickDelta());
                        }

                        switch (typeTargetEsp.get()) {
                            case "Картинка" -> renderMarker3D(e, immediate, this.lastTarget, hasTargetNow);
                            case "Призраки" -> renderSpiritsRing(e.getMatrixStack(), immediate, this.lastTarget, e.getTickDelta());
                            case "Кольцо" -> renderRing(e.getMatrixStack(), immediate, this.lastTarget, e.getTickDelta());
                            case "Кубики" -> renderCubes(e.getMatrixStack(), immediate, this.lastTarget, e.getTickDelta());
                            case "Кристаллы" -> renderCrystals(e.getMatrixStack(), immediate, this.lastTarget, e.getTickDelta());
                            case "Кольцо 2" -> renderRing2(e.getMatrixStack(), immediate, this.lastTarget, e.getTickDelta());
                            case "Цепи" -> drawChainsV2(e, immediate, this.lastTarget);
                            case "Призрачные орбиты" -> drawGhostOrbits3D(e, immediate, this.lastTarget);
                            case "Райдер" -> { if (System.currentTimeMillis() - riderLastSpawn > 40) { riderLastSpawn = System.currentTimeMillis(); addBMWGhosts(this.lastTarget, 3, 500, AttackAura.getESPColor(0, 1, this.lastTarget)); } drawBMW3D(e, immediate); }
                            case "Циркуль" -> drawCompass3D(e, immediate, this.lastTarget);
                            case "Череп" -> drawSkull3D(e, immediate, this.lastTarget);
                            case "Пентограма 1" -> renderPentagram3D(e, immediate, this.lastTarget);
                            case "Торус" -> renderTorusRing(e, this.lastTarget);
                            case "Духи" -> renderSpirits(e.getMatrixStack(), immediate, this.lastTarget, e.getTickDelta());
                            default -> { }
                        }
                        immediate.draw();
                    }
                } else {
                    this.lastTarget = null;
                    lastTime = 0L;
                    this.currentTimeSpirits = 0L;
                    this.animationNurik = 0.0F;
                    this.spiritsRingLastTime = 0L;
                    this.spiritsRingAngle = 0.0F;
                    this.appearValue = 0.0F;
                    this.lastTargetPos = null;
                    this.lastHandledTarget = null;
                    this.bmwPoints.clear();

                    for (int i = 0; i < 3; i++) {
                        this.orbitPositions[i] = null;
                        this.orbitMotions[i] = Vec3d.ZERO;
                        if (this.orbitTrails[i] != null) {
                            this.orbitTrails[i].clear();
                        }
                    }

                    this.orbitMovingAngle = 0.0F;
                    this.orbitLastTime = 0L;
                    this.orbitShrinkValue = 0.0F;
                    this.orbitLastTarget = null;
                    this.compassValue23 = 0.0F;
                    this.pentagramParticles.clear();
                    this.lastPentagramParticleTime = 0L;
                    this.lastSkullTime = 0L;
                    this.skullFadeProgress = 1.0F;
                    this.skullCurrentState = -1;
                    this.skullNextState = -1;
                    this.skullShakeStart = 0L;
                }
            }
        }
    }

    private void renderRing(
            MatrixStack matrices, Immediate immediate, LivingEntity target, float partialTicks) {
        if (target != null) {
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            double x = MathHelper.lerp(partialTicks, target.lastRenderX, target.getX());
            double y = MathHelper.lerp(partialTicks, target.lastRenderY, target.getY());
            double z = MathHelper.lerp(partialTicks, target.lastRenderZ, target.getZ());
            matrices.push();
            matrices.translate(x - cameraPos.x, y - cameraPos.y, z - cameraPos.z);
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            float alphaPC = (float) alpha.getValue();
            float height = target.getHeight();
            float radius = target.getWidth() * 0.8F;
            double duration = 3000.0;
            double elapsed = System.currentTimeMillis() % (long) duration;
            boolean sideFlag = elapsed > duration / 2.0;
            double progress = elapsed / (duration / 2.0);
            if (sideFlag) {
                progress--;
            } else {
                progress = 1.0 - progress;
            }

            progress =
                    progress < 0.5
                            ? 2.0 * progress * progress
                            : 1.0 - Math.pow(-2.0 * progress + 2.0, 2.0) / 2.0;
            double eased =
                    height
                            / 2.0
                            * (progress > 0.5 ? 1.0 - progress : progress)
                            * (sideFlag ? -1.0 : 1.0);
            float ringY = (float) (height * progress);
            float trailY = (float) (height * progress + eased);
            VertexConsumer strip = immediate.getBuffer(RING_STRIP_LAYER);

            for (int i = 0; i <= 360; i++) {
                int cl = AttackAura.getESPColor(i, alphaPC, target);
                int cr = cl >> 16 & 0xFF;
                int cg = cl >> 8 & 0xFF;
                int cb = cl & 0xFF;
                int ca = cl >>> 24;
                double rad = Math.toRadians(i);
                float xPos = (float) (Math.cos(rad) * radius);
                float zPos = (float) (Math.sin(rad) * radius);
                strip.vertex(matrix, xPos, ringY, zPos).color(cr, cg, cb, ca);
                strip.vertex(matrix, xPos, trailY, zPos).color(cr, cg, cb, 0);
            }

            VertexConsumer line = immediate.getBuffer(RING_LINE_LAYER);

            for (int i = 0; i <= 360; i++) {
                int cl = AttackAura.getESPColor(i, alphaPC, target);
                double rad = Math.toRadians(i);
                float xPos = (float) (Math.cos(rad) * radius);
                float zPos = (float) (Math.sin(rad) * radius);
                line.vertex(matrix, xPos, ringY, zPos).color(cl);
            }

            matrices.pop();
        }
    }

    private void renderRhombus(
            MatrixStack matrices,
            Immediate immediate,
            LivingEntity target,
            float partialTicks,
            RenderLayer layer) {
        boolean hasTarget = target != null && target.isAlive();
        this.rhombusAlphaAnim.run(hasTarget ? 1.0 : 0.0, 0.35, Easings.QUAD_OUT);
        this.rhombusSizeAnim.run(hasTarget ? 1.0 : 2.0, 0.35, Easings.BACK_OUT);
        float alphaVal = (float) this.rhombusAlphaAnim.getValue();
        if (!hasTarget && alphaVal <= 0.01F) {
            this.lstRhombusHadTarget = false;
            this.lstRhombusTarget = null;
        } else {
            Vec3d bp;
            float hh;
            if (hasTarget) {
                bp =
                        new Vec3d(
                                MathHelper.lerp(partialTicks, target.lastRenderX, target.getX()),
                                MathHelper.lerp(partialTicks, target.lastRenderY, target.getY()),
                                MathHelper.lerp(partialTicks, target.lastRenderZ, target.getZ()));
                hh = target.getHeight() / 2.0F;
                this.lstRhombusPos = bp;
                this.lstRhombusHH = hh;
                this.lstRhombusHadTarget = true;
                this.lstRhombusTarget = target;
            } else {
                LivingEntity f = this.lstRhombusTarget;
                if (f != null && f.isAlive()) {
                    bp =
                            new Vec3d(
                                    MathHelper.lerp(partialTicks, f.lastRenderX, f.getX()),
                                    MathHelper.lerp(partialTicks, f.lastRenderY, f.getY()),
                                    MathHelper.lerp(partialTicks, f.lastRenderZ, f.getZ()));
                    hh = f.getHeight() / 2.0F;
                    this.lstRhombusPos = bp;
                    this.lstRhombusHH = hh;
                } else {
                    if (this.lstRhombusPos == null || !this.lstRhombusHadTarget) {
                        return;
                    }

                    bp = this.lstRhombusPos;
                    hh = this.lstRhombusHH;
                }
            }

            float hf =
                    hasTarget && target.maxHurtTime > 0
                            ? MathHelper.clamp(
                                    (float) target.hurtTime / target.maxHurtTime, 0.0F, 1.0F)
                            : 0.0F;
            this.rhombusHurtScaleAnim.run(MathHelper.lerp(hf, 1.0, 0.85), 0.15, Easings.QUAD_OUT);
            float sz =
                    (float)
                            (this.rhombusSizeAnim.getValue()
                                    * this.rhombusHurtScaleAnim.getValue()
                                    * AttackAura.espRhombusSize.get());
            long now = System.currentTimeMillis();
            double dt = this.rhombusRotMs == 0L ? 0.0 : (now - this.rhombusRotMs) / 1000.0;
            this.rhombusRotMs = now;
            this.rhombusRotPh += 1.667 * (hasTarget ? 1.0 : 1.5) * dt;
            Vec3d cp = mc.gameRenderer.getCamera().getCameraPos();
            matrices.push();
            matrices.translate(bp.x - cp.x, bp.y + hh - cp.y, bp.z - cp.z);
            matrices.multiply(mc.gameRenderer.getCamera().getRotation());
            matrices.multiply(
                    RotationAxis.POSITIVE_Z.rotationDegrees(
                            (float) (Math.sin(this.rhombusRotPh) * 180.0)));
            int cl =
                    AttackAura.getESPColor(
                            0, MathHelper.clamp(alphaVal, 0.0F, 1.0F), hasTarget ? target : null);
            int red = Math.min(255, (cl >> 16 & 0xFF) + 30);
            int green = Math.min(255, (cl >> 8 & 0xFF) + 30);
            int blue = Math.min(255, (cl & 0xFF) + 30);
            int a = cl >>> 24;
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            VertexConsumer buffer = immediate.getBuffer(layer);
            float half = sz / 2.0F;
            texVertex(buffer, matrix, -half, -half, 0.0F, 0.0F, 1.0F, red, green, blue, a);
            texVertex(buffer, matrix, half, -half, 0.0F, 1.0F, 1.0F, red, green, blue, a);
            texVertex(buffer, matrix, half, half, 0.0F, 1.0F, 0.0F, red, green, blue, a);
            texVertex(buffer, matrix, -half, half, 0.0F, 0.0F, 0.0F, red, green, blue, a);
            matrices.pop();
        }
    }

    private void renderLightningTarget(
            MatrixStack matrices, Immediate immediate, LivingEntity target, float partialTicks) {
        if (target != null) {
            long now = System.nanoTime();
            float delta =
                    this.lastLightningTime == 0L
                            ? 0.016666668F
                            : Math.min((float) (now - this.lastLightningTime) / 1.0E9F, 0.05F);
            this.lastLightningTime = now;
            this.lightningTimer += delta;
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            double x = MathHelper.lerp(partialTicks, target.lastRenderX, target.getX());
            double y = MathHelper.lerp(partialTicks, target.lastRenderY, target.getY());
            double z = MathHelper.lerp(partialTicks, target.lastRenderZ, target.getZ());
            matrices.push();
            matrices.translate(x - cameraPos.x, y - cameraPos.y, z - cameraPos.z);
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            float alphaPC = (float) alpha.getValue();
            float height = target.getHeight();
            float radius = target.getWidth() * 0.75F + 0.16F;
            int baseColor = AttackAura.getESPColor(0, alphaPC, target);
            float camX = (float) (cameraPos.x - x);
            float camY = (float) (cameraPos.y - y);
            float camZ = (float) (cameraPos.z - z);
            this.lightningSegmentCount = 0;
            this.generateLightningBolts(0.0F, 0.0F, height, 0.0F, radius, baseColor, alphaPC);
            Vector3f rightAxis = new Vector3f(1.0F, 0.0F, 0.0F);
            Vector3f upAxis = new Vector3f(0.0F, 1.0F, 0.0F);
            mc.gameRenderer.getCamera().getRotation().transform(rightAxis);
            mc.gameRenderer.getCamera().getRotation().transform(upAxis);
            RenderLayer bloomLayer = ParticleRenderer.getParticleLayer(ParticleRenderer.GLOW_BLOOM);
            VertexConsumer bloomBuffer = immediate.getBuffer(bloomLayer);

            for (int i = 0; i < this.lightningSegmentCount; i++) {
                TargetESP.LightningSegment seg = this.lightningSegments[i];
                drawBillboardBloom(
                        bloomBuffer,
                        matrix,
                        seg.x1,
                        seg.y1,
                        seg.z1,
                        0.38F,
                        rightAxis,
                        upAxis,
                        seg.color,
                        seg.a1 * 0.35F);
                float mx = (seg.x1 + seg.x2) * 0.5F;
                float my = (seg.y1 + seg.y2) * 0.5F;
                float mz = (seg.z1 + seg.z2) * 0.5F;
                drawBillboardBloom(
                        bloomBuffer,
                        matrix,
                        mx,
                        my,
                        mz,
                        0.38F,
                        rightAxis,
                        upAxis,
                        seg.color,
                        (seg.a1 + seg.a2) * 0.5F * 0.35F);
                if (i == this.lightningSegmentCount - 1) {
                    drawBillboardBloom(
                            bloomBuffer,
                            matrix,
                            seg.x2,
                            seg.y2,
                            seg.z2,
                            0.38F,
                            rightAxis,
                            upAxis,
                            seg.color,
                            seg.a2 * 0.35F);
                }
            }

            RenderLayer sampleLayer =
                    ParticleRenderer.getParticleLayer(ParticleRenderer.GLOW_BLOOM_SAMPLE);
            VertexConsumer sampleBuffer = immediate.getBuffer(sampleLayer);

            for (int ix = 0; ix < this.lightningSegmentCount; ix++) {
                TargetESP.LightningSegment seg = this.lightningSegments[ix];
                drawBillboardBloom(
                        sampleBuffer,
                        matrix,
                        seg.x1,
                        seg.y1,
                        seg.z1,
                        0.2F,
                        rightAxis,
                        upAxis,
                        seg.color,
                        seg.a1 * 0.55F);
                float mx = (seg.x1 + seg.x2) * 0.5F;
                float my = (seg.y1 + seg.y2) * 0.5F;
                float mz = (seg.z1 + seg.z2) * 0.5F;
                drawBillboardBloom(
                        sampleBuffer,
                        matrix,
                        mx,
                        my,
                        mz,
                        0.2F,
                        rightAxis,
                        upAxis,
                        seg.color,
                        (seg.a1 + seg.a2) * 0.5F * 0.55F);
                if (ix == this.lightningSegmentCount - 1) {
                    drawBillboardBloom(
                            sampleBuffer,
                            matrix,
                            seg.x2,
                            seg.y2,
                            seg.z2,
                            0.2F,
                            rightAxis,
                            upAxis,
                            seg.color,
                            seg.a2 * 0.55F);
                }
            }

            VertexConsumer lineBuffer = immediate.getBuffer(CUBE_LINES_LAYER);

            for (int ixx = 0; ixx < this.lightningSegmentCount; ixx++) {
                TargetESP.LightningSegment seg = this.lightningSegments[ixx];
                drawGlowSheathSegment(lineBuffer, matrix, seg, camX, camY, camZ, 0.024F, 0.25F);
                drawGlowSheathSegment(lineBuffer, matrix, seg, camX, camY, camZ, 0.012F, 0.45F);
            }

            for (int ixx = 0; ixx < this.lightningSegmentCount; ixx++) {
                TargetESP.LightningSegment seg = this.lightningSegments[ixx];
                int coreCol = ColorUtil.overCol(seg.color, -1, 0.65F);
                int c1 = ColorUtil.multAlpha(coreCol, seg.a1);
                int c2 = ColorUtil.multAlpha(coreCol, seg.a2);
                drawLightningSegment(
                        lineBuffer, matrix, seg.x1, seg.y1, seg.z1, seg.x2, seg.y2, seg.z2, c1, c2);
            }

            matrices.pop();
        }
    }

    private void addLightningSegment(
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float a1,
            float a2,
            int color) {
        if (this.lightningSegmentCount < 512) {
            TargetESP.LightningSegment s = this.lightningSegments[this.lightningSegmentCount++];
            s.x1 = x1;
            s.y1 = y1;
            s.z1 = z1;
            s.x2 = x2;
            s.y2 = y2;
            s.z2 = z2;
            s.a1 = a1;
            s.a2 = a2;
            s.color = color;
        }
    }

    private void generateLightningBolts(
            float centerX,
            float centerY,
            float height,
            float centerZ,
            float radius,
            int color,
            float alphaMul) {
        byte numBolts = 3;
        byte segmentsPerBolt = 3;
        float time6 = this.lightningTimer * 6.0F;
        int timeInt = (int) time6;
        float timeFrac = time6 - timeInt;
        float speed = 1.3F;
        float twoPi = (float) (Math.PI * 2);

        for (int bolt = 0; bolt < numBolts; bolt++) {
            float boltTime = this.lightningTimer * speed + (float) bolt / numBolts;
            int floorTime = (int) Math.floor(boltTime);
            float fracTime = boltTime - floorTime;
            float appear = MathHelper.clamp(fracTime / 0.08F, 0.0F, 1.0F);
            float disappear = 1.0F - MathHelper.clamp((fracTime - 0.42F) / 0.3F, 0.0F, 1.0F);
            float flicker =
                    MathHelper.clamp(
                            0.55F + 0.45F * hashNoise(bolt, 900, 0, timeInt, timeFrac), 0.0F, 1.0F);
            float boltAlpha = appear * disappear * flicker;
            if (!(boltAlpha <= 0.01F)) {
                float finalAlpha = boltAlpha * alphaMul;
                float rotAngle = this.lightningTimer * 0.9F;
                float yWobble =
                        height * 0.16F * (float) Math.sin(this.lightningTimer * 1.7F + bolt * 2.1F);
                float baseAngle = hashNoise1(bolt, 11, floorTime) * (float) Math.PI;
                float angleSpread = 0.6F + 0.5F * Math.abs(hashNoise1(bolt, 12, floorTime));
                float dir = hashNoise1(bolt, 13, floorTime) >= 0.0F ? 1.0F : -1.0F;
                float startY = centerY + height * (0.85F + 0.05F * hashNoise1(bolt, 14, floorTime));
                float heightSpan = height * 0.67F;
                float r = radius * (1.0F + 0.12F * hashNoise1(bolt, 15, floorTime));
                float prevX = 0.0F;
                float prevY = 0.0F;
                float prevZ = 0.0F;

                for (int seg = 0; seg <= segmentsPerBolt; seg++) {
                    float prog = (float) seg / segmentsPerBolt;
                    float angle = baseAngle + rotAngle + dir * angleSpread * twoPi * prog;
                    float curX = centerX + (float) Math.cos(angle) * r;
                    float curZ = centerZ + (float) Math.sin(angle) * r;
                    float curY = startY - heightSpan * prog + yWobble;
                    if (seg > 0) {
                        int seed = (bolt * 131 + seg) * 17 + floorTime * 101 | 1;
                        this.subdivideLightning(
                                prevX,
                                prevY,
                                prevZ,
                                curX,
                                curY,
                                curZ,
                                4,
                                finalAlpha,
                                finalAlpha,
                                color,
                                seed,
                                0,
                                timeInt,
                                timeFrac);
                    }

                    prevX = curX;
                    prevY = curY;
                    prevZ = curZ;
                }
            }
        }
    }

    private void subdivideLightning(
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            int depth,
            float a1,
            float a2,
            int color,
            int seed,
            int branchDepth,
            int timeInt,
            float timeFrac) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (depth > 0 && len >= 1.0E-4F) {
            float nx = dx / len;
            float ny = dy / len;
            float nz = dz / len;
            float upX = Math.abs(ny) < 0.9F ? 0.0F : 1.0F;
            float upY = Math.abs(ny) < 0.9F ? 1.0F : 0.0F;
            float px = -nz * upY;
            float py = nz * upX;
            float pz = nx * upY - ny * upX;
            float plen = (float) Math.sqrt(px * px + py * py + pz * pz);
            if (plen < 1.0E-5F) {
                plen = 1.0F;
            }

            px /= plen;
            py /= plen;
            pz /= plen;
            float bx = ny * pz - nz * py;
            float by = nz * px - nx * pz;
            float bz = nx * py - ny * px;
            float r1 = hashNoise(seed, 0, 0, timeInt, timeFrac);
            float r2 = hashNoise(seed, 1, 0, timeInt, timeFrac);
            float displace = len * 0.3F;
            float midX = (x1 + x2) * 0.5F + (px * r1 + bx * r2) * displace;
            float midY = (y1 + y2) * 0.5F + (py * r1 + by * r2) * displace;
            float midZ = (z1 + z2) * 0.5F + (pz * r1 + bz * r2) * displace;
            float midA = (a1 + a2) * 0.5F;
            this.subdivideLightning(
                    x1,
                    y1,
                    z1,
                    midX,
                    midY,
                    midZ,
                    depth - 1,
                    a1,
                    midA,
                    color,
                    seed * 2 + 7,
                    branchDepth,
                    timeInt,
                    timeFrac);
            this.subdivideLightning(
                    midX,
                    midY,
                    midZ,
                    x2,
                    y2,
                    z2,
                    depth - 1,
                    midA,
                    a2,
                    color,
                    seed * 2 + 9,
                    branchDepth,
                    timeInt,
                    timeFrac);
            if (branchDepth < 2 && depth >= 2 && hashNoise(seed, 2, 0, timeInt, timeFrac) > 0.45F) {
                float br1 = hashNoise(seed, 3, 0, timeInt, timeFrac);
                float br2 = hashNoise(seed, 4, 0, timeInt, timeFrac);
                float dirX = nx * 0.4F + px * br1 + bx * br2;
                float dirY = ny * 0.4F + py * br1 + by * br2;
                float dirZ = nz * 0.4F + pz * br1 + bz * br2;
                float dlen = (float) Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
                if (dlen < 1.0E-5F) {
                    dlen = 1.0F;
                }

                float branchLen = len * 0.75F;
                this.subdivideLightning(
                        midX,
                        midY,
                        midZ,
                        midX + dirX / dlen * branchLen,
                        midY + dirY / dlen * branchLen,
                        midZ + dirZ / dlen * branchLen,
                        Math.min(depth - 1, 3),
                        midA * 0.7F,
                        0.0F,
                        color,
                        seed * 3 + 13,
                        branchDepth + 1,
                        timeInt,
                        timeFrac);
            }
        } else {
            this.addLightningSegment(x1, y1, z1, x2, y2, z2, a1, a2, color);
        }
    }

    private static void drawBillboardBloom(
            VertexConsumer buffer,
            Matrix4f matrix,
            float px,
            float py,
            float pz,
            float size,
            Vector3f rightAxis,
            Vector3f upAxis,
            int color,
            float alpha) {
        if (!(size <= 0.0F) && !(alpha <= 0.005F)) {
            int a = MathHelper.clamp((int) (255.0F * alpha), 0, 255);
            if (a != 0) {
                int r = color >> 16 & 0xFF;
                int g = color >> 8 & 0xFF;
                int b = color & 0xFF;
                float half = size * 0.5F;
                float rx = rightAxis.x * half;
                float ry = rightAxis.y * half;
                float rz = rightAxis.z * half;
                float ux = upAxis.x * half;
                float uy = upAxis.y * half;
                float uz = upAxis.z * half;
                buffer.vertex(matrix, px - rx - ux, py - ry - uy, pz - rz - uz)
                        .texture(0.0F, 0.0F)
                        .color(r, g, b, a);
                buffer.vertex(matrix, px - rx + ux, py - ry + uy, pz - rz + uz)
                        .texture(0.0F, 1.0F)
                        .color(r, g, b, a);
                buffer.vertex(matrix, px + rx + ux, py + ry + uy, pz + rz + uz)
                        .texture(1.0F, 1.0F)
                        .color(r, g, b, a);
                buffer.vertex(matrix, px + rx - ux, py + ry - uy, pz + rz - uz)
                        .texture(1.0F, 0.0F)
                        .color(r, g, b, a);
            }
        }
    }

    private static void drawGlowSheathSegment(
            VertexConsumer buffer,
            Matrix4f matrix,
            TargetESP.LightningSegment seg,
            float camX,
            float camY,
            float camZ,
            float radius,
            float alphaMul) {
        float dx = seg.x2 - seg.x1;
        float dy = seg.y2 - seg.y1;
        float dz = seg.z2 - seg.z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!(len < 1.0E-5F)) {
            float midX = (seg.x1 + seg.x2) * 0.5F;
            float midY = (seg.y1 + seg.y2) * 0.5F;
            float midZ = (seg.z1 + seg.z2) * 0.5F;
            float vx = camX - midX;
            float vy = camY - midY;
            float vz = camZ - midZ;
            float nx = dy * vz - dz * vy;
            float ny = dz * vx - dx * vz;
            float nz = dx * vy - dy * vx;
            float nlen = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (nlen < 1.0E-5F) {
                nx = 0.0F;
                ny = 1.0F;
                nz = 0.0F;
            } else {
                nx /= nlen;
                ny /= nlen;
                nz /= nlen;
            }

            float ox = dy * nz - dz * ny;
            float oy = dz * nx - dx * nz;
            float oz = dx * ny - dy * nx;
            float olen = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
            if (olen < 1.0E-5F) {
                ox = 1.0F;
                oy = 0.0F;
                oz = 0.0F;
            } else {
                ox /= olen;
                oy /= olen;
                oz /= olen;
            }

            float off1X = nx * radius;
            float off1Y = ny * radius;
            float off1Z = nz * radius;
            float off2X = ox * radius;
            float off2Y = oy * radius;
            float off2Z = oz * radius;
            int c1 = ColorUtil.multAlpha(seg.color, seg.a1 * alphaMul);
            int c2 = ColorUtil.multAlpha(seg.color, seg.a2 * alphaMul);
            if (c1 >>> 24 != 0 || c2 >>> 24 != 0) {
                drawLightningSegment(
                        buffer,
                        matrix,
                        seg.x1 + off1X,
                        seg.y1 + off1Y,
                        seg.z1 + off1Z,
                        seg.x2 + off1X,
                        seg.y2 + off1Y,
                        seg.z2 + off1Z,
                        c1,
                        c2);
                drawLightningSegment(
                        buffer,
                        matrix,
                        seg.x1 - off1X,
                        seg.y1 - off1Y,
                        seg.z1 - off1Z,
                        seg.x2 - off1X,
                        seg.y2 - off1Y,
                        seg.z2 - off1Z,
                        c1,
                        c2);
                drawLightningSegment(
                        buffer,
                        matrix,
                        seg.x1 + off2X,
                        seg.y1 + off2Y,
                        seg.z1 + off2Z,
                        seg.x2 + off2X,
                        seg.y2 + off2Y,
                        seg.z2 + off2Z,
                        c1,
                        c2);
                drawLightningSegment(
                        buffer,
                        matrix,
                        seg.x1 - off2X,
                        seg.y1 - off2Y,
                        seg.z1 - off2Z,
                        seg.x2 - off2X,
                        seg.y2 - off2Y,
                        seg.z2 - off2Z,
                        c1,
                        c2);
            }
        }
    }

    private static void drawLightningSegment(
            VertexConsumer buffer,
            Matrix4f matrix,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            int c1,
            int c2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!(len < 1.0E-5F)) {
            int r1 = c1 >> 16 & 0xFF;
            int g1 = c1 >> 8 & 0xFF;
            int b1 = c1 & 0xFF;
            int a1 = c1 >>> 24;
            int r2 = c2 >> 16 & 0xFF;
            int g2 = c2 >> 8 & 0xFF;
            int b2 = c2 & 0xFF;
            int a2 = c2 >>> 24;
            buffer.vertex(matrix, x1, y1, z1).color(r1, g1, b1, a1);
            buffer.vertex(matrix, x2, y2, z2).color(r2, g2, b2, a2);
        }
    }

    private static float hashNoise(int var0, int var1, int var2, int var3, float var4) {
        float var5 = hashNoise1(var0, var1, var3 * 4 + var2);
        float var6 = hashNoise1(var0, var1, (var3 + 1) * 4 + var2);
        float var7 = var4 * var4 * (3.0F - 2.0F * var4);
        return var5 + (var6 - var5) * var7;
    }

    private static float hashNoise1(int var0, int var1, int var2) {
        int var3 = var0 * 374761393 + var1 * 668265263 + var2 * 1274126177;
        var3 = (var3 ^ var3 >>> 13) * 1274126177;
        var3 ^= var3 >>> 16;
        return (var3 & 65535) / 32768.0F - 1.0F;
    }

    private void renderSpirits(
            MatrixStack matrices, Immediate immediate, LivingEntity target, float partialTicks) {
        if (target != null) {
            float speed = 1.3F;
            float verticalSpeed = 1.5F;
            float baseSizePx = 0.6F;
            int trailLength = 24;
            float radiusConst = 0.65F;
            float upperPosition = 1.8F;
            float lowerPosition = 0.1F;
            float animAlpha = (float) alpha.getValue();
            if (!(animAlpha <= 0.001F)) {
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                double bx = MathHelper.lerp(partialTicks, target.lastRenderX, target.getX());
                double by = MathHelper.lerp(partialTicks, target.lastRenderY, target.getY());
                double bz = MathHelper.lerp(partialTicks, target.lastRenderZ, target.getZ());
                double t = System.currentTimeMillis() / 384.61539872299335;
                double tv = System.currentTimeMillis() / 666.6666666666666;
                int espColor = getESPColor(0, animAlpha, target);
                VertexConsumer buffer = immediate.getBuffer(SPIRITS_ADDITIVE_LAYER);
                float radius = 0.65F;

                for (int k = 0; k < 4; k++) {
                    for (int j = 0; j < 24; j++) {
                        float kf = j / 24.0F;
                        double tj = t - j * 0.05;
                        double tvj = tv - j * 0.05;
                        double cyc = (Math.sin(tvj) + 1.0) * 0.5;
                        double baseAngle = Math.toRadians(k * 90.0 + tj * 50.0 % 360.0);
                        double offX = Math.cos(baseAngle) * radius;
                        double offZ = Math.sin(baseAngle) * radius;
                        double offY =
                                k % 2 == 0 ? 0.1F + 1.6999999F * cyc : 1.8F - 1.6999999F * cyc;
                        float sizeFactor = 1.0F - kf * 0.6F;
                        float dynSize = 0.6F * sizeFactor;
                        int dynAlpha =
                                MathHelper.clamp((int) (200.0F * animAlpha * sizeFactor), 0, 255);
                        int trailColor =
                                ColorUtil.applyOpacity(
                                        ColorUtil.getColor(
                                                (int)
                                                        (ColorUtil.red(espColor)
                                                                * (1.0F - kf * 0.7F)),
                                                (int)
                                                        (ColorUtil.green(espColor)
                                                                * (1.0F - kf * 0.7F)),
                                                (int)
                                                        (ColorUtil.blue(espColor)
                                                                * (1.0F - kf * 0.7F))),
                                        dynAlpha);
                        this.drawBillboardInternal(
                                buffer,
                                matrices,
                                cameraPos,
                                bx + offX,
                                by + offY,
                                bz + offZ,
                                dynSize * 0.5F,
                                trailColor,
                                0.0F);
                    }

                    radius *= -1.0F;
                }
            }
        }
    }

    private void renderSpiritsRing(
            MatrixStack matrices, Immediate immediate, LivingEntity target, float partialTicks) {
        if (target != null) {
            long currentTime = System.currentTimeMillis();
            if (this.spiritsRingLastTime == 0L) {
                this.spiritsRingLastTime = currentTime;
            }

            long timeDiff = currentTime - this.spiritsRingLastTime;
            if (timeDiff > 0L) {
                this.spiritsRingAngle += (float) (5L * timeDiff) / 600.0F;
            }

            this.spiritsRingLastTime = currentTime;
            Vec3d lerpedPos = target.getLerpedPos(partialTicks);
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            double baseX = lerpedPos.x - cameraPos.x;
            double baseY = lerpedPos.y - cameraPos.y;
            double baseZ = lerpedPos.z - cameraPos.z;
            float alphaPC = (float) alpha.getValue();
            int baseColor = getESPColor(0, alphaPC, target);
            Camera camera = mc.gameRenderer.getCamera();
            float entityHeight = target.getHeight();
            double duration = 2000.0;
            double elapsed = currentTime % duration;
            double t = elapsed / duration;
            double progress = 0.5 + 0.5 * Math.sin(t * 2.0 * Math.PI - (Math.PI / 2));
            double eased = entityHeight / 1.0F * 0.3 * Math.cos(t * 2.0 * Math.PI);
            float ringY = (float) (entityHeight * progress + eased);
            int numGroups = 3;
            int particlesPerGroup = 12;
            float ringRadius = 0.65F;
            float arcLength = (float) ((Math.PI * 2) / numGroups * 0.4F);
            float angleStepPerParticle = arcLength / (particlesPerGroup - 1);
            int n7 = -25;
            int n8 = 50;
            matrices.push();

            for (int i = 0; i < numGroups; i++) {
                float groupOffset = (float) ((Math.PI * 2) / numGroups * i);

                for (int j = 0; j < particlesPerGroup; j++) {
                    float angle = this.spiritsRingAngle + groupOffset + j * angleStepPerParticle;
                    double particleX = baseX + ringRadius * Math.cos(angle);
                    double particleZ = baseZ + ringRadius * Math.sin(angle);
                    float bobY = 0.1F * (float) Math.sin(this.spiritsRingAngle + j * 0.2F);
                    double particleY = baseY + ringY + bobY;
                    int c = getESPColor((i * particlesPerGroup + j) * 4, alphaPC, target);
                    int r = c >> 16 & 0xFF;
                    int g = c >> 8 & 0xFF;
                    int b = c & 0xFF;
                    int a = (int) (alphaPC * 255.0F);
                    float scale = 0.005F + j / 2500.0F;
                    matrices.push();
                    matrices.translate(particleX, particleY, particleZ);
                    matrices.scale(scale, scale, scale);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
                    Matrix4f matrix = matrices.peek().getPositionMatrix();
                    VertexConsumer buffer = immediate.getBuffer(SPIRITS_GLOW_LAYER);
                    buffer.vertex(matrix, n7, n7 + n8, 0.0F)
                            .color(r, g, b, a)
                            .texture(0.0F, 1.0F)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(15728880)
                            .normal(0.0F, 0.0F, 1.0F);
                    buffer.vertex(matrix, n7 + n8, n7 + n8, 0.0F)
                            .color(r, g, b, a)
                            .texture(1.0F, 1.0F)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(15728880)
                            .normal(0.0F, 0.0F, 1.0F);
                    buffer.vertex(matrix, n7 + n8, n7, 0.0F)
                            .color(r, g, b, a)
                            .texture(1.0F, 0.0F)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(15728880)
                            .normal(0.0F, 0.0F, 1.0F);
                    buffer.vertex(matrix, n7, n7, 0.0F)
                            .color(r, g, b, a)
                            .texture(0.0F, 0.0F)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(15728880)
                            .normal(0.0F, 0.0F, 1.0F);
                    matrices.pop();
                    float bloomScale = (scale + j / 2000.0F) * 1.5F;
                    int ba = (int) (alphaPC * 255.0F * 0.2F);
                    matrices.push();
                    matrices.translate(particleX, particleY, particleZ);
                    matrices.scale(bloomScale, bloomScale, bloomScale);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
                    Matrix4f bloomMatrix = matrices.peek().getPositionMatrix();
                    VertexConsumer bloomBuffer = immediate.getBuffer(SPIRITS_BLOOM_LAYER);
                    bloomBuffer
                            .vertex(bloomMatrix, n7, n7 + n8, 0.0F)
                            .color(r, g, b, ba)
                            .texture(0.0F, 1.0F)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(15728880)
                            .normal(0.0F, 0.0F, 1.0F);
                    bloomBuffer
                            .vertex(bloomMatrix, n7 + n8, n7 + n8, 0.0F)
                            .color(r, g, b, ba)
                            .texture(1.0F, 1.0F)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(15728880)
                            .normal(0.0F, 0.0F, 1.0F);
                    bloomBuffer
                            .vertex(bloomMatrix, n7 + n8, n7, 0.0F)
                            .color(r, g, b, ba)
                            .texture(1.0F, 0.0F)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(15728880)
                            .normal(0.0F, 0.0F, 1.0F);
                    bloomBuffer
                            .vertex(bloomMatrix, n7, n7, 0.0F)
                            .color(r, g, b, ba)
                            .texture(0.0F, 0.0F)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(15728880)
                            .normal(0.0F, 0.0F, 1.0F);
                    matrices.pop();
                }
            }

            matrices.pop();
        }
    }

    private static void drawGradientQuad(
            VertexConsumer buffer, Matrix4f matrix, int color, int alpha) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        buffer.vertex(matrix, -0.5F, -0.5F, 0.0F)
                .color(r, g, b, alpha)
                .texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
        buffer.vertex(matrix, 0.5F, -0.5F, 0.0F)
                .color(r, g, b, alpha)
                .texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
        buffer.vertex(matrix, 0.5F, 0.5F, 0.0F)
                .color(r, g, b, alpha)
                .texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
        buffer.vertex(matrix, -0.5F, 0.5F, 0.0F)
                .color(r, g, b, alpha)
                .texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
    }

    private void renderCubes(
            MatrixStack matrices, Immediate immediate, LivingEntity target, float partialTicks) {
        if (target != null) {
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            long time = System.currentTimeMillis();
            int count = 24;
            double radius = 0.4 + target.getWidth() / 2.0F + 0.35F - 0.35F * alpha.get();
            double heightRange = target.getHeight();
            Vec3d lerpedPos = target.getLerpedPos(partialTicks);
            float alphaPC = (float) alpha.getValue();
            size.update();
            int hurtTicks = target.hurtTime;
            float hurtPC = (float) Math.sin(hurtTicks * (Math.PI / 20));
            size.run(hurtPC, 0.4F, Easings.QUART_OUT);
            float atts = size.get();
            int redColor = ColorUtil.getColor(200, 70, 70, (int) (60.0F * alphaPC));
            int fadeColor = ColorUtil.fade();
            int baseColor = ColorUtil.multAlpha(fadeColor, alphaPC * 0.35F);
            int color = ColorUtil.overCol(baseColor, redColor, atts);
            int glowCol =
                    ColorUtil.overCol(
                            ColorUtil.multAlpha(fadeColor, alphaPC),
                            ColorUtil.getColor(200, 100, 100, (int) (255.0F * alphaPC)),
                            atts);

            for (int i = 0; i < count; i++) {
                double r1 = Math.sin(i * 132.12 + 4.12);
                double r2 = Math.cos(i * 453.21 + 1.23);
                double r3 = Math.sin(i * 789.34 + 9.87);
                double speedFactor = 1.0;
                double angleOffset = (Math.PI * 2) / count * i;
                double timeFactor = time / 6000.0 * (Math.PI * 2) * speedFactor;
                double angle = timeFactor + angleOffset;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;
                double ySpeed = 1.0 + r1 * 0.2;
                double yPhase = angleOffset + r3 * 2.0;
                double yOffset =
                        Math.sin(time / 9000.0 * (Math.PI * 2) * ySpeed + yPhase) * 0.45 + 0.55;
                double y = yOffset * heightRange;
                double cX = lerpedPos.x + x - cameraPos.x;
                double cY = lerpedPos.y + y - cameraPos.y;
                double cZ = lerpedPos.z + z - cameraPos.z;
                matrices.push();
                matrices.translate(cX, cY, cZ);
                float pulse = 1.0F + 0.15F * (float) Math.sin(time / 400.0 + i * 1.5);
                float cubeSize = 0.19F * pulse;
                double hurtFactor = atts * (0.5 + 0.5 * Math.sin(i * 123.45));
                if (hurtFactor > 0.05) {
                    cubeSize = (float) (cubeSize * (1.0 - hurtFactor * 0.2));
                    double pushOut = hurtFactor * 0.4;
                    matrices.translate(Math.cos(angle) * pushOut, 0.0, Math.sin(angle) * pushOut);
                }

                matrices.push();
                float selfRotSpeed = 12000.0F + (float) r3 * 2000.0F;
                float selfRot =
                        (float) (time % (long) Math.abs(selfRotSpeed))
                                / Math.abs(selfRotSpeed)
                                * 360.0F;
                if (i % 3 == 0) {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(selfRot));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(selfRot));
                } else if (i % 3 == 1) {
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(selfRot));
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(selfRot));
                } else {
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(selfRot));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(selfRot));
                }

                VertexConsumer buffer = immediate.getBuffer(COLOR_QUADS_LAYER);
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                drawColorCube(buffer, matrix, ColorUtil.multAlpha(color, 0.5F), cubeSize);
                int lineColor = ColorUtil.multAlpha(color, alphaPC * 1.0F);
                VertexConsumer lineBuffer = immediate.getBuffer(CUBE_LINES_LAYER);
                drawCubeLines(lineBuffer, matrix, lineColor, cubeSize);
                matrices.pop();
                matrices.push();
                matrices.multiply(
                        RotationAxis.POSITIVE_Y.rotationDegrees(
                                -mc.gameRenderer.getCamera().getYaw()));
                matrices.multiply(
                        RotationAxis.POSITIVE_X.rotationDegrees(
                                mc.gameRenderer.getCamera().getPitch()));
                VertexConsumer glowBuffer = immediate.getBuffer(SPIRITS_BLOOM_LAYER);
                Matrix4f glowMatrix = matrices.peek().getPositionMatrix();
                float glowSize = cubeSize * 3.0F;
                matrices.scale(glowSize, glowSize, glowSize);
                drawGradientQuad(glowBuffer, glowMatrix, glowCol, (int) (125.0F * alphaPC));
                matrices.pop();
                matrices.pop();
            }
        }
    }

    private static void drawColorCube(
            VertexConsumer buffer, Matrix4f matrix, int color, float size) {
        float s = size / 2.0F;
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;
        buffer.vertex(matrix, -s, s, -s).color(r, g, b, a);
        buffer.vertex(matrix, -s, s, s).color(r, g, b, a);
        buffer.vertex(matrix, s, s, s).color(r, g, b, a);
        buffer.vertex(matrix, s, s, -s).color(r, g, b, a);
        buffer.vertex(matrix, -s, -s, -s).color(r, g, b, a);
        buffer.vertex(matrix, s, -s, -s).color(r, g, b, a);
        buffer.vertex(matrix, s, -s, s).color(r, g, b, a);
        buffer.vertex(matrix, -s, -s, s).color(r, g, b, a);
        buffer.vertex(matrix, -s, s, s).color(r, g, b, a);
        buffer.vertex(matrix, -s, -s, s).color(r, g, b, a);
        buffer.vertex(matrix, s, -s, s).color(r, g, b, a);
        buffer.vertex(matrix, s, s, s).color(r, g, b, a);
        buffer.vertex(matrix, -s, s, -s).color(r, g, b, a);
        buffer.vertex(matrix, s, s, -s).color(r, g, b, a);
        buffer.vertex(matrix, s, -s, -s).color(r, g, b, a);
        buffer.vertex(matrix, -s, -s, -s).color(r, g, b, a);
        buffer.vertex(matrix, -s, s, -s).color(r, g, b, a);
        buffer.vertex(matrix, -s, -s, -s).color(r, g, b, a);
        buffer.vertex(matrix, -s, -s, s).color(r, g, b, a);
        buffer.vertex(matrix, -s, s, s).color(r, g, b, a);
        buffer.vertex(matrix, s, s, -s).color(r, g, b, a);
        buffer.vertex(matrix, s, s, s).color(r, g, b, a);
        buffer.vertex(matrix, s, -s, s).color(r, g, b, a);
        buffer.vertex(matrix, s, -s, -s).color(r, g, b, a);
    }

    private static void drawCubeLines(
            VertexConsumer buffer, Matrix4f matrix, int color, float size) {
        float s = size / 2.0F;
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;
        drawLine(buffer, matrix, -s, -s, -s, s, -s, -s, r, g, b, a);
        drawLine(buffer, matrix, s, -s, -s, s, -s, s, r, g, b, a);
        drawLine(buffer, matrix, s, -s, s, -s, -s, s, r, g, b, a);
        drawLine(buffer, matrix, -s, -s, s, -s, -s, -s, r, g, b, a);
        drawLine(buffer, matrix, -s, s, -s, s, s, -s, r, g, b, a);
        drawLine(buffer, matrix, s, s, -s, s, s, s, r, g, b, a);
        drawLine(buffer, matrix, s, s, s, -s, s, s, r, g, b, a);
        drawLine(buffer, matrix, -s, s, s, -s, s, -s, r, g, b, a);
        drawLine(buffer, matrix, -s, -s, -s, -s, s, -s, r, g, b, a);
        drawLine(buffer, matrix, s, -s, -s, s, s, -s, r, g, b, a);
        drawLine(buffer, matrix, s, -s, s, s, s, s, r, g, b, a);
        drawLine(buffer, matrix, -s, -s, s, -s, s, s, r, g, b, a);
    }

    private static void drawLine(
            VertexConsumer buffer,
            Matrix4f matrix,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            int r,
            int g,
            int b,
            int a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }

    private void renderCubesOld(
            MatrixStack matrices, Immediate immediate, LivingEntity target, float partialTicks) {
        if (target == null) {
            this.oldCubeParticles.clear();
        } else {
            Iterator<TargetESP.OldCubeParticle> iterator = this.oldCubeParticles.iterator();

            while (iterator.hasNext()) {
                TargetESP.OldCubeParticle particle = iterator.next();
                if (particle.animation.getDirection() != Direction.FORWARDS
                        && particle.animation.getOutput() <= 0.0F) {
                    iterator.remove();
                }
            }

            long currentTime = System.currentTimeMillis();
            oldCubeDeltaTime =
                    Math.max(
                            0.001F,
                            Math.min(0.1F, (float) (currentTime - oldCubeLastTime) / 1000.0F));
            oldCubeLastTime = currentTime;
            if (this.oldCubeParticles.size() < 50) {
                this.oldCubeSpawnAccumulator = this.oldCubeSpawnAccumulator + oldCubeDeltaTime;

                while (this.oldCubeSpawnAccumulator >= 0.02F && this.oldCubeParticles.size() < 50) {
                    this.oldCubeSpawnAccumulator -= 0.02F;

                    for (int i = 0; i < 1 && this.oldCubeParticles.size() < 50; i++) {
                        double rand = Mathf.random(0.0F, 360.0F);
                        double x = Math.cos(rand * Math.PI / 180.0) * 0.7F;
                        double y = Mathf.getRandomNumberBetween(0.04F, 0.2F);
                        double z = Math.sin(rand * Math.PI / 180.0) * 0.7F;
                        this.oldCubeParticles.add(new TargetESP.OldCubeParticle(target, x, y, z));
                    }
                }
            }

            if (!this.oldCubeParticles.isEmpty()) {
                float alphaPC = (float) alpha.getValue();
                size.update();
                int hurtTicks = target.hurtTime;
                float hurtPC = (float) Math.sin(hurtTicks * (Math.PI / 20));
                size.run(hurtPC, 0.4F, Easings.QUART_OUT);
                float atts = size.get();
                int redColor = ColorUtil.getColor(200, 70, 70, (int) (60.0F * alphaPC));
                int fadeColor = ColorUtil.fade();
                int baseColor = ColorUtil.multAlpha(fadeColor, alphaPC * 0.35F);
                int color = ColorUtil.overCol(baseColor, redColor, atts);
                int glowCol =
                        ColorUtil.overCol(
                                ColorUtil.multAlpha(fadeColor, alphaPC),
                                ColorUtil.getColor(200, 100, 100, (int) (255.0F * alphaPC)),
                                atts);
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                float pitch = mc.gameRenderer.getCamera().getPitch();
                float yaw = mc.gameRenderer.getCamera().getYaw();

                for (TargetESP.OldCubeParticle particle : this.oldCubeParticles) {
                    particle.update(partialTicks);
                    particle.render(
                            matrices,
                            immediate,
                            color,
                            glowCol,
                            alphaPC,
                            atts,
                            partialTicks,
                            cameraPos,
                            pitch,
                            yaw,
                            SPIRITS_BLOOM_LAYER);
                }
            }
        }
    }

    private void renderCrystals(
            MatrixStack matrices, Immediate immediate, LivingEntity target, float tickDelta) {
        if (target != null) {
            float alphaPC = (float) alpha.getValue();
            if (!(alphaPC <= 0.01F)) {
                this.hurtColorAnimation.update();
                float easedAnim = this.easeOutCubic(alphaPC);
                Vec3d targetPos = target.getLerpedPos(tickDelta);
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Vec3d renderPos = targetPos.subtract(cameraPos);
                float time = (mc.player.age + tickDelta) * 6.0F;
                float entityHeight = target.getHeight();
                float entityWidth = target.getWidth();
                float halfWidth = entityWidth * 0.5F;
                int baseColor = getESPColor(0, alphaPC, target);
                matrices.push();
                matrices.translate(renderPos.x, renderPos.y, renderPos.z);
                Camera camera = mc.gameRenderer.getCamera();
                VertexConsumer glowBuffer = immediate.getBuffer(CRYSTAL_GLOW_LAYER);
                int crystalCount = 14;

                for (int i = 0; i < crystalCount; i++) {
                    float seed1 = (float) Math.sin(i * 1.7F + 0.3F) * 0.5F + 0.5F;
                    float seed2 = (float) Math.cos(i * 2.3F + 0.7F) * 0.5F + 0.5F;
                    float seed3 = (float) Math.sin(i * 3.1F + 1.1F) * 0.5F + 0.5F;
                    float angleOffset = i * (360.0F / crystalCount) + seed1 * 12.0F;
                    float angle = time + angleOffset;
                    float radius = halfWidth + 0.25F + seed3 * 0.15F;
                    float x = radius * (float) Math.cos(Math.toRadians(angle));
                    float z = radius * (float) Math.sin(Math.toRadians(angle));
                    float y = seed2 * entityHeight;
                    float crystalScale = 0.24F * easedAnim;
                    matrices.push();
                    matrices.translate(x, y, z);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
                    matrices.scale(crystalScale * 3.6F, crystalScale * 3.6F, crystalScale * 3.6F);
                    Matrix4f glowMatrix = matrices.peek().getPositionMatrix();
                    int glowColor = ColorUtil.multAlpha(baseColor, alphaPC * 0.5F);
                    drawGradientQuad(glowBuffer, glowMatrix, glowColor, glowColor >> 24 & 0xFF);
                    matrices.pop();
                }

                VertexConsumer geomBuffer = immediate.getBuffer(CRYSTAL_TRIANGLES_LAYER);

                for (int i = 0; i < crystalCount; i++) {
                    float seed1 = (float) Math.sin(i * 1.7F + 0.3F) * 0.5F + 0.5F;
                    float seed2 = (float) Math.cos(i * 2.3F + 0.7F) * 0.5F + 0.5F;
                    float seed3 = (float) Math.sin(i * 3.1F + 1.1F) * 0.5F + 0.5F;
                    float angleOffset = i * (360.0F / crystalCount) + seed1 * 12.0F;
                    float angle = time + angleOffset;
                    float radius = halfWidth + 0.25F + seed3 * 0.15F;
                    float x = radius * (float) Math.cos(Math.toRadians(angle));
                    float z = radius * (float) Math.sin(Math.toRadians(angle));
                    float y = seed2 * entityHeight;
                    this.drawCrystalGeometry(
                            matrices,
                            geomBuffer,
                            x,
                            y,
                            z,
                            0.24F * easedAnim,
                            angle,
                            baseColor,
                            alphaPC * 0.7F);
                }

                matrices.pop();
            }
        }
    }

    private void drawCrystalTriangle(
            VertexConsumer buffer,
            Matrix4f matrix,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float x3,
            float y3,
            float z3,
            int r,
            int g,
            int b,
            int a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
        buffer.vertex(matrix, x3, y3, z3).color(r, g, b, a);
    }

    private int getThemeColorAngle(int angle) {
        int baseColor = ColorUtil.fade();
        float hueShift = angle % 360 / 360.0F * 0.15F;
        float[] hsv =
                Color.RGBtoHSB(
                        baseColor >> 16 & 0xFF, baseColor >> 8 & 0xFF, baseColor & 0xFF, null);
        hsv[0] = (hsv[0] + hueShift) % 1.0F;
        int shifted = Color.HSBtoRGB(hsv[0], hsv[1], hsv[2]);
        return shifted & 16777215 | baseColor & 0xFF000000;
    }

    private void drawCrystalGeometry(
            MatrixStack matrices,
            VertexConsumer buffer,
            float x,
            float y,
            float z,
            float scale,
            float yaw,
            int color,
            float alpha) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw + 90.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        matrices.scale(scale, scale, scale);
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = (int) (255.0F * alpha);
        int aDark = (int) (255.0F * alpha);
        int rL = Math.min(255, (int) (r * 0.1F));
        int gL = Math.min(255, (int) (g * 0.1F));
        int bL = Math.min(255, (int) (b * 0.1F));
        int rLDark = Math.min(255, r);
        int gLDark = Math.min(255, g);
        int bLDark = Math.min(255, b);
        float d = 0.3F;
        float h = 0.5F;
        float[][] vertices =
                new float[][] {
                    {0.0F, h, 0.0F},
                    {0.0F, -h, 0.0F},
                    {d, 0.0F, d},
                    {-d, 0.0F, -d},
                    {d, 0.0F, -d},
                    {-d, 0.0F, d}
                };
        int[][] faces =
                new int[][] {
                    {0, 2, 5}, {0, 5, 3}, {0, 3, 4}, {0, 4, 2}, {1, 2, 5}, {1, 5, 3}, {1, 3, 4},
                    {1, 4, 2}
                };

        for (int[] face : faces) {
            int i0 = face[0];
            int i1 = face[1];
            int i2 = face[2];
            buffer.vertex(matrix, vertices[i0][0], vertices[i0][1], vertices[i0][2])
                    .color(rL, gL, bL, aDark);
            buffer.vertex(matrix, vertices[i1][0], vertices[i1][1], vertices[i1][2])
                    .color(rL, gL, bL, aDark);
            buffer.vertex(matrix, vertices[i2][0], vertices[i2][1], vertices[i2][2])
                    .color(rL, gL, bL, a);
            buffer.vertex(matrix, vertices[i0][0], vertices[i0][1], vertices[i0][2])
                    .color(rL, gL, bL, a);
            buffer.vertex(matrix, vertices[i2][0], vertices[i2][1], vertices[i2][2])
                    .color(rL, gL, bL, a);
            buffer.vertex(matrix, vertices[i1][0], vertices[i1][1], vertices[i1][2])
                    .color(rLDark, gLDark, bLDark, aDark);
        }

        matrices.pop();
    }

    private void renderRing2(
            MatrixStack matrices, Immediate immediate, LivingEntity target, float tickDelta) {
        if (target != null) {
            float alphaPC = (float) alpha.getValue();
            if (!(alphaPC <= 0.01F)) {
                this.hurtColorAnimation.update();
                float easedAnim = this.easeOutCubic(alphaPC);
                Vec3d targetPos = target.getLerpedPos(tickDelta);
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Vec3d renderPos = targetPos.subtract(cameraPos);
                float entityWidth = target.getWidth() * 0.9F;
                float entityHeight = target.getHeight();
                int hurtTicks = target.hurtTime;
                float hurtPC = (float) Math.sin(hurtTicks * (Math.PI / 20));
                this.hurtColorAnimation.run(hurtPC, 0.4F, Easings.QUART_OUT);
                float hurtBlend = this.hurtColorAnimation.get();
                int baseColor =
                        this.blendWithHurt(
                                ColorUtil.fade(), ColorUtil.getColor(255, 0, 0, 255), hurtBlend);
                int headColor = ColorUtil.multAlpha(baseColor, easedAnim * 0.4F);
                double duration = 1800.0;
                double elapsed = System.currentTimeMillis() % duration;
                double t = elapsed / duration;
                double progress = 0.5 + 0.5 * Math.sin(t * 2.0 * Math.PI - (Math.PI / 2));
                double eased = entityHeight / 1.25F * 0.3 * Math.cos(t * 2.0 * Math.PI);
                float headY = (float) (entityHeight * progress);
                float tailDeltaY = (float) eased;

                for (int i = 0; i < 26; i++) {
                    this.ring2TailYOffsetFactors[i] = tailDeltaY * RING2_TAIL_PROGRESS[i];
                    this.ring2TailColors[i] =
                            ColorUtil.multAlpha(baseColor, easedAnim * RING2_TAIL_ALPHA[i]);
                }

                Vector3f rightAxis = new Vector3f(1.0F, 0.0F, 0.0F);
                Vector3f upAxis = new Vector3f(0.0F, 1.0F, 0.0F);
                mc.gameRenderer.getCamera().getRotation().transform(rightAxis);
                mc.gameRenderer.getCamera().getRotation().transform(upAxis);
                matrices.push();
                matrices.translate(renderPos.x, renderPos.y, renderPos.z);
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                VertexConsumer buffer = immediate.getBuffer(RING2_GLOW_LAYER);

                for (int i = 0; i < 138; i++) {
                    float localCenterX = RING2_COS[i] * entityWidth;
                    float localCenterZ = RING2_SIN[i] * entityWidth;
                    this.appendBillboardGlowQuad(
                            buffer,
                            matrix,
                            localCenterX,
                            headY,
                            localCenterZ,
                            0.25F,
                            rightAxis,
                            upAxis,
                            headColor);

                    for (int t2 = 0; t2 < 26; t2++) {
                        this.appendBillboardGlowQuad(
                                buffer,
                                matrix,
                                localCenterX,
                                headY + this.ring2TailYOffsetFactors[t2],
                                localCenterZ,
                                0.25F * RING2_TAIL_SIZE[t2],
                                rightAxis,
                                upAxis,
                                this.ring2TailColors[t2]);
                    }
                }

                matrices.pop();
            }
        }
    }

    private void renderTorusRing(EventRender3D event, LivingEntity target) {
        if (target != null) {
            float alphaPC = (float) alpha.getValue();
            if (!(alphaPC <= 0.01F)) {
                float tickDelta = event.getTickDelta();
                Vec3d targetPos = target.getLerpedPos(tickDelta);
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                Vec3d renderPos = targetPos.subtract(cameraPos);
                float entityWidth = target.getWidth() * 0.9F;
                float entityHeight = target.getHeight();
                double duration = 1800.0;
                double t = System.currentTimeMillis() % duration / duration;
                float pulse = 1.0F + (float) Math.sin(t * 2.0 * Math.PI) * 0.15F;
                float ringY =
                        (float)
                                (entityHeight
                                        * (0.5
                                                + 0.5
                                                        * Math.sin(
                                                                t * 2.0 * Math.PI
                                                                        - (Math.PI / 2))));
                float outerRad = entityWidth * torusSize.get().floatValue() * pulse;
                float innerRad = entityWidth * torusWidth.get().floatValue() * pulse;
                MatrixStack matrices = event.getMatrixStack();
                matrices.push();
                matrices.translate(renderPos.x, renderPos.y + ringY, renderPos.z);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
                Matrix4f mv = new Matrix4f(matrices.peek().getPositionMatrix());
                matrices.pop();
                boolean useDepth = torusDepth.get();
                TorusReflectionRenderer renderer = TorusReflectionRenderer.getInstance();
                if (renderer.begin(
                        useDepth,
                        event.getProjectionMatrix(),
                        cameraPos.x,
                        cameraPos.y,
                        cameraPos.z,
                        0.5F,
                        alphaPC)) {
                    try {
                        renderer.renderTorus(mv, outerRad, innerRad);
                    } finally {
                        renderer.end();
                    }
                }

                if (torusGlow.get().floatValue() > 0.01F) {
                    this.renderTorusGlow(
                            event, target, renderPos, outerRad, innerRad, ringY, alphaPC);
                }
            }
        }
    }

    private void renderTorusGlow(
            EventRender3D event,
            LivingEntity target,
            Vec3d renderPos,
            float outerRad,
            float innerRad,
            float ringY,
            float alphaPC) {
        this.hurtColorAnimation.update();
        int hurtTicks = target.hurtTime;
        float hurtPC = (float) Math.sin(hurtTicks * (Math.PI / 20));
        this.hurtColorAnimation.run(hurtPC, 0.4F, Easings.QUART_OUT);
        float hurtBlend = this.hurtColorAnimation.get();
        int baseColor =
                this.blendWithHurt(ColorUtil.fade(), ColorUtil.getColor(255, 0, 0, 255), hurtBlend);
        int cr = ColorUtil.red(baseColor);
        int cg = ColorUtil.green(baseColor);
        int cb = ColorUtil.blue(baseColor);
        float glow = torusGlow.get().floatValue();
        int glowAlpha =
                MathHelper.clamp((int) (alphaPC * alphaPC * 130.0F * Math.min(glow, 1.5F)), 0, 255);
        if (glowAlpha > 0) {
            int glowColor = ColorUtil.getColor(cr, cg, cb, glowAlpha);
            float glowSize = innerRad * 2.0F * glow + 0.03F;
            int points = 64;
            Vector3f rightAxis = new Vector3f(1.0F, 0.0F, 0.0F);
            Vector3f upAxis = new Vector3f(0.0F, 1.0F, 0.0F);
            mc.gameRenderer.getCamera().getRotation().transform(rightAxis);
            mc.gameRenderer.getCamera().getRotation().transform(upAxis);
            MatrixStack matrices = event.getMatrixStack();
            matrices.push();
            matrices.translate(renderPos.x, renderPos.y + ringY, renderPos.z);
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            matrices.pop();
            BufferAllocator allocator = this.targetEspAllocator2;
            if (allocator == null) {
                allocator = new BufferAllocator(131072);
                this.targetEspAllocator2 = allocator;
            }

            Immediate immediate = VertexConsumerProvider.immediate(allocator);
            VertexConsumer buffer = immediate.getBuffer(RING2_GLOW_LAYER);

            for (int i = 0; i < points; i++) {
                double ang = (Math.PI * 2) * i / points;
                float lx = (float) (Math.cos(ang) * outerRad);
                float lz = (float) (Math.sin(ang) * outerRad);
                this.appendBillboardGlowQuad(
                        buffer, matrix, lx, 0.0F, lz, glowSize, rightAxis, upAxis, glowColor);
            }

            immediate.draw();
        }
    }

    private void buildTorusRing(
            VertexConsumer buffer,
            Matrix4f m,
            float outerRad,
            float innerRad,
            int sliceCount,
            int loopCount,
            int r,
            int g,
            int b,
            int alpha) {
        if (!(innerRad <= 1.0E-4F) && !(outerRad <= 1.0E-4F) && alpha > 0) {
            for (int i = 0; i < sliceCount; i++) {
                double theta = (Math.PI * 2) * i / sliceCount;
                double nextTheta = (Math.PI * 2) * (i + 1) / sliceCount;
                double cosT = Math.cos(theta);
                double sinT = Math.sin(theta);
                double cosNT = Math.cos(nextTheta);
                double sinNT = Math.sin(nextTheta);

                for (int j = 0; j < loopCount; j++) {
                    double phi = (Math.PI * 2) * j / loopCount;
                    double nextPhi = (Math.PI * 2) * (j + 1) / loopCount;
                    double cosP = Math.cos(phi);
                    double sinP = Math.sin(phi);
                    double cosNP = Math.cos(nextPhi);
                    double sinNP = Math.sin(nextPhi);
                    float x1 = (float) ((outerRad + innerRad * cosT) * cosP);
                    float z1 = (float) ((outerRad + innerRad * cosT) * sinP);
                    float y1 = (float) (innerRad * sinT);
                    float x2 = (float) ((outerRad + innerRad * cosNT) * cosP);
                    float z2 = (float) ((outerRad + innerRad * cosNT) * sinP);
                    float y2 = (float) (innerRad * sinNT);
                    float x3 = (float) ((outerRad + innerRad * cosNT) * cosNP);
                    float z3 = (float) ((outerRad + innerRad * cosNT) * sinNP);
                    float y3 = (float) (innerRad * sinNT);
                    float x4 = (float) ((outerRad + innerRad * cosT) * cosNP);
                    float z4 = (float) ((outerRad + innerRad * cosT) * sinNP);
                    float y4 = (float) (innerRad * sinT);
                    buffer.vertex(m, x1, y1, z1).color(r, g, b, alpha);
                    buffer.vertex(m, x2, y2, z2).color(r, g, b, alpha);
                    buffer.vertex(m, x3, y3, z3).color(r, g, b, alpha);
                    buffer.vertex(m, x4, y4, z4).color(r, g, b, alpha);
                }
            }
        }
    }

    private void appendBillboardGlowQuad(
            VertexConsumer buffer,
            Matrix4f matrix,
            float centerX,
            float centerY,
            float centerZ,
            float size,
            Vector3f rightAxis,
            Vector3f upAxis,
            int color) {
        if (!(size <= 0.0F) && (color >> 24 & 0xFF) != 0) {
            float half = size * 0.5F;
            float rx = rightAxis.x * half;
            float ry = rightAxis.y * half;
            float rz = rightAxis.z * half;
            float ux = upAxis.x * half;
            float uy = upAxis.y * half;
            float uz = upAxis.z * half;
            buffer.vertex(matrix, centerX - rx + ux, centerY - ry + uy, centerZ - rz + uz)
                    .texture(0.0F, 1.0F)
                    .color(color)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(matrix, centerX + rx + ux, centerY + ry + uy, centerZ + rz + uz)
                    .texture(1.0F, 1.0F)
                    .color(color)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(matrix, centerX + rx - ux, centerY + ry - uy, centerZ + rz - uz)
                    .texture(1.0F, 0.0F)
                    .color(color)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(matrix, centerX - rx - ux, centerY - ry - uy, centerZ - rz - uz)
                    .texture(0.0F, 0.0F)
                    .color(color)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(15728880)
                    .normal(0.0F, 0.0F, 1.0F);
        }
    }

    private float easeOutCubic(float x) {
        return (float) (1.0 - Math.pow(1.0F - x, 3.0));
    }

    private double absSinAnimation(double step) {
        return Math.abs(Math.sin(step)) * 0.8 + 0.1;
    }

    private int blendWithHurt(int baseColor, int hurtColor, float hurtBlend) {
        if (!AttackAura.hurtColor.get()) {
            return baseColor;
        } else {
            return hurtBlend <= 0.0F
                    ? baseColor
                    : ColorUtil.overCol(baseColor, hurtColor, hurtBlend);
        }
    }

    private float animateTo(float current, float target, float delta) {
        if (current < target) {
            current = Math.min(current + delta, target);
        } else if (current > target) {
            current = Math.max(current - delta, target);
        }

        return current;
    }

    private float getDistanceScale(Vec3d cameraPos, double worldX, double worldY, double worldZ) {
        double dx = worldX - cameraPos.x;
        double dy = worldY - cameraPos.y;
        double dz = worldZ - cameraPos.z;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return !Double.isFinite(distance)
                ? 0.1F
                : (float) MathHelper.clamp(distance * 0.007, 0.1, 0.35);
    }

    private int getESPColor() {
        int color = ColorUtil.fade();
        if ((color >> 24 & 0xFF) == 0) {
            color |= -16777216;
        }

        return color;
    }

    private int getFlowColor(int index) {
        int c1 = ColorUtil.fade();
        int c2 = ColorUtil.multDark(c1, 0.45F);
        int rgb = ColorUtil.fadeBetween(12.0F, index, c1, c2);
        return 0xFF000000 | rgb & 16777215;
    }

    public static float getHurtPC(LivingEntity target) {
        if (AttackAura.hurtColor.get() && target != null && target.hurtTime > 0) {
            float hurtPC = (float) Math.sin(target.hurtTime * (float) (Math.PI / 10));
            return MathHelper.clamp(hurtPC, 0.0F, 1.0F);
        } else {
            return 0.0F;
        }
    }

    public static int getESPColor(int index, float alphaVal, LivingEntity target) {
        return AttackAura.getESPColor(index, alphaVal, target);
    }

    private void drawBillboard(
            VertexConsumer buffer,
            MatrixStack matrices,
            Vec3d cameraPos,
            double worldX,
            double worldY,
            double worldZ,
            float baseScreenSize,
            int color,
            float rotation) {
        float distScale = this.getDistanceScale(cameraPos, worldX, worldY, worldZ);
        float half = baseScreenSize * distScale * 0.5F;
        this.drawBillboardInternal(
                buffer, matrices, cameraPos, worldX, worldY, worldZ, half, color, rotation);
    }

    private void drawBillboardInternal(
            VertexConsumer buffer,
            MatrixStack matrices,
            Vec3d cameraPos,
            double worldX,
            double worldY,
            double worldZ,
            float half,
            int color,
            float rotation) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;
        if (a > 0 && Float.isFinite(half) && !(half <= 0.0F) && !(half > 5.0F)) {
            matrices.push();
            matrices.translate(worldX - cameraPos.x, worldY - cameraPos.y, worldZ - cameraPos.z);
            matrices.multiply(
                    RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
            matrices.multiply(
                    RotationAxis.POSITIVE_X.rotationDegrees(
                            mc.gameRenderer.getCamera().getPitch()));
            if (rotation != 0.0F) {
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation));
            }

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            texVertex(buffer, matrix, -half, -half, 0.0F, 0.0F, 1.0F, r, g, b, a);
            texVertex(buffer, matrix, -half, half, 0.0F, 0.0F, 0.0F, r, g, b, a);
            texVertex(buffer, matrix, half, half, 0.0F, 1.0F, 0.0F, r, g, b, a);
            texVertex(buffer, matrix, half, -half, 0.0F, 1.0F, 1.0F, r, g, b, a);
            matrices.pop();
        }
    }

    private static void texVertex(
            VertexConsumer buffer,
            Matrix4f matrix,
            float x,
            float y,
            float z,
            float u,
            float v,
            int r,
            int g,
            int b,
            int a) {
        buffer.vertex(matrix, x, y, z)
                .color(r, g, b, a)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
    }

    private void renderMarker3D(
            EventRender3D event, Immediate immediate, LivingEntity target, boolean hasTarget) {
        this.markerImmediate = immediate;
        if (this.lastTargetPos != null && !(this.appearValue <= 0.001F)) {
            if (this.lastTarget != null
                    && (!this.lastTarget.isAlive() || this.lastTarget.isRemoved())) {
                this.appearValue = Math.max(0.0F, this.appearValue - 0.08F);
                if (this.appearValue <= 0.001F) {
                    return;
                }
            }

            Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
            double worldX = this.lastTargetPos.x;
            double worldY = this.lastTargetPos.y + (this.lastTargetHeight + 0.4F) * 0.5F;
            double worldZ = this.lastTargetPos.z;
            double distSq = cam.squaredDistanceTo(worldX, worldY, worldZ);
            if (!(distSq > 10000.0)) {
                float baseSize = (float) imageSize.get().doubleValue() * 12.0F;
                float renderSize = baseSize * this.scaleValue;
                renderSize = Math.min(renderSize, 30.0F);
                long now = System.currentTimeMillis();
                float dt = Math.max(0.001F, (float) (now - this.lastRotateUpdate) / 1000.0F);
                dt = Math.min(dt, 0.1F);
                this.lastRotateUpdate = now;
                float cycleDuration =
                        Math.max(0.35F, 2.2F / (float) rotateSpeed.get().doubleValue());

                for (this.rotProgress += dt / cycleDuration;
                        this.rotProgress >= 1.0F;
                        this.rotTo = this.rotTo > 0.0F ? -280.0F : 280.0F) {
                    this.rotProgress--;
                    this.rotFrom = this.rotTo;
                }

                float accel = (float) Easings.SINE_BOTH.ease(this.rotProgress);
                float rotation = MathHelper.lerp(accel, this.rotFrom, this.rotTo);
                float hurtPC = getHurtPC(this.lastTarget);
                int baseColor = ColorUtil.multAlpha(this.getESPColor(), this.appearValue);
                int redColor =
                        ColorUtil.multAlpha(ColorUtil.getColor(255, 3, 3, 255), this.appearValue);
                int color = ColorUtil.overCol(baseColor, redColor, hurtPC);
                boolean image4 = typeImage.is("Картинка 4");
                if (image4) {
                    color =
                            ColorUtil.overCol(
                                    color, ColorUtil.multAlpha(-1, this.appearValue), 0.2F);
                }

                if (image4) {
                    int glowColor =
                            ColorUtil.overCol(
                                    ColorUtil.multAlpha(this.getESPColor(), this.appearValue),
                                    ColorUtil.multAlpha(-1, this.appearValue),
                                    0.2F);
                    VertexConsumer glowBuf = this.markerBuffer(GLOW_NO_DEPTH_LAYER);
                    this.drawBillboard(
                            glowBuf,
                            event.getMatrixStack(),
                            cam,
                            worldX,
                            worldY,
                            worldZ,
                            renderSize * 1.25F,
                            ColorUtil.multAlpha(glowColor, 0.2F),
                            rotation);
                }

                VertexConsumer imgBuf = this.markerBuffer(this.imageLayer());
                this.drawBillboard(
                        imgBuf,
                        event.getMatrixStack(),
                        cam,
                        worldX,
                        worldY,
                        worldZ,
                        renderSize,
                        color,
                        rotation);
                this.hitBubbleLastMarkerPos = new Vec3d(worldX, worldY, worldZ);
            }
        }
    }

    private VertexConsumer markerBuffer(RenderLayer layer) {
        return this.markerImmediate.getBuffer(layer);
    }

    private boolean isHitBubbleActive() {
        return hitBubbleEffect.get() && typeTargetEsp.is("Картинка");
    }

    private HitBubbleEffect.ColorMode hitBubbleColorMode() {
        return hitBubbleColor.is("Радужный")
                ? HitBubbleEffect.ColorMode.RAINBOW
                : HitBubbleEffect.ColorMode.CLIENT;
    }

    private int hitBubbleVoronoiPoints() {
        if (hitBubbleVoronoiPriority.is("Производительность")) {
            return 4;
        } else if (hitBubbleVoronoiPriority.is("Сбалансированное")) {
            return 16;
        } else if (hitBubbleVoronoiPriority.is("Множество")) {
            return 45;
        } else {
            return hitBubbleVoronoiPriority.is("Ультра") ? 170 : 16;
        }
    }

    private void tickHitBubbleEffect(boolean hasTarget) {
        if (!this.isHitBubbleActive()) {
            this.hitBubbleShatter.clear();
            this.hitBubbleShatterEmitted = false;
        } else if (hasTarget) {
            this.hitBubbleShatterEmitted = false;
        } else if (!this.hitBubbleShatterEmitted
                && this.hitBubbleLastMarkerPos != null
                && mc.gameRenderer != null
                && mc.gameRenderer.getCamera() != null) {
            float yaw = mc.gameRenderer.getCamera().getYaw();
            float pitch = mc.gameRenderer.getCamera().getPitch();
            this.hitBubbleShatter.spawn(this.hitBubbleLastMarkerPos, yaw, pitch, 1200.0F);
            this.hitBubbleShatterEmitted = true;
        }
    }

    private void renderHitBubbleShatter(EventRender3D event) {
        if (this.isHitBubbleActive()
                && !this.hitBubbleShatter.isEmpty()
                && mc.gameRenderer != null
                && mc.gameRenderer.getCamera() != null) {
            Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
            int themeColor = this.getESPColor();
            int themeColor2 = ColorUtil.fade(90);
            if (this.targetEspAllocQuad == null) {
                this.targetEspAllocQuad = new BufferAllocator(1048576);
            }

            if (this.targetEspAllocFill == null) {
                this.targetEspAllocFill = new BufferAllocator(1048576);
            }

            Immediate imQuad = VertexConsumerProvider.immediate(this.targetEspAllocQuad);
            Immediate imFill = VertexConsumerProvider.immediate(this.targetEspAllocFill);
            VertexConsumer quad = imQuad.getBuffer(this.bubbleQuadLayer());
            VertexConsumer fill = imFill.getBuffer(this.bubbleFillLayer());
            this.hitBubbleShatter.render(
                    event.getMatrixStack(),
                    cam,
                    quad,
                    fill,
                    null,
                    1.0F,
                    this.hitBubbleColorMode(),
                    themeColor,
                    themeColor2,
                    hitBubbleVoronoi.get(),
                    this.hitBubbleVoronoiPoints());
            imFill.draw();
            imQuad.draw();
        }
    }

    private void drawChainsV2(EventRender3D event, Immediate immediate, LivingEntity target) {
        if (target != null && !(this.appearValue <= 0.01F)) {
            float delta = event.getTickDelta();
            Vec3d camPos = mc.gameRenderer.getCamera().getCameraPos();
            double tX = MathHelper.lerp(delta, target.lastRenderX, target.getX()) - camPos.x;
            double tY = MathHelper.lerp(delta, target.lastRenderY, target.getY()) - camPos.y;
            double tZ = MathHelper.lerp(delta, target.lastRenderZ, target.getZ()) - camPos.z;
            float hurtFactor = getHurtPC(target);
            float animationTime = target.age + delta;
            float baseRadius = Math.max(0.2F, target.getWidth() * 0.9F * 1.3F);
            float bandHeight = Math.max(0.35F, target.getHeight() * 0.45F * 1.3F);
            float secondaryBandHeight = bandHeight * 0.8F;
            float roll = MathHelper.sin(animationTime * 0.22F) * 18.0F;
            float pitch = MathHelper.cos(animationTime * 0.18F) * 18.0F;
            float spin = animationTime * 5.0F;
            int red = ColorUtil.getColor(255, 0, 0, 255);
            int startColor = ColorUtil.overCol(this.getESPColor(), red, hurtFactor * 0.95F);
            int endColor = ColorUtil.overCol(ColorUtil.fade(90), red, hurtFactor * 0.95F);
            VertexConsumer buffer = immediate.getBuffer(CHAIN_LAYER);
            MatrixStack matrices = event.getMatrixStack();
            matrices.push();
            matrices.translate(tX, tY + target.getHeight() * 0.52, tZ);
            this.renderChainBandV2(
                    buffer,
                    matrices,
                    baseRadius * 0.9F,
                    bandHeight,
                    roll,
                    pitch,
                    spin,
                    this.appearValue,
                    startColor,
                    endColor,
                    0.0F);
            this.renderChainBandV2(
                    buffer,
                    matrices,
                    baseRadius * 0.98F,
                    secondaryBandHeight,
                    -roll,
                    -pitch,
                    -spin * 0.92F,
                    this.appearValue * 0.92F,
                    endColor,
                    startColor,
                    0.38F);
            matrices.pop();
        }
    }

    private void renderChainBandV2(
            VertexConsumer buffer,
            MatrixStack matrices,
            float radius,
            float bandHeight,
            float roll,
            float pitch,
            float spin,
            float alpha,
            int startColor,
            int endColor,
            float uvOffset) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(roll));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float bottomY = -bandHeight * 0.5F;
        float topY = bandHeight * 0.5F;
        int segments = 64;
        float uvRepeats = 4.0F;

        for (int i = 0; i < segments; i++) {
            float progress0 = (float) i / segments;
            float progress1 = (float) (i + 1) / segments;
            float angle0 = progress0 * 360.0F + spin;
            float angle1 = progress1 * 360.0F + spin;
            float rad0 = (float) Math.toRadians(angle0);
            float rad1 = (float) Math.toRadians(angle1);
            float x0 = MathHelper.sin(rad0) * radius;
            float z0 = MathHelper.cos(rad0) * radius;
            float x1 = MathHelper.sin(rad1) * radius;
            float z1 = MathHelper.cos(rad1) * radius;
            float wobble0 =
                    MathHelper.sin(progress0 * (float) (Math.PI * 2) + spin * 0.05F) * 0.06F;
            float wobble1 =
                    MathHelper.sin(progress1 * (float) (Math.PI * 2) + spin * 0.05F) * 0.06F;
            int color0 =
                    ColorUtil.multAlpha(
                            ColorUtil.interpolate(startColor, endColor, progress0), alpha);
            int color1 =
                    ColorUtil.multAlpha(
                            ColorUtil.interpolate(startColor, endColor, progress1), alpha);
            float u0 = progress0 * uvRepeats + uvOffset;
            float u1 = progress1 * uvRepeats + uvOffset;
            int r0 = color0 >> 16 & 0xFF;
            int g0 = color0 >> 8 & 0xFF;
            int b0 = color0 & 0xFF;
            int a0 = color0 >> 24 & 0xFF;
            int r1 = color1 >> 16 & 0xFF;
            int g1 = color1 >> 8 & 0xFF;
            int b1 = color1 & 0xFF;
            int a1 = color1 >> 24 & 0xFF;
            texVertex(buffer, matrix, x0, bottomY + wobble0, z0, u0, 0.0F, r0, g0, b0, a0);
            texVertex(buffer, matrix, x1, bottomY + wobble1, z1, u1, 0.0F, r1, g1, b1, a1);
            texVertex(buffer, matrix, x1, topY + wobble1, z1, u1, 1.0F, r1, g1, b1, a1);
            texVertex(buffer, matrix, x0, topY + wobble0, z0, u0, 1.0F, r0, g0, b0, a0);
        }

        matrices.pop();
    }

    private void drawGhostOrbits3D(EventRender3D event, Immediate immediate, LivingEntity target) {
        if (target != null && !(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
            if (this.orbitLastTarget != target) {
                for (int i = 0; i < 3; i++) {
                    this.orbitPositions[i] = null;
                    this.orbitMotions[i] = Vec3d.ZERO;
                    this.orbitTrails[i].clear();
                }

                this.orbitLastTarget = target;
            }

            MatrixStack matrices = event.getMatrixStack();
            Vec3d camPos = mc.gameRenderer.getCamera().getCameraPos();
            float partialTicks = event.getTickDelta();
            double tx = MathHelper.lerp(partialTicks, target.lastRenderX, target.getX());
            double ty = MathHelper.lerp(partialTicks, target.lastRenderY, target.getY());
            double tz = MathHelper.lerp(partialTicks, target.lastRenderZ, target.getZ());
            Vec3d targetCenter = new Vec3d(tx, ty + target.getHeight() / 2.0, tz);
            long now = System.currentTimeMillis();
            if (this.orbitLastTime == 0L) {
                this.orbitLastTime = now;
            }

            float dtMs = (float) (now - this.orbitLastTime);
            this.orbitLastTime = now;
            float fpsFactor = 500.0F / Math.max(mc.getCurrentFps(), 10);
            this.orbitMovingAngle += 20.0F * dtMs / 16.667F * 0.27272728F;
            boolean isHurt = target.hurtTime > 7;
            float shrinkTarget = isHurt ? 1.0F : 0.0F;
            this.orbitShrinkValue = this.animateTo(this.orbitShrinkValue, shrinkTarget, 0.06F);
            VertexConsumer buffer = immediate.getBuffer(ESP_BLOOM_NO_DEPTH_LAYER);
            int baseColor = this.getESPColor();
            float hurtPC = getHurtPC(target);
            int hurtRed = ColorUtil.getColor(255, 3, 3, 255);

            for (int i = 0; i < 3; i++) {
                float angleOffset = i * 360.0F / 3.0F;
                float currentAngle = this.orbitMovingAngle + angleOffset;
                double radian = Math.toRadians(currentAngle);
                float orbitRadius = 0.4F - this.orbitShrinkValue * 0.4F;
                float ox = (float) Math.sin(radian) * orbitRadius;
                float oz = (float) Math.cos(radian) * orbitRadius;
                double oy = 0.3 * Math.sin(Math.toRadians(this.orbitMovingAngle / (i + 1.0F)));
                Vec3d targetGhostPos = targetCenter.add(ox, oy, oz);
                if (this.orbitPositions[i] == null
                        || this.orbitPositions[i].distanceTo(targetGhostPos) > 10.0) {
                    this.orbitPositions[i] = targetGhostPos;
                    this.orbitMotions[i] = Vec3d.ZERO;
                }

                float mul = 0.1F * fpsFactor;
                Vec3d diff = targetGhostPos.subtract(this.orbitPositions[i]);
                this.orbitMotions[i] = diff.multiply(mul, mul, mul);
                this.orbitPositions[i] = this.orbitPositions[i].add(this.orbitMotions[i]);
                List<Vec3d> trail = this.orbitTrails[i];
                if (trail.isEmpty() || trail.get(0).distanceTo(this.orbitPositions[i]) > 0.01) {
                    trail.add(0, this.orbitPositions[i]);

                    while (trail.size() > 40) {
                        trail.remove(trail.size() - 1);
                    }
                }

                int trailSize = trail.size();

                for (int j = 0; j < trailSize; j++) {
                    Vec3d p = trail.get(j);
                    float offset = 1.0F - j / 40.0F;
                    float opacity = (float) Math.pow(offset, 1.8) * this.appearValue * 0.7F;
                    int color = ColorUtil.replAlpha(baseColor, (int) (opacity * 255.0F));
                    color =
                            ColorUtil.overCol(
                                    color,
                                    ColorUtil.replAlpha(hurtRed, (int) (opacity * 255.0F)),
                                    hurtPC);
                    int r = color >> 16 & 0xFF;
                    int g = color >> 8 & 0xFF;
                    int b = color & 0xFF;
                    int a = color >> 24 & 0xFF;
                    float scale = ORBIT_SCALE_CACHE[Math.min((int) (offset * 100.0F), 100)] * 0.8F;
                    matrices.push();
                    matrices.translate(p.x - camPos.x, p.y - camPos.y, p.z - camPos.z);
                    matrices.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(
                                    -mc.gameRenderer.getCamera().getYaw()));
                    matrices.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    mc.gameRenderer.getCamera().getPitch()));
                    Matrix4f matrix = matrices.peek().getPositionMatrix();
                    texVertex(buffer, matrix, -scale, scale, 0.0F, 0.0F, 1.0F, r, g, b, a);
                    texVertex(buffer, matrix, scale, scale, 0.0F, 1.0F, 1.0F, r, g, b, a);
                    texVertex(buffer, matrix, scale, -scale, 0.0F, 1.0F, 0.0F, r, g, b, a);
                    texVertex(buffer, matrix, -scale, -scale, 0.0F, 0.0F, 0.0F, r, g, b, a);
                    matrices.pop();
                }

                if (!trail.isEmpty()) {
                    Vec3d head = trail.get(0);
                    float headScale = 0.35F * this.appearValue;
                    int headBase =
                            ColorUtil.replAlpha(baseColor, (int) (120.0F * this.appearValue));
                    int headColor =
                            ColorUtil.overCol(
                                    headBase,
                                    ColorUtil.replAlpha(hurtRed, (int) (120.0F * this.appearValue)),
                                    hurtPC);
                    int r = headColor >> 16 & 0xFF;
                    int g = headColor >> 8 & 0xFF;
                    int b = headColor & 0xFF;
                    int a = headColor >> 24 & 0xFF;
                    matrices.push();
                    matrices.translate(head.x - camPos.x, head.y - camPos.y, head.z - camPos.z);
                    matrices.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(
                                    -mc.gameRenderer.getCamera().getYaw()));
                    matrices.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    mc.gameRenderer.getCamera().getPitch()));
                    Matrix4f matrix = matrices.peek().getPositionMatrix();
                    texVertex(buffer, matrix, -headScale, headScale, 0.0F, 0.0F, 1.0F, r, g, b, a);
                    texVertex(buffer, matrix, headScale, headScale, 0.0F, 1.0F, 1.0F, r, g, b, a);
                    texVertex(buffer, matrix, headScale, -headScale, 0.0F, 1.0F, 0.0F, r, g, b, a);
                    texVertex(buffer, matrix, -headScale, -headScale, 0.0F, 0.0F, 0.0F, r, g, b, a);
                    matrices.pop();
                }
            }
        }
    }

    private void addBMWGhosts(LivingEntity entity, int cornersCount, int maxTime, int colorBase) {
        float xzRange = 0.7F;
        float yRange = entity.getHeight();
        int delayXZ = (int) bmwStrengthXZ.get().doubleValue();
        int delayY = (int) bmwStrengthY.get().doubleValue();
        long time = System.currentTimeMillis();
        float rotateProgress = (float) (time % delayXZ) / delayXZ;
        float xzRotate = rotateProgress * 360.0F;
        float yProgress = (float) (time % delayY) / delayY;
        float yLrpPC = 0.5F - 0.5F * MathHelper.cos(yProgress * (float) (Math.PI * 2));

        for (int corner = 0; corner < cornersCount; corner++) {
            float cornersPC = (float) corner / cornersCount;
            double yawRad = Math.toRadians(MathHelper.wrapDegrees(cornersPC * 360.0F + xzRotate));
            float offsetX = -((float) Math.sin(yawRad)) * xzRange;
            float offsetY = yRange * yLrpPC;
            float offsetZ = (float) Math.cos(yawRad) * xzRange;
            this.bmwPoints.add(
                    new TargetESP.GlowPoint(offsetX, offsetY, offsetZ, maxTime, colorBase));
        }
    }

    private void drawBMW3D(EventRender3D event, Immediate immediate) {
        if (!this.bmwPoints.isEmpty() && !(this.appearValue <= 0.001F)) {
            LivingEntity renderTarget =
                    this.lastTarget != null ? this.lastTarget : this.lastHandledTarget;
            if (renderTarget != null || this.lastTargetPos != null) {
                float partialTicks = event.getTickDelta();
                Vec3d basePos;
                if (renderTarget != null && renderTarget.isAlive()) {
                    basePos =
                            new Vec3d(
                                    MathHelper.lerp(
                                            partialTicks,
                                            renderTarget.lastRenderX,
                                            renderTarget.getX()),
                                    MathHelper.lerp(
                                            partialTicks,
                                            renderTarget.lastRenderY,
                                            renderTarget.getY()),
                                    MathHelper.lerp(
                                            partialTicks,
                                            renderTarget.lastRenderZ,
                                            renderTarget.getZ()));
                } else {
                    basePos = this.lastTargetPos;
                }

                if (basePos != null) {
                    Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
                    float hurtPC = getHurtPC(renderTarget);
                    float fixedScreenSize = 6.0F;
                    VertexConsumer buffer = immediate.getBuffer(ESP_BLOOM_NO_DEPTH_LAYER);
                    MatrixStack matrices = event.getMatrixStack();
                    int hurtRed = ColorUtil.getColor(255, 3, 3, 255);

                    for (TargetESP.GlowPoint point : this.bmwPoints) {
                        float timePC = point.getTimeProgress();
                        float trailFactor = 1.0F - timePC * 0.6F;
                        double worldX = basePos.x + point.x;
                        double worldY = basePos.y + point.y;
                        double worldZ = basePos.z + point.z;
                        float sz = fixedScreenSize * trailFactor;
                        int alphaI = (int) (255.0F * this.appearValue * trailFactor * 0.8F);
                        alphaI = Math.max(0, Math.min(255, alphaI));
                        int col = ColorUtil.replAlpha(point.baseColor, alphaI);
                        int redC = ColorUtil.replAlpha(hurtRed, alphaI);
                        int finalColor = ColorUtil.overCol(col, redC, hurtPC);
                        this.drawBillboard(
                                buffer,
                                matrices,
                                cam,
                                worldX,
                                worldY,
                                worldZ,
                                sz,
                                finalColor,
                                0.0F);
                    }
                }
            }
        }
    }

    private void drawCompass3D(EventRender3D event, Immediate immediate, LivingEntity target) {
        if (target != null && !(this.appearValue <= 0.001F) && this.lastTargetPos != null) {
            MatrixStack matrices = event.getMatrixStack();
            Vec3d camPos = mc.gameRenderer.getCamera().getCameraPos();
            float partialTicks = event.getTickDelta();
            double x = MathHelper.lerp(partialTicks, target.lastRenderX, target.getX()) - camPos.x;
            double y = MathHelper.lerp(partialTicks, target.lastRenderY, target.getY()) - camPos.y;
            double z = MathHelper.lerp(partialTicks, target.lastRenderZ, target.getZ()) - camPos.z;
            float height = target.getHeight();
            double FLOOR_OFFSET = 0.15;
            short period = 1500;
            double t = System.currentTimeMillis() % period;
            boolean ascending = t > period / 2;
            float progress = (float) (t / (period / 2.0));
            if (ascending) {
                progress--;
            } else {
                progress = 1.0F - progress;
            }

            progress =
                    progress < 0.5F
                            ? 2.0F * progress * progress
                            : (float) (1.0 - Math.pow(-2.0F * progress + 2.0F, 2.0) / 2.0);
            double yOffset =
                    height
                            / 2.0F
                            * (progress > 0.5F ? 1.0F - progress : progress)
                            * (ascending ? -1 : 1);
            matrices.push();
            matrices.translate(x, y + height * progress + yOffset + 0.15, z);
            float hurtPC = getHurtPC(target);
            float hurtTime =
                    MathHelper.clamp(
                            (target.hurtTime - (target.hurtTime != 0 ? partialTicks : 0.0F))
                                    / 10.0F,
                            0.0F,
                            1.0F);
            long timeMs =
                    (long) ((float) (System.currentTimeMillis() - this.compassTimestamp4) / 2.5F);
            long nanoTime = System.nanoTime();
            float deltaTime = (float) (nanoTime - this.compassTimestamp5) / 2000000.0F;
            this.compassTimestamp5 = nanoTime;
            this.compassValue23 += hurtTime * deltaTime;
            VertexConsumer buffer = immediate.getBuffer(ESP_BLOOM_LAYER);
            int baseColor = this.getESPColor();
            int hurtRed = ColorUtil.getColor(255, 3, 3, 255);

            for (int layer = 0; layer < 4; layer++) {
                for (int i = 0; i < 15; i++) {
                    matrices.push();
                    float particleProgress = i / 14.0F;
                    float sizeP =
                            (0.5F * (1.0F - particleProgress) + 0.5F * particleProgress)
                                    * this.appearValue;
                    float angle = 0.2F * ((float) timeMs + this.compassValue23 - i * 3.5F) / 15.0F;
                    boolean firstHalf = particleProgress < 0.5F;
                    float wave =
                            firstHalf ? particleProgress * 2.0F : (1.0F - particleProgress) * 2.0F;
                    double amplitude = Math.sin(wave * Math.PI) * 2.0;
                    Random random = new Random(i * 12345L);
                    double offsetX = (random.nextDouble() - 0.5) * amplitude;
                    double offsetY = (random.nextDouble() - 0.5) * amplitude;
                    double offsetZ = (random.nextDouble() - 0.5) * amplitude;
                    double animOffsetX = offsetX * this.appearValue - offsetX;
                    double animOffsetY = offsetY * this.appearValue - offsetY;
                    double animOffsetZ = offsetZ * this.appearValue - offsetZ;
                    double radius = 0.7;
                    switch (layer) {
                        case 0:
                            matrices.translate(
                                    Math.cos(angle) * radius + animOffsetX,
                                    animOffsetY,
                                    Math.sin(angle) * radius + animOffsetZ);
                            break;
                        case 1:
                            matrices.translate(
                                    -Math.sin(angle) * radius + animOffsetX,
                                    animOffsetY,
                                    Math.cos(angle) * radius + animOffsetZ);
                            break;
                        case 2:
                            matrices.translate(
                                    -Math.cos(angle) * radius + animOffsetX,
                                    animOffsetY,
                                    -Math.sin(angle) * radius + animOffsetZ);
                            break;
                        case 3:
                            matrices.translate(
                                    Math.sin(angle) * radius + animOffsetX,
                                    animOffsetY,
                                    -Math.cos(angle) * radius + animOffsetZ);
                    }

                    float particleSize = sizeP * 0.5F;
                    int particleColor =
                            ColorUtil.replAlpha(baseColor, (int) (160.0F * this.appearValue));
                    particleColor =
                            ColorUtil.overCol(
                                    particleColor,
                                    ColorUtil.replAlpha(hurtRed, (int) (160.0F * this.appearValue)),
                                    hurtPC);
                    int r = particleColor >> 16 & 0xFF;
                    int g = particleColor >> 8 & 0xFF;
                    int b = particleColor & 0xFF;
                    int a = particleColor >> 24 & 0xFF;
                    matrices.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(
                                    -mc.gameRenderer.getCamera().getYaw()));
                    matrices.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    mc.gameRenderer.getCamera().getPitch()));
                    Matrix4f matrix = matrices.peek().getPositionMatrix();
                    texVertex(
                            buffer,
                            matrix,
                            -particleSize,
                            -particleSize,
                            0.0F,
                            1.0F,
                            1.0F,
                            r,
                            g,
                            b,
                            a);
                    texVertex(
                            buffer,
                            matrix,
                            particleSize,
                            -particleSize,
                            0.0F,
                            0.0F,
                            1.0F,
                            r,
                            g,
                            b,
                            a);
                    texVertex(
                            buffer,
                            matrix,
                            particleSize,
                            particleSize,
                            0.0F,
                            0.0F,
                            0.0F,
                            r,
                            g,
                            b,
                            a);
                    texVertex(
                            buffer,
                            matrix,
                            -particleSize,
                            particleSize,
                            0.0F,
                            1.0F,
                            0.0F,
                            r,
                            g,
                            b,
                            a);
                    matrices.pop();
                }
            }

            matrices.pop();
        }
    }

    private void drawSkull3D(EventRender3D event, Immediate immediate, LivingEntity target) {
        if (target != null && !(this.appearValue <= 0.001F)) {
            MatrixStack matrices = event.getMatrixStack();
            Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
            float camYaw = mc.gameRenderer.getCamera().getYaw();
            float camPitch = mc.gameRenderer.getCamera().getPitch();
            float partialTicks = event.getTickDelta();
            double tx = MathHelper.lerp(partialTicks, target.lastRenderX, target.getX());
            double ty =
                    MathHelper.lerp(partialTicks, target.lastRenderY, target.getY())
                            + target.getHeight() / 2.0;
            double tz = MathHelper.lerp(partialTicks, target.lastRenderZ, target.getZ());
            long now = System.currentTimeMillis();
            if (this.lastSkullTime == 0L) {
                this.lastSkullTime = now;
            }

            float dt = (float) (now - this.lastSkullTime) / 1000.0F;
            this.lastSkullTime = now;
            float hpPC =
                    target.getMaxHealth() > 0.0F
                            ? target.getHealth() / target.getMaxHealth()
                            : 1.0F;
            int state = hpPC >= 0.66F ? 0 : (hpPC >= 0.33F ? 1 : 2);
            if (this.skullCurrentState == -1) {
                this.skullCurrentState = state;
                this.skullNextState = state;
                this.skullFadeProgress = 1.0F;
            }

            if (state != this.skullCurrentState && state != this.skullNextState) {
                this.skullNextState = state;
                this.skullFadeProgress = 0.0F;
                this.skullShakeStart = now;
            }

            if (this.skullFadeProgress < 1.0F) {
                this.skullFadeProgress = Math.min(1.0F, this.skullFadeProgress + dt / 0.3F);
                if (this.skullFadeProgress >= 1.0F) {
                    this.skullCurrentState = this.skullNextState;
                }
            }

            float shakeX = 0.0F;
            float shakeY = 0.0F;
            long shakeAge = now - this.skullShakeStart;
            if (this.skullShakeStart > 0L && shakeAge < 400L) {
                float k = 1.0F - (float) shakeAge / 400.0F;
                shakeX = (float) (Math.sin(shakeAge / 22.0) * 0.1 * k);
                shakeY = (float) (Math.cos(shakeAge / 17.0) * 0.1 * k);
            }

            double rx = tx - cam.x + shakeX;
            double ry = ty - cam.y + shakeY;
            double rz = tz - cam.z;
            float scale = (1.0F - this.appearValue * 0.2F) * 0.95F;
            int theme = this.getFlowColor(0);
            float r = Math.min(1.0F, (theme >> 16 & 0xFF) / 255.0F * 1.5F);
            float g = Math.min(1.0F, (theme >> 8 & 0xFF) / 255.0F * 1.5F);
            float b = Math.min(1.0F, (theme & 0xFF) / 255.0F * 1.5F);
            if (this.skullFadeProgress < 1.0F) {
                VertexConsumer b1 = immediate.getBuffer(this.skullLayer(this.skullCurrentState));
                this.drawSkullQuad(
                        b1,
                        matrices,
                        rx,
                        ry,
                        rz,
                        scale,
                        r,
                        g,
                        b,
                        this.appearValue * (1.0F - this.skullFadeProgress),
                        camYaw,
                        camPitch);
            }

            VertexConsumer b2 = immediate.getBuffer(this.skullLayer(this.skullNextState));
            this.drawSkullQuad(
                    b2,
                    matrices,
                    rx,
                    ry,
                    rz,
                    scale,
                    r,
                    g,
                    b,
                    this.appearValue * this.skullFadeProgress,
                    camYaw,
                    camPitch);
        }
    }

    private void drawSkullQuad(
            VertexConsumer buffer,
            MatrixStack matrices,
            double x,
            double y,
            double z,
            float size,
            float r,
            float g,
            float b,
            float alpha,
            float camYaw,
            float camPitch) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camYaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camPitch));
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float half = size / 2.0F;
        int ri = (int) (r * 255.0F);
        int gi = (int) (g * 255.0F);
        int bi = (int) (b * 255.0F);
        int ai = (int) (alpha * 255.0F);
        texVertex(buffer, matrix, -half, -half, 0.0F, 0.0F, 1.0F, ri, gi, bi, ai);
        texVertex(buffer, matrix, half, -half, 0.0F, 1.0F, 1.0F, ri, gi, bi, ai);
        texVertex(buffer, matrix, half, half, 0.0F, 1.0F, 0.0F, ri, gi, bi, ai);
        texVertex(buffer, matrix, -half, half, 0.0F, 0.0F, 0.0F, ri, gi, bi, ai);
        matrices.pop();
    }

    private void renderPentagram3D(EventRender3D event, Immediate immediate, LivingEntity target) {
        if (target != null && target.isAlive()
                || this.lastTargetPos != null && !(this.appearValue <= 0.001F)) {
            float show = MathHelper.clamp(this.appearValue, 0.0F, 1.0F);
            if (!(show <= 0.001F)) {
                float partialTicks = event.getTickDelta();
                MatrixStack matrices = event.getMatrixStack();
                Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
                double x;
                double y;
                double z;
                float targetWidth;
                if (target != null && target.isAlive()) {
                    x = MathHelper.lerp(partialTicks, target.lastRenderX, target.getX());
                    y = MathHelper.lerp(partialTicks, target.lastRenderY, target.getY()) + 0.01;
                    z = MathHelper.lerp(partialTicks, target.lastRenderZ, target.getZ());
                    targetWidth = target.getWidth();
                } else {
                    x = this.lastTargetPos.x;
                    y = this.lastTargetPos.y + 0.01;
                    z = this.lastTargetPos.z;
                    targetWidth = this.lastTargetWidth;
                }

                float hurtPC = getHurtPC(target);
                float speed = Math.max(0.1F, (float) pentagramSpeed.get().doubleValue());
                float ticks = mc.player != null ? mc.player.age + partialTicks : partialTicks;
                float rotation = ticks * 18.0F * speed;
                float pulse = 1.0F + 0.06F * MathHelper.sin(ticks * 0.12F);
                float scale = (0.82F + targetWidth * 0.55F) * show * pulse;
                VertexConsumer circleBuffer = immediate.getBuffer(PENTAGRAM_CIRCLE_LAYER);
                this.renderPentagramGlow(
                        circleBuffer,
                        matrices,
                        cameraPos,
                        x,
                        y,
                        z,
                        rotation,
                        scale * 1.6F,
                        show * 1.05F,
                        hurtPC);
                this.renderPentagramTextureLayer(
                        circleBuffer,
                        matrices,
                        cameraPos,
                        x,
                        y,
                        z,
                        rotation,
                        scale * 0.8F,
                        show,
                        hurtPC);
                this.updateAndSpawnPentagramParticles(target, scale * 0.8F);
                VertexConsumer bloomBuffer = immediate.getBuffer(ESP_BLOOM_LAYER);
                this.renderPentagramParticles(
                        bloomBuffer, matrices, cameraPos, partialTicks, show, hurtPC);
            }
        }
    }

    private void updateAndSpawnPentagramParticles(LivingEntity target, float pentagramRadius) {
        long now = System.currentTimeMillis();
        if (this.lastPentagramParticleTime == 0L) {
            this.lastPentagramParticleTime = now;
        }

        float dtMs = Math.min((float) (now - this.lastPentagramParticleTime), 50.0F);
        this.lastPentagramParticleTime = now;
        float maxHeight = target != null ? target.getHeight() * 2.2F : 3.5F;
        this.pentagramParticles.removeIf(
                p -> {
                    p.update(dtMs, now, target, maxHeight);
                    if (p.shouldRemove(now)) {
                        this.pentagramPool.offerFirst(p);
                        return true;
                    } else {
                        return false;
                    }
                });
        if (target != null
                && target.isAlive()
                && this.appearValue > 0.1F
                && this.pentagramParticles.size() < 120) {
            int spawnCount = (int) (dtMs / 35.0F);
            spawnCount = Math.max(1, Math.min(spawnCount, 4));

            for (int i = 0; i < spawnCount && this.pentagramParticles.size() < 120; i++) {
                this.spawnPentagramParticle(target, pentagramRadius);
            }
        }
    }

    private void spawnPentagramParticle(LivingEntity target, float pentagramRadius) {
        double angle = Math.random() * Math.PI * 2.0;
        double dist = Math.sqrt(Math.random()) * pentagramRadius * 0.9F;
        double offsetX = Math.cos(angle) * dist;
        double offsetZ = Math.sin(angle) * dist;
        double offsetY = 0.02;
        float vy = 0.028F + (float) Math.random() * 0.022F;
        float vx = (float) ((Math.random() - 0.5) * 0.004);
        float vz = (float) ((Math.random() - 0.5) * 0.004);
        float tangentSpeed = 0.003F + (float) Math.random() * 0.003F;
        vx += (float) (-Math.sin(angle) * tangentSpeed);
        vz += (float) (Math.cos(angle) * tangentSpeed);
        float sizeP = 0.04F + (float) Math.random() * 0.06F;
        int maxLife = 800 + (int) (Math.random() * 600.0);
        int colorSeed = (int) (Math.random() * 360.0);
        TargetESP.PentParticle particle = this.pentagramPool.pollFirst();
        if (particle == null) {
            particle =
                    new TargetESP.PentParticle(
                            target, offsetX, offsetY, offsetZ, vx, vy, vz, sizeP, maxLife,
                            colorSeed);
        } else {
            particle.init(target, offsetX, offsetY, offsetZ, vx, vy, vz, sizeP, maxLife, colorSeed);
        }

        this.pentagramParticles.add(particle);
    }

    private void renderPentagramParticles(
            VertexConsumer buffer,
            MatrixStack matrices,
            Vec3d cameraPos,
            float partialTicks,
            float globalAlpha,
            float hurtPC) {
        if (!this.pentagramParticles.isEmpty()) {
            long now = System.currentTimeMillis();

            for (TargetESP.PentParticle particle : this.pentagramParticles) {
                float alpha = particle.getAlpha(now) * globalAlpha;
                if (!(alpha <= 0.01F)) {
                    double px = particle.getRenderX(partialTicks) - cameraPos.x;
                    double py = particle.getRenderY(partialTicks) - cameraPos.y;
                    double pz = particle.getRenderZ(partialTicks) - cameraPos.z;
                    int color = this.pentagramColorHurt(alpha * 0.85F, hurtPC);
                    int r = color >> 16 & 0xFF;
                    int g = color >> 8 & 0xFF;
                    int b = color & 0xFF;
                    int a = color >> 24 & 0xFF;
                    float sizeP = particle.size * (0.6F + alpha * 0.4F);
                    matrices.push();
                    matrices.translate(px, py, pz);
                    matrices.multiply(
                            RotationAxis.POSITIVE_Y.rotationDegrees(
                                    -mc.gameRenderer.getCamera().getYaw()));
                    matrices.multiply(
                            RotationAxis.POSITIVE_X.rotationDegrees(
                                    mc.gameRenderer.getCamera().getPitch()));
                    Matrix4f matrix = matrices.peek().getPositionMatrix();
                    texVertex(buffer, matrix, -sizeP, -sizeP, 0.0F, 0.0F, 0.0F, r, g, b, a);
                    texVertex(buffer, matrix, sizeP, -sizeP, 0.0F, 1.0F, 0.0F, r, g, b, a);
                    texVertex(buffer, matrix, sizeP, sizeP, 0.0F, 1.0F, 1.0F, r, g, b, a);
                    texVertex(buffer, matrix, -sizeP, sizeP, 0.0F, 0.0F, 1.0F, r, g, b, a);
                    matrices.pop();
                }
            }
        }
    }

    private void renderPentagramTextureLayer(
            VertexConsumer buffer,
            MatrixStack matrices,
            Vec3d cameraPos,
            double x,
            double y,
            double z,
            float rotation,
            float scale,
            float alpha,
            float hurtPC) {
        if (!(scale <= 0.01F) && !(alpha <= 0.01F)) {
            int color = this.pentagramColorHurt(alpha, hurtPC);
            int r = color >> 16 & 0xFF;
            int g = color >> 8 & 0xFF;
            int b = color & 0xFF;
            int a = color >> 24 & 0xFF;
            matrices.push();
            matrices.translate(x - cameraPos.x, y - cameraPos.y, z - cameraPos.z);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation));
            matrices.scale(scale, scale, scale);
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            texVertex(buffer, matrix, -1.0F, 1.0F, 0.0F, 0.0F, 1.0F, r, g, b, a);
            texVertex(buffer, matrix, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, r, g, b, a);
            texVertex(buffer, matrix, 1.0F, -1.0F, 0.0F, 1.0F, 0.0F, r, g, b, a);
            texVertex(buffer, matrix, -1.0F, -1.0F, 0.0F, 0.0F, 0.0F, r, g, b, a);
            matrices.pop();
        }
    }

    private void renderPentagramGlow(
            VertexConsumer buffer,
            MatrixStack matrices,
            Vec3d cameraPos,
            double x,
            double y,
            double z,
            float rotation,
            float radius,
            float alpha,
            float hurtPC) {
        if (!(alpha <= 0.01F) && !(radius <= 0.01F)) {
            matrices.push();
            matrices.translate(x - cameraPos.x, y - cameraPos.y, z - cameraPos.z);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotation));
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            int layers = 70;
            float maxHeight = radius * 0.1F;
            float expand = radius * 0.28F;

            for (int i = 0; i < layers; i++) {
                float progress = (float) i / layers;
                float yOffset = maxHeight * progress;
                float layerAlpha = alpha * (1.0F - progress) * (1.0F - progress) * 0.14F;
                if (!(layerAlpha <= 0.01F)) {
                    float layerRadius = radius + expand * progress;
                    float half = layerRadius / 2.0F;
                    float zOffset = -yOffset;
                    int color = this.pentagramColorHurt(layerAlpha, hurtPC);
                    int r = color >> 16 & 0xFF;
                    int g = color >> 8 & 0xFF;
                    int b = color & 0xFF;
                    int a = color >> 24 & 0xFF;
                    texVertex(buffer, matrix, -half, half, zOffset, 0.0F, 1.0F, r, g, b, a);
                    texVertex(buffer, matrix, half, half, zOffset, 1.0F, 1.0F, r, g, b, a);
                    texVertex(buffer, matrix, half, -half, zOffset, 1.0F, 0.0F, r, g, b, a);
                    texVertex(buffer, matrix, -half, -half, zOffset, 0.0F, 0.0F, r, g, b, a);
                }
            }

            matrices.pop();
        }
    }

    private int pentagramColor(float alpha) {
        int themeColor = ColorUtil.fade();
        int a = (int) (MathHelper.clamp(alpha, 0.0F, 1.0F) * 255.0F);
        return a << 24 | themeColor & 16777215;
    }

    private int pentagramColorHurt(float alpha, float hurtPC) {
        int base = this.pentagramColor(alpha);
        if (hurtPC <= 0.0F) {
            return base;
        } else {
            int a = (int) (MathHelper.clamp(alpha, 0.0F, 1.0F) * 255.0F);
            int red = a << 24 | 16724787;
            return ColorUtil.overCol(base, red, hurtPC);
        }
    }

    static {
        for (int i = 0; i < 138; i++) {
            double angleRadians = (Math.PI * 2) * i / 138.0;
            RING2_COS[i] = (float) Math.cos(angleRadians);
            RING2_SIN[i] = (float) Math.sin(angleRadians);
        }

        for (int i = 0; i < 26; i++) {
            float progress = (i + 1.0F) / 27.0F;
            RING2_TAIL_PROGRESS[i] = progress;
            RING2_TAIL_ALPHA[i] = (1.0F - progress) * 0.15F;
            RING2_TAIL_SIZE[i] = 1.0F - progress * 0.9F;
        }

        TEXTURED_QUADS_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                                .withLocation(
                                        Identifier.of("diadlo", "pipeline/world/textured_quads"))
                                .withVertexFormat(
                                        VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                                .withLocation(
                                        Identifier.of("diadlo", "pipeline/world/textured_quads"))
                                .withVertexFormat(
                                        VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        RING_STRIP_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                                .withLocation(
                                        Identifier.of("minecraft", "rendertype_lequal_depth_test"))
                                .withVertexFormat(
                                        VertexFormats.POSITION_COLOR, DrawMode.TRIANGLE_STRIP)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        RING_LINE_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                                .withLocation(Identifier.of("minecraft", "rendertype_lines"))
                                .withVertexFormat(
                                        VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINE_STRIP)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        RING_STRIP_LAYER =
                RenderLayer.of(
                        "night_ring_strip",
                        RenderSetup.builder(RING_STRIP_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .build());
        RING_LINE_LAYER =
                RenderLayer.of(
                        "night_ring_line",
                        RenderSetup.builder(RING_LINE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .build());
        COLOR_QUADS_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                                .withLocation(
                                        Identifier.of("diadlo", "pipeline/world/color_quads"))
                                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        COLOR_QUADS_LAYER =
                RenderLayer.of(
                        "night_color_quads",
                        RenderSetup.builder(COLOR_QUADS_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .build());
        COLOR_LINES_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                                .withLocation(Identifier.of("minecraft", "rendertype_lines"))
                                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.LINES)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        CUBE_LINES_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                                .withLocation(Identifier.of("diadlo", "targetesp_cube_lines"))
                                .withVertexFormat(
                                        VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        CUBE_LINES_LAYER =
                RenderLayer.of(
                        "targetesp_cube_lines",
                        RenderSetup.builder(CUBE_LINES_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .build());
        TORUS_BODY_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                                .withLocation(Identifier.of("diadlo", "targetesp_torus_body"))
                                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.TRANSLUCENT)
                                .build());
        TORUS_BODY_LAYER =
                RenderLayer.of(
                        "targetesp_torus_body",
                        RenderSetup.builder(TORUS_BODY_PIPELINE)
                                .expectedBufferSize(65536)
                                .translucent()
                                .build());
        CRYSTAL_TRIANGLES_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                                .withLocation(
                                        Identifier.of(
                                                "diadlo", "pipeline/world/crystal_triangles"))
                                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        CRYSTAL_TRIANGLES_LAYER =
                RenderLayer.of(
                        "diadlo_crystal_triangles",
                        RenderSetup.builder(CRYSTAL_TRIANGLES_PIPELINE)
                                .expectedBufferSize(16384)
                                .translucent()
                                .build());
        TEXTURED_QUADS_ADDITIVE_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                                .withLocation(
                                        Identifier.of(
                                                "diadlo",
                                                "pipeline/world/textured_quads_additive"))
                                .withVertexFormat(
                                        VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        CRYSTAL_GLOW_LAYER =
                RenderLayer.of(
                        "diadlo_crystal_glow",
                        RenderSetup.builder(TEXTURED_QUADS_ADDITIVE_PIPELINE)
                                .expectedBufferSize(4096)
                                .translucent()
                                .texture("Sampler0", CRYSTAL_GLOW_TEXTURE)
                                .build());
        TARGET_RHOMBUS_TEXTURE = Identifier.of("diadlo", "icons/world_render/target.png");
        RHOMBUS_LAYER =
                RenderLayer.of(
                        "diadlo_target_rhombus",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", TARGET_RHOMBUS_TEXTURE)
                                .build());
        RING2_GLOW_LAYER =
                RenderLayer.of(
                        "diadlo_ring2_glow",
                        RenderSetup.builder(TEXTURED_QUADS_PIPELINE)
                                .expectedBufferSize(524288)
                                .translucent()
                                .texture("Sampler0", GLOW_TEXTURE_C)
                                .build());
        GLOW_NO_DEPTH_LAYER =
                RenderLayer.of(
                        GLOW_TEXTURE_C.toString(),
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", GLOW_TEXTURE_C)
                                .build());
        SPIRITS_GLOW_LAYER =
                RenderLayer.of(
                        GLOW_TEXTURE.getNamespace(),
                        RenderSetup.builder(TEXTURED_QUADS_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", GLOW_TEXTURE)
                                .build());
        SPIRITS_BLOOM_LAYER =
                RenderLayer.of(
                        GLOW_TEXTURE_C.getNamespace(),
                        RenderSetup.builder(TEXTURED_QUADS_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", GLOW_TEXTURE_C)
                                .build());
        SPIRITS_ADDITIVE_LAYER =
                RenderLayer.of(
                        "diadlo_spirits_additive",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(65536)
                                .translucent()
                                .texture("Sampler0", GLOW_TEXTURE)
                                .build());
        CHAIN_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_chain",
                        RenderSetup.builder(TEXTURED_QUADS_PIPELINE)
                                .expectedBufferSize(8192)
                                .translucent()
                                .texture("Sampler0", CHAIN_TEXTURE)
                                .build());
        PENTAGRAM_CIRCLE_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_pentagram",
                        RenderSetup.builder(TEXTURED_QUADS_PIPELINE)
                                .expectedBufferSize(16384)
                                .translucent()
                                .texture("Sampler0", PENTAGRAM_CIRCLE_1)
                                .build());
        ESP_BLOOM_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_bloom",
                        RenderSetup.builder(TEXTURED_QUADS_PIPELINE)
                                .expectedBufferSize(16384)
                                .translucent()
                                .texture("Sampler0", ESP_BLOOM_TEXTURE)
                                .build());
        ESP_BLOOM_NO_DEPTH_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_bloom_nodepth",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(16384)
                                .translucent()
                                .texture("Sampler0", ESP_BLOOM_TEXTURE)
                                .build());
        SKULL_0_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_skull0",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", SKULL_0)
                                .build());
        SKULL_1_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_skull1",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", SKULL_1)
                                .build());
        SKULL_2_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_skull2",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", SKULL_2)
                                .build());
        IMAGE_1_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_img1",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", IMAGE_1)
                                .build());
        IMAGE_2_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_img2",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", IMAGE_2)
                                .build());
        IMAGE_3_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_img3",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", IMAGE_3)
                                .build());
        IMAGE_4_LAYER =
                RenderLayer.of(
                        "diadlo_targetesp_img4",
                        RenderSetup.builder(TEXTURED_QUADS_NO_DEPTH_ADDITIVE_PIPELINE)
                                .expectedBufferSize(1024)
                                .translucent()
                                .texture("Sampler0", IMAGE_4)
                                .build());
        HITBUBBLE_FILL_PIPELINE =
                RenderPipelines.register(
                        RenderPipeline.builder(
                                        new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                                .withLocation(
                                        Identifier.of("diadlo", "pipeline/world/hitbubble_fill"))
                                .withVertexFormat(
                                        VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                                .withDepthWrite(false)
                                .withBlend(BlendFunction.LIGHTNING)
                                .build());
        IMG1_BUBBLE_QUAD = hitBubbleQuadLayer(IMAGE_1);
        IMG2_BUBBLE_QUAD = hitBubbleQuadLayer(IMAGE_2);
        IMG3_BUBBLE_QUAD = hitBubbleQuadLayer(IMAGE_3);
        IMG4_BUBBLE_QUAD = hitBubbleQuadLayer(IMAGE_4);
        IMG1_BUBBLE_FILL = hitBubbleFillLayer(IMAGE_1);
        IMG2_BUBBLE_FILL = hitBubbleFillLayer(IMAGE_2);
        IMG3_BUBBLE_FILL = hitBubbleFillLayer(IMAGE_3);
        IMG4_BUBBLE_FILL = hitBubbleFillLayer(IMAGE_4);
        ORBIT_SCALE_CACHE = new float[101];

        for (int k = 0; k <= 100; k++) {
            ORBIT_SCALE_CACHE[k] = Math.max(0.28F * (k / 100.0F), 0.15F);
        }
    }

    private static class GlowPoint {
        final float x;
        final float y;
        final float z;
        final long startTime;
        final int maxLife;
        final int baseColor;

        GlowPoint(float x, float y, float z, int maxLife, int baseColor) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.startTime = System.currentTimeMillis();
            this.maxLife = maxLife;
            this.baseColor = baseColor;
        }

        boolean shouldRemove() {
            return System.currentTimeMillis() - this.startTime >= this.maxLife;
        }

        float getTimeProgress() {
            return MathHelper.clamp(
                    (float) (System.currentTimeMillis() - this.startTime) / this.maxLife,
                    0.0F,
                    1.0F);
        }
    }

    private static class LightningSegment {
        float x1;
        float y1;
        float z1;
        float x2;
        float y2;
        float z2;
        float a1;
        float a2;
        int color;
    }

    @Environment(EnvType.CLIENT)
    private static class OldCubeParticle {
        double x;
        double y;
        double z;
        double posX;
        double posY;
        double posZ;
        double motionX;
        double motionY;
        double motionZ;
        long time;
        LivingEntity entity;
        Animation animation = new EaseInOutQuad(500, 1.0);
        private double velocityY;

        public OldCubeParticle(LivingEntity entity, double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.entity = entity;
            this.time = System.currentTimeMillis();
            this.velocityY = Mathf.getRandomNumberBetween(0.01F, 0.04F);
        }

        public long getTime() {
            return this.time;
        }

        public void update(float partialTicks) {
            long currentTime = System.currentTimeMillis();
            long elapsed = currentTime - this.getTime();
            this.animation.setDirection(elapsed <= 800L ? Direction.FORWARDS : Direction.BACKWARDS);
            this.y = this.y + this.velocityY * (TargetESP.oldCubeDeltaTime * 60.0F);
            if (this.entity != null) {
                Vec3d lerpedPos = this.entity.getLerpedPos(partialTicks);
                this.motionX = this.x + lerpedPos.x;
                this.motionY = this.y + lerpedPos.y;
                this.motionZ = this.z + lerpedPos.z;
            }
        }

        public void render(
                MatrixStack matrixStack,
                Immediate immediate,
                int color,
                int glowCol,
                float alphaPC,
                float atts,
                float partialTicks,
                Vec3d cameraPos,
                float pitch,
                float yaw,
                RenderLayer glowLayer) {
            long currentTime = System.currentTimeMillis();
            double rotation = (currentTime - this.getTime()) / 10.0;
            this.posX = Mathf.interpolate(this.posX, this.motionX - cameraPos.x, 0.2F);
            this.posY = Mathf.interpolate(this.posY, this.motionY - cameraPos.y, 0.2F);
            this.posZ = Mathf.interpolate(this.posZ, this.motionZ - cameraPos.z, 0.2F);
            float animOutput = this.animation.getOutput();
            if (!(animOutput <= 0.0F)) {
                float pulse =
                        1.0F + 0.15F * (float) Math.sin((currentTime - this.getTime()) / 400.0);
                float cubeSize = 0.12F + 0.04F * animOutput;
                matrixStack.push();
                matrixStack.translate(this.posX, this.posY, this.posZ);
                matrixStack.push();
                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) rotation));
                matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) rotation));
                matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) rotation));
                Matrix4f matrix = matrixStack.peek().getPositionMatrix();
                int cubeColor = ColorUtil.multAlpha(color, 0.5F * animOutput);
                VertexConsumer buffer = immediate.getBuffer(TargetESP.COLOR_QUADS_LAYER);
                TargetESP.drawColorCube(buffer, matrix, cubeColor, cubeSize);
                int lineColor = ColorUtil.multAlpha(color, alphaPC * animOutput);
                VertexConsumer lineBuffer = immediate.getBuffer(TargetESP.CUBE_LINES_LAYER);
                TargetESP.drawCubeLines(lineBuffer, matrix, lineColor, cubeSize);
                matrixStack.pop();
                matrixStack.push();
                matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
                VertexConsumer glowBuffer = immediate.getBuffer(glowLayer);
                Matrix4f glowMatrix = matrixStack.peek().getPositionMatrix();
                float glowSize = cubeSize * 3.0F;
                matrixStack.scale(glowSize, glowSize, glowSize);
                int glowColorWithAlpha =
                        ColorUtil.reAlphaInt(glowCol, (int) (125.0F * alphaPC * animOutput));
                TargetESP.drawGradientQuad(
                        glowBuffer,
                        glowMatrix,
                        glowColorWithAlpha,
                        ColorUtil.getAlpha(glowColorWithAlpha));
                matrixStack.pop();
                matrixStack.pop();
            }
        }
    }

    private static class PentParticle {
        double x;
        double y;
        double z;
        double worldX;
        double worldY;
        double worldZ;
        float vx;
        float vy;
        float vz;
        long spawnTime;
        int maxLifeMs;
        float size;
        int colorSeed;
        LivingEntity entity;
        boolean fading;
        long fadeStartTime;
        static final long FADE_DURATION_MS = 280L;

        PentParticle(
                LivingEntity entity,
                double x,
                double y,
                double z,
                float vx,
                float vy,
                float vz,
                float size,
                int maxLifeMs,
                int colorSeed) {
            this.init(entity, x, y, z, vx, vy, vz, size, maxLifeMs, colorSeed);
        }

        void init(
                LivingEntity entity,
                double x,
                double y,
                double z,
                float vx,
                float vy,
                float vz,
                float size,
                int maxLifeMs,
                int colorSeed) {
            this.entity = entity;
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.size = size;
            this.maxLifeMs = maxLifeMs;
            this.colorSeed = colorSeed;
            this.spawnTime = System.currentTimeMillis();
            this.fading = false;
            this.fadeStartTime = 0L;
            this.worldX = 0.0;
            this.worldY = 0.0;
            this.worldZ = 0.0;
        }

        void update(float dtMs, long now, LivingEntity currentTarget, float maxHeight) {
            float step = dtMs / 16.667F;
            if (!this.fading) {
                this.x = this.x + this.vx * step;
                this.y = this.y + this.vy * step;
                this.z = this.z + this.vz * step;
                this.vx *= 0.985F;
                this.vz *= 0.985F;
                if (this.y >= maxHeight) {
                    this.beginFade(now);
                    return;
                }

                boolean targetLost =
                        currentTarget == null
                                || this.entity == null
                                || !this.entity.isAlive()
                                || this.entity != currentTarget;
                if (targetLost || now - this.spawnTime >= this.maxLifeMs) {
                    this.beginFade(now);
                }
            }
        }

        boolean shouldRemove(long now) {
            return this.fading && now - this.fadeStartTime >= 280L;
        }

        float getAlpha(long now) {
            if (!this.fading) {
                float fadeIn =
                        MathHelper.clamp((float) (now - this.spawnTime) / 120.0F, 0.0F, 1.0F);
                float lifeProgress =
                        MathHelper.clamp(
                                (float) (now - this.spawnTime) / this.maxLifeMs, 0.0F, 1.0F);
                float fadeOut = 1.0F - lifeProgress * lifeProgress;
                return fadeIn * fadeOut;
            } else {
                return 1.0F
                        - MathHelper.clamp((float) (now - this.fadeStartTime) / 280.0F, 0.0F, 1.0F);
            }
        }

        private void beginFade(long now) {
            if (!this.fading) {
                if (this.entity != null) {
                    this.worldX = this.entity.getX() + this.x;
                    this.worldY = this.entity.getY() + this.y;
                    this.worldZ = this.entity.getZ() + this.z;
                } else {
                    this.worldX = this.x;
                    this.worldY = this.y;
                    this.worldZ = this.z;
                }

                this.fadeStartTime = now;
                this.fading = true;
                this.entity = null;
            }
        }

        double getRenderX(float partialTicks) {
            return !this.fading && this.entity != null
                    ? MathHelper.lerp(partialTicks, this.entity.lastRenderX, this.entity.getX())
                            + this.x
                    : this.worldX;
        }

        double getRenderY(float partialTicks) {
            return !this.fading && this.entity != null
                    ? MathHelper.lerp(partialTicks, this.entity.lastRenderY, this.entity.getY())
                            + this.y
                    : this.worldY;
        }

        double getRenderZ(float partialTicks) {
            return !this.fading && this.entity != null
                    ? MathHelper.lerp(partialTicks, this.entity.lastRenderZ, this.entity.getZ())
                            + this.z
                    : this.worldZ;
        }
    }
}
