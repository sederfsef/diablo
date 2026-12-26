package diadlo.module.impl.combat.strax;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
/** FunSky aiming calculations from the Shpak Aura. */
public final class RaveFunSky {
   private static final MinecraftClient v = MinecraftClient.getInstance();
   public float b;
   public float c;
   public float d;
   public long e;
   public long f;
   public float g;
   public float h;
   public float i;
   public float j;
   public float k;
   public float l;
   public float m;
   public long n;
   public long o;
   public long p;
   public long q;
   public float r;
   public float s;
   public float t;
   public float u;

   public StraxRotation update(LivingEntity var1, double attackRange, boolean rangeLimited) {
      if (var1 != null && v.player != null && v.world != null) {
         long var2 = System.currentTimeMillis();
         boolean var4 = (v.player.getMainHandStack().isOf(net.minecraft.item.Items.MACE) && !v.player.isOnGround());
         float var5 = (float)attackRange;
         if (this.p == 0L) {
            this.p = var2;
         }

         if (this.s == 0.0F) {
            this.s = random(0.34F, 0.65F);
         }

         if (var2 - this.n > this.o) {
            this.n = var2;
            this.o = (long)random(25.0F, 50.0F);
            this.i = random(142.0F, 200.0F);
            this.j = random(34.0F, 54.0F);
            this.k = random(7.0F, 14.0F);
            this.l = random(0.04F, 0.12F) * (ThreadLocalRandom.current().nextBoolean() ? 1.0F : -1.0F);
            this.m = random(0.4F, 0.9F);
         }

         boolean var6 = var4 && (var1.getY() >= v.player.getY() - 0.3 || var1.getY() - var1.lastY > 0.05);
         double var7 = var4 ? (var6 ? 0.25 : 0.9) : (double)this.s;
         Vec3d var9 = v.player.getCameraPosVec(v.getRenderTickCounter().getTickProgress(false));
         boolean var10 = !var4 && rangeLimited;
         if (var10) {
            var7 = adjustHeight(var7, var9.distanceTo(targetPoint(var1, var7, (double)this.t, 0.0, (double)this.u)), (double)var5);
         }

         Vec3d var11 = targetPoint(var1, var7, var4 ? 0.0 : (double)this.t, 0.0, var4 ? 0.0 : (double)this.u).subtract(var9).normalize();
         float var12 = (float)Math.toDegrees(Math.atan2(-var11.x, var11.z));
         float var13 = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(var11.y, Math.hypot(var11.x, var11.z))), -90.0, 90.0);
         float var14 = v.player.getYaw();
         float var15 = v.player.getPitch();
         boolean var16 = false;
         if (this.b > random(0.43F, 0.75F)) {
            var16 = true;
            this.b = random(0.13F, 0.25F);
         }

         if (var16) {
            this.c = var12;
            this.d = var13;
         } else if (var2 - this.e < this.f) {
            var12 = this.c;
            var13 = this.d;
         }

         StraxRotation var17 = new StraxRotation(var14, var15);
         if (rayIntersects(v.player.getEyePos(), Vec3d.fromPolar(var17.pitch(), var17.yaw()), var1.getBoundingBox(), var10 ? (double)var5 : (double)var5 + 1.0)) {
            if (this.q == 0L) {
               this.q = var2;
            }
         } else {
            this.q = 0L;
         }

         float var18 = MathHelper.clamp(((float)(this.q == 0L ? 0L : var2 - this.q) - 250.0F) / 300.0F, 0.0F, 1.0F);
         this.r = var18 >= this.r ? var18 : (this.r = this.r + (var18 - this.r) * 4.0F);
         float var19 = MathHelper.wrapDegrees(var12 - var14);
         float var20 = var13 - var15;
         float var21 = (float)Math.hypot((double)var19, (double)var20);
         float var22 = this.i
            * (float)(double)MathHelper.clamp(var21 / this.j, 0.0F, 1.0F)
            * MathHelper.lerp(MathHelper.clamp((float)(var2 - this.p) / 220.0F, 0.0F, 1.0F), 0.78F, 1.0F)
            * (1.0F - MathHelper.clamp(this.r, 0.0F, 1.0F) * (var4 ? 0.35F : 1.0F))
            * (var16 ? 1.25F : 1.0F)
            * (var6 ? 2.2F : (var4 ? 1.8F : 1.0F))
            * ((float)v.player.handSwingTicks > random(0.2F, 0.4F) && !var4 ? 0.5F : 1.0F)
            * 1.625F;
         float var23 = this.k * (var16 ? 4.0F : 1.0F) * (var6 ? 2.0F : (var4 ? 1.5F : 1.0F)) * 1.625F;
         float var24 = v.player.getBoundingBox().intersects(var1.getBoundingBox()) ? 2.0F : 1.0F;
         float var25 = var21 < 0.001F ? 0.0F : var19 / var21;
         float var26 = var21 < 0.001F ? 0.0F : var20 / var21;
         this.g = this.g + MathHelper.clamp(var22 * var25 * 1.25F / var24 - this.g, -var23 * (var4 ? 0.6F : 1.2F), var23 * (var4 ? 0.6F : 1.2F));
         this.h = this.h + MathHelper.clamp(var22 * var26 + this.g * this.l - this.h, -var23 * 0.68F, var23 * 0.68F);
         this.g = MathHelper.clamp(this.g, -Math.abs(var19), Math.abs(var19));
         this.h = MathHelper.clamp(this.h, -Math.abs(var20) - Math.abs(this.g * this.l), Math.abs(var20) + Math.abs(this.g * this.l));
         if (var21 < this.m) {
            this.g = this.h = 0.0F;
         }

         StraxRotation var27 = new StraxRotation(var12, var13);
         float var28 = Math.min(Math.abs(this.g), yawLimit(var27, var4 ? 0.8F : 1.0F, var4 ? 1.2F : 1.5F) * 1.625F) * (var6 ? 2.2F : (var4 ? 1.9F : 1.0F));
         float var29 = Math.min(Math.abs(this.h), pitchLimit(var27, var6 ? 1.0F : (var4 ? 1.5F : 2.5F), var6 ? 1.8F : (var4 ? 2.5F : 4.0F)) * 1.625F)
            * (var6 ? 2.4F : (var4 ? 1.9F : 1.0F));
         if (var4 && !var6) {
            var28 *= 2.0F;
            var29 *= 2.0F;
         }

         float deltaYaw = MathHelper.clamp(MathHelper.wrapDegrees(var27.yaw() - var14), -var28, var28);
         float deltaPitch = MathHelper.clamp(var27.pitch() - var15, -var29, var29);
         return new StraxRotation(var14 + StraxAimMath.quantizeAngle(deltaYaw),
                 MathHelper.clamp(var15 + StraxAimMath.quantizeAngle(deltaPitch), -90F, 90F));
      }
      return null;
   }

   public void f() {
      this.b = random(1.9F, 2.3F);
      this.e = System.currentTimeMillis();
      this.f = (long)ThreadLocalRandom.current().nextDouble(180.0, 240.0);
      this.s = random(0.54F, 0.72F);
      this.t = random(-0.12F, 0.12F);
      this.u = random(-0.12F, 0.12F);
   }

   public void g() {
      this.b = 0.0F;
      this.c = this.d = 0.0F;
      this.e = this.f = 0L;
      this.g = this.h = 0.0F;
      this.n = this.o = 0L;
      this.p = 0L;
      this.q = 0L;
      this.r = 0.0F;
      this.s = 0.0F;
      this.t = this.u = 0.0F;
   }

   private static float random(float min,float max) { return min + ThreadLocalRandom.current().nextFloat() * (max-min); }
   private static double adjustHeight(double height,double distance,double reach) { return distance > reach-.3 ? Math.max(height,.9) : height; }
   private static Vec3d targetPoint(LivingEntity target,double height,double x,double y,double z) { return target.getEntityPos().add(x,MathHelper.clamp(target.getHeight()*height+y,.1,Math.max(.1,target.getHeight()-.1)),z); }
   private static boolean rayIntersects(Vec3d origin,Vec3d direction,Box box,double range) { return box.contains(origin) || box.raycast(origin,origin.add(direction.multiply(range))).isPresent(); }
   private static float yawLimit(StraxRotation angle,float low,float high) { return Math.max(step(),Math.abs(MathHelper.wrapDegrees(angle.yaw()-v.player.getYaw())) / Math.max(1F,random(low,high))); }
   private static float pitchLimit(StraxRotation angle,float low,float high) { return Math.max(step(),Math.abs(angle.pitch()-v.player.getPitch()) / Math.max(1F,random(low,high))); }
   private static float step() { double s=v.options.getMouseSensitivity().getValue(); return (float)(Math.pow(s*.6+.2,3)*8*.15); }
}
