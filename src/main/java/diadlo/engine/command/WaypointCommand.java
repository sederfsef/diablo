package diadlo.engine.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.ClickEvent.RunCommand;
import net.minecraft.text.HoverEvent.ShowText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.engine.util.ChatUtil;
import diadlo.utils.waypoint.Waypoint;
import diadlo.utils.waypoint.WaypointManager;

import java.util.List;

@Command(a = "point", aliases = "waypoint")
public class WaypointCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("add")
                                        .executes(
                                                context -> {
                                                    ChatUtil.a(
                                                            "Использование: .point add <имя> [x y"
                                                                + " z]");
                                                    return 1;
                                                }))
                        .then(
                                ((RequiredArgumentBuilder)
                                                this.d("имя")
                                                        .executes(
                                                                context2 -> {
                                                                    String name =
                                                                            this.a(context2, "имя");
                                                                    MinecraftClient mc =
                                                                            MinecraftClient
                                                                                    .getInstance();
                                                                    PlayerEntity player = mc.player;
                                                                    if (player == null) {
                                                                        return 1;
                                                                    } else {
                                                                        WaypointManager
                                                                                .getInstance()
                                                                                .add(
                                                                                        name,
                                                                                        player
                                                                                                .getX(),
                                                                                        player
                                                                                                .getY(),
                                                                                        player
                                                                                                .getZ());
                                                                        MutableText msg =
                                                                                Text.empty()
                                                                                        .append(
                                                                                                Text
                                                                                                        .literal(
                                                                                                                "Точка"
                                                                                                                    + " с именем"
                                                                                                                    + " '")
                                                                                                        .setStyle(
                                                                                                                Style
                                                                                                                        .EMPTY
                                                                                                                        .withFormatting(
                                                                                                                                Formatting
                                                                                                                                        .GRAY)))
                                                                                        .append(
                                                                                                Text
                                                                                                        .literal(
                                                                                                                name)
                                                                                                        .setStyle(
                                                                                                                Style
                                                                                                                        .EMPTY
                                                                                                                        .withFormatting(
                                                                                                                                Formatting
                                                                                                                                        .WHITE)))
                                                                                        .append(
                                                                                                Text
                                                                                                        .literal(
                                                                                                                "' установлена"
                                                                                                                    + " на ваших"
                                                                                                                    + " координатах!")
                                                                                                        .setStyle(
                                                                                                                Style
                                                                                                                        .EMPTY
                                                                                                                        .withFormatting(
                                                                                                                                Formatting
                                                                                                                                        .GRAY)));
                                                                        ChatUtil.a(msg);
                                                                        return 1;
                                                                    }
                                                                }))
                                        .then(
                                                this.f("x")
                                                        .then(
                                                                this.f("y")
                                                                        .then(
                                                                                this.f("z")
                                                                                        .executes(
                                                                                                context3 -> {
                                                                                                    String
                                                                                                            name =
                                                                                                                    this
                                                                                                                            .a(
                                                                                                                                    context3,
                                                                                                                                    "имя");
                                                                                                    float
                                                                                                            x =
                                                                                                                    FloatArgumentType
                                                                                                                            .getFloat(
                                                                                                                                    context3,
                                                                                                                                    "x");
                                                                                                    float
                                                                                                            y =
                                                                                                                    FloatArgumentType
                                                                                                                            .getFloat(
                                                                                                                                    context3,
                                                                                                                                    "y");
                                                                                                    float
                                                                                                            z =
                                                                                                                    FloatArgumentType
                                                                                                                            .getFloat(
                                                                                                                                    context3,
                                                                                                                                    "z");
                                                                                                    WaypointManager
                                                                                                            .getInstance()
                                                                                                            .add(
                                                                                                                    name,
                                                                                                                    x,
                                                                                                                    y,
                                                                                                                    z);
                                                                                                    MutableText
                                                                                                            msg =
                                                                                                                    Text
                                                                                                                            .empty()
                                                                                                                            .append(
                                                                                                                                    Text
                                                                                                                                            .literal(
                                                                                                                                                    "Точка"
                                                                                                                                                        + " с именем"
                                                                                                                                                        + " '")
                                                                                                                                            .setStyle(
                                                                                                                                                    Style
                                                                                                                                                            .EMPTY
                                                                                                                                                            .withFormatting(
                                                                                                                                                                    Formatting
                                                                                                                                                                            .GRAY)))
                                                                                                                            .append(
                                                                                                                                    Text
                                                                                                                                            .literal(
                                                                                                                                                    name)
                                                                                                                                            .setStyle(
                                                                                                                                                    Style
                                                                                                                                                            .EMPTY
                                                                                                                                                            .withFormatting(
                                                                                                                                                                    Formatting
                                                                                                                                                                            .WHITE)))
                                                                                                                            .append(
                                                                                                                                    Text
                                                                                                                                            .literal(
                                                                                                                                                    "' установлена!")
                                                                                                                                            .setStyle(
                                                                                                                                                    Style
                                                                                                                                                            .EMPTY
                                                                                                                                                            .withFormatting(
                                                                                                                                                                    Formatting
                                                                                                                                                                            .GRAY)));
                                                                                                    ChatUtil
                                                                                                            .a(
                                                                                                                    msg);
                                                                                                    return 1;
                                                                                                }))))));
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("remove")
                                        .executes(
                                                context4 -> {
                                                    ChatUtil.a(
                                                            "Использование: .point remove <имя>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("имя")
                                        .suggests(this.suggestWaypoints())
                                        .executes(
                                                context5 -> {
                                                    String name = this.a(context5, "имя");
                                                    if (WaypointManager.getInstance()
                                                            .remove(name)) {
                                                        MutableText msg =
                                                                Text.empty()
                                                                        .append(
                                                                                Text.literal(
                                                                                                "Точка"
                                                                                                    + " с именем"
                                                                                                    + " '")
                                                                                        .setStyle(
                                                                                                Style
                                                                                                        .EMPTY
                                                                                                        .withFormatting(
                                                                                                                Formatting
                                                                                                                        .GRAY)))
                                                                        .append(
                                                                                Text.literal(name)
                                                                                        .setStyle(
                                                                                                Style
                                                                                                        .EMPTY
                                                                                                        .withFormatting(
                                                                                                                Formatting
                                                                                                                        .WHITE)))
                                                                        .append(
                                                                                Text.literal(
                                                                                                "' удалена!")
                                                                                        .setStyle(
                                                                                                Style
                                                                                                        .EMPTY
                                                                                                        .withFormatting(
                                                                                                                Formatting
                                                                                                                        .GRAY)));
                                                        ChatUtil.a(msg);
                                                    } else {
                                                        ChatUtil.a(
                                                                "Точка с именем '"
                                                                        + name
                                                                        + "' не найдена!");
                                                    }

                                                    return 1;
                                                })));
        builder.then(
                this.a("clear")
                        .executes(
                                context6 -> {
                                    WaypointManager.getInstance().clear();
                                    ChatUtil.a("Все точки успешно удалены!");
                                    return 1;
                                }));
        builder.then(
                this.a("list")
                        .executes(
                                context7 -> {
                                    List<Waypoint> list =
                                            WaypointManager.getInstance().getWaypoints();
                                    if (list != null && !list.isEmpty()) {
                                        ChatUtil.a("Список точек (" + list.size() + "):");

                                        for (Waypoint wp : list) {
                                            MutableText nameComponent =
                                                    Text.literal("  ● " + wp.name)
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.WHITE));
                                            MutableText coords =
                                                    Text.literal(
                                                                    String.format(
                                                                            " {x: %.1f, y: %.1f, z:"
                                                                                + " %.1f} ",
                                                                            wp.x, wp.y, wp.z))
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.GRAY));
                                            String removeCmd = ".point remove " + wp.name;
                                            MutableText removeBtn =
                                                    Text.literal("[Удалить]")
                                                            .setStyle(
                                                                    Style.EMPTY
                                                                            .withFormatting(
                                                                                    Formatting.RED)
                                                                            .withClickEvent(
                                                                                    new RunCommand(
                                                                                            removeCmd))
                                                                            .withHoverEvent(
                                                                                    new ShowText(
                                                                                            Text
                                                                                                    .literal(
                                                                                                            "Удалить"
                                                                                                                + " точку"
                                                                                                                + " "
                                                                                                                    + wp.name)
                                                                                                    .setStyle(
                                                                                                            Style
                                                                                                                    .EMPTY
                                                                                                                    .withFormatting(
                                                                                                                            Formatting
                                                                                                                                    .RED)))));
                                            ChatUtil.a(
                                                    Text.empty()
                                                            .append(nameComponent)
                                                            .append(coords)
                                                            .append(removeBtn));
                                        }

                                        return 1;
                                    } else {
                                        ChatUtil.a("Список точек пуст.");
                                        return 1;
                                    }
                                }));
        builder.executes(
                context8 -> {
                    ChatUtil.a("Использование: .point <add|remove|clear|list>");
                    return 1;
                });
    }

    private SuggestionProvider<CommandSource> suggestWaypoints() {
        return (context, builder) -> {
            List<Waypoint> list = WaypointManager.getInstance().getWaypoints();
            if (list != null) {
                list.stream().map(w -> w.name).forEach(builder::suggest);
            }

            return builder.buildFuture();
        };
    }
}
