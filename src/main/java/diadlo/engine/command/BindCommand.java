package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.command.CommandSource;
import net.minecraft.text.ClickEvent.RunCommand;
import net.minecraft.text.HoverEvent.ShowText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import org.lwjgl.glfw.GLFW;

import diadlo.Diadlo;
import diadlo.engine.util.ChatUtil;
import diadlo.module.api.Module;
import diadlo.module.api.ModuleManager;
import diadlo.ui.gui.util.KeyMapper;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Command(a = "bind", aliases = "b")
public class BindCommand extends BaseCommand {
    private static final Map<String, Integer> KEY_MAP = new HashMap<>();

    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        builder.then(
                                ((LiteralArgumentBuilder)
                                                this.a("set")
                                                        .executes(
                                                                context -> {
                                                                    ChatUtil.a(
                                                                            "Использование: .bind"
                                                                                + " set <модуль>"
                                                                                + " <клавиша>");
                                                                    return 1;
                                                                }))
                                        .then(
                                                this.d("модуль")
                                                        .suggests(this.suggestModules())
                                                        .then(
                                                                this.d("клавиша")
                                                                        .suggests(
                                                                                this.suggestKeys())
                                                                        .executes(
                                                                                context2 ->
                                                                                        this
                                                                                                .handleSet(
                                                                                                        context2))))))
                .then(
                        ((LiteralArgumentBuilder)
                                        this.a("add")
                                                .executes(
                                                        context -> {
                                                            ChatUtil.a(
                                                                    "Использование: .bind add"
                                                                        + " <модуль> <клавиша>");
                                                            return 1;
                                                        }))
                                .then(
                                        this.d("модуль")
                                                .suggests(this.suggestModules())
                                                .then(
                                                        this.d("клавиша")
                                                                .suggests(this.suggestKeys())
                                                                .executes(
                                                                        context2 ->
                                                                                this.handleSet(
                                                                                        context2)))));
        ((LiteralArgumentBuilder)
                        builder.then(
                                ((LiteralArgumentBuilder)
                                                this.a("clear")
                                                        .executes(
                                                                context -> {
                                                                    ChatUtil.a(
                                                                            "Использование: .bind"
                                                                                + " clear"
                                                                                + " <модуль>");
                                                                    return 1;
                                                                }))
                                        .then(
                                                this.d("модуль")
                                                        .suggests(this.suggestBoundModules())
                                                        .executes(
                                                                context2 ->
                                                                        this.handleClear(
                                                                                context2)))))
                .then(
                        ((LiteralArgumentBuilder)
                                        this.a("remove")
                                                .executes(
                                                        context -> {
                                                            ChatUtil.a(
                                                                    "Использование: .bind remove"
                                                                        + " <модуль>");
                                                            return 1;
                                                        }))
                                .then(
                                        this.d("модуль")
                                                .suggests(this.suggestBoundModules())
                                                .executes(context2 -> this.handleClear(context2))));
        builder.then(
                this.a("list")
                        .executes(
                                context -> {
                                    ModuleManager manager =
                                            Diadlo.get != null ? Diadlo.get.manager : null;
                                    if (manager == null) {
                                        return 1;
                                    } else {
                                        List<Module> bound =
                                                manager.getModules().stream()
                                                        .filter(
                                                                mx ->
                                                                        (mx.bind > 0
                                                                                        || mx.bind
                                                                                                < -100)
                                                                                && mx.bind != -1)
                                                        .toList();
                                        if (bound.isEmpty()) {
                                            ChatUtil.a("Список биндов пуст.");
                                            return 1;
                                        } else {
                                            ChatUtil.a("Список биндов (" + bound.size() + "):");

                                            for (Module m : bound) {
                                                String keyStr = KeyMapper.getKey(m.bind);
                                                MutableText line =
                                                        Text.literal(
                                                                        "  ● " + m.name + " -> "
                                                                                + keyStr)
                                                                .setStyle(
                                                                        Style.EMPTY.withFormatting(
                                                                                Formatting.WHITE));
                                                String removeCmd = ".bind clear " + m.name;
                                                MutableText removeBtn =
                                                        Text.literal(" [Сбросить]")
                                                                .setStyle(
                                                                        Style.EMPTY
                                                                                .withFormatting(
                                                                                        Formatting
                                                                                                .RED)
                                                                                .withClickEvent(
                                                                                        new RunCommand(
                                                                                                removeCmd))
                                                                                .withHoverEvent(
                                                                                        new ShowText(
                                                                                                Text
                                                                                                        .literal(
                                                                                                                "Сбросить"
                                                                                                                    + " бинд"
                                                                                                                    + " для "
                                                                                                                        + m.name)
                                                                                                        .setStyle(
                                                                                                                Style
                                                                                                                        .EMPTY
                                                                                                                        .withFormatting(
                                                                                                                                Formatting
                                                                                                                                        .RED)))));
                                                ChatUtil.a(
                                                        Text.empty()
                                                                .append(line)
                                                                .append(removeBtn));
                                            }

                                            return 1;
                                        }
                                    }
                                }));
        builder.executes(
                context -> {
                    ChatUtil.a("Использование: .bind <set|clear|list> [модуль] [клавиша]");
                    return 1;
                });
    }

    private int handleSet(CommandContext<CommandSource> context) {
        String modName = this.a(context, "модуль");
        String keyStr = this.a(context, "клавиша");
        Module mod = this.findModule(modName);
        if (mod == null) {
            ChatUtil.a("Модуль \"" + modName + "\" не найден.");
            return 1;
        } else {
            int keyCode = this.parseKey(keyStr);
            if (keyCode == -1) {
                ChatUtil.a("Неизвестная клавиша \"" + keyStr + "\".");
                return 1;
            } else {
                mod.setBind(keyCode);
                if (Diadlo.get != null && Diadlo.get.configManager != null) {
                    Diadlo.get.configManager.autoSave();
                }

                ChatUtil.a(
                        "Модуль "
                                + mod.name
                                + " успешно привязан к клавише "
                                + KeyMapper.getKey(keyCode)
                                + "!");
                return 1;
            }
        }
    }

    private int handleClear(CommandContext<CommandSource> context) {
        String modName = this.a(context, "модуль");
        Module mod = this.findModule(modName);
        if (mod == null) {
            ChatUtil.a("Модуль \"" + modName + "\" не найден.");
            return 1;
        } else {
            mod.setBind(-1);
            if (Diadlo.get != null && Diadlo.get.configManager != null) {
                Diadlo.get.configManager.autoSave();
            }

            ChatUtil.a("Бинд для модуля " + mod.name + " сброшен.");
            return 1;
        }
    }

    private Module findModule(String name) {
        if (Diadlo.get != null && Diadlo.get.manager != null && name != null) {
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

    private int parseKey(String str) {
        if (str != null && !str.isBlank()) {
            String upper = str.trim().toUpperCase();
            if (upper.equals("NONE") || upper.equals("CLEAR") || upper.equals("NULL")) {
                return -1;
            } else if (KEY_MAP.containsKey(upper)) {
                return KEY_MAP.get(upper);
            } else {
                if (upper.length() == 1) {
                    char c = upper.charAt(0);
                    if (c >= 'A' && c <= 'Z') {
                        return 65 + (c - 65);
                    }

                    if (c >= '0' && c <= '9') {
                        return 48 + (c - 48);
                    }
                }

                return -1;
            }
        } else {
            return -1;
        }
    }

    private SuggestionProvider<CommandSource> suggestModules() {
        return (context, builder) -> {
            if (Diadlo.get != null && Diadlo.get.manager != null) {
                Diadlo.get.manager.getModules().forEach(m -> builder.suggest(m.name));
            }

            return builder.buildFuture();
        };
    }

    private SuggestionProvider<CommandSource> suggestBoundModules() {
        return (context, builder) -> {
            if (Diadlo.get != null && Diadlo.get.manager != null) {
                Diadlo.get.manager.getModules().stream()
                        .filter(m -> (m.bind > 0 || m.bind < -100) && m.bind != -1)
                        .forEach(m -> builder.suggest(m.name));
            }

            return builder.buildFuture();
        };
    }

    private SuggestionProvider<CommandSource> suggestKeys() {
        return (context, builder) -> {
            KEY_MAP.keySet().stream().limit(30L).forEach(builder::suggest);
            return builder.buildFuture();
        };
    }

    static {
        for (Field f : GLFW.class.getFields()) {
            if (Modifier.isStatic(f.getModifiers()) && f.getName().startsWith("GLFW_KEY_")) {
                try {
                    String shortName = f.getName().substring("GLFW_KEY_".length()).toUpperCase();
                    KEY_MAP.put(shortName, f.getInt(null));
                } catch (Exception var5) {
                }
            }
        }

        KEY_MAP.put("LSHIFT", 340);
        KEY_MAP.put("RSHIFT", 344);
        KEY_MAP.put("LCTRL", 341);
        KEY_MAP.put("RCTRL", 345);
        KEY_MAP.put("LALT", 342);
        KEY_MAP.put("RALT", 346);
        KEY_MAP.put("M3", -102);
        KEY_MAP.put("M4", -103);
        KEY_MAP.put("M5", -104);
    }
}
