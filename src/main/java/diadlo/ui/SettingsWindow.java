package diadlo.ui;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;

import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.cfg.ConfigManager;
import diadlo.utils.math.ScrollUtil;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.FontRegistry;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

@Environment(EnvType.CLIENT)
public class SettingsWindow {
    private static final float WINDOW_MIN_W = 420.0F;
    private static final float WINDOW_MIN_H = 280.0F;
    private static final float RESIZE_HANDLE = 6.0F;
    private static final float SIDEBAR_W = 165.0F;
    private static final float SIDEBAR_TAB_H = 45.0F;
    private static final float SIDEBAR_TAB_Y_START = 7.0F;
    private static final float INNER_PAD = 9.0F;
    private static final float IOS_PADDING = 16.0F;
    private static final float HEADER_H = 45.0F;
    private static final float SETTING_ROW_H = 40.0F;
    private static final float SETTING_OPTION_H = 32.0F;
    private static final float START_SETTING_Y = -12.0F;
    private static final float SETTING_GAP = -5.0F;
    private static final float SLIDER_ROW_H = 40.0F;
    private static final float SLIDER_H = 6.0F;
    private static final float SLIDER_HANDLE_R = 7.0F;
    private static final float[] MENU_SCALE_PRESETS = new float[] {0.75F, 1.0F, 1.25F, 1.5F};
    private static final String[] MENU_SCALE_LABELS = new String[] {"75%", "100%", "125%", "150%"};
    private static final int[] GUI_SCALE_PRESETS = new int[] {1, 2, 3, 4};
    private static final String[] GUI_SCALE_LABELS = new String[] {"1x", "2x", "3x", "4x"};
    private static final String[] LANG_MODES = new String[] {"RU", "ENG"};
    private static final String SETTINGS_FILE = "menu_settings.json";
    private static final String[] BG_SHADER_PATHS = new String[] {"orb_bg", "orb_bg2"};
    private static final SoundCategory[] SOUND_CATS = SoundCategory.values();
    private static final String[] SOUND_LABELS_RU =
            new String[] {
                "Общая громкость",
                "Музыка",
                "Проигрыватель",
                "Погода",
                "Блоки",
                "Враждебные",
                "Дружественные",
                "Игроки",
                "Окружение",
                "Голос",
                "Интерфейс"
            };
    private static final String[] SOUND_LABELS_EN =
            new String[] {
                "Master Volume",
                "Music",
                "Jukebox",
                "Weather",
                "Blocks",
                "Hostile",
                "Friendly",
                "Players",
                "Ambient",
                "Voice",
                "UI"
            };
    private boolean windowOpen = false;
    private float windowOffX = 0.0F;
    private float windowOffY = 0.0F;
    private float windowW = 750.0F;
    private float windowH = 450.0F;
    private boolean draggingWindow = false;
    private float dragStartMouseX = 0.0F;
    private float dragStartMouseY = 0.0F;
    private float dragStartOffX = 0.0F;
    private float dragStartOffY = 0.0F;
    private int resizingEdge = 0;
    private float resizeStartMX = 0.0F;
    private float resizeStartMY = 0.0F;
    private float resizeStartW = 0.0F;
    private float resizeStartH = 0.0F;
    private final Animation2 windowOpenAnim = new Animation2();
    private int selectedTab = 0;
    private int prevSelectedTab = 0;
    private final Animation2[] tabColorAnims =
            new Animation2[] {new Animation2(), new Animation2()};
    private final Animation2 tabTransitionAnim = new Animation2();
    private final Animation2 closeHoverAnim = new Animation2();
    private final Animation2 settingsIconHoverAnim = new Animation2();
    private final SettingRenderer.SelectorState menuScaleState =
            new SettingRenderer.SelectorState(MENU_SCALE_PRESETS.length);
    private float menuScale;
    private final Animation2 scaleAnim;
    private final SettingRenderer.SelectorState guiScaleState;
    private final SettingRenderer.SliderState soundSliderState;
    private final SettingRenderer.SelectorState langState;
    private final ScrollUtil scrollUtil;
    private boolean blurEnabled;
    private boolean showTime;
    private boolean animationsEnabled;
    private int selectedBgIndex;
    private final Animation2 bgColorAnim;

    public SettingsWindow() {
        this.menuScaleState.selectedIndex = 1;
        this.menuScale = 1.0F;
        this.scaleAnim = new Animation2();
        this.guiScaleState = new SettingRenderer.SelectorState(GUI_SCALE_PRESETS.length);
        this.soundSliderState = new SettingRenderer.SliderState(SOUND_CATS.length);
        this.langState = new SettingRenderer.SelectorState(LANG_MODES.length);
        this.scrollUtil = new ScrollUtil();
        this.blurEnabled = true;
        this.showTime = true;
        this.animationsEnabled = true;
        this.selectedBgIndex = 0;
        this.bgColorAnim = new Animation2();
    }

    public boolean isOpen() {
        return this.windowOpen;
    }

    public void openFromPopup() {
        this.windowOpen = true;
        this.windowOpenAnim.run(1.0, 0.8F, Easings.QUINT_OUT);
    }

    public float getMenuScale() {
        return this.menuScale;
    }

    public int getSelectedLangMode() {
        return 0;
    }

    public Animation2 getOpenAnim() {
        return this.windowOpenAnim;
    }

    public String t(String ru, String eng) {
        return ru;
    }

    public void toggleLanguage() {}

    public void reset() {
        this.windowOpenAnim.set(0.0);
        this.windowOpen = false;
        this.draggingWindow = false;
        this.resizingEdge = 0;
        this.windowOffX = 0.0F;
        this.windowOffY = 0.0F;
        this.windowW = 750.0F;
        this.windowH = 450.0F;
        this.selectedTab = 0;
        this.tabColorAnims[0].set(1.0);
        this.tabColorAnims[1].set(0.0);
        this.tabTransitionAnim.set(1.0);
        this.scaleAnim.set(this.menuScale);
        this.menuScaleState.expanded = false;
        this.menuScaleState.expandAnim.set(0.0);
        this.guiScaleState.expanded = false;
        this.guiScaleState.expandAnim.set(0.0);
        this.langState.expanded = false;
        this.langState.expandAnim.set(0.0);
        this.loadSettings();
    }

    public void renderWindow(
            Renderer2D renderer, int sw, int sh, float lmx, float lmy, float centerX) {
        this.windowOpenAnim.update();
        float wT = this.windowOpenAnim.get();
        this.bgColorAnim.update();
        float bgColorT = this.bgColorAnim.get();
        if (!(wT <= 0.001F)) {
            float wAlpha = (float) Easings.CUBIC_OUT.ease(Math.min((double) wT, 1.0));
            float wSlideY =
                    (1.0F - (float) Easings.QUINT_OUT.ease(Math.min((double) wT, 1.0))) * 30.0F;
            float wScale =
                    0.88F + 0.12F * (float) Easings.EXPO_OUT.ease(Math.min((double) wT, 1.0));
            float wCenterX = centerX + this.windowOffX;
            float wCenterY = sh / 2.0F + this.windowOffY;
            float wX = wCenterX - this.windowW / 2.0F * wScale;
            float wY = wCenterY - this.windowH / 2.0F * wScale + wSlideY;
            float wW = this.windowW * wScale;
            float wH = this.windowH * wScale;
            renderer.pushAlpha(wAlpha);
            int windowBg = ColorUtil.getColor(25);
            renderer.shadow(
                    wX,
                    wY,
                    wW,
                    wH,
                    8.0F,
                    12.0F,
                    3.0F,
                    ColorUtil.replAlpha(ColorUtil.getColor(255), 5));
            renderer.rect(wX, wY, wW, wH, 8.0F, windowBg);
            float pad = 9.0F;
            float barH = 45.0F;
            float headerX = wX + pad;
            float headerY = wY + pad;
            float headerW = wW - pad * 2.0F;
            int headerBg = ColorUtil.getColor(255, 10);
            renderer.rect(headerX, headerY, headerW, barH, 5.0F, headerBg);
            renderer.rect(headerX, headerY, barH, barH, 5.0F, 0.0F, 0.0F, 5.0F, headerBg);
            renderer.rect(
                    headerX + headerW - barH,
                    headerY,
                    barH,
                    barH,
                    0.0F,
                    5.0F,
                    5.0F,
                    0.0F,
                    headerBg);
            float closeBtnSize = 28.0F;
            float closeBtnX = headerX + 12.0F;
            float closeBtnY = headerY + barH / 2.0F;
            boolean closeHovered =
                    lmx >= closeBtnX - closeBtnSize / 2.0F
                            && lmx <= closeBtnX + closeBtnSize / 2.0F
                            && lmy >= closeBtnY - closeBtnSize / 2.0F
                            && lmy <= closeBtnY + closeBtnSize / 2.0F;
            this.closeHoverAnim.update();
            this.closeHoverAnim.run(closeHovered ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT);
            float closeHT = this.closeHoverAnim.get();
            int closeColor =
                    ColorUtil.overCol(
                            ColorUtil.replAlpha(-1, 120), ColorUtil.replAlpha(-1, 255), closeHT);
            renderer.text(
                    FontRegistry.ICON, closeBtnX + 2.0F, closeBtnY + 10.0F, 40.0F, "w", closeColor);
            float settingsIconX = headerX + headerW - 12.0F;
            float settingsIconY = headerY + barH / 2.0F;
            boolean settingsHovered =
                    lmx >= settingsIconX - closeBtnSize / 2.0F
                            && lmx <= settingsIconX + closeBtnSize / 2.0F
                            && lmy >= settingsIconY - closeBtnSize / 2.0F
                            && lmy <= settingsIconY + closeBtnSize / 2.0F;
            this.settingsIconHoverAnim.update();
            this.settingsIconHoverAnim.run(settingsHovered ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT);
            float settingsHT = this.settingsIconHoverAnim.get();
            int settingsColor =
                    ColorUtil.overCol(
                            ColorUtil.replAlpha(-1, 120), ColorUtil.replAlpha(-1, 255), settingsHT);
            renderer.textRight(
                    FontRegistry.ICON,
                    settingsIconX - 1.0F,
                    settingsIconY + 10.0F,
                    35.0F,
                    "n",
                    settingsColor);
            float sideW = 165.0F;
            float sideX = wX + pad;
            float sideY = headerY + barH + pad;
            float sideH = wH - pad * 2.0F - barH - pad;
            int sideBg = ColorUtil.getColor(255, 10);
            renderer.rect(sideX, sideY, sideW, sideH, 5.0F, sideBg);
            String[] tabNames = new String[] {"Экран", "Звук"};
            String[] tabIcons = new String[] {"f", "j"};
            float tabYStart = sideY + 7.0F;
            float tabH = 45.0F;
            float tabStepY = tabH + 9.0F;

            for (int t2 = 0; t2 < tabNames.length; t2++) {
                this.tabColorAnims[t2].update();
            }

            for (int t2 = 0; t2 < tabNames.length; t2++) {
                float tY = tabYStart + t2 * tabStepY;
                float tProgress = this.tabColorAnims[t2].get();
                int tabTextSel = ColorUtil.getColor(230, 230, 230);
                int tabTextUnsel = ColorUtil.getColor(150, 150, 155);
                int lightColor =
                        ColorUtil.overCol(
                                ColorUtil.getColor(0, 15), ColorUtil.getColor(0, 35), tProgress);
                int darkColor =
                        ColorUtil.overCol(
                                ColorUtil.getColor(255, 10),
                                ColorUtil.getColor(255, 25),
                                tProgress);
                renderer.rect(
                        sideX + 6.0F,
                        tY,
                        sideW - 12.0F,
                        tabH,
                        5.0F,
                        ColorUtil.overCol(lightColor, darkColor, 1.0F));
                renderer.text(
                        FontRegistry.SF_MEDIUM,
                        sideX + 20.0F,
                        tY + tabH / 2.0F - 5.0F + 12.0F,
                        24.0F,
                        tabNames[t2],
                        ColorUtil.overCol(tabTextUnsel, tabTextSel, tProgress));
                renderer.textRight(
                        FontRegistry.ICON,
                        sideX + sideW - 20.0F,
                        tY + tabH / 2.0F - 5.0F + 16.0F,
                        30.0F,
                        tabIcons[t2],
                        ColorUtil.overCol(tabTextUnsel, tabTextSel, tProgress));
            }

            float contentX = sideX + sideW + pad;
            float contentW = wW - pad * 2.0F - sideW - pad;
            int accentLight =
                    ColorUtil.overCol(
                            ColorUtil.getColor(165, 255, 165),
                            ColorUtil.getColor(180, 160, 255),
                            bgColorT);
            int accentDark =
                    ColorUtil.overCol(
                            ColorUtil.getColor(80, 180, 80),
                            ColorUtil.getColor(140, 120, 210),
                            bgColorT);
            int titleColor = ColorUtil.getColor(230, 230, 230);
            String[] tabTitles = new String[] {"Экран", "Звук"};
            renderer.text(
                    FontRegistry.SF_MEDIUM,
                    contentX + 16.0F,
                    sideY + 25.0F,
                    37.0F,
                    tabTitles[this.selectedTab],
                    titleColor);
            float titleAreaH = 42.0F;
            float scrollY = sideY + titleAreaH;
            float scrollH = sideH - titleAreaH;
            renderer.pushClipRect(contentX, scrollY - 10.0F, contentW, scrollH + 10.0F);
            this.tabTransitionAnim.update();
            float tT = this.tabTransitionAnim.get();
            float contentHeight = this.getContentHeight(this.selectedTab);
            this.scrollUtil.setMax(contentHeight, scrollH);
            this.scrollUtil.setEnabled(contentHeight > scrollH);
            this.scrollUtil.update();
            float scrollOffset = this.scrollUtil.getScroll();
            renderer.getTransformStack().pushTranslation(0.0F, scrollOffset);
            if (tT > 0.01F && tT < 0.99F) {
                float p = (float) Easings.CUBIC_OUT.ease(tT);
                renderer.pushAlpha(p);
                renderer.getTransformStack().pushTranslation(0.0F, (1.0F - p) * 20.0F);
                this.renderTabContent(
                        renderer,
                        this.selectedTab,
                        contentX,
                        scrollY,
                        contentW,
                        scrollH,
                        accentDark,
                        lmx,
                        lmy - scrollOffset);
                renderer.getTransformStack().pop();
                renderer.popAlpha();
            } else {
                this.renderTabContent(
                        renderer,
                        this.selectedTab,
                        contentX,
                        scrollY,
                        contentW,
                        scrollH,
                        accentDark,
                        lmx,
                        lmy - scrollOffset);
            }

            renderer.getTransformStack().pop();
            renderer.popClipRect();
            if (contentHeight > scrollH) {
                this.scrollUtil.render(
                        renderer, contentX + contentW - 4.0F, scrollY, 3.0F, scrollH, 1.0F);
            }

            if (this.draggingWindow) {
                this.windowOffX = this.dragStartOffX + (lmx - this.dragStartMouseX);
                this.windowOffY = this.dragStartOffY + (lmy - this.dragStartMouseY);
            }

            this.scaleAnim.update();
            this.menuScale = this.scaleAnim.get();
            if (this.resizingEdge != 0) {
                float dx = lmx - this.resizeStartMX;
                float dy = lmy - this.resizeStartMY;
                if (this.resizingEdge == 2 || this.resizingEdge == 6) {
                    this.windowH = Math.max(280.0F, this.resizeStartH + dy);
                }

                if (this.resizingEdge == 3 || this.resizingEdge == 6) {
                    this.windowW = Math.max(420.0F, this.resizeStartW + dx);
                }
            }

            if (wT >= 0.95F) {
                int edgeColor = ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), 40);
                float h = 18.0F;
                if (lmy >= wY + wH - h && lmy <= wY + wH && lmx >= wX && lmx <= wX + wW) {
                    renderer.rect(wX, wY + wH - 6.0F, wW, 6.0F, 0.0F, edgeColor);
                }

                if (lmx >= wX + wW - h && lmx <= wX + wW && lmy >= wY && lmy <= wY + wH) {
                    renderer.rect(wX + wW - 6.0F, wY, 6.0F, wH, 0.0F, edgeColor);
                }
            }

            renderer.popAlpha();
        }
    }

    public boolean clickWindow(float lx, float ly, int fbW, int fbH) {
        if (!this.windowOpen) {
            return false;
        } else {
            float wT2 = this.windowOpenAnim.get();
            if (wT2 < 0.95F) {
                return false;
            } else {
                float cX = fbW / 2.0F;
                float wX2 = cX + this.windowOffX - this.windowW / 2.0F;
                float wY2 = fbH / 2.0F + this.windowOffY - this.windowH / 2.0F;
                float wW2 = this.windowW;
                float wH2 = this.windowH;
                float pad2 = 9.0F;
                float barH = 45.0F;
                float headerX2 = wX2 + pad2;
                float headerY2 = wY2 + pad2;
                float headerW2 = wW2 - pad2 * 2.0F;
                float closeBtnSize = 28.0F;
                float closeBtnX = headerX2 + 12.0F;
                float closeBtnY = headerY2 + barH / 2.0F;
                if (lx >= closeBtnX - closeBtnSize / 2.0F
                        && lx <= closeBtnX + closeBtnSize / 2.0F
                        && ly >= closeBtnY - closeBtnSize / 2.0F
                        && ly <= closeBtnY + closeBtnSize / 2.0F) {
                    this.windowOpen = false;
                    this.windowOpenAnim.run(0.0, 0.4, Easings.CUBIC_IN);
                    return true;
                } else if (ly >= headerY2
                        && ly <= headerY2 + barH
                        && lx >= headerX2
                        && lx <= headerX2 + headerW2) {
                    this.draggingWindow = true;
                    this.dragStartMouseX = lx;
                    this.dragStartMouseY = ly;
                    this.dragStartOffX = this.windowOffX;
                    this.dragStartOffY = this.windowOffY;
                    return true;
                } else {
                    float sideX2 = wX2 + pad2;
                    float sideY2 = headerY2 + barH + pad2;
                    float sideW2 = 165.0F;
                    float tabYStart2 = sideY2 + 7.0F;
                    float tabH2 = 45.0F;
                    float tabStepY2 = tabH2 + 9.0F;
                    if (lx >= sideX2 && lx <= sideX2 + sideW2 && ly >= tabYStart2) {
                        for (int t = 0; t < 2; t++) {
                            float tY = tabYStart2 + t * tabStepY2;
                            if (ly >= tY && ly <= tY + tabH2) {
                                if (this.selectedTab != t) {
                                    this.prevSelectedTab = this.selectedTab;
                                    this.selectedTab = t;
                                    this.scrollUtil.reset();
                                    this.tabColorAnims[t].run(1.0, 0.35, Easings.CUBIC_OUT);

                                    for (int o = 0; o < 2; o++) {
                                        if (o != t) {
                                            this.tabColorAnims[o].run(0.0, 0.35, Easings.CUBIC_OUT);
                                        }
                                    }

                                    this.tabTransitionAnim.set(0.0);
                                    this.tabTransitionAnim.run(1.0, 1.0, Easings.QUINT_OUT);
                                    this.menuScaleState.expanded = false;
                                    this.menuScaleState.expandAnim.run(0.0, 0.25, Easings.CUBIC_IN);
                                    this.guiScaleState.expanded = false;
                                    this.guiScaleState.expandAnim.run(0.0, 0.25, Easings.CUBIC_IN);
                                }

                                return true;
                            }
                        }
                    }

                    float contX2 = sideX2 + sideW2 + pad2;
                    float contW2 = wW2 - pad2 * 2.0F - sideW2 - pad2;
                    float contH2 = wH2 - pad2 * 2.0F - barH - pad2;
                    float titleAreaH2 = 45.0F;
                    float scrollY2 = sideY2 + titleAreaH2;
                    float scrollH2 = contH2 - titleAreaH2;
                    if (lx >= contX2
                            && lx <= contX2 + contW2
                            && ly >= scrollY2
                            && ly <= scrollY2 + scrollH2) {
                        float sly = ly - this.scrollUtil.getScroll();
                        if (this.selectedTab == 0) {
                            float rowY = scrollY2 + -12.0F;
                            float msSelW = 80.0F;
                            float msSelBaseH = 32.0F;
                            float msSelX = contX2 + contW2 - 16.0F - msSelW;
                            float msSelY = rowY + 4.0F;
                            float msExpandH =
                                    MENU_SCALE_PRESETS.length
                                            * 32.0F
                                            * this.menuScaleState.expandAnim.get();
                            if (SettingRenderer.clickSelector(
                                    lx,
                                    sly,
                                    msSelX,
                                    msSelY,
                                    msSelW,
                                    msSelBaseH,
                                    msExpandH,
                                    this.menuScaleState,
                                    MENU_SCALE_LABELS,
                                    () -> {
                                        this.menuScale =
                                                MENU_SCALE_PRESETS[
                                                        this.menuScaleState.selectedIndex];
                                        this.scaleAnim.run(this.menuScale, 0.35, Easings.CUBIC_OUT);
                                        this.guiScaleState.expanded = false;
                                        this.guiScaleState.expandAnim.run(
                                                0.0, 0.25, Easings.CUBIC_IN);
                                        this.saveSettings();
                                    })) {
                                return true;
                            }

                            rowY +=
                                    40.0F
                                            + MENU_SCALE_PRESETS.length
                                                    * 32.0F
                                                    * this.menuScaleState.expandAnim.get()
                                            + -5.0F;
                            float gsSelW = 80.0F;
                            float gsSelBaseH = 32.0F;
                            float gsSelX = contX2 + contW2 - 16.0F - gsSelW;
                            float gsSelY = rowY + 4.0F;
                            float gsExpandH =
                                    GUI_SCALE_PRESETS.length
                                            * 32.0F
                                            * this.guiScaleState.expandAnim.get();
                            if (SettingRenderer.clickSelector(
                                    lx,
                                    sly,
                                    gsSelX,
                                    gsSelY,
                                    gsSelW,
                                    gsSelBaseH,
                                    gsExpandH,
                                    this.guiScaleState,
                                    GUI_SCALE_LABELS,
                                    () -> {
                                        MinecraftClient mc = MinecraftClient.getInstance();
                                        if (mc != null) {
                                            try {
                                                mc.options
                                                        .getGuiScale()
                                                        .setValue(
                                                                GUI_SCALE_PRESETS[
                                                                        this.guiScaleState
                                                                                .selectedIndex]);
                                                mc.onResolutionChanged();
                                            } catch (Exception var3) {
                                            }
                                        }

                                        this.menuScaleState.expanded = false;
                                        this.menuScaleState.expandAnim.run(
                                                0.0, 0.25, Easings.CUBIC_IN);
                                        this.saveSettings();
                                    })) {
                                return true;
                            }
                        }

                        if (this.selectedTab == 1) {
                            float rowYx = scrollY2 + -12.0F;

                            for (int i = 0; i < SOUND_CATS.length; i++) {
                                float sRowY = rowYx + i * 40.0F;
                                if (sRowY + 40.0F > scrollY2 + scrollH2) {
                                    break;
                                }

                                if (SettingRenderer.clickSlider(
                                        lx, sly, contX2, contW2, sRowY, i, this.soundSliderState)) {
                                    return true;
                                }
                            }
                        }
                    }

                    float rh = 18.0F;
                    boolean nearBot = ly >= wY2 + wH2 - rh && ly <= wY2 + wH2;
                    boolean nearRgt = lx >= wX2 + wW2 - rh && lx <= wX2 + wW2;
                    boolean inWindowX = lx >= wX2 && lx <= wX2 + wW2;
                    boolean inWindowY = ly >= wY2 && ly <= wY2 + wH2;
                    int edge = 0;
                    if (nearBot && nearRgt) {
                        edge = 6;
                    } else if (nearBot && inWindowX) {
                        edge = 2;
                    } else if (nearRgt && inWindowY) {
                        edge = 3;
                    }

                    if (edge != 0) {
                        this.resizingEdge = edge;
                        this.resizeStartMX = lx;
                        this.resizeStartMY = ly;
                        this.resizeStartW = this.windowW;
                        this.resizeStartH = this.windowH;
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    public void release(float lx, float ly, int fbW, int fbH) {
        if (this.windowOpen && !this.draggingWindow && this.resizingEdge == 0) {
            float cX = fbW / 2.0F;
            float wT3 = this.windowOpenAnim.get();
            if (wT3 >= 0.95F) {
                float wX3 = cX + this.windowOffX - this.windowW / 2.0F;
                float wY3 = fbH / 2.0F + this.windowOffY - this.windowH / 2.0F;
                float wW3 = this.windowW;
                float wH3 = this.windowH;
                if (!(lx >= wX3) || !(lx <= wX3 + wW3) || !(ly >= wY3) || !(ly <= wY3 + wH3)) {
                    this.windowOpen = false;
                    this.windowOpenAnim.run(0.0, 0.4, Easings.CUBIC_IN);
                }
            }
        }

        this.draggingWindow = false;
        this.resizingEdge = 0;
        if (this.soundSliderState.dragIndex >= 0) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc != null) {
                try {
                    mc.options.write();
                } catch (Exception var11) {
                }
            }

            this.soundSliderState.dragIndex = -1;
        }
    }

    public boolean keyPressed(int key) {
        if (key == 256 && this.windowOpen) {
            this.windowOpen = false;
            this.windowOpenAnim.run(0.0, 0.4, Easings.CUBIC_IN);
            return true;
        } else {
            return false;
        }
    }

    public boolean shouldCloseOnEsc() {
        if (this.windowOpen) {
            this.windowOpen = false;
            this.windowOpenAnim.run(0.0, 0.4, Easings.CUBIC_IN);
            return false;
        } else {
            return true;
        }
    }

    public void scrollWindow(double delta) {
        if (this.windowOpen) {
            this.scrollUtil.handleScroll(delta);
        }
    }

    private float getContentHeight(int tab) {
        if (tab == 0) {
            float msExpandT = this.menuScaleState.expandAnim.get();
            float h = 28.0F + MENU_SCALE_PRESETS.length * 32.0F * msExpandT + -5.0F;
            float gsExpandT = this.guiScaleState.expandAnim.get();
            return h + (40.0F + GUI_SCALE_PRESETS.length * 32.0F * gsExpandT);
        } else {
            return tab == 1 ? -12.0F + SOUND_CATS.length * 40.0F : 0.0F;
        }
    }

    private void renderTabContent(
            Renderer2D renderer,
            int tab,
            float cX,
            float cY,
            float cW,
            float cH,
            int accentColor,
            float lmx,
            float lmy) {
        float rowY = cY + -12.0F;
        if (tab == 0) {
            float msH =
                    SettingRenderer.renderSelector(
                            renderer,
                            cX,
                            rowY,
                            cW,
                            this.t("Масштаб Main screen", "Main screen scale"),
                            MENU_SCALE_LABELS,
                            this.menuScaleState,
                            accentColor,
                            lmx,
                            lmy);
            rowY += msH + -5.0F;
            SettingRenderer.renderSelector(
                    renderer,
                    cX,
                    rowY,
                    cW,
                    this.t("Масштаб интерфейса", "GUI scale"),
                    GUI_SCALE_LABELS,
                    this.guiScaleState,
                    accentColor,
                    lmx,
                    lmy);
        }

        if (tab == 1) {
            for (int i = 0; i < SOUND_CATS.length; i++) {
                float sRowY = rowY + i * 40.0F;
                if (sRowY + 40.0F > cY + cH) {
                    break;
                }

                String sLabel =
                        i < SOUND_LABELS_RU.length ? SOUND_LABELS_RU[i] : SOUND_CATS[i].getName();
                SettingRenderer.renderSlider(
                        renderer,
                        cX,
                        sRowY,
                        cW,
                        sLabel,
                        this.soundSliderState.volumeCache[i],
                        i,
                        this.soundSliderState,
                        accentColor,
                        lmx,
                        lmy);
            }
        }
    }

    private void saveSettings() {
        try {
            JsonObject obj = new JsonObject();
            obj.addProperty("menuScaleIndex", this.menuScaleState.selectedIndex);
            obj.addProperty("guiScaleIndex", this.guiScaleState.selectedIndex);
            obj.addProperty("blurEnabled", this.blurEnabled);
            obj.addProperty("showTime", this.showTime);
            obj.addProperty("animationsEnabled", this.animationsEnabled);
            obj.addProperty("bgIndex", this.selectedBgIndex);
            obj.addProperty("selectedLangMode", this.langState.selectedIndex);
            File f = new File(ConfigManager.configDirectory, "menu_settings.json");
            f.getParentFile().mkdirs();

            try (FileWriter w = new FileWriter(f)) {
                w.write(new GsonBuilder().setPrettyPrinting().create().toJson(obj));
            }
        } catch (Exception var8) {
        }
    }

    private void loadSettings() {
        try {
            File f = new File(ConfigManager.configDirectory, "menu_settings.json");
            if (!f.exists()) {
                return;
            }

            try (FileReader r = new FileReader(f)) {
                JsonObject obj = JsonParser.parseReader(r).getAsJsonObject();
                if (obj.has("menuScaleIndex")) {
                    this.menuScaleState.selectedIndex =
                            Math.max(
                                    0,
                                    Math.min(
                                            MENU_SCALE_PRESETS.length - 1,
                                            obj.get("menuScaleIndex").getAsInt()));
                    this.menuScale = MENU_SCALE_PRESETS[this.menuScaleState.selectedIndex];
                    this.scaleAnim.set(this.menuScale);
                }

                if (obj.has("guiScaleIndex")) {
                    this.guiScaleState.selectedIndex =
                            Math.max(
                                    0,
                                    Math.min(
                                            GUI_SCALE_PRESETS.length - 1,
                                            obj.get("guiScaleIndex").getAsInt()));
                }

                if (obj.has("blurEnabled")) {
                    this.blurEnabled = obj.get("blurEnabled").getAsBoolean();
                }

                if (obj.has("showTime")) {
                    this.showTime = obj.get("showTime").getAsBoolean();
                }

                if (obj.has("animationsEnabled")) {
                    this.animationsEnabled = obj.get("animationsEnabled").getAsBoolean();
                }

                if (obj.has("bgIndex")) {
                    this.selectedBgIndex =
                            Math.max(
                                    0,
                                    Math.min(
                                            BG_SHADER_PATHS.length - 1,
                                            obj.get("bgIndex").getAsInt()));
                }

                if (obj.has("selectedLangMode")) {
                    this.langState.selectedIndex =
                            Math.max(
                                    0,
                                    Math.min(
                                            LANG_MODES.length - 1,
                                            obj.get("selectedLangMode").getAsInt()));
                }
            }
        } catch (Exception var7) {
        }
    }
}
