package diadlo.engine.ui.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import org.joml.Matrix3x2fStack;

import diadlo.engine.core.Delta;
import diadlo.engine.render.AnimationUtil;
import diadlo.engine.render.ColorUtil;
import diadlo.engine.render.Draw2DProcessor;
import diadlo.engine.render.EasingList;
import diadlo.engine.render.Fonts;
import diadlo.engine.util.MathUtil;

public class Button {
    private final AnimationUtil a = new AnimationUtil();
    private final float b;
    private final float c;
    private final String d;
    private final Runnable e;
    private float f;
    private float g;

    public AnimationUtil a() {
        return this.a;
    }

    public float b() {
        return this.b;
    }

    public float c() {
        return this.c;
    }

    public String d() {
        return this.d;
    }

    public Runnable e() {
        return this.e;
    }

    public float f() {
        return this.f;
    }

    public float g() {
        return this.g;
    }

    public Button(float width, float height, String label, Runnable action) {
        this.b = width;
        this.c = height;
        this.d = label;
        this.e = action;
    }

    public void a(float x, float y) {
        this.f = x;
        this.g = y;
    }

    public void a(DrawContext context, int mouseX, int mouseY, float delta, float open) {
        this.a.a(this.e != null && MathUtil.a(mouseX, mouseY, this.f, this.g, this.b, this.c));
        this.a.a(0.0F, 1.0F, 0.35F, EasingList.i, delta);
        float hover = Math.min(1.0F, this.a.c() / 0.9F);
        float scale = (0.85F + 0.15F * EasingList.s.ease(open)) * (1.0F + 0.03F * hover);
        Matrix3x2fStack matrices = context.getMatrices();
        float cx = this.f + this.b / 2.0F;
        float cy = this.g + this.c / 2.0F;
        matrices.pushMatrix();
        matrices.translate(cx, cy);
        matrices.scale(scale, scale);
        matrices.translate(-cx, -cy);
        Draw2DProcessor draw = Delta.h().d().i();
        draw.b(matrices, this.f, this.g, this.b, this.c, 8.0F, ColorUtil.a(11, 11, 13, 120), open);
        draw.a(
                matrices,
                this.f,
                this.g,
                this.b,
                this.c,
                8.0F,
                0.5F,
                ColorUtil.a(255, 255, 255, (int) (hover * 20.0F * open)));
        if (this.d != null) {
            float time = (float) (System.currentTimeMillis() % 3000L) / 3000.0F;
            MutableText class_2561VarMethod_43470 = Text.literal("");

            for (int i = 0; i < this.d.length(); i++) {
                float wave =
                        (float)
                                (Math.sin(
                                                        (time + i * 0.5F / this.d.length())
                                                                * 3.141592654293742
                                                                * 2.0)
                                                * 0.5
                                        + 0.5);
                int c = (int) (180.0F + 65.0F * wave * hover);
                class_2561VarMethod_43470.append(
                        Text.literal(String.valueOf(this.d.charAt(i)))
                                .setStyle(Style.EMPTY.withColor(c << 16 | c << 8 | c)));
            }

            float labelW = Fonts.e.a(this.d, 8.0F);
            Fonts.e.a(
                    matrices,
                    class_2561VarMethod_43470,
                    this.f + (this.b - labelW) / 2.0F,
                    this.g + (this.c - 9.0F) / 2.0F,
                    8.0F,
                    0.0F,
                    open);
        }

        matrices.popMatrix();
    }
}
