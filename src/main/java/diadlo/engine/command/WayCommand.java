package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import net.minecraft.command.CommandSource;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

import diadlo.engine.config.ThemeInfo;
import diadlo.engine.core.Delta;
import diadlo.engine.core.EventTarget;
import diadlo.engine.event.DrawEvent;
import diadlo.engine.event.PacketEvent;
import diadlo.engine.event.TickEvent;
import diadlo.engine.render.ColorUtil;
import diadlo.engine.render.Fonts;
import diadlo.engine.util.ChatUtil;
import diadlo.engine.util.ProjectUtil;
import diadlo.utils.waypoint.WaypointManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Command(a = "way")
public class WayCommand extends BaseCommand {
    private final List<WayCommand.b> c = new ArrayList<>();
    private final List<String> d = new ArrayList<>();
    private WayCommand.a e = WayCommand.a.NONE;

    public List<WayCommand.b> c() {
        return this.c;
    }

    public void a(WayCommand.a eventMode) {
        this.e = eventMode;
    }

    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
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
                                                                                                                                                        "add")
                                                                                                                                                .executes(
                                                                                                                                                        context -> {
                                                                                                                                                            ChatUtil
                                                                                                                                                                    .a(
                                                                                                                                                                            "Использование:"
                                                                                                                                                                                + " .way"
                                                                                                                                                                                + " add <название>"
                                                                                                                                                                                + " <x> <z>"
                                                                                                                                                                                + " или .way"
                                                                                                                                                                                + " add <название>"
                                                                                                                                                                                + " <x> <y>"
                                                                                                                                                                                + " <z>\"");
                                                                                                                                                            return 1;
                                                                                                                                                        }))
                                                                                                                                .then(
                                                                                                                                        ((RequiredArgumentBuilder)
                                                                                                                                                        this
                                                                                                                                                                .d(
                                                                                                                                                                        "название")
                                                                                                                                                                .executes(
                                                                                                                                                                        context2 -> {
                                                                                                                                                                            ChatUtil
                                                                                                                                                                                    .a(
                                                                                                                                                                                            "Использование:"
                                                                                                                                                                                                + " .way"
                                                                                                                                                                                                + " add <название>"
                                                                                                                                                                                                + " <x> <z>"
                                                                                                                                                                                                + " или .way"
                                                                                                                                                                                                + " add <название>"
                                                                                                                                                                                                + " <x> <y>"
                                                                                                                                                                                                + " <z>\"");
                                                                                                                                                                            return 1;
                                                                                                                                                                        }))
                                                                                                                                                .then(
                                                                                                                                                        ((RequiredArgumentBuilder)
                                                                                                                                                                        this
                                                                                                                                                                                .e(
                                                                                                                                                                                        "x")
                                                                                                                                                                                .executes(
                                                                                                                                                                                        context3 -> {
                                                                                                                                                                                            ChatUtil
                                                                                                                                                                                                    .a(
                                                                                                                                                                                                            "Использование:"
                                                                                                                                                                                                                + " .way"
                                                                                                                                                                                                                + " add <название>"
                                                                                                                                                                                                                + " <x> <z>"
                                                                                                                                                                                                                + " или .way"
                                                                                                                                                                                                                + " add <название>"
                                                                                                                                                                                                                + " <x> <y>"
                                                                                                                                                                                                                + " <z>\"");
                                                                                                                                                                                            return 1;
                                                                                                                                                                                        }))
                                                                                                                                                                .then(
                                                                                                                                                                        ((RequiredArgumentBuilder)
                                                                                                                                                                                        this
                                                                                                                                                                                                .e(
                                                                                                                                                                                                        "y или"
                                                                                                                                                                                                            + " z")
                                                                                                                                                                                                .executes(
                                                                                                                                                                                                        context4 -> {
                                                                                                                                                                                                            this
                                                                                                                                                                                                                    .a(
                                                                                                                                                                                                                            this
                                                                                                                                                                                                                                    .a(
                                                                                                                                                                                                                                            context4,
                                                                                                                                                                                                                                            "название"),
                                                                                                                                                                                                                            new Vec3d(
                                                                                                                                                                                                                                    this
                                                                                                                                                                                                                                            .b(
                                                                                                                                                                                                                                                    context4,
                                                                                                                                                                                                                                                    "x"),
                                                                                                                                                                                                                                    aM_
                                                                                                                                                                                                                                            .player
                                                                                                                                                                                                                                            .getY(),
                                                                                                                                                                                                                                    this
                                                                                                                                                                                                                                            .b(
                                                                                                                                                                                                                                                    context4,
                                                                                                                                                                                                                                                    "y или"
                                                                                                                                                                                                                                                        + " z")));
                                                                                                                                                                                                            return 1;
                                                                                                                                                                                                        }))
                                                                                                                                                                                .then(
                                                                                                                                                                                        this
                                                                                                                                                                                                .e(
                                                                                                                                                                                                        "z")
                                                                                                                                                                                                .executes(
                                                                                                                                                                                                        context5 -> {
                                                                                                                                                                                                            this
                                                                                                                                                                                                                    .a(
                                                                                                                                                                                                                            this
                                                                                                                                                                                                                                    .a(
                                                                                                                                                                                                                                            context5,
                                                                                                                                                                                                                                            "название"),
                                                                                                                                                                                                                            new Vec3d(
                                                                                                                                                                                                                                    this
                                                                                                                                                                                                                                            .b(
                                                                                                                                                                                                                                                    context5,
                                                                                                                                                                                                                                                    "x"),
                                                                                                                                                                                                                                    this
                                                                                                                                                                                                                                            .b(
                                                                                                                                                                                                                                                    context5,
                                                                                                                                                                                                                                                    "y или"
                                                                                                                                                                                                                                                        + " z"),
                                                                                                                                                                                                                                    this
                                                                                                                                                                                                                                            .b(
                                                                                                                                                                                                                                                    context5,
                                                                                                                                                                                                                                                    "z")));
                                                                                                                                                                                                            return 1;
                                                                                                                                                                                                        })))))))
                                                                                                .then(
                                                                                                        this
                                                                                                                .a(
                                                                                                                        "me")
                                                                                                                .executes(
                                                                                                                        context6 -> {
                                                                                                                            this
                                                                                                                                    .a(
                                                                                                                                            "me",
                                                                                                                                            new Vec3d(
                                                                                                                                                    aM_
                                                                                                                                                            .player
                                                                                                                                                            .getX(),
                                                                                                                                                    aM_
                                                                                                                                                            .player
                                                                                                                                                            .getY(),
                                                                                                                                                    aM_
                                                                                                                                                            .player
                                                                                                                                                            .getZ()));
                                                                                                                            return 1;
                                                                                                                        })))
                                                                                .then(
                                                                                        ((LiteralArgumentBuilder)
                                                                                                        this
                                                                                                                .a(
                                                                                                                        "remove")
                                                                                                                .executes(
                                                                                                                        context7 -> {
                                                                                                                            ChatUtil
                                                                                                                                    .a(
                                                                                                                                            "Использование:"
                                                                                                                                                + " .way"
                                                                                                                                                + " remove"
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
                                                                                                                                        () ->
                                                                                                                                                this
                                                                                                                                                        .c,
                                                                                                                                        v0 ->
                                                                                                                                                v0
                                                                                                                                                        .a()))
                                                                                                                .executes(
                                                                                                                        context8 -> {
                                                                                                                            String
                                                                                                                                    name =
                                                                                                                                            this
                                                                                                                                                    .a(
                                                                                                                                                            context8,
                                                                                                                                                            "название");
                                                                                                                            if (!this
                                                                                                                                    .g(
                                                                                                                                            name)) {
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
                                                                                                                                                                                "' отсутствует!")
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
                                                                                                                            } else {
                                                                                                                                this
                                                                                                                                        .c
                                                                                                                                        .removeIf(
                                                                                                                                                way ->
                                                                                                                                                        way.a()
                                                                                                                                                                .equalsIgnoreCase(
                                                                                                                                                                        name));
                                                                                                                                WaypointManager
                                                                                                                                        .getInstance()
                                                                                                                                        .remove(
                                                                                                                                                name);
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
                                                                                                                                                                                "' успешно"
                                                                                                                                                                                    + " удалена!")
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
                                                                                                                            }
                                                                                                                        }))))
                                                                .then(
                                                                        this.a("list")
                                                                                .executes(
                                                                                        context9 -> {
                                                                                            if (this
                                                                                                    .c
                                                                                                    .isEmpty()) {
                                                                                                ChatUtil
                                                                                                        .a(
                                                                                                                Text
                                                                                                                        .literal(
                                                                                                                                "Список"
                                                                                                                                    + " меток"
                                                                                                                                    + " не содержит"
                                                                                                                                    + " элементов.")
                                                                                                                        .setStyle(
                                                                                                                                Style
                                                                                                                                        .EMPTY
                                                                                                                                        .withFormatting(
                                                                                                                                                Formatting
                                                                                                                                                        .GRAY)));
                                                                                                return 1;
                                                                                            } else {
                                                                                                ChatUtil
                                                                                                        .a(
                                                                                                                Text
                                                                                                                        .literal(
                                                                                                                                "Список"
                                                                                                                                    + " всех"
                                                                                                                                    + " меток"
                                                                                                                                    + " ("
                                                                                                                                        + this
                                                                                                                                                .c
                                                                                                                                                .size()
                                                                                                                                        + "):")
                                                                                                                        .setStyle(
                                                                                                                                Style
                                                                                                                                        .EMPTY
                                                                                                                                        .withFormatting(
                                                                                                                                                Formatting
                                                                                                                                                        .GRAY)));

                                                                                                for (WayCommand
                                                                                                                .b
                                                                                                        way :
                                                                                                                this
                                                                                                                        .c) {
                                                                                                    MutableText
                                                                                                            line =
                                                                                                                    Text
                                                                                                                            .literal(
                                                                                                                                    "  ● ")
                                                                                                                            .setStyle(
                                                                                                                                    Style
                                                                                                                                            .EMPTY
                                                                                                                                            .withFormatting(
                                                                                                                                                    Formatting
                                                                                                                                                            .WHITE))
                                                                                                                            .append(
                                                                                                                                    Text
                                                                                                                                            .literal(
                                                                                                                                                    way
                                                                                                                                                            .a())
                                                                                                                                            .setStyle(
                                                                                                                                                    Style
                                                                                                                                                            .EMPTY
                                                                                                                                                            .withFormatting(
                                                                                                                                                                    Formatting
                                                                                                                                                                            .WHITE)))
                                                                                                                            .append(
                                                                                                                                    Text
                                                                                                                                            .literal(
                                                                                                                                                    " ["
                                                                                                                                                            + this
                                                                                                                                                                    .a(
                                                                                                                                                                            way
                                                                                                                                                                                    .b())
                                                                                                                                                            + "]")
                                                                                                                                            .setStyle(
                                                                                                                                                    Style
                                                                                                                                                            .EMPTY
                                                                                                                                                            .withFormatting(
                                                                                                                                                                    Formatting
                                                                                                                                                                            .GRAY)));
                                                                                                    ChatUtil
                                                                                                            .a(
                                                                                                                    line);
                                                                                                }

                                                                                                return 1;
                                                                                            }
                                                                                        })))
                                                .then(
                                                        this.a("event")
                                                                .executes(
                                                                        context10 -> {
                                                                            this.e =
                                                                                    WayCommand.a
                                                                                            .WAY;
                                                                            aM_.player
                                                                                    .networkHandler
                                                                                    .sendChatCommand(
                                                                                            "event"
                                                                                                + " delay");
                                                                            return 1;
                                                                        })))
                                .then(
                                        this.a("clear")
                                                .executes(
                                                        context11 -> {
                                                            int count = this.c.size();
                                                            this.c.clear();
                                                            WaypointManager.getInstance().clear();
                                                            ChatUtil.a(
                                                                    Text.literal(
                                                                                    "Все точки"
                                                                                        + " успешно"
                                                                                        + " удалены!"
                                                                                        + " (Удалено:"
                                                                                        + " "
                                                                                            + count
                                                                                            + ")")
                                                                            .setStyle(
                                                                                    Style.EMPTY
                                                                                            .withFormatting(
                                                                                                    Formatting
                                                                                                            .GRAY)));
                                                            return 1;
                                                        })))
                .executes(
                        context12 -> {
                            ChatUtil.a("Использование: .way <add|me|remove|list|clear|event>");
                            return 1;
                        });
    }

    @EventTarget
    public void a(PacketEvent event) {
        if (this.e != WayCommand.a.NONE && event.c()) {
            GameMessageS2CPacket class_7439VarD = (GameMessageS2CPacket) event.d();
            if (class_7439VarD instanceof GameMessageS2CPacket) {
                String message = class_7439VarD.content().getString();
                if (message.contains("[Ивенты]")
                        || message.contains("Аир-дроп:")
                        || message.contains("|| /warp portal")
                        || message.contains("|| Координаты:")
                        || message.contains("Призван игроком:")
                        || message.contains("Уровень лута:")
                        || message.contains("Статус:")
                        || message.contains("[1]")
                        || message.contains("[2]")) {
                    event.a(true);
                    this.d.add(message);
                }
            }
        }
    }

    @EventTarget
    public void a(TickEvent event) {
        if (this.e != WayCommand.a.NONE && !this.d.isEmpty()) {
            boolean found = false;

            label50:
            for (int i = 0; i < this.d.size(); i++) {
                String message = this.d.get(i);
                if (message.contains("[1] Маяк убийца")
                        || message.contains("[1] Вулкан")
                        || message.contains("[1] Метеоритный дождь")
                        || message.contains("[1] Гейзер")) {
                    for (int j = i; j < this.d.size(); j++) {
                        String next = this.d.get(j);
                        if (next.contains("|| Координаты:")) {
                            Matcher matcher =
                                    Pattern.compile("\\[(-?\\d+) (-?\\d+) (-?\\d+)]").matcher(next);
                            if (matcher.find()) {
                                Vec3d pos =
                                        new Vec3d(
                                                Integer.parseInt(matcher.group(1)),
                                                Integer.parseInt(matcher.group(2)),
                                                Integer.parseInt(matcher.group(3)));
                                if (this.e == WayCommand.a.GPS) {
                                    Delta.h().d().u().d().a(pos);
                                } else {
                                    this.a("Ивент", pos);
                                }

                                found = true;
                            }
                            break label50;
                        }
                    }
                    break;
                }
            }

            if (!found) {
                ChatUtil.a("Нет активного события с координатами.");
            }

            this.d.clear();
            this.e = WayCommand.a.NONE;
        }
    }

    @EventTarget
    public void a(DrawEvent event) {
        if (event.b()) {
            Vec3d gps = Delta.h().d().u().d().c();
            if (gps != null) {
                this.a(event, gps, aM_.player.getEyePos());
            }
        }
    }

    public void a(String name, Vec3d pos) {
        String trimmed = name.length() > 6 ? name.substring(0, 6) : name;
        boolean replaced =
                this.c.removeIf(
                        way -> way.a().equalsIgnoreCase(trimmed) || way.b().distanceTo(pos) <= 5.0);
        this.c.add(new WayCommand.b(trimmed, pos));
        WaypointManager.getInstance().add(trimmed, pos.x, pos.y, pos.z);
        MutableText msg =
                Text.empty()
                        .append(
                                Text.literal("Точка с именем '")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)))
                        .append(
                                Text.literal(trimmed)
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE)))
                        .append(
                                Text.literal(
                                                replaced
                                                        ? "' успешно переставлена: "
                                                        : "' успешно добавлена: ")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)))
                        .append(
                                Text.literal(this.a(pos))
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.WHITE)));
        ChatUtil.a(msg);
    }

    private boolean g(String name) {
        return this.c.stream().anyMatch(way -> way.a().equalsIgnoreCase(name));
    }

    private String a(Vec3d pos) {
        return (int) pos.getX() + ", " + (int) pos.getY() + ", " + (int) pos.getZ();
    }

    private void a(DrawEvent event, WayCommand.b way, Vec3d eyes) {
        Vector2f screen = ProjectUtil.a(way.b().x, way.b().y, way.b().z);
        if (ProjectUtil.a(screen)) {
            int primary = Delta.h().d().o().a(ThemeInfo.PRIMARY).a();
            int background = Delta.h().d().o().a(ThemeInfo.BACKGROUND_HUD).a();
            Text text =
                    Text.literal(way.a().toUpperCase(Locale.ROOT))
                            .append(Text.literal("  /  ").setStyle(Style.EMPTY.withColor(primary)))
                            .append(
                                    Text.literal(
                                            String.format(
                                                    Locale.US, "%.1fм", eyes.distanceTo(way.b()))));
            float width = 14.0F + Fonts.e.a(text, 6.25F);
            float x = screen.x() - width / 2.0F;
            float y = screen.y() - 5.75F;
            event.d()
                    .a(
                            event.h(),
                            x,
                            y,
                            width,
                            11.5F,
                            3.5F,
                            ColorUtil.a(
                                    background, Delta.h().d().o().a(ThemeInfo.BACKGROUND_HUD).b()),
                            1.0F,
                            ColorUtil.a(
                                    background, Delta.h().d().o().a(ThemeInfo.BACKGROUND_HUD).b()),
                            6.0F);
            Fonts.a.a(event.h(), "F", x + 3.0F, y + 3.0F, 5.5F, primary);
            Fonts.e.a(
                    event.h(),
                    text,
                    x + 3.0F + 5.5F + 2.5F,
                    y + (11.5F - Fonts.e.a(6.25F)) / 2.0F - 0.25F,
                    6.25F);
        }
    }

    private void a(DrawEvent event, Vec3d gps, Vec3d eyes) {
        int primary = Delta.h().d().o().a(ThemeInfo.PRIMARY).a();
        double dx = gps.x - aM_.player.getX();
        double dz = gps.z - aM_.player.getZ();
        float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float angle = MathHelper.wrapDegrees(targetYaw - aM_.player.getYaw());
        float cx = aM_.getWindow().getScaledWidth() / 2.0F;
        float cy = aM_.getWindow().getScaledHeight() * 0.25F;
        if (event.i() != null && event.i().getMatrices() != null) {
            Matrix3x2fStack matrices = event.i().getMatrices();
            matrices.pushMatrix();
            matrices.translate(cx, cy);
            matrices.rotate((float) Math.toRadians(angle));
            event.d()
                    .a(
                            event.h(),
                            Identifier.of("diadlo", "pictures/triangle.png"),
                            -7.0F,
                            -7.0F,
                            14.0F,
                            14.0F,
                            0.0F,
                            primary);
            matrices.popMatrix();
        } else {
            event.d()
                    .a(
                            event.h(),
                            Identifier.of("diadlo", "pictures/triangle.png"),
                            cx - 7.0F,
                            cy - 7.0F,
                            14.0F,
                            14.0F,
                            0.0F,
                            primary);
        }

        Text text = Text.literal(String.format(Locale.US, "%.1fм", eyes.distanceTo(gps)));
        Fonts.d.a(event.h(), text, cx - Fonts.d.a(text, 7.0F) / 2.0F, cy + 7.0F + 2.0F, 7.0F);
    }

    public static enum a {
        NONE,
        WAY,
        GPS;
    }

    public static class b {
        private final String a;
        private final Vec3d b;

        public b(String name, Vec3d position) {
            this.a = name;
            this.b = position;
        }

        public String a() {
            return this.a;
        }

        public Vec3d b() {
            return this.b;
        }
    }
}
