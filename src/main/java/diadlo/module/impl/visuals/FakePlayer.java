package diadlo.module.impl.visuals;

import com.mojang.authlib.GameProfile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;

import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;

import java.util.UUID;

@IModule(
        name = "FakePlayer",
        description = "Спавнит локального фейкового игрока",
        category = Category.PLAYER,
        bind = -1)
@Environment(EnvType.CLIENT)
public class FakePlayer extends Module {
    private static final int FAKE_PLAYER_ID = -21000;
    private OtherClientPlayerEntity fakePlayer;
    private Vec3d spawnPosition;
    private float spawnYaw;
    private float spawnPitch;
    private float spawnHeadYaw;
    private float spawnBodyYaw;

    @Override
    public void onEnable() {
        super.onEnable();
        this.spawnFakePlayer();
    }

    @Override
    public void onDisable() {
        this.removeFakePlayer();
        super.onDisable();
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (this.enable && mc.player != null && mc.world != null) {
            if (this.fakePlayer != null
                    && !this.fakePlayer.isRemoved()
                    && this.fakePlayer.getEntityWorld() == mc.world) {
                this.holdFakePlayerStill();
            } else {
                this.spawnFakePlayer();
            }
        }
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (this.enable
                && event.isSend()
                && mc.world != null
                && this.fakePlayer != null
                && !this.fakePlayer.isRemoved()
                && event.getPacket() instanceof PlayerInteractEntityC2SPacket) {
            Entity entity =
                    mc.crosshairTarget instanceof EntityHitResult hitResult
                            ? hitResult.getEntity()
                            : null;
            if (entity == this.fakePlayer) {
                event.cancel();
            }
        }
    }

    private void spawnFakePlayer() {
        if (mc.player != null && mc.world != null) {
            this.removeFakePlayer();
            this.captureSpawnState();
            GameProfile profile = new GameProfile(UUID.randomUUID(), "FakePlayer");
            this.fakePlayer = new OtherClientPlayerEntity(mc.world, profile);
            this.fakePlayer.setId(-21000);
            this.fakePlayer.copyPositionAndRotation(mc.player);
            this.fakePlayer.setPosition(
                    this.spawnPosition.x, this.spawnPosition.y, this.spawnPosition.z);
            this.fakePlayer.lastX = this.spawnPosition.x;
            this.fakePlayer.lastY = this.spawnPosition.y;
            this.fakePlayer.lastZ = this.spawnPosition.z;
            this.fakePlayer.setYaw(this.spawnYaw);
            this.fakePlayer.setPitch(this.spawnPitch);
            this.fakePlayer.setHeadYaw(this.spawnHeadYaw);
            this.fakePlayer.setBodyYaw(this.spawnBodyYaw);
            this.fakePlayer.setHealth(mc.player.getHealth());
            this.fakePlayer.setAbsorptionAmount(mc.player.getAbsorptionAmount());
            this.fakePlayer.setOnGround(mc.player.isOnGround());
            this.fakePlayer.setPose(mc.player.getPose());

            for (EquipmentSlot slot : EquipmentSlot.values()) {
                this.fakePlayer.equipStack(slot, mc.player.getEquippedStack(slot).copy());
            }

            mc.world.addEntity(this.fakePlayer);
            this.holdFakePlayerStill();
        }
    }

    private void captureSpawnState() {
        this.spawnPosition = mc.player.getEntityPos();
        this.spawnYaw = mc.player.getYaw();
        this.spawnPitch = mc.player.getPitch();
        this.spawnHeadYaw = mc.player.getHeadYaw();
        this.spawnBodyYaw = mc.player.bodyYaw;
    }

    private void holdFakePlayerStill() {
        if (this.fakePlayer != null && this.spawnPosition != null) {
            this.fakePlayer.setVelocity(Vec3d.ZERO);
            this.fakePlayer.setPosition(
                    this.spawnPosition.x, this.spawnPosition.y, this.spawnPosition.z);
            this.fakePlayer.lastX = this.spawnPosition.x;
            this.fakePlayer.lastY = this.spawnPosition.y;
            this.fakePlayer.lastZ = this.spawnPosition.z;
            this.fakePlayer.setYaw(this.spawnYaw);
            this.fakePlayer.setPitch(this.spawnPitch);
            this.fakePlayer.setHeadYaw(this.spawnHeadYaw);
            this.fakePlayer.setBodyYaw(this.spawnBodyYaw);
        }
    }

    private void removeFakePlayer() {
        if (this.fakePlayer != null) {
            if (mc.world != null && !this.fakePlayer.isRemoved()) {
                mc.world.removeEntity(this.fakePlayer.getId(), RemovalReason.DISCARDED);
            }

            this.fakePlayer.discard();
            this.fakePlayer = null;
        }
    }
}
