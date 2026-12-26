package diadlo.utils.commands.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import diadlo.module.impl.combat.AttackAura;
import diadlo.ui.inventory.PlayerChestInventoryScreen;
import diadlo.utils.commands.Command;
import diadlo.utils.commands.CommandContext;
import diadlo.utils.commands.CommandException;
import diadlo.utils.misc.ChatUtil;
import diadlo.utils.player.PlayerInventoryTracker;
import diadlo.utils.player.TrackedPlayerInventory;

import java.util.List;

@Environment(EnvType.CLIENT)
public class InventoryCommand implements Command {
    private static final InventoryCommand INSTANCE = new InventoryCommand();

    public static InventoryCommand getInstance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return "inventory";
    }

    @Override
    public List<String> aliases() {
        return List.of("inventory", "inv");
    }

    @Override
    public String usage() {
        return ".inv [ник игрока]";
    }

    @Override
    public String description() {
        return "Просмотр инвентаря игрока";
    }

    @Override
    public void execute(CommandContext ctx, String input) throws CommandException {
        MinecraftClient mc = MinecraftClient.getInstance();
        String playerName = null;
        if (input != null && !input.isBlank()) {
            playerName = input.trim().split("\\s+")[0];
        }

        if (playerName == null || playerName.isEmpty()) {
            if (mc.targetedEntity instanceof PlayerEntity player) {
                playerName = player.getName().getString();
            } else if (AttackAura.target instanceof PlayerEntity target) {
                playerName = target.getName().getString();
            } else if (mc.player != null) {
                playerName = mc.player.getName().getString();
            }
        }

        if (playerName != null && !playerName.isEmpty()) {
            this.openInventoryForPlayer(mc, playerName);
        } else {
            throw new CommandException("Использование: " + this.usage());
        }
    }

    private void openInventoryForPlayer(MinecraftClient mc, String playerName) {
        TrackedPlayerInventory target = PlayerInventoryTracker.INSTANCE.findPlayer(playerName);
        if (target == null
                && mc.player != null
                && mc.player.getName().getString().equalsIgnoreCase(playerName)) {
            target = PlayerInventoryTracker.INSTANCE.getOrCreate(mc.player);
            target.syncFromLocalPlayer(mc.player);
        }

        if (target == null && mc.world != null) {
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p.getName().getString().equalsIgnoreCase(playerName)) {
                    target = PlayerInventoryTracker.INSTANCE.getOrCreate(p);
                    target.updateFromWorldPlayer(p);
                    break;
                }
            }
        }

        if (target == null && mc.getNetworkHandler() != null) {
            for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
                if (entry.getProfile().name().equalsIgnoreCase(playerName)) {
                    target =
                            PlayerInventoryTracker.INSTANCE.getOrCreate(
                                    entry.getProfile().name(), entry.getProfile().id());
                    break;
                }
            }
        }

        if (target == null) {
            target = PlayerInventoryTracker.INSTANCE.getOrCreate(playerName, null);
        }

        TrackedPlayerInventory finalTarget = target;
        new Thread(
                        () -> {
                            try {
                                Thread.sleep(50L);
                            } catch (InterruptedException var3x) {
                            }

                            mc.execute(
                                    () -> {
                                        if (mc.player != null) {
                                            try {
                                                mc.setScreen(
                                                        PlayerChestInventoryScreen.create(
                                                                finalTarget));
                                            } catch (Exception var3xx) {
                                                ChatUtil.addText(
                                                        Text.literal(
                                                                        "Ошибка открытия инвентаря:"
                                                                            + " "
                                                                                + var3xx
                                                                                        .getMessage())
                                                                .setStyle(
                                                                        Style.EMPTY.withFormatting(
                                                                                Formatting.RED)));
                                            }
                                        }
                                    });
                        },
                        "Diadlo-OpenChestScreen")
                .start();
    }
}
