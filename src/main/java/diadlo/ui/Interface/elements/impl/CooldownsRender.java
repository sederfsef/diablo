package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class CooldownsRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private final Map<Item, AnimationUtil[]> itemAnimations = new HashMap<>();
    private final Map<Item, String> lastCooldownTexts = new HashMap<>();
    private final Map<Item, Float> lastCooldowns = new HashMap<>();
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    private final AnimationUtil widthAnimation = new AnimationUtil(0.0F, 15.0F);
    private final AnimationUtil heightAnimation = new AnimationUtil(0.0F, 15.0F);

    public CooldownsRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(80.0F);
        dragging.setHeight(15.0F);
    }

    @Override
    public void render(EventScreen event) {
        if (mc.player != null) {
            Object ms = event.drawContext().getMatrices();
            float posX = this.dragging.getX();
            float posY = this.dragging.getY();
            List<Item> activeItems = this.getActiveItems();
            this.alphaAnimation.update(
                    !(mc.currentScreen instanceof ChatScreen) && activeItems.isEmpty()
                            ? 0.0F
                            : 1.0F);
            float globalAlpha = this.alphaAnimation.getValue();
            if (!(globalAlpha <= 0.001F)) {
                Map<Item, Float> itemCooldowns = new HashMap<>();

                for (int i = 0; i < mc.player.getInventory().size(); i++) {
                    ItemStack itemStack = mc.player.getInventory().getStack(i);
                    if (!itemStack.isEmpty()) {
                        Item item = itemStack.getItem();
                        float cooldownSeconds =
                                mc.player
                                                .getItemCooldownManager()
                                                .getCooldownProgress(itemStack, 0.0F)
                                        * 10.0F;
                        if (mc.player.getItemCooldownManager().isCoolingDown(itemStack)) {
                            itemCooldowns.put(item, cooldownSeconds);
                            this.lastCooldownTexts.put(item, this.formatCooldown(cooldownSeconds));
                            this.lastCooldowns.put(item, cooldownSeconds);
                        }
                    }
                }

                int textColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                        / 255.0F
                                        * globalAlpha);
                List<Item> dimsItems = new ArrayList<>(activeItems);

                for (Item itm : this.itemAnimations.keySet()) {
                    if (!dimsItems.contains(itm)) {
                        dimsItems.add(itm);
                    }
                }

                float[] dimensions = this.calculateDimensions(dimsItems, itemCooldowns);
                float width = dimensions[0];
                float targetHeight = 15.0F + activeItems.size() * 10.0F;
                if (this.widthAnimation.getValue() < 10.0F) {
                    this.widthAnimation.setValue(width);
                }

                if (this.heightAnimation.getValue() < 15.0F) {
                    this.heightAnimation.setValue(targetHeight);
                }

                float renderWidth = this.widthAnimation.getValue();
                float renderHeight = this.heightAnimation.getValue();
                if (!(renderWidth <= 1.0F) && !(renderHeight <= 1.0F)) {
                    if (glow.get()) {
                        int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

                        for (int ix = 3; ix > 0; ix--) {
                            float offset = ix * 1.2F;
                            float glowAlpha = globalAlpha * 0.1F / ix;
                            RenderUtil.drawRoundedRectangle(
                                    posX - offset,
                                    posY - offset,
                                    renderWidth + offset * 2.0F,
                                    renderHeight + offset * 2.0F,
                                    3.7F + offset * 0.5F,
                                    ColorUtil.applyOpacity(glowColor, glowAlpha));
                        }
                    }

                    BlurUtil.drawBlurredRoundedRectangle(
                            posX,
                            posY,
                            renderWidth,
                            renderHeight,
                            3.7F,
                            alphabg.get()
                                    ? ColorUtil.applyOpacity(
                                            ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                                    : ThemeEditor.getColor(ThemeSettings.WINDOW_BG),
                            globalAlpha,
                            blur.get());
                    int hudIconColor =
                            ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                                    ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS)
                                            / 255.0F
                                            * globalAlpha);
                    float iconW = Fonts.iconsminced[15].getWidth("v");
                    Fonts.iconsminced[15].drawString(
                            ms,
                            "v",
                            (double) (posX + renderWidth - 3.5F - iconW),
                            (double) (posY + 6.8F),
                            hudIconColor);
                    Fonts.sf_bold[14].drawString(
                            ms,
                            "Задержки",
                            (double) (posX + 3.5F),
                            (double) (posY + 5.8F),
                            textColor);
                    float baseItemY = posY + 14.0F;
                    List<Item> toRemove = new ArrayList<>();

                    for (int ix = 0; ix < activeItems.size(); ix++) {
                        final int itemIndex = ix;
                        Item item = activeItems.get(ix);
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
                        float targetY = ix * 10;
                        anims[2].update(targetY);
                    }

                    for (Entry<Item, AnimationUtil[]> entry : this.itemAnimations.entrySet()) {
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
                                this.lastCooldownTexts.remove(itemx);
                                this.lastCooldowns.remove(itemx);
                            });
                    ScissorUtil.start(posX, posY, renderWidth, renderHeight);

                    try {
                        for (Entry<Item, AnimationUtil[]> entryx : this.itemAnimations.entrySet()) {
                            Item item = entryx.getKey();
                            AnimationUtil[] anims = entryx.getValue();
                            float itemAlpha = globalAlpha * anims[0].getValue();
                            if (!(itemAlpha <= 0.01F) || !anims[0].isDone()) {
                                float itemY = baseItemY + anims[2].getValue();
                                float cooldown = itemCooldowns.getOrDefault(item, 0.0F);
                                String nameText = new ItemStack(item).getName().getString();
                                String cooldownText =
                                        itemCooldowns.containsKey(item)
                                                ? this.formatCooldown(cooldown)
                                                : this.lastCooldownTexts.getOrDefault(item, "");
                                float cooldownWidth = Fonts.sf_bold[13].getWidth(cooldownText);
                                Identifier id = Registries.ITEM.getId(item);
                                String path = id.getPath();
                                String texturePath =
                                        "enchanted_golden_apple".equals(path)
                                                ? "golden_apple"
                                                : ("crossbow".equals(path)
                                                        ? "crossbow_arrow"
                                                        : path);
                                Identifier texture =
                                        Identifier.of(
                                                id.getNamespace(),
                                                "textures/item/" + texturePath + ".png");
                                int animatedTextColor =
                                        ColorUtil.applyOpacity(
                                                ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                                ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT)
                                                        / 255.0F
                                                        * itemAlpha);
                                int animatedHudIconColor =
                                        ColorUtil.applyOpacity(
                                                ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                                                ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS)
                                                        / 255.0F
                                                        * itemAlpha);
                                int animatedRectColor =
                                        ColorUtil.applyOpacity(
                                                ThemeEditor.getColor(ThemeSettings.SEPARATOR),
                                                ThemeEditor.getAlpha(ThemeSettings.SEPARATOR)
                                                        / 255.0F
                                                        * itemAlpha);
                                Fonts.sf_bold[13].drawString(
                                        ms,
                                        nameText,
                                        (double) (posX + 14.5F),
                                        (double) (itemY + 5.3F),
                                        animatedTextColor);
                                Fonts.sf_bold[13].drawString(
                                        ms,
                                        cooldownText,
                                        (double) (posX + renderWidth - 3.5F - cooldownWidth),
                                        (double) (itemY + 5.3F),
                                        animatedHudIconColor);
                                RenderUtil.drawMinecraftRectangle(
                                        ms,
                                        posX + 12.5F,
                                        itemY + 2.8F,
                                        0.5F,
                                        6.0F,
                                        animatedRectColor);
                                RenderUtil.drawImage2D(
                                        texture,
                                        posX + 3.5F,
                                        itemY + 2.2F,
                                        8.0F,
                                        8.0F,
                                        ColorUtil.applyOpacity(-1, itemAlpha));
                            }
                        }
                    } finally {
                        ScissorUtil.end();
                    }

                    this.heightAnimation.update(targetHeight);
                    this.widthAnimation.update(width);
                    this.dragging.setHeight(this.heightAnimation.getValue());
                    this.dragging.setWidth(this.widthAnimation.getValue());
                }
            }
        }
    }

    private List<Item> getActiveItems() {
        Set<Item> activeSet = new HashSet<>();
        if (mc.player == null) {
            return new ArrayList<>();
        } else {
            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                ItemStack itemStack = mc.player.getInventory().getStack(i);
                if (!itemStack.isEmpty()) {
                    Item item = itemStack.getItem();
                    if (mc.player.getItemCooldownManager().isCoolingDown(itemStack)) {
                        activeSet.add(item);
                    }
                }
            }

            return new ArrayList<>(activeSet);
        }
    }

    private float[] calculateDimensions(List<Item> dimsItems, Map<Item, Float> itemCooldowns) {
        float maxNameWidth = 0.0F;
        float maxCooldownWidth = 0.0F;

        for (Item item : dimsItems) {
            maxNameWidth =
                    Math.max(
                            maxNameWidth,
                            Fonts.sf_bold[13].getWidth(new ItemStack(item).getName().getString()));
            String cooldownStr =
                    itemCooldowns.containsKey(item)
                            ? this.formatCooldown(itemCooldowns.get(item))
                            : this.lastCooldownTexts.getOrDefault(item, "");
            maxCooldownWidth = Math.max(maxCooldownWidth, Fonts.sf_bold[13].getWidth(cooldownStr));
        }

        float iconW = Fonts.iconsminced[15].getWidth("v");
        float minHeaderWidth = 3.5F + Fonts.sf_bold[14].getWidth("Задержки") + 14.0F + iconW + 3.5F;
        float gap = maxCooldownWidth > 0.0F ? 3.5F : 0.0F;
        float contentWidth = 14.5F + maxNameWidth + gap + maxCooldownWidth + 3.5F;
        float width = Math.max(minHeaderWidth, contentWidth);
        return new float[] {width};
    }

    private String formatCooldown(float cooldown) {
        int totalSeconds = (int) Math.ceil(cooldown);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
