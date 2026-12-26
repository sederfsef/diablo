package diadlo.ui.Interface.elements.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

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
import diadlo.utils.render.font.Fonts;

public class InventoryRender implements ElementRender {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static BooleanSetting showCount = new BooleanSetting("Показывать количество", false);
    public static BooleanSetting hideTitle = new BooleanSetting("Скрыть заголовок", false);
    public static BooleanSetting alphabg = new BooleanSetting("Прозрачный фон", false);
    public static BooleanSetting glow = new BooleanSetting("Свечение", false);
    public static BooleanSetting blur = new BooleanSetting("Блюр", true);
    private final Dragging dragging;
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 10.0F);
    private static final float CELL_SIZE = 14.5F;
    private static final float HEADER_HEIGHT = 14.5F;
    private static final float WIDTH = 130.5F;

    public InventoryRender(Dragging dragging) {
        this.dragging = dragging;
        dragging.setWidth(130.5F);
        dragging.setHeight(58.0F);
    }

    @Override
    public void render(EventScreen event) {
        Object ms = event.drawContext().getMatrices();
        float posX = this.dragging.getX();
        float posY = this.dragging.getY();
        this.alphaAnimation.update(1.0F);
        float alpha = this.alphaAnimation.getValue();
        if (!(alpha <= 0.01F)) {
            float headerHeight = hideTitle.get() ? 0.0F : 14.5F;
            float currentHeight = headerHeight + 43.5F;
            int bgColor =
                    alphabg.get()
                            ? ColorUtil.applyOpacity(
                                    ThemeEditor.getColor(ThemeSettings.WINDOW_BG), 0)
                            : ThemeEditor.getColor(ThemeSettings.WINDOW_BG);
            if (glow.get()) {
                int glowColor = ThemeEditor.getColor(ThemeSettings.LOGO);

                for (int i = 3; i > 0; i--) {
                    float offset = i * 1.2F;
                    float glowAlpha = alpha * 0.1F / i;
                    RenderUtil.drawRoundedRectangle(
                            posX - offset,
                            posY - offset,
                            130.5F + offset * 2.0F,
                            currentHeight + offset * 2.0F,
                            3.5F + offset * 0.5F,
                            ColorUtil.applyOpacity(glowColor, glowAlpha));
                }
            }

            BlurUtil.drawBlurredRoundedRectangle(
                    posX, posY, 130.5F, currentHeight, 3.5F, bgColor, alpha, blur.get());
            if (!hideTitle.get()) {
                int textColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.WINDOW_TEXT),
                                ThemeEditor.getAlpha(ThemeSettings.WINDOW_TEXT) / 255.0F * alpha);
                int hudIconColor =
                        ColorUtil.applyOpacity(
                                ThemeEditor.getColor(ThemeSettings.HUD_ICONS),
                                ThemeEditor.getAlpha(ThemeSettings.HUD_ICONS) / 255.0F * alpha);
                Fonts.sf_bold[14].drawString(
                        ms, "Инвентарь", (double) (posX + 3.5F), (double) (posY + 5.8F), textColor);
                float iconW = Fonts.imeni[15].getWidth("A");
                Fonts.imeni[15].drawString(
                        ms,
                        "A",
                        (double) (posX + 130.5F - 3.5F - iconW),
                        (double) (posY + 6.8F),
                        hudIconColor);
            }

            float itemScale = 0.65F;
            float itemsStartY = posY + headerHeight;
            if (mc.player != null && mc.player.getInventory() != null) {
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 9; col++) {
                        int slotIndex = 9 + row * 9 + col;
                        if (slotIndex < mc.player.getInventory().size()) {
                            ItemStack stack = mc.player.getInventory().getStack(slotIndex);
                            if (stack != null && !stack.isEmpty()) {
                                float itemX =
                                        Math.round(
                                                posX
                                                        + col * 14.5F
                                                        + (14.5F - 16.0F * itemScale) / 2.0F);
                                float itemY =
                                        Math.round(
                                                itemsStartY
                                                        + row * 14.5F
                                                        + (14.5F - 16.0F * itemScale) / 2.0F);
                                if (showCount.get()) {
                                    RenderUtil.drawItemWithOverlay(
                                            stack, itemX, itemY, itemScale, alpha);
                                } else {
                                    RenderUtil.drawItemIcon(stack, itemX, itemY, itemScale, alpha);
                                }
                            }
                        }
                    }
                }
            }

            this.dragging.setWidth(130.5F);
            this.dragging.setHeight(currentHeight);
        }
    }
}
