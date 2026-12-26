package diadlo.engine.handler;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;

import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.event.TickEvent;
import diadlo.engine.util.InventoryUtil;

import java.util.ArrayList;
import java.util.List;

public class InventoryHandler extends BaseHandler implements Interface {
    private final List<InventoryHandler.a> b = new ArrayList<>();

    public List<InventoryHandler.a> a() {
        return this.b;
    }

    @EventTarget
    public void a(TickEvent event) {
        if (!this.b.isEmpty() && aM_.player != null && aM_.interactionManager != null) {
            InventoryHandler.a task = this.b.get(0);
            StopHandler stopHandler = Delta.h().d().v().c();
            if (stopHandler.c() < task.c) {
                int from = this.a(task.a());
                int to = task.d() ? task.b() : this.a(task.b());
                if (!aM_.player
                        .playerScreenHandler
                        .getSlot(from)
                        .getStack()
                        .contains(DataComponentTypes.BUNDLE_CONTENTS)) {
                    int swapButton = this.a(task.b(), to);
                    if (swapButton != -1) {
                        aM_.interactionManager.clickSlot(
                                aM_.player.playerScreenHandler.syncId,
                                from,
                                swapButton,
                                SlotActionType.SWAP,
                                aM_.player);
                    } else {
                        int swapButton2 = this.a(task.a(), from);
                        if (swapButton2 != -1) {
                            aM_.interactionManager.clickSlot(
                                    aM_.player.playerScreenHandler.syncId,
                                    to,
                                    swapButton2,
                                    SlotActionType.SWAP,
                                    aM_.player);
                        } else if (from != to) {
                            aM_.interactionManager.clickSlot(
                                    aM_.player.playerScreenHandler.syncId,
                                    from,
                                    0,
                                    SlotActionType.PICKUP,
                                    aM_.player);
                            aM_.interactionManager.clickSlot(
                                    aM_.player.playerScreenHandler.syncId,
                                    to,
                                    0,
                                    SlotActionType.PICKUP,
                                    aM_.player);
                            aM_.interactionManager.clickSlot(
                                    aM_.player.playerScreenHandler.syncId,
                                    from,
                                    0,
                                    SlotActionType.PICKUP,
                                    aM_.player);
                        }
                    }
                } else {
                    aM_.interactionManager.clickSlot(
                            aM_.player.playerScreenHandler.syncId,
                            from,
                            1,
                            SlotActionType.PICKUP,
                            aM_.player);
                    aM_.interactionManager.clickSlot(
                            aM_.player.playerScreenHandler.syncId,
                            to,
                            0,
                            SlotActionType.PICKUP,
                            aM_.player);
                    if (!aM_.player.playerScreenHandler.getCursorStack().isEmpty()) {
                        int emptySlot = -1;

                        for (int s = 9; s < 45; s++) {
                            if (s != from
                                    && s != to
                                    && aM_.player
                                            .playerScreenHandler
                                            .getSlot(s)
                                            .getStack()
                                            .isEmpty()) {
                                emptySlot = s;
                                break;
                            }
                        }

                        if (emptySlot != -1) {
                            aM_.interactionManager.clickSlot(
                                    aM_.player.playerScreenHandler.syncId,
                                    emptySlot,
                                    0,
                                    SlotActionType.PICKUP,
                                    aM_.player);
                        }
                    }
                }

                aM_.player.networkHandler.sendPacket(
                        new CloseHandledScreenC2SPacket(aM_.player.playerScreenHandler.syncId));
                this.b.remove(task);
                if (!this.b.isEmpty()) {
                    stopHandler.a(this.b.get(0).c);
                }
            }
        }
    }

    public void a(int fromSlot, int toSlot, int bypass) {
        this.a(new InventoryHandler.a(fromSlot, toSlot, bypass, false));
    }

    public void b(int fromSlot, int armorSlot, int bypass) {
        this.a(new InventoryHandler.a(fromSlot, 5 + armorSlot, bypass, true));
    }

    public void a(Item item, int toSlot, int bypass) {
        int slot = InventoryUtil.b(item);
        if (slot != -1) {
            this.a(new InventoryHandler.a(slot, toSlot, bypass, false));
        }
    }

    public void a(ItemStack stack, int toSlot, int bypass) {
        int slot = InventoryUtil.a(stack, false);
        if (slot != -1) {
            this.a(new InventoryHandler.a(slot, toSlot, bypass, false));
        }
    }

    private void a(InventoryHandler.a task) {
        if (task.a() != -1 && task.b() != -1) {
            if (this.b.isEmpty() && task.c > 0) {
                Delta.h().d().v().c().a(task.c);
            }

            this.b.add(task);
        }
    }

    private int a(int slot) {
        return slot >= 0 && slot <= 8 ? slot + 36 : slot;
    }

    private int a(int original, int normalized) {
        if (original != 40 && original != 45 && normalized != 45) {
            return normalized >= 36 && normalized <= 44 ? normalized - 36 : -1;
        } else {
            return 40;
        }
    }

    public static final class a {
        private final int a;
        private final int b;
        final int c;
        private final boolean d;

        public a(int from, int to, int bypass, boolean raw) {
            this.a = from;
            this.b = to;
            this.c = bypass;
            this.d = raw;
        }

        public int a() {
            return this.a;
        }

        public int b() {
            return this.b;
        }

        public int c() {
            return this.c;
        }

        public boolean d() {
            return this.d;
        }
    }
}
