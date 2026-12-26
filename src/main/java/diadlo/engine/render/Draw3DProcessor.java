package diadlo.engine.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

import diadlo.engine.config.BaseProcessor;

public class Draw3DProcessor extends BaseProcessor {
    @Override
    public void setup() {}

    @Override
    public void unSetup() {}

    public void a(
            DrawContext context,
            ItemStack stack,
            float x,
            float y,
            int z,
            float alpha,
            float scale,
            boolean overlay) {
        if (stack != null && !stack.isEmpty()) {
            try {
                context.getMatrices().pushMatrix();
                context.getMatrices().translate(x, y);
                context.getMatrices().scale(scale, scale);
                context.drawItem(stack, 0, 0);
                context.getMatrices().popMatrix();
            } catch (Throwable var10) {
            }
        }
    }
}
