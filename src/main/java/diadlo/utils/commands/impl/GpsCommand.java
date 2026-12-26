package diadlo.utils.commands.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.utils.commands.Command;
import diadlo.utils.commands.CommandContext;
import diadlo.utils.commands.CommandException;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.waypoint.WaypointManager;

import java.util.List;

@Environment(EnvType.CLIENT)
public class GpsCommand implements Command {
    private static final GpsCommand INSTANCE = new GpsCommand();
    public static boolean gpsEnabled = false;
    public static double x = 0.0;
    public static double z = 0.0;

    public static GpsCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "gps";
    }

    @Override
    public List<String> aliases() {
        return List.of("gps");
    }

    @Override
    public String usage() {
        return ".gps <x> <z> | .gps off | .gps info";
    }

    @Override
    public String description() {
        return "Управление GPS навигатором";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            String[] parts = input.trim().split("\\s+");
            String arg = parts[0].toLowerCase();
            PlayerEntity player = MinecraftClient.getInstance().player;
            if (arg.equals("off")) {
                gpsEnabled = false;
                WaypointManager.getInstance().remove("GPS");
                ChatUtil.addText(
                        Text.literal("GPS отключен!")
                                .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
            } else if (arg.equals("info")) {
                if (!gpsEnabled) {
                    ChatUtil.addText(
                            Text.literal("Сейчас GPS отключен!")
                                    .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                } else {
                    MutableText msg =
                            Text.empty()
                                    .append(
                                            Text.literal("Информация о текущем GPS: ")
                                                    .setStyle(
                                                            Style.EMPTY.withFormatting(
                                                                    Formatting.GRAY)))
                                    .append(
                                            Text.literal("x: ")
                                                    .setStyle(
                                                            Style.EMPTY.withFormatting(
                                                                    Formatting.GRAY)))
                                    .append(
                                            Text.literal(String.format("%.1f", x))
                                                    .setStyle(
                                                            Style.EMPTY.withFormatting(
                                                                    Formatting.WHITE)))
                                    .append(
                                            Text.literal(" z: ")
                                                    .setStyle(
                                                            Style.EMPTY.withFormatting(
                                                                    Formatting.GRAY)))
                                    .append(
                                            Text.literal(String.format("%.1f", z))
                                                    .setStyle(
                                                            Style.EMPTY.withFormatting(
                                                                    Formatting.WHITE)));
                    ChatUtil.addText(msg);
                }
            } else {
                if (parts.length < 2) {
                    throw new CommandException("Использование: " + this.usage());
                }

                try {
                    double targetX = Double.parseDouble(parts[0]);
                    double targetZ = Double.parseDouble(parts[1]);
                    double targetY = player != null ? player.getY() : 64.0;
                    gpsEnabled = true;
                    x = targetX;
                    z = targetZ;
                    WaypointManager.getInstance().add("GPS", targetX, targetY, targetZ);
                    MutableText msg =
                            Text.empty()
                                    .append(
                                            Text.literal("GPS метка установлена на ")
                                                    .setStyle(
                                                            Style.EMPTY.withFormatting(
                                                                    Formatting.GRAY)))
                                    .append(
                                            Text.literal(
                                                            String.format(
                                                                    "X: %.1f, Z: %.1f",
                                                                    targetX, targetZ))
                                                    .setStyle(
                                                            Style.EMPTY.withFormatting(
                                                                    Formatting.WHITE)));
                    ChatUtil.addText(msg);
                } catch (NumberFormatException var13) {
                    throw new CommandException("Неверный формат координат GPS: " + input);
                }
            }
        } else {
            throw new CommandException("Использование: " + this.usage());
        }
    }
}
