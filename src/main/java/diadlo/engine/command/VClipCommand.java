package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.block.Blocks;
import net.minecraft.command.CommandSource;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import diadlo.engine.util.ChatUtil;

@Command(a = "vclip")
public class VClipCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        ((LiteralArgumentBuilder)
                                        ((LiteralArgumentBuilder)
                                                        builder.then(
                                                                this.a("up")
                                                                        .executes(
                                                                                context -> {
                                                                                    float offset =
                                                                                            this.a(
                                                                                                    true);
                                                                                    if (offset
                                                                                            != 0.0F) {
                                                                                        this.a(
                                                                                                offset);
                                                                                        ChatUtil.a(
                                                                                                "Вы были"
                                                                                                    + " успешно"
                                                                                                    + " подняты"
                                                                                                    + " по Y");
                                                                                        return 1;
                                                                                    } else {
                                                                                        return 1;
                                                                                    }
                                                                                })))
                                                .then(
                                                        this.a("down")
                                                                .executes(
                                                                        context2 -> {
                                                                            float offset =
                                                                                    this.a(false);
                                                                            if (offset != 0.0F) {
                                                                                this.a(offset);
                                                                                ChatUtil.a(
                                                                                        "Вы были"
                                                                                            + " успешно"
                                                                                            + " опущены"
                                                                                            + " по Y");
                                                                                return 1;
                                                                            } else {
                                                                                return 1;
                                                                            }
                                                                        })))
                                .then(
                                        this.f("число")
                                                .executes(
                                                        context3 -> {
                                                            float offset =
                                                                    this.c(context3, "число");
                                                            this.a(offset);
                                                            ChatUtil.a(
                                                                    "Вы были успешно перемещены на "
                                                                            + offset
                                                                            + " по Y");
                                                            return 1;
                                                        })))
                .executes(
                        context4 -> {
                            ChatUtil.a("Использование: .vclip <число|up|down>");
                            return 1;
                        });
    }

    private void a(float yOffset) {
        double x = aM_.player.getX();
        double y = aM_.player.getY() + yOffset;
        double z = aM_.player.getZ();
        aM_.player.networkHandler.sendPacket(
                new PositionAndOnGround(
                        x, y, z, aM_.player.isOnGround(), aM_.player.horizontalCollision));
        aM_.player.setPosition(x, y, z);
    }

    private float a(boolean up) {
        BlockPos playerPos = aM_.player.getBlockPos();
        int startY = up ? 25 : -1;
        int endY = up ? 255 : -255;
        int step = up ? 1 : -1;

        for (int i = startY; i != endY; i += step) {
            BlockPos targetPos = playerPos.add(0, i, 0);
            BlockPos nextPos = playerPos.add(0, i + step, 0);
            if (aM_.world.getBlockState(targetPos).isAir()
                    && aM_.world.getBlockState(nextPos).isAir()) {
                return i + (up ? 1.0F : -1.0F);
            }

            if (!up && aM_.world.getBlockState(targetPos).isOf(Blocks.BEDROCK)) {
                ChatUtil.a(Formatting.GRAY + "Телепортация в данное место невозможно");
                return 0.0F;
            }
        }

        return 0.0F;
    }
}
