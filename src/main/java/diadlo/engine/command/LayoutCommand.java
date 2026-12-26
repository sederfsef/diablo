package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.command.CommandSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.collection.DefaultedList;

import platform.inject.accessors.SlotAccessor;

import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.event.TickEvent;
import diadlo.engine.util.ChatUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Command(a = "layout")
public class LayoutCommand extends BaseCommand {
    private final List<LayoutCommand.a> c = new ArrayList<>();
    private final List<LayoutCommand.a> d = new ArrayList<>();
    private int e;

    public List<LayoutCommand.a> c() {
        return this.c;
    }

    private void d() {
        Delta.h().d().t().b("default");
    }

    private void a(List<LayoutCommand.a> layout) {
        this.d.clear();
        this.d.addAll(layout);
        this.e = 0;
    }

    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        ((LiteralArgumentBuilder)
                                        ((LiteralArgumentBuilder)
                                                        ((LiteralArgumentBuilder)
                                                                        ((LiteralArgumentBuilder)
                                                                                        builder
                                                                                                .then(
                                                                                                        ((LiteralArgumentBuilder)
                                                                                                                        this
                                                                                                                                .a(
                                                                                                                                        "save")
                                                                                                                                .executes(
                                                                                                                                        context -> {
                                                                                                                                            ChatUtil
                                                                                                                                                    .a(
                                                                                                                                                            "Использование:"
                                                                                                                                                                + " .layout"
                                                                                                                                                                + " save"
                                                                                                                                                                + " <название>");
                                                                                                                                            return 1;
                                                                                                                                        }))
                                                                                                                .then(
                                                                                                                        this
                                                                                                                                .d(
                                                                                                                                        "название")
                                                                                                                                .executes(
                                                                                                                                        context2 -> {
                                                                                                                                            String
                                                                                                                                                    name =
                                                                                                                                                            this
                                                                                                                                                                    .a(
                                                                                                                                                                            context2,
                                                                                                                                                                            "название");
                                                                                                                                            List<
                                                                                                                                                            LayoutCommand
                                                                                                                                                                    .a>
                                                                                                                                                    layouts =
                                                                                                                                                            this
                                                                                                                                                                    .c;
                                                                                                                                            layouts
                                                                                                                                                    .removeIf(
                                                                                                                                                            layout ->
                                                                                                                                                                    layout.a()
                                                                                                                                                                            .equalsIgnoreCase(
                                                                                                                                                                                    name));

                                                                                                                                            for (Slot
                                                                                                                                                    slot :
                                                                                                                                                            aM_.player
                                                                                                                                                                    .playerScreenHandler
                                                                                                                                                                    .slots) {
                                                                                                                                                if (slot.inventory
                                                                                                                                                                == aM_
                                                                                                                                                                        .player
                                                                                                                                                                        .getInventory()
                                                                                                                                                        && !slot.getStack()
                                                                                                                                                                .isEmpty()) {
                                                                                                                                                    layouts
                                                                                                                                                            .add(
                                                                                                                                                                    new LayoutCommand
                                                                                                                                                                            .a(
                                                                                                                                                                            name,
                                                                                                                                                                            slot.getStack()
                                                                                                                                                                                    .copy(),
                                                                                                                                                                            slot.id));
                                                                                                                                                }
                                                                                                                                            }

                                                                                                                                            this
                                                                                                                                                    .d();
                                                                                                                                            ChatUtil
                                                                                                                                                    .a(
                                                                                                                                                            "Раскладка"
                                                                                                                                                                + " &c"
                                                                                                                                                                    + name
                                                                                                                                                                    + " &7сохранена.");
                                                                                                                                            return 1;
                                                                                                                                        }))))
                                                                                .then(
                                                                                        ((LiteralArgumentBuilder)
                                                                                                        this
                                                                                                                .a(
                                                                                                                        "load")
                                                                                                                .executes(
                                                                                                                        context3 -> {
                                                                                                                            ChatUtil
                                                                                                                                    .a(
                                                                                                                                            "Использование:"
                                                                                                                                                + " .layout"
                                                                                                                                                + " load"
                                                                                                                                                + " <название>");
                                                                                                                            return 1;
                                                                                                                        }))
                                                                                                .then(
                                                                                                        this
                                                                                                                .d(
                                                                                                                        "название")
                                                                                                                .suggests(
                                                                                                                        this
                                                                                                                                .a(
                                                                                                                                        this
                                                                                                                                                ::c,
                                                                                                                                        v0 ->
                                                                                                                                                v0
                                                                                                                                                        .a()))
                                                                                                                .executes(
                                                                                                                        context4 -> {
                                                                                                                            String
                                                                                                                                    name =
                                                                                                                                            this
                                                                                                                                                    .a(
                                                                                                                                                            context4,
                                                                                                                                                            "название");
                                                                                                                            List<
                                                                                                                                            LayoutCommand
                                                                                                                                                    .a>
                                                                                                                                    target =
                                                                                                                                            this
                                                                                                                                                    .c
                                                                                                                                                    .stream()
                                                                                                                                                    .filter(
                                                                                                                                                            layout ->
                                                                                                                                                                    layout.a()
                                                                                                                                                                            .equalsIgnoreCase(
                                                                                                                                                                                    name))
                                                                                                                                                    .toList();
                                                                                                                            if (target
                                                                                                                                    .isEmpty()) {
                                                                                                                                ChatUtil
                                                                                                                                        .a(
                                                                                                                                                "Раскладка"
                                                                                                                                                    + " &c"
                                                                                                                                                        + name
                                                                                                                                                        + " &7не"
                                                                                                                                                        + " найдена");
                                                                                                                                return 1;
                                                                                                                            } else {
                                                                                                                                this
                                                                                                                                        .a(
                                                                                                                                                target);
                                                                                                                                return 1;
                                                                                                                            }
                                                                                                                        }))))
                                                                .then(
                                                                        ((LiteralArgumentBuilder)
                                                                                        this.a(
                                                                                                        "remove")
                                                                                                .executes(
                                                                                                        context5 -> {
                                                                                                            ChatUtil
                                                                                                                    .a(
                                                                                                                            "Использование:"
                                                                                                                                + " .layout"
                                                                                                                                + " remove"
                                                                                                                                + " <название>");
                                                                                                            return 1;
                                                                                                        }))
                                                                                .then(
                                                                                        this.d(
                                                                                                        "название")
                                                                                                .suggests(
                                                                                                        this
                                                                                                                .a(
                                                                                                                        this
                                                                                                                                ::c,
                                                                                                                        v0 ->
                                                                                                                                v0
                                                                                                                                        .a()))
                                                                                                .executes(
                                                                                                        context6 -> {
                                                                                                            String
                                                                                                                    name =
                                                                                                                            this
                                                                                                                                    .a(
                                                                                                                                            context6,
                                                                                                                                            "название");
                                                                                                            List<
                                                                                                                            LayoutCommand
                                                                                                                                    .a>
                                                                                                                    layouts =
                                                                                                                            this
                                                                                                                                    .c;
                                                                                                            if (layouts
                                                                                                                    .stream()
                                                                                                                    .noneMatch(
                                                                                                                            layout ->
                                                                                                                                    layout.a()
                                                                                                                                            .equalsIgnoreCase(
                                                                                                                                                    name))) {
                                                                                                                ChatUtil
                                                                                                                        .a(
                                                                                                                                "Раскладка"
                                                                                                                                    + " &c"
                                                                                                                                        + name
                                                                                                                                        + " &7не"
                                                                                                                                        + " найдена");
                                                                                                                return 1;
                                                                                                            } else {
                                                                                                                layouts
                                                                                                                        .removeIf(
                                                                                                                                layout2 ->
                                                                                                                                        layout2.a()
                                                                                                                                                .equalsIgnoreCase(
                                                                                                                                                        name));
                                                                                                                this
                                                                                                                        .d();
                                                                                                                ChatUtil
                                                                                                                        .a(
                                                                                                                                "Раскладка"
                                                                                                                                    + " &c"
                                                                                                                                        + name
                                                                                                                                        + " &7удалена");
                                                                                                                return 1;
                                                                                                            }
                                                                                                        }))))
                                                .then(
                                                        this.a("list")
                                                                .executes(
                                                                        context7 -> {
                                                                            List<LayoutCommand.a>
                                                                                    layouts =
                                                                                            this.c;
                                                                            if (layouts.isEmpty()) {
                                                                                ChatUtil.a(
                                                                                        "Список"
                                                                                            + " раскладок"
                                                                                            + " пуст.");
                                                                                return 1;
                                                                            } else {
                                                                                ChatUtil.a(
                                                                                        "Сохраненные"
                                                                                            + " раскладки:");
                                                                                layouts.stream()
                                                                                        .map(
                                                                                                v0 ->
                                                                                                        v0
                                                                                                                .a())
                                                                                        .distinct()
                                                                                        .forEach(
                                                                                                name ->
                                                                                                        ChatUtil
                                                                                                                .a(
                                                                                                                        "— &c"
                                                                                                                                + name));
                                                                                return 1;
                                                                            }
                                                                        })))
                                .then(
                                        this.a("clear")
                                                .executes(
                                                        context8 -> {
                                                            this.c.clear();
                                                            this.d();
                                                            ChatUtil.a("Раскладки очищены.");
                                                            return 1;
                                                        })))
                .executes(
                        context9 -> {
                            ChatUtil.a(
                                    "Использование: .layout <save|load|remove|list|clear>"
                                        + " <название>");
                            return 1;
                        });
    }

    @EventTarget
    public void a(TickEvent event) {
        if (!this.d.isEmpty()) {
            int i = this.e--;
            if (i > 1) {
                return;
            }

            this.e = 2;
            DefaultedList<Slot> class_2371Var = aM_.player.playerScreenHandler.slots;
            List<String> missing = new ArrayList<>();

            for (LayoutCommand.a info : this.d) {
                Slot target = (Slot) class_2371Var.get(info.c());
                Item item = info.b().getItem();
                if (target.getStack().getItem() != item) {
                    Slot source =
                            class_2371Var.stream()
                                    .filter(
                                            slot ->
                                                    ((SlotAccessor) slot).getInventory()
                                                            == aM_.player.getInventory())
                                    .filter(slot2 -> slot2.getStack().getItem() == item)
                                    .filter(
                                            slot3 ->
                                                    this.d.stream()
                                                            .noneMatch(
                                                                    other ->
                                                                            other.c() == slot3.id
                                                                                    && other.b()
                                                                                                    .getItem()
                                                                                            == slot3.getStack()
                                                                                                    .getItem()))
                                    .findFirst()
                                    .orElse(null);
                    if (source != null) {
                        int hotbar =
                                source.id != 36 && target.id != 36
                                        ? 0
                                        : (source.id != 37 && target.id != 37 ? 1 : 2);
                        aM_.interactionManager.clickSlot(
                                aM_.player.playerScreenHandler.syncId,
                                source.id,
                                hotbar,
                                SlotActionType.SWAP,
                                aM_.player);
                        aM_.interactionManager.clickSlot(
                                aM_.player.playerScreenHandler.syncId,
                                target.id,
                                hotbar,
                                SlotActionType.SWAP,
                                aM_.player);
                        aM_.interactionManager.clickSlot(
                                aM_.player.playerScreenHandler.syncId,
                                source.id,
                                hotbar,
                                SlotActionType.SWAP,
                                aM_.player);
                        if (this.d.stream()
                                .noneMatch(
                                        other ->
                                                ((Slot) class_2371Var.get(other.c()))
                                                                .getStack()
                                                                .getItem()
                                                        != other.b().getItem())) {
                            aM_.player.networkHandler.sendPacket(
                                    new CloseHandledScreenC2SPacket(
                                            aM_.player.playerScreenHandler.syncId));
                            this.d.clear();
                            return;
                        }

                        return;
                    }

                    String name = info.b().getName().getString();
                    if (!missing.contains(name)) {
                        missing.add(name);
                    }
                }
            }

            if (missing.isEmpty()) {
                ChatUtil.a("Раскладка разложена.");
            } else {
                ChatUtil.a("Раскладка разложена, не хватило:");
                Iterator<String> it = missing.iterator();

                while (it.hasNext()) {
                    ChatUtil.a("- &c" + it.next());
                }
            }

            this.d.clear();
        }
    }

    public static class a {
        private final String a;
        private final ItemStack b;
        private final int c;

        public a(String name, ItemStack stack, int slotId) {
            this.a = name;
            this.b = stack;
            this.c = slotId;
        }

        public String a() {
            return this.a;
        }

        public ItemStack b() {
            return this.b;
        }

        public int c() {
            return this.c;
        }
    }
}
