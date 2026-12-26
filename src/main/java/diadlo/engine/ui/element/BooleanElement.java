package diadlo.engine.ui.element;

import net.minecraft.client.gui.DrawContext;

import org.joml.Vector4f;

import diadlo.engine.config.ThemeInfo;
import diadlo.engine.config.ThemeProcessor;
import diadlo.engine.core.Delta;
import diadlo.engine.core.NativeMethodLookup;
import diadlo.engine.event.DrawEvent;
import diadlo.engine.render.ColorUtil;
import diadlo.engine.render.Draw2DProcessor;
import diadlo.engine.render.EasingList;
import diadlo.engine.render.Fonts;
import diadlo.engine.setting.BooleanSetting;
import diadlo.engine.util.MathUtil;
import diadlo.utils.render.math.ScaleHelper;

public class BooleanElement extends Element_2<BooleanSetting> {
    @Override
    public boolean a(double mouseX, double mouseY, int button) {
        Vector4f vector4f = this.a;
        BooleanSetting setting = this.b;
        if (!MathUtil.a(mouseX, mouseY, vector4f.x, vector4f.y, vector4f.z, vector4f.w)) {
            return false;
        } else if (button != 0) {
            if (button != 2) {
                return false;
            } else if (!(setting instanceof BooleanSetting)) {
                throw new ClassCastException();
            } else {
                setting.b();
                return true;
            }
        } else if (setting instanceof BooleanSetting) {
            Boolean boolC = setting.c();
            if (!(boolC instanceof Boolean)) {
                throw new ClassCastException();
            } else {
                setting.a(!boolC);
                return true;
            }
        } else {
            throw new ClassCastException();
        }
    }

    public BooleanElement(BooleanSetting setting) {
        super(setting);
        this.a.w = 11.0F;
    }

    @Override
    public void a(DrawContext context, double mouseX, double mouseY, float delta, float extend) {
        Object matrices = context.getMatrices();
        Draw2DProcessor draw = Delta.h().d().i();
        ThemeProcessor theme = Delta.h().d().o();
        this.b().a(this.b.c());
        this.b().a(0.0F, 1.0F, 0.5F, EasingList.i, delta);
        float enabled = this.b().c();
        float disabled = 1.0F - enabled;
        float centerY = this.a.y + this.a.w / 2.0F + 0.5F;
        boolean hovered =
                MathUtil.a(mouseX, mouseY, this.a.x, this.a.y, this.a.z, this.a.w)
                        && extend >= 1.0F;
        this.a(
                matrices,
                Fonts.c,
                this.b.i(),
                this.a.x,
                this.a.y,
                this.a.w,
                6.5F,
                theme.a(ThemeInfo.TEXT).a(),
                this.a.z - 11.0F - 4.0F,
                hovered,
                extend,
                delta);
        float boxX = this.a.x + this.a.z - 11.0F;
        float boxY = centerY - 5.5F;
        draw.a(
                matrices,
                boxX,
                boxY,
                11.0F,
                11.0F,
                3.0F,
                ColorUtil.a(theme.a(ThemeInfo.PRIMARY).a(), 0.039215688F * extend));
        draw.a(
                matrices,
                boxX,
                boxY,
                11.0F,
                11.0F,
                3.0F,
                0.5F,
                ColorUtil.a(
                        theme.a(ThemeInfo.OUTLINE_SMALL).a(),
                        theme.a(ThemeInfo.OUTLINE_SMALL).b() * extend));
        if (disabled > 0.0F) {
            Fonts.a.a(
                    matrices,
                    "u",
                    boxX + (11.0F - Fonts.a.b("u", 6.0F)) / 2.0F + 0.25F,
                    Fonts.a.a("u", 6.0F, centerY),
                    6.0F,
                    ColorUtil.a(ColorUtil.a(200, 25, 25, 255), extend * disabled));
        }

        if (enabled > 0.0F) {
            Fonts.a.a(
                    matrices,
                    "m",
                    boxX + (11.0F - Fonts.a.b("m", 9.0F)) / 2.0F,
                    Fonts.a.a("m", 9.0F, centerY),
                    9.0F,
                    ColorUtil.a(ColorUtil.a(130, 220, 150, 255), extend * enabled));
        }
    }

    @Override
    public void a(DrawEvent event, float x, float y, float width, float animation) {
        this.b().a(this.b.c());
        this.b().a(0.0F, 1.0F, 0.3F, EasingList.g, event.g());
        ThemeProcessor theme = Delta.h().d().o();
        float textX = x + 19.5F;
        float toggleX = x + width - 11.0F - 5.0F;
        float toggleY = y + 2.25F;
        int primary = theme.a(ThemeInfo.PRIMARY).a();
        Fonts.a.a(
                event.h(),
                "g",
                x + 5.0F,
                y + (12.0F - Fonts.a.a(6.5F)) / 2.0F,
                6.5F,
                ColorUtil.a(primary, animation));
        float scale = ScaleHelper.getScale();
        float separatorWidth = scale > 0.0F ? 1.0F / scale : 0.5F;
        event.d()
                .a(
                        event.i().getMatrices(),
                        x + 15.5F,
                        y + 3.0F,
                        separatorWidth,
                        6.0F,
                        0.0F,
                        ColorUtil.a(ColorUtil.a(200, 200, 200, 255), 0.5F * animation));
        Fonts.e.a(
                event.h(),
                this.b.i(),
                textX,
                y + (12.0F - Fonts.e.a(6.5F)) / 2.0F - 0.5F,
                6.5F,
                ColorUtil.a(-1, animation));
        float value = this.b().c();
        int trackColor =
                ColorUtil.a(ColorUtil.a(ColorUtil.a(45, 45, 50, 255), primary, value), animation);
        event.d().a(event.h(), toggleX, toggleY, 11.0F, 7.5F, 3.75F, trackColor);
        event.d()
                .a(
                        event.h(),
                        toggleX,
                        toggleY,
                        11.0F,
                        7.5F,
                        3.75F,
                        0.5F,
                        ColorUtil.a(
                                theme.a(ThemeInfo.OUTLINE_SMALL).a(),
                                theme.a(ThemeInfo.OUTLINE_SMALL).b() * animation));
        event.d()
                .a(
                        event.h(),
                        toggleX + 1.25F + 4.0F * value,
                        toggleY + 1.25F,
                        5.0F,
                        5.0F,
                        2.5F,
                        ColorUtil.a(
                                ColorUtil.a(
                                        ColorUtil.a(170, 170, 180, 255),
                                        ColorUtil.a(255, 255, 255, 255),
                                        value),
                                animation));
    }

    static {
        NativeMethodLookup.lookup(BooleanElement.class, 8);
    }
}
