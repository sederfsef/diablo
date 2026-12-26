package diadlo.ui;

import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.text.FontRegistry;

/** Native menu controls using restrained surfaces and bounded press feedback. */
final class MainMenuControls {
    private MainMenuControls() {}

    static void drawAction(
            Renderer2D r, float x, float y, float w, float h, String title,
            int iconIndex, boolean primary, float hover, float press, int style) {
        float over = unit(hover);
        float down = unit(press);
        float radius = 8F;
        float surfaceY = y + down;
        // Every scene uses the same geometry and graphite material.
        int baseAlpha = style == 0 ? 178 : style == 1 ? 155 : 215;
        int shade = primary ? 52 : 23;
        int lift = (int) (over * 9);
        r.rect(x, surfaceY, w, h, radius,
                color(shade + lift, shade + 5 + lift, shade + 12 + lift,
                        Math.min(255, baseAlpha + (primary ? 24 : 0))));
        r.rectOutline(x, surfaceY, w, h, radius,
                color(233, 237, 243, (primary ? 102 : 48) + (int) (over * 32)), 1);
        int text = color(244, 246, 249, primary ? 250 : 224 + (int) (over * 24));
        int icon = color(231, 236, 243, primary ? 228 : 192 + (int) (over * 32));

        float contentX = x + over * 1.5F;
        float cy = surfaceY + h * .5F;
        drawIcon(r, contentX + 27, cy, iconIndex, icon);
        r.text(FontRegistry.SF_MEDIUM, contentX + 53, cy + 5.4F, 35F, title, text, 0);
        float arrowX = x + w - 25 + over * 2;
        if (over > .005F) {
            int arrow = color(235, 234, 238, (int) (over * 195));
            segment(r, arrowX - 5, cy, arrowX + 4, cy, 1.3F, arrow);
            segment(r, arrowX, cy - 4, arrowX + 4, cy, 1.3F, arrow);
            segment(r, arrowX, cy + 4, arrowX + 4, cy, 1.3F, arrow);
        }
    }

    static void drawUtility(
            Renderer2D r, float x, float y, float w, float h, String text,
            boolean hover, boolean active, int style) {
        boolean option = text.startsWith("01") || text.startsWith("02") || text.startsWith("03");
        int alpha = active ? 175 : hover ? 155 : 100;
        int surface = style == 2 ? color(25, 19, 24, alpha) : color(18, 27, 42, alpha);
        r.rect(x, y, w, h, 8, surface);
        r.rectOutline(x, y, w, h, 8, color(233, 235, 241, active ? 115 : hover ? 80 : 42), 1);
        int ink = color(238, 240, 246, active || hover ? 245 : 201);
        float cy = y + h / 2;
        float tx;
        if (option) {
            tx = x + 14;
            if (active) {
                segment(r, x + w - 24, cy, x + w - 21, cy + 3, 1.4F, ink);
                segment(r, x + w - 21, cy + 3, x + w - 15, cy - 3, 1.4F, ink);
            }
        } else {
            tx = x + 39;
            float cx = x + 21;
            if (text.equals("Назад")) {
                segment(r,cx-6,cy,cx+7,cy,1.5F,ink);
                segment(r,cx-6,cy,cx-1,cy-5,1.5F,ink);
                segment(r,cx-6,cy,cx-1,cy+5,1.5F,ink);
            } else if (text.startsWith("Telegram")) {
                segment(r, cx - 7, cy, cx + 7, cy - 5, 1.3F, ink);
                segment(r, cx + 7, cy - 5, cx + 4, cy + 6, 1.3F, ink);
                segment(r, cx + 4, cy + 6, cx - 1, cy + 2, 1.3F, ink);
                segment(r, cx - 1, cy + 2, cx + 4, cy - 3, 1.3F, ink);
                segment(r, cx - 7, cy, cx - 1, cy + 2, 1.3F, ink);
            } else if (text.startsWith("Аккаунты")) {
                drawIcon(r, cx, cy, 1, ink);
            } else {
                for (int row = 0; row < 2; row++) {
                    for (int col = 0; col < 2; col++) {
                        r.rect(cx - 6 + col * 7, cy - 6 + row * 7, 5, 5, 1.2F, ink);
                    }
                }
            }
        }
        r.text(FontRegistry.SF_MEDIUM, tx, cy + 4.5F, 28F, text, ink, 0);
    }

    private static void drawIcon(Renderer2D r, float cx, float cy, int icon, int ink) {
        if (icon == 0) {
            r.circleOutline(cx, cy, 8.5F, 0, 1, ink, 1.35F);
            r.pushScale(.43F, 1, cx, cy);
            r.circleOutline(cx, cy, 8.5F, 0, 1, ink, 1.35F);
            r.popTransform();
            segment(r, cx - 8, cy, cx + 8, cy, 1.25F, ink);
        } else if (icon == 3) {
            for (int side=-1;side<=1;side+=2) {
                float edge=cx+side*7;
                segment(r,cx,cy-8,edge,cy-4,1.3F,ink);
                segment(r,cx,cy,edge,cy-4,1.3F,ink);
                segment(r,edge,cy-4,edge,cy+4,1.3F,ink);
                segment(r,cx,cy+8,edge,cy+4,1.3F,ink);
            }
            segment(r,cx,cy,cx,cy+8,1.3F,ink);
        } else if (icon == 1) {
            r.circleOutline(cx, cy - 4, 3.3F, 0, 1, ink, 1.35F);
            r.rectOutline(cx - 6, cy + 2, 12, 6, 3, ink, 1.35F);
        } else {
            segment(r, cx - 1, cy - 8, cx - 7, cy - 8, 1.35F, ink);
            segment(r, cx - 7, cy - 8, cx - 7, cy + 8, 1.35F, ink);
            segment(r, cx - 7, cy + 8, cx - 1, cy + 8, 1.35F, ink);
            segment(r, cx - 2, cy, cx + 8, cy, 1.35F, ink);
            segment(r, cx + 4, cy - 4, cx + 8, cy, 1.35F, ink);
            segment(r, cx + 4, cy + 4, cx + 8, cy, 1.35F, ink);
        }
    }

    private static void segment(Renderer2D r, float x1, float y1, float x2, float y2, float width, int ink) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.hypot(dx, dy);
        if (length <= 0) return;
        r.pushRotationAround((float) Math.toDegrees(Math.atan2(dy, dx)), x1, y1);
        r.rect(x1, y1 - width * .5F, length, width, width * .5F, ink);
        r.popTransform();
    }

    private static float unit(float value) { return Float.isFinite(value) ? Math.clamp(value, 0, 1) : 0; }
    private static int color(int r, int g, int b, int a) { return ColorUtil.getColor(r, g, b, Math.clamp(a, 0, 255)); }
}
