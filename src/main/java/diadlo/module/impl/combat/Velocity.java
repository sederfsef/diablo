package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;

import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventUpdate;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.ModeSetting;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "Velocity",
        description = "Уменьшает или отменяет отдачу при ударах и взрывах",
        category = Category.COMBAT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class Velocity extends Module {
    public final ModeSetting mode =
            new ModeSetting("Режим", "Пакетный", "Пакетный", "Компенсация", "Grim", "Кастомный");
    public final SliderSetting velocityX =
            new SliderSetting("По горизонтали", 0.0, 0.0, 100.0, 1.0)
                    .hidden(() -> !this.mode.is("Кастомный"));
    public final SliderSetting velocityY =
            new SliderSetting("По вертикали", 0.0, 0.0, 100.0, 1.0)
                    .hidden(() -> !this.mode.is("Кастомный"));
    public final SliderSetting velocityZ =
            new SliderSetting("По глубине", 0.0, 0.0, 100.0, 1.0)
                    .hidden(() -> !this.mode.is("Кастомный"));
    public final SliderSetting grimHits =
            new SliderSetting("Ударов до отмены", 3.0, 1.0, 10.0, 1.0)
                    .hidden(() -> !this.mode.is("Grim"));
    private Vec3d lastVelocity = Vec3d.ZERO;
    private int compensationTicks = 0;
    private int grimHitCount = 0;

    public Velocity() {
        this.addSettings(this.mode, this.velocityX, this.velocityY, this.velocityZ, this.grimHits);
    }

    @EventInit
    public void onPacket(EventPacket event) {
        if (mc.player != null && !mc.player.isDead() && !event.isSend()) {
            Packet<?> packet = event.getPacket();
            if (this.mode.is("Grim")) {
                if (packet instanceof EntityVelocityUpdateS2CPacket vel
                        && vel.getEntityId() == mc.player.getId()) {
                    this.grimHitCount++;
                    int required = Math.max(1, this.grimHits.get().intValue());
                    if (this.grimHitCount > required) {
                        event.cancel();
                        this.grimHitCount = 0;
                    }
                }
            } else {
                if (packet instanceof EntityVelocityUpdateS2CPacket velx
                        && velx.getEntityId() == mc.player.getId()) {
                    if (this.mode.is("Пакетный")) {
                        event.cancel();
                    } else if (this.mode.is("Кастомный")) {
                        event.cancel();
                        Vec3d velVec = velx.getVelocity();
                        double xFactor = this.velocityX.get() / 100.0;
                        double yFactor = this.velocityY.get() / 100.0;
                        double zFactor = this.velocityZ.get() / 100.0;
                        Vec3d current = mc.player.getVelocity();
                        mc.player.setVelocity(
                                current.x + velVec.x * xFactor,
                                current.y + velVec.y * yFactor,
                                current.z + velVec.z * zFactor);
                    } else if (this.mode.is("Компенсация")) {
                        this.lastVelocity = velx.getVelocity();
                        this.compensationTicks = 4 + mc.player.getRandom().nextInt(4);
                    }
                }

                if (packet instanceof ExplosionS2CPacket && this.mode.is("Пакетный")) {
                    event.cancel();
                }
            }
        }
    }

    @EventInit
    public void onUpdate(EventUpdate event) {
        if (mc.player == null || mc.player.isDead()) {
            this.reset();
        } else if (this.mode.is("Компенсация") && this.compensationTicks > 0) {
            Vec3d current = mc.player.getVelocity();
            double progress = this.compensationTicks / 6.0;
            double factor =
                    0.3 + (1.0 - progress) * 0.35 + mc.player.getRandom().nextDouble() * 0.05;
            Vec3d compensation =
                    new Vec3d(-this.lastVelocity.x * factor, 0.0, -this.lastVelocity.z * factor);
            mc.player.setVelocity(current.add(compensation));
            this.compensationTicks--;
        }
    }

    private void reset() {
        this.lastVelocity = Vec3d.ZERO;
        this.compensationTicks = 0;
        this.grimHitCount = 0;
    }

    @Override
    public void onDisable() {
        this.reset();
        super.onDisable();
    }
}
