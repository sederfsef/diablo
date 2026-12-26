package diadlo.utils.commands.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import org.lwjgl.glfw.GLFW;

import diadlo.Diadlo;
import diadlo.module.api.Module;
import diadlo.module.api.ModuleManager;
import diadlo.utils.commands.Command;
import diadlo.utils.commands.CommandContext;
import diadlo.utils.commands.CommandException;
import diadlo.utils.misc.ChatUtil;

import java.util.List;

@Environment(EnvType.CLIENT)
public class BindCommand implements Command {
    private static final BindCommand INSTANCE = new BindCommand();

    public static BindCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "bind";
    }

    @Override
    public List<String> aliases() {
        return List.of("bind", "b");
    }

    @Override
    public String usage() {
        return ".bind <set/clear/list> [module] [key]";
    }

    @Override
    public String description() {
        return "Привязка клавиш к модулям";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        if (input != null && !input.isBlank()) {
            String[] parts = input.trim().split("\\s+");
            String action = parts[0].toLowerCase();
            ModuleManager manager = Diadlo.get.manager;
            switch (action) {
                case "set":
                    {
                        if (parts.length < 3) {
                            throw new CommandException("Использование: .bind set <module> <key>");
                        }

                        String modName = parts[1];
                        String keyStr = parts[2].toUpperCase();
                        Module mod = this.getModuleByName(modName);
                        if (mod == null) {
                            throw new CommandException("Модуль '" + modName + "' не найден!");
                        }

                        int keyCode = this.parseKey(keyStr);
                        mod.bind = keyCode;
                        ChatUtil.addText(
                                Text.literal("Привязано " + mod.name + " к клавише " + keyStr)
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GREEN)));
                        break;
                    }
                case "clear":
                    {
                        if (parts.length < 2) {
                            throw new CommandException("Использование: .bind clear <module>");
                        }

                        String modName = parts[1];
                        Module mod = this.getModuleByName(modName);
                        if (mod == null) {
                            throw new CommandException("Модуль '" + modName + "' не найден!");
                        }

                        mod.bind = -1;
                        ChatUtil.addText(
                                Text.literal("Привязка для " + mod.name + " сброшена!")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        break;
                    }
                case "list":
                    {
                        if (manager == null) {
                            return;
                        }

                        List<Module> modules = manager.getModules();
                        ChatUtil.addText(
                                Text.literal("Список биндов:")
                                        .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        boolean found = false;

                        for (Module mod : modules) {
                            if (mod.bind > 0) {
                                found = true;
                                String keyName = GLFW.glfwGetKeyName(mod.bind, 0);
                                if (keyName == null) {
                                    keyName = String.valueOf(mod.bind);
                                }

                                MutableText line =
                                        Text.empty()
                                                .append(
                                                        Text.literal("● ")
                                                                .setStyle(
                                                                        Style.EMPTY.withFormatting(
                                                                                Formatting.GRAY)))
                                                .append(
                                                        Text.literal(mod.name)
                                                                .setStyle(
                                                                        Style.EMPTY.withFormatting(
                                                                                Formatting.WHITE)))
                                                .append(
                                                        Text.literal(" -> " + keyName.toUpperCase())
                                                                .setStyle(
                                                                        Style.EMPTY.withFormatting(
                                                                                Formatting.GRAY)));
                                ChatUtil.addText(line);
                            }
                        }

                        if (!found) {
                            ChatUtil.addText(
                                    Text.literal("Бинды отсутствуют!")
                                            .setStyle(Style.EMPTY.withFormatting(Formatting.GRAY)));
                        }
                        break;
                    }
                default:
                    {
                        throw new CommandException(
                                "Неизвестное действие: "
                                        + action
                                        + ". Допустимы: set, clear, list");
                    }
            }
        } else {
            throw new CommandException("Использование: " + this.usage());
        }
    }

    private Module getModuleByName(String name) {
        if (Diadlo.get != null && Diadlo.get.manager != null) {
            for (Module m : Diadlo.get.manager.getModules()) {
                if (m.name != null && m.name.equalsIgnoreCase(name)) {
                    return m;
                }

                if (m.displayName != null && m.displayName.equalsIgnoreCase(name)) {
                    return m;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private int parseKey(String keyStr) {
        if (keyStr.length() == 1) {
            char c = keyStr.charAt(0);
            return 65 + (c - 65);
        } else {
            return -1;
        }
    }
}
