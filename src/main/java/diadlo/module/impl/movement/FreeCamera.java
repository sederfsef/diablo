package diadlo.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.Diadlo;
import diadlo.event.EventInit;
import diadlo.event.impl.EventUpdate;
import diadlo.event.impl.EventPacket;
import diadlo.event.impl.EventChangeWorld;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.SliderSetting;

@IModule(
        name = "FreeCam",
        description = "Позволяет вам осмотреть закрытые помещения",
        category = Category.MOVEMENT,
        bind = -1)
@Environment(EnvType.CLIENT)
public class FreeCamera extends Module {
    private final SliderSetting speed = new SliderSetting("Скорость", 1.0, 0.1, 5.0, 0.05);
    private final SliderSetting verticalSpeed = new SliderSetting("Y Скорость", 1.0, 0.1, 5.0, 0.1);
    private final double ACCEL = 0.35;
    private final double BRAKE = 0.75;
    private double smoothForward;
    private double smoothSideways;
    private double smoothVertical;
    private Vec3d savedPos;
    private float savedYaw;
    private float savedPitch;
    private Vec3d cameraPos;
    private float cameraYaw;
    private float cameraPitch;
    private boolean prevNoClip;

    public FreeCamera() {
        this.addSettings(this.speed, this.verticalSpeed);
    }

    @EventInit
    public void packet(EventPacket event) {
        if (event.isSend() && event.getPacket() instanceof PlayerMoveC2SPacket) event.cancel();
        if (event.isReceive() && (event.getPacket() instanceof PlayerRespawnS2CPacket || event.getPacket() instanceof GameJoinS2CPacket)) mc.execute(() -> { savedPos = null; setState(false); });
    }

    @EventInit
    public void changeWorld(EventChangeWorld event) {
        savedPos = null;
        setState(false);
    }

    @EventInit
    public void onUpdate(EventUpdate e) {
        if (mc.player != null) {
            FreecamState.prevPos = this.cameraPos;
            FreecamState.prevYaw = this.cameraYaw;
            FreecamState.prevPitch = this.cameraPitch;
            float deltaYaw = MathHelper.wrapDegrees(mc.player.getYaw() - this.savedYaw);
            float deltaPitch = mc.player.getPitch() - this.savedPitch;
            this.cameraYaw += deltaYaw;
            this.cameraPitch = MathHelper.clamp(this.cameraPitch + deltaPitch, -90.0F, 90.0F);
            mc.player.setYaw(this.savedYaw);
            mc.player.setPitch(this.savedPitch);
            mc.player.setPosition(this.savedPos.x, this.savedPos.y, this.savedPos.z);
            mc.player.setVelocity(Vec3d.ZERO);
            mc.player.noClip = true;
            mc.player.fallDistance = 0.0;
            double s = this.speed.get();
            float yawRad = (float) Math.toRadians(this.cameraYaw);
            int forward = 0;
            int sideways = 0;
            if (mc.options.forwardKey.isPressed()) {
                forward++;
            }

            if (mc.options.backKey.isPressed()) {
                forward--;
            }

            if (mc.options.leftKey.isPressed()) {
                sideways++;
            }

            if (mc.options.rightKey.isPressed()) {
                sideways--;
            }

            double targetVertical = 0.0;
            if (mc.options.jumpKey.isPressed()) {
                targetVertical = 1.0;
            }

            if (mc.options.sneakKey.isPressed()) {
                targetVertical = -1.0;
            }

            this.smoothForward = this.smoothAxis(this.smoothForward, forward);
            this.smoothSideways = this.smoothAxis(this.smoothSideways, sideways);
            this.smoothVertical = this.smoothAxis(this.smoothVertical, targetVertical);
            if (Math.abs(this.smoothForward) < 0.001) {
                this.smoothForward = 0.0;
            }

            if (Math.abs(this.smoothSideways) < 0.001) {
                this.smoothSideways = 0.0;
            }

            if (Math.abs(this.smoothVertical) < 0.001) {
                this.smoothVertical = 0.0;
            }

            double mx =
                    (this.smoothSideways * Math.cos(yawRad) - this.smoothForward * Math.sin(yawRad))
                            * s;
            double mz =
                    (this.smoothForward * Math.cos(yawRad) + this.smoothSideways * Math.sin(yawRad))
                            * s;
            double my = this.smoothVertical * this.verticalSpeed.get();
            this.cameraPos = this.cameraPos.add(mx, my, mz);
            FreecamState.pos = this.cameraPos;
            FreecamState.yaw = this.cameraYaw;
            FreecamState.pitch = this.cameraPitch;
        }
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            this.savedPos = mc.player.getEntityPos();
            this.savedYaw = mc.player.getYaw();
            this.savedPitch = mc.player.getPitch();
            this.cameraPos = this.savedPos;
            this.cameraYaw = this.savedYaw;
            this.cameraPitch = this.savedPitch;
            this.prevNoClip = mc.player.noClip;
            FreecamState.prevPos = this.cameraPos;
            FreecamState.pos = this.cameraPos;
            FreecamState.prevYaw = this.cameraYaw;
            FreecamState.yaw = this.cameraYaw;
            FreecamState.prevPitch = this.cameraPitch;
            FreecamState.pitch = this.cameraPitch;
            super.onEnable();
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null && this.savedPos != null) {
            mc.player.noClip = this.prevNoClip;
            mc.player.setPosition(this.savedPos.x, this.savedPos.y, this.savedPos.z);
            mc.player.setYaw(this.savedYaw);
            mc.player.setPitch(this.savedPitch);
            mc.player.setVelocity(Vec3d.ZERO);
        }

        FreecamState.pos = null;
        super.onDisable();
    }

    private double smoothAxis(double current, double target) {
        if (target == 0.0) {
            return current + (target - current) * 0.75;
        } else if (Math.abs(current) < 0.001) {
            return current + (target - current) * 0.35;
        } else {
            return target * current > 0.0
                    ? current + (target - current) * 0.35
                    : current + (target - current) * 0.75;
        }
    }

    public static FreeCamera getInstance() {
        return (FreeCamera) Diadlo.get.manager.getModule(FreeCamera.class);
    }
}
