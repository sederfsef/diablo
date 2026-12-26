package diadlo.engine.ui.element;

import net.minecraft.client.gui.DrawContext;

import org.joml.Vector4f;

import diadlo.engine.config.ThemeInfo;
import diadlo.engine.config.ThemeProcessor;
import diadlo.engine.core.Delta;
import diadlo.engine.core.NativeMethodLookup;
import diadlo.engine.render.AnimationUtil;
import diadlo.engine.render.ColorUtil;
import diadlo.engine.render.Draw2DProcessor;
import diadlo.engine.render.EasingList;
import diadlo.engine.render.Fonts;
import diadlo.engine.setting.ModeSetting;
import diadlo.engine.util.MathUtil;

public class ModeElement extends Element_2<ModeSetting> {
    private final AnimationUtil[] d;

    @Override
    public boolean a(double mouseX, double mouseY, int button) {
        Vector4f vector4f = this.a;
        ModeSetting setting = this.b;
        if (button != 0) {
            if (button != 2
                    || !MathUtil.a(
                            mouseX, mouseY, vector4f.x, vector4f.y, vector4f.z, vector4f.w)) {
                return false;
            } else if (!(setting instanceof ModeSetting)) {
                throw new ClassCastException();
            } else {
                setting.b();
                return true;
            }
        } else {
            float f = vector4f.x;
            float fA = vector4f.y + Fonts.c.a(6.5F) + 5.0F;
            if (setting instanceof ModeSetting) {
                for (String str : setting.k()) {
                    if (!(str instanceof String)) {
                        throw new ClassCastException();
                    }

                    float fA2 = Fonts.c.a(str, 6.25F) + 6.0F;
                    if (f + fA2 > vector4f.x + vector4f.z) {
                        f = vector4f.x;
                        fA += 12.0F;
                    }

                    if (MathUtil.a(mouseX, mouseY, f, fA, fA2, 9.0F)) {
                        setting.a(str);
                        return true;
                    }

                    f += fA2 + 3.0F;
                }

                return false;
            } else {
                throw new ClassCastException();
            }
        }
    }

    public ModeElement(ModeSetting setting) {
        super(setting);
        this.d = new AnimationUtil[setting.k().size()];

        for (int i = 0; i < this.d.length; i++) {
            this.d[i] = new AnimationUtil();
        }
    }

    @Override
    public void a(DrawContext context, double mouseX, double mouseY, float delta, float extend) {
        Object matrices = context.getMatrices();
        Draw2DProcessor draw = Delta.h().d().i();
        ThemeProcessor theme = Delta.h().d().o();
        Fonts.c.a(
                matrices,
                this.b.i(),
                this.a.x,
                this.a.y,
                6.5F,
                ColorUtil.a(theme.a(ThemeInfo.TEXT).a(), extend));
        float x = this.a.x;
        float y = this.a.y + Fonts.c.a(6.5F) + 5.0F;
        int i = 0;

        for (String mode : this.b.k()) {
            float width = Fonts.c.a(mode, 6.25F) + 6.0F;
            if (x + width > this.a.x + this.a.z) {
                x = this.a.x;
                y += 12.0F;
            }

            this.d[i].a(this.b.l(mode));
            this.d[i].a(0.0F, 1.0F, 0.3F, EasingList.i, delta);
            float value = this.d[i].c();
            draw.a(
                    matrices,
                    x,
                    y,
                    width,
                    9.0F,
                    2.0F,
                    ColorUtil.a(
                            theme.a(ThemeInfo.PRIMARY).a(),
                            (5.0F + 65.0F * value) / 255.0F * extend));
            draw.a(
                    matrices,
                    x,
                    y,
                    width,
                    9.0F,
                    2.0F,
                    0.5F,
                    ColorUtil.a(
                            theme.a(ThemeInfo.OUTLINE_SMALL).a(),
                            theme.a(ThemeInfo.OUTLINE_SMALL).b() * extend));
            int color =
                    ColorUtil.a(
                            theme.a(ThemeInfo.TEXT_DISABLED).a(),
                            theme.a(ThemeInfo.TEXT).a(),
                            value);
            Fonts.c.b(
                    matrices,
                    mode,
                    x + width / 2.0F,
                    y + (9.0F - Fonts.c.a(6.25F)) / 2.0F - 0.75F,
                    6.25F,
                    ColorUtil.a(color, extend));
            x += width + 3.0F;
            i++;
        }

        this.a.w = y + 9.0F - this.a.y;
    }

    static {
        NativeMethodLookup.lookup(ModeElement.class, 11);
    }
}
