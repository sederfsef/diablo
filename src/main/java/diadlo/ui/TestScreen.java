package diadlo.ui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import org.joml.Matrix3x2fStack;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import diadlo.Diadlo;
import diadlo.engine.autobuy.AutoBuyConfigManager;
import diadlo.engine.autobuy.AutoBuyItem;
import diadlo.engine.autobuy.ItemList;
import diadlo.engine.autosell.AutoSellConfigManager;
import diadlo.engine.autosell.AutoSellItemList;
import diadlo.event.EventInit;
import diadlo.event.EventManager;
import diadlo.event.render.RenderEvent;
import diadlo.module.impl.misc.ClickGui;
import diadlo.module.impl.player.AutoBuy;
import diadlo.module.impl.player.AutoSell;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.ui.gui.util.KeyMapper;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public class TestScreen extends Screen {
    public static final float WINDOW_WIDTH = 360.0F;
    public static final float WINDOW_HEIGHT = 250.0F;
    public static final float SIDEBAR_WIDTH = 105.0F;
    public static final float CORNER_RADIUS = 6.0F;
    public static final int WINDOW_COLOR = -15264235;
    public static final int OUTLINE_COLOR = 872415231;
    public static final int SEPARATOR_COLOR = 822083583;
    public static final int BOX_BG_COLOR = 369098751;
    public static final int BOX_OUTLINE_COLOR = 587202559;
    public static final float HEADER_LINE_Y_OFFSET = 30.0F;
    public static final int HEADER_LINE_COLOR = -14540512;
    public static boolean ONLY_BACKGROUND = true;
    private static final Identifier CHECK_ICON = Identifier.of("diadlo", "icons/gui/check.png");
    private static final Identifier XMARK_ICON = Identifier.of("diadlo", "icons/gui/xmark.png");
    private final List<TestScreen.ItemDrawEntry> itemsToDrawThisFrame = new ArrayList<>();
    private final List<TestScreen.ItemIconDraw> itemIconsToDraw = new ArrayList<>();
    private DrawContext currentDrawContext = null;
    private AutoBuyItem currentHoveredItem = null;
    private String headerSearchQuery = "";
    private boolean headerSearchFocused = false;
    private float headerSearchHoverAnim = 0.0F;
    private float headerSearchFocusAnim = 0.0F;
    private final float[] itemHoverAnims = new float[128];
    private AutoBuyItem editingItem = null;
    private String editingPriceText = "";
    private float priceBarAnim = 0.0F;
    private float headerPriceBarAnim = 1.0F;
    public final TestScreen.ScreenMode mode;
    private float addBtnHoverAnim = 0.0F;
    private float popupAnim = 0.0F;
    private long popupEndTime = 0L;
    private float windowX = -1.0F;
    private float windowY = -1.0F;
    private boolean isDragging = false;
    private float dragOffsetX = 0.0F;
    private float dragOffsetY = 0.0F;
    private int selectedTopTab = 2;
    private final float[] topTabAnimations = new float[] {0.0F, 0.0F, 1.0F, 0.0F};
    private float activeIndicatorOffset = -1.0F;
    private float activeContentTab = -1.0F;
    private final float[] tab0ToggleAnim = new float[8];
    private final float[] tab0BtnHoverAnim = new float[2];
    private final float[] tab0BtnPressAnim = new float[2];
    private boolean isBindingAutoSellKey = false;
    private final float[] sellModeTabAnims = new float[] {1.0F, 0.0F};
    private float sellModeIndicatorOffset = -1.0F;
    private float parserToggleAnim = 0.0F;
    private float parserSliderAnim = 90.0F;
    private final float[] parserBtnHoverAnim = new float[1];
    private final float[] parserBtnPressAnim = new float[1];
    private boolean isDraggingParserSlider = false;
    private float itemsScrollY = 0.0F;
    private float targetItemsScrollY = 0.0F;
    private String configNameText = "";
    private boolean configNameFocused = false;
    private float configNameAnim = 0.0F;
    private float configSaveBtnHoverAnim = 0.0F;
    private final float[] configHoverAnims = new float[128];
    private String activeConfigName = "";
    private int selectedTab = 0;
    private final float[] tabAnimations = new float[4];
    private final float[] bottomBoxAnimations = new float[2];
    private float topRightBoxAnim = 0.0F;
    private final float[][] slotAnimations = new float[4][512];
    private final float[][] hoverAnimations = new float[4][512];
    private final float[][] toggleAnimations = new float[4][16];
    private final float[][] buttonAnimations = new float[4][16];
    private int activeDraggingSlider = 0;
    private final float[] tabScrollY = new float[4];
    private final float[] targetTabScrollY = new float[4];
    private final float[] maxTabScroll = new float[4];
    private final float[] searchSlotAnimations = new float[512];
    private final float[] searchHoverAnimations = new float[512];
    private boolean searchFocused = false;
    private String searchQuery = "";
    private float searchScrollY = 0.0F;
    private float targetSearchScrollY = 0.0F;
    private float maxSearchScroll = 0.0F;
    private long lastFrameTime = 0L;
    private static volatile boolean eventRegistered = false;

    public void showCustomItemPopup() {
        this.popupEndTime = System.currentTimeMillis() + 6500L;
    }

    public List<AutoBuyItem> getAllItems() {
        return this.mode == TestScreen.ScreenMode.AUTO_SELL
                ? AutoSellItemList.getItems()
                : ItemList.getItems();
    }

    public AutoBuyItem getItemByName(String name) {
        return this.mode == TestScreen.ScreenMode.AUTO_SELL
                ? AutoSellItemList.getByName(name)
                : ItemList.getByName(name);
    }

    public List<String> getSavedConfigs() {
        return this.mode == TestScreen.ScreenMode.AUTO_SELL
                ? AutoSellConfigManager.getSavedConfigs()
                : AutoBuyConfigManager.getSavedConfigs();
    }

    private List<TestScreen.SearchResult> getSearchResults() {
        List<TestScreen.SearchResult> results = new ArrayList<>();
        if (this.searchQuery != null && !this.searchQuery.trim().isEmpty()) {
            String q = this.searchQuery.trim().toLowerCase(Locale.ROOT);
            List<AutoBuyItem> items = this.getAllItems();

            for (int i = 0; i < items.size(); i++) {
                AutoBuyItem item = items.get(i);
                String name = item.getName().toLowerCase(Locale.ROOT);
                if (name.contains(q)) {
                    results.add(new TestScreen.SearchResult(i, item));
                }
            }

            return results;
        } else {
            return results;
        }
    }

    public TestScreen() {
        this(TestScreen.ScreenMode.AUTO_BUY);
    }

    public TestScreen(TestScreen.ScreenMode mode) {
        super(
                Text.literal(
                        mode == TestScreen.ScreenMode.AUTO_SELL ? "Автопродажа" : "Автопокупка"));
        this.mode = mode != null ? mode : TestScreen.ScreenMode.AUTO_BUY;
        registerRenderHandler();
    }

    public static void registerRenderHandler() {
        if (!eventRegistered) {
            eventRegistered = true;
            EventManager.register(
                    new Object() {
                        @EventInit
                        public void onRender(RenderEvent event) {}
                    });
        }
    }

    protected void init() {
        super.init();
        if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
            AutoSellItemList.reloadIfWorldLoaded();
        } else {
            ItemList.reloadIfWorldLoaded();
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float sw = mc.getWindow().getScaledWidth();
            float sh = mc.getWindow().getScaledHeight();
            this.windowX = (sw - 360.0F) / 2.0F;
            this.windowY = (sh - 250.0F) / 2.0F;
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {}

    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        if (context != null && context.state != null) {
            context.state.clear();
        }

        this.currentDrawContext = context;
        RenderUtil.setCurrentDrawContext(context);
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null && Diadlo.isModInitialized()) {
            int fbW = mc.getWindow().getFramebufferWidth();
            int fbH = mc.getWindow().getFramebufferHeight();
            if (fbW > 0 && fbH > 0) {
                GlState.Snapshot snapshot = GlState.push();
                Framebuffer mainFb = mc.getFramebuffer();
                int tempFbo = 0;

                try {
                    if (mainFb != null
                            && mainFb.getColorAttachment() instanceof GlTexture glColor) {
                        tempFbo = GL30.glGenFramebuffers();
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, glColor.getGlId(), 0);
                        GL11.glDrawBuffer(36064);
                        if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                            GL30.glDeleteFramebuffers(tempFbo);
                            tempFbo = 0;
                        }
                    } else {
                        GL30.glBindFramebuffer(36160, 0);
                    }

                    Diadlo.ensureRendererInitialized();
                    Renderer2D renderer = Diadlo.getRenderer2D();
                    if (renderer != null) {
                        renderer.begin(fbW, fbH);

                        try {
                            this.renderWindow(renderer);
                        } finally {
                            renderer.end();
                        }
                    }
                } catch (Exception var26) {
                    System.err.println(
                            "[Diadlo client] TestScreen vector render error: " + var26.getMessage());
                } finally {
                    if (tempFbo != 0) {
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
                    }

                    GlState.pop(snapshot);
                    if (tempFbo != 0) {
                        GL30.glDeleteFramebuffers(tempFbo);
                    }
                }
            }
        }

        if (!this.itemIconsToDraw.isEmpty()) {
            float secondLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
            float footerH = 20.0F;
            float bottomLineY = this.windowY + 250.0F - footerH;
            float contentClipY = secondLineY + 2.0F;
            float contentClipH = bottomLineY - contentClipY - 2.0F;
            float contentStartX = this.windowX + 12.0F;
            float contentW = 336.0F;
            int sx1 = (int) Math.floor(contentStartX);
            int sy1 = (int) Math.floor(contentClipY);
            int sx2 = (int) Math.ceil(contentStartX + contentW);
            int sy2 = (int) Math.ceil(contentClipY + contentClipH);
            context.enableScissor(sx1, sy1, sx2, sy2);

            for (TestScreen.ItemIconDraw icon : this.itemIconsToDraw) {
                this.drawItemIcon(context, icon.stack, icon.screenX, icon.screenY, icon.size);
            }

            context.disableScissor();
            this.itemIconsToDraw.clear();
        }

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    public void close() {
        this.editingItem = null;
        this.editingPriceText = "";
        this.headerSearchFocused = false;
        this.configNameFocused = false;
        this.isBindingAutoSellKey = false;
        this.itemIconsToDraw.clear();
        super.close();
    }

    private void drawItemIcon(
            DrawContext drawContext, ItemStack stack, float x, float y, float size) {
        if (drawContext != null && stack != null && !stack.isEmpty()) {
            float s = size / 16.0F;
            Matrix3x2fStack matrices = drawContext.getMatrices();
            matrices.pushMatrix();
            matrices.translate(x, y);
            matrices.scale(s, s);

            try {
                drawContext.drawItem(stack, 0, 0);
            } catch (Throwable var11) {
                try {
                    if (stack.getItem() != null && stack.getItem() != Items.AIR) {
                        drawContext.drawItem(new ItemStack(stack.getItem()), 0, 0);
                    }
                } catch (Throwable var10) {
                }
            }

            matrices.popMatrix();
        }
    }

    private List<AutoBuyItem> getFilteredItems() {
        List<AutoBuyItem> all = this.getAllItems();
        if (this.headerSearchQuery != null && !this.headerSearchQuery.trim().isEmpty()) {
            String q = this.headerSearchQuery.trim().toLowerCase(Locale.ROOT);
            List<AutoBuyItem> filtered = new ArrayList<>();

            for (AutoBuyItem item : all) {
                if (item.getName().toLowerCase(Locale.ROOT).contains(q)) {
                    filtered.add(item);
                }
            }

            return filtered;
        } else {
            return all;
        }
    }

    private static String formatPrice(long price) {
        return price <= 0L ? "0" : String.format(Locale.ROOT, "%,d", price).replace(',', ' ');
    }

    private int getBoxCountPerRow(float totalAvailableW, float boxGap) {
        return Math.max(3, (int) Math.floor((totalAvailableW + boxGap) / (24.0F + boxGap)));
    }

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
                this.windowX = (sw - 360.0F) / 2.0F;
                this.windowY = (sh - 250.0F) / 2.0F;
            }

            this.windowX = MathHelper.clamp(this.windowX, 0.0F, Math.max(0.0F, sw - 360.0F));
            this.windowY = MathHelper.clamp(this.windowY, 0.0F, Math.max(0.0F, sh - 250.0F));
            r.pushScale(guiScale, 0.0F, 0.0F);
            float x = this.windowX;
            float y = this.windowY;
            float w = 360.0F;
            float h = 250.0F;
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
            float mx = (float) (mc.mouse.getX() / guiScale);
            float my = (float) (mc.mouse.getY() / guiScale);
            FontObject font =
                    FontRegistry.DELTA_SF_REGULAR != null
                            ? FontRegistry.DELTA_SF_REGULAR
                            : FontRegistry.SF_MEDIUM;
            AutoBuyItem detectedHoveredItem = null;
            if (Math.abs(2.0F - this.activeContentTab) < 0.5F) {
                float secondLineY = y + 30.0F + 6.0F + 19.0F + 6.0F;
                float footerH = 20.0F;
                float bottomLineY = y + 250.0F - footerH;
                float contentClipY = secondLineY + 2.0F;
                float contentClipH = bottomLineY - contentClipY - 2.0F;
                float tabH = 19.0F;
                float tabW = 108.0F;
                float rowGap = 6.0F;
                float[] tabXs =
                        new float[] {x + 12.0F, x + (w - tabW) / 2.0F, x + w - 12.0F - tabW};
                List<AutoBuyItem> displayItems = this.getFilteredItems();
                if (my >= contentClipY && my <= contentClipY + contentClipH) {
                    for (int k = 0; k < displayItems.size(); k++) {
                        int col = k % 3;
                        int row = k / 3;
                        float bx = tabXs[col];
                        float by = secondLineY + 8.0F + row * (tabH + rowGap) + this.itemsScrollY;
                        if (mx >= bx && mx <= bx + tabW && my >= by && my <= by + tabH) {
                            detectedHoveredItem = displayItems.get(k);
                            break;
                        }
                    }
                }
            }

            this.currentHoveredItem = detectedHoveredItem;
            if (ClickGui.blurHud.get()) {
                float blurStrength = ClickGui.blurStrengthHud.get().floatValue();
                r.blurSquircle(x, y, w, h, blurStrength, 0.0F, BorderRadius.all(6.0F), 1.0F);
            }

            r.drawSquircle(x, y, w, h, 0.0F, BorderRadius.all(6.0F), -15264235);
            r.drawOutlineRectangle(x, y, w, h, 6.0F, 0.5F, 872415231);
            FontObject headerIconFont = FontRegistry.ABUY != null ? FontRegistry.ABUY : font;
            String headerIcon = "C";
            float headerIconSize = 16.0F;
            float headerIconX = x + 12.0F;
            float headerIconY = y + 15.0F + 3.8F;
            r.text(
                    headerIconFont,
                    headerIconX,
                    headerIconY,
                    headerIconSize,
                    headerIcon,
                    hudIconColor);
            FontObject titleFont =
                    FontRegistry.DELTA_SF_MEDIUM != null
                            ? FontRegistry.DELTA_SF_MEDIUM
                            : FontRegistry.SF_MEDIUM;
            float headerIconW = r.measureText(headerIconFont, headerIcon, headerIconSize).width;
            float titleFontSize = 15.0F;
            float titleTextX = headerIconX + headerIconW + 6.0F;
            float titleTextY = y + 15.0F + 3.0F;
            String titleText =
                    this.mode == TestScreen.ScreenMode.AUTO_SELL ? "Auto Sell" : "Auto Buy";
            r.text(titleFont, titleTextX, titleTextY, titleFontSize, titleText, -1);
            float headerBarW = 108.0F;
            float headerBarH = 18.0F;
            float headerBarX = x + w - 12.0F - headerBarW;
            float headerBarY = y + (30.0F - headerBarH) / 2.0F;
            float targetPriceBarAnim = this.selectedTopTab == 2 ? 1.0F : 0.0F;
            this.headerPriceBarAnim =
                    this.headerPriceBarAnim
                            + (targetPriceBarAnim - this.headerPriceBarAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            if (this.headerPriceBarAnim > 0.001F) {
                float alpha = MathHelper.clamp(this.headerPriceBarAnim, 0.0F, 1.0F);
                float slideX = (1.0F - alpha) * 6.0F;
                r.pushAlpha(alpha);
                r.pushTranslation(slideX, 0.0F);
                this.renderHeaderSearchBar(
                        r,
                        headerBarX,
                        headerBarY,
                        headerBarW,
                        headerBarH,
                        mx - slideX,
                        my,
                        deltaSec,
                        hudIconColor,
                        font);
                r.popTransform();
                r.popAlpha();
            }

            r.rect(x, y + 30.0F, w, 0.6F, 0.0F, -14540512);
            float tabLineY = y + 30.0F;
            float tabY = tabLineY + 6.0F;
            headerIconSize = 19.0F;
            headerIconX = 79.5F;
            headerIconY = 5.0F;
            float[] tabXs = new float[] {x + 12.0F, x + 97.5F, x + 183.0F, x + 268.5F};
            FontObject[] tabFonts =
                    new FontObject[] {
                        FontRegistry.AUTOBUY,
                        FontRegistry.AUTOBUY,
                        FontRegistry.ABUY,
                        FontRegistry.ABUY
                    };
            String[] tabLabels = new String[] {"Прочее", "Парсер", "Предметы", "Конфиги"};
            String[] tabIcons = new String[] {"C", "B", "D", "A"};
            titleTextY = 12.0F;

            for (int i = 0; i < 4; i++) {
                headerBarW = tabXs[i];
                boolean hovered =
                        mx >= headerBarW
                                && mx <= headerBarW + headerIconX
                                && my >= tabY
                                && my <= tabY + headerIconSize;
                headerBarX = this.selectedTopTab == i ? 1.0F : (hovered ? 0.65F : 0.0F);
                this.topTabAnimations[i] =
                        this.topTabAnimations[i]
                                + (headerBarX - this.topTabAnimations[i])
                                        * Math.min(deltaSec * 14.0F, 1.0F);
                headerBarY = this.topTabAnimations[i];
                if (headerBarY > 0.01F) {
                    int bgColor = ColorUtil.getColor(29, 28, 27, (int) (255.0F * headerBarY));
                    r.drawSquircle(
                            headerBarW,
                            tabY,
                            headerIconX,
                            headerIconSize,
                            0.0F,
                            BorderRadius.all(headerIconY),
                            bgColor);
                    int outlineColor = ColorUtil.getColor(40, 39, 38, (int) (255.0F * headerBarY));
                    r.drawOutlineRectangle(
                            headerBarW,
                            tabY,
                            headerIconX,
                            headerIconSize,
                            headerIconY,
                            0.6F,
                            outlineColor);
                }

                int baseTextColor = -8618621;
                int activeTextColor = -1;
                int curTextColor =
                        ColorUtil.getOverallColorFrom(baseTextColor, activeTextColor, headerBarY);
                FontObject iconFont = tabFonts[i];
                String iconStr = tabIcons[i];
                String label = tabLabels[i];
                float iconSize = 14.0F;
                float iconW = r.measureText(iconFont, iconStr, iconSize).width;
                float textW = r.measureText(font, label, titleTextY).width;
                float iconGap = 3.5F;
                float totalContentW = iconW + iconGap + textW;
                float startX = headerBarW + (headerIconX - totalContentW) / 2.0F;
                float iconY = tabY + headerIconSize / 2.0F + 3.6F;
                int curIconColor =
                        ColorUtil.getOverallColorFrom(
                                ColorUtil.reAlphaInt(hudIconColor, 190), hudIconColor, headerBarY);
                r.text(iconFont, startX, iconY, iconSize, iconStr, curIconColor);
                float textX = startX + iconW + iconGap;
                float textY = tabY + headerIconSize / 2.0F + 2.8F;
                r.text(font, textX, textY, titleTextY, label, curTextColor);
            }

            float secondLineY = tabY + headerIconSize + 6.0F;
            headerBarW = 12.0F;
            r.rect(x + headerBarW, secondLineY, w - headerBarW * 2.0F, 0.6F, 0.0F, -14540512);
            headerBarH = tabXs[this.selectedTopTab] - x;
            if (this.activeIndicatorOffset < 0.0F) {
                this.activeIndicatorOffset = headerBarH;
            } else {
                this.activeIndicatorOffset =
                        this.activeIndicatorOffset
                                + (headerBarH - this.activeIndicatorOffset)
                                        * Math.min(deltaSec * 14.0F, 1.0F);
            }

            headerBarX = x + this.activeIndicatorOffset;
            r.rect(headerBarX, secondLineY - 0.1F, headerIconX, 0.8F, 0.0F, hudIconColor);
            if (this.activeContentTab < 0.0F) {
                this.activeContentTab = this.selectedTopTab;
            } else {
                this.activeContentTab =
                        this.activeContentTab
                                + (this.selectedTopTab - this.activeContentTab)
                                        * Math.min(deltaSec * 14.0F, 1.0F);
            }

            headerBarY = x + 12.0F;
            targetPriceBarAnim = x + w - 12.0F;
            float contentW = targetPriceBarAnim - headerBarY;
            float footerH = 20.0F;
            float bottomLineY = y + 250.0F - footerH;
            float contentClipY = secondLineY + 2.0F;
            float contentClipH = bottomLineY - contentClipY - 2.0F;
            r.pushClipRect(headerBarY, contentClipY, contentW, contentClipH);

            for (int t = 0; t < 4; t++) {
                float diff = t - this.activeContentTab;
                if (!(Math.abs(diff) > 1.2F)) {
                    float shiftX = diff * (contentW + 24.0F);
                    float alpha = MathHelper.clamp(1.0F - Math.abs(diff) * 1.0F, 0.0F, 1.0F);
                    if (!(alpha <= 0.01F)) {
                        r.pushAlpha(alpha);
                        r.pushTranslation(shiftX, 0.0F);
                        if (t == 0) {
                            this.renderOtherTab(
                                    r,
                                    headerBarY,
                                    targetPriceBarAnim,
                                    secondLineY,
                                    contentClipY,
                                    contentClipH,
                                    mx - shiftX,
                                    my,
                                    deltaSec,
                                    hudIconColor,
                                    font);
                        } else if (t == 1) {
                            this.renderParserTab(
                                    r,
                                    headerBarY,
                                    targetPriceBarAnim,
                                    secondLineY,
                                    contentClipY,
                                    contentClipH,
                                    mx - shiftX,
                                    my,
                                    deltaSec,
                                    hudIconColor,
                                    font);
                        } else if (t == 2) {
                            float rowGap = 6.0F;
                            List<AutoBuyItem> displayItems = this.getFilteredItems();
                            int totalRows = (displayItems.size() + 2) / 3;
                            float addBtnH = 19.0F;
                            float totalItemsH =
                                    8.0F
                                            + totalRows * (headerIconSize + rowGap)
                                            + 4.0F
                                            + addBtnH
                                            + 12.0F;
                            float maxScroll = Math.max(0.0F, totalItemsH - contentClipH);
                            this.targetItemsScrollY =
                                    MathHelper.clamp(this.targetItemsScrollY, -maxScroll, 0.0F);
                            this.itemsScrollY =
                                    this.itemsScrollY
                                            + (this.targetItemsScrollY - this.itemsScrollY)
                                                    * Math.min(deltaSec * 14.0F, 1.0F);
                            float localMx = mx - shiftX;
                            float localMy = my;
                            List<AutoBuyItem> allItems = this.getAllItems();
                            if (displayItems.isEmpty()) {
                                r.textCenter(
                                        font,
                                        headerBarY + contentW / 2.0F,
                                        contentClipY + contentClipH / 2.0F,
                                        13.0F,
                                        "Ничего не найдено",
                                        1895825407);
                            }

                            float itemBtnW = 108.0F;
                            float[] itemColXs =
                                    new float[] {
                                        x + 12.0F,
                                        x + (w - itemBtnW) / 2.0F,
                                        x + w - 12.0F - itemBtnW
                                    };

                            for (int kx = 0; kx < displayItems.size(); kx++) {
                                AutoBuyItem item = displayItems.get(kx);
                                int col = kx % 3;
                                int row = kx / 3;
                                float bx = itemColXs[col];
                                float by =
                                        secondLineY
                                                + 8.0F
                                                + row * (headerIconSize + rowGap)
                                                + this.itemsScrollY;
                                boolean hovered =
                                        localMx >= bx
                                                && localMx <= bx + itemBtnW
                                                && localMy >= by
                                                && localMy <= by + headerIconSize
                                                && localMy >= contentClipY
                                                && localMy <= contentClipY + contentClipH;
                                boolean isSelected = item.isEnabled() || this.editingItem == item;
                                int originalIdx = allItems.indexOf(item);
                                if (originalIdx < 0 || originalIdx >= this.itemHoverAnims.length) {
                                    originalIdx = 0;
                                }

                                float targetAnim = isSelected ? 1.0F : (hovered ? 0.65F : 0.0F);
                                this.itemHoverAnims[originalIdx] =
                                        this.itemHoverAnims[originalIdx]
                                                + (targetAnim - this.itemHoverAnims[originalIdx])
                                                        * Math.min(deltaSec * 14.0F, 1.0F);
                                float anim = this.itemHoverAnims[originalIdx];
                                if (!(by + headerIconSize < contentClipY)
                                        && !(by > contentClipY + contentClipH)) {
                                    if (anim > 0.01F) {
                                        int bgColor =
                                                ColorUtil.getColor(
                                                        29, 28, 27, (int) (255.0F * anim));
                                        r.drawSquircle(
                                                bx,
                                                by,
                                                itemBtnW,
                                                headerIconSize,
                                                0.0F,
                                                BorderRadius.all(headerIconY),
                                                bgColor);
                                        int outlineColor =
                                                ColorUtil.getColor(
                                                        40, 39, 38, (int) (255.0F * anim));
                                        r.drawOutlineRectangle(
                                                bx,
                                                by,
                                                itemBtnW,
                                                headerIconSize,
                                                headerIconY,
                                                0.6F,
                                                outlineColor);
                                    }

                                    int baseTextColor = -8618621;
                                    int activeTextColor = -1;
                                    int curTextColor =
                                            ColorUtil.getOverallColorFrom(
                                                    baseTextColor, activeTextColor, anim);
                                    float itemIconSize = 13.5F;
                                    float iconX = bx + 5.0F;
                                    float iconY = by + (headerIconSize - itemIconSize) / 2.0F;
                                    this.itemIconsToDraw.add(
                                            new TestScreen.ItemIconDraw(
                                                    item.getStack(),
                                                    iconX + shiftX,
                                                    iconY,
                                                    itemIconSize));
                                    FontObject itemFont =
                                            FontRegistry.SF_MEDIUM != null
                                                    ? FontRegistry.SF_MEDIUM
                                                    : font;
                                    float itemTextX = bx + 22.0F;
                                    float itemTextY = by + headerIconSize / 2.0F + 2.5F;
                                    float itemFontSize = 11.5F;
                                    float maxTextW = itemBtnW - 25.0F;
                                    String itemName = item.getName();
                                    String displayName = itemName;
                                    if (r.measureText(itemFont, itemName, itemFontSize).width
                                            > maxTextW) {
                                        while (displayName.length() > 2
                                                && r.measureText(
                                                                        itemFont,
                                                                        displayName + "..",
                                                                        itemFontSize)
                                                                .width
                                                        > maxTextW) {
                                            displayName =
                                                    displayName.substring(
                                                            0, displayName.length() - 1);
                                        }

                                        displayName = displayName + "..";
                                    }

                                    r.text(
                                            itemFont,
                                            itemTextX,
                                            itemTextY,
                                            itemFontSize,
                                            displayName,
                                            curTextColor);
                                }
                            }

                            float addBtnY =
                                    secondLineY
                                            + 8.0F
                                            + totalRows * (headerIconSize + rowGap)
                                            + 4.0F
                                            + this.itemsScrollY;
                            boolean addBtnHovered =
                                    localMx >= headerBarY
                                            && localMx <= headerBarY + contentW
                                            && localMy >= addBtnY
                                            && localMy <= addBtnY + addBtnH
                                            && localMy >= contentClipY
                                            && localMy <= contentClipY + contentClipH;
                            this.addBtnHoverAnim =
                                    this.addBtnHoverAnim
                                            + ((addBtnHovered ? 1.0F : 0.0F) - this.addBtnHoverAnim)
                                                    * Math.min(deltaSec * 14.0F, 1.0F);
                            if (addBtnY + addBtnH >= contentClipY
                                    && addBtnY <= contentClipY + contentClipH) {
                                int addBtnBg =
                                        ColorUtil.getOverallColorFrom(
                                                -14869477,
                                                ColorUtil.applyOpacity(hudIconColor, 0.2F),
                                                this.addBtnHoverAnim);
                                int addBtnOutline =
                                        ColorUtil.getOverallColorFrom(
                                                -14145754,
                                                ColorUtil.applyOpacity(hudIconColor, 0.7F),
                                                this.addBtnHoverAnim);
                                r.drawSquircle(
                                        headerBarY,
                                        addBtnY,
                                        contentW,
                                        addBtnH,
                                        0.0F,
                                        BorderRadius.all(headerIconY),
                                        addBtnBg);
                                r.drawOutlineRectangle(
                                        headerBarY,
                                        addBtnY,
                                        contentW,
                                        addBtnH,
                                        headerIconY,
                                        0.6F,
                                        addBtnOutline);
                                int addBtnTextColor =
                                        ColorUtil.getOverallColorFrom(
                                                -8618621, -1, this.addBtnHoverAnim);
                                r.textCenter(
                                        font,
                                        headerBarY + contentW / 2.0F,
                                        addBtnY + addBtnH / 2.0F + 2.5F,
                                        11.5F,
                                        "Добавить свой предмет",
                                        addBtnTextColor);
                            }

                            if (maxScroll > 0.0F) {
                                float scrollbarW = 1.5F;
                                float scrollbarX = x + w - headerBarW - scrollbarW;
                                float scrollbarH =
                                        Math.max(
                                                16.0F, contentClipH * (contentClipH / totalItemsH));
                                float scrollProgress = -this.itemsScrollY / maxScroll;
                                float scrollbarY =
                                        contentClipY + scrollProgress * (contentClipH - scrollbarH);
                                r.drawSquircle(
                                        scrollbarX,
                                        scrollbarY,
                                        scrollbarW,
                                        scrollbarH,
                                        0.0F,
                                        BorderRadius.all(0.75F),
                                        822083583);
                            }
                        } else if (t == 3) {
                            this.renderConfigsTab(
                                    r,
                                    headerBarY,
                                    targetPriceBarAnim,
                                    secondLineY,
                                    contentClipY,
                                    contentClipH,
                                    mx - shiftX,
                                    my,
                                    deltaSec,
                                    hudIconColor,
                                    font);
                        }

                        r.popTransform();
                        r.popAlpha();
                    }
                }
            }

            r.popClipRect();
            r.rect(x + headerBarW, bottomLineY, w - headerBarW * 2.0F, 0.6F, 0.0F, -14540512);
            float footerTextY = bottomLineY + footerH / 2.0F;
            float footerFontSize = 12.0F;
            int footerColor = -8618621;
            int selectedCount = 0;

            for (AutoBuyItem it : this.getAllItems()) {
                if (it.isEnabled()) {
                    selectedCount++;
                }
            }

            String footerStatus = selectedCount > 0 ? "Выбрано предметов" : "Предметы не выбраны";
            String footerCount = String.valueOf(selectedCount);
            float footerLeftX = x + headerBarW + 2.0F;
            r.text(font, footerLeftX, footerTextY, footerFontSize, footerStatus, footerColor);
            float countW = r.measureText(font, footerCount, footerFontSize).width;
            float footerRightX = x + w - headerBarW - 2.0F - countW;
            r.text(font, footerRightX, footerTextY, footerFontSize, footerCount, footerColor);
            boolean popupActive = System.currentTimeMillis() < this.popupEndTime;
            float targetPopup = popupActive ? 1.0F : 0.0F;
            this.popupAnim =
                    this.popupAnim
                            + (targetPopup - this.popupAnim) * Math.min(deltaSec * 10.0F, 1.0F);
            if (this.popupAnim > 0.005F) {
                headerIconSize = MathHelper.clamp(this.popupAnim, 0.0F, 1.0F);
                headerIconX = w - 24.0F;
                headerIconY = 46.0F;
                float cardX = x + 12.0F;
                headerIconW = y + 250.0F - 20.0F - headerIconY - 6.0F;
                titleFontSize = (float) ((1.0 - Easings.QUART_OUT.ease(headerIconSize)) * 14.0);
                titleTextX = headerIconW + titleFontSize;
                r.pushAlpha(headerIconSize);
                r.drawSquircle(
                        cardX,
                        titleTextX,
                        headerIconX,
                        headerIconY,
                        0.0F,
                        BorderRadius.all(6.0F),
                        -182970602);
                FontObject textFont =
                        FontRegistry.DELTA_SF_REGULAR != null
                                ? FontRegistry.DELTA_SF_REGULAR
                                : font;
                float textStartX = cardX + 10.0F;
                headerBarW = 10.2F;
                headerBarH = 11.5F;
                String line1 = "Сначало включи функцию ItemDumper в категории Misc,";
                String line2 = "настрой её и нажми заданную клавишу в её настройках,";
                String line3 = "притом держа в руке предмет который хочешь добавить.";
                r.text(textFont, textStartX, titleTextX + 12.0F, headerBarW, line1, -1);
                r.text(
                        textFont,
                        textStartX,
                        titleTextX + 12.0F + headerBarH,
                        headerBarW,
                        line2,
                        -2960684);
                r.text(
                        textFont,
                        textStartX,
                        titleTextX + 12.0F + headerBarH * 2.0F,
                        headerBarW,
                        line3,
                        -5197644);
                r.popAlpha();
            }

            if (ONLY_BACKGROUND) {
                r.popScale();
            } else {
                float textX = x + 7.0F;
                float textY = y + 8.0F + 10.0F;
                String title = "Автопокупка";
                int textColor = ColorUtil.getColor(255, 255, 255, 205);
                r.text(FontRegistry.SF_MEDIUM, textX, textY, 24.0F, title, textColor);
                headerIconY = r.measureText(FontRegistry.SF_MEDIUM, title, 24.0F).width;
                float iconSize = 46.0F;
                headerIconW = textX + headerIconY + 5.0F;
                titleFontSize = textY + 3.5F;
                r.text(
                        FontRegistry.ICONWATER,
                        headerIconW,
                        titleFontSize,
                        iconSize,
                        "W",
                        hudIconColor);
                titleTextX = 105.0F;
                titleTextY = x + titleTextX;
                float horizontalLineY = y + 30.0F;
                headerBarW = 0.3F;
                r.rect(titleTextY, y, headerBarW, h, 0.0F, 822083583);
                r.rect(x, horizontalLineY, w, 0.6F, 0.0F, -14540512);
                mx = (float) (mc.mouse.getX() / guiScale);
                my = (float) (mc.mouse.getY() / guiScale);
                boolean inSearchMode = !this.searchQuery.trim().isEmpty();
                headerBarX = 76.0F;
                headerBarY = 18.0F;
                targetPriceBarAnim = x + w - headerBarX - 10.0F;
                contentW = y + (horizontalLineY - y - headerBarY) / 2.0F;
                footerH = 4.0F;
                boolean trHovered =
                        mx >= targetPriceBarAnim
                                && mx <= targetPriceBarAnim + headerBarX
                                && my >= contentW
                                && my <= contentW + headerBarY;
                contentClipY = this.searchFocused ? 1.0F : (trHovered ? 0.38F : 0.0F);
                this.topRightBoxAnim =
                        this.topRightBoxAnim
                                + (contentClipY - this.topRightBoxAnim)
                                        * Math.min(deltaSec * 14.0F, 1.0F);
                contentClipH = this.topRightBoxAnim;
                int trOutlineColor =
                        ColorUtil.getOverallColorFrom(
                                587202559,
                                ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                                contentClipH);
                footerFontSize = 0.3F + 0.2F * contentClipH;
                if (contentClipH > 0.01F) {
                    r.drawSquircle(
                            targetPriceBarAnim,
                            contentW,
                            headerBarX,
                            headerBarY,
                            0.0F,
                            BorderRadius.all(footerH),
                            ColorUtil.getColor(
                                    wIconR, wIconG, wIconB, (int) (22.0F * contentClipH)));
                }

                r.drawOutlineRectangle(
                        targetPriceBarAnim,
                        contentW,
                        headerBarX,
                        headerBarY,
                        footerH,
                        footerFontSize,
                        trOutlineColor);
                footerColor =
                        ColorUtil.getOverallColorFrom(
                                1224736767,
                                ColorUtil.getColor(wIconR, wIconG, wIconB, 255),
                                contentClipH);
                if (FontRegistry.ICONSMINCED != null) {
                    float sIconSize = 20.5F;
                    float sIconX = targetPriceBarAnim + 4.5F;
                    float sIconY = contentW + headerBarY / 2.0F + 4.1F;
                    r.text(FontRegistry.ICONSMINCED, sIconX, sIconY, sIconSize, "l", footerColor);
                }

                FontObject searchFont =
                        FontRegistry.DELTA_SF_REGULAR != null
                                ? FontRegistry.DELTA_SF_REGULAR
                                : FontRegistry.SF_MEDIUM;
                float sTextX = targetPriceBarAnim + 22.5F;
                float sTextY = contentW + headerBarY / 2.0F + 2.5F;
                footerLeftX = 0.0F;
                if (this.searchQuery.isEmpty()) {
                    int placeholderColor =
                            ColorUtil.getOverallColorFrom(956301311, 1711276031, contentClipH);
                    r.text(searchFont, sTextX, sTextY, 13.0F, "Поиск...", placeholderColor);
                } else {
                    String queryText = this.searchQuery;
                    footerRightX = headerBarX - 27.0F;
                    if (r.measureText(searchFont, queryText, 13.0F).width > footerRightX) {
                        while (queryText.length() > 1
                                && r.measureText(searchFont, queryText, 13.0F).width
                                        > footerRightX) {
                            queryText = queryText.substring(1);
                        }
                    }

                    footerLeftX = r.measureText(searchFont, queryText, 13.0F).width;
                    int queryColor = ColorUtil.getColor(255, 255, 255, 230);
                    r.text(searchFont, sTextX, sTextY, 13.0F, queryText, queryColor);
                }

                if (this.searchFocused && !this.searchQuery.isEmpty()) {
                    countW = (float) (Math.sin(System.currentTimeMillis() / 160.0) * 0.5 + 0.5);
                    if (countW > 0.04F) {
                        int cursorColor =
                                ColorUtil.getColor(255, 255, 255, (int) (235.0F * countW));
                        float curX = sTextX + footerLeftX + 1.0F;
                        float curY = sTextY + 1.0F;
                        r.text(searchFont, curX, curY, 13.0F, "_", cursorColor);
                    }
                }

                String[] tabNames = new String[] {"Предметы", "Настройки", "Парсер", "Прочее"};
                String[] tabIconsx = new String[] {"f", "c", "b", "e"};
                float tabW = 85.0F;
                float tabStartX = x + 10.0F;
                float tabH = 19.0F;
                float tabGap = 4.0F;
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
                        "РАЗДЕЛЫ",
                        sectionHeaderColor);

                for (int j = 0; j < tabNames.length; j++) {
                    float ty = tabStartY + j * (tabH + tabGap);
                    boolean hoveredx =
                            mx >= tabStartX
                                    && mx <= tabStartX + tabW
                                    && my >= ty
                                    && my <= ty + tabH;
                    float targetAnim =
                            !inSearchMode && this.selectedTab == j
                                    ? 1.0F
                                    : (hoveredx ? 0.38F : 0.0F);
                    this.tabAnimations[j] =
                            this.tabAnimations[j]
                                    + (targetAnim - this.tabAnimations[j])
                                            * Math.min(deltaSec * 14.0F, 1.0F);
                    float anim = this.tabAnimations[j];
                    int curOutlineColor =
                            ColorUtil.getOverallColorFrom(
                                    587202559,
                                    ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                                    anim);
                    int curIconColor =
                            ColorUtil.getOverallColorFrom(
                                    1224736767,
                                    ColorUtil.getColor(wIconR, wIconG, wIconB, 255),
                                    anim);
                    int curTextColor =
                            ColorUtil.getOverallColorFrom(
                                    1224736767,
                                    ColorUtil.getColor(wIconR, wIconG, wIconB, 255),
                                    anim);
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
                    if (FontRegistry.ICON != null) {
                        float curIconSize = 18.0F;
                        float curIconX = tabStartX + 5.5F;
                        float curIconY = ty + tabH / 2.0F + 4.0F;
                        r.text(
                                FontRegistry.ICON,
                                curIconX,
                                curIconY,
                                curIconSize,
                                tabIconsx[j],
                                curIconColor);
                    }

                    float curTextX = tabStartX + 21.0F;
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
                float bottomBox2Y = y + 250.0F - 12.0F - bottomBoxH;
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
                        "ДЕЙСТВИЯ",
                        sectionHeaderColor);

                for (int kx = 0; kx < 2; kx++) {
                    float bby = bottomBoxYs[kx];
                    boolean bHovered =
                            mx >= tabStartX
                                    && mx <= tabStartX + bottomBoxW
                                    && my >= bby
                                    && my <= bby + bottomBoxH;
                    float targetAnimx = bHovered ? 0.38F : 0.0F;
                    this.bottomBoxAnimations[kx] =
                            this.bottomBoxAnimations[kx]
                                    + (targetAnimx - this.bottomBoxAnimations[kx])
                                            * Math.min(deltaSec * 14.0F, 1.0F);
                    float animx = this.bottomBoxAnimations[kx];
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
                                bottomIcons[kx],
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
                            bottomLabels[kx],
                            curTextColorx);
                }

                float contentStartX = titleTextY + 10.0F;
                float contentEndX = x + 360.0F - 10.0F;
                float totalAvailableW = contentEndX - contentStartX;
                float visibleTop = horizontalLineY + 4.0F;
                float visibleBottom = y + 250.0F - 6.0F;
                float visibleHeight = visibleBottom - visibleTop;
                if (inSearchMode) {
                    List<TestScreen.SearchResult> searchResults = this.getSearchResults();
                    float boxGap = 5.0F;
                    float cardW = 24.0F;
                    float cardH = 24.0F;
                    int boxCountPerRow = this.getBoxCountPerRow(totalAvailableW, boxGap);
                    float actualStartX =
                            contentStartX
                                    + Math.max(
                                            0.0F,
                                            (totalAvailableW
                                                            - (boxCountPerRow * cardW
                                                                    + (boxCountPerRow - 1)
                                                                            * boxGap))
                                                    / 2.0F);
                    float boxRounding = 4.5F;
                    if (searchResults.isEmpty()) {
                        FontObject emptyFont =
                                FontRegistry.DELTA_SF_REGULAR != null
                                        ? FontRegistry.DELTA_SF_REGULAR
                                        : FontRegistry.SF_MEDIUM;
                        r.textCenter(
                                emptyFont,
                                contentStartX + totalAvailableW / 2.0F,
                                visibleTop + visibleHeight / 2.0F,
                                14.5F,
                                "Ничего не найдено",
                                1224736767);
                    } else {
                        int totalRowsx =
                                (searchResults.size() + boxCountPerRow - 1) / boxCountPerRow;
                        float totalContentH =
                                16.0F + totalRowsx * (cardH + boxGap) - boxGap + 16.0F;
                        this.maxSearchScroll = Math.max(0.0F, totalContentH - visibleHeight);
                        this.targetSearchScrollY =
                                MathHelper.clamp(
                                        this.targetSearchScrollY, -this.maxSearchScroll, 0.0F);
                        this.searchScrollY =
                                this.searchScrollY
                                        + (this.targetSearchScrollY - this.searchScrollY)
                                                * Math.min(deltaSec * 14.0F, 1.0F);
                        r.pushClipRect(
                                titleTextY + 1.0F,
                                visibleTop,
                                x + 360.0F - titleTextY - 2.0F,
                                visibleHeight);

                        for (int i = 0; i < searchResults.size(); i++) {
                            TestScreen.SearchResult res = searchResults.get(i);
                            int colx = i % boxCountPerRow;
                            int rowx = i / boxCountPerRow;
                            float bxx = actualStartX + colx * (cardW + boxGap);
                            float byx =
                                    visibleTop
                                            + 16.0F
                                            + rowx * (cardH + boxGap)
                                            + this.searchScrollY;
                            if (!(byx + cardH < visibleTop - 5.0F)
                                    && !(byx > visibleBottom + 5.0F)) {
                                boolean cardHovered =
                                        mx >= bxx
                                                && mx <= bxx + cardW
                                                && my >= byx
                                                && my <= byx + cardH
                                                && my >= visibleTop
                                                && my <= visibleBottom;
                                boolean isSelectedx = res.item.isEnabled();
                                float targetAnimxx =
                                        isSelectedx ? 1.0F : (cardHovered ? 0.38F : 0.0F);
                                int animIdx = i < this.searchSlotAnimations.length ? i : 0;
                                this.searchSlotAnimations[animIdx] =
                                        this.searchSlotAnimations[animIdx]
                                                + (targetAnimxx
                                                                - this.searchSlotAnimations[
                                                                        animIdx])
                                                        * Math.min(deltaSec * 14.0F, 1.0F);
                                float cardAnim = this.searchSlotAnimations[animIdx];
                                int curCardOutlineColor =
                                        ColorUtil.getOverallColorFrom(
                                                587202559,
                                                ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                                                cardAnim);
                                float curCardThickness = 0.4F + 0.25F * cardAnim;
                                if (cardAnim > 0.01F) {
                                    r.drawSquircle(
                                            bxx,
                                            byx,
                                            cardW,
                                            cardH,
                                            0.0F,
                                            BorderRadius.all(boxRounding),
                                            ColorUtil.getColor(
                                                    wIconR,
                                                    wIconG,
                                                    wIconB,
                                                    (int) (22.0F * cardAnim)));
                                }

                                r.drawOutlineRectangle(
                                        bxx,
                                        byx,
                                        cardW,
                                        cardH,
                                        boxRounding,
                                        curCardThickness,
                                        curCardOutlineColor);
                                this.itemsToDrawThisFrame.add(
                                        new TestScreen.ItemDrawEntry(
                                                res.item.getStack(),
                                                bxx + 12.0F,
                                                byx + 12.0F,
                                                cardAnim));
                                float targetHover = cardHovered ? 1.0F : 0.0F;
                                int hIdx = i < this.searchHoverAnimations.length ? i : 0;
                                this.searchHoverAnimations[hIdx] =
                                        this.searchHoverAnimations[hIdx]
                                                + (targetHover - this.searchHoverAnimations[hIdx])
                                                        * Math.min(deltaSec * 16.0F, 1.0F);
                            }
                        }

                        FontObject sFont =
                                FontRegistry.DELTA_SF_REGULAR != null
                                        ? FontRegistry.DELTA_SF_REGULAR
                                        : FontRegistry.SF_MEDIUM;
                        float sFontSize = 13.5F;

                        for (int ix = 0; ix < searchResults.size(); ix++) {
                            int hIdx = ix < this.searchHoverAnimations.length ? ix : 0;
                            float hAnim = this.searchHoverAnimations[hIdx];
                            if (hAnim > 0.01F) {
                                TestScreen.SearchResult res = searchResults.get(ix);
                                int colx = ix % boxCountPerRow;
                                int rowx = ix / boxCountPerRow;
                                float bxx = actualStartX + colx * (cardW + boxGap);
                                float byx =
                                        visibleTop
                                                + 16.0F
                                                + rowx * (cardH + boxGap)
                                                + this.searchScrollY;
                                if (!(byx + cardH < visibleTop - 20.0F)
                                        && !(byx > visibleBottom + 5.0F)) {
                                    int alpha = (int) Math.min(255.0F, 255.0F * hAnim);
                                    int textCol = ColorUtil.getColor(255, 255, 255, alpha);
                                    String priceSuffix =
                                            res.item.getMaxPrice() > 0L
                                                    ? " [" + res.item.getMaxPrice() + " $]"
                                                    : "";
                                    r.textCenter(
                                            sFont,
                                            bxx + cardW / 2.0F,
                                            byx - 3.0F,
                                            sFontSize,
                                            res.name + priceSuffix,
                                            textCol);
                                }
                            }
                        }

                        if (this.maxSearchScroll > 0.0F) {
                            float scrollbarW = 2.0F;
                            float scrollbarX = x + 360.0F - 6.0F;
                            float scrollbarH =
                                    Math.max(
                                            16.0F, visibleHeight * (visibleHeight / totalContentH));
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
                } else if (this.selectedTab != 0) {
                    this.renderControlsTab(
                            r,
                            this.selectedTab,
                            contentStartX,
                            contentEndX,
                            visibleTop,
                            visibleBottom,
                            visibleHeight,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            titleTextY,
                            x);
                } else {
                    List<AutoBuyItem> items = this.getAllItems();
                    float boxGap = 5.0F;
                    float cardW = 24.0F;
                    float cardH = 24.0F;
                    int boxCountPerRow = this.getBoxCountPerRow(totalAvailableW, boxGap);
                    float actualStartX =
                            contentStartX
                                    + Math.max(
                                            0.0F,
                                            (totalAvailableW
                                                            - (boxCountPerRow * cardW
                                                                    + (boxCountPerRow - 1)
                                                                            * boxGap))
                                                    / 2.0F);
                    float boxRounding = 4.5F;
                    int totalRowsx = (items.size() + boxCountPerRow - 1) / boxCountPerRow;
                    float totalContentH = 16.0F + totalRowsx * (cardH + boxGap) - boxGap + 16.0F;
                    this.maxTabScroll[0] = Math.max(0.0F, totalContentH - visibleHeight);
                    this.targetTabScrollY[0] =
                            MathHelper.clamp(this.targetTabScrollY[0], -this.maxTabScroll[0], 0.0F);
                    this.tabScrollY[0] =
                            this.tabScrollY[0]
                                    + (this.targetTabScrollY[0] - this.tabScrollY[0])
                                            * Math.min(deltaSec * 14.0F, 1.0F);
                    r.pushClipRect(
                            titleTextY + 1.0F,
                            visibleTop,
                            x + 360.0F - titleTextY - 2.0F,
                            visibleHeight);

                    for (int ixx = 0; ixx < items.size(); ixx++) {
                        int colx = ixx % boxCountPerRow;
                        int rowx = ixx / boxCountPerRow;
                        float bxx = actualStartX + colx * (cardW + boxGap);
                        float byx =
                                visibleTop + 16.0F + rowx * (cardH + boxGap) + this.tabScrollY[0];
                        if (!(byx + cardH < visibleTop - 5.0F) && !(byx > visibleBottom + 5.0F)) {
                            boolean cardHovered =
                                    mx >= bxx
                                            && mx <= bxx + cardW
                                            && my >= byx
                                            && my <= byx + cardH
                                            && my >= visibleTop
                                            && my <= visibleBottom;
                            boolean isSelectedx = items.get(ixx).isEnabled();
                            float targetAnimxx = isSelectedx ? 1.0F : (cardHovered ? 0.38F : 0.0F);
                            int aIdx = ixx < this.slotAnimations[0].length ? ixx : 0;
                            this.slotAnimations[0][aIdx] =
                                    this.slotAnimations[0][aIdx]
                                            + (targetAnimxx - this.slotAnimations[0][aIdx])
                                                    * Math.min(deltaSec * 14.0F, 1.0F);
                            float cardAnim = this.slotAnimations[0][aIdx];
                            int curCardOutlineColor =
                                    ColorUtil.getOverallColorFrom(
                                            587202559,
                                            ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                                            cardAnim);
                            float curCardThickness = 0.4F + 0.25F * cardAnim;
                            if (cardAnim > 0.01F) {
                                r.drawSquircle(
                                        bxx,
                                        byx,
                                        cardW,
                                        cardH,
                                        0.0F,
                                        BorderRadius.all(boxRounding),
                                        ColorUtil.getColor(
                                                wIconR, wIconG, wIconB, (int) (22.0F * cardAnim)));
                            }

                            r.drawOutlineRectangle(
                                    bxx,
                                    byx,
                                    cardW,
                                    cardH,
                                    boxRounding,
                                    curCardThickness,
                                    curCardOutlineColor);
                            this.itemsToDrawThisFrame.add(
                                    new TestScreen.ItemDrawEntry(
                                            items.get(ixx).getStack(),
                                            bxx + 12.0F,
                                            byx + 12.0F,
                                            cardAnim));
                            float targetHover = cardHovered ? 1.0F : 0.0F;
                            int hIdx = ixx < this.hoverAnimations[0].length ? ixx : 0;
                            this.hoverAnimations[0][hIdx] =
                                    this.hoverAnimations[0][hIdx]
                                            + (targetHover - this.hoverAnimations[0][hIdx])
                                                    * Math.min(deltaSec * 16.0F, 1.0F);
                        }
                    }

                    font =
                            FontRegistry.DELTA_SF_REGULAR != null
                                    ? FontRegistry.DELTA_SF_REGULAR
                                    : FontRegistry.SF_MEDIUM;
                    float fontSize = 13.5F;

                    for (int ixxx = 0; ixxx < items.size(); ixxx++) {
                        int hIdx = ixxx < this.hoverAnimations[0].length ? ixxx : 0;
                        float hAnim = this.hoverAnimations[0][hIdx];
                        if (hAnim > 0.01F) {
                            int colx = ixxx % boxCountPerRow;
                            int rowx = ixxx / boxCountPerRow;
                            float bxx = actualStartX + colx * (cardW + boxGap);
                            float byx =
                                    visibleTop
                                            + 16.0F
                                            + rowx * (cardH + boxGap)
                                            + this.tabScrollY[0];
                            if (!(byx + cardH < visibleTop - 20.0F)
                                    && !(byx > visibleBottom + 5.0F)) {
                                int alpha = (int) Math.min(255.0F, 255.0F * hAnim);
                                int textCol = ColorUtil.getColor(255, 255, 255, alpha);
                                String priceSuffix =
                                        items.get(ixxx).getMaxPrice() > 0L
                                                ? " [" + items.get(ixxx).getMaxPrice() + " $]"
                                                : "";
                                String cleanName = items.get(ixxx).getName() + priceSuffix;
                                r.textCenter(
                                        font,
                                        bxx + cardW / 2.0F,
                                        byx - 3.0F,
                                        fontSize,
                                        cleanName,
                                        textCol);
                            }
                        }
                    }

                    if (this.maxTabScroll[0] > 0.0F) {
                        float scrollbarW = 2.0F;
                        float scrollbarX = x + 360.0F - 6.0F;
                        float scrollbarH =
                                Math.max(16.0F, visibleHeight * (visibleHeight / totalContentH));
                        float scrollProgress = -this.tabScrollY[0] / this.maxTabScroll[0];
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

                r.popScale();
            }
        }
    }

    private void renderControlsTab(
            Renderer2D r,
            int tabIndex,
            float contentStartX,
            float contentEndX,
            float visibleTop,
            float visibleBottom,
            float visibleHeight,
            float mx,
            float my,
            float deltaSec,
            int wIconR,
            int wIconG,
            int wIconB,
            float verticalLineX,
            float windowOriginX) {
        FontObject fontTitle =
                FontRegistry.DELTA_SF_REGULAR != null
                        ? FontRegistry.DELTA_SF_REGULAR
                        : FontRegistry.SF_MEDIUM;
        FontObject fontValue =
                FontRegistry.DELTA_SF_REGULAR != null
                        ? FontRegistry.DELTA_SF_REGULAR
                        : FontRegistry.SF_MEDIUM;
        r.pushClipRect(
                verticalLineX + 1.0F,
                visibleTop,
                windowOriginX + 360.0F - verticalLineX - 2.0F,
                visibleHeight);
        float curY = visibleTop + 14.0F + this.tabScrollY[tabIndex];
        if (tabIndex == 1) {
            AutoBuy ab = AutoBuy.getInstance();
            boolean isRunning = ab != null && ab.isEnable();
            curY =
                    this.renderToggle(
                            r,
                            1,
                            0,
                            "Авто-покупка",
                            isRunning,
                            curY,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
            curY =
                    this.renderToggle(
                            r,
                            1,
                            1,
                            "AntiAfk",
                            AutoBuy.antiAfk.get(),
                            curY,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
            curY =
                    this.renderToggle(
                            r,
                            1,
                            2,
                            "Оценка шалкеров",
                            AutoBuy.shulkerValuation.get(),
                            curY,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
            curY =
                    this.renderButton(
                            r,
                            0,
                            "Запустить",
                            curY + 4.0F,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
            List<AutoBuyItem> selectedItems = new ArrayList<>();

            for (AutoBuyItem it : this.getAllItems()) {
                if (it.isEnabled()) {
                    selectedItems.add(it);
                }
            }

            curY += 8.0F;
            r.rect(
                    contentStartX + 4.0F,
                    curY,
                    contentEndX - contentStartX - 12.0F,
                    0.4F,
                    0.0F,
                    822083583);
            curY += 8.0F;
            r.text(
                    fontTitle,
                    contentStartX + 4.0F,
                    curY + 9.0F,
                    13.0F,
                    "Выбранные предметы",
                    -285212673);
            String countText = selectedItems.size() + " шт.";
            float countW = r.measureText(fontTitle, countText, 11.5F).width;
            r.text(
                    fontTitle,
                    contentEndX - countW - 8.0F,
                    curY + 9.0F,
                    11.5F,
                    countText,
                    -1996488705);
            curY += 18.0F;
            if (selectedItems.isEmpty()) {
                r.text(
                        fontTitle,
                        contentStartX + 4.0F,
                        curY + 12.0F,
                        12.0F,
                        "Предметы не выбраны (выберите в первой вкладке)",
                        1442840575);
                curY += 24.0F;
            } else {
                float totalAvailableW = contentEndX - contentStartX - 8.0F;
                float cardW = 24.0F;
                float cardH = 24.0F;
                float boxGap = 5.0F;
                int boxCountPerRow =
                        Math.max(
                                1, (int) Math.floor((totalAvailableW + boxGap) / (cardW + boxGap)));
                float actualStartX =
                        contentStartX
                                + 4.0F
                                + Math.max(
                                        0.0F,
                                        (totalAvailableW
                                                        - (boxCountPerRow * cardW
                                                                + (boxCountPerRow - 1) * boxGap))
                                                / 2.0F);
                AutoBuyItem hoveredItem = null;
                float hoveredBx = 0.0F;
                float hoveredBy = 0.0F;

                for (int i = 0; i < selectedItems.size(); i++) {
                    AutoBuyItem item = selectedItems.get(i);
                    int col = i % boxCountPerRow;
                    int row = i / boxCountPerRow;
                    float bx = actualStartX + col * (cardW + boxGap);
                    float by = curY + row * (cardH + boxGap);
                    boolean cardHovered =
                            mx >= bx
                                    && mx <= bx + cardW
                                    && my >= by
                                    && my <= by + cardH
                                    && my >= visibleTop
                                    && my <= visibleBottom;
                    boolean isEditing = this.editingItem == item;
                    int curCardOutlineColor =
                            isEditing
                                    ? ColorUtil.getColor(wIconR, wIconG, wIconB, 255)
                                    : (cardHovered
                                            ? ColorUtil.getColor(wIconR, wIconG, wIconB, 220)
                                            : 587202559);
                    float curCardThickness = isEditing ? 0.8F : (cardHovered ? 0.6F : 0.4F);
                    int cardBg =
                            isEditing
                                    ? ColorUtil.getColor(wIconR, wIconG, wIconB, 38)
                                    : (cardHovered
                                            ? ColorUtil.getColor(wIconR, wIconG, wIconB, 20)
                                            : 369098751);
                    r.drawSquircle(bx, by, cardW, cardH, 0.0F, BorderRadius.all(4.5F), cardBg);
                    r.drawOutlineRectangle(
                            bx, by, cardW, cardH, 4.5F, curCardThickness, curCardOutlineColor);
                    float anim = isEditing ? 1.0F : (cardHovered ? 0.4F : 0.0F);
                    this.itemsToDrawThisFrame.add(
                            new TestScreen.ItemDrawEntry(
                                    item.getStack(), bx + 12.0F, by + 12.0F, anim));
                    if (cardHovered) {
                        hoveredItem = item;
                        hoveredBx = bx;
                        hoveredBy = by;
                    }
                }

                if (hoveredItem != null) {
                    String tooltipText;
                    if (this.editingItem == hoveredItem) {
                        tooltipText = hoveredItem.getName() + " — редактирование цены";
                    } else if (hoveredItem.getMaxPrice() > 0L) {
                        tooltipText =
                                hoveredItem.getName()
                                        + " — "
                                        + hoveredItem.getMaxPrice()
                                        + " $ (ЛКМ: цена, ПКМ: убрать)";
                    } else {
                        tooltipText =
                                hoveredItem.getName() + " — без цены (ЛКМ: цена, ПКМ: убрать)";
                    }

                    r.textCenter(
                            fontTitle,
                            hoveredBx + cardW / 2.0F,
                            hoveredBy - 3.0F,
                            13.0F,
                            tooltipText,
                            -1);
                }

                int totalRows = (selectedItems.size() + boxCountPerRow - 1) / boxCountPerRow;
                curY += totalRows * (cardH + boxGap) + 8.0F;
            }

            float barX = contentStartX + 4.0F;
            float barW = contentEndX - contentStartX - 12.0F;
            float barH = 20.0F;
            float barRounding = 4.0F;
            boolean barHovered =
                    mx >= barX
                            && mx <= barX + barW
                            && my >= curY
                            && my <= curY + barH
                            && my >= visibleTop
                            && my <= visibleBottom;
            boolean isEditing = this.editingItem != null;
            float targetBarAnim = isEditing ? 1.0F : (barHovered ? 0.38F : 0.0F);
            this.priceBarAnim =
                    this.priceBarAnim
                            + (targetBarAnim - this.priceBarAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            int barOutlineColor =
                    ColorUtil.getOverallColorFrom(
                            587202559,
                            ColorUtil.getColor(wIconR, wIconG, wIconB, 220),
                            this.priceBarAnim);
            float barThickness = 0.35F + 0.25F * this.priceBarAnim;
            if (this.priceBarAnim > 0.01F) {
                r.drawSquircle(
                        barX,
                        curY,
                        barW,
                        barH,
                        0.0F,
                        BorderRadius.all(barRounding),
                        ColorUtil.getColor(
                                wIconR, wIconG, wIconB, (int) (22.0F * this.priceBarAnim)));
            }

            r.drawOutlineRectangle(
                    barX, curY, barW, barH, barRounding, barThickness, barOutlineColor);
            int barIconColor =
                    ColorUtil.getOverallColorFrom(
                            1224736767,
                            ColorUtil.getColor(wIconR, wIconG, wIconB, 255),
                            this.priceBarAnim);
            r.text(
                    FontRegistry.SF_BOLD,
                    barX + 6.5F,
                    curY + barH / 2.0F + 3.0F,
                    12.5F,
                    "$",
                    barIconColor);
            float tX = barX + 20.0F;
            float tY = curY + barH / 2.0F + 2.5F;
            if (!isEditing) {
                int phColor =
                        ColorUtil.getOverallColorFrom(956301311, 1711276031, this.priceBarAnim);
                String phText =
                        selectedItems.isEmpty()
                                ? "Предметы не выбраны"
                                : "Кликните предмет выше для ввода цены...";
                r.text(fontTitle, tX, tY, 12.0F, phText, phColor);
            } else {
                String prefix = this.editingItem.getName() + ": ";
                float prefixW = r.measureText(fontTitle, prefix, 12.0F).width;
                r.text(
                        fontTitle,
                        tX,
                        tY,
                        12.0F,
                        prefix,
                        ColorUtil.getColor(wIconR, wIconG, wIconB, 235));
                String valText = this.editingPriceText;
                float valW = r.measureText(fontTitle, valText, 12.0F).width;
                r.text(
                        fontTitle,
                        tX + prefixW,
                        tY,
                        12.0F,
                        valText,
                        ColorUtil.getColor(255, 255, 255, 240));
                float cursorPulse =
                        (float) (Math.sin(System.currentTimeMillis() / 160.0) * 0.5 + 0.5);
                if (cursorPulse > 0.05F) {
                    int curCol = ColorUtil.getColor(255, 255, 255, (int) (235.0F * cursorPulse));
                    r.text(fontTitle, tX + prefixW + valW + 1.0F, tY - 1.0F, 12.0F, "|", curCol);
                }

                float curOffset = cursorPulse > 0.05F ? 5.0F : 2.0F;
                r.text(fontTitle, tX + prefixW + valW + curOffset, tY, 12.0F, " $", -1996488705);
                String enterHint = "[Enter]";
                float hintW = r.measureText(fontTitle, enterHint, 10.5F).width;
                r.text(fontTitle, barX + barW - hintW - 6.0F, tY, 10.5F, enterHint, 1442840575);
            }

            curY += barH + 12.0F;
            float totalTab1H = curY - (visibleTop + 14.0F + this.tabScrollY[1]) + 24.0F;
            this.maxTabScroll[1] = Math.max(0.0F, totalTab1H - visibleHeight);
            this.targetTabScrollY[1] =
                    MathHelper.clamp(this.targetTabScrollY[1], -this.maxTabScroll[1], 0.0F);
            this.tabScrollY[1] =
                    this.tabScrollY[1]
                            + (this.targetTabScrollY[1] - this.tabScrollY[1])
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            if (this.maxTabScroll[1] > 0.0F) {
                float scrollbarW = 2.0F;
                float scrollbarX = windowOriginX + 360.0F - 6.0F;
                float scrollbarH = Math.max(16.0F, visibleHeight * (visibleHeight / totalTab1H));
                float scrollProgress = -this.tabScrollY[1] / this.maxTabScroll[1];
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
        } else if (tabIndex == 2) {
            curY =
                    this.renderToggle(
                            r,
                            2,
                            0,
                            "Авто парсер",
                            AutoBuy.autoParser.get(),
                            curY,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
            float pctVal = AutoBuy.autoParserPercent.get().floatValue();
            curY =
                    this.renderSlider(
                            r,
                            2,
                            "Процент цены",
                            pctVal,
                            1.0F,
                            100.0F,
                            String.format(Locale.ROOT, "%.0f%%", pctVal),
                            curY,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle,
                            fontValue);
            String parseBtnText = AutoBuy.autoParser.get() ? "Остановить парсинг" : "Запустить";
            curY =
                    this.renderButton(
                            r,
                            0,
                            parseBtnText,
                            curY + 4.0F,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
        } else {
            curY =
                    this.renderToggle(
                            r,
                            3,
                            0,
                            "Авто-обновление",
                            AutoBuy.autoRefresh.get(),
                            curY,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
            curY =
                    this.renderToggle(
                            r,
                            3,
                            1,
                            "Звук покупки",
                            AutoBuy.soundAlert.get(),
                            curY,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
            curY =
                    this.renderToggle(
                            r,
                            3,
                            2,
                            "Логи в чат",
                            AutoBuy.chatLogs.get(),
                            curY,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
            curY =
                    this.renderButton(
                            r,
                            0,
                            "Запустить",
                            curY + 4.0F,
                            contentStartX,
                            contentEndX,
                            mx,
                            my,
                            deltaSec,
                            wIconR,
                            wIconG,
                            wIconB,
                            fontTitle);
        }

        r.popClipRect();
    }

    private float renderToggle(
            Renderer2D r,
            int tabIndex,
            int toggleIdx,
            String label,
            boolean state,
            float rowY,
            float contentStartX,
            float contentEndX,
            float mx,
            float my,
            float deltaSec,
            int wIconR,
            int wIconG,
            int wIconB,
            FontObject font) {
        float rowH = 22.0F;
        float boxSize = 10.5F;
        float boxX = contentEndX - boxSize - 8.0F;
        float boxY = rowY + (rowH - boxSize) / 2.0F;
        float boxRounding = 2.8F;
        if (mx >= contentStartX && mx <= contentEndX && my >= rowY && my <= rowY + rowH) {
            boolean var43 = true;
        } else {
            boolean targetAnim = false;
        }

        float targetAnim = state ? 1.0F : 0.0F;
        this.toggleAnimations[tabIndex][toggleIdx] =
                this.toggleAnimations[tabIndex][toggleIdx]
                        + (targetAnim - this.toggleAnimations[tabIndex][toggleIdx])
                                * Math.min(deltaSec * 16.0F, 1.0F);
        float animVal = this.toggleAnimations[tabIndex][toggleIdx];
        int textColor = ColorUtil.getOverallColorFrom(-822083585, -1, animVal);
        r.text(font, contentStartX + 4.0F, rowY + rowH / 2.0F + 2.5F, 13.0F, label, textColor);
        int btnInactive = ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE);
        int btnActive = ThemeEditor.getColor(ThemeSettings.BUTTON);
        int currentBg = ColorUtil.interpolate(btnInactive, btnActive, animVal);
        float inactiveBgAlpha = ThemeEditor.getAlpha(ThemeSettings.BUTTON_INACTIVE) / 255.0F;
        float activeBgAlpha = ThemeEditor.getAlpha(ThemeSettings.BUTTON) / 255.0F;
        float bgAlpha = inactiveBgAlpha + (activeBgAlpha - inactiveBgAlpha) * animVal;
        int finalBg = ColorUtil.applyOpacity(currentBg, bgAlpha);
        int outlineCol = ThemeEditor.getColor(ThemeSettings.OUTLINE);
        float outlineAlpha = ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F;
        int finalOutline = ColorUtil.applyOpacity(outlineCol, outlineAlpha);
        r.drawSquircle(boxX, boxY, boxSize, boxSize, 0.0F, BorderRadius.all(boxRounding), finalBg);
        r.drawOutlineRectangle(boxX, boxY, boxSize, boxSize, boxRounding, 0.5F, finalOutline);
        float scale = animVal < 0.5F ? 1.0F - animVal * 2.0F : (animVal - 0.5F) * 2.0F;
        boolean isAnimating = Math.abs(scale - 1.0F) > 0.01F;
        float activeAlpha = ThemeEditor.getAlpha(ThemeSettings.INDICATOR) / 255.0F;
        float inactiveAlpha = ThemeEditor.getAlpha(ThemeSettings.INDICATOR_INACTIVE) / 255.0F;
        float cx = boxX + boxSize / 2.0F;
        float cy = boxY + boxSize / 2.0F;
        if (isAnimating) {
            r.pushScale(Math.max(0.001F, scale), cx, cy);
        }

        if (animVal > 0.01F) {
            float checkSize = 5.5F;
            float chkX = boxX + (boxSize - checkSize) / 2.0F;
            float chkY = boxY + (boxSize - checkSize) / 2.0F;
            r.drawImage(
                    CHECK_ICON,
                    chkX,
                    chkY,
                    checkSize,
                    checkSize,
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.INDICATOR), activeAlpha * animVal));
        }

        if (animVal < 0.99F) {
            float xmarkSize = 4.8F;
            float xmX = boxX + (boxSize - xmarkSize) / 2.0F;
            float xmY = boxY + (boxSize - xmarkSize) / 2.0F;
            r.drawImage(
                    XMARK_ICON,
                    xmX,
                    xmY,
                    xmarkSize,
                    xmarkSize,
                    ColorUtil.applyOpacity(
                            ThemeEditor.getColor(ThemeSettings.INDICATOR_INACTIVE),
                            inactiveAlpha * (1.0F - animVal)));
        }

        if (isAnimating) {
            r.popScale();
        }

        return rowY + rowH + 4.0F;
    }

    private float renderSlider(
            Renderer2D r,
            int sliderId,
            String label,
            float currentVal,
            float min,
            float max,
            String displayVal,
            float rowY,
            float contentStartX,
            float contentEndX,
            float mx,
            float my,
            float deltaSec,
            int wIconR,
            int wIconG,
            int wIconB,
            FontObject fontTitle,
            FontObject fontValue) {
        float labelH = 14.0F;
        float trackH = 3.0F;
        float totalH = 30.0F;
        r.text(
                fontTitle,
                contentStartX + 4.0F,
                rowY + labelH / 2.0F + 2.0F,
                13.0F,
                label,
                -285212673);
        float valWidth = r.measureText(fontValue, displayVal, 12.0F).width;
        r.text(
                fontValue,
                contentEndX - valWidth - 8.0F,
                rowY + labelH / 2.0F + 2.0F,
                12.0F,
                displayVal,
                -1711276033);
        float trackX = contentStartX + 4.0F;
        float trackW = contentEndX - trackX - 8.0F;
        float trackY = rowY + 18.0F;
        float ratio = MathHelper.clamp((currentVal - min) / (max - min), 0.0F, 1.0F);
        float fillW = trackW * ratio;
        r.drawSquircle(trackX, trackY, trackW, trackH, 0.0F, BorderRadius.all(1.5F), 587202559);
        if (fillW > 0.5F) {
            r.drawSquircle(
                    trackX,
                    trackY,
                    fillW,
                    trackH,
                    0.0F,
                    BorderRadius.all(1.5F),
                    ColorUtil.getColor(wIconR, wIconG, wIconB, 220));
        }

        float thumbRadius = 3.25F;
        float thumbX = trackX + fillW;
        float thumbY = trackY + trackH / 2.0F;
        r.drawCircle(thumbX, thumbY, thumbRadius, -1);
        r.drawCircle(thumbX, thumbY, 1.75F, ColorUtil.getColor(wIconR, wIconG, wIconB, 255));
        return rowY + totalH + 4.0F;
    }

    private float renderButton(
            Renderer2D r,
            int btnIdx,
            String text,
            float rowY,
            float contentStartX,
            float contentEndX,
            float mx,
            float my,
            float deltaSec,
            int wIconR,
            int wIconG,
            int wIconB,
            FontObject font) {
        float btnX = contentStartX + 4.0F;
        float btnW = contentEndX - btnX - 8.0F;
        float btnH = 20.0F;
        boolean hovered = mx >= btnX && mx <= btnX + btnW && my >= rowY && my <= rowY + btnH;
        float targetAnim = hovered ? 1.0F : 0.0F;
        this.buttonAnimations[this.selectedTab][btnIdx] =
                this.buttonAnimations[this.selectedTab][btnIdx]
                        + (targetAnim - this.buttonAnimations[this.selectedTab][btnIdx])
                                * Math.min(deltaSec * 16.0F, 1.0F);
        float anim = this.buttonAnimations[this.selectedTab][btnIdx];
        int btnBg =
                ColorUtil.getOverallColorFrom(
                        419430399, ColorUtil.getColor(wIconR, wIconG, wIconB, 42), anim);
        int btnOutline =
                ColorUtil.getOverallColorFrom(
                        587202559, ColorUtil.getColor(wIconR, wIconG, wIconB, 220), anim);
        float thickness = 0.4F + 0.2F * anim;
        r.drawSquircle(btnX, rowY, btnW, btnH, 0.0F, BorderRadius.all(4.0F), btnBg);
        r.drawOutlineRectangle(btnX, rowY, btnW, btnH, 4.0F, thickness, btnOutline);
        int textCol = ColorUtil.getOverallColorFrom(-822083585, -1, anim);
        r.textCenter(font, btnX + btnW / 2.0F, rowY + btnH / 2.0F + 2.5F, 12.5F, text, textCol);
        return rowY + btnH + 6.0F;
    }

    private void renderHeaderSearchBar(
            Renderer2D r,
            float bx,
            float by,
            float bw,
            float bh,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        boolean isEditing = this.editingItem != null;
        int currentBg = -14869477;
        float rounding = 4.5F;
        r.drawSquircle(bx, by, bw, bh, 0.0F, BorderRadius.all(rounding), currentBg);
        int currentOutline = -14145754;
        float outlineThickness = 0.6F;
        r.drawOutlineRectangle(bx, by, bw, bh, rounding, outlineThickness, currentOutline);
        float textY = by + bh / 2.0F + 2.5F;
        float fontSize = 12.0F;
        float priceTextX = bx + 8.0F;
        if (isEditing) {
            String priceStr = this.editingPriceText.isEmpty() ? "0" : this.editingPriceText;
            long val = 0L;

            try {
                val = Long.parseLong(priceStr);
            } catch (Exception var24) {
            }

            String displayPrice =
                    val > 0L
                            ? formatPrice(val)
                            : (this.editingPriceText.isEmpty() ? "0" : this.editingPriceText);
            r.text(font, priceTextX, textY, fontSize, displayPrice, -1);
            if (System.currentTimeMillis() / 500L % 2L == 0L) {
                float pw = r.measureText(font, displayPrice, fontSize).width;
                r.text(font, priceTextX + pw + 1.5F, textY - 1.0F, fontSize, "|", -1);
            }
        } else if (this.currentHoveredItem != null) {
            long p = this.currentHoveredItem.getMaxPrice();
            String priceText = p > 0L ? formatPrice(p) : "0";
            r.text(font, priceTextX, textY, fontSize, priceText, -1);
        } else {
            r.text(font, priceTextX, textY, fontSize, "Ценна", -8618621);
        }
    }

    private void renderOtherTab(
            Renderer2D r,
            float contentStartX,
            float contentEndX,
            float secondLineY,
            float contentClipY,
            float contentClipH,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        float rowH = 19.0F;
        float rowGap = 3.5F;
        float btnH = 20.0F;
        float btnGap = 4.0F;
        float totalContentH;
        if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
            totalContentH =
                    8.0F + 1.0F * (rowH + rowGap) + 2.0F * (rowH + rowGap) + 4.0F + btnH + 12.0F;
        } else {
            totalContentH = 8.0F + 4.0F * (rowH + rowGap) + 4.0F + btnH + 12.0F;
        }

        this.maxTabScroll[0] = Math.max(0.0F, totalContentH - contentClipH);
        this.targetTabScrollY[0] =
                MathHelper.clamp(this.targetTabScrollY[0], -this.maxTabScroll[0], 0.0F);
        this.tabScrollY[0] =
                this.tabScrollY[0]
                        + (this.targetTabScrollY[0] - this.tabScrollY[0])
                                * Math.min(deltaSec * 14.0F, 1.0F);
        float curY = secondLineY + 6.0F + this.tabScrollY[0];
        if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
            r.text(
                    font,
                    contentStartX + 2.0F,
                    curY + rowH / 2.0F + 2.5F,
                    12.5F,
                    "Клавиша продажи",
                    -822083585);
            int bind = AutoSell.bindKey.get();
            boolean isBindingThis = this.isBindingAutoSellKey;
            String bindStr =
                    isBindingThis
                            ? "..."
                            : (bind != -1 && bind != -100 ? KeyMapper.getKey(bind) : "None");
            float bindTextW = r.measureText(font, bindStr, 11.0F).width;
            float boxW = Math.max(36.0F, bindTextW + 14.0F);
            float boxH = 15.0F;
            float boxX = contentEndX - boxW - 2.0F;
            float boxY = curY + (rowH - boxH) / 2.0F;
            boolean boxHovered =
                    mx >= boxX
                            && mx <= boxX + boxW
                            && my >= boxY
                            && my <= boxY + boxH
                            && my >= contentClipY
                            && my <= contentClipY + contentClipH;
            int boxBg =
                    isBindingThis
                            ? ColorUtil.reAlphaInt(hudIconColor, 120)
                            : (boxHovered ? 905969663 : 553648127);
            r.drawSquircle(boxX, boxY, boxW, boxH, 0.0F, BorderRadius.all(3.5F), boxBg);
            int boxOutline = isBindingThis ? hudIconColor : (boxHovered ? 1627389951 : 822083583);
            r.drawOutlineRectangle(boxX, boxY, boxW, boxH, 3.5F, 0.6F, boxOutline);
            float btx = boxX + (boxW - bindTextW) / 2.0F;
            float bty = boxY + boxH / 2.0F + 1.8F;
            int btc = isBindingThis ? -1 : (bind != -1 ? -1 : -8618621);
            r.text(font, btx, bty, 11.0F, bindStr, btc);
            curY += rowH + rowGap;
            boolean[] states =
                    new boolean[] {AutoSell.sellFromInventory.get(), AutoSell.antiAfk.get()};
            String[] labels = new String[] {"Продавать из инвентаря", "Анти афк"};

            for (int i = 0; i < 2; i++) {
                curY =
                        this.renderSettingToggle(
                                r,
                                contentStartX,
                                contentEndX,
                                curY,
                                rowH,
                                labels[i],
                                states[i],
                                i,
                                this.tab0ToggleAnim,
                                mx,
                                my,
                                deltaSec,
                                hudIconColor,
                                font);
                curY += rowGap;
            }
        } else {
            boolean[] states =
                    new boolean[] {
                        AutoBuy.antiAfk.get(),
                        AutoBuy.shulkerValuation.get(),
                        AutoBuy.soundAlert.get(),
                        AutoBuy.chatLogs.get()
                    };
            String[] labels = new String[] {"Анти афк", "Смотреть шалкера", "Уведомления", "Логи"};

            for (int i = 0; i < 4; i++) {
                curY =
                        this.renderSettingToggle(
                                r,
                                contentStartX,
                                contentEndX,
                                curY,
                                rowH,
                                labels[i],
                                states[i],
                                i,
                                this.tab0ToggleAnim,
                                mx,
                                my,
                                deltaSec,
                                hudIconColor,
                                font);
                curY += rowGap;
            }
        }

        curY += 4.0F;
        boolean isRunning =
                this.mode == TestScreen.ScreenMode.AUTO_SELL
                        ? AutoSell.getInstance() != null && AutoSell.getInstance().isEnable()
                        : AutoBuy.getInstance() != null && AutoBuy.getInstance().isEnable();
        String btnText = isRunning ? "Остановить" : "Запустить";
        curY =
                this.renderActionButton(
                        r,
                        contentStartX,
                        curY,
                        contentEndX - contentStartX,
                        btnH,
                        btnText,
                        0,
                        this.tab0BtnHoverAnim,
                        this.tab0BtnPressAnim,
                        mx,
                        my,
                        deltaSec,
                        hudIconColor,
                        font);
        if (this.maxTabScroll[0] > 0.0F) {
            float scrollbarW = 1.5F;
            float scrollbarX = contentEndX - scrollbarW + 2.0F;
            float scrollbarH = Math.max(16.0F, contentClipH * (contentClipH / totalContentH));
            float scrollProgress = -this.tabScrollY[0] / this.maxTabScroll[0];
            float scrollbarY = contentClipY + scrollProgress * (contentClipH - scrollbarH);
            r.drawSquircle(
                    scrollbarX,
                    scrollbarY,
                    scrollbarW,
                    scrollbarH,
                    0.0F,
                    BorderRadius.all(0.75F),
                    822083583);
        }
    }

    private void renderParserTab(
            Renderer2D r,
            float contentStartX,
            float contentEndX,
            float secondLineY,
            float contentClipY,
            float contentClipH,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        float totalContentH = 76.0F;
        this.maxTabScroll[1] = Math.max(0.0F, totalContentH - contentClipH);
        this.targetTabScrollY[1] =
                MathHelper.clamp(this.targetTabScrollY[1], -this.maxTabScroll[1], 0.0F);
        this.tabScrollY[1] =
                this.tabScrollY[1]
                        + (this.targetTabScrollY[1] - this.tabScrollY[1])
                                * Math.min(deltaSec * 14.0F, 1.0F);
        float curY = secondLineY + 6.0F + this.tabScrollY[1];
        float pctVal =
                this.mode == TestScreen.ScreenMode.AUTO_SELL
                        ? AutoSell.autoParserPercent.get().floatValue()
                        : AutoBuy.autoParserPercent.get().floatValue();
        curY =
                this.renderSettingSlider(
                        r,
                        contentStartX,
                        contentEndX,
                        curY,
                        "Процент цены",
                        pctVal,
                        "%",
                        this.parserSliderAnim,
                        v -> this.parserSliderAnim = v,
                        mx,
                        my,
                        deltaSec,
                        hudIconColor,
                        font);
        curY += 8.0F;
        boolean isParsing =
                this.mode == TestScreen.ScreenMode.AUTO_SELL
                        ? AutoSell.getInstance() != null && AutoSell.getInstance().isParsingActive()
                        : AutoBuy.getInstance() != null && AutoBuy.getInstance().isParsingActive();
        String btnText = isParsing ? "Остановить парсинг" : "Запустить";
        curY =
                this.renderActionButton(
                        r,
                        contentStartX,
                        curY,
                        contentEndX - contentStartX,
                        20.0F,
                        btnText,
                        0,
                        this.parserBtnHoverAnim,
                        this.parserBtnPressAnim,
                        mx,
                        my,
                        deltaSec,
                        hudIconColor,
                        font);
    }

    private void renderConfigsTab(
            Renderer2D r,
            float contentStartX,
            float contentEndX,
            float secondLineY,
            float contentClipY,
            float contentClipH,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        float leftPad = 4.0F;
        float rightPad = 4.0F;
        float btnSize = 20.0F;
        float btnGap = 4.0F;
        float fieldX = contentStartX + leftPad;
        float fieldY = secondLineY + 6.0F;
        float btnX = contentEndX - rightPad - btnSize;
        float fieldW = btnX - btnGap - fieldX;
        float fieldH = 20.0F;
        float rounding = 4.5F;
        boolean hovered =
                mx >= fieldX
                        && mx <= fieldX + fieldW
                        && my >= fieldY
                        && my <= fieldY + fieldH
                        && my >= contentClipY
                        && my <= contentClipY + contentClipH;
        float targetAnim = this.configNameFocused ? 1.0F : (hovered ? 0.35F : 0.0F);
        this.configNameAnim =
                this.configNameAnim
                        + (targetAnim - this.configNameAnim) * Math.min(deltaSec * 14.0F, 1.0F);
        int baseBg = -14869477;
        int hoverBg = -14540512;
        int currentBg = ColorUtil.getOverallColorFrom(baseBg, hoverBg, this.configNameAnim);
        int baseOutline = -14145754;
        int activeOutline = ColorUtil.applyOpacity(hudIconColor, 0.7F);
        int currentOutline =
                ColorUtil.getOverallColorFrom(baseOutline, activeOutline, this.configNameAnim);
        float outlineThickness = 0.6F + 0.2F * this.configNameAnim;
        r.drawSquircle(fieldX, fieldY, fieldW, fieldH, 0.0F, BorderRadius.all(rounding), currentBg);
        r.drawOutlineRectangle(
                fieldX, fieldY, fieldW, fieldH, rounding, outlineThickness, currentOutline);
        float textX = fieldX + 8.0F;
        float textY = fieldY + fieldH / 2.0F + 2.5F;
        float fontSize = 12.0F;
        if (this.configNameText.isEmpty()) {
            if (this.configNameFocused) {
                if (System.currentTimeMillis() / 500L % 2L == 0L) {
                    r.text(font, textX, textY - 1.0F, fontSize, "|", hudIconColor);
                }

                r.text(font, textX + 6.0F, textY, fontSize, "Введи название конфига", -10461084);
            } else {
                int placeholderColor =
                        ColorUtil.getOverallColorFrom(-8618621, -6381916, this.configNameAnim);
                r.text(font, textX, textY, fontSize, "Введи название конфига", placeholderColor);
            }
        } else {
            r.text(font, textX, textY, fontSize, this.configNameText, -1);
            if (this.configNameFocused && System.currentTimeMillis() / 500L % 2L == 0L) {
                float tw = r.measureText(font, this.configNameText, fontSize).width;
                r.text(font, textX + tw + 1.5F, textY - 1.0F, fontSize, "|", hudIconColor);
            }
        }

        boolean btnHovered =
                mx >= btnX
                        && mx <= btnX + btnSize
                        && my >= fieldY
                        && my <= fieldY + btnSize
                        && my >= contentClipY
                        && my <= contentClipY + contentClipH;
        this.configSaveBtnHoverAnim =
                this.configSaveBtnHoverAnim
                        + ((btnHovered ? 1.0F : 0.0F) - this.configSaveBtnHoverAnim)
                                * Math.min(deltaSec * 14.0F, 1.0F);
        int btnBaseBg = -14869477;
        int btnHoverBg = ColorUtil.applyOpacity(hudIconColor, 0.2F);
        int btnBg =
                ColorUtil.getOverallColorFrom(btnBaseBg, btnHoverBg, this.configSaveBtnHoverAnim);
        int btnBaseOutline = -14145754;
        int btnHoverOutline = ColorUtil.applyOpacity(hudIconColor, 0.65F);
        int btnOutline =
                ColorUtil.getOverallColorFrom(
                        btnBaseOutline, btnHoverOutline, this.configSaveBtnHoverAnim);
        r.drawSquircle(btnX, fieldY, btnSize, btnSize, 0.0F, BorderRadius.all(rounding), btnBg);
        r.drawOutlineRectangle(btnX, fieldY, btnSize, btnSize, rounding, 0.6F, btnOutline);
        float btnIconSize = 14.0F;
        float btnIconW = r.measureText(FontRegistry.AUTOBUY, "A", btnIconSize).width;
        float btnIconX = btnX + (btnSize - btnIconW) / 2.0F;
        float btnIconY = fieldY + btnSize / 2.0F + 3.6F;
        int btnIconColor =
                ColorUtil.getOverallColorFrom(
                        ColorUtil.reAlphaInt(hudIconColor, 190),
                        hudIconColor,
                        this.configSaveBtnHoverAnim);
        r.text(FontRegistry.AUTOBUY, btnIconX, btnIconY, btnIconSize, "A", btnIconColor);
        float sepLineY = fieldY + fieldH + 6.0F;
        r.rect(contentStartX, sepLineY, contentEndX - contentStartX, 0.6F, 0.0F, -14540512);
        float tabH = 19.0F;
        float rowGap = 6.0F;
        float tabRounding = 5.0F;
        float cfgStartX = contentStartX + leftPad;
        float cfgEndX = contentEndX - rightPad;
        float availableW = cfgEndX - cfgStartX;
        float itemBtnW = 105.0F;
        float[] itemColXs =
                new float[] {
                    cfgStartX, cfgStartX + (availableW - itemBtnW) / 2.0F, cfgEndX - itemBtnW
                };
        float gridStartY = sepLineY + 6.0F;
        float gridClipH = contentClipY + contentClipH - gridStartY;
        List<String> configs = this.getSavedConfigs();
        int totalRows = (configs.size() + 2) / 3;
        float totalGridH = totalRows * (tabH + rowGap) + 8.0F;
        this.maxTabScroll[3] = Math.max(0.0F, totalGridH - gridClipH);
        this.targetTabScrollY[3] =
                MathHelper.clamp(this.targetTabScrollY[3], -this.maxTabScroll[3], 0.0F);
        this.tabScrollY[3] =
                this.tabScrollY[3]
                        + (this.targetTabScrollY[3] - this.tabScrollY[3])
                                * Math.min(deltaSec * 14.0F, 1.0F);
        r.pushClipRect(cfgStartX, gridStartY, availableW, gridClipH);
        if (configs.isEmpty()) {
            r.textCenter(
                    font,
                    cfgStartX + availableW / 2.0F,
                    gridStartY + gridClipH / 2.0F,
                    13.0F,
                    "Конфиги не найдены",
                    1895825407);
        } else {
            for (int k = 0; k < configs.size(); k++) {
                String cfgName = configs.get(k);
                int col = k % 3;
                int row = k / 3;
                float bx = itemColXs[col];
                float by = gridStartY + row * (tabH + rowGap) + this.tabScrollY[3];
                boolean cfgHovered =
                        mx >= bx
                                && mx <= bx + itemBtnW
                                && my >= by
                                && my <= by + tabH
                                && my >= gridStartY
                                && my <= gridStartY + gridClipH;
                boolean isSelected = cfgName.equalsIgnoreCase(this.activeConfigName);
                int animIdx = k < this.configHoverAnims.length ? k : 0;
                float cfgTargetAnim = isSelected ? 1.0F : (cfgHovered ? 0.65F : 0.0F);
                this.configHoverAnims[animIdx] =
                        this.configHoverAnims[animIdx]
                                + (cfgTargetAnim - this.configHoverAnims[animIdx])
                                        * Math.min(deltaSec * 14.0F, 1.0F);
                float anim = this.configHoverAnims[animIdx];
                if (!(by + tabH < gridStartY) && !(by > gridStartY + gridClipH)) {
                    if (anim > 0.01F) {
                        int bgColor = ColorUtil.getColor(29, 28, 27, (int) (255.0F * anim));
                        r.drawSquircle(
                                bx,
                                by,
                                itemBtnW,
                                tabH,
                                0.0F,
                                BorderRadius.all(tabRounding),
                                bgColor);
                        int outlineColor = ColorUtil.getColor(40, 39, 38, (int) (255.0F * anim));
                        r.drawOutlineRectangle(
                                bx, by, itemBtnW, tabH, tabRounding, 0.6F, outlineColor);
                    }

                    int baseTextColor = -8618621;
                    int activeTextColor = -1;
                    int curTextColor =
                            ColorUtil.getOverallColorFrom(baseTextColor, activeTextColor, anim);
                    FontObject catFont = FontRegistry.ABUY != null ? FontRegistry.ABUY : font;
                    float catIconSize = 13.5F;
                    float iconW = r.measureText(catFont, "A", catIconSize).width;
                    float iconPadLeft = 8.5F;
                    float iconGap = 3.5F;
                    float iconX = bx + iconPadLeft;
                    float iconY = by + tabH / 2.0F + 3.4F;
                    int curIconColor = ColorUtil.getOverallColorFrom(-8618621, hudIconColor, anim);
                    r.text(catFont, iconX, iconY, catIconSize, "A", curIconColor);
                    FontObject cfgFont =
                            FontRegistry.SF_MEDIUM != null ? FontRegistry.SF_MEDIUM : font;
                    float cfgFontSize = 11.5F;
                    float textXPos = iconX + iconW + iconGap;
                    float textYPos = by + tabH / 2.0F + 2.7F;
                    float maxTextW = itemBtnW - (textXPos - bx) - 7.0F;
                    String displayName = cfgName;
                    if (r.measureText(cfgFont, cfgName, cfgFontSize).width > maxTextW) {
                        while (displayName.length() > 2
                                && r.measureText(cfgFont, displayName + "..", cfgFontSize).width
                                        > maxTextW) {
                            displayName = displayName.substring(0, displayName.length() - 1);
                        }

                        displayName = displayName + "..";
                    }

                    r.text(cfgFont, textXPos, textYPos, cfgFontSize, displayName, curTextColor);
                }
            }
        }

        r.popClipRect();
        if (this.maxTabScroll[3] > 0.0F) {
            float scrollbarW = 1.5F;
            float scrollbarX = cfgEndX - scrollbarW;
            float scrollbarH = Math.max(16.0F, gridClipH * (gridClipH / totalGridH));
            float scrollProgress = -this.tabScrollY[3] / this.maxTabScroll[3];
            float scrollbarY = gridStartY + scrollProgress * (gridClipH - scrollbarH);
            r.drawSquircle(
                    scrollbarX,
                    scrollbarY,
                    scrollbarW,
                    scrollbarH,
                    0.0F,
                    BorderRadius.all(0.75F),
                    822083583);
        }
    }

    private float renderSettingToggle(
            Renderer2D r,
            float startX,
            float endX,
            float rowY,
            float rowH,
            String label,
            boolean state,
            int idx,
            float[] animArray,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        float switchW = 14.0F;
        float switchH = 9.0F;
        float switchX = endX - switchW - 2.0F;
        float switchY = rowY + (rowH - switchH) / 2.0F;
        float switchRounding = switchH / 2.0F;
        float targetAnim = state ? 1.0F : 0.0F;
        animArray[idx] += (targetAnim - animArray[idx]) * Math.min(deltaSec * 16.0F, 1.0F);
        float animVal = animArray[idx];
        int textColor = ColorUtil.getOverallColorFrom(-822083585, -1, animVal);
        r.text(font, startX + 2.0F, rowY + rowH / 2.0F + 2.5F, 12.5F, label, textColor);
        int btnInactive = ColorUtil.getColor(30, 29, 28, 255);
        int currentBg = ColorUtil.getOverallColorFrom(btnInactive, hudIconColor, animVal);
        int outlineInactive = -14014168;
        int outlineActive = ColorUtil.applyOpacity(hudIconColor, 0.9F);
        int finalOutline = ColorUtil.getOverallColorFrom(outlineInactive, outlineActive, animVal);
        r.drawSquircle(
                switchX,
                switchY,
                switchW,
                switchH,
                0.0F,
                BorderRadius.all(switchRounding),
                currentBg);
        r.drawOutlineRectangle(
                switchX, switchY, switchW, switchH, switchRounding, 0.5F, finalOutline);
        float knobRadius = 3.0F + 0.3F * animVal;
        float knobY = switchY + switchH / 2.0F;
        float knobOffX = switchX + 1.2F + 3.0F;
        float knobOnX = switchX + switchW - 1.2F - 3.3F;
        float knobX = knobOffX + (knobOnX - knobOffX) * animVal;
        int knobColor = ColorUtil.getOverallColorFrom(-2763307, -1, animVal);
        r.drawCircle(knobX, knobY, knobRadius, knobColor);
        return rowY + rowH;
    }

    private float renderSingleToggle(
            Renderer2D r,
            float startX,
            float endX,
            float rowY,
            float rowH,
            String label,
            boolean state,
            float curAnim,
            Consumer<Float> animSetter,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        float switchW = 14.0F;
        float switchH = 9.0F;
        float switchX = endX - switchW - 2.0F;
        float switchY = rowY + (rowH - switchH) / 2.0F;
        float switchRounding = switchH / 2.0F;
        float targetAnim = state ? 1.0F : 0.0F;
        float newAnim = curAnim + (targetAnim - curAnim) * Math.min(deltaSec * 16.0F, 1.0F);
        animSetter.accept(newAnim);
        int textColor = ColorUtil.getOverallColorFrom(-822083585, -1, newAnim);
        r.text(font, startX + 2.0F, rowY + rowH / 2.0F + 2.5F, 12.5F, label, textColor);
        int btnInactive = ColorUtil.getColor(30, 29, 28, 255);
        int currentBg = ColorUtil.getOverallColorFrom(btnInactive, hudIconColor, newAnim);
        int outlineInactive = -14014168;
        int outlineActive = ColorUtil.applyOpacity(hudIconColor, 0.9F);
        int finalOutline = ColorUtil.getOverallColorFrom(outlineInactive, outlineActive, newAnim);
        r.drawSquircle(
                switchX,
                switchY,
                switchW,
                switchH,
                0.0F,
                BorderRadius.all(switchRounding),
                currentBg);
        r.drawOutlineRectangle(
                switchX, switchY, switchW, switchH, switchRounding, 0.5F, finalOutline);
        float knobRadius = 3.0F + 0.3F * newAnim;
        float knobY = switchY + switchH / 2.0F;
        float knobOffX = switchX + 1.2F + 3.0F;
        float knobOnX = switchX + switchW - 1.2F - 3.3F;
        float knobX = knobOffX + (knobOnX - knobOffX) * newAnim;
        int knobColor = ColorUtil.getOverallColorFrom(-2763307, -1, newAnim);
        r.drawCircle(knobX, knobY, knobRadius, knobColor);
        return rowY + rowH;
    }

    private float renderActionButton(
            Renderer2D r,
            float bx,
            float by,
            float bw,
            float bh,
            String text,
            int idx,
            float[] hoverArray,
            float[] pressArray,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        boolean hovered = mx >= bx && mx <= bx + bw && my >= by && my <= by + bh;
        MinecraftClient mc = MinecraftClient.getInstance();
        long handle = mc != null && mc.getWindow() != null ? mc.getWindow().getHandle() : 0L;
        boolean pressed = hovered && handle != 0L && GLFW.glfwGetMouseButton(handle, 0) == 1;
        hoverArray[idx] +=
                ((hovered ? 1.0F : 0.0F) - hoverArray[idx]) * Math.min(deltaSec * 14.0F, 1.0F);
        pressArray[idx] +=
                ((pressed ? 1.0F : 0.0F) - pressArray[idx]) * Math.min(deltaSec * 18.0F, 1.0F);
        int baseBg = -14869477;
        int hoverBg = ColorUtil.applyOpacity(hudIconColor, 0.2F);
        int currentBg = ColorUtil.getOverallColorFrom(baseBg, hoverBg, hoverArray[idx]);
        int baseOutline = -14145754;
        int hoverOutline = ColorUtil.applyOpacity(hudIconColor, 0.65F);
        int currentOutline =
                ColorUtil.getOverallColorFrom(baseOutline, hoverOutline, hoverArray[idx]);
        float rounding = 4.5F;
        r.drawSquircle(bx, by, bw, bh, 0.0F, BorderRadius.all(rounding), currentBg);
        r.drawOutlineRectangle(bx, by, bw, bh, rounding, 0.6F, currentOutline);
        int txtCol = ColorUtil.getOverallColorFrom(-6710887, -1, hoverArray[idx]);
        r.textCenter(font, bx + bw / 2.0F, by + bh / 2.0F + 2.5F, 12.0F, text, txtCol);
        return by + bh;
    }

    private float renderSettingSlider(
            Renderer2D r,
            float startX,
            float endX,
            float rowY,
            String label,
            float currentVal,
            String unit,
            float currentAnim,
            Consumer<Float> animSetter,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        float labelH = 14.0F;
        float totalH = 28.0F;
        r.text(font, startX + 2.0F, rowY + labelH / 2.0F + 2.0F, 12.5F, label, -285212673);
        float newAnim = currentAnim + (currentVal - currentAnim) * Math.min(deltaSec * 16.0F, 1.0F);
        animSetter.accept(newAnim);
        String displayVal = String.format(Locale.ROOT, "%.0f%s", newAnim, unit);
        float valWidth = r.measureText(font, displayVal, 12.0F).width;
        r.text(
                font,
                endX - valWidth - 2.0F,
                rowY + labelH / 2.0F + 2.0F,
                12.0F,
                displayVal,
                -1711276033);
        float trackX = startX + 2.0F;
        float trackW = endX - trackX - 2.0F;
        float lineY = rowY + 19.0F;
        r.rect(trackX, lineY, trackW, 0.6F, 0.0F, -14540512);
        float ratio = MathHelper.clamp(newAnim / 100.0F, 0.0F, 1.0F);
        float fillW = trackW * ratio;
        if (fillW > 0.5F) {
            r.rect(trackX, lineY - 0.1F, fillW, 0.8F, 0.0F, hudIconColor);
        }

        float thumbRadius = 3.2F;
        float thumbX = trackX + fillW;
        float thumbY = lineY + 0.3F;
        r.drawCircle(thumbX, thumbY, thumbRadius - 0.8F, -15264235);
        r.circleOutline(thumbX, thumbY, thumbRadius, 0.0F, 1.0F, -1, 0.9F);
        return rowY + totalH;
    }

    private void handleTab0ToggleClick(int i) {
        if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
            AutoSell as = AutoSell.getInstance();
            switch (i) {
                case 0:
                    {
                        boolean next = !AutoSell.antiAfk.get();
                        AutoSell.antiAfk.set(next);
                        if (next && as != null && as.isEnable()) {
                            as.resetAntiAfkTimer();
                        }
                        break;
                    }
                case 1:
                    {
                        boolean next = !AutoSell.sellFromInventory.get();
                        AutoSell.sellFromInventory.set(next);
                        break;
                    }
                case 2:
                    {
                        boolean next = !AutoSell.soundAlert.get();
                        AutoSell.soundAlert.set(next);
                        break;
                    }
                case 3:
                    {
                        boolean next = !AutoSell.chatLogs.get();
                        AutoSell.chatLogs.set(next);
                    }
            }
        } else {
            AutoBuy ab = AutoBuy.getInstance();
            switch (i) {
                case 0:
                    {
                        boolean next = !AutoBuy.antiAfk.get();
                        AutoBuy.antiAfk.set(next);
                        if (next && ab != null && ab.isEnable()) {
                            ab.resetAntiAfkTimer();
                        }
                        break;
                    }
                case 1:
                    {
                        boolean next = !AutoBuy.shulkerValuation.get();
                        AutoBuy.shulkerValuation.set(next);
                        break;
                    }
                case 2:
                    {
                        boolean next = !AutoBuy.soundAlert.get();
                        AutoBuy.soundAlert.set(next);
                        break;
                    }
                case 3:
                    {
                        boolean next = !AutoBuy.chatLogs.get();
                        AutoBuy.chatLogs.set(next);
                    }
            }
        }
    }

    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float mx = (float) mouseX;
            float my = (float) mouseY;
            if (!ONLY_BACKGROUND) {
                float sidebarWidth = 105.0F;
                float contentStartX = this.windowX + sidebarWidth;
                float contentEndX = this.windowX + 360.0F;
                float visibleTop = this.windowY + 28.0F;
                float visibleBottom = this.windowY + 250.0F;
                if (mx >= contentStartX
                        && mx <= contentEndX
                        && my >= visibleTop
                        && my <= visibleBottom) {
                    if (!this.searchQuery.trim().isEmpty()) {
                        this.targetSearchScrollY += (float) verticalAmount * 32.0F;
                        this.targetSearchScrollY =
                                MathHelper.clamp(
                                        this.targetSearchScrollY, -this.maxSearchScroll, 0.0F);
                        return true;
                    }

                    if (this.selectedTab >= 0 && this.selectedTab < 4) {
                        this.targetTabScrollY[this.selectedTab] =
                                this.targetTabScrollY[this.selectedTab]
                                        + (float) verticalAmount * 32.0F;
                        this.targetTabScrollY[this.selectedTab] =
                                MathHelper.clamp(
                                        this.targetTabScrollY[this.selectedTab],
                                        -this.maxTabScroll[this.selectedTab],
                                        0.0F);
                        return true;
                    }
                }

                return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
            } else {
                if (this.selectedTopTab == 2) {
                    float tabH = 19.0F;
                    float rowGap = 6.0F;
                    List<AutoBuyItem> displayItems = this.getFilteredItems();
                    int totalRows = (displayItems.size() + 2) / 3;
                    float addBtnH = 19.0F;
                    float totalItemsH = 8.0F + totalRows * (tabH + rowGap) + 4.0F + addBtnH + 12.0F;
                    float secondLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                    float contentClipY = secondLineY + 2.0F;
                    float footerH = 20.0F;
                    float bottomLineY = this.windowY + 250.0F - footerH;
                    float contentClipH = bottomLineY - contentClipY - 2.0F;
                    float maxScroll = Math.max(0.0F, totalItemsH - contentClipH);
                    if (maxScroll > 0.0F
                            && mx >= this.windowX
                            && mx <= this.windowX + 360.0F
                            && my >= this.windowY
                            && my <= this.windowY + 250.0F) {
                        this.targetItemsScrollY =
                                MathHelper.clamp(
                                        this.targetItemsScrollY + (float) verticalAmount * 24.0F,
                                        -maxScroll,
                                        0.0F);
                        return true;
                    }
                } else if (this.selectedTopTab == 0
                        || this.selectedTopTab == 1
                        || this.selectedTopTab == 3) {
                    float maxScroll = this.maxTabScroll[this.selectedTopTab];
                    if (maxScroll > 0.0F
                            && mx >= this.windowX
                            && mx <= this.windowX + 360.0F
                            && my >= this.windowY
                            && my <= this.windowY + 250.0F) {
                        this.targetTabScrollY[this.selectedTopTab] =
                                MathHelper.clamp(
                                        this.targetTabScrollY[this.selectedTopTab]
                                                + (float) verticalAmount * 24.0F,
                                        -maxScroll,
                                        0.0F);
                        return true;
                    }
                }

                return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
            }
        } else {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
    }

    public boolean mouseClicked(Click click, boolean doubled) {
        float mx = (float) click.x();
        float my = (float) click.y();
        float barW = 108.0F;
        float barH = 18.0F;
        float barX = this.windowX + 360.0F - 12.0F - barW;
        float barY = this.windowY + (30.0F - barH) / 2.0F;
        if (this.selectedTopTab == 2
                && this.headerPriceBarAnim > 0.5F
                && mx >= barX
                && mx <= barX + barW
                && my >= barY
                && my <= barY + barH) {
            if (click.button() == 0) {
                if (this.editingItem == null) {
                    for (AutoBuyItem it : this.getAllItems()) {
                        if (it.isEnabled()) {
                            this.editingItem = it;
                            this.editingPriceText =
                                    it.getMaxPrice() > 0L ? String.valueOf(it.getMaxPrice()) : "";
                            break;
                        }
                    }
                }
            } else if (click.button() == 1 && this.editingItem != null) {
                this.editingItem = null;
                this.editingPriceText = "";
            }

            return true;
        } else {
            if (this.popupAnim > 0.5F) {
                float cardW = 336.0F;
                float cardH = 46.0F;
                float cardX = this.windowX + 12.0F;
                float cardBaseY = this.windowY + 250.0F - 20.0F - cardH - 6.0F;
                if (mx >= cardX
                        && mx <= cardX + cardW
                        && my >= cardBaseY
                        && my <= cardBaseY + cardH) {
                    this.popupEndTime = 0L;
                    return true;
                }
            }

            if (this.isBindingAutoSellKey && click.button() > 1) {
                AutoSell.bindKey.set(-(click.button() + 100));
                this.isBindingAutoSellKey = false;
                ClientSounds.getInstance().playModePickSound();
                return true;
            } else {
                if (click.button() == 0) {
                    float tabY = this.windowY + 30.0F + 6.0F;
                    float tabH = 19.0F;
                    float tabW = 79.5F;
                    float[] tabXs =
                            new float[] {
                                this.windowX + 12.0F,
                                this.windowX + 97.5F,
                                this.windowX + 183.0F,
                                this.windowX + 268.5F
                            };

                    for (int i = 0; i < 4; i++) {
                        float tx = tabXs[i];
                        if (mx >= tx && mx <= tx + tabW && my >= tabY && my <= tabY + tabH) {
                            if (this.selectedTopTab != i) {
                                this.selectedTopTab = i;
                                this.editingItem = null;
                                this.editingPriceText = "";
                                this.headerSearchFocused = false;
                                this.configNameFocused = false;
                                this.isBindingAutoSellKey = false;
                                ClientSounds.getInstance().playModePickSound();
                            }

                            return true;
                        }
                    }

                    float contentStartX = this.windowX + 12.0F;
                    float contentEndX = this.windowX + 360.0F - 12.0F;
                    float secondLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                    float contentClipY = secondLineY + 2.0F;
                    float footerH = 20.0F;
                    float bottomLineY = this.windowY + 250.0F - footerH;
                    float contentClipH = bottomLineY - contentClipY - 2.0F;
                    if (this.selectedTopTab == 0
                            && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                        float rowH = 19.0F;
                        float rowGap = 3.5F;
                        float btnH = 20.0F;
                        float btnGap = 4.0F;
                        float clickY = secondLineY + 6.0F + this.tabScrollY[0];
                        if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
                            if (my >= clickY
                                    && my <= clickY + rowH
                                    && my >= contentClipY
                                    && my <= contentClipY + contentClipH) {
                                this.isBindingAutoSellKey = !this.isBindingAutoSellKey;
                                ClientSounds.getInstance().playModePickSound();
                                return true;
                            }

                            clickY += rowH + rowGap;

                            for (int ix = 0; ix < 2; ix++) {
                                if (mx >= contentStartX
                                        && mx <= contentEndX
                                        && my >= clickY
                                        && my <= clickY + rowH
                                        && my >= contentClipY
                                        && my <= contentClipY + contentClipH) {
                                    this.handleTab0ToggleClick(ix);
                                    ClientSounds.getInstance().playModePickSound();
                                    return true;
                                }

                                clickY += rowH + rowGap;
                            }
                        } else {
                            for (int ix = 0; ix < 4; ix++) {
                                if (mx >= contentStartX
                                        && mx <= contentEndX
                                        && my >= clickY
                                        && my <= clickY + rowH
                                        && my >= contentClipY
                                        && my <= contentClipY + contentClipH) {
                                    this.handleTab0ToggleClick(ix);
                                    return true;
                                }

                                clickY += rowH + rowGap;
                            }
                        }

                        clickY += 4.0F;
                        if (mx >= contentStartX
                                && mx <= contentEndX
                                && my >= clickY
                                && my <= clickY + btnH
                                && my >= contentClipY
                                && my <= contentClipY + contentClipH) {
                            if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
                                AutoSell as = AutoSell.getInstance();
                                if (as != null && as.isEnable()) {
                                    as.stopFromScreen();
                                    ClientSounds.getInstance().playModePickSound();
                                } else {
                                    this.launchAutoSell();
                                }
                            } else {
                                AutoBuy ab = AutoBuy.getInstance();
                                if (ab != null && ab.isEnable()) {
                                    ab.stopFromScreen();
                                    ClientSounds.getInstance().playModePickSound();
                                } else {
                                    this.launchAutoBuy();
                                }
                            }

                            return true;
                        }
                    } else if (this.selectedTopTab == 1
                            && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                        float clickYx = secondLineY + 6.0F + this.tabScrollY[1];
                        float trackX = contentStartX + 2.0F;
                        float trackW = contentEndX - trackX - 2.0F;
                        float lineY = clickYx + 19.0F;
                        if (mx >= trackX - 6.0F
                                && mx <= trackX + trackW + 6.0F
                                && my >= lineY - 8.0F
                                && my <= lineY + 10.0F
                                && my >= contentClipY
                                && my <= contentClipY + contentClipH) {
                            this.isDraggingParserSlider = true;
                            float ratio = MathHelper.clamp((mx - trackX) / trackW, 0.0F, 1.0F);
                            float val = Math.round(1.0F + ratio * 99.0F);
                            if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
                                AutoSell.autoParserPercent.set(val);
                            } else {
                                AutoBuy.autoParserPercent.set(val);
                            }

                            return true;
                        }

                        clickYx += 36.0F;
                        float btnHx = 20.0F;
                        if (mx >= contentStartX
                                && mx <= contentEndX
                                && my >= clickYx
                                && my <= clickYx + btnHx
                                && my >= contentClipY
                                && my <= contentClipY + contentClipH) {
                            ClientSounds.getInstance().playModePickSound();
                            if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
                                AutoSell as = AutoSell.getInstance();
                                if (as != null) {
                                    if (as.isParsingActive()) {
                                        as.stopParser();
                                    } else {
                                        boolean hasEnabled = false;

                                        for (AutoBuyItem item : AutoSellItemList.getItems()) {
                                            if (item.isEnabled()) {
                                                hasEnabled = true;
                                                break;
                                            }
                                        }

                                        if (hasEnabled) {
                                            as.startParser();
                                            this.close();
                                        } else {
                                            ChatUtil.addText(
                                                    "§c[AutoSell] Не выбрано ни одного предмета для"
                                                        + " парсинга!");
                                        }
                                    }
                                }
                            } else {
                                AutoBuy ab = AutoBuy.getInstance();
                                if (ab != null) {
                                    if (ab.isParsingActive()) {
                                        ab.stopParser();
                                    } else {
                                        boolean hasEnabled = false;

                                        for (AutoBuyItem itemx : ItemList.getItems()) {
                                            if (itemx.isEnabled()) {
                                                hasEnabled = true;
                                                break;
                                            }
                                        }

                                        if (hasEnabled) {
                                            ab.startParser();
                                            this.close();
                                        } else {
                                            ChatUtil.addText(
                                                    "§c[AutoBuy] Не выбрано ни одного предмета для"
                                                        + " парсинга!");
                                        }
                                    }
                                }
                            }

                            return true;
                        }
                    } else if (this.selectedTopTab == 2
                            && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                        this.headerSearchFocused = false;
                        float rowGapx = 6.0F;
                        float itemBtnW = 108.0F;
                        float[] itemColXs =
                                new float[] {
                                    this.windowX + 12.0F,
                                    this.windowX + (360.0F - itemBtnW) / 2.0F,
                                    this.windowX + 360.0F - 12.0F - itemBtnW
                                };
                        List<AutoBuyItem> displayItems = this.getFilteredItems();

                        for (int k = 0; k < displayItems.size(); k++) {
                            int col = k % 3;
                            int row = k / 3;
                            float bx = itemColXs[col];
                            float by =
                                    secondLineY + 8.0F + row * (tabH + rowGapx) + this.itemsScrollY;
                            if (mx >= bx
                                    && mx <= bx + itemBtnW
                                    && my >= by
                                    && my <= by + tabH
                                    && my >= contentClipY
                                    && my <= contentClipY + contentClipH) {
                                AutoBuyItem itemxx = displayItems.get(k);
                                if (itemxx.isEnabled()) {
                                    itemxx.setEnabled(false);
                                    if (this.editingItem == itemxx) {
                                        this.editingItem = null;
                                        this.editingPriceText = "";
                                    }
                                } else {
                                    itemxx.setEnabled(true);
                                    this.editingItem = itemxx;
                                    this.editingPriceText =
                                            itemxx.getMaxPrice() > 0L
                                                    ? String.valueOf(itemxx.getMaxPrice())
                                                    : "";
                                }

                                ClientSounds.getInstance().playModePickSound();
                                return true;
                            }
                        }

                        int totalRows = (displayItems.size() + 2) / 3;
                        float addBtnH = 19.0F;
                        float addBtnW = contentEndX - contentStartX;
                        float addBtnY =
                                secondLineY
                                        + 8.0F
                                        + totalRows * (tabH + rowGapx)
                                        + 4.0F
                                        + this.itemsScrollY;
                        if (mx >= contentStartX
                                && mx <= contentStartX + addBtnW
                                && my >= addBtnY
                                && my <= addBtnY + addBtnH
                                && my >= contentClipY
                                && my <= contentClipY + contentClipH) {
                            this.showCustomItemPopup();
                            ClientSounds.getInstance().playModePickSound();
                            return true;
                        }
                    } else if (this.selectedTopTab == 3
                            && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                        float leftPad = 4.0F;
                        float rightPad = 4.0F;
                        float btnSize = 20.0F;
                        float btnGapx = 4.0F;
                        float fieldX = contentStartX + leftPad;
                        float fieldY = secondLineY + 6.0F;
                        float btnX = contentEndX - rightPad - btnSize;
                        float fieldW = btnX - btnGapx - fieldX;
                        float fieldH = 20.0F;
                        if (mx >= fieldX
                                && mx <= fieldX + fieldW
                                && my >= fieldY
                                && my <= fieldY + fieldH
                                && my >= contentClipY
                                && my <= contentClipY + contentClipH) {
                            this.configNameFocused = true;
                            ClientSounds.getInstance().playModePickSound();
                            return true;
                        }

                        if (mx >= btnX
                                && mx <= btnX + btnSize
                                && my >= fieldY
                                && my <= fieldY + btnSize
                                && my >= contentClipY
                                && my <= contentClipY + contentClipH) {
                            this.configNameFocused = false;
                            if (!this.configNameText.trim().isEmpty()) {
                                this.saveCurrentConfig(this.configNameText.trim());
                                this.configNameText = "";
                            }

                            return true;
                        }

                        this.configNameFocused = false;
                        float rowGapx = 6.0F;
                        float cfgStartX = contentStartX + leftPad;
                        float cfgEndX = contentEndX - rightPad;
                        float availableW = cfgEndX - cfgStartX;
                        float itemBtnW = 105.0F;
                        float[] itemColXs =
                                new float[] {
                                    cfgStartX,
                                    cfgStartX + (availableW - itemBtnW) / 2.0F,
                                    cfgEndX - itemBtnW
                                };
                        float sepLineY = fieldY + fieldH + 6.0F;
                        float gridStartY = sepLineY + 6.0F;
                        float gridClipH = contentClipY + contentClipH - gridStartY;
                        List<String> configs = this.getSavedConfigs();

                        for (int kx = 0; kx < configs.size(); kx++) {
                            int col = kx % 3;
                            int row = kx / 3;
                            float bx = itemColXs[col];
                            float by = gridStartY + row * (tabH + rowGapx) + this.tabScrollY[3];
                            if (mx >= bx
                                    && mx <= bx + itemBtnW
                                    && my >= by
                                    && my <= by + tabH
                                    && my >= gridStartY
                                    && my <= gridStartY + gridClipH) {
                                String cfgName = configs.get(kx);
                                this.loadConfigByName(cfgName);
                                return true;
                            }
                        }
                    }
                }

                if (click.button() == 1) {
                    if (this.isBindingAutoSellKey) {
                        AutoSell.bindKey.set(-1);
                        this.isBindingAutoSellKey = false;
                        ClientSounds.getInstance().playModePickSound();
                        return true;
                    }

                    if (this.mode == TestScreen.ScreenMode.AUTO_SELL
                            && this.selectedTopTab == 0
                            && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                        float rowHx = 19.0F;
                        float secondLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                        float contentClipY = secondLineY + 2.0F;
                        float footerH = 20.0F;
                        float bottomLineY = this.windowY + 250.0F - footerH;
                        float contentClipH = bottomLineY - contentClipY - 2.0F;
                        float keyRowY = secondLineY + 6.0F + this.tabScrollY[0];
                        if (mx >= this.windowX + 12.0F
                                && mx <= this.windowX + 360.0F - 12.0F
                                && my >= keyRowY
                                && my <= keyRowY + rowHx
                                && my >= contentClipY
                                && my <= contentClipY + contentClipH) {
                            AutoSell.bindKey.set(-1);
                            this.isBindingAutoSellKey = false;
                            ClientSounds.getInstance().playModePickSound();
                            return true;
                        }
                    }

                    float secondLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                    float tabH = 19.0F;
                    float tabW = 108.0F;
                    float rowGapx = 6.0F;
                    float contentClipY = secondLineY + 2.0F;
                    float footerH = 20.0F;
                    float bottomLineY = this.windowY + 250.0F - footerH;
                    float contentClipH = bottomLineY - contentClipY - 2.0F;
                    if (this.selectedTopTab == 2
                            && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                        float[] itemColXs =
                                new float[] {
                                    this.windowX + 12.0F,
                                    this.windowX + (360.0F - tabW) / 2.0F,
                                    this.windowX + 360.0F - 12.0F - tabW
                                };
                        List<AutoBuyItem> displayItems = this.getFilteredItems();

                        for (int kxx = 0; kxx < displayItems.size(); kxx++) {
                            int col = kxx % 3;
                            int row = kxx / 3;
                            float bx = itemColXs[col];
                            float by =
                                    secondLineY + 8.0F + row * (tabH + rowGapx) + this.itemsScrollY;
                            if (mx >= bx
                                    && mx <= bx + tabW
                                    && my >= by
                                    && my <= by + tabH
                                    && my >= contentClipY
                                    && my <= contentClipY + contentClipH) {
                                AutoBuyItem itemxx = displayItems.get(kxx);
                                itemxx.setEnabled(!itemxx.isEnabled());
                                if (this.editingItem == itemxx) {
                                    this.editingItem = null;
                                    this.editingPriceText = "";
                                }

                                ClientSounds.getInstance().playModePickSound();
                                return true;
                            }
                        }
                    } else if (this.selectedTopTab == 3
                            && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                        float leftPadx = 4.0F;
                        float rightPadx = 4.0F;
                        float contentStartX = this.windowX + 12.0F;
                        float contentEndX = this.windowX + 360.0F - 12.0F;
                        float cfgStartX = contentStartX + leftPadx;
                        float cfgEndX = contentEndX - rightPadx;
                        float availableW = cfgEndX - cfgStartX;
                        float itemBtnW = 105.0F;
                        float[] itemColXs =
                                new float[] {
                                    cfgStartX,
                                    cfgStartX + (availableW - itemBtnW) / 2.0F,
                                    cfgEndX - itemBtnW
                                };
                        float fieldHx = 20.0F;
                        float fieldYx = secondLineY + 6.0F;
                        float sepLineY = fieldYx + fieldHx + 6.0F;
                        float gridStartY = sepLineY + 6.0F;
                        float gridClipH = contentClipY + contentClipH - gridStartY;
                        List<String> configs = this.getSavedConfigs();

                        for (int kxxx = 0; kxxx < configs.size(); kxxx++) {
                            int col = kxxx % 3;
                            int row = kxxx / 3;
                            float bx = itemColXs[col];
                            float by = gridStartY + row * (tabH + rowGapx) + this.tabScrollY[3];
                            if (mx >= bx
                                    && mx <= bx + itemBtnW
                                    && my >= by
                                    && my <= by + tabH
                                    && my >= gridStartY
                                    && my <= gridStartY + gridClipH) {
                                String cfgName = configs.get(kxxx);
                                this.deleteConfigByName(cfgName);
                                return true;
                            }
                        }
                    }
                }

                if (ONLY_BACKGROUND) {
                    if (click.button() == 0) {
                        this.editingItem = null;
                        this.editingPriceText = "";
                        this.headerSearchFocused = false;
                        this.configNameFocused = false;
                        if (mx >= this.windowX
                                && mx <= this.windowX + 360.0F
                                && my >= this.windowY
                                && my <= this.windowY + 250.0F) {
                            this.isDragging = true;
                            this.dragOffsetX = mx - this.windowX;
                            this.dragOffsetY = my - this.windowY;
                            return true;
                        }
                    }

                    return super.mouseClicked(click, doubled);
                } else {
                    if (click.button() == 0) {
                        float topRightBoxW = 76.0F;
                        float topRightBoxH = 18.0F;
                        float topRightBoxX = this.windowX + 360.0F - topRightBoxW - 10.0F;
                        float horizontalLineY = this.windowY + 28.0F;
                        float topRightBoxY =
                                this.windowY
                                        + (horizontalLineY - this.windowY - topRightBoxH) / 2.0F;
                        if (mx >= topRightBoxX
                                && mx <= topRightBoxX + topRightBoxW
                                && my >= topRightBoxY
                                && my <= topRightBoxY + topRightBoxH) {
                            this.searchFocused = true;
                            return true;
                        }

                        this.searchFocused = false;
                        float sidebarWidth = 105.0F;
                        float tabW = 85.0F;
                        float tabStartX = this.windowX + 10.0F;
                        float tabH = 19.0F;
                        float tabGap = 4.0F;
                        float tabStartY = horizontalLineY + 22.0F;

                        for (int j = 0; j < 4; j++) {
                            float ty = tabStartY + j * (tabH + tabGap);
                            if (mx >= tabStartX
                                    && mx <= tabStartX + tabW
                                    && my >= ty
                                    && my <= ty + tabH) {
                                this.selectedTab = j;
                                this.searchQuery = "";
                                this.searchFocused = false;
                                return true;
                            }
                        }

                        float bottomBoxH = 19.0F;
                        float bottomGap = 4.0F;
                        float bottomBox2Y = this.windowY + 250.0F - 12.0F - bottomBoxH;
                        float bottomBox1Y = bottomBox2Y - bottomBoxH - bottomGap;
                        if (mx >= tabStartX
                                && mx <= tabStartX + tabW
                                && my >= bottomBox1Y
                                && my <= bottomBox1Y + bottomBoxH) {
                            for (AutoBuyItem itemxx : this.getAllItems()) {
                                itemxx.setEnabled(false);
                            }

                            this.targetTabScrollY[0] = 0.0F;
                            this.searchQuery = "";
                            this.searchFocused = false;
                            return true;
                        }

                        if (mx >= tabStartX
                                && mx <= tabStartX + tabW
                                && my >= bottomBox2Y
                                && my <= bottomBox2Y + bottomBoxH) {
                            this.close();
                            return true;
                        }

                        float contentStartX = this.windowX + 105.0F + 10.0F;
                        float contentEndX = this.windowX + 360.0F - 10.0F;
                        float totalAvailableW = contentEndX - contentStartX;
                        float visibleTop = horizontalLineY + 4.0F;
                        float visibleBottom = this.windowY + 250.0F - 6.0F;
                        if (!this.searchQuery.trim().isEmpty()) {
                            float boxGap = 5.0F;
                            float cardW = 24.0F;
                            float cardH = 24.0F;
                            int boxCountPerRow = this.getBoxCountPerRow(totalAvailableW, boxGap);
                            float actualStartX =
                                    contentStartX
                                            + Math.max(
                                                    0.0F,
                                                    (totalAvailableW
                                                                    - (boxCountPerRow * cardW
                                                                            + (boxCountPerRow - 1)
                                                                                    * boxGap))
                                                            / 2.0F);
                            List<TestScreen.SearchResult> searchResults = this.getSearchResults();

                            for (int ix = 0; ix < searchResults.size(); ix++) {
                                TestScreen.SearchResult res = searchResults.get(ix);
                                int col = ix % boxCountPerRow;
                                int row = ix / boxCountPerRow;
                                float bx = actualStartX + col * (cardW + boxGap);
                                float by =
                                        visibleTop
                                                + 16.0F
                                                + row * (cardH + boxGap)
                                                + this.searchScrollY;
                                if (mx >= bx
                                        && mx <= bx + cardW
                                        && my >= by
                                        && my <= by + cardH
                                        && my >= visibleTop
                                        && my <= visibleBottom) {
                                    res.item.setEnabled(!res.item.isEnabled());
                                    return true;
                                }
                            }
                        } else if (this.selectedTab == 0) {
                            List<AutoBuyItem> items = this.getAllItems();
                            float boxGap = 5.0F;
                            float cardW = 24.0F;
                            float cardH = 24.0F;
                            int boxCountPerRow = this.getBoxCountPerRow(totalAvailableW, boxGap);
                            float actualStartX =
                                    contentStartX
                                            + Math.max(
                                                    0.0F,
                                                    (totalAvailableW
                                                                    - (boxCountPerRow * cardW
                                                                            + (boxCountPerRow - 1)
                                                                                    * boxGap))
                                                            / 2.0F);

                            for (int ixx = 0; ixx < items.size(); ixx++) {
                                int col = ixx % boxCountPerRow;
                                int row = ixx / boxCountPerRow;
                                float bx = actualStartX + col * (cardW + boxGap);
                                float by =
                                        visibleTop
                                                + 16.0F
                                                + row * (cardH + boxGap)
                                                + this.tabScrollY[0];
                                if (mx >= bx
                                        && mx <= bx + cardW
                                        && my >= by
                                        && my <= by + cardH
                                        && my >= visibleTop
                                        && my <= visibleBottom) {
                                    AutoBuyItem itemxx = items.get(ixx);
                                    itemxx.setEnabled(!itemxx.isEnabled());
                                    return true;
                                }
                            }
                        } else {
                            this.handleControlsClick(
                                    this.selectedTab,
                                    mx,
                                    my,
                                    contentStartX,
                                    contentEndX,
                                    visibleTop + 14.0F);
                        }

                        if (mx >= this.windowX
                                && mx <= this.windowX + 360.0F
                                && my >= this.windowY
                                && my <= this.windowY + 28.0F) {
                            this.isDragging = true;
                            this.dragOffsetX = mx - this.windowX;
                            this.dragOffsetY = my - this.windowY;
                            return true;
                        }
                    }

                    if (click.button() == 1
                            && this.selectedTab == 1
                            && this.searchQuery.trim().isEmpty()) {
                        float horizontalLineYx = this.windowY + 28.0F;
                        float contentStartXx = this.windowX + 105.0F + 10.0F;
                        float contentEndXx = this.windowX + 360.0F - 10.0F;
                        float visibleTopx = horizontalLineYx + 1.0F;
                        float visibleBottomx = this.windowY + 250.0F - 6.0F;
                        float curY = visibleTopx + 14.0F + this.tabScrollY[1];
                        curY += 136.0F;
                        List<AutoBuyItem> selectedItems = new ArrayList<>();

                        for (AutoBuyItem itx : this.getAllItems()) {
                            if (itx.isEnabled()) {
                                selectedItems.add(itx);
                            }
                        }

                        if (!selectedItems.isEmpty()) {
                            float totalAvailableWx = contentEndXx - contentStartXx - 8.0F;
                            float cardW = 24.0F;
                            float cardH = 24.0F;
                            float boxGap = 5.0F;
                            int boxCountPerRow =
                                    Math.max(
                                            1,
                                            (int)
                                                    Math.floor(
                                                            (totalAvailableWx + boxGap)
                                                                    / (cardW + boxGap)));
                            float actualStartX =
                                    contentStartXx
                                            + 4.0F
                                            + Math.max(
                                                    0.0F,
                                                    (totalAvailableWx
                                                                    - (boxCountPerRow * cardW
                                                                            + (boxCountPerRow - 1)
                                                                                    * boxGap))
                                                            / 2.0F);

                            for (int ixxx = 0; ixxx < selectedItems.size(); ixxx++) {
                                AutoBuyItem itemxx = selectedItems.get(ixxx);
                                int col = ixxx % boxCountPerRow;
                                int row = ixxx / boxCountPerRow;
                                float bx = actualStartX + col * (cardW + boxGap);
                                float by = curY + row * (cardH + boxGap);
                                if (mx >= bx
                                        && mx <= bx + cardW
                                        && my >= by
                                        && my <= by + cardH
                                        && my >= visibleTopx
                                        && my <= visibleBottomx) {
                                    itemxx.setEnabled(false);
                                    if (this.editingItem == itemxx) {
                                        this.editingItem = null;
                                        this.editingPriceText = "";
                                    }

                                    return true;
                                }
                            }
                        }
                    }

                    return super.mouseClicked(click, doubled);
                }
            }
        }
    }

    private void handleControlsClick(
            int tabIndex,
            float mx,
            float my,
            float contentStartX,
            float contentEndX,
            float startY) {
        float curY = startY + this.tabScrollY[tabIndex];
        if (tabIndex == 1) {
            AutoBuy ab = AutoBuy.getInstance();
            if (this.isRowClicked(mx, my, curY, 22.0F, contentStartX, contentEndX)) {
                if (ab != null) {
                    ab.toggle();
                    if (ab.isEnable() && AutoBuy.antiAfk.get()) {
                        ab.resetAntiAfkTimer();
                    }
                }

                return;
            }

            curY += 26.0F;
            if (this.isRowClicked(mx, my, curY, 22.0F, contentStartX, contentEndX)) {
                boolean next = !AutoBuy.antiAfk.get();
                AutoBuy.antiAfk.set(next);
                if (next && ab != null && ab.isEnable()) {
                    ab.resetAntiAfkTimer();
                }

                return;
            }

            curY += 26.0F;
            if (this.isRowClicked(mx, my, curY, 22.0F, contentStartX, contentEndX)) {
                boolean next = !AutoBuy.shulkerValuation.get();
                AutoBuy.shulkerValuation.set(next);
                return;
            }

            curY += 26.0F;
            float btnX = contentStartX + 4.0F;
            float btnW = contentEndX - btnX - 8.0F;
            float btnH = 20.0F;
            if (mx >= btnX && mx <= btnX + btnW && my >= curY + 4.0F && my <= curY + 4.0F + btnH) {
                this.launchAutoBuy();
                return;
            }

            curY += 24.0F;
            curY += 8.0F;
            curY += 8.0F;
            curY += 18.0F;
            List<AutoBuyItem> selectedItems = new ArrayList<>();

            for (AutoBuyItem it : this.getAllItems()) {
                if (it.isEnabled()) {
                    selectedItems.add(it);
                }
            }

            if (!selectedItems.isEmpty()) {
                float totalAvailableW = contentEndX - contentStartX - 8.0F;
                float cardW = 24.0F;
                float cardH = 24.0F;
                float boxGap = 5.0F;
                int boxCountPerRow =
                        Math.max(
                                1, (int) Math.floor((totalAvailableW + boxGap) / (cardW + boxGap)));
                float actualStartX =
                        contentStartX
                                + 4.0F
                                + Math.max(
                                        0.0F,
                                        (totalAvailableW
                                                        - (boxCountPerRow * cardW
                                                                + (boxCountPerRow - 1) * boxGap))
                                                / 2.0F);

                for (int i = 0; i < selectedItems.size(); i++) {
                    AutoBuyItem item = selectedItems.get(i);
                    int col = i % boxCountPerRow;
                    int row = i / boxCountPerRow;
                    float bx = actualStartX + col * (cardW + boxGap);
                    float by = curY + row * (cardH + boxGap);
                    if (mx >= bx && mx <= bx + cardW && my >= by && my <= by + cardH) {
                        this.editingItem = item;
                        this.editingPriceText =
                                item.getMaxPrice() > 0L ? String.valueOf(item.getMaxPrice()) : "";
                        this.searchFocused = false;
                        return;
                    }
                }

                int totalRows = (selectedItems.size() + boxCountPerRow - 1) / boxCountPerRow;
                curY += totalRows * (cardH + boxGap) + 8.0F;
            }

            float barX = contentStartX + 4.0F;
            float barW = contentEndX - contentStartX - 12.0F;
            float barH = 20.0F;
            if (mx >= barX && mx <= barX + barW && my >= curY && my <= curY + barH) {
                if (this.editingItem == null && !selectedItems.isEmpty()) {
                    this.editingItem = selectedItems.get(0);
                    this.editingPriceText =
                            this.editingItem.getMaxPrice() > 0L
                                    ? String.valueOf(this.editingItem.getMaxPrice())
                                    : "";
                }

                this.searchFocused = false;
                return;
            }

            this.editingItem = null;
            this.editingPriceText = "";
        } else if (tabIndex == 2) {
            if (this.isRowClicked(mx, my, curY, 22.0F, contentStartX, contentEndX)) {
                boolean next = !AutoBuy.autoParser.get();
                AutoBuy.autoParser.set(next);
                return;
            }

            curY += 26.0F;
            float trackX = contentStartX + 4.0F;
            float trackW = contentEndX - trackX - 8.0F;
            float trackY = curY + 18.0F;
            if (mx >= trackX - 4.0F
                    && mx <= trackX + trackW + 4.0F
                    && my >= trackY - 5.0F
                    && my <= trackY + 8.0F) {
                this.activeDraggingSlider = 2;
                this.applySlider2(mx, trackX, trackW);
                return;
            }

            curY += 34.0F;
            float btnXx = contentStartX + 4.0F;
            float btnWx = contentEndX - btnXx - 8.0F;
            float btnHx = 20.0F;
            if (mx >= btnXx
                    && mx <= btnXx + btnWx
                    && my >= curY + 4.0F
                    && my <= curY + 4.0F + btnHx) {
                boolean next = !AutoBuy.autoParser.get();
                AutoBuy.autoParser.set(next);
            }
        } else {
            if (this.isRowClicked(mx, my, curY, 22.0F, contentStartX, contentEndX)) {
                boolean next = !AutoBuy.autoRefresh.get();
                AutoBuy.autoRefresh.set(next);
                return;
            }

            curY += 26.0F;
            if (this.isRowClicked(mx, my, curY, 22.0F, contentStartX, contentEndX)) {
                boolean next = !AutoBuy.soundAlert.get();
                AutoBuy.soundAlert.set(next);
                return;
            }

            curY += 26.0F;
            if (this.isRowClicked(mx, my, curY, 22.0F, contentStartX, contentEndX)) {
                boolean next = !AutoBuy.chatLogs.get();
                AutoBuy.chatLogs.set(next);
                return;
            }

            curY += 26.0F;
            float btnXx = contentStartX + 4.0F;
            float btnWx = contentEndX - btnXx - 8.0F;
            float btnHx = 20.0F;
            if (mx >= btnXx
                    && mx <= btnXx + btnWx
                    && my >= curY + 4.0F
                    && my <= curY + 4.0F + btnHx) {
                this.launchAutoBuy();
                return;
            }
        }
    }

    private void launchAutoBuy() {
        ClientSounds.getInstance().playModePickSound();
        AutoBuy ab = AutoBuy.getInstance();
        if (ab != null && !ab.isEnable()) {
            ab.startFromScreen();
        }

        this.close();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendChatCommand("ah");
        }
    }

    private void launchAutoSell() {
        ClientSounds.getInstance().playModePickSound();
        AutoSell as = AutoSell.getInstance();
        if (as != null && !as.isEnable()) {
            as.startFromScreen();
        }

        this.close();
    }

    private boolean isRowClicked(
            float mx, float my, float rowY, float rowH, float contentStartX, float contentEndX) {
        return mx >= contentStartX && mx <= contentEndX && my >= rowY && my <= rowY + rowH;
    }

    private void applySlider2(float mx, float trackX, float trackW) {
        float ratio = MathHelper.clamp((mx - trackX) / trackW, 0.0F, 1.0F);
        float val = 1.0F + ratio * 99.0F;
        val = Math.round(val);
        if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
            AutoSell.autoParserPercent.set(val);
        } else {
            AutoBuy.autoParserPercent.set(val);
        }
    }

    public boolean mouseReleased(Click click) {
        this.isDragging = false;
        this.isDraggingParserSlider = false;
        this.activeDraggingSlider = 0;
        return super.mouseReleased(click);
    }

    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        float mx = (float) click.x();
        float my = (float) click.y();
        if (this.isDraggingParserSlider) {
            float contentStartX = this.windowX + 12.0F;
            float contentEndX = this.windowX + 360.0F - 12.0F;
            float trackX = contentStartX + 2.0F;
            float trackW = contentEndX - trackX - 2.0F;
            float ratio = MathHelper.clamp((mx - trackX) / trackW, 0.0F, 1.0F);
            float val = Math.round(1.0F + ratio * 99.0F);
            if (this.mode == TestScreen.ScreenMode.AUTO_SELL) {
                AutoSell.autoParserPercent.set(val);
            } else {
                AutoBuy.autoParserPercent.set(val);
            }

            return true;
        } else if (this.isDragging) {
            this.windowX = mx - this.dragOffsetX;
            this.windowY = my - this.dragOffsetY;
            return true;
        } else if (this.activeDraggingSlider == 2) {
            float contentStartX = this.windowX + 105.0F + 10.0F;
            float contentEndX = this.windowX + 360.0F - 10.0F;
            float trackX = contentStartX + 4.0F;
            float trackW = contentEndX - trackX - 8.0F;
            this.applySlider2(mx, trackX, trackW);
            return true;
        } else {
            return super.mouseDragged(click, offsetX, offsetY);
        }
    }

    public boolean charTyped(CharInput input) {
        if (this.editingItem != null) {
            char c = (char) input.codepoint();
            if (Character.isDigit(c) && this.editingPriceText.length() < 9) {
                this.editingPriceText = this.editingPriceText + c;
                this.editingItem.setMaxPriceFromString(this.editingPriceText);
                return true;
            }
        }

        if (this.headerSearchFocused) {
            char c = (char) input.codepoint();
            if (c >= ' ' && c != 127) {
                this.headerSearchQuery = this.headerSearchQuery + c;
                this.targetItemsScrollY = 0.0F;
                return true;
            }
        }

        if (this.configNameFocused) {
            char c = (char) input.codepoint();
            if (c >= ' ' && c != 127 && this.configNameText.length() < 30) {
                this.configNameText = this.configNameText + c;
                return true;
            }
        }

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
        if (!this.isBindingAutoSellKey) {
            if (this.configNameFocused) {
                if (input.key() == 256) {
                    this.configNameFocused = false;
                    return true;
                } else if (input.key() == 259) {
                    if (!this.configNameText.isEmpty()) {
                        this.configNameText =
                                this.configNameText.substring(0, this.configNameText.length() - 1);
                    }

                    return true;
                } else if (input.key() != 257 && input.key() != 335) {
                    return true;
                } else {
                    this.configNameFocused = false;
                    return true;
                }
            } else if (this.editingItem != null) {
                if (input.key() == 259) {
                    if (!this.editingPriceText.isEmpty()) {
                        this.editingPriceText =
                                this.editingPriceText.substring(
                                        0, this.editingPriceText.length() - 1);
                        this.editingItem.setMaxPriceFromString(this.editingPriceText);
                    } else {
                        this.editingItem.setMaxPrice(0L);
                    }

                    return true;
                } else if (input.key() != 257 && input.key() != 335 && input.key() != 256) {
                    return true;
                } else {
                    this.editingItem = null;
                    this.editingPriceText = "";
                    return true;
                }
            } else if (this.headerSearchFocused) {
                if (input.key() == 256) {
                    if (!this.headerSearchQuery.isEmpty()) {
                        this.headerSearchQuery = "";
                        this.targetItemsScrollY = 0.0F;
                    } else {
                        this.headerSearchFocused = false;
                    }

                    return true;
                } else if (input.key() == 259) {
                    if (!this.headerSearchQuery.isEmpty()) {
                        this.headerSearchQuery =
                                this.headerSearchQuery.substring(
                                        0, this.headerSearchQuery.length() - 1);
                        this.targetItemsScrollY = 0.0F;
                    }

                    return true;
                } else if (input.key() != 257 && input.key() != 335) {
                    return true;
                } else {
                    this.headerSearchFocused = false;
                    return true;
                }
            } else if (this.searchFocused) {
                if (input.key() == 256) {
                    if (!this.searchQuery.isEmpty()) {
                        this.searchQuery = "";
                    } else {
                        this.searchFocused = false;
                    }

                    return true;
                } else if (input.key() == 259) {
                    if (!this.searchQuery.isEmpty()) {
                        this.searchQuery =
                                this.searchQuery.substring(0, this.searchQuery.length() - 1);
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
        } else {
            int key = input.key();
            if (key != 256 && key != 261 && key != 259) {
                AutoSell.bindKey.set(key);
            } else {
                AutoSell.bindKey.set(-1);
            }

            this.isBindingAutoSellKey = false;
            ClientSounds.getInstance().playModePickSound();
            return true;
        }
    }

    private void saveCurrentConfig(String name) {
        if (name != null && !name.trim().isEmpty()) {
            String tag = this.mode == TestScreen.ScreenMode.AUTO_SELL ? "[AutoSell]" : "[AutoBuy]";
            boolean ok =
                    this.mode == TestScreen.ScreenMode.AUTO_SELL
                            ? AutoSellConfigManager.saveConfig(name.trim())
                            : AutoBuyConfigManager.saveConfig(name.trim());
            if (ok) {
                this.activeConfigName = name.trim();
                ClientSounds.getInstance().playModePickSound();
                ChatUtil.addText("§a" + tag + " Конфиг §e" + name.trim() + " §aуспешно сохранен!");
            } else {
                ChatUtil.addText("§c" + tag + " Ошибка при сохранении конфига!");
            }
        }
    }

    private void loadConfigByName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            String tag = this.mode == TestScreen.ScreenMode.AUTO_SELL ? "[AutoSell]" : "[AutoBuy]";
            boolean ok =
                    this.mode == TestScreen.ScreenMode.AUTO_SELL
                            ? AutoSellConfigManager.loadConfig(name.trim())
                            : AutoBuyConfigManager.loadConfig(name.trim());
            if (ok) {
                this.activeConfigName = name.trim();
                ClientSounds.getInstance().playModePickSound();
                ChatUtil.addText("§a" + tag + " Конфиг §e" + name.trim() + " §aуспешно загружен!");
            } else {
                ChatUtil.addText("§c" + tag + " Ошибка при загрузке конфига!");
            }
        }
    }

    private void deleteConfigByName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            String tag = this.mode == TestScreen.ScreenMode.AUTO_SELL ? "[AutoSell]" : "[AutoBuy]";
            boolean ok =
                    this.mode == TestScreen.ScreenMode.AUTO_SELL
                            ? AutoSellConfigManager.deleteConfig(name.trim())
                            : AutoBuyConfigManager.deleteConfig(name.trim());
            if (ok) {
                if (name.trim().equalsIgnoreCase(this.activeConfigName)) {
                    this.activeConfigName = "";
                }

                ClientSounds.getInstance().playModePickSound();
                ChatUtil.addText("§c" + tag + " Конфиг §e" + name.trim() + " §cудален!");
            }
        }
    }

    private record ItemDrawEntry(ItemStack stack, float centerX, float centerY, float anim) {}

    private record ItemIconDraw(ItemStack stack, float screenX, float screenY, float size) {}

    public static enum ScreenMode {
        AUTO_BUY,
        AUTO_SELL;
    }

    public static class SearchResult {
        public final int itemIndex;
        public final AutoBuyItem item;
        public final String name;

        public SearchResult(int itemIndex, AutoBuyItem item) {
            this.itemIndex = itemIndex;
            this.item = item;
            this.name = item.getName();
        }
    }
}
