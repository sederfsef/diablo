package diadlo.utils.inventory;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import java.util.Locale;

@Environment(EnvType.CLIENT)
public final class ContainerTransfer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private ContainerTransfer() {}

    public static int containerSlotCount(ScreenHandler handler) {
        if (handler instanceof GenericContainerScreenHandler generic) {
            return generic.getRows() * 9;
        } else {
            return handler instanceof ShulkerBoxScreenHandler ? 27 : -1;
        }
    }

    public static boolean isSupported(ScreenHandler handler) {
        return containerSlotCount(handler) > 0;
    }

    public static void storeAll() {
        ScreenHandler handler = handler();
        int count = containerSlotCount(handler);
        if (count >= 0) {
            for (int slot = count; slot < handler.slots.size(); slot++) {
                if (handler.getSlot(slot).hasStack()) {
                    click(handler, slot, 0, SlotActionType.QUICK_MOVE);
                }
            }
        }
    }

    public static void takeAll() {
        ScreenHandler handler = handler();
        int count = containerSlotCount(handler);
        if (count >= 0) {
            for (int slot = 0; slot < count && slot < handler.slots.size(); slot++) {
                if (handler.getSlot(slot).hasStack()) {
                    click(handler, slot, 0, SlotActionType.QUICK_MOVE);
                }
            }
        }
    }

    public static void dropAll() {
        ScreenHandler handler = handler();
        int count = containerSlotCount(handler);
        if (count >= 0) {
            for (int slot = 0; slot < count && slot < handler.slots.size(); slot++) {
                if (handler.getSlot(slot).hasStack()) {
                    click(handler, slot, 1, SlotActionType.THROW);
                }
            }
        }
    }

    public static boolean hasContainerItems() {
        ScreenHandler handler = handler();
        int count = containerSlotCount(handler);
        if (count < 0) {
            return false;
        } else {
            for (int slot = 0; slot < count && slot < handler.slots.size(); slot++) {
                if (handler.getSlot(slot).hasStack()) {
                    return true;
                }
            }

            return false;
        }
    }

    public static boolean hasPlayerItems() {
        ScreenHandler handler = handler();
        int count = containerSlotCount(handler);
        if (count < 0) {
            return false;
        } else {
            for (int slot = count; slot < handler.slots.size(); slot++) {
                if (handler.getSlot(slot).hasStack()) {
                    return true;
                }
            }

            return false;
        }
    }

    public static boolean isBlockedContainer() {
        if (mc.currentScreen == null) {
            return false;
        } else {
            String title =
                    mc.currentScreen.getTitle() != null
                            ? mc.currentScreen.getTitle().getString()
                            : "";
            if (isBlockedTitle(title)) {
                return true;
            } else {
                ScreenHandler handler = handler();
                if (handler instanceof GenericContainerScreenHandler generic
                        && generic.getRows() >= 6
                        && handler.slots.size() > 49) {
                    ItemStack refresh = handler.getSlot(49).getStack();
                    if (!refresh.isEmpty()
                            && (refresh.isOf(Items.CLOCK) || refresh.isOf(Items.NETHER_STAR))) {
                        return true;
                    }
                }

                return false;
            }
        }
    }

    private static boolean isBlockedTitle(String rawTitle) {
        if (rawTitle == null) {
            return false;
        } else {
            String title = rawTitle.toLowerCase(Locale.ROOT).trim();
            return title.contains("аукцион")
                    || title.contains("auction")
                    || title.contains("поиск")
                    || title.contains("search")
                    || title.contains("хранилище")
                    || title.contains("магазин")
                    || title.contains("shop")
                    || title.contains("market");
        }
    }

    private static void click(ScreenHandler handler, int slot, int button, SlotActionType type) {
        if (mc.interactionManager != null && mc.player != null && handler != null) {
            mc.interactionManager.clickSlot(handler.syncId, slot, button, type, mc.player);
        }
    }

    private static ScreenHandler handler() {
        return mc.player == null ? null : mc.player.currentScreenHandler;
    }
}
