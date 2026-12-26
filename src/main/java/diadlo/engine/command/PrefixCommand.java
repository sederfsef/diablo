package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.command.CommandSource;

import diadlo.engine.util.ChatUtil;

@Command(a = "prefix")
public class PrefixCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        builder.executes(
                                context -> {
                                    String curr = diadlo.utils.commands.impl.PrefixCommand.prefix;
                                    ChatUtil.a(
                                            "Текущий префикс клиента: \""
                                                    + curr
                                                    + "\". Для изменения: .prefix <символ>");
                                    return 1;
                                }))
                .then(
                        this.d("символ")
                                .executes(
                                        context2 -> {
                                            String newPrefix = this.a(context2, "символ");
                                            diadlo.utils.commands.impl.PrefixCommand.prefix =
                                                    newPrefix;
                                            ChatUtil.a(
                                                    "Префикс клиента успешно изменен на \""
                                                            + newPrefix
                                                            + "\"!");
                                            return 1;
                                        }));
    }
}
