package diadlo.module.impl.combat.strax;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;




public final class StraxAuraAim {
   private LivingEntity previousTarget;
   private StraxRotation acquired;
   private float progress;
   private boolean idle = true;

   public StraxRotation turn(ClientPlayerEntity var1, LivingEntity var2, String var3, boolean var4, StraxRotation var5, StraxRotation var6, Predicate<StraxRotation> var7) {
      if (var2 != this.previousTarget) {
         this.reset();
         this.previousTarget = var2;
      }

      boolean var8 = var3.equals("Funtime");
      StraxRotation var9 = sampleAim(var1.getEyePos(), var2.getBoundingBox(), var2.getEyePos(), var6, var8, var7);
      StraxRotation var10 = (var8 || var3.equals("Snap")) && this.idle
         ? new StraxRotation(var6.getYaw(), !var3.equals("Snap") && (var1.hurtTime <= 0 || var1.hurtTime >= 10) ? var9.getPitch() : var6.getPitch())
         : var9;
      StraxRotation var11 = this.stage(var1, var3, var5, var10, var7, false);
      StraxRotation var12 = var4 ? this.stage(var1, var3, var11, var9, var7, true) : var11;
      this.idle = !var4;
      return var12;
   }

   private StraxRotation stage(ClientPlayerEntity var1, String var2, StraxRotation var3, StraxRotation var4, Predicate<StraxRotation> var5, boolean var6) {
      float var7 = MathHelper.wrapDegrees(var4.getYaw() - var3.getYaw());
      float var8 = var4.getPitch() - var3.getPitch();

      StraxRotation var9 = switch (var2) {
         case "Matrix" -> {
            double var17 = (double)(var1.age * 3);
            float var14 = !var6 && this.idle ? (float)Math.sin(var17) : 0.0F;
            float var15 = !var6 && this.idle ? (float)(Math.cos(var17) * 0.5) : 0.0F;
            boolean var16 = var6 && !var5.test(var3);
            yield new StraxRotation(
               var3.getYaw() + MathHelper.clamp(var7, -52.0F, 52.0F) + var14, var3.getPitch() + (var16 ? var8 : MathHelper.clamp(var8, -5.0F, 5.0F)) + var15
            );
         }
         case "Snap" -> var4;
         case "SpookyTime" -> this.spooky(var1, var3, var4, var7, var8, var6);
         default -> {
            boolean var12 = var6 && !var5.test(new StraxRotation(var4.getYaw(), var3.getPitch()));
            yield new StraxRotation(var4.getYaw(), var3.getPitch() + (var12 ? var8 : MathHelper.clamp(var8, -1.0F, 1.0F)));
         }
      };
      return var2.equals("SpookyTime")
         ? StraxAimMath.snapRotation(var3, var9)
         : new StraxRotation(
            var3.getYaw() + StraxAimMath.quantizeAngle(MathHelper.wrapDegrees(var9.getYaw() - var3.getYaw())),
            MathHelper.clamp(var3.getPitch() + StraxAimMath.quantizeAngle(var9.getPitch() - var3.getPitch()), -90.0F, 90.0F)
         );
   }

   private StraxRotation spooky(ClientPlayerEntity var1, StraxRotation var2, StraxRotation var3, float var4, float var5, boolean var6) {
      if (var6) {
         return var3;
      } else {
         this.progress = Math.min(1.0F, this.progress + 0.35F);
         float var7 = StraxAimMath.turnFactor(var1.getAttackCooldownProgress(1.0F), var1.getAttributeValue(EntityAttributes.ATTACK_SPEED));
         StraxRotation var8 = new StraxRotation(var2.getYaw() + var4 * var7, var2.getPitch() + var5 * var7);
         if (this.progress >= 1.0F) {
            return var8;
         } else {
            if (this.acquired == null) {
               this.acquired = var8;
            }

            ThreadLocalRandom var9 = ThreadLocalRandom.current();
            float var10 = Math.min(1.0F, this.progress + (float)(var9.nextDouble() / 20.0));
            float var11 = Math.min(1.0F, this.progress + (float)(var9.nextDouble() / 20.0));
            return new StraxRotation(
               MathHelper.lerp(var10, var2.getYaw(), this.acquired.getYaw()), MathHelper.lerp(var11, var2.getPitch(), this.acquired.getPitch())
            );
         }
      }
   }

   public static StraxRotation sampleAim(Vec3d var0, Box var1, Vec3d var2, StraxRotation var3, boolean var4, Predicate<StraxRotation> var5) {
      int var6 = var4 ? 2 : 8;
      double var7 = Math.min(0.08F, var1.getLengthX() * 0.5);
      double var9 = Math.min(0.08F, var1.getLengthZ() * 0.5);
      double var11 = var1.minX + var7;
      double var13 = var1.maxX - var7;
      double var15 = var1.minZ + var9;
      double var17 = var1.maxZ - var9;
      StraxRotation var19 = StraxAimMath.fromVector(var2.subtract(var0));
      StraxRotation var20 = null;
      double var21 = Double.POSITIVE_INFINITY;
      double var23 = Double.POSITIVE_INFINITY;

      for (int var25 = 0; var25 < 12; var25++) {
         double var26 = MathHelper.lerp((double)var25 / 12.0, var1.minY, var1.maxY);

         for (int var28 = 0; var28 <= var6 * 4; var28++) {
            double var29 = (double)(var28 / 4) / (double)var6;
            int var31 = var28 & 3;
            double var10000;
            if (var28 == var6 * 4) {
               var10000 = var13;
            } else {
               switch (var31) {
                  case 0:
                     var10000 = var11;
                     break;
                  case 1:
                     var10000 = var13;
                     break;
                  default:
                     var10000 = MathHelper.lerp(var29, var11, var13);
               }
            }

            double var32 = var10000;
            if (var28 == var6 * 4) {
               var10000 = var17;
            } else {
               switch (var31) {
                  case 2:
                     var10000 = var15;
                     break;
                  case 3:
                     var10000 = var17;
                     break;
                  default:
                     var10000 = MathHelper.lerp(var29, var15, var17);
               }
            }

            double var34 = var10000;
            StraxRotation var36 = StraxAimMath.fromVector(new Vec3d(var32, var26, var34).subtract(var0));
            double var37 = (double)Math.abs(var36.getPitch() - var3.getPitch());
            if (!var4) {
               var37 += (double)Math.abs(MathHelper.wrapDegrees(var36.getYaw() - var3.getYaw()));
            }

            if (var37 < var21) {
               var19 = var36;
               var21 = var37;
            }

            if (var37 < var23 && var5.test(var36)) {
               var20 = var36;
               var23 = var37;
            }
         }
      }

      return var20 == null ? var19 : var20;
   }

   public void reset() {
      this.previousTarget = null;
      this.acquired = null;
      this.progress = 0.0F;
      this.idle = true;
   }
}

