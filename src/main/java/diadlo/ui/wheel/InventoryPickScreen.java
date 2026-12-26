package diadlo.ui.wheel;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;

import java.util.function.Predicate;

@Environment(EnvType.CLIENT)
public class InventoryPickScreen extends InventoryScreen {
    private final WheelScreen parent;
    private final Predicate<ItemStack> filter;

    public InventoryPickScreen(WheelScreen parent) {
        this(parent, null);
    }

    public InventoryPickScreen(WheelScreen parent, Predicate<ItemStack> filter) {
        super(MinecraftClient.getInstance().player);
        this.parent = parent;
        this.filter = filter;
    }

    public boolean shouldPause() {
        return false;
    }

    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0 && this.handler != null) {
            double mouseX = click.x();
            double mouseY = click.y();

            for (Slot slot : ((PlayerScreenHandler) this.handler).slots) {
                if (slot != null
                        && slot.isEnabled()
                        && this.isPointOverSlot(slot, mouseX, mouseY)) {
                    if (slot.hasStack()) {
                        ItemStack picked = slot.getStack();
                        if (!picked.isEmpty() && !picked.isOf(Items.AIR)) {
                            if (this.filter != null && !this.filter.test(picked)) {
                                return true;
                            }

                            this.parent.onItemPicked(picked);
                            return true;
                        }
                    }
                    break;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    private boolean isPointOverSlot(Slot slot, double pointX, double pointY) {
        int x = this.x + slot.x;
        int y = this.y + slot.y;
        return pointX >= x - 1 && pointX < x + 16 + 1 && pointY >= y - 1 && pointY < y + 16 + 1;
    }

    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }
}
