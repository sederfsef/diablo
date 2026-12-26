package diadlo.engine.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.block.Blocks;
import net.minecraft.command.CommandSource;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import diadlo.engine.util.ChatUtil;
import diadlo.engine.util.Rotation;

@Command(a = "hclip")
public class HClipCommand extends BaseCommand {
    @Override
    public void a(LiteralArgumentBuilder<CommandSource> builder) {
        ((LiteralArgumentBuilder)
                        ((LiteralArgumentBuilder)
                                        ((LiteralArgumentBuilder)
                                                        builder.then(
                                                                this.a("forward")
                                                                        .executes(
                                                                                context -> {
                                                                                    Vec3d dir =
                                                                                            c().normalize();
                                                                                    float distance =
                                                                                            this.a(
                                                                                                    dir);
                                                                                    if (distance
                                                                                            != 0.0F) {
                                                                                        this.a(
                                                                                                dir,
                                                                                                distance);
                                                                                        ChatUtil.a(
                                                                                                "Вы были"
                                                                                                    + " успешно"
                                                                                                    + " перемещены"
                                                                                                    + " вперёд"
                                                                                                    + " по горизонтали"
                                                                                                    + " взгляда");
                                                                                        return 1;
                                                                                    } else {
                                                                                        return 1;
                                                                                    }
                                                                                })))
                                                .then(
                                                        this.a("back")
                                                                .executes(
                                                                        context2 -> {
                                                                            Vec3d dir =
                                                                                    c().normalize()
                                                                                            .negate();
                                                                            float distance =
                                                                                    this.a(dir);
                                                                            if (distance != 0.0F) {
                                                                                this.a(
                                                                                        dir,
                                                                                        distance);
                                                                                ChatUtil.a(
                                                                                        "Вы были"
                                                                                            + " успешно"
                                                                                            + " перемещены"
                                                                                            + " назад"
                                                                                            + " по горизонтали"
                                                                                            + " взгляда");
                                                                                return 1;
                                                                            } else {
                                                                                return 1;
                                                                            }
                                                                        })))
                                .then(
                                        this.f("число")
                                                .executes(
                                                        context3 -> {
                                                            float distance =
                                                                    this.c(context3, "число");
                                                            Vec3d forward = c().normalize();
                                                            this.a(forward, distance);
                                                            ChatUtil.a(
                                                                    "Вы успешно сдвинулись на "
                                                                            + distance
                                                                            + " блоков по"
                                                                            + " горизонтали"
                                                                            + " взгляда");
                                                            return 1;
                                                        })))
                .executes(
                        context4 -> {
                            ChatUtil.a("Использование: .hclip <число|forward|back>");
                            return 1;
                        });
    }

    private static Vec3d c() {
        return Vec3d.fromPolar(0.0F, Rotation.a().c());
    }

    private void a(Vec3d horizontalDirection, float distance) {
        Vec3d delta = horizontalDirection.multiply(distance);
        double x = aM_.player.getX() + delta.x;
        double y = aM_.player.getY();
        double z = aM_.player.getZ() + delta.z;
        aM_.player.networkHandler.sendPacket(
                new PositionAndOnGround(
                        x, y, z, aM_.player.isOnGround(), aM_.player.horizontalCollision));
        aM_.player.setPosition(x, y, z);
    }

    private float a(Vec3d direction) {
        Vec3d unit = direction.normalize();
        Vec3d origin = new Vec3d(aM_.player.getX(), aM_.player.getY(), aM_.player.getZ());

        for (int blocks = 1; blocks <= 255; blocks++) {
            BlockPos here = BlockPos.ofFloored(origin.add(unit.multiply(blocks)));
            BlockPos ahead = BlockPos.ofFloored(origin.add(unit.multiply(blocks + 1)));
            if (aM_.world.getBlockState(here).isAir() && aM_.world.getBlockState(ahead).isAir()) {
                return blocks + 1;
            }

            if (aM_.world.getBlockState(here).isOf(Blocks.BEDROCK)) {
                ChatUtil.a(Formatting.GRAY + "Телепортация в данное место невозможно");
                return 0.0F;
            }
        }

        return 0.0F;
    }
}
