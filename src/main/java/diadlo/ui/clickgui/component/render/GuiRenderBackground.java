package diadlo.ui.clickgui.component.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;

import diadlo.renderengine.render.Renderer2D;
import diadlo.ui.clickgui.GuiScreen;

@Environment(EnvType.CLIENT)
public class GuiRenderBackground extends GuiScreen {
    public static void renderBackground(Renderer2D renderer2D, MatrixStack pose, float mainAlpha) {}
}
