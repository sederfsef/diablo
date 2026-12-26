package diadlo.module.impl.combat.strax;

import net.minecraft.client.MinecraftClient;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

final class RaveNewAcYaw {
   private float a;
   private float b = 0.6F;
   private float c;
   private boolean d;
   private long e;

   public void a() {
      this.e = System.currentTimeMillis() + (long)random(200.0F, 250.0F);
   }

   public static float b() {
      float var0 = MinecraftClient.getInstance().player.getAttackCooldownProgress(1.0F);
      double var1 = MinecraftClient.getInstance().player.getAttributeValue(EntityAttributes.ATTACK_SPEED);
      if (var1 > 1.6) {
         var0 *= (float)(1.6 / var1);
      }

      return MathHelper.clamp(MathHelper.sin((double)((float)((1.0 + 2.70158 * Math.pow((double)var0 - 1.0, 3) + 1.70158 * Math.pow((double)var0 - 1.0, 2)) * Math.PI))), 0.12F, 1.0F);
   }

   public float a(LivingEntity var1, float var2, float var3, float var4, boolean var5) {
      if (var1 != null && MinecraftClient.getInstance().player != null) {
         Vec3d var6 = new Vec3d(
            var1.getX() - var1.lastRenderX - MinecraftClient.getInstance().player.getX() + MinecraftClient.getInstance().player.lastRenderX,
            0.0,
            var1.getZ() - var1.lastRenderZ - MinecraftClient.getInstance().player.getZ() + MinecraftClient.getInstance().player.lastRenderZ
         );
         Vec3d var7 = MinecraftClient.getInstance().player.getCameraPosVec(var2);
         Box var8 = var1.getBoundingBox().offset(var1.getLerpedPos(var2).subtract(var1.getEntityPos()).add(var6.multiply(4.0)));
         var8 = var8.contract(var8.getLengthX() * 0.25, 0.0, var8.getLengthZ() * 0.25);
         Vec3d var9 = var7.add(Vec3d.fromPolar(var4, var3).multiply(var7.distanceTo(var8.getCenter())));
         double var10 = MathHelper.clamp(var9.x, var8.minX, var8.maxX) - var7.x;
         double var12 = MathHelper.clamp(var9.z, var8.minZ, var8.maxZ) - var7.z;
         float var14 = MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(var12, var10)) - 90.0F - var3)
            + MathHelper.sin((double)((float)MinecraftClient.getInstance().player.age * 0.21F)) * 0.35F;
         this.c = Math.abs(var14) < 1.5F ? Math.min(this.c + 1.0F, 240.0F) : 0.0F;
         if (Math.abs(var14) < this.b) {
            this.d = true;
            this.a = 0.0F;
            return 0.0F;
         } else {
            if (this.d) {
               this.d = false;
               this.b = random(0.4F, 0.9F);
            }

            float var15 = var5
               ? 1.0F
               : (1.0F - MathHelper.clamp((this.c - 60.0F) / 72.0F, 0.0F, 1.0F))
                  * ((float)MinecraftClient.getInstance().player.handSwingTicks > random(0.2F, 0.4F) ? 0.5F : 1.0F)
                  * (MinecraftClient.getInstance().player.getBoundingBox().intersects(var1.getBoundingBox()) ? 0.5F : 1.0F)
                  * (System.currentTimeMillis() < this.e ? 0.35F : 1.0F);
            float var16 = var5 ? 4.5F : 3.0F;
            float var17 = var5 ? 0.35F : 0.22F;
            this.a = this.a + MathHelper.clamp(MathHelper.clamp(var14 * (var5 ? 0.2F : 0.14F * b()) * var15, -var16, var16) - this.a, -var17, var17);
            return this.a;
         }
      } else {
         return 0.0F;
      }
   }

   public void c() {
      this.a = this.c = 0.0F;
      this.d = false;
      this.e = 0L;
   }
   private static float random(float min, float max) { return ThreadLocalRandom.current().nextFloat(min, max); }
}
