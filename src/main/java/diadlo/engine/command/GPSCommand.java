package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import net.minecraft.command.CommandSource;
import net.minecraft.util.math.Vec3d;

import diadlo.engine.core.Delta;
import diadlo.engine.util.ChatUtil;

@Command(a = "gps")
public class GPSCommand extends BaseCommand {
    private Vec3d c;

    public Vec3d c() {
        return this.c;
    }

    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        ((LiteralArgumentBuilder)
                                        ((LiteralArgumentBuilder)
                                                        builder.then(
                                                                this.a("off")
                                                                        .executes(
                                                                                context -> {
                                                                                    if (this.c
                                                                                            == null) {
                                                                                        ChatUtil.a(
                                                                                                "GPS-метка"
                                                                                                    + " сейчас"
                                                                                                    + " отсутствует");
                                                                                        return 1;
                                                                                    } else {
                                                                                        this.c =
                                                                                                null;
                                                                                        ChatUtil.a(
                                                                                                "GPS-метка"
                                                                                                    + " больше"
                                                                                                    + " не отображается");
                                                                                        return 1;
                                                                                    }
                                                                                })))
                                                .then(
                                                        ((RequiredArgumentBuilder)
                                                                        this.e("x")
                                                                                .executes(
                                                                                        context2 -> {
                                                                                            ChatUtil
                                                                                                    .a(
                                                                                                            "Использование:"
                                                                                                                + " .gps"
                                                                                                                + " <x> <z>,"
                                                                                                                + " .gps"
                                                                                                                + " <x> <y>"
                                                                                                                + " <z> или"
                                                                                                                + " .gps"
                                                                                                                + " off");
                                                                                            return 1;
                                                                                        }))
                                                                .then(
                                                                        ((RequiredArgumentBuilder)
                                                                                        this.e(
                                                                                                        "y или"
                                                                                                            + " z")
                                                                                                .executes(
                                                                                                        context3 -> {
                                                                                                            this
                                                                                                                    .a(
                                                                                                                            new Vec3d(
                                                                                                                                    this
                                                                                                                                            .b(
                                                                                                                                                    context3,
                                                                                                                                                    "x"),
                                                                                                                                    aM_
                                                                                                                                            .player
                                                                                                                                            .getY(),
                                                                                                                                    this
                                                                                                                                            .b(
                                                                                                                                                    context3,
                                                                                                                                                    "y или"
                                                                                                                                                        + " z")));
                                                                                                            return 1;
                                                                                                        }))
                                                                                .then(
                                                                                        this.e("z")
                                                                                                .executes(
                                                                                                        context4 -> {
                                                                                                            this
                                                                                                                    .a(
                                                                                                                            new Vec3d(
                                                                                                                                    this
                                                                                                                                            .b(
                                                                                                                                                    context4,
                                                                                                                                                    "x"),
                                                                                                                                    this
                                                                                                                                            .b(
                                                                                                                                                    context4,
                                                                                                                                                    "y или"
                                                                                                                                                        + " z"),
                                                                                                                                    this
                                                                                                                                            .b(
                                                                                                                                                    context4,
                                                                                                                                                    "z")));
                                                                                                            return 1;
                                                                                                        })))))
                                .then(
                                        this.a("event")
                                                .executes(
                                                        context5 -> {
                                                            Delta.h()
                                                                    .d()
                                                                    .u()
                                                                    .c()
                                                                    .a(WayCommand.a.GPS);
                                                            aM_.player.networkHandler
                                                                    .sendChatCommand("event delay");
                                                            return 1;
                                                        })))
                .executes(
                        context6 -> {
                            ChatUtil.a(
                                    "Использование: .gps <x> <z>, .gps <x> <y> <z> или .gps off");
                            return 1;
                        });
    }

    public void a(Vec3d pos) {
        this.c = pos;
        ChatUtil.a(
                "GPS-метка установлена: "
                        + (int) pos.getX()
                        + ", "
                        + (int) pos.getY()
                        + ", "
                        + (int) pos.getZ());
    }
}
