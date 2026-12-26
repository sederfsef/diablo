package diadlo.ui.clickgui.component.main;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.module.api.Category;
import diadlo.ui.clickgui.GuiScreen;
import diadlo.ui.clickgui.component.render.GuiRenderMain;

@Environment(EnvType.CLIENT)
public class GuiMouseScrolled extends GuiScreen {
    public static boolean mouseScrolled(
            double pMouseX, double pMouseY, double pScrollX, double pScrollY) {
        float mouseX = (float) pMouseX;
        float mouseY = (float) pMouseY;
        if (!GuiScreen.exit) {
            int panels = GuiScreen.categories.length;

            for (int p = 0; p < panels; p++) {
                float panelX = GuiScreen.x + p * 111.0F;
                float contentY = GuiScreen.y + 8.0F;
                float contentH = 202.0F;
                if (GuiRenderMain.isHovered(mouseX, mouseY, panelX, contentY, 105.0F, contentH)) {
                    Category category = GuiScreen.categories[p];
                    if (GuiScreen.getCategorySettingsState(category).openedModule != null) {
                        GuiScreen.getModuleSettingsPanelScroll(category).handleScroll(pScrollY);
                    } else if (GuiScreen.getCategorySettingsState(category).isAnimatingOut()) {
                        GuiScreen.getModuleSettingsPanelScroll(category).handleScroll(pScrollY);
                    } else {
                        GuiScreen.getPanelScrollUtil(category).handleScroll(pScrollY);
                    }

                    return true;
                }
            }
        }

        return false;
    }
}
