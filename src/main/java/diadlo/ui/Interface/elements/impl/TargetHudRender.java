package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;

import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.impl.combat.AttackAura;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.animation.Easings;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.ScissorUtil;
import diadlo.utils.render.font.Fonts;

import java.util.Arrays;
import java.util.Locale;

public class TargetHudRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static final ModeSetting hudStyle =
            new ModeSetting("Вид худа", "Круговой", "Круговой", "Линейный");
    public static final ModeSetting hpbar =
            new ModeSetting("Цвет здоровья", "Клиентский", "Клиентский", "Здоровье");
    public static final BooleanSetting goldhealth = new BooleanSetting("Золотые сердца", true);
    public static final BooleanSetting ontarget = new BooleanSetting("При наведении", false);
    public static final BooleanSetting armor = new BooleanSetting("Отображать броню", true);
    public static final BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static final BooleanSetting showOutcome = new BooleanSetting("WIN/LOSE/DRAW", true);
    public static final BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static final BooleanSetting blur = new BooleanSetting("Блюр", true);
    private final Dragging dragging;
    private final AnimationUtil healthAnimation = new AnimationUtil(0.0F, 6.0F, Easings.CUBIC_OUT);
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F, Easings.CUBIC_OUT);
    private final AnimationUtil absorptionAnimation =
            new AnimationUtil(0.0F, 6.0F, Easings.CUBIC_OUT);
    private final AnimationUtil widthAnimation =
            new AnimationUtil(120.0F, 15.0F, Easings.CUBIC_OUT);
    private final AnimationUtil hpTextAnimation = new AnimationUtil(1.0F, 10.0F, Easings.CUBIC_OUT);
    private String lastHpStr = null;
    private String prevHpStr = null;
    private boolean hpDecreasing = true;
    private Entity lastTarget = null;
    private float lastHurtTime = 0.0F;
    private final ItemStack[] cachedEquipment = new ItemStack[6];
    private Identifier cachedSkinTexture = null;

    public TargetHudRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(120.0F);
        dragging.setHeight(28.0F);
    }

    @Override
    public void render(EventScreen event) {
        float posX = this.dragging.getX();
        float posY = this.dragging.getY();
        Object ms = event.drawContext().getMatrices();
        LivingEntity auraTarget = AttackAura.getTarget();
        Entity target = this.determineTarget(auraTarget);
        float targetAlpha = target != null ? 1.0F : 0.0F;
        if ((target != null ? target : this.lastTarget)
                instanceof LivingEntity livingEntityToUpdate) {
            float currentHP = livingEntityToUpdate.getHealth();
            float absorption = livingEntityToUpdate.getAbsorptionAmount();
            if (target != this.lastTarget && target != null) {
                this.healthAnimation.setValue(currentHP);
                this.absorptionAnimation.setValue(absorption);
                this.lastHpStr = null;
                this.prevHpStr = null;
                this.hpTextAnimation.setValue(1.0F);
            }

            this.healthAnimation.update(currentHP);
            this.absorptionAnimation.update(absorption);
        }

        if (target instanceof LivingEntity lt) {
            ItemStack helmet = lt.getEquippedStack(EquipmentSlot.HEAD);
            ItemStack chest = lt.getEquippedStack(EquipmentSlot.CHEST);
            ItemStack legs = lt.getEquippedStack(EquipmentSlot.LEGS);
            ItemStack boots = lt.getEquippedStack(EquipmentSlot.FEET);
            ItemStack mainHand = lt.getMainHandStack();
            ItemStack offHand = lt.getOffHandStack();
            ItemStack[] items = new ItemStack[] {helmet, chest, legs, boots, mainHand, offHand};

            for (int i = 0; i < 6; i++) {
                this.cachedEquipment[i] =
                        items[i] != null && !items[i].isEmpty() ? items[i].copy() : null;
            }
        }

        this.updateAnimations(targetAlpha);
        if (this.alphaAnimation.getValue() <= 0.001F) {
            Arrays.fill(this.cachedEquipment, null);
            this.cachedSkinTexture = null;
            this.lastHpStr = null;
            this.prevHpStr = null;
            this.hpTextAnimation.setValue(1.0F);
        }

        if (this.alphaAnimation.getValue() > 0.001F) {
            this.renderTargetHud(ms, target != null ? target : this.lastTarget, posX, posY);
        }

        this.lastTarget = target != null ? target : this.lastTarget;
        this.dragging.setHeight(hudStyle.is("Линейный") ? 31.0F : 28.0F);
        this.dragging.setWidth(this.widthAnimation.getValue());
    }

    private Entity determineTarget(LivingEntity auraTarget) {
        if (ontarget.get()) {
            if (mc.currentScreen instanceof ChatScreen) {
                return mc.player;
            } else {
                HitResult ray = mc.crosshairTarget;
                if (ray != null && ray.getType() == Type.ENTITY) {
                    Entity ent = ((EntityHitResult) ray).getEntity();
                    return (Entity) (ent instanceof LivingEntity ? ent : auraTarget);
                } else {
                    return auraTarget;
                }
            }
        } else {
            return (Entity)
                    (auraTarget == null && mc.currentScreen instanceof ChatScreen
                            ? mc.player
                            : auraTarget);
        }
    }

    private void updateAnimations(float targetAlpha) {
        this.alphaAnimation.update(targetAlpha);
    }

    private void renderTargetHud(Object ms, Entity renderTarget, float posX, float posY) {
        if (renderTarget instanceof LivingEntity livingTarget) {
            float alpha = this.alphaAnimation.getValue();
            if (!(alpha <= 0.001F)) {
                float currentHurtTime =
                        livingTarget.hurtTime > 0
                                ? Math.min(
                                        0.5F,
                                        (float) livingTarget.hurtTime / livingTarget.maxHurtTime)
                                : 0.0F;
                boolean isLinear = hudStyle.is("Линейный");
                float padding = 3.5F;
                float headSize = 22.0F;
                float height = 28.0F;
                float currentHP = livingTarget.getHealth();
                float absorption = livingTarget.getAbsorptionAmount();
                float maxHP = livingTarget.getMaxHealth();
                String rawName = renderTarget.getName().getString();
                String plainName = cleanFormatting(rawName);
                String trimmedName =
                        plainName.length() > 10 ? plainName.substring(0, 10) : plainName;
                float nameRenderW = Fonts.sf_bold[13].getWidth(trimmedName);
                String donatePrefix = this.getDonatePrefix(renderTarget);
                boolean hasDonate = donatePrefix != null && !donatePrefix.isEmpty();
                float donateW = hasDonate ? Fonts.sf_bold[13].getWidth(donatePrefix) + 3.0F : 0.0F;
                float totalNameLineW = nameRenderW + donateW;
                float textX = posX + padding + headSize + 2.5F;
                float itemsW = this.getEquipmentWidth(livingTarget);
                float contentW = Math.max(totalNameLineW, itemsW);
                float circleRadius = 10.2F;
                float ringThickness = 1.65F;
                float circleRightPad = 3.5F;
                float targetWidth;
                if (isLinear) {
                    String hpValStr =
                            currentHP > 799.0F
                                    ? "???"
                                    : String.format(Locale.US, "%.1f", currentHP);
                    float hpLineW =
                            Fonts.sf_bold[12].getWidth("healt: ")
                                    + Fonts.sf_bold[12].getWidth(hpValStr);
                    if (absorption > 0.0F) {
                        String absValStr =
                                "ab:"
                                        + (absorption > 799.0F
                                                ? "???"
                                                : (absorption % 1.0F == 0.0F
                                                        ? String.valueOf((int) absorption)
                                                        : String.format(
                                                                Locale.US, "%.1f", absorption)));
                        hpLineW += 3.0F + Fonts.sf_bold[12].getWidth(absValStr);
                    }

                    targetWidth =
                            Math.max(
                                    105.0F,
                                    textX
                                            - posX
                                            + Math.max(Math.max(totalNameLineW, hpLineW), 55.0F)
                                            + 8.0F);
                } else {
                    targetWidth =
                            Math.max(
                                    90.0F,
                                    textX
                                            - posX
                                            + contentW
                                            + 2.0F
                                            + circleRadius * 2.0F
                                            + circleRightPad);
                }

                this.widthAnimation.update(targetWidth);
                float width = this.widthAnimation.getValue();
                this.dragging.setWidth(width);
                this.dragging.setHeight(height);
                int textColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT) / 255.0F * alpha);
                if (glow.get()) {
                    int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

                    for (int i = 3; i > 0; i--) {
                        float offset = i * 1.2F;
                        float glowAlpha = alpha * 0.1F / i;
                        RenderUtil.drawRoundedRectangle(
                                posX - offset,
                                posY - offset,
                                width + offset * 2.0F,
                                height + offset * 2.0F,
                                5.2F + offset * 0.5F,
                                ColorUtil.applyOpacity(glowColor, glowAlpha));
                    }
                }

                BlurUtil.drawBlurredRoundedRectangle(
                        posX,
                        posY,
                        width,
                        height,
                        5.2F,
                        alphabg.get()
                                ? ColorUtil.applyOpacity(
                                        ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                                : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                        alpha,
                        blur.get());
                float headX = posX + padding;
                float headY = posY + (height - headSize) / 2.0F;
                this.renderEntityHead(ms, renderTarget, headX, headY, headSize, textColor, alpha);
                if (currentHurtTime > 0.0F) {
                    int redAlpha = (int) (currentHurtTime * 2.0F * 80.0F * alpha);
                    RenderUtil.drawRoundedRectangle(
                            headX,
                            headY,
                            headSize,
                            headSize,
                            4.0F,
                            ColorUtil.applyOpacity(
                                    ColorUtil.getColor(255, 80, 80), redAlpha / 255.0F));
                }

                float nameY = isLinear ? posY + 5.2F : posY + 6.2F;
                Fonts.sf_bold[13].drawStringWithFadeCutoff(
                        ms, plainName, textX, nameY, textColor, 10);
                if (hasDonate) {
                    float donateX = textX + nameRenderW + 3.0F;
                    int donateColor =
                            ColorUtil.applyOpacity(
                                    ColorUtil.getColor(255, 204, 68), 0.8352941F * alpha);
                    Fonts.sf_bold[13].drawString(
                            ms, donatePrefix, (double) donateX, (double) nameY, donateColor);
                }

                if (!isLinear) {
                    float circleCX = posX + width - circleRadius - circleRightPad;
                    float circleCY = posY + height / 2.0F;
                    float itemsX = textX - 1.5F;
                    float itemsY = posY + 15.5F;
                    this.renderEquipment(ms, livingTarget, itemsX, itemsY, alpha, true);
                    this.renderRadialHealth(
                            ms,
                            livingTarget,
                            circleCX,
                            circleCY,
                            circleRadius,
                            ringThickness,
                            currentHP,
                            absorption,
                            maxHP,
                            alpha);
                } else {
                    if (armor.get()) {
                        float equipY = posY - 9.5F;
                        this.renderEquipment(ms, livingTarget, headX, equipY, alpha, false);
                    }

                    float hpTextY = posY + 14.0F;
                    String hpValStr =
                            currentHP > 799.0F
                                    ? "???"
                                    : String.format(Locale.US, "%.1f", currentHP);
                    int hpColor =
                            ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                    ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                            / 255.0F
                                            * alpha);
                    Fonts.sf_bold[12].drawString(
                            ms, "healt: ", (double) textX, (double) hpTextY, hpColor);
                    float prefixW = Fonts.sf_bold[12].getWidth("healt: ");
                    Fonts.sf_bold[12].drawString(
                            ms, hpValStr, (double) (textX + prefixW), (double) hpTextY, hpColor);
                    float hpNumW = Fonts.sf_bold[12].getWidth(hpValStr);
                    if (absorption > 0.0F) {
                        float absX = textX + prefixW + hpNumW + 3.0F;
                        String absValStr =
                                "ab:"
                                        + (absorption > 799.0F
                                                ? "???"
                                                : (absorption % 1.0F == 0.0F
                                                        ? String.valueOf((int) absorption)
                                                        : String.format(
                                                                Locale.US, "%.1f", absorption)));
                        int goldColor =
                                ColorUtil.applyOpacity(ColorUtil.getColor(255, 210, 0), alpha);
                        Fonts.sf_bold[12].drawString(
                                ms, absValStr, (double) absX, (double) hpTextY, goldColor);
                    }

                    float barY = posY + 21.0F;
                    float barW = posX + width - padding - textX;
                    float barH = 2.0F;
                    float barRadius = 1.0F;
                    int trackColor = ColorUtil.getColor(28, 28, 32);
                    RenderUtil.drawRoundedRectangle(
                            textX,
                            barY,
                            barW,
                            barH,
                            barRadius,
                            ColorUtil.applyOpacity(trackColor, 0.55F * alpha));
                    float animHP = Math.max(0.0F, this.healthAnimation.getValue());
                    float animAbs = Math.max(0.0F, this.absorptionAnimation.getValue());
                    float totalHealth = animHP + animAbs;
                    float maxScale = Math.max(maxHP, totalHealth);
                    if (maxScale <= 0.01F) {
                        maxScale = 20.0F;
                    }

                    float hpFraction = Math.min(1.0F, Math.max(0.0F, animHP / maxScale));
                    float absFraction =
                            goldhealth.get() && animAbs > 0.0F
                                    ? Math.min(
                                            1.0F - hpFraction, Math.max(0.0F, animAbs / maxScale))
                                    : 0.0F;
                    int clientHealthColor =
                            hpbar.is("Клиентский")
                                    ? ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL)
                                    : this.getHealthColor(this.healthAnimation.getValue(), maxHP);
                    if (hpFraction > 0.01F) {
                        float fillW = barW * hpFraction;
                        RenderUtil.drawRoundedRectangle(
                                textX,
                                barY,
                                fillW,
                                barH,
                                barRadius,
                                ColorUtil.applyOpacity(clientHealthColor, alpha));
                    }

                    if (absFraction > 0.01F) {
                        float absFillX = textX + barW * hpFraction;
                        float absFillW = barW * absFraction;
                        int goldenColor = ColorUtil.getColor(255, 210, 0);
                        RenderUtil.drawRoundedRectangle(
                                absFillX,
                                barY,
                                absFillW,
                                barH,
                                barRadius,
                                ColorUtil.applyOpacity(goldenColor, alpha));
                    }
                }

                this.renderOutcome(ms, posX, posY, width, height, currentHP + absorption, alpha);
            }
        }
    }

    public static String cleanFormatting(String text) {
        return text == null ? "" : text.replaceAll("(?i)[§&][0-9a-fk-or]", "").trim();
    }

    private String getDonatePrefix(Entity entity) {
        if (entity instanceof PlayerEntity player) {
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry info = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
                if (info != null && info.getDisplayName() != null) {
                    String plainTab = cleanFormatting(info.getDisplayName().getString());
                    String plainName = cleanFormatting(player.getName().getString());
                    int idx = plainTab.indexOf(plainName);
                    if (idx > 0) {
                        String plainPrefixPart = plainTab.substring(0, idx).trim();
                        if (!plainPrefixPart.isEmpty()) {
                            return plainPrefixPart;
                        }
                    }
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private void renderEquipment(
            Object ms,
            LivingEntity livingTarget,
            float startX,
            float startY,
            float alpha,
            boolean showCrosses) {
        if (armor.get()) {
            int grayColor = ColorUtil.applyOpacity(ColorUtil.getColor(128, 128, 138), alpha);
            float slotStep = 10.5F;

            for (int i = 0; i < 6; i++) {
                float curX = startX + i * slotStep;
                ItemStack item = this.cachedEquipment[i];
                if (item != null && !item.isEmpty()) {
                    RenderUtil.drawItemWithOverlay(item, curX, startY, 0.5F, alpha);
                } else if (showCrosses) {
                    Fonts.iconsminced[13].drawString(
                            ms, "h", (double) (curX + 0.5F), (double) (startY + 4.0F), grayColor);
                }
            }
        }
    }

    private float getEquipmentWidth(LivingEntity livingTarget) {
        return !armor.get() ? 0.0F : 63.0F;
    }

    private void renderEntityHead(
            Object ms,
            Entity renderTarget,
            float headX,
            float headY,
            float headSize,
            int textColor,
            float alpha) {
        if (renderTarget instanceof PlayerEntity player) {
            PlayerListEntry entry =
                    mc.getNetworkHandler() != null
                            ? mc.getNetworkHandler().getPlayerListEntry(player.getUuid())
                            : null;
            if (entry != null
                    && entry.getSkinTextures() != null
                    && entry.getSkinTextures().body() != null) {
                this.cachedSkinTexture = entry.getSkinTextures().body().texturePath();
            }

            if (this.cachedSkinTexture != null) {
                RenderUtil.drawRoundedHead(
                        this.cachedSkinTexture,
                        player,
                        headX,
                        headY,
                        headSize,
                        headSize,
                        4.0F,
                        alpha);
            } else {
                RenderUtil.drawRoundedRectangle(
                        headX,
                        headY,
                        headSize,
                        headSize,
                        4.0F,
                        ColorUtil.applyOpacity(
                                ColorUtil.getColor(30, 30, 30), (int) (200.0F * alpha)));
            }
        } else {
            RenderUtil.drawRoundedRectangle(
                    headX,
                    headY,
                    headSize,
                    headSize,
                    4.0F,
                    ColorUtil.applyOpacity(ColorUtil.getColor(30, 30, 30), (int) (200.0F * alpha)));
            float iconW = Fonts.icons[36].getWidth("N");
            float iconH = Fonts.icons[36].getHeight();
            Fonts.icons[36].drawString(
                    ms,
                    "N",
                    (double) (headX + headSize / 2.0F - iconW / 2.0F + 0.5F),
                    (double) (headY + headSize / 2.0F - iconH / 2.0F + 1.5F),
                    textColor);
        }
    }

    private void renderRadialHealth(
            Object ms,
            LivingEntity livingTarget,
            float circleCX,
            float circleCY,
            float circleRadius,
            float ringThickness,
            float currentHP,
            float absorption,
            float maxHP,
            float alpha) {
        int activeColor =
                hpbar.is("Клиентский")
                        ? ThemeEditor.getColor(ThemeSettings.MODULE_VISUAL)
                        : this.getHealthColor(this.healthAnimation.getValue(), maxHP);
        int trackColor = ColorUtil.getColor(28, 28, 32);
        RenderUtil.drawShaderCircleRing(
                circleCX, circleCY, circleRadius, ringThickness, trackColor, 0.55F * alpha);
        float animHP = Math.max(0.0F, this.healthAnimation.getValue());
        float animAbs = Math.max(0.0F, this.absorptionAnimation.getValue());
        float totalHealth = animHP + animAbs;
        float maxScale = Math.max(maxHP, totalHealth);
        if (maxScale <= 0.01F) {
            maxScale = 20.0F;
        }

        float hpFraction = Math.min(1.0F, Math.max(0.0F, animHP / maxScale));
        float absFraction =
                goldhealth.get() && animAbs > 0.0F
                        ? Math.min(1.0F - hpFraction, Math.max(0.0F, animAbs / maxScale))
                        : 0.0F;
        int goldenColor = ColorUtil.getColor(255, 210, 0);
        if (absFraction <= 0.001F && hpFraction >= 0.999F) {
            RenderUtil.drawShaderCircleRing(
                    circleCX, circleCY, circleRadius, ringThickness, activeColor, alpha);
        } else {
            float hpSweep = 360.0F * hpFraction;
            if (hpSweep > 0.0F) {
                RenderUtil.drawShaderArc(
                        circleCX,
                        circleCY,
                        circleRadius,
                        ringThickness,
                        0.0F,
                        hpSweep,
                        activeColor,
                        alpha);
            }

            float absSweep = 360.0F * absFraction;
            if (absSweep > 0.0F) {
                RenderUtil.drawShaderArc(
                        circleCX,
                        circleCY,
                        circleRadius,
                        ringThickness,
                        hpSweep,
                        absSweep,
                        goldenColor,
                        alpha);
            }
        }

        float displayHP = currentHP + absorption;
        String hpStr;
        if (displayHP > 799.0F) {
            hpStr = "???";
        } else {
            int roundedHP = (int) Math.ceil(displayHP);
            hpStr = String.valueOf(Math.max(0, roundedHP));
        }

        if (this.lastHpStr == null) {
            this.lastHpStr = hpStr;
            this.prevHpStr = hpStr;
        } else if (!this.lastHpStr.equals(hpStr)) {
            this.prevHpStr = this.lastHpStr;

            try {
                int oldVal = Integer.parseInt(this.lastHpStr);
                int newVal = Integer.parseInt(hpStr);
                this.hpDecreasing = newVal < oldVal;
            } catch (Exception var36) {
                this.hpDecreasing = true;
            }

            this.lastHpStr = hpStr;
            this.hpTextAnimation.setValue(0.0F);
        }

        this.hpTextAnimation.update(1.0F);
        float progress = this.hpTextAnimation.getValue();
        int hpTextColor;
        if (absorption > 0.0F) {
            hpTextColor = ColorUtil.applyOpacity(ColorUtil.getColor(255, 210, 0), alpha);
        } else {
            hpTextColor =
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                            ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT) / 255.0F * alpha);
        }

        float numH = Fonts.sf_bold[12].getHeight();
        float baseNumY = circleCY - numH / 2.0F + 2.5F;
        float innerR = circleRadius - ringThickness;
        ScissorUtil.start(circleCX - innerR, circleCY - innerR, innerR * 2.0F, innerR * 2.0F);
        if (!this.hpTextAnimation.isDone()
                && this.prevHpStr != null
                && !this.prevHpStr.equals(hpStr)) {
            float slideDist = 7.0F;
            float dir = this.hpDecreasing ? -1.0F : 1.0F;
            float oldY = baseNumY - dir * progress * slideDist;
            int oldColor = ColorUtil.applyOpacity(hpTextColor, (1.0F - progress) * alpha);
            float prevW = Fonts.sf_bold[12].getWidth(this.prevHpStr);
            Fonts.sf_bold[12].drawString(
                    ms,
                    this.prevHpStr,
                    (double) (circleCX - prevW / 2.0F),
                    (double) oldY,
                    oldColor);
            float newY = baseNumY + dir * (1.0F - progress) * slideDist;
            int newColor = ColorUtil.applyOpacity(hpTextColor, progress * alpha);
            float newW = Fonts.sf_bold[12].getWidth(hpStr);
            Fonts.sf_bold[12].drawString(
                    ms, hpStr, (double) (circleCX - newW / 2.0F), (double) newY, newColor);
        } else {
            float numW = Fonts.sf_bold[12].getWidth(hpStr);
            Fonts.sf_bold[12].drawString(
                    ms, hpStr, (double) (circleCX - numW / 2.0F), (double) baseNumY, hpTextColor);
        }

        ScissorUtil.end();
    }

    private int getHealthColor(float currentHP, float maxHP) {
        if (currentHP >= maxHP * 0.7F) {
            return ColorUtil.getColor(60, 220, 80);
        } else {
            return currentHP >= maxHP * 0.35F
                    ? ColorUtil.getColor(235, 180, 50)
                    : ColorUtil.getColor(240, 65, 65);
        }
    }

    private void renderOutcome(
            Object ms,
            float posX,
            float posY,
            float width,
            float height,
            float targetHP,
            float alpha) {
        if (showOutcome.get() && mc.player != null) {
            float myHP = mc.player.getHealth() + mc.player.getAbsorptionAmount();
            float diff = myHP - targetHP;
            String label;
            int color;
            if (Math.abs(diff) < 0.5F) {
                label = "DRAW";
                color = ColorUtil.applyOpacity(ColorUtil.getColor(255, 210, 0), alpha);
            } else if (diff > 0.0F) {
                label = "WIN";
                color = ColorUtil.applyOpacity(ColorUtil.getColor(80, 200, 80), alpha);
            } else {
                label = "LOSE";
                color = ColorUtil.applyOpacity(ColorUtil.getColor(210, 60, 60), alpha);
            }

            float labelW = Fonts.sf_bold[11].getWidth(label);
            float labelH = Fonts.sf_bold[11].getHeight();
            float padX = 4.0F;
            float boxW = labelW + padX * 2.0F;
            float boxH = 8.5F;
            float boxX = posX + (width - boxW) / 2.0F;
            float boxY = posY + height + 2.0F;
            BlurUtil.drawBlurredRoundedRectangle(
                    boxX,
                    boxY,
                    boxW,
                    boxH,
                    2.0F,
                    alphabg.get()
                            ? ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                            : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                    alpha,
                    blur.get());
            float textY = boxY + (boxH - labelH) / 2.0F + 2.5F;
            Fonts.sf_bold[11].drawString(ms, label, (double) (boxX + padX), (double) textY, color);
        }
    }
}
