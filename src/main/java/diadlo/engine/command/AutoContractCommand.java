package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.command.CommandSource;

import diadlo.engine.util.ChatUtil;

@Command(a = "autocontract", aliases = "act")
public class AutoContractCommand extends BaseCommand {
    public static String targetNickname = null;

    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        builder.executes(
                                context -> {
                                    String curr = targetNickname;
                                    ChatUtil.a(
                                            "Текущая цель авто-контракта: "
                                                    + (curr == null ? "не задана" : curr));
                                    return 1;
                                }))
                .then(
                        this.d("никнейм")
                                .executes(
                                        context2 -> {
                                            String name = this.a(context2, "никнейм");
                                            targetNickname = name;
                                            ChatUtil.a("Цель авто-контракта установлена: " + name);
                                            return 1;
                                        }));
    }
}
