package diadlo.utils.commands.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.Diadlo;
import diadlo.utils.cfg.Config;
import diadlo.utils.cfg.ConfigManager;
import diadlo.utils.commands.Command;
import diadlo.utils.commands.CommandContext;
import diadlo.utils.commands.CommandException;
import diadlo.utils.misc.ChatUtil;

import java.util.List;

@Environment(EnvType.CLIENT)
public class ConfigCommand implements Command {
    private static final ConfigCommand INSTANCE = new ConfigCommand();

    public static ConfigCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "config";
    }

    @Override
    public List<String> aliases() {
        return List.of("config", "cfg");
    }

    @Override
    public String usage() {
        return ".config <load/save/delete/list/reset> [name]";
    }

    @Override
    public String description() {
        return "Управление конфигами клиента";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            String[] parts = input.trim().split("\\s+");
            String action = parts[0].toLowerCase();
            ConfigManager configManager = Diadlo.get.configManager;
            if (configManager == null) {
                configManager = new ConfigManager();
            }

            switch (action) {
                case "load":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .cfg load <name>");
                        }

                        String namex = parts[1];
                        boolean ok = configManager.loadConfig(namex);
                        if (!ok) {
                            throw new CommandException(
                                    "Не удалось загрузить конфиг '" + namex + "'!");
                        }

                        ChatUtil.addText(
                                Text.literal("Конфиг '" + namex + "' успешно загружен!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GREEN)));
                        break;
                    }
                case "save":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .cfg save <name>");
                        }

                        String namex = parts[1];
                        boolean ok = configManager.saveConfig(namex);
                        if (!ok) {
                            throw new CommandException(
                                    "Не удалось сохранить конфиг '" + namex + "'!");
                        }

                        ChatUtil.addText(
                                Text.literal("Конфиг '" + namex + "' успешно сохранен!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GREEN)));
                        break;
                    }
                case "delete":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .cfg delete <name>");
                        }

                        String name = parts[1];
                        Config cfg = configManager.findConfig(name);
                        if (cfg == null) {
                            throw new CommandException("Конфиг '" + name + "' не найден!");
                        }

                        if (cfg.getFile() != null && cfg.getFile().exists()) {
                            cfg.getFile().delete();
                        }

                        ChatUtil.addText(
                                Text.literal("Конфиг '" + name + "' удален!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                case "list":
                    {
                        List<Config> configs = ConfigManager.getLoadedConfigs();
                        if (configs.isEmpty()) {
                            ChatUtil.addText(
                                    Text.literal("Список конфигов пуст!")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                            return;
                        }

                        ChatUtil.addText(
                                Text.literal("Доступные конфиги:")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));

                        for (Config cfgx : configs) {
                            MutableText line =
                                    Text.empty()
                                            .append(
                                                    Text.literal("● ")
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.GRAY)))
                                            .append(
                                                    Text.literal(cfgx.getName())
                                                            .setStyle(
                                                                    Style.EMPTY.withFormatting(
                                                                            Formatting.WHITE)));
                            ChatUtil.addText(line);
                        }
                        break;
                    }
                case "reset":
                    {
                        configManager.resetToDefaults();
                        ChatUtil.addText(
                                Text.literal("Все настройки сброшены по умолчанию!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GREEN)));
                        break;
                    }
                default:
                    {
                        throw new CommandException(
                                "Неизвестное действие: "
                                        + action
                                        + ". Допустимы: load, save, delete, list, reset");
                    }
            }
        } else {
            throw new CommandException("Использование: " + this.usage());
        }
    }
}
