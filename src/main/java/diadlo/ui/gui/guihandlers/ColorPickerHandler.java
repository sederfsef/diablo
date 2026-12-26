package diadlo.ui.gui.guihandlers;

import net.minecraft.client.util.math.MatrixStack;

import diadlo.ui.gui.Panel;
import diadlo.ui.gui.elements.Element;
import diadlo.ui.gui.elements.ModuleElement;
import diadlo.ui.gui.elements.impl.ColorElement;
import diadlo.ui.gui.elements.impl.ColorPickerElement;
import diadlo.ui.gui.themes.ThemeEditor;
import diadlo.ui.gui.util.MathUtil;

import java.util.List;

public class ColorPickerHandler {
    private final List<Panel> panels;

    public ColorPickerHandler(List<Panel> panels) {
        this.panels = panels;
    }

    public void render(MatrixStack matrixStack, int mouseX, int mouseY) {
        for (Panel panel : this.panels) {
            if (!this.isPanelHidden(panel)) {
                if (panel instanceof ThemeEditor themeEditor) {
                    for (ColorElement ce : themeEditor.getColorPickers()) {
                        ColorPickerElement picker = ce.getColorPicker();
                        if (picker.isColorPickMode() || picker.getOpenAnimation().isAlive()) {
                            picker.setX(ce.getX() + 110.0F);
                            picker.setY(ce.getY());
                            picker.render(matrixStack, mouseX, mouseY);
                        }
                    }
                } else {
                    for (ModuleElement module : panel.getModules()) {
                        for (Element elem : module.getElements()) {
                            if (elem instanceof ColorElement cex) {
                                ColorPickerElement picker = cex.getColorPicker();
                                if (picker.isColorPickMode()
                                        || picker.getOpenAnimation().isAlive()) {
                                    picker.setX(cex.getX() + cex.getWidth() - 7.0F);
                                    picker.setY(cex.getY() - 3.0F);
                                    picker.render(matrixStack, mouseX, mouseY);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean handleMouseClicked(float mouseX, float mouseY, int button) {
        boolean isColorPickerOpen = false;
        ColorPickerElement activeEyedropperPicker = null;

        for (Panel panel : this.panels) {
            if (!this.isPanelHidden(panel)) {
                if (panel instanceof ThemeEditor themeEditor) {
                    for (ColorElement ce : themeEditor.getColorPickers()) {
                        ColorPickerElement picker = ce.getColorPicker();
                        if (picker.isColorPickMode()) {
                            isColorPickerOpen = true;
                            if (picker.isEyeDropperActive()) {
                                activeEyedropperPicker = picker;
                            }
                        }
                    }
                } else {
                    for (ModuleElement module : panel.getModules()) {
                        for (Element elem : module.getElements()) {
                            if (elem instanceof ColorElement cex) {
                                ColorPickerElement picker = cex.getColorPicker();
                                if (picker.isColorPickMode()) {
                                    isColorPickerOpen = true;
                                    if (picker.isEyeDropperActive()) {
                                        activeEyedropperPicker = picker;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeEyedropperPicker != null) {
            activeEyedropperPicker.mouseClicked(mouseX, mouseY);
            return true;
        } else {
            for (Panel panelx : this.panels) {
                if (!this.isPanelHidden(panelx)) {
                    if (panelx instanceof ThemeEditor themeEditor) {
                        for (ColorElement cexx : themeEditor.getColorPickers()) {
                            ColorPickerElement picker = cexx.getColorPicker();
                            if (picker.isColorPickMode()) {
                                float pickerWidth =
                                        93.0F + (picker.getSetting().alphaBar ? 0.0F : -7.0F);
                                float pickerHeight = 90.0F;
                                if (MathUtil.isHovered(
                                        mouseX,
                                        mouseY,
                                        picker.getX() + 7.0F,
                                        picker.getY(),
                                        pickerWidth,
                                        pickerHeight)) {
                                    picker.mouseClicked(mouseX, mouseY);
                                    return true;
                                }
                            }

                            float effectiveY = cexx.getY();
                            float scissorTop = themeEditor.getY() + 60.0F;
                            float scissorBottom =
                                    themeEditor.getY() + themeEditor.getHeight() + 13.0F;
                            if (cexx.isVisible()
                                    && button == 0
                                    && MathUtil.isHovered(
                                            mouseX,
                                            mouseY,
                                            cexx.getX() + 2.5F,
                                            cexx.getY() - 3.5F,
                                            cexx.getWidth() - 5.5F,
                                            cexx.getHeight())
                                    && effectiveY >= scissorTop
                                    && effectiveY + cexx.getHeight() <= scissorBottom) {
                                for (ColorElement otherCe : themeEditor.getColorPickers()) {
                                    if (otherCe != cexx
                                            && otherCe.getColorPicker().isColorPickMode()) {
                                        otherCe.getColorPicker().onClose();
                                    }
                                }

                                picker.setColorPickMode(!picker.isColorPickMode());
                                return true;
                            }
                        }
                    } else {
                        for (ModuleElement module : panelx.getModules()) {
                            for (Element elemx : module.getElements()) {
                                if (elemx instanceof ColorElement cexx) {
                                    ColorPickerElement pickerx = cexx.getColorPicker();
                                    if (pickerx.isColorPickMode()) {
                                        float pickerWidth =
                                                93.0F
                                                        + (pickerx.getSetting().alphaBar
                                                                ? 0.0F
                                                                : -7.0F);
                                        float pickerHeight = 90.0F;
                                        if (MathUtil.isHovered(
                                                mouseX,
                                                mouseY,
                                                pickerx.getX() + 7.0F,
                                                pickerx.getY() - 2.0F,
                                                pickerWidth,
                                                pickerHeight + 1.0F)) {
                                            pickerx.mouseClicked(mouseX, mouseY);
                                            return true;
                                        }
                                    }

                                    float scissorTop = panelx.getY() + 28.0F;
                                    float scissorBottom =
                                            panelx.getY() + 28.0F + panelx.getHeight() - 35.0F;
                                    float effectiveY = cexx.getY();
                                    if (cexx.isVisible()
                                            && button == 0
                                            && module.isOpen()
                                            && MathUtil.isHovered(
                                                    mouseX,
                                                    mouseY,
                                                    cexx.getX(),
                                                    cexx.getY() - 1.0F,
                                                    cexx.getWidth(),
                                                    cexx.getHeight() - 7.0F)
                                            && effectiveY >= scissorTop
                                            && effectiveY + cexx.getHeight() <= scissorBottom) {
                                        for (Panel otherPanel : this.panels) {
                                            if (!this.isPanelHidden(otherPanel)) {
                                                for (ModuleElement otherModule :
                                                        otherPanel.getModules()) {
                                                    for (Element otherElem :
                                                            otherModule.getElements()) {
                                                        if (otherElem
                                                                        instanceof
                                                                        ColorElement otherCex
                                                                && otherCex != cexx
                                                                && otherCex.getColorPicker()
                                                                        .isColorPickMode()) {
                                                            otherCex.getColorPicker().onClose();
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        pickerx.setColorPickMode(!pickerx.isColorPickMode());
                                        return true;
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isColorPickerOpen && (button == 1 || button == 2)) {
                this.closeAllPickers();
                return true;
            } else if (isColorPickerOpen && button == 0) {
                this.closeAllPickers();
                return true;
            } else {
                return false;
            }
        }
    }

    public void closeAllPickers() {
        for (Panel panel : this.panels) {
            if (!this.isPanelHidden(panel)) {
                if (panel instanceof ThemeEditor themeEditor) {
                    for (ColorElement ce : themeEditor.getColorPickers()) {
                        ColorPickerElement picker = ce.getColorPicker();
                        if (picker.isColorPickMode()) {
                            picker.onClose();
                        }
                    }
                } else {
                    for (ModuleElement module : panel.getModules()) {
                        for (Element elem : module.getElements()) {
                            if (elem instanceof ColorElement cex) {
                                ColorPickerElement picker = cex.getColorPicker();
                                if (picker.isColorPickMode()) {
                                    picker.onClose();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean hasOpenColorPicker(Panel panel) {
        if (panel instanceof ThemeEditor themeEditor) {
            for (ColorElement ce : themeEditor.getColorPickers()) {
                if (ce.getColorPicker().isColorPickMode()) {
                    return true;
                }
            }
        } else {
            for (ModuleElement module : panel.getModules()) {
                for (Element elem : module.getElements()) {
                    if (elem instanceof ColorElement cex
                            && cex.getColorPicker().isColorPickMode()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean isPanelHidden(Panel panel) {
        return panel instanceof ThemeEditor;
    }
}
