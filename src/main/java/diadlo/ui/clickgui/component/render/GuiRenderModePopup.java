package diadlo.ui.clickgui.component.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.FontRegistry;

import java.util.HashMap;

@Environment(EnvType.CLIENT)
public class GuiRenderModePopup {
    private static final float POPUP_PADDING = 4.0F;
    private static final float ITEM_H = 16.0F;
    private static final float ITEM_GAP = 1.0F;
    private static final float FONT_SIZE = 12.0F;
    private static final HashMap<String, Animation2> popupHoverAnims = new HashMap<>();

    public static void renderModePopup(
            Renderer2D renderer2D, int mouseX, int mouseY, float mainAlpha) {
        ModeSetting modeSetting = GuiScreen.activeModeSetting;
        if (modeSetting != null) {
            modeSetting.openAnimation.update();
            modeSetting.openAnimation.run(
                    modeSetting.opened ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT, true);
            float popAnim = modeSetting.openAnimation.get();
            if (!(popAnim < 0.01F)) {
                float longestW = 0.0F;

                for (String m : modeSetting.modes) {
                    float mw = renderer2D.measureText(FontRegistry.SF_MEDIUM, m, 12.0F).width;
                    if (mw > longestW) {
                        longestW = mw;
                    }
                }

                int itemCount = modeSetting.modes.size();
                float popupW = longestW + 22.0F;
                float popupH = 8.0F + itemCount * 17.0F - 1.0F;
                popupW *= popAnim;
                popupH *= popAnim;
                float popupX = GuiScreen.modePopupX;
                float popupY = GuiScreen.modePopupY;
                popupX -= popupW * (1.0F - popAnim) / 2.0F;
                popupY -= popupH * (1.0F - popAnim) / 2.0F;
                renderer2D.pushAlpha(mainAlpha * popAnim);
                int bgCol = ColorUtil.replAlpha(-1, 3570);
                int borderCol = ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), 6375);
                renderer2D.rect(
                        popupX,
                        popupY,
                        Math.max(1.0F, popupW),
                        Math.max(1.0F, popupH),
                        5.0F,
                        bgCol);
                renderer2D.rectOutline(
                        popupX,
                        popupY,
                        Math.max(1.0F, popupW),
                        Math.max(1.0F, popupH),
                        5.0F,
                        borderCol,
                        1.0F);
                renderer2D.pushClipRect(
                        popupX, popupY, Math.max(1.0F, popupW), Math.max(1.0F, popupH));

                for (int mi = 0; mi < itemCount; mi++) {
                    String mode = modeSetting.modes.get(mi);
                    boolean isSelected = mode.equals(modeSetting.currentMode);
                    float itemY = popupY + 4.0F + mi * 17.0F;
                    float itemT = Math.min(1.0F, Math.max(0.0F, (popAnim - mi * 0.06F) / 0.4F));
                    float itemEase = itemT * itemT * (3.0F - 2.0F * itemT);
                    if (!(itemEase < 0.01F)) {
                        boolean hovered =
                                GuiRenderMain.isHovered(
                                        mouseX, mouseY, popupX + 2.0F, itemY, popupW - 4.0F, 16.0F);
                        String hoverKey = "pmh_" + modeSetting.name + "_" + mi;
                        Animation2 hoverAnim =
                                popupHoverAnims.computeIfAbsent(hoverKey, k -> new Animation2());
                        hoverAnim.update();
                        hoverAnim.run(hovered ? 1.0 : 0.0, 0.15, Easings.CUBIC_OUT, true);
                        float hoverT = hoverAnim.get();
                        if (hoverT > 0.01F) {
                            int hBg = ColorUtil.replAlpha(-1, (int) (12.0F * hoverT * 255.0F));
                            renderer2D.rect(popupX + 2.0F, itemY, popupW - 4.0F, 16.0F, 3.0F, hBg);
                        }

                        if (isSelected) {
                            int selBar =
                                    ColorUtil.replAlpha(
                                            Renderer2D.ColorUtil.getClientColor(),
                                            (int) (itemEase * 200.0F * 255.0F));
                            renderer2D.rect(popupX + 2.0F, itemY + 2.0F, 2.0F, 12.0F, 1.0F, selBar);
                        }

                        int textCol;
                        if (isSelected) {
                            textCol =
                                    ColorUtil.replAlpha(
                                            Renderer2D.ColorUtil.getClientColor(),
                                            (int) (itemEase * 255.0F * 255.0F));
                        } else {
                            int a = (int) (itemEase * (120.0F + 80.0F * hoverT) * 255.0F);
                            textCol = ColorUtil.replAlpha(-1, a);
                        }

                        float tx = popupX + (isSelected ? 9 : 7);
                        renderer2D.text(
                                FontRegistry.SF_MEDIUM, tx, itemY + 4.0F, 11.5F, mode, textCol);
                        if (isSelected) {
                            renderer2D.text(
                                    FontRegistry.SF_MEDIUM,
                                    popupX + popupW - 10.0F,
                                    itemY + 4.0F,
                                    11.5F,
                                    "✓",
                                    ColorUtil.replAlpha(
                                            Renderer2D.ColorUtil.getClientColor(),
                                            (int) (itemEase * 200.0F * 255.0F)));
                        }
                    }
                }

                renderer2D.popClipRect();
                renderer2D.popAlpha();
            }
        }
    }

    public static boolean isHovered(int mouseX, int mouseY) {
        ModeSetting modeSetting = GuiScreen.activeModeSetting;
        if (modeSetting == null) {
            return false;
        } else {
            float popAnim = modeSetting.openAnimation.get();
            if (popAnim < 0.01F) {
                return false;
            } else {
                float longestW = 0.0F;

                for (String m : modeSetting.modes) {
                    float mw = 0.0F;

                    try {
                        mw = MinecraftClient.getInstance().textRenderer.getWidth(m);
                    } catch (Exception var9) {
                        mw = m.length() * 7;
                    }

                    if (mw > longestW) {
                        longestW = mw;
                    }
                }

                longestW = Math.max(longestW, 30.0F);
                float popupW = (longestW + 22.0F) * popAnim;
                float popupH = (8.0F + modeSetting.modes.size() * 17.0F - 1.0F) * popAnim;
                float popupX = GuiScreen.modePopupX;
                float popupY = GuiScreen.modePopupY;
                popupX -= popupW * (1.0F - popAnim) / 2.0F;
                popupY -= popupH * (1.0F - popAnim) / 2.0F;
                return GuiRenderMain.isHovered(mouseX, mouseY, popupX, popupY, popupW, popupH);
            }
        }
    }

    public static int getHoveredIndex(int mouseX, int mouseY) {
        if (!isHovered(mouseX, mouseY)) {
            return -1;
        } else {
            ModeSetting modeSetting = GuiScreen.activeModeSetting;
            if (modeSetting == null) {
                return -1;
            } else {
                float popAnim = modeSetting.openAnimation.get();
                if (popAnim < 0.01F) {
                    return -1;
                } else {
                    float popupY = GuiScreen.modePopupY;
                    float popupH = (8.0F + modeSetting.modes.size() * 17.0F - 1.0F) * popAnim;
                    popupY -= popupH * (1.0F - popAnim) / 2.0F;
                    popupY += 4.0F * popAnim;
                    float relativeY = mouseY - popupY;
                    int index = (int) (relativeY / (17.0F * popAnim));
                    return index >= 0 && index < modeSetting.modes.size() ? index : -1;
                }
            }
        }
    }
}
