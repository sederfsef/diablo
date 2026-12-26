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
import diadlo.engine.setting.BooleanSetting;
import diadlo.engine.setting.MultiModeSetting;
import diadlo.engine.setting.Setting;
import diadlo.engine.util.MathUtil;

import java.util.List;
import java.util.function.Consumer;

public class MultiModeElement extends Element_2<MultiModeSetting> {
    private final AnimationUtil[] d;

    @Override
    public boolean a(double mouseX, double mouseY, int button) {
        Vector4f vector4f = this.a;
        MultiModeSetting setting = this.b;
        if (button != 0) {
            if (button != 2
                    || !MathUtil.a(
                            mouseX, mouseY, vector4f.x, vector4f.y, vector4f.z, vector4f.w)) {
                return false;
            } else if (!(setting instanceof MultiModeSetting)) {
                throw new ClassCastException();
            } else {
                List<BooleanSetting> listC = setting.c();
                if (!(listC instanceof List)) {
                    throw new ClassCastException();
                } else {
                    listC.forEach(
                            new Consumer() {
                                @Override
                                public void accept(Object obj) {
                                    ((Setting) obj).b();
                                }
                            });
                    return true;
                }
            }
        } else {
            float f = vector4f.x;
            float fA = vector4f.y + Fonts.c.a(6.5F) + 5.0F;
            if (!(setting instanceof MultiModeSetting)) {
                throw new ClassCastException();
            } else {
                List<BooleanSetting> listC2 = setting.c();
                if (!(listC2 instanceof List)) {
                    throw new ClassCastException();
                } else {
                    for (BooleanSetting booleanSetting : listC2) {
                        if (!(booleanSetting instanceof BooleanSetting)) {
                            throw new ClassCastException();
                        }

                        float fA2 = Fonts.c.a(booleanSetting.i(), 6.25F) + 6.0F;
                        if (f + fA2 > vector4f.x + vector4f.z) {
                            f = vector4f.x;
                            fA += 12.0F;
                        }

                        if (MathUtil.a(mouseX, mouseY, f, fA, fA2, 9.0F)) {
                            Boolean boolC = booleanSetting.c();
                            if (!(boolC instanceof Boolean)) {
                                throw new ClassCastException();
                            }

                            booleanSetting.a(!boolC);
                            return true;
                        }

                        f += fA2 + 3.0F;
                    }

                    return false;
                }
            }
        }
    }

    public MultiModeElement(MultiModeSetting setting) {
        super(setting);
        this.d = new AnimationUtil[setting.c().size()];

        for (int i = 0; i < this.d.length; i++) {
            this.d[i] = new AnimationUtil();
        }
    }

    @Override
    public void a(DrawContext context, double mouseX, double mouseY, float delta, float extend) {
        Object matrices = context.getMatrices();
        Draw2DProcessor draw = Delta.h().d().i();
        ThemeProcessor theme = Delta.h().d().o();
        long selectedCount = this.b.c().stream().filter(v0 -> v0.c()).count();
        this.b.c().size();
        String counter = selectedCount + " из " + selectedCount;
        float counterWidth = Fonts.c.a(counter, 6.5F);
        boolean hovered =
                MathUtil.a(mouseX, mouseY, this.a.x, this.a.y, this.a.z, this.a.w)
                        && extend >= 1.0F;
        this.a(
                matrices,
                Fonts.c,
                this.b.i(),
                this.a.x,
                this.a.y,
                Fonts.c.a(6.5F) + 1.0F,
                6.5F,
                theme.a(ThemeInfo.TEXT).a(),
                this.a.z - counterWidth - 4.0F,
                hovered,
                extend,
                delta);
        Fonts.c.a(
                matrices,
                counter,
                this.a.x + this.a.z - counterWidth,
                this.a.y + 0.25F,
                6.5F,
                ColorUtil.a(theme.a(ThemeInfo.TEXT_DISABLED).a(), extend));
        float x = this.a.x;
        float y = this.a.y + Fonts.c.a(6.5F) + 5.0F;
        int i = 0;

        for (BooleanSetting mode : this.b.c()) {
            float width = Fonts.c.a(mode.i(), 6.25F) + 6.0F;
            if (x + width > this.a.x + this.a.z) {
                x = this.a.x;
                y += 12.0F;
            }

            this.d[i].a(mode.c());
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
                    mode.i(),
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
        NativeMethodLookup.lookup(MultiModeElement.class, 12);
    }
}
