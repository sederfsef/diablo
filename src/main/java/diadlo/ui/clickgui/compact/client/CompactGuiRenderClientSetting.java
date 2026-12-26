package diadlo.ui.clickgui.compact.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.impl.misc.ClickGui;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.ui.clickgui.compact.CompactGuiScreen;
import diadlo.ui.clickgui.compact.setting.CompactGuiMouseClickedSetting;
import diadlo.ui.clickgui.compact.setting.CompactGuiRenderSetting;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.AnimatedText;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.utils.SoundUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public final class CompactGuiRenderClientSetting {
    private static final float ROW_H = 13.0F;
    private static final float PAD = 3.0F;
    private static final float BOX_VPAD = 0.0F;
    private static final float BOX_HPAD = 5.0F;
    private static final float OPT_H = 13.0F;
    private static final float OPT_GAP = 1.5F;
    private static final float OPT_TOP_GAP = 2.0F;
    private static final float ARROW_W = 10.0F;
    private static final float NAME_FONT = 13.0F;
    private static final float VALUE_FONT = 12.5F;
    private static final float OPT_FONT = 12.5F;
    private static final float LF = 13.0F;
    private static final float SLIDER_W = 90.0F;
    private static final float SLIDER_H = 4.5F;
    private static final float SLIDER_VALUE_GAP = 6.0F;
    private static final Map<Object, Animation2> EXPAND_ANIMS = new HashMap<>();
    private static final Map<String, Animation2> OPT_HOVER_ANIMS = new HashMap<>();

    private CompactGuiRenderClientSetting() {}

    private static Animation2 expandAnim(Object key) {
        return EXPAND_ANIMS.computeIfAbsent(key, k -> new Animation2());
    }

    private static void drawPanelBg(
            Renderer2D r, float x, float y, float w, float h, float corner, float alpha) {
        if (ClickGui.blurGui.get()) {
            r.blur(x, y, w, h, ClickGui.blurStrengthGui.get().floatValue(), corner, alpha);
        }
    }

    private static Animation2 optHoverAnim(String key) {
        return OPT_HOVER_ANIMS.computeIfAbsent(key, k -> new Animation2());
    }

    private static boolean isHovered(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static List<String> modeOptions(ModeSetting ms) {
        List<String> out = new ArrayList<>();

        for (String m : ms.modes) {
            if (!m.equalsIgnoreCase(ms.currentMode)) {
                out.add(m);
            }
        }

        return out;
    }

    public static float getSettingHeight(Renderer2D renderer, Setting<?> setting, float width) {
        if (setting.hidden.get()) {
            return 0.0F;
        } else if (setting instanceof ModeSetting ms) {
            Animation2 a = expandAnim(ms);
            int optCount = modeOptions(ms).size();
            float extra = 2.0F + optCount * 14.5F;
            return 13.0F + extra * a.get();
        } else if (setting instanceof MultiBooleanSetting mbs) {
            Animation2 a = expandAnim(mbs);
            float extra = 2.0F + mbs.settings.size() * 14.5F;
            return 13.0F + extra * a.get();
        } else {
            return setting instanceof SliderSetting
                    ? 13.0F
                    : CompactGuiRenderSetting.getSettingHeight(renderer, setting, width);
        }
    }

    public static float renderSetting(
            Renderer2D renderer,
            Setting<?> setting,
            float x,
            float y,
            float width,
            int mouseX,
            int mouseY,
            float alpha) {
        if (setting.hidden.get()) {
            return 0.0F;
        } else if (setting instanceof ModeSetting ms) {
            return renderMode(renderer, ms, x, y, width, mouseX, mouseY, alpha);
        } else if (setting instanceof MultiBooleanSetting mbs) {
            return renderMulti(renderer, mbs, x, y, width, mouseX, mouseY, alpha);
        } else if (setting instanceof SliderSetting ss) {
            return renderSlider(renderer, ss, x, y, width, mouseX, mouseY, alpha);
        } else {
            int outlineColor =
                    ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getOutLineColor(1, 1), (int) (15.0F * alpha));
            int mainColor =
                    ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getMainColor(1, 1), (int) (255.0F * alpha));
            int mainColor6 =
                    ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getMainColor(1, 1), (int) (12.0F * alpha));
            int mainColor40 =
                    ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getMainColor(1, 1), (int) (80.0F * alpha));
            int textColor =
                    ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getTextColor(1, 1), (int) (255.0F * alpha));
            return CompactGuiRenderSetting.renderSetting(
                    renderer,
                    setting,
                    x,
                    y,
                    width,
                    mouseX,
                    mouseY,
                    outlineColor,
                    mainColor,
                    mainColor6,
                    mainColor40,
                    textColor,
                    alpha);
        }
    }

    private static float collapsedBoxW(Renderer2D r, String value) {
        float vw = r.measureText(FontRegistry.MONTSERRAT, value, 12.5F).width;
        return vw + 10.0F + 10.0F;
    }

    private static float expandedBoxW(Renderer2D r, String value, List<String> options) {
        float max = collapsedBoxW(r, value);

        for (String o : options) {
            float ow = r.measureText(FontRegistry.MONTSERRAT, o, 12.5F).width + 10.0F;
            if (ow > max) {
                max = ow;
            }
        }

        return max;
    }

    public static float renderMode(
            Renderer2D r,
            ModeSetting ms,
            float x,
            float y,
            float w,
            int mouseX,
            int mouseY,
            float alpha) {
        Animation2 expand = expandAnim(ms);
        expand.update();
        expand.run(ms.opened ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT);
        float ev = expand.get();
        int textCol = ColorUtil.replAlpha(-1, (int) (255.0F * alpha));
        int subCol = ColorUtil.replAlpha(-1, (int) (155.0F * alpha));
        int accent = Renderer2D.ColorUtil.getClientColor();
        String value = ms.get();
        List<String> options = modeOptions(ms);
        float wCollapsed = collapsedBoxW(r, value);
        float wExpanded = expandedBoxW(r, value, options);
        float boxW = wCollapsed + (wExpanded - wCollapsed) * ev;
        float headH = 13.0F;
        float optionsH = options.size() * 14.5F;
        float boxH = headH + (2.0F + optionsH) * ev;
        float boxX = x + w - boxW - 3.0F;
        float boxY = y + 0.0F;
        float nameAreaX = x + 3.0F;
        float nameAreaW = Math.max(10.0F, boxX - nameAreaX - 4.0F);
        CompactGuiRenderSetting.renderScrollingText(
                r,
                FontRegistry.MONTSERRAT,
                "client_mode_" + System.identityHashCode(ms),
                ms.name,
                nameAreaX,
                y + 6.5F + 3.25F,
                13.0F,
                textCol,
                nameAreaX,
                nameAreaW,
                17.0F);
        int boxBg =
                ColorUtil.overCol(
                        ColorUtil.replAlpha(-1, (int) (7.0F * alpha)),
                        ColorUtil.replAlpha(-1, (int) (12.0F * alpha)),
                        ev);
        r.rect(boxX, boxY, boxW, boxH, 3.5F, boxBg);
        r.rectOutline(
                boxX, boxY, boxW, boxH, 3.5F, ColorUtil.replAlpha(-1, (int) (12.0F * alpha)), 0.6F);
        int valCol =
                ColorUtil.overCol(subCol, ColorUtil.replAlpha(accent, (int) (255.0F * alpha)), ev);
        r.text(
                FontRegistry.MONTSERRAT,
                boxX + 5.0F,
                boxY + headH / 2.0F + 3.0F,
                12.5F,
                value,
                valCol);
        String arrowIcon = "l";
        float arrowSize = 15.0F;
        float arrowRight = boxX + boxW - 4.0F;
        float arrowBaselineY = boxY + headH / 2.0F + 3.25F;
        float arrowW = r.measureText(FontRegistry.MON, arrowIcon, arrowSize).width;
        float arrowCenterX = arrowRight - arrowW / 2.0F;
        float arrowCenterY = boxY + headH / 2.0F;
        r.pushRotationAround(90.0F + 90.0F * ev, arrowCenterX, arrowCenterY + 0.5F);
        r.textRight(FontRegistry.MON, arrowRight, arrowBaselineY, arrowSize, arrowIcon, valCol);
        r.popRotation();
        if (ev > 0.001F) {
            float listAlpha = alpha * ev;
            float oy = boxY + headH + 2.0F;
            r.rect(boxX, oy - 1.0F, boxW, 0.5F, ColorUtil.replAlpha(-1, (int) (15.0F * listAlpha)));

            for (int i = 0; i < options.size(); i++) {
                String mode = options.get(i);
                float ox = boxX + 2.0F;
                float ow = boxW - 4.0F;
                float oh = 13.0F;
                String hk = System.identityHashCode(ms) + "_m_" + i;
                Animation2 hov = optHoverAnim(hk);
                hov.update();
                boolean isHov = ms.opened && isHovered(mouseX, mouseY, ox, oy, ow, oh);
                hov.run(isHov ? 1.0 : 0.0, 0.18, Easings.CUBIC_OUT);
                float hv = hov.get();
                int optCol =
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (125.0F * listAlpha)),
                                ColorUtil.replAlpha(-1, (int) (255.0F * listAlpha)),
                                hv);
                r.pushClipRect(boxX, boxY, boxW, boxH);
                r.text(
                        FontRegistry.MONTSERRAT,
                        ox + 5.0F - 1.0F,
                        oy + oh / 2.0F + 3.0F,
                        12.5F,
                        mode,
                        optCol);
                r.popClipRect();
                oy += 14.5F;
            }
        }

        float extra = 2.0F + optionsH;
        return 13.0F + extra * ev;
    }

    private static float multiExpandedBoxW(Renderer2D r, MultiBooleanSetting mbs, String value) {
        float max = collapsedBoxW(r, value);

        for (BooleanSetting bs : mbs.settings) {
            float ow = r.measureText(FontRegistry.MONTSERRAT, bs.name, 12.5F).width + 10.0F;
            if (ow > max) {
                max = ow;
            }
        }

        return max;
    }

    public static float renderMulti(
            Renderer2D r,
            MultiBooleanSetting mbs,
            float x,
            float y,
            float w,
            int mouseX,
            int mouseY,
            float alpha) {
        Animation2 expand = expandAnim(mbs);
        expand.update();
        expand.run(mbs.opened ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT);
        float ev = expand.get();
        int textCol = ColorUtil.replAlpha(-1, (int) (255.0F * alpha));
        int subCol = ColorUtil.replAlpha(-1, (int) (155.0F * alpha));
        int accent = Renderer2D.ColorUtil.getClientColor();
        int enabledCount = 0;

        for (BooleanSetting bs : mbs.settings) {
            if (bs.get()) {
                enabledCount++;
            }
        }

        String value = enabledCount + "/" + mbs.settings.size();
        float wCollapsed = collapsedBoxW(r, value) + 45.0F;
        float wExpanded = Math.max(multiExpandedBoxW(r, mbs, value), wCollapsed);
        float boxW = wCollapsed + (wExpanded - wCollapsed) * ev;
        float headH = 13.0F;
        float optionsH = mbs.settings.size() * 14.5F;
        float boxH = headH + (2.0F + optionsH) * ev;
        float boxX = x + w - boxW - 3.0F;
        float boxY = y + 0.0F;
        float nameAreaX = x + 3.0F;
        float nameAreaW = Math.max(10.0F, boxX - nameAreaX - 4.0F);
        CompactGuiRenderSetting.renderScrollingText(
                r,
                FontRegistry.MONTSERRAT,
                "client_multi_" + System.identityHashCode(mbs),
                mbs.name,
                nameAreaX,
                y + 6.5F + 3.25F,
                13.0F,
                textCol,
                nameAreaX,
                nameAreaW,
                17.0F);
        int boxBg =
                ColorUtil.overCol(
                        ColorUtil.replAlpha(-1, (int) (7.0F * alpha)),
                        ColorUtil.replAlpha(-1, (int) (12.0F * alpha)),
                        ev);
        r.rect(boxX, boxY, boxW, boxH, 3.5F, boxBg);
        r.rectOutline(
                boxX, boxY, boxW, boxH, 3.5F, ColorUtil.replAlpha(-1, (int) (12.0F * alpha)), 0.6F);
        int valCol =
                ColorUtil.overCol(subCol, ColorUtil.replAlpha(accent, (int) (255.0F * alpha)), ev);
        String arrowIcon = "l";
        float arrowSize = 15.0F;
        float arrowRight = boxX + boxW - 4.0F;
        float arrowBaselineY = boxY + headH / 2.0F + 3.25F;
        float arrowW = r.measureText(FontRegistry.MON, arrowIcon, arrowSize).width;
        float arrowCenterX = arrowRight - arrowW / 2.0F;
        float arrowCenterY = boxY + headH / 2.0F;
        StringBuilder enabledSb = new StringBuilder();

        for (BooleanSetting bsx : mbs.settings) {
            if (bsx.get()) {
                if (enabledSb.length() > 0) {
                    enabledSb.append(", ");
                }

                enabledSb.append(bsx.name);
            }
        }

        String displayValue = enabledSb.length() == 0 ? value : enabledSb.toString();
        float valAreaX = boxX + 5.0F;
        float valAreaW = Math.max(6.0F, arrowRight - arrowW - 3.0F - valAreaX);
        CompactGuiRenderSetting.renderScrollingText(
                r,
                FontRegistry.MONTSERRAT,
                "client_multi_val_" + System.identityHashCode(mbs),
                displayValue,
                valAreaX,
                boxY + headH / 2.0F + 3.0F,
                12.5F,
                valCol,
                valAreaX,
                valAreaW,
                16.5F);
        r.pushRotationAround(90.0F + 90.0F * ev, arrowCenterX, arrowCenterY + 0.5F);
        r.textRight(FontRegistry.MON, arrowRight, arrowBaselineY, arrowSize, arrowIcon, valCol);
        r.popRotation();
        if (ev > 0.001F) {
            float listAlpha = alpha * ev;
            float oy = boxY + headH + 2.0F;
            r.rect(boxX, oy - 1.0F, boxW, 0.5F, ColorUtil.replAlpha(-1, (int) (15.0F * listAlpha)));

            for (int i = 0; i < mbs.settings.size(); i++) {
                BooleanSetting bsxx = mbs.settings.get(i);
                boolean on = bsxx.get();
                float ox = boxX + 2.0F;
                float ow = boxW - 4.0F;
                float oh = 13.0F;
                String hk = System.identityHashCode(mbs) + "_b_" + i;
                Animation2 hov = optHoverAnim(hk);
                hov.update();
                boolean isHov = mbs.opened && isHovered(mouseX, mouseY, ox, oy, ow, oh);
                hov.run(isHov ? 1.0 : 0.0, 0.18, Easings.CUBIC_OUT);
                float hv = hov.get();
                Animation2 enAnim = optHoverAnim(hk + "_en");
                enAnim.update();
                enAnim.run(on ? 1.0 : 0.0, 0.2, Easings.CUBIC_OUT);
                float env = enAnim.get();
                int offCol =
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (125.0F * listAlpha)),
                                ColorUtil.replAlpha(-1, (int) (255.0F * listAlpha)),
                                hv);
                int optCol =
                        ColorUtil.overCol(
                                offCol,
                                ColorUtil.replAlpha(accent, (int) (255.0F * listAlpha)),
                                env);
                r.pushClipRect(boxX, boxY, boxW, boxH);
                r.text(
                        FontRegistry.MONTSERRAT,
                        ox + 5.0F - 1.0F,
                        oy + oh / 2.0F + 3.0F,
                        12.5F,
                        bsxx.name,
                        optCol);
                r.popClipRect();
                oy += 14.5F;
            }
        }

        float extra = 2.0F + optionsH;
        return 13.0F + extra * ev;
    }

    private static String formatSlider(SliderSetting ss) {
        if (ss.percent) {
            return String.format("%.0f%%", ss.current);
        } else if (ss.increment >= 1.0) {
            return String.valueOf((int) Math.round(ss.current));
        } else {
            int d = Math.max(1, (int) Math.ceil(-Math.log10(ss.increment)));
            return String.format("%." + d + "f", ss.current);
        }
    }

    private static float renderSlider(
            Renderer2D r,
            SliderSetting ss,
            float x,
            float y,
            float w,
            int mouseX,
            int mouseY,
            float alpha) {
        int mainColor =
                ColorUtil.replAlpha(
                        Renderer2D.ColorUtil.getMainColor(1, 1), (int) (255.0F * alpha));
        if (ss == ClickGui.cornerHud && ClickGui.hudCornerOverflow
                || ss == ClickGui.cornerGui && ClickGui.guiCornerOverflow) {
            mainColor = ColorUtil.getColor(255, 60, 60, (int) (255.0F * alpha));
        }

        r.text(
                FontRegistry.MONTSERRAT,
                x + 3.0F,
                y + 6.5F + 3.25F,
                13.0F,
                ss.name,
                ColorUtil.replAlpha(-1, alpha));
        float sw = 90.0F;
        float sx = x + w - sw - 3.0F;
        float sy = y + 6.5F - 2.25F;
        float sh = 4.5F;
        Animation2 sa = GuiScreen.getSliderAnimation(ss);
        float tp = (float) ((ss.current - ss.minimum) / (ss.maximum - ss.minimum));
        sa.update();
        sa.run(tp, 0.2, Easings.CUBIC_OUT);
        float prog = (float) sa.getValue();
        float pw = sw * prog;
        r.rect(sx, sy, sw, sh, 1.25F, ColorUtil.replAlpha(-1, (int) (15.0F * alpha)));
        r.gradient(
                sx + 0.5F,
                sy + 0.3F,
                Math.max(0.0F, pw - 1.0F),
                sh - 0.6F,
                1.25F,
                ColorUtil.replAlpha(mainColor, alpha),
                ColorUtil.replAlpha(mainColor, (int) (85.0F * alpha)),
                ColorUtil.replAlpha(mainColor, (int) (85.0F * alpha)),
                ColorUtil.replAlpha(mainColor, alpha));
        r.rect(
                sx + Math.max(0.0F, pw - 4.0F),
                sy - 0.75F,
                6.0F,
                6.0F,
                4.0F,
                ColorUtil.replAlpha(-1, (int) (255.0F * alpha)));
        String vt;
        if (ss.editing && GuiScreen.editingSliderSetting == ss) {
            boolean blink = System.currentTimeMillis() / 500L % 2L == 0L;
            vt = ss.editBuffer + (blink ? "_" : "");
        } else if (ss.percent) {
            vt = String.format("%.0f%%", ss.current);
        } else if (ss.increment >= 1.0) {
            vt = String.valueOf((int) Math.round(ss.current));
        } else {
            int d = Math.max(1, (int) Math.ceil(-Math.log10(ss.increment)));
            vt = String.format("%." + d + "f", ss.current);
        }

        float vtw = r.measureText(FontRegistry.MONTSERRAT, vt, 13.0F).width;
        float valueY = y + 6.5F + 3.25F;
        int[] valueGrad =
                new int[] {
                    ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), alpha),
                    ColorUtil.replAlpha(
                            Renderer2D.ColorUtil.getClientColor(), (int) (200.0F * alpha))
                };
        if (ss.editing && GuiScreen.editingSliderSetting == ss) {
            r.text(FontRegistry.MONTSERRAT, sx - 6.0F - vtw, valueY, 13.0F, vt, valueGrad);
        } else {
            AnimatedText.draw(
                    r,
                    FontRegistry.MONTSERRAT,
                    "cgds_" + System.identityHashCode(ss),
                    vt,
                    sx - 6.0F,
                    valueY,
                    13.0F,
                    valueGrad,
                    2);
        }

        return 13.0F;
    }

    public static boolean handleClick(
            Renderer2D r,
            Setting<?> setting,
            float x,
            float y,
            float w,
            int mouseX,
            int mouseY,
            int button) {
        if (setting.hidden.get()) {
            return false;
        } else if (setting instanceof ModeSetting ms) {
            String value = ms.get();
            List<String> options = modeOptions(ms);
            float wCollapsed = collapsedBoxW(r, value);
            float wExpanded = expandedBoxW(r, value, options);
            boolean opened = ms.opened;
            float boxW = opened ? wExpanded : wCollapsed;
            float headH = 13.0F;
            float boxX = x + w - boxW - 3.0F;
            float boxY = y + 0.0F;
            if (isHovered(mouseX, mouseY, boxX, boxY, boxW, headH)) {
                ms.opened = !ms.opened;
                return true;
            } else {
                if (opened) {
                    float oy = boxY + headH + 2.0F;

                    for (int i = 0; i < options.size(); i++) {
                        if (isHovered(mouseX, mouseY, boxX + 2.0F, oy, boxW - 4.0F, 13.0F)) {
                            ms.currentMode = options.get(i);
                            ms.index = ms.modes.indexOf(ms.currentMode);
                            ms.opened = false;
                            saveConfig();
                            return true;
                        }

                        oy += 14.5F;
                    }

                    ms.opened = false;
                }

                return true;
            }
        } else if (!(setting instanceof MultiBooleanSetting mbs)) {
            if (setting instanceof SliderSetting ss) {
                String value = formatSlider(ss);
                float vw = r.measureText(FontRegistry.MONTSERRAT, value, 13.0F).width;
                float trackX = x + w - 90.0F - 3.0F;
                float trackW = 90.0F;
                float trackY = y + 6.5F - 2.25F;
                float valX = trackX - 6.0F - vw;
                if (isHovered(mouseX, mouseY, valX - 3.0F, y, vw + 8.0F, 13.0F)) {
                    if (button == 1) {
                        ss.current = ss.getDefault();
                        saveConfig();
                        return true;
                    } else {
                        CompactGuiMouseClickedSetting.beginSliderEdit(ss);
                        return true;
                    }
                } else if (isHovered(mouseX, mouseY, trackX, trackY - 3.0F, trackW, 10.5F)) {
                    if (ss.editing) {
                        CompactGuiMouseClickedSetting.commitSliderEdit(ss);
                    }

                    CompactGuiScreen.freezeScale();
                    GuiScreen.activeSliderSetting = ss;
                    GuiScreen.sliderX = trackX;
                    GuiScreen.sliderY = trackY;
                    GuiScreen.sliderWidth = trackW;
                    float progress = (mouseX - trackX) / trackW;
                    progress = Math.max(0.0F, Math.min(1.0F, progress));
                    double raw = ss.minimum + (ss.maximum - ss.minimum) * progress;
                    ss.current =
                            Math.round((raw - ss.minimum) / ss.increment) * ss.increment
                                    + ss.minimum;
                    ss.current = Math.max(ss.minimum, Math.min(ss.maximum, ss.current));
                    saveConfig();
                    return true;
                } else {
                    return true;
                }
            } else {
                return CompactGuiMouseClickedSetting.handleSettingClick(
                        r, setting, x, y, w, mouseX, mouseY, button);
            }
        } else {
            int enabledCount = 0;

            for (BooleanSetting bs : mbs.settings) {
                if (bs.get()) {
                    enabledCount++;
                }
            }

            String value = enabledCount + "/" + mbs.settings.size();
            float wCollapsed = collapsedBoxW(r, value) + 45.0F;
            float wExpanded = Math.max(multiExpandedBoxW(r, mbs, value), wCollapsed);
            boolean opened = mbs.opened;
            float boxW = opened ? wExpanded : wCollapsed;
            float headH = 13.0F;
            float boxX = x + w - boxW - 3.0F;
            float boxY = y + 0.0F;
            if (isHovered(mouseX, mouseY, boxX, boxY, boxW, headH)) {
                mbs.opened = !mbs.opened;
                return true;
            } else {
                if (opened) {
                    float oy = boxY + headH + 2.0F;

                    for (int i = 0; i < mbs.settings.size(); i++) {
                        if (isHovered(mouseX, mouseY, boxX + 2.0F, oy, boxW - 4.0F, 13.0F)) {
                            BooleanSetting bsx = mbs.settings.get(i);
                            bsx.set(!bsx.get());
                            saveConfig();
                            return true;
                        }

                        oy += 14.5F;
                    }

                    mbs.opened = false;
                }

                return true;
            }
        }
    }

    public static float dropdownHeight(Renderer2D renderer, Setting<?> setting) {
        if (setting instanceof ModeSetting ms) {
            Animation2 a = expandAnim(ms);
            int optCount = modeOptions(ms).size();
            float extra = 2.0F + optCount * 14.5F;
            return 13.0F + extra * a.get() + 3.0F;
        } else if (setting instanceof MultiBooleanSetting mbs) {
            Animation2 a = expandAnim(mbs);
            float extra = 2.0F + mbs.settings.size() * 14.5F;
            return 13.0F + extra * a.get() + 3.0F;
        } else {
            return 0.0F;
        }
    }

    public static float renderDropdown(
            Renderer2D renderer,
            Setting<?> setting,
            float x,
            float y,
            float width,
            int mouseX,
            int mouseY,
            float alpha) {
        if (setting instanceof ModeSetting ms) {
            return renderMode(renderer, ms, x, y, width, mouseX, mouseY, alpha);
        } else {
            return setting instanceof MultiBooleanSetting mbs
                    ? renderMulti(renderer, mbs, x, y, width, mouseX, mouseY, alpha)
                    : 0.0F;
        }
    }

    public static boolean handleDropdownClick(
            Renderer2D renderer,
            Setting<?> setting,
            float x,
            float y,
            float width,
            int mouseX,
            int mouseY,
            int button) {
        return !(setting instanceof ModeSetting) && !(setting instanceof MultiBooleanSetting)
                ? false
                : handleClick(renderer, setting, x, y, width, mouseX, mouseY, button);
    }

    private static void saveConfig() {
        if (Diadlo.get != null && Diadlo.get.configManager != null) {
            Diadlo.get.configManager.autoSave();
        }
    }

    public static void scrollSlider(SliderSetting ss, double dir) {
        double step = ss.increment * (dir > 0.0 ? 1 : -1);
        double v = ss.current + step;
        v = Math.round((v - ss.minimum) / ss.increment) * ss.increment + ss.minimum;
        v = Math.max(ss.minimum, Math.min(ss.maximum, v));
        if (v != ss.current) {
            ss.current = v;
            SoundUtil.playUi("slider", 0.12F, 45L);
            saveConfig();
        }
    }

    public static boolean handleScroll(
            Renderer2D r,
            Setting<?> setting,
            float x,
            float y,
            float w,
            int mouseX,
            int mouseY,
            double amount) {
        if (setting.hidden.get()) {
            return false;
        } else if (setting instanceof SliderSetting ss) {
            if (isHovered(mouseX, mouseY, x, y, w, 13.0F)) {
                scrollSlider(ss, amount);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}
