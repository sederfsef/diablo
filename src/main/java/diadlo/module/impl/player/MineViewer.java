package diadlo.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

import org.joml.Matrix3x2fStack;

import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.event.render.EventScreenPre;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.text.TextRenderer;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@IModule(
        name = "MineViewer",
        description = "Показывает информацию о шахте",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class MineViewer extends Module {
    private static final String AUTO_MINE_MARKER = "авто";
    private static final String AUTO_MINE_EN_MARKER = "auto";
    private static final String AUTO_MINE_TITLE = "Авто шахта";
    private static final String NEXT_LABEL = "Следующая:";
    private static final String UNKNOWN_TEXT = "Неизвестно";
    private static final Pattern TIME_FORMAT_PATTERN =
            Pattern.compile("^\\d{1,2}:\\d{2}(:\\d{2})?.*$");
    private static final Pattern TIME_EXTRACT_PATTERN =
            Pattern.compile("\\d{1,2}:\\d{2}(:\\d{2})?");
    private static final Pattern COMMON_RARITY_PATTERN =
            Pattern.compile("(?<![\\p{L}])(?:обычная|обычный|обычное)(?![\\p{L}])");
    private static final Pattern RARE_RARITY_PATTERN =
            Pattern.compile("(?<![\\p{L}])(?:редкая|редкий|редкое)(?![\\p{L}])");
    private static final Pattern EPIC_RARITY_PATTERN =
            Pattern.compile(
                    "(?<![\\p{L}])(?:эпическая|эпический|эпическое|уникальная|уникальный|уникальное)(?![\\p{L}])");
    private static final Pattern MYTHIC_RARITY_PATTERN =
            Pattern.compile("(?<![\\p{L}])(?:мифическая|мифический|мифическое)(?![\\p{L}])");
    private static final Pattern LEGENDARY_RARITY_PATTERN =
            Pattern.compile(
                    "(?<![\\p{L}])(?:легендарная|легендарный|легендарное|божественная|божественный|божественное)(?![\\p{L}])");
    private static final double AUTO_MINE_SCAN_DISTANCE = 256.0;
    private static final float RADIUS = 8.0F;
    private static final float PAD_H = 10.0F;
    private static final float PAD_V = 8.0F;
    private static final float ICON_SIZE = 22.0F;
    private static final float ICON_GAP = 8.0F;
    private static final float TIME_SIZE = 22.0F;
    private static final float RARITY_SIZE = 18.0F;
    private static final float LINE_GAP = 2.0F;
    private static final float TOP_OFFSET = 34.0F;
    private static final float SLIDE = 20.0F;
    private final List<Entity> cachedArmorStands = new CopyOnWriteArrayList<>();
    private final ItemStack pickaxeIcon = new ItemStack(Items.DIAMOND_PICKAXE);
    private String lastFoundText = "";
    private String lastFoundLevelText = "";
    private String displayTimeText = "";
    private String displayLevelText = "";
    private float animationProgress = 0.0F;
    private float pulseProgress = 0.0F;
    private float dataSwapProgress = 1.0F;
    private boolean hasData = false;
    private long lastUpdateTime = System.currentTimeMillis();

    @Override
    public void onDisable() {
        super.onDisable();
        this.cachedArmorStands.clear();
        this.hasData = false;
        this.animationProgress = 0.0F;
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (!this.shouldRenderOverlay()) {
            this.cachedArmorStands.clear();
        } else {
            this.cachedArmorStands.clear();

            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof ArmorStandEntity && entity.hasCustomName()) {
                    String name = this.normalizeStandText(entity.getCustomName().getString());
                    if (this.isAutoMineStand(name)
                            || this.isValidTimeText(name)
                            || this.isValidLevelText(name)) {
                        this.cachedArmorStands.add(entity);
                    }
                }
            }
        }
    }

    @EventInit
    public void onRender2D(EventScreenPre event) {
        if (this.enable) {
            if (!this.shouldRenderOverlay()) {
                this.hasData = false;
                this.animationProgress = 0.0F;
            } else {
                String timeText = "";
                String levelText = "";
                boolean foundData = false;
                if (mc.world != null && mc.player != null) {
                    Entity[] entities = this.findNearestEntities();
                    if (entities[0] != null && entities[0].getCustomName() != null) {
                        timeText = entities[0].getCustomName().getString();
                        foundData = true;
                    }

                    if (entities[1] != null && entities[1].getCustomName() != null) {
                        levelText = entities[1].getCustomName().getString();
                        foundData = true;
                    }
                }

                boolean newHasData = foundData && (!timeText.isEmpty() || !levelText.isEmpty());
                if (newHasData) {
                    if (!timeText.equals(this.displayTimeText)
                            || !levelText.equals(this.displayLevelText)) {
                        this.dataSwapProgress = 0.0F;
                    }

                    this.displayTimeText = timeText;
                    this.displayLevelText = levelText;
                }

                this.hasData = newHasData;
                this.updateAnimation();
                if (this.animationProgress > 0.0F) {
                    this.drawAutoMineInfo(
                            event.renderer(),
                            event.drawContext(),
                            event.viewportWidth(),
                            (float) Mathf.getScaleFactor(),
                            this.displayTimeText,
                            this.displayLevelText);
                }

                this.lastFoundText = timeText;
                this.lastFoundLevelText = levelText;
            }
        }
    }

    private boolean shouldRenderOverlay() {
        return mc.world != null && mc.player != null && mc.currentScreen == null;
    }

    private void updateAnimation() {
        long currentTime = System.currentTimeMillis();
        float deltaTime = (float) (currentTime - this.lastUpdateTime) / 1000.0F;
        this.lastUpdateTime = currentTime;
        float animationSpeed = this.hasData ? 3.0F : 1.5F;
        this.pulseProgress = (this.pulseProgress + deltaTime) % 1000.0F;
        this.dataSwapProgress = Math.min(1.0F, this.dataSwapProgress + deltaTime * 5.5F);
        if (this.hasData) {
            this.animationProgress =
                    Math.min(1.0F, this.animationProgress + deltaTime * animationSpeed);
        } else {
            this.animationProgress =
                    Math.max(0.0F, this.animationProgress - deltaTime * animationSpeed);
        }
    }

    private float easeOutCubic(float t) {
        return 1.0F - (float) Math.pow(1.0F - t, 3.0);
    }

    private Entity[] findNearestEntities() {
        Entity anchorEntity = null;
        Entity nearestTimeEntity = null;
        Entity nearestLevelEntity = null;
        double minAnchorDistance = Double.MAX_VALUE;
        double minTimeDistance = Double.MAX_VALUE;
        double minLevelDistance = Double.MAX_VALUE;

        for (Entity entity : this.cachedArmorStands) {
            Text customNameComponent = entity.getCustomName();
            if (customNameComponent != null) {
                String customName = this.normalizeStandText(customNameComponent.getString());
                double distance =
                        entity.squaredDistanceTo(
                                mc.player.getX(), mc.player.getY(), mc.player.getZ());
                if (this.isAutoMineStand(customName) && distance < minAnchorDistance) {
                    minAnchorDistance = distance;
                    anchorEntity = entity;
                }
            }
        }

        for (Entity entityx : this.cachedArmorStands) {
            Text customNameComponent = entityx.getCustomName();
            if (customNameComponent != null) {
                String customName = this.normalizeStandText(customNameComponent.getString());
                double distance =
                        anchorEntity != null
                                ? entityx.squaredDistanceTo(
                                        anchorEntity.getX(),
                                        anchorEntity.getY(),
                                        anchorEntity.getZ())
                                : entityx.squaredDistanceTo(
                                        mc.player.getX(), mc.player.getY(), mc.player.getZ());
                if (anchorEntity == null || !(distance > 256.0)) {
                    if (this.isAutoMineStand(customName)) {
                        String inlineTime = this.extractTimeText(customName);
                        if (!inlineTime.isEmpty() && distance < minTimeDistance) {
                            minTimeDistance = distance;
                            nearestTimeEntity = entityx;
                        }

                        if (this.isValidLevelText(customName) && distance < minLevelDistance) {
                            minLevelDistance = distance;
                            nearestLevelEntity = entityx;
                        }
                    }

                    if (this.isValidTimeText(customName) && distance < minTimeDistance) {
                        minTimeDistance = distance;
                        nearestTimeEntity = entityx;
                    } else if (this.isValidLevelText(customName) && distance < minLevelDistance) {
                        minLevelDistance = distance;
                        nearestLevelEntity = entityx;
                    }
                }
            }
        }

        return new Entity[] {nearestTimeEntity, nearestLevelEntity};
    }

    private boolean isAutoMineStand(String text) {
        if (text != null && !text.isEmpty()) {
            String normalized = this.normalizeStandText(text);
            return normalized.contains("авто") || normalized.contains("auto");
        } else {
            return false;
        }
    }

    private boolean isValidTimeText(String text) {
        return text != null && !text.isEmpty()
                ? TIME_FORMAT_PATTERN.matcher(text).matches()
                        || !this.extractTimeText(text).isEmpty()
                : false;
    }

    private boolean isValidLevelText(String text) {
        if (text != null && !text.isEmpty()) {
            String normalized = this.normalizeStandText(text);
            return COMMON_RARITY_PATTERN.matcher(normalized).find()
                    || RARE_RARITY_PATTERN.matcher(normalized).find()
                    || EPIC_RARITY_PATTERN.matcher(normalized).find()
                    || MYTHIC_RARITY_PATTERN.matcher(normalized).find()
                    || LEGENDARY_RARITY_PATTERN.matcher(normalized).find();
        } else {
            return false;
        }
    }

    private void drawAutoMineInfo(
            Renderer2D renderer,
            DrawContext drawContext,
            int vw,
            float guiScale,
            String timeText,
            String levelText) {
        float easedProgress = this.easeOutCubic(this.animationProgress);
        float pulse = (float) (Math.sin(this.pulseProgress * 4.2F) * 0.5 + 0.5);
        String displayTime = this.cleanTimeText(timeText);
        String rarityText = this.cleanRarityText(levelText);
        MineViewer.RarityStyle rarity = this.getRarityStyle(rarityText);
        String safeTime = displayTime.isEmpty() ? "--:--" : displayTime;
        TextRenderer.TextMetrics mT = renderer.measureText(FontRegistry.SF_BOLD, safeTime, 22.0F);
        TextRenderer.TextMetrics mR = renderer.measureText(FontRegistry.SF_BOLD, rarityText, 18.0F);
        float textWidth = Math.max(mT.width, mR.width);
        float contentH = mT.height + 2.0F + mR.height;
        float cardW = 40.0F + textWidth + 10.0F;
        float cardH = Math.max(22.0F, contentH) + 16.0F;
        float cardX = vw / 2.0F - cardW / 2.0F;
        float cardY = 34.0F - (1.0F - easedProgress) * 20.0F;
        int alpha = (int) (255.0F * easedProgress);
        int bgAlpha = (int) (166.0F * easedProgress);
        renderer.blur(cardX, cardY, cardW, cardH, 6.0F, 8.0F, easedProgress);
        renderer.drawSquircle(
                cardX,
                cardY,
                cardW,
                cardH,
                3.0F,
                BorderRadius.all(8.0F),
                ColorUtil.getColor(25, 25, 30, bgAlpha));
        float iconX = cardX + 10.0F;
        float iconY = cardY + (cardH - 22.0F) / 2.0F;
        renderer.pauseForVanilla();
        this.drawItemIcon(drawContext, this.pickaxeIcon, iconX, iconY, 22.0F, guiScale);
        renderer.resumeAfterVanilla();
        float textX = cardX + 10.0F + 22.0F + 8.0F;
        float blockTop = cardY + (cardH - contentH) / 2.0F;
        float timeBaseline = blockTop + mT.height;
        float rarityBaseline = blockTop + mT.height + 2.0F + mR.height;
        this.drawSoftText(
                renderer,
                safeTime,
                textX,
                timeBaseline,
                ColorUtil.getColor(224, 230, 244, alpha),
                22.0F);
        this.drawRarityText(
                renderer, rarityText, textX, rarityBaseline, rarity, alpha, pulse, 18.0F);
        renderer.drawSquircleOutline(
                cardX,
                cardY,
                cardW,
                cardH,
                3.0F,
                BorderRadius.all(8.0F),
                ColorUtil.getColor(255, 255, 255, (int) (18.0F * easedProgress)),
                0.7F);
        renderer.drawSquircleOutline(
                cardX + 0.5F,
                cardY + 0.5F,
                cardW - 1.0F,
                cardH - 1.0F,
                3.0F,
                BorderRadius.all(7.5F),
                ColorUtil.replAlpha(
                        Renderer2D.ColorUtil.getClientColor(), (int) (14.0F * easedProgress)),
                0.5F);
    }

    private void drawItemIcon(
            DrawContext drawContext,
            ItemStack stack,
            float x,
            float y,
            float size,
            float guiScale) {
        float s = size / (16.0F * guiScale);
        Matrix3x2fStack matrices = drawContext.getMatrices();
        matrices.pushMatrix();
        matrices.translate(x / guiScale, y / guiScale);
        matrices.scale(s, s);
        drawContext.drawItem(stack, 0, 0);
        matrices.popMatrix();
    }

    private String normalizeStandText(String text) {
        return text == null
                ? ""
                : text.replaceAll("§[0-9A-FK-ORa-fk-or]", "")
                        .replace('ё', 'е')
                        .toLowerCase(Locale.ROOT)
                        .trim();
    }

    private String extractTimeText(String text) {
        Matcher matcher = TIME_EXTRACT_PATTERN.matcher(text == null ? "" : text);
        return matcher.find() ? matcher.group() : "";
    }

    private String cleanTimeText(String text) {
        return this.extractTimeText(this.normalizeStandText(text));
    }

    private String cleanRarityText(String text) {
        String cleaned = text == null ? "" : text.replaceAll("§[0-9A-FK-ORa-fk-or]", "").trim();
        cleaned =
                cleaned.replaceAll("(?iu)авто\\s*-?\\s*шахт[а-я]*", "")
                        .replaceAll("(?iu)авто", "")
                        .replaceAll("(?iu)\\bauto\\b", "")
                        .replace("Авто шахта", "")
                        .replace("Следующая:", "")
                        .replace(":", "")
                        .trim();
        return cleaned.isEmpty() ? "Неизвестно" : cleaned;
    }

    private MineViewer.RarityStyle getRarityStyle(String text) {
        String lower = this.normalizeStandText(text);
        if (LEGENDARY_RARITY_PATTERN.matcher(lower).find()) {
            return new MineViewer.RarityStyle(
                    ColorUtil.getColor(255, 182, 72, 255), ColorUtil.getColor(255, 226, 126, 255));
        } else if (MYTHIC_RARITY_PATTERN.matcher(lower).find()) {
            return new MineViewer.RarityStyle(
                    ColorUtil.getColor(205, 92, 255, 255), ColorUtil.getColor(255, 128, 232, 255));
        } else if (EPIC_RARITY_PATTERN.matcher(lower).find()) {
            return new MineViewer.RarityStyle(
                    ColorUtil.getColor(120, 108, 255, 255), ColorUtil.getColor(94, 205, 255, 255));
        } else if (RARE_RARITY_PATTERN.matcher(lower).find()) {
            return new MineViewer.RarityStyle(
                    ColorUtil.getColor(74, 160, 255, 255), ColorUtil.getColor(91, 232, 255, 255));
        } else {
            return COMMON_RARITY_PATTERN.matcher(lower).find()
                    ? new MineViewer.RarityStyle(
                            ColorUtil.getColor(132, 215, 144, 255),
                            ColorUtil.getColor(192, 255, 172, 255))
                    : new MineViewer.RarityStyle(
                            ColorUtil.getColor(180, 188, 204, 255),
                            ColorUtil.getColor(235, 240, 255, 255));
        }
    }

    private void drawSoftText(
            Renderer2D renderer, String text, float x, float baseline, int color, float size) {
        int a = color >>> 24 & 0xFF;
        int shadowColor = ColorUtil.getColor(0, 0, 0, (int) (a * 0.42F));
        renderer.text(FontRegistry.SF_BOLD, x + 0.6F, baseline + 0.8F, size, text, shadowColor);
        renderer.text(FontRegistry.SF_BOLD, x, baseline, size, text, color);
    }

    private void drawRarityText(
            Renderer2D renderer,
            String text,
            float x,
            float baseline,
            MineViewer.RarityStyle rarity,
            int alpha,
            float pulse,
            float size) {
        float cursorX = x;
        int shadow = ColorUtil.getColor(0, 0, 0, (int) (alpha * 0.38F));

        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            float wave = (float) (Math.sin(this.pulseProgress * 5.5F + i * 0.52F) * 0.5 + 0.5);
            int color =
                    interpolateColor(
                            rarity.mainColor,
                            rarity.lightColor,
                            Math.min(1.0F, wave * 0.85F + pulse * 0.15F));
            color = ColorUtil.replAlpha(color, alpha);
            renderer.text(FontRegistry.SF_BOLD, cursorX + 0.5F, baseline + 0.8F, size, ch, shadow);
            renderer.text(FontRegistry.SF_BOLD, cursorX, baseline, size, ch, color);
            cursorX += renderer.measureText(FontRegistry.SF_BOLD, ch, size).width;
        }
    }

    private static int interpolateColor(int a, int b, float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        int aa = a >>> 24 & 0xFF;
        int ar = a >>> 16 & 0xFF;
        int ag = a >>> 8 & 0xFF;
        int ab = a & 0xFF;
        int ba = b >>> 24 & 0xFF;
        int br = b >>> 16 & 0xFF;
        int bg = b >>> 8 & 0xFF;
        int bb = b & 0xFF;
        return (int) (aa + (ba - aa) * t) << 24
                | (int) (ar + (br - ar) * t) << 16
                | (int) (ag + (bg - ag) * t) << 8
                | (int) (ab + (bb - ab) * t);
    }

    private static final class RarityStyle {
        final int mainColor;
        final int lightColor;

        RarityStyle(int mainColor, int lightColor) {
            this.mainColor = mainColor;
            this.lightColor = lightColor;
        }
    }
}
