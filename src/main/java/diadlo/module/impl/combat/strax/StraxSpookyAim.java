package diadlo.module.impl.combat.strax;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The non-predictive SpookyTime acquisition and aiming logic from Strax. */
public final class StraxSpookyAim {
    private Object previousTarget;
    private StraxRotation acquisitionAim;
    private float acquisitionProgress = 1.0F;
    private boolean turningToRear;

    public StraxRotation update(Object target, Vec3d eye, Box box, Vec3d targetEye,
                                StraxRotation current, float cooldown, double attackSpeed,
                                boolean active, Predicate<StraxRotation> hitCheck) {
        if (target != previousTarget) {
            previousTarget = target;
            acquisitionAim = null;
            acquisitionProgress = 0.0F;
            turningToRear = false;
        }
        acquisitionProgress = Math.min(1.0F, acquisitionProgress + .35F);
        if (hitCheck.test(current)) {
            turningToRear = false;
            return current;
        }
        StraxRotation desired = aimAt(eye, box, targetEye, current,
                angle -> hitCheck.test(StraxAimMath.snapRotation(current, angle)));
        float delta = MathHelper.wrapDegrees(desired.yaw() - current.yaw());
        turningToRear |= Math.abs(delta) >= 90F;
        StraxRotation result = desired;
        if (!active && turningToRear) {
            result = new StraxRotation(current.yaw() + MathHelper.clamp(delta, -72F, 72F),
                    current.pitch() + MathHelper.clamp(desired.pitch() - current.pitch(), -25F, 25F));
        } else if (!active) {
            float factor = StraxAimMath.turnFactor(cooldown, attackSpeed);
            result = new StraxRotation(current.yaw() + delta * factor,
                    MathHelper.lerp(factor, current.pitch(), desired.pitch()));
            if (acquisitionProgress < 1F) {
                if (acquisitionAim == null) acquisitionAim = result;
                ThreadLocalRandom random = ThreadLocalRandom.current();
                float yawProgress = Math.min(1F, acquisitionProgress + (float)(random.nextDouble() / 20));
                float pitchProgress = Math.min(1F, acquisitionProgress + (float)(random.nextDouble() / 20));
                result = new StraxRotation(MathHelper.lerp(yawProgress, current.yaw(), acquisitionAim.yaw()),
                        MathHelper.lerp(pitchProgress, current.pitch(), acquisitionAim.pitch()));
            }
        }
        return StraxAimMath.snapRotation(current, result);
    }

    public StraxRotation align(Vec3d eye, Box box, Vec3d targetEye, StraxRotation current,
                               Predicate<StraxRotation> hitCheck) {
        StraxRotation result = StraxAimMath.snapRotation(current,
                aimAt(eye, box, targetEye, current, angle -> hitCheck.test(StraxAimMath.snapRotation(current, angle))));
        return hitCheck.test(result) ? result : null;
    }

    public void reset() {
        previousTarget = null;
        acquisitionAim = null;
        acquisitionProgress = 1F;
        turningToRear = false;
    }

   static StraxRotation aimAt(Vec3d var0, Box var1, Vec3d var2, StraxRotation var3, Predicate<StraxRotation> var4) {
      double var5 = Math.min(0.08F, var1.getLengthX() / 2.0);
      double var7 = Math.min(0.08F, var1.getLengthZ() / 2.0);
      double var9 = var1.minX + var5;
      double var11 = var1.maxX - var5;
      double var13 = var1.minZ + var7;
      double var15 = var1.maxZ - var7;
      StraxRotation var17 = StraxAimMath.fromVector(var2.subtract(var0));
      StraxRotation var18 = null;
      float var19 = Float.POSITIVE_INFINITY;
      float var20 = Float.POSITIVE_INFINITY;

      for (int var21 = 0; var21 < 12; var21++) {
         double var22 = MathHelper.lerp((double)var21 / 12.0, var1.minY, var1.maxY);

         for (int var24 = 0; var24 < 32; var24++) {
            int var25 = var24 / 8;
            double var26 = (double)(var24 % 8) / 8.0;

            double var28 = switch (var25) {
               case 0 -> var9;
               case 1 -> var11;
               case 2 -> MathHelper.lerp(var26, var11, var9);
               default -> MathHelper.lerp(var26, var9, var11);
            };

            double var30 = switch (var25) {
               case 0 -> MathHelper.lerp(var26, var15, var13);
               case 1 -> MathHelper.lerp(var26, var13, var15);
               case 2 -> var15;
               default -> var13;
            };
            Vec3d var32 = new Vec3d(var28, var22, var30);
            StraxRotation var33 = StraxAimMath.fromVector(var32.subtract(var0));
            float var34 = Math.abs(MathHelper.wrapDegrees(var33.getYaw() - var3.getYaw())) + Math.abs(var33.getPitch() - var3.getPitch());
            if (var34 < var19) {
               var17 = var33;
               var19 = var34;
            }

            if (var34 < var20 && var4.test(var33)) {
               var18 = var33;
               var20 = var34;
            }
         }
      }

      if (var18 != null) {
         return var18;
      } else {
         Vec3d var35 = new Vec3d(
            MathHelper.clamp(var0.x, var1.minX, var1.maxX), MathHelper.clamp(var0.y, var1.minY, var1.maxY), MathHelper.clamp(var0.z, var1.minZ, var1.maxZ)
         );
         StraxRotation var36 = StraxAimMath.fromVector(var35.subtract(var0));
         if (var4.test(var36)) {
            return var36;
         } else {
            StraxRotation var23 = StraxAimMath.fromVector(var1.getCenter().subtract(var0));
            return var4.test(var23) ? var23 : var17;
         }
      }
   }

}
