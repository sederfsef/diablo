package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;

import diadlo.engine.util.ChatUtil;
import diadlo.module.impl.combat.AttackAura;
import diadlo.ui.inventory.PlayerChestInventoryScreen;
import diadlo.utils.player.PlayerInventoryTracker;
import diadlo.utils.player.TrackedPlayerInventory;

@Command(a = "inventory", aliases = "inv")
public class InventoryCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        builder.executes(
                                context -> {
                                    MinecraftClient mc = MinecraftClient.getInstance();
                                    PlayerEntity targetPlayer = null;
                                    if (mc.targetedEntity instanceof PlayerEntity) {
                                        targetPlayer = (PlayerEntity) mc.targetedEntity;
                                    } else if (AttackAura.target instanceof PlayerEntity) {
                                        targetPlayer = (PlayerEntity) AttackAura.target;
                                    } else if (mc.player != null) {
                                        targetPlayer = mc.player;
                                    }

                                    if (targetPlayer != null) {
                                        this.openInventoryForPlayer(
                                                targetPlayer.getName().getString());
                                    } else {
                                        ChatUtil.a("Использование: .inv <ник игрока>");
                                    }

                                    return 1;
                                }))
                .then(
                        this.d("игрок")
                                .suggests(this.suggestPlayerNames())
                                .executes(
                                        context2 -> {
                                            String playerName = this.a(context2, "игрок");
                                            this.openInventoryForPlayer(playerName);
                                            return 1;
                                        }));
    }

    private void openInventoryForPlayer(String playerName) {
        if (playerName != null && !playerName.trim().isEmpty()) {
            MinecraftClient mc = MinecraftClient.getInstance();
            TrackedPlayerInventory target =
                    PlayerInventoryTracker.INSTANCE.findPlayer(playerName.trim());
            if (target == null
                    && mc.player != null
                    && mc.player.getName().getString().equalsIgnoreCase(playerName.trim())) {
                target = PlayerInventoryTracker.INSTANCE.getOrCreate(mc.player);
                target.syncFromLocalPlayer(mc.player);
            }

            if (target == null && mc.world != null) {
                for (PlayerEntity p : mc.world.getPlayers()) {
                    if (p.getName().getString().equalsIgnoreCase(playerName.trim())) {
                        target = PlayerInventoryTracker.INSTANCE.getOrCreate(p);
                        target.updateFromWorldPlayer(p);
                        break;
                    }
                }
            }

            if (target == null) {
                ChatUtil.a("Игрок \"" + playerName + "\" не найден среди отслеживаемых игроков.");
            } else {
                TrackedPlayerInventory finalTarget = target;
                mc.execute(
                        () -> {
                            PlayerChestInventoryScreen screen =
                                    PlayerChestInventoryScreen.create(finalTarget);
                            if (screen != null) {
                                mc.setScreen(screen);
                            }
                        });
            }
        } else {
            ChatUtil.a("Укажите ник игрока!");
        }
    }

    private SuggestionProvider<CommandSource> suggestPlayerNames() {
        return (context, builder) -> {
            PlayerInventoryTracker.INSTANCE.getAllTrackedNames().forEach(builder::suggest);
            return builder.buildFuture();
        };
    }
}
