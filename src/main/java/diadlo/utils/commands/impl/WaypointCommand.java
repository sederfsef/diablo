package diadlo.utils.commands.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.ClickEvent.RunCommand;
import net.minecraft.text.HoverEvent.ShowText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.utils.commands.Command;
import diadlo.utils.commands.CommandContext;
import diadlo.utils.commands.CommandException;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.waypoint.Waypoint;
import diadlo.utils.waypoint.WaypointManager;

import java.util.List;

@Environment(EnvType.CLIENT)
public class WaypointCommand implements Command {
    private static final WaypointCommand INSTANCE = new WaypointCommand();
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static WaypointCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "waypoint";
    }

    @Override
    public List<String> aliases() {
        return List.of("waypoint", "way");
    }

    @Override
    public String usage() {
        return ".way <add/remove/clear/list> [name] [x y z]";
    }

    @Override
    public String description() {
        return "Управление метками точек на карте";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            String[] parts = input.trim().split("\\s+");
            String action = parts[0].toLowerCase();
            WaypointManager manager = WaypointManager.getInstance();
            PlayerEntity player = mc.player;
            String serverKey = this.currentServerKey();
            switch (action) {
                case "add":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .way add <name> [x y z]");
                        }

                        String name = parts[1];
                        if (!this.isValidName(name)) {
                            throw new CommandException(
                                    "Имя точки должно быть от 3 до 8 символов (A-Z, 0-9)!");
                        }

                        double x;
                        double y;
                        double z;
                        if (parts.length >= 5) {
                            try {
                                x = Double.parseDouble(parts[2].replace(",", "."));
                                y = Double.parseDouble(parts[3].replace(",", "."));
                                z = Double.parseDouble(parts[4].replace(",", "."));
                            } catch (NumberFormatException var27) {
                                throw new CommandException("Неверный формат координат x y z");
                            }
                        } else {
                            if (player == null) {
                                throw new CommandException("Укажите координаты x y z");
                            }

                            x = player.getX();
                            y = player.getY();
                            z = player.getZ();
                        }

                        manager.add(name, x, y, z);
                        MutableText msg =
                                Text.empty()
                                        .append(
                                                Text.literal("Точка с именем '")
                                                        .setStyle(
                                                                Style.EMPTY.withFormatting(
                                                                        Formatting.GRAY)))
                                        .append(
                                                Text.literal(name)
                                                        .setStyle(
                                                                Style.EMPTY.withFormatting(
                                                                        Formatting.WHITE)))
                                        .append(
                                                Text.literal("' установлена!")
                                                        .setStyle(
                                                                Style.EMPTY.withFormatting(
                                                                        Formatting.GRAY)));
                        ChatUtil.addText(msg);
                        break;
                    }
                case "remove":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .way remove <name>");
                        }

                        String name = parts[1];
                        boolean removed = manager.remove(name);
                        if (!removed) {
                            throw new CommandException("Точка с именем '" + name + "' не найдена!");
                        }

                        MutableText msg =
                                Text.empty()
                                        .append(
                                                Text.literal("Точка с именем '")
                                                        .setStyle(
                                                                Style.EMPTY.withFormatting(
                                                                        Formatting.GRAY)))
                                        .append(
                                                Text.literal(name)
                                                        .setStyle(
                                                                Style.EMPTY.withFormatting(
                                                                        Formatting.WHITE)))
                                        .append(
                                                Text.literal("' удалена!")
                                                        .setStyle(
                                                                Style.EMPTY.withFormatting(
                                                                        Formatting.GRAY)));
                        ChatUtil.addText(msg);
                        break;
                    }
                case "clear":
                    {
                        int count = manager.clear();
                        ChatUtil.addText(
                                Text.literal("Все точки успешно удалены!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                case "list":
                    {
                        List<Waypoint> list = manager.getWaypoints();
                        if (list.isEmpty()) {
                            ChatUtil.addText(
                                    Text.literal("Список точек пуст!")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                            return;
                        }

                        ChatUtil.addText(
                                Text.literal("Список точек:")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));

                        for (Waypoint wp : list) {
                            MutableText nameComponent =
                                    Text.literal(wp.name)
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE));
                            MutableText xLabel =
                                    Text.literal(" {x: ")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY));
                            MutableText xVal =
                                    Text.literal(String.format("%.1f", wp.x).replace(",", "."))
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE));
                            MutableText yLabel =
                                    Text.literal(", y: ")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY));
                            MutableText yVal =
                                    Text.literal(String.format("%.1f", wp.y).replace(",", "."))
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE));
                            MutableText zLabel =
                                    Text.literal(", z: ")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY));
                            MutableText zVal =
                                    Text.literal(String.format("%.1f", wp.z).replace(",", "."))
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE));
                            MutableText closeBrace =
                                    Text.literal("}")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY));
                            MutableText ipLabel =
                                    Text.literal(" {ip: ")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY));
                            MutableText ipVal =
                                    Text.literal(serverKey)
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE));
                            MutableText ipClose =
                                    Text.literal("} ")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY));
                            String removeCmd = ".way remove " + wp.name;
                            MutableText removeBtn =
                                    Text.literal("[Удалить]")
                                            .setStyle(
                                                    Style.EMPTY
                                                            .withFormatting(Formatting.RED)
                                                            .withClickEvent(
                                                                    new RunCommand(removeCmd))
                                                            .withHoverEvent(
                                                                    new ShowText(
                                                                            Text.literal(
                                                                                            "Клик для"
                                                                                                + " удаления"
                                                                                                + " точки")
                                                                                    .setStyle(
                                                                                            Style
                                                                                                    .EMPTY
                                                                                                    .withFormatting(
                                                                                                            Formatting
                                                                                                                    .RED)))));
                            MutableText line =
                                    Text.empty()
                                            .append(nameComponent)
                                            .append(xLabel)
                                            .append(xVal)
                                            .append(yLabel)
                                            .append(yVal)
                                            .append(zLabel)
                                            .append(zVal)
                                            .append(closeBrace)
                                            .append(ipLabel)
                                            .append(ipVal)
                                            .append(ipClose)
                                            .append(removeBtn);
                            ChatUtil.addText(line);
                        }

                        ChatUtil.addText(
                                Text.empty()
                                        .append(
                                                Text.literal("Всего: ")
                                                        .setStyle(
                                                                Style.EMPTY.withFormatting(
                                                                        Formatting.GRAY)))
                                        .append(
                                                Text.literal(String.valueOf(list.size()))
                                                        .setStyle(
                                                                Style.EMPTY.withFormatting(
                                                                        Formatting.WHITE))));
                        break;
                    }
                default:
                    {
                        throw new CommandException(
                                "Неизвестное действие: "
                                        + action
                                        + ". Допустимы: add, remove, clear, list");
                    }
            }
        } else {
            throw new CommandException("Использование: " + this.usage());
        }
    }

    private boolean isValidName(String name) {
        if (name == null) {
            return false;
        } else {
            String s = name.trim();
            if (s.length() > 8) {
                s = s.substring(0, 8);
            }

            return s.matches("^[A-Za-z0-9]{3,8}$");
        }
    }

    private String currentServerKey() {
        ServerInfo entry = mc.getCurrentServerEntry();
        return entry != null ? entry.address : "singleplayer";
    }
}
