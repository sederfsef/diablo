package diadlo.ui.clickgui.compact;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

import diadlo.module.Theme;
import diadlo.module.api.Category;
import diadlo.module.api.Module;
import diadlo.module.api.setting.Setting;
import diadlo.module.impl.misc.ClickGui;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.ui.clickgui.compact.setting.CompactGuiRenderSetting;
import diadlo.ui.clickgui.component.render.GuiRenderModePopup;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.ColorFormat;
import diadlo.utils.render.text.FontRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Environment(EnvType.CLIENT)
public class CompactGuiRender {
    private static final int TEXT_COLOR = ColorUtil.getColor(255, 255, 255, 220);
    private static final int SUBTEXT_COLOR = ColorUtil.getColor(180, 180, 180, 180);
    private static final int DIVIDER_COLOR = ColorUtil.getColor(255, 255, 255, 20);
    private static final int SEARCH_BG = ColorUtil.getColor(255, 255, 255, 12);
    private static final int SEARCH_ACTIVE_BG = ColorUtil.getColor(255, 255, 255, 22);
    private static final int LEFT_PANEL_BG = ColorUtil.getColor(15, 255);
    private static final int RIGHT_PANEL_BG = ColorUtil.getColor(15, 255);
    private static final float CPAD = 4.0F;
    private static final int COLS = 2;
    private static final int THEME_COLS = 3;
    private static final float THEME_CELL_H = 26.0F;
    private static final float THEME_CELL_GAP = 6.0F;
    private static final float THEME_ROW_GAP = 6.0F;
    private static final Map<Module, float[]> CARD_POS = new HashMap<>();
    private static final Set<Module> lastSeenModules = new HashSet<>();
    private static final Map<Theme, Animation2> THEME_SELECT_ANIMS = new HashMap<>();

    static float[] themeCellRect(int i, float cX, float cY, float cW, float scrollOff) {
        float cellW = (cW - 12.0F) / 3.0F;
        int col = i % 3;
        int row = i / 3;
        float cellX = cX + col * (cellW + 6.0F);
        float cellY = cY + row * 32.0F + scrollOff;
        return new float[] {cellX, cellY, cellW, 26.0F};
    }

    public static List<Module> getCurrentModules() {
        List<Module> base =
                !CompactGuiScreen.searchText.isEmpty()
                        ? CompactGuiScreen.getAllModulesForSearch()
                        : CompactGuiScreen.getModulesForCategory(CompactGuiScreen.selectedCategory);
        if (CompactModuleWindow.anyOpen()) {
            List<Module> out = new ArrayList<>(base);
            out.removeIf(CompactModuleWindow::isExtracted);
            return out;
        } else {
            return base;
        }
    }

    private static float[] getRightPanelBounds(float gx, float gy, float gh) {
        float px = gx + 95.0F + 8.0F;
        float py = gy + 4.0F;
        float pw = 297.0F;
        float ph = gh - 8.0F;
        return new float[] {px, py, pw, ph};
    }

    private static float getContentWidth(float panelW) {
        return panelW - 8.0F;
    }

    private static float getColumnWidth(float contentW) {
        return (contentW - 4.0F) / 2.0F;
    }

    public static float getSettingHeight(Renderer2D renderer, Setting<?> setting, float width) {
        return CompactGuiRenderSetting.getSettingHeight(renderer, setting, width);
    }

    public static void render(Renderer2D renderer, int mouseX, int mouseY, float mainAlpha) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            float sw = client.getWindow().getScaledWidth();
            float sh = client.getWindow().getScaledHeight();
            CompactGuiScreen.setGuiScaleTarget(ClickGui.guiScale.get());
            CompactGuiScreen.x = sw / 2.0F - 200.0F;
            CompactGuiScreen.y = sh / 2.0F - 135.0F;
            CompactGuiScreen.currentMouseX = (int) CompactGuiScreen.toGuiX(mouseX);
            CompactGuiScreen.currentMouseY = (int) CompactGuiScreen.toGuiY(mouseY);
            CompactGuiScreen.openAnim.update();
            CompactGuiScreen.openAnimY.update();
            CompactGuiScreen.categorySwitchAnim.update();
            CompactGuiScreen.categoryIndicatorY.update();
            CompactGuiScreen.searchAnim.update();
            CompactGuiScreen.updateModuleListTransition();
            float openVal = (float) CompactGuiScreen.openAnim.getValue();
            float openValY = (float) CompactGuiScreen.openAnimY.getValue();
            if (!(openVal < 0.01F) && !(openValY < 0.01F)) {
                float alpha = mainAlpha * openVal;
                float gx = CompactGuiScreen.x;
                float gy = CompactGuiScreen.y;
                float gw = 400.0F;
                float gh = 270.0F;
                float userScale = (float) Math.max(1.0E-4, CompactGuiScreen.guiScale);
                boolean scaled = Math.abs(userScale - 1.0F) > 1.0E-4F;
                if (scaled) {
                    renderer.pushScale(userScale, gx + gw / 2.0F, gy + gh / 2.0F);
                }

                renderer.pushScale(alpha, gx + gw / 2.0F, gy + gh / 2.0F);
                if (!ClickGui.squircleGui.get()) {
                    if (ClickGui.blurGui.get()) {
                        renderer.blur(
                                gx,
                                gy,
                                gw,
                                gh,
                                ClickGui.blurStrengthGui.get().floatValue(),
                                ClickGui.getGuiCorner(),
                                alpha);
                    }

                    renderer.gradient(
                            gx,
                            gy,
                            gw,
                            gh,
                            ClickGui.getGuiCorner(),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(
                                            Renderer2D.ColorUtil.getClientColor1(), 0.1F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(
                                            Renderer2D.ColorUtil.getClientColor2(), 0.1F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(
                                            Renderer2D.ColorUtil.getClientColor1(), 0.1F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(
                                            Renderer2D.ColorUtil.getClientColor2(), 0.1F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            true);
                    renderer.gradientOutline(
                            gx,
                            gy,
                            gw,
                            gh,
                            ClickGui.getGuiCorner(),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(Renderer2D.ColorUtil.getClientColor(), 1.0F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(Renderer2D.ColorUtil.getClientColor(), 1.0F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(ColorUtil.BLACK, (int) (0.0F * alpha)),
                            ColorUtil.multAlpha(ColorUtil.BLACK, (int) (0.0F * alpha)),
                            1.0F,
                            true);
                } else {
                    if (ClickGui.blurGui.get()) {
                        renderer.blurSquircle(
                                gx,
                                gy,
                                gw,
                                gh,
                                ClickGui.blurStrengthGui.get().floatValue(),
                                ClickGui.getGuiSquirt(),
                                BorderRadius.all(ClickGui.getGuiCorner()),
                                alpha);
                    }

                    renderer.drawSquircleGradient(
                            gx,
                            gy,
                            gw,
                            gh,
                            ClickGui.getGuiSquirt(),
                            BorderRadius.all(ClickGui.getGuiCorner()),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(
                                            Renderer2D.ColorUtil.getClientColor(), 0.08F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(
                                            Renderer2D.ColorUtil.getClientColor(), 0.08F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(Renderer2D.ColorUtil.getClientColor(), 0.1F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(Renderer2D.ColorUtil.getClientColor(), 0.1F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha));
                    renderer.drawSquircleGradientOutline(
                            gx,
                            gy,
                            gw,
                            gh,
                            ClickGui.getGuiSquirt(),
                            BorderRadius.all(ClickGui.getGuiCorner()),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(Renderer2D.ColorUtil.getClientColor(), 1.0F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(
                                    ColorUtil.multDark(Renderer2D.ColorUtil.getClientColor(), 1.0F),
                                    ClickGui.guiAlpha.get().floatValue() * alpha),
                            ColorUtil.multAlpha(ColorUtil.BLACK, (int) (0.0F * alpha)),
                            ColorUtil.multAlpha(ColorUtil.BLACK, (int) (0.0F * alpha)),
                            2.5F);
                }

                renderLeftPanel(renderer, gx, gy, gh, alpha);
                renderRightPanel(renderer, gx, gy, gh, alpha);
                CompactModuleWindow.render(
                        renderer,
                        CompactGuiScreen.currentMouseX,
                        CompactGuiScreen.currentMouseY,
                        alpha);
                renderer.popScale();
                if (scaled) {
                    renderer.popScale();
                }

                if (GuiScreen.activeModeSetting != null && GuiScreen.activeModeSetting.opened) {
                    renderer.pushAlpha(mainAlpha);
                    GuiRenderModePopup.renderModePopup(renderer, mouseX, mouseY, mainAlpha);
                    renderer.popAlpha();
                }
            }
        }
    }

    private static void renderLeftPanel(
            Renderer2D renderer, float gx, float gy, float gh, float alpha) {
        float px = gx + 4.0F;
        float py = gy + 4.0F + 25.0F;
        float pw = 100.0F;
        float ph = gh - 8.0F;
        CompactGuiScreen.searchAnim.run(
                CompactGuiScreen.searchActive ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
        float sx = px + 3.0F;
        float sy = py + 3.0F;
        float sw = 93.0F;
        float sh = 18.0F;
        int sBg =
                ColorUtil.overCol(
                        ColorUtil.getColor(255, (int) (7.0F * alpha)),
                        ColorUtil.getColor(255, (int) (12.0F * alpha)),
                        CompactGuiScreen.searchAnim.get());
        int sOutline =
                ColorUtil.overCol(
                        ColorUtil.getColor(255, (int) (11.0F * alpha)),
                        ColorUtil.getColor(255, (int) (15.0F * alpha)),
                        CompactGuiScreen.searchAnim.get());
        renderer.rect(sx, sy - 7.0F, sw, sh, 5.0F, sBg);
        renderer.rectOutline(sx, sy - 7.0F, sw, sh, 5.0F, sOutline, 0.5F);
        renderer.text(
                FontRegistry.NUC,
                sx + sw - 13.5F,
                sy + sh / 2.0F + 3.5F - 7.0F,
                14.0F,
                "n",
                ColorUtil.overCol(
                        ColorUtil.getColor(255, (int) (35.0F * alpha)),
                        ColorUtil.getColor(255, (int) (75.0F * alpha)),
                        CompactGuiScreen.searchAnim.get()));
        renderer.textCenter(
                FontRegistry.LOGO,
                px + pw / 2.0F,
                gy + 26.0F - 4.5F,
                52.0F,
                "A" + ColorFormat.color(255, 255, 255),
                new int[] {
                    Renderer2D.ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getClientColor(), (int) (255.0F * alpha)),
                    Renderer2D.ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getClientColor(), (int) (200.0F * alpha))
                },
                15.0F);
        renderer.pushClipRect(sx, sy - 7.0F, sw - 19.0F, sh);
        String displayText =
                CompactGuiScreen.searchText.isEmpty() && !CompactGuiScreen.searchActive
                        ? "Search for modules..."
                        : CompactGuiScreen.searchText;
        int sTextCol =
                ColorUtil.overCol(
                        ColorUtil.getColor(255, (int) (125.0F * alpha)),
                        ColorUtil.getColor(255, (int) (255.0F * alpha)),
                        CompactGuiScreen.searchAnim.get());
        if (CompactGuiScreen.searchActive
                && CompactGuiScreen.searchSelectAll
                && !CompactGuiScreen.searchText.isEmpty()) {
            float selW =
                    renderer.measureText(
                                    FontRegistry.MONTSERRAT, CompactGuiScreen.searchText, 12.0F)
                            .width;
            renderer.rect(
                    sx + 4.0F,
                    sy + sh / 2.0F - 7.0F - 5.5F,
                    selW + 2.0F,
                    12.0F,
                    2.0F,
                    ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getClientColor(), (int) (70.0F * alpha)));
        }

        renderer.text(
                FontRegistry.MONTSERRAT,
                sx + 5.0F,
                sy + sh / 2.0F + 3.0F - 7.0F,
                12.0F,
                displayText,
                sTextCol);
        if (CompactGuiScreen.searchActive && System.currentTimeMillis() / 500L % 2L == 0L) {
            float cx =
                    sx
                            + 5.0F
                            + renderer.measureText(
                                            FontRegistry.MONTSERRAT,
                                            CompactGuiScreen.searchText,
                                            12.0F)
                                    .width;
            renderer.text(
                    FontRegistry.MONTSERRAT,
                    cx,
                    sy + sh / 2.0F + 2.5F - 7.0F,
                    8.0F,
                    "|",
                    ColorUtil.replAlpha(TEXT_COLOR, (int) (255.0F * alpha)));
        }

        renderer.popClipRect();
        float catStartY = sy + sh + 2.5F;
        Category[] cats = Category.values();
        float indicatorY = catStartY + (float) CompactGuiScreen.categoryIndicatorY.getValue();
        int indicatorBg =
                ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor1(), (int) (20.0F * alpha));
        int indicatorBg2 =
                ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor2(), (int) (20.0F * alpha));
        int indicatorOutline =
                ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor1(), (int) (20.0F * alpha));
        int indicatorOutline2 =
                ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor2(), (int) (20.0F * alpha));
        renderer.rect(
                gx + 4.0F + 2.5F,
                gy + 4.0F + 60.0F,
                sw + 1.0F,
                110.0F,
                5.0F,
                ColorUtil.replAlpha(-1, (int) (4.0F * alpha)));
        renderer.gradientOutline(
                gx + 4.0F + 2.5F,
                gy + 4.0F + 60.0F,
                sw + 1.0F,
                110.0F,
                5.0F,
                ColorUtil.replAlpha(-1, (int) (16.0F * alpha)),
                ColorUtil.replAlpha(-1, (int) (3.0F * alpha)),
                ColorUtil.replAlpha(-1, (int) (16.0F * alpha)),
                ColorUtil.replAlpha(-1, (int) (3.0F * alpha)),
                1.0F,
                true);
        renderer.gradient(
                sx + 3.0F,
                indicatorY,
                sw - 6.0F,
                17.0F,
                4.0F,
                indicatorBg,
                indicatorBg,
                indicatorBg2,
                indicatorBg2,
                true);
        renderer.gradient(
                sx + 5.5F,
                indicatorY + 3.0F,
                3.0F,
                11.0F,
                0.9F,
                ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor1(), (int) (255.0F * alpha)),
                ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor1(), (int) (255.0F * alpha)),
                ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor2(), (int) (255.0F * alpha)),
                ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor2(), (int) (255.0F * alpha)),
                true);
        renderer.gradientOutline(
                sx + 3.0F,
                indicatorY,
                sw - 6.0F,
                17.0F,
                4.0F,
                indicatorOutline,
                indicatorOutline,
                indicatorOutline2,
                indicatorOutline2,
                1.0F,
                true);

        for (int i = 0; i < cats.length; i++) {
            Category cat = cats[i];
            Animation2 hAnim = CompactGuiScreen.getCategoryHoverAnim(cat);
            Animation2 sAnim = CompactGuiScreen.getCategorySelectAnim(cat);
            hAnim.update();
            sAnim.update();
            float cy = catStartY + CompactGuiScreen.getCategoryYOffset(i);
            int headerCol = ColorUtil.replAlpha(TEXT_COLOR, (int) (90.0F * alpha));
            if (i == 0) {
                renderer.text(
                        FontRegistry.MONTSERRAT,
                        sx + 4.0F,
                        cy - 13.0F,
                        14.0F,
                        "CATEGORIES".toUpperCase(),
                        headerCol);
            }

            boolean hov =
                    isHovered(
                            CompactGuiScreen.currentMouseX,
                            CompactGuiScreen.currentMouseY,
                            sx,
                            cy,
                            sw,
                            17.0F);
            boolean sel = CompactGuiScreen.isCategoryVisuallySelected(cat);
            hAnim.run(hov ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
            sAnim.run(sel ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT);
            float hv = (float) hAnim.getValue();
            float sv = (float) sAnim.getValue();
            int iCol =
                    ColorUtil.overCol(
                            ColorUtil.replAlpha(-1, (int) (65.0F * alpha)),
                            ColorUtil.replAlpha(
                                    Renderer2D.ColorUtil.getClientColor1(), (int) (255.0F * alpha)),
                            sv);
            int iCol2 =
                    ColorUtil.overCol(
                            ColorUtil.replAlpha(-1, (int) (65.0F * alpha)),
                            ColorUtil.replAlpha(
                                    Renderer2D.ColorUtil.getClientColor2(), (int) (255.0F * alpha)),
                            sv);
            renderer.textRight(
                    FontRegistry.MON,
                    sx + sw,
                    cy + 8.5F + 4.0F,
                    15.0F,
                    cat.getIcon() + "  ",
                    new int[] {iCol, iCol2},
                    6.0F);
            renderer.text(
                    FontRegistry.MONTSERRAT,
                    sx + 6.0F + sv * 8.0F,
                    cy + 8.5F + 3.25F,
                    12.5F,
                    cat.getName(),
                    new int[] {
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (65.0F * alpha)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor1(),
                                        (int) (255.0F * alpha)),
                                sv),
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (45.0F * alpha)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor2(),
                                        (int) (255.0F * alpha)),
                                sv)
                    },
                    5.0F);
        }
    }

    private static void renderRightPanel(
            Renderer2D renderer, float gx, float gy, float gh, float alpha) {
        float[] b = getRightPanelBounds(gx, gy, gh);
        float px = b[0];
        float py = b[1];
        float pw = b[2];
        float ph = b[3];
        List<Module> modules = getCurrentModules();
        float cX = px + 4.0F;
        float cY = py + 4.0F;
        float cW = getContentWidth(pw);
        float cH = ph - 8.0F;
        float colW = getColumnWidth(cW);
        float[] heights = new float[modules.size()];

        for (int i = 0; i < modules.size(); i++) {
            heights[i] = computeCardHeight(renderer, modules.get(i), colW);
        }

        float totalH = 0.0F;
        float[] tmpColY = new float[2];

        for (int i = 0; i < modules.size(); i++) {
            int sc = 0;

            for (int c = 1; c < 2; c++) {
                if (tmpColY[c] < tmpColY[sc]) {
                    sc = c;
                }
            }

            tmpColY[sc] += heights[i] + 4.0F;
        }

        for (int cx = 0; cx < 2; cx++) {
            if (tmpColY[cx] > totalH) {
                totalH = tmpColY[cx];
            }
        }

        CompactGuiScreen.moduleScroll.setSpeed(26.0F);
        CompactGuiScreen.moduleScroll.setMax(totalH, cH);
        boolean hov =
                isHovered(
                        CompactGuiScreen.currentMouseX,
                        CompactGuiScreen.currentMouseY,
                        px,
                        py,
                        pw,
                        ph);
        CompactGuiScreen.moduleScroll.setEnabled(hov && totalH > cH);
        CompactGuiScreen.moduleScroll.update();
        float scrollOff = CompactGuiScreen.moduleScroll.getScroll();
        float listAlpha = (float) CompactGuiScreen.moduleListAlpha.getValue();
        boolean fadingOut = CompactGuiScreen.isModuleFadingOut();
        CompactGuiScreen.scrollBarAlpha.update();
        CompactGuiScreen.scrollBarAlpha.run(
                hov && totalH > cH ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT);
        float sbAlpha = (float) CompactGuiScreen.scrollBarAlpha.getValue();
        renderer.pushClipRect((int) cX, (int) cY, (int) cW, (int) cH);
        float[] colY = new float[2];
        Module newHovered = null;
        HashSet<Module> nowSeenModules = new HashSet<>();

        for (int i = 0; i < modules.size(); i++) {
            Module mod = modules.get(i);
            float cardH = heights[i];
            int sc = 0;

            for (int cxx = 1; cxx < 2; cxx++) {
                if (colY[cxx] < colY[sc]) {
                    sc = cxx;
                }
            }

            float targetX = cX + sc * (colW + 4.0F);
            float targetYNo = cY + colY[sc];
            colY[sc] += cardH + 4.0F;
            float[] p = CARD_POS.computeIfAbsent(mod, k -> new float[] {targetX, targetYNo});
            nowSeenModules.add(mod);
            if (!lastSeenModules.contains(mod)) {
                p[0] = targetX;
                p[1] = targetYNo;
            } else {
                p[0] += (targetX - p[0]) * 0.14F;
                p[1] += (targetYNo - p[1]) * 0.14F;
            }

            float cardX = p[0];
            float cardY = p[1] + scrollOff;
            if (!(cardY + cardH < cY - 5.0F) && !(cardY > cY + cH + 5.0F)) {
                Animation2 enableAnim = CompactGuiScreen.getModuleEnableAnim(mod);
                Animation2 hoverAnim = CompactGuiScreen.getModuleHoverAnim(mod);
                enableAnim.update();
                hoverAnim.update();
                enableAnim.run(mod.enable ? 1.0 : 0.0, 0.3, Easings.QUINT_OUT);
                boolean isCardHovered =
                        isHovered(
                                CompactGuiScreen.currentMouseX,
                                CompactGuiScreen.currentMouseY,
                                cardX,
                                cardY,
                                colW,
                                cardH);
                if (isCardHovered) {
                    newHovered = mod;
                }

                hoverAnim.run(isCardHovered ? 1.0 : 0.0, 0.15, Easings.CUBIC_OUT);
                float enableVal = (float) enableAnim.getValue();
                float cardAlpha;
                float cardSlideY;
                if (fadingOut) {
                    cardAlpha = alpha * listAlpha;
                    cardSlideY = (1.0F - listAlpha) * 12.0F;
                } else {
                    float staggerA =
                            CompactGuiScreen.computeStaggerAlpha(
                                    i, CompactGuiScreen.moduleStaggerStart);
                    cardAlpha = alpha * listAlpha * staggerA;
                    cardSlideY =
                            CompactGuiScreen.computeStaggerOffset(
                                    i, 12.0F, CompactGuiScreen.moduleStaggerStart);
                }

                int bgColor =
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (7.0F * cardAlpha)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor2(),
                                        (int) (15.0F * cardAlpha)),
                                enableVal);
                int bgColor2 =
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (0.0F * cardAlpha)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor1(),
                                        (int) (35.0F * cardAlpha)),
                                enableVal);
                renderer.gradient(
                        cardX + cardSlideY,
                        cardY,
                        colW,
                        cardH,
                        6.0F,
                        bgColor,
                        bgColor,
                        bgColor2,
                        bgColor2,
                        true);
                renderer.rectOutline(
                        cardX + cardSlideY,
                        cardY,
                        colW,
                        cardH,
                        6.0F,
                        ColorUtil.replAlpha(-1, (int) (10.0F * cardAlpha)),
                        0.35F);
                renderer.pushRoundedClipRect(
                        cardX + 1.0F + cardSlideY,
                        cardY,
                        colW - 2.0F,
                        cardH - 2.0F,
                        4.0F,
                        4.0F,
                        4.0F,
                        4.0F);
                renderModuleCard(
                        renderer,
                        mod,
                        cardX + cardSlideY,
                        cardY,
                        colW,
                        cardH,
                        cardAlpha,
                        enableVal);
                renderer.popClipRect();
            }
        }

        renderer.popClipRect();
        lastSeenModules.clear();
        lastSeenModules.addAll(nowSeenModules);
        if (newHovered != CompactGuiScreen.hoveredModule) {
            CompactGuiScreen.hoveredModule = newHovered;
            if (newHovered != null) {
                CompactGuiScreen.tooltipDelay = 0.0F;
            }
        }
    }

    private static void renderModuleCard(
            Renderer2D renderer,
            Module mod,
            float cardX,
            float cardY,
            float cardW,
            float cardH,
            float alpha,
            float enableVal) {
        float pad = 5.0F;
        float cx = cardX + pad;
        float cy = cardY + pad;
        float innerW = cardW - pad * 2.0F;
        boolean hasSettings = !mod.getSettingsForGUI().isEmpty();
        int nameCol =
                ColorUtil.overCol(
                        ColorUtil.replAlpha(TEXT_COLOR, (int) (165.0F * alpha)),
                        ColorUtil.replAlpha(
                                Renderer2D.ColorUtil.getClientColor1(), (int) (255.0F * alpha)),
                        enableVal);
        int nameCol2 =
                ColorUtil.overCol(
                        ColorUtil.replAlpha(TEXT_COLOR, (int) (125.0F * alpha)),
                        ColorUtil.replAlpha(
                                Renderer2D.ColorUtil.getClientColor2(), (int) (255.0F * alpha)),
                        enableVal);
        int iconCol =
                ColorUtil.overCol(
                        ColorUtil.replAlpha(TEXT_COLOR, (int) (0.0F * alpha)),
                        ColorUtil.replAlpha(
                                Renderer2D.ColorUtil.getClientColor(), (int) (255.0F * alpha)),
                        enableVal);
        float togW = 16.0F;
        float togH = 8.0F;
        float togX = cardX + cardW - pad - togW;
        float togY = cardY + pad + 1.5F;
        int togTrackBg =
                ColorUtil.overCol(
                        ColorUtil.replAlpha(-1, (int) (24.0F * alpha)),
                        ColorUtil.replAlpha(
                                Renderer2D.ColorUtil.getClientColor(), (int) (100.0F * alpha)),
                        enableVal);
        int togTrackBg2 =
                ColorUtil.overCol(
                        ColorUtil.replAlpha(-1, (int) (24.0F * alpha)),
                        ColorUtil.replAlpha(
                                Renderer2D.ColorUtil.getClientColor(), (int) (55.0F * alpha)),
                        enableVal);
        float dotR = togH / 2.0F - 1.5F;
        float dotX = togX + 2.0F + enableVal * (togW - togH - 2.0F);
        float dotY = togY + togH / 2.0F;
        int dotCol =
                ColorUtil.overCol(
                        ColorUtil.getColor(255, (int) (50.0F * alpha)),
                        ColorUtil.getColor(255, alpha),
                        enableVal);
        int dotCol2 =
                ColorUtil.overCol(
                        ColorUtil.getColor(95, alpha), ColorUtil.getColor(195, alpha), enableVal);
        float nameMaxX = togX - 4.0F;
        renderer.text(
                FontRegistry.MONTSERRAT,
                cx + 3.0F,
                cy + 10.0F,
                14.75F,
                mod.name,
                new int[] {nameCol, nameCol2},
                0.0F,
                -0.1F);
        cy += 18.0F;
        String desc = mod.description != null ? mod.description : "";
        if (!desc.isEmpty()) {
            List<String> lines = wrapText(renderer, desc, 11.0F, innerW);
            int dCol = ColorUtil.replAlpha(SUBTEXT_COLOR, (int) (120.0F * alpha));

            for (String line : lines) {
                if (cy + 11.0F + 1.0F > cardY + cardH - pad) {
                    break;
                }

                renderer.text(
                        FontRegistry.MONTSERRAT, cx + 3.0F, cy + 11.0F - 8.5F, 11.0F, line, dCol);
                cy += 8.0F;
            }
        }

        List<Setting<?>> settings = mod.getSettingsForGUI();
        cy += 3.0F;
        renderer.rect(
                cardX - 2.0F,
                cy,
                cardW + 4.0F,
                0.5F,
                ColorUtil.overCol(
                        ColorUtil.replAlpha(-1, (int) (10.0F * alpha)),
                        ColorUtil.replAlpha(
                                Renderer2D.ColorUtil.getClientColor(), (int) (10.0F * alpha)),
                        enableVal));
        cy += 3.0F;
        String bLabel = "Module bind...";
        String bText = mod.binding ? "..." : mod.bindLabel();
        float ktw = renderer.measureText(FontRegistry.MONTSERRAT, bText, 11.0F).width;
        float bw = ktw + 7.0F;
        float bx = cardX + cardW - bw - 3.0F;
        renderer.rect(
                bx, cy + 0.75F, bw, 11.0F, 2.5F, ColorUtil.replAlpha(-1, (int) (15.0F * alpha)));
        renderer.textRight(
                FontRegistry.MONTSERRAT,
                bx + bw - 3.5F,
                cy + 8.75F,
                11.0F,
                bText,
                bText.contains("NONE")
                        ? ColorUtil.replAlpha(-1, (int) (100.0F * alpha))
                        : ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (155.0F * alpha)),
                                ColorUtil.replAlpha(-1, alpha),
                                enableVal));
        renderer.text(
                FontRegistry.MONTSERRAT,
                cx + 3.0F,
                cy + 9.0F,
                13.0F,
                bLabel,
                new int[] {
                    ColorUtil.overCol(
                            ColorUtil.replAlpha(-1, (int) (100.0F * alpha)),
                            ColorUtil.replAlpha(-1, (int) (200.0F * alpha)),
                            enableVal),
                    ColorUtil.overCol(
                            ColorUtil.replAlpha(-1, (int) (65.0F * alpha)),
                            ColorUtil.replAlpha(-1, (int) (125.0F * alpha)),
                            enableVal)
                });
        cy += 13.0F;
    }

    public static float computeCardHeight(Renderer2D renderer, Module mod, float cardW) {
        float pad = 10.0F;
        float h = pad + 18.0F;
        String desc = mod.description != null ? mod.description : "";
        if (!desc.isEmpty()) {
            List<String> lines = wrapText(renderer, desc, 11.0F, cardW - pad);
            h += lines.size() * 8.0F;
        }

        h += 19.0F;
        return Math.max(h, 32.0F);
    }

    public static boolean isHovered(
            float mouseX, float mouseY, float x, float y, float w, float h) {
        return mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
    }

    static List<String> wrapText(Renderer2D renderer, String text, float fontSize, float maxWidth) {
        List<String> result = new ArrayList<>();
        if (text != null && !text.isEmpty()) {
            String[] words = text.split(" ");
            StringBuilder current = new StringBuilder();

            for (String word : words) {
                if (current.length() == 0) {
                    current.append(word);
                } else {
                    String test = current + " " + word;
                    float w = renderer.measureText(FontRegistry.MONTSERRAT, test, fontSize).width;
                    if (w > maxWidth && current.length() > 0) {
                        result.add(current.toString());
                        current = new StringBuilder(word);
                    } else {
                        current.append(" ").append(word);
                    }
                }
            }

            if (current.length() > 0) {
                result.add(current.toString());
            }

            if (result.isEmpty()) {
                result.add("");
            }

            return result;
        } else {
            result.add("");
            return result;
        }
    }
}
