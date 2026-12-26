package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.block.Blocks;
import net.minecraft.command.CommandSource;
import net.minecraft.registry.Registries;

import diadlo.engine.util.ChatUtil;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Command(a = "nuker", aliases = "nuk")
public class NukerCommand extends BaseCommand {
    private static final List<String> BLOCKS = new CopyOnWriteArrayList<>();

    public static List<String> getBlocks() {
        return BLOCKS;
    }

    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("add")
                                        .executes(
                                                context -> {
                                                    ChatUtil.a("Использование: .nuker add <блок>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("блок")
                                        .suggests(this.suggestAllBlocks())
                                        .executes(
                                                context2 -> {
                                                    String blockName =
                                                            this.a(context2, "блок").toLowerCase();
                                                    if (BLOCKS.contains(blockName)) {
                                                        ChatUtil.a(
                                                                "Блок \""
                                                                        + blockName
                                                                        + "\" уже в списке Nuker.");
                                                        return 1;
                                                    } else {
                                                        BLOCKS.add(blockName);
                                                        ChatUtil.a(
                                                                "Блок \""
                                                                        + blockName
                                                                        + "\" успешно добавлен в"
                                                                        + " Nuker!");
                                                        return 1;
                                                    }
                                                })));
        builder.then(
                ((LiteralArgumentBuilder)
                                this.a("remove")
                                        .executes(
                                                context3 -> {
                                                    ChatUtil.a(
                                                            "Использование: .nuker remove <блок>");
                                                    return 1;
                                                }))
                        .then(
                                this.d("блок")
                                        .suggests(this.suggestAddedBlocks())
                                        .executes(
                                                context4 -> {
                                                    String blockName =
                                                            this.a(context4, "блок").toLowerCase();
                                                    if (BLOCKS.remove(blockName)) {
                                                        ChatUtil.a(
                                                                "Блок \""
                                                                        + blockName
                                                                        + "\" удален из списка"
                                                                        + " Nuker.");
                                                    } else {
                                                        ChatUtil.a(
                                                                "Блок \""
                                                                        + blockName
                                                                        + "\" не найден в списке"
                                                                        + " Nuker.");
                                                    }

                                                    return 1;
                                                })));
        builder.then(
                this.a("clear")
                        .executes(
                                context5 -> {
                                    BLOCKS.clear();
                                    ChatUtil.a("Список блоков Nuker очищен.");
                                    return 1;
                                }));
        builder.then(
                this.a("list")
                        .executes(
                                context6 -> {
                                    if (BLOCKS.isEmpty()) {
                                        ChatUtil.a("Список блоков Nuker пуст.");
                                        return 1;
                                    } else {
                                        ChatUtil.a("Список блоков Nuker (" + BLOCKS.size() + "):");

                                        for (String b : BLOCKS) {
                                            ChatUtil.a("  ● " + b);
                                        }

                                        return 1;
                                    }
                                }));
        builder.executes(
                context7 -> {
                    ChatUtil.a("Использование: .nuker <add|remove|clear|list>");
                    return 1;
                });
    }

    private SuggestionProvider<CommandSource> suggestAllBlocks() {
        return (context, builder) -> {
            Registries.BLOCK.stream()
                    .filter(b -> b != Blocks.AIR)
                    .map(b -> Registries.BLOCK.getId(b).getPath())
                    .filter(p -> p.startsWith(builder.getRemainingLowerCase()))
                    .limit(25L)
                    .forEach(builder::suggest);
            return builder.buildFuture();
        };
    }

    private SuggestionProvider<CommandSource> suggestAddedBlocks() {
        return (context, builder) -> {
            BLOCKS.forEach(builder::suggest);
            return builder.buildFuture();
        };
    }
}
