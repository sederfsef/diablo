package diadlo.module.impl.combat.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import diadlo.module.impl.combat.auraComponent.UBoxPoints;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.Rotation;
import diadlo.module.impl.combat.auraComponent.rotationComponent.impl.URotations;
import diadlo.utils.other.IMinecraft;
import diadlo.utils.other.Mathf;

@Environment(EnvType.CLIENT)
public class UFastRotations {
    private static float basePitch = 0.0F;

    public static void rotation(LivingEntity target, boolean attack) {
        Vec3d point =
                UBoxPoints.getBestVector3dOnEntityBox(target)
                        .subtract(IMinecraft.mc.player.getEyePos());
        float yaw = (float) Math.toDegrees(Math.atan2(-point.x, point.z));
        basePitch =
                (float)
                        MathHelper.clamp(
                                -Math.toDegrees(Math.atan2(point.y, Math.hypot(point.x, point.z))),
                                -90.0,
                                90.0);
        float randomXY =
                Mathf.random(-3.0F, 3.0F)
                        + (float) (3.0 * Math.cos(System.currentTimeMillis() / 40.0));
        float randomX =
                Mathf.random(-1.0F, 1.0F)
                        + (float) (6.0 * Math.sin(System.currentTimeMillis() / 240.0));
        Rotation newRotation = new Rotation(yaw + randomXY, basePitch + randomX);
        URotations.update(
                newRotation,
                Mathf.randomValue(330.0F, 360.0F),
                Mathf.randomValue(330.0F, 360.0F),
                30.0F,
                30.0F,
                0,
                15,
                false);
    }

    public static void state() {
        basePitch = IMinecraft.mc.player.getPitch();
    }
}
