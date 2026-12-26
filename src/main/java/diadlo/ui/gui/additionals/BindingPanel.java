package diadlo.ui.gui.additionals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import diadlo.module.api.Module;
import diadlo.ui.gui.animate.AnimationUtil;
import diadlo.ui.gui.animate.Easings;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.elements.ModuleElement;
import diadlo.ui.gui.elements.impl.BooleanElement;
import diadlo.ui.gui.font.Fonts;
import diadlo.ui.gui.render.BlurUtil;
import diadlo.ui.gui.render.ColorUtil;
import diadlo.ui.gui.render.RenderUtil;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.themes.ThemeSettings;
import diadlo.ui.gui.util.ClientSounds;
import diadlo.ui.gui.util.KeyMapper;
import diadlo.ui.gui.util.MathUtil;

public class BindingPanel {
    private final Element element;
    private final AnimationUtil animation = new AnimationUtil(0.0F, 6.0F, Easings.QUAD_IN_OUT);
    private final AnimationUtil strikeAnimation = new AnimationUtil(0.0F, 6.0F, Easings.LINEAR);
    private final AnimationUtil toggleModeAnimation = new AnimationUtil(0.0F, 5.0F, Easings.LINEAR);
    private final AnimationUtil hideTooltipAnimation =
            new AnimationUtil(0.0F, 10.0F, Easings.LINEAR);
    private final AnimationUtil resetTooltipAnimation =
            new AnimationUtil(0.0F, 10.0F, Easings.LINEAR);
    private float x;
    private float y;
    private final float width = 70.0F;
    private final float height = 18.0F;
    private boolean waitingForKey = false;
    public boolean shouldClose = false;
    private static final Identifier BIN_ICON = Identifier.of("diadlo", "icons/gui/bin.png");

    public BindingPanel(Element element) {
        this.element = element;
        this.x = element.getX() + element.getWidth();
        this.y = element.getY() + 4.0F;
        boolean isVisible =
                element instanceof ModuleElement
                        ? ((ModuleElement) element).getModule().isKeybindvisible()
                        : ((BooleanElement) element).getSetting().isKeybindvisible();
        this.strikeAnimation.setValue(isVisible ? 0.0F : 1.0F);
    }

    public Element getElement() {
        return this.element;
    }

    public void render(MatrixStack matrixStack) {
        Module.ToggleMode currentMode =
                this.element instanceof ModuleElement
                        ? ((ModuleElement) this.element).getModule().getToggleMode()
                        : ((BooleanElement) this.element).getSetting().getToggleMode();
        this.toggleModeAnimation.setSpeed(5.0F);
        this.toggleModeAnimation.setEasing(Easings.LINEAR);
        this.toggleModeAnimation.update(currentMode == Module.ToggleMode.HOLD ? 1.0F : 0.0F);
        float tmValue = this.toggleModeAnimation.getValue();
        if (this.shouldClose && this.animation.getValue() <= 0.01) {
            if (this.element instanceof ModuleElement) {
                ((ModuleElement) this.element).setBind(false);
            } else if (this.element instanceof BooleanElement) {
                ((BooleanElement) this.element).setBind(false);
            }

            this.shouldClose = false;
            this.waitingForKey = false;
        }

        this.animation.setSpeed(6.0F);
        this.animation.setEasing(Easings.QUAD_IN_OUT);
        this.animation.update(
                this.shouldClose
                        ? 0.0F
                        : ((this.element instanceof ModuleElement
                                        ? ((ModuleElement) this.element).isBind()
                                        : ((BooleanElement) this.element).isBind())
                                ? 1.0F
                                : 0.0F));
        if (!(this.animation.getValue() <= 0.0F)) {
            RenderUtil.scaleStart(this.x + 35.0F, this.y + 9.0F, this.animation.getValue());
            BlurUtil.drawBlurredRoundedRectangle(
                    this.x,
                    this.y,
                    70.0F,
                    18.0F,
                    4.0F,
                    ThemeEditor.getColor(ThemeSettings.MAIN),
                    1.0F);
            RenderUtil.drawOutlineRectangle(
                    this.x,
                    this.y,
                    70.0F,
                    18.0F,
                    4.0F,
                    ThemeEditor.getColor(ThemeSettings.OUTLINE),
                    ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F);
            Fonts.sf_medium[14].drawString(
                    matrixStack,
                    "Keybind",
                    this.x + 5.0F,
                    this.y + 7.0F,
                    ThemeEditor.getColor(ThemeSettings.TEXT));
            MinecraftClient mc = MinecraftClient.getInstance();
            float mouseX = 0.0F;
            float mouseY = 0.0F;
            if (mc.getWindow() != null) {
                mouseX =
                        (float)
                                (mc.mouse.getX()
                                        * mc.getWindow().getScaledWidth()
                                        / mc.getWindow().getWidth());
                mouseY =
                        (float)
                                (mc.mouse.getY()
                                        * mc.getWindow().getScaledHeight()
                                        / mc.getWindow().getHeight());
            }

            boolean isVisibleHovered =
                    MathUtil.isHovered(mouseX, mouseY, this.x + 23.5F, this.y + 4.0F, 9.0F, 8.0F);
            this.hideTooltipAnimation.setSpeed(10.0F);
            this.hideTooltipAnimation.setEasing(Easings.LINEAR);
            float prevResetAlpha = this.resetTooltipAnimation.getValue();
            if (isVisibleHovered && prevResetAlpha <= 0.0F) {
                this.hideTooltipAnimation.update(1.0F);
            } else {
                this.hideTooltipAnimation.update(0.0F);
            }

            float hideAlpha = this.hideTooltipAnimation.getValue();
            boolean isVisible =
                    this.element instanceof ModuleElement
                            ? ((ModuleElement) this.element).getModule().isKeybindvisible()
                            : ((BooleanElement) this.element).getSetting().isKeybindvisible();
            this.strikeAnimation.setSpeed(6.0F);
            this.strikeAnimation.setEasing(Easings.LINEAR);
            this.strikeAnimation.update(isVisible ? 0.0F : 1.0F);
            float prog = this.strikeAnimation.getValue();
            int iconColor =
                    ColorUtil.interpolate(
                            ThemeEditor.getColor(ThemeSettings.INDICATOR_INACTIVE),
                            ThemeEditor.getColor(ThemeSettings.INDICATOR),
                            prog);
            boolean isBinHovered =
                    MathUtil.isHovered(mouseX, mouseY, this.x + 34.0F, this.y + 5.0F, 8.0F, 8.0F);
            this.resetTooltipAnimation.setSpeed(10.0F);
            this.resetTooltipAnimation.setEasing(Easings.LINEAR);
            if (isBinHovered && hideAlpha <= 0.0F) {
                this.resetTooltipAnimation.update(1.0F);
            } else {
                this.resetTooltipAnimation.update(0.0F);
            }

            float resetAlpha = this.resetTooltipAnimation.getValue();
            if (resetAlpha > 0.0F) {
                float widthReset = Fonts.sf_medium[12].getWidth("Сбросить") + 4.0F;
                BlurUtil.drawBlurredRoundedRectangle(
                        this.x + 33.0F,
                        this.y - 4.5F,
                        widthReset,
                        9.0F,
                        1.0F,
                        ThemeEditor.getColor(ThemeSettings.TOOLTIP_BG),
                        resetAlpha);
                int textColor = ThemeEditor.getColor(ThemeSettings.TEXT);
                int textColorWithAlpha =
                        ColorUtil.applyOpacity(textColor, (int) (resetAlpha * 255.0F));
                Fonts.sf_medium[12].drawString(
                        matrixStack, "Сбросить", this.x + 35.0F, this.y - 1.0F, textColorWithAlpha);
            }

            RenderUtil.drawImage2D(
                    BIN_ICON,
                    this.x + 34.0F,
                    this.y + 5.0F,
                    8.0F,
                    8.0F,
                    ThemeEditor.getColor(ThemeSettings.INDICATOR));
            int currentBind =
                    this.element instanceof ModuleElement
                            ? ((ModuleElement) this.element).getModule().getBind()
                            : ((BooleanElement) this.element).getSetting().getBind();
            RenderUtil.drawRoundedRectangle(
                    this.x + 43.0F,
                    this.y + 4.0F,
                    23.0F,
                    10.0F,
                    2.0F,
                    this.waitingForKey
                            ? ThemeEditor.getColor(ThemeSettings.BUTTON)
                            : ThemeEditor.getColor(ThemeSettings.BUTTON_INACTIVE));
            RenderUtil.drawOutlineRectangle(
                    this.x + 43.0F,
                    this.y + 4.0F,
                    23.0F,
                    10.0F,
                    2.0F,
                    ThemeEditor.getColor(ThemeSettings.OUTLINE),
                    ThemeEditor.getAlpha(ThemeSettings.OUTLINE) / 255.0F);
            String bindStr =
                    this.waitingForKey
                            ? "..."
                            : (currentBind <= 0 && currentBind >= -100
                                    ? "None"
                                    : KeyMapper.getKey(currentBind));
            float textX = this.x + 42.5F + (23.0F - Fonts.sf_medium[12].getWidth(bindStr)) / 2.0F;
            float textY = this.y + 4.0F + (10.0F - Fonts.sf_medium[12].getHeight()) / 2.0F + 1.0F;
            Fonts.sf_medium[12].drawString(
                    matrixStack, bindStr, textX, textY, ThemeEditor.getColor(ThemeSettings.TEXT));
            RenderUtil.scaleEnd();
        }
    }

    public boolean mouseClicked(float mouseX, float mouseY, int button) {
        boolean isBinding =
                this.element instanceof ModuleElement
                        ? ((ModuleElement) this.element).isBind()
                        : ((BooleanElement) this.element).isBind();
        if (!isBinding || this.animation.getValue() < 0.1) {
            return false;
        } else if (this.waitingForKey) {
            if (MathUtil.isHovered(mouseX, mouseY, this.x + 34.0F, this.y + 5.0F, 8.0F, 8.0F)
                    && button == 0) {
                if (this.element instanceof ModuleElement) {
                    ((ModuleElement) this.element).getModule().setBind(-1);
                } else if (this.element instanceof BooleanElement) {
                    ((BooleanElement) this.element).getSetting().setBind(-1);
                }

                this.waitingForKey = false;
                return true;
            } else if (MathUtil.isHovered(
                            mouseX, mouseY, this.x + 43.0F, this.y + 4.0F, 23.0F, 10.0F)
                    && button == 0) {
                this.waitingForKey = false;
                return true;
            } else if (button == 0 || button == 1) {
                return true;
            } else if (button >= 1) {
                int mouseKey = -100 - button;
                if (this.element instanceof ModuleElement) {
                    ((ModuleElement) this.element).getModule().setBind(mouseKey);
                } else if (this.element instanceof BooleanElement) {
                    ((BooleanElement) this.element).getSetting().setBind(mouseKey);
                }

                this.waitingForKey = false;
                return true;
            } else {
                return true;
            }
        } else if (MathUtil.isHovered(mouseX, mouseY, this.x, this.y, 70.0F, 18.0F)) {
            if (MathUtil.isHovered(mouseX, mouseY, this.x + 43.0F, this.y + 4.0F, 23.0F, 10.0F)
                    && button == 0) {
                this.waitingForKey = true;
                ClientSounds.getInstance().playBindWaitSound();
                return true;
            } else if (MathUtil.isHovered(mouseX, mouseY, this.x + 34.0F, this.y + 5.0F, 8.0F, 8.0F)
                    && button == 0) {
                if (this.element instanceof ModuleElement) {
                    ((ModuleElement) this.element).getModule().setBind(-1);
                } else if (this.element instanceof BooleanElement) {
                    ((BooleanElement) this.element).getSetting().setBind(-1);
                }

                ClientSounds.getInstance().playBindRemoveSound();
                return true;
            } else {
                return true;
            }
        } else {
            this.shouldClose = true;
            return true;
        }
    }

    public void keyPressed(int keyCode) {
        if (this.waitingForKey) {
            if (keyCode != 256 && keyCode != 261 && keyCode != 259) {
                if (keyCode != -1 && keyCode != 0 && keyCode != 1) {
                    if (this.element instanceof ModuleElement) {
                        ((ModuleElement) this.element).getModule().setBind(keyCode);
                    } else if (this.element instanceof BooleanElement) {
                        ((BooleanElement) this.element).getSetting().setBind(keyCode);
                    }

                    ClientSounds.getInstance().playBindSuccessSound();
                }
            } else {
                if (this.element instanceof ModuleElement) {
                    ((ModuleElement) this.element).getModule().setBind(-1);
                } else if (this.element instanceof BooleanElement) {
                    ((BooleanElement) this.element).getSetting().setBind(-1);
                }

                ClientSounds.getInstance().playBindRemoveSound();
            }

            this.waitingForKey = false;
        } else if (keyCode == 256) {
            this.shouldClose = true;
        }
    }

    public void updatePosition(float x, float y) {
        float yOffset = this.element instanceof BooleanElement ? -4.0F : 0.0F;
        this.x = x;
        this.y = y + yOffset;
    }

    public boolean isClosed() {
        return this.animation.getValue() <= 0.01F;
    }
}
