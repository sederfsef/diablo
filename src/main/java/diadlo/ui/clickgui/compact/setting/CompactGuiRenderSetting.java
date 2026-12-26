package diadlo.ui.clickgui.compact.setting;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

import diadlo.module.Theme;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.NoneSetting;
import diadlo.module.api.setting.impl.RangeSliderSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.module.api.setting.impl.ThemeSetting;
import diadlo.module.api.setting.impl.TitleSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.ui.clickgui.compact.client.CompactGuiRenderClientSetting;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.AnimatedText;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;

import java.awt.Color;
import java.util.HashMap;

@Environment(EnvType.CLIENT)
public class CompactGuiRenderSetting {
    public static HashMap<String, Animation2> modeAnimations = new HashMap<>();
    public static HashMap<String, Animation2> multiBoolAnimations = new HashMap<>();
    private static final Identifier HUE_TEXTURE = Identifier.of("diadlo", "textures/gui/hue.png");
    public static final float C_HUE_PREVIEW_H = 10.0F;
    public static final float C_HUE_CONTENT_TOP = 14.0F;
    public static final float C_HUE_BAR_H = 5.0F;
    public static final float C_HUE_BAR_GAP = 6.0F;
    public static final float C_HUE_BOTTOM = 4.0F;
    public static final int C_HUE_BAR_COUNT = 4;
    private static final HashMap<String, Float> scrollOffsets = new HashMap<>();
    private static final HashMap<String, Long> scrollUpdateTimes = new HashMap<>();
    private static final HashMap<String, Long> scrollVisibleTimes = new HashMap<>();
    private static final float SCROLL_SPEED = 22.0F;
    private static final float SCROLL_GAP = 12.0F;
    private static final long SCROLL_DELAY = 1200L;
    private static final float LF = 13.0F;
    private static final float CF = 12.0F;
    private static final float VF = 12.0F;
    private static final float PAD = 3.0F;
    private static final float CHIP_H = 12.0F;
    private static final float CHIP_PAD = 3.0F;
    private static final float CHIP_GAP = 4.0F;

    public static float hueExpandedExtra() {
        float total = 56.0F;
        return total - 10.0F;
    }

    public static float hueBarY(float ry, int i) {
        return ry + 14.0F + i * 11.0F;
    }

    private static String formatOne(double value, double increment, boolean percent) {
        if (percent) {
            return String.format("%.0f%%", value);
        } else if (increment >= 1.0) {
            return String.valueOf((int) Math.round(value));
        } else {
            int d = Math.max(1, (int) Math.ceil(-Math.log10(increment)));
            return String.format("%." + d + "f", value);
        }
    }

    private static String formatRange(RangeSliderSetting s) {
        return formatOne(s.valueFrom, s.increment, s.percent)
                + " - "
                + formatOne(s.valueTo, s.increment, s.percent);
    }

    private static float getScrollOffset(String key, float textWidth, float areaWidth, long now) {
        float maxScroll = Math.max(0.0F, textWidth - areaWidth);
        if (maxScroll <= 0.0F) {
            return 0.0F;
        } else {
            if (!scrollVisibleTimes.containsKey(key)) {
                scrollVisibleTimes.put(key, now);
            }

            if (!scrollUpdateTimes.containsKey(key)) {
                scrollUpdateTimes.put(key, now);
            }

            if (!scrollOffsets.containsKey(key)) {
                scrollOffsets.put(key, 0.0F);
            }

            long visibleTime = scrollVisibleTimes.get(key);
            long lastUpdate = scrollUpdateTimes.get(key);
            float offset = scrollOffsets.get(key);
            float delta = (float) (now - lastUpdate) / 750.0F;
            scrollUpdateTimes.put(key, now);
            float cycleWidth = textWidth + 12.0F;
            if (now - visibleTime >= 1200L) {
                offset += delta * 22.0F;
                if (offset >= cycleWidth) {
                    offset -= cycleWidth;
                }
            }

            scrollOffsets.put(key, offset);
            return offset;
        }
    }

    public static void renderScrollingText(
            Renderer2D r,
            String key,
            String text,
            float textX,
            float textY,
            float fontSize,
            int color,
            float areaX,
            float areaWidth,
            float areaHeight) {
        float textWidth = r.measureText(FontRegistry.SF_MEDIUM, text, fontSize).width;
        float maxScroll = Math.max(0.0F, textWidth - areaWidth);
        long now = System.currentTimeMillis();
        r.pushClipRect(
                (int) areaX, (int) (textY - fontSize + 2.0F), (int) areaWidth, (int) areaHeight);
        if (maxScroll > 0.0F) {
            float offset = getScrollOffset(key, textWidth, areaWidth, now);
            float cycleWidth = textWidth + 12.0F;
            r.text(FontRegistry.SF_MEDIUM, textX - offset, textY, fontSize, text, color);
            r.text(
                    FontRegistry.SF_MEDIUM,
                    textX - offset + cycleWidth,
                    textY,
                    fontSize,
                    text,
                    color);
        } else {
            scrollOffsets.remove(key);
            scrollUpdateTimes.remove(key);
            scrollVisibleTimes.remove(key);
            r.text(FontRegistry.SF_MEDIUM, textX, textY, fontSize, text, color);
        }

        r.popClipRect();
    }

    public static void renderScrollingText(
            Renderer2D r,
            FontObject font,
            String key,
            String text,
            float textX,
            float textY,
            float fontSize,
            int color,
            float areaX,
            float areaWidth,
            float areaHeight) {
        float textWidth = r.measureText(font, text, fontSize).width;
        float maxScroll = Math.max(0.0F, textWidth - areaWidth);
        long now = System.currentTimeMillis();
        r.pushClipRect(
                (int) areaX, (int) (textY - fontSize + 2.0F), (int) areaWidth, (int) areaHeight);
        if (maxScroll > 0.0F) {
            float offset = getScrollOffset(key, textWidth, areaWidth, now);
            float cycleWidth = textWidth + 12.0F;
            r.text(font, textX - offset, textY, fontSize, text, color);
            r.text(font, textX - offset + cycleWidth, textY, fontSize, text, color);
        } else {
            scrollOffsets.remove(key);
            scrollUpdateTimes.remove(key);
            scrollVisibleTimes.remove(key);
            r.text(font, textX, textY, fontSize, text, color);
        }

        r.popClipRect();
    }

    public static float getSettingHeight(Renderer2D r, Setting<?> setting) {
        return getSettingHeight(r, setting, 135.0F);
    }

    public static float getSettingHeight(Renderer2D r, Setting<?> setting, float w) {
        if (setting.hidden.get()) {
            return 0.0F;
        } else if (setting instanceof NoneSetting) {
            return ((NoneSetting) setting).get();
        } else if (setting instanceof TitleSetting) {
            return 12.0F;
        } else if (setting instanceof BooleanSetting) {
            return 15.0F;
        } else if (setting instanceof SliderSetting) {
            return 23.0F;
        } else if (setting instanceof RangeSliderSetting) {
            return 14.0F;
        } else if (setting instanceof BindSettings) {
            return 13.0F;
        } else if (setting instanceof StringSetting) {
            return 31.0F;
        } else if (setting instanceof HueSetting hs) {
            float base = 10.0F;
            float ot = hs.openAnimation.get();
            return base + hueExpandedExtra() * ot + 5.0F;
        } else if (setting instanceof ModeSetting ms) {
            return CompactGuiRenderClientSetting.dropdownHeight(r, ms);
        } else if (setting instanceof MultiBooleanSetting mbs) {
            return CompactGuiRenderClientSetting.dropdownHeight(r, mbs);
        } else if (setting instanceof ThemeSetting ts) {
            float cx = 3.0F;
            float cy = 11.0F;
            float bs = 8.0F;
            float sp = 3.0F;

            for (Theme t : ts.themes) {
                if (cx + bs > w) {
                    cx = 3.0F;
                    cy += bs + sp;
                }

                cx += bs + sp;
            }

            return cy + bs + 3.0F;
        } else {
            return 0.0F;
        }
    }

    public static float renderSetting(
            Renderer2D r,
            Setting<?> setting,
            float x,
            float y,
            float w,
            int mouseX,
            int mouseY,
            int outlineColor,
            int mainColor,
            int mainColor6,
            int mainColor40,
            int textColor,
            float alpha) {
        if (setting.hidden.get()) {
            return 0.0F;
        } else {
            r.pushAlpha(alpha);
            float h = 0.0F;
            if (setting instanceof NoneSetting) {
                h = ((NoneSetting) setting).get();
            } else if (setting instanceof TitleSetting ts) {
                float tw =
                        r.measureText(FontRegistry.MONTSERRAT, ts.name, 17.0F, -0.3F).width + 3.0F;
                float tx = x + w / 2.0F;
                float ty = y + 7.5F;
                float ly = ty - 0.5F;
                float gap = 4.0F;
                float lx1 = x + 3.0F;
                float lw1 = w / 2.0F - tw / 2.0F - gap - 3.0F;
                if (lw1 > 0.0F) {
                    r.rect(
                            lx1,
                            ly,
                            lw1,
                            1.25F,
                            2.0F,
                            ColorUtil.replAlpha(
                                    Renderer2D.ColorUtil.getClientColor(), (int) (alpha * 195.0F)));
                }

                float rx2 = tx + tw / 2.0F + gap;
                float rw2 = x + w - 3.0F - rx2;
                if (rw2 > 0.0F) {
                    r.rect(
                            rx2,
                            ly,
                            rw2,
                            1.25F,
                            2.0F,
                            ColorUtil.replAlpha(
                                    Renderer2D.ColorUtil.getClientColor(), (int) (alpha * 195.0F)));
                }

                r.textCenter(
                        FontRegistry.MONTSERRAT,
                        tx,
                        ty + 2.0F,
                        17.0F,
                        ts.name,
                        ColorUtil.replAlpha(-1, (int) (alpha * 225.0F)),
                        -0.3F);
                h = 10.0F;
            } else if (setting instanceof BooleanSetting bs) {
                boolean val = bs.get();
                float cs = 9.5F;
                float cbx = x + 3.0F;
                float cby = y + 3.0F;
                bs.anim.update();
                bs.anim.run(val ? 1.0 : 0.0, 0.2F, Easings.SINE_OUT, true);
                float anim = bs.anim.get();
                int boxBg =
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (20.0F * alpha)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor(),
                                        (int) (80.0F * alpha)),
                                anim);
                int boxBg2 =
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (15.0F * alpha)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor(),
                                        (int) (65.0F * alpha)),
                                anim);
                r.rect(cbx, cby, cs, cs, 3.0F, boxBg);
                r.rectOutline(cbx, cby, cs, cs, 4.0F, boxBg2, 0.25F);
                if (anim > 0.01F) {
                    float ca = Math.min(1.0F, anim * 1.5F);
                    int cc = ColorUtil.replAlpha(-1, (int) (255.0F * ca * alpha));
                    float cx = cbx + 2.0F;
                    float cy = cby + cs / 2.0F;
                    float s = cs * 0.25F * anim;
                    r.text(FontRegistry.VESENCE, cx, cy + 1.5F, 11.0F, "Y", cc);
                }

                float tsx = cbx + cs + 3.0F;
                float taw = x + w - tsx - 3.0F;
                renderScrollingText(
                        r,
                        FontRegistry.MONTSERRAT,
                        "compact_bool_" + setting.name,
                        setting.name,
                        tsx,
                        y + 10.0F,
                        13.0F,
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (100.0F * alpha)),
                                ColorUtil.replAlpha(-1, alpha),
                                anim),
                        tsx,
                        taw,
                        17.0F);
                h = 11.0F;
            } else if (setting instanceof SliderSetting ss) {
                float sw = w - 6.0F;
                float sy = y + 13.5F;
                float sh = 4.5F;
                Animation2 sa = GuiScreen.getSliderAnimation(ss);
                float tp = (float) ((ss.current - ss.minimum) / (ss.maximum - ss.minimum));
                sa.update();
                sa.run(tp, 0.2, Easings.CUBIC_OUT);
                float prog = (float) sa.getValue();
                float pw = sw * prog;
                r.rect(x + 3.0F, sy, sw, sh, 1.25F, ColorUtil.replAlpha(-1, (int) (15.0F * alpha)));
                r.gradient(
                        x + 3.0F + 0.5F,
                        sy + 0.3F,
                        Math.max(0.0F, pw - 1.0F),
                        sh - 0.6F,
                        1.25F,
                        ColorUtil.replAlpha(mainColor, alpha),
                        ColorUtil.replAlpha(mainColor, (int) (85.0F * alpha)),
                        ColorUtil.replAlpha(mainColor, (int) (85.0F * alpha)),
                        ColorUtil.replAlpha(mainColor, alpha));
                r.rect(
                        x + 3.0F + Math.max(0.0F, pw - 4.0F),
                        sy - 0.75F,
                        6.0F,
                        6.0F,
                        4.0F,
                        ColorUtil.replAlpha(-1, (int) (255.0F * alpha)));
                String vt;
                if (ss.editing) {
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
                float staw = w - vtw - 10.0F;
                renderScrollingText(
                        r,
                        FontRegistry.MONTSERRAT,
                        "compact_slider_" + setting.name,
                        setting.name,
                        x + 3.0F,
                        y + 7.5F,
                        13.0F,
                        ColorUtil.replAlpha(-1, alpha),
                        x + 3.0F,
                        staw,
                        17.0F);
                int[] sliderValueGrad =
                        new int[] {
                            ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), alpha),
                            ColorUtil.replAlpha(
                                    Renderer2D.ColorUtil.getClientColor(), (int) (200.0F * alpha))
                        };
                if (ss.editing) {
                    r.text(
                            FontRegistry.MONTSERRAT,
                            x + w - vtw - 3.0F,
                            y + 7.5F,
                            13.0F,
                            vt,
                            sliderValueGrad);
                } else {
                    AnimatedText.draw(
                            r,
                            FontRegistry.MONTSERRAT,
                            "ds_" + System.identityHashCode(ss),
                            vt,
                            x + w - 3.0F,
                            y + 7.5F,
                            13.0F,
                            sliderValueGrad,
                            2);
                }

                h = 12.0F;
            } else if (setting instanceof RangeSliderSetting rs) {
                float swx = w - 6.0F;
                float syx = y + 11.0F;
                float shx = 2.5F;
                double span = rs.maximum - rs.minimum;
                float fromProg = (float) ((rs.valueFrom - rs.minimum) / span);
                float toProg = (float) ((rs.valueTo - rs.minimum) / span);
                float fromX = x + 3.0F + swx * fromProg;
                float toX = x + 3.0F + swx * toProg;
                r.rect(
                        x + 3.0F,
                        syx,
                        swx,
                        shx,
                        1.5F,
                        ColorUtil.replAlpha(-1, (int) (15.0F * alpha)));
                r.gradient(
                        fromX,
                        syx + 0.3F,
                        Math.max(0.0F, toX - fromX),
                        shx - 0.6F,
                        1.5F,
                        ColorUtil.replAlpha(mainColor, alpha),
                        ColorUtil.replAlpha(mainColor, (int) (85.0F * alpha)),
                        ColorUtil.replAlpha(mainColor, (int) (85.0F * alpha)),
                        ColorUtil.replAlpha(mainColor, alpha));
                r.rect(
                        fromX - 1.75F,
                        syx - 0.5F,
                        3.5F,
                        3.5F,
                        1.5F,
                        ColorUtil.replAlpha(-1, (int) (255.0F * alpha)));
                r.rect(
                        toX - 1.75F,
                        syx - 0.5F,
                        3.5F,
                        3.5F,
                        1.5F,
                        ColorUtil.replAlpha(-1, (int) (255.0F * alpha)));
                String vtx = formatRange(rs);
                float vtw = r.measureText(FontRegistry.SF_MEDIUM, vtx, 12.0F).width;
                float staw = w - vtw - 10.0F;
                renderScrollingText(
                        r,
                        "compact_range_" + setting.name,
                        setting.name,
                        x + 3.0F,
                        y + 7.0F,
                        13.0F,
                        ColorUtil.replAlpha(-1, alpha),
                        x + 3.0F,
                        staw,
                        17.0F);
                r.text(
                        FontRegistry.SF_MEDIUM,
                        x + w - vtw - 3.0F,
                        y + 7.0F,
                        12.0F,
                        vtx,
                        ColorUtil.replAlpha(Renderer2D.ColorUtil.getClientColor(), alpha));
                h = 12.0F;
            } else if (setting instanceof ModeSetting ms) {
                h =
                        CompactGuiRenderClientSetting.renderDropdown(
                                r, ms, x, y, w, mouseX, mouseY, 1.0F);
            } else if (setting instanceof BindSettings bs) {
                String dn = setting.name != null && !setting.name.isEmpty() ? setting.name : "KEY";
                String kt = bs.active ? "..." : bs.label();
                float ktw = r.measureText(FontRegistry.MONTSERRAT, kt, 12.0F).width;
                float maxBw = (w - 6.0F) * 0.65F;
                float bw = Math.min(ktw + 7.0F, maxBw);
                float bx = x + w - bw - 3.0F;
                r.rect(
                        bx,
                        y + 0.75F,
                        bw,
                        11.0F,
                        2.5F,
                        ColorUtil.replAlpha(-1, (int) (15.0F * alpha)));
                r.pushClipRect((int) (bx + 2.0F), (int) (y - 1.0F), (int) (bw - 4.0F), 14);
                r.textRight(
                        FontRegistry.MONTSERRAT,
                        bx + bw - 3.5F,
                        y + 8.85F,
                        12.0F,
                        kt,
                        kt.contains("NONE")
                                ? ColorUtil.replAlpha(-1, (int) (100.0F * alpha))
                                : ColorUtil.replAlpha(-1, (int) (255.0F * alpha)));
                r.popClipRect();
                renderScrollingText(
                        r,
                        FontRegistry.MONTSERRAT,
                        "compact_bind_" + setting.name,
                        dn,
                        x + 3.0F,
                        y + 9.0F,
                        13.0F,
                        ColorUtil.replAlpha(-1, (int) (255.0F * alpha)),
                        x + 3.0F,
                        bx - x - 3.0F - 2.0F,
                        17.0F);
                h = 13.0F;
            } else if (setting instanceof StringSetting sts) {
                float fw = w - 6.0F;
                float fy = y + 16.5F;
                float fh = 13.5F;
                boolean active = GuiScreen.activeStringSetting == sts && sts.active;
                sts.activeAnim.update();
                sts.activeAnim.run(active ? 1.0 : 0.0, 0.25, Easings.CUBIC_OUT, true);
                float activeT = sts.activeAnim.get();
                int greyText = ColorUtil.getColor(135, 135, 135);
                int textCol = ColorUtil.replAlpha(ColorUtil.overCol(greyText, -1, activeT), alpha);
                String input = sts.input;
                int len = input.length();
                if (len > sts.lastRenderedLength) {
                    sts.charAnim.run(0.0, 1.0E-9);
                    sts.charAnim.run(1.0, 0.22, Easings.CUBIC_OUT);
                }

                sts.lastRenderedLength = len;
                sts.charAnim.update();
                float charT = sts.charAnim.get();
                r.text(
                        FontRegistry.MONTSERRAT,
                        x + 3.0F,
                        y + 9.5F,
                        13.0F,
                        setting.name,
                        ColorUtil.replAlpha(-1, alpha));
                r.rect(
                        x + 3.0F,
                        fy,
                        fw,
                        fh,
                        3.0F,
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (8.0F * alpha)),
                                ColorUtil.replAlpha(-1, (int) (14.0F * alpha)),
                                sts.activeAnim.get()));
                r.rectOutline(
                        x + 3.0F,
                        fy,
                        fw,
                        fh,
                        4.0F,
                        ColorUtil.overCol(
                                ColorUtil.replAlpha(-1, (int) (10.0F * alpha)),
                                ColorUtil.replAlpha(-1, (int) (16.0F * alpha)),
                                sts.activeAnim.get()),
                        0.5F);
                float txx = x + 3.0F + 3.0F;
                float tyx = fy + 9.0F;
                float cx = txx + 1.0F;
                float maxX = x + 3.0F + fw - 3.0F;

                for (int i = 0; i < input.length(); i++) {
                    char c = input.charAt(i);
                    String cs = String.valueOf(c);
                    float cw = r.measureText(FontRegistry.MONTSERRAT, cs, 11.5F).width;
                    if (cx + cw > maxX) {
                        break;
                    }

                    boolean lastChar = i == input.length() - 1;
                    int charColor =
                            lastChar
                                    ? ColorUtil.replAlpha(
                                            textCol, (int) (ColorUtil.getAlpha(textCol) * charT))
                                    : textCol;
                    r.text(FontRegistry.MONTSERRAT, cx, tyx, 11.5F, cs, charColor);
                    cx += lastChar ? cw * charT : cw;
                }

                if (active) {
                    boolean show = System.currentTimeMillis() / 500L % 2L == 0L;
                    if (show) {
                        r.text(
                                FontRegistry.MONTSERRAT,
                                cx + 1.0F,
                                tyx,
                                11.5F,
                                "_",
                                ColorUtil.replAlpha(-1, alpha));
                    }
                }

                h = 18.0F;
            } else if (setting instanceof HueSetting hs) {
                hs.openAnimation.update();
                hs.openAnimation.run(hs.opened ? 1.0 : 0.0, 0.3, Easings.CUBIC_OUT);
                float ot = hs.openAnimation.get();
                r.text(
                        FontRegistry.MONTSERRAT,
                        x + 3.0F,
                        y + 10.5F,
                        13.0F,
                        setting.name,
                        ColorUtil.replAlpha(-1, alpha));
                float bs2 = 9.0F;
                float bx = x + w - bs2 - 3.0F;
                r.rect(
                        bx,
                        y + 4.0F,
                        bs2,
                        bs2,
                        2.5F,
                        Renderer2D.ColorUtil.replAlpha(
                                hs.getColor().getRGB(), (int) (255.0F * alpha)));
                r.pushScale(hs.openAnimation.get(), x + w / 2.0F, y + h / 2.0F);
                h = 10.0F;
                if (ot > 0.01F) {
                    r.pushAlpha(ot);
                    float barX = x + 3.0F;
                    float barW = w - 6.0F;
                    float rounding = 2.5F;
                    float ch = hs.getHue();
                    int whiteBg = ColorUtil.getColor(255, 255, 255, (int) (12.0F * alpha));
                    int fullColor = Color.getHSBColor(ch, hs.saturation, hs.brightness).getRGB();
                    float b0 = hueBarY(y, 0) + 5.0F;
                    r.rect(barX, b0, barW, 5.0F, rounding, whiteBg);
                    r.drawImage(
                            HUE_TEXTURE,
                            barX,
                            b0,
                            barW,
                            5.0F,
                            ColorUtil.replAlpha(-1, (int) (255.0F * alpha)),
                            false,
                            rounding);
                    drawBarHandle(r, barX, b0, barW, 5.0F, ch, alpha);
                    float b1 = hueBarY(y, 1) + 5.0F;
                    r.rect(barX, b1, barW, 5.0F, rounding, whiteBg);
                    int satL = Color.getHSBColor(ch, 0.0F, hs.brightness).getRGB();
                    int satR = Color.getHSBColor(ch, 1.0F, hs.brightness).getRGB();
                    r.gradient(
                            barX,
                            b1,
                            barW,
                            5.0F,
                            rounding,
                            ColorUtil.replAlpha(satL, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(satR, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(satR, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(satL, (int) (255.0F * alpha)));
                    drawBarHandle(r, barX, b1, barW, 5.0F, hs.saturation, alpha);
                    float b2 = hueBarY(y, 2) + 5.0F;
                    r.rect(barX, b2, barW, 5.0F, rounding, whiteBg);
                    int brL = Color.getHSBColor(ch, hs.saturation, 0.0F).getRGB();
                    int brR = Color.getHSBColor(ch, hs.saturation, 1.0F).getRGB();
                    r.gradient(
                            barX,
                            b2,
                            barW,
                            5.0F,
                            rounding,
                            ColorUtil.replAlpha(brL, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(brR, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(brR, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(brL, (int) (255.0F * alpha)));
                    drawBarHandle(r, barX, b2, barW, 5.0F, hs.brightness, alpha);
                    float b3 = hueBarY(y, 3) + 5.0F;
                    r.rect(barX, b3, barW, 5.0F, rounding, whiteBg);
                    r.gradient(
                            barX,
                            b3,
                            barW,
                            5.0F,
                            rounding,
                            ColorUtil.replAlpha(fullColor, 0),
                            ColorUtil.replAlpha(fullColor, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(fullColor, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(fullColor, 0));
                    drawBarHandle(r, barX, b3, barW, 5.0F, hs.alpha, alpha);
                    r.popAlpha();
                    h += hueExpandedExtra() * ot;
                }

                r.popScale();
            } else if (setting instanceof MultiBooleanSetting mbs) {
                h =
                        CompactGuiRenderClientSetting.renderDropdown(
                                r, mbs, x, y, w, mouseX, mouseY, 1.0F);
            } else if (setting instanceof ThemeSetting ts) {
                r.text(
                        FontRegistry.SF_MEDIUM,
                        x + 3.0F,
                        y + 7.0F,
                        13.0F,
                        setting.name,
                        ColorUtil.replAlpha(-1, alpha));
                float cx = x + 3.0F;
                float cy = y + 13.0F;
                float bs = 8.0F;
                float sp = 3.0F;
                Theme sel = ts.get();

                for (Theme theme : ts.themes) {
                    if (cx + bs > x + w) {
                        cx = x + 3.0F;
                        cy += bs + sp;
                    }

                    boolean isSel = theme == sel;
                    Animation2 ta = ts.themeAnimations.get(theme);
                    if (ta != null) {
                        ta.update();
                        ta.run(isSel ? 1.0 : 0.0, 0.5, Easings.BACK_OUT, true);
                    }

                    if (ta != null) {
                        ta.get();
                    } else {
                        float var121 = isSel ? 1.0F : 0.0F;
                    }

                    int tc = theme.getMain().getRGB();
                    r.gradient(
                            cx,
                            cy,
                            bs,
                            bs,
                            2.5F,
                            ColorUtil.replAlpha(tc, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(tc, (int) (255.0F * alpha)),
                            ColorUtil.replAlpha(tc, (int) (205.0F * alpha)),
                            ColorUtil.replAlpha(tc, (int) (205.0F * alpha)));
                    cx += bs + sp;
                }

                h = cy - y + bs;
            }

            r.popAlpha();
            return h;
        }
    }

    private static void drawBarHandle(
            Renderer2D r, float barX, float barY, float barW, float barH, float t, float alpha) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        float handleSize = barH + 2.0F;
        float hx = barX + t * barW - handleSize / 2.0F;
        hx = Math.max(barX - 1.0F, Math.min(barX + barW - handleSize + 1.0F, hx));
        float hy = barY + (barH - handleSize) / 2.0F;
        r.rect(
                hx,
                hy,
                handleSize,
                handleSize,
                handleSize / 2.0F,
                ColorUtil.replAlpha(-1, (int) (255.0F * alpha)));
        r.rectOutline(
                hx,
                hy,
                handleSize,
                handleSize,
                handleSize / 2.0F,
                ColorUtil.getColor(0, (int) (60.0F * alpha)),
                1.0F);
    }
}
