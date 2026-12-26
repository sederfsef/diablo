package diadlo.ui.gui.elements;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import diadlo.module.api.Module;
import diadlo.module.api.setting.Setting;
import diadlo.module.api.setting.impl.BindSettings;
import diadlo.module.api.setting.impl.BooleanSetting;
import diadlo.module.api.setting.impl.ButtonSetting;
import diadlo.module.api.setting.impl.ClickSetting;
import diadlo.module.api.setting.impl.HueSetting;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.MultiBooleanSetting;
import diadlo.module.api.setting.impl.SliderSetting;
import diadlo.module.api.setting.impl.StringSetting;
import diadlo.module.api.setting.impl.TitleSetting;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.elements.impl.BindElement;
import diadlo.ui.gui.elements.impl.BooleanElement;
import diadlo.ui.gui.elements.impl.ButtonElement;
import diadlo.ui.gui.elements.impl.ClickElement;
import diadlo.ui.gui.elements.impl.ColorElement;
import diadlo.ui.gui.elements.impl.ModeElement;
import diadlo.ui.gui.elements.impl.MultiBooleanElement;
import diadlo.ui.gui.elements.impl.SliderElement;
import diadlo.ui.gui.elements.impl.StringElement;
import diadlo.ui.gui.elements.impl.TextElement;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.GradientUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.render.ScissorUtil;
import diadlo.ui.gui.setting.ColorSetting;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.ui.gui.util.MathUtil;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class ModuleElement extends Element {
    private final Module module;
    private final AnimationUtil animation = new AnimationUtil(0.0F, 15.0F);
    private final AnimationUtil alphaAnimation = new AnimationUtil(0.0F, 12.0F);
    private final AnimationUtil favoriteAnimation = new AnimationUtil(0.0F, 10.0F);
    private final AnimationUtil reorderAnimation = new AnimationUtil(0.0F, 5.0F, Easings.QUART_OUT);
    private int originalIndex = 0;
    public boolean open = false;
    private boolean bind;
    private final List<Element> elements = new ArrayList<>();

    public ModuleElement(Module module) {
        this.module = module;
        this.favoriteAnimation.setValue(module.isFavorite() ? 1.0F : 0.0F);

        for (Setting<?> setting : module.getSettings()) {
            if (setting instanceof BooleanSetting booleanSetting) {
                this.elements.add(new BooleanElement(booleanSetting));
            } else if (setting instanceof SliderSetting sliderSetting) {
                this.elements.add(new SliderElement(sliderSetting));
            } else if (setting instanceof BindSettings bindSetting) {
                this.elements.add(new BindElement(bindSetting));
            } else if (setting instanceof ModeSetting modeSetting) {
                this.elements.add(new ModeElement(modeSetting));
            } else if (setting instanceof MultiBooleanSetting multiBooleanSetting) {
                this.elements.add(new MultiBooleanElement(multiBooleanSetting));
            } else if (setting instanceof StringSetting stringSetting) {
                this.elements.add(new StringElement(stringSetting));
            } else if (setting instanceof TitleSetting titleSetting) {
                this.elements.add(new TextElement(titleSetting));
            } else if (setting instanceof ButtonSetting buttonSetting) {
                this.elements.add(
                        new ButtonElement(
                                buttonSetting,
                                buttonSetting.getTextOff(),
                                buttonSetting.getTextOn()));
            } else if (setting instanceof ClickSetting clickSetting) {
                this.elements.add(new ClickElement(clickSetting));
            } else if (setting instanceof HueSetting hueSetting) {
                int initialRgb =
                        hueSetting.getAlpha255() << 24 | hueSetting.getColor().getRGB() & 16777215;
                ColorSetting cs =
                        new ColorSetting(
                                hueSetting.name,
                                true,
                                initialRgb,
                                () -> !Boolean.TRUE.equals(hueSetting.hidden.get())) {
                            @Override
                            public Integer get() {
                                return hueSetting.getAlpha255() << 24
                                        | hueSetting.getColor().getRGB() & 16777215;
                            }

                            @Override
                            public void set(int value) {
                                float a = (value >> 24 & 0xFF) / 255.0F;
                                int r = value >> 16 & 0xFF;
                                int g = value >> 8 & 0xFF;
                                int b = value & 0xFF;
                                float[] hsb = Color.RGBtoHSB(r, g, b, null);
                                hueSetting.current = hsb[0] * hueSetting.maximum;
                                hueSetting.saturation = hsb[1];
                                hueSetting.brightness = hsb[2];
                                hueSetting.alpha = a;
                                super.set(value);
                            }
                        };
                cs.setOnChange(
                        () -> {
                            int c = cs.get();
                            float a = (c >> 24 & 0xFF) / 255.0F;
                            int r = c >> 16 & 0xFF;
                            int g = c >> 8 & 0xFF;
                            int b = c & 0xFF;
                            float[] hsb = Color.RGBtoHSB(r, g, b, null);
                            hueSetting.current = hsb[0] * hueSetting.maximum;
                            hueSetting.saturation = hsb[1];
                            hueSetting.brightness = hsb[2];
                            hueSetting.alpha = a;
                        });
                this.elements.add(new ColorElement(cs));
            } else if (setting instanceof ColorSetting colorSetting) {
                this.elements.add(new ColorElement(colorSetting));
            }
        }
    }

    public Module getModule() {
        return this.module;
    }

    public int getOriginalIndex() {
        return this.originalIndex;
    }

    public void setOriginalIndex(int originalIndex) {
        this.originalIndex = originalIndex;
    }

    public AnimationUtil getAnimation() {
        return this.animation;
    }

    public AnimationUtil getAlphaAnimation() {
        return this.alphaAnimation;
    }

    public AnimationUtil getFavoriteAnimation() {
        return this.favoriteAnimation;
    }

    public AnimationUtil getReorderAnimation() {
        return this.reorderAnimation;
    }

    public boolean isOpen() {
        return this.open;
    }

    public void setOpen(boolean open) {
        if (this.elements.isEmpty()) {
            this.open = false;
        } else {
            this.open = open;
        }
    }

    public boolean isBind() {
        return this.bind;
    }

    public void setBind(boolean bind) {
        this.bind = bind;
    }

    public List<Element> getElements() {
        return this.elements;
    }

    @Override
    public void render(MatrixStack stack, float mouseX, float mouseY, float alpha) {
        this.module.getAnimation().update(this.module.enable ? 1.0F : 0.0F);
        int fieldBg =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.FIELD_INACTIVE),
                        ThemeEditor.getColor(ThemeSettings.FIELD),
                        this.module.getAnimation().getValue());
        RenderUtil.drawRoundedRectangle(
                this.getX(),
                this.getY(),
                this.getWidth(),
                this.getHeight(),
                Math.min(diadlo.module.impl.misc.ClickGui.getGuiCorner(), this.getHeight() / 2.0F),
                ColorUtil.multAlpha(fieldBg, alpha));
        RenderUtil.drawOutlineRectangle(
                this.getX(),
                this.getY(),
                this.getWidth(),
                this.getHeight(),
                Math.min(diadlo.module.impl.misc.ClickGui.getGuiCorner(), this.getHeight() / 2.0F),
                ThemeEditor.getColor(ThemeSettings.OUTLINE),
                ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F * alpha);
        float textX = this.getX() + 5.0F;
        float textY = this.getY() + (16.0F - Fonts.sf_regular[16].getHeight()) / 2.0F;
        int nameColor =
                ColorUtil.interpolate(
                        ThemeEditor.getColor(ThemeSettings.TEXT),
                        -1,
                        this.module.getAnimation().getValue());
        Fonts.sf_regular[16].drawString(
                stack,
                this.module.getName(),
                textX,
                textY + 1.8F,
                ColorUtil.multAlpha(nameColor, alpha));
        if (this.module.isPremium()) {
            Text gradientServer =
                    GradientUtil.gradient(
                            "PREMIUM",
                            ColorUtil.gradientGui(90),
                            ThemeEditor.getColor(ThemeSettings.PREMIUM),
                            3,
                            35.0F);
            Fonts.sf_regular[12].drawText(
                    stack,
                    gradientServer,
                    this.getWidth()
                            + this.getX()
                            - Fonts.sf_regular[12].getWidth("PREMIUM")
                            - 18.0F,
                    textY + 3.0F,
                    ThemeEditor.getColor(ThemeSettings.PREMIUM));
        }

        if (this.open && !this.elements.isEmpty() && this.animation.getValue() > 0.6) {
            int sepColor =
                    ColorUtil.multAlpha(
                            ThemeEditor.getColor(ThemeSettings.SEPARATOR),
                            alpha * ((this.animation.getValue() - 0.6F) / 0.4F));
            RenderUtil.drawRoundedRectangle(
                    this.getX(), this.getY() + 17.5F, this.getWidth(), 0.5F, 0.0F, sepColor);
        }

        String bindText = this.bind ? "..." : (this.module.bind > 0 ? this.module.bindLabel() : "");
        if (!bindText.isEmpty()) Fonts.sf_regular[12].drawString(stack, bindText,
                this.getX() + this.getWidth() - Fonts.sf_regular[12].getWidth(bindText) - 6,
                this.getY() + 8.2F, ColorUtil.multAlpha(ThemeEditor.getColor(ThemeSettings.TEXT_INACTIVE), alpha));

        this.drawComponents(stack, mouseX, mouseY);
        super.render(stack, mouseX, mouseY, alpha);
    }

    public void drawComponents(MatrixStack stack, float mouseX, float mouseY) {
        this.animation.update(this.open ? 1.0F : 0.0F);
        this.alphaAnimation.update(this.open ? 1.0F : 0.0F);
        if (this.animation.getValue() > 0.01) {
            ScissorUtil.start(this.getX(), this.getY(), this.getWidth(), this.getHeight());
            float baseYOffset = -8.0F * (1.0F - this.animation.getValue());
            float baseY = this.getY() + 21.0F + baseYOffset;
            float currentYOffset = 0.0F;

            for (Element element : this.elements) {
                float visibleValue = element.getVisibilityAnimation();
                if (visibleValue > 0.0F) {
                    float offsetY = -8.0F * (1.0F - visibleValue);
                    float targetY = baseY + currentYOffset + offsetY;
                    float currentY = baseY + (targetY - baseY) * this.animation.getValue();
                    element.setX(this.getX());
                    element.setY(currentY);
                    element.setWidth(this.getWidth());
                    float alphaFade = this.alphaAnimation.getValue() * visibleValue;
                    element.render(stack, mouseX, mouseY, alphaFade);
                    currentYOffset += element.getHeight() * visibleValue;
                }
            }

            ScissorUtil.end();
        }
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        for (Element element : this.elements) {
            if (element.isVisible()) {
                element.keyPressed(keyCode, scanCode, modifiers);
            }
        }

        super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void charTyped(char codePoint, int modifiers) {
        for (Element element : this.elements) {
            if (element.isVisible()) {
                element.charTyped(codePoint, modifiers);
            }
        }

        super.charTyped(codePoint, modifiers);
    }

    @Override
    public void mouseClicked(float mouseX, float mouseY, int button) {
        if (this.isInScissorZone(mouseX, mouseY) && this.isHovered(mouseX, mouseY, 15.0F)) {
            if (button == 0) {
                this.module.toggle();
            } else if (button == 1) {
                if (!this.elements.isEmpty()) {
                    this.open = !this.open;
                    if (this.open) {
                        ClientSounds.getInstance().playSettingsMenuOpenSound();
                    } else {
                        ClientSounds.getInstance().playSettingsMenuCloseSound();
                    }
                }
            } else if (button == 2) {
                this.bind = !this.bind;
            }
        }

        if (this.open
                && this.animation.getValue() > 0.99F
                && this.isInScissorZone(mouseX, mouseY)) {
            for (int i = this.elements.size() - 1; i >= 0; i--) {
                Element element = this.elements.get(i);
                if (element.isVisible()
                        && !(element.getVisibilityAnimation() < 0.99F)
                        && element.isHovered(mouseX, mouseY)) {
                    element.mouseClicked(mouseX, mouseY, button);
                    break;
                }
            }
        }

        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (this.open) {
            for (Element element : this.elements) {
                if (element.isVisible() && element.mouseScrolled(mouseX, mouseY, delta)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean mouseDragged(
            double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.open) {
            for (Element element : this.elements) {
                if (element.isVisible()
                        && element.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isInScissorZone(float mouseX, float mouseY) {
        return this.getPanel() == null
                ? false
                : MathUtil.isHovered(
                        mouseX,
                        mouseY,
                        this.getPanel().getX(),
                        this.getPanel().getY() + 28.0F,
                        this.getPanel().getWidth(),
                        this.getPanel().getHeight() - 35.0F);
    }

    @Override
    public void mouseReleased(float mouseX, float mouseY, int button) {
        for (Element element : this.elements) {
            element.mouseReleased(mouseX, mouseY, button);
        }

        super.mouseReleased(mouseX, mouseY, button);
    }
}
