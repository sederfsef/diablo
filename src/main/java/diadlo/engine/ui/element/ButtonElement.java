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
import diadlo.engine.setting.ButtonSetting;
import diadlo.engine.util.MathUtil;

public class ButtonElement extends Element_2<ButtonSetting> {
    @Override
    public boolean a(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        } else {
            Vector4f vector4f = this.a;
            ButtonSetting setting = this.b;
            if (!MathUtil.a(mouseX, mouseY, vector4f.x, vector4f.y, vector4f.z, vector4f.w)) {
                return false;
            } else if (!(setting instanceof ButtonSetting)) {
                throw new ClassCastException();
            } else {
                setting.k();
                return true;
            }
        }
    }

    public ButtonElement(ButtonSetting setting) {
        super(setting);
        this.a.w = 14.0F;
    }

    @Override
    public void a(DrawContext context, double mouseX, double mouseY, float delta, float extend) {
        Object matrices = context.getMatrices();
        Draw2DProcessor draw = Delta.h().d().i();
        ThemeProcessor theme = Delta.h().d().o();
        this.b()
                .a(
                        MathUtil.a(mouseX, mouseY, this.a.x, this.a.y, this.a.z, this.a.w)
                                && extend >= 1.0F);
        this.b().a(0.0F, 1.0F, 0.3F, EasingList.i, delta);
        float hover = this.b().c();
        int text = ColorUtil.a(255, 255, 255, 255);
        draw.a(
                matrices,
                this.a.x,
                this.a.y,
                this.a.z,
                this.a.w,
                4.0F,
                ColorUtil.a(
                        theme.a(ThemeInfo.PRIMARY).a(), (10.0F + 20.0F * hover) / 255.0F * extend));
        draw.a(
                matrices,
                this.a.x,
                this.a.y,
                this.a.z,
                this.a.w,
                4.0F,
                0.5F,
                ColorUtil.a(
                        theme.a(ThemeInfo.OUTLINE_MEDIUM).a(),
                        theme.a(ThemeInfo.OUTLINE_MEDIUM).b() * extend));
        Fonts.c.b(
                matrices,
                this.b.i(),
                this.a.x + this.a.z / 2.0F,
                this.a.y + (this.a.w - Fonts.c.a(7.0F)) / 2.0F - 0.5F,
                7.0F,
                ColorUtil.a(text, extend));
    }

    static {
        NativeMethodLookup.lookup(ButtonElement.class, 9);
    }
}
