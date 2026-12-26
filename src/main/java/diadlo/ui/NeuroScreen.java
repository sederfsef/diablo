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
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import diadlo.Diadlo;
import diadlo.engine.neuro.NeuroModelManager;
import diadlo.engine.neuro.NeuroRecorder;
import diadlo.engine.neuro.NeuroTrainer;
import diadlo.module.impl.misc.ClickGui;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.RenderUtil;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;

import java.util.List;
import java.util.Locale;

@Environment(EnvType.CLIENT)
public class NeuroScreen extends Screen {
    public static final float WINDOW_WIDTH = 360.0F;
    public static final float WINDOW_HEIGHT = 250.0F;
    public static final float CORNER_RADIUS = 6.0F;
    public static final int WINDOW_COLOR = -15264235;
    public static final int OUTLINE_COLOR = 872415231;
    public static final float HEADER_LINE_Y_OFFSET = 30.0F;
    public static final int HEADER_LINE_COLOR = -14540512;
    private float windowX = -1.0F;
    private float windowY = -1.0F;
    private boolean isDragging = false;
    private float dragOffsetX = 0.0F;
    private float dragOffsetY = 0.0F;
    private int selectedTopTab = 0;
    private final float[] topTabAnimations = new float[] {1.0F, 0.0F, 0.0F};
    private float activeIndicatorOffset = -1.0F;
    private float activeContentTab = 0.0F;
    private float closeHoverAnim = 0.0F;
    private String recordNameText = "";
    private boolean recordNameFocused = false;
    private float recordNameAnim = 0.0F;
    private float recordSaveBtnHoverAnim = 0.0F;
    private boolean isRecording = false;
    private float recordBtnHoverAnim = 0.0F;
    private float recordBtnPressAnim = 0.0F;
    private String trainRecordText = "";
    private boolean trainRecordFocused = false;
    private float trainRecordAnim = 0.0F;
    private float trainRecordBtnHoverAnim = 0.0F;
    private String trainModelText = "";
    private boolean trainModelFocused = false;
    private float trainModelAnim = 0.0F;
    private String trainEpochsText = "";
    private boolean trainEpochsFocused = false;
    private float trainEpochsAnim = 0.0F;
    private boolean isTraining = false;
    private float trainBtnHoverAnim = 0.0F;
    private float trainBtnPressAnim = 0.0F;
    private String selectedModelName = "";
    private float useModelBtnHoverAnim = 0.0F;
    private float useModelBtnPressAnim = 0.0F;
    private float modelsScrollY = 0.0F;
    private float modelsScrollTargetY = 0.0F;
    private float maxModelsScroll = 0.0F;
    private final float[] modelHoverAnims = new float[128];
    private long lastFrameTime = 0L;

    public NeuroScreen() {
        super(Text.literal("Neuro"));
    }

    protected void init() {
        super.init();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getWindow() != null) {
            float sw = mc.getWindow().getScaledWidth();
            float sh = mc.getWindow().getScaledHeight();
            this.windowX = (sw - 360.0F) / 2.0F;
            this.windowY = (sh - 250.0F) / 2.0F;
        }

        NeuroModelManager.getModelsDirectory();
        if (this.selectedModelName.isEmpty()) {
            this.selectedModelName = NeuroModelManager.getActiveModel();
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
                } catch (Exception var22) {
                    System.err.println(
                            "[Diadlo client] NeuroScreen vector render error: " + var22.getMessage());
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

        super.render(context, mouseX, mouseY, deltaTicks);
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
            float mx = (float) (mc.mouse.getX() / guiScale);
            float my = (float) (mc.mouse.getY() / guiScale);
            FontObject font =
                    FontRegistry.DELTA_SF_REGULAR != null
                            ? FontRegistry.DELTA_SF_REGULAR
                            : FontRegistry.SF_MEDIUM;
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
            r.text(titleFont, titleTextX, titleTextY, titleFontSize, "Neuro", -1);
            float closeW = 16.0F;
            float closeH = 16.0F;
            float closeX = x + w - 12.0F - closeW;
            float closeY = y + (30.0F - closeH) / 2.0F;
            boolean closeHovered =
                    mx >= closeX && mx <= closeX + closeW && my >= closeY && my <= closeY + closeH;
            this.closeHoverAnim =
                    this.closeHoverAnim
                            + ((closeHovered ? 1.0F : 0.0F) - this.closeHoverAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            if (this.closeHoverAnim > 0.01F) {
                int closeBg = ColorUtil.getColor(255, 64, 64, (int) (40.0F * this.closeHoverAnim));
                r.drawSquircle(
                        closeX, closeY, closeW, closeH, 0.0F, BorderRadius.all(3.5F), closeBg);
            }

            int closeTextColor =
                    ColorUtil.getOverallColorFrom(-8618621, -43691, this.closeHoverAnim);
            FontObject closeFont =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            float closeTextW = r.measureText(closeFont, "✕", 11.0F).width;
            r.text(
                    closeFont,
                    closeX + (closeW - closeTextW) / 2.0F,
                    closeY + closeH / 2.0F + 2.5F,
                    11.0F,
                    "✕",
                    closeTextColor);
            r.rect(x, y + 30.0F, w, 0.6F, 0.0F, -14540512);
            float tabLineY = y + 30.0F;
            float tabY = tabLineY + 6.0F;
            headerIconSize = 19.0F;
            headerIconX = 108.0F;
            headerIconY = 5.0F;
            float[] tabXs = new float[] {x + 12.0F, x + 126.0F, x + 240.0F};
            FontObject[] tabFonts =
                    new FontObject[] {
                        FontRegistry.AUTOBUY, FontRegistry.AUTOBUY, FontRegistry.ABUY
                    };
            String[] tabLabels = new String[] {"Запись", "Обучение", "Модели"};
            String[] tabIcons = new String[] {"B", "C", "D"};
            titleTextY = 12.0F;

            for (int i = 0; i < 3; i++) {
                closeH = tabXs[i];
                boolean hovered =
                        mx >= closeH
                                && mx <= closeH + headerIconX
                                && my >= tabY
                                && my <= tabY + headerIconSize;
                closeY = this.selectedTopTab == i ? 1.0F : (hovered ? 0.65F : 0.0F);
                this.topTabAnimations[i] =
                        this.topTabAnimations[i]
                                + (closeY - this.topTabAnimations[i])
                                        * Math.min(deltaSec * 14.0F, 1.0F);
                float anim = this.topTabAnimations[i];
                if (anim > 0.01F) {
                    closeTextColor = ColorUtil.getColor(29, 28, 27, (int) (255.0F * anim));
                    r.drawSquircle(
                            closeH,
                            tabY,
                            headerIconX,
                            headerIconSize,
                            0.0F,
                            BorderRadius.all(headerIconY),
                            closeTextColor);
                    int outlineColor = ColorUtil.getColor(40, 39, 38, (int) (255.0F * anim));
                    r.drawOutlineRectangle(
                            closeH,
                            tabY,
                            headerIconX,
                            headerIconSize,
                            headerIconY,
                            0.6F,
                            outlineColor);
                }

                closeTextColor = -8618621;
                int activeTextColor = -1;
                int curTextColor =
                        ColorUtil.getOverallColorFrom(closeTextColor, activeTextColor, anim);
                FontObject iconFont = tabFonts[i];
                String iconStr = tabIcons[i];
                String label = tabLabels[i];
                float iconSize = 14.0F;
                float iconW = r.measureText(iconFont, iconStr, iconSize).width;
                float textW = r.measureText(font, label, titleTextY).width;
                float iconGap = 3.5F;
                float totalContentW = iconW + iconGap + textW;
                float startX = closeH + (headerIconX - totalContentW) / 2.0F;
                float iconY = tabY + headerIconSize / 2.0F + 3.6F;
                int curIconColor =
                        ColorUtil.getOverallColorFrom(
                                ColorUtil.reAlphaInt(hudIconColor, 190), hudIconColor, anim);
                r.text(iconFont, startX, iconY, iconSize, iconStr, curIconColor);
                float textX = startX + iconW + iconGap;
                float textY = tabY + headerIconSize / 2.0F + 2.8F;
                r.text(font, textX, textY, titleTextY, label, curTextColor);
            }

            closeW = tabY + headerIconSize + 6.0F;
            closeH = 12.0F;
            r.rect(x + closeH, closeW, w - closeH * 2.0F, 0.6F, 0.0F, -14540512);
            closeX = tabXs[this.selectedTopTab] - x;
            if (this.activeIndicatorOffset < 0.0F) {
                this.activeIndicatorOffset = closeX;
            } else {
                this.activeIndicatorOffset =
                        this.activeIndicatorOffset
                                + (closeX - this.activeIndicatorOffset)
                                        * Math.min(deltaSec * 14.0F, 1.0F);
            }

            closeY = x + this.activeIndicatorOffset;
            r.rect(closeY, closeW - 0.1F, headerIconX, 0.8F, 0.0F, hudIconColor);
            if (this.activeContentTab < 0.0F) {
                this.activeContentTab = this.selectedTopTab;
            } else {
                this.activeContentTab =
                        this.activeContentTab
                                + (this.selectedTopTab - this.activeContentTab)
                                        * Math.min(deltaSec * 14.0F, 1.0F);
            }

            float contentStartX = x + 12.0F;
            float contentEndX = x + w - 12.0F;
            float contentW = contentEndX - contentStartX;
            closeTextW = closeW + 2.0F;
            float footerLineY = y + 250.0F - 30.0F;
            float contentClipH = footerLineY - closeTextW - 1.0F;
            r.pushClipRect(contentStartX, closeTextW, contentW, contentClipH);

            for (int t = 0; t < 3; t++) {
                float diff = t - this.activeContentTab;
                if (!(Math.abs(diff) > 1.2F)) {
                    float shiftX = diff * (contentW + 24.0F);
                    float alpha = MathHelper.clamp(1.0F - Math.abs(diff) * 1.0F, 0.0F, 1.0F);
                    if (!(alpha <= 0.01F)) {
                        r.pushAlpha(alpha);
                        r.pushTranslation(shiftX, 0.0F);
                        this.renderTabContent(
                                r,
                                t,
                                contentStartX,
                                contentEndX,
                                closeW,
                                closeTextW,
                                contentClipH,
                                mx - shiftX,
                                my,
                                deltaSec,
                                hudIconColor,
                                font);
                        r.popTransform();
                        r.popAlpha();
                    }
                }
            }

            r.popClipRect();
            r.rect(contentStartX, footerLineY, contentW, 0.6F, 0.0F, -14540512);
            float statusY = footerLineY + 13.0F;
            float statusSize = 11.5F;
            FontObject statusFont =
                    FontRegistry.DELTA_SF_REGULAR != null ? FontRegistry.DELTA_SF_REGULAR : font;
            String activeModel = NeuroModelManager.getActiveModel();
            String statusText =
                    activeModel != null && !activeModel.isEmpty()
                            ? "Модель: " + activeModel
                            : "Модель не выбрана";
            r.text(
                    statusFont,
                    contentStartX + 4.0F,
                    statusY,
                    statusSize,
                    statusText,
                    activeModel != null && !activeModel.isEmpty() ? hudIconColor : -4934470);
            float escSize = 11.0F;
            FontObject escFont =
                    FontRegistry.DELTA_SF_REGULAR != null ? FontRegistry.DELTA_SF_REGULAR : font;
            float escW = r.measureText(escFont, "Esc", escSize).width;
            r.text(escFont, contentEndX - 4.0F - escW, statusY, escSize, "Esc", -8355707);
            r.popScale();
        }
    }

    private void renderTabContent(
            Renderer2D r,
            int tabIndex,
            float startX,
            float endX,
            float secondLineY,
            float clipY,
            float clipH,
            float mx,
            float my,
            float deltaSec,
            int hudIconColor,
            FontObject font) {
        if (tabIndex == 0) {
            float labelX = startX + 4.0F;
            float labelY = secondLineY + 12.0F;
            FontObject labelFont =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            r.text(labelFont, labelX, labelY, 11.5F, "Имя записи", -5921365);
            float fieldX = startX + 4.0F;
            float fieldY = labelY + 6.0F;
            float btnSize = 20.0F;
            float btnGap = 4.0F;
            float btnX = endX - 4.0F - btnSize;
            float fieldW = btnX - btnGap - fieldX;
            float fieldH = 20.0F;
            float rounding = 4.5F;
            boolean hovered =
                    mx >= fieldX
                            && mx <= fieldX + fieldW
                            && my >= fieldY
                            && my <= fieldY + fieldH
                            && my >= clipY
                            && my <= clipY + clipH;
            float targetAnim = this.recordNameFocused ? 1.0F : (hovered ? 0.35F : 0.0F);
            this.recordNameAnim =
                    this.recordNameAnim
                            + (targetAnim - this.recordNameAnim) * Math.min(deltaSec * 14.0F, 1.0F);
            int baseBg = -14869477;
            int hoverBg = -14540512;
            int currentBg = ColorUtil.getOverallColorFrom(baseBg, hoverBg, this.recordNameAnim);
            int baseOutline = -14145754;
            int activeOutline = ColorUtil.applyOpacity(hudIconColor, 0.7F);
            int currentOutline =
                    ColorUtil.getOverallColorFrom(baseOutline, activeOutline, this.recordNameAnim);
            float outlineThickness = 0.6F + 0.2F * this.recordNameAnim;
            r.drawSquircle(
                    fieldX, fieldY, fieldW, fieldH, 0.0F, BorderRadius.all(rounding), currentBg);
            r.drawOutlineRectangle(
                    fieldX, fieldY, fieldW, fieldH, rounding, outlineThickness, currentOutline);
            float textX = fieldX + 8.0F;
            float textY = fieldY + fieldH / 2.0F + 2.5F;
            float fontSize = 12.0F;
            if (this.recordNameText.isEmpty()) {
                if (this.recordNameFocused) {
                    if (System.currentTimeMillis() / 500L % 2L == 0L) {
                        r.text(font, textX, textY - 1.0F, fontSize, "|", hudIconColor);
                    }

                    r.text(font, textX + 6.0F, textY, fontSize, "Введи название записи", -10461084);
                } else {
                    int placeholderColor =
                            ColorUtil.getOverallColorFrom(-8618621, -6381916, this.recordNameAnim);
                    r.text(font, textX, textY, fontSize, "Введи название записи", placeholderColor);
                }
            } else {
                r.text(font, textX, textY, fontSize, this.recordNameText, -1);
                if (this.recordNameFocused && System.currentTimeMillis() / 500L % 2L == 0L) {
                    float tw = r.measureText(font, this.recordNameText, fontSize).width;
                    r.text(font, textX + tw + 1.5F, textY - 1.0F, fontSize, "|", hudIconColor);
                }
            }

            boolean btnHovered =
                    mx >= btnX
                            && mx <= btnX + btnSize
                            && my >= fieldY
                            && my <= fieldY + btnSize
                            && my >= clipY
                            && my <= clipY + clipH;
            this.recordSaveBtnHoverAnim =
                    this.recordSaveBtnHoverAnim
                            + ((btnHovered ? 1.0F : 0.0F) - this.recordSaveBtnHoverAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            int btnBaseBg = -14869477;
            int btnHoverBg = ColorUtil.applyOpacity(hudIconColor, 0.2F);
            int btnBg =
                    ColorUtil.getOverallColorFrom(
                            btnBaseBg, btnHoverBg, this.recordSaveBtnHoverAnim);
            int btnBaseOutline = -14145754;
            int btnHoverOutline = ColorUtil.applyOpacity(hudIconColor, 0.65F);
            int btnOutline =
                    ColorUtil.getOverallColorFrom(
                            btnBaseOutline, btnHoverOutline, this.recordSaveBtnHoverAnim);
            r.drawSquircle(btnX, fieldY, btnSize, btnSize, 0.0F, BorderRadius.all(rounding), btnBg);
            r.drawOutlineRectangle(btnX, fieldY, btnSize, btnSize, rounding, 0.6F, btnOutline);
            FontObject saveIconFont = FontRegistry.AUTOBUY != null ? FontRegistry.AUTOBUY : font;
            float btnIconSize = 14.0F;
            float btnIconW = r.measureText(saveIconFont, "A", btnIconSize).width;
            float btnIconX = btnX + (btnSize - btnIconW) / 2.0F;
            float btnIconY = fieldY + btnSize / 2.0F + 3.6F;
            int btnIconColor =
                    ColorUtil.getOverallColorFrom(
                            ColorUtil.reAlphaInt(hudIconColor, 190),
                            hudIconColor,
                            this.recordSaveBtnHoverAnim);
            r.text(saveIconFont, btnIconX, btnIconY, btnIconSize, "A", btnIconColor);
            float infoX = startX + 4.0F;
            float info1Y = fieldY + fieldH + 22.0F;
            float info1Size = 13.0F;
            FontObject info1Font =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            r.text(
                    info1Font,
                    infoX,
                    info1Y,
                    info1Size,
                    "Запиши свои движения мышью для обучения.",
                    -4934470);
            float info2Y = info1Y + 14.0F;
            float info2Size = 10.5F;
            FontObject info2Font =
                    FontRegistry.DELTA_SF_REGULAR != null ? FontRegistry.DELTA_SF_REGULAR : font;
            boolean recActive = NeuroRecorder.isRecording();
            int curSamples = NeuroRecorder.getSampleCount();
            String recStatus =
                    recActive
                            ? "Запись активна • Семплов: " + curSamples
                            : "Ожидание • В буфере: " + curSamples + " семплов";
            int recStatusCol = recActive ? -11141291 : -8750464;
            r.text(info2Font, infoX, info2Y, info2Size, recStatus, recStatusCol);
            float sepLineY = info2Y + 11.0F;
            r.rect(startX, sepLineY, endX - startX, 0.6F, 0.0F, -14540512);
            float manualY = sepLineY + 14.0F;
            float manualSize = 13.5F;
            FontObject manualFont =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            r.text(manualFont, startX + 4.0F, manualY, manualSize, "Ручная запись", -1184275);
            FontObject ticksFont =
                    FontRegistry.DELTA_SF_REGULAR != null ? FontRegistry.DELTA_SF_REGULAR : font;
            float ticksSize = 12.0F;
            float ticksW = r.measureText(ticksFont, "от 200 тиков", ticksSize).width;
            r.text(ticksFont, endX - 4.0F - ticksW, manualY, ticksSize, "от 200 тиков", -8355707);
            float hintY = manualY + 13.0F;
            float hintSize = 10.0F;
            FontObject hintFont =
                    FontRegistry.DELTA_SF_REGULAR != null ? FontRegistry.DELTA_SF_REGULAR : font;
            r.text(
                    hintFont,
                    startX + 4.0F,
                    hintY,
                    hintSize,
                    "После старта меню закроется. Наводись на цель.",
                    -8750464);
            float actionBtnX = startX + 4.0F;
            float actionBtnY = hintY + 8.0F;
            float actionBtnW = endX - startX - 8.0F;
            float actionBtnH = 20.0F;
            boolean actionBtnHovered =
                    mx >= actionBtnX
                            && mx <= actionBtnX + actionBtnW
                            && my >= actionBtnY
                            && my <= actionBtnY + actionBtnH
                            && my >= clipY
                            && my <= clipY + clipH;
            MinecraftClient mc = MinecraftClient.getInstance();
            long handle = mc != null && mc.getWindow() != null ? mc.getWindow().getHandle() : 0L;
            boolean pressed =
                    actionBtnHovered && handle != 0L && GLFW.glfwGetMouseButton(handle, 0) == 1;
            this.recordBtnHoverAnim =
                    this.recordBtnHoverAnim
                            + ((actionBtnHovered ? 1.0F : 0.0F) - this.recordBtnHoverAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            this.recordBtnPressAnim =
                    this.recordBtnPressAnim
                            + ((pressed ? 1.0F : 0.0F) - this.recordBtnPressAnim)
                                    * Math.min(deltaSec * 18.0F, 1.0F);
            int actBaseBg = recActive ? ColorUtil.applyOpacity(hudIconColor, 0.22F) : -14869477;
            int actHoverBg = ColorUtil.applyOpacity(hudIconColor, recActive ? 0.35F : 0.2F);
            int actCurrentBg =
                    ColorUtil.getOverallColorFrom(actBaseBg, actHoverBg, this.recordBtnHoverAnim);
            int actBaseOutline =
                    recActive ? ColorUtil.applyOpacity(hudIconColor, 0.65F) : -14145754;
            int actHoverOutline = ColorUtil.applyOpacity(hudIconColor, 0.75F);
            int actCurrentOutline =
                    ColorUtil.getOverallColorFrom(
                            actBaseOutline, actHoverOutline, this.recordBtnHoverAnim);
            float actRounding = 4.5F;
            r.drawSquircle(
                    actionBtnX,
                    actionBtnY,
                    actionBtnW,
                    actionBtnH,
                    0.0F,
                    BorderRadius.all(actRounding),
                    actCurrentBg);
            r.drawOutlineRectangle(
                    actionBtnX,
                    actionBtnY,
                    actionBtnW,
                    actionBtnH,
                    actRounding,
                    0.6F,
                    actCurrentOutline);
            String recordBtnText = recActive ? "Остановить запись" : "Начать запись";
            int actTxtCol =
                    ColorUtil.getOverallColorFrom(
                            recActive ? -1 : -6710887, -1, this.recordBtnHoverAnim);
            FontObject btnFont =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            r.textCenter(
                    btnFont,
                    actionBtnX + actionBtnW / 2.0F,
                    actionBtnY + actionBtnH / 2.0F + 2.5F,
                    12.0F,
                    recordBtnText,
                    actTxtCol);
        } else if (tabIndex == 1) {
            float labelX = startX + 4.0F;
            float labelY = secondLineY + 12.0F;
            FontObject labelFont =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            r.text(labelFont, labelX, labelY, 11.5F, "Запись для обучения", -5921365);
            float fieldX = startX + 4.0F;
            float fieldY = labelY + 6.0F;
            float btnSize = 20.0F;
            float btnGap = 4.0F;
            float btnX = endX - 4.0F - btnSize;
            float fieldW = btnX - btnGap - fieldX;
            float fieldH = 20.0F;
            float rounding = 4.5F;
            boolean hovered =
                    mx >= fieldX
                            && mx <= fieldX + fieldW
                            && my >= fieldY
                            && my <= fieldY + fieldH
                            && my >= clipY
                            && my <= clipY + clipH;
            float targetAnim = this.trainRecordFocused ? 1.0F : (hovered ? 0.35F : 0.0F);
            this.trainRecordAnim =
                    this.trainRecordAnim
                            + (targetAnim - this.trainRecordAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            int baseBg = -14869477;
            int hoverBg = -14540512;
            int currentBg = ColorUtil.getOverallColorFrom(baseBg, hoverBg, this.trainRecordAnim);
            int baseOutline = -14145754;
            int activeOutline = ColorUtil.applyOpacity(hudIconColor, 0.7F);
            int currentOutline =
                    ColorUtil.getOverallColorFrom(baseOutline, activeOutline, this.trainRecordAnim);
            float outlineThickness = 0.6F + 0.2F * this.trainRecordAnim;
            r.drawSquircle(
                    fieldX, fieldY, fieldW, fieldH, 0.0F, BorderRadius.all(rounding), currentBg);
            r.drawOutlineRectangle(
                    fieldX, fieldY, fieldW, fieldH, rounding, outlineThickness, currentOutline);
            float textX = fieldX + 8.0F;
            float textY = fieldY + fieldH / 2.0F + 2.5F;
            float fontSize = 12.0F;
            if (this.trainRecordText.isEmpty()) {
                if (this.trainRecordFocused) {
                    if (System.currentTimeMillis() / 500L % 2L == 0L) {
                        r.text(font, textX, textY - 1.0F, fontSize, "|", hudIconColor);
                    }

                    r.text(
                            font,
                            textX + 6.0F,
                            textY,
                            fontSize,
                            "Введи имя файла записи",
                            -10461084);
                } else {
                    int placeholderColor =
                            ColorUtil.getOverallColorFrom(-8618621, -6381916, this.trainRecordAnim);
                    r.text(
                            font,
                            textX,
                            textY,
                            fontSize,
                            "Введи имя файла записи",
                            placeholderColor);
                }
            } else {
                r.text(font, textX, textY, fontSize, this.trainRecordText, -1);
                if (this.trainRecordFocused && System.currentTimeMillis() / 500L % 2L == 0L) {
                    float tw = r.measureText(font, this.trainRecordText, fontSize).width;
                    r.text(font, textX + tw + 1.5F, textY - 1.0F, fontSize, "|", hudIconColor);
                }
            }

            boolean btnHovered =
                    mx >= btnX
                            && mx <= btnX + btnSize
                            && my >= fieldY
                            && my <= fieldY + btnSize
                            && my >= clipY
                            && my <= clipY + clipH;
            this.trainRecordBtnHoverAnim =
                    this.trainRecordBtnHoverAnim
                            + ((btnHovered ? 1.0F : 0.0F) - this.trainRecordBtnHoverAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            int btnBaseBg = -14869477;
            int btnHoverBg = ColorUtil.applyOpacity(hudIconColor, 0.2F);
            int btnBg =
                    ColorUtil.getOverallColorFrom(
                            btnBaseBg, btnHoverBg, this.trainRecordBtnHoverAnim);
            int btnBaseOutline = -14145754;
            int btnHoverOutline = ColorUtil.applyOpacity(hudIconColor, 0.65F);
            int btnOutline =
                    ColorUtil.getOverallColorFrom(
                            btnBaseOutline, btnHoverOutline, this.trainRecordBtnHoverAnim);
            r.drawSquircle(btnX, fieldY, btnSize, btnSize, 0.0F, BorderRadius.all(rounding), btnBg);
            r.drawOutlineRectangle(btnX, fieldY, btnSize, btnSize, rounding, 0.6F, btnOutline);
            FontObject btnIconFont = FontRegistry.AUTOBUY != null ? FontRegistry.AUTOBUY : font;
            float btnIconSize = 14.0F;
            float btnIconW = r.measureText(btnIconFont, "A", btnIconSize).width;
            float btnIconX = btnX + (btnSize - btnIconW) / 2.0F;
            float btnIconY = fieldY + btnSize / 2.0F + 3.6F;
            int btnIconColor =
                    ColorUtil.getOverallColorFrom(
                            ColorUtil.reAlphaInt(hudIconColor, 190),
                            hudIconColor,
                            this.trainRecordBtnHoverAnim);
            r.text(btnIconFont, btnIconX, btnIconY, btnIconSize, "A", btnIconColor);
            float modelLabelY = fieldY + fieldH + 14.0F;
            r.text(labelFont, labelX, modelLabelY, 11.5F, "Имя модели", -5921365);
            float epochFieldW = 88.0F;
            float epochGap = 6.0F;
            float epochFieldX = endX - 4.0F - epochFieldW;
            float epochFieldY = modelLabelY + 6.0F;
            float epochFieldH = 20.0F;
            float modelFieldX = startX + 4.0F;
            float modelFieldY = modelLabelY + 6.0F;
            float modelFieldW = epochFieldX - epochGap - modelFieldX;
            float modelFieldH = 20.0F;
            r.text(labelFont, epochFieldX, modelLabelY, 11.5F, "Эпохи", -5921365);
            FontObject rangeFont =
                    FontRegistry.DELTA_SF_REGULAR != null ? FontRegistry.DELTA_SF_REGULAR : font;
            float rangeSize = 10.0F;
            float rangeW = r.measureText(rangeFont, "10-2000", rangeSize).width;
            r.text(rangeFont, endX - 4.0F - rangeW, modelLabelY, rangeSize, "10-2000", -8355707);
            boolean modelHovered =
                    mx >= modelFieldX
                            && mx <= modelFieldX + modelFieldW
                            && my >= modelFieldY
                            && my <= modelFieldY + modelFieldH
                            && my >= clipY
                            && my <= clipY + clipH;
            float targetModelAnim = this.trainModelFocused ? 1.0F : (modelHovered ? 0.35F : 0.0F);
            this.trainModelAnim =
                    this.trainModelAnim
                            + (targetModelAnim - this.trainModelAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            int modelBg = ColorUtil.getOverallColorFrom(baseBg, hoverBg, this.trainModelAnim);
            int modelOutline =
                    ColorUtil.getOverallColorFrom(baseOutline, activeOutline, this.trainModelAnim);
            float modelOutlineThickness = 0.6F + 0.2F * this.trainModelAnim;
            r.drawSquircle(
                    modelFieldX,
                    modelFieldY,
                    modelFieldW,
                    modelFieldH,
                    0.0F,
                    BorderRadius.all(rounding),
                    modelBg);
            r.drawOutlineRectangle(
                    modelFieldX,
                    modelFieldY,
                    modelFieldW,
                    modelFieldH,
                    rounding,
                    modelOutlineThickness,
                    modelOutline);
            float modelTextX = modelFieldX + 8.0F;
            float modelTextY = modelFieldY + modelFieldH / 2.0F + 2.5F;
            if (this.trainModelText.isEmpty()) {
                if (this.trainModelFocused) {
                    if (System.currentTimeMillis() / 500L % 2L == 0L) {
                        r.text(font, modelTextX, modelTextY - 1.0F, fontSize, "|", hudIconColor);
                    }

                    r.text(
                            font,
                            modelTextX + 6.0F,
                            modelTextY,
                            fontSize,
                            "Введи имя модели",
                            -10461084);
                } else {
                    int placeholderColor =
                            ColorUtil.getOverallColorFrom(-8618621, -6381916, this.trainModelAnim);
                    r.text(
                            font,
                            modelTextX,
                            modelTextY,
                            fontSize,
                            "Введи имя модели",
                            placeholderColor);
                }
            } else {
                r.text(font, modelTextX, modelTextY, fontSize, this.trainModelText, -1);
                if (this.trainModelFocused && System.currentTimeMillis() / 500L % 2L == 0L) {
                    float tw = r.measureText(font, this.trainModelText, fontSize).width;
                    r.text(
                            font,
                            modelTextX + tw + 1.5F,
                            modelTextY - 1.0F,
                            fontSize,
                            "|",
                            hudIconColor);
                }
            }

            boolean epochHovered =
                    mx >= epochFieldX
                            && mx <= epochFieldX + epochFieldW
                            && my >= epochFieldY
                            && my <= epochFieldY + epochFieldH
                            && my >= clipY
                            && my <= clipY + clipH;
            float targetEpochAnim = this.trainEpochsFocused ? 1.0F : (epochHovered ? 0.35F : 0.0F);
            this.trainEpochsAnim =
                    this.trainEpochsAnim
                            + (targetEpochAnim - this.trainEpochsAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            int epochBg = ColorUtil.getOverallColorFrom(baseBg, hoverBg, this.trainEpochsAnim);
            int epochOutline =
                    ColorUtil.getOverallColorFrom(baseOutline, activeOutline, this.trainEpochsAnim);
            float epochOutlineThickness = 0.6F + 0.2F * this.trainEpochsAnim;
            r.drawSquircle(
                    epochFieldX,
                    epochFieldY,
                    epochFieldW,
                    epochFieldH,
                    0.0F,
                    BorderRadius.all(rounding),
                    epochBg);
            r.drawOutlineRectangle(
                    epochFieldX,
                    epochFieldY,
                    epochFieldW,
                    epochFieldH,
                    rounding,
                    epochOutlineThickness,
                    epochOutline);
            float epochTextX = epochFieldX + 8.0F;
            float epochTextY = epochFieldY + epochFieldH / 2.0F + 2.5F;
            if (this.trainEpochsText.isEmpty()) {
                if (this.trainEpochsFocused) {
                    if (System.currentTimeMillis() / 500L % 2L == 0L) {
                        r.text(font, epochTextX, epochTextY - 1.0F, fontSize, "|", hudIconColor);
                    }

                    r.text(font, epochTextX + 6.0F, epochTextY, fontSize, "100", -10461084);
                } else {
                    int placeholderColor =
                            ColorUtil.getOverallColorFrom(-8618621, -6381916, this.trainEpochsAnim);
                    r.text(font, epochTextX, epochTextY, fontSize, "100", placeholderColor);
                }
            } else {
                r.text(font, epochTextX, epochTextY, fontSize, this.trainEpochsText, -1);
                if (this.trainEpochsFocused && System.currentTimeMillis() / 500L % 2L == 0L) {
                    float tw = r.measureText(font, this.trainEpochsText, fontSize).width;
                    r.text(
                            font,
                            epochTextX + tw + 1.5F,
                            epochTextY - 1.0F,
                            fontSize,
                            "|",
                            hudIconColor);
                }
            }

            boolean trainActive = NeuroTrainer.isTraining();
            float infoX = startX + 4.0F;
            float trainInfo1Y = modelFieldY + modelFieldH + 13.0F;
            float trainInfo1Size = 12.0F;
            FontObject trainInfo1Font =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            FontObject trainInfo2Font =
                    FontRegistry.DELTA_SF_REGULAR != null ? FontRegistry.DELTA_SF_REGULAR : font;
            if (trainActive) {
                float pbW = endX - startX - 8.0F;
                float pbH = 15.0F;
                float prog = MathHelper.clamp(NeuroTrainer.getProgress(), 0.0F, 1.0F);
                r.drawSquircle(
                        infoX, trainInfo1Y, pbW, pbH, 0.0F, BorderRadius.all(3.5F), -14869477);
                r.drawOutlineRectangle(infoX, trainInfo1Y, pbW, pbH, 3.5F, 0.6F, -14145754);
                r.drawSquircle(
                        infoX,
                        trainInfo1Y,
                        Math.max(6.0F, pbW * prog),
                        pbH,
                        0.0F,
                        BorderRadius.all(3.5F),
                        ColorUtil.applyOpacity(hudIconColor, 0.75F));
                String status = NeuroTrainer.getStatusMessage();
                r.textCenter(
                        trainInfo2Font,
                        infoX + pbW / 2.0F,
                        trainInfo1Y + pbH / 2.0F + 2.5F,
                        9.5F,
                        status,
                        -1);
                float trainInfo2Y = trainInfo1Y + 16.0F;
                r.text(
                        trainInfo2Font,
                        infoX,
                        trainInfo2Y + 4.5F,
                        9.5F,
                        "Прогресс: "
                                + (int) (prog * 100.0F)
                                + "% • Loss: "
                                + String.format(Locale.US, "%.4f", NeuroTrainer.getCurrentLoss()),
                        -6381916);
            } else {
                r.text(
                        trainInfo1Font,
                        infoX,
                        trainInfo1Y,
                        trainInfo1Size,
                        "Модель сохранится после завершения обучения.",
                        -4934470);
                float trainInfo2Y = trainInfo1Y + 13.0F;
                float trainInfo2Size = 10.5F;
                r.text(
                        trainInfo2Font,
                        infoX,
                        trainInfo2Y,
                        trainInfo2Size,
                        "Существующий файл с этим именем будет заменён.",
                        -8750464);
            }

            float trainBtnX = startX + 4.0F;
            float trainBtnY = trainInfo1Y + 29.0F;
            float trainBtnW = endX - startX - 8.0F;
            float trainBtnH = 20.0F;
            boolean trainBtnHovered =
                    mx >= trainBtnX
                            && mx <= trainBtnX + trainBtnW
                            && my >= trainBtnY
                            && my <= trainBtnY + trainBtnH
                            && my >= clipY
                            && my <= clipY + clipH;
            MinecraftClient mc = MinecraftClient.getInstance();
            long handle = mc != null && mc.getWindow() != null ? mc.getWindow().getHandle() : 0L;
            boolean trainPressed =
                    trainBtnHovered && handle != 0L && GLFW.glfwGetMouseButton(handle, 0) == 1;
            this.trainBtnHoverAnim =
                    this.trainBtnHoverAnim
                            + ((trainBtnHovered ? 1.0F : 0.0F) - this.trainBtnHoverAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            this.trainBtnPressAnim =
                    this.trainBtnPressAnim
                            + ((trainPressed ? 1.0F : 0.0F) - this.trainBtnPressAnim)
                                    * Math.min(deltaSec * 18.0F, 1.0F);
            int tBaseBg = trainActive ? ColorUtil.applyOpacity(hudIconColor, 0.22F) : -14869477;
            int tHoverBg = ColorUtil.applyOpacity(hudIconColor, trainActive ? 0.35F : 0.2F);
            int tCurrentBg =
                    ColorUtil.getOverallColorFrom(tBaseBg, tHoverBg, this.trainBtnHoverAnim);
            int tBaseOutline =
                    trainActive ? ColorUtil.applyOpacity(hudIconColor, 0.65F) : -14145754;
            int tHoverOutline = ColorUtil.applyOpacity(hudIconColor, 0.75F);
            int tCurrentOutline =
                    ColorUtil.getOverallColorFrom(
                            tBaseOutline, tHoverOutline, this.trainBtnHoverAnim);
            float actRounding = 4.5F;
            r.drawSquircle(
                    trainBtnX,
                    trainBtnY,
                    trainBtnW,
                    trainBtnH,
                    0.0F,
                    BorderRadius.all(actRounding),
                    tCurrentBg);
            r.drawOutlineRectangle(
                    trainBtnX, trainBtnY, trainBtnW, trainBtnH, actRounding, 0.6F, tCurrentOutline);
            String trainBtnText = trainActive ? "Остановить обучение" : "Обучить модель";
            int trainTxtCol =
                    ColorUtil.getOverallColorFrom(
                            trainActive ? -1 : -6710887, -1, this.trainBtnHoverAnim);
            FontObject btnFont =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            r.textCenter(
                    btnFont,
                    trainBtnX + trainBtnW / 2.0F,
                    trainBtnY + trainBtnH / 2.0F + 2.5F,
                    12.0F,
                    trainBtnText,
                    trainTxtCol);
        } else if (tabIndex == 2) {
            float labelXx = startX + 4.0F;
            float labelYx = secondLineY + 12.0F;
            FontObject labelFontx =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            r.text(labelFontx, labelXx, labelYx, 11.5F, "Сохранённые модели", -5921365);
            float gridStartY = labelYx + 12.0F;
            float useBtnH = 20.0F;
            float useBtnY = clipY + clipH - useBtnH - 4.0F;
            float useBtnX = startX + 4.0F;
            float useBtnW = endX - startX - 8.0F;
            float gridClipH = Math.max(10.0F, useBtnY - 6.0F - gridStartY);
            List<String> models = NeuroModelManager.getSavedModels();
            if (models.isEmpty()) {
                float centerX = (startX + endX) / 2.0F;
                float emptyCenterY = gridStartY + gridClipH / 2.0F - 8.0F;
                FontObject emptyTitleFont =
                        FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
                r.textCenter(
                        emptyTitleFont, centerX, emptyCenterY, 13.0F, "Моделей пока нет", -1184275);
                float emptySubY = emptyCenterY + 14.0F;
                FontObject emptySubFont =
                        FontRegistry.DELTA_SF_REGULAR != null
                                ? FontRegistry.DELTA_SF_REGULAR
                                : font;
                r.textCenter(
                        emptySubFont,
                        centerX,
                        emptySubY,
                        10.5F,
                        "Создай модель в категории Обучение.",
                        -8750464);
            } else {
                float tabH = 19.0F;
                float rowGap = 5.0F;
                float tabRounding = 5.0F;
                float cfgStartX = startX + 4.0F;
                float cfgEndX = endX - 4.0F;
                float availableW = cfgEndX - cfgStartX;
                float itemBtnW = 104.0F;
                float[] itemColXs =
                        new float[] {
                            cfgStartX,
                            cfgStartX + (availableW - itemBtnW) / 2.0F,
                            cfgEndX - itemBtnW
                        };
                int totalRows = (models.size() + 2) / 3;
                float totalGridH = totalRows * (tabH + rowGap) + 6.0F;
                this.maxModelsScroll = Math.max(0.0F, totalGridH - gridClipH);
                this.modelsScrollTargetY =
                        MathHelper.clamp(this.modelsScrollTargetY, -this.maxModelsScroll, 0.0F);
                this.modelsScrollY =
                        this.modelsScrollY
                                + (this.modelsScrollTargetY - this.modelsScrollY)
                                        * Math.min(deltaSec * 14.0F, 1.0F);
                r.pushClipRect(cfgStartX, gridStartY, availableW, gridClipH);

                for (int k = 0; k < models.size(); k++) {
                    String modelName = models.get(k);
                    int col = k % 3;
                    int row = k / 3;
                    float bx = itemColXs[col];
                    float by = gridStartY + row * (tabH + rowGap) + this.modelsScrollY;
                    boolean modelHoveredx =
                            mx >= bx
                                    && mx <= bx + itemBtnW
                                    && my >= by
                                    && my <= by + tabH
                                    && my >= gridStartY
                                    && my <= gridStartY + gridClipH;
                    boolean isSelected = modelName.equalsIgnoreCase(this.selectedModelName);
                    int animIdx = k < this.modelHoverAnims.length ? k : 0;
                    float modelTargetAnim = isSelected ? 1.0F : (modelHoveredx ? 0.65F : 0.0F);
                    this.modelHoverAnims[animIdx] =
                            this.modelHoverAnims[animIdx]
                                    + (modelTargetAnim - this.modelHoverAnims[animIdx])
                                            * Math.min(deltaSec * 14.0F, 1.0F);
                    float anim = this.modelHoverAnims[animIdx];
                    if (!(by + tabH < gridStartY) && !(by > gridStartY + gridClipH)) {
                        boolean isActive =
                                modelName.equalsIgnoreCase(NeuroModelManager.getActiveModel());
                        if (anim > 0.01F || isActive) {
                            float effAnim = Math.max(anim, isActive ? 0.75F : 0.0F);
                            int bgColor = ColorUtil.getColor(29, 28, 27, (int) (255.0F * effAnim));
                            r.drawSquircle(
                                    bx,
                                    by,
                                    itemBtnW,
                                    tabH,
                                    0.0F,
                                    BorderRadius.all(tabRounding),
                                    bgColor);
                            int outlineColor;
                            if (isActive) {
                                outlineColor = ColorUtil.applyOpacity(hudIconColor, 0.9F);
                            } else if (isSelected) {
                                outlineColor = ColorUtil.applyOpacity(hudIconColor, 0.65F);
                            } else {
                                outlineColor =
                                        ColorUtil.getColor(40, 39, 38, (int) (255.0F * anim));
                            }

                            r.drawOutlineRectangle(
                                    bx, by, itemBtnW, tabH, tabRounding, 0.6F, outlineColor);
                        }

                        int baseTextColor = isActive ? -1184275 : -8618621;
                        int activeTextColor = -1;
                        int curTextColor =
                                ColorUtil.getOverallColorFrom(
                                        baseTextColor,
                                        activeTextColor,
                                        Math.max(anim, isActive ? 0.6F : 0.0F));
                        FontObject iconFont = FontRegistry.ABUY != null ? FontRegistry.ABUY : font;
                        float iconSize = 13.5F;
                        float iconW = r.measureText(iconFont, "D", iconSize).width;
                        float iconPadLeft = 8.5F;
                        float iconGap = 3.5F;
                        float iconX = bx + iconPadLeft;
                        float iconY = by + tabH / 2.0F + 3.4F;
                        int curIconColor =
                                ColorUtil.getOverallColorFrom(
                                        isActive ? hudIconColor : -8618621, hudIconColor, anim);
                        r.text(iconFont, iconX, iconY, iconSize, "D", curIconColor);
                        FontObject textFont =
                                FontRegistry.DELTA_SF_MEDIUM != null
                                        ? FontRegistry.DELTA_SF_MEDIUM
                                        : font;
                        float textFontSize = 11.5F;
                        float textXPos = iconX + iconW + iconGap;
                        float textYPos = by + tabH / 2.0F + 2.7F;
                        float maxTextW = itemBtnW - (textXPos - bx) - (isActive ? 16.0F : 7.0F);
                        String displayName = modelName;
                        if (r.measureText(textFont, modelName, textFontSize).width > maxTextW) {
                            while (displayName.length() > 2
                                    && r.measureText(textFont, displayName + "..", textFontSize)
                                                    .width
                                            > maxTextW) {
                                displayName = displayName.substring(0, displayName.length() - 1);
                            }

                            displayName = displayName + "..";
                        }

                        r.text(
                                textFont,
                                textXPos,
                                textYPos,
                                textFontSize,
                                displayName,
                                curTextColor);
                        if (isActive) {
                            r.text(
                                    textFont,
                                    bx + itemBtnW - 12.0F,
                                    by + tabH / 2.0F + 2.5F,
                                    9.0F,
                                    "●",
                                    hudIconColor);
                        }
                    }
                }

                r.popClipRect();
                if (this.maxModelsScroll > 0.0F) {
                    float scrollbarW = 1.5F;
                    float scrollbarX = cfgEndX - scrollbarW;
                    float scrollbarH = Math.max(16.0F, gridClipH * (gridClipH / totalGridH));
                    float scrollProgress = -this.modelsScrollY / this.maxModelsScroll;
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

            boolean useBtnHovered =
                    mx >= useBtnX
                            && mx <= useBtnX + useBtnW
                            && my >= useBtnY
                            && my <= useBtnY + useBtnH
                            && my >= clipY
                            && my <= clipY + clipH;
            MinecraftClient mc = MinecraftClient.getInstance();
            long handle = mc != null && mc.getWindow() != null ? mc.getWindow().getHandle() : 0L;
            boolean useBtnPressed =
                    useBtnHovered && handle != 0L && GLFW.glfwGetMouseButton(handle, 0) == 1;
            this.useModelBtnHoverAnim =
                    this.useModelBtnHoverAnim
                            + ((useBtnHovered ? 1.0F : 0.0F) - this.useModelBtnHoverAnim)
                                    * Math.min(deltaSec * 14.0F, 1.0F);
            this.useModelBtnPressAnim =
                    this.useModelBtnPressAnim
                            + ((useBtnPressed ? 1.0F : 0.0F) - this.useModelBtnPressAnim)
                                    * Math.min(deltaSec * 18.0F, 1.0F);
            boolean hasSelection =
                    this.selectedModelName != null && !this.selectedModelName.isEmpty();
            int uBaseBg = hasSelection ? ColorUtil.applyOpacity(hudIconColor, 0.22F) : -14869477;
            int uHoverBg = ColorUtil.applyOpacity(hudIconColor, hasSelection ? 0.35F : 0.2F);
            int uCurrentBg =
                    ColorUtil.getOverallColorFrom(uBaseBg, uHoverBg, this.useModelBtnHoverAnim);
            int uBaseOutline =
                    hasSelection ? ColorUtil.applyOpacity(hudIconColor, 0.65F) : -14145754;
            int uHoverOutline = ColorUtil.applyOpacity(hudIconColor, 0.75F);
            int uCurrentOutline =
                    ColorUtil.getOverallColorFrom(
                            uBaseOutline, uHoverOutline, this.useModelBtnHoverAnim);
            float actRounding = 4.5F;
            r.drawSquircle(
                    useBtnX,
                    useBtnY,
                    useBtnW,
                    useBtnH,
                    0.0F,
                    BorderRadius.all(actRounding),
                    uCurrentBg);
            r.drawOutlineRectangle(
                    useBtnX, useBtnY, useBtnW, useBtnH, actRounding, 0.6F, uCurrentOutline);
            String useBtnText = "Использовать модель";
            int useTxtCol =
                    ColorUtil.getOverallColorFrom(
                            hasSelection ? -1 : -7829368, -1, this.useModelBtnHoverAnim);
            FontObject btnFont =
                    FontRegistry.DELTA_SF_MEDIUM != null ? FontRegistry.DELTA_SF_MEDIUM : font;
            r.textCenter(
                    btnFont,
                    useBtnX + useBtnW / 2.0F,
                    useBtnY + useBtnH / 2.0F + 2.5F,
                    12.0F,
                    useBtnText,
                    useTxtCol);
        }
    }

    public boolean mouseClicked(Click click, boolean doubled) {
        float mx = (float) click.x();
        float my = (float) click.y();
        if (click.button() == 0) {
            float closeW = 16.0F;
            float closeH = 16.0F;
            float closeX = this.windowX + 360.0F - 12.0F - closeW;
            float closeY = this.windowY + (30.0F - closeH) / 2.0F;
            if (mx >= closeX && mx <= closeX + closeW && my >= closeY && my <= closeY + closeH) {
                ClientSounds.getInstance().playModePickSound();
                this.close();
                return true;
            }

            float tabY = this.windowY + 30.0F + 6.0F;
            float tabH = 19.0F;
            float tabW = 108.0F;
            float[] tabXs =
                    new float[] {
                        this.windowX + 12.0F, this.windowX + 126.0F, this.windowX + 240.0F
                    };

            for (int i = 0; i < 3; i++) {
                float tx = tabXs[i];
                if (mx >= tx && mx <= tx + tabW && my >= tabY && my <= tabY + tabH) {
                    if (this.selectedTopTab != i) {
                        this.selectedTopTab = i;
                        this.recordNameFocused = false;
                        this.trainRecordFocused = false;
                        this.trainModelFocused = false;
                        this.trainEpochsFocused = false;
                        ClientSounds.getInstance().playModePickSound();
                    }

                    return true;
                }
            }

            if (this.selectedTopTab == 0
                    && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                float contentStartX = this.windowX + 12.0F;
                float contentEndX = this.windowX + 360.0F - 12.0F;
                float secondLineY = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                float labelY = secondLineY + 12.0F;
                float fieldY = labelY + 6.0F;
                float btnSize = 20.0F;
                float btnGap = 4.0F;
                float fieldX = contentStartX + 4.0F;
                float btnX = contentEndX - 4.0F - btnSize;
                float fieldW = btnX - btnGap - fieldX;
                float fieldH = 20.0F;
                if (mx >= fieldX
                        && mx <= fieldX + fieldW
                        && my >= fieldY
                        && my <= fieldY + fieldH) {
                    this.recordNameFocused = true;
                    return true;
                }

                if (mx >= btnX && mx <= btnX + btnSize && my >= fieldY && my <= fieldY + btnSize) {
                    ClientSounds.getInstance().playModePickSound();

                    try {
                        Util.getOperatingSystem().open(NeuroRecorder.getRecordsDirectory());
                    } catch (Exception var42) {
                    }

                    this.recordNameFocused = false;
                    return true;
                }

                float info1Y = fieldY + fieldH + 22.0F;
                float info2Y = info1Y + 14.0F;
                float sepLineY = info2Y + 11.0F;
                float manualY = sepLineY + 14.0F;
                float hintY = manualY + 13.0F;
                float actionBtnX = contentStartX + 4.0F;
                float actionBtnY = hintY + 8.0F;
                float actionBtnW = contentEndX - contentStartX - 8.0F;
                float actionBtnH = 20.0F;
                if (mx >= actionBtnX
                        && mx <= actionBtnX + actionBtnW
                        && my >= actionBtnY
                        && my <= actionBtnY + actionBtnH) {
                    NeuroRecorder.toggleRecording(this.recordNameText);
                    ClientSounds.getInstance().playModePickSound();
                    this.recordNameFocused = false;
                    if (NeuroRecorder.isRecording()) {
                        this.isRecording = true;
                        MinecraftClient cl = MinecraftClient.getInstance();
                        if (cl != null) {
                            cl.setScreen(null);
                        }
                    } else {
                        this.isRecording = false;
                    }

                    return true;
                }
            }

            if (this.selectedTopTab == 1
                    && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                float contentStartXx = this.windowX + 12.0F;
                float contentEndXx = this.windowX + 360.0F - 12.0F;
                float secondLineYx = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                float labelYx = secondLineYx + 12.0F;
                float fieldYx = labelYx + 6.0F;
                float btnSizex = 20.0F;
                float btnGapx = 4.0F;
                float fieldXx = contentStartXx + 4.0F;
                float btnXx = contentEndXx - 4.0F - btnSizex;
                float fieldWx = btnXx - btnGapx - fieldXx;
                float fieldHx = 20.0F;
                if (mx >= fieldXx
                        && mx <= fieldXx + fieldWx
                        && my >= fieldYx
                        && my <= fieldYx + fieldHx) {
                    this.trainRecordFocused = true;
                    this.trainModelFocused = false;
                    this.trainEpochsFocused = false;
                    return true;
                }

                if (mx >= btnXx
                        && mx <= btnXx + btnSizex
                        && my >= fieldYx
                        && my <= fieldYx + btnSizex) {
                    ClientSounds.getInstance().playModePickSound();
                    List<String> records = NeuroRecorder.getRecordNames();
                    if (!records.isEmpty()) {
                        int nextIdx = 0;

                        for (int ix = 0; ix < records.size(); ix++) {
                            if (records.get(ix).equalsIgnoreCase(this.trainRecordText.trim())) {
                                nextIdx = (ix + 1) % (records.size() + 1);
                                break;
                            }
                        }

                        if (nextIdx < records.size()) {
                            this.trainRecordText = records.get(nextIdx);
                        } else {
                            this.trainRecordText = "Walrus";
                        }
                    } else {
                        this.trainRecordText = "Walrus";
                    }

                    this.trainRecordFocused = false;
                    this.trainModelFocused = false;
                    this.trainEpochsFocused = false;
                    return true;
                }

                float modelLabelY = fieldYx + fieldHx + 14.0F;
                float epochFieldW = 88.0F;
                float epochGap = 6.0F;
                float epochFieldX = contentEndXx - 4.0F - epochFieldW;
                float epochFieldY = modelLabelY + 6.0F;
                float epochFieldH = 20.0F;
                float modelFieldX = contentStartXx + 4.0F;
                float modelFieldY = modelLabelY + 6.0F;
                float modelFieldW = epochFieldX - epochGap - modelFieldX;
                float modelFieldH = 20.0F;
                if (mx >= modelFieldX
                        && mx <= modelFieldX + modelFieldW
                        && my >= modelFieldY
                        && my <= modelFieldY + modelFieldH) {
                    this.trainModelFocused = true;
                    this.trainRecordFocused = false;
                    this.trainEpochsFocused = false;
                    return true;
                }

                if (mx >= epochFieldX
                        && mx <= epochFieldX + epochFieldW
                        && my >= epochFieldY
                        && my <= epochFieldY + epochFieldH) {
                    this.trainEpochsFocused = true;
                    this.trainRecordFocused = false;
                    this.trainModelFocused = false;
                    return true;
                }

                float trainInfo1Y = modelFieldY + modelFieldH + 13.0F;
                float trainBtnX = contentStartXx + 4.0F;
                float trainBtnY = trainInfo1Y + 29.0F;
                float trainBtnW = contentEndXx - contentStartXx - 8.0F;
                float trainBtnH = 20.0F;
                if (mx >= trainBtnX
                        && mx <= trainBtnX + trainBtnW
                        && my >= trainBtnY
                        && my <= trainBtnY + trainBtnH) {
                    if (NeuroTrainer.isTraining()) {
                        NeuroTrainer.stopTraining();
                        this.isTraining = false;
                    } else {
                        int epochs = 100;

                        try {
                            if (!this.trainEpochsText.trim().isEmpty()) {
                                epochs = Integer.parseInt(this.trainEpochsText.trim());
                            }
                        } catch (Exception var43) {
                        }

                        String mName =
                                this.trainModelText.trim().isEmpty()
                                        ? "NeuroModel"
                                        : this.trainModelText.trim();
                        this.isTraining = true;
                        NeuroTrainer.startTraining(
                                this.trainRecordText,
                                mName,
                                epochs,
                                () -> {
                                    this.selectedModelName = mName;
                                    this.isTraining = false;
                                });
                    }

                    ClientSounds.getInstance().playModePickSound();
                    this.trainRecordFocused = false;
                    this.trainModelFocused = false;
                    this.trainEpochsFocused = false;
                    return true;
                }
            }

            if (this.selectedTopTab == 2
                    && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
                float contentStartXxx = this.windowX + 12.0F;
                float contentEndXxx = this.windowX + 360.0F - 12.0F;
                float secondLineYxx = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
                float labelYxx = secondLineYxx + 12.0F;
                float gridStartY = labelYxx + 12.0F;
                float contentClipY = secondLineYxx + 2.0F;
                float footerLineY = this.windowY + 250.0F - 30.0F;
                float contentClipH = footerLineY - contentClipY - 1.0F;
                float useBtnH = 20.0F;
                float useBtnY = contentClipY + contentClipH - useBtnH - 4.0F;
                float useBtnX = contentStartXxx + 4.0F;
                float useBtnW = contentEndXxx - contentStartXxx - 8.0F;
                float gridClipH = Math.max(10.0F, useBtnY - 6.0F - gridStartY);
                if (mx >= useBtnX
                        && mx <= useBtnX + useBtnW
                        && my >= useBtnY
                        && my <= useBtnY + useBtnH) {
                    if (this.selectedModelName != null && !this.selectedModelName.isEmpty()) {
                        NeuroModelManager.setActiveModel(this.selectedModelName);
                        ClientSounds.getInstance().playModePickSound();
                        ChatUtil.addText("§a[Neuro] Активная модель: §e" + this.selectedModelName);
                    }

                    return true;
                }

                List<String> models = NeuroModelManager.getSavedModels();
                if (!models.isEmpty()) {
                    float itemBtnH = 19.0F;
                    float rowGap = 5.0F;
                    float cfgStartX = contentStartXxx + 4.0F;
                    float cfgEndX = contentEndXxx - 4.0F;
                    float availableW = cfgEndX - cfgStartX;
                    float itemBtnW = 104.0F;
                    float[] itemColXs =
                            new float[] {
                                cfgStartX,
                                cfgStartX + (availableW - itemBtnW) / 2.0F,
                                cfgEndX - itemBtnW
                            };

                    for (int k = 0; k < models.size(); k++) {
                        int col = k % 3;
                        int row = k / 3;
                        float bx = itemColXs[col];
                        float by = gridStartY + row * (itemBtnH + rowGap) + this.modelsScrollY;
                        if (mx >= bx
                                && mx <= bx + itemBtnW
                                && my >= by
                                && my <= by + itemBtnH
                                && my >= gridStartY
                                && my <= gridStartY + gridClipH) {
                            String clicked = models.get(k);
                            if (clicked.equalsIgnoreCase(this.selectedModelName)) {
                                NeuroModelManager.setActiveModel(clicked);
                                ChatUtil.addText("§a[Neuro] Активная модель: §e" + clicked);
                            } else {
                                this.selectedModelName = clicked;
                            }

                            ClientSounds.getInstance().playModePickSound();
                            return true;
                        }
                    }
                }
            }

            this.recordNameFocused = false;
            this.trainRecordFocused = false;
            this.trainModelFocused = false;
            this.trainEpochsFocused = false;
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

        if (click.button() == 1
                && this.selectedTopTab == 2
                && Math.abs(this.selectedTopTab - this.activeContentTab) < 0.35F) {
            float contentStartXxxx = this.windowX + 12.0F;
            float contentEndXxxx = this.windowX + 360.0F - 12.0F;
            float secondLineYxxx = this.windowY + 30.0F + 6.0F + 19.0F + 6.0F;
            float labelYxxx = secondLineYxxx + 12.0F;
            float gridStartYx = labelYxxx + 12.0F;
            float contentClipYx = secondLineYxxx + 2.0F;
            float footerLineYx = this.windowY + 250.0F - 30.0F;
            float contentClipHx = footerLineYx - contentClipYx - 1.0F;
            float useBtnHx = 20.0F;
            float useBtnYx = contentClipYx + contentClipHx - useBtnHx - 4.0F;
            float gridClipHx = Math.max(10.0F, useBtnYx - 6.0F - gridStartYx);
            List<String> models = NeuroModelManager.getSavedModels();
            if (!models.isEmpty()) {
                float itemBtnH = 19.0F;
                float rowGap = 5.0F;
                float cfgStartX = contentStartXxxx + 4.0F;
                float cfgEndX = contentEndXxxx - 4.0F;
                float availableW = cfgEndX - cfgStartX;
                float itemBtnW = 104.0F;
                float[] itemColXs =
                        new float[] {
                            cfgStartX,
                            cfgStartX + (availableW - itemBtnW) / 2.0F,
                            cfgEndX - itemBtnW
                        };

                for (int kx = 0; kx < models.size(); kx++) {
                    int col = kx % 3;
                    int row = kx / 3;
                    float bx = itemColXs[col];
                    float by = gridStartYx + row * (itemBtnH + rowGap) + this.modelsScrollY;
                    if (mx >= bx
                            && mx <= bx + itemBtnW
                            && my >= by
                            && my <= by + itemBtnH
                            && my >= gridStartYx
                            && my <= gridStartYx + gridClipHx) {
                        this.deleteModelByName(models.get(kx));
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    public boolean mouseReleased(Click click) {
        this.isDragging = false;
        return super.mouseReleased(click);
    }

    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        float mx = (float) click.x();
        float my = (float) click.y();
        if (this.isDragging) {
            this.windowX = mx - this.dragOffsetX;
            this.windowY = my - this.dragOffsetY;
            return true;
        } else {
            return super.mouseDragged(click, offsetX, offsetY);
        }
    }

    public boolean charTyped(CharInput input) {
        if (this.recordNameFocused) {
            char c = (char) input.codepoint();
            if (c >= ' ' && c != 127 && this.recordNameText.length() < 30) {
                this.recordNameText = this.recordNameText + c;
                return true;
            }
        }

        if (this.trainRecordFocused) {
            char c = (char) input.codepoint();
            if (c >= ' ' && c != 127 && this.trainRecordText.length() < 30) {
                this.trainRecordText = this.trainRecordText + c;
                return true;
            }
        }

        if (this.trainModelFocused) {
            char c = (char) input.codepoint();
            if (c >= ' ' && c != 127 && this.trainModelText.length() < 30) {
                this.trainModelText = this.trainModelText + c;
                return true;
            }
        }

        if (this.trainEpochsFocused) {
            char c = (char) input.codepoint();
            if (c >= '0' && c <= '9' && this.trainEpochsText.length() < 5) {
                this.trainEpochsText = this.trainEpochsText + c;
                return true;
            }
        }

        return super.charTyped(input);
    }

    public boolean keyPressed(KeyInput input) {
        if (this.recordNameFocused) {
            if (input.key() == 256) {
                this.recordNameFocused = false;
                return true;
            } else if (input.key() == 259) {
                if (!this.recordNameText.isEmpty()) {
                    this.recordNameText =
                            this.recordNameText.substring(0, this.recordNameText.length() - 1);
                }

                return true;
            } else if (input.key() != 257 && input.key() != 335) {
                return true;
            } else {
                this.recordNameFocused = false;
                ClientSounds.getInstance().playModePickSound();
                return true;
            }
        } else if (this.trainRecordFocused) {
            if (input.key() == 256) {
                this.trainRecordFocused = false;
                return true;
            } else if (input.key() == 259) {
                if (!this.trainRecordText.isEmpty()) {
                    this.trainRecordText =
                            this.trainRecordText.substring(0, this.trainRecordText.length() - 1);
                }

                return true;
            } else if (input.key() != 257 && input.key() != 335) {
                return true;
            } else {
                this.trainRecordFocused = false;
                ClientSounds.getInstance().playModePickSound();
                return true;
            }
        } else if (this.trainModelFocused) {
            if (input.key() == 256) {
                this.trainModelFocused = false;
                return true;
            } else if (input.key() == 259) {
                if (!this.trainModelText.isEmpty()) {
                    this.trainModelText =
                            this.trainModelText.substring(0, this.trainModelText.length() - 1);
                }

                return true;
            } else if (input.key() != 257 && input.key() != 335) {
                return true;
            } else {
                this.trainModelFocused = false;
                ClientSounds.getInstance().playModePickSound();
                return true;
            }
        } else if (this.trainEpochsFocused) {
            if (input.key() == 256) {
                this.trainEpochsFocused = false;
                return true;
            } else if (input.key() == 259) {
                if (!this.trainEpochsText.isEmpty()) {
                    this.trainEpochsText =
                            this.trainEpochsText.substring(0, this.trainEpochsText.length() - 1);
                }

                return true;
            } else if (input.key() != 257 && input.key() != 335) {
                return true;
            } else {
                this.trainEpochsFocused = false;
                ClientSounds.getInstance().playModePickSound();
                return true;
            }
        } else if (input.key() == 256) {
            this.close();
            return true;
        } else {
            return super.keyPressed(input);
        }
    }

    public boolean mouseScrolled(
            double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (this.selectedTopTab == 2 && this.maxModelsScroll > 0.0F) {
            float mx = (float) mouseX;
            float my = (float) mouseY;
            if (mx >= this.windowX
                    && mx <= this.windowX + 360.0F
                    && my >= this.windowY
                    && my <= this.windowY + 250.0F) {
                this.modelsScrollTargetY =
                        MathHelper.clamp(
                                this.modelsScrollTargetY + (float) verticalAmount * 24.0F,
                                -this.maxModelsScroll,
                                0.0F);
                return true;
            }
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private void saveModelByName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            boolean ok = NeuroModelManager.saveModel(name);
            if (ok) {
                this.selectedModelName = name;
                ClientSounds.getInstance().playModePickSound();
                ChatUtil.addText("§a[Neuro] Модель §e" + name + " §aуспешно сохранена!");
            } else {
                ChatUtil.addText("§c[Neuro] Ошибка при сохранении модели!");
            }
        }
    }

    private void deleteModelByName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            boolean ok = NeuroModelManager.deleteModel(name);
            if (ok) {
                if (name.equalsIgnoreCase(this.selectedModelName)) {
                    this.selectedModelName = "";
                }

                ClientSounds.getInstance().playModePickSound();
                ChatUtil.addText("§c[Neuro] Модель §e" + name + " §cудалена!");
            }
        }
    }
}
