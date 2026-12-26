package diadlo.ui.clickgui.component.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.ColorUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Environment(EnvType.CLIENT)
public class ClickRippleEffect {
    private static final List<ClickRippleEffect.Ripple> ripples = new ArrayList<>();
    private static final float MAX_RADIUS = 22.0F;
    private static final long DURATION_MS = 550L;

    public static void addRipple(float x, float y) {
        ripples.add(new ClickRippleEffect.Ripple(x, y, System.currentTimeMillis()));
    }

    public static void render(Renderer2D renderer2D, int clientColor) {
        long now = System.currentTimeMillis();
        Iterator<ClickRippleEffect.Ripple> it = ripples.iterator();

        while (it.hasNext()) {
            ClickRippleEffect.Ripple r = it.next();
            float t = (float) (now - r.startTime) / 550.0F;
            if (t >= 1.0F) {
                it.remove();
            } else {
                float eased = 1.0F - (float) Math.pow(1.0F - t, 3.0);
                float radius = eased * 22.0F;
                float alpha;
                if (t < 0.15F) {
                    alpha = t / 0.15F;
                } else {
                    alpha = 1.0F - (t - 0.15F) / 0.85F;
                }

                alpha = Math.max(0.0F, Math.min(1.0F, alpha)) * 0.35F;
                int ringColor = ColorUtil.replAlpha(clientColor, (int) (alpha * 255.0F));
                renderer2D.circle(r.x, r.y, radius, 0.0F, 1.0F, ringColor);
                float innerRadius = radius * 0.55F;
                float innerAlpha = alpha * 0.5F;
                int fillColor = ColorUtil.replAlpha(clientColor, (int) (innerAlpha * 255.0F));
                renderer2D.circle(r.x, r.y, innerRadius, 0.0F, 1.0F, fillColor);
            }
        }
    }

    public static void clear() {
        ripples.clear();
    }

    private static class Ripple {
        final float x;
        final float y;
        final long startTime;

        Ripple(float x, float y, long startTime) {
            this.x = x;
            this.y = y;
            this.startTime = startTime;
        }
    }
}
