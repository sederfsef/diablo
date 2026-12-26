package diadlo.module.impl.combat.strax;

import net.minecraft.client.MinecraftClient;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

final class RaveNewAcPitch {
   private float a;

   public void a() {
      this.a = 0.0F;
   }

   public float a(LivingEntity var1, float var2, float var3, boolean var4) {
      if (var1 != null && MinecraftClient.getInstance().player != null) {
         Vec3d var5 = MinecraftClient.getInstance().player.getCameraPosVec(var2);
         Box var6 = var1.getBoundingBox().offset(var1.getLerpedPos(var2).subtract(var1.getEntityPos()));
         double var7 = Math.max(0.6, Math.hypot(var6.getCenter().x - var5.x, var6.getCenter().z - var5.z));
         float var9 = a(var6.maxY - var6.getLengthY() * 0.3 - var5.y, var7);
         float var10 = a(var6.minY + var6.getLengthY() * 0.2 - var5.y, var7);
         float var11 = var3 < var9 ? var9 - var3 : (var3 > var10 ? var10 - var3 : 0.0F);
         float var12 = MathHelper.sin((double)((float)MinecraftClient.getInstance().player.age * 0.37F)) * 0.55F + MathHelper.cos((double)((float)MinecraftClient.getInstance().player.age * 0.11F)) * 0.35F;
         float var13 = var4 ? 1.8F : 1.1F;
         float var14 = var4 ? 0.15F : 0.09F;
         this.a = this.a + MathHelper.clamp(MathHelper.clamp((var11 + var12) * (var4 ? 0.16F : 0.08F * RaveNewAcYaw.b()), -var13, var13) - this.a, -var14, var14);
         return this.a;
      } else {
         return 0.0F;
      }
   }

   private static float a(double var0, double var2) {
      return (float)(-Math.toDegrees(Math.atan2(var0, var2)));
   }
}
