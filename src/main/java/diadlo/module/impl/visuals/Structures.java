package diadlo.module.impl.visuals;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.boss.BossBar.Color;
import net.minecraft.entity.boss.BossBar.Style;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.render.EventRender3D;
import diadlo.event.render.EventScreenPre;
import diadlo.mixin.BossBarHudAccessor;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.text.TextRenderer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@IModule(
        name = "Structures",
        description = "Отображает время действия построек (трапки, пласты) и BossBar внутри них",
        category = Category.VISUALS,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Structures extends Module {
    private final ModeSetting server = new ModeSetting("Сервер", "SpookyTime", "SpookyTime");
    public final BooleanSetting world = new BooleanSetting("В мире", true);
    public final BooleanSetting bossbar = new BooleanSetting("BossBar", true);
    public final BooleanSetting boxHighlight = new BooleanSetting("Подсветка бокса", true);
    private static final List<Block> ALLOWED_BLOCKS =
            Arrays.asList(
                    Blocks.QUARTZ_BLOCK,
                    Blocks.DEAD_TUBE_CORAL_BLOCK,
                    Blocks.INFESTED_MOSSY_STONE_BRICKS,
                    Blocks.PURPUR_PILLAR,
                    Blocks.END_STONE_BRICKS,
                    Blocks.NETHER_BRICKS,
                    Blocks.GILDED_BLACKSTONE,
                    Blocks.PRISMARINE_BRICKS,
                    Blocks.ICE,
                    Blocks.NETHER_WART_BLOCK,
                    Blocks.RESPAWN_ANCHOR,
                    Blocks.NETHERITE_BLOCK,
                    Blocks.WHITE_STAINED_GLASS,
                    Blocks.BLACK_CONCRETE,
                    Blocks.POLISHED_BASALT,
                    Blocks.OBSIDIAN,
                    Blocks.CRYING_OBSIDIAN);
    private static final RenderPipeline STRUCT_LINES_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "struct_lines"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderPipeline STRUCT_QUADS_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(new Snippet[] {RenderPipelines.POSITION_COLOR_SNIPPET})
                            .withLocation(Identifier.of("diadlo", "struct_quads"))
                            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
                            .withCull(false)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withBlend(BlendFunction.LIGHTNING)
                            .build());
    private static final RenderLayer STRUCT_LINES_LAYER =
            RenderLayer.of(
                    "struct_lines",
                    RenderSetup.builder(STRUCT_LINES_PIPELINE)
                            .expectedBufferSize(2048)
                            .translucent()
                            .build());
    private static final RenderLayer STRUCT_QUADS_LAYER =
            RenderLayer.of(
                    "struct_quads",
                    RenderSetup.builder(STRUCT_QUADS_PIPELINE)
                            .expectedBufferSize(2048)
                            .translucent()
                            .build());
    private final List<Structures.ActiveStructure> activeStructures = new ArrayList<>();
    private final Set<BlockPos> pendingBlocks = new HashSet<>();
    private int settleTicks = 0;
    private BufferAllocator allocator = null;

    public Structures() {
        this.addSettings(this.server);
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (!event.isSend() && event.getPacket() != null) {
            Packet<?> packet = event.getPacket();
            if (packet instanceof BlockUpdateS2CPacket bup) {
                Block block = bup.getState().getBlock();
                if (ALLOWED_BLOCKS.contains(block)) {
                    this.pendingBlocks.add(bup.getPos());
                    this.settleTicks = 2;
                }
            } else if (packet instanceof ChunkDeltaUpdateS2CPacket delta) {
                delta.visitUpdates(
                        (pos, state) -> {
                            if (ALLOWED_BLOCKS.contains(state.getBlock())) {
                                this.pendingBlocks.add(pos.toImmutable());
                                this.settleTicks = 2;
                            }
                        });
            }
        }
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        long now = System.currentTimeMillis();
        this.activeStructures.removeIf(
                structx -> {
                    if (now >= structx.expiresAt) {
                        structx.removeBossBar();
                        return true;
                    } else {
                        return false;
                    }
                });

        for (Structures.ActiveStructure struct : this.activeStructures) {
            float remainingSeconds = Math.max(0.0F, (float) (struct.expiresAt - now) / 1000.0F);
            float progress =
                    Math.max(
                            0.0F,
                            Math.min(
                                    1.0F,
                                    (float) (struct.expiresAt - now)
                                            / (float) struct.type.getDuration()));
            if (mc.player != null
                    && struct.box.contains(mc.player.getBlockPos())
                    && this.bossbar.get()) {
                struct.updateBossBar(progress, remainingSeconds);
            } else {
                struct.removeBossBar();
            }
        }

        if (this.settleTicks > 0) {
            this.settleTicks--;
            if (this.settleTicks == 0 && !this.pendingBlocks.isEmpty()) {
                BlockBox box =
                        (BlockBox) BlockBox.encompassPositions(this.pendingBlocks).orElse(null);
                if (box != null) {
                    for (Structures.StructureType type : Structures.StructureType.values()) {
                        if (type.matches(box, this.pendingBlocks)) {
                            this.activeStructures.add(
                                    new Structures.ActiveStructure(
                                            type,
                                            box,
                                            System.currentTimeMillis() + type.getDuration()));
                            break;
                        }
                    }
                }

                this.pendingBlocks.clear();
            }
        }
    }

    @EventInit
    public void onRender2D(EventScreenPre event) {
        if (this.world.get()
                && !this.activeStructures.isEmpty()
                && mc.world != null
                && mc.player != null) {
            Renderer2D renderer = event.renderer();
            FontObject font = FontRegistry.SF_BOLD;
            float fontScale = (float) Mathf.getScaleFactor();
            long now = System.currentTimeMillis();

            for (Structures.ActiveStructure struct : this.activeStructures) {
                float remaining = Math.max(0.0F, (float) (struct.expiresAt - now) / 1000.0F);
                String timeText = String.format(Locale.US, "%.1fс", remaining);
                String titleText = struct.type.getDisplayName();
                BlockPos center = struct.box.getCenter();
                Vec3d worldPos =
                        new Vec3d(
                                center.getX() + 0.5,
                                struct.box.getMaxY() + 0.8,
                                center.getZ() + 0.5);
                Vec3d screen = Mathf.worldSpaceToScreenSpace(worldPos);
                if (!(screen.z <= 0.0)
                        && !(screen.z >= 1.0)
                        && Float.isFinite((float) screen.x)
                        && Float.isFinite((float) screen.y)) {
                    float sx = (float) screen.x * fontScale;
                    float sy = (float) screen.y * fontScale;
                    TextRenderer.TextMetrics nameMetrics =
                            renderer.measureText(font, titleText, 24.0F);
                    TextRenderer.TextMetrics timeMetrics =
                            renderer.measureText(font, timeText, 24.0F);
                    float iconSize = 14.0F;
                    float padH = 6.0F;
                    float padV = 4.0F;
                    float totalW =
                            padH
                                    + iconSize
                                    + 4.0F
                                    + nameMetrics.width
                                    + 6.0F
                                    + timeMetrics.width
                                    + padH;
                    float totalH = Math.max(iconSize, nameMetrics.height) + padV * 2.0F;
                    float tagX = sx - totalW / 2.0F;
                    float tagY = sy - totalH / 2.0F;
                    renderer.blurSquircle(
                            tagX, tagY, totalW, totalH, 5.0F, 3.0F, BorderRadius.all(5.0F), 1.0F);
                    renderer.drawSquircle(
                            tagX,
                            tagY,
                            totalW,
                            totalH,
                            3.0F,
                            BorderRadius.all(5.0F),
                            ColorUtil.getColor(0, 0, 0, 140));
                    float iconX = tagX + padH;
                    float iconY = tagY + (totalH - iconSize) / 2.0F;
                    this.drawItemIcon(
                            event.drawContext(),
                            struct.type.getItem().getDefaultStack(),
                            iconX,
                            iconY,
                            iconSize);
                    float textX = iconX + iconSize + 4.0F;
                    float textY = tagY + padV + nameMetrics.height - 2.0F;
                    int nameColor = ColorUtil.getColor(240, 240, 240, 255);
                    int timeColor = struct.type.getColor();
                    renderer.text(font, textX, textY, 24.0F, titleText, nameColor);
                    renderer.text(
                            font,
                            textX + nameMetrics.width + 6.0F,
                            textY,
                            24.0F,
                            timeText,
                            timeColor);
                }
            }
        }
    }

    private void drawItemIcon(DrawContext ctx, ItemStack stack, float px, float py, float size) {
        if (stack != null && !stack.isEmpty() && ctx != null) {
            float guiScale = (float) Mathf.getScaleFactor();
            Renderer2D r = Diadlo.getRenderer2D();
            if (r != null) {
                r.pauseForVanilla();
            }

            Matrix3x2fStack matrices = ctx.getMatrices();
            matrices.pushMatrix();
            float cx = (px + size / 2.0F) / guiScale;
            float cy = (py + size / 2.0F) / guiScale;
            matrices.translate(cx, cy);
            float sc = size / guiScale / 16.0F;
            matrices.scale(sc, sc);
            matrices.translate(-8.0F, -8.0F);

            try {
                ctx.drawItem(stack, 0, 0);
            } catch (Throwable var13) {
            }

            matrices.popMatrix();
            if (r != null) {
                r.resumeAfterVanilla();
            }
        }
    }

    @EventInit
    public void onRender3D(EventRender3D event) {
        if (this.boxHighlight.get()
                && !this.activeStructures.isEmpty()
                && mc.world != null
                && mc.player != null) {
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            MatrixStack matrices = event.getMatrixStack();
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            if (this.allocator == null) {
                this.allocator = new BufferAllocator(131072);
            }

            Immediate immediate = VertexConsumerProvider.immediate(this.allocator);

            try {
                for (Structures.ActiveStructure struct : this.activeStructures) {
                    BlockBox box = struct.box;
                    int color = struct.type.getColor();
                    this.renderBox(immediate, matrix, box, color, cameraPos);
                }

                immediate.draw();
            } catch (Exception var11) {
                if (this.allocator != null) {
                    try {
                        this.allocator.close();
                    } catch (Exception var10) {
                    }
                }

                this.allocator = null;
            }
        }
    }

    private void renderBox(
            Immediate immediate, Matrix4f matrix, BlockBox box, int color, Vec3d cameraPos) {
        double minX = box.getMinX() - cameraPos.x;
        double minY = box.getMinY() - cameraPos.y;
        double minZ = box.getMinZ() - cameraPos.z;
        double maxX = box.getMaxX() + 1 - cameraPos.x;
        double maxY = box.getMaxY() + 1 - cameraPos.y;
        double maxZ = box.getMaxZ() + 1 - cameraPos.z;
        float r = (color >> 16 & 0xFF) / 255.0F;
        float g = (color >> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;
        float fillAlpha = 0.15F;
        VertexConsumer quadBuf = immediate.getBuffer(STRUCT_QUADS_LAYER);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) minY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) minX, (float) maxY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) minZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) maxY, (float) maxZ).color(r, g, b, fillAlpha);
        quadBuf.vertex(matrix, (float) maxX, (float) minY, (float) maxZ).color(r, g, b, fillAlpha);
        VertexConsumer lineBuf = immediate.getBuffer(STRUCT_LINES_LAYER);
        float lineAlpha = 0.8F;
        float fMinX = (float) minX;
        float fMinY = (float) minY;
        float fMinZ = (float) minZ;
        float fMaxX = (float) maxX;
        float fMaxY = (float) maxY;
        float fMaxZ = (float) maxZ;
        drawLine3D(lineBuf, matrix, fMinX, fMinY, fMinZ, fMaxX, fMinY, fMinZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMaxX, fMinY, fMinZ, fMaxX, fMinY, fMaxZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMaxX, fMinY, fMaxZ, fMinX, fMinY, fMaxZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMinX, fMinY, fMaxZ, fMinX, fMinY, fMinZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMinX, fMaxY, fMinZ, fMaxX, fMaxY, fMinZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMaxX, fMaxY, fMinZ, fMaxX, fMaxY, fMaxZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMaxX, fMaxY, fMaxZ, fMinX, fMaxY, fMaxZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMinX, fMaxY, fMaxZ, fMinX, fMaxY, fMinZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMinX, fMinY, fMinZ, fMinX, fMaxY, fMinZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMaxX, fMinY, fMinZ, fMaxX, fMaxY, fMinZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMaxX, fMinY, fMaxZ, fMaxX, fMaxY, fMaxZ, r, g, b, lineAlpha);
        drawLine3D(lineBuf, matrix, fMinX, fMinY, fMaxZ, fMinX, fMaxY, fMaxZ, r, g, b, lineAlpha);
    }

    private static void drawLine3D(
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

    @Override
    public void onDisable() {
        for (Structures.ActiveStructure struct : this.activeStructures) {
            struct.removeBossBar();
        }

        this.activeStructures.clear();
        this.pendingBlocks.clear();
        this.settleTicks = 0;
        if (this.allocator != null) {
            try {
                this.allocator.close();
            } catch (Exception var3) {
            }

            this.allocator = null;
        }

        super.onDisable();
    }

    public static class ActiveStructure {
        public final Structures.StructureType type;
        public final BlockBox box;
        public final long expiresAt;
        private ClientBossBar bossBar;

        public ActiveStructure(Structures.StructureType type, BlockBox box, long expiresAt) {
            this.type = type;
            this.box = box;
            this.expiresAt = expiresAt;
        }

        public void updateBossBar(float progress, float remaining) {
            MutableText text =
                    Text.literal(
                            String.format(
                                    Locale.US,
                                    "%s — %.1f сек",
                                    this.type.getDisplayName(),
                                    remaining));
            if (Module.mc.inGameHud != null && Module.mc.inGameHud.getBossBarHud() != null) {
                BossBarHud hud = Module.mc.inGameHud.getBossBarHud();
                if (this.bossBar == null) {
                    this.bossBar =
                            new ClientBossBar(
                                    UUID.randomUUID(),
                                    text,
                                    progress,
                                    Color.WHITE,
                                    Style.PROGRESS,
                                    false,
                                    false,
                                    false);
                    ((BossBarHudAccessor) hud)
                            .getBossBars()
                            .put(this.bossBar.getUuid(), this.bossBar);
                } else {
                    this.bossBar.setName(text);
                    this.bossBar.setPercent(progress);
                }
            }
        }

        public void removeBossBar() {
            if (this.bossBar != null
                    && Module.mc.inGameHud != null
                    && Module.mc.inGameHud.getBossBarHud() != null) {
                BossBarHud hud = Module.mc.inGameHud.getBossBarHud();
                ((BossBarHudAccessor) hud).getBossBars().remove(this.bossBar.getUuid());
                this.bossBar = null;
            }
        }
    }

    public static enum StructureType {
        DRAGON_TRAPKA(
                "Драконья трапка",
                new int[][] {{7, 7, 7}, {7, 7, 6}},
                true,
                30000L,
                Items.NETHERITE_SCRAP,
                -48060),
        TRAPKA(
                "Трапка",
                new int[][] {{5, 5, 5}, {5, 5, 4}, {5, 6, 5}, {5, 6, 4}},
                true,
                15000L,
                Items.NETHERITE_SCRAP,
                -43691),
        DRAGON_PLAST(
                "Драконий пласт",
                new int[][] {{7, 7, 2}, {7, 7, 1}},
                true,
                20000L,
                Items.DRIED_KELP,
                -12276993),
        PLAST(
                "Пласт",
                new int[][] {{5, 5, 2}, {5, 5, 1}},
                true,
                20000L,
                Items.DRIED_KELP,
                -11141291),
        GARMOSHKA(
                "Пласт",
                new int[][] {{5, 5, 5}, {5, 6, 5}},
                false,
                20000L,
                Items.DRIED_KELP,
                -11141291);

        private final String displayName;
        private final int[][] dimensions;
        private final boolean hollow;
        private final long duration;
        private final Item item;
        private final int color;

        private StructureType(
                String displayName,
                int[][] dimensions,
                boolean hollow,
                long duration,
                Item item,
                int color) {
            this.displayName = displayName;
            this.dimensions = dimensions;
            this.hollow = hollow;
            this.duration = duration;
            this.item = item;
            this.color = color;
        }

        public String getDisplayName() {
            return this.displayName;
        }

        public long getDuration() {
            return this.duration;
        }

        public Item getItem() {
            return this.item;
        }

        public int getColor() {
            return this.color;
        }

        public boolean matches(BlockBox box, Set<BlockPos> positions) {
            int[] size =
                    new int[] {box.getBlockCountX(), box.getBlockCountY(), box.getBlockCountZ()};
            Arrays.sort(size);

            for (int[] dimension : this.dimensions) {
                int[] sorted = (int[]) dimension.clone();
                Arrays.sort(sorted);
                if (Arrays.equals(size, sorted)) {
                    return this.hollow
                            == positions.stream()
                                    .noneMatch(
                                            pos ->
                                                    pos.getX() > box.getMinX()
                                                            && pos.getX() < box.getMaxX()
                                                            && pos.getY() > box.getMinY()
                                                            && pos.getY() < box.getMaxY()
                                                            && pos.getZ() > box.getMinZ()
                                                            && pos.getZ() < box.getMaxZ());
                }
            }

            return false;
        }
    }
}
