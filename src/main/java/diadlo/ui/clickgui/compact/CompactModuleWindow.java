package diadlo.ui.clickgui.compact;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.module.api.Module;
import diadlo.module.api.setting.Setting;
import diadlo.module.impl.misc.ClickGui;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.compact.setting.CompactGuiMouseClickedSetting;
import diadlo.ui.clickgui.compact.setting.CompactGuiRenderSetting;
import diadlo.utils.math.ScrollUtil;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.FontRegistry;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class CompactModuleWindow {
    public static final float WIDTH = 160.0F;
    public static final float MAX_HEIGHT = 210.0F;
    public static final float GAP = 6.0F;
    private static final float HEADER_H = 20.0F;
    private static final float PAD = 6.0F;
    private static final float SETTING_GAP = 3.0F;
    private static final float CLOSE_SIZE = 12.0F;
    private static final List<CompactModuleWindow> WINDOWS = new ArrayList<>();
    public final Module module;
    private final ScrollUtil scroll = new ScrollUtil();
    private final Animation2 morph = new Animation2();
    private boolean closing = false;
    private final float originX;
    private final float originY;
    private final float originW;
    private final float originH;
    private float dispX;
    private float dispY;
    private boolean dispInit = false;
    private float dispH;
    private boolean dispHInit = false;
    private boolean moved = false;
    private float manualX;
    private float manualY;
    private float rx;
    private float ry;
    private float rw;
    private float rh;
    private boolean dragging = false;
    private float dragOffX;
    private float dragOffY;

    private CompactModuleWindow(Module module, float ox, float oy, float ow, float oh) {
        this.module = module;
        this.originX = ox;
        this.originY = oy;
        this.originW = ow;
        this.originH = oh;
        this.morph.set(0.0);
        this.morph.run(1.0, 0.5, Easings.QUINT_OUT);
    }

    public static boolean hasVisibleSettings(Module mod) {
        for (Setting<?> s : mod.getSettingsForGUI()) {
            if (!s.hidden.get()) {
                return true;
            }
        }

        return false;
    }

    public static boolean isExtracted(Module mod) {
        for (CompactModuleWindow w : WINDOWS) {
            if (w.module == mod) {
                return true;
            }
        }

        return false;
    }

    public static boolean anyOpen() {
        return !WINDOWS.isEmpty();
    }

    public static void open(Module mod, float cardX, float cardY, float cardW, float cardH) {
        if (mod != null && hasVisibleSettings(mod) && !isExtracted(mod)) {
            WINDOWS.add(new CompactModuleWindow(mod, cardX, cardY, cardW, cardH));
        }
    }

    public static boolean closeTop() {
        for (int i = WINDOWS.size() - 1; i >= 0; i--) {
            CompactModuleWindow w = WINDOWS.get(i);
            if (!w.closing) {
                w.beginClose();
                return true;
            }
        }

        return false;
    }

    public static void closeAll() {
        WINDOWS.clear();
    }

    public static void onRelease() {
        for (CompactModuleWindow w : WINDOWS) {
            w.dragging = false;
        }
    }

    private void beginClose() {
        if (!this.closing) {
            this.closing = true;
            this.morph.run(0.0, 0.42, Easings.QUART_IN);
        }
    }

    public static void render(Renderer2D r, int mouseX, int mouseY, float alpha) {
        if (r != null) {
            float baseX = CompactGuiScreen.x + 400.0F + 6.0F;
            float baseY = CompactGuiScreen.y;
            WINDOWS.removeIf(wx -> wx.closing && wx.morph.getValue() < 0.01);
            float stackY = baseY;

            for (int i = 0; i < WINDOWS.size(); i++) {
                CompactModuleWindow w = WINDOWS.get(i);
                float th = w.computeTargetH(r);
                w.dispH = w.dispHInit ? w.dispH + (th - w.dispH) * 0.22F : th;
                w.dispHInit = true;
                float tx;
                float ty;
                if (w.moved) {
                    tx = w.manualX;
                    ty = w.manualY;
                } else {
                    tx = baseX;
                    ty = stackY;
                    stackY += w.dispH + 6.0F;
                }

                w.renderWindow(r, mouseX, mouseY, alpha, tx, ty, w.dispH);
            }
        }
    }

    private float computeTargetH(Renderer2D r) {
        float contentW = 148.0F;
        float total = this.measureTotalHeight(r, contentW);
        float th = 20.0F + total + 6.0F;
        return Math.min(th, 210.0F);
    }

    private void renderWindow(
            Renderer2D r,
            int mouseX,
            int mouseY,
            float alpha,
            float targetX,
            float targetY,
            float winH) {
        this.morph.update();
        float e = (float) this.morph.getValue();
        if (this.dragging) {
            this.moved = true;
            this.manualX = mouseX - this.dragOffX;
            this.manualY = mouseY - this.dragOffY;
            targetX = this.manualX;
            targetY = this.manualY;
        }

        if (!this.dispInit) {
            this.dispX = targetX;
            this.dispY = targetY;
            this.dispInit = true;
        }

        if (this.dragging) {
            this.dispX = targetX;
            this.dispY = targetY;
        } else {
            this.dispX = this.dispX + (targetX - this.dispX) * 0.2F;
            this.dispY = this.dispY + (targetY - this.dispY) * 0.2F;
        }

        this.rx = lerp(this.originX, this.dispX, e);
        this.ry = lerp(this.originY, this.dispY, e);
        this.rw = lerp(this.originW, 160.0F, e);
        this.rh = lerp(this.originH, winH, e);
        float a = alpha * (float) this.morph.getValue();
        float contentA = alpha * (float) Math.max(0.0, (this.morph.getValue() - 0.35) / 0.65);
        drawWindowBg(r, this.rx, this.ry, this.rw, this.rh, a);
        if (!(contentA <= 0.01F)) {
            int cCol = Renderer2D.ColorUtil.getClientColor();
            int titleCol = ColorUtil.replAlpha(cCol, (int) (255.0F * contentA));
            r.pushClipRect(
                    (int) (this.rx + 6.0F) - 1,
                    (int) this.ry,
                    (int) (this.rw - 12.0F - 12.0F) + 1,
                    20);
            r.text(
                    FontRegistry.MONTSERRAT,
                    this.rx + 6.0F + 4.0F,
                    this.ry + 18.0F,
                    19.0F,
                    this.module.name,
                    titleCol);
            r.popClipRect();
            float cbx = this.rx + this.rw - 12.0F - 6.0F + 2.0F;
            float cby = this.ry + 4.0F;
            boolean closeHov = inside(mouseX, mouseY, cbx - 2.0F, cby - 2.0F, 16.0F, 16.0F);
            r.textRight(
                    FontRegistry.VESENCE,
                    this.rx + this.rw - 6.0F,
                    this.ry + 13.0F,
                    12.0F,
                    "X",
                    ColorUtil.replAlpha(-1, (int) ((closeHov ? 235 : 130) * contentA)));
            float contentW = this.rw - 12.0F;
            float bodyX = this.rx + 6.0F;
            float bodyY = this.ry + 20.0F;
            float bodyH = this.rh - 20.0F - 6.0F;
            float totalH = this.measureTotalHeight(r, contentW);
            this.scroll.setSpeed(26.0F);
            this.scroll.setMax(totalH, bodyH);
            boolean hov = inside(mouseX, mouseY, this.rx, this.ry, this.rw, this.rh);
            this.scroll.setEnabled(hov && totalH > bodyH && !this.dragging);
            this.scroll.update();
            float off = this.scroll.getScroll();
            r.pushClipRect((int) bodyX - 1, (int) bodyY - 1, (int) contentW + 2, (int) bodyH + 2);
            float cy = bodyY + off + 5.0F;

            for (Setting<?> setting : this.module.getSettingsForGUI()) {
                if (!setting.hidden.get()) {
                    float sH = CompactGuiRenderSetting.getSettingHeight(r, setting, contentW);
                    if (cy + sH >= bodyY - 5.0F && cy <= bodyY + bodyH + 5.0F) {
                        CompactGuiRenderSetting.renderSetting(
                                r,
                                setting,
                                bodyX,
                                cy,
                                contentW,
                                mouseX,
                                mouseY,
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getOutLineColor(1, 1),
                                        (int) (15.0F * contentA)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getMainColor(1, 1),
                                        (int) (255.0F * contentA)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getMainColor(1, 1),
                                        (int) (12.0F * contentA)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getMainColor(1, 1),
                                        (int) (80.0F * contentA)),
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getTextColor(1, 1),
                                        (int) (255.0F * contentA)),
                                contentA);
                    }

                    cy += sH + 3.0F;
                }
            }

            r.popClipRect();
        }
    }

    private float measureTotalHeight(Renderer2D r, float contentW) {
        float total = 0.0F;

        for (Setting<?> s : this.module.getSettingsForGUI()) {
            if (!s.hidden.get()) {
                total += CompactGuiRenderSetting.getSettingHeight(r, s, contentW) + 3.0F;
            }
        }

        return total;
    }

    private static void drawWindowBg(Renderer2D r, float x, float y, float w, float h, float a) {
        int cCol = Renderer2D.ColorUtil.getClientColor();
        float ga = ClickGui.guiAlpha.get().floatValue() * a;
        float corner = ClickGui.getGuiCorner();
        if (!ClickGui.squircleGui.get()) {
            if (ClickGui.blurGui.get()) {
                r.blur(x, y, w, h, ClickGui.blurStrengthGui.get().floatValue(), corner, a);
            }

            int bg = ColorUtil.multAlpha(ColorUtil.multDark(cCol, 0.1F), ga);
            int bg2 = ColorUtil.multAlpha(ColorUtil.multDark(cCol, 0.05F), ga);
            r.gradient(x, y, w, h, corner, bg, bg, bg2, bg2, true);
            int outline = ColorUtil.multAlpha(ColorUtil.multDark(cCol, 1.0F), ga);
            r.gradientOutline(
                    x,
                    y,
                    w,
                    h,
                    corner,
                    outline,
                    outline,
                    ColorUtil.multAlpha(ColorUtil.BLACK, 0.0F),
                    ColorUtil.multAlpha(ColorUtil.BLACK, 0.0F),
                    1.0F,
                    true);
        } else {
            r.drawSquircleShadow(
                    x - 5.0F,
                    y - 5.0F,
                    w + 10.0F,
                    h + 10.0F,
                    ClickGui.getGuiSquirt(),
                    BorderRadius.all(corner),
                    15.0F,
                    1.0F,
                    ColorUtil.replAlpha(cCol, (int) (15.0F * a)));
            if (ClickGui.blurGui.get()) {
                r.blurSquircle(
                        x,
                        y,
                        w,
                        h,
                        ClickGui.blurStrengthGui.get().floatValue(),
                        ClickGui.getGuiSquirt(),
                        BorderRadius.all(corner),
                        a);
            }

            int bg = ColorUtil.multAlpha(ColorUtil.multDark(cCol, 0.08F), ga);
            int bg2 = ColorUtil.multAlpha(ColorUtil.multDark(cCol, 0.1F), ga);
            r.drawSquircleGradient(
                    x,
                    y,
                    w,
                    h,
                    ClickGui.getGuiSquirt(),
                    BorderRadius.all(corner),
                    bg,
                    bg,
                    bg2,
                    bg2);
        }
    }

    public static boolean handleClick(int mouseX, int mouseY, int button) {
        for (int i = WINDOWS.size() - 1; i >= 0; i--) {
            CompactModuleWindow w = WINDOWS.get(i);
            if (!w.closing && w.clickWindow(mouseX, mouseY, button)) {
                if (w.moved) {
                    WINDOWS.remove(i);
                    WINDOWS.add(w);
                }

                return true;
            }
        }

        return false;
    }

    private boolean clickWindow(int mouseX, int mouseY, int button) {
        if (!inside(mouseX, mouseY, this.rx, this.ry, this.rw, this.rh)) {
            return false;
        } else if (mouseY <= this.ry + 20.0F) {
            float cbx = this.rx + this.rw - 12.0F - 6.0F + 2.0F;
            float cby = this.ry + 4.0F;
            if (inside(mouseX, mouseY, cbx - 2.0F, cby - 2.0F, 16.0F, 16.0F)) {
                this.beginClose();
                return true;
            } else {
                this.dragging = true;
                this.moved = true;
                this.dragOffX = mouseX - this.rx;
                this.dragOffY = mouseY - this.ry;
                return true;
            }
        } else if (this.morph.getValue() < 0.85) {
            return true;
        } else {
            Renderer2D r = Diadlo.getRenderer();
            if (r == null) {
                return true;
            } else {
                float contentW = this.rw - 12.0F;
                float bodyX = this.rx + 6.0F;
                float bodyY = this.ry + 20.0F;
                float bodyH = this.rh - 20.0F - 6.0F;
                if (!inside(mouseX, mouseY, bodyX, bodyY, contentW, bodyH)) {
                    return true;
                } else {
                    float off = this.scroll.getScroll();
                    float cy = bodyY + off + 5.0F;

                    for (Setting<?> setting : this.module.getSettingsForGUI()) {
                        if (!setting.hidden.get()) {
                            float sH =
                                    CompactGuiRenderSetting.getSettingHeight(r, setting, contentW);
                            boolean rowVisible = cy + sH >= bodyY && cy <= bodyY + bodyH;
                            if (rowVisible
                                    && mouseX >= bodyX
                                    && mouseX < bodyX + contentW
                                    && mouseY >= cy
                                    && mouseY < cy + sH) {
                                CompactGuiMouseClickedSetting.handleSettingClick(
                                        r, setting, bodyX, cy, contentW, mouseX, mouseY, button);
                                return true;
                            }

                            cy += sH + 3.0F;
                        }
                    }

                    return true;
                }
            }
        }
    }

    public static boolean handleScroll(float mouseX, float mouseY, double amount) {
        for (int i = WINDOWS.size() - 1; i >= 0; i--) {
            CompactModuleWindow w = WINDOWS.get(i);
            if (!w.closing && inside(mouseX, mouseY, w.rx, w.ry, w.rw, w.rh)) {
                w.scroll.handleScroll(amount);
                return true;
            }
        }

        return false;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static boolean inside(float px, float py, float x, float y, float w, float h) {
        return px >= x && py >= y && px <= x + w && py <= y + h;
    }
}
