package diadlo.utils.notifications;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

import org.joml.Matrix3x2fStack;

import diadlo.Diadlo;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.other.Mathf;
import diadlo.utils.render.BorderRadius;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.ColorFormat;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.ttf.TtfFonts;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Environment(EnvType.CLIENT)
public class Notifications {
    private static final CopyOnWriteArrayList<Notifications.Notification> active =
            new CopyOnWriteArrayList<>();
    private static final float FONT_SIZE = 27.0F;
    private static final float PADDING_H = 12.0F;
    private static final float PADDING_V = 7.0F;
    private static final float NOTIF_GAP = -2.0F;
    private static final float FADE_DURATION = 0.2F;
    private static final float Y_DURATION = 0.4F;
    private static final float MODERN_Y_DURATION = 0.28F;
    private static final float MODERN_CASCADE_DELAY = 0.055F;
    private static final float MODERN_EXIT_DURATION = 0.28F;
    private static final float TOGGLE_W = 25.0F;
    private static final float TOGGLE_H = 14.0F;
    private static final float TOGGLE_KNOB = 10.0F;
    private static final float TOGGLE_GAP = 8.0F;
    private static final float ICON_SIZE = 26.5F;
    private static final float ICON_GAP = 3.0F;
    public static final BooleanSetting blurSetting = new BooleanSetting("Размытие", true);
    public static final BooleanSetting mentionAlert = new BooleanSetting("Упоминание в чате", true);
    public static final BooleanSetting potionAlert = new BooleanSetting("Окончание зелий", true);
    private static boolean nextFromLeft = true;
    private static Notifications.Notification example = null;
    private static float lastCenterX;
    private static float lastTopY;
    private static float lastWidth;
    private static float lastHeight;
    private static float lastModernWidth;
    private static float lastModernHeight;

    public static void add(String text) {
        active.add(new Notifications.Notification(text, 1500L));
    }

    public static void add(String text, double lifetimeSeconds) {
        active.add(new Notifications.Notification(text, (long) (lifetimeSeconds * 1000.0)));
    }

    public static void add(String text, boolean state) {
        active.add(new Notifications.Notification(text, state, 1500L));
    }

    public static void add(String text, boolean state, double lifetimeSeconds) {
        active.add(new Notifications.Notification(text, state, (long) (lifetimeSeconds * 1000.0)));
    }

    public static void add(ItemStack stack, String text) {
        active.add(new Notifications.Notification(text, stack, 1500L));
    }

    public static void add(ItemStack stack, String text, double lifetimeSeconds) {
        active.add(new Notifications.Notification(text, stack, (long) (lifetimeSeconds * 1000.0)));
    }

    public static void add(String iconText, String text) {
        active.add(new Notifications.Notification(text, iconText, 1500L));
    }

    public static void add(String iconText, String text, double lifetimeSeconds) {
        active.add(
                new Notifications.Notification(text, iconText, (long) (lifetimeSeconds * 1000.0)));
    }

    public static void add(String text, String iconText, FontObject iconFont, FontObject textFont) {
        add(text, iconText, iconFont, textFont, 1.5);
    }

    public static void add(
            String text,
            String iconText,
            FontObject iconFont,
            FontObject textFont,
            double lifetimeSeconds) {
        active.add(
                new Notifications.Notification(
                        text,
                        null,
                        iconText,
                        false,
                        false,
                        iconFont,
                        textFont,
                        (long) (lifetimeSeconds * 1000.0)));
    }

    public static void addMention() {
        add("A", ColorFormat.color(255, 255, 255) + "Вас упомянули в чате!", 3.0);
    }

    public static void addPotionEnd(String potionName) {
        add("A", ColorFormat.color(255, 255, 255) + "У вас кончилась " + potionName + "!", 3.0);
    }

    public static void showExample() {
        if (example == null) {
            example =
                    new Notifications.Notification(
                            ColorFormat.color(255, 255, 255) + "Пример уведомления",
                            "A",
                            4611686018427387903L);
        }
    }

    public static void hideExample() {
        example = null;
    }

    public static float boundsWidth() {
        return lastWidth;
    }

    public static float boundsHeight() {
        return lastHeight;
    }

    public static float modernBoundsWidth() {
        return lastModernWidth;
    }

    public static float modernBoundsHeight() {
        return lastModernHeight;
    }

    public static void render(
            Renderer2D renderer, DrawContext ctx, int screenWidth, int screenHeight) {
        render(renderer, ctx, screenWidth / 2.0F, screenHeight / 2.0F + 30.0F, 1.0F);
    }

    public static void render(
            Renderer2D renderer, DrawContext ctx, float centerX, float topY, float scale) {
        long now = System.currentTimeMillis();
        active.removeIf(
                nx -> {
                    nx.update(now);
                    return nx.isDead();
                });
        List<Notifications.Notification> list = new ArrayList<>(active);
        if (example != null) {
            example.update(now);
            list.add(example);
        }

        if (list.isEmpty()) {
            lastWidth = 0.0F;
            lastHeight = 0.0F;
            lastCenterX = centerX;
            lastTopY = topY;
        } else {
            float FS = 27.0F * scale;
            float padH = 12.0F * scale;
            float padV = 7.0F * scale;
            float gap = -2.0F * scale;
            float togW = 25.0F * scale;
            float togH = 14.0F * scale;
            float togKnob = 10.0F * scale;
            float togGap = 8.0F * scale;
            float icoSize = 26.5F * scale;
            float icoGap = 3.0F * scale;
            float[] heights = new float[list.size()];

            for (int i = 0; i < list.size(); i++) {
                Notifications.Notification n = list.get(i);
                float textW = renderer.measureText(textFont(n), n.text, FS).width;
                heights[i] = FS + padV * 2.0F;
                if (n.isToggle && !hasTextIcon(n)) {
                    n.width = textW + togW + togGap + padH * 1.5F;
                } else if (hasItemIcon(n)) {
                    n.width = textW + icoSize + icoGap + padH * 1.5F - 7.0F * scale;
                } else if (hasTextIcon(n)) {
                    float iconW = renderer.measureText(iconFont(n), n.iconText, FS).width;
                    n.width = textW + iconW + icoGap + padH * 1.5F + 10.0F * scale;
                } else {
                    n.width = textW + padH * 1.5F;
                }
            }

            float targetY = 0.0F;
            float maxW = 0.0F;
            float totalH = 0.0F;

            for (int ix = 0; ix < list.size(); ix++) {
                Notifications.Notification n = list.get(ix);
                float h = heights[ix];
                n.targetY = targetY;
                n.yAnim.update();
                if (!n.placed) {
                    n.yAnim.set(targetY);
                    n.placed = true;
                } else if (Math.abs(n.yAnim.get() - targetY) > 0.5F) {
                    n.yAnim.run(targetY, 0.4F, Easings.BACK_OUT, true);
                }

                maxW = Math.max(maxW, n.width);
                totalH += h + gap;
                targetY += h + gap;
            }

            lastCenterX = centerX;
            lastTopY = topY;
            lastWidth = maxW;
            lastHeight = Math.max(0.0F, totalH - gap);

            for (Notifications.Notification n : list) {
                float alpha = n.anim.get();
                if (!(alpha < 0.005F)) {
                    float w = n.width;
                    float h = 34.0F * scale;
                    float animY = n.yAnim.get();
                    float drawY = topY + animY;
                    float slideDir = n.fromLeft ? -1.0F : 1.0F;
                    float slideDist = 45.0F * scale;
                    float xOffset = (1.0F - alpha) * slideDist * slideDir;
                    float cx = centerX + xOffset;
                    renderer.blur(cx - w / 2.0F, drawY, w, h, 15.0F, 10.0F, alpha);
                    renderer.rect(
                            cx - w / 2.0F,
                            drawY,
                            w,
                            h,
                            10.0F,
                            ColorUtil.replAlpha(-16777216, (int) (155.0F * alpha)));
                    float textY = drawY + (h + FS) / 2.0F - 8.0F * scale;
                    int[] colors =
                            new int[] {
                                ColorUtil.replAlpha(
                                        Renderer2D.ColorUtil.getClientColor(),
                                        (int) (255.0F * alpha))
                            };
                    float textW = renderer.measureText(textFont(n), n.text, FS).width;
                    if (n.isToggle && !hasTextIcon(n)) {
                        float toggleX = cx - w / 2.0F + padH - 4.0F * scale;
                        float toggleY = drawY + (h - togH) / 2.0F;
                        if (n.toggleStart == -1L) {
                            n.toggleStart = System.currentTimeMillis();
                        }

                        long elapsed = System.currentTimeMillis() - n.toggleStart;
                        float raw = Math.min((float) elapsed / 800.0F, 1.0F);
                        float eased = 1.0F - (float) Math.pow(1.0F - raw, 3.0);
                        float t = n.toggleState ? eased : 1.0F - eased;
                        renderer.drawSquircle(
                                toggleX,
                                toggleY,
                                togW,
                                togH,
                                1.0F,
                                BorderRadius.all(togH / 2.0F),
                                ColorUtil.overCol(
                                        ColorUtil.replAlpha(-1, (int) (20.0F * alpha)),
                                        ColorUtil.replAlpha(
                                                Renderer2D.ColorUtil.getClientColor(),
                                                (int) (185.0F * alpha)),
                                        t));
                        renderer.drawSquircleOutline(
                                toggleX,
                                toggleY,
                                togW,
                                togH,
                                1.0F,
                                BorderRadius.all(togH / 2.0F),
                                ColorUtil.overCol(
                                        ColorUtil.replAlpha(-1, (int) (35.0F * alpha)),
                                        ColorUtil.replAlpha(
                                                Renderer2D.ColorUtil.getClientColor(),
                                                (int) (215.0F * alpha)),
                                        t),
                                1.0F);
                        float maxTravel = togW - togKnob - 7.0F * scale;
                        float knobX = toggleX + 2.0F * scale + maxTravel * t;
                        float knobY = toggleY + (togH - togKnob) / 2.0F;
                        renderer.drawSquircle(
                                knobX,
                                knobY,
                                togKnob + 3.0F * scale,
                                togKnob,
                                1.0F,
                                BorderRadius.all(togKnob / 2.0F),
                                ColorUtil.overCol(
                                        ColorUtil.replAlpha(-1, (int) (125.0F * alpha)),
                                        ColorUtil.replAlpha(-1, (int) (255.0F * alpha)),
                                        t));
                        float textX = toggleX + togW + togGap + textW / 2.0F;
                        renderer.textCenter(textFont(n), textX, textY, FS, n.text, colors, 5.0F);
                    } else if (hasTextIcon(n)) {
                        float iconW = renderer.measureText(iconFont(n), n.iconText, FS).width;
                        float contentW = iconW + icoGap + textW;
                        float startX = cx - contentW / 2.0F;
                        float iconX = startX + iconW / 2.0F;
                        float textX = startX + iconW + icoGap + textW / 2.0F;
                        renderer.textCenter(
                                iconFont(n),
                                iconX - 2.0F * scale,
                                centeredIconBaseline(n, drawY + h / 2.0F, FS),
                                FS,
                                n.iconText,
                                colors,
                                5.0F);
                        renderer.textCenter(
                                textFont(n), textX + 3.0F * scale, textY, FS, n.text, colors, 5.0F);
                    } else if (hasItemIcon(n)) {
                        float contentW = icoSize + icoGap + textW;
                        float startX = cx - contentW / 2.0F;
                        float textX = startX + icoSize + icoGap + textW / 2.0F - 3.0F * scale;
                        renderer.textCenter(textFont(n), textX, textY, FS, n.text, colors, 5.0F);
                        if (alpha > 0.01F) {
                            float iconY = drawY + (h - icoSize) / 2.0F;
                            float guiScale = (float) Mathf.getScaleFactor();
                            float baseScale = 0.8F * scale;
                            float iconScale = baseScale * alpha;
                            float pivotX = startX + icoSize / 2.0F - 5.0F * scale;
                            float pivotY = iconY + icoSize / 2.0F;
                            renderer.pauseForVanilla();
                            Matrix3x2fStack matrices = ctx.getMatrices();
                            matrices.pushMatrix();
                            matrices.translate(pivotX / guiScale, pivotY / guiScale);
                            matrices.scale(iconScale, iconScale);
                            matrices.translate(
                                    -(icoSize / 2.0F) / guiScale,
                                    -(icoSize / 2.0F) / guiScale - 1.5F);
                            ctx.drawItem(n.stack, 0, 0);
                            matrices.popMatrix();
                            renderer.resumeAfterVanilla();
                        }
                    } else {
                        renderer.textCenter(textFont(n), cx, textY, FS, n.text, colors, 5.0F);
                    }
                }
            }
        }
    }

    public static void renderModern(
            Renderer2D renderer, DrawContext ctx, float centerX, float topY, float scale) {
        long now = System.currentTimeMillis();
        active.removeIf(
                nx -> {
                    nx.update(now);
                    return nx.isDead();
                });
        List<Notifications.Notification> list = new ArrayList<>(active);
        if (example != null) {
            example.update(now);
            list.add(example);
        }

        if (list.isEmpty()) {
            lastModernWidth = 0.0F;
            lastModernHeight = 0.0F;
        } else {
            float panelPad = 4.0F * scale;
            float iconColumnW = 32.0F * scale;
            float columnGap = 6.0F * scale;
            float pillPad = 10.0F * scale;
            float textColumnExtra = 4.0F * scale;
            float cardH = 42.0F * scale;
            float pillH = 34.0F * scale;
            float fontSize = 30.0F * scale;
            float rowGap = 4.0F * scale;
            float itemSize = 22.0F * scale;
            float targetY = 0.0F;
            float maxWidth = 0.0F;

            for (int i = 0; i < list.size(); i++) {
                Notifications.Notification n = list.get(i);
                float textWidth = renderer.measureText(textFont(n), n.text, fontSize, -0.15F).width;
                n.width =
                        panelPad * 2.0F
                                + iconColumnW
                                + columnGap
                                + textWidth
                                + pillPad * 2.0F
                                + textColumnExtra;
                n.targetY = targetY;
                n.yAnim.update();
                n.entryYAnim.update();
                long cascadeDelay = (long) (Math.min(i, 4) * 0.055F * 1000.0F);
                if (now - n.createdAt >= cascadeDelay) {
                    n.entryYAnim.run(1.0, 0.28F, Easings.CUBIC_OUT, true);
                }

                if (!n.placed) {
                    n.yAnim.set(targetY);
                    n.placed = true;
                } else if (Math.abs(n.yAnim.get() - targetY) > 0.5F) {
                    n.yAnim.run(targetY, 0.4F, Easings.BACK_OUT, true);
                }

                maxWidth = Math.max(maxWidth, n.width);
                targetY += cardH + rowGap;
            }

            lastModernWidth = maxWidth;
            lastModernHeight = Math.max(0.0F, targetY - rowGap);

            for (Notifications.Notification nx : list) {
                float alpha = nx.anim.get() * nx.entryYAnim.get();
                if (!(alpha < 0.005F)) {
                    float cardX =
                            centerX
                                    - nx.width / 2.0F
                                    + (1.0F - alpha) * 45.0F * scale * (nx.fromLeft ? -1.0F : 1.0F);
                    float entryOffsetY = (1.0F - nx.entryYAnim.get()) * 14.0F * scale;
                    float exitOffsetY = nx.exitYAnim.get() * 12.0F * scale;
                    float cardY = topY + nx.yAnim.get() + entryOffsetY + exitOffsetY;
                    float innerX = cardX + panelPad + iconColumnW + columnGap;
                    float innerW = nx.width - (innerX - cardX) - panelPad;
                    float innerY = cardY + panelPad;
                    int cardColor = ColorUtil.replAlpha(ColorUtil.BLACK, (int) (155.0F * alpha));
                    int pillColor = ColorUtil.replAlpha(-1, (int) (12.0F * alpha));
                    int themeColor =
                            ColorUtil.replAlpha(
                                    Renderer2D.ColorUtil.getClientColor(), (int) (240.0F * alpha));
                    int textColor = ColorUtil.replAlpha(-1, (int) (255.0F * alpha));
                    renderer.blur(cardX, cardY, nx.width, cardH, 12.0F, 9.0F, alpha);
                    renderer.rect(cardX, cardY, nx.width, cardH, 9.0F, cardColor);
                    renderer.rect(innerX, innerY, innerW, pillH, 4.0F, pillColor);
                    float iconCenterX = cardX + panelPad + iconColumnW / 2.0F + 1.0F;
                    float iconCenterY = cardY + cardH / 2.0F + 0.5F;
                    if (hasItemIcon(nx)) {
                        drawModernItemIcon(
                                ctx, nx.stack, iconCenterX, iconCenterY, itemSize, scale, alpha);
                    } else if (hasTextIcon(nx)) {
                        float iconSize = 34.0F * scale;
                        renderer.textCenter(
                                iconFont(nx),
                                iconCenterX,
                                centeredIconBaseline(nx, iconCenterY, iconSize),
                                iconSize,
                                nx.iconText,
                                themeColor,
                                -0.1F);
                    } else if (nx.isToggle) {
                        String glyph = nx.toggleState ? "+" : "-";
                        renderer.textCenter(
                                FontRegistry.SF_BOLD,
                                iconCenterX,
                                iconCenterY + fontSize * 0.33F - 3.0F * scale,
                                fontSize,
                                glyph,
                                themeColor);
                    } else {
                        TtfFonts.LOGO.drawCenteredString(
                                renderer,
                                "A",
                                iconCenterX,
                                iconCenterY - 9.0F * scale,
                                23.0F * scale,
                                themeColor);
                    }

                    float textHeight =
                            renderer.measureText(textFont(nx), nx.text, fontSize, 0.1F).height;
                    renderer.text(
                            textFont(nx),
                            innerX + pillPad,
                            innerY + pillH / 2.0F + textHeight / 2.0F - 2.0F * scale,
                            fontSize,
                            nx.text,
                            textColor,
                            0.1F);
                }
            }
        }
    }

    private static void drawModernItemIcon(
            DrawContext ctx,
            ItemStack stack,
            float centerX,
            float centerY,
            float iconSize,
            float scale,
            float alpha) {
        if (!(alpha <= 0.01F)) {
            float guiScale = (float) Mathf.getScaleFactor();
            float drawScale = 0.92F * scale * alpha;
            Renderer2D r = Diadlo.getRenderer2D();
            if (r != null) {
                r.pauseForVanilla();
            }

            Matrix3x2fStack matrices = ctx.getMatrices();
            matrices.pushMatrix();
            matrices.translate(centerX / guiScale, centerY / guiScale);
            matrices.scale(drawScale, drawScale);
            matrices.translate(-8.0F, -8.0F);
            ctx.drawItem(stack, 0, 0);
            matrices.popMatrix();
            if (r != null) {
                r.resumeAfterVanilla();
            }
        }
    }

    public static void clear() {
        active.clear();
    }

    private static boolean hasItemIcon(Notifications.Notification n) {
        return n.stack != null && !n.stack.isEmpty();
    }

    private static boolean hasTextIcon(Notifications.Notification n) {
        return n.iconText != null && !n.iconText.isEmpty();
    }

    private static FontObject iconFont(Notifications.Notification n) {
        return n.iconFont != null ? n.iconFont : FontRegistry.NOTIFY;
    }

    private static FontObject textFont(Notifications.Notification n) {
        return n.textFont != null ? n.textFont : FontRegistry.SF_MEDIUM;
    }

    private static float centeredIconBaseline(
            Notifications.Notification n, float centerY, float rendererSize) {
        if (n.iconText != null && !n.iconText.isEmpty()) {
            int codepoint = n.iconText.codePointAt(0);
            return centerY
                    + FontRegistry.centeredBaselineOffset(
                            iconFont(n), codepoint, rendererSize / 2.0F);
        } else {
            return centerY;
        }
    }

    private static class Notification {
        final String text;
        final ItemStack stack;
        final String iconText;
        final FontObject iconFont;
        final FontObject textFont;
        final long lifetimeMs;
        final long createdAt;
        final boolean isToggle;
        final boolean toggleState;
        final boolean fromLeft;
        final Animation2 anim = new Animation2();
        final Animation2 yAnim = new Animation2();
        final Animation2 entryYAnim = new Animation2();
        final Animation2 exitYAnim = new Animation2();
        long toggleStart;
        float targetY;
        float width;
        boolean placed;

        Notification(String text, long lifetimeMs) {
            this(text, null, null, false, false, null, null, lifetimeMs);
        }

        Notification(String text, ItemStack stack, long lifetimeMs) {
            this(text, stack, null, false, false, null, null, lifetimeMs);
        }

        Notification(String text, String iconText, long lifetimeMs) {
            this(text, null, iconText, false, false, null, null, lifetimeMs);
        }

        Notification(String text, boolean toggleState, long lifetimeMs) {
            this(text, null, null, true, toggleState, null, null, lifetimeMs);
        }

        private Notification(
                String text,
                ItemStack stack,
                String iconText,
                boolean isToggle,
                boolean toggleState,
                FontObject iconFont,
                FontObject textFont,
                long lifetimeMs) {
            this.text = text;
            this.stack = stack;
            this.iconText = iconText;
            this.iconFont = iconFont;
            this.textFont = textFont;
            this.isToggle = isToggle;
            this.toggleState = toggleState;
            this.lifetimeMs = lifetimeMs;
            this.createdAt = System.currentTimeMillis();
            this.fromLeft = Notifications.nextFromLeft;
            Notifications.nextFromLeft = !Notifications.nextFromLeft;
            this.toggleStart = -1L;
            this.anim.set(0.0);
            this.yAnim.set(0.0);
            this.entryYAnim.set(0.0);
            this.exitYAnim.set(0.0);
            this.targetY = 0.0F;
            this.placed = false;
        }

        void update(long now) {
            long elapsed = now - this.createdAt;
            this.anim.update();
            if ((float) elapsed < 200.0F) {
                this.anim.run(1.0, 0.2F, Easings.SINE_OUT);
            } else if (elapsed > this.lifetimeMs) {
                this.anim.run(0.0, 0.2F, Easings.SINE_OUT);
                this.exitYAnim.update();
                this.exitYAnim.run(1.0, 0.28F, Easings.CUBIC_IN, true);
            }
        }

        boolean isDead() {
            long elapsed = System.currentTimeMillis() - this.createdAt;
            return (float) elapsed > (float) this.lifetimeMs + Math.max(0.2F, 0.28F) * 1000.0F
                    && this.anim.get() < 0.005;
        }
    }
}
