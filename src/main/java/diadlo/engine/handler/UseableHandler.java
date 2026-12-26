package diadlo.engine.handler;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.BundleItemSelectedC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;

import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.core.Interface;
import diadlo.engine.event.TickEvent;
import diadlo.engine.util.InventoryUtil;

import java.util.ArrayList;
import java.util.List;

public class UseableHandler extends BaseHandler implements Interface {
    private final List<UseableHandler.a> b = new ArrayList<>();

    public List<UseableHandler.a> a() {
        return this.b;
    }

    @EventTarget
    public void a(TickEvent event) {
        if (!this.b.isEmpty() && aM_.player != null) {
            UseableHandler.a task = this.b.get(0);
            int hotbar = InventoryUtil.b(task.a(), true);
            int inventory = InventoryUtil.b(task.a(), false);
            if (task.d() == -1 && hotbar == -1 && inventory == -1) {
                this.b.remove(task);
                return;
            }

            task.c(task.d() + 1);
            if (task.d() == 0) {
                task.a(aM_.player.getInventory().selectedSlot);
                if (hotbar != -1) {
                    task.b(hotbar);
                    if (hotbar != aM_.player.getInventory().selectedSlot) {
                        this.a(hotbar);
                        return;
                    }

                    return;
                }

                if (inventory != -1) {
                    int bundle =
                            InventoryUtil.a(
                                    aM_.player.getInventory().getStack(inventory), task.a());
                    if (bundle != -1) {
                        aM_.player.networkHandler.sendPacket(
                                new BundleItemSelectedC2SPacket(
                                        inventory < 9 ? 36 + inventory : inventory, bundle));
                    }

                    task.b(
                            bundle != -1 && aM_.player.getMainHandStack().isEmpty()
                                    ? task.b()
                                    : inventory);
                    Delta.h().d().v().a().a(inventory, aM_.player.getInventory().selectedSlot, 1);
                    return;
                }

                return;
            }

            if (task.d() == 1) {
                this.a(task);
                if (aM_.player
                        .getInventory()
                        .getStack(task.c())
                        .contains(DataComponentTypes.BUNDLE_CONTENTS)) {
                    aM_.player.getInventory().setStack(task.b(), ItemStack.EMPTY);
                    Delta.h().d().v().a().a(task.c(), 36 + task.b(), 1);
                } else if (task.c() > 8) {
                    Delta.h().d().v().a().a(task.b(), task.c(), 1);
                } else if (task.b() != aM_.player.getInventory().selectedSlot) {
                    this.a(task.b());
                }

                this.b.remove(task);
            }
        }
    }

    public void a(int slot) {
        if (aM_.player != null) {
            aM_.player.getInventory().selectedSlot = slot;
        }
    }

    public void a(UseableHandler.a task) {
        if (aM_.player != null && aM_.interactionManager != null) {
            aM_.interactionManager.sendSequencedPacket(
                    aM_.world,
                    sequence ->
                            new PlayerInteractItemC2SPacket(
                                    Hand.MAIN_HAND,
                                    sequence,
                                    aM_.player.getYaw(),
                                    aM_.player.getPitch()));
        }
    }

    public void a(ItemStack itemStack) {
        this.b.add(new UseableHandler.a(itemStack));
    }

    public static final class a {
        private final ItemStack a;
        private int b;
        private int c;
        private int d = -1;

        public a(ItemStack itemStack) {
            this.a = itemStack;
        }

        public void a(int selectedSlot) {
            this.b = selectedSlot;
        }

        public void b(int itemSlot) {
            this.c = itemSlot;
        }

        public void c(int ticks) {
            this.d = ticks;
        }

        public ItemStack a() {
            return this.a;
        }

        public int b() {
            return this.b;
        }

        public int c() {
            return this.c;
        }

        public int d() {
            return this.d;
        }
    }
}
