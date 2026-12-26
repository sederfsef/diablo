package diadlo.ui.clickgui.component.mouse;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.module.impl.misc.ClickGui;
import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.ui.clickgui.component.mouse.colorpicker.GuiMouseClickedColorPicker;
import diadlo.ui.clickgui.component.mouse.module.GuiMouseClickedModule;
import diadlo.ui.clickgui.component.render.GuiRenderModePopup;
import diadlo.utils.math.MathHelper;
import diadlo.utils.render.math.ScaledResolution;

@Environment(EnvType.CLIENT)
public class GuiMouseClicked extends GuiScreen {
    public static boolean mouseClicked(
            Renderer2D renderer2D, double pMouseX, double pMouseY, int pButton) {
        int mouseX = (int) pMouseX;
        int mouseY = (int) pMouseY;
        ScaledResolution sr = new ScaledResolution(GuiScreen.mc);
        GuiScreen.x = (int) MathHelper.clamp(GuiScreen.x, 0.0F, sr.getWidth() - GuiScreen.width);
        GuiScreen.y = (int) MathHelper.clamp(GuiScreen.y, 0.0F, sr.getHeight() - GuiScreen.height);
        ClickGui clickGuiModule =
                (ClickGui)
                        Diadlo.get.manager.module.stream()
                                .filter(m -> m instanceof ClickGui)
                                .findFirst()
                                .orElse(null);
        if (!GuiScreen.exit) {
            if (GuiMouseClickedColorPicker.mouseClickedColorPicker(mouseX, mouseY, pButton)) {
                if (GuiScreen.activeModeSetting != null) {
                    GuiScreen.activeModeSetting.opened = false;
                    GuiScreen.activeModeSetting = null;
                }

                return true;
            }

            if (GuiScreen.activeModeSetting != null
                    && GuiScreen.activeModeSetting.opened
                    && pButton == 0) {
                if (GuiRenderModePopup.isHovered(mouseX, mouseY)) {
                    int hoveredIndex = GuiRenderModePopup.getHoveredIndex(mouseX, mouseY);
                    if (hoveredIndex >= 0) {
                        GuiScreen.activeModeSetting.currentMode =
                                GuiScreen.activeModeSetting.modes.get(hoveredIndex);
                        GuiScreen.activeModeSetting.index = hoveredIndex;
                        GuiScreen.activeModeSetting.opened = false;
                        if (Diadlo.get.configManager != null) {
                            Diadlo.get.configManager.autoSave();
                        }

                        GuiScreen.activeModeSetting = null;
                        return true;
                    }
                }

                GuiScreen.activeModeSetting.opened = false;
                GuiScreen.activeModeSetting = null;
                return true;
            }

            if (GuiMouseClickedModule.mouseClickedModule(renderer2D, mouseX, mouseY, pButton)) {
                return true;
            }
        }

        if (GuiScreen.activeModeSetting != null) {
            GuiScreen.activeModeSetting.opened = false;
            GuiScreen.activeModeSetting = null;
        }

        if (GuiScreen.activeBindSetting != null && pButton >= 0) {
            int mouseKey = -100 - pButton;
            GuiScreen.activeBindSetting.key = mouseKey;
            GuiScreen.activeBindSetting.active = false;
            GuiScreen.activeBindSetting = null;
            if (Diadlo.get.configManager != null) {
                Diadlo.get.configManager.autoSave();
            }

            return true;
        } else {
            return false;
        }
    }
}
