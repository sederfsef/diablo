package diadlo.engine.ui.element;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.Vector2f;

import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

import diadlo.engine.config.ThemeInfo;
import diadlo.engine.config.ThemeProcessor;
import diadlo.engine.core.Delta;
import diadlo.engine.core.Interface;
import diadlo.engine.render.ColorUtil;
import diadlo.engine.render.Draw2DProcessor;
import diadlo.engine.render.Font;
import diadlo.engine.render.Fonts;
import diadlo.engine.util.CursorUtil;
import diadlo.engine.util.MathUtil;

public class TextField {
    private final TextField.a a;
    private final boolean b;
    private Vector2f c = new Vector2f(0.0F, 0.0F);
    private Vector2f d = new Vector2f(0.0F, 0.0F);
    private String e = "";
    private final StringBuilder f = new StringBuilder();
    private Vector2f g = new Vector2f(0.0F, 0.0F);
    private int h;
    private boolean i;
    private boolean j;
    private float k;

    public TextField.a b() {
        return this.a;
    }

    public boolean c() {
        return this.b;
    }

    public void a(Vector2f position) {
        this.c = position;
    }

    public Vector2f d() {
        return this.c;
    }

    public void b(Vector2f size) {
        this.d = size;
    }

    public Vector2f e() {
        return this.d;
    }

    public void a(String placeholder) {
        this.e = placeholder;
    }

    public String f() {
        return this.e;
    }

    public StringBuilder g() {
        return this.f;
    }

    public Vector2f h() {
        return this.g;
    }

    public int i() {
        return this.h;
    }

    public boolean j() {
        return this.i;
    }

    public boolean k() {
        return this.j;
    }

    public float l() {
        return this.k;
    }

    public TextField(TextField.a type) {
        this(type, false);
    }

    public TextField(TextField.a type, boolean numbers) {
        this.a = type;
        this.b = numbers;
    }

    public void a(DrawContext context, double mouseX, double mouseY, float delta, float alpha) {
        Object matrices = context.getMatrices();
        Draw2DProcessor draw = Delta.h().d().i();
        float lineHeight = this.a.d.a(this.a.e);
        float textX = this.c.x() + this.a.f;
        float textY = this.c.y() + (this.d.y() - lineHeight) / 2.0F + this.a.g;
        float visibleWidth = this.d.x() - this.a.f * 2.0F;
        this.a(visibleWidth);
        boolean hover = MathUtil.a(mouseX, mouseY, this.c.x(), this.c.y(), this.d.x(), this.d.y());
        if (hover != this.j) {
            this.j = hover;
            CursorUtil.a(hover ? CursorUtil.a.TEXT : CursorUtil.a.DEFAULT);
        }

        boolean placeholding = !this.i && this.f.isEmpty() && this.a.h;
        String content = placeholding ? this.e : this.f.toString();
        int color =
                ColorUtil.a(
                        Delta.h()
                                .d()
                                .o()
                                .a(placeholding ? ThemeInfo.TEXT_DISABLED : ThemeInfo.TEXT)
                                .a(),
                        alpha);
        this.a.a(draw, matrices, this.c.x(), this.c.y(), this.d.x(), this.d.y(), alpha);
        this.a(context, textX, textY, lineHeight, visibleWidth, alpha);
        this.b(context, textX, textY, lineHeight, visibleWidth, alpha);
        this.a.d.c(matrices, this.b(content), textX, textY, this.a.e, color, visibleWidth);
    }

    private void a(
            DrawContext context,
            float textX,
            float textY,
            float lineHeight,
            float visibleWidth,
            float alpha) {
        if (this.i && this.g.x() != this.g.y()) {
            int from = (int) Math.min(this.g.x(), this.g.y());
            int to = (int) Math.max(this.g.x(), this.g.y());
            float start = Math.max(textX + this.a(from) - this.k, textX);
            float end = Math.min(textX + this.a(to) - this.k, textX + visibleWidth);
            if (start < end) {
                Draw2DProcessor draw = Delta.h().d().i();
                draw.a(
                        context,
                        start,
                        textY,
                        end - start,
                        lineHeight,
                        ColorUtil.a(Delta.h().d().o().a(ThemeInfo.PRIMARY).a(), 0.47F * alpha));
            }
        }
    }

    private void b(
            DrawContext context,
            float textX,
            float textY,
            float lineHeight,
            float visibleWidth,
            float alpha) {
        if (this.i) {
            float caretX = textX + this.a((int) this.g.y()) - this.k;
            if (caretX >= textX && caretX <= textX + visibleWidth) {
                float blink = (float) (Math.sin(System.currentTimeMillis() / 150.0) * 0.5 + 0.5);
                float caretHeight = this.a.e / 1.01F;
                float caretY = textY + (lineHeight - caretHeight) / 2.0F;
                Draw2DProcessor draw = Delta.h().d().i();
                draw.a(
                        context,
                        caretX,
                        caretY,
                        0.5F,
                        caretHeight,
                        ColorUtil.a(Delta.h().d().o().a(ThemeInfo.TEXT).a(), blink * alpha));
            }
        }
    }

    private float a(int index) {
        return this.a.d.a(this.f.substring(0, Math.min(index, this.f.length())), this.a.e) + 0.5F;
    }

    private String b(String content) {
        if (content != null && !content.isEmpty()) {
            for (int i = 0; i < content.length(); i++) {
                if (this.a.d.a(content.substring(0, i), this.a.e) >= this.k) {
                    return content.substring(i);
                }
            }

            return "";
        } else {
            return content == null ? "" : content;
        }
    }

    private void a(float visibleWidth) {
        float cursor = this.a((int) this.g.y());
        if (cursor - this.k > visibleWidth) {
            this.k = cursor - visibleWidth;
        } else if (cursor < this.k) {
            this.k = cursor;
        }

        if (this.a.d.a(this.f.toString(), this.a.e) < visibleWidth) {
            this.k = 0.0F;
        }
    }

    public void a(double mouseX, double mouseY, int button) {
        if (MathUtil.a(mouseX, mouseY, this.c.x(), this.c.y(), this.d.x(), this.d.y())) {
            this.i = true;
            if (button == 0) {
                int cursor = this.b((float) mouseX);
                this.h = cursor;
                this.g = new Vector2f(cursor, cursor);
            }
        } else if (this.i) {
            this.a(false);
        }
    }

    public void b(double mouseX, double mouseY, int button) {
        if (this.i && button == 0) {
            int cursor = this.b((float) mouseX);
            this.g = new Vector2f(Math.min(this.h, cursor), Math.max(this.h, cursor));
        }
    }

    private int b(float mouseX) {
        float textX = this.c.x() + this.a.f;
        float adjusted = mouseX + this.k;

        for (int i = 0; i <= this.f.length(); i++) {
            if (textX + this.a(i) > adjusted) {
                return i;
            }
        }

        return this.f.length();
    }

    public void a(int keyCode, int scanCode, int modifiers) {
        if (this.i) {
            boolean ctrl = (modifiers & 2) != 0;
            boolean hasSelection = this.g.x() != this.g.y();
            if (ctrl && keyCode == 65) {
                this.g = new Vector2f(0.0F, this.f.length());
                return;
            }

            if (ctrl && keyCode == 67) {
                this.m();
                return;
            }

            if (ctrl && keyCode == 86) {
                this.n();
                return;
            }

            if (keyCode == 259) {
                this.b(hasSelection);
                return;
            }

            if (keyCode == 261) {
                this.c(hasSelection);
                return;
            }

            if (keyCode == 263) {
                this.b(-1);
                return;
            }

            if (keyCode == 262) {
                this.b(1);
            } else if (keyCode == 257 || keyCode == 256) {
                this.a(false);
            }
        }
    }

    public void a(char chr, int modifiers) {
        if (this.i && (!this.b || chr >= '0' && chr <= '9')) {
            this.c(String.valueOf(chr));
        }
    }

    private void c(String string) {
        if (this.g.x() != this.g.y()) {
            this.o();
        }

        int pos = (int) this.g.y();
        this.f.insert(pos, string);
        this.g = new Vector2f(pos + string.length(), pos + string.length());
    }

    private void m() {
        int from = (int) Math.min(this.g.x(), this.g.y());
        int to = (int) Math.max(this.g.x(), this.g.y());
        if (from < to) {
            GLFW.glfwSetClipboardString(
                    Interface.aM_.getWindow().getHandle(), this.f.substring(from, to));
        }
    }

    private void n() {
        String clip = GLFW.glfwGetClipboardString(Interface.aM_.getWindow().getHandle());
        if (clip != null && !clip.isEmpty()) {
            this.c(this.b ? clip.replaceAll("[^0-9]", "") : clip);
        }
    }

    private void b(boolean hasSelection) {
        if (hasSelection) {
            this.o();
        } else if (this.g.y() > 0.0F) {
            int pos = (int) this.g.y();
            this.f.deleteCharAt(pos - 1);
            this.g = new Vector2f(pos - 1, pos - 1);
        }
    }

    private void c(boolean hasSelection) {
        if (hasSelection) {
            this.o();
        } else if (this.g.y() < this.f.length()) {
            this.f.deleteCharAt((int) this.g.y());
        }
    }

    private void b(int direction) {
        int pos = (int) this.g.y() + direction;
        if (pos >= 0 && pos <= this.f.length()) {
            this.g = new Vector2f(pos, pos);
        }
    }

    private void o() {
        int from = (int) Math.min(this.g.x(), this.g.y());
        int to = (int) Math.max(this.g.x(), this.g.y());
        this.f.delete(from, to);
        this.g = new Vector2f(from, from);
    }

    public void a() {
        this.f.setLength(0);
        this.g = new Vector2f(0.0F, 0.0F);
        this.i = false;
    }

    public void a(boolean status) {
        this.i = status;
        this.g = new Vector2f(status ? this.f.length() : 0.0F, status ? this.f.length() : 0.0F);
    }

    public static enum a {
        ALT_MANAGER(Fonts.b, 7.0F, 6.0F, -0.5F, true) {
            @Override
            public void a(
                    Draw2DProcessor draw,
                    Object matrices,
                    float x,
                    float y,
                    float width,
                    float height,
                    float alpha) {
                draw.a(
                        matrices,
                        x,
                        y,
                        width + 2.0F,
                        height,
                        new Vector4f(5.0F, 1.0F, 5.0F, 1.0F),
                        ColorUtil.a(16777215, 0.039215688F * alpha));
            }
        },
        GUI(Fonts.c, 7.0F, 6.0F, 0.0F, true) {
            @Override
            public void a(
                    Draw2DProcessor draw,
                    Object matrices,
                    float x,
                    float y,
                    float width,
                    float height,
                    float alpha) {
                ThemeProcessor theme = Delta.h().d().o();
                int background =
                        ColorUtil.a(
                                ColorUtil.a(
                                        theme.a(ThemeInfo.BACKGROUND_GUI).a(),
                                        theme.a(ThemeInfo.PRIMARY).a(),
                                        0.05F),
                                0.78431374F * alpha);
                draw.a(matrices, x, y, width, height, 6.0F, background, alpha, background, 2.0F);
                draw.a(
                        matrices,
                        x,
                        y,
                        width,
                        height,
                        6.0F,
                        0.5F,
                        ColorUtil.a(
                                theme.a(ThemeInfo.OUTLINE_MEDIUM).a(),
                                theme.a(ThemeInfo.OUTLINE_MEDIUM).b() * alpha));
            }
        },
        GUI_SETTING(Fonts.c, 6.5F, 4.0F, 0.0F, true) {
            @Override
            public void a(
                    Draw2DProcessor draw,
                    Object matrices,
                    float x,
                    float y,
                    float width,
                    float height,
                    float alpha) {
                ThemeProcessor theme = Delta.h().d().o();
                draw.a(
                        matrices,
                        x,
                        y,
                        width,
                        height,
                        2.0F,
                        ColorUtil.a(theme.a(ThemeInfo.PRIMARY).a(), 0.011764706F * alpha));
                draw.a(
                        matrices,
                        x,
                        y,
                        width,
                        height,
                        2.0F,
                        0.5F,
                        ColorUtil.a(
                                theme.a(ThemeInfo.OUTLINE_SMALL).a(),
                                theme.a(ThemeInfo.OUTLINE_SMALL).b() * alpha));
            }
        };

        final Font d;
        final float e;
        final float f;
        final float g;
        final boolean h;

        public abstract void a(
                Draw2DProcessor var1,
                Object var2,
                float var3,
                float var4,
                float var5,
                float var6,
                float var7);

        private a(
                final Font font,
                final float fontSize,
                final float paddingX,
                final float textOffset,
                final boolean placeholder) {
            this.d = font;
            this.e = fontSize;
            this.f = paddingX;
            this.g = textOffset;
            this.h = placeholder;
        }

        public Font a() {
            return this.d;
        }

        public float b() {
            return this.e;
        }

        public float c() {
            return this.f;
        }

        public float d() {
            return this.g;
        }

        public boolean e() {
            return this.h;
        }
    }
}
