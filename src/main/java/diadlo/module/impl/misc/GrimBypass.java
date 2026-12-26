package diadlo.module.impl.misc;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

import diadlo.mixin.IPlayerMoveC2SPacketAccessor;

import java.util.Random;

@Environment(EnvType.CLIENT)
public final class GrimBypass {
    public static volatile boolean ACTIVE = false;
    private static final Random random = new Random();
    private static boolean shouldSpoof = false;
    private static int spoofTicks = 0;
    private static double lastGroundY = Double.MIN_VALUE;
    private static int lastGroundTick = -1;

    private GrimBypass() {}

    public static void handleMovement(PlayerMoveC2SPacket packet) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null) {
            if (!mc.player.isGliding()
                    && !mc.player.getAbilities().flying
                    && !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                IPlayerMoveC2SPacketAccessor acc;
                try {
                    acc = (IPlayerMoveC2SPacketAccessor) packet;
                } catch (Throwable var4) {
                    return;
                }

                if (mc.player.isOnGround()) {
                    handleGroundSpoofing(acc);
                }

                handleCriticals(mc.player, acc);
                handleVelocity(mc.player, acc);
                handleNoFall(mc.player, acc);
            } else {
                reset();
            }
        }
    }

    private static void handleGroundSpoofing(IPlayerMoveC2SPacketAccessor acc) {
        if (random.nextInt(100) < 15) {
            shouldSpoof = true;
            spoofTicks = random.nextInt(3) + 1;
        }

        if (shouldSpoof && spoofTicks > 0) {
            acc.setOnGround(true);
            spoofTicks--;
            if (spoofTicks <= 0) {
                shouldSpoof = false;
            }
        }
    }

    private static void handleCriticals(PlayerEntity player, IPlayerMoveC2SPacketAccessor acc) {
        boolean criticalState =
                !player.isOnGround() && player.fallDistance > 0.0 && player.getVelocity().y < 0.0;
        boolean attackReady = true;

        try {
            attackReady = ((ClientPlayerEntity) player).getAttackCooldownProgress(0.0F) >= 1.0F;
        } catch (Throwable var5) {
        }

        if (criticalState && attackReady) {
            if (acc.getOnGround()) {
                acc.setOnGround(false);
                acc.setY(acc.getY() + 0.0625);
                lastGroundY = acc.getY();
                lastGroundTick = player.age;
            } else if (player.age - lastGroundTick == 1) {
                acc.setOnGround(true);
                acc.setY(lastGroundY);
            }
        }
    }

    private static void handleVelocity(PlayerEntity player, IPlayerMoveC2SPacketAccessor acc) {}

    private static void handleNoFall(PlayerEntity player, IPlayerMoveC2SPacketAccessor acc) {
        if (!(player.fallDistance <= 2.5) && !acc.getOnGround()) {
            player.fallDistance *= 0.9F;
            if (random.nextInt(100) < 30) {
                acc.setOnGround(true);
            }
        }
    }

    public static void reset() {
        shouldSpoof = false;
        spoofTicks = 0;
        lastGroundY = Double.MIN_VALUE;
        lastGroundTick = -1;
    }
}
