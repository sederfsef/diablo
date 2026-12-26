package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.command.CommandSource;
import net.minecraft.text.ClickEvent.RunCommand;
import net.minecraft.text.HoverEvent.ShowText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;

import org.apache.commons.io.FilenameUtils;

import diadlo.Diadlo;
import diadlo.engine.util.ChatUtil;
import diadlo.utils.cfg.ConfigManager;

import java.io.File;
import java.util.Arrays;
import java.util.stream.Stream;

@Command(a = "config", aliases = "cfg")
public class ConfigCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        ((LiteralArgumentBuilder)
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
                                                                                                                                                                                        "save")
                                                                                                                                                                                .executes(
                                                                                                                                                                                        context -> {
                                                                                                                                                                                            ChatUtil
                                                                                                                                                                                                    .a(
                                                                                                                                                                                                            "Использование:"
                                                                                                                                                                                                                + " .cfg"
                                                                                                                                                                                                                + " save"
                                                                                                                                                                                                                + " <имя>");
                                                                                                                                                                                            return 1;
                                                                                                                                                                                        }))
                                                                                                                                                                .then(
                                                                                                                                                                        this
                                                                                                                                                                                .b(
                                                                                                                                                                                        "имя")
                                                                                                                                                                                .executes(
                                                                                                                                                                                        context2 -> {
                                                                                                                                                                                            String
                                                                                                                                                                                                    configName =
                                                                                                                                                                                                            this
                                                                                                                                                                                                                    .a(
                                                                                                                                                                                                                            context2,
                                                                                                                                                                                                                            "имя");
                                                                                                                                                                                            if (Diadlo
                                                                                                                                                                                                                    .get
                                                                                                                                                                                                            != null
                                                                                                                                                                                                    && Diadlo
                                                                                                                                                                                                                    .get
                                                                                                                                                                                                                    .configManager
                                                                                                                                                                                                            != null) {
                                                                                                                                                                                                Diadlo
                                                                                                                                                                                                        .get
                                                                                                                                                                                                        .configManager
                                                                                                                                                                                                        .saveConfig(
                                                                                                                                                                                                                configName);
                                                                                                                                                                                                ChatUtil
                                                                                                                                                                                                        .a(
                                                                                                                                                                                                                "Конфиг"
                                                                                                                                                                                                                    + " с именем"
                                                                                                                                                                                                                    + " \""
                                                                                                                                                                                                                        + configName
                                                                                                                                                                                                                        + "\" успешно"
                                                                                                                                                                                                                        + " сохранён!");
                                                                                                                                                                                            } else {
                                                                                                                                                                                                ChatUtil
                                                                                                                                                                                                        .a(
                                                                                                                                                                                                                "Ошибка"
                                                                                                                                                                                                                    + " менеджера"
                                                                                                                                                                                                                    + " конфигураций.");
                                                                                                                                                                                            }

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
                                                                                                                                                                                                + " .cfg"
                                                                                                                                                                                                + " load"
                                                                                                                                                                                                + " <имя>");
                                                                                                                                                                            return 1;
                                                                                                                                                                        }))
                                                                                                                                                .then(
                                                                                                                                                        this
                                                                                                                                                                .b(
                                                                                                                                                                        "имя")
                                                                                                                                                                .suggests(
                                                                                                                                                                        this
                                                                                                                                                                                .c())
                                                                                                                                                                .executes(
                                                                                                                                                                        context4 -> {
                                                                                                                                                                            String
                                                                                                                                                                                    configName =
                                                                                                                                                                                            this
                                                                                                                                                                                                    .a(
                                                                                                                                                                                                            context4,
                                                                                                                                                                                                            "имя");
                                                                                                                                                                            if (Diadlo
                                                                                                                                                                                                    .get
                                                                                                                                                                                            != null
                                                                                                                                                                                    && Diadlo
                                                                                                                                                                                                    .get
                                                                                                                                                                                                    .configManager
                                                                                                                                                                                            != null
                                                                                                                                                                                    && Diadlo
                                                                                                                                                                                            .get
                                                                                                                                                                                            .configManager
                                                                                                                                                                                            .loadConfig(
                                                                                                                                                                                                    configName)) {
                                                                                                                                                                                ChatUtil
                                                                                                                                                                                        .a(
                                                                                                                                                                                                "Конфиг"
                                                                                                                                                                                                    + " с именем"
                                                                                                                                                                                                    + " \""
                                                                                                                                                                                                        + configName
                                                                                                                                                                                                        + "\" успешно"
                                                                                                                                                                                                        + " загружен!");
                                                                                                                                                                                return 1;
                                                                                                                                                                            } else {
                                                                                                                                                                                ChatUtil
                                                                                                                                                                                        .a(
                                                                                                                                                                                                "Конфиг"
                                                                                                                                                                                                    + " \""
                                                                                                                                                                                                        + configName
                                                                                                                                                                                                        + "\" не"
                                                                                                                                                                                                        + " найден.");
                                                                                                                                                                                return 1;
                                                                                                                                                                            }
                                                                                                                                                                        }))))
                                                                                                                .then(
                                                                                                                        this
                                                                                                                                .a(
                                                                                                                                        "list")
                                                                                                                                .executes(
                                                                                                                                        context5 -> {
                                                                                                                                            File
                                                                                                                                                    configDir =
                                                                                                                                                            ConfigManager
                                                                                                                                                                    .configDirectory;
                                                                                                                                            File
                                                                                                                                                            []
                                                                                                                                                    files =
                                                                                                                                                            configDir
                                                                                                                                                                            != null
                                                                                                                                                                    ? configDir
                                                                                                                                                                            .listFiles(
                                                                                                                                                                                    (dir,
                                                                                                                                                                                            name) ->
                                                                                                                                                                                            name
                                                                                                                                                                                                    .endsWith(
                                                                                                                                                                                                            ".json"))
                                                                                                                                                                    : null;
                                                                                                                                            if (files
                                                                                                                                                            != null
                                                                                                                                                    && files.length
                                                                                                                                                            != 0) {
                                                                                                                                                ChatUtil
                                                                                                                                                        .a(
                                                                                                                                                                "Список"
                                                                                                                                                                    + " конфигов"
                                                                                                                                                                    + " ("
                                                                                                                                                                        + files.length
                                                                                                                                                                        + "):");

                                                                                                                                                for (File
                                                                                                                                                        file :
                                                                                                                                                                files) {
                                                                                                                                                    String
                                                                                                                                                            cfgName =
                                                                                                                                                                    FilenameUtils
                                                                                                                                                                            .removeExtension(
                                                                                                                                                                                    file
                                                                                                                                                                                            .getName());
                                                                                                                                                    MutableText
                                                                                                                                                            cfgText =
                                                                                                                                                                    Text
                                                                                                                                                                            .literal(
                                                                                                                                                                                    "  ● "
                                                                                                                                                                                            + cfgName)
                                                                                                                                                                            .setStyle(
                                                                                                                                                                                    Style
                                                                                                                                                                                            .EMPTY
                                                                                                                                                                                            .withFormatting(
                                                                                                                                                                                                    Formatting
                                                                                                                                                                                                            .WHITE));
                                                                                                                                                    MutableText
                                                                                                                                                            loadBtn =
                                                                                                                                                                    Text
                                                                                                                                                                            .literal(
                                                                                                                                                                                    " [Загрузить]")
                                                                                                                                                                            .setStyle(
                                                                                                                                                                                    Style
                                                                                                                                                                                            .EMPTY
                                                                                                                                                                                            .withFormatting(
                                                                                                                                                                                                    Formatting
                                                                                                                                                                                                            .GREEN)
                                                                                                                                                                                            .withClickEvent(
                                                                                                                                                                                                    new RunCommand(
                                                                                                                                                                                                            ".cfg load"
                                                                                                                                                                                                                + " "
                                                                                                                                                                                                                    + cfgName))
                                                                                                                                                                                            .withHoverEvent(
                                                                                                                                                                                                    new ShowText(
                                                                                                                                                                                                            Text
                                                                                                                                                                                                                    .literal(
                                                                                                                                                                                                                            "Нажмите"
                                                                                                                                                                                                                                + " для загрузки"
                                                                                                                                                                                                                                + " конфига"
                                                                                                                                                                                                                                + " "
                                                                                                                                                                                                                                    + cfgName)
                                                                                                                                                                                                                    .setStyle(
                                                                                                                                                                                                                            Style
                                                                                                                                                                                                                                    .EMPTY
                                                                                                                                                                                                                                    .withFormatting(
                                                                                                                                                                                                                                            Formatting
                                                                                                                                                                                                                                                    .GREEN)))));
                                                                                                                                                    MutableText
                                                                                                                                                            removeBtn =
                                                                                                                                                                    Text
                                                                                                                                                                            .literal(
                                                                                                                                                                                    " [Удалить]")
                                                                                                                                                                            .setStyle(
                                                                                                                                                                                    Style
                                                                                                                                                                                            .EMPTY
                                                                                                                                                                                            .withFormatting(
                                                                                                                                                                                                    Formatting
                                                                                                                                                                                                            .RED)
                                                                                                                                                                                            .withClickEvent(
                                                                                                                                                                                                    new RunCommand(
                                                                                                                                                                                                            ".cfg remove"
                                                                                                                                                                                                                + " "
                                                                                                                                                                                                                    + cfgName))
                                                                                                                                                                                            .withHoverEvent(
                                                                                                                                                                                                    new ShowText(
                                                                                                                                                                                                            Text
                                                                                                                                                                                                                    .literal(
                                                                                                                                                                                                                            "Нажмите"
                                                                                                                                                                                                                                + " для удаления"
                                                                                                                                                                                                                                + " конфига"
                                                                                                                                                                                                                                + " "
                                                                                                                                                                                                                                    + cfgName)
                                                                                                                                                                                                                    .setStyle(
                                                                                                                                                                                                                            Style
                                                                                                                                                                                                                                    .EMPTY
                                                                                                                                                                                                                                    .withFormatting(
                                                                                                                                                                                                                                            Formatting
                                                                                                                                                                                                                                                    .RED)))));
                                                                                                                                                    ChatUtil
                                                                                                                                                            .a(
                                                                                                                                                                    Text
                                                                                                                                                                            .empty()
                                                                                                                                                                            .append(
                                                                                                                                                                                    cfgText)
                                                                                                                                                                            .append(
                                                                                                                                                                                    loadBtn)
                                                                                                                                                                            .append(
                                                                                                                                                                                    removeBtn));
                                                                                                                                                }

                                                                                                                                                return 1;
                                                                                                                                            } else {
                                                                                                                                                ChatUtil
                                                                                                                                                        .a(
                                                                                                                                                                "Список"
                                                                                                                                                                    + " конфигураций"
                                                                                                                                                                    + " пуст.");
                                                                                                                                                return 1;
                                                                                                                                            }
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
                                                                                                                                                                + " .cfg"
                                                                                                                                                                + " remove"
                                                                                                                                                                + " <имя>");
                                                                                                                                            return 1;
                                                                                                                                        }))
                                                                                                                .then(
                                                                                                                        this
                                                                                                                                .b(
                                                                                                                                        "имя")
                                                                                                                                .suggests(
                                                                                                                                        this
                                                                                                                                                .c())
                                                                                                                                .executes(
                                                                                                                                        context8 -> {
                                                                                                                                            String
                                                                                                                                                    configName =
                                                                                                                                                            this
                                                                                                                                                                    .a(
                                                                                                                                                                            context8,
                                                                                                                                                                            "имя");
                                                                                                                                            if (Diadlo
                                                                                                                                                                    .get
                                                                                                                                                            != null
                                                                                                                                                    && Diadlo
                                                                                                                                                                    .get
                                                                                                                                                                    .configManager
                                                                                                                                                            != null
                                                                                                                                                    && Diadlo
                                                                                                                                                            .get
                                                                                                                                                            .configManager
                                                                                                                                                            .deleteConfig(
                                                                                                                                                                    configName)) {
                                                                                                                                                ChatUtil
                                                                                                                                                        .a(
                                                                                                                                                                "Конфиг"
                                                                                                                                                                    + " \""
                                                                                                                                                                        + configName
                                                                                                                                                                        + "\" успешно"
                                                                                                                                                                        + " удален!");
                                                                                                                                                return 1;
                                                                                                                                            } else {
                                                                                                                                                ChatUtil
                                                                                                                                                        .a(
                                                                                                                                                                "Конфиг"
                                                                                                                                                                    + " \""
                                                                                                                                                                        + configName
                                                                                                                                                                        + "\" не"
                                                                                                                                                                        + " найден.");
                                                                                                                                                return 1;
                                                                                                                                            }
                                                                                                                                        }))))
                                                                                .then(
                                                                                        ((LiteralArgumentBuilder)
                                                                                                        this
                                                                                                                .a(
                                                                                                                        "delete")
                                                                                                                .executes(
                                                                                                                        context7 -> {
                                                                                                                            ChatUtil
                                                                                                                                    .a(
                                                                                                                                            "Использование:"
                                                                                                                                                + " .cfg"
                                                                                                                                                + " delete"
                                                                                                                                                + " <имя>");
                                                                                                                            return 1;
                                                                                                                        }))
                                                                                                .then(
                                                                                                        this
                                                                                                                .b(
                                                                                                                        "имя")
                                                                                                                .suggests(
                                                                                                                        this
                                                                                                                                .c())
                                                                                                                .executes(
                                                                                                                        context8 -> {
                                                                                                                            String
                                                                                                                                    configName =
                                                                                                                                            this
                                                                                                                                                    .a(
                                                                                                                                                            context8,
                                                                                                                                                            "имя");
                                                                                                                            if (Diadlo
                                                                                                                                                    .get
                                                                                                                                            != null
                                                                                                                                    && Diadlo
                                                                                                                                                    .get
                                                                                                                                                    .configManager
                                                                                                                                            != null
                                                                                                                                    && Diadlo
                                                                                                                                            .get
                                                                                                                                            .configManager
                                                                                                                                            .deleteConfig(
                                                                                                                                                    configName)) {
                                                                                                                                ChatUtil
                                                                                                                                        .a(
                                                                                                                                                "Конфиг"
                                                                                                                                                    + " \""
                                                                                                                                                        + configName
                                                                                                                                                        + "\" успешно"
                                                                                                                                                        + " удален!");
                                                                                                                                return 1;
                                                                                                                            } else {
                                                                                                                                ChatUtil
                                                                                                                                        .a(
                                                                                                                                                "Конфиг"
                                                                                                                                                    + " \""
                                                                                                                                                        + configName
                                                                                                                                                        + "\" не"
                                                                                                                                                        + " найден.");
                                                                                                                                return 1;
                                                                                                                            }
                                                                                                                        }))))
                                                                .then(
                                                                        this.a("dir")
                                                                                .executes(
                                                                                        context9 -> {
                                                                                            File
                                                                                                    configDir =
                                                                                                            ConfigManager
                                                                                                                    .configDirectory;
                                                                                            if (configDir
                                                                                                    != null) {
                                                                                                configDir
                                                                                                        .mkdirs();
                                                                                                Util
                                                                                                        .getOperatingSystem()
                                                                                                        .open(
                                                                                                                configDir);
                                                                                                ChatUtil
                                                                                                        .a(
                                                                                                                "Папка"
                                                                                                                    + " с конфигурациями"
                                                                                                                    + " открыта"
                                                                                                                    + " в проводнике.");
                                                                                            }

                                                                                            return 1;
                                                                                        })))
                                                .then(
                                                        this.a("clear")
                                                                .executes(
                                                                        context10 -> {
                                                                            File configDir =
                                                                                    ConfigManager
                                                                                            .configDirectory;
                                                                            File[] files =
                                                                                    configDir
                                                                                                    != null
                                                                                            ? configDir
                                                                                                    .listFiles(
                                                                                                            (dir,
                                                                                                                    name) ->
                                                                                                                    name
                                                                                                                            .endsWith(
                                                                                                                                    ".json"))
                                                                                            : null;
                                                                            if (files != null) {
                                                                                for (File file :
                                                                                        files) {
                                                                                    if (Diadlo.get
                                                                                                    != null
                                                                                            && Diadlo
                                                                                                            .get
                                                                                                            .configManager
                                                                                                    != null) {
                                                                                        Diadlo.get
                                                                                                .configManager
                                                                                                .deleteConfig(
                                                                                                        FilenameUtils
                                                                                                                .removeExtension(
                                                                                                                        file
                                                                                                                                .getName()));
                                                                                    } else {
                                                                                        file
                                                                                                .delete();
                                                                                    }
                                                                                }
                                                                            }

                                                                            ChatUtil.a(
                                                                                    "Все конфигурации"
                                                                                        + " были"
                                                                                        + " удалены.");
                                                                            return 1;
                                                                        })))
                                .then(
                                        this.a("reset")
                                                .executes(
                                                        contextReset -> {
                                                            if (Diadlo.get != null
                                                                    && Diadlo.get.configManager
                                                                            != null) {
                                                                Diadlo.get.configManager
                                                                        .resetToDefaults();
                                                                ChatUtil.a(
                                                                        "Конфиг сброшен до настроек"
                                                                            + " по умолчанию!");
                                                            }

                                                            return 1;
                                                        })))
                .executes(
                        context11 -> {
                            ChatUtil.a(
                                    "Использование: .cfg"
                                        + " <save|load|list|remove|delete|dir|clear|reset>");
                            return 1;
                        });
    }

    private SuggestionProvider<CommandSource> c() {
        return (context, builder) -> {
            File configDir = ConfigManager.configDirectory;
            File[] files;
            if (configDir != null
                    && configDir.exists()
                    && (files = configDir.listFiles((dir, name) -> name.endsWith(".json")))
                            != null) {
                Stream<String> map =
                        Arrays.stream(files)
                                .map(File::getName)
                                .map(name2 -> name2.substring(0, name2.length() - 5));
                map.forEach(builder::suggest);
            }

            return builder.buildFuture();
        };
    }
}
