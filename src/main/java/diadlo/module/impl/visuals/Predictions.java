package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.render.EventRender3D;
import diadlo.event.render.EventScreen;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.FontRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;

@IModule(
        name = "Predictions",
        description = "Предсказание траектории полета предметов и снарядов",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Predictions extends Module {
    private static final int MAX_STEPS = 440;
    private static final double SIMULATION_STEP = 0.5;
    private static final double SPLASH_RADIUS = 4.0;
    private static final Identifier GLOW_TEXTURE =
            Identifier.of("diadlo", "textures/trajectories/glow.png");
    private static final RenderPipeline QUADS_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(
                                    Identifier.of("diadlo", "pipeline/world/predictions_quads"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer QUADS_LAYER =
            RenderLayer.of(
                    "diadlo_predictions_quads",
                    RenderSetup.builder(QUADS_PIPELINE)
                            .expectedBufferSize(4096)
                            .translucent()
                            .build());
    private static final RenderPipeline LINES_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(
                                    Identifier.of("diadlo", "pipeline/world/predictions_lines"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer LINES_LAYER =
            RenderLayer.of(
                    "diadlo_predictions_lines",
                    RenderSetup.builder(LINES_PIPELINE)
                            .expectedBufferSize(32768)
                            .translucent()
                            .build());
    private static final RenderPipeline GLOW_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(
                                    new Snippet[] {RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
                            .withLocation(
                                    Identifier.of("diadlo", "pipeline/world/predictions_glow"))
                            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.TRANSLUCENT)
                            .build());
    private static final RenderLayer GLOW_LAYER =
            RenderLayer.of(
                    "diadlo_predictions_glow",
                    RenderSetup.builder(GLOW_PIPELINE)
                            .expectedBufferSize(2048)
                            .translucent()
                            .texture("Sampler0", GLOW_TEXTURE)
                            .build());
    private final SliderSetting lineWidth =
            new SliderSetting("Ширина линии", 2.2, 0.5, 5.0, 0.1, false);
    private final BooleanSetting bowToggle = new BooleanSetting("Лук", true);
    private final BooleanSetting crossbowToggle = new BooleanSetting("Арбалет", true);
    private final BooleanSetting tridentToggle = new BooleanSetting("Трезубец", true);
    private final BooleanSetting pearlToggle = new BooleanSetting("Эндер-жемчуг", true);
    private final MultiBooleanSetting projectiles = new MultiBooleanSetting(
            "Предметы", bowToggle, crossbowToggle, tridentToggle, pearlToggle);
    private final BooleanSetting showWorld = new BooleanSetting("Отображение в мире", false);
    private final SliderSetting worldSize =
            new SliderSetting("Размер", 1.2F, 0.6F, 2.4F, 0.1F, false)
                    .hidden(() -> !this.showWorld.get());
    private final BooleanSetting pearls =
            new BooleanSetting("Жемчуг в полете", true).hidden(() -> !this.showWorld.get());
    private final BooleanSetting arrows =
            new BooleanSetting("Стрелы в полете", true).hidden(() -> !this.showWorld.get());
    private final BooleanSetting tridents =
            new BooleanSetting("Трезубец в полете", true).hidden(() -> !this.showWorld.get());
    private final BooleanSetting items =
            new BooleanSetting("Падающие предметы", true).hidden(() -> !this.showWorld.get());
    private final List<Predictions.ImpactPoint> impactPoints = new ArrayList<>();
    private final Map<Integer, Predictions.Anim> animations = new HashMap<>();
    private final Map<Integer, Float> initialFlightTimes = new HashMap<>();
    private final Matrix4f lastProjectionMatrix = new Matrix4f();
    private final Quaternionf lastCameraRotation = new Quaternionf();
    private Vec3d lastCameraPos = Vec3d.ZERO;
    private boolean hasMatrices;
    private BufferAllocator allocator;
    private Immediate immediate;

    public Predictions() {
        this.addSettings(
                this.projectiles);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.impactPoints.clear();
        this.animations.clear();
        this.initialFlightTimes.clear();
        this.hasMatrices = false;
        this.resetBuffer();
    }

    private void resetBuffer() {
        if (this.allocator != null) {
            try {
                this.allocator.close();
            } catch (Exception var2) {
            }

            this.allocator = null;
            this.immediate = null;
        }
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (mc.player != null && mc.world != null) {
            this.impactPoints.clear();
            this.hasMatrices = true;
            this.lastProjectionMatrix.set(event.getProjectionMatrix());
            this.lastCameraPos = event.getCameraPos();
            this.lastCameraRotation.set(event.getCameraRotation());
            MatrixStack matrices = event.getMatrixStack();
            Camera camera = mc.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            float tickDelta = event.getTickDelta();
            if (this.allocator == null) {
                this.allocator = new BufferAllocator(262144);
                this.immediate = VertexConsumerProvider.immediate(this.allocator);
            }

            int themeColor = ColorUtil.fade();
            if ((themeColor >> 24 & 0xFF) == 0) {
                themeColor |= -16777216;
            }

            matrices.push();

            try {
                matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                ItemStack heldStack = this.getHeldProjectileStack();
                if (!heldStack.isEmpty()) {
                    Predictions.ProjectileParams params = this.getParams(heldStack);
                    if (params != null) {
                        Vec3d startPos = mc.player.getCameraPosVec(tickDelta);
                        Vec3d[] directions = this.getShotDirections(heldStack, tickDelta);
                        Predictions.PredictionResult[] results =
                                new Predictions.PredictionResult[directions.length];
                        int resultCount = 0;

                        for (Vec3d direction : directions) {
                            Predictions.PredictionResult result =
                                    this.predict(mc.player, params, startPos, direction, tickDelta);
                            if (result != null && result.points.length >= 2) {
                                results[resultCount++] = result;
                            }
                        }

                        if (resultCount > 0) {
                            Map<Entity, Integer> entityHitCounts = new LinkedHashMap<>();

                            for (int i = 0; i < resultCount; i++) {
                                Predictions.PredictionResult result = results[i];
                                if (result.entityHit != null && result.entityHit.isAlive()) {
                                    entityHitCounts.put(
                                            result.entityHit,
                                            entityHitCounts.getOrDefault(result.entityHit, 0) + 1);
                                }
                            }

                            if (!entityHitCounts.isEmpty()) {
                                VertexConsumer quadBuffer = this.immediate.getBuffer(QUADS_LAYER);

                                for (Entry<Entity, Integer> entry : entityHitCounts.entrySet()) {
                                    Entity entity = entry.getKey();
                                    int hitCount = entry.getValue();
                                    float fillAlpha =
                                            hitCount == 2 ? 0.42F : (hitCount >= 3 ? 0.68F : 0.18F);
                                    int hitColor = ColorUtil.getColor(255, 60, 60, 255);
                                    float r = (hitColor >> 16 & 0xFF) / 255.0F;
                                    float g = (hitColor >> 8 & 0xFF) / 255.0F;
                                    float b = (hitColor & 0xFF) / 255.0F;
                                    Box lerpedBox = this.getLerpedBox(entity, tickDelta);
                                    this.fill3DBox(
                                            quadBuffer, matrix, lerpedBox, r, g, b, fillAlpha);
                                }
                            }

                            VertexConsumer lineBuffer = this.immediate.getBuffer(LINES_LAYER);

                            for (int ix = 0; ix < resultCount; ix++) {
                                Predictions.PredictionResult result = results[ix];
                                this.drawTrajectoryLine(
                                        lineBuffer,
                                        matrix,
                                        result.points,
                                        ColorUtil.replAlpha(themeColor, 190));
                                if (result.entityHit != null && result.entityHit.isAlive()) {
                                    Box lerpedBox = this.getLerpedBox(result.entityHit, tickDelta);
                                    this.drawEntityBox(
                                            lineBuffer,
                                            matrix,
                                            lerpedBox,
                                            ColorUtil.getColor(255, 75, 75, 230));
                                } else if (result.blockHit != null) {
                                    this.drawImpactMarker(
                                            lineBuffer,
                                            matrix,
                                            result.hitPos,
                                            result.blockHit.getSide(),
                                            ColorUtil.replAlpha(themeColor, 230));
                                }
                            }

                            if (heldStack.isOf(Items.SPLASH_POTION)) {
                                VertexConsumer glowBuffer = this.immediate.getBuffer(GLOW_LAYER);

                                for (int ixx = 0; ixx < resultCount; ixx++) {
                                    Predictions.PredictionResult result = results[ixx];
                                    if (result.hitPos != null) {
                                        this.drawPotionRadiusGlow(
                                                glowBuffer, matrix, result.hitPos, themeColor);
                                    }
                                }
                            }
                        }
                    }
                }

                if (this.showWorld.get()) {
                    Box searchBox = mc.player.getBoundingBox().expand(128.0);
                    VertexConsumer lineBuffer = this.immediate.getBuffer(LINES_LAYER);

                    for (Entity entity :
                            mc.world.getEntitiesByClass(
                                    Entity.class, searchBox, this::shouldTrack)) {
                        Predictions.ProjectileType type = this.classify(entity);
                        if (type != null && !this.hasLanded(entity)) {
                            List<Vec3d> points = this.simulate(entity, type, tickDelta);
                            if (points.size() >= 2) {
                                float seconds = (points.size() - 1) / 20.0F;
                                Vec3d endPos = points.get(points.size() - 1);
                                this.impactPoints.add(
                                        new Predictions.ImpactPoint(
                                                endPos,
                                                seconds,
                                                this.iconFor(entity, type),
                                                entity.getId()));
                                if (!this.initialFlightTimes.containsKey(entity.getId())) {
                                    this.initialFlightTimes.put(
                                            entity.getId(), Math.max(0.5F, seconds));
                                }

                                Vec3d[] ptArray = points.toArray(new Vec3d[0]);
                                this.drawTrajectoryLine(
                                        lineBuffer,
                                        matrix,
                                        ptArray,
                                        ColorUtil.replAlpha(themeColor, 200));
                            }
                        }
                    }
                }

                this.immediate.draw();
            } catch (Exception var29) {
                this.resetBuffer();
            } finally {
                matrices.pop();
            }
        }
    }

    @EventInit
    public void onRender2D(EventScreen event) {
        if (this.showWorld.get() && this.hasMatrices && mc.player != null) {
            Renderer2D renderer = event.renderer();
            float guiScale = (float) Mathf.getScaleFactor();
            long now = System.currentTimeMillis();
            Set<Integer> alive = new HashSet<>();

            for (Predictions.ImpactPoint impact : this.impactPoints) {
                alive.add(impact.entityId);
            }

            Iterator<Entry<Integer, Predictions.Anim>> it = this.animations.entrySet().iterator();

            while (it.hasNext()) {
                Entry<Integer, Predictions.Anim> entry = it.next();
                Predictions.Anim anim = entry.getValue();
                boolean present = alive.contains(entry.getKey());
                anim.update(now, present);
                if (!present && anim.value <= 0.001F) {
                    it.remove();
                    this.initialFlightTimes.remove(entry.getKey());
                }
            }

            for (Predictions.ImpactPoint impact : this.impactPoints) {
                Predictions.Anim anim =
                        this.animations.computeIfAbsent(
                                impact.entityId, k -> new Predictions.Anim(now));
                float progress = anim.value;
                if (!(progress <= 0.001F)) {
                    Vec3d smoothWorld = anim.smooth(impact.pos, now);
                    Vec3d screen = this.worldToScreen(smoothWorld);
                    if (screen != null) {
                        float alpha = MathHelper.clamp(progress, 0.0F, 1.0F);
                        boolean hasIcon = impact.icon != null && !impact.icon.isEmpty();
                        float cx = (float) screen.x;
                        float cy = (float) screen.y;
                        float radius = 7.0F * this.worldSize.get().floatValue() / 1.2F * guiScale;
                        renderer.blur(
                                cx - radius,
                                cy - radius,
                                radius * 2.0F,
                                radius * 2.0F,
                                10.0F,
                                25.0F,
                                alpha);
                        int windowBg = ThemeEditor.getColor(ThemeSettings.WINDOW_BG);
                        int bgCol = ColorUtil.applyOpacity(windowBg, alpha);
                        renderer.circle(cx, cy, radius, 0.0F, 1.0F, bgCol);
                        float totalTime =
                                this.initialFlightTimes.getOrDefault(
                                        impact.entityId, Math.max(0.5F, impact.seconds));
                        if (impact.seconds > totalTime) {
                            totalTime = impact.seconds;
                            this.initialFlightTimes.put(impact.entityId, totalTime);
                        }

                        float remainingRatio =
                                MathHelper.clamp(impact.seconds / totalTime, 0.0F, 1.0F);
                        int ringColor =
                                ColorUtil.replAlpha(
                                        ThemeEditor.getColor(ThemeSettings.LOGO),
                                        (int) (255.0F * alpha));
                        if (remainingRatio > 0.005F) {
                            renderer.circleOutline(
                                    cx,
                                    cy,
                                    radius + 0.4F * guiScale,
                                    -90.0F,
                                    remainingRatio,
                                    ringColor,
                                    0.45F * guiScale);
                        }

                        if (hasIcon) {
                            float iconSize =
                                    9.5F * this.worldSize.get().floatValue() / 1.2F * guiScale;
                            this.DrawContextDraw(
                                    event,
                                    impact.icon,
                                    cx - 0.5F,
                                    cy - 0.5F,
                                    iconSize,
                                    guiScale,
                                    alpha);
                        }

                        String text = this.formatOneDecimal(impact.seconds) + " сек";
                        float textSize = 21.0F;
                        float textWidth =
                                renderer.measureText(FontRegistry.SF_MEDIUM, text, textSize).width;
                        float textX = cx - textWidth / 2.0F;
                        float textY = cy + radius + 5.0F * guiScale;
                        int textColor = ColorUtil.replAlpha(-1, (int) (255.0F * alpha));
                        renderer.text(
                                FontRegistry.SF_MEDIUM, textX, textY, textSize, text, textColor);
                    }
                }
            }
        }
    }

    private void DrawContextDraw(
            EventScreen event,
            ItemStack stack,
            float cx,
            float cy,
            float iconSize,
            float guiScale,
            float alpha) {
        DrawContext ctx = event.drawContext();
        if (ctx != null) {
            float scaledCx = cx / guiScale;
            float scaledCy = cy / guiScale;
            float itemScale = iconSize / guiScale / 16.0F;
            Renderer2D r = Diadlo.getRenderer2D();
            if (r != null) {
                r.pauseForVanilla();
            }

            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(scaledCx, scaledCy);
            ctx.getMatrices().scale(itemScale, itemScale);
            ctx.drawItem(stack, -8, -8);
            ctx.getMatrices().popMatrix();
            if (r != null) {
                r.resumeAfterVanilla();
            }
        }
    }

    private boolean shouldTrack(Entity entity) {
        return entity.isAlive() && this.classify(entity) != null;
    }

    private boolean hasLanded(Entity entity) {
        return entity.isOnGround() ? true : entity.getVelocity().lengthSquared() < 1.0E-4;
    }

    private Predictions.ProjectileType classify(Entity entity) {
        if (entity instanceof EnderPearlEntity) {
            return this.pearls.get() ? Predictions.ProjectileType.PEARL : null;
        } else if (entity instanceof TridentEntity) {
            return this.tridents.get() ? Predictions.ProjectileType.PROJECTILE : null;
        } else if (entity instanceof PersistentProjectileEntity) {
            return this.arrows.get() ? Predictions.ProjectileType.PROJECTILE : null;
        } else if (entity instanceof ItemEntity) {
            return this.items.get() ? Predictions.ProjectileType.ITEM : null;
        } else {
            return null;
        }
    }

    private ItemStack iconFor(Entity entity, Predictions.ProjectileType type) {
        if (entity instanceof ItemEntity itemEntity) {
            return itemEntity.getStack();
        } else if (type == Predictions.ProjectileType.PEARL) {
            return new ItemStack(Items.ENDER_PEARL);
        } else {
            return entity instanceof TridentEntity
                    ? new ItemStack(Items.TRIDENT)
                    : new ItemStack(Items.ARROW);
        }
    }

    private Vec3d worldToScreen(Vec3d worldPos) {
        if (mc != null && mc.getWindow() != null) {
            Vector3f relative =
                    new Vector3f(
                            (float) (worldPos.x - this.lastCameraPos.x),
                            (float) (worldPos.y - this.lastCameraPos.y),
                            (float) (worldPos.z - this.lastCameraPos.z));
            Quaternionf invCameraRot = new Quaternionf(this.lastCameraRotation).conjugate();
            relative.rotate(invCameraRot);
            Vector4f clip = new Vector4f(relative.x, relative.y, relative.z, 1.0F);
            this.lastProjectionMatrix.transform(clip);
            float w = clip.w;
            if (w <= 1.0E-5F) {
                return null;
            } else {
                float ndcX = clip.x / w;
                float ndcY = clip.y / w;
                float ndcZ = clip.z / w;
                float scaledWidth = mc.getWindow().getScaledWidth();
                float scaledHeight = mc.getWindow().getScaledHeight();
                float screenX = (ndcX * 0.5F + 0.5F) * scaledWidth;
                float screenY = (1.0F - (ndcY * 0.5F + 0.5F)) * scaledHeight;
                if (Float.isNaN(screenX)
                        || Float.isNaN(screenY)
                        || Float.isInfinite(screenX)
                        || Float.isInfinite(screenY)) {
                    return null;
                } else if (!(screenX < -400.0F)
                        && !(screenY < -400.0F)
                        && !(screenX > scaledWidth + 400.0F)
                        && !(screenY > scaledHeight + 400.0F)) {
                    float guiScale = (float) Mathf.getScaleFactor();
                    return new Vec3d(screenX * guiScale, screenY * guiScale, ndcZ);
                } else {
                    return null;
                }
            }
        } else {
            return null;
        }
    }

    private String formatOneDecimal(float value) {
        int scaled = Math.round(value * 10.0F);
        return scaled / 10 + "." + Math.abs(scaled % 10);
    }

    private List<Vec3d> simulate(Entity entity, Predictions.ProjectileType type, float tickDelta) {
        List<Vec3d> points = new ArrayList<>();
        Vec3d pos =
                new Vec3d(
                        MathHelper.lerp(tickDelta, entity.lastX, entity.getX()),
                        MathHelper.lerp(tickDelta, entity.lastY, entity.getY()),
                        MathHelper.lerp(tickDelta, entity.lastZ, entity.getZ()));
        Vec3d motion = entity.getVelocity();
        points.add(pos);
        if (motion.lengthSquared() < 1.0E-6) {
            return points;
        } else {
            double gravity = type.gravity;
            double airDrag = type.airDrag;
            double waterDrag = type.waterDrag;

            for (int i = 0; i < 300; i++) {
                Vec3d nextPos = pos.add(motion);
                BlockHitResult hit =
                        mc.world.raycast(
                                new RaycastContext(
                                        pos,
                                        nextPos,
                                        ShapeType.COLLIDER,
                                        FluidHandling.NONE,
                                        mc.player));
                if (hit.getType() == Type.BLOCK) {
                    points.add(hit.getPos());
                    break;
                }

                points.add(nextPos);
                pos = nextPos;
                boolean inWater =
                        mc.world.getBlockState(BlockPos.ofFloored(nextPos)).isOf(Blocks.WATER);
                double drag = inWater ? waterDrag : airDrag;
                motion = motion.multiply(drag).subtract(0.0, gravity, 0.0);
                if (type == Predictions.ProjectileType.ITEM
                                && Math.abs(motion.y) < 0.001
                                && motion.horizontalLengthSquared() < 1.0E-4
                        || nextPos.y <= mc.world.getBottomY()) {
                    break;
                }
            }

            return points;
        }
    }

    private Box getLerpedBox(Entity entity, float tickDelta) {
        Vec3d lerped = entity.getLerpedPos(tickDelta);
        return entity.getBoundingBox()
                .offset(lerped.subtract(new Vec3d(entity.getX(), entity.getY(), entity.getZ())));
    }

    private ItemStack getHeldProjectileStack() {
        ItemStack main = mc.player.getMainHandStack();
        if (!main.isEmpty() && this.getParams(main) != null) {
            return main;
        } else {
            ItemStack off = mc.player.getOffHandStack();
            return !off.isEmpty() && this.getParams(off) != null ? off : ItemStack.EMPTY;
        }
    }

    private Predictions.ProjectileParams getParams(ItemStack stack) {
        if (stack.isOf(Items.ENDER_PEARL)) {
            return this.pearlToggle.get()
                    ? new Predictions.ProjectileParams(1.5, 0.03, 0.99)
                    : null;
        } else if (stack.isOf(Items.SNOWBALL) || stack.isOf(Items.EGG)) {
            return new Predictions.ProjectileParams(1.5, 0.03, 0.99);
        } else if (stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.LINGERING_POTION)) {
            return new Predictions.ProjectileParams(0.5, 0.05, 0.99);
        } else if (stack.isOf(Items.BOW)) {
            if (!this.bowToggle.get() || !mc.player.isUsingItem() || mc.player.getActiveItem() != stack) {
                return null;
            } else {
                float power = 1.0F;
                int useTicks = stack.getMaxUseTime(mc.player) - mc.player.getItemUseTimeLeft();
                float f = useTicks / 20.0F;
                f = (f * f + f * 2.0F) / 3.0F;
                power = Math.min(f, 1.0F);

                double velocity = 3.0 * power;
                return velocity <= 0.01
                        ? null
                        : new Predictions.ProjectileParams(velocity, 0.05, 0.99);
            }
        } else if (stack.isOf(Items.CROSSBOW)) {
            if (!this.crossbowToggle.get()) {
                return null;
            } else {
                return !CrossbowItem.isCharged(stack)
                        ? null
                        : new Predictions.ProjectileParams(3.15, 0.05, 0.99);
            }
        } else if (stack.isOf(Items.TRIDENT)) {
            return this.tridentToggle.get()
                    ? new Predictions.ProjectileParams(2.5, 0.05, 0.99)
                    : null;
        } else {
            return null;
        }
    }

    private Vec3d[] getShotDirections(ItemStack stack, float tickDelta) {
        Vec3d baseDir = mc.player.getRotationVec(tickDelta).normalize();
        if (stack.isOf(Items.CROSSBOW) && getEnchantmentLevel(stack, Enchantments.MULTISHOT) > 0) {
            float baseYaw =
                    (float) (MathHelper.atan2(baseDir.z, baseDir.x) * (180.0 / Math.PI)) - 90.0F;
            float basePitch =
                    (float)
                            (-(MathHelper.atan2(
                                            baseDir.y,
                                            MathHelper.sqrt(
                                                    (float)
                                                            (baseDir.x * baseDir.x
                                                                    + baseDir.z * baseDir.z)))
                                    * (180.0 / Math.PI)));
            return new Vec3d[] {
                this.getDirectionFromYawPitch(baseYaw - 10.0F, basePitch),
                baseDir,
                this.getDirectionFromYawPitch(baseYaw + 10.0F, basePitch)
            };
        } else {
            return new Vec3d[] {baseDir};
        }
    }

    private Vec3d getDirectionFromYawPitch(float yawDeg, float pitchDeg) {
        float yaw = yawDeg * (float) (Math.PI / 180.0);
        float pitch = pitchDeg * (float) (Math.PI / 180.0);
        float x = MathHelper.sin(-yaw - (float) Math.PI) * -MathHelper.cos(-pitch);
        float y = MathHelper.sin(-pitch);
        float z = MathHelper.cos(-yaw - (float) Math.PI) * -MathHelper.cos(-pitch);
        return new Vec3d(x, y, z).normalize();
    }

    private Predictions.PredictionResult predict(
            PlayerEntity player,
            Predictions.ProjectileParams params,
            Vec3d startPos,
            Vec3d direction,
            float tickDelta) {
        Vec3d pos = startPos;
        Vec3d motion = direction.normalize().multiply(params.velocity);
        Vec3d[] points = new Vec3d[441];
        int count = 0;
        points[count++] = startPos;
        Entity entityHit = null;
        Vec3d entityHitPos = null;

        for (int i = 0; i < 440; i++) {
            Vec3d next = pos.add(motion.multiply(0.5));
            BlockHitResult blockHit = mc.world.raycast(
                    new RaycastContext(pos, next, ShapeType.COLLIDER, FluidHandling.NONE, player));
            if (entityHit == null) {
                Predictions.EntityHit hit = this.rayTraceEntities(pos, next, player, tickDelta);
                if (hit != null && (blockHit.getType() != Type.BLOCK
                        || pos.squaredDistanceTo(hit.hitPos)
                                < pos.squaredDistanceTo(blockHit.getPos()))) {
                    entityHit = hit.entity;
                    entityHitPos = hit.hitPos;
                    points[count++] = hit.hitPos;
                    return new Predictions.PredictionResult(
                            this.copyPoints(points, count),
                            null,
                            hit.hitPos,
                            entityHit,
                            entityHitPos);
                }
            }

            if (blockHit.getType() == Type.BLOCK) {
                points[count++] = blockHit.getPos();
                return new Predictions.PredictionResult(
                        this.copyPoints(points, count),
                        blockHit,
                        blockHit.getPos(),
                        entityHit,
                        entityHitPos);
            }

            points[count++] = next;
            pos = next;
            boolean inWater = mc.world.getBlockState(BlockPos.ofFloored(next)).isOf(Blocks.WATER);
            double drag = Math.pow(inWater ? 0.8 : params.drag, 0.5);
            motion = motion.multiply(drag).subtract(0.0, params.gravity * 0.5, 0.0);
            if (next.y <= mc.world.getBottomY()) {
                break;
            }
        }

        Vec3d hitPos = entityHitPos != null ? entityHitPos : points[count - 1];
        return new Predictions.PredictionResult(
                this.copyPoints(points, count), null, hitPos, entityHit, entityHitPos);
    }

    private Vec3d[] copyPoints(Vec3d[] points, int count) {
        Vec3d[] out = new Vec3d[count];
        System.arraycopy(points, 0, out, 0, count);
        return out;
    }

    private Predictions.EntityHit rayTraceEntities(
            Vec3d from, Vec3d to, Entity owner, float tickDelta) {
        Box search = new Box(from, to).expand(1.0);
        Entity closest = null;
        Vec3d closestHit = null;
        double closestDistance = Double.MAX_VALUE;

        for (Entity entity :
                mc.world.getOtherEntities(
                        owner,
                        search,
                        entityx -> entityx != null && entityx.isAlive() && entityx.canHit())) {
            Box lerpedBox = this.getLerpedBox(entity, tickDelta);
            Optional<Vec3d> hit = lerpedBox.raycast(from, to);
            if (!hit.isEmpty()) {
                double distance = from.squaredDistanceTo(hit.get());
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closest = entity;
                    closestHit = hit.get();
                }
            }
        }

        return closest == null ? null : new Predictions.EntityHit(closest, closestHit);
    }

    private void drawTrajectoryLine(
            VertexConsumer buffer, Matrix4f matrix, Vec3d[] points, int color) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;

        for (int i = 0; i < points.length - 1; i++) {
            Vec3d start = points[i];
            Vec3d end = points[i + 1];
            buffer.vertex(matrix, (float) start.x, (float) start.y, (float) start.z)
                    .color(r, g, b, a);
            buffer.vertex(matrix, (float) end.x, (float) end.y, (float) end.z).color(r, g, b, a);
        }
    }

    private void drawImpactMarker(
            VertexConsumer buffer, Matrix4f matrix, Vec3d pos, Direction side, int color) {
        Vec3d normal = Vec3d.of(side.getVector()).normalize();
        Vec3d u =
                side != Direction.UP && side != Direction.DOWN
                        ? normal.crossProduct(new Vec3d(0.0, 1.0, 0.0)).normalize()
                        : new Vec3d(1.0, 0.0, 0.0);
        Vec3d v = normal.crossProduct(u).normalize();
        Vec3d center = pos.add(normal.multiply(0.004));
        double radius = 0.35;
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;
        int segments = 48;
        Vec3d previous = null;

        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 2) * i / segments;
            Vec3d point =
                    center.add(u.multiply(Math.cos(angle) * radius))
                            .add(v.multiply(Math.sin(angle) * radius));
            if (previous != null) {
                buffer.vertex(matrix, (float) previous.x, (float) previous.y, (float) previous.z)
                        .color(r, g, b, a);
                buffer.vertex(matrix, (float) point.x, (float) point.y, (float) point.z)
                        .color(r, g, b, a);
            }

            previous = point;
        }

        Vec3d left = center.add(u.multiply(-radius));
        Vec3d right = center.add(u.multiply(radius));
        Vec3d down = center.add(v.multiply(-radius));
        Vec3d up = center.add(v.multiply(radius));
        buffer.vertex(matrix, (float) left.x, (float) left.y, (float) left.z).color(r, g, b, a);
        buffer.vertex(matrix, (float) right.x, (float) right.y, (float) right.z).color(r, g, b, a);
        buffer.vertex(matrix, (float) down.x, (float) down.y, (float) down.z).color(r, g, b, a);
        buffer.vertex(matrix, (float) up.x, (float) up.y, (float) up.z).color(r, g, b, a);
    }

    private void fill3DBox(
            VertexConsumer buffer, Matrix4f matrix, Box box, float r, float g, float b, float a) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
    }

    private void drawEntityBox(VertexConsumer buffer, Matrix4f matrix, Box box, int color) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;
        this.vertexBox(buffer, matrix, box, r, g, b, a);
    }

    private void vertexBox(
            VertexConsumer buffer, Matrix4f matrix, Box box, int r, int g, int b, int a) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;
        this.line(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        this.line(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        this.line(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        this.line(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
        this.line(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        this.line(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        this.line(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        this.line(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
        this.line(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        this.line(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        this.line(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        this.line(buffer, matrix, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
    }

    private void line(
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

    private void drawPotionRadiusGlow(
            VertexConsumer buffer, Matrix4f matrix, Vec3d pos, int themeColor) {
        int color = ColorUtil.replAlpha(themeColor, 82);
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;
        float radius = 4.0F;
        float cx = (float) pos.x;
        float cy = (float) (pos.y + 0.012);
        float cz = (float) pos.z;
        buffer.vertex(matrix, cx - radius, cy, cz - radius).texture(0.0F, 0.0F).color(r, g, b, a);
        buffer.vertex(matrix, cx - radius, cy, cz + radius).texture(0.0F, 1.0F).color(r, g, b, a);
        buffer.vertex(matrix, cx + radius, cy, cz + radius).texture(1.0F, 1.0F).color(r, g, b, a);
        buffer.vertex(matrix, cx + radius, cy, cz - radius).texture(1.0F, 0.0F).color(r, g, b, a);
    }

    private static int getEnchantmentLevel(
            ItemStack stack, RegistryKey<Enchantment> enchantmentKey) {
        ItemEnchantmentsComponent enchantments =
                (ItemEnchantmentsComponent)
                        stack.getOrDefault(
                                DataComponentTypes.ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT);

        for (RegistryEntry<Enchantment> enchantment : enchantments.getEnchantments()) {
            if (enchantment.matchesKey(enchantmentKey)) {
                return enchantments.getLevel(enchantment);
            }
        }

        return 0;
    }

    private static final class Anim {
        private static final float SPEED = 0.004F;
        private float value = 0.0F;
        private long lastTime;
        private long lastSmoothTime;
        private Vec3d smoothPos;

        private Anim(long now) {
            this.lastTime = now;
            this.lastSmoothTime = now;
            this.smoothPos = null;
        }

        private void update(long now, boolean appearing) {
            float dt = Math.max(0.0F, Math.min(100.0F, (float) (now - this.lastTime)));
            this.lastTime = now;
            float step = 0.004F * dt;
            if (appearing) {
                this.value = Math.min(1.0F, this.value + step);
            } else {
                this.value = Math.max(0.0F, this.value - step);
            }
        }

        private Vec3d smooth(Vec3d target, long now) {
            float dt = Math.max(0.0F, Math.min(100.0F, (float) (now - this.lastSmoothTime)));
            this.lastSmoothTime = now;
            if (this.smoothPos != null && !(this.smoothPos.squaredDistanceTo(target) > 64.0)) {
                double factor = 1.0 - Math.exp(-dt / 55.0);
                this.smoothPos =
                        this.smoothPos.add(target.subtract(this.smoothPos).multiply(factor));
                return this.smoothPos;
            } else {
                this.smoothPos = target;
                return this.smoothPos;
            }
        }
    }

    private record EntityHit(Entity entity, Vec3d hitPos) {}

    private record ImpactPoint(Vec3d pos, float seconds, ItemStack icon, int entityId) {}

    private record PredictionResult(
            Vec3d[] points,
            BlockHitResult blockHit,
            Vec3d hitPos,
            Entity entityHit,
            Vec3d entityHitPos) {}

    private record ProjectileParams(double velocity, double gravity, double drag) {}

    private static enum ProjectileType {
        PEARL(0.03, 0.99, 0.8),
        PROJECTILE(0.05, 0.99, 0.6),
        ITEM(0.04, 0.98, 0.99);

        private final double gravity;
        private final double airDrag;
        private final double waterDrag;

        private ProjectileType(double gravity, double airDrag, double waterDrag) {
            this.gravity = gravity;
            this.airDrag = airDrag;
            this.waterDrag = waterDrag;
        }
    }
}
