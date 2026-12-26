package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.world.RaycastContext;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

import java.util.Random;
import diadlo.module.impl.combat.nightix.rotation.FunTime2RotationSampler.Turn;
import diadlo.module.impl.combat.nightix.rotation.FunTime2RotationSampler.View;
import diadlo.module.impl.combat.nightix.recovery.ClassInitialization;

public final class FunTime2AuraRotation {
    private final FunTime2RotationSampler sampler;
    private Object player;
    private Object target;
    private int lastTick;

    FunTime2AuraRotation() {
        ClassInitialization.ensureInitialized(FunTime2RotationSampler.class);
        ClassInitialization.ensureInitialized(Random.class);
        Random random = new Random();

        this.sampler = new FunTime2RotationSampler(random);

        this.lastTick = -1;
    }

    void reset() {
        resetBody(this);
    }

    void apply(
            AuraRotationController controller,
            ClientPlayerEntity player,
            Vec3d eyePosition,
            LivingEntity target,
            boolean slowTracking,
            boolean constrainToView,
            boolean allowThroughWalls) {
        applyBody(
                this,
                controller,
                player,
                eyePosition,
                target,
                slowTracking,
                constrainToView,
                allowThroughWalls);
    }

    void onAttack() {
        onAttackBody(this);
    }

    public static void applyBody(
            Object instance,
            Object controller,
            Object var2,
            Object eyePosition,
            Object var4,
            boolean slowTracking,
            boolean constrainToView,
            boolean allowThroughWalls) {
        boolean var19;
        int lastTick;
        label27:
        {
            var19 = allowThroughWalls;
            AuraRotationController.clearSmoothVisualStateBody(controller);
            lastTick = ((ClientPlayerEntity) var2).age;

            if (((FunTime2AuraRotation) instance).player == var2) {
                if (((FunTime2AuraRotation) instance).target == var4) {
                    int lastTick2 = ((FunTime2AuraRotation) instance).lastTick;
                    if (lastTick >= lastTick2) {
                        int lastTick3 = ((FunTime2AuraRotation) instance).lastTick;

                        if ((lastTick - lastTick3) <= 2) {
                            break label27;
                        }
                    }
                }
            }

            resetBody(instance);

            FunTime2RotationSampler.resetBody(((FunTime2AuraRotation) instance).sampler);
            ((FunTime2AuraRotation) instance).player = var2;
            ((FunTime2AuraRotation) instance).target = var4;
        }

        int lastTick4 = ((FunTime2AuraRotation) instance).lastTick;
        if (lastTick != lastTick4) {
            ((FunTime2AuraRotation) instance).lastTick = lastTick;
            Box var34 = AuraRotationController.effectiveBox((LivingEntity) var4);
            Vec3d center = var34.getCenter();

            double x = center.x;
            double x2 = ((Vec3d) eyePosition).x;
            double var42 = x - x2;
            double z = center.z;
            double z2 = ((Vec3d) eyePosition).z;
            double var48 = z - z2;
            double var50 = Math.hypot(var42, var48);
            double var52 = Math.max(0.1, var50);
            double xsize = var34.getLengthX();
            double zsize = var34.getLengthZ();

            float var68 = (float) Math.toDegrees(Math.atan2((xsize + zsize) * 0.25, var52));
            double maxY = var34.maxY;
            double y = ((Vec3d) eyePosition).y;

            float var81 = (float) Math.toDegrees(-Math.atan2(maxY - y, var52));
            double minY = var34.minY;
            double y2 = ((Vec3d) eyePosition).y;

            float var94 = (float) Math.toDegrees(-Math.atan2(minY - y2, var52));
            double var95 = var81;

            double var102 = ((double) (var94 - var81)) * 0.522;

            double var106 = Math.toRadians(var95 + var102);
            ClassInitialization.ensureInitialized(Vec3d.class);
            double x3 = center.x;
            double y3 = ((Vec3d) eyePosition).y;

            double var114 = Math.tan(var106) * var52;
            double var116 = y3 - var114;
            double z3 = center.z;
            Vec3d vec3 = new Vec3d(x3, var116, z3);
            boolean var121 = false;
            if (!var19) {
                if (!hasLineOfSightBody(var2, eyePosition, vec3)) {
                    Vec3d var123 = AuraWallChecks.visiblePoint((ClientPlayerEntity) var2, var34);
                    if (var123 != null) {
                        vec3 = var123;
                        var121 = true;
                    }
                }
            }

            Vec3d var124 = vec3.subtract((Vec3d) eyePosition);
            ClassInitialization.ensureInitialized(View.class);

            float vectorYawResult = vectorYawBody(center.subtract((Vec3d) eyePosition));
            float vectorYawResult2 = vectorYawBody(var124);
            double y4 = var124.y;
            double var130 = var124.horizontalLength();

            float var138 = (float) Math.toDegrees(-Math.atan2(y4, var130));
            View view =
                    new View(
                            vectorYawResult, var68, var81, var94, vectorYawResult2, var138, var121);
            FunTime2RotationSampler sampler = ((FunTime2AuraRotation) instance).sampler;
            float rotationYawResult = AuraRotationController.rotationYawBody(controller);
            float rotationPitchResult = AuraRotationController.rotationPitchBody(controller);
            float var143 = MouseRotationQuantizer.gcd();
            Object stepResult =
                    FunTime2RotationSampler.stepBody(
                            sampler,
                            rotationYawResult,
                            rotationPitchResult,
                            view,
                            slowTracking,
                            constrainToView,
                            var143);
            float yawResult = Turn.yawBody(stepResult);
            float pitchResult = Turn.pitchBody(stepResult);
            AuraRotationController.setRotationAnglesBody(controller, yawResult, pitchResult);
        }
    }

    public static void onAttackBody(Object instance) {
        if (((FunTime2AuraRotation) instance).target != null) {
            int tickCount = ((ClientPlayerEntity) ((FunTime2AuraRotation) instance).player).age;
            int lastTick = ((FunTime2AuraRotation) instance).lastTick;
            if (tickCount == lastTick) {
                FunTime2RotationSampler.onAttackBody(((FunTime2AuraRotation) instance).sampler);
            }
        }
    }

    public static void resetBody(Object instance) {
        ((FunTime2AuraRotation) instance).player = (Object) null;

        ((FunTime2AuraRotation) instance).target = (Object) null;

        ((FunTime2AuraRotation) instance).lastTick = -1;
    }

    public static boolean hasLineOfSightBody(Object player, Object from, Object to) {
        World var15 = ((ClientPlayerEntity) player).getEntityWorld();
        ClassInitialization.ensureInitialized(RaycastContext.class);
        ShapeType outline = ShapeType.OUTLINE;
        FluidHandling none = FluidHandling.NONE;
        RaycastContext clipContext =
                new RaycastContext((Vec3d) from, (Vec3d) to, outline, none, (Entity) player);

        Type type = var15.raycast(clipContext).getType();
        Type miss = Type.MISS;
        boolean var22;
        var22 = type == miss;

        return var22;
    }

    public static float vectorYawBody(Object direction) {
        double z = ((Vec3d) direction).z;
        double x = ((Vec3d) direction).x;

        return (float) MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - 90.0);
    }
}
