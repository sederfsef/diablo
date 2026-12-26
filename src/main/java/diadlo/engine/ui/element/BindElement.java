package diadlo.engine.ui.element;

import net.minecraft.client.gui.DrawContext;

import org.joml.Vector4f;

import diadlo.engine.config.ThemeInfo;
import diadlo.engine.config.ThemeProcessor;
import diadlo.engine.core.Delta;
import diadlo.engine.core.NativeMethodLookup;
import diadlo.engine.render.ColorUtil;
import diadlo.engine.render.Draw2DProcessor;
import diadlo.engine.render.EasingList;
import diadlo.engine.render.Fonts;
import diadlo.engine.render.ScissorUtil;
import diadlo.engine.setting.BindSetting;
import diadlo.engine.util.KeyUtil;
import diadlo.engine.util.MathUtil;

public class BindElement extends Element_2<BindSetting> {
    private boolean d;

    @Override
    public boolean a(double mouseX, double mouseY, int button) {
        Vector4f vector4f = this.a;
        BindSetting setting = this.b;
        if (this.d) {
            if (!(setting instanceof BindSetting)) {
                throw new ClassCastException();
            } else {
                setting.a(-100);
                this.d = false;
                return true;
            }
        } else if (!MathUtil.a(mouseX, mouseY, vector4f.x, vector4f.y, vector4f.z, vector4f.w)) {
            return false;
        } else if (button == 0) {
            this.d = true;
            return true;
        } else if (button != 2) {
            return false;
        } else if (!(setting instanceof BindSetting)) {
            throw new ClassCastException();
        } else {
            setting.b();
            return true;
        }
    }

    @Override
    public boolean a(int keyCode, int scanCode, int modifiers) {
        if (!this.d) {
            return false;
        } else {
            BindSetting setting = this.b;
            if (!(setting instanceof BindSetting)) {
                throw new ClassCastException();
            } else {
                setting.a(keyCode);
                this.d = false;
                return true;
            }
        }
    }

    public BindElement(BindSetting setting) {
        super(setting);
        this.a.w = 11.0F;
    }

    @Override
    public void a(DrawContext context, double mouseX, double mouseY, float delta, float extend) {
        Object matrices = context.getMatrices();
        Draw2DProcessor draw = Delta.h().d().i();
        ThemeProcessor theme = Delta.h().d().o();
        this.b().a(this.d);
        this.b().a(0.0F, 1.0F, 0.4F, EasingList.p, delta);
        float centerY = this.a.y + this.a.w / 2.0F + 0.5F;
        boolean hovered =
                MathUtil.a(mouseX, mouseY, this.a.x, this.a.y, this.a.z, this.a.w)
                        && extend >= 1.0F;
        float anim = this.b().c();
        float reverse = 1.0F - anim;
        String value = this.b.c() == -1 ? "None" : KeyUtil.b(this.b.c());
        float total = Fonts.c.a(value, 6.5F) * reverse + Fonts.c.a("...", 6.5F) * anim;
        float boxWidth = total + 8.0F;
        float boxHeight = Fonts.c.a(6.5F) + 3.0F;
        float boxX = this.a.x + this.a.z - boxWidth;
        float boxY = centerY - boxHeight / 2.0F;
        float textY = boxY + (boxHeight - Fonts.c.a(6.5F)) / 2.0F - 0.75F;
        this.a(
                matrices,
                Fonts.c,
                this.b.i(),
                this.a.x,
                this.a.y,
                this.a.w,
                6.5F,
                theme.a(ThemeInfo.TEXT).a(),
                boxX - this.a.x - 4.0F,
                hovered,
                extend,
                delta);
        draw.a(
                matrices,
                boxX,
                boxY,
                boxWidth,
                boxHeight,
                2.0F,
                ColorUtil.a(theme.a(ThemeInfo.PRIMARY).a(), 0.039215688F * extend));
        draw.a(
                matrices,
                boxX,
                boxY,
                boxWidth,
                boxHeight,
                2.0F,
                0.5F,
                ColorUtil.a(
                        theme.a(ThemeInfo.OUTLINE_MEDIUM).a(),
                        theme.a(ThemeInfo.OUTLINE_MEDIUM).b() * extend));
        ScissorUtil.a(context, boxX, boxY, boxWidth, boxHeight);
        if (reverse > 0.0F) {
            Fonts.c.a(
                    matrices,
                    value,
                    boxX + 4.0F,
                    textY,
                    6.5F,
                    ColorUtil.a(theme.a(ThemeInfo.TEXT).a(), extend * reverse));
        }

        if (anim > 0.0F) {
            Fonts.c.a(
                    matrices,
                    "...",
                    boxX + 4.0F,
                    textY,
                    6.5F,
                    ColorUtil.a(theme.a(ThemeInfo.TEXT).a(), extend * anim));
        }

        ScissorUtil.a(context);
    }

    static {
        NativeMethodLookup.lookup(BindElement.class, 7);
    }
}
