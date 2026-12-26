package diadlo.module.impl.combat;

import com.mojang.authlib.GameProfile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import diadlo.event.EventInit;
import diadlo.event.impl.EventChangeWorld;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.event.render.CameraClipEvent;
import diadlo.event.render.EventScreen;
import diadlo.managers.GhostBoxManager;
import diadlo.mixin.PlayerListEntryAccessor;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.utils.math.ChatUtils;
import diadlo.utils.player.MoveUtil;
import diadlo.utils.render.font.Fonts;

import java.util.UUID;

@IModule(
        name = "GodMode",
        description = "Бессмертие через пакетный кансел на 7 секунд",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class GodMode extends Module {
    private static final float SPEED = 1.5F;
    private static final long WAIT_MS = 7000L;
    private static GodMode instance;
    private OtherClientPlayerEntity fakePlayer;
    private Vec3d origin;
    private GameMode prevGameMode;
    private long enableTime;
    private int lastSeconds = -1;
    private boolean keepGhost;

    public GodMode() {
        instance = this;
    }

    public static boolean isActive() {
        return instance != null && instance.enable;
    }

    @Override
    public void onEnable() {
        this.onEnableTwoForNative();
    }

    public void onEnableTwoForNative() {
        GhostBoxManager.clear();
        if (mc.player != null && mc.world != null && !mc.player.hasVehicle()) {
            this.origin = mc.player.getEntityPos();
            this.prevGameMode =
                    mc.interactionManager != null
                            ? mc.interactionManager.getCurrentGameMode()
                            : GameMode.SURVIVAL;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry entry =
                        mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null) {
                    ((PlayerListEntryAccessor) entry).voltaris$setGameMode(GameMode.SPECTATOR);
                }
            }

            this.fakePlayer =
                    new OtherClientPlayerEntity(
                            mc.world,
                            new GameProfile(UUID.randomUUID(), mc.player.getGameProfile().name()));
            this.fakePlayer.getInventory().clone(mc.player.getInventory());

            for (EquipmentSlot slot : EquipmentSlot.values()) {
                this.fakePlayer.equipStack(slot, mc.player.getEquippedStack(slot).copy());
            }

            this.fakePlayer.setHealth(mc.player.getHealth());
            this.fakePlayer.setAbsorptionAmount(mc.player.getAbsorptionAmount());
            this.fakePlayer.refreshPositionAndAngles(
                    this.origin.x,
                    mc.player.getY(),
                    this.origin.z,
                    mc.player.getYaw(),
                    mc.player.getPitch());
            this.fakePlayer.setHeadYaw(mc.player.getHeadYaw());
            mc.world.addEntity(this.fakePlayer);
            if (mc.interactionManager != null) {
                mc.interactionManager.setGameMode(GameMode.ADVENTURE);
            }

            mc.player.setSneaking(true);
            super.onEnable();
            this.enableTime = System.currentTimeMillis();
            this.lastSeconds = 7;
            ChatUtils.addChatMessage("§7Как пользоваться §bGodMode§7:");
            ChatUtils.addChatMessage("§7 1. §fЖди §b7 секунд§f — идёт отсчёт.");
            ChatUtils.addChatMessage("§7 2. §fЗайди за стенку своей модельки.");
            ChatUtils.addChatMessage("§7 3. §fХочешь ливнуть — съешь §dхорус§7.");
            ChatUtils.addChatMessage("§7Отсчёт: §b7 §7сек");
        } else {
            this.enable = false;
        }
    }

    @Override
    public void onDisable() {
        this.onDisableTwoForNative();
    }

    public void onDisableTwoForNative() {
        if (mc.player != null) {
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry entry =
                        mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (entry != null && this.prevGameMode != null) {
                    ((PlayerListEntryAccessor) entry).voltaris$setGameMode(this.prevGameMode);
                }
            }

            if (this.prevGameMode != null && mc.interactionManager != null) {
                mc.interactionManager.setGameMode(this.prevGameMode);
            }

            mc.player.setVelocity(Vec3d.ZERO);
            if (this.origin != null) {
                mc.player.setPosition(this.origin.x, this.origin.y, this.origin.z);
            }

            mc.player.setSneaking(false);
        }

        if (this.fakePlayer != null) {
            if (this.keepGhost) {
                GhostBoxManager.add(this.fakePlayer.getBoundingBox());
            }

            if (mc.world != null) {
                mc.world.removeEntity(this.fakePlayer.getId(), RemovalReason.DISCARDED);
            }

            this.fakePlayer.discard();
            this.fakePlayer = null;
        }

        this.enableTime = 0L;
        this.lastSeconds = -1;
        super.onDisable();
    }

    private void stopGodMode(boolean keepGhost) {
        this.keepGhost = keepGhost;
        if (this.enable) {
            this.toggle();
        } else {
            this.onDisable();
        }

        this.keepGhost = false;
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player == null) {
            this.stopGodMode(false);
        } else if (!mc.player.isAlive()) {
            this.stopGodMode(false);
        } else {
            long elapsed = System.currentTimeMillis() - this.enableTime;
            int left = (int) Math.ceil((7000L - elapsed) / 1000.0);
            if (left < this.lastSeconds) {
                this.lastSeconds = left;
                if (left > 0) {
                    ChatUtils.addChatMessage("§7Отсчёт: §b" + left + " §7сек");
                }
            }

            if (elapsed >= 7000L) {
                ChatUtils.addChatMessage("§a7 секунд прошли §7— §bGodMode §7выключен.");
                this.stopGodMode(true);
            } else {
                if (mc.options.sneakKey.isPressed()) {
                    mc.player.setVelocity(
                            mc.player.getVelocity().x, -1.125, mc.player.getVelocity().z);
                } else if (mc.options.jumpKey.isPressed()) {
                    mc.player.setVelocity(
                            mc.player.getVelocity().x, 1.125, mc.player.getVelocity().z);
                } else {
                    mc.player.setVelocity(
                            mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
                }

                MoveUtil.setSpeed(1.5F);
            }
        }
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (mc.player != null && mc.world != null) {
            if (!event.isReceive()
                    || !(event.getPacket() instanceof PlayerRespawnS2CPacket)
                            && !(event.getPacket() instanceof GameJoinS2CPacket)) {
                if (event.isSend()
                        && (event.getPacket() instanceof PlayerMoveC2SPacket
                                || event.getPacket() instanceof UpdatePlayerAbilitiesC2SPacket
                                || event.getPacket() instanceof PlayerInputC2SPacket)) {
                    event.cancel();
                }

                if (event.isReceive() && event.getPacket() instanceof PlayerPositionLookS2CPacket) {
                    event.cancel();
                }
            } else {
                this.stopGodMode(false);
            }
        } else {
            this.stopGodMode(false);
        }
    }

    @EventInit
    public void onCameraClip(CameraClipEvent event) {
        event.cancel();
    }

    @EventInit
    public void onWorldLoad(EventChangeWorld event) {
        this.stopGodMode(false);
    }

    @EventInit
    public void onDisplay(EventScreen event) {
        if (mc.player != null && this.origin != null && mc.getWindow() != null) {
            long elapsed = System.currentTimeMillis() - this.enableTime;
            int left = Math.max(0, (int) Math.ceil((7000L - elapsed) / 1000.0));
            String text = "Ждите " + left + " секунд";
            float centerX = mc.getWindow().getScaledWidth() / 2.0F;
            float centerY = mc.getWindow().getScaledHeight() / 2.0F - 30.0F;
            Fonts.sf_bold[15].drawCenteredString(
                    event.drawContext().getMatrices(), text, centerX, centerY, -1);
        }
    }
}
