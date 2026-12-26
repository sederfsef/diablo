package diadlo.ui.clickgui.component.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;

@Environment(EnvType.CLIENT)
public class GuiRenderLines extends GuiScreen {
    public static void renderLines(Renderer2D renderer2D, float mainAlpha) {}
}
