package diadlo.ui.Interface.elements.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SaturationBarRender {
    private static final Identifier FOOD_EMPTY = Identifier.ofVanilla("hud/food_empty");
    private static final Identifier FOOD_FULL = Identifier.ofVanilla("hud/food_full");
    private static final Identifier FOOD_HALF = Identifier.ofVanilla("hud/food_half");
    private static final Identifier FOOD_EMPTY_HUNGER =
            Identifier.ofVanilla("hud/food_empty_hunger");
    private static final Identifier FOOD_FULL_HUNGER = Identifier.ofVanilla("hud/food_full_hunger");
    private static final Identifier FOOD_HALF_HUNGER = Identifier.ofVanilla("hud/food_half_hunger");

    public static void render(DrawContext context, PlayerEntity player, int top, int right) {
        if (player != null && context != null && !player.isCreative() && !player.isSpectator()) {
            float saturation = player.getHungerManager().getSaturationLevel();
            if (!(saturation < 0.5F)) {
                boolean hasHungerEffect = player.hasStatusEffect(StatusEffects.HUNGER);
                Identifier emptyIcon = hasHungerEffect ? FOOD_EMPTY_HUNGER : FOOD_EMPTY;
                Identifier fullIcon = hasHungerEffect ? FOOD_FULL_HUNGER : FOOD_FULL;
                Identifier halfIcon = hasHungerEffect ? FOOD_HALF_HUNGER : FOOD_HALF;
                int fullIcons = (int) (saturation / 2.0F);
                boolean hasHalfIcon = saturation % 2.0F >= 1.0F;
                int totalIcons =
                        fullIcons
                                + (hasHalfIcon || saturation < 1.0F && saturation >= 0.5F ? 1 : 0);
                totalIcons = Math.min(totalIcons, 10);
                int y = top - 10;

                for (int idx = 0; idx < totalIcons; idx++) {
                    int x = right - idx * 8 - 9;
                    context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, emptyIcon, x, y, 9, 9);
                    if (idx < fullIcons) {
                        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, fullIcon, x, y, 9, 9);
                    } else if (idx == fullIcons && (hasHalfIcon || saturation < 1.0F)) {
                        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, halfIcon, x, y, 9, 9);
                    }
                }
            }
        }
    }
}
