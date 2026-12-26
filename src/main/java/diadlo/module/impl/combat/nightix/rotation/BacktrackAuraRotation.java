package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class BacktrackAuraRotation {
    void apply(
            AuraRotationController controller,
            ClientPlayerEntity player,
            Vec3d origin,
            LivingEntity target) {
        applyBody(this, controller, player, origin, target);
    }

    public static void applyBody(
            Object instance, Object controller, Object player, Object origin, Object target) {
        AuraRotationController.clearSmoothVisualStateBody(controller);
        Box var18 = AuraRotationController.effectiveBox((LivingEntity) target);
        Vec3d var19 = AuraRotationController.aimPoint((Vec3d) origin, var18);
        boolean var20 = AuraRotationController.isTracking((LivingEntity) target);
        boolean var22;
        if (var20) {
            var22 = AuraWallChecks.visiblePoint((ClientPlayerEntity) player, var18) != null;
        } else {
            var22 = ((ClientPlayerEntity) player).canSee((Entity) target);
        }

        if (!var22) {
            Vec3d var23 = AuraWallChecks.visiblePoint((ClientPlayerEntity) player, var18);
            if (var23 != null) {
                var19 = var23;
            }
        }

        Vec3d var24 = var19.subtract((Vec3d) origin);
        double x = var24.x;
        double x2 = var24.x;
        double var29 = x * x2;
        double z = var24.z;
        double z2 = var24.z;
        double var35 = z * z2;

        double var39 = Math.sqrt(var29 + var35);

        int var43 =
                var39 != 1.0E-6
                        ? (!Double.isNaN(var39) && !Double.isNaN(1.0E-6)
                                ? Double.compare(var39, 1.0E-6)
                                : 1)
                        : 0;
        if (var43 < 0) {
            double var46 = Math.abs(var24.y);

            int var50 =
                    var46 != 1.0E-6
                            ? (!Double.isNaN(var46) && !Double.isNaN(1.0E-6)
                                    ? Double.compare(var46, 1.0E-6)
                                    : 1)
                            : 0;
            if (var50 < 0) {
                return;
            }
        }

        double z3 = var24.z;
        double x3 = var24.x;

        float var61 = ((float) Math.toDegrees(Math.atan2(z3, x3))) - 90.0F;

        float var70 = (float) (-Math.toDegrees(Math.atan2(var24.y, var39)));
        float rotationYawResult = AuraRotationController.rotationYawBody(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchBody(controller);

        float var76 =
                MouseRotationQuantizer.quantizeDelta(MathHelper.wrapDegrees(var61 - rotationYawResult));
        float var77 = rotationYawResult + var76;

        float var80 = MouseRotationQuantizer.quantizeDelta(var70 - rotationPitchResult);
        float var81 = rotationPitchResult + var80;
        float var82 = -90.0F;

        float var84 = MathHelper.clamp(var81, var82, 90.0F);
        AuraRotationController.setRotationAnglesBody(controller, var77, var84);
    }
}
