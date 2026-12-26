package diadlo.engine.ui.element;

import net.minecraft.client.gui.DrawContext;

import org.joml.Vector4f;

import diadlo.engine.config.ThemeInfo;
import diadlo.engine.config.ThemeProcessor;
import diadlo.engine.core.Delta;
import diadlo.engine.core.NativeMethodLookup;
import diadlo.engine.render.ColorUtil;
import diadlo.engine.render.Draw2DProcessor;
import diadlo.engine.render.Fonts;
import diadlo.engine.setting.SliderSetting;
import diadlo.engine.util.MathUtil;

public class SliderElement extends Element_2<SliderSetting> {
    private boolean d;

    @Override
    public boolean a(double mouseX, double mouseY, int button) {
        Vector4f vector4f = this.a;
        SliderSetting setting = this.b;
        if (!MathUtil.a(
                mouseX, mouseY, vector4f.x, vector4f.y + Fonts.c.a(6.5F), vector4f.z, 11.0F)) {
            return false;
        } else if (button == 0) {
            this.d = true;
            this.a(mouseX);
            return true;
        } else if (button != 2) {
            return false;
        } else if (!(setting instanceof SliderSetting)) {
            throw new ClassCastException();
        } else {
            setting.b();
            return true;
        }
    }

    @Override
    public boolean b(double mouseX, double mouseY, int button) {
        this.d = false;
        return false;
    }

    @Override
    public boolean a(double mouseX, double mouseY, double amount) {
        SliderSetting setting = this.b;
        Vector4f vector4f = this.a;
        if (setting instanceof SliderSetting) {
            if (setting.e
                    && MathUtil.a(
                            mouseX,
                            mouseY,
                            vector4f.x,
                            vector4f.y,
                            vector4f.z,
                            vector4f.y + Fonts.c.a(6.5F) + 9.5F - vector4f.y)) {
                Float fC = setting.c();
                if (!(fC instanceof Float)) {
                    throw new ClassCastException();
                } else {
                    setting.a(
                            MathUtil.b(
                                    Math.round(
                                                    (fC + (float) Math.signum(amount) * setting.c)
                                                            / setting.c)
                                            * setting.c,
                                    setting.a,
                                    setting.b));
                    return true;
                }
            } else {
                return false;
            }
        } else {
            throw new ClassCastException();
        }
    }

    public SliderElement(SliderSetting setting) {
        super(setting);
        this.a.w = 22.0F;
    }

    @Override
    public void a(DrawContext context, double mouseX, double mouseY, float delta, float extend) {
        Object matrices = context.getMatrices();
        Draw2DProcessor draw = Delta.h().d().i();
        ThemeProcessor theme = Delta.h().d().o();
        this.a.w = 18.0F;
        if (this.d) {
            this.a(mouseX);
        }

        this.b().c(MathUtil.c(this.b().a(), (this.b.c() - this.b.a) / (this.b.b - this.b.a), 1.0F));
        float progress = this.b().a();
        boolean hovered =
                MathUtil.a(mouseX, mouseY, this.a.x, this.a.y, this.a.z, this.a.w)
                        && extend >= 1.0F;
        float current = this.b.a + (this.b.b - this.b.a) * progress;
        String value =
                this.b.c % 1.0F == 0.0F
                        ? String.valueOf(Math.round(current))
                        : String.valueOf(Math.round(current * 100.0F) / 100.0F);
        float boxWidth = Fonts.c.a(value, 6.25F) + 6.0F;
        float boxHeight = Fonts.c.a(6.25F) + 2.0F;
        float boxX = this.a.x + this.a.z - boxWidth;
        this.a(
                matrices,
                Fonts.c,
                this.b.i(),
                this.a.x,
                this.a.y + 0.5F,
                Fonts.c.a(6.5F),
                6.5F,
                theme.a(ThemeInfo.TEXT).a(),
                boxX - this.a.x - 4.0F,
                hovered,
                extend,
                delta);
        draw.a(
                matrices,
                boxX,
                this.a.y,
                boxWidth,
                boxHeight,
                2.0F,
                ColorUtil.a(theme.a(ThemeInfo.PRIMARY).a(), 0.03137255F * extend));
        draw.a(
                matrices,
                boxX,
                this.a.y,
                boxWidth,
                boxHeight,
                2.0F,
                0.5F,
                ColorUtil.a(
                        theme.a(ThemeInfo.OUTLINE_SMALL).a(),
                        theme.a(ThemeInfo.OUTLINE_SMALL).b() * extend));
        Fonts.c.b(
                matrices,
                value,
                boxX + boxWidth / 2.0F,
                this.a.y + (boxHeight - Fonts.c.a(6.25F)) / 2.0F - 0.5F,
                6.25F,
                ColorUtil.a(theme.a(ThemeInfo.TEXT).a(), extend));
        float trackY = this.a.y + Fonts.c.a(6.5F) + 6.5F;
        draw.a(
                matrices,
                this.a.x,
                trackY,
                this.a.z,
                3.0F,
                0.75F,
                ColorUtil.a(ColorUtil.a(50, 52, 60, 255), extend * 0.35F));
        draw.a(
                matrices,
                this.a.x,
                trackY,
                this.a.z * progress,
                3.0F,
                0.75F,
                ColorUtil.a(theme.a(ThemeInfo.PRIMARY).a(), extend));
        draw.a(
                matrices,
                this.a.x + (this.a.z - 6.0F) * progress,
                trackY + 1.5F - 3.0F,
                6.0F,
                6.0F,
                2.0F,
                ColorUtil.a(ColorUtil.a(255, 255, 255, 255), extend));
    }

    private void a(double mouseX) {
        float progress = MathUtil.b((float) (mouseX - this.a.x) / this.a.z, 0.0F, 1.0F);
        float value = this.b.a + (this.b.b - this.b.a) * progress;
        this.b.a(MathUtil.b(Math.round(value / this.b.c) * this.b.c, this.b.a, this.b.b));
    }

    static {
        NativeMethodLookup.lookup(SliderElement.class, 13);
    }
}
