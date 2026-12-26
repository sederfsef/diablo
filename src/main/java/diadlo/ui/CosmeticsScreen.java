package diadlo.ui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import diadlo.Diadlo;
import diadlo.cosmetic.CosmeticCategory;
import diadlo.cosmetic.CosmeticItem;
import diadlo.cosmetic.CosmeticRegistry;
import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.render.RenderEvent;
import diadlo.module.impl.misc.ClickGui;
import diadlo.module.impl.visuals.Cosmetics;
import diadlo.module.impl.visuals.ItemReplacer;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class CosmeticsScreen extends Screen {
    public static final float WINDOW_WIDTH = 460.0F;
    public static final float WINDOW_HEIGHT = 315.0F;
    public static final float CORNER_RADIUS = 12.0F;
    public static final int WINDOW_COLOR = -1525017066;
    public static final int OUTLINE_COLOR = 872415231;
    public static final int SEPARATOR_COLOR = 822083583;
    public static final int ICON_COLOR = -1392791890;
    public static final int SIDEBAR_BG_COLOR = 0;
    public static final int SIDEBAR_SEPARATOR_COLOR = 587202559;
    public static final int BOX_BG_COLOR = 0xD52B3140;
    public static final int BOX_OUTLINE_COLOR = 587202559;
    private float windowX = -1.0F;
    private float windowY = -1.0F;
    private boolean isDragging = false;
    private float dragOffsetX = 0.0F;
    private float dragOffsetY = 0.0F;
    private int selectedTab = 0;
    private final float[] tabAnimations = new float[6];
    private final float[] bottomBoxAnimations = new float[2];
    private float topRightBoxAnim = 0.0F;
    private int selectedCard = -1;
    private final float[] cardAnimations = new float[4];
    private float swordScrollY = 0.0F;
    private float targetSwordScrollY = 0.0F;
    private float maxSwordScroll = 0.0F;
    private final float[] swordAnimations = new float[ItemReplacer.SWORD_VARIANTS.length];
    private float maceScrollY = 0.0F;
    private float targetMaceScrollY = 0.0F;
    private float maxMaceScroll = 0.0F;
    private final float[] maceAnimations = new float[ItemReplacer.SWORD_VARIANTS.length];
    private final float[] cosmeticScrollY = new float[4];
    private final float[] cosmeticTargetScrollY = new float[4];
    private final float[] cosmeticMaxScroll = new float[4];
    private final float[] cosmeticCardAnimations = new float[256];
    private final float[] cardYaw = new float[256];
    private final float[] cardPitch = new float[256];
    private int activeRotatingCard = -1;
    private float lastDragMouseX = 0.0F;
    private float lastDragMouseY = 0.0F;
    private final float[] searchCardAnimations = new float[256];
    private final float[] searchCardYaw = new float[256];
    private final float[] searchCardPitch = new float[256];
    private boolean searchFocused = false;
    private String searchQuery = "";
    private float searchScrollY = 0.0F;
    private float targetSearchScrollY = 0.0F;
    private float maxSearchScroll = 0.0F;
    private long lastFrameTime = 0L;
    private static volatile boolean eventRegistered = false;

    private List<CosmeticsScreen.SearchResult> getSearchResults() {
        List<CosmeticsScreen.SearchResult> results = new ArrayList<>();
        if (this.searchQuery != null && !this.searchQuery.trim().isEmpty()) {
            String q = this.searchQuery.trim().toLowerCase();
            CosmeticRegistry reg = CosmeticRegistry.getInstance();

            for (CosmeticCategory cat : CosmeticCategory.values()) {
                List<CosmeticItem> items = reg.getByCategory(cat);
                if (items != null) {
                    for (CosmeticItem item : items) {
                        if (item.getLabel().toLowerCase().contains(q)
                                || item.getId().toLowerCase().contains(q)) {
                            results.add(new CosmeticsScreen.SearchResult(cat, item));
                        }
                    }
                }
            }

            ItemReplacer.SwordVariant[] swords = ItemReplacer.SWORD_VARIANTS;

            for (int i = 0; i < swords.length; i++) {
                if (swords[i].label.toLowerCase().contains(q)) {
                    results.add(new CosmeticsScreen.SearchResult(swords[i], i));
                }
            }

            return results;
        } else {
            return results;
        }
    }

    public CosmeticsScreen() {
        super(Text.literal("Косметика"));
        registerRenderHandler();
        PlayerPreviewRenderer.clearCache();
    }

    private static void registerRenderHandler() {
        if (!eventRegistered) {
            eventRegistered = true;
            EventManager.register(
                    new Object() {
                        @EventInit
                        public void onRender(RenderEvent event) {
                            if (event.client() != null
                                    && event.client().currentScreen
                                            instanceof CosmeticsScreen screen) {
                                screen.renderWindow(event.renderer());
                            }
                        }
                    });
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    private static float wrapYaw(float yaw) {
        float f = yaw % 360.0F;
        if (f > 180.0F) {
            f -= 360.0F;
        }

        if (f < -180.0F) {
            f += 360.0F;
        }

        return f;
    }

    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    public void renderWindow(Renderer2D r) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float guiScale = mc.getWindow().getScaleFactor();
            if (guiScale <= 0.01F) {
                guiScale = 1.0F;
            }

            float sw = mc.getWindow().getScaledWidth();
            float sh = mc.getWindow().getScaledHeight();
            if (this.windowX < 0.0F || this.windowY < 0.0F) {
                this.windowX = (sw - 460.0F) / 2.0F;
                this.windowY = (sh - 315.0F) / 2.0F;
            }

            r.pushScale(guiScale, 0.0F, 0.0F);
            float x = this.windowX;
            float y = this.windowY;
            float w = 460.0F;
            float h = 315.0F;
            long now = System.currentTimeMillis();
            float deltaSec =
                    this.lastFrameTime > 0L
                            ? Math.min((float) (now - this.lastFrameTime) / 1000.0F, 0.1F)
                            : 0.016F;
            this.lastFrameTime = now;
            int hudIconColor = ThemeEditor.getColor(ThemeSettings.HUD_ICONS);
            int wIconR = hudIconColor >> 16 & 0xFF;
            int wIconG = hudIconColor >> 8 & 0xFF;
            int wIconB = hudIconColor & 0xFF;
            int lightRedR = 255;
            int lightRedG = 95;
            int lightRedB = 95;
            r.drawSquircleShadow(
                    x,
                    y,
                    w,
                    h,
                    0.0F,
                    BorderRadius.all(8.0F),
                    16.0F,
                    2.0F,
                    ColorUtil.getColor(0, 0, 0, 140));
            if (ClickGui.blurHud.get()) {
                float blurStrength = ClickGui.blurStrengthHud.get().floatValue();
                r.blurSquircle(x, y, w, h, blurStrength, 0.0F, BorderRadius.all(8.0F), 1.0F);
            }

            int windowBg = 0xF0171B25;
            r.drawSquircle(x, y, w, h, 0.0F, BorderRadius.all(8.0F), windowBg);
            r.drawOutlineRectangle(x, y, w, h, 12.0F, 0.8F, ThemeEditor.getColor(ThemeSettings.LOGO));
            r.rect(x + 5, y + 34, 3, h - 44, 1.5F, ThemeEditor.getColor(ThemeSettings.LOGO));
            float textX = x + 12.0F;
            float textY = y + 8.0F + 10.0F;
            String title = "Diadlo Studio";
            int textColor = ColorUtil.getColor(255, 255, 255, 205);
            r.text(FontRegistry.SF_MEDIUM, textX, textY, 24.0F, title, textColor);
            float textWidth = r.measureText(FontRegistry.SF_MEDIUM, title, 24.0F).width;
            float iconSize = 46.0F;
            float iconX = textX + textWidth + 8.0F;
            float iconY = textY + 3.5F;
            r.text(FontRegistry.ICONWATER, iconX, iconY, iconSize, "W", hudIconColor);
            float sidebarWidth = 115.0F;
            float verticalLineX = x + sidebarWidth;
            float horizontalLineY = y + 28.0F;
            float lineThickness = 0.3F;
            r.rect(verticalLineX, y, lineThickness, h, 0.0F, 822083583);
            r.rect(x, horizontalLineY, w, lineThickness, 0.0F, 822083583);
            float mx = (float) (mc.mouse.getX() / guiScale);
            float my = (float) (mc.mouse.getY() / guiScale);
            boolean inSearchMode = !this.searchQuery.trim().isEmpty();
            float topRightBoxW = 76.0F;
            float topRightBoxH = 18.0F;
            float topRightBoxX = x + w - topRightBoxW - 10.0F;
            float topRightBoxY = y + (horizontalLineY - y - topRightBoxH) / 2.0F;
            float topRightRounding = 4.0F;
            boolean trHovered =
                    mx >= topRightBoxX
                            && mx <= topRightBoxX + topRightBoxW
                            && my >= topRightBoxY
                            && my <= topRightBoxY + topRightBoxH;
            float targetTRAnim = this.searchFocused ? 1.0F : (trHovered ? 0.38F : 0.0F);
            this.topRightBoxAnim =
                    this.topRightBoxAnim
                            + (targetTRAnim - this.topRightBoxAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            float trAnim = this.topRightBoxAnim;
            int trOutlineColor =
                    ColorUtil.getOverallColorFrom(
                            587202559, ColorUtil.getColor(wIconR, wIconG, wIconB, 220), trAnim);
            float trThickness = 0.3F + 0.2F * trAnim;
            if (trAnim > 0.01F) {
                r.drawSquircle(
                        topRightBoxX,
                        topRightBoxY,
                        topRightBoxW,
                        topRightBoxH,
                        0.0F,
                        BorderRadius.all(topRightRounding),
                        ColorUtil.getColor(wIconR, wIconG, wIconB, (int) (22.0F * trAnim)));
            }

            r.drawOutlineRectangle(
                    topRightBoxX,
                    topRightBoxY,
                    topRightBoxW,
                    topRightBoxH,
                    topRightRounding,
                    trThickness,
                    trOutlineColor);
            int trIconColor =
                    ColorUtil.getOverallColorFrom(
                            1224736767, ColorUtil.getColor(wIconR, wIconG, wIconB, 255), trAnim);
            if (FontRegistry.ICONSMINCED != null) {
                float sIconSize = 20.5F;
                float sIconX = topRightBoxX + 4.5F;
                float sIconY = topRightBoxY + topRightBoxH / 2.0F + 4.1F;
                r.text(FontRegistry.ICONSMINCED, sIconX, sIconY, sIconSize, "l", trIconColor);
            }

            FontObject searchFont =
                    FontRegistry.DELTA_SF_REGULAR != null
                            ? FontRegistry.DELTA_SF_REGULAR
                            : FontRegistry.SF_MEDIUM;
            float sTextX = topRightBoxX + 22.5F;
            float sTextY = topRightBoxY + topRightBoxH / 2.0F + 2.5F;
            float queryWidth = 0.0F;
            if (this.searchQuery.isEmpty()) {
                int placeholderColor = ColorUtil.getOverallColorFrom(956301311, 1711276031, trAnim);
                r.text(searchFont, sTextX, sTextY, 13.0F, "Поиск...", placeholderColor);
            } else {
                String queryText = this.searchQuery;
                float maxTextW = topRightBoxW - 27.0F;
                if (r.measureText(searchFont, queryText, 13.0F).width > maxTextW) {
                    while (queryText.length() > 1
                            && r.measureText(searchFont, queryText, 13.0F).width > maxTextW) {
                        queryText = queryText.substring(1);
                    }
                }

                queryWidth = r.measureText(searchFont, queryText, 13.0F).width;
                int queryColor = ColorUtil.getColor(255, 255, 255, 230);
                r.text(searchFont, sTextX, sTextY, 13.0F, queryText, queryColor);
            }

            if (this.searchFocused && !this.searchQuery.isEmpty()) {
                float cursorPulse =
                        (float) (Math.sin(System.currentTimeMillis() / 160.0) * 0.5 + 0.5);
                if (cursorPulse > 0.04F) {
                    int cursorColor =
                            ColorUtil.getColor(255, 255, 255, (int) (235.0F * cursorPulse));
                    float curX = sTextX + queryWidth + 1.0F;
                    float curY = sTextY + 1.0F;
                    r.text(searchFont, curX, curY, 13.0F, "_", cursorColor);
                }
            }

            String[] tabNames =
                    new String[] {"Крылья", "На спину", "На голову", "Питомцы", "Мечи", "Мейсы"};
            String[] tabIcons = new String[] {"D", "E", "C", "A", "B", "A"};
            float tabW = 82.0F;
            float tabStartX = x + 10.0F;
            float tabH = 19.0F;
            float tabGap = 4.0F;
            float extraSectionGap = 35.0F;
            float tabStartY = horizontalLineY + 22.0F;
            float tabRounding = 4.0F;
            int sectionHeaderColor = 956301311;
            r.text(
                    FontRegistry.DELTA_SF_REGULAR != null
                            ? FontRegistry.DELTA_SF_REGULAR
                            : FontRegistry.SF_MEDIUM,
                    tabStartX + 2.0F,
                    tabStartY - 6.0F,
                    11.5F,
                    "КОСМЕТИКА",
                    sectionHeaderColor);
            float tab4Y = tabStartY + 4.0F * (tabH + tabGap) + extraSectionGap;
            r.text(
                    FontRegistry.DELTA_SF_REGULAR != null
                            ? FontRegistry.DELTA_SF_REGULAR
                            : FontRegistry.SF_MEDIUM,
                    tabStartX + 2.0F,
                    tab4Y - 6.0F,
                    11.5F,
                    "ПРОЧЕЕ",
                    sectionHeaderColor);

            for (int j = 0; j < tabNames.length; j++) {
                float ty = tabStartY + j * (tabH + tabGap) + (j >= 4 ? extraSectionGap : 0.0F);
                boolean hovered =
                        mx >= tabStartX && mx <= tabStartX + tabW && my >= ty && my <= ty + tabH;
                float targetAnim =
                        !inSearchMode && this.selectedTab == j ? 1.0F : (hovered ? 0.38F : 0.0F);
                this.tabAnimations[j] =
                        this.tabAnimations[j]
                                + (targetAnim - this.tabAnimations[j])
                                        * Math.min(deltaSec * 14.0F, 1.0F);
                float anim = this.tabAnimations[j];
                int curOutlineColor =
                        ColorUtil.getOverallColorFrom(
                                587202559, ColorUtil.getColor(wIconR, wIconG, wIconB, 220), anim);
                int curIconColor =
                        ColorUtil.getOverallColorFrom(
                                1224736767, ColorUtil.getColor(wIconR, wIconG, wIconB, 255), anim);
                int curTextColor =
                        ColorUtil.getOverallColorFrom(
                                1224736767, ColorUtil.getColor(wIconR, wIconG, wIconB, 255), anim);
                float curThickness = 0.3F + 0.2F * anim;
                if (anim > 0.01F) {
                    r.drawSquircle(
                            tabStartX,
                            ty,
                            tabW,
                            tabH,
                            0.0F,
                            BorderRadius.all(tabRounding),
                            ColorUtil.getColor(wIconR, wIconG, wIconB, (int) (22.0F * anim)));
                }

                r.drawOutlineRectangle(
                        tabStartX, ty, tabW, tabH, tabRounding, curThickness, curOutlineColor);
                if (j == 5) {
                    if (FontRegistry.MACE != null) {
                        float curIconSize = 20.0F;
                        float curIconX = tabStartX + 5.5F;
                        float curIconY = ty + tabH / 2.0F + 4.5F;
                        r.text(
                                FontRegistry.MACE,
                                curIconX,
                                curIconY,
                                curIconSize,
                                tabIcons[j],
                                curIconColor);
                    }
                } else if (FontRegistry.GLYPHTER != null) {
                    float curIconSize = j == 0 ? 29.0F : 22.0F;
                    float curIconX = j == 0 ? tabStartX + 4.0F : tabStartX + 5.0F;
                    float curIconY = j == 0 ? ty + tabH / 2.0F + 7.0F : ty + tabH / 2.0F + 5.1F;
                    r.text(
                            FontRegistry.GLYPHTER,
                            curIconX,
                            curIconY,
                            curIconSize,
                            tabIcons[j],
                            curIconColor);
                }

                float curTextX = j == 0 ? tabStartX + 23.0F : tabStartX + 21.0F;
                r.text(
                        FontRegistry.DELTA_SF_REGULAR != null
                                ? FontRegistry.DELTA_SF_REGULAR
                                : FontRegistry.SF_MEDIUM,
                        curTextX,
                        ty + tabH / 2.0F + 2.5F,
                        14.5F,
                        tabNames[j],
                        curTextColor);
            }

            float bottomBoxH = 19.0F;
            float bottomBoxW = tabW;
            float bottomGap = 4.0F;
            float bottomBox2Y = y + 315.0F - 12.0F - bottomBoxH;
            float bottomBox1Y = bottomBox2Y - bottomBoxH - bottomGap;
            float[] bottomBoxYs = new float[] {bottomBox1Y, bottomBox2Y};
            String[] bottomIcons = new String[] {"k", "R"};
            String[] bottomLabels = new String[] {"Сбросить", "Выход"};
            r.text(
                    FontRegistry.DELTA_SF_REGULAR != null
                            ? FontRegistry.DELTA_SF_REGULAR
                            : FontRegistry.SF_MEDIUM,
                    tabStartX + 2.0F,
                    bottomBox1Y - 6.0F,
                    11.5F,
                    "ПОМОЩЬ",
                    sectionHeaderColor);

            for (int k = 0; k < 2; k++) {
                float bby = bottomBoxYs[k];
                boolean bHovered =
                        mx >= tabStartX
                                && mx <= tabStartX + bottomBoxW
                                && my >= bby
                                && my <= bby + bottomBoxH;
                float targetAnimx = bHovered ? 0.38F : 0.0F;
                this.bottomBoxAnimations[k] =
                        this.bottomBoxAnimations[k]
                                + (targetAnimx - this.bottomBoxAnimations[k])
                                        * Math.min(deltaSec * 14.0F, 1.0F);
                float animx = this.bottomBoxAnimations[k];
                int curOutlineColorx =
                        ColorUtil.getOverallColorFrom(
                                587202559,
                                ColorUtil.getColor(lightRedR, lightRedG, lightRedB, 220),
                                animx);
                int curIconColorx =
                        ColorUtil.getOverallColorFrom(
                                1224736767,
                                ColorUtil.getColor(lightRedR, lightRedG, lightRedB, 255),
                                animx);
                int curTextColorx =
                        ColorUtil.getOverallColorFrom(
                                1224736767,
                                ColorUtil.getColor(lightRedR, lightRedG, lightRedB, 255),
                                animx);
                float curThicknessx = 0.3F + 0.2F * animx;
                if (animx > 0.01F) {
                    r.drawSquircle(
                            tabStartX,
                            bby,
                            bottomBoxW,
                            bottomBoxH,
                            0.0F,
                            BorderRadius.all(tabRounding),
                            ColorUtil.getColor(
                                    lightRedR, lightRedG, lightRedB, (int) (24.0F * animx)));
                }

                r.drawOutlineRectangle(
                        tabStartX,
                        bby,
                        bottomBoxW,
                        bottomBoxH,
                        tabRounding,
                        curThicknessx,
                        curOutlineColorx);
                if (FontRegistry.ICONSMINCED != null) {
                    float curIconSize = 23.0F;
                    float curIconX = tabStartX + 4.5F;
                    float curIconY = bby + bottomBoxH / 2.0F + 4.9F;
                    r.text(
                            FontRegistry.ICONSMINCED,
                            curIconX,
                            curIconY,
                            curIconSize,
                            bottomIcons[k],
                            curIconColorx);
                }

                float curTextX = tabStartX + 23.5F;
                r.text(
                        FontRegistry.DELTA_SF_REGULAR != null
                                ? FontRegistry.DELTA_SF_REGULAR
                                : FontRegistry.SF_MEDIUM,
                        curTextX,
                        bby + bottomBoxH / 2.0F + 2.5F,
                        14.5F,
                        bottomLabels[k],
                        curTextColorx);
            }

            float contentStartX = verticalLineX + 12.0F;
            float contentEndX = x + 460.0F - 12.0F;
            float totalAvailableW = contentEndX - contentStartX;
            List<CosmeticsScreen.SearchResult> searchResults = this.getSearchResults();
            if (inSearchMode) {
                int boxCountPerRow = 4;
                float boxGap = 7.0F;
                float cardW = (totalAvailableW - (boxCountPerRow - 1) * boxGap) / boxCountPerRow;
                float cardH = 75.0F;
                float boxRounding = 6.0F;
                float visibleTop = horizontalLineY + 4.0F;
                float visibleBottom = y + 315.0F - 6.0F;
                float visibleHeight = visibleBottom - visibleTop;
                if (searchResults.isEmpty()) {
                    FontObject font =
                            FontRegistry.DELTA_SF_REGULAR != null
                                    ? FontRegistry.DELTA_SF_REGULAR
                                    : FontRegistry.SF_MEDIUM;
                    r.textCenter(
                            font,
                            contentStartX + totalAvailableW / 2.0F,
                            visibleTop + visibleHeight / 2.0F,
                            14.5F,
                            "Ничего не найдено",
                            1224736767);
                } else {
                    int totalRows = (searchResults.size() + boxCountPerRow - 1) / boxCountPerRow;
                    float totalContentH = totalRows * (cardH + boxGap) - boxGap + 22.0F;
                    this.maxSearchScroll = Math.max(0.0F, totalContentH - visibleHeight);
                    this.targetSearchScrollY =
                            MathHelper.clamp(this.targetSearchScrollY, -this.maxSearchScroll, 0.0F);
                    this.searchScrollY =
                            this.searchScrollY
                                    + (this.targetSearchScrollY - this.searchScrollY)
                                            * Math.min(deltaSec * 14.0F, 1.0F);
                    r.pushClipRect(
                            contentStartX - 2.0F,
                            visibleTop,
                            totalAvailableW + 4.0F,
                            visibleHeight);
                    FontObject font =
                            FontRegistry.DELTA_SF_REGULAR != null
                                    ? FontRegistry.DELTA_SF_REGULAR
                                    : FontRegistry.SF_MEDIUM;

                    for (int i = 0; i < searchResults.size(); i++) {
                        CosmeticsScreen.SearchResult res = searchResults.get(i);
                        int col = i % boxCountPerRow;
                        int row = i / boxCountPerRow;
                        float bx = contentStartX + col * (cardW + boxGap);
                        float by = visibleTop + 6.0F + row * (cardH + boxGap) + this.searchScrollY;
                        if (!(by + cardH < visibleTop - 5.0F) && !(by > visibleBottom + 5.0F)) {
                            boolean cardHovered =
                                    mx >= bx
                                            && mx <= bx + cardW
                                            && my >= by
                                            && my <= by + cardH
                                            && my >= visibleTop
                                            && my <= visibleBottom;
                            boolean isSelected = false;
                            if (res.isSword) {
                                isSelected = ItemReplacer.getSelectedSwordIndex() == res.swordIndex;
                            } else {
                                isSelected =
                                        CosmeticRegistry.getInstance().getSelected(res.category)
                                                == res.cosmetic;
                            }

                            float targetAnimxx = isSelected ? 1.0F : (cardHovered ? 0.38F : 0.0F);
                            int animIdx = i < this.searchCardAnimations.length ? i : 0;
                            this.searchCardAnimations[animIdx] =
                                    this.searchCardAnimations[animIdx]
                                            + (targetAnimxx - this.searchCardAnimations[animIdx])
                                                    * Math.min(deltaSec * 14.0F, 1.0F);
                            float cardAnim = this.searchCardAnimations[animIdx];
                            int curCardOutlineColor =
                                    ColorUtil.getOverallColorFrom(
                                            587202559,
                                            ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                                            cardAnim);
                            float curCardThickness = 0.4F + 0.25F * cardAnim;
                            if (cardAnim > 0.01F) {
                                r.drawSquircle(
                                        bx,
                                        by,
                                        cardW,
                                        cardH,
                                        0.0F,
                                        BorderRadius.all(boxRounding),
                                        ColorUtil.getColor(
                                                wIconR, wIconG, wIconB, (int) (22.0F * cardAnim)));
                            }

                            r.drawOutlineRectangle(
                                    bx,
                                    by,
                                    cardW,
                                    cardH,
                                    boxRounding,
                                    curCardThickness,
                                    curCardOutlineColor);
                            if (res.isSword) {
                                float previewSize = 54.0F;
                                float previewX = bx + (cardW - previewSize) / 2.0F;
                                float previewY = by + 3.0F;
                                SwordPreviewRenderer.renderPreview(
                                        r, res.sword, previewX, previewY, previewSize, cardAnim);
                            } else {
                                if (i != this.activeRotatingCard) {
                                    this.searchCardYaw[animIdx] =
                                            this.searchCardYaw[animIdx]
                                                    + (0.0F - this.searchCardYaw[animIdx])
                                                            * Math.min(deltaSec * 8.0F, 1.0F);
                                    this.searchCardPitch[animIdx] =
                                            this.searchCardPitch[animIdx]
                                                    + (0.0F - this.searchCardPitch[animIdx])
                                                            * Math.min(deltaSec * 8.0F, 1.0F);
                                }

                                int poseIndex =
                                        res.category != CosmeticCategory.WINGS
                                                        && res.category != CosmeticCategory.BACK
                                                ? (res.category == CosmeticCategory.PETS ? 3 : 2)
                                                : 1;
                                float previewSize = 54.0F;
                                float previewX = bx + (cardW - previewSize) / 2.0F;
                                float previewY = by + 3.0F;
                                PlayerPreviewRenderer.renderPreview(
                                        r,
                                        poseIndex,
                                        res.cosmetic,
                                        previewX,
                                        previewY,
                                        previewSize,
                                        cardAnim,
                                        this.searchCardYaw[animIdx],
                                        this.searchCardPitch[animIdx]);
                            }

                            String label = res.name;
                            float maxTextW = cardW - 8.0F;
                            String displayLabel = label;
                            if (r.measureText(font, label, 11.5F).width > maxTextW) {
                                while (displayLabel.length() > 1
                                        && r.measureText(font, displayLabel + "...", 11.5F).width
                                                > maxTextW) {
                                    displayLabel =
                                            displayLabel.substring(0, displayLabel.length() - 1);
                                }

                                displayLabel = displayLabel + "...";
                            }

                            int titleColor =
                                    ColorUtil.getOverallColorFrom(
                                            1979711487,
                                            ColorUtil.getColor(wIconR, wIconG, wIconB, 255),
                                            cardAnim);
                            r.textCenter(
                                    font,
                                    bx + cardW / 2.0F,
                                    by + cardH - 6.0F,
                                    11.5F,
                                    displayLabel,
                                    titleColor);
                        }
                    }

                    if (this.maxSearchScroll > 0.0F) {
                        float scrollbarW = 2.0F;
                        float scrollbarX = x + 460.0F - 6.0F;
                        float scrollbarH =
                                Math.max(16.0F, visibleHeight * (visibleHeight / totalContentH));
                        float scrollProgress = -this.searchScrollY / this.maxSearchScroll;
                        float scrollbarY =
                                visibleTop + scrollProgress * (visibleHeight - scrollbarH);
                        r.drawSquircle(
                                scrollbarX,
                                scrollbarY,
                                scrollbarW,
                                scrollbarH,
                                0.0F,
                                BorderRadius.all(1.0F),
                                822083583);
                    }

                    r.popClipRect();
                }
            } else if (this.selectedTab != 4 && this.selectedTab != 5) {
                CosmeticCategory[] catMap =
                        new CosmeticCategory[] {
                            CosmeticCategory.WINGS,
                            CosmeticCategory.BACK,
                            CosmeticCategory.HEAD,
                            CosmeticCategory.PETS
                        };
                CosmeticCategory currentCat =
                        this.selectedTab < catMap.length
                                ? catMap[this.selectedTab]
                                : CosmeticCategory.WINGS;
                int poseIndex =
                        currentCat != CosmeticCategory.WINGS && currentCat != CosmeticCategory.BACK
                                ? (currentCat == CosmeticCategory.PETS ? 3 : 2)
                                : 1;
                CosmeticRegistry registry = CosmeticRegistry.getInstance();
                List<CosmeticItem> cosItems = registry.getByCategory(currentCat);
                int selectedCosmeticIdx = registry.getSelectedIndex(currentCat);
                int boxCountPerRow = 4;
                float boxGap = 7.0F;
                float cardW = (totalAvailableW - (boxCountPerRow - 1) * boxGap) / boxCountPerRow;
                float cardH = 75.0F;
                float boxRounding = 6.0F;
                float visibleTop = horizontalLineY + 4.0F;
                float visibleBottom = y + 315.0F - 6.0F;
                float visibleHeight = visibleBottom - visibleTop;
                if (cosItems.isEmpty()) {
                    int fallbackCount = 4;
                    float fallbackBoxY = visibleTop + 6.0F;

                    for (int ix = 0; ix < fallbackCount; ix++) {
                        float bx = contentStartX + ix * (cardW + boxGap);
                        boolean cardHoveredx =
                                mx >= bx
                                        && mx <= bx + cardW
                                        && my >= fallbackBoxY
                                        && my <= fallbackBoxY + cardH;
                        float targetCardAnim =
                                this.selectedCard == ix ? 1.0F : (cardHoveredx ? 0.38F : 0.0F);
                        this.cardAnimations[ix] =
                                this.cardAnimations[ix]
                                        + (targetCardAnim - this.cardAnimations[ix])
                                                * Math.min(deltaSec * 14.0F, 1.0F);
                        float cardAnimx = this.cardAnimations[ix];
                        int curCardOutlineColorx =
                                ColorUtil.getOverallColorFrom(
                                        587202559,
                                        ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                                        cardAnimx);
                        float curCardThicknessx = 0.4F + 0.25F * cardAnimx;
                        if (cardAnimx > 0.01F) {
                            r.drawSquircle(
                                    bx,
                                    fallbackBoxY,
                                    cardW,
                                    cardH,
                                    0.0F,
                                    BorderRadius.all(boxRounding),
                                    ColorUtil.getColor(
                                            wIconR, wIconG, wIconB, (int) (22.0F * cardAnimx)));
                        }

                        r.drawOutlineRectangle(
                                bx,
                                fallbackBoxY,
                                cardW,
                                cardH,
                                boxRounding,
                                curCardThicknessx,
                                curCardOutlineColorx);
                        if (ix != this.activeRotatingCard) {
                            this.cardYaw[ix] =
                                    this.cardYaw[ix]
                                            + (0.0F - this.cardYaw[ix])
                                                    * Math.min(deltaSec * 8.0F, 1.0F);
                            this.cardPitch[ix] =
                                    this.cardPitch[ix]
                                            + (0.0F - this.cardPitch[ix])
                                                    * Math.min(deltaSec * 8.0F, 1.0F);
                        }

                        float previewSize = 54.0F;
                        float previewX = bx + (cardW - previewSize) / 2.0F;
                        float previewY = fallbackBoxY + 3.0F;
                        PlayerPreviewRenderer.renderPreview(
                                r,
                                ix,
                                previewX,
                                previewY,
                                previewSize,
                                cardAnimx,
                                this.cardYaw[ix],
                                this.cardPitch[ix]);
                    }
                } else {
                    int tabIdx = this.selectedTab;
                    int totalRows = (cosItems.size() + boxCountPerRow - 1) / boxCountPerRow;
                    float totalContentH = totalRows * (cardH + boxGap) - boxGap + 22.0F;
                    this.cosmeticMaxScroll[tabIdx] = Math.max(0.0F, totalContentH - visibleHeight);
                    this.cosmeticTargetScrollY[tabIdx] =
                            MathHelper.clamp(
                                    this.cosmeticTargetScrollY[tabIdx],
                                    -this.cosmeticMaxScroll[tabIdx],
                                    0.0F);
                    this.cosmeticScrollY[tabIdx] =
                            this.cosmeticScrollY[tabIdx]
                                    + (this.cosmeticTargetScrollY[tabIdx]
                                                    - this.cosmeticScrollY[tabIdx])
                                            * Math.min(deltaSec * 14.0F, 1.0F);
                    r.pushClipRect(
                            contentStartX - 2.0F,
                            visibleTop,
                            totalAvailableW + 4.0F,
                            visibleHeight);
                    FontObject font =
                            FontRegistry.DELTA_SF_REGULAR != null
                                    ? FontRegistry.DELTA_SF_REGULAR
                                    : FontRegistry.SF_MEDIUM;

                    for (int ix = 0; ix < cosItems.size(); ix++) {
                        int col = ix % boxCountPerRow;
                        int row = ix / boxCountPerRow;
                        float bxx = contentStartX + col * (cardW + boxGap);
                        float by =
                                visibleTop
                                        + 6.0F
                                        + row * (cardH + boxGap)
                                        + this.cosmeticScrollY[tabIdx];
                        if (!(by + cardH < visibleTop - 5.0F) && !(by > visibleBottom + 5.0F)) {
                            boolean cardHoveredxx =
                                    mx >= bxx
                                            && mx <= bxx + cardW
                                            && my >= by
                                            && my <= by + cardH
                                            && my >= visibleTop
                                            && my <= visibleBottom;
                            boolean isSelectedx = selectedCosmeticIdx == ix;
                            float targetAnimxxx =
                                    isSelectedx ? 1.0F : (cardHoveredxx ? 0.38F : 0.0F);
                            int animIdxx = ix < this.cosmeticCardAnimations.length ? ix : 0;
                            this.cosmeticCardAnimations[animIdxx] =
                                    this.cosmeticCardAnimations[animIdxx]
                                            + (targetAnimxxx
                                                            - this.cosmeticCardAnimations[animIdxx])
                                                    * Math.min(deltaSec * 14.0F, 1.0F);
                            float cardAnimxx = this.cosmeticCardAnimations[animIdxx];
                            int curCardOutlineColorxx =
                                    ColorUtil.getOverallColorFrom(
                                            587202559,
                                            ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                                            cardAnimxx);
                            float curCardThicknessxx = 0.4F + 0.25F * cardAnimxx;
                            if (cardAnimxx > 0.01F) {
                                r.drawSquircle(
                                        bxx,
                                        by,
                                        cardW,
                                        cardH,
                                        0.0F,
                                        BorderRadius.all(boxRounding),
                                        ColorUtil.getColor(
                                                wIconR,
                                                wIconG,
                                                wIconB,
                                                (int) (22.0F * cardAnimxx)));
                            }

                            r.drawOutlineRectangle(
                                    bxx,
                                    by,
                                    cardW,
                                    cardH,
                                    boxRounding,
                                    curCardThicknessxx,
                                    curCardOutlineColorxx);
                            if (ix != this.activeRotatingCard) {
                                this.cardYaw[ix] =
                                        this.cardYaw[ix]
                                                + (0.0F - this.cardYaw[ix])
                                                        * Math.min(deltaSec * 8.0F, 1.0F);
                                this.cardPitch[ix] =
                                        this.cardPitch[ix]
                                                + (0.0F - this.cardPitch[ix])
                                                        * Math.min(deltaSec * 8.0F, 1.0F);
                            }

                            CosmeticItem item = cosItems.get(ix);
                            float previewSize = 54.0F;
                            float previewX = bxx + (cardW - previewSize) / 2.0F;
                            float previewY = by + 3.0F;
                            PlayerPreviewRenderer.renderPreview(
                                    r,
                                    poseIndex,
                                    item,
                                    previewX,
                                    previewY,
                                    previewSize,
                                    cardAnimxx,
                                    this.cardYaw[ix],
                                    this.cardPitch[ix]);
                            String label = item.getLabel();
                            float maxTextW = cardW - 8.0F;
                            String displayLabel = label;
                            if (r.measureText(font, label, 11.5F).width > maxTextW) {
                                while (displayLabel.length() > 1
                                        && r.measureText(font, displayLabel + "...", 11.5F).width
                                                > maxTextW) {
                                    displayLabel =
                                            displayLabel.substring(0, displayLabel.length() - 1);
                                }

                                displayLabel = displayLabel + "...";
                            }

                            int titleColor =
                                    ColorUtil.getOverallColorFrom(
                                            1979711487,
                                            ColorUtil.getColor(wIconR, wIconG, wIconB, 255),
                                            cardAnimxx);
                            r.textCenter(
                                    font,
                                    bxx + cardW / 2.0F,
                                    by + cardH - 6.0F,
                                    11.5F,
                                    displayLabel,
                                    titleColor);
                        }
                    }

                    if (this.cosmeticMaxScroll[tabIdx] > 0.0F) {
                        float scrollbarW = 2.0F;
                        float scrollbarX = x + 460.0F - 6.0F;
                        float scrollbarH =
                                Math.max(16.0F, visibleHeight * (visibleHeight / totalContentH));
                        float scrollProgress =
                                -this.cosmeticScrollY[tabIdx] / this.cosmeticMaxScroll[tabIdx];
                        float scrollbarY =
                                visibleTop + scrollProgress * (visibleHeight - scrollbarH);
                        r.drawSquircle(
                                scrollbarX,
                                scrollbarY,
                                scrollbarW,
                                scrollbarH,
                                0.0F,
                                BorderRadius.all(1.0F),
                                822083583);
                    }

                    r.popClipRect();
                }
            } else {
                boolean isMaceTab = this.selectedTab == 5;
                ItemReplacer.SwordVariant[] swords = ItemReplacer.SWORD_VARIANTS;
                int boxCountPerRow = 4;
                float boxGap = 7.0F;
                float cardW = (totalAvailableW - (boxCountPerRow - 1) * boxGap) / boxCountPerRow;
                float cardH = 75.0F;
                float visibleTop = horizontalLineY + 4.0F;
                float visibleBottom = y + 315.0F - 6.0F;
                float visibleHeight = visibleBottom - visibleTop;
                int totalRows = (swords.length + boxCountPerRow - 1) / boxCountPerRow;
                float totalContentHeight = totalRows * (cardH + boxGap) - boxGap + 22.0F;
                float currentScrollY;
                if (isMaceTab) {
                    this.maxMaceScroll = Math.max(0.0F, totalContentHeight - visibleHeight);
                    this.targetMaceScrollY =
                            MathHelper.clamp(this.targetMaceScrollY, -this.maxMaceScroll, 0.0F);
                    this.maceScrollY =
                            this.maceScrollY
                                    + (this.targetMaceScrollY - this.maceScrollY)
                                            * Math.min(deltaSec * 14.0F, 1.0F);
                    currentScrollY = this.maceScrollY;
                } else {
                    this.maxSwordScroll = Math.max(0.0F, totalContentHeight - visibleHeight);
                    this.targetSwordScrollY =
                            MathHelper.clamp(this.targetSwordScrollY, -this.maxSwordScroll, 0.0F);
                    this.swordScrollY =
                            this.swordScrollY
                                    + (this.targetSwordScrollY - this.swordScrollY)
                                            * Math.min(deltaSec * 14.0F, 1.0F);
                    currentScrollY = this.swordScrollY;
                }

                r.pushClipRect(
                        contentStartX - 2.0F, visibleTop, totalAvailableW + 4.0F, visibleHeight);

                for (int ixx = 0; ixx < swords.length; ixx++) {
                    int col = ixx % boxCountPerRow;
                    int row = ixx / boxCountPerRow;
                    float bxx = contentStartX + col * (cardW + boxGap);
                    float by = visibleTop + 6.0F + row * (cardH + boxGap) + currentScrollY;
                    if (!(by + cardH < visibleTop - 5.0F) && !(by > visibleBottom + 5.0F)) {
                        boolean cardHoveredxxx =
                                mx >= bxx
                                        && mx <= bxx + cardW
                                        && my >= by
                                        && my <= by + cardH
                                        && my >= visibleTop
                                        && my <= visibleBottom;
                        boolean isSelectedxx =
                                isMaceTab
                                        ? ItemReplacer.getSelectedMaceIndex() == ixx
                                        : ItemReplacer.getSelectedSwordIndex() == ixx;
                        float targetAnimxxxx =
                                isSelectedxx ? 1.0F : (cardHoveredxxx ? 0.38F : 0.0F);
                        float[] animArr = isMaceTab ? this.maceAnimations : this.swordAnimations;
                        animArr[ixx] +=
                                (targetAnimxxxx - animArr[ixx]) * Math.min(deltaSec * 14.0F, 1.0F);
                        float animxx = animArr[ixx];
                        int curCardOutlineColorxxx =
                                ColorUtil.getOverallColorFrom(
                                        587202559,
                                        ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                                        animxx);
                        float curCardThicknessxxx = 0.4F + 0.25F * animxx;
                        if (animxx > 0.01F) {
                            r.drawSquircle(
                                    bxx,
                                    by,
                                    cardW,
                                    cardH,
                                    0.0F,
                                    BorderRadius.all(6.0F),
                                    ColorUtil.getColor(
                                            wIconR, wIconG, wIconB, (int) (22.0F * animxx)));
                        }

                        r.drawOutlineRectangle(
                                bxx,
                                by,
                                cardW,
                                cardH,
                                6.0F,
                                curCardThicknessxxx,
                                curCardOutlineColorxxx);
                        float previewSize = 54.0F;
                        float previewX = bxx + (cardW - previewSize) / 2.0F;
                        float previewY = by + 3.0F;
                        SwordPreviewRenderer.renderPreview(
                                r, swords[ixx], previewX, previewY, previewSize, animxx);
                        String label = swords[ixx].label;
                        float maxTextW = cardW - 8.0F;
                        String displayLabel = label;
                        FontObject font =
                                FontRegistry.DELTA_SF_REGULAR != null
                                        ? FontRegistry.DELTA_SF_REGULAR
                                        : FontRegistry.SF_MEDIUM;
                        if (r.measureText(font, label, 11.5F).width > maxTextW) {
                            while (displayLabel.length() > 1
                                    && r.measureText(font, displayLabel + "...", 11.5F).width
                                            > maxTextW) {
                                displayLabel = displayLabel.substring(0, displayLabel.length() - 1);
                            }

                            displayLabel = displayLabel + "...";
                        }

                        int titleColor =
                                ColorUtil.getOverallColorFrom(
                                        1979711487,
                                        ColorUtil.getColor(wIconR, wIconG, wIconB, 255),
                                        animxx);
                        r.textCenter(
                                font,
                                bxx + cardW / 2.0F,
                                by + cardH - 6.0F,
                                11.5F,
                                displayLabel,
                                titleColor);
                    }
                }

                float currentMaxScroll = isMaceTab ? this.maxMaceScroll : this.maxSwordScroll;
                if (currentMaxScroll > 0.0F) {
                    float scrollbarW = 2.0F;
                    float scrollbarX = x + 460.0F - 6.0F;
                    float scrollbarH =
                            Math.max(16.0F, visibleHeight * (visibleHeight / totalContentHeight));
                    float scrollProgress = -currentScrollY / currentMaxScroll;
                    float scrollbarY = visibleTop + scrollProgress * (visibleHeight - scrollbarH);
                    r.drawSquircle(
                            scrollbarX,
                            scrollbarY,
                            scrollbarW,
                            scrollbarH,
                            0.0F,
                            BorderRadius.all(1.0F),
                            822083583);
                }

                r.popClipRect();
            }

            r.popScale();
        }
    }

    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float guiScale = mc.getWindow().getScaleFactor();
            if (guiScale <= 0.01F) {
                guiScale = 1.0F;
            }

            float mx = (float) mouseX;
            float my = (float) mouseY;
            if (!this.searchQuery.trim().isEmpty()) {
                float sidebarWidth = 115.0F;
                float contentStartX = this.windowX + sidebarWidth;
                float contentEndX = this.windowX + 460.0F;
                float visibleTop = this.windowY + 28.0F;
                float visibleBottom = this.windowY + 315.0F;
                if (mx >= contentStartX
                        && mx <= contentEndX
                        && my >= visibleTop
                        && my <= visibleBottom) {
                    this.targetSearchScrollY += (float) verticalAmount * 32.0F;
                    this.targetSearchScrollY =
                            MathHelper.clamp(this.targetSearchScrollY, -this.maxSearchScroll, 0.0F);
                    return true;
                }
            } else if (this.selectedTab == 4) {
                float sidebarWidth = 115.0F;
                float contentStartX = this.windowX + sidebarWidth;
                float contentEndX = this.windowX + 460.0F;
                float visibleTop = this.windowY + 28.0F;
                float visibleBottom = this.windowY + 315.0F;
                if (mx >= contentStartX
                        && mx <= contentEndX
                        && my >= visibleTop
                        && my <= visibleBottom) {
                    this.targetSwordScrollY += (float) verticalAmount * 32.0F;
                    this.targetSwordScrollY =
                            MathHelper.clamp(this.targetSwordScrollY, -this.maxSwordScroll, 0.0F);
                    return true;
                }
            } else if (this.selectedTab == 5) {
                float sidebarWidth = 115.0F;
                float contentStartX = this.windowX + sidebarWidth;
                float contentEndX = this.windowX + 460.0F;
                float visibleTop = this.windowY + 28.0F;
                float visibleBottom = this.windowY + 315.0F;
                if (mx >= contentStartX
                        && mx <= contentEndX
                        && my >= visibleTop
                        && my <= visibleBottom) {
                    this.targetMaceScrollY += (float) verticalAmount * 32.0F;
                    this.targetMaceScrollY =
                            MathHelper.clamp(this.targetMaceScrollY, -this.maxMaceScroll, 0.0F);
                    return true;
                }
            } else if (this.selectedTab >= 0 && this.selectedTab < 4) {
                float sidebarWidth = 115.0F;
                float contentStartX = this.windowX + sidebarWidth;
                float contentEndX = this.windowX + 460.0F;
                float visibleTop = this.windowY + 28.0F;
                float visibleBottom = this.windowY + 315.0F;
                if (mx >= contentStartX
                        && mx <= contentEndX
                        && my >= visibleTop
                        && my <= visibleBottom) {
                    this.cosmeticTargetScrollY[this.selectedTab] =
                            this.cosmeticTargetScrollY[this.selectedTab]
                                    + (float) verticalAmount * 32.0F;
                    this.cosmeticTargetScrollY[this.selectedTab] =
                            MathHelper.clamp(
                                    this.cosmeticTargetScrollY[this.selectedTab],
                                    -this.cosmeticMaxScroll[this.selectedTab],
                                    0.0F);
                    return true;
                }
            }

            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        } else {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
    }

    public boolean mouseClicked(Click click, boolean doubled) {
        float mx = (float) click.x();
        float my = (float) click.y();
        if (click.button() == 0) {
            float topRightBoxW = 76.0F;
            float topRightBoxH = 18.0F;
            float topRightBoxX = this.windowX + 460.0F - topRightBoxW - 10.0F;
            float horizontalLineY = this.windowY + 28.0F;
            float topRightBoxY =
                    this.windowY + (horizontalLineY - this.windowY - topRightBoxH) / 2.0F;
            if (mx >= topRightBoxX
                    && mx <= topRightBoxX + topRightBoxW
                    && my >= topRightBoxY
                    && my <= topRightBoxY + topRightBoxH) {
                this.searchFocused = true;
                return true;
            }

            this.searchFocused = false;
            float sidebarWidth = 115.0F;
            float tabW = 82.0F;
            float tabStartX = this.windowX + 10.0F;
            float tabH = 19.0F;
            float tabGap = 4.0F;
            float extraSectionGap = 35.0F;
            float tabStartY = horizontalLineY + 22.0F;

            for (int j = 0; j < 6; j++) {
                float ty = tabStartY + j * (tabH + tabGap) + (j >= 4 ? extraSectionGap : 0.0F);
                if (mx >= tabStartX && mx <= tabStartX + tabW && my >= ty && my <= ty + tabH) {
                    this.selectedTab = j;
                    this.searchQuery = "";
                    this.searchFocused = false;
                    return true;
                }
            }

            float bottomBoxH = 19.0F;
            float bottomGap = 4.0F;
            float bottomBox2Y = this.windowY + 315.0F - 12.0F - bottomBoxH;
            float bottomBox1Y = bottomBox2Y - bottomBoxH - bottomGap;
            if (mx >= tabStartX
                    && mx <= tabStartX + tabW
                    && my >= bottomBox1Y
                    && my <= bottomBox1Y + bottomBoxH) {
                CosmeticRegistry.getInstance().resetAll();
                ItemReplacer.resetSelection();
                this.selectedCard = -1;
                return true;
            }

            if (mx >= tabStartX
                    && mx <= tabStartX + tabW
                    && my >= bottomBox2Y
                    && my <= bottomBox2Y + bottomBoxH) {
                this.close();
                return true;
            }

            float contentStartX = this.windowX + 115.0F + 12.0F;
            float contentEndX = this.windowX + 460.0F - 12.0F;
            float totalAvailableW = contentEndX - contentStartX;
            if (!this.searchQuery.trim().isEmpty()) {
                List<CosmeticsScreen.SearchResult> searchResults = this.getSearchResults();
                int boxCountPerRow = 4;
                float boxGap = 7.0F;
                float cardW = (totalAvailableW - (boxCountPerRow - 1) * boxGap) / boxCountPerRow;
                float cardH = 75.0F;
                float visibleTop = horizontalLineY + 4.0F;
                float visibleBottom = this.windowY + 315.0F - 6.0F;

                for (int i = 0; i < searchResults.size(); i++) {
                    CosmeticsScreen.SearchResult res = searchResults.get(i);
                    int col = i % boxCountPerRow;
                    int row = i / boxCountPerRow;
                    float bx = contentStartX + col * (cardW + boxGap);
                    float by = visibleTop + 6.0F + row * (cardH + boxGap) + this.searchScrollY;
                    if (mx >= bx
                            && mx <= bx + cardW
                            && my >= by
                            && my <= by + cardH
                            && my >= visibleTop
                            && my <= visibleBottom) {
                        if (res.isSword) {
                            ItemReplacer.setSelectedSwordIndex(res.swordIndex);
                        } else {
                            List<CosmeticItem> catItems =
                                    CosmeticRegistry.getInstance().getByCategory(res.category);
                            int itemIdx = catItems.indexOf(res.cosmetic);
                            if (itemIdx >= 0) {
                                CosmeticRegistry.getInstance()
                                        .setSelectedIndex(res.category, itemIdx);
                            }
                        }

                        if (Cosmetics.getInstance() != null) {
                            Cosmetics.getInstance().updateSettingsFromCurrent();

                            try {
                                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                                    Diadlo.get.configManager.autoSave();
                                }
                            } catch (Throwable var42) {
                            }
                        }

                        this.activeRotatingCard = i;
                        this.lastDragMouseX = mx;
                        this.lastDragMouseY = my;
                        return true;
                    }
                }
            } else if (this.selectedTab != 4 && this.selectedTab != 5) {
                CosmeticCategory[] catMap =
                        new CosmeticCategory[] {
                            CosmeticCategory.WINGS,
                            CosmeticCategory.BACK,
                            CosmeticCategory.HEAD,
                            CosmeticCategory.PETS
                        };
                CosmeticCategory currentCat =
                        this.selectedTab < catMap.length
                                ? catMap[this.selectedTab]
                                : CosmeticCategory.WINGS;
                CosmeticRegistry registry = CosmeticRegistry.getInstance();
                List<CosmeticItem> cosItems = registry.getByCategory(currentCat);
                int boxCountPerRow = 4;
                float boxGap = 7.0F;
                float cardW = (totalAvailableW - (boxCountPerRow - 1) * boxGap) / boxCountPerRow;
                float cardH = 75.0F;
                float visibleTop = horizontalLineY + 4.0F;
                float visibleBottom = this.windowY + 315.0F - 6.0F;
                int count = cosItems.isEmpty() ? 4 : cosItems.size();

                for (int ix = 0; ix < count; ix++) {
                    int col = ix % boxCountPerRow;
                    int row = ix / boxCountPerRow;
                    float bx = contentStartX + col * (cardW + boxGap);
                    float by =
                            cosItems.isEmpty()
                                    ? visibleTop + 6.0F
                                    : visibleTop
                                            + 6.0F
                                            + row * (cardH + boxGap)
                                            + this.cosmeticScrollY[this.selectedTab];
                    if (mx >= bx
                            && mx <= bx + cardW
                            && my >= by
                            && my <= by + cardH
                            && my >= visibleTop
                            && my <= visibleBottom) {
                        if (!cosItems.isEmpty()) {
                            registry.setSelectedIndex(currentCat, ix);
                        } else {
                            this.selectedCard = ix;
                        }

                        if (Cosmetics.getInstance() != null) {
                            Cosmetics.getInstance().updateSettingsFromCurrent();

                            try {
                                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                                    Diadlo.get.configManager.autoSave();
                                }
                            } catch (Throwable var43) {
                            }
                        }

                        this.activeRotatingCard = ix;
                        this.lastDragMouseX = mx;
                        this.lastDragMouseY = my;
                        return true;
                    }
                }
            } else {
                boolean isMaceTab = this.selectedTab == 5;
                ItemReplacer.SwordVariant[] swords = ItemReplacer.SWORD_VARIANTS;
                int boxCountPerRow = 4;
                float boxGap = 7.0F;
                float cardW = (totalAvailableW - (boxCountPerRow - 1) * boxGap) / boxCountPerRow;
                float cardH = 75.0F;
                float visibleTop = horizontalLineY + 4.0F;
                float visibleBottom = this.windowY + 315.0F - 6.0F;
                float currentScrollY = isMaceTab ? this.maceScrollY : this.swordScrollY;

                for (int ixx = 0; ixx < swords.length; ixx++) {
                    int col = ixx % boxCountPerRow;
                    int row = ixx / boxCountPerRow;
                    float bx = contentStartX + col * (cardW + boxGap);
                    float by = visibleTop + 6.0F + row * (cardH + boxGap) + currentScrollY;
                    if (mx >= bx
                            && mx <= bx + cardW
                            && my >= by
                            && my <= by + cardH
                            && my >= visibleTop
                            && my <= visibleBottom) {
                        if (isMaceTab) {
                            ItemReplacer.setSelectedMaceIndex(ixx);
                        } else {
                            ItemReplacer.setSelectedSwordIndex(ixx);
                        }

                        if (Cosmetics.getInstance() != null) {
                            Cosmetics.getInstance().updateSettingsFromCurrent();

                            try {
                                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                                    Diadlo.get.configManager.autoSave();
                                }
                            } catch (Throwable var44) {
                            }
                        }

                        return true;
                    }
                }
            }

            if (mx >= this.windowX
                    && mx <= this.windowX + 460.0F
                    && my >= this.windowY
                    && my <= this.windowY + 38.0F) {
                this.isDragging = true;
                this.dragOffsetX = mx - this.windowX;
                this.dragOffsetY = my - this.windowY;
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    public boolean mouseReleased(Click click) {
        this.isDragging = false;
        this.activeRotatingCard = -1;
        return super.mouseReleased(click);
    }

    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (this.isDragging) {
            this.windowX = (float) click.x() - this.dragOffsetX;
            this.windowY = (float) click.y() - this.dragOffsetY;
            return true;
        } else if (this.activeRotatingCard >= 0 && this.activeRotatingCard < 32) {
            float mx = (float) click.x();
            float my = (float) click.y();
            float dx = mx - this.lastDragMouseX;
            float dy = my - this.lastDragMouseY;
            this.cardYaw[this.activeRotatingCard] =
                    wrapYaw(this.cardYaw[this.activeRotatingCard] - dx * 1.2F);
            this.cardPitch[this.activeRotatingCard] =
                    MathHelper.clamp(
                            this.cardPitch[this.activeRotatingCard] + dy * 1.2F, -35.0F, 35.0F);
            this.lastDragMouseX = mx;
            this.lastDragMouseY = my;
            return true;
        } else {
            return super.mouseDragged(click, offsetX, offsetY);
        }
    }

    public boolean charTyped(CharInput input) {
        if (this.searchFocused) {
            char c = (char) input.codepoint();
            if (c >= ' ' && c != 127) {
                this.searchQuery = this.searchQuery + c;
                return true;
            }
        }

        return super.charTyped(input);
    }

    public boolean keyPressed(KeyInput input) {
        if (this.searchFocused) {
            if (input.key() == 256) {
                if (!this.searchQuery.isEmpty()) {
                    this.searchQuery = "";
                } else {
                    this.searchFocused = false;
                }

                return true;
            } else if (input.key() == 259) {
                if (!this.searchQuery.isEmpty()) {
                    this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
                }

                return true;
            } else if (input.key() == 257) {
                this.searchFocused = false;
                return true;
            } else {
                return true;
            }
        } else if (input.key() == 256) {
            this.close();
            return true;
        } else {
            return super.keyPressed(input);
        }
    }

    public void close() {
        if (Cosmetics.getInstance() != null) {
            Cosmetics.getInstance().updateSettingsFromCurrent();

            try {
                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }
            } catch (Throwable var2) {
            }
        }

        super.close();
    }

    public static class SearchResult {
        public final boolean isSword;
        public final CosmeticCategory category;
        public final CosmeticItem cosmetic;
        public final ItemReplacer.SwordVariant sword;
        public final int swordIndex;
        public final String name;

        public SearchResult(CosmeticCategory category, CosmeticItem cosmetic) {
            this.isSword = false;
            this.category = category;
            this.cosmetic = cosmetic;
            this.sword = null;
            this.swordIndex = -1;
            this.name = cosmetic.getLabel();
        }

        public SearchResult(ItemReplacer.SwordVariant sword, int index) {
            this.isSword = true;
            this.category = null;
            this.cosmetic = null;
            this.sword = sword;
            this.swordIndex = index;
            this.name = sword.label;
        }
    }
}
