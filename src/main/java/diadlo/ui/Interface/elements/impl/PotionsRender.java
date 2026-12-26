package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import diadlo.event.render.EventScreen;
import diadlo.managers.impl.dragmanager.Dragging;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.ui.Interface.elements.ElementRender;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.animation.AnimationUtil;
import diadlo.utils.render.BlurUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.ScissorUtil;
import diadlo.utils.render.font.Fonts;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class PotionsRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private final Map<PotionsRender.PotionItem, AnimationUtil[]> itemAnimations = new HashMap<>();
    private final Map<PotionsRender.PotionItem, String> lastDurationTexts = new HashMap<>();
    private final Map<PotionsRender.PotionItem, Integer> lastDurationTicks = new HashMap<>();
    private static final int DURATION_HIDE_TICKS = 72000;
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting badeffects = new BooleanSetting("Плохие эффекты", true);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    private final AnimationUtil widthAnimation = new AnimationUtil(0.0F, 15.0F);
    private final AnimationUtil heightAnimation = new AnimationUtil(0.0F, 15.0F);

    public PotionsRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(90.0F);
        dragging.setHeight(15.0F);
    }

    @Override
    public void render(EventScreen event) {
        if (mc.player != null) {
            Object ms = event.drawContext().getMatrices();
            float posX = this.dragging.getX();
            float posY = this.dragging.getY();
            List<PotionsRender.PotionItem> activeItems = this.getActiveItems();
            this.alphaAnimation.update(
                    !(mc.currentScreen instanceof ChatScreen) && activeItems.isEmpty()
                            ? 0.0F
                            : 1.0F);
            float globalAlpha = this.alphaAnimation.getValue();
            Map<PotionsRender.PotionItem, StatusEffectInstance> effectInstances = new HashMap<>();

            for (StatusEffectInstance instance : mc.player.getStatusEffects()) {
                PotionsRender.PotionItem item =
                        new PotionsRender.PotionItem(
                                instance.getEffectType(), instance.getAmplifier());
                effectInstances.put(item, instance);
                String durText =
                        instance.getDuration() > 72000 ? "**:**" : this.formatDuration(instance);
                this.lastDurationTexts.put(item, durText);
                this.lastDurationTicks.put(item, instance.getDuration());
            }

            int textColor =
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                            ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT) / 255.0F * globalAlpha);
            List<PotionsRender.PotionItem> dimsItems = new ArrayList<>(activeItems);
            dimsItems.addAll(this.itemAnimations.keySet());
            float[] dimensions = this.calculateDimensions(dimsItems, effectInstances);
            float width = dimensions[0];
            if (glow.get()) {
                int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

                for (int i = 3; i > 0; i--) {
                    float offset = i * 1.2F;
                    float glowAlpha = globalAlpha * 0.1F / i;
                    RenderUtil.drawRoundedRectangle(
                            posX - offset,
                            posY - offset,
                            this.widthAnimation.getValue() + offset * 2.0F,
                            this.heightAnimation.getValue() + offset * 2.0F,
                            3.7F + offset * 0.5F,
                            ColorUtil.applyOpacity(glowColor, glowAlpha));
                }
            }

            BlurUtil.drawBlurredRoundedRectangle(
                    posX,
                    posY,
                    this.widthAnimation.getValue(),
                    this.heightAnimation.getValue(),
                    5.0F,
                    alphabg.get()
                            ? ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                            : 0xA0121C20,
                    globalAlpha,
                    blur.get());
            RenderUtil.drawOutlineRectangle(posX, posY, this.widthAnimation.getValue(),
                    this.heightAnimation.getValue(), 5.0F, 0xFFB8D7D5, 65.0F * globalAlpha);
            int hudIconColor =
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                            ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS) / 255.0F * globalAlpha);
            float iconW = Fonts.iconsminced[15].getWidth("g");
            Fonts.iconsminced[15].drawString(
                    ms,
                    "g",
                    (double) (posX + this.widthAnimation.getValue() - 3.5F - iconW),
                    (double) (posY + 6.8F),
                    hudIconColor);
            Fonts.sf_bold[14].drawString(
                    ms, "Potions", (double) (posX + 3.5F), (double) (posY + 5.8F), textColor);
            float baseItemY = posY + 14.0F;
            List<PotionsRender.PotionItem> toRemove = new ArrayList<>();

            for (int i = 0; i < activeItems.size(); i++) {
                PotionsRender.PotionItem item = activeItems.get(i);
                final int itemIndex = i;
                AnimationUtil[] anims =
                        this.itemAnimations.computeIfAbsent(
                                item,
                                k ->
                                        new AnimationUtil[] {
                                            new AnimationUtil(0.0F, 10.0F),
                                            new AnimationUtil(-5.0F, 10.0F),
                                            new AnimationUtil(itemIndex * 10, 15.0F)
                                        });
                anims[0].update(1.0F);
                anims[1].update(0.0F);
                float targetY = i * 10;
                anims[2].update(targetY);
            }

            for (Entry<PotionsRender.PotionItem, AnimationUtil[]> entry :
                    this.itemAnimations.entrySet()) {
                if (!activeItems.contains(entry.getKey())) {
                    AnimationUtil[] anims = entry.getValue();
                    anims[0].update(0.0F);
                    anims[1].update(-5.0F);
                    if (anims[0].isDone() && anims[1].isDone()) {
                        toRemove.add(entry.getKey());
                    }
                }
            }

            toRemove.forEach(
                    itemx -> {
                        this.itemAnimations.remove(itemx);
                        this.lastDurationTexts.remove(itemx);
                        this.lastDurationTicks.remove(itemx);
                    });
            ScissorUtil.start(
                    posX, posY, this.widthAnimation.getValue(), this.heightAnimation.getValue());

            for (Entry<PotionsRender.PotionItem, AnimationUtil[]> entryx :
                    this.itemAnimations.entrySet()) {
                PotionsRender.PotionItem item = entryx.getKey();
                AnimationUtil[] anims = entryx.getValue();
                float itemAlpha = globalAlpha * anims[0].getValue();
                if (!(itemAlpha <= 0.01F) || !anims[0].isDone()) {
                    float itemY = baseItemY + anims[2].getValue();
                    StatusEffectInstance instance = effectInstances.get(item);
                    String nameText = item.getEffectName();
                    int durationTicks =
                            instance != null
                                    ? instance.getDuration()
                                    : this.lastDurationTicks.getOrDefault(item, 0);
                    String durationText =
                            durationTicks > 72000
                                    ? "**:**"
                                    : (instance != null
                                            ? this.formatDuration(instance)
                                            : this.lastDurationTexts.getOrDefault(item, ""));
                    boolean isLowDuration = durationTicks > 0 && durationTicks <= 120;
                    float pulseValue =
                            isLowDuration
                                    ? 0.6F
                                            + 0.4F
                                                    * (float)
                                                            Math.sin(
                                                                    System.currentTimeMillis()
                                                                            / 150.0)
                                    : 1.0F;
                    float durationWidth = Fonts.sf_bold[13].getWidth(durationText);
                    int baseColor = ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT);
                    if (((StatusEffect) item.effect.value()).getCategory()
                            == StatusEffectCategory.HARMFUL) {
                        baseColor = ColorUtil.getColor(255, 60, 60);
                    }

                    int animatedTextColor =
                            ColorUtil.applyOpacity(
                                    baseColor,
                                    ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                            / 255.0F
                                            * itemAlpha
                                            * pulseValue);
                    int animatedHudIconColor =
                            ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                                    ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS)
                                            / 255.0F
                                            * itemAlpha
                                            * pulseValue);
                    int animatedRectColor =
                            ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.SEPARATOR),
                                    ThemeEditor.getAlpha(ThemeSettings.SEPARATOR)
                                            / 255.0F
                                            * itemAlpha
                                            * pulseValue);
                    RenderUtil.drawRoundedRectangle(posX + 2.0F, itemY + 1.0F,
                            this.widthAnimation.getValue() - 4.0F, 9.0F, 3.0F,
                            ColorUtil.applyOpacity(0xFF263338, itemAlpha * 0.48F));
                    Fonts.sf_bold[13].drawString(
                            ms,
                            nameText,
                            (double) (posX + 14.5F),
                            (double) (itemY + 5.3F),
                            animatedTextColor);
                    Fonts.sf_bold[13].drawString(
                            ms,
                            durationText,
                            (double) (posX + this.widthAnimation.getValue() - 3.5F - durationWidth),
                            (double) (itemY + 5.3F),
                            animatedHudIconColor);
                    RenderUtil.drawMinecraftRectangle(
                            ms, posX + 12.5F, itemY + 2.8F, 0.5F, 6.0F, animatedRectColor);
                    RenderUtil.drawImage2D(
                            item.getTexture(),
                            posX + 3.5F,
                            itemY + 2.2F,
                            8.0F,
                            8.0F,
                            ColorUtil.applyOpacity(-1, itemAlpha * pulseValue));
                }
            }

            ScissorUtil.end();
            this.heightAnimation.update(15 + activeItems.size() * 10);
            this.widthAnimation.update(width);
            this.dragging.setHeight(this.heightAnimation.getValue());
            this.dragging.setWidth(this.widthAnimation.getValue());
        }
    }

    private String formatDuration(StatusEffectInstance instance) {
        int ticks = instance.getDuration();
        int seconds = ticks / 20;
        int m = seconds / 60;
        int s = seconds % 60;
        return String.format("%d:%02d", m, s);
    }

    private List<PotionsRender.PotionItem> getActiveItems() {
        List<PotionsRender.PotionItem> activeItems = new ArrayList<>();
        if (mc.player == null) {
            return activeItems;
        } else {
            for (StatusEffectInstance instance : mc.player.getStatusEffects()) {
                RegistryEntry<StatusEffect> effect = instance.getEffectType();
                if (badeffects.get()
                        || ((StatusEffect) effect.value()).getCategory()
                                != StatusEffectCategory.HARMFUL) {
                    activeItems.add(new PotionsRender.PotionItem(effect, instance.getAmplifier()));
                }
            }

            return activeItems;
        }
    }

    private float[] calculateDimensions(
            List<PotionsRender.PotionItem> dimsItems,
            Map<PotionsRender.PotionItem, StatusEffectInstance> effectInstances) {
        float maxNameWidth = 0.0F;
        float maxDurationWidth = 0.0F;

        for (PotionsRender.PotionItem item : dimsItems) {
            maxNameWidth = Math.max(maxNameWidth, Fonts.sf_bold[13].getWidth(item.getEffectName()));
            String duration;
            if (effectInstances.containsKey(item)) {
                duration =
                        effectInstances.get(item).getDuration() > 72000
                                ? "**:**"
                                : this.formatDuration(effectInstances.get(item));
            } else {
                duration =
                        this.lastDurationTicks.getOrDefault(item, 0) > 72000
                                ? "**:**"
                                : this.lastDurationTexts.getOrDefault(item, "");
            }

            maxDurationWidth = Math.max(maxDurationWidth, Fonts.sf_bold[13].getWidth(duration));
        }

        float iconW = Fonts.iconsminced[15].getWidth("g");
        float minHeaderWidth = 3.5F + Fonts.sf_bold[14].getWidth("Potions") + 14.0F + iconW + 3.5F;
        float gap = maxDurationWidth > 0.0F ? 3.5F : 0.0F;
        float contentWidth = 14.5F + maxNameWidth + gap + maxDurationWidth + 3.5F;
        float width = Math.max(minHeaderWidth, contentWidth);
        return new float[] {width};
    }

    private static class PotionItem {
        private final RegistryEntry<StatusEffect> effect;
        private final int amplifier;

        public PotionItem(RegistryEntry<StatusEffect> effect, int amplifier) {
            this.effect = effect;
            this.amplifier = amplifier;
        }

        public String getEffectName() {
            String rawName = ((StatusEffect) this.effect.value()).getName().getString();
            return rawName + (this.amplifier > 0 ? " " + (this.amplifier + 1) : "");
        }

        public Identifier getTexture() {
            String path = this.effect.getIdAsString().replace("minecraft:", "mob_effect/");
            return Identifier.of("minecraft", "textures/" + path + ".png");
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            } else if (o != null && this.getClass() == o.getClass()) {
                PotionsRender.PotionItem that = (PotionsRender.PotionItem) o;
                return this.amplifier == that.amplifier && this.effect.equals(that.effect);
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return 31 * this.effect.hashCode() + this.amplifier;
        }
    }
}
